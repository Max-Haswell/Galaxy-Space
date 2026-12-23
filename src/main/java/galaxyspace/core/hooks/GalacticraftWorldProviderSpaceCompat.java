package galaxyspace.core.hooks;

import java.lang.reflect.Field;

/**
 * Resolves Galacticraft's VillageCollection tick counter across MCP and SRG
 * runtime names. Galacticraft 1.7.10 chooses only one name based on its
 * deobfuscation check, which can disagree with the field name exposed by a
 * modded launch environment.
 */
public final class GalacticraftWorldProviderSpaceCompat
{
    private static final String MCP_TICK_COUNTER = "tickCounter";
    private static final String SRG_TICK_COUNTER = "field_75553_e";

    private GalacticraftWorldProviderSpaceCompat()
    {
    }

    /**
     * Looks up the VillageCollection counter using the preferred name first,
     * then the known MCP and SRG names. This method is called by a bytecode
     * patch in Galacticraft's WorldProviderSpace class initializer.
     */
    public static Field getTickCounterField(Class<?> owner, String preferredName) throws NoSuchFieldException
    {
        if (owner == null)
        {
            throw new NoSuchFieldException("VillageCollection class was null");
        }

        String[] candidates = { preferredName, MCP_TICK_COUNTER, SRG_TICK_COUNTER };
        for (int i = 0; i < candidates.length; i++)
        {
            String candidate = candidates[i];
            if (candidate == null || candidate.length() == 0 || wasAlreadyTried(candidates, i, candidate))
            {
                continue;
            }

            try
            {
                return owner.getDeclaredField(candidate);
            }
            catch (NoSuchFieldException ignored)
            {
                // The next known name may be the one exposed by this runtime.
            }
        }

        throw new NoSuchFieldException("Could not find VillageCollection tick counter (MCP/SRG name) in "
                + owner.getName());
    }

    private static boolean wasAlreadyTried(String[] candidates, int currentIndex, String candidate)
    {
        for (int i = 0; i < currentIndex; i++)
        {
            if (candidate.equals(candidates[i]))
            {
                return true;
            }
        }
        return false;
    }
}
