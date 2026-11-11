package com.groid.cinematics.added.mebahel.dwarven.entity.custom;

import com.groid.cinematics.added.mebahel.dwarven.config.ModEntityArmorConfig;
import com.groid.cinematics.added.mebahel.dwarven.config.ModEntityDamageConfig;
import com.groid.cinematics.added.mebahel.dwarven.config.ModEntityHealthConfig;
import com.groid.cinematics.added.mebahel.dwarven.entity.ai.CustomRevengeGoal;
import com.groid.cinematics.added.mebahel.dwarven.entity.ai.dwarven_spider.DwarvenSpiderGuardianJumpAttackGoal;
import com.groid.cinematics.added.mebahel.dwarven.entity.ai.dwarven_spider.DwarvenSpiderGuardianMeleeAttackGoal;
import com.groid.cinematics.added.mebahel.dwarven.entity.ai.dwarven_spider.DwarvenSpiderWanderFarGoal;
import com.groid.cinematics.added.mebahel.dwarven.sound.ModSounds;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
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
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.entity.Entity.RemovalReason;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animatable.instance.SingletonAnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.animation.Animation.LoopType;
import software.bernie.geckolib.core.object.PlayState;

public class DwemerSpiderGuardianEntity extends DwemerEntity implements GeoEntity {
   double rand;
   public static final EntityDataAccessor<Boolean> SHOOTING = SynchedEntityData.defineId(DwemerSpiderGuardianEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> SWINGING = SynchedEntityData.defineId(DwemerSpiderGuardianEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Float> COOLDOWN = SynchedEntityData.defineId(DwemerSpiderGuardianEntity.class, EntityDataSerializers.FLOAT);
   public static final EntityDataAccessor<String> ATTACK_NAME = SynchedEntityData.defineId(DwemerSpiderGuardianEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<Boolean> IS_MINING = SynchedEntityData.defineId(DwemerSpiderGuardianEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Integer> MINING_COOLDOWN = SynchedEntityData.defineId(DwemerSpiderGuardianEntity.class, EntityDataSerializers.INT);
   private final AnimatableInstanceCache factory = new SingletonAnimatableInstanceCache(this);
   public static final EntityDataAccessor<String> CURRENT_ANIMATION = SynchedEntityData.defineId(DwemerSpiderGuardianEntity.class, EntityDataSerializers.STRING);
   private static final EntityDataAccessor<Integer> DATA_ID_TYPE_VARIANT = SynchedEntityData.defineId(DwemerSpiderGuardianEntity.class, EntityDataSerializers.INT);

   public DwemerSpiderGuardianEntity(EntityType<? extends DwemerEntity> entityType, Level world) {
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

   public void tick() {
      super.tick();
      if (this.shouldDespawnInPeaceful()) {
         this.remove(RemovalReason.DISCARDED);
      }

      if (this.entityData.get(MINING_COOLDOWN) > 0) {
         this.entityData.set(MINING_COOLDOWN, this.entityData.get(MINING_COOLDOWN) - 1);
      }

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
   }

   public static AttributeSupplier.Builder setAttributes() {
      return Monster.createMobAttributes().add(Attributes.FOLLOW_RANGE, 20.0D).add(Attributes.MAX_HEALTH, (double)ModEntityHealthConfig.dwemerSpiderGuardianEntityHealth).add(Attributes.MOVEMENT_SPEED, 0.3D).add(Attributes.ARMOR, (double)ModEntityArmorConfig.dwemerSpiderGuardianEntityArmor).add(Attributes.ATTACK_DAMAGE, (double)ModEntityDamageConfig.dwemerSpiderGuardianEntityMeleeDamage).add(Attributes.KNOCKBACK_RESISTANCE, (double)0.6F).add(Attributes.ATTACK_KNOCKBACK, (double)0.3F);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(1, new FloatGoal(this));
      this.goalSelector.addGoal(2, new DwarvenSpiderGuardianJumpAttackGoal(this));
      this.goalSelector.addGoal(3, new DwarvenSpiderGuardianMeleeAttackGoal(this, 1.0D, 1));
      this.goalSelector.addGoal(5, new DwarvenSpiderWanderFarGoal(this, 1.0D, 1.0F));
      this.targetSelector.addGoal(1, new CustomRevengeGoal(this, DwemerEntity.class));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Villager.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Raider.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Zombie.class, true));
   }

   public void die(DamageSource source) {
      super.die(source);
   }

   private <E extends GeoAnimatable> PlayState predicate(AnimationState<E> event) {
      if (event.isMoving() && !this.isSwinging()) {
         event.getController().setAnimation(RawAnimation.begin().then("walk", LoopType.LOOP));
         this.setCurrentAnimation("walk");
         return PlayState.CONTINUE;
      } else {
         if (!this.isSwinging()) {
            this.setCurrentAnimation("idle");
            event.getController().setAnimation(RawAnimation.begin().then("idle", LoopType.LOOP));
         }

         return PlayState.CONTINUE;
      }
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{new AnimationController(this, "controller", 0, this::predicate)});
      controllers.add(new AnimationController[]{(new AnimationController(this, "attacking", 4, (state) -> PlayState.CONTINUE)).triggerableAnim("jump_attack", RawAnimation.begin().then("jump_attack", LoopType.PLAY_ONCE)).triggerableAnim("attack1", RawAnimation.begin().then("attack1", LoopType.PLAY_ONCE)).triggerableAnim("attack_delay", RawAnimation.begin().then("attack_delay", LoopType.PLAY_ONCE)).triggerableAnim("attack_double", RawAnimation.begin().then("attack_double", LoopType.PLAY_ONCE))});
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.factory;
   }

   public boolean causeFallDamage(float fallDistance, float damageMultiplier, DamageSource damageSource) {
      float threshold = 5.0F;
      float effectiveFall = fallDistance - threshold;
      if (effectiveFall <= 0.0F) {
         return false;
      } else {
         super.causeFallDamage(fallDistance - threshold, damageMultiplier, damageSource);
         return true;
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
   }

   public void readAdditionalSaveData(CompoundTag nbt) {
      super.readAdditionalSaveData(nbt);
      this.entityData.set(DATA_ID_TYPE_VARIANT, nbt.getInt("Variant"));
   }

   public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType spawnReason, @Nullable SpawnGroupData entityData, @Nullable CompoundTag entityNbt) {
      return super.finalizeSpawn(world, difficulty, spawnReason, entityData, entityNbt);
   }

   private int getTypeVariant() {
      return this.entityData.get(DATA_ID_TYPE_VARIANT);
   }

   protected void playStepSound(BlockPos pos, BlockState state) {
      this.playSound(ModSounds.DWARVEN_SPIDER_WALK, 0.15F, 1.0F);
   }

   public void playSound(SoundEvent sound, float volume, float pitch) {
      super.playSound(sound, volume, 0.7F);
   }
}
