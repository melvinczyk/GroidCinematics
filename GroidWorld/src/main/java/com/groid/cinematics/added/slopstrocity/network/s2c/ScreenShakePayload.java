package com.groid.cinematics.added.slopstrocity.network.s2c;

import com.groid.cinematics.added.slopstrocity.api.vfx.ScreenShakeEffect;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** GROID: a Forge message in place of the NeoForge payload; the handler is the original's. */
public record ScreenShakePayload(BlockPos originPos, double range, float magnitude, float duration, float fadeOut) {
    public static void encode(ScreenShakePayload p, FriendlyByteBuf buf) {
        buf.writeBlockPos(p.originPos);
        buf.writeDouble(p.range);
        buf.writeFloat(p.magnitude);
        buf.writeFloat(p.duration);
        buf.writeFloat(p.fadeOut);
    }

    public static ScreenShakePayload decode(FriendlyByteBuf buf) {
        return new ScreenShakePayload(buf.readBlockPos(), buf.readDouble(), buf.readFloat(), buf.readFloat(), buf.readFloat());
    }

    public static void handle(ScreenShakePayload payload, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> run(payload)));
        ctx.get().setPacketHandled(true);
    }

    private static void run(ScreenShakePayload p) {
        new ScreenShakeEffect(p.originPos, p.range, p.magnitude, p.duration, p.fadeOut).enqueue(Minecraft.getInstance().level);
    }
}
