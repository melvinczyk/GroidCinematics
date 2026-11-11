package com.groid.cinematics.added.antarchy.entity;

import com.groid.cinematics.added.antarchy.AntarchyPort;
import com.groid.cinematics.added.antarchy.config.AntarchySettings;
import com.groid.cinematics.added.antarchy.AntarchySoundEvents;
import com.groid.cinematics.added.antarchy.AntarchyTags;
import com.groid.cinematics.added.antarchy.boss.BossCombatUtil;
import com.groid.cinematics.added.antarchy.boss.EntityLinkedServerBossEvent;
import com.groid.cinematics.added.antarchy.damage.AntarchyDamageSources;
import com.groid.cinematics.added.antarchy.glimmerecho.GlimmerEcho;
import com.groid.cinematics.added.antarchy.glimmerecho.GlimmerEchoes;
import com.groid.cinematics.added.antarchy.network.AntarchyNetwork;
import com.groid.cinematics.added.antarchy.network.HerculesBeetleImpactShakePayload;
import com.groid.cinematics.added.antarchy.lib.gravity.GravityApi;
import com.groid.cinematics.added.antarchy.lib.gravity.GravityDirection;
import com.groid.cinematics.added.antarchy.lib.gravity.GravityRotationUtil;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.BossEvent.BossBarOverlay;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.AABB;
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

public class HerculesBeetleEntity extends TamableAnimal implements GeoEntity, FlyingAnimal, GlimmerEcho, com.groid.cinematics.added.antarchy.brain.BrainBoss {
   private static final EntityDataAccessor<Integer> ANIMATION_STATE = SynchedEntityData.defineId(HerculesBeetleEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> SADDLED = SynchedEntityData.defineId(HerculesBeetleEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> FLYING = SynchedEntityData.defineId(HerculesBeetleEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> KNOCKED_DOWN = SynchedEntityData.defineId(HerculesBeetleEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Integer> MOUNTED_CHARGE = SynchedEntityData.defineId(HerculesBeetleEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> GLIMMER_ECHO = SynchedEntityData.defineId(HerculesBeetleEntity.class, EntityDataSerializers.BOOLEAN);
   private static final int ANIM_IDLE = 0;
   private static final int ANIM_WALK = 1;
   private static final int ANIM_FLY = 2;
   private static final int ANIM_CRY = 3;
   private static final int ANIM_ATTACK = 4;
   private static final int ANIM_FLY_ATTACK = 5;
   private static final int ANIM_CHARGE_START = 6;
   private static final int ANIM_CHARGE = 7;
   private static final int ANIM_KNOCKED_DOWN = 8;
   private static final int ANIM_KNOCKED_DOWN_IDLE = 9;
   private static final int ANIM_GET_UP = 10;
   private static final int ANIM_OPEN_WINGS = 11;
   private static final int ANIM_CLOSE_WINGS = 12;
   private static final int ANIM_DEATH = 13;
   private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");
   // GROID: the brain's clips (HerculesBeetleBrain, docs/ANTARCHY_OVERHAUL.md), on their own controller
   private static final RawAnimation HORN_LIFT_ANIM = RawAnimation.begin().thenPlay("horn_lift");
   private static final RawAnimation GALE_ANIM = RawAnimation.begin().thenPlay("gale");
   private static final RawAnimation DROP_ANIM = RawAnimation.begin().thenPlay("drop");
   final HerculesBeetleBrain brain = new HerculesBeetleBrain(this);
   private static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop("walk");
   private static final RawAnimation FLY_ANIM = RawAnimation.begin().thenLoop("fly");
   private static final RawAnimation CRY_ANIM = RawAnimation.begin().thenPlay("cry");
   private static final RawAnimation ATTACK_ANIM = RawAnimation.begin().thenPlay("attack");
   private static final RawAnimation FLY_ATTACK_ANIM = RawAnimation.begin().thenPlay("fly_attack");
   private static final RawAnimation CHARGE_START_ANIM = RawAnimation.begin().thenPlay("charge_start");
   private static final RawAnimation CHARGE_ANIM = RawAnimation.begin().thenLoop("charge");
   private static final RawAnimation KNOCKED_DOWN_ANIM = RawAnimation.begin().thenPlay("knocked_down");
   private static final RawAnimation KNOCKED_DOWN_IDLE_ANIM = RawAnimation.begin().thenLoop("knocked_down_idle");
   private static final RawAnimation GET_UP_ANIM = RawAnimation.begin().thenPlay("get_up");
   private static final RawAnimation OPEN_WINGS_ANIM = RawAnimation.begin().thenPlay("open_wings");
   private static final RawAnimation CLOSE_WINGS_ANIM = RawAnimation.begin().thenPlay("close_wings");
   private static final RawAnimation DEATH_ANIM = RawAnimation.begin().thenPlayAndHold("death");
   private static final int CRY_TICKS = 30;
   private static final int ATTACK_TICKS = 10;
   private static final int ATTACK_HIT_TICK = 5;
   private static final int FLY_ATTACK_TICKS = 10;
   private static final int FLY_ATTACK_HIT_TICK = 5;
   private static final int OPEN_WINGS_TICKS = 10;
   private static final int CLOSE_WINGS_TICKS = 5;
   private static final int CHARGE_START_TICKS = 15;
   private static final int KNOCKED_DOWN_TICKS = 16;
   private static final int GET_UP_TICKS = 20;
   private static final int MAX_PLAYER_CHARGE_TICKS = 40;
   private static final int MIN_MOUNTED_CHARGE_TICKS = 40;
   private static final int MAX_CHARGE_TICKS = 200;
   private static final int CHARGE_COOLDOWN_TICKS = 200;
   private static final int REGULAR_ATTACK_COOLDOWN_TICKS = 18;
   private static final int CRY_COOLDOWN_TICKS = 120;
   private static final int COMBAT_RESET_TICKS = 60;
   private static final int IMPACT_SHAKE_TICKS = 25;
   private static final int AIRBORNE_ANIMATION_HYSTERESIS_TICKS = 4;
   private static final double FLIGHT_SPEED = 1.38D;
   private static final double GROUND_SPEED = 0.34D;
   private static final double CHARGE_SPEED = 1.5D;
   private static final double CHARGE_DISTANCE = 10.0D;
   private static final double ATTACK_RANGE = 4.5D;
   private static final double FLY_ATTACK_RANGE = 5.5D;
   private static final double CHARGE_TRIGGER_RANGE = 12.0D;
   private static final int MAX_BROKEN_BLOCKS = 32;
   private static final int MAX_SUFFOCATION_BLOCKS = 12;
   private static final EntityDimensions DEFAULT_DIMENSIONS = EntityDimensions.scalable(3.0F, 4.0F);
   private static final double MOUNTED_FLYING_SPEED_MULTIPLIER = 0.052D;
   private static final double MOUNTED_GROUND_BRAKE = 0.6D;
   private static final double MOUNTED_FLIGHT_LIFT = 0.36D;
   private static final int BASE_XP_REWARD = 50;
   private static final int GLIMMER_XP_REWARD = 250;
   private static final double GLIMMER_ABANDON_RANGE = 48.0D;
   private static final int GLIMMER_ABANDON_TICKS = 600;
   private static final int GLIMMER_TRAIL_RECORD_INTERVAL = 2;
   private static final int GLIMMER_TRAIL_LINGER_TICKS = 40;
   private static final int GLIMMER_TRAIL_MAX_POINTS = 32;
   private static final double GLIMMER_TRAIL_RADIUS = 1.5D;
   private static final float GLIMMER_TRAIL_DAMAGE = 2.0F;
   private static final int GLIMMER_TRAIL_HIT_INTERVAL = 10;
   private static final double GLIMMER_FOLLOW_UP_RANGE = 36.0D;
   private static final ResourceLocation GLIMMER_LOOT_TABLE = AntarchyPort.id("entities/hercules_beetle_glimmer");
   private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
   private final ServerBossEvent bossEvent = new EntityLinkedServerBossEvent(this, Component.translatable("entity.antarchy.hercules_beetle"), BossBarColor.RED, BossBarOverlay.PROGRESS);
   private int actionTicks;
   private int actionHitTick;
   private int chargeTicksRemaining;
   private double chargeDistanceTravelled;
   private double chargeDistanceTarget;
   private int chargeCooldown;
   private int attackCooldown;
   private int cryCooldown;
   private int flightCooldown;
   private int targetlessTicks;
   private int groundedTicks;
   private int airborneTicks;
   private int mountedChargeTicks;
   private boolean attackDamageApplied;
   private boolean riderJumpPressed;
   private boolean mountedChargeActive;
   private boolean combatCryDone;
   private boolean pendingChargeStart;
   private boolean pendingMountedCharge;
   private boolean groundedMountedCharge;
   private int pendingChargeDuration;
   private @Nullable UUID attackTargetId;
   private Vec3 chargeDirection = Vec3.ZERO;
   private int glimmerAbandonTicks;
   private int glimmerTrailTicks;
   private boolean glimmerFollowUpCharge;
   private final List<Vec3> glimmerTrail = new ArrayList();
   private final Map<UUID, Integer> glimmerTrailHits = new HashMap();

   public HerculesBeetleEntity(EntityType<? extends HerculesBeetleEntity> entityType, Level level) {
      super(entityType, level);
      this.moveControl = new FlyingMoveControl(this, 20, true);
      this.setPathfindingMalus(BlockPathTypes.WATER, -1.0F);
      this.setPathfindingMalus(BlockPathTypes.LAVA, -1.0F);
      this.xpReward = 50;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, AntarchySettings.herculesBeetleHealth()).add(Attributes.ATTACK_DAMAGE, AntarchySettings.herculesBeetleAttackDamage()).add(Attributes.MOVEMENT_SPEED, 0.34D).add(Attributes.FLYING_SPEED, 1.38D).add(Attributes.FOLLOW_RANGE, 48.0D).add(Attributes.KNOCKBACK_RESISTANCE, 0.9D).add(Attributes.ARMOR, 12.0D).add(Attributes.ARMOR_TOUGHNESS, AntarchySettings.herculesBeetleArmorToughness());
   }

   public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnReason, SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
      ConfiguredMobSpawnUtil.applyConfiguredHealth(this, this.configuredHealth());
      ((AttributeInstance)Objects.requireNonNull(this.getAttribute(Attributes.ATTACK_DAMAGE))).setBaseValue(this.configuredAttackDamage());
      return super.finalizeSpawn(level, difficulty, spawnReason, spawnData, dataTag);
   }

   public static boolean canSpawn(EntityType<HerculesBeetleEntity> entityType, ServerLevelAccessor level, MobSpawnType spawnReason, BlockPos pos, RandomSource random) {
      if (spawnReason != MobSpawnType.SPAWN_EGG && spawnReason != MobSpawnType.SPAWNER && spawnReason != MobSpawnType.COMMAND) {
         boolean floorSpawn = level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP) && level.isEmptyBlock(pos) && level.isEmptyBlock(pos.above());
         boolean ceilingSpawn = level.getBlockState(pos.above()).isFaceSturdy(level, pos.above(), Direction.DOWN) && level.isEmptyBlock(pos) && level.isEmptyBlock(pos.below());
         return level.getDifficulty() != Difficulty.PEACEFUL && (floorSpawn || ceilingSpawn);
      } else {
         return true;
      }
   }

   protected PathNavigation createNavigation(Level level) {
      FlyingPathNavigation navigation = new FlyingPathNavigation(this, level);
      navigation.setCanFloat(true);
      navigation.setCanOpenDoors(false);
      return navigation;
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new HerculesBeetleEntity.HerculesCombatGoal());
      this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.75D) {
         public boolean canUse() {
            return !HerculesBeetleEntity.this.isKnockedDown() && !HerculesBeetleEntity.this.isLeashed() && !HerculesBeetleEntity.this.isVehicle() && !HerculesBeetleEntity.this.isInBusyAnimation() && super.canUse();
         }

         public boolean canContinueToUse() {
            return !HerculesBeetleEntity.this.isLeashed() && super.canContinueToUse();
         }
      });
      this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 16.0F));
      this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, (entity) -> {
         if (entity instanceof Player player) {
            if (!this.isTame() && !this.isKnockedDown() && !player.isCreative() && !player.isSpectator()) {
               return true;
            }
         }

         return false;
      }));
      this.targetSelector.addGoal(3, new OwnerHurtByTargetGoal(this));
      this.targetSelector.addGoal(4, new OwnerHurtTargetGoal(this));
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(ANIMATION_STATE, 0);
      this.entityData.define(SADDLED, false);
      this.entityData.define(FLYING, false);
      this.entityData.define(KNOCKED_DOWN, false);
      this.entityData.define(MOUNTED_CHARGE, 0);
      this.entityData.define(GLIMMER_ECHO, false);
   }

   // ---- GROID: the brain's hands (HerculesBeetleBrain)

   @Override
   public java.util.Set<String> moveNames() {
      return this.brain.moveNames();
   }

   @Override
   public boolean forceMove(String name) {
      return this.brain.force(name);
   }

   private boolean brainFree() {
      return !this.isInBusyAnimation() && this.chargeTicksRemaining <= 0 && !this.isKnockedDown();
   }

   boolean brainCanBite(@Nullable LivingEntity t) {
      if (t == null || !this.brainFree() || this.attackCooldown > 0) return false;
      double range = this.isFlying() ? 5.5D : 4.5D;
      return this.distanceToSqr(t) <= range * range;
   }

   void brainBite(@Nullable LivingEntity t) {
      this.startRegularAttack(this.isFlying(), t);
   }

   boolean brainCanCharge(@Nullable LivingEntity t) {
      if (t == null || !this.brainFree() || this.chargeCooldown > 0) return false;
      double d = this.distanceToSqr(t);
      return d >= 144.0D && d <= 1296.0D && this.hasLineOfSight(t);
   }

   void brainCharge(@Nullable LivingEntity t) {
      if (t != null) this.startCharge(t.position().subtract(this.position()), 200, false);
   }

   void brainClip(String name) {
      this.triggerAnim("brain_action", name);
   }

   void brainStop() {
      this.getNavigation().stop();
      this.setDeltaMovement(this.getDeltaMovement().multiply(0.3D, 1.0D, 0.3D));
   }

   void brainYaw(float yaw) {
      this.setYRot(yaw);
      this.yBodyRot = yaw;
      this.yHeadRot = yaw;
   }

   void brainSetFlying(boolean flying) {
      this.setFlying(flying);
   }

   boolean brainFoe(LivingEntity e) {
      return e != this && this.canHarm(e);
   }

   DamageSource brainDamage() {
      return AntarchyDamageSources.herculesBeetleObliteration((ServerLevel)this.level(), this);
   }

   float brainAttackDamage() {
      return (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE);
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{(new AnimationController(this, "main_controller", 0, this::mainAnimController)).triggerableAnim("cry", CRY_ANIM).triggerableAnim("attack", ATTACK_ANIM).triggerableAnim("charge_start", CHARGE_START_ANIM)});
      controllers.add(new AnimationController[]{new AnimationController(this, "flying_charge_controller", 0, this::flyingChargeAnimController)});
      controllers.add(new AnimationController<>(this, "brain_action", 2, state -> PlayState.STOP).triggerableAnim("horn_lift", HORN_LIFT_ANIM).triggerableAnim("gale", GALE_ANIM).triggerableAnim("drop", DROP_ANIM));
   }

   private PlayState mainAnimController(AnimationState<HerculesBeetleEntity> state) {
      if (!this.isFlying() || this.getAnimationState() != 6 && this.getAnimationState() != 7) {
         PlayState var10000;
         switch (this.getAnimationState()) {
            case 1:
               var10000 = state.setAndContinue(WALK_ANIM);
               break;
            case 2:
               var10000 = state.setAndContinue(FLY_ANIM);
               break;
            case 3:
               var10000 = state.setAndContinue(CRY_ANIM);
               break;
            case 4:
               var10000 = state.setAndContinue(ATTACK_ANIM);
               break;
            case 5:
               var10000 = state.setAndContinue(FLY_ATTACK_ANIM);
               break;
            case 6:
               var10000 = state.setAndContinue(CHARGE_START_ANIM);
               break;
            case 7:
               var10000 = state.setAndContinue(CHARGE_ANIM);
               break;
            case 8:
               var10000 = state.setAndContinue(KNOCKED_DOWN_ANIM);
               break;
            case 9:
               var10000 = state.setAndContinue(KNOCKED_DOWN_IDLE_ANIM);
               break;
            case 10:
               var10000 = state.setAndContinue(GET_UP_ANIM);
               break;
            case 11:
               var10000 = state.setAndContinue(OPEN_WINGS_ANIM);
               break;
            case 12:
               var10000 = state.setAndContinue(CLOSE_WINGS_ANIM);
               break;
            case 13:
               var10000 = state.setAndContinue(DEATH_ANIM);
               break;
            default:
               var10000 = state.setAndContinue(IDLE_ANIM);
         }

         return var10000;
      } else {
         return state.setAndContinue(FLY_ANIM);
      }
   }

   private PlayState flyingChargeAnimController(AnimationState<HerculesBeetleEntity> state) {
      if (!this.isFlying()) {
         state.resetCurrentAnimation();
         return PlayState.STOP;
      } else {
         PlayState var10000;
         switch (this.getAnimationState()) {
            case 6:
               var10000 = state.setAndContinue(CHARGE_START_ANIM);
               break;
            case 7:
               var10000 = state.setAndContinue(CHARGE_ANIM);
               break;
            default:
               state.resetCurrentAnimation();
               var10000 = PlayState.STOP;
         }

         return var10000;
      }
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.geoCache;
   }

   public void tick() {
      CavarynBurrowingMobBehavior.moveOutOfBlocks(this);
      super.tick();
      CavarynBurrowingMobBehavior.moveOutOfBlocks(this);
      if (!this.level().isClientSide) {
         this.syncConfiguredAttributes();
         if (this.isGlimmerEcho()) {
            if (this.isEmpoweredGlimmer()) {
               GlimmerEchoes.tickAmbient(this, 3, 4);
               if (this.isKnockedDown()) {
                  this.glimmerAbandonTicks = 0;
               } else if (this.tickGlimmerAbandonment()) {
                  return;
               }
            } else {
               GlimmerEchoes.tickAmbient(this, 10, 2);
               this.glimmerAbandonTicks = 0;
            }
         }

         if (this.attackCooldown > 0) {
            --this.attackCooldown;
         }

         if (this.chargeCooldown > 0) {
            --this.chargeCooldown;
         }

         if (this.cryCooldown > 0) {
            --this.cryCooldown;
         }

         if (this.getTarget() == null) {
            if (this.targetlessTicks++ >= 60) {
               this.combatCryDone = false;
            }
         } else {
            this.targetlessTicks = 0;
         }

         if (this.onGround()) {
            ++this.groundedTicks;
            this.airborneTicks = 0;
         } else {
            this.groundedTicks = 0;
            ++this.airborneTicks;
         }

         this.tickMountedCharge();
         if (this.isDeadOrDying()) {
            this.noPhysics = false;
            this.setAnimationState(13);
            this.bossEvent.setProgress(0.0F);
         } else {
            this.tickGlimmerTrail();
            if (this.flightCooldown > 0) {
               --this.flightCooldown;
            }

            if (this.isFlying() && this.tickCount % 32 == 0) {
               this.playSound((SoundEvent)AntarchySoundEvents.MANTIS_FLY_LOOP.get(), 0.5F, 0.85F + this.random.nextFloat() * 0.1F);
            }

            if (!this.isTame()) this.brain.tick(this.getTarget());
            if (this.brain.busy() && !this.isKnockedDown() && !this.isLeashed()) {
               this.brain.tickMove(this.getTarget());     // GROID: a brain move has the body
            } else if (this.isKnockedDown()) {
               if (this.brain.busy()) this.brain.cancel();
               this.tickKnockedDown();
            } else if (this.isLeashed()) {
               if (this.chargeTicksRemaining > 0 || this.isChargeAnimationActive()) {
                  this.endChargeState();
                  this.glimmerFollowUpCharge = false;
               }

               this.getNavigation().stop();
               this.setTarget((LivingEntity)null);
               this.updateAmbientAnimation();
            } else if (this.chargeTicksRemaining <= 0 && this.getAnimationState() != 7) {
               if (this.isInBusyAnimation()) {
                  this.tickBusyAnimation();
               } else {
                  this.tickFlightState();
                  this.updateAmbientAnimation();
               }
            } else {
               this.tickCharge();
            }

            if (this.isVehicle()) {
               this.tickMountedMotion();
            }

            boolean airborneCharge = this.chargeTicksRemaining > 0 && !this.groundedMountedCharge;
            this.setNoGravity(this.isFlying() || airborneCharge || this.brain.holdsAir());
            if (this.isFlying() || airborneCharge) {
               this.fallDistance = 0.0F;
            }

            if (this.shouldShowBossBar()) {
               this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
            } else {
               this.bossEvent.removeAllPlayers();
            }

         }
      }
   }

   private void tickKnockedDown() {
      this.getNavigation().stop();
      Vec3 motion = this.toLocal(this.getDeltaMovement());
      this.setDeltaMovement(this.toWorld(0.0D, Math.min(motion.y, 0.0D), 0.0D));
      if (this.getAnimationState() == 8 && this.actionTicks > 0) {
         --this.actionTicks;
         if (this.actionTicks <= 0) {
            this.setAnimationState(9);
         }
      } else if (this.getAnimationState() != 9) {
         this.setAnimationState(9);
      }

   }

   private void tickBusyAnimation() {
      this.getNavigation().stop();
      if (this.getTarget() != null) {
         this.getLookControl().setLookAt(this.getTarget(), 25.0F, 20.0F);
      }

      int state = this.getAnimationState();
      if (state == 4 || state == 5) {
         int elapsed = (state == 4 ? 10 : 10) - this.actionTicks;
         if (!this.attackDamageApplied && elapsed >= this.actionHitTick) {
            this.attackDamageApplied = true;
            this.performRegularAttack(state == 5);
         }
      }

      if (this.actionTicks > 0) {
         --this.actionTicks;
      }

      if (this.actionTicks <= 0) {
         switch (state) {
            case 3:
            case 4:
            case 5:
            case 7:
            case 8:
            case 9:
            default:
               break;
            case 6:
               this.beginChargeLoop();
               break;
            case 10:
               this.setAnimationState(this.isFlying() ? 2 : 0);
               break;
            case 11:
               this.setFlying(true);
               if (this.getControllingPassenger() instanceof Player) {
                  Vec3 motion = this.toLocal(this.getDeltaMovement());
                  this.setDeltaMovement(this.toWorld(motion.x, Math.max(motion.y, 0.36D), motion.z));
                  this.hasImpulse = true;
               }

               if (this.pendingChargeStart) {
                  this.pendingChargeStart = false;
                  this.beginChargeStart(this.chargeDirection, this.pendingChargeDuration, this.pendingMountedCharge);
                  return;
               }
               break;
            case 12:
               this.setFlying(false);
         }

         this.updateAmbientAnimation();
      }
   }

   private void tickCharge() {
      if (this.chargeTicksRemaining <= 0) {
         this.endChargeState();
         this.glimmerFollowUpCharge = false;
      } else {
         if (this.getAnimationState() != 7) {
            this.setAnimationState(7);
         }

         if (!this.groundedMountedCharge) {
            this.setFlying(true);
            this.setNoGravity(true);
         }

         this.noPhysics = true;
         this.fallDistance = 0.0F;
         double remainingDistance = Math.max(0.0D, this.chargeDistanceTarget - this.chargeDistanceTravelled);
         if (remainingDistance <= 0.0D) {
            this.finishChargeImpact();
         } else {
            Vec3 move = this.chargeDirection.scale(Math.min(1.5D, remainingDistance));
            Vec3 nextPosition = this.position().add(move);
            if (this.blocksChargePath(nextPosition)) {
               this.finishChargeImpact();
            } else {
               if (!this.isEmpoweredGlimmer()) {
                  this.breakBlocksForChargePath(nextPosition);
               }

               this.setDeltaMovement(move);
               this.move(MoverType.SELF, this.getDeltaMovement());
               this.lookInDirection(this.chargeDirection);
               this.chargeDistanceTravelled += move.length();
               --this.chargeTicksRemaining;
               if (this.isEmpoweredGlimmer() && this.chargeTicksRemaining % 2 == 0) {
                  this.recordGlimmerTrailPoint();
               }

               if (this.chargeDistanceTravelled >= this.chargeDistanceTarget || this.chargeTicksRemaining <= 0) {
                  this.finishChargeImpact();
               }

            }
         }
      }
   }

   private void tickFlightState() {
      if (!this.isVehicle() && this.isFlying() && this.onGround() && this.groundedTicks > 10 && this.getTarget() == null && !this.riderJumpPressed) {
         this.requestFlightStop();
      }

   }

   private void tickMountedMotion() {
      LivingEntity motion$t = this.getControllingPassenger();
      if (motion$t instanceof Player rider) {
         if (!this.isKnockedDown()) {
            if (this.chargeTicksRemaining <= 0 && this.getAnimationState() != 6 && this.getAnimationState() != 11) {
               this.setYRot(rider.getYHeadRot());
               this.yHeadRot = this.getYRot();
               this.yBodyRot = this.getYRot();
               if (this.isFlying()) {
                  this.setNoGravity(true);
                  this.noPhysics = false;
                  this.fallDistance = 0.0F;
                  Vec3 motion = this.toLocal(this.getDeltaMovement());
                  if (this.onGround() && motion.y <= 0.0D) {
                     this.setDeltaMovement(this.toWorld(motion.x, 0.36D, motion.z));
                     this.hasImpulse = true;
                  }
               } else {
                  this.setNoGravity(false);
                  this.noPhysics = false;
               }

               return;
            }

            return;
         }
      }

   }

   private void updateAmbientAnimation() {
      if (this.isKnockedDown()) {
         this.setAnimationState(9);
      } else if (!this.isFlying() && this.airborneTicks <= 4) {
         if (this.onGround()) {
            LivingEntity moving$t = this.getControllingPassenger();
            if (moving$t instanceof Player) {
               Player rider = (Player)moving$t;
               boolean riderMoving = Math.abs(rider.zza) > 0.05F || Math.abs(rider.xxa) > 0.05F;
               if (riderMoving) {
                  this.setAnimationState(1);
                  return;
               }
            }

            Vec3 motion = this.getDeltaMovement();
            boolean moving = motion.horizontalDistanceSqr() > 0.0025D;
            this.setAnimationState(moving ? 1 : 0);
         }
      } else {
         this.setAnimationState(2);
      }
   }

   protected Vec3 getRiddenInput(Player player, Vec3 travelVector) {
      if (!this.isFlying()) {
         return new Vec3((double)player.xxa * 0.22D, 0.0D, (double)player.zza);
      } else {
         double vertical = 0.0D;
         if (this.riderJumpPressed) {
            vertical += 0.18D;
         }

         if (player.zza > 0.0F && player.getXRot() < -5.0F) {
            vertical += 0.16D;
         } else if (player.zza > 0.0F && player.getXRot() > 20.0F) {
            vertical -= 0.16D;
         }

         return new Vec3((double)player.xxa * 0.22D, vertical, (double)player.zza);
      }
   }

   protected float getRiddenSpeed(Player player) {
      return this.isFlying() ? (float)(this.getAttributeValue(Attributes.FLYING_SPEED) * 0.052D) : (float)this.getAttributeValue(Attributes.MOVEMENT_SPEED);
   }

   private void syncConfiguredAttributes() {
      float previousMaxHealth = this.getMaxHealth();
      ((AttributeInstance)Objects.requireNonNull(this.getAttribute(Attributes.MAX_HEALTH))).setBaseValue(this.configuredHealth());
      ((AttributeInstance)Objects.requireNonNull(this.getAttribute(Attributes.ATTACK_DAMAGE))).setBaseValue(this.configuredAttackDamage());
      float maxHealth = this.getMaxHealth();
      if (this.isGlimmerEcho() && previousMaxHealth > 0.0F && maxHealth != previousMaxHealth && this.isAlive()) {
         this.setHealth(Math.min(maxHealth, this.getHealth() * (maxHealth / previousMaxHealth)));
      } else if (this.getHealth() > maxHealth) {
         this.setHealth(maxHealth);
      }

   }

   private double configuredHealth() {
      double health = AntarchySettings.herculesBeetleHealth();
      return this.isEmpoweredGlimmer() ? health * AntarchySettings.glimmerHerculesBeetleHealthMultiplier() : health;
   }

   private double configuredAttackDamage() {
      return AntarchySettings.herculesBeetleAttackDamage() * (double)this.glimmerEchoDamageMultiplier();
   }

   private boolean isEmpoweredGlimmer() {
      return this.isGlimmerEcho() && !this.isTame();
   }

   public boolean isGlimmerEcho() {
      return this.entityData.get(GLIMMER_ECHO);
   }

   public void setGlimmerEcho(boolean glimmerEcho) {
      this.entityData.set(GLIMMER_ECHO, glimmerEcho);
      this.xpReward = glimmerEcho && !this.isTame() ? 250 : 50;
      this.bossEvent.setName(this.getDisplayName());
      this.bossEvent.setColor(glimmerEcho ? BossBarColor.BLUE : BossBarColor.RED);
   }

   public float glimmerEchoDamageMultiplier() {
      return this.isEmpoweredGlimmer() ? (float)AntarchySettings.glimmerHerculesBeetleDamageMultiplier() : 1.0F;
   }

   protected Component getTypeName() {
      return (Component)(this.isGlimmerEcho() ? Component.translatable("entity.antarchy.hercules_beetle.glimmer") : super.getTypeName());
   }

   protected ResourceLocation getDefaultLootTable() {
      return this.isEmpoweredGlimmer() ? GLIMMER_LOOT_TABLE : super.getDefaultLootTable();
   }

   private float chargeRollChance() {
      if (!this.isEmpoweredGlimmer()) {
         return 0.015F;
      } else {
         double multiplier = Math.max(0.1D, AntarchySettings.glimmerHerculesBeetleCooldownMultiplier());
         return (float)(0.015D / multiplier);
      }
   }

   private int scaledCooldown(int ticks) {
      return !this.isEmpoweredGlimmer() ? ticks : Math.max(10, (int)Math.round((double)ticks * AntarchySettings.glimmerHerculesBeetleCooldownMultiplier()));
   }

   private boolean tickGlimmerAbandonment() {
      if (this.tickCount % 20 != 0) {
         return false;
      } else if (GlimmerEchoes.hasPlayerWithin(this, 48.0D)) {
         this.glimmerAbandonTicks = 0;
         return false;
      } else {
         this.glimmerAbandonTicks += 20;
         if (this.glimmerAbandonTicks < 600) {
            return false;
         } else {
            GlimmerEchoes.fadeAway(this);
            return true;
         }
      }
   }

   private void recordGlimmerTrailPoint() {
      if (this.glimmerTrail.size() >= 32) {
         this.glimmerTrail.remove(0);
      }

      this.glimmerTrail.add(this.position().add(this.toWorld(0.0D, 0.5D, 0.0D)));
      this.glimmerTrailTicks = 40;
   }

   private void tickGlimmerTrail() {
      if (!this.glimmerTrail.isEmpty()) {
         Level damage$t = this.level();
         if (damage$t instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)damage$t;
            if (this.isEmpoweredGlimmer() && this.glimmerTrailTicks > 0) {
               if (this.chargeTicksRemaining <= 0) {
                  --this.glimmerTrailTicks;
               }

               if (this.tickCount % 4 == 0) {
                  int half = (this.glimmerTrail.size() + 1) / 2;
                  this.sendGlimmerTrailParticles(serverLevel, 0, half);
                  this.sendGlimmerTrailParticles(serverLevel, half, this.glimmerTrail.size());
               }

               float damage = 2.0F * this.glimmerEchoDamageMultiplier();

               for(ServerPlayer player : serverLevel.players()) {
                  if (this.canHarm(player) && !(player.distanceToSqr(this) > 4096.0D)) {
                     Integer lastHit = (Integer)this.glimmerTrailHits.get(player.getUUID());
                     if (lastHit == null || this.tickCount - lastHit >= 10) {
                        AABB reach = player.getBoundingBox().inflate(1.5D);

                        for(Vec3 point : this.glimmerTrail) {
                           if (reach.contains(point)) {
                              player.hurt(AntarchyDamageSources.herculesBeetleObliteration(serverLevel, this), damage);
                              this.glimmerTrailHits.put(player.getUUID(), this.tickCount);
                              break;
                           }
                        }
                     }
                  }
               }

               if (this.glimmerTrailTicks <= 0) {
                  this.glimmerTrail.clear();
                  this.glimmerTrailHits.clear();
               }

               return;
            }
         }

         this.glimmerTrail.clear();
         this.glimmerTrailHits.clear();
      }
   }

   private void sendGlimmerTrailParticles(ServerLevel serverLevel, int from, int to) {
      if (from < to) {
         double minX = Double.MAX_VALUE;
         double minY = Double.MAX_VALUE;
         double minZ = Double.MAX_VALUE;
         double maxX = -Double.MAX_VALUE;
         double maxY = -Double.MAX_VALUE;
         double maxZ = -Double.MAX_VALUE;

         for(int i = from; i < to; ++i) {
            Vec3 point = (Vec3)this.glimmerTrail.get(i);
            minX = Math.min(minX, point.x);
            minY = Math.min(minY, point.y);
            minZ = Math.min(minZ, point.z);
            maxX = Math.max(maxX, point.x);
            maxY = Math.max(maxY, point.y);
            maxZ = Math.max(maxZ, point.z);
         }

         serverLevel.sendParticles(GlimmerEchoes.dust(), (minX + maxX) * 0.5D, (minY + maxY) * 0.5D, (minZ + maxZ) * 0.5D, (to - from) * 2, Math.max(0.4D, (maxX - minX) * 0.3D), Math.max(0.3D, (maxY - minY) * 0.3D), Math.max(0.4D, (maxZ - minZ) * 0.3D), 0.0D);
      }
   }

   private void tryGlimmerFollowUpCharge() {
      if (this.glimmerFollowUpCharge) {
         this.glimmerFollowUpCharge = false;
      } else if (this.isEmpoweredGlimmer() && !this.isKnockedDown() && !this.isVehicle() && !this.isLeashed() && this.isAlive() && !(this.getHealth() > this.getMaxHealth() * 0.5F)) {
         LivingEntity target = this.getTarget();
         if (target != null && target.isAlive() && this.canAttack(target) && !(this.distanceToSqr(target) > 1296.0D)) {
            this.glimmerFollowUpCharge = true;
            this.startCharge(target.position().subtract(this.position()), 200, false);
            if (!this.isChargeAnimationActive() && this.getAnimationState() != 11) {
               this.glimmerFollowUpCharge = false;
            }

         }
      }
   }

   public boolean hurt(DamageSource source, float amount) {
      if (BossCombatUtil.isMagicWarded(this) && BossCombatUtil.isMagicBurstSource(source)) {
         amount *= 1.0F - (float)AntarchySettings.bossMagicWardReductionFraction();
      }

      if (source.is(DamageTypeTags.IS_FALL)) {
         return false;
      } else {
         if (source.is(DamageTypeTags.IS_PROJECTILE)) {
            amount *= 0.5F;
         }
         if (!this.level().isClientSide) {
            if (this.brain.exposed()) amount *= 1.5F;     // GROID: landed heavy, or the horns shut on air
            this.brain.hurt(source, amount);
         }

         if (!this.level().isClientSide && !this.isTame() && !this.isKnockedDown() && !this.isDeadOrDying()) {
            float knockThreshold = Math.max(1.0F, this.getMaxHealth() * 0.05F);
            if (this.getHealth() - amount <= knockThreshold) {
               float allowedDamage = Math.max(0.0F, this.getHealth() - knockThreshold);
               boolean hurt = allowedDamage <= 0.0F || super.hurt(source, allowedDamage);
               if (hurt && this.isAlive()) {
                  this.enterKnockedDown();
               }

               return hurt;
            }
         }

         return super.hurt(source, amount);
      }
   }

   protected void actuallyHurt(DamageSource source, float amount) {
      float preHealth = this.getHealth();
      super.actuallyHurt(source, amount);
      BossCombatUtil.clampHalfHealthCrossing(this, preHealth, source);
   }

   public boolean isInvulnerableTo(DamageSource source) {
      if (super.isInvulnerableTo(source)) {
         return true;
      } else {
         return this.isTame() ? false : BossCombatUtil.isOutOfDamageRange(this, AntarchySettings.herculesBeetleDamageRange());
      }
   }

   private void enterKnockedDown() {
      if (!this.isKnockedDown()) {
         this.setKnockedDown(true);
         this.setFlying(false);
         this.setNoGravity(false);
         this.noPhysics = false;
         this.pendingChargeStart = false;
         this.groundedMountedCharge = false;
         this.glimmerFollowUpCharge = false;
         this.chargeTicksRemaining = 0;
         this.attackCooldown = 0;
         this.getNavigation().stop();
         this.setTarget((LivingEntity)null);
         this.setDeltaMovement(Vec3.ZERO);
         this.actionTicks = 16;
         this.setAnimationState(8);
         this.playSound((SoundEvent)AntarchySoundEvents.HERCULES_BEETLE_KNOCKED_DOWN.get(), 1.2F, 0.9F);
      }
   }

   public InteractionResult mobInteract(Player player, InteractionHand hand) {
      // GROID: the original was tamed by feeding it while knocked down, then saddled and ridden; taming and riding are not ported (a Beast stays hostile)
      return InteractionResult.PASS;
   }


   public boolean isFood(ItemStack stack) {
      return stack.is(AntarchyTags.Items.HERCULES_BEETLE_FOOD);
   }

   public boolean hasSaddle() {
      return this.entityData.get(SADDLED);
   }

   public void setSaddled(boolean saddled) {
      this.entityData.set(SADDLED, saddled);
   }

   private void setFlying(boolean flying) {
      if (this.entityData.get(FLYING) != flying) {
         this.entityData.set(FLYING, flying);
         this.refreshDimensions();
      }

   }

   private void startMountedFlight() {
      this.pendingChargeStart = false;
      this.setFlying(true);
      this.setNoGravity(true);
      this.noPhysics = false;
      this.fallDistance = 0.0F;
      this.groundedTicks = 0;
      Vec3 motion = this.toLocal(this.getDeltaMovement());
      this.setDeltaMovement(this.toWorld(motion.x, Math.max(motion.y, 0.36D), motion.z));
      this.hasImpulse = true;
      this.setAnimationState(2);
   }

   private void stopMountedFlight() {
      this.setFlying(false);
      this.setNoGravity(false);
      this.noPhysics = false;
      this.fallDistance = 0.0F;
      this.flightCooldown = 8;
      this.updateAmbientAnimation();
   }

   public boolean isKnockedDown() {
      return this.entityData.get(KNOCKED_DOWN);
   }

   private void setKnockedDown(boolean knockedDown) {
      this.entityData.set(KNOCKED_DOWN, knockedDown);
   }

   public int getAnimationState() {
      return this.entityData.get(ANIMATION_STATE);
   }

   private void setAnimationState(int animationState) {
      if (this.entityData.get(ANIMATION_STATE) != animationState) {
         this.entityData.set(ANIMATION_STATE, animationState);
         String var10000;
         switch (animationState) {
            case 3:
               var10000 = "cry";
               break;
            case 4:
               var10000 = "attack";
               break;
            case 5:
            default:
               var10000 = null;
               break;
            case 6:
               var10000 = "charge_start";
         }

         String trigger = var10000;
         if (trigger != null) {
            this.triggerAnim("main_controller", trigger);
         }
      }

   }

   private boolean isInBusyAnimation() {
      int state = this.getAnimationState();
      return state == 3 || state == 4 || state == 5 || state == 6 || state == 7 || state == 11 || state == 12 || state == 10 || state == 8;
   }

   private void requestFlightStart() {
      if (!this.isFlying() && !this.isKnockedDown() && this.getAnimationState() != 11 && this.getAnimationState() != 7 && this.getAnimationState() != 6 && this.onGround() && this.flightCooldown <= 0) {
         this.setAnimationState(11);
         this.actionTicks = 10;
      }
   }

   private void requestFlightStop() {
      if (this.isFlying() && this.getAnimationState() != 12 && !this.isInBusyAnimation()) {
         this.setAnimationState(12);
         this.actionTicks = 5;
         this.flightCooldown = 8;
      }
   }

   private void startCry() {
      this.setAnimationState(3);
      this.actionTicks = 30;
      this.cryCooldown = this.scaledCooldown(120);
      this.combatCryDone = true;
      this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 200, this.isEmpoweredGlimmer() ? 2 : 1));
      this.playSound((SoundEvent)AntarchySoundEvents.HERCULES_BEETLE_CRY.get(), 1.5F, 0.7F);
   }

   private void startRegularAttack(boolean flyingAttack, @Nullable LivingEntity target) {
      this.setAnimationState(flyingAttack ? 5 : 4);
      this.actionTicks = flyingAttack ? 10 : 10;
      this.actionHitTick = flyingAttack ? 5 : 5;
      this.attackDamageApplied = false;
      this.attackTargetId = target == null ? null : target.getUUID();
      this.attackCooldown = this.scaledCooldown(18);
   }

   private void performRegularAttack(boolean flyingAttack) {
      LivingEntity target = this.attackTargetId == null ? null : this.findNearbyLivingEntity(this.attackTargetId);
      boolean hit = false;
      if (target != null && target.isAlive() && this.distanceToSqr(target) <= 49.0D) {
         hit = this.hurtAndLaunchTarget(target, (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE), flyingAttack ? 1.0D : 0.7D);
      }

      if (!hit) {
         for(LivingEntity candidate : this.getFrontTargets(flyingAttack ? 6.0D : 5.0D, 2.5D)) {
            if (this.hurtAndLaunchTarget(candidate, (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE), flyingAttack ? 1.0D : 0.7D)) {
               break;
            }
         }
      }

      this.playSound((SoundEvent)AntarchySoundEvents.HERCULES_BEETLE_ATTACK.get(), 1.2F, flyingAttack ? 1.1F : 0.9F);
   }

   private boolean hurtAndLaunchTarget(LivingEntity target, float damage, double horizontalKnockback) {
      if (!this.canHarm(target)) {
         return false;
      } else {
         Level worldPush$t = this.level();
         boolean var10000;
         if (worldPush$t instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)worldPush$t;
            var10000 = target.hurt(AntarchyDamageSources.herculesBeetleObliteration(serverLevel, this), damage);
         } else {
            var10000 = target.hurt(this.damageSources().mobAttack(this), damage);
         }

         boolean hurt = var10000;
         if (hurt) {
            Vec3 push = this.toLocalPlane(target.position().subtract(this.position()));
            if (push.lengthSqr() < 1.0E-4D) {
               push = this.toLocalPlane(this.getLookAngle());
            }

            push = push.normalize().scale(horizontalKnockback);
            Vec3 worldPush = this.toWorld(push.x, 1.25D, push.z);
            target.setDeltaMovement(target.getDeltaMovement().add(worldPush.x, worldPush.y, worldPush.z));
            target.hurtMarked = true;
         }

         return hurt;
      }
   }

   private void startCharge(Vec3 direction, int durationTicks, boolean mountedCharge) {
      Vec3 horizontal = this.toLocalPlane(direction);
      if (horizontal.lengthSqr() < 1.0E-4D) {
         horizontal = this.toLocalPlane(this.getLookAngle());
      }

      this.chargeDirection = this.toWorld(horizontal.normalize());
      this.pendingChargeDuration = Mth.clamp(durationTicks, 40, 200);
      this.pendingMountedCharge = mountedCharge;
      if (!this.isFlying() && !mountedCharge) {
         this.pendingChargeStart = true;
         this.requestFlightStart();
         if (this.getAnimationState() != 11) {
            this.pendingChargeStart = false;
         }

      } else {
         this.beginChargeStart(this.chargeDirection, this.pendingChargeDuration, mountedCharge);
      }
   }

   private void beginChargeStart(Vec3 direction, int durationTicks, boolean mountedCharge) {
      this.chargeDirection = direction.normalize();
      this.pendingChargeDuration = durationTicks;
      this.pendingMountedCharge = mountedCharge;
      this.setAnimationState(6);
      this.actionTicks = 15;
      this.playSound((SoundEvent)AntarchySoundEvents.HERCULES_BEETLE_CHARGE_START.get(), 1.3F, 0.7F);
   }

   private void beginChargeLoop() {
      this.setAnimationState(7);
      this.chargeTicksRemaining = this.pendingChargeDuration;
      this.chargeDistanceTravelled = 0.0D;
      this.chargeDistanceTarget = 10.0D;
      this.chargeCooldown = this.scaledCooldown(200);
      this.pendingChargeDuration = 0;
      this.groundedMountedCharge = this.pendingMountedCharge && !this.isFlying();
      this.pendingMountedCharge = false;
      if (!this.groundedMountedCharge) {
         this.setFlying(true);
      }

   }

   private void finishChargeImpact() {
      this.groundedMountedCharge = false;
      Level impactBox = this.level();
      if (impactBox instanceof ServerLevel serverLevel) {
         this.chargeTicksRemaining = 0;
         this.noPhysics = false;
         this.setDeltaMovement(Vec3.ZERO);
         AABB var9 = this.getBoundingBox().inflate(3.0D, 2.0D, 3.0D);
         float damage = (float)AntarchySettings.herculesBeetleChargeDamage() * this.glimmerEchoDamageMultiplier();

         for(LivingEntity victim : this.level().getEntitiesOfClass(LivingEntity.class, var9, this::canHarm)) {
            if (victim != this && victim.hurt(AntarchyDamageSources.herculesBeetleObliteration(serverLevel, this), damage)) {
               Vec3 push = this.toLocal(victim.position().subtract(this.position()));
               if (push.lengthSqr() < 1.0E-4D) {
                  push = this.toLocal(this.chargeDirection);
               }

               Vec3 horizontal = new Vec3(push.x, 0.0D, push.z);
               if (horizontal.lengthSqr() < 1.0E-4D) {
                  horizontal = this.toLocalPlane(this.getLookAngle());
               }

               horizontal = horizontal.normalize();
               Vec3 worldPush = this.toWorld(horizontal.x * 1.25D, 0.9D, horizontal.z * 1.25D);
               victim.setDeltaMovement(victim.getDeltaMovement().add(worldPush.x, worldPush.y, worldPush.z));
               victim.hurtMarked = true;
            }
         }

         if (!this.isEmpoweredGlimmer()) {
            this.breakBlocksForChargeImpact(serverLevel);
         }

         if (this.isEmpoweredGlimmer()) {
            this.recordGlimmerTrailPoint();
         }

         this.playSound(SoundEvents.GENERIC_EXPLODE, 1.6F, 0.75F);
         serverLevel.sendParticles(GlimmerEchoes.particle(this, ParticleTypes.EXPLOSION), this.getX(), this.getY() + 0.8D, this.getZ(), 4, 1.5D, 0.5D, 1.5D, 0.0D);
         serverLevel.sendParticles(GlimmerEchoes.particle(this, ParticleTypes.CRIT), this.getX(), this.getY() + 0.8D, this.getZ(), 20, 2.0D, 0.6D, 2.0D, 0.08D);
         this.broadcastImpactShake(serverLevel);
         this.endChargeState();
         this.tryGlimmerFollowUpCharge();
      } else {
         this.chargeTicksRemaining = 0;
         this.noPhysics = false;
         this.updateAmbientAnimation();
      }
   }

   private void endChargeState() {
      this.chargeTicksRemaining = 0;
      this.groundedMountedCharge = false;
      this.noPhysics = false;
      this.setAnimationState(this.isFlying() ? 2 : 0);
      if (!this.isVehicle() && this.isFlying() && this.hasGroundBelow()) {
         this.requestFlightStop();
      }

   }

   private boolean hasGroundBelow() {
      return !this.level().noCollision(this, this.getBoundingBox().move(this.toWorld(0.0D, -0.2D, 0.0D)));
   }

   private void breakBlocksForChargeImpact(ServerLevel level) {
      if (this.isHerculesBeetleGriefingEnabled(level)) {
         AABB impactBox = this.getBoundingBox().inflate(3.0D, 2.0D, 3.0D);
         int broken = 0;

         for(BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(impactBox.minX, impactBox.minY, impactBox.minZ), BlockPos.containing(impactBox.maxX, impactBox.maxY, impactBox.maxZ))) {
            if (broken >= 32) {
               break;
            }

            BlockState state = level.getBlockState(pos);
            if (!state.isAir() && !state.is(AntarchyTags.Blocks.HERCULES_BEETLE_CHARGE_IMMUNE_BLOCKS) && level.getBlockEntity(pos) == null && !(state.getDestroySpeed(level, pos) < 0.0F) && level.destroyBlock(pos, true, this)) {
               ++broken;
            }
         }

      }
   }

   private void breakBlocksForChargePath(Vec3 nextPosition) {
      Level pathBox$t = this.level();
      if (pathBox$t instanceof ServerLevel serverLevel) {
         if (this.isHerculesBeetleGriefingEnabled(serverLevel)) {
            AABB pathBox = this.getBoundingBox().expandTowards(nextPosition.subtract(this.position())).inflate(1.25D, 1.25D, 1.25D);
            int broken = 0;

            for(BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(pathBox.minX, pathBox.minY, pathBox.minZ), BlockPos.containing(pathBox.maxX, pathBox.maxY, pathBox.maxZ))) {
               if (broken >= 32) {
                  break;
               }

               BlockState state = serverLevel.getBlockState(pos);
               if (!state.isAir() && !state.is(AntarchyTags.Blocks.HERCULES_BEETLE_CHARGE_IMMUNE_BLOCKS) && serverLevel.getBlockEntity(pos) == null && !(state.getDestroySpeed(serverLevel, pos) < 0.0F) && serverLevel.destroyBlock(pos, true, this)) {
                  ++broken;
               }
            }

            return;
         }
      }

   }

   private void breakBlocksForSuffocation() {
      Level box$t = this.level();
      if (box$t instanceof ServerLevel serverLevel) {
         if (this.isHerculesBeetleGriefingEnabled(serverLevel)) {
            AABB box = this.getBoundingBox().inflate(0.15D, 0.15D, 0.15D);
            int broken = 0;

            for(BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(box.minX, box.minY, box.minZ), BlockPos.containing(box.maxX, box.maxY, box.maxZ))) {
               if (broken >= 12) {
                  break;
               }

               BlockState state = serverLevel.getBlockState(pos);
               if (!state.isAir() && !state.is(AntarchyTags.Blocks.HERCULES_BEETLE_CHARGE_IMMUNE_BLOCKS) && serverLevel.getBlockEntity(pos) == null && !(state.getDestroySpeed(serverLevel, pos) < 0.0F) && serverLevel.destroyBlock(pos, true, this)) {
                  ++broken;
               }
            }

            return;
         }
      }

   }

   private boolean blocksChargePath(Vec3 nextPosition) {
      Level pathBox$t = this.level();
      if (!(pathBox$t instanceof ServerLevel serverLevel)) {
         return false;
      } else {
         AABB pathBox = this.getBoundingBox().expandTowards(nextPosition.subtract(this.position())).inflate(1.25D, 1.25D, 1.25D);

         for(BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(pathBox.minX, pathBox.minY, pathBox.minZ), BlockPos.containing(pathBox.maxX, pathBox.maxY, pathBox.maxZ))) {
            BlockState state = serverLevel.getBlockState(pos);
            if (!state.isAir() && (state.is(AntarchyTags.Blocks.HERCULES_BEETLE_CHARGE_IMMUNE_BLOCKS) || serverLevel.getBlockEntity(pos) != null || state.getDestroySpeed(serverLevel, pos) < 0.0F)) {
               return true;
            }
         }

         return false;
      }
   }

   private boolean isHerculesBeetleGriefingEnabled(ServerLevel level) {
      return level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)   /* GROID: and Antarchy's own beetle-griefing rule, not ported */;
   }

   private void broadcastImpactShake(ServerLevel level) {
      for(ServerPlayer player : level.players()) {
         if (player.distanceToSqr(this) <= 2304.0D) {
            AntarchyNetwork.sendToPlayer(player, new HerculesBeetleImpactShakePayload(25));
         }
      }

   }

   public void setRiderJumpPressed(boolean riderJumpPressed) {
      this.riderJumpPressed = riderJumpPressed;
   }

   public int getMountedCharge() {
      return this.entityData.get(MOUNTED_CHARGE);
   }

   public void handleMountedRegularAttack(ServerPlayer player) {
      if (this.canPlayerControl(player) && this.attackCooldown <= 0 && !this.isKnockedDown() && !this.isInBusyAnimation() && this.chargeTicksRemaining <= 0) {
         LivingEntity target = this.findFrontTarget(6.0D, 3.0D);
         this.startRegularAttack(this.isFlying(), target);
      }
   }

   public void toggleMountedFlight(ServerPlayer player) {
      if (this.canPlayerControl(player) && !this.isKnockedDown() && this.chargeTicksRemaining <= 0 && !this.isInBusyAnimation()) {
         if (this.isFlying()) {
            this.stopMountedFlight();
         } else {
            this.startMountedFlight();
         }
      }
   }

   public void startMountedCharge(ServerPlayer player) {
      if (this.canPlayerControl(player) && this.chargeCooldown <= 0 && !this.isKnockedDown() && !this.isInBusyAnimation() && this.chargeTicksRemaining <= 0) {
         this.mountedChargeActive = true;
      } else {
         this.resetMountedChargeState();
      }
   }

   public void releaseMountedCharge(ServerPlayer player) {
      if (!this.canPlayerControl(player)) {
         this.resetMountedChargeState();
      } else if (this.mountedChargeActive) {
         int clamped = Mth.clamp(this.mountedChargeTicks, 0, 40);
         this.resetMountedChargeState();
         if (this.chargeCooldown <= 0 && !this.isKnockedDown() && !this.isInBusyAnimation() && this.chargeTicksRemaining <= 0 && clamped > 0) {
            int duration = 40 + Mth.floor(160.0F * ((float)clamped / 40.0F));
            this.startCharge(player.getLookAngle(), duration, true);
         }
      }
   }

   private boolean canPlayerControl(ServerPlayer player) {
      return this.isTame() && this.hasSaddle() && player.getVehicle() == this && this.getControllingPassenger() == player;
   }

   public boolean isControlledByLocalInstance() {
      return this.level().isClientSide && this.isChargeAnimationActive() ? false : super.isControlledByLocalInstance();
   }

   private boolean isChargeAnimationActive() {
      int state = this.getAnimationState();
      return state == 6 || state == 7;
   }

   public @Nullable LivingEntity getControllingPassenger() {
      if (this.isTame() && this.hasSaddle()) {
         Entity passenger = this.getFirstPassenger();
         LivingEntity var10000;
         if (passenger instanceof LivingEntity) {
            LivingEntity living = (LivingEntity)passenger;
            var10000 = living;
         } else {
            var10000 = null;
         }

         return var10000;
      } else {
         return null;
      }
   }

   protected void positionRider(Entity passenger, Entity.MoveFunction moveFunction) {
      if (this.hasPassenger(passenger)) {
         Vec3 localForward = this.toLocalPlane(this.getLookAngle());
         Vec3 forward = localForward.lengthSqr() > 1.0E-4D ? this.toWorld(localForward.normalize()) : this.toWorld(0.0D, 0.0D, 1.0D);
         boolean mountedFlightPose = this.isFlying();
         double yOffset = mountedFlightPose ? 5.3D : 3.0D;
         double forwardOffset = mountedFlightPose ? 2.2D : 1.25D;
         if (!this.isFlying()) {
            yOffset -= 0.25D;
            forwardOffset += 0.25D;
         }

         Vec3 seatOffset = forward.scale(forwardOffset).add(this.toWorld(0.0D, yOffset, 0.0D));
         moveFunction.accept(passenger, this.getX() + seatOffset.x, this.getY() + seatOffset.y, this.getZ() + seatOffset.z);
      }

   }

   public boolean canAddPassenger(Entity passenger) {
      return this.getPassengers().isEmpty();
   }

   public void travel(Vec3 travelVector) {
      LivingEntity riddenInput$t = this.getControllingPassenger();
      if (riddenInput$t instanceof Player rider) {
         if (this.isVehicle() && !this.isKnockedDown()) {
            this.setYRot(rider.getYHeadRot());
            this.yBodyRot = this.getYRot();
            this.yHeadRot = this.getYRot();
            Vec3 riddenInput = this.getRiddenInput(rider, travelVector);
            this.setSpeed(this.getRiddenSpeed(rider));
            if (!this.isFlying()) {
               super.travel(new Vec3(riddenInput.x, travelVector.y, riddenInput.z));
               if (Math.abs(rider.zza) < 0.05F && Math.abs(rider.xxa) < 0.05F && this.onGround()) {
                  Vec3 dampedMotion = this.toLocal(this.getDeltaMovement());
                  this.setDeltaMovement(this.toWorld(dampedMotion.x * 0.6D, dampedMotion.y, dampedMotion.z * 0.6D));
               }
            } else {
               Vec3 motion = this.toLocal(this.getDeltaMovement());
               this.moveRelative(this.getSpeed(), new Vec3(riddenInput.x, 0.0D, riddenInput.z));
               Vec3 moved = this.toLocal(this.getDeltaMovement());
               motion = new Vec3(moved.x, motion.y + riddenInput.y, moved.z);
               this.setDeltaMovement(this.toWorld(motion));
               this.move(MoverType.SELF, this.getDeltaMovement());
            }

            return;
         }
      }

      super.travel(travelVector);
   }

   public boolean doHurtTarget(Entity target) {
      if (this.attackCooldown <= 0 && !this.isKnockedDown()) {
         if (target instanceof LivingEntity) {
            LivingEntity livingTarget = (LivingEntity)target;
            this.startRegularAttack(this.isFlying(), livingTarget);
            return true;
         } else {
            return super.doHurtTarget(target);
         }
      } else {
         return false;
      }
   }

   public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
      return false;
   }

   public boolean isInWall() {
      return false;
   }

   protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
   }

   public boolean isFlying() {
      return this.entityData.get(FLYING);
   }

   public float maxUpStep() {
      return this.isFlying() ? 0.6F : 1.5F;
   }

   public EntityDimensions getDimensions(Pose pose) {
      return DEFAULT_DIMENSIONS;
   }

   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return false;
   }

   public boolean canAttack(LivingEntity target) {
      if (target instanceof Player player) {
         if (this.isTame() && this.isOwnedBy(player)) {
            return false;
         } else {
            return !player.isCreative() && !player.isSpectator() && super.canAttack(target);
         }
      } else {
         return super.canAttack(target);
      }
   }

   private boolean canHarm(@Nullable LivingEntity target) {
      if (target != null && target.isAlive() && target != this && target != this.getControllingPassenger()) {
         if (target instanceof Player) {
            Player player = (Player)target;
            if (this.isTame() && this.isOwnedBy(player)) {
               return false;
            } else {
               return !player.isCreative() && !player.isSpectator();
            }
         } else {
            return target.canBeSeenAsEnemy();
         }
      } else {
         return false;
      }
   }

   private void lookInDirection(Vec3 direction) {
      Vec3 localDirection = this.toLocalPlane(direction);
      if (!(localDirection.lengthSqr() <= 1.0E-4D)) {
         float yaw = (float)(Mth.atan2(localDirection.z, localDirection.x) * (180D / Math.PI)) - 90.0F;
         this.setYRot(yaw);
         this.yBodyRot = yaw;
         this.yHeadRot = yaw;
         this.setYHeadRot(yaw);
      }
   }

   private @Nullable LivingEntity findNearbyLivingEntity(UUID uuid) {
      Level entity$t = this.level();
      if (entity$t instanceof ServerLevel serverLevel) {
         Entity entity = serverLevel.getEntity(uuid);
         LivingEntity var10000;
         if (entity instanceof LivingEntity living) {
            var10000 = living;
         } else {
            var10000 = null;
         }

         return var10000;
      } else {
         return null;
      }
   }

   private List<LivingEntity> getFrontTargets(double range, double inflation) {
      AABB box = this.getBoundingBox().expandTowards(this.getLookAngle().scale(range)).inflate(inflation);
      Vec3 forward = this.toLocalPlane(this.getLookAngle());
      return this.level().getEntitiesOfClass(LivingEntity.class, box, this::canHarm).stream().filter((entity) -> {
         Vec3 toTarget = this.toLocalPlane(entity.position().subtract(this.position()));
         if (!(forward.lengthSqr() < 1.0E-4D) && !(toTarget.lengthSqr() < 1.0E-4D)) {
            return forward.normalize().dot(toTarget.normalize()) >= 0.15D;
         } else {
            return true;
         }
      }).toList();
   }

   private GravityDirection gravityDirection() {
      return GravityApi.getGravityDirection(this);
   }

   private Vec3 toLocal(Vec3 worldVector) {
      return GravityRotationUtil.vecWorldToPlayer(worldVector, this.gravityDirection());
   }

   private Vec3 toWorld(Vec3 localVector) {
      return GravityRotationUtil.vecPlayerToWorld(localVector, this.gravityDirection());
   }

   private Vec3 toWorld(double x, double y, double z) {
      return GravityRotationUtil.vecPlayerToWorld(x, y, z, this.gravityDirection());
   }

   private Vec3 toLocalPlane(Vec3 worldVector) {
      Vec3 local = this.toLocal(worldVector);
      return new Vec3(local.x, 0.0D, local.z);
   }

   private @Nullable LivingEntity findFrontTarget(double range, double inflation) {
      List<LivingEntity> targets = this.getFrontTargets(range, inflation);
      return targets.isEmpty() ? null : (LivingEntity)targets.get(0);
   }

   private boolean shouldShowBossBar() {
      return !this.isTame();
   }

   public void startSeenByPlayer(ServerPlayer player) {
      super.startSeenByPlayer(player);
      if (this.shouldShowBossBar()) {
         this.bossEvent.addPlayer(player);
      }

   }

   public void stopSeenByPlayer(ServerPlayer player) {
      super.stopSeenByPlayer(player);
      this.bossEvent.removePlayer(player);
   }

   public void setCustomName(@Nullable Component name) {
      super.setCustomName(name);
      this.bossEvent.setName(this.getDisplayName());
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putBoolean("Saddled", this.hasSaddle());
      tag.putBoolean("KnockedDown", this.isKnockedDown());
      tag.putBoolean("Flying", this.isFlying());
      tag.putInt("AnimationState", this.getAnimationState());
      tag.putInt("ChargeCooldown", this.chargeCooldown);
      tag.putInt("AttackCooldown", this.attackCooldown);
      tag.putBoolean("CombatCryDone", this.combatCryDone);
      tag.putBoolean("GlimmerEcho", this.isGlimmerEcho());
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.setSaddled(tag.getBoolean("Saddled"));
      this.setKnockedDown(tag.getBoolean("KnockedDown"));
      this.setFlying(tag.getBoolean("Flying"));
      this.setAnimationState(tag.contains("AnimationState") ? tag.getInt("AnimationState") : 0);
      this.chargeCooldown = tag.getInt("ChargeCooldown");
      this.attackCooldown = tag.getInt("AttackCooldown");
      this.combatCryDone = tag.getBoolean("CombatCryDone");
      this.setGlimmerEcho(tag.getBoolean("GlimmerEcho"));
      if (this.isChargeAnimationActive()) {
         this.setAnimationState(this.isFlying() ? 2 : 0);
      }

      if (this.isKnockedDown() && this.getAnimationState() != 9) {
         this.setAnimationState(9);
      }

   }

   protected SoundEvent getAmbientSound() {
      return this.isKnockedDown() ? null : (SoundEvent)AntarchySoundEvents.HERCULES_BEETLE_IDLE.get();
   }

   protected SoundEvent getHurtSound(DamageSource damageSource) {
      return (SoundEvent)AntarchySoundEvents.HERCULES_BEETLE_HURT.get();
   }

   protected SoundEvent getDeathSound() {
      return (SoundEvent)AntarchySoundEvents.HERCULES_BEETLE_HURT.get();
   }

   protected float getSoundVolume() {
      return 1.3F;
   }

   protected void playStepSound(BlockPos pos, BlockState state) {
      this.playSound(SoundEvents.RAVAGER_STEP, 0.28F, 0.92F);
   }

   private void tickMountedCharge() {
      if (!this.level().isClientSide) {
         LivingEntity var2 = this.getControllingPassenger();
         if (var2 instanceof ServerPlayer) {
            ServerPlayer player = (ServerPlayer)var2;
            if (this.canPlayerControl(player)) {
               if (!this.mountedChargeActive) {
                  if (this.getMountedCharge() != 0) {
                     this.entityData.set(MOUNTED_CHARGE, 0);
                  }

                  return;
               }

               if (this.chargeCooldown <= 0 && !this.isKnockedDown() && !this.isInBusyAnimation() && this.chargeTicksRemaining <= 0) {
                  this.mountedChargeTicks = Math.min(this.mountedChargeTicks + 1, 40);
                  this.entityData.set(MOUNTED_CHARGE, Mth.floor((float)this.mountedChargeTicks / 40.0F * 100.0F));
                  return;
               }

               this.resetMountedChargeState();
               return;
            }
         }

         this.resetMountedChargeState();
      }
   }

   private void resetMountedChargeState() {
      this.mountedChargeActive = false;
      this.mountedChargeTicks = 0;
      if (this.getMountedCharge() != 0) {
         this.entityData.set(MOUNTED_CHARGE, 0);
      }

   }

   public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
      return null;
   }

   public boolean canBeLeashed(Player player) {
      return this.isTame() && super.canBeLeashed(player);
   }

   private final class HerculesCombatGoal extends Goal {
      private static final int REPATH_INTERVAL_TICKS = 4;
      private static final int REPATH_FAILURE_INTERVAL_TICKS = 10;
      private static final double REPATH_TARGET_MOVED_SQR = 1.0D;
      private long nextRepathTick;
      private boolean lastRepathStarted;
      private boolean lastRepathFlying;
      private Vec3 lastRepathTargetPos = Vec3.ZERO;

      HerculesCombatGoal() {
         this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
      }

      public void start() {
         this.nextRepathTick = 0L;
      }

      private void repathToTarget(LivingEntity target) {
         boolean flying = HerculesBeetleEntity.this.isFlying();
         long gameTime = HerculesBeetleEntity.this.level().getGameTime();
         boolean targetMoved = target.position().distanceToSqr(this.lastRepathTargetPos) > 1.0D;
         boolean movedSinceSuccess = targetMoved && this.lastRepathStarted;
         if (gameTime >= this.nextRepathTick || movedSinceSuccess || flying != this.lastRepathFlying) {
            this.lastRepathStarted = HerculesBeetleEntity.this.getNavigation().moveTo(target, flying ? 1.2D : 1.0D);
            this.lastRepathFlying = flying;
            this.lastRepathTargetPos = target.position();
            this.nextRepathTick = gameTime + (long)(this.lastRepathStarted ? 4 : 10);
         }
      }

      public boolean canUse() {
         return !HerculesBeetleEntity.this.isKnockedDown() && !HerculesBeetleEntity.this.isLeashed() && !HerculesBeetleEntity.this.isVehicle() && HerculesBeetleEntity.this.getTarget() != null && HerculesBeetleEntity.this.canAttack(HerculesBeetleEntity.this.getTarget());
      }

      public boolean canContinueToUse() {
         LivingEntity target = HerculesBeetleEntity.this.getTarget();
         return target != null && target.isAlive() && !HerculesBeetleEntity.this.isKnockedDown() && !HerculesBeetleEntity.this.isLeashed() && !HerculesBeetleEntity.this.isVehicle() && HerculesBeetleEntity.this.canAttack(target);
      }

      public void tick() {
         LivingEntity target = HerculesBeetleEntity.this.getTarget();
         if (target != null) {
            if (!HerculesBeetleEntity.this.canAttack(target)) {
               HerculesBeetleEntity.this.setTarget((LivingEntity)null);
               HerculesBeetleEntity.this.getNavigation().stop();
            } else {
               HerculesBeetleEntity.this.getLookControl().setLookAt(target, 30.0F, 20.0F);
               if (!HerculesBeetleEntity.this.combatCryDone && HerculesBeetleEntity.this.cryCooldown <= 0 && !HerculesBeetleEntity.this.isInBusyAnimation()) {
                  HerculesBeetleEntity.this.startCry();
               } else if (!HerculesBeetleEntity.this.isInBusyAnimation() && HerculesBeetleEntity.this.chargeTicksRemaining <= 0) {
                  double distanceSqr = HerculesBeetleEntity.this.distanceToSqr(target);
                  double verticalDelta = Math.abs(target.getY() - HerculesBeetleEntity.this.getY());
                  if (HerculesBeetleEntity.this.isFlying() || !(verticalDelta > 5.0D) && !(HerculesBeetleEntity.this.fallDistance > 4.0F)) {
                     if (HerculesBeetleEntity.this.isFlying() && HerculesBeetleEntity.this.onGround() && distanceSqr < 25.0D && verticalDelta < 1.5D) {
                        HerculesBeetleEntity.this.requestFlightStop();
                     }
                  } else {
                     HerculesBeetleEntity.this.requestFlightStart();
                  }

                  // GROID: the brain picks (bite, charge, horn lift, gale, drop); otherwise it closes in
                  if (HerculesBeetleEntity.this.brain.busy() || !HerculesBeetleEntity.this.brain.act(target)) {
                     if (!HerculesBeetleEntity.this.brain.busy()) this.repathToTarget(target);
                  }
               } else {
                  this.nextRepathTick = 0L;
               }
            }
         }
      }
   }
}
