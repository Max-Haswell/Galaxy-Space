package galaxyspace.systems.BarnardsSystem.moons.barnarda_c1.blocks;

import java.util.List;
import java.util.Random;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import galaxyspace.GalaxySpace;
import galaxyspace.systems.BarnardsSystem.core.registers.blocks.BRItems;
import galaxyspace.core.util.GSCreativeTabs;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class Barnarda_C1_Blocks extends Block {

    public static final int SNOWY_SURFACE = 0;
    public static final int SNOWY_SUBSURFACE = 1;
    public static final int ICY_SUBSURFACE = 2;
    public static final int STONE = 3;
    public static final int ONYX_ORE = 4;
    public static final int IRON_ORE = 5;
    public static final int COPPER_ORE = 6;
    public static final int TIN_ORE = 7;

    public static final String[] metadata = {
            "snowy_surface",
            "snowy_subsurface",
            "icy_subsurface",
            "stone",
            "onyx_ore",
            "iron_ore",
            "copper_ore",
            "tin_ore"
    };

    private final IIcon[] textures = new IIcon[metadata.length];

    public Barnarda_C1_Blocks() {
        super(Material.rock);
        this.setBlockName("BarnardaC1Blocks");
        this.setHardness(1.0F);
        this.setStepSound(soundTypeStone);

        this.setHarvestLevel("pickaxe", 2, ONYX_ORE);
        this.setHarvestLevel("pickaxe", 2, IRON_ORE);
        this.setHarvestLevel("pickaxe", 2, COPPER_ORE);
        this.setHarvestLevel("pickaxe", 2, TIN_ORE);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public CreativeTabs getCreativeTabToDisplayOn() {
        return GSCreativeTabs.GSBlocksTab;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        for (int i = 0; i < metadata.length; i++) {
            this.textures[i] = register.registerIcon(GalaxySpace.ASSET_PREFIX + ":barnardssystem/barnarda_c1/" + metadata[i]);
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        if (meta < 0 || meta >= this.textures.length) {
            return this.textures[SNOWY_SURFACE];
        }
        return this.textures[meta];
    }

    @Override
    public int getDamageValue(World world, int x, int y, int z) {
        return world.getBlockMetadata(x, y, z);
    }

    @Override
    public int damageDropped(int meta) {
        return meta == ONYX_ORE ? 3 : meta;
    }

    @Override
    public Item getItemDropped(int meta, Random random, int fortune) {
        return meta == ONYX_ORE ? BRItems.Basic : Item.getItemFromBlock(this);
    }

    @Override
    public int quantityDropped(int meta, int fortune, Random random) {
        if (fortune > 0 && Item.getItemFromBlock(this) != this.getItemDropped(meta, random, fortune)) {
            int bonus = random.nextInt(fortune + 2) - 1;
            if (bonus < 0) {
                bonus = 0;
            }
            return this.quantityDropped(random) * (bonus + 1);
        }
        return this.quantityDropped(random);
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        world.setBlockMetadataWithNotify(x, y, z, stack.getItemDamage(), 3);
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    @Override
    public void getSubBlocks(Item item, CreativeTabs tab, List list) {
        for (int i = 0; i < metadata.length; i++) {
            list.add(new ItemStack(item, 1, i));
        }
    }
}
