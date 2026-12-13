package galaxyspace.core.integration.minetweaker.handlers;

import galaxyspace.systems.SolarSystem.planets.overworld.recipe.RocketAssemblyRecipes;
import minetweaker.IUndoableAction;
import minetweaker.MineTweakerAPI;
import minetweaker.api.item.IIngredient;
import minetweaker.api.item.IItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenMethod;

import java.util.ArrayList;
import java.util.List;

import static galaxyspace.core.integration.minetweaker.GSMinetweakerConfig.getObjects;
import static galaxyspace.core.integration.minetweaker.GSMinetweakerConfig.getStack;



@ZenClass("mods.galaxyspace.RocketAssembly")
public class MTHandler_RocketAssembly {

	/**
	 * Index:
	 *  1 - Cone
	 *  2 - Body Right
	 *  3 - Body Left
	 *  4 - Engine
	 *  5 - Booster Top
	 *  6 - Booster Bottom
	 *  7 - Vane Top
	 *  8 - Vane Bottom
	 */
	public static List<List<ItemStack>> material = new ArrayList<>(8);
	static {
		for (int i = 0; i < 8; i++) {
			material.add(new ArrayList<>());
		}
	}
	public static boolean itemIsMaterial(ItemStack stack) {
		for (int i = 0; i < material.size(); i++) {
			if (itemIsMaterialForSlot(i, stack)) {
				return true;
			}
		}
		return false;
	}

	public static boolean itemIsMaterialForSlot(int materialSlot, ItemStack stack) {
		if (stack == null || materialSlot < 0 || materialSlot >= material.size()) {
			return false;
		}

		for (ItemStack candidate : material.get(materialSlot)) {
			if (candidate != null && OreDictionary.itemMatches(candidate, stack, false)) {
				return true;
			}
		}
		return false;
	}

	@ZenMethod
    public static void addRecipe(IItemStack output, IIngredient[] ingredients) {
		if (ingredients == null || ingredients.length == 0 || ingredients.length > material.size()) {
			throw new IllegalArgumentException("Rocket assembly recipes require between 1 and " + material.size() + " ingredients.");
		}

		Object[] objects = getObjects(ingredients);
		for (Object ingredient : objects) {
			if (!(ingredient instanceof ItemStack) && (!(ingredient instanceof String) || ((String) ingredient).isEmpty())) {
				throw new IllegalArgumentException("Rocket assembly ingredients must be item stacks or ore dictionary entries.");
			}
		}

		for (int i = 0; i < objects.length; i++) {
			Object ingredient = objects[i];
			if (ingredient instanceof ItemStack) {
				material.get(i).add(((ItemStack) ingredient).copy());
			} else {
				for (ItemStack oreStack : OreDictionary.getOres((String) ingredient)) {
					if (oreStack != null) {
						material.get(i).add(oreStack.copy());
					}
				}
			}
		}

        MineTweakerAPI.apply(new Add(getStack(output), objects));
    }
    
    @ZenMethod
	public static void removeRecipe(IItemStack output) {
		MineTweakerAPI.apply(new Remove(getStack(output)));
	}
    
    private static class Add implements IUndoableAction {
		
    	private ItemStack stack;
    	private Object[] objects;
    	
		public Add(ItemStack stack, Object[] objects) {
			this.stack = stack;
			this.objects = objects;

		}

		@Override
		public void apply() {
			System.out.println("Added rocket assembly recipe for: " + this.stack.getDisplayName());
			RocketAssemblyRecipes.addShapelessRecipe(this.stack, this.objects);

		}

		@Override
		public boolean canUndo() {
			return true;
		}

		@Override
		public void undo() {
			RocketAssemblyRecipes.instance.removeRecipe(stack);
		}

		@Override
		public String describe() {
			return String.format("Adding Assembly Machine recipe for item %s", stack.getDisplayName());
		}

		@Override
		public String describeUndo() {
			return String.format("Removing Assembly Machine recipe for item %s", stack.getDisplayName());
		}

		@Override
		public Object getOverrideKey() {
			return null;
		}
	}  
	
	private static class Remove implements IUndoableAction {

		private final ItemStack output;
		List<ItemStack> removed = new ArrayList<ItemStack>();
		
		public Remove(ItemStack stack) {
			output = stack;
		}

		@Override
		public void apply() {
			RocketAssemblyRecipes.instance.removeRecipes(output);
		}

		@Override
		public boolean canUndo() {
			return false;
		}

		@Override
		public void undo() {
			
		}

		@Override
		public String describe() {
			return String.format("Removing all recipes for %s", output.getUnlocalizedName());
		}

		@Override
		public String describeUndo() {
			return String.format("Re-adding previously removed recipes for %s", output.getUnlocalizedName());
		}

		@Override
		public Object getOverrideKey() {
			return null;
		}
	}

}
