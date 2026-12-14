package galaxyspace.core.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import micdoodle8.mods.galacticraft.api.GalacticraftRegistry;
import net.minecraft.item.ItemStack;

/** Safe selection of Galacticraft dungeon loot when another mod or config changes a loot pool. */
public final class GSDungeonLoot
{
    private GSDungeonLoot()
    {
    }

    public static ItemStack getRandomLoot(int tier, Random random)
    {
        if (random == null)
        {
            return null;
        }

        List<ItemStack> registeredLoot = GalacticraftRegistry.getDungeonLoot(tier);
        if (registeredLoot == null || registeredLoot.isEmpty())
        {
            return null;
        }

        List<ItemStack> availableLoot = new ArrayList<ItemStack>(registeredLoot.size());
        for (ItemStack stack : registeredLoot)
        {
            if (stack != null && stack.stackSize > 0)
            {
                availableLoot.add(stack);
            }
        }

        if (availableLoot.isEmpty())
        {
            return null;
        }

        return availableLoot.get(random.nextInt(availableLoot.size())).copy();
    }
}
