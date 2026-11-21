package com.groid.cinematics.added.warden.network;

import com.groid.cinematics.added.warden.client.ClientFightEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

public final class ClientPacketHandler {
   public static void handleShake(ScreenShakePacket pkt) {
      Player player = Minecraft.getInstance().player;
      if (player != null) {
         double dist = Math.sqrt(player.distanceToSqr(pkt.x, pkt.y, pkt.z));
         if (!(dist > (double)pkt.radius)) {
            float falloff = 1.0F - (float)(dist / (double)pkt.radius) * 0.75F;
            ClientFightEffects.addScreenShake(pkt.strength * falloff, pkt.duration);
         }
      }
   }

   private ClientPacketHandler() {
   }
}
