package galaxyspace.systems.SolarSystem.planets.overworld.items;

import java.util.List;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import galaxyspace.GalaxySpace;
import galaxyspace.core.util.GSCreativeTabs;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

/** Small forms of GalaxySpace's three alloy ingots. */
public class ItemNuggets extends Item
{
    private static final String[] NAMES = {"Cobaltum", "Magnesium", "Nickel"};
    private static final String[] ICONS = {"cobaltum", "magnesium", "nickel"};
    private final IIcon[] icons = new IIcon[NAMES.length];

    public ItemNuggets()
    {
        this.setHasSubtypes(true);
        this.setMaxDamage(0);
        this.setMaxStackSize(64);
        this.setUnlocalizedName("Nuggets");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public CreativeTabs getCreativeTab()
    {
        return GSCreativeTabs.GSItemsTab;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister iconRegister)
    {
        for (int i = 0; i < ICONS.length; i++)
        {
            this.icons[i] = iconRegister.registerIcon(GalaxySpace.ASSET_PREFIX + ":nuggets/" + ICONS[i]);
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int damage)
    {
        return damage >= 0 && damage < this.icons.length ? this.icons[damage] : super.getIconFromDamage(damage);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubItems(Item item, CreativeTabs tab, List items)
    {
        for (int i = 0; i < NAMES.length; i++)
        {
            items.add(new ItemStack(item, 1, i));
        }
    }

    @Override
    public String getUnlocalizedName(ItemStack stack)
    {
        int damage = stack.getItemDamage();
        return damage >= 0 && damage < NAMES.length
                ? "item." + NAMES[damage] + "Nugget"
                : super.getUnlocalizedName(stack);
    }

    @Override
    public int getMetadata(int damage)
    {
        return damage;
    }
}
