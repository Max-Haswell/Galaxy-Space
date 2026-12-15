package galaxyspace.systems.SolarSystem.planets.overworld.tile;

import galaxyspace.core.util.FluidContainerTransferUtils;

import cpw.mods.fml.common.Optional;
import cpw.mods.fml.relauncher.Side;
import galaxyspace.systems.SolarSystem.planets.overworld.blocks.mashines.BlockGasGenerator;
import mekanism.api.gas.Gas;
import mekanism.api.gas.GasStack;
import mekanism.api.gas.IGasHandler;
import micdoodle8.mods.galacticraft.api.transmission.NetworkType;
import micdoodle8.mods.galacticraft.core.energy.item.ItemElectricBase;
import micdoodle8.mods.galacticraft.core.network.IPacketReceiver;
import micdoodle8.mods.galacticraft.core.util.Annotations.NetworkedField;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.OxygenUtil;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

/** Burns gaseous fluid supplied through the side pipe. */
@Optional.Interface(modid = "Mekanism", iface = "mekanism.api.gas.IGasHandler")
public class TileEntityGasBurner extends TileEntitySafeElectricBlockWithInventory implements IFluidHandler, ISidedInventory, IPacketReceiver, IGasHandler
{
    private static final int PROCESS_TIME_REQUIRED = 20;
    private static final int TANK_CAPACITY = 3000;
    private static final int FLUID_PER_CYCLE = 100;

    @NetworkedField(targetSide = Side.CLIENT)
    public int processTicks;

    @NetworkedField(targetSide = Side.CLIENT)
    public FluidTank gasTank = new FluidTank(TANK_CAPACITY);

    private ItemStack[] containingItems = new ItemStack[1];

    public TileEntityGasBurner()
    {
        this.storage.setCapacity(15000.0F);
        this.storage.setMaxExtract(ConfigManagerCore.hardMode ? 45.0F : 25.0F);
        this.setTierGC(1);
    }

    @Override
    public void updateEntity()
    {
        super.updateEntity();

        if (this.worldObj == null || this.worldObj.isRemote)
        {
            return;
        }

        if (!this.canProcess() || !this.hasEnoughEnergyToRun)
        {
            this.processTicks = 0;
            return;
        }

        if (this.processTicks <= 0)
        {
            this.processTicks = PROCESS_TIME_REQUIRED;
        }
        else if (--this.processTicks <= 0)
        {
            this.burnGas();
            this.processTicks = this.canProcess() ? PROCESS_TIME_REQUIRED : 0;
        }
    }

    public boolean canProcess()
    {
        FluidStack fluid = this.gasTank.getFluid();
        return fluid != null && fluid.amount >= FLUID_PER_CYCLE && fluid.getFluid() != null
                && fluid.getFluid().isGaseous();
    }

    private void burnGas()
    {
        if (!this.canProcess())
        {
            return;
        }

        int fireX = this.xCoord;
        int fireY = this.yCoord + 1;
        int fireZ = this.zCoord;
        AxisAlignedBB fireSpace = AxisAlignedBB.getBoundingBox(fireX, fireY, fireZ,
                fireX + 1.0D, fireY + 1.0D, fireZ + 1.0D);

        if (this.worldObj.isAirBlock(fireX, fireY, fireZ)
                && OxygenUtil.isAABBInBreathableAirBlock(this.worldObj, fireSpace, false))
        {
            this.worldObj.setBlock(fireX, fireY, fireZ, Blocks.fire, 0, 3);
        }

        FluidContainerTransferUtils.drainTank(this.gasTank, FLUID_PER_CYCLE, true, this);
        this.markDirty();
    }

    public int getScaledTankLevel(int scale)
    {
        return this.gasTank.getFluidAmount() * scale / this.gasTank.getCapacity();
    }

    @Override
    public void readFromNBT(NBTTagCompound tag)
    {
        super.readFromNBT(tag);
        this.processTicks = tag.getInteger("gasBurnerProcessTicks");
        this.containingItems = this.readStandardItemsFromNBT(tag);
        if (tag.hasKey("gasBurnerTank"))
        {
            this.gasTank.readFromNBT(tag.getCompoundTag("gasBurnerTank"));
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag)
    {
        super.writeToNBT(tag);
        tag.setInteger("gasBurnerProcessTicks", this.processTicks);
        this.writeStandardItemsToNBT(tag);
        if (this.gasTank.getFluid() != null)
        {
            tag.setTag("gasBurnerTank", this.gasTank.writeToNBT(new NBTTagCompound()));
        }
    }

    @Override
    protected ItemStack[] getContainingItems()
    {
        return this.containingItems;
    }

    @Override
    public int getInventoryStackLimit()
    {
        return 1;
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack)
    {
        if (slot < 0 || slot >= this.getSizeInventory() || stack == null)
        {
            return false;
        }
        return slot == 0 && stack != null && stack.stackSize == 1
                && ItemElectricBase.isElectricItem(stack.getItem());
    }

    @Override
    public int[] getAccessibleSlotsFromSide(int side)
    {
        return new int[] { 0 };
    }

    @Override
    public boolean canInsertItem(int slot, ItemStack stack, int side)
    {
        if (slot < 0 || slot >= this.getSizeInventory() || stack == null)
        {
            return false;
        }
        return this.isItemValidForSlot(slot, stack);
    }

    @Override
    public boolean canExtractItem(int slot, ItemStack stack, int side)
    {
        if (slot < 0 || slot >= this.getSizeInventory() || stack == null)
        {
            return false;
        }
        return slot == 0 && stack != null && ItemElectricBase.isElectricItemEmpty(stack);
    }

    @Override
    public ItemStack getBatteryInSlot()
    {
        return this.containingItems[0];
    }

    @Override
    public ForgeDirection getElectricInputDirection()
    {
        return ForgeDirection.DOWN;
    }

    @Override
    public boolean shouldUseEnergy()
    {
        return this.canProcess();
    }

    @Override
    public boolean canConnect(ForgeDirection direction, NetworkType type)
    {
        if (direction == null || direction == ForgeDirection.UNKNOWN)
        {
            return false;
        }
        return type == NetworkType.POWER && direction == ForgeDirection.DOWN;
    }

    @Override
    public String getInventoryName()
    {
        return GCCoreUtil.translate("tile.GasBurner.name");
    }

    @Override
    public boolean hasCustomInventoryName()
    {
        return true;
    }

    private ForgeDirection getFluidInputDirection()
    {
        return BlockGasGenerator.getElectricalOutputDirection(this.getBlockMetadata());
    }

    @Override
    public int fill(ForgeDirection from, FluidStack resource, boolean doFill)
    {
        if (resource == null || resource.amount <= 0 || resource.getFluid() == null
                || !this.canFill(from, resource.getFluid()))
        {
            return 0;
        }
        return FluidContainerTransferUtils.fillTank(this.gasTank, resource, doFill, this);
    }

    @Override
    public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain)
    {
        return null;
    }

    @Override
    public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain)
    {
        return null;
    }

    @Override
    public boolean canFill(ForgeDirection from, Fluid fluid)
    {
        return from == this.getFluidInputDirection() && fluid != null && fluid.isGaseous()
                && this.gasTank.getFluidAmount() < this.gasTank.getCapacity()
                && (this.gasTank.getFluid() == null || this.gasTank.getFluid().getFluid() == fluid);
    }

    @Override
    public boolean canDrain(ForgeDirection from, Fluid fluid)
    {
        return false;
    }

    @Optional.Method(modid = "Mekanism")
    @Override
    public int receiveGas(ForgeDirection side, GasStack stack, boolean doTransfer)
    {
        if (stack == null || stack.getGas() == null || stack.amount <= 0)
        {
            return 0;
        }

        Fluid gas = stack.getGas().getFluid();
        if (!this.canFill(side, gas))
        {
            return 0;
        }

        return FluidContainerTransferUtils.fillTank(this.gasTank, new FluidStack(gas, stack.amount), doTransfer, this);
    }

    @Optional.Method(modid = "Mekanism")
    @Deprecated
    @Override
    public int receiveGas(ForgeDirection side, GasStack stack)
    {
        return this.receiveGas(side, stack, true);
    }

    @Optional.Method(modid = "Mekanism")
    @Override
    public GasStack drawGas(ForgeDirection side, int amount, boolean doTransfer)
    {
        return null;
    }

    @Optional.Method(modid = "Mekanism")
    @Deprecated
    @Override
    public GasStack drawGas(ForgeDirection side, int amount)
    {
        return null;
    }

    @Optional.Method(modid = "Mekanism")
    @Override
    public boolean canReceiveGas(ForgeDirection side, Gas type)
    {
        return type != null && this.canFill(side, type.getFluid());
    }

    @Optional.Method(modid = "Mekanism")
    @Override
    public boolean canDrawGas(ForgeDirection side, Gas type)
    {
        return false;
    }

    @Override
    public FluidTankInfo[] getTankInfo(ForgeDirection from)
    {
        return new FluidTankInfo[] { new FluidTankInfo(this.gasTank) };
    }
}
