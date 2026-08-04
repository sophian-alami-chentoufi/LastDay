package fr.ichigo556.lastday.network;

import fr.ichigo556.lastday.client.ClientLastDayTime;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class PacketSyncLastDayTimeHandler
        implements IMessageHandler<PacketSyncLastDayTime, IMessage> {

    @Override
    public IMessage onMessage(PacketSyncLastDayTime message, MessageContext ctx) {
        Minecraft.getMinecraft().addScheduledTask(() ->
                ClientLastDayTime.time = message.time);
        return null;
    }
}