package com.groid.cinematics.added.mebahel.draugr.entity.custom;

import com.groid.cinematics.added.mebahel.draugr.config.ModEntityArmorConfig;
import com.groid.cinematics.added.mebahel.draugr.config.ModEntityDamageConfig;
import com.groid.cinematics.added.mebahel.draugr.config.ModEntityHealthConfig;
import com.groid.cinematics.added.mebahel.draugr.config.ModSpawnRateConfig;
import com.groid.cinematics.added.mebahel.draugr.entity.ModEntities;
import com.groid.cinematics.added.mebahel.draugr.entity.ai.SkeletonWarriorMeleeAttackGoal;
import com.groid.cinematics.added.mebahel.draugr.entity.ai.util.ConditionalWanderAroundFarGoal;
import com.groid.cinematics.added.mebahel.draugr.entity.ai.util.CustomRevengeGoal;
import com.groid.cinematics.added.mebahel.draugr.entity.variant.SkeletonWarriorVariant;
import com.groid.cinematics.added.mebahel.draugr.sound.ModSounds;
import com.groid.cinematics.added.mebahel.draugr.util.DamageElementUtil;
import com.groid.cinematics.added.mebahel.draugr.util.PreDamageResult;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.Util;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.util.RandomSource;
import net.minecraft.tags.BiomeTags;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animatable.instance.SingletonAnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.animation.Animation.LoopType;
import software.bernie.geckolib.core.animation.AnimationController.State;
import software.bernie.geckolib.core.object.PlayState;

public class SkeletonWarriorEntity extends DraugrEntity implements GeoEntity {
   private final AnimatableInstanceCache factory = new SingletonAnimatableInstanceCache(this);
   double rand;
   public static final EntityDataAccessor<Integer> DATA_ID_TYPE_VARIANT = SynchedEntityData.defineId(SkeletonWarriorEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Boolean> SWINGING = SynchedEntityData.defineId(SkeletonWarriorEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<String> ATTACK_NAME = SynchedEntityData.defineId(SkeletonWarriorEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<Boolean> HAS_SPAWNED = SynchedEntityData.defineId(SkeletonWarriorEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> CAN_DROP_HEAD = SynchedEntityData.defineId(SkeletonWarriorEntity.class, EntityDataSerializers.BOOLEAN);

   public SkeletonWarriorEntity(EntityType<? extends DraugrEntity> entityType, Level world) {
      super(entityType, world);
      this.ambientSoundTime = -this.getAmbientSoundInterval();
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.factory;
   }

   public boolean shouldDespawnInPeaceful() {
      return this.level().getDifficulty() == Difficulty.PEACEFUL;
   }

   public boolean getHasSpawned() {
      return this.entityData.get(HAS_SPAWNED);
   }

   public void setHasSpawned(boolean bool) {
      this.entityData.set(HAS_SPAWNED, bool);
   }

   public void setSwinging(boolean swinging) {
      this.entityData.set(SWINGING, swinging);
   }

   public boolean isSwinging() {
      return this.entityData.get(SWINGING);
   }

   public void setAttackName(String attackName) {
      this.entityData.set(ATTACK_NAME, attackName);
   }

   public String getAttackName() {
      return (String)this.entityData.get(ATTACK_NAME);
   }

   public boolean canDropHead() {
      return this.entityData.get(CAN_DROP_HEAD);
   }

   public void setCanDropHead(boolean canDropHead) {
      this.entityData.set(CAN_DROP_HEAD, canDropHead);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(SWINGING, false);
      this.entityData.define(DATA_ID_TYPE_VARIANT, 0);
      this.entityData.define(ATTACK_NAME, "attack");
      this.entityData.define(HAS_SPAWNED, true);
      this.entityData.define(CAN_DROP_HEAD, true);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(1, new FloatGoal(this));
      this.goalSelector.addGoal(2, new SkeletonWarriorMeleeAttackGoal(this, 1.0D, 30, 18, 6));
      this.goalSelector.addGoal(9, new ConditionalWanderAroundFarGoal(this, (double)0.85F, 1.0F));
      this.goalSelector.addGoal(10, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new CustomRevengeGoal(this, DraugrEntity.class));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Villager.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Raider.class, true));
   }

   public static AttributeSupplier.Builder setAttributes() {
      return Monster.createMobAttributes().add(Attributes.FOLLOW_RANGE, 35.0D).add(Attributes.MOVEMENT_SPEED, 0.3D).add(Attributes.MAX_HEALTH, (double)ModEntityHealthConfig.skeletonWarriorEntityHealth).add(Attributes.ARMOR, (double)ModEntityArmorConfig.skeletonWarriorEntityArmor).add(Attributes.ATTACK_DAMAGE, (double)ModEntityDamageConfig.skeletonWarriorEntityMeleeDamage).add(Attributes.KNOCKBACK_RESISTANCE, (double)0.2F).add(Attributes.ATTACK_KNOCKBACK, 0.5D);
   }

   private PlayState predicate(AnimationState animationState) {
      if (!this.getHasSpawned()) {
         return PlayState.STOP;
      } else if (animationState.isMoving()) {
         animationState.getController().setAnimation(RawAnimation.begin().then("transition_walk", LoopType.PLAY_ONCE).then("walk", LoopType.LOOP));
         return PlayState.CONTINUE;
      } else if (!animationState.isMoving() && !this.isSwinging()) {
         animationState.getController().setAnimation(RawAnimation.begin().then("idle", LoopType.LOOP));
         return PlayState.CONTINUE;
      } else {
         return PlayState.CONTINUE;
      }
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{new AnimationController(this, "controller", 0, this::predicate)});
      controllers.add(new AnimationController[]{(new AnimationController(this, "attacking", 0, (state) -> PlayState.CONTINUE)).triggerableAnim("attack", RawAnimation.begin().then("attack", LoopType.PLAY_ONCE)).triggerableAnim("attack2", RawAnimation.begin().then("attack2", LoopType.PLAY_ONCE))});
      controllers.add(new AnimationController[]{new AnimationController(this, "spawning", 0, (state) -> {
         if (!this.getHasSpawned()) {
            state.getController().setAnimation(RawAnimation.begin().then("spawn", LoopType.PLAY_ONCE));
            return PlayState.CONTINUE;
         } else {
            return PlayState.STOP;
         }
      })});
   }

   public SkeletonWarriorVariant getSkeletonWarriorVariant() {
      return SkeletonWarriorVariant.byId(this.getTypeVariant() & 255);
   }

   public int getTypeVariant() {
      return this.entityData.get(DATA_ID_TYPE_VARIANT);
   }

   private void setVariant(SkeletonWarriorVariant variant) {
      this.entityData.set(DATA_ID_TYPE_VARIANT, variant.getId() & 255);
   }

   public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType spawnReason, @Nullable SpawnGroupData entityData, @Nullable CompoundTag entityNbt) {
      SkeletonWarriorVariant variant = (SkeletonWarriorVariant)Util.getRandom(SkeletonWarriorVariant.values(), this.random);
      this.setVariant(variant);
      float randomScale = 1.0F + this.random.nextFloat() * 0.15F;
      this.setDraugrScale(randomScale);
      this.setHasSpawned(!this.raidSpawnIntro);
      return entityData;
   }

   public static boolean canMobSpawnWithRate(EntityType<? extends Monster> type, ServerLevelAccessor world, MobSpawnType spawnReason, BlockPos pos, RandomSource random, Boolean draugrCanSpawnInDark) {
      if (spawnReason != MobSpawnType.SPAWNER && spawnReason != MobSpawnType.SPAWN_EGG && spawnReason != MobSpawnType.COMMAND && spawnReason != MobSpawnType.EVENT) {
         if (!world.getBiome(pos).is(Biomes.MUSHROOM_FIELDS) && !world.getBiome(pos).is(BiomeTags.HAS_ANCIENT_CITY)) {
            if (draugrCanSpawnInDark) {
               BlockPos blockPos = pos.below();
               if (!world.getBlockState(blockPos).isValidSpawn(world, blockPos, type)) {
                  return false;
               } else {
                  int randomValue = random.nextInt(10);
                  return randomValue < ModSpawnRateConfig.skeletonWarriorSpawnRate;
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return true;
      }
   }

   protected SoundEvent getAmbientSound() {
      double rand = Math.random();
      return rand < 0.5D ? ModSounds.SKELETON_WARRIOR_AMBIENT_1 : ModSounds.SKELETON_WARRIOR_AMBIENT_2;
   }

   protected SoundEvent getHurtSound(DamageSource source) {
      double rand = Math.random();
      return rand < 0.5D ? ModSounds.SKELETON_WARRIOR_HURT_2 : ModSounds.SKELETON_WARRIOR_HURT_3;
   }

   protected SoundEvent getDeathSound() {
      double rand = Math.random();
      return rand < 0.5D ? ModSounds.SKELETON_WARRIOR_DEATH_1 : ModSounds.SKELETON_WARRIOR_DEATH_2;
   }

   protected void playStepSound(BlockPos pos, BlockState state) {
      this.playSound(ModSounds.SKELETON_WARRIOR_WALK_1, 0.75F, 0.8F + this.getRandom().nextFloat() * 0.4F);
   }

   protected PreDamageResult preDamage(DamageSource source, float amount, @Nullable Entity direct, @Nullable Entity attacker) {
      DamageElementUtil.ElementResult r = DamageElementUtil.compute(source, direct, DamageElementUtil.ElementConfig.defaultPriority(1.5F, 1.0F, 1.0F));
      float finalAmount = DamageElementUtil.apply(amount, r);
      return new PreDamageResult(false, finalAmount, r);
   }

   public void die(DamageSource cause) {
      super.die(cause);
      if (this.canDropHead()) {
         this.rand = Math.random();
         if (this.rand < 0.4D && cause.getEntity() instanceof Player) {
            Level world = this.getCommandSenderWorld();
            double x = this.getX();
            double y = this.getY();
            double z = this.getZ();
            SkeletonWarriorHeadEntity head = new SkeletonWarriorHeadEntity(ModEntities.SKELETON_WARRIOR_HEAD, this.level());
            if (this.isPartOfRaid()) {
               head.setPartOfRaid(Boolean.valueOf(true));
            }

            head.setPos(x, y, z);
            world.addFreshEntity(head);
         }

      }
   }

   private PlayState spawnPredicate(AnimationState state) {
      if (!this.getHasSpawned()) {
         state.getController().setAnimation(RawAnimation.begin().then("spawn", LoopType.PLAY_ONCE));
         if (state.getController().getAnimationState() != State.STOPPED) {
            this.spawnHoveringParticles();
         } else {
            this.setHasSpawned(true);
         }
      }

      return PlayState.CONTINUE;
   }

   public void addAdditionalSaveData(CompoundTag nbt) {
      super.addAdditionalSaveData(nbt);
      nbt.putBoolean("CanDropHead", this.canDropHead());
   }

   public void readAdditionalSaveData(CompoundTag nbt) {
      super.readAdditionalSaveData(nbt);
      if (nbt.contains("CanDropHead")) {
         this.setCanDropHead(nbt.getBoolean("CanDropHead"));
      }

   }
}
