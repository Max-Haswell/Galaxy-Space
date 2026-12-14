package galaxyspace.core.integration.haswellnexus;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameRegistry;
import galaxyspace.systems.BarnardsSystem.core.registers.blocks.BRBlocks;
import galaxyspace.systems.BarnardsSystem.moons.barnarda_c1.blocks.Barnarda_C1_Blocks;
import galaxyspace.systems.SolarSystem.SolarSystemBodies;
import galaxyspace.systems.SolarSystem.planets.overworld.recipe.AssemberRecipes;
import galaxyspace.systems.SolarSystem.planets.overworld.recipe.RecyclerRecipes;
import galaxyspace.systems.SolarSystem.planets.overworld.recipe.RocketAssemblyRecipes;
import galaxyspace.core.registers.blocks.GSBlocks;
import micdoodle8.mods.galacticraft.core.items.GCItems;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapelessOreRecipe;

/**
 * Optional, registry-name-only integration with Haswell Nexus.
 *
 * This class intentionally has no Nexus imports or Nexus class references. It
 * is invoked after Galaxy Space's body handlers have registered their recipes,
 * and resolves every Nexus stack through Forge's registry at runtime.
 */
public final class HaswellNexusCompat
{
    private static final String MOD_ID = HaswellNexusCompatPolicy.MOD_ID;
    private static boolean attempted;
    private static boolean active;
    private static boolean allRecipesSynchronized;
    private static boolean unresolvedRecipe;

    /*
     * Empty by design for the current recipe set. The old metal ores remain
     * valid smelting inputs, GC's ingot item is shared with other mods, and
     * GalaxySpace:ores[3] still exists in Kuiper Belt content and Recycler
     * recipes. None of those metadata variants is safe to hide globally.
     */
    private static final List<ItemStack> safeNeiVariants = new ArrayList<ItemStack>();

    private HaswellNexusCompat()
    {
    }

    public static synchronized void postInit()
    {
        if (attempted)
        {
            return;
        }
        attempted = true;

        if (!HaswellNexusCompatPolicy.shouldIntegrate(Loader.isModLoaded(MOD_ID)))
        {
            return;
        }

        active = true;
        allRecipesSynchronized = true;

        // Only this registered generator creates GalaxySpace:ores[3] in dim 0.
        // Other uses of the shared metadata (including Kuiper Belt) are untouched.
        Block nexusUraniumOre = GameRegistry.findBlock(MOD_ID,
                HaswellNexusCompatPolicy.URANIUM_ORE_REGISTRY_NAME);
        if (nexusUraniumOre != null
                && HaswellNexusCompatPolicy.isOverworldUraniumSource(
                        HaswellNexusCompatPolicy.OVERWORLD_DIMENSION_ID,
                        HaswellNexusCompatPolicy.OVERWORLD_URANIUM_META))
        {
            // A missing generator means Overworld generation is disabled; keep
            // its normal output rather than treating that as a recipe failure.
            SolarSystemBodies.setOverworldUraniumOreTarget(nexusUraniumOre, 0);
        }

        Item nexusIngots = GameRegistry.findItem(MOD_ID,
                HaswellNexusCompatPolicy.INGOT_ITEM_REGISTRY_NAME);
        integrateMetal("copper", GameRegistry.findBlock(MOD_ID,
                HaswellNexusCompatPolicy.COPPER_ORE_REGISTRY_NAME),
                stack(nexusIngots, HaswellNexusCompatPolicy.nexusIngotMetadata("copper")),
                "oreCopper", "ingotCopper", copperSmeltingRoutes());
        integrateMetal("tin", GameRegistry.findBlock(MOD_ID,
                HaswellNexusCompatPolicy.TIN_ORE_REGISTRY_NAME),
                stack(nexusIngots, HaswellNexusCompatPolicy.nexusIngotMetadata("tin")),
                "oreTin", "ingotTin", tinSmeltingRoutes());
        integrateMetal("lead", GameRegistry.findBlock(MOD_ID,
                HaswellNexusCompatPolicy.LEAD_ORE_REGISTRY_NAME),
                stack(nexusIngots, HaswellNexusCompatPolicy.nexusIngotMetadata("lead")),
                "oreLead", "ingotLead", new SmeltingRoute[0]);
    }

    private static void integrateMetal(String material, Block nexusOre, ItemStack nexusIngot,
            String oreDictionaryOre, String oreDictionaryIngot, SmeltingRoute[] routes)
    {
        int expectedIngotMetadata = HaswellNexusCompatPolicy.nexusIngotMetadata(material);
        if (expectedIngotMetadata < 0 || nexusIngot == null
                || nexusIngot.getItemDamage() != expectedIngotMetadata
                || !HaswellNexusCompatPolicy.isSupportedMetalOreDictionaryName(oreDictionaryOre)
                || !HaswellNexusCompatPolicy.isSupportedMetalIngotDictionaryName(oreDictionaryIngot))
        {
            unresolvedRecipe = true;
            allRecipesSynchronized = false;
            return;
        }

        if (nexusOre == null || nexusIngot == null)
        {
            unresolvedRecipe = true;
            allRecipesSynchronized = false;
            return;
        }

        ItemStack nexusOreStack = new ItemStack(nexusOre, 1, 0);

        // Nexus normally registers these names itself. Adding a missing alias is
        // harmless and additive: no Galaxy Space OreDictionary entry is removed.
        // Report a missing pre-registration as unresolved, since recipes may
        // already have captured OreDictionary alternatives during postInit.
        boolean oreWasRegistered = ensureOreDictionaryAlias(oreDictionaryOre, nexusOreStack);
        boolean ingotWasRegistered = ensureOreDictionaryAlias(oreDictionaryIngot, nexusIngot);
        if (!oreWasRegistered || !ingotWasRegistered)
        {
            unresolvedRecipe = true;
            allRecipesSynchronized = false;
        }

        // This release has no Galaxy Space global crafting recipe whose output
        // is one of the legacy copper/tin/lead ingots. Do not scan or rewrite
        // CraftingManager's shared list: it also contains other mods' recipes.
        for (SmeltingRoute route : routes)
        {
            if (!replaceGalaxySpaceSmeltingOutput(route, nexusIngot))
            {
                unresolvedRecipe = true;
                allRecipesSynchronized = false;
            }
        }

        // These lists belong to Galaxy Space. Update only their exact old
        // ingot outputs, retaining recipe inputs and any other output data.
        // Only the legacy GC copper/tin stacks explicitly used by the audited
        // smelting routes are confirmed replacements. Do not rewrite arbitrary
        // third-party stacks merely because they share an OreDictionary key.
        ItemStack knownLegacyIngot = routes.length == 0 ? null : routes[0].legacyOutput;
        if (knownLegacyIngot != null
                && !replaceGalaxySpaceMachineOutputs(knownLegacyIngot, nexusIngot))
        {
            unresolvedRecipe = true;
            allRecipesSynchronized = false;
        }
    }

    private static boolean ensureOreDictionaryAlias(String name, ItemStack stack)
    {
        if (stack == null)
        {
            return false;
        }

        for (ItemStack registered : OreDictionary.getOres(name))
        {
            if (sameItemAndMetadata(registered, stack))
            {
                return true;
            }
        }

        OreDictionary.registerOre(name, stack.copy());
        return false;
    }

    /**
     * Replaces only the furnace entry for an explicitly audited Galaxy Space
     * source stack. Conflicting recipes are left intact rather than guessed at.
     */
    private static boolean replaceGalaxySpaceSmeltingOutput(SmeltingRoute route, ItemStack nexusIngot)
    {
        FurnaceRecipes furnace = FurnaceRecipes.smelting();
        Map<ItemStack, ItemStack> recipes = furnace.getSmeltingList();
        ItemStack currentOutput = null;

        for (Map.Entry<ItemStack, ItemStack> entry : recipes.entrySet())
        {
            if (sameItemAndMetadata(entry.getKey(), route.input))
            {
                currentOutput = entry.getValue();
                break;
            }
        }

        // A disabled optional system or an absent recipe has nothing to change.
        if (currentOutput == null)
        {
            return true;
        }
        if (sameItemAndMetadata(currentOutput, nexusIngot))
        {
            return true;
        }
        if (!HaswellNexusCompatPolicy.shouldReplaceLegacyOutput(active, nexusIngot != null,
                sameItemAndMetadata(currentOutput, route.legacyOutput)))
        {
            return false;
        }

        float legacyExperience = furnace.func_151398_b(currentOutput);
        if (hasFurnaceOutput(recipes, nexusIngot)
                && !sameExperience(legacyExperience, furnace.func_151398_b(nexusIngot)))
        {
            // Furnace XP is keyed by output stack, not by input. Avoid changing
            // an existing Nexus/third-party output's XP when it differs.
            return false;
        }

        ItemStack replacement = withStackSize(nexusIngot, currentOutput.stackSize);
        GameRegistry.addSmelting(route.input, replacement, legacyExperience);

        ItemStack updatedOutput = null;
        for (Map.Entry<ItemStack, ItemStack> entry : recipes.entrySet())
        {
            if (sameItemAndMetadata(entry.getKey(), route.input))
            {
                updatedOutput = entry.getValue();
                break;
            }
        }
        return sameItemAndMetadata(updatedOutput, replacement)
                && updatedOutput.stackSize == replacement.stackSize;
    }

    private static boolean hasFurnaceOutput(Map<ItemStack, ItemStack> recipes, ItemStack output)
    {
        for (ItemStack candidate : recipes.values())
        {
            if (sameItemAndMetadata(candidate, output))
            {
                return true;
            }
        }
        return false;
    }

    private static boolean replaceGalaxySpaceMachineOutputs(ItemStack legacyIngot, ItemStack nexusIngot)
    {
        RecyclerRecipes recycler = RecyclerRecipes.recycling();
        recycler.replaceOutput(legacyIngot, nexusIngot);

        boolean assemblerOk = replaceRecipeList(AssemberRecipes.instance.getRecipeList(), legacyIngot, nexusIngot);
        boolean rocketAssemblyOk = replaceRecipeList(RocketAssemblyRecipes.getRecipeList(), legacyIngot, nexusIngot);
        return assemblerOk && rocketAssemblyOk;
    }

    private static boolean replaceRecipeList(List<IRecipe> recipes, ItemStack legacyOutput, ItemStack nexusOutput)
    {
        boolean complete = true;
        for (int index = 0; index < recipes.size(); index++)
        {
            IRecipe recipe = recipes.get(index);
            ItemStack currentOutput = recipe == null ? null : recipe.getRecipeOutput();
            if (!sameItemAndMetadata(currentOutput, legacyOutput))
            {
                continue;
            }

            ItemStack replacementOutput = withStackSize(nexusOutput, currentOutput.stackSize);
            IRecipe replacementRecipe = copyRecipeWithOutput(recipe, replacementOutput);
            if (replacementRecipe == null)
            {
                complete = false;
                continue;
            }
            recipes.set(index, replacementRecipe);
        }
        return complete;
    }

    private static IRecipe copyRecipeWithOutput(IRecipe recipe, ItemStack output)
    {
        if (recipe instanceof ShapedRecipes)
        {
            ShapedRecipes shaped = (ShapedRecipes) recipe;
            ItemStack[] ingredients = new ItemStack[shaped.recipeItems.length];
            for (int index = 0; index < shaped.recipeItems.length; index++)
            {
                ingredients[index] = shaped.recipeItems[index] == null ? null : shaped.recipeItems[index].copy();
            }
            return new ShapedRecipes(shaped.recipeWidth, shaped.recipeHeight, ingredients, output.copy());
        }

        if (recipe instanceof ShapelessOreRecipe)
        {
            List<?> ingredients = ((ShapelessOreRecipe) recipe).getInput();
            return new ShapelessOreRecipe(output.copy(), ingredients.toArray());
        }

        // Do not replace an unknown recipe type: the machine may depend on
        // implementation-specific matching or processing behavior.
        return null;
    }

    private static boolean sameExperience(float first, float second)
    {
        return Math.abs(first - second) < 0.00001F;
    }

    private static boolean sameItemAndMetadata(ItemStack first, ItemStack second)
    {
        return first != null && second != null && first.isItemEqual(second);
    }

    private static ItemStack withStackSize(ItemStack template, int stackSize)
    {
        if (template == null)
        {
            return null;
        }
        ItemStack result = template.copy();
        result.stackSize = stackSize;
        return result;
    }

    private static ItemStack stack(Item item, int metadata)
    {
        return item == null || metadata < 0 ? null : new ItemStack(item, 1, metadata);
    }

    private static SmeltingRoute[] copperSmeltingRoutes()
    {
        List<SmeltingRoute> routes = new ArrayList<SmeltingRoute>();
        ItemStack oldCopperIngot = new ItemStack(GCItems.basicItem, 1, 3);
        addSmeltingRoute(routes, GSBlocks.IoBlocks, 3, oldCopperIngot);
        addSmeltingRoute(routes, BRBlocks.BarnardaCOres, 7, oldCopperIngot);
        addSmeltingRoute(routes, BRBlocks.BarnardaC1Blocks, Barnarda_C1_Blocks.COPPER_ORE, oldCopperIngot);
        // Alpha Centauri is optional; do not construct an ItemStack for its
        // unregistered Block when that system is disabled.
        addSmeltingRoute(routes, GameRegistry.findBlock("GalaxySpace", "proximabblocks"), 7, oldCopperIngot);
        return routes.toArray(new SmeltingRoute[routes.size()]);
    }

    private static SmeltingRoute[] tinSmeltingRoutes()
    {
        List<SmeltingRoute> routes = new ArrayList<SmeltingRoute>();
        ItemStack oldTinIngot = new ItemStack(GCItems.basicItem, 1, 4);
        addSmeltingRoute(routes, BRBlocks.BarnardaCOres, 8, oldTinIngot);
        addSmeltingRoute(routes, BRBlocks.BarnardaC1Blocks, Barnarda_C1_Blocks.TIN_ORE, oldTinIngot);
        addSmeltingRoute(routes, GameRegistry.findBlock("GalaxySpace", "proximabblocks"), 6, oldTinIngot);
        return routes.toArray(new SmeltingRoute[routes.size()]);
    }

    private static void addSmeltingRoute(List<SmeltingRoute> routes, Block source, int metadata,
            ItemStack legacyOutput)
    {
        Item sourceItem = source == null ? null : Item.getItemFromBlock(source);
        if (sourceItem != null)
        {
            routes.add(new SmeltingRoute(new ItemStack(sourceItem, 1, metadata), legacyOutput.copy()));
        }
    }

    private static final class SmeltingRoute
    {
        private final ItemStack input;
        private final ItemStack legacyOutput;

        private SmeltingRoute(ItemStack input, ItemStack legacyOutput)
        {
            this.input = input;
            this.legacyOutput = legacyOutput;
        }
    }

    public static boolean isActive()
    {
        return active;
    }

    public static boolean areRecipesSynchronized()
    {
        return active && allRecipesSynchronized;
    }

    public static boolean hasUnresolvedRecipes()
    {
        return unresolvedRecipe;
    }

    /**
     * NEI calls this after postInit. Stacks are returned only after all relevant
     * recipes are known to be synchronized and a candidate is no longer used.
     * There are currently no such candidates: the shared old metadata remains
     * valid, so keeping it visible is the safe behavior.
     */
    public static List<ItemStack> getNeiItemsSafeToHide()
    {
        if (!HaswellNexusCompatPolicy.mayHideLegacyVariant(active, allRecipesSynchronized,
                unresolvedRecipe, false))
        {
            return Collections.emptyList();
        }

        List<ItemStack> copy = new ArrayList<ItemStack>(safeNeiVariants.size());
        for (ItemStack stack : safeNeiVariants)
        {
            copy.add(stack.copy());
        }
        return copy;
    }
}
