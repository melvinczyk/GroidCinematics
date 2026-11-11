package com.groid.cinematics.added.antarchy.entity;

import com.groid.cinematics.added.antarchy.config.AntarchySettings;
import com.groid.cinematics.added.antarchy.AntarchySoundEvents;
import com.groid.cinematics.added.antarchy.AntarchyTags;
import com.groid.cinematics.added.antarchy.glimmerecho.GlimmerEcho;
import com.groid.cinematics.added.antarchy.glimmerecho.GlimmerEchoes;
import java.util.EnumSet;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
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

public class MantisEntity extends Monster implements GeoEntity, GlimmerEcho, com.groid.cinematics.added.antarchy.brain.BrainBoss {
   private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");
   private static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop("walk");
   private static final RawAnimation FLY_ANIM = RawAnimation.begin().thenLoop("fly");
   private static final RawAnimation ATTACK_ANIM = RawAnimation.begin().thenPlay("attack");
   private static final RawAnimation FLY_ATTACK_ANIM = RawAnimation.begin().thenPlay("flyattack");
   protected static final int ANIM_IDLE = 0;
   protected static final int ANIM_WALK = 1;
   protected static final int ANIM_FLY = 2;
   protected static final int ANIM_ATTACK = 3;
   protected static final int ANIM_FLY_ATTACK = 4;
   protected static final int ANIM_CATCH = 5;
   private static final int ANIM_TRANSITION_TICKS = 3;
   private static final double CATCH_ANIM_SPEED = 0.3D;
   private static final int AIRBORNE_FLY_ANIM_TICKS = 8;
   private static final double OWNED_MINION_COMBAT_SPEED = 0.94D;
   private static final int OWNED_MINION_SLOWNESS_TICKS = 30;
   private static final double MINION_RING_RADIUS = 7.0D;
   private static final String ALPHA_OWNER_KEY = "AlphaOwner";
   private static final int DEFAULT_UNSEEN_MEMORY_TICKS = 60;
   private static final int ALPHA_OWNER_CHECK_INTERVAL_TICKS = 20;
   private static final int ALPHA_OWNER_MISSING_LIMIT_TICKS = 600;
   private static final double ALPHA_OWNER_MAX_DISTANCE = 96.0D;
   private static final double WANDER_SPEED = 0.48D;
   private static final double COMBAT_SPEED = 0.75D;
   private static final int ATTACK_ANIM_TICKS = 20;
   private static final int ATTACK_COMMIT_REMAINING_TICKS = 14;
   private static final int ATTACK_HIT_REMAINING_TICKS = 10;
   private static final int ATTACK_COOLDOWN_TICKS = 8;
   private static final double ATTACK_START_RANGE = 4.25D;
   private static final double ATTACK_HIT_REACH = 5.25D;
   private static final double ATTACK_HALF_WIDTH = 2.6D;
   private static final double ATTACK_VERTICAL_TOLERANCE = 3.0D;
   private static final float WINDUP_TURN_RATE = 18.0F;
   private static final EntityDataAccessor<Integer> ANIMATION_STATE = SynchedEntityData.defineId(MantisEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> GLIMMER_ECHO = SynchedEntityData.defineId(MantisEntity.class, EntityDataSerializers.BOOLEAN);
   private static final int BASE_XP_REWARD = 12;
   private static final String GLIMMER_ECHO_OWNER_KEY = "GlimmerEchoOwner";
   private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
   protected int attackAnimationTicks;
   protected int attackCooldownTicks;
   protected int flyBurstTicks;
   protected int flyCooldownTicks;
   protected @Nullable LivingEntity committedAttackTarget;
   protected float committedAttackYaw;
   protected boolean attackDamageApplied;
   protected boolean attackStartedInFlight;
   private int configSyncTicks;
   private @Nullable UUID glimmerEchoOwner;
   private @Nullable UUID alphaOwner;
   private @Nullable Entity cachedAlpha;   // GROID: the Alpha Mantis (its leader) is not ported: never set
   private int airborneTicks;
   private int lastControllerState = 0;
   private int missingOwnerTicks;

   // GROID: its mind (MantisBrain, docs/ANTARCHY_OVERHAUL.md) and its clips, on their own controller
   final MantisBrain brain = new MantisBrain(this);
   private static final software.bernie.geckolib.core.animation.RawAnimation FEINT_ANIM = software.bernie.geckolib.core.animation.RawAnimation.begin().thenPlay("feint");
   private static final software.bernie.geckolib.core.animation.RawAnimation CATCH_ANIM = software.bernie.geckolib.core.animation.RawAnimation.begin().thenPlay("catch");
   private static final software.bernie.geckolib.core.animation.RawAnimation DISPLAY_ANIM = software.bernie.geckolib.core.animation.RawAnimation.begin().thenPlay("display");

   public MantisEntity(EntityType<? extends MantisEntity> entityType, Level level) {
      super(entityType, level);
      this.setNoGravity(false);
      this.setPathfindingMalus(BlockPathTypes.WATER, -1.0F);
      this.setPathfindingMalus(BlockPathTypes.WATER_BORDER, 16.0F);
      this.setPathfindingMalus(BlockPathTypes.LEAVES, -1.0F);
      this.setPathfindingMalus(BlockPathTypes.FENCE, -1.0F);
      this.xpReward = 12;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, AntarchySettings.mantisHealth()).add(Attributes.ATTACK_DAMAGE, AntarchySettings.mantisAttackDamage()).add(Attributes.MOVEMENT_SPEED, AntarchySettings.mantisMovementSpeed()).add(Attributes.FLYING_SPEED, AntarchySettings.mantisFlyingSpeed()).add(Attributes.FOLLOW_RANGE, 32.0D).add(Attributes.ARMOR, 4.0D);
   }

   public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnReason, @Nullable SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
      ConfiguredMobSpawnUtil.applyConfiguredHealth(this, this.configuredMaxHealth());
      this.syncConfiguredAttributes(false);
      return super.finalizeSpawn(level, difficulty, spawnReason, spawnData, dataTag);
   }

   public static boolean canSpawn(EntityType<MantisEntity> entityType, ServerLevelAccessor level, MobSpawnType spawnReason, BlockPos pos, RandomSource random) {
      if (spawnReason != MobSpawnType.SPAWN_EGG && spawnReason != MobSpawnType.SPAWNER && spawnReason != MobSpawnType.COMMAND) {
         if (level.getDifficulty() == Difficulty.PEACEFUL) {
            return false;
         } else if (spawnReason != MobSpawnType.NATURAL) {
            return false;
         } else {
            boolean atSurface = level.getHeightmapPos(Types.MOTION_BLOCKING_NO_LEAVES, pos).getY() <= pos.getY();
            boolean hasFloorClearance = level.isEmptyBlock(pos.above());
            boolean hasCeilingClearance = level.isEmptyBlock(pos.below());
            boolean floorSupport = level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP) && !(level.getBlockState(pos.below()).getBlock() instanceof LeavesBlock);
            boolean ceilingSupport = level.getBlockState(pos.above()).isFaceSturdy(level, pos.above(), Direction.DOWN) && !(level.getBlockState(pos.above()).getBlock() instanceof LeavesBlock);
            boolean posOpen = level.isEmptyBlock(pos) && (hasFloorClearance || hasCeilingClearance) && level.getFluidState(pos).isEmpty();
            boolean onSolidGround = floorSupport || ceilingSupport;
            if (posOpen && onSolidGround) {
               boolean ignoreLightLevel = AntarchySettings.mantisIgnoreLightLevel();
               if (level.getLevel().isDay() && level.getBiome(pos).is(AntarchyTags.Biomes.MANTIS_OVERWORLD_SPAWN_BIOMES)) {
                  return atSurface && level.canSeeSky(pos) && hasNearbyMantisCapacity(level, pos);
               } else if (level.getLevel().isNight() && level.getBiome(pos).is(AntarchyTags.Biomes.MANTIS_SPAWN_BIOMES)) {
                  return atSurface && (ignoreLightLevel || Monster.checkMonsterSpawnRules(entityType, level, spawnReason, pos, random)) && hasNearbyMantisCapacity(level, pos);
               } else {
                  return false;
               }
            } else {
               return false;
            }
         }
      } else {
         return true;
      }
   }

   private static boolean hasNearbyMantisCapacity(ServerLevelAccessor level, BlockPos pos) {
      return level.getLevel().getEntitiesOfClass(MantisEntity.class, (new AABB(pos)).inflate(64.0D), Entity::isAlive).size() < 4;
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(ANIMATION_STATE, 0);
      this.entityData.define(GLIMMER_ECHO, false);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(1, new FloatGoal(this));
      this.goalSelector.addGoal(2, this.createCombatGoal());
      this.goalSelector.addGoal(3, this.createIdleStrollGoal());
      HurtByTargetGoal hurtByTargetGoal = new HurtByTargetGoal(this, new Class[0]);
      hurtByTargetGoal.setUnseenMemoryTicks(this.targetUnseenMemoryTicks());
      this.targetSelector.addGoal(1, hurtByTargetGoal);
      NearestAttackableTargetGoal<Player> playerTargetGoal = new NearestAttackableTargetGoal<>(this, Player.class, 5, true, false, (Predicate)null);
      playerTargetGoal.setUnseenMemoryTicks(this.targetUnseenMemoryTicks());
      this.targetSelector.addGoal(2, playerTargetGoal);
   }

   protected Goal createCombatGoal() {
      return new MantisEntity.MantisCombatGoal();
   }

   protected int targetUnseenMemoryTicks() {
      return 60;
   }

   protected WaterAvoidingRandomStrollGoal createIdleStrollGoal() {
      return new WaterAvoidingRandomStrollGoal(this, 0.48D);
   }

   protected PathNavigation createNavigation(Level level) {
      GroundPathNavigation navigation = new GroundPathNavigation(this, level);
      navigation.setCanOpenDoors(false);
      navigation.setCanPassDoors(true);
      navigation.setCanFloat(true);
      return navigation;
   }

   // ---- GROID: the brain's hands (MantisBrain)

   @Override
   public java.util.Set<String> moveNames() {
      return this.brain.moveNames();
   }

   @Override
   public boolean forceMove(String name) {
      return this.brain.force(name);
   }

   @Override
   public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
      float pre = this.getHealth();
      boolean hurt = super.hurt(source, amount);
      if (hurt && !this.level().isClientSide) this.brain.hurt(source, Math.max(0.0F, pre - this.getHealth()));
      return hurt;
   }

   boolean brainCanStrike(@Nullable LivingEntity t) {
      return t != null && this.attackAnimationTicks <= 0 && this.canBeginCommittedAttack(t);
   }

   void brainStrike(@Nullable LivingEntity t) {
      if (t != null) this.beginCommittedAttack(t);
   }

   void brainClip(String name) {
      this.triggerAnim("brain_action", name);
   }

   void brainStop() {
      this.getNavigation().stop();
   }

   void brainYaw(float yaw) {
      this.setYRot(yaw);
      this.setYHeadRot(yaw);
      this.yBodyRot = yaw;
   }

   void brainFace(Vec3 at, float max) {
      Vec3 d = at.subtract(this.position());
      if (d.horizontalDistanceSqr() > 1.0E-4D) this.brainYaw(this.approachYaw(this.getYRot(), (float)(Mth.atan2(d.z, d.x) * (180D / Math.PI)) - 90.0F, max));
   }

   net.minecraft.world.damagesource.DamageSource brainDamage() {
      return this.damageSources().mobAttack(this);
   }

   float brainAttackDamage() {
      return (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE);
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController<>(this, "brain_action", 2, state -> software.bernie.geckolib.core.object.PlayState.STOP).triggerableAnim("feint", FEINT_ANIM)
            .triggerableAnim("catch", CATCH_ANIM).triggerableAnim("display", DISPLAY_ANIM));
      controllers.add(new AnimationController[]{new AnimationController(this, "main_controller", 3, this::mainAnimController)});
   }

   private PlayState mainAnimController(AnimationState<MantisEntity> state) {
      int animationState = this.getAnimationState();
      AnimationController<MantisEntity> controller = state.getController();
      controller.setAnimationSpeed(animationState == 5 ? 0.3D : 1.0D);
      if (this.lastControllerState == 5 && animationState == 3) {
         controller.forceAnimationReset();
      }

      this.lastControllerState = animationState;
      PlayState var10000;
      switch (animationState) {
         case 1:
            var10000 = state.setAndContinue(WALK_ANIM);
            break;
         case 2:
            var10000 = state.setAndContinue(FLY_ANIM);
            break;
         case 3:
         case 5:
            var10000 = state.setAndContinue(ATTACK_ANIM);
            break;
         case 4:
            var10000 = state.setAndContinue(FLY_ATTACK_ANIM);
            break;
         default:
            var10000 = state.setAndContinue(IDLE_ANIM);
      }

      return var10000;
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.geoCache;
   }

   public boolean isGlimmerEcho() {
      return this.entityData.get(GLIMMER_ECHO);
   }

   public void setGlimmerEcho(boolean glimmerEcho) {
      this.entityData.set(GLIMMER_ECHO, glimmerEcho);
      this.xpReward = glimmerEcho ? 0 : 12;
   }

   public void setGlimmerEchoOwner(@Nullable UUID owner) {
      this.glimmerEchoOwner = owner;
   }

   public void setAlphaOwner(Entity owner) {
      this.alphaOwner = owner.getUUID();
      this.cachedAlpha = owner;
      this.xpReward = 0;
   }

   public boolean isOwnedBy(UUID owner) {
      return owner.equals(this.alphaOwner);
   }

   public void dismissFromAlpha() {
      Level var2 = this.level();
      if (var2 instanceof ServerLevel serverLevel) {
         serverLevel.sendParticles(GlimmerEchoes.particle(this, ParticleTypes.POOF), this.getX(), this.getY() + (double)this.getBbHeight() * 0.5D, this.getZ(), 10, (double)this.getBbWidth() * 0.4D, (double)this.getBbHeight() * 0.3D, (double)this.getBbWidth() * 0.4D, 0.02D);
      }

      this.discard();
   }

   protected Component getTypeName() {
      return (Component)(this.isGlimmerEcho() ? Component.translatable("entity.antarchy.mantis.glimmer") : super.getTypeName());
   }

   protected ResourceLocation getDefaultLootTable() {
      return !this.isGlimmerEcho() && this.alphaOwner == null ? super.getDefaultLootTable() : BuiltInLootTables.EMPTY;
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putBoolean("GlimmerEcho", this.isGlimmerEcho());
      if (this.glimmerEchoOwner != null) {
         tag.putUUID("GlimmerEchoOwner", this.glimmerEchoOwner);
      }

      if (this.alphaOwner != null) {
         tag.putUUID("AlphaOwner", this.alphaOwner);
      }

   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.setGlimmerEcho(tag.getBoolean("GlimmerEcho"));
      this.glimmerEchoOwner = tag.hasUUID("GlimmerEchoOwner") ? tag.getUUID("GlimmerEchoOwner") : null;
      this.alphaOwner = tag.hasUUID("AlphaOwner") ? tag.getUUID("AlphaOwner") : null;
      if (this.alphaOwner != null) {
         this.xpReward = 0;
      }

   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide) {
         if (this.isDeadOrDying()) {
            if (this.attackAnimationTicks > 0) {
               this.finishCommittedAttack();
            }

            this.flyBurstTicks = 0;
            this.setNoGravity(false);
            this.updateAnimationState();
            return;
         }

         if (this.isGlimmerEcho()) {
            GlimmerEchoes.tickAmbient(this, 8, 2);
            if (GlimmerEchoes.tickOwnedSummon(this, this.glimmerEchoOwner)) {
               return;
            }
         }

         if (this.alphaOwner != null && this.tickCount % 20 == 0 && this.tickAlphaOwner()) {
            return;
         }

         if (this.configSyncTicks-- <= 0) {
            this.configSyncTicks = 20;
            this.syncConfiguredAttributes(true);
         }

         if (this.attackAnimationTicks > 0) {
            this.tickCommittedAttack();
            if (this.attackAnimationTicks > 0) {
               --this.attackAnimationTicks;
               if (this.attackAnimationTicks <= 0) {
                  this.finishCommittedAttack();
                  this.attackCooldownTicks = this.committedAttackCooldownTicks();
               }
            }
         }

         if (this.attackCooldownTicks > 0) {
            --this.attackCooldownTicks;
         }

         if (this.flyBurstTicks > 0) {
            --this.flyBurstTicks;
            if (this.flyBurstTicks % 16 == 0) {
               this.playSound((SoundEvent)AntarchySoundEvents.MANTIS_FLY_LOOP.get(), 0.45F, 0.95F + this.random.nextFloat() * 0.1F);
            }
         }

         if (this.flyCooldownTicks > 0) {
            --this.flyCooldownTicks;
         }

         LivingEntity target = this.getTarget();
         this.brain.tick(target);
         if (this.brain.busy()) this.brain.tickMove(target);     // GROID: a brain move has the body
         if (target != null && target.isAlive()) {
            this.onActiveTarget(target);
            this.getLookControl().setLookAt(target, 30.0F, 30.0F);
         } else if (this.shouldStartFlightBurst()) {
            this.startFlightBurst();
         }

         this.airborneTicks = this.onGround() ? 0 : this.airborneTicks + 1;
         this.setNoGravity(this.isFlyingNow() || this.isHoldingAirborne());
         this.updateAnimationState();
      }

      this.updateFlightRotation();
   }

   public boolean doHurtTarget(Entity target) {
      if (target instanceof LivingEntity livingTarget) {
         if (this.canBeginCommittedAttack(livingTarget)) {
            this.beginCommittedAttack(livingTarget);
            return true;
         }
      }

      return false;
   }

   protected SoundEvent getAmbientSound() {
      return (SoundEvent)AntarchySoundEvents.MANTIS_AMBIENT.get();
   }

   protected SoundEvent getHurtSound(DamageSource damageSource) {
      return (SoundEvent)AntarchySoundEvents.MANTIS_HURT.get();
   }

   protected SoundEvent getDeathSound() {
      return (SoundEvent)AntarchySoundEvents.MANTIS_HURT.get();
   }

   protected float getSoundVolume() {
      return 1.1F;
   }

   public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource damageSource) {
      return false;
   }

   public void setYBodyRot(float yBodyRot) {
      if (this.isFlyingNow()) {
         this.setYRot(yBodyRot);
      }

      super.setYBodyRot(yBodyRot);
   }

   protected double getCombatSpeed() {
      return this.alphaOwner != null ? 0.94D : 0.75D;
   }

   protected boolean isHoldingAirborne() {
      return false;
   }

   protected int animationStateOverride() {
      return -1;
   }

   protected int attackCommitRemainingTicks() {
      return 14;
   }

   private boolean tickAlphaOwner() {
      if (this.alphaOwner != null) {
         Level owner$t = this.level();
         if (owner$t instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)owner$t;
            Entity owner = serverLevel.getEntity(this.alphaOwner);
            if (owner == null) {
               this.cachedAlpha = null;
               this.missingOwnerTicks += 20;
               if (this.missingOwnerTicks < 600) {
                  return false;
               }

               this.dismissFromAlpha();
               return true;
            }

            this.missingOwnerTicks = 0;

            this.cachedAlpha = null;
            this.dismissFromAlpha();
            return true;
         }
      }

      return false;
   }

   private boolean mayPressAttack() {
      return true;   // GROID: no Alpha Mantis to hold its minions back
   }

   protected double configuredMaxHealth() {
      return AntarchySettings.mantisHealth();
   }

   protected double configuredAttackDamage() {
      return AntarchySettings.mantisAttackDamage() * (double)GlimmerEchoes.ownerDamageMultiplier(this, this.glimmerEchoOwner);
   }

   protected double configuredMovementSpeed() {
      return AntarchySettings.mantisMovementSpeed();
   }

   protected double configuredFlyingSpeed() {
      return AntarchySettings.mantisFlyingSpeed();
   }

   protected void onActiveTarget(LivingEntity target) {
   }

   protected boolean shouldStartFlightBurst() {
      return this.flyBurstTicks <= 0 && this.flyCooldownTicks <= 0 && this.onGround() && this.random.nextInt(180) == 0;
   }

   protected void stopFlightBurst() {
      this.flyBurstTicks = 0;
      this.flyCooldownTicks = 0;
      this.setNoGravity(false);
   }

   protected boolean isAttackLocked() {
      return this.attackAnimationTicks > 0 || this.brain.busy();
   }

   protected boolean canBeginCommittedAttack(LivingEntity target) {
      return !this.isAttackLocked() && this.attackCooldownTicks <= 0 && target.isAlive() && this.distanceToSqr(target) <= this.getAttackStartRange() * this.getAttackStartRange() && this.hasLineOfSight(target);
   }

   protected void beginCommittedAttack(LivingEntity target) {
      this.committedAttackTarget = target;
      this.committedAttackYaw = this.yBodyRot;
      this.attackAnimationTicks = 20;
      this.attackDamageApplied = false;
      this.attackStartedInFlight = this.isFlyingNow();
      this.getNavigation().stop();
      this.setAggressive(true);
      this.playSound((SoundEvent)AntarchySoundEvents.MANTIS_ATTACK.get(), 1.0F, 0.95F + this.random.nextFloat() * 0.1F);
   }

   protected int committedAttackCooldownTicks() {
      return !this.isGlimmerEcho() ? 8 : Math.max(1, (int)Math.round(8.0D * AntarchySettings.glimmerAlphaMantisCooldownMultiplier()));
   }

   protected void tickCommittedAttack() {
      this.getNavigation().stop();
      LivingEntity target = this.committedAttackTarget;
      if (target != null && target.isAlive() && target.level().equals(this.level())) {
         if (this.attackAnimationTicks > this.attackCommitRemainingTicks()) {
            this.faceTargetForAttack(target, 18.0F);
            this.committedAttackYaw = this.yBodyRot;
         } else {
            this.lockAttackYaw();
         }

         if (!this.attackDamageApplied && this.attackAnimationTicks == 10) {
            this.attackDamageApplied = true;
            if (this.canHitCommittedAttackTarget(target)) {
               this.applyCommittedAttackDamage(target);
            }
         }

      } else {
         this.finishCommittedAttack();
      }
   }

   protected void finishCommittedAttack() {
      this.attackAnimationTicks = 0;
      this.attackDamageApplied = false;
      this.attackStartedInFlight = false;
      this.committedAttackTarget = null;
   }

   protected boolean canHitCommittedAttackTarget(LivingEntity target) {
      if (target.isAlive() && this.hasLineOfSight(target)) {
         Vec3 forward = Vec3.directionFromRotation(0.0F, this.committedAttackYaw).normalize();
         Vec3 toTarget = target.position().subtract(this.position());
         double forwardDistance = toTarget.x * forward.x + toTarget.z * forward.z;
         if (!(forwardDistance < 0.0D) && !(forwardDistance > this.getAttackHitReach())) {
            double sideDistance = Math.abs(toTarget.x * forward.z - toTarget.z * forward.x);
            if (sideDistance > this.getAttackHalfWidth()) {
               return false;
            } else {
               double verticalDistance = Math.abs(target.getY() + (double)target.getBbHeight() * 0.5D - (this.getY() + (double)this.getBbHeight() * 0.5D));
               return verticalDistance <= this.getAttackVerticalTolerance();
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   protected boolean applyCommittedAttackDamage(LivingEntity target) {
      boolean hit = super.doHurtTarget(target);
      if (hit && this.alphaOwner != null) {
         target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 0), this);
      }

      return hit;
   }

   protected void faceTargetForAttack(LivingEntity target, float maxTurnDegrees) {
      double dx = target.getX() - this.getX();
      double dz = target.getZ() - this.getZ();
      if (!(dx * dx + dz * dz < 1.0E-4D)) {
         float targetYaw = (float)(Mth.atan2(dz, dx) * (180D / Math.PI)) - 90.0F;
         float yaw = this.approachYaw(this.getYRot(), targetYaw, maxTurnDegrees);
         this.setYRot(yaw);
         this.setYHeadRot(yaw);
         this.yBodyRot = yaw;
      }
   }

   protected float approachYaw(float currentYaw, float targetYaw, float maxTurnDegrees) {
      float delta = Mth.wrapDegrees(targetYaw - currentYaw);
      delta = Math.max(-maxTurnDegrees, Math.min(maxTurnDegrees, delta));
      return currentYaw + delta;
   }

   protected void lockAttackYaw() {
      this.setYRot(this.committedAttackYaw);
      this.setYHeadRot(this.committedAttackYaw);
      this.yBodyRot = this.committedAttackYaw;
   }

   private void startFlightBurst() {
      this.flyBurstTicks = 40 + this.random.nextInt(30);
      this.flyCooldownTicks = 160 + this.random.nextInt(80);
      Vec3 lift = Vec3.directionFromRotation(0.0F, this.random.nextFloat() * 360.0F).scale(0.18D);
      this.setNoGravity(true);
      this.setDeltaMovement(this.getDeltaMovement().add(lift.x, 0.28D, lift.z));
      this.navigation.stop();
   }

   private int getAnimationState() {
      return this.entityData.get(ANIMATION_STATE);
   }

   private void setAnimationState(int animationState) {
      if (this.entityData.get(ANIMATION_STATE) != animationState) {
         this.entityData.set(ANIMATION_STATE, animationState);
      }

   }

   private void updateAnimationState() {
      int override = this.animationStateOverride();
      if (override >= 0) {
         this.setAnimationState(override);
      } else if (this.attackAnimationTicks > 0) {
         this.setAnimationState(!this.attackStartedInFlight && !this.isFlyingNow() ? 3 : 4);
      } else {
         Vec3 velocity = this.getDeltaMovement();
         if (!this.isFlyingNow() && (this.airborneTicks < 8 || !(velocity.lengthSqr() > 1.0E-4D))) {
            if (this.onGround()) {
               this.setAnimationState(velocity.horizontalDistanceSqr() > 1.0E-4D ? 1 : 0);
            } else {
               this.setAnimationState(0);
            }
         } else {
            this.setAnimationState(2);
         }

      }
   }

   private void updateFlightRotation() {
      if (this.isFlyingNow()) {
         Vec3 motion = this.getDeltaMovement();
         if (!(motion.lengthSqr() < 1.0E-5D)) {
            double horizontal = Math.sqrt(motion.x * motion.x + motion.z * motion.z);
            this.setYRot((float)(Math.atan2(motion.z, motion.x) * (180D / Math.PI)) - 90.0F);
            this.setXRot((float)(-(Math.atan2(motion.y, horizontal) * (180D / Math.PI))));
            this.yBodyRot = this.getYRot();
            this.yHeadRot = this.getYRot();
         }
      }
   }

   private boolean isFlyingNow() {
      return this.flyBurstTicks > 0;
   }

   protected double getAttackStartRange() {
      return 4.25D;
   }

   protected double getAttackHitReach() {
      return 5.25D;
   }

   protected double getAttackHalfWidth() {
      return 2.6D;
   }

   protected double getAttackVerticalTolerance() {
      return 3.0D;
   }

   private void syncConfiguredAttributes(boolean rescaleCurrentHealth) {
      this.syncMaxHealth(this.configuredMaxHealth(), rescaleCurrentHealth);
      syncAttribute(this.getAttribute(Attributes.ATTACK_DAMAGE), this.configuredAttackDamage());
      syncAttribute(this.getAttribute(Attributes.MOVEMENT_SPEED), this.configuredMovementSpeed());
      syncAttribute(this.getAttribute(Attributes.FLYING_SPEED), this.configuredFlyingSpeed());
   }

   private static void syncAttribute(@Nullable AttributeInstance attributeInstance, double desiredValue) {
      if (attributeInstance != null && !(Math.abs(attributeInstance.getBaseValue() - desiredValue) < 1.0E-6D)) {
         attributeInstance.setBaseValue(desiredValue);
      }
   }

   private void syncMaxHealth(double desiredValue, boolean rescaleCurrentHealth) {
      AttributeInstance attributeInstance = this.getAttribute(Attributes.MAX_HEALTH);
      if (attributeInstance != null) {
         double previousValue = attributeInstance.getBaseValue();
         if (!(Math.abs(previousValue - desiredValue) < 1.0E-6D)) {
            attributeInstance.setBaseValue(desiredValue);
            if (!rescaleCurrentHealth) {
               this.setHealth(this.getMaxHealth());
            } else {
               float currentHealth = this.getHealth();
               float syncedHealth = previousValue > 0.0D ? (float)Mth.clamp((double)(currentHealth / (float)previousValue) * desiredValue, 0.0D, desiredValue) : (float)desiredValue;
               this.setHealth(syncedHealth);
            }
         }
      }
   }

   private final class MantisCombatGoal extends Goal {
      private int repathTicks;

      private MantisCombatGoal() {
         this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
      }

      public boolean canUse() {
         LivingEntity target = MantisEntity.this.getTarget();
         return target != null && target.isAlive();
      }

      public boolean canContinueToUse() {
         LivingEntity target = MantisEntity.this.getTarget();
         return MantisEntity.this.isAttackLocked() || target != null && target.isAlive();
      }

      public void start() {
         MantisEntity.this.setAggressive(true);
         this.repathTicks = 0;
      }

      public void stop() {
         if (!MantisEntity.this.isAttackLocked()) {
            MantisEntity.this.setAggressive(false);
            MantisEntity.this.getNavigation().stop();
         }

      }

      public void tick() {
         if (!MantisEntity.this.isAttackLocked()) {
            LivingEntity target = MantisEntity.this.getTarget();
            if (target != null && target.isAlive()) {
               Boolean watched = MantisEntity.this.brain.watched();
               if (MantisEntity.this.mayPressAttack() && MantisEntity.this.brain.act(target)) {
                  // GROID: the brain picked (strike, feint, catch, display)
               } else if (watched != null && watched && MantisEntity.this.mayPressAttack()) {
                  // GROID: watched, it holds still
                  MantisEntity.this.getNavigation().stop();
                  MantisEntity.this.getLookControl().setLookAt(target, 30.0F, 30.0F);
               } else if (watched != null && !watched && MantisEntity.this.mayPressAttack()) {
                  // GROID: not watched, it darts in
                  MantisEntity.this.getNavigation().moveTo(target, MantisEntity.this.getCombatSpeed() * 1.6D);
               } else {
                  MantisEntity.this.getLookControl().setLookAt(target, 30.0F, 30.0F);
                  if (--this.repathTicks <= 0) {
                     this.repathTicks = 4 + MantisEntity.this.random.nextInt(5);
                     if (MantisEntity.this.mayPressAttack()) {
                        MantisEntity.this.getNavigation().moveTo(target, MantisEntity.this.getCombatSpeed());
                     } else {
                        double angle = (double)MantisEntity.this.getId() * 2.399D + (double)MantisEntity.this.tickCount * 0.01D;
                        MantisEntity.this.getNavigation().moveTo(target.getX() + Math.cos(angle) * 7.0D, target.getY(), target.getZ() + Math.sin(angle) * 7.0D, MantisEntity.this.getCombatSpeed());
                     }
                  }

               }
            }
         }
      }
   }
}
