// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.world.level.levelgen.carver;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
public interface WorldCarverTypes {
    static MapCodec<? extends WorldCarver> bootstrap(Registry<MapCodec<? extends WorldCarver>> registry) {
        Registry.register(registry, "cave", CaveWorldCarver.MAP_CODEC);
        return Registry.register(registry, "canyon", CanyonWorldCarver.MAP_CODEC);
    }
    static void bootstrap(WritableRegistry<MapCodec<? extends WorldCarver>> registry) {
    }
}
