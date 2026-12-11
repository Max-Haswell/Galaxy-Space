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

/**
 * Upgrade modules accepted by the Universal Recycler.
 *
 * The recycler has four upgrade slots; each slot accepts either module type,
 * with speed modules accelerating processing and energy modules reducing the
 * machine's external extraction rate as in the reference implementation.
 */
public class ItemRecyclerUpgrade extends Item
{
    public static final int SPEED = 0;
    public static final int ENERGY = 1;

    private static final String[] names = {"module_speed", "module_energy"};
    private final IIcon[] icons = new IIcon[names.length];

    public ItemRecyclerUpgrade()
    {
        this.setUnlocalizedName("RecyclerUpgrade");
        this.setHasSubtypes(true);
        this.setMaxDamage(0);
        this.setMaxStackSize(8);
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
        for (int i = 0; i < names.length; i++)
        {
            this.icons[i] = iconRegister.registerIcon(GalaxySpace.ASSET_PREFIX + ":upgrades/" + names[i]);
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
        for (int i = 0; i < names.length; i++)
        {
            items.add(new ItemStack(item, 1, i));
        }
    }

    @Override
    public String getUnlocalizedName(ItemStack stack)
    {
        int damage = stack.getItemDamage();
        return damage >= 0 && damage < names.length ? "item." + names[damage] : super.getUnlocalizedName(stack);
    }

    @Override
    public int getMetadata(int damage)
    {
        return damage;
    }
}
