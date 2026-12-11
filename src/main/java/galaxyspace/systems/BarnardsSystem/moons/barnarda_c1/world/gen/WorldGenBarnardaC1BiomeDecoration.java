package galaxyspace.systems.BarnardsSystem.moons.barnarda_c1.world.gen;

import java.util.Random;

import cpw.mods.fml.common.IWorldGenerator;
import galaxyspace.systems.BarnardsSystem.core.registers.blocks.BRBlocks;
import galaxyspace.systems.BarnardsSystem.moons.barnarda_c1.blocks.Barnarda_C1_Blocks;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;

public class WorldGenBarnardaC1BiomeDecoration implements IWorldGenerator {

    private final WorldGenIcyDripstone dripstoneGenerator = new WorldGenIcyDripstone();
    private final int dripstoneAttempts;
    private final int snowAttempts;
    private final int maximumSnowLayers;

    public WorldGenBarnardaC1BiomeDecoration(int dripstoneAttempts, int snowAttempts, int maximumSnowLayers) {
        this.dripstoneAttempts = dripstoneAttempts;
        this.snowAttempts = snowAttempts;
        this.maximumSnowLayers = maximumSnowLayers;
    }

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world, IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {
        int originX = chunkX * 16;
        int originZ = chunkZ * 16;

        for (int i = 0; i < this.snowAttempts; i++) {
            int x = originX + random.nextInt(16) + 8;
            int z = originZ + random.nextInt(16) + 8;
            int y = world.getHeightValue(x, z);
            if (y > 0 && y < world.getHeight() && world.isAirBlock(x, y, z)) {
                boolean onSnowySurface = world.getBlock(x, y - 1, z) == BRBlocks.BarnardaC1Blocks
                        && world.getBlockMetadata(x, y - 1, z) == Barnarda_C1_Blocks.SNOWY_SURFACE;
                boolean onPackedIce = world.getBlock(x, y - 1, z) == Blocks.packed_ice;
                if (onSnowySurface || onPackedIce) {
                    world.setBlock(x, y, z, Blocks.snow_layer, random.nextInt(this.maximumSnowLayers), 2);
                }
            }
        }

        for (int i = 0; i < this.dripstoneAttempts; i++) {
            this.dripstoneGenerator.generate(world, random, originX, 0, originZ);
        }
    }
}
