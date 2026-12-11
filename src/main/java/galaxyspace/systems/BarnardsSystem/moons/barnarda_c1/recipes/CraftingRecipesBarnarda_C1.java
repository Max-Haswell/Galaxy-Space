package galaxyspace.systems.BarnardsSystem.moons.barnarda_c1.recipes;

import cpw.mods.fml.common.registry.GameRegistry;
import galaxyspace.core.registers.items.GSItems;
import galaxyspace.systems.BarnardsSystem.core.registers.blocks.BRBlocks;
import galaxyspace.systems.BarnardsSystem.core.registers.blocks.BRItems;
import micdoodle8.mods.galacticraft.api.recipe.CircuitFabricatorRecipes;
import micdoodle8.mods.galacticraft.core.items.GCItems;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

public class CraftingRecipesBarnarda_C1 {

    public static void loadRecipes() {
        GameRegistry.addSmelting(new ItemStack(BRBlocks.BarnardaC1Blocks, 1, 5),
                new ItemStack(Items.iron_ingot, 1, 0), 1.0F);
        GameRegistry.addSmelting(new ItemStack(BRBlocks.BarnardaC1Blocks, 1, 6),
                new ItemStack(GCItems.basicItem, 1, 3), 1.0F);
        GameRegistry.addSmelting(new ItemStack(BRBlocks.BarnardaC1Blocks, 1, 7),
                new ItemStack(GCItems.basicItem, 1, 4), 1.0F);

        CircuitFabricatorRecipes.addRecipe(new ItemStack(GSItems.BasicItems, 1, 7), new ItemStack[] {
                new ItemStack(Items.diamond),
                new ItemStack(BRItems.Basic, 1, 3),
                new ItemStack(BRItems.Basic, 1, 3),
                new ItemStack(Items.redstone),
                new ItemStack(GCItems.basicItem, 1, 14)
        });
    }
}
