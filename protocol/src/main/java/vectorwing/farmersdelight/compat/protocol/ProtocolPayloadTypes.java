package vectorwing.farmersdelight.compat.protocol;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

/**
 * Shared registration for both ends of the configuration protocol.
 * This class intentionally has no client-only Fabric API references so it
 * can be safely initialized by a dedicated server.
 */
public final class ProtocolPayloadTypes {
    private static boolean registered;

    private ProtocolPayloadTypes() {
    }

    public static synchronized void register() {
        if (registered) {
            return;
        }

        PayloadTypeRegistry.serverboundConfiguration().register(
                ClientCapabilitiesPayload.TYPE, ClientCapabilitiesPayload.CODEC
        );
        PayloadTypeRegistry.clientboundConfiguration().register(
                ClientCapabilitiesRequestPayload.TYPE, ClientCapabilitiesRequestPayload.CODEC
        );
        registered = true;
    }
}
