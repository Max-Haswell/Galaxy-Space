package galaxyspace.systems.SolarSystem.planets.overworld.recipe;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

public class RecyclerRecipes
{
    private static final RecyclerRecipes recyclerBase = new RecyclerRecipes();
    private final List<RecycleRecipe> recipes = new ArrayList<RecycleRecipe>();

    public static RecyclerRecipes recycling()
    {
        return recyclerBase;
    }

    public void addNewRecipe(ItemStack input, ItemStack output, FluidStack fluid)
    {
        this.recipes.add(new RecycleRecipe(input, output, null, 100, 100, fluid));
    }

    public void addNewRecipe(ItemStack input, ItemStack output, int chance, FluidStack fluid)
    {
        this.recipes.add(new RecycleRecipe(input, output, null, chance, 100, fluid));
    }

    /**
     * Adds a recipe with two independent item outputs and optional chances.
     * A null output is allowed, so fluid-only recycling recipes remain valid.
     */
    public void addNewRecipe(ItemStack input, ItemStack output, ItemStack output2, int chance, int chance2, FluidStack fluid)
    {
        this.recipes.add(new RecycleRecipe(input, output, output2, chance, chance2, fluid));
    }

    public List<RecycleRecipe> getRecipes()
    {
        return this.recipes;
    }

    /**
     * Replaces an exact item output in Galaxy Space's recycler recipes while
     * retaining the input, secondary byproduct, fluid, quantities, and both
     * independent chance values. Returns the number of changed output slots.
     */
    public int replaceOutput(ItemStack oldOutput, ItemStack replacement)
    {
        if (oldOutput == null || replacement == null)
        {
            return 0;
        }

        int replacements = 0;
        for (int index = 0; index < this.recipes.size(); index++)
        {
            RecycleRecipe recipe = this.recipes.get(index);
            ItemStack output = recipe.getOutput();
            ItemStack output2 = recipe.getOutput2();
            boolean changed = false;

            if (output != null && output.isItemEqual(oldOutput))
            {
                output = copyWithSize(replacement, output.stackSize);
                replacements++;
                changed = true;
            }
            if (output2 != null && output2.isItemEqual(oldOutput))
            {
                output2 = copyWithSize(replacement, output2.stackSize);
                replacements++;
                changed = true;
            }

            if (changed)
            {
                this.recipes.set(index, new RecycleRecipe(recipe.getInput(), output, output2,
                        recipe.getChance(), recipe.getChance2(), recipe.getFluidStack()));
            }
        }
        return replacements;
    }

    private static ItemStack copyWithSize(ItemStack template, int stackSize)
    {
        ItemStack result = template.copy();
        result.stackSize = stackSize;
        return result;
    }

    public RecycleRecipe getRecipe(ItemStack stack)
    {
        if (stack == null)
        {
            return null;
        }

        for (RecycleRecipe recipe : this.recipes)
        {
            if (recipe.getInput() != null && recipe.getInput().isItemEqual(stack))
            {
                return recipe;
            }
        }

        return null;
    }

    public void removeRecipe(ItemStack stack)
    {
        if (stack == null)
        {
            return;
        }

        Iterator<RecycleRecipe> iterator = this.recipes.iterator();
        while (iterator.hasNext())
        {
            RecycleRecipe recipe = iterator.next();
            if (recipe.getInput() != null && recipe.getInput().isItemEqual(stack))
            {
                iterator.remove();
                return;
            }
        }
    }

    public class RecycleRecipe
    {
        private final ItemStack input;
        private final ItemStack output;
        private final ItemStack output2;
        private final FluidStack fluid;
        private final int chancePercent;
        private final int chancePercent2;

        public RecycleRecipe(ItemStack input, ItemStack output, FluidStack fluid)
        {
            this(input, output, null, 100, 100, fluid);
        }

        public RecycleRecipe(ItemStack input, ItemStack output, FluidStack fluid, int chance)
        {
            this(input, output, null, chance, 100, fluid);
        }

        public RecycleRecipe(ItemStack input, ItemStack output, ItemStack output2, FluidStack fluid, int chance, int chance2)
        {
            this(input, output, output2, chance, chance2, fluid);
        }

        private RecycleRecipe(ItemStack input, ItemStack output, ItemStack output2, int chance, int chance2, FluidStack fluid)
        {
            this.input = input == null ? null : input.copy();
            this.output = output == null ? null : output.copy();
            this.output2 = output2 == null ? null : output2.copy();
            this.fluid = fluid == null ? null : fluid.copy();
            this.chancePercent = normalizeChance(chance);
            this.chancePercent2 = normalizeChance(chance2);
        }

        private int normalizeChance(int chance)
        {
            return Math.max(0, Math.min(100, chance));
        }

        public ItemStack getInput()
        {
            return this.input;
        }

        public ItemStack getOutput()
        {
            return this.output;
        }

        public ItemStack getOutput2()
        {
            return this.output2;
        }

        /** Retains the reference implementation's method name for recipe integrations. */
        public ItemStack getOutput_2()
        {
            return this.output2;
        }

        public FluidStack getFluidStack()
        {
            return this.fluid;
        }

        public boolean hasChance()
        {
            return this.chancePercent < 100;
        }

        public int getChance()
        {
            return this.chancePercent;
        }

        public boolean hasChance2()
        {
            return this.chancePercent2 < 100;
        }

        /** Retains the reference implementation's method name for recipe integrations. */
        public boolean hasChance_2()
        {
            return this.hasChance2();
        }

        public int getChance2()
        {
            return this.chancePercent2;
        }

        /** Retains the reference implementation's method name for recipe integrations. */
        public int getChance_2()
        {
            return this.chancePercent2;
        }
    }
}
