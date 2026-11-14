package com.groid.cinematics.added.warden.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public class ScreenShakePacket {
   public final double x;
   public final double y;
   public final double z;
   public final float radius;
   public final float strength;
   public final int duration;

   public ScreenShakePacket(double x, double y, double z, float radius, float strength, int duration) {
      this.x = x;
      this.y = y;
      this.z = z;
      this.radius = radius;
      this.strength = strength;
      this.duration = duration;
   }

   public static void encode(ScreenShakePacket pkt, FriendlyByteBuf buf) {
      buf.writeDouble(pkt.x);
      buf.writeDouble(pkt.y);
      buf.writeDouble(pkt.z);
      buf.writeFloat(pkt.radius);
      buf.writeFloat(pkt.strength);
      buf.writeVarInt(pkt.duration);
   }

   public static ScreenShakePacket decode(FriendlyByteBuf buf) {
      return new ScreenShakePacket(buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readFloat(), buf.readFloat(), buf.readVarInt());
   }

   public static void handle(ScreenShakePacket pkt, Supplier<NetworkEvent.Context> ctx) {
      ((NetworkEvent.Context)ctx.get()).enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPacketHandler.handleShake(pkt)));
      ((NetworkEvent.Context)ctx.get()).setPacketHandled(true);
   }
}
