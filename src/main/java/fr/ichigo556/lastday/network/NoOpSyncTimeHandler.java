package fr.ichigo556.lastday.network;

import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class NoOpSyncTimeHandler implements IMessageHandler<PacketSyncLastDayTime, IMessage> {
    @Override
    public IMessage onMessage(PacketSyncLastDayTime message, MessageContext ctx) {
        return null;
    }
}