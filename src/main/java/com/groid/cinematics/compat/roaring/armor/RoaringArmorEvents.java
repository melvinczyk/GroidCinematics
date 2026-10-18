package com.groid.cinematics.compat.roaring.armor;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import net.mcreator.roaring.init.RoaringModParticleTypes;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent.ImpactResult;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.registries.ForgeRegistries;

public class RoaringArmorEvents {
   public static final int KAIZO_PARRY_DURATION_TICKS = 20;
   public static final int KAIZO_PARRY_COOLDOWN_TICKS = 80;
   private static final String KAIZO_PARRY_END_TICK = "GroidKaizoArmorParryEnd";
   private static final String KAIZO_REFLECTED_BY = "GroidKaizoReflectedBy";
   private static final String KAIZO_REFLECTED_AT = "GroidKaizoReflectedAt";
   private static final ResourceKey<DamageType> ROARING_DARK_DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("roaring", "dark"));
   private static final ResourceLocation GUARD_ACTIVATE_SOUND = new ResourceLocation("roaring", "entity.knight.summon_blade");
   private static final ResourceLocation GUARD_END_SOUND = new ResourceLocation("roaring", "item.roaring_blade.strong_shoot");
   private static final ResourceLocation GUARD_READY_SOUND = new ResourceLocation("roaring", "item.pie.heal");
   private static final int SHADED_DURATION_TICKS = 100;

   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public static void onLivingAttack(LivingAttackEvent event) {
      LivingEntity victim = event.getEntity();
      if (victim instanceof Player player) {
         if (!player.level().isClientSide()) {
            if (tryHandleKaizoParry(player, event.getSource())) {
               event.setCanceled(true);
               return;
            }

            if (!RoaringArmor.hasFullKaizoSet(player) && RoaringArmor.hasFullSet(player) && !hasGuardShaded(player)) {
               ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
               if (RoaringArmor.isRoaringArmor(chest) && RoaringArmor.guardCharge(chest) >= 600) {
                  event.setCanceled(true);
                  RoaringArmor.setGuardCharge(chest, 0);
                  activateGuard(player);
                  return;
               }

               return;
            }

            return;
         }
      }

   }

   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public static void onProjectileImpact(ProjectileImpactEvent event) {
      Projectile projectile = event.getProjectile();
      if (!projectile.level().isClientSide()) {
         HitResult result = event.getRayTraceResult();
         if (result instanceof EntityHitResult) {
            EntityHitResult hit = (EntityHitResult)result;
            Entity struck = hit.getEntity();
            if (struck instanceof ServerPlayer) {
               ServerPlayer player = (ServerPlayer)struck;
               if (isKaizoParryActive(player)) {
                  Entity attacker = projectile.getOwner();
                  if (attacker != player) {
                     reflectProjectile(projectile, player, attacker);
                  }

                  event.setImpactResult(ImpactResult.SKIP_ENTITY);
                  return;
               }
            }
         }
      }

   }

   public static void tryActivateKaizoParry(ServerPlayer player) {
      if (RoaringArmor.hasFullKaizoSet(player) && !player.isSpectator()) {
         ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
         if (RoaringArmor.isKaizoArmor(chest) && !player.getCooldowns().isOnCooldown(chest.getItem()) && !player.isUsingItem()) {
            player.getPersistentData().putLong("GroidKaizoArmorParryEnd", player.level().getGameTime() + 20L);
            player.getCooldowns().addCooldown(chest.getItem(), 80);
         }
      }
   }

   private static boolean tryHandleKaizoParry(Player player, DamageSource source) {
      if (player instanceof ServerPlayer serverPlayer) {
         if (isKaizoParryActive(serverPlayer)) {
            Entity direct = source.getDirectEntity();
            Entity attacker = source.getEntity();
            boolean projectileDamage = source.is(DamageTypeTags.IS_PROJECTILE) || direct instanceof Projectile || direct != null && !(direct instanceof LivingEntity) || direct != null && direct != attacker;
            boolean entityDamage = attacker != null || direct != null;
            if (!entityDamage) {
               return false;
            }

            Entity projectileEntity = direct != null ? direct : (projectileDamage && attacker != null && !(attacker instanceof LivingEntity) ? attacker : null);
            if (projectileDamage && projectileEntity != null && projectileEntity != player && !wasJustReflectedBy(projectileEntity, serverPlayer)) {
               reflectEntityProjectile(projectileEntity, serverPlayer, attacker);
            } else if (!projectileDamage && attacker instanceof LivingEntity) {
               LivingEntity livingAttacker = (LivingEntity)attacker;
               if (livingAttacker != serverPlayer) {
                  Vec3 away = livingAttacker.position().subtract(serverPlayer.position());
                  if (away.lengthSqr() < 1.0E-6D) {
                     away = serverPlayer.getLookAngle();
                  }

                  away = away.normalize();
                  livingAttacker.push(away.x * 0.65D, 0.18D, away.z * 0.65D);
                  livingAttacker.hurtMarked = true;
                  playKaizoParryFeedback(serverPlayer);
               }
            }

            return true;
         }
      }

      return false;
   }

   private static boolean isKaizoParryActive(ServerPlayer player) {
      if (!RoaringArmor.hasFullKaizoSet(player)) {
         player.getPersistentData().remove("GroidKaizoArmorParryEnd");
         return false;
      } else {
         long endTick = player.getPersistentData().getLong("GroidKaizoArmorParryEnd");
         if (endTick <= player.level().getGameTime()) {
            player.getPersistentData().remove("GroidKaizoArmorParryEnd");
            return false;
         } else {
            return true;
         }
      }
   }

   private static void reflectProjectile(Projectile projectile, ServerPlayer defender, Entity attacker) {
      reflectEntityProjectile(projectile, defender, attacker);
   }

   private static void reflectEntityProjectile(Entity projectile, ServerPlayer defender, Entity attacker) {
      Vec3 origin = defender.getEyePosition();
      Vec3 direction;
      if (attacker != null && attacker != defender && attacker.isAlive()) {
         Vec3 var10000;
         if (attacker instanceof LivingEntity) {
            LivingEntity living = (LivingEntity)attacker;
            var10000 = living.getEyePosition();
         } else {
            var10000 = attacker.getBoundingBox().getCenter();
         }

         Vec3 target = var10000;
         direction = target.subtract(origin).normalize();
      } else {
         direction = projectile.getDeltaMovement().scale(-1.0D).normalize();
         if (direction.lengthSqr() < 1.0E-6D) {
            direction = defender.getLookAngle();
         }
      }

      double speed = Math.max(0.75D, projectile.getDeltaMovement().length());
      Vec3 reflectedMotion = direction.scale(speed);
      Vec3 release = origin.add(direction.scale((double)defender.getBbWidth() * 0.5D + 0.45D));
      setReflectedOwner(projectile, defender);
      projectile.getPersistentData().putBoolean("groidKaizoProjectile", true);
      projectile.getPersistentData().putUUID("ownerUUID", defender.getUUID());
      if (attacker != null) {
         projectile.getPersistentData().putUUID("targetUUID", attacker.getUUID());
         setReflectedTarget(projectile, attacker);
      }

      projectile.getPersistentData().putDouble("vx", reflectedMotion.x);
      projectile.getPersistentData().putDouble("vy", reflectedMotion.y);
      projectile.getPersistentData().putDouble("vz", reflectedMotion.z);
      projectile.getPersistentData().putBoolean("pullingBack", false);
      projectile.getPersistentData().putBoolean("starwaveInward", false);
      String projectileName = projectile.getClass().getSimpleName().toLowerCase(Locale.ROOT);
      if (!projectileName.contains("roaringblade") && !projectileName.contains("blade")) {
         if (projectileName.contains("darkprism") && attacker != null) {
            projectile.getPersistentData().putBoolean("detonationPending", true);
            projectile.getPersistentData().putBoolean("detonationHitEntity", true);
            projectile.getPersistentData().putUUID("detonationTarget", attacker.getUUID());
            projectile.getPersistentData().putInt("detonationDelay", 4);
         }
      } else {
         projectile.getPersistentData().putBoolean("hasLaunched", true);
         projectile.getPersistentData().putBoolean("stoppedLocking", true);
         projectile.getPersistentData().putInt("shootDelay", 0);
         projectile.getPersistentData().putInt("flightTime", 0);
      }

      projectile.getPersistentData().putUUID("GroidKaizoReflectedBy", defender.getUUID());
      projectile.getPersistentData().putLong("GroidKaizoReflectedAt", defender.level().getGameTime());
      projectile.setPos(release.x, release.y, release.z);
      projectile.setDeltaMovement(reflectedMotion);
      projectile.setYRot((float)(Math.atan2(reflectedMotion.x, reflectedMotion.z) * 180.0D / Math.PI));
      projectile.setXRot((float)(Math.atan2(reflectedMotion.y, reflectedMotion.horizontalDistance()) * 180.0D / Math.PI));
      projectile.yRotO = projectile.getYRot();
      projectile.xRotO = projectile.getXRot();
      projectile.hasImpulse = true;
      playKaizoParryFeedback(defender);
   }

   private static void playKaizoParryFeedback(ServerPlayer defender) {
      Level var2 = defender.level();
      if (var2 instanceof ServerLevel serverLevel) {
         com.groid.cinematics.compat.roaring.kaizo.KaizoEffects.parry(serverLevel, defender, SoundSource.PLAYERS);
      }

   }

   private static boolean wasJustReflectedBy(Entity projectile, ServerPlayer defender) {
      return projectile.getPersistentData().hasUUID("GroidKaizoReflectedBy") && projectile.getPersistentData().getUUID("GroidKaizoReflectedBy").equals(defender.getUUID()) && defender.level().getGameTime() - projectile.getPersistentData().getLong("GroidKaizoReflectedAt") <= 1L;
   }

   private static void setReflectedOwner(Entity projectile, ServerPlayer defender) {
      if (projectile instanceof Projectile vanillaProjectile) {
         vanillaProjectile.setOwner(defender);
      }

      boolean updated = projectile instanceof Projectile;

      for(Class<?> type = projectile.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
         for(Method method : type.getDeclaredMethods()) {
            String name = method.getName();
            if ((name.equals("setOwner") || name.equals("setCaster") || name.equals("setShooter") || name.equals("setOwnerEntity") || name.equals("setThrower") || name.equals("setUser")) && method.getParameterCount() == 1 && method.getParameterTypes()[0].isAssignableFrom(defender.getClass())) {
               try {
                  method.setAccessible(true);
                  method.invoke(projectile, defender);
                  updated = true;
               } catch (RuntimeException | ReflectiveOperationException var10) {
               }
            }
         }
      }

      for(Class<?> type = projectile.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
         for(Field field : type.getDeclaredFields()) {
            String name = field.getName().toLowerCase(Locale.ROOT);

            try {
               field.setAccessible(true);
               Class<?> fieldType = field.getType();
               if (fieldType != UUID.class || !name.contains("owner") && !name.contains("shooter") && !name.contains("caster") && !name.contains("thrower")) {
                  if (Entity.class.isAssignableFrom(fieldType) && (name.contains("owner") || name.contains("shooter") || name.contains("caster") || name.contains("thrower"))) {
                     field.set(projectile, defender);
                     updated = true;
                  }
               } else {
                  field.set(projectile, defender.getUUID());
                  updated = true;
               }
            } catch (RuntimeException | ReflectiveOperationException var11) {
            }
         }
      }

   }

   private static void setReflectedTarget(Entity projectile, Entity target) {
      for(Class<?> type = projectile.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
         for(Method method : type.getDeclaredMethods()) {
            if (method.getName().equals("setTargetEntity") && method.getParameterCount() == 1 && method.getParameterTypes()[0].isAssignableFrom(target.getClass())) {
               try {
                  method.setAccessible(true);
                  method.invoke(projectile, target);
                  return;
               } catch (RuntimeException | ReflectiveOperationException var8) {
                  return;
               }
            }
         }
      }

   }

   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public static void onLivingHurt(LivingHurtEvent event) {
      LivingEntity entity = event.getEntity();
      if (entity instanceof Player player) {
         if (tryHandleKaizoParry(player, event.getSource())) {
            event.setCanceled(true);
            event.setAmount(0.0F);
            return;
         }
      }

      if (!tryConsumeGuard(event)) {
         if (isRoaringDarkDamage(event.getSource())) {
            float reduction = darkReduction(entity);
            if (reduction > 0.0F) {
               event.setAmount(event.getAmount() * (1.0F - Math.min(0.95F, reduction)));
            }

         }
      }
   }

   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public static void onLivingDamage(LivingDamageEvent event) {
      LivingEntity var2 = event.getEntity();
      if (var2 instanceof Player player) {
         if (tryHandleKaizoParry(player, event.getSource())) {
            event.setAmount(0.0F);
         }
      }

   }

   @SubscribeEvent
   public static void onLivingTick(LivingEvent.LivingTickEvent event) {
      LivingEntity entity = event.getEntity();
      if (!entity.level().isClientSide()) {
         Level world = entity.level();
         if (world instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)world;
            if (entity instanceof Player) {
               Player player = (Player)entity;
               if (RoaringArmor.hasFullKaizoSet(player)) {
                  entity.getPersistentData().remove("RoaringKnightGuardEffectEnd");
                  return;
               }
            }

            long endTick = entity.getPersistentData().getLong("RoaringKnightGuardEffectEnd");
            if (endTick > 0L && handleActiveGuardEffect(serverLevel, entity, endTick)) {
               return;
            }

            if (entity instanceof Player) {
               Player player = (Player)entity;
               chargeGuard(serverLevel, player);
            }

            return;
         }
      }

   }

   private static boolean handleActiveGuardEffect(ServerLevel serverLevel, LivingEntity entity, long endTick) {
      MobEffect shaded = getShadedEffect();
      long now = serverLevel.getGameTime();
      if (now < endTick && shaded != null && entity.hasEffect(shaded)) {
         if (entity.tickCount % 2 == 0) {
            sendGuardParticles(serverLevel, entity, (ParticleOptions)RoaringModParticleTypes.FOUNTAINSMOKE.get(), entity.getX(), entity.getY() + (double)entity.getBbHeight() * 0.55D, entity.getZ(), 4, (double)entity.getBbWidth() * 0.45D, (double)entity.getBbHeight() * 0.35D, (double)entity.getBbWidth() * 0.45D, 0.015D);
         }

         return true;
      } else {
         entity.getPersistentData().remove("RoaringKnightGuardEffectEnd");
         spawnGuardImplosion(serverLevel, entity);
         playRoaringSound(serverLevel, entity, GUARD_END_SOUND, 1.25F, 1.0F);
         return true;
      }
   }

   private static void chargeGuard(ServerLevel level, Player player) {
      ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
      if (RoaringArmor.isRoaringArmor(chest)) {
         boolean var7 = RoaringArmor.hasFullSet(player);
         chest.getOrCreateTag().putBoolean("RoaringKnightWasFullSet", var7);
         int oldCharge = RoaringArmor.guardCharge(chest);
         if (var7 && oldCharge < 600) {
            int newCharge = oldCharge + RoaringArmor.guardChargePerTick(chest);
            RoaringArmor.setGuardCharge(chest, newCharge);
            if (newCharge >= 600) {
               playRoaringSound(level, player, GUARD_READY_SOUND, 1.0F, 1.0F);
            }
         }

      }
   }

   private static boolean tryConsumeGuard(LivingHurtEvent event) {
      LivingEntity victim = event.getEntity();
      if (victim instanceof Player player) {
         if (!player.level().isClientSide()) {
            if (!RoaringArmor.hasFullKaizoSet(player) && RoaringArmor.hasFullSet(player) && !hasGuardShaded(player)) {
               ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
               if (RoaringArmor.isRoaringArmor(chest) && RoaringArmor.guardCharge(chest) >= 600) {
                  event.setCanceled(true);
                  event.setAmount(0.0F);
                  RoaringArmor.setGuardCharge(chest, 0);
                  activateGuard(player);
                  return true;
               }

               return false;
            }

            return false;
         }
      }

      return false;
   }

   private static void activateGuard(Player player) {
      MobEffect shaded = getShadedEffect();
      ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
      int duration = RoaringArmor.isRoaringArmor(chest) ? RoaringArmor.guardDurationTicks(chest) : 100;
      if (shaded != null) {
         player.addEffect(new MobEffectInstance(shaded, duration, 0, false, false, true));
         player.getPersistentData().putLong("RoaringKnightGuardEffectEnd", player.level().getGameTime() + (long)duration);
      }

      Level var7 = player.level();
      if (var7 instanceof ServerLevel serverLevel) {
         spawnGuardExplosion(serverLevel, player);
         playRoaringSound(serverLevel, player, GUARD_ACTIVATE_SOUND, 1.3F, 1.0F);
      }

   }

   private static boolean hasGuardShaded(LivingEntity entity) {
      return entity.getPersistentData().getLong("RoaringKnightGuardEffectEnd") > 0L;
   }

   private static MobEffect getShadedEffect() {
      return (MobEffect)ForgeRegistries.MOB_EFFECTS.getValue(new ResourceLocation("roaring", "shaded"));
   }

   private static boolean isRoaringDarkDamage(DamageSource source) {
      Optional<ResourceKey<DamageType>> key = source.typeHolder().unwrapKey();
      return key.map((resourceKey) -> resourceKey.equals(ROARING_DARK_DAMAGE)).orElse(false) || "dark".equals(source.getMsgId()) || "roaring.dark".equals(source.getMsgId());
   }

   private static float darkReduction(LivingEntity entity) {
      float reduction = 0.0F;
      reduction += darkReduction(entity.getItemBySlot(EquipmentSlot.HEAD), Type.HELMET);
      reduction += darkReduction(entity.getItemBySlot(EquipmentSlot.CHEST), Type.CHESTPLATE);
      reduction += darkReduction(entity.getItemBySlot(EquipmentSlot.LEGS), Type.LEGGINGS);
      return reduction + darkReduction(entity.getItemBySlot(EquipmentSlot.FEET), Type.BOOTS);
   }

   private static float darkReduction(ItemStack stack, ArmorItem.Type expectedType) {
      if (RoaringArmor.isRoaringArmor(stack) && stack.getItem() instanceof ArmorItem armor && armor.getType() == expectedType) {
         return (float)RoaringArmor.darkReductionPercent(expectedType, RoaringArmor.isKaizoArmor(stack)) / 100.0F;
      }

      return 0.0F;
   }

   private static void spawnGuardExplosion(ServerLevel level, LivingEntity entity) {
      sendGuardParticles(level, entity, (ParticleOptions)RoaringModParticleTypes.FOUNTAINSMOKE.get(), entity.getX(), entity.getY() + (double)entity.getBbHeight() * 0.5D, entity.getZ(), 90, (double)entity.getBbWidth() * 1.4D, (double)entity.getBbHeight() * 0.75D, (double)entity.getBbWidth() * 1.4D, 0.14D);
      sendGuardParticles(level, entity, (ParticleOptions)RoaringModParticleTypes.SHADE_SMOKE.get(), entity.getX(), entity.getY() + (double)entity.getBbHeight() * 0.5D, entity.getZ(), 45, (double)entity.getBbWidth() * 0.75D, (double)entity.getBbHeight() * 0.55D, (double)entity.getBbWidth() * 0.75D, 0.08D);
   }

   private static void spawnGuardImplosion(ServerLevel level, LivingEntity entity) {
      double centerX = entity.getX();
      double centerY = entity.getY() + (double)entity.getBbHeight() * 0.5D;
      double centerZ = entity.getZ();

      for(int i = 0; i < 48; ++i) {
         double angle = (Math.PI * 2D) * (double)i / 48.0D;
         double radius = 1.2D + level.random.nextDouble() * 0.7D;
         double px = centerX + Math.cos(angle) * radius;
         double py = centerY + (level.random.nextDouble() - 0.5D) * (double)entity.getBbHeight();
         double pz = centerZ + Math.sin(angle) * radius;
         sendGuardParticles(level, entity, (ParticleOptions)RoaringModParticleTypes.FOUNTAINSMOKE.get(), px, py, pz, 0, (centerX - px) * 0.12D, (centerY - py) * 0.12D, (centerZ - pz) * 0.12D, 1.0D);
      }

   }

   private static void sendGuardParticles(ServerLevel level, LivingEntity source, ParticleOptions particle, double x, double y, double z, int count, double xDist, double yDist, double zDist, double speed) {
      for(ServerPlayer viewer : level.players()) {
         if (source instanceof Player && viewer.getUUID().equals(source.getUUID()) || !(viewer.distanceToSqr(x, y, z) > 4096.0D)) {
            viewer.connection.send(new ClientboundLevelParticlesPacket(particle, false, x, y, z, (float)xDist, (float)yDist, (float)zDist, (float)speed, count));
         }
      }

   }

   private static void playRoaringSound(ServerLevel level, LivingEntity entity, ResourceLocation soundId, float volume, float pitch) {
      level.playSound((Player)null, entity.getX(), entity.getY(), entity.getZ(), SoundEvent.createVariableRangeEvent(soundId), SoundSource.PLAYERS, volume, pitch);
   }
}
