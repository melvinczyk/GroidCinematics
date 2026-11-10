package com.groid.cinematics.added.soulslike.cinder.script;

import com.groid.cinematics.added.soulslike.cinder.CinderBossEntity;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class Sel {
   private final Sel.Pool pool;
   private double minDist = 0.0D;
   private double maxDist = Double.MAX_VALUE;
   private final List<String> gamemodes = new ArrayList();
   private final List<Object[]> scores = new ArrayList();
   private final List<String> tags = new ArrayList();
   private int limit = Integer.MAX_VALUE;
   private String sort = "arbitrary";

   private Sel(Sel.Pool pool) {
      this.pool = pool;
   }

   public static Sel players() {
      return new Sel(Sel.Pool.PLAYERS);
   }

   public static Sel awTargets() {
      return new Sel(Sel.Pool.AW_TARGETS);
   }

   public static Sel watchers() {
      return new Sel(Sel.Pool.WATCHERS);
   }

   public Sel dist(double min, double max) {
      this.minDist = min;
      this.maxDist = max;
      return this;
   }

   public Sel gm(String mode) {
      this.gamemodes.add(mode);
      return this;
   }

   public Sel score(String objective, int lo, int hi) {
      this.scores.add(new Object[]{objective, lo, hi});
      return this;
   }

   public Sel tag(String tag) {
      this.tags.add(tag);
      return this;
   }

   public Sel limit(int n) {
      this.limit = n;
      return this;
   }

   public Sel sort(String s) {
      this.sort = s;
      return this;
   }

   public Sel nearest1() {
      this.sort = "nearest";
      this.limit = 1;
      return this;
   }

   public List<Entity> find(CinderScript script) {
      Vec3 at = script.contextPos();
      Entity self = script.owner();
      double reach = Math.min(this.maxDist, 512.0D);
      List<Entity> out = new ArrayList();
      AABB box = (new AABB(at, at)).inflate(reach);
      switch (this.pool) {
         case PLAYERS:
            out.addAll(CinderBossEntity.fightersIn(self.level(), box, (e) -> e != self));
            break;
         case WATCHERS:
            out.addAll(self.level().getEntitiesOfClass(CinderBossEntity.class, box, CinderBossEntity::isWatcher));
            break;
         case AW_TARGETS:
            out.addAll(self.level().getEntities((Entity)null, box, (e) -> {
               if (e instanceof Player p) {
                  if (CinderBossEntity.canFight(p)) {
                     return true;
                  }
               }

               if (e.getType() != EntityType.WARDEN) {
                  if (e != self && CinderBossEntity.isMobFighter(e)) {
                     if (!(e instanceof CinderBossEntity)) {
                        return true;
                     }

                     CinderBossEntity w = (CinderBossEntity)e;
                     if (!w.isWatcher()) {
                        return true;
                     }
                  }

                  if (e instanceof CinderBossEntity) {
                     CinderBossEntity boss = (CinderBossEntity)e;
                     if (boss.isWatcher() && boss.hitboxActive()) {
                        return true;
                     }
                  }

                  return false;
               } else {
                  return true;
               }
            }));
      }

      out.removeIf((e) -> !e.isAlive() || !this.matches(e, at));
      switch (this.sort) {
         case "nearest":
            out.sort(Comparator.comparingDouble((e) -> e.distanceToSqr(at)));
            break;
         case "furthest":
            out.sort(Comparator.comparingDouble((e) -> -e.distanceToSqr(at)));
            break;
         case "random":
            Collections.shuffle(out, new Random(self.level().random.nextLong()));
      }

      return (List<Entity>)(out.size() > this.limit ? new ArrayList(out.subList(0, this.limit)) : out);
   }

   private boolean matches(Entity e, Vec3 at) {
      double d = Math.sqrt(e.distanceToSqr(at));
      if (!(d < this.minDist) && !(d > this.maxDist)) {
         boolean mobFighter = !(e instanceof ServerPlayer) && CinderBossEntity.isMobFighter(e);
         Iterator var6 = this.gamemodes.iterator();

         while(true) {
            if (!var6.hasNext()) {
               for(Object[] s : this.scores) {
                  if (!FightScores.has(e, (String)s[0])) {
                     return false;
                  }

                  int v = FightScores.get(e, (String)s[0]);
                  if (v < (Integer)s[1] || v > (Integer)s[2]) {
                     return false;
                  }
               }

               for(String t : this.tags) {
                  boolean negate = t.startsWith("!");
                  if (FightScores.hasTag(e, negate ? t.substring(1) : t) == negate) {
                     return false;
                  }
               }

               return true;
            }

            String mode = (String)var6.next();
            if (!mobFighter) {
               boolean negate = mode.startsWith("!");
               GameType want = GameType.byName(negate ? mode.substring(1) : mode, (GameType)null);
               GameType var10000;
               if (e instanceof ServerPlayer) {
                  ServerPlayer sp = (ServerPlayer)e;
                  var10000 = sp.gameMode.getGameModeForPlayer();
               } else {
                  var10000 = null;
               }

               GameType have = var10000;
               if (negate) {
                  if (have == want) {
                     break;
                  }
               } else if (have != want) {
                  break;
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static enum Pool {
      PLAYERS,
      AW_TARGETS,
      WATCHERS;

      // $FF: synthetic method
      private static Sel.Pool[] $values() {
         return new Sel.Pool[]{PLAYERS, AW_TARGETS, WATCHERS};
      }
   }
}
