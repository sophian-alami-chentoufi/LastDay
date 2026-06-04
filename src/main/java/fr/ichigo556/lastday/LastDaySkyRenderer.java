package fr.ichigo556.lastday;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.renderer.vertex.VertexBuffer;
import net.minecraft.client.renderer.vertex.VertexFormat;
import net.minecraft.client.renderer.vertex.VertexFormatElement;
import net.minecraft.client.renderer.vertex.VertexFormatElement.EnumType;
import net.minecraft.client.renderer.vertex.VertexFormatElement.EnumUsage;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.client.IRenderHandler;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class LastDaySkyRenderer extends IRenderHandler {

    // ── Textures ─────────────────────────────────────────────────────────────
    // Utilise la texture soleil vanilla — remplace par "lastday:textures/environment/lastday_sun.png"
    // quand tu auras créé ta propre texture
    private static final ResourceLocation SUN_TEXTURES =
            new ResourceLocation("lastday:textures/environment/lastday_sun.png");
    // Lune supprimée volontairement — pas de MOON_PHASES_TEXTURES

    // ── VBOs (même structure que RenderGlobal) ────────────────────────────────
    private final VertexFormat vertexBufferFormat;
    private VertexBuffer starVBO;
    private VertexBuffer skyVBO;
    private VertexBuffer sky2VBO;

    private boolean initialized = false;

    public LastDaySkyRenderer() {
        this.vertexBufferFormat = new VertexFormat();
        this.vertexBufferFormat.addElement(
                new VertexFormatElement(0, EnumType.FLOAT, EnumUsage.POSITION, 3));
    }

    @Override
    public void render(float partialTicks, WorldClient world, Minecraft mc) {

        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuffer();

        // INIT VBO
        if (!initialized) {
            generateSky();
            generateSky2();
            initialized = true;
        }

        GlStateManager.pushMatrix();

        renderSkyDome(world, mc, partialTicks);
        renderSunset(world, partialTicks, tess, buf);
        renderSun(world, mc, partialTicks);
        renderSkyBottom(world, mc, partialTicks);

        restoreGLState();

        GlStateManager.popMatrix();
    }

    private void renderSkyDome(WorldClient world, Minecraft mc, float partialTicks) {

        GlStateManager.disableTexture2D();
        GlStateManager.enableFog();
        GlStateManager.depthMask(false);
        GlStateManager.enableBlend();

        GlStateManager.tryBlendFuncSeparate(
                GL11.GL_SRC_ALPHA,
                GL11.GL_ONE_MINUS_SRC_ALPHA,
                GL11.GL_ONE,
                GL11.GL_ZERO
        );

        Vec3d sky = world.getSkyColor(mc.getRenderViewEntity(), partialTicks);

        GlStateManager.color((float)sky.x, (float)sky.y, (float)sky.z, 1F);

        if (OpenGlHelper.useVbo()) {
            skyVBO.bindBuffer();
            GlStateManager.glEnableClientState(GL11.GL_VERTEX_ARRAY);
            GlStateManager.glVertexPointer(3, GL11.GL_FLOAT, 12, 0);
            skyVBO.drawArrays(GL11.GL_QUADS);
            GlStateManager.glDisableClientState(GL11.GL_VERTEX_ARRAY);
            skyVBO.unbindBuffer();
        }

        GlStateManager.depthMask(true);
        GlStateManager.disableBlend();
        GlStateManager.enableTexture2D();
        GlStateManager.disableFog();
    }

    private void renderSunset(WorldClient world, float partialTicks, Tessellator tess, BufferBuilder buf) {

        float[] sunset = world.provider.calcSunriseSunsetColors(
                world.getCelestialAngle(partialTicks),
                partialTicks
        );

        if (sunset == null) return;

        GlStateManager.disableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.shadeModel(GL11.GL_SMOOTH);

        GlStateManager.tryBlendFuncSeparate(
                GL11.GL_SRC_ALPHA,
                GL11.GL_ONE,
                GL11.GL_ONE,
                GL11.GL_ZERO
        );

        GlStateManager.pushMatrix();

        GlStateManager.rotate(90F, 1F, 0F, 0F);
        GlStateManager.rotate(
                MathHelper.sin(world.getCelestialAngleRadians(partialTicks)) < 0 ? 180F : 0F,
                0F, 0F, 1F
        );
        GlStateManager.rotate(90F, 0F, 0F, 1F);

        buf.begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormats.POSITION_COLOR);

        buf.pos(0, 100, 0)
                .color(sunset[0], sunset[1], sunset[2], sunset[3])
                .endVertex();

        for (int i = 0; i <= 16; i++) {
            float a = i * (float)Math.PI * 2F / 16F;
            float sx = MathHelper.sin(a);
            float cx = MathHelper.cos(a);

            buf.pos(sx * 120F, cx * 120F, -cx * 40F * sunset[3])
                    .color(sunset[0], sunset[1], sunset[2], 0F)
                    .endVertex();
        }

        tess.draw();

        GlStateManager.popMatrix();

        GlStateManager.shadeModel(GL11.GL_FLAT);
        GlStateManager.disableBlend();
        GlStateManager.enableTexture2D();
    }

    private void renderSun(WorldClient world, Minecraft mc, float partialTicks) {

        GlStateManager.enableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.disableLighting();

        GlStateManager.depthMask(false);

        GlStateManager.tryBlendFuncSeparate(
                GL11.GL_SRC_ALPHA,
                GL11.GL_ONE,
                GL11.GL_ONE,
                GL11.GL_ZERO
        );

        GlStateManager.pushMatrix();

        GlStateManager.rotate(-90F, 0F, 1F, 0F);
        GlStateManager.rotate(world.getCelestialAngle(partialTicks) * 360F, 1F, 0F, 0F);

        mc.getTextureManager().bindTexture(SUN_TEXTURES);

        BufferBuilder buf = Tessellator.getInstance().getBuffer();

        float s = 150F;

        float pulse = 0.93F + 0.07F * MathHelper.sin(
                (world.getTotalWorldTime() + partialTicks) * 0.05F
        );

        GlStateManager.color(1F, 0.25F * pulse, 0.05F * pulse, 1F);

        buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);

        buf.pos(-s, 100, -s).tex(0, 0).endVertex();
        buf.pos( s, 100, -s).tex(1, 0).endVertex();
        buf.pos( s, 100,  s).tex(1, 1).endVertex();
        buf.pos(-s, 100,  s).tex(0, 1).endVertex();

        Tessellator.getInstance().draw();

        GlStateManager.popMatrix();

        GlStateManager.depthMask(true);
        GlStateManager.disableBlend();
        GlStateManager.enableLighting();
        GlStateManager.color(1F, 1F, 1F, 1F);
    }

    private void renderSkyBottom(WorldClient world, Minecraft mc, float partialTicks) {

        double eyeY = mc.player.getPositionEyes(partialTicks).y
                - world.getHorizon();

        if (eyeY >= 0.0) return;

        GlStateManager.disableTexture2D();
        GlStateManager.disableFog();
        GlStateManager.enableBlend();

        GlStateManager.color(0F, 0F, 0F, 1F);
        GlStateManager.depthMask(false);

        GlStateManager.pushMatrix();
        GlStateManager.translate(0F, 12F, 0F);

        if (OpenGlHelper.useVbo()) {
            sky2VBO.bindBuffer();
            GlStateManager.glEnableClientState(GL11.GL_VERTEX_ARRAY);
            GlStateManager.glVertexPointer(3, GL11.GL_FLOAT, 12, 0);
            sky2VBO.drawArrays(GL11.GL_QUADS);
            GlStateManager.glDisableClientState(GL11.GL_VERTEX_ARRAY);
            sky2VBO.unbindBuffer();
        }

        GlStateManager.popMatrix();

        GlStateManager.depthMask(true);
        GlStateManager.disableBlend();
        GlStateManager.enableTexture2D();
        GlStateManager.enableFog();
    }

    private void restoreGLState() {

        GlStateManager.enableTexture2D();
        GlStateManager.enableDepth();
        GlStateManager.depthMask(true);

        GlStateManager.disableBlend();
        GlStateManager.disableFog();
        GlStateManager.enableCull();

        GlStateManager.shadeModel(GL11.GL_FLAT);

        GlStateManager.color(1F, 1F, 1F, 1F);
    }







































    // ── Génération des VBOs (copie exacte de RenderGlobal) ───────────────────

    private void generateSky() {
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf  = tess.getBuffer();
        if (skyVBO != null) skyVBO.deleteGlBuffers();

        if (OpenGlHelper.useVbo()) {
            skyVBO = new VertexBuffer(vertexBufferFormat);
            renderSkyInternal(buf, 16.0F, false);
            buf.finishDrawing();
            buf.reset();
            skyVBO.bufferData(buf.getByteBuffer());
        }
    }

    private void generateSky2() {
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf  = tess.getBuffer();
        if (sky2VBO != null) sky2VBO.deleteGlBuffers();

        if (OpenGlHelper.useVbo()) {
            sky2VBO = new VertexBuffer(vertexBufferFormat);
            renderSkyInternal(buf, -16.0F, true);
            buf.finishDrawing();
            buf.reset();
            sky2VBO.bufferData(buf.getByteBuffer());
        }
    }

    /** Copie exacte de RenderGlobal.renderSky(BufferBuilder, float, boolean) */
    private void renderSkyInternal(BufferBuilder buf, float y, boolean invert) {
        buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION);
        for (int x = -384; x <= 384; x += 64) {
            for (int z = -384; z <= 384; z += 64) {
                float x0 = (float) x;
                float x1 = (float) (x + 64);
                if (invert) { x1 = (float) x; x0 = (float) (x + 64); }
                buf.pos(x0, y, (float)  z       ).endVertex();
                buf.pos(x1, y, (float)  z       ).endVertex();
                buf.pos(x1, y, (float) (z + 64) ).endVertex();
                buf.pos(x0, y, (float) (z + 64) ).endVertex();
            }
        }
    }
}