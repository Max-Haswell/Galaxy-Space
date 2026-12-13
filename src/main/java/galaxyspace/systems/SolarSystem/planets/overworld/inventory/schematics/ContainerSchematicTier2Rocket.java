package galaxyspace.systems.SolarSystem.planets.overworld.inventory.schematics;

import galaxyspace.core.util.GSRecipeUtil;
import micdoodle8.mods.galacticraft.core.inventory.SlotRocketBenchResult;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryCraftResult;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ContainerSchematicTier2Rocket extends Container {

	public InventorySchematicTier2Rocket craftMatrix = new InventorySchematicTier2Rocket(this);
    public IInventory craftResult = new InventoryCraftResult();
    private final World worldObj;

    public ContainerSchematicTier2Rocket(InventoryPlayer par1InventoryPlayer, int x, int y, int z)
    {
        final int change = 27;
        final int xOffset = -10;
        this.worldObj = par1InventoryPlayer.player.worldObj;
        this.addSlotToContainer(new SlotRocketBenchResult(par1InventoryPlayer.player, this.craftMatrix, this.craftResult, 0, 145, 95 + change));
        int var6;
        int var7;

        // Cone
        this.addSlotToContainer(new SlotSchematicTier2Rocket(this.craftMatrix, 1, 48 + xOffset, change, x, y, z, par1InventoryPlayer.player));

        // Body
        for (var6 = 0; var6 < 5; ++var6)
        {
            this.addSlotToContainer(new SlotSchematicTier2Rocket(this.craftMatrix, 2 + var6, 39 + xOffset, -6 + var6 * 18 + 25 + change, x, y, z, par1InventoryPlayer.player));
        }

        // Body Right
        for (var6 = 0; var6 < 5; ++var6)
        {
            this.addSlotToContainer(new SlotSchematicTier2Rocket(this.craftMatrix, 7 + var6, 57 + xOffset, -6 + var6 * 18 + 25 + change, x, y, z, par1InventoryPlayer.player));
        }

        // Left fins
        this.addSlotToContainer(new SlotSchematicTier2Rocket(this.craftMatrix, 12, 20 + xOffset, 73 + change, x, y, z, par1InventoryPlayer.player));
        this.addSlotToContainer(new SlotSchematicTier2Rocket(this.craftMatrix, 13, 20 + xOffset, 91 + change, x, y, z, par1InventoryPlayer.player));
        this.addSlotToContainer(new SlotSchematicTier2Rocket(this.craftMatrix, 14, 20 + xOffset, 110 + change, x, y, z, par1InventoryPlayer.player));

        // Engine
        this.addSlotToContainer(new SlotSchematicTier2Rocket(this.craftMatrix, 15, 48 + xOffset, 110 + change, x, y, z, par1InventoryPlayer.player));

        // Right fins
        this.addSlotToContainer(new SlotSchematicTier2Rocket(this.craftMatrix, 16, 76 + xOffset, 73 + change, x, y, z, par1InventoryPlayer.player));
        this.addSlotToContainer(new SlotSchematicTier2Rocket(this.craftMatrix, 17, 76 + xOffset, 91 + change, x, y, z, par1InventoryPlayer.player));
        this.addSlotToContainer(new SlotSchematicTier2Rocket(this.craftMatrix, 18, 76 + xOffset, 110 + change, x, y, z, par1InventoryPlayer.player));

        // Addons
        for (int var8 = 0; var8 < 3; var8++)
        {
            this.addSlotToContainer(new SlotSchematicTier2Rocket(this.craftMatrix, 19 + var8, 113 + var8 * 24, 11 + change, x, y, z, par1InventoryPlayer.player));
        }
        
        // Addons GS
        for (int var8 = 0; var8 < 3; var8++)
        {
            this.addSlotToContainer(new SlotSchematicTier2Rocket(this.craftMatrix, 22 + var8, 80, 9 + var8 * 21 + change, x, y, z, par1InventoryPlayer.player));
        }
        
        this.addSlotToContainer(new SlotSchematicTier2Rocket(this.craftMatrix, 25, 145, 44 + change, x, y, z, par1InventoryPlayer.player));

        // Player inv:

        for (var6 = 0; var6 < 3; ++var6)
        {
            for (var7 = 0; var7 < 9; ++var7)
            {
                this.addSlotToContainer(new Slot(par1InventoryPlayer, var7 + var6 * 9 + 9, 17 + var7 * 18, 144 + var6 * 18 + change));
            }
        }

        for (var6 = 0; var6 < 9; ++var6)
        {
            this.addSlotToContainer(new Slot(par1InventoryPlayer, var6, 17 + var6 * 18, 18 + 184 + change));
        }

        this.onCraftMatrixChanged(this.craftMatrix);
    }

    @Override
    public void onContainerClosed(EntityPlayer par1EntityPlayer)
    {
        super.onContainerClosed(par1EntityPlayer);

        if (!this.worldObj.isRemote)
        {
            for (int var2 = 1; var2 < this.craftMatrix.getSizeInventory(); ++var2)
            {
                final ItemStack var3 = this.craftMatrix.getStackInSlotOnClosing(var2);

                if (var3 != null)
                {
                    par1EntityPlayer.entityDropItem(var3, 0.0F);
                }
            }
        }
    }

    @Override
    public void onCraftMatrixChanged(IInventory par1IInventory)
    {
        this.craftResult.setInventorySlotContents(0, GSRecipeUtil.findMatchingSpaceshipT2Recipe(this.craftMatrix));
    }

    @Override
    public boolean canInteractWith(EntityPlayer par1EntityPlayer)
    {
        return true;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer par1EntityPlayer, int par1)
    {
        if (par1 < 0 || par1 >= this.inventorySlots.size())
        {
            return null;
        }

        final Slot slot = (Slot) this.inventorySlots.get(par1);
        if (slot == null || !slot.getHasStack())
        {
            return null;
        }

        final ItemStack stack = slot.getStack();
        final ItemStack originalStack = stack.copy();
        final int playerInventoryStart = this.craftMatrix.getSizeInventory();
        final int playerMainInventoryEnd = playerInventoryStart + 27;
        final int playerInventoryEnd = this.inventorySlots.size();

        if (par1 < playerInventoryStart)
        {
            if (!this.mergeItemStack(stack, playerInventoryStart, playerInventoryEnd, false))
            {
                return null;
            }

            if (par1 == 0)
            {
                slot.onSlotChange(stack, originalStack);
            }
        }
        else
        {
            boolean movedToCraftingGrid = false;
            for (int craftingSlotIndex = 1; craftingSlotIndex < playerInventoryStart; craftingSlotIndex++)
            {
                final Slot craftingSlot = (Slot) this.inventorySlots.get(craftingSlotIndex);
                if (!craftingSlot.getHasStack() && craftingSlot.isItemValid(stack)
                        && this.mergeOneItem(stack, craftingSlotIndex, craftingSlotIndex + 1, false))
                {
                    movedToCraftingGrid = true;
                    break;
                }
            }

            if (!movedToCraftingGrid)
            {
                if (par1 < playerMainInventoryEnd)
                {
                    if (!this.mergeItemStack(stack, playerMainInventoryEnd, playerInventoryEnd, false))
                    {
                        return null;
                    }
                }
                else if (par1 < playerInventoryEnd)
                {
                    if (!this.mergeItemStack(stack, playerInventoryStart, playerMainInventoryEnd, false))
                    {
                        return null;
                    }
                }
                else
                {
                    return null;
                }
            }
        }

        if (stack.stackSize == 0)
        {
            slot.putStack(null);
        }
        else
        {
            slot.onSlotChanged();
        }

        if (stack.stackSize == originalStack.stackSize)
        {
            return null;
        }

        slot.onPickupFromSlot(par1EntityPlayer, stack);
        return originalStack;
    }

    protected boolean mergeOneItem(ItemStack par1ItemStack, int par2, int par3, boolean par4)
    {
        boolean flag1 = false;
        if (par1ItemStack.stackSize > 0)
        {
            Slot slot;
            ItemStack slotStack;

            for (int k = par2; k < par3; k++)
            {
                slot = (Slot) this.inventorySlots.get(k);
                slotStack = slot.getStack();

                if (slotStack == null)
                {
                    ItemStack stackOneItem = par1ItemStack.copy();
                    stackOneItem.stackSize = 1;
                    par1ItemStack.stackSize--;
                    slot.putStack(stackOneItem);
                    slot.onSlotChanged();
                    flag1 = true;
                    break;
                }
            }
        }

        return flag1;
    }
}
