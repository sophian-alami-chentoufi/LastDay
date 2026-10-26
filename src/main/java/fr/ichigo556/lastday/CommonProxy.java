package fr.ichigo556.lastday;

import fr.ichigo556.lastday.network.*;
import net.minecraftforge.fml.relauncher.Side;

public class CommonProxy {
    public void registerMessages() {
        PacketHandler.INSTANCE.registerMessage(
                NoOpTimeChangerHandler.class,
                PacketStartTimeChanger.class,
                0,
                Side.CLIENT);

        PacketHandler.INSTANCE.registerMessage(
                PacketTeleportLastDay.Handler.class,
                PacketTeleportLastDay.class,
                1,
                Side.SERVER);

        PacketHandler.INSTANCE.registerMessage(
                NoOpMusicHandler.class,
                PacketPlayLastDayMusic.class,
                2,
                Side.CLIENT);

        PacketHandler.INSTANCE.registerMessage(
                NoOpSyncTimeHandler.class,
                PacketSyncLastDayTime.class,
                3,
                Side.CLIENT);

        PacketHandler.INSTANCE.registerMessage(
                NoOpBossMusicHandler.class,
                PacketPlayBossMusic.class,
                4,
                Side.CLIENT);

        PacketHandler.INSTANCE.registerMessage(
                NoOpSupernovaHandler.class,
                PacketSupernova.class,
                5,
                Side.CLIENT);

    }


    public void registerEntityRenders() {}
}