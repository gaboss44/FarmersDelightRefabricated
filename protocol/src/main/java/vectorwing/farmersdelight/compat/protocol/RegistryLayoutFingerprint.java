package vectorwing.farmersdelight.compat.protocol;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Fingerprints IDs referenced by network packets, including the global block
 * state map and FD registries used for menus, recipes, sounds and consume effects.
 */
public final class RegistryLayoutFingerprint {
    private RegistryLayoutFingerprint() {
    }

    public static String blocks() {
        return combine(calculate(BuiltInRegistries.BLOCK, "farmersdelight"), blockStates());
    }

    public static String items() {
        return calculate(BuiltInRegistries.ITEM, "farmersdelight");
    }

    public static String dataComponents() {
        return calculate(BuiltInRegistries.DATA_COMPONENT_TYPE, "minecraft", "farmersdelight");
    }

    public static String blockEntityTypes() {
        return calculate(BuiltInRegistries.BLOCK_ENTITY_TYPE, "farmersdelight");
    }

    public static String entityTypes() {
        return calculate(BuiltInRegistries.ENTITY_TYPE, "farmersdelight");
    }

    public static String particles() {
        return calculate(BuiltInRegistries.PARTICLE_TYPE, "farmersdelight");
    }

    public static String auxiliary() {
        return combine(
                calculate(BuiltInRegistries.SOUND_EVENT, "farmersdelight"),
                calculate(BuiltInRegistries.MOB_EFFECT, "farmersdelight"),
                calculate(BuiltInRegistries.CONSUME_EFFECT_TYPE, "farmersdelight"),
                calculate(BuiltInRegistries.ENCHANTMENT_EFFECT_COMPONENT_TYPE, "farmersdelight"),
                calculate(BuiltInRegistries.MENU, "farmersdelight"),
                calculate(BuiltInRegistries.RECIPE_SERIALIZER, "farmersdelight"),
                calculate(BuiltInRegistries.RECIPE_TYPE, "farmersdelight"),
                calculate(BuiltInRegistries.RECIPE_DISPLAY, "farmersdelight"),
                calculate(BuiltInRegistries.RECIPE_BOOK_CATEGORY, "farmersdelight"),
                calculate(BuiltInRegistries.CREATIVE_MODE_TAB, "farmersdelight"),
                calculate(BuiltInRegistries.FEATURE_TYPE, "farmersdelight"),
                calculate(BuiltInRegistries.PLACEMENT_MODIFIER_TYPE, "farmersdelight"),
                calculate(BuiltInRegistries.LOOT_FUNCTION_TYPE, "farmersdelight"),
                calculate(BuiltInRegistries.LOOT_CONDITION_TYPE, "farmersdelight"),
                calculate(BuiltInRegistries.TRIGGER_TYPES, "farmersdelight")
        );
    }

    private static String blockStates() {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            append(digest, "minecraft:block_state");
            int count = 0;

            for (BlockState state : Block.BLOCK_STATE_REGISTRY) {
                Identifier blockId = BuiltInRegistries.BLOCK.getKey(state.getBlock());
                if (matches(blockId, "farmersdelight")) {
                    count++;
                }
            }
            append(digest, Integer.toString(count));

            for (BlockState state : Block.BLOCK_STATE_REGISTRY) {
                Identifier blockId = BuiltInRegistries.BLOCK.getKey(state.getBlock());
                if (matches(blockId, "farmersdelight")) {
                    append(digest, blockId.toString());
                    append(digest, Integer.toString(Block.BLOCK_STATE_REGISTRY.getId(state)));
                    append(digest, state.toString());
                }
            }
            return HexFormat.of().formatHex(digest.digest());
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is required by the Java runtime", exception);
        }
    }

    private static <T> String calculate(Registry<T> registry, String... namespaces) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            append(digest, registry.key().identifier().toString());

            int count = 0;
            for (T entry : registry) {
                if (matches(registry.getKey(entry), namespaces)) {
                    count++;
                }
            }
            append(digest, Integer.toString(count));

            for (T entry : registry) {
                Identifier id = registry.getKey(entry);
                if (matches(id, namespaces)) {
                    append(digest, id.toString());
                    append(digest, Integer.toString(registry.getId(entry)));
                }
            }
            return HexFormat.of().formatHex(digest.digest());
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is required by the Java runtime", exception);
        }
    }

    private static boolean matches(Identifier id, String... namespaces) {
        if (id == null) {
            return false;
        }
        for (String namespace : namespaces) {
            if (namespace.equals(id.getNamespace())) {
                return true;
            }
        }
        return false;
    }

    private static String combine(String... values) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            for (int index = 0; index < values.length; index++) {
                append(digest, Integer.toString(index));
                append(digest, values[index]);
            }
            return HexFormat.of().formatHex(digest.digest());
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is required by the Java runtime", exception);
        }
    }

    private static void append(MessageDigest digest, String value) {
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        digest.update(ByteBuffer.allocate(Integer.BYTES).putInt(bytes.length).array());
        digest.update(bytes);
    }
}
