package com.groid.cinematics.compat.roaring.kaizo.mixin;

import java.util.UUID;
import net.mcreator.roaring.init.RoaringModEntities;
import net.mcreator.roaring.init.RoaringModParticleTypes;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   targets = {"net.mcreator.roaring.procedures.DirectionalQuickSlashOnEntityTickUpdateProcedure"},
   remap = false
)
public final class QuickSlashMixin {
   private static final double SIN_22_5 = 0.3826834323650898D;
   private static final double COS_22_5 = 0.9238795325112867D;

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
         int timer = entity.getPersistentData().getInt("slashTimer") + 1;
         entity.getPersistentData().putInt("slashTimer", timer);
         entity.setYRot(0.0F);
         if (entity instanceof LivingEntity le) {
            le.yBodyRot = 0.0F;
         }

         entity.yRotO = 0.0F;
         entity.setXRot(0.0F);
         UUID ownerId = entity.getPersistentData().contains("ownerUUID") ? entity.getPersistentData().getUUID("ownerUUID") : null;
         Entity owner = ownerId != null ? serverLevel.getEntity(ownerId) : null;
         entity.setDeltaMovement(0.0D, 0.0D, 0.0D);
         entity.noPhysics = true;
         entity.setNoGravity(true);
         if (timer == 4) {
            serverLevel.playSound((Player)null, entity.blockPosition(), SoundEvent.createVariableRangeEvent(new ResourceLocation("roaring:entity.knight.slash")), SoundSource.NEUTRAL, 1.0F, 0.65F);
            EntityType<?> type = entity.getType();
            if (type == RoaringModEntities.NORTH_TO_SOUTH_QUICK_SLASH.get()) {
               applyCutNS(serverLevel, entity, owner);
            } else if (type == RoaringModEntities.WEST_TO_EAST_QUICK_SLASH.get()) {
               applyCutWE(serverLevel, entity, owner);
            } else if (type == RoaringModEntities.NORTHWEST_TO_SOUTHEAST_QUICK_SLASH.get()) {
               applyCutNWSE(serverLevel, entity, owner);
            } else if (type == RoaringModEntities.NORTHEAST_TO_SOUTHWEST_QUICKSLASH.get()) {
               applyCutNESW(serverLevel, entity, owner);
            } else {
               ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(type);
               if (id != null) {
                  String path = id.getPath();
                  if (path.contains("north_to_north_west")) {
                     applyCutAngle(serverLevel, entity, owner, -0.3826834323650898D, -0.9238795325112867D);
                  } else if (path.contains("northwest_to_west")) {
                     applyCutAngle(serverLevel, entity, owner, -0.9238795325112867D, -0.3826834323650898D);
                  } else if (path.contains("west_to_southwest")) {
                     applyCutAngle(serverLevel, entity, owner, -0.9238795325112867D, 0.3826834323650898D);
                  } else if (path.contains("southwest_to_south")) {
                     applyCutAngle(serverLevel, entity, owner, -0.3826834323650898D, 0.9238795325112867D);
                  } else {
                     applyCutNESW(serverLevel, entity, owner);
                  }
               }
            }
         }

         if (timer > 10) {
            entity.discard();
         }

         ci.cancel();
      } else {
         ci.cancel();
      }
   }

   private static void damageAt(ServerLevel level, Entity source, Entity owner, double x, double y, double z) {
      AABB box = new AABB(x - 0.8D, y - 1.2D, z - 0.8D, x + 0.8D, y + 1.2D, z + 0.8D);

      for(Entity e2 : level.getEntities(source, box, (e) -> e instanceof LivingEntity && e != source && e != owner)) {
         LivingEntity living = (LivingEntity)e2;
         boolean kaizoAttack = KaizoPhase.isPhaseTwo(owner) || source.getPersistentData().getBoolean("groidKaizoProjectile");
         String hitKey = "groidKaizoHit_" + living.getUUID();
         if (!kaizoAttack || !source.getPersistentData().getBoolean(hitKey)) {
            int spellLevel = source.getPersistentData().getInt("spellLevel");
            if (spellLevel <= 0) {
               spellLevel = 1;
            }

            float damage = 4.0F + 4.0F * (float)spellLevel;
            DamageSource ds = new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("roaring:dark"))), source, owner != null ? owner : source);
            if (owner instanceof LivingEntity) {
               LivingEntity livingOwner = (LivingEntity)owner;
            }

            if (kaizoAttack) {
               if (KaizoPhase.hurtIgnoringIframes(living, ds, damage)) {
                  source.getPersistentData().putBoolean(hitKey, true);
               }
            } else {
               living.hurt(ds, damage);
            }
         }
      }

   }

   private static void burstParticles(ServerLevel level, double x, double y, double z) {
      for(int i = 0; i < 4; ++i) {
         level.sendParticles((SimpleParticleType)RoaringModParticleTypes.CUT.get(), x + (level.random.nextDouble() - 0.5D) * 1.4D, y + (level.random.nextDouble() - 0.3D) * 1.2D, z + (level.random.nextDouble() - 0.5D) * 1.4D, 1, (level.random.nextDouble() - 0.5D) * 0.5D, (level.random.nextDouble() - 0.2D) * 0.5D, (level.random.nextDouble() - 0.5D) * 0.5D, 0.0D);
      }

   }

   private static void applyCutNS(ServerLevel level, Entity entity, Entity owner) {
      Vec3 c = entity.position();

      for(int i = -27; i <= 27; ++i) {
         double x = c.x;
         double y = c.y;
         double z = c.z + (double)i;
         damageAt(level, entity, owner, x, y, z);
         if ((i & 1) == 0) {
            burstParticles(level, x, y, z);
         }
      }

   }

   private static void applyCutWE(ServerLevel level, Entity entity, Entity owner) {
      Vec3 c = entity.position();

      for(int i = -27; i <= 27; ++i) {
         double x = c.x + (double)i;
         double y = c.y;
         double z = c.z;
         damageAt(level, entity, owner, x, y, z);
         if ((i & 1) == 0) {
            burstParticles(level, x, y, z);
         }
      }

   }

   private static void applyCutNWSE(ServerLevel level, Entity entity, Entity owner) {
      Vec3 c = entity.position();

      for(int i = -27; i <= 27; ++i) {
         double x = c.x + (double)i;
         double y = c.y;
         double z = c.z + (double)i;
         damageAt(level, entity, owner, x, y, z);
         if ((i & 1) == 0) {
            burstParticles(level, x, y, z);
         }
      }

   }

   private static void applyCutNESW(ServerLevel level, Entity entity, Entity owner) {
      Vec3 c = entity.position();

      for(int i = -27; i <= 27; ++i) {
         double x = c.x + (double)i;
         double y = c.y;
         double z = c.z - (double)i;
         damageAt(level, entity, owner, x, y, z);
         if ((i & 1) == 0) {
            burstParticles(level, x, y, z);
         }
      }

   }

   private static void applyCutAngle(ServerLevel level, Entity entity, Entity owner, double dx, double dz) {
      Vec3 c = entity.position();

      for(int i = -27; i <= 27; ++i) {
         double x = c.x + dx * (double)i;
         double y = c.y;
         double z = c.z + dz * (double)i;
         damageAt(level, entity, owner, x, y, z);
         if ((i & 1) == 0) {
            burstParticles(level, x, y, z);
         }
      }

   }
}
