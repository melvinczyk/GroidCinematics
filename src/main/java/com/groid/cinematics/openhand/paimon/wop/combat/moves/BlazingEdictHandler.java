// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.combat.moves;

import com.groid.cinematics.openhand.paimon.wop.finish.WopAudio;
import com.groid.cinematics.openhand.paimon.wop.combat.MoveId;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonBlockBreaking;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonHitboxes;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonMove;
import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class BlazingEdictHandler extends PaimonMove {
   private static final int FORM_START = 5;
   private static final int SLAM_START = 27;
   private static final int IMPACT_TICK = 49;
   private static final int WALL_GROW_TICKS = 12;
   private static final int MOVE_DURATION = 100;
   private static final int WALL_POST_MOVE_TICKS = 100;
   private static final int WALL_LIFE = 151;
   private static final double WALL_HALF_LENGTH_PHASE_ONE = 12.5D;
   private static final double WALL_HALF_LENGTH_PHASE_TWO = 15.5D;
   private static final double WALL_WIDTH_PHASE_ONE = 1.35D;
   private static final double WALL_WIDTH_PHASE_TWO = 1.65D;
   private static final double WALL_HEIGHT_PHASE_ONE = 5.8D;
   private static final double WALL_HEIGHT_PHASE_TWO = 7.2D;
   private static final float IMPACT_DAMAGE_PHASE_ONE = 13.0F;
   private static final float IMPACT_DAMAGE_PHASE_TWO = 16.5F;
   private static final float WALL_DAMAGE_PHASE_ONE = 5.2F;
   private static final float WALL_DAMAGE_PHASE_TWO = 6.7F;
   private static final Map<UUID, List<BlazingEdictHandler.Wall>> ACTIVE_WALLS = new ConcurrentHashMap();
   private Vec3 impact = Vec3.ZERO;
   private Vec3 facing = new Vec3(0.0D, 0.0D, 1.0D);
   private Vec3 swordOrigin = Vec3.ZERO;
   private Vec3 bladeGroundDir = new Vec3(0.0D, 0.0D, 1.0D);
   private int swordFx = -1;

   public BlazingEdictHandler(PaimonEntity boss) {
      super(boss, MoveId.HEAVENFALL_ARSENAL);
   }

   public static void tickPersistent(PaimonEntity boss) {
      List<BlazingEdictHandler.Wall> walls = (List)ACTIVE_WALLS.get(boss.getUUID());
      if (walls != null && !walls.isEmpty()) {
         if (boss.isAlive() && boss.state().fighting()) {
            Iterator<BlazingEdictHandler.Wall> iterator = walls.iterator();

            while(iterator.hasNext()) {
               BlazingEdictHandler.Wall wall = (BlazingEdictHandler.Wall)iterator.next();
               ++wall.age;
               if (wall.age >= wall.life) {
                  if (wall.fx >= 0) {
                     boss.effects().remove(wall.fx);
                  }

                  iterator.remove();
               } else if (wall.age % 5 == 0) {
                  damageWall(boss, wall);
               }
            }

            if (walls.isEmpty()) {
               ACTIVE_WALLS.remove(boss.getUUID());
            }

         } else {
            clearPersistent(boss);
         }
      }
   }

   public static void clearPersistent(PaimonEntity boss) {
      List<BlazingEdictHandler.Wall> walls = (List)ACTIVE_WALLS.remove(boss.getUUID());
      if (walls != null) {
         for(BlazingEdictHandler.Wall wall : walls) {
            if (wall.fx >= 0) {
               boss.effects().remove(wall.fx);
            }
         }

         walls.clear();
      }
   }

   protected void begin() {
      WopAudio.moveStart(this.boss, "BlazingEdictHandler");
      this.boss.getNavigation().stop();
      this.boss.setDeltaMovement(Vec3.ZERO);
      this.boss.animate(18);
      this.impact = this.ground(this.predictedTarget(0.46D)).add(0.0D, 0.05D, 0.0D);
      Vec3 delta = this.impact.subtract(this.boss.position());
      this.facing = new Vec3(delta.x, 0.0D, delta.z);
      if (this.facing.lengthSqr() < 1.0E-8D) {
         this.facing = new Vec3(0.0D, 0.0D, 1.0D);
      } else {
         this.facing = this.facing.normalize();
      }

      this.swordOrigin = this.boss.position().add(0.0D, 2.95D, 0.0D).add(this.facing.scale(0.62D));
      Vec3 blade = this.impact.subtract(this.swordOrigin);
      this.bladeGroundDir = new Vec3(blade.x, 0.0D, blade.z);
      if (this.bladeGroundDir.lengthSqr() < 1.0E-8D) {
         this.bladeGroundDir = this.facing;
      } else {
         this.bladeGroundDir = this.bladeGroundDir.normalize();
      }

      this.boss.face(this.facing);
   }

   protected void update() {
      this.boss.getNavigation().stop();
      this.boss.setDeltaMovement(Vec3.ZERO);
      this.boss.face(this.facing);
      if (this.tick == 5) {
         this.swordFx = this.boss.effects().add(MoveId.HEAVENFALL_ARSENAL, 4, this.swordOrigin, this.impact, this.boss.secondPhase() ? 14.5F : 12.5F, 52, 4200 + this.boss.getId());
         this.boss.level().playSound((Player)null, this.boss.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 1.55F, this.boss.secondPhase() ? 0.68F : 0.8F);
      }

      if (this.tick == 16) {
         this.boss.level().playSound((Player)null, this.boss.blockPosition(), SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.HOSTILE, 1.45F, this.boss.secondPhase() ? 0.62F : 0.74F);
      }

      if (this.tick == 27) {
         this.boss.animate(22);
         this.boss.level().playSound((Player)null, this.boss.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.95F, this.boss.secondPhase() ? 0.54F : 0.66F);
      }

      if (this.tick == 49) {
         if (this.swordFx >= 0) {
            this.boss.effects().remove(this.swordFx);
            this.swordFx = -1;
         }

         this.detonate();
         this.createWall();
      }

   }

   private void detonate() {
      double radius = this.boss.secondPhase() ? 4.15D : 3.55D;
      float damage = this.boss.secondPhase() ? 16.5F : 13.0F;
      this.clearHit();
      this.burst(this.impact.add(0.0D, 0.72D, 0.0D), radius, damage);
      this.pushOut(this.impact, radius + 1.5D, this.boss.secondPhase() ? 0.82D : 0.68D, this.boss.secondPhase() ? 0.28D : 0.2D);
      this.boss.effects().add(MoveId.HEAVENFALL_ARSENAL, 2, this.impact.add(0.0D, 0.68D, 0.0D), this.impact.add(0.0D, this.boss.secondPhase() ? 6.6D : 5.2D, 0.0D), this.boss.secondPhase() ? 4.15F : 3.55F, this.boss.secondPhase() ? 30 : 26, 5200 + this.boss.getId());
      this.boss.level().playSound((Player)null, this.boss.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, this.boss.secondPhase() ? 2.0F : 1.7F, this.boss.secondPhase() ? 0.54F : 0.66F);
   }

   private void createWall() {
      boolean phaseTwo = this.boss.secondPhase();
      double halfLength = phaseTwo ? 15.5D : 12.5D;
      double height = phaseTwo ? 7.2D : 5.8D;
      int life = 151;
      Vec3 center = PaimonHitboxes.ground(this.boss, this.impact).add(0.0D, 0.08D, 0.0D);
      Vec3 wallDir = this.bladeGroundDir;
      Vec3 a = PaimonHitboxes.ground(this.boss, center.subtract(wallDir.scale(halfLength))).add(0.0D, 0.08D, 0.0D);
      Vec3 b = PaimonHitboxes.ground(this.boss, center.add(wallDir.scale(halfLength))).add(0.0D, 0.08D, 0.0D);
      int fx = this.boss.effects().add(MoveId.HEAVENFALL_ARSENAL, 3, a, b, (float)height, life, 6100 + this.boss.getRandom().nextInt(8000));
      List<BlazingEdictHandler.Wall> walls = (List)ACTIVE_WALLS.computeIfAbsent(this.boss.getUUID(), (ignored) -> new ArrayList());
      walls.add(new BlazingEdictHandler.Wall(a, b, phaseTwo ? 1.65D : 1.35D, height, phaseTwo ? 6.7F : 5.2F, life, fx));

      while(walls.size() > 2) {
         BlazingEdictHandler.Wall old = (BlazingEdictHandler.Wall)walls.remove(0);
         if (old.fx >= 0) {
            this.boss.effects().remove(old.fx);
         }
      }

   }

   private static void damageWall(PaimonEntity boss, BlazingEdictHandler.Wall wall) {
      double grow = smoother(Math.min(1.0D, (double)wall.age / 12.0D));
      Vec3 center = wall.a.add(wall.b).scale(0.5D);
      Vec3 activeA = center.lerp(wall.a, grow);
      Vec3 activeB = center.lerp(wall.b, grow);
      double minX = Math.min(activeA.x, activeB.x) - wall.width - 1.4D;
      double minZ = Math.min(activeA.z, activeB.z) - wall.width - 1.4D;
      double maxX = Math.max(activeA.x, activeB.x) + wall.width + 1.4D;
      double maxZ = Math.max(activeA.z, activeB.z) + wall.width + 1.4D;
      double baseY = Math.min(activeA.y, activeB.y);
      AABB box = new AABB(minX, baseY - 0.65D, minZ, maxX, baseY + wall.height + 1.0D, maxZ);
      PaimonBlockBreaking.wall(boss, activeA, activeB, wall.width, baseY - 0.35D, baseY + wall.height);

      for(LivingEntity entity : boss.level().getEntitiesOfClass(LivingEntity.class, box, PaimonHitboxes::enemy)) {
         AABB bounds = entity.getBoundingBox();
         if (!(bounds.maxY < baseY - 0.35D) && !(bounds.minY > baseY + wall.height)) {
            Vec3 flatPoint = new Vec3(entity.getX(), 0.0D, entity.getZ());
            Vec3 flatA = new Vec3(activeA.x, 0.0D, activeA.z);
            Vec3 flatB = new Vec3(activeB.x, 0.0D, activeB.z);
            double effectiveWidth = wall.width + Math.max(0.26D, (double)entity.getBbWidth() * 0.48D);
            Vec3 closest = closestPoint(flatPoint, flatA, flatB);
            if (!(flatPoint.distanceToSqr(closest) > effectiveWidth * effectiveWidth) && entity.hurt(boss.damageSources().mobAttack(boss), wall.damage)) {
               Vec3 push = flatPoint.subtract(closest);
               if (push.lengthSqr() < 1.0E-8D) {
                  Vec3 wallDir = flatB.subtract(flatA);
                  push = new Vec3(-wallDir.z, 0.0D, wallDir.x);
               }

               if (push.lengthSqr() < 1.0E-8D) {
                  push = new Vec3(1.0D, 0.0D, 0.0D);
               }

               push = push.normalize().scale(0.28D);
               entity.push(push.x, 0.1D, push.z);
            }
         }
      }

   }

   private static Vec3 closestPoint(Vec3 point, Vec3 a, Vec3 b) {
      Vec3 ab = b.subtract(a);
      double lenSq = ab.lengthSqr();
      if (lenSq < 1.0E-8D) {
         return a;
      } else {
         double t = point.subtract(a).dot(ab) / lenSq;
         t = Math.max(0.0D, Math.min(1.0D, t));
         return a.add(ab.scale(t));
      }
   }

   private static double smoother(double value) {
      double t = Math.max(0.0D, Math.min(1.0D, value));
      return t * t * t * (t * (t * 6.0D - 15.0D) + 10.0D);
   }

   public boolean recovering() {
      return this.tick >= 76;
   }

   public void finish() {
      if (this.swordFx >= 0) {
         this.boss.effects().remove(this.swordFx);
         this.swordFx = -1;
      }

      this.boss.setDeltaMovement(Vec3.ZERO);
      super.finish();
   }

   private static final class Wall {
      private final Vec3 a;
      private final Vec3 b;
      private final double width;
      private final double height;
      private final float damage;
      private final int life;
      private final int fx;
      private int age;

      private Wall(Vec3 a, Vec3 b, double width, double height, float damage, int life, int fx) {
         this.a = a;
         this.b = b;
         this.width = width;
         this.height = height;
         this.damage = damage;
         this.life = life;
         this.fx = fx;
      }
   }
}
