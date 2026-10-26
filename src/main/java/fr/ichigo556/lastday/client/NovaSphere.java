package fr.ichigo556.lastday.client;

import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class NovaSphere {

    public static final float[] CYAN = {0.10F, 0.85F, 1.00F};

    // Plus la valeur est haute, plus le cyan gagne du terrain vers le centre
    private static final float EDGE_FALLOFF = 1.6F;

    // Maillage fin : évite les facettes triangulaires visibles sur la surface
    private static final int LON = 128;
    private static final int LAT = 64;
    private static final int COLS = LON + 1;
    private static final int VERTS = COLS * (LAT + 1);

    private final float[] nx = new float[VERTS];
    private final float[] ny = new float[VERTS];
    private final float[] nz = new float[VERTS];
    private final float[] lonA = new float[VERTS];
    private final float[] latA = new float[VERTS];

    private final float[] px = new float[VERTS];
    private final float[] py = new float[VERTS];
    private final float[] pz = new float[VERTS];
    private final float[] cr = new float[VERTS];
    private final float[] cg = new float[VERTS];
    private final float[] cb = new float[VERTS];
    private final float[] ca = new float[VERTS];

    public NovaSphere() {
        for (int i = 0; i <= LAT; i++) {
            double lat = -Math.PI / 2 + Math.PI * i / LAT;
            for (int j = 0; j <= LON; j++) {
                double lon = 2 * Math.PI * j / LON;
                int k = i * COLS + j;
                nx[k] = (float) (Math.cos(lat) * Math.cos(lon));
                ny[k] = (float) Math.sin(lat);
                nz[k] = (float) (Math.cos(lat) * Math.sin(lon));
                lonA[k] = (float) lon;
                latA[k] = (float) lat;
            }
        }
    }

    private static float clamp01(float x) {
        return Math.max(0F, Math.min(1F, x));
    }

    // Position des sommets + "facing" : 1 = face à la caméra (centre du disque), 0 = de profil (bord)
    private float place(int k, Vec3d center, float radius) {

        float x = (float) center.x + nx[k] * radius;
        float y = (float) center.y + ny[k] * radius;
        float z = (float) center.z + nz[k] * radius;
        px[k] = x;
        py[k] = y;
        pz[k] = z;

        float len = Math.max(0.001F, (float) Math.sqrt(x * x + y * y + z * z));
        return Math.abs((nx[k] * x + ny[k] * y + nz[k] * z) / len);
    }

    /** La sphère : blanche au centre, cyan sur les bords, surface en ébullition. */
    public void draw(Vec3d center, float radius, float time, float limbWhiten) {

        for (int k = 0; k < VERTS; k++) {

            float facing = place(k, center, radius);

            // Fréquences basses : le maillage les échantillonne finement, aucune facette visible
            float lo = lonA[k];
            float la = latA[k];
            float turb = 0.55F * (float) Math.sin(lo * 6 + time * 0.045F + 2F * Math.sin(la * 5 + time * 0.031F))
                    + 0.30F * (float) Math.sin(lo * 9 - time * 0.060F + la * 7)
                    + 0.15F * (float) Math.sin(lo * 3 + la * 10 + time * 0.020F);

            float w = (float) Math.pow(facing, EDGE_FALLOFF);
            w = clamp01(w + 0.10F * turb);
            w = w + (1F - w) * limbWhiten;

            float shade = 0.96F + 0.04F * turb;
            cr[k] = Math.min(1F, (CYAN[0] + (1F - CYAN[0]) * w) * shade);
            cg[k] = Math.min(1F, (CYAN[1] + (1F - CYAN[1]) * w) * shade);
            cb[k] = Math.min(1F, (CYAN[2] + (1F - CYAN[2]) * w) * shade);
            ca[k] = 1F;
        }

        emit();
    }

    /**
     * Coque lumineuse transparente autour de la sphère : son opacité tombe à 0 sur sa propre silhouette,
     * donc aucun bord net. À dessiner en additif, sans profondeur, avant la sphère.
     */
    public void drawGlow(Vec3d center, float radius, float[] color, float strength, float power) {

        if (radius <= 0.01F)
            return;

        for (int k = 0; k < VERTS; k++) {
            float facing = place(k, center, radius);
            cr[k] = color[0];
            cg[k] = color[1];
            cb[k] = color[2];
            ca[k] = strength * (float) Math.pow(facing, power);
        }

        emit();
    }

    private void emit() {

        BufferBuilder buf = Tessellator.getInstance().getBuffer();
        buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);

        for (int i = 0; i < LAT; i++) {
            for (int j = 0; j < LON; j++) {
                int a = i * COLS + j;
                vertex(buf, a);
                vertex(buf, a + 1);
                vertex(buf, a + 1 + COLS);
                vertex(buf, a + COLS);
            }
        }

        Tessellator.getInstance().draw();
    }

    private void vertex(BufferBuilder buf, int k) {
        buf.pos(px[k], py[k], pz[k]).color(cr[k], cg[k], cb[k], ca[k]).endVertex();
    }
}