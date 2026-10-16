package fr.ichigo556.lastday.client;

import fr.ichigo556.lastday.LastDayText;
import fr.ichigo556.lastday.network.PacketHandler;
import fr.ichigo556.lastday.network.PacketTeleportLastDay;
import net.minecraft.client.Minecraft;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;


public class TimeChangerAnimation {

    public static boolean running = false;

    private static int tick;

    private static int maxTick = 80; //Au bout de 4 secondes, on va téléporter le joueur

    private static long skippedDays;

    private static int interval;
    private static int nextMessageTick;

    private static float shakeIntensity;

    public static void start() {


        running = true;

        tick = 0;
        skippedDays = 1;

        shakeIntensity = 0.0F;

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

        if (mc.player != null) {

            float progress = tick / (float) maxTick;
            shakeIntensity = progress * progress * 24.0F;

            mc.player.rotationYaw +=
                    (mc.world.rand.nextFloat() - 0.5F) * shakeIntensity;

            mc.player.rotationPitch +=
                    (mc.world.rand.nextFloat() - 0.5F) * shakeIntensity;
        }

            if (tick >= nextMessageTick) {

                Minecraft.getMinecraft().player.playSound(
                        SoundEvents.BLOCK_COMPARATOR_CLICK,
                        2F,
                        1.0F
                );

                Minecraft.getMinecraft().player.sendMessage(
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

            if (tick >= maxTick) {

                running = false;

                PacketHandler.INSTANCE.sendToServer(

                        new PacketTeleportLastDay()

                );
            }

    }

}
