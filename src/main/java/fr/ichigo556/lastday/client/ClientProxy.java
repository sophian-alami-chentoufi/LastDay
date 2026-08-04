package fr.ichigo556.lastday.client;

import fr.ichigo556.lastday.CommonProxy;
import fr.ichigo556.lastday.network.*;
import net.minecraftforge.fml.relauncher.Side;

public class ClientProxy extends CommonProxy {
    @Override
    public void registerMessages() {
        PacketHandler.INSTANCE.registerMessage(
                PacketStartTimeChangerHandler.class,
                PacketStartTimeChanger.class,
                0,
                Side.CLIENT);

        PacketHandler.INSTANCE.registerMessage(
                PacketTeleportLastDay.Handler.class,
                PacketTeleportLastDay.class,
                1,
                Side.SERVER);

        PacketHandler.INSTANCE.registerMessage(
                ClientPacketPlayLastDayMusicHandler.class,
                PacketPlayLastDayMusic.class,
                2,
                Side.CLIENT);

        PacketHandler.INSTANCE.registerMessage(
                PacketSyncLastDayTimeHandler.class,
                PacketSyncLastDayTime.class,
                3,
                Side.CLIENT);
    }
}