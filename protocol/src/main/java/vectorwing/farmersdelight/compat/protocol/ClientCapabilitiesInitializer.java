package vectorwing.farmersdelight.compat.protocol;

import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Shared client-side capability bootstrap. Both the optional companion and
 * the integrated FD replacement call this exact initializer, so their wire
 * contract and registry checks cannot drift apart.
 */
public final class ClientCapabilitiesInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("farmersdelight-compat-protocol");
    private static boolean clientReceiverRegistered;
    private static ClientCapabilitiesPayload cachedCapabilities;

    private ClientCapabilitiesInitializer() {
    }

    public static synchronized void register() {
        if (FabricLoader.getInstance().getEnvironmentType() != EnvType.CLIENT) {
            return;
        }

        ClientRegistryLayoutOrdering.reorderClientRegistries();
        ProtocolPayloadTypes.register();
        if (clientReceiverRegistered) {
            return;
        }

        ClientConfigurationNetworking.registerGlobalReceiver(
                ClientCapabilitiesRequestPayload.TYPE,
                (payload, context) -> {
                    if (!ClientConfigurationNetworking.canSend(ClientCapabilitiesPayload.TYPE)) {
                        return;
                    }
                    ClientCapabilitiesPayload report = capabilities();
                    ClientConfigurationNetworking.send(report);
                    LOGGER.debug("Sent Farmer's Delight protocol capabilities during CONFIGURATION");
                }
        );
        clientReceiverRegistered = true;
    }

    private static synchronized ClientCapabilitiesPayload capabilities() {
        if (cachedCapabilities != null) {
            return cachedCapabilities;
        }

        String fdVersion = FabricLoader.getInstance().getModContainer("farmersdelight")
                .map(container -> container.getMetadata().getVersion().getFriendlyString())
                .orElse("unknown");

        try {
            cachedCapabilities = new ClientCapabilitiesPayload(
                    ClientCapabilitiesPayload.PROTOCOL_VERSION,
                    fdVersion,
                    RegistryLayoutFingerprint.blocks(),
                    RegistryLayoutFingerprint.items(),
                    RegistryLayoutFingerprint.dataComponents(),
                    RegistryLayoutFingerprint.blockEntityTypes(),
                    RegistryLayoutFingerprint.entityTypes(),
                    RegistryLayoutFingerprint.particles(),
                    RegistryLayoutFingerprint.auxiliary()
            );
        } catch (Throwable exception) {
            // A broken/partial fingerprint is a safe mismatch. Do not leave the
            // server's configuration task waiting for an answer.
            LOGGER.warn("Could not calculate Farmer's Delight registry fingerprints; the server will use a vanilla representation.", exception);
            cachedCapabilities = new ClientCapabilitiesPayload(
                    ClientCapabilitiesPayload.PROTOCOL_VERSION,
                    fdVersion, "", "", "", "", "", "", ""
            );
        }
        return cachedCapabilities;
    }
}
