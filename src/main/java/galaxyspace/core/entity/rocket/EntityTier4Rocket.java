package galaxyspace.core.entity.rocket;

import micdoodle8.mods.galacticraft.api.entity.IRocketType.EnumRocketType;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/**
 * Compatibility alias for integrations that still look up the former
 * Galaxy Space rocket package. Registered entities continue to use the
 * implementation in systems.SolarSystem.planets.overworld.entities.
 */
public class EntityTier4Rocket extends galaxyspace.systems.SolarSystem.planets.overworld.entities.EntityTier4Rocket {

    public EntityTier4Rocket(World world) {
        super(world);
    }

    public EntityTier4Rocket(World world, double x, double y, double z, EnumRocketType rocketType) {
        super(world, x, y, z, rocketType);
    }

    public EntityTier4Rocket(World world, double x, double y, double z, boolean reversed, EnumRocketType rocketType, ItemStack[] inventory) {
        super(world, x, y, z, reversed, rocketType, inventory);
    }
}
