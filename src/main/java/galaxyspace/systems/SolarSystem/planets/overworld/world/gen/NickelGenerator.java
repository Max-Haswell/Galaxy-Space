package galaxyspace.systems.SolarSystem.planets.overworld.world.gen;

import java.util.Random;

import cpw.mods.fml.common.IWorldGenerator;
import galaxyspace.core.registers.blocks.GSBlocks;
import micdoodle8.mods.galacticraft.core.blocks.GCBlocks;
import micdoodle8.mods.galacticraft.planets.asteroids.blocks.AsteroidBlocks;
import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;

/**
 * Generates the mixed nickel/copper and asteroid-stone deposits used by the
 * current Overworld generation, adapted to the legacy block metadata API.
 */
public class NickelGenerator implements IWorldGenerator {

    private static final int[][][] MATRIX = {
            {
                    { 0, 0, 0, 0 },
                    { 0, 1, 1, 0 },
                    { 0, 1, 1, 0 },
                    { 0, 0, 0, 0 }
            },
            {
                    { 0, 1, 1, 0 },
                    { 1, 2, 2, 1 },
                    { 1, 3, 2, 1 },
                    { 0, 1, 1, 0 }
            },
            {
                    { 1, 1, 1, 0 },
                    { 1, 2, 1, 0 },
                    { 1, 1, 1, 0 },
                    { 0, 0, 0, 0 }
            },
            {
                    { 0, 1, 0, 0 },
                    { 1, 1, 1, 0 },
                    { 0, 1, 0, 0 },
                    { 0, 0, 0, 0 }
            }
    };

    private static final int CHANCE_PER_CHUNK = 85;
    private static final int MIN_GENERATE_Y = 5;
    private static final int MAX_GENERATE_Y = 40;

    private final Block asteroidBlock = AsteroidBlocks.blockBasic;
    private final Block nickelBlock = GSBlocks.Ores;
    private final Block copperBlock = GCBlocks.basicBlock;

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {
        if (world.provider.dimensionId != 0 || random.nextInt(100) >= CHANCE_PER_CHUNK) {
            return;
        }

        int x = chunkX * 16 + random.nextInt(16) + 8;
        int z = chunkZ * 16 + random.nextInt(16) + 8;
        int y = random.nextInt(MAX_GENERATE_Y - MIN_GENERATE_Y) + MIN_GENERATE_Y;
        this.generateVein(world, random, x, y, z);
    }

    private void generateVein(World world, Random random, int originX, int originY, int originZ) {
        for (int y = 0; y < MATRIX.length; y++) {
            for (int x = 0; x < MATRIX[y].length; x++) {
                for (int z = 0; z < MATRIX[y][x].length; z++) {
                    int targetX = originX + x - MATRIX[y].length / 2;
                    int targetY = originY + y;
                    int targetZ = originZ + z - MATRIX[y][x].length / 2;
                    int matrixValue = this.getRotatedValue(random, y, x, z);
                    this.generateBlock(world, random, targetX, targetY, targetZ, matrixValue);
                }
            }
        }
    }

    private int getRotatedValue(Random random, int y, int x, int z) {
        switch (random.nextInt(4)) {
            case 1:
                return MATRIX[y][z][x];
            case 2:
                return MATRIX[y][MATRIX[y].length - 1 - x][MATRIX[y][x].length - 1 - z];
            case 3:
                return MATRIX[y][MATRIX[y][x].length - 1 - z][MATRIX[y].length - 1 - x];
            default:
                return MATRIX[y][x][z];
        }
    }

    private void generateBlock(World world, Random random, int x, int y, int z, int matrixValue) {
        // Keep the reference generator's random stream: it chooses this for
        // every matrix cell before checking whether the cell is replaceable.
        boolean useCopper = random.nextBoolean();

        if (!world.getBlock(x, y, z).isNormalCube()) {
            return;
        }

        switch (matrixValue) {
            case 1:
                world.setBlock(x, y, z, this.asteroidBlock, 0, 2);
                break;
            case 2:
                world.setBlock(x, y, z, this.nickelBlock, 1, 2);
                break;
            case 3:
                if (useCopper) {
                    world.setBlock(x, y, z, this.copperBlock, 5, 2);
                } else {
                    world.setBlock(x, y, z, this.nickelBlock, 1, 2);
                }
                break;
            default:
                break;
        }
    }
}
