package com.groid.cinematics.added.soulslike.cinder;

import com.groid.cinematics.added.soulslike.cinder.script.CinderScript;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

public final class BossMusic {
   public static final double RANGE = 64.0D;
   private final Map<UUID, BossMusic.Playing> playing = new HashMap();

   public boolean isListening(UUID player) {
      return this.playing.containsKey(player);
   }

   public static boolean eligible(ServerPlayer player, Vec3 center, boolean active) {
      return active && player.isAlive() && !player.hasDisconnected() && player.position().distanceToSqr(center) <= 4096.0D;
   }

   public void sync(ServerLevel level, Vec3 center, boolean active, Function<ServerPlayer, String> trackFor) {
      this.sync(level, active, (p) -> eligible(p, center, true), trackFor);
   }

   public void sync(ServerLevel level, boolean active, Predicate<ServerPlayer> inRange, Function<ServerPlayer, String> trackFor) {
      long now = level.getGameTime();
      Set<UUID> eligible = new HashSet();
      if (active) {
         for(ServerPlayer player : level.players()) {
            if (player.isAlive() && !player.hasDisconnected() && inRange.test(player)) {
               String track = (String)trackFor.apply(player);
               if (track != null && !track.isBlank()) {
                  eligible.add(player.getUUID());
                  BossMusic.Playing old = (BossMusic.Playing)this.playing.get(player.getUUID());
                  if (old != null && old.track.equals(track)) {
                     if (now >= old.restartAt) {
                        stop(player, track);
                        play(player, track);
                        this.playing.put(player.getUUID(), new BossMusic.Playing(track, now + (long)duration(track)));
                     }
                  } else {
                     if (old != null) {
                        stop(player, old.track);
                     }

                     player.connection.send(new ClientboundStopSoundPacket((ResourceLocation)null, SoundSource.MUSIC));
                     play(player, track);
                     this.playing.put(player.getUUID(), new BossMusic.Playing(track, now + (long)duration(track)));
                  }
               }
            }
         }
      }

      for(UUID id : Set.copyOf(this.playing.keySet())) {
         if (!eligible.contains(id)) {
            ServerPlayer player = level.getServer().getPlayerList().getPlayer(id);
            BossMusic.Playing old = (BossMusic.Playing)this.playing.remove(id);
            if (player != null) {
               stop(player, old.track);
            }
         }
      }

   }

   public void release() {
      this.playing.clear();
   }

   public void clear(ServerLevel level) {
      for(Map.Entry<UUID, BossMusic.Playing> entry : Map.copyOf(this.playing).entrySet()) {
         ServerPlayer player = level.getServer().getPlayerList().getPlayer((UUID)entry.getKey());
         if (player != null) {
            stop(player, ((BossMusic.Playing)entry.getValue()).track);
         }
      }

      this.playing.clear();
   }

   /** GROID: no music in the ported fights (the track events are not registered), so nothing is played. */
   private static void play(ServerPlayer player, String track) {
   }

   private static void stop(ServerPlayer player, String track) {
      player.connection.send(new ClientboundStopSoundPacket(new ResourceLocation("groidcinematics", track), SoundSource.MUSIC));
   }

   private static int duration(String track) {
      short var10000;
      switch (track) {
         case "slb.nl.music.2":
            var10000 = 1998;
            break;
         case "slb.te.music.1":
            var10000 = 441;
            break;
         case "slb.te.music.2":
            var10000 = 4612;
            break;
         case "slb.te.music.3":
            var10000 = 3180;
            break;
         case "slb.te.music.4":
            var10000 = 424;
            break;
         default:
            var10000 = 6000;
      }

      return var10000;
   }

   private static record Playing(String track, long restartAt) {
   }
}
