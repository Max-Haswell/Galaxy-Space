package galaxyspace.systems.SolarSystem.planets.overworld.blocks.mashines;

import java.util.List;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import galaxyspace.GalaxySpace;
import galaxyspace.core.registers.items.GSItemBlockDesc.IBlockShiftDesc;
import galaxyspace.core.util.GSCreativeTabs;
import galaxyspace.systems.SolarSystem.planets.overworld.tile.TileEntityGasCollector;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.blocks.BlockTileGC;
import micdoodle8.mods.galacticraft.core.blocks.GCBlocks;
import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseUniversalElectrical;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class BlockGasCollector extends BlockTileGC implements IBlockShiftDesc
{
    private IIcon iconCollector;
    private IIcon iconCollectorTop;
    private IIcon iconMachineSide;
    private IIcon iconMachineInput;
    private IIcon iconFluidOutput;

    public BlockGasCollector()
    {
        super(GCBlocks.machine);
        this.setHardness(1.0F);
        this.setStepSound(Block.soundTypeMetal);
        this.setBlockTextureName(GalacticraftCore.TEXTURE_PREFIX + "machine");
        this.setBlockName("GasCollector");
    }

    @Override
    public CreativeTabs getCreativeTabToDisplayOn()
    {
        return GSCreativeTabs.GSBlocksTab;
    }

    @Override
    public int getRenderType()
    {
        return GalaxySpace.proxy.getBlockRender(this);
    }

    @Override
    public void registerBlockIcons(IIconRegister iconRegister)
    {
        this.blockIcon = iconRegister.registerIcon(GalacticraftCore.TEXTURE_PREFIX + "machine");
        this.iconCollector = iconRegister.registerIcon(GalaxySpace.ASSET_PREFIX + ":overworld/gas_collector");
        this.iconCollectorTop = iconRegister.registerIcon(GalaxySpace.ASSET_PREFIX + ":overworld/gas_collector_top");
        this.iconMachineSide = iconRegister.registerIcon(GalacticraftCore.TEXTURE_PREFIX + "machine_side");
        this.iconMachineInput = iconRegister.registerIcon(GalacticraftCore.TEXTURE_PREFIX + "machine_input");
        this.iconFluidOutput = iconRegister.registerIcon(GalaxySpace.ASSET_PREFIX + ":overworld/machine_water_output");
    }

    @Override
    public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side)
    {
        return this.getIcon(side, world.getBlockMetadata(x, y, z));
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int metadata)
    {
        if (side == ForgeDirection.UP.ordinal())
        {
            return this.iconCollectorTop;
        }
        if (side == ForgeDirection.DOWN.ordinal())
        {
            return this.iconMachineInput;
        }
        if (side == BlockGasGenerator.getFrontDirection(metadata).ordinal())
        {
            return this.iconCollector;
        }
        if (side == BlockGasGenerator.getElectricalOutputDirection(metadata).ordinal())
        {
            return this.iconFluidOutput;
        }
        return this.iconMachineSide;
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack)
    {
        int angle = MathHelper.floor_double(placer.rotationYaw * 4.0F / 360.0F + 0.5D) & 3;
        world.setBlockMetadataWithNotify(x, y, z, (angle + 2) & 3, 3);
    }

    @Override
    public boolean onUseWrench(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ)
    {
        int metadata = world.getBlockMetadata(x, y, z);
        ForgeDirection facing = BlockGasGenerator.getFrontDirection(metadata);
        int nextFacing;

        switch (facing)
        {
            case NORTH:
                nextFacing = 3;
                break;
            case EAST:
                nextFacing = 0;
                break;
            case SOUTH:
                nextFacing = 1;
                break;
            case WEST:
            default:
                nextFacing = 2;
                break;
        }

        world.setBlockMetadataWithNotify(x, y, z, (metadata & 12) | nextFacing, 3);
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TileBaseUniversalElectrical)
        {
            ((TileBaseUniversalElectrical) tile).updateFacing();
        }
        return true;
    }

    @Override
    public boolean onMachineActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ)
    {
        if (!world.isRemote)
        {
            player.openGui(GalaxySpace.instance, -1, world, x, y, z);
        }
        return true;
    }

    @Override
    public TileEntity createTileEntity(World world, int metadata)
    {
        return new TileEntityGasCollector();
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
    public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z)
    {
        return new ItemStack(this, 1, 0);
    }

    @Override
    public String getDescription(int meta)
    {
        return GCCoreUtil.translate("tile.GasCollector.desc");
    }

    @Override
    public String getShiftDescription(int meta)
    {
        return GCCoreUtil.translate("tile.GasCollector.desc");
    }

    @Override
    public boolean showDescription(int meta)
    {
        return true;
    }
}
