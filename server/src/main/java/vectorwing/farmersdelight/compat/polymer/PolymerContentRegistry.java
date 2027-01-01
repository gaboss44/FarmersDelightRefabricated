package vectorwing.farmersdelight.compat.polymer;

import eu.pb4.factorytools.api.block.FactoryBlock;
import eu.pb4.factorytools.api.block.model.generic.BlockStateModelManager;
import eu.pb4.polymer.core.api.block.PolymerBlock;
import eu.pb4.polymer.core.api.block.PolymerBlockUtils;
import eu.pb4.polymer.core.api.entity.PolymerEntity;
import eu.pb4.polymer.core.api.entity.PolymerEntityUtils;
import eu.pb4.polymer.core.api.item.PolymerCreativeModeTabUtils;
import eu.pb4.polymer.core.api.item.PolymerItem;
import eu.pb4.polymer.core.api.item.PolymerItemUtils;
import eu.pb4.polymer.core.api.other.PolymerComponent;
import eu.pb4.polymer.core.api.other.PolymerConsumeEffect;
import eu.pb4.polymer.core.api.other.PolymerParticleType;
import eu.pb4.polymer.core.api.utils.PolymerSyncedObject;
import eu.pb4.polymer.resourcepack.api.PolymerResourcePackUtils;
import eu.pb4.polymer.resourcepack.extras.api.ResourcePackExtras;
import eu.pb4.polymer.virtualentity.api.BlockWithElementHolder;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.consume_effects.ConsumeEffect;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import vectorwing.farmersdelight.FarmersDelight;
import vectorwing.farmersdelight.common.entity.RottenTomatoEntity;
import vectorwing.farmersdelight.compat.polymer.block.BlockAdapterFactory;
import vectorwing.farmersdelight.compat.polymer.block.ClientBlockModelCarrierRegistry;
import vectorwing.farmersdelight.compat.polymer.item.PolyBaseItem;

import java.util.List;

/** Registration-time Polymer integration; no Mixin or post-registration scan is needed. */
public final class PolymerContentRegistry {
    private static boolean resourcesInitialized;

    private PolymerContentRegistry() { }

    public static boolean isAvailable() {
        return FabricLoader.getInstance().isModLoaded("polymer-core")
                && FabricLoader.getInstance().isModLoaded("polymer-blocks")
                && FabricLoader.getInstance().isModLoaded("polymer-resource-pack")
                && FabricLoader.getInstance().isModLoaded("polymer-resource-pack-extras")
                && FabricLoader.getInstance().isModLoaded("polymer-virtual-entity")
                && FabricLoader.getInstance().isModLoaded("factorytools");
    }

    public static synchronized void initializeResources() {
        if (!isAvailable() || resourcesInitialized) return;
        PolymerResourcePackUtils.addModAssets(FarmersDelight.MODID);
        ResourcePackExtras.forDefault().addBridgedModelsFolder(FarmersDelight.id("block"));
        ResourcePackExtras.forDefault().addBridgedModelsFolder(FarmersDelight.id("item"));
        resourcesInitialized = true;
    }

    public static void registerBlock(Block block, Identifier id) {
        FactoryBlock adapter = BlockAdapterFactory.create(block, id);
        adapter = BlockAdapterFactory.withVanillaCarrier(block, adapter);
        PolymerBlock.registerOverlay(block, adapter);
        BlockWithElementHolder.registerOverlay(block, adapter);
        BlockStateModelManager.addBlock(id, block);
        ClientBlockModelCarrierRegistry.register(block, id, adapter);
    }

    public static void registerItem(Item item) {
        PolymerItem.registerOverlay(item, new PolyBaseItem(item));
    }

    public static void registerParticle(ParticleType<?> type, String name) {
        PolymerParticleType.setOverlay(type, (options, context) ->
                ClientVisualProfileProvider.hasNativeParticleCompatibility(context)
                        ? options : ParticleProxyFallbacks.get(name, context));
    }

    public static void registerEntity(EntityType<?> type, String name) {
        if (!"rotten_tomato".equals(name)) {
            throw new IllegalStateException("Missing vanilla entity carrier for farmersdelight:" + name);
        }

        @SuppressWarnings("unchecked")
        EntityType<RottenTomatoEntity> tomatoType = (EntityType<RottenTomatoEntity>) (EntityType<?>) type;
        PolymerEntityUtils.registerOverlay(tomatoType, (RottenTomatoEntity entity) -> new PolymerEntity() {
            @Override
            public EntityType<?> getPolymerEntityType(PacketContext context) {
                return ClientVisualProfileProvider.hasNativeEntityCompatibility(context)
                        ? entity.getType() : net.minecraft.world.entity.EntityTypes.SNOWBALL;
            }

            @Override
            @SuppressWarnings({"rawtypes", "unchecked"})
            public void modifyRawTrackedData(List<SynchedEntityData.DataValue<?>> data, ServerPlayer player, boolean initial) {
                if (ClientVisualProfileProvider.hasNativeEntityCompatibility(player)) return;
                PacketContext context = player.connection.getPacketContext();
                HolderLookup.Provider lookup = player.registryAccess();
                for (int i = 0; i < data.size(); i++) {
                    SynchedEntityData.DataValue<?> value = data.get(i);
                    if (value.value() instanceof ItemStack stack && !stack.isEmpty()) {
                        ItemStack mapped = PolymerItemUtils.getPolymerItemStack(stack, context, lookup);
                        data.set(i, new SynchedEntityData.DataValue(value.id(), value.serializer(), mapped));
                    }
                }
            }
        });
    }

    public static void registerBlockEntity(BlockEntityType<?> type, String name) {
        PolymerBlockUtils.registerBlockEntity(type, (original, context) -> {
            if (ClientVisualProfileProvider.hasNativeBlockEntityCompatibility(context)) return original;
            if ("canvas_sign".equals(name)) {
                return BuiltInRegistries.BLOCK_ENTITY_TYPE.getValue(Identifier.fromNamespaceAndPath("minecraft", "sign"));
            }
            if ("hanging_canvas_sign".equals(name)) {
                return BuiltInRegistries.BLOCK_ENTITY_TYPE.getValue(Identifier.fromNamespaceAndPath("minecraft", "hanging_sign"));
            }
            return null;
        });
    }

    public static void registerSound(SoundEvent sound, String name) {
        PolymerSyncedObject.setSyncedObject(BuiltInRegistries.SOUND_EVENT, sound, (original, context) ->
                ClientVisualProfileProvider.getVisualProfile(context) == vectorwing.farmersdelight.compat.protocol.VisualProfile.NATIVE
                        || ClientVisualProfileProvider.usesPolymerPack(context)
                        ? original : VanillaSoundFallbacks.get(name));
    }

    public static void registerEffect(MobEffect effect, MobEffect vanillaEquivalent) {
        PolymerSyncedObject.setSyncedObject(BuiltInRegistries.MOB_EFFECT, effect, (original, context) ->
                ClientVisualProfileProvider.getVisualProfile(context) == vectorwing.farmersdelight.compat.protocol.VisualProfile.NATIVE
                        ? original : vanillaEquivalent);
    }

    public static void registerComponent(DataComponentType<?> component) {
        PolymerComponent.registerDataComponent(component);
    }

    public static void registerEnchantmentComponent(DataComponentType<?> component) {
        PolymerComponent.registerEnchantmentEffectComponent(component);
    }

    public static void registerConsumeEffect(ConsumeEffect.Type<?> type) {
        PolymerConsumeEffect.registerConsumeEffect(type);
    }

    public static void registerCreativeTab(CreativeModeTab tab, Identifier id) {
        PolymerCreativeModeTabUtils.registerPolymerCreativeModeTab(id, tab);
    }

    public static void registerRecipeDisplay(RecipeDisplay.Type<?> type) {
        PolymerSyncedObject.setSyncedObject(BuiltInRegistries.RECIPE_DISPLAY, type, (original, context) ->
                ClientVisualProfileProvider.getVisualProfile(context) == vectorwing.farmersdelight.compat.protocol.VisualProfile.NATIVE
                        ? original : null);
    }
}
