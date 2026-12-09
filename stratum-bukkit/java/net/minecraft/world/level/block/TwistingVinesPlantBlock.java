// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.world.level.block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.FellFromLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
public class TwistingVinesPlantBlock extends GrowingPlantBodyBlock {
    public TwistingVinesPlantBlock(BlockBehaviour.Properties properties) {
        super((net.minecraft.world.level.block.state.BlockBehaviour.Properties) null, (net.minecraft.core.Direction) null, (net.minecraft.world.phys.shapes.VoxelShape) null, false);
    }
    protected GrowingPlantHeadBlock getHeadBlock() {
        return (GrowingPlantHeadBlock) Blocks.TWISTING_VINES;
    }
    protected FellFromLocation getFellFromLocation(BlockState state, Level level, BlockPos pos, LivingEntity mob) {
        return super.getFellFromLocation(state, level, pos, mob);
    }
}
