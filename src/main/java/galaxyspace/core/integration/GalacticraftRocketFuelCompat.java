package galaxyspace.core.integration;

import cpw.mods.fml.common.Loader;
import galaxyspace.systems.SolarSystem.planets.overworld.entities.EntityTier4Rocket;
import galaxyspace.systems.SolarSystem.planets.overworld.entities.EntityTier5Rocket;
import galaxyspace.systems.SolarSystem.planets.overworld.entities.EntityTier6Rocket;
import micdoodle8.mods.galacticraft.api.entity.IFuelable;
import micdoodle8.mods.galacticraft.api.recipe.RocketFuels;

/**
 * Compatibility support for Galacticraft versions whose Galaxy Space fuel
 * integration probes for rocket tiers that Galaxy Space does not implement.
 */
public final class GalacticraftRocketFuelCompat {
    private static final String GALAXY_SPACE_MOD_ID = "GalaxySpace";

    private static final String[] TIER_4_FUELS = {
            "fluid.rocketfuelmixa",
            "fluid.rocketfuelmixc",
            "fluid.rocketfuelmixd",
            "rocket_fuel"
    };

    private static final String[] TIER_5_AND_6_FUELS = {
            "fluid.rocketfuelmixa",
            "fluid.rocketfuelmixc",
            "rocket_fuel"
    };

    private GalacticraftRocketFuelCompat() {
    }

    /**
     * Lets all other Galacticraft mod-presence checks work normally, but tells
     * the legacy all-or-nothing Galaxy Space rocket branch to use this helper
     * instead of trying to reflectively load unsupported Tier 7 and 8 classes.
     */
    public static boolean isLoadedForLegacyRecipeManager(String modId) {
        return !GALAXY_SPACE_MOD_ID.equals(modId) && Loader.isModLoaded(modId);
    }

    /**
     * Registers the same supported fuels as Galacticraft's old integration,
     * using Galaxy Space's actual registered entity classes. The old package
     * aliases are also covered for integrations that instantiate them directly.
     */
    public static void registerSupportedRocketFuels() {
        registerTier4(EntityTier4Rocket.class,
                galaxyspace.core.entity.rocket.EntityTier4Rocket.class);
        registerTier5(EntityTier5Rocket.class,
                galaxyspace.core.entity.rocket.EntityTier5Rocket.class);
        registerTier6(EntityTier6Rocket.class,
                galaxyspace.core.entity.rocket.EntityTier6Rocket.class);
    }

    private static void registerTier4(Class<?>... rocketClasses) {
        registerFuels(rocketClasses, TIER_4_FUELS);
    }

    private static void registerTier5(Class<?>... rocketClasses) {
        registerFuels(rocketClasses, TIER_5_AND_6_FUELS);
    }

    private static void registerTier6(Class<?>... rocketClasses) {
        registerFuels(rocketClasses, TIER_5_AND_6_FUELS);
    }

    private static void registerFuels(Class<?>[] rocketClasses, String[] fuelNames) {
        for (Class<?> rocketClass : rocketClasses) {
            for (String fuelName : fuelNames) {
                addFuel(rocketClass, fuelName);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static void addFuel(Class<?> rocketClass, String fuelName) {
        RocketFuels.addFuel((Class<? extends IFuelable>) rocketClass, fuelName);
    }
}
