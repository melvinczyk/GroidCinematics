package com.groid.cinematics.added.antarchy.entity.royal;

import com.groid.cinematics.added.antarchy.AntarchyPort;
import com.groid.cinematics.added.antarchy.config.AntarchySettings;
import com.groid.cinematics.added.antarchy.AntarchyObjects;
import com.groid.cinematics.added.antarchy.boss.EntityLinkedServerBossEvent;
import com.groid.cinematics.added.antarchy.entity.royal.attack.RoyalAttackLane;
import com.groid.cinematics.added.antarchy.entity.royal.attack.RoyalAttackScheduler;
import com.groid.cinematics.added.antarchy.entity.royal.beam.RoyalBeamElement;
import com.groid.cinematics.added.antarchy.glimmerecho.GlimmerEcho;
import com.groid.cinematics.added.antarchy.glimmerecho.GlimmerEchoes;
import com.groid.cinematics.added.antarchy.worldgen.thoraxis.ThoraxisUndersideManager;
import com.groid.cinematics.added.antarchy.lib.beam.BeamController;
import com.groid.cinematics.added.antarchy.lib.beam.BeamOwner;
import com.groid.cinematics.added.antarchy.lib.beam.BeamSettings;
import com.groid.cinematics.added.antarchy.lib.beam.BeamTerrainMode;
import com.groid.cinematics.added.antarchy.lib.gravity.GravityApi;
import com.groid.cinematics.added.antarchy.lib.gravity.GravityDirection;
import com.groid.cinematics.added.antarchy.lib.gravity.GravityRotationUtil;
import com.groid.cinematics.added.antarchy.lib.multipart.MultipartEntityOwner;
import com.groid.cinematics.added.antarchy.lib.multipart.MultipartLayout;
import com.groid.cinematics.added.antarchy.lib.multipart.MultipartPartDefinition;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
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
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.BossEvent.BossBarOverlay;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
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
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.material.Fluid;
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

public abstract class RoyalBossEntity extends Monster implements GeoEntity, MultipartEntityOwner, BeamOwner, GlimmerEcho, com.groid.cinematics.added.antarchy.brain.AntBrain.Host {
   public static final float MODEL_RENDER_SCALE = 2.0F;
   public static final float GAMEPLAY_WIDTH = 28.0F;
   public static final float GAMEPLAY_HEIGHT = 15.0F;
   private static final float PHASE_TWO_THRESHOLD = 0.7F;
   private static final float PHASE_THREE_THRESHOLD = 0.35F;
   private static final int BITE_DURATION_TICKS = 16;
   private static final int BITE_HIT_TICK = 12;
   private static final int HEAD_ATTACK_ANIMATION_TICKS = 25;
   private static final int DEATH_TICKS = 60;
   private static final double CRUSH_RADIUS = 3.5D;
   private static final int CRUSH_MAX_BLOCKS = 24;
   private static final double CRUSH_MAX_RESISTANCE = 60.0D;
   private static final float CRUSH_DROP_CHANCE = 0.1F;
   private static final int RECOVERY_AFTER_BEAM_TICKS = 30;
   private static final ResourceLocation MULTIPLAYER_DAMAGE_ID = AntarchyPort.id("royal_multiplayer_damage");
   private static final UUID MULTIPLAYER_DAMAGE_UUID = UUID.nameUUIDFromBytes(MULTIPLAYER_DAMAGE_ID.toString().getBytes());
   private static final int OBSTRUCTION_CLEAR_INTERVAL_TICKS = 5;
   private static final int RIVAL_OBSTRUCTION_CLEAR_INTERVAL_TICKS = 10;
   private static final int BODY_CRUSH_INTERVAL_TICKS = 10;
   private static final int RIVAL_BODY_CRUSH_INTERVAL_TICKS = 20;
   private static final double OBSTRUCTION_CLEAR_RADIUS = 3.5D;
   private static final int OBSTRUCTION_CLEAR_MAX_BLOCKS = 24;
   private static final double OBSTRUCTION_CLEAR_MAX_RESISTANCE = 60.0D;
   private static final float OBSTRUCTION_CLEAR_DROP_CHANCE = 0.1F;
   private static final double BEAM_MUZZLE_FORWARD = 27.375D;
   private static final double BEAM_MUZZLE_CENTER_Y = 11.5D;
   private static final double BEAM_MUZZLE_SIDE_Y = 10.25D;
   private static final double BEAM_MUZZLE_LATERAL = 2.625D;
   private static final int HEAVY_BLOCK_CHECK_INTERVAL_TICKS = 4;
   private static final String WING_BUFFET_ID = "royal_wing_buffet";
   private static final int WING_BUFFET_WINDUP_TICKS = 16;
   private static final double WING_BUFFET_EXTRA_RADIUS = 5.0D;
   private static final double WING_BUFFET_BELOW = 14.0D;
   private static final double WING_BUFFET_ABOVE = 6.0D;
   private static final double WING_BUFFET_DAMAGE_SCALE = 0.85D;
   private static final double WING_BUFFET_PUSH = 2.6D;
   private static final double WING_BUFFET_LIFT = 0.75D;
   private static final String EXCAVATION_ID = "royal_excavation";
   private static final int EXCAVATION_TRIGGER_TICKS = 100;
   private static final int EXCAVATION_WINDUP_TICKS = 24;
   private static final int EXCAVATION_COOLDOWN_TICKS = 200;
   private static final double EXCAVATION_RANGE = 72.0D;
   private static final double EXCAVATION_RADIUS = 2.5D;
   private static final double EXCAVATION_DEPTH = 10.0D;
   private static final int EXCAVATION_MAX_BLOCKS = 20;
   private static final double EXCAVATION_CONCEALED_DAMAGE = 5.0D;
   private static final int STUCK_SAMPLE_TICKS = 40;
   private static final double STUCK_MIN_PROGRESS_SQR = 1.0D;
   private static final double STUCK_MIN_WANTED_DISTANCE_SQR = 36.0D;
   private static final int STUCK_TAKEOFF_STRIKES = 2;
   private static final int STUCK_TELEPORT_STRIKES = 4;
   private static final int STUCK_TELEPORT_COOLDOWN_TICKS = 600;
   private static final int STUCK_TELEPORT_ATTEMPTS = 16;
   private static final double RETALIATION_TARGET_RANGE = 384.0D;
   private static final int RETALIATION_HOLD_TICKS = 600;
   private static final double REPRISAL_TRIGGER_DISTANCE = 96.0D;
   private static final int REPRISAL_RECENT_HIT_TICKS = 200;
   private static final int REPRISAL_PRESSURE_TICKS = 60;
   private static final int REPRISAL_TELEGRAPH_TICKS = 40;
   private static final int REPRISAL_COOLDOWN_TICKS = 300;
   private static final int REPRISAL_RETRY_TICKS = 40;
   private static final int LANDING_FOR_COMBAT_TIMEOUT_TICKS = 120;
   private static final int GROUND_SCAN_DEPTH = 48;
   private static final int GROUND_SCAN_RISE = 24;
   private static final double MAX_BEAM_PITCH = Math.toRadians(55.0D);
   private static final int ELEVATED_TARGET_HEIGHT = 10;
   private static final float FACING_TURN_RATE = 6.0F;
   private static final int BASE_XP_REWARD = 500;
   private static final int GLIMMER_XP_REWARD = 2500;
   private static final double GLIMMER_ABANDON_RANGE = 80.0D;
   private static final int GLIMMER_ABANDON_TICKS = 600;
   private static final int GLIMMER_MIN_COOLDOWN_TICKS = 10;
   private static final String GLIMMER_HEALTH_APPLIED_KEY = "GlimmerHealthApplied";
   protected static final double FLYING_MIN_HOVER = 2.5D;
   protected static final double FLYING_PREFERRED_HOVER = 6.0D;
   protected static final double FLYING_MAX_HOVER_ABOVE_GROUND = 24.0D;
   private static final EntityDataAccessor<Boolean>[] BEAM_ACTIVE = new EntityDataAccessor[]{SynchedEntityData.defineId(RoyalBossEntity.class, EntityDataSerializers.BOOLEAN), SynchedEntityData.defineId(RoyalBossEntity.class, EntityDataSerializers.BOOLEAN), SynchedEntityData.defineId(RoyalBossEntity.class, EntityDataSerializers.BOOLEAN)};
   private static final EntityDataAccessor<Boolean> ACCELERATED = SynchedEntityData.defineId(RoyalBossEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> ROYAL_FLYING = SynchedEntityData.defineId(RoyalBossEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> GLIMMER_ECHO = SynchedEntityData.defineId(RoyalBossEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Integer>[] BEAM_ELEMENT = new EntityDataAccessor[]{SynchedEntityData.defineId(RoyalBossEntity.class, EntityDataSerializers.INT), SynchedEntityData.defineId(RoyalBossEntity.class, EntityDataSerializers.INT), SynchedEntityData.defineId(RoyalBossEntity.class, EntityDataSerializers.INT)};
   private static final EntityDataAccessor<Float>[] BEAM_END_X = new EntityDataAccessor[]{SynchedEntityData.defineId(RoyalBossEntity.class, EntityDataSerializers.FLOAT), SynchedEntityData.defineId(RoyalBossEntity.class, EntityDataSerializers.FLOAT), SynchedEntityData.defineId(RoyalBossEntity.class, EntityDataSerializers.FLOAT)};
   private static final EntityDataAccessor<Float>[] BEAM_END_Y = new EntityDataAccessor[]{SynchedEntityData.defineId(RoyalBossEntity.class, EntityDataSerializers.FLOAT), SynchedEntityData.defineId(RoyalBossEntity.class, EntityDataSerializers.FLOAT), SynchedEntityData.defineId(RoyalBossEntity.class, EntityDataSerializers.FLOAT)};
   private static final EntityDataAccessor<Float>[] BEAM_END_Z = new EntityDataAccessor[]{SynchedEntityData.defineId(RoyalBossEntity.class, EntityDataSerializers.FLOAT), SynchedEntityData.defineId(RoyalBossEntity.class, EntityDataSerializers.FLOAT), SynchedEntityData.defineId(RoyalBossEntity.class, EntityDataSerializers.FLOAT)};
   private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");
   private static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop("walk");
   private static final RawAnimation FLY_ANIM = RawAnimation.begin().thenLoop("fly");
   private static final RawAnimation DEATH_ANIM = RawAnimation.begin().thenPlayAndHold("death");
   private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
   protected final BeamController[] beamControllers = new BeamController[3];
   protected final RoyalAttackScheduler attackScheduler = new RoyalAttackScheduler();
   private final ServerBossEvent bossEvent;
   private final RoyalHead[] heads = new RoyalHead[]{new RoyalHead(RoyalHead.Slot.LEFT), new RoyalHead(RoyalHead.Slot.CENTER), new RoyalHead(RoyalHead.Slot.RIGHT)};
   private final int[] beamLoopSoundTicks = new int[3];
   private int beamVolleyLimit;
   private int nextBeamHeadIndex;
   @Nullable
   private RoyalBossEntity.@Nullable Phase beamVolleyPhase;
   private final MoveControl groundMoveControl;
   private final FlyingMoveControl flyingMoveControl;
   private final PathNavigation groundNavigation;
   private final PathNavigation flyingNavigation;
   private int locomotionDecisionTicks = 80;
   private boolean landingForCombat;
   private @Nullable Vec3 aerialCombatAnchor;
   private int aerialCombatAnchorTicks;
   private int recoveryWindowTicks;
   @Nullable
   private RoyalBossEntity.@Nullable Phase trackedPhase;
   private int phaseTransitionTicks;
   private int phaseTransitionDuration;
   private boolean multiplayerScalingInitialized;
   private final Set<UUID> encounterParticipants = new HashSet();
   private double royalDamageMultiplier = 1.0D;
   private int landingForCombatTicks;
   private int royalDeadZoneTicks;
   private int royalConcealedTicks;
   private int royalElevatedTargetTicks;
   private int royalLastMoveRequestTick = Integer.MIN_VALUE;
   private @Nullable Vec3 royalStuckSamplePosition;
   private int royalStuckSampleTicks;
   private int royalStuckStrikes;
   private int royalTeleportCooldownTicks;
   private int royalReprisalPressureTicks;
   private int royalReprisalTelegraphTicks;
   private @Nullable UUID retaliationAttackerId;
   private long retaliationHitTime;
   private boolean retaliationHitWasDistant;
   private int glimmerAbandonTicks;
   private boolean glimmerHealthApplied;
   private boolean royalInWallCached;
   private @Nullable Entity[] multipartParts;
   protected static final int ROYAL_UNSEEN_MEMORY_TICKS = 400;
   private final Map<TagKey<Fluid>, RoyalBossEntity.CachedFluidCheck> cachedFluidChecks = new HashMap(2);

   protected RoyalBossEntity(EntityType<? extends RoyalBossEntity> entityType, Level level) {
      super(entityType, level);

      for(int i = 0; i < this.beamControllers.length; ++i) {
         this.beamControllers[i] = new BeamController(this);
      }

      this.xpReward = 500;
      this.groundMoveControl = new RoyalBossEntity.RoyalGroundMoveControl(this);
      this.flyingMoveControl = new RoyalBossEntity.RoyalFlyingMoveControl(this, 20);
      this.groundNavigation = new GroundPathNavigation(this, level);
      FlyingPathNavigation flyingNavigation = new FlyingPathNavigation(this, level);
      flyingNavigation.setCanFloat(true);
      this.flyingNavigation = flyingNavigation;
      if (this.isFlyingBoss()) {
         this.moveControl = this.flyingMoveControl;
         this.navigation = this.flyingNavigation;
      } else {
         this.moveControl = this.groundMoveControl;
         this.navigation = this.groundNavigation;
      }

      this.bossEvent = new EntityLinkedServerBossEvent(this, Component.translatable(entityType.getDescriptionId()), this.bossBarColor(), BossBarOverlay.PROGRESS);
   }

   protected abstract BossEvent.BossBarColor bossBarColor();

   protected abstract double glimmerHealthMultiplier();

   protected abstract double glimmerDamageMultiplier();

   protected abstract double glimmerCooldownMultiplier();

   protected abstract SoundEvent royalIdleSound();

   protected abstract SoundEvent royalHurtSound();

   protected abstract SoundEvent royalDeathSound();

   protected @Nullable SoundEvent royalFlyLoopSound() {
      return null;
   }

   protected abstract SoundEvent royalBiteSound();

   protected abstract SoundEvent royalBeamShootSound();

   protected abstract SoundEvent royalBeamStartSound();

   protected abstract SoundEvent royalBeamLoopSound();

   protected abstract SoundEvent royalBeamEndSound();

   protected abstract BeamSettings royalBeamSettings();

   protected abstract BeamTerrainMode royalBeamTerrainMode();

   protected RoyalBeamElement royalBeamElement(@Nullable RoyalHead head) {
      return RoyalBeamElement.GENERIC;
   }

   protected SoundEvent royalBeamStartSound(RoyalHead head) {
      return this.royalBeamStartSound();
   }

   protected float royalBeamStartSoundVolume(RoyalHead head) {
      return (float)AntarchySettings.royalBossSoundVolume();
   }

   protected void tickRoyalBeamEffects(RoyalHead head, Vec3 start, Vec3 end) {
   }

   protected BeamTerrainMode royalBeamTerrainMode(@Nullable RoyalHead head) {
      return this.royalBeamTerrainMode();
   }

   public static AttributeSupplier.Builder createBaseAttributes(double health, double attackDamage) {
      return createBaseAttributes(health, attackDamage, AntarchySettings.royalBossArmor());
   }

   protected static AttributeSupplier.Builder createBaseAttributes(double health, double attackDamage, double armor) {
      return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, health).add(Attributes.ATTACK_DAMAGE, attackDamage).add(Attributes.ARMOR, armor).add(Attributes.FOLLOW_RANGE, AntarchySettings.royalBossFollowRange()).add(Attributes.MOVEMENT_SPEED, AntarchySettings.royalBossMovementSpeed()).add(Attributes.FLYING_SPEED, AntarchySettings.royalBossMovementSpeed()).add(Attributes.KNOCKBACK_RESISTANCE, AntarchySettings.royalBossKnockbackResistance());
   }

   protected abstract String geoName();

   protected abstract boolean isFlyingBoss();

   protected double groundCombatBias() {
      return 0.35D;
   }

   protected boolean managesOwnCombatLocomotion() {
      return false;
   }

   protected boolean shouldClearObstruction() {
      return true;
   }

   protected double biteApproachSpeed() {
      return 1.3D;
   }

   protected boolean blocksRoyalAttacksForMovement() {
      return false;
   }

   protected boolean blocksRoyalBeamScheduling() {
      return false;
   }

   protected int royalPhaseTransitionDuration(RoyalBossEntity.Phase nextPhase) {
      return 50;
   }

   protected void onRoyalPhaseTransitionStarted(RoyalBossEntity.Phase previousPhase, RoyalBossEntity.Phase nextPhase) {
   }

   protected void tickRoyalPhaseTransition(RoyalBossEntity.Phase nextPhase, int elapsedTicks, int remainingTicks) {
   }

   protected void onRoyalPhaseTransitionCompleted(RoyalBossEntity.Phase nextPhase) {
   }

   protected int maxConcurrentHeadAttacks(RoyalBossEntity.Phase phase) {
      return phase.maxConcurrentHeadAttacks();
   }

   protected int biteCooldownTicks(RoyalBossEntity.Phase phase) {
      return Math.max(10, Mth.floor((float)AntarchySettings.royalBossBiteCooldownTicks() * phase.cooldownScale()));
   }

   protected double biteDamageMultiplier() {
      return AntarchySettings.royalBossBiteDamageMultiplier();
   }

   public String geoNameForRender() {
      return this.geoName();
   }

   public MultipartLayout anthology$getMultipartLayout() {
      return RoyalBossMultipartLayout.INSTANCE;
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
      this.anthology$discardMultipartParts();
      this.groid$forgeParts = null;
   }

   public @Nullable Entity[] anthology$getMultipartParts() {
      return this.multipartParts;
   }

   public void anthology$setMultipartParts(@Nullable Entity[] parts) {
      this.multipartParts = parts;
   }

   protected PathNavigation createNavigation(Level level) {
      if (this.isFlyingBoss()) {
         FlyingPathNavigation navigation = new FlyingPathNavigation(this, level);
         navigation.setCanOpenDoors(false);
         navigation.setCanFloat(true);
         return navigation;
      } else {
         return super.createNavigation(level);
      }
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 48.0F));
      this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
      this.registerRoyalTargetGoals();
   }

   protected void registerRoyalTargetGoals() {
      this.targetSelector.addGoal(1, (new RoyalBossEntity.RoyalRetaliationTargetGoal()).setUnseenMemoryTicks(400));
      this.targetSelector.addGoal(2, (new NearestAttackableTargetGoal<>(this, Player.class, true)).setUnseenMemoryTicks(400));
   }

   public boolean canAttack(LivingEntity target) {
      return target.level() == this.level() && super.canAttack(target);
   }

   protected boolean allowsRoyalTeleport() {
      return true;
   }

   protected boolean isRoyalTeleportDestinationValid(double x, double z) {
      return true;
   }

   protected boolean acceptsRetaliationFrom(LivingEntity attacker) {
      return true;
   }

   private long ticksSinceRetaliationHit(LivingEntity target) {
      return target.getUUID().equals(this.retaliationAttackerId) ? this.level().getGameTime() - this.retaliationHitTime : Long.MAX_VALUE;
   }

   protected boolean canRoyalReprisalTeleport(LivingEntity target) {
      return this.allowsRoyalTeleport() && !this.blocksRoyalAttacksForMovement();
   }

   protected void onRoyalReprisalTeleport() {
   }

   private void tickRoyalDistantReprisal(LivingEntity target) {
      Level distantAttacker$t = this.level();
      if (distantAttacker$t instanceof ServerLevel level) {
         boolean distantAttacker = target instanceof Player && this.retaliationHitWasDistant && target.distanceToSqr(this) > 9216.0D && this.ticksSinceRetaliationHit(target) <= 200L;
         if (this.royalReprisalTelegraphTicks <= 0) {
            this.royalReprisalPressureTicks = distantAttacker ? this.royalReprisalPressureTicks + 1 : 0;
            if (this.royalReprisalPressureTicks >= 60 && this.royalTeleportCooldownTicks <= 0 && this.canRoyalReprisalTeleport(target)) {
               this.royalReprisalPressureTicks = 0;
               this.royalReprisalTelegraphTicks = 40;
               level.playSound((Player)null, target.getX(), target.getY(), target.getZ(), this.royalBeamStartSound(), SoundSource.HOSTILE, 2.0F, 0.6F);
               level.playSound((Player)null, this.getX(), this.getY(), this.getZ(), this.royalBeamStartSound(), SoundSource.HOSTILE, 3.0F, 0.6F);
            }

         } else {
            if (this.royalReprisalTelegraphTicks % 4 == 0) {
               double radius = 2.0D + (double)this.royalReprisalTelegraphTicks * 0.1D;
               double angle = (double)this.royalReprisalTelegraphTicks * 0.8D;
               level.sendParticles(this.royalParticle(ParticleTypes.REVERSE_PORTAL), target.getX() + Math.cos(angle) * radius, target.getY() + 1.0D, target.getZ() + Math.sin(angle) * radius, 12, 0.2D, 0.8D, 0.2D, 0.02D);
               level.sendParticles(this.royalParticle(ParticleTypes.REVERSE_PORTAL), target.getX() - Math.cos(angle) * radius, target.getY() + 1.0D, target.getZ() - Math.sin(angle) * radius, 12, 0.2D, 0.8D, 0.2D, 0.02D);
               this.sendRoyalRelocationBurst(level);
            }

            if (--this.royalReprisalTelegraphTicks <= 0) {
               if (distantAttacker) {
                  if (!this.isFiringRoyalBeam() && this.canRoyalReprisalTeleport(target)) {
                     if (this.tryRoyalRecoveryTeleport(target)) {
                        this.onRoyalReprisalTeleport();
                        this.royalTeleportCooldownTicks = 300;
                     } else {
                        this.royalTeleportCooldownTicks = Math.max(this.royalTeleportCooldownTicks, 40);
                     }

                  } else {
                     this.royalTeleportCooldownTicks = Math.max(this.royalTeleportCooldownTicks, 40);
                  }
               }
            }
         }
      }
   }

   protected SoundEvent royalWingBuffetSound() {
      return this.royalBiteSound();
   }

   protected int royalWingBuffetCooldownTicks(RoyalBossEntity.Phase phase) {
      byte var10000;
      switch (phase) {
         case ONE:
            var10000 = 110;
            break;
         case TWO:
            var10000 = 90;
            break;
         case THREE:
            var10000 = 70;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      return var10000;
   }

   protected int royalDeadZoneTriggerTicks(RoyalBossEntity.Phase phase) {
      byte var10000;
      switch (phase) {
         case ONE:
            var10000 = 40;
            break;
         case TWO:
            var10000 = 32;
            break;
         case THREE:
            var10000 = 24;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      return var10000;
   }

   protected boolean royalShouldFaceTarget(LivingEntity target) {
      return true;
   }

   protected void onRoyalStuck(LivingEntity target) {
   }

   protected final int royalElevatedTargetTicks() {
      return this.royalElevatedTargetTicks;
   }

   public boolean canDamageWithRoyalAttack(LivingEntity target) {
      return target != this && !(target instanceof RoyalBossEntity) && target.getType() != this.getType() && !this.isAlliedTo(target);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(ACCELERATED, false);
      this.entityData.define(ROYAL_FLYING, true);
      this.entityData.define(GLIMMER_ECHO, false);

      for(int i = 0; i < 3; ++i) {
         this.entityData.define(BEAM_ACTIVE[i], false);
         this.entityData.define(BEAM_ELEMENT[i], RoyalBeamElement.GENERIC.ordinal());
         this.entityData.define(BEAM_END_X[i], 0.0F);
         this.entityData.define(BEAM_END_Y[i], 0.0F);
         this.entityData.define(BEAM_END_Z[i], 0.0F);
      }

   }

   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return false;
   }

   public void checkDespawn() {
   }

   public boolean isGlimmerEcho() {
      return this.entityData.get(GLIMMER_ECHO);
   }

   public void setGlimmerEcho(boolean glimmerEcho) {
      this.entityData.set(GLIMMER_ECHO, glimmerEcho);
      this.xpReward = glimmerEcho ? 2500 : 500;
      this.bossEvent.setName((Component)(glimmerEcho ? this.getDisplayName() : Component.translatable(this.getType().getDescriptionId())));
      this.bossEvent.setColor(glimmerEcho ? BossBarColor.BLUE : this.bossBarColor());
   }

   public float glimmerEchoDamageMultiplier() {
      return this.isGlimmerEcho() ? (float)Math.max(0.0D, this.glimmerDamageMultiplier()) : 1.0F;
   }

   protected Component getTypeName() {
      return (Component)(this.isGlimmerEcho() ? Component.translatable(this.getType().getDescriptionId() + ".glimmer") : super.getTypeName());
   }

   public float maxUpStep() {
      return (float)AntarchySettings.royalBossStepHeight();
   }

   protected ResourceLocation getDefaultLootTable() {
      return !this.isGlimmerEcho() ? super.getDefaultLootTable() : AntarchyPort.id("entities/" + this.geoName() + "_glimmer");
   }

   public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnReason, @Nullable SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
      SpawnGroupData data = super.finalizeSpawn(level, difficulty, spawnReason, spawnData, dataTag);
      this.applyGlimmerHealth();
      return data;
   }

   private void applyGlimmerHealth() {
      if (this.isGlimmerEcho() && !this.glimmerHealthApplied) {
         this.glimmerHealthApplied = true;
         AttributeInstance maxHealth = this.getAttribute(Attributes.MAX_HEALTH);
         if (maxHealth != null) {
            maxHealth.setBaseValue(maxHealth.getBaseValue() * Math.max(0.1D, this.glimmerHealthMultiplier()));
            this.setHealth(this.getMaxHealth());
         }
      }
   }

   protected final int scaledRoyalCooldown(int ticks) {
      if (!this.isGlimmerEcho() && ticks > 20) {
         return Math.max(20, (int)Math.round((double)ticks * ROYAL_TEMPO));   // GROID
      }

      return this.isGlimmerEcho() && ticks > 10 ? Math.max(10, (int)Math.round((double)ticks * Math.max(0.0D, this.glimmerCooldownMultiplier()))) : ticks;
   }

   protected final float royalAttackDamage() {
      return (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE) * this.glimmerEchoDamageMultiplier();
   }

   protected final ParticleOptions royalParticle(ParticleOptions normal) {
      return GlimmerEchoes.particle(this, normal);
   }

   protected void onGlimmerFade() {
      for(BeamController controller : this.beamControllers) {
         controller.stop();
      }

      for(RoyalHead head : this.heads) {
         if (head.beamActive() || head.shooting()) {
            this.stopRoyalBeam(head);
         }

         head.reset();
      }

      for(RoyalAttackLane lane : RoyalAttackLane.values()) {
         this.attackScheduler.cancel(lane);
      }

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
               this.onGlimmerFade();
               GlimmerEchoes.fadeAway(this);
               return true;
            }
         } else {
            this.glimmerAbandonTicks = 0;
            return false;
         }
      }
   }

   static void sendGlimmerLightning(ServerLevel level, double x, double y, double z) {
      GlimmerEchoes.column(level, new Vec3(x, y, z), 14.4D, 48);
      GlimmerEchoes.burst(level, new Vec3(x, y + 0.5D, z), 1.2D, 40);
      level.playSound((Player)null, x, y, z, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 2.0F, 1.25F);
   }

   protected SoundEvent getAmbientSound() {
      return this.royalIdleSound();
   }

   protected SoundEvent getHurtSound(DamageSource damageSource) {
      return this.royalHurtSound();
   }

   protected SoundEvent getDeathSound() {
      return this.royalDeathSound();
   }

   protected float getSoundVolume() {
      return (float)AntarchySettings.royalBossSoundVolume();
   }

   protected void playRoyalSound(SoundEvent sound, float pitch) {
      this.playSound(sound, (float)AntarchySettings.royalBossSoundVolume(), pitch);
   }

   protected void playRoyalSound(SoundEvent sound, float volume, float pitch) {
      this.playSound(sound, volume, pitch);
   }

   protected void projectRoyalSound(SoundEvent sound, float volume, float pitch, @Nullable LivingEntity focus) {
      if (!this.level().isClientSide) {
         Set<ServerPlayer> recipients = new LinkedHashSet(this.bossEvent.getPlayers());
         if (focus instanceof ServerPlayer) {
            ServerPlayer focusPlayer = (ServerPlayer)focus;
            recipients.add(focusPlayer);
         }

         for(ServerPlayer player : recipients) {
            player.connection.send(new ClientboundSoundPacket(Holder.direct(sound), SoundSource.HOSTILE, player.getX(), player.getY(), player.getZ(), volume, pitch, this.random.nextLong()));
         }

      }
   }

   public boolean shouldRunHeavyBlockChecks() {
      return (this.tickCount + this.getId()) % 4 == 0;
   }

   protected void tryCheckInsideBlocks() {
      if (this.shouldRunHeavyBlockChecks()) {
         super.tryCheckInsideBlocks();
      }

   }

   public boolean updateFluidHeightAndDoFluidPushing(TagKey<Fluid> fluidTag, double motionScale) {
      RoyalBossEntity.CachedFluidCheck cached = (RoyalBossEntity.CachedFluidCheck)this.cachedFluidChecks.get(fluidTag);
      if (cached != null && !this.shouldRunHeavyBlockChecks()) {
         if (cached.height() > 0.0D) {
            this.fluidHeight.put(fluidTag, cached.height());
         }

         return cached.inFluid();
      } else {
         boolean inFluid = super.updateFluidHeightAndDoFluidPushing(fluidTag, motionScale);
         this.cachedFluidChecks.put(fluidTag, new RoyalBossEntity.CachedFluidCheck(inFluid, this.getFluidHeight(fluidTag)));
         return inFluid;
      }
   }

   public void travel(Vec3 travelVector) {
      if (this.isRoyalFlying() && this.isEffectiveAi()) {
         this.moveRelative(this.getSpeed(), travelVector);
         this.move(MoverType.SELF, this.getDeltaMovement());
         this.setDeltaMovement(this.getDeltaMovement().scale(0.91D));
      } else {
         super.travel(travelVector);
      }
   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide && this.isGlimmerEcho() && !this.isDeadOrDying()) {
         GlimmerEchoes.tickAmbient(this, 4, 12);
         if (this.tickGlimmerAbandonment()) {
            return;
         }
      }

      if (!this.isGlimmerEcho() && this.shouldClearObstruction() && !this.level().isClientSide && !this.isDeadOrDying() && this.tickCount % (this.isFightingRoyalRival() ? 10 : 5) == 0 && this.isInWall()) {
         RoyalBlockDestruction.destroySphere((ServerLevel)this.level(), this, this.position().add(0.0D, (double)this.getBbHeight() * 0.5D, 0.0D), 3.5D, 24, 60.0D, 0.1F);
      }

      if (this.isFlyingBoss()) {
         this.moveControl = (MoveControl)(this.isRoyalFlying() ? this.flyingMoveControl : this.groundMoveControl);
         this.navigation = this.isRoyalFlying() ? this.flyingNavigation : this.groundNavigation;
         this.setNoGravity(!GravityApi.isGravityInverted(this));
         if (!this.isRoyalFlying()) {
            this.setNoGravity(false);
         }
      }

      if (!this.level().isClientSide) {
         if (this.isRoyalFlying() && !this.isDeadOrDying() && !this.landingForCombat && !this.blocksRoyalAttacksForMovement()) {
            this.tickFlyingAltitude();
         }

         this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
         if (!this.isDeadOrDying()) {
            this.attackScheduler.tick();
            LivingEntity brainTarget = this.getTarget();
            this.brain().tick(brainTarget, brainTarget != null && this.phaseTransitionTicks <= 0 && this.canAttack(brainTarget) && !this.blocksRoyalAttacksForMovement() && this.recoveryWindowTicks <= 0);
         }

         if (this.recoveryWindowTicks > 0) {
            --this.recoveryWindowTicks;
         }

         if (this.isRoyalFlying() && this.tickCount % 40 == 0 && this.royalFlyLoopSound() != null) {
            this.playRoyalSound(this.royalFlyLoopSound(), 0.92F + this.random.nextFloat() * 0.12F);
         }

         if (!this.isDeadOrDying()) {
            RoyalBossEntity.Phase currentPhase = this.phase();
            if (this.trackedPhase == null) {
               this.trackedPhase = currentPhase;
            } else if (currentPhase != this.trackedPhase) {
               RoyalBossEntity.Phase previousPhase = this.trackedPhase;
               this.trackedPhase = currentPhase;
               this.startRoyalPhaseTransition(previousPhase, currentPhase);
            }

            if (this.phaseTransitionTicks > 0) {
               int elapsedTicks = this.phaseTransitionDuration - this.phaseTransitionTicks;
               this.tickRoyalPhaseTransition(this.trackedPhase, elapsedTicks, this.phaseTransitionTicks);
               if (--this.phaseTransitionTicks == 0) {
                  this.onRoyalPhaseTransitionCompleted(this.trackedPhase);
               }

            } else {
               if (this.getTarget() != null && this.getTarget().level() != this.level()) {
                  this.setTarget((LivingEntity)null);
               }

               LivingEntity primaryTarget = this.getTarget();
               if (primaryTarget != null && primaryTarget.isAlive() && this.canAttack(primaryTarget)) {
                  this.initializeMultiplayerScaling(primaryTarget);
                  this.assignHeadTargets(primaryTarget);
                  this.tickRoyalTargetElevation(primaryTarget);
                  this.tickCombatLocomotionMode(primaryTarget);
                  this.tickRoyalStuckRecovery(primaryTarget);
                  this.tickRoyalDistantReprisal(primaryTarget);
                  boolean movementBlocksAttacks = this.blocksRoyalAttacksForMovement();
                  if (!movementBlocksAttacks) {
                     boolean aeriallyStabilized = this.steerTowardTarget(primaryTarget);
                     if (!aeriallyStabilized) {
                        this.getLookControl().setLookAt(primaryTarget, 30.0F, 30.0F);
                     }
                  }

                  this.tickRoyalBeam(primaryTarget, !movementBlocksAttacks && !this.blocksRoyalBeamScheduling());
                  if (!movementBlocksAttacks) {
                     this.tickBodyCrush();
                     this.tickRoyalCloseRangeAnswer(primaryTarget);
                     this.tickRoyalConcealedTarget(primaryTarget);
                     RoyalBossEntity.Phase phase = this.phase();
                     int activeHeadAttacks = 0;
                     if (this.recoveryWindowTicks <= 0) {
                        for(RoyalHead head : this.heads) {
                           if (this.attackScheduler.laneBusy(this.headLane(head))) {
                              ++activeHeadAttacks;
                           }
                        }

                        for(RoyalHead head : this.heads) {
                           if (activeHeadAttacks >= this.maxConcurrentHeadAttacks(phase)) {
                              break;
                           }

                           if (head.readyToAttack() && !this.attackScheduler.laneBusy(this.headLane(head))) {
                              LivingEntity headTarget = head.target(this.level());
                              if (headTarget != null && this.headWithinBiteReach(head, headTarget)) {
                                 this.startBite(head, phase);
                                 ++activeHeadAttacks;
                              }
                           }
                        }

                     }
                  }
               } else {
                  for(RoyalHead head : this.heads) {
                     head.setTarget((LivingEntity)null);
                  }

                  this.resetRoyalCombatTracking();
               }
            }
         }
      }
   }

   public boolean isInWall() {
      if (this.tickCount % 5 == 0) {
         this.royalInWallCached = super.isInWall();
      }

      return this.royalInWallCached;
   }

   public boolean isInvulnerableTo(DamageSource source) {
      return source.is(DamageTypes.IN_WALL) || super.isInvulnerableTo(source);
   }

   private void tickRoyalBeam(LivingEntity primaryTarget, boolean allowScheduling) {
      RoyalBossEntity.Phase phase = this.phase();
      int activeBeams = 0;

      for(RoyalHead head : this.heads) {
         if (head.beamActive()) {
            ++activeBeams;
         }
      }

      if (activeBeams == 0 || this.beamVolleyPhase != phase) {
         this.beamVolleyPhase = phase;
         this.beamVolleyLimit = Math.max(1, this.selectBeamVolleyLimit(phase));
      }

      for(RoyalHead head : this.heads) {
         int index = head.slot().ordinal();
         BeamController controller = this.beamControllers[index];
         if (controller.isFiring()) {
            LivingEntity beamTarget = head.target(this.level());
            if (head.shooting() && beamTarget != null && beamTarget.isAlive() && !((double)this.distanceTo(beamTarget) < this.royalBeamMinimumRange())) {
               int var10003 = this.beamLoopSoundTicks[index];
               int var10000 = this.beamLoopSoundTicks[index];
               this.beamLoopSoundTicks[index] = var10003 - 1;
               if (var10000 <= 0) {
                  this.beamLoopSoundTicks[index] = 20;
                  this.playRoyalSound(this.royalBeamLoopSound(), 1.0F);
               }

               boolean glimmerPierce = this.isGlimmerEcho();
               Vec3 anchor = this.beamAnchor(head);
               BeamSettings settings = this.royalBeamSettings();
               controller.tick(anchor, this.beamDirection(head), beamTarget, settings, glimmerPierce ? BeamTerrainMode.NONE : this.royalBeamTerrainMode(head), (end) -> this.setRoyalBeamEndPosition(head.slot(), end), this.royalBeamUsesTrackedAim());
               Vec3 beamEnd = controller.beamEndPosition();
               if (glimmerPierce && beamEnd != null) {
                  Vec3 piercedEnd = this.glimmerPiercedBeamEnd(controller, anchor, beamEnd, beamTarget, settings);
                  if (piercedEnd != beamEnd) {
                     this.hurtAlongGlimmerPierce(anchor, beamEnd, piercedEnd, settings);
                     this.setRoyalBeamEndPosition(head.slot(), piercedEnd);
                     beamEnd = piercedEnd;
                  }
               }

               if (beamEnd != null) {
                  this.tickRoyalBeamEffects(head, this.beamAnchor(head), beamEnd);
               }

               if (!controller.isFiring()) {
                  this.stopRoyalBeam(head);
               }
            } else {
               this.stopRoyalBeam(head);
            }
         }
      }

      if (allowScheduling && this.recoveryWindowTicks <= 0) {
         int firstHead = this.nextBeamHeadIndex;

         for(int offset = 0; offset < this.heads.length; ++offset) {
            final RoyalHead head = this.heads[(firstHead + offset) % this.heads.length];
            final int index = head.slot().ordinal();
            if (activeBeams < this.beamVolleyLimit) {
               final LivingEntity target = head.target(this.level());
               if (head.readyToAttack() && !this.attackScheduler.laneBusy(this.headLane(head)) && target != null && this.canAttack(target) && !((double)this.distanceTo(target) < this.royalBeamMinimumRange()) && !this.headWithinBiteReach(head, target) && this.targetInBeamLine(head, target)) {
                  BeamSettings beamSettings = this.royalBeamSettings();
                  final int duration = Math.max(1, beamSettings.durationTicks());
                  int cooldown = Math.max(1, Mth.floor((float)beamSettings.cooldownTicks() * phase.cooldownScale()));
                  int windup = Math.max(0, AntarchySettings.queenBeamWindupTicks());
                  if (this instanceof KingEntity) {
                     windup = Math.max(0, AntarchySettings.kingBeamWindupTicks());
                  }

                  if (this.beginRoyalAttack("beam_" + head.slot().name(), this.headLane(head), cooldown, windup, duration, 8, new RoyalAttackScheduler.Action() {
                     public void onStart() {
                        head.startShoot();
                        RoyalBossEntity.this.triggerAnim(head.slot().controllerName(), "shoot");
                     }

                     public void onActive(int elapsedTicks) {
                        if (elapsedTicks == 0 && !RoyalBossEntity.this.beamControllers[index].isFiring()) {
                           RoyalBossEntity.this.beamControllers[index].start(RoyalBossEntity.this.beamAnchor(head), target.getEyePosition(), duration);
                           RoyalBossEntity.this.entityData.set(RoyalBossEntity.BEAM_ELEMENT[index], RoyalBossEntity.this.royalBeamElement(head).ordinal());
                           RoyalBossEntity.this.entityData.set(RoyalBossEntity.BEAM_ACTIVE[index], true);
                           RoyalBossEntity.this.beamLoopSoundTicks[index] = 20;
                           RoyalBossEntity.this.playRoyalSound(RoyalBossEntity.this.royalBeamStartSound(head), RoyalBossEntity.this.royalBeamStartSoundVolume(head), 1.0F);
                           RoyalBossEntity.this.playRoyalSound(RoyalBossEntity.this.royalBeamShootSound(), 1.0F);
                        }
                     }

                     public void onComplete() {
                        RoyalBossEntity.this.stopRoyalBeam(head);
                        RoyalBossEntity.this.startRoyalRecovery(30);
                     }
                  })) {
                     head.setBeamActive(true);
                     ++activeBeams;
                     this.nextBeamHeadIndex = (index + 1) % this.heads.length;
                  }
               }
            }
         }

      }
   }

   private Vec3 glimmerPiercedBeamEnd(BeamController controller, Vec3 anchor, Vec3 clipEnd, LivingEntity target, BeamSettings settings) {
      Vec3 toEnd = clipEnd.subtract(anchor);
      double clipLength = toEnd.length();
      if (clipLength < 1.0E-4D) {
         return clipEnd;
      } else {
         Vec3 direction = toEnd.scale(1.0D / clipLength);
         BlockPos blockedPos = BlockPos.containing(clipEnd.add(direction.scale(0.05D)));
         if (this.level().getBlockState(blockedPos).getCollisionShape(this.level(), blockedPos).isEmpty()) {
            return clipEnd;
         } else {
            double committed = Math.min(settings.range(), Math.max(settings.pathStep(), target.getEyePosition().subtract(anchor).dot(direction)));
            int age = settings.durationTicks() - controller.beamTicks();
            double progress = Mth.clamp((double)age / (double)settings.travelTicks(), 0.0D, 1.0D);
            double piercedLength = Math.max(settings.pathStep(), committed * progress);
            return piercedLength <= clipLength + 0.05D ? clipEnd : anchor.add(direction.scale(piercedLength));
         }
      }
   }

   private void hurtAlongGlimmerPierce(Vec3 anchor, Vec3 clipEnd, Vec3 piercedEnd, BeamSettings settings) {
      Vec3 direction = piercedEnd.subtract(anchor).normalize();
      double start = anchor.distanceTo(clipEnd);
      double length = anchor.distanceTo(piercedEnd);
      float damage = this.scaleBeamDamage(settings.damage());
      DamageSource source = this.damageSources().mobAttack(this);
      Set<Integer> damaged = new HashSet();

      for(double walked = start; walked < length; walked += settings.pathStep()) {
         this.hurtGlimmerPierceAround(anchor.add(direction.scale(walked)), settings.pathDamageRadius(), damage, settings.knockback(), source, damaged);
      }

      this.hurtGlimmerPierceAround(piercedEnd, settings.impactDamageRadius(), damage, settings.knockback(), source, damaged);
   }

   private void hurtGlimmerPierceAround(Vec3 center, float radius, float damage, float knockback, DamageSource source, Set<Integer> damaged) {
      if (!(radius <= 0.0F) && !(damage <= 0.0F)) {
         for(LivingEntity living : this.level().getEntitiesOfClass(LivingEntity.class, (new AABB(center, center)).inflate((double)radius), EntitySelector.NO_CREATIVE_OR_SPECTATOR)) {
            if (!damaged.contains(living.getId()) && this.canBeamDamage(living)) {
               AABB box = living.getBoundingBox();
               Vec3 nearest = new Vec3(Mth.clamp(center.x, box.minX, box.maxX), Mth.clamp(center.y, box.minY, box.maxY), Mth.clamp(center.z, box.minZ, box.maxZ));
               if (!(nearest.distanceToSqr(center) > (double)(radius * radius)) && living.hurt(source, damage)) {
                  damaged.add(living.getId());
                  double strength = (double)knockback * Math.max(0.0D, 1.0D - living.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
                  if (strength > 0.0D) {
                     Vec3 push = living.position().subtract(this.position()).multiply(1.0D, 0.0D, 1.0D).normalize().scale(strength);
                     Vec3 movement = living.getDeltaMovement();
                     living.setDeltaMovement(movement.x * 0.5D + push.x, Math.min(0.4D, movement.y * 0.5D + strength), movement.z * 0.5D + push.z);
                     living.hasImpulse = true;
                  }
               }
            }
         }

      }
   }

   protected int selectBeamVolleyLimit(RoyalBossEntity.Phase phase) {
      return phase.maxConcurrentHeadAttacks();
   }

   protected boolean royalBeamUsesTrackedAim() {
      return false;
   }

   protected void onRoyalKnockedBack(LivingEntity living) {
   }

   protected boolean ignoresRoyalAltitudeCeiling() {
      return false;
   }

   protected boolean isRoyalRecoveryActive() {
      return this.recoveryWindowTicks > 0;
   }

   protected void startRoyalRecovery(int ticks) {
      this.recoveryWindowTicks = Math.max(this.recoveryWindowTicks, ticks / 2);   // GROID: half the breathing space
   }

   // ---- GROID: our combat brain (docs/ANTARCHY_BEASTS.md) ----
   /** Every cooldown of the royal bosses is cut to this (the scheduler's and the ones they count themselves). */
   public static final double ROYAL_TEMPO = 0.55D;
   private com.groid.cinematics.added.antarchy.brain.AntBrain brain;

   public com.groid.cinematics.added.antarchy.brain.AntBrain brain() {
      if (this.brain == null) {
         this.brain = com.groid.cinematics.added.antarchy.brain.RoyalMoves.brain(this);
      }

      return this.brain;
   }

   /** Where a head is now (0 left, 1 centre, 2 right): its moves leave from there. */
   public Vec3 brainHead(int slot) {
      return this.headAnchor(this.heads[slot]);
   }

   public void brainPlay(String anim, int ticks) {
      switch (anim) {
         case "wing_gust" -> this.triggerAnim("wing_action", "wing_gust");
         case "stomp", "minion_spawn" -> this.triggerAnim("body_action", anim);
         default -> {
            for (RoyalHead head : this.heads) {
               this.triggerAnim(head.slot().controllerName(), anim);
            }
         }
      }
   }

   public void brainEnrage() {
      this.playRoyalSound(this.getAmbientSound(), 0.6F);
   }

   protected final void addGravityAwareImpulse(Entity entity, Vec3 worldImpulse) {
      GravityApi.setWorldVelocity(entity, GravityApi.getWorldVelocity(entity).add(worldImpulse));
   }

   protected final boolean isRoyalPhaseTransitionActive() {
      return this.phaseTransitionTicks > 0;
   }

   private void startRoyalPhaseTransition(RoyalBossEntity.Phase previousPhase, RoyalBossEntity.Phase nextPhase) {
      this.phaseTransitionDuration = Math.max(1, this.royalPhaseTransitionDuration(nextPhase));
      this.phaseTransitionTicks = this.phaseTransitionDuration;

      for(RoyalAttackLane lane : RoyalAttackLane.values()) {
         this.attackScheduler.cancel(lane);
      }

      for(RoyalHead head : this.heads) {
         if (head.beamActive() || head.shooting()) {
            this.stopRoyalBeam(head);
         }
      }

      this.getNavigation().stop();
      this.onRoyalPhaseTransitionStarted(previousPhase, nextPhase);
   }

   protected final List<ServerPlayer> royalEncounterPlayers(ServerLevel level) {
      double range = Math.max(32.0D, this.getAttributeValue(Attributes.FOLLOW_RANGE));
      LinkedHashSet<ServerPlayer> players = new LinkedHashSet(this.bossEvent.getPlayers());
      players.addAll(level.getPlayers((player) -> player.isAlive() && !player.isSpectator() && !player.isCreative() && player.distanceToSqr(this) <= range * range));
      players.removeIf((player) -> !player.isAlive() || player.isSpectator() || player.isCreative() || player.level() != level || player.distanceToSqr(this) > range * range);
      return List.copyOf(players);
   }

   private void initializeMultiplayerScaling(LivingEntity target) {
      if (!this.multiplayerScalingInitialized) {
         Level maxPlayers$t = this.level();
         if (maxPlayers$t instanceof ServerLevel) {
            ServerLevel level = (ServerLevel)maxPlayers$t;
            this.multiplayerScalingInitialized = true;
            if (!AntarchySettings.royalBossMultiplayerScalingEnabled()) {
               return;
            }

            int maxPlayers = Math.max(1, AntarchySettings.royalBossScalingMaxPlayers());
            double encounterRange = Math.max(32.0D, this.getAttributeValue(Attributes.FOLLOW_RANGE));
            List<ServerPlayer> players = level.getPlayers((playerx) -> playerx.isAlive() && !playerx.isSpectator() && !playerx.isCreative() && playerx.distanceToSqr(this) <= encounterRange * encounterRange);
            if (target instanceof ServerPlayer) {
               ServerPlayer player = (ServerPlayer)target;
               if (player.isAlive() && !players.contains(player)) {
                  players.add(player);
               }
            }

            int participantCount = Math.min(maxPlayers, Math.max(1, players.size()));

            for(ServerPlayer player : players) {
               if (this.encounterParticipants.size() >= participantCount) {
                  break;
               }

               this.encounterParticipants.add(player.getUUID());
            }

            double healthMultiplier = 1.0D + (double)Math.max(0, participantCount - 1) * Math.max(0.0D, AntarchySettings.royalBossHealthPerAdditionalPlayer());
            double baseHealth = this.getAttributeBaseValue(Attributes.MAX_HEALTH);
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(baseHealth * healthMultiplier);
            this.setHealth(this.getMaxHealth());
            double damageMultiplier = Math.max(0.0D, (double)(participantCount - 1)) * Math.max(0.0D, AntarchySettings.royalBossDamagePerAdditionalPlayer());
            this.royalDamageMultiplier = 1.0D + damageMultiplier;
            this.applyRoyalDamageModifier();
            return;
         }
      }

   }

   private void stopRoyalBeam(RoyalHead head) {
      int index = head.slot().ordinal();
      head.setBeamActive(false);
      head.stopShoot();
      this.beamControllers[index].stop();
      this.entityData.set(BEAM_ACTIVE[index], false);
      this.entityData.set(BEAM_ELEMENT[index], RoyalBeamElement.GENERIC.ordinal());
      this.playRoyalSound(this.royalBeamEndSound(), 1.0F);
      this.setRoyalBeamEndPosition(head.slot(), (Vec3)null);
   }

   protected final void stopRoyalBeamsForDirectedAttack() {
      for(RoyalHead head : this.heads) {
         if (head.beamActive() || head.shooting()) {
            this.attackScheduler.cancel(this.headLane(head));
            this.stopRoyalBeam(head);
         }
      }

   }

   public RoyalBossEntity.Phase phase() {
      float fraction = this.getMaxHealth() <= 0.0F ? 1.0F : this.getHealth() / this.getMaxHealth();
      if (fraction > 0.7F) {
         return RoyalBossEntity.Phase.ONE;
      } else {
         return fraction > 0.35F ? RoyalBossEntity.Phase.TWO : RoyalBossEntity.Phase.THREE;
      }
   }

   private void assignHeadTargets(LivingEntity fallback) {
      if (!this.shouldDistributeHeadTargets(fallback)) {
         for(RoyalHead head : this.heads) {
            head.setTarget(fallback);
         }

      } else {
         AABB candidateArea = this.getBoundingBox().inflate(AntarchySettings.royalBossFollowRange());
         List<Player> candidates = new ArrayList();

         for(Player player : this.level().players()) {
            if (candidateArea.intersects(player.getBoundingBox()) && player.isAlive() && this.canAttack(player)) {
               candidates.add(player);
            }
         }

         if (candidates.isEmpty()) {
            for(RoyalHead head : this.heads) {
               head.setTarget(fallback);
            }

         } else {
            int[] assignedHeadCounts = new int[candidates.size()];

            for(RoyalHead head : this.heads) {
               Vec3 anchor = this.headAnchor(head);
               int bestIndex = 0;
               int bestCount = Integer.MAX_VALUE;
               double bestDistance = Double.MAX_VALUE;

               for(int i = 0; i < candidates.size(); ++i) {
                  double distance = ((Player)candidates.get(i)).position().distanceToSqr(anchor);
                  if (assignedHeadCounts[i] < bestCount || assignedHeadCounts[i] == bestCount && distance < bestDistance) {
                     bestIndex = i;
                     bestCount = assignedHeadCounts[i];
                     bestDistance = distance;
                  }
               }

               int var10002 = assignedHeadCounts[bestIndex]++;
               head.setTarget((LivingEntity)candidates.get(bestIndex));
            }

         }
      }
   }

   protected boolean shouldDistributeHeadTargets(LivingEntity primaryTarget) {
      return true;
   }

   private boolean steerTowardTarget(LivingEntity target) {
      double dx = target.getX() - this.getX();
      double dz = target.getZ() - this.getZ();
      double horizontalDistance = Math.sqrt(dx * dx + dz * dz);
      Vec3 awayFromTarget = horizontalDistance > 1.0E-4D ? new Vec3(-dx / horizontalDistance, 0.0D, -dz / horizontalDistance) : this.getViewVector(1.0F).multiply(-1.0D, 0.0D, -1.0D).normalize();
      double standoff = this.combatStandoffDistance();
      Vec3 wanted = target.position().add(awayFromTarget.scale(standoff));
      boolean atStandoff = this.position().multiply(1.0D, 0.0D, 1.0D).distanceToSqr(wanted.multiply(1.0D, 0.0D, 1.0D)) <= 4.0D;
      boolean anyHeadInBiteRange = Arrays.stream(this.heads).anyMatch((head) -> this.headWithinBiteReach(head, target));
      double approachSpeed = anyHeadInBiteRange ? 1.0D : this.biteApproachSpeed();
      if (!this.isRoyalFlying()) {
         this.aerialCombatAnchor = null;
         this.aerialCombatAnchorTicks = 0;
         if (atStandoff) {
            this.getNavigation().stop();
         } else {
            this.getMoveControl().setWantedPosition(wanted.x, target.getY(), wanted.z, approachSpeed);
         }

         return false;
      } else {
         double verticalDistance = Math.abs(target.getY() + (double)target.getBbHeight() * 0.5D - (this.getY() + (double)this.getBbHeight() * 0.5D));
         boolean inverted = GravityApi.isGravityInverted(this);
         double groundBelowTarget = this.groundYBelow(wanted.x, wanted.z, target.getY() + 1.0D);
         double wantedY = this.landingForCombat ? (inverted ? target.getY() + (double)target.getBbHeight() - (double)this.getBbHeight() : groundBelowTarget) : (inverted ? target.getY() - 3.0D : Mth.clamp(target.getY() + 3.0D, groundBelowTarget + 2.5D, Math.max(groundBelowTarget + 24.0D, target.getY() + 4.0D)));
         if (!this.landingForCombat && verticalDistance > 6.0D) {
            if (this.aerialCombatAnchor == null || this.aerialCombatAnchorTicks-- <= 0) {
               this.aerialCombatAnchor = new Vec3(wanted.x, wantedY, wanted.z);
               this.aerialCombatAnchorTicks = 20;
            }

            Vec3 anchor = this.aerialCombatAnchor;
            this.getMoveControl().setWantedPosition(anchor.x, anchor.y, anchor.z, Math.min(approachSpeed, 0.85D));
            return true;
         } else {
            this.aerialCombatAnchor = null;
            this.aerialCombatAnchorTicks = 0;
            boolean closeVertically = Math.abs(wantedY - this.getY()) <= 2.5D;
            if (atStandoff && closeVertically) {
               this.getNavigation().stop();
            } else {
               this.getMoveControl().setWantedPosition(wanted.x, wantedY, wanted.z, approachSpeed);
            }

            return false;
         }
      }
   }

   private void resetRoyalCombatTracking() {
      this.royalDeadZoneTicks = 0;
      this.royalConcealedTicks = 0;
      this.royalElevatedTargetTicks = 0;
      this.royalStuckSamplePosition = null;
      this.royalStuckSampleTicks = 0;
      this.royalStuckStrikes = 0;
   }

   private void tickRoyalTargetElevation(LivingEntity target) {
      Vec3 local = GravityRotationUtil.vecWorldToPlayer(target.position().subtract(this.position()), GravityApi.getGravityDirection(this));
      if (local.y > 10.0D) {
         ++this.royalElevatedTargetTicks;
      } else {
         this.royalElevatedTargetTicks = 0;
      }

   }

   final void markRoyalMoveRequested() {
      this.royalLastMoveRequestTick = this.tickCount;
   }

   private void tickRoyalStuckRecovery(LivingEntity target) {
      if (this.royalTeleportCooldownTicks > 0) {
         --this.royalTeleportCooldownTicks;
      }

      MoveControl control = this.getMoveControl();
      boolean requested = (long)this.tickCount - (long)this.royalLastMoveRequestTick <= 2L && this.distanceToSqr(control.getWantedX(), control.getWantedY(), control.getWantedZ()) > 36.0D;
      if (!requested) {
         this.royalStuckSamplePosition = null;
         this.royalStuckSampleTicks = 0;
         this.royalStuckStrikes = 0;
      } else if (this.royalStuckSamplePosition == null) {
         this.royalStuckSamplePosition = this.position();
         this.royalStuckSampleTicks = 0;
      } else if (++this.royalStuckSampleTicks >= 40) {
         boolean progressed = this.position().distanceToSqr(this.royalStuckSamplePosition) >= 1.0D;
         this.royalStuckSamplePosition = this.position();
         this.royalStuckSampleTicks = 0;
         if (progressed) {
            this.royalStuckStrikes = 0;
         } else {
            ++this.royalStuckStrikes;
            this.onRoyalMovementObstructed(target);
         }
      }
   }

   private void onRoyalMovementObstructed(LivingEntity target) {
      if (!this.isGlimmerEcho()) {
         Level var3 = this.level();
         if (var3 instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)var3;
            this.clearRoyalPathTowardWanted(serverLevel);
         }
      }

      if (this.royalStuckStrikes >= 2) {
         this.onRoyalStuck(target);
         if (this.isFlyingBoss()) {
            this.addGravityAwareImpulse(this, GravityRotationUtil.vecPlayerToWorld(0.0D, 0.6D, 0.0D, GravityApi.getGravityDirection(this)));
            this.hasImpulse = true;
         }
      }

      if (this.royalStuckStrikes >= 4 && this.royalTeleportCooldownTicks <= 0 && this.tryRoyalRecoveryTeleport(target)) {
         this.royalStuckStrikes = 0;
         this.royalStuckSamplePosition = null;
         this.royalTeleportCooldownTicks = 600;
      }

   }

   private void clearRoyalPathTowardWanted(ServerLevel level) {
      MoveControl control = this.getMoveControl();
      Vec3 toWanted = new Vec3(control.getWantedX() - this.getX(), control.getWantedY() - this.getY(), control.getWantedZ() - this.getZ());
      Vec3 horizontal = toWanted.multiply(1.0D, 0.0D, 1.0D);
      Vec3 direction;
      if (horizontal.lengthSqr() > 1.0E-4D) {
         direction = horizontal.normalize();
      } else {
         double yaw = (double)(this.yBodyRot * ((float)Math.PI / 180F));
         direction = new Vec3(-Math.sin(yaw), 0.0D, Math.cos(yaw));
      }

      Vec3 side = new Vec3(-direction.z, 0.0D, direction.x);
      GravityDirection gravity = GravityApi.getGravityDirection(this);
      double reach = (double)this.getBbWidth() * 0.5D + 1.0D;
      double[] heights = new double[]{1.5D, (double)this.getBbHeight() * 0.4D, (double)this.getBbHeight() * 0.75D};
      double[] laterals = new double[]{(double)(-this.getBbWidth()) * 0.3D, 0.0D, (double)this.getBbWidth() * 0.3D};

      for(double height : heights) {
         for(double lateral : laterals) {
            Vec3 center = this.position().add(direction.scale(reach)).add(side.scale(lateral)).add(GravityRotationUtil.vecPlayerToWorld(0.0D, height, 0.0D, gravity));
            RoyalBlockDestruction.destroySphere(level, this, center, 3.5D, 24, 60.0D, 0.1F);
         }
      }

      if (toWanted.y > 3.0D) {
         RoyalBlockDestruction.destroySphere(level, this, this.position().add(GravityRotationUtil.vecPlayerToWorld(0.0D, (double)this.getBbHeight() + 1.0D, 0.0D, gravity)), 3.5D, 24, 60.0D, 0.1F);
      }

   }

   protected final boolean royalBoxClear(AABB box) {
      Level level = this.level();
      if (!RoyalSectionScan.chunksPresent(level, box.inflate(1.0D))) {
         return false;
      } else {
         return RoyalSectionScan.isAllAir(level, box) ? RoyalSectionScan.noEntityOrBorderCollision(level, this, box) : level.noCollision(this, box);
      }
   }

   private boolean tryRoyalRecoveryTeleport(LivingEntity target) {
      Level inverted$t = this.level();
      if (inverted$t instanceof ServerLevel level) {
         if (this.allowsRoyalTeleport()) {
            boolean inverted = GravityApi.isGravityInverted(this);

            for(int attempt = 0; attempt < 16; ++attempt) {
               double angle = this.random.nextDouble() * (double)((float)Math.PI * 2F);
               double radius = 22.0D + this.random.nextDouble() * 14.0D;
               double x = target.getX() + Math.cos(angle) * radius;
               double z = target.getZ() + Math.sin(angle) * radius;
               if (this.isRoyalTeleportDestinationValid(x, z)) {
                  double y = inverted ? target.getY() + (double)target.getBbHeight() - (double)this.getBbHeight() : this.groundYBelow(x, z, target.getY() + 1.0D) + (this.isRoyalFlying() ? 6.0D : 0.1D);
                  AABB box = this.getBoundingBox().move(x - this.getX(), y - this.getY(), z - this.getZ());
                  if (this.royalBoxClear(box) && !level.containsAnyLiquid(box)) {
                     this.sendRoyalRelocationBurst(level);
                     this.getNavigation().stop();
                     this.teleportTo(x, y, z);
                     this.setDeltaMovement(Vec3.ZERO);
                     this.sendRoyalRelocationBurst(level);
                     level.playSound((Player)null, x, y, z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 3.0F, 0.55F);
                     return true;
                  }
               }
            }

            return false;
         }
      }

      return false;
   }

   private void sendRoyalRelocationBurst(ServerLevel level) {
      level.sendParticles(this.royalParticle(ParticleTypes.REVERSE_PORTAL), this.getX(), this.getY() + (double)this.getBbHeight() * 0.5D, this.getZ(), 80, (double)this.getBbWidth() * 0.3D, (double)this.getBbHeight() * 0.3D, (double)this.getBbWidth() * 0.3D, 0.2D);
   }

   private double royalDeadZoneRadius() {
      return (double)this.getBbWidth() * 0.5D + 5.0D;
   }

   private boolean isInRoyalDeadZone(LivingEntity living) {
      Vec3 local = GravityRotationUtil.vecWorldToPlayer(living.position().subtract(this.position()), GravityApi.getGravityDirection(this));
      double radius = this.royalDeadZoneRadius();
      if (!(local.x * local.x + local.z * local.z > radius * radius) && !(local.y < -14.0D) && !(local.y > (double)this.getBbHeight() + 6.0D)) {
         for(RoyalHead head : this.heads) {
            if (this.headWithinBiteReach(head, living)) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private boolean hasRoyalDeadZoneIntruder(ServerLevel level, LivingEntity primaryTarget) {
      if (!(primaryTarget instanceof Player) && this.isInRoyalDeadZone(primaryTarget)) {
         return true;
      } else {
         AABB area = this.getBoundingBox().inflate(6.0D, 14.0D, 6.0D);

         for(Player player : level.getEntitiesOfClass(Player.class, area, (candidate) -> candidate.isAlive() && !candidate.isSpectator() && !candidate.isCreative())) {
            if (this.canDamageWithRoyalAttack(player) && this.isInRoyalDeadZone(player)) {
               return true;
            }
         }

         return false;
      }
   }

   private void tickRoyalCloseRangeAnswer(LivingEntity primaryTarget) {
      Level intruder = this.level();
      if (intruder instanceof final ServerLevel level) {
         boolean var5 = this.hasRoyalDeadZoneIntruder(level, primaryTarget);
         this.royalDeadZoneTicks = var5 ? this.royalDeadZoneTicks + 1 : Math.max(0, this.royalDeadZoneTicks - 2);
         RoyalBossEntity.Phase phase = this.phase();
         if (this.royalDeadZoneTicks >= this.royalDeadZoneTriggerTicks(phase) && this.recoveryWindowTicks <= 0 && this.attackScheduler.ready("royal_wing_buffet", RoyalAttackLane.BODY)) {
            if (this.beginRoyalAttack("royal_wing_buffet", RoyalAttackLane.BODY, this.royalWingBuffetCooldownTicks(phase), 16, 1, this.animationRecovery(55, 16, 1, 12), new RoyalAttackScheduler.Action() {
               public void onStart() {
                  RoyalBossEntity.this.triggerAnim("wing_action", "wing_gust");
                  RoyalBossEntity.this.playRoyalSound(RoyalBossEntity.this.royalWingBuffetSound(), 0.75F);
               }

               public void onWindup(int elapsedTicks, int remainingTicks) {
                  RoyalBossEntity.this.sendRoyalWingBuffetTelegraph(level, elapsedTicks);
               }

               public void onActive(int elapsedTicks) {
                  RoyalBossEntity.this.performRoyalWingBuffet(level);
               }
            })) {
               this.royalDeadZoneTicks = 0;
            }

         }
      }
   }

   private void sendRoyalWingBuffetTelegraph(ServerLevel level, int elapsedTicks) {
      if (elapsedTicks % 2 == 0) {
         double progress = Math.min(1.0D, (double)elapsedTicks / 16.0D);
         double radius = Mth.lerp(progress, (double)this.getBbWidth() * 0.3D, this.royalDeadZoneRadius());
         GravityDirection gravity = GravityApi.getGravityDirection(this);

         for(int index = 0; index < 40; ++index) {
            double angle = (double)(((float)Math.PI * 2F) * (float)index) / 40.0D;
            Vec3 point = this.position().add(GravityRotationUtil.vecPlayerToWorld(Math.cos(angle) * radius, 0.3D, Math.sin(angle) * radius, gravity));
            level.sendParticles(this.royalParticle(ParticleTypes.CLOUD), point.x, point.y, point.z, 1, 0.0D, 0.02D, 0.0D, 0.0D);
         }

      }
   }

   private void performRoyalWingBuffet(ServerLevel level) {
      float damage = (float)((double)this.royalAttackDamage() * 0.85D);
      DamageSource source = this.damageSources().mobAttack(this);
      GravityDirection gravity = GravityApi.getGravityDirection(this);
      double radius = this.royalDeadZoneRadius() + 2.0D;
      AABB area = this.getBoundingBox().inflate(8.0D, 16.0D, 8.0D);

      for(LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, area, (entity) -> entity.isAlive() && entity != this && this.canDamageWithRoyalAttack(entity))) {
         if (living instanceof Player player) {
            if (player.isCreative() || player.isSpectator()) {
               continue;
            }
         }

         Vec3 local = GravityRotationUtil.vecWorldToPlayer(living.position().subtract(this.position()), gravity);
         double horizontalSqr = local.x * local.x + local.z * local.z;
         if (!(horizontalSqr > radius * radius) && !(local.y < -16.0D) && !(local.y > (double)this.getBbHeight() + 6.0D + 2.0D)) {
            living.hurt(source, damage);
            if (!(living instanceof RoyalBossEntity)) {
               Vec3 outwardLocal = horizontalSqr > 1.0E-4D ? (new Vec3(local.x, 0.0D, local.z)).normalize() : new Vec3(1.0D, 0.0D, 0.0D);
               Vec3 outward = GravityRotationUtil.vecPlayerToWorld(outwardLocal, gravity);
               Vec3 lift = GravityRotationUtil.vecPlayerToWorld(0.0D, 0.75D, 0.0D, GravityApi.getGravityDirection(living));
               this.addGravityAwareImpulse(living, outward.scale(2.6D).add(lift));
               living.hasImpulse = true;
               living.hurtMarked = true;
               this.onRoyalKnockedBack(living);
            }
         }
      }

      for(int ring = 1; ring <= 3; ++ring) {
         double ringRadius = (double)this.getBbWidth() * 0.22D * (double)ring;
         int samples = 16 + ring * 8;

         for(int sample = 0; sample < samples; ++sample) {
            double angle = (double)(((float)Math.PI * 2F) * (float)sample / (float)samples);
            Vec3 point = this.position().add(GravityRotationUtil.vecPlayerToWorld(Math.cos(angle) * ringRadius, 1.0D, Math.sin(angle) * ringRadius, gravity));
            Vec3 velocity = GravityRotationUtil.vecPlayerToWorld(Math.cos(angle) * 0.45D, 0.04D, Math.sin(angle) * 0.45D, gravity);
            level.sendParticles(this.royalParticle(ParticleTypes.CLOUD), point.x, point.y, point.z, 0, velocity.x, velocity.y, velocity.z, 1.0D);
         }
      }

      level.sendParticles(ParticleTypes.SWEEP_ATTACK, this.getX(), this.getY() + 2.0D, this.getZ(), 16, (double)this.getBbWidth() * 0.3D, 1.0D, (double)this.getBbWidth() * 0.3D, 0.0D);
      this.playRoyalSound(this.royalWingBuffetSound(), 0.6F);
   }

   private void tickRoyalConcealedTarget(final LivingEntity target) {
      Level head$t = this.level();
      if (head$t instanceof final ServerLevel level) {
         if (this.tickCount % 10 == 0) {
            if (!(this.distanceToSqr(target) > 5184.0D) && !this.royalCanSeeTarget(target)) {
               this.royalConcealedTicks += 10;
               if (this.royalConcealedTicks >= 100 && this.recoveryWindowTicks <= 0 && this.attackScheduler.ready("royal_excavation", RoyalAttackLane.SUMMON)) {
                  final RoyalHead head = this.heads[RoyalHead.Slot.CENTER.ordinal()];
                  if (this.beginRoyalAttack("royal_excavation", RoyalAttackLane.SUMMON, 200, 24, 1, 10, new RoyalAttackScheduler.Action() {
                     public void onStart() {
                        if (head.readyToAttack()) {
                           RoyalBossEntity.this.triggerAnim(head.slot().controllerName(), "shoot");
                        }

                        RoyalBossEntity.this.playRoyalSound(RoyalBossEntity.this.royalBeamStartSound(head), 0.8F);
                     }

                     public void onWindup(int elapsedTicks, int remainingTicks) {
                        if (target.isAlive() && target.level() == level && elapsedTicks % 2 == 0) {
                           RoyalBossEntity.this.sendRoyalExcavationTelegraph(level, target);
                        }

                     }

                     public void onActive(int elapsedTicks) {
                        RoyalBossEntity.this.performRoyalExcavation(level, target);
                     }
                  })) {
                     this.royalConcealedTicks = 0;
                  }

                  return;
               }

               return;
            }

            this.royalConcealedTicks = 0;
            return;
         }
      }

   }

   private boolean royalCanSeeTarget(LivingEntity target) {
      Vec3 targetEye = target.getEyePosition();
      if (this.clearRoyalSightLine(this.getEyePosition(), targetEye)) {
         return true;
      } else {
         for(RoyalHead head : this.heads) {
            if (this.clearRoyalSightLine(this.headAnchor(head), targetEye)) {
               return true;
            }
         }

         return false;
      }
   }

   private boolean clearRoyalSightLine(Vec3 from, Vec3 to) {
      return this.level().clip(new ClipContext(from, to, Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, this)).getType() == Type.MISS;
   }

   private void sendRoyalExcavationTelegraph(ServerLevel level, LivingEntity target) {
      Vec3 origin = this.headAnchor(this.heads[RoyalHead.Slot.CENTER.ordinal()]);
      Vec3 targetCenter = target.position().add(0.0D, (double)target.getBbHeight() * 0.5D, 0.0D);
      Vec3 line = targetCenter.subtract(origin);
      double length = line.length();
      if (length > 0.001D) {
         Vec3 direction = line.scale(1.0D / length);

         for(double walked = 0.0D; walked <= length; walked += 2.0D) {
            Vec3 point = origin.add(direction.scale(walked));
            level.sendParticles(this.royalParticle(ParticleTypes.ELECTRIC_SPARK), point.x, point.y, point.z, 1, 0.05D, 0.05D, 0.05D, 0.0D);
         }
      }

      for(int index = 0; index < 20; ++index) {
         double angle = (double)(((float)Math.PI * 2F) * (float)index) / 20.0D;
         level.sendParticles(this.royalParticle(ParticleTypes.END_ROD), targetCenter.x + Math.cos(angle) * 2.5D, targetCenter.y, targetCenter.z + Math.sin(angle) * 2.5D, 1, 0.0D, 0.0D, 0.0D, 0.0D);
      }

   }

   private void performRoyalExcavation(ServerLevel level, LivingEntity target) {
      if (target.isAlive() && target.level() == level) {
         Vec3 targetCenter = target.position().add(0.0D, (double)target.getBbHeight() * 0.5D, 0.0D);
         Vec3 origin = this.headAnchor(this.heads[RoyalHead.Slot.CENTER.ordinal()]);
         Vec3 toward = origin.subtract(targetCenter);
         double length = toward.length();
         Vec3 direction = length > 1.0E-4D ? toward.scale(1.0D / length) : Vec3.ZERO;
         double depth = Math.min(length, 10.0D);

         for(double step = 1.5D; step <= depth; step += 2.5D) {
            Vec3 center = targetCenter.add(direction.scale(step));
            if (!this.isGlimmerEcho()) {
               RoyalBlockDestruction.destroySphere(level, this, center, 2.5D, 20, 60.0D, 0.1F);
            }

            level.sendParticles(this.royalParticle(ParticleTypes.EXPLOSION), center.x, center.y, center.z, 1, 0.4D, 0.4D, 0.4D, 0.0D);
         }

         level.playSound((Player)null, targetCenter.x, targetCenter.y, targetCenter.z, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2.0F, 0.7F);
         if (!this.royalCanSeeTarget(target)) {
            target.hurt(this.damageSources().indirectMagic(this, this), this.scaleRoyalDamage(5.0D));
         }

      }
   }

   final @Nullable Vec3 royalFacingPoint() {
      if (!this.level().isClientSide && !this.isDeadOrDying() && this.phaseTransitionTicks <= 0 && !GravityApi.isGravityInverted(this)) {
         LivingEntity target = this.getTarget();
         return target != null && target.isAlive() && this.canAttack(target) && this.royalShouldFaceTarget(target) ? target.position() : null;
      } else {
         return null;
      }
   }

   final void turnRoyalBodyToward(Vec3 point) {
      double dx = point.x - this.getX();
      double dz = point.z - this.getZ();
      if (!(dx * dx + dz * dz < 1.0E-4D)) {
         float desiredYaw = (float)(Mth.atan2(dz, dx) * (double)(180F / (float)Math.PI)) - 90.0F;
         float turn = Mth.clamp(Mth.wrapDegrees(desiredYaw - this.getYRot()), -6.0F, 6.0F);
         this.setYRot(this.getYRot() + turn);
         this.yBodyRot = this.getYRot();
      }
   }

   private static void applyRelativeInput(Mob mob, double dx, double dz, float speed) {
      double length = Math.sqrt(dx * dx + dz * dz);
      double yaw = (double)(mob.getYRot() * ((float)Math.PI / 180F));
      double nx = dx / length;
      double nz = dz / length;
      float forward = (float)(-nx * Math.sin(yaw) + nz * Math.cos(yaw));
      float strafe = (float)(nx * Math.cos(yaw) + nz * Math.sin(yaw));
      mob.setSpeed(speed);
      mob.setZza(forward * speed);
      mob.setXxa(strafe * speed);
   }

   protected double combatStandoffDistance() {
      return Math.max((double)this.getBbWidth() * 0.55D, 27.375D - this.biteReach() * 0.65D + 1.0D);
   }

   private void tickCombatLocomotionMode(LivingEntity target) {
      if (this.isFlyingBoss() && !this.managesOwnCombatLocomotion()) {
         boolean inverted = GravityApi.isGravityInverted(this);
         double groundY = this.groundYBelow(this.getX(), this.getZ());
         if (this.landingForCombat) {
            if (target.onGround() && ++this.landingForCombatTicks <= 120) {
               if (this.onGround() || !inverted && this.getY() <= groundY + 1.0D) {
                  this.landingForCombat = false;
                  this.setRoyalFlying(false);
                  this.locomotionDecisionTicks = 100 + this.random.nextInt(100);
               }
            } else {
               this.landingForCombat = false;
               this.landingForCombatTicks = 0;
               this.locomotionDecisionTicks = 60;
            }

         } else if (--this.locomotionDecisionTicks <= 0) {
            if (this.isRoyalFlying()) {
               this.locomotionDecisionTicks = 60 + this.random.nextInt(80);
               if (target.onGround() && this.random.nextDouble() < this.groundCombatBias()) {
                  this.landingForCombat = true;
                  this.landingForCombatTicks = 0;
               }
            } else if (target.onGround() && !(this.random.nextDouble() >= this.groundCombatBias())) {
               this.locomotionDecisionTicks = 80 + this.random.nextInt(80);
            } else {
               this.setRoyalFlying(true);
               this.setDeltaMovement(this.getDeltaMovement().add(0.0D, 0.35D, 0.0D));
               this.locomotionDecisionTicks = 80 + this.random.nextInt(100);
            }

         }
      }
   }

   public boolean isRoyalFlying() {
      return this.isFlyingBoss() && this.entityData.get(ROYAL_FLYING);
   }

   protected final void setRoyalFlying(boolean flying) {
      if (this.entityData.get(ROYAL_FLYING) != flying) {
         this.navigation.stop();
         this.entityData.set(ROYAL_FLYING, flying);
         this.moveControl = (MoveControl)(flying ? this.flyingMoveControl : this.groundMoveControl);
         this.navigation = flying ? this.flyingNavigation : this.groundNavigation;
         this.setNoGravity(flying && !GravityApi.isGravityInverted(this));
      }
   }

   protected double groundYBelow(double x, double z) {
      return this.groundYBelow(x, z, this.getY() + 1.0D);
   }

   protected double groundYBelow(double x, double z, double referenceY) {
      Level level = this.level();
      int blockX = Mth.floor(x);
      int blockZ = Mth.floor(z);
      int surface = level.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, blockX, blockZ);
      int startY = Mth.floor(referenceY);
      if (startY >= surface) {
         return (double)surface;
      } else {
         BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos(blockX, startY, blockZ);
         if (this.isRoyalGroundBlock(level, cursor)) {
            int top = Math.min(surface, startY + 24);

            for(int y = startY + 1; y <= top; ++y) {
               cursor.setY(y);
               if (!this.isRoyalGroundBlock(level, cursor)) {
                  return (double)y;
               }
            }

            return (double)surface;
         } else {
            int bottom = Math.max(level.getMinBuildHeight(), startY - 48);

            for(int y = startY - 1; y >= bottom; --y) {
               cursor.setY(y);
               if (this.isRoyalGroundBlock(level, cursor)) {
                  return (double)(y + 1);
               }
            }

            return (double)bottom;
         }
      }
   }

   protected double ceilingYAbove(double x, double z, double referenceY) {
      Level level = this.level();
      BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos(Mth.floor(x), Mth.floor(referenceY), Mth.floor(z));
      int startY = cursor.getY();
      int top = Math.min(level.getMaxBuildHeight() - 1, startY + 48);

      for(int y = startY; y <= top; ++y) {
         cursor.setY(y);
         if (this.isRoyalGroundBlock(level, cursor)) {
            return (double)y;
         }
      }

      return (double)top;
   }

   private boolean isRoyalGroundBlock(Level level, BlockPos pos) {
      BlockState state = level.getBlockState(pos);
      if (!state.isAir() && !state.is(BlockTags.LEAVES)) {
         return !state.getFluidState().isEmpty() || !state.getCollisionShape(level, pos).isEmpty();
      } else {
         return false;
      }
   }

   private void tickFlyingAltitude() {
      if (!GravityApi.isGravityInverted(this)) {
         if (this.onGround()) {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0D, 0.2D, 0.0D));
         }

         if (!this.ignoresRoyalAltitudeCeiling()) {
            double groundY = this.groundYBelow(this.getX(), this.getZ());
            double ceiling = groundY + 24.0D;
            LivingEntity target = this.getTarget();
            if (target != null && target.isAlive()) {
               ceiling = Math.max(ceiling, target.getY() + 8.0D);
            }

            if (this.getY() > ceiling) {
               double desiredY = groundY + 6.0D;
               this.getMoveControl().setWantedPosition(this.getX(), desiredY, this.getZ(), 1.0D);
               Vec3 delta = this.getDeltaMovement();
               if (delta.y > -0.1D) {
                  this.setDeltaMovement(delta.x, Math.max(-0.5D, delta.y - 0.1D), delta.z);
               }
            }

         }
      }
   }

   private boolean isFightingRoyalRival() {
      return this.getTarget() instanceof RoyalBossEntity;
   }

   private void tickBodyCrush() {
      if (!this.isGlimmerEcho()) {
         Level horizontalMovement$t = this.level();
         if (horizontalMovement$t instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)horizontalMovement$t;
            if (this.tickCount % (this.isFightingRoyalRival() ? 20 : 10) == 0) {
               Vec3 horizontalMovement = this.getDeltaMovement().multiply(1.0D, 0.0D, 1.0D);
               boolean moving = horizontalMovement.lengthSqr() >= 0.0016D;
               if (!moving && !this.horizontalCollision) {
                  return;
               }

               Vec3 forward;
               if (moving) {
                  forward = horizontalMovement.normalize();
               } else {
                  Vec3 toWanted = new Vec3(this.getMoveControl().getWantedX() - this.getX(), 0.0D, this.getMoveControl().getWantedZ() - this.getZ());
                  if (toWanted.lengthSqr() > 1.0E-4D) {
                     forward = toWanted.normalize();
                  } else {
                     double yaw = (double)(this.yBodyRot * ((float)Math.PI / 180F));
                     forward = new Vec3(-Math.sin(yaw), 0.0D, Math.cos(yaw));
                  }
               }

               Vec3 center = new Vec3(this.getX() + forward.x * (double)this.getBbWidth() * 0.45D, this.getY() + (this.isRoyalFlying() ? 0.0D : 1.0D), this.getZ() + forward.z * (double)this.getBbWidth() * 0.45D);
               RoyalBlockDestruction.destroySphere(serverLevel, this, center, 3.5D, 24, 60.0D, 0.1F);
               return;
            }
         }
      }

   }

   private void startBite(final RoyalHead head, RoyalBossEntity.Phase phase) {
      int cooldown = this.biteCooldownTicks(phase);
      if (this.beginRoyalAttack("bite_" + head.slot().name(), this.headLane(head), cooldown, 12, 1, 4, new RoyalAttackScheduler.Action() {
         public void onStart() {
            RoyalBossEntity.this.triggerAnim(head.slot().controllerName(), "bite");
            RoyalBossEntity.this.playRoyalSound(RoyalBossEntity.this.royalBiteSound(), 0.9F + RoyalBossEntity.this.random.nextFloat() * 0.2F);
         }

         public void onActive(int elapsedTicks) {
            RoyalBossEntity.this.applyBiteHit(head);
         }
      })) {
         ;
      }
   }

   protected RoyalAttackLane headLane(RoyalHead head) {
      RoyalAttackLane var10000;
      switch (head.slot()) {
         case LEFT:
            var10000 = RoyalAttackLane.LEFT_HEAD;
            break;
         case CENTER:
            var10000 = RoyalAttackLane.CENTER_HEAD;
            break;
         case RIGHT:
            var10000 = RoyalAttackLane.RIGHT_HEAD;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      return var10000;
   }

   protected RoyalAttackLane beamLane() {
      return RoyalAttackLane.BODY;
   }

   protected boolean beginRoyalAttack(String id, RoyalAttackLane lane, int cooldownTicks, int activeTicks) {
      return this.attackScheduler.start(id, lane, this.scaledRoyalCooldown(cooldownTicks), activeTicks);
   }

   protected boolean beginRoyalAttack(String id, RoyalAttackLane lane, int cooldownTicks, int windupTicks, int activeTicks, int recoveryTicks, RoyalAttackScheduler.Action action) {
      int protectedRecovery = recoveryTicks;
      if (lane == RoyalAttackLane.LEFT_HEAD || lane == RoyalAttackLane.CENTER_HEAD || lane == RoyalAttackLane.RIGHT_HEAD) {
         protectedRecovery = Math.max(recoveryTicks, 25 - Math.max(0, windupTicks) - Math.max(1, activeTicks));
      }

      return this.attackScheduler.start(id, lane, this.scaledRoyalCooldown(cooldownTicks), windupTicks, activeTicks, protectedRecovery, action);
   }

   protected int animationRecovery(int animationTicks, int windupTicks, int activeTicks, int recoveryTicks) {
      return Math.max(recoveryTicks, animationTicks - Math.max(0, windupTicks) - Math.max(1, activeTicks));
   }

   private void applyBiteHit(RoyalHead head) {
      if (!this.level().isClientSide) {
         Vec3 anchor = this.headAnchor(head);
         double reach = this.biteReach();
         float damage = (float)((double)this.royalAttackDamage() * this.biteDamageMultiplier());
         DamageSource damageSource = this.damageSources().mobAttack(this);
         AABB box = (new AABB(anchor, anchor)).inflate(reach);

         for(LivingEntity living : this.level().getEntitiesOfClass(LivingEntity.class, box, (entity) -> entity.isAlive() && entity != this)) {
            if (this.canDamageWithRoyalAttack(living) && !(living.position().distanceToSqr(anchor) > reach * reach) && living.hurt(damageSource, damage)) {
               Vec3 push = living.position().subtract(anchor).multiply(1.0D, 0.0D, 1.0D);
               if (push.lengthSqr() < 1.0E-4D) {
                  push = this.getViewVector(1.0F).multiply(1.0D, 0.0D, 1.0D);
               }

               push = push.normalize().scale(1.4D);
               living.push(push.x, 0.42D, push.z);
               living.hurtMarked = true;
            }
         }

      }
   }

   private boolean headWithinBiteReach(RoyalHead head, LivingEntity target) {
      Vec3 anchor = this.headAnchor(head);
      double reach = this.biteReach() + (double)target.getBbWidth();
      return target.position().distanceToSqr(anchor) <= reach * reach;
   }

   private double biteReach() {
      return AntarchySettings.royalBossBiteReach();
   }

   protected Vec3 headAnchor(RoyalHead head) {
      int partIndex = head.slot().partIndex();
      Entity[] parts = this.multipartParts;
      if (parts != null && partIndex < parts.length && parts[partIndex] != null) {
         Entity part = parts[partIndex];
         return part.position().add(0.0D, (double)part.getBbHeight() * 0.5D, 0.0D);
      } else {
         MultipartPartDefinition spec = RoyalBossMultipartLayout.INSTANCE.parts()[partIndex];
         double yaw = (double)(this.yBodyRot * ((float)Math.PI / 180F));
         Vec3 forward = new Vec3(-Math.sin(yaw), 0.0D, Math.cos(yaw));
         Vec3 right = new Vec3(forward.z, 0.0D, -forward.x);
         Vec3 localOffset = new Vec3(forward.x * spec.forwardOffset() + right.x * spec.lateralOffset(), spec.yOffset(), forward.z * spec.forwardOffset() + right.z * spec.lateralOffset());
         return this.position().add(GravityRotationUtil.vecPlayerToWorld(localOffset, GravityApi.getGravityDirection(this)));
      }
   }

   protected Vec3 beamAnchor(RoyalHead head) {
      return this.beamAnchor(head.slot(), this.getX(), this.getY(), this.getZ(), this.getYRot());
   }

   protected Vec3 beamDirection(RoyalHead head) {
      float yaw = this.getYRot() * ((float)Math.PI / 180F);
      double pitch = this.royalBeamPitch(head);
      double horizontal = Math.cos(pitch);
      Vec3 localDirection = new Vec3(-Math.sin((double)yaw) * horizontal, Math.sin(pitch), Math.cos((double)yaw) * horizontal);
      return GravityRotationUtil.vecPlayerToWorld(localDirection, GravityApi.getGravityDirection(this)).normalize();
   }

   private double royalBeamPitch(RoyalHead head) {
      if (this.level().isClientSide) {
         return 0.0D;
      } else {
         LivingEntity target = head.target(this.level());
         if (target == null) {
            return 0.0D;
         } else {
            Vec3 local = GravityRotationUtil.vecWorldToPlayer(target.getEyePosition().subtract(this.beamAnchor(head)), GravityApi.getGravityDirection(this));
            double horizontal = Math.sqrt(local.x * local.x + local.z * local.z);
            return horizontal < 0.001D ? 0.0D : Mth.clamp(Math.atan2(local.y, horizontal), -MAX_BEAM_PITCH, MAX_BEAM_PITCH);
         }
      }
   }

   protected boolean targetInBeamLine(RoyalHead head, LivingEntity target) {
      Vec3 origin = this.beamAnchor(head);
      Vec3 direction = this.beamDirection(head);
      Vec3 toTarget = target.getEyePosition().subtract(origin);
      double forwardDistance = toTarget.dot(direction);
      if (forwardDistance <= 0.0D) {
         return false;
      } else {
         Vec3 perpendicular = toTarget.subtract(direction.scale(forwardDistance));
         double tolerance = Math.max(1.5D, (double)target.getBbWidth() * 1.5D);
         return perpendicular.lengthSqr() <= tolerance * tolerance;
      }
   }

   private Vec3 beamAnchor(RoyalHead.Slot slot, double x, double y, double z, float yaw) {
      double yawRadians = (double)(yaw * ((float)Math.PI / 180F));
      Vec3 forward = new Vec3(-Math.sin(yawRadians), 0.0D, Math.cos(yawRadians));
      Vec3 right = new Vec3(forward.z, 0.0D, -forward.x);
      double var10000;
      switch (slot) {
         case LEFT:
            var10000 = -2.625D;
            break;
         case CENTER:
            var10000 = 0.0D;
            break;
         case RIGHT:
            var10000 = 2.625D;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      double lateral = var10000;
      double vertical = slot == RoyalHead.Slot.CENTER ? 11.5D : 10.25D;
      Vec3 localOffset = new Vec3(forward.x * 27.375D + right.x * lateral, vertical, forward.z * 27.375D + right.z * lateral);
      return (new Vec3(x, y, z)).add(GravityRotationUtil.vecPlayerToWorld(localOffset, GravityApi.getGravityDirection(this)));
   }

   protected double royalBeamMinimumRange() {
      return AntarchySettings.queenBeamMinimumRange();
   }

   protected RoyalHead royalHead(RoyalHead.Slot slot) {
      return this.heads[slot.ordinal()];
   }

   public void die(DamageSource damageSource) {
      if (!this.level().isClientSide) {
         for(RoyalAttackLane lane : RoyalAttackLane.values()) {
            this.attackScheduler.cancel(lane);
         }

         this.stopTriggeredAnimation("wing_action", (String)null);
         this.stopTriggeredAnimation("head_left", (String)null);
         this.stopTriggeredAnimation("head_center", (String)null);
         this.stopTriggeredAnimation("head_right", (String)null);
         this.stopTriggeredAnimation("body_action", (String)null);

         for(RoyalHead head : this.heads) {
            head.reset();
         }

         for(BeamController controller : this.beamControllers) {
            controller.stop();
         }

         this.setFiringRoyalBeam(false);

         for(RoyalHead head : this.heads) {
            this.stopRoyalBeam(head);
         }

         this.setRoyalFlying(false);
         this.getNavigation().stop();
         this.setDeltaMovement(Vec3.ZERO);
         this.setXRot(0.0F);
         this.setYHeadRot(this.getYRot());
         this.yBodyRot = this.getYRot();
      }

      super.die(damageSource);
   }

   public @Nullable ItemEntity spawnAtLocation(ItemStack stack, float offsetY) {
      if (!stack.isEmpty() && !this.level().isClientSide) {
         double spread = (double)this.getBbWidth() * 0.6D;
         double height = 20.0D + this.random.nextDouble() * 10.0D;
         ItemEntity itemEntity = new ItemEntity(this.level(), this.getX() + (this.random.nextDouble() - 0.5D) * spread, this.getY() + height, this.getZ() + (this.random.nextDouble() - 0.5D) * spread, stack);
         itemEntity.setDeltaMovement((this.random.nextDouble() - 0.5D) * 0.12D, -0.2D - this.random.nextDouble() * 0.15D, (this.random.nextDouble() - 0.5D) * 0.12D);
         itemEntity.setDefaultPickUpDelay();
         this.level().addFreshEntity(itemEntity);
         return itemEntity;
      } else {
         return null;
      }
   }

   protected void tickDeath() {
      ++this.deathTime;
      this.setNoGravity(false);
      this.setXRot(0.0F);
      this.setYHeadRot(this.getYRot());
      this.yBodyRot = this.getYRot();
      Vec3 movement = this.getDeltaMovement();
      if (this.onGround()) {
         this.setDeltaMovement(movement.x * 0.6D, 0.0D, movement.z * 0.6D);
      } else {
         this.setDeltaMovement(movement.x * 0.8D, Math.min(-0.12D, movement.y), movement.z * 0.8D);
      }

      if (this.deathTime == 20 && !this.level().isClientSide()) {
         this.level().broadcastEntityEvent(this, (byte)60);
      }

      if (this.deathTime >= 60) {
         this.remove(RemovalReason.KILLED);
      }

   }

   public void startSeenByPlayer(ServerPlayer player) {
      super.startSeenByPlayer(player);
      this.bossEvent.addPlayer(player);
   }

   public void stopSeenByPlayer(ServerPlayer player) {
      super.stopSeenByPlayer(player);
      this.bossEvent.removePlayer(player);
   }

   public boolean hurt(DamageSource source, float amount) {
      if (source.is(DamageTypes.GENERIC_KILL)) {
         return super.hurt(source, amount);
      } else {
         float cap = (float)AntarchySettings.royalBossMaxSingleHitDamage();
         float cappedAmount = amount <= cap ? amount : cap + (amount - cap) * (float)AntarchySettings.royalBossHitOverflowRate();
         boolean hurt = super.hurt(source, cappedAmount);
         if (hurt && !this.level().isClientSide) {
            Entity var7 = source.getEntity();
            if (var7 instanceof LivingEntity) {
               LivingEntity attacker = (LivingEntity)var7;
               if (attacker != this) {
                  this.retaliationAttackerId = attacker.getUUID();
                  this.retaliationHitTime = this.level().getGameTime();
                  this.retaliationHitWasDistant = attacker.distanceToSqr(this) > 9216.0D;
               }
            }
         }

         return hurt;
      }
   }

   public boolean canBeAffected(MobEffectInstance effectInstance) {
      return effectInstance.getEffect() == AntarchyObjects.INVERTED_EFFECT.get() ? ThoraxisUndersideManager.isThoraxis(this.level()) : super.canBeAffected(effectInstance);
   }

   public boolean isRoyalAccelerated() {
      return this.entityData.get(ACCELERATED);
   }

   public void setRoyalAccelerated(boolean accelerated) {
      this.entityData.set(ACCELERATED, accelerated);
   }

   public boolean isFiringRoyalBeam() {
      for(RoyalHead.Slot slot : RoyalHead.Slot.values()) {
         if (this.isFiringRoyalBeam(slot)) {
            return true;
         }
      }

      return false;
   }

   public void setFiringRoyalBeam(boolean firing) {
   }

   public BeamController beamController() {
      return this.beamControllers[0];
   }

   public void setRoyalBeamEndPosition(@Nullable Vec3 position) {
      this.setRoyalBeamEndPosition(RoyalHead.Slot.CENTER, position);
   }

   public void setRoyalBeamEndPosition(RoyalHead.Slot slot, @Nullable Vec3 position) {
      int index = slot.ordinal();
      this.entityData.set(BEAM_ACTIVE[index], position != null || this.beamControllers[index].isFiring());
      if (position != null) {
         this.entityData.set(BEAM_END_X[index], (float)position.x);
         this.entityData.set(BEAM_END_Y[index], (float)position.y);
         this.entityData.set(BEAM_END_Z[index], (float)position.z);
      }

   }

   public @Nullable Vec3 getRoyalBeamEndPosition() {
      return this.getRoyalBeamEndPosition(RoyalHead.Slot.CENTER);
   }

   public Vec3 getRoyalBeamShootFrom(float partialTicks) {
      return this.getRoyalBeamShootFrom(RoyalHead.Slot.CENTER, partialTicks);
   }

   public Vec3 getRoyalBeamShootFrom(RoyalHead.Slot slot, float partialTicks) {
      double x = Mth.lerp((double)partialTicks, this.xo, this.getX());
      double y = Mth.lerp((double)partialTicks, this.yo, this.getY());
      double z = Mth.lerp((double)partialTicks, this.zo, this.getZ());
      float yaw = Mth.rotLerp(partialTicks, this.yRotO, this.getYRot());
      return this.beamAnchor(slot, x, y, z, yaw);
   }

   public RoyalBeamElement getRoyalBeamElement() {
      return this.getRoyalBeamElement(RoyalHead.Slot.CENTER);
   }

   public RoyalBeamElement getRoyalBeamElement(RoyalHead.Slot slot) {
      int ordinal = this.entityData.get(BEAM_ELEMENT[slot.ordinal()]);
      return ordinal >= 0 && ordinal < RoyalBeamElement.values().length ? RoyalBeamElement.values()[ordinal] : RoyalBeamElement.GENERIC;
   }

   public boolean isFiringRoyalBeam(RoyalHead.Slot slot) {
      return this.entityData.get(BEAM_ACTIVE[slot.ordinal()]);
   }

   public @Nullable Vec3 getRoyalBeamEndPosition(RoyalHead.Slot slot) {
      int index = slot.ordinal();
      return !this.entityData.get(BEAM_ACTIVE[index]) ? null : new Vec3((double)((Float)this.entityData.get(BEAM_END_X[index])).floatValue(), (double)((Float)this.entityData.get(BEAM_END_Y[index])).floatValue(), (double)((Float)this.entityData.get(BEAM_END_Z[index])).floatValue());
   }

   @Nullable
   public RoyalHead.@Nullable Slot getRoyalBeamHeadSlot() {
      for(RoyalHead.Slot slot : RoyalHead.Slot.values()) {
         if (this.isFiringRoyalBeam(slot)) {
            return slot;
         }
      }

      return null;
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{new AnimationController(this, "locomotion", 4, this::locomotionPredicate)});
      controllers.add(new AnimationController[]{(new AnimationController(this, "wing_action", 0, RoyalBossEntity::headIdle)).triggerableAnim("wing_gust", RawAnimation.begin().thenPlay("wing_gust"))});
      controllers.add(new AnimationController[]{(new AnimationController(this, "head_left", 0, RoyalBossEntity::headIdle)).triggerableAnim("bite", RawAnimation.begin().thenPlay("bite_3")).triggerableAnim("shoot", RawAnimation.begin().thenPlay("shoot_3"))});
      controllers.add(new AnimationController[]{(new AnimationController(this, "head_center", 0, RoyalBossEntity::headIdle)).triggerableAnim("bite", RawAnimation.begin().thenPlay("bite_1")).triggerableAnim("shoot", RawAnimation.begin().thenPlay("shoot_1"))});
      controllers.add(new AnimationController[]{(new AnimationController(this, "head_right", 0, RoyalBossEntity::headIdle)).triggerableAnim("bite", RawAnimation.begin().thenPlay("bite_2")).triggerableAnim("shoot", RawAnimation.begin().thenPlay("shoot_2"))});
      controllers.add(new AnimationController[]{(new AnimationController(this, "body_action", 0, this::bodyActionPredicate)).triggerableAnim("stomp", RawAnimation.begin().thenPlay("stomp")).triggerableAnim("minion_spawn", RawAnimation.begin().thenPlay("minion_spawn"))});
   }

   private PlayState locomotionPredicate(AnimationState<RoyalBossEntity> state) {
      if (this.isDeadOrDying()) {
         return PlayState.STOP;
      } else {
         if (this.isRoyalFlying()) {
            state.setAndContinue(FLY_ANIM);
         } else if (state.isMoving()) {
            state.setAndContinue(WALK_ANIM);
         } else {
            state.setAndContinue(IDLE_ANIM);
         }

         return PlayState.CONTINUE;
      }
   }

   private PlayState bodyActionPredicate(AnimationState<RoyalBossEntity> state) {
      return this.isDeadOrDying() ? state.setAndContinue(DEATH_ANIM) : PlayState.STOP;
   }

   private static PlayState headIdle(AnimationState<RoyalBossEntity> state) {
      return PlayState.STOP;
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putBoolean("RoyalFlying", this.isRoyalFlying());
      tag.putBoolean("RoyalScalingInitialized", this.multiplayerScalingInitialized);
      tag.putInt("RoyalScalingParticipants", this.encounterParticipants.size());
      tag.putDouble("RoyalDamageMultiplier", this.royalDamageMultiplier);
      tag.putBoolean("GlimmerEcho", this.isGlimmerEcho());
      tag.putBoolean("GlimmerHealthApplied", this.glimmerHealthApplied);
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.setRoyalFlying(!tag.contains("RoyalFlying") || tag.getBoolean("RoyalFlying"));
      this.multiplayerScalingInitialized = tag.getBoolean("RoyalScalingInitialized");
      this.royalDamageMultiplier = Math.max(1.0D, tag.getDouble("RoyalDamageMultiplier"));
      if (tag.contains("RoyalScalingParticipants")) {
         int count = Math.max(1, tag.getInt("RoyalScalingParticipants"));

         for(int i = 0; i < count; ++i) {
            this.encounterParticipants.add(new UUID(0L, (long)i + 1L));
         }
      }

      this.applyRoyalDamageModifier();
      this.glimmerHealthApplied = tag.getBoolean("GlimmerHealthApplied");
      this.setGlimmerEcho(tag.getBoolean("GlimmerEcho"));
   }

   public float scaleBeamDamage(float damage) {
      return this.scaleRoyalDamage((double)damage);
   }

   public boolean canBeamDamage(LivingEntity target) {
      return this.canDamageWithRoyalAttack(target);
   }

   public float scaleRoyalDamage(double damage) {
      return (float)(damage * this.royalDamageMultiplier * (double)this.glimmerEchoDamageMultiplier());
   }

   private void applyRoyalDamageModifier() {
      AttributeInstance attackDamage = this.getAttribute(Attributes.ATTACK_DAMAGE);
      if (attackDamage != null && !(this.royalDamageMultiplier <= 1.0D) && attackDamage.getModifier(MULTIPLAYER_DAMAGE_UUID) == null) {
         attackDamage.addPermanentModifier(new AttributeModifier(MULTIPLAYER_DAMAGE_UUID, MULTIPLAYER_DAMAGE_ID.toString(), this.royalDamageMultiplier - 1.0D, Operation.MULTIPLY_BASE));
      }
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.geoCache;
   }

   private static record CachedFluidCheck(boolean inFluid, double height) {
   }

   public static enum Phase {
      ONE(1, 1.0F),
      TWO(2, 0.72F),
      THREE(3, 0.48F);

      private final int maxConcurrentHeadAttacks;
      private final float cooldownScale;

      private Phase(int maxConcurrentHeadAttacks, float cooldownScale) {
         this.maxConcurrentHeadAttacks = maxConcurrentHeadAttacks;
         this.cooldownScale = cooldownScale;
      }

      public int maxConcurrentHeadAttacks() {
         return this.maxConcurrentHeadAttacks;
      }

      public float cooldownScale() {
         return this.cooldownScale;
      }
   }

   private static final class RoyalFlyingMoveControl extends FlyingMoveControl {
      private final RoyalBossEntity boss;
      private final int maxPitchTurn;

      private RoyalFlyingMoveControl(RoyalBossEntity boss, int maxTurn) {
         super(boss, maxTurn, true);
         this.boss = boss;
         this.maxPitchTurn = maxTurn;
      }

      public void setWantedPosition(double x, double y, double z, double speed) {
         super.setWantedPosition(x, y, z, speed);
         this.boss.markRoyalMoveRequested();
      }

      public void tick() {
         Vec3 facing = this.boss.royalFacingPoint();
         if (facing == null) {
            super.tick();
         } else if (this.operation != net.minecraft.world.entity.ai.control.MoveControl.Operation.MOVE_TO) {
            super.tick();
            this.mob.setXxa(0.0F);
            this.boss.turnRoyalBodyToward(facing);
         } else {
            this.operation = net.minecraft.world.entity.ai.control.MoveControl.Operation.WAIT;
            this.mob.setNoGravity(true);
            double dx = this.wantedX - this.mob.getX();
            double dy = this.wantedY - this.mob.getY();
            double dz = this.wantedZ - this.mob.getZ();
            this.boss.turnRoyalBodyToward(facing);
            if (dx * dx + dy * dy + dz * dz < 2.5E-7D) {
               this.mob.setYya(0.0F);
               this.mob.setZza(0.0F);
               this.mob.setXxa(0.0F);
            } else {
               float speed = (float)(this.speedModifier * this.mob.getAttributeValue(this.mob.onGround() ? Attributes.MOVEMENT_SPEED : Attributes.FLYING_SPEED));
               double horizontal = Math.sqrt(dx * dx + dz * dz);
               if (horizontal > 1.0E-5D) {
                  RoyalBossEntity.applyRelativeInput(this.mob, dx, dz, speed);
               } else {
                  this.mob.setSpeed(speed);
                  this.mob.setZza(0.0F);
                  this.mob.setXxa(0.0F);
               }

               float pitch = (float)(-(Mth.atan2(dy, horizontal) * (double)(180F / (float)Math.PI)));
               this.mob.setXRot(this.rotlerp(this.mob.getXRot(), pitch, (float)this.maxPitchTurn));
               this.mob.setYya(dy > 0.0D ? speed : -speed);
            }
         }
      }
   }

   private static final class RoyalGroundMoveControl extends MoveControl {
      private final RoyalBossEntity boss;

      private RoyalGroundMoveControl(RoyalBossEntity boss) {
         super(boss);
         this.boss = boss;
      }

      public void setWantedPosition(double x, double y, double z, double speed) {
         super.setWantedPosition(x, y, z, speed);
         this.boss.markRoyalMoveRequested();
      }

      public void tick() {
         Vec3 facing = this.boss.royalFacingPoint();
         if (facing == null) {
            super.tick();
         } else if (this.operation != net.minecraft.world.entity.ai.control.MoveControl.Operation.MOVE_TO) {
            boolean waiting = this.operation == net.minecraft.world.entity.ai.control.MoveControl.Operation.WAIT;
            super.tick();
            if (waiting) {
               this.mob.setXxa(0.0F);
            }

            this.boss.turnRoyalBodyToward(facing);
         } else {
            this.operation = net.minecraft.world.entity.ai.control.MoveControl.Operation.WAIT;
            double dx = this.wantedX - this.mob.getX();
            double dy = this.wantedY - this.mob.getY();
            double dz = this.wantedZ - this.mob.getZ();
            double horizontalSqr = dx * dx + dz * dz;
            this.boss.turnRoyalBodyToward(facing);
            if (horizontalSqr < 2.5E-7D) {
               this.mob.setZza(0.0F);
               this.mob.setXxa(0.0F);
            } else {
               float speed = (float)(this.speedModifier * this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED));
               RoyalBossEntity.applyRelativeInput(this.mob, dx, dz, speed);
               if (dy > (double)this.mob.maxUpStep() && horizontalSqr < (double)Math.max(1.0F, this.mob.getBbWidth())) {
                  this.mob.getJumpControl().jump();
                  this.operation = net.minecraft.world.entity.ai.control.MoveControl.Operation.JUMPING;
               }

            }
         }
      }
   }

   protected final class RoyalRetaliationTargetGoal extends HurtByTargetGoal {
      protected RoyalRetaliationTargetGoal() {
         super(RoyalBossEntity.this, new Class[0]);
      }

      public boolean canUse() {
         LivingEntity attacker = RoyalBossEntity.this.getLastHurtByMob();
         return attacker != null && RoyalBossEntity.this.acceptsRetaliationFrom(attacker) && super.canUse();
      }

      protected double getFollowDistance() {
         return Math.max(super.getFollowDistance(), 384.0D);
      }

      public void start() {
         super.start();
         this.setUnseenMemoryTicks(400);
      }

      public boolean canContinueToUse() {
         LivingEntity target = RoyalBossEntity.this.getTarget();
         if (target != null && target.isAlive() && target.level() == RoyalBossEntity.this.level() && RoyalBossEntity.this.canAttack(target) && target.distanceToSqr(RoyalBossEntity.this) <= 147456.0D && RoyalBossEntity.this.ticksSinceRetaliationHit(target) <= 600L) {
            return true;
         } else if (!super.canContinueToUse()) {
            return false;
         } else {
            target = RoyalBossEntity.this.getTarget();
            if (target == null) {
               return false;
            } else {
               double followRange = super.getFollowDistance();
               return target.distanceToSqr(RoyalBossEntity.this) <= followRange * followRange;
            }
         }
      }
   }
}
