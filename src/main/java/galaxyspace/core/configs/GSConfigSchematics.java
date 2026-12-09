package galaxyspace.core.configs;

import static net.minecraftforge.common.config.Configuration.CATEGORY_GENERAL;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.Level;

import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.common.Loader;
import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

public class GSConfigSchematics
{
    private static final int DEFAULT_SCHEMATIC_CONE_ID = 18;
    private static final int PREVIOUS_DEFAULT_SCHEMATIC_CONE_ID = 11;
    private static final String AMUN_RA_MOD_ID = "GalacticraftAmunRa";

    public static boolean loaded;

    static Configuration config;

    public GSConfigSchematics(File file)
    {
        if (!GSConfigSchematics.loaded)
        {
        	GSConfigSchematics.config = new Configuration(file);
        	GSConfigSchematics.syncConfig(true);
        }
    }

    // DIMENSIONS

    public static int idSchematicCone = DEFAULT_SCHEMATIC_CONE_ID;
    public static int idSchematicBody = 12; 
    public static int idSchematicEngine = 13; 
    public static int idSchematicBooster = 14; 
    public static int idSchematicFins = 15; 
    public static int idSchematicOxTank = 16;
    public static int idSchematicPortableNuclear = 17;
    
    public static void syncConfig(boolean load)
    {
        List<String> propOrder = new ArrayList<String>();

        try
        {
            Property prop;

            if (!config.isChild)
            {
                if (load)
                {
                    config.load();
                }
            }
            
            prop = config.get(Constants.CONFIG_CATEGORY_SCHEMATIC, "idSchematicCone", DEFAULT_SCHEMATIC_CONE_ID);
            prop.comment = "Schematic ID for Cone (Rocket Detail), must be unique. Default 18 avoids Amun-Ra's default shuttle ID 11.";
            prop.setLanguageKey("gc.configgui.idSchematicCone");
            idSchematicCone = prop.getInt(DEFAULT_SCHEMATIC_CONE_ID);
            if (Loader.isModLoaded(AMUN_RA_MOD_ID) && idSchematicCone == PREVIOUS_DEFAULT_SCHEMATIC_CONE_ID)
            {
                // Migrate existing Galaxy Space configs that still use the old default,
                // so Amun-Ra's default shuttleSchematicsId does not need to be changed.
                idSchematicCone = DEFAULT_SCHEMATIC_CONE_ID;
                prop.set(idSchematicCone);
            }
            propOrder.add(prop.getName());
            
            prop = config.get(Constants.CONFIG_CATEGORY_SCHEMATIC, "idSchematicBody", 12);
            prop.comment = "Schematic ID for Body (Rocket Detail), must be unique.";
            prop.setLanguageKey("gc.configgui.idSchematicBody");
            idSchematicBody = prop.getInt(12);
            propOrder.add(prop.getName());
            
            prop = config.get(Constants.CONFIG_CATEGORY_SCHEMATIC, "idSchematicEngine", 13);
            prop.comment = "Schematic ID for Engine (Rocket Detail), must be unique.";
            prop.setLanguageKey("gc.configgui.idSchematicEngine");
            idSchematicEngine = prop.getInt(13);
            propOrder.add(prop.getName());
            
            prop = config.get(Constants.CONFIG_CATEGORY_SCHEMATIC, "idSchematicBooster", 14);
            prop.comment = "Schematic ID for Booster (Rocket Detail), must be unique.";
            prop.setLanguageKey("gc.configgui.idSchematicBooster");
            idSchematicBooster = prop.getInt(14);
            propOrder.add(prop.getName());
            
            prop = config.get(Constants.CONFIG_CATEGORY_SCHEMATIC, "idSchematicFins", 15);
            prop.comment = "Schematic ID for Fins (Rocket Detail), must be unique.";
            prop.setLanguageKey("gc.configgui.idSchematicFins");
            idSchematicFins = prop.getInt(15);
            propOrder.add(prop.getName());
            
            prop = config.get(Constants.CONFIG_CATEGORY_SCHEMATIC, "idSchematicOxTank", 16);
            prop.comment = "Schematic ID for Oxygen PPE Tank, must be unique.";
            prop.setLanguageKey("gc.configgui.idSchematicOxTank");
            idSchematicOxTank = prop.getInt(16);
            propOrder.add(prop.getName());
            
            prop = config.get(Constants.CONFIG_CATEGORY_SCHEMATIC, "idSchematicPortableNuclear", 17);
            prop.comment = "Schematic ID for Portable Nuclear Reactor, must be unique.";
            prop.setLanguageKey("gc.configgui.idSchematicPortableNuclear");
            idSchematicPortableNuclear = prop.getInt(17);
            propOrder.add(prop.getName());
            
            config.setCategoryPropertyOrder(CATEGORY_GENERAL, propOrder);

            if (config.hasChanged())
            {
                config.save();
            }
        }
        catch (final Exception e)
        {
            FMLLog.log(Level.ERROR, e, "GalaxySpace (Schematics) has a problem loading it's config");
        }
    }
}
