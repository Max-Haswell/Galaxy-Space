package galaxyspace.systems.SolarSystem.planets.overworld.inventory;

import galaxyspace.core.integration.minetweaker.handlers.MTHandler_RocketAssembly;
import galaxyspace.core.registers.items.GSItems;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class SlotRocketAssembly extends Slot
{
    private final int index;

    public SlotRocketAssembly(IInventory inventory, int index, int x, int y)
    {
        super(inventory, index, x, y);
        this.index = index;
    }

    @Override
    public boolean isItemValid(ItemStack stack)
    {
        if (stack == null)
        {
            return false;
        }

        switch (this.index)
        {
            case 2:
                return MTHandler_RocketAssembly.itemIsMaterialForSlot(0, stack) || this.isRocketPart(stack, 0);
            case 3:
                return MTHandler_RocketAssembly.itemIsMaterialForSlot(1, stack) || this.isRocketPart(stack, 1);
            case 4:
                return MTHandler_RocketAssembly.itemIsMaterialForSlot(2, stack) || this.isRocketPart(stack, 1);
            case 5:
                return MTHandler_RocketAssembly.itemIsMaterialForSlot(3, stack) || this.isRocketPart(stack, 2);
            case 6:
                return MTHandler_RocketAssembly.itemIsMaterialForSlot(4, stack) || this.isRocketPart(stack, 3);
            case 7:
                return MTHandler_RocketAssembly.itemIsMaterialForSlot(5, stack) || this.isRocketPart(stack, 3);
            case 8:
                return MTHandler_RocketAssembly.itemIsMaterialForSlot(6, stack) || this.isRocketPart(stack, 4);
            case 9:
                return MTHandler_RocketAssembly.itemIsMaterialForSlot(7, stack) || this.isRocketPart(stack, 4);
            case 10:
            case 11:
            case 12:
                return stack.getItem() == Item.getItemFromBlock(Blocks.chest);
            default:
                return false;
        }
    }

    private boolean isRocketPart(ItemStack stack, int firstMetadata)
    {
        if (stack.getItem() != GSItems.RocketParts)
        {
            return false;
        }

        int metadata = stack.getItemDamage();
        return metadata >= firstMetadata && metadata <= firstMetadata + 20 && (metadata - firstMetadata) % 5 == 0;
    }

    /**
     * Returns the maximum stack size for a given slot (usually the same as
     * getInventoryStackLimit(), but 1 in the case of armor slots)
     */
    @Override
    public int getSlotStackLimit()
    {
        return 1;
    }
}
