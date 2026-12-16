package galaxyspace.systems.SolarSystem.moons.miranda.blocks;

import java.util.List;
import java.util.Random;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import galaxyspace.GalaxySpace;
import galaxyspace.core.registers.items.GSItems;
import galaxyspace.core.util.GSCreativeTabs;
import micdoodle8.mods.galacticraft.api.block.IDetectableResource;
import micdoodle8.mods.galacticraft.api.block.ITerraformableBlock;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class MirandaBlocks extends Block implements ITerraformableBlock, IDetectableResource
{
	public static String[] metadata = new String[] {
		"MirandaGrunt",
		"MirandaSubGrunt",
		"MirandaStone",
		"MirandaIronOre",
		"MirandaDolomiteOre",
		"MirandaDiamondOre",
		"MirandaQuartzOre",
		"MirandaCobaltOre",
		"MirandaNickelOre",
		"MirandaGrunt2",
		"MirandaGrunt3",
		"MirandaSubGrunt2",
		"MirandaSubGrunt3",
		"MirandaStone2",
		"MirandaStone3",
		"MirandaIce"
	};

	private static final String[] textureNames = new String[] {
		"mirandagrunt",
		"mirandasubgrunt",
		"mirandastone",
		"mirandaironore",
		"mirandadolomiteore",
		"miranda_diamond_ore",
		"miranda_quartz_ore",
		"miranda_cobalt_ore",
		"miranda_nickel_ore",
		"miranda_grunt_2",
		"miranda_grunt_3",
		"miranda_subgrunt_2",
		"miranda_subgrunt_3",
		"miranda_stone_2",
		"miranda_stone_3",
		"miranda_ice"
	};
	
	protected IIcon[] textures = new IIcon[this.metadata.length];
	
    public MirandaBlocks()
    {
        super(Material.rock);
        this.setBlockName("MirandaBlocks");
        this.setHardness(3.0F);
        this.setStepSound(soundTypeStone);
        this.setHarvestLevel("pickaxe", 2);
        this.setBlockTextureName("dirt");
    }
    
 
    @Override
    @SideOnly(Side.CLIENT)
    public CreativeTabs getCreativeTabToDisplayOn()
    {
        return GSCreativeTabs.GSBlocksTab;
    }
    
    @Override
	public boolean isTerraformable(World world, int x, int y, int z) {
		return true;
	}
    
    @Override
    public int damageDropped(int metadata) {
        return metadata == 5 || metadata == 6 ? 0 : metadata;
    }
    
    @Override
    public int getDamageValue(World world, int x, int y, int z)
    {    	
        return world.getBlockMetadata(x, y, z);
    }
    
    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase entity, ItemStack is) {
        world.setBlockMetadataWithNotify(x, y, z, is.getItemDamage(), 3);
    }    
    
    @Override
	public void registerBlockIcons(IIconRegister iconRegister)
	{
		super.registerBlockIcons(iconRegister);

		for (int i = 0; i < this.metadata.length; i++)
		{
			this.textures[i] = iconRegister.registerIcon(GalaxySpace.ASSET_PREFIX + ":solarsystem/miranda/" + textureNames[i]);
		}

	}
	
	@SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta)
    {
        if (meta < 0 || meta >= this.textures.length)
        {
            return this.textures[0];
        }
        
        return this.textures[meta];
    }

    @Override
	public void getSubBlocks(Item block, CreativeTabs creativeTabs, List list)
	{
		for (int i = 0; i < this.textures.length; ++i)
		{
			list.add(new ItemStack(block, 1, i));
		}
	}
    
    @Override
    public Item getItemDropped(int meta, Random random, int fortune)
    {
        switch (meta)
        {
            case 4:
                return GSItems.BasicItems;
            case 5:
                return Items.diamond;
            case 6:
                return Items.quartz;
            case 15:
                return null;
            default:
                return Item.getItemFromBlock(this);
        }
    }

    @Override
    public int quantityDropped(int meta, int fortune, Random random)
    {
        return meta == 4 ? 1 + random.nextInt(2) : 1;
    }

	@Override
	public boolean isValueable(int metadata) {
		return metadata >= 3 && metadata <= 8;
	}
}
