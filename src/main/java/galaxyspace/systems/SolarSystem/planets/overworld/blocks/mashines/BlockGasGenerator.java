package galaxyspace.systems.SolarSystem.planets.overworld.blocks.mashines;

import java.util.List;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import galaxyspace.GalaxySpace;
import galaxyspace.core.configs.GSConfigEnergy;
import galaxyspace.core.registers.items.GSItemBlockDesc.IBlockShiftDesc;
import galaxyspace.core.util.GSCreativeTabs;
import galaxyspace.systems.SolarSystem.planets.overworld.tile.TileEntityGasGenerator;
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

public class BlockGasGenerator extends BlockTileGC implements IBlockShiftDesc
{
    private IIcon iconMachineSide;
    private IIcon iconOutput;
    private IIcon iconFluidInput;
    private IIcon iconGasGenerator;

    public BlockGasGenerator()
    {
        super(GCBlocks.machine);
        this.setHardness(1.0F);
        this.setStepSound(Block.soundTypeMetal);
        this.setBlockTextureName(GalacticraftCore.TEXTURE_PREFIX + "machine");
        this.setBlockName("GasGenerator");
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
        this.iconOutput = iconRegister.registerIcon(GalacticraftCore.TEXTURE_PREFIX + "machine_output");
        this.iconFluidInput = iconRegister.registerIcon(GalacticraftCore.TEXTURE_PREFIX + "machine_fuel_input");
        this.iconMachineSide = iconRegister.registerIcon(GalacticraftCore.TEXTURE_PREFIX + "machine_side");
        this.iconGasGenerator = iconRegister.registerIcon(GalaxySpace.ASSET_PREFIX + ":overworld/gas_generator");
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
        if (side == 0 || side == 1)
        {
            return this.blockIcon;
        }

        ForgeDirection facing = getFrontDirection(metadata);
        if (side == facing.ordinal() || side == facing.getOpposite().ordinal())
        {
            return this.iconGasGenerator;
        }
        if (side == getFluidInputDirection(metadata).ordinal())
        {
            return this.iconFluidInput;
        }
        if (side == getElectricalOutputDirection(metadata).ordinal())
        {
            return this.iconOutput;
        }
        return this.iconMachineSide;
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack)
    {
        int angle = MathHelper.floor_double(placer.rotationYaw * 4.0F / 360.0F + 0.5D) & 3;
        // Match 1.12's horizontal facing order: the machine faces the player.
        int metadata = (angle + 2) & 3;
        world.setBlockMetadataWithNotify(x, y, z, metadata, 3);
    }

    @Override
    public boolean onUseWrench(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ)
    {
        int metadata = world.getBlockMetadata(x, y, z);
        int facing = getHorizontalMetadata(rotateClockwise(getFrontDirection(metadata)));
        world.setBlockMetadataWithNotify(x, y, z, (metadata & 12) | facing, 3);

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
        return new TileEntityGasGenerator();
    }

    public static ForgeDirection getFrontDirection(int metadata)
    {
        switch (metadata & 3)
        {
            case 0:
                return ForgeDirection.SOUTH;
            case 1:
                return ForgeDirection.WEST;
            case 2:
                return ForgeDirection.NORTH;
            case 3:
            default:
                return ForgeDirection.EAST;
        }
    }

    public static ForgeDirection getFluidInputDirection(int metadata)
    {
        return rotateClockwise(getFrontDirection(metadata));
    }

    public static ForgeDirection getElectricalOutputDirection(int metadata)
    {
        return rotateCounterClockwise(getFrontDirection(metadata));
    }

    private static int getHorizontalMetadata(ForgeDirection direction)
    {
        switch (direction)
        {
            case SOUTH:
                return 0;
            case WEST:
                return 1;
            case NORTH:
                return 2;
            case EAST:
                return 3;
            default:
                return 0;
        }
    }

    private static ForgeDirection rotateClockwise(ForgeDirection direction)
    {
        switch (direction)
        {
            case NORTH:
                return ForgeDirection.EAST;
            case EAST:
                return ForgeDirection.SOUTH;
            case SOUTH:
                return ForgeDirection.WEST;
            case WEST:
                return ForgeDirection.NORTH;
            default:
                return direction;
        }
    }

    private static ForgeDirection rotateCounterClockwise(ForgeDirection direction)
    {
        switch (direction)
        {
            case NORTH:
                return ForgeDirection.WEST;
            case WEST:
                return ForgeDirection.SOUTH;
            case SOUTH:
                return ForgeDirection.EAST;
            case EAST:
                return ForgeDirection.NORTH;
            default:
                return direction;
        }
    }

    public ItemStack getGasGenerator()
    {
        return new ItemStack(this, 1, 0);
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    @Override
    public void getSubBlocks(Item item, CreativeTabs tab, List items)
    {
        items.add(this.getGasGenerator());
    }

    @Override
    public int damageDropped(int metadata)
    {
        return 0;
    }

    @Override
    public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z)
    {
        return this.getGasGenerator();
    }

    @Override
    public String getDescription(int meta)
    {
        return GCCoreUtil.translate("tile.coefficient.desc") + ": x" + GSConfigEnergy.coefficientGasGenerator;
    }

    @Override
    public String getShiftDescription(int meta)
    {
        return GCCoreUtil.translate("tile.GasGenerator.desc");
    }

    @Override
    public boolean showDescription(int meta)
    {
        return true;
    }
}
