package galaxyspace.systems.SolarSystem.planets.overworld.tile;

import galaxyspace.core.util.FluidContainerTransferUtils;

import cpw.mods.fml.relauncher.Side;
import galaxyspace.core.registers.fluids.GSFluids;
import galaxyspace.core.registers.items.GSItems;
import galaxyspace.systems.SolarSystem.planets.overworld.blocks.mashines.BlockGasGenerator;
import micdoodle8.mods.galacticraft.core.energy.item.ItemElectricBase;
import micdoodle8.mods.galacticraft.core.items.GCItems;
import micdoodle8.mods.galacticraft.core.items.ItemCanisterGeneric;
import micdoodle8.mods.galacticraft.core.network.IPacketReceiver;
import micdoodle8.mods.galacticraft.core.util.Annotations.NetworkedField;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.FluidUtil;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.planets.asteroids.items.AsteroidsItems;
import net.minecraft.block.Block;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidBlock;
import net.minecraftforge.fluids.IFluidHandler;

/**
 * Collects source blocks of gaseous fluids from the air above the machine.
 * The scan volume is fixed in this legacy port; output is available through
 * the side pipe or the canister slot.
 */
public class TileEntityGasCollector extends TileEntitySafeElectricBlockWithInventory implements IFluidHandler, ISidedInventory, IPacketReceiver
{
    private static final int PROCESS_TIME_REQUIRED = 30;
    private static final int TANK_CAPACITY = 5000;
    private static final int SOURCE_FLUID_AMOUNT = FluidContainerRegistry.BUCKET_VOLUME;
    private static final int SCAN_RADIUS = 2;
    private static final int SCAN_WIDTH = SCAN_RADIUS * 2 + 1;
    private static final int SCAN_HEIGHT = SCAN_RADIUS + 1;
    private static final int SCAN_POSITION_COUNT = SCAN_WIDTH * SCAN_WIDTH * SCAN_HEIGHT;

    @NetworkedField(targetSide = Side.CLIENT)
    public int processTimeRequired = PROCESS_TIME_REQUIRED;

    @NetworkedField(targetSide = Side.CLIENT)
    public int processTicks = 0;

    @NetworkedField(targetSide = Side.CLIENT)
    public FluidTank gasTank = new FluidTank(TANK_CAPACITY);

    private ItemStack[] containingItems = new ItemStack[2];
    private int scanIndex;
    private int candidateIndex = -1;
    private boolean candidateChecked;

    public TileEntityGasCollector()
    {
        this.storage.setCapacity(20000.0F);
        this.storage.setMaxExtract(ConfigManagerCore.hardMode ? 60.0F : 45.0F);
        this.setTierGC(1);
    }

    @Override
    public void updateEntity()
    {
        if (this.worldObj != null)
        {
            this.candidateChecked = false;
            this.candidateIndex = -1;
        }

        super.updateEntity();

        if (this.worldObj == null || this.worldObj.isRemote)
        {
            return;
        }

        this.transferTankToContainer();

        if (!this.canProcess())
        {
            this.processTicks = 0;
            return;
        }

        if (!this.hasEnoughEnergyToRun)
        {
            this.processTicks = 0;
            return;
        }

        if (this.processTicks <= 0)
        {
            this.processTicks = this.processTimeRequired;
        }
        else if (--this.processTicks <= 0)
        {
            this.collectGasBlock();
            this.candidateChecked = false;
            this.candidateIndex = -1;
            this.processTicks = this.canProcess() ? this.processTimeRequired : 0;
        }
    }

    private boolean hasTankSpaceForSource()
    {
        return this.gasTank.getCapacity() - this.gasTank.getFluidAmount() >= SOURCE_FLUID_AMOUNT;
    }

    /** Cache one scan per tick because the energy base may ask this repeatedly. */
    private int findCandidateIndex()
    {
        if (this.candidateChecked)
        {
            return this.candidateIndex;
        }

        this.candidateChecked = true;
        this.candidateIndex = -1;

        if (this.worldObj == null || !this.hasTankSpaceForSource())
        {
            return this.candidateIndex;
        }

        FluidStack stored = this.gasTank.getFluid();
        for (int checked = 0; checked < SCAN_POSITION_COUNT; checked++)
        {
            int index = (this.scanIndex + checked) % SCAN_POSITION_COUNT;
            int x = this.xCoord + this.getOffsetX(index);
            int y = this.yCoord + this.getOffsetY(index);
            int z = this.zCoord + this.getOffsetZ(index);

            // Do not force-load neighboring chunks; an unloaded scan position is simply skipped.
            if (!this.worldObj.checkChunksExist(x, y, z, x, y, z))
            {
                continue;
            }

            if (this.worldObj.getBlockMetadata(x, y, z) != 0)
            {
                continue;
            }

            Block block = this.worldObj.getBlock(x, y, z);
            if (!(block instanceof IFluidBlock))
            {
                continue;
            }

            Fluid fluid = ((IFluidBlock) block).getFluid();
            if (fluid == null || !fluid.isGaseous() || (stored != null && stored.getFluid() != fluid))
            {
                continue;
            }

            if (this.gasTank.fill(new FluidStack(fluid, SOURCE_FLUID_AMOUNT), false) == SOURCE_FLUID_AMOUNT)
            {
                this.candidateIndex = index;
                break;
            }
        }

        return this.candidateIndex;
    }

    public boolean canProcess()
    {
        return this.findCandidateIndex() >= 0;
    }

    private boolean collectGasBlock()
    {
        int index = this.findCandidateIndex();
        if (index < 0)
        {
            return false;
        }

        int x = this.xCoord + this.getOffsetX(index);
        int y = this.yCoord + this.getOffsetY(index);
        int z = this.zCoord + this.getOffsetZ(index);
        if (!this.worldObj.checkChunksExist(x, y, z, x, y, z))
        {
            return false;
        }

        Block block = this.worldObj.getBlock(x, y, z);
        int metadata = this.worldObj.getBlockMetadata(x, y, z);

        if (metadata != 0 || !(block instanceof IFluidBlock))
        {
            return false;
        }

        Fluid fluid = ((IFluidBlock) block).getFluid();
        if (fluid == null || !fluid.isGaseous())
        {
            return false;
        }

        FluidStack source = new FluidStack(fluid, SOURCE_FLUID_AMOUNT);
        if (this.gasTank.fill(source, false) != SOURCE_FLUID_AMOUNT || !this.worldObj.setBlockToAir(x, y, z))
        {
            return false;
        }

        int filled = FluidContainerTransferUtils.fillTank(this.gasTank, source, true, this);
        if (filled != SOURCE_FLUID_AMOUNT)
        {
            if (filled > 0)
            {
                FluidContainerTransferUtils.drainTank(this.gasTank, filled, true, this);
            }
            this.worldObj.setBlock(x, y, z, block, metadata, 3);
            return false;
        }

        this.scanIndex = (index + 1) % SCAN_POSITION_COUNT;
        this.markDirty();
        return true;
    }

    private int getOffsetX(int index)
    {
        return index % SCAN_WIDTH - SCAN_RADIUS;
    }

    private int getOffsetZ(int index)
    {
        return (index / SCAN_WIDTH) % SCAN_WIDTH - SCAN_RADIUS;
    }

    private int getOffsetY(int index)
    {
        return index / (SCAN_WIDTH * SCAN_WIDTH);
    }

    private void transferTankToContainer()
    {
        ItemStack container = this.containingItems[1];
        FluidStack fluid = this.gasTank.getFluid();
        if (container == null || container.stackSize != 1 || fluid == null || fluid.amount <= 0)
        {
            return;
        }

        if (container.getItem() instanceof ItemCanisterGeneric)
        {
            Item canisterType = this.getCanisterForFluid(fluid.getFluid());
            if (canisterType == null)
            {
                return;
            }

            boolean emptyOilCanister = container.getItem() == GCItems.oilCanister
                    && container.getItemDamage() == ItemCanisterGeneric.EMPTY
                    && container.getItem() != canisterType;
            if (container.getItem() != canisterType && !emptyOilCanister)
            {
                return;
            }

            int available = emptyOilCanister ? canisterType.getMaxDamage() - 1 : container.getItemDamage() - 1;
            int amountToFill = Math.min(fluid.amount, available);
            if (amountToFill <= 0)
            {
                return;
            }

            if (emptyOilCanister)
            {
                this.containingItems[1] = new ItemStack(canisterType, 1, canisterType.getMaxDamage() - amountToFill);
            }
            else
            {
                container.setItemDamage(container.getItemDamage() - amountToFill);
            }

            FluidContainerTransferUtils.drainTank(this.gasTank, amountToFill, true, this);
            this.markDirty();
            return;
        }

        ItemStack filledContainer = FluidContainerRegistry.fillFluidContainer(fluid, container);
        if (filledContainer == null || (filledContainer.getItem() == container.getItem()
                && filledContainer.getItemDamage() == container.getItemDamage()))
        {
            return;
        }

        FluidStack containedFluid = FluidContainerRegistry.getFluidForFilledItem(filledContainer);
        if (containedFluid != null && containedFluid.amount > 0 && containedFluid.amount <= fluid.amount
                && containedFluid.isFluidEqual(fluid))
        {
            this.containingItems[1] = filledContainer;
            FluidContainerTransferUtils.drainTank(this.gasTank, containedFluid.amount, true, this);
            this.markDirty();
        }
    }

    private Item getCanisterForFluid(Fluid fluid)
    {
        if (fluid == GSFluids.NatureGas)
        {
            return GSItems.NatureGasCanister;
        }
        if (fluid == GSFluids.Helium3)
        {
            return GSItems.Helium3Canister;
        }
        if (fluid == GSFluids.HeliumHydrogen)
        {
            return GSItems.HeliumHydrogenCanister;
        }
        String name = fluid.getName();
        if (name != null && name.toLowerCase().contains("methane"))
        {
            return AsteroidsItems.methaneCanister;
        }
        if (name != null && name.equalsIgnoreCase("hydrogen"))
        {
            return GSItems.HydrogenCanister;
        }
        if (name != null && name.toLowerCase().contains("liquidoxygen"))
        {
            return AsteroidsItems.canisterLOX;
        }
        if (name != null && name.toLowerCase().contains("nitrogen"))
        {
            return AsteroidsItems.canisterLN2;
        }
        if (name != null && name.toLowerCase().contains("fuel"))
        {
            return GCItems.fuelCanister;
        }
        if (name != null && name.toLowerCase().contains("oil"))
        {
            return GCItems.oilCanister;
        }
        return null;
    }

    public int getScaledTankLevel(int scale)
    {
        return this.gasTank.getFluidAmount() * scale / this.gasTank.getCapacity();
    }

    @Override
    public void readFromNBT(NBTTagCompound tag)
    {
        super.readFromNBT(tag);
        this.processTicks = tag.getInteger("gasCollectorProcessTicks");
        this.scanIndex = tag.getInteger("gasCollectorScanIndex");
        if (this.scanIndex < 0 || this.scanIndex >= SCAN_POSITION_COUNT)
        {
            this.scanIndex = 0;
        }
        this.containingItems = this.readStandardItemsFromNBT(tag);
        if (tag.hasKey("gasTank"))
        {
            this.gasTank.readFromNBT(tag.getCompoundTag("gasTank"));
        }
        this.candidateChecked = false;
        this.candidateIndex = -1;
    }

    @Override
    public void writeToNBT(NBTTagCompound tag)
    {
        super.writeToNBT(tag);
        tag.setInteger("gasCollectorProcessTicks", this.processTicks);
        tag.setInteger("gasCollectorScanIndex", this.scanIndex);
        this.writeStandardItemsToNBT(tag);
        if (this.gasTank.getFluid() != null)
        {
            tag.setTag("gasTank", this.gasTank.writeToNBT(new NBTTagCompound()));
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
        if (stack.stackSize != 1)
        {
            return false;
        }

        if (slot == 0)
        {
            return ItemElectricBase.isElectricItem(stack.getItem());
        }
        return slot == 1 && FluidUtil.isValidContainer(stack);
    }

    @Override
    public int[] getAccessibleSlotsFromSide(int side)
    {
        return new int[] { 0, 1 };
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
        return slot == 1 || (slot == 0 && ItemElectricBase.isElectricItemEmpty(stack));
    }

    @Override
    public boolean shouldUseEnergy()
    {
        return this.canProcess();
    }

    @Override
    public ForgeDirection getElectricInputDirection()
    {
        return ForgeDirection.DOWN;
    }

    @Override
    public ItemStack getBatteryInSlot()
    {
        return this.containingItems[0];
    }

    @Override
    public String getInventoryName()
    {
        return GCCoreUtil.translate("tile.GasCollector.name");
    }

    @Override
    public boolean hasCustomInventoryName()
    {
        return true;
    }

    @Override
    public int fill(ForgeDirection from, FluidStack resource, boolean doFill)
    {
        return 0;
    }

    @Override
    public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain)
    {
        if (resource == null || resource.getFluid() == null || resource.amount <= 0
                || !this.canDrain(from, resource.getFluid()))
        {
            return null;
        }
        return FluidContainerTransferUtils.drainTank(this.gasTank, resource.amount, doDrain, this);
    }

    @Override
    public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain)
    {
        if (!this.canDrain(from, this.gasTank.getFluid() == null ? null : this.gasTank.getFluid().getFluid()))
        {
            return null;
        }
        return FluidContainerTransferUtils.drainTank(this.gasTank, maxDrain, doDrain, this);
    }

    @Override
    public boolean canFill(ForgeDirection from, Fluid fluid)
    {
        return false;
    }

    @Override
    public boolean canDrain(ForgeDirection from, Fluid fluid)
    {
        return from == this.getFluidOutputDirection() && this.gasTank.getFluid() != null
                && this.gasTank.getFluidAmount() > 0
                && (fluid == null || this.gasTank.getFluid().getFluid() == fluid);
    }

    @Override
    public FluidTankInfo[] getTankInfo(ForgeDirection from)
    {
        return new FluidTankInfo[] { new FluidTankInfo(this.gasTank) };
    }

    private ForgeDirection getFluidOutputDirection()
    {
        return BlockGasGenerator.getElectricalOutputDirection(this.getBlockMetadata());
    }
}
