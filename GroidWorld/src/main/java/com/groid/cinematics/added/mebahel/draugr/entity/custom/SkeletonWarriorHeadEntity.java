package com.groid.cinematics.added.mebahel.draugr.entity.custom;

import java.util.Objects;
import com.groid.cinematics.added.mebahel.draugr.config.ModEntityArmorConfig;
import com.groid.cinematics.added.mebahel.draugr.config.ModEntityHealthConfig;
import com.groid.cinematics.added.mebahel.draugr.config.ModSpawnRateConfig;
import com.groid.cinematics.added.mebahel.draugr.entity.ModEntities;
import com.groid.cinematics.added.mebahel.draugr.entity.ai.util.CustomRevengeGoal;
import com.groid.cinematics.added.mebahel.draugr.entity.ai.util.FleeTargetGoal;
import com.groid.cinematics.added.mebahel.draugr.entity.variant.DraugrVariant;
import com.groid.cinematics.added.mebahel.draugr.util.DamageElementUtil;
import com.groid.cinematics.added.mebahel.draugr.util.PreDamageResult;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.core.Holder;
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
import software.bernie.geckolib.core.animation.AnimationController.State;
import software.bernie.geckolib.core.object.PlayState;

public class SkeletonWarriorHeadEntity extends DraugrEntity implements GeoEntity {
   public boolean shouldDespawn;
   private int lifeTickCounter = 0;
   private boolean stoppedMoving = false;
   private final AnimatableInstanceCache factory = new SingletonAnimatableInstanceCache(this);
   public static final EntityDataAccessor<Integer> DATA_ID_TYPE_VARIANT = SynchedEntityData.defineId(SkeletonWarriorHeadEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Boolean> SWINGING = SynchedEntityData.defineId(SkeletonWarriorHeadEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> SHOULD_RESPAWN = SynchedEntityData.defineId(SkeletonWarriorHeadEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<String> ATTACK_NAME = SynchedEntityData.defineId(SkeletonWarriorHeadEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<Boolean> HAS_SPAWNED = SynchedEntityData.defineId(SkeletonWarriorHeadEntity.class, EntityDataSerializers.BOOLEAN);

   public SkeletonWarriorHeadEntity(EntityType<? extends DraugrEntity> entityType, Level world) {
      super(entityType, world);
      this.ambientSoundTime = -this.getAmbientSoundInterval();
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.factory;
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

   public boolean getHasSpawned() {
      return this.entityData.get(HAS_SPAWNED);
   }

   public void setHasSpawned(boolean bool) {
      this.entityData.set(HAS_SPAWNED, bool);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(SWINGING, false);
      this.entityData.define(DATA_ID_TYPE_VARIANT, 0);
      this.entityData.define(ATTACK_NAME, "attack");
      this.entityData.define(HAS_SPAWNED, false);
      this.entityData.define(SHOULD_RESPAWN, false);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(1, new FloatGoal(this));
      this.goalSelector.addGoal(2, new FleeTargetGoal(this, (double)0.38F));
      this.targetSelector.addGoal(1, new CustomRevengeGoal(this, SkeletonWarriorHeadEntity.class));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Villager.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Raider.class, true));
   }

   public static AttributeSupplier.Builder setAttributes() {
      return Monster.createMobAttributes().add(Attributes.FOLLOW_RANGE, 35.0D).add(Attributes.MOVEMENT_SPEED, (double)0.72F).add(Attributes.MAX_HEALTH, (double)ModEntityHealthConfig.skeletonWarriorHeadEntityHealth).add(Attributes.ARMOR, (double)ModEntityArmorConfig.skeletonWarriorHeadEntityArmor).add(Attributes.ATTACK_DAMAGE, 0.0D).add(Attributes.KNOCKBACK_RESISTANCE, (double)0.2F).add(Attributes.ATTACK_KNOCKBACK, 0.5D);
   }

   private PlayState predicate(AnimationState animationState) {
      if (animationState.isMoving() && !this.stoppedMoving) {
         animationState.getController().setAnimation(RawAnimation.begin().then("walk", LoopType.LOOP));
         return PlayState.CONTINUE;
      } else if (!animationState.isMoving() && !this.isAggressive() && !this.stoppedMoving) {
         animationState.getController().setAnimation(RawAnimation.begin().then("idle", LoopType.LOOP));
         return PlayState.CONTINUE;
      } else {
         return PlayState.CONTINUE;
      }
   }

   private PlayState spawnPredicate(AnimationState state) {
      if (!this.getHasSpawned()) {
         state.getController().setAnimation(RawAnimation.begin().then("spawn", LoopType.PLAY_ONCE));
         if (state.getController().getAnimationState() == State.STOPPED) {
            this.setHasSpawned(true);
         }
      }

      return PlayState.CONTINUE;
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{new AnimationController(this, "controller", 0, this::predicate)});
      controllers.add(new AnimationController[]{new AnimationController(this, "spawning", 0, this::spawnPredicate)});
      controllers.add(new AnimationController[]{(new AnimationController(this, "respawning", 0, (state) -> PlayState.CONTINUE)).triggerableAnim("respawn", RawAnimation.begin().then("respawn", LoopType.PLAY_ONCE))});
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
      Holder<Biome> biome = world.getBiome(this.blockPosition());
      if (spawnReason != MobSpawnType.SPAWN_EGG && spawnReason != MobSpawnType.COMMAND && spawnReason != MobSpawnType.SPAWNER && spawnReason != MobSpawnType.EVENT) {
         int randomValue = this.random.nextInt(10);
         if (randomValue >= ModSpawnRateConfig.draugrSpawnRate) {
            this.remove(RemovalReason.DISCARDED);
         }
      }

      boolean useAxeVariant = this.random.nextBoolean();
      DraugrVariant variant;
      if (!biome.is(net.minecraftforge.common.Tags.Biomes.IS_DESERT) && !biome.is(net.minecraft.tags.BiomeTags.IS_BADLANDS)) {
         if (!biome.is(net.minecraftforge.common.Tags.Biomes.IS_COLD) && !biome.is(net.minecraftforge.common.Tags.Biomes.IS_SNOWY) && !biome.is(net.minecraftforge.common.Tags.Biomes.IS_SNOWY) && !biome.is(net.minecraftforge.common.Tags.Biomes.IS_SNOWY) && !biome.is(net.minecraft.tags.BiomeTags.IS_TAIGA)) {
            variant = useAxeVariant ? DraugrVariant.TEMPERATE_AXE : DraugrVariant.TEMPERATE;
         } else {
            variant = useAxeVariant ? DraugrVariant.COLD_AXE : DraugrVariant.COLD;
         }
      } else {
         variant = useAxeVariant ? DraugrVariant.HOT_AXE : DraugrVariant.HOT;
      }

      this.setVariant(variant);
      this.setTarget((LivingEntity)null);
      return super.finalizeSpawn(world, difficulty, spawnReason, entityData, entityNbt);
   }

   protected SoundEvent getAmbientSound() {
      return SoundEvents.SKELETON_AMBIENT;
   }

   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.SKELETON_HURT;
   }

   protected SoundEvent getDeathSound() {
      return SoundEvents.SKELETON_DEATH;
   }

   protected void playStepSound(BlockPos pos, BlockState state) {
      this.playSound(SoundEvents.SKELETON_STEP, 0.75F, 1.0F);
   }

   protected PreDamageResult preDamage(DamageSource source, float amount, @Nullable Entity direct, @Nullable Entity attacker) {
      DamageElementUtil.ElementResult r = DamageElementUtil.compute(source, direct, DamageElementUtil.ElementConfig.defaultPriority(1.5F, 1.0F, 1.0F));
      float finalAmount = DamageElementUtil.apply(amount, r);
      return new PreDamageResult(false, finalAmount, r);
   }

   public void addAdditionalSaveData(CompoundTag nbt) {
      super.addAdditionalSaveData(nbt);
      nbt.putBoolean("HasSpawned", true);
   }

   public void readAdditionalSaveData(CompoundTag nbt) {
      super.readAdditionalSaveData(nbt);
      this.setHasSpawned(nbt.getBoolean("HasSpawned"));
   }

   public void tick() {
      super.tick();
      ++this.lifeTickCounter;
      if (this.lifeTickCounter == 1 && !this.getHasSpawned()) {
         this.triggerAnim("spawning", "spawn");
         ((AttributeInstance)Objects.requireNonNull(this.getAttribute(Attributes.MOVEMENT_SPEED))).setBaseValue(0.0D);
      } else if (this.lifeTickCounter == 14 && !this.getHasSpawned()) {
         this.setHasSpawned(true);
         ((AttributeInstance)Objects.requireNonNull(this.getAttribute(Attributes.MOVEMENT_SPEED))).setBaseValue(this.speed);
      }

      if (this.lifeTickCounter == 80 && !this.stoppedMoving) {
         this.stoppedMoving = true;
         ((AttributeInstance)Objects.requireNonNull(this.getAttribute(Attributes.MOVEMENT_SPEED))).setBaseValue(0.0D);
         this.triggerAnim("respawning", "respawn");
      }

      if (this.lifeTickCounter >= 92) {
         this.spawnSkeletonWarrior(this.level());
      }

   }

   private void spawnSkeletonWarrior(Level world) {
      SkeletonWarriorEntity servant = (SkeletonWarriorEntity)ModEntities.SKELETON_WARRIOR.create(world);
      if (servant != null) {
         if (this.isPartOfRaid()) {
            servant.setPartOfRaid(Boolean.valueOf(true));
         }

         servant.setCanDropHead(false);
         servant.setPos(this.getX(), this.getY(), this.getZ());
         world.addFreshEntity(servant);
      }

      this.remove(RemovalReason.DISCARDED);
   }
}
