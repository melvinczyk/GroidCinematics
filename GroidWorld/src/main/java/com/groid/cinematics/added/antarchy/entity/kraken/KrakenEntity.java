package com.groid.cinematics.added.antarchy.entity.kraken;

import com.groid.cinematics.added.antarchy.AntarchyPort;
import com.groid.cinematics.added.antarchy.compat.AutoPlayingSoundKeyframeHandlerCompat;
import com.groid.cinematics.added.antarchy.config.AntarchySettings;
import com.groid.cinematics.added.antarchy.AntarchyObjects;
import com.groid.cinematics.added.antarchy.AntarchySoundEvents;
import com.groid.cinematics.added.antarchy.boss.BossCombatUtil;
import com.groid.cinematics.added.antarchy.boss.EntityLinkedServerBossEvent;
import com.groid.cinematics.added.antarchy.damage.AntarchyDamageSources;
import com.groid.cinematics.added.antarchy.damage.AntarchyDamageTypes;
import com.groid.cinematics.added.antarchy.entity.MissileSquidEntity;
import com.groid.cinematics.added.antarchy.entity.OctopusBombEntity;
import com.groid.cinematics.added.antarchy.glimmerecho.GlimmerEcho;
import com.groid.cinematics.added.antarchy.glimmerecho.GlimmerEchoes;
import com.groid.cinematics.added.antarchy.lib.multipart.MultipartEntityOwner;
import com.groid.cinematics.added.antarchy.lib.multipart.MultipartLayout;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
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
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.BossEvent.BossBarOverlay;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.levelgen.Heightmap.Types;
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

public class KrakenEntity extends Monster implements GeoEntity, MultipartEntityOwner, GlimmerEcho, com.groid.cinematics.added.antarchy.brain.BrainBoss {
   private static final EntityDataAccessor<Boolean> GLIMMER_ECHO = SynchedEntityData.defineId(KrakenEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Integer> ATTACK_STATE = SynchedEntityData.defineId(KrakenEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> ROARING = SynchedEntityData.defineId(KrakenEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> PHASE_TWO = SynchedEntityData.defineId(KrakenEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Integer> ANIMATION_STATE = SynchedEntityData.defineId(KrakenEntity.class, EntityDataSerializers.INT);
   // GROID: the overhaul (docs/ANTARCHY_OVERHAUL.md): a clip restarts when this changes; the reel's aim pitch on the right shoulder
   private static final EntityDataAccessor<Integer> ANIM_SERIAL = SynchedEntityData.defineId(KrakenEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Float> REEL_AIM = SynchedEntityData.defineId(KrakenEntity.class, EntityDataSerializers.FLOAT);
   private static final RawAnimation REEL_ANIM = RawAnimation.begin().thenPlay("reel");
   private static final RawAnimation UNDERTOW_ANIM = RawAnimation.begin().thenPlay("undertow");
   private static final RawAnimation SPIN_ANIM = RawAnimation.begin().thenLoop("spin");
   private static final RawAnimation SPEW_ANIM = RawAnimation.begin().thenPlay("spew");
   private static final RawAnimation FLINCH_ANIM = RawAnimation.begin().thenPlay("flinch");
   final KrakenBrain brain = new KrakenBrain(this);
   private int seenAnimSerial = -1;
   private static final String ATTACK_COOLDOWN_KEY = "AttackCooldown";
   private static final String PHASE_TRANSITION_TICKS_KEY = "PhaseTransitionTicks";
   private static final String PHASE_SUMMON_COOLDOWN_KEY = "PhaseSummonCooldown";
   private static final String LAST_ATTACK_STATE_KEY = "LastAttackState";
   private static final String AGGRO_TRIGGERED_KEY = "AggroTriggered";
   private static final String WATER_ANCHOR_KEY = "WaterAnchor";
   private static final int ATTACK_NONE = 0;
   private static final int ATTACK_GRAB = 1;
   private static final int ATTACK_SWING_LEFT = 2;
   private static final int ATTACK_SWING_RIGHT = 3;
   private static final int ATTACK_SLAM = 4;
   private static final int ATTACK_BREACH = 5;
   private static final int ANIM_NONE = 0;
   private static final int ANIM_CRY = 1;
   private static final int ANIM_GRAB = 2;
   private static final int ANIM_SWING_LEFT = 3;
   private static final int ANIM_SWING_RIGHT = 4;
   private static final int ANIM_SLAM = 5;
   private static final int ANIM_DEATH = 6;
   private static final int DEATH_ANIM_TICKS = 60;
   private static final int BASE_XP_REWARD = 60;
   private static final int GLIMMER_XP_REWARD = 300;
   private static final int MINION_CAP = 12;
   private static final double MINION_COUNT_RANGE = 64.0D;
   private static final int ATTACK_SELECTION_RETRY_TICKS = 5;
   private static final int GLIMMER_MINION_CAP_BONUS = 4;
   private static final int GLIMMER_EXTRA_MINIONS = 1;
   private static final int GLIMMER_RING_DELAY_TICKS = 15;
   private static final double GLIMMER_RING_RADIUS = 20.0D;
   private static final float GLIMMER_RING_DAMAGE_FRACTION = 0.5F;
   private static final double GLIMMER_STRIKE_HEIGHT = 20.0D;
   private static final int PATROL_SEARCH_RETRY_TICKS = 10;
   private static final int ROAR_TICKS = 60;
   private static final int PHASE_TRANSITION_TOTAL_TICKS = 60;
   private static final int PHASE_MINION_TICK = 40;
   private static final int COMBAT_GRACE_TICKS = 200;
   private static final int TARGET_SWITCH_HOLD_TICKS = 100;
   private static final double STRIKE_BAND_BELOW = 4.0D;
   private static final double STRIKE_BAND_ABOVE = 30.0D;
   private static final double GRAB_REACH = 9.0D;
   private static final double SWING_REACH = 11.0D;
   private static final double SLAM_RADIUS = 16.0D;
   private static final double SLAM_BAND_ABOVE = 22.0D;
   private static final double SWING_ACROSS_MIDLINE = -0.1D;
   private static final double SWING_REAR_LIMIT = -0.35D;
   private static final int SWING_TOTAL_TICKS = 40;
   private static final int SWING_LOCK_TICK = 35;
   private static final int SWING_STRIKE_TICK = 24;
   private static final int SLAM_TOTAL_TICKS = 40;
   private static final int SLAM_LOCK_TICK = 28;
   private static final int SLAM_STRIKE_TICK = 20;
   private static final int GRAB_TOTAL_TICKS = 64;
   private static final int GRAB_CLIP_DELAY = 4;
   private static final int GRAB_LOCK_ELAPSED = 8;
   private static final int GRAB_CAPTURE_ELAPSED = 12;
   private static final int GRAB_RELEASE_ELAPSED = 43;
   private static final double GRAB_CAPTURE_RADIUS = 3.0D;
   private static final double GRAB_CAPTURE_HEIGHT = 4.0D;
   private static final double GRAB_MAX_PULL_SPEED = 1.2D;
   private static final double GRAB_CORRECTION_DISTANCE_SQR = 64.0D;
   private static final float GRAB_BREAK_HEALTH_FRACTION = 0.04F;
   private static final int GRAB_COOLDOWN_TICKS = 100;
   private static final int GRAB_WHIFF_EXTRA_COOLDOWN = 20;
   private static final int BREACH_TOTAL_TICKS = 40;
   private static final int BREACH_COMMIT_ELAPSED = 14;
   private static final int BREACH_ACTIVE_TICKS = 12;
   private static final double BREACH_MAX_SPEED = 2.2D;
   private static final double BREACH_OVERSHOOT = 6.0D;
   private static final double BREACH_MIN_EDGE = 14.0D;
   private static final double BREACH_MAX_EDGE = 30.0D;
   private static final int BREACH_KITE_TICKS = 60;
   private static final int BREACH_COOLDOWN_TICKS = 300;
   private static final int BREACH_BLOCKED_RETRY_TICKS = 40;
   private static final int BREACH_RECOVERY_COOLDOWN = 30;
   private static final int BREACH_TERRAIN_EXTRA_COOLDOWN = 40;
   private static final float ORBIT_RATE_PHASE_ONE = 0.018F;
   private static final float ORBIT_RATE_PHASE_TWO = 0.026F;
   private static final float ORBIT_RATE_EASE = 0.0012F;
   private static final double ORBIT_RADIUS_PHASE_ONE = 14.0D;
   private static final double ORBIT_RADIUS_PHASE_TWO = 11.0D;
   private static final double ORBIT_WATER_BIAS = 0.06D;
   private static final int DESTINATION_REFRESH_TICKS = 6;
   private static final float COMBAT_TURN_RATE = 6.0F;
   private static final float PATROL_TURN_RATE = 3.0F;
   private static final float MAX_BODY_PITCH = 15.0F;
   private static final double WATERLINE_SUBMERGE = 18.0D;
   private static final double WATER_LEASH_RANGE = 64.0D;
   private static final double WATER_ACQUIRE_RANGE = 56.0D;
   private static final double PATROL_RETURN_RANGE = 32.0D;
   private static final int WATER_SAMPLE_INTERVAL = 40;
   private static final int[] WATER_SAMPLE_RADII = new int[]{16, 32};
   private static final double FOLLOW_RANGE_LEEWAY = 1.25D;
   private static final int STUCK_CHECK_INTERVAL = 40;
   private static final int STUCK_LIFT_TICKS = 40;
   private static final int STUCK_GIVE_UP_CHECKS = 6;
   private static final double STUCK_MIN_DISTANCE_SQR = 36.0D;
   private static final int STRIKE_TELEGRAPH_TICKS = 25;
   private static final int STRIKE_TELEGRAPH_TICKS_PHASE_TWO = 20;
   private static final double STRIKE_RADIUS = 3.0D;
   private static final double STRIKE_REACH_ABOVE = 64.0D;
   private static final int MAX_MARKED_STRIKES = 6;
   private static final int STRIKE_NO_SKY_RETRY_TICKS = 20;
   private static final int STORM_REFRESH_TICKS = 100;
   private static final int STORM_DURATION_TICKS = 300;
   private static final double DAMAGE_RANGE_FALLOFF_SPAN = 45.0D;
   private static final double HITBOX_CREST_HEIGHT = 8.0D;
   private static final int RANGE_FEEDBACK_INTERVAL = 20;
   private static final Map<ServerLevel, Set<UUID>> STORM_HOLDERS = new WeakHashMap();
   private static final double GLIMMER_ABANDON_RANGE = 80.0D;
   private static final int GLIMMER_ABANDON_TICKS = 600;
   private static final ResourceLocation GLIMMER_LOOT_TABLE = AntarchyPort.id("entities/kraken_glimmer");
   private static final UUID PHASE_TWO_SPEED_ID = UUID.nameUUIDFromBytes("groidcinematics:antarchy_kraken_phase_two_speed".getBytes(StandardCharsets.UTF_8));
   private static final UUID PHASE_TWO_FLYING_SPEED_ID = UUID.nameUUIDFromBytes("groidcinematics:antarchy_kraken_phase_two_flying_speed".getBytes(StandardCharsets.UTF_8));
   private static final UUID PHASE_TWO_DAMAGE_ID = UUID.nameUUIDFromBytes("groidcinematics:antarchy_kraken_phase_two_damage".getBytes(StandardCharsets.UTF_8));
   private static final double PHASE_TWO_SPEED_BONUS = 0.15D;
   private static final double PHASE_TWO_DAMAGE_BONUS = 4.0D;
   private static final AttributeModifier PHASE_TWO_SPEED = new AttributeModifier(PHASE_TWO_SPEED_ID, "kraken_phase_two_speed", 0.15D, Operation.MULTIPLY_BASE);
   private static final AttributeModifier PHASE_TWO_FLYING_SPEED = new AttributeModifier(PHASE_TWO_FLYING_SPEED_ID, "kraken_phase_two_flying_speed", 0.15D, Operation.MULTIPLY_BASE);
   private static final AttributeModifier PHASE_TWO_DAMAGE = new AttributeModifier(PHASE_TWO_DAMAGE_ID, "kraken_phase_two_damage", 4.0D, Operation.ADDITION);
   private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");
   private static final RawAnimation CRY_ANIM = RawAnimation.begin().thenPlay("cry");
   private static final RawAnimation GRAB_ANIM = RawAnimation.begin().thenPlay("grab");
   private static final RawAnimation SWING_LEFT_ANIM = RawAnimation.begin().thenPlay("swing_left");
   private static final RawAnimation SWING_RIGHT_ANIM = RawAnimation.begin().thenPlay("swing_right");
   private static final RawAnimation SLAM_ANIM = RawAnimation.begin().thenPlay("slam");     // GROID: the slam has its own clip; the breach keeps Antarchy's "attack"
   private static final RawAnimation BREACH_ANIM = RawAnimation.begin().thenPlay("attack");
   private static final RawAnimation DEATH_ANIM = RawAnimation.begin().thenPlay("death");
   private static final Vec3 GRAB_ANCHOR_LOCAL = new Vec3(1.375D, 13.96875D, -0.78125D);
   private final ServerBossEvent bossEvent = new EntityLinkedServerBossEvent(this, Component.translatable("entity.antarchy.kraken"), BossBarColor.BLUE, BossBarOverlay.PROGRESS);
   private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
   private @Nullable Vec3 patrolTarget;
   private int patrolRetargetTicks;
   private int patrolSearchRetryTicks;
   private float orbitAngle;
   private float orbitRate;
   private boolean orbitInitialized;
   private @Nullable Vec3 combatDestination;
   private int destinationRefreshTicks;
   private @Nullable Vec3 progressDestination;
   private double progressDistanceSqr;
   private int progressCheckTicks;
   private int stuckChecks;
   private int stuckLiftTicks;
   private @Nullable BlockPos waterAnchor;
   private int noTargetTicks;
   private int lastTargetSwitchTick;
   private int rangeFeedbackTick;
   private boolean yawLocked;
   private boolean chainedSwing;
   private int grabCooldown;
   private boolean grabCaptured;
   private float grabBreakDamage;
   private @Nullable Vec3 grabPoint;
   private int lungeCooldown;
   private int kiteTicks;
   private boolean lungeBlocked;
   private Vec3 lungeVelocity = Vec3.ZERO;
   private final Set<Integer> lungeHitIds = new HashSet();
   private final List<KrakenEntity.MarkedStrike> markedStrikes = new ArrayList();
   private int attackCooldown;
   private int actionTicks;
   private int phaseTransitionTicks;
   private int phaseSummonCooldown;
   private int lastAttackState;
   private boolean aggroTriggered;
   private int grabbedTargetId = -1;
   private boolean spawnedPhaseMinions;
   private int lightningStrikeCooldown;
   private int lightningAmbientCooldown;
   private int strafeRetargetTicks;
   private float orbitDirection = 1.0F;
   private boolean stormActive;
   private int glimmerRingTicks;
   private int glimmerAbandonTicks;
   private @Nullable Entity[] multipartParts;

   public KrakenEntity(EntityType<? extends Monster> entityType, Level level) {
      super(entityType, level);
      this.moveControl = new KrakenMoveControl(this);
      this.xpReward = 60;
      this.bossEvent.setDarkenScreen(false);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, AntarchySettings.krakenHealth()).add(Attributes.ATTACK_DAMAGE, AntarchySettings.krakenAttackDamage()).add(Attributes.MOVEMENT_SPEED, AntarchySettings.krakenMovementSpeed()).add(Attributes.FLYING_SPEED, AntarchySettings.krakenFlyingSpeed()).add(Attributes.FOLLOW_RANGE, AntarchySettings.krakenFollowRange()).add(Attributes.KNOCKBACK_RESISTANCE, AntarchySettings.krakenKnockbackResistance()).add(Attributes.ARMOR, AntarchySettings.krakenArmor()).add(Attributes.ARMOR_TOUGHNESS, AntarchySettings.krakenArmorToughness());
   }

   public static boolean canSpawn(EntityType<KrakenEntity> entityType, ServerLevelAccessor level, MobSpawnType spawnReason, BlockPos pos, RandomSource random) {
      return level.getFluidState(pos).is(FluidTags.WATER) && level.getFluidState(pos.above()).is(FluidTags.WATER);
   }

   public MultipartLayout anthology$getMultipartLayout() {
      return KrakenMultipartLayout.INSTANCE;
   }

   // GROID: Anthology spawned, moved and dropped the hitbox parts from mixins on Entity; here Forge's own multipart support holds them (its levels register an
   // owner's parts when it starts being tracked), moved where the mixin did (the end of Entity.tick, i.e. baseTick) and dropped with the owner.
   private net.minecraftforge.entity.PartEntity<?>[] groid$forgeParts;

   public boolean isMultipartEntity() {
      return true;
   }

   public net.minecraftforge.entity.PartEntity<?>[] getParts() {
      Entity[] parts = com.groid.cinematics.added.antarchy.lib.multipart.MultipartFramework.ensureParts(this);
      if (this.groid$forgeParts == null || this.groid$forgeParts.length != parts.length) {
         this.groid$forgeParts = java.util.Arrays.stream(parts).filter(p -> p instanceof net.minecraftforge.entity.PartEntity).toArray(net.minecraftforge.entity.PartEntity[]::new);
      }
      return this.groid$forgeParts;
   }

   public void baseTick() {
      super.baseTick();
      this.anthology$syncMultipartParts();
   }

   public void onRemovedFromWorld() {
      super.onRemovedFromWorld();
      if (!this.level().isClientSide) this.brain.clear();
      this.anthology$discardMultipartParts();
      this.groid$forgeParts = null;
   }

   public @Nullable Entity[] anthology$getMultipartParts() {
      return this.multipartParts;
   }

   public void anthology$setMultipartParts(@Nullable Entity[] parts) {
      this.multipartParts = parts;
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(ATTACK_STATE, 0);
      this.entityData.define(ROARING, false);
      this.entityData.define(PHASE_TWO, false);
      this.entityData.define(ANIMATION_STATE, 0);
      this.entityData.define(GLIMMER_ECHO, false);
      this.entityData.define(ANIM_SERIAL, 0);
      this.entityData.define(REEL_AIM, 0F);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 20.0F));
      this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
      HurtByTargetGoal hurtByTargetGoal = new HurtByTargetGoal(this) {
         public boolean canUse() {
            return KrakenEntity.this.canSwitchTargetFromHurt() && super.canUse();
         }
      };
      hurtByTargetGoal.setAlertOthers(new Class[]{MissileSquidEntity.class});
      hurtByTargetGoal.setUnseenMemoryTicks(200);
      this.targetSelector.addGoal(1, hurtByTargetGoal);
      NearestAttackableTargetGoal<Player> playerGoal = new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, this::isWithinAcquireLeash);
      playerGoal.setUnseenMemoryTicks(200);
      this.targetSelector.addGoal(2, playerGoal);
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      // GROID: one controller for idle and actions with a 4-tick blend (docs/ANTARCHY_OVERHAUL.md): the original's idle and action controllers had no
      // blend, so every attack snapped the body from the idle's height to the clip's and back
      controllers.add(new AnimationController[]{(new AnimationController(this, "main", KrakenBrain.LAG, this::mainAnimController)).setSoundKeyframeHandler(AutoPlayingSoundKeyframeHandlerCompat.create())});
   }

   private PlayState mainAnimController(AnimationState<KrakenEntity> state) {
      int serial = this.entityData.get(ANIM_SERIAL);
      if (serial != this.seenAnimSerial) {
         this.seenAnimSerial = serial;
         if (this.getAnimationState() != 0) state.getController().forceAnimationReset();
      }
      RawAnimation anim = switch (this.getAnimationState()) {
         case 1 -> CRY_ANIM;
         case 2 -> GRAB_ANIM;
         case 3 -> SWING_LEFT_ANIM;
         case 4 -> SWING_RIGHT_ANIM;
         case 5 -> SLAM_ANIM;
         case 6 -> DEATH_ANIM;
         case 7 -> REEL_ANIM;
         case 8 -> UNDERTOW_ANIM;
         case 9 -> SPIN_ANIM;
         case 10 -> SPEW_ANIM;
         case 11 -> FLINCH_ANIM;
         case 12 -> BREACH_ANIM;
         default -> IDLE_ANIM;
      };
      return state.setAndContinue(anim);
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

   public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnReason, @Nullable SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
      double health = AntarchySettings.krakenHealth();
      double attackDamage = AntarchySettings.krakenAttackDamage();
      if (this.isGlimmerEcho()) {
         health *= AntarchySettings.glimmerKrakenHealthMultiplier();
         attackDamage *= AntarchySettings.glimmerKrakenDamageMultiplier();
      }

      ((AttributeInstance)Objects.requireNonNull(this.getAttribute(Attributes.MAX_HEALTH))).setBaseValue(health);
      this.setHealth((float)health);
      ((AttributeInstance)Objects.requireNonNull(this.getAttribute(Attributes.ATTACK_DAMAGE))).setBaseValue(attackDamage);
      this.playSound((SoundEvent)AntarchySoundEvents.KRAKEN_SUMMON.get(), 2.2F, 0.9F + this.random.nextFloat() * 0.08F);
      return super.finalizeSpawn(level, difficulty, spawnReason, spawnData, dataTag);
   }

   public void tick() {
      if (!this.level().isClientSide && this.level().getDifficulty() == Difficulty.PEACEFUL) {
         this.remove(RemovalReason.DISCARDED);
      } else {
         super.tick();
         this.setAirSupply(this.getMaxAirSupply());
         this.setNoGravity(true);
         if (this.level().isClientSide) {
            this.tickClientParticles();
            this.yBodyRot = this.getYRot();
            this.yHeadRot = this.getYRot();
         } else if (this.isDeadOrDying()) {
            this.setDeltaMovement(Vec3.ZERO);
            this.bossEvent.setProgress(0.0F);
            this.updateAnimationState();
         } else {
            if (this.isGlimmerEcho()) {
               GlimmerEchoes.tickAmbient(this, 4, 8);
               if (this.tickGlimmerAbandonment()) {
                  return;
               }

               this.tickGlimmerRing();
            }

            this.updateBossBarPlayers();
            this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
            this.tickWaterAnchor();
            if (this.attackCooldown > 0) {
               --this.attackCooldown;
            }

            if (this.phaseSummonCooldown > 0) {
               --this.phaseSummonCooldown;
            }

            if (this.grabCooldown > 0) {
               --this.grabCooldown;
            }

            if (this.lungeCooldown > 0) {
               --this.lungeCooldown;
            }

            LivingEntity target = this.resolveCombatTarget();
            this.brain.tick(target);
            this.tickLightning(target);
            if (!this.isPhaseTwo() && this.phaseTransitionTicks <= 0 && this.getHealth() <= this.getMaxHealth() * 0.5F) {
               this.startPhaseTransition();
            }

            if (this.phaseTransitionTicks > 0) {
               this.tickPhaseTransition(target);
               this.finishServerTick(target);
            } else if (target != null) {
               this.noTargetTicks = 0;
               this.getLookControl().setLookAt(target, 25.0F, 20.0F);
               this.tickStormOwnership(target);
               if (!this.aggroTriggered) {
                  this.startAggroRoar();
               }

               if (this.isRoaring()) {
                  this.tickRoarState(target);
                  this.finishServerTick(target);
               } else if (this.getAttackState() != 0) {
                  this.tickCurrentAttack(target);
                  this.finishServerTick(target);
               } else {
                  this.tickPhaseTwoPressure(target);
                  this.tickPursuitMovement(target);
                  if (this.attackCooldown <= 0 && !this.brain.act(target)) {
                     this.attackCooldown = 4;
                  }

                  this.finishServerTick(target);
               }
            } else {
               ++this.noTargetTicks;
               if (this.getAttackState() != 0 || this.isRoaring()) {
                  this.cancelCurrentAction();
               }

               if (this.noTargetTicks >= 200) {
                  this.resetCombatState();
               }

               this.tickPatrolMovement();
               this.finishServerTick((LivingEntity)null);
            }
         }
      }
   }

   private void finishServerTick(@Nullable LivingEntity target) {
      this.updateBodyRotation(target);
      this.updateAnimationState();
   }

   private @Nullable LivingEntity resolveCombatTarget() {
      LivingEntity target = this.getTarget();
      if (target != null && (!target.isAlive() || this.tickCount % 10 == 0 && !this.isValidCombatTarget(target))) {
         this.setTarget((LivingEntity)null);
         target = null;
      }

      if (target == null && this.tickCount % 10 == 0) {
         target = this.findVisibleNearbyPlayer();
         if (target != null) {
            this.setTarget(target);
         }
      }

      return target;
   }

   private boolean isValidCombatTarget(LivingEntity target) {
      if (target.isAlive() && target.level() == this.level() && this.canAttack(target)) {
         if (target instanceof Player) {
            Player player = (Player)target;
            if (player.isCreative() || player.isSpectator()) {
               return false;
            }
         }

         double followRange = this.getAttributeValue(Attributes.FOLLOW_RANGE) * 1.25D;
         if (this.horizontalDistanceToSqr(target) > followRange * followRange) {
            return false;
         } else {
            return this.anchorDistanceSqr(target) <= 4096.0D;
         }
      } else {
         return false;
      }
   }

   private boolean isWithinAcquireLeash(LivingEntity entity) {
      return this.anchorDistanceSqr(entity) <= 3136.0D;
   }

   private double anchorDistanceSqr(Entity entity) {
      if (this.waterAnchor == null) {
         return 0.0D;
      } else {
         double dx = entity.getX() - ((double)this.waterAnchor.getX() + 0.5D);
         double dz = entity.getZ() - ((double)this.waterAnchor.getZ() + 0.5D);
         return dx * dx + dz * dz;
      }
   }

   private boolean canSwitchTargetFromHurt() {
      LivingEntity attacker = this.getLastHurtByMob();
      if (attacker != null && this.anchorDistanceSqr(attacker) > 4096.0D) {
         return false;
      } else {
         return this.getTarget() == null || this.tickCount - this.lastTargetSwitchTick >= 100;
      }
   }

   public void setTarget(@Nullable LivingEntity target) {
      if (target != this.getTarget()) {
         this.lastTargetSwitchTick = this.tickCount;
         this.orbitInitialized = false;
         this.combatDestination = null;
         this.kiteTicks = 0;
      }

      super.setTarget(target);
   }

   private @Nullable Player findVisibleNearbyPlayer() {
      Player nearbyPlayer = null;
      double nearestHorizontalDistanceSqr = Double.MAX_VALUE;

      for(Player player : this.level().players()) {
         if (player.isAlive() && this.isWithinBossBarRange(player) && this.isValidCombatTarget(player) && this.isWithinAcquireLeash(player)) {
            double horizontalDistanceSqr = this.horizontalDistanceToSqr(player);
            if (horizontalDistanceSqr < nearestHorizontalDistanceSqr && this.hasLineOfSight(player)) {
               nearestHorizontalDistanceSqr = horizontalDistanceSqr;
               nearbyPlayer = player;
            }
         }
      }

      return nearbyPlayer;
   }

   public void travel(Vec3 travelVector) {
      if (this.isEffectiveAi()) {
         this.moveRelative(this.getSpeed(), travelVector);
         this.move(MoverType.SELF, this.getDeltaMovement());
         this.setDeltaMovement(this.getDeltaMovement().scale(this.isInWater() ? 0.92D : 0.91D));
      } else {
         super.travel(travelVector);
      }
   }

   public boolean hurt(DamageSource source, float amount) {
      if (BossCombatUtil.isMagicWarded(this) && BossCombatUtil.isMagicBurstSource(source)) {
         amount *= 1.0F - (float)AntarchySettings.bossMagicWardReductionFraction();
      }

      if (!source.is(DamageTypeTags.IS_FIRE) && !source.is(DamageTypes.IN_WALL) && !source.is(DamageTypes.LIGHTNING_BOLT) && !source.is(AntarchyDamageTypes.KRAKEN_LIGHTNING) && !(source.getEntity() instanceof MissileSquidEntity) && !(source.getEntity() instanceof OctopusBombEntity)) {
         boolean bypassesInvulnerability = source.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
         if (this.phaseTransitionTicks > 0 && !bypassesInvulnerability) {
            return false;
         } else {
            if (!bypassesInvulnerability) {
               float rangeMultiplier = this.damageRangeMultiplier(source);
               if (rangeMultiplier < 1.0F) {
                  this.playRangeFeedback(source);
               }

               if (rangeMultiplier <= 0.0F) {
                  return false;
               }

               amount *= rangeMultiplier;
            }

            if (this.brain.exposed()) {
               amount *= 1.5F;
            }

            float preHealth = this.getHealth();
            boolean hurt = super.hurt(source, amount);
            if (hurt && !this.level().isClientSide && this.brain.onHurt(source, Math.max(0.0F, preHealth - this.getHealth())) && this.getTarget() != null && !this.isRoaring() && this.phaseTransitionTicks <= 0) {
               this.startAttack(KrakenBrain.FLINCH, this.getTarget());
            }
            if (hurt && this.grabbedTargetId >= 0) {
               this.grabBreakDamage += Math.max(0.0F, preHealth - this.getHealth());
               if (this.grabBreakDamage >= this.getMaxHealth() * 0.04F) {
                  this.breakGrab();
               }
            }

            return hurt;
         }
      } else {
         return false;
      }
   }

   protected void actuallyHurt(DamageSource source, float amount) {
      float preHealth = this.getHealth();
      super.actuallyHurt(source, amount);
      float halfHealth = this.getMaxHealth() * 0.5F;
      if (!this.isPhaseTwo() && preHealth > halfHealth && this.getHealth() < halfHealth && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         this.setHealth(halfHealth);
      }

   }

   private float damageRangeMultiplier(DamageSource source) {
      double fullRange = AntarchySettings.krakenDamageRange();
      if (!(fullRange <= 0.0D)) {
         Entity distance$t = source.getEntity();
         if (distance$t instanceof LivingEntity) {
            LivingEntity attacker = (LivingEntity)distance$t;
            double distance = this.distanceToHitbox(attacker);
            if (distance <= fullRange) {
               return 1.0F;
            }

            return (float)Mth.clamp(1.0D - (distance - fullRange) / 45.0D, 0.0D, 1.0D);
         }
      }

      return 1.0F;
   }

   private double distanceToHitbox(Entity entity) {
      AABB box = this.getBoundingBox();
      double dx = Math.max(Math.max(box.minX - entity.getX(), 0.0D), entity.getX() - box.maxX);
      double dy = Math.max(Math.max(box.minY - entity.getY(), 0.0D), entity.getY() - (box.maxY + 8.0D));
      double dz = Math.max(Math.max(box.minZ - entity.getZ(), 0.0D), entity.getZ() - box.maxZ);
      return Math.sqrt(dx * dx + dy * dy + dz * dz);
   }

   private void playRangeFeedback(DamageSource source) {
      if (this.tickCount - this.rangeFeedbackTick >= 20) {
         Level attacker$t = this.level();
         if (attacker$t instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)attacker$t;
            this.rangeFeedbackTick = this.tickCount;
            Entity attacker = source.getEntity();
            if (attacker != null) {
               serverLevel.playSound((Player)null, attacker.getX(), attacker.getY(), attacker.getZ(), SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, 0.8F, 0.6F);
            }

            Entity direct = source.getDirectEntity();
            if (direct != null) {
               serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, direct.getX(), direct.getY(), direct.getZ(), 8, 0.3D, 0.3D, 0.3D, 0.05D);
            }

            return;
         }
      }

   }

   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return false;
   }

   protected boolean shouldDespawnInPeaceful() {
      return true;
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
      return 1.5F;
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("AttackCooldown", this.attackCooldown);
      tag.putInt("PhaseTransitionTicks", this.phaseTransitionTicks);
      tag.putInt("PhaseSummonCooldown", this.phaseSummonCooldown);
      tag.putInt("LastAttackState", this.lastAttackState);
      tag.putBoolean("AggroTriggered", this.aggroTriggered);
      tag.putBoolean("PhaseTwo", this.isPhaseTwo());
      tag.putBoolean("SpawnedPhaseMinions", this.spawnedPhaseMinions);
      tag.putInt("LightningStrikeCooldown", this.lightningStrikeCooldown);
      tag.putInt("LightningAmbientCooldown", this.lightningAmbientCooldown);
      if (this.waterAnchor != null) {
         tag.putLong("WaterAnchor", this.waterAnchor.asLong());
      }

      tag.putBoolean("GlimmerEcho", this.isGlimmerEcho());
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.setGlimmerEcho(tag.getBoolean("GlimmerEcho"));
      this.attackCooldown = tag.getInt("AttackCooldown");
      this.actionTicks = 0;
      boolean transitionWasRunning = tag.getInt("PhaseTransitionTicks") > 0;
      this.phaseTransitionTicks = 0;
      this.phaseSummonCooldown = tag.getInt("PhaseSummonCooldown");
      this.lastAttackState = tag.contains("LastAttackState") ? tag.getInt("LastAttackState") : 0;
      this.aggroTriggered = tag.getBoolean("AggroTriggered");
      this.grabbedTargetId = -1;
      this.yawLocked = false;
      this.spawnedPhaseMinions = tag.getBoolean("SpawnedPhaseMinions") || transitionWasRunning;
      this.waterAnchor = tag.contains("WaterAnchor") ? BlockPos.of(tag.getLong("WaterAnchor")) : null;
      this.entityData.set(ROARING, false);
      this.entityData.set(ATTACK_STATE, 0);
      this.entityData.set(PHASE_TWO, tag.getBoolean("PhaseTwo") || transitionWasRunning);
      this.entityData.set(ANIMATION_STATE, 0);
      this.lightningStrikeCooldown = tag.getInt("LightningStrikeCooldown");
      this.lightningAmbientCooldown = tag.getInt("LightningAmbientCooldown");
      this.stormActive = false;
      if (this.isPhaseTwo()) {
         this.applyPhaseTwoBuffs();
      }

   }

   public void startSeenByPlayer(ServerPlayer player) {
      super.startSeenByPlayer(player);
   }

   public void stopSeenByPlayer(ServerPlayer player) {
      super.stopSeenByPlayer(player);
      this.bossEvent.removePlayer(player);
   }

   public void remove(Entity.RemovalReason reason) {
      this.clearKrakenStorm();
      this.markedStrikes.clear();
      super.remove(reason);
      this.bossEvent.removeAllPlayers();
   }

   public boolean isGlimmerEcho() {
      return this.entityData.get(GLIMMER_ECHO);
   }

   public void setGlimmerEcho(boolean glimmerEcho) {
      this.entityData.set(GLIMMER_ECHO, glimmerEcho);
      this.xpReward = glimmerEcho ? 300 : 60;
      this.bossEvent.setName(this.getDisplayName());
   }

   public float glimmerEchoDamageMultiplier() {
      return this.isGlimmerEcho() ? (float)AntarchySettings.glimmerKrakenDamageMultiplier() : 1.0F;
   }

   protected Component getTypeName() {
      return (Component)(this.isGlimmerEcho() ? Component.translatable("entity.antarchy.kraken.glimmer") : super.getTypeName());
   }

   protected ResourceLocation getDefaultLootTable() {
      return this.isGlimmerEcho() ? GLIMMER_LOOT_TABLE : super.getDefaultLootTable();
   }

   private int scaledCooldown(int ticks) {
      return !this.isGlimmerEcho() ? ticks : Math.max(10, (int)Math.round((double)ticks * AntarchySettings.glimmerKrakenCooldownMultiplier()));
   }

   private boolean tickGlimmerAbandonment() {
      if (this.tickCount % 20 != 0) {
         return false;
      } else {
         LivingEntity target = this.getTarget();
         if ((target == null || !target.isAlive()) && !GlimmerEchoes.hasPlayerWithin(this, 80.0D)) {
            this.glimmerAbandonTicks += 20;
            if (this.glimmerAbandonTicks < 600) {
               return false;
            } else {
               GlimmerEchoes.fadeAway(this);
               return true;
            }
         } else {
            this.glimmerAbandonTicks = 0;
            return false;
         }
      }
   }

   private void tickGlimmerRing() {
      if (this.glimmerRingTicks > 0) {
         --this.glimmerRingTicks;
         LivingEntity target = this.getTarget();
         double centerY = target != null ? target.getY() : this.getY() + (double)this.getBbHeight() * 0.3D;
         Vec3 center = new Vec3(this.getX(), centerY, this.getZ());
         Level progress$t = this.level();
         if (progress$t instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)progress$t;
            if (this.glimmerRingTicks % 5 == 0) {
               double progress = 1.0D - (double)this.glimmerRingTicks / 15.0D;
               GlimmerEchoes.ring(serverLevel, center, 2.0D + 20.0D * progress, 40);
            }
         }

         if (this.glimmerRingTicks == 0) {
            this.applyGlimmerRing(center);
         }

      }
   }

   private void applyGlimmerRing(Vec3 center) {
      Level rangeSqr = this.level();
      if (rangeSqr instanceof ServerLevel serverLevel) {
         double var10 = 400.0D;
         AABB ringArea = this.getBoundingBox().inflate(20.0D);
         List<Player> players = serverLevel.getEntitiesOfClass(Player.class, ringArea, (playerx) -> playerx.isAlive() && !playerx.isSpectator() && this.isWithinStrikeBand(playerx, 22.0D) && this.horizontalDistanceToSqr(playerx) <= var10);
         float damage = (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.5F;

         for(Player player : players) {
            if (player.hurt(AntarchyDamageSources.krakenMauling(serverLevel, this), damage)) {
               this.knockAway(player, 1.2D, 0.45D);
            }
         }

         GlimmerEchoes.ring(serverLevel, center, 21.0D, 56);
         this.playSound(SoundEvents.AMETHYST_BLOCK_RESONATE, 2.5F, 0.6F);
      }
   }

   public boolean isRoaring() {
      return this.entityData.get(ROARING);
   }

   public boolean isPhaseTwo() {
      return this.entityData.get(PHASE_TWO);
   }

   public int getAttackState() {
      return this.entityData.get(ATTACK_STATE);
   }

   public int getAnimationState() {
      return this.entityData.get(ANIMATION_STATE);
   }

   private void setRoaring(boolean roaring) {
      this.entityData.set(ROARING, roaring);
   }

   private void setPhaseTwo(boolean phaseTwo) {
      this.entityData.set(PHASE_TWO, phaseTwo);
   }

   private void setAttackState(int attackState) {
      this.entityData.set(ATTACK_STATE, attackState);
   }

   private void setAnimationState(int animationState) {
      if (this.entityData.get(ANIMATION_STATE) != animationState) {
         this.entityData.set(ANIMATION_STATE, animationState);
      }

   }

   private void startAggroRoar() {
      this.aggroTriggered = true;
      this.actionTicks = 60;
      this.lightningStrikeCooldown = Math.min(this.lightningStrikeCooldown, 30);
      this.setRoaring(true);
      this.playSound((SoundEvent)AntarchySoundEvents.KRAKEN_ROAR.get(), 1.8F, 0.78F);
      this.getNavigation().stop();
      this.setDeltaMovement(this.getDeltaMovement().scale(0.2D));
      this.updateAnimationState();
   }

   private void tickRoarState(LivingEntity target) {
      this.getNavigation().stop();
      this.getMoveControl().setWantedPosition(this.getX(), this.getY(), this.getZ(), 0.0D);
      this.getLookControl().setLookAt(target, 25.0F, 20.0F);
      if (--this.actionTicks <= 0) {
         this.actionTicks = 0;
         this.setRoaring(false);
         this.attackCooldown = this.scaledCooldown(18);
      }

   }

   private void startPhaseTransition() {
      this.cancelCurrentAction();
      this.phaseTransitionTicks = 60;
      this.spawnedPhaseMinions = false;
      this.phaseSummonCooldown = 0;
      this.playSound((SoundEvent)AntarchySoundEvents.KRAKEN_ROAR.get(), 2.0F, 0.82F);
      this.getNavigation().stop();
      this.updateAnimationState();
   }

   private void tickPhaseTransition(@Nullable LivingEntity target) {
      this.getNavigation().stop();
      this.getMoveControl().setWantedPosition(this.getX(), this.getY(), this.getZ(), 0.0D);
      if (target != null) {
         this.getLookControl().setLookAt(target, 25.0F, 20.0F);
      }

      if (!this.spawnedPhaseMinions && this.phaseTransitionTicks <= 40) {
         int room = this.minionRoom();
         if (room > 0) {
            this.spawnMinions(Math.min(room, 1 + this.random.nextInt(2)), target);
         }

         this.spawnedPhaseMinions = true;
      }

      if (this.phaseTransitionTicks % 8 == 0) {
         Level var3 = this.level();
         if (var3 instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)var3;
            serverLevel.sendParticles(GlimmerEchoes.particle(this, ParticleTypes.SQUID_INK), this.getX(), this.getY() + 1.0D, this.getZ(), 12, 1.0D, 0.7D, 1.0D, 0.02D);
         }
      }

      if (--this.phaseTransitionTicks <= 0) {
         this.phaseTransitionTicks = 0;
         this.setPhaseTwo(true);
         this.applyPhaseTwoBuffs();
         this.attackCooldown = this.scaledCooldown(25);
         this.playSound((SoundEvent)AntarchySoundEvents.KRAKEN_ROAR.get(), 2.0F, 0.72F);
      }

   }

   private void tickCurrentAttack(LivingEntity target) {
      this.getNavigation().stop();
      this.getLookControl().setLookAt(target, 30.0F, 25.0F);
      switch (this.getAttackState()) {
         case 1:
            this.dampMovement();
            this.tickGrabAttack(target);
            break;
         case 2:
            this.dampMovement();
            this.tickSwingAttack(target, false);
            break;
         case 3:
            this.dampMovement();
            this.tickSwingAttack(target, true);
            break;
         case 4:
            this.dampMovement();
            this.tickSlamAttack();
            break;
         case 5:
            this.tickBreachAttack(target);
            break;
         case KrakenBrain.REEL, KrakenBrain.UNDERTOW, KrakenBrain.STORMRODS, KrakenBrain.MAELSTROM, KrakenBrain.INK, KrakenBrain.UPROOT, KrakenBrain.FLINCH: {
            this.dampMovement();
            int elapsed = this.brain.actionLength(this.getAttackState()) - this.actionTicks;
            this.brain.tickAttack(this.getAttackState(), elapsed, target);
            if (--this.actionTicks <= 0) {
               this.finishAttack(target);
            }
            break;
         }
         default:
            this.finishAttack(target);
      }

   }

   private void dampMovement() {
      this.setDeltaMovement(this.getDeltaMovement().scale(0.8D));
   }

   void startAttack(int attackState, LivingEntity target) {
      this.setAttackState(attackState);
      this.entityData.set(ANIM_SERIAL, this.entityData.get(ANIM_SERIAL) + 1);
      this.actionTicks = this.brain.actionLength(attackState);
      this.grabbedTargetId = -1;
      this.yawLocked = false;
      if (attackState == 1) {
         this.actionTicks = 64;
         this.grabPoint = target.position();
         this.grabCaptured = false;
         this.grabBreakDamage = 0.0F;
         this.playSound((SoundEvent)AntarchySoundEvents.KRAKEN_ATTACK.get(), 1.45F, 0.9F);
      } else if (attackState == 4) {
         this.actionTicks = 40;
         this.playSound((SoundEvent)AntarchySoundEvents.KRAKEN_ATTACK.get(), 1.55F, this.isPhaseTwo() ? 0.78F : 0.84F);
      } else if (attackState != 2 && attackState != 3) {
         if (attackState == 5) {
            this.actionTicks = 40;
            this.lungeBlocked = false;
            this.lungeVelocity = Vec3.ZERO;
            this.lungeHitIds.clear();
            this.playSound((SoundEvent)AntarchySoundEvents.KRAKEN_FLYING_LOOP.get(), 2.5F, 0.7F);
         }
      } else if (attackState == 2 || attackState == 3) {
         this.actionTicks = 40;
         this.playSound((SoundEvent)AntarchySoundEvents.KRAKEN_SPIN.get(), 1.3F, 0.95F);
      }

      if (attackState == 1) this.actionTicks = 64 + KrakenBrain.LAG;
      this.brain.onStart(attackState, target);
      this.updateAnimationState();
   }

   private void tickGrabAttack(LivingEntity target) {
      int elapsed = 64 + KrakenBrain.LAG - this.actionTicks;
      if (elapsed == 8 + KrakenBrain.LAG) {
         this.yawLocked = true;
      }

      if (!this.grabCaptured && this.canBeGrabbed(target) && this.brain.grabReaches(target, elapsed)) {
         this.grabbedTargetId = target.getId();
         this.grabCaptured = true;
         this.grabBreakDamage = 0.0F;
         target.stopRiding();
         this.playSound(SoundEvents.TRIDENT_HIT, 3F, 0.5F);
      }

      if (elapsed == 14 + KrakenBrain.LAG) {
         this.brain.read.resolve();
      }

      LivingEntity grabbedTarget = this.getGrabbedTarget();
      if (grabbedTarget != null) {
         if (!this.canHoldGrabbedTarget(grabbedTarget)) {
            this.releaseGrab(false);
         } else if (elapsed >= 43 + KrakenBrain.LAG) {
            this.releaseGrab(true);
         } else {
            KrakenBrain.hold(grabbedTarget, this.brain.grabAnchor(elapsed));
            if (elapsed > 12 && elapsed % 10 == 0) {
               Level var5 = this.level();
               if (var5 instanceof ServerLevel) {
                  ServerLevel serverLevel = (ServerLevel)var5;
                  grabbedTarget.hurt(AntarchyDamageSources.krakenMauling(serverLevel, this), 4.0F * this.glimmerEchoDamageMultiplier());
               }
            }
         }
      }

      if (--this.actionTicks <= 0) {
         this.finishAttack(target);
      }

   }

   private void sendGrabTelegraph() {
      if (this.grabPoint != null) {
         Level var2 = this.level();
         if (var2 instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)var2;
            this.sendRing(serverLevel, this.grabPoint, 3.0D, GlimmerEchoes.particle(this, ParticleTypes.BUBBLE_POP));
         }
      }

   }

   private void tryCaptureGrab(LivingEntity target) {
      if (this.grabPoint != null && this.canBeGrabbed(target) && this.hasClearStrike(target)) {
         double dx = target.getX() - this.grabPoint.x;
         double dz = target.getZ() - this.grabPoint.z;
         if (!(dx * dx + dz * dz > 9.0D) && !(Math.abs(target.getY() - this.grabPoint.y) > 4.0D)) {
            this.grabbedTargetId = target.getId();
            this.grabCaptured = true;
            this.grabBreakDamage = 0.0F;
            target.stopRiding();
         }
      }
   }

   private boolean canBeGrabbed(LivingEntity target) {
      if (target.isAlive() && target.getBbWidth() <= 2.5F) {
         if (!(target instanceof Player)) {
            return true;
         }

         Player player = (Player)target;
         if (!player.isCreative() && !player.isSpectator()) {
            return true;
         }
      }

      return false;
   }

   private boolean canHoldGrabbedTarget(LivingEntity target) {
      return target.level() == this.level() && this.canBeGrabbed(target);
   }

   private void releaseGrab(boolean throwTarget) {
      LivingEntity grabbedTarget = this.getGrabbedTarget();
      if (throwTarget && grabbedTarget != null && grabbedTarget.isAlive()) {
         this.knockAway(grabbedTarget, 2.0D, 1.8D);
      }

      if (this.grabbedTargetId >= 0) {
         this.grabCooldown = this.scaledCooldown(100);
      }

      this.grabbedTargetId = -1;
   }

   private void breakGrab() {
      this.releaseGrab(false);
      this.brain.broken();
      this.actionTicks = Math.min(this.actionTicks, 15);
      this.playSound((SoundEvent)AntarchySoundEvents.KRAKEN_HURT.get(), 2.0F, 0.7F);
   }

   private void tickSwingAttack(LivingEntity target, boolean swingRight) {
      if (this.actionTicks == 35) {
         this.yawLocked = true;
      }

      int elapsed = 40 - this.actionTicks;
      List<LivingEntity> struck = this.brain.swingHits(swingRight, elapsed);
      if (!struck.isEmpty() && this.level() instanceof ServerLevel serverLevel) {
         Vec3 knockDir = this.bodyRight().scale(swingRight ? -1.0D : 1.0D);
         for (LivingEntity victim : struck) {
            if (victim.hurt(AntarchyDamageSources.krakenMauling(serverLevel, this), (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE))) {
               victim.push(knockDir.x * 1.75D, 0.4D, knockDir.z * 1.75D);
               victim.hurtMarked = true;
            }
            serverLevel.sendParticles(GlimmerEchoes.particle(this, ParticleTypes.SPLASH), victim.getX(), victim.getY() + 1.0D, victim.getZ(), 24, 1.2D, 0.6D, 1.2D, 0.1D);
         }
         this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.2F, 0.5F);
      }
      if (elapsed == KrakenBrain.LAG + 12) {
         this.brain.read.resolve();
         this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.2F, 0.45F);
      }

      if (--this.actionTicks <= 0) {
         this.finishAttack(target);
      }

   }

   private void tickSlamAttack() {
      if (this.actionTicks == 28) {
         this.yawLocked = true;
      }

      int elapsed = 40 - this.actionTicks;
      if (this.level() instanceof ServerLevel serverLevel) {
         for (LivingEntity victim : this.brain.slamHits(elapsed)) {
            if (victim.hurt(AntarchyDamageSources.krakenMauling(serverLevel, this), (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.4F)) {
               this.knockAway(victim, 2.4D, 0.75D);
            }
         }
         if (elapsed == KrakenBrain.LAG + 20) {
            for (Vec3 hand : this.brain.slamHands(elapsed)) {
               serverLevel.sendParticles(GlimmerEchoes.particle(this, ParticleTypes.SPLASH), hand.x, hand.y, hand.z, 50, 2.5D, 0.6D, 2.5D, 0.2D);
               serverLevel.sendParticles(ParticleTypes.EXPLOSION, hand.x, hand.y, hand.z, 2, 1.0D, 0.3D, 1.0D, 0.0D);
            }
            this.playSound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 3.0F, 0.5F);
            this.playSound(SoundEvents.GENERIC_EXPLODE, 2.0F, 0.6F);
            if (this.isGlimmerEcho()) {
               this.glimmerRingTicks = 15;
            }
         }
      }

      if (--this.actionTicks <= 0) {
         this.finishAttack(this.getTarget());
      }

   }

   private void tickBreachAttack(LivingEntity target) {
      int elapsed = 40 - this.actionTicks;
      if (elapsed == 14) {
         this.commitBreach(target);
      }

      boolean active = elapsed >= 14 && elapsed < 26 && !this.lungeBlocked;
      if (active) {
         if (elapsed > 14 && this.horizontalCollision) {
            this.lungeBlocked = true;
            this.setDeltaMovement(Vec3.ZERO);
            this.playSound((SoundEvent)AntarchySoundEvents.KRAKEN_HURT.get(), 2.0F, 0.6F);
            Level var5 = this.level();
            if (var5 instanceof ServerLevel) {
               ServerLevel serverLevel = (ServerLevel)var5;
               serverLevel.sendParticles(GlimmerEchoes.particle(this, ParticleTypes.SPLASH), this.getX(), this.getY() + 1.0D, this.getZ(), 40, 3.0D, 1.0D, 3.0D, 0.12D);
            }
         } else {
            this.setDeltaMovement(this.lungeVelocity);
            this.sweepBreachHits();
         }
      } else {
         this.setDeltaMovement(this.getDeltaMovement().scale(0.75D));
      }

      if (--this.actionTicks <= 0) {
         this.finishAttack(target);
      }

   }

   private void commitBreach(LivingEntity target) {
      Vec3 flat = new Vec3(target.getX() - this.getX(), 0.0D, target.getZ() - this.getZ());
      if (flat.lengthSqr() < 1.0E-4D) {
         flat = this.bodyForward();
      }

      Vec3 direction = flat.normalize();
      double travel = this.edgeDistance(target) + 6.0D;
      double speed = Math.min(2.2D, travel / 12.0D);
      double verticalSpeed = Mth.clamp((this.combatHeight(target.getX(), target.getZ(), target) - this.getY()) / 12.0D, -0.3D, 0.3D);
      this.lungeVelocity = new Vec3(direction.x * speed, verticalSpeed, direction.z * speed);
      this.yawLocked = true;
      this.playSound((SoundEvent)AntarchySoundEvents.KRAKEN_ROAR.get(), 2.0F, 0.9F);
   }

   private void sweepBreachHits() {
      Level sweep = this.level();
      if (sweep instanceof ServerLevel serverLevel) {
         AABB var6 = this.getBoundingBox().expandTowards(this.lungeVelocity).inflate(1.5D, 1.0D, 1.5D);
         float damage = (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.2F;

         for(LivingEntity victim : serverLevel.getEntitiesOfClass(LivingEntity.class, var6, this::isStrikeCandidate)) {
            if (this.lungeHitIds.add(victim.getId()) && victim.hurt(AntarchyDamageSources.krakenMauling(serverLevel, this), damage)) {
               victim.push(this.lungeVelocity.x * 1.2D, 0.6D, this.lungeVelocity.z * 1.2D);
               victim.hurtMarked = true;
            }
         }

      }
   }

   private void cancelCurrentAction() {
      this.releaseGrab(false);
      this.setAttackState(0);
      this.setRoaring(false);
      this.actionTicks = 0;
      this.yawLocked = false;
      this.chainedSwing = false;
   }

   private void finishAttack(@Nullable LivingEntity target) {
      int finished = this.getAttackState();
      this.releaseGrab(false);
      this.yawLocked = false;
      this.actionTicks = 0;
      this.lastAttackState = finished;
      this.brain.cancel();
      this.chainedSwing = false;
      this.setAttackState(0);
      int cooldown = this.isPhaseTwo() ? 4 : 9;
      if (finished == 1 && !this.grabCaptured) {
         cooldown += 20;
      }

      if (finished == 5) {
         cooldown = 14 + (this.lungeBlocked ? 40 : 0);
         this.lungeCooldown = this.scaledCooldown(140);
         this.kiteTicks = 0;
      }

      this.attackCooldown = this.scaledCooldown(cooldown);
      this.updateAnimationState();
   }

   private void tickPursuitMovement(LivingEntity target) {
      this.patrolTarget = null;
      if (!this.orbitInitialized) {
         this.orbitInitialized = true;
         this.orbitAngle = (float)Mth.atan2(this.getZ() - target.getZ(), this.getX() - target.getX());
         this.orbitRate = 0.0F;
         this.strafeRetargetTicks = 100 + this.random.nextInt(100);
      }

      if (this.strafeRetargetTicks-- <= 0) {
         this.strafeRetargetTicks = 100 + this.random.nextInt(100);
         if (this.random.nextFloat() < 0.4F) {
            this.orbitDirection *= -1.0F;
         }
      }

      float wantedRate = this.orbitDirection * (this.isPhaseTwo() ? 0.042F : 0.03F);
      if (this.brain.intent() == com.groid.cinematics.added.antarchy.brain.Mind.Intent.REPOSITION) {
         // round to where the target is not looking, fast
         Vec3 blind = this.brain.read.blindSide(12.0D);
         float wantAngle = (float)Mth.atan2(blind.z - target.getZ(), blind.x - target.getX());
         float diff = Mth.wrapDegrees((wantAngle - this.orbitAngle) * Mth.RAD_TO_DEG) * Mth.DEG_TO_RAD;
         wantedRate = Mth.clamp(diff * 0.08F, -0.075F, 0.075F);
      }
      this.orbitRate += Mth.clamp(wantedRate - this.orbitRate, -0.004F, 0.004F);
      this.orbitAngle += this.orbitRate;
      if (this.edgeDistance(target) > 16.0D && this.getSensing().hasLineOfSight(target)) {
         ++this.kiteTicks;
      } else {
         this.kiteTicks = Math.max(0, this.kiteTicks - 2);
      }

      Vec3 destination;
      if (this.stuckLiftTicks > 0) {
         --this.stuckLiftTicks;
         destination = this.position().add(0.0D, 6.0D, 0.0D);
         this.combatDestination = null;
      } else {
         destination = this.resolveCombatDestination(target);
         this.trackMovementProgress(destination, target);
      }

      // GROID: it does not drift after a target that gets away: past 14 blocks it surges (up to 2.6x), so thrown or fleeing prey is back in its arms' reach in a second or two
      double surge = 1.0D + Mth.clamp((this.edgeDistance(target) - 14.0D) / 10.0D, 0.0D, 1.6D);
      this.getMoveControl().setWantedPosition(destination.x, destination.y, destination.z, (this.isPhaseTwo() ? 1.2D : 1.1D) * surge);
   }

   private void tickPatrolMovement() {
      if (this.stuckLiftTicks > 0) {
         --this.stuckLiftTicks;
         Vec3 lift = this.position().add(0.0D, 6.0D, 0.0D);
         this.getMoveControl().setWantedPosition(lift.x, lift.y, lift.z, 0.45D);
      } else {
         if (this.patrolRetargetTicks-- <= 0 || this.patrolTarget == null || this.position().distanceToSqr(this.patrolTarget) < 16.0D) {
            this.patrolRetargetTicks = 120 + this.random.nextInt(80);
            if (this.patrolSearchRetryTicks > 0) {
               --this.patrolSearchRetryTicks;
               this.patrolTarget = this.position();
            } else {
               this.patrolTarget = this.findPatrolTarget();
            }
         }

         if (this.patrolTarget != null) {
            Vec3 destination = this.patrolTarget;
            this.trackMovementProgress(destination, (LivingEntity)null);
            this.getMoveControl().setWantedPosition(destination.x, destination.y, destination.z, 0.45D);
         }

      }
   }

   private void trackMovementProgress(Vec3 destination, @Nullable LivingEntity target) {
      if (++this.progressCheckTicks >= 40) {
         this.progressCheckTicks = 0;
         double distanceSqr = this.position().distanceToSqr(destination);
         boolean sameGoal = this.progressDestination != null && this.progressDestination.distanceToSqr(destination) < 100.0D;
         boolean madeProgress = !sameGoal || Math.sqrt(this.progressDistanceSqr) - Math.sqrt(distanceSqr) >= 1.0D;
         this.progressDestination = destination;
         this.progressDistanceSqr = distanceSqr;
         if (!madeProgress && !(distanceSqr <= 36.0D)) {
            ++this.stuckChecks;
            this.stuckLiftTicks = 40;
            this.progressDestination = null;
            this.orbitDirection *= -1.0F;
            this.patrolTarget = null;
            if (this.stuckChecks >= 6) {
               this.stuckChecks = 0;
               if (target != null && !this.getSensing().hasLineOfSight(target)) {
                  this.setTarget((LivingEntity)null);
               }
            }

         } else {
            this.stuckChecks = Math.max(0, this.stuckChecks - 1);
         }
      }
   }

   private void resetCombatState() {
      this.cancelCurrentAction();
      this.aggroTriggered = false;
      this.spawnedPhaseMinions = this.isPhaseTwo();
      this.kiteTicks = 0;
      this.markedStrikes.clear();
      this.clearKrakenStorm();
   }

   private double edgeDistance(Entity entity) {
      return Math.max(0.0D, Math.sqrt(this.horizontalDistanceToSqr(entity)) - (double)this.getBbWidth() * 0.5D);
   }

   private boolean isWithinStrikeBand(Entity entity, double above) {
      double relativeY = entity.getY() - this.getY();
      return relativeY >= -4.0D && relativeY <= above;
   }

   boolean isStrikeCandidate(LivingEntity entity) {
      if (entity != this && entity.isAlive() && !(entity instanceof MissileSquidEntity) && !(entity instanceof OctopusBombEntity)) {
         if (!(entity instanceof Player)) {
            return entity == this.getTarget();
         } else {
            Player player = (Player)entity;
            return !player.isCreative() && !player.isSpectator();
         }
      } else {
         return false;
      }
   }

   private boolean hasClearStrike(LivingEntity entity) {
      Vec3 to = entity.getEyePosition();
      Vec3 flat = new Vec3(to.x - this.getX(), 0.0D, to.z - this.getZ());
      if (flat.lengthSqr() < 1.0E-4D) {
         return true;
      } else {
         Vec3 direction = flat.normalize();
         double halfWidth = (double)this.getBbWidth() * 0.5D;
         double fromY = Mth.clamp(to.y, this.getY() + 1.0D, this.getY() + (double)this.getBbHeight() - 1.0D);
         Vec3 from = new Vec3(this.getX() + direction.x * halfWidth, fromY, this.getZ() + direction.z * halfWidth);
         return this.level().clip(new ClipContext(from, to, Block.COLLIDER, Fluid.NONE, this)).getType() == Type.MISS;
      }
   }

   private Vec3 bodyForward() {
      float yaw = this.yBodyRot * ((float)Math.PI / 180F);
      return new Vec3((double)(-Mth.sin(yaw)), 0.0D, (double)Mth.cos(yaw));
   }

   private Vec3 bodyRight() {
      float yaw = this.yBodyRot * ((float)Math.PI / 180F);
      return new Vec3((double)(-Mth.cos(yaw)), 0.0D, (double)(-Mth.sin(yaw)));
   }

   private int chooseNextAttack(LivingEntity target) {
      double edge = this.edgeDistance(target);
      if (this.lungeCooldown <= 0 && this.kiteTicks >= 60 && edge >= 14.0D && edge <= 30.0D) {
         if (this.isBreachLaneClear(target)) {
            return 5;
         }

         this.lungeCooldown = 40;
      }

      if (this.isWithinStrikeBand(target, 30.0D) && this.hasClearStrike(target)) {
         boolean canGrab = edge <= 9.0D && this.grabCooldown <= 0 && this.canBeGrabbed(target);
         boolean canSwing = edge <= 11.0D;
         boolean canSlam = Math.sqrt(this.horizontalDistanceToSqr(target)) <= 16.0D && this.isWithinStrikeBand(target, 22.0D);
         int grabWeight = canGrab ? (this.lastAttackState == 1 ? 1 : 4) : 0;
         int swingWeight = canSwing ? (this.isSwingAttack(this.lastAttackState) ? 1 : 5) : 0;
         int slamWeight = canSlam ? (this.lastAttackState == 4 ? 1 : 3) : 0;
         int total = grabWeight + swingWeight + slamWeight;
         if (total == 0) {
            return 0;
         } else {
            int roll = this.random.nextInt(total);
            if (roll < grabWeight) {
               return 1;
            } else {
               roll -= grabWeight;
               return roll < slamWeight ? 4 : this.resolveSwingDirection(target);
            }
         }
      } else {
         return 0;
      }
   }

   private boolean isBreachLaneClear(LivingEntity target) {
      Vec3 flat = new Vec3(target.getX() - this.getX(), 0.0D, target.getZ() - this.getZ());
      if (flat.lengthSqr() < 1.0E-4D) {
         return false;
      } else {
         Vec3 direction = flat.normalize();
         double travel = Math.min(this.edgeDistance(target) + 6.0D, 26.400000000000002D);

         for(int sample = 1; sample <= 4; ++sample) {
            Vec3 point = this.position().add(direction.scale(travel * (double)sample / 4.0D));
            if (!this.isBodyClearAt(point.x, point.y, point.z)) {
               return false;
            }
         }

         return true;
      }
   }

   private boolean isSwingAttack(int attackState) {
      return attackState == 2 || attackState == 3;
   }

   private int resolveSwingDirection(LivingEntity target) {
      Vec3 toTarget = new Vec3(target.getX() - this.getX(), 0.0D, target.getZ() - this.getZ());
      if (toTarget.lengthSqr() < 1.0E-4D) {
         return this.random.nextBoolean() ? 3 : 2;
      } else {
         double side = this.bodyRight().dot(toTarget.normalize());
         if (Math.abs(side) < 0.2D) {
            return this.random.nextBoolean() ? 3 : 2;
         } else {
            return side > 0.0D ? 3 : 2;
         }
      }
   }

   private void performSwing(boolean swingRight) {
      Level forward = this.level();
      if (forward instanceof ServerLevel serverLevel) {
         Vec3 var15 = this.bodyForward();
         Vec3 right = this.bodyRight();
         double sideSign = swingRight ? 1.0D : -1.0D;
         float damage = (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE);
         Vec3 knockDir = right.scale(-sideSign);
         AABB area = this.getBoundingBox().inflate(11.0D, 4.0D, 11.0D);

         for(LivingEntity victim : serverLevel.getEntitiesOfClass(LivingEntity.class, area, this::isStrikeCandidate)) {
            if (!(this.edgeDistance(victim) > 11.0D) && this.isWithinStrikeBand(victim, 30.0D)) {
               Vec3 toVictim = new Vec3(victim.getX() - this.getX(), 0.0D, victim.getZ() - this.getZ());
               if (toVictim.lengthSqr() > 1.0E-4D) {
                  Vec3 normal = toVictim.normalize();
                  if (right.dot(normal) * sideSign < -0.1D || var15.dot(normal) < -0.35D) {
                     continue;
                  }
               }

               if (this.hasClearStrike(victim) && victim.hurt(AntarchyDamageSources.krakenMauling(serverLevel, this), damage)) {
                  victim.push(knockDir.x * 1.75D, 0.4D, knockDir.z * 1.75D);
                  victim.hurtMarked = true;
               }
            }
         }

         double originDistance = (double)this.getBbWidth() * 0.5D + 5.5D;
         Vec3 origin = this.position().add(right.scale(sideSign * originDistance));
         double originY = this.getTarget() != null ? this.getTarget().getY() : this.getY() + 0.8D;
         serverLevel.sendParticles(GlimmerEchoes.particle(this, ParticleTypes.SPLASH), origin.x, originY, origin.z, 24, 2.4D, 0.4D, 2.4D, 0.08D);
         this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.2F, 0.5F);
      }
   }

   private void performSlam() {
      Level area = this.level();
      if (area instanceof ServerLevel serverLevel) {
         AABB var9 = this.getBoundingBox().inflate(16.0D, 4.0D, 16.0D);
         float damage = (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.4F;
         double radiusSqr = 256.0D;

         for(LivingEntity victim : serverLevel.getEntitiesOfClass(LivingEntity.class, var9, this::isStrikeCandidate)) {
            if (!(this.horizontalDistanceToSqr(victim) > radiusSqr) && this.isWithinStrikeBand(victim, 22.0D) && this.hasClearStrike(victim) && victim.hurt(AntarchyDamageSources.krakenMauling(serverLevel, this), damage)) {
               this.knockAway(victim, 3.2D, 0.75D);
            }
         }

         LivingEntity target = this.getTarget();
         double effectY = target != null ? target.getY() : this.getY() + 0.8D;
         serverLevel.sendParticles(GlimmerEchoes.particle(this, ParticleTypes.SPLASH), this.getX(), effectY, this.getZ(), 40, 6.0D, 0.8D, 6.0D, 0.12D);
         serverLevel.sendParticles(GlimmerEchoes.particle(this, ParticleTypes.BUBBLE), this.getX(), effectY, this.getZ(), 30, 5.0D, 0.6D, 5.0D, 0.05D);
         this.playSound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 3.0F, 0.5F);
         if (this.isGlimmerEcho()) {
            this.glimmerRingTicks = 15;
         }

      }
   }

   private void sendRing(ServerLevel serverLevel, Vec3 center, double radius, ParticleOptions particle) {
      for(int point = 0; point < 8; ++point) {
         double angle = (double)((float)point * ((float)Math.PI * 2F)) / 8.0D;
         serverLevel.sendParticles(particle, center.x + Math.cos(angle) * radius, center.y + 0.2D, center.z + Math.sin(angle) * radius, 1, 0.0D, 0.0D, 0.0D, 0.0D);
      }

   }

   private void holdGrabbedTarget(LivingEntity target) {
      Vec3 anchor = this.getGrabAnchorWorldPos();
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
            ServerPlayer serverPlayer = (ServerPlayer)target;
            serverPlayer.connection.teleport(anchor.x, anchor.y, anchor.z, target.getYRot(), target.getXRot());
         } else {
            target.moveTo(anchor.x, anchor.y, anchor.z, target.getYRot(), target.getXRot());
         }
      }

      target.hurtMarked = true;
   }

   private Vec3 getGrabAnchorWorldPos() {
      Vec3 localAnchor = this.getGrabAnchorOffset();
      Vec3 rotatedAnchor = this.localToWorldOffset(localAnchor);
      return this.position().add(rotatedAnchor);
   }

   private Vec3 getGrabAnchorOffset() {
      if (this.getAttackState() != 1) {
         return new Vec3((double)this.getBbWidth() * 0.65D, (double)this.getBbHeight() * 0.28D, 0.0D);
      } else {
         double progress = Mth.clamp((double)(64 - this.actionTicks) / 43.0D, 0.0D, 1.0D);
         double forward = Mth.lerp(progress, (double)this.getBbWidth() * 0.45D, GRAB_ANCHOR_LOCAL.z);
         double vertical = Mth.lerp(progress, (double)this.getBbHeight() * 0.18D, GRAB_ANCHOR_LOCAL.y);
         double lateral = Mth.lerp(progress, (double)this.getBbWidth() * 0.18D, GRAB_ANCHOR_LOCAL.x);
         return new Vec3(lateral, vertical, forward);
      }
   }

   private Vec3 localToWorldOffset(Vec3 localOffset) {
      float bodyYawRadians = this.yBodyRot * ((float)Math.PI / 180F);
      double cos = Math.cos((double)bodyYawRadians);
      double sin = Math.sin((double)bodyYawRadians);
      double worldX = localOffset.x * cos - localOffset.z * sin;
      double worldZ = localOffset.z * cos + localOffset.x * sin;
      return new Vec3(worldX, localOffset.y, worldZ);
   }

   private void knockAway(LivingEntity target, double horizontalStrength, double verticalStrength) {
      Vec3 direction = target.position().subtract(this.position());
      Vec3 horizontal = new Vec3(direction.x, 0.0D, direction.z);
      if (horizontal.lengthSqr() < 1.0E-4D) {
         horizontal = this.getViewVector(1.0F).multiply(1.0D, 0.0D, 1.0D);
      }

      if (horizontal.lengthSqr() < 1.0E-4D) {
         horizontal = new Vec3(1.0D, 0.0D, 0.0D);
      }

      horizontal = horizontal.normalize().scale(horizontalStrength);
      target.push(horizontal.x, verticalStrength, horizontal.z);
      target.hurtMarked = true;
   }

   private @Nullable LivingEntity getGrabbedTarget() {
      if (this.grabbedTargetId < 0) {
         return null;
      } else {
         Entity entity = this.level().getEntity(this.grabbedTargetId);
         LivingEntity var10000;
         if (entity instanceof LivingEntity) {
            LivingEntity livingEntity = (LivingEntity)entity;
            var10000 = livingEntity;
         } else {
            var10000 = null;
         }

         return var10000;
      }
   }

   private void tickPhaseTwoPressure(LivingEntity target) {
      if (this.isPhaseTwo() && this.phaseSummonCooldown <= 0) {
         int room = this.minionRoom();
         if (room <= 0) {
            this.phaseSummonCooldown = this.scaledCooldown(40);
         } else {
            int extraMinions = this.isGlimmerEcho() ? 1 : 0;
            this.spawnMinions(Math.min(room, 1 + this.random.nextInt(2) + extraMinions), target);
            this.phaseSummonCooldown = this.scaledCooldown(90 + this.random.nextInt(50));
         }
      }
   }

   private int minionRoom() {
      int minionCap = this.isGlimmerEcho() ? 16 : 12;
      return minionCap - this.countOwnedMinions();
   }

   private int countOwnedMinions() {
      AABB range = this.getBoundingBox().inflate(64.0D);
      UUID owner = this.getUUID();
      return this.level().getEntitiesOfClass(OctopusBombEntity.class, range, (bomb) -> bomb.isAlive() && bomb.isOwnedByKraken(owner)).size() + this.level().getEntitiesOfClass(MissileSquidEntity.class, range, (squid) -> squid.isAlive() && squid.isOwnedByKraken(owner)).size();
   }

   private void spawnMinions(int desiredCount, @Nullable LivingEntity currentTarget) {
      Level spawned = this.level();
      if (spawned instanceof ServerLevel serverLevel) {
         int var9 = 0;

         for(int attempt = 0; attempt < desiredCount * 4 && var9 < desiredCount; ++attempt) {
            Vec3 spawnPos = this.findBombSpawnPos(currentTarget);
            boolean spawnBomb = this.random.nextBoolean();
            if (spawnBomb) {
               OctopusBombEntity bomb = (OctopusBombEntity)((EntityType)AntarchyObjects.OCTOPUS_BOMB.get()).create(serverLevel);
               if (bomb == null) {
                  continue;
               }

               bomb.moveTo(spawnPos.x, spawnPos.y, spawnPos.z, this.getYRot(), 0.0F);
               GlimmerEchoes.markSummon(this, bomb);
               bomb.setKrakenOwner(this.getUUID());
               bomb.applyConfiguredStats();
               serverLevel.addFreshEntity(bomb);
               bomb.launchAsProjectile(this, this.createBombLaunchVelocity(spawnPos, currentTarget));
               serverLevel.sendParticles(GlimmerEchoes.particle(this, ParticleTypes.BUBBLE), bomb.getX(), bomb.getY() + 0.4D, bomb.getZ(), 14, 0.3D, 0.25D, 0.3D, 0.03D);
            } else {
               MissileSquidEntity squid = (MissileSquidEntity)((EntityType)AntarchyObjects.MISSILE_SQUID.get()).create(serverLevel);
               if (squid == null) {
                  continue;
               }

               squid.moveTo(spawnPos.x, spawnPos.y, spawnPos.z, this.getYRot(), 0.0F);
               GlimmerEchoes.markSummon(this, squid);
               squid.setKrakenOwner(this.getUUID());
               squid.setSpawnedByKraken(true);
               squid.setCanFly(true);
               serverLevel.addFreshEntity(squid);
               serverLevel.sendParticles(GlimmerEchoes.particle(this, ParticleTypes.BUBBLE), squid.getX(), squid.getY() + 0.4D, squid.getZ(), 14, 0.3D, 0.25D, 0.3D, 0.03D);
            }

            ++var9;
         }

         if (var9 > 0) {
            this.playSound((SoundEvent)AntarchySoundEvents.KRAKEN_ROAR.get(), 1.8F, this.isPhaseTwo() ? 0.74F : 0.82F);
         }

      }
   }

   private Vec3 findBombSpawnPos(@Nullable LivingEntity currentTarget) {
      Vec3 anchor = currentTarget != null ? currentTarget.position() : this.position();

      for(int attempt = 0; attempt < 18; ++attempt) {
         double angle = this.random.nextDouble() * (double)((float)Math.PI * 2F);
         double radius = 7.0D + this.random.nextDouble() * 8.0D;
         double height = 4.0D + this.random.nextDouble() * (this.isPhaseTwo() ? 6.0D : 4.0D);
         BlockPos candidate = BlockPos.containing(anchor.x + Math.cos(angle) * radius, anchor.y + height, anchor.z + Math.sin(angle) * radius);
         if (this.isOpenFlightSpace(candidate)) {
            return Vec3.atCenterOf(candidate);
         }
      }

      return this.position().add(0.0D, (double)this.getBbHeight() * 0.6D, 0.0D);
   }

   private Vec3 createBombLaunchVelocity(Vec3 spawnPos, @Nullable LivingEntity currentTarget) {
      Vec3 aimPoint = currentTarget != null ? currentTarget.getEyePosition() : this.position().add(this.getViewVector(1.0F).scale(10.0D));
      Vec3 direction = aimPoint.subtract(spawnPos);
      if (direction.lengthSqr() < 1.0E-4D) {
         direction = this.getViewVector(1.0F);
      }

      Vec3 spread = new Vec3((this.random.nextDouble() - 0.5D) * 0.18D, (this.random.nextDouble() - 0.5D) * 0.12D, (this.random.nextDouble() - 0.5D) * 0.18D);
      return direction.normalize().scale(this.isPhaseTwo() ? 1.45D : 1.2D).add(spread);
   }

   private boolean isOpenFlightSpace(BlockPos candidate) {
      return (this.level().isEmptyBlock(candidate) || this.level().getFluidState(candidate).is(FluidTags.WATER)) && (this.level().isEmptyBlock(candidate.above()) || this.level().getFluidState(candidate.above()).is(FluidTags.WATER));
   }

   private Vec3 findPatrolTarget() {
      if (this.waterAnchor != null && this.anchorDistanceSqr(this) > 1024.0D) {
         double x = (double)this.waterAnchor.getX() + 0.5D;
         double z = (double)this.waterAnchor.getZ() + 0.5D;
         return new Vec3(x, this.restingHeight(x, z), z);
      } else {
         BlockPos origin = this.blockPosition();
         Vec3 landFallback = null;

         for(int attempt = 0; attempt < 12; ++attempt) {
            double x = (double)(origin.getX() + this.random.nextInt(57) - 28) + 0.5D;
            double z = (double)(origin.getZ() + this.random.nextInt(57) - 28) + 0.5D;
            if (this.level().hasChunkAt(BlockPos.containing(x, this.getY(), z))) {
               double y = this.restingHeight(x, z);
               if (this.isBodyClearAt(x, y, z)) {
                  if (this.isWaterColumn(x, z)) {
                     return new Vec3(x, y, z);
                  }

                  if (landFallback == null) {
                     landFallback = new Vec3(x, y, z);
                  }
               }
            }
         }

         if (landFallback != null) {
            return landFallback;
         } else {
            this.patrolSearchRetryTicks = 10;
            return this.position();
         }
      }
   }

   private void tickWaterAnchor() {
      if (this.waterAnchor == null) {
         this.waterAnchor = this.blockPosition();
      }

      if (this.tickCount % 40 == 0) {
         if (this.isWaterColumn(this.getX(), this.getZ())) {
            this.waterAnchor = this.blockPosition();
         } else {
            for(int radius : WATER_SAMPLE_RADII) {
               for(int direction = 0; direction < 8; ++direction) {
                  double angle = (double)((float)direction * ((float)Math.PI * 2F)) / 8.0D;
                  double x = this.getX() + Math.cos(angle) * (double)radius;
                  double z = this.getZ() + Math.sin(angle) * (double)radius;
                  if (this.isWaterColumn(x, z)) {
                     this.waterAnchor = BlockPos.containing(x, this.getY(), z);
                     return;
                  }
               }
            }

         }
      }
   }

   private boolean isWaterColumn(double x, double z) {
      BlockPos column = BlockPos.containing(x, this.getY(), z);
      if (!this.level().hasChunkAt(column)) {
         return false;
      } else {
         int surface = this.level().getHeight(Types.WORLD_SURFACE, column.getX(), column.getZ());
         return this.level().getFluidState(new BlockPos(column.getX(), surface - 1, column.getZ())).is(FluidTags.WATER);
      }
   }

   private double groundHeight(double x, double z) {
      BlockPos column = BlockPos.containing(x, this.getY(), z);
      if (!this.level().hasChunkAt(column)) {
         return this.getY();
      } else {
         return this.isWaterColumn(x, z) ? (double)this.level().getHeight(Types.OCEAN_FLOOR, column.getX(), column.getZ()) + 1.0D : (double)this.level().getHeight(Types.MOTION_BLOCKING_NO_LEAVES, column.getX(), column.getZ()) + 1.0D;
      }
   }

   private double restingHeight(double x, double z) {
      double ground = this.groundHeight(x, z);
      if (!this.isWaterColumn(x, z)) {
         return ground;
      } else {
         BlockPos column = BlockPos.containing(x, this.getY(), z);
         double surface = (double)this.level().getHeight(Types.WORLD_SURFACE, column.getX(), column.getZ());
         return Math.max(ground, surface - 18.0D);
      }
   }

   private double combatHeight(double x, double z, LivingEntity target) {
      double ground = this.groundHeight(x, z);
      double y = Mth.clamp(this.restingHeight(x, z), target.getY() - 30.0D + 4.0D, target.getY() + 2.0D);
      return Math.max(ground, y);
   }

   private boolean isBodyClearAt(double x, double y, double z) {
      AABB box = this.getDimensions(this.getPose()).makeBoundingBox(x, y, z);
      BlockPos min = BlockPos.containing(box.minX, box.minY, box.minZ);
      BlockPos max = BlockPos.containing(box.maxX, box.maxY, box.maxZ);
      if (!this.level().hasChunksAt(min, max)) {
         return false;
      } else {
         return !this.level().getBlockCollisions(this, box).iterator().hasNext();
      }
   }

   private Vec3 resolveCombatDestination(LivingEntity target) {
      if (--this.destinationRefreshTicks > 0 && this.combatDestination != null) {
         return this.combatDestination;
      } else {
         this.destinationRefreshTicks = 3;
         double radius = this.brain.intent() == com.groid.cinematics.added.antarchy.brain.Mind.Intent.REPOSITION ? 15.0D : (this.isPhaseTwo() ? 9.5D : 12.0D);
         double x = target.getX() + Math.cos((double)this.orbitAngle) * radius;
         double z = target.getZ() + Math.sin((double)this.orbitAngle) * radius;
         if (!this.isWaterColumn(x, z) && this.waterAnchor != null) {
            double anchorBearing = Mth.atan2((double)this.waterAnchor.getZ() + 0.5D - target.getZ(), (double)this.waterAnchor.getX() + 0.5D - target.getX());
            double difference = Mth.wrapDegrees((anchorBearing - (double)this.orbitAngle) * (double)(180F / (float)Math.PI)) * (double)((float)Math.PI / 180F);
            this.orbitAngle += (float)Mth.clamp(difference, -0.06D, 0.06D);
         }

         double bob = Math.sin((double)this.tickCount * 0.05D) * 0.8D;
         double y = this.combatHeight(x, z, target) + bob;

         for(double raise = 0.0D; raise <= 16.0D; raise += 4.0D) {
            if (this.isBodyClearAt(x, y + raise, z)) {
               this.combatDestination = new Vec3(x, y + raise, z);
               return this.combatDestination;
            }
         }

         if (this.combatDestination == null) {
            this.combatDestination = this.position();
         }

         return this.combatDestination;
      }
   }

   private void tickLightning(@Nullable LivingEntity target) {
      Level ambientBolts$t = this.level();
      if (ambientBolts$t instanceof ServerLevel serverLevel) {
         if (this.stormActive && --this.lightningAmbientCooldown <= 0) {
            this.lightningAmbientCooldown = this.scaledCooldown(this.isPhaseTwo() ? 35 + this.random.nextInt(35) : 80 + this.random.nextInt(80));
            int ambientBolts = this.isPhaseTwo() ? 4 : 2;

            for(int i = 0; i < ambientBolts; ++i) {
               Vec3 strikePos = this.getRandomStormStrikePos(serverLevel);
               if (serverLevel.hasChunkAt(BlockPos.containing(strikePos))) {
                  this.spawnVisualLightning(serverLevel, strikePos);
               }
            }
         }

         this.tickMarkedStrikes(serverLevel);
         if (target != null) {
            if (--this.lightningStrikeCooldown <= 0) {
               if (serverLevel.canSeeSky(target.blockPosition().above())) {
                  this.lightningStrikeCooldown = this.scaledCooldown(this.isPhaseTwo() ? 40 + this.random.nextInt(30) : 60 + this.random.nextInt(80));
                  this.markStrikes(serverLevel, target);
               } else {
                  this.lightningStrikeCooldown = 20;
               }
            }
         } else {
            this.lightningStrikeCooldown = Math.max(this.lightningStrikeCooldown, this.scaledCooldown(this.isPhaseTwo() ? 30 : 60));
         }

      }
   }

   private void markStrikes(ServerLevel serverLevel, LivingEntity target) {
      int telegraph = this.isPhaseTwo() ? 20 : 25;
      this.addMarkedStrike(serverLevel, target.getX(), target.getZ(), telegraph);
      if (this.isPhaseTwo()) {
         Vec3 lead = target.getDeltaMovement().multiply((double)telegraph, 0.0D, (double)telegraph);
         this.addMarkedStrike(serverLevel, target.getX() + lead.x, target.getZ() + lead.z, telegraph);
         double angle = this.random.nextDouble() * (double)((float)Math.PI * 2F);
         double distance = 6.0D + this.random.nextDouble() * 4.0D;
         this.addMarkedStrike(serverLevel, target.getX() + Math.cos(angle) * distance, target.getZ() + Math.sin(angle) * distance, telegraph);
         this.playSound(SoundEvents.RESPAWN_ANCHOR_CHARGE, 2.0F, 1.2F);
      }
   }

   private void addMarkedStrike(ServerLevel serverLevel, double x, double z, int telegraph) {
      BlockPos column = BlockPos.containing(x, this.getY(), z);
      if (this.markedStrikes.size() < 6 && serverLevel.hasChunkAt(column)) {
         int y = serverLevel.getHeight(Types.MOTION_BLOCKING, column.getX(), column.getZ());
         Vec3 position = new Vec3(x, (double)y, z);
         this.markedStrikes.add(new KrakenEntity.MarkedStrike(position, telegraph));
         serverLevel.playSound((Player)null, x, (double)y, z, SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.HOSTILE, 1.5F, 1.6F);
      }
   }

   private void tickMarkedStrikes(ServerLevel serverLevel) {
      Iterator<KrakenEntity.MarkedStrike> strikes = this.markedStrikes.iterator();

      while(strikes.hasNext()) {
         KrakenEntity.MarkedStrike strike = (KrakenEntity.MarkedStrike)strikes.next();
         if (strike.ticks % 5 == 0) {
            if (this.isGlimmerEcho()) {
               GlimmerEchoes.ring(serverLevel, strike.position, 3.0D, 16);
            } else {
               this.sendRing(serverLevel, strike.position, 3.0D, ParticleTypes.ELECTRIC_SPARK);
            }
         }

         if (--strike.ticks <= 0) {
            this.resolveMarkedStrike(serverLevel, strike.position);
            strikes.remove();
         }
      }

   }

   private void resolveMarkedStrike(ServerLevel serverLevel, Vec3 position) {
      this.spawnVisualLightning(serverLevel, position);
      AABB column = new AABB(position.x - 3.0D, position.y - 2.0D, position.z - 3.0D, position.x + 3.0D, position.y + 64.0D, position.z + 3.0D);
      double radiusSqr = 9.0D;
      float damage = (this.isPhaseTwo() ? 12.0F : AntarchySettings.krakenLightningDamagePhaseOne()) * this.glimmerEchoDamageMultiplier();

      for(LivingEntity victim : serverLevel.getEntitiesOfClass(LivingEntity.class, column, this::isStrikeCandidate)) {
         double dx = victim.getX() - position.x;
         double dz = victim.getZ() - position.z;
         if (dx * dx + dz * dz <= radiusSqr && serverLevel.canSeeSky(victim.blockPosition().above())) {
            victim.hurt(AntarchyDamageSources.krakenLightning(serverLevel, this), damage);
         }
      }

   }

   private void tickStormOwnership(LivingEntity target) {
      if (target instanceof Player && (!this.stormActive || this.tickCount % 100 == 0)) {
         this.setKrakenStormActive(true);
      }

   }

   private void setKrakenStormActive(boolean active) {
      Level holders$t = this.level();
      if (holders$t instanceof ServerLevel serverLevel) {
         if (active) {
            this.stormActive = true;
            ((Set)STORM_HOLDERS.computeIfAbsent(serverLevel, (level) -> new HashSet())).add(this.getUUID());
            serverLevel.setWeatherParameters(0, 300, true, true);
         } else {
            if (this.stormActive) {
               this.stormActive = false;
               Set<UUID> holders = (Set)STORM_HOLDERS.get(serverLevel);
               if (holders != null) {
                  holders.remove(this.getUUID());
                  holders.removeIf((holder) -> serverLevel.getEntity(holder) == null);
                  if (holders.isEmpty()) {
                     STORM_HOLDERS.remove(serverLevel);
                  }
               }
            }

         }
      }
   }

   private void clearKrakenStorm() {
      this.setKrakenStormActive(false);
   }

   private void updateBossBarPlayers() {
      if (this.tickCount % 20 == 0) {
         Level bossBarRange = this.level();
         if (bossBarRange instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)bossBarRange;
            double var9 = this.getBossBarRange();
            AABB bossBarArea = this.getBoundingBox().inflate(var9, 192.0D, var9);
            ArrayList<ServerPlayer> nearbyPlayers = new ArrayList<>();

            for(ServerPlayer player : serverLevel.players()) {
               boolean inRange = bossBarArea.intersects(player.getBoundingBox()) && this.isWithinBossBarRange(player);
               if (player.isAlive() && !player.isSpectator() && (inRange || player == this.getTarget())) {
                  nearbyPlayers.add(player);
               }
            }

            for(ServerPlayer player : List.copyOf(this.bossEvent.getPlayers())) {
               if (!nearbyPlayers.contains(player)) {
                  this.bossEvent.removePlayer(player);
               }
            }

            for(ServerPlayer player : nearbyPlayers) {
               if (!this.bossEvent.getPlayers().contains(player)) {
                  this.bossEvent.addPlayer(player);
               }
            }

         }
      }
   }

   private double getBossBarRange() {
      return Math.max(40.0D, AntarchySettings.krakenBossBarRange());
   }

   private boolean isWithinBossBarRange(Entity entity) {
      double bossBarRange = this.getBossBarRange();
      return this.horizontalDistanceToSqr(entity) <= bossBarRange * bossBarRange;
   }

   private double horizontalDistanceToSqr(Entity entity) {
      double dx = this.getX() - entity.getX();
      double dz = this.getZ() - entity.getZ();
      return dx * dx + dz * dz;
   }

   private void applyPhaseTwoBuffs() {
      AttributeInstance movementSpeed = this.getAttribute(Attributes.MOVEMENT_SPEED);
      if (movementSpeed != null && movementSpeed.getModifier(PHASE_TWO_SPEED_ID) == null) {
         movementSpeed.addPermanentModifier(PHASE_TWO_SPEED);
      }

      AttributeInstance flyingSpeed = this.getAttribute(Attributes.FLYING_SPEED);
      if (flyingSpeed != null && flyingSpeed.getModifier(PHASE_TWO_FLYING_SPEED_ID) == null) {
         flyingSpeed.addPermanentModifier(PHASE_TWO_FLYING_SPEED);
      }

      AttributeInstance attackDamage = this.getAttribute(Attributes.ATTACK_DAMAGE);
      if (attackDamage != null && attackDamage.getModifier(PHASE_TWO_DAMAGE_ID) == null) {
         attackDamage.addPermanentModifier(this.isGlimmerEcho() ? new AttributeModifier(PHASE_TWO_DAMAGE_ID, "kraken_phase_two_damage", 4.0D * (double)this.glimmerEchoDamageMultiplier(), Operation.ADDITION) : PHASE_TWO_DAMAGE);
      }

   }

   private Vec3 getRandomStormStrikePos(ServerLevel serverLevel) {
      double lx = this.getX() + (this.random.nextDouble() - 0.5D) * 56.0D;
      double lz = this.getZ() + (this.random.nextDouble() - 0.5D) * 56.0D;
      int ly = serverLevel.getHeight(Types.MOTION_BLOCKING, Mth.floor(lx), Mth.floor(lz));
      return new Vec3(lx, (double)ly, lz);
   }

   private void spawnVisualLightning(ServerLevel serverLevel, Vec3 strikePos) {
      if (this.isGlimmerEcho()) {
         this.spawnGlimmerStrike(serverLevel, strikePos);
      } else {
         LightningBolt bolt = (LightningBolt)EntityType.LIGHTNING_BOLT.create(serverLevel);
         if (bolt != null) {
            bolt.moveTo(strikePos.x, strikePos.y, strikePos.z);
            bolt.setVisualOnly(true);
            serverLevel.addFreshEntity(bolt);
         }
      }
   }

   private void spawnGlimmerStrike(ServerLevel serverLevel, Vec3 strikePos) {
      GlimmerEchoes.column(serverLevel, strikePos, 20.0D, 60);
      GlimmerEchoes.burst(serverLevel, strikePos.add(0.0D, 20.0D, 0.0D), 1.5D, 20);
      GlimmerEchoes.burst(serverLevel, strikePos.add(0.0D, 0.5D, 0.0D), 1.2D, 36);
      serverLevel.playSound((Player)null, strikePos.x, strikePos.y, strikePos.z, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 4.0F, 1.3F + this.random.nextFloat() * 0.2F);
      serverLevel.playSound((Player)null, strikePos.x, strikePos.y, strikePos.z, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 1.5F, 0.7F);
   }

   private void tickClientParticles() {
      if ((this.isRoaring() || this.getAnimationState() == 1 || this.getAttackState() != 0) && this.tickCount % 3 == 0) {
         this.level().addParticle(GlimmerEchoes.particle(this, ParticleTypes.BUBBLE), this.getX() + (this.random.nextDouble() - 0.5D) * (double)this.getBbWidth(), this.getY() + 0.8D + this.random.nextDouble() * 0.6D, this.getZ() + (this.random.nextDouble() - 0.5D) * (double)this.getBbWidth(), 0.0D, 0.02D, 0.0D);
      }

   }

   private void updateBodyRotation(@Nullable LivingEntity target) {
      float yaw = this.getYRot();
      float aim = this.brain.aimYaw();
      if (!this.yawLocked && this.getAttackState() != 0 && !Float.isNaN(aim)) {
         yaw = Mth.approachDegrees(yaw, aim, 9.0F);
      } else if (!this.yawLocked) {
         if (target != null) {
            double dx = target.getX() - this.getX();
            double dz = target.getZ() - this.getZ();
            if (dx * dx + dz * dz > 1.0E-4D) {
               float targetYaw = (float)(Mth.atan2(dz, dx) * (180D / Math.PI)) - 90.0F;
               yaw = Mth.approachDegrees(yaw, targetYaw, 6.0F);
            }
         } else {
            Vec3 velocity = this.getDeltaMovement();
            if (velocity.horizontalDistanceSqr() > 0.001D) {
               float targetYaw = (float)(Mth.atan2(velocity.z, velocity.x) * (180D / Math.PI)) - 90.0F;
               yaw = Mth.approachDegrees(yaw, targetYaw, 3.0F);
            }
         }
      }

      this.setYRot(yaw);
      this.yBodyRot = yaw;
      this.yHeadRot = yaw;
      Vec3 velocity = this.getDeltaMovement();
      float targetPitch = 0.0F;
      if (velocity.lengthSqr() > 0.001D) {
         targetPitch = Mth.clamp((float)(-(Mth.atan2(velocity.y, velocity.horizontalDistance()) * (180D / Math.PI))), -15.0F, 15.0F);
      }

      this.setXRot(Mth.approachDegrees(this.getXRot(), targetPitch, 2.0F));
   }

   public void die(DamageSource damageSource) {
      if (!this.level().isClientSide) {
         this.brain.clear();
         this.setAnimationState(6);
         this.actionTicks = 0;
         this.attackCooldown = 0;
         this.phaseTransitionTicks = 0;
         this.yawLocked = false;
         this.grabbedTargetId = -1;
         this.setAttackState(0);
         this.setRoaring(false);
         this.setTarget((LivingEntity)null);
         this.markedStrikes.clear();
         this.clearKrakenStorm();
         this.setDeltaMovement(Vec3.ZERO);
         this.getNavigation().stop();
      }

      super.die(damageSource);
   }

   protected void tickDeath() {
      ++this.deathTime;
      if (this.deathTime == 1) {
         this.setAnimationState(6);
      }

      if (this.deathTime >= 60) {
         this.remove(RemovalReason.KILLED);
      }

   }

   private void updateAnimationState() {
      if (this.isDeadOrDying()) {
         this.setAnimationState(6);
      } else if (this.isRoaring()) {
         this.setAnimationState(1);
      } else if (this.phaseTransitionTicks > 0) {
         this.setAnimationState(1);
      } else {
         switch (this.getAttackState()) {
            case 1:
               this.setAnimationState(2);
               return;
            case 2:
               this.setAnimationState(3);
               return;
            case 3:
               this.setAnimationState(4);
               return;
            case 4:
               this.setAnimationState(5);
               return;
            case 5:
               this.setAnimationState(12);
               return;
            case 0:
               this.setAnimationState(0);
               return;
            default:
               this.setAnimationState(this.brain.animFor(this.getAttackState()));
         }
      }
   }

   // ---- GROID: for KrakenBrain and the dev tools (docs/ANTARCHY_OVERHAUL.md)

   @Override
   public java.util.Set<String> moveNames() {
      return this.brain.moveNames();
   }

   @Override
   public boolean forceMove(String name) {
      return this.brain.force(name);
   }

   void cancelForForce() {
      this.cancelCurrentAction();
      this.attackCooldown = 0;
   }

   int actionTicksLeft() {
      return this.actionTicks;
   }

   int kiteTicks() {
      return this.kiteTicks;
   }

   boolean breachLaneClear() {
      return this.getTarget() != null && this.lungeCooldown <= 0 && this.isBreachLaneClear(this.getTarget());
   }

   boolean clearStrike(@Nullable LivingEntity target) {
      return target != null && this.hasClearStrike(target);
   }

   boolean canGrab(LivingEntity target) {
      return this.canBeGrabbed(target);
   }

   void knockAwayPublic(LivingEntity target, double horizontal, double vertical) {
      this.knockAway(target, horizontal, vertical);
   }

   void boltAt(ServerLevel level, Vec3 at) {
      this.spawnVisualLightning(level, at);
   }

   public float reelAim() {
      return this.entityData.get(REEL_AIM);
   }

   void setReelAim(float aim) {
      this.entityData.set(REEL_AIM, aim);
   }

   private static final class MarkedStrike {
      private final Vec3 position;
      private int ticks;

      private MarkedStrike(Vec3 position, int ticks) {
         this.position = position;
         this.ticks = ticks;
      }
   }
}
