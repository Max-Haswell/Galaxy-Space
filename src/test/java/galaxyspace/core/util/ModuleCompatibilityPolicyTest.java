package galaxyspace.core.util;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import galaxyspace.core.util.GSUtils.Module_Type;

public class ModuleCompatibilityPolicyTest
{
    @Test
    public void requiresLoadedModuleAndMatchingItemType()
    {
        assertTrue(ModuleCompatibilityPolicy.isCompatible(Module_Type.TOOLS, Module_Type.TOOLS, -1, false, -1, true));
        assertFalse(ModuleCompatibilityPolicy.isCompatible(Module_Type.TOOLS, Module_Type.SPACESUIT, -1, false, -1, true));
        assertFalse(ModuleCompatibilityPolicy.isCompatible(Module_Type.TOOLS, Module_Type.TOOLS, -1, false, -1, false));
        assertFalse(ModuleCompatibilityPolicy.isCompatible(null, Module_Type.TOOLS, -1, false, -1, true));
    }

    @Test
    public void universalModulesIgnoreItemTypeButRespectArmorSlot()
    {
        assertTrue(ModuleCompatibilityPolicy.isCompatible(Module_Type.ALL, Module_Type.TOOLS, 2, false, -1, true));
        assertTrue(ModuleCompatibilityPolicy.isCompatible(Module_Type.ALL, Module_Type.SPACESUIT, -1, true, 3, true));
        assertTrue(ModuleCompatibilityPolicy.isCompatible(Module_Type.ALL, Module_Type.TOOLS, 2, true, 1, true));
        assertFalse(ModuleCompatibilityPolicy.isCompatible(Module_Type.ALL, Module_Type.TOOLS, 2, true, 0, true));
    }

    @Test
    public void armorEquipmentSlotsUseTheRuntimeHelmetToBootsMapping()
    {
        assertTrue(ModuleCompatibilityPolicy.isCompatible(Module_Type.SPACESUIT, Module_Type.SPACESUIT, 0, true, 3, true));
        assertTrue(ModuleCompatibilityPolicy.isCompatible(Module_Type.SPACESUIT, Module_Type.SPACESUIT, 1, true, 2, true));
        assertTrue(ModuleCompatibilityPolicy.isCompatible(Module_Type.SPACESUIT, Module_Type.SPACESUIT, 2, true, 1, true));
        assertTrue(ModuleCompatibilityPolicy.isCompatible(Module_Type.SPACESUIT, Module_Type.SPACESUIT, 3, true, 0, true));
        assertTrue(ModuleCompatibilityPolicy.isCompatible(Module_Type.SPACESUIT, Module_Type.SPACESUIT, -1, true, 2, true));
        assertFalse(ModuleCompatibilityPolicy.isCompatible(Module_Type.SPACESUIT, Module_Type.SPACESUIT, 0, true, 0, true));
        assertFalse(ModuleCompatibilityPolicy.isCompatible(Module_Type.SPACESUIT, Module_Type.SPACESUIT, 4, true, 0, true));
        assertFalse(ModuleCompatibilityPolicy.isCompatible(Module_Type.SPACESUIT, Module_Type.SPACESUIT, 0, true, 4, true));
    }
}
