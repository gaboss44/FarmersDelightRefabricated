package vectorwing.farmersdelight.common.mixin.refabricated;

import eu.pb4.polymer.rsm.api.RegistrySyncUtils;
import net.minecraft.core.Holder;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.RegistrationInfo;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Keep FD-only static registry entries server-side for vanilla connections.
 * Only built-in registries are affected; datapack/world registries are untouched.
 */
@Mixin(MappedRegistry.class)
public abstract class FarmersDelightRegistrySyncMixin<T> {
    @Inject(method = "register", at = @At("RETURN"))
    private void farmersDelight$markServerEntry(ResourceKey<T> key, T value,
                                                 RegistrationInfo info,
                                                 CallbackInfoReturnable<Holder.Reference<T>> cir) {
        if (!"farmersdelight".equals(key.identifier().getNamespace())) {
            return;
        }
        @SuppressWarnings("unchecked")
        Registry<T> registry = (Registry<T>) (Object) this;
        if (BuiltInRegistries.REGISTRY.getValue(registry.key().identifier()) == registry) {
            RegistrySyncUtils.setServerEntry(registry, value);
        }
    }
}
