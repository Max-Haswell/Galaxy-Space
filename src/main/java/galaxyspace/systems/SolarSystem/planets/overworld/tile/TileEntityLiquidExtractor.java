package galaxyspace.systems.SolarSystem.planets.overworld.tile;

import galaxyspace.core.util.FluidContainerTransferUtils;

import java.util.HashSet;
import java.util.Set;

import cpw.mods.fml.relauncher.Side;
import galaxyspace.core.registers.fluids.GSFluids;
import galaxyspace.core.registers.items.GSItems;
import micdoodle8.mods.galacticraft.core.blocks.GCBlocks;
import micdoodle8.mods.galacticraft.core.energy.item.ItemElectricBase;
import micdoodle8.mods.galacticraft.core.energy.tile.EnergyStorageTile;
import micdoodle8.mods.galacticraft.core.items.GCItems;
import micdoodle8.mods.galacticraft.core.network.IPacketReceiver;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.FluidUtil;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.planets.asteroids.items.AsteroidsItems;
import micdoodle8.mods.galacticraft.core.util.Annotations.NetworkedField;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBucket;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidBlock;
import net.minecraftforge.fluids.IFluidHandler;

public class TileEntityLiquidExtractor extends TileEntitySafeElectricBlockWithInventory implements IFluidHandler, ISidedInventory, IPacketReceiver
{
	int PROCESS_TIME_REQUIRED = 10;

    @NetworkedField(targetSide = Side.CLIENT)
    public int processTimeRequired = PROCESS_TIME_REQUIRED;

    @NetworkedField(targetSide = Side.CLIENT)
    public int processTicks = 0;

    private final int tankCapacity = 3000;
    @NetworkedField(targetSide = Side.CLIENT)
    public FluidTank waterTank = new FluidTank(this.tankCapacity);
    
    private ItemStack[] containingItems = new ItemStack[4];
    public final Set<EntityPlayer> playersUsing = new HashSet<EntityPlayer>();

    private boolean initialised = false;

    @NetworkedField(targetSide = Side.CLIENT)
    private int x = -2;
    @NetworkedField(targetSide = Side.CLIENT)
    private int z = -2;
	
    public TileEntityLiquidExtractor()
    {
        this(1);
    }

    /*
     * @param tier: 1 = Electric Furnace  2 = Electric Arc Furnace
     */
    public TileEntityLiquidExtractor(int tier)
    {
        this.initialised = true;
        if (tier == 1)
        {
            this.storage.setMaxExtract(ConfigManagerCore.hardMode ? 60 : 45);
            return;
        }

        this.setTier2();
    }
    
    private void setTier2()
    {
        this.storage.setCapacity(25000);
        this.storage.setMaxExtract(ConfigManagerCore.hardMode ? 90 : 60);
        this.processTimeRequired = 100;
        this.setTierGC(2);   	
    }

    @Override
    public void updateEntity()
    {
        if (!this.initialised )
        {
            int metadata = this.getBlockMetadata();
            //for version update compatibility
            Block b = this.worldObj.getBlock(this.xCoord, this.yCoord, this.zCoord);
            if (b == GCBlocks.machineBase)
            {
                this.worldObj.setBlock(this.xCoord, this.yCoord, this.zCoord, GCBlocks.machineTiered, 4, 2);
            }
            else if (metadata >= 8)
            {
            	this.setTier2();
            }
            this.initialised = true;
        }

        super.updateEntity();
        
        if (!this.worldObj.isRemote)
        {       	
        	
        	checkFluidTankTransfer(1, this.waterTank);
        	
            if (this.canProcess())
            {
               if (this.hasEnoughEnergyToRun)
                {
                    //50% extra speed boost for Tier 2 machine if powered by Tier 2 power
                    if (this.tierGC == 2) this.processTimeRequired = 200 / (1 + this.poweredByTierGC);

                    if (this.processTicks == 0)
                    {
                        this.processTicks = this.processTimeRequired;
                    }
                    else
                    {
                        if (--this.processTicks <= 0)
                        {
                            this.smeltItem();
                            this.processTicks = this.canProcess() ? this.processTimeRequired : 0;
                        }
                    }
                }
                else if (this.processTicks > 0 && this.processTicks < this.processTimeRequired)
                {
                    //Apply a "cooling down" process if the electric furnace runs out of energy while smelting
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
    }

    private void checkFluidTankTransfer(int slot, FluidTank tank)
    {
        if (FluidUtil.isValidContainer(this.containingItems[slot]))
        {
            final FluidStack liquid = tank.getFluid();

            if (liquid != null)
            {
                if (liquid.getFluid() == FluidRegistry.WATER || liquid.getFluid() == FluidRegistry.LAVA)
                {
                    if (this.containingItems[slot].getItem() instanceof ItemBucket)
                    {
                        this.tryFillContainer(tank, liquid, this.containingItems, slot, Items.bucket);
                    }
                }
                else if (liquid.getFluid().getName().contains("methane"))
                    this.tryFillContainer(tank, liquid, this.containingItems, slot, AsteroidsItems.methaneCanister);
            	else if(liquid.getFluid() == GSFluids.Helium3)
                    this.tryFillContainer(tank, liquid, this.containingItems, slot, GSItems.Helium3Canister);
            	else if(liquid.getFluid() == GSFluids.HeliumHydrogen)
                    this.tryFillContainer(tank, liquid, this.containingItems, slot, GSItems.HeliumHydrogenBucket);
            	else if(liquid.getFluid().getName().contains("hydrogen"))
                    this.tryFillContainer(tank, liquid, this.containingItems, slot, GSItems.HydrogenCanister);
            	else if(liquid.getFluid().getName().contains("liquidoxygen"))
                    this.tryFillContainer(tank, liquid, this.containingItems, slot, AsteroidsItems.canisterLOX);
            	else if(liquid.getFluid().getName().contains("oil"))
                    this.tryFillContainer(tank, liquid, this.containingItems, slot, GCItems.oilCanister);
            	else if(liquid.getFluid().getName().contains("fuel"))
                    this.tryFillContainer(tank, liquid, this.containingItems, slot, GCItems.fuelCanister);
				else if(liquid.getFluid().getName().contains("nitrogen"))
                    this.tryFillContainer(tank, liquid, this.containingItems, slot, AsteroidsItems.canisterLN2);
            	
                else this.tryFillContainer(tank, liquid, this.containingItems, slot, Items.bucket);
            }
        }      
    }
    
    private void tryFillContainer(FluidTank tank, FluidStack liquid, ItemStack[] inventory, int slot, Item canisterType)
    {
        if (tank == null || liquid == null || inventory == null || slot < 0 || slot >= inventory.length)
        {
            return;
        }

        int amountBefore = tank.getFluidAmount();
        FluidUtil.tryFillContainer(tank, liquid, inventory, slot, canisterType);
        if (tank.getFluidAmount() != amountBefore)
        {
            this.markDirty();
        }
    }

    /**
     * @return Is this machine able to process its specific task?
     */
    public boolean canProcess()
    {
    	
    	if(this.waterTank.getFluidAmount() < this.waterTank.getCapacity())
    		return true;
    	//if(this.containingItems[2] != null)
    		//if(this.containingItems[2].stackSize >= 64) return false;

    	//if(!(this.worldObj.getBlock(xCoord, yCoord - 1, zCoord) instanceof IFluidBlock)) return false;
    	
    	return false;
    }

    /**
     * Turn one item from the furnace source stack into the appropriate smelted
     * item in the furnace result stack
     */
    public void smeltItem()
    {
        if (!this.canProcess())
        {
            return;
        }

        int blockX = this.xCoord + this.x;
        int blockY = this.yCoord - 1;
        int blockZ = this.zCoord + this.z;
        Block block = this.worldObj.getBlock(blockX, blockY, blockZ);
        int meta = this.worldObj.getBlockMetadata(blockX, blockY, blockZ);

        if (meta == 0)
        {
            ItemStack electrolysisModule = this.containingItems[2];
            boolean useElectrolysisModule = electrolysisModule != null
                    && electrolysisModule.getItem() == GSItems.BasicItems
                    && electrolysisModule.getItemDamage() == 3;
            FluidStack fluidToExtract = null;
            boolean consumeBlock = false;

            if (block == Blocks.water || block == Blocks.ice || block == Blocks.packed_ice)
            {
                Fluid outputFluid = useElectrolysisModule ? GSFluids.Hydrogen2 : FluidRegistry.WATER;
                int amount = block == Blocks.ice ? 20
                        : block == Blocks.packed_ice ? 30
                        : useElectrolysisModule ? 100 : 1000;
                fluidToExtract = new FluidStack(outputFluid, amount);
                consumeBlock = block == Blocks.water;
            }
            else if (block == Blocks.lava)
            {
                fluidToExtract = new FluidStack(FluidRegistry.LAVA, 1000);
                consumeBlock = true;
            }
            else if (block instanceof IFluidBlock)
            {
                Fluid fluid = ((IFluidBlock) block).getFluid();
                if (fluid != null && !fluid.isGaseous())
                {
                    fluidToExtract = new FluidStack(fluid, 1000);
                    consumeBlock = true;
                }
            }

            if (fluidToExtract != null)
            {
                if (consumeBlock)
                {
                    this.consumeBlockAndFillTank(block, meta, blockX, blockY, blockZ, fluidToExtract);
                }
                else
                {
                    FluidContainerTransferUtils.fillTank(this.waterTank, fluidToExtract, true, this);
                }
            }
        }

        if (this.x < 2)
        {
            this.x++;
        }
        else
        {
            this.x = -2;
            this.z++;
        }

        if (this.z > 2)
        {
            this.z = -2;
        }
    }

    private boolean consumeBlockAndFillTank(Block block, int metadata, int x, int y, int z, FluidStack fluid)
    {
        if (this.waterTank.fill(fluid, false) != fluid.amount || !this.worldObj.setBlockToAir(x, y, z))
        {
            return false;
        }

        int filled = FluidContainerTransferUtils.fillTank(this.waterTank, fluid, true, this);
        if (filled == fluid.amount)
        {
            return true;
        }

        if (filled > 0)
        {
            FluidContainerTransferUtils.drainTank(this.waterTank, filled, true, this);
        }
        this.worldObj.setBlock(x, y, z, block, metadata, 3);
        return false;
    }

    @Override
    public void readFromNBT(NBTTagCompound par1NBTTagCompound)
    {
        super.readFromNBT(par1NBTTagCompound);
        if (this.storage.getEnergyStoredGC() > EnergyStorageTile.STANDARD_CAPACITY)
        {
        	this.setTier2();
        	this.initialised = true;
        }
        else
        	this.initialised = false;
        
        this.processTicks = par1NBTTagCompound.getInteger("smeltingTicks");
        this.containingItems = this.readStandardItemsFromNBT(par1NBTTagCompound);
        
        this.x = par1NBTTagCompound.getInteger("posX");
        this.z = par1NBTTagCompound.getInteger("posZ");
        
        if (par1NBTTagCompound.hasKey("waterTank"))
        {
            this.waterTank.readFromNBT(par1NBTTagCompound.getCompoundTag("waterTank"));
        }
        
    }

    @Override
    public void writeToNBT(NBTTagCompound par1NBTTagCompound)
    {
        /*if (this.tierGC == 1 && this.storage.getEnergyStoredGC() > EnergyStorageTile.STANDARD_CAPACITY)
        	this.storage.setEnergyStored(EnergyStorageTile.STANDARD_CAPACITY);*/
    	super.writeToNBT(par1NBTTagCompound);
        par1NBTTagCompound.setInteger("smeltingTicks", this.processTicks);
        
        par1NBTTagCompound.setInteger("posX", this.x);
        par1NBTTagCompound.setInteger("posZ", this.z);
        
        this.writeStandardItemsToNBT(par1NBTTagCompound);
        if (this.waterTank.getFluid() != null)
        {
            par1NBTTagCompound.setTag("waterTank", this.waterTank.writeToNBT(new NBTTagCompound()));
        }
    }

    
    @Override
    protected ItemStack[] getContainingItems()
    {
        return this.containingItems;
    }

    @Override
    public String getInventoryName()
    {
        return GCCoreUtil.translate("tile.LiquidExtractor.name");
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
        case 0:
            return ItemElectricBase.isElectricItem(itemStack.getItem());
        case 1:
            return true;
        }

        return false;
    }

    @Override
    public int[] getAccessibleSlotsFromSide(int side)
    {
        return new int[] { 0, 1 };
    }

    @Override
    public boolean canInsertItem(int slotID, ItemStack par2ItemStack, int par3)
    {
        if (slotID < 0 || slotID >= this.getSizeInventory() || par2ItemStack == null)
        {
            return false;
        }
        return this.isItemValidForSlot(slotID, par2ItemStack);
    }

    @Override
    public boolean canExtractItem(int slotID, ItemStack par2ItemStack, int par3)
    {
        if (slotID < 0 || slotID >= this.getSizeInventory() || par2ItemStack == null)
        {
            return false;
        }
        return slotID == 1;
    }

    @Override
    public boolean shouldUseEnergy()
    {
        return this.canProcess();
    }

    @Override
    public int fill(ForgeDirection from, FluidStack resource, boolean doFill)
    {
        int used = 0;
        
        return used;
    }

    @Override
	public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain)
    {
        if (from == null || resource == null || resource.getFluid() == null || resource.amount <= 0)
        {
            return null;
        }

        int outputSide = (this.getBlockMetadata() + 2) ^ 1;
        FluidStack stored = this.waterTank.getFluid();
        if (from.ordinal() == outputSide && stored != null && resource.isFluidEqual(stored))
        {
            return FluidContainerTransferUtils.drainTank(this.waterTank, resource.amount, doDrain, this);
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

        int outputSide = (this.getBlockMetadata() + 2) ^ 1;
        return from.ordinal() == outputSide
                ? FluidContainerTransferUtils.drainTank(this.waterTank, maxDrain, doDrain, this) : null;
    }

	@Override
    public boolean canFill(ForgeDirection from, Fluid fluid)
    {
        return false;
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
        return new FluidTankInfo[] { new FluidTankInfo(this.waterTank) };
    }
	
    public int getScaledFuelLevel(int i)
    {
         return this.waterTank.getFluidAmount() * i / this.waterTank.getCapacity();
    }
}
