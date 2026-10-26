package fr.ichigo556.lastday.client;

import fr.ichigo556.lastday.SupernovaTimeline;

public class ClientSupernova {

    // Le soleil prend presque tout l'écran : 95 blocs de demi-côté / SUN_BASE_SIZE (14)
    public static final float SUN_MAX_MULT = 6.8F;

    private static boolean started = false;
    private static int ticks = 0;

    public static void start() {
        started = true;
        ticks = 0;
    }

    public static void tick() {
        if (started && ticks < SupernovaTimeline.TOTAL)
            ticks++;
    }

    public static void leaveSpace() {
        started = false;
        ticks = 0;
    }

    public static boolean isStarted() {
        return started;
    }

    /** Vrai quand l'écran est en train de blanchir ou déjà blanc. */
    public static boolean inWhitePhase() {
        return started && ticks >= SupernovaTimeline.WHITE_START;
    }

    public static float time(float partialTicks) {
        return ticks + partialTicks;
    }

    // ── Maths ────────────────────────────────────────────────────────────

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    private static float seg(float time, int from, int to) {
        return Math.max(0F, Math.min(1F, (time - from) / (to - from)));
    }

    private static float smooth(float x) {
        x = Math.max(0F, Math.min(1F, x));
        return x * x * (3F - 2F * x);
    }

    private static float[] mix(float[] a, float[] b, float t) {
        return new float[]{lerp(a[0], b[0], t), lerp(a[1], b[1], t), lerp(a[2], b[2], t)};
    }

    // ── Le soleil : il gonfle, puis s'effondre presque d'un coup ─────────

    public static float sunScale(float t) {

        if (t < SupernovaTimeline.SWELL_START)
            return 1F;

        if (t < SupernovaTimeline.COLLAPSE_START) {
            float s = seg(t, SupernovaTimeline.SWELL_START, SupernovaTimeline.COLLAPSE_START);
            return lerp(1F, SUN_MAX_MULT, s * s);
        }

        if (t < SupernovaTimeline.COLLAPSE_END) {
            float u = seg(t, SupernovaTimeline.COLLAPSE_START, SupernovaTimeline.COLLAPSE_END);
            return SUN_MAX_MULT * (1F - u * u);      // de plus en plus vite vers le centre
        }

        return 0F;
    }

    public static float[] sunColor(float t) {

        float[] base = {1.0F, 0.25F, 0.05F};
        float[] hot = {1.0F, 0.85F, 0.55F};
        float[] white = {0.85F, 0.92F, 1.0F};

        if (t < SupernovaTimeline.SWELL_START)
            return base;

        if (t < SupernovaTimeline.COLLAPSE_START)
            return mix(base, hot, seg(t, SupernovaTimeline.SWELL_START, SupernovaTimeline.COLLAPSE_START));

        return mix(hot, white, seg(t, SupernovaTimeline.COLLAPSE_START, SupernovaTimeline.COLLAPSE_END));
    }

    // ── La supernova : une sphère 3D qui fonce sur nous ──────────────────

    /** Progression de la sphère (0 -> 1) : lente au début, de plus en plus rapide. */
    public static float novaEase(float t) {
        float p = seg(t, SupernovaTimeline.BLAST_START, SupernovaTimeline.BLAST_END);
        return (float) Math.pow(p, 2.3);
    }

    // Fin de l'approche : la sphère frôle la caméra sans jamais l'englober (ratio < 1)
    private static final float RATIO_START = 0.075F;
    private static final float RATIO_MID = 0.88F;    // atteint à la fin de la courbe principale
    private static final float RATIO_END = 0.985F;   // atteint à la toute fin, pendant la ruée
    private static final float DIST_START = 80F;
    private static final float DIST_MID = 14F;
    private static final float DIST_END = 8F;

    /** Ruée finale : 0 -> 1, très lente au début puis de plus en plus violente. */
    public static float surge(float t) {
        float u = seg(t, SupernovaTimeline.SURGE_START, SupernovaTimeline.BLAST_END);
        return (float) Math.pow(u, 2.2);
    }

    /** Distance entre la caméra et le centre de la sphère. */
    public static float sphereDistance(float t) {
        return lerp(lerp(DIST_START, DIST_MID, novaEase(t)), DIST_END, surge(t));
    }

    /** Rapport rayon / distance : reste sous 1, donc la caméra ne passe jamais à l'intérieur. */
    public static float sphereRatio(float t) {
        return lerp(RATIO_START, RATIO_MID, novaEase(t)) + (RATIO_END - RATIO_MID) * surge(t);
    }

    /** Rayon de la sphère, en blocs (0 = pas encore là). */
    public static float sphereRadius(float t) {
        if (t < SupernovaTimeline.BLAST_START)
            return 0F;
        return sphereRatio(t) * sphereDistance(t);
    }

    /** Les bords cyan blanchissent à la fin. */
    public static float limbWhiten(float t) {
        return 0.9F * smooth(seg(t, SupernovaTimeline.BLAST_START + 200, SupernovaTimeline.WHITE_END));
    }

    /** Traînées d'étoiles : l'impression de foncer dans la sphère. */
    public static float suction(float t) {
        return smooth((novaEase(t) - 0.15F) / 0.6F);
    }

    /** Élargissement du champ de vision (degrés) : étire les bords de l'écran. */
    public static float fovBoost(float t) {
        return 28F * smooth((novaEase(t) - 0.25F) / 0.65F);
    }

    // ── La projection de matière : un seul coup ──────────────────────────

    /** 0 -> 1 pendant l'éjection (linéaire, la courbe est dans NovaCloud). */
    public static float burstProgress(float t) {
        return seg(t, SupernovaTimeline.BLAST_START, SupernovaTimeline.BLAST_START + SupernovaTimeline.BURST_TICKS);
    }

    /** Dérive lente des particules après l'éjection. */
    public static float burstDrift(float t) {
        int from = SupernovaTimeline.BLAST_START + SupernovaTimeline.BURST_TICKS;
        return 0.35F * seg(t, from, from + SupernovaTimeline.BURST_FADE);
    }

    /** Les particules s'éteignent après l'éjection. */
    public static float burstAlpha(float t) {
        if (t < SupernovaTimeline.BLAST_START)
            return 0F;
        int from = SupernovaTimeline.BLAST_START + SupernovaTimeline.BURST_TICKS;
        return 1F - seg(t, from, from + SupernovaTimeline.BURST_FADE);
    }

    // ── Écran ────────────────────────────────────────────────────────────

    /** Teinte bleue de l'écran à mesure que la sphère approche. */
    public static float blueAlpha(float t) {
        return 0.30F * seg(t, SupernovaTimeline.BLAST_START + 100, SupernovaTimeline.WHITE_START);
    }

    /** L'écran devient blanc petit à petit. */
    public static float whiteAlpha(float t) {
        return smooth(seg(t, SupernovaTimeline.WHITE_START, SupernovaTimeline.WHITE_END));
    }

    /** Roulis de caméra, en degrés. */
    public static float shake(float t) {

        if (t < SupernovaTimeline.SWELL_START)
            return 0F;

        if (t < SupernovaTimeline.COLLAPSE_START)
            return lerp(0F, 1.2F, seg(t, SupernovaTimeline.SWELL_START, SupernovaTimeline.COLLAPSE_START));

        if (t < SupernovaTimeline.BLAST_START)
            return 4F;

        float s;
        if (t < SupernovaTimeline.WHITE_START)
            s = lerp(1.8F, 3.5F, seg(t, SupernovaTimeline.BLAST_START, SupernovaTimeline.WHITE_START));
        else
            s = lerp(3.5F, 6F, seg(t, SupernovaTimeline.WHITE_START, SupernovaTimeline.WHITE_END));

        // Choc de l'explosion
        return s + 5F * (1F - seg(t, SupernovaTimeline.BLAST_START, SupernovaTimeline.BLAST_START + 30));
    }
}