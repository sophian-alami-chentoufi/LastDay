package fr.ichigo556.lastday.network;

import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class NoOpTimeChangerHandler implements IMessageHandler<PacketStartTimeChanger, IMessage> {
    @Override
    public IMessage onMessage(PacketStartTimeChanger message, MessageContext ctx) {
        return null;
    }
}