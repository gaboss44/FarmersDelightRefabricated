package vectorwing.farmersdelight.compat.polymer;

import vectorwing.farmersdelight.FarmersDelight;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;

/**
 * Native particles remain untouched. Legacy clients receive a vanilla particle,
 * or an item particle using the Farmer's Delight sprite as an item model when
 * the Polymer resource pack is loaded.
 */
public final class ParticleProxyFallbacks {
    private ParticleProxyFallbacks() {
    }

    public static ParticleOptions get(String particlePath, PacketContext context) {
        if (!ClientVisualProfileProvider.usesPolymerPack(context)) {
            return vanillaFallback(particlePath);
        }

        String texture = switch (particlePath) {
            case "star" -> "star";
            case "steam" -> "steam_0";
            case "sparkle" -> "sparkle_0";
            default -> throw new IllegalStateException("Unmapped Farmer's Delight particle " + particlePath);
        };

        ItemStack carrier = new ItemStack(Items.PAPER);
        carrier.set(DataComponents.ITEM_MODEL,
                Identifier.fromNamespaceAndPath(FarmersDelight.MODID, "particle/" + particlePath));
        return new ItemParticleOption(ParticleTypes.ITEM, new ItemStackTemplate(carrier.typeHolder(), carrier.getCount(), carrier.getComponentsPatch()));
    }

    public static ParticleOptions vanillaFallback(String particlePath) {
        return switch (particlePath) {
            case "star" -> ParticleTypes.FIREWORK;
            case "steam" -> ParticleTypes.CLOUD;
            case "sparkle" -> ParticleTypes.HAPPY_VILLAGER;
            default -> ParticleTypes.POOF;
        };
    }
}
