package fr.ichigo556.lastday.network;

import fr.ichigo556.lastday.client.TimeChangerAnimation;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class PacketStartTimeChangerHandler implements IMessageHandler<PacketStartTimeChanger, IMessage> {

    @Override
    public IMessage onMessage(PacketStartTimeChanger message, MessageContext ctx) {

        Minecraft.getMinecraft().addScheduledTask(() -> TimeChangerAnimation.start(message.finale));

        return null;
    }
}