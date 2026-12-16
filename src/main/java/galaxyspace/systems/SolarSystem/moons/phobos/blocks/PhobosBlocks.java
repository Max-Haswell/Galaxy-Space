package galaxyspace.systems.SolarSystem.moons.phobos.blocks;

import java.util.List;
import java.util.Random;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import galaxyspace.GalaxySpace;
import galaxyspace.core.util.GSCreativeTabs;
import micdoodle8.mods.galacticraft.api.block.IDetectableResource;
import micdoodle8.mods.galacticraft.api.block.ITerraformableBlock;
import micdoodle8.mods.galacticraft.core.items.GCItems;
import micdoodle8.mods.galacticraft.planets.asteroids.items.AsteroidsItems;
import micdoodle8.mods.galacticraft.planets.mars.items.MarsItems;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class PhobosBlocks extends Block implements ITerraformableBlock, IDetectableResource
{
    public static final String[] metadata = new String[] {
            "PhobosRegolite",
            "PhobosStone",
            "PhobosIronOre",
            "PhobosMeteoricIronOre",
            "PhobosNickelOre",
            "PhobosDeshOre"
    };

    private static final String[] textureNames = new String[] {
            "phobos_regolite",
            "phobos_stone",
            "phobos_iron_ore",
            "phobos_meteoriciron_ore",
            "phobos_nickel_ore",
            "phobos_desh_ore"
    };

    protected IIcon[] textures = new IIcon[metadata.length];

    public PhobosBlocks()
    {
        super(Material.rock);
        this.setBlockName("PhobosBlocks");
        this.setHardness(1.0F);
        this.setStepSound(soundTypeStone);
        this.setHarvestLevel("shovel", 1, 0);
        this.setHarvestLevel("pickaxe", 2, 1);
        this.setHarvestLevel("pickaxe", 2, 2);
        this.setHarvestLevel("pickaxe", 3, 3);
        this.setHarvestLevel("pickaxe", 2, 4);
        this.setHarvestLevel("pickaxe", 3, 5);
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
        return false;
    }

    @Override
    public int getDamageValue(World world, int x, int y, int z)
    {
        return world.getBlockMetadata(x, y, z);
    }

    @Override
    public int damageDropped(int metadata)
    {
        switch (metadata)
        {
            case 2:
                return 3;
            case 3:
            case 5:
                return 0;
            default:
                return metadata;
        }
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase entity, ItemStack stack)
    {
        world.setBlockMetadataWithNotify(x, y, z, stack.getItemDamage(), 3);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister iconRegister)
    {
        super.registerBlockIcons(iconRegister);
        for (int meta = 0; meta < this.textureNames.length; meta++)
        {
            this.textures[meta] = iconRegister.registerIcon(
                    GalaxySpace.ASSET_PREFIX + ":solarsystem/phobos/" + this.textureNames[meta]);
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta)
    {
        if (meta < 0 || meta >= this.textures.length)
        {
            return this.textures[0];
        }
        return this.textures[meta];
    }

    @Override
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public void getSubBlocks(Item block, CreativeTabs creativeTabs, List list)
    {
        for (int meta = 0; meta < this.textures.length; meta++)
        {
            list.add(new ItemStack(block, 1, meta));
        }
    }

    @Override
    public Item getItemDropped(int meta, Random random, int fortune)
    {
        switch (meta)
        {
            case 2:
                return AsteroidsItems.basicItem;
            case 3:
                return GCItems.meteoricIronRaw;
            case 5:
                return MarsItems.marsItemBasic;
            default:
                return Item.getItemFromBlock(this);
        }
    }

    @Override
    public int quantityDropped(int meta, int fortune, Random random)
    {
        if (fortune > 0 && Item.getItemFromBlock(this) != this.getItemDropped(meta, random, fortune))
        {
            int bonus = random.nextInt(fortune + 2) - 1;
            if (bonus < 0)
            {
                bonus = 0;
            }
            return this.quantityDropped(random) * (bonus + 1);
        }
        return this.quantityDropped(random);
    }

    @Override
    public boolean isValueable(int metadata)
    {
        return false;
    }
}
