package galaxyspace.core.integration;

import java.lang.reflect.Method;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameData;
import cpw.mods.fml.relauncher.Side;
import galaxyspace.GalaxySpace;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * Optional, reflection-only bridge to EventHelper. This keeps EventHelper out of
 * the client compile/runtime classpath while allowing the server distribution
 * to require it explicitly.
 */
public final class EventHelperCompat {

    private static final String MOD_ID = "EventHelper";
    private static final String EVENT_UTILS_CLASS = "com.gamerforea.eventhelper.util.EventUtils";
    private static final String SERVER_VARIANT_MARKER = "META-INF/galaxyspace-server.properties";

    private static volatile Method cantBreakMethod;
    private static volatile Method cantInteractMethod;
    private static volatile boolean failureLogged;

    private EventHelperCompat() {
    }

    /**
     * The server jar contains a marker resource and fails early if EventHelper
     * (with the expected API) is not available. The client jar has no marker.
     */
    public static void validateServerArtifact(Side side) {
        if (side != Side.SERVER || !isServerArtifact()) {
            return;
        }

        if (!Loader.isModLoaded(MOD_ID)) {
            throw new IllegalStateException(
                    "The Galaxy Space server jar requires EventHelper on the dedicated server. "
                            + "Install EventHelper v1.13.8 or a compatible release.");
        }

        try {
            getCantBreakMethod();
            getCantInteractMethod();
        } catch (Exception e) {
            throw new IllegalStateException(
                    "The Galaxy Space server jar requires an EventHelper version exposing "
                            + "EventUtils.cantBreak and EventUtils.cantInteract.", e);
        }
    }

    public static boolean isGalaxySpaceBlock(Block block) {
        if (block == null) {
            return false;
        }

        Object registryName = GameData.getBlockRegistry().getNameForObject(block);
        if (registryName == null) {
            return false;
        }

        String prefix = GalaxySpace.MODID + ":";
        String name = registryName.toString();
        return name.regionMatches(true, 0, prefix, 0, prefix.length());
    }

    /**
     * Returns true when a protection plugin cancels this additional pickaxe
     * break. EventHelper is only called from the logical server.
     */
    public static boolean cantBreak(EntityPlayer player, World world, int x, int y, int z) {
        if (player == null || world == null || world.isRemote || !Loader.isModLoaded(MOD_ID)) {
            return false;
        }

        try {
            return invokeBoolean(getCantBreakMethod(), player, x, y, z);
        } catch (Exception e) {
            logFailure("cantBreak", e);
            return true;
        }
    }

    /**
     * Returns true when a protection plugin denies right-click interaction with
     * a Galaxy Space block (including machine GUIs and inventories).
     */
    public static boolean cantInteract(EntityPlayer player, World world, ItemStack heldItem,
            int x, int y, int z, int face) {
        if (player == null || world == null || world.isRemote || !Loader.isModLoaded(MOD_ID)) {
            return false;
        }
        if (face < 0 || face > 5) {
            return false;
        }

        try {
            return invokeBoolean(getCantInteractMethod(), player, heldItem, x, y, z,
                    ForgeDirection.getOrientation(face));
        } catch (Exception e) {
            logFailure("cantInteract", e);
            return true;
        }
    }

    private static boolean isServerArtifact() {
        ClassLoader classLoader = EventHelperCompat.class.getClassLoader();
        return classLoader != null && classLoader.getResource(SERVER_VARIANT_MARKER) != null;
    }

    private static Method getCantBreakMethod() throws Exception {
        Method method = cantBreakMethod;
        if (method == null) {
            synchronized (EventHelperCompat.class) {
                method = cantBreakMethod;
                if (method == null) {
                    method = getEventUtilsClass().getMethod("cantBreak", EntityPlayer.class,
                            int.class, int.class, int.class);
                    cantBreakMethod = method;
                }
            }
        }
        return method;
    }

    private static Method getCantInteractMethod() throws Exception {
        Method method = cantInteractMethod;
        if (method == null) {
            synchronized (EventHelperCompat.class) {
                method = cantInteractMethod;
                if (method == null) {
                    method = getEventUtilsClass().getMethod("cantInteract", EntityPlayer.class,
                            ItemStack.class, int.class, int.class, int.class, ForgeDirection.class);
                    cantInteractMethod = method;
                }
            }
        }
        return method;
    }

    private static Class<?> getEventUtilsClass() throws ClassNotFoundException {
        return Class.forName(EVENT_UTILS_CLASS, true, EventHelperCompat.class.getClassLoader());
    }

    private static boolean invokeBoolean(Method method, Object... arguments) throws Exception {
        return Boolean.TRUE.equals(method.invoke(null, arguments));
    }

    private static void logFailure(String apiMethod, Exception exception) {
        if (failureLogged) {
            return;
        }
        synchronized (EventHelperCompat.class) {
            if (!failureLogged) {
                GalaxySpace.info("EventHelper " + apiMethod + " check failed; denying the action to "
                        + "avoid bypassing protection plugins: " + exception);
                failureLogged = true;
            }
        }
    }
}
