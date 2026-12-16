package galaxyspace.systems.SolarSystem.moons.phobos.dimension;

import java.util.ArrayList;
import java.util.List;

import galaxyspace.core.registers.blocks.GSBlocks;
import galaxyspace.core.world.gen.ChunkProviderSpaceLakes;
import galaxyspace.core.world.gen.GSBiomeGenBase;
import galaxyspace.systems.SolarSystem.moons.phobos.world.BiomeDecoratorPhobos;
import galaxyspace.systems.SolarSystem.moons.phobos.world.gen.MapGenCavesPhobos;
import micdoodle8.mods.galacticraft.api.prefab.core.BlockMetaPair;
import micdoodle8.mods.galacticraft.api.prefab.world.gen.BiomeDecoratorSpace;
import micdoodle8.mods.galacticraft.api.prefab.world.gen.MapGenBaseMeta;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.IChunkProvider;

public class ChunkProviderPhobos extends ChunkProviderSpaceLakes
{
    private final MapGenCavesPhobos caveGenerator = new MapGenCavesPhobos();

    public ChunkProviderPhobos(World world, long seed, boolean mapFeaturesEnabled)
    {
        super(world, seed, mapFeaturesEnabled);
    }

    @Override
    protected List<MapGenBaseMeta> getWorldGenerators()
    {
        List<MapGenBaseMeta> generators = new ArrayList<MapGenBaseMeta>();
        generators.add(this.caveGenerator);
        return generators;
    }

    @Override
    protected BiomeDecoratorSpace getBiomeGenerator()
    {
        return new BiomeDecoratorPhobos();
    }

    @Override
    protected BiomeGenBase[] getBiomesForGeneration()
    {
        return new BiomeGenBase[] { GSBiomeGenBase.GSSpace };
    }

    @Override
    public int getCraterProbability()
    {
        return 500;
    }

    @Override
    protected BiomeGenBase.SpawnListEntry[] getCreatures()
    {
        return new BiomeGenBase.SpawnListEntry[0];
    }

    @Override
    protected BiomeGenBase.SpawnListEntry[] getMonsters()
    {
        return new BiomeGenBase.SpawnListEntry[0];
    }

    @Override
    protected BiomeGenBase.SpawnListEntry[] getWaterCreatures()
    {
        return new BiomeGenBase.SpawnListEntry[0];
    }

    @Override
    public double getHeightModifier()
    {
        return 15.0D;
    }

    @Override
    public double getMountainHeightModifier()
    {
        return 5.0D;
    }

    @Override
    public int getWaterLevel()
    {
        return 70;
    }

    @Override
    public double getSmallFeatureHeightModifier()
    {
        return 10.0D;
    }

    @Override
    public double getValleyHeightModifier()
    {
        return 1.0D;
    }

    @Override
    public void onChunkProvider(int chunkX, int chunkZ, Block[] blocks, byte[] metadata)
    {
    }

    @Override
    public void onPopulate(IChunkProvider provider, int chunkX, int chunkZ)
    {
    }

    @Override
    public boolean chunkExists(int chunkX, int chunkZ)
    {
        return true;
    }

    @Override
    protected BlockMetaPair getGrassBlock()
    {
        return new BlockMetaPair(GSBlocks.PhobosBlocks, (byte) 0);
    }

    @Override
    protected BlockMetaPair getDirtBlock()
    {
        return new BlockMetaPair(GSBlocks.PhobosBlocks, (byte) 1);
    }

    @Override
    protected BlockMetaPair getStoneBlock()
    {
        return new BlockMetaPair(GSBlocks.PhobosBlocks, (byte) 1);
    }

    @Override
    protected boolean enableBiomeGenBaseBlock()
    {
        return false;
    }

    @Override
    public boolean canGenerateWaterBlock()
    {
        return false;
    }

    @Override
    public boolean canGenerateIceBlock()
    {
        return true;
    }

    @Override
    protected BlockMetaPair getWaterBlock()
    {
        return null;
    }

    @Override
    protected GenType getGenType()
    {
        return GenType.GC;
    }

    @Override
    public void getCraterAdditions(Block[] blocks, byte[] metadata, int x, int y, int z)
    {
        if (y > 0 && this.rand.nextInt(8) == 0)
        {
            int index = this.getIndex(x, y - 1, z);
            if (blocks[index] != null && blocks[index] != Blocks.air)
            {
                blocks[index] = GSBlocks.SurfaceIce;
                metadata[index] = 0;
            }
        }
    }
}
