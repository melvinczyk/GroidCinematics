package com.groid.cinematics.compat.roaring.kaizo.mixin;

import java.util.List;
import java.util.UUID;
import net.mcreator.roaring.entity.DarkPrismEntity;
import net.mcreator.roaring.init.RoaringModParticleTypes;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   targets = {"net.mcreator.roaring.procedures.DarkPrismOnEntityTickUpdateProcedure"},
   remap = false
)
public final class DarkPrismMixin {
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
            if (life > 120) {
               entity.discard();
               ci.cancel();
            } else {
               entity.setNoGravity(true);
               entity.noPhysics = true;
               if (life <= 10) {
                  entity.setDeltaMovement(Vec3.ZERO);
                  ci.cancel();
               } else {
                  if (!entity.getPersistentData().getBoolean("detonationPending")) {
                     Vec3 motion = new Vec3(0.0D, -0.45D * KaizoPhase.projectileSpeedMultiplier(entity), 0.0D);
                     entity.setDeltaMovement(motion);
                     entity.setPos(entity.position().add(motion));
                  }

                  Entity owner = null;
                  if (entity.getPersistentData().contains("ownerUUID")) {
                     UUID ownerID = entity.getPersistentData().getUUID("ownerUUID");
                     owner = serverLevel.getEntity(ownerID);
                  }

                  if (!entity.getPersistentData().getBoolean("detonationPending")) {
                     AABB hitbox = entity.getBoundingBox().inflate(0.72D, 0.72D, 0.72D);
                     Entity finalOwner = owner;
                     List<Entity> hitEntities = serverLevel.getEntities(entity, hitbox, (e) -> e instanceof LivingEntity && e != entity && e != finalOwner && !(e instanceof DarkPrismEntity));
                     BlockPos blockPos = entity.blockPosition();
                     boolean inBlock = !serverLevel.getBlockState(blockPos).isAir();
                     if (inBlock || !hitEntities.isEmpty()) {
                        entity.getPersistentData().putBoolean("detonationPending", true);
                        entity.getPersistentData().putInt("detonationDelay", 0);
                        if (!hitEntities.isEmpty()) {
                           entity.getPersistentData().putBoolean("detonationHitEntity", true);
                           Entity firstHit = (Entity)hitEntities.get(0);
                           entity.getPersistentData().putUUID("detonationTarget", firstHit.getUUID());
                        } else {
                           entity.getPersistentData().putBoolean("detonationHitEntity", false);
                        }

                        entity.setDeltaMovement(Vec3.ZERO);
                     }
                  }

                  if (entity.getPersistentData().getBoolean("detonationPending")) {
                     int delay = entity.getPersistentData().getInt("detonationDelay") + 1;
                     entity.getPersistentData().putInt("detonationDelay", delay);
                     entity.setDeltaMovement(Vec3.ZERO);
                     if (delay >= 5) {
                        boolean hitEntity = entity.getPersistentData().getBoolean("detonationHitEntity");
                        if (hitEntity && entity.getPersistentData().contains("detonationTarget")) {
                           UUID targetId = entity.getPersistentData().getUUID("detonationTarget");
                           Entity target = serverLevel.getEntity(targetId);
                           if (target instanceof LivingEntity) {
                              LivingEntity living = (LivingEntity)target;
                              if (target != owner) {
                                 int spellLevel = entity.getPersistentData().getInt("spellLevel");
                                 if (spellLevel <= 0) {
                                    spellLevel = 1;
                                 }

                                 float damage = 5.0F + 5.0F * (float)spellLevel;
                                 DamageSource ds = new DamageSource(serverLevel.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("roaring:dark"))), entity, owner != null ? owner : entity);
                                 if (owner instanceof LivingEntity) {
                                    LivingEntity livingOwner = (LivingEntity)owner;
                                 }

                                 if (!(KaizoPhase.isPhaseTwo(owner)) && !entity.getPersistentData().getBoolean("groidKaizoProjectile")) {
                                    living.hurt(ds, damage);
                                 } else {
                                    KaizoPhase.hurtIgnoringIframes(living, ds, damage);
                                 }
                              }
                           }
                        }

                        if (!entity.getPersistentData().getBoolean("soundPlayed")) {
                           entity.getPersistentData().putBoolean("soundPlayed", true);
                           SoundEvent sound = SoundEvent.createVariableRangeEvent(new ResourceLocation("roaring:generic.dark_prism.explode"));
                           serverLevel.playSound((Player)null, entity.getX(), entity.getY(), entity.getZ(), sound, SoundSource.HOSTILE, 1.8F, 1.0F);
                        }

                        int count = 7 + serverLevel.random.nextInt(3);

                        for(int i = 0; i < count; ++i) {
                           double px = entity.getX() + (serverLevel.random.nextDouble() - 0.5D) * 0.8D;
                           double py = entity.getY() + serverLevel.random.nextDouble() * 0.5D;
                           double pz = entity.getZ() + (serverLevel.random.nextDouble() - 0.5D) * 0.8D;
                           double vx = (serverLevel.random.nextDouble() - 0.5D) * 0.1D;
                           double vy = serverLevel.random.nextDouble() * 0.1D;
                           double vz = (serverLevel.random.nextDouble() - 0.5D) * 0.1D;
                           serverLevel.sendParticles((SimpleParticleType)RoaringModParticleTypes.EXPLOSION.get(), px, py, pz, 1, vx, vy, vz, 0.0D);
                        }

                        entity.discard();
                     }
                  }

                  ci.cancel();
               }
            }
         }
      }
   }
}
