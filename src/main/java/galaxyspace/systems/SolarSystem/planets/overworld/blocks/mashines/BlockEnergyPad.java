package galaxyspace.systems.SolarSystem.planets.overworld.blocks.mashines;

import java.util.List;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import galaxyspace.GalaxySpace;
import galaxyspace.core.registers.items.GSItemBlockDesc.IBlockShiftDesc;
import galaxyspace.core.util.GSCreativeTabs;
import galaxyspace.systems.SolarSystem.planets.overworld.tile.TileEntityEnergyPad;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockEnergyPad extends BlockContainer implements IBlockShiftDesc
{
    private IIcon iconSide;
    private IIcon iconTop;
    private IIcon iconTopActive;

    public BlockEnergyPad()
    {
        super(Material.iron);
        this.setBlockName("EnergyPad");
        this.setBlockTextureName(GalaxySpace.ASSET_PREFIX + ":overworld/energy_pad_side");
        this.setHardness(1.0F);
        this.setResistance(8.0F);
        this.setStepSound(Block.soundTypeMetal);
        this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.2F, 1.0F);
    }

    @Override
    public CreativeTabs getCreativeTabToDisplayOn()
    {
        return GSCreativeTabs.GSBlocksTab;
    }

    @Override
    public void registerBlockIcons(IIconRegister iconRegister)
    {
        this.iconSide = iconRegister.registerIcon(GalaxySpace.ASSET_PREFIX + ":overworld/energy_pad_side");
        this.iconTop = iconRegister.registerIcon(GalaxySpace.ASSET_PREFIX + ":overworld/energy_pad_top");
        this.iconTopActive = iconRegister.registerIcon(GalaxySpace.ASSET_PREFIX + ":overworld/energy_pad_top_on");
        this.blockIcon = this.iconSide;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int metadata)
    {
        return side == 1 ? this.iconTop : this.iconSide;
    }

    @Override
    public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side)
    {
        if (side == 1)
        {
            TileEntity tile = world.getTileEntity(x, y, z);
            if (tile instanceof TileEntityEnergyPad && ((TileEntityEnergyPad) tile).isCollide)
            {
                return this.iconTopActive;
            }
            return this.iconTop;
        }
        return this.iconSide;
    }

    @Override
    public int getRenderType()
    {
        return 0;
    }

    @Override
    public boolean isOpaqueCube()
    {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock()
    {
        return false;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int metadata)
    {
        return new TileEntityEnergyPad();
    }

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity)
    {
        if (entity instanceof EntityPlayer)
        {
            TileEntity tile = world.getTileEntity(x, y, z);
            if (tile instanceof TileEntityEnergyPad)
            {
                ((TileEntityEnergyPad) tile).chargePlayer((EntityPlayer) entity);
            }
        }
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    @Override
    public void getSubBlocks(Item item, CreativeTabs tab, List items)
    {
        items.add(new ItemStack(this, 1, 0));
    }

    @Override
    public int damageDropped(int metadata)
    {
        return 0;
    }

    @Override
    public String getDescription(int meta)
    {
        return GCCoreUtil.translate("tile.EnergyPad.desc");
    }

    @Override
    public String getShiftDescription(int meta)
    {
        return GCCoreUtil.translate("tile.EnergyPad.desc");
    }

    @Override
    public boolean showDescription(int meta)
    {
        return true;
    }
}
