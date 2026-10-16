// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.combat.moves;

import com.groid.cinematics.openhand.paimon.wop.finish.WopAudio;
import com.groid.cinematics.openhand.paimon.wop.combat.MoveId;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonHitboxes;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonMove;
import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class ImperialHaloBarrageHandler extends PaimonMove {
   private static final int SPEAR_COUNT = 5;
   private static final int FIRST_LAUNCH = 22;
   private static final int LAUNCH_GAP = 14;
   private static final int FLIGHT_TICKS = 54;
   private static final int FULL_HOMING_TICKS = 22;
   private static final int SOFT_HOMING_TICKS = 32;
   private static final int CAST_RELEASE_TICK = 44;
   private static final double SPEAR_LENGTH = 5.25D;
   private static final double SPEAR_SPEED_MIN = 0.82D;
   private static final double SPEAR_SPEED_MAX = 1.68D;
   private static final double HIT_RADIUS = 0.5D;
   private static final float SPEAR_DAMAGE = 10.5F;
   private static final double FORMATION_BACK = 4.9D;
   private static final double[] SIDE_OFFSETS = new double[]{-4.25D, -2.15D, 0.0D, 2.15D, 4.25D};
   private static final double[] UP_OFFSETS = new double[]{0.1D, 1.22D, 1.82D, 1.22D, 0.1D};
   private static final double[] BACK_OFFSETS = new double[]{0.52D, 0.16D, -0.1D, 0.16D, 0.52D};
   private static final Map<UUID, ImperialHaloBarrageHandler> ACTIVE = new ConcurrentHashMap();
   private final Vec3[] spearCenters = new Vec3[5];
   private final Vec3[] spearVelocities = new Vec3[5];
   private final int[] spearEffects = new int[5];
   private final boolean[] launched = new boolean[5];
   private final boolean[] finished = new boolean[5];
   private Vec3 formationForward = new Vec3(0.0D, 0.0D, 1.0D);
   private Vec3 formationSide = new Vec3(1.0D, 0.0D, 0.0D);
   private Vec3 formationCenter = Vec3.ZERO;
   private int haloEffect = -1;
   private int persistentTick;
   private boolean persistentDone;

   public ImperialHaloBarrageHandler(PaimonEntity boss) {
      super(boss, MoveId.IMPERIAL_HALO_BARRAGE);

      for(int i = 0; i < 5; ++i) {
         this.spearEffects[i] = -1;
      }

   }

   public static void tickPersistent(PaimonEntity boss) {
      ImperialHaloBarrageHandler handler = (ImperialHaloBarrageHandler)ACTIVE.get(boss.getUUID());
      if (handler != null) {
         if (handler.boss == boss && boss.isAlive() && boss.state().fighting()) {
            handler.tickVolley();
         } else {
            handler.endPersistent();
         }
      }
   }

   public static boolean hasPersistentVolley(PaimonEntity boss) {
      ImperialHaloBarrageHandler handler = (ImperialHaloBarrageHandler)ACTIVE.get(boss.getUUID());
      return handler != null && !handler.persistentDone;
   }

   protected void begin() {
      WopAudio.moveStart(this.boss, "ImperialHaloBarrageHandler");
      ImperialHaloBarrageHandler old = (ImperialHaloBarrageHandler)ACTIVE.put(this.boss.getUUID(), this);
      if (old != null && old != this) {
         old.endPersistent();
         ACTIVE.put(this.boss.getUUID(), this);
      }

      this.boss.animate(20);
      this.boss.getNavigation().stop();
      this.formationForward = this.horizontalDirectionToTarget();
      this.rebuildBasis();
      this.updateFormationAnchor();
      this.boss.face(this.formationForward);
      this.haloEffect = this.boss.effects().add(MoveId.IMPERIAL_HALO_BARRAGE, 4, this.formationCenter, this.formationCenter.add(this.formationForward), 6.8F, 150, 860);

      for(int i = 0; i < 5; ++i) {
         Vec3 center = this.formationSocket(i);
         this.spearCenters[i] = center;
         this.spearVelocities[i] = this.formationForward.scale(0.01D);
         this.spearEffects[i] = this.boss.effects().add(MoveId.IMPERIAL_HALO_BARRAGE, 3, spearBase(center, this.formationForward), spearTip(center, this.formationForward), 1.0F, 150, 900 + i);
      }

   }

   protected void update() {
      if (this.tick <= 30) {
         this.boss.getNavigation().stop();
         Vec3 desired = this.horizontalDirectionToTarget();
         this.formationForward = blendDirection(this.formationForward, desired, 0.13D);
         this.rebuildBasis();
         this.boss.face(this.formationForward);
      }

      if (this.tick == 10 || this.tick == 19 || this.tick == 28) {
         this.castSound(0.62F + (float)this.tick * 0.009F);
      }

   }

   private void tickVolley() {
      if (!this.persistentDone) {
         ++this.persistentTick;
         if (this.persistentTick <= 30) {
            Vec3 desired = this.horizontalDirectionToTarget();
            this.formationForward = blendDirection(this.formationForward, desired, 0.105D);
            this.rebuildBasis();
         }

         this.updateFormationAnchor();
         if (this.haloEffect >= 0) {
            this.boss.effects().move(this.haloEffect, this.formationCenter, this.formationCenter.add(this.formationForward));
         }

         for(int i = 0; i < 5; ++i) {
            int launchTick = 22 + i * 14;
            if (!this.launched[i]) {
               Vec3 center = this.formationSocket(i);
               this.spearCenters[i] = center;
               this.spearVelocities[i] = this.formationForward.scale(0.01D);
               this.moveSpearEffect(i, center, this.formationForward);
               if (this.persistentTick >= launchTick) {
                  this.launched[i] = true;
                  this.clearHit();
                  this.spearVelocities[i] = this.initialVelocity(i, center);
                  this.boss.effects().add(MoveId.IMPERIAL_HALO_BARRAGE, 1, center.subtract(this.formationForward.scale(0.55D)), center.add(this.formationForward.scale(1.75D)), 1.35F, 8, 950 + i);
                  this.castSound(0.86F + (float)i * 0.035F);
               }
            } else if (!this.finished[i]) {
               int flightAge = this.persistentTick - launchTick;
               if (flightAge >= 54) {
                  this.finishSpear(i);
               } else {
                  Vec3 oldCenter = this.spearCenters[i];
                  Vec3 velocity = this.spearVelocities[i];
                  double speedProgress = smooth(Math.min(1.0D, (double)flightAge / 15.0D));
                  double wantedSpeed = 0.82D + 0.86D * speedProgress;
                  if (flightAge < 32) {
                     Vec3 desiredVector = this.liveTargetPoint(i, flightAge).subtract(oldCenter);
                     if (desiredVector.lengthSqr() > 1.0E-8D) {
                        Vec3 wanted = desiredVector.normalize().scale(wantedSpeed);
                        double blend;
                        if (flightAge < 22) {
                           blend = 0.055D + (double)flightAge * 0.0036D;
                        } else {
                           blend = 0.026D;
                        }

                        velocity = velocity.scale(1.0D - blend).add(wanted.scale(blend));
                     }
                  }

                  if (flightAge < 7) {
                     double spread = ((double)i - 2.0D) * 0.018D;
                     double arc = Math.sin(((double)flightAge + 1.0D) / 8.0D * Math.PI);
                     velocity = velocity.add(this.formationSide.scale(spread * arc));
                  }

                  if (velocity.lengthSqr() < 1.0E-8D) {
                     velocity = this.formationForward.scale(wantedSpeed);
                  }

                  double speed = velocity.length();
                  if (speed > wantedSpeed) {
                     velocity = velocity.scale(wantedSpeed / speed);
                  } else if (speed < wantedSpeed * 0.78D) {
                     velocity = velocity.normalize().scale(wantedSpeed * 0.78D);
                  }

                  Vec3 newCenter = oldCenter.add(velocity);
                  this.spearVelocities[i] = velocity;
                  this.spearCenters[i] = newCenter;
                  this.moveSpearEffect(i, newCenter, velocity);
                  this.capsule(oldCenter, newCenter, 0.5D, 10.5F);
               }
            }
         }

         int lastLaunch = 78;
         if (this.haloEffect >= 0 && this.persistentTick >= lastLaunch + 7) {
            this.boss.effects().remove(this.haloEffect);
            this.haloEffect = -1;
         }

         boolean allFinished = true;

         for(boolean value : this.finished) {
            if (!value) {
               allFinished = false;
               break;
            }
         }

         if (allFinished) {
            this.endPersistent();
         }

      }
   }

   private Vec3 horizontalDirectionToTarget() {
      Vec3 source = this.boss.position().add(0.0D, 1.65D, 0.0D);
      Vec3 desired = this.liveTargetPoint(2, 0).subtract(source);
      Vec3 flat = PaimonHitboxes.flat(desired);
      if (flat.lengthSqr() < 1.0E-8D) {
         flat = PaimonHitboxes.flat(this.direction);
      }

      if (flat.lengthSqr() < 1.0E-8D) {
         flat = new Vec3(0.0D, 0.0D, 1.0D);
      }

      return flat.normalize();
   }

   private void rebuildBasis() {
      Vec3 flat = PaimonHitboxes.flat(this.formationForward);
      if (flat.lengthSqr() < 1.0E-8D) {
         flat = new Vec3(0.0D, 0.0D, 1.0D);
      }

      this.formationForward = flat.normalize();
      this.formationSide = new Vec3(-this.formationForward.z, 0.0D, this.formationForward.x);
      if (this.formationSide.lengthSqr() < 1.0E-8D) {
         this.formationSide = new Vec3(1.0D, 0.0D, 0.0D);
      }

      this.formationSide = this.formationSide.normalize();
   }

   private void updateFormationAnchor() {
      Vec3 source = this.boss.position().add(0.0D, 1.72D, 0.0D);
      this.formationCenter = source.subtract(this.formationForward.scale(4.9D)).add(0.0D, 0.18D, 0.0D);
   }

   private Vec3 formationSocket(int index) {
      return this.formationCenter.add(this.formationSide.scale(SIDE_OFFSETS[index])).add(0.0D, UP_OFFSETS[index], 0.0D).subtract(this.formationForward.scale(BACK_OFFSETS[index]));
   }

   private Vec3 liveTargetPoint(int index, int flightAge) {
      LivingEntity target = this.boss.getTarget();
      if (target != null && target.isAlive()) {
         Vec3 motion = target.getDeltaMovement();
         double prediction;
         if (flightAge < 10) {
            prediction = 1.3D;
         } else if (flightAge < 20) {
            prediction = 0.85D;
         } else {
            prediction = 0.35D;
         }

         double lateral = ((double)index - 2.0D) * 0.09D;
         return target.getEyePosition().add(motion.x * prediction, motion.y * 0.3D, motion.z * prediction).add(this.formationSide.scale(lateral));
      } else {
         Vec3 velocity = this.spearVelocities[index];
         Vec3 fallback = velocity.lengthSqr() < 1.0E-8D ? this.formationForward : velocity.normalize();
         return this.spearCenters[index].add(fallback.scale(28.0D));
      }
   }

   private Vec3 initialVelocity(int index, Vec3 center) {
      Vec3 desired = this.liveTargetPoint(index, 0).subtract(center);
      if (desired.lengthSqr() < 1.0E-8D) {
         desired = this.formationForward;
      }

      Vec3 sidePush = this.formationSide.scale(((double)index - 2.0D) * 0.055D);
      Vec3 mixed = this.formationForward.scale(0.74D).add(desired.normalize().scale(0.26D)).add(sidePush);
      if (mixed.lengthSqr() < 1.0E-8D) {
         mixed = desired.normalize();
      }

      return mixed.normalize().scale(0.82D);
   }

   private void moveSpearEffect(int index, Vec3 center, Vec3 direction) {
      if (this.spearEffects[index] >= 0) {
         Vec3 dir = direction.lengthSqr() < 1.0E-8D ? this.formationForward : direction.normalize();
         this.boss.effects().move(this.spearEffects[index], spearBase(center, dir), spearTip(center, dir));
      }
   }

   private static Vec3 blendDirection(Vec3 current, Vec3 desired, double amount) {
      if (desired.lengthSqr() < 1.0E-8D) {
         return current;
      } else {
         Vec3 a = current.lengthSqr() < 1.0E-8D ? desired.normalize() : current.normalize();
         Vec3 b = desired.normalize();
         Vec3 result = a.scale(1.0D - amount).add(b.scale(amount));
         return result.lengthSqr() < 1.0E-8D ? b : result.normalize();
      }
   }

   private static Vec3 spearBase(Vec3 center, Vec3 direction) {
      return center.subtract(direction.scale(2.31D));
   }

   private static Vec3 spearTip(Vec3 center, Vec3 direction) {
      return center.add(direction.scale(2.9400000000000004D));
   }

   private void finishSpear(int index) {
      if (!this.finished[index]) {
         this.finished[index] = true;
         if (this.spearEffects[index] >= 0) {
            this.boss.effects().remove(this.spearEffects[index]);
            this.spearEffects[index] = -1;
         }

         Vec3 center = this.spearCenters[index];
         Vec3 velocity = this.spearVelocities[index];
         Vec3 dir = velocity.lengthSqr() < 1.0E-8D ? this.formationForward : velocity.normalize();
         this.boss.effects().add(MoveId.IMPERIAL_HALO_BARRAGE, 2, center, center.add(dir), 2.2F, 11, 980 + index);
      }
   }

   public static void clearPersistent(PaimonEntity boss) {
      ImperialHaloBarrageHandler handler = (ImperialHaloBarrageHandler)ACTIVE.remove(boss.getUUID());
      if (handler != null) {
         handler.endPersistent();
      }

   }

   private void endPersistent() {
      if (!this.persistentDone) {
         this.persistentDone = true;
         if (this.haloEffect >= 0) {
            this.boss.effects().remove(this.haloEffect);
            this.haloEffect = -1;
         }

         for(int i = 0; i < 5; ++i) {
            if (this.spearEffects[i] >= 0) {
               this.boss.effects().remove(this.spearEffects[i]);
               this.spearEffects[i] = -1;
            }
         }

         ACTIVE.remove(this.boss.getUUID(), this);
      }
   }

   private static double smooth(double value) {
      double t = Math.max(0.0D, Math.min(1.0D, value));
      return t * t * (3.0D - 2.0D * t);
   }

   public void finish() {
      super.finish();
   }

   public boolean recovering() {
      return this.tick >= 44;
   }
}
