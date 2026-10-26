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
public class NovaStreaks {

    private static final int N = 140;

    private final float[] angle = new float[N];
    private final float[] seed = new float[N];
    private final float[] speed = new float[N];
    private final float[] tint = new float[N];

    public NovaStreaks() {
        Random rnd = new Random(31337L);
        for (int i = 0; i < N; i++) {
            angle[i] = rnd.nextFloat() * (float) (2 * Math.PI);
            seed[i] = rnd.nextFloat();
            speed[i] = 0.6F + 0.8F * rnd.nextFloat();
            tint[i] = rnd.nextFloat();
        }
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    public void draw(Vec3d axis, Vec3d u, Vec3d w, float time, float strength) {

        if (strength <= 0.01F)
            return;

        GL11.glLineWidth(1.6F);

        BufferBuilder buf = Tessellator.getInstance().getBuffer();
        buf.begin(GL11.GL_LINES, DefaultVertexFormats.POSITION_COLOR);

        for (int i = 0; i < N; i++) {

            float phase = (seed[i] + time * 0.006F * speed[i]) % 1F;

            // Angle par rapport à la sphère (radians) : la traînée accélère en s'éloignant
            float head = 0.10F + 1.30F * phase * phase;
            float tail = Math.max(0.05F, head - (0.05F + 0.35F * head * strength));
            float alpha = strength * (float) Math.sin(phase * Math.PI) * 0.9F;

            float cr = lerp(0.30F, 1F, tint[i]);
            float cg = lerp(0.90F, 1F, tint[i]);

            Vec3d a = point(axis, u, w, angle[i], tail);
            Vec3d b = point(axis, u, w, angle[i], head);

            buf.pos(a.x, a.y, a.z).color(cr, cg, 1F, 0F).endVertex();
            buf.pos(b.x, b.y, b.z).color(cr, cg, 1F, alpha).endVertex();
        }

        Tessellator.getInstance().draw();
        GL11.glLineWidth(1F);
    }

    // Point à 100 blocs, à l'angle theta de l'axe, dans la direction 'around'
    private static Vec3d point(Vec3d axis, Vec3d u, Vec3d w, float around, float theta) {
        double c = Math.cos(theta);
        double s = Math.sin(theta);
        Vec3d side = u.scale(Math.cos(around)).add(w.scale(Math.sin(around)));
        return axis.scale(c).add(side.scale(s)).scale(100.0);
    }
}