package fr.ichigo556.lastday.client;

import net.minecraft.client.Minecraft;

public class ScreenFade {

    private static int color = 0xFFFFFF;
    private static int total = 1;
    private static int left = 0;

    private static boolean pending = false;
    private static int pendingColor = 0xFFFFFF;
    private static int pendingDuration = 1;

    /** Demande un fondu : il démarre dès que l'écran de chargement est fermé. */
    public static void request(int rgb, int duration) {
        pending = true;
        pendingColor = rgb;
        pendingDuration = Math.max(1, duration);
    }

    public static void cancel() {
        pending = false;
        left = 0;
    }

    public static void tick() {

        Minecraft mc = Minecraft.getMinecraft();

        if (pending && mc.world != null && mc.player != null && mc.currentScreen == null) {
            color = pendingColor;
            total = pendingDuration;
            left = pendingDuration;
            pending = false;
        } else if (left > 0) {
            left--;
        }
    }

    public static int color() {
        return color;
    }

    /** Opaque au début, puis de plus en plus transparent. */
    public static float alpha(float partialTicks) {
        if (left <= 0)
            return 0F;
        float x = Math.max(0F, (left - partialTicks) / total);
        return Math.min(1F, x * 1.4F);
    }
}