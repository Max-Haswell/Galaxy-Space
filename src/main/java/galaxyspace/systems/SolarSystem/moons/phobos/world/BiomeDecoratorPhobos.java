package galaxyspace.systems.SolarSystem.moons.phobos.world;

import galaxyspace.core.configs.GSConfigCore;
import galaxyspace.core.registers.blocks.GSBlocks;
import micdoodle8.mods.galacticraft.api.prefab.world.gen.BiomeDecoratorSpace;
import micdoodle8.mods.galacticraft.core.world.gen.WorldGenMinableMeta;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

public class BiomeDecoratorPhobos extends BiomeDecoratorSpace
{
    private World currentWorld;
    private final WorldGenerator oreGenIron;
    private final WorldGenerator oreGenMeteoricIron;
    private final WorldGenerator oreGenNickel;
    private final WorldGenerator oreGenDesh;
    private final WorldGenerator oreGenRegolite;

    public BiomeDecoratorPhobos()
    {
        this.oreGenIron = new WorldGenMinableMeta(GSBlocks.PhobosBlocks, 6, 2, true, GSBlocks.PhobosBlocks, 1);
        this.oreGenMeteoricIron = new WorldGenMinableMeta(GSBlocks.PhobosBlocks, 3, 3, true, GSBlocks.PhobosBlocks, 1);
        this.oreGenNickel = new WorldGenMinableMeta(GSBlocks.PhobosBlocks, 6, 4, true, GSBlocks.PhobosBlocks, 1);
        this.oreGenDesh = new WorldGenMinableMeta(GSBlocks.PhobosBlocks, 4, 5, true, GSBlocks.PhobosBlocks, 1);
        this.oreGenRegolite = new WorldGenMinableMeta(GSBlocks.PhobosBlocks, 20, 0, true, GSBlocks.PhobosBlocks, 1);
    }

    @Override
    protected void decorate()
    {
        if (GSConfigCore.enableOresGeneration)
        {
            this.generateOre(16, this.oreGenIron, 10, 60);
            this.generateOre(4, this.oreGenMeteoricIron, 10, 30);
            this.generateOre(8, this.oreGenNickel, 10, 40);
            this.generateOre(4, this.oreGenDesh, 10, 80);
            this.generateOre(20, this.oreGenRegolite, 10, 80);
        }
    }

    @Override
    protected void setCurrentWorld(World world)
    {
        this.currentWorld = world;
    }

    @Override
    protected World getCurrentWorld()
    {
        return this.currentWorld;
    }
}
