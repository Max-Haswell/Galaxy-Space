package galaxyspace.core.util;

import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;

/**
 * Helpers for fluid-handler implementations that must keep tank and chunk-save
 * state in sync when fluid is transferred by pipes or filled containers.
 */
public final class FluidContainerTransferUtils
{
    private FluidContainerTransferUtils()
    {
    }

    public static int fillTank(FluidTank tank, FluidStack resource, boolean doFill, TileEntity owner)
    {
        if (tank == null || resource == null || resource.getFluid() == null || resource.amount <= 0)
        {
            return 0;
        }

        int filled = tank.fill(resource, doFill);
        if (doFill && filled > 0 && owner != null)
        {
            owner.markDirty();
        }
        return filled;
    }

    public static FluidStack drainTank(FluidTank tank, int amount, boolean doDrain, TileEntity owner)
    {
        if (tank == null || amount <= 0)
        {
            return null;
        }

        FluidStack drained = tank.drain(amount, doDrain);
        if (doDrain && drained != null && drained.amount > 0 && owner != null)
        {
            owner.markDirty();
        }
        return drained;
    }

    /**
     * Fills a tank completely from a one-way container, or from all items in a
     * stack when the fluid registry supplies reusable empty containers. The
     * input is changed only after the complete fluid amount has been accepted,
     * so an incompatible or over-capacity tank never consumes the filled item.
     */
    public static boolean transferToTank(FluidTank tank, FluidStack containedFluid,
            ItemStack[] inventory, int slot, TileEntity owner)
    {
        if (tank == null || containedFluid == null || containedFluid.getFluid() == null
                || containedFluid.amount <= 0 || inventory == null || slot < 0 || slot >= inventory.length)
        {
            return false;
        }

        ItemStack container = inventory[slot];
        if (container == null || container.stackSize <= 0)
        {
            return false;
        }

        ItemStack emptyContainer = FluidContainerRegistry.drainFluidContainer(container);
        if (emptyContainer != null)
        {
            emptyContainer = emptyContainer.copy();
        }
        int containerCount = 1;
        if (emptyContainer != null)
        {
            containerCount = container.stackSize;
            if (containerCount > emptyContainer.getMaxStackSize())
            {
                return false;
            }
            emptyContainer.stackSize = containerCount;
        }

        long transferAmount = (long) containedFluid.amount * containerCount;
        if (transferAmount <= 0 || transferAmount > Integer.MAX_VALUE)
        {
            return false;
        }

        FluidStack transfer = containedFluid.copy();
        transfer.amount = (int) transferAmount;
        if (tank.fill(transfer, false) != transfer.amount)
        {
            return false;
        }

        int filled = fillTank(tank, transfer, true, owner);
        if (filled != transfer.amount)
        {
            if (filled > 0)
            {
                drainTank(tank, filled, true, owner);
            }
            return false;
        }

        if (emptyContainer != null)
        {
            inventory[slot] = emptyContainer;
        }
        else
        {
            container.stackSize--;
            if (container.stackSize <= 0)
            {
                inventory[slot] = null;
            }
        }

        return true;
    }
}
