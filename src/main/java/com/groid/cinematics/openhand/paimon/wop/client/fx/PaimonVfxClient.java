// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.client.fx;

import com.groid.cinematics.openhand.paimon.wop.client.PaimonClientEvents;
import com.groid.cinematics.openhand.paimon.wop.client.fx.entropy.PaimonCeremonyClient;
import com.groid.cinematics.openhand.paimon.wop.client.fx.entropy.PaimonEntropyDriver;
import com.groid.cinematics.openhand.paimon.wop.client.fx.entropy.PaimonEntropyRenderer;
import com.groid.cinematics.openhand.paimon.wop.network.PaimonFxS2C;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;

public final class PaimonVfxClient {
   private static final double MAX_DISTANCE_SQR = 78400.0D;
   private static final Map<PaimonVfxClient.Key, PaimonFxCast> CASTS = new LinkedHashMap();
   private static final int MOVE_COUNT = 12;

   private PaimonVfxClient() {
   }

   public static void accept(PaimonFxS2C packet) {
      PaimonClientEvents.ensureWorld();
      Minecraft mc = Minecraft.getInstance();
      if (mc.level != null && mc.level.dimension().location().equals(packet.dimension())) {
         if (packet.operation() == 2) {
            CASTS.keySet().removeIf((keyx) -> keyx.owner.equals(packet.bossUuid()));
            PaimonUltimateShaderClient.stopOwner(packet.bossUuid());
            PaimonGhostModelClient.clearOwner(packet.bossUuid());
         } else {
            PaimonEntropyRenderer.prepareWorld(mc.level);
            PaimonVfxClient.Key key = new PaimonVfxClient.Key(packet.bossUuid(), packet.effectId());
            if (packet.operation() == 1) {
               CASTS.remove(key);
            } else if (packet.move() >= 0 && packet.move() < 12 && packet.cue() >= 0 && packet.cue() <= 5 && packet.duration() >= 1 && packet.duration() <= 2200 && packet.age() >= 0 && packet.age() <= packet.duration() && finite(packet.from()) && finite(packet.to()) && Float.isFinite(packet.radius()) && !(packet.radius() < 0.0F) && !(packet.radius() > 96.0F)) {
               PaimonFxCast existing = (PaimonFxCast)CASTS.get(key);
               if (existing != null) {
                  existing.update(packet);
               } else {
                  CASTS.put(key, new PaimonFxCast(packet));
                  if (packet.cue() == 2 && packet.age() < 4) {
                     PaimonCameraShakeClient.impact(packet.from(), Math.min(0.7F, 0.1F + packet.radius() * 0.028F));
                  }
               }

               PaimonEntropyRenderer.ensureRegistered();
            }
         }
      }
   }

   private static boolean finite(Vec3 point) {
      return Double.isFinite(point.x) && Double.isFinite(point.y) && Double.isFinite(point.z);
   }

   public static void render(RenderLevelStageEvent event) {
      PaimonEntropyDriver.render(event);
   }

   public static void prune() {
      CASTS.values().removeIf((c) -> c.expired() || c.age() >= (double)c.packet().duration());
   }

   public static boolean hasCasts() {
      return !CASTS.isEmpty();
   }

   public static List<PaimonFxCast> snapshot() {
      prune();
      return List.copyOf(CASTS.values());
   }

   public static void clear() {
      CASTS.clear();
      PaimonCeremonyClient.clear();
      PaimonEntropyRenderer.release();
      PaimonUltimateShaderClient.clear();
      PaimonGhostModelClient.clear();
   }

   private static record Key(UUID owner, int serial) {
   }
}
