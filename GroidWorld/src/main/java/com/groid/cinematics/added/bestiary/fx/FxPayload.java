/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.bestiary.fx;

import com.groid.cinematics.added.bestiary.v21.codec.StreamCodec;
import com.groid.cinematics.added.bestiary.v21.custom.CustomPacketPayload;
import java.util.function.Consumer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

public record FxPayload(byte kind, Vec3 a, Vec3 b, float f1, float f2, int seed, int owner) implements CustomPacketPayload
{
    public static final byte BOLT = 0;
    public static final byte WARN = 1;
    public static final byte SCORCH = 2;
    public static final byte IMPACT = 3;
    public static final byte CRACK = 4;
    public static final byte WAVE = 5;
    public static final byte BURST = 7;
    public static final CustomPacketPayload.Type<FxPayload> TYPE = new CustomPacketPayload.Type(new ResourceLocation("bestiary", "fx"));
    public static final StreamCodec<FriendlyByteBuf, FxPayload> CODEC = StreamCodec.of((buf, p) -> {
        buf.writeByte((int)p.kind);
        FxPayload.vec(buf, p.a);
        FxPayload.vec(buf, p.b);
        buf.writeFloat(p.f1);
        buf.writeFloat(p.f2);
        buf.writeInt(p.seed);
        buf.writeVarInt(p.owner + 1);
    }, buf -> new FxPayload(buf.readByte(), FxPayload.vec(buf), FxPayload.vec(buf), buf.readFloat(), buf.readFloat(), buf.readInt(), buf.readVarInt() - 1));
    public static Consumer<FxPayload> CLIENT = p -> {};

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private static void vec(FriendlyByteBuf buf, Vec3 v) {
        buf.writeDouble(v.x);
        buf.writeDouble(v.y);
        buf.writeDouble(v.z);
    }

    private static Vec3 vec(FriendlyByteBuf buf) {
        return new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
    }
}

