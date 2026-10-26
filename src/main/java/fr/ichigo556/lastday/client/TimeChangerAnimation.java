package fr.ichigo556.lastday.client;

import fr.ichigo556.lastday.LastDayText;
import fr.ichigo556.lastday.SupernovaTimeline;
import fr.ichigo556.lastday.network.PacketHandler;
import fr.ichigo556.lastday.network.PacketTeleportLastDay;
import net.minecraft.client.Minecraft;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;

import java.math.BigInteger;

public class TimeChangerAnimation {

    public static boolean running = false;

    private static boolean finale = false;

    private static int tick;
    private static int maxTick = 80; // 4 secondes, puis téléportation (mode normal)

    private static long skippedDays;
    private static BigInteger blueDays;

    private static int interval;
    private static int nextMessageTick;

    // Intensité maximale du tremblement (atteinte à la fin des 4 s de l'animation normale)
    private static final float MAX_SHAKE = 24.0F;

    // Tremblement pendant les messages bleus : même intensité que le pic de l'animation
    private static final float BLUE_SHAKE = MAX_SHAKE;

    // Messages bleus : le son du Wither (celui du début de l'animation), en plus aigu.
    // Le pitch de Minecraft va de 0.5 à 2.0.
    private static final SoundEvent BLUE_SOUND = SoundEvents.ENTITY_WITHER_SPAWN;
    private static final float BLUE_SOUND_VOLUME = 5F;
    private static final float BLUE_SOUND_PITCH = 0.8F;

    public static void start() {
        start(false);
    }

    public static void start(boolean isFinale) {

        running = true;
        finale = isFinale;

        tick = 0;
        skippedDays = 1;
        blueDays = BigInteger.ONE;

        interval = 10;          // Au début : 1 message toutes les 10 ticks
        nextMessageTick = interval;

        Minecraft.getMinecraft().player.playSound(
                SoundEvents.ENTITY_WITHER_SPAWN,
                5F,
                1.0F
        );
    }

    public static void update() {

        tick++;

        Minecraft mc = Minecraft.getMinecraft();

        if (mc.player == null) {
            running = false;
            return;
        }

        if (!finale) {
            updateNormal(mc);
            return;
        }

        int main = SupernovaTimeline.PRELUDE_MAIN;
        int pauseEnd = main + SupernovaTimeline.PRELUDE_PAUSE;

        if (tick < main) {
            applyShake(mc, mainShake());
            sendSkipMessage(mc);
        }
        else if (tick == main) {
            // Arrêt brutal
            mc.getSoundHandler().stopSounds();
            mc.player.sendMessage(new TextComponentString(LastDayText.somethingHappened()));
            blueDays = BigInteger.valueOf(skippedDays);
        }
        else if (tick <= pauseEnd) {
            // 1 seconde de silence : l'écran ne bouge plus
        }
        else if (tick <= SupernovaTimeline.PRELUDE_TOTAL) {

            // L'enchaînement reprend, en bleu, avec le tremblement
            applyShake(mc, BLUE_SHAKE);

            // Le son du Wither, plus aigu, une seule fois au début de la séquence bleue
            if (tick == pauseEnd + 1) {
                mc.player.playSound(BLUE_SOUND, BLUE_SOUND_VOLUME, BLUE_SOUND_PITCH);
            }

            // Un message par tick, les jours doublent
            blueDays = blueDays.shiftLeft(1);
            mc.player.sendMessage(new TextComponentString(
                    LastDayText.skippingDaysBlue(blueDays.toString())));
        }
        else {
            // La suite (téléportation + show) est pilotée par le serveur
            running = false;
        }
    }

    private static void updateNormal(Minecraft mc) {

        applyShake(mc, mainShake());
        sendSkipMessage(mc);

        if (tick >= maxTick) {

            running = false;

            PacketHandler.INSTANCE.sendToServer(
                    new PacketTeleportLastDay()
            );
        }
    }

    // Intensité de l'animation principale : monte de 0 à MAX_SHAKE en 4 secondes
    private static float mainShake() {
        float progress = Math.min(1F, tick / (float) maxTick);
        return progress * progress * MAX_SHAKE;
    }

    private static void applyShake(Minecraft mc, float intensity) {

        mc.player.rotationYaw +=
                (mc.world.rand.nextFloat() - 0.5F) * intensity;

        mc.player.rotationPitch +=
                (mc.world.rand.nextFloat() - 0.5F) * intensity;

        // Évite que la vue se retourne si le tremblement dure longtemps
        mc.player.rotationPitch = MathHelper.clamp(mc.player.rotationPitch, -90F, 90F);
    }

    private static void sendSkipMessage(Minecraft mc) {

        if (tick < nextMessageTick)
            return;

        mc.player.playSound(
                SoundEvents.BLOCK_COMPARATOR_CLICK,
                2F,
                1.0F
        );

        mc.player.sendMessage(
                new TextComponentString(
                        TextFormatting.DARK_RED +
                                LastDayText.skippingDays(skippedDays)
                )
        );

        skippedDays *= 2;

        // Accélération progressive
        if (interval > 1) {
            interval--;
        }

        nextMessageTick += interval;
    }
}