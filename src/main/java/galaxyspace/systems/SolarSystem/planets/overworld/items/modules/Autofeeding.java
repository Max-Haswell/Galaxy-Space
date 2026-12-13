package galaxyspace.systems.SolarSystem.planets.overworld.items.modules;

import galaxyspace.api.item.IItemSpaceFood;
import galaxyspace.core.configs.GSConfigCore;
import galaxyspace.core.prefab.items.modules.ItemModule;
import galaxyspace.core.util.GSUtils.Module_Type;
import galaxyspace.systems.SolarSystem.planets.overworld.items.armor.ItemSpaceArmors;
import micdoodle8.mods.galacticraft.api.world.IGalacticraftWorldProvider;
import micdoodle8.mods.galacticraft.core.items.ItemBasic;
import micdoodle8.mods.galacticraft.core.util.OxygenUtil;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** Automatically consumes one suitable food item when the player is hungry. */
public class Autofeeding extends ItemModule
{
    private static final int DISCHARGE_COUNT = 4;

    @Override
    public String getName()
    {
        return "autofeeding";
    }

    @Override
    public ItemStack getIcon()
    {
        return new ItemStack(Items.bread);
    }

    @Override
    public int getEquipmentSlot()
    {
        return 0;
    }

    @Override
    public boolean isActiveModule()
    {
        return false;
    }

    @Override
    public ItemStack[] getItemsForModule()
    {
        return new ItemStack[] { new ItemStack(Items.bread) };
    }

    @Override
    public ItemModule[] getForrbidenModules()
    {
        return null;
    }

    @Override
    public Module_Type getType()
    {
        return Module_Type.SPACESUIT;
    }

    @Override
    public int getDischargeCount()
    {
        return DISCHARGE_COUNT;
    }

    @Override
    public void onUpdate(World world, EntityPlayer player, ItemStack armor, boolean enable)
    {
        if (!enable || world.isRemote || player.capabilities.isCreativeMode || !player.getFoodStats().needFood()
                || !(armor.getItem() instanceof ItemSpaceArmors)
                || ((ItemSpaceArmors) armor.getItem()).getElectricityStored(armor) < DISCHARGE_COUNT)
        {
            return;
        }

        for (int slot = 0; slot < player.inventory.mainInventory.length; slot++)
        {
            ItemStack food = player.inventory.mainInventory[slot];
            if (food == null || food.stackSize <= 0 || !(food.getItem() instanceof ItemFood)
                    || !canConsumeFood(player, food))
            {
                continue;
            }

            ItemStack remainingFood = food.getItem().onEaten(food, world, player);
            if (remainingFood == null || remainingFood.stackSize <= 0)
            {
                player.inventory.mainInventory[slot] = null;
            }
            else
            {
                player.inventory.mainInventory[slot] = remainingFood;
            }
            player.inventory.markDirty();
            return;
        }
    }

    /** Keep the automatic path subject to the same hard-mode oxygen/thermal food rule as manual eating. */
    private static boolean canConsumeFood(EntityPlayer player, ItemStack food)
    {
        if (!GSConfigCore.enableHardMode || !(food.getItem() instanceof ItemFood)
                || food.getItem() instanceof IItemSpaceFood || food.getItem() instanceof ItemBasic
                || !(player.worldObj.provider instanceof IGalacticraftWorldProvider))
        {
            return true;
        }

        IGalacticraftWorldProvider provider = (IGalacticraftWorldProvider) player.worldObj.provider;
        if (provider.hasBreathableAtmosphere())
        {
            return true;
        }

        boolean requireThermalProtection = provider.getThermalLevelModifier() <= -2.0F;
        return OxygenUtil.isAABBInBreathableAirBlock(player, requireThermalProtection);
    }
}
