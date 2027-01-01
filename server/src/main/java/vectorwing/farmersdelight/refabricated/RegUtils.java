package vectorwing.farmersdelight.refabricated;

import com.mojang.serialization.MapCodec;
import net.minecraft.advancements.triggers.CriterionTrigger;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.consume_effects.ConsumeEffect;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import vectorwing.farmersdelight.FarmersDelight;
import net.fabricmc.loader.api.FabricLoader;
import vectorwing.farmersdelight.compat.polymer.PolymerContentRegistry;
import vectorwing.farmersdelight.compat.polymer.PolymerDataComponentType;
import vectorwing.farmersdelight.compat.polymer.ClientVisualProfileProvider;
import eu.pb4.polymer.core.api.utils.PolymerSyncedObject;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class RegUtils {
    private static boolean polymerAvailable() {
        FabricLoader loader = FabricLoader.getInstance();
        return loader.isModLoaded("polymer-core") && loader.isModLoaded("polymer-blocks")
                && loader.isModLoaded("polymer-resource-pack")
                && loader.isModLoaded("polymer-resource-pack-extras")
                && loader.isModLoaded("polymer-virtual-entity")
                && loader.isModLoaded("factorytools");
    }


    public static <R, T extends R> Supplier<T> register(String name, Supplier<T> supplier, Registry<R> reg) {
        T object = supplier.get();
        Registry.register(reg, FarmersDelight.id(name), object);
        return () -> object;
    }

    public static <B extends EntityType<?>> Supplier<B> regEntity(ResourceKey<EntityType<?>> key, Supplier<B> supplier) {
	    B object = supplier.get();
	    Registry.register(BuiltInRegistries.ENTITY_TYPE, key.identifier(), object);
        if (polymerAvailable()) PolymerContentRegistry.registerEntity(object, key.identifier().getPath());
	    return () -> object;
    }

    public static <B extends MenuType<?>> Supplier<B> regMenu(String name, Supplier<B> supplier) {
        return register(name, supplier, BuiltInRegistries.MENU);
    }

	public static <B extends PlacementModifier> Supplier<MapCodec<B>> regPlacementMod(String name, MapCodec<B> value) {
		Supplier<MapCodec<B>> supp = () -> Registry.register(BuiltInRegistries.PLACEMENT_MODIFIER_TYPE, FarmersDelight.id(name), value);
		supp.get();
		return supp;
	}

	public static <B extends RecipeSerializer<?>> Supplier<B> regRecipeSerializer(String name, Supplier<B> supplier) {
        return register(name, supplier, BuiltInRegistries.RECIPE_SERIALIZER);
    }

    public static <B extends RecipeType<?>> Supplier<B> regRecipe(String name, Supplier<B> supplier) {
        return register(name, supplier, BuiltInRegistries.RECIPE_TYPE);
    }

    public static <B extends ParticleType<?>> Supplier<B> regParticle(String name, Supplier<B> supplier) {
        Supplier<B> result = register(name, supplier, BuiltInRegistries.PARTICLE_TYPE);
        if (polymerAvailable()) PolymerContentRegistry.registerParticle(result.get(), name);
        return result;
    }

    public static <B extends SoundEvent> Supplier<B> regSound(String name, Supplier<B> supplier) {
        Supplier<B> result = register(name, supplier, BuiltInRegistries.SOUND_EVENT);
        if (polymerAvailable()) PolymerContentRegistry.registerSound(result.get(), name);
        return result;
    }

	public static <B extends Feature> Supplier<MapCodec<B>> regFeature(String name, MapCodec<B> value) {
		Supplier<MapCodec<B>> supp = () -> Registry.register(BuiltInRegistries.FEATURE_TYPE, FarmersDelight.id(name), value);
		supp.get();
		return supp;
	}

    public static <B extends BlockEntityType<?>> Supplier<B> regBlockEntity(String name, Supplier<B> supplier) {
        Supplier<B> result = register(name, supplier, BuiltInRegistries.BLOCK_ENTITY_TYPE);
        if (polymerAvailable()) PolymerContentRegistry.registerBlockEntity(result.get(), name);
        return result;
    }

    public static <B extends CreativeModeTab> Supplier<B> regTab(String name, Supplier<B> supplier) {
        Supplier<B> result = register(name, supplier, BuiltInRegistries.CREATIVE_MODE_TAB);
        if (polymerAvailable()) PolymerContentRegistry.registerCreativeTab(result.get(), FarmersDelight.id(name));
        return result;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static <B extends DataComponentType<?>> Supplier<B> regComponent(String name, Supplier<B> supplier) {
        DataComponentType<?> component = supplier.get();
        if (polymerAvailable()) component = new PolymerDataComponentType(component);
        B registered = (B) Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE,
                FarmersDelight.id(name), (DataComponentType) component);
        if (polymerAvailable()) PolymerContentRegistry.registerComponent(registered);
        return () -> registered;
    }

    public static <A> Supplier<DataComponentType<A>> regComponent(String name, Consumer<DataComponentType.Builder<A>> stuff) {
        DataComponentType.Builder<A> builder = DataComponentType.builder();
        stuff.accept(builder);
        DataComponentType<A> component = builder.build();
        if (polymerAvailable()) component = new PolymerDataComponentType<>(component);
        DataComponentType<A> registered = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE,
                FarmersDelight.id(name), component);
        if (polymerAvailable()) PolymerContentRegistry.registerComponent(registered);
        return () -> registered;
    }

    public static <A> Supplier<DataComponentType<A>> regEnchComponent(String name, Consumer<DataComponentType.Builder<A>> stuff) {
        DataComponentType.Builder<A> builder = DataComponentType.builder();
        stuff.accept(builder);
        DataComponentType<A> component = builder.build();
        if (polymerAvailable()) component = new PolymerDataComponentType<>(component);
        DataComponentType<A> registered = Registry.register(BuiltInRegistries.ENCHANTMENT_EFFECT_COMPONENT_TYPE,
                FarmersDelight.id(name), component);
        if (polymerAvailable()) PolymerContentRegistry.registerEnchantmentComponent(registered);
        return () -> registered;
    }

    public static <B extends MobEffect> Supplier<B> regEffect(
            String name, Supplier<B> supplier, MobEffect vanillaEquivalent) {
        Supplier<B> result = register(name, supplier, BuiltInRegistries.MOB_EFFECT);
        if (polymerAvailable()) PolymerContentRegistry.registerEffect(result.get(), vanillaEquivalent);
        return result;
    }

    /**
     * Polymer requires a deliberate vanilla status-effect equivalent. Keep the
     * old overload for non-Polymer installations, but fail early rather than
     * silently sending a custom effect to a client that cannot decode it.
     */
    @Deprecated
    public static <B extends MobEffect> Supplier<B> regEffect(String name, Supplier<B> supplier) {
        if (polymerAvailable()) {
            throw new IllegalStateException("A vanilla status-effect equivalent is required for farmersdelight:" + name);
        }
        return register(name, supplier, BuiltInRegistries.MOB_EFFECT);
    }

    public static <B extends LootItemFunction> Supplier<MapCodec<B>> regLootFunc(Identifier name, MapCodec<B> value) {
        Supplier<MapCodec<B>> supp = () -> Registry.register(BuiltInRegistries.LOOT_FUNCTION_TYPE, name, value);
        supp.get();
        return supp;
    }

    public static <B extends Item> Supplier<B> regItem(ResourceKey<Item> key, Supplier<B> supplier) {
	    B object = supplier.get();
	    Registry.register(BuiltInRegistries.ITEM, key.identifier(), object);
        if (polymerAvailable()) PolymerContentRegistry.registerItem(object);
	    return () -> object;
    }

    public static <B extends Block> Supplier<B> regBlock(ResourceKey<Block> key, Supplier<B> supplier) {
	    B object = supplier.get();
	    Registry.register(BuiltInRegistries.BLOCK, key.identifier(), object);
        if (polymerAvailable()) PolymerContentRegistry.registerBlock(object, key.identifier());
	    return () -> object;
    }

    public static <B extends CriterionTrigger<?>> Supplier<B> regTrigger(String name, Supplier<B> supplier) {
        return register(name, supplier, BuiltInRegistries.TRIGGER_TYPES);
    }

    public static <B extends LootItemCondition> Supplier<MapCodec<B>> regLootCond(String name, MapCodec<B> supplier) {
        return register(name, ()-> supplier, BuiltInRegistries.LOOT_CONDITION_TYPE);
    }

    public static <B extends RecipeBookCategory> Supplier<B> regRecipeBookCategory(String name, Supplier<B> supplier) {
        Supplier<B> result = register(name, supplier, BuiltInRegistries.RECIPE_BOOK_CATEGORY);
        if (polymerAvailable()) PolymerSyncedObject.setSyncedObject(BuiltInRegistries.RECIPE_BOOK_CATEGORY, result.get(),
                (original, context) -> ClientVisualProfileProvider.getVisualProfile(context) == vectorwing.farmersdelight.compat.protocol.VisualProfile.NATIVE
                        ? original : net.minecraft.world.item.crafting.RecipeBookCategories.CAMPFIRE);
        return result;
    }

    public static <B extends ConsumeEffect.Type<?>> Supplier<B> regConsumeEffectType(String name, Supplier<B> supplier) {
        Supplier<B> result = register(name, supplier, BuiltInRegistries.CONSUME_EFFECT_TYPE);
        if (polymerAvailable()) PolymerContentRegistry.registerConsumeEffect(result.get());
        return result;
    }

    public static <B extends RecipeDisplay.Type<?>> Supplier<B> regRecipeDisplay(String name, Supplier<B> supplier) {
        Supplier<B> result = register(name, supplier, BuiltInRegistries.RECIPE_DISPLAY);
        if (polymerAvailable()) PolymerSyncedObject.setSyncedObject(BuiltInRegistries.RECIPE_DISPLAY, result.get(),
                (original, context) -> ClientVisualProfileProvider.getVisualProfile(context) == vectorwing.farmersdelight.compat.protocol.VisualProfile.NATIVE
                        ? original : null);
        return result;
    }
}
