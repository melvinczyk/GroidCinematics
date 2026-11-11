package com.groid.cinematics.added.antarchy.entity.nightmare;

import com.groid.cinematics.added.antarchy.config.AntarchySettings;
import com.groid.cinematics.added.antarchy.AntarchyObjects;
import com.groid.cinematics.added.antarchy.AntarchySoundEvents;
import com.groid.cinematics.added.antarchy.AntarchyTags;
import com.groid.cinematics.added.antarchy.boss.BossCombatUtil;
import com.groid.cinematics.added.antarchy.damage.AntarchyDamageSources;
import com.groid.cinematics.added.antarchy.entity.ConfiguredMobSpawnUtil;
import com.groid.cinematics.added.antarchy.entity.NearestFirstTargetGoal;
import com.groid.cinematics.added.antarchy.lib.gravity.GravityApi;
import com.groid.cinematics.added.antarchy.lib.gravity.GravityDirection;
import com.groid.cinematics.added.antarchy.lib.gravity.GravityRotationUtil;
import com.groid.cinematics.added.antarchy.lib.shake.client.CameraShake;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class NightmareEntity extends Monster implements GeoEntity, com.groid.cinematics.added.antarchy.brain.BrainBoss {
   private static final EntityDataAccessor<Integer> ANIMATION_STATE = SynchedEntityData.defineId(NightmareEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> ACTIVE_SPECIAL_ANIMATION = SynchedEntityData.defineId(NightmareEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> ROARING = SynchedEntityData.defineId(NightmareEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> PHASE_TWO = SynchedEntityData.defineId(NightmareEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> PHASE_TWO_TEXTURE = SynchedEntityData.defineId(NightmareEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> PHASE_TRANSITIONING = SynchedEntityData.defineId(NightmareEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Float> BODY_PITCH = SynchedEntityData.defineId(NightmareEntity.class, EntityDataSerializers.FLOAT);
   private static final String ATTACK_COOLDOWN_KEY = "AttackCooldown";
   private static final String ROAR_COOLDOWN_KEY = "RoarCooldown";
   private static final String INTRO_ROAR_USED_KEY = "IntroRoarUsed";
   private static final String TARGETLESS_TICKS_KEY = "TargetlessTicks";
   private static final String PHASE_TWO_KEY = "PhaseTwo";
   private static final String PHASE_TWO_TEXTURE_KEY = "PhaseTwoTexture";
   private static final String PHASE_TRANSITIONING_KEY = "PhaseTransitioning";
   private static final String PHASE_TRANSITION_TICKS_KEY = "PhaseTransitionTicks";
   private static final String PENDING_PHASE_TRANSITION_KEY = "PendingPhaseTransition";
   private static final String PORTAL_COOLDOWN_KEY = "PortalCooldown";
   private static final int ANIM_IDLE = 0;
   private static final int ANIM_WALK = 1;
   private static final int ANIM_FLY = 2;
   private static final int SPECIAL_NONE = 0;
   private static final int SPECIAL_ATTACK = 1;
   private static final int SPECIAL_ATTACK_P2 = 2;
   private static final int SPECIAL_FLY_ATTACK = 3;
   private static final int SPECIAL_FLY_ATTACK_P2 = 4;
   private static final int SPECIAL_ROAR = 5;
   private static final int SPECIAL_ROAR_P2 = 6;
   private static final int SPECIAL_PHASE_TWO = 7;
   private static final int SPECIAL_PORTAL_ENTER = 8;
   private static final int SPECIAL_PORTAL_EXIT = 9;
   private static final int SPECIAL_DEATH = 10;
   private static final int ATTACK_TOTAL_TICKS = 20;
   private static final int ATTACK_COMMIT_TICK = 6;
   private static final int ATTACK_DAMAGE_TICK = 11;
   private static final int ATTACK_RECOVERY_MISS_TICKS = 14;
   private static final int ATTACK_RECOVERY_HIT_TICKS = 6;
   private static final int ROAR_PULSE_REMAINING_TICKS = 18;
   private static final double ROAR_PULSE_RADIUS = 16.0D;
   private static final int INTRO_ROAR_TICKS = 30;
   private static final int COMBAT_ROAR_TICKS = 30;
   private static final int DEATH_TICKS = 30;
   private static final int TARGET_RESET_TICKS = 60;
   private static final int MIN_AIRBORNE_TICKS_FOR_FLY_ANIM = 4;
   private static final int DREAD_TICKS = 160;
   private static final int WEAKNESS_TICKS = 100;
   private static final int BLOCK_BREAK_TICKS = 10;
   private static final int TAKEOFF_COMMIT_TICKS = 8;
   private static final int ROAR_FLIGHT_RECOVERY_TICKS = 16;
   private static final int PENDING_PHASE_TIMEOUT_TICKS = 100;
   private static final int TARGET_MEMORY_TICKS = 240;
   private static final int TARGET_HOLD_TICKS = 60;
   private static final int FLIGHT_GOAL_LOST_TICKS = 20;
   private static final int FLIGHT_STUCK_TICKS = 50;
   private static final int FORCED_GROUND_TICKS = 100;
   private static final int LAST_SEEN_PURSUIT_TICKS = 20;
   private static final int UNREACHABLE_TICKS = 60;
   private static final int UNREACHABLE_REPEAT_DELAY_TICKS = 40;
   private static final double UNREACHABLE_RANGE_SQR = 64.0D;
   private static final int PORTAL_UNSEEN_TICKS = 40;
   private static final int WING_BEAT_TICKS = 44;
   private static final int SWOOP_NONE = 0;
   private static final int SWOOP_WINDUP = 1;
   private static final int SWOOP_DIVE = 2;
   private static final int SWOOP_WINDUP_TICKS = 14;
   private static final int SWOOP_MAX_DIVE_TICKS = 40;
   private static final int SWOOP_RECOVERY_TICKS = 24;
   private static final int SWOOP_CRASH_RECOVERY_TICKS = 40;
   private static final int SWOOP_CLIP_TICKS = 20;
   private static final int SWOOP_FAILED_RETRY_TICKS = 40;
   private static final int SWOOP_REPEAT_CHANCE_DIVISOR = 4;
   private static final double SWOOP_SPEED = 1.1D;
   private static final double SWOOP_OVERSHOOT_SPEED = 1.0D;
   private static final double SWOOP_OVERSHOOT = 7.0D;
   private static final double SWOOP_MIN_RANGE_SQR = 64.0D;
   private static final double SWOOP_MAX_RANGE_SQR = 400.0D;
   private static final double SWOOP_MAX_VERTICAL = 10.0D;
   private static final double SWOOP_CLIP_LEAD_BLOCKS = 13.0D;
   private static final double SWOOP_COMMIT_ARC_DOT = 0.6D;
   private static final float SWOOP_DAMAGE_MULTIPLIER = 1.2F;
   private static final float AMBUSH_DAMAGE_MULTIPLIER = 1.15F;
   private static final double AMBUSH_MAX_RANGE_SQR = 144.0D;
   private static final double ATTACK_ARC_DOT = 0.35D;
   private static final double ATTACK_START_ARC_DOT = 0.3D;
   private static final double ATTACK_MAX_OFFSET_ABOVE = 4.2D;
   private static final double GROUND_ATTACK_MAX_OFFSET_BELOW = 2.0D;
   private static final float ATTACK_START_TURN_DEGREES = 30.0F;
   private static final float ATTACK_WINDUP_TURN_DEGREES = 12.0F;
   private static final float FLIGHT_TURN_DEGREES = 7.0F;
   private static final float GROUND_TURN_DEGREES = 12.0F;
   private static final float GROUND_FACE_TURN_DEGREES = 8.0F;
   private static final float HEAD_YAW_DEGREES = 20.0F;
   private static final float HEAD_PITCH_DEGREES = 15.0F;
   private static final float MAX_BODY_PITCH_DEGREES = 25.0F;
   private static final double GROUND_FACE_RANGE_SQR = 64.0D;
   private static final double FLIGHT_ARRIVAL_SPEED_SCALE = 0.22D;
   private static final double FLIGHT_ACCEL_SCALE = 1.5D;
   private static final int PHASE_TWO_TRANSITION_TICKS = 80;
   private static final int PHASE_TWO_TEXTURE_SWAP_TICKS = 53;
   private static final int PORTAL_TOTAL_TICKS = 79;
   private static final int PORTAL_EXIT_OPEN_TICK = 34;
   private static final int PORTAL_ENTER_TICK = 20;
   private static final int PORTAL_HIDE_TICK = 55;
   private static final int PORTAL_TELEPORT_TICK = 56;
   private static final int PORTAL_REAPPEAR_TICK = 57;
   private static final int PORTAL_TRAVEL_INVULNERABLE_TICKS = 2;
   private static final int PORTAL_LIFETIME_TICKS = 89;
   private static final double PATROL_SPEED = 0.34D;
   private static final double COMBAT_FLIGHT_SPEED = 0.725D;
   private static final double GROUND_APPROACH_SPEED = 0.82D;
   private static final double ATTACK_START_RANGE_SQR = 42.25D;
   private static final double ATTACK_LUNGE_SPEED = 0.55D;
   private static final double AMBUSH_LUNGE_SPEED = 0.75D;
   private static final double ATTACK_HIT_FORWARD_OFFSET = 1.7D;
   private static final double ATTACK_HIT_HALF_WIDTH = 1.85D;
   private static final double ATTACK_HIT_MIN_Y_OFFSET = -0.35D;
   private static final double ATTACK_HIT_MAX_Y_OFFSET = 4.4D;
   private static final double ATTACK_COMMIT_HORIZONTAL_RANGE = 4.2D;
   private static final double ATTACK_COMMIT_HORIZONTAL_RANGE_SQR = 17.64D;
   private static final double FLIGHT_ENGAGE_RANGE_SQR = 42.25D;
   private static final double FLIGHT_DISENGAGE_RANGE_SQR = 30.25D;
   private static final double FLIGHT_ATTACK_RANGE_SQR = 49.0D;
   private static final double ROAR_RETRY_DISTANCE_SQR = 400.0D;
   private static final double PHASE_TWO_HEALTH_FRACTION = 0.5D;
   private static final int PORTAL_SEARCH_RETRY_TICKS = 10;
   private static final double PORTAL_RANGE = 72.0D;
   private static final double PORTAL_MIN_RANGE_SQR = 81.0D;
   private static final double PORTAL_ENTRY_EXIT_MIN_RANGE_SQR = 64.0D;
   private static final double PORTAL_EXIT_OFFSET = 6.0D;
   private static final double PORTAL_EXIT_SIDE_OFFSET = 4.0D;
   private static final double PORTAL_EXIT_AIR_HEIGHT = 2.5D;
   private static final double FLYING_APPROACH_STRAFE_OFFSET = 2.1D;
   private static final double FLYING_APPROACH_HEIGHT = 0.0D;
   private static final double FLYING_APPROACH_HEIGHT_PHASE_TWO = 0.12D;
   private static final double FLYING_APPROACH_TOO_CLOSE_RANGE_SQR = 9.0D;
   private static final double FLYING_OVERHEAD_STALL_RANGE_SQR = 4.0D;
   private static final double FLYING_OVERHEAD_STALL_HEIGHT = 1.35D;
   private static final double FLYING_OVERHEAD_RELEASE_HEIGHT = 1.0D;
   private static final double LOW_PROFILE_FLIGHT_DISENGAGE_RANGE_SQR = 12.25D;
   private static final double LOW_PROFILE_FLIGHT_DISENGAGE_VERTICAL = 1.4D;
   private static final double LOW_PROFILE_FLIGHT_DISENGAGE_OVERHEAD = 1.35D;
   private static final double FLYING_OVERHEAD_DESCENT_BACK_OFFSET = 2.3D;
   private static final double FLYING_OVERHEAD_DESCENT_SIDE_OFFSET = 2.4D;
   private static final double FLYING_ATTACK_MAX_OVERHEAD_COMMIT_HEIGHT = 1.2D;
   private static final double FLYING_ATTACK_BODY_TARGET_HEIGHT = 0.65D;
   private static final double FLYING_ATTACK_MIN_TARGET_HEIGHT = 0.16D;
   private static final double LOW_PROFILE_TARGET_MAX_HEIGHT = 1.2D;
   private static final double LOW_PROFILE_OVERHEAD_DESCENT_BACK_OFFSET = 2.9D;
   private static final double LOW_PROFILE_OVERHEAD_DESCENT_SIDE_OFFSET = 3.0D;
   private static final double LOW_PROFILE_TOO_CLOSE_BACK_OFFSET = 3.2D;
   private static final double LOW_PROFILE_TOO_CLOSE_STRAFE_SCALE = 0.85D;
   private static final double ANIMATION_MOVEMENT_THRESHOLD_SQR = 0.01D;
   private static final int[] PORTAL_EXIT_HEIGHT_ORDER = new int[]{0, 1, -1, 2, -2, 3, 4, -3};
   private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");
   private static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop("walk");
   private static final RawAnimation FLY_ANIM = RawAnimation.begin().thenLoop("fly");
   private static final RawAnimation PHASE_TWO_IDLE_ANIM = RawAnimation.begin().thenLoop("idle_P2");
   private static final RawAnimation PHASE_TWO_WALK_ANIM = RawAnimation.begin().thenLoop("walk_P2");
   private static final RawAnimation PHASE_TWO_FLY_ANIM = RawAnimation.begin().thenLoop("fly_P2");
   private static final String LOCOMOTION_CONTROLLER = "main_controller";
   private static final int LOCOMOTION_TRANSITION_TICKS = 5;
   private static final String SPECIAL_CONTROLLER = "special_controller";
   private static final String SPECIAL_ATTACK_TRIGGER = "attack";
   private static final String SPECIAL_ATTACK_P2_TRIGGER = "attack_P2";
   private static final String SPECIAL_FLY_ATTACK_TRIGGER = "attack2";
   private static final String SPECIAL_FLY_ATTACK_P2_TRIGGER = "attack2_P2";
   private static final String SPECIAL_ROAR_TRIGGER = "roar";
   private static final String SPECIAL_ROAR_P2_TRIGGER = "roar_P2";
   private static final String SPECIAL_PHASE_TWO_TRIGGER = "phase2";
   private static final String SPECIAL_PORTAL_ENTER_TRIGGER = "portal_enter";
   private static final String SPECIAL_PORTAL_EXIT_TRIGGER = "portal_out";
   private static final RawAnimation ATTACK_ANIM = RawAnimation.begin().thenPlay("attack");
   private static final RawAnimation ATTACK_P2_ANIM = RawAnimation.begin().thenPlay("attack_P2");
   private static final RawAnimation FLY_ATTACK_ANIM = RawAnimation.begin().thenPlay("attack2");
   private static final RawAnimation FLY_ATTACK_P2_ANIM = RawAnimation.begin().thenPlay("attack2_P2");
   private static final RawAnimation ROAR_ANIM = RawAnimation.begin().thenPlay("roar");
   private static final RawAnimation ROAR_P2_ANIM = RawAnimation.begin().thenPlay("roar_P2");
   private static final RawAnimation PHASE_TWO_TRANSITION_ANIM = RawAnimation.begin().thenPlay("phase2");
   private static final RawAnimation PORTAL_ENTER_ANIM = RawAnimation.begin().thenPlay("portal_enter");
   private static final RawAnimation PORTAL_EXIT_ANIM = RawAnimation.begin().thenPlay("portal_out");
   private static final RawAnimation DEATH_ANIM = RawAnimation.begin().thenPlayAndHold("death");
   // GROID: the brain's moves (NightmareBrain, docs/ANTARCHY_OVERHAUL.md)
   private static final RawAnimation HAG_RIDE_ANIM = RawAnimation.begin().thenPlay("hag_ride");
   private static final RawAnimation ECLIPSE_ANIM = RawAnimation.begin().thenPlay("eclipse");
   private static final RawAnimation TAIL_L_ANIM = RawAnimation.begin().thenPlay("tail_spike_l");
   private static final RawAnimation TAIL_R_ANIM = RawAnimation.begin().thenPlay("tail_spike_r");
   private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
   private int attackCooldown;
   private int attackAnimationTicks;
   private int attackRecoveryTicks;
   private boolean attackConnected;
   private boolean ambushAttack;
   private boolean lastAttackWasSwoop;
   private int swoopPhase = 0;
   private int swoopTicks;
   private int swoopCooldown;
   private int swoopClipTicks;
   private double swoopTravelled;
   private double swoopStrikeDistance;
   private boolean swoopClipStarted;
   private boolean swoopRepeatAllowed;
   private @Nullable Vec3 swoopDirection;
   private @Nullable Vec3 swoopOvershootDirection;
   private final Set<UUID> swoopHits = new HashSet();
   private int pendingPhaseTicks;
   private int unseenTargetTicks;
   private int unreachableTicks;
   private boolean unreachablePressure;
   private @Nullable Vec3 lastSeenTargetPos;
   private int targetHoldTicks;
   private int forcedGroundTicks;
   private int flightGoalTick;
   private int flightStuckTicks;
   private double flightBestDistance = Double.MAX_VALUE;
   private int approachSide = 1;
   private int ceilingCheckTick = -1;
   private boolean ceilingCheckResult;
   private float clientBodyPitch;
   private float clientBodyPitchO;
   private int roarTicks;
   final NightmareBrain brain = new NightmareBrain(this);
   private boolean roarPulsePending;
   private int roarCooldown;
   private int targetlessTicks;
   private int airborneTicks;
   private int landingCooldown;
   private int groundMoveTicks;
   private int wingFlapCooldown;
   private int blockBreakCooldown;
   private int phaseTransitionTicks;
   private int portalCooldown;
   private int portalSearchRetryTicks;
   private int portalAttackTicks;
   private int portalTravelTicks;
   private int takeoffCommitTicks;
   private boolean attackHitApplied;
   private boolean introRoarUsed;
   private boolean flyingToTarget;
   private boolean pendingPhaseTransition;
   private int lastTriggeredSpecialAnimation = 0;
   private Vec3 portalExitPos;
   private @Nullable NightmarePortalEntity entryPortal;
   private @Nullable NightmarePortalEntity exitPortal;

   public NightmareEntity(EntityType<? extends NightmareEntity> entityType, Level level) {
      super(entityType, level);
      this.moveControl = new NightmareEntity.NightmareMoveControl();
      this.setMaxUpStep(1.1F);
      this.xpReward = 25;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, AntarchySettings.nightmareHealth()).add(Attributes.ATTACK_DAMAGE, AntarchySettings.nightmareAttackDamage()).add(Attributes.MOVEMENT_SPEED, AntarchySettings.nightmareMovementSpeed()).add(Attributes.FLYING_SPEED, 0.375D).add(Attributes.FOLLOW_RANGE, 48.0D).add(Attributes.KNOCKBACK_RESISTANCE, 0.75D).add(Attributes.ARMOR, AntarchySettings.nightmareMobArmor()).add(Attributes.ARMOR_TOUGHNESS, AntarchySettings.nightmareMobArmorToughness());
   }

   public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnReason, SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
      ConfiguredMobSpawnUtil.applyConfiguredHealth(this, AntarchySettings.nightmareHealth());
      return super.finalizeSpawn(level, difficulty, spawnReason, spawnData, dataTag);
   }

   public static boolean canSpawn(EntityType<NightmareEntity> entityType, ServerLevelAccessor level, MobSpawnType spawnReason, BlockPos pos, RandomSource random) {
      if (false /* GROID: Antarchy's trial spawners are not ported */) {
         return level.getDifficulty() != Difficulty.PEACEFUL;
      } else {
         boolean posEmpty = level.isEmptyBlock(pos);
         boolean floorSpawn = level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP) && level.isEmptyBlock(pos.above());
         boolean ceilingSpawn = level.getBlockState(pos.above()).isFaceSturdy(level, pos.above(), Direction.DOWN) && level.isEmptyBlock(pos.below());
         return level.getDifficulty() != Difficulty.PEACEFUL && posEmpty && (floorSpawn || ceilingSpawn);
      }
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(ANIMATION_STATE, 0);
      this.entityData.define(ACTIVE_SPECIAL_ANIMATION, 0);
      this.entityData.define(ROARING, false);
      this.entityData.define(PHASE_TWO, false);
      this.entityData.define(PHASE_TWO_TEXTURE, false);
      this.entityData.define(PHASE_TRANSITIONING, false);
      this.entityData.define(BODY_PITCH, 0.0F);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(1, new NightmareEntity.NightmarePhaseTransitionGoal());
      this.goalSelector.addGoal(2, new NightmareEntity.NightmarePortalGoal());
      this.goalSelector.addGoal(3, new NightmareEntity.NightmareRoarGoal());
      this.goalSelector.addGoal(4, new NightmareEntity.NightmareFlyToTargetGoal());
      this.goalSelector.addGoal(5, new NightmareEntity.NightmareMeleeGoal());
      this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16.0F));
      this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
      this.goalSelector.addGoal(9, new NightmareEntity.NightmareWanderGoal());
      this.targetSelector.addGoal(1, (new NightmareEntity.NightmareHurtByTargetGoal()).setAlertOthers(new Class[0]).setUnseenMemoryTicks(240));
      this.targetSelector.addGoal(2, (new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, this::canTargetEntity)).setUnseenMemoryTicks(240));
      this.targetSelector.addGoal(3, (new NearestFirstTargetGoal<>(this, Mob.class, 10, true, false, this::canTargetEntity)).setUnseenMemoryTicks(240));
   }

   // ---- GROID: the brain's hands (NightmareBrain)

   @Override
   public java.util.Set<String> moveNames() {
      return this.brain.moveNames();
   }

   @Override
   public boolean forceMove(String name) {
      return this.brain.force(name);
   }

   boolean brainCanBite(@Nullable LivingEntity t) {
      return t != null && this.attackCooldown <= 0 && this.attackRecoveryTicks <= 0 && this.canStartAttackOn(t);
   }

   void brainBite(@Nullable LivingEntity t) {
      if (t != null) this.startAttack(t);
   }

   boolean brainCanSwoop(@Nullable LivingEntity t) {
      return t != null && this.canStartSwoop(t);
   }

   void brainSwoop() {
      this.startSwoop();
   }

   /** Night terror: the portal from phase one on, whether it is seen or not (the exit is in its blind side). */
   boolean brainCanPortal(@Nullable LivingEntity t) {
      if (t == null || this.isCombatLocked() || this.portalAttackTicks > 0 || this.portalSearchRetryTicks > 0 || this.roarTicks > 0) return false;
      if (this.distanceToSqr(t) > 5184.0D || this.horizontalDistanceToSqr(t) < 36.0D) return false;
      if (this.findPortalExitPos(t, this.getPortalEntryPosition()) == null) {
         this.portalSearchRetryTicks = 10;
         return false;
      }
      return true;
   }

   void brainPortal(@Nullable LivingEntity t) {
      if (t != null) this.startPortalAttack(t);
   }

   void brainCancel() {
      this.attackAnimationTicks = 0;
      this.attackRecoveryTicks = 0;
      if (this.swoopPhase != 0) this.cancelSwoop();
      if (this.portalAttackTicks > 0) this.cancelPortalAttack();
      this.clearActiveSpecialAnimation();
   }

   void brainClip(int id) {
      this.clearActiveSpecialAnimation();
      this.lastTriggeredSpecialAnimation = 0;
      this.selectSpecialAnimation(id);
   }

   void brainClearClip() {
      this.clearActiveSpecialAnimation();
   }

   boolean brainFlying() {
      return this.shouldUseFlyingLocomotion();
   }

   void brainFlap(float pitch) {
      this.playSound((SoundEvent)AntarchySoundEvents.NIGHTMARE_FLAP.get(), 1.6F, pitch * 0.5F);
   }

   void brainFace(LivingEntity t, float max) {
      this.faceTowardTarget(t, max);
   }

   void brainFaceAt(Vec3 at, float max) {
      Vec3 d = this.localDeltaTo(at);
      if (d.horizontalDistanceSqr() > 1.0E-4D) this.brainYaw(Mth.approachDegrees(this.getYRot(), (float)(Mth.atan2(d.z, d.x) * (180D / Math.PI)) - 90.0F, max));
   }

   void brainYaw(float yaw) {
      this.setYRot(yaw);
      this.yBodyRot = yaw;
      this.yHeadRot = yaw;
   }

   boolean brainCanHit(LivingEntity t) {
      return this.canTargetEntity(t) && this.hasLineOfSight(t);
   }

   boolean brainFoe(LivingEntity e) {
      return this.canTargetEntity(e);
   }

   DamageSource brainDamage() {
      return this.nightmareDamageSource();
   }

   float brainAttackDamage() {
      return (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE);
   }

   void brainStrikeEffects(LivingEntity v) {
      this.applyNightmareStrikeEffects(v);
   }

   void brainBiteSound() {
      this.playNightmareBiteSound();
   }

   void brainKnock(LivingEntity v, double h, double up) {
      this.knockAway(v, h, up);
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{new AnimationController(this, "main_controller", 5, this::mainAnimController)});
      controllers.add(new AnimationController[]{(new AnimationController(this, "special_controller", 0, (state) -> PlayState.STOP)).triggerableAnim("attack", ATTACK_ANIM).triggerableAnim("attack_P2", ATTACK_P2_ANIM).triggerableAnim("attack2", FLY_ATTACK_ANIM).triggerableAnim("attack2_P2", FLY_ATTACK_P2_ANIM).triggerableAnim("roar", ROAR_ANIM).triggerableAnim("roar_P2", ROAR_P2_ANIM).triggerableAnim("phase2", PHASE_TWO_TRANSITION_ANIM).triggerableAnim("portal_enter", PORTAL_ENTER_ANIM).triggerableAnim("portal_out", PORTAL_EXIT_ANIM).triggerableAnim("death", DEATH_ANIM).triggerableAnim("hag_ride", HAG_RIDE_ANIM).triggerableAnim("eclipse", ECLIPSE_ANIM).triggerableAnim("tail_spike_l", TAIL_L_ANIM).triggerableAnim("tail_spike_r", TAIL_R_ANIM)});
   }

   private PlayState mainAnimController(AnimationState<NightmareEntity> state) {
      if (this.shouldBlockLocomotionAnimation()) {
         state.getController().forceAnimationReset();
         return PlayState.STOP;
      } else {
         int animState = this.getAnimationState();
         state.getController().setAnimationSpeed(animState == 2 ? 0.45D : 1.0D);
         boolean phaseTwo = this.isPhaseTwo();
         PlayState var10000;
         switch (animState) {
            case 1:
               var10000 = state.setAndContinue(phaseTwo ? PHASE_TWO_WALK_ANIM : WALK_ANIM);
               break;
            case 2:
               var10000 = state.setAndContinue(phaseTwo ? PHASE_TWO_FLY_ANIM : FLY_ANIM);
               break;
            default:
               var10000 = state.setAndContinue(phaseTwo ? PHASE_TWO_IDLE_ANIM : IDLE_ANIM);
         }

         return var10000;
      }
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.geoCache;
   }

   protected PathNavigation createNavigation(Level level) {
      GroundPathNavigation navigation = new GroundPathNavigation(this, level);
      navigation.setCanOpenDoors(false);
      navigation.setCanFloat(true);
      navigation.setCanPassDoors(true);
      return navigation;
   }

   public void tick() {
      super.tick();
      if (this.level().isClientSide) {
         this.syncSpecialAnimationTrigger();
         this.tickClientParticles();
         this.clientBodyPitchO = this.clientBodyPitch;
         this.clientBodyPitch = Mth.approachDegrees(this.clientBodyPitch, this.entityData.get(BODY_PITCH), 2.5F);
         if (this.isRoaring()) {
            CameraShake.register(this, 32.0D, 1.35F, this::isRoaring);
         }

      } else {
         if (this.isAttackBusy()) {
            this.flightGoalTick = this.tickCount;
         }

         if (this.flyingToTarget && this.portalAttackTicks <= 0 && this.swoopPhase == 0 && this.tickCount - this.flightGoalTick > 20) {
            this.flyingToTarget = false;
         }

         this.setNoGravity(!this.pendingPhaseTransition && !this.isPhaseTransitioning() && (this.flyingToTarget && !this.isTooCloseToCeiling() || this.portalAttackTicks > 0 || this.portalTravelTicks > 0 || this.swoopPhase != 0 || this.brain.holdsAir()));
         int prevAirborneTicks = this.airborneTicks;
         this.airborneTicks = this.onGround() ? 0 : this.airborneTicks + 1;
         if (this.onGround() && prevAirborneTicks > 5) {
            this.landingCooldown = 32;
         }

         if (this.attackCooldown > 0) {
            --this.attackCooldown;
         }

         if (this.roarCooldown > 0) {
            --this.roarCooldown;
         }

         if (this.blockBreakCooldown > 0) {
            --this.blockBreakCooldown;
         }

         if (this.landingCooldown > 0) {
            --this.landingCooldown;
         }

         if (this.portalCooldown > 0) {
            --this.portalCooldown;
         }

         if (this.portalSearchRetryTicks > 0) {
            --this.portalSearchRetryTicks;
         }

         if (this.portalTravelTicks > 0) {
            --this.portalTravelTicks;
         }

         if (this.takeoffCommitTicks > 0) {
            --this.takeoffCommitTicks;
         }

         if (this.targetHoldTicks > 0) {
            --this.targetHoldTicks;
         }

         if (this.forcedGroundTicks > 0) {
            --this.forcedGroundTicks;
         }

         if (this.swoopCooldown > 0) {
            --this.swoopCooldown;
         }

         if (this.attackRecoveryTicks > 0) {
            --this.attackRecoveryTicks;
         }

         if (this.swoopClipTicks > 0 && --this.swoopClipTicks == 0 && this.attackAnimationTicks <= 0) {
            this.clearActiveSpecialAnimation();
         }

         this.setInvisible(this.portalTravelTicks > 0);
         LivingEntity target = this.getTarget();
         if (!this.canTargetEntity(target)) {
            this.setTarget((LivingEntity)null);
            target = null;
         }

         if (target == null) {
            ++this.targetlessTicks;
            if (this.targetlessTicks >= 60) {
               this.introRoarUsed = false;
            }
         } else {
            this.targetlessTicks = 0;
            this.getLookControl().setLookAt(target, 20.0F, 15.0F);
         }

         this.tickTargetMemory(target);
         this.tickUnreachableTarget(target);
         if (!this.isDeadOrDying()) this.brain.tick(target);
         if (com.groid.cinematics.added.antarchy.brain.Mind.devRig && this.tickCount % 20 == 0)
            org.slf4j.LoggerFactory.getLogger("antarchy-brain").info("[antbrain] nightmare: target {}, busy {}, intent {}, fly {}, noGrav {}, portal {}, swoop {}, atk {}/{}/{}, roar {}, landCd {}, forcedGround {}, unseen {}, pos {} / {}",
                  target == null ? "none" : target.getName().getString(), this.brain.busy(), this.brain.mind.intent(), this.flyingToTarget, this.isNoGravity(), this.portalAttackTicks, this.swoopPhase,
                  this.attackAnimationTicks, this.attackRecoveryTicks, this.attackCooldown, this.roarTicks, this.landingCooldown, this.forcedGroundTicks, this.unseenTargetTicks,
                  this.blockPosition().toShortString(), target == null ? "-" : target.blockPosition().toShortString());
         if (this.isDeadOrDying()) {
            this.clearNightmarePortals();
            this.setBodyPitch(0.0F);
         } else {
            if (this.pendingPhaseTransition) {
               this.tickPendingPhaseTransition(target);
            }

            if (this.isPhaseTransitioning()) {
               this.tickPhaseTransition(target);
            } else if (this.portalAttackTicks > 0) {
               this.tickPortalAttack(target);
            } else if (this.swoopPhase != 0) {
               this.tickSwoop(target);
            } else if (this.brain.busy()) {
               this.brain.tickMove(target);
            } else if (this.attackAnimationTicks > 0) {
               this.tickAttack(target);
            }

            this.updateAnimationState();
            this.syncSpecialAnimationTrigger();
            this.updateFacing(target);
            this.updateBodyPitch();
         }
      }
   }

   private void tickUnreachableTarget(@Nullable LivingEntity target) {
      if (!(target instanceof Player)) {
         this.unreachableTicks = 0;
         this.unreachablePressure = false;
      } else if (!this.isAttackBusy() && !this.isCombatLocked() && !this.isRoaring() && this.portalAttackTicks <= 0 && this.attackCooldown <= 0) {
         if (!(this.horizontalDistanceToSqr(target) > 64.0D) && !this.canStartAttackOn(target)) {
            if (++this.unreachableTicks >= 60) {
               this.unreachableTicks = 0;
               this.unreachablePressure = true;
               this.roarCooldown = 0;
               this.forcedGroundTicks = Math.max(this.forcedGroundTicks, 100);
               this.flyingToTarget = false;
            }

         } else {
            this.unreachableTicks = 0;
         }
      }
   }

   private void tickTargetMemory(@Nullable LivingEntity target) {
      if (target == null) {
         this.unseenTargetTicks = 0;
         this.lastSeenTargetPos = null;
      } else {
         if (this.getSensing().hasLineOfSight(target)) {
            this.unseenTargetTicks = 0;
            this.lastSeenTargetPos = target.position();
         } else {
            ++this.unseenTargetTicks;
         }

      }
   }

   public void setTarget(@Nullable LivingEntity target) {
      if (target != null && target != this.getTarget()) {
         this.targetHoldTicks = 60;
      }

      super.setTarget(target);
   }

   public float getBodyPitch(float partialTick) {
      return Mth.lerp(partialTick, this.clientBodyPitchO, this.clientBodyPitch);
   }

   private void setBodyPitch(float pitch) {
      if (Math.abs(this.entityData.get(BODY_PITCH) - pitch) >= 1.5F || pitch == 0.0F && this.entityData.get(BODY_PITCH) != 0.0F) {
         this.entityData.set(BODY_PITCH, pitch);
      }

   }

   private void updateBodyPitch() {
      if (!this.isNoGravity()) {
         this.setBodyPitch(0.0F);
      } else {
         Vec3 velocity = this.toLocal(this.getDeltaMovement());
         if (velocity.lengthSqr() < 0.01D) {
            this.setBodyPitch(0.0F);
         } else {
            float pitch = (float)(Mth.atan2(velocity.y, velocity.horizontalDistance()) * (180D / Math.PI));
            this.setBodyPitch(Mth.clamp(pitch, -25.0F, 25.0F));
         }
      }
   }

   private boolean isAttackBusy() {
      return this.attackAnimationTicks > 0 || this.attackRecoveryTicks > 0 || this.swoopPhase != 0 || this.brain.busy();
   }

   private boolean isCombatLocked() {
      return this.isPhaseTransitioning() || this.pendingPhaseTransition;
   }

   public void travel(Vec3 travelVector) {
      if (this.isEffectiveAi() && this.isNoGravity()) {
         this.move(MoverType.SELF, this.getDeltaMovement());
         this.setDeltaMovement(this.getDeltaMovement().scale(0.91D));
      } else {
         super.travel(travelVector);
      }
   }

   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide && this.brain.exposed()) {
         amount *= 1.5F;    // GROID: thrown off, or its Eclipse shut on nothing
      }
      float preHealth = this.getHealth();
      boolean result = this.hurtInner(source, amount);
      if (!this.level().isClientSide) this.brain.hurt(source, Math.max(0.0F, preHealth - this.getHealth()));
      return result;
   }

   private boolean hurtInner(DamageSource source, float amount) {
      if (BossCombatUtil.isMagicWarded(this) && BossCombatUtil.isMagicBurstSource(source)) {
         amount *= 1.0F - (float)AntarchySettings.bossMagicWardReductionFraction();
      }

      boolean bypassesProtection = source.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
      if (bypassesProtection || !this.isCombatLocked() && this.portalTravelTicks <= 0) {
         if (!bypassesProtection && !this.isPhaseTwo() && amount > 0.0F) {
            float threshold = (float)((double)this.getMaxHealth() * 0.5D);
            float mitigated = this.getDamageAfterMagicAbsorb(source, this.getDamageAfterArmorAbsorb(source, amount));
            if (this.getHealth() > threshold && this.getHealth() - mitigated <= threshold) {
               float clampedAmount = this.getHealth() - threshold;
               boolean hurt = clampedAmount > 0.0F && super.hurt(source, clampedAmount);
               if (!hurt && !(clampedAmount <= 0.0F)) {
                  return false;
               }

               this.setHealth(threshold);
               this.beginPhaseTransitionSequence();
               return true;
            }
         }

         return super.hurt(source, amount);
      } else {
         return false;
      }
   }

   public boolean doHurtTarget(Entity target) {
      if (target instanceof LivingEntity livingTarget) {
         Level var5 = this.level();
         boolean var10000;
         if (var5 instanceof ServerLevel serverLevel) {
            var10000 = livingTarget.hurt(AntarchyDamageSources.nightmareMauling(serverLevel, this), (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE));
         } else {
            var10000 = super.doHurtTarget(target);
         }

         boolean hurt = var10000;
         if (hurt) {
            this.playNightmareBiteSound();
            this.applyNightmareStrikeEffects(livingTarget);
         }

         return hurt;
      } else {
         return false;
      }
   }

   public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
      return false;
   }

   public boolean fireImmune() {
      return true;
   }

   public void lavaHurt() {
   }

   public boolean isInvulnerableTo(DamageSource source) {
      return source.is(DamageTypes.DROWN) || super.isInvulnerableTo(source);
   }

   public boolean canBeAffected(MobEffectInstance effectInstance) {
      return effectInstance.getEffect() == MobEffects.WITHER ? false : super.canBeAffected(effectInstance);
   }

   protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
   }

   public boolean canAttack(LivingEntity target) {
      return this.canTargetEntity(target) && super.canAttack(target);
   }

   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return false;
   }

   protected SoundEvent getAmbientSound() {
      return (SoundEvent)AntarchySoundEvents.NIGHTMARE_IDLE.get();
   }

   protected SoundEvent getDeathSound() {
      return (SoundEvent)AntarchySoundEvents.NIGHTMARE_DEATH.get();
   }

   protected float getSoundVolume() {
      return 1.25F;
   }

   public float getVoicePitch() {
      return 0.75F + this.random.nextFloat() * 0.1F;
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("AttackCooldown", this.attackCooldown);
      tag.putInt("RoarCooldown", this.roarCooldown);
      tag.putBoolean("IntroRoarUsed", this.introRoarUsed);
      tag.putInt("TargetlessTicks", this.targetlessTicks);
      tag.putInt("AirborneTicks", this.airborneTicks);
      tag.putBoolean("PhaseTwo", this.isPhaseTwo());
      tag.putBoolean("PhaseTwoTexture", this.hasPhaseTwoTexture());
      tag.putBoolean("PhaseTransitioning", this.isPhaseTransitioning());
      tag.putInt("PhaseTransitionTicks", this.phaseTransitionTicks);
      tag.putBoolean("PendingPhaseTransition", this.pendingPhaseTransition);
      tag.putInt("PortalCooldown", this.portalCooldown);
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.attackCooldown = tag.getInt("AttackCooldown");
      this.roarCooldown = tag.getInt("RoarCooldown");
      this.introRoarUsed = tag.getBoolean("IntroRoarUsed");
      this.targetlessTicks = tag.getInt("TargetlessTicks");
      this.airborneTicks = tag.getInt("AirborneTicks");
      this.portalCooldown = tag.getInt("PortalCooldown");
      this.setPhaseTwo(tag.getBoolean("PhaseTwo"));
      this.setPhaseTwoTexture(tag.contains("PhaseTwoTexture") ? tag.getBoolean("PhaseTwoTexture") : this.isPhaseTwo() && !this.isPhaseTransitioning());
      this.setPhaseTransitioning(tag.getBoolean("PhaseTransitioning"));
      this.phaseTransitionTicks = tag.getInt("PhaseTransitionTicks");
      this.pendingPhaseTransition = tag.getBoolean("PendingPhaseTransition");
      this.setActiveSpecialAnimation(this.isPhaseTransitioning() ? 7 : 0);
   }

   public void die(DamageSource damageSource) {
      if (!this.level().isClientSide) {
         this.attackAnimationTicks = 0;
         this.attackRecoveryTicks = 0;
         this.attackCooldown = 0;
         this.roarTicks = 0;
         this.cancelSwoop();
         this.portalAttackTicks = 0;
         this.portalTravelTicks = 0;
         this.phaseTransitionTicks = 0;
         this.setPhaseTransitioning(false);
         this.pendingPhaseTransition = false;
         this.flyingToTarget = false;
         this.clearActiveSpecialAnimation();
         this.setRoaring(false);
         this.setDeltaMovement(Vec3.ZERO);
         this.setNoGravity(false);
         this.setInvisible(false);
         this.getNavigation().stop();
         this.clearNightmarePortals();
      }

      super.die(damageSource);
   }

   protected void tickDeath() {
      ++this.deathTime;
      if (this.deathTime == 1 && !this.level().isClientSide) {
         this.selectSpecialAnimation(10);
      }

      this.setNoGravity(false);
      if (!this.onGround()) {
         Vec3 fall = this.getDeltaMovement().multiply(0.6D, 0.0D, 0.6D);
         this.setDeltaMovement(fall.x, Math.min(fall.y, 0.0D) - 0.08D, fall.z);
         this.hasImpulse = true;
      } else {
         this.setDeltaMovement(Vec3.ZERO);
      }

      if (this.deathTime >= 30 && !this.level().isClientSide && !this.isRemoved()) {
         this.level().broadcastEntityEvent(this, (byte)60);
         this.remove(RemovalReason.KILLED);
      }

   }

   public boolean isRoaring() {
      return this.entityData.get(ROARING);
   }

   public int getAnimationState() {
      return this.entityData.get(ANIMATION_STATE);
   }

   public void setArchivePreviewFlying() {
      this.setAnimationState(2);
   }

   public int getActiveSpecialAnimation() {
      return this.entityData.get(ACTIVE_SPECIAL_ANIMATION);
   }

   public boolean isPhaseTwo() {
      return this.entityData.get(PHASE_TWO);
   }

   public boolean hasPhaseTwoTexture() {
      return this.entityData.get(PHASE_TWO_TEXTURE);
   }

   public boolean isPhaseTransitioning() {
      return this.entityData.get(PHASE_TRANSITIONING);
   }

   private void setRoaring(boolean roaring) {
      this.entityData.set(ROARING, roaring);
   }

   private void setAnimationState(int animationState) {
      if (this.entityData.get(ANIMATION_STATE) != animationState) {
         this.entityData.set(ANIMATION_STATE, animationState);
      }

   }

   private void setActiveSpecialAnimation(int specialAnimation) {
      if (this.entityData.get(ACTIVE_SPECIAL_ANIMATION) != specialAnimation) {
         this.entityData.set(ACTIVE_SPECIAL_ANIMATION, specialAnimation);
      }

   }

   private void setPhaseTwo(boolean phaseTwo) {
      this.entityData.set(PHASE_TWO, phaseTwo);
   }

   private void setPhaseTwoTexture(boolean phaseTwoTexture) {
      this.entityData.set(PHASE_TWO_TEXTURE, phaseTwoTexture);
   }

   private void setPhaseTransitioning(boolean phaseTransitioning) {
      this.entityData.set(PHASE_TRANSITIONING, phaseTransitioning);
   }

   private boolean shouldStartRoar(LivingEntity target) {
      if (this.onGround() && this.roarCooldown <= 0) {
         if (this.unreachablePressure) {
            return this.hasLineOfSight(target);
         } else {
            double distanceSqr = this.distanceToSqr(target);
            if (!(distanceSqr > 400.0D) && this.isInFront(target.position(), -0.1D)) {
               return (distanceSqr > 42.25D || this.isPhaseTwo()) && this.hasLineOfSight(target);
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   private void startRoar() {
      this.roarPulsePending = this.introRoarUsed || this.unreachablePressure;
      this.unreachablePressure = false;
      this.unreachableTicks = -40;
      this.roarTicks = this.introRoarUsed ? 30 : 30;
      this.introRoarUsed = true;
      this.roarCooldown = 420 + this.random.nextInt(180);
      this.attackAnimationTicks = 0;
      this.attackHitApplied = false;
      this.setRoaring(true);
      this.selectSpecialAnimation(this.isPhaseTwo() ? 6 : 5);
      this.getNavigation().stop();
      this.setDeltaMovement(this.getDeltaMovement().scale(0.18D));
      this.playSound((SoundEvent)AntarchySoundEvents.NIGHTMARE_ROAR.get(), 2.2F, 0.7F + this.random.nextFloat() * 0.06F);
      Level var2 = this.level();
      if (var2 instanceof ServerLevel serverLevel) {
         serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, this.getX(), this.getY() + 2.0D, this.getZ(), 20, 1.1D, 0.8D, 1.1D, 0.02D);
         serverLevel.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 2.0D, this.getZ(), 12, 0.9D, 0.6D, 0.9D, 0.02D);
      }

   }

   private void tickRoar(@Nullable LivingEntity target) {
      this.getNavigation().stop();
      this.getMoveControl().setWantedPosition(this.getX(), this.getY(), this.getZ(), 0.0D);
      this.setDeltaMovement(this.getDeltaMovement().scale(0.6D));
      if (target != null) {
         this.getLookControl().setLookAt(target, 20.0F, 15.0F);
         this.faceTowardTarget(target, 14.0F);
      }

      if (this.roarPulsePending && this.roarTicks <= 18) {
         this.roarPulsePending = false;
         this.performRoarPulse();
      }

      if (--this.roarTicks <= 0) {
         this.roarTicks = 0;
         this.setRoaring(false);
         this.flyingToTarget = false;
         this.takeoffCommitTicks = 0;
         this.landingCooldown = Math.max(this.landingCooldown, 16);
         this.clearActiveSpecialAnimation();
         this.attackCooldown = Math.max(this.attackCooldown, 18);
      }

   }

   private void startAttack(LivingEntity target) {
      this.startAttack(target, false);
   }

   private void startAttack(LivingEntity target, boolean ambush) {
      this.attackAnimationTicks = 20;
      this.attackRecoveryTicks = 0;
      this.attackHitApplied = false;
      this.attackConnected = false;
      this.ambushAttack = ambush;
      this.lastAttackWasSwoop = false;
      this.attackCooldown = 38;
      this.selectSpecialAnimation(this.selectAttackSpecialAnimation());
      this.getNavigation().stop();
      this.faceTowardTarget(target, ambush ? 180.0F : 30.0F);
   }

   private void commitAttackLunge(@Nullable LivingEntity target) {
      Vec3 localForward = this.toLocalPlane(this.getViewVector(1.0F));
      if (!(localForward.lengthSqr() < 1.0E-4D)) {
         Vec3 forward = localForward.normalize();
         boolean flying = this.shouldUseFlyingLocomotion();
         double vertical = 0.0D;
         if (target != null) {
            Vec3 lungeTarget = flying ? this.getFlyingAttackTargetPos(target) : target.getEyePosition();
            Vec3 lunge = this.toLocal(lungeTarget.subtract(this.getEyePosition()));
            if (lunge.lengthSqr() > 1.0E-4D) {
               vertical = lunge.normalize().y * (flying ? 0.34D : 0.18D);
            }
         }

         Vec3 current = this.toLocal(this.getDeltaMovement());
         double upward = flying ? Math.max(vertical, -0.08D) : vertical;
         double speed = this.ambushAttack ? 0.75D : 0.55D;
         this.setDeltaMovement(this.toWorld(new Vec3(forward.x * speed, current.y * 0.18D + upward, forward.z * speed)));
         this.hasImpulse = true;
      }
   }

   private void tickAttack(@Nullable LivingEntity target) {
      this.getNavigation().stop();
      this.setDeltaMovement(this.getDeltaMovement().scale(0.93D));
      int elapsed = 20 - this.attackAnimationTicks;
      if (target != null) {
         this.getLookControl().setLookAt(target, 20.0F, 15.0F);
         if (elapsed < 6) {
            this.faceTowardTarget(target, 12.0F);
         }
      }

      if (elapsed == 6) {
         this.commitAttackLunge(target);
      }

      if (!this.attackHitApplied && elapsed >= 11) {
         this.attackHitApplied = true;
         this.playNightmareBiteSound();
         this.attackConnected = this.performAttackHit(target);
      }

      if (--this.attackAnimationTicks <= 0) {
         this.attackAnimationTicks = 0;
         this.attackRecoveryTicks = this.attackConnected ? 6 : 14;
         this.ambushAttack = false;
         this.clearActiveSpecialAnimation();
      }

   }

   private boolean canStartSwoop(LivingEntity target) {
      if (this.attackCooldown <= 0 && this.swoopCooldown <= 0 && this.isNoGravity() && this.unseenTargetTicks <= 0) {
         if (this.lastAttackWasSwoop && !this.swoopRepeatAllowed) {
            return false;
         } else {
            double horizontalDistanceSqr = this.horizontalDistanceToSqr(target);
            return horizontalDistanceSqr >= 64.0D && horizontalDistanceSqr <= 400.0D && Math.abs(this.verticalOffsetTo(target)) <= 10.0D && !this.isTooCloseToCeiling();
         }
      } else {
         return false;
      }
   }

   private void startSwoop() {
      this.swoopPhase = 1;
      this.swoopTicks = 14;
      this.swoopHits.clear();
      this.getNavigation().stop();
      this.playSound((SoundEvent)AntarchySoundEvents.NIGHTMARE_ROAR.get(), 1.2F, 1.15F + this.random.nextFloat() * 0.1F);
   }

   private void tickSwoop(@Nullable LivingEntity target) {
      if (this.swoopPhase == 1) {
         this.tickSwoopWindup(target);
      } else {
         this.tickSwoopDive();
      }

   }

   private void tickSwoopWindup(@Nullable LivingEntity target) {
      if (target == null) {
         this.finishSwoop(40, false);
      } else {
         this.getLookControl().setLookAt(target, 20.0F, 15.0F);
         this.faceTowardTarget(target, 7.0F);
         this.setDeltaMovement(this.getDeltaMovement().scale(0.7D).add(this.toWorld(new Vec3(0.0D, 0.03D, 0.0D))));
         if (this.swoopTicks % 3 == 0) {
            Level toStrike = this.level();
            if (toStrike instanceof ServerLevel) {
               ServerLevel serverLevel = (ServerLevel)toStrike;
               serverLevel.sendParticles((SimpleParticleType)AntarchyObjects.NIGHTMARE_FIRE_FLAME.get(), this.getX(), this.getY() + 2.0D, this.getZ(), 6, 1.0D, 0.5D, 1.0D, 0.01D);
            }
         }

         if (--this.swoopTicks <= 0) {
            Vec3 strike = this.getFlyingAttackTargetPos(target);
            Vec3 toStrike = strike.subtract(this.position());
            Vec3 localForward = this.toLocalPlane(toStrike);
            if (!(toStrike.lengthSqr() < 1.0E-4D) && !(localForward.lengthSqr() < 1.0E-4D) && this.isInFront(target.position(), 0.6D)) {
               Vec3 horizontal = localForward.normalize();
               Vec3 overshootDirection = this.toWorld((new Vec3(horizontal.x, 0.2D, horizontal.z)).normalize());
               Vec3 overshootEnd = strike.add(overshootDirection.scale(7.0D));
               if (this.isSwoopLaneClear(this.position(), strike) && this.isSwoopLaneClear(strike, overshootEnd)) {
                  this.swoopPhase = 2;
                  this.swoopTicks = 40;
                  this.swoopTravelled = 0.0D;
                  this.swoopStrikeDistance = toStrike.length();
                  this.swoopDirection = toStrike.normalize();
                  this.swoopOvershootDirection = overshootDirection;
                  this.swoopClipStarted = false;
                  this.lastAttackWasSwoop = true;
                  this.playSound((SoundEvent)AntarchySoundEvents.NIGHTMARE_FLAP.get(), 1.6F, 0.7F);
               } else {
                  this.finishSwoop(40, false);
               }
            } else {
               this.finishSwoop(40, false);
            }
         }
      }
   }

   private void tickSwoopDive() {
      if (this.swoopDirection != null && this.swoopOvershootDirection != null) {
         boolean crashed = this.swoopTravelled > 0.0D && (this.horizontalCollision || this.verticalCollision);
         boolean pastStrike = this.swoopTravelled >= this.swoopStrikeDistance;
         if (!crashed && --this.swoopTicks > 0 && !(this.swoopTravelled >= this.swoopStrikeDistance + 7.0D)) {
            if (!this.swoopClipStarted && this.swoopStrikeDistance - this.swoopTravelled <= 13.0D) {
               this.swoopClipStarted = true;
               this.swoopClipTicks = 20;
               this.selectSpecialAnimation(this.isPhaseTwo() ? 4 : 3);
            }

            double speed = pastStrike ? 1.0D : 1.1D;
            Vec3 velocity = (pastStrike ? this.swoopOvershootDirection : this.swoopDirection).scale(speed);
            this.setDeltaMovement(velocity);
            this.hasImpulse = true;
            this.swoopTravelled += speed;
            this.applySwoopContact(velocity);
         } else {
            this.finishSwoop(crashed ? 40 : 24, crashed);
         }
      } else {
         this.finishSwoop(40, false);
      }
   }

   private void applySwoopContact(Vec3 velocity) {
      AABB sweep = this.getBoundingBox().expandTowards(velocity).inflate(0.4D);
      float damage = (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.2F;

      for(LivingEntity victim : this.level().getEntitiesOfClass(LivingEntity.class, sweep, this::canTargetEntity)) {
         if (this.hasLineOfSight(victim) && this.swoopHits.add(victim.getUUID()) && victim.hurt(this.nightmareDamageSource(), damage)) {
            this.playNightmareBiteSound();
            this.applyNightmareStrikeEffects(victim);
            this.knockAway(victim, 1.35D, 0.35D);
         }
      }

   }

   private boolean isSwoopLaneClear(Vec3 from, Vec3 to) {
      EntityDimensions dimensions = this.getType().getDimensions();
      double length = from.distanceTo(to);
      int samples = Math.max(1, Mth.ceil(length / 2.0D));

      for(int i = 1; i <= samples; ++i) {
         Vec3 sample = from.lerp(to, (double)i / (double)samples);
         AABB box = dimensions.makeBoundingBox(sample);
         if (!this.level().hasChunksAt(BlockPos.containing(box.minX, box.minY, box.minZ), BlockPos.containing(box.maxX, box.maxY, box.maxZ)) || !this.level().noCollision(this, box)) {
            return false;
         }
      }

      return true;
   }

   private void finishSwoop(int recoveryTicks, boolean crashed) {
      boolean failed = this.swoopPhase == 1;
      this.swoopPhase = 0;
      this.swoopTicks = 0;
      this.swoopDirection = null;
      this.swoopOvershootDirection = null;
      this.swoopHits.clear();
      if (failed) {
         this.swoopCooldown = Math.max(this.swoopCooldown, recoveryTicks);
      } else {
         this.attackRecoveryTicks = recoveryTicks;
         this.attackCooldown = Math.max(this.attackCooldown, recoveryTicks + 10);
         this.swoopRepeatAllowed = this.random.nextInt(4) == 0;
         int baseCooldown = 140 + this.random.nextInt(80);
         this.swoopCooldown = this.isPhaseTwo() ? baseCooldown * 3 / 4 : baseCooldown;
         this.setDeltaMovement(this.getDeltaMovement().scale(crashed ? 0.1D : 0.5D));
         if (crashed) {
            this.playSound(SoundEvents.GENERIC_SMALL_FALL, 1.5F, 0.6F);
         }

      }
   }

   private void cancelSwoop() {
      this.swoopPhase = 0;
      this.swoopTicks = 0;
      this.swoopClipTicks = 0;
      this.swoopDirection = null;
      this.swoopOvershootDirection = null;
      this.swoopHits.clear();
   }

   private void performRoarPulse() {
      Level area = this.level();
      if (area instanceof ServerLevel serverLevel) {
         AABB var5 = this.getBoundingBox().inflate(16.0D);

         for(Player player : serverLevel.getEntitiesOfClass(Player.class, var5, this::canTargetEntity)) {
            if (!(this.distanceToSqr(player) > 256.0D) && this.hasLineOfSight(player)) {
               player.addEffect(new MobEffectInstance((MobEffect)AntarchyObjects.DREAD.get(), 160, 0));
               NightmareBiteEntity.spawnTelegraphAt(serverLevel, player, this.isPhaseTwo());
            }
         }

         serverLevel.sendParticles((SimpleParticleType)AntarchyObjects.NIGHTMARE_FIRE_FLAME.get(), this.getX(), this.getY() + 1.5D, this.getZ(), 36, 4.0D, 0.4D, 4.0D, 0.08D);
      }
   }

   private void beginPhaseTransitionSequence() {
      this.attackAnimationTicks = 0;
      this.attackRecoveryTicks = 0;
      this.ambushAttack = false;
      this.pendingPhaseTicks = 0;
      this.cancelSwoop();
      this.portalAttackTicks = 0;
      this.portalTravelTicks = 0;
      this.attackHitApplied = false;
      this.portalExitPos = null;
      this.pendingPhaseTransition = !this.onGround();
      this.flyingToTarget = false;
      this.clearNightmarePortals();
      this.getNavigation().stop();
      this.setRoaring(false);
      this.setInvisible(false);
      this.setNoGravity(false);
      this.roarCooldown = Math.max(this.roarCooldown, 80);
      this.portalCooldown = Math.max(this.portalCooldown, 140);
      if (this.pendingPhaseTransition) {
         Vec3 fall = this.getDeltaMovement();
         this.setDeltaMovement(fall.x * 0.25D, Math.min(fall.y, 0.0D) - 0.08D, fall.z * 0.25D);
         this.clearActiveSpecialAnimation();
      } else {
         this.startPhaseTransition();
      }
   }

   private void startPhaseTransition() {
      this.setPhaseTwo(true);
      this.setPhaseTwoTexture(false);
      this.setPhaseTransitioning(true);
      this.pendingPhaseTransition = false;
      this.pendingPhaseTicks = 0;
      this.flyingToTarget = false;
      this.selectSpecialAnimation(7);
      this.phaseTransitionTicks = 80;
      this.attackAnimationTicks = 0;
      this.portalAttackTicks = 0;
      this.portalTravelTicks = 0;
      this.attackHitApplied = false;
      this.portalExitPos = null;
      this.clearNightmarePortals();
      this.getNavigation().stop();
      this.setRoaring(false);
      this.setInvisible(false);
      this.setDeltaMovement(Vec3.ZERO);
      this.setNoGravity(false);
      this.roarCooldown = Math.max(this.roarCooldown, 80);
      this.portalCooldown = Math.max(this.portalCooldown, 140);
      this.playSound((SoundEvent)AntarchySoundEvents.NIGHTMARE_ROAR.get(), 2.2F, 0.68F + this.random.nextFloat() * 0.06F);
   }

   private void tickPendingPhaseTransition(@Nullable LivingEntity target) {
      this.getNavigation().stop();
      this.setNoGravity(false);
      this.flyingToTarget = false;
      this.clearActiveSpecialAnimation();
      if (target != null) {
         this.getLookControl().setLookAt(target, 20.0F, 15.0F);
      }

      if (!this.onGround() && ++this.pendingPhaseTicks < 100) {
         Vec3 fall = this.getDeltaMovement();
         this.setDeltaMovement(fall.x * 0.35D, Math.min(fall.y, 0.0D) - 0.08D, fall.z * 0.35D);
         this.hasImpulse = true;
      } else {
         this.setDeltaMovement(Vec3.ZERO);
         this.startPhaseTransition();
      }
   }

   private void tickPhaseTransition(@Nullable LivingEntity target) {
      this.getNavigation().stop();
      this.setNoGravity(false);
      if (!this.onGround()) {
         Vec3 fall = this.getDeltaMovement();
         this.setDeltaMovement(fall.x * 0.2D, Math.min(fall.y, 0.0D) - 0.08D, fall.z * 0.2D);
         this.hasImpulse = true;
      } else {
         this.setDeltaMovement(Vec3.ZERO);
      }

      this.getMoveControl().setWantedPosition(this.getX(), this.getY(), this.getZ(), 0.0D);
      if (target != null) {
         this.getLookControl().setLookAt(target, 20.0F, 15.0F);
      }

      if (this.phaseTransitionTicks % 8 == 0) {
         Level var3 = this.level();
         if (var3 instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)var3;
            serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, this.getX(), this.getY() + 1.9D, this.getZ(), 12, 1.0D, 0.7D, 1.0D, 0.01D);
            serverLevel.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 1.9D, this.getZ(), 10, 0.8D, 0.5D, 0.8D, 0.02D);
         }
      }

      if (!this.hasPhaseTwoTexture() && 80 - this.phaseTransitionTicks >= 53) {
         this.setPhaseTwoTexture(true);
      }

      if (--this.phaseTransitionTicks <= 0) {
         this.phaseTransitionTicks = 0;
         this.setPhaseTwoTexture(true);
         this.setPhaseTransitioning(false);
         this.clearActiveSpecialAnimation();
         this.attackCooldown = Math.max(this.attackCooldown, 18);
      }

   }

   private boolean canStartPortalAttack(LivingEntity target) {
      if (this.isPhaseTwo() && !this.isCombatLocked() && this.portalCooldown <= 0 && this.portalSearchRetryTicks <= 0 && !this.isAttackBusy() && this.roarTicks <= 0) {
         if (this.distanceToSqr(target) > 5184.0D) {
            return false;
         } else if (this.portalAttackTicks > 0) {
            return false;
         } else {
            boolean seen = this.unseenTargetTicks == 0;
            if (seen && this.horizontalDistanceToSqr(target) < 81.0D) {
               return false;
            } else if (!seen && this.unseenTargetTicks < 40) {
               return false;
            } else if (this.findPortalExitPos(target, this.getPortalEntryPosition()) == null) {
               this.portalSearchRetryTicks = 10;
               return false;
            } else {
               return true;
            }
         }
      } else {
         return false;
      }
   }

   private void startPortalAttack(LivingEntity target) {
      Vec3 entryPos = this.getPortalEntryPosition();
      Level var4 = this.level();
      if (var4 instanceof ServerLevel serverLevel) {
         this.clearNightmarePortals();
         this.portalExitPos = null;
         this.portalAttackTicks = 79;
         this.portalTravelTicks = 0;
         this.attackAnimationTicks = 0;
         this.attackHitApplied = false;
         this.attackCooldown = 24;
         this.portalCooldown = 180 + this.random.nextInt(100);
         this.setInvisible(false);
         this.clearActiveSpecialAnimation();
         this.getNavigation().stop();
         this.entryPortal = NightmarePortalEntity.spawnAt(serverLevel, entryPos, this, this.position(), 89);
      }
   }

   private void openPortalExit(@Nullable LivingEntity target) {
      Vec3 exitPos = target != null ? this.findPortalExitPos(target, this.getPortalEntryPosition()) : null;
      if (exitPos != null) {
         Level var4 = this.level();
         if (var4 instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)var4;
            this.portalExitPos = exitPos;
            this.exitPortal = NightmarePortalEntity.spawnAt(serverLevel, exitPos, this, this.position(), 55);
            if (this.isPhaseTwo() && target != null) {
               // GROID: phase two, a feint: a second exit opens across the target from the real one (it never comes out of it)
               Vec3 mirror = this.findValidPortalPosition(target.position().scale(2.0D).subtract(exitPos));
               if (mirror != null && mirror.distanceToSqr(exitPos) > 36.0D) NightmarePortalEntity.spawnAt(serverLevel, mirror, this, this.position(), 55);
            }
            serverLevel.playSound((Player)null, exitPos.x, exitPos.y, exitPos.z, SoundEvents.END_PORTAL_SPAWN, SoundSource.HOSTILE, 0.6F, 1.1F);
            if (this.entryPortal != null) {
               this.entryPortal.linkTo(this.exitPortal);
               this.exitPortal.linkTo(this.entryPortal);
            }

            return;
         }
      }

      this.cancelPortalAttack();
   }

   private void cancelPortalAttack() {
      this.portalAttackTicks = 0;
      this.portalTravelTicks = 0;
      this.portalExitPos = null;
      this.portalCooldown = Math.max(this.portalCooldown, 40);
      if (this.entryPortal != null) {
         this.entryPortal.closeNow();
      }

      if (this.exitPortal != null) {
         this.exitPortal.closeNow();
      }

      this.entryPortal = null;
      this.exitPortal = null;
      this.flyingToTarget = false;
      this.clearActiveSpecialAnimation();
      this.setInvisible(false);
   }

   private void tickPortalAttack(@Nullable LivingEntity target) {
      this.getNavigation().stop();
      this.setDeltaMovement(this.getDeltaMovement().scale(0.55D));
      if (target != null) {
         this.getLookControl().setLookAt(target, 20.0F, 15.0F);
         this.faceTowardTarget(target, 12.0F);
      }

      int elapsed = 79 - this.portalAttackTicks;
      if (elapsed == 20) {
         this.selectSpecialAnimation(8);
         this.flyingToTarget = false;
         this.setDeltaMovement(Vec3.ZERO);
         this.hasImpulse = true;
      }

      if (elapsed == 34) {
         this.openPortalExit(target);
         if (this.portalAttackTicks <= 0) {
            return;
         }
      }

      if (elapsed >= 20 && elapsed < 57) {
         this.flyingToTarget = false;
         this.getMoveControl().setWantedPosition(this.getX(), this.getY(), this.getZ(), 0.0D);
         this.setDeltaMovement(Vec3.ZERO);
      }

      if (elapsed == 55) {
         this.portalTravelTicks = Math.max(this.portalTravelTicks, 2);
         this.setInvisible(true);
         this.setDeltaMovement(Vec3.ZERO);
         this.hasImpulse = true;
      }

      if (elapsed == 56 && this.portalExitPos != null) {
         if (!this.level().noCollision(this, this.getType().getDimensions().makeBoundingBox(this.portalExitPos))) {
            this.cancelPortalAttack();
            return;
         }

         this.executePortalTeleport(target);
      }

      if (elapsed == 57) {
         this.setInvisible(false);
         this.selectSpecialAnimation(9);
         if (target != null) {
            this.faceTowardTarget(target, 180.0F);
         }
      }

      if (--this.portalAttackTicks <= 0) {
         this.finishPortalAttack(target);
      }

   }

   private void finishPortalAttack(@Nullable LivingEntity target) {
      this.portalAttackTicks = 0;
      this.portalExitPos = null;
      this.entryPortal = null;
      this.exitPortal = null;
      this.setInvisible(false);
      this.clearActiveSpecialAnimation();
      boolean canAmbush = target != null && this.distanceToSqr(target) <= 144.0D && this.hasLineOfSight(target);
      this.flyingToTarget = target != null && !this.onGround() && this.forcedGroundTicks <= 0;
      if (this.flyingToTarget) {
         this.landingCooldown = 0;
         this.flightGoalTick = this.tickCount;
         this.takeoffCommitTicks = 8;
      }

      if (canAmbush) {
         this.startAttack(target, true);
      }

   }

   private void executePortalTeleport(@Nullable LivingEntity target) {
      if (this.portalExitPos != null) {
         this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), SoundEvents.PORTAL_TRAVEL, SoundSource.HOSTILE, 0.22F, 0.96F + this.random.nextFloat() * 0.08F);
         this.portalTravelTicks = 2;
         this.setPortalCooldown();
         this.setInvisible(true);
         this.teleportTo(this.portalExitPos.x, this.portalExitPos.y, this.portalExitPos.z);
         this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 0.3F, 0.92F + this.random.nextFloat() * 0.08F);
         if (target != null) {
            this.faceTowardTarget(target, 180.0F);
         }

         this.setDeltaMovement(Vec3.ZERO);
         this.hasImpulse = true;
      }
   }

   private boolean performAttackHit(@Nullable LivingEntity target) {
      Vec3 forward = this.getPlaneForward(this.getViewVector(1.0F));
      if (forward.lengthSqr() < 1.0E-4D) {
         forward = this.toWorld(new Vec3((double)(-Mth.sin(this.getYRot() * ((float)Math.PI / 180F))), 0.0D, (double)Mth.cos(this.getYRot() * ((float)Math.PI / 180F))));
      }

      if (forward.lengthSqr() < 1.0E-4D) {
         forward = this.toWorld(new Vec3(0.0D, 0.0D, 1.0D));
      }

      forward = forward.normalize();
      Vec3 strikeOrigin = this.position().add(this.toWorld(new Vec3(0.0D, (double)this.getBbHeight() * 0.55D, 0.0D))).add(forward.scale(0.4D));
      Vec3 strikeCenter = strikeOrigin.add(forward.scale(1.7D));
      Vec3 strikeMin = this.position().add(this.toWorld(new Vec3(0.0D, -0.35D, 0.0D)));
      Vec3 strikeMax = this.position().add(this.toWorld(new Vec3(0.0D, 4.4D, 0.0D)));
      AABB hitBox = new AABB(Math.min(strikeOrigin.x, strikeCenter.x) - 1.85D, Math.min(strikeMin.y, strikeMax.y), Math.min(strikeOrigin.z, strikeCenter.z) - 1.85D, Math.max(strikeOrigin.x, strikeCenter.x) + 1.85D, Math.max(strikeMin.y, strikeMax.y), Math.max(strikeOrigin.z, strikeCenter.z) + 1.85D);
      List<LivingEntity> victims = new ArrayList(this.level().getEntitiesOfClass(LivingEntity.class, hitBox, this::canTargetEntity));
      if (target != null && this.canTargetEntity(target) && !victims.contains(target) && this.canConnectAttackTo(target, forward, hitBox)) {
         victims.add(0, target);
      }

      float damage = (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE) * (this.ambushAttack ? 1.15F : 1.0F);
      double knockback = this.ambushAttack ? 1.35D : 1.15D;
      boolean connected = false;

      for(LivingEntity victim : victims) {
         if (this.canConnectAttackTo(victim, forward, hitBox) && victim.hurt(this.nightmareDamageSource(), damage)) {
            connected = true;
            this.applyNightmareStrikeEffects(victim);
            this.knockAway(victim, knockback, 0.3D);
         }
      }

      Level var17 = this.level();
      if (var17 instanceof ServerLevel serverLevel) {
         serverLevel.sendParticles((SimpleParticleType)AntarchyObjects.NIGHTMARE_FIRE_FLAME.get(), this.getX(), this.getY() + 1.6D, this.getZ(), 12, 0.9D, 0.35D, 0.9D, 0.02D);
         serverLevel.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 1.6D, this.getZ(), 8, 0.7D, 0.25D, 0.7D, 0.03D);
      }

      return connected;
   }

   private boolean canConnectAttackTo(LivingEntity victim, Vec3 forward, AABB hitBox) {
      if (!this.hasLineOfSight(victim)) {
         return false;
      } else {
         Vec3 victimCenter = victim.getBoundingBox().getCenter();
         if (!this.isInFront(victimCenter, 0.35D)) {
            return false;
         } else if (victim.getBoundingBox().inflate(0.1D).intersects(hitBox)) {
            return true;
         } else {
            Vec3 localForward = this.toLocalPlane(forward);
            Vec3 toVictim = this.toLocalPlane(victimCenter.subtract(this.position()));
            double forwardDistance = toVictim.dot(localForward.normalize());
            if (!(forwardDistance < 0.15D) && !(forwardDistance > 2.95D)) {
               Vec3 lateral = toVictim.subtract(localForward.normalize().scale(forwardDistance));
               if (lateral.lengthSqr() > 5.760000000000002D) {
                  return false;
               } else {
                  Vec3 minOffset = this.toWorld(new Vec3(0.0D, -0.35D, 0.0D));
                  Vec3 maxOffset = this.toWorld(new Vec3(0.0D, 4.800000000000001D, 0.0D));
                  double minY = Math.min(this.position().y + minOffset.y, this.position().y + maxOffset.y);
                  double maxY = Math.max(this.position().y + minOffset.y, this.position().y + maxOffset.y);
                  return victim.getBoundingBox().maxY >= minY && victim.getBoundingBox().minY <= maxY;
               }
            } else {
               return false;
            }
         }
      }
   }

   private void playNightmareBiteSound() {
      this.playSound((SoundEvent)AntarchySoundEvents.NIGHTMARE_BITE.get(), 1.3F, 0.72F + this.random.nextFloat() * 0.08F);
   }

   private void applyNightmareStrikeEffects(LivingEntity target) {
      if (target instanceof Player) {
         target.addEffect(new MobEffectInstance((MobEffect)AntarchyObjects.DREAD.get(), 160, 0));
      }

      target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0));
      Level var3 = this.level();
      if (var3 instanceof ServerLevel serverLevel) {
         serverLevel.sendParticles((SimpleParticleType)AntarchyObjects.NIGHTMARE_FIRE_FLAME.get(), target.getX(), target.getY(0.8D), target.getZ(), 10, 0.28D, 0.22D, 0.28D, 0.01D);
         serverLevel.sendParticles(ParticleTypes.SMOKE, target.getX(), target.getY(0.8D), target.getZ(), 6, 0.22D, 0.16D, 0.22D, 0.02D);
      }

   }

   private void knockAway(LivingEntity target, double horizontalStrength, double verticalStrength) {
      GravityDirection direction = this.gravityDirection();
      Vec3 localDirection = this.toLocalPlane(target.position().subtract(this.position()));
      if (localDirection.lengthSqr() < 1.0E-4D) {
         localDirection = this.toLocalPlane(this.getViewVector(1.0F));
      }

      if (localDirection.lengthSqr() < 1.0E-4D) {
         localDirection = new Vec3(1.0D, 0.0D, 0.0D);
      }

      Vec3 localPush = localDirection.normalize().scale(horizontalStrength);
      Vec3 worldPush = GravityRotationUtil.vecPlayerToWorld(localPush.x, verticalStrength, localPush.z, direction);
      target.push(worldPush.x, worldPush.y, worldPush.z);
      target.hurtMarked = true;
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

   private Vec3 toLocalPlane(Vec3 worldVector) {
      Vec3 local = this.toLocal(worldVector);
      return new Vec3(local.x, 0.0D, local.z);
   }

   private Vec3 localDeltaTo(Vec3 worldPosition) {
      return this.toLocal(worldPosition.subtract(this.position()));
   }

   private double verticalOffsetTo(LivingEntity target) {
      return this.localDeltaTo(target.position()).y;
   }

   private double verticalDistanceTo(LivingEntity target) {
      return Math.abs(this.verticalOffsetTo(target));
   }

   private double overheadGapTo(LivingEntity target) {
      return -this.localDeltaTo(target.position()).y;
   }

   private Vec3 getPlaneForward(Vec3 worldVector) {
      Vec3 local = this.toLocalPlane(worldVector);
      return local.lengthSqr() < 1.0E-4D ? Vec3.ZERO : this.toWorld(local.normalize());
   }

   private Vec3 getLocalRight(Vec3 worldForward) {
      Vec3 localForward = this.toLocalPlane(worldForward);
      if (localForward.lengthSqr() < 1.0E-4D) {
         return Vec3.ZERO;
      } else {
         Vec3 normalized = localForward.normalize();
         return this.toWorld(new Vec3(-normalized.z, 0.0D, normalized.x));
      }
   }

   private Vec3 getFlyingAttackTargetPos(LivingEntity target) {
      double targetHeight = Mth.clamp((double)target.getBbHeight() * 0.4D, 0.16D, 0.65D);
      return target.position().add(this.toWorld(new Vec3(0.0D, targetHeight, 0.0D)));
   }

   private DamageSource nightmareDamageSource() {
      Level var2 = this.level();
      DamageSource var10000;
      if (var2 instanceof ServerLevel serverLevel) {
         var10000 = AntarchyDamageSources.nightmareMauling(serverLevel, this);
      } else {
         var10000 = this.damageSources().mobAttack(this);
      }

      return var10000;
   }

   private void tryBreakBlocksToTarget() {
      if (this.blockBreakCooldown <= 0 && this.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
         Direction gravityDown = GravityRotationUtil.getGravityDownDirection(this);
         Direction sideA = gravityDown.getAxis() == Axis.X ? Direction.NORTH : Direction.EAST;
         Direction sideB = gravityDown.getAxis() == Axis.Y ? Direction.SOUTH : Direction.UP;
         BlockPos center = this.blockPosition().relative(gravityDown);
         int broken = 0;

         for(int a = -1; a <= 1 && broken < 3; ++a) {
            for(int b = -1; b <= 1 && broken < 3; ++b) {
               BlockPos pos = center.relative(sideA, a).relative(sideB, b);
               if (this.level().getBlockState(pos).is(AntarchyTags.Blocks.NIGHTMARE_BREAKABLE) && this.level().getBlockEntity(pos) == null && this.level().destroyBlock(pos, true, this)) {
                  ++broken;
               }
            }
         }

         if (broken > 0) {
            this.blockBreakCooldown = 10;
         }

      }
   }

   private boolean canTargetEntity(@Nullable LivingEntity entity) {
      if (entity != null && entity.isAlive() && entity != this && entity.getType() != this.getType() && entity.level() == this.level()) {
         if (entity.getType().is(AntarchyTags.Entities.NIGHTMARE_NO_ATTACK)) {
            return false;
         } else if (entity instanceof Player) {
            Player player = (Player)entity;
            return !player.isCreative() && !player.isSpectator() && this.level().getDifficulty() != Difficulty.PEACEFUL;
         } else {
            return entity instanceof Mob && entity.isAttackable();
         }
      } else {
         return false;
      }
   }

   private boolean canStartAttackOn(LivingEntity target) {
      if (this.distanceToSqr(target) > 42.25D) {
         return false;
      } else if (this.horizontalDistanceToSqr(target) > 17.64D) {
         return false;
      } else if (!this.isInFront(target.position(), 0.3D)) {
         return false;
      } else {
         double verticalOffset = this.verticalOffsetTo(target);
         if (verticalOffset > 4.2D) {
            return false;
         } else if (this.shouldUseFlyingLocomotion()) {
            return this.overheadGapTo(target) <= 1.2D && this.hasLineOfSight(target);
         } else {
            return verticalOffset >= -2.0D && this.hasLineOfSight(target);
         }
      }
   }

   private boolean shouldUseFlightPressure(LivingEntity target) {
      if (target != null && this.forcedGroundTicks <= 0 && !this.isTooCloseToCeiling()) {
         boolean lowProfileTarget = this.isLowProfileFlightTarget(target);
         if (this.flyingToTarget && this.takeoffCommitTicks > 0) {
            return true;
         } else {
            double distanceSqr = this.distanceToSqr(target);
            double verticalDistance = this.verticalDistanceTo(target);
            double horizontalDistanceSqr = this.horizontalDistanceToSqr(target);
            double overheadGap = this.overheadGapTo(target);
            if (lowProfileTarget && horizontalDistanceSqr <= 12.25D && verticalDistance <= 1.4D && overheadGap <= 1.35D) {
               return false;
            } else if (this.flyingToTarget) {
               if (horizontalDistanceSqr <= 17.64D && verticalDistance <= 1.0D && overheadGap <= 1.2D) {
                  return false;
               } else {
                  return distanceSqr > 17.64D || verticalDistance > 1.0D || overheadGap > 1.2D;
               }
            } else if (!(distanceSqr >= 42.25D) && !(this.verticalOffsetTo(target) > 4.2D)) {
               return this.isPhaseTwo() && (distanceSqr >= 30.25D || verticalDistance > 1.5D);
            } else {
               return true;
            }
         }
      } else {
         return false;
      }
   }

   private Vec3 getFlightApproachPosition(LivingEntity target) {
      Vec3 forward = this.getPlaneForward(target.position().subtract(this.position()));
      if (forward.lengthSqr() < 1.0E-4D) {
         forward = this.getPlaneForward(target.getLookAngle());
      }

      if (forward.lengthSqr() < 1.0E-4D) {
         forward = this.getPlaneForward(this.getViewVector(1.0F));
      }

      if (forward.lengthSqr() < 1.0E-4D) {
         forward = this.toWorld(new Vec3(0.0D, 0.0D, 1.0D));
      }

      Vec3 right = this.getLocalRight(forward);
      double strafe = (double)this.approachSide * 2.1D;
      double height = this.isPhaseTwo() ? 0.12D : 0.0D;
      double horizontalDistanceSqr = this.horizontalDistanceToSqr(target);
      double overheadGap = this.overheadGapTo(target);
      boolean lowProfileTarget = this.isLowProfileFlightTarget(target);
      Vec3 attackTarget = this.getFlyingAttackTargetPos(target);
      Vec3 anchor = target.position().subtract(forward.scale(1.8D)).add(right.scale(strafe));
      if (horizontalDistanceSqr <= 4.0D && overheadGap >= 1.35D) {
         double sideOffset = lowProfileTarget ? 3.0D : 2.4D;
         double backOffset = lowProfileTarget ? 2.9D : 2.3D;
         anchor = target.position().add(right.scale(strafe > 0.0D ? sideOffset : -sideOffset)).subtract(forward.scale(backOffset));
         return new Vec3(anchor.x, attackTarget.y, anchor.z);
      } else {
         if (horizontalDistanceSqr <= 9.0D) {
            double backOffset = lowProfileTarget ? 3.2D : 2.8D;
            double strafeScale = lowProfileTarget ? 0.85D : 0.6D;
            anchor = target.position().subtract(forward.scale(backOffset)).add(right.scale(strafe * strafeScale));
         }

         Vec3 elevated = attackTarget.add(this.toWorld(new Vec3(0.0D, height, 0.0D)));
         return new Vec3(anchor.x, elevated.y, anchor.z);
      }
   }

   private Vec3 getFlightDescentPosition(LivingEntity target) {
      Vec3 forward = this.getPlaneForward(target.position().subtract(this.position()));
      if (forward.lengthSqr() < 1.0E-4D) {
         forward = this.getPlaneForward(this.getViewVector(1.0F));
      }

      if (forward.lengthSqr() < 1.0E-4D) {
         forward = this.toWorld(new Vec3(0.0D, 0.0D, 1.0D));
      }

      Vec3 right = this.getLocalRight(forward);
      double side = (double)this.approachSide;
      boolean lowProfileTarget = this.isLowProfileFlightTarget(target);
      double sideOffset = lowProfileTarget ? 1.15D : 0.9D;
      double backOffset = lowProfileTarget ? 1.2D : 0.9D;
      Vec3 anchor = target.position().subtract(forward.scale(backOffset)).add(right.scale(side * sideOffset));
      return new Vec3(anchor.x, this.getFlyingAttackTargetPos(target).y, anchor.z);
   }

   private boolean isLowProfileFlightTarget(LivingEntity target) {
      return (double)target.getBbHeight() <= 1.2D;
   }

   private double horizontalDistanceToSqr(LivingEntity target) {
      Vec3 delta = this.localDeltaTo(target.position());
      double dx = delta.x;
      double dz = delta.z;
      return dx * dx + dz * dz;
   }

   private boolean isInFront(Vec3 position, double minimumDot) {
      Vec3 forward = this.toLocalPlane(this.getViewVector(1.0F));
      Vec3 toTarget = this.toLocalPlane(position.subtract(this.position()));
      if (!(forward.lengthSqr() < 1.0E-4D) && !(toTarget.lengthSqr() < 1.0E-4D)) {
         return forward.normalize().dot(toTarget.normalize()) >= minimumDot;
      } else {
         return true;
      }
   }

   private void faceTowardTarget(LivingEntity target, float maxTurnDegrees) {
      Vec3 toTarget = this.toLocal(target.getEyePosition().subtract(this.getEyePosition()));
      double horizontal = Math.sqrt(toTarget.x * toTarget.x + toTarget.z * toTarget.z);
      if (horizontal > 1.0E-4D) {
         float targetYaw = (float)(Mth.atan2(toTarget.z, toTarget.x) * (180D / Math.PI)) - 90.0F;
         float nextYaw = Mth.approachDegrees(this.getYRot(), targetYaw, maxTurnDegrees);
         this.setYRot(nextYaw);
         this.yBodyRot = nextYaw;
      }

   }

   private boolean isTooCloseToCeiling() {
      if (this.ceilingCheckTick != this.tickCount) {
         this.ceilingCheckTick = this.tickCount;
         AABB headroom = this.getBoundingBox().expandTowards(this.toWorld(new Vec3(0.0D, 1.0D, 0.0D)));
         this.ceilingCheckResult = !this.level().noCollision(this, headroom);
      }

      return this.ceilingCheckResult;
   }

   private Vec3 getPortalEntryPosition() {
      Vec3 forward = this.getPlaneForward(this.getViewVector(1.0F));
      if (forward.lengthSqr() < 1.0E-4D) {
         forward = this.toWorld(new Vec3(0.0D, 0.0D, 1.0D));
      }

      return this.position().add(forward.scale(1.6D));
   }

   private @Nullable Vec3 findPortalExitPos(LivingEntity target, Vec3 entryPos) {
      Vec3 forward = this.getPlaneForward(target.getLookAngle());
      if (forward.lengthSqr() < 1.0E-4D) {
         forward = this.getPlaneForward(this.getViewVector(1.0F));
      }

      if (forward.lengthSqr() < 1.0E-4D) {
         forward = this.toWorld(new Vec3(0.0D, 0.0D, 1.0D));
      }

      forward = forward.normalize();
      Vec3 right = this.getLocalRight(forward);
      Vec3 airOffset = this.toWorld(new Vec3(0.0D, 2.5D, 0.0D));
      Vec3 at = this.brain.read.target() == target ? this.brain.read.aim(this.position(), 20, 2.0D) : target.position();   // GROID: ahead of where it goes
      Vec3[] candidates = new Vec3[]{at.subtract(forward.scale(6.0D)), at.subtract(forward.scale(6.0D)).add(airOffset), at.subtract(forward.scale(6.0D)).add(right.scale(4.0D)), at.subtract(forward.scale(6.0D)).subtract(right.scale(4.0D)), at.subtract(forward.scale(6.0D)).add(right.scale(4.0D)).add(airOffset), at.subtract(forward.scale(6.0D)).subtract(right.scale(4.0D)).add(airOffset)};

      for(Vec3 candidate : candidates) {
         Vec3 adjusted = this.findValidPortalPosition(candidate);
         if (adjusted != null && adjusted.distanceToSqr(this.position()) <= 5184.0D && adjusted.distanceToSqr(entryPos) >= 64.0D && this.hasClearSightFrom(adjusted, target)) {
            return adjusted;
         }
      }

      return null;
   }

   private @Nullable Vec3 findValidPortalPosition(Vec3 base) {
      EntityDimensions dimensions = this.getType().getDimensions();

      for(int yOffset : PORTAL_EXIT_HEIGHT_ORDER) {
         Vec3 candidate = base.add(this.toWorld(new Vec3(0.0D, (double)yOffset, 0.0D)));
         AABB box = dimensions.makeBoundingBox(candidate);
         if (this.level().noCollision(this, box)) {
            return candidate;
         }
      }

      return null;
   }

   private boolean hasClearSightFrom(Vec3 position, LivingEntity target) {
      Vec3 eye = position.add(this.toWorld(new Vec3(0.0D, (double)this.getEyeHeight(), 0.0D)));
      return this.level().clip(new ClipContext(eye, target.getEyePosition(), Block.COLLIDER, Fluid.NONE, this)).getType() == Type.MISS;
   }

   private void clearNightmarePortals() {
      if (this.entryPortal != null && this.entryPortal.isAlive()) {
         this.entryPortal.discard();
      }

      if (this.exitPortal != null && this.exitPortal.isAlive()) {
         this.exitPortal.discard();
      }

      this.entryPortal = null;
      this.exitPortal = null;
   }

   private void tickClientParticles() {
      int special = this.getActiveSpecialAnimation();
      if ((this.isRoaring() || special != 0 && special != 10 || this.isPhaseTransitioning()) && this.tickCount % 3 == 0) {
         this.level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, this.getX() + (this.random.nextDouble() - 0.5D) * (double)this.getBbWidth(), this.getY() + 1.2D + this.random.nextDouble() * 1.1D, this.getZ() + (this.random.nextDouble() - 0.5D) * (double)this.getBbWidth(), 0.0D, 0.03D, 0.0D);
      }

   }

   private void updateFacing(@Nullable LivingEntity target) {
      if (!this.isCombatLocked() && this.portalAttackTicks <= 0 && this.attackAnimationTicks <= 0 && !this.isRoaring() && this.swoopPhase == 0 && !this.brain.busy()) {
         boolean flying = this.isNoGravity();
         Vec3 direction = null;
         if (target == null || !flying && (!this.getNavigation().isDone() || !(this.horizontalDistanceToSqr(target) <= 64.0D))) {
            if (flying) {
               direction = this.toLocal(this.getDeltaMovement());
            }
         } else {
            direction = this.localDeltaTo(target.position());
         }

         if (direction != null && !(direction.horizontalDistanceSqr() < 1.0E-4D)) {
            float targetYaw = (float)(Mth.atan2(direction.z, direction.x) * (180D / Math.PI)) - 90.0F;
            float nextYaw = Mth.approachDegrees(this.getYRot(), targetYaw, flying ? 7.0F : 8.0F);
            this.setYRot(nextYaw);
            if (flying) {
               this.yBodyRot = nextYaw;
            }

         }
      }
   }

   private void updateAnimationState() {
      if (this.isDeadOrDying()) {
         this.groundMoveTicks = 0;
         this.wingFlapCooldown = 0;
      } else if (this.hasActiveSpecialAnimation() && this.shouldBlockLocomotionAnimation()) {
         this.groundMoveTicks = 0;
         this.tickWingFlapSound();
      } else if (this.flyingToTarget) {
         this.groundMoveTicks = 0;
         this.setAnimationState(2);
         this.tickWingFlapSound();
      } else if (this.shouldUseFlyingLocomotion()) {
         this.groundMoveTicks = 0;
         this.setAnimationState(2);
         this.tickWingFlapSound();
      } else {
         Vec3 horizontalVelocity = this.toLocalPlane(this.getDeltaMovement());
         if (horizontalVelocity.lengthSqr() > 0.01D) {
            this.groundMoveTicks = 6;
         }

         if (this.groundMoveTicks > 0) {
            --this.groundMoveTicks;
            this.setAnimationState(1);
            this.wingFlapCooldown = 0;
         } else {
            this.setAnimationState(0);
            this.wingFlapCooldown = 0;
         }
      }
   }

   private void tickWingFlapSound() {
      if (this.level() instanceof ServerLevel) {
         if (!this.onGround() && !this.isRoaring() && !this.isDeadOrDying()) {
            Vec3 movement = this.getDeltaMovement();
            if (!(movement.lengthSqr() < 0.01D)) {
               if (this.wingFlapCooldown > 0) {
                  --this.wingFlapCooldown;
               } else {
                  this.playSound((SoundEvent)AntarchySoundEvents.NIGHTMARE_FLAP.get(), 1.25F, 0.85F + this.random.nextFloat() * 0.08F);
                  this.wingFlapCooldown = 44;
               }
            }
         } else {
            this.wingFlapCooldown = 0;
         }
      }
   }

   private boolean hasActiveSpecialAnimation() {
      return this.getActiveSpecialAnimation() != 0;
   }

   private boolean shouldBlockLocomotionAnimation() {
      int specialAnimation = this.getActiveSpecialAnimation();
      if (specialAnimation == 0) {
         return false;
      } else if (specialAnimation != 5 && specialAnimation != 6) {
         if (specialAnimation == 9) {
            return false;
         } else {
            return specialAnimation == 7 ? true : true;
         }
      } else {
         return false;
      }
   }

   private boolean shouldUseFlyingLocomotion() {
      return this.flyingToTarget || this.isNoGravity() || this.airborneTicks >= 4;
   }

   private int selectAttackSpecialAnimation() {
      boolean flyingAttack = this.shouldUseFlyingLocomotion();
      if (flyingAttack) {
         return this.isPhaseTwo() ? 4 : 3;
      } else {
         return this.isPhaseTwo() ? 2 : 1;
      }
   }

   private void selectSpecialAnimation(int specialAnimation) {
      this.setActiveSpecialAnimation(specialAnimation);
   }

   private void clearActiveSpecialAnimation() {
      this.setActiveSpecialAnimation(0);
   }

   private void syncSpecialAnimationTrigger() {
      int activeSpecialAnimation = this.getActiveSpecialAnimation();
      if (activeSpecialAnimation != 0 && this.lastTriggeredSpecialAnimation != activeSpecialAnimation) {
         String triggerName = this.specialAnimationTrigger(activeSpecialAnimation);
         if (triggerName != null) {
            this.triggerAnim("special_controller", triggerName);
         }

         this.lastTriggeredSpecialAnimation = activeSpecialAnimation;
      } else {
         if (activeSpecialAnimation == 0) {
            this.lastTriggeredSpecialAnimation = 0;
         }

      }
   }

   private @Nullable String specialAnimationTrigger(int specialAnimation) {
      String var10000;
      switch (specialAnimation) {
         case 1:
            var10000 = "attack";
            break;
         case 2:
            var10000 = "attack_P2";
            break;
         case 3:
            var10000 = "attack2";
            break;
         case 4:
            var10000 = "attack2_P2";
            break;
         case 5:
            var10000 = "roar";
            break;
         case 6:
            var10000 = "roar_P2";
            break;
         case 7:
            var10000 = "phase2";
            break;
         case 8:
            var10000 = "portal_enter";
            break;
         case 9:
            var10000 = "portal_out";
            break;
         case 10:
            var10000 = "death";
            break;
         case NightmareBrain.ANIM_HAG_RIDE:
            var10000 = "hag_ride";
            break;
         case NightmareBrain.ANIM_ECLIPSE:
            var10000 = "eclipse";
            break;
         case NightmareBrain.ANIM_TAIL_L:
            var10000 = "tail_spike_l";
            break;
         case NightmareBrain.ANIM_TAIL_R:
            var10000 = "tail_spike_r";
            break;
         default:
            var10000 = null;
      }

      return var10000;
   }

   private final class NightmareFlyToTargetGoal extends Goal {
      NightmareFlyToTargetGoal() {
         this.setFlags(EnumSet.of(Flag.MOVE));
      }

      public boolean canUse() {
         LivingEntity target = NightmareEntity.this.getTarget();
         return target != null && NightmareEntity.this.landingCooldown <= 0 && NightmareEntity.this.shouldUseFlightPressure(target) && !NightmareEntity.this.isCombatLocked() && !NightmareEntity.this.isAttackBusy() && !NightmareEntity.this.isRoaring() && NightmareEntity.this.portalAttackTicks <= 0;
      }

      public boolean canContinueToUse() {
         if (NightmareEntity.this.isAttackBusy() && !NightmareEntity.this.isCombatLocked()) {
            return true;
         } else {
            LivingEntity target = NightmareEntity.this.getTarget();
            return target != null && NightmareEntity.this.shouldUseFlightPressure(target) && !NightmareEntity.this.isCombatLocked() && !NightmareEntity.this.isRoaring() && NightmareEntity.this.portalAttackTicks <= 0;
         }
      }

      public boolean requiresUpdateEveryTick() {
         return true;
      }

      public void start() {
         NightmareEntity.this.flyingToTarget = true;
         NightmareEntity.this.takeoffCommitTicks = 8;
         NightmareEntity.this.flightGoalTick = NightmareEntity.this.tickCount;
         NightmareEntity.this.flightStuckTicks = 0;
         NightmareEntity.this.flightBestDistance = Double.MAX_VALUE;
         NightmareEntity.this.approachSide = NightmareEntity.this.random.nextBoolean() ? 1 : -1;
      }

      public void stop() {
         NightmareEntity.this.flyingToTarget = false;
         NightmareEntity.this.landingCooldown = 18;
         NightmareEntity.this.getNavigation().stop();
      }

      public void tick() {
         NightmareEntity nightmare = NightmareEntity.this;
         nightmare.flightGoalTick = nightmare.tickCount;
         LivingEntity target = nightmare.getTarget();
         if (target != null && !nightmare.isAttackBusy()) {
            if (nightmare.isTooCloseToCeiling()) {
               nightmare.flyingToTarget = false;
               nightmare.getNavigation().stop();
            } else {
               if (nightmare.onGround() && nightmare.distanceToSqr(target) >= 30.25D) {
                  nightmare.setDeltaMovement(nightmare.getDeltaMovement().add(nightmare.toWorld(new Vec3(0.0D, 0.38D, 0.0D))));
                  nightmare.hasImpulse = true;
               }

               double horizontalDistanceSqr = nightmare.horizontalDistanceToSqr(target);
               double overheadGap = nightmare.overheadGapTo(target);
               if (!this.detectStuck(target, horizontalDistanceSqr, overheadGap)) {
                  if (nightmare.brain.act(target)) {
                     // GROID: the brain picked a move (bite, swoop, portal or its own)
                  } else if (nightmare.brain.mind.intent() == com.groid.cinematics.added.antarchy.brain.Mind.Intent.REPOSITION) {
                     Vec3 blind = nightmare.brain.read.blindSide(9.0D).add(0.0D, 5.0D, 0.0D);       // circle round behind its eyes
                     nightmare.getMoveControl().setWantedPosition(blind.x, blind.y, blind.z, 0.85D);
                  } else if (horizontalDistanceSqr <= 17.64D && overheadGap > 1.2D) {
                     Vec3 descentPos = nightmare.getFlightDescentPosition(target);
                     nightmare.getMoveControl().setWantedPosition(descentPos.x, descentPos.y, descentPos.z, 0.783D);
                  } else if (nightmare.unseenTargetTicks > 20 && nightmare.lastSeenTargetPos != null && nightmare.distanceToSqr(nightmare.lastSeenTargetPos) > 16.0D) {
                     Vec3 lastSeen = nightmare.lastSeenTargetPos;
                     nightmare.getMoveControl().setWantedPosition(lastSeen.x, lastSeen.y + 1.0D, lastSeen.z, 0.725D);
                  } else {
                     Vec3 approachPos = nightmare.getFlightApproachPosition(target);
                     nightmare.getMoveControl().setWantedPosition(approachPos.x, approachPos.y, approachPos.z, 0.725D);
                  }
               }
            }
         }
      }

      private boolean detectStuck(LivingEntity target, double horizontalDistanceSqr, double overheadGap) {
         NightmareEntity nightmare = NightmareEntity.this;
         double distance = Math.sqrt(horizontalDistanceSqr) + Math.abs(overheadGap);
         if (distance < nightmare.flightBestDistance - 0.5D) {
            nightmare.flightBestDistance = distance;
            nightmare.flightStuckTicks = 0;
            return false;
         } else {
            if (nightmare.horizontalCollision || nightmare.verticalCollision || horizontalDistanceSqr <= 17.64D) {
               ++nightmare.flightStuckTicks;
            }

            if (nightmare.flightStuckTicks < 50) {
               return false;
            } else {
               nightmare.flightStuckTicks = 0;
               nightmare.flightBestDistance = Double.MAX_VALUE;
               nightmare.approachSide = -nightmare.approachSide;
               nightmare.forcedGroundTicks = 100;
               nightmare.flyingToTarget = false;
               nightmare.portalCooldown = Math.min(nightmare.portalCooldown, 20);
               nightmare.portalSearchRetryTicks = 0;
               nightmare.roarCooldown = Math.min(nightmare.roarCooldown, 40);
               return true;
            }
         }
      }
   }

   private final class NightmareHurtByTargetGoal extends HurtByTargetGoal {
      NightmareHurtByTargetGoal() {
         super(NightmareEntity.this, new Class[0]);
      }

      public boolean canUse() {
         LivingEntity current = NightmareEntity.this.getTarget();
         return current == null || !NightmareEntity.this.canTargetEntity(current) || NightmareEntity.this.targetHoldTicks <= 0 && !NightmareEntity.this.isAttackBusy() ? super.canUse() : false;
      }
   }

   private final class NightmareMeleeGoal extends MeleeAttackGoal {
      NightmareMeleeGoal() {
         super(NightmareEntity.this, 0.82D, true);
      }

      public boolean canUse() {
         LivingEntity target = NightmareEntity.this.getTarget();
         return !NightmareEntity.this.isCombatLocked() && NightmareEntity.this.portalAttackTicks <= 0 && target != null && target.isAlive() && (NightmareEntity.this.landingCooldown > 0 || !NightmareEntity.this.shouldUseFlightPressure(target));
      }

      public boolean canContinueToUse() {
         LivingEntity target = NightmareEntity.this.getTarget();
         return !NightmareEntity.this.isCombatLocked() && NightmareEntity.this.portalAttackTicks <= 0 && target != null && (NightmareEntity.this.landingCooldown > 0 || !NightmareEntity.this.shouldUseFlightPressure(target)) && super.canContinueToUse();
      }

      public void tick() {
         NightmareEntity nightmare = NightmareEntity.this;
         if (nightmare.isAttackBusy()) {
            nightmare.getNavigation().stop();
         } else {
            LivingEntity target = nightmare.getTarget();
            if (target != null) {
               double hdSqr = nightmare.horizontalDistanceToSqr(target);
               if (target.onGround() && hdSqr <= 25.0D && nightmare.overheadGapTo(target) > 1.6D) {
                  nightmare.tryBreakBlocksToTarget();
               }

               super.tick();
               if (nightmare.getNavigation().isDone() && (hdSqr > 17.64D || nightmare.unreachablePressure)) {
                  nightmare.getMoveControl().setWantedPosition(target.getX(), target.getY(), target.getZ(), 0.82D);
               }

            }
         }
      }

      protected void checkAndPerformAttack(LivingEntity target, double distanceSqr) {
         if (!NightmareEntity.this.shouldUseFlightPressure(target) || !(NightmareEntity.this.distanceToSqr(target) >= 49.0D)) {
            NightmareEntity.this.brain.act(target);     // GROID: the brain picks (bite, tail spike, eclipse...)

         }
      }
   }

   private final class NightmareMoveControl extends MoveControl {
      NightmareMoveControl() {
         super(NightmareEntity.this);
      }

      public void tick() {
         NightmareEntity nightmare = NightmareEntity.this;
         if (nightmare.isNoGravity()) {
            this.tickFlight(nightmare);
         } else {
            this.tickGround(nightmare);
         }

      }

      private void tickFlight(NightmareEntity nightmare) {
         nightmare.setXxa(0.0F);
         nightmare.setYya(0.0F);
         nightmare.setZza(0.0F);
         if (this.operation == MoveControl.Operation.MOVE_TO) {
            this.operation = MoveControl.Operation.WAIT;
            Vec3 toWanted = new Vec3(this.wantedX - nightmare.getX(), this.wantedY - nightmare.getY(), this.wantedZ - nightmare.getZ());
            double distance = toWanted.length();
            if (!(distance < 0.001D) && !(this.speedModifier <= 0.0D)) {
               double thrust = this.speedModifier * nightmare.getAttributeValue(Attributes.FLYING_SPEED);
               double acceleration = thrust * thrust;
               double topSpeed = acceleration / 0.09D * 1.1D;
               Vec3 desired = toWanted.scale(Math.min(topSpeed, distance * 0.22D) / distance);
               Vec3 steering = desired.subtract(nightmare.getDeltaMovement());
               double maxSteering = acceleration * 1.5D;
               if (steering.lengthSqr() > maxSteering * maxSteering) {
                  steering = steering.normalize().scale(maxSteering);
               }

               nightmare.setDeltaMovement(nightmare.getDeltaMovement().add(steering));
            }
         }
      }

      private void tickGround(NightmareEntity nightmare) {
         if (this.operation != MoveControl.Operation.MOVE_TO) {
            nightmare.setZza(0.0F);
         } else {
            this.operation = MoveControl.Operation.WAIT;
            Vec3 local = nightmare.localDeltaTo(new Vec3(this.wantedX, this.wantedY, this.wantedZ));
            double horizontalSqr = local.x * local.x + local.z * local.z;
            if (horizontalSqr < 0.0625D) {
               nightmare.setZza(0.0F);
            } else {
               float targetYaw = (float)(Mth.atan2(local.z, local.x) * (180D / Math.PI)) - 90.0F;
               nightmare.setYRot(this.rotlerp(nightmare.getYRot(), targetYaw, 12.0F));
               nightmare.setSpeed((float)(this.speedModifier * nightmare.getAttributeValue(Attributes.MOVEMENT_SPEED)));
               double reach = Math.max(1.0D, (double)nightmare.getBbWidth());
               if (nightmare.onGround() && local.y > (double)nightmare.maxUpStep() && horizontalSqr < reach * reach) {
                  nightmare.getJumpControl().jump();
               }

            }
         }
      }
   }

   private final class NightmarePhaseTransitionGoal extends Goal {
      NightmarePhaseTransitionGoal() {
         this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
      }

      public boolean canUse() {
         return NightmareEntity.this.isCombatLocked();
      }

      public boolean canContinueToUse() {
         return NightmareEntity.this.isCombatLocked();
      }
   }

   private final class NightmarePortalGoal extends Goal {
      NightmarePortalGoal() {
         this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
      }

      public boolean canUse() {
         LivingEntity target = NightmareEntity.this.getTarget();
         return target != null && NightmareEntity.this.portalAttackTicks > 0;     // GROID: started by the brain (Night terror)
      }

      public boolean canContinueToUse() {
         return NightmareEntity.this.portalAttackTicks > 0;
      }
   }

   private final class NightmareRoarGoal extends Goal {
      NightmareRoarGoal() {
         this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
      }

      public boolean canUse() {
         LivingEntity target = NightmareEntity.this.getTarget();
         return target instanceof Player && NightmareEntity.this.shouldStartRoar(target) && !NightmareEntity.this.isCombatLocked() && !NightmareEntity.this.isAttackBusy() && NightmareEntity.this.portalAttackTicks <= 0;
      }

      public boolean canContinueToUse() {
         return NightmareEntity.this.isRoaring();
      }

      public boolean requiresUpdateEveryTick() {
         return true;
      }

      public void start() {
         NightmareEntity.this.startRoar();
      }

      public void tick() {
         NightmareEntity.this.tickRoar(NightmareEntity.this.getTarget());
      }

      public void stop() {
         NightmareEntity.this.roarTicks = 0;
         NightmareEntity.this.setRoaring(false);
      }
   }

   private final class NightmareWanderGoal extends Goal {
      private double x;
      private double y;
      private double z;
      private int wanderTicks;

      NightmareWanderGoal() {
         this.setFlags(EnumSet.of(Flag.MOVE));
      }

      public boolean requiresUpdateEveryTick() {
         return true;
      }

      public boolean canUse() {
         if (NightmareEntity.this.getTarget() == null && !NightmareEntity.this.isDeadOrDying() && !NightmareEntity.this.isCombatLocked() && NightmareEntity.this.portalAttackTicks <= 0) {
            if (NightmareEntity.this.random.nextInt(40) != 0) {
               return false;
            } else {
               double angle = NightmareEntity.this.random.nextDouble() * Math.PI * 2.0D;
               double dist = 4.0D + NightmareEntity.this.random.nextDouble() * 10.0D;
               Vec3 localOffset = new Vec3(Math.cos(angle) * dist, 0.0D, Math.sin(angle) * dist);
               Vec3 worldOffset = NightmareEntity.this.toWorld(localOffset);
               this.x = NightmareEntity.this.getX() + worldOffset.x;
               this.y = NightmareEntity.this.getY() + worldOffset.y;
               this.z = NightmareEntity.this.getZ() + worldOffset.z;
               return true;
            }
         } else {
            return false;
         }
      }

      public boolean canContinueToUse() {
         return this.wanderTicks > 0 && NightmareEntity.this.getTarget() == null && !NightmareEntity.this.isDeadOrDying() && !NightmareEntity.this.getNavigation().isDone() && NightmareEntity.this.distanceToSqr(this.x, this.y, this.z) > 2.25D;
      }

      public void start() {
         this.wanderTicks = 160 + NightmareEntity.this.random.nextInt(80);
         NightmareEntity.this.getNavigation().moveTo(this.x, this.y, this.z, 0.34D);
      }

      public void stop() {
         NightmareEntity.this.getNavigation().stop();
      }

      public void tick() {
         --this.wanderTicks;
      }
   }
}
