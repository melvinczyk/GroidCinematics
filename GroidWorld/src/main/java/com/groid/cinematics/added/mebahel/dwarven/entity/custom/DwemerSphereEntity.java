package com.groid.cinematics.added.mebahel.dwarven.entity.custom;

import com.groid.cinematics.added.mebahel.dwarven.config.ModEntityArmorConfig;
import com.groid.cinematics.added.mebahel.dwarven.config.ModEntityDamageConfig;
import com.groid.cinematics.added.mebahel.dwarven.config.ModEntityHealthConfig;
import com.groid.cinematics.added.mebahel.dwarven.entity.ai.CustomRevengeGoal;
import com.groid.cinematics.added.mebahel.dwarven.entity.ai.dwarven_sphere.DwemerSphereMeleeAttackGoal;
import com.groid.cinematics.added.mebahel.dwarven.entity.ai.dwarven_sphere.DwemerSphereShootingGoal;
import com.groid.cinematics.added.mebahel.dwarven.entity.ai.summon.FollowOwnerGoal;
import com.groid.cinematics.added.mebahel.dwarven.entity.ai.summon.OwnerHurtByTargetGoal;
import com.groid.cinematics.added.mebahel.dwarven.entity.ai.summon.OwnerHurtTargetGoal;
import com.groid.cinematics.added.mebahel.dwarven.sound.ModSounds;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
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

public class DwemerSphereEntity extends DwemerEntity implements GeoEntity {
   public static final EntityDataAccessor<Boolean> RANGED_MODE = SynchedEntityData.defineId(DwemerSphereEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> SHOOTING = SynchedEntityData.defineId(DwemerSphereEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> SWINGING = SynchedEntityData.defineId(DwemerSphereEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Float> COOLDOWN = SynchedEntityData.defineId(DwemerSphereEntity.class, EntityDataSerializers.FLOAT);
   public static final EntityDataAccessor<String> ATTACK_NAME = SynchedEntityData.defineId(DwemerSphereEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<Boolean> IS_MINING = SynchedEntityData.defineId(DwemerSphereEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Integer> MINING_COOLDOWN = SynchedEntityData.defineId(DwemerSphereEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<String> CURRENT_ANIMATION = SynchedEntityData.defineId(DwemerSphereEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<Boolean> IN_COMBAT = SynchedEntityData.defineId(DwemerSphereEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> IS_TRANSFORMING = SynchedEntityData.defineId(DwemerSphereEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Integer> ATTACK_BOW_SEQ = SynchedEntityData.defineId(DwemerSphereEntity.class, EntityDataSerializers.INT);
   private final AnimatableInstanceCache factory = new SingletonAnimatableInstanceCache(this);
   private boolean wasInCombat = false;
   private static final int TRANSFORM_LOCK_TICKS = 30;
   private int transformLockTicks = 0;
   private int lastAttackBowSeqSeen = 0;
   private static final EntityDataAccessor<Integer> DATA_ID_TYPE_VARIANT = SynchedEntityData.defineId(DwemerSphereEntity.class, EntityDataSerializers.INT);

   public DwemerSphereEntity(EntityType<? extends DwemerEntity> entityType, Level world) {
      super(entityType, world);
      this.ambientSoundTime = -this.getAmbientSoundInterval();
   }

   public boolean isRangedMode() {
      return this.entityData.get(RANGED_MODE);
   }

   public void setRangedMode(boolean ranged) {
      this.entityData.set(RANGED_MODE, ranged);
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

   public void setShooting(boolean shooting) {
      this.entityData.set(SHOOTING, shooting);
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

   public boolean isInCombat() {
      return this.entityData.get(IN_COMBAT);
   }

   public void setInCombat(boolean v) {
      this.entityData.set(IN_COMBAT, v);
   }

   public boolean isTransforming() {
      return this.entityData.get(IS_TRANSFORMING);
   }

   private void setTransforming(boolean v) {
      this.entityData.set(IS_TRANSFORMING, v);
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

   public void bumpAttackBowSeq() {
      if (!this.level().isClientSide) {
         this.entityData.set(ATTACK_BOW_SEQ, this.entityData.get(ATTACK_BOW_SEQ) + 1);
      }
   }

   public void rollModeSwitchAfterAttack() {
      if (!this.level().isClientSide) {
         if (this.random.nextInt(3) == 0) {
            this.setRangedMode(!this.isRangedMode());
         }

      }
   }

   private boolean isMovingHorizontally() {
      Vec3 v = this.getDeltaMovement();
      return v.x * v.x + v.z * v.z > 4.0E-4D;
   }

   private boolean computeCombatServer() {
      if (this.isAggressive()) {
         return true;
      } else {
         LivingEntity t = this.getTarget();
         if (t != null && t.isAlive()) {
            if (t instanceof Player) {
               Player p = (Player)t;
               if (p.isCreative() || p.isSpectator()) {
                  return false;
               }
            }

            return true;
         } else {
            return false;
         }
      }
   }

   private void startTransformLock(boolean opening) {
      this.transformLockTicks = 30;
      this.setTransforming(true);
      this.setShooting(false);
      this.setSwinging(false);
      this.setAggressive(false);
      this.getNavigation().stop();
      this.getMoveControl().strafe(0.0F, 0.0F);
      this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
      this.hasImpulse = true;
      this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), opening ? ModSounds.DWARVEN_SPHERE_OPEN : ModSounds.DWARVEN_SPHERE_CLOSE, this.getSoundSource(), 0.8F + this.getRandom().nextFloat() * 0.2F, 0.9F + this.getRandom().nextFloat() * 0.2F);
   }

   private void tickTransformLockServer() {
      if (this.transformLockTicks > 0) {
         --this.transformLockTicks;
         if (this.transformLockTicks <= 0) {
            this.transformLockTicks = 0;
            this.setTransforming(false);
         } else {
            this.setShooting(false);
            this.setSwinging(false);
            this.setAggressive(false);
            this.getNavigation().stop();
            this.getMoveControl().strafe(0.0F, 0.0F);
            this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
            this.hasImpulse = true;
         }
      }
   }

   public void tick() {
      super.tick();
      if (this.shouldDespawnInPeaceful()) {
         this.remove(RemovalReason.DISCARDED);
      }

      if (!this.level().isClientSide) {
         this.tickTransformLockServer();
         boolean nowCombat = this.computeCombatServer();
         this.setInCombat(nowCombat);
         if (nowCombat && !this.wasInCombat) {
            this.triggerAnim("attacking", "transform");
            this.startTransformLock(true);
            this.wasInCombat = true;
         } else if (!nowCombat && this.wasInCombat) {
            this.triggerAnim("attacking", "transform_backward");
            this.startTransformLock(false);
            this.wasInCombat = false;
         }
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
      this.entityData.define(IN_COMBAT, false);
      this.entityData.define(RANGED_MODE, false);
      this.entityData.define(IS_TRANSFORMING, false);
      this.entityData.define(ATTACK_BOW_SEQ, 0);
   }

   public static AttributeSupplier.Builder setAttributes() {
      return Monster.createMobAttributes().add(Attributes.FOLLOW_RANGE, 20.0D).add(Attributes.MAX_HEALTH, (double)ModEntityHealthConfig.dwemerSphereEntityHealth).add(Attributes.MOVEMENT_SPEED, 0.3D).add(Attributes.ARMOR, (double)ModEntityArmorConfig.dwemerSphereEntityArmor).add(Attributes.ATTACK_DAMAGE, (double)ModEntityDamageConfig.dwemerSphereEntityMeleeDamage).add(Attributes.KNOCKBACK_RESISTANCE, (double)0.6F).add(Attributes.ATTACK_KNOCKBACK, (double)0.15F);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(1, new FloatGoal(this));
      this.goalSelector.addGoal(2, new DwemerSphereShootingGoal(this));
      this.goalSelector.addGoal(3, new DwemerSphereMeleeAttackGoal(this, 1.0D, 1, 2.0D));
      this.goalSelector.addGoal(0, new FollowOwnerGoal(this, 1.0D, 7.0F, 5.0F, 20.0F));
      this.goalSelector.addGoal(5, new DwemerEntity.ConditionalGoal(new WaterAvoidingRandomStrollGoal(this, 1.0D, 1.0F), this::isWild));
      this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
      this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
      this.targetSelector.addGoal(3, new CustomRevengeGoal(this, DwemerEntity.class));
      this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Player.class, true, (player) -> this.shouldTargetPlayers() && !this.isOwner(player)));
      this.targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(this, Villager.class, true, (target) -> this.shouldTargetOverworldTargets() && !this.isAlliedTo(target)));
      this.targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(this, IronGolem.class, true, (target) -> this.shouldTargetOverworldTargets() && !this.isAlliedTo(target)));
      this.targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(this, Raider.class, true, (target) -> this.shouldTargetOverworldTargets() && !this.isAlliedTo(target)));
      this.targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(this, Zombie.class, true, (target) -> this.shouldTargetOverworldTargets() && !this.isAlliedTo(target)));
      this.targetSelector.addGoal(6, new NearestAttackableTargetGoal<>(this, Monster.class, true, (target) -> this.isOwnedByPlayer() && !(target instanceof Creeper) && !(target instanceof EnderMan) && !(target instanceof Endermite) && !this.isAlliedTo(target)));
   }

   private <E extends GeoAnimatable> PlayState predicate(AnimationState<E> event) {
      AnimationController<?> controller = event.getController();
      if (!this.getHasSpawned()) {
         return PlayState.STOP;
      } else if (this.isTransforming()) {
         return PlayState.CONTINUE;
      } else {
         int seq = this.entityData.get(ATTACK_BOW_SEQ);
         if (seq != this.lastAttackBowSeqSeen) {
            this.lastAttackBowSeqSeen = seq;
            controller.forceAnimationReset();
            controller.setAnimation(RawAnimation.begin().then("attack_bow", LoopType.PLAY_ONCE));
            this.setCurrentAnimation("attack_bow");
            return PlayState.CONTINUE;
         } else if (this.isShooting()) {
            return PlayState.CONTINUE;
         } else {
            boolean inCombat = this.isInCombat();
            boolean moving = event.isMoving() && this.isMovingHorizontally();
            if (!this.isSwinging()) {
               if (inCombat) {
                  if (moving) {
                     controller.setAnimation(RawAnimation.begin().then("move_forward", LoopType.LOOP));
                     this.setCurrentAnimation("move_forward");
                  } else {
                     controller.setAnimation(RawAnimation.begin().then("idle_combat", LoopType.LOOP));
                     this.setCurrentAnimation("idle_combat");
                  }
               } else if (moving) {
                  controller.setAnimation(RawAnimation.begin().then("sm_move_forward", LoopType.LOOP));
                  this.setCurrentAnimation("sm_move_forward");
               } else {
                  controller.setAnimation(RawAnimation.begin().then("sphere_mode_idle", LoopType.LOOP));
                  this.setCurrentAnimation("sphere_mode_idle");
               }
            }

            return PlayState.CONTINUE;
         }
      }
   }

   private <E extends GeoAnimatable> PlayState spawnPredicate(AnimationState<E> event) {
      if (!this.getHasSpawned()) {
         event.getController().setAnimation(RawAnimation.begin().then("summon", LoopType.PLAY_ONCE));
         return PlayState.CONTINUE;
      } else {
         return PlayState.STOP;
      }
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{new AnimationController(this, "spawning", 0, this::spawnPredicate)});
      controllers.add(new AnimationController[]{(new AnimationController(this, "attacking", 4, this::predicate)).triggerableAnim("transform", RawAnimation.begin().then("transform", LoopType.PLAY_ONCE)).triggerableAnim("transform_backward", RawAnimation.begin().then("transform_backward", LoopType.PLAY_ONCE)).triggerableAnim("attack_bow", RawAnimation.begin().then("attack_bow", LoopType.PLAY_ONCE)).triggerableAnim("attack1", RawAnimation.begin().then("attack1", LoopType.PLAY_ONCE)).triggerableAnim("attack2", RawAnimation.begin().then("attack2", LoopType.PLAY_ONCE)).triggerableAnim("attack_double", RawAnimation.begin().then("attack_double", LoopType.PLAY_ONCE))});
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.factory;
   }

   protected SoundEvent getHurtSound(DamageSource source) {
      return this.getRandom().nextBoolean() ? ModSounds.DWARVEN_SPHERE_INJURED_1 : ModSounds.DWARVEN_SPHERE_INJURED_2;
   }

   protected SoundEvent getDeathSound() {
      return this.getRandom().nextBoolean() ? ModSounds.DWARVEN_SPHERE_DEATH_1 : ModSounds.DWARVEN_SPHERE_DEATH_2;
   }

   protected void playHurtSound(DamageSource source) {
      SoundEvent hurtSound = this.getHurtSound(source);
      if (hurtSound != null) {
         this.playSound(hurtSound, 0.45F, 0.8F + this.getRandom().nextFloat() * 0.2F);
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
      return ModSounds.DWARVEN_SPHERE_AMBIENT_1;
   }

   public void playAmbientSound() {
      SoundEvent soundEvent = this.getAmbientSound();
      if (soundEvent != null) {
         this.playSound(soundEvent, 0.35F, 0.8F + this.getRandom().nextFloat() * 0.2F);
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
      SpawnGroupData data = super.finalizeSpawn(world, difficulty, spawnReason, entityData, entityNbt);
      if (!world.isClientSide()) {
         this.setRangedMode(this.random.nextBoolean());
      }

      return data;
   }

   private int getTypeVariant() {
      return this.entityData.get(DATA_ID_TYPE_VARIANT);
   }

   protected void playStepSound(BlockPos pos, BlockState state) {
   }

   protected BodyRotationControl createBodyControl() {
      return new BodyRotationControl(this) {
         private static final float BODY_TURN_SPEED = 8.0F;
         private static final float HEAD_TURN_SPEED = 12.0F;

         public void clientTick() {
            if (DwemerSphereEntity.this.isSwinging()) {
               float desired = DwemerSphereEntity.this.getYRot();
               float newBody = Mth.approachDegrees(DwemerSphereEntity.this.yBodyRot, desired, 8.0F);
               float newHead = Mth.approachDegrees(DwemerSphereEntity.this.yHeadRot, desired, 12.0F);
               DwemerSphereEntity.this.setYBodyRot(newBody);
               DwemerSphereEntity.this.setYHeadRot(newHead);
            } else {
               super.clientTick();
            }
         }
      };
   }
}
