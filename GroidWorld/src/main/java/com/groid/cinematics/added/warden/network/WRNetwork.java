package com.groid.cinematics.added.warden.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class WRNetwork {
   private static final String PROTOCOL_VERSION = "1";
   public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(new ResourceLocation("groidcinematics", "wr_main"), () -> "1", "1"::equals, "1"::equals);

   public static void register() {
      int id = 0;
      CHANNEL.registerMessage(id++, ScreenShakePacket.class, ScreenShakePacket::encode, ScreenShakePacket::decode, ScreenShakePacket::handle);
   }

   public static void sendShake(ServerLevel level, double x, double y, double z, double radius, float strength, int durationTicks) {
      CHANNEL.send(PacketDistributor.NEAR.with(() -> new PacketDistributor.TargetPoint(x, y, z, radius, level.dimension())), new ScreenShakePacket(x, y, z, (float)radius, strength, durationTicks));
   }

   private WRNetwork() {
   }
}
