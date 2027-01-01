package vectorwing.farmersdelight.compat.polymer.block;

import eu.pb4.factorytools.api.block.FactoryBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.StrawBedBlock;
import net.minecraft.world.level.block.state.BlockState;
import vectorwing.farmersdelight.common.block.*;
import vectorwing.farmersdelight.common.block.state.CanvasSign;
import vectorwing.farmersdelight.compat.polymer.VanillaProxyFallbacks;
import vectorwing.farmersdelight.compat.polymer.model.CuttingBoardModel;
import vectorwing.farmersdelight.compat.polymer.model.SkilletModel;
import vectorwing.farmersdelight.compat.polymer.model.StoveModel;

import java.util.Objects;

/** Selects a Polymer adapter from the registered FD block class, not a path switch. */
public final class BlockAdapterFactory {
    private BlockAdapterFactory() { }

    public static FactoryBlock create(Block block, Identifier id) {
        Objects.requireNonNull(block, "block");
        if (block instanceof FeastBlock || block instanceof PieBlock) return CakeFoodFactoryBlock.create(block, id);
        if (block instanceof StandingCanvasSignBlock) return CanvasSignFactoryBlock.SIGN;
        if (block instanceof WallCanvasSignBlock) return CanvasSignFactoryBlock.WALL_SIGN;
        if (block instanceof CeilingHangingCanvasSignBlock) return CanvasSignFactoryBlock.HANGING_SIGN;
        if (block instanceof WallHangingCanvasSignBlock) return CanvasSignFactoryBlock.HANGING_WALL_SIGN;
        if (block instanceof CanvasSign) {
            throw new IllegalStateException("Unrecognized CanvasSign implementation " + block.getClass().getName() + " at " + id);
        }
        if (block instanceof StrawBedBlock) return StrawBedFactoryBlock.INSTANCE;
        if (block instanceof CookingPotBlock) return CookingPotFactoryBlock.INSTANCE;
        if (block instanceof CuttingBoardBlock) return BaseFactoryBlock.BOTTOM_TRAPDOOR.withModel(CuttingBoardModel::new);
        if (block instanceof SkilletBlock) return WaterloggableFactoryBlock.BOTTOM_TRAPDOOR.withModel(SkilletModel::new);
        if (block instanceof StoveBlock) return BaseFactoryBlock.BARRIER.withVanillaState(Blocks.BRICKS.defaultBlockState()).withModel(StoveModel::new).withTick(true);
        if (block instanceof RopeBlock) return BaseFactoryBlock.VINE;
        if (block instanceof FenceGateBlock) return PolymerFenceGateBlock.INSTANCE;
        if (block instanceof CrossCollisionBlock) return MapPolymerBlock.ofFenceLike(block);
        if (block instanceof SafetyNetBlock) return WaterloggableFactoryBlock.TOP_TRAPDOOR;
        if (block instanceof WildRiceBlock) return WaterloggableFactoryBlock.PLANT;
        if (block instanceof RiceBlock) return BaseFactoryBlock.KELP;

        BlockState defaultState = block.defaultBlockState();
        boolean emptyCollision = defaultState.getCollisionShape(
                eu.pb4.polymer.common.api.PolymerCommonUtils.getFakeWorld(), BlockPos.ZERO).isEmpty();
        if (emptyCollision) return BaseFactoryBlock.SAPLING;
        if (block instanceof SimpleWaterloggedBlock) return WaterloggableFactoryBlock.BARRIER;
        return BaseFactoryBlock.BARRIER;
    }

    public static FactoryBlock withVanillaCarrier(Block source, FactoryBlock adapter) {
        BlockState fallback = VanillaProxyFallbacks.block(source).defaultBlockState();
        if (adapter instanceof BaseFactoryBlock base) return base.withVanillaState(fallback);
        if (adapter instanceof WaterloggableFactoryBlock waterloggable) {
            BlockState wet = fallback;
            if (wet.hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED)) {
                wet = wet.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED, true);
            }
            return waterloggable.withVanillaStates(fallback, wet);
        }
        return adapter;
    }
}
