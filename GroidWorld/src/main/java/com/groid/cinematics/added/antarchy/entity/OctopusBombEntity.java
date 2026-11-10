package com.groid.cinematics.added.antarchy.entity;

import com.groid.cinematics.added.antarchy.compat.AutoPlayingSoundKeyframeHandlerCompat;
import com.groid.cinematics.added.antarchy.config.AntarchySettings;
import com.groid.cinematics.added.antarchy.AntarchySoundEvents;
import com.groid.cinematics.added.antarchy.damage.AntarchyDamageSources;
import com.groid.cinematics.added.antarchy.glimmerecho.GlimmerEcho;
import com.groid.cinematics.added.antarchy.glimmerecho.GlimmerEchoes;
import com.groid.cinematics.added.antarchy.lib.gravity.GravityApi;
import com.groid.cinematics.added.antarchy.lib.gravity.GravityTransition;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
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
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class OctopusBombEntity extends Monster implements GeoEntity, GlimmerEcho {
   private static final DustParticleOptions OCTOPUS_BOMB_INK_PARTICLE = new DustParticleOptions(new Vector3f(0.02F, 0.02F, 0.02F), 1.2F);
   private static final EntityDataAccessor<Integer> ATTACK_STATE = SynchedEntityData.defineId(OctopusBombEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> ANIMATION_STATE = SynchedEntityData.defineId(OctopusBombEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> CAN_FLY = SynchedEntityData.defineId(OctopusBombEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> GLIMMER_ECHO = SynchedEntityData.defineId(OctopusBombEntity.class, EntityDataSerializers.BOOLEAN);
   private static final String GLIMMER_ECHO_OWNER_KEY = "GlimmerEchoOwner";
   private static final String KRAKEN_OWNER_KEY = "KrakenOwner";
   private static final int KRAKEN_OWNER_GRACE_TICKS = 200;
   private static final double GRAB_MAX_PULL_SPEED = 1.2D;
   private static final double GRAB_CORRECTION_DISTANCE_SQR = 64.0D;
   private static final int BASE_XP_REWARD = 15;
   private static final int ATTACK_NONE = 0;
   private static final int ATTACK_GRAB = 1;
   private static final int ATTACK_SWIPE = 2;
   private static final int ANIM_IDLE = 0;
   private static final int ANIM_SWIM = 2;
   private static final int ANIM_SWIPE = 3;
   private static final int ANIM_GRAB = 4;
   private static final int ANIM_DEATH = 5;
   private static final int DEATH_ANIM_TICKS = 60;
   private static final int INK_SPRAY_RANGE = 8;
   private static final int INK_SPRAY_COOLDOWN = 80;
   private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");
   private static final RawAnimation SWIM_ANIM = RawAnimation.begin().thenLoop("swim");
   private static final RawAnimation SWIPE_ANIM = RawAnimation.begin().thenPlay("Swipe");
   private static final RawAnimation GRAB_ANIM = RawAnimation.begin().thenPlay("Grab");
   private static final RawAnimation DEATH_ANIM = RawAnimation.begin().thenPlay("Death");
   private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
   private float wanderDx;
   private float wanderDy;
   private float wanderDz;
   private int wanderRetargetTicks;
   private int attackCooldown;
   private int actionTicks;
   private int lastAttackState;
   private int grabbedTargetId = -1;
   private int strafeRetargetTicks;
   private float orbitDirection = 1.0F;
   private int inkSprayCooldown;
   private boolean spawnedByKraken;
   private boolean explosiveImpact;
   private UUID explosiveLauncherId;
   private int explosiveArmTicks;
   private @Nullable UUID glimmerEchoOwner;
   private @Nullable UUID krakenOwner;
   private int krakenOwnerMissingTicks;

   public OctopusBombEntity(EntityType<? extends Monster> entityType, Level level) {
      super(entityType, level);
      this.moveControl = new SmoothSwimmingMoveControl(this, 80, 8, 0.06F, 0.12F, true);
      this.xpReward = 15;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 100.0D).add(Attributes.ATTACK_DAMAGE, 16.0D).add(Attributes.MOVEMENT_SPEED, 0.28D).add(Attributes.FLYING_SPEED, 0.28D).add(Attributes.FOLLOW_RANGE, 32.0D).add(Attributes.KNOCKBACK_RESISTANCE, 0.4D);
   }

   public static boolean canSpawn(EntityType<OctopusBombEntity> entityType, ServerLevelAccessor level, MobSpawnType spawnReason, BlockPos pos, RandomSource random) {
      return level.getFluidState(pos).is(FluidTags.WATER) && level.getFluidState(pos.above()).is(FluidTags.WATER);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(ATTACK_STATE, 0);
      this.entityData.define(ANIMATION_STATE, 0);
      this.entityData.define(CAN_FLY, false);
      this.entityData.define(GLIMMER_ECHO, false);
   }

   public boolean isGlimmerEcho() {
      return this.entityData.get(GLIMMER_ECHO);
   }

   public void setGlimmerEcho(boolean glimmerEcho) {
      this.entityData.set(GLIMMER_ECHO, glimmerEcho);
      this.xpReward = glimmerEcho ? 0 : 15;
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

            serverLevel.sendParticles(ParticleTypes.SQUID_INK, this.getX(), this.getY() + (double)this.getBbHeight() * 0.5D, this.getZ(), 16, 0.5D, 0.5D, 0.5D, 0.02D);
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
      return (Component)(this.isGlimmerEcho() ? Component.translatable("entity.antarchy.octopus_bomb.glimmer") : super.getTypeName());
   }

   protected ResourceLocation getDefaultLootTable() {
      return this.isGlimmerEcho() ? BuiltInLootTables.EMPTY : super.getDefaultLootTable();
   }

   public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
      super.onSyncedDataUpdated(key);
      if (CAN_FLY.equals(key)) {
         this.moveControl = (MoveControl)(this.canFly() ? new FlyingMoveControl(this, 20, true) : new SmoothSwimmingMoveControl(this, 80, 8, 0.06F, 0.12F, true));
         this.navigation = (PathNavigation)(this.canFly() ? new FlyingPathNavigation(this, this.level()) : new WaterBoundPathNavigation(this, this.level()));
      }

   }

   protected void registerGoals() {
      this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 20.0F));
      this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(2, new OctopusBombEntity.KrakenSummonTargetGoal(this));
   }

   protected PathNavigation createNavigation(Level level) {
      return new WaterBoundPathNavigation(this, level);
   }

   public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnReason, @Nullable SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
      this.applyConfiguredStats();
      return super.finalizeSpawn(level, difficulty, spawnReason, spawnData, dataTag);
   }

   public void applyConfiguredStats() {
      ((AttributeInstance)Objects.requireNonNull(this.getAttribute(Attributes.MAX_HEALTH))).setBaseValue(AntarchySettings.octopusBombHealth());
      this.setHealth((float)AntarchySettings.octopusBombHealth());
      ((AttributeInstance)Objects.requireNonNull(this.getAttribute(Attributes.ATTACK_DAMAGE))).setBaseValue(AntarchySettings.octopusBombAttackDamage());
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{(new AnimationController(this, "main_controller", 0, this::mainAnimController)).setSoundKeyframeHandler(AutoPlayingSoundKeyframeHandlerCompat.create()).triggerableAnim("Grab", GRAB_ANIM).triggerableAnim("Swipe", SWIPE_ANIM).triggerableAnim("Death", DEATH_ANIM)});
   }

   private PlayState mainAnimController(AnimationState<OctopusBombEntity> state) {
      PlayState var10000;
      switch (this.getAnimationState()) {
         case 2:
            var10000 = state.setAndContinue(SWIM_ANIM);
            break;
         case 3:
            var10000 = state.setAndContinue(SWIPE_ANIM);
            break;
         case 4:
            var10000 = state.setAndContinue(GRAB_ANIM);
            break;
         case 5:
            var10000 = state.setAndContinue(DEATH_ANIM);
            break;
         default:
            var10000 = state.setAndContinue(IDLE_ANIM);
      }

      return var10000;
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.geoCache;
   }

   public void baseTick() {
      int airSupply = this.getAirSupply();
      super.baseTick();
      if (!this.canFly()) {
         this.handleAirSupply(airSupply);
      } else {
         this.setAirSupply(this.getMaxAirSupply());
      }

   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide && this.isGlimmerEcho()) {
         GlimmerEchoes.tickAmbient(this, 8, 3);
         if (GlimmerEchoes.tickOwnedSummon(this, this.glimmerEchoOwner)) {
            return;
         }
      }

      if (this.level().isClientSide || !this.tickKrakenOwner()) {
         this.setNoGravity(this.isInWater() || this.canFly());
         if (!this.isDeadOrDying()) {
            if (this.explosiveImpact && !this.level().isClientSide) {
               ++this.explosiveArmTicks;
               if (this.explosiveArmTicks > 3 && (this.horizontalCollision || this.verticalCollision || this.isInWater() || this.hasHitExplosiveTarget())) {
                  this.detonateInkExplosion();
                  return;
               }
            }

            if (this.level().isClientSide) {
               this.updateSwimRotation();
            } else {
               if (this.attackCooldown > 0) {
                  --this.attackCooldown;
               }

               if (this.inkSprayCooldown > 0) {
                  --this.inkSprayCooldown;
               }

               this.tickInkSpray();
               LivingEntity target = this.getTarget();
               if (target != null && target.isAlive()) {
                  this.getLookControl().setLookAt(target, 25.0F, 20.0F);
                  if (this.getAttackState() != 0) {
                     this.tickCurrentAttack(target);
                  } else {
                     this.tickPursuitMovement(target);
                     if (this.attackCooldown <= 0) {
                        int nextAttack = this.chooseNextAttack(target);
                        if (nextAttack != 0) {
                           this.startAttack(nextAttack);
                        }
                     }
                  }

                  this.updateSwimRotation();
                  this.updateAnimationState();
               } else {
                  this.resetCombatState();
                  if (this.isInWater()) {
                     this.tickWanderMovement();
                  }

                  this.updateSwimRotation();
                  this.updateAnimationState();
               }
            }
         }
      }
   }

   public void travel(Vec3 travelVector) {
      if (this.isEffectiveAi() && (this.isInWater() || this.canFly())) {
         this.moveRelative(this.getSpeed(), travelVector);
         this.move(MoverType.SELF, this.getDeltaMovement());
         this.setDeltaMovement(this.getDeltaMovement().scale(this.isInWater() ? 0.92D : 0.91D));
      } else {
         super.travel(travelVector);
      }
   }

   protected boolean shouldDespawnInPeaceful() {
      return false;
   }

   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return false;
   }

   protected @Nullable SoundEvent getAmbientSound() {
      return null;
   }

   protected SoundEvent getHurtSound(DamageSource damageSource) {
      return (SoundEvent)AntarchySoundEvents.KRAKEN_HURT.get();
   }

   protected SoundEvent getDeathSound() {
      return (SoundEvent)AntarchySoundEvents.KRAKEN_DEATH.get();
   }

   protected float getSoundVolume() {
      return 1.2F;
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("AttackCooldown", this.attackCooldown);
      tag.putInt("ActionTicks", this.actionTicks);
      tag.putInt("LastAttackState", this.lastAttackState);
      tag.putBoolean("CanFly", this.canFly());
      tag.putBoolean("SpawnedByKraken", this.spawnedByKraken);
      tag.putInt("AnimationState", this.getAnimationState());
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
      this.attackCooldown = tag.getInt("AttackCooldown");
      this.actionTicks = tag.getInt("ActionTicks");
      this.lastAttackState = tag.contains("LastAttackState") ? tag.getInt("LastAttackState") : 0;
      this.setCanFly(tag.getBoolean("CanFly"));
      this.spawnedByKraken = tag.getBoolean("SpawnedByKraken");
      this.setGlimmerEcho(tag.getBoolean("GlimmerEcho"));
      this.glimmerEchoOwner = tag.hasUUID("GlimmerEchoOwner") ? tag.getUUID("GlimmerEchoOwner") : null;
      this.krakenOwner = tag.hasUUID("KrakenOwner") ? tag.getUUID("KrakenOwner") : null;
      this.grabbedTargetId = -1;
      this.actionTicks = 0;
      this.entityData.set(ATTACK_STATE, 0);
      this.entityData.set(ANIMATION_STATE, 0);
   }

   public boolean canFly() {
      return this.entityData.get(CAN_FLY);
   }

   public void setCanFly(boolean canFly) {
      this.entityData.set(CAN_FLY, canFly);
   }

   public int getAttackState() {
      return this.entityData.get(ATTACK_STATE);
   }

   public int getAnimationState() {
      return this.entityData.get(ANIMATION_STATE);
   }

   private void setAttackState(int state) {
      this.entityData.set(ATTACK_STATE, state);
   }

   private void setAnimationState(int state) {
      if (this.entityData.get(ANIMATION_STATE) != state) {
         this.entityData.set(ANIMATION_STATE, state);
         String var10000;
         switch (state) {
            case 3:
               var10000 = "Swipe";
               break;
            case 4:
               var10000 = "Grab";
               break;
            case 5:
               var10000 = "Death";
               break;
            default:
               var10000 = null;
         }

         String trigger = var10000;
         if (trigger != null) {
            this.triggerAnim("main_controller", trigger);
         }
      }

   }

   public void launchAsProjectile(Entity owner, Vec3 velocity) {
      this.spawnedByKraken = true;
      this.setCanFly(true);
      this.setDeltaMovement(velocity);
   }

   public void launchAsExplosiveProjectile(Entity launcher, Vec3 velocity) {
      this.explosiveImpact = true;
      this.explosiveLauncherId = launcher != null ? launcher.getUUID() : null;
      if (launcher != null && GravityApi.isGravityInverted(launcher)) {
         GravityApi.setAirborneGravityDirection(this, GravityApi.getGravityDirection(launcher), true, GravityTransition.INSTANT);
      }

      this.setDeltaMovement(velocity);
      this.hasImpulse = true;
   }

   private void tickWanderMovement() {
      if (--this.wanderRetargetTicks <= 0) {
         this.wanderRetargetTicks = 40 + this.random.nextInt(40);
         float angle = this.random.nextFloat() * ((float)Math.PI * 2F);
         this.wanderDx = Mth.cos(angle) * 0.015F;
         this.wanderDz = Mth.sin(angle) * 0.015F;
         this.wanderDy = -0.01F + this.random.nextFloat() * 0.01F;
      }

      float dy = this.wanderDy;
      if (!this.level().getFluidState(this.blockPosition().above()).is(FluidTags.WATER)) {
         dy = -0.03F;
      }

      this.setDeltaMovement(this.getDeltaMovement().add((double)this.wanderDx, (double)dy, (double)this.wanderDz));
   }

   private boolean hasHitExplosiveTarget() {
      AABB box = this.getBoundingBox();
      return !this.level().getEntitiesOfClass(LivingEntity.class, box, (e) -> e.isAlive() && e != this && !(e instanceof OctopusBombEntity) && !e.getUUID().equals(this.explosiveLauncherId)).isEmpty();
   }

   private void detonateInkExplosion() {
      Level radius = this.level();
      if (radius instanceof ServerLevel serverLevel) {
         double var13 = AntarchySettings.rpoLauncherExplosionRadius();
         float damage = (float)AntarchySettings.rpoLauncherExplosionDamage();
         AABB blastArea = this.getBoundingBox().inflate(var13);

         for(LivingEntity victim : serverLevel.getEntitiesOfClass(LivingEntity.class, blastArea, (e) -> e.isAlive() && !e.isSpectator())) {
            double distance = Math.sqrt(victim.distanceToSqr(this));
            float falloff = (float)Mth.clamp(1.0D - distance / var13, 0.0D, 1.0D);
            if (!(falloff <= 0.0F)) {
               victim.hurt(AntarchyDamageSources.rpoLauncherBlast(serverLevel, this), damage * falloff);
               Vec3 knockback = victim.position().subtract(this.position());
               if (knockback.lengthSqr() > 1.0E-4D) {
                  Vec3 normalized = knockback.normalize().scale(0.6D * (double)falloff);
                  victim.push(normalized.x, 0.4D * (double)falloff, normalized.z);
               }

               victim.hurtMarked = true;
            }
         }

         serverLevel.playSound((Player)null, this.getX(), this.getY(), this.getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2.0F, 0.9F);
         serverLevel.sendParticles(GlimmerEchoes.particle(this, OCTOPUS_BOMB_INK_PARTICLE), this.getX(), this.getY(), this.getZ(), 125, var13 * 0.5D, var13 * 0.5D, var13 * 0.5D, 0.1D);
         serverLevel.sendParticles(GlimmerEchoes.particle(this, OCTOPUS_BOMB_INK_PARTICLE), this.getX(), this.getY(), this.getZ(), 75, var13 * 0.2D, var13 * 0.2D, var13 * 0.2D, 0.2D);
         serverLevel.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY(), this.getZ(), 4, 0.5D, 0.5D, 0.5D, 0.0D);
         this.discard();
      }
   }

   private void tickInkSpray() {
      if (this.inkSprayCooldown <= 0) {
         Level nearbyPlayer$t = this.level();
         if (nearbyPlayer$t instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)nearbyPlayer$t;
            Player nearbyPlayer = this.level().getNearestPlayer(this, 8.0D);
            if (nearbyPlayer != null && !nearbyPlayer.isCreative() && !nearbyPlayer.isSpectator()) {
               this.inkSprayCooldown = this.glimmerCooldown(80);
               this.playSound((SoundEvent)AntarchySoundEvents.KRAKEN_HURT.get(), 1.0F, 1.49F);
               double cx = this.getX();
               double cy = this.getY() + (double)this.getBbHeight() * 0.5D;
               double cz = this.getZ();
               serverLevel.sendParticles(GlimmerEchoes.particle(this, OCTOPUS_BOMB_INK_PARTICLE), cx, cy, cz, 60, 2.0D, 1.2D, 2.0D, 0.04D);
               serverLevel.sendParticles(GlimmerEchoes.particle(this, OCTOPUS_BOMB_INK_PARTICLE), cx, cy, cz, 30, 3.5D, 1.8D, 3.5D, 0.02D);
               return;
            }

            return;
         }
      }

   }

   private void tickPursuitMovement(LivingEntity target) {
      if (this.strafeRetargetTicks-- <= 0) {
         this.strafeRetargetTicks = 10 + this.random.nextInt(12);
         if (this.random.nextFloat() < 0.4F) {
            this.orbitDirection *= -1.0F;
         }
      }

      Vec3 attackPoint = this.createCombatTarget(target);
      this.getMoveControl().setWantedPosition(attackPoint.x, attackPoint.y, attackPoint.z, 1.1D);
   }

   private Vec3 createCombatTarget(LivingEntity target) {
      double radius = 9.0D;
      double angle = (double)this.tickCount * 0.16D * (double)this.orbitDirection + (double)this.getId() * 0.11D;
      double x = target.getX() + Math.cos(angle) * radius;
      double z = target.getZ() + Math.sin(angle) * radius;
      double y = Mth.clamp(target.getY() + 1.0D + Math.sin((double)(this.tickCount + this.getId()) * 0.18D), target.getY() - 3.0D, target.getY() + 4.0D);
      return new Vec3(x, y, z);
   }

   private void tickCurrentAttack(LivingEntity target) {
      this.getNavigation().stop();
      this.getLookControl().setLookAt(target, 30.0F, 25.0F);
      this.setDeltaMovement(this.getDeltaMovement().scale(0.8D));
      switch (this.getAttackState()) {
         case 1:
            this.tickGrabAttack(target);
            break;
         case 2:
            this.tickSwipeAttack();
            break;
         default:
            this.finishAttack();
      }

   }

   private void startAttack(int attackState) {
      this.setAttackState(attackState);
      this.grabbedTargetId = -1;
      if (attackState == 1) {
         this.actionTicks = 55;
         this.playSound((SoundEvent)AntarchySoundEvents.KRAKEN_ATTACK.get(), 1.2F, 1.07F);
      } else if (attackState == 2) {
         this.actionTicks = 40;
         this.playSound((SoundEvent)AntarchySoundEvents.KRAKEN_SPIN.get(), 1.1F, 1.13F);
      }

   }

   private void tickGrabAttack(LivingEntity target) {
      if (this.actionTicks == 48 && this.distanceToSqr(target) <= 42.25D) {
         this.grabbedTargetId = target.getId();
      }

      LivingEntity grabbed = this.getGrabbedTarget();
      if (grabbed != null && grabbed.isAlive()) {
         this.holdGrabbedTarget(grabbed);
         if (this.actionTicks <= 45 && this.actionTicks > 10 && this.actionTicks % 10 == 0) {
            Level var4 = this.level();
            if (var4 instanceof ServerLevel) {
               ServerLevel serverLevel = (ServerLevel)var4;
               grabbed.hurt(AntarchyDamageSources.krakenMauling(serverLevel, this), 4.0F * GlimmerEchoes.ownerDamageMultiplier(this, this.glimmerEchoOwner));
            }
         }
      }

      if (--this.actionTicks <= 0) {
         if (grabbed != null && grabbed.isAlive()) {
            this.pullDown(grabbed, 2.5D);
         }

         this.grabbedTargetId = -1;
         this.finishAttack();
      }

   }

   private void tickSwipeAttack() {
      if (this.actionTicks == 10) {
         this.performSwipe();
      }

      if (--this.actionTicks <= 0) {
         this.finishAttack();
      }

   }

   private void finishAttack() {
      int finished = this.getAttackState();
      this.setAttackState(0);
      this.actionTicks = 0;
      this.attackCooldown = this.glimmerCooldown(18);
      this.grabbedTargetId = -1;
      this.lastAttackState = finished;
   }

   private int chooseNextAttack(LivingEntity target) {
      double distSqr = this.distanceToSqr(target);
      boolean canGrab = distSqr <= 42.25D;
      boolean canSwipe = distSqr <= 81.0D && this.isTargetInFront(target, -0.15D);
      if (!canGrab && !canSwipe) {
         return 0;
      } else {
         int grabWeight = canGrab ? (this.lastAttackState == 1 ? 1 : 4) : 0;
         int swipeWeight = canSwipe ? (this.lastAttackState == 2 ? 1 : 5) : 0;
         int total = grabWeight + swipeWeight;
         if (total == 0) {
            return 0;
         } else {
            int roll = this.random.nextInt(total);
            return roll < grabWeight ? 1 : 2;
         }
      }
   }

   private void performSwipe() {
      AABB hitBox = this.getBoundingBox().inflate(7.0D, 3.0D, 7.0D);
      List<Player> players = this.level().getEntitiesOfClass(Player.class, hitBox, (p) -> p.isAlive() && this.isTargetInFront(p, -0.15D));
      float damage = (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE) * GlimmerEchoes.ownerDamageMultiplier(this, this.glimmerEchoOwner);

      for(Player player : players) {
         Level dir$t = this.level();
         if (dir$t instanceof ServerLevel serverLevel) {
            player.hurt(AntarchyDamageSources.krakenMauling(serverLevel, this), damage);
            Vec3 dir = player.position().subtract(this.position());
            Vec3 horizontal = (new Vec3(dir.x, 0.0D, dir.z)).normalize().scale(1.75D);
            player.push(horizontal.x, 0.3D, horizontal.z);
            player.hurtMarked = true;
         }
      }

   }

   private void holdGrabbedTarget(LivingEntity target) {
      Vec3 anchor = this.position().add(0.0D, (double)(-this.getBbHeight()) * 0.4D, 0.0D);
      Vec3 toAnchor = anchor.subtract(target.position());
      Vec3 pull = toAnchor.scale(0.35D);
      if (pull.lengthSqr() > 1.44D) {
         pull = pull.normalize().scale(1.2D);
      }

      target.stopRiding();
      target.setDeltaMovement(pull);
      target.resetFallDistance();
      if (toAnchor.lengthSqr() > 64.0D && this.actionTicks % 10 == 0) {
         if (target instanceof ServerPlayer) {
            ServerPlayer sp = (ServerPlayer)target;
            sp.connection.teleport(anchor.x, anchor.y, anchor.z, target.getYRot(), target.getXRot());
         } else {
            target.moveTo(anchor.x, anchor.y, anchor.z, target.getYRot(), target.getXRot());
         }
      }

      target.hurtMarked = true;
   }

   private void pullDown(LivingEntity target, double strength) {
      target.push(0.0D, -strength, 0.0D);
      target.hurtMarked = true;
   }

   private @Nullable LivingEntity getGrabbedTarget() {
      if (this.grabbedTargetId < 0) {
         return null;
      } else {
         Entity e = this.level().getEntity(this.grabbedTargetId);
         LivingEntity var10000;
         if (e instanceof LivingEntity) {
            LivingEntity le = (LivingEntity)e;
            var10000 = le;
         } else {
            var10000 = null;
         }

         return var10000;
      }
   }

   private boolean isTargetInFront(LivingEntity target, double minDot) {
      Vec3 forward = this.getViewVector(1.0F);
      Vec3 toTarget = target.position().subtract(this.position()).normalize();
      return forward.dot(toTarget) >= minDot;
   }

   private void resetCombatState() {
      this.setAttackState(0);
      if (this.getTarget() != null) {
         this.setTarget((LivingEntity)null);
      }

      this.actionTicks = 0;
      this.grabbedTargetId = -1;
   }

   private void handleAirSupply(int previousAirSupply) {
      if (this.isInWaterOrBubble()) {
         this.setAirSupply(this.getMaxAirSupply());
      } else {
         this.setAirSupply(previousAirSupply - 1);
         if (this.getAirSupply() <= -20) {
            this.setAirSupply(0);
            this.hurt(this.damageSources().drown(), 2.0F);
         }

      }
   }

   private void updateSwimRotation() {
      Vec3 velocity = this.getDeltaMovement();
      if (velocity.horizontalDistanceSqr() > 1.0E-4D) {
         float targetYaw = (float)(Mth.atan2(velocity.z, velocity.x) * (180D / Math.PI)) - 90.0F;
         this.setYRot(Mth.approachDegrees(this.getYRot(), targetYaw, 6.0F));
         this.yBodyRot = this.getYRot();
         this.yHeadRot = this.getYRot();
      }

      if (velocity.lengthSqr() > 1.0E-4D) {
         float targetPitch = (float)(-(Mth.atan2(velocity.y, velocity.horizontalDistance()) * (180D / Math.PI)));
         this.setXRot(Mth.approachDegrees(this.getXRot(), targetPitch, 4.0F));
      }

   }

   private void updateAnimationState() {
      if (this.isDeadOrDying()) {
         this.setAnimationState(5);
      } else {
         switch (this.getAttackState()) {
            case 1:
               this.setAnimationState(4);
               return;
            case 2:
               this.setAnimationState(3);
               return;
            default:
               if (!this.isInWater()) {
                  this.setAnimationState(2);
               } else {
                  Vec3 vel = this.getDeltaMovement();
                  double hSqr = vel.horizontalDistanceSqr();
                  double vSqr = vel.y * vel.y;
                  if (hSqr > 0.03D && hSqr > vSqr * 2.5D) {
                     this.setAnimationState(2);
                  } else {
                     this.setAnimationState(0);
                  }
               }
         }
      }
   }

   public void die(DamageSource damageSource) {
      if (!this.level().isClientSide) {
         this.setAnimationState(5);
         this.setAttackState(0);
         this.actionTicks = 0;
         this.grabbedTargetId = -1;
         this.setTarget((LivingEntity)null);
         this.setDeltaMovement(Vec3.ZERO);
         this.getNavigation().stop();
      }

      super.die(damageSource);
   }

   protected void tickDeath() {
      ++this.deathTime;
      if (this.deathTime == 1) {
         this.setAnimationState(5);
      }

      if (this.deathTime >= 60) {
         this.remove(RemovalReason.KILLED);
      }

   }

   private static final class KrakenSummonTargetGoal extends NearestAttackableTargetGoal<Player> {
      private final OctopusBombEntity octopus;

      KrakenSummonTargetGoal(OctopusBombEntity octopus) {
         super(octopus, Player.class, true);
         this.octopus = octopus;
      }

      public boolean canUse() {
         return this.octopus.spawnedByKraken && this.octopus.canFly() && super.canUse();
      }
   }
}
