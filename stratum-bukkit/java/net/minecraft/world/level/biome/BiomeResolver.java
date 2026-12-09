// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.world.level.biome;

import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerRO;
public interface BiomeResolver {
    Holder<Biome> getNoiseBiome(int quartX, int quartY, int quartZ);
    default Set<Holder<Biome>> getBiomesWithin(int x, int y, int z, int radius) {
        Set<Holder<Biome>> found = new java.util.LinkedHashSet<>();
        for (int qx = (x - radius) >> 2; qx <= (x + radius) >> 2; qx++) {
            for (int qy = (y - radius) >> 2; qy <= (y + radius) >> 2; qy++) {
                for (int qz = (z - radius) >> 2; qz <= (z + radius) >> 2; qz++) {
                    found.add(getNoiseBiome(qx, qy, qz));
                }
            }
        }
        return found;
    }
    default Holder<Biome> getBiome(int x, int y, int z) {
        throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.world.level.biome.BiomeResolver#getBiome");
    }
    default Holder<Biome> getBiome(BlockPos pos) {
        throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.world.level.biome.BiomeResolver#getBiome");
    }
    default PalettedContainer<Holder<Biome>> fillSection(PalettedContainerRO<Holder<Biome>> biomes, int minX, int minY, int minZ) {
        throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.world.level.biome.BiomeResolver#fillSection");
    }
}
