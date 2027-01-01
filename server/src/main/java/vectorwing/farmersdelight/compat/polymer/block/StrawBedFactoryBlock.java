package vectorwing.farmersdelight.compat.polymer.block;

import eu.pb4.polymer.blocks.api.PolymerTexturedBlock;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import vectorwing.farmersdelight.compat.polymer.ClientVisualProfileProvider;
import vectorwing.farmersdelight.compat.protocol.VisualProfile;

/** Straw bed carrier uses a vanilla bed state for prediction, outline and collision. */
public final class StrawBedFactoryBlock implements PolymerTexturedBlock, PolymerSafeBreakParticles {
    public static final StrawBedFactoryBlock INSTANCE = new StrawBedFactoryBlock();

    private StrawBedFactoryBlock() { }

    @Override
    public BlockState getPolymerBlockState(BlockState state, PacketContext context) {
        if (ClientVisualProfileProvider.hasNativeBlockCompatibility(state, context)) return state;
        if (ClientVisualProfileProvider.getVisualProfile(context) == VisualProfile.POLYMER_PACK) {
            BlockState carrier = ClientBlockModelCarrierRegistry.get(state);
            if (carrier != null) return carrier;
        }
        return vanillaCarrierState(state);
    }

    @Override
    public BlockState getPolymerBreakEventBlockState(BlockState state, PacketContext context) {
        if (ClientVisualProfileProvider.hasNativeBlockCompatibility(state, context)) return state;
        if (ClientVisualProfileProvider.getVisualProfile(context) == VisualProfile.POLYMER_PACK) {
            BlockState carrier = ClientBlockModelCarrierRegistry.get(state);
            if (carrier != null) return PolymerBreakEventCarrierGuard.mark(carrier);
        }
        return vanillaCarrierState(state);
    }

    public static BlockState vanillaCarrierState(BlockState sourceState) {
        return Blocks.BED.red().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, sourceState.getValue(HorizontalDirectionalBlock.FACING))
                .setValue(BedBlock.PART, sourceState.getValue(BedBlock.PART));
    }

    @Override
    public @Nullable eu.pb4.polymer.virtualentity.api.ElementHolder createElementHolder(
            ServerLevel world, BlockPos pos, BlockState initialBlockState) {
        return null;
    }
}
