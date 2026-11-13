package com.groid.cinematics.added.ember;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import javax.annotation.Nullable;
import com.groid.cinematics.added.ember.entity.AFGmeteorEntity;
import com.groid.cinematics.added.ember.entity.AncientFlameCircleEntity;
import com.groid.cinematics.added.ember.entity.FGAMagmaBeamEntity;
import com.groid.cinematics.added.ember.entity.FireGargoyleEntity;
import com.groid.cinematics.added.ember.entity.FireTornadoFGAEntity;
import com.groid.cinematics.added.ember.entity.ISHighspikeatkEntity;
import com.groid.cinematics.added.ember.entity.ISIceBeamATKEntity;
import com.groid.cinematics.added.ember.entity.ISIceSpikeEntity;
import com.groid.cinematics.added.ember.entity.ISMissileProjectileEntity;
import com.groid.cinematics.added.ember.entity.ISSpikeBombProjectileEntity;
import com.groid.cinematics.added.ember.entity.IceSentinelEntity;
import com.groid.cinematics.added.ember.entity.MagmaGargoyleBallEntity;
import com.groid.cinematics.added.ember.EiAttributes;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.projectile.DragonFireball;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.phys.Vec3;

public final class EmberCCManager {
   public static final double MAX_CC_RESISTANCE = 1.5D;
   private static final double MIN_VECTOR_LEN_SQR = 1.0E-6D;
   public static final String BOSS_IMMUNITY_TAG = "ember_and_icicle_protected_boss";
   public static final String BOSS_ATTACK_SOURCE_TAG = "ember_and_icicle_boss_attack_source";
   private static final Set<EntityType<?>> PROTECTED_BOSS_TYPES = Collections.newSetFromMap(new ConcurrentHashMap());
   private static final Set<EntityType<?>> BOSS_AUXILIARY_ATTACK_TYPES = Collections.newSetFromMap(new ConcurrentHashMap());

   private EmberCCManager() {
   }

   public static void registerProtectedBossType(@Nullable EntityType<?> entityType) {
      if (entityType != null) {
         PROTECTED_BOSS_TYPES.add(entityType);
      }

   }

   public static void registerBossAuxiliaryAttackType(@Nullable EntityType<?> entityType) {
      if (entityType != null) {
         BOSS_AUXILIARY_ATTACK_TYPES.add(entityType);
      }

   }

   public static boolean isProtectedBoss(@Nullable Entity entity) {
      if (entity == null) {
         return false;
      } else if (!(entity instanceof FireGargoyleEntity) && !(entity instanceof IceSentinelEntity) && !(entity instanceof EnderDragon) && !(entity instanceof WitherBoss)) {
         if (PROTECTED_BOSS_TYPES.contains(entity.getType())) {
            return true;
         } else {
            return entity.getTags().contains("ember_and_icicle_protected_boss") || entity.getPersistentData().getBoolean("ember_and_icicle_protected_boss");
         }
      } else {
         return true;
      }
   }

   @Nullable
   public static Entity resolveResponsibleAttacker(@Nullable Entity source) {
      Entity current = source;

      for(int depth = 0; depth < 4 && current != null; ++depth) {
         Entity nextOwner;
         label60: {
            nextOwner = null;
            if (current instanceof ISSpikeBombProjectileEntity spikeBomb) {
               if (spikeBomb.owner != null) {
                  nextOwner = spikeBomb.owner;
                  break label60;
               }
            }

            if (current instanceof ISMissileProjectileEntity missile) {
               if (missile.owner != null) {
                  nextOwner = missile.owner;
                  break label60;
               }
            }

            if (current instanceof Projectile projectile) {
               if (projectile.getOwner() != null) {
                  nextOwner = projectile.getOwner();
                  break label60;
               }
            }

            if (current instanceof TraceableEntity traceable) {
               if (traceable.getOwner() != null) {
                  nextOwner = traceable.getOwner();
                  break label60;
               }
            }

            if (current instanceof OwnableEntity ownable) {
               if (ownable.getOwner() != null) {
                  nextOwner = ownable.getOwner();
               }
            }
         }

         if (nextOwner == null || nextOwner == current) {
            break;
         }

         current = nextOwner;
      }

      return current;
   }

   public static boolean isBossAttackSource(@Nullable Entity attackerOrProjectile) {
      if (attackerOrProjectile == null) {
         return false;
      } else if (isProtectedBoss(attackerOrProjectile)) {
         return true;
      } else {
         Entity resolvedOwner = resolveResponsibleAttacker(attackerOrProjectile);
         if (resolvedOwner != null && isProtectedBoss(resolvedOwner)) {
            return true;
         } else if (!(attackerOrProjectile instanceof MagmaGargoyleBallEntity) && !(attackerOrProjectile instanceof AFGmeteorEntity) && !(attackerOrProjectile instanceof FGAMagmaBeamEntity) && !(attackerOrProjectile instanceof FireTornadoFGAEntity) && !(attackerOrProjectile instanceof AncientFlameCircleEntity) && !(attackerOrProjectile instanceof ISSpikeBombProjectileEntity) && !(attackerOrProjectile instanceof ISMissileProjectileEntity) && !(attackerOrProjectile instanceof ISIceBeamATKEntity) && !(attackerOrProjectile instanceof ISIceSpikeEntity) && !(attackerOrProjectile instanceof ISHighspikeatkEntity) && !(attackerOrProjectile instanceof DragonFireball) && !(attackerOrProjectile instanceof WitherSkull)) {
            if (BOSS_AUXILIARY_ATTACK_TYPES.contains(attackerOrProjectile.getType())) {
               return true;
            } else {
               return attackerOrProjectile.getTags().contains("ember_and_icicle_boss_attack_source") || attackerOrProjectile.getPersistentData().getBoolean("ember_and_icicle_boss_attack_source");
            }
         } else {
            return true;
         }
      }
   }

   public static EmberCCManager.CCPolicy getDefaultOffensivePolicy(@Nullable Entity attackerOrProjectile) {
      return isBossAttackSource(attackerOrProjectile) ? EmberCCManager.CCPolicy.IGNORE_CC : EmberCCManager.CCPolicy.NORMAL;
   }

   public static EmberCCManager.CCPolicy getDefaultOffensivePolicy(@Nullable DamageSource damageSource) {
      if (damageSource == null) {
         return EmberCCManager.CCPolicy.NORMAL;
      } else {
         return !isBossAttackSource(damageSource.getEntity()) && !isBossAttackSource(damageSource.getDirectEntity()) ? EmberCCManager.CCPolicy.NORMAL : EmberCCManager.CCPolicy.IGNORE_CC;
      }
   }

   public static boolean isBossImmuneToDisplacement(@Nullable Entity attacker, @Nullable LivingEntity target, boolean bypassBossImmunity) {
      if (target == null) {
         return true;
      } else {
         Entity resolvedAttacker = resolveResponsibleAttacker(attacker);
         if ((attacker == null || attacker != target) && (resolvedAttacker == null || resolvedAttacker != target)) {
            if (!isProtectedBoss(target)) {
               return false;
            } else {
               return !bypassBossImmunity;
            }
         } else {
            return false;
         }
      }
   }

   public static double getCCResistance(@Nullable LivingEntity entity) {
      if (entity == null) {
         return 0.0D;
      } else {
         Attribute ccAttr = (Attribute)EiAttributes.CCRESISTANCE.get();
         if (ccAttr == null) {
            return 0.0D;
         } else {
            AttributeInstance instance = entity.getAttribute(ccAttr);
            if (instance == null) {
               return 0.0D;
            } else {
               double value = instance.getValue();
               return !Double.isNaN(value) && !Double.isInfinite(value) ? Mth.clamp(value, 0.0D, 1.5D) : 0.0D;
            }
         }
      }
   }

   public static double getBaseCCMultiplier(@Nullable LivingEntity target) {
      if (target != null && target.isAlive()) {
         double ccRes = getCCResistance(target);
         return 1.0D - Mth.clamp(ccRes / 1.5D, 0.0D, 1.0D);
      } else {
         return 0.0D;
      }
   }

   public static double getEffectiveMultiplier(@Nullable Entity attacker, @Nullable LivingEntity target, @Nullable EmberCCManager.CCPolicy policy, double maxMitigation, boolean bypassBossImmunity) {
      if (!isValidDisplacementTarget(target)) {
         return 0.0D;
      } else if (isBossImmuneToDisplacement(attacker, target, bypassBossImmunity)) {
         return 0.0D;
      } else {
         EmberCCManager.CCPolicy effectivePolicy = policy != null ? policy : getDefaultOffensivePolicy(attacker);
         if (bypassBossImmunity && isProtectedBoss(target)) {
            if (effectivePolicy == EmberCCManager.CCPolicy.IGNORE_CC) {
               return 1.0D;
            } else {
               double rawMitigation = Mth.clamp(getCCResistance(target) / 1.5D, 0.0D, 1.0D);
               double clampedCap = Mth.clamp(maxMitigation, 0.0D, 1.0D);
               if (clampedCap < 1.0D) {
                  return 1.0D - Math.min(rawMitigation, clampedCap);
               } else {
                  return rawMitigation >= 1.0D ? 1.0D : 1.0D - rawMitigation;
               }
            }
         } else {
            switch (effectivePolicy) {
               case IGNORE_CC:
                  return 1.0D;
               case LIMITED_CC:
                  double rawMitigation = Mth.clamp(getCCResistance(target) / 1.5D, 0.0D, 1.0D);
                  double clampedCap = Mth.clamp(maxMitigation, 0.0D, 1.0D);
                  double effectiveMitigation = Math.min(rawMitigation, clampedCap);
                  return 1.0D - effectiveMitigation;
               case NORMAL:
               default:
                  return getBaseCCMultiplier(target);
            }
         }
      }
   }

   public static double getEffectiveMultiplier(@Nullable Entity attacker, @Nullable LivingEntity target, @Nullable EmberCCManager.CCPolicy policy) {
      return getEffectiveMultiplier(attacker, target, policy, 1.0D, false);
   }

   public static double getEffectiveMultiplier(@Nullable Entity attacker, @Nullable LivingEntity target) {
      return getEffectiveMultiplier(attacker, target, getDefaultOffensivePolicy(attacker), 1.0D, false);
   }

   public static boolean applyDirectionalPush(@Nullable Entity attacker, @Nullable LivingEntity target, double directionX, double directionZ, double horizontalStrength, double verticalLift, EmberCCManager.VelocityMode mode, @Nullable EmberCCManager.CCPolicy policy, double maxMitigation, boolean bypassBossImmunity) {
      if (!isServerSideValidTarget(target)) {
         return false;
      } else {
         double multiplier = getEffectiveMultiplier(attacker, target, policy, maxMitigation, bypassBossImmunity);
         if (multiplier <= 0.0D) {
            return false;
         } else {
            Vec3 horizDir = normalizeHorizontalOrFallback(directionX, directionZ, attacker, target);
            double scaledHoriz = Math.max(0.0D, horizontalStrength) * multiplier;
            double scaledVert = verticalLift * multiplier;
            if (scaledHoriz == 0.0D && scaledVert == 0.0D) {
               return false;
            } else {
               double vx = horizDir.x * scaledHoriz;
               double vz = horizDir.z * scaledHoriz;
               applyVelocityVector(target, vx, scaledVert, vz, mode != null ? mode : EmberCCManager.VelocityMode.ADD);
               return true;
            }
         }
      }
   }

   public static boolean applyKnockbackFromSource(@Nullable Entity attacker, @Nullable LivingEntity target, double horizontalStrength, double verticalLift, EmberCCManager.VelocityMode mode, @Nullable EmberCCManager.CCPolicy policy) {
      if (target == null) {
         return false;
      } else {
         double dx = attacker != null ? target.getX() - attacker.getX() : 0.0D;
         double dz = attacker != null ? target.getZ() - attacker.getZ() : 0.0D;
         return applyDirectionalPush(attacker, target, dx, dz, horizontalStrength, verticalLift, mode, policy, 1.0D, false);
      }
   }

   public static boolean applyPostHurtKnockback(@Nullable Entity attacker, @Nullable LivingEntity target, @Nullable Vec3 preHitVel, double horizontalStrength, double verticalLift, boolean preserveVanillaHurtDelta, @Nullable EmberCCManager.CCPolicy policy) {
      if (!isServerSideValidTarget(target)) {
         return false;
      } else {
         Vec3 currentVel = target.getDeltaMovement();
         Vec3 baseVel = preHitVel != null ? preHitVel : currentVel;
         double multiplier = getEffectiveMultiplier(attacker, target, policy, 1.0D, false);
         if (multiplier <= 0.0D) {
            if (preHitVel != null) {
               target.setDeltaMovement(baseVel);
               target.hurtMarked = true;
            }

            return false;
         } else {
            double dx = attacker != null ? target.getX() - attacker.getX() : 0.0D;
            double dz = attacker != null ? target.getZ() - attacker.getZ() : 0.0D;
            Vec3 horizDir = normalizeHorizontalOrFallback(dx, dz, attacker, target);
            Vec3 pushVec = horizDir.scale(Math.max(0.0D, horizontalStrength));
            Vec3 totalOffensiveDelta;
            if (preserveVanillaHurtDelta && preHitVel != null) {
               Vec3 vanillaKnockbackDelta = currentVel.subtract(baseVel);
               totalOffensiveDelta = vanillaKnockbackDelta.add(pushVec.x, verticalLift, pushVec.z).scale(multiplier);
            } else {
               totalOffensiveDelta = (new Vec3(pushVec.x, verticalLift, pushVec.z)).scale(multiplier);
            }

            target.setDeltaMovement(baseVel.add(totalOffensiveDelta));
            syncMotion(target);
            return true;
         }
      }
   }

   public static boolean applyPostHurtKnockback(@Nullable Entity attacker, @Nullable LivingEntity target, @Nullable Vec3 preHitVel, double horizontalStrength, double verticalLift, @Nullable EmberCCManager.CCPolicy policy) {
      return applyPostHurtKnockback(attacker, target, preHitVel, horizontalStrength, verticalLift, false, policy);
   }

   public static boolean applyRadialPush(@Nullable Entity attacker, @Nullable LivingEntity target, @Nullable Vec3 originPos, double maxRadius, double horizontalStrength, double verticalLift, boolean scaleByProximity, EmberCCManager.VelocityMode mode, @Nullable EmberCCManager.CCPolicy policy) {
      if (isServerSideValidTarget(target) && originPos != null) {
         double multiplier = getEffectiveMultiplier(attacker, target, policy, 1.0D, false);
         if (multiplier <= 0.0D) {
            return false;
         } else {
            Vec3 diff3D = target.position().subtract(originPos);
            double dist3D = diff3D.length();
            double proximityFactor = 1.0D;
            if (scaleByProximity && maxRadius > 0.0D) {
               if (dist3D >= maxRadius) {
                  return false;
               }

               proximityFactor = Mth.clamp(1.0D - dist3D / maxRadius, 0.0D, 1.0D);
            }

            double finalScale = proximityFactor * multiplier;
            if (finalScale <= 0.0D) {
               return false;
            } else {
               Vec3 horizDir = normalizeHorizontalOrFallback(diff3D.x, diff3D.z, attacker, target);
               double vx = horizDir.x * Math.max(0.0D, horizontalStrength) * finalScale;
               double vy = verticalLift * finalScale;
               double vz = horizDir.z * Math.max(0.0D, horizontalStrength) * finalScale;
               applyVelocityVector(target, vx, vy, vz, mode != null ? mode : EmberCCManager.VelocityMode.ADD);
               return true;
            }
         }
      } else {
         return false;
      }
   }

   public static boolean applyRadialPush(@Nullable Entity attacker, @Nullable LivingEntity target, @Nullable Vec3 originPos, double maxRadius, double horizontalStrength, double verticalLift, boolean scaleByProximity, @Nullable EmberCCManager.CCPolicy policy) {
      return applyRadialPush(attacker, target, originPos, maxRadius, horizontalStrength, verticalLift, scaleByProximity, EmberCCManager.VelocityMode.ADD, policy);
   }

   public static boolean applyRadialPush3D(@Nullable Entity attacker, @Nullable LivingEntity target, @Nullable Vec3 originPos, double maxRadius, double strength3D, double extraVerticalLift, boolean scaleByProximity, EmberCCManager.VelocityMode mode, @Nullable EmberCCManager.CCPolicy policy) {
      if (isServerSideValidTarget(target) && originPos != null) {
         double multiplier = getEffectiveMultiplier(attacker, target, policy, 1.0D, false);
         if (multiplier <= 0.0D) {
            return false;
         } else {
            Vec3 diff = target.position().subtract(originPos);
            double dist = diff.length();
            double proximityFactor = 1.0D;
            if (scaleByProximity && maxRadius > 0.0D) {
               if (dist >= maxRadius) {
                  return false;
               }

               proximityFactor = Mth.clamp(1.0D - dist / maxRadius, 0.0D, 1.0D);
            }

            double finalScale = proximityFactor * multiplier;
            if (finalScale <= 0.0D) {
               return false;
            } else {
               Vec3 dir3D = diff.lengthSqr() > 1.0E-6D ? diff.normalize() : new Vec3(0.0D, 1.0D, 0.0D);
               double vx = dir3D.x * Math.max(0.0D, strength3D) * finalScale;
               double vy = (dir3D.y * Math.max(0.0D, strength3D) + extraVerticalLift) * finalScale;
               double vz = dir3D.z * Math.max(0.0D, strength3D) * finalScale;
               applyVelocityVector(target, vx, vy, vz, mode != null ? mode : EmberCCManager.VelocityMode.ADD);
               return true;
            }
         }
      } else {
         return false;
      }
   }

   public static boolean applyPullTowards(@Nullable Entity attacker, @Nullable LivingEntity target, @Nullable Vec3 originPos, double horizontalPull, double verticalLift, boolean resetFallDistance, EmberCCManager.VelocityMode mode, @Nullable EmberCCManager.CCPolicy policy) {
      if (isServerSideValidTarget(target) && originPos != null) {
         double multiplier = getEffectiveMultiplier(attacker, target, policy, 1.0D, false);
         if (multiplier <= 0.0D) {
            return false;
         } else {
            double dx = originPos.x - target.getX();
            double dz = originPos.z - target.getZ();
            double horizDistSqr = dx * dx + dz * dz;
            if (horizDistSqr <= 0.05D && verticalLift == 0.0D) {
               return false;
            } else {
               double vx = 0.0D;
               double vz = 0.0D;
               if (horizDistSqr > 1.0E-6D && horizontalPull > 0.0D) {
                  double invLen = 1.0D / Math.sqrt(horizDistSqr);
                  vx = dx * invLen * horizontalPull * multiplier;
                  vz = dz * invLen * horizontalPull * multiplier;
               }

               double vy = verticalLift * multiplier;
               applyVelocityVector(target, vx, vy, vz, mode != null ? mode : EmberCCManager.VelocityMode.ADD);
               if (resetFallDistance) {
                  target.resetFallDistance();
               }

               return true;
            }
         }
      } else {
         return false;
      }
   }

   public static boolean applyPullTowards3D(@Nullable Entity attacker, @Nullable LivingEntity target, @Nullable Vec3 originPos, double pullStrength3D, boolean scaleByDistance, boolean resetFallDistance, EmberCCManager.VelocityMode mode, @Nullable EmberCCManager.CCPolicy policy) {
      if (isServerSideValidTarget(target) && originPos != null) {
         double multiplier = getEffectiveMultiplier(attacker, target, policy, 1.0D, false);
         if (multiplier <= 0.0D) {
            return false;
         } else {
            Vec3 delta3D = originPos.subtract(target.position());
            if (delta3D.lengthSqr() <= 0.05D) {
               return false;
            } else {
               Vec3 pullVec = scaleByDistance ? delta3D.scale(Math.max(0.0D, pullStrength3D) * multiplier) : delta3D.normalize().scale(Math.max(0.0D, pullStrength3D) * multiplier);
               applyVelocityVector(target, pullVec.x, pullVec.y, pullVec.z, mode != null ? mode : EmberCCManager.VelocityMode.ADD);
               if (resetFallDistance) {
                  target.resetFallDistance();
               }

               return true;
            }
         }
      } else {
         return false;
      }
   }

   public static boolean applyPostHurtVerticalLaunch(@Nullable Entity attacker, @Nullable LivingEntity target, @Nullable Vec3 preHitVel, double verticalBoost, double horizontalDamping, @Nullable EmberCCManager.CCPolicy policy) {
      if (!isServerSideValidTarget(target)) {
         return false;
      } else {
         Vec3 baseVel = preHitVel != null ? preHitVel : target.getDeltaMovement();
         double multiplier = getEffectiveMultiplier(attacker, target, policy, 1.0D, false);
         if (multiplier <= 0.0D) {
            if (preHitVel != null) {
               target.setDeltaMovement(baseVel);
               target.hurtMarked = true;
            }

            return false;
         } else {
            double clampedDamping = Mth.clamp(horizontalDamping, 0.0D, 1.0D);
            double horizRetain = 1.0D - clampedDamping * multiplier;
            double keptVx = baseVel.x * horizRetain;
            double keptVz = baseVel.z * horizRetain;
            double baseVy = baseVel.y < 0.0D ? baseVel.y * (1.0D - multiplier) : baseVel.y;
            double newVy = baseVy + verticalBoost * multiplier;
            target.setDeltaMovement(keptVx, newVy, keptVz);
            syncMotion(target);
            return true;
         }
      }
   }

   public static boolean isValidDisplacementTarget(@Nullable LivingEntity target) {
      return target != null && target.isAlive() && !target.isRemoved();
   }

   private static boolean isServerSideValidTarget(@Nullable LivingEntity target) {
      return isValidDisplacementTarget(target) && !target.level().isClientSide();
   }

   private static void applyVelocityVector(LivingEntity target, double vx, double vy, double vz, EmberCCManager.VelocityMode mode) {
      if (Double.isFinite(vx) && Double.isFinite(vy) && Double.isFinite(vz)) {
         Vec3 current = target.getDeltaMovement();
         switch (mode) {
            case SET:
               target.setDeltaMovement(vx, vy, vz);
               break;
            case REPLACE_HORIZONTAL_ADD_Y:
               target.setDeltaMovement(vx, current.y + vy, vz);
               break;
            case ADD:
            default:
               target.setDeltaMovement(current.add(vx, vy, vz));
         }

         syncMotion(target);
      }
   }

   public static void syncMotion(@Nullable LivingEntity target) {
      if (target != null) {
         target.hasImpulse = true;
         target.hurtMarked = true;
      }

   }

   private static Vec3 normalizeHorizontalOrFallback(double dx, double dz, @Nullable Entity attacker, @Nullable LivingEntity target) {
      if (Double.isFinite(dx) && Double.isFinite(dz)) {
         double lenSqr = dx * dx + dz * dz;
         if (lenSqr > 1.0E-6D) {
            double invLen = 1.0D / Math.sqrt(lenSqr);
            return new Vec3(dx * invLen, 0.0D, dz * invLen);
         }
      }

      Entity resolvedAttacker = resolveResponsibleAttacker(attacker);
      Entity lookSource = resolvedAttacker != null ? resolvedAttacker : attacker;
      if (lookSource != null) {
         Vec3 look = lookSource.getLookAngle();
         double lookHorizSqr = look.x * look.x + look.z * look.z;
         if (lookHorizSqr > 1.0E-6D) {
            double invLen = 1.0D / Math.sqrt(lookHorizSqr);
            return new Vec3(look.x * invLen, 0.0D, look.z * invLen);
         }
      }

      if (target != null) {
         Vec3 back = target.getLookAngle().scale(-1.0D);
         double backHorizSqr = back.x * back.x + back.z * back.z;
         if (backHorizSqr > 1.0E-6D) {
            double invLen = 1.0D / Math.sqrt(backHorizSqr);
            return new Vec3(back.x * invLen, 0.0D, back.z * invLen);
         }
      }

      return new Vec3(0.0D, 0.0D, 1.0D);
   }

   public static enum CCPolicy {
      NORMAL,
      IGNORE_CC,
      LIMITED_CC;

      // $FF: synthetic method
      private static EmberCCManager.CCPolicy[] $values() {
         return new EmberCCManager.CCPolicy[]{NORMAL, IGNORE_CC, LIMITED_CC};
      }
   }

   public static enum VelocityMode {
      ADD,
      REPLACE_HORIZONTAL_ADD_Y,
      SET;

      // $FF: synthetic method
      private static EmberCCManager.VelocityMode[] $values() {
         return new EmberCCManager.VelocityMode[]{ADD, REPLACE_HORIZONTAL_ADD_Y, SET};
      }
   }
}
