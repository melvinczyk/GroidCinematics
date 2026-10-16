// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.client.fx;

import com.groid.cinematics.openhand.paimon.wop.client.PaimonClientClock;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.ViewportEvent;

public final class PaimonCameraShakeClient {
   public static float STRENGTH = 0.82F;
   private static final List<PaimonCameraShakeClient.Pulse> PULSES = new ArrayList();

   private PaimonCameraShakeClient() {
   }

   public static void impact(Vec3 origin, float amount) {
      PULSES.add(new PaimonCameraShakeClient.Pulse(origin, amount, PaimonClientClock.now()));
      if (PULSES.size() > 12) {
         PULSES.remove(0);
      }

   }

   public static void camera(ViewportEvent.ComputeCameraAngles event) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player == null) {
         clear();
      } else {
         long now = PaimonClientClock.now();
         PULSES.removeIf((px) -> now - px.created > 520L);
         float intensity = 0.0F;
         double age = 0.0D;

         for(PaimonCameraShakeClient.Pulse p : PULSES) {
            double local = (double)(now - p.created) / 520.0D;
            float candidate = (float)((double)p.amount * (1.0D - local) * (1.0D - local) * Math.max(0.0D, 1.0D - mc.player.position().distanceTo(p.origin) / 44.0D));
            if (candidate > intensity) {
               intensity = candidate;
               age = local;
            }
         }

         intensity *= STRENGTH;
         event.setPitch(event.getPitch() + ((float)Math.sin(age * 34.0D) * 0.72F + (float)Math.sin(age * 81.0D) * 0.28F) * intensity);
         event.setYaw(event.getYaw() + ((float)Math.cos(age * 29.0D) * 0.64F + (float)Math.sin(age * 67.0D) * 0.21F) * intensity);
         event.setRoll(event.getRoll() + (float)Math.sin(age * 41.0D) * intensity * 0.32F);
      }
   }

   public static void clear() {
      PULSES.clear();
   }

   private static record Pulse(Vec3 origin, float amount, long created) {
   }
}
