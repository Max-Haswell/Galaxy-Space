package galaxyspace.systems.BarnardsSystem.moons.barnarda_c1.items;

import galaxyspace.systems.BarnardsSystem.moons.barnarda_c1.blocks.Barnarda_C1_Blocks;
import net.minecraft.block.Block;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

public class ItemBlocksBarnarda_C1 extends ItemBlock {

    public ItemBlocksBarnarda_C1(Block block) {
        super(block);
        this.setMaxDamage(0);
        this.setHasSubtypes(true);
    }

    @Override
    public int getMetadata(int damage) {
        return damage;
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        int meta = stack.getItemDamage();
        if (meta < 0 || meta >= Barnarda_C1_Blocks.metadata.length) {
            meta = 0;
        }
        return super.getUnlocalizedName() + "." + Barnarda_C1_Blocks.metadata[meta];
    }
}
