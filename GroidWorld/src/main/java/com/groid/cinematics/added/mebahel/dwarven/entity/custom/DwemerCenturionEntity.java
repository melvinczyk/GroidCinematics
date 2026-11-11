package com.groid.cinematics.added.mebahel.dwarven.entity.custom;

import java.util.Objects;
import com.groid.cinematics.added.mebahel.dwarven.config.ModEntityArmorConfig;
import com.groid.cinematics.added.mebahel.dwarven.config.ModEntityDamageConfig;
import com.groid.cinematics.added.mebahel.dwarven.config.ModEntityHealthConfig;
import com.groid.cinematics.added.mebahel.dwarven.entity.ai.CustomRevengeGoal;
import com.groid.cinematics.added.mebahel.dwarven.entity.ai.dwarven_centurion.DwarvenCenturionMeleeAttackGoal;
import com.groid.cinematics.added.mebahel.dwarven.entity.ai.dwarven_centurion.DwarvenCenturionShootingGoal;
import com.groid.cinematics.added.mebahel.dwarven.sound.ModSounds;
import com.groid.cinematics.added.mebahel.api.util.LargeEntityPathNodeMaker;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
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
import net.minecraft.util.Mth;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ServerLevelAccessor;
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

public class DwemerCenturionEntity extends DwemerEntity implements GeoEntity {
   double last_step = 0.0D;
   double rand;
   public static final EntityDataAccessor<Boolean> SHOOTING = SynchedEntityData.defineId(DwemerCenturionEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> SWINGING = SynchedEntityData.defineId(DwemerCenturionEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Float> COOLDOWN = SynchedEntityData.defineId(DwemerCenturionEntity.class, EntityDataSerializers.FLOAT);
   public static final EntityDataAccessor<String> ATTACK_NAME = SynchedEntityData.defineId(DwemerCenturionEntity.class, EntityDataSerializers.STRING);
   private final AnimatableInstanceCache factory = new SingletonAnimatableInstanceCache(this);
   public static final EntityDataAccessor<String> CURRENT_ANIMATION = SynchedEntityData.defineId(DwemerCenturionEntity.class, EntityDataSerializers.STRING);
   private static final EntityDataAccessor<Integer> DATA_ID_TYPE_VARIANT = SynchedEntityData.defineId(DwemerCenturionEntity.class, EntityDataSerializers.INT);

   public DwemerCenturionEntity(EntityType<? extends DwemerEntity> entityType, Level world) {
      super(entityType, world);
      this.ambientSoundTime = -this.getAmbientSoundInterval();
      this.setPersistenceRequired();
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

      if (this.isShooting()) {
         ((AttributeInstance)Objects.requireNonNull(this.getAttribute(Attributes.MOVEMENT_SPEED))).setBaseValue(0.0D);
      } else if (((AttributeInstance)Objects.requireNonNull(this.getAttribute(Attributes.MOVEMENT_SPEED))).getValue() == 0.0D && !this.isShooting()) {
         ((AttributeInstance)Objects.requireNonNull(this.getAttribute(Attributes.MOVEMENT_SPEED))).setBaseValue(0.3D);
      }

   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(SHOOTING, false);
      this.entityData.define(SWINGING, false);
      this.entityData.define(COOLDOWN, 0.0F);
      this.entityData.define(DATA_ID_TYPE_VARIANT, 0);
      this.entityData.define(ATTACK_NAME, "attack2");
      this.entityData.define(CURRENT_ANIMATION, "idle");
   }

   public static AttributeSupplier.Builder setAttributes() {
      return Monster.createMobAttributes().add(Attributes.FOLLOW_RANGE, 20.0D).add(Attributes.MAX_HEALTH, (double)ModEntityHealthConfig.dwemerCenturionEntityHealth).add(Attributes.MOVEMENT_SPEED, 0.3D).add(Attributes.ARMOR, (double)ModEntityArmorConfig.dwemerCenturionEntityArmor).add(Attributes.ATTACK_DAMAGE, (double)ModEntityDamageConfig.dwemerCenturionEntityMeleeDamage).add(Attributes.KNOCKBACK_RESISTANCE, (double)0.8F).add(Attributes.ATTACK_KNOCKBACK, 0.25D);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(1, new FloatGoal(this));
      this.goalSelector.addGoal(2, new DwarvenCenturionShootingGoal(this, ModEntityDamageConfig.dwemerCenturionEntitySteamDamage));
      this.goalSelector.addGoal(3, new DwarvenCenturionMeleeAttackGoal(this, 1.0D, 2));
      this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, (double)0.85F, 1.0F));
      this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new CustomRevengeGoal(this, DwemerEntity.class));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Villager.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Raider.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Zombie.class, true));
   }

   public void die(DamageSource source) {
      super.die(source);
      int xpToDrop = 60 + this.random.nextInt(30);
      if (!this.level().isClientSide) {
         while(xpToDrop > 0) {
            int xpAmount = ExperienceOrb.getExperienceValue(xpToDrop);
            xpToDrop -= xpAmount;
            this.level().addFreshEntity(new ExperienceOrb(this.level(), this.getX(), this.getY(), this.getZ(), xpAmount));
         }
      }

   }

   private <E extends GeoAnimatable> PlayState predicate(AnimationState<E> event) {
      if (event.isMoving() && !this.isSwinging() && !this.isShooting()) {
         event.getController().setAnimation(RawAnimation.begin().then("walk", LoopType.LOOP));
         return PlayState.CONTINUE;
      } else if (!event.isMoving() && !this.isSwinging() && !this.isShooting()) {
         event.getController().setAnimation(RawAnimation.begin().then("idle", LoopType.LOOP));
         return PlayState.CONTINUE;
      } else {
         return PlayState.CONTINUE;
      }
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{new AnimationController(this, "controller", 4, this::predicate)});
      controllers.add(new AnimationController[]{(new AnimationController(this, "attacking", 4, (state) -> PlayState.CONTINUE)).triggerableAnim("shooting", RawAnimation.begin().then("shooting", LoopType.PLAY_ONCE)).triggerableAnim("attack1", RawAnimation.begin().then("attack1", LoopType.PLAY_ONCE)).triggerableAnim("attack2", RawAnimation.begin().then("attack2", LoopType.PLAY_ONCE)).triggerableAnim("attack_dual", RawAnimation.begin().then("attack_dual", LoopType.PLAY_ONCE)).triggerableAnim("attack_double", RawAnimation.begin().then("attack_double", LoopType.PLAY_ONCE))});
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.factory;
   }

   protected PathNavigation createNavigation(Level world) {
      return new GroundPathNavigation(this, world) {
         protected PathFinder createPathFinder(int range) {
            this.nodeEvaluator = new LargeEntityPathNodeMaker();
            this.nodeEvaluator.setCanPassDoors(true);
            return new PathFinder(this.nodeEvaluator, range);
         }
      };
   }

   public float maxUpStep() {
      return 1.1F;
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
      if (this.last_step == 0.0D) {
         this.playSound(ModSounds.DWARVEN_CENTURION_WALK, 0.15F, 1.0F);
         this.last_step = (double)this.tickCount;
      }

      if (this.last_step + 12.0D <= (double)this.tickCount) {
         this.playSound(ModSounds.DWARVEN_CENTURION_WALK, 0.15F, 1.0F);
         this.last_step = (double)this.tickCount;
      }

   }

   public int getAmbientSoundInterval() {
      return 360;
   }

   protected SoundEvent getAmbientSound() {
      return ModSounds.DWARVEN_CENTURION_AMBIENT_1;
   }

   public void playAmbientSound() {
      SoundEvent soundEvent = this.getAmbientSound();
      if (soundEvent != null) {
         this.playSound(soundEvent, 0.35F, 1.0F);
      }

   }

   protected SoundEvent getDeathSound() {
      return ModSounds.DWARVEN_CENTURION_DEATH_1;
   }

   protected void playHurtSound(DamageSource source) {
      SoundEvent hurtSound = this.getHurtSound(source);
      if (hurtSound != null) {
         this.playSound(hurtSound, 0.45F, 1.0F);
      }

   }

   protected SoundEvent getHurtSound(DamageSource source) {
      this.rand = Math.random();
      return this.rand < 0.5D ? ModSounds.DWARVEN_CENTURION_INJURED_1 : ModSounds.DWARVEN_CENTURION_INJURED_2;
   }

   protected BodyRotationControl createBodyControl() {
      return new BodyRotationControl(this) {
         private static final float BODY_TURN_SPEED = 8.0F;
         private static final float HEAD_TURN_SPEED = 12.0F;

         public void clientTick() {
            if (DwemerCenturionEntity.this.isSwinging()) {
               float desired = DwemerCenturionEntity.this.getYRot();
               float newBody = Mth.approachDegrees(DwemerCenturionEntity.this.yBodyRot, desired, 8.0F);
               float newHead = Mth.approachDegrees(DwemerCenturionEntity.this.yHeadRot, desired, 12.0F);
               DwemerCenturionEntity.this.setYBodyRot(newBody);
               DwemerCenturionEntity.this.setYHeadRot(newHead);
            } else {
               super.clientTick();
            }
         }
      };
   }
}
