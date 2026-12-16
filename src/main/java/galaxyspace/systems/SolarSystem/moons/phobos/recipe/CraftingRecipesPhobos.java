package galaxyspace.systems.SolarSystem.moons.phobos.recipe;

import cpw.mods.fml.common.registry.GameRegistry;
import galaxyspace.core.registers.blocks.GSBlocks;
import galaxyspace.core.registers.fluids.GSFluids;
import galaxyspace.core.registers.items.GSItems;
import galaxyspace.systems.SolarSystem.planets.overworld.recipe.RecyclerRecipes;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

public class CraftingRecipesPhobos
{
    public static void loadRecipes()
    {
        addBlockSmelting();
        addRecycler();
    }

    private static void addBlockSmelting()
    {
        GameRegistry.addSmelting(new ItemStack(GSBlocks.PhobosBlocks, 1, 2),
                new ItemStack(Items.iron_ingot, 1, 0), 1.0F);
        GameRegistry.addSmelting(new ItemStack(GSBlocks.PhobosBlocks, 1, 4),
                new ItemStack(GSItems.Ingots, 1, 2), 1.0F);
    }

    private static void addRecycler()
    {
        RecyclerRecipes.recycling().addNewRecipe(new ItemStack(GSBlocks.PhobosBlocks, 1, 0), null,
                new FluidStack(GSFluids.Helium3, 10));
    }
}
