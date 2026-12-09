// Independent reimplementation, not Mojang code. See stratum-bukkit/NOTICE.md
package net.minecraft.world.level.biome;
import net.minecraft.core.Holder;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerRO;
public class CachedChunkBiomeResolver implements BiomeResolver {
    public CachedChunkBiomeResolver(ChunkAccess chunk, NoiseBiomeResolver noiseBiomeResolver, long biomeZoomSeed) {
        
    }
    public void fill(NoiseBiomeResolver noiseBiomeResolver, long seed) {
        throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.world.level.biome.CachedChunkBiomeResolver#fill");
    }
    public PalettedContainer<Holder<Biome>> fillSection(PalettedContainerRO<Holder<Biome>> biomes, int minX, int minY, int minZ) {
        throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.world.level.biome.CachedChunkBiomeResolver#fillSection");
    }
    public Holder<Biome> getBiome(int x, int y, int z) {
        throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("net.minecraft.world.level.biome.CachedChunkBiomeResolver#getBiome");
    }
    public Holder<Biome> getNoiseBiome(int quartX, int quartY, int quartZ) {
        throw org.basaltmc.stratum.bukkit.facade.NmsStub.unsupported("world.level.biome.CachedChunkBiomeResolver");
    }
}
