package galaxyspace.systems.SolarSystem.planets.overworld.blocks.mashines;

import galaxyspace.systems.SolarSystem.planets.overworld.tile.TileEntityWindTurbine;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** Higher-output tier of the existing legacy wind-turbine multiblock. */
public class BlockAdvancedWindGenerator extends BlockWindTurbine
{
    public BlockAdvancedWindGenerator()
    {
        super("AdvancedWindGenerator");
    }

    @Override
    public TileEntity createTileEntity(World world, int metadata)
    {
        return new TileEntityWindTurbine(2);
    }

    @Override
    public String getShiftDescription(int metadata)
    {
        return GCCoreUtil.translate("tile.AdvancedWindGenerator.desc");
    }
}
