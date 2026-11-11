package com.groid.cinematics.added.mebahel.draugr.entity.custom;

import java.util.Optional;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import com.groid.cinematics.added.mebahel.draugr.config.ModEntityArmorConfig;
import com.groid.cinematics.added.mebahel.draugr.config.ModEntityDamageConfig;
import com.groid.cinematics.added.mebahel.draugr.config.ModEntityHealthConfig;
import com.groid.cinematics.added.mebahel.draugr.config.ModSpawnRateConfig;
import com.groid.cinematics.added.mebahel.draugr.entity.ai.flame_atronach.FlameAtronachShootingGoal;
import com.groid.cinematics.added.mebahel.draugr.entity.ai.flame_atronach.FollowOwnerGoal;
import com.groid.cinematics.added.mebahel.draugr.entity.ai.flame_atronach.OwnerHurtByTargetGoal;
import com.groid.cinematics.added.mebahel.draugr.entity.ai.flame_atronach.OwnerHurtTargetGoal;
import com.groid.cinematics.added.mebahel.draugr.entity.ai.util.CappedMoveControl;
import com.groid.cinematics.added.mebahel.draugr.entity.ai.util.ConditionalWanderAroundFarGoal;
import com.groid.cinematics.added.mebahel.draugr.entity.ai.util.CustomRevengeGoal;
import com.groid.cinematics.added.mebahel.draugr.entity.variant.DraugrVariant;
import com.groid.cinematics.added.mebahel.draugr.particle.ModParticles;
import com.groid.cinematics.added.mebahel.draugr.sound.ModSounds;
import com.groid.cinematics.added.mebahel.draugr.util.DamageElementUtil;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.util.RandomSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity.RemovalReason;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animatable.instance.SingletonAnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.animation.Animation.LoopType;
import software.bernie.geckolib.core.object.PlayState;

public class FlameAtronachEntity extends Monster implements GeoEntity {
   public static final EntityDataAccessor<Optional<UUID>> OWNER_UUID = SynchedEntityData.defineId(FlameAtronachEntity.class, EntityDataSerializers.OPTIONAL_UUID);
   public static final EntityDataAccessor<Integer> SUMMON_TICKS = SynchedEntityData.defineId(FlameAtronachEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Boolean> HAS_SPAWNED = SynchedEntityData.defineId(FlameAtronachEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Integer> SPAWN_TIMER = SynchedEntityData.defineId(FlameAtronachEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Integer> DATA_ID_TYPE_VARIANT = SynchedEntityData.defineId(FlameAtronachEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<String> ATTACK_NAME = SynchedEntityData.defineId(FlameAtronachEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<Float> SCALE = SynchedEntityData.defineId(FlameAtronachEntity.class, EntityDataSerializers.FLOAT);
   public static final EntityDataAccessor<Boolean> SHOOTING = SynchedEntityData.defineId(FlameAtronachEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Integer> COOLDOWN = SynchedEntityData.defineId(FlameAtronachEntity.class, EntityDataSerializers.INT);
   private static final int SPAWN_FREEZE_UNTIL_AGE = 32;
   private final AnimatableInstanceCache factory = new SingletonAnimatableInstanceCache(this);
   private double baseMoveSpeed = 0.0D;
   private static final float FIRE_MULT = 0.25F;
   private static final float FROST_MULT = 1.25F;
   private static final float WATER_MULT = 2.0F;
   private static final DamageElementUtil.ElementConfig ELEMENT_CFG = DamageElementUtil.ElementConfig.defaultPriority(0.25F, 1.25F, 2.0F);

   public FlameAtronachEntity(EntityType<? extends Monster> entityType, Level world) {
      super(entityType, world);
      this.moveControl = new CappedMoveControl(this, 0.5D);
      this.ambientSoundTime = -this.getAmbientSoundInterval();
      this.setPathfindingMalus(BlockPathTypes.LAVA, 0.0F);
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.factory;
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
      return (UUID)((Optional)this.entityData.get(OWNER_UUID)).orElse(null);
   }

   public void setSummonTicks(int ticks) {
      this.entityData.set(SUMMON_TICKS, ticks);
   }

   public int getSummonTicks() {
      return this.entityData.get(SUMMON_TICKS);
   }

   public boolean isSummoned() {
      return this.entityData.get(SUMMON_TICKS) > 0;
   }

   public boolean isOwner(@Nullable Entity e) {
      UUID owner = this.getOwnerUuid();
      return owner != null && e != null && owner.equals(e.getUUID());
   }

   public @Nullable LivingEntity getOwnerEntity() {
      UUID id = this.getOwnerUuid();
      if (id == null) {
         return null;
      } else {
         Level lvl0 = this.level();
         if (lvl0 instanceof ServerLevel) {
            ServerLevel sw = (ServerLevel)lvl0;
            Entity e = sw.getEntity(id);
            LivingEntity var10000;
            if (e instanceof LivingEntity) {
               LivingEntity le = (LivingEntity)e;
               var10000 = le;
            } else {
               var10000 = null;
            }

            return var10000;
         } else {
            return null;
         }
      }
   }

   public boolean getHasSpawned() {
      return this.entityData.get(HAS_SPAWNED);
   }

   public void setHasSpawned(boolean value) {
      this.entityData.set(HAS_SPAWNED, value);
   }

   private int getSpawnTimer() {
      return this.entityData.get(SPAWN_TIMER);
   }

   private void ensureBaseSpeedCaptured() {
      if (!(this.baseMoveSpeed > 0.0D)) {
         AttributeInstance inst = this.getAttribute(Attributes.MOVEMENT_SPEED);
         if (inst != null) {
            this.baseMoveSpeed = inst.getBaseValue();
            if (this.baseMoveSpeed <= 0.0D) {
               this.baseMoveSpeed = 0.45D;
            }
         } else {
            this.baseMoveSpeed = 0.45D;
         }

      }
   }

   private void freezeForSpawn() {
      this.setDeltaMovement(0.0D, 0.0D, 0.0D);
      this.hasImpulse = true;
      this.getNavigation().stop();
      AttributeInstance inst = this.getAttribute(Attributes.MOVEMENT_SPEED);
      if (inst != null) {
         inst.setBaseValue(0.0D);
      }

   }

   private void unfreezeAfterSpawn() {
      this.ensureBaseSpeedCaptured();
      AttributeInstance inst = this.getAttribute(Attributes.MOVEMENT_SPEED);
      if (inst != null) {
         inst.setBaseValue(this.baseMoveSpeed);
      }

   }

   public boolean shouldDespawnInPeaceful() {
      return this.level().getDifficulty() == Difficulty.PEACEFUL;
   }

   public boolean removeWhenFarAway(double distanceSquared) {
      return this.isSummoned() ? false : super.removeWhenFarAway(distanceSquared);
   }

   public boolean requiresCustomPersistence() {
      return this.isSummoned() ? true : super.requiresCustomPersistence();
   }

   public boolean doHurtTarget(Entity target) {
      return this.isOwner(target) ? false : super.doHurtTarget(target);
   }

   public boolean canAttack(LivingEntity target) {
      return this.isOwner(target) ? false : super.canAttack(target);
   }

   public boolean isAlliedTo(Entity other) {
      return this.isOwner(other) ? true : super.isAlliedTo(other);
   }

   public void setTarget(@Nullable LivingEntity target) {
      if (!this.level().isClientSide) {
         LivingEntity owner = this.getOwnerEntity();
         if (target == this) {
            super.setTarget((LivingEntity)null);
            return;
         }

         if (owner != null && target == owner) {
            super.setTarget((LivingEntity)null);
            return;
         }
      }

      super.setTarget(target);
   }

   public boolean isShooting() {
      return this.entityData.get(SHOOTING);
   }

   public void setShooting(boolean shooting) {
      this.entityData.set(SHOOTING, shooting);
   }

   public void setCooldown(int cooldown) {
      this.entityData.set(COOLDOWN, cooldown);
   }

   public int getCooldown() {
      return this.entityData.get(COOLDOWN);
   }

   public void setAttackName(String attackName) {
      this.entityData.set(ATTACK_NAME, attackName);
   }

   public String getAttackName() {
      return (String)this.entityData.get(ATTACK_NAME);
   }

   public float getScale() {
      return this.entityData.get(SCALE);
   }

   public void setScale(float scale) {
      this.entityData.set(SCALE, scale);
   }

   public boolean hasLivingOwner() {
      LivingEntity owner = this.getOwnerEntity();
      return owner != null && owner.isAlive();
   }

   public boolean isOwnedByPlayer() {
      return this.getOwnerEntity() instanceof Player;
   }

   public boolean isOwnedByNonPlayer() {
      LivingEntity owner = this.getOwnerEntity();
      return owner != null && !(owner instanceof Player);
   }

   public boolean isWild() {
      return !this.isSummoned();
   }

   public boolean shouldTargetPlayers() {
      return this.isWild() || this.isOwnedByNonPlayer();
   }

   public boolean shouldTargetOverworldTargets() {
      return this.isWild() || this.isOwnedByNonPlayer();
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(DATA_ID_TYPE_VARIANT, 0);
      this.entityData.define(ATTACK_NAME, "attack1");
      this.entityData.define(SCALE, 1.0F);
      this.entityData.define(COOLDOWN, 0);
      this.entityData.define(SHOOTING, false);
      this.entityData.define(OWNER_UUID, Optional.empty());
      this.entityData.define(SUMMON_TICKS, 0);
      this.entityData.define(HAS_SPAWNED, true);
      this.entityData.define(SPAWN_TIMER, 0);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(2, new FlameAtronachShootingGoal(this, ModEntityDamageConfig.flameAtronachEntityDamage));
      this.goalSelector.addGoal(3, new FlameAtronachEntity.ConditionalGoal(new FollowOwnerGoal(this, 0.85D, 7.0F, 5.0F, 20.0F), this::isSummoned));
      this.goalSelector.addGoal(9, new FlameAtronachEntity.ConditionalGoal(new ConditionalWanderAroundFarGoal(this, (double)0.85F, 1.0F), this::isWild));
      this.goalSelector.addGoal(10, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new FlameAtronachEntity.ConditionalTargetGoal<>(new OwnerHurtByTargetGoal(this), this::hasLivingOwner));
      this.targetSelector.addGoal(2, new FlameAtronachEntity.ConditionalTargetGoal<>(new OwnerHurtTargetGoal(this), this::hasLivingOwner));
      this.targetSelector.addGoal(3, new CustomRevengeGoal(this, FlameAtronachEntity.class));
      this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Player.class, true, (player) -> this.shouldTargetPlayers() && !this.isOwner(player)));
      this.targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(this, Raider.class, true, (raider) -> this.shouldTargetOverworldTargets() && !this.isOwner(raider) && !this.isAlliedTo(raider)));
      this.targetSelector.addGoal(6, new NearestAttackableTargetGoal<>(this, Villager.class, true, (villager) -> this.shouldTargetOverworldTargets() && !this.isOwner(villager) && !this.isAlliedTo(villager)));
      this.targetSelector.addGoal(7, new NearestAttackableTargetGoal<>(this, IronGolem.class, true, (golem) -> this.shouldTargetOverworldTargets() && !this.isOwner(golem) && !this.isAlliedTo(golem)));
      this.targetSelector.addGoal(10, new FlameAtronachEntity.ConditionalTargetGoal(new NearestAttackableTargetGoal<>(this, Monster.class, true, (target) -> {
         if (target instanceof Creeper) {
            return false;
         } else if (target instanceof ZombifiedPiglin) {
            return false;
         } else if (target instanceof EnderMan) {
            return false;
         } else if (target instanceof Endermite) {
            return false;
         } else {
            return !this.isOwner(target);
         }
      }), this::isOwnedByPlayer));
   }

   public boolean canStandOnFluid(FluidState state) {
      return state.is(FluidTags.WATER) || state.is(FluidTags.LAVA);
   }

   public boolean fireImmune() {
      return true;
   }

   private @Nullable BlockPos getWaterBlockUnderFeet() {
      double y = this.getBoundingBox().minY - 0.05D;
      BlockPos under = BlockPos.containing(this.getX(), y, this.getZ());
      FluidState fs = this.level().getFluidState(under);
      return fs.is(FluidTags.WATER) ? under : null;
   }

   public static AttributeSupplier.Builder setAttributes() {
      return Monster.createMobAttributes().add(Attributes.FOLLOW_RANGE, 35.0D).add(Attributes.MOVEMENT_SPEED, 0.45D).add(Attributes.MAX_HEALTH, (double)ModEntityHealthConfig.flameAtronachEntityHealth).add(Attributes.ARMOR, (double)ModEntityArmorConfig.flameAtronachEntityArmor).add(Attributes.ATTACK_DAMAGE, 0.0D).add(Attributes.KNOCKBACK_RESISTANCE, (double)0.2F).add(Attributes.ATTACK_KNOCKBACK, 0.5D);
   }

   private PlayState mainPredicate(AnimationState state) {
      if (!this.getHasSpawned()) {
         return PlayState.STOP;
      } else if (state.isMoving()) {
         state.getController().setAnimation(RawAnimation.begin().then("walk", LoopType.LOOP));
         return PlayState.CONTINUE;
      } else if (!state.isMoving() && !this.isShooting()) {
         state.getController().setAnimation(RawAnimation.begin().then("idle", LoopType.LOOP));
         return PlayState.CONTINUE;
      } else {
         return PlayState.CONTINUE;
      }
   }

   private PlayState spawnPredicate(AnimationState state) {
      if (!this.getHasSpawned()) {
         state.getController().setAnimation(RawAnimation.begin().then("spawn", LoopType.PLAY_ONCE));
         return PlayState.CONTINUE;
      } else {
         return PlayState.STOP;
      }
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{new AnimationController(this, "spawning", 0, this::spawnPredicate)});
      controllers.add(new AnimationController[]{(new AnimationController(this, "main", 6, this::mainPredicate)).triggerableAnim("attack1", RawAnimation.begin().then("attack1", LoopType.PLAY_ONCE)).triggerableAnim("attack2", RawAnimation.begin().then("attack2", LoopType.PLAY_ONCE)).triggerableAnim("attackrotate", RawAnimation.begin().then("attackrotate", LoopType.PLAY_ONCE)).triggerableAnim("attackdual", RawAnimation.begin().then("attackdual", LoopType.PLAY_ONCE))});
   }

   public DraugrVariant getVariant() {
      return DraugrVariant.byId(this.getTypeVariant() & 255);
   }

   public int getTypeVariant() {
      return this.entityData.get(DATA_ID_TYPE_VARIANT);
   }

   private void setVariant(DraugrVariant variant) {
      this.entityData.set(DATA_ID_TYPE_VARIANT, variant.getId() & 255);
   }

   public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType spawnReason, @Nullable SpawnGroupData entityData, @Nullable CompoundTag entityNbt) {
      float randomScale = 1.0F + this.random.nextFloat() * 0.15F;
      this.setScale(randomScale);
      if (!this.level().isClientSide) {
         this.ensureBaseSpeedCaptured();
      }

      return super.finalizeSpawn(world, difficulty, spawnReason, entityData, entityNbt);
   }

   protected SoundEvent getHurtSound(DamageSource source) {
      double rand = Math.random();
      return rand < 0.5D ? ModSounds.FLAME_ATRONACH_INJURED_1 : ModSounds.FLAME_ATRONACH_INJURED_2;
   }

   protected SoundEvent getDeathSound() {
      return ModSounds.FLAME_ATRONACH_DEATH_1;
   }

   protected SoundEvent getAmbientSound() {
      return ModSounds.FLAME_ATRONACH_IDLE_1;
   }

   public void playAmbientSound() {
      SoundEvent soundEvent = this.getAmbientSound();
      if (soundEvent != null) {
         this.playSound(soundEvent, 0.8F, 1.0F);
      }

   }

   public int getAmbientSoundInterval() {
      return 160 + this.getRandom().nextInt(60);
   }

   public boolean hurt(DamageSource source, float amount) {
      if (!source.is(DamageTypes.IN_FIRE) && !source.is(DamageTypes.ON_FIRE) && !source.is(DamageTypes.LAVA) && !source.is(DamageTypes.HOT_FLOOR)) {
         Entity direct = source.getDirectEntity();
         DamageElementUtil.ElementResult r = DamageElementUtil.compute(source, direct, ELEMENT_CFG);
         float finalAmount = DamageElementUtil.apply(amount, r);
         return super.hurt(source, finalAmount);
      } else {
         return false;
      }
   }

   public void tick() {
      super.tick();
      if (this.shouldDespawnInPeaceful()) {
         this.remove(RemovalReason.DISCARDED);
      } else {
         if (!this.level().isClientSide && this.isSummoned()) {
            LivingEntity owner = this.getOwnerEntity();
            if (owner == null || !owner.isAlive()) {
               this.hurt(this.damageSources().generic(), Float.MAX_VALUE);
               return;
            }
         }

         if (this.tickCount % 2 == 0) {
            BlockPos waterPos = this.getWaterBlockUnderFeet();
            if (waterPos != null && !this.level().isClientSide) {
               this.level().setBlock(waterPos, Blocks.COBBLESTONE.defaultBlockState(), 3);
               ServerLevel sw = (ServerLevel)this.level();
               sw.sendParticles(ParticleTypes.SMOKE, (double)waterPos.getX() + 0.5D, (double)waterPos.getY() + 1.02D, (double)waterPos.getZ() + 0.5D, 6, 0.15D, 0.05D, 0.15D, 0.0D);
               this.level().playSound((Player)null, waterPos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.2F, 0.8F + this.getRandom().nextFloat() * 0.4F);
            }
         }

         if (!this.entityData.get(HAS_SPAWNED) && this.tickCount <= 28) {
            this.spawnGroundFlameBurst();
         }

         if (this.tickCount == 1 && !this.entityData.get(HAS_SPAWNED)) {
            this.ensureBaseSpeedCaptured();
            this.freezeForSpawn();
            this.playSound(ModSounds.FLAME_ATRONACH_SUMMON, 0.75F + this.getRandom().nextFloat() * 0.2F, 0.8F + this.getRandom().nextFloat() * 0.4F);
         } else if (this.tickCount == 32 && !this.entityData.get(HAS_SPAWNED)) {
            this.entityData.set(HAS_SPAWNED, true);
            this.unfreezeAfterSpawn();
         }

         if (!this.level().isClientSide && this.isSummoned()) {
            int t = this.getSummonTicks();
            if (t <= 0) {
               this.hurt(this.damageSources().generic(), Float.MAX_VALUE);
               return;
            }

            this.setSummonTicks(t - 1);
         }

      }
   }

   public void addAdditionalSaveData(CompoundTag nbt) {
      super.addAdditionalSaveData(nbt);
      nbt.putInt("Variant", this.getTypeVariant());
      UUID owner = this.getOwnerUuid();
      if (owner != null) {
         nbt.putUUID("Owner", owner);
      }

      nbt.putInt("SummonTicks", this.getSummonTicks());
      nbt.putBoolean("HasSpawned", this.getHasSpawned());
      nbt.putInt("SpawnTimer", this.getSpawnTimer());
      nbt.putDouble("BaseMoveSpeed", this.baseMoveSpeed);
   }

   public void readAdditionalSaveData(CompoundTag nbt) {
      super.readAdditionalSaveData(nbt);
      this.entityData.set(DATA_ID_TYPE_VARIANT, nbt.getInt("Variant"));
      if (nbt.hasUUID("Owner")) {
         this.setOwnerUuid(nbt.getUUID("Owner"));
      } else {
         this.setOwnerUuid((UUID)null);
      }

      if (nbt.contains("SummonTicks")) {
         this.setSummonTicks(nbt.getInt("SummonTicks"));
      } else {
         this.setSummonTicks(0);
      }

      if (nbt.contains("HasSpawned")) {
         this.entityData.set(HAS_SPAWNED, nbt.getBoolean("HasSpawned"));
      } else {
         this.entityData.set(HAS_SPAWNED, true);
      }

      if (nbt.contains("SpawnTimer")) {
         this.entityData.set(SPAWN_TIMER, nbt.getInt("SpawnTimer"));
      } else {
         this.entityData.set(SPAWN_TIMER, 0);
      }

      if (nbt.contains("BaseMoveSpeed")) {
         this.baseMoveSpeed = nbt.getDouble("BaseMoveSpeed");
      }

      if (this.isSummoned()) {
         this.setPersistenceRequired();
      }

   }

   private void spawnGroundFlameBurst() {
      Level x = this.level();
      if (x instanceof ServerLevel sw) {
         double var28 = this.getX();
         double y = this.getY();
         double z = this.getZ();
         byte count = 2;
         double radius = 1.0D;

         for(int i = 0; i < count; ++i) {
            double ox = (this.random.nextDouble() - 0.5D) * radius;
            double oz = (this.random.nextDouble() - 0.5D) * radius;
            double px = var28 + ox;
            double py = y + -0.075D;
            double pz = z + oz;
            double dx = ox * 0.06D;
            double dz = oz * 0.06D;
            double dy = 0.07D + this.random.nextDouble() * 0.04D;
            sw.sendParticles(ModParticles.GROUND_FLAME_PARTICLE, px, py, pz, 1, dx, dy, dz, 0.0D);
         }

      }
   }

   protected void playStepSound(BlockPos pos, BlockState state) {
      this.playSound(ModSounds.FLAME_ATRONACH_WALK_1, 0.15F, 0.9F + this.getRandom().nextFloat() * 0.4F);
   }

   public boolean causeFallDamage(float fallDistance, float damageMultiplier, DamageSource source) {
      return false;
   }

   public boolean isSensitiveToWater() {
      return true;
   }

   public static boolean canMobSpawnWithRate(EntityType<? extends Monster> type, ServerLevelAccessor world, MobSpawnType spawnReason, BlockPos pos, RandomSource random) {
      if (spawnReason != MobSpawnType.SPAWNER && spawnReason != MobSpawnType.SPAWN_EGG && spawnReason != MobSpawnType.COMMAND && spawnReason != MobSpawnType.EVENT) {
         if (!world.getBiome(pos).is(Biomes.MUSHROOM_FIELDS) && !world.getBiome(pos).is(BiomeTags.HAS_ANCIENT_CITY)) {
            int randomValue = random.nextInt(10);
            return world.getDifficulty() != Difficulty.PEACEFUL && isDarkEnoughToSpawn(world, pos, random) && checkMobSpawnRules(type, world, spawnReason, pos, random) && randomValue < ModSpawnRateConfig.flameAtronachSpawnRate;
         } else {
            return false;
         }
      } else {
         return true;
      }
   }

   protected void dropFromLootTable(DamageSource source, boolean causedByPlayer) {
      if (!this.isSummoned()) {
         super.dropFromLootTable(source, causedByPlayer);
      }
   }

   protected void dropCustomDeathLoot(DamageSource source, int lootingMultiplier, boolean allowDrops) {
      if (!this.isSummoned()) {
         super.dropCustomDeathLoot(source, lootingMultiplier, allowDrops);
      }
   }

   protected void dropExperience() {
      if (!this.isSummoned()) {
         super.dropExperience();
      }
   }

   private static class ConditionalGoal extends Goal {
      private final Goal wrapped;
      private final BooleanSupplier enabled;

      private ConditionalGoal(Goal wrapped, BooleanSupplier enabled) {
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

   private static class ConditionalTargetGoal<T extends Goal> extends Goal {
      private final T wrapped;
      private final BooleanSupplier enabled;

      private ConditionalTargetGoal(T wrapped, BooleanSupplier enabled) {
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
