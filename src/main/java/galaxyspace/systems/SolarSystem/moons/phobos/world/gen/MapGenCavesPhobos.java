package galaxyspace.systems.SolarSystem.moons.phobos.world.gen;

import java.util.Random;

import galaxyspace.core.registers.blocks.GSBlocks;
import galaxyspace.core.world.gen.MapGenCavesSpace;

/** Legacy cave carving for Phobos regolite and stone, excluding ore blocks. */
public class MapGenCavesPhobos extends MapGenCavesSpace
{
    public MapGenCavesPhobos()
    {
        super(GSBlocks.PhobosBlocks);
    }

    @Override
    protected boolean shouldCarveMetadata(int metadata, Random random)
    {
        return metadata == 0 || metadata == 1;
    }
}
