package com.groid.cinematics.added.archaion.network.s2c;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import com.groid.cinematics.added.archaion.api.camera.ScreenShakeHandler;

public record CameraShakePacket(float intensity, int duration, float frequency) {
    public void encode(FriendlyByteBuf b) { b.writeFloat(intensity); b.writeInt(duration); b.writeFloat(frequency); }
    public static CameraShakePacket decode(FriendlyByteBuf b) { return new CameraShakePacket(b.readFloat(), b.readInt(), b.readFloat()); }

    public static void handle(CameraShakePacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> { ScreenShakeHandler.shakeLocal(p.intensity(), p.duration(), p.frequency()); }));
        ctx.get().setPacketHandled(true);
    }
}
