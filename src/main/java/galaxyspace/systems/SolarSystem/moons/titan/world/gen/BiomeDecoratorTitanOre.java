package galaxyspace.systems.SolarSystem.moons.titan.world.gen;

import galaxyspace.core.configs.GSConfigCore;
import galaxyspace.core.registers.blocks.GSBlocks;
import micdoodle8.mods.galacticraft.api.prefab.world.gen.BiomeDecoratorSpace;
import micdoodle8.mods.galacticraft.core.world.gen.WorldGenMinableMeta;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

public class BiomeDecoratorTitanOre extends BiomeDecoratorSpace
{
	private World world;
	private final WorldGenerator subgruntGen;
	private final WorldGenerator sapphireOre;
	private final WorldGenerator emeraldOre;
	private final WorldGenerator diamondOre;
	private final WorldGenerator coalOre;
	private final WorldGenerator lapisOre;
	private final WorldGenerator redstoneOre;

	public BiomeDecoratorTitanOre()
	{
		this.subgruntGen = new WorldGenMinableMeta(GSBlocks.TitanBlocks, 38, 1, true, GSBlocks.TitanBlocks, 0);
		this.sapphireOre = new WorldGenMinableMeta(GSBlocks.TitanBlocks, 4, 3, true, GSBlocks.TitanBlocks, 2);
		this.emeraldOre = new WorldGenMinableMeta(GSBlocks.TitanBlocks, 4, 4, true, GSBlocks.TitanBlocks, 2);
		this.diamondOre = new WorldGenMinableMeta(GSBlocks.TitanBlocks, 6, 5, true, GSBlocks.TitanBlocks, 2);
		this.coalOre = new WorldGenMinableMeta(GSBlocks.TitanBlocks, 16, 6, true, GSBlocks.TitanBlocks, 2);
		this.lapisOre = new WorldGenMinableMeta(GSBlocks.TitanBlocks, 4, 7, true, GSBlocks.TitanBlocks, 2);
		this.redstoneOre = new WorldGenMinableMeta(GSBlocks.TitanBlocks, 6, 8, true, GSBlocks.TitanBlocks, 2);
	}

	@Override
	protected void decorate()
	{
		// These deposits are part of Titan's subsurface rather than its ore set.
		this.generateOre(25, this.subgruntGen, 0, 256);

		if (GSConfigCore.enableOresGeneration)
		{
			this.generateOre(6, this.sapphireOre, 0, 40);
			this.generateOre(4, this.emeraldOre, 0, 20);
			this.generateOre(6, this.diamondOre, 0, 20);
			this.generateOre(16, this.coalOre, 0, 90);
			this.generateOre(8, this.lapisOre, 0, 40);
			this.generateOre(10, this.redstoneOre, 0, 30);
		}
	}

	@Override
	protected void setCurrentWorld(World world)
	{
		this.world = world;
	}

	@Override
	protected World getCurrentWorld()
	{
		return this.world;
	}
}
