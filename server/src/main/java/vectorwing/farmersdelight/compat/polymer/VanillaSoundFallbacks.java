package vectorwing.farmersdelight.compat.polymer;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

import java.util.Map;

/** Explicit vanilla sound equivalents; missing entries are a registration error. */
public final class VanillaSoundFallbacks {
    private static final Map<String, String> SOUND_EQUIVALENTS = Map.ofEntries(
            Map.entry("block.stove.crackle", "block.campfire.crackle"),
            Map.entry("block.cooking_pot.boil", "block.brewing_stand.brew"),
            Map.entry("block.cooking_pot.boil_soup", "block.brewing_stand.brew"),
            Map.entry("block.cutting_board.place_item", "block.wood.place"),
            Map.entry("block.cutting_board.remove_item", "block.wood.hit"),
            Map.entry("block.cutting_board.carve_tool", "block.wood.place"),
            Map.entry("block.cutting_board.knife_cut", "block.wool.break"),
            Map.entry("block.rope_fence_gate.open", "block.wooden_door.open"),
            Map.entry("block.rope_fence_gate.close", "block.wooden_door.close"),
            Map.entry("block.cabinet.open", "block.barrel.open"),
            Map.entry("block.cabinet.close", "block.barrel.close"),
            Map.entry("block.skillet.sizzle", "block.campfire.crackle"),
            Map.entry("block.skillet.add_food", "block.campfire.crackle"),
            Map.entry("item.skillet.attack.strong", "entity.player.attack.strong"),
            Map.entry("item.skillet.attack.weak", "entity.player.attack.weak"),
            Map.entry("block.tomatoes.pick_tomatoes", "block.sweet_berry_bush.pick_berries"),
            Map.entry("block.food.take_portion", "item.armor.equip_generic"),
            Map.entry("block.food.slice", "block.wool.break"),
            Map.entry("entity.rotten_tomato.throw", "entity.snowball.throw"),
            Map.entry("entity.rotten_tomato.hit", "entity.slime.attack")
    );

    private VanillaSoundFallbacks() { }

    public static SoundEvent get(String fdSoundPath) {
        String vanillaPath = SOUND_EQUIVALENTS.get(fdSoundPath);
        if (vanillaPath == null) {
            throw new IllegalStateException("No vanilla sound equivalent registered for farmersdelight:" + fdSoundPath);
        }
        SoundEvent sound = BuiltInRegistries.SOUND_EVENT.getValue(
                Identifier.fromNamespaceAndPath("minecraft", vanillaPath));
        if (sound == null) {
            throw new IllegalStateException("Vanilla sound carrier minecraft:" + vanillaPath
                    + " does not exist for farmersdelight:" + fdSoundPath);
        }
        return sound;
    }
}
