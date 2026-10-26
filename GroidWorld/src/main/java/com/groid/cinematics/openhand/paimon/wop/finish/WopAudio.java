// Ported from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.finish;

import java.util.Locale;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

public final class WopAudio {
   private WopAudio() {
   }

   public static void play(Entity source, String id, float volume, float pitch, int gap) {
      if (source != null) {
         at(source, id, source.position(), volume, pitch, gap);
      }

   }

   public static void at(Entity source, String id, Vec3 pos, float volume, float pitch, int gap) {
      if (source != null && pos != null) {
         Level lvl = source.level();
         if (lvl instanceof ServerLevel) {
            ServerLevel level = (ServerLevel)lvl;
            if (Double.isFinite(pos.x) && Double.isFinite(pos.y) && Double.isFinite(pos.z)) {
               String key = "wop_audio_" + id;
               long now = level.getGameTime();
               if (now < source.getPersistentData().getLong(key)) {
                  return;
               }

               SoundEvent sound = SoundEvent.createVariableRangeEvent(new ResourceLocation("groidcinematics", "paimon." + id))   /* GROID: our copies of his sounds */;
               if (sound == null) {
                  return;
               }

               source.getPersistentData().putLong(key, now + (long)Math.max(1, gap));
               level.playSound((Player)null, pos.x, pos.y, pos.z, sound, source instanceof ServerPlayer ? SoundSource.PLAYERS : SoundSource.NEUTRAL, Math.max(0.0F, Math.min(2.5F, volume)), Math.max(0.5F, Math.min(2.0F, pitch)));
               return;
            }

            return;
         }
      }

   }

   public static void privateCue(ServerPlayer player, String id) {
      SoundEvent sound = SoundEvent.createVariableRangeEvent(new ResourceLocation("groidcinematics", "paimon." + id))   /* GROID: our copies of his sounds */;
      if (sound != null) {
         player.playNotifySound(sound, SoundSource.PLAYERS, 0.45F, 1.0F);
      }

   }

   public static void moveStart(Entity boss, String name) {
      String upper = name.toUpperCase(Locale.ROOT);
      String id = upper.contains("KNEEL") ? "edict" : (!upper.contains("FINAL") && !upper.contains("SENTENCE") ? (upper.contains("HORIZON") ? "beam_charge" : (upper.contains("COMET") ? "comet" : (upper.contains("HALO") ? "halo" : (upper.contains("PHANTOM") ? "phantom" : (!upper.contains("CLEAVE") && !upper.contains("SLASH") ? (upper.contains("RUSH") ? "rush" : (!upper.contains("STORM") && !upper.contains("RANCOR") ? (!upper.contains("SPEAR") && !upper.contains("LANCE") ? (upper.contains("BLAZING") ? "fire_cast" : (!upper.contains("THRONE") && !upper.contains("SLAM") ? "cast" : "slam_charge")) : "spear") : "storm")) : "blade_draw"))))) : "verdict");
      play(boss, id, 0.7F, 0.94F, 8);
   }

   public static void cast(Entity boss, float pitch) {
      play(boss, "cast", 0.48F, pitch, 8);
   }

   public static void impact(Entity boss, Vec3 pos) {
      at(boss, "impact", pos, 0.95F, 0.85F, 2);
   }
}
