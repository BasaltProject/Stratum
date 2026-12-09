// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.world.level.levelgen.placement;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.VerticalAnchor;
public class PlacementContext {
    private final WorldGenLevel level;
    private final VerticalAnchor.Context anchors;
    private final ChunkGenerator generator;
    private final Optional<PlacedFeature> topFeature;
    public PlacementContext(WorldGenLevel level, ChunkGenerator generator, Optional<PlacedFeature> topFeature) {
        this.anchors = VerticalAnchor.Context.from(generator, level);
        this.level = level;
        this.generator = generator;
        this.topFeature = topFeature;
    }
    public int getHeight(Heightmap.Types type, int x, int z) {
        return level.getHeight(type, x, z);
    }
    public BlockState getBlockState(BlockPos pos) {
        return level.getBlockState(pos);
    }
    public int getMinY() {
        return level.getMinY();
    }
    public VerticalAnchor.Context verticalAnchors() {
        return anchors;
    }
    public WorldGenLevel getLevel() {
        return level;
    }
    public Optional<PlacedFeature> topFeature() {
        return topFeature;
    }
    public ChunkGenerator generator() {
        return generator;
    }
}
