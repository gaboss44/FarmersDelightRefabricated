package vectorwing.farmersdelight.compat.polymer;

import com.mojang.serialization.Codec;
import eu.pb4.polymer.core.api.utils.PolymerSyncedObject;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/** Allows original FD component IDs only for registry-compatible native clients. */
public record PolymerDataComponentType<T>(DataComponentType<T> delegate)
        implements DataComponentType<T>, PolymerSyncedObject<DataComponentType<?>> {
    @Override public Codec<T> codec() { return delegate.codec(); }
    @Override public boolean ignoreSwapAnimation() { return delegate.ignoreSwapAnimation(); }
    @Override public StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec() { return delegate.streamCodec(); }

    @Override
    public DataComponentType<?> getPolymerReplacement(DataComponentType<?> original, PacketContext context) {
        return original;
    }

    @Override
    public boolean canSyncRawToClient(PacketContext context) {
        return ClientVisualProfileProvider.hasNativeItemCompatibility(context);
    }
}
