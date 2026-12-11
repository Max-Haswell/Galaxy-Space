package galaxyspace.systems.SolarSystem.moons.europa.recipe;

import cpw.mods.fml.common.registry.GameRegistry;
import galaxyspace.core.registers.blocks.GSBlocks;
import micdoodle8.mods.galacticraft.core.items.GCItems;
import net.minecraft.item.ItemStack;


public class CraftingRecipesEuropa {

   public static void loadRecipes() {
      addBlockRecipes();
      addItemRecipes();
      addBlockSmelting();  
      addCompressor();
      addAssembly();
   }

   private static void addBlockRecipes() {
      //GameRegistry.addRecipe(new ItemStack(BlocksAddon.EuropaGlowStone, 1), new Object[]{"##", "##", '#', new ItemStack(ItemsAddon.BlueCrystallEuropa, 1)});
     	   
   }

   private static void addItemRecipes()
   {
	 
   }

   private static void addBlockSmelting() {
	   GameRegistry.addSmelting(new ItemStack(GSBlocks.EuropaBlocks, 1, 5), new ItemStack(GCItems.basicItem, 1, 5), 1.0F);
		 
   }
   
   private static void addCompressor() {  
	   //CompressorRecipes.addShapelessRecipe(new ItemStack(GSItems.CompressedPlates, 1, 4), "ingotMagnesium", "ingotMagnesium");
		  
   }
   
   private static void addAssembly() {
	   
	 	    
   }
}
