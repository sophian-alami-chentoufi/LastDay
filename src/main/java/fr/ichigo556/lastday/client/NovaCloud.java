package fr.ichigo556.lastday.client;

import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

import java.util.Random;

@SideOnly(Side.CLIENT)
public class NovaCloud {

    private static final int MAIN = 2600;      // points de l'éjection
    private static final int OUTLIERS = 170;   // points isolés, projetés plus loin
    private static final int N = MAIN + OUTLIERS;

    private static final float TWIST = 3.0F;                  // léger enroulement
    private static final float[] SIZES = {1.6F, 2.6F, 4.2F};  // tailles des points, en pixels

    // Particules qui foncent sur nous
    private static final float INCOMING_SHARE = 0.5F;  // part des particules "de notre côté" concernées
    private static final float PASS_BEHIND = 7F;       // elles finissent 7 blocs derrière la caméra
    private static final float PASS_MIN = 2.5F;        // elles nous frôlent entre 2,5 et 10,5 blocs
    private static final float PASS_MAX = 10.5F;

    private static final float[] WHITE = {1F, 1F, 1F};
    private static final float[] CYAN = {0.30F, 0.90F, 1.00F};

    private final float[] pr = new float[N];      // distance au centre, dans le plan (fraction du rayon)
    private final float[] pa = new float[N];      // angle de départ dans le plan
    private final float[] pz = new float[N];      // profondeur (fraction du rayon)
    private final float[] tint = new float[N];
    private final float[] bright = new float[N];
    private final float[] phase = new float[N];
    private final float[] speed = new float[N];   // vitesse d'éjection de chaque point
    private final byte[] size = new byte[N];

    private final boolean[] incoming = new boolean[N];
    private final float[] delay = new float[N];
    private final float[] passX = new float[N];
    private final float[] passY = new float[N];
    private final float[] half = new float[N];

    public NovaCloud() {

        Random rnd = new Random(7788L);

        for (int i = 0; i < N; i++) {

            boolean outlier = i >= MAIN;

            float r = outlier ? 1.0F + rnd.nextFloat() * 0.4F
                    : 0.12F + 0.88F * (float) Math.pow(rnd.nextFloat(), 1.25);

            float u = rnd.nextFloat() * 2F - 1F;
            float th = rnd.nextFloat() * (float) (2 * Math.PI);
            float s = (float) Math.sqrt(1F - u * u);

            pr[i] = s * r;
            pa[i] = th;
            pz[i] = u * r * 0.5F;

            tint[i] = rnd.nextFloat();
            bright[i] = outlier ? 0.35F + 0.35F * rnd.nextFloat() : 0.45F + 0.55F * rnd.nextFloat();
            phase[i] = rnd.nextFloat() * 6.28F;
            speed[i] = rnd.nextFloat();

            float k = rnd.nextFloat();
            size[i] = (byte) (outlier ? (k < 0.7F ? 0 : 1) : (k < 0.62F ? 0 : (k < 0.92F ? 1 : 2)));
        }

        // Second générateur : choisit les particules qui viennent vers nous, sans toucher au reste
        Random rnd2 = new Random(9911L);

        for (int i = 0; i < MAIN; i++) {
            incoming[i] = pz[i] > 0.10F && rnd2.nextFloat() < INCOMING_SHARE;
            delay[i] = rnd2.nextFloat() * 0.35F;
            float a = rnd2.nextFloat() * (float) (2 * Math.PI);
            float d = PASS_MIN + rnd2.nextFloat() * (PASS_MAX - PASS_MIN);
            passX[i] = (float) Math.cos(a) * d;
            passY[i] = (float) Math.sin(a) * d;
            half[i] = 0.10F + 0.14F * rnd2.nextFloat();
        }
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    private static float smooth(float x) {
        x = Math.max(0F, Math.min(1F, x));
        return x * x * (3F - 2F * x);
    }

    /**
     * @param center  centre de l'explosion
     * @param u,w     axes du plan perpendiculaire à la direction de regard
     * @param axis    direction du centre depuis la caméra
     * @param radius  rayon maximal de l'éjection, en blocs
     * @param burst   0 -> 1 : progression de l'éjection (d'un seul coup)
     * @param drift   dérive lente après l'éjection
     * @param spin    rotation (radians)
     * @param alpha   opacité globale (les particules s'éteignent)
     */
    public void draw(Vec3d center, Vec3d u, Vec3d w, Vec3d axis, float radius,
                     float burst, float drift, float spin, float alpha,
                     float time, float pxScale) {

        if (radius <= 0.01F || alpha <= 0.01F)
            return;

        Vec3d toCam = axis.scale(-1.0);
        float rem = 1F - burst;

        BufferBuilder buf = Tessellator.getInstance().getBuffer();

        // ── Points : carrés de pixels, tailles fixes à l'écran ───────────
        for (int c = 0; c < 3; c++) {

            GL11.glPointSize(SIZES[c] * pxScale);
            buf.begin(GL11.GL_POINTS, DefaultVertexFormats.POSITION_COLOR);

            for (int i = 0; i < N; i++) {

                if (size[i] != c || incoming[i])
                    continue;

                // Éjection : très rapide au départ, puis freinée. Chaque point a sa vitesse.
                float ex = 1F - (float) Math.pow(rem, 2.5F + 3.5F * speed[i]);
                float rr = ex * (1F + drift);

                float ang = pa[i] + spin + TWIST * pr[i];
                float lx = (float) Math.cos(ang) * pr[i] * radius * rr;
                float ly = (float) Math.sin(ang) * pr[i] * radius * rr;
                float lz = pz[i] * radius * rr * 0.8F;

                double x = center.x + u.x * lx + w.x * ly + toCam.x * lz;
                double y = center.y + u.y * lx + w.y * ly + toCam.y * lz;
                double z = center.z + u.z * lx + w.z * ly + toCam.z * lz;

                // Les points proches de la caméra sont plus brillants que ceux du fond
                float shade = Math.max(0.45F, Math.min(1F, 0.8F + 0.4F * pz[i]));

                float t = tint[i] * 0.55F;
                float cr = lerp(WHITE[0], CYAN[0], t);
                float cg = lerp(WHITE[1], CYAN[1], t);
                float cb = lerp(WHITE[2], CYAN[2], t);

                float twinkle = 0.8F + 0.2F * (float) Math.sin(time * 0.25F + phase[i]);
                float a = Math.max(0F, Math.min(1F, alpha * bright[i] * shade * twinkle));

                buf.pos(x, y, z).color(cr, cg, cb, a).endVertex();
            }

            Tessellator.getInstance().draw();
        }

        GL11.glPointSize(1F);

        // ── Particules qui foncent sur nous : petits carrés qui grossissent en approchant ──
        if (burst >= 1F)
            return;   // elles sont toutes passées derrière nous

        buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);

        for (int i = 0; i < MAIN; i++) {

            if (!incoming[i])
                continue;

            // Même courbe d'éjection que les autres, mais vers un point juste à côté de la caméra
            float q = Math.max(0F, Math.min(1F, (burst - delay[i]) / (1F - delay[i])));
            float s = 1F - (float) Math.pow(1F - q, 2.5F + 3.5F * speed[i]);

            Vec3d end = u.scale(passX[i]).add(w.scale(passY[i])).add(toCam.scale(PASS_BEHIND));
            Vec3d pos = center.add(end.subtract(center).scale(s));

            // Passée derrière la caméra : on ne la dessine plus
            if (pos.dotProduct(axis) < 0.5)
                continue;

            // Fondu juste avant de nous frôler, pour éviter un flash de carré géant
            float closeFade = smooth((float) (pos.lengthVector() - 1.2) / 3.0F);
            if (closeFade <= 0.01F)
                continue;

            float t = tint[i] * 0.55F;
            float cr = lerp(WHITE[0], CYAN[0], t);
            float cg = lerp(WHITE[1], CYAN[1], t);
            float cb = lerp(WHITE[2], CYAN[2], t);

            float twinkle = 0.8F + 0.2F * (float) Math.sin(time * 0.25F + phase[i]);
            float a = Math.max(0F, Math.min(1F, alpha * 0.95F * closeFade * twinkle));

            float h = half[i];
            for (int corner = 0; corner < 4; corner++) {
                float su = (corner == 0 || corner == 3) ? -h : h;
                float sw = (corner < 2) ? -h : h;
                buf.pos(pos.x + u.x * su + w.x * sw,
                                pos.y + u.y * su + w.y * sw,
                                pos.z + u.z * su + w.z * sw)
                        .color(cr, cg, cb, a).endVertex();
            }
        }

        Tessellator.getInstance().draw();
    }
}