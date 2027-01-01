package vectorwing.farmersdelight.common.registry;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.fabricmc.loader.api.FabricLoader;
import vectorwing.farmersdelight.compat.polymer.PolymerContentRegistry;
import vectorwing.farmersdelight.FarmersDelight;
import vectorwing.farmersdelight.common.effect.NourishmentEffect;
import vectorwing.farmersdelight.common.effect.ComfortEffect;

public class ModEffects
{
	public static final Holder<MobEffect> NOURISHMENT = Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, FarmersDelight.id("nourishment"), new NourishmentEffect());
	public static final Holder<MobEffect> COMFORT = Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, FarmersDelight.id("comfort"), new ComfortEffect());

	public static void register() {
	}

	public static void touch() {
        FabricLoader loader = FabricLoader.getInstance();
        if (loader.isModLoaded("polymer-core")
                && loader.isModLoaded("polymer-blocks")
                && loader.isModLoaded("polymer-resource-pack")
                && loader.isModLoaded("polymer-resource-pack-extras")
                && loader.isModLoaded("polymer-virtual-entity")
                && loader.isModLoaded("factorytools")) {
            PolymerContentRegistry.registerEffect(NOURISHMENT.value(), MobEffects.SATURATION.value());
            PolymerContentRegistry.registerEffect(COMFORT.value(), MobEffects.REGENERATION.value());
        }
	}
}
