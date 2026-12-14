package galaxyspace.core.integration.haswellnexus;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class HaswellNexusCompatPolicyTest
{
    @Test
    public void absentNexusLeavesIntegrationAndHidingDisabled()
    {
        assertFalse(HaswellNexusCompatPolicy.shouldIntegrate(false));
        assertFalse(HaswellNexusCompatPolicy.shouldReplaceLegacyOutput(false, true, true));
        assertFalse(HaswellNexusCompatPolicy.mayHideLegacyVariant(false, true, false, false));
    }

    @Test
    public void installedNexusOnlyReplacesResolvedLegacyOutputs()
    {
        assertTrue(HaswellNexusCompatPolicy.shouldIntegrate(true));
        assertTrue(HaswellNexusCompatPolicy.shouldReplaceLegacyOutput(true, true, true));
        assertFalse(HaswellNexusCompatPolicy.shouldReplaceLegacyOutput(true, false, true));
        assertFalse(HaswellNexusCompatPolicy.shouldReplaceLegacyOutput(true, true, false));
    }

    @Test
    public void uraniumSourceIsOnlyOverworldMetadataThree()
    {
        assertTrue(HaswellNexusCompatPolicy.isOverworldUraniumSource(0, 3));
        assertFalse(HaswellNexusCompatPolicy.isOverworldUraniumSource(0, 2));
        assertFalse(HaswellNexusCompatPolicy.isOverworldUraniumSource(0, 4));
        assertFalse(HaswellNexusCompatPolicy.isOverworldUraniumSource(-1021, 3));
        assertFalse(HaswellNexusCompatPolicy.isOverworldUraniumSource(1, 3));
    }

    @Test
    public void nexusRegistryNamesMatchTheConfirmedContentIds()
    {
        assertEquals("haswellnexus", HaswellNexusCompatPolicy.MOD_ID);
        assertEquals("ore_copper", HaswellNexusCompatPolicy.COPPER_ORE_REGISTRY_NAME);
        assertEquals("ore_tin", HaswellNexusCompatPolicy.TIN_ORE_REGISTRY_NAME);
        assertEquals("ore_lead", HaswellNexusCompatPolicy.LEAD_ORE_REGISTRY_NAME);
        assertEquals("ore_uranium", HaswellNexusCompatPolicy.URANIUM_ORE_REGISTRY_NAME);
        assertEquals("ingot", HaswellNexusCompatPolicy.INGOT_ITEM_REGISTRY_NAME);
    }

    @Test
    public void nexusIngotMetadataCoversOnlyCopperTinAndLead()
    {
        assertEquals(0, HaswellNexusCompatPolicy.nexusIngotMetadata("copper"));
        assertEquals(1, HaswellNexusCompatPolicy.nexusIngotMetadata("tin"));
        assertEquals(2, HaswellNexusCompatPolicy.nexusIngotMetadata("lead"));
        assertEquals(-1, HaswellNexusCompatPolicy.nexusIngotMetadata("uranium"));
    }

    @Test
    public void supportedOreDictionaryAliasesAreLimitedToNexusMetals()
    {
        assertTrue(HaswellNexusCompatPolicy.isSupportedMetalOreDictionaryName("oreCopper"));
        assertTrue(HaswellNexusCompatPolicy.isSupportedMetalOreDictionaryName("oreTin"));
        assertTrue(HaswellNexusCompatPolicy.isSupportedMetalOreDictionaryName("oreLead"));
        assertFalse(HaswellNexusCompatPolicy.isSupportedMetalOreDictionaryName("oreUranium"));
        assertTrue(HaswellNexusCompatPolicy.isSupportedMetalIngotDictionaryName("ingotCopper"));
        assertTrue(HaswellNexusCompatPolicy.isSupportedMetalIngotDictionaryName("ingotTin"));
        assertTrue(HaswellNexusCompatPolicy.isSupportedMetalIngotDictionaryName("ingotLead"));
        assertFalse(HaswellNexusCompatPolicy.isSupportedMetalIngotDictionaryName("ingotUranium"));
    }

    @Test
    public void neiHidingRequiresCompleteSyncAndNoRemainingUse()
    {
        assertFalse(HaswellNexusCompatPolicy.mayHideLegacyVariant(true, false, false, false));
        assertFalse(HaswellNexusCompatPolicy.mayHideLegacyVariant(true, true, true, false));
        assertFalse(HaswellNexusCompatPolicy.mayHideLegacyVariant(true, true, false, true));
        assertTrue(HaswellNexusCompatPolicy.mayHideLegacyVariant(true, true, false, false));
    }
}
