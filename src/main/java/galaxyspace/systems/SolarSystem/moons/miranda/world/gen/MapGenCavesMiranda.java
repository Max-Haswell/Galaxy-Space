package galaxyspace.systems.SolarSystem.moons.miranda.world.gen;

import java.util.Random;

import galaxyspace.core.registers.blocks.GSBlocks;
import galaxyspace.core.world.gen.MapGenCavesSpace;

public class MapGenCavesMiranda extends MapGenCavesSpace
{
    public MapGenCavesMiranda()
    {
        super(GSBlocks.MirandaBlocks);
    }

    @Override
    protected boolean shouldCarveMetadata(int metadata, Random random)
    {
        if (metadata == 0)
        {
            return random.nextInt(BREAK_THROUGH_CHANCE) == 0;
        }
        return metadata == 1 || metadata == 2;
    }
}
