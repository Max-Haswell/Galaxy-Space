/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  micdoodle8.mods.galacticraft.api.prefab.core.BlockMetaPair
 *  micdoodle8.mods.galacticraft.api.prefab.world.gen.BiomeDecoratorSpace
 *  micdoodle8.mods.galacticraft.api.prefab.world.gen.MapGenBaseMeta
 *  micdoodle8.mods.galacticraft.core.entities.EntityEvolvedCreeper
 *  micdoodle8.mods.galacticraft.core.entities.EntityEvolvedSkeleton
 *  micdoodle8.mods.galacticraft.core.entities.EntityEvolvedSpider
 *  net.minecraft.block.Block
 *  net.minecraft.world.World
 *  net.minecraft.world.biome.BiomeGenBase
 *  net.minecraft.world.biome.BiomeGenBase$SpawnListEntry
 *  net.minecraft.world.chunk.IChunkProvider
 */
package galaxyspace.systems.SolarSystem.moons.miranda.dimension;

import com.google.common.collect.Lists;
import galaxyspace.core.registers.blocks.GSBlocks;
import galaxyspace.core.world.gen.ChunkProviderSpaceLakes;
import galaxyspace.core.world.gen.GSBiomeGenBase;
import galaxyspace.systems.SolarSystem.moons.europa.entities.EntityEvolvedColdBlaze;
import galaxyspace.systems.SolarSystem.moons.miranda.world.gen.BiomeDecoratorMiranda;
import galaxyspace.systems.SolarSystem.moons.miranda.world.gen.MapGenCavesMiranda;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import micdoodle8.mods.galacticraft.api.prefab.core.BlockMetaPair;
import micdoodle8.mods.galacticraft.api.prefab.world.gen.BiomeDecoratorSpace;
import micdoodle8.mods.galacticraft.api.prefab.world.gen.MapGenBaseMeta;
import micdoodle8.mods.galacticraft.core.entities.EntityEvolvedCreeper;
import micdoodle8.mods.galacticraft.core.entities.EntityEvolvedSkeleton;
import micdoodle8.mods.galacticraft.core.entities.EntityEvolvedSpider;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.IChunkProvider;

public class ChunkProviderMiranda
extends ChunkProviderSpaceLakes {
    private List<MapGenBaseMeta> worldGenerators;
    private BiomeGenBase[] biomesForGeneration = this.getBiomesForGeneration();
    private final MapGenCavesMiranda caveGenerator = new MapGenCavesMiranda();

    @Override
    protected List<MapGenBaseMeta> getWorldGenerators() {
        ArrayList generators = Lists.newArrayList();
        generators.add(this.caveGenerator);
        return generators;
    }

    public ChunkProviderMiranda(World par1World, long seed, boolean mapFeaturesEnabled) {
        super(par1World, seed, mapFeaturesEnabled);
    }

    @Override
    protected BiomeDecoratorSpace getBiomeGenerator() {
        return new BiomeDecoratorMiranda();
    }

    @Override
    protected BiomeGenBase[] getBiomesForGeneration() {
        return new BiomeGenBase[]{GSBiomeGenBase.GSSpace};
    }

    @Override
    public int getCraterProbability() {
        return 300;
    }

    @Override
    protected BiomeGenBase.SpawnListEntry[] getCreatures() {
        return new BiomeGenBase.SpawnListEntry[0];
    }

    @Override
    public double getHeightModifier() {
        return 55.0;
    }

    @Override
    protected BiomeGenBase.SpawnListEntry[] getMonsters() {
        BiomeGenBase.SpawnListEntry skele = new BiomeGenBase.SpawnListEntry(EntityEvolvedSkeleton.class, 100, 4, 4);
        BiomeGenBase.SpawnListEntry creeper = new BiomeGenBase.SpawnListEntry(EntityEvolvedCreeper.class, 100, 4, 4);
        BiomeGenBase.SpawnListEntry spider = new BiomeGenBase.SpawnListEntry(EntityEvolvedSpider.class, 100, 4, 4);
        BiomeGenBase.SpawnListEntry blaze = new BiomeGenBase.SpawnListEntry(EntityEvolvedColdBlaze.class, 100, 4, 4);
        return new BiomeGenBase.SpawnListEntry[]{skele, creeper, spider, blaze};
    }

    @Override
    public double getMountainHeightModifier() {
        return 45.0;
    }

    @Override
    public int getWaterLevel() {
        return 70;
    }

    @Override
    public double getSmallFeatureHeightModifier() {
        return 55.0;
    }

    @Override
    public double getValleyHeightModifier() {
        return 15.0;
    }

    @Override
    public void onChunkProvider(int cX, int cZ, Block[] blocks, byte[] metadata) {
        int regionX = Math.floorDiv(cX, 4);
        int regionZ = Math.floorDiv(cZ, 4);
        long regionSeed = this.worldObj.getSeed()
                ^ (long) regionX * 341873128712L
                ^ (long) regionZ * 132897987541L;
        int terrainVariant = new Random(regionSeed).nextInt(3);
        int surfaceMeta = terrainVariant == 1 ? 9 : terrainVariant == 2 ? 10 : 0;
        int subsurfaceMeta = terrainVariant == 1 ? 11 : terrainVariant == 2 ? 12 : 1;
        int stoneMeta = terrainVariant == 1 ? 13 : terrainVariant == 2 ? 14 : 2;
        Random iceRandom = new Random(regionSeed ^ (long) cX * 10387313L ^ (long) cZ * 83492791L);

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                for (int y = 0; y < 256; y++) {
                    int index = this.getIndex(x, y, z);
                    if (blocks[index] != GSBlocks.MirandaBlocks) {
                        continue;
                    }

                    int meta = metadata[index] & 255;
                    if (meta == 0) {
                        metadata[index] = (byte) surfaceMeta;
                    } else if (meta == 1) {
                        metadata[index] = (byte) subsurfaceMeta;
                    } else if (meta == 2) {
                        metadata[index] = (byte) stoneMeta;
                    }
                }

                for (int y = 255; y > 0; y--) {
                    int index = this.getIndex(x, y, z);
                    int belowIndex = this.getIndex(x, y - 1, z);
                    Block blockAbove = blocks[index];
                    int belowMeta = metadata[belowIndex] & 255;
                    if (y < 54 + iceRandom.nextInt(5)
                            && (blockAbove == null || blockAbove == Blocks.air)
                            && blocks[belowIndex] == GSBlocks.MirandaBlocks
                            && (belowMeta == 0 || belowMeta == 9 || belowMeta == 10)) {
                        blocks[index] = GSBlocks.MirandaBlocks;
                        metadata[index] = 15;
                    }
                }
            }
        }
    }

    @Override
    public void onPopulate(IChunkProvider arg0, int arg1, int arg2) {
    }

    @Override
    public boolean chunkExists(int x, int y) {
        return true;
    }

    @Override
    protected BiomeGenBase.SpawnListEntry[] getWaterCreatures() {
        return new BiomeGenBase.SpawnListEntry[0];
    }

    @Override
    protected BlockMetaPair getGrassBlock() {
        return new BlockMetaPair(GSBlocks.MirandaBlocks, (byte) 0);
    }

    @Override
    protected BlockMetaPair getDirtBlock() {
        return new BlockMetaPair(GSBlocks.MirandaBlocks, (byte) 1);
    }

    @Override
    protected BlockMetaPair getStoneBlock() {
        return new BlockMetaPair(GSBlocks.MirandaBlocks, (byte) 2);
    }

    @Override
    protected boolean enableBiomeGenBaseBlock() {
        return false;
    }

    @Override
    public boolean canGenerateWaterBlock() {
        return false;
    }

    @Override
    public boolean canGenerateIceBlock() {
        return true;
    }

    @Override
    protected BlockMetaPair getWaterBlock() {
        return null;
    }

    @Override
    protected ChunkProviderSpaceLakes.GenType getGenType() {
        return ChunkProviderSpaceLakes.GenType.GC;
    }
}

