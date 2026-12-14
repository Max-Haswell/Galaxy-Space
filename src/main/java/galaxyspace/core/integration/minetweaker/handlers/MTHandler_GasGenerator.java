package galaxyspace.core.integration.minetweaker.handlers;

import static galaxyspace.core.integration.minetweaker.GSMinetweakerConfig.getFluidStack;

import galaxyspace.systems.SolarSystem.planets.overworld.tile.TileEntityGasGenerator;
import minetweaker.IUndoableAction;
import minetweaker.MineTweakerAPI;
import minetweaker.api.liquid.ILiquidStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenMethod;

@ZenClass("mods.galaxyspace.GasGenerator")
public class MTHandler_GasGenerator
{
    @ZenMethod
    public static void addFuel(ILiquidStack liquid, int burnTime, float energyModifier)
    {
        addFuel(liquid, burnTime, energyModifier, 1);
    }

    @ZenMethod
    public static void addFuel(ILiquidStack liquid, int burnTime, float energyModifier, int drainAmount)
    {
        Fluid fluid = getFluid(liquid);
        if (burnTime <= 0 || drainAmount <= 0 || Float.isNaN(energyModifier)
                || Float.isInfinite(energyModifier) || energyModifier <= 0.0F)
        {
            throw new IllegalArgumentException("Gas Generator fuel requires a positive burn time, energy modifier, and drain amount.");
        }

        MineTweakerAPI.apply(new Add(fluid, burnTime, energyModifier, drainAmount));
    }

    @ZenMethod
    public static void removeFuel(ILiquidStack liquid)
    {
        MineTweakerAPI.apply(new Remove(getFluid(liquid)));
    }

    private static Fluid getFluid(ILiquidStack liquid)
    {
        if (liquid == null)
        {
            throw new IllegalArgumentException("Gas Generator fuel fluid cannot be null.");
        }

        FluidStack fluidStack = getFluidStack(liquid);
        if (fluidStack == null || fluidStack.getFluid() == null || !fluidStack.getFluid().isGaseous())
        {
            throw new IllegalArgumentException("Gas Generator fuels must resolve to a registered gaseous fluid.");
        }

        return fluidStack.getFluid();
    }

    private static final class Add implements IUndoableAction
    {
        private final Fluid fluid;
        private final int burnTime;
        private final float energyModifier;
        private final int drainAmount;

        private Add(Fluid fluid, int burnTime, float energyModifier, int drainAmount)
        {
            this.fluid = fluid;
            this.burnTime = burnTime;
            this.energyModifier = energyModifier;
            this.drainAmount = drainAmount;
        }

        @Override
        public void apply()
        {
            TileEntityGasGenerator.registerNewFuel(this.fluid, this.burnTime, this.energyModifier, this.drainAmount);
        }

        @Override
        public boolean canUndo()
        {
            return false;
        }

        @Override
        public void undo()
        {
        }

        @Override
        public String describe()
        {
            return String.format("Adding Gas Generator fuel for %s", this.fluid.getName());
        }

        @Override
        public String describeUndo()
        {
            return String.format("Removing Gas Generator fuel for %s", this.fluid.getName());
        }

        @Override
        public Object getOverrideKey()
        {
            return null;
        }
    }

    private static final class Remove implements IUndoableAction
    {
        private final Fluid fluid;

        private Remove(Fluid fluid)
        {
            this.fluid = fluid;
        }

        @Override
        public void apply()
        {
            TileEntityGasGenerator.removeFuel(this.fluid);
        }

        @Override
        public boolean canUndo()
        {
            return false;
        }

        @Override
        public void undo()
        {
        }

        @Override
        public String describe()
        {
            return String.format("Removing Gas Generator fuel for %s", this.fluid.getName());
        }

        @Override
        public String describeUndo()
        {
            return String.format("Re-adding Gas Generator fuel for %s", this.fluid.getName());
        }

        @Override
        public Object getOverrideKey()
        {
            return null;
        }
    }
}
