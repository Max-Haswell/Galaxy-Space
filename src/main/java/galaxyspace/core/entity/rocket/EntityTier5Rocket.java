package galaxyspace.core.entity.rocket;

import micdoodle8.mods.galacticraft.api.entity.IRocketType.EnumRocketType;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/**
 * Compatibility alias for integrations that still look up the former
 * Galaxy Space rocket package. Registered entities continue to use the
 * implementation in systems.SolarSystem.planets.overworld.entities.
 */
public class EntityTier5Rocket extends galaxyspace.systems.SolarSystem.planets.overworld.entities.EntityTier5Rocket {

    public EntityTier5Rocket(World world) {
        super(world);
    }

    public EntityTier5Rocket(World world, double x, double y, double z, EnumRocketType rocketType) {
        super(world, x, y, z, rocketType);
    }

    public EntityTier5Rocket(World world, double x, double y, double z, boolean reversed, EnumRocketType rocketType, ItemStack[] inventory) {
        super(world, x, y, z, reversed, rocketType, inventory);
    }
}
