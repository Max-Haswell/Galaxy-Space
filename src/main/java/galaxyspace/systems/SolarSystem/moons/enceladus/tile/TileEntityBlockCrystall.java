package galaxyspace.systems.SolarSystem.moons.enceladus.tile;

import org.lwjgl.opengl.GL11;

import galaxyspace.GalaxySpace;
import galaxyspace.systems.SolarSystem.moons.enceladus.models.ModelCrystal;
import galaxyspace.systems.SolarSystem.moons.enceladus.render.EnceladusCrystalColor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityBlockCrystall extends TileEntitySpecialRenderer {
    private static final ResourceLocation TEXTURE = new ResourceLocation(
            GalaxySpace.ASSET_PREFIX, "textures/model/crystal.png");

    private final ModelCrystal model = new ModelCrystal();

    @Override
    public void renderTileEntityAt(TileEntity te, double x, double y, double z, float scale) {
        int color = EnceladusCrystalColor.forWorld(te.xCoord, te.zCoord);
        float r = (color >>> 16) & 0xFF;
        float g = (color >>> 8) & 0xFF;
        float b = color & 0xFF;

        GL11.glPushMatrix();
        GL11.glTranslatef((float) x + 0.5F, (float) y + 1.8F, (float) z + 0.5F);
        GL11.glColor4f(r / 255.0F, g / 255.0F, b / 255.0F, 1.0F);
        Minecraft.getMinecraft().renderEngine.bindTexture(TEXTURE);
        GL11.glScalef(1.2F, 1.2F, 1.2F);

        switch (ForgeDirection.getOrientation(te.getWorldObj().getBlockMetadata(te.xCoord, te.yCoord, te.zCoord))) {
            case DOWN:
                GL11.glTranslatef(0.0F, -2.15F, 0.0F);
                GL11.glRotatef(0F, 0.0F, 0.0F, 1.0F);
                GL11.glTranslatef((float) (Math.pow(r * te.yCoord / 2.0F, Math.PI) % 0.40) - 0.2F,
                        (float) (Math.pow(g * te.yCoord / 2.0F, Math.PI) % 0.18),
                        (float) (Math.pow(b * te.yCoord / 2.0F, Math.PI) % 0.40) - 0.2F);
                break;
            case UP:
                GL11.glRotatef(180F, 0.0F, 0.0F, 1.0F);
                GL11.glTranslatef((float) (Math.pow(r * te.yCoord / 2.0F, Math.PI) % 0.40) - 0.2F,
                        (float) (Math.pow(g * te.yCoord / 2.0F, Math.PI) % 0.18),
                        (float) (Math.pow(b * te.yCoord / 2.0F, Math.PI) % 0.40) - 0.2F);
                break;
            case NORTH:
                GL11.glTranslatef(0F, -1.10F, -1.05F);
                GL11.glRotatef(90F, 1.0F, 0.0F, 0.0F);
                GL11.glTranslatef((float) (Math.pow(r * te.yCoord / 2.0F, Math.PI) % 0.40) - 0.2F,
                        (float) (Math.pow(g * te.yCoord / 2.0F, Math.PI) % 0.18),
                        (float) (Math.pow(b * te.yCoord / 2.0F, Math.PI) % 0.40) - 0.2F);
                break;
            case SOUTH:
                GL11.glTranslatef(0F, -1.10F, 1.05F);
                GL11.glRotatef(-90F, 1.0F, 0.0F, 0.0F);
                GL11.glTranslatef((float) (Math.pow(r * te.yCoord / 2.0F, Math.PI) % 0.40) - 0.2F,
                        (float) (Math.pow(g * te.yCoord / 2.0F, Math.PI) % 0.18),
                        (float) (Math.pow(b * te.yCoord / 2.0F, Math.PI) % 0.18) - 0.22F);
                break;
            case WEST:
                GL11.glTranslatef(-1.05F, -1.10F, 0F);
                GL11.glRotatef(-90F, 0.0F, 0.0F, 1F);
                GL11.glTranslatef((float) (Math.pow(r * te.yCoord / 2.0F, Math.PI) % 0.40) - 0.2F,
                        (float) (Math.pow(g * te.yCoord / 2.0F, Math.PI) % 0.18),
                        (float) (Math.pow(b * te.yCoord / 2.0F, Math.PI) % 0.40) - 0.2F);
                break;
            case EAST:
                GL11.glTranslatef(1.05F, -1.10F, 0F);
                GL11.glRotatef(90F, 0.0F, 0.0F, 1.0F);
                GL11.glTranslatef((float) (Math.pow(r * te.yCoord / 2.0F, Math.PI) % 0.40) - 0.2F,
                        (float) (Math.pow(g * te.yCoord / 2.0F, Math.PI) % 0.18),
                        (float) (Math.pow(b * te.yCoord / 2.0F, Math.PI) % 0.40) - 0.2F);
                break;
            default:
                break;
        }

        GL11.glRotatef((float) (Math.pow(r * te.yCoord / 2.0F, Math.PI) % 360), 0F, 1F, 0F);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_CULL_FACE);
        model.render(null, 0.0F, 0.0F, -0.1F, 0.0F, 0.0F, 0.0625F);
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPopMatrix();
    }
}
