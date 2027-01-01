package vectorwing.farmersdelight.compat.protocol.mixin;

import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.Reference2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import vectorwing.farmersdelight.compat.protocol.ClientRegistryLayoutAccess;

import java.util.ArrayList;
import java.util.List;

/**
 * Keeps FD entries at the same tail position on clients using the original
 * mod plus this companion, even when Polymer's RSM is not installed client-side.
 * The server marks these entries as server-only and Polymer RSM performs the
 * equivalent stable partition before the server starts.
 */
@Mixin(MappedRegistry.class)
public abstract class MappedRegistryClientLayoutMixin<T> implements ClientRegistryLayoutAccess {
    @Shadow @Final private ObjectList<Holder.Reference<T>> byId;
    @Shadow @Final private Reference2IntMap<T> toId;

    @Unique
    private boolean farmersdelight$layoutReordered;

    @Override
    @SuppressWarnings("unchecked")
    public void farmersdelight$moveNamespaceToEnd(String namespace) {
        if (farmersdelight$layoutReordered) {
            return;
        }
        farmersdelight$layoutReordered = true;

        Registry<T> registry = (Registry<T>) (Object) this;
        if (BuiltInRegistries.REGISTRY.getValue(registry.key().identifier()) != registry) {
            return;
        }

        List<Holder.Reference<T>> regular = new ArrayList<>(byId.size());
        List<Holder.Reference<T>> target = new ArrayList<>();
        for (Holder.Reference<T> holder : byId) {
            if (namespace.equals(registry.getKey(holder.value()).getNamespace())) {
                target.add(holder);
            } else {
                regular.add(holder);
            }
        }
        if (target.isEmpty()) {
            return;
        }

        byId.clear();
        byId.addAll(regular);
        byId.addAll(target);

        toId.clear();
        for (int index = 0; index < byId.size(); index++) {
            toId.put(byId.get(index).value(), index);
        }
    }
}
