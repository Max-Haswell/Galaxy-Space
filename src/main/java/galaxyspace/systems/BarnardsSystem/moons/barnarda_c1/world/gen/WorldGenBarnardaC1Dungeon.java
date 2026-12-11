package galaxyspace.systems.BarnardsSystem.moons.barnarda_c1.world.gen;

import java.util.Random;

import cpw.mods.fml.common.IWorldGenerator;
import galaxyspace.core.configs.GSConfigCore;
import micdoodle8.mods.galacticraft.api.prefab.world.gen.MapGenBaseMeta;
import micdoodle8.mods.galacticraft.core.blocks.GCBlocks;
import micdoodle8.mods.galacticraft.core.world.gen.dungeon.DungeonRoom;
import micdoodle8.mods.galacticraft.core.world.gen.dungeon.MapGenDungeon;
import micdoodle8.mods.galacticraft.core.world.gen.dungeon.RoomBossMoon;
import micdoodle8.mods.galacticraft.core.world.gen.dungeon.RoomChestsMoon;
import micdoodle8.mods.galacticraft.core.world.gen.dungeon.RoomEmptyMoon;
import micdoodle8.mods.galacticraft.core.world.gen.dungeon.RoomSpawnerMoon;
import micdoodle8.mods.galacticraft.core.world.gen.dungeon.RoomTreasureMoon;
import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class WorldGenBarnardaC1Dungeon extends MapGenBaseMeta implements IWorldGenerator {

    private final MapGenDungeon dungeonGenerator;

    public WorldGenBarnardaC1Dungeon() {
        this.range = 0;
        this.dungeonGenerator = new MapGenDungeon(GCBlocks.blockMoon, 14, 8, 16, 3);
        this.dungeonGenerator.otherRooms.add(new RoomEmptyMoon(null, 0, 0, 0, ForgeDirection.UNKNOWN));
        this.dungeonGenerator.otherRooms.add(new RoomSpawnerMoon(null, 0, 0, 0, ForgeDirection.UNKNOWN));
        this.dungeonGenerator.otherRooms.add(new RoomSpawnerMoon(null, 0, 0, 0, ForgeDirection.UNKNOWN));
        this.dungeonGenerator.otherRooms.add(new RoomSpawnerMoon(null, 0, 0, 0, ForgeDirection.UNKNOWN));
        this.dungeonGenerator.otherRooms.add(new RoomSpawnerMoon(null, 0, 0, 0, ForgeDirection.UNKNOWN));
        this.dungeonGenerator.otherRooms.add(new RoomSpawnerMoon(null, 0, 0, 0, ForgeDirection.UNKNOWN));
        this.dungeonGenerator.otherRooms.add(new RoomSpawnerMoon(null, 0, 0, 0, ForgeDirection.UNKNOWN));
        this.dungeonGenerator.otherRooms.add(new RoomSpawnerMoon(null, 0, 0, 0, ForgeDirection.UNKNOWN));
        this.dungeonGenerator.otherRooms.add(new RoomSpawnerMoon(null, 0, 0, 0, ForgeDirection.UNKNOWN));
        this.dungeonGenerator.otherRooms.add(new RoomChestsMoon(null, 0, 0, 0, ForgeDirection.UNKNOWN));
        this.dungeonGenerator.bossRooms.add(new RoomBossMoon(null, 0, 0, 0, ForgeDirection.UNKNOWN));
        this.dungeonGenerator.treasureRooms.add(new RoomTreasureMoon(null, 0, 0, 0, ForgeDirection.UNKNOWN));
    }

    @Override
    protected void recursiveGenerate(World world, int sourceChunkX, int sourceChunkZ,
                                     int targetChunkX, int targetChunkZ, Block[] blocks, byte[] metadata) {
        if (GSConfigCore.enableDungeonsGeneration) {
            this.dungeonGenerator.generateUsingArrays(world, world.getSeed(), targetChunkX * 16, 30,
                    targetChunkZ * 16, targetChunkX, targetChunkZ, blocks, metadata);
        }
    }

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         net.minecraft.world.chunk.IChunkProvider chunkGenerator,
                         net.minecraft.world.chunk.IChunkProvider chunkProvider) {
        if (GSConfigCore.enableDungeonsGeneration) {
            this.dungeonGenerator.handleTileEntities(random);
        }
    }
}
