// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.world.level.block;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.FellFromLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
public class TwistingVinesBlock extends GrowingPlantHeadBlock {
    public TwistingVinesBlock(BlockBehaviour.Properties properties) {
        super((net.minecraft.world.level.block.state.BlockBehaviour.Properties) null, (net.minecraft.core.Direction) null, (net.minecraft.world.phys.shapes.VoxelShape) null, false, (double) 0);
    }
    protected int getBlocksToGrowWhenBonemealed(RandomSource random) {
        return NetherVines.getBlocksToGrowWhenBonemealed(random);
    }
    protected Block getBodyBlock() {
        return Blocks.TWISTING_VINES_PLANT;
    }
    protected boolean canGrowInto(BlockState state) {
        return NetherVines.isValidGrowthState(state);
    }
    protected FellFromLocation getFellFromLocation(BlockState state, Level level, BlockPos pos, LivingEntity mob) {
        return super.getFellFromLocation(state, level, pos, mob);
    }
}
