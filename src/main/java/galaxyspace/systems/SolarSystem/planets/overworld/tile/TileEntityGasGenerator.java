package galaxyspace.systems.SolarSystem.planets.overworld.tile;

import galaxyspace.core.util.FluidContainerTransferUtils;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;

import cpw.mods.fml.relauncher.Side;
import galaxyspace.core.configs.GSConfigEnergy;
import galaxyspace.systems.SolarSystem.planets.overworld.blocks.mashines.BlockGasGenerator;
import micdoodle8.mods.galacticraft.api.transmission.NetworkType;
import micdoodle8.mods.galacticraft.api.transmission.tile.IConnector;
import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseUniversalElectricalSource;
import micdoodle8.mods.galacticraft.core.items.GCItems;
import micdoodle8.mods.galacticraft.core.items.ItemCanisterGeneric;
import micdoodle8.mods.galacticraft.core.network.IPacketReceiver;
import micdoodle8.mods.galacticraft.core.util.Annotations.NetworkedField;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidContainerItem;
import net.minecraftforge.fluids.IFluidHandler;

public class TileEntityGasGenerator extends TileBaseUniversalElectricalSource implements IFluidHandler, IInventory, ISidedInventory, IPacketReceiver, IConnector
{
    public static final float GENERATE_GJ_PER_TICK = 180.0F * GSConfigEnergy.coefficientGasGenerator;
    private static final int TANK_CAPACITY = 5000;
    private static final List<Fuel> REGISTERED_FUELS = new ArrayList<Fuel>();

    @NetworkedField(targetSide = Side.CLIENT)
    public FluidTank fuelTank = new FluidTank(TANK_CAPACITY);

    @NetworkedField(targetSide = Side.CLIENT)
    public float heatGJperTick = 0.0F;

    @NetworkedField(targetSide = Side.CLIENT)
    public int itemCookTime = 0;

    private ItemStack[] containingItems = new ItemStack[1];
    private Fuel currentFuel;
    private float energyModifier = 1.0F;

    public TileEntityGasGenerator()
    {
        this.storage.setMaxExtract(GENERATE_GJ_PER_TICK - 1.0F);
    }

    public static synchronized void registerNewFuel(Fluid fluid, int burnTime, float energyModifier, int drainAmount)
    {
        if (fluid == null || !fluid.isGaseous() || burnTime <= 0 || drainAmount <= 0)
        {
            return;
        }

        removeFuel(fluid);
        REGISTERED_FUELS.add(new Fuel(fluid, burnTime, energyModifier, drainAmount));
    }

    public static synchronized void removeFuel(Fluid fluid)
    {
        if (fluid == null)
        {
            return;
        }

        Iterator<Fuel> iterator = REGISTERED_FUELS.iterator();
        while (iterator.hasNext())
        {
            if (iterator.next().fluid == fluid)
            {
                iterator.remove();
            }
        }
    }

    private static synchronized Fuel getFuel(Fluid fluid)
    {
        if (fluid == null)
        {
            return null;
        }

        for (Fuel fuel : REGISTERED_FUELS)
        {
            if (fuel.fluid == fluid)
            {
                return fuel;
            }
        }

        return null;
    }

    public static boolean isFuel(Fluid fluid)
    {
        return getFuel(fluid) != null;
    }

    public int getScaledFuelLevel(int scale)
    {
        return this.fuelTank.getFluidAmount() * scale / this.fuelTank.getCapacity();
    }

    @Override
    public void updateEntity()
    {
        if (this.heatGJperTick > 0.0F)
        {
            this.receiveEnergyGC(null, this.heatGJperTick, false);
        }

        super.updateEntity();

        if (this.worldObj == null || this.worldObj.isRemote)
        {
            return;
        }

        this.transferContainerToTank();
        this.currentFuel = this.fuelTank.getFluid() == null ? null : getFuel(this.fuelTank.getFluid().getFluid());
        this.smeltItem();
        this.produce();
    }

    private void transferContainerToTank()
    {
        ItemStack container = this.containingItems[0];
        FluidStack containedFluid = this.getFluidFromContainer(container);
        if (container == null || containedFluid == null || containedFluid.amount <= 0 || !isFuel(containedFluid.getFluid()))
        {
            return;
        }

        if (this.fuelTank.getFluid() != null && this.fuelTank.getFluid().getFluid() != containedFluid.getFluid())
        {
            return;
        }

        if (container.getItem() instanceof ItemCanisterGeneric)
        {
            int amountInCanister = ItemCanisterGeneric.EMPTY - container.getItemDamage();
            int amountToTransfer = Math.min(amountInCanister, this.fuelTank.getCapacity() - this.fuelTank.getFluidAmount());
            if (amountToTransfer <= 0)
            {
                return;
            }

            int transferred = FluidContainerTransferUtils.fillTank(this.fuelTank, new FluidStack(containedFluid.getFluid(), amountToTransfer), true, this);
            if (transferred > 0)
            {
                int newDamage = container.getItemDamage() + transferred;
                if (newDamage >= ItemCanisterGeneric.EMPTY)
                {
                    this.containingItems[0] = new ItemStack(GCItems.oilCanister, 1, ItemCanisterGeneric.EMPTY);
                }
                else
                {
                    container.setItemDamage(newDamage);
                }
                this.markDirty();
            }
            return;
        }

        if (container.getItem() instanceof IFluidContainerItem)
        {
            int amountToTransfer = this.fuelTank.fill(containedFluid, false);
            if (amountToTransfer <= 0)
            {
                return;
            }

            FluidStack drained = ((IFluidContainerItem) container.getItem()).drain(container, amountToTransfer, true);
            if (drained != null && drained.amount > 0)
            {
                FluidContainerTransferUtils.fillTank(this.fuelTank, drained, true, this);
                this.markDirty();
            }
            return;
        }

        // Non-canister registry containers cannot be partially consumed. Wait
        // until the full payload fits so no fluid is lost.
        if (this.fuelTank.fill(containedFluid, false) == containedFluid.amount)
        {
            ItemStack emptyContainer = FluidContainerRegistry.drainFluidContainer(container);
            if (emptyContainer != null)
            {
                FluidContainerTransferUtils.fillTank(this.fuelTank, containedFluid, true, this);
                this.containingItems[0] = emptyContainer;
                this.markDirty();
            }
        }
    }

    private FluidStack getFluidFromContainer(ItemStack container)
    {
        if (container == null)
        {
            return null;
        }

        if (container.getItem() instanceof IFluidContainerItem)
        {
            FluidStack fluid = ((IFluidContainerItem) container.getItem()).getFluid(container);
            if (fluid != null)
            {
                return fluid;
            }
        }

        return FluidContainerRegistry.getFluidForFilledItem(container);
    }

    public boolean canProcess()
    {
        if (this.currentFuel == null || this.fuelTank.getFluid() == null || !this.fuelTank.getFluid().getFluid().isGaseous())
        {
            this.heatGJperTick = 0.0F;
            return false;
        }

        if (this.fuelTank.getFluidAmount() < this.currentFuel.drainAmount)
        {
            this.heatGJperTick = 0.0F;
            return false;
        }

        return this.storage.getEnergyStoredGC() < this.storage.getCapacityGC();
    }

    public void smeltItem()
    {
        if (this.canProcess())
        {
            if (this.ticks % this.currentFuel.burnTime == 0)
            {
                FluidContainerTransferUtils.drainTank(this.fuelTank, this.currentFuel.drainAmount, true, this);
            }

            this.energyModifier = this.currentFuel.energyModifier;
            this.heatGJperTick = GENERATE_GJ_PER_TICK * this.energyModifier;
            this.storage.setMaxExtract(this.heatGJperTick + 1.0F);
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound tag)
    {
        super.readFromNBT(tag);
        this.itemCookTime = tag.getInteger("itemCookTime");
        this.heatGJperTick = tag.hasKey("generateRate") ? tag.getFloat("generateRate") : tag.getInteger("generateRateInt");

        this.containingItems = new ItemStack[this.getSizeInventory()];
        NBTTagList items = tag.getTagList("Items", 10);
        for (int index = 0; index < items.tagCount(); index++)
        {
            NBTTagCompound itemTag = items.getCompoundTagAt(index);
            int slot = itemTag.getByte("Slot") & 255;
            if (slot < this.containingItems.length)
            {
                this.containingItems[slot] = ItemStack.loadItemStackFromNBT(itemTag);
            }
        }

        if (tag.hasKey("fuelTank"))
        {
            this.fuelTank.readFromNBT(tag.getCompoundTag("fuelTank"));
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag)
    {
        super.writeToNBT(tag);
        tag.setInteger("itemCookTime", this.itemCookTime);
        tag.setFloat("generateRate", this.heatGJperTick);

        NBTTagList items = new NBTTagList();
        for (int slot = 0; slot < this.containingItems.length; slot++)
        {
            ItemStack stack = this.containingItems[slot];
            if (stack != null)
            {
                NBTTagCompound itemTag = new NBTTagCompound();
                itemTag.setByte("Slot", (byte) slot);
                stack.writeToNBT(itemTag);
                items.appendTag(itemTag);
            }
        }
        tag.setTag("Items", items);

        if (this.fuelTank.getFluid() != null)
        {
            tag.setTag("fuelTank", this.fuelTank.writeToNBT(new NBTTagCompound()));
        }
    }

    @Override
    public int getSizeInventory()
    {
        return this.containingItems.length;
    }

    @Override
    public ItemStack getStackInSlot(int slot)
    {
        if (slot < 0 || slot >= this.getSizeInventory())
        {
            return null;
        }
        return this.containingItems[slot];
    }

    @Override
    public ItemStack decrStackSize(int slot, int amount)
    {
        if (slot < 0 || slot >= this.getSizeInventory() || amount <= 0)
        {
            return null;
        }
        if (this.containingItems[slot] == null)
        {
            return null;
        }

        ItemStack result;
        if (this.containingItems[slot].stackSize <= amount)
        {
            result = this.containingItems[slot];
            this.containingItems[slot] = null;
        }
        else
        {
            result = this.containingItems[slot].splitStack(amount);
            if (this.containingItems[slot].stackSize == 0)
            {
                this.containingItems[slot] = null;
            }
        }

        this.markDirty();
        return result;
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int slot)
    {
        if (slot < 0 || slot >= this.getSizeInventory())
        {
            return null;
        }
        ItemStack stack = this.containingItems[slot];
        this.containingItems[slot] = null;
        if (stack != null)
        {
            this.markDirty();
        }
        return stack;
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack)
    {
        if (slot < 0 || slot >= this.getSizeInventory())
        {
            return;
        }
        this.containingItems[slot] = stack;
        if (stack != null && stack.stackSize > this.getInventoryStackLimit())
        {
            stack.stackSize = this.getInventoryStackLimit();
        }
        this.markDirty();
    }

    @Override
    public String getInventoryName()
    {
        return GCCoreUtil.translate("tile.GasGenerator.name");
    }

    @Override
    public boolean hasCustomInventoryName()
    {
        return true;
    }

    @Override
    public int getInventoryStackLimit()
    {
        return 1;
    }

    @Override
    public boolean isUseableByPlayer(EntityPlayer player)
    {
        return this.worldObj != null && this.worldObj.getTileEntity(this.xCoord, this.yCoord, this.zCoord) == this
                && player.getDistanceSq(this.xCoord + 0.5D, this.yCoord + 0.5D, this.zCoord + 0.5D) <= 64.0D;
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack)
    {
        if (slot != 0 || stack == null || stack.stackSize != 1)
        {
            return false;
        }

        FluidStack fluid = this.getFluidFromContainer(stack);
        return fluid != null && fluid.amount > 0 && fluid.getFluid().isGaseous() && isFuel(fluid.getFluid());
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
        return slot == 0;
    }

    @Override
    public void openInventory()
    {
    }

    @Override
    public void closeInventory()
    {
    }

    @Override
    public float receiveElectricity(ForgeDirection from, float energy, int tier, boolean doReceive)
    {
        return 0.0F;
    }

    @Override
    public EnumSet<ForgeDirection> getElectricalInputDirections()
    {
        return EnumSet.noneOf(ForgeDirection.class);
    }

    @Override
    public EnumSet<ForgeDirection> getElectricalOutputDirections()
    {
        return EnumSet.of(this.getElectricalOutputDirectionMain());
    }

    @Override
    public ForgeDirection getElectricalOutputDirectionMain()
    {
        return BlockGasGenerator.getElectricalOutputDirection(this.getBlockMetadata());
    }

    private ForgeDirection getFluidInputDirection()
    {
        return BlockGasGenerator.getFluidInputDirection(this.getBlockMetadata());
    }

    @Override
    public boolean canConnect(ForgeDirection direction, NetworkType type)
    {
        return direction != null && direction != ForgeDirection.UNKNOWN && type == NetworkType.POWER
                && direction == this.getElectricalOutputDirectionMain();
    }

    @Override
    public boolean canDrain(ForgeDirection from, Fluid fluid)
    {
        return false;
    }

    @Override
    public int fill(ForgeDirection from, FluidStack resource, boolean doFill)
    {
        if (from != this.getFluidInputDirection() || resource == null || resource.amount <= 0
                || resource.getFluid() == null || !resource.getFluid().isGaseous() || !isFuel(resource.getFluid()))
        {
            return 0;
        }

        return FluidContainerTransferUtils.fillTank(this.fuelTank, resource, doFill, this);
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
        if (from != this.getFluidInputDirection() || fluid == null || !fluid.isGaseous() || !isFuel(fluid))
        {
            return false;
        }

        return this.fuelTank.getFluidAmount() < this.fuelTank.getCapacity()
                && (this.fuelTank.getFluid() == null || this.fuelTank.getFluid().getFluid() == fluid);
    }

    @Override
    public FluidTankInfo[] getTankInfo(ForgeDirection from)
    {
        return new FluidTankInfo[] { new FluidTankInfo(this.fuelTank) };
    }

    private static final class Fuel
    {
        private final Fluid fluid;
        private final int burnTime;
        private final float energyModifier;
        private final int drainAmount;

        private Fuel(Fluid fluid, int burnTime, float energyModifier, int drainAmount)
        {
            this.fluid = fluid;
            this.burnTime = burnTime;
            this.energyModifier = energyModifier;
            this.drainAmount = drainAmount;
        }
    }
}
