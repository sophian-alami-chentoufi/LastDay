package fr.ichigo556.lastday.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.client.IRenderHandler;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

import java.io.IOException;
import java.util.Random;

@SideOnly(Side.CLIENT)
public class SpaceSkyRenderer extends IRenderHandler {

    private static final ResourceLocation SUN_TEXTURE =
            new ResourceLocation("lastday", "textures/environment/lastday_sun.png");

    // Soleil : plein ouest (yaw 90), 12° au-dessus de l'horizon
    private static final float SUN_YAW = 90F;
    private static final float SUN_PITCH = -12F;
    private static final float SUN_BASE_SIZE = 14F;   // demi-côté du sprite (dans LastDay : 150)

    // Rayon maximal de l'éjection de matière, en blocs
    private static final float BURST_RADIUS = 46F;

    private static final int SEGMENTS = 48;
    private static final float[] WHITE = {1F, 1F, 1F};

    // Traînées d'étoiles qui partent de la sphère. Désactivées : elles ressemblaient à des pointes autour d'elle.
    private static final boolean STREAKS = false;

    // Direction (yaw, pitch en degrés ; yaw 90 = ouest ; pitch négatif = vers le haut) et demi-côté.
    // Textures : assets/lastday/textures/environment/<nom>.png, fond transparent.
    private static final SpaceSkyRenderer.Body[] PLANETS = {
            new SpaceSkyRenderer.Body("neptun", 72F, -6F, 4F),     // plus proche du soleil que nous : petite
            new SpaceSkyRenderer.Body("pluto", 200F, -4F, 25F),     // à notre distance du soleil : grande
            new SpaceSkyRenderer.Body("eris", 50F, 40F, 20F)       // à notre distance du soleil : grande
    };

    private static class Body {
        final ResourceLocation texture;
        final float yaw, pitch, size;
        Boolean present = null;

        Body(String name, float yaw, float pitch, float size) {
            this.texture = new ResourceLocation("lastday", "textures/environment/" + name + ".png");
            this.yaw = yaw;
            this.pitch = pitch;
            this.size = size;
        }

        // Tant que la texture n'existe pas, l'astre n'est pas dessiné (pas de damier violet)
        boolean available() {
            if (present == null) {
                try {
                    Minecraft.getMinecraft().getResourceManager().getResource(texture).close();
                    present = true;
                } catch (IOException e) {
                    present = false;
                }
            }
            return present;
        }
    }

    private final NovaSphere sphere = new NovaSphere();
    private final NovaCloud cloud = new NovaCloud();
    private final NovaStreaks streaks = new NovaStreaks();
    private int starList = -1;

    @Override
    public void render(float partialTicks, WorldClient world, Minecraft mc) {

        if (starList < 0)
            buildStars();

        boolean show = ClientSupernova.isStarted();
        float t = show ? ClientSupernova.time(partialTicks) : 0F;

        GlStateManager.disableTexture2D();
        GlStateManager.disableFog();
        GlStateManager.disableAlpha();
        GlStateManager.disableCull();
        GlStateManager.depthMask(false);
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(
                GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
        GlStateManager.color(1F, 1F, 1F, 1F);

        GlStateManager.callList(starList);

        GlStateManager.enableTexture2D();
        renderPlanets(mc);
        renderSun(partialTicks, mc, show, t);

        if (show)
            renderNova(mc, t);

        GlStateManager.depthMask(true);
        GlStateManager.enableTexture2D();
        GlStateManager.enableAlpha();
        GlStateManager.enableCull();
        GlStateManager.disableBlend();
        GlStateManager.disableFog();
        GlStateManager.color(1F, 1F, 1F, 1F);
    }

    private void renderPlanets(Minecraft mc) {

        GlStateManager.tryBlendFuncSeparate(
                GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
        GlStateManager.color(1F, 1F, 1F, 1F);

        for (Body body : PLANETS) {
            if (!body.available())
                continue;
            mc.getTextureManager().bindTexture(body.texture);
            drawQuad(frame(direction(body.yaw, body.pitch)), body.size);
        }
    }

    // Le soleil, avec la texture de LastDay : il gonfle, puis s'effondre
    private void renderSun(float partialTicks, Minecraft mc, boolean show, float t) {

        float scale = 1F;
        float[] color = {1F, 0.25F, 0.05F};

        if (show) {
            scale = ClientSupernova.sunScale(t);
            color = ClientSupernova.sunColor(t);
            if (scale <= 0.01F)
                return;
        }

        float pulse = 0.93F + 0.07F * MathHelper.sin(
                (mc.world.getTotalWorldTime() + partialTicks) * 0.05F);

        GlStateManager.tryBlendFuncSeparate(
                GL11.GL_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ONE, GL11.GL_ZERO);
        mc.getTextureManager().bindTexture(SUN_TEXTURE);
        GlStateManager.color(color[0], color[1] * pulse, color[2] * pulse, 1F);
        drawQuad(frame(direction(SUN_YAW, SUN_PITCH)), SUN_BASE_SIZE * scale);
    }

    // La supernova : sphère 3D, halo et projection de matière. Aucune texture.
    private void renderNova(Minecraft mc, float t) {

        float radius = ClientSupernova.sphereRadius(t);
        if (radius <= 0F)
            return;

        float dist = ClientSupernova.sphereDistance(t);
        float limb = ClientSupernova.limbWhiten(t);

        Vec3d axis = direction(SUN_YAW, SUN_PITCH).normalize();
        Vec3d[] f = frame(axis);
        Vec3d center = axis.scale(dist);
        float pxScale = Math.max(1F, mc.displayHeight / 540F);

        GlStateManager.disableTexture2D();

        // 1. Halo : deux coques 3D lumineuses (additif, sans profondeur), sans aucune arête
        GlStateManager.disableDepth();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(
                GL11.GL_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ONE, GL11.GL_ZERO);

        float[] glow = mix(NovaSphere.CYAN, WHITE, limb);
        float shellMax = dist * 0.96F;   // les coques ne doivent jamais englober la caméra
        sphere.drawGlow(center, Math.min(radius * 1.55F, shellMax), glow, 0.30F, 1.8F);
        sphere.drawGlow(center, Math.min(radius * 1.18F, shellMax), glow, 0.40F, 1.3F);

        // 2. La sphère : opaque, profondeur activée pour qu'elle se cache elle-même correctement
        GlStateManager.disableBlend();
        GlStateManager.enableDepth();
        GlStateManager.depthFunc(GL11.GL_LEQUAL);
        GlStateManager.depthMask(true);
        GlStateManager.clear(GL11.GL_DEPTH_BUFFER_BIT);

        sphere.draw(center, radius, t, limb);

        // 3. Matière projetée : additive, cachée par la sphère si elle passe derrière
        GlStateManager.depthMask(false);
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(
                GL11.GL_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ONE, GL11.GL_ZERO);

        if (STREAKS)
            streaks.draw(axis, f[1], f[2], t, ClientSupernova.suction(t));

        cloud.draw(center, f[1], f[2], axis, BURST_RADIUS,
                ClientSupernova.burstProgress(t), ClientSupernova.burstDrift(t),
                t * 0.010F, ClientSupernova.burstAlpha(t), t, pxScale);

        // La profondeur n'a servi qu'à trier la supernova : on la remet à zéro pour le terrain
        GlStateManager.clear(GL11.GL_DEPTH_BUFFER_BIT);
    }

    // ── Géométrie ────────────────────────────────────────────────────────

    private static float[] mix(float[] a, float[] b, float t) {
        return new float[]{
                a[0] + (b[0] - a[0]) * t,
                a[1] + (b[1] - a[1]) * t,
                a[2] + (b[2] - a[2]) * t};
    }

    // Vecteur de regard Minecraft : yaw 0 = sud, 90 = ouest ; pitch négatif = vers le haut
    private static Vec3d direction(float yawDeg, float pitchDeg) {
        double yaw = Math.toRadians(yawDeg);
        double pitch = Math.toRadians(pitchDeg);
        return new Vec3d(
                -Math.sin(yaw) * Math.cos(pitch),
                -Math.sin(pitch),
                Math.cos(yaw) * Math.cos(pitch));
    }

    // Repère du plan tangent à 100 blocs : {centre, axe u, axe w}
    private static Vec3d[] frame(Vec3d dirIn) {
        Vec3d d = dirIn.normalize();
        Vec3d helper = Math.abs(d.y) > 0.95 ? new Vec3d(1, 0, 0) : new Vec3d(0, 1, 0);
        Vec3d u = d.crossProduct(helper).normalize();
        Vec3d w = d.crossProduct(u).normalize();
        return new Vec3d[]{d.scale(100.0), u, w};
    }

    private static Vec3d point(Vec3d[] f, double angle, double radius) {
        return f[0].add(f[1].scale(Math.cos(angle) * radius)).add(f[2].scale(Math.sin(angle) * radius));
    }

    // Disque dégradé : opacité aCenter au centre, aEdge au bord
    private void drawDisc(Vec3d[] f, float radius, float[] c, float aCenter, float aEdge) {

        if (radius <= 0.01F)
            return;

        BufferBuilder buf = Tessellator.getInstance().getBuffer();
        buf.begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormats.POSITION_COLOR);

        buf.pos(f[0].x, f[0].y, f[0].z).color(c[0], c[1], c[2], aCenter).endVertex();
        for (int i = 0; i <= SEGMENTS; i++) {
            Vec3d p = point(f, 2 * Math.PI * i / SEGMENTS, radius);
            buf.pos(p.x, p.y, p.z).color(c[0], c[1], c[2], aEdge).endVertex();
        }

        Tessellator.getInstance().draw();
    }

    // Anneau dégradé : opacité a0 au rayon r0, a1 au rayon r1
    private void drawRing(Vec3d[] f, float r0, float r1, float[] c, float a0, float a1) {

        if (r1 <= r0)
            return;

        BufferBuilder buf = Tessellator.getInstance().getBuffer();
        buf.begin(GL11.GL_TRIANGLE_STRIP, DefaultVertexFormats.POSITION_COLOR);

        for (int i = 0; i <= SEGMENTS; i++) {
            double a = 2 * Math.PI * i / SEGMENTS;
            Vec3d in = point(f, a, r0);
            Vec3d out = point(f, a, r1);
            buf.pos(in.x, in.y, in.z).color(c[0], c[1], c[2], a0).endVertex();
            buf.pos(out.x, out.y, out.z).color(c[0], c[1], c[2], a1).endVertex();
        }

        Tessellator.getInstance().draw();
    }

    // Carré texturé (planètes, sprite du soleil)
    private void drawQuad(Vec3d[] f, float s) {

        BufferBuilder buf = Tessellator.getInstance().getBuffer();
        buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        corner(buf, f, -s, -s, 0, 0);
        corner(buf, f,  s, -s, 1, 0);
        corner(buf, f,  s,  s, 1, 1);
        corner(buf, f, -s,  s, 0, 1);
        Tessellator.getInstance().draw();
    }

    private void corner(BufferBuilder buf, Vec3d[] f, double a, double b, double tu, double tv) {
        buf.pos(f[0].x + f[1].x * a + f[2].x * b,
                        f[0].y + f[1].y * a + f[2].y * b,
                        f[0].z + f[1].z * a + f[2].z * b)
                .tex(tu, tv).endVertex();
    }

    // Champ d'étoiles généré une seule fois, compilé dans une display list
    private void buildStars() {

        starList = GLAllocation.generateDisplayLists(1);
        GlStateManager.glNewList(starList, GL11.GL_COMPILE);

        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuffer();
        buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);

        Random random = new Random(424242L);

        for (int i = 0; i < 1800; i++) {

            double x = random.nextDouble() * 2 - 1;
            double y = random.nextDouble() * 2 - 1;
            double z = random.nextDouble() * 2 - 1;
            double len2 = x * x + y * y + z * z;
            if (len2 > 1.0 || len2 < 0.01)
                continue;

            Vec3d v = new Vec3d(x, y, z).normalize();
            Vec3d helper = Math.abs(v.y) > 0.9 ? new Vec3d(1, 0, 0) : new Vec3d(0, 1, 0);
            Vec3d u = v.crossProduct(helper).normalize();
            Vec3d w = v.crossProduct(u);

            double size = 0.18 + random.nextDouble() * 0.32;
            float bright = 0.55F + random.nextFloat() * 0.45F;
            float tint = random.nextFloat();
            float r = bright, g = bright, b = bright;
            if (tint < 0.15F) { b = 1F; r *= 0.8F; }       // étoile bleutée
            else if (tint > 0.9F) { r = 1F; b *= 0.7F; }   // étoile chaude

            Vec3d c = v.scale(100.0);
            starCorner(buf, c, u, w, -size, -size, r, g, b);
            starCorner(buf, c, u, w,  size, -size, r, g, b);
            starCorner(buf, c, u, w,  size,  size, r, g, b);
            starCorner(buf, c, u, w, -size,  size, r, g, b);
        }

        tess.draw();
        GlStateManager.glEndList();
    }

    private void starCorner(BufferBuilder buf, Vec3d c, Vec3d u, Vec3d w,
                            double a, double b, float r, float g, float bl) {
        buf.pos(c.x + u.x * a + w.x * b,
                        c.y + u.y * a + w.y * b,
                        c.z + u.z * a + w.z * b)
                .color(r, g, bl, 1F).endVertex();
    }
}