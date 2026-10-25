// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.client.fx;

import com.groid.cinematics.openhand.paimon.wop.client.PaimonClientClock;
import com.groid.cinematics.openhand.paimon.wop.network.PaimonArenaS2C;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ViewportEvent;

public final class PaimonArenaClient {
   private static final Map<UUID, PaimonArenaClient.Arena> ARENAS = new LinkedHashMap();
   private static long stageFlash;
   private static long impactFlash;
   private static int flashStage;
   private static float impactStrength;

   private PaimonArenaClient() {
   }

   public static void accept(PaimonArenaS2C packet) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level != null && mc.level.dimension().location().equals(packet.dimension()) && finite(packet.center()) && !(packet.radius() < 12.0F) && !(packet.radius() > 192.0F) && packet.stage() >= 0 && packet.stage() <= 5) {
         PaimonArenaClient.Arena old = (PaimonArenaClient.Arena)ARENAS.get(packet.bossUuid());
         if (!packet.active()) {
            ARENAS.remove(packet.bossUuid());
         } else {
            ARENAS.put(packet.bossUuid(), new PaimonArenaClient.Arena(packet, PaimonClientClock.now()));
            if (old == null || old.packet.stage() != packet.stage()) {
               stageFlash = PaimonClientClock.now();
               flashStage = packet.stage();
               impact(packet.center(), packet.stage() >= 3 ? 0.72F : 0.38F);
            }

         }
      }
   }

   public static void tick() {
      Minecraft mc = Minecraft.getInstance();
      long now = PaimonClientClock.now();
      ARENAS.values().removeIf((a) -> mc.level == null || !mc.level.dimension().location().equals(a.packet.dimension()) || now - a.received > 3500L);
   }

   public static void impact(Vec3 origin, float strength) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null && !(mc.player.position().distanceTo(origin) > 48.0D)) {
         impactFlash = PaimonClientClock.now();
         impactStrength = Math.max(impactStrength, Math.min(1.0F, strength));
      }
   }

   public static void render(RenderLevelStageEvent event) {
   }

   public static void fog(ViewportEvent.ComputeFogColor event) {
      PaimonArenaClient.Arena arena = nearest(event.getCamera().getPosition());
      if (arena != null) {
         boolean domain = arena.packet.stage() == 5;
         float strength = strength(arena.packet, event.getCamera().getPosition()) * (domain ? 0.42F : (arena.packet.stage() >= 3 ? 0.34F : 0.22F));
         // GROID: from his second phase (only the True Paimon's, his second shape) the air is gem dust's indigo, not red
         float red = domain ? 0.13F : (arena.packet.stage() >= 3 ? 0.1F : 0.22F);
         float green = domain ? 0.11F : (arena.packet.stage() >= 3 ? 0.09F : 0.025F);
         float blue = domain ? 0.4F : (arena.packet.stage() >= 3 ? 0.34F : 0.035F);
         event.setRed(event.getRed() * (1.0F - strength) + red * strength);
         event.setGreen(event.getGreen() * (1.0F - strength) + green * strength);
         event.setBlue(event.getBlue() * (1.0F - strength) + blue * strength);
      }
   }

   public static void overlay(GuiGraphics gui) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null && !mc.options.hideGui && !ARENAS.isEmpty()) {
         PaimonArenaClient.Arena arena = nearest(mc.player.position());
         if (arena != null) {
            float live = strength(arena.packet, mc.player.position());
            if (!(live <= 0.0F)) {
               int w = gui.guiWidth();
               int h = gui.guiHeight();
               int edge = (int)(18.0F * live);
               gui.fill(0, 0, w, 3, -1724773871);
               gui.fill(0, h - 3, w, h, -1724773871);
               gui.fill(0, 3, edge, h - 3, 605750539);
               gui.fill(w - edge, 3, w, h - 3, 605750539);
               long now = PaimonClientClock.now();
               long impactAge = now - impactFlash;
               if (impactAge < 320L) {
                  float fade = (1.0F - (float)impactAge / 320.0F) * impactStrength;
                  int alpha = (int)(Math.min(0.22F, fade * 0.22F) * 255.0F);
                  int rgb = arena.packet.stage() >= 3 ? 9049677 : 10820115;
                  gui.fill(0, 0, w, h, alpha << 24 | rgb);
               } else {
                  impactStrength = 0.0F;
               }

               long titleAge = now - stageFlash;
               if (titleAge < 2600L && flashStage > 0 && flashStage != 3) {
                  float fade = (float)Math.min(1.0D, Math.min((double)titleAge / 260.0D, (double)(2600L - titleAge) / 480.0D));
                  String key = flashStage == 1 ? "ui.groidcinematics.arena_descends" : (flashStage == 2 ? "ui.groidcinematics.silence" : (flashStage == 5 ? "ui.groidcinematics.kings_domain" : "ui.groidcinematics.phase_two"));
                  Component title = Component.translatable(key);
                  int color = (int)(fade * 255.0F) << 24 | 16765802;
                  gui.drawCenteredString(mc.font, title, w / 2, 38, color);
                  int line = (int)((float)Math.min(150, mc.font.width(title) + 44) * fade);
                  gui.fill(w / 2 - line, 52, w / 2 + line, 53, (int)(fade * 190.0F) << 24 | 12064549);
               }

            }
         }
      }
   }

   private static PaimonArenaClient.Arena nearest(Vec3 at) {
      PaimonArenaClient.Arena best = null;
      double distance = Double.MAX_VALUE;

      for(PaimonArenaClient.Arena arena : ARENAS.values()) {
         double candidate = arena.packet.center().distanceToSqr(at);
         if (candidate < distance) {
            distance = candidate;
            best = arena;
         }
      }

      return best;
   }

   private static float strength(PaimonArenaS2C p, Vec3 at) {
      double distance = at.subtract(p.center()).horizontalDistance();
      return (float)Math.max(0.0D, Math.min(1.0D, 1.0D - (distance - (double)p.radius() + 6.0D) / 18.0D));
   }

   private static boolean finite(Vec3 p) {
      return Double.isFinite(p.x) && Double.isFinite(p.y) && Double.isFinite(p.z);
   }

   public static void clear() {
      ARENAS.clear();
      impactFlash = 0L;
      stageFlash = 0L;
      impactStrength = 0.0F;
   }

   private static record Arena(PaimonArenaS2C packet, long received) {
   }
}
