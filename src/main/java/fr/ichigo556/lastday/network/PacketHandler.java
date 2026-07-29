package fr.ichigo556.lastday.network;

import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

public class PacketHandler {

    public static final SimpleNetworkWrapper INSTANCE =
            NetworkRegistry.INSTANCE.newSimpleChannel("lastday");

    public static void register() {

        INSTANCE.registerMessage(
                PacketStartTimeChangerHandler.class,
                PacketStartTimeChanger.class,
                0,
                Side.CLIENT);

        INSTANCE.registerMessage(
                PacketTeleportLastDay.Handler.class,
                PacketTeleportLastDay.class,
                1,
                Side.SERVER);
        INSTANCE.registerMessage(
                PacketPlayLastDayMusic.Handler.class,
                PacketPlayLastDayMusic.class,
                2,
                Side.CLIENT
        );
    }
}