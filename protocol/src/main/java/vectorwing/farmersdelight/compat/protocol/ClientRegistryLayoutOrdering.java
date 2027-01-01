package vectorwing.farmersdelight.compat.protocol;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

/** Aligns client built-in registry IDs with the server's Polymer server-entry ordering. */
public final class ClientRegistryLayoutOrdering {
    private ClientRegistryLayoutOrdering() {
    }

    public static void reorderClientRegistries() {
        for (Registry<?> registry : BuiltInRegistries.REGISTRY) {
            if (registry instanceof ClientRegistryLayoutAccess access) {
                access.farmersdelight$moveNamespaceToEnd("farmersdelight");
            }
        }
    }
}
