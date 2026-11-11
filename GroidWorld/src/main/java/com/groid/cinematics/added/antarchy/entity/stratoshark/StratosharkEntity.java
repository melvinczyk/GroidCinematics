package com.groid.cinematics.added.antarchy.entity.stratoshark;

import com.groid.cinematics.added.antarchy.config.AntarchySettings;
import com.groid.cinematics.added.antarchy.AntarchySoundEvents;
import com.groid.cinematics.added.antarchy.entity.ConfiguredMobSpawnUtil;
import com.groid.cinematics.added.antarchy.lib.gravity.GravityApi;
import com.groid.cinematics.added.antarchy.lib.gravity.GravityDirection;
import com.groid.cinematics.added.antarchy.lib.gravity.GravityRotationUtil;
import java.util.EnumSet;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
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
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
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

public class StratosharkEntity extends Monster implements GeoEntity, com.groid.cinematics.added.antarchy.brain.BrainBoss {
   private static final double PATROL_SPEED = 0.95D;
   private static final double STRAFE_SPEED = 1.2D;
   private static final double DIVE_SPEED = 1.9D;
   private static final double RECOVERY_SPEED = 1.15D;
   private static final double ORBIT_SPEED = 1.1D;
   private static final double REJOIN_SPEED = 1.25D;
   private static final int STRAFE_MIN_TICKS = 14;
   private static final int STRAFE_MAX_TICKS = 28;
   private static final int DIVE_RECOVERY_TICKS = 12;
   private static final int DIVE_TOTAL_TICKS = 26;
   private static final int PATROL_MIN_TICKS = 20;
   private static final int PATROL_MAX_TICKS = 40;
   private static final int FLY_SOUND_INTERVAL_TICKS = 80;
   private static final int SHARKNADO_REFRESH_INTERVAL = 20;
   private static final double REJOIN_SNAP_DIST_SQR = 9.0D;
   private static final int ANIM_IDLE = 0;
   private static final int ANIM_SWIM = 1;
   private static final int ANIM_ATTACK = 2;
   private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");
   private static final RawAnimation SWIM_ANIM = RawAnimation.begin().thenLoop("swim");
   private static final RawAnimation ATTACK_ANIM = RawAnimation.begin().thenPlay("attack");
   private static final EntityDataAccessor<Integer> ANIMATION_STATE = SynchedEntityData.defineId(StratosharkEntity.class, EntityDataSerializers.INT);
   private @Nullable Vec3 patrolTarget;
   private @Nullable Vec3 recoveryTarget;
   private @Nullable Vec3 strafeTarget;
   private @Nullable Vec3 diveStrikeTarget;
   private int patrolRetargetTicks;
   private int currentStrafeDuration = this.nextStrafeDuration();
   private int strafeTicks = this.currentStrafeDuration;
   private int attackTicks;
   private int diveCooldown = 20;
   private float orbitDirection = 1.0F;
   private boolean dealtDamageThisDive;
   private double currentStrafeRadius = 4.75D;
   private double currentStrafeHeightOffset = 2.6D;
   private double currentStrafeAngleOffset;
   private int flySoundCooldown;
   private @Nullable UUID sharknadoId;
   private int sharknadoTier = -1;
   private int sharknadoSlotIndex = -1;
   private StratosharkEntity.SharknadoMobState sharknadoMobState = StratosharkEntity.SharknadoMobState.SOLO;
   private int nextSharknadoRefreshTick = 0;
   private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
   private static final int MIN_SPAWN_HEIGHT_ABOVE_TERRAIN = 16;
   // GROID: the pack's mind (StratosharkBrain, docs/ANTARCHY_OVERHAUL.md) and its clips, on their own controller
   final StratosharkBrain brain = new StratosharkBrain(this);
   private static final software.bernie.geckolib.core.animation.RawAnimation SNAP_ANIM = software.bernie.geckolib.core.animation.RawAnimation.begin().thenPlay("snap");
   private static final software.bernie.geckolib.core.animation.RawAnimation BREACH_ANIM = software.bernie.geckolib.core.animation.RawAnimation.begin().thenPlay("breach");
   private static final software.bernie.geckolib.core.animation.RawAnimation HALO_THROW_ANIM = software.bernie.geckolib.core.animation.RawAnimation.begin().thenPlay("halo_throw");
   private static final software.bernie.geckolib.core.animation.RawAnimation HALO_CATCH_ANIM = software.bernie.geckolib.core.animation.RawAnimation.begin().thenPlay("halo_catch");

   public StratosharkEntity(EntityType<? extends Monster> entityType, Level level) {
      super(entityType, level);
      this.moveControl = new FlyingMoveControl(this, 20, true);
      this.xpReward = 8;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, AntarchySettings.stratosharkHealth()).add(Attributes.ATTACK_DAMAGE, AntarchySettings.stratosharkAttackDamage()).add(Attributes.MOVEMENT_SPEED, AntarchySettings.stratosharkMovementSpeed()).add(Attributes.FLYING_SPEED, AntarchySettings.stratosharkFlyingSpeed()).add(Attributes.FOLLOW_RANGE, 40.0D).add(Attributes.KNOCKBACK_RESISTANCE, AntarchySettings.stratosharkKnockbackResistance());
   }

   public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnReason, SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
      ConfiguredMobSpawnUtil.applyConfiguredHealth(this, AntarchySettings.stratosharkHealth());
      return super.finalizeSpawn(level, difficulty, spawnReason, spawnData, dataTag);
   }

   public static boolean canSpawn(EntityType<StratosharkEntity> entityType, ServerLevelAccessor level, MobSpawnType spawnReason, BlockPos pos, RandomSource random) {
      if (level.getDifficulty() != Difficulty.PEACEFUL && level.getFluidState(pos).isEmpty()) {
         if (level.isEmptyBlock(pos) && level.isEmptyBlock(pos.above()) && level.isEmptyBlock(pos.below())) {
            if (spawnReason != MobSpawnType.SPAWNER && spawnReason != MobSpawnType.SPAWN_EGG && spawnReason != MobSpawnType.COMMAND && spawnReason != MobSpawnType.BUCKET) {
               int terrainHeight = level.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ());
               return pos.getY() >= terrainHeight + 16;
            } else {
               return true;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(ANIMATION_STATE, 0);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(1, new StratosharkEntity.SharknadoOrbitGoal(this));
      HurtByTargetGoal hurtByTargetGoal = new HurtByTargetGoal(this, new Class[0]);
      hurtByTargetGoal.setAlertOthers(new Class[]{StratosharkEntity.class});
      this.targetSelector.addGoal(1, hurtByTargetGoal);
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, StratosharkEntity::isTargetablePlayer));
   }

   private static boolean isTargetablePlayer(LivingEntity target) {
      if (target instanceof Player player) {
         if (player.isCreative() || player.isSpectator()) {
            return false;
         }
      }

      return true;
   }

   protected PathNavigation createNavigation(Level level) {
      FlyingPathNavigation navigation = new FlyingPathNavigation(this, level);
      navigation.setCanOpenDoors(false);
      navigation.setCanFloat(true);
      navigation.setCanPassDoors(true);
      return navigation;
   }

   public void tick() {
      super.tick();
      this.setNoGravity(true);
      if (this.level().isClientSide) {
         this.tickClientParticles();
         this.updateFlightRotation();
      } else {
         if (this.diveCooldown > 0) {
            --this.diveCooldown;
         }

         if (this.tickCount >= this.nextSharknadoRefreshTick) {
            this.nextSharknadoRefreshTick = this.tickCount + 20;
            if (this.sharknadoMobState == StratosharkEntity.SharknadoMobState.SOLO) {
               this.refreshSharknado();
            } else {
               this.validateSharknadoMembership();
            }
         }

         if (this.tickCount % 200 == 0) {
            Level nearbyPlayer = this.level();
            if (nearbyPlayer instanceof ServerLevel) {
               ServerLevel serverLevel = (ServerLevel)nearbyPlayer;
               SharknadoManager.get(serverLevel).cleanup(serverLevel);
            }
         }

         switch (this.sharknadoMobState) {
            case ORBITING:
               if (this.sharknadoId != null) {
                  Level var5 = this.level();
                  if (var5 instanceof ServerLevel) {
                     ServerLevel serverLevel = (ServerLevel)var5;
                     SharknadoManager.get(serverLevel).tickSharknado(this.sharknadoId, serverLevel);
                  }
               }

               this.updateFlightRotation();
               this.updateAnimationState();
               return;
            case REJOINING:
               this.tickRejoin();
               this.updateFlightRotation();
               this.updateAnimationState();
               return;
            default:
               LivingEntity target = this.getTarget();
               if ((target == null || !target.isAlive()) && this.tickCount % 10 == 0) {
                  Player nearbyPlayer = this.level().getNearestPlayer(this, 32.0D);
                  if (nearbyPlayer != null && isTargetablePlayer(nearbyPlayer) && this.canAttack(nearbyPlayer)) {
                     this.setTarget(nearbyPlayer);
                     target = nearbyPlayer;
                  }
               }

               if (target != null && target.isAlive()) {
                  this.brain.tick(target);
                  if (this.brain.busy()) this.brain.tickMove(target);     // GROID: a brain move has the body
                  else this.tickCombatMovement(target);
               } else {
                  this.tickPatrolMovement();
               }

               this.tickFlySound();
               this.updateFlightRotation();
               this.updateAnimationState();
         }
      }
   }

   private void refreshSharknado() {
      Level var2 = this.level();
      if (var2 instanceof ServerLevel serverLevel) {
         if (this.getTarget() == null || !this.getTarget().isAlive()) {
            SharknadoManager.get(serverLevel).tryFormOrJoin(this, serverLevel);
         }
      }
   }

   private void validateSharknadoMembership() {
      if (this.sharknadoId == null) {
         this.forceResetToSolo();
      } else {
         Level var2 = this.level();
         if (var2 instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)var2;
            if (!SharknadoManager.get(serverLevel).isInSharknado(this.getUUID())) {
               this.forceResetToSolo();
            }

         }
      }
   }

   void onJoinSharknado(UUID id, int tier, int slot) {
      this.sharknadoId = id;
      this.sharknadoTier = tier;
      this.sharknadoSlotIndex = slot;
      this.sharknadoMobState = StratosharkEntity.SharknadoMobState.ORBITING;
      this.patrolTarget = null;
      this.strafeTarget = null;
      this.diveStrikeTarget = null;
      this.setTarget((LivingEntity)null);
   }

   void onLeaveSharknado() {
      this.forceResetToSolo();
   }

   void launchFromSharknado(Player target) {
      this.sharknadoMobState = StratosharkEntity.SharknadoMobState.LAUNCHED;
      this.setTarget(target);
      this.attackTicks = 0;
      this.diveCooldown = 0;
      this.dealtDamageThisDive = false;
      this.recoveryTarget = null;
      this.diveStrikeTarget = null;
      this.startNewStrafeCycle();
   }

   boolean isOrbiting() {
      return this.sharknadoMobState == StratosharkEntity.SharknadoMobState.ORBITING;
   }

   private void forceResetToSolo() {
      this.sharknadoId = null;
      this.sharknadoTier = -1;
      this.sharknadoSlotIndex = -1;
      this.sharknadoMobState = StratosharkEntity.SharknadoMobState.SOLO;
      this.recoveryTarget = null;
      this.strafeTarget = null;
      this.diveStrikeTarget = null;
      this.nextSharknadoRefreshTick = this.tickCount + 20;
   }

   private void tickRejoin() {
      if (this.sharknadoId != null) {
         Level orbitTarget$t = this.level();
         if (orbitTarget$t instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)orbitTarget$t;
            Vec3 orbitTarget = SharknadoManager.get(serverLevel).getOrbitTarget(this.sharknadoId, this.sharknadoTier, this.sharknadoSlotIndex);
            if (orbitTarget == null) {
               this.forceResetToSolo();
               return;
            }

            this.getMoveControl().setWantedPosition(orbitTarget.x, orbitTarget.y, orbitTarget.z, 1.25D);
            if (this.distanceToSqr(orbitTarget) < 9.0D) {
               this.sharknadoMobState = StratosharkEntity.SharknadoMobState.ORBITING;
               this.setTarget((LivingEntity)null);
            }

            return;
         }
      }

      this.forceResetToSolo();
   }

   public boolean doHurtTarget(Entity target) {
      boolean hurt = super.doHurtTarget(target);
      if (hurt && target instanceof LivingEntity livingTarget) {
         Vec3 horizontal = this.toLocalPlane(livingTarget.position().subtract(this.position()));
         if (horizontal.lengthSqr() < 1.0E-4D) {
            horizontal = this.toLocalPlane(this.getForward());
         }

         if (horizontal.lengthSqr() < 1.0E-4D) {
            horizontal = new Vec3(1.0D, 0.0D, 0.0D);
         }

         horizontal = horizontal.normalize();
         Vec3 sideways = new Vec3(-horizontal.z, 0.0D, horizontal.x);
         if (this.random.nextBoolean()) {
            sideways = sideways.scale(-1.0D);
         }

         Vec3 knockback = horizontal.scale(0.7D).add(sideways.scale(0.45D));
         Vec3 worldKnockback = this.toWorld(knockback.x, 0.28D, knockback.z);
         livingTarget.push(worldKnockback.x, worldKnockback.y, worldKnockback.z);
         this.playSound((SoundEvent)AntarchySoundEvents.STRATOSHARK_BITE.get(), 1.0F, 0.85F + this.random.nextFloat() * 0.2F);
         this.brain.blood();
      }

      return hurt;
   }

   public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
      return false;
   }

   protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
   }

   protected SoundEvent getAmbientSound() {
      return null;
   }

   protected SoundEvent getHurtSound(DamageSource damageSource) {
      return (SoundEvent)AntarchySoundEvents.STRATOSHARK_HURT.get();
   }

   protected SoundEvent getDeathSound() {
      return (SoundEvent)AntarchySoundEvents.STRATOSHARK_DEATH.get();
   }

   protected float getSoundVolume() {
      return 0.9F;
   }

   protected boolean shouldDespawnInPeaceful() {
      return true;
   }

   public void remove(Entity.RemovalReason reason) {
      if (!this.level().isClientSide && this.sharknadoId != null) {
         Level var3 = this.level();
         if (var3 instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)var3;
            SharknadoManager.get(serverLevel).unregisterShark(this);
         }
      }

      super.remove(reason);
   }

   // ---- GROID: the brain's hands (StratosharkBrain)

   @Override
   public java.util.Set<String> moveNames() {
      return this.brain.moveNames();
   }

   @Override
   public boolean forceMove(String name) {
      return this.brain.force(name);
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      float pre = this.getHealth();
      boolean hurt = super.hurt(source, amount);
      if (hurt && !this.level().isClientSide) this.brain.hurt(source, Math.max(0.0F, pre - this.getHealth()));
      return hurt;
   }

   boolean brainCanDive(@Nullable LivingEntity t) {
      if (t == null || this.attackTicks > 0 || this.diveCooldown > 0) return false;
      double d = this.distanceToSqr(t);
      return d >= 9.0D && d <= 196.0D && this.hasLineOfSight(t);
   }

   void brainDive(@Nullable LivingEntity t) {
      if (t != null) this.startDive(t);
   }

   void brainClip(String name) {
      this.triggerAnim("brain_action", name);
   }

   void brainFlyTo(Vec3 at, double speed) {
      this.getMoveControl().setWantedPosition(at.x, at.y, at.z, speed);
   }

   void brainFace(Vec3 at) {
      Vec3 d = at.subtract(this.position());
      if (d.horizontalDistanceSqr() < 1.0E-4D) return;
      float yaw = (float)(Mth.atan2(d.z, d.x) * (180D / Math.PI)) - 90.0F;
      this.setYRot(Mth.approachDegrees(this.getYRot(), yaw, 15.0F));
      this.yBodyRot = this.getYRot();
      this.yHeadRot = this.getYRot();
   }

   boolean brainFoe(LivingEntity e) {
      return e != this && e.isAlive() && !(e instanceof StratosharkEntity) && this.canAttack(e) && !(e instanceof Player p && (p.isCreative() || p.isSpectator()));
   }

   DamageSource brainDamage() {
      return this.damageSources().mobAttack(this);
   }

   float brainAttackDamage() {
      return (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE);
   }

   void brainJoinSpiral(int slot, int of) {
      this.brain.joinSpiral(slot, of);
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{(new AnimationController(this, "main_controller", 0, this::mainAnimController)).triggerableAnim("attack", ATTACK_ANIM)});
      controllers.add(new AnimationController<>(this, "brain_action", 2, state -> software.bernie.geckolib.core.object.PlayState.STOP).triggerableAnim("snap", SNAP_ANIM)
            .triggerableAnim("breach", BREACH_ANIM).triggerableAnim("halo_throw", HALO_THROW_ANIM).triggerableAnim("halo_catch", HALO_CATCH_ANIM));
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.geoCache;
   }

   private void tickFlySound() {
      if (this.flySoundCooldown > 0) {
         --this.flySoundCooldown;
      }

      boolean isFlyingAnim = this.getAnimationState() == 1;
      boolean isMoving = this.toLocal(this.getDeltaMovement()).horizontalDistanceSqr() > 0.0125D;
      if (isFlyingAnim && isMoving) {
         if (this.flySoundCooldown <= 0) {
            this.playSound((SoundEvent)AntarchySoundEvents.STRATOSHARK_FLY.get(), 0.7F, 1.0F);
            this.flySoundCooldown = 80;
         }
      } else {
         this.flySoundCooldown = 0;
      }
   }

   private void tickPatrolMovement() {
      this.resetCombatFlightState();
      if (this.patrolRetargetTicks-- <= 0 || this.patrolTarget == null || this.position().distanceToSqr(this.patrolTarget) < 5.0D) {
         this.patrolRetargetTicks = 20 + this.random.nextInt(21);
         this.patrolTarget = this.findPatrolTarget();
      }

      if (this.patrolTarget != null) {
         this.getMoveControl().setWantedPosition(this.patrolTarget.x, this.patrolTarget.y, this.patrolTarget.z, 0.95D);
      }

   }

   private void tickCombatMovement(LivingEntity target) {
      this.patrolTarget = null;
      if (this.strafeTarget == null || this.strafeTicks <= 0) {
         this.startNewStrafeCycle();
      }

      if (this.attackTicks > 0) {
         this.tickDive(target);
      } else {
         Vec3 goal = this.brain.strafeGoal(target);     // GROID: the pack's places (bait in front, flankers on the blind side)
         this.strafeTarget = goal != null ? goal : this.getStrafePoint(target);
         this.getMoveControl().setWantedPosition(this.strafeTarget.x, this.strafeTarget.y, this.strafeTarget.z, 1.2D);
         if (--this.strafeTicks <= 0) {
            if (this.random.nextFloat() < 0.6F) {
               this.orbitDirection *= -1.0F;
            }

            this.startNewStrafeCycle();
         }

         this.brain.act(target);     // GROID: the brain picks (dive, snap, halo, breach, spiral)

      }
   }

   private void tickDive(LivingEntity target) {
      boolean recovering = this.attackTicks <= 12;
      if (!recovering) {
         Vec3 strikeTarget = this.diveStrikeTarget != null ? this.diveStrikeTarget : this.createDiveStrikeTarget(target);
         this.getMoveControl().setWantedPosition(strikeTarget.x, strikeTarget.y - 0.15D, strikeTarget.z, 1.9D);
         if (!this.dealtDamageThisDive && this.canConnectDive(target)) {
            this.doHurtTarget(target);
            this.dealtDamageThisDive = true;
            this.recoveryTarget = this.createRecoveryTarget(strikeTarget);
            this.attackTicks = 12;
         }
      } else {
         Vec3 retreat = this.recoveryTarget != null ? this.recoveryTarget : this.createRecoveryTarget(this.diveStrikeTarget != null ? this.diveStrikeTarget : target.position());
         this.getMoveControl().setWantedPosition(retreat.x, retreat.y, retreat.z, 1.15D);
      }

      if (--this.attackTicks <= 0) {
         this.resetCombatFlightState();
         this.diveCooldown = 18 + this.random.nextInt(16);
         if (this.sharknadoMobState == StratosharkEntity.SharknadoMobState.LAUNCHED) {
            this.sharknadoMobState = StratosharkEntity.SharknadoMobState.REJOINING;
            this.setTarget((LivingEntity)null);
         }
      }

   }

   private void startDive(LivingEntity target) {
      this.attackTicks = 26;
      this.dealtDamageThisDive = false;
      this.recoveryTarget = null;
      this.diveStrikeTarget = this.createDiveStrikeTarget(target);
      this.setAnimationState(2);
   }

   private boolean canStartDive(LivingEntity target) {
      if (this.diveCooldown > 0) {
         return false;
      } else if (this.strafeTicks > Math.max(6, this.currentStrafeDuration / 2)) {
         return false;
      } else {
         double distanceToTarget = this.distanceToSqr(target);
         double localHeight = this.toLocal(target.position().subtract(this.position())).y;
         return distanceToTarget >= 9.0D && distanceToTarget <= 144.0D && localHeight < -0.5D && this.hasLineOfSight(target);
      }
   }

   private boolean canConnectDive(LivingEntity target) {
      return this.distanceToSqr(target) <= this.getDiveReachSqr(target) && this.hasLineOfSight(target);
   }

   private double getDiveReachSqr(LivingEntity target) {
      double reach = (double)this.getBbWidth() * 1.8D + (double)target.getBbWidth();
      return reach * reach + 1.0D;
   }

   private Vec3 getStrafePoint(LivingEntity target) {
      double angle = (double)this.tickCount * 0.18D * (double)this.orbitDirection + this.currentStrafeAngleOffset;
      Vec3 localOffset = new Vec3(Math.cos(angle) * this.currentStrafeRadius, this.currentStrafeHeightOffset + Math.sin((double)(this.tickCount + this.getId()) * 0.14D) * 0.5D, Math.sin(angle) * this.currentStrafeRadius);
      return target.position().add(this.toWorld(localOffset));
   }

   private Vec3 createRecoveryTarget(Vec3 strikeTarget) {
      double radius = this.currentStrafeRadius + 1.5D + this.random.nextDouble() * 1.2D;
      double angle = this.currentStrafeAngleOffset + (Math.PI / 2D) * (double)this.orbitDirection;
      Vec3 localOffset = new Vec3(Math.cos(angle) * radius, 2.0D + this.random.nextDouble() * 1.2D, Math.sin(angle) * radius);
      return strikeTarget.add(this.toWorld(localOffset));
   }

   private Vec3 createDiveStrikeTarget(LivingEntity target) {
      Vec3 predictedOffset = target.getDeltaMovement().scale(5.0D);
      return target.position().add(predictedOffset).add(this.toWorld(0.0D, (double)target.getBbHeight() * 0.45D, 0.0D));
   }

   private Vec3 findPatrolTarget() {
      BlockPos origin = this.blockPosition();

      for(int attempt = 0; attempt < 18; ++attempt) {
         BlockPos candidate = origin.offset(this.random.nextInt(25) - 12, this.random.nextInt(11) - 4, this.random.nextInt(25) - 12);
         if (this.level().isEmptyBlock(candidate) && this.level().isEmptyBlock(candidate.above())) {
            BlockPos terrainPos = this.level().getHeightmapPos(Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(candidate.getX(), origin.getY(), candidate.getZ()));
            double terrainBandY = (double)terrainPos.getY() + 6.0D + this.random.nextDouble() * 5.0D;
            double y = Math.max((double)candidate.getY() + 0.5D, terrainBandY);
            return new Vec3((double)candidate.getX() + 0.5D, y, (double)candidate.getZ() + 0.5D);
         }
      }

      return this.position().add((this.random.nextDouble() - 0.5D) * 10.0D, this.random.nextDouble() * 4.0D - 1.0D, (this.random.nextDouble() - 0.5D) * 10.0D);
   }

   private void tickClientParticles() {
      boolean emitParticles = this.getAnimationState() == 2 || this.getTarget() != null || this.sharknadoMobState == StratosharkEntity.SharknadoMobState.ORBITING;
      if (emitParticles && this.tickCount % 3 == 0) {
         this.level().addParticle(ParticleTypes.CLOUD, this.getX() + (this.random.nextDouble() - 0.5D) * (double)this.getBbWidth(), this.getY() + 0.35D + this.random.nextDouble() * 0.5D, this.getZ() + (this.random.nextDouble() - 0.5D) * (double)this.getBbWidth(), 0.0D, 0.02D, 0.0D);
      }

   }

   private PlayState mainAnimController(AnimationState<StratosharkEntity> state) {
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

   private int getAnimationState() {
      return this.entityData.get(ANIMATION_STATE);
   }

   private void setAnimationState(int animationState) {
      if (this.entityData.get(ANIMATION_STATE) != animationState) {
         this.entityData.set(ANIMATION_STATE, animationState);
         if (animationState == 2) {
            this.triggerAnim("main_controller", "attack");
         }
      }

   }

   private void updateAnimationState() {
      if (this.attackTicks > 0) {
         this.setAnimationState(2);
      } else {
         Vec3 velocity = this.getDeltaMovement();
         if (this.getTarget() == null && this.sharknadoMobState == StratosharkEntity.SharknadoMobState.SOLO && !(velocity.lengthSqr() > 1.0E-4D)) {
            this.setAnimationState(0);
         } else {
            this.setAnimationState(1);
         }
      }
   }

   private void updateFlightRotation() {
      Vec3 velocity = this.toLocal(this.getDeltaMovement());
      if (velocity.horizontalDistanceSqr() > 1.0E-4D) {
         float targetYaw = (float)(Mth.atan2(velocity.z, velocity.x) * (180D / Math.PI)) - 90.0F;
         this.setYRot(Mth.approachDegrees(this.getYRot(), targetYaw, 8.0F));
         this.yBodyRot = this.getYRot();
         this.yHeadRot = this.getYRot();
      }

      if (velocity.lengthSqr() > 1.0E-4D) {
         float targetPitch = (float)(-(Mth.atan2(velocity.y, velocity.horizontalDistance()) * (180D / Math.PI)));
         this.setXRot(Mth.approachDegrees(this.getXRot(), targetPitch, 6.0F));
      }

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

   private int nextStrafeDuration() {
      return 14 + this.random.nextInt(15);
   }

   private void startNewStrafeCycle() {
      this.currentStrafeDuration = this.nextStrafeDuration();
      this.strafeTicks = this.currentStrafeDuration;
      this.currentStrafeRadius = 4.25D + this.random.nextDouble() * 1.25D;
      this.currentStrafeHeightOffset = 2.2D + this.random.nextDouble() * 0.9D;
      this.currentStrafeAngleOffset = this.random.nextDouble() * (Math.PI * 2D);
      this.strafeTarget = null;
   }

   private void resetCombatFlightState() {
      this.attackTicks = 0;
      this.dealtDamageThisDive = false;
      this.recoveryTarget = null;
      this.diveStrikeTarget = null;
      this.startNewStrafeCycle();
   }

   static enum SharknadoMobState {
      SOLO,
      ORBITING,
      LAUNCHED,
      REJOINING;
   }

   private static final class SharknadoOrbitGoal extends Goal {
      private final StratosharkEntity shark;

      SharknadoOrbitGoal(StratosharkEntity shark) {
         this.shark = shark;
         this.setFlags(EnumSet.of(Flag.MOVE));
      }

      public boolean canUse() {
         return this.shark.sharknadoMobState == StratosharkEntity.SharknadoMobState.ORBITING;
      }

      public boolean canContinueToUse() {
         return this.shark.sharknadoMobState == StratosharkEntity.SharknadoMobState.ORBITING;
      }

      public void tick() {
         if (this.shark.sharknadoId != null) {
            Level manager$t = this.shark.level();
            if (manager$t instanceof ServerLevel) {
               ServerLevel serverLevel = (ServerLevel)manager$t;
               SharknadoManager manager = SharknadoManager.get(serverLevel);
               Vec3 orbitTarget = manager.getOrbitTarget(this.shark.sharknadoId, this.shark.sharknadoTier, this.shark.sharknadoSlotIndex);
               if (orbitTarget != null) {
                  this.shark.getMoveControl().setWantedPosition(orbitTarget.x, orbitTarget.y, orbitTarget.z, 1.1D);
               }
            }
         }
      }
   }
}
