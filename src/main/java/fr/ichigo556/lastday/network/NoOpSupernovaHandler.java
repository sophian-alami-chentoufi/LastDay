package fr.ichigo556.lastday.network;

import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class NoOpSupernovaHandler implements IMessageHandler<PacketSupernova, IMessage> {
    @Override
    public IMessage onMessage(PacketSupernova message, MessageContext ctx) {
        return null;
    }
}