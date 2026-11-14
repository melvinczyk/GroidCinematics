/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  io.netty.buffer.ByteBuf
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.FriendlyByteBuf
 */
package com.groid.cinematics.added.bestiary.v21.codec;

import com.groid.cinematics.added.bestiary.v21.codec.StreamCodec;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.IntFunction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;

public final class ByteBufCodecs {
    public static final StreamCodec<ByteBuf, Boolean> BOOL = StreamCodec.of((b, v) -> b.writeBoolean(v.booleanValue()), ByteBuf::readBoolean);
    public static final StreamCodec<ByteBuf, Byte> BYTE = StreamCodec.of((b, v) -> b.writeByte((int)v.byteValue()), ByteBuf::readByte);
    public static final StreamCodec<ByteBuf, Short> SHORT = StreamCodec.of((b, v) -> b.writeShort((int)v.shortValue()), ByteBuf::readShort);
    public static final StreamCodec<ByteBuf, Integer> INT = StreamCodec.of((b, v) -> b.writeInt(v.intValue()), ByteBuf::readInt);
    public static final StreamCodec<ByteBuf, Integer> VAR_INT = StreamCodec.of((b, v) -> ByteBufCodecs.f(b).writeVarInt(v.intValue()), b -> ByteBufCodecs.f(b).readVarInt());
    public static final StreamCodec<ByteBuf, Long> VAR_LONG = StreamCodec.of((b, v) -> ByteBufCodecs.f(b).writeVarLong(v.longValue()), b -> ByteBufCodecs.f(b).readVarLong());
    public static final StreamCodec<ByteBuf, Long> LONG = StreamCodec.of((b, v) -> b.writeLong(v.longValue()), ByteBuf::readLong);
    public static final StreamCodec<ByteBuf, Float> FLOAT = StreamCodec.of((b, v) -> b.writeFloat(v.floatValue()), ByteBuf::readFloat);
    public static final StreamCodec<ByteBuf, Double> DOUBLE = StreamCodec.of((b, v) -> b.writeDouble(v.doubleValue()), ByteBuf::readDouble);
    public static final StreamCodec<ByteBuf, String> STRING_UTF8 = StreamCodec.of((b, v) -> ByteBufCodecs.f(b).writeUtf(v), b -> ByteBufCodecs.f(b).readUtf());
    public static final StreamCodec<ByteBuf, byte[]> BYTE_ARRAY = StreamCodec.of((b, v) -> ByteBufCodecs.f(b).writeByteArray(v), b -> ByteBufCodecs.f(b).readByteArray());
    public static final StreamCodec<ByteBuf, CompoundTag> COMPOUND_TAG = StreamCodec.of((b, v) -> ByteBufCodecs.f(b).writeNbt(v), b -> ByteBufCodecs.f(b).readNbt());

    private ByteBufCodecs() {
    }

    private static FriendlyByteBuf f(ByteBuf b) {
        FriendlyByteBuf f;
        return b instanceof FriendlyByteBuf ? (f = (FriendlyByteBuf)b) : new FriendlyByteBuf(b);
    }

    public static StreamCodec<ByteBuf, String> stringUtf8(int max) {
        return StreamCodec.of((b, v) -> ByteBufCodecs.f(b).writeUtf(v, max), b -> ByteBufCodecs.f(b).readUtf(max));
    }

    public static <B extends ByteBuf, V> StreamCodec.CodecOperation<B, V, List<V>> list() {
        return c -> ByteBufCodecs.collection(ArrayList::new, c);
    }

    public static <B extends ByteBuf, V, C extends Collection<V>> StreamCodec<B, C> collection(IntFunction<C> make, StreamCodec<? super B, V> c) {
        return StreamCodec.<B, C>of((b, list) -> {
            ByteBufCodecs.f(b).writeVarInt(list.size());
            for (V v : list) {
                c.encode(b, v);
            }
        }, b -> {
            int n = ByteBufCodecs.f(b).readVarInt();
            C out = make.apply(n);
            for (int i = 0; i < n; ++i) {
                out.add(c.decode(b));
            }
            return out;
        });
    }
}

