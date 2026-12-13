package galaxyspace.systems.SolarSystem.planets.overworld.inventory;

import galaxyspace.systems.SolarSystem.planets.overworld.tile.TileEntityGasCollector;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class ContainerGasCollector extends Container
{
    private final TileEntityGasCollector tileEntity;

    public ContainerGasCollector(InventoryPlayer playerInventory, final TileEntityGasCollector tileEntity)
    {
        this.tileEntity = tileEntity;
        this.addSlotToContainer(new Slot(tileEntity, 0, 79, 101)
        {
            @Override
            public boolean isItemValid(ItemStack stack)
            {
                return tileEntity.isItemValidForSlot(0, stack);
            }

            @Override
            public int getSlotStackLimit()
            {
                return 1;
            }
        });
        this.addSlotToContainer(new Slot(tileEntity, 1, 80, 19)
        {
            @Override
            public boolean isItemValid(ItemStack stack)
            {
                return tileEntity.isItemValidForSlot(1, stack);
            }

            @Override
            public int getSlotStackLimit()
            {
                return 1;
            }
        });

        for (int row = 0; row < 3; row++)
        {
            for (int column = 0; column < 9; column++)
            {
                this.addSlotToContainer(new Slot(playerInventory, column + row * 9 + 9,
                        8 + column * 18, 127 + row * 18));
            }
        }

        for (int column = 0; column < 9; column++)
        {
            this.addSlotToContainer(new Slot(playerInventory, column, 8 + column * 18, 185));
        }
    }

    @Override
    public boolean canInteractWith(EntityPlayer player)
    {
        return this.tileEntity.isUseableByPlayer(player);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index)
    {
        if (index < 0 || index >= this.inventorySlots.size())
        {
            return null;
        }

        ItemStack original = null;
        Slot slot = (Slot) this.inventorySlots.get(index);

        if (slot != null && slot.getHasStack())
        {
            ItemStack stack = slot.getStack();
            original = stack.copy();

            if (index < 2)
            {
                if (!this.mergeItemStack(stack, 2, 38, true))
                {
                    return null;
                }
            }
            else if (this.tileEntity.isItemValidForSlot(0, stack))
            {
                if (!this.mergeItemStack(stack, 0, 1, false))
                {
                    return null;
                }
            }
            else if (this.tileEntity.isItemValidForSlot(1, stack))
            {
                if (!this.mergeItemStack(stack, 1, 2, false))
                {
                    return null;
                }
            }
            else if (index < 29)
            {
                if (!this.mergeItemStack(stack, 29, 38, false))
                {
                    return null;
                }
            }
            else if (!this.mergeItemStack(stack, 2, 29, false))
            {
                return null;
            }

            if (stack.stackSize == 0)
            {
                slot.putStack(null);
            }
            else
            {
                slot.onSlotChanged();
            }

            if (stack.stackSize == original.stackSize)
            {
                return null;
            }

            slot.onPickupFromSlot(player, stack);
        }

        return original;
    }
}
