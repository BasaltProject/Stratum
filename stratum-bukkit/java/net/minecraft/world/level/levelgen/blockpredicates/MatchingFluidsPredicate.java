// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.world.level.levelgen.blockpredicates;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.advancements.predicates.StatePropertiesPredicate;
public class MatchingFluidsPredicate extends StateTestingPredicate {
    public static final MapCodec<MatchingFluidsPredicate> CODEC = org.basaltmc.stratum.bukkit.facade.LazyCodecs.mapCodec(net.minecraft.world.level.levelgen.blockpredicates.MatchingFluidsPredicate.class, "CODEC");
    private final HolderSet<Fluid> fluids;
    public MatchingFluidsPredicate(Vec3i offset, HolderSet<Fluid> fluids) {
        super(offset);
        this.fluids = fluids;
    }
    protected boolean test(BlockState state) {
        return state.getFluidState().is(fluids);
    }
    public BlockPredicateType<?> type() {
        return BlockPredicateType.MATCHING_FLUIDS;
    }
    public MatchingFluidsPredicate(Vec3i offset, HolderSet<Fluid> fluids, StatePropertiesPredicate statePredicate) {
        super((net.minecraft.core.Vec3i) null);
        throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.world.level.levelgen.blockpredicates.MatchingFluidsPredicate#<init>");
    }
}
