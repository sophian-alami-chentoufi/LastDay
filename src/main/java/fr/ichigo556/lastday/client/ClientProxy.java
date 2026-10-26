package fr.ichigo556.lastday.client;

import fr.ichigo556.lastday.CommonProxy;
import fr.ichigo556.lastday.entity.LastEntity;
import fr.ichigo556.lastday.network.*;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.relauncher.Side;

public class ClientProxy extends CommonProxy {

    public static boolean renderRegistered = false;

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

        PacketHandler.INSTANCE.registerMessage(
                ClientPacketPlayBossMusicHandler.class,
                PacketPlayBossMusic.class,
                4,
                Side.CLIENT);

        PacketHandler.INSTANCE.registerMessage(
                ClientPacketSupernovaHandler.class,
                PacketSupernova.class,
                5,
                Side.CLIENT);
    }

    @Override
    public void registerEntityRenders() {
        RenderingRegistry.registerEntityRenderingHandler(
                LastEntity.class,
                RenderLastEntity::new
        );
        renderRegistered = true;
    }
}