package galaxyspace.systems.SolarSystem.planets.overworld.tile;

import cpw.mods.fml.relauncher.Side;
import galaxyspace.core.registers.fluids.GSFluids;
import galaxyspace.core.registers.items.GSItems;
import galaxyspace.systems.SolarSystem.planets.overworld.items.ItemGSCanisterGeneric;
import galaxyspace.systems.SolarSystem.planets.overworld.items.ItemRecyclerUpgrade;
import galaxyspace.systems.SolarSystem.planets.overworld.recipe.RecyclerRecipes;
import galaxyspace.systems.SolarSystem.planets.overworld.recipe.RecyclerRecipes.RecycleRecipe;
import micdoodle8.mods.galacticraft.core.energy.item.ItemElectricBase;
import micdoodle8.mods.galacticraft.core.items.ItemCanisterGeneric;
import micdoodle8.mods.galacticraft.core.network.IPacketReceiver;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.planets.asteroids.AsteroidsModule;
import micdoodle8.mods.galacticraft.planets.asteroids.items.AsteroidsItems;
import micdoodle8.mods.galacticraft.core.util.Annotations.NetworkedField;
import net.minecraft.init.Items;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBucket;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

public class TileEntityRecycler extends TileEntitySafeElectricBlockWithInventory implements IFluidHandler, ISidedInventory, IPacketReceiver
{
    public static final int SLOT_BATTERY = 0;
    public static final int SLOT_INPUT = 1;
    public static final int SLOT_FLUID_CONTAINER = 2;
    public static final int SLOT_OUTPUT = 3;
    public static final int SLOT_LIQUID_INPUT = 4;
    public static final int SLOT_OUTPUT_2 = 5;
    public static final int SLOT_UPGRADE_FIRST = 6;
    public static final int SLOT_UPGRADE_LAST = 9;
    private static final int PROCESS_TIME_REQUIRED = 130;

    @NetworkedField(targetSide = Side.CLIENT)
    public int processTimeRequired = PROCESS_TIME_REQUIRED;

    @NetworkedField(targetSide = Side.CLIENT)
    public int processTicks = 0;

    private final int tankCapacity = 3000;
    @NetworkedField(targetSide = Side.CLIENT)
    public FluidTank waterTank = new FluidTank(this.tankCapacity);
    @NetworkedField(targetSide = Side.CLIENT)
    public FluidTank waterTank1 = new FluidTank(this.tankCapacity);
    @NetworkedField(targetSide = Side.CLIENT)
    public FluidTank waterTank2 = new FluidTank(this.tankCapacity);

    // Keep legacy slots 0-4 unchanged for existing recycler saves; add a second output and four upgrade slots.
    private ItemStack[] containingItems = new ItemStack[10];
    //public final Set<EntityPlayer> playersUsing = new HashSet<EntityPlayer>();

    //private boolean initialised = false;
    /*
     * @param tier: 1 = Electric Furnace  2 = Electric Arc Furnace
     */
    public TileEntityRecycler()
    {
    	this.storage.setCapacity(25000);
        this.storage.setMaxExtract(ConfigManagerCore.hardMode ? 90 : 75);
        this.setTierGC(1);
    }

    @Override
    public void updateEntity()
    {
        super.updateEntity();

        if (this.worldObj.isRemote)
        {
            return;
        }

        this.checkFluidTankTransfer(SLOT_FLUID_CONTAINER, this.waterTank);
        this.processLiquidInput();

        if (this.hasEnoughEnergyToRun)
        {
            if (this.canProcess())
            {
                // Preserve the tier-2 timing behavior if this tile is ever upgraded by another caller.
                if (this.tierGC == 2)
                {
                    this.processTimeRequired = 200 / (1 + this.poweredByTierGC);
                }
                else
                {
                    this.processTimeRequired = PROCESS_TIME_REQUIRED;
                }

                int speedModules = this.getUpgradeCount(ItemRecyclerUpgrade.SPEED);
                int energyModules = this.getUpgradeCount(ItemRecyclerUpgrade.ENERGY);
                this.storage.setMaxExtract(ConfigManagerCore.hardMode
                        ? 90 + (60 * speedModules) - (20 * energyModules)
                        : 75 + (55 * speedModules) - (15 * energyModules));

                if (this.processTicks <= 0)
                {
                    this.processTicks = this.processTimeRequired;
                }
                else
                {
                    this.processTicks -= 1 + speedModules;
                    if (this.processTicks <= 0)
                    {
                        this.smeltItem();
                        this.processTicks = this.canProcess() ? this.processTimeRequired : 0;
                    }
                }
            }
            else if (this.processTicks > 0 && this.processTicks < this.processTimeRequired)
            {
                // Retain the legacy recycler's gradual cooldown while an output is blocked.
                if (this.worldObj.rand.nextInt(4) == 0)
                {
                    this.processTicks++;
                }
            }
        }
        else
        {
            this.processTicks = 0;
        }
    }

    private void processLiquidInput()
    {
        ItemStack input = this.containingItems[SLOT_LIQUID_INPUT];
        if (input == null)
        {
            return;
        }

        FluidStack liquid = FluidContainerRegistry.getFluidForFilledItem(input);
        if (liquid == null || liquid.getFluid() != GSFluids.LiquidEthaneMethane)
        {
            return;
        }

        boolean bucket = FluidContainerRegistry.isBucket(input) && FluidContainerRegistry.isFilledContainer(input);
        int containerCount = bucket ? input.stackSize : 1;
        int amount = liquid.amount * containerCount;
        FluidStack transfer = new FluidStack(GSFluids.LiquidEthaneMethane, amount);
        if (this.waterTank.fill(transfer, false) != amount)
        {
            return;
        }

        this.waterTank.fill(transfer, true);
        if (bucket)
        {
            this.containingItems[SLOT_LIQUID_INPUT] = new ItemStack(Items.bucket, containerCount);
        }
        else
        {
            input.stackSize--;
            if (input.stackSize <= 0)
            {
                this.containingItems[SLOT_LIQUID_INPUT] = null;
            }
        }
    }

    private void checkFluidTankTransfer(int slot, FluidTank tank)
    {
    	 
        if (this.isValidContainer(this.containingItems[slot]))
        {
        	//GalaxySpace.debug("true");
        	 final FluidStack liquid = tank.getFluid();

            if (liquid != null)
            {
                if (liquid.getFluid() == FluidRegistry.WATER || liquid.getFluid() == FluidRegistry.LAVA)
                {
                    if (this.containingItems[slot].getItem() instanceof ItemBucket)
                    {
                        this.tryFillContainer(tank, liquid, this.containingItems, slot, Items.bucket);
                    }
                    return;
                }
            	if(liquid.getFluid() == GSFluids.Helium3)
            		this.tryFillContainer(tank, liquid, this.containingItems, slot, GSItems.Helium3Canister);
            	if(liquid.getFluid() == AsteroidsModule.fluidMethaneGas)
            		this.tryFillContainer(tank, liquid, this.containingItems, slot, AsteroidsItems.methaneCanister);
            
            	this.tryFillContainer(tank, liquid, this.containingItems, slot, Items.bucket);
            }
        }      
    }
    
    public static boolean isValidContainer(ItemStack slotItem)
    {
        return slotItem != null && slotItem.stackSize == 1 && isValidContainerItem(slotItem);
    }

    private static boolean isValidContainerItem(ItemStack stack)
    {
        return stack != null && (stack.getItem() instanceof ItemCanisterGeneric
                || stack.getItem() instanceof ItemGSCanisterGeneric
                || FluidContainerRegistry.isContainer(stack));
    }
    
    public static void tryFillContainer(FluidTank tank, FluidStack liquid, ItemStack[] inventory, int slot, Item canisterType)
	{
		ItemStack slotItem = inventory[slot];
		boolean isCanister = slotItem.getItem() instanceof ItemGSCanisterGeneric || slotItem.getItem() instanceof ItemCanisterGeneric;
		final int amountToFill = Math.min(liquid.amount, isCanister ? slotItem.getItemDamage() - 1 : FluidContainerRegistry.BUCKET_VOLUME);

		if (amountToFill <= 0 || (isCanister && slotItem.getItem() != canisterType && slotItem.getItemDamage() != ItemGSCanisterGeneric.EMPTY))
			return;
		
		if (isCanister)
		{
			inventory[slot] = new ItemStack(canisterType, 1, slotItem.getItemDamage() - amountToFill);
			tank.drain(amountToFill, true);
		}
		else if (amountToFill == FluidContainerRegistry.BUCKET_VOLUME)
		{
			inventory[slot] = FluidContainerRegistry.fillFluidContainer(liquid, inventory[slot]);

			if (inventory[slot] == null)
			{
				//Failed to fill container: restore item that was there before
				inventory[slot] = slotItem;
			}
			else
			{
				tank.drain(amountToFill, true);
			}
		}
	}
    
    /**
     * @return whether the current input can be processed without losing any output.
     */
    public boolean canProcess()
    {
        ItemStack input = this.containingItems[SLOT_INPUT];
        if (input == null)
        {
            return false;
        }

        RecycleRecipe recipe = RecyclerRecipes.recycling().getRecipe(input);
        if (recipe == null || recipe.getInput() == null || recipe.getInput().stackSize <= 0
                || input.stackSize < recipe.getInput().stackSize)
        {
            return false;
        }

        ItemStack output = recipe.getOutput();
        ItemStack output2 = recipe.getOutput2();
        FluidStack fluid = recipe.getFluidStack();
        if ((output == null || recipe.getChance() <= 0)
                && (output2 == null || recipe.getChance2() <= 0) && fluid == null)
        {
            return false;
        }

        if (!this.canFitOutput(SLOT_OUTPUT, output, recipe.getChance())
                || !this.canFitOutput(SLOT_OUTPUT_2, output2, recipe.getChance2()))
        {
            return false;
        }

        if (fluid != null)
        {
            FluidStack storedFluid = this.waterTank.getFluid();
            if (storedFluid != null && !storedFluid.isFluidEqual(fluid))
            {
                return false;
            }

            if (this.waterTank.fill(fluid, false) < fluid.amount)
            {
                return false;
            }
        }

        return true;
    }

    private boolean canFitOutput(int slot, ItemStack result, int chance)
    {
        if (result == null || result.stackSize <= 0 || chance <= 0)
        {
            return true;
        }

        ItemStack existing = this.containingItems[slot];
        if (existing == null)
        {
            return result.stackSize <= this.getInventoryStackLimit() && result.stackSize <= result.getMaxStackSize();
        }

        if (!existing.isItemEqual(result) || !ItemStack.areItemStackTagsEqual(existing, result))
        {
            return false;
        }

        int combinedSize = existing.stackSize + result.stackSize;
        return combinedSize <= this.getInventoryStackLimit() && combinedSize <= existing.getMaxStackSize();
    }

    private int getUpgradeCount(int upgradeType)
    {
        int count = 0;
        for (int slot = SLOT_UPGRADE_FIRST; slot <= SLOT_UPGRADE_LAST; slot++)
        {
            ItemStack upgrade = this.containingItems[slot];
            if (upgrade != null && upgrade.getItem() == GSItems.RecyclerUpgrades
                    && upgrade.getItemDamage() == upgradeType)
            {
                count++;
            }
        }
        return count;
    }

    private boolean rollOutputChance(int chance)
    {
        return chance >= 100 || chance > 0 && this.worldObj.rand.nextInt(100) < chance;
    }

    private void addOutput(int slot, ItemStack result)
    {
        if (result == null || result.stackSize <= 0)
        {
            return;
        }

        if (this.containingItems[slot] == null)
        {
            this.containingItems[slot] = result.copy();
        }
        else
        {
            this.containingItems[slot].stackSize += result.stackSize;
        }
    }

    /** Processes one complete recipe, including both optional item outputs and fluid. */
    public void smeltItem()
    {
        if (!this.canProcess())
        {
            return;
        }

        ItemStack input = this.containingItems[SLOT_INPUT];
        RecycleRecipe recipe = RecyclerRecipes.recycling().getRecipe(input);
        if (recipe == null)
        {
            return;
        }

        if (this.rollOutputChance(recipe.getChance()))
        {
            this.addOutput(SLOT_OUTPUT, recipe.getOutput());
        }
        if (this.rollOutputChance(recipe.getChance2()))
        {
            this.addOutput(SLOT_OUTPUT_2, recipe.getOutput2());
        }

        input.stackSize -= recipe.getInput().stackSize;
        if (input.stackSize <= 0)
        {
            this.containingItems[SLOT_INPUT] = null;
        }

        if (recipe.getFluidStack() != null)
        {
            this.waterTank.fill(recipe.getFluidStack(), true);
        }

        this.markDirty();
    }

    @Override
    public void readFromNBT(NBTTagCompound par1NBTTagCompound)
    {
        super.readFromNBT(par1NBTTagCompound);

        this.processTicks = par1NBTTagCompound.getInteger("smeltingTicks");
        this.containingItems = this.readStandardItemsFromNBT(par1NBTTagCompound);
        
        if (par1NBTTagCompound.hasKey("waterTank"))        
            this.waterTank.readFromNBT(par1NBTTagCompound.getCompoundTag("waterTank"));
        
        if (par1NBTTagCompound.hasKey("waterTank1"))        
        	this.waterTank1.readFromNBT(par1NBTTagCompound.getCompoundTag("waterTank1"));
        
        if (par1NBTTagCompound.hasKey("waterTank2"))        
        	this.waterTank2.readFromNBT(par1NBTTagCompound.getCompoundTag("waterTank2"));

        // Older builds accepted fluid into waterTank1, but it was never processed or drained.
        // Move compatible legacy contents into the visible recycler tank when loading.
        FluidStack legacyFluid = this.waterTank1.getFluid();
        if (legacyFluid != null)
        {
            int transferred = this.waterTank.fill(legacyFluid.copy(), true);
            if (transferred > 0)
            {
                this.waterTank1.drain(transferred, true);
            }
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound par1NBTTagCompound)
    {
       /* if (this.tierGC == 1 && this.storage.getEnergyStoredGC() > EnergyStorageTile.STANDARD_CAPACITY)
        	this.storage.setEnergyStored(EnergyStorageTile.STANDARD_CAPACITY);*/
        
    	super.writeToNBT(par1NBTTagCompound);
        par1NBTTagCompound.setInteger("smeltingTicks", this.processTicks);
        this.writeStandardItemsToNBT(par1NBTTagCompound);
       
        if (this.waterTank.getFluid() != null)        
            par1NBTTagCompound.setTag("waterTank", this.waterTank.writeToNBT(new NBTTagCompound()));
       
        if (this.waterTank1.getFluid() != null)        
        	par1NBTTagCompound.setTag("waterTank1", this.waterTank1.writeToNBT(new NBTTagCompound()));
        
        if (this.waterTank2.getFluid() != null)        
        	par1NBTTagCompound.setTag("waterTank2", this.waterTank2.writeToNBT(new NBTTagCompound()));
        
    }

    @Override
    protected ItemStack[] getContainingItems()
    {
        return this.containingItems;
    }

    @Override
    public String getInventoryName()
    {
        return GCCoreUtil.translate("tile.Recycler.name");
    }

    @Override
    public boolean hasCustomInventoryName()
    {
        return true;
    }

    /**
     * Returns true if automation is allowed to insert the given stack (ignoring
     * stack size) into the given slot.
     */
    @Override
    public boolean isItemValidForSlot(int slotID, ItemStack itemStack)
    {
        if (slotID < 0 || slotID >= this.getSizeInventory() || itemStack == null)
        {
            return false;
        }
        switch (slotID)
        {
        case SLOT_BATTERY:
            return ItemElectricBase.isElectricItem(itemStack.getItem());
        case SLOT_INPUT:
            return true;
        case SLOT_FLUID_CONTAINER:
            return isValidContainerItem(itemStack);
        case SLOT_LIQUID_INPUT:
            FluidStack liquid = FluidContainerRegistry.getFluidForFilledItem(itemStack);
            return liquid != null && liquid.getFluid() == GSFluids.LiquidEthaneMethane;
        default:
            if (slotID >= SLOT_UPGRADE_FIRST && slotID <= SLOT_UPGRADE_LAST)
            {
                return itemStack.getItem() == GSItems.RecyclerUpgrades
                        && (itemStack.getItemDamage() == ItemRecyclerUpgrade.SPEED
                        || itemStack.getItemDamage() == ItemRecyclerUpgrade.ENERGY);
            }
            return false;
        }
    }

    @Override
    public int[] getAccessibleSlotsFromSide(int side)
    {
        return new int[] { SLOT_BATTERY, SLOT_INPUT, SLOT_OUTPUT, SLOT_LIQUID_INPUT, SLOT_OUTPUT_2 };
    }

    @Override
    public boolean canInsertItem(int slotID, ItemStack itemStack, int side)
    {
        if (slotID < 0 || slotID >= this.getSizeInventory() || itemStack == null)
        {
            return false;
        }
        if (slotID == SLOT_FLUID_CONTAINER)
        {
            return itemStack != null && itemStack.stackSize == 1 && this.isItemValidForSlot(slotID, itemStack);
        }
        if (slotID >= SLOT_UPGRADE_FIRST && slotID <= SLOT_UPGRADE_LAST)
        {
            return itemStack != null && itemStack.stackSize == 1 && this.containingItems[slotID] == null
                    && this.isItemValidForSlot(slotID, itemStack);
        }
        return this.isItemValidForSlot(slotID, itemStack);
    }

    @Override
    public boolean canExtractItem(int slotID, ItemStack itemStack, int side)
    {
        if (slotID < 0 || slotID >= this.getSizeInventory() || itemStack == null)
        {
            return false;
        }
        return slotID == SLOT_OUTPUT || slotID == SLOT_OUTPUT_2;
    }

    @Override
    public boolean shouldUseEnergy()
    {
        return this.processTicks > 0;
    }

    @Override
    public int fill(ForgeDirection from, FluidStack resource, boolean doFill)
    {
        if (from != ForgeDirection.UP || resource == null || resource.amount <= 0 || resource.getFluid() == null
                || FluidRegistry.getFluidName(resource) == null)
        {
            return 0;
        }
        return this.waterTank.fill(resource, doFill);
    }

    @Override
	public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) 
	{
        if (from == null || resource == null || resource.amount <= 0)
        {
            return null;
        }

    	int metaside = this.getBlockMetadata() + 2;
        int side = from.ordinal();
        if (side == (metaside ^ 1) && resource.isFluidEqual(this.waterTank.getFluid()))
        {
            return this.waterTank.drain(resource.amount, doDrain);
        }
		return null;
	}

	@Override
	public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain)
	{
        if (from == null || maxDrain <= 0)
        {
            return null;
        }

		int metaside = this.getBlockMetadata() + 2;
        int side = from.ordinal();
        if (side == (metaside ^ 1))
        {
            return this.waterTank.drain(maxDrain, doDrain);
        }
		return null;
	}

	@Override
    public boolean canFill(ForgeDirection from, Fluid fluid)
    {
        if (from != ForgeDirection.UP || fluid == null)
        {
            return false;
        }

        FluidStack probe = new FluidStack(fluid, 1);
        return FluidRegistry.getFluidName(probe) != null && this.waterTank.fill(probe, false) > 0;
    }

    @Override
    public boolean canDrain(ForgeDirection from, Fluid fluid)
    {
        if (from == null || from.ordinal() != ((this.getBlockMetadata() + 2) ^ 1))
        {
            return false;
        }

        FluidStack stored = this.waterTank.getFluid();
        return stored != null && stored.amount > 0 && (fluid == null || stored.getFluid() == fluid);
    }

	@Override
    public FluidTankInfo[] getTankInfo(ForgeDirection from)
    {
        if (from == null)
        {
            return new FluidTankInfo[0];
        }

        int outputSide = (this.getBlockMetadata() + 2) ^ 1;
        if (from.ordinal() == outputSide || from == ForgeDirection.UP)
        {
            return new FluidTankInfo[] { new FluidTankInfo(this.waterTank) };
        }

        return new FluidTankInfo[0];
    }
	
    public int getScaledFuelLevel(int i)
    {
         return this.waterTank.getFluidAmount() * i / this.waterTank.getCapacity();
    }
    
    @Override
    public ItemStack getBatteryInSlot()
    {
        return this.getStackInSlot(0);
    }
}