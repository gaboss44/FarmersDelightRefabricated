package vectorwing.farmersdelight.compat.protocol;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Bounded CONFIGURATION-phase report of FD and auxiliary registry layouts. */
public record ClientCapabilitiesPayload(
        int protocolVersion,
        String farmersDelightVersion,
        String blockRegistryFingerprint,
        String itemRegistryFingerprint,
        String dataComponentRegistryFingerprint,
        String blockEntityTypeRegistryFingerprint,
        String entityTypeRegistryFingerprint,
        String particleRegistryFingerprint,
        String auxiliaryRegistryFingerprint
) implements CustomPacketPayload {
    public static final int PROTOCOL_VERSION = 2;
    public static final Type<ClientCapabilitiesPayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath("farmersdelight_compat_protocol", "client_capabilities")
    );

    public static final StreamCodec<FriendlyByteBuf, ClientCapabilitiesPayload> CODEC =
            StreamCodec.of(
                    (buffer, payload) -> {
                        buffer.writeVarInt(payload.protocolVersion());
                        buffer.writeUtf(payload.farmersDelightVersion(), 64);
                        buffer.writeUtf(payload.blockRegistryFingerprint(), 64);
                        buffer.writeUtf(payload.itemRegistryFingerprint(), 64);
                        buffer.writeUtf(payload.dataComponentRegistryFingerprint(), 64);
                        buffer.writeUtf(payload.blockEntityTypeRegistryFingerprint(), 64);
                        buffer.writeUtf(payload.entityTypeRegistryFingerprint(), 64);
                        buffer.writeUtf(payload.particleRegistryFingerprint(), 64);
                        if (payload.protocolVersion() >= 2) {
                            buffer.writeUtf(payload.auxiliaryRegistryFingerprint(), 64);
                        }
                    },
                    buffer -> {
                        int version = buffer.readVarInt();
                        String fdVersion = buffer.readUtf(64);
                        String blocks = buffer.readUtf(64);
                        String items = buffer.readUtf(64);
                        String components = buffer.readUtf(64);
                        String blockEntities = buffer.readUtf(64);
                        String entities = buffer.readUtf(64);
                        String particles = buffer.readUtf(64);
                        String auxiliary = version >= 2 ? buffer.readUtf(64) : "";
                        return new ClientCapabilitiesPayload(
                                version, fdVersion, blocks, items, components,
                                blockEntities, entities, particles, auxiliary
                        );
                    }
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
