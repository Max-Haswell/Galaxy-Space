package galaxyspace.systems.SolarSystem.planets.overworld.items.armor;

import java.util.List;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import galaxyspace.GalaxySpace;
import galaxyspace.core.util.GSCreativeTabs;
import micdoodle8.mods.galacticraft.api.item.IItemThermal;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

/**
 * Higher-tier thermal padding. Metadata 0-3 represents the wearable slots;
 * metadata 4 keeps older or externally-created generic padding stacks renderable.
 */
public class ItemThermalPaddingTier extends Item implements IItemThermal
{
    private static final String[] SLOT_NAMES = {"thermal_helm", "thermal_chestplate", "thermal_leggings", "thermal_boots"};
    private static final int GENERIC_PADDING_METADATA = SLOT_NAMES.length;

    private final int tier;
    private final IIcon[] icons = new IIcon[SLOT_NAMES.length];
    private IIcon genericPaddingIcon;

    public ItemThermalPaddingTier(int tier)
    {
        this.tier = tier;
        this.setMaxDamage(0);
        this.setHasSubtypes(true);
        this.setMaxStackSize(1);
        this.setUnlocalizedName("ThermalPaddingT" + tier);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public CreativeTabs getCreativeTab()
    {
        return GSCreativeTabs.GSArmorTab;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister iconRegister)
    {
        for (int slot = 0; slot < SLOT_NAMES.length; slot++)
        {
            this.icons[slot] = iconRegister.registerIcon(
                    GalaxySpace.ASSET_PREFIX + ":thermal_padding/" + SLOT_NAMES[slot] + "_t" + this.tier);
        }

        this.genericPaddingIcon = iconRegister.registerIcon(
                GalaxySpace.ASSET_PREFIX + ":thermal_padding/thermal_padding_t" + this.tier);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int damage)
    {
        if (damage == GENERIC_PADDING_METADATA && this.genericPaddingIcon != null)
        {
            return this.genericPaddingIcon;
        }

        if (damage >= 0 && damage < this.icons.length && this.icons[damage] != null)
        {
            return this.icons[damage];
        }

        return super.getIconFromDamage(damage);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Override
    @SideOnly(Side.CLIENT)
    public void getSubItems(Item item, CreativeTabs tab, List items)
    {
        if (tab == this.getCreativeTab() || tab == CreativeTabs.tabAllSearch)
        {
            for (int slot = 0; slot < SLOT_NAMES.length; slot++)
            {
                items.add(new ItemStack(item, 1, slot));
            }
        }
    }

    @Override
    public String getUnlocalizedName(ItemStack stack)
    {
        int slot = stack.getItemDamage();
        if (slot >= 0 && slot < SLOT_NAMES.length)
        {
            return "item." + SLOT_NAMES[slot] + "_t" + this.tier;
        }

        return "item.thermal_padding_t" + this.tier;
    }

    @Override
    public int getMetadata(int damage)
    {
        return damage;
    }

    @Override
    public int getThermalStrength()
    {
        return this.tier;
    }

    @Override
    public boolean isValidForSlot(ItemStack stack, int armorSlot)
    {
        return stack.getItemDamage() == armorSlot;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced)
    {
        tooltip.add(GCCoreUtil.translate("gui.tier" + this.tier + ".desc"));
    }
}
