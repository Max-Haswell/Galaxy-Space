package galaxyspace.core.util;

import micdoodle8.mods.galacticraft.api.galaxies.CelestialBody;
import micdoodle8.mods.galacticraft.api.galaxies.IChildBody;
import micdoodle8.mods.galacticraft.api.galaxies.Planet;
import micdoodle8.mods.galacticraft.api.world.IGalacticraftWorldProvider;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import net.minecraft.world.WorldProvider;

/**
 * Shared fuel calculation for the galaxy-selection screen and the server-side
 * teleport handler. The server must not trust the remaining-fuel value sent by
 * the client.
 */
public final class GSCelestialTravelFuel
{
    private static final double MOON_TRAVEL_FUEL_FACTOR = 1.2000000476837158D;

    private GSCelestialTravelFuel()
    {
    }

    public static int calculateRemainingFuel(WorldProvider sourceProvider, CelestialBody destination,
            int fuelLevel, int rocketTier)
    {
        if (destination instanceof Planet)
        {
            double distance = distanceToPlanet(sourceProvider, (Planet) destination);
            return applyFuelCost(fuelLevel, distance, rocketTier, 1.0D);
        }

        if (destination instanceof IChildBody)
        {
            double distance = distanceToChildBody(sourceProvider, destination);
            return applyFuelCost(fuelLevel, distance, rocketTier, MOON_TRAVEL_FUEL_FACTOR);
        }

        // Destinations without a planet/child-body model leave fuel unchanged;
        // the galaxy-selection calculation has no distance formula for them.
        return Math.max(0, fuelLevel);
    }

    private static double distanceToPlanet(WorldProvider sourceProvider, Planet destination)
    {
        CelestialBody sourceBody = getCelestialBody(sourceProvider);
        float sourceOrbit;
        double distance = 0.0D;

        if (sourceBody instanceof Planet)
        {
            sourceOrbit = sourceBody.getRelativeDistanceFromCenter().unScaledDistance;
            distance = orbitalDistance(sourceOrbit, destination.getRelativeDistanceFromCenter().unScaledDistance);
        }
        else if (sourceBody instanceof IChildBody)
        {
            Planet sourceParent = ((IChildBody) sourceBody).getParentPlanet();
            if (sourceParent == null)
            {
                return 0.0D;
            }
            sourceOrbit = sourceParent.getRelativeDistanceFromCenter().unScaledDistance;
            distance = orbitalDistance(sourceOrbit, destination.getRelativeDistanceFromCenter().unScaledDistance)
                    + sourceBody.getRelativeDistanceFromCenter().unScaledDistance / 100.0F;
        }
        else if (!isGalacticraftProvider(sourceProvider))
        {
            sourceOrbit = GalacticraftCore.planetOverworld.getRelativeDistanceFromCenter().unScaledDistance;
            distance = orbitalDistance(sourceOrbit, destination.getRelativeDistanceFromCenter().unScaledDistance);
        }

        return distance;
    }

    private static double distanceToChildBody(WorldProvider sourceProvider, CelestialBody destination)
    {
        IChildBody destinationChild = (IChildBody) destination;
        Planet destinationParent = destinationChild.getParentPlanet();
        if (destinationParent == null)
        {
            return 0.0D;
        }

        CelestialBody sourceBody = getCelestialBody(sourceProvider);
        float destinationOrbit = destinationParent.getRelativeDistanceFromCenter().unScaledDistance;
        float destinationDistance = destination.getRelativeDistanceFromCenter().unScaledDistance;
        float sourceOrbit;
        double distance = 0.0D;

        if (sourceBody instanceof Planet)
        {
            sourceOrbit = sourceBody.getRelativeDistanceFromCenter().unScaledDistance;
            distance = orbitalDistance(sourceOrbit, destinationOrbit) + destinationDistance / 100.0F;
        }
        else if (sourceBody instanceof IChildBody)
        {
            Planet sourceParent = ((IChildBody) sourceBody).getParentPlanet();
            if (sourceParent == null)
            {
                return 0.0D;
            }
            sourceOrbit = sourceParent.getRelativeDistanceFromCenter().unScaledDistance;
            distance = orbitalDistance(sourceOrbit, destinationOrbit) + destinationDistance / 100.0F;
        }
        else if (!isGalacticraftProvider(sourceProvider))
        {
            sourceOrbit = GalacticraftCore.planetOverworld.getRelativeDistanceFromCenter().unScaledDistance;
            distance = orbitalDistance(sourceOrbit, destinationOrbit) + destinationDistance / 100.0F;
        }

        return distance;
    }

    private static CelestialBody getCelestialBody(WorldProvider provider)
    {
        if (provider instanceof IGalacticraftWorldProvider)
        {
            return ((IGalacticraftWorldProvider) provider).getCelestialBody();
        }
        return null;
    }

    private static boolean isGalacticraftProvider(WorldProvider provider)
    {
        return provider instanceof IGalacticraftWorldProvider;
    }

    private static double orbitalDistance(float sourceOrbit, float destinationOrbit)
    {
        return Math.abs(Math.floor((sourceOrbit - destinationOrbit) * 100.0F)) / 100.0D;
    }

    private static int applyFuelCost(int fuelLevel, double distance, int rocketTier, double factor)
    {
        if (rocketTier <= 0)
        {
            return 0;
        }

        int remainingFuel = (int) Math.round((double) fuelLevel
                - (double) fuelLevel * (distance / (double) rocketTier) * factor);
        return remainingFuel > 0 ? remainingFuel : 0;
    }
}
