package galaxyspace.core.world.gen;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

/**
 * Builds a small, stone-lined underground pool with fluid in its lower half.
 * This is the legacy block/metadata equivalent of Galaxy Space's newer
 * WorldGenPool implementation.
 */
public class WorldGenPool extends WorldGenerator {

    private final Block shellBlock;
    private final int shellMetadata;
    private final Block fluidBlock;
    private final int range;

    public WorldGenPool(Block shellBlock, int shellMetadata, Block fluidBlock, int range) {
        this.shellBlock = shellBlock;
        this.shellMetadata = shellMetadata;
        this.fluidBlock = fluidBlock;
        this.range = range;
    }

    @Override
    public boolean generate(World world, Random random, int x, int y, int z) {
        if (y <= 4 || this.range < 1 || this.fluidBlock == null || this.shellBlock == null) {
            return false;
        }

        int radius = this.range + random.nextInt(4);
        int radiusSquared = radius * radius;

        for (int offsetX = -radius; offsetX <= radius; offsetX++) {
            for (int offsetY = -radius; offsetY <= radius; offsetY++) {
                for (int offsetZ = -radius; offsetZ <= radius; offsetZ++) {
                    int distanceSquared = offsetX * offsetX + offsetY * offsetY + offsetZ * offsetZ;
                    if (distanceSquared > radiusSquared) {
                        continue;
                    }

                    Block block;
                    int metadata;
                    if (distanceSquared >= radiusSquared - 16) {
                        block = this.shellBlock;
                        metadata = this.shellMetadata;
                    } else if (offsetY <= 0) {
                        block = this.fluidBlock;
                        metadata = 0;
                    } else {
                        block = Blocks.air;
                        metadata = 0;
                    }

                    int flags = distanceSquared == radiusSquared ? 3 : 2;
                    world.setBlock(x + offsetX, y + offsetY, z + offsetZ, block, metadata, flags);
                }
            }
        }

        return true;
    }
}
