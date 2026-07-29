package fr.ichigo556.lastday.network;

import fr.ichigo556.lastday.ModSounds;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketPlayLastDayMusic implements IMessage {

    public PacketPlayLastDayMusic() {}

    @Override
    public void fromBytes(ByteBuf buf) {}

    @Override
    public void toBytes(ByteBuf buf) {}

    public static class Handler implements IMessageHandler<PacketPlayLastDayMusic, IMessage> {

        @Override
        public IMessage onMessage(PacketPlayLastDayMusic message, MessageContext ctx) {

            Minecraft.getMinecraft().addScheduledTask(() -> {

                Minecraft mc = Minecraft.getMinecraft();

                mc.getSoundHandler().stopSounds();

                mc.getSoundHandler().playSound(
                        PositionedSoundRecord.getMusicRecord(ModSounds.RESETING)
                );

            });

            return null;
        }
    }
}
