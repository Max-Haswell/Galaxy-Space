package galaxyspace.systems.SolarSystem.moons.enceladus.render.items;

import org.lwjgl.opengl.GL11;

import galaxyspace.GalaxySpace;
import galaxyspace.systems.SolarSystem.moons.enceladus.models.ModelCrystal;
import galaxyspace.systems.SolarSystem.moons.enceladus.render.EnceladusCrystalColor;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;

public class ItemRendererEnceladusCrystal implements IItemRenderer {
    private static final ModelCrystal MODEL = new ModelCrystal();
    private static final ResourceLocation TEXTURE = new ResourceLocation(
            GalaxySpace.ASSET_PREFIX, "textures/model/crystal.png");

    @Override
    public boolean handleRenderType(ItemStack stack, ItemRenderType type) {
        switch (type) {
            case ENTITY:
            case EQUIPPED:
            case EQUIPPED_FIRST_PERSON:
            case INVENTORY:
                return true;
            default:
                return false;
        }
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper) {
        return true;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
        GL11.glPushMatrix();

        switch (type) {
            case INVENTORY:
                GL11.glTranslatef(0.5F, 2.0F, 0.5F);
                GL11.glRotatef(180F, 0.0F, 0.0F, 1.0F);
                GL11.glRotatef(90F, 0.0F, 1.0F, 0.0F);
                GL11.glScalef(1.5F, 1.5F, 1.25F);
                break;
            case EQUIPPED:
                GL11.glTranslatef(0.5F, 2.5F, 0.5F);
                GL11.glRotatef(0F, 0.0F, 0.0F, 1.0F);
                GL11.glRotatef(0F, 0.0F, 1.0F, 0.0F);
                GL11.glRotatef(180F, 1.0F, 0.0F, 0.0F);
                GL11.glScalef(1.5F, 1.85F, 1.5F);
                break;
            case EQUIPPED_FIRST_PERSON:
                GL11.glTranslatef(1.5F, 2.5F, 0.5F);
                GL11.glRotatef(0F, 0.0F, 0.0F, 1.0F);
                GL11.glRotatef(0F, 0.0F, 1.0F, 0.0F);
                GL11.glRotatef(180F, 1.0F, 0.0F, 0.0F);
                GL11.glScalef(1.5F, 1.85F, 1.5F);
                break;
            case ENTITY:
                GL11.glTranslatef(0.0F, 1.0F, 0.0F);
                break;
            default:
                break;
        }

        int color = EnceladusCrystalColor.forItem(stack);
        float red = ((color >>> 16) & 0xFF) / 255.0F;
        float green = ((color >>> 8) & 0xFF) / 255.0F;
        float blue = (color & 0xFF) / 255.0F;
        GL11.glColor4f(red, green, blue, 1.0F);
        Minecraft.getMinecraft().renderEngine.bindTexture(TEXTURE);
        MODEL.render((Entity) null, 0.0F, 0.0F, -0.1F, 0.0F, 0.0F, 0.0625F);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPopMatrix();
    }
}
