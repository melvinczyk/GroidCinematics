// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.combat.moves;

import com.groid.cinematics.openhand.paimon.wop.finish.WopAudio;
import com.groid.cinematics.openhand.paimon.wop.combat.MoveId;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonBlockBreaking;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonHitboxes;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonMove;
import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class CrimsonHorizonMaximumHandler extends PaimonMove {
   private static final int BEAM_COUNT = 7;
   private static final int RISE_END = 28;
   private static final int CHAT_TICK = 31;
   private static final int FORMATION_START = 38;
   private static final int BEAMS_START = 58;
   private static final int DAMAGE_START = 70;
   private static final int CONVERGE_START = 176;
   private static final int FINAL_BEAM_START = 218;
   private static final int FINAL_BEAM_DAMAGE_START = 226;
   private static final int MERGE_CLEANUP = 230;
   private static final int FINAL_IMPACT = 254;
   private static final int FINAL_BEAM_END = 260;
   private static final int RECOVERY_START = 286;
   private static final int SATELLITE_CHECK_INTERVAL = 2;
   private static final int SATELLITE_HIT_COOLDOWN = 10;
   private static final int FINAL_HIT_COOLDOWN = 10;
   private static final double HOVER_HEIGHT = 10.0D;
   private static final double HOVER_BACK = 1.8D;
   private static final double EMITTER_RADIUS = 2.65D;
   private static final double TRACK_RADIUS_MIN = 4.2D;
   private static final double TRACK_RADIUS_MAX = 9.0D;
   private static final double TRACK_STEP = 0.34D;
   private static final double SATELLITE_DAMAGE_RADIUS = 1.18D;
   private static final float SATELLITE_DAMAGE = 9.0F;
   private static final double FINAL_BEAM_RADIUS = 4.25D;
   private static final float FINAL_BEAM_DAMAGE = 18.0F;
   private static final double FINAL_EXPLOSION_RADIUS = 12.5D;
   private static final float FINAL_EXPLOSION_DAMAGE = 34.0F;
   private final Vec3[] beamEnds = new Vec3[7];
   private final Vec3[] convergeStarts = new Vec3[7];
   private final Vec3[] convergeOrigins = new Vec3[7];
   private final int[] beamEffects = new int[7];
   private final Map<UUID, Integer> satelliteNextHit = new HashMap();
   private final Map<UUID, Integer> finalNextHit = new HashMap();
   private Vec3 hoverPoint = Vec3.ZERO;
   private Vec3 beamFacing = new Vec3(0.0D, 0.0D, 1.0D);
   private Vec3 finalPoint = Vec3.ZERO;
   private Vec3 finalOrigin = Vec3.ZERO;
   private int formationEffect = -1;
   private int finalBeamEffect = -1;
   private double orbitBase;

   public CrimsonHorizonMaximumHandler(PaimonEntity boss) {
      super(boss, MoveId.CRIMSON_HORIZON);
      this.duration = Math.max(MoveId.THRONEBREAKER.duration, 310);
      Arrays.fill(this.beamEffects, -1);
      Arrays.fill(this.convergeOrigins, Vec3.ZERO);
   }

   protected void begin() {
      WopAudio.moveStart(this.boss, "CrimsonHorizonMaximumHandler");
      this.boss.getNavigation().stop();
      this.boss.setNoGravity(true);
      this.boss.animate(14);
      Vec3 target = this.ground(this.predictedTarget(0.25D));
      this.beamFacing = this.facingTo(target);
      this.hoverPoint = this.boss.position().subtract(this.beamFacing.scale(1.8D)).add(0.0D, 10.0D, 0.0D);
      this.orbitBase = Math.atan2(this.beamFacing.z, this.beamFacing.x);

      for(int i = 0; i < 7; ++i) {
         this.beamEnds[i] = this.initialBeamEnd(i, target);
         this.convergeStarts[i] = this.beamEnds[i];
      }

      this.boss.face(this.beamFacing);
   }

   protected void update() {
      this.boss.getNavigation().stop();
      this.boss.setNoGravity(true);
      if (this.tick <= 28) {
         this.commitToward(this.hoverPoint, 0.82D, 0.54D);
         this.boss.face(this.beamFacing);
      } else {
         this.boss.setDeltaMovement(Vec3.ZERO);
         if (this.tick == 29) {
            this.hoverPoint = this.boss.position();
            this.boss.animate(15);
            this.boss.face(this.beamFacing);
         }

         if (this.tick == 31) {
            this.boss.say("crimson_maximum", 94);
            this.castSound(0.42F);
         }

         if (this.tick == 38) {
            this.formationEffect = this.boss.effects().add(MoveId.THRONEBREAKER, 4, this.focusPoint(), this.ground(this.predictedTarget(0.0D)), 3.4F, 198, 6400);
            this.castSound(0.58F);
         }

         if (this.tick == 46 || this.tick == 52) {
            this.castSound(0.66F + (float)(this.tick - 46) * 0.025F);
         }

         if (this.tick == 58) {
            LivingEntity targetEntity = this.boss.getTarget();
            Vec3 center = targetEntity == null ? this.ground(this.predictedTarget(0.0D)) : this.ground(targetEntity.position());

            for(int i = 0; i < 7; ++i) {
               this.beamEnds[i] = this.initialBeamEnd(i, center);
               this.beamEffects[i] = this.boss.effects().add(MoveId.THRONEBREAKER, 3, this.emitter(i, 0.0D), this.beamEnds[i], 0.78F, 178, 6500 + i);
            }

            this.castSound(0.86F);
         }

         if (this.tick >= 58 && this.tick < 176) {
            this.updateSatelliteBeams();
            if (this.tick >= 70 && (this.tick - 70) % 2 == 0) {
               this.damageSatelliteBeams();
            }
         }

         if (this.tick == 176) {
            this.boss.animate(24);
            this.finalPoint = this.ground(this.predictedTarget(0.45D)).add(0.0D, 0.1D, 0.0D);
            this.finalOrigin = this.focusPoint().add(0.0D, 0.34D, 0.0D);
            double time = (double)(this.tick - 58);

            for(int i = 0; i < 7; ++i) {
               this.convergeStarts[i] = this.beamEnds[i];
               this.convergeOrigins[i] = this.emitter(i, time * 0.012D);
            }

            this.castSound(0.96F);
         }

         if (this.tick >= 176 && this.tick < 218) {
            this.updateConvergence();
         }

         if (this.tick == 218) {
            for(int i = 0; i < 7; ++i) {
               if (this.beamEffects[i] >= 0) {
                  this.boss.effects().move(this.beamEffects[i], this.finalOrigin, this.finalPoint);
               }
            }

            this.finalBeamEffect = this.boss.effects().add(MoveId.THRONEBREAKER, 1, this.finalOrigin, this.finalPoint, 5.35F, 52, 7000);
            this.castSound(1.08F);
         }

         if (this.tick >= 218 && this.tick <= 260) {
            this.boss.face(this.facingTo(this.finalPoint));
            this.boss.setDeltaMovement(Vec3.ZERO);
            if (this.finalBeamEffect >= 0) {
               this.boss.effects().move(this.finalBeamEffect, this.finalOrigin, this.finalPoint);
            }

            if (this.tick < 230) {
               for(int i = 0; i < 7; ++i) {
                  if (this.beamEffects[i] >= 0) {
                     this.boss.effects().move(this.beamEffects[i], this.finalOrigin, this.finalPoint);
                  }
               }
            }
         }

         if (this.tick == 230) {
            this.removeSatelliteBeams();
            if (this.formationEffect >= 0) {
               this.boss.effects().remove(this.formationEffect);
               this.formationEffect = -1;
            }
         }

         if (this.tick >= 226 && this.tick < 254 && (this.tick - 226) % 2 == 0) {
            this.damageFinalBeam();
         }

         if (this.tick == 254) {
            this.damageFinalExplosion();
            this.boss.effects().add(MoveId.THRONEBREAKER, 2, this.finalPoint, this.finalPoint.add(0.0D, 44.0D, 0.0D), 16.5F, 110, 7200);
            this.castSound(0.72F);
         }

         if (this.tick == 260 && this.finalBeamEffect >= 0) {
            this.boss.effects().remove(this.finalBeamEffect);
            this.finalBeamEffect = -1;
         }

      }
   }

   private void updateSatelliteBeams() {
      LivingEntity target = this.boss.getTarget();
      Vec3 center = target != null && target.isAlive() ? this.ground(target.position()) : this.ground(this.predictedTarget(0.0D));
      double time = (double)(this.tick - 58);

      for(int i = 0; i < 7; ++i) {
         double ring = i % 2 == 0 ? 9.0D : 4.2D + (double)(i % 3) * 1.25D;
         double speed = 0.022D + (double)i * 0.0022D;
         double angle = this.orbitBase + (double)i * Math.PI * 2.0D / 7.0D + time * speed * (i % 2 == 0 ? 1.0D : -1.0D);
         double wobble = Math.sin(time * 0.04D + (double)i * 1.37D) * 0.9D;
         Vec3 wanted = this.ground(center.add(Math.cos(angle) * (ring + wobble), 0.0D, Math.sin(angle) * (ring + wobble))).add(0.0D, 0.055D, 0.0D);
         this.beamEnds[i] = stepToward(this.beamEnds[i], wanted, 0.34D + (double)i * 0.014D);
         if (this.beamEffects[i] >= 0) {
            this.boss.effects().move(this.beamEffects[i], this.emitter(i, time * 0.01D), this.beamEnds[i]);
         }
      }

      Vec3 average = this.averageBeamEnd();
      this.beamFacing = blendDirection(this.beamFacing, this.facingTo(average), 0.06D);
      this.boss.face(this.beamFacing);
   }

   private void damageSatelliteBeams() {
      double time = (double)(this.tick - 58);
      Vec3[] origins = new Vec3[7];

      for(int i = 0; i < 7; ++i) {
         origins[i] = this.emitter(i, time * 0.01D);
      }

      for(int i = 0; i < 7; ++i) {
         PaimonBlockBreaking.capsule(this.boss, origins[i], this.beamEnds[i], 1.18D);
      }

      AABB bounds = beamBounds(origins, this.beamEnds, 3.1799999999999997D);

      for(Player player : this.boss.level().getEntitiesOfClass(Player.class, bounds, this::validTarget)) {
         int next = this.satelliteNextHit.getOrDefault(player.getUUID(), 0);
         if (this.tick >= next) {
            Vec3 center = player.position().add(0.0D, (double)player.getBbHeight() * 0.5D, 0.0D);
            double allowed = 1.18D + (double)player.getBbWidth() * 0.48D;
            boolean inside = false;

            for(int i = 0; i < 7; ++i) {
               if (distanceToSegmentSqr(center, origins[i], this.beamEnds[i]) <= allowed * allowed) {
                  inside = true;
                  break;
               }
            }

            if (inside && player.hurt(this.boss.damageSources().mobAttack(this.boss), 9.0F)) {
               this.satelliteNextHit.put(player.getUUID(), this.tick + 10);
            }
         }
      }

   }

   private void damageFinalBeam() {
      PaimonBlockBreaking.capsule(this.boss, this.finalOrigin, this.finalPoint, 4.25D);
      AABB bounds = (new AABB(this.finalOrigin, this.finalPoint)).inflate(6.75D);

      for(Player player : this.boss.level().getEntitiesOfClass(Player.class, bounds, this::validTarget)) {
         int next = this.finalNextHit.getOrDefault(player.getUUID(), 0);
         if (this.tick >= next) {
            Vec3 center = player.position().add(0.0D, (double)player.getBbHeight() * 0.5D, 0.0D);
            double allowed = 4.25D + (double)player.getBbWidth() * 0.55D;
            if (distanceToSegmentSqr(center, this.finalOrigin, this.finalPoint) <= allowed * allowed && player.hurt(this.boss.damageSources().mobAttack(this.boss), 18.0F)) {
               this.finalNextHit.put(player.getUUID(), this.tick + 10);
            }
         }
      }

   }

   private void damageFinalExplosion() {
      Vec3 center = this.finalPoint.add(0.0D, 0.9D, 0.0D);
      AABB bounds = (new AABB(center, center)).inflate(12.5D, 9.0D, 12.5D);
      PaimonBlockBreaking.burst(this.boss, center, 12.5D, bounds);

      for(Player player : this.boss.level().getEntitiesOfClass(Player.class, bounds, this::validTarget)) {
         Vec3 playerCenter = player.position().add(0.0D, (double)player.getBbHeight() * 0.45D, 0.0D);
         double allowed = 12.5D + (double)player.getBbWidth() * 0.45D;
         if (!(playerCenter.distanceToSqr(center) > allowed * allowed) && player.hurt(this.boss.damageSources().mobAttack(this.boss), 34.0F)) {
            Vec3 away = player.position().subtract(this.finalPoint);
            Vec3 flat = new Vec3(away.x, 0.0D, away.z);
            if (flat.lengthSqr() < 1.0E-8D) {
               flat = new Vec3(0.0D, 0.0D, 1.0D);
            }

            flat = flat.normalize();
            player.setDeltaMovement(player.getDeltaMovement().add(flat.scale(1.9D)).add(0.0D, 0.82D, 0.0D));
            player.hasImpulse = true;
         }
      }

   }

   private boolean validTarget(Player player) {
      return player.isAlive() && !player.isSpectator() && !player.isCreative();
   }

   private void updateConvergence() {
      float progress = (float)(this.tick - 176) / (float)Math.max(1, 42);
      float endQ = smoother(clamp(progress / 0.72F));
      float originQ = smoother(clamp((progress - 0.2F) / 0.8F));

      for(int i = 0; i < 7; ++i) {
         double phase = (double)i * Math.PI * 2.0D / 7.0D + (double)progress * Math.PI * 1.65D;
         double orbit = (1.0D - (double)endQ) * (0.75D + (double)(i % 3) * 0.28D);
         Vec3 end = this.convergeStarts[i].lerp(this.finalPoint, (double)endQ).add(Math.cos(phase) * orbit, Math.sin(phase * 1.7D) * orbit * 0.18D, Math.sin(phase) * orbit);
         Vec3 origin = this.convergeOrigins[i].lerp(this.finalOrigin, (double)originQ);
         this.beamEnds[i] = end;
         if (this.beamEffects[i] >= 0) {
            this.boss.effects().move(this.beamEffects[i], origin, end);
         }
      }

      this.beamFacing = blendDirection(this.beamFacing, this.facingTo(this.finalPoint), 0.13D);
      this.boss.face(this.beamFacing);
      this.boss.setDeltaMovement(Vec3.ZERO);
   }

   private Vec3 initialBeamEnd(int index, Vec3 center) {
      double angle = this.orbitBase + (double)index * Math.PI * 2.0D / 7.0D;
      double radius = index % 2 == 0 ? 9.0D : 4.2D + (double)(index % 3) * 1.25D;
      return this.ground(center.add(Math.cos(angle) * radius, 0.0D, Math.sin(angle) * radius)).add(0.0D, 0.055D, 0.0D);
   }

   private Vec3 emitter(int index, double spin) {
      Vec3 forward = PaimonHitboxes.flat(this.beamFacing);
      if (forward.lengthSqr() < 1.0E-8D) {
         forward = new Vec3(0.0D, 0.0D, 1.0D);
      }

      forward = forward.normalize();
      Vec3 side = new Vec3(-forward.z, 0.0D, forward.x);
      double angle = spin + (double)index * Math.PI * 2.0D / 7.0D;
      double sideOffset = Math.cos(angle) * 2.65D;
      double heightOffset = Math.sin(angle) * 2.65D * 0.72D;
      return this.boss.position().add(forward.scale(0.82D)).add(side.scale(sideOffset)).add(0.0D, 2.55D + heightOffset, 0.0D);
   }

   private Vec3 focusPoint() {
      return this.boss.position().add(this.beamFacing.scale(0.88D)).add(0.0D, 2.55D, 0.0D);
   }

   private Vec3 averageBeamEnd() {
      Vec3 total = Vec3.ZERO;

      for(Vec3 point : this.beamEnds) {
         total = total.add(point);
      }

      return total.scale(0.14285714285714285D);
   }

   private Vec3 facingTo(Vec3 point) {
      Vec3 flat = PaimonHitboxes.flat(point.subtract(this.boss.position()));
      if (flat.lengthSqr() < 1.0E-8D) {
         flat = PaimonHitboxes.flat(this.direction);
      }

      if (flat.lengthSqr() < 1.0E-8D) {
         flat = new Vec3(0.0D, 0.0D, 1.0D);
      }

      return flat.normalize();
   }

   private void removeSatelliteBeams() {
      for(int i = 0; i < 7; ++i) {
         if (this.beamEffects[i] >= 0) {
            this.boss.effects().remove(this.beamEffects[i]);
            this.beamEffects[i] = -1;
         }
      }

   }

   private static AABB beamBounds(Vec3[] starts, Vec3[] ends, double inflate) {
      double minX = Double.POSITIVE_INFINITY;
      double minY = Double.POSITIVE_INFINITY;
      double minZ = Double.POSITIVE_INFINITY;
      double maxX = Double.NEGATIVE_INFINITY;
      double maxY = Double.NEGATIVE_INFINITY;
      double maxZ = Double.NEGATIVE_INFINITY;

      for(int i = 0; i < starts.length; ++i) {
         Vec3 a = starts[i];
         Vec3 b = ends[i];
         minX = Math.min(minX, Math.min(a.x, b.x));
         minY = Math.min(minY, Math.min(a.y, b.y));
         minZ = Math.min(minZ, Math.min(a.z, b.z));
         maxX = Math.max(maxX, Math.max(a.x, b.x));
         maxY = Math.max(maxY, Math.max(a.y, b.y));
         maxZ = Math.max(maxZ, Math.max(a.z, b.z));
      }

      return (new AABB(minX, minY, minZ, maxX, maxY, maxZ)).inflate(inflate);
   }

   private static double distanceToSegmentSqr(Vec3 point, Vec3 a, Vec3 b) {
      Vec3 ab = b.subtract(a);
      double len = ab.lengthSqr();
      if (len < 1.0E-10D) {
         return point.distanceToSqr(a);
      } else {
         double t = point.subtract(a).dot(ab) / len;
         t = Math.max(0.0D, Math.min(1.0D, t));
         Vec3 closest = a.add(ab.scale(t));
         return point.distanceToSqr(closest);
      }
   }

   private static Vec3 stepToward(Vec3 current, Vec3 target, double maxStep) {
      Vec3 delta = target.subtract(current);
      double distance = delta.length();
      return !(distance <= maxStep) && !(distance < 1.0E-8D) ? current.add(delta.scale(maxStep / distance)) : target;
   }

   private static Vec3 blendDirection(Vec3 current, Vec3 desired, double amount) {
      if (desired.lengthSqr() < 1.0E-8D) {
         return current;
      } else {
         Vec3 a = current.lengthSqr() < 1.0E-8D ? desired.normalize() : current.normalize();
         Vec3 b = desired.normalize();
         Vec3 mixed = a.scale(1.0D - amount).add(b.scale(amount));
         return mixed.lengthSqr() < 1.0E-8D ? b : mixed.normalize();
      }
   }

   private static float clamp(float value) {
      return Math.max(0.0F, Math.min(1.0F, value));
   }

   private static float smoother(float value) {
      float t = clamp(value);
      return t * t * t * (t * (t * 6.0F - 15.0F) + 10.0F);
   }

   public void finish() {
      this.removeSatelliteBeams();
      if (this.formationEffect >= 0) {
         this.boss.effects().remove(this.formationEffect);
         this.formationEffect = -1;
      }

      if (this.finalBeamEffect >= 0) {
         this.boss.effects().remove(this.finalBeamEffect);
         this.finalBeamEffect = -1;
      }

      this.satelliteNextHit.clear();
      this.finalNextHit.clear();
      this.boss.setDeltaMovement(Vec3.ZERO);
      this.boss.setNoGravity(false);
      super.finish();
   }

   public boolean recovering() {
      return this.tick >= 286;
   }
}
