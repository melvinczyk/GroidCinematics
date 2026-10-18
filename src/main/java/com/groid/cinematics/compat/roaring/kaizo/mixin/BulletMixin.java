package com.groid.cinematics.compat.roaring.kaizo.mixin;

import java.util.List;
import net.mcreator.roaring.init.RoaringModParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import com.groid.cinematics.compat.roaring.kaizo.KaizoPhase;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   targets = {"net.mcreator.roaring.procedures.BulletOnEntityTickUpdateProcedure"},
   remap = false
)
public final class BulletMixin {
   @Inject(
      method = {"execute"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void onExecute(Entity entity, CallbackInfo ci) {
      if (!KaizoPhase.ownedByPhaseTwo(entity)) {
         return;
      }


      Level level = entity.level();
      if (!(level instanceof ServerLevel level2)) {
         ci.cancel();
      } else {
         int life = entity.getPersistentData().getInt("lifeTime") + 1;
         entity.getPersistentData().putInt("lifeTime", life);
         if (life > 160) {
            entity.discard();
            ci.cancel();
         } else {
            entity.setNoGravity(true);
            entity.setNoGravity(true);
            entity.setInvisible(false);
            Vec3 motion = entity.getDeltaMovement();
            double speed = motion.length();
            Vec3 trailPos = entity.position().subtract(motion.normalize().scale(Math.max(0.1D, speed * 1.5D)));
            level2.sendParticles((SimpleParticleType)RoaringModParticleTypes.TRAIL.get(), trailPos.x, trailPos.y + (double)entity.getBbHeight() * 0.5D, trailPos.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            if (!entity.getPersistentData().contains("ownerUUID")) {
               ci.cancel();
            } else {
               Entity owner = level2.getEntity(entity.getPersistentData().getUUID("ownerUUID"));
               if (owner == null) {
                  ci.cancel();
               } else {
                  Entity target = null;
                  if (entity.getPersistentData().contains("targetUUID")) {
                     target = level2.getEntity(entity.getPersistentData().getUUID("targetUUID"));
                  } else if (owner instanceof Mob) {
                     Mob mobOwner = (Mob)owner;
                     target = mobOwner.getTarget();
                  }

                  if (target == null || target == owner || !target.isAlive()) {
                     List<LivingEntity> potentialTargets = level2.getEntitiesOfClass(LivingEntity.class, entity.getBoundingBox().inflate(24.0D), (e) -> e != owner && e.isAlive() && !(e instanceof ArmorStand));
                     LivingEntity closest = null;
                     double minDist = Double.MAX_VALUE;

                     for(LivingEntity e : potentialTargets) {
                        double dist = e.distanceToSqr(entity);
                        if (dist < minDist) {
                           minDist = dist;
                           closest = e;
                        }
                     }

                     if (closest != null) {
                        target = closest;
                        entity.getPersistentData().putUUID("targetUUID", closest.getUUID());
                     }
                  }

                  if (target != null && target != owner && target.isAlive()) {
                     int homingDelay = entity.getPersistentData().getInt("homingDelay");
                     if (homingDelay <= 0) {
                        homingDelay = 4;
                     }

                     entity.getPersistentData().putInt("homingDelay", homingDelay);
                     if (life >= homingDelay) {
                        Vec3 bulletPos = entity.position();
                        Vec3 currentVel = entity.getDeltaMovement();
                        if (currentVel.lengthSqr() < 1.0E-6D) {
                           currentVel = new Vec3(0.0D, 0.0D, 0.1D);
                        }

                        int retargetCd = entity.getPersistentData().getInt("homingTick");
                        if (retargetCd <= 0) {
                           Vec3 targetPos = target.position().add(0.0D, (double)target.getBbHeight() * 0.6D, 0.0D);
                           entity.getPersistentData().putDouble("lockX", targetPos.x);
                           entity.getPersistentData().putDouble("lockY", targetPos.y);
                           entity.getPersistentData().putDouble("lockZ", targetPos.z);
                           entity.getPersistentData().putInt("homingTick", 5);
                        } else {
                           entity.getPersistentData().putInt("homingTick", retargetCd - 1);
                        }

                        Vec3 lockPos = new Vec3(entity.getPersistentData().getDouble("lockX"), entity.getPersistentData().getDouble("lockY"), entity.getPersistentData().getDouble("lockZ"));
                        Vec3 toLock = lockPos.subtract(bulletPos);
                        double distance = toLock.length();
                        Vec3 desiredDir = toLock.normalize();
                        double speedMultiplier = KaizoPhase.projectileSpeedMultiplier(owner);
                        double baseSpeed = 0.39D * speedMultiplier;
                        double steeringStrength = distance > 5.5D ? 0.3D : 0.2D;
                        double verticalStrength = 0.12D;
                        double angleDiff = currentVel.normalize().dot(desiredDir);
                        double turnIntensity = 1.0D - angleDiff;
                        double dynamicSpeed = baseSpeed * (1.0D - turnIntensity * 0.2D) + turnIntensity * 0.12D;
                        Vec3 blendedDir = currentVel.normalize().lerp(desiredDir, steeringStrength).normalize();
                        double dy = lockPos.y - bulletPos.y;
                        double vy = dy * verticalStrength;
                        vy = Math.max(-0.25D * speedMultiplier, Math.min(0.25D * speedMultiplier, vy));
                        Vec3 newVel = new Vec3(blendedDir.x * dynamicSpeed, vy, blendedDir.z * dynamicSpeed);
                        entity.setDeltaMovement(newVel);
                        float yaw = (float)(Math.toDegrees(Math.atan2(newVel.z, newVel.x)) - 90.0D);
                        entity.setYRot(yaw);
                        entity.yRotO = yaw;
                        entity.setYHeadRot(yaw);
                     }
                  }

                  Vec3 vel = entity.getDeltaMovement();
                  entity.setPos(entity.getX() + vel.x, entity.getY() + vel.y, entity.getZ() + vel.z);
                  AABB hitbox = entity.getBoundingBox().inflate(0.45D);
                  List<Entity> hits = level2.getEntities(entity, hitbox, (e) -> e instanceof LivingEntity && e != owner && e.getType() != entity.getType());
                  if (!hits.isEmpty()) {
                     for(Entity e2 : hits) {
                        LivingEntity victim = (LivingEntity)e2;
                        if (victim.isAlive()) {
                           int spellLevel = entity.getPersistentData().getInt("spellLevel");
                           if (spellLevel <= 0) {
                              spellLevel = 1;
                           }

                           float damage = 6.0F + 6.0F * (float)spellLevel;
                           DamageSource ds = new DamageSource(level2.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("roaring:dark"))), entity, owner);
                           if (owner instanceof LivingEntity) {
                              LivingEntity livingOwner = (LivingEntity)owner;
                           }

                           if (entity.getPersistentData().getBoolean("groidKaizoProjectile")) {
                              KaizoPhase.hurtIgnoringIframes(victim, ds, damage);
                           } else {
                              victim.hurt(ds, damage);
                           }

                           entity.discard();
                           ci.cancel();
                           return;
                        }
                     }
                  }

                  ci.cancel();
               }
            }
         }
      }
   }
}
