package fr.ichigo556.lastday.network;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;

public class PacketSyncLastDayTime implements IMessage {
    public long time;

    public PacketSyncLastDayTime() {}
    public PacketSyncLastDayTime(long time) { this.time = time; }

    @Override
    public void fromBytes(ByteBuf buf) { this.time = buf.readLong(); }

    @Override
    public void toBytes(ByteBuf buf) { buf.writeLong(this.time); }
}