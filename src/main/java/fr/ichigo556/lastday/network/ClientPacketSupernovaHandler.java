package fr.ichigo556.lastday.network;

import fr.ichigo556.lastday.ModSounds;
import fr.ichigo556.lastday.client.ClientSupernova;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class ClientPacketSupernovaHandler implements IMessageHandler<PacketSupernova, IMessage> {

    @Override
    public IMessage onMessage(PacketSupernova message, MessageContext ctx) {
        Minecraft.getMinecraft().addScheduledTask(() -> {
            Minecraft mc = Minecraft.getMinecraft();
            mc.getSoundHandler().stopSounds();
            mc.getSoundHandler().playSound(
                    PositionedSoundRecord.getMusicRecord(ModSounds.SUPERNOVA)
            );
            ClientSupernova.start();
        });
        return null;
    }
}