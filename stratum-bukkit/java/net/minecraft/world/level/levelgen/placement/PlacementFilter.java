// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.world.level.levelgen.placement;
import com.mojang.serialization.MapCodec;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.InclusiveRange;
public interface PlacementFilter extends PlacementModifier {
    default void modify(PlacementContext context, RandomSource random, BlockPos origin, Consumer<BlockPos> output) {
        if (shouldPlace(context, random, origin)) {
            output.accept(origin);
        }
    }
    boolean shouldPlace(PlacementContext context, RandomSource random, BlockPos origin);
    MapCodec<? extends PlacementFilter> codec();
    default InclusiveRange<Integer> modifyXzDomain(InclusiveRange<Integer> inputDomain) {
        throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.world.level.levelgen.placement.PlacementFilter#modifyXzDomain");
    }
}
