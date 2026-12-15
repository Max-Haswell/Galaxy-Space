package galaxyspace.systems.BarnardsSystem.moons.barnarda_c1.world.gen;

import galaxyspace.systems.BarnardsSystem.core.registers.blocks.BRBlocks;
import galaxyspace.systems.BarnardsSystem.moons.barnarda_c1.blocks.Barnarda_C1_Blocks;
import galaxyspace.systems.BarnardsSystem.moons.barnarda_c1.blocks.Barnarda_C1_Decorations;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

import java.util.Random;

public class WorldGenIcyDripstone extends WorldGenerator {

    @Override
    public boolean generate(World world, Random random, int chunkX, int y, int chunkZ) {
        int x = chunkX + random.nextInt(16) + 8;
        int z = chunkZ + random.nextInt(16) + 8;

        for (int surfaceY = 100; surfaceY > 45; surfaceY--) {
            if (world.canBlockSeeTheSky(x, surfaceY, z)) {
                continue;
            }
            if (isValidSurface(world, x, surfaceY, z) && world.isAirBlock(x, surfaceY - 1, z)) {
                generateStalactite(world, random, x, surfaceY, z);
            }
        }

        for (int surfaceY = 20; surfaceY < 60; surfaceY++) {
            if (isValidSurface(world, x, surfaceY, z) && world.isAirBlock(x, surfaceY + 1, z)) {
                generateStalagmite(world, random, x, surfaceY, z);
            }
        }
        return true;
    }

    private boolean isValidSurface(World world, int x, int y, int z) {
        if (world.getBlock(x, y, z) != BRBlocks.BarnardaC1Blocks) {
            return false;
        }
        int meta = world.getBlockMetadata(x, y, z);
        return meta == Barnarda_C1_Blocks.SNOWY_SUBSURFACE
                || meta == Barnarda_C1_Blocks.ICY_SUBSURFACE
                || meta == Barnarda_C1_Blocks.STONE;
    }

    private int calculateLength(World world, int x, int y, int z, Random random, boolean upward) {
        int airSpace = 0;
        // Match upstream's full-cavity length distribution without probing outside legacy world bounds.
        int maxAirSpace = Math.max(0, upward ? world.getHeight() - y - 1 : y);
        while (airSpace < maxAirSpace
                && world.isAirBlock(x, y + (upward ? airSpace + 1 : -(airSpace + 1)), z)) {
            airSpace++;
        }
        return Math.min(15, Math.abs(airSpace - random.nextInt(airSpace + 1)));
    }

    private void generateStalactite(World world, Random random, int x, int y, int z) {
        int length = calculateLength(world, x, y, z, random, false);
        if (length < 3) {
            return;
        }

        world.setBlock(x, y, z, BRBlocks.BarnardaC1Blocks, Barnarda_C1_Blocks.ICY_SUBSURFACE, 2);
        setDripstone(world, x, y - 1, z, Barnarda_C1_Decorations.BASE, true);

        for (int i = 2; i <= length; i++) {
            int type;
            if (i < length - 1) {
                type = Barnarda_C1_Decorations.LARGE;
            } else if (i == length - 1) {
                type = Barnarda_C1_Decorations.MEDIUM;
            } else {
                type = random.nextBoolean() ? Barnarda_C1_Decorations.THIN : Barnarda_C1_Decorations.SMALL;
            }
            setDripstone(world, x, y - i, z, type, true);
        }
    }

    private void generateStalagmite(World world, Random random, int x, int y, int z) {
        int length = calculateLength(world, x, y, z, random, true);
        if (length < 3) {
            return;
        }

        world.setBlock(x, y, z, BRBlocks.BarnardaC1Blocks, Barnarda_C1_Blocks.ICY_SUBSURFACE, 2);
        setDripstone(world, x, y + 1, z, Barnarda_C1_Decorations.BASE, false);

        for (int i = 2; i <= length; i++) {
            int type;
            if (i < length - 1) {
                type = Barnarda_C1_Decorations.LARGE;
            } else if (i == length - 1) {
                type = Barnarda_C1_Decorations.MEDIUM;
            } else {
                type = random.nextBoolean() ? Barnarda_C1_Decorations.THIN : Barnarda_C1_Decorations.SMALL;
            }
            setDripstone(world, x, y + i, z, type, false);
        }
    }

    private void setDripstone(World world, int x, int y, int z, int type, boolean hanging) {
        int meta = type + (hanging ? Barnarda_C1_Decorations.ORIENTATION_OFFSET : 0);
        world.setBlock(x, y, z, BRBlocks.BarnardaC1Decorations, meta, 2);
    }
}
