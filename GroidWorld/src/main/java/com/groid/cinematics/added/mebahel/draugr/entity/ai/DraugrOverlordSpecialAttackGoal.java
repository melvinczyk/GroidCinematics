package com.groid.cinematics.added.mebahel.draugr.entity.ai;

import java.util.Objects;
import com.groid.cinematics.added.mebahel.draugr.config.ModEntityDamageConfig;
import com.groid.cinematics.added.mebahel.draugr.entity.ModEntities;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.DraugrEntity;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.DraugrOverlordEntity;
import com.groid.cinematics.added.mebahel.draugr.sound.ModSounds;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.util.RandomSource;

public class DraugrOverlordSpecialAttackGoal extends Goal {
   private static final float GROUND_STRIKE_DAMAGE_MULTIPLIER = 0.85F;
   private final DraugrOverlordEntity overlord;

   public DraugrOverlordSpecialAttackGoal(DraugrOverlordEntity overlord) {
      this.overlord = overlord;
   }

   public boolean canUse() {
      LivingEntity livingEntity = this.overlord.getTarget();
      if (livingEntity instanceof Player playerEntity) {
         if (playerEntity.isCreative() || playerEntity.isSpectator()) {
            return false;
         }
      }

      return livingEntity != null && livingEntity.isAlive() && !this.overlord.isBlocking() && !this.overlord.isSpinning();
   }

   public void start() {
      if (this.overlord.getSpecialCooldown() <= 0) {
         this.overlord.setSpecialCooldown(60);
      }

   }

   public void stop() {
      ((AttributeInstance)Objects.requireNonNull(this.overlord.getAttribute(Attributes.MOVEMENT_SPEED))).setBaseValue(this.overlord.speed);
      if (this.overlord.getSpecial()) {
         this.overlord.setSpecialCooldown(150 + this.overlord.getRandom().nextInt(100));
      }

      this.overlord.setSpecial(false);
   }

   public boolean canContinueToUse() {
      LivingEntity livingEntity = this.overlord.getTarget();
      if (livingEntity instanceof Player playerEntity) {
         if (playerEntity.isCreative() || playerEntity.isSpectator()) {
            return false;
         }
      }

      return livingEntity != null && livingEntity.isAlive() && this.overlord.getSpecialCooldown() != 0 && !this.overlord.isBlocking() && !this.overlord.isSpinning();
   }

   public void tick() {
      if (!this.overlord.isBlocking()) {
         if (this.overlord.getSpecial() || this.overlord.getSpecialCooldown() > 26 || !this.overlord.isSwinging()) {
            this.overlord.setSpecialCooldown(this.overlord.getSpecialCooldown() - 1);
            switch (this.overlord.getSpecialCooldown()) {
               case 0:
                  this.stop();
                  break;
               case 4:
                  if (this.overlord.getRandom().nextInt(2) == 0) {
                     if (this.overlord.getRandom().nextBoolean()) {
                        this.overlord.playSound(ModSounds.DRAUGR_TAUNT_1, 1.0F, 1.0F);
                     } else {
                        this.overlord.playSound(ModSounds.DRAUGR_TAUNT_2, 1.0F, 1.0F);
                     }
                  }
                  break;
               case 10:
                  this.executeSpecialAttack(10, 1.0F, ModEntityDamageConfig.draugrOverlordEntityGroundStrikeDamage * 0.85F);
                  DraugrOverlordEntity.AreaCrackedGround(this.overlord, this.overlord.level(), this.overlord.blockPosition(), 12);
                  this.overlord.playSound(ModSounds.WEAPON_GROUND_IMPACT, 1.0F, 0.8F);
                  this.spawnReinforcements(10);
                  break;
               case 17:
                  this.executeSpecialAttack(6, 0.3F, ModEntityDamageConfig.draugrOverlordEntityGroundStrikeDamage * 0.66F * 0.85F);
                  DraugrOverlordEntity.AreaCrackedGround(this.overlord, this.overlord.level(), this.overlord.blockPosition(), 6);
                  this.overlord.playSound(ModSounds.WEAPON_CRACKED_GROUND, 1.0F, 0.8F);
                  break;
               case 25:
                  this.overlord.clearBlockRequest();
                  ((AttributeInstance)Objects.requireNonNull(this.overlord.getAttribute(Attributes.MOVEMENT_SPEED))).setBaseValue(0.0D);
                  this.overlord.triggerAnim("attacking", "sl_attack_quake");
                  this.overlord.setSpecial(true);
            }

         }
      }
   }

   private void executeSpecialAttack(int radius, float velocity, float damage) {
      for(LivingEntity entity : this.overlord.level().getEntitiesOfClass(LivingEntity.class, this.overlord.getBoundingBox().inflate((double)radius), (entityx) -> !(entityx instanceof DraugrEntity) && entityx.isAlive())) {
         entity.hurt(this.overlord.level().damageSources().mobAttack(this.overlord), damage);
         entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 2));
         double deltaX = entity.getX() - this.overlord.getX();
         double deltaZ = entity.getZ() - this.overlord.getZ();
         double distance = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
         if (distance > 0.0D) {
            entity.setDeltaMovement(0.0D, (double)velocity, 0.0D);
         }
      }

   }

   private void spawnReinforcements(int radius) {
      Level world = this.overlord.level();
      if (!world.isClientSide) {
         float hpRatio = this.overlord.getHealth() / this.overlord.getMaxHealth();
         RandomSource random = this.overlord.getRandom();
         int count;
         if (hpRatio > 0.7F) {
            count = random.nextBoolean() ? 1 : 0;
         } else if (hpRatio > 0.4F) {
            count = 1;
         } else {
            count = 1 + random.nextInt(2);
         }

         if (count > 0) {
            for(int i = 0; i < count; ++i) {
               float roll = random.nextFloat();
               EntityType<? extends DraugrEntity> entityType;
               if (hpRatio > 0.7F) {
                  entityType = ModEntities.DRAUGR;
               } else if (hpRatio > 0.4F) {
                  if (roll < 0.5F) {
                     entityType = ModEntities.DRAUGR;
                  } else if (roll < 0.8F) {
                     entityType = ModEntities.DRAUGR_WIGHT;
                  } else {
                     entityType = ModEntities.DRAUGR_SCOURGE;
                  }
               } else if (roll < 0.25F) {
                  entityType = ModEntities.DRAUGR;
               } else if (roll < 0.65F) {
                  entityType = ModEntities.DRAUGR_WIGHT;
               } else {
                  entityType = ModEntities.DRAUGR_SCOURGE;
               }

               DraugrEntity draugr = (DraugrEntity)entityType.create(world);
               if (draugr != null) {
                  double angle = random.nextDouble() * Math.PI * 2.0D;
                  double distance = 2.0D + random.nextDouble() * (double)(radius - 2);
                  double x = this.overlord.getX() + Math.cos(angle) * distance;
                  double z = this.overlord.getZ() + Math.sin(angle) * distance;
                  double y = this.overlord.getY();
                  BlockPos spawnPos = new BlockPos((int)x, (int)y, (int)z);
                  draugr.moveTo(x, y, z, random.nextFloat() * 360.0F, 0.0F);
                  draugr.setRaidSpawnIntro(true);
                  draugr.finalizeSpawn((ServerLevelAccessor)world, world.getCurrentDifficultyAt(spawnPos), MobSpawnType.MOB_SUMMONED, (SpawnGroupData)null, (CompoundTag)null);
                  world.addFreshEntity(draugr);
                  LivingEntity target = this.overlord.getTarget();
                  if (target != null) {
                     draugr.setTarget(target);
                  }
               }
            }

         }
      }
   }
}
