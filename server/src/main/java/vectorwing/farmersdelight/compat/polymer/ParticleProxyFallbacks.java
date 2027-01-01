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

import java.util.Map;

/**
 * Native particles remain untouched. Legacy clients receive a vanilla particle,
 * or an item particle using the Farmer's Delight sprite as an item model when
 * the Polymer resource pack is loaded.
 */
public final class ParticleProxyFallbacks {
    private static final Map<String, String> PACK_MODELS = Map.of(
            "star", "star",
            "steam", "steam",
            "sparkle", "sparkle"
    );
    private static final Map<String, ParticleOptions> VANILLA_EQUIVALENTS = Map.of(
            "star", ParticleTypes.FIREWORK,
            "steam", ParticleTypes.CLOUD,
            "sparkle", ParticleTypes.HAPPY_VILLAGER
    );

    private ParticleProxyFallbacks() {
    }

    public static ParticleOptions get(String particlePath, PacketContext context) {
        if (!ClientVisualProfileProvider.usesPolymerPack(context)) {
            return vanillaFallback(particlePath);
        }

        String model = PACK_MODELS.get(particlePath);
        if (model == null) {
            throw new IllegalStateException("Unmapped Farmer's Delight particle farmersdelight:" + particlePath);
        }

        ItemStack carrier = new ItemStack(Items.PAPER);
        carrier.set(DataComponents.ITEM_MODEL,
                Identifier.fromNamespaceAndPath(FarmersDelight.MODID, "particle/" + model));
        return new ItemParticleOption(ParticleTypes.ITEM, new ItemStackTemplate(carrier.typeHolder(), carrier.getCount(), carrier.getComponentsPatch()));
    }

    public static ParticleOptions vanillaFallback(String particlePath) {
        ParticleOptions fallback = VANILLA_EQUIVALENTS.get(particlePath);
        if (fallback == null) {
            throw new IllegalStateException("Unmapped Farmer's Delight particle farmersdelight:" + particlePath);
        }
        return fallback;
    }
}
