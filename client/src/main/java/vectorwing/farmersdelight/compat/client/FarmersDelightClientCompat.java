package vectorwing.farmersdelight.compat.client;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import vectorwing.farmersdelight.compat.protocol.ClientCapabilitiesInitializer;

/** Client companion for players using the unmodified Farmer's Delight jar. */
public final class FarmersDelightClientCompat implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("farmersdelight-client-compat");

    @Override
    public void onInitializeClient() {
        ClientCapabilitiesInitializer.register();
        LOGGER.info("Farmer's Delight compatibility companion initialized; capability negotiation is ready for CONFIGURATION.");
    }
}
