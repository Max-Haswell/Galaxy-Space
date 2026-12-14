package galaxyspace.systems.SolarSystem.moons.titan.blocks;

import java.util.List;
import java.util.Random;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import galaxyspace.GalaxySpace;
import galaxyspace.core.registers.items.GSItems;
import galaxyspace.core.util.GSCreativeTabs;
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

public class TitanBlocks extends Block implements ITerraformableBlock
{
	public static String[] metadata = new String[] {
		"TitanGrunt",
		"TitanSubGrunt",
		"TitanStone",
		"TitanSapphireOre",
		"TitanEmeraldOre",
		"TitanDiamondOre",
		"TitanCoalOre",
		"TitanLapisOre",
		"TitanRedstoneOre"
	};

	private static final String[] ORE_TEXTURES = new String[] {
		"overworld/sapphiremoonore",
		"proximasystem/proxima_b/proxima_b_emerald_ore",
		"barnardssystem/barnardaC/diamond_ore",
		"barnardssystem/barnardaC/coal_ore",
		"barnardssystem/barnardaC/lapis_ore",
		"barnardssystem/barnardaC/redstone_ore"
	};

	protected IIcon[] textures = new IIcon[this.metadata.length];

    public TitanBlocks()
    {
        super(Material.rock);
        this.setBlockName("TitanBlocks");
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
	public boolean isTerraformable(World world, int x, int y, int z)
	{
		return true;
	}

    @Override
    public int damageDropped(int meta)
    {
        switch (meta)
        {
            case 3:
                return 6; // Sapphire item metadata.
            case 7:
                return 4; // Lapis lazuli dye metadata.
            case 4:
            case 5:
            case 6:
            case 8:
                return 0;
            default:
                return meta;
        }
    }

    @Override
    public Item getItemDropped(int meta, Random random, int fortune)
    {
        switch (meta)
        {
            case 3:
                return GSItems.BasicItems;
            case 4:
                return Items.emerald;
            case 5:
                return Items.diamond;
            case 6:
                return Items.coal;
            case 7:
                return Items.dye;
            case 8:
                return Items.redstone;
            default:
                return Item.getItemFromBlock(this);
        }
    }

    @Override
    public int quantityDropped(int meta, int fortune, Random random)
    {
        int bonus = 0;
        int defaultCount = 0;

        if (meta == 3)
        {
            bonus = 2;
        }
        else if (meta == 7)
        {
            bonus = 2;
            defaultCount = 8;
        }
        else if (meta == 8)
        {
            bonus = 2;
            defaultCount = 4;
        }

        if (fortune > 0 && Item.getItemFromBlock(this) != this.getItemDropped(meta, random, fortune))
        {
            int fortuneMultiplier = random.nextInt(fortune + 2) - 1;
            if (fortuneMultiplier < 0)
            {
                fortuneMultiplier = 0;
            }
            return (1 + defaultCount) * (fortuneMultiplier + 1) + bonus;
        }

        return 1 + defaultCount + random.nextInt(bonus + 1);
    }

    @Override
    public int getDamageValue(World world, int x, int y, int z)
    {
        return world.getBlockMetadata(x, y, z);
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase entity, ItemStack stack)
    {
        world.setBlockMetadataWithNotify(x, y, z, stack.getItemDamage(), 3);
    }

	@Override
	public void registerBlockIcons(IIconRegister iconRegister)
	{
		super.registerBlockIcons(iconRegister);
		for (int i = 0; i < this.metadata.length; i++)
		{
			String texture = i < 3
					? "solarsystem/titan/" + this.metadata[i].toLowerCase()
					: ORE_TEXTURES[i - 3];
			this.textures[i] = iconRegister.registerIcon(GalaxySpace.ASSET_PREFIX + ":" + texture);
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
}
