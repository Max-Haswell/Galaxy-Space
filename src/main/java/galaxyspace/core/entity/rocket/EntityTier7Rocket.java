package galaxyspace.core.entity.rocket;

import micdoodle8.mods.galacticraft.api.entity.IRocketType.EnumRocketType;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/**
 * Legacy class-name shim for integrations that probe rocket classes through
 * the former Galaxy Space package. Galaxy Space does not register a native
 * Tier 7 rocket; this alias reuses the Tier 6 implementation only so the old
 * class lookup can resolve the expected name.
 */
public class EntityTier7Rocket extends galaxyspace.systems.SolarSystem.planets.overworld.entities.EntityTier6Rocket {

    public EntityTier7Rocket(World world) {
        super(world);
    }

    public EntityTier7Rocket(World world, double x, double y, double z, EnumRocketType rocketType) {
        super(world, x, y, z, rocketType);
    }

    public EntityTier7Rocket(World world, double x, double y, double z, boolean reversed, EnumRocketType rocketType, ItemStack[] inventory) {
        super(world, x, y, z, reversed, rocketType, inventory);
    }
}
