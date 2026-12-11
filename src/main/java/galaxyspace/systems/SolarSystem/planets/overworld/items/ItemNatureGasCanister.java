package galaxyspace.systems.SolarSystem.planets.overworld.items;

import java.util.List;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import galaxyspace.GalaxySpace;
import micdoodle8.mods.galacticraft.core.items.GCItems;
import micdoodle8.mods.galacticraft.core.items.ItemCanisterGeneric;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

/** A damage-based Galacticraft canister that stores the natural gas fluid. */
public class ItemNatureGasCanister extends ItemHeliumCanister
{
    public ItemNatureGasCanister(String assetName)
    {
        super(assetName);
        this.setAllowedFluid("naturegas");
        this.setTextureName(GalaxySpace.ASSET_PREFIX + ":canisters/naturegas_canister");
    }

    @Override
    public String getUnlocalizedName(ItemStack stack)
    {
        if (stack.getMaxDamage() - stack.getItemDamage() == 0)
        {
            return "item.emptyLiquidCanister";
        }

        if (stack.getItemDamage() == 1)
        {
            return "item.naturegasCanister";
        }

        return "item.naturegasCanisterPartial";
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean selected)
    {
        // Unlike the helium canisters, this one must return the shared empty
        // Galacticraft canister when drained; otherwise the parent replaces it
        // with a helium canister.
        if (stack.getItemDamage() == ItemCanisterGeneric.EMPTY)
        {
            if (stack.getItem() != GCItems.oilCanister)
            {
                NBTTagCompound tag = new NBTTagCompound();
                tag.setShort("id", (short) Item.getIdFromItem(GCItems.oilCanister));
                tag.setByte("Count", (byte) stack.stackSize);
                tag.setShort("Damage", (short) ItemCanisterGeneric.EMPTY);
                stack.readFromNBT(tag);
            }
            stack.setTagCompound(null);
        }
        else if (stack.getItemDamage() <= 0)
        {
            stack.setItemDamage(1);
        }
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced)
    {
        int amount = stack.getMaxDamage() - stack.getItemDamage();
        if (amount > 0)
        {
            tooltip.add(GCCoreUtil.translate("fluid.naturegas") + ": " + amount);
        }
    }
}
