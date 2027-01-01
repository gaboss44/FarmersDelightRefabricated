package vectorwing.farmersdelight.common.utility;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.level.ServerPlayer;
import vectorwing.farmersdelight.compat.protocol.VisualProfile;
import vectorwing.farmersdelight.compat.protocol.VisualProfileConnection;
import vectorwing.farmersdelight.compat.protocol.VisualProfileSession;

/** Compatibility decisions that keep optional Polymer linkage out of FD core classes. */
public final class FarmerDelightCompatibility {
    private FarmerDelightCompatibility() {
    }

    public static boolean needsVanillaCookingPotMenu(ServerPlayer player) {
        FabricLoader loader = FabricLoader.getInstance();
        if (!loader.isModLoaded("polymer-core")
                || !loader.isModLoaded("polymer-blocks")
                || !loader.isModLoaded("polymer-resource-pack")
                || !loader.isModLoaded("polymer-resource-pack-extras")
                || !loader.isModLoaded("polymer-virtual-entity")
                || !loader.isModLoaded("factorytools")) {
            return false;
        }

        if (player.connection instanceof VisualProfileConnection connection) {
            VisualProfileSession session = connection.farmersDelight$getVisualProfileSession();
            return session != null && session.profile() != VisualProfile.NATIVE;
        }
        return true;
    }
}
