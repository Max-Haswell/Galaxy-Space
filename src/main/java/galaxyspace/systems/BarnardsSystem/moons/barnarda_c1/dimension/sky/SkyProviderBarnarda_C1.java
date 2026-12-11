package galaxyspace.systems.BarnardsSystem.moons.barnarda_c1.dimension.sky;

import org.lwjgl.opengl.GL11;

import galaxyspace.GalaxySpace;
import galaxyspace.core.client.render.sky.SkyProviderBase;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;

public class SkyProviderBarnarda_C1 extends SkyProviderBase {

    private static final ResourceLocation BARNARDA_A = new ResourceLocation(GalaxySpace.ASSET_PREFIX,
            "textures/gui/celestialbodies/barnards/barnarda_a.png");
    private static final ResourceLocation BARNARDA_C = new ResourceLocation(GalaxySpace.ASSET_PREFIX,
            "textures/gui/celestialbodies/barnards/barnarda_c.png");

    @Override
    protected void rendererSky(Tessellator tessellator, float sunSize, float ticks) {
        if (this.mc.theWorld.isRaining()) {
            return;
        }

        float light = 1.0F - this.mc.theWorld.getRainStrength(ticks);
        float orbit = this.getCelestialAngle(45000L);
        GL11.glPushMatrix();
        this.renderImage(BARNARDA_C, 0.0F, 0.0F, orbit, 15.5F, true, light);
        this.renderAtmo(tessellator, -90.0F, orbit, 15.2F,
                new Vector3(61.0F / 255.0F, 86.0F / 255.0F, 175.0F / 255.0F));
        GL11.glPopMatrix();
    }

    @Override
    protected int modeLight() {
        return 0;
    }

    @Override
    protected boolean enableBaseImages() {
        return true;
    }

    @Override
    protected float sunSize() {
        return 4.0F;
    }

    @Override
    protected ResourceLocation sunImage() {
        return BARNARDA_A;
    }

    @Override
    protected boolean enableStar() {
        return true;
    }

    @Override
    protected Vector3 colorSunAura() {
        return null;
    }

    @Override
    protected Vector3 getAtmosphereColor() {
        return new Vector3(161.0F / 255.0F, 146.0F / 255.0F, 175.0F / 255.0F);
    }
}
