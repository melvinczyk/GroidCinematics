// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.client.fx;

import com.groid.cinematics.openhand.paimon.wop.combat.MoveId;
import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class PaimonGhostModelClient {
   private static final int MAX_GHOSTS = 18;
   private static final double MAX_OFFSET_SQR = 5184.0D;
   private static final Map<PaimonGhostModelClient.Key, PaimonGhostModelClient.Ghost> GHOSTS = new LinkedHashMap();
   private static boolean renderingGhost;

   private PaimonGhostModelClient() {
   }

   public static boolean renderingGhost() {
      return renderingGhost;
   }

   public static void beginGhostRender() {
      renderingGhost = true;
   }

   public static void endGhostRender() {
      renderingGhost = false;
   }

   public static void observe(PaimonFxCast cast) {
      if (cast != null) {
         MoveId move = MoveId.decode(cast.packet().move());
         int cue = cast.cue();
         if (move == MoveId.PHANTOM_PROCESSION && (cue == 3 || cue == 4)) {
            PaimonGhostModelClient.Kind kind = PaimonGhostModelClient.Kind.PAIMON;
            int lifeTicks = cue == 4 ? 110 : 145;
            PaimonEntity owner = cast.owner();
            if (owner != null) {
               PaimonGhostModelClient.Key key = new PaimonGhostModelClient.Key(owner.getUUID(), cast.seed(), kind);
               if (!GHOSTS.containsKey(key)) {
                  long now = System.currentTimeMillis();
                  GHOSTS.put(key, new PaimonGhostModelClient.Ghost(owner.getUUID(), kind, cast.from(), cast.to(), cast.seed(), now, now + (long)lifeTicks * 50L));

                  while(GHOSTS.size() > 18) {
                     Iterator<PaimonGhostModelClient.Key> iterator = GHOSTS.keySet().iterator();
                     if (!iterator.hasNext()) {
                        break;
                     }

                     iterator.next();
                     iterator.remove();
                  }

               }
            }
         }
      }
   }

   public static List<PaimonGhostModelClient.GhostRender> rendersFor(PaimonEntity boss, float partialTick) {
      long now = System.currentTimeMillis();
      GHOSTS.entrySet().removeIf((entry) -> ((PaimonGhostModelClient.Ghost)entry.getValue()).expires <= now);
      if (GHOSTS.isEmpty()) {
         return List.of();
      } else {
         Vec3 bossRenderPos = new Vec3(Mth.lerp((double)partialTick, boss.xOld, boss.getX()), Mth.lerp((double)partialTick, boss.yOld, boss.getY()), Mth.lerp((double)partialTick, boss.zOld, boss.getZ()));
         List<PaimonGhostModelClient.GhostRender> result = new ArrayList();

         for(PaimonGhostModelClient.Ghost ghost : GHOSTS.values()) {
            if (ghost.owner.equals(boss.getUUID())) {
               double ageTicks = (double)(now - ghost.started) / 50.0D;
               double lifeTicks = Math.max(1.0D, (double)(ghost.expires - ghost.started) / 50.0D);
               double progress = Mth.clamp(ageTicks / lifeTicks, 0.0D, 1.0D);
               float fadeIn = (float)Mth.clamp(ageTicks / 10.0D, 0.0D, 1.0D);
               float fadeOut = (float)Mth.clamp((lifeTicks - ageTicks) / 22.0D, 0.0D, 1.0D);
               float alpha = fadeIn * fadeOut;
               if (!(alpha <= 0.01F)) {
                  double seedPhase = (double)Math.floorMod(ghost.seed, 360) * Math.PI / 180.0D;
                  double bob = Math.sin(ageTicks * 0.11D + seedPhase) * 0.13D;
                  double drift = ghost.kind == PaimonGhostModelClient.Kind.PAIMON ? Math.min(0.2D, progress * 0.2D) : Math.min(0.08D, progress * 0.08D);
                  Vec3 position = ghost.from.lerp(ghost.lookAt, drift).add(0.0D, bob, 0.0D);
                  Vec3 offset = position.subtract(bossRenderPos);
                  if (!(offset.lengthSqr() > 5184.0D)) {
                     Vec3 face = ghost.lookAt.subtract(position);
                     float yaw = (float)(Math.atan2(-face.x, face.z) * 180.0D / Math.PI);
                     float red = ghost.kind == PaimonGhostModelClient.Kind.PAIMON ? 1.0F : 0.82F;
                     float green = ghost.kind == PaimonGhostModelClient.Kind.PAIMON ? 0.07F : 0.025F;
                     float blue = ghost.kind == PaimonGhostModelClient.Kind.PAIMON ? 0.1F : 0.035F;
                     float spectralAlpha = alpha * (ghost.kind == PaimonGhostModelClient.Kind.PAIMON ? 0.31F : 0.23F);
                     float scale = ghost.kind == PaimonGhostModelClient.Kind.PAIMON ? 0.98F + (float)Math.sin(ageTicks * 0.16D + seedPhase) * 0.018F : 0.88F + (float)Math.sin(ageTicks * 0.12D + seedPhase) * 0.014F;
                     result.add(new PaimonGhostModelClient.GhostRender(offset, yaw, red, green, blue, spectralAlpha, scale));
                  }
               }
            }
         }

         result.sort(Comparator.comparingDouble((render) -> render.offset().lengthSqr()));
         return (List<PaimonGhostModelClient.GhostRender>)(result.size() > 12 ? new ArrayList(result.subList(0, 12)) : result);
      }
   }

   public static void clearOwner(UUID owner) {
      GHOSTS.keySet().removeIf((key) -> key.owner().equals(owner));
   }

   public static void clear() {
      GHOSTS.clear();
      renderingGhost = false;
   }

   private static final class Ghost {
      final UUID owner;
      final PaimonGhostModelClient.Kind kind;
      final Vec3 from;
      final Vec3 lookAt;
      final int seed;
      final long started;
      final long expires;

      Ghost(UUID owner, PaimonGhostModelClient.Kind kind, Vec3 from, Vec3 lookAt, int seed, long started, long expires) {
         this.owner = owner;
         this.kind = kind;
         this.from = from;
         this.lookAt = lookAt;
         this.seed = seed;
         this.started = started;
         this.expires = expires;
      }
   }

   public static record GhostRender(Vec3 offset, float yaw, float red, float green, float blue, float alpha, float scale) {
   }

   private static record Key(UUID owner, int seed, PaimonGhostModelClient.Kind kind) {
   }

   private static enum Kind {
      PAIMON,
      CULT;

      // $FF: synthetic method
      private static PaimonGhostModelClient.Kind[] $values() {
         return new PaimonGhostModelClient.Kind[]{PAIMON, CULT};
      }
   }
}
