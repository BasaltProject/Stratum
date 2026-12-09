// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.world.level.block;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.state.BlockBehaviour;
public class StainedGlassPaneBlock extends IronBarsBlock implements BeaconBeamBlock {
    public StainedGlassPaneBlock(DyeColor color, BlockBehaviour.Properties properties) {
        super((net.minecraft.world.level.block.state.BlockBehaviour.Properties) null);
    }
    public int getColor() {
        return DyeColor.byName(blockKey().getPath().replace("_stained_glass_pane", ""), DyeColor.WHITE).getTextureDiffuseColor();
    }
}
