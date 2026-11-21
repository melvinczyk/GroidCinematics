package com.groid.cinematics.compat.roaring.kaizo.mixin;

import net.mcreator.roaring.entity.RoaringBladeEastEntity;
import net.mcreator.roaring.entity.RoaringBladeEntity;
import net.mcreator.roaring.entity.RoaringBladeNorthEntity;
import net.mcreator.roaring.entity.RoaringBladeNortheastEntity;
import net.mcreator.roaring.entity.RoaringBladeNorthwestEntity;
import net.mcreator.roaring.entity.RoaringBladeSoutheastEntity;
import net.mcreator.roaring.entity.RoaringBladeSouthwestEntity;
import net.mcreator.roaring.entity.RoaringBladeWestEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import com.groid.cinematics.compat.roaring.kaizo.KaizoController;
import com.groid.cinematics.compat.roaring.kaizo.KaizoPhase;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   targets = {"net.mcreator.roaring.procedures.RoaringBladeOnEntityTickUpdateProcedure"},
   remap = false
)
public final class BladeMixin {
   @Inject(
      method = {"execute"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void onExecute(Entity entity, CallbackInfo ci) {
      if (!KaizoPhase.ownedByPhaseTwo(entity)) {
         return;
      }


      if (entity == null) {
         ci.cancel();
      } else {
         Level level = entity.level();
         if (!(level instanceof ServerLevel)) {
            ci.cancel();
         } else {
            ServerLevel serverLevel = (ServerLevel)level;
            int life = entity.getPersistentData().getInt("lifetime") + 1;
            entity.getPersistentData().putInt("lifetime", life);
            if (life > 200) {
               entity.discard();
               ci.cancel();
            } else if (!entity.getPersistentData().contains("ownerUUID")) {
               entity.discard();
               ci.cancel();
            } else {
               Entity owner = serverLevel.getEntity(entity.getPersistentData().getUUID("ownerUUID"));
               if (!(owner instanceof LivingEntity)) {
                  entity.discard();
                  ci.cancel();
               } else {
                  Entity target = null;
                  if (entity.getPersistentData().contains("targetUUID")) {
                     target = serverLevel.getEntity(entity.getPersistentData().getUUID("targetUUID"));
                  } else if (owner instanceof Mob) {
                     Mob mobOwner = (Mob)owner;
                     target = mobOwner.getTarget();
                  }

                  label116: {
                     if (target instanceof LivingEntity) {
                        LivingEntity living = (LivingEntity)target;
                        if (living.isAlive() && !living.isRemoved()) {
                           break label116;
                        }
                     }

                     if (KaizoPhase.isPhaseTwo(owner)) {
                        net.mcreator.roaring.entity.RoaringKnightEntity kaizoKnight = (net.mcreator.roaring.entity.RoaringKnightEntity)owner;
                        target = KaizoController.lastTarget(kaizoKnight, serverLevel);
                        if (target != null) {
                           entity.getPersistentData().putUUID("targetUUID", target.getUUID());
                        }
                     }
                  }

                  LivingEntity var10000;
                  label110: {
                     if (target instanceof LivingEntity) {
                        LivingEntity living = (LivingEntity)target;
                        if (living.isAlive() && !living.isRemoved()) {
                           var10000 = living;
                           break label110;
                        }
                     }

                     var10000 = null;
                  }

                  LivingEntity livingTarget = var10000;
                  int shootDelay = entity.getPersistentData().getInt("shootDelay");
                  boolean launched = entity.getPersistentData().getBoolean("hasLaunched");
                  boolean stoppedLocking = entity.getPersistentData().getBoolean("stoppedLocking");
                  int flightTime = entity.getPersistentData().getInt("flightTime");
                  double ox = entity.getPersistentData().getDouble("lockOffsetX");
                  double oz = entity.getPersistentData().getDouble("lockOffsetZ");
                  if (!launched && livingTarget == null && !stoppedLocking) {
                     stoppedLocking = true;
                     entity.getPersistentData().putBoolean("stoppedLocking", true);
                     Vec3 storedDirection = new Vec3(entity.getPersistentData().getDouble("dashTargetX") - entity.getX(), entity.getPersistentData().getDouble("dashTargetY") - entity.getY(), entity.getPersistentData().getDouble("dashTargetZ") - entity.getZ());
                     if (storedDirection.lengthSqr() < 1.0E-6D) {
                        storeFallbackDashTarget(entity, (LivingEntity)owner);
                     }
                  }

                  if (!launched && shootDelay > 0) {
                     --shootDelay;
                     entity.getPersistentData().putInt("shootDelay", shootDelay);
                     if (shootDelay == 4 && !stoppedLocking) {
                        stoppedLocking = true;
                        entity.getPersistentData().putBoolean("stoppedLocking", true);
                        if (livingTarget != null) {
                           entity.getPersistentData().putDouble("dashTargetX", livingTarget.getX());
                           entity.getPersistentData().putDouble("dashTargetY", livingTarget.getY() + 1.0D);
                           entity.getPersistentData().putDouble("dashTargetZ", livingTarget.getZ());
                        } else {
                           storeFallbackDashTarget(entity, (LivingEntity)owner);
                        }
                     }

                     if (!stoppedLocking && livingTarget != null) {
                        double bx = livingTarget.getX() + ox;
                        double by = livingTarget.getY() + 1.0D;
                        double bz = livingTarget.getZ() + oz;
                        entity.setPos(bx, by, bz);
                     }

                     entity.setDeltaMovement(Vec3.ZERO);
                     entity.setNoGravity(true);
                     ci.cancel();
                  } else {
                     if (!launched && shootDelay <= 0) {
                        double dashX = entity.getPersistentData().getDouble("dashTargetX");
                        double dashY = entity.getPersistentData().getDouble("dashTargetY");
                        double dashZ = entity.getPersistentData().getDouble("dashTargetZ");
                        double speed = 4.0D * KaizoPhase.projectileSpeedMultiplier(owner);
                        Vec3 direction = new Vec3(dashX - entity.getX(), dashY - entity.getY(), dashZ - entity.getZ());
                        if (direction.lengthSqr() < 1.0E-6D) {
                           storeFallbackDashTarget(entity, (LivingEntity)owner);
                           direction = new Vec3(entity.getPersistentData().getDouble("dashTargetX") - entity.getX(), entity.getPersistentData().getDouble("dashTargetY") - entity.getY(), entity.getPersistentData().getDouble("dashTargetZ") - entity.getZ());
                        }

                        Vec3 dir = direction.normalize().scale(speed);
                        serverLevel.playSound((Player)null, entity.blockPosition(), SoundEvent.createVariableRangeEvent(new ResourceLocation("roaring:entity.knight.slash")), SoundSource.HOSTILE, 1.0F, 1.5F);
                        entity.setDeltaMovement(dir);
                        entity.getPersistentData().putBoolean("hasLaunched", true);
                        entity.setNoGravity(true);
                        entity.getPersistentData().putInt("flightTime", 0);
                        entity.getPersistentData().putDouble("bielggBladePreviousX", entity.getX());
                        entity.getPersistentData().putDouble("bielggBladePreviousY", entity.getY());
                        entity.getPersistentData().putDouble("bielggBladePreviousZ", entity.getZ());
                        launched = true;
                     }

                     if (launched && livingTarget != null) {
                        double currentY = entity.getY();
                        double targetY = livingTarget.getY() + 1.0D;
                        double adjustSpeed = 0.25D;
                        double newY = currentY + (targetY - currentY) * adjustSpeed;
                        entity.setPos(entity.getX(), newY, entity.getZ());
                     }

                     int newFlight = entity.getPersistentData().getInt("flightTime") + 1;
                     entity.getPersistentData().putInt("flightTime", newFlight);
                     Vec3 motion = entity.getDeltaMovement();
                     Vec3 currentPos = entity.position();
                     Vec3 oldPos = entity.getPersistentData().contains("bielggBladePreviousX") ? new Vec3(entity.getPersistentData().getDouble("bielggBladePreviousX"), entity.getPersistentData().getDouble("bielggBladePreviousY"), entity.getPersistentData().getDouble("bielggBladePreviousZ")) : currentPos;
                     Vec3 newPos = currentPos.add(motion);
                     entity.setPos(newPos);
                     Vec3 norm = motion.lengthSqr() > 1.0E-4D ? motion.normalize() : entity.getForward();
                     AABB sweptPath = (new AABB(oldPos, newPos)).inflate(1.15D, 1.1D, 1.15D);
                     applyBladeDamage(serverLevel, entity, owner, sweptPath);
                     Vec3 travelled = newPos.subtract(oldPos);

                     for(int i = 0; i <= 4; ++i) {
                        double factor = (double)i / 4.0D;
                        Vec3 step = oldPos.add(travelled.scale(factor));
                        Vec3 forwardOffset = norm.scale(1.5D);
                        Vec3 hitCenter = step.add(forwardOffset);
                        AABB check = new AABB(hitCenter.x - 0.7D, hitCenter.y - 0.8D, hitCenter.z - 0.7D, hitCenter.x + 0.7D, hitCenter.y + 0.8D, hitCenter.z + 0.7D);
                        applyBladeDamage(serverLevel, entity, owner, check);
                     }

                     AABB lingeringBox = entity.getBoundingBox().inflate(0.452D);
                     applyBladeDamage(serverLevel, entity, owner, lingeringBox);
                     entity.getPersistentData().putDouble("bielggBladePreviousX", newPos.x);
                     entity.getPersistentData().putDouble("bielggBladePreviousY", newPos.y);
                     entity.getPersistentData().putDouble("bielggBladePreviousZ", newPos.z);
                     if (newFlight > 38) {
                        entity.discard();
                     }

                     ci.cancel();
                  }
               }
            }
         }
      }
   }

   private static void storeFallbackDashTarget(Entity blade, LivingEntity owner) {
      Vec3 direction = blade.getLookAngle();
      if (direction.lengthSqr() < 1.0E-6D) {
         direction = owner.getLookAngle();
      }

      if (direction.lengthSqr() < 1.0E-6D) {
         direction = new Vec3(0.0D, 0.0D, 1.0D);
      }

      Vec3 destination = blade.position().add(direction.normalize().scale(32.0D));
      blade.getPersistentData().putDouble("dashTargetX", destination.x);
      blade.getPersistentData().putDouble("dashTargetY", destination.y);
      blade.getPersistentData().putDouble("dashTargetZ", destination.z);
   }

   private static void applyBladeDamage(ServerLevel level, Entity blade, Entity owner, AABB area) {
      for(Entity e2 : level.getEntities(blade, area, (e) -> e instanceof LivingEntity && e != owner && !(e instanceof RoaringBladeEntity) && !(e instanceof RoaringBladeNorthEntity) && !(e instanceof RoaringBladeEastEntity) && !(e instanceof RoaringBladeWestEntity) && !(e instanceof RoaringBladeNortheastEntity) && !(e instanceof RoaringBladeNorthwestEntity) && !(e instanceof RoaringBladeSoutheastEntity) && !(e instanceof RoaringBladeSouthwestEntity))) {
         LivingEntity living = (LivingEntity)e2;
         String hitKey = "groidKaizoHit_" + living.getUUID();
         boolean kaizoBlade = blade.getPersistentData().getBoolean("groidKaizoProjectile");
         if (!kaizoBlade || !blade.getPersistentData().getBoolean(hitKey)) {
            int spellLevel = blade.getPersistentData().getInt("spellLevel");
            if (spellLevel <= 0) {
               spellLevel = 1;
            }

            float damage = kaizoBlade ? 15.0F : 5.0F + 5.0F * (float)spellLevel;
            DamageSource var10000;
            if (KaizoPhase.isPhaseTwo(owner)) {
               net.mcreator.roaring.entity.RoaringKnightEntity knight = (net.mcreator.roaring.entity.RoaringKnightEntity)owner;
               var10000 = level.damageSources().mobAttack(knight);
            } else {
               var10000 = new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("roaring:dark"))), blade, owner != null ? owner : blade);
            }

            DamageSource ds = var10000;
            if (owner instanceof LivingEntity) {
               LivingEntity livingOwner = (LivingEntity)owner;
            }

            boolean damaged = kaizoBlade ? KaizoPhase.hurtIgnoringIframes(living, ds, damage) : living.hurt(ds, damage);
            if (kaizoBlade && damaged) {
               blade.getPersistentData().putBoolean(hitKey, true);
            }

            if (damaged) {
               Vec3 kb = e2.position().subtract(blade.position()).normalize().scale(0.25D);
               e2.setDeltaMovement(e2.getDeltaMovement().add(kb.x, 0.2D, kb.z));
               e2.hasImpulse = true;
            }
         }
      }

   }
}
