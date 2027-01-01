package vectorwing.farmersdelight.compat.polymer.item;

import eu.pb4.polymer.core.api.item.PolymerItem;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.consume_effects.ConsumeEffect;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import vectorwing.farmersdelight.common.block.FeastBlock;
import vectorwing.farmersdelight.common.block.PieBlock;
import vectorwing.farmersdelight.common.item.RottenTomatoItem;
import vectorwing.farmersdelight.compat.polymer.ClientVisualProfileProvider;
import vectorwing.farmersdelight.compat.polymer.VanillaProxyFallbacks;
import vectorwing.farmersdelight.compat.polymer.block.ClientBlockModelCarrierRegistry;
import vectorwing.farmersdelight.compat.protocol.VisualProfile;

import java.util.Set;

/**
 * Maps the client item type without changing server-side item behavior.
 * FOOD and CONSUMABLE are copied verbatim, so local eatability prediction uses
 * FD nutrition/always-edible rules and the server still applies the original
 * effects. The CUSTOM_DATA marker makes a no-pack proxy distinct from genuine
 * vanilla stacks with the same visible carrier.
 */
public record PolyBaseItem(Item item) implements PolymerItem {
    private static final String PROXY_MARKER = "farmersdelight:proxy_item";
    private static final Set<String> PLACEMENT_CONTEXT_PROPERTIES = Set.of(
            "facing", "horizontal_facing", "axis", "rotation", "half", "part", "shape", "hinge",
            "north", "south", "east", "west", "up", "down", "waterlogged", "occupied",
            "open", "in_wall", "hanging", "face", "attachment", "tip", "thickness",
            "type", "distance", "persistent", "unstable", "berries", "eye", "conditional",
            "disarmed", "orientation"
    );

    @Override
    public Item getPolymerItem(ItemStack stack, PacketContext context) {
        if (ClientVisualProfileProvider.hasNativeItemCompatibility(context)) return item;

        BlockState carrier = predictiveCarrier(context);
        if (carrier != null && carrier.getBlock().asItem() instanceof BlockItem carrierItem) {
            return carrierItem;
        }
        return VanillaProxyFallbacks.item(stack, item);
    }

    private BlockState predictiveCarrier(PacketContext context) {
        if (ClientVisualProfileProvider.getVisualProfile(context) != VisualProfile.POLYMER_PACK
                || !(item instanceof BlockItem source)
                || source.getBlock() instanceof FeastBlock
                || source.getBlock() instanceof PieBlock) {
            return null;
        }

        BlockState carrier = ClientBlockModelCarrierRegistry.get(source.getBlock().defaultBlockState());
        if (carrier == null || !(carrier.getBlock().asItem() instanceof BlockItem)
                || carrier.getProperties().stream().anyMatch(property ->
                PLACEMENT_CONTEXT_PROPERTIES.contains(property.getName()))) {
            return null;
        }
        return carrier;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static BlockItemStateProperties placementProperties(BlockState state) {
        BlockItemStateProperties properties = BlockItemStateProperties.EMPTY;
        for (Property property : state.getProperties()) {
            properties = properties.with(property, state);
        }
        return properties;
    }

    @Override
    public Identifier getPolymerItemModel(ItemStack stack, PacketContext context, HolderLookup.Provider lookup) {
        if (ClientVisualProfileProvider.getVisualProfile(context) != VisualProfile.POLYMER_PACK
                || ClientVisualProfileProvider.hasNativeItemCompatibility(context)) {
            return null;
        }
        Identifier model = stack.get(DataComponents.ITEM_MODEL);
        return model != null ? model : BuiltInRegistries.ITEM.getKey(item);
    }

    @Override
    public ItemStack getPolymerItemStack(ItemStack source, TooltipFlag tooltipType,
                                         PacketContext context, HolderLookup.Provider lookup) {
        if (ClientVisualProfileProvider.hasNativeItemCompatibility(context)) return source;

        ItemStack output = PolymerItem.super.getPolymerItemStack(source, tooltipType, context, lookup);
        Identifier originalId = BuiltInRegistries.ITEM.getKey(item);

        // Keep the visual carrier and its block model aligned during local
        // placement prediction for static baked block states.
        BlockState carrier = predictiveCarrier(context);
        if (carrier != null && output.getItem() instanceof BlockItem proxy
                && proxy.getBlock() == carrier.getBlock()) {
            BlockItemStateProperties properties = placementProperties(carrier);
            if (!properties.isEmpty()) output.set(DataComponents.BLOCK_STATE, properties);
        }

        // Food components drive the client's can-eat-when-full check and the
        // start/finish-consumption behavior. Never replace them with carrier food.
        FoodProperties food = source.get(DataComponents.FOOD);
        if (food != null) output.set(DataComponents.FOOD, food);
        else output.remove(DataComponents.FOOD);

        Consumable consumable = source.get(DataComponents.CONSUMABLE);
        if (consumable != null) output.set(DataComponents.CONSUMABLE, vanillaConsumable(consumable));
        else output.remove(DataComponents.CONSUMABLE);

        // Placeable pies/feasts use the cake BlockItem analogue, not an edible
        // held stack. Their server item remains the original FD BlockItem.
        if (item instanceof BlockItem blockItem
                && (blockItem.getBlock() instanceof FeastBlock || blockItem.getBlock() instanceof PieBlock)) {
            output.set(DataComponents.FOOD, null);
            output.set(DataComponents.CONSUMABLE, null);
        }

        // Keep durability/tool state on the same BlockItem analogue for Skillet,
        // and retain enchantments, attributes and names on every mapped stack.
        copyIfPresent(source, output, DataComponents.DAMAGE);
        copyIfPresent(source, output, DataComponents.MAX_DAMAGE);
        copyIfPresent(source, output, DataComponents.ENCHANTMENTS);
        copyIfPresent(source, output, DataComponents.ATTRIBUTE_MODIFIERS);
        copyIfPresent(source, output, DataComponents.TOOL);
        copyIfPresent(source, output, DataComponents.WEAPON);
        copyIfPresent(source, output, DataComponents.CUSTOM_NAME);
        copyIfPresent(source, output, DataComponents.ITEM_NAME);

        if ("farmersdelight".equals(originalId.getNamespace())) {
            if (!output.has(DataComponents.CUSTOM_NAME) && !output.has(DataComponents.ITEM_NAME)) {
                output.set(DataComponents.ITEM_NAME, Component.literal(displayName(originalId.getPath())));
            }
            CustomData.update(DataComponents.CUSTOM_DATA, output,
                    tag -> tag.putString(PROXY_MARKER, originalId.toString()));
        }
        return output;
    }

    /**
     * Vanilla clients do not have Farmer's Delight's custom ConsumeEffect.Type
     * entries. Preserve consumption timing and the vanilla effect subset;
     * the server still applies all original effects from the authoritative stack.
     */
    private static Consumable vanillaConsumable(Consumable source) {
        var vanillaEffects = source.onConsumeEffects().stream()
                .filter(effect -> {
                    Identifier effectId = BuiltInRegistries.CONSUME_EFFECT_TYPE.getKey(effect.getType());
                    return effectId != null && "minecraft".equals(effectId.getNamespace());
                })
                .toList();
        return new Consumable(
                source.consumeSeconds(),
                source.animation(),
                source.sound(),
                source.hasConsumeParticles(),
                vanillaEffects
        );
    }

    private static <T> void copyIfPresent(ItemStack source, ItemStack target,
                                          net.minecraft.core.component.DataComponentType<T> type) {
        T value = source.get(type);
        if (value != null) target.set(type, value);
        else target.remove(type);
    }

    private static String displayName(String path) {
        StringBuilder name = new StringBuilder();
        for (String word : path.split("_")) {
            if (word.isEmpty()) continue;
            if (!name.isEmpty()) name.append(' ');
            name.append(Character.toUpperCase(word.charAt(0)));
            if (word.length() > 1) name.append(word.substring(1));
        }
        return name.isEmpty() ? "Farmer's Delight item" : name.toString();
    }

    @Override
    public boolean isPolymerBlockInteraction(BlockState state, ServerPlayer player, InteractionHand hand,
                                             ItemStack stack, ServerLevel world, BlockHitResult hit,
                                             InteractionResult actionResult) {
        return item instanceof BlockItem || item instanceof RottenTomatoItem
                || BuiltInRegistries.ITEM.getKey(item).getPath().endsWith("canvas_sign");
    }

    @Override
    public boolean isIgnoringBlockInteractionPlaySoundExceptedEntity(BlockState state, ServerPlayer player,
                                                                      InteractionHand hand, ItemStack stack,
                                                                      ServerLevel world, BlockHitResult hit) {
        return !(getPolymerItem(stack, player.connection.getPacketContext()) instanceof BlockItem);
    }
}
