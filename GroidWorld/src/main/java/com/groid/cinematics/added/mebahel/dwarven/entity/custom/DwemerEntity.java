package com.groid.cinematics.added.mebahel.dwarven.entity.custom;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import com.groid.cinematics.added.mebahel.dwarven.sound.ModSounds;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.pathfinder.Node;
import org.jetbrains.annotations.Nullable;

public class DwemerEntity extends Monster {
   private final List<ItemStack> minedResources = new ArrayList();
   double rand;
   public static final EntityDataAccessor<Boolean> SHOOTING = SynchedEntityData.defineId(DwemerEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> SWINGING = SynchedEntityData.defineId(DwemerEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Float> COOLDOWN = SynchedEntityData.defineId(DwemerEntity.class, EntityDataSerializers.FLOAT);
   public static final EntityDataAccessor<String> ATTACK_NAME = SynchedEntityData.defineId(DwemerEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<Boolean> IS_MINING = SynchedEntityData.defineId(DwemerEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Integer> MINING_COOLDOWN = SynchedEntityData.defineId(DwemerEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Optional<UUID>> OWNER_UUID = SynchedEntityData.defineId(DwemerEntity.class, EntityDataSerializers.OPTIONAL_UUID);
   public static final EntityDataAccessor<Integer> SUMMON_TICKS = SynchedEntityData.defineId(DwemerEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Boolean> HAS_SPAWNED = SynchedEntityData.defineId(DwemerEntity.class, EntityDataSerializers.BOOLEAN);
   private static final int SPAWN_FREEZE_UNTIL_AGE = 32;
   private double baseMoveSpeed;
   public static final EntityDataAccessor<String> CURRENT_ANIMATION = SynchedEntityData.defineId(DwemerEntity.class, EntityDataSerializers.STRING);
   private static final EntityDataAccessor<Integer> DATA_ID_TYPE_VARIANT = SynchedEntityData.defineId(DwemerEntity.class, EntityDataSerializers.INT);

   public DwemerEntity(EntityType<? extends Monster> entityType, Level world) {
      super(entityType, world);
      this.ambientSoundTime = -this.getAmbientSoundInterval();
   }

   public float getCooldown() {
      return this.entityData.get(COOLDOWN);
   }

   public void setCooldown(float cooldown) {
      this.entityData.set(COOLDOWN, cooldown);
   }

   public boolean isShooting() {
      return this.entityData.get(SHOOTING);
   }

   public void setSwinging(boolean swinging) {
      this.entityData.set(SWINGING, swinging);
   }

   public boolean isSwinging() {
      return this.entityData.get(SWINGING);
   }

   public void setShooting(boolean shooting) {
      this.entityData.set(SHOOTING, shooting);
   }

   public void setAttackName(String attackName) {
      this.entityData.set(ATTACK_NAME, attackName);
   }

   public String getAttackName() {
      return (String)this.entityData.get(ATTACK_NAME);
   }

   public boolean shouldDespawnInPeaceful() {
      return this.level().getDifficulty() == Difficulty.PEACEFUL;
   }

   public String getCurrentAnimation() {
      return (String)this.entityData.get(CURRENT_ANIMATION);
   }

   public void setCurrentAnimation(String animation) {
      this.entityData.set(CURRENT_ANIMATION, animation);
   }

   public void setSummonData(@Nullable UUID owner, int lifeTicks) {
      this.setOwnerUuid(owner);
      this.setSummonTicks(Math.max(0, lifeTicks));
      this.setPersistenceRequired();
   }

   public void setOwnerUuid(@Nullable UUID uuid) {
      this.entityData.set(OWNER_UUID, Optional.ofNullable(uuid));
   }

   public @Nullable UUID getOwnerUuid() {
      return (UUID)((Optional)this.entityData.get(OWNER_UUID)).orElse((Object)null);
   }

   public void setSummonTicks(int ticks) {
      this.entityData.set(SUMMON_TICKS, ticks);
   }

   public int getSummonTicks() {
      return this.entityData.get(SUMMON_TICKS);
   }

   public boolean getHasSpawned() {
      return this.entityData.get(HAS_SPAWNED);
   }

   public void setHasSpawned(boolean value) {
      this.entityData.set(HAS_SPAWNED, value);
   }

   public boolean isSummoned() {
      return this.getSummonTicks() > 0;
   }

   public boolean isOwner(@Nullable Entity entity) {
      return this.getOwnerUuid() != null && entity != null && this.getOwnerUuid().equals(entity.getUUID());
   }

   public @Nullable LivingEntity getOwnerEntity() {
      Level entity = this.level();
      if (entity instanceof ServerLevel serverWorld) {
         if (this.getOwnerUuid() != null) {
            Entity entity = serverWorld.getEntity(this.getOwnerUuid());
            LivingEntity var10000;
            if (entity instanceof LivingEntity) {
               LivingEntity living = (LivingEntity)entity;
               var10000 = living;
            } else {
               var10000 = null;
            }

            return var10000;
         }
      }

      return null;
   }

   public boolean isOwnedByPlayer() {
      return this.getOwnerEntity() instanceof Player;
   }

   public boolean isOwnedByNonPlayer() {
      return this.getOwnerEntity() != null && !this.isOwnedByPlayer();
   }

   public boolean isWild() {
      return !this.isSummoned();
   }

   public boolean shouldTargetPlayers() {
      return !this.isSummoned() || this.isOwnedByNonPlayer();
   }

   public boolean shouldTargetOverworldTargets() {
      return !this.isSummoned() || this.isOwnedByNonPlayer();
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(SHOOTING, false);
      this.entityData.define(SWINGING, false);
      this.entityData.define(COOLDOWN, 0.0F);
      this.entityData.define(DATA_ID_TYPE_VARIANT, 0);
      this.entityData.define(ATTACK_NAME, "attack");
      this.entityData.define(CURRENT_ANIMATION, "idle");
      this.entityData.define(IS_MINING, false);
      this.entityData.define(MINING_COOLDOWN, 200);
      this.entityData.define(OWNER_UUID, Optional.empty());
      this.entityData.define(SUMMON_TICKS, 0);
      this.entityData.define(HAS_SPAWNED, true);
   }

   public boolean removeWhenFarAway(double distanceSquared) {
      return !this.isSummoned() && super.removeWhenFarAway(distanceSquared);
   }

   public boolean requiresCustomPersistence() {
      return this.isSummoned() || super.requiresCustomPersistence();
   }

   public boolean doHurtTarget(Entity target) {
      return !this.isOwner(target) && super.doHurtTarget(target);
   }

   public boolean canAttack(LivingEntity target) {
      return !this.isOwner(target) && super.canAttack(target);
   }

   public boolean isAlliedTo(Entity other) {
      if (this.isOwner(other)) {
         return true;
      } else {
         if (other instanceof DwemerEntity) {
            DwemerEntity dwemer = (DwemerEntity)other;
            if (this.getOwnerUuid() != null) {
               return this.getOwnerUuid().equals(dwemer.getOwnerUuid());
            }
         }

         return super.isAlliedTo(other);
      }
   }

   public void setTarget(@Nullable LivingEntity target) {
      super.setTarget(this.isOwner(target) ? null : target);
   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide && this.isSummoned()) {
         LivingEntity owner = this.getOwnerEntity();
         if (owner != null && owner.isAlive()) {
            if (this.tickCount == 1 && !this.getHasSpawned()) {
               AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
               if (speed != null) {
                  this.baseMoveSpeed = speed.getBaseValue();
                  speed.setBaseValue(0.0D);
               }

               this.setDeltaMovement(0.0D, 0.0D, 0.0D);
               this.getNavigation().stop();
               this.playSound(ModSounds.SUMMON, 0.75F + this.random.nextFloat() * 0.2F, 0.8F + this.random.nextFloat() * 0.4F);
            } else if (this.tickCount == 32 && !this.getHasSpawned()) {
               this.setHasSpawned(true);
               AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
               if (speed != null) {
                  speed.setBaseValue(this.baseMoveSpeed > 0.0D ? this.baseMoveSpeed : 0.3D);
               }
            }

            int ticks = this.getSummonTicks();
            if (ticks <= 0) {
               this.hurt(this.damageSources().generic(), Float.MAX_VALUE);
            } else {
               this.setSummonTicks(ticks - 1);
            }

         } else {
            this.hurt(this.damageSources().generic(), Float.MAX_VALUE);
         }
      }
   }

   public static AttributeSupplier.Builder setAttributes() {
      return Monster.createMobAttributes().add(Attributes.FOLLOW_RANGE, 20.0D).add(Attributes.MAX_HEALTH, 35.0D).add(Attributes.MOVEMENT_SPEED, 0.3D).add(Attributes.ARMOR, 6.0D).add(Attributes.ATTACK_DAMAGE, 6.0D).add(Attributes.KNOCKBACK_RESISTANCE, (double)0.6F).add(Attributes.ATTACK_KNOCKBACK, 1.5D);
   }

   public void die(DamageSource source) {
      super.die(source);
      if (!this.isSummoned()) {
         for(ItemStack stack : this.minedResources) {
            this.spawnAtLocation(stack);
         }

         this.minedResources.clear();
      }
   }

   protected SoundEvent getHurtSound(DamageSource source) {
      this.rand = Math.random();
      return this.rand < 0.5D ? ModSounds.DWARVEN_SPIDER_INJURED_1 : ModSounds.DWARVEN_SPIDER_INJURED_1;
   }

   protected SoundEvent getDeathSound() {
      this.rand = Math.random();
      return this.rand < 0.5D ? ModSounds.DWARVEN_SPIDER_DEATH_1 : ModSounds.DWARVEN_SPIDER_DEATH_1;
   }

   protected void playHurtSound(DamageSource source) {
      SoundEvent hurtSound = this.getHurtSound(source);
      if (hurtSound != null) {
         this.playSound(hurtSound, 0.45F, 1.0F);
      }

   }

   protected PathNavigation createNavigation(Level world) {
      return new GroundPathNavigation(this, world) {
         protected PathFinder createPathFinder(int range) {
            this.nodeEvaluator = new WalkNodeEvaluator();
            this.nodeEvaluator.setCanPassDoors(true);
            return new PathFinder(this.nodeEvaluator, range) {
               protected float distance(Node a, Node b) {
                  return a.distanceToXZ(b);
               }
            };
         }
      };
   }

   public int getAmbientSoundInterval() {
      return 240;
   }

   protected SoundEvent getAmbientSound() {
      return ModSounds.DWARVEN_SPIDER_AMBIENT_1;
   }

   public void playAmbientSound() {
      SoundEvent soundEvent = this.getAmbientSound();
      if (soundEvent != null) {
         this.playSound(soundEvent, 0.35F, 1.0F);
      }

   }

   public void addAdditionalSaveData(CompoundTag nbt) {
      super.addAdditionalSaveData(nbt);
      nbt.putInt("Variant", this.getTypeVariant());
      if (this.getOwnerUuid() != null) {
         nbt.putUUID("Owner", this.getOwnerUuid());
      }

      nbt.putInt("SummonTicks", this.getSummonTicks());
      nbt.putBoolean("HasSpawned", this.getHasSpawned());
      nbt.putDouble("BaseMoveSpeed", this.baseMoveSpeed);
   }

   public void readAdditionalSaveData(CompoundTag nbt) {
      super.readAdditionalSaveData(nbt);
      this.entityData.set(DATA_ID_TYPE_VARIANT, nbt.getInt("Variant"));
      this.setOwnerUuid(nbt.hasUUID("Owner") ? nbt.getUUID("Owner") : null);
      this.setSummonTicks(nbt.contains("SummonTicks") ? nbt.getInt("SummonTicks") : 0);
      this.setHasSpawned(!nbt.contains("HasSpawned") || nbt.getBoolean("HasSpawned"));
      if (nbt.contains("BaseMoveSpeed")) {
         this.baseMoveSpeed = nbt.getDouble("BaseMoveSpeed");
      }

      if (this.isSummoned()) {
         this.setPersistenceRequired();
      }

   }

   private int getTypeVariant() {
      return this.entityData.get(DATA_ID_TYPE_VARIANT);
   }

   protected void playStepSound(BlockPos pos, BlockState state) {
      this.playSound(ModSounds.DWARVEN_SPIDER_WALK, 0.15F, 1.0F);
   }

   protected void dropFromLootTable(DamageSource source, boolean causedByPlayer) {
      if (!this.isSummoned()) {
         super.dropFromLootTable(source, causedByPlayer);
      }

   }

   protected boolean shouldDropLoot() {
      return !this.isSummoned() && super.shouldDropLoot();
   }

   public boolean shouldDropExperience() {
      return !this.isSummoned() && super.shouldDropExperience();
   }

   protected static class ConditionalGoal extends Goal {
      private final Goal wrapped;
      private final BooleanSupplier enabled;

      protected ConditionalGoal(Goal wrapped, BooleanSupplier enabled) {
         this.wrapped = wrapped;
         this.enabled = enabled;
      }

      public boolean canUse() {
         return this.enabled.getAsBoolean() && this.wrapped.canUse();
      }

      public boolean canContinueToUse() {
         return this.enabled.getAsBoolean() && this.wrapped.canContinueToUse();
      }

      public void start() {
         this.wrapped.start();
      }

      public void stop() {
         this.wrapped.stop();
      }

      public void tick() {
         this.wrapped.tick();
      }

      public boolean requiresUpdateEveryTick() {
         return this.wrapped.requiresUpdateEveryTick();
      }
   }
}
