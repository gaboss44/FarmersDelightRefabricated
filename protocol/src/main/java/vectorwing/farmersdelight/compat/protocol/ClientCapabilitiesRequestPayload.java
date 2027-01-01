package vectorwing.farmersdelight.compat.protocol;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** A server request for the optional FD client capability report. */
public record ClientCapabilitiesRequestPayload() implements CustomPacketPayload {
    public static final Type<ClientCapabilitiesRequestPayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath("farmersdelight_compat_protocol", "client_capabilities_request")
    );

    public static final StreamCodec<FriendlyByteBuf, ClientCapabilitiesRequestPayload> CODEC =
            StreamCodec.unit(new ClientCapabilitiesRequestPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
