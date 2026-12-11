package galaxyspace.systems.BarnardsSystem.moons.barnarda_c1.items;

import galaxyspace.systems.BarnardsSystem.moons.barnarda_c1.blocks.Barnarda_C1_Decorations;
import net.minecraft.block.Block;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

public class ItemBlocksBarnarda_C1_Decorations extends ItemBlock {

    public ItemBlocksBarnarda_C1_Decorations(Block block) {
        super(block);
        this.setMaxDamage(0);
        this.setHasSubtypes(true);
    }

    @Override
    public int getMetadata(int damage) {
        return damage % Barnarda_C1_Decorations.metadata.length;
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        int meta = stack.getItemDamage() % Barnarda_C1_Decorations.metadata.length;
        if (meta < 0) {
            meta = 0;
        }
        return super.getUnlocalizedName() + "." + Barnarda_C1_Decorations.metadata[meta];
    }
}
