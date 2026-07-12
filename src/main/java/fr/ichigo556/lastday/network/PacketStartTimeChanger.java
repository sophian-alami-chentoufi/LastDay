package fr.ichigo556.lastday.network;

import fr.ichigo556.lastday.client.TimeChangerAnimation;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketStartTimeChanger implements IMessage {

    public PacketStartTimeChanger() {

    }

    @Override
    public void fromBytes(ByteBuf buf) {

    }

    @Override
    public void toBytes(ByteBuf buf) {

    }

    public static class Handler implements IMessageHandler<PacketStartTimeChanger, IMessage> {

        @Override
        public IMessage onMessage(PacketStartTimeChanger message, MessageContext ctx) {

            Minecraft.getMinecraft().addScheduledTask(() -> {

                TimeChangerAnimation.start();

            });

            return null;
        }
    }
}