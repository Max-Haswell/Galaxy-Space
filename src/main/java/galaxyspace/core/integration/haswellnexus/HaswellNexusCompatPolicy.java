package galaxyspace.core.integration.haswellnexus;

/**
 * Small, game-independent rules for the optional Haswell Nexus integration.
 * Keeping the scope rules here makes the mod-presence and metadata boundaries
 * straightforward to exercise without loading Minecraft or Nexus classes.
 */
public final class HaswellNexusCompatPolicy
{
    public static final String MOD_ID = "haswellnexus";

    // Confirmed against the Haswell Nexus NexusBlocks/NexusItems registration source.
    public static final String COPPER_ORE_REGISTRY_NAME = "ore_copper";
    public static final String TIN_ORE_REGISTRY_NAME = "ore_tin";
    public static final String LEAD_ORE_REGISTRY_NAME = "ore_lead";
    public static final String URANIUM_ORE_REGISTRY_NAME = "ore_uranium";
    public static final String INGOT_ITEM_REGISTRY_NAME = "ingot";
    public static final int COPPER_INGOT_METADATA = 0;
    public static final int TIN_INGOT_METADATA = 1;
    public static final int LEAD_INGOT_METADATA = 2;

    public static final int OVERWORLD_DIMENSION_ID = 0;
    public static final int OVERWORLD_URANIUM_META = 3;

    private HaswellNexusCompatPolicy()
    {
    }

    public static boolean shouldIntegrate(boolean nexusLoaded)
    {
        return nexusLoaded;
    }

    public static boolean shouldReplaceLegacyOutput(boolean nexusLoaded, boolean targetStackResolved,
            boolean legacyOutputMatches)
    {
        return nexusLoaded && targetStackResolved && legacyOutputMatches;
    }

    /**
     * The only Galaxy Space uranium source in this integration is Ores[3] in
     * dimension zero. The same metadata is used by special-space content and
     * therefore must not be treated as a global replacement target.
     */
    public static boolean isOverworldUraniumSource(int dimensionId, int metadata)
    {
        return dimensionId == OVERWORLD_DIMENSION_ID && metadata == OVERWORLD_URANIUM_META;
    }

    /**
     * Nexus has no uranium ingot. Returning -1 for it prevents accidental
     * output substitutions while still allowing copper, tin, and lead.
     */
    public static int nexusIngotMetadata(String material)
    {
        if ("copper".equals(material))
        {
            return COPPER_INGOT_METADATA;
        }
        if ("tin".equals(material))
        {
            return TIN_INGOT_METADATA;
        }
        if ("lead".equals(material))
        {
            return LEAD_INGOT_METADATA;
        }
        return -1;
    }

    public static boolean isSupportedMetalOreDictionaryName(String name)
    {
        return "oreCopper".equals(name) || "oreTin".equals(name) || "oreLead".equals(name);
    }

    public static boolean isSupportedMetalIngotDictionaryName(String name)
    {
        return "ingotCopper".equals(name) || "ingotTin".equals(name) || "ingotLead".equals(name);
    }

    /**
     * NEI hiding is allowed only for a fully synchronized, genuinely obsolete
     * stack. A variant still used by another handler, dimension, or recipe is
     * deliberately left visible.
     */
    public static boolean mayHideLegacyVariant(boolean nexusLoaded, boolean allRecipesSynchronized,
            boolean unresolvedRecipe, boolean stillUsed)
    {
        return nexusLoaded && allRecipesSynchronized && !unresolvedRecipe && !stillUsed;
    }
}
