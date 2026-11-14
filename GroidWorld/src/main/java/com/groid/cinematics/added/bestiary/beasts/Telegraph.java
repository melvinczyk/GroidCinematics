/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  io.netty.buffer.ByteBuf
 *  net.minecraft.resources.ResourceLocation
 */
package com.groid.cinematics.added.bestiary.beasts;

import com.groid.cinematics.added.bestiary.v21.codec.StreamCodec;
import com.groid.cinematics.added.bestiary.v21.custom.CustomPacketPayload;
import io.netty.buffer.ByteBuf;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceLocation;

public record Telegraph(int shape, double x, double y, double z, float yaw, float a, float b, int ticks, int colour) implements CustomPacketPayload
{
    public static final CustomPacketPayload.Type<Telegraph> TYPE = new CustomPacketPayload.Type(new ResourceLocation("bestiary", "telegraph"));
    public static final StreamCodec<ByteBuf, Telegraph> STREAM_CODEC = StreamCodec.of((buf, t) -> {
        buf.writeByte(t.shape);
        buf.writeDouble(t.x);
        buf.writeDouble(t.y);
        buf.writeDouble(t.z);
        buf.writeFloat(t.yaw);
        buf.writeFloat(t.a);
        buf.writeFloat(t.b);
        buf.writeShort(t.ticks);
        buf.writeInt(t.colour);
    }, buf -> new Telegraph(buf.readByte(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readShort(), buf.readInt()));
    public static Consumer<Telegraph> CLIENT = t -> {};

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

