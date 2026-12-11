package galaxyspace.systems.BarnardsSystem.planets.barnardaC.items;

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

public class ItemBasicBR extends Item {

    // Keep the existing yellow-fruit metadata at zero; metadata three is the
    // Barnarda C1 onyx drop and is also used by the Circuit Fabricator recipe.
    public static final String[] names = {
            "yellow_fruit",
            "null",
            "null",
            "onyx"
    };

    protected final IIcon[] icons = new IIcon[names.length];

    public ItemBasicBR() {
        this.setHasSubtypes(true);
        this.setMaxDamage(0);
        this.setMaxStackSize(64);
        this.setUnlocalizedName("br_basic");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public CreativeTabs getCreativeTab() {
        return GSCreativeTabs.GSItemsTab;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister iconRegister) {
        for (int i = 0; i < names.length; i++) {
            if ("null".equals(names[i])) {
                continue;
            }

            String texturePath = "yellow_fruit".equals(names[i])
                    ? "barnarda/food/yellow_fruits"
                    : "barnarda/basic/" + names[i];
            this.icons[i] = iconRegister.registerIcon(GalaxySpace.ASSET_PREFIX + ":" + texturePath);
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int damage) {
        if (damage >= 0 && damage < this.icons.length && this.icons[damage] != null) {
            return this.icons[damage];
        }
        return super.getIconFromDamage(damage);
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    @Override
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        for (int i = 0; i < names.length; i++) {
            if (!"null".equals(names[i])) {
                list.add(new ItemStack(item, 1, i));
            }
        }
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        int damage = stack.getItemDamage();
        if (damage >= 0 && damage < names.length && !"null".equals(names[damage])) {
            return "item." + names[damage];
        }
        return super.getUnlocalizedName(stack);
    }

    @Override
    public int getMetadata(int damage) {
        return damage;
    }
}
