package vectorwing.farmersdelight.compat.protocol;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Fingerprints the registry entries that are referenced by numeric IDs in
 * packets sent to a modded client. IDs are included, not just registry keys,
 * so another mod inserting entries before FD is detected as a layout mismatch.
 */
public final class RegistryLayoutFingerprint {
    private RegistryLayoutFingerprint() {
    }

    public static String blocks() {
        return calculate(BuiltInRegistries.BLOCK, "farmersdelight");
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

    private static boolean matches(Identifier id, String[] namespaces) {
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

    private static void append(MessageDigest digest, String value) {
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        digest.update(ByteBuffer.allocate(Integer.BYTES).putInt(bytes.length).array());
        digest.update(bytes);
    }
}
