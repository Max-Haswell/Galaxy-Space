package galaxyspace.systems.SolarSystem.planets.overworld.inventory;

import galaxyspace.systems.SolarSystem.planets.overworld.tile.TileEntityConverterSurface;
import micdoodle8.mods.galacticraft.core.energy.item.ItemElectricBase;
import micdoodle8.mods.galacticraft.core.inventory.SlotSpecific;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.inventory.SlotFurnace;
import net.minecraft.item.ItemStack;

public class ContainerConverterSurface extends Container
{
    private TileEntityConverterSurface tileEntity;

    public ContainerConverterSurface(InventoryPlayer par1InventoryPlayer, TileEntityConverterSurface tileEntity)
    {
        this.tileEntity = tileEntity;
        //this.addSlotToContainer(new SlotSpecific(tileEntity, 0, 7, 7, new ItemStack(GCItems.bucketFuel)));
        this.addSlotToContainer(new Slot(tileEntity, 1, 7, 7));
        int var3;

        this.addSlotToContainer(new SlotSpecific(tileEntity, 2, 41, 14, new ItemStack(Items.dye, 1, 15)));
        this.addSlotToContainer(new SlotSpecific(tileEntity, 3, 41, 41, new ItemStack(Items.wheat_seeds, 1, 0)));
        this.addSlotToContainer(new Slot(tileEntity, 4, 74, 27));
        this.addSlotToContainer(new SlotFurnace(par1InventoryPlayer.player, tileEntity, 5, 138, 27));
        
        // Battery Slot
        this.addSlotToContainer(new SlotSpecific(tileEntity, 0, 77, 93, ItemElectricBase.class));
        
        for (var3 = 0; var3 < 3; ++var3)
        {
            for (int var4 = 0; var4 < 9; ++var4)
            {
                this.addSlotToContainer(new Slot(par1InventoryPlayer, var4 + var3 * 9 + 9, 8 + var4 * 18, 118 + var3 * 18));
            }
        }

        for (var3 = 0; var3 < 9; ++var3)
        {
            this.addSlotToContainer(new Slot(par1InventoryPlayer, var3, 8 + var3 * 18, 176));
        }
    }

    @Override
    public void onContainerClosed(EntityPlayer entityplayer)
    {
        super.onContainerClosed(entityplayer);
    }

    @Override
    public boolean canInteractWith(EntityPlayer par1EntityPlayer)
    {
        return this.tileEntity.isUseableByPlayer(par1EntityPlayer);
    }

    /**
     * Called to transfer a stack from one inventory to the other eg. when shift
     * clicking.
     */
    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index)
    {
        final int machineSlotCount = 6;
        final int playerInventoryStart = machineSlotCount;
        final int playerMainInventoryEnd = playerInventoryStart + 27;

        if (index < 0 || index >= this.inventorySlots.size())
        {
            return null;
        }

        Slot slot = (Slot) this.inventorySlots.get(index);
        if (slot == null || !slot.getHasStack())
        {
            return null;
        }

        ItemStack stack = slot.getStack();
        ItemStack original = stack.copy();
        boolean moved;

        if (index < machineSlotCount)
        {
            moved = this.mergeItemStack(stack, playerInventoryStart, this.inventorySlots.size(), true);
            if (moved && index == 5)
            {
                slot.onSlotChange(stack, original);
            }
        }
        else if (index < playerMainInventoryEnd)
        {
            moved = false;
            for (int machineSlot = 0; machineSlot < 5; machineSlot++)
            {
                if (this.mergeItemStack(stack, machineSlot, machineSlot + 1, false))
                {
                    moved = true;
                    break;
                }
            }

            if (!moved)
            {
                moved = this.mergeItemStack(stack, playerMainInventoryEnd, this.inventorySlots.size(), false);
            }
        }
        else
        {
            moved = false;
            for (int machineSlot = 0; machineSlot < 5; machineSlot++)
            {
                if (this.mergeItemStack(stack, machineSlot, machineSlot + 1, false))
                {
                    moved = true;
                    break;
                }
            }

            if (!moved)
            {
                moved = this.mergeItemStack(stack, playerInventoryStart, playerMainInventoryEnd, false);
            }
        }

        if (!moved || stack.stackSize == original.stackSize)
        {
            return null;
        }

        if (stack.stackSize == 0)
        {
            slot.putStack((ItemStack) null);
        }
        else
        {
            slot.onSlotChanged();
        }

        slot.onPickupFromSlot(player, stack);
        return original;
    }
}
