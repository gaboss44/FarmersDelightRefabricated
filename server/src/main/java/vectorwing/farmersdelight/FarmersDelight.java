package vectorwing.farmersdelight;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.gamerules.GameRules;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import vectorwing.farmersdelight.common.Configuration;
import vectorwing.farmersdelight.common.block.CuttingBoardBlock;
import vectorwing.farmersdelight.common.block.RichSoilBlock;
import vectorwing.farmersdelight.common.block.entity.CookingPotBlockEntity;
import vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity;
import vectorwing.farmersdelight.common.crafting.condition.VanillaCrateEnabledCondition;
import vectorwing.farmersdelight.common.crafting.ingredient.ItemAbilityIngredient;
import vectorwing.farmersdelight.common.event.CommonModBusEvents;
import vectorwing.farmersdelight.common.item.DogFoodItem;
import vectorwing.farmersdelight.common.item.HorseFeedItem;
import vectorwing.farmersdelight.common.item.KnifeItem;
import vectorwing.farmersdelight.common.network.ModNetworking;
import vectorwing.farmersdelight.common.network.payload.SendNaturalRegenerationValuePayload;
import vectorwing.farmersdelight.common.registry.*;
import vectorwing.farmersdelight.common.world.VillageStructures;
import vectorwing.farmersdelight.refabricated.CanItemPerformAbility;
import vectorwing.farmersdelight.refabricated.CompostableHelper;
import vectorwing.farmersdelight.refabricated.LootModificationEvents;
import vectorwing.farmersdelight.compat.polymer.ClientVisualProfileProvider;
import vectorwing.farmersdelight.compat.polymer.PolymerContentRegistry;
import vectorwing.farmersdelight.compat.protocol.ClientCapabilitiesInitializer;

public class FarmersDelight implements ModInitializer
{
	public static final String MODID = "farmersdelight";
	public static final Logger LOGGER = LoggerFactory.getLogger(FarmersDelight.class);

	public static Identifier id(String name) {
		return Identifier.fromNamespaceAndPath(MODID, name);
	}

    private static boolean hasPolymerSupport() {
        FabricLoader loader = FabricLoader.getInstance();
        return loader.isModLoaded("polymer-core")
                && loader.isModLoaded("polymer-blocks")
                && loader.isModLoaded("polymer-resource-pack")
                && loader.isModLoaded("polymer-resource-pack-extras")
                && loader.isModLoaded("polymer-virtual-entity")
                && loader.isModLoaded("factorytools");
    }

	@Override
	public void onInitialize() {
        ClientCapabilitiesInitializer.registerPayloadTypes();
        if (hasPolymerSupport()) PolymerContentRegistry.initializeResources();
		Configuration.touch();

		ModSounds.touch();
		ModBlocks.touch();
		ModItems.touch();
		ModEffects.touch();
		ModParticleTypes.touch();
		ModDataComponents.touch();
		ModEntityTypes.touch();
		ModBlockEntityTypes.touch();
		ModMenuTypes.touch();
		ModRecipeTypes.touch();
		ModRecipeSerializers.touch();
        ModBiomeFeatures.touch();
		ModAdvancements.touch();
		ModPlacementModifiers.touch();
		ModLootFunctions.touch();
		ModCreativeTabs.touch();

		VillageStructures.init();
		CommonModBusEvents.init();

		RegistryAliases.addRegistryAliases();

		// new stuff
		VanillaCrateEnabledCondition.init();
		LootModificationEvents.init();
		ModBiomeModifiers.init();
		CookingPotBlockEntity.init();
		CuttingBoardBlock.init();
		CuttingBoardBlockEntity.init();
		DogFoodItem.init();
		HorseFeedItem.init();
		KnifeItem.init();
		ModNetworking.init();
		RichSoilBlock.init();
		CanItemPerformAbility.init();
		ItemAbilityIngredient.touch();
		ModConsumeEffectTypes.touch();
		ModRecipeDisplays.touch();
		ModRecipeBookCategories.touch();

		CompostableHelper.apply();

		// Polymer is optional for the client distribution but enables vanilla-player compatibility on servers.
        if (hasPolymerSupport()) ClientVisualProfileProvider.register();

		ServerPlayerEvents.JOIN.register(serverPlayer ->
				ServerPlayNetworking.send(serverPlayer, new SendNaturalRegenerationValuePayload(serverPlayer.level().getGameRules().get(GameRules.NATURAL_HEALTH_REGENERATION))));

        // Synchronize recipe serializers for JEI/RRV/other recipe viewers
        RecipeSynchronization.synchronizeRecipeSerializer(ModRecipeSerializers.COOKING.get());
        RecipeSynchronization.synchronizeRecipeSerializer(ModRecipeSerializers.CUTTING.get());
		RecipeSynchronization.synchronizeRecipeSerializer(ModRecipeSerializers.DOUGH.get());
	}
}
