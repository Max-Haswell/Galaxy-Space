package galaxyspace.systems.BarnardsSystem.moons.barnarda_c1.world.gen;

import java.util.Random;

import cpw.mods.fml.common.IWorldGenerator;
import galaxyspace.core.configs.GSConfigCore;
import galaxyspace.systems.BarnardsSystem.core.registers.blocks.BRBlocks;
import galaxyspace.systems.BarnardsSystem.moons.barnarda_c1.blocks.Barnarda_C1_Blocks;
import micdoodle8.mods.galacticraft.core.world.gen.WorldGenMinableMeta;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.feature.WorldGenerator;

public class WorldGenBarnardaC1Ores implements IWorldGenerator {

    private final WorldGenerator icySubsurface = new WorldGenMinableMeta(
            BRBlocks.BarnardaC1Blocks, 26, Barnarda_C1_Blocks.ICY_SUBSURFACE, true,
            BRBlocks.BarnardaC1Blocks, Barnarda_C1_Blocks.STONE);
    private final WorldGenerator snowySubsurface = new WorldGenMinableMeta(
            BRBlocks.BarnardaC1Blocks, 15, Barnarda_C1_Blocks.SNOWY_SUBSURFACE, true,
            BRBlocks.BarnardaC1Blocks, Barnarda_C1_Blocks.STONE);
    private final WorldGenerator ice = new WorldGenMinableMeta(
            Blocks.ice, 8, 0, true, BRBlocks.BarnardaC1Blocks, Barnarda_C1_Blocks.STONE);

    private final WorldGenerator onyxOre = new WorldGenMinableMeta(
            BRBlocks.BarnardaC1Blocks, 4, Barnarda_C1_Blocks.ONYX_ORE, true,
            BRBlocks.BarnardaC1Blocks, Barnarda_C1_Blocks.STONE);
    private final WorldGenerator ironOre = new WorldGenMinableMeta(
            BRBlocks.BarnardaC1Blocks, 5, Barnarda_C1_Blocks.IRON_ORE, true,
            BRBlocks.BarnardaC1Blocks, Barnarda_C1_Blocks.STONE);
    private final WorldGenerator copperOre = new WorldGenMinableMeta(
            BRBlocks.BarnardaC1Blocks, 6, Barnarda_C1_Blocks.COPPER_ORE, true,
            BRBlocks.BarnardaC1Blocks, Barnarda_C1_Blocks.STONE);
    private final WorldGenerator tinOre = new WorldGenMinableMeta(
            BRBlocks.BarnardaC1Blocks, 6, Barnarda_C1_Blocks.TIN_ORE, true,
            BRBlocks.BarnardaC1Blocks, Barnarda_C1_Blocks.STONE);

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world, IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {
        generateVeins(this.icySubsurface, 20, 5, 150, random, chunkX, chunkZ, world);
        generateVeins(this.snowySubsurface, 20, 60, 150, random, chunkX, chunkZ, world);
        generateVeins(this.ice, 12, 5, 150, random, chunkX, chunkZ, world);

        if (!GSConfigCore.enableOresGeneration) {
            return;
        }
        generateVeins(this.onyxOre, 2, 1, 30, random, chunkX, chunkZ, world);
        generateVeins(this.ironOre, 6, 10, 60, random, chunkX, chunkZ, world);
        generateVeins(this.copperOre, 10, 30, 120, random, chunkX, chunkZ, world);
        generateVeins(this.tinOre, 8, 30, 120, random, chunkX, chunkZ, world);
    }

    private void generateVeins(WorldGenerator generator, int attempts, int minY, int maxY,
                               Random random, int chunkX, int chunkZ, World world) {
        for (int i = 0; i < attempts; i++) {
            int x = chunkX * 16 + random.nextInt(16);
            int y = minY + random.nextInt(maxY - minY + 1);
            int z = chunkZ * 16 + random.nextInt(16);
            generator.generate(world, random, x, y, z);
        }
    }
}
