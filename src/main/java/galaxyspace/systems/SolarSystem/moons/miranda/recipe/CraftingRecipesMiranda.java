package galaxyspace.systems.SolarSystem.moons.miranda.recipe;

import cpw.mods.fml.common.registry.GameRegistry;
import galaxyspace.core.registers.blocks.GSBlocks;
import galaxyspace.core.registers.items.GSItems;
import galaxyspace.systems.SolarSystem.planets.overworld.recipe.RecyclerRecipes;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

public class CraftingRecipesMiranda {

	public static void loadRecipes() {
		addBlockSmelting();
		addRecycler();
	}
	
	private static void addBlockSmelting() {
		GameRegistry.addSmelting(new ItemStack(GSBlocks.MirandaBlocks, 1, 3), new ItemStack(Items.iron_ingot, 1, 0), 1.0F);
		GameRegistry.addSmelting(new ItemStack(GSBlocks.MirandaBlocks, 1, 5), new ItemStack(Items.diamond, 1, 0), 1.0F);
		GameRegistry.addSmelting(new ItemStack(GSBlocks.MirandaBlocks, 1, 6), new ItemStack(Items.quartz, 1, 0), 1.0F);
		GameRegistry.addSmelting(new ItemStack(GSBlocks.MirandaBlocks, 1, 7), new ItemStack(GSItems.Ingots, 1, 0), 1.0F);
		GameRegistry.addSmelting(new ItemStack(GSBlocks.MirandaBlocks, 1, 8), new ItemStack(GSItems.Ingots, 1, 2), 1.0F);
	}

	private static void addRecycler() {
		RecyclerRecipes.recycling().addNewRecipe(new ItemStack(GSBlocks.MirandaBlocks, 1, 15),
				new ItemStack(Items.coal, 1, 0), 50, new FluidStack(FluidRegistry.WATER, 10));
	}
}
