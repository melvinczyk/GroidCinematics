package com.groid.cinematics.compat.roaring.kaizo.mixin;

import java.lang.reflect.Method;
import java.util.List;
import java.util.UUID;
import net.mcreator.roaring.entity.RoaringKnightEntity;
import net.mcreator.roaring.entity.StarShardEntity;
import net.mcreator.roaring.init.RoaringModEntities;
import net.mcreator.roaring.init.RoaringModParticleTypes;
import net.mcreator.roaring.procedures.DarkCrystalExplosionPlayerProcedure;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import com.groid.cinematics.compat.roaring.kaizo.KaizoPhase;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow.Pickup;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   targets = {"net.mcreator.roaring.procedures.DarkCrystalOnEntityTickUpdateProcedure"},
   remap = false
)
public final class DarkCrystalMixin {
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
         if (life > 200) {
            entity.discard();
            ci.cancel();
         } else if (!entity.getPersistentData().contains("ownerUUID")) {
            entity.discard();
            ci.cancel();
         } else {
            UUID ownerId = entity.getPersistentData().getUUID("ownerUUID");
            Entity owner = serverLevel.getEntity(ownerId);
            if (!(owner instanceof LivingEntity)) {
               entity.discard();
               ci.cancel();
            } else {
               LivingEntity knight = (LivingEntity)owner;
               if (entity.getPersistentData().getBoolean("detonationPending")) {
                  handleGroundDetonation(serverLevel, entity);
                  ci.cancel();
               } else if (entity.getPersistentData().getBoolean("pullingBack")) {
                  handlePullback(serverLevel, entity, knight);
                  handleCrystalCollision(serverLevel, entity, knight);
                  ci.cancel();
               } else {
                  entity.noPhysics = true;
                  entity.setNoGravity(true);
                  double vx = entity.getPersistentData().getDouble("vx");
                  double vy = entity.getPersistentData().getDouble("vy");
                  double vz = entity.getPersistentData().getDouble("vz");
                  Vec3 vel = new Vec3(vx, vy, vz);
                  if (vel.length() < 1.0E-6D) {
                     vel = new Vec3(0.0D, 0.0D, 0.2D);
                  }

                  Vec3 newPos = entity.position().add(vel);
                  entity.setDeltaMovement(vel);
                  entity.setPos(newPos.x, newPos.y, newPos.z);
                  if (entity.distanceTo(knight) > 46.0F) {
                     entity.discard();
                     ci.cancel();
                  } else {
                     handleCrystalCollision(serverLevel, entity, knight);
                     boolean hitGround = !serverLevel.getBlockState(entity.blockPosition()).isAir();
                     if (hitGround) {
                        entity.getPersistentData().putBoolean("detonationPending", true);
                        entity.getPersistentData().putInt("detonationDelay", 0);
                        entity.setDeltaMovement(Vec3.ZERO);
                     }

                     ci.cancel();
                  }
               }
            }
         }
      } else {
         ci.cancel();
      }
   }

   private static void handleCrystalCollision(ServerLevel level, Entity entity, Entity owner) {
      List<Entity> affected = level.getEntities(entity, entity.getBoundingBox().inflate(0.4D), (e) -> e instanceof LivingEntity && e != entity);
      UUID ownerUUID = entity.getPersistentData().contains("ownerUUID") ? entity.getPersistentData().getUUID("ownerUUID") : null;

      for(Entity e2 : affected) {
         if ((ownerUUID == null || !e2.getUUID().equals(ownerUUID)) && !(e2 instanceof RoaringKnightEntity) && e2 instanceof LivingEntity living) {
            int spellLevel = entity.getPersistentData().getInt("spellLevel");
            if (spellLevel <= 0) {
               spellLevel = 1;
            }

            float damage = 5.0F + 5.0F * (float)spellLevel;
            DamageSource ds = new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("roaring:dark"))), entity, owner != null ? owner : entity);
            if (owner instanceof LivingEntity livingOwner) {
            }

            if (!(KaizoPhase.isPhaseTwo(owner)) && !entity.getPersistentData().getBoolean("groidKaizoProjectile")) {
               living.hurt(ds, damage);
            } else {
               KaizoPhase.hurtIgnoringIframes(living, ds, damage);
            }
         }
      }

   }

   private static void handlePullback(ServerLevel level, Entity entity, LivingEntity knight) {
      int pullTimer = entity.getPersistentData().getInt("pullTimer") + 1;
      entity.getPersistentData().putInt("pullTimer", pullTimer);
      Vec3 toKnight = knight.position().add(0.0D, 1.2D, 0.0D).subtract(entity.position());
      double distance = toKnight.length();
      Vec3 dir = toKnight.normalize();
      double speed = Math.min(0.14D, 0.03D + distance * 0.03D);
      Vec3 move = dir.scale(speed);
      entity.setDeltaMovement(move);
      entity.setPos(entity.getX() + move.x, entity.getY() + move.y, entity.getZ() + move.z);
      if (level.random.nextFloat() < 0.6F) {
         level.sendParticles((SimpleParticleType)RoaringModParticleTypes.CHARGE.get(), entity.getX(), entity.getY(), entity.getZ(), 1, (level.random.nextDouble() - 0.5D) * 0.1D, (level.random.nextDouble() - 0.5D) * 0.1D, (level.random.nextDouble() - 0.5D) * 0.1D, 0.0D);
      }

      if (pullTimer == 1) {
         DarkCrystalExplosionPlayerProcedure.execute(entity);
      }

      if (pullTimer >= 30) {
         explodeAround(level, entity);
      }

   }

   private static void explodeAround(ServerLevel level, Entity entity) {
      SoundEvent sound = SoundEvent.createVariableRangeEvent(new ResourceLocation("roaring:generic.dark_prism.explode"));
      level.playSound((Player)null, entity.getX(), entity.getY(), entity.getZ(), sound, SoundSource.HOSTILE, 1.2F, 1.0F);
      UUID ownerUUID = entity.getPersistentData().contains("ownerUUID") ? entity.getPersistentData().getUUID("ownerUUID") : null;

      for(Entity e2 : level.getEntities(entity, entity.getBoundingBox().inflate(0.45D), (e) -> e instanceof LivingEntity && e != entity)) {
         if ((ownerUUID == null || !e2.getUUID().equals(ownerUUID)) && !(e2 instanceof RoaringKnightEntity) && e2 instanceof LivingEntity living) {
            int spellLevel = entity.getPersistentData().getInt("spellLevel");
            if (spellLevel <= 0) {
               spellLevel = 1;
            }

            float damage = 5.0F + 5.0F * (float)spellLevel;
            Entity owner = ownerUUID != null ? level.getEntity(ownerUUID) : null;
            DamageSource ds = new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("roaring:dark"))), entity, owner != null ? owner : entity);
            if (owner instanceof LivingEntity livingOwner) {
            }

            if (!(KaizoPhase.isPhaseTwo(owner)) && !entity.getPersistentData().getBoolean("groidKaizoProjectile")) {
               living.hurt(ds, damage);
            } else {
               KaizoPhase.hurtIgnoringIframes(living, ds, damage);
            }
         }
      }

      for(int i = 0; i < 12; ++i) {
         double px = entity.getX() + (level.random.nextDouble() - 0.5D) * 1.2D;
         double py = entity.getY() + level.random.nextDouble() * 1.0D;
         double pz = entity.getZ() + (level.random.nextDouble() - 0.5D) * 1.2D;
         double vx = (level.random.nextDouble() - 0.5D) * 0.4D;
         double vy = (level.random.nextDouble() - 0.2D) * 0.4D;
         double vz = (level.random.nextDouble() - 0.5D) * 0.4D;
         level.sendParticles((SimpleParticleType)RoaringModParticleTypes.CHARGE.get(), px, py, pz, 1, vx, vy, vz, 0.0D);
      }

      if (!entity.getPersistentData().getBoolean("starshardBurstDone")) {
         entity.getPersistentData().putBoolean("starshardBurstDone", true);
         if (level.random.nextFloat() < 0.5F) {
            double sx = entity.getX();
            double sy = entity.getY() + 0.35D;
            double sz = entity.getZ();
            Vec3[] dirs = new Vec3[]{new Vec3(0.0D, 0.0D, -1.0D), new Vec3(0.0D, 0.0D, 1.0D), new Vec3(-1.0D, 0.0D, 0.0D), new Vec3(1.0D, 0.0D, 0.0D)};
            Entity owner = ownerUUID != null ? level.getEntity(ownerUUID) : null;

            for(Vec3 d : dirs) {
               StarShardEntity shard = new StarShardEntity((EntityType)RoaringModEntities.STAR_SHARD.get(), level);
               shard.setPos(sx, sy, sz);
               if (owner instanceof LivingEntity) {
                  LivingEntity le = (LivingEntity)owner;

                  try {
                     Method m = StarShardEntity.class.getMethod("setOwner", Entity.class);
                     m.invoke(shard, le);
                  } catch (Exception var21) {
                  }
               }

               shard.setNoGravity(true);
               shard.noPhysics = true;

               try {
                  shard.pickup = Pickup.DISALLOWED;
               } catch (Exception var20) {
               }

               shard.setBaseDamage(5.0D);
               shard.setPierceLevel((byte)0);
               shard.shoot(d.x, d.y, d.z, 0.6F, 0.0F);
               level.addFreshEntity(shard);
            }
         }
      }

      entity.discard();
   }

   private static void handleGroundDetonation(ServerLevel level, Entity entity) {
      int delay = entity.getPersistentData().getInt("detonationDelay") + 1;
      entity.getPersistentData().putInt("detonationDelay", delay);
      entity.setDeltaMovement(Vec3.ZERO);
      if (delay >= 5) {
         if (!entity.getPersistentData().getBoolean("soundPlayed")) {
            entity.getPersistentData().putBoolean("soundPlayed", true);
            SoundEvent sound = SoundEvent.createVariableRangeEvent(new ResourceLocation("roaring:generic.dark_prism.explode"));
            level.playSound((Player)null, entity.getX(), entity.getY(), entity.getZ(), sound, SoundSource.HOSTILE, 1.0F, 1.0F);
         }

         int count = 7 + level.random.nextInt(3);

         for(int i = 0; i < count; ++i) {
            double px = entity.getX() + (level.random.nextDouble() - 0.5D) * 0.8D;
            double py = entity.getY() + level.random.nextDouble() * 0.5D;
            double pz = entity.getZ() + (level.random.nextDouble() - 0.5D) * 0.8D;
            double vx = (level.random.nextDouble() - 0.5D) * 0.1D;
            double vy = level.random.nextDouble() * 0.1D;
            double vz = (level.random.nextDouble() - 0.5D) * 0.1D;
            level.sendParticles((SimpleParticleType)RoaringModParticleTypes.EXPLOSION.get(), px, py, pz, 1, vx, vy, vz, 0.0D);
         }

         entity.discard();
      }

   }
}
