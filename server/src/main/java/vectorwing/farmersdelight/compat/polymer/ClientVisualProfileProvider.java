package vectorwing.farmersdelight.compat.polymer;

import eu.pb4.polymer.common.api.PolymerCommonUtils;
import eu.pb4.polymer.networking.api.server.PolymerHandshakeHandler;
import eu.pb4.polymer.networking.api.server.PolymerServerNetworking;
import eu.pb4.polymer.resourcepack.api.PolymerResourcePackUtils;
import net.fabricmc.fabric.api.networking.v1.FabricServerConfigurationPacketListenerImpl;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.network.ConfigurationTask;
import net.minecraft.server.network.ServerConfigurationPacketListenerImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import vectorwing.farmersdelight.FarmersDelight;
import vectorwing.farmersdelight.compat.protocol.ProtocolPayloadTypes;
import vectorwing.farmersdelight.compat.protocol.ClientCapabilitiesPayload;
import vectorwing.farmersdelight.compat.protocol.ClientCapabilitiesRequestPayload;
import vectorwing.farmersdelight.compat.protocol.RegistryLayoutFingerprint;
import vectorwing.farmersdelight.compat.protocol.VisualProfile;
import vectorwing.farmersdelight.compat.protocol.VisualProfileConnection;
import vectorwing.farmersdelight.compat.protocol.VisualProfileSession;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/**
 * Selects the client representation once, while the connection is still in
 * CONFIGURATION. PLAY only consumes the immutable session copied from Polymer
 * connection metadata; it never re-checks versions or resource-pack responses.
 */
public final class ClientVisualProfileProvider {
    private static final Logger LOGGER = LoggerFactory.getLogger("farmersdelight-polymer");
    private static final Identifier SESSION_METADATA =
            Identifier.fromNamespaceAndPath(FarmersDelight.MODID, "visual_profile_session");
    private static final ConfigurationTask.Type TASK_TYPE =
            new ConfigurationTask.Type("farmersdelight:visual_profile_resolution");
    private static final ConcurrentHashMap<ServerConfigurationPacketListenerImpl, ProfileResolutionTask> PENDING =
            new ConcurrentHashMap<>();

    private static ServerFingerprint serverFingerprint;

    private ClientVisualProfileProvider() {
    }

    public static void register() {
        if (!FabricLoader.getInstance().isModLoaded("polymer-core")
                || !FabricLoader.getInstance().isModLoaded("polymer-resource-pack")) {
            LOGGER.warn("Polymer Core/Resource Pack is absent; vanilla clients cannot receive FD representations.");
            return;
        }

        ProtocolPayloadTypes.register();
        ServerConfigurationNetworking.registerGlobalReceiver(
                ClientCapabilitiesPayload.TYPE, ClientVisualProfileProvider::onCapabilities
        );
        ServerConfigurationConnectionEvents.CONFIGURE.register(
                ClientVisualProfileProvider::addResolutionTask
        );

        // This event is a one-time transfer boundary, not a negotiation phase.
        ServerPlayConnectionEvents.INIT.register((handler, server) -> {
            CompoundTag encoded = PolymerServerNetworking.getMetadata(
                    handler, SESSION_METADATA, CompoundTag.TYPE
            );
            VisualProfileSession session = decode(encoded);
            if (handler instanceof VisualProfileConnection connection) {
                connection.farmersDelight$setVisualProfileSession(session);
            }
            LOGGER.info("Farmer's Delight client profile for {}: {} (Polymer pack: {})",
                    handler.player.getGameProfile().name(),
                    session.profile(),
                    session.polymerPackLoaded() ? "loaded" : "not loaded");
        });
    }

    private static void addResolutionTask(ServerConfigurationPacketListenerImpl listener,
                                          net.minecraft.server.MinecraftServer server) {
        // Ignore later reconfiguration cycles: once a session exists, it is final
        // for the lifetime of this network connection.
        CompoundTag existing = PolymerServerNetworking.getMetadata(
                listener, SESSION_METADATA, CompoundTag.TYPE
        );
        if (existing != null && existing.getBooleanOr("resolved", false)) {
            return;
        }

        boolean capable = ServerConfigurationNetworking.canSend(
                listener, ClientCapabilitiesRequestPayload.TYPE
        ) && ServerConfigurationNetworking.getReceived(listener).contains(
                ClientCapabilitiesPayload.TYPE.id()
        );

        ProfileResolutionTask task = new ProfileResolutionTask(listener, server, capable);
        if (PENDING.putIfAbsent(listener, task) == null) {
            ((FabricServerConfigurationPacketListenerImpl) listener).addTask(task);
        }
    }

    private static void onCapabilities(ClientCapabilitiesPayload payload,
                                       ServerConfigurationNetworking.Context context) {
        ProfileResolutionTask task = PENDING.get(context.packetListener());
        if (task == null) {
            LOGGER.debug("Ignoring a capability report without an active CONFIGURATION task.");
            return;
        }
        task.acceptReport(payload);
    }

    private static ServerFingerprint serverFingerprint() {
        ServerFingerprint cached = serverFingerprint;
        if (cached != null) {
            return cached;
        }

        synchronized (ClientVisualProfileProvider.class) {
            if (serverFingerprint == null) {
                String version = FabricLoader.getInstance().getModContainer(FarmersDelight.MODID)
                        .map(container -> container.getMetadata().getVersion().getFriendlyString())
                        .orElse("unknown");
                serverFingerprint = new ServerFingerprint(
                        version,
                        RegistryLayoutFingerprint.blocks(),
                        RegistryLayoutFingerprint.items(),
                        RegistryLayoutFingerprint.dataComponents(),
                        RegistryLayoutFingerprint.blockEntityTypes(),
                        RegistryLayoutFingerprint.entityTypes(),
                        RegistryLayoutFingerprint.particles(),
                        RegistryLayoutFingerprint.auxiliary()
                );
            }
            return serverFingerprint;
        }
    }

    private static VisualProfileSession resolve(ClientCapabilitiesPayload report, boolean packLoaded) {
        ServerFingerprint server = serverFingerprint();
        boolean nativeCompatible = report != null
                && report.protocolVersion() == ClientCapabilitiesPayload.PROTOCOL_VERSION
                && !server.version().equals("unknown")
                && server.version().equals(report.farmersDelightVersion())
                && server.blocks().equals(report.blockRegistryFingerprint())
                && server.items().equals(report.itemRegistryFingerprint())
                && server.components().equals(report.dataComponentRegistryFingerprint())
                && server.blockEntities().equals(report.blockEntityTypeRegistryFingerprint())
                && server.entities().equals(report.entityTypeRegistryFingerprint())
                && server.particles().equals(report.particleRegistryFingerprint())
                && server.auxiliary().equals(report.auxiliaryRegistryFingerprint());

        VisualProfile profile = nativeCompatible
                ? VisualProfile.NATIVE
                : packLoaded ? VisualProfile.POLYMER_PACK : VisualProfile.VANILLA;
        return new VisualProfileSession(report, profile, packLoaded);
    }

    private static CompoundTag encode(VisualProfileSession session) {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("resolved", true);
        tag.putString("profile", session.profile().name());
        tag.putBoolean("pack_loaded", session.polymerPackLoaded());

        ClientCapabilitiesPayload report = session.capabilities();
        if (report != null) {
            tag.putBoolean("has_report", true);
            tag.putInt("protocol", report.protocolVersion());
            tag.putString("fd_version", report.farmersDelightVersion());
            tag.putString("blocks", report.blockRegistryFingerprint());
            tag.putString("items", report.itemRegistryFingerprint());
            tag.putString("components", report.dataComponentRegistryFingerprint());
            tag.putString("block_entities", report.blockEntityTypeRegistryFingerprint());
            tag.putString("entities", report.entityTypeRegistryFingerprint());
            tag.putString("particles", report.particleRegistryFingerprint());
            tag.putString("auxiliary", report.auxiliaryRegistryFingerprint());
        }
        return tag;
    }

    private static VisualProfileSession decode(CompoundTag tag) {
        if (tag == null || !tag.getBooleanOr("resolved", false)) {
            return VisualProfileSession.vanilla();
        }

        VisualProfile profile;
        try {
            profile = VisualProfile.valueOf(tag.getStringOr("profile", VisualProfile.VANILLA.name()));
        } catch (IllegalArgumentException exception) {
            profile = VisualProfile.VANILLA;
        }

        ClientCapabilitiesPayload report = null;
        if (tag.getBooleanOr("has_report", false)) {
            report = new ClientCapabilitiesPayload(
                    tag.getIntOr("protocol", 0),
                    tag.getStringOr("fd_version", ""),
                    tag.getStringOr("blocks", ""),
                    tag.getStringOr("items", ""),
                    tag.getStringOr("components", ""),
                    tag.getStringOr("block_entities", ""),
                    tag.getStringOr("entities", ""),
                    tag.getStringOr("particles", ""),
                    tag.getStringOr("auxiliary", "")
            );
        }
        return new VisualProfileSession(report, profile, tag.getBooleanOr("pack_loaded", false));
    }

    private static VisualProfileSession session(ServerPlayer player) {
        if (player.connection instanceof VisualProfileConnection connection) {
            VisualProfileSession session = connection.farmersDelight$getVisualProfileSession();
            return session == null ? VisualProfileSession.vanilla() : session;
        }
        return VisualProfileSession.vanilla();
    }

    public static VisualProfile getVisualProfile(ServerPlayer player) {
        return session(player).profile();
    }

    public static VisualProfile getVisualProfile(PacketContext context) {
        ServerPlayer player = PolymerCommonUtils.getPlayer(context);
        return player == null ? VisualProfile.VANILLA : getVisualProfile(player);
    }

    public static boolean usesPolymerPack(ServerPlayer player) {
        return getVisualProfile(player) == VisualProfile.POLYMER_PACK;
    }

    public static boolean usesPolymerPack(PacketContext context) {
        ServerPlayer player = PolymerCommonUtils.getPlayer(context);
        return player != null && usesPolymerPack(player);
    }

    public static boolean hasNativeBlockCompatibility(ServerPlayer player) {
        return getVisualProfile(player) == VisualProfile.NATIVE;
    }

    public static boolean hasNativeBlockCompatibility(PacketContext context) {
        return getVisualProfile(context) == VisualProfile.NATIVE;
    }

    public static boolean hasNativeBlockCompatibility(BlockState state, PacketContext context) {
        return hasNativeBlockCompatibility(context);
    }

    public static boolean hasNativeBlockEntityCompatibility(ServerPlayer player) {
        return hasNativeBlockCompatibility(player);
    }

    public static boolean hasNativeBlockEntityCompatibility(PacketContext context) {
        return hasNativeBlockCompatibility(context);
    }

    public static boolean hasNativeItemCompatibility(ServerPlayer player) {
        return hasNativeBlockCompatibility(player);
    }

    public static boolean hasNativeItemCompatibility(PacketContext context) {
        return hasNativeBlockCompatibility(context);
    }

    public static boolean hasNativeEntityCompatibility(ServerPlayer player) {
        return hasNativeBlockCompatibility(player);
    }

    public static boolean hasNativeEntityCompatibility(PacketContext context) {
        return hasNativeBlockCompatibility(context);
    }

    public static boolean hasNativeParticleCompatibility(ServerPlayer player) {
        return hasNativeBlockCompatibility(player);
    }

    public static boolean hasNativeParticleCompatibility(PacketContext context) {
        return hasNativeBlockCompatibility(context);
    }

    private record ServerFingerprint(
            String version,
            String blocks,
            String items,
            String components,
            String blockEntities,
            String entities,
            String particles,
            String auxiliary
    ) {
    }

    private static final class ProfileResolutionTask implements ConfigurationTask {
        private static final long TIMEOUT_SECONDS = 10;
        private final ServerConfigurationPacketListenerImpl listener;
        private final net.minecraft.server.MinecraftServer server;
        private final boolean clientCanReport;
        private final AtomicBoolean completed = new AtomicBoolean();

        private ProfileResolutionTask(ServerConfigurationPacketListenerImpl listener,
                                      net.minecraft.server.MinecraftServer server,
                                      boolean clientCanReport) {
            this.listener = listener;
            this.server = server;
            this.clientCanReport = clientCanReport;
        }

        @Override
        public void start(Consumer<Packet<?>> sender) {
            if (clientCanReport) {
                sender.accept(ServerConfigurationNetworking.createClientboundPacket(
                        new ClientCapabilitiesRequestPayload()
                ));
                CompletableFuture.delayedExecutor(TIMEOUT_SECONDS, TimeUnit.SECONDS).execute(
                        () -> server.execute(() -> finish(null))
                );
            } else {
                server.execute(() -> finish(null));
            }
        }

        @Override
        public Type type() {
            return TASK_TYPE;
        }

        private void acceptReport(ClientCapabilitiesPayload report) {
            server.execute(() -> finish(report));
        }

        private void finish(ClientCapabilitiesPayload report) {
            if (!completed.compareAndSet(false, true)) {
                return;
            }
            PENDING.remove(listener, this);
            if (!listener.isAcceptingMessages()) {
                return;
            }

            boolean packLoaded;
            try {
                // AutoHost's configuration task is queued before this task because
                // Polymer is a dependency and initializes its networking hooks first.
                packLoaded = PolymerResourcePackUtils.hasMainPack(listener);
            } catch (Throwable exception) {
                LOGGER.warn("Could not read Polymer's pack state during CONFIGURATION; using the packless profile.", exception);
                packLoaded = false;
            }

            VisualProfileSession session;
            try {
                session = resolve(report, packLoaded);
            } catch (Throwable exception) {
                LOGGER.error("Profile resolution failed; using a safe vanilla representation.", exception);
                session = new VisualProfileSession(report,
                        packLoaded ? VisualProfile.POLYMER_PACK : VisualProfile.VANILLA, packLoaded);
            }

            PolymerHandshakeHandler.of(server, listener).setMetadataValue(SESSION_METADATA, encode(session));
            try {
                ((FabricServerConfigurationPacketListenerImpl) listener).completeTask(TASK_TYPE);
            } catch (IllegalStateException exception) {
                LOGGER.debug("The Farmer's Delight profile-resolution task was already completed.");
            }
        }
    }
}
