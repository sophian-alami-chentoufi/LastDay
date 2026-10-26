package fr.ichigo556.lastday.dimension;

import fr.ichigo556.lastday.client.NoRender;
import fr.ichigo556.lastday.client.SpaceSkyRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Biomes;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.DimensionType;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.biome.BiomeProviderSingle;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.client.IRenderHandler;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class WorldProviderSpace extends WorldProvider {

    @SideOnly(Side.CLIENT)
    private SpaceSkyRenderer skyRenderer;

    @SideOnly(Side.CLIENT)
    private NoRender noRender;

    @Override
    protected void init() {
        this.biomeProvider = new BiomeProviderSingle(Biomes.VOID);
        this.hasSkyLight = false;
    }

    @Override
    public DimensionType getDimensionType() {
        return ModDimensions.SPACE_DIM;
    }

    @Override
    public IChunkGenerator createChunkGenerator() {
        return new ChunkGeneratorSpace(world);
    }

    // Un peu de lumière ambiante pour voir ses mains, même sans soleil
    @Override
    protected void generateLightBrightnessTable() {
        float ambient = 0.12F;
        for (int i = 0; i <= 15; ++i) {
            float f1 = 1.0F - (float) i / 15.0F;
            this.lightBrightnessTable[i] =
                    (1.0F - f1) / (f1 * 3.0F + 1.0F) * (1.0F - ambient) + ambient;
        }
    }

    @Override
    public float calculateCelestialAngle(long worldTime, float partialTicks) {
        return 0.5F;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IRenderHandler getSkyRenderer() {
        if (skyRenderer == null) skyRenderer = new SpaceSkyRenderer();
        return skyRenderer;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IRenderHandler getCloudRenderer() {
        if (noRender == null) noRender = new NoRender();
        return noRender;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public Vec3d getFogColor(float celestialAngle, float partialTicks) {
        return new Vec3d(0.0, 0.0, 0.0);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public Vec3d getSkyColor(Entity entity, float partialTicks) {
        return new Vec3d(0.0, 0.0, 0.0);
    }

    @Override
    public boolean canRespawnHere() {
        return false;
    }

    @Override
    public int getRespawnDimension(EntityPlayerMP player) {
        return 0;
    }
}