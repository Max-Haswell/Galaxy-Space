package galaxyspace.core.hooks;

import java.util.Random;

import galaxyspace.GalaxySpace;
import galaxyspace.core.configs.GSConfigCore;
import galaxyspace.core.events.SetBlockEvent;
import galaxyspace.core.hooklib.asm.Hook;
import galaxyspace.core.hooklib.asm.ReturnCondition;
import galaxyspace.core.registers.fluids.GSFluids;
import galaxyspace.core.registers.items.GSItems;
import galaxyspace.core.util.GSDungeonLoot;
import micdoodle8.mods.galacticraft.api.entity.IDockable;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntityAutoRocket;
import micdoodle8.mods.galacticraft.api.tile.IFuelDock;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.items.GCItems;
import micdoodle8.mods.galacticraft.core.util.FluidUtil;
import micdoodle8.mods.galacticraft.planets.asteroids.dimension.WorldProviderAsteroids;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntityCreeperBoss;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityLaunchController;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.IFluidContainerItem;

public class GSHooksManager {

	//Регистрируем эвент установки блока.
	@Hook(returnCondition = ReturnCondition.ON_TRUE, booleanReturnConstant = false) 
    public static boolean setBlock(World world, int x, int y, int z, Block block, int meta, int flags) { 
    	return MinecraftForge.EVENT_BUS.post(new SetBlockEvent(world, x, y, z, block, meta, flags)); 
    }
	
	@Hook(returnCondition = ReturnCondition.ALWAYS, booleanReturnConstant = false) 
	public static void tryFillContainerFuel(FluidUtil util, FluidTank tank, ItemStack[] inventory, int slot)
	{
		if (FluidUtil.isValidContainer(inventory[slot]))
		{
			FluidStack liquid = tank.getFluid();

			if (liquid != null && liquid.amount > 0)
			{
				String liquidname = liquid.getFluid().getName();

				//Test for the GC fuels (though anything similarly named would also pass here)
				if (liquidname.startsWith("fuel"))
				{
					//Make sure it is the current GC fuel
					if (!liquidname.equals(GalacticraftCore.fluidFuel.getName()))
						liquid = new FluidStack(GalacticraftCore.fluidFuel, liquid.amount);
					
					//But match any existing fuel fluid in the container
					ItemStack stack = inventory[slot];
					//(No null check necessary here: it cannot be a null ItemStack thanks to the .isValidContainer() check above
					if (stack.getItem() instanceof IFluidContainerItem)
					{
						FluidStack existingFluid = ((IFluidContainerItem)stack.getItem()).getFluid(stack); 
						if (existingFluid != null && !existingFluid.getFluid().getName().equals(GalacticraftCore.fluidFuel.getName()))
							liquid = new FluidStack(existingFluid, liquid.amount);
					}
					
					FluidUtil.tryFillContainer(tank, liquid, inventory, slot, GCItems.fuelCanister);
				}
				
				if (liquidname.startsWith("heliumhydrogen"))
				{
					//Make sure it is the current GC fuel
					if (!liquidname.equals(GSFluids.HeliumHydrogen.getName()))
						liquid = new FluidStack(GSFluids.HeliumHydrogen, liquid.amount);
					
					//But match any existing fuel fluid in the container
					ItemStack stack = inventory[slot];
					//(No null check necessary here: it cannot be a null ItemStack thanks to the .isValidContainer() check above
					if (stack.getItem() instanceof IFluidContainerItem)
					{
						FluidStack existingFluid = ((IFluidContainerItem)stack.getItem()).getFluid(stack); 
						if (existingFluid != null && !existingFluid.getFluid().getName().equals(GSFluids.HeliumHydrogen.getName()))
							liquid = new FluidStack(existingFluid, liquid.amount);
					}
					
					FluidUtil.tryFillContainer(tank, liquid, inventory, slot, GSItems.HeliumHydrogenCanister);
				}
			}
		}
	}

    @Hook(returnCondition = ReturnCondition.ALWAYS)
    public static ItemStack getGuaranteedLoot(EntityCreeperBoss creeper, Random rand)
    {
        // Galacticraft's tier-2 loot list is mutable and can be cleared by configs or other mods.
        // In that case, leave the guaranteed-loot slot empty rather than crashing the boss death.
        return GSDungeonLoot.getRandomLoot(2, rand);
    }

    @Hook(returnCondition = ReturnCondition.ALWAYS)
    public static float getGravity(WorldProviderAsteroids provider)
    {
        return GSConfigCore.enableZeroGravityOnAsteroids ? 0.0058F : 0.072F;
    }

    // Treat any Galacticraft fuel dock as a valid launch-controller pad. This
    // keeps vanilla landing pads working while allowing GalaxySpace's advanced pad.
    @Hook(returnCondition = ReturnCondition.ALWAYS)
    public static boolean canAttachToLandingPad(TileEntityLaunchController controller, IBlockAccess world,
            int x, int y, int z)
    {
        TileEntity pad = world.getTileEntity(x, y, z);
        return pad instanceof IFuelDock;
    }

    // The stock controller only updates rockets attached to TileEntityLandingPad.
    // IFuelDock is the shared API contract and also covers the advanced pad.
    @Hook(returnCondition = ReturnCondition.ALWAYS)
    public static void updateRocketOnDockSettings(TileEntityLaunchController controller)
    {
        if (controller.attachedDock instanceof IFuelDock) {
            IFuelDock pad = (IFuelDock)controller.attachedDock;
            IDockable rocket = pad.getDockedEntity();
            if (rocket instanceof EntityAutoRocket) {
                ((EntityAutoRocket)rocket).updateControllerSettings(pad);
            }
        }
    }
}
