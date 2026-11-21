package com.groid.cinematics.compat.roaring.kaizo.mixin;

import java.util.List;
import java.util.UUID;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import com.groid.cinematics.compat.roaring.kaizo.KaizoPhase;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   targets = {"net.mcreator.roaring.procedures.StarCrystalOnEntityTickUpdateProcedure"},
   remap = false
)
public final class StarCrystalMixin {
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
      if (level instanceof ServerLevel serverLevel) {
         int life = entity.getPersistentData().getInt("life") + 1;
         entity.getPersistentData().putInt("life", life);
         if (life > 400) {
            entity.discard();
            ci.cancel();
         } else if (!entity.getPersistentData().contains("ownerUUID")) {
            entity.discard();
            ci.cancel();
         } else {
            UUID ownerId = entity.getPersistentData().getUUID("ownerUUID");
            Entity owner = serverLevel.getEntity(ownerId);
            if (owner instanceof LivingEntity) {
               LivingEntity livingOwner = (LivingEntity)owner;
               entity.hasImpulse = true;
               entity.setNoGravity(true);
               entity.noPhysics = false;
               boolean inward = entity.getPersistentData().getBoolean("starwaveInward");
               if (inward) {
                  Vec3 chest = new Vec3(livingOwner.getX(), livingOwner.getY() + 1.4D, livingOwner.getZ());
                  Vec3 pos = entity.position();
                  Vec3 to = chest.subtract(pos);
                  double dist = to.length();
                  if (!(dist < 0.8D) && !(dist <= 1.0E-6D)) {
                     Vec3 dir = to.scale(1.0D / dist);
                     double speed = Math.min(0.25D, 0.18D + dist * 0.19D);
                     Vec3 step = dir.scale(speed);
                     if (sweptDamage(serverLevel, entity, pos, pos.add(step), livingOwner)) {
                        entity.discard();
                        ci.cancel();
                     } else {
                        entity.setDeltaMovement(step);
                        entity.setPos(pos.x + step.x, pos.y + step.y, pos.z + step.z);
                        ci.cancel();
                     }
                  } else {
                     entity.discard();
                     ci.cancel();
                  }
               } else {
                  double vx = entity.getPersistentData().getDouble("vx");
                  double vy = entity.getPersistentData().getDouble("vy");
                  double vz = entity.getPersistentData().getDouble("vz");
                  Vec3 vel = new Vec3(vx, vy, vz);
                  if (vel.lengthSqr() < 1.0E-6D) {
                     vel = entity.getDeltaMovement();
                  }

                  if (vel.lengthSqr() < 1.0E-6D) {
                     Vec3 dir = (new Vec3(livingOwner.getX() - entity.getX(), livingOwner.getY() + 1.4D - entity.getY(), livingOwner.getZ() - entity.getZ())).normalize();
                     vel = dir.scale(0.08D);
                  }

                  Vec3 start = entity.position();
                  Vec3 end = start.add(vel);
                  if (sweptDamage(serverLevel, entity, start, end, livingOwner)) {
                     entity.discard();
                     ci.cancel();
                  } else {
                     entity.setDeltaMovement(vel);
                     entity.setPos(end.x, end.y, end.z);
                     ci.cancel();
                  }
               }
            } else {
               entity.discard();
               ci.cancel();
            }
         }
      } else {
         ci.cancel();
      }
   }

   private static boolean sweptDamage(ServerLevel level, Entity crystal, Vec3 start, Vec3 end, LivingEntity owner) {
      TagKey<EntityType<?>> specialTag = TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("roaring:special_effect"));
      AABB pathBox = (new AABB(start, end)).inflate(0.35D);
      List<Entity> nearby = level.getEntities(crystal, pathBox, (e) -> e instanceof LivingEntity && e != owner && !e.getType().is(specialTag));
      boolean hit = false;
      if (!nearby.isEmpty()) {
         for(Entity tgt : nearby) {
            LivingEntity victim = (LivingEntity)tgt;
            if (victim.isAlive()) {
               int spellLevel = crystal.getPersistentData().getInt("spellLevel");
               if (spellLevel <= 0) {
                  spellLevel = 1;
               }

               float damage = 8.0F + 2.0F * (float)spellLevel;
               DamageSource ds = new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("roaring:dark"))), crystal, owner);
               boolean damaged = !(KaizoPhase.isPhaseTwo(owner)) && !crystal.getPersistentData().getBoolean("groidKaizoProjectile") ? victim.hurt(ds, damage) : KaizoPhase.hurtIgnoringIframes(victim, ds, damage);
               if (damaged) {
                  hit = true;
                  victim.setDeltaMovement(Vec3.ZERO);
                  victim.hasImpulse = true;
               }
            }
         }
      }

      return hit;
   }
}
