package fr.ichigo556.lastday.network;

import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class NoOpBossMusicHandler implements IMessageHandler<PacketPlayBossMusic, IMessage> {
    @Override
    public IMessage onMessage(PacketPlayBossMusic message, MessageContext ctx) {
        return null;
    }
}