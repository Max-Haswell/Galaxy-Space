package galaxyspace.core.util;

import galaxyspace.core.util.GSUtils.Module_Type;

/**
 * Shared rules for deciding whether a modification module can be installed on
 * an item. This class is deliberately independent of Minecraft objects so the
 * compatibility rules can be unit tested without starting a game runtime.
 */
public final class ModuleCompatibilityPolicy
{
    private ModuleCompatibilityPolicy()
    {
    }

    public static boolean isCompatible(Module_Type moduleType, Module_Type itemType, int moduleEquipmentSlot,
            boolean armorItem, int armorType, boolean moduleLoaded)
    {
        if (!moduleLoaded || moduleType == null || itemType == null)
        {
            return false;
        }

        if (moduleType != Module_Type.ALL && moduleType != itemType)
        {
            return false;
        }

        if (!armorItem || moduleEquipmentSlot == -1)
        {
            return true;
        }

        // ItemArmor uses 0 for boots and 3 for the helmet. Module equipment
        // slots use the opposite order: 0 for the helmet and 3 for boots.
        return armorType >= 0 && armorType <= 3 && moduleEquipmentSlot == 3 - armorType;
    }
}
