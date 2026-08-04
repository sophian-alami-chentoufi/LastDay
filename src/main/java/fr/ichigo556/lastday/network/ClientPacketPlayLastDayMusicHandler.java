package fr.ichigo556.lastday.network;

import fr.ichigo556.lastday.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class ClientPacketPlayLastDayMusicHandler implements IMessageHandler<PacketPlayLastDayMusic, IMessage> {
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