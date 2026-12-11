package galaxyspace.systems.BarnardsSystem.moons.barnarda_c1.blocks;

import java.util.List;
import java.util.Random;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import galaxyspace.GalaxySpace;
import galaxyspace.systems.BarnardsSystem.core.registers.blocks.BRBlocks;
import galaxyspace.core.util.GSCreativeTabs;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class Barnarda_C1_Decorations extends Block {

    public static final int BASE = 0;
    public static final int LARGE = 1;
    public static final int MEDIUM = 2;
    public static final int SMALL = 3;
    public static final int THIN = 4;
    public static final int ORIENTATION_OFFSET = 5;

    public static final String[] metadata = {
            "icy_dripstone_base",
            "icy_dripstone_large",
            "icy_dripstone_medium",
            "icy_dripstone_small",
            "icy_dripstone_thin"
    };

    private final IIcon[] textures = new IIcon[metadata.length * 2];

    public Barnarda_C1_Decorations() {
        super(Material.plants);
        this.setBlockName("BarnardaC1Decorations");
        this.setHardness(0.2F);
        this.setStepSound(soundTypeGlass);
        this.setBlockBounds(0.2F, 0.0F, 0.2F, 0.8F, 1.0F, 0.8F);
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
            this.textures[i] = register.registerIcon(GalaxySpace.ASSET_PREFIX + ":barnardssystem/barnarda_c1/icy_stalagmite_" + metadata[i].substring("icy_dripstone_".length()));
            this.textures[i + ORIENTATION_OFFSET] = register.registerIcon(GalaxySpace.ASSET_PREFIX + ":barnardssystem/barnarda_c1/icy_stalactite_" + metadata[i].substring("icy_dripstone_".length()));
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        if (meta < 0 || meta >= this.textures.length) {
            return this.textures[BASE];
        }
        return this.textures[meta];
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public int getRenderType() {
        return 1;
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        return null;
    }

    @Override
    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        return isValidSupport(world, x, y + 1, z) || isValidSupport(world, x, y - 1, z);
    }

    @Override
    public boolean canPlaceBlockOnSide(World world, int x, int y, int z, int side) {
        if (side == 0) {
            return isValidSupport(world, x, y + 1, z);
        }
        if (side == 1) {
            return isValidSupport(world, x, y - 1, z);
        }
        return false;
    }

    private boolean isValidSupport(World world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        if (block == this) {
            return true;
        }
        return block == BRBlocks.BarnardaC1Blocks
                && world.getBlockMetadata(x, y, z) == Barnarda_C1_Blocks.ICY_SUBSURFACE;
    }

    @Override
    public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
        return (meta % metadata.length) + (side == 0 ? ORIENTATION_OFFSET : 0);
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        int meta = world.getBlockMetadata(x, y, z);
        boolean hanging = meta >= ORIENTATION_OFFSET;
        if ((hanging && !isValidSupport(world, x, y + 1, z)) || (!hanging && !isValidSupport(world, x, y - 1, z))) {
            world.setBlockToAir(x, y, z);
        }
    }

    @Override
    public int getDamageValue(World world, int x, int y, int z) {
        return world.getBlockMetadata(x, y, z) % metadata.length;
    }

    @Override
    public int damageDropped(int meta) {
        return meta % metadata.length;
    }

    @Override
    public Item getItemDropped(int meta, Random random, int fortune) {
        return null;
    }

    @Override
    protected boolean canSilkHarvest() {
        return true;
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    @Override
    public void getSubBlocks(Item item, CreativeTabs tab, List list) {
        for (int i = 0; i < metadata.length; i++) {
            list.add(new ItemStack(item, 1, i));
        }
    }
}
