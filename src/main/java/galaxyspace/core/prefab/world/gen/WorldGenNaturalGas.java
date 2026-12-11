package galaxyspace.core.prefab.world.gen;

import java.util.Random;

import cpw.mods.fml.common.IWorldGenerator;
import galaxyspace.core.registers.fluids.GSFluids;
import net.minecraft.block.Block;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;

/**
 * Generates natural-gas pockets, adapted from the 1.12 generator to the
 * legacy block-and-metadata world API.
 */
public class WorldGenNaturalGas implements IWorldGenerator {

    private final int chance;
    private final Block replaceBlock;
    private final int replaceMetadata;
    private final int dimensionId;
    private final int maxGenerateLevel;
    private final int minGenerateLevel;
    private final int amountPerVein;

    public WorldGenNaturalGas(int minGenerateLevel, int maxGenerateLevel, int amountPerVein,
                              Block replaceBlock, int replaceMetadata, int chance, int dimensionId) {
        this.replaceBlock = replaceBlock;
        this.replaceMetadata = replaceMetadata;
        this.chance = chance;
        this.minGenerateLevel = minGenerateLevel;
        this.maxGenerateLevel = maxGenerateLevel;
        this.amountPerVein = amountPerVein;
        this.dimensionId = dimensionId;
    }

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {
        if (world.provider.dimensionId != this.dimensionId
                || this.chance <= 0
                || this.amountPerVein <= 0
                || this.maxGenerateLevel <= this.minGenerateLevel
                || random.nextInt(100) >= this.chance) {
            return;
        }

        int x = chunkX * 16 + random.nextInt(16);
        int z = chunkZ * 16 + random.nextInt(16);
        int y = random.nextInt(this.maxGenerateLevel - this.minGenerateLevel) + this.minGenerateLevel;
        this.generateVein(world, random, x, y, z);
    }

    private void generateVein(World world, Random random, int originX, int originY, int originZ) {
        float angle = random.nextFloat() * (float) Math.PI;
        double startX = originX + 8 + MathHelper.sin(angle) * this.amountPerVein / 8.0F;
        double endX = originX + 8 - MathHelper.sin(angle) * this.amountPerVein / 8.0F;
        double startZ = originZ + 8 + MathHelper.cos(angle) * this.amountPerVein / 8.0F;
        double endZ = originZ + 8 - MathHelper.cos(angle) * this.amountPerVein / 8.0F;
        double startY = originY + random.nextInt(3) - 2;
        double endY = originY + random.nextInt(3) - 2;

        for (int step = 0; step <= this.amountPerVein; step++) {
            double centerX = startX + (endX - startX) * step / this.amountPerVein;
            double centerY = startY + (endY - startY) * step / this.amountPerVein;
            double centerZ = startZ + (endZ - startZ) * step / this.amountPerVein;
            double radiusVariation = random.nextDouble() * this.amountPerVein / 16.0D;
            double horizontalDiameter = (MathHelper.sin(step * (float) Math.PI / this.amountPerVein)
                    + 1.0F) * radiusVariation + 1.0D;
            double verticalDiameter = (MathHelper.sin(step * (float) Math.PI / this.amountPerVein)
                    + 1.0F) * radiusVariation + 1.0D;

            int minX = MathHelper.floor_double(centerX - horizontalDiameter / 2.0D);
            int minY = MathHelper.floor_double(centerY - verticalDiameter / 2.0D);
            int minZ = MathHelper.floor_double(centerZ - horizontalDiameter / 2.0D);
            int maxX = MathHelper.floor_double(centerX + horizontalDiameter / 2.0D);
            int maxY = MathHelper.floor_double(centerY + verticalDiameter / 2.0D);
            int maxZ = MathHelper.floor_double(centerZ + horizontalDiameter / 2.0D);

            for (int x = minX; x <= maxX; x++) {
                double normalizedX = (x + 0.5D - centerX) / (horizontalDiameter / 2.0D);
                if (normalizedX * normalizedX >= 1.0D) {
                    continue;
                }

                for (int y = minY; y <= maxY; y++) {
                    double normalizedY = (y + 0.5D - centerY) / (verticalDiameter / 2.0D);
                    if (normalizedX * normalizedX + normalizedY * normalizedY >= 1.0D) {
                        continue;
                    }

                    for (int z = minZ; z <= maxZ; z++) {
                        double normalizedZ = (z + 0.5D - centerZ) / (horizontalDiameter / 2.0D);
                        Block block = world.getBlock(x, y, z);
                        int metadata = world.getBlockMetadata(x, y, z);

                        if (normalizedX * normalizedX + normalizedY * normalizedY + normalizedZ * normalizedZ < 1.0D
                                && block == this.replaceBlock && metadata == this.replaceMetadata) {
                            world.setBlock(x, y, z, GSFluids.BlockNatureGas, 0, 2);
                        }
                    }
                }
            }
        }
    }
}
