// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.world.level.levelgen.placement;
import com.mojang.serialization.MapCodec;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.InclusiveRange;
public interface RepeatingPlacement extends PlacementModifier {
    int count(RandomSource random, BlockPos origin);
    default void modify(PlacementContext context, RandomSource random, BlockPos origin, Consumer<BlockPos> output) {
        int copies = count(random, origin);
        for (int at = 0; at < copies; at++) {
            output.accept(origin);
        }
    }
    MapCodec<? extends RepeatingPlacement> codec();
    default InclusiveRange<Integer> modifyXzDomain(InclusiveRange<Integer> inputDomain) {
        throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.world.level.levelgen.placement.RepeatingPlacement#modifyXzDomain");
    }
}
