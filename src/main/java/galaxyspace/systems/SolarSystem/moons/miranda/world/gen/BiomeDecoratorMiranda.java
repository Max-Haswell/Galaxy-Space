package galaxyspace.systems.SolarSystem.moons.miranda.world.gen;

import galaxyspace.core.configs.GSConfigCore;
import galaxyspace.core.registers.blocks.GSBlocks;
import galaxyspace.core.world.gen.WorldGenSmallLakes;
import micdoodle8.mods.galacticraft.api.prefab.world.gen.BiomeDecoratorSpace;
import micdoodle8.mods.galacticraft.core.world.gen.WorldGenMinableMeta;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

public class BiomeDecoratorMiranda extends BiomeDecoratorSpace
{
	private World world;
	private WorldGenerator OreGenIron;
	private WorldGenerator OreGenDolomite;
	private WorldGenerator OreGenDiamond;
	private WorldGenerator OreGenQuartz;
	private WorldGenerator OreGenCobalt;
	private WorldGenerator OreGenNickel;
	private WorldGenerator lavaLakesGen;

	public BiomeDecoratorMiranda()
	{
		this.OreGenIron = new WorldGenMinableMeta(GSBlocks.MirandaBlocks, 6, 3, true, GSBlocks.MirandaBlocks, 13);
		this.OreGenDolomite = new WorldGenMinableMeta(GSBlocks.MirandaBlocks, 4, 4, true, GSBlocks.MirandaBlocks, 13);
		this.OreGenDiamond = new WorldGenMinableMeta(GSBlocks.MirandaBlocks, 4, 5, true, GSBlocks.MirandaBlocks, 2);
		this.OreGenQuartz = new WorldGenMinableMeta(GSBlocks.MirandaBlocks, 10, 6, true, GSBlocks.MirandaBlocks, 2);
		this.OreGenCobalt = new WorldGenMinableMeta(GSBlocks.MirandaBlocks, 10, 7, true, GSBlocks.MirandaBlocks, 13);
		this.OreGenNickel = new WorldGenMinableMeta(GSBlocks.MirandaBlocks, 10, 8, true, GSBlocks.MirandaBlocks, 14);
		this.lavaLakesGen = new WorldGenSmallLakes(Blocks.flowing_lava, GSBlocks.MirandaBlocks, 2);
	}	

	@Override
	protected void decorate()
	{
		if(GSConfigCore.enableOresGeneration) this.generateOre(16, this.OreGenIron, 10, 80);
		if(GSConfigCore.enableOresGeneration) this.generateOre(10, this.OreGenDolomite, 10, 40);
		if(GSConfigCore.enableOresGeneration) this.generateOre(4, this.OreGenDiamond, 5, 16);
		if(GSConfigCore.enableOresGeneration) this.generateOre(16, this.OreGenQuartz, 10, 90);
		if(GSConfigCore.enableOresGeneration) this.generateOre(10, this.OreGenCobalt, 10, 50);
		if(GSConfigCore.enableOresGeneration) this.generateOre(8, this.OreGenNickel, 30, 90);

		if(this.rand.nextInt(10) == 0)
		{
			int x = this.chunkX + this.rand.nextInt(16) + 8;
			int z = this.chunkZ + this.rand.nextInt(16) + 8;
			int y = 10 + this.rand.nextInt(30);

			if(this.world.getBlock(x, y - 1, z) == GSBlocks.MirandaBlocks
					&& this.world.getBlockMetadata(x, y - 1, z) == 2)
			{
				this.lavaLakesGen.generate(this.world, this.rand, x, y, z);
			}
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
