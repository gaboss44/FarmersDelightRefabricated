package vectorwing.farmersdelight.compat.polymer;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import vectorwing.farmersdelight.common.block.*;
import vectorwing.farmersdelight.common.block.state.CanvasSign;
import vectorwing.farmersdelight.common.item.RottenTomatoItem;

import java.util.List;
import java.util.Map;
import java.util.Set;

/** Explicit vanilla equivalents for clients that cannot decode FD registries. */
public final class VanillaProxyFallbacks {
    private static final Set<String> PLATED_MEALS = Set.of(
            "roast_chicken", "stuffed_pumpkin", "honey_glazed_ham",
            "shepherds_pie", "gleaming_salad"
    );

    private static final Map<String, Block> BLOCK_CARRIERS = Map.ofEntries(
            Map.entry("stove", Blocks.BRICKS),
            Map.entry("cooking_pot", Blocks.PLAYER_HEAD),
            Map.entry("skillet", Blocks.OAK_TRAPDOOR),
            Map.entry("cutting_board", Blocks.OAK_TRAPDOOR),
            Map.entry("wooden_basket", Blocks.BARREL),
            Map.entry("bamboo_basket", Blocks.BARREL),
            Map.entry("oak_cabinet", Blocks.BARREL),
            Map.entry("spruce_cabinet", Blocks.BARREL),
            Map.entry("birch_cabinet", Blocks.BARREL),
            Map.entry("jungle_cabinet", Blocks.BARREL),
            Map.entry("acacia_cabinet", Blocks.BARREL),
            Map.entry("dark_oak_cabinet", Blocks.BARREL),
            Map.entry("mangrove_cabinet", Blocks.BARREL),
            Map.entry("cherry_cabinet", Blocks.BARREL),
            Map.entry("bamboo_cabinet", Blocks.BARREL),
            Map.entry("pale_oak_cabinet", Blocks.BARREL),
            Map.entry("poplar_cabinet", Blocks.BARREL),
            Map.entry("crimson_cabinet", Blocks.BARREL),
            Map.entry("warped_cabinet", Blocks.BARREL),
            Map.entry("rope_fence_gate", Blocks.OAK_FENCE_GATE),
            Map.entry("rope_fence", Blocks.OAK_FENCE),
            Map.entry("rope", Blocks.VINE),
            Map.entry("canvas_rug", Blocks.CARPET.white()),
            Map.entry("tatami", Blocks.WOOL.white()),
            Map.entry("full_tatami_mat", Blocks.CARPET.white()),
            Map.entry("half_tatami_mat", Blocks.CARPET.white()),
            Map.entry("organic_compost", Blocks.COMPOSTER),
            Map.entry("rich_soil_farmland", Blocks.FARMLAND),
            Map.entry("rich_soil", Blocks.DIRT),
            Map.entry("safety_net", Blocks.CARPET.brown()),
            Map.entry("rice_bale", Blocks.HAY_BLOCK),
            Map.entry("straw_bale", Blocks.HAY_BLOCK),
            Map.entry("carrot_crate", Blocks.OAK_PLANKS),
            Map.entry("potato_crate", Blocks.OAK_PLANKS),
            Map.entry("beetroot_crate", Blocks.OAK_PLANKS),
            Map.entry("cabbage_crate", Blocks.OAK_PLANKS),
            Map.entry("tomato_crate", Blocks.OAK_PLANKS),
            Map.entry("onion_crate", Blocks.OAK_PLANKS),
            Map.entry("rice_bag", Blocks.WOOL.white()),
            Map.entry("rice", Blocks.KELP),
            Map.entry("rice_panicles", Blocks.WHEAT),
            Map.entry("rice_crop", Blocks.KELP),
            Map.entry("rice_crop_panicles", Blocks.WHEAT),
            Map.entry("sandy_shrub", Blocks.DEAD_BUSH),
            Map.entry("brown_mushroom_colony", Blocks.BROWN_MUSHROOM),
            Map.entry("red_mushroom_colony", Blocks.RED_MUSHROOM),
            Map.entry("wild_cabbages", Blocks.TALL_GRASS),
            Map.entry("wild_onions", Blocks.TALL_GRASS),
            Map.entry("wild_tomatoes", Blocks.TALL_GRASS),
            Map.entry("wild_carrots", Blocks.TALL_GRASS),
            Map.entry("wild_potatoes", Blocks.TALL_GRASS),
            Map.entry("wild_beetroots", Blocks.TALL_GRASS),
            Map.entry("wild_rice", Blocks.SEAGRASS),
            Map.entry("tomatoes", Blocks.POPPY),
            Map.entry("budding_tomatoes", Blocks.POPPY),
            Map.entry("tomato_crop", Blocks.POPPY),
            Map.entry("budding_tomato_crop", Blocks.POPPY),
            Map.entry("tomatoes_on_rope", Blocks.VINE),
            Map.entry("tomato_crop_on_rope", Blocks.VINE),
            Map.entry("cabbages", Blocks.WHEAT),
            Map.entry("onions", Blocks.WHEAT),
            Map.entry("cabbage_crop", Blocks.WHEAT),
            Map.entry("onion_crop", Blocks.WHEAT),
            Map.entry("straw_bed", Blocks.BED.red())
    );

    private static final Map<String, Item> ITEM_CARRIERS = Map.ofEntries(
            Map.entry("rotten_tomato", Items.SNOWBALL),
            Map.entry("milk_bottle", Items.MILK_BUCKET),
            Map.entry("hot_cocoa", Items.HONEY_BOTTLE),
            Map.entry("apple_cider", Items.HONEY_BOTTLE),
            Map.entry("melon_juice", Items.HONEY_BOTTLE),
            Map.entry("straw", Items.WHEAT),
            Map.entry("rice_panicle", Items.WHEAT),
            Map.entry("dog_food", Items.BONE),
            Map.entry("canvas", Items.PAPER),
            Map.entry("tree_bark", Items.PAPER),
            Map.entry("earthworm", Items.WHEAT_SEEDS),
            Map.entry("wooden_knife", Items.IRON_SWORD),
            Map.entry("stone_knife", Items.IRON_SWORD),
            Map.entry("flint_knife", Items.IRON_SWORD),
            Map.entry("copper_knife", Items.IRON_SWORD),
            Map.entry("iron_knife", Items.IRON_SWORD),
            Map.entry("golden_knife", Items.IRON_SWORD),
            Map.entry("diamond_knife", Items.IRON_SWORD),
            Map.entry("netherite_knife", Items.IRON_SWORD),
            Map.entry("horse_feed", Items.WHEAT),
            Map.entry("debug_pumpkin_pie", Items.PUMPKIN_PIE)
    );

    private static final List<Item> FOOD_CANDIDATES = List.of(
            Items.APPLE, Items.CARROT, Items.BAKED_POTATO, Items.BREAD, Items.COOKIE,
            Items.COOKED_CHICKEN, Items.COOKED_COD, Items.COOKED_MUTTON,
            Items.COOKED_PORKCHOP, Items.COOKED_BEEF, Items.COOKED_RABBIT,
            Items.COOKED_SALMON, Items.GOLDEN_CARROT, Items.PUMPKIN_PIE,
            Items.RABBIT_STEW, Items.MUSHROOM_STEW, Items.BEETROOT_SOUP,
            Items.SUSPICIOUS_STEW, Items.DRIED_KELP
    );

    private VanillaProxyFallbacks() { }

    public static boolean isPlatedMeal(String path) {
        return PLATED_MEALS.contains(path);
    }

    public static Item item(ItemStack sourceStack, Item sourceItem) {
        String path = BuiltInRegistries.ITEM.getKey(sourceItem).getPath();

        if (sourceItem instanceof RottenTomatoItem) return Items.SNOWBALL;

        // SignItem/HangingSignItem are not BlockItems; their placement analogues
        // must remain the corresponding vanilla sign item.
        if (path.endsWith("hanging_canvas_sign")) return Blocks.SPRUCE_HANGING_SIGN.asItem();
        if (path.endsWith("canvas_sign")) return Blocks.SPRUCE_SIGN.asItem();

        if (sourceItem instanceof BlockItem blockItem) {
            Block sourceBlock = blockItem.getBlock();
            if (sourceBlock instanceof FeastBlock || sourceBlock instanceof PieBlock) {
                return Items.CAKE;
            }
            // Every other placeable item shares the exact vanilla block carrier
            // chosen by block(), including SkilletItem and edible crop BlockItems.
            return block(sourceBlock).asItem();
        }

        Item explicit = ITEM_CARRIERS.get(path);
        if (explicit != null) return explicit;

        // Keep the original food and consumable components on the returned
        // stack. This carrier only supplies a vanilla item model; its food
        // properties and can-eat checks still come from FD.
        FoodProperties food = sourceStack.get(DataComponents.FOOD);
        if (food != null) return nearestFood(food);

        throw new IllegalStateException("No vanilla item carrier registered for farmersdelight:" + path
                + " (" + sourceItem.getClass().getName() + ")");
    }

    private static Item nearestFood(FoodProperties target) {
        Item best = null;
        double bestScore = Double.MAX_VALUE;
        for (Item candidate : FOOD_CANDIDATES) {
            FoodProperties food = candidate.getDefaultInstance().get(DataComponents.FOOD);
            if (food == null) continue;
            double nutrition = Math.abs(food.nutrition() - target.nutrition());
            double saturation = Math.abs(food.saturation() - target.saturation());
            double score = nutrition * 2.0 + saturation;
            if (score < bestScore) {
                best = candidate;
                bestScore = score;
            }
        }
        if (best == null) {
            throw new IllegalStateException("No vanilla food carrier candidates are available");
        }
        return best;
    }

    public static Block block(Block source) {
        String path = BuiltInRegistries.BLOCK.getKey(source).getPath();

        if (source instanceof FeastBlock || source instanceof PieBlock) return Blocks.CAKE;
        if (source instanceof StandingCanvasSignBlock) return Blocks.SPRUCE_SIGN;
        if (source instanceof WallCanvasSignBlock) return Blocks.SPRUCE_WALL_SIGN;
        if (source instanceof CeilingHangingCanvasSignBlock) return Blocks.SPRUCE_HANGING_SIGN;
        if (source instanceof WallHangingCanvasSignBlock) return Blocks.SPRUCE_WALL_HANGING_SIGN;
        if (source instanceof CanvasSign) {
            throw new IllegalStateException("Unknown CanvasSign vanilla analogue: " + path);
        }

        Block carrier = BLOCK_CARRIERS.get(path);
        if (carrier != null) return carrier;

        throw new IllegalStateException("No vanilla block carrier registered for farmersdelight:" + path
                + " (" + source.getClass().getName() + ")");
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static BlockState state(BlockState sourceState) {
        BlockState carrier = block(sourceState.getBlock()).defaultBlockState();
        for (net.minecraft.world.level.block.state.properties.Property sourceProperty : sourceState.getProperties()) {
            net.minecraft.world.level.block.state.properties.Property targetProperty =
                    carrier.getBlock().getStateDefinition().getProperty(sourceProperty.getName());
            if (targetProperty != null && targetProperty.getValueClass().equals(sourceProperty.getValueClass())) {
                Object value = sourceState.getValue(sourceProperty);
                if (targetProperty.getPossibleValues().contains(value)) {
                    carrier = carrier.setValue(targetProperty, (Comparable) value);
                }
            }
        }
        return carrier;
    }
}
