package galaxyspace.systems.SolarSystem.planets.overworld.inventory;

import galaxyspace.api.item.IModificationItem;
import galaxyspace.systems.SolarSystem.planets.overworld.tile.TileEntityModificationTable;
import micdoodle8.mods.galacticraft.core.inventory.SlotSpecific;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class ContainerModificationTable extends Container{
	
	private TileEntityModificationTable tileEntity;
	 
	public ContainerModificationTable(InventoryPlayer par1InventoryPlayer, TileEntityModificationTable tileEntity) {
		this.tileEntity = tileEntity;

		this.addSlotToContainer(new SlotSpecific(tileEntity, 0, 10, 60, IModificationItem.class));

		int var3;

		for (var3 = 0; var3 < 3; ++var3) {
			for (int var4 = 0; var4 < 9; ++var4) {
				this.addSlotToContainer(new Slot(par1InventoryPlayer, var4 + var3 * 9 + 9, 8 + var4 * 18, 127 + var3 * 18));
			}
		}

		for (var3 = 0; var3 < 9; ++var3) {
			this.addSlotToContainer(new Slot(par1InventoryPlayer, var3, 8 + var3 * 18, 185));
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
        return this.tileEntity != null && this.tileEntity.isUseableByPlayer(par1EntityPlayer);
    }

    public TileEntityModificationTable getTileEntity()
    {
        return this.tileEntity;
    }
    
    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int slotIndex)
    {
        if (slotIndex < 0 || slotIndex >= this.inventorySlots.size())
        {
            return null;
        }

        Slot slot = (Slot) this.inventorySlots.get(slotIndex);
        if (slot == null || !slot.getHasStack())
        {
            return null;
        }

        ItemStack source = slot.getStack();
        ItemStack original = source.copy();

        if (slotIndex == 0)
        {
            if (!this.mergeItemStack(source, 1, this.inventorySlots.size(), true))
            {
                return null;
            }
        }
        else if (source.getItem() instanceof IModificationItem)
        {
            if (!this.mergeItemStack(source, 0, 1, false))
            {
                return null;
            }
        }
        else if (slotIndex < 28)
        {
            if (!this.mergeItemStack(source, 28, this.inventorySlots.size(), false))
            {
                return null;
            }
        }
        else if (!this.mergeItemStack(source, 1, 28, false))
        {
            return null;
        }

        if (source.stackSize == 0)
        {
            slot.putStack(null);
        }
        else
        {
            slot.onSlotChanged();
        }

        if (source.stackSize == original.stackSize)
        {
            return null;
        }

        slot.onPickupFromSlot(player, source);
        return original;
    }
}
