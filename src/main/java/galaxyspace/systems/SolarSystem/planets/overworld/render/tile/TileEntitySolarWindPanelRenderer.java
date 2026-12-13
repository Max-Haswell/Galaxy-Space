package galaxyspace.systems.SolarSystem.planets.overworld.render.tile;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import galaxyspace.GalaxySpace;
import galaxyspace.systems.SolarSystem.planets.overworld.models.ModelSolarWindPanel;
import galaxyspace.systems.SolarSystem.planets.overworld.tile.TileEntitySolarWind;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;

public class TileEntitySolarWindPanelRenderer extends TileEntitySpecialRenderer
{
    private static final ResourceLocation solarPanelTexture = new ResourceLocation(GalaxySpace.ASSET_PREFIX, "textures/model/solarWindPanelBasic.png");
    public ModelSolarWindPanel modelw = new ModelSolarWindPanel();

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks)
    {
        if (!(tile instanceof TileEntitySolarWind))
        {
            return;
        }

        TileEntitySolarWind panel = (TileEntitySolarWind) tile;
        if (panel.getWorldObj() == null)
        {
            return;
        }

        // This TESR changes texture, color, and enable state; restore all three
        // so subsequent tile renderers do not inherit the solar panel state.
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_TEXTURE_BIT | GL11.GL_CURRENT_BIT);
        GL11.glPushMatrix();
        try
        {
            this.bindTexture(solarPanelTexture);
            GL11.glEnable(GL12.GL_RESCALE_NORMAL);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glTranslatef((float) x, (float) y, (float) z);

            GL11.glTranslatef(0.5F, 1.0F, 0.5F);
            this.modelw.renderPole();
            GL11.glTranslatef(0.0F, 1.5F, 0.0F);

            GL11.glRotatef(-180.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);

            float celestialAngle = (panel.getWorldObj().getCelestialAngle(1.0F) - 0.784690560F) * 360.0F;
            float celestialAngle2 = panel.getWorldObj().getCelestialAngle(1.0F) * 360.0F;
            GL11.glRotatef(panel.currentAngle - (celestialAngle - celestialAngle2), 1.0F, 0.0F, 0.0F);

            this.modelw.renderPanel();
        }
        finally
        {
            GL11.glPopMatrix();
            GL11.glPopAttrib();
        }
    }
}
