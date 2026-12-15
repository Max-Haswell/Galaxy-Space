package galaxyspace.core.network.packet;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import cpw.mods.fml.client.FMLClientHandler;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import galaxyspace.GalaxySpace;
import galaxyspace.api.item.IModificationItem;
import galaxyspace.core.client.gui.screen.GSGuiCelestialSelection;
import galaxyspace.core.events.GSEventHandler;
import galaxyspace.core.prefab.items.modules.ItemModule;
import galaxyspace.core.util.GSCelestialTravelFuel;
import galaxyspace.core.util.GSUtils;
import galaxyspace.systems.SolarSystem.planets.overworld.inventory.ContainerGravitationModule;
import galaxyspace.systems.SolarSystem.planets.overworld.inventory.ContainerLiquidSeparator;
import galaxyspace.systems.SolarSystem.planets.overworld.inventory.ContainerModificationTable;
import galaxyspace.systems.SolarSystem.planets.overworld.items.armor.ItemSpaceArmors;
import galaxyspace.systems.SolarSystem.planets.overworld.tile.TileEntityGravitationModule;
import galaxyspace.systems.SolarSystem.planets.overworld.tile.TileEntityLiquidSeparator;
import galaxyspace.systems.SolarSystem.planets.overworld.tile.TileEntityModificationTable;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import micdoodle8.mods.galacticraft.api.galaxies.CelestialBody;
import micdoodle8.mods.galacticraft.api.galaxies.GalaxyRegistry;
import micdoodle8.mods.galacticraft.api.galaxies.Satellite;
import micdoodle8.mods.galacticraft.api.world.IGalacticraftWorldProvider;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStatsClient;
import micdoodle8.mods.galacticraft.core.network.IPacket;
import micdoodle8.mods.galacticraft.core.network.NetworkUtil;
import micdoodle8.mods.galacticraft.core.network.PacketSimple;
import micdoodle8.mods.galacticraft.core.network.PacketSimple.EnumSimplePacket;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.GCLog;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.WorldServer;
import net.minecraftforge.oredict.OreDictionary;

public class GSPacketSimple extends Packet implements IPacket
{
    public static enum GSEnumSimplePacket
    {
        // SERVER
        S_GRAVITY_DATA(Side.SERVER, BlockVec3.class, Integer.class, Float.class),
        S_REVERSE_SEPATATOR(Side.SERVER, BlockVec3.class),   
        S_ON_ADVANCED_GUI_CLICKED_INT(Side.SERVER, Integer.class, Integer.class, Integer.class, Integer.class, Integer.class),
        S_CHANGE_FLIGHT_STATE(Side.SERVER, Boolean.class),
        S_TELEPORT_ENTITY(Side.SERVER, String.class, Integer.class),
        S_UPDATE_NBT_ITEM_ON_GUI(Side.SERVER, BlockVec3.class, String.class),
        S_UPDATE_NBT_ITEM_IN_ARMOR(Side.SERVER, Integer.class, String.class),
        //CLIENT
        C_UPDATE_DIMENSION_LIST(Side.CLIENT, String.class, String.class, Integer[].class);  
        
        private Side targetSide;
        private Class<?>[] decodeAs;

        private GSEnumSimplePacket(Side targetSide, Class<?>... decodeAs)
        {
            this.targetSide = targetSide;
            this.decodeAs = decodeAs;
        }

        public Side getTargetSide()
        {
            return this.targetSide;
        }

        public Class<?>[] getDecodeClasses()
        {
            return this.decodeAs;
        }
    }

    private GSEnumSimplePacket type;
    private List<Object> data;
    static private String spamCheckString;

    public GSPacketSimple()
    {
    }

    public GSPacketSimple(GSEnumSimplePacket packetType, Object... data)
    {
        this(packetType, data == null ? null : Arrays.asList(data));
    }

    public GSPacketSimple(GSEnumSimplePacket packetType, List<Object> data)
    {
        if (packetType == null)
        {
            throw new IllegalArgumentException("Packet type must not be null");
        }
        if (data == null)
        {
            throw new IllegalArgumentException("Packet data must not be null for " + packetType);
        }

        Class<?>[] decodeClasses = packetType.getDecodeClasses();
        if (decodeClasses.length != data.size())
        {
            throw new IllegalArgumentException("Packet " + packetType + " expects " + decodeClasses.length
                    + " values, got " + data.size());
        }
        for (int i = 0; i < decodeClasses.length; i++)
        {
            Object value = data.get(i);
            if (value == null || !decodeClasses[i].isInstance(value))
            {
                throw new IllegalArgumentException("Packet " + packetType + " value " + i + " must be "
                        + decodeClasses[i].getSimpleName());
            }
        }

        this.type = packetType;
        this.data = new ArrayList<Object>(data);
    }

    @Override
    public void encodeInto(ChannelHandlerContext context, ByteBuf buffer)
    {
        if (this.type == null || this.data == null)
        {
            throw new IllegalStateException("Cannot encode an uninitialized Galaxy Space packet");
        }

        buffer.writeInt(this.type.ordinal());

        try
        {
            NetworkUtil.encodeData(buffer, this.data);
        }
        catch (IOException e)
        {
            throw new IllegalStateException("Unable to encode packet " + this.type, e);
        }
    }

    @Override
    public void decodeInto(ChannelHandlerContext context, ByteBuf buffer)
    {
        if (buffer == null || buffer.readableBytes() < 4)
        {
            throw new IllegalArgumentException("Galaxy Space packet is missing its type ordinal");
        }

        int ordinal = buffer.readInt();
        GSEnumSimplePacket[] packetTypes = GSEnumSimplePacket.values();
        if (ordinal < 0 || ordinal >= packetTypes.length)
        {
            throw new IllegalArgumentException("Invalid Galaxy Space packet type ordinal: " + ordinal);
        }
        this.type = packetTypes[ordinal];

        try
        {
            this.data = NetworkUtil.decodeData(this.type.getDecodeClasses(), buffer);
            this.validateDecodedData();
            if (buffer.isReadable())
            {
                throw new IllegalArgumentException("Unexpected trailing bytes in packet " + this.type);
            }
        }
        catch (Exception e)
        {
            this.data = null;
            throw new IllegalArgumentException("Unable to decode Galaxy Space packet " + this.type, e);
        }
    }

    private void validateDecodedData()
    {
        if (this.type == GSEnumSimplePacket.C_UPDATE_DIMENSION_LIST)
        {
            // NetworkUtil expands Integer[] values into separate list entries.
            if (this.data.size() != 4 || !(this.data.get(0) instanceof String)
                    || !(this.data.get(1) instanceof String) || !(this.data.get(2) instanceof Integer)
                    || !(this.data.get(3) instanceof Integer))
            {
                throw new IllegalArgumentException("Invalid dimension-list packet payload");
            }
            return;
        }

        Class<?>[] decodeClasses = this.type.getDecodeClasses();
        if (this.data.size() != decodeClasses.length)
        {
            throw new IllegalArgumentException("Packet " + this.type + " expects " + decodeClasses.length
                    + " decoded values, got " + this.data.size());
        }
        for (int i = 0; i < decodeClasses.length; i++)
        {
            if (!decodeClasses[i].isInstance(this.data.get(i)))
            {
                throw new IllegalArgumentException("Unexpected value type in packet " + this.type + " at " + i);
            }
        }
    }

    private static boolean isTileAtPosition(TileEntity tile, BlockVec3 pos, EntityPlayer player)
    {
        return tile != null && pos != null && player != null && tile.getWorldObj() == player.worldObj
                && tile.xCoord == pos.x && tile.yCoord == pos.y && tile.zCoord == pos.z;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void handleClientSide(EntityPlayer player)
    {
        EntityClientPlayerMP playerBaseClient = null;
        GCPlayerStatsClient stats = null;

        if (player instanceof EntityClientPlayerMP)
        {
            playerBaseClient = (EntityClientPlayerMP) player;
            stats = GCPlayerStatsClient.get(playerBaseClient);
        }
        /*else
        {/*
            if (type != EnumSimplePacket.C_UPDATE_SPACESTATION_LIST && type != EnumSimplePacket.C_UPDATE_PLANETS_LIST && type != EnumSimplePacket.C_UPDATE_CONFIGS)
            {
                return;
            }
        }*/
        switch (this.type)
        {
        case C_UPDATE_DIMENSION_LIST:
            if (String.valueOf(this.data.get(0)).equals(FMLClientHandler.instance().getClient().thePlayer.getGameProfile().getName()))
            {            	
                String dimensionList = (String) this.data.get(1);
                if (ConfigManagerCore.enableDebug)
                {
                    if (!dimensionList.equals(this.spamCheckString))
                    {
                        GCLog.info("DEBUG info: " + dimensionList);
                        this.spamCheckString = new String(dimensionList);
                    }
                }
                final String[] destinations = dimensionList.split("\\?");
                List<CelestialBody> possibleCelestialBodies = Lists.newArrayList();
                Map<Integer, Map<String, GSGuiCelestialSelection.StationDataGUI>> spaceStationData = Maps.newHashMap();
//              Map<String, String> spaceStationNames = Maps.newHashMap();
//             	Map<String, Integer> spaceStationIDs = Maps.newHashMap();
//              Map<String, Integer> spaceStationHomes = Maps.newHashMap();

                for (String str : destinations)
                {
                    CelestialBody celestialBody = WorldUtil.getReachableCelestialBodiesForName(str);

                    if (celestialBody == null && str.contains("$"))
                    {
                        String[] values = str.split("\\$");

                        int homePlanetID = Integer.parseInt(values[4]);

                        for (Satellite satellite : GalaxyRegistry.getRegisteredSatellites().values())
                        {
                            if (satellite.getParentPlanet().getDimensionID() == homePlanetID)
                            {
                                celestialBody = satellite;
                                break;
                            }
                        }

                        if (!spaceStationData.containsKey(homePlanetID))
                        {
                            spaceStationData.put(homePlanetID, new HashMap<String, GSGuiCelestialSelection.StationDataGUI>());
                        }

                        spaceStationData.get(homePlanetID).put(values[1], new GSGuiCelestialSelection.StationDataGUI(values[2], Integer.parseInt(values[3])));

//                        spaceStationNames.put(values[1], values[2]);
//                        spaceStationIDs.put(values[1], Integer.parseInt(values[3]));
//                        spaceStationHomes.put(values[1], Integer.parseInt(values[4]));
                    }

                    if (celestialBody != null)
                    {
                        possibleCelestialBodies.add(celestialBody);
                    }
                }

                if (FMLClientHandler.instance().getClient().theWorld != null)
                {
                    if (!(FMLClientHandler.instance().getClient().currentScreen instanceof GSGuiCelestialSelection))
                    {            
                    	GalaxySpace.debug(this.data + "");
                    	Integer[] ints = new Integer[] {(Integer) this.data.get(2), (Integer) this.data.get(3)};
                        GSGuiCelestialSelection gui = new GSGuiCelestialSelection(false, possibleCelestialBodies, ints);
                        gui.spaceStationMap = spaceStationData;
//                      gui.spaceStationNames = spaceStationNames;
//                      gui.spaceStationIDs = spaceStationIDs;
                        FMLClientHandler.instance().getClient().displayGuiScreen(gui);
                    }
                    else
                    {
                        //((GSGuiCelestialSelection) FMLClientHandler.instance().getClient().currentScreen).currenttier = (Integer) this.data.get(1);
                        ((GSGuiCelestialSelection) FMLClientHandler.instance().getClient().currentScreen).spaceStationMap = spaceStationData;
//                    	((GSGuiCelestialSelection) FMLClientHandler.instance().getClient().currentScreen).spaceStationNames = spaceStationNames;
//                      ((GSGuiCelestialSelection) FMLClientHandler.instance().getClient().currentScreen).spaceStationIDs = spaceStationIDs;
                    }
                }
            }
            break;
        default:
            break;
        }
    }

    @Override
    public void handleServerSide(EntityPlayer player)
    {
        EntityPlayerMP playerBase = PlayerUtil.getPlayerBaseServerFromPlayer(player, false);

        if (playerBase == null)
        {
            return;
        }
        
        GCPlayerStats stats = GCPlayerStats.get(playerBase);

        switch (this.type)
        {
        case S_UPDATE_NBT_ITEM_ON_GUI:
        {
            BlockVec3 pos = (BlockVec3) this.data.get(0);
            String tag = (String) this.data.get(1);
            if (!(playerBase.openContainer instanceof ContainerModificationTable))
            {
                break;
            }

            ContainerModificationTable container = (ContainerModificationTable) playerBase.openContainer;
            TileEntityModificationTable table = container.getTileEntity();
            if (!isTileAtPosition(table, pos, playerBase) || !container.canInteractWith(playerBase))
            {
                break;
            }

            ItemStack stack = table.getStackInSlot(0);
            if (stack == null)
            {
                break;
            }
            if (!stack.hasTagCompound())
            {
                stack.setTagCompound(new NBTTagCompound());
            }

            ItemModule module = null;
            if (stack.getItem() instanceof IModificationItem)
            {
                for (ItemModule candidate : GSUtils.getListModule())
                {
                    if (candidate.getName().equals(tag))
                    {
                        module = candidate;
                        break;
                    }
                }
            }
            if (module == null)
            {
                break;
            }

            boolean canInstall = true;
            if (module.getForrbidenModules() != null)
            {
                for (ItemModule forbiddenModule : module.getForrbidenModules())
                {
                    if (stack.getTagCompound().hasKey(forbiddenModule.getName()))
                    {
                        canInstall = false;
                        break;
                    }
                }
            }

            if (!stack.getTagCompound().getBoolean(tag))
            {
                if (!GSUtils.isModuleCompatible(module, stack))
                {
                    break;
                }

                if (canInstall && stack.getTagCompound().getInteger(ItemSpaceArmors.mod_count) > 0)
                {
                    ItemStack[] ingredients = module.getItemsForModule();
                    if (ingredients == null)
                    {
                        break;
                    }

                    boolean consumed = playerBase.capabilities.isCreativeMode
                            || GSEventHandler.consumeItemStacksAtomically(playerBase, playerBase.inventory,
                                    ingredients);

                    if (consumed)
                    {
                        stack.getTagCompound().setBoolean(tag, true);
                        stack.getTagCompound().setInteger(ItemSpaceArmors.mod_count,
                                stack.getTagCompound().getInteger(ItemSpaceArmors.mod_count) - 1);
                        table.setInventorySlotContents(0, stack);
                        table.markDirty();
                        playerBase.worldObj.markBlockForUpdate(table.xCoord, table.yCoord, table.zCoord);
                    }
                }
            }
            else
            {
                if (!playerBase.capabilities.isCreativeMode)
                {
                    ItemStack[] ingredients = module.getItemsForModule();
                    if (ingredients != null)
                    {
                        for (ItemStack ingredient : ingredients)
                        {
                            if (ingredient == null || ingredient.stackSize <= 0)
                            {
                                continue;
                            }

                            ItemStack refund = ingredient.copy();
                            if (refund.getItemDamage() == OreDictionary.WILDCARD_VALUE)
                            {
                                refund.setItemDamage(refund.getMaxDamage());
                            }
                            playerBase.inventory.addItemStackToInventory(refund);
                            if (refund.stackSize > 0)
                            {
                                playerBase.dropPlayerItemWithRandomChoice(refund, false);
                            }
                        }
                    }
                    if (playerBase.openContainer != null)
                    {
                        playerBase.openContainer.detectAndSendChanges();
                    }
                }

                stack.getTagCompound().removeTag(tag);
                stack.getTagCompound().setInteger(ItemSpaceArmors.mod_count,
                        stack.getTagCompound().getInteger(ItemSpaceArmors.mod_count) + 1);
                table.setInventorySlotContents(0, stack);
                table.markDirty();
                playerBase.worldObj.markBlockForUpdate(table.xCoord, table.yCoord, table.zCoord);
            }
            break;
        }
        case S_UPDATE_NBT_ITEM_IN_ARMOR:
        {
            int armorSlot = (Integer) this.data.get(0);
            String tag = (String) this.data.get(1);
            ItemStack[] armorInventory = playerBase.inventory.armorInventory;
            if (armorSlot < 0 || armorSlot >= armorInventory.length || armorSlot >= ItemSpaceArmors.suit_buttons.length)
            {
                break;
            }

            String expectedTag = ItemSpaceArmors.suit_buttons[ItemSpaceArmors.suit_buttons.length - 1 - armorSlot];
            if (!expectedTag.equals(tag))
            {
                break;
            }

            ItemStack armor = armorInventory[armorSlot];
            if (armor != null && armor.getItem() instanceof ItemSpaceArmors)
            {
                if (!armor.hasTagCompound())
                {
                    armor.setTagCompound(new NBTTagCompound());
                }
                armor.getTagCompound().setBoolean(tag, !armor.getTagCompound().getBoolean(tag));
                playerBase.inventory.markDirty();
            }
            break;
        }
        case S_CHANGE_FLIGHT_STATE:
            GSEventHandler.enableFlight(player, (Boolean) this.data.get(0));
            break;
        case S_GRAVITY_DATA:
        {
            BlockVec3 pos = (BlockVec3) this.data.get(0);
            int radius = (Integer) this.data.get(1);
            float strength = (Float) this.data.get(2);
            if (radius < 1 || radius > 16 || Float.isNaN(strength) || Float.isInfinite(strength)
                    || strength < 0.0F || strength > 2.0F
                    || !(playerBase.openContainer instanceof ContainerGravitationModule))
            {
                break;
            }

            ContainerGravitationModule container = (ContainerGravitationModule) playerBase.openContainer;
            TileEntityGravitationModule gravitationModule = container.getTileEntity();
            if (!isTileAtPosition(gravitationModule, pos, playerBase) || !container.canInteractWith(playerBase))
            {
                break;
            }

            gravitationModule.setGravityRadius(radius);
            gravitationModule.setGravityStrength(strength);
            gravitationModule.markDirty();
            playerBase.worldObj.markBlockForUpdate(gravitationModule.xCoord, gravitationModule.yCoord,
                    gravitationModule.zCoord);
            break;
        }
        case S_REVERSE_SEPATATOR:
        {
            BlockVec3 pos = (BlockVec3) this.data.get(0);
            if (!(playerBase.openContainer instanceof ContainerLiquidSeparator))
            {
                break;
            }

            ContainerLiquidSeparator container = (ContainerLiquidSeparator) playerBase.openContainer;
            TileEntityLiquidSeparator separator = container.getTileEntity();
            if (!isTileAtPosition(separator, pos, playerBase) || !container.canInteractWith(playerBase))
            {
                break;
            }

            separator.setReverse(!separator.getReverse());
            separator.markDirty();
            playerBase.worldObj.markBlockForUpdate(separator.xCoord, separator.yCoord, separator.zCoord);
            break;
        }
        case S_ON_ADVANCED_GUI_CLICKED_INT:
        {
            int action = (Integer) this.data.get(0);
            if (action != 6 || !(playerBase.openContainer instanceof ContainerGravitationModule))
            {
                break;
            }

            BlockVec3 pos = new BlockVec3((Integer) this.data.get(1), (Integer) this.data.get(2),
                    (Integer) this.data.get(3));
            ContainerGravitationModule container = (ContainerGravitationModule) playerBase.openContainer;
            TileEntityGravitationModule gravitationModule = container.getTileEntity();
            if (!isTileAtPosition(gravitationModule, pos, playerBase) || !container.canInteractWith(playerBase))
            {
                break;
            }

            gravitationModule.setEffectsVisible((Integer) this.data.get(4) == 1);
            gravitationModule.markDirty();
            playerBase.worldObj.markBlockForUpdate(gravitationModule.xCoord, gravitationModule.yCoord,
                    gravitationModule.zCoord);
            break;
        }
        case S_TELEPORT_ENTITY:
        {
            if (!stats.usingPlanetSelectionGui)
            {
                break;
            }
            // Consume the one-time authorization before processing the request to prevent replay.
            stats.usingPlanetSelectionGui = false;
            String destinationName = (String) this.data.get(0);

            try
            {
                final WorldProvider provider = WorldUtil.getProviderForNameServer(destinationName);
                if (provider == null || !WorldUtil.getPossibleDimensionsForSpaceshipTier(stats.spaceshipTier, playerBase)
                        .contains(provider.dimensionId))
                {
                    GCLog.severe("Player " + playerBase.getGameProfile().getName()
                            + " requested an unavailable destination: " + destinationName);
                    break;
                }

                CelestialBody destination = provider instanceof IGalacticraftWorldProvider
                        ? ((IGalacticraftWorldProvider) provider).getCelestialBody()
                        : null;
                int remainingFuel = GSCelestialTravelFuel.calculateRemainingFuel(playerBase.worldObj.provider,
                        destination, stats.fuelLevel, stats.spaceshipTier);
                final Integer dim = provider.dimensionId;
                GCLog.info("Found matching world (" + dim.toString() + ") for name: " + destinationName);

                if (playerBase.worldObj instanceof WorldServer)
                {
                    final WorldServer world = (WorldServer) playerBase.worldObj;
                    WorldUtil.transferEntityToDimension(playerBase, dim, world);
                }

                stats.teleportCooldown = 10;
                stats.fuelLevel = remainingFuel;
                GalacticraftCore.packetPipeline.sendTo(new PacketSimple(EnumSimplePacket.C_CLOSE_GUI, new Object[] {}),
                        playerBase);
            }
            catch (final Exception e)
            {
                GCLog.severe("Error occurred when attempting to transfer entity to dimension: " + destinationName);
                e.printStackTrace();
            }
            break;
        }
        default:
            break;
        }
    }

	/*
     *
	 * BEGIN "net.minecraft.network.Packet" IMPLEMENTATION
	 * 
	 * This is for handling server->client packets before the player has joined the world
	 * 
	 */

    @Override
    public void readPacketData(PacketBuffer var1)
    {
        this.decodeInto(null, var1);
    }

    @Override
    public void writePacketData(PacketBuffer var1)
    {
        this.encodeInto(null, var1);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void processPacket(INetHandler var1)
    {
        if (FMLCommonHandler.instance().getEffectiveSide() == Side.CLIENT)
        {
            this.handleClientSide(FMLClientHandler.instance().getClientPlayerEntity());
        }
    }

	/*
	 * 
	 * END "net.minecraft.network.Packet" IMPLEMENTATION
	 * 
	 * This is for handling server->client packets before the player has joined the world
	 * 
	 */
}
