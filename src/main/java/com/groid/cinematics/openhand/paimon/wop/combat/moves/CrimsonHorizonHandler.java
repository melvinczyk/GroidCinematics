// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.combat.moves;

import com.groid.cinematics.openhand.paimon.wop.finish.WopAudio;
import com.groid.cinematics.openhand.paimon.wop.combat.MoveId;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonHitboxes;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonMove;
import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.phys.Vec3;

public final class CrimsonHorizonHandler extends PaimonMove {
   private static final int RISE_END = 30;
   private static final int FORMATION_START = 34;
   private static final int BEAM_CREATE = 58;
   private static final int DAMAGE_START = 70;
   private static final int BEAM_END = 262;
   private static final int AIM_INTERVAL = 2;
   private static final int DAMAGE_INTERVAL = 6;
   private static final int MAX_TRAIL_POINTS = 128;
   private static final int MAX_INSERTED_POINTS_PER_SAMPLE = 6;
   private static final int TRAIL_FUSE_TICKS = 400;
   private static final int TRAIL_EFFECT_PADDING = 8;
   private static final double HOVER_HEIGHT = 8.6D;
   private static final double HOVER_BACK = 1.5D;
   private static final double TRACK_STEP = 0.46D;
   private static final double TRAIL_POINT_SPACING = 0.74D;
   private static final double BEAM_RADIUS = 0.88D;
   private static final double ERUPTION_RADIUS = 4.8D;
   private static final float BEAM_DAMAGE = 4.8F;
   private static final float ERUPTION_DAMAGE = 12.5F;
   private static final Map<UUID, CrimsonHorizonHandler> ACTIVE = new ConcurrentHashMap();
   private final List<Vec3> trailPoints = new ArrayList();
   private final List<CrimsonHorizonHandler.TrailSegment> trailSegments = new ArrayList();
   private Vec3 hoverPoint = Vec3.ZERO;
   private Vec3 beamFoot = Vec3.ZERO;
   private Vec3 beamFacing = new Vec3(0.0D, 0.0D, 1.0D);
   private int chargeEffect = -1;
   private int beamEffect = -1;
   private int nextDetonation;
   private boolean castFinished;
   private boolean persistentDone;

   public CrimsonHorizonHandler(PaimonEntity boss) {
      super(boss, MoveId.CRIMSON_HORIZON);
   }

   public static void tickPersistent(PaimonEntity boss) {
      CrimsonHorizonHandler handler = (CrimsonHorizonHandler)ACTIVE.get(boss.getUUID());
      if (handler != null) {
         if (boss.isAlive() && boss.state().fighting()) {
            handler.tickTrailDetonations();
         } else {
            handler.endPersistent();
         }
      }
   }

   public static boolean hasPersistentTrail(PaimonEntity boss) {
      CrimsonHorizonHandler handler = (CrimsonHorizonHandler)ACTIVE.get(boss.getUUID());
      return handler != null && !handler.persistentDone;
   }

   public static void clearPersistent(PaimonEntity boss) {
      CrimsonHorizonHandler handler = (CrimsonHorizonHandler)ACTIVE.get(boss.getUUID());
      if (handler != null) {
         handler.endPersistent();
      }

   }

   protected void begin() {
      WopAudio.moveStart(this.boss, "CrimsonHorizonHandler");
      CrimsonHorizonHandler old = (CrimsonHorizonHandler)ACTIVE.put(this.boss.getUUID(), this);
      if (old != null && old != this) {
         old.endPersistent();
         ACTIVE.put(this.boss.getUUID(), this);
      }

      this.boss.getNavigation().stop();
      this.boss.setNoGravity(true);
      this.boss.animate(14);
      this.beamFoot = this.ground(this.predictedTarget(0.3D)).add(0.0D, 0.045D, 0.0D);
      this.beamFacing = this.facingTo(this.beamFoot);
      this.hoverPoint = this.boss.position().subtract(this.beamFacing.scale(1.5D)).add(0.0D, 8.6D, 0.0D);
      this.boss.face(this.beamFacing);
   }

   protected void update() {
      this.boss.getNavigation().stop();
      this.boss.setNoGravity(true);
      if (this.tick <= 30) {
         this.commitToward(this.hoverPoint, 0.78D, 0.5D);
         this.boss.face(this.beamFacing);
      } else {
         this.boss.setDeltaMovement(Vec3.ZERO);
         if (this.tick == 31) {
            this.hoverPoint = this.boss.position();
            this.beamFoot = this.ground(this.predictedTarget(0.0D)).add(0.0D, 0.045D, 0.0D);
            this.beamFacing = this.facingTo(this.beamFoot);
            this.boss.face(this.beamFacing);
            this.boss.animate(15);
         }

         if (this.tick == 34) {
            this.chargeEffect = this.boss.effects().add(MoveId.CRIMSON_HORIZON, 4, this.muzzle(), this.beamFoot, 0.72F, 28, 1700);
            this.castSound(0.56F);
         }

         if (this.tick == 42 || this.tick == 50) {
            this.castSound(0.64F + (float)(this.tick - 42) * 0.015F);
         }

         if (this.tick == 58) {
            this.beamEffect = this.boss.effects().add(MoveId.CRIMSON_HORIZON, 3, this.muzzle(), this.beamFoot, 0.72F, 209, 1800);
            this.castSound(0.84F);
         }

         if (this.tick >= 58 && this.tick <= 262 && (this.tick - 58) % 2 == 0) {
            this.updateBeamAim();
         }

         if (this.tick == 70) {
            this.sampleTrail(this.beamFoot);
            this.castSound(0.98F);
         }

         if (this.tick >= 70 && this.tick <= 262) {
            if ((this.tick - 70) % 6 == 0) {
               this.clearHit();
               this.beamStrike(this.muzzle(), this.beamFoot, 0.88D, 4.8F);
            }

            if ((this.tick - 70) % 2 == 0) {
               this.sampleTrail(this.beamFoot);
            }
         }

         if (this.tick == 262) {
            if (this.beamEffect >= 0) {
               this.boss.effects().remove(this.beamEffect);
               this.beamEffect = -1;
            }

            if (this.chargeEffect >= 0) {
               this.boss.effects().remove(this.chargeEffect);
               this.chargeEffect = -1;
            }

            this.castSound(0.72F);
         }

      }
   }

   private void updateBeamAim() {
      Vec3 wanted = this.ground(this.predictedTarget(0.12D)).add(0.0D, 0.045D, 0.0D);
      this.beamFoot = stepToward(this.beamFoot, wanted, 0.46D);
      Vec3 desiredFacing = this.facingTo(this.beamFoot);
      this.beamFacing = blendDirection(this.beamFacing, desiredFacing, 0.105D);
      this.boss.face(this.beamFacing);
      this.boss.setDeltaMovement(Vec3.ZERO);
      if (this.chargeEffect >= 0) {
         this.boss.effects().move(this.chargeEffect, this.muzzle(), this.beamFoot);
      }

      if (this.beamEffect >= 0) {
         this.boss.effects().move(this.beamEffect, this.muzzle(), this.beamFoot);
      }

   }

   private void sampleTrail(Vec3 point) {
      if (this.trailPoints.size() < 128) {
         if (this.trailPoints.isEmpty()) {
            this.trailPoints.add(point);
         } else {
            Vec3 last = (Vec3)this.trailPoints.get(this.trailPoints.size() - 1);
            double distance = last.distanceTo(point);
            if (!(distance < 0.74D)) {
               int inserts = Math.min(6, Math.max(1, (int)Math.ceil(distance / 0.74D)));

               for(int i = 1; i <= inserts && this.trailPoints.size() < 128; ++i) {
                  Vec3 next = last.lerp(point, (double)i / (double)inserts);
                  Vec3 previous = (Vec3)this.trailPoints.get(this.trailPoints.size() - 1);
                  if (!(previous.distanceToSqr(next) < 0.015D)) {
                     this.trailPoints.add(next);
                     this.spawnTrailSegment(previous, next);
                  }
               }

            }
         }
      }
   }

   private void spawnTrailSegment(Vec3 from, Vec3 to) {
      int index = this.trailSegments.size();
      int effectId = this.boss.effects().add(MoveId.CRIMSON_HORIZON, 1, from, to, 3.2F, 408, 2100 + index);
      this.trailSegments.add(new CrimsonHorizonHandler.TrailSegment(from, to, effectId, this.boss.tickCount + 400, 3100 + index));
   }

   private void tickTrailDetonations() {
      if (!this.persistentDone && !this.trailSegments.isEmpty()) {
         boolean cleared = false;

         boolean detonated;
         for(detonated = false; this.nextDetonation < this.trailSegments.size(); detonated = true) {
            CrimsonHorizonHandler.TrailSegment segment = (CrimsonHorizonHandler.TrailSegment)this.trailSegments.get(this.nextDetonation);
            if (this.boss.tickCount < segment.detonateTick) {
               break;
            }

            if (!cleared) {
               this.clearHit();
               cleared = true;
            }

            if (segment.effectId >= 0) {
               this.boss.effects().remove(segment.effectId);
               segment.effectId = -1;
            }

            Vec3 a = segment.from.add(0.0D, 0.85D, 0.0D);
            Vec3 b = segment.to.add(0.0D, 0.85D, 0.0D);
            this.capsule(a, b, 4.8D, 12.5F);
            this.boss.effects().add(MoveId.CRIMSON_HORIZON, 2, segment.from, segment.to, 4.8F, 72, segment.seed);
            ++this.nextDetonation;
         }

         if (detonated && (this.nextDetonation == 1 || this.nextDetonation % 6 == 0)) {
            this.castSound(0.52F + Math.min(0.46F, (float)this.nextDetonation * 0.006F));
         }

         if (this.castFinished && this.nextDetonation >= this.trailSegments.size()) {
            this.endPersistent();
         }

      } else {
         if (this.castFinished && this.trailSegments.isEmpty()) {
            this.endPersistent();
         }

      }
   }

   private Vec3 muzzle() {
      return this.boss.position().add(this.beamFacing.scale(0.78D)).add(0.0D, 2.1D, 0.0D);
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

   private void endPersistent() {
      if (!this.persistentDone) {
         this.persistentDone = true;
         if (this.chargeEffect >= 0) {
            this.boss.effects().remove(this.chargeEffect);
            this.chargeEffect = -1;
         }

         if (this.beamEffect >= 0) {
            this.boss.effects().remove(this.beamEffect);
            this.beamEffect = -1;
         }

         for(int i = this.nextDetonation; i < this.trailSegments.size(); ++i) {
            CrimsonHorizonHandler.TrailSegment segment = (CrimsonHorizonHandler.TrailSegment)this.trailSegments.get(i);
            if (segment.effectId >= 0) {
               this.boss.effects().remove(segment.effectId);
               segment.effectId = -1;
            }
         }

         ACTIVE.remove(this.boss.getUUID(), this);
      }
   }

   public void finish() {
      this.castFinished = true;
      if (this.chargeEffect >= 0) {
         this.boss.effects().remove(this.chargeEffect);
         this.chargeEffect = -1;
      }

      if (this.beamEffect >= 0) {
         this.boss.effects().remove(this.beamEffect);
         this.beamEffect = -1;
      }

      this.boss.setDeltaMovement(Vec3.ZERO);
      this.boss.setNoGravity(false);
      if (this.trailSegments.isEmpty()) {
         this.endPersistent();
      }

      super.finish();
   }

   public boolean recovering() {
      return this.tick >= 270;
   }

   private static final class TrailSegment {
      private final Vec3 from;
      private final Vec3 to;
      private int effectId;
      private final int detonateTick;
      private final int seed;

      private TrailSegment(Vec3 from, Vec3 to, int effectId, int detonateTick, int seed) {
         this.from = from;
         this.to = to;
         this.effectId = effectId;
         this.detonateTick = detonateTick;
         this.seed = seed;
      }
   }
}
