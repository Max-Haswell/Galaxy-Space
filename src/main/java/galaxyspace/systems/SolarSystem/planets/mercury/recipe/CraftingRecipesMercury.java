package galaxyspace.systems.SolarSystem.planets.mercury.recipe;

import cpw.mods.fml.common.registry.GameRegistry;
import galaxyspace.core.registers.blocks.GSBlocks;
import galaxyspace.core.registers.items.GSItems;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

public class CraftingRecipesMercury {

   public static void loadRecipes() {
      addBlockRecipes();
      addItemRecipes();
      addBlockSmelting();  
      addCompressor();
      addAssembly();
   }

   private static void addBlockRecipes() {}
   private static void addItemRecipes() {}
   private static void addBlockSmelting() {
	   GameRegistry.addSmelting(new ItemStack(GSBlocks.MercuryBlocks, 1, 3), new ItemStack(Items.iron_ingot, 1, 0), 1.0F);
	   GameRegistry.addSmelting(new ItemStack(GSBlocks.MercuryBlocks, 1, 4), new ItemStack(GSItems.Ingots, 1, 2), 1.0F);
	   GameRegistry.addSmelting(new ItemStack(GSBlocks.MercuryBlocks, 1, 5), new ItemStack(GSItems.Ingots, 1, 1), 1.0F);
   }   
   private static void addCompressor() {}   
   private static void addAssembly() {}
}
