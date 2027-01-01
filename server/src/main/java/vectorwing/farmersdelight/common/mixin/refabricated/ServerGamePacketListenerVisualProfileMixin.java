package vectorwing.farmersdelight.common.mixin.refabricated;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import vectorwing.farmersdelight.compat.protocol.VisualProfileConnection;
import vectorwing.farmersdelight.compat.protocol.VisualProfileSession;
import net.minecraft.server.network.ServerGamePacketListenerImpl;

/** Connection-local immutable result copied from CONFIGURATION metadata. */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerVisualProfileMixin implements VisualProfileConnection {
    @Unique
    private VisualProfileSession farmersDelight$visualProfileSession;

    @Override
    public VisualProfileSession farmersDelight$getVisualProfileSession() {
        return farmersDelight$visualProfileSession;
    }

    @Override
    public void farmersDelight$setVisualProfileSession(VisualProfileSession session) {
        if (farmersDelight$visualProfileSession == null) {
            farmersDelight$visualProfileSession = session;
        }
    }
}
