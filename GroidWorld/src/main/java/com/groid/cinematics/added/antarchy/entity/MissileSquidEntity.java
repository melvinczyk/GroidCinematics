package com.groid.cinematics.added.antarchy.entity;

import com.groid.cinematics.added.antarchy.config.AntarchySettings;
import com.groid.cinematics.added.antarchy.AntarchySoundEvents;
import com.groid.cinematics.added.antarchy.entity.kraken.KrakenEntity;
import com.groid.cinematics.added.antarchy.glimmerecho.GlimmerEcho;
import com.groid.cinematics.added.antarchy.glimmerecho.GlimmerEchoes;
import com.groid.cinematics.added.antarchy.lib.gravity.GravityApi;
import com.groid.cinematics.added.antarchy.lib.gravity.GravityDirection;
import com.groid.cinematics.added.antarchy.lib.gravity.GravityRotationUtil;
import com.groid.cinematics.added.antarchy.lib.gravity.GravityTransition;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class MissileSquidEntity extends Monster implements GeoEntity, GlimmerEcho {
   private static final EntityDataAccessor<Integer> ANIMATION_STATE = SynchedEntityData.defineId(MissileSquidEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> CAN_FLY = SynchedEntityData.defineId(MissileSquidEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> GLIMMER_ECHO = SynchedEntityData.defineId(MissileSquidEntity.class, EntityDataSerializers.BOOLEAN);
   private static final String GLIMMER_ECHO_OWNER_KEY = "GlimmerEchoOwner";
   private static final int BASE_XP_REWARD = 6;
   private static final String BITE_COOLDOWN_KEY = "BiteCooldown";
   private static final String CAN_FLY_KEY = "CanFly";
   private static final String LAUNCHED_FROM_SQUIDZOOKA_KEY = "LaunchedFromSquidzooka";
   private static final String LAUNCH_OWNER_KEY = "LaunchOwner";
   private static final String ARMED_AFTER_LANDING_KEY = "ArmedAfterLanding";
   private static final String ACTION_ANIM_TICKS_KEY = "ActionAnimTicks";
   private static final String SPAWNED_BY_KRAKEN_KEY = "SpawnedByKraken";
   private static final String KRAKEN_OWNER_KEY = "KrakenOwner";
   private static final int KRAKEN_OWNER_GRACE_TICKS = 200;
   private static final double AGGRO_SPEED = 0.5D;
   private static final double PATROL_SPEED = 0.28D;
   private static final double ATTACH_RANGE_SQR = 2.25D;
   private static final int LATCH_DAMAGE_INTERVAL = 15;
   private static final float LATCH_DAMAGE = 2.0F;
   private static final int ANIM_IDLE = 0;
   private static final int ANIM_SWIM = 1;
   private static final int ANIM_ATTACK = 2;
   private static final int ATTACK_ANIM_TICKS = 10;
   private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");
   private static final RawAnimation SWIM_ANIM = RawAnimation.begin().thenLoop("swim");
   private static final RawAnimation ATTACK_ANIM = RawAnimation.begin().thenPlay("attack");
   private static final int PATROL_SEARCH_RETRY_TICKS = 10;
   private @Nullable Vec3 patrolTarget;
   private int patrolRetargetTicks;
   private boolean patrolSearchFailed;
   private int strafeRetargetTicks;
   private int biteCooldown;
   private int actionAnimationTicks;
   private float orbitDirection = 1.0F;
   private int attachedTargetId = -1;
   private boolean launchedFromSquidzooka;
   private boolean armedAfterLanding;
   private boolean spawnedByKraken;
   private @Nullable UUID launchOwnerUuid;
   private @Nullable UUID glimmerEchoOwner;
   private @Nullable UUID krakenOwner;
   private int krakenOwnerMissingTicks;
   private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);

   public MissileSquidEntity(EntityType<? extends Monster> entityType, Level level) {
      super(entityType, level);
      this.moveControl = new SmoothSwimmingMoveControl(this, 80, 8, 0.06F, 0.12F, true);
      this.xpReward = 6;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, AntarchySettings.missileSquidHealth()).add(Attributes.ATTACK_DAMAGE, AntarchySettings.missileSquidAttackDamage()).add(Attributes.MOVEMENT_SPEED, AntarchySettings.missileSquidMovementSpeed()).add(Attributes.FLYING_SPEED, AntarchySettings.missileSquidFlyingSpeed()).add(Attributes.FOLLOW_RANGE, 20.0D).add(Attributes.KNOCKBACK_RESISTANCE, AntarchySettings.missileSquidKnockbackResistance());
   }

   public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnReason, SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
      ConfiguredMobSpawnUtil.applyConfiguredHealth(this, AntarchySettings.missileSquidHealth());
      return super.finalizeSpawn(level, difficulty, spawnReason, spawnData, dataTag);
   }

   public static boolean canSpawn(EntityType<MissileSquidEntity> entityType, ServerLevelAccessor level, MobSpawnType spawnReason, BlockPos pos, RandomSource random) {
      return level.getDifficulty() != Difficulty.PEACEFUL && pos.getY() <= level.getSeaLevel() - 10 && level.getFluidState(pos).is(FluidTags.WATER) && level.getFluidState(pos.above()).is(FluidTags.WATER);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(ANIMATION_STATE, 0);
      this.entityData.define(CAN_FLY, false);
      this.entityData.define(GLIMMER_ECHO, false);
   }

   public boolean isGlimmerEcho() {
      return this.entityData.get(GLIMMER_ECHO);
   }

   public void setGlimmerEcho(boolean glimmerEcho) {
      this.entityData.set(GLIMMER_ECHO, glimmerEcho);
      this.xpReward = glimmerEcho ? 0 : 6;
   }

   public void setGlimmerEchoOwner(@Nullable UUID owner) {
      this.glimmerEchoOwner = owner;
   }

   public void setKrakenOwner(@Nullable UUID owner) {
      this.krakenOwner = owner;
   }

   public boolean isOwnedByKraken(UUID owner) {
      return owner.equals(this.krakenOwner);
   }

   private boolean tickKrakenOwner() {
      if (this.krakenOwner != null && this.tickCount % 20 == 0) {
         Level owner$t = this.level();
         if (owner$t instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)owner$t;
            Entity owner = serverLevel.getEntity(this.krakenOwner);
            if (owner != null && owner.isAlive()) {
               this.krakenOwnerMissingTicks = 0;
               return false;
            }

            if (owner == null) {
               this.krakenOwnerMissingTicks += 20;
               if (this.krakenOwnerMissingTicks < 200) {
                  return false;
               }
            }

            serverLevel.sendParticles(ParticleTypes.SQUID_INK, this.getX(), this.getY() + (double)this.getBbHeight() * 0.5D, this.getZ(), 10, 0.3D, 0.3D, 0.3D, 0.02D);
            this.discard();
            return true;
         }
      }

      return false;
   }

   private int glimmerCooldown(int ticks) {
      return !this.isGlimmerEcho() ? ticks : Math.max(1, (int)Math.round((double)ticks * AntarchySettings.glimmerKrakenCooldownMultiplier()));
   }

   protected Component getTypeName() {
      return (Component)(this.isGlimmerEcho() ? Component.translatable("entity.antarchy.missile_squid.glimmer") : super.getTypeName());
   }

   protected ResourceLocation getDefaultLootTable() {
      return this.isGlimmerEcho() ? BuiltInLootTables.EMPTY : super.getDefaultLootTable();
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10.0F));
      this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
      HurtByTargetGoal hurtByTargetGoal = new HurtByTargetGoal(this, new Class[0]);
      hurtByTargetGoal.setAlertOthers(new Class[]{MissileSquidEntity.class});
      this.targetSelector.addGoal(1, hurtByTargetGoal);
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{(new AnimationController(this, "main_controller", 0, this::mainAnimController)).triggerableAnim("attack", ATTACK_ANIM)});
   }

   private PlayState mainAnimController(AnimationState<MissileSquidEntity> state) {
      PlayState var10000;
      switch (this.getAnimationState()) {
         case 1:
            var10000 = state.setAndContinue(SWIM_ANIM);
            break;
         case 2:
            var10000 = state.setAndContinue(ATTACK_ANIM);
            break;
         default:
            var10000 = state.setAndContinue(IDLE_ANIM);
      }

      return var10000;
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.geoCache;
   }

   protected PathNavigation createNavigation(Level level) {
      FlyingPathNavigation navigation = new FlyingPathNavigation(this, level);
      navigation.setCanOpenDoors(false);
      navigation.setCanFloat(true);
      navigation.setCanPassDoors(true);
      return navigation;
   }

   public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
      super.onSyncedDataUpdated(key);
      if (CAN_FLY.equals(key)) {
         this.moveControl = (MoveControl)(this.canFly() ? new FlyingMoveControl(this, 20, true) : new SmoothSwimmingMoveControl(this, 80, 8, 0.06F, 0.12F, true));
      }

   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide && this.isGlimmerEcho()) {
         GlimmerEchoes.tickAmbient(this, 8, 2);
         if (GlimmerEchoes.tickOwnedSummon(this, this.glimmerEchoOwner)) {
            return;
         }
      }

      if (this.level().isClientSide || !this.tickKrakenOwner()) {
         if (!this.isDeadOrDying()) {
            LivingEntity attachedTarget = this.getAttachedTarget();
            this.setNoGravity(attachedTarget != null || !this.launchedFromSquidzooka && (this.isInWater() || this.canFly()));
            if (attachedTarget != null) {
               if (!this.level().isClientSide) {
                  this.tickAnimationTimers();
                  this.tickAttachedTarget(attachedTarget);
                  this.updateAnimationState();
               } else {
                  this.positionOnAttachedTarget(attachedTarget);
                  this.updateAttachedRotation(attachedTarget);
               }

            } else if (this.launchedFromSquidzooka) {
               if (!this.level().isClientSide) {
                  this.tickAnimationTimers();
               }

               this.tickLaunchedSquid();
               this.updateSwimRotation();
               if (!this.level().isClientSide) {
                  this.updateAnimationState();
               }

            } else if (this.level().isClientSide) {
               this.tickClientParticles();
               this.updateSwimRotation();
            } else {
               this.tickAnimationTimers();
               if (this.biteCooldown > 0) {
                  --this.biteCooldown;
               }

               LivingEntity target = this.getTarget();
               if ((target == null || !target.isAlive() || !this.canTargetEntity(target)) && this.tickCount % 10 == 0) {
                  LivingEntity nearbyTarget = this.findNearestAttackTarget();
                  if (nearbyTarget != null) {
                     this.setTarget(nearbyTarget);
                     target = nearbyTarget;
                  } else {
                     this.setTarget((LivingEntity)null);
                     target = null;
                  }
               }

               if (target != null && target.isAlive()) {
                  this.tickAggroMovement(target);
               } else {
                  this.tickPatrolMovement();
               }

               this.updateSwimRotation();
               this.updateAnimationState();
            }
         }
      }
   }

   public void baseTick() {
      int airSupply = this.getAirSupply();
      super.baseTick();
      this.handleWaterAnimalAirSupply(airSupply);
   }

   public void travel(Vec3 travelVector) {
      if (this.getAttachedTarget() != null) {
         this.setDeltaMovement(Vec3.ZERO);
      } else if (!this.launchedFromSquidzooka) {
         if (this.isEffectiveAi() && (this.isInWater() || this.canFly())) {
            this.moveRelative(this.getSpeed(), travelVector);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(this.isInWater() ? 0.92D : 0.91D));
         } else {
            super.travel(travelVector);
         }
      }
   }

   public boolean doHurtTarget(Entity target) {
      if (target instanceof LivingEntity livingTarget) {
         if (this.attachToTarget(livingTarget)) {
            return true;
         }
      }

      return false;
   }

   protected SoundEvent getAmbientSound() {
      return (SoundEvent)AntarchySoundEvents.MISSILE_SQUID_AMBIENT.get();
   }

   protected SoundEvent getHurtSound(DamageSource damageSource) {
      return (SoundEvent)AntarchySoundEvents.MISSILE_SQUID_HURT.get();
   }

   protected SoundEvent getDeathSound() {
      return (SoundEvent)AntarchySoundEvents.MISSILE_SQUID_DEATH.get();
   }

   protected float getSoundVolume() {
      return 0.8F;
   }

   protected boolean shouldDespawnInPeaceful() {
      return true;
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("BiteCooldown", this.biteCooldown);
      tag.putBoolean("CanFly", this.canFly());
      tag.putBoolean("LaunchedFromSquidzooka", this.launchedFromSquidzooka);
      tag.putBoolean("ArmedAfterLanding", this.armedAfterLanding);
      tag.putInt("ActionAnimTicks", this.actionAnimationTicks);
      tag.putBoolean("SpawnedByKraken", this.spawnedByKraken);
      if (this.launchOwnerUuid != null) {
         tag.putUUID("LaunchOwner", this.launchOwnerUuid);
      }

      tag.putBoolean("GlimmerEcho", this.isGlimmerEcho());
      if (this.glimmerEchoOwner != null) {
         tag.putUUID("GlimmerEchoOwner", this.glimmerEchoOwner);
      }

      if (this.krakenOwner != null) {
         tag.putUUID("KrakenOwner", this.krakenOwner);
      }

   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.biteCooldown = tag.getInt("BiteCooldown");
      this.setCanFly(tag.getBoolean("CanFly"));
      this.launchedFromSquidzooka = tag.getBoolean("LaunchedFromSquidzooka");
      this.armedAfterLanding = tag.getBoolean("ArmedAfterLanding");
      this.actionAnimationTicks = Math.max(0, tag.getInt("ActionAnimTicks"));
      this.spawnedByKraken = tag.getBoolean("SpawnedByKraken");
      this.launchOwnerUuid = tag.hasUUID("LaunchOwner") ? tag.getUUID("LaunchOwner") : null;
      this.setGlimmerEcho(tag.getBoolean("GlimmerEcho"));
      this.glimmerEchoOwner = tag.hasUUID("GlimmerEchoOwner") ? tag.getUUID("GlimmerEchoOwner") : null;
      this.krakenOwner = tag.hasUUID("KrakenOwner") ? tag.getUUID("KrakenOwner") : null;
      this.updateAnimationState();
   }

   public boolean isSpawnedByKraken() {
      return this.spawnedByKraken;
   }

   public void setSpawnedByKraken(boolean spawnedByKraken) {
      this.spawnedByKraken = spawnedByKraken;
   }

   private void tickAggroMovement(LivingEntity target) {
      this.patrolTarget = null;
      this.getLookControl().setLookAt(target, 30.0F, 30.0F);
      if (!this.isInWater() && !this.canFly()) {
         this.tickGroundAggroMovement(target);
      } else {
         if (this.strafeRetargetTicks-- <= 0) {
            this.strafeRetargetTicks = 6 + this.random.nextInt(8);
            if (this.random.nextFloat() < 0.35F) {
               this.orbitDirection *= -1.0F;
            }
         }

         Vec3 attackPoint = this.createAttachApproachPoint(target);
         this.getMoveControl().setWantedPosition(attackPoint.x, attackPoint.y, attackPoint.z, 0.5D);
         if (this.biteCooldown <= 0 && this.distanceToSqr(attackPoint) <= 2.25D && this.hasLineOfSight(target)) {
            this.doHurtTarget(target);
         }

      }
   }

   private void tickPatrolMovement() {
      this.strafeRetargetTicks = 0;
      if (this.patrolRetargetTicks-- <= 0 || this.patrolTarget == null || !this.patrolSearchFailed && this.position().distanceToSqr(this.patrolTarget) < 3.0D) {
         this.patrolTarget = this.findPatrolTarget();
         this.patrolRetargetTicks = this.patrolSearchFailed ? 10 : 24 + this.random.nextInt(18);
      }

      if (this.patrolTarget != null) {
         this.getMoveControl().setWantedPosition(this.patrolTarget.x, this.patrolTarget.y, this.patrolTarget.z, 0.28D);
      }

   }

   private Vec3 createAttachApproachPoint(LivingEntity target) {
      return target.position().add(0.0D, (double)target.getBbHeight() * 0.6D, 0.0D);
   }

   private Vec3 findPatrolTarget() {
      BlockPos origin = this.blockPosition();
      int attempt = 0;

      BlockPos candidate;
      while(true) {
         if (attempt >= 16) {
            this.patrolSearchFailed = true;
            return this.position();
         }

         candidate = origin.offset(this.random.nextInt(17) - 8, this.random.nextInt(7) - 3, this.random.nextInt(17) - 8);
         if (this.canFly()) {
            boolean candidateOpen = this.level().isEmptyBlock(candidate) || this.level().getFluidState(candidate).is(FluidTags.WATER);
            boolean aboveOpen = this.level().isEmptyBlock(candidate.above()) || this.level().getFluidState(candidate.above()).is(FluidTags.WATER);
            if (candidateOpen && aboveOpen) {
               break;
            }
         } else if (this.level().getFluidState(candidate).is(FluidTags.WATER) && this.level().getFluidState(candidate.above()).is(FluidTags.WATER)) {
            break;
         }

         ++attempt;
      }

      this.patrolSearchFailed = false;
      return Vec3.atCenterOf(candidate);
   }

   public void launchFromSquidzooka(LivingEntity owner, float velocity) {
      Vec3 direction = Vec3.directionFromRotation(new Vec2(owner.getXRot(), owner.getYRot()));
      this.launchAsProjectile(owner, direction.scale((double)velocity).add(owner.getDeltaMovement()));
   }

   public void launchAsProjectile(@Nullable LivingEntity owner, Vec3 velocity) {
      this.attachedTargetId = -1;
      this.launchedFromSquidzooka = true;
      this.armedAfterLanding = false;
      this.launchOwnerUuid = owner != null ? owner.getUUID() : null;
      this.setTarget((LivingEntity)null);
      this.setNoGravity(false);
      if (owner != null && GravityApi.isGravityInverted(owner)) {
         GravityApi.setAirborneGravityDirection(this, GravityApi.getGravityDirection(owner), true, GravityTransition.INSTANT);
      }

      this.setDeltaMovement(velocity);
      this.hasImpulse = true;
      this.updateAnimationState();
   }

   private void tickLaunchedSquid() {
      if (!this.level().isClientSide) {
         Vec3 start = this.position();
         Vec3 velocity = this.getDeltaMovement();
         Vec3 end = start.add(velocity);
         EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(this.level(), this, start, end, this.getBoundingBox().expandTowards(velocity).inflate(0.35D), this::canLaunchHit);
         if (entityHit != null) {
            Vec3 location = entityHit.getLocation();
            this.moveTo(location.x, location.y, location.z, this.getYRot(), this.getXRot());
            Entity var7 = entityHit.getEntity();
            if (var7 instanceof LivingEntity) {
               LivingEntity livingEntity = (LivingEntity)var7;
               this.attachToTarget(livingEntity);
            } else {
               this.armAfterLanding((LivingEntity)null);
            }

         } else {
            this.move(MoverType.SELF, velocity);
            Vec3 movedVelocity = this.getDeltaMovement();
            if (!this.isNoGravity()) {
               movedVelocity = movedVelocity.add(this.toWorld(0.0D, -0.08D, 0.0D));
            }

            this.setDeltaMovement(movedVelocity.scale(this.isInWater() ? 0.9D : 0.98D));
            this.hasImpulse = true;
            if (this.onGround() || this.horizontalCollision || this.verticalCollision) {
               this.armAfterLanding(this.findLandingTarget());
            }

         }
      }
   }

   private boolean canLaunchHit(Entity entity) {
      if (entity instanceof LivingEntity livingEntity) {
         if (entity != this) {
            return this.canTargetEntity(livingEntity) && entity.isPickable();
         }
      }

      return false;
   }

   private @Nullable LivingEntity findLandingTarget() {
      List<LivingEntity> nearbyTargets = this.level().getEntitiesOfClass(LivingEntity.class, (new AABB(this.blockPosition())).inflate(2.5D), this::canLaunchHit);
      return nearbyTargets.isEmpty() ? null : (LivingEntity)nearbyTargets.get(0);
   }

   private void armAfterLanding(@Nullable LivingEntity target) {
      this.attachedTargetId = -1;
      this.launchedFromSquidzooka = false;
      this.armedAfterLanding = true;
      this.fallDistance = 0.0F;
      if (target != null && this.canTargetEntity(target)) {
         this.setTarget(target);
      }

      this.updateAnimationState();
   }

   private @Nullable LivingEntity findNearestAttackTarget() {
      double followRange = this.getAttributeValue(Attributes.FOLLOW_RANGE);
      Player nearestPlayer = this.level().getNearestPlayer(this, followRange);
      return nearestPlayer != null && this.canTargetEntity(nearestPlayer) ? nearestPlayer : null;
   }

   private boolean canTargetEntity(LivingEntity entity) {
      if (entity != this && entity.isAlive() && entity.getType() != this.getType() && !(entity instanceof KrakenEntity)) {
         if (this.launchOwnerUuid != null && this.launchOwnerUuid.equals(entity.getUUID())) {
            return false;
         } else if (entity instanceof Player) {
            Player player = (Player)entity;
            if (!player.isCreative() && !player.isSpectator()) {
               return this.level().getDifficulty() != Difficulty.PEACEFUL;
            } else {
               return false;
            }
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   private void tickGroundAggroMovement(LivingEntity target) {
      Vec3 horizontal = this.toLocalPlane(target.position().subtract(this.position()));
      if (horizontal.lengthSqr() > 1.0E-4D && this.onGround()) {
         Vec3 lunge = this.toWorld(horizontal.normalize().scale(0.16D).add(new Vec3(0.0D, 0.24D, 0.0D)));
         this.setDeltaMovement(this.getDeltaMovement().add(lunge));
         this.hasImpulse = true;
      }

      if (this.biteCooldown <= 0 && this.distanceToSqr(target) <= 2.25D && this.hasLineOfSight(target)) {
         this.doHurtTarget(target);
      }

   }

   private void tickClientParticles() {
      if ((this.getTarget() != null || this.biteCooldown > 0 || this.getAttachedTarget() != null) && this.tickCount % 3 == 0) {
         this.level().addParticle(GlimmerEchoes.particle(this, ParticleTypes.BUBBLE), this.getX() + (this.random.nextDouble() - 0.5D) * (double)this.getBbWidth(), this.getY() + 0.3D + this.random.nextDouble() * 0.4D, this.getZ() + (this.random.nextDouble() - 0.5D) * (double)this.getBbWidth(), 0.0D, 0.02D, 0.0D);
      }

   }

   private void updateSwimRotation() {
      Vec3 velocity = this.toLocal(this.getDeltaMovement());
      if (velocity.horizontalDistanceSqr() > 1.0E-4D) {
         float targetYaw = (float)(Mth.atan2(velocity.z, velocity.x) * (180D / Math.PI)) - 90.0F;
         this.setYRot(Mth.approachDegrees(this.getYRot(), targetYaw, 10.0F));
         this.yBodyRot = this.getYRot();
         this.yHeadRot = this.getYRot();
      }

      if (velocity.lengthSqr() > 1.0E-4D) {
         float targetPitch = (float)(-(Mth.atan2(velocity.y, velocity.horizontalDistance()) * (180D / Math.PI)));
         this.setXRot(Mth.approachDegrees(this.getXRot(), targetPitch, 8.0F));
      }

   }

   private void handleWaterAnimalAirSupply(int previousAirSupply) {
      if (this.isAlive()) {
         if (!this.isInWaterOrBubble() && (!this.spawnedByKraken || !this.canFly())) {
            this.setAirSupply(previousAirSupply - 1);
            if (this.getAirSupply() == -20) {
               this.setAirSupply(0);
               this.hurt(this.damageSources().drown(), 2.0F);
            }

         } else {
            this.setAirSupply(this.getMaxAirSupply());
         }
      }
   }

   public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
      return false;
   }

   public boolean canAttack(LivingEntity target) {
      return this.canTargetEntity(target) && super.canAttack(target);
   }

   private @Nullable LivingEntity getAttachedTarget() {
      if (this.attachedTargetId < 0) {
         return null;
      } else {
         Entity entity = this.level().getEntity(this.attachedTargetId);
         if (entity instanceof LivingEntity) {
            LivingEntity livingEntity = (LivingEntity)entity;
            if (this.canTargetEntity(livingEntity)) {
               return livingEntity;
            }
         }

         return null;
      }
   }

   private boolean attachToTarget(LivingEntity target) {
      if (this.canTargetEntity(target) && !this.hasAttachedSquid(target)) {
         this.attachedTargetId = target.getId();
         this.launchedFromSquidzooka = false;
         this.armedAfterLanding = true;
         this.setTarget(target);
         this.setDeltaMovement(Vec3.ZERO);
         this.hasImpulse = true;
         this.biteCooldown = this.glimmerCooldown(15);
         this.playActionAnimation(2, 10);
         this.positionOnAttachedTarget(target);
         this.updateAttachedRotation(target);
         this.playSound((SoundEvent)AntarchySoundEvents.MISSILE_SQUID_ATTACK.get(), 0.8F, 1.15F + this.random.nextFloat() * 0.15F);
         return true;
      } else {
         return false;
      }
   }

   private boolean hasAttachedSquid(LivingEntity target) {
      return !this.level().getEntitiesOfClass(MissileSquidEntity.class, target.getBoundingBox().inflate(1.5D), (squid) -> squid != this && squid.attachedTargetId == target.getId()).isEmpty();
   }

   private void detachFromTarget() {
      this.attachedTargetId = -1;
      this.setTarget((LivingEntity)null);
   }

   private void tickAttachedTarget(LivingEntity target) {
      if (target.isAlive() && this.canTargetEntity(target)) {
         this.getNavigation().stop();
         this.getMoveControl().setWantedPosition(this.getX(), this.getY(), this.getZ(), 0.0D);
         this.setDeltaMovement(Vec3.ZERO);
         this.positionOnAttachedTarget(target);
         this.updateAttachedRotation(target);
         if (this.biteCooldown > 0) {
            --this.biteCooldown;
         }

         if (this.biteCooldown <= 0) {
            Vec3 previousMovement = target.getDeltaMovement();
            boolean hurt = target.hurt(this.damageSources().mobAttack(this), 2.0F * GlimmerEchoes.ownerDamageMultiplier(this, this.glimmerEchoOwner));
            if (hurt && this.isGlimmerEcho()) {
               Level var5 = this.level();
               if (var5 instanceof ServerLevel) {
                  ServerLevel serverLevel = (ServerLevel)var5;
                  GlimmerEchoes.burst(serverLevel, target.position().add(0.0D, (double)target.getBbHeight() * 0.6D, 0.0D), 0.4D, 8);
               }
            }

            target.setDeltaMovement(previousMovement);
            if (hurt) {
               this.playActionAnimation(2, 10);
            }

            this.biteCooldown = this.glimmerCooldown(15);
         }

      } else {
         this.detachFromTarget();
      }
   }

   private void positionOnAttachedTarget(LivingEntity target) {
      Vec3 anchor = this.createLatchAnchor(target);
      this.moveTo(anchor.x, anchor.y, anchor.z, this.getYRot(), this.getXRot());
      this.resetFallDistance();
   }

   private Vec3 createLatchAnchor(LivingEntity target) {
      return target.position().add(this.toWorld(0.0D, (double)target.getBbHeight() + 0.15D, 0.0D));
   }

   private void updateAttachedRotation(LivingEntity target) {
      Vec3 direction = this.toLocal(target.position().subtract(this.position()));
      if (direction.horizontalDistanceSqr() > 1.0E-4D) {
         float targetYaw = (float)(Mth.atan2(direction.z, direction.x) * (180D / Math.PI)) - 90.0F;
         this.setYRot(targetYaw);
         this.yBodyRot = targetYaw;
         this.yHeadRot = targetYaw;
      }

      this.setXRot(0.0F);
   }

   public int getAnimationState() {
      return this.entityData.get(ANIMATION_STATE);
   }

   public boolean canFly() {
      return this.entityData.get(CAN_FLY);
   }

   public void setCanFly(boolean canFly) {
      this.entityData.set(CAN_FLY, canFly);
      this.moveControl = (MoveControl)(canFly ? new FlyingMoveControl(this, 20, true) : new SmoothSwimmingMoveControl(this, 80, 8, 0.06F, 0.12F, true));
   }

   private void setAnimationState(int animationState) {
      if (this.entityData.get(ANIMATION_STATE) != animationState) {
         this.entityData.set(ANIMATION_STATE, animationState);
         if (animationState == 2) {
            this.triggerAnim("main_controller", "attack");
         }
      }

   }

   private void playActionAnimation(int animationState, int ticks) {
      this.setAnimationState(animationState);
      this.actionAnimationTicks = ticks;
   }

   private void tickAnimationTimers() {
      if (this.actionAnimationTicks > 0) {
         --this.actionAnimationTicks;
      }

   }

   private void updateAnimationState() {
      if (this.getAttachedTarget() == null && this.actionAnimationTicks <= 0) {
         Vec3 velocity = this.getDeltaMovement();
         if (!this.launchedFromSquidzooka && this.getTarget() == null && !(velocity.lengthSqr() > 0.001D) && (!this.isInWater() || !(this.toLocal(velocity).horizontalDistanceSqr() > 1.0E-4D))) {
            this.setAnimationState(0);
         } else {
            this.setAnimationState(1);
         }
      } else {
         this.setAnimationState(2);
      }
   }

   private GravityDirection gravityDirection() {
      return GravityApi.getGravityDirection(this);
   }

   private Vec3 toLocal(Vec3 worldVector) {
      return GravityRotationUtil.vecWorldToPlayer(worldVector, this.gravityDirection());
   }

   private Vec3 toWorld(double x, double y, double z) {
      return GravityRotationUtil.vecPlayerToWorld(x, y, z, this.gravityDirection());
   }

   private Vec3 toWorld(Vec3 localVector) {
      return GravityRotationUtil.vecPlayerToWorld(localVector, this.gravityDirection());
   }

   private Vec3 toLocalPlane(Vec3 worldVector) {
      Vec3 local = this.toLocal(worldVector);
      return new Vec3(local.x, 0.0D, local.z);
   }
}
