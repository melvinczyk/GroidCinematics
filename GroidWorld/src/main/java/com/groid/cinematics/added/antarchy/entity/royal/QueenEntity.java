package com.groid.cinematics.added.antarchy.entity.royal;

import com.groid.cinematics.added.antarchy.AntarchyPort;
import com.groid.cinematics.added.antarchy.config.AntarchySettings;
import com.groid.cinematics.added.antarchy.AntarchyObjects;
import com.groid.cinematics.added.antarchy.AntarchySoundEvents;
import com.groid.cinematics.added.antarchy.AntarchyTags;
import com.groid.cinematics.added.antarchy.entity.ManticoreEntity;
import com.groid.cinematics.added.antarchy.entity.NearestFirstTargetGoal;
import com.groid.cinematics.added.antarchy.entity.nightmare.NightmareBiteEntity;
import com.groid.cinematics.added.antarchy.entity.portal.DimensionalTearEntity;
import com.groid.cinematics.added.antarchy.entity.royal.attack.RoyalAttackLane;
import com.groid.cinematics.added.antarchy.entity.royal.attack.RoyalAttackScheduler;
import com.groid.cinematics.added.antarchy.entity.royal.attack.RoyalEffectController;
import com.groid.cinematics.added.antarchy.entity.royal.beam.RoyalBeamElement;
import com.groid.cinematics.added.antarchy.glimmerecho.GlimmerEchoes;
import com.groid.cinematics.added.antarchy.glimmerecho.GlimmerSite;
import com.groid.cinematics.added.antarchy.worldgen.thoraxis.ThoraxisUndersideManager;
import com.groid.cinematics.added.antarchy.lib.beam.BeamSettings;
import com.groid.cinematics.added.antarchy.lib.beam.BeamTerrainMode;
import com.groid.cinematics.added.antarchy.lib.gravity.GravityApi;
import com.groid.cinematics.added.antarchy.lib.gravity.GravityDirection;
import com.groid.cinematics.added.antarchy.lib.gravity.GravityRotationUtil;
import com.groid.cinematics.added.antarchy.lib.gravity.GravityTransition;
import com.groid.cinematics.added.antarchy.lib.time.TimeDilationApi;
import com.groid.cinematics.added.antarchy.lib.time.TimeDilationFieldEntity;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

public class QueenEntity extends RoyalBossEntity implements com.groid.cinematics.added.antarchy.brain.BrainBoss {
   // GROID: the overhaul (docs/ANTARCHY_OVERHAUL.md): her own mind and moves
   final QueenBrain brain = new QueenBrain(this);
   private static final EntityDataAccessor<Boolean> QUEEN_MUSIC_ACTIVE = SynchedEntityData.defineId(QueenEntity.class, EntityDataSerializers.BOOLEAN);
   static final double TIME_FIELD_RADIUS_SCALE = 3.0D;
   private static final String SUMMON_COOLDOWN_KEY = "ManticoreSummonCooldownTicks";
   private static final int FAILED_SUMMON_RETRY_TICKS = 20;
   private static final int POSITION_ATTEMPTS_PER_MANTICORE = 8;
   private static final ResourceLocation ACCEL_SPEED_ID = AntarchyPort.id("queen_royal_acceleration_speed");
   private static final ResourceLocation ACCEL_FLY_ID = AntarchyPort.id("queen_royal_acceleration_fly");
   private static final DustParticleOptions ACCEL_DUST = new DustParticleOptions(new Vector3f(1.0F, 0.15F, 0.15F), 2.0F);
   private static final int GRAVITY_STOMP_COOLDOWN = 180;
   private static final int MOMENTUM_LOCK_COOLDOWN = 420;
   private static final int MOMENTUM_LOCK_DURATION = 90;
   private static final double MOMENTUM_LOCK_RADIUS = 40.0D;
   private static final int CRUSHING_GRAVITY_COOLDOWN = 360;
   private static final int CRUSHING_GRAVITY_DURATION = 120;
   private static final double CRUSHING_GRAVITY_RADIUS = 36.0D;
   private static final double CRUSHING_GRAVITY_STRENGTH = 0.12D;
   private static final int ACCELERATION_COOLDOWN = 500;
   private static final int QUEEN_CHRONOSPHERE_COOLDOWN = 500;
   private static final int QUEEN_CHRONOSPHERE_DURATION = 200;
   private static final double QUEEN_CHRONOSPHERE_RADIUS = 40.0D;
   private static final double QUEEN_CHRONOSPHERE_RATE = 0.14D;
   private static final int ACCELERATION_DURATION = 360;
   private static final int BLACK_HOLE_COOLDOWN = 340;
   private static final double QUEEN_BITE_COOLDOWN_MULTIPLIER = 1.5D;
   private static final int GRAVITY_STOMP_TELEGRAPH_TICKS = 22;
   private static final int BLACK_HOLE_TELEGRAPH_TICKS = 24;
   private static final int MOMENTUM_LOCK_TELEGRAPH_TICKS = 40;
   private static final int CRUSHING_GRAVITY_TELEGRAPH_TICKS = 28;
   private static final int ACCELERATION_TELEGRAPH_TICKS = 32;
   private static final int DEBRIS_CYCLONE_COOLDOWN = 260;
   private static final int DEBRIS_CYCLONE_TELEGRAPH_TICKS = 45;
   private static final double DEBRIS_CYCLONE_GATHER_RADIUS = 13.0D;
   private static final double DEBRIS_CYCLONE_ORBIT_RADIUS = 6.0D;
   private static final int DEBRIS_CYCLONE_BLOCK_COUNT = 12;
   private static final int GLIMMER_DEBRIS_CYCLONE_BLOCK_COUNT = 8;
   private static final double DEBRIS_CYCLONE_LAUNCH_SPEED = 1.35D;
   private static final int GRAVITIC_UPHEAVAL_COOLDOWN = 420;
   private static final int GRAVITIC_UPHEAVAL_TELEGRAPH_TICKS = 50;
   private static final double GRAVITIC_UPHEAVAL_RADIUS = 26.0D;
   private static final int GRAVITIC_UPHEAVAL_BLOCK_COUNT = 80;
   private static final int GLIMMER_GRAVITIC_UPHEAVAL_BLOCK_COUNT = 40;
   private static final int GRAVITIC_UPHEAVAL_RISE_TICKS = 35;
   private static final int GRAVITIC_UPHEAVAL_HANG_TICKS = 15;
   private static final int GRAVITIC_UPHEAVAL_DURATION = 50;
   private static final double GRAVITIC_UPHEAVAL_RISE_SPEED = 0.55D;
   private static final int LANDING_TELEGRAPH_TICKS = 30;
   private static final int LANDING_DESCENT_TIMEOUT_TICKS = 120;
   private static final int LANDING_IMPACT_TICKS = 18;
   private static final int GROUND_COMBAT_TICKS = 240;
   private static final int GROUND_CHARGE_WINDUP_TICKS = 28;
   private static final int GROUND_CHARGE_AIM_LOCK_TICKS = 18;
   private static final double GROUND_CHARGE_LANE_HALF_WIDTH = 5.5D;
   private static final double GROUND_CHARGE_LANE_LENGTH = 24.0D;
   private static final int GROUND_CHARGE_DURATION_TICKS = 14;
   private static final int GROUND_CHARGE_COOLDOWN_MIN = 80;
   private static final int GROUND_CHARGE_COOLDOWN_VARIANCE = 40;
   private static final double GROUND_CHARGE_SPEED = 1.45D;
   private static final int TAKEOFF_TICKS = 30;
   private static final int LANDING_COOLDOWN_MIN = 220;
   private static final int LANDING_COOLDOWN_VARIANCE = 80;
   private static final int BLACK_HOLE_FOLLOW_UP_DELAY = 22;
   private static final int CRUSHING_LANDING_DELAY = 40;
   private static final int ACCELERATION_VOLLEY_DELAY = 18;
   private static final int ACCELERATION_LANDING_DELAY = 55;
   private static final int DIRECTED_LANDING_RETRY_TICKS = 60;
   private static final int LANDING_TIMEOUT_COOLDOWN_TICKS = 160;
   private static final double GROUND_CHARGE_MIN_DISTANCE = 22.0D;
   private static final double GROUND_CHARGE_HIT_INFLATE = 1.5D;
   private static final double GROUND_CHARGE_DAMAGE_SCALE = 1.1D;
   private static final double GROUND_CHARGE_KNOCKBACK = 2.2D;
   private static final int ELEVATED_TARGET_TAKEOFF_TICKS = 40;
   private static final int GLIMMER_MANTICORE_SUMMON_BONUS = 1;
   private static final int GLIMMER_MANTICORE_CAP_BONUS = 2;
   private static final double QUEEN_BITE_SCALE = 1.33D;
   private static final double GRAVITY_STOMP_DAMAGE = 48.0D;
   private static final double GRAVITY_STOMP_RADIUS = 24.0D;
   private static final int STOMP_CLIP_LEAD_TICKS = 6;
   private static final int SHOOT_CLIP_LEAD_TICKS = 10;
   private static final int LANDING_STOMP_IMPACT_DELAY_TICKS = 6;
   private static final int ACCELERATION_MAJOR_BLOCK_TICKS = 100;
   private static final double CRUSHING_PLAYER_MAX_SPEED = 2.0D;
   private static final int[] FROZEN_VOLLEY_FIRE_TICKS = new int[]{15, 35, 55};
   private static final int FROZEN_VOLLEY_RELEASE_DELAY_TICKS = 10;
   private static final float DEBRIS_CYCLONE_HIT_DAMAGE = 40.0F;
   private static final float GRAVITIC_UPHEAVAL_HIT_DAMAGE = 48.0F;
   private static final float GRAVITY_SLAM_HIT_DAMAGE = 70.0F;
   private static final double DEBRIS_HIT_INFLATE = 0.6D;
   private static final double DEBRIS_HIT_SCAN_RANGE = 96.0D;
   private static final double INVERTED_DEBRIS_ACCELERATION = 0.04D;
   private static final double GRAVITY_SLAM_SPEED = 1.3D;
   private static final double GRAVITY_SLAM_SHOCK_DAMAGE = 60.0D;
   private int manticoreSummonCooldownTicks;
   private int gravityStompCooldownTicks;
   private int momentumLockCooldownTicks;
   private int crushingGravityCooldownTicks;
   private int accelerationCooldownTicks;
   private int queenChronosphereCooldownTicks;
   private int blackHoleCooldownTicks;
   private int gravityStompTelegraphTicks;
   private int blackHoleTelegraphTicks;
   private int momentumLockTelegraphTicks;
   private int crushingGravityTelegraphTicks;
   private int accelerationTelegraphTicks;
   private int queenChronosphereTelegraphTicks;
   private int debrisCycloneCooldownTicks;
   private int debrisCycloneTelegraphTicks;
   private int graviticUpheavalCooldownTicks;
   private int graviticUpheavalTelegraphTicks;
   private int graviticUpheavalAgeTicks;
   private final List<FallingBlockEntity> debrisCycloneBlocks = new ArrayList();
   private final List<FallingBlockEntity> graviticUpheavalBlocks = new ArrayList();
   private final Map<FallingBlockEntity, Float> trackedDebris = new HashMap();
   private final List<QueenEntity.FrozenBolt> frozenVolleyBolts = new ArrayList();
   private int momentumLockAgeTicks;
   private int frozenVolleyReleaseTicks;
   private int accelerationMajorBlockTicks;
   private boolean graviticUpheavalFallStarted;
   private boolean landingStompPending;
   private boolean strandedDebrisSweepPending;
   private @Nullable Vec3 graviticUpheavalCenter;
   private @Nullable Vec3 pendingBlackHoleAnchor;
   private int queenLandingCooldownTicks = 200;
   private int queenLandingStageTicks;
   private int queenGroundChargeCooldownTicks;
   private int queenGroundChargeWindupTicks;
   private int queenGroundChargeTicks;
   private QueenEntity.QueenLandingStage queenLandingStage = QueenEntity.QueenLandingStage.AERIAL;
   private @Nullable Vec3 queenLandingWaypoint;
   private @Nullable Vec3 queenGroundChargeDirection;
   private final Set<UUID> queenGroundChargeHits = new HashSet();
   @Nullable
   private RoyalBossEntity.@Nullable Phase pendingPhaseSignature;
   private boolean pendingPhaseTwoCrushingGravity;
   private boolean pendingPhaseThreeChronosphere;
   private QueenEntity.QueenFollowUp queuedQueenFollowUp = QueenEntity.QueenFollowUp.NONE;
   private int queuedQueenFollowUpTicks;
   private int queuedQueenLandingRetryTicks;
   private int directedFireballVolleyTicks;
   private @Nullable String lastQueenMajorAttack;
   private final int[] dreamFireballCooldownTicks = new int[3];
   private int idleWanderCooldownTicks;
   private boolean manticoreAnimationPending;
   private final RoyalEffectController royalEffects = new RoyalEffectController();
   private final Map<UUID, Vec3> frozenVelocities = new HashMap();
   private final Map<UUID, Vec3> frozenPositions = new HashMap();
   private long naturalTrailSiteId = Long.MIN_VALUE;
   private @Nullable BlockPos naturalTrailHome;

   public QueenEntity(EntityType<? extends QueenEntity> entityType, Level level) {
      super(entityType, level);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(QUEEN_MUSIC_ACTIVE, false);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return createBaseAttributes(AntarchySettings.queenHealth(), AntarchySettings.queenAttackDamage());
   }

   protected double glimmerHealthMultiplier() {
      return AntarchySettings.glimmerQueenHealthMultiplier();
   }

   protected double glimmerDamageMultiplier() {
      return AntarchySettings.glimmerQueenDamageMultiplier();
   }

   protected double glimmerCooldownMultiplier() {
      return AntarchySettings.glimmerQueenCooldownMultiplier();
   }

   public void onGlimmerSummoned(ServerLevel level, GlimmerSite.Match site, ServerPlayer summoner) {
      if (site.is("underside")) {
         this.naturalTrailHome = this.blockPosition().immutable();
         this.setNoGravity(false);
         ThoraxisUndersideManager.applyUndersideInversion(this);
         GravityApi.setAirborneGravityDirection(this, GravityDirection.UP, true, new GravityTransition(12));
         this.resetFallDistance();
      }
   }

   protected void onGlimmerFade() {
      super.onGlimmerFade();
      Level var2 = this.level();
      if (var2 instanceof ServerLevel level) {
         DimensionalTearEntity.discardQueenOwnedTears(level, this.getUUID());
      }

      this.clearQueenAbilityTelegraphs();
      this.clearQueenAttackDirector();
      this.royalEffects.clear();
      this.frozenVelocities.clear();
      this.frozenPositions.clear();
      this.releaseQueenDebris();
      this.discardFrozenVolley();
      var2 = this.level();
      if (var2 instanceof ServerLevel level) {
         RoyalBlackHoleEntity.discardOwnedBy(level, this.getUUID(), this.getBoundingBox().inflate(128.0D));
      }

      this.setRoyalAccelerated(false);
      removeAccelModifier(this.getAttribute(Attributes.MOVEMENT_SPEED), ACCEL_SPEED_ID);
      removeAccelModifier(this.getAttribute(Attributes.FLYING_SPEED), ACCEL_FLY_ID);
   }

   public int manticoreCap() {
      int cap = AntarchySettings.queenManticoreCap();
      return this.isGlimmerEcho() ? cap + 2 : cap;
   }

   protected String geoName() {
      return "queen";
   }

   protected boolean isFlyingBoss() {
      return true;
   }

   protected double groundCombatBias() {
      return 0.72D;
   }

   protected boolean managesOwnCombatLocomotion() {
      return true;
   }

   protected boolean blocksRoyalAttacksForMovement() {
      return this.brain != null && this.brain.holdsBody() || this.queenLandingStage == QueenEntity.QueenLandingStage.TELEGRAPH || this.queenLandingStage == QueenEntity.QueenLandingStage.DESCENT || this.queenLandingStage == QueenEntity.QueenLandingStage.IMPACT || this.queenLandingStage == QueenEntity.QueenLandingStage.TAKEOFF || this.queenGroundChargeWindupTicks > 0 || this.queenGroundChargeTicks > 0 || this.royalEffects.active("momentum_lock") || this.isQueenAbilityTelegraphActive();
   }

   protected boolean blocksRoyalBeamScheduling() {
      return this.directedFireballVolleyTicks > 0 || this.royalEffects.active("momentum_lock");
   }

   protected boolean acceptsRetaliationFrom(LivingEntity attacker) {
      return attacker instanceof Player || attacker instanceof KingEntity;
   }

   protected void onRoyalPhaseTransitionStarted(RoyalBossEntity.Phase previousPhase, RoyalBossEntity.Phase nextPhase) {
      this.resetQueenLandingSequence();
      this.clearQueenAbilityTelegraphs();
      this.clearQueenAttackDirector();
      this.pendingPhaseSignature = null;
      this.getNavigation().stop();
      this.setDeltaMovement(this.getDeltaMovement().scale(0.35D));
      this.playRoyalSound((SoundEvent)AntarchySoundEvents.QUEEN_ROAR.get(), nextPhase == RoyalBossEntity.Phase.THREE ? 0.66F : 0.82F);
   }

   protected void tickRoyalPhaseTransition(RoyalBossEntity.Phase nextPhase, int elapsedTicks, int remainingTicks) {
      this.getNavigation().stop();
      this.setDeltaMovement(this.getDeltaMovement().scale(0.7D));
      Level var5 = this.level();
      if (var5 instanceof ServerLevel level) {
         if (elapsedTicks % 3 == 0) {
            level.sendParticles(this.royalParticle((ParticleOptions)(nextPhase == RoyalBossEntity.Phase.THREE ? ACCEL_DUST : ParticleTypes.REVERSE_PORTAL)), this.getX(), this.getY() + (double)this.getBbHeight() * 0.55D, this.getZ(), 20, (double)this.getBbWidth() * 0.25D, (double)this.getBbHeight() * 0.25D, (double)this.getBbWidth() * 0.25D, 0.08D);
         }
      }

   }

   protected void onRoyalPhaseTransitionCompleted(RoyalBossEntity.Phase nextPhase) {
      if (nextPhase == RoyalBossEntity.Phase.TWO) {
         this.momentumLockCooldownTicks = 0;
         this.pendingPhaseSignature = RoyalBossEntity.Phase.TWO;
         this.pendingPhaseTwoCrushingGravity = true;
         this.queenLandingCooldownTicks = Math.min(this.queenLandingCooldownTicks, 100);
      } else if (nextPhase == RoyalBossEntity.Phase.THREE) {
         this.accelerationCooldownTicks = 0;
         this.queenChronosphereCooldownTicks = 0;
         this.pendingPhaseSignature = RoyalBossEntity.Phase.THREE;
         this.pendingPhaseThreeChronosphere = true;
         this.queenLandingCooldownTicks = 0;
      }

   }

   protected double biteApproachSpeed() {
      return this.queenLandingStage == QueenEntity.QueenLandingStage.GROUND_COMBAT && !this.isRoyalFlying() ? 1.9D : 1.55D;
   }

   protected double combatStandoffDistance() {
      // GROID (gem-fed): she fights close: 17 from her centre puts her heads (18 ahead) and wings over the target, not 28 off out of reach
      return this.queenLandingStage == QueenEntity.QueenLandingStage.GROUND_COMBAT && !this.isRoyalFlying() ? super.combatStandoffDistance() : 17.0D;
   }

   protected SoundEvent royalWingBuffetSound() {
      return (SoundEvent)AntarchySoundEvents.QUEEN_FLY_LOOP.get();
   }

   protected boolean royalShouldFaceTarget(LivingEntity target) {
      return this.queenGroundChargeWindupTicks <= 0 && this.queenGroundChargeTicks <= 0;
   }

   protected void onRoyalStuck(LivingEntity target) {
      switch (this.queenLandingStage) {
         case GROUND_COMBAT:
            this.beginQueenTakeoff();
            break;
         case TELEGRAPH:
         case DESCENT:
            this.resetQueenLandingSequence();
            this.queenLandingCooldownTicks = this.scaledRoyalCooldown(160);
      }

   }

   protected double biteDamageMultiplier() {
      return super.biteDamageMultiplier() * 1.33D;
   }

   protected int maxConcurrentHeadAttacks(RoyalBossEntity.Phase phase) {
      byte var10000;
      switch (phase) {
         case ONE:
         case TWO:
            var10000 = 1;
            break;
         case THREE:
            var10000 = 2;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      return var10000;
   }

   protected int biteCooldownTicks(RoyalBossEntity.Phase phase) {
      return Math.max(10, (int)Math.ceil((double)super.biteCooldownTicks(phase) * 1.5D));
   }

   protected void registerRoyalTargetGoals() {
      this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, KingEntity.class, true));
      this.targetSelector.addGoal(2, (new RoyalBossEntity.RoyalRetaliationTargetGoal()).setUnseenMemoryTicks(400));
      this.targetSelector.addGoal(3, (new NearestAttackableTargetGoal<>(this, Player.class, true)).setUnseenMemoryTicks(400));
      this.targetSelector.addGoal(4, new NearestFirstTargetGoal<>(this, Mob.class, 10, true, false, (living) -> !(living instanceof AmbientCreature) && !(living instanceof WaterAnimal) && this.canAttack(living)));
   }

   protected int selectBeamVolleyLimit(RoyalBossEntity.Phase phase) {
      int var10000;
      switch (phase) {
         case ONE:
            var10000 = AntarchySettings.queenBeamPhaseOneCap();
            break;
         case TWO:
            var10000 = AntarchySettings.queenBeamPhaseTwoCap();
            break;
         case THREE:
            var10000 = this.random.nextDouble() < AntarchySettings.queenBeamPhaseThreeMaxVolleyChance() ? AntarchySettings.queenBeamPhaseThreeCap() : Math.min(2, AntarchySettings.queenBeamPhaseThreeCap());
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      return var10000;
   }

   protected boolean shouldDistributeHeadTargets(LivingEntity primaryTarget) {
      return !(primaryTarget instanceof KingEntity);
   }

   public boolean canAttack(LivingEntity target) {
      return !target.getType().is(AntarchyTags.Entities.QUEEN_DOES_NOT_ATTACK) && super.canAttack(target);
   }

   public boolean canDamageWithRoyalAttack(LivingEntity target) {
      if (target != this && target.isAlive()) {
         if (target instanceof Player) {
            Player player = (Player)target;
            if (player.isCreative() || player.isSpectator()) {
               return false;
            }
         }

         if (!target.getType().is(AntarchyTags.Entities.QUEEN_DOES_NOT_ATTACK) && !this.isAlliedTo(target)) {
            return true;
         }
      }

      return false;
   }

   public boolean shouldPlayQueenMusic() {
      LivingEntity target = this.getTarget();
      return !this.isDeadOrDying() && target != null && target.isAlive() && this.canAttack(target);
   }

   public boolean isQueenMusicActive() {
      return this.entityData.get(QUEEN_MUSIC_ACTIVE);
   }

   protected SoundEvent royalFlyLoopSound() {
      return (SoundEvent)AntarchySoundEvents.QUEEN_FLY_LOOP.get();
   }

   protected BossEvent.BossBarColor bossBarColor() {
      return BossBarColor.PURPLE;
   }

   protected SoundEvent royalIdleSound() {
      return (SoundEvent)AntarchySoundEvents.QUEEN_IDLE.get();
   }

   protected SoundEvent royalHurtSound() {
      return (SoundEvent)AntarchySoundEvents.QUEEN_HURT.get();
   }

   protected SoundEvent royalDeathSound() {
      return (SoundEvent)AntarchySoundEvents.QUEEN_DEATH.get();
   }

   protected SoundEvent royalBiteSound() {
      return (SoundEvent)AntarchySoundEvents.QUEEN_BITE.get();
   }

   protected SoundEvent royalBeamShootSound() {
      return (SoundEvent)AntarchySoundEvents.QUEEN_BEAM_SHOOT.get();
   }

   protected SoundEvent royalBeamStartSound() {
      return (SoundEvent)AntarchySoundEvents.QUEEN_BEAM_START.get();
   }

   protected SoundEvent royalBeamLoopSound() {
      return (SoundEvent)AntarchySoundEvents.QUEEN_BEAM_LOOP.get();
   }

   protected SoundEvent royalBeamEndSound() {
      return (SoundEvent)AntarchySoundEvents.QUEEN_BEAM_END.get();
   }

   protected BeamSettings royalBeamSettings() {
      return new BeamSettings(AntarchySettings.queenBeamRange(), AntarchySettings.queenBeamTracking(), 7.5D, AntarchySettings.queenBeamDurationTicks(), AntarchySettings.queenBeamTravelTicks(), AntarchySettings.queenBeamCooldownTicks(), 6.0F, 6.0F, (float)AntarchySettings.queenBeamDamage(), 1.0F, 3, 100.0D, (float)AntarchySettings.queenBeamTerrainRadius(), 4.0F, AntarchySettings.queenBeamTerrainCap(), 1.0F, 0.08F, 15.0F, true, true);
   }

   protected BeamTerrainMode royalBeamTerrainMode() {
      return BeamTerrainMode.DESTROY;
   }

   protected RoyalBeamElement royalBeamElement(@Nullable RoyalHead head) {
      if (head == null) {
         return RoyalBeamElement.QUEEN_BLACK;
      } else {
         RoyalBeamElement var10000;
         switch (head.slot()) {
            case LEFT:
               var10000 = RoyalBeamElement.QUEEN_PURPLE;
               break;
            case CENTER:
               var10000 = RoyalBeamElement.QUEEN_BLACK;
               break;
            case RIGHT:
               var10000 = RoyalBeamElement.QUEEN_RED;
               break;
            default:
               throw new IncompatibleClassChangeError();
         }

         return var10000;
      }
   }

   protected boolean royalBeamUsesTrackedAim() {
      return false;
   }

   public static boolean isFieldImmune(Entity entity) {
      return entity.getType().is(AntarchyTags.Entities.QUEEN_DOES_NOT_ATTACK);
   }

   private AABB queenEffectBounds(double radius) {
      double centerY = this.getY() + (double)this.getBbHeight() * 0.5D;
      return new AABB(this.getX() - radius, centerY - radius, this.getZ() - radius, this.getX() + radius, centerY + radius, this.getZ() + radius);
   }

   private boolean withinQueenEffectRange(Entity entity, double radius) {
      double dx = entity.getX() - this.getX();
      double dz = entity.getZ() - this.getZ();
      double centerY = this.getY() + (double)this.getBbHeight() * 0.5D;
      double entityY = entity.getY() + (double)entity.getBbHeight() * 0.5D;
      return dx * dx + dz * dz <= radius * radius && Math.abs(entityY - centerY) <= radius;
   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide) {
         this.entityData.set(QUEEN_MUSIC_ACTIVE, this.shouldPlayQueenMusic());
      }

      if (!this.level().isClientSide && !this.isDeadOrDying() && !this.isRemoved()) {
         if (this.strandedDebrisSweepPending) {
            Level var2 = this.level();
            if (var2 instanceof ServerLevel) {
               ServerLevel sweepLevel = (ServerLevel)var2;
               this.strandedDebrisSweepPending = false;
               this.sweepStrandedDebris(sweepLevel);
            }
         }

         this.tickFrozenVolley();
         this.tickTrackedDebris();
         if (this.isRoyalPhaseTransitionActive()) {
            this.royalEffects.tick();
         } else {
            LivingEntity target = this.getTarget();
            this.brain.tick(target != null && target.isAlive() && this.canAttack(target) ? target : null);
            if (target != null && target.isAlive() && this.canAttack(target)) {
               this.tickQueenAttackDirector(target);
               this.tickQueenLandingSequence(target);
            } else {
               this.clearQueenAttackDirector();
               this.resetQueenLandingSequence();
               this.tickIdleWander();
            }

            this.tickQueenAbilityTelegraphs();
            if (this.blocksRoyalAttacksForMovement() || this.brain.outOfPhase()) {
               this.royalEffects.tick();
            } else {
               this.tickManticoreSummon();
               this.tickPendingManticoreAnimation();
               if (this.getTarget() != null) this.brain.act();
               this.tickQueenAbilities();
               if (this.isQueenAbilityTelegraphActive()) {
                  this.royalEffects.tick();
               } else {
                  this.tickDreamFireballs();
                  this.tickDirectedFireballVolley();
                  this.royalEffects.tick();
               }
            }
         }
      }
   }

   private void tickQueenLandingSequence(LivingEntity target) {
      if (this.queenLandingStage == QueenEntity.QueenLandingStage.AERIAL && !this.isRoyalFlying()) {
         this.setRoyalFlying(true);
      }

      if (this.queenLandingStage == QueenEntity.QueenLandingStage.AERIAL && this.isRoyalFlying() && !this.isQueenAbilityTelegraphActive() && !this.royalEffects.active("momentum_lock") && this.queenLandingCooldownTicks-- <= 0 && this.brain.wantsGround()) {   // GROID: earned: the target on the ground near her for 3 s
         this.beginQueenLanding(target);
      }

      switch (this.queenLandingStage) {
         case GROUND_COMBAT:
            if (!this.royalEffects.active("momentum_lock")) {
               this.tickQueenGroundCharge(target);
            }

            if (--this.queenLandingStageTicks <= 0 || this.royalElevatedTargetTicks() >= 40 || this.brain.read.distance() > 30.0D) {
               this.beginQueenTakeoff();
            }
            break;
         case TELEGRAPH:
            this.getNavigation().stop();
            this.setDeltaMovement(this.getDeltaMovement().scale(0.72D));
            this.tickQueenLandingIndicator();
            if (--this.queenLandingStageTicks <= 0) {
               this.queenLandingStage = QueenEntity.QueenLandingStage.DESCENT;
               this.queenLandingStageTicks = 120;
               this.playRoyalSound((SoundEvent)AntarchySoundEvents.QUEEN_FLY_LOOP.get(), 0.72F);
            }
            break;
         case DESCENT:
            Vec3 landing = this.queenLandingWaypoint;
            if (landing == null) {
               this.resetQueenLandingSequence();
               return;
            }

            this.setRoyalFlying(true);
            this.getMoveControl().setWantedPosition(landing.x, landing.y, landing.z, 1.15D);
            this.tickQueenLandingIndicator();
            boolean reachedLanding = this.position().distanceToSqr(landing) <= 2.25D || this.onGround() && this.position().distanceToSqr(landing) <= 36.0D;
            if (reachedLanding) {
               this.setRoyalFlying(false);
               this.queenLandingStage = QueenEntity.QueenLandingStage.IMPACT;
               this.queenLandingStageTicks = 18;
               this.triggerAnim("brain_action", "land");      // GROID (gem-fed): she sets down without a sound, no stomp
               this.landingStompPending = false;
            } else if (--this.queenLandingStageTicks <= 0) {
               this.resetQueenLandingSequence();
               this.queenLandingCooldownTicks = this.scaledRoyalCooldown(160);
            }
            break;
         case IMPACT:
            this.getNavigation().stop();
            this.setDeltaMovement(Vec3.ZERO);
            if (this.landingStompPending && this.queenLandingStageTicks <= 12) {
               this.landingStompPending = false;
               this.performGravityStomp((ServerLevel)this.level(), target, false);
            }

            if (--this.queenLandingStageTicks <= 0) {
               this.queenLandingStage = QueenEntity.QueenLandingStage.GROUND_COMBAT;
               this.queenLandingStageTicks = 240;
               this.queenGroundChargeCooldownTicks = 20;
               this.queenLandingWaypoint = null;
            }
            break;
         case TAKEOFF:
            if (--this.queenLandingStageTicks <= 0) {
               this.queenLandingStage = QueenEntity.QueenLandingStage.AERIAL;
               this.queenLandingCooldownTicks = this.scaledRoyalCooldown(220 + this.random.nextInt(81));
            }
         case AERIAL:
      }

   }

   private void beginQueenLanding(LivingEntity target) {
      this.queenLandingWaypoint = this.findQueenLandingPoint(target);
      if (this.queenLandingWaypoint == null) {
         this.queenLandingCooldownTicks = 100;
      } else {
         this.queenLandingStage = QueenEntity.QueenLandingStage.TELEGRAPH;
         this.queenLandingStageTicks = 30;
         this.playRoyalSound((SoundEvent)AntarchySoundEvents.QUEEN_ROAR.get(), 1.08F);
      }
   }

   private @Nullable Vec3 findQueenLandingPoint(LivingEntity target) {
      Vec3 away = this.position().subtract(target.position()).multiply(1.0D, 0.0D, 1.0D);
      double baseAngle = away.lengthSqr() > 1.0E-4D ? Math.atan2(away.z, away.x) : this.random.nextDouble() * (double)((float)Math.PI * 2F);
      boolean inverted = GravityApi.isGravityInverted(this);
      double[] radii = new double[]{20.0D, 23.0D, 17.0D, 14.0D, 10.0D};

      for(int angleIndex = 0; angleIndex < 12; ++angleIndex) {
         double angle = baseAngle + (double)((float)angleIndex * ((float)Math.PI * 2F)) / 12.0D;

         for(double radius : radii) {
            double x = target.getX() + Math.cos(angle) * radius;
            double z = target.getZ() + Math.sin(angle) * radius;
            double y = inverted ? this.ceilingYAbove(x, z, target.getY() - 1.0D) - 0.1D : this.groundYBelow(x, z, target.getY() + 1.0D) + 0.1D;
            Vec3 candidate = new Vec3(x, y, z);
            AABB box = this.getBoundingBox().move(candidate.x - this.getX(), candidate.y - this.getY(), candidate.z - this.getZ());
            if (this.royalBoxClear(box)) {
               return candidate;
            }
         }
      }

      double fallbackY = inverted ? this.ceilingYAbove(target.getX(), target.getZ(), target.getY() - 1.0D) - 0.1D : this.groundYBelow(target.getX(), target.getZ(), target.getY() + 1.0D) + 0.1D;
      Vec3 fallback = new Vec3(target.getX(), fallbackY, target.getZ());
      AABB fallbackBox = this.getBoundingBox().move(fallback.x - this.getX(), fallback.y - this.getY(), fallback.z - this.getZ());
      return this.royalBoxClear(fallbackBox) ? fallback : null;
   }

   private void tickQueenLandingIndicator() {
      Level progress$t = this.level();
      if (progress$t instanceof ServerLevel level) {
         if (this.queenLandingWaypoint != null && this.tickCount % 2 == 0) {
            double progress = this.queenLandingStage == QueenEntity.QueenLandingStage.TELEGRAPH ? 1.0D - (double)this.queenLandingStageTicks / 30.0D : 1.0D;
            double radius = Mth.lerp(progress, 4.0D, 24.0D);
            Vec3 indicator = this.queenLandingWaypoint.add(GravityRotationUtil.vecPlayerToWorld(0.0D, 0.2D, 0.0D, GravityApi.getGravityDirection(this)));

            for(int index = 0; index < 40; ++index) {
               double angle = (double)(((float)Math.PI * 2F) * (float)index) / 40.0D;
               level.sendParticles(this.royalParticle(ParticleTypes.REVERSE_PORTAL), this.queenLandingWaypoint.x + Math.cos(angle) * radius, indicator.y, this.queenLandingWaypoint.z + Math.sin(angle) * radius, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }

            return;
         }
      }

   }

   private void beginQueenTakeoff() {
      this.clearQueenGroundCharge();
      this.queenLandingStage = QueenEntity.QueenLandingStage.TAKEOFF;
      this.queenLandingStageTicks = 30;
      this.triggerAnim("brain_action", "takeoff");
      this.playRoyalSound((SoundEvent)AntarchySoundEvents.QUEEN_FLY_LOOP.get(), 0.9F);
      Level var2 = this.level();
      if (var2 instanceof ServerLevel level) {
         this.spawnQueenWingPressure(level);
         level.sendParticles(this.royalParticle(ParticleTypes.REVERSE_PORTAL), this.getX(), this.getY() + (double)this.getBbHeight() * 0.4D, this.getZ(), 60, 7.0D, 1.0D, 7.0D, 0.12D);
      }

      this.setRoyalFlying(true);
      this.addGravityAwareImpulse(this, GravityRotationUtil.vecPlayerToWorld(0.0D, 0.42D, 0.0D, GravityApi.getGravityDirection(this)));
      this.hasImpulse = true;
   }

   private void resetQueenLandingSequence() {
      this.clearQueenGroundCharge();
      this.landingStompPending = false;
      if (this.queenLandingStage != QueenEntity.QueenLandingStage.AERIAL) {
         this.setRoyalFlying(true);
      }

      this.queenLandingStage = QueenEntity.QueenLandingStage.AERIAL;
      this.queenLandingStageTicks = 0;
      this.queenLandingWaypoint = null;
      if (this.queenLandingCooldownTicks <= 0) {
         this.queenLandingCooldownTicks = 100;
      }

   }

   private void tickQueenGroundCharge(LivingEntity target) {
      if (this.queenGroundChargeWindupTicks > 0) {
         this.getNavigation().stop();
         this.setDeltaMovement(this.getDeltaMovement().scale(0.45D));
         if (this.queenGroundChargeWindupTicks > 18) {
            this.getLookControl().setLookAt(target, 90.0F, 90.0F);
            Vec3 aim = target.position().subtract(this.position()).multiply(1.0D, 0.0D, 1.0D);
            if (aim.lengthSqr() > 1.0E-4D) {
               this.queenGroundChargeDirection = aim.normalize();
               float yaw = (float)(Mth.atan2(-aim.x, aim.z) * (double)(180F / (float)Math.PI));
               this.setYRot(Mth.rotLerp(0.35F, this.getYRot(), yaw));
               this.yBodyRot = this.getYRot();
            }
         } else if (this.queenGroundChargeDirection != null && this.tickCount % 2 == 0) {
            Level var10 = this.level();
            if (var10 instanceof ServerLevel) {
               ServerLevel level = (ServerLevel)var10;
               this.spawnQueenChargeLane(level, this.queenGroundChargeDirection);
            }
         }

         if (--this.queenGroundChargeWindupTicks <= 0) {
            if (this.queenGroundChargeDirection != null) {
               this.queenGroundChargeTicks = 14;
               this.queenGroundChargeHits.clear();
            } else {
               this.finishQueenGroundCharge();
            }
         }

      } else if (this.queenGroundChargeTicks > 0 && this.queenGroundChargeDirection != null) {
         Vec3 direction = this.queenGroundChargeDirection;
         Vec3 movement = this.getDeltaMovement();
         this.setDeltaMovement(direction.x * 1.45D, movement.y, direction.z * 1.45D);
         this.setYRot((float)(Mth.atan2(-direction.x, direction.z) * (double)(180F / (float)Math.PI)));
         this.yBodyRot = this.getYRot();
         this.hasImpulse = true;
         Level var5 = this.level();
         if (var5 instanceof ServerLevel) {
            ServerLevel level = (ServerLevel)var5;
            this.applyQueenGroundChargeHits(level, direction);
         }

         if (--this.queenGroundChargeTicks <= 0) {
            this.finishQueenGroundCharge();
         }

      } else if (this.queenGroundChargeCooldownTicks-- <= 0 && !(target.position().multiply(1.0D, 0.0D, 1.0D).distanceToSqr(this.position().multiply(1.0D, 0.0D, 1.0D)) < 484.0D)) {
         this.queenGroundChargeDirection = target.position().subtract(this.position()).multiply(1.0D, 0.0D, 1.0D).normalize();
         this.queenGroundChargeWindupTicks = 28;
         this.playRoyalSound((SoundEvent)AntarchySoundEvents.QUEEN_ROAR.get(), 1.12F);
         Level movement = this.level();
         if (movement instanceof ServerLevel) {
            ServerLevel level = (ServerLevel)movement;
            level.sendParticles(this.royalParticle(ACCEL_DUST), this.getX(), this.getY() + (double)this.getBbHeight() * 0.35D, this.getZ(), 32, (double)this.getBbWidth() * 0.2D, 0.6D, (double)this.getBbWidth() * 0.2D, 0.04D);
         }

      }
   }

   private void applyQueenGroundChargeHits(ServerLevel level, Vec3 direction) {
      float damage = (float)((double)this.royalAttackDamage() * 1.1D);
      DamageSource source = this.damageSources().mobAttack(this);
      AABB hitBox = this.getBoundingBox().inflate(1.5D);

      for(LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, hitBox, (entity) -> entity.isAlive() && entity != this && this.canDamageWithRoyalAttack(entity))) {
         Vec3 offset = living.position().subtract(this.position()).multiply(1.0D, 0.0D, 1.0D);
         double lateral = Math.abs(offset.x * direction.z - offset.z * direction.x);
         if (!(offset.dot(direction) < (double)(-this.getBbWidth()) * 0.15D) && !(lateral > 5.5D + (double)living.getBbWidth() * 0.5D) && this.queenGroundChargeHits.add(living.getUUID())) {
            living.hurt(source, damage);
            if (!(living instanceof RoyalBossEntity)) {
               Vec3 lift = GravityRotationUtil.vecPlayerToWorld(0.0D, 0.55D, 0.0D, GravityApi.getGravityDirection(living));
               this.addGravityAwareImpulse(living, direction.scale(2.2D).add(lift));
               living.hasImpulse = true;
               living.hurtMarked = true;
            }

            level.sendParticles(this.royalParticle(ParticleTypes.CRIT), living.getX(), living.getY() + (double)living.getBbHeight() * 0.5D, living.getZ(), 16, 0.5D, 0.6D, 0.5D, 0.1D);
         }
      }

      if (!this.isGlimmerEcho() && this.queenGroundChargeTicks % 4 == 0) {
         Vec3 front = this.position().add(direction.scale((double)this.getBbWidth() * 0.5D + 1.0D));
         RoyalBlockDestruction.destroySphere(level, this, front.add(0.0D, 2.0D, 0.0D), 3.5D, 24, 60.0D, 0.1F);
      }

   }

   private void spawnQueenChargeLane(ServerLevel level, Vec3 direction) {
      Vec3 side = new Vec3(-direction.z, 0.0D, direction.x);
      Vec3 start = this.position().add(GravityRotationUtil.vecPlayerToWorld(0.0D, 0.2D, 0.0D, GravityApi.getGravityDirection(this)));
      double length = (double)this.getBbWidth() * 0.5D + 24.0D;

      for(int segment = 0; segment <= 14; ++segment) {
         Vec3 along = start.add(direction.scale(length * (double)segment / 14.0D));

         for(int edge = -1; edge <= 1; edge += 2) {
            Vec3 point = along.add(side.scale((double)edge * 5.5D));
            level.sendParticles(this.royalParticle(ACCEL_DUST), point.x, point.y, point.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
         }
      }

   }

   private void finishQueenGroundCharge() {
      this.queenGroundChargeTicks = 0;
      this.queenGroundChargeWindupTicks = 0;
      this.queenGroundChargeDirection = null;
      this.queenGroundChargeCooldownTicks = this.scaledRoyalCooldown(80 + this.random.nextInt(41));
   }

   private void clearQueenGroundCharge() {
      this.queenGroundChargeHits.clear();
      this.queenGroundChargeCooldownTicks = 0;
      this.queenGroundChargeWindupTicks = 0;
      this.queenGroundChargeTicks = 0;
      this.queenGroundChargeDirection = null;
   }

   private void tickDreamFireballs() {
      if (!this.isRoyalRecoveryActive()) {
         Level target$t = this.level();
         if (target$t instanceof ServerLevel) {
            final ServerLevel level = (ServerLevel)target$t;
            LivingEntity target = this.getTarget();
            if (target != null && target.isAlive() && this.canAttack(target)) {
               for(final RoyalHead head : new RoyalHead[]{this.royalHead(RoyalHead.Slot.LEFT), this.royalHead(RoyalHead.Slot.CENTER), this.royalHead(RoyalHead.Slot.RIGHT)}) {
                  int index = head.slot().ordinal();
                  if (this.dreamFireballCooldownTicks[index] > 0) {
                     int var10002 = this.dreamFireballCooldownTicks[index]--;
                  } else {
                     double minimumRange = this.directedFireballVolleyTicks > 0 ? 6.0D : 12.0D;
                     double maximumRange = this.directedFireballVolleyTicks > 0 ? 64.0D : 52.0D;
                     if (head.readyToAttack() && !((double)this.distanceTo(target) < minimumRange) && !((double)this.distanceTo(target) > maximumRange)) {
                        int cooldown = this.cooldown(180);
                        final RoyalHead.Slot slot = head.slot();
                        LivingEntity fireballTarget$v = target;
                        if (this.directedFireballVolleyTicks > 0) {
                           LivingEntity assignedTarget = head.target(level);
                           if (assignedTarget != null && this.canAttack(assignedTarget)) {
                              fireballTarget$v = assignedTarget;
                           }
                        }
                        final LivingEntity fireballTarget = fireballTarget$v;   // GROID: the decompiler made it final before its last assignment

                        if (!this.beginRoyalAttack("dream_fireball_" + slot.name(), this.headLane(head), cooldown, 12, 1, 5, new RoyalAttackScheduler.Action() {
                           public void onStart() {
                              head.startShoot();
                              QueenEntity.this.triggerAnim(slot.controllerName(), "shoot");
                           }

                           public void onActive(int elapsedTicks) {
                              Vec3 origin = QueenEntity.this.headAnchor(head);
                              Vec3 direction = fireballTarget.getEyePosition().subtract(origin).normalize();
                              RoyalElementalProjectileEntity projectile = RoyalElementalProjectileEntity.create(level, QueenEntity.this, RoyalBeamElement.DREAM_FIRE, origin, direction);
                              level.addFreshEntity(projectile);
                              QueenEntity.this.playRoyalSound((SoundEvent)AntarchySoundEvents.QUEEN_BEAM_SHOOT.get(), 0.9F);
                           }

                           public void onComplete() {
                              head.stopShoot();
                           }
                        })) {
                           this.dreamFireballCooldownTicks[index] = this.scaledRoyalCooldown(cooldown);
                        }
                     }
                  }
               }

            }
         }
      }
   }

   private void tickQueenAttackDirector(LivingEntity target) {
      if (this.queuedQueenFollowUp != QueenEntity.QueenFollowUp.NONE) {
         if (this.queuedQueenFollowUpTicks-- <= 0) {
            QueenEntity.QueenFollowUp followUp = this.queuedQueenFollowUp;
            switch (followUp) {
               case FIREBALL_VOLLEY:
                  this.clearQueuedQueenFollowUp();
                  this.primeDirectedFireballVolley();
                  break;
               case LANDING:
                  if (this.queenLandingStage == QueenEntity.QueenLandingStage.AERIAL && this.isRoyalFlying()) {
                     this.clearQueuedQueenFollowUp();
                     this.queenLandingCooldownTicks = 0;
                  } else if (--this.queuedQueenLandingRetryTicks <= 0) {
                     this.clearQueuedQueenFollowUp();
                  } else {
                     this.queuedQueenFollowUpTicks = 0;
                  }
                  break;
               case ACCELERATION_VOLLEY:
                  this.clearQueuedQueenFollowUp();
                  this.primeDirectedFireballVolley();
                  this.queueQueenFollowUp(QueenEntity.QueenFollowUp.LANDING, 55);
               case NONE:
            }

         }
      }
   }

   private void queueQueenFollowUp(QueenEntity.QueenFollowUp followUp, int delayTicks) {
      this.queuedQueenFollowUp = followUp;
      this.queuedQueenFollowUpTicks = Math.max(0, delayTicks);
      this.queuedQueenLandingRetryTicks = followUp == QueenEntity.QueenFollowUp.LANDING ? 60 : 0;
   }

   private void clearQueuedQueenFollowUp() {
      this.queuedQueenFollowUp = QueenEntity.QueenFollowUp.NONE;
      this.queuedQueenFollowUpTicks = 0;
      this.queuedQueenLandingRetryTicks = 0;
   }

   private void clearQueenAttackDirector() {
      this.clearQueuedQueenFollowUp();
      this.directedFireballVolleyTicks = 0;
   }

   private void primeDirectedFireballVolley() {
      this.directedFireballVolleyTicks = 60;
      this.stopRoyalBeamsForDirectedAttack();

      for(RoyalHead.Slot slot : RoyalHead.Slot.values()) {
         int index = slot.ordinal();
         this.dreamFireballCooldownTicks[index] = 0;
         this.attackScheduler.resetCooldown("dream_fireball_" + slot.name());
      }

   }

   private void tickDirectedFireballVolley() {
      if (this.directedFireballVolleyTicks > 0 && !this.isRoyalRecoveryActive()) {
         boolean allCommitted = true;

         for(int cooldown : this.dreamFireballCooldownTicks) {
            if (cooldown <= 0) {
               allCommitted = false;
               break;
            }
         }

         if (allCommitted || --this.directedFireballVolleyTicks <= 0) {
            this.directedFireballVolleyTicks = 0;
         }

      }
   }

   private void tickIdleWander() {
      if (this.idleWanderCooldownTicks-- <= 0) {
         this.idleWanderCooldownTicks = 80 + this.random.nextInt(80);
         if (this.naturalTrailHome != null) {
            double distanceSquared = this.distanceToSqr((double)this.naturalTrailHome.getX() + 0.5D, (double)this.naturalTrailHome.getY() + 0.5D, (double)this.naturalTrailHome.getZ() + 0.5D);
            if (distanceSquared > 2304.0D) {
               this.getMoveControl().setWantedPosition((double)this.naturalTrailHome.getX() + 0.5D, (double)this.naturalTrailHome.getY() + 0.5D, (double)this.naturalTrailHome.getZ() + 0.5D, 1.0D);
            } else {
               double angle = this.random.nextDouble() * (double)((float)Math.PI * 2F);
               double radius = 6.0D + this.random.nextDouble() * 22.0D;
               double wx = (double)this.naturalTrailHome.getX() + 0.5D + Math.cos(angle) * radius;
               double wz = (double)this.naturalTrailHome.getZ() + 0.5D + Math.sin(angle) * radius;
               double wy = (double)this.naturalTrailHome.getY() - 2.0D - this.random.nextDouble() * 7.0D;
               this.getMoveControl().setWantedPosition(wx, wy, wz, 0.7D);
            }
         } else {
            double angle = this.random.nextDouble() * (double)((float)Math.PI * 2F);
            double radius = 6.0D + this.random.nextDouble() * 14.0D;
            double wx = this.getX() + Math.cos(angle) * radius;
            double wz = this.getZ() + Math.sin(angle) * radius;
            this.getMoveControl().setWantedPosition(wx, this.groundYBelow(wx, wz), wz, 0.7D);
         }
      }
   }

   public static @Nullable QueenEntity spawnFromUndersideTrail(ServerLevel level, BlockPos spawnPos, BlockPos homePos, long siteId, float yaw) {
      if (ThoraxisUndersideManager.isThoraxis(level) && spawnPos.getY() < 0) {
         AABB siteBounds = (new AABB(homePos)).inflate(160.0D);
         List<QueenEntity> existing = level.getEntitiesOfClass(QueenEntity.class, siteBounds, (queenx) -> queenx.naturalTrailSiteId == siteId && queenx.isAlive());
         if (!existing.isEmpty()) {
            return (QueenEntity)existing.get(0);
         } else if (!level.hasChunksAt(spawnPos.offset(-16, -2, -16), spawnPos.offset(16, 18, 16))) {
            return null;
         } else {
            QueenEntity queen = (QueenEntity)((EntityType)AntarchyObjects.QUEEN.get()).create(level);
            if (queen == null) {
               return null;
            } else {
               queen.moveTo((double)spawnPos.getX() + 0.5D, (double)spawnPos.getY(), (double)spawnPos.getZ() + 0.5D, yaw, 0.0F);
               if (!level.noCollision(queen, queen.getBoundingBox())) {
                  return null;
               } else {
                  queen.finalizeSpawn(level, level.getCurrentDifficultyAt(spawnPos), MobSpawnType.CHUNK_GENERATION, (SpawnGroupData)null, (CompoundTag)null);
                  queen.naturalTrailSiteId = siteId;
                  queen.naturalTrailHome = homePos.immutable();
                  queen.setPersistenceRequired();
                  queen.setNoGravity(false);
                  ThoraxisUndersideManager.applyUndersideInversion(queen);
                  GravityApi.setAirborneGravityDirection(queen, GravityDirection.UP, true, new GravityTransition(12));
                  queen.resetFallDistance();
                  return level.addFreshEntity(queen) ? queen : null;
               }
            }
         }
      } else {
         return null;
      }
   }

   private int cooldown(int base) {
      return this.royalEffects.active("acceleration") ? Math.max(20, base / 2) : base;
   }

   private void tickManticoreSummon() {
      if (!this.isRoyalRecoveryActive()) {
         if (this.manticoreSummonCooldownTicks > 0) {
            --this.manticoreSummonCooldownTicks;
         } else {
            Level target$t = this.level();
            if (target$t instanceof ServerLevel) {
               ServerLevel serverLevel = (ServerLevel)target$t;
               LivingEntity target = this.getTarget();
               if (target != null && target.isAlive() && this.canAttack(target)) {
                  int currentCount = ManticoreEntity.countSummonedBy(serverLevel, this.getUUID());
                  int cap = this.manticoreCap();
                  if (currentCount >= cap) {
                     this.manticoreSummonCooldownTicks = 20;
                  } else {
                     int requested = AntarchySettings.queenManticoreSummonCount() + (this.isGlimmerEcho() ? 1 : 0);
                     int summonCount = Math.min(requested, cap - currentCount);
                     int spawned = this.spawnManticoreTears(serverLevel, target, summonCount);
                     this.manticoreSummonCooldownTicks = spawned > 0 ? this.scaledRoyalCooldown(this.cooldown(Math.max(20, AntarchySettings.queenManticoreSummonCooldownTicks()))) : 20;
                     if (spawned > 0) {
                        this.startRoyalRecovery(45);
                        this.manticoreAnimationPending = true;
                        this.playRoyalSound((SoundEvent)AntarchySoundEvents.QUEEN_ROAR.get(), 0.8F + this.random.nextFloat() * 0.12F);
                        serverLevel.sendParticles(this.royalParticle(ParticleTypes.PORTAL), this.getX(), this.getY() + 2.0D, this.getZ(), 36, 3.0D, 2.0D, 3.0D, 0.15D);
                     }

                  }
               }
            }
         }
      }
   }

   private void tickPendingManticoreAnimation() {
      if (this.manticoreAnimationPending && this.attackScheduler.ready("manticore_summon_animation", RoyalAttackLane.BODY)) {
         if (this.beginRoyalAttack("manticore_summon_animation", RoyalAttackLane.BODY, 1, 0, 1, this.animationRecovery(59, 0, 1, 0), new RoyalAttackScheduler.Action() {
            public void onStart() {
               QueenEntity.this.manticoreAnimationPending = false;
               QueenEntity.this.triggerAnim("body_action", "minion_spawn");
            }
         })) {
            this.manticoreAnimationPending = false;
         }

      }
   }

   private int spawnManticoreTears(ServerLevel level, LivingEntity target, int count) {
      int pairs = Math.max(1, Math.min(3, (count + 1) / 2));
      int created = 0;
      int remaining = count;
      Vec3 towardTarget = target.position().subtract(this.position()).multiply(1.0D, 0.0D, 1.0D);
      if (towardTarget.lengthSqr() < 1.0E-4D) {
         towardTarget = this.getViewVector(1.0F).multiply(1.0D, 0.0D, 1.0D);
      }

      towardTarget = towardTarget.normalize();
      Vec3 behindTarget = target.position().add(towardTarget.scale(8.0D));
      Vec3 lateral = new Vec3(-towardTarget.z, 0.0D, towardTarget.x);
      float tearYaw = (float)Math.toDegrees(Math.atan2(-towardTarget.x, towardTarget.z));
      double vertical = GravityApi.isGravityInverted(this) ? -2.0D : 2.0D;

      for(int i = 0; i < pairs; ++i) {
         double forwardScatter = 3.0D + this.random.nextDouble() * 9.0D;
         double lateralScatter = (this.random.nextDouble() * 2.0D - 1.0D) * 11.0D;
         double heightScatter = (this.random.nextDouble() * 2.0D - 1.0D) * 3.0D;
         Vec3 pairCenter = behindTarget.add(towardTarget.scale(forwardScatter)).add(lateral.scale(lateralScatter)).add(0.0D, vertical + heightScatter, 0.0D);
         double pairAngle = this.random.nextDouble() * (double)((float)Math.PI * 2F);
         Vec3 pairDirection = towardTarget.scale(Math.cos(pairAngle)).add(lateral.scale(Math.sin(pairAngle)));
         double pairSeparation = 3.5D + this.random.nextDouble() * 3.0D;
         Vec3 firstPos = pairCenter.add(pairDirection.scale(pairSeparation));
         Vec3 secondPos = pairCenter.add(pairDirection.scale(-pairSeparation));
         int firstCount = Math.min(3, (remaining + 1) / 2);
         int secondCount = Math.min(3, remaining / 2);
         DimensionalTearEntity first = DimensionalTearEntity.createQueenManticoreTear(level, firstPos, tearYaw, 240, this.getUUID(), firstCount);
         DimensionalTearEntity second = DimensionalTearEntity.createQueenManticoreTear(level, secondPos, tearYaw, 240, this.getUUID(), secondCount);
         first.linkTo(second);
         second.linkTo(first);
         GlimmerEchoes.markSummon(this, first);
         GlimmerEchoes.markSummon(this, second);
         level.addFreshEntity(first);
         level.addFreshEntity(second);
         ++created;
         remaining -= firstCount + secondCount;
      }

      return created;
   }

   private void tickQueenAbilities() {
      if (!this.isRoyalRecoveryActive()) {
         if (this.gravityStompCooldownTicks > 0) {
            --this.gravityStompCooldownTicks;
         }

         if (this.momentumLockCooldownTicks > 0) {
            --this.momentumLockCooldownTicks;
         }

         if (this.crushingGravityCooldownTicks > 0) {
            --this.crushingGravityCooldownTicks;
         }

         if (this.accelerationCooldownTicks > 0) {
            --this.accelerationCooldownTicks;
         }

         if (this.queenChronosphereCooldownTicks > 0) {
            --this.queenChronosphereCooldownTicks;
         }

         if (this.blackHoleCooldownTicks > 0) {
            --this.blackHoleCooldownTicks;
         }

         if (this.debrisCycloneCooldownTicks > 0) {
            --this.debrisCycloneCooldownTicks;
         }

         if (this.graviticUpheavalCooldownTicks > 0) {
            --this.graviticUpheavalCooldownTicks;
         }

         Level target$t = this.level();
         if (target$t instanceof ServerLevel) {
            final ServerLevel level = (ServerLevel)target$t;
            final LivingEntity target = this.getTarget();
            if (target != null && target.isAlive()) {
               if (this.queuedQueenFollowUp == QueenEntity.QueenFollowUp.NONE && this.directedFireballVolleyTicks <= 0 && !this.attackScheduler.laneBusy(RoyalAttackLane.BODY)) {
                  RoyalBossEntity.Phase phase = this.phase();
                  boolean accelerationBlocksMajor = this.accelerationMajorBlockTicks > 0 && !this.pendingPhaseThreeChronosphere;
                  boolean majorBusy = this.royalEffects.active("momentum_lock") || this.royalEffects.active("crushing_gravity") || accelerationBlocksMajor || this.royalEffects.active("gravitic_upheaval");
                  String[] var10000;
                  switch (phase) {
                     case ONE:
                        var10000 = new String[]{"black_hole", "crushing_gravity", "debris_cyclone"};   // GROID: the gravity stomp is replaced by her body blows (gem-fed)
                        break;
                     case TWO:
                        var10000 = new String[]{"black_hole", "momentum_lock", "crushing_gravity", "debris_cyclone", "gravitic_upheaval"};
                        break;
                     case THREE:
                        var10000 = new String[]{"black_hole", "momentum_lock", "crushing_gravity", "acceleration", "queen_chronosphere", "debris_cyclone", "gravitic_upheaval"};
                        break;
                     default:
                        throw new IncompatibleClassChangeError();
                  }

                  String[] candidates = var10000;
                  String forcedAttack = this.pendingPhaseSignature == RoyalBossEntity.Phase.TWO ? "momentum_lock" : (this.pendingPhaseSignature == RoyalBossEntity.Phase.THREE ? "acceleration" : (phase == RoyalBossEntity.Phase.TWO && this.pendingPhaseTwoCrushingGravity ? "crushing_gravity" : (phase == RoyalBossEntity.Phase.THREE && this.pendingPhaseThreeChronosphere ? "queen_chronosphere" : null)));
                  String chosen$v = forcedAttack != null && this.queenAttackReady(forcedAttack, phase, majorBusy) ? forcedAttack : this.attackScheduler.chooseWeighted(candidates, (id) -> this.queenAttackReady(id, phase, majorBusy) && !id.equals(this.lastQueenMajorAttack) ? this.queenAttackWeight(id, phase) : 0, this.random);
                  if (chosen$v == null && this.lastQueenMajorAttack != null && this.queenAttackReady(this.lastQueenMajorAttack, phase, majorBusy) && Arrays.asList(candidates).contains(this.lastQueenMajorAttack) && this.queenAttackWeight(this.lastQueenMajorAttack, phase) > 0) {
                     chosen$v = this.lastQueenMajorAttack;
                  }
                  final String chosen = chosen$v;   // GROID: the decompiler made it final before its last assignment

                  if (chosen != null) {
                     short var17;   // GROID: halved: she waited 9 to 25 s between abilities
                     switch (chosen) {
                        case "gravity_stomp":
                           var17 = 90;
                           break;
                        case "black_hole":
                           var17 = 170;
                           break;
                        case "momentum_lock":
                           var17 = 210;
                           break;
                        case "crushing_gravity":
                           var17 = 180;
                           break;
                        case "queen_chronosphere":
                           var17 = 250;
                           break;
                        case "debris_cyclone":
                           var17 = 130;
                           break;
                        case "gravitic_upheaval":
                           var17 = 210;
                           break;
                        default:
                           var17 = 250;
                     }

                     final int cooldown = var17;
                     RoyalAttackLane lane = "black_hole".equals(chosen) ? RoyalAttackLane.CENTER_HEAD : RoyalAttackLane.HAZARD;
                     int actionWindup = this.queenAbilityWindup(chosen);   // GROID: the decompiler left out its declaration
                     int actionAnimationTicks = !"momentum_lock".equals(chosen) && !"crushing_gravity".equals(chosen) && !"acceleration".equals(chosen) && !"queen_chronosphere".equals(chosen) && !"debris_cyclone".equals(chosen) && !"gravitic_upheaval".equals(chosen) ? 25 : 55;
                     int actionRecovery = this.animationRecovery(actionAnimationTicks, actionWindup, 1, 14);
                     if (this.beginRoyalAttack(chosen, lane, this.cooldown(cooldown), actionWindup, 1, actionRecovery, new RoyalAttackScheduler.Action() {
                        public void onStart() {
                           if (!"momentum_lock".equals(chosen) && !"crushing_gravity".equals(chosen) && !"acceleration".equals(chosen) && !"queen_chronosphere".equals(chosen) && !"debris_cyclone".equals(chosen) && !"gravitic_upheaval".equals(chosen)) {
                              if ("black_hole".equals(chosen)) {
                                 QueenEntity.this.royalHead(RoyalHead.Slot.CENTER).startShoot();
                              }
                           } else {
                              QueenEntity.this.triggerAnim("wing_action", "wing_gust");
                           }

                           QueenEntity.this.startQueenAbilityTelegraph(chosen, target);
                        }

                        public void onWindup(int elapsedTicks, int remainingTicks) {
                           if ("gravity_stomp".equals(chosen) && remainingTicks == 6) {
                              QueenEntity.this.triggerAnim("body_action", "stomp");
                           } else if ("black_hole".equals(chosen) && remainingTicks == 10) {
                              QueenEntity.this.triggerAnim(RoyalHead.Slot.CENTER.controllerName(), "shoot");
                           }

                        }

                        public void onActive(int elapsedTicks) {
                           QueenEntity.this.finishQueenAbilityTelegraph(chosen);
                           if ("momentum_lock".equals(chosen) || "crushing_gravity".equals(chosen) || "acceleration".equals(chosen)) {
                              QueenEntity.this.spawnQueenWingPressure(level);
                           }

                           QueenEntity.this.performSelectedQueenAttack(chosen, cooldown, level, target);
                        }

                        public void onComplete() {
                           if ("black_hole".equals(chosen)) {
                              QueenEntity.this.royalHead(RoyalHead.Slot.CENTER).stopShoot();
                           }

                        }
                     })) {
                        this.lastQueenMajorAttack = chosen;
                        if (chosen.equals(forcedAttack)) {
                           if (!"momentum_lock".equals(chosen) && !"acceleration".equals(chosen)) {
                              if ("crushing_gravity".equals(chosen)) {
                                 this.pendingPhaseTwoCrushingGravity = false;
                              } else if ("queen_chronosphere".equals(chosen)) {
                                 this.pendingPhaseThreeChronosphere = false;
                              }
                           } else {
                              this.pendingPhaseSignature = null;
                           }
                        }

                     }
                  }
               }
            }
         }
      }
   }

   private void performSelectedQueenAttack(String selected, int cooldown, ServerLevel level, LivingEntity target) {
      switch (selected) {
         case "gravity_stomp":
            this.gravityStompCooldownTicks = this.scaledRoyalCooldown(cooldown);
            this.performGravityStomp(level, target, false);
            this.startRoyalRecovery(18);
            break;
         case "black_hole":
            this.blackHoleCooldownTicks = this.scaledRoyalCooldown(cooldown);
            this.castBlackHole(level, target);
            this.startRoyalRecovery(16);
            if (this.phase() == RoyalBossEntity.Phase.ONE) {
               this.queueQueenFollowUp(QueenEntity.QueenFollowUp.FIREBALL_VOLLEY, 22);
            }
            break;
         case "momentum_lock":
            this.momentumLockCooldownTicks = this.scaledRoyalCooldown(cooldown);
            this.startMomentumLock(level);
            break;
         case "crushing_gravity":
            this.crushingGravityCooldownTicks = this.scaledRoyalCooldown(cooldown);
            this.royalEffects.start("crushing_gravity", 120, () -> {
            }, this::tickCrushingGravity, () -> this.startRoyalRecovery(35));
            this.playRoyalSound((SoundEvent)AntarchySoundEvents.QUEEN_ROAR.get(), 0.6F);
            if (this.phase() == RoyalBossEntity.Phase.TWO) {
               this.queueQueenFollowUp(QueenEntity.QueenFollowUp.LANDING, 40);
            }
            break;
         case "acceleration":
            this.accelerationCooldownTicks = this.scaledRoyalCooldown(cooldown);
            this.startRoyalAcceleration();
            this.queueQueenFollowUp(QueenEntity.QueenFollowUp.ACCELERATION_VOLLEY, 18);
            break;
         case "queen_chronosphere":
            this.queenChronosphereCooldownTicks = this.scaledRoyalCooldown(cooldown);
            TimeDilationFieldEntity field = TimeDilationApi.createField(level, this.position(), 40.0D, 0.14D, 200, this.getUUID());
            field.configureOwnerAnchored(this);
            this.startRoyalRecovery(35);
            break;
         case "debris_cyclone":
            this.debrisCycloneCooldownTicks = this.scaledRoyalCooldown(cooldown);
            this.performDebrisCycloneLaunch(level, target);
            this.startRoyalRecovery(20);
            break;
         case "gravitic_upheaval":
            this.graviticUpheavalCooldownTicks = this.scaledRoyalCooldown(cooldown);
            this.startGraviticUpheaval(level);
      }

   }

   private void spawnQueenWingPressure(ServerLevel level) {
      GravityDirection gravity = GravityApi.getGravityDirection(this);

      for(int ring = 1; ring <= 3; ++ring) {
         double radius = (double)ring * 3.2D;
         int samples = 14 + ring * 4;

         for(int sample = 0; sample < samples; ++sample) {
            double angle = (double)(((float)Math.PI * 2F) * (float)sample / (float)samples);
            double localX = Math.cos(angle) * radius;
            double localZ = Math.sin(angle) * radius;
            Vec3 point = this.position().add(GravityRotationUtil.vecPlayerToWorld(localX, (double)this.getBbHeight() * 0.45D, localZ, gravity));
            Vec3 velocity = GravityRotationUtil.vecPlayerToWorld(Math.cos(angle) * 0.2D, 0.025D, Math.sin(angle) * 0.2D, gravity);
            level.sendParticles(this.royalParticle(ACCEL_DUST), point.x, point.y, point.z, 0, velocity.x, velocity.y, velocity.z, 1.0D);
         }
      }

   }

   private boolean queenAttackReady(String id, RoyalBossEntity.Phase phase, boolean majorBusy) {
      if (majorBusy) {
         return false;
      } else {
         boolean var10000;
         switch (id) {
            case "gravity_stomp":
               var10000 = this.gravityStompCooldownTicks <= 0 && !this.isRoyalFlying() && this.queenLandingStage == QueenEntity.QueenLandingStage.GROUND_COMBAT;
               break;
            case "black_hole":
               var10000 = this.blackHoleCooldownTicks <= 0 && this.royalHead(RoyalHead.Slot.CENTER).readyToAttack() && !this.attackScheduler.laneBusy(RoyalAttackLane.CENTER_HEAD);
               break;
            case "momentum_lock":
               var10000 = !this.royalEffects.active("momentum_lock") && this.momentumLockCooldownTicks <= 0;
               break;
            case "crushing_gravity":
               var10000 = phase != RoyalBossEntity.Phase.ONE && !this.royalEffects.active("crushing_gravity") && this.crushingGravityCooldownTicks <= 0;
               break;
            case "acceleration":
               var10000 = phase == RoyalBossEntity.Phase.THREE && !this.royalEffects.active("acceleration") && this.accelerationCooldownTicks <= 0;
               break;
            case "queen_chronosphere":
               var10000 = phase == RoyalBossEntity.Phase.THREE && this.queenChronosphereCooldownTicks <= 0;
               break;
            case "debris_cyclone":
               var10000 = this.debrisCycloneCooldownTicks <= 0;
               break;
            case "gravitic_upheaval":
               var10000 = phase != RoyalBossEntity.Phase.ONE && this.graviticUpheavalCooldownTicks <= 0 && !this.royalEffects.active("gravitic_upheaval");
               break;
            default:
               var10000 = false;
         }

         return var10000;
      }
   }

   private int queenAttackWeight(String id, RoyalBossEntity.Phase phase) {
      switch (phase) {
         case ONE:
            return "black_hole".equals(id) ? 6 : 3;
         case TWO:
            switch (id) {
               case "crushing_gravity":
                  return 12;
               case "momentum_lock":
                  return 7;
               case "debris_cyclone":
                  return 5;
               case "gravitic_upheaval":
                  return 4;
               case "gravity_stomp":
                  return 3;
               case "black_hole":
                  return 2;
               default:
                  return 0;
            }
         case THREE:
            switch (id) {
               case "acceleration":
                  return 7;
               case "queen_chronosphere":
               case "crushing_gravity":
                  return 10;
               case "black_hole":
                  return 5;
               case "debris_cyclone":
               case "gravitic_upheaval":
                  return 5;
               case "gravity_stomp":
                  return 4;
               case "momentum_lock":
                  return 7;
               default:
                  return 0;
            }
         default:
            throw new IncompatibleClassChangeError();
      }
   }

   private void performGravityStomp(ServerLevel level, LivingEntity target, boolean triggerAnimation) {
      if (triggerAnimation) {
         this.triggerAnim("body_action", "stomp");
      }

      this.playRoyalSound((SoundEvent)AntarchySoundEvents.QUEEN_ROAR.get(), 0.7F);
      DamageSource source = this.damageSources().mobAttack(this);
      AABB bounds = (new AABB(this.position(), this.position())).inflate(24.0D, 12.0D, 24.0D);

      for(LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, bounds, this::canDamageWithRoyalAttack)) {
         Vec3 offset = living.position().subtract(this.position()).multiply(1.0D, 0.0D, 1.0D);
         double distance = offset.length();
         if (!(distance > 24.0D) && this.hasLineOfSight(living)) {
            living.hurt(source, this.scaleRoyalDamage(48.0D * Math.max(0.25D, 1.0D - distance / 24.0D)));
            Vec3 push = (distance > 1.0E-4D ? offset.scale(1.0D / distance) : Vec3.ZERO).scale(1.3D);
            Vec3 vertical = GravityRotationUtil.vecPlayerToWorld(0.0D, 0.65D, 0.0D, GravityApi.getGravityDirection(living));
            this.addGravityAwareImpulse(living, push.add(vertical));
            living.hasImpulse = true;
            living.hurtMarked = true;
         }
      }

      level.sendParticles(this.royalParticle(ParticleTypes.EXPLOSION), this.getX(), this.getY() + 1.0D, this.getZ(), 18, 5.0D, 0.6D, 5.0D, 0.08D);
   }

   private void castBlackHole(ServerLevel level, LivingEntity target) {
      Vec3 anchor = this.pendingBlackHoleAnchor != null ? this.pendingBlackHoleAnchor : this.selectBlackHoleAnchor(target);
      this.pendingBlackHoleAnchor = null;
      Vec3 mouth = this.beamAnchor(this.royalHead(RoyalHead.Slot.CENTER));
      RoyalBlackHoleEntity hole = RoyalBlackHoleEntity.createProjectile(level, mouth, anchor, this.getUUID());
      hole.setGravityInverted(GravityApi.isGravityInverted(this));
      GlimmerEchoes.markSummon(this, hole);
      level.addFreshEntity(hole);
      this.playRoyalSound((SoundEvent)AntarchySoundEvents.QUEEN_ROAR.get(), 1.0F);
      level.sendParticles(this.royalParticle(ParticleTypes.REVERSE_PORTAL), mouth.x, mouth.y, mouth.z, 30, 0.6D, 0.6D, 0.6D, 0.25D);
   }

   private Vec3 selectBlackHoleAnchor(LivingEntity target) {
      double vertical = 2.0D + this.random.nextDouble() * 2.0D;
      if (GravityApi.isGravityInverted(this)) {
         vertical = -vertical;
      }

      return target.position().add((this.random.nextDouble() - 0.5D) * 4.0D, vertical, (this.random.nextDouble() - 0.5D) * 4.0D);
   }

   private int queenAbilityWindup(String ability) {
      byte var10000;
      switch (ability) {
         case "gravity_stomp":
            var10000 = 22;
            break;
         case "black_hole":
            var10000 = 24;
            break;
         case "momentum_lock":
            var10000 = 40;
            break;
         case "crushing_gravity":
            var10000 = 28;
            break;
         case "acceleration":
            var10000 = 32;
            break;
         case "queen_chronosphere":
            var10000 = 40;
            break;
         case "debris_cyclone":
            var10000 = 45;
            break;
         case "gravitic_upheaval":
            var10000 = 50;
            break;
         default:
            var10000 = 10;
      }

      return var10000;
   }

   private void startQueenAbilityTelegraph(String ability, LivingEntity target) {
      switch (ability) {
         case "gravity_stomp":
            this.gravityStompTelegraphTicks = 22;
            this.playRoyalSound((SoundEvent)AntarchySoundEvents.QUEEN_ROAR.get(), 0.82F);
            break;
         case "black_hole":
            this.pendingBlackHoleAnchor = this.selectBlackHoleAnchor(target);
            this.blackHoleTelegraphTicks = 24;
            this.playRoyalSound((SoundEvent)AntarchySoundEvents.QUEEN_ROAR.get(), 0.48F);
            break;
         case "momentum_lock":
            this.momentumLockTelegraphTicks = 40;
            this.playRoyalSound((SoundEvent)AntarchySoundEvents.QUEEN_ROAR.get(), 0.58F);
            break;
         case "crushing_gravity":
            this.crushingGravityTelegraphTicks = 28;
            this.playRoyalSound((SoundEvent)AntarchySoundEvents.QUEEN_ROAR.get(), 0.42F);
            break;
         case "acceleration":
            this.accelerationTelegraphTicks = 32;
            this.playRoyalSound((SoundEvent)AntarchySoundEvents.QUEEN_ROAR.get(), 1.22F);
            break;
         case "queen_chronosphere":
            this.queenChronosphereTelegraphTicks = 40;
            this.playRoyalSound((SoundEvent)AntarchySoundEvents.QUEEN_ROAR.get(), 0.85F);
            break;
         case "debris_cyclone":
            this.debrisCycloneTelegraphTicks = 45;
            Level var6 = this.level();
            if (var6 instanceof ServerLevel level) {
               this.gatherDebrisCycloneBlocks(level);
            }

            this.playRoyalSound((SoundEvent)AntarchySoundEvents.QUEEN_ROAR.get(), 0.9F);
            break;
         case "gravitic_upheaval":
            this.graviticUpheavalCenter = target.position();
            this.graviticUpheavalTelegraphTicks = 50;
            this.playRoyalSound((SoundEvent)AntarchySoundEvents.QUEEN_ROAR.get(), 0.5F);
      }

   }

   private void finishQueenAbilityTelegraph(String ability) {
      switch (ability) {
         case "gravity_stomp":
            this.gravityStompTelegraphTicks = 0;
            break;
         case "black_hole":
            this.blackHoleTelegraphTicks = 0;
            break;
         case "momentum_lock":
            this.momentumLockTelegraphTicks = 0;
            break;
         case "crushing_gravity":
            this.crushingGravityTelegraphTicks = 0;
            break;
         case "acceleration":
            this.accelerationTelegraphTicks = 0;
            break;
         case "queen_chronosphere":
            this.queenChronosphereTelegraphTicks = 0;
            break;
         case "debris_cyclone":
            this.debrisCycloneTelegraphTicks = 0;
            break;
         case "gravitic_upheaval":
            this.graviticUpheavalTelegraphTicks = 0;
      }

   }

   private boolean isQueenAbilityTelegraphActive() {
      return this.gravityStompTelegraphTicks > 0 || this.blackHoleTelegraphTicks > 0 || this.momentumLockTelegraphTicks > 0 || this.crushingGravityTelegraphTicks > 0 || this.accelerationTelegraphTicks > 0 || this.queenChronosphereTelegraphTicks > 0 || this.debrisCycloneTelegraphTicks > 0 || this.graviticUpheavalTelegraphTicks > 0;
   }

   private void clearQueenAbilityTelegraphs() {
      this.gravityStompTelegraphTicks = 0;
      this.blackHoleTelegraphTicks = 0;
      this.momentumLockTelegraphTicks = 0;
      this.crushingGravityTelegraphTicks = 0;
      this.accelerationTelegraphTicks = 0;
      this.queenChronosphereTelegraphTicks = 0;
      this.debrisCycloneTelegraphTicks = 0;
      this.graviticUpheavalTelegraphTicks = 0;
      this.pendingBlackHoleAnchor = null;
      this.discardDebrisCycloneBlocks();
   }

   private void tickQueenAbilityTelegraphs() {
      if (this.isQueenAbilityTelegraphActive()) {
         Level var2 = this.level();
         if (var2 instanceof ServerLevel) {
            ServerLevel level = (ServerLevel)var2;
            this.getNavigation().stop();
            this.setDeltaMovement(Vec3.ZERO);
            this.tickGravityStompTelegraph(level);
            this.tickBlackHoleTelegraph(level);
            this.tickMomentumLockTelegraph(level);
            this.tickCrushingGravityTelegraph(level);
            this.tickAccelerationTelegraph(level);
            this.tickQueenChronosphereTelegraph(level);
            this.tickDebrisCycloneTelegraph(level);
            this.tickGraviticUpheavalTelegraph(level);
            return;
         }
      }

   }

   private void tickGravityStompTelegraph(ServerLevel level) {
      if (this.gravityStompTelegraphTicks > 0) {
         int elapsed = 22 - this.gravityStompTelegraphTicks;
         if (this.tickCount % 2 == 0) {
            double radius = Mth.lerp((double)elapsed / 22.0D, 3.0D, 24.0D);
            Vec3 surfaceCenter = this.position().add(GravityRotationUtil.vecPlayerToWorld(0.0D, 0.2D, 0.0D, GravityApi.getGravityDirection(this)));
            this.spawnQueenTelegraphSpokes(level, surfaceCenter, radius);
         }

         this.playQueenTelegraphBeat(level, this.gravityStompTelegraphTicks, 22, 0.72F);
         --this.gravityStompTelegraphTicks;
      }
   }

   private void tickBlackHoleTelegraph(ServerLevel level) {
      if (this.blackHoleTelegraphTicks > 0 && this.pendingBlackHoleAnchor != null) {
         int elapsed = 24 - this.blackHoleTelegraphTicks;
         double progress = (double)elapsed / 24.0D;
         double fieldRadius = Math.max(4.0D, AntarchySettings.queenBlackHoleRadius());
         if (this.tickCount % 2 == 0) {
            this.spawnQueenTelegraphRing(level, this.pendingBlackHoleAnchor, fieldRadius, 40, ParticleTypes.WITCH);
            this.spawnBlackHoleFunnel(level, this.pendingBlackHoleAnchor, fieldRadius, progress);
            level.sendParticles(this.royalParticle((ParticleOptions)AntarchyObjects.LUCID_BOLT_IMPACT_LARGE.get()), this.pendingBlackHoleAnchor.x, this.pendingBlackHoleAnchor.y, this.pendingBlackHoleAnchor.z, 2, 0.12D, 0.12D, 0.12D, 0.01D);
         }

         this.playQueenTelegraphBeat(level, this.blackHoleTelegraphTicks, 24, 0.48F);
         --this.blackHoleTelegraphTicks;
      }
   }

   private void tickMomentumLockTelegraph(ServerLevel level) {
      if (this.momentumLockTelegraphTicks > 0) {
         int elapsed = 40 - this.momentumLockTelegraphTicks;
         if (this.tickCount % 2 == 0) {
            this.spawnMomentumLockCage(level, (double)elapsed / 40.0D);
         }

         if (this.momentumLockTelegraphTicks <= 14) {
            for(LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, this.queenEffectBounds(40.0D), (livingx) -> this.canDamageWithRoyalAttack(livingx) && this.withinQueenEffectRange(livingx, 40.0D))) {
               this.spawnMomentumTargetCage(level, living);
               if (this.momentumLockTelegraphTicks == 12) {
                  NightmareBiteEntity.spawnTelegraphAt(level, living, true);
               }
            }
         }

         if (this.momentumLockTelegraphTicks == 40 || this.momentumLockTelegraphTicks == 20 || this.momentumLockTelegraphTicks == 10 || this.momentumLockTelegraphTicks == 4) {
            float pitch = 0.65F + (float)elapsed / 40.0F;
            level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 2.0F, pitch);
         }

         --this.momentumLockTelegraphTicks;
      }
   }

   private void tickCrushingGravityTelegraph(ServerLevel level) {
      if (this.crushingGravityTelegraphTicks > 0) {
         int elapsed = 28 - this.crushingGravityTelegraphTicks;
         double progress = (double)elapsed / 28.0D;
         if (this.tickCount % 2 == 0) {
            for(LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, this.queenEffectBounds(36.0D), (livingx) -> this.canDamageWithRoyalAttack(livingx) && this.withinQueenEffectRange(livingx, 36.0D))) {
               double downSign = GravityApi.isGravityInverted(living) ? 1.0D : -1.0D;
               this.spawnCrushingGravityArrow(level, living, downSign, progress);
            }
         }

         if (elapsed % 7 == 0) {
            level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_AMBIENT, SoundSource.HOSTILE, 1.8F, 0.55F + (float)progress * 0.35F);
         }

         --this.crushingGravityTelegraphTicks;
      }
   }

   private void tickAccelerationTelegraph(ServerLevel level) {
      if (this.accelerationTelegraphTicks > 0) {
         int elapsed = 32 - this.accelerationTelegraphTicks;
         double progress = (double)elapsed / 32.0D;
         this.spawnAccelerationHelix(level, progress);
         this.playQueenTelegraphBeat(level, this.accelerationTelegraphTicks, 32, 1.0F);
         --this.accelerationTelegraphTicks;
      }
   }

   private void tickQueenChronosphereTelegraph(ServerLevel level) {
      if (this.queenChronosphereTelegraphTicks > 0) {
         int elapsed = 40 - this.queenChronosphereTelegraphTicks;
         Vec3 center = this.position().add(0.0D, (double)this.getBbHeight() * 0.5D, 0.0D);
         if (this.tickCount % 2 == 0) {
            double radius = Mth.lerp((double)elapsed / 40.0D, 3.0D, 40.0D);
            this.spawnQueenTelegraphRing(level, center, radius, 96, ParticleTypes.REVERSE_PORTAL);
         }

         this.playQueenTelegraphBeat(level, this.queenChronosphereTelegraphTicks, 40, 0.5F);
         --this.queenChronosphereTelegraphTicks;
      }
   }

   private void gatherDebrisCycloneBlocks(ServerLevel level) {
      this.discardDebrisCycloneBlocks();
      boolean glimmer = this.isGlimmerEcho();
      if (glimmer || level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
         Vec3 center = this.position();
         double radius = 13.0D;
         int gathered = 0;
         int blockCount = glimmer ? 8 : 12;

         for(int attempt = 0; attempt < 140 && gathered < blockCount; ++attempt) {
            BlockPos pos = BlockPos.containing(center.x + (this.random.nextDouble() * 2.0D - 1.0D) * radius, center.y + (this.random.nextDouble() * 2.0D - 1.0D) * radius * 0.6D, center.z + (this.random.nextDouble() * 2.0D - 1.0D) * radius);
            if (!(pos.distToCenterSqr(center.x, center.y, center.z) > radius * radius) && pos.getY() >= level.getMinBuildHeight() && pos.getY() < level.getMaxBuildHeight()) {
               BlockState state = level.getBlockState(pos);
               if (state.is(AntarchyTags.Blocks.QUEEN_GRABBABLE_BLOCKS) && level.getBlockEntity(pos) == null && !(state.getDestroySpeed(level, pos) < 0.0F) && !state.getCollisionShape(level, pos).isEmpty()) {
                  FallingBlockEntity block = this.liftQueenDebris(level, pos, pos.above(), state);
                  if (block != null) {
                     block.setNoGravity(true);
                     block.setDeltaMovement(Vec3.ZERO);
                     block.hurtMarked = true;
                     this.debrisCycloneBlocks.add(block);
                     ++gathered;
                  }
               }
            }
         }

      }
   }

   private @Nullable FallingBlockEntity liftQueenDebris(ServerLevel level, BlockPos pos, BlockPos glimmerPos, BlockState state) {
      if (!this.isGlimmerEcho()) {
         return FallingBlockEntity.fall(level, pos, state);
      } else if (!level.getBlockState(glimmerPos).isAir()) {
         return null;
      } else {
         FallingBlockEntity block = FallingBlockEntity.fall(level, glimmerPos, state);
         block.disableDrop();
         block.dropItem = false;
         return block;
      }
   }

   private void discardDebrisCycloneBlocks() {
      for(FallingBlockEntity block : this.debrisCycloneBlocks) {
         if (block.isAlive()) {
            block.discard();
         }
      }

      this.debrisCycloneBlocks.clear();
   }

   private void tickDebrisCycloneTelegraph(ServerLevel level) {
      if (this.debrisCycloneTelegraphTicks > 0) {
         int elapsed = 45 - this.debrisCycloneTelegraphTicks;
         double progress = (double)elapsed / 45.0D;
         double orbitRadius = Mth.lerp(Math.min(1.0D, progress * 1.6D), 1.0D, 6.0D);
         double spinSpeed = Mth.lerp(progress, 0.12D, 0.55D);
         int count = this.debrisCycloneBlocks.size();
         GravityDirection gravity = GravityApi.getGravityDirection(this);

         for(int index = 0; index < count; ++index) {
            FallingBlockEntity block = (FallingBlockEntity)this.debrisCycloneBlocks.get(index);
            if (block.isAlive()) {
               double angle = spinSpeed * (double)this.tickCount + (double)(((float)Math.PI * 2F) * (float)index / (float)Math.max(1, count));
               double localX = Math.cos(angle) * orbitRadius;
               double localZ = Math.sin(angle) * orbitRadius;
               double localY = (double)this.getBbHeight() * 0.5D + Math.sin((double)this.tickCount * 0.1D + (double)index) * 0.4D;
               Vec3 point = this.position().add(GravityRotationUtil.vecPlayerToWorld(localX, localY, localZ, gravity));
               block.setPos(point.x - 0.5D, point.y - 0.5D, point.z - 0.5D);
               block.setDeltaMovement(Vec3.ZERO);
               if (this.tickCount % 2 == 0) {
                  level.sendParticles(this.royalParticle(ParticleTypes.CRIT), point.x, point.y, point.z, 2, 0.15D, 0.15D, 0.15D, 0.01D);
               }
            }
         }

         this.playQueenTelegraphBeat(level, this.debrisCycloneTelegraphTicks, 45, 0.9F);
         --this.debrisCycloneTelegraphTicks;
      }
   }

   private void performDebrisCycloneLaunch(ServerLevel level, LivingEntity target) {
      Vec3 aimPoint = target.position().add(0.0D, (double)target.getBbHeight() * 0.5D, 0.0D);

      for(FallingBlockEntity block : this.debrisCycloneBlocks) {
         if (block.isAlive()) {
            Vec3 toTarget = aimPoint.subtract(block.position());
            double distance = Math.max(1.0D, toTarget.length());
            boolean inverted = GravityApi.isGravityInverted(this);
            Vec3 launch = toTarget.normalize().scale(1.35D).add(0.0D, (inverted ? -1.0D : 1.0D) * Math.min(0.35D, distance * 0.03D), 0.0D);
            block.setNoGravity(inverted);
            block.setDeltaMovement(launch);
            block.hurtMarked = true;
            this.trackedDebris.put(block, 40.0F);
         }
      }

      this.debrisCycloneBlocks.clear();
      this.playRoyalSound((SoundEvent)AntarchySoundEvents.QUEEN_ROAR.get(), 1.05F);
      level.sendParticles(this.royalParticle(ParticleTypes.EXPLOSION), this.getX(), this.getY() + (double)this.getBbHeight() * 0.5D, this.getZ(), 4, 0.6D, 0.6D, 0.6D, 0.02D);
   }

   private void tickGraviticUpheavalTelegraph(ServerLevel level) {
      if (this.graviticUpheavalTelegraphTicks > 0) {
         int elapsed = 50 - this.graviticUpheavalTelegraphTicks;
         if (this.tickCount % 3 == 0) {
            double progress = (double)elapsed / 50.0D;
            double radius = Mth.lerp(progress, 4.0D, 26.0D);
            Vec3 center = this.graviticUpheavalCenter != null ? this.graviticUpheavalCenter : this.position();
            this.spawnQueenTelegraphRing(level, center, radius, 48, ParticleTypes.REVERSE_PORTAL);
         }

         this.playQueenTelegraphBeat(level, this.graviticUpheavalTelegraphTicks, 50, 0.5F);
         --this.graviticUpheavalTelegraphTicks;
      }
   }

   private void startGraviticUpheaval(ServerLevel level) {
      this.graviticUpheavalBlocks.clear();
      this.playRoyalSound((SoundEvent)AntarchySoundEvents.QUEEN_ROAR.get(), 0.75F);
      if (this.isGlimmerEcho() || level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
         Vec3 center = this.graviticUpheavalCenter != null ? this.graviticUpheavalCenter : this.position();
         boolean inverted = GravityApi.isGravityInverted(this);
         int gathered = 0;
         int blockCount = this.isGlimmerEcho() ? 40 : 80;

         for(int attempt = 0; attempt < 240 && gathered < blockCount; ++attempt) {
            double angle = this.random.nextDouble() * (double)((float)Math.PI * 2F);
            double radius = this.random.nextDouble() * 26.0D;
            double x = center.x + Math.cos(angle) * radius;
            double z = center.z + Math.sin(angle) * radius;
            BlockPos pos = inverted ? BlockPos.containing(x, this.ceilingYAbove(x, z, center.y - 1.0D) + 0.5D, z) : BlockPos.containing(x, this.groundYBelow(x, z, center.y + 1.0D) - 0.5D, z);
            BlockState state = level.getBlockState(pos);
            if (state.is(AntarchyTags.Blocks.QUEEN_GRABBABLE_BLOCKS) && level.getBlockEntity(pos) == null && !(state.getDestroySpeed(level, pos) < 0.0F) && !state.getCollisionShape(level, pos).isEmpty()) {
               FallingBlockEntity block = this.liftQueenDebris(level, pos, inverted ? pos.below() : pos.above(), state);
               if (block != null) {
                  block.setNoGravity(true);
                  double upward = 0.35D + this.random.nextDouble() * 0.55D;
                  block.setDeltaMovement((this.random.nextDouble() - 0.5D) * 0.06D, inverted ? -upward : upward, (this.random.nextDouble() - 0.5D) * 0.06D);
                  block.hurtMarked = true;
                  this.graviticUpheavalBlocks.add(block);
                  ++gathered;
               }
            }
         }
      }

      this.graviticUpheavalAgeTicks = 0;
      this.graviticUpheavalFallStarted = false;
      this.royalEffects.start("gravitic_upheaval", 50, () -> {
      }, this::tickGraviticUpheaval, this::endGraviticUpheaval);
   }

   private void tickGraviticUpheaval() {
      ++this.graviticUpheavalAgeTicks;
      if (!this.graviticUpheavalFallStarted && this.graviticUpheavalAgeTicks >= 35) {
         this.graviticUpheavalFallStarted = true;
         this.releaseGraviticUpheaval();
      }

      Vec3 center = this.graviticUpheavalCenter != null ? this.graviticUpheavalCenter : this.position();
      if (!this.graviticUpheavalFallStarted && this.graviticUpheavalBlocks.isEmpty() && this.tickCount % 3 == 0) {
         Level var3 = this.level();
         if (var3 instanceof ServerLevel) {
            ServerLevel ringLevel = (ServerLevel)var3;
            this.spawnQueenTelegraphRing(ringLevel, center, 26.0D, 48, ParticleTypes.REVERSE_PORTAL);
         }
      }

      Level var5 = this.level();
      if (var5 instanceof ServerLevel level) {
         if (this.tickCount % 5 == 0) {
            level.sendParticles(this.royalParticle(ParticleTypes.REVERSE_PORTAL), center.x, center.y, center.z, 6, 13.0D, 1.0D, 13.0D, 0.01D);
         }
      }

   }

   private void releaseGraviticUpheaval() {
      boolean slam = this.phase() == RoyalBossEntity.Phase.THREE;
      boolean inverted = GravityApi.isGravityInverted(this);
      double fallSign = inverted ? 1.0D : -1.0D;
      boolean anyBlocks = false;

      for(FallingBlockEntity block : this.graviticUpheavalBlocks) {
         if (block.isAlive()) {
            anyBlocks = true;
            block.setNoGravity(inverted);
            if (slam) {
               block.setDeltaMovement(block.getDeltaMovement().multiply(0.2D, 0.0D, 0.2D).add(0.0D, fallSign * 1.3D, 0.0D));
               block.hurtMarked = true;
            }

            this.trackedDebris.put(block, slam ? 70.0F : 48.0F);
         }
      }

      this.graviticUpheavalBlocks.clear();
      Level var19 = this.level();
      if (var19 instanceof ServerLevel level) {
         if (slam) {
            this.triggerAnim("wing_action", "wing_gust");
            this.playRoyalSound((SoundEvent)AntarchySoundEvents.QUEEN_ROAR.get(), 0.42F);
            this.spawnQueenWingPressure(level);
         }

         Vec3 center = this.graviticUpheavalCenter != null ? this.graviticUpheavalCenter : this.position();
         if (slam) {
            AABB bounds = (new AABB(center, center)).inflate(26.0D, 24.0D, 26.0D);

            for(LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, bounds, this::canDamageWithRoyalAttack)) {
               double dx = living.getX() - center.x;
               double dz = living.getZ() - center.z;
               if (!(dx * dx + dz * dz > 676.0D)) {
                  double downSign = GravityApi.isGravityInverted(living) ? 1.0D : -1.0D;
                  this.spawnCrushingGravityArrow(level, living, downSign, 1.0D);
                  if (living instanceof ServerPlayer) {
                     ServerPlayer player = (ServerPlayer)living;
                     RoyalBlackHoleEntity.pushPlayer(player, new Vec3(0.0D, downSign * 0.9D, 0.0D), 2.0D);
                  } else {
                     living.setDeltaMovement(living.getDeltaMovement().add(0.0D, downSign * 0.9D, 0.0D));
                     living.hasImpulse = true;
                  }
               }
            }
         }

         if (!anyBlocks) {
            this.spawnQueenTelegraphRing(level, center, 26.0D, 48, ParticleTypes.EXPLOSION);
            DamageSource source = this.damageSources().mobAttack(this);
            AABB shock = (new AABB(center, center)).inflate(26.0D, 8.0D, 26.0D);

            for(LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, shock, this::canDamageWithRoyalAttack)) {
               double dx = living.getX() - center.x;
               double dz = living.getZ() - center.z;
               if (dx * dx + dz * dz <= 676.0D) {
                  living.hurt(source, this.scaleRoyalDamage(60.0D));
               }
            }
         }

      }
   }

   private void endGraviticUpheaval() {
      this.graviticUpheavalBlocks.clear();
      this.graviticUpheavalCenter = null;
      this.startRoyalRecovery(30);
   }

   private void tickTrackedDebris() {
      if (!this.trackedDebris.isEmpty()) {
         Level candidates = this.level();
         if (candidates instanceof ServerLevel) {
            ServerLevel level = (ServerLevel)candidates;
            List<LivingEntity> var11 = level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(96.0D), this::canDamageWithRoyalAttack);
            DamageSource source = this.damageSources().mobAttack(this);
            boolean griefing = level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
            Iterator iterator = this.trackedDebris.entrySet().iterator();

            while(iterator.hasNext()) {
               Map.Entry<FallingBlockEntity, Float> entry = (Map.Entry)iterator.next();
               FallingBlockEntity block = (FallingBlockEntity)entry.getKey();
               if (!block.isAlive()) {
                  iterator.remove();
               } else {
                  AABB box = block.getBoundingBox().expandTowards(block.getDeltaMovement()).inflate(0.6D);

                  for(LivingEntity living : var11) {
                     if (living.isAlive() && box.intersects(living.getBoundingBox())) {
                        living.hurt(source, this.scaleRoyalDamage((double)((Float)entry.getValue()).floatValue()));
                     }
                  }

                  if (block.isNoGravity()) {
                     block.setDeltaMovement(block.getDeltaMovement().add(0.0D, 0.04D, 0.0D));
                     if (this.tickCount % 5 == 0) {
                        block.hurtMarked = true;
                     }

                     if (block.verticalCollision && block.getDeltaMovement().y > 0.0D) {
                        this.settleInvertedDebris(level, block, griefing);
                        iterator.remove();
                     }
                  }
               }
            }

            return;
         }
      }

   }

   private void releaseQueenDebris() {
      boolean inverted = GravityApi.isGravityInverted(this);
      List<FallingBlockEntity> blocks = new ArrayList(this.debrisCycloneBlocks);
      blocks.addAll(this.graviticUpheavalBlocks);
      blocks.addAll(this.trackedDebris.keySet());

      for(FallingBlockEntity block : blocks) {
         this.releaseStrandedDebris(block, inverted);
      }

      this.debrisCycloneBlocks.clear();
      this.graviticUpheavalBlocks.clear();
      this.trackedDebris.clear();
   }

   private void releaseStrandedDebris(FallingBlockEntity block, boolean inverted) {
      if (block.isAlive()) {
         if (inverted) {
            block.discard();
         } else {
            block.setNoGravity(false);
            block.hurtMarked = true;
         }

      }
   }

   private void sweepStrandedDebris(ServerLevel level) {
      boolean inverted = GravityApi.isGravityInverted(this);

      for(FallingBlockEntity block : level.getEntitiesOfClass(FallingBlockEntity.class, this.getBoundingBox().inflate(96.0D), Entity::isNoGravity)) {
         this.releaseStrandedDebris(block, inverted);
      }

   }

   private void settleInvertedDebris(ServerLevel level, FallingBlockEntity block, boolean griefing) {
      BlockPos pos = block.blockPosition();
      if (griefing && !this.isGlimmerEcho() && level.getBlockState(pos).isAir()) {
         level.setBlock(pos, block.getBlockState(), 3);
      }

      block.discard();
   }

   private void tickFrozenVolley() {
      if (!this.frozenVolleyBolts.isEmpty()) {
         this.frozenVolleyBolts.removeIf((boltx) -> !boltx.projectile().isAlive());
         boolean release = false;
         if (this.frozenVolleyReleaseTicks > 0) {
            release = --this.frozenVolleyReleaseTicks <= 0;
         } else if (!this.royalEffects.active("momentum_lock")) {
            release = true;
         }

         if (!release) {
            for(QueenEntity.FrozenBolt bolt : this.frozenVolleyBolts) {
               bolt.projectile().setDeltaMovement(Vec3.ZERO);
            }

         } else {
            for(QueenEntity.FrozenBolt bolt : this.frozenVolleyBolts) {
               RoyalElementalProjectileEntity projectile = bolt.projectile();
               projectile.setNoGravity(false);
               projectile.setDeltaMovement(bolt.velocity());
               projectile.tickCount = 0;
               projectile.hasImpulse = true;
               projectile.hurtMarked = true;
            }

            this.frozenVolleyBolts.clear();
            this.playRoyalSound((SoundEvent)AntarchySoundEvents.QUEEN_BEAM_SHOOT.get(), 0.7F);
         }
      }
   }

   private void discardFrozenVolley() {
      for(QueenEntity.FrozenBolt bolt : this.frozenVolleyBolts) {
         bolt.projectile().discard();
      }

      this.frozenVolleyBolts.clear();
      this.frozenVolleyReleaseTicks = 0;
   }

   private void fireFrozenVolleyBolt(ServerLevel level, RoyalHead head) {
      LivingEntity target = null;
      LivingEntity assigned = head.target(level);
      if (assigned != null && assigned.isAlive() && this.frozenPositions.containsKey(assigned.getUUID())) {
         target = assigned;
      } else {
         LivingEntity primary = this.getTarget();
         if (primary != null && primary.isAlive() && this.frozenPositions.containsKey(primary.getUUID())) {
            target = primary;
         }
      }

      if (target != null) {
         Vec3 origin = this.headAnchor(head);
         Vec3 direction = target.getEyePosition().subtract(origin).normalize();
         RoyalElementalProjectileEntity projectile = RoyalElementalProjectileEntity.create(level, this, RoyalBeamElement.DREAM_FIRE, origin, direction);
         Vec3 velocity = projectile.getDeltaMovement();
         projectile.setNoGravity(true);
         projectile.setDeltaMovement(Vec3.ZERO);
         level.addFreshEntity(projectile);
         this.frozenVolleyBolts.add(new QueenEntity.FrozenBolt(projectile, velocity));
         this.triggerAnim(head.slot().controllerName(), "shoot");
         this.playRoyalSound((SoundEvent)AntarchySoundEvents.QUEEN_BEAM_SHOOT.get(), 1.2F);
      }
   }

   private boolean queenCanForceMove(Entity entity) {
      if (entity != this && !isFieldImmune(entity)) {
         if (!(entity instanceof Player)) {
            return true;
         }

         Player player = (Player)entity;
         if (!player.isCreative() && !player.isSpectator()) {
            return true;
         }
      }

      return false;
   }

   private void spawnQueenTelegraphSpokes(ServerLevel level, Vec3 center, double radius) {
      int spokes = 10;
      int segments = 6;

      for(int spoke = 0; spoke < spokes; ++spoke) {
         double angle = (double)(((float)Math.PI * 2F) * (float)spoke / (float)spokes);

         for(int segment = 1; segment <= segments; ++segment) {
            double distance = radius * (double)segment / (double)segments;
            level.sendParticles(this.royalParticle(ParticleTypes.CRIT), center.x + Math.cos(angle) * distance, center.y, center.z + Math.sin(angle) * distance, 1, 0.08D, 0.02D, 0.08D, 0.0D);
         }
      }

      level.sendParticles(this.royalParticle(ParticleTypes.LARGE_SMOKE), center.x, center.y, center.z, 3, 0.7D, 0.05D, 0.7D, 0.015D);
   }

   private void spawnBlackHoleFunnel(ServerLevel level, Vec3 center, double fieldRadius, double progress) {
      double rotation = (double)this.tickCount * 0.35D;
      GravityDirection gravity = GravityApi.getGravityDirection(this);

      for(int tier = 0; tier < 4; ++tier) {
         double tierProgress = (double)tier / 3.0D;
         double radius = Mth.lerp(progress, fieldRadius * (0.25D + tierProgress * 0.5D), 0.7D);
         double localY = -1.5D + tierProgress * 4.5D;

         for(int point = 0; point < 10; ++point) {
            double angle = rotation + (double)tier * 0.65D + (double)(((float)Math.PI * 2F) * (float)point) / 10.0D;
            Vec3 particlePos = center.add(GravityRotationUtil.vecPlayerToWorld(Math.cos(angle) * radius, localY, Math.sin(angle) * radius, gravity));
            level.sendParticles(this.royalParticle(ParticleTypes.REVERSE_PORTAL), particlePos.x, particlePos.y, particlePos.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
         }
      }

   }

   private void spawnMomentumLockCage(ServerLevel level, double progress) {
      double halfHeight = Mth.lerp(progress, 1.5D, 6.0D);
      double centerY = this.getY(0.45D);

      for(int pillar = 0; pillar < 8; ++pillar) {
         double angle = (double)(((float)Math.PI * 2F) * (float)pillar) / 8.0D;
         double x = this.getX() + Math.cos(angle) * 40.0D;
         double z = this.getZ() + Math.sin(angle) * 40.0D;

         for(int segment = 0; segment < 7; ++segment) {
            double y = centerY - halfHeight + (double)segment * halfHeight / 3.0D;
            level.sendParticles(this.royalParticle(ParticleTypes.END_ROD), x, y, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
         }
      }

   }

   private void spawnMomentumTargetCage(ServerLevel level, LivingEntity living) {
      double centerY = living.getY(0.5D);
      double halfHeight = (double)living.getBbHeight() * 0.7D + 0.6D;

      for(int corner = 0; corner < 4; ++corner) {
         double angle = (Math.PI / 4D) + (Math.PI / 2D) * (double)corner;
         double x = living.getX() + Math.cos(angle) * 0.9D;
         double z = living.getZ() + Math.sin(angle) * 0.9D;

         for(int segment = -1; segment <= 1; ++segment) {
            level.sendParticles(this.royalParticle(ParticleTypes.END_ROD), x, centerY + (double)segment * halfHeight, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
         }
      }

   }

   private void spawnCrushingGravityArrow(ServerLevel level, LivingEntity living, double downSign, double progress) {
      double centerY = living.getY(0.5D);
      double shaftStartY = centerY - downSign * Mth.lerp(progress, 7.0D, 4.5D);

      for(int segment = 0; segment < 6; ++segment) {
         level.sendParticles(this.royalParticle(ParticleTypes.REVERSE_PORTAL), living.getX(), shaftStartY + downSign * (double)segment * 0.75D, living.getZ(), 1, 0.04D, 0.02D, 0.04D, 0.0D);
      }

      double tipY = shaftStartY + downSign * 4.5D;
      double headY = tipY - downSign * 0.85D;
      level.sendParticles(this.royalParticle(ParticleTypes.WITCH), living.getX() + 0.7D, headY, living.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
      level.sendParticles(this.royalParticle(ParticleTypes.WITCH), living.getX() - 0.7D, headY, living.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
      level.sendParticles(this.royalParticle(ParticleTypes.WITCH), living.getX(), headY, living.getZ() + 0.7D, 1, 0.0D, 0.0D, 0.0D, 0.0D);
      level.sendParticles(this.royalParticle(ParticleTypes.WITCH), living.getX(), headY, living.getZ() - 0.7D, 1, 0.0D, 0.0D, 0.0D, 0.0D);
      level.sendParticles(this.royalParticle((ParticleOptions)AntarchyObjects.LUCID_BOLT_IMPACT_SMALL.get()), living.getX(), tipY, living.getZ(), 1, 0.05D, 0.05D, 0.05D, 0.0D);
   }

   private void spawnAccelerationHelix(ServerLevel level, double progress) {
      double rotation = (double)this.tickCount * Mth.lerp(progress, 0.24D, 0.62D);
      double radius = Mth.lerp(progress, 2.8D, 0.75D);
      GravityDirection gravity = GravityApi.getGravityDirection(this);

      for(int strand = 0; strand < 2; ++strand) {
         for(int segment = 0; segment < 9; ++segment) {
            double heightProgress = (double)segment / 8.0D;
            double angle = rotation + (double)strand * Math.PI + heightProgress * (double)((float)Math.PI * 2F) * 1.5D;
            double localY = 0.4D + heightProgress * ((double)this.getBbHeight() + 2.0D);
            Vec3 particlePos = this.position().add(GravityRotationUtil.vecPlayerToWorld(Math.cos(angle) * radius, localY, Math.sin(angle) * radius, gravity));
            level.sendParticles(this.royalParticle((ParticleOptions)AntarchyObjects.LUCID_BOLT_IMPACT_SMALL.get()), particlePos.x, particlePos.y, particlePos.z, 1, 0.02D, 0.02D, 0.02D, 0.0D);
            if (segment % 2 == 0) {
               level.sendParticles(this.royalParticle(ACCEL_DUST), particlePos.x, particlePos.y, particlePos.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
         }
      }

   }

   private <T extends ParticleOptions> void spawnQueenTelegraphRing(ServerLevel level, Vec3 center, double radius, int count, T particle) {
      for(int index = 0; index < count; ++index) {
         double angle = (double)(((float)Math.PI * 2F) * (float)index / (float)count);
         level.sendParticles(this.royalParticle(particle), center.x + Math.cos(angle) * radius, center.y, center.z + Math.sin(angle) * radius, 1, 0.0D, 0.0D, 0.0D, 0.0D);
      }

   }

   private void playQueenTelegraphBeat(ServerLevel level, int remainingTicks, int duration, float basePitch) {
      if (remainingTicks == duration || remainingTicks == duration / 2 || remainingTicks == 8 || remainingTicks == 3) {
         float progress = 1.0F - (float)remainingTicks / (float)duration;
         level.playSound((Player)null, this.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 2.0F, basePitch + progress * 0.7F);
      }

   }

   private void startMomentumLock(ServerLevel level) {
      this.momentumLockCooldownTicks = this.scaledRoyalCooldown(420);
      this.royalEffects.start("momentum_lock", 90, () -> {
         this.frozenVelocities.clear();
         this.frozenPositions.clear();
         this.momentumLockAgeTicks = 0;
         this.frozenVolleyReleaseTicks = 0;
         this.stopRoyalBeamsForDirectedAttack();
         this.getNavigation().stop();

         for(Entity entity : level.getEntitiesOfClass(Entity.class, this.queenEffectBounds(40.0D), (entityx) -> this.withinQueenEffectRange(entityx, 40.0D))) {
            if (this.queenCanForceMove(entity)) {
               Vec3 velocity = entity instanceof ServerPlayer ? new Vec3(entity.getX() - entity.xo, entity.getY() - entity.yo, entity.getZ() - entity.zo) : entity.getDeltaMovement();
               this.frozenVelocities.put(entity.getUUID(), velocity);
               this.frozenPositions.put(entity.getUUID(), entity.position());
            }
         }

      }, this::tickMomentumLockEffect, () -> {
         for(Map.Entry<UUID, Vec3> entry : this.frozenVelocities.entrySet()) {
            Entity entity = level.getEntity((UUID)entry.getKey());
            if (entity != null && entity.isAlive()) {
               if (entity instanceof ServerPlayer) {
                  ServerPlayer player = (ServerPlayer)entity;
                  GravityApi.setWorldVelocity(player, (Vec3)entry.getValue());
                  player.hurtMarked = true;
               } else {
                  entity.setDeltaMovement((Vec3)entry.getValue());
               }

               entity.hasImpulse = true;
            }
         }

         this.frozenVelocities.clear();
         this.frozenPositions.clear();
         this.frozenVolleyReleaseTicks = 10;
         this.startRoyalRecovery(35);
      });
      this.playRoyalSound((SoundEvent)AntarchySoundEvents.QUEEN_ROAR.get(), 0.5F);
   }

   private void tickMomentumLockEffect() {
      Level slots = this.level();
      if (slots instanceof ServerLevel level) {
         ++this.momentumLockAgeTicks;
         RoyalHead.Slot[] var7 = RoyalHead.Slot.values();

         for(int iterator = 0; iterator < FROZEN_VOLLEY_FIRE_TICKS.length && iterator < var7.length; ++iterator) {
            if (this.momentumLockAgeTicks == FROZEN_VOLLEY_FIRE_TICKS[iterator]) {
               this.fireFrozenVolleyBolt(level, this.royalHead(var7[iterator]));
            }
         }

         Iterator<Map.Entry<UUID, Vec3>> iterator = this.frozenVelocities.entrySet().iterator();

         while(iterator.hasNext()) {
            Map.Entry<UUID, Vec3> entry = (Map.Entry)iterator.next();
            Entity entity = level.getEntity((UUID)entry.getKey());
            if (entity != null && entity.isAlive()) {
               Vec3 lockedPosition = (Vec3)this.frozenPositions.get(entry.getKey());
               if (lockedPosition != null && entity.position().distanceToSqr(lockedPosition) > 1.0E-6D) {
                  entity.teleportTo(lockedPosition.x, lockedPosition.y, lockedPosition.z);
               }

               entity.setDeltaMovement(Vec3.ZERO);
               entity.fallDistance = 0.0F;
               entity.hasImpulse = true;
               if (this.tickCount % 6 == 0) {
                  level.sendParticles(this.royalParticle(ParticleTypes.END_ROD), entity.getX(), entity.getY() + (double)entity.getBbHeight() * 0.5D, entity.getZ(), 2, 0.2D, 0.2D, 0.2D, 0.0D);
               }
            } else {
               iterator.remove();
               this.frozenPositions.remove(entry.getKey());
            }
         }

      }
   }

   private void tickCrushingGravity() {
      if (this.royalEffects.active("crushing_gravity")) {
         Level var2 = this.level();
         if (var2 instanceof ServerLevel) {
            ServerLevel level = (ServerLevel)var2;

            for(Entity entity : level.getEntitiesOfClass(Entity.class, this.queenEffectBounds(36.0D), (entityx) -> this.withinQueenEffectRange(entityx, 36.0D))) {
               if (this.queenCanForceMove(entity)) {
                  double downSign = GravityApi.isGravityInverted(entity) ? 1.0D : -1.0D;
                  if (entity instanceof ServerPlayer) {
                     ServerPlayer player = (ServerPlayer)entity;
                     if (level.getGameTime() % 3L == 0L && !player.isPassenger()) {
                        RoyalBlackHoleEntity.pushPlayer(player, new Vec3(0.0D, downSign * 0.12D * 3.0D, 0.0D), 2.0D);
                     }
                  } else {
                     entity.setDeltaMovement(entity.getDeltaMovement().add(0.0D, downSign * 0.12D, 0.0D));
                     entity.hasImpulse = true;
                  }

                  if (entity instanceof LivingEntity) {
                     LivingEntity living = (LivingEntity)entity;
                     if (this.tickCount % 8 == 0) {
                        this.spawnCrushingGravityArrow(level, living, downSign, 1.0D);
                     }
                  }
               }
            }

            if (this.tickCount % 8 == 0) {
               level.sendParticles(this.royalParticle(ACCEL_DUST), this.getX(), this.getY() + 1.0D, this.getZ(), 20, 18.0D, 1.0D, 18.0D, 0.0D);
            }

         }
      }
   }

   private void startRoyalAcceleration() {
      this.accelerationCooldownTicks = this.scaledRoyalCooldown(500);
      this.royalEffects.start("acceleration", 360, () -> {
         this.setRoyalAccelerated(true);
         this.accelerationMajorBlockTicks = 100;
         this.playRoyalSound((SoundEvent)AntarchySoundEvents.QUEEN_ROAR.get(), 1.4F);
         applyAccelModifier(this.getAttribute(Attributes.MOVEMENT_SPEED), ACCEL_SPEED_ID);
         applyAccelModifier(this.getAttribute(Attributes.FLYING_SPEED), ACCEL_FLY_ID);
      }, this::tickRoyalAccelerationEffect, () -> {
         this.setRoyalAccelerated(false);
         removeAccelModifier(this.getAttribute(Attributes.MOVEMENT_SPEED), ACCEL_SPEED_ID);
         removeAccelModifier(this.getAttribute(Attributes.FLYING_SPEED), ACCEL_FLY_ID);
         this.startRoyalRecovery(30);
      });
   }

   private static void applyAccelModifier(AttributeInstance attribute, ResourceLocation id) {
      UUID uuid = UUID.nameUUIDFromBytes(id.toString().getBytes(StandardCharsets.UTF_8));
      if (attribute != null && attribute.getModifier(uuid) == null) {
         attribute.addTransientModifier(new AttributeModifier(uuid, id.toString(), 0.9D, Operation.MULTIPLY_BASE));
      }
   }

   private static void removeAccelModifier(AttributeInstance attribute, ResourceLocation id) {
      if (attribute != null) {
         attribute.removeModifier(UUID.nameUUIDFromBytes(id.toString().getBytes(StandardCharsets.UTF_8)));
      }

   }

   private void tickRoyalAccelerationEffect() {
      if (this.accelerationMajorBlockTicks > 0) {
         --this.accelerationMajorBlockTicks;
      }

      if (this.isRoyalAccelerated()) {
         Level var2 = this.level();
         if (var2 instanceof ServerLevel) {
            ServerLevel level = (ServerLevel)var2;
            if (this.tickCount % 2 == 0) {
               level.sendParticles(this.royalParticle(ACCEL_DUST), this.getX() + (this.random.nextDouble() - 0.5D) * (double)this.getBbWidth(), this.getY() + this.random.nextDouble() * (double)this.getBbHeight(), this.getZ() + (this.random.nextDouble() - 0.5D) * (double)this.getBbWidth(), 6, 0.4D, 0.6D, 0.4D, 0.02D);
            }
         }

      }
   }

   public void die(DamageSource damageSource) {
      if (!this.level().isClientSide) {
         Level var3 = this.level();
         if (var3 instanceof ServerLevel) {
            ServerLevel level = (ServerLevel)var3;
            DimensionalTearEntity.discardQueenOwnedTears(level, this.getUUID());
            RoyalBlackHoleEntity.discardOwnedBy(level, this.getUUID(), this.getBoundingBox().inflate(128.0D));
            ManticoreEntity.discardSummonedBy(level, this.getUUID());
         }
      }

      this.discardFrozenVolley();
      this.releaseQueenDebris();
      this.royalEffects.clear();
      this.frozenVelocities.clear();
      this.frozenPositions.clear();
      removeAccelModifier(this.getAttribute(Attributes.MOVEMENT_SPEED), ACCEL_SPEED_ID);
      removeAccelModifier(this.getAttribute(Attributes.FLYING_SPEED), ACCEL_FLY_ID);
      super.die(damageSource);
   }

   private boolean spawnManticore(ServerLevel serverLevel, LivingEntity target) {
      double minimumDistance = Math.max(4.0D, (double)this.getBbWidth() * 0.55D);
      double maximumDistance = Math.max(minimumDistance + 1.0D, AntarchySettings.queenManticoreSummonRange());

      for(int attempt = 0; attempt < 8; ++attempt) {
         double angle = this.random.nextDouble() * (double)((float)Math.PI * 2F);
         double distance = Mth.lerp(this.random.nextDouble(), minimumDistance, maximumDistance);
         double x = this.getX() + Math.cos(angle) * distance;
         double y = this.getY() + (this.random.nextDouble() - 0.5D) * 2.0D;
         double z = this.getZ() + Math.sin(angle) * distance;
         ManticoreEntity manticore = (ManticoreEntity)((EntityType)AntarchyObjects.MANTICORE.get()).create(serverLevel);
         if (manticore == null) {
            return false;
         }

         manticore.moveTo(x, y, z, this.random.nextFloat() * 360.0F, 0.0F);
         BlockPos spawnPos = manticore.blockPosition();
         if (serverLevel.noCollision(manticore) && serverLevel.isEmptyBlock(spawnPos) && ManticoreEntity.canSpawn((EntityType)AntarchyObjects.MANTICORE.get(), serverLevel, MobSpawnType.MOB_SUMMONED, spawnPos, this.random)) {
            manticore.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(spawnPos), MobSpawnType.MOB_SUMMONED, (SpawnGroupData)null, (CompoundTag)null);
            manticore.markQueenSummoned(this.getUUID());
            GlimmerEchoes.markSummon(this, manticore);
            manticore.setTarget(target);
            serverLevel.addFreshEntity(manticore);
            return true;
         }

         manticore.discard();
      }

      return false;
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("ManticoreSummonCooldownTicks", this.manticoreSummonCooldownTicks);
      tag.putInt("GravityStompCooldownTicks", this.gravityStompCooldownTicks);
      tag.putInt("MomentumLockCooldownTicks", this.momentumLockCooldownTicks);
      tag.putInt("CrushingGravityCooldownTicks", this.crushingGravityCooldownTicks);
      tag.putInt("AccelerationCooldownTicks", this.accelerationCooldownTicks);
      tag.putInt("QueenChronosphereCooldownTicks", this.queenChronosphereCooldownTicks);
      tag.putInt("BlackHoleCooldownTicks", this.blackHoleCooldownTicks);
      tag.putInt("DebrisCycloneCooldownTicks", this.debrisCycloneCooldownTicks);
      tag.putInt("GraviticUpheavalCooldownTicks", this.graviticUpheavalCooldownTicks);
      tag.putInt("QueenLandingCooldownTicks", this.queenLandingCooldownTicks);
      tag.putBoolean("PendingPhaseTwoCrushingGravity", this.pendingPhaseTwoCrushingGravity);
      tag.putBoolean("PendingPhaseThreeChronosphere", this.pendingPhaseThreeChronosphere);
      tag.putString("QueuedQueenFollowUp", this.queuedQueenFollowUp.name());
      tag.putInt("QueuedQueenFollowUpTicks", this.queuedQueenFollowUpTicks);
      tag.putInt("QueuedQueenLandingRetryTicks", this.queuedQueenLandingRetryTicks);
      tag.putInt("DirectedFireballVolleyTicks", this.directedFireballVolleyTicks);
      if (this.lastQueenMajorAttack != null) {
         tag.putString("LastQueenMajorAttack", this.lastQueenMajorAttack);
      }

      if (this.naturalTrailHome != null) {
         tag.putLong("NaturalTrailSiteId", this.naturalTrailSiteId);
         tag.putLong("NaturalTrailHome", this.naturalTrailHome.asLong());
      }

   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.strandedDebrisSweepPending = true;
      this.manticoreSummonCooldownTicks = Math.max(0, tag.getInt("ManticoreSummonCooldownTicks"));
      this.gravityStompCooldownTicks = Math.max(0, tag.getInt("GravityStompCooldownTicks"));
      this.momentumLockCooldownTicks = Math.max(0, tag.getInt("MomentumLockCooldownTicks"));
      this.crushingGravityCooldownTicks = Math.max(0, tag.getInt("CrushingGravityCooldownTicks"));
      this.accelerationCooldownTicks = Math.max(0, tag.getInt("AccelerationCooldownTicks"));
      this.queenChronosphereCooldownTicks = Math.max(0, tag.getInt("QueenChronosphereCooldownTicks"));
      this.blackHoleCooldownTicks = Math.max(0, tag.getInt("BlackHoleCooldownTicks"));
      this.debrisCycloneCooldownTicks = Math.max(0, tag.getInt("DebrisCycloneCooldownTicks"));
      this.graviticUpheavalCooldownTicks = Math.max(0, tag.getInt("GraviticUpheavalCooldownTicks"));
      this.queenLandingCooldownTicks = tag.contains("QueenLandingCooldownTicks") ? Math.max(0, tag.getInt("QueenLandingCooldownTicks")) : 200;
      this.pendingPhaseTwoCrushingGravity = tag.getBoolean("PendingPhaseTwoCrushingGravity");
      this.pendingPhaseThreeChronosphere = tag.getBoolean("PendingPhaseThreeChronosphere");
      if (tag.contains("QueuedQueenFollowUp")) {
         try {
            this.queuedQueenFollowUp = QueenEntity.QueenFollowUp.valueOf(tag.getString("QueuedQueenFollowUp"));
         } catch (IllegalArgumentException var3) {
            this.queuedQueenFollowUp = QueenEntity.QueenFollowUp.NONE;
         }
      }

      this.queuedQueenFollowUpTicks = Math.max(0, tag.getInt("QueuedQueenFollowUpTicks"));
      this.queuedQueenLandingRetryTicks = Math.max(0, tag.getInt("QueuedQueenLandingRetryTicks"));
      if (this.queuedQueenFollowUp == QueenEntity.QueenFollowUp.LANDING && this.queuedQueenLandingRetryTicks == 0) {
         this.queuedQueenLandingRetryTicks = 60;
      }

      this.directedFireballVolleyTicks = Math.max(0, tag.getInt("DirectedFireballVolleyTicks"));
      this.lastQueenMajorAttack = tag.contains("LastQueenMajorAttack") ? tag.getString("LastQueenMajorAttack") : null;
      if (tag.contains("NaturalTrailHome")) {
         this.naturalTrailSiteId = tag.getLong("NaturalTrailSiteId");
         this.naturalTrailHome = BlockPos.of(tag.getLong("NaturalTrailHome"));
      }

   }

   private static record FrozenBolt(RoyalElementalProjectileEntity projectile, Vec3 velocity) {
   }

   private static enum QueenFollowUp {
      NONE,
      FIREBALL_VOLLEY,
      LANDING,
      ACCELERATION_VOLLEY;
   }

   private static enum QueenLandingStage {
      AERIAL,
      TELEGRAPH,
      DESCENT,
      IMPACT,
      GROUND_COMBAT,
      TAKEOFF;
   }

   // ---- GROID: the brain (docs/ANTARCHY_OVERHAUL.md)

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide && this.brain.exposed()) {
         amount *= 1.5F;   // out of phase after a blink, or spent after an orbit
      }
      return super.hurt(source, amount);
   }

   @Override
   protected void actuallyHurt(DamageSource source, float amount) {
      float pre = this.getHealth();
      super.actuallyHurt(source, amount);
      if (!this.level().isClientSide) this.brain.hurt(source, Math.max(0.0F, pre - this.getHealth()));
   }

   @Override
   public void registerControllers(software.bernie.geckolib.core.animation.AnimatableManager.ControllerRegistrar controllers) {
      super.registerControllers(controllers);
      var action = new software.bernie.geckolib.core.animation.AnimationController<>(this, "brain_action", QueenBrain.LAG, s -> software.bernie.geckolib.core.object.PlayState.STOP)
            .triggerableAnim("hover_cast", software.bernie.geckolib.core.animation.RawAnimation.begin().thenPlay("hover_cast"))
            .triggerableAnim("blink", software.bernie.geckolib.core.animation.RawAnimation.begin().thenPlay("blink"))
            .triggerableAnim("orbit_cast", software.bernie.geckolib.core.animation.RawAnimation.begin().thenPlay("orbit_cast"));
      // GROID (gem-fed): her own clips (tools/gen_queen_anims.py), played by QueenKit and the brain
      for (String clip : PLAYED)
         action.triggerableAnim(clip, software.bernie.geckolib.core.animation.RawAnimation.begin().thenPlay(clip));
      action.triggerableAnim("horizon_dive", software.bernie.geckolib.core.animation.RawAnimation.begin().thenLoop("horizon_dive"));
      controllers.add(action);
   }

   private static final String[] PLAYED = {"horizon_impact", "void_maw", "tidal_lock", "twelve_hours_cast", "wing_shear", "rewind_mark", "blink_out",
         "blink_strike", "hour_falls_cast", "gravity_downbeat", "takeoff", "land", "roar_queen", "threat_hourglass", "flinch_front", "flinch_left",
         "flinch_right", "stagger_air", "fall_recover"};
   private static final software.bernie.geckolib.core.animation.RawAnimation GAIT_GLIDE = software.bernie.geckolib.core.animation.RawAnimation.begin().thenLoop("glide");
   private static final software.bernie.geckolib.core.animation.RawAnimation GAIT_BANK_L = software.bernie.geckolib.core.animation.RawAnimation.begin().thenLoop("bank_l");
   private static final software.bernie.geckolib.core.animation.RawAnimation GAIT_BANK_R = software.bernie.geckolib.core.animation.RawAnimation.begin().thenLoop("bank_r");
   private static final software.bernie.geckolib.core.animation.RawAnimation GAIT_TURN_L = software.bernie.geckolib.core.animation.RawAnimation.begin().thenLoop("hover_turn_l");
   private static final software.bernie.geckolib.core.animation.RawAnimation GAIT_TURN_R = software.bernie.geckolib.core.animation.RawAnimation.begin().thenLoop("hover_turn_r");
   private static final software.bernie.geckolib.core.animation.RawAnimation GAIT_WATCH = software.bernie.geckolib.core.animation.RawAnimation.begin().thenLoop("idle_hover_watch");
   private static final software.bernie.geckolib.core.animation.RawAnimation GAIT_PROWL = software.bernie.geckolib.core.animation.RawAnimation.begin().thenLoop("prowl");
   private static final software.bernie.geckolib.core.animation.RawAnimation GAIT_COIL = software.bernie.geckolib.core.animation.RawAnimation.begin().thenLoop("idle_coil");
   private static final software.bernie.geckolib.core.animation.RawAnimation DEATH_ECLIPSE = software.bernie.geckolib.core.animation.RawAnimation.begin().thenPlayAndHold("death_eclipse");
   private float gaitYawO;

   /**
    * GROID (gem-fed): her gait from how she actually moves (client side): a glide when fast, banking into turns, turning on the spot in a hover,
    * watching the ground when she has no foe; on foot a prowl, and coiled at rest.
    */
   @Override
   protected software.bernie.geckolib.core.object.PlayState locomotionPredicate(software.bernie.geckolib.core.animation.AnimationState<RoyalBossEntity> state) {
      if (this.isDeadOrDying()) return software.bernie.geckolib.core.object.PlayState.STOP;
      var c = state.getController();
      double dx = this.getX() - this.xo, dz = this.getZ() - this.zo;
      double speed = Math.sqrt(dx * dx + dz * dz);
      float turn = Mth.wrapDegrees(this.yBodyRot - this.gaitYawO);
      this.gaitYawO = this.yBodyRot;
      c.setAnimationSpeed(1.0D);
      if (this.isRoyalFlying()) {
         if (speed > 0.45D) return state.setAndContinue(Math.abs(turn) > 2.5F ? (turn > 0 ? GAIT_BANK_L : GAIT_BANK_R) : GAIT_GLIDE);
         if (Math.abs(turn) > 2.0F) return state.setAndContinue(turn > 0 ? GAIT_TURN_L : GAIT_TURN_R);
         if (speed > 0.15D && Math.abs(turn) > 1.2F) return state.setAndContinue(turn > 0 ? GAIT_BANK_L : GAIT_BANK_R);
         return this.isAggressive() ? super.locomotionPredicate(state) : state.setAndContinue(GAIT_WATCH);
      }
      if (speed > 0.02D) {
         c.setAnimationSpeed(Mth.clamp(speed / 0.12D, 0.6D, 1.8D));
         return state.setAndContinue(GAIT_PROWL);
      }
      return this.isAggressive() ? super.locomotionPredicate(state) : state.setAndContinue(GAIT_COIL);
   }

   @Override
   protected software.bernie.geckolib.core.object.PlayState bodyActionPredicate(software.bernie.geckolib.core.animation.AnimationState<RoyalBossEntity> state) {
      return this.isDeadOrDying() ? state.setAndContinue(DEATH_ECLIPSE) : software.bernie.geckolib.core.object.PlayState.STOP;
   }

   /** GROID: her death clip (death_eclipse, 4 s) plays out before the body goes. */
   @Override
   protected int deathDurationTicks() {
      return 85;
   }

   @Override
   public java.util.Set<String> moveNames() {
      return this.brain.moveNames();
   }

   @Override
   public boolean forceMove(String name) {
      return this.brain.force(name);
   }

}
