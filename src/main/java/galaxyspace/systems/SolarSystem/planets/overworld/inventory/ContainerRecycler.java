package galaxyspace.systems.SolarSystem.planets.overworld.inventory;

import galaxyspace.systems.SolarSystem.planets.overworld.tile.TileEntityRecycler;
import micdoodle8.mods.galacticraft.core.energy.item.ItemElectricBase;
import micdoodle8.mods.galacticraft.core.inventory.SlotSpecific;
import micdoodle8.mods.galacticraft.core.items.ItemCanisterGeneric;
import galaxyspace.systems.SolarSystem.planets.overworld.items.ItemGSCanisterGeneric;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.inventory.SlotFurnace;
import net.minecraft.item.ItemBucket;
import net.minecraft.item.ItemStack;

public class ContainerRecycler extends Container
{
    private static final int MACHINE_SLOT_COUNT = TileEntityRecycler.SLOT_UPGRADE_LAST + 1;
    private final TileEntityRecycler tileEntity;

    public ContainerRecycler(InventoryPlayer playerInventory, final TileEntityRecycler tileEntity)
    {
        this.tileEntity = tileEntity;

        this.addSlotToContainer(new SlotSpecific(tileEntity, TileEntityRecycler.SLOT_BATTERY, 79, 101, ItemElectricBase.class));
        this.addSlotToContainer(new Slot(tileEntity, TileEntityRecycler.SLOT_INPUT, 45, 19));
        this.addSlotToContainer(new SlotSpecific(tileEntity, TileEntityRecycler.SLOT_FLUID_CONTAINER, 148, 19,
                ItemGSCanisterGeneric.class, ItemCanisterGeneric.class, ItemBucket.class)
        {
            @Override
            public boolean isItemValid(ItemStack stack)
            {
                return tileEntity.isItemValidForSlot(TileEntityRecycler.SLOT_FLUID_CONTAINER, stack);
            }

            @Override
            public int getSlotStackLimit()
            {
                return 1;
            }
        });
        this.addSlotToContainer(new SlotFurnace(playerInventory.player, tileEntity, TileEntityRecycler.SLOT_OUTPUT, 105, 45));
        this.addSlotToContainer(new Slot(tileEntity, TileEntityRecycler.SLOT_LIQUID_INPUT, 79, 19)
        {
            @Override
            public boolean isItemValid(ItemStack stack)
            {
                return tileEntity.isItemValidForSlot(TileEntityRecycler.SLOT_LIQUID_INPUT, stack);
            }

            @Override
            public int getSlotStackLimit()
            {
                return 1;
            }
        });
        this.addSlotToContainer(new SlotFurnace(playerInventory.player, tileEntity, TileEntityRecycler.SLOT_OUTPUT_2, 105, 66));

        for (int slot = TileEntityRecycler.SLOT_UPGRADE_FIRST; slot <= TileEntityRecycler.SLOT_UPGRADE_LAST; slot++)
        {
            final int upgradeSlot = slot;
            this.addSlotToContainer(new Slot(tileEntity, upgradeSlot, 176, 18 + (21 * (upgradeSlot - TileEntityRecycler.SLOT_UPGRADE_FIRST)))
            {
                @Override
                public boolean isItemValid(ItemStack stack)
                {
                    return tileEntity.isItemValidForSlot(upgradeSlot, stack);
                }

                @Override
                public int getSlotStackLimit()
                {
                    return 1;
                }
            });
        }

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

            if (index < MACHINE_SLOT_COUNT)
            {
                if (!this.mergeItemStack(stack, MACHINE_SLOT_COUNT, this.inventorySlots.size(), true))
                {
                    return null;
                }

                if (index == TileEntityRecycler.SLOT_OUTPUT || index == TileEntityRecycler.SLOT_OUTPUT_2)
                {
                    slot.onSlotChange(stack, original);
                }
            }
            else if (this.tileEntity.isItemValidForSlot(TileEntityRecycler.SLOT_BATTERY, stack))
            {
                if (!this.mergeItemStack(stack, TileEntityRecycler.SLOT_BATTERY,
                        TileEntityRecycler.SLOT_BATTERY + 1, false))
                {
                    return null;
                }
            }
            else if (this.tileEntity.isItemValidForSlot(TileEntityRecycler.SLOT_LIQUID_INPUT, stack))
            {
                if (!this.mergeItemStack(stack, TileEntityRecycler.SLOT_LIQUID_INPUT,
                        TileEntityRecycler.SLOT_LIQUID_INPUT + 1, false))
                {
                    return null;
                }
            }
            else if (this.tileEntity.isItemValidForSlot(TileEntityRecycler.SLOT_FLUID_CONTAINER, stack))
            {
                if (!this.mergeItemStack(stack, TileEntityRecycler.SLOT_FLUID_CONTAINER,
                        TileEntityRecycler.SLOT_FLUID_CONTAINER + 1, false))
                {
                    return null;
                }
            }
            else if (this.tileEntity.isItemValidForSlot(TileEntityRecycler.SLOT_UPGRADE_FIRST, stack))
            {
                if (!this.mergeItemStack(stack, TileEntityRecycler.SLOT_UPGRADE_FIRST,
                        MACHINE_SLOT_COUNT, false))
                {
                    return null;
                }
            }
            else if (!this.mergeItemStack(stack, TileEntityRecycler.SLOT_INPUT,
                    TileEntityRecycler.SLOT_INPUT + 1, false))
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
