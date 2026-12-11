package galaxyspace.systems.SolarSystem.planets.overworld.blocks;

import java.util.Random;

import galaxyspace.GalaxySpace;
import galaxyspace.core.registers.items.GSItemBlockDesc.IBlockShiftDesc;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import galaxyspace.core.util.GSCreativeTabs;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.Item;
import net.minecraft.util.IIcon;

/** Leaves adapted to the dry, unbreathable environments of the outer worlds. */
public class BlockDryLeaves extends Block implements IBlockShiftDesc
{
    private IIcon iconDryLeaves;

    public BlockDryLeaves()
    {
        super(Material.leaves);
        this.setBlockName("DryLeaves");
        this.setBlockTextureName(GalaxySpace.ASSET_PREFIX + ":overworld/dry_leaves");
        this.setHardness(0.2F);
        this.setLightOpacity(1);
        this.setStepSound(Block.soundTypeGrass);
        this.setCreativeTab(GSCreativeTabs.GSBlocksTab);
    }

    @Override
    public void registerBlockIcons(IIconRegister iconRegister)
    {
        this.iconDryLeaves = iconRegister.registerIcon(GalaxySpace.ASSET_PREFIX + ":overworld/dry_leaves");
        this.blockIcon = this.iconDryLeaves;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int metadata)
    {
        return this.iconDryLeaves;
    }

    @Override
    public boolean isOpaqueCube()
    {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock()
    {
        return false;
    }

    @Override
    public Item getItemDropped(int metadata, Random random, int fortune)
    {
        return net.minecraft.init.Items.stick;
    }

    @Override
    public int quantityDropped(Random random)
    {
        return random.nextInt(20) == 0 ? random.nextInt(2) + 1 : 0;
    }

    @Override
    public String getDescription(int metadata)
    {
        return GCCoreUtil.translate("tile.DryLeaves.desc");
    }

    @Override
    public String getShiftDescription(int metadata)
    {
        return GCCoreUtil.translate("tile.DryLeaves.desc");
    }

    @Override
    public boolean showDescription(int metadata)
    {
        return true;
    }
}
