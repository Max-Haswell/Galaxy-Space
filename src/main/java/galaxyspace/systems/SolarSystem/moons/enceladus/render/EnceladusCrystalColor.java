package galaxyspace.systems.SolarSystem.moons.enceladus.render;

import java.io.IOException;

import galaxyspace.GalaxySpace;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/**
 * Supplies one blue-to-cyan palette for both the placed crystal and its item
 * model. The existing noise map still determines the shade at each position.
 */
public final class EnceladusCrystalColor {
    private static final int MAP_SIZE = 64;
    private static final ResourceLocation COLOR_MAP = new ResourceLocation(
            GalaxySpace.ASSET_PREFIX,
            "textures/blocks/solarsystem/enceladus/crystalNoiseTexture.png");

    private static volatile int[] colors;

    private EnceladusCrystalColor() {
    }

    public static int forWorld(int x, int z) {
        return colorAt(x, z);
    }

    public static int forItem(ItemStack stack) {
        int variant = stack == null ? 0 : stack.getItemDamage();
        int x = (variant * 17 + 13) & (MAP_SIZE - 1);
        int z = (variant * 29 + 37) & (MAP_SIZE - 1);
        return colorAt(x, z);
    }

    private static int colorAt(int x, int z) {
        int[] colorMap = getColors();
        int mapX = Math.floorMod(z, MAP_SIZE);
        int mapY = Math.floorMod(x, MAP_SIZE);
        return colorMap[mapY * MAP_SIZE + mapX];
    }

    private static int[] getColors() {
        int[] result = colors;
        if (result != null) {
            return result;
        }

        synchronized (EnceladusCrystalColor.class) {
            result = colors;
            if (result == null) {
                result = loadColors();
                colors = result;
            }
        }
        return result;
    }

    private static int[] loadColors() {
        try {
            int[] imageData = TextureUtil.readImageData(
                    Minecraft.getMinecraft().getResourceManager(), COLOR_MAP);
            if (imageData.length != MAP_SIZE * MAP_SIZE) {
                throw new IllegalStateException("Unexpected Enceladus crystal color-map size: " + imageData.length);
            }

            int[] paletteColors = new int[imageData.length];
            for (int i = 0; i < imageData.length; i++) {
                paletteColors[i] = toBlueCyan(imageData[i]);
            }
            return paletteColors;
        } catch (IOException | RuntimeException e) {
            System.err.println("[GalaxySpace] Could not read the Enceladus crystal color map; using a blue-cyan fallback.");
            int[] fallback = new int[MAP_SIZE * MAP_SIZE];
            for (int z = 0; z < MAP_SIZE; z++) {
                for (int x = 0; x < MAP_SIZE; x++) {
                    int noise = (x * 73 + z * 151 + x * z * 13) & 0xFF;
                    int red = noise;
                    int green = (noise * 3 + x * 19) & 0xFF;
                    int blue = (noise * 5 + z * 31) & 0xFF;
                    fallback[x * MAP_SIZE + z] = toBlueCyan((red << 16) | (green << 8) | blue);
                }
            }
            return fallback;
        }
    }

    /** Compress the source map's full rainbow hue range into blue and cyan. */
    private static int toBlueCyan(int sourceColor) {
        float red = ((sourceColor >>> 16) & 0xFF) / 255.0F;
        float green = ((sourceColor >>> 8) & 0xFF) / 255.0F;
        float blue = (sourceColor & 0xFF) / 255.0F;
        float max = Math.max(red, Math.max(green, blue));
        float min = Math.min(red, Math.min(green, blue));
        float delta = max - min;

        float hue;
        if (delta == 0.0F) {
            hue = 0.0F;
        } else if (max == red) {
            hue = 60.0F * (((green - blue) / delta) % 6.0F);
        } else if (max == green) {
            hue = 60.0F * (((blue - red) / delta) + 2.0F);
        } else {
            hue = 60.0F * (((red - green) / delta) + 4.0F);
        }
        if (hue < 0.0F) {
            hue += 360.0F;
        }

        float blueCyanHue = 185.0F + hue * (40.0F / 360.0F);
        float saturation = Math.max(0.55F, max == 0.0F ? 0.0F : delta / max);
        float value = 0.45F + max * 0.55F;
        return hsvToRgb(blueCyanHue, saturation, value);
    }

    private static int hsvToRgb(float hue, float saturation, float value) {
        float chroma = value * saturation;
        float hueSection = hue / 60.0F;
        float secondary = chroma * (1.0F - Math.abs(hueSection % 2.0F - 1.0F));
        float red;
        float green;
        float blue;

        if (hueSection < 1.0F) {
            red = chroma;
            green = secondary;
            blue = 0.0F;
        } else if (hueSection < 2.0F) {
            red = secondary;
            green = chroma;
            blue = 0.0F;
        } else if (hueSection < 3.0F) {
            red = 0.0F;
            green = chroma;
            blue = secondary;
        } else if (hueSection < 4.0F) {
            red = 0.0F;
            green = secondary;
            blue = chroma;
        } else if (hueSection < 5.0F) {
            red = secondary;
            green = 0.0F;
            blue = chroma;
        } else {
            red = chroma;
            green = 0.0F;
            blue = secondary;
        }

        float match = value - chroma;
        int redByte = Math.round((red + match) * 255.0F);
        int greenByte = Math.round((green + match) * 255.0F);
        int blueByte = Math.round((blue + match) * 255.0F);
        return (redByte << 16) | (greenByte << 8) | blueByte;
    }
}
