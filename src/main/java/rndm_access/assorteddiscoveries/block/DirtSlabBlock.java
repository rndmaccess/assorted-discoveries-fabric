package rndm_access.assorteddiscoveries.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import rndm_access.assorteddiscoveries.core.ModBlockTags;
import rndm_access.assorteddiscoveries.core.ModBlocks;

public class DirtSlabBlock extends SoilSlabBlock implements BonemealableBlock {
    public DirtSlabBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
        return canGrowGrass(state, level, pos);
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel serverLevel, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        BlockPos neighborPos = pos.above();
        BlockState neighborState = serverLevel.getBlockState(neighborPos);
        BlockState result = getSlabResult(serverLevel, pos).defaultBlockState()
                .setValue(TYPE, state.getValue(TYPE))
                .setValue(WATERLOGGED, state.getValue(WATERLOGGED))
                .setValue(SnowySlabBlock.SNOWY, this.isSnowCovered(state, neighborState));

        serverLevel.setBlock(pos, result, Block.UPDATE_CLIENTS);
    }

    private Block getSlabResult(ServerLevel world, BlockPos originPos) {
        BlockPos[] poses = {originPos.below(), originPos, originPos.above()};

        for (BlockPos pose : poses) {
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                BlockPos neighborPos = pose.relative(dir);
                BlockState neighborState = world.getBlockState(neighborPos);

                if (neighborState.is(ModBlockTags.MYCELIUM_SPREAD_SOURCES)) {
                    return ModBlocks.MYCELIUM_SLAB;
                } else if (neighborState.is(ModBlockTags.PODZOL_SPREAD_SOURCES)) {
                    return ModBlocks.PODZOL_SLAB;
                }
            }
        }
        return ModBlocks.GRASS_SLAB;
    }
}
