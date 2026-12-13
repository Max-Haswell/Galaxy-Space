package galaxyspace.systems.SolarSystem.planets.overworld.tile;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import cpw.mods.fml.relauncher.Side;
import micdoodle8.mods.galacticraft.api.item.IItemElectricBase;
import micdoodle8.mods.galacticraft.api.transmission.NetworkType;
import micdoodle8.mods.galacticraft.core.energy.EnergyConfigHandler;
import micdoodle8.mods.galacticraft.core.energy.item.ItemElectricBase;
import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseElectricBlockWithInventory;
import micdoodle8.mods.galacticraft.core.network.IPacketReceiver;
import micdoodle8.mods.galacticraft.core.util.Annotations.NetworkedField;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;

/** Charges nearby Galacticraft and compatible modded electrical items. */
public class TileEntityEnergyPad extends TileBaseElectricBlockWithInventory implements ISidedInventory, IPacketReceiver
{
    private static final float MAX_CHARGE_PER_ITEM = 200.0F;

    @NetworkedField(targetSide = Side.CLIENT)
    public boolean isCollide;

    private ItemStack[] containingItems = new ItemStack[1];
    private long lastChargeTick = Long.MIN_VALUE;
    private float chargeBudgetThisTick;

    public TileEntityEnergyPad()
    {
        this.storage.setCapacity(15000.0F);
        this.storage.setMaxExtract(500.0F);
        this.storage.setMaxReceive(500.0F);
        this.setTierGC(1);
    }

    @Override
    public void updateEntity()
    {
        super.updateEntity();

        if (this.worldObj != null && !this.worldObj.isRemote && this.isCollide)
        {
            this.isCollide = false;
            this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
        }
    }

    public void chargePlayer(EntityPlayer player)
    {
        if (this.worldObj == null || this.worldObj.isRemote || player == null)
        {
            return;
        }

        long currentTick = this.worldObj.getTotalWorldTime();
        if (this.lastChargeTick != currentTick)
        {
            this.lastChargeTick = currentTick;
            this.chargeBudgetThisTick = Math.min(MAX_CHARGE_PER_ITEM, this.storage.getMaxExtract());
        }
        if (this.chargeBudgetThisTick <= 0.0F)
        {
            return;
        }

        if (!this.isCollide)
        {
            this.isCollide = true;
            this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
        }

        for (int slot = 0; slot < player.inventory.armorInventory.length; slot++)
        {
            if (this.chargeItem(player.inventory.armorInventory[slot]) > 0.0F)
            {
                return;
            }
        }

        for (int slot = 0; slot < player.inventory.mainInventory.length; slot++)
        {
            if (this.chargeItem(player.inventory.mainInventory[slot]) > 0.0F)
            {
                return;
            }
        }
    }

    private float chargeItem(ItemStack stack)
    {
        if (stack == null)
        {
            return 0.0F;
        }

        float available = Math.min(this.chargeBudgetThisTick, this.storage.getEnergyStoredGC());
        if (available <= 0.0F)
        {
            return 0.0F;
        }

        if (stack.getItem() instanceof IItemElectricBase)
        {
            IItemElectricBase electric = (IItemElectricBase) stack.getItem();
            float accepted = electric.recharge(stack, available, false);
            if (accepted <= 0.0F)
            {
                return 0.0F;
            }

            float charged = electric.recharge(stack, accepted, true);
            return this.consumeEnergy(charged);
        }

        if (EnergyConfigHandler.isIndustrialCraft2Loaded())
        {
            float charged = this.chargeIC2Item(stack, available);
            if (charged > 0.0F)
            {
                return this.consumeEnergy(charged);
            }
        }

        if (EnergyConfigHandler.isMekanismLoaded())
        {
            float charged = this.chargeMekanismItem(stack, available);
            if (charged > 0.0F)
            {
                return this.consumeEnergy(charged);
            }
        }

        if (EnergyConfigHandler.isRFAPILoaded())
        {
            float charged = this.chargeRFItem(stack, available);
            if (charged > 0.0F)
            {
                return this.consumeEnergy(charged);
            }
        }

        return 0.0F;
    }

    private float chargeIC2Item(ItemStack stack, float available)
    {
        float ratio = EnergyConfigHandler.IC2_RATIO;
        if (ratio <= 0.0F)
        {
            return 0.0F;
        }

        try
        {
            Class<?> electricItem = Class.forName("ic2.api.item.IElectricItem");
            if (!electricItem.isInstance(stack.getItem()))
            {
                return 0.0F;
            }

            Class<?> api = Class.forName("ic2.api.item.ElectricItem");
            Field managerField = api.getField("manager");
            Object manager = managerField.get(null);
            Class<?> managerApi = Class.forName("ic2.api.item.IElectricItemManager");
            Method charge = managerApi.getMethod("charge", ItemStack.class, double.class,
                    int.class, boolean.class, boolean.class);
            double requested = available / ratio;
            Object simulated = charge.invoke(manager, stack, requested, 4, false, true);
            double accepted = ((Number) simulated).doubleValue();
            if (accepted <= 0.0D)
            {
                return 0.0F;
            }

            Object charged = charge.invoke(manager, stack, accepted, 4, false, false);
            return (float) (((Number) charged).doubleValue() * ratio);
        }
        catch (Exception e)
        {
            return 0.0F;
        }
        catch (LinkageError e)
        {
            return 0.0F;
        }
    }

    private float chargeMekanismItem(ItemStack stack, float available)
    {
        float ratio = EnergyConfigHandler.MEKANISM_RATIO;
        if (ratio <= 0.0F)
        {
            return 0.0F;
        }

        try
        {
            Class<?> energizedItem = Class.forName("mekanism.api.energy.IEnergizedItem");
            if (!energizedItem.isInstance(stack.getItem()))
            {
                return 0.0F;
            }

            Method getEnergy = energizedItem.getMethod("getEnergy", ItemStack.class);
            Method getMaxEnergy = energizedItem.getMethod("getMaxEnergy", ItemStack.class);
            Method setEnergy = energizedItem.getMethod("setEnergy", ItemStack.class, double.class);
            Object item = stack.getItem();
            double current = ((Number) getEnergy.invoke(item, stack)).doubleValue();
            double maximum = ((Number) getMaxEnergy.invoke(item, stack)).doubleValue();
            double requested = Math.min(maximum - current, available / ratio);
            if (requested <= 0.0D)
            {
                return 0.0F;
            }

            setEnergy.invoke(item, stack, current + requested);
            return (float) (requested * ratio);
        }
        catch (Exception e)
        {
            return 0.0F;
        }
        catch (LinkageError e)
        {
            return 0.0F;
        }
    }

    private float chargeRFItem(ItemStack stack, float available)
    {
        float ratio = EnergyConfigHandler.RF_RATIO;
        if (ratio <= 0.0F)
        {
            return 0.0F;
        }

        try
        {
            Class<?> rfItem = Class.forName("cofh.api.energy.IEnergyContainerItem");
            if (!rfItem.isInstance(stack.getItem()))
            {
                return 0.0F;
            }

            int requested = (int) (available / ratio);
            if (requested <= 0)
            {
                return 0.0F;
            }

            Method receiveEnergy = rfItem.getMethod("receiveEnergy", ItemStack.class, int.class, boolean.class);
            Object simulated = receiveEnergy.invoke(stack.getItem(), stack, requested, true);
            int accepted = ((Number) simulated).intValue();
            if (accepted <= 0)
            {
                return 0.0F;
            }

            Object charged = receiveEnergy.invoke(stack.getItem(), stack, accepted, false);
            return ((Number) charged).intValue() * ratio;
        }
        catch (Exception e)
        {
            return 0.0F;
        }
        catch (LinkageError e)
        {
            return 0.0F;
        }
    }

    private float consumeEnergy(float requested)
    {
        if (requested <= 0.0F)
        {
            return 0.0F;
        }

        float amount = Math.min(requested,
                Math.min(this.storage.getEnergyStoredGC(), this.chargeBudgetThisTick));
        float extracted = this.storage.extractEnergyGC(amount, false);
        if (extracted > 0.0F)
        {
            this.chargeBudgetThisTick -= extracted;
            this.markDirty();
        }
        return extracted;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag)
    {
        super.readFromNBT(tag);
        this.isCollide = tag.getBoolean("energyPadCollide");
        this.containingItems = this.readStandardItemsFromNBT(tag);
    }

    @Override
    public void writeToNBT(NBTTagCompound tag)
    {
        super.writeToNBT(tag);
        tag.setBoolean("energyPadCollide", this.isCollide);
        this.writeStandardItemsToNBT(tag);
    }

    @Override
    protected ItemStack[] getContainingItems()
    {
        return this.containingItems;
    }

    @Override
    public int getInventoryStackLimit()
    {
        return 1;
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack)
    {
        if (slot < 0 || slot >= this.getSizeInventory() || stack == null)
        {
            return false;
        }
        return slot == 0 && stack != null && stack.stackSize == 1
                && ItemElectricBase.isElectricItem(stack.getItem());
    }

    @Override
    public int[] getAccessibleSlotsFromSide(int side)
    {
        return new int[] { 0 };
    }

    @Override
    public boolean canInsertItem(int slot, ItemStack stack, int side)
    {
        if (slot < 0 || slot >= this.getSizeInventory() || stack == null)
        {
            return false;
        }
        return this.isItemValidForSlot(slot, stack);
    }

    @Override
    public boolean canExtractItem(int slot, ItemStack stack, int side)
    {
        if (slot < 0 || slot >= this.getSizeInventory() || stack == null)
        {
            return false;
        }
        return slot == 0 && stack != null && ItemElectricBase.isElectricItemEmpty(stack);
    }

    @Override
    public ItemStack getBatteryInSlot()
    {
        return this.containingItems[0];
    }

    @Override
    public ForgeDirection getElectricInputDirection()
    {
        return ForgeDirection.DOWN;
    }

    @Override
    public boolean canConnect(ForgeDirection direction, NetworkType type)
    {
        return direction == ForgeDirection.DOWN && type == NetworkType.POWER;
    }

    @Override
    public boolean shouldUseEnergy()
    {
        return false;
    }

    @Override
    public void slowDischarge()
    {
        // Store energy while idle; consume it only when a player stands on the pad.
    }

    @Override
    public String getInventoryName()
    {
        return GCCoreUtil.translate("tile.EnergyPad.name");
    }

    @Override
    public boolean hasCustomInventoryName()
    {
        return true;
    }
}
