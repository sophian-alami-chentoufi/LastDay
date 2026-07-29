package fr.ichigo556.lastday.network;

import fr.ichigo556.lastday.LastDay;
import fr.ichigo556.lastday.data.LastDayData;
import fr.ichigo556.lastday.handlers.EventHandler.TeleporterSimple;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketTeleportLastDay implements IMessage {

    public PacketTeleportLastDay() {

    }

    @Override
    public void fromBytes(ByteBuf buf) {

    }

    @Override
    public void toBytes(ByteBuf buf) {

    }

    public static class Handler implements IMessageHandler<PacketTeleportLastDay, IMessage> {

        @Override
        public IMessage onMessage(PacketTeleportLastDay message, MessageContext ctx) {

            LastDayData data = LastDayData.get(ctx.getServerHandler().player.world);

            EntityPlayerMP player = ctx.getServerHandler().player;

            player.getServerWorld().addScheduledTask(() -> {

                WorldServer world =
                        player.getServer().getWorld(LastDay.DIM_ID);

                player.changeDimension(
                        LastDay.DIM_ID,
                        new TeleporterSimple(world));

            });




            WorldServer lastDay = player.getServer().getWorld(LastDay.DIM_ID);

            return null;
        }
    }
}