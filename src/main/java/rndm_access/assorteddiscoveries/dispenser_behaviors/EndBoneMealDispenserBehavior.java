package rndm_access.assorteddiscoveries.dispenser_behaviors;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import rndm_access.assorteddiscoveries.util.EndBoneMealHelper;

public class EndBoneMealDispenserBehavior implements DispenseBehavior {
    public static final MapCodec<EndBoneMealDispenserBehavior> CODEC = MapCodec.unit(EndBoneMealDispenserBehavior::new);

    public EndBoneMealDispenserBehavior() {}

    @Override
    public DispenseResult execute(BlockSource source, ItemStack dispensed) {
        ServerLevel level = source.level();
        BlockPos targetPos = source.pos().relative(source.state().getValue(DispenserBlock.FACING));

        if (!level.isClientSide()) {
            EndBoneMealHelper.growEnderPlants(level, targetPos);
        }
        EndBoneMealHelper.spawnEndGrowthParticles(level, targetPos.above());
        level.levelEvent(2005, targetPos, 0);

        dispensed.shrink(1);
        return DispenseResult.success(dispensed);
    }

    @Override
    public MapCodec<EndBoneMealDispenserBehavior> codec() {
        return CODEC;
    }
}