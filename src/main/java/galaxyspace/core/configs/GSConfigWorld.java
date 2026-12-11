package galaxyspace.core.configs;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.apache.logging.log4j.Level;

import cpw.mods.fml.common.FMLLog;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.GCLog;
import micdoodle8.mods.galacticraft.core.world.gen.WorldGenMinableMeta;
import net.minecraft.block.Block;
import net.minecraft.world.gen.feature.WorldGenerator;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

/**
 * World-generation options introduced in GalaxySpace 2.2.0.
 *
 * Settings already present in core.conf (enableOverworldGeneration and
 * enableOresGeneration) remain there for backwards compatibility. The legacy
 * other-mod ore list in core.conf is also intentionally separate from the
 * experimental oreGenSettings format below.
 */
public class GSConfigWorld {

    private static final String DEFAULT_OREGEN_SETTING = "-31:minecraft:ice:0:minecraft:ice:0:1:1:0:100";

    private static Configuration config;
    private static String[] parsedSettingsSource;
    private static List<OreGenSetting> parsedSettings;

    public static boolean enableMarsNewOres = true;
    public static boolean enableNatureGasGen = true;
    public static String[] OREGEN_SETTINGS = new String[] { DEFAULT_OREGEN_SETTING };

    public GSConfigWorld(File file) {
        config = new Configuration(file);
        syncConfig(true);
    }

    public static void syncConfig(boolean load) {
        if (config == null) {
            return;
        }

        List<String> propertyOrder = new ArrayList<String>();

        try {
            if (!config.isChild && load) {
                config.load();
            }

            Property prop = config.get(Constants.CONFIG_CATEGORY_WORLDGEN, "enableMarsNewOres", true);
            prop.comment = "Enable or disable the additional Mars ore generation (diamond, coal, gold, and more).";
            prop.setLanguageKey("gc.configgui.enableMarsNewOres").setRequiresMcRestart(true);
            enableMarsNewOres = prop.getBoolean(true);
            propertyOrder.add(prop.getName());

            prop = config.get(Constants.CONFIG_CATEGORY_WORLDGEN, "enableNatureGasGen", true);
            prop.comment = "Enable or disable natural gas deposits in the Overworld.";
            prop.setLanguageKey("gc.configgui.enableNatureGasGen").setRequiresMcRestart(true);
            enableNatureGasGen = prop.getBoolean(true);
            propertyOrder.add(prop.getName());

            prop = config.get(Constants.CONFIG_CATEGORY_WORLDGEN, "oreGenSettings", new String[] { DEFAULT_OREGEN_SETTING });
            prop.comment = "Experimental custom ore generation for Galacticraft dimensions (excluding the Overworld and Asteroids). "
                    + "Format: dimensionId:oreModId:oreBlock:oreMeta:replaceModId:replaceBlock:replaceMeta:veinSize:amountPerChunk:minY:maxY. "
                    + "Example: " + DEFAULT_OREGEN_SETTING;
            prop.setLanguageKey("gc.configgui.oreGenSettings").setRequiresMcRestart(true);
            OREGEN_SETTINGS = prop.getStringList();
            propertyOrder.add(prop.getName());

            config.setCategoryPropertyOrder(Constants.CONFIG_CATEGORY_WORLDGEN, propertyOrder);
            config.save();
            invalidateParsedSettings();
        } catch (Exception e) {
            FMLLog.log(Level.ERROR, e, "GalaxySpace (Core) has a problem loading its world-generation config");
        }
    }

    /**
     * Parse lazily because this config is loaded before GalaxySpace and other
     * mods have registered their blocks during pre-initialization.
     */
    public static synchronized List<OreGenSetting> getOreGenSettings() {
        String[] currentSettings = OREGEN_SETTINGS == null ? new String[0] : OREGEN_SETTINGS;
        if (parsedSettings == null || !Arrays.equals(parsedSettingsSource, currentSettings)) {
            List<OreGenSetting> settings = new ArrayList<OreGenSetting>();

            for (int i = 0; i < currentSettings.length; i++) {
                String line = currentSettings[i];
                if (line == null || line.trim().length() == 0) {
                    continue;
                }

                try {
                    settings.add(parseOreGenSetting(line.trim()));
                } catch (RuntimeException e) {
                    GCLog.severe("[config] Invalid GalaxySpace oreGenSettings entry " + (i + 1) + " ('" + line + "'): " + e.getMessage());
                }
            }

            parsedSettingsSource = currentSettings.clone();
            parsedSettings = Collections.unmodifiableList(settings);
        }

        return parsedSettings;
    }

    private static OreGenSetting parseOreGenSetting(String line) {
        String[] values = line.split(":", -1);
        if (values.length != 11) {
            throw new IllegalArgumentException("expected 11 colon-separated values");
        }

        int dimensionId = parseInt(values[0], "dimension ID");
        Block oreBlock = findBlock(values[1], values[2], "ore");
        int oreMeta = parseMetadata(values[3], "ore metadata");
        Block replaceBlock = findBlock(values[4], values[5], "replacement");
        int replaceMeta = parseMetadata(values[6], "replacement metadata");
        int veinSize = parseInt(values[7], "vein size");
        int amountPerChunk = parseInt(values[8], "amount per chunk");
        int minY = parseInt(values[9], "minimum Y");
        int maxY = parseInt(values[10], "maximum Y");

        if (veinSize < 1) {
            throw new IllegalArgumentException("vein size must be greater than zero");
        }
        if (amountPerChunk < 0) {
            throw new IllegalArgumentException("amount per chunk cannot be negative");
        }
        if (minY < 0 || maxY > 256 || minY >= maxY) {
            throw new IllegalArgumentException("Y range must satisfy 0 <= minY < maxY <= 256");
        }

        WorldGenerator generator = new WorldGenMinableMeta(oreBlock, veinSize, oreMeta, true, replaceBlock, replaceMeta);
        return new OreGenSetting(dimensionId, generator, amountPerChunk, minY, maxY);
    }

    private static Block findBlock(String modId, String blockName, String description) {
        String registryName = modId.trim() + ":" + blockName.trim();
        if (modId.trim().length() == 0 || blockName.trim().length() == 0) {
            throw new IllegalArgumentException(description + " block registry name is empty");
        }

        Block block = Block.getBlockFromName(registryName);
        if (block == null) {
            throw new IllegalArgumentException("unregistered " + description + " block '" + registryName + "'");
        }
        return block;
    }

    private static int parseMetadata(String value, String description) {
        int metadata = parseInt(value, description);
        if (metadata < 0 || metadata > 15) {
            throw new IllegalArgumentException(description + " must be between 0 and 15");
        }
        return metadata;
    }

    private static int parseInt(String value, String description) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(description + " must be an integer");
        }
    }

    private static synchronized void invalidateParsedSettings() {
        parsedSettingsSource = null;
        parsedSettings = null;
    }

    public static final class OreGenSetting {
        public final int dimensionId;
        public final WorldGenerator generator;
        public final int amountPerChunk;
        public final int minY;
        public final int maxY;

        private OreGenSetting(int dimensionId, WorldGenerator generator, int amountPerChunk, int minY, int maxY) {
            this.dimensionId = dimensionId;
            this.generator = generator;
            this.amountPerChunk = amountPerChunk;
            this.minY = minY;
            this.maxY = maxY;
        }
    }
}
