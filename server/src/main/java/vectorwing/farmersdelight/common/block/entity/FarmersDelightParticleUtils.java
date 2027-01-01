package vectorwing.farmersdelight.common.block.entity;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

/** Broadcasts server-side block-entity particles while keeping client prediction local. */
public final class FarmersDelightParticleUtils {
    private FarmersDelightParticleUtils() {
    }

    public static void send(Level level, ParticleOptions particle,
                     double x, double y, double z,
                     double velocityX, double velocityY, double velocityZ) {
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(particle, x, y, z, 0,
                    velocityX, velocityY, velocityZ, 1.0D);
        } else {
            level.addParticle(particle, x, y, z, velocityX, velocityY, velocityZ);
        }
    }
}
