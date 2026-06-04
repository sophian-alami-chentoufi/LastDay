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
        this.biomeProvider = new net.minecraft.world.biome.BiomeProvider(world.getWorldInfo());
        this.hasSkyLight = true;
    }

    @Override
    public DimensionType getDimensionType() {
        return ModDimensions.LASTDAY_DIM;
    }

    @Override
    public net.minecraft.world.gen.IChunkGenerator createChunkGenerator() {
        return new ChunkGeneratorLastDay(world);
    }

    // Soleil figé bas sur l'horizon
    @Override
    public float calculateCelestialAngle(long worldTime, float partialTicks) {
        return 0.03F;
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

}