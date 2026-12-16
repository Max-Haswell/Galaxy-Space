package galaxyspace.systems.BarnardsSystem.moons.barnarda_c1.dimension;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import galaxyspace.api.dimension.IPlanetFog;
import galaxyspace.api.dimension.IProviderFreeze;
import galaxyspace.core.util.GSUtils;
import galaxyspace.core.world.worldengine.WE_Biome;
import galaxyspace.core.world.worldengine.WE_ChunkProvider;
import galaxyspace.core.world.worldengine.WE_WorldProvider;
import galaxyspace.core.world.worldengine.biomes.WE_BaseBiome;
import galaxyspace.core.world.worldengine.standardcustomgen.WE_BiomeLayer;
import galaxyspace.core.world.worldengine.standardcustomgen.WE_CaveGen;
import galaxyspace.core.world.worldengine.standardcustomgen.WE_LakeGen;
import galaxyspace.core.world.worldengine.standardcustomgen.WE_RavineGen;
import galaxyspace.core.world.worldengine.standardcustomgen.WE_TerrainGenerator;
import galaxyspace.systems.BarnardsSystem.BarnardsSystemBodies;
import galaxyspace.systems.BarnardsSystem.core.registers.blocks.BRBlocks;
import galaxyspace.systems.BarnardsSystem.moons.barnarda_c1.blocks.Barnarda_C1_Blocks;
import galaxyspace.systems.BarnardsSystem.moons.barnarda_c1.dimension.sky.SkyProviderBarnarda_C1;
import galaxyspace.systems.BarnardsSystem.moons.barnarda_c1.world.gen.WorldGenBarnardaC1BiomeDecoration;
import galaxyspace.systems.BarnardsSystem.moons.barnarda_c1.world.gen.WorldGenBarnardaC1Dungeon;
import galaxyspace.systems.BarnardsSystem.moons.barnarda_c1.world.gen.WorldGenBarnardaC1Ores;
import galaxyspace.systems.BarnardsSystem.planets.barnardaC.dimension.WorldChunkManagerBarnardaC;
import micdoodle8.mods.galacticraft.api.galaxies.CelestialBody;
import micdoodle8.mods.galacticraft.api.prefab.world.gen.BiomeDecoratorSpace;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.client.CloudRenderer;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.biome.WorldChunkManager;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraftforge.client.IRenderHandler;

/** Enables the legacy hard-mode freeze rules for Barnarda C1's cold environment. */
public class WorldProviderBarnardaC1_WE extends WE_WorldProvider implements IProviderFreeze, IPlanetFog {

    private final WorldGenBarnardaC1Dungeon dungeonGenerator = new WorldGenBarnardaC1Dungeon();

    @Override
    public CelestialBody getCelestialBody() {
        return BarnardsSystemBodies.barnardaC1;
    }

    @Override
    public Class<? extends IChunkProvider> getChunkProviderClass() {
        return WE_ChunkProvider.class;
    }

    @Override
    public Class<? extends WorldChunkManager> getWorldChunkManagerClass() {
        return WorldChunkManagerBarnardaC.class;
    }

    @Override
    public double getHorizon() {
        return 44.0D;
    }

    @Override
    public float getFallDamageModifier() {
        return 0.16F;
    }

    @Override
    public double getFuelUsageMultiplier() {
        return 0.8D;
    }

    @Override
    public double getMeteorFrequency() {
        return 0.9D;
    }

    @Override
    public float getSoundVolReductionAmount() {
        return Float.MIN_VALUE;
    }

    @Override
    public boolean canRainOrSnow() {
        return true;
    }

    @Override
    public boolean canBlockFreeze(int x, int y, int z, boolean byWater) {
        return false;
    }

    @Override
    public boolean isSkyColored() {
        return true;
    }

    @Override
    public boolean hasSunset() {
        return true;
    }

    @Override
    public boolean shouldForceRespawn() {
        return !ConfigManagerCore.forceOverworldRespawn;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public float getCloudHeight() {
        return 180.0F;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public Vector3 getFogColor() {
        float brightness = 1.0F - this.getStarBrightness(1.0F);
        return new Vector3(160.0F / 255.0F * brightness,
                167.0F / 255.0F * brightness,
                190.0F / 255.0F * brightness);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public Vector3 getSkyColor() {
        float brightness = 0.5F - this.getStarBrightness(1.0F);
        if (this.worldObj.isRaining()) {
            brightness = 1.0F;
            return new Vector3(47.0F / 255.0F * brightness,
                    47.0F / 255.0F * brightness,
                    47.0F / 255.0F * brightness);
        }
        return new Vector3(161.0F / 255.0F * brightness,
                146.0F / 255.0F * brightness,
                175.0F / 255.0F * brightness);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public float getStarBrightness(float partialTicks) {
        float angle = this.worldObj.getCelestialAngle(partialTicks);
        float brightness = 1.0F - (MathHelper.cos(angle * (float) Math.PI * 2.0F) * 2.0F + 0.25F);
        if (brightness < 0.0F) {
            brightness = 0.0F;
        } else if (brightness > 1.0F) {
            brightness = 1.0F;
        }
        return brightness * brightness * 0.5F;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public float getSunBrightness(float partialTicks) {
        float angle = this.worldObj.getCelestialAngle(partialTicks);
        float brightness = 1.0F - (MathHelper.cos(angle * (float) Math.PI * 2.0F) * 2.0F + 0.2F);
        if (brightness < 0.0F) {
            brightness = 0.0F;
        } else if (brightness > 1.0F) {
            brightness = 1.0F;
        }
        brightness = 1.0F - brightness;
        brightness *= 1.0F - this.worldObj.getRainStrength(partialTicks) * 5.0F / 16.0F;
        brightness *= 1.0F - this.worldObj.getWeightedThunderStrength(partialTicks) * 5.0F / 16.0F;
        return brightness * 0.8F + 0.2F;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IRenderHandler getCloudRenderer() {
        if (super.getCloudRenderer() == null) {
            this.setCloudRenderer(new CloudRenderer());
        }
        return super.getCloudRenderer();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IRenderHandler getSkyRenderer() {
        if (super.getSkyRenderer() == null) {
            this.setSkyRenderer(new SkyProviderBarnarda_C1());
        }
        return super.getSkyRenderer();
    }

    @Override
    public BiomeDecoratorSpace getDecorator() {
        return new BiomeDecoratorBarnardaC1();
    }

    @Override
    public void genSettings(WE_ChunkProvider cp) {
        cp.createChunkGen_List.clear();
        cp.createChunkGen_InXZ_List.clear();
        cp.createChunkGen_InXYZ_List.clear();
        cp.decorateChunkGen_List.clear();
        cp.worldGenerators.clear();
        cp.biomesList.clear();

        WE_Biome.setBiomeMap(cp, 1.2D, 4, 1200.0D, 1.0D);

        WE_TerrainGenerator terrain = new WE_TerrainGenerator();
        terrain.worldStoneBlock = BRBlocks.BarnardaC1Blocks;
        terrain.worldStoneBlockMeta = (byte) Barnarda_C1_Blocks.STONE;
        terrain.worldSeaGen = true;
        terrain.worldSeaGenBlock = Blocks.ice;
        terrain.worldSeaGenMaxY = 68;
        cp.createChunkGen_List.add(terrain);

        WE_CaveGen caves = new WE_CaveGen();
        caves.replaceBlocksList.clear();
        caves.replaceBlocksMetaList.clear();
        caves.addReplacingBlock(terrain.worldStoneBlock, terrain.worldStoneBlockMeta);
        caves.caveBlock = Blocks.air;
        caves.lavaMaxY = 0;
        caves.range = 8;
        cp.createChunkGen_List.add(caves);

        WE_RavineGen ravines = new WE_RavineGen();
        ravines.replaceBlocksList.clear();
        ravines.replaceBlocksMetaList.clear();
        ravines.addReplacingBlock(terrain.worldStoneBlock, terrain.worldStoneBlockMeta);
        ravines.caveBlock = Blocks.air;
        ravines.lavaBlock = Blocks.lava;
        ravines.lavaMaxY = 15;
        ravines.range = 8;
        cp.createChunkGen_List.add(ravines);

        WE_LakeGen waterLakes = new WE_LakeGen();
        waterLakes.lakeBlock = Blocks.water;
        waterLakes.lakeBlock_f = Blocks.ice;
        waterLakes.chunksForLake = 4;
        waterLakes.minY = 5;
        waterLakes.maxY = 20;
        cp.decorateChunkGen_List.add(waterLakes);

        WE_LakeGen lavaLakes = new WE_LakeGen();
        lavaLakes.lakeBlock = Blocks.lava;
        lavaLakes.lakeBlock_f = Blocks.air;
        lavaLakes.chunksForLake = 14;
        lavaLakes.minY = 5;
        lavaLakes.maxY = 40;
        cp.decorateChunkGen_List.add(lavaLakes);

        cp.decorateChunkGen_List.add(new WorldGenBarnardaC1Ores());
        cp.decorateChunkGen_List.add(this.dungeonGenerator);
        cp.worldGenerators.add(this.dungeonGenerator);

        WE_BiomeLayer snowyLayer = new WE_BiomeLayer();
        snowyLayer.add(Blocks.bedrock, (byte) 0, 0, 2, 0, 0, true);
        snowyLayer.add(BRBlocks.BarnardaC1Blocks, (byte) Barnarda_C1_Blocks.SNOWY_SUBSURFACE,
                BRBlocks.BarnardaC1Blocks, (byte) Barnarda_C1_Blocks.STONE,
                -256, 0, -10, -4, true);
        snowyLayer.add(BRBlocks.BarnardaC1Blocks, (byte) Barnarda_C1_Blocks.SNOWY_SURFACE,
                BRBlocks.BarnardaC1Blocks, (byte) Barnarda_C1_Blocks.SNOWY_SUBSURFACE,
                -256, 0, -2, -1, false);

        WE_BiomeLayer icyLayer = new WE_BiomeLayer();
        icyLayer.add(Blocks.bedrock, (byte) 0, 0, 2, 0, 0, true);
        icyLayer.add(BRBlocks.BarnardaC1Blocks, (byte) Barnarda_C1_Blocks.ICY_SUBSURFACE,
                BRBlocks.BarnardaC1Blocks, (byte) Barnarda_C1_Blocks.STONE,
                -256, 0, -10, -4, true);
        icyLayer.add(Blocks.packed_ice, (byte) 0,
                BRBlocks.BarnardaC1Blocks, (byte) Barnarda_C1_Blocks.ICY_SUBSURFACE,
                -256, 0, -2, -1, false);

        WE_Biome.addBiomeToGeneration(cp, new WE_BaseBiome(-0.5D, 0.0D, 1.4D, 4, 60, 15,
                snowyLayer, new WorldGenBarnardaC1BiomeDecoration(20, 0, 0)));
        WE_Biome.addBiomeToGeneration(cp, new WE_BaseBiome(0.0D, 0.3D, 1.5D, 4, 70, 15,
                snowyLayer, new WorldGenBarnardaC1BiomeDecoration(20, 150, 3)));
        WE_Biome.addBiomeToGeneration(cp, new WE_BaseBiome(0.3D, 0.5D, 2.2D, 4, 90, 15,
                snowyLayer, new WorldGenBarnardaC1BiomeDecoration(20, 80, 4)));
        WE_Biome.addBiomeToGeneration(cp, new WE_BaseBiome(0.5D, 0.9D, 2.8D, 4, 120, 15,
                icyLayer, new WorldGenBarnardaC1BiomeDecoration(20, 60, 4)));
        WE_Biome.addBiomeToGeneration(cp, new WE_BaseBiome(0.9D, 1.8D, 3.8D, 4, 150, 15,
                icyLayer, new WorldGenBarnardaC1BiomeDecoration(20, 0, 0)));
    }

    @Override
    public float getFogDensity(int x, int y, int z) {
        return 0.93F;
    }

    @Override
    public int getFogColor(int x, int y, int z) {
        Vector3 fogColor = this.getFogColor();
        return GSUtils.getColor((int) (fogColor.x * 255.0F),
                (int) (fogColor.y * 255.0F),
                (int) (fogColor.z * 255.0F));
    }
}
