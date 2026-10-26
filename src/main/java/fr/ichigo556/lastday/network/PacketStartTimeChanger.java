package fr.ichigo556.lastday.network;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;

public class PacketStartTimeChanger implements IMessage {

    public boolean finale;

    public PacketStartTimeChanger() {}

    public PacketStartTimeChanger(boolean finale) {
        this.finale = finale;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.finale = buf.readBoolean();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeBoolean(this.finale);
    }
}