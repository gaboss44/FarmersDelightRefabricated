package vectorwing.farmersdelight.compat.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Client-only entrypoint for the optional Farmer's Delight companion.
 *
 * <p>The mod metadata intentionally uses environment="*" so the integrated
 * server distribution can require this nested module. Only this client
 * entrypoint performs client work; it is never invoked on a dedicated server.</p>
 */
public final class FarmersDelightClientCompat implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("farmersdelight-client-compat");

    @Override
    public void onInitializeClient() {
        if (!FabricLoader.getInstance().isModLoaded("farmersdelight")) {
            LOGGER.warn("Farmer's Delight Client Compatibility is installed without Farmer's Delight; no compatibility features will be activated.");
            return;
        }

        LOGGER.info("Farmer's Delight client companion loaded. Configuration-phase capability negotiation will be initialized here.");
    }
}
