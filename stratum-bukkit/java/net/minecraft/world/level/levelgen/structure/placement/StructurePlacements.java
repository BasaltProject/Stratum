// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.world.level.levelgen.structure.placement;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
public interface StructurePlacements {
    static MapCodec<? extends StructurePlacement> bootstrap(Registry<MapCodec<? extends StructurePlacement>> registry) {
        Registry.register(registry, "concentric_rings", ConcentricRingsStructurePlacement.CODEC);
        Registry.register(registry, "dimension_origin", DimensionOriginStructurePlacement.CODEC);
        return Registry.register(registry, "random_spread", RandomSpreadStructurePlacement.CODEC);


    }
    static void bootstrap(WritableRegistry<MapCodec<? extends StructurePlacement>> registry) {
    }
}
