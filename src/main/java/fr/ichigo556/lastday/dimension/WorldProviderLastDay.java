package fr.ichigo556.lastday.dimension;

import fr.ichigo556.lastday.LastDaySkyRenderer;
import net.minecraft.world.DimensionType;
import net.minecraft.world.WorldProvider;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class WorldProviderLastDay extends WorldProvider {

    // Instance unique, créée une seule fois
    private LastDaySkyRenderer skyRenderer;

    @Override
    @SideOnly(Side.CLIENT)
    public net.minecraftforge.client.IRenderHandler getSkyRenderer() {
        if (skyRenderer == null) {
            skyRenderer = new LastDaySkyRenderer();
        }
        return skyRenderer;
    }

    @Override
    public void init() {
        this.biomeProvider = new net.minecraft.world.biome.BiomeProvider(world.getWorldInfo()) {
            @Override
            public net.minecraft.world.biome.Biome[] getBiomes(
                    net.minecraft.world.biome.Biome[] biomes,
                    int x, int z, int width, int length) {
                biomes = super.getBiomes(biomes, x, z, width, length);
                for (int i = 0; i < biomes.length; i++) {
                    if (isSnowBiome(biomes[i])) {
                        biomes[i] = net.minecraft.init.Biomes.PLAINS;
                    }
                }
                return biomes;
            }

            @Override
            public net.minecraft.world.biome.Biome[] getBiomesForGeneration(
                    net.minecraft.world.biome.Biome[] biomes,
                    int x, int z, int width, int length) {
                biomes = super.getBiomesForGeneration(biomes, x, z, width, length);
                for (int i = 0; i < biomes.length; i++) {
                    if (isSnowBiome(biomes[i])) {
                        biomes[i] = net.minecraft.init.Biomes.PLAINS;
                    }
                }
                return biomes;
            }
        };
        this.hasSkyLight = true;
    }

    private boolean isSnowBiome(net.minecraft.world.biome.Biome biome) {
        return biome.getEnableSnow()
                || biome.isSnowyBiome()
                || biome.getDefaultTemperature() < 0.15f
                || biome == net.minecraft.init.Biomes.TAIGA
                || biome == net.minecraft.init.Biomes.TAIGA_HILLS
                || biome == net.minecraft.init.Biomes.COLD_TAIGA
                || biome == net.minecraft.init.Biomes.COLD_TAIGA_HILLS
                || biome == net.minecraft.init.Biomes.MUTATED_TAIGA
                || biome == net.minecraft.init.Biomes.MUTATED_TAIGA_COLD
                || biome == net.minecraft.init.Biomes.ICE_PLAINS
                || biome == net.minecraft.init.Biomes.ICE_MOUNTAINS
                || biome == net.minecraft.init.Biomes.FROZEN_RIVER
                || biome == net.minecraft.init.Biomes.FROZEN_OCEAN;
    }

    @Override
    public DimensionType getDimensionType() {
        return ModDimensions.LASTDAY_DIM;
    }

    @Override
    public net.minecraft.world.gen.IChunkGenerator createChunkGenerator() {
        return new ChunkGeneratorLastDay(world);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean isSkyColored() {
        return true;
    }

    // Horizon et brouillard orange/rouge
    @Override
    @SideOnly(Side.CLIENT)
    public Vec3d getFogColor(float celestialAngle, float partialTicks) {
        return new Vec3d(1.0, 0.35, 0.05);
    }

    // Couleur du ciel légèrement orangée
    @Override
    @SideOnly(Side.CLIENT)
    public Vec3d getSkyColor(net.minecraft.entity.Entity entity, float partialTicks) {
        // Teinte orange sur le bleu du ciel vanilla
        Vec3d vanilla = super.getSkyColor(entity, partialTicks);
        return new Vec3d(
                Math.min(vanilla.x + 0.3, 1.0),  // plus de rouge
                vanilla.y * 0.7,                  // moins de vert
                vanilla.z * 0.3                   // beaucoup moins de bleu
        );
    }

    //L'eau s'évapore
    @Override
    public boolean doesWaterVaporize() {
        return true;
    }

    @Override
    public boolean canRespawnHere() {
        return false;
    }

    @Override
    public int getRespawnDimension(net.minecraft.entity.player.EntityPlayerMP player) {
        return 0; // Overworld
    }

    @Override
    public float calculateCelestialAngle(long worldTime, float partialTicks) {
        long time = this.world.isRemote
                ? fr.ichigo556.lastday.client.ClientLastDayTime.time
                : fr.ichigo556.lastday.data.LastDayData.get(this.world).time;

        int i = (int) (time % 24000L);
        float f = ((float) i + partialTicks) / 24000.0F - 0.25F;

        if (f < 0.0F) ++f;
        if (f > 1.0F) --f;

        float f1 = 1.0F - (float) ((Math.cos((double) f * Math.PI) + 1.0D) / 2.0D);
        f = f + (f1 - f) / 3.0F;
        return f;
    }
}