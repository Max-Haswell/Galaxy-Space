package galaxyspace.systems.SolarSystem.planets.overworld.tile;

import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseElectricBlockWithInventory;
import net.minecraft.item.ItemStack;

/**
 * Adds defensive slot bounds checks to GalaxySpace machines backed by the
 * Galacticraft electric-block inventory implementation.
 */
public abstract class TileEntitySafeElectricBlockWithInventory extends TileBaseElectricBlockWithInventory
{
    @Override
    public int getSizeInventory()
    {
        ItemStack[] items = this.getContainingItems();
        return items == null ? 0 : items.length;
    }

    @Override
    public ItemStack getStackInSlot(int slot)
    {
        ItemStack[] items = this.getContainingItems();
        return items != null && slot >= 0 && slot < items.length ? items[slot] : null;
    }

    @Override
    public ItemStack decrStackSize(int slot, int amount)
    {
        ItemStack[] items = this.getContainingItems();
        if (items == null || slot < 0 || slot >= items.length || amount <= 0 || items[slot] == null)
        {
            return null;
        }

        ItemStack result;
        if (items[slot].stackSize <= amount)
        {
            result = items[slot];
            items[slot] = null;
        }
        else
        {
            result = items[slot].splitStack(amount);
            if (items[slot].stackSize <= 0)
            {
                items[slot] = null;
            }
        }

        this.markDirty();
        return result;
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int slot)
    {
        ItemStack[] items = this.getContainingItems();
        if (items == null || slot < 0 || slot >= items.length || items[slot] == null)
        {
            return null;
        }

        ItemStack result = items[slot];
        items[slot] = null;
        this.markDirty();
        return result;
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack)
    {
        ItemStack[] items = this.getContainingItems();
        if (items == null || slot < 0 || slot >= items.length)
        {
            return;
        }

        items[slot] = stack;
        if (stack != null && stack.stackSize > this.getInventoryStackLimit())
        {
            stack.stackSize = this.getInventoryStackLimit();
        }

        this.markDirty();
    }
}
