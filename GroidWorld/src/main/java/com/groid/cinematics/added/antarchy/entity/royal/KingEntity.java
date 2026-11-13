package com.groid.cinematics.added.antarchy.entity.royal;

import com.groid.cinematics.added.antarchy.config.AntarchySettings;
import com.groid.cinematics.added.antarchy.AntarchyObjects;
import com.groid.cinematics.added.antarchy.AntarchySoundEvents;
import com.groid.cinematics.added.antarchy.effect.RoyalEffectEligibility;
import com.groid.cinematics.added.antarchy.effect.RoyalEffectHooks;
import com.groid.cinematics.added.antarchy.entity.royal.attack.RoyalAttackLane;
import com.groid.cinematics.added.antarchy.entity.royal.attack.RoyalAttackScheduler;
import com.groid.cinematics.added.antarchy.entity.royal.beam.RoyalBeamElement;
import com.groid.cinematics.added.antarchy.entity.royal.decree.CloseQuartersDecree;
import com.groid.cinematics.added.antarchy.entity.royal.decree.ComeNoCloserDecree;
import com.groid.cinematics.added.antarchy.entity.royal.decree.DoNotRunDecree;
import com.groid.cinematics.added.antarchy.entity.royal.decree.FightMeCowardDecree;
import com.groid.cinematics.added.antarchy.entity.royal.decree.HandsOffTheCrownDecree;
import com.groid.cinematics.added.antarchy.entity.royal.decree.KneelDecree;
import com.groid.cinematics.added.antarchy.entity.royal.decree.NoRespiteDecree;
import com.groid.cinematics.added.antarchy.entity.royal.decree.RoyalDecree;
import com.groid.cinematics.added.antarchy.entity.royal.decree.ShowNoMercyDecree;
import com.groid.cinematics.added.antarchy.entity.royal.decree.SkyIsMineDecree;
import com.groid.cinematics.added.antarchy.entity.royal.decree.StandTallDecree;
import com.groid.cinematics.added.antarchy.entity.royal.decree.StandYourGroundDecree;
import com.groid.cinematics.added.antarchy.glimmerecho.GlimmerEchoes;
import com.groid.cinematics.added.antarchy.glimmerecho.GlimmerSite;
import com.groid.cinematics.added.antarchy.network.AntarchyNetwork;
import com.groid.cinematics.added.antarchy.network.KingJudgmentFlashPayload;
import com.groid.cinematics.added.antarchy.lib.beam.BeamSettings;
import com.groid.cinematics.added.antarchy.lib.beam.BeamTerrainMode;
import com.groid.cinematics.added.antarchy.lib.gravity.GravityApi;
import com.groid.cinematics.added.antarchy.lib.gravity.GravityRotationUtil;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.Predicate;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundClearTitlesPacket;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

public class KingEntity extends RoyalBossEntity implements com.groid.cinematics.added.antarchy.brain.BrainBoss {
   private static final DustParticleOptions KING_GOLD_DUST = new DustParticleOptions(new Vector3f(1.0F, 0.72F, 0.12F), 1.25F);
   private static final DustParticleOptions KING_WHITE_DUST = new DustParticleOptions(new Vector3f(1.0F, 1.0F, 1.0F), 1.35F);
   private static final int STOMP_COOLDOWN_TICKS = 220;
   private static final int STOMP_WINDUP_TICKS = 18;
   private static final double STOMP_RADIUS = 22.0D;
   private static final double STOMP_TRIGGER_DISTANCE = 15.0D;
   private static final double STOMP_TERRAIN_RADIUS = 7.5D;
   private static final int WING_GUST_COOLDOWN_TICKS = 320;
   private static final int WING_GUST_WINDUP_TICKS = 14;
   private static final double WING_GUST_RADIUS = 22.0D;
   private static final int ROYAL_CHARGE_WINDUP_TICKS = 28;
   private static final int ROYAL_CHARGE_AIM_LOCK_TICKS = 16;
   private static final double ROYAL_CHARGE_LANE_HALF_WIDTH = 8.0D;
   private static final int ROYAL_CHARGE_ACTIVE_TICKS = 18;
   private static final int ROYAL_CHARGE_RECOVERY_TICKS = 18;
   private static final double ROYAL_CHARGE_SPEED = 2.35D;
   private static final double ROYAL_CHARGE_MIN_RANGE = 10.0D;
   private static final double ROYAL_CHARGE_MAX_RANGE = 50.0D;
   private static final int CHAIN_LIGHTNING_INTERVAL = 12;
   private static final int CHAIN_LIGHTNING_JUMPS = 4;
   private static final double CHAIN_LIGHTNING_JUMP_RANGE = 9.0D;
   private static final int ICE_FREEZE_PER_TICK = 7;
   private static final int BEHAVIOR_SCORE_CAP = 12;
   private static final double TREE_ORBIT_RADIUS = 128.0D;
   private static final double TREE_ORBIT_ANGLE_STEP = 0.014D;
   private static final int TREE_ORBIT_PATH_SAMPLES = 16;
   private static final int[] TREE_ORBIT_SAMPLE_ORDER = new int[]{16, 8, 4, 12, 2, 6, 10, 14, 1, 3, 5, 7, 9, 11, 13, 15};
   private static final int TREE_PATROL_SEARCH_RETRY_TICKS = 20;
   private static final double COMBAT_ORBIT_ANGLE_STEP = 0.62D;
   private static final double KING_DAMAGE_MULTIPLIER = 1.5D;
   private static final double KING_FOLLOW_RANGE = 216.0D;
   private static final double KING_MELEE_ATTACKER_REACH = 12.0D;
   private static final double KING_BEAM_ORBIT_RANGE = 44.0D;
   private static final double FIGHT_ME_ORBIT_RANGE = 20.0D;
   private static final double SHOW_NO_MERCY_ORBIT_RANGE = 16.0D;
   private static final double SHOW_NO_MERCY_HOVER_OFFSET = 2.5D;
   private static final double KING_MOVEMENT_GRACE_RANGE = 24.0D;
   private static final double KING_MOVEMENT_GRACE_SPEED = 0.02D;
   private static final double CLOSE_QUARTERS_WAYPOINT_DISTANCE = 13.0D;
   private static final double CLOSE_QUARTERS_WAYPOINT_VARIANCE = 2.0D;
   private static final int DECREE_DISPLACEMENT_GRACE_TICKS = 40;
   private static final int DECREE_TITLE_HOLD_TICKS = 60;
   private static final int DECREE_PROCLAMATION_RECOVERY_TICKS = 40;
   private static final int TAKEOFF_GUST_DELAY_TICKS = 14;
   private static final int ICE_SPIKE_AIM_LOCK_TICKS = 8;
   private static final int STAGGERED_VOLLEY_COOLDOWN_TICKS = 240;
   private static final int STAGGERED_VOLLEY_WINDUP_TICKS = 10;
   private static final int STAGGERED_VOLLEY_INTERVAL_TICKS = 15;
   private static final double STAGGERED_VOLLEY_MIN_RANGE = 14.0D;
   private static final double STAGGERED_VOLLEY_MAX_RANGE = 48.0D;
   private static final double COME_NO_CLOSER_RADIUS = 16.0D;
   private static final int COME_NO_CLOSER_PARTICLE_INTERVAL = 4;
   private static final int COME_NO_CLOSER_PARTICLE_COUNT = 40;
   private static final double CLOSE_QUARTERS_RADIUS = 16.0D;
   private static final int CLOSE_QUARTERS_APPROACH_TICKS = 120;
   private static final int CLOSE_QUARTERS_EXIT_GRACE_TICKS = 40;
   private static final int DECREE_RESPONSE_GRACE_TICKS = 30;
   private static final int DECREE_ANNOUNCEMENT_TICKS = 40;
   private static final int PROJECTILE_PRESSURE_MAX = 60;
   private static final int PROJECTILE_PRESSURE_PER_HIT = 10;
   private static final int GROUND_ASSAULT_TICKS = 200;
   private static final int GROUND_ASSAULT_COOLDOWN_MIN = 600;
   private static final int GROUND_ASSAULT_COOLDOWN_VARIANCE = 300;
   private static final int LANDING_TELEGRAPH_TICKS = 24;
   private static final int LANDING_IMPACT_TICKS = 25;
   private static final int TAKEOFF_TICKS = 30;
   private static final int COMBAT_WAYPOINT_MIN_TICKS = 45;
   private static final int COMBAT_WAYPOINT_VARIANCE = 35;
   private static final int GROUND_COMBAT_WAYPOINT_MIN_TICKS = 18;
   private static final int GROUND_COMBAT_WAYPOINT_VARIANCE = 12;
   private static final int LANDING_DESCENT_TIMEOUT_TICKS = 120;
   private static final int LANDING_RETRY_TICKS = 40;
   private static final int LANDING_ROUTE_SAMPLES = 6;
   private static final int[] LANDING_ROUTE_SAMPLE_ORDER = new int[]{3, 2, 4, 1, 5};
   private static final int KING_COMBAT_SEARCH_RETRY_TICKS = 10;
   private static final Predicate<BlockState> LEAVES_STATE = (state) -> state.is(BlockTags.LEAVES);
   private static final int LANDING_ROUTE_CHECK_LIMIT = 4;
   private static final double GROUND_COMBAT_BITE_DISTANCE = 19.0D;
   private static final double GROUND_COMBAT_BITE_VARIANCE = 4.0D;
   private static final int ELEVATED_TARGET_TAKEOFF_TICKS = 40;
   private static final int GLIMMER_DECREE_MIN_COOLDOWN = 160;
   private static final int JUDGMENT_ACTIVE_TICKS = 9;
   private static final int GLIMMER_JUDGMENT_ACTIVE_TICKS = 13;
   private static final double TREE_PATROL_MIN_OFFSET = 24.0D;
   private static final double TREE_PATROL_MAX_OFFSET = 304.0D;
   private @Nullable Vec3 patrolCenter;
   private @Nullable Vec3 treePatrolCenter;
   private @Nullable Vec3 treePatrolWaypoint;
   private double treePatrolMinimumY;
   private double treePatrolMaximumY;
   private double treePatrolAngle;
   private boolean treePatrolBound;
   private int patrolCooldownTicks;
   private @Nullable Vec3 treePatrolProgressPosition;
   private int treePatrolProgressTicks;
   private int treePatrolFailures;
   private int treePatrolSearchCooldown;
   private int decreeCooldownTicks;
   private int activeDecreeTicks;
   private int decreeAnnouncementTicks;
   private int decreeResponseGraceTicks;
   private int stompCooldownTicks;
   private int wingGustCooldownTicks;
   private int fireballCooldownTicks = 80;
   private int iceballCooldownTicks = 120;
   private int iceSpikeCooldownTicks = 160;
   private int royalChargeOpeningDelayTicks = 35;
   private boolean royalChargeActive;
   private Vec3 royalChargeDirection = Vec3.ZERO;
   private final Set<UUID> royalChargeHitTargets = new HashSet();
   private boolean decreeRetreatPressure;
   private @Nullable String lastDecreeKey;
   private final Set<UUID> closeQuartersEntered = new HashSet();
   private final Map<UUID, Integer> closeQuartersOutsideTicks = new HashMap();
   private final Set<UUID> decreeRecipients = new HashSet();
   private final Set<UUID> decreeViolators = new HashSet();
   private final Set<UUID> decreeObedient = new HashSet();
   private final Map<UUID, Long> decreeDisplacedUntil = new HashMap();
   private final ArrayDeque<UUID> pendingJudgmentTargets = new ArrayDeque();
   private final List<RoyalDecree> decrees = List.of(new SkyIsMineDecree(), new DoNotRunDecree(), new KneelDecree(), new CloseQuartersDecree(), new ComeNoCloserDecree(), new FightMeCowardDecree(), new NoRespiteDecree(), new StandTallDecree(), new StandYourGroundDecree(), new HandsOffTheCrownDecree(), new ShowNoMercyDecree());
   private Vec3 iceSpikeAimPoint = Vec3.ZERO;
   private int projectilePressure;
   // GROID: the overhaul (docs/ANTARCHY_OVERHAUL.md): he comes down to fight on foot within seconds (was 20 s), and his brain picks his body moves
   private int groundAssaultCooldownTicks = 80;
   final KingBrain brain = new KingBrain(this);
   private KingEntity.KingLandingStage kingLandingStage = KingEntity.KingLandingStage.AERIAL;
   private int kingLandingStageTicks;
   private @Nullable Vec3 kingLandingWaypoint;
   private @Nullable Vec3 kingCombatWaypoint;
   private @Nullable Vec3 kingCombatProgressPosition;
   private int kingCombatWaypointTicks;
   private int kingCombatProgressTicks;
   private int kingGroundCombatWaypointTicks;
   private @Nullable Vec3 kingGroundCombatWaypoint;
   private int kingStrafeDirection = 1;
   private int kingLandingRetryTicks;
   private int kingLandingSearchFailedTicks;
   private int kingCombatSearchCooldown;
   private int royalBoundaryGraceTicks;
   private @Nullable ServerPlayer exileTarget;
   private int exileTicks;
   private boolean exileWingAnimationPending;
   private @Nullable ServerPlayer titheTarget;
   private int titheTicks;
   private @Nullable ServerPlayer targetShotPlayer;
   private @Nullable ServerPlayer targetShotVictim;
   private int targetShotTicks;
   private @Nullable ServerPlayer sealedTarget;
   private int sealedTicks;
   private long sealUntil;
   private final Map<UUID, Long> judgmentCooldowns = new HashMap();
   private final Map<UUID, Long> lastPlayerDamageTime = new HashMap();
   private final Map<UUID, Integer> iceBuildup = new HashMap();
   private final EnumMap<KingEntity.Behavior, Integer> behaviorScores = new EnumMap(KingEntity.Behavior.class);
   private @Nullable RoyalDecree activeDecree;
   private static final Set<KingEntity> NO_RESPITE_KINGS = Collections.newSetFromMap(new WeakHashMap());

   public KingEntity(EntityType<? extends KingEntity> entityType, Level level) {
      super(entityType, level);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return createBaseAttributes(AntarchySettings.kingHealth(), AntarchySettings.kingAttackDamage() * 1.5D, AntarchySettings.kingArmor()).add(Attributes.FOLLOW_RANGE, 216.0D);
   }

   public float scaleRoyalDamage(double damage) {
      return super.scaleRoyalDamage(damage) * 1.5F;
   }

   protected double glimmerHealthMultiplier() {
      return AntarchySettings.glimmerKingHealthMultiplier();
   }

   protected double glimmerDamageMultiplier() {
      return AntarchySettings.glimmerKingDamageMultiplier();
   }

   protected double glimmerCooldownMultiplier() {
      return AntarchySettings.glimmerKingCooldownMultiplier();
   }

   public void onGlimmerSummoned(ServerLevel level, GlimmerSite.Match site, ServerPlayer summoner) {
      if (site.is("kings_tree")) {
         BlockPos anchor = site.anchor();
         int baseY = anchor.getY();   // GROID: KingsTreeGridFeature (Antarchy worldgen) is not ported
         Vec3 center = new Vec3((double)anchor.getX() + 0.5D, 0.0D, (double)anchor.getZ() + 0.5D);
         double angle = Math.atan2(this.getZ() - center.z, this.getX() - center.x);
         this.setTreePatrolHome(center, (double)baseY + 24.0D, (double)baseY + 304.0D, Double.isFinite(angle) ? angle : 0.0D);
      }
   }

   protected void onGlimmerFade() {
      super.onGlimmerFade();
      if (this.activeDecree != null) {
         this.endDecree((LivingEntity)null);
      }

      this.pendingJudgmentTargets.clear();
      this.clearExile();
      this.clearTithe();
      this.clearTargetShot();
      this.clearSeal();
   }

   protected int maxConcurrentHeadAttacks(RoyalBossEntity.Phase phase) {
      return phase.maxConcurrentHeadAttacks();
   }

   protected boolean blocksRoyalAttacksForMovement() {
      return this.royalChargeActive || this.brain != null && this.brain.holdsBody() || this.kingLandingStage == KingEntity.KingLandingStage.TELEGRAPH || this.kingLandingStage == KingEntity.KingLandingStage.DESCENT || this.kingLandingStage == KingEntity.KingLandingStage.IMPACT || this.kingLandingStage == KingEntity.KingLandingStage.TAKEOFF;
   }

   protected boolean blocksRoyalBeamScheduling() {
      return this.royalChargeActive;
   }

   protected SoundEvent royalWingBuffetSound() {
      return (SoundEvent)AntarchySoundEvents.KING_WING_FLAP.get();
   }

   protected boolean royalShouldFaceTarget(LivingEntity target) {
      return !this.royalChargeActive;
   }

   protected void onRoyalStuck(LivingEntity target) {
      switch (this.kingLandingStage) {
         case GROUND_COMBAT:
            this.beginKingTakeoff(target);
            break;
         case TELEGRAPH:
         case DESCENT:
            this.resetKingCombatMovement();
            this.kingLandingRetryTicks = 40;
            this.groundAssaultCooldownTicks = Math.max(this.groundAssaultCooldownTicks, 160);
            this.setRoyalFlying(true);
            break;
         case AERIAL:
            this.kingCombatWaypoint = null;
            this.kingStrafeDirection *= -1;
      }

   }

   protected void onRoyalPhaseTransitionStarted(RoyalBossEntity.Phase previousPhase, RoyalBossEntity.Phase nextPhase) {
      this.attackScheduler.cancel(RoyalAttackLane.MOVEMENT);
      this.royalChargeActive = false;
      this.royalChargeDirection = Vec3.ZERO;
      this.royalChargeHitTargets.clear();
      if (this.activeDecree != null) {
         this.endDecree((LivingEntity)null);
      }

      this.pendingJudgmentTargets.clear();
      this.resetKingCombatMovement();
      this.setRoyalFlying(true);
      this.setDeltaMovement(this.getDeltaMovement().add(0.0D, 0.25D, 0.0D));
      this.getNavigation().stop();
      this.setDeltaMovement(this.getDeltaMovement().scale(0.35D));
      this.playRoyalSound((SoundEvent)AntarchySoundEvents.KING_ROAR.get(), nextPhase == RoyalBossEntity.Phase.THREE ? 0.72F : 0.88F);
      Level title$t = this.level();
      if (title$t instanceof ServerLevel level) {
         Component title = Component.translatable(nextPhase == RoyalBossEntity.Phase.TWO ? "boss.antarchy.king.phase_two" : "boss.antarchy.king.phase_three").withStyle((style) -> style.withColor(nextPhase == RoyalBossEntity.Phase.TWO ? ChatFormatting.GOLD : ChatFormatting.YELLOW).withBold(true));

         for(ServerPlayer player : this.royalEncounterPlayers(level)) {
            player.connection.send(new ClientboundSetTitlesAnimationPacket(5, 45, 10));
            player.connection.send(new ClientboundSetTitleTextPacket(title));
         }
      }

   }

   protected void tickRoyalPhaseTransition(RoyalBossEntity.Phase nextPhase, int elapsedTicks, int remainingTicks) {
      this.getNavigation().stop();
      this.setDeltaMovement(this.getDeltaMovement().scale(0.7D));
      Level var5 = this.level();
      if (var5 instanceof ServerLevel level) {
         if (elapsedTicks % 3 == 0) {
            level.sendParticles(this.royalParticle((ParticleOptions)(nextPhase == RoyalBossEntity.Phase.THREE ? KING_GOLD_DUST : ParticleTypes.ELECTRIC_SPARK)), this.getX(), this.getY() + (double)this.getBbHeight() * 0.55D, this.getZ(), 18, (double)this.getBbWidth() * 0.25D, (double)this.getBbHeight() * 0.25D, (double)this.getBbWidth() * 0.25D, 0.08D);
         }
      }

   }

   protected void onRoyalPhaseTransitionCompleted(RoyalBossEntity.Phase nextPhase) {
      this.decreeCooldownTicks = 0;
      this.groundAssaultCooldownTicks = nextPhase == RoyalBossEntity.Phase.THREE ? 0 : Math.min(this.groundAssaultCooldownTicks, 100);
      if (nextPhase == RoyalBossEntity.Phase.THREE) {
         this.fireballCooldownTicks = 0;
         this.iceballCooldownTicks = 0;
         this.iceSpikeCooldownTicks = 0;
      }

   }

   protected boolean managesOwnCombatLocomotion() {
      return true;
   }

   public void setTreePatrolHome(Vec3 center, double minimumY, double maximumY, double angle) {
      this.treePatrolCenter = center;
      this.treePatrolMinimumY = minimumY;
      this.treePatrolMaximumY = maximumY;
      this.treePatrolAngle = angle;
      this.treePatrolWaypoint = null;
      this.treePatrolProgressPosition = null;
      this.treePatrolProgressTicks = 0;
      this.treePatrolFailures = 0;
      this.treePatrolSearchCooldown = 0;
      this.treePatrolBound = true;
   }

   public boolean isTreePatrolFor(Vec3 center) {
      return this.treePatrolBound && this.treePatrolCenter != null && this.treePatrolCenter.distanceToSqr(center) < 1.0D;
   }

   protected boolean shouldClearObstruction() {
      return this.getTarget() != null;
   }

   protected String geoName() {
      return "king";
   }

   protected boolean isFlyingBoss() {
      return true;
   }

   protected BossEvent.BossBarColor bossBarColor() {
      return BossBarColor.YELLOW;
   }

   protected SoundEvent royalIdleSound() {
      return (SoundEvent)AntarchySoundEvents.KING_IDLE.get();
   }

   protected SoundEvent royalHurtSound() {
      return (SoundEvent)AntarchySoundEvents.KING_HURT.get();
   }

   protected SoundEvent royalDeathSound() {
      return (SoundEvent)AntarchySoundEvents.KING_DEATH.get();
   }

   protected SoundEvent royalFlyLoopSound() {
      return (SoundEvent)AntarchySoundEvents.KING_FLY_LOOP.get();
   }

   protected SoundEvent royalBiteSound() {
      return (SoundEvent)AntarchySoundEvents.KING_BITE.get();
   }

   protected SoundEvent royalBeamShootSound() {
      return (SoundEvent)AntarchySoundEvents.KING_BEAM_SHOOT.get();
   }

   protected SoundEvent royalBeamStartSound() {
      return (SoundEvent)AntarchySoundEvents.KING_BEAM_SHOOT.get();
   }

   protected SoundEvent royalBeamStartSound(RoyalHead head) {
      return head.slot() == RoyalHead.Slot.LEFT ? (SoundEvent)AntarchySoundEvents.KING_FIREBALL_SHOOT.get() : (SoundEvent)AntarchySoundEvents.KING_BEAM_SHOOT.get();
   }

   protected float royalBeamStartSoundVolume(RoyalHead head) {
      return head.slot() == RoyalHead.Slot.LEFT ? 0.18F : (float)AntarchySettings.royalBossSoundVolume();
   }

   protected SoundEvent royalBeamLoopSound() {
      return (SoundEvent)AntarchySoundEvents.KING_BEAM_SHOOT.get();
   }

   protected SoundEvent royalBeamEndSound() {
      return (SoundEvent)AntarchySoundEvents.KING_BEAM_SHOOT.get();
   }

   protected BeamSettings royalBeamSettings() {
      return new BeamSettings(AntarchySettings.kingBeamRange(), AntarchySettings.kingBeamTracking(), 7.5D, AntarchySettings.kingBeamDurationTicks(), AntarchySettings.kingBeamTravelTicks(), AntarchySettings.kingBeamCooldownTicks(), 6.0F, 6.0F, (float)AntarchySettings.kingBeamDamage(), 1.0F, 3, 100.0D, (float)AntarchySettings.kingBeamTerrainRadius(), 4.0F, AntarchySettings.kingBeamTerrainCap(), 1.0F, 0.08F, 15.0F, true, true);
   }

   protected BeamTerrainMode royalBeamTerrainMode() {
      return BeamTerrainMode.BUILD_ICE;
   }

   protected double royalBeamMinimumRange() {
      return Math.min(AntarchySettings.kingBeamMinimumRange(), 28.0D);
   }

   protected boolean royalBeamUsesTrackedAim() {
      return false;
   }

   protected BeamTerrainMode royalBeamTerrainMode(@Nullable RoyalHead head) {
      return head != null && head.slot() == RoyalHead.Slot.RIGHT ? BeamTerrainMode.BUILD_ICE : BeamTerrainMode.NONE;
   }

   protected RoyalBeamElement royalBeamElement(@Nullable RoyalHead head) {
      if (head == null) {
         return RoyalBeamElement.GENERIC;
      } else {
         RoyalBeamElement var10000;
         switch (head.slot()) {
            case LEFT:
               var10000 = RoyalBeamElement.FIRE;
               break;
            case CENTER:
               var10000 = RoyalBeamElement.LIGHTNING;
               break;
            case RIGHT:
               var10000 = RoyalBeamElement.ICE;
               break;
            default:
               throw new IncompatibleClassChangeError();
         }

         return var10000;
      }
   }

   protected void tickRoyalBeamEffects(RoyalHead head, Vec3 start, Vec3 end) {
      Level particle$t = this.level();
      if (particle$t instanceof ServerLevel) {
         ServerLevel level = (ServerLevel)particle$t;
         SimpleParticleType var10000;
         switch (head.slot()) {
            case LEFT:
               var10000 = null;
               break;
            case CENTER:
               var10000 = ParticleTypes.ELECTRIC_SPARK;
               break;
            case RIGHT:
               var10000 = ParticleTypes.SNOWFLAKE;
               break;
            default:
               throw new IncompatibleClassChangeError();
         }

         SimpleParticleType particle = var10000;
         Vec3 direction = end.subtract(start);
         double distance = direction.length();
         if (particle != null && distance > 0.001D) {
            direction = direction.scale(1.0D / distance);

            for(double walked = 0.0D; walked <= distance; walked += 2.5D) {
               Vec3 point = start.add(direction.scale(walked));
               level.sendParticles(this.royalParticle(particle), point.x, point.y, point.z, 2, 0.12D, 0.12D, 0.12D, 0.01D);
            }
         }

         LivingEntity target = head.target(this.level());
         switch (head.slot()) {
            case LEFT:
               if (target != null && target.isAlive()) {
                  target.setRemainingFireTicks(Math.max(target.getRemainingFireTicks(), 40));
               }
               break;
            case CENTER:
               if (this.tickCount % 12 == 0) {
                  this.chainLightning(level, end);
               }
               break;
            case RIGHT:
               if (target != null && target.isAlive()) {
                  this.applyIceFreezePressure(target);
               }
         }

      }
   }

   public boolean canDamageWithRoyalAttack(LivingEntity target) {
      if (!(target instanceof QueenEntity)) {
         return super.canDamageWithRoyalAttack(target);
      } else {
         return target.isAlive() && !this.isAlliedTo(target);
      }
   }

   private void chainLightning(ServerLevel level, Vec3 origin) {
      Set<UUID> struck = new HashSet();
      Vec3 from = origin;
      float damage = this.scaleRoyalDamage(AntarchySettings.kingBeamDamage() * 0.6D);

      for(int jump = 0; jump < 4; ++jump) {
         LivingEntity next = null;
         double bestScore = Double.MAX_VALUE;

         for(LivingEntity candidate : level.getEntitiesOfClass(LivingEntity.class, (new AABB(from, from)).inflate(9.0D), (e) -> e.isAlive() && (e instanceof QueenEntity || !(e instanceof RoyalBossEntity)) && e.getType() != this.getType())) {
            if (!struck.contains(candidate.getUUID())) {
               double score = candidate.position().distanceToSqr(from) - (isConductive(candidate) ? 16.0D : 0.0D);
               if (score < bestScore) {
                  bestScore = score;
                  next = candidate;
               }
            }
         }

         if (next == null) {
            break;
         }

         struck.add(next.getUUID());
         if (this.isGlimmerEcho()) {
            sendGlimmerLightning(level, next.getX(), next.getY(), next.getZ());
         } else {
            LightningBolt bolt = (LightningBolt)EntityType.LIGHTNING_BOLT.create(level);
            if (bolt != null) {
               bolt.moveTo(next.getX(), next.getY(), next.getZ());
               bolt.setVisualOnly(true);
               level.addFreshEntity(bolt);
            }
         }

         next.hurt(this.damageSources().lightningBolt(), damage);
         from = next.position().add(0.0D, (double)next.getBbHeight() * 0.5D, 0.0D);
         if (isConductive(next)) {
            --jump;
         }
      }

   }

   private static boolean isConductive(LivingEntity entity) {
      for(ItemStack stack : entity.getArmorSlots()) {
         Item material$t = stack.getItem();
         if (material$t instanceof ArmorItem armor) {
            ArmorMaterial material = armor.getMaterial();
            if (material == ArmorMaterials.IRON || material == ArmorMaterials.NETHERITE || material == ArmorMaterials.CHAIN) {
               return true;
            }
         }
      }

      return false;
   }

   private void applyIceFreezePressure(LivingEntity target) {
      int buildup = this.iceBuildup.merge(target.getUUID(), 7, Integer::sum);
      target.setTicksFrozen(Math.min(target.getTicksRequiredToFreeze() + 60, target.getTicksFrozen() + 14));
      if (buildup >= 60) {
         target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 3, false, true));
         this.iceBuildup.put(target.getUUID(), 20);
      }

   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide && !this.isRemoved()) {
         if (!this.isDeadOrDying()) {
            this.tickRoyalBoundary((ServerLevel)this.level());
         }

         if (this.tickCount % 10 == 0 && this.isRoyalFlying() && this.getDeltaMovement().horizontalDistanceSqr() > 0.01D) {
            this.clearLeavesAhead((ServerLevel)this.level());
         }

         this.tickComeNoCloserIndicator();
         this.tickRoyalPunishment();
         this.tickPendingExileAnimation();
         long gameTime = this.level().getGameTime();
         if (!this.judgmentCooldowns.isEmpty()) {
            this.judgmentCooldowns.entrySet().removeIf((entry) -> entry.getValue() <= gameTime);
         }

         if (!this.lastPlayerDamageTime.isEmpty()) {
            this.lastPlayerDamageTime.entrySet().removeIf((entry) -> gameTime - entry.getValue() > 600L);
         }

         if (!this.iceBuildup.isEmpty()) {
            ServerLevel serverLevel = (ServerLevel)this.level();
            this.iceBuildup.entrySet().removeIf((entry) -> serverLevel.getEntity((UUID)entry.getKey()) == null);
            if (this.iceBuildup.size() > 16) {
               this.iceBuildup.clear();
            }
         }

         if (this.tickCount % 10 == 0 && this.projectilePressure > 0) {
            --this.projectilePressure;
         }

         if (this.tickCount % 40 == 0) {
            this.bumpBehavior(KingEntity.Behavior.RANGED, -1);
         }

         if (this.tickCount % 20 == 0 && this.getArrowCount() > 6) {
            this.setArrowCount(6);
         }

         if (this.royalChargeOpeningDelayTicks > 0) {
            --this.royalChargeOpeningDelayTicks;
         }

         if (this.kingLandingRetryTicks > 0) {
            --this.kingLandingRetryTicks;
         }

         if (this.kingLandingSearchFailedTicks > 0) {
            --this.kingLandingSearchFailedTicks;
         }

         if (!this.isDeadOrDying()) {
            if (this.fireballCooldownTicks > 0) {
               --this.fireballCooldownTicks;
            }

            if (this.iceballCooldownTicks > 0) {
               --this.iceballCooldownTicks;
            }

            if (this.iceSpikeCooldownTicks > 0) {
               --this.iceSpikeCooldownTicks;
            }
         }

         if (!this.isRoyalPhaseTransitionActive()) {
            LivingEntity target = this.getTarget();
            if (target != null && target.isAlive() && !this.isDeadOrDying()) {
               Level var5 = this.level();
               if (var5 instanceof ServerLevel) {
                  ServerLevel level = (ServerLevel)var5;
                  this.trackBehavior(target);
                  this.setAggressive(true);
                  this.brain.tick(target);
                  this.tickPendingJudgments(level);
                  this.tickDecree(level, target);
                  this.tickKingCombatMovement(target);
                  if (!this.blocksRoyalAttacksForMovement()) {
                     this.tickKingWholeBody(level, target);
                  }

                  this.applyRoyalBoundaryPull();
                  this.stabilizeKingRotation();
                  this.brain.face();
                  return;
               }
            }

            if (!this.isDeadOrDying() && this.level() instanceof ServerLevel) {
               this.setAggressive(false);
               this.tickPendingJudgments((ServerLevel)this.level());
               if (this.activeDecree != null) {
                  this.tickDecree((ServerLevel)this.level(), (LivingEntity)null);
               }

               this.setRoyalFlying(true);
               this.resetKingCombatMovement();
               this.decreeRetreatPressure = false;
               if (this.treePatrolBound && this.treePatrolCenter != null) {
                  this.tickTreePatrol();
                  this.applyRoyalBoundaryPull();
               } else {
                  if (this.patrolCenter == null || this.position().distanceToSqr(this.patrolCenter) > 4096.0D) {
                     this.patrolCenter = this.position();
                  }

                  if (this.patrolCooldownTicks-- <= 0) {
                     this.patrolCooldownTicks = 100 + this.random.nextInt(100);
                     this.playRoyalSound((SoundEvent)AntarchySoundEvents.KING_WING_FLAP.get(), 0.9F + this.random.nextFloat() * 0.15F);
                     double angle = this.random.nextDouble() * Math.PI * 2.0D;
                     double radius = 12.0D + this.random.nextDouble() * 18.0D;
                     double px = this.patrolCenter.x + Math.cos(angle) * radius;
                     double pz = this.patrolCenter.z + Math.sin(angle) * radius;
                     double py = this.groundYBelow(px, pz) + 6.0D + this.random.nextDouble() * 5.0D;
                     this.getMoveControl().setWantedPosition(px, py, pz, 1.0D);
                  }

               }
            }
         }
      }
   }

   private void tickComeNoCloserIndicator() {
      boolean keepOut = this.activeDecree instanceof ComeNoCloserDecree;
      boolean closeQuarters = this.activeDecree instanceof CloseQuartersDecree;
      if ((keepOut || closeQuarters) && this.tickCount % 4 == 0) {
         Level radius$t = this.level();
         if (radius$t instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)radius$t;
            double radius = keepOut ? 16.0D : 16.0D;

            for(int index = 0; index < 40; ++index) {
               double angle = (Math.PI * 2D) * (double)index / 40.0D;
               double x = this.getX() + Math.cos(angle) * radius;
               double z = this.getZ() + Math.sin(angle) * radius;
               serverLevel.sendParticles(this.royalParticle((ParticleOptions)(keepOut ? ParticleTypes.END_ROD : KING_GOLD_DUST)), x, this.getY() + 0.25D, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }

            return;
         }
      }

   }

   private void tickTreePatrol() {
      Vec3 center = this.treePatrolCenter;
      if (center != null) {
         this.treePatrolAngle += 0.014D;
         if (this.treePatrolAngle >= (Math.PI * 2D)) {
            this.treePatrolAngle -= (Math.PI * 2D);
         }

         Vec3 waypoint = this.treePatrolWaypoint;
         if (waypoint != null && ++this.treePatrolProgressTicks >= 40) {
            if (this.treePatrolProgressPosition != null && this.position().distanceToSqr(this.treePatrolProgressPosition) < 1.0D && this.position().distanceToSqr(waypoint) > 36.0D) {
               this.treePatrolWaypoint = null;
               waypoint = null;
               ++this.treePatrolFailures;
               this.treePatrolAngle += 0.35D;
            } else {
               this.treePatrolFailures = Math.max(0, this.treePatrolFailures - 1);
            }

            this.treePatrolProgressPosition = this.position();
            this.treePatrolProgressTicks = 0;
         }

         if (this.treePatrolSearchCooldown > 0) {
            --this.treePatrolSearchCooldown;
         }

         if ((waypoint == null || this.position().distanceToSqr(waypoint) < 36.0D) && this.treePatrolSearchCooldown <= 0) {
            waypoint = this.findTreePatrolWaypoint(center, this.treePatrolAngle);
            this.treePatrolWaypoint = waypoint;
            this.treePatrolProgressPosition = this.position();
            this.treePatrolProgressTicks = 0;
            if (waypoint == null) {
               this.treePatrolSearchCooldown = 20;
            }
         }

         if (waypoint != null) {
            this.getMoveControl().setWantedPosition(waypoint.x, waypoint.y, waypoint.z, 1.0D);
            this.getLookControl().setLookAt(center.x, (this.treePatrolMinimumY + this.treePatrolMaximumY) * 0.5D, center.z, 30.0F, 30.0F);
         }

      }
   }

   private void tickRoyalBoundary(ServerLevel level) {
      if (this.treePatrolBound && this.treePatrolCenter != null) {
         double boundaryRadius = Math.max(32.0D, AntarchySettings.royalBoundaryRadius());
         LivingEntity target = this.getTarget();
         if (target != null && target.isAlive() && target.level() == level) {
            double warningRadius = Math.min(boundaryRadius, Math.max(16.0D, AntarchySettings.royalBoundaryWarningRadius()));
            double targetDistance = Math.sqrt(target.position().subtract(this.treePatrolCenter).multiply(1.0D, 0.0D, 1.0D).lengthSqr());
            if (targetDistance > warningRadius) {
               if (this.tickCount % 5 == 0) {
                  level.sendParticles(this.royalParticle(ParticleTypes.END_ROD), target.getX(), target.getY() + 1.0D, target.getZ(), 4, 0.3D, 0.5D, 0.3D, 0.02D);
               }

               if (this.tickCount % 20 == 0 && this.activeDecree == null && target instanceof ServerPlayer) {
                  ServerPlayer player = (ServerPlayer)target;
                  player.displayClientMessage(Component.translatable("boss.antarchy.king.boundary_warning").withStyle(ChatFormatting.GOLD), true);
               }

               if (targetDistance > boundaryRadius) {
                  ++this.royalBoundaryGraceTicks;
                  if (this.royalBoundaryGraceTicks > Math.max(0, AntarchySettings.royalBoundaryGraceTicks()) && this.tickCount % 20 == 0) {
                     this.invokeJudgment(target);
                  }
               }
            } else {
               this.royalBoundaryGraceTicks = 0;
            }

         } else {
            this.royalBoundaryGraceTicks = 0;
         }
      }
   }

   protected boolean ignoresRoyalAltitudeCeiling() {
      return this.treePatrolBound && this.treePatrolCenter != null && this.getTarget() == null;
   }

   protected boolean allowsRoyalTeleport() {
      return this.activeDecree == null;
   }

   protected boolean isRoyalTeleportDestinationValid(double x, double z) {
      if (this.treePatrolBound && this.treePatrolCenter != null) {
         double boundaryRadius = Math.max(32.0D, AntarchySettings.royalBoundaryRadius()) - (double)this.getBbWidth() * 0.5D;
         double dx = x - this.treePatrolCenter.x;
         double dz = z - this.treePatrolCenter.z;
         return dx * dx + dz * dz <= boundaryRadius * boundaryRadius;
      } else {
         return true;
      }
   }

   protected boolean canRoyalReprisalTeleport(LivingEntity target) {
      if (super.canRoyalReprisalTeleport(target) && !this.royalChargeActive && this.kingLandingStage == KingEntity.KingLandingStage.AERIAL) {
         if (this.treePatrolBound && this.treePatrolCenter != null) {
            double boundaryRadius = Math.max(32.0D, AntarchySettings.royalBoundaryRadius());
            return target.position().subtract(this.treePatrolCenter).multiply(1.0D, 0.0D, 1.0D).lengthSqr() <= boundaryRadius * boundaryRadius;
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   protected void onRoyalReprisalTeleport() {
      this.resetKingCombatMovement();
   }

   private void applyRoyalBoundaryPull() {
      if (this.treePatrolBound && this.treePatrolCenter != null && !this.royalChargeActive && this.kingLandingStage == KingEntity.KingLandingStage.AERIAL) {
         double boundaryRadius = Math.max(32.0D, AntarchySettings.royalBoundaryRadius());
         if (!(this.horizontalDistanceToTreeSqr() <= boundaryRadius * boundaryRadius)) {
            Vec3 towardCenter = this.treePatrolCenter.subtract(this.position()).multiply(1.0D, 0.0D, 1.0D);
            if (!(towardCenter.lengthSqr() <= 0.001D)) {
               towardCenter = towardCenter.normalize();
               double x = this.getX() + towardCenter.x * 12.0D;
               double z = this.getZ() + towardCenter.z * 12.0D;
               this.getMoveControl().setWantedPosition(x, this.groundYBelow(x, z) + 6.0D, z, 1.4D);
            }
         }
      }
   }

   private double horizontalDistanceToTreeSqr() {
      if (this.treePatrolCenter == null) {
         return 0.0D;
      } else {
         double dx = this.getX() - this.treePatrolCenter.x;
         double dz = this.getZ() - this.treePatrolCenter.z;
         return dx * dx + dz * dz;
      }
   }

   private @Nullable Vec3 findTreePatrolWaypoint(Vec3 center, double angle) {
      double currentAngle = Math.atan2(this.getZ() - center.z, this.getX() - center.x);
      double baseAngle = Double.isFinite(currentAngle) ? currentAngle + 0.24D : angle;
      double[] radii = new double[]{128.0D, 148.0D, 108.0D};
      double[] heightOffsets = new double[]{0.0D, 16.0D, -12.0D, 30.0D};

      for(int angleAttempt = 0; angleAttempt < 8; ++angleAttempt) {
         double candidateAngle = baseAngle + (double)angleAttempt * 0.16D;

         for(double radius : radii) {
            double x = center.x + Math.cos(candidateAngle) * radius;
            double z = center.z + Math.sin(candidateAngle) * radius;
            double vertical = 0.5D + 0.5D * Math.sin(candidateAngle);
            double baseY = this.treePatrolMinimumY + (this.treePatrolMaximumY - this.treePatrolMinimumY) * vertical;

            for(double heightOffset : heightOffsets) {
               double y = Mth.clamp(baseY + heightOffset, this.treePatrolMinimumY + 8.0D, this.treePatrolMaximumY - 8.0D);
               Vec3 candidate = new Vec3(x, y, z);
               if (this.clearTreePatrolPath(candidate)) {
                  return candidate;
               }
            }
         }
      }

      Vec3 outward = this.position().subtract(center).multiply(1.0D, 0.0D, 1.0D);
      if (outward.lengthSqr() < 1.0E-4D) {
         outward = new Vec3(Math.cos(angle), 0.0D, Math.sin(angle));
      }

      Vec3 tangent = (new Vec3(-outward.z, 0.0D, outward.x)).normalize();
      Vec3 recovery = this.position().add(tangent.scale(24.0D)).add(0.0D, this.treePatrolFailures >= 2 ? 18.0D : 8.0D, 0.0D);
      recovery = new Vec3(recovery.x, Mth.clamp(recovery.y, this.treePatrolMinimumY + 8.0D, this.treePatrolMaximumY - 8.0D), recovery.z);
      return this.clearTreePatrolPath(recovery) ? recovery : null;
   }

   private boolean clearTreePatrolPath(Vec3 destination) {
      Vec3 start = this.position();
      AABB bounds = this.getBoundingBox();

      for(int sample : TREE_ORBIT_SAMPLE_ORDER) {
         double progress = (double)sample / 16.0D;
         Vec3 point = start.lerp(destination, progress);
         AABB box = bounds.move(point.x - this.getX(), point.y - this.getY(), point.z - this.getZ());
         if (!this.royalBoxClear(box)) {
            return false;
         }
      }

      return true;
   }

   private void clearLeavesAhead(ServerLevel level) {
      if (!this.isGlimmerEcho() && level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
         Vec3 movement = this.getDeltaMovement().normalize().scale(1.5D);
         AABB forward = this.getBoundingBox().move(movement).inflate(0.2D, 0.0D, 0.2D);
         if (RoyalSectionScan.mayContain(level, forward, LEAVES_STATE)) {
            BlockPos min = BlockPos.containing(forward.minX, forward.minY, forward.minZ);
            BlockPos max = BlockPos.containing(forward.maxX, forward.maxY, forward.maxZ);
            BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

            for(int y = min.getY(); y <= max.getY(); ++y) {
               for(int x = min.getX(); x <= max.getX(); ++x) {
                  for(int z = min.getZ(); z <= max.getZ(); ++z) {
                     cursor.set(x, y, z);
                     if (level.getBlockState(cursor).is(BlockTags.LEAVES)) {
                        level.destroyBlock(cursor, true, this);
                        return;
                     }
                  }
               }
            }

         }
      }
   }

   private void tickKingCombatMovement(LivingEntity target) {
      if (this.brain.holdsBody()) {     // GROID: the charge, the dive, Coronation move him themselves
         this.getNavigation().stop();
         return;
      }
      if (this.royalChargeActive) {
         this.getNavigation().stop();
      } else {
         boolean closeQuarters = this.activeDecree instanceof CloseQuartersDecree;
         if (!this.isRoyalFlying() && this.kingLandingStage == KingEntity.KingLandingStage.AERIAL) {
            this.setRoyalFlying(true);
         }

         if (closeQuarters && this.isRoyalFlying() && this.kingLandingStage == KingEntity.KingLandingStage.AERIAL && this.kingLandingRetryTicks <= 0) {
            this.beginKingLanding(target);
         } else if (!closeQuarters && !(this.activeDecree instanceof ComeNoCloserDecree) && this.isRoyalFlying() && this.kingLandingStage == KingEntity.KingLandingStage.AERIAL && this.kingLandingRetryTicks <= 0 && this.groundAssaultCooldownTicks-- <= 0 && target.onGround()) {
            this.beginKingLanding(target);
         }

         switch (this.kingLandingStage) {
            case GROUND_COMBAT:
               if (closeQuarters) {
                  this.kingLandingStageTicks = Math.max(this.kingLandingStageTicks, this.activeDecreeTicks + 20);
               }

               this.tickKingApproach(target, closeQuarters);
               // GROID (gem-fed): no timed takeoff; he stays on the ground and fights. Only a target he cannot reach on foot (up a pillar for two
               // seconds) sends him up; a runner is met by the Sovereign Dive (KingKit).
               if (this.royalElevatedTargetTicks() >= 40) {
                  this.beginKingTakeoff(target);
                  this.kingLandingRetryTicks = 100;
               }

               return;
            case TELEGRAPH:
               this.getNavigation().stop();
               this.setDeltaMovement(this.getDeltaMovement().scale(0.72D));
               this.tickKingLandingIndicator();
               if (--this.kingLandingStageTicks <= 0) {
                  this.kingLandingStage = KingEntity.KingLandingStage.DESCENT;
                  this.kingLandingStageTicks = 120;
                  this.playRoyalSound((SoundEvent)AntarchySoundEvents.KING_WING_FLAP.get(), 0.72F);
               }

               return;
            case DESCENT:
               Vec3 landing = this.kingLandingWaypoint;
               if (landing == null) {
                  this.resetKingCombatMovement();
                  return;
               }

               this.setRoyalFlying(true);
               this.getMoveControl().setWantedPosition(landing.x, landing.y, landing.z, 1.35D);
               this.tickKingLandingIndicator();
               Vec3 localLandingDelta$t = GravityRotationUtil.vecWorldToPlayer(this.position().subtract(landing), GravityApi.getGravityDirection(this));
               double horizontalDistanceSquared = this.position().subtract(landing).multiply(1.0D, 0.0D, 1.0D).lengthSqr();
               boolean reachedLanding = this.onGround() || this.position().distanceToSqr(landing) <= 2.25D || Math.abs(localLandingDelta$t.y) <= 1.25D && horizontalDistanceSquared <= 4.0D;
               if (reachedLanding) {
                  this.setRoyalFlying(false);
                  AABB snapped = this.getBoundingBox().move(0.0D, landing.y - this.getY(), 0.0D);
                  if (Math.abs(landing.y - this.getY()) > 0.001D && this.royalBoxClear(snapped)) {
                     this.setPos(this.getX(), landing.y, this.getZ());
                  }

                  this.kingLandingStage = KingEntity.KingLandingStage.IMPACT;
                  this.kingLandingStageTicks = 25;
                  Level var10 = this.level();
                  if (var10 instanceof ServerLevel) {
                     ServerLevel level = (ServerLevel)var10;
                     this.startLandingStomp(level, target);
                  }
               } else if (--this.kingLandingStageTicks <= 0) {
                  this.resetKingCombatMovement();
                  this.kingLandingRetryTicks = 40;
                  this.groundAssaultCooldownTicks = Math.max(this.groundAssaultCooldownTicks, 160);
               }

               return;
            case AERIAL:
            default:
               if (this.kingCombatWaypoint != null && ++this.kingCombatProgressTicks >= 40) {
                  if (this.kingCombatProgressPosition != null && this.position().distanceToSqr(this.kingCombatProgressPosition) < 1.0D && this.position().distanceToSqr(this.kingCombatWaypoint) > 16.0D) {
                     this.kingCombatWaypoint = null;
                     this.kingStrafeDirection *= -1;
                  }

                  this.kingCombatProgressPosition = this.position();
                  this.kingCombatProgressTicks = 0;
               }

               if (this.kingCombatSearchCooldown > 0) {
                  --this.kingCombatSearchCooldown;
               }

               label173: {
                  if (this.kingCombatWaypoint == null) {
                     if (this.kingCombatSearchCooldown > 0) {
                        break label173;
                     }
                  } else if (--this.kingCombatWaypointTicks > 0 && !(this.position().distanceToSqr(this.kingCombatWaypoint) < 16.0D)) {
                     break label173;
                  }

                  this.selectKingCombatWaypoint(target);
               }

               if (this.kingCombatWaypoint != null) {
                  double speed = this.projectilePressure >= 30 ? 1.4D : 1.15D;
                  this.getMoveControl().setWantedPosition(this.kingCombatWaypoint.x, this.kingCombatWaypoint.y, this.kingCombatWaypoint.z, speed);
               }

               return;
            case IMPACT:
               this.getNavigation().stop();
               this.setDeltaMovement(Vec3.ZERO);
               if (--this.kingLandingStageTicks <= 0) {
                  this.kingLandingStage = KingEntity.KingLandingStage.GROUND_COMBAT;
                  this.kingLandingStageTicks = closeQuarters ? Math.max(this.groundAssaultTicksForPhase(), this.activeDecreeTicks + 20) : this.groundAssaultTicksForPhase();
                  this.kingLandingWaypoint = null;
               }

               return;
            case TAKEOFF:
               if (30 - this.kingLandingStageTicks == 14) {
                  Level localLandingDelta = this.level();
                  if (localLandingDelta instanceof ServerLevel) {
                     ServerLevel level = (ServerLevel)localLandingDelta;
                     this.performWingGust(level, target);
                     this.addGravityAwareImpulse(this, GravityRotationUtil.vecPlayerToWorld(0.0D, 0.42D, 0.0D, GravityApi.getGravityDirection(this)));
                     this.hasImpulse = true;
                  }
               }

               if (--this.kingLandingStageTicks <= 0) {
                  this.kingLandingStage = KingEntity.KingLandingStage.AERIAL;
                  this.groundAssaultCooldownTicks = this.scaledRoyalCooldown(80 + this.random.nextInt(61));   // GROID: was 600 to 900: he lived in the air
                  this.kingCombatWaypoint = null;
               }

         }
      }
   }

   private void startLandingStomp(final ServerLevel level, final LivingEntity target) {
      this.attackScheduler.cancel(RoyalAttackLane.BODY);
      this.attackScheduler.resetCooldown("stomp");
      this.beginRoyalAttack("stomp", RoyalAttackLane.BODY, this.stompCooldownForPhase(false), 1, 1, 23, new RoyalAttackScheduler.Action() {
         public void onStart() {
            KingEntity.this.triggerAnim("body_action", "stomp");
            KingEntity.this.playRoyalSound((SoundEvent)AntarchySoundEvents.KING_ROAR.get(), 0.68F);
         }

         public void onActive(int elapsedTicks) {
            KingEntity.this.performStomp(level, target);
         }
      });
   }

   private void beginKingLanding(LivingEntity target) {
      this.kingLandingWaypoint = this.findKingLandingPoint(target);
      if (this.kingLandingWaypoint != null) {
         this.kingLandingStage = KingEntity.KingLandingStage.TELEGRAPH;
         this.kingLandingStageTicks = 24;
         this.kingCombatWaypoint = null;
         this.playRoyalSound((SoundEvent)AntarchySoundEvents.KING_ROAR.get(), 1.12F);
      } else {
         this.kingLandingWaypoint = null;
         this.groundAssaultCooldownTicks = 100;
         this.kingLandingRetryTicks = 40;
         this.kingLandingSearchFailedTicks = 40;
      }

   }

   private void beginKingTakeoff(LivingEntity target) {
      this.kingLandingStage = KingEntity.KingLandingStage.TAKEOFF;
      this.kingLandingStageTicks = 30;
      this.triggerAnim("wing_action", "wing_gust");
      this.triggerAnim("brain_action", "takeoff");
      this.playRoyalSound((SoundEvent)AntarchySoundEvents.KING_WING_FLAP.get(), 0.92F);
      this.setRoyalFlying(true);
   }

   private void tickKingLandingIndicator() {
      Level progress$t = this.level();
      if (progress$t instanceof ServerLevel level) {
         if (this.kingLandingWaypoint != null && this.tickCount % 2 == 0) {
            double progress = this.kingLandingStage == KingEntity.KingLandingStage.TELEGRAPH ? 1.0D - (double)this.kingLandingStageTicks / 24.0D : 1.0D;
            double radius = Mth.lerp(progress, 4.0D, 22.0D);

            for(int index = 0; index < 36; ++index) {
               double angle = (double)(((float)Math.PI * 2F) * (float)index) / 36.0D;
               Vec3 indicator = this.kingLandingWaypoint.add(GravityRotationUtil.vecPlayerToWorld(0.0D, 0.2D, 0.0D, GravityApi.getGravityDirection(this)));
               level.sendParticles(this.royalParticle(ParticleTypes.ELECTRIC_SPARK), this.kingLandingWaypoint.x + Math.cos(angle) * radius, indicator.y, this.kingLandingWaypoint.z + Math.sin(angle) * radius, 1, 0.0D, 0.02D, 0.0D, 0.0D);
            }

            return;
         }
      }

   }

   private @Nullable Vec3 findKingLandingPoint(LivingEntity target) {
      Vec3 away = this.position().subtract(target.position()).multiply(1.0D, 0.0D, 1.0D);
      double baseAngle = away.lengthSqr() > 1.0E-4D ? Math.atan2(away.z, away.x) : this.random.nextDouble() * (double)((float)Math.PI * 2F);
      double[] radii = new double[]{20.0D, 23.0D, 17.0D, 13.0D, 9.0D, 6.0D, 0.0D};
      int routeChecks = 0;
      Vec3 unroutedCandidate = null;

      for(int angleIndex = 0; angleIndex < 16; ++angleIndex) {
         double angle = baseAngle + (double)((float)angleIndex * ((float)Math.PI * 2F)) / 16.0D;

         for(double radius : radii) {
            double x = target.getX() + Math.cos(angle) * radius;
            double z = target.getZ() + Math.sin(angle) * radius;
            double y = GravityApi.isGravityInverted(this) ? target.position().y - 0.1D : this.groundYBelow(x, z, target.getY() + 1.0D) + 0.1D;
            Vec3 candidate = new Vec3(x, y, z);
            AABB box = this.getBoundingBox().move(candidate.x - this.getX(), candidate.y - this.getY(), candidate.z - this.getZ());
            if (this.royalBoxClear(box)) {
               if (unroutedCandidate == null) {
                  unroutedCandidate = candidate;
               }

               if (this.clearKingLandingRoute(candidate)) {
                  return routeChecks >= 4 ? unroutedCandidate : candidate;
               }

               ++routeChecks;
               if (routeChecks >= 4) {
                  return routeChecks >= 4 ? unroutedCandidate : candidate;
               }
            }
         }
      }

      if (unroutedCandidate != null) {
         return unroutedCandidate;
      } else {
         double fallbackY = GravityApi.isGravityInverted(this) ? target.position().y - 0.1D : this.groundYBelow(target.getX(), target.getZ(), target.getY() + 1.0D) + 0.1D;
         Vec3 fallback = new Vec3(target.getX(), fallbackY, target.getZ());
         AABB fallbackBox = this.getBoundingBox().move(fallback.x - this.getX(), fallback.y - this.getY(), fallback.z - this.getZ());
         if (this.royalBoxClear(fallbackBox)) {
            return fallback;
         } else {
            double directY = GravityApi.isGravityInverted(this) ? this.position().y - 0.1D : this.groundYBelow(this.getX(), this.getZ()) + 0.1D;
            Vec3 direct = new Vec3(this.getX(), directY, this.getZ());
            AABB directBox = this.getBoundingBox().move(direct.x - this.getX(), direct.y - this.getY(), direct.z - this.getZ());
            return this.royalBoxClear(directBox) ? direct : null;
         }
      }
   }

   private boolean clearKingLandingRoute(Vec3 destination) {
      Vec3 start = this.position();
      AABB bounds = this.getBoundingBox();

      for(int sample : LANDING_ROUTE_SAMPLE_ORDER) {
         Vec3 point = start.lerp(destination, (double)sample / 6.0D);
         AABB box = bounds.move(point.x - this.getX(), point.y - this.getY(), point.z - this.getZ());
         if (!this.royalBoxClear(box)) {
            return false;
         }
      }

      return true;
   }

   private double kingAerialWaypointY(double x, double z, LivingEntity target, double hoverOffset) {
      double groundY = this.groundYBelow(x, z, target.getY() + 1.0D);
      double desired = target.getY() + hoverOffset;
      return Mth.clamp(desired, groundY + 2.5D, Math.max(groundY + 24.0D, desired));
   }

   private void selectKingCombatWaypoint(LivingEntity target) {
      Vec3 radial = this.position().subtract(target.position()).multiply(1.0D, 0.0D, 1.0D);
      if (radial.lengthSqr() < 1.0E-4D) {
         radial = new Vec3(1.0D, 0.0D, 0.0D);
      }

      radial = radial.normalize();
      double range;
      if (this.activeDecree instanceof ShowNoMercyDecree) {
         range = 16.0D;
      } else if (this.activeDecree instanceof FightMeCowardDecree) {
         range = 20.0D;
      } else if (!(this.activeDecree instanceof ComeNoCloserDecree) && this.projectilePressure < 30 && !this.kingBeamReady()) {
         range = this.aerialCombatRangeForPhase();
      } else {
         range = 44.0D;
      }

      double rangeVariance = range >= 44.0D ? 4.0D : -6.0D;
      double currentAngle = Math.atan2(radial.z, radial.x);
      Vec3 orbitWaypoint = null;
      boolean treeBoundCombat = this.treePatrolBound && this.treePatrolCenter != null;
      double boundaryRadius = treeBoundCombat ? Math.max(32.0D, AntarchySettings.royalBoundaryRadius()) - (double)this.getBbWidth() * 0.5D : Double.POSITIVE_INFINITY;
      double hoverOffset = this.activeDecree instanceof ShowNoMercyDecree ? 2.5D : (this.phase() == RoyalBossEntity.Phase.ONE ? 8.0D : (this.phase() == RoyalBossEntity.Phase.TWO ? 6.0D : 4.0D));

      for(int angleAttempt = 0; angleAttempt < 4 && orbitWaypoint == null; ++angleAttempt) {
         double angle = currentAngle + (double)this.kingStrafeDirection * 0.62D * (double)(angleAttempt + 1);
         double candidateRange = range + (angleAttempt % 2 == 0 ? 0.0D : rangeVariance);
         double x = target.getX() + Math.cos(angle) * candidateRange;
         double z = target.getZ() + Math.sin(angle) * candidateRange;
         double y = this.kingAerialWaypointY(x, z, target, hoverOffset);
         Vec3 candidate = new Vec3(x, y, z);
         if (treeBoundCombat) {
            double dx = x - this.treePatrolCenter.x;
            double dz = z - this.treePatrolCenter.z;
            if (dx * dx + dz * dz > boundaryRadius * boundaryRadius) {
               continue;
            }
         }

         if (this.clearTreePatrolPath(candidate)) {
            orbitWaypoint = candidate;
         }
      }

      if (orbitWaypoint == null && treeBoundCombat) {
         this.kingStrafeDirection *= -1;
         double angle = currentAngle + (double)this.kingStrafeDirection * 0.62D;
         double x = target.getX() + Math.cos(angle) * range;
         double z = target.getZ() + Math.sin(angle) * range;
         double y = this.kingAerialWaypointY(x, z, target, hoverOffset);
         Vec3 candidate = new Vec3(x, y, z);
         double dx = candidate.x - this.treePatrolCenter.x;
         double dz = candidate.z - this.treePatrolCenter.z;
         if (dx * dx + dz * dz <= boundaryRadius * boundaryRadius && this.clearTreePatrolPath(candidate)) {
            orbitWaypoint = candidate;
         }
      }

      if (orbitWaypoint == null) {
         double angle = currentAngle + (double)this.kingStrafeDirection * 0.62D;
         double x = target.getX() + Math.cos(angle) * range;
         double z = target.getZ() + Math.sin(angle) * range;
         double y = this.kingAerialWaypointY(x, z, target, hoverOffset);
         orbitWaypoint = new Vec3(x, y, z);
         if (treeBoundCombat) {
            orbitWaypoint = this.findRiseInPlaceWaypoint();
         }
      }

      this.kingCombatWaypoint = orbitWaypoint;
      this.kingCombatSearchCooldown = orbitWaypoint == null ? 10 : 0;
      this.kingCombatWaypointTicks = 45 + this.random.nextInt(36);
      this.kingCombatProgressPosition = this.position();
      this.kingCombatProgressTicks = 0;
   }

   private @Nullable Vec3 findRiseInPlaceWaypoint() {
      double risenY = Math.min(this.getY() + 16.0D, this.treePatrolMaximumY);
      if (risenY - this.getY() < 4.0D) {
         return null;
      } else {
         Vec3 risen = new Vec3(this.getX(), risenY, this.getZ());
         return this.clearTreePatrolPath(risen) ? risen : null;
      }
   }

   private boolean kingBeamReady() {
      for(RoyalHead.Slot slot : RoyalHead.Slot.values()) {
         RoyalHead head = this.royalHead(slot);
         if (head.shooting() || this.attackScheduler.cooldown("beam_" + slot.name()) <= 0) {
            return true;
         }
      }

      return false;
   }

   private void stabilizeKingRotation() {
      if (this.royalFacingPoint() == null) {
         Vec3 movement = this.getDeltaMovement().multiply(1.0D, 0.0D, 1.0D);
         if (!(movement.lengthSqr() < 0.0025D)) {
            float desiredYaw = (float)(Mth.atan2(movement.z, movement.x) * 180.0D / Math.PI) - 90.0F;
            float turn = Mth.clamp(Mth.wrapDegrees(desiredYaw - this.getYRot()), -7.0F, 7.0F);
            this.setYRot(this.getYRot() + turn);
            this.yBodyRot = this.getYRot();
         }
      }
   }

   private void resetKingCombatMovement() {
      this.kingLandingStage = KingEntity.KingLandingStage.AERIAL;
      this.kingLandingStageTicks = 0;
      this.kingLandingWaypoint = null;
      this.kingCombatWaypoint = null;
      this.kingCombatProgressPosition = null;
      this.kingCombatWaypointTicks = 0;
      this.kingCombatProgressTicks = 0;
      this.kingCombatSearchCooldown = 0;
      this.kingGroundCombatWaypoint = null;
      this.kingGroundCombatWaypointTicks = 0;
      if (this.groundAssaultCooldownTicks <= 0) {
         this.groundAssaultCooldownTicks = 400;
      }

   }

   /**
    * GROID (gem-fed): APPROACH. He keeps the target in his heads' band (about 18 blocks from his centre, where the heads reach): walks in when
    * it is beyond, runs when it is far, steps back when it is under his chest, and otherwise stands squared up (the brain turns him). No strafing.
    */
   private void tickKingApproach(LivingEntity target, boolean closeQuarters) {
      if (this.attackScheduler.laneBusy(RoyalAttackLane.BODY)) {
         this.getNavigation().stop();
         this.getMoveControl().setWantedPosition(this.getX(), this.getY(), this.getZ(), 0.0D);
         return;
      }
      double want = closeQuarters ? 13.0D : 18.0D;
      double d = this.brain.read.distance();
      Vec3 radial = this.position().subtract(target.position()).multiply(1.0D, 0.0D, 1.0D);
      radial = radial.lengthSqr() < 1.0E-4D ? new Vec3(1.0D, 0.0D, 0.0D) : radial.normalize();
      if (d > want + 5.0D || d < want - 8.0D) {
         Vec3 spot = target.position().add(radial.scale(want));
         Vec3 waypoint = this.kingGroundPoint(spot.x, spot.z, target);
         double speed = d > want + 18.0D ? 1.75D : d < want - 8.0D ? 0.8D : 1.25D;
         this.getMoveControl().setWantedPosition(waypoint.x, waypoint.y, waypoint.z, speed);
      } else {
         this.getNavigation().stop();
         this.getMoveControl().setWantedPosition(this.getX(), this.getY(), this.getZ(), 0.0D);
      }
   }

   /** GROID: a brain move lifts him (the dive, Coronation): flying, his ground stage kept so he lands back into it. */
   void kingLiftOff() {
      this.getNavigation().stop();
      this.setRoyalFlying(true);
   }

   /** GROID: a brain move put him down: on the ground, fighting. */
   void kingTouchDown() {
      this.setRoyalFlying(false);
      this.kingLandingStage = KingEntity.KingLandingStage.GROUND_COMBAT;
      this.kingLandingWaypoint = null;
      this.kingCombatWaypoint = null;
   }

   private void selectKingGroundCombatWaypoint(LivingEntity target) {
      Vec3 radial = this.position().subtract(target.position()).multiply(1.0D, 0.0D, 1.0D);
      if (radial.lengthSqr() < 1.0E-4D) {
         radial = new Vec3(1.0D, 0.0D, 0.0D);
      }

      radial = radial.normalize();
      Vec3 tangent = new Vec3(-radial.z * (double)this.kingStrafeDirection, 0.0D, radial.x * (double)this.kingStrafeDirection);
      double distance = this.activeDecree instanceof CloseQuartersDecree ? 13.0D + this.random.nextDouble() * 2.0D : 19.0D + this.random.nextDouble() * 4.0D;
      Vec3 candidate = target.position().add(radial.scale(distance)).add(tangent.scale(4.0D));
      Vec3 waypoint = this.kingGroundPoint(candidate.x, candidate.z, target);
      AABB box = this.getBoundingBox().move(waypoint.x - this.getX(), waypoint.y - this.getY(), waypoint.z - this.getZ());
      if (!this.royalBoxClear(box)) {
         Vec3 radialOnly = target.position().add(radial.scale(distance));
         waypoint = this.kingGroundPoint(radialOnly.x, radialOnly.z, target);
         box = this.getBoundingBox().move(waypoint.x - this.getX(), waypoint.y - this.getY(), waypoint.z - this.getZ());
      }

      this.kingGroundCombatWaypoint = this.royalBoxClear(box) ? waypoint : this.position();
      this.kingGroundCombatWaypointTicks = 18 + this.random.nextInt(13);
      if (this.random.nextInt(4) == 0) {
         this.kingStrafeDirection *= -1;
      }

   }

   private Vec3 kingGroundPoint(double x, double z, LivingEntity target) {
      double y = GravityApi.isGravityInverted(this) ? target.getY() : this.groundYBelow(x, z, Math.max(this.getY(), target.getY()) + 1.0D);
      return new Vec3(x, y, z);
   }

   public void requestCloseQuartersAssault(LivingEntity target) {
      if (target != null && target.isAlive() && this.isRoyalFlying() && this.getTarget() != null && this.kingLandingStage == KingEntity.KingLandingStage.AERIAL && this.kingLandingRetryTicks <= 0 && this.kingLandingSearchFailedTicks <= 0) {
         this.beginKingLanding(target);
      }

   }

   public RoyalDecree.Evaluation evaluateCloseQuarters(LivingEntity target) {
      UUID targetId = target.getUUID();
      double dx = target.getX() - this.getX();
      double dz = target.getZ() - this.getZ();
      double distanceSquared = dx * dx + dz * dz;
      if (distanceSquared <= 256.0D) {
         this.closeQuartersEntered.add(targetId);
         this.closeQuartersOutsideTicks.remove(targetId);
         return RoyalDecree.Evaluation.COMPLIANT;
      } else if (!this.closeQuartersEntered.contains(targetId)) {
         return 300 - this.activeDecreeTicks >= 120 ? RoyalDecree.Evaluation.VIOLATED : RoyalDecree.Evaluation.COMPLIANT;
      } else {
         int outsideTicks = this.closeQuartersOutsideTicks.merge(targetId, 1, Integer::sum);
         return outsideTicks > 40 ? RoyalDecree.Evaluation.VIOLATED : RoyalDecree.Evaluation.COMPLIANT;
      }
   }

   public int closeQuartersCountdownTicks(LivingEntity target) {
      return this.closeQuartersEntered.contains(target.getUUID()) ? -1 : Math.max(0, 120 - (300 - this.activeDecreeTicks));
   }

   private void tickRoyalPunishment() {
      if (this.exileTarget != null || this.titheTarget != null || this.targetShotPlayer != null || this.sealedTarget != null) {
         if (this.exileTarget != null) {
            this.tickRoyalExile();
         }

         if (this.titheTarget != null) {
            this.tickRoyalTithe();
         }

         if (this.targetShotPlayer != null) {
            this.tickRoyalTargetShot();
         }

         if (this.sealedTarget != null) {
            this.tickRoyalSeal();
         }

      }
   }

   private void tickRoyalExile() {
      if (this.exileTicks-- > 0 && this.exileTarget.isAlive() && this.exileTarget.level() == this.level() && !this.isDeadOrDying()) {
         this.exileTarget.lookAt(Anchor.EYES, this.getEyePosition());
         this.exileTarget.setPose(Pose.CROUCHING);
         this.exileTarget.setShiftKeyDown(true);
         if (this.exileTicks == 1) {
            Vec3 away = this.exileTarget.position().subtract(this.position()).multiply(1.0D, 0.0D, 1.0D);
            if (away.lengthSqr() < 1.0E-4D) {
               away = this.getLookAngle().multiply(-1.0D, 0.0D, -1.0D);
            }

            away = away.normalize();
            this.exileTarget.setDeltaMovement(away.x * 2.6D, 1.35D, away.z * 2.6D);
            this.exileTarget.hasImpulse = true;
            this.playRoyalSound((SoundEvent)AntarchySoundEvents.KING_WING_FLAP.get(), 0.82F);
            Level var3 = this.level();
            if (var3 instanceof ServerLevel) {
               ServerLevel level = (ServerLevel)var3;
               this.spawnKingWingPressure(level, away);
            }

            this.exileWingAnimationPending = true;
         }

      } else {
         this.clearExile();
      }
   }

   private void tickPendingExileAnimation() {
      if (this.exileWingAnimationPending && this.attackScheduler.ready("exile_wing_animation", RoyalAttackLane.BODY)) {
         if (this.beginRoyalAttack("exile_wing_animation", RoyalAttackLane.BODY, 1, 0, 1, this.animationRecovery(55, 0, 1, 0), new RoyalAttackScheduler.Action() {
            public void onStart() {
               KingEntity.this.exileWingAnimationPending = false;
               KingEntity.this.triggerAnim("wing_action", "wing_gust");
            }
         })) {
            this.exileWingAnimationPending = false;
         }

      }
   }

   private void tickRoyalTithe() {
      if (this.titheTarget.isAlive() && this.titheTarget.level() == this.level() && !this.isDeadOrDying()) {   // GROID: the judgment menu (which held the screen meanwhile) is not ported
         if (--this.titheTicks <= 0) {
            for(int slot = 0; slot < this.titheTarget.getInventory().getContainerSize(); ++slot) {
               ItemStack stack = this.titheTarget.getInventory().getItem(slot);
               if (!stack.isEmpty() && isRoyalTitheItem(stack)) {
                  ItemStack thrown = stack.split(1);
                  this.titheTarget.getInventory().setChanged();
                  this.titheTarget.drop(thrown, true);
                  this.clearTithe();
                  return;
               }
            }

            this.clearTithe();
         }

      } else {
         this.clearTithe();
      }
   }

   private void tickRoyalTargetShot() {
      if (this.targetShotPlayer.isAlive() && this.targetShotVictim != null && this.targetShotVictim.isAlive() && this.targetShotPlayer.level() == this.level() && !this.isDeadOrDying()) {   // GROID: no judgment menu
         this.targetShotPlayer.lookAt(Anchor.EYES, this.targetShotVictim.getEyePosition());
         if (--this.targetShotTicks <= 0) {
            ItemStack ranged = findRoyalRangedItem(this.targetShotPlayer);
            if (!ranged.isEmpty()) {
               Arrow arrow = new Arrow((ServerLevel)this.level(), this.targetShotPlayer.getX(), this.targetShotPlayer.getEyeY() - 0.1D, this.targetShotPlayer.getZ());
               arrow.setOwner(this.targetShotPlayer);
               arrow.setPos(this.targetShotPlayer.getX(), this.targetShotPlayer.getEyeY() - 0.1D, this.targetShotPlayer.getZ());
               Vec3 direction = this.targetShotVictim.getEyePosition().subtract(arrow.position()).normalize();
               arrow.setDeltaMovement(direction.scale(3.0D));
               arrow.setBaseDamage(2.0D * (double)this.glimmerEchoDamageMultiplier());
               ((ServerLevel)this.level()).addFreshEntity(arrow);
               this.targetShotPlayer.displayClientMessage(Component.literal("The King takes your shot."), true);
            }

            this.clearTargetShot();
         }

      } else {
         this.clearTargetShot();
      }
   }

   private void tickRoyalSeal() {
      if (!this.sealedTarget.isAlive() || this.sealedTarget.level() != this.level() || this.isDeadOrDying() || --this.sealedTicks <= 0) {   // GROID: no judgment menu
         this.clearSeal();
      }

   }

   private void clearExile() {
      if (this.exileTarget != null && this.exileTarget.isAlive()) {
         this.exileTarget.setShiftKeyDown(false);
         this.exileTarget.setPose(Pose.STANDING);
      }

      this.exileTarget = null;
      this.exileTicks = 0;
      this.exileWingAnimationPending = false;
   }

   private void clearTithe() {
      if (this.titheTarget != null) {   // GROID: the judgment menu (which held the screen meanwhile) is not ported
         this.titheTarget.closeContainer();
      }

      this.titheTarget = null;
      this.titheTicks = 0;
   }

   private void clearTargetShot() {
      if (this.targetShotPlayer != null) {   // GROID: no judgment menu
         this.targetShotPlayer.closeContainer();
      }

      this.targetShotPlayer = null;
      this.targetShotVictim = null;
      this.targetShotTicks = 0;
   }

   private void clearSeal() {
      this.sealedTarget = null;
      this.sealedTicks = 0;
   }

   private void startTithe(ServerPlayer target) {
      this.clearTithe();
      this.titheTarget = target;
      this.titheTicks = 20;
   }

   private void startTargetShot(ServerPlayer target, ServerPlayer victim) {
      this.clearTargetShot();
      this.targetShotPlayer = target;
      this.targetShotVictim = victim;
      this.targetShotTicks = 20;
   }

   private void startSeal(ServerPlayer target) {
      this.clearSeal();
      // GROID: the seal locked the hotbar through the judgment menu (not ported): here the sealed hands are weak and slow for its five seconds
      target.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 100, 2), this);
      target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 1), this);
      this.sealedTarget = target;
      this.sealedTicks = 100;
   }

   public boolean debugActivateDecree(String id, ServerPlayer target) {
      for(RoyalDecree decree : this.decrees) {
         String decreeId = decree.translationKey().substring(decree.translationKey().lastIndexOf(46) + 1);
         if (decreeId.equalsIgnoreCase(id.replace('-', '_'))) {
            this.endDecree(this.getTarget());
            this.setActiveDecree(decree);
            this.activeDecreeTicks = 300;
            this.decreeAnnouncementTicks = 40;
            this.decreeResponseGraceTicks = 30;
            this.decreeCooldownTicks = 0;
            this.clearDecreeParticipantState();
            this.projectRoyalSound((SoundEvent)AntarchySoundEvents.KING_DECREE.get(), 1.15F, 1.0F, target);
            this.broadcastActiveDecree((ServerLevel)this.level());
            return true;
         }
      }

      return false;
   }

   public boolean debugTriggerPunishment(RoyalPunishmentType type, ServerPlayer target) {
      Level victim$t = this.level();
      if (victim$t instanceof ServerLevel level) {
         if (target.isAlive() && target.level() == level) {
            switch (type) {
               case ROYAL_EXILE:
                  this.clearExile();
                  this.exileTarget = target;
                  this.exileTicks = 25;
                  return true;
               case ROYAL_TITHE:
                  this.startTithe(target);
                  return true;
               case KINGS_TARGET:
                  ServerPlayer victim = (ServerPlayer)level.players().stream().filter((candidate) -> candidate != target && candidate.isAlive() && candidate.distanceToSqr(target) <= 4096.0D).min((left, right) -> Double.compare(left.distanceToSqr(target), right.distanceToSqr(target))).orElse(null);
                  if (victim == null) {
                     return false;
                  }

                  ItemStack ranged = findRoyalRangedItem(target);
                  if (ranged.isEmpty()) {
                     return false;
                  }

                  target.displayClientMessage(Component.literal("The King chooses your target."), true);
                  this.startTargetShot(target, victim);
                  return true;
               case KINGS_SEAL:
                  this.sealUntil = level.getGameTime() + 100L;
                  target.displayClientMessage(Component.literal("The King seals your inventory."), true);
                  level.sendParticles(this.royalParticle(KING_GOLD_DUST), target.getX(), target.getY() + 1.0D, target.getZ(), 30, 0.6D, 1.0D, 0.6D, 0.1D);
                  this.startSeal(target);
                  return true;
               default:
                  return false;
            }
         }
      }

      return false;
   }

   private static boolean isRoyalTitheItem(ItemStack stack) {
      return stack.is(Items.ARROW) || stack.is(Items.BREAD) || stack.is(Items.COBBLESTONE) || stack.is(Items.POTION);
   }

   private static ItemStack findRoyalRangedItem(ServerPlayer player) {
      for(ItemStack stack : player.getInventory().items) {
         if (stack.getItem() instanceof BowItem || stack.getItem() instanceof CrossbowItem) {
            return stack;
         }
      }

      return ItemStack.EMPTY;
   }

   private void trackBehavior(LivingEntity target) {
      double distance = (double)target.distanceTo(this);
      this.bumpBehavior(KingEntity.Behavior.AIRBORNE, !target.onGround() && !target.isPassenger() ? 1 : -1);
      this.bumpBehavior(KingEntity.Behavior.SPRINTING, target.isSprinting() ? 1 : -1);
      this.bumpBehavior(KingEntity.Behavior.HUGGING, distance <= 10.0D ? 1 : -1);
      this.bumpBehavior(KingEntity.Behavior.KEEPING_FAR, distance >= 22.0D ? 1 : -1);
      this.bumpBehavior(KingEntity.Behavior.RETREATING, distance > 20.0D && target.getDeltaMovement().horizontalDistanceSqr() > 0.02D && target.position().subtract(this.position()).dot(target.getDeltaMovement()) > 0.0D ? 1 : -1);
   }

   private void bumpBehavior(KingEntity.Behavior behavior, int delta) {
      int updated = Math.max(0, Math.min(12, this.behaviorScores.getOrDefault(behavior, 0) + delta));
      this.behaviorScores.put(behavior, updated);
   }

   public int behaviorScore(KingEntity.Behavior behavior) {
      return this.behaviorScores.getOrDefault(behavior, 0);
   }

   public void setDecreeRetreatPressure(boolean value) {
      this.decreeRetreatPressure = value;
   }

   private void tickKingWholeBody(final ServerLevel level, final LivingEntity target) {
      if (!this.isRoyalRecoveryActive()) {
         if (this.activeDecree == null && !this.decreeRetreatPressure && this.brain.act()) {
            this.tickKingElementalProjectiles(level, target);
            return;
         }

         boolean skyIsMine = this.activeDecree instanceof SkyIsMineDecree;
         boolean forceFar = this.decreeRetreatPressure || this.activeDecree instanceof ComeNoCloserDecree;
         if (forceFar || this.activeDecree != null || !this.tryStartRoyalCharge(level, target)) {
            double distance = (double)target.distanceTo(this);
            if (this.attackScheduler.ready("stomp", RoyalAttackLane.BODY) && distance <= 15.0D && this.beginRoyalAttack("stomp", RoyalAttackLane.BODY, this.stompCooldownForPhase(skyIsMine), 18, 1, 18, new RoyalAttackScheduler.Action() {
               public void onStart() {
                  KingEntity.this.triggerAnim("body_action", "stomp");
                  KingEntity.this.playRoyalSound((SoundEvent)AntarchySoundEvents.KING_ROAR.get(), 0.7F);
               }

               public void onWindup(int elapsedTicks, int remainingTicks) {
                  if (elapsedTicks % 2 == 0) {
                     KingEntity.this.sendStompRing(level);
                  }

               }

               public void onActive(int elapsedTicks) {
                  KingEntity.this.performStomp(level, target);
               }
            })) {
               if (skyIsMine) {
                  this.getMoveControl().setWantedPosition(this.getX(), target.getY(), this.getZ(), 1.2D);
               }
            } else if ((!this.attackScheduler.ready("wing_gust", RoyalAttackLane.BODY) || !(distance <= 22.0D) || !forceFar && this.random.nextInt(this.phase() == RoyalBossEntity.Phase.ONE ? 3 : 2) != 0 || !this.beginRoyalAttack("wing_gust", RoyalAttackLane.BODY, this.wingGustCooldownForPhase(), 14, 1, this.animationRecovery(55, 14, 1, 16), new RoyalAttackScheduler.Action() {
               public void onStart() {
                  KingEntity.this.triggerAnim("wing_action", "wing_gust");
                  KingEntity.this.playRoyalSound((SoundEvent)AntarchySoundEvents.KING_WING_FLAP.get(), 0.85F);
               }

               public void onActive(int elapsedTicks) {
                  KingEntity.this.performWingGust(level, target);
               }
            })) && this.attackScheduler.ready("royal_muster", RoyalAttackLane.BODY) && !this.findRoyalMusterTargets(level).isEmpty() && (forceFar || this.random.nextInt(this.phase() == RoyalBossEntity.Phase.THREE ? 3 : 4) == 0) && this.beginRoyalAttack("royal_muster", RoyalAttackLane.BODY, AntarchySettings.kingRoyalMusterCooldownTicks(), AntarchySettings.kingRoyalMusterWindupTicks(), 1, this.animationRecovery(59, AntarchySettings.kingRoyalMusterWindupTicks(), 1, 20), new RoyalAttackScheduler.Action() {
               public void onStart() {
                  KingEntity.this.triggerAnim("body_action", "minion_spawn");
                  KingEntity.this.playRoyalSound((SoundEvent)AntarchySoundEvents.KING_DECREE_CAST.get(), 0.34F, 0.72F);
                  level.sendParticles(KingEntity.this.royalParticle(KingEntity.KING_GOLD_DUST), KingEntity.this.getX(), KingEntity.this.getY() + 2.0D, KingEntity.this.getZ(), 36, 5.0D, 2.0D, 5.0D, 0.12D);
               }

               public void onActive(int elapsedTicks) {
                  KingEntity.this.performRoyalMuster(level);
               }

               public void onComplete() {
                  KingEntity.this.playRoyalSound((SoundEvent)AntarchySoundEvents.KING_ROAR.get(), 0.62F);
               }
            })) {
            }

            if (forceFar && (double)target.distanceTo(this) < 18.0D) {
               Vec3 away = this.position().subtract(target.position()).normalize().scale(24.0D);
               double ax = this.getX() + away.x;
               double az = this.getZ() + away.z;
               double ay = this.groundYBelow(ax, az) + 6.0D + 6.0D;
               this.getMoveControl().setWantedPosition(ax, ay, az, 1.3D);
            }

            this.tickKingElementalProjectiles(level, target);
         }
      }
   }

   private boolean tryStartRoyalCharge(final ServerLevel level, final LivingEntity target) {
      double distance = (double)this.distanceTo(target);
      return this.royalChargeOpeningDelayTicks <= 0 && !this.attackScheduler.laneBusy(RoyalAttackLane.BODY) && this.kingLandingStage == KingEntity.KingLandingStage.AERIAL && !(distance < 10.0D) && !(distance > 50.0D) && !this.attackScheduler.laneBusy(RoyalAttackLane.LEFT_HEAD) && !this.attackScheduler.laneBusy(RoyalAttackLane.CENTER_HEAD) && !this.attackScheduler.laneBusy(RoyalAttackLane.RIGHT_HEAD) && this.attackScheduler.ready("royal_charge", RoyalAttackLane.MOVEMENT) ? this.beginRoyalAttack("royal_charge", RoyalAttackLane.MOVEMENT, this.royalChargeCooldownForPhase(), 28, 18, 18, new RoyalAttackScheduler.Action() {
         public void onStart() {
            KingEntity.this.royalChargeActive = true;
            KingEntity.this.royalChargeHitTargets.clear();
            KingEntity.this.lockRoyalChargeDirection(target);
            KingEntity.this.getNavigation().stop();
            KingEntity.this.setDeltaMovement(KingEntity.this.getDeltaMovement().scale(0.2D));
            KingEntity.this.triggerAnim("wing_action", "wing_gust");
            KingEntity.this.playRoyalSound((SoundEvent)AntarchySoundEvents.KING_WING_FLAP.get(), 0.55F, 0.78F);
         }

         public void onWindup(int elapsedTicks, int remainingTicks) {
            KingEntity.this.getNavigation().stop();
            KingEntity.this.setDeltaMovement(KingEntity.this.getDeltaMovement().scale(0.72D));
            if (target.isAlive() && target.level() == level && remainingTicks > 16) {
               KingEntity.this.lockRoyalChargeDirection(target);
            }

            KingEntity.this.sendRoyalChargeTelegraph(level, elapsedTicks);
         }

         public void onActive(int elapsedTicks) {
            KingEntity.this.setRoyalFlying(true);
            KingEntity.this.setDeltaMovement(KingEntity.this.royalChargeDirection.scale(2.35D));
            KingEntity.this.hasImpulse = true;
            KingEntity.this.applyRoyalChargeHits(level);
            level.sendParticles(KingEntity.this.royalParticle((ParticleOptions)(elapsedTicks % 3 == 0 ? ParticleTypes.END_ROD : KingEntity.KING_GOLD_DUST)), KingEntity.this.getX(), KingEntity.this.getY() + (double)KingEntity.this.getBbHeight() * 0.5D, KingEntity.this.getZ(), 6, (double)KingEntity.this.getBbWidth() * 0.3D, (double)KingEntity.this.getBbHeight() * 0.22D, (double)KingEntity.this.getBbWidth() * 0.3D, 0.03D);
            if (elapsedTicks == 17) {
               KingEntity.this.setDeltaMovement(KingEntity.this.getDeltaMovement().scale(0.12D));
            }

         }

         public void onComplete() {
            KingEntity.this.royalChargeActive = false;
            KingEntity.this.royalChargeDirection = Vec3.ZERO;
            KingEntity.this.royalChargeHitTargets.clear();
            KingEntity.this.setDeltaMovement(KingEntity.this.getDeltaMovement().scale(0.2D));
            KingEntity.this.startRoyalRecovery(16);
         }
      }) : false;
   }

   private void lockRoyalChargeDirection(LivingEntity target) {
      Vec3 aimPoint = target.getEyePosition().add(target.getDeltaMovement().scale(4.0D));
      Vec3 direction = aimPoint.subtract(this.position().add(0.0D, (double)this.getBbHeight() * 0.5D, 0.0D));
      if (direction.lengthSqr() > 1.0E-4D) {
         this.royalChargeDirection = direction.normalize();
         this.getLookControl().setLookAt(aimPoint.x, aimPoint.y, aimPoint.z, 30.0F, 30.0F);
      }

   }

   private void sendRoyalChargeTelegraph(ServerLevel level, int elapsedTicks) {
      if (!(this.royalChargeDirection.lengthSqr() < 1.0E-4D) && elapsedTicks % 2 == 0) {
         Vec3 origin = this.position().add(0.0D, (double)this.getBbHeight() * 0.5D, 0.0D);
         double length = 12.0D + (double)elapsedTicks * 1.25D;
         int samples = Math.max(6, (int)(length / 2.5D));
         Vec3 flatDirection = this.royalChargeDirection.multiply(1.0D, 0.0D, 1.0D);
         Vec3 side = flatDirection.lengthSqr() > 1.0E-4D ? (new Vec3(-flatDirection.z, 0.0D, flatDirection.x)).normalize().scale(8.0D) : Vec3.ZERO;

         for(int sample = 1; sample <= samples; ++sample) {
            Vec3 point = origin.add(this.royalChargeDirection.scale(length * (double)sample / (double)samples));
            level.sendParticles(this.royalParticle((ParticleOptions)(sample % 4 == 0 ? ParticleTypes.END_ROD : KING_GOLD_DUST)), point.x, point.y, point.z, 1, 0.025D, 0.025D, 0.025D, 0.0D);
            level.sendParticles(this.royalParticle(KING_WHITE_DUST), point.x + side.x, point.y, point.z + side.z, 1, 0.025D, 0.025D, 0.025D, 0.0D);
            level.sendParticles(this.royalParticle(KING_WHITE_DUST), point.x - side.x, point.y, point.z - side.z, 1, 0.025D, 0.025D, 0.025D, 0.0D);
         }

      }
   }

   private void applyRoyalChargeHits(ServerLevel level) {
      AABB hitBox = this.getBoundingBox().inflate(2.25D);
      Vec3 center = this.position().add(0.0D, (double)this.getBbHeight() * 0.5D, 0.0D);

      for(LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, hitBox, (entity) -> entity.isAlive() && entity instanceof Player && this.canDamageWithRoyalAttack(entity))) {
         Vec3 offset = living.position().add(0.0D, (double)living.getBbHeight() * 0.5D, 0.0D).subtract(center);
         Vec3 lateral = offset.subtract(this.royalChargeDirection.scale(offset.dot(this.royalChargeDirection)));
         double laneReach = 8.0D + (double)living.getBbWidth() * 0.5D;
         if (!(lateral.lengthSqr() > laneReach * laneReach) && this.royalChargeHitTargets.add(living.getUUID())) {
            living.hurt(this.damageSources().mobAttack(this), this.scaleRoyalDamage(12.0D));
            Vec3 lift = GravityRotationUtil.vecPlayerToWorld(0.0D, 0.45D, 0.0D, GravityApi.getGravityDirection(living));
            this.addGravityAwareImpulse(living, this.royalChargeDirection.scale(2.1D).add(lift));
            living.hasImpulse = true;
            living.hurtMarked = true;
            this.markDecreeDisplaced(living);
            level.sendParticles(this.royalParticle(ParticleTypes.END_ROD), living.getX(), living.getY() + (double)living.getBbHeight() * 0.5D, living.getZ(), 18, 0.55D, 0.7D, 0.55D, 0.08D);
         }
      }

   }

   private int royalChargeCooldownForPhase() {
      short var10000;
      switch (this.phase()) {
         case ONE:
            var10000 = 300;
            break;
         case TWO:
            var10000 = 250;
            break;
         case THREE:
            var10000 = 210;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      return var10000;
   }

   private int groundAssaultTicksForPhase() {
      short var10000;
      switch (this.phase()) {
         case ONE:
            var10000 = 400;
            break;
         case TWO:
            var10000 = 480;
            break;
         case THREE:
            var10000 = 560;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      return var10000;
   }

   private double aerialCombatRangeForPhase() {
      double var10000;
      switch (this.phase()) {
         case ONE:
            var10000 = 34.0D;
            break;
         case TWO:
            var10000 = 29.0D;
            break;
         case THREE:
            var10000 = 24.0D;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      return var10000;
   }

   private int stompCooldownForPhase(boolean skyIsMine) {
      double var10000;
      switch (this.phase()) {
         case ONE:
            var10000 = 1.0D;
            break;
         case TWO:
            var10000 = 0.88D;
            break;
         case THREE:
            var10000 = 0.72D;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      double scale = var10000;
      int cooldown = Mth.floor(220.0D * scale);
      return skyIsMine ? cooldown / 2 : cooldown;
   }

   private int wingGustCooldownForPhase() {
      double var10000;
      switch (this.phase()) {
         case ONE:
            var10000 = 1.0D;
            break;
         case TWO:
            var10000 = 0.88D;
            break;
         case THREE:
            var10000 = 0.72D;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      double scale = var10000;
      return Mth.floor(320.0D * scale);
   }

   private List<Mob> findRoyalMusterTargets(ServerLevel level) {
      double radius = AntarchySettings.kingRoyalMusterRadius();
      return level.getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(radius), (mob) -> mob.isAlive() && mob != this && (mob.getType().getCategory() == MobCategory.MONSTER || mob instanceof Enemy) && !(mob instanceof RoyalBossEntity) && RoyalEffectEligibility.canApplyCommanded(mob));
   }

   private void performRoyalMuster(ServerLevel level) {
      MobEffect commanded = RoyalEffectHooks.commandedHolder();
      if (commanded != null) {
         int applied = 0;

         for(Mob mob : this.findRoyalMusterTargets(level)) {
            if (applied >= AntarchySettings.kingRoyalMusterCap()) {
               break;
            }

            if (mob.addEffect(new MobEffectInstance(commanded, AntarchySettings.kingRoyalMusterDurationTicks()), this)) {
               ++applied;
               level.sendParticles(this.royalParticle(ParticleTypes.HAPPY_VILLAGER), mob.getX(), mob.getY() + (double)mob.getBbHeight() + 0.3D, mob.getZ(), 5, 0.3D, 0.2D, 0.3D, 0.02D);
            }
         }

         if (applied > 0) {
            this.playRoyalSound((SoundEvent)AntarchySoundEvents.KING_DECREE_CAST.get(), 0.34F, 0.95F);
         }

      }
   }

   private int kingElementalCooldown(int baseTicks) {
      double var10000;
      switch (this.phase()) {
         case ONE:
            var10000 = 1.0D;
            break;
         case TWO:
            var10000 = 0.88D;
            break;
         case THREE:
            var10000 = 0.75D;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      double scale = var10000;
      return Math.max(1, Mth.floor((double)baseTicks * scale));
   }

   private boolean tryStartStaggeredVolley(final ServerLevel level, final LivingEntity target, double distance) {
      return this.phase() == RoyalBossEntity.Phase.THREE && !(distance < 14.0D) && !(distance > 48.0D) && !this.attackScheduler.laneBusy(RoyalAttackLane.LEFT_HEAD) && !this.attackScheduler.laneBusy(RoyalAttackLane.CENTER_HEAD) && !this.attackScheduler.laneBusy(RoyalAttackLane.RIGHT_HEAD) ? this.beginRoyalAttack("staggered_volley", RoyalAttackLane.HAZARD, 240, 10, 31, 12, new RoyalAttackScheduler.Action() {
         public void onStart() {
            KingEntity.this.playRoyalSound((SoundEvent)AntarchySoundEvents.KING_DECREE_CAST.get(), 0.3F, 1.2F);
         }

         public void onActive(int elapsedTicks) {
            if (target.isAlive() && target.level() == level && elapsedTicks % 15 == 0) {
               KingEntity var10000 = KingEntity.this;
               ServerLevel var10001 = level;
               LivingEntity var10002 = target;
               RoyalHead.Slot var10003;
               switch (elapsedTicks / 15) {
                  case 0:
                     var10003 = RoyalHead.Slot.LEFT;
                     break;
                  case 1:
                     var10003 = RoyalHead.Slot.CENTER;
                     break;
                  default:
                     var10003 = RoyalHead.Slot.RIGHT;
               }

               var10000.fireStaggeredVolleyShot(var10001, var10002, var10003);
            }
         }
      }) : false;
   }

   private void fireStaggeredVolleyShot(ServerLevel level, LivingEntity target, RoyalHead.Slot slot) {
      RoyalHead head = this.royalHead(slot);
      if (head.readyToAttack() && !this.attackScheduler.laneBusy(this.headLane(head))) {
         this.triggerAnim(slot.controllerName(), "shoot");
      }

      Vec3 origin = this.headAnchor(head);
      if (slot == RoyalHead.Slot.CENTER) {
         Vec3 direction = target.getEyePosition().subtract(origin).normalize();
         RoyalBoltEntity bolt = new RoyalBoltEntity((EntityType)AntarchyObjects.ROYAL_BOLT.get(), level);
         bolt.setOwner(this);
         bolt.setElement(RoyalBeamElement.KING_GOLD);
         bolt.setPos(origin.x, origin.y, origin.z);
         bolt.shoot(direction.x, direction.y, direction.z, 1.55F, 1.0F);
         GlimmerEchoes.markSummon(this, bolt);
         level.addFreshEntity(bolt);
         this.playRoyalSound((SoundEvent)AntarchySoundEvents.KING_BEAM_SHOOT.get(), 1.15F);
      } else {
         RoyalBeamElement element = slot == RoyalHead.Slot.LEFT ? RoyalBeamElement.FIRE : RoyalBeamElement.ICE;
         Vec3 direction = RoyalElementalProjectileEntity.aimDirection(origin, target, element);
         level.addFreshEntity(RoyalElementalProjectileEntity.create(level, this, element, origin, direction));
         this.playRoyalSound(slot == RoyalHead.Slot.LEFT ? (SoundEvent)AntarchySoundEvents.KING_FIREBALL_SHOOT.get() : (SoundEvent)AntarchySoundEvents.KING_BEAM_SHOOT.get(), 0.6F);
      }
   }

   private void tickKingElementalProjectiles(final ServerLevel level, final LivingEntity target) {
      double distance = (double)this.distanceTo(target);
      if (!this.tryStartStaggeredVolley(level, target, distance)) {
         String[] candidates = new String[]{"fireball", "iceball", "ice_spikes"};
         String selected = this.attackScheduler.chooseWeighted(candidates, (id) -> {
            boolean var10000;
            switch (id) {
               case "fireball":
                  var10000 = distance >= 14.0D && distance <= 48.0D && this.fireballCooldownTicks <= 0 && this.royalHead(RoyalHead.Slot.LEFT).readyToAttack();
                  break;
               case "iceball":
                  var10000 = distance >= 10.0D && distance <= 42.0D && this.iceballCooldownTicks <= 0 && this.royalHead(RoyalHead.Slot.RIGHT).readyToAttack();
                  break;
               default:
                  var10000 = distance <= 36.0D && this.iceSpikeCooldownTicks <= 0 && this.royalHead(RoyalHead.Slot.RIGHT).readyToAttack();
            }

            boolean ready = (boolean)var10000;
            if (!ready) {
               return 0;
            } else {
               int weight$v;   // GROID: the decompiler reused the boolean above for this int
               switch (id) {
                  case "fireball":
                     weight$v = this.behaviorScore(KingEntity.Behavior.KEEPING_FAR) + 4;
                     break;
                  case "iceball":
                     weight$v = this.behaviorScore(KingEntity.Behavior.RETREATING) + 4;
                     break;
                  default:
                     weight$v = this.behaviorScore(KingEntity.Behavior.HUGGING) + 3;
               }

               return weight$v;
            }
         }, this.random);
         if (selected != null) {
            if ("fireball".equals(selected)) {
               if (!this.beginRoyalAttack("fireball", RoyalAttackLane.LEFT_HEAD, this.kingElementalCooldown(AntarchySettings.kingFireballCooldownTicks()), 14, 1, 5, new RoyalAttackScheduler.Action() {
                  public void onStart() {
                     KingEntity.this.triggerAnim(RoyalHead.Slot.LEFT.controllerName(), "shoot");
                  }

                  public void onActive(int elapsedTicks) {
                     Vec3 origin = KingEntity.this.headAnchor(KingEntity.this.royalHead(RoyalHead.Slot.LEFT));
                     Vec3 direction = RoyalElementalProjectileEntity.aimDirection(origin, target, RoyalBeamElement.FIRE);
                     RoyalElementalProjectileEntity fireball = RoyalElementalProjectileEntity.create(level, KingEntity.this, RoyalBeamElement.FIRE, origin, direction);
                     level.addFreshEntity(fireball);
                     if (KingEntity.this.random.nextInt(5) == 0) {
                        KingEntity.this.playRoyalSound((SoundEvent)AntarchySoundEvents.KING_FIREBALL_SHOOT.get(), 0.18F, 0.9F);
                     }

                  }
               })) {
                  return;
               }

               this.fireballCooldownTicks = this.scaledRoyalCooldown(this.kingElementalCooldown(AntarchySettings.kingFireballCooldownTicks()));
            } else if ("iceball".equals(selected)) {
               if (!this.beginRoyalAttack("iceball", RoyalAttackLane.RIGHT_HEAD, this.kingElementalCooldown(AntarchySettings.kingIceballCooldownTicks()), 16, 1, 5, new RoyalAttackScheduler.Action() {
                  public void onStart() {
                     KingEntity.this.triggerAnim(RoyalHead.Slot.RIGHT.controllerName(), "shoot");
                  }

                  public void onActive(int elapsedTicks) {
                     Vec3 origin = KingEntity.this.headAnchor(KingEntity.this.royalHead(RoyalHead.Slot.RIGHT));
                     Vec3 direction = RoyalElementalProjectileEntity.aimDirection(origin, target, RoyalBeamElement.ICE);
                     RoyalElementalProjectileEntity iceball = RoyalElementalProjectileEntity.create(level, KingEntity.this, RoyalBeamElement.ICE, origin, direction);
                     level.addFreshEntity(iceball);
                     KingEntity.this.playRoyalSound((SoundEvent)AntarchySoundEvents.KING_BEAM_SHOOT.get(), 1.2F);
                  }
               })) {
                  return;
               }

               this.iceballCooldownTicks = this.scaledRoyalCooldown(this.kingElementalCooldown(AntarchySettings.kingIceballCooldownTicks()));
            } else {
               if (!this.beginRoyalAttack("ice_spikes", RoyalAttackLane.RIGHT_HEAD, this.kingElementalCooldown(AntarchySettings.kingIceSpikeCooldownTicks()), 20, 1, 5, new RoyalAttackScheduler.Action() {
                  public void onStart() {
                     KingEntity.this.iceSpikeAimPoint = target.position();
                     KingEntity.this.triggerAnim(RoyalHead.Slot.RIGHT.controllerName(), "shoot");
                  }

                  public void onWindup(int elapsedTicks, int remainingTicks) {
                     if (remainingTicks > 8 && target.isAlive() && target.level() == level) {
                        KingEntity.this.iceSpikeAimPoint = target.position();
                     }

                     if (elapsedTicks % 2 == 0) {
                        KingEntity.this.sendIceSpikeMarkers(level);
                     }

                  }

                  public void onActive(int elapsedTicks) {
                     KingEntity.this.raiseIceSpikes(level);
                     KingEntity.this.playRoyalSound((SoundEvent)AntarchySoundEvents.KING_ICE_SPIKES.get(), 0.28F, 0.8F);
                  }
               })) {
                  return;
               }

               this.iceSpikeCooldownTicks = this.scaledRoyalCooldown(this.kingElementalCooldown(AntarchySettings.kingIceSpikeCooldownTicks()));
            }

         }
      }
   }

   private List<Vec3> iceSpikePoints() {
      Vec3 start = this.position();
      Vec3 end = this.iceSpikeAimPoint;
      List<Vec3> points = new ArrayList();
      Vec3 line = end.subtract(start).multiply(1.0D, 0.0D, 1.0D);
      double reach = line.length();
      if (reach < 6.0D) {
         for(int index = 0; index < 8; ++index) {
            double angle = (double)(((float)Math.PI * 2F) * (float)index) / 8.0D;
            double x = end.x + Math.cos(angle) * 2.5D;
            double z = end.z + Math.sin(angle) * 2.5D;
            points.add(new Vec3(x, this.groundYBelow(x, z, end.y + 1.0D) + 0.1D, z));
         }

         return points;
      } else {
         line = line.scale(1.0D / reach);
         Vec3 side = new Vec3(-line.z, 0.0D, line.x);
         double firstDistance = Math.max(4.0D, reach - 16.0D);

         for(int i = 0; i < 5; ++i) {
            Vec3 center = start.add(line.scale(firstDistance + (double)i * 4.0D));
            double[] offsets = i % 2 == 1 ? new double[]{-2.0D, 0.0D, 2.0D} : new double[]{0.0D};

            for(double offset : offsets) {
               Vec3 point = center.add(side.scale(offset));
               points.add(new Vec3(point.x, this.groundYBelow(point.x, point.z, end.y + 1.0D) + 0.1D, point.z));
            }
         }

         return points;
      }
   }

   private void sendIceSpikeMarkers(ServerLevel level) {
      for(Vec3 point : this.iceSpikePoints()) {
         level.sendParticles(this.royalParticle(ParticleTypes.SNOWFLAKE), point.x, point.y + 0.2D, point.z, 2, 0.5D, 0.05D, 0.5D, 0.0D);
      }

   }

   private void raiseIceSpikes(ServerLevel level) {
      for(Vec3 point : this.iceSpikePoints()) {
         level.addFreshEntity(RoyalIceSpikeEntity.create(level, point, this));
      }

   }

   private void sendStompRing(ServerLevel level) {
      double y = GravityApi.isGravityInverted(this) ? this.getY() + 0.2D : this.groundYBelow(this.getX(), this.getZ()) + 0.2D;

      for(int index = 0; index < 48; ++index) {
         double angle = (double)(((float)Math.PI * 2F) * (float)index) / 48.0D;
         level.sendParticles(this.royalParticle(ParticleTypes.ELECTRIC_SPARK), this.getX() + Math.cos(angle) * 22.0D, y, this.getZ() + Math.sin(angle) * 22.0D, 1, 0.0D, 0.02D, 0.0D, 0.0D);
      }

   }

   private void performStomp(ServerLevel level, LivingEntity target) {
      DamageSource source = this.damageSources().mobAttack(this);
      float base = this.royalAttackDamage() * 1.4F;

      for(LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(22.0D), (e) -> e.isAlive() && e instanceof Player && this.canDamageWithRoyalAttack(e) && !((Player)e).isCreative() && !e.isSpectator())) {
         if (!(living.position().subtract(this.position()).multiply(1.0D, 0.0D, 1.0D).lengthSqr() > 484.0D)) {
            double distance = Math.max(1.0D, (double)living.distanceTo(this));
            float falloff = (float)Math.max(0.2D, 1.0D - distance / 28.0D);
            living.hurt(source, base * falloff);
            Vec3 push = living.position().subtract(this.position()).normalize().scale(2.4D * (double)falloff);
            Vec3 vertical = GravityRotationUtil.vecPlayerToWorld(0.0D, 0.85D, 0.0D, GravityApi.getGravityDirection(living));
            this.addGravityAwareImpulse(living, (new Vec3(push.x, 0.0D, push.z)).add(vertical));
            living.hasImpulse = true;
            living.hurtMarked = true;
            this.markDecreeDisplaced(living);
         }
      }

      if (!this.isGlimmerEcho()) {
         RoyalBlockDestruction.destroySphere(level, this, new Vec3(this.getX(), this.getY(), this.getZ()), 7.5D, 96, 80.0D, 0.15F);
      }

      level.sendParticles(this.royalParticle(ParticleTypes.EXPLOSION_EMITTER), this.getX(), this.getY(), this.getZ(), 6, 4.0D, 0.5D, 4.0D, 0.0D);
      this.playRoyalSound((SoundEvent)AntarchySoundEvents.KING_STOMP.get(), 0.8F);
   }

   private void performWingGust(ServerLevel level, LivingEntity target) {
      Vec3 flat = this.getForward().multiply(1.0D, 0.0D, 1.0D);
      Vec3 forward = flat.lengthSqr() < 1.0E-4D ? target.position().subtract(this.position()).multiply(1.0D, 0.0D, 1.0D).normalize() : flat.normalize();

      for(LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(22.0D), (e) -> e.isAlive() && e instanceof Player && this.canDamageWithRoyalAttack(e) && !((Player)e).isCreative() && !e.isSpectator())) {
         Vec3 toTarget = living.position().subtract(this.position()).multiply(1.0D, 0.0D, 1.0D);
         if (!(toTarget.lengthSqr() < 1.0E-4D) && !(toTarget.lengthSqr() > 484.0D) && !(forward.dot(toTarget.normalize()) < 0.1D)) {
            Vec3 push = toTarget.normalize().scale(3.2D);
            living.setDeltaMovement(living.getDeltaMovement().add(push.x, 0.5D, push.z));
            living.hasImpulse = true;
            living.hurtMarked = true;
            this.markDecreeDisplaced(living);
            living.hurt(this.damageSources().mobAttack(this), this.scaleRoyalDamage(6.0D));
         }
      }

      this.spawnKingWingPressure(level, forward);
      level.sendParticles(this.royalParticle(ParticleTypes.SWEEP_ATTACK), this.getX() + forward.x * 6.0D, this.getY() + 4.0D, this.getZ() + forward.z * 6.0D, 12, 4.0D, 2.0D, 4.0D, 0.0D);
   }

   private void spawnKingWingPressure(ServerLevel level, Vec3 forward) {
      Vec3 side = new Vec3(-forward.z, 0.0D, forward.x);
      Vec3 origin = this.position().add(0.0D, (double)this.getBbHeight() * 0.55D, 0.0D);

      for(int band = 1; band <= 5; ++band) {
         double distance = (double)band * 3.0D;
         double width = 1.2D + (double)band * 1.05D;

         for(int sample = -3; sample <= 3; ++sample) {
            Vec3 point = origin.add(forward.scale(distance)).add(side.scale(width * (double)sample / 3.0D));
            Vec3 velocity = forward.scale(0.18D + (double)band * 0.015D).add(0.0D, 0.025D, 0.0D);
            level.sendParticles(this.royalParticle((ParticleOptions)(sample % 2 == 0 ? KING_WHITE_DUST : ParticleTypes.CLOUD)), point.x, point.y, point.z, 0, velocity.x, velocity.y, velocity.z, 1.0D);
         }
      }

   }

   private void tickDecree(ServerLevel level, @Nullable LivingEntity target) {
      if (!this.isRoyalRecoveryActive() || this.activeDecree != null) {
         List<ServerPlayer> participants = this.royalEncounterPlayers(level);
         if (participants.isEmpty()) {
            if (this.activeDecree != null) {
               this.endDecree(target);
            }

            this.setActiveDecree((RoyalDecree)null);
            this.activeDecreeTicks = 0;
            this.decreeAnnouncementTicks = 0;
            this.decreeRetreatPressure = false;
         } else {
            if (this.activeDecree == null) {
               if (target == null || this.decreeCooldownTicks-- > 0) {
                  return;
               }

               int decreeCooldown = this.decreeCooldownForPhase();
               if (!this.beginRoyalAttack("decree", RoyalAttackLane.DECREE, decreeCooldown, 300)) {
                  return;
               }

               this.activeDecreeTicks = 300;
               this.decreeAnnouncementTicks = 40;
               this.decreeResponseGraceTicks = 30;
               this.setActiveDecree(this.pickDecree(target));
               this.decreeRetreatPressure = false;
               this.clearDecreeParticipantState();
               this.kingCombatWaypoint = null;
               this.startDecreeProclamation();
               this.playRoyalSound((SoundEvent)AntarchySoundEvents.KING_DECREE_CAST.get(), 0.34F, 0.9F + this.random.nextFloat() * 0.15F);
               this.playRoyalSound((SoundEvent)AntarchySoundEvents.KING_ROAR.get(), 0.8F + this.random.nextFloat() * 0.12F);
               this.projectRoyalSound((SoundEvent)AntarchySoundEvents.KING_DECREE.get(), 1.15F, 1.0F, target);
               this.broadcastActiveDecree(level, participants);
            }

            this.broadcastActiveDecree(level, participants);
            if (this.decreeAnnouncementTicks > 0) {
               if (--this.decreeAnnouncementTicks == 0 && this.activeDecree instanceof ShowNoMercyDecree) {
                  for(ServerPlayer participant : participants) {
                     this.lastPlayerDamageTime.put(participant.getUUID(), level.getGameTime());
                  }
               }

            } else {
               long gameTime = level.getGameTime();
               boolean anyParticipantActive = false;

               for(ServerPlayer participant : participants) {
                  UUID participantId = participant.getUUID();
                  if (!this.decreeViolators.contains(participantId) && !this.decreeObedient.contains(participantId)) {
                     if (this.activeDecreeTicks % 20 == 0) {
                        int deadlineTicks = this.activeDecree.countdownTicks(this, participant);
                        int countdownTicks = deadlineTicks >= 0 ? deadlineTicks : this.activeDecreeTicks;
                        int seconds = Math.max(0, (countdownTicks + 19) / 20);
                        ChatFormatting countdownColor = seconds <= 3 ? ChatFormatting.RED : ChatFormatting.GOLD;
                        participant.displayClientMessage(Component.empty().append(Component.translatable(this.activeDecree.translationKey()).withStyle(new ChatFormatting[]{ChatFormatting.GOLD, ChatFormatting.BOLD})).append(Component.literal("  " + seconds).withStyle(new ChatFormatting[]{countdownColor, ChatFormatting.BOLD})), true);
                        float volume = seconds <= 3 ? 0.8F : 0.45F;
                        float pitch = 1.0F + (float)Math.max(0, 15 - seconds) * 0.035F;
                        participant.playNotifySound(SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, volume, pitch);
                     }

                     this.activeDecree.apply(level, this, participant);
                     if (this.activeDecree == null) {
                        return;
                     }

                     if (this.isKingMovementAffecting(participant)) {
                        this.markDecreeDisplaced(participant);
                     }

                     if (this.isDecreeDisplacementGraced(participant, gameTime)) {
                        this.activeDecree.onKingDisplaced(participant);
                        this.closeQuartersOutsideTicks.remove(participantId);
                        anyParticipantActive = true;
                     } else {
                        RoyalDecree.Evaluation evaluation = this.activeDecree.evaluate(level, this, participant);
                        if (evaluation == RoyalDecree.Evaluation.VIOLATED && this.decreeResponseGraceTicks <= 0) {
                           this.violateDecree(participant);
                        } else if (evaluation == RoyalDecree.Evaluation.COMPLETE) {
                           this.decreeObedient.add(participantId);
                           participant.connection.send(new ClientboundClearTitlesPacket(false));
                           participant.displayClientMessage(Component.translatable("decree.antarchy.obeyed").withStyle(new ChatFormatting[]{ChatFormatting.GOLD, ChatFormatting.BOLD}), true);
                           participant.playNotifySound(SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 0.6F, 1.8F);
                        } else {
                           anyParticipantActive = true;
                        }
                     }
                  }
               }

               if (!anyParticipantActive) {
                  this.finishActiveDecree(target, participants);
               } else {
                  if (this.decreeResponseGraceTicks > 0) {
                     --this.decreeResponseGraceTicks;
                  }

                  if (--this.activeDecreeTicks <= 0) {
                     this.finishActiveDecree(target, participants);
                  }

               }
            }
         }
      }
   }

   private boolean isKingMovementAffecting(ServerPlayer player) {
      boolean keepOut = this.activeDecree instanceof ComeNoCloserDecree;
      boolean closeIn = this.activeDecree instanceof CloseQuartersDecree && this.closeQuartersEntered.contains(player.getUUID());
      if (!keepOut && !closeIn) {
         return false;
      } else {
         Vec3 toPlayer = player.position().subtract(this.position()).multiply(1.0D, 0.0D, 1.0D);
         double distance = toPlayer.length();
         if (distance < 0.001D) {
            return keepOut;
         } else {
            double closingSpeed = this.getDeltaMovement().multiply(1.0D, 0.0D, 1.0D).dot(toPlayer.scale(1.0D / distance));
            return keepOut ? closingSpeed > 0.02D && distance <= 24.0D : closingSpeed < -0.02D;
         }
      }
   }

   private void finishActiveDecree(@Nullable LivingEntity target, List<ServerPlayer> participants) {
      LivingEntity obeyedTarget = null;
      if (target != null && target.isAlive() && !this.decreeViolators.contains(target.getUUID())) {
         obeyedTarget = target;
      } else {
         for(ServerPlayer participant : participants) {
            if (!this.decreeViolators.contains(participant.getUUID())) {
               obeyedTarget = participant;
               break;
            }
         }
      }

      if (obeyedTarget != null) {
         this.projectRoyalSound((SoundEvent)AntarchySoundEvents.KING_SUCCESS.get(), 4.0F, 1.0F, obeyedTarget);
         if (this.isGlimmerEcho()) {
            this.pendingJudgmentTargets.add(obeyedTarget.getUUID());
         }
      }

      this.endDecree(target);
   }

   private boolean isDecreeDisplacementGraced(ServerPlayer player, long gameTime) {
      if (this.decreeDisplacedUntil.getOrDefault(player.getUUID(), 0L) > gameTime) {
         return true;
      } else {
         return player.getLastHurtByMob() == this && player.tickCount - player.getLastHurtByMobTimestamp() < 40;
      }
   }

   private void markDecreeDisplaced(LivingEntity living) {
      if (this.activeDecree != null && living instanceof ServerPlayer) {
         this.decreeDisplacedUntil.put(living.getUUID(), this.level().getGameTime() + 40L);
      }

   }

   protected void onRoyalKnockedBack(LivingEntity living) {
      this.markDecreeDisplaced(living);
   }

   private void clearDecreeParticipantState() {
      this.closeQuartersEntered.clear();
      this.closeQuartersOutsideTicks.clear();
      this.decreeRecipients.clear();
      this.decreeViolators.clear();
      this.decreeObedient.clear();
      this.decreeDisplacedUntil.clear();
   }

   private void tickPendingJudgments(ServerLevel level) {
      if (!this.pendingJudgmentTargets.isEmpty() && this.attackScheduler.ready("royal_judgment", RoyalAttackLane.HAZARD)) {
         Player player = level.getPlayerByUUID((UUID)this.pendingJudgmentTargets.poll());
         double range = this.getAttributeValue(Attributes.FOLLOW_RANGE);
         if (player != null && player.isAlive() && !player.isCreative() && !player.isSpectator() && player.distanceToSqr(this) <= range * range) {
            this.startRoyalJudgmentBarrage(player);
         }

      }
   }

   private void startDecreeProclamation() {
      if (!this.royalChargeActive && !this.attackScheduler.laneBusy(RoyalAttackLane.BODY)) {
         this.beginRoyalAttack("decree_proclamation", RoyalAttackLane.BODY, 1, 0, 1, 40, new RoyalAttackScheduler.Action() {
            public void onStart() {
               KingEntity.this.triggerAnim("body_action", "minion_spawn");
            }
         });
      }
   }

   private RoyalDecree pickDecree(LivingEntity target) {
      if ((this.projectilePressure >= 20 || this.behaviorScore(KingEntity.Behavior.RANGED) >= 6) && !"decree.antarchy.close_quarters".equals(this.lastDecreeKey)) {
         return (RoyalDecree)this.decrees.stream().filter(CloseQuartersDecree.class::isInstance).findFirst().orElse((RoyalDecree)this.decrees.get(0));
      } else {
         int totalWeight = 0;
         int[] weights = new int[this.decrees.size()];

         for(int i = 0; i < this.decrees.size(); ++i) {
            RoyalDecree decree = (RoyalDecree)this.decrees.get(i);
            weights[i] = decree.translationKey().equals(this.lastDecreeKey) ? 0 : Math.max(1, decree.contextWeight(this, target));
            totalWeight += weights[i];
         }

         int roll = this.random.nextInt(totalWeight);

         for(int i = 0; i < this.decrees.size(); ++i) {
            roll -= weights[i];
            if (roll < 0) {
               return (RoyalDecree)this.decrees.get(i);
            }
         }

         return (RoyalDecree)this.decrees.get(this.random.nextInt(this.decrees.size()));
      }
   }

   private void sendDecreeTitle(ServerPlayer player) {
      if (this.activeDecree != null) {
         player.connection.send(new ClientboundSetTitlesAnimationPacket(5, 60, 10));
         player.connection.send(new ClientboundSetTitleTextPacket(Component.translatable(this.activeDecree.translationKey()).withStyle((style) -> style.withColor(ChatFormatting.GOLD).withBold(true))));
         player.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable(this.activeDecree.instructionKey()).withStyle((style) -> style.withColor(ChatFormatting.WHITE))));
      }
   }

   private void broadcastActiveDecree(ServerLevel level) {
      if (this.activeDecree != null) {
         this.broadcastActiveDecree(level, this.royalEncounterPlayers(level));
      }
   }

   private void broadcastActiveDecree(ServerLevel level, List<ServerPlayer> participants) {
      if (this.activeDecree != null) {
         for(ServerPlayer participant : participants) {
            if (this.decreeRecipients.add(participant.getUUID())) {
               if (this.activeDecree instanceof ShowNoMercyDecree) {
                  this.lastPlayerDamageTime.put(participant.getUUID(), level.getGameTime());
               }

               this.decreeDisplacedUntil.put(participant.getUUID(), level.getGameTime() + 30L);
               this.sendDecreeTitle(participant);
            }
         }

      }
   }

   private int decreeCooldownForPhase() {
      double var10000;
      switch (this.phase()) {
         case ONE:
            var10000 = 1.0D;
            break;
         case TWO:
            var10000 = 0.82D;
            break;
         case THREE:
            var10000 = 0.65D;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      double scale = var10000;
      int cooldown = Math.max(200, Mth.floor((double)AntarchySettings.royalDecreeCooldownTicks() * scale));
      return this.isGlimmerEcho() ? Math.max(160, this.scaledRoyalCooldown(cooldown)) : cooldown;
   }

   private void endDecree(@Nullable LivingEntity target) {
      Level var3 = this.level();
      if (var3 instanceof ServerLevel level) {
         for(UUID recipientId : this.decreeRecipients) {
            Player recipientPlayer = level.getPlayerByUUID(recipientId);
            if (recipientPlayer instanceof ServerPlayer recipient) {
               if (!this.decreeViolators.contains(recipientId) && !this.decreeObedient.contains(recipientId)) {
                  recipient.connection.send(new ClientboundClearTitlesPacket(false));
                  recipient.displayClientMessage(Component.empty(), true);
               }
            }
         }
      }

      if (this.activeDecree != null) {
         this.lastDecreeKey = this.activeDecree.translationKey();
         this.activeDecree.onEnded();
      }

      this.setActiveDecree((RoyalDecree)null);
      this.activeDecreeTicks = 0;
      this.decreeAnnouncementTicks = 0;
      this.decreeResponseGraceTicks = 0;
      this.decreeRetreatPressure = false;
      this.clearDecreeParticipantState();
      this.attackScheduler.cancel(RoyalAttackLane.DECREE);
      this.decreeCooldownTicks = this.decreeCooldownForPhase();
      this.startRoyalRecovery(40);
   }

   public void clearActiveDecree() {
      this.clearActiveDecree((LivingEntity)null);
   }

   public void clearActiveDecree(@Nullable LivingEntity target) {
      this.endDecree(target);
   }

   public void violateDecree(ServerPlayer player) {
      if (this.activeDecree != null && player.isAlive() && this.decreeViolators.add(player.getUUID())) {
         player.addEffect(new MobEffectInstance((MobEffect)AntarchyObjects.ROYAL_VITALITY_PENALTY_EFFECT.get(), 600, 0, false, false, false));
         player.setHealth(Math.min(player.getHealth(), player.getMaxHealth()));
         this.projectRoyalSound((SoundEvent)AntarchySoundEvents.KING_JUDGEMENT.get(), 1.1F, 1.0F, player);
         player.displayClientMessage(Component.empty(), true);
         this.sendDecreeViolationTitle(player);
         this.pendingJudgmentTargets.add(player.getUUID());
      }
   }

   private void sendDecreeViolationTitle(ServerPlayer player) {
      player.connection.send(new ClientboundSetTitlesAnimationPacket(5, 45, 10));
      player.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("decree.antarchy.violated").withStyle((style) -> style.withColor(ChatFormatting.GOLD).withBold(true))));
      player.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("decree.antarchy.violated.subtitle").withStyle((style) -> style.withColor(ChatFormatting.YELLOW))));
   }

   private void startRoyalJudgmentBarrage(final LivingEntity target) {
      Level var3 = this.level();
      if (var3 instanceof final ServerLevel level) {
         this.beginRoyalAttack("royal_judgment", RoyalAttackLane.HAZARD, 80, 20, this.isGlimmerEcho() ? 13 : 9, 12, new RoyalAttackScheduler.Action() {
            public void onStart() {
               for(RoyalHead.Slot slot : RoyalHead.Slot.values()) {
                  KingEntity.this.triggerAnim(slot.controllerName(), "shoot");
               }

               level.sendParticles(KingEntity.this.royalParticle(ParticleTypes.ELECTRIC_SPARK), KingEntity.this.getX(), KingEntity.this.getY() + (double)KingEntity.this.getBbHeight() * 0.7D, KingEntity.this.getZ(), 70, 4.0D, 3.0D, 4.0D, 0.12D);
               KingEntity.this.sendRoyalJudgmentTelegraph(level, target, 0);
               Vec3 targetFlash = target.getEyePosition();
               level.sendParticles(KingEntity.this.royalParticle(ParticleTypes.END_ROD), targetFlash.x, targetFlash.y, targetFlash.z, 24, 0.35D, 0.45D, 0.35D, 0.04D);
            }

            public void onWindup(int elapsedTicks, int remainingTicks) {
               if (target.isAlive() && target.level() == level) {
                  KingEntity.this.sendRoyalJudgmentTelegraph(level, target, elapsedTicks);
               }

            }

            public void onActive(int elapsedTicks) {
               if (target.isAlive() && target.level() == level && elapsedTicks == 0) {
                  Vec3 targetFlash = target.getEyePosition();
                  level.sendParticles(KingEntity.this.royalParticle(ParticleTypes.END_ROD), targetFlash.x, targetFlash.y, targetFlash.z, 32, 0.45D, 0.55D, 0.45D, 0.05D);
                  if (target instanceof ServerPlayer) {
                     ServerPlayer player = (ServerPlayer)target;
                     AntarchyNetwork.sendToPlayer(player, new KingJudgmentFlashPayload(12));
                     player.playNotifySound(SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 0.8F, 1.65F);
                  }

                  target.hurt(KingEntity.this.damageSources().magic(), KingEntity.this.scaleRoyalDamage(6.0D));
               }

               if (elapsedTicks % 4 == 0 && target.isAlive() && target.level() == level) {
                  KingEntity.this.fireRoyalJudgmentWave(level, target);
               }

            }
         });
      }
   }

   private void sendRoyalJudgmentTelegraph(ServerLevel level, LivingEntity target, int elapsedTicks) {
      Vec3 targetPoint = target.position().add(GravityRotationUtil.vecPlayerToWorld(0.0D, 0.35D, 0.0D, GravityApi.getGravityDirection(target)));
      double pulse = 0.8D + Math.min(1.0D, (double)elapsedTicks / 20.0D) * 0.5D;

      for(RoyalHead.Slot slot : RoyalHead.Slot.values()) {
         RoyalHead head = this.royalHead(slot);
         Vec3 origin = this.headAnchor(head);
         Vec3 direction = targetPoint.subtract(origin);
         double length = direction.length();
         if (!(length < 0.01D)) {
            direction = direction.scale(1.0D / length);
            int samples = Math.max(4, (int)(length / 2.0D));

            for(int sample = 1; sample <= samples; ++sample) {
               Vec3 point = origin.add(direction.scale(length * (double)sample / (double)samples));
               level.sendParticles(this.royalParticle(ParticleTypes.ELECTRIC_SPARK), point.x, point.y, point.z, 1, 0.02D, 0.02D, 0.02D, 0.0D);
            }
         }
      }

      double radius = 1.4D + pulse * 0.8D;

      for(int index = 0; index < 20; ++index) {
         double angle = (double)(((float)Math.PI * 2F) * (float)index) / 20.0D;
         Vec3 point = targetPoint.add(Math.cos(angle) * radius, 0.0D, Math.sin(angle) * radius);
         level.sendParticles(this.royalParticle(ParticleTypes.ELECTRIC_SPARK), point.x, point.y, point.z, 1, 0.0D, 0.03D, 0.0D, 0.0D);
      }

   }

   private void fireRoyalJudgmentWave(ServerLevel level, LivingEntity target) {
      Vec3 predicted = target.getEyePosition().add(target.getDeltaMovement().scale(4.0D));

      for(RoyalHead.Slot slot : RoyalHead.Slot.values()) {
         RoyalHead head = this.royalHead(slot);
         Vec3 origin = this.headAnchor(head);
         Vec3 direction = predicted.subtract(origin).normalize();
         RoyalBoltEntity bolt = new RoyalBoltEntity((EntityType)AntarchyObjects.ROYAL_BOLT.get(), level);
         bolt.setOwner(this);
         bolt.setElement(RoyalBeamElement.KING_GOLD);
         bolt.setPos(origin.x, origin.y, origin.z);
         bolt.shoot(direction.x, direction.y, direction.z, 1.55F, 1.0F);
         GlimmerEchoes.markSummon(this, bolt);
         level.addFreshEntity(bolt);
      }

      this.playRoyalSound((SoundEvent)AntarchySoundEvents.KING_BEAM_SHOOT.get(), 1.15F);
   }

   public boolean blocksHealing() {
      return this.activeDecree instanceof NoRespiteDecree;
   }

   private void setActiveDecree(@Nullable RoyalDecree decree) {
      this.activeDecree = decree;
      if (decree instanceof NoRespiteDecree) {
         NO_RESPITE_KINGS.add(this);
      } else {
         NO_RESPITE_KINGS.remove(this);
      }

   }

   public long ticksSincePlayerDamage(LivingEntity target) {
      long last = this.lastPlayerDamageTime.getOrDefault(target.getUUID(), 0L);
      return this.level().getGameTime() - last;
   }

   public void invokeJudgment(LivingEntity target) {
      if (target != null && target.isAlive() && !this.isDeadOrDying() && target.level() == this.level()) {
         long now = this.level().getGameTime();
         if (this.judgmentCooldowns.getOrDefault(target.getUUID(), 0L) <= now) {
            this.judgmentCooldowns.put(target.getUUID(), now + (long)this.scaledRoyalCooldown(20));
            this.projectRoyalSound((SoundEvent)AntarchySoundEvents.KING_JUDGEMENT.get(), 1.1F, 1.0F, target);
            target.hurt(this.damageSources().magic(), this.scaleRoyalDamage(6.0D));
         }

      }
   }

   public void die(DamageSource damageSource) {
      if (!this.level().isClientSide) {
         this.brain.kit.restoreAll();      // GROID: magma back to ground, no move left running
         if (this.activeDecree != null) {
            this.endDecree((LivingEntity)null);
         }

         this.pendingJudgmentTargets.clear();
         this.royalChargeActive = false;
         this.royalChargeDirection = Vec3.ZERO;
         this.royalChargeHitTargets.clear();
      }

      super.die(damageSource);
   }

   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide && this.brain.exposed()) {
         amount *= 1.5F;   // GROID: winded after a charge, or his pin broken
      }

      if (!this.level().isClientSide) {
         Entity projectile$t = source.getEntity();
         if (projectile$t instanceof LivingEntity) {
            LivingEntity attacker = (LivingEntity)projectile$t;
            this.lastPlayerDamageTime.put(attacker.getUUID(), this.level().getGameTime());
            boolean projectile = source.getDirectEntity() instanceof Projectile || (double)attacker.distanceTo(this) > (double)this.getBbWidth() * 0.5D + 12.0D;
            this.bumpBehavior(projectile ? KingEntity.Behavior.RANGED : KingEntity.Behavior.HUGGING, 2);
            if (projectile) {
               this.projectilePressure = Math.min(60, this.projectilePressure + 10);
               if (this.isRoyalFlying() && !(this.activeDecree instanceof CloseQuartersDecree)) {
                  if (this.projectilePressure >= 40) {
                     amount *= 0.55F;
                  } else if (this.projectilePressure >= 20) {
                     amount *= 0.75F;
                  }
               }
            }

            if (attacker instanceof ServerPlayer) {
               ServerPlayer player = (ServerPlayer)attacker;
               if (this.activeDecree != null && this.decreeRecipients.contains(player.getUUID()) && !this.decreeObedient.contains(player.getUUID()) && this.decreeResponseGraceTicks <= 0 && (this.activeDecree instanceof CloseQuartersDecree && projectile || this.activeDecree instanceof ComeNoCloserDecree && !projectile || this.activeDecree instanceof HandsOffTheCrownDecree)) {
                  this.violateDecree(player);
               }
            }
         }
      }

      return super.hurt(source, amount);
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putBoolean("TreePatrolBound", this.treePatrolBound);
      if (this.treePatrolCenter != null) {
         tag.putDouble("TreePatrolCenterX", this.treePatrolCenter.x);
         tag.putDouble("TreePatrolCenterY", this.treePatrolCenter.y);
         tag.putDouble("TreePatrolCenterZ", this.treePatrolCenter.z);
         tag.putDouble("TreePatrolMinimumY", this.treePatrolMinimumY);
         tag.putDouble("TreePatrolMaximumY", this.treePatrolMaximumY);
         tag.putDouble("TreePatrolAngle", this.treePatrolAngle);
      }

   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      if (tag.getBoolean("TreePatrolBound") && tag.contains("TreePatrolCenterX") && tag.contains("TreePatrolCenterY") && tag.contains("TreePatrolCenterZ")) {
         this.setTreePatrolHome(new Vec3(tag.getDouble("TreePatrolCenterX"), tag.getDouble("TreePatrolCenterY"), tag.getDouble("TreePatrolCenterZ")), tag.getDouble("TreePatrolMinimumY"), tag.getDouble("TreePatrolMaximumY"), tag.getDouble("TreePatrolAngle"));
      }

   }

   public static boolean blocksHealingAround(LivingEntity target) {
      if (!target.level().isClientSide && !NO_RESPITE_KINGS.isEmpty()) {
         return !target.level().getEntitiesOfClass(KingEntity.class, target.getBoundingBox().inflate(128.0D), (king) -> king.isAlive() && king.blocksHealing()).isEmpty();
      } else {
         return false;
      }
   }

   public static enum Behavior {
      AIRBORNE,
      SPRINTING,
      RETREATING,
      HUGGING,
      RANGED,
      KEEPING_FAR;
   }

   // ---- GROID: the brain (docs/ANTARCHY_OVERHAUL.md)

   @Override
   protected void actuallyHurt(DamageSource source, float amount) {
      float pre = this.getHealth();
      super.actuallyHurt(source, amount);
      if (!this.level().isClientSide) this.brain.hurt(source, Math.max(0.0F, pre - this.getHealth()));
   }

   @Override
   public void registerControllers(software.bernie.geckolib.core.animation.AnimatableManager.ControllerRegistrar controllers) {
      super.registerControllers(controllers);
      var action = new software.bernie.geckolib.core.animation.AnimationController<>(this, "brain_action", KingBrain.LAG, s -> software.bernie.geckolib.core.object.PlayState.STOP)
            .triggerableAnim("pincer", software.bernie.geckolib.core.animation.RawAnimation.begin().thenPlay("pincer"))
            .triggerableAnim("tail_flail_l", software.bernie.geckolib.core.animation.RawAnimation.begin().thenPlay("tail_flail_l"))
            .triggerableAnim("tail_flail_r", software.bernie.geckolib.core.animation.RawAnimation.begin().thenPlay("tail_flail_r"))
            .triggerableAnim("pin", software.bernie.geckolib.core.animation.RawAnimation.begin().thenPlay("pin"))
            .triggerableAnim("charge", software.bernie.geckolib.core.animation.RawAnimation.begin().thenLoop("charge"))
            .triggerableAnim("skid", software.bernie.geckolib.core.animation.RawAnimation.begin().thenPlay("skid"));
      // GROID (gem-fed): the King's new clips (tools/gen_king_anims.py), played by KingKit and the brain
      for (String clip : PLAYED)
         action.triggerableAnim(clip, software.bernie.geckolib.core.animation.RawAnimation.begin().thenPlay(clip));
      for (String clip : LOOPED)
         action.triggerableAnim(clip, software.bernie.geckolib.core.animation.RawAnimation.begin().thenLoop(clip));
      action.triggerableAnim("knockdown", software.bernie.geckolib.core.animation.RawAnimation.begin().thenPlayAndHold("knockdown"));
      controllers.add(action);
   }

   private static final String[] PLAYED = {"scales_shed", "regal_cross", "succession_wall", "triune_sweep", "takeoff", "dive_impact", "coronation_cast",
         "bite_combo", "head_sweep", "tail_hammer", "wing_buffet", "flinch_front", "flinch_left", "flinch_right", "stagger_heavy", "get_up", "roar_triune",
         "alert", "threat_display"};
   private static final String[] LOOPED = {"hover", "dive"};
   private static final software.bernie.geckolib.core.animation.RawAnimation GAIT_WALK = software.bernie.geckolib.core.animation.RawAnimation.begin().thenLoop("walk_heavy");
   private static final software.bernie.geckolib.core.animation.RawAnimation GAIT_RUN = software.bernie.geckolib.core.animation.RawAnimation.begin().thenLoop("run");
   private static final software.bernie.geckolib.core.animation.RawAnimation GAIT_BACK = software.bernie.geckolib.core.animation.RawAnimation.begin().thenLoop("back_step");
   private static final software.bernie.geckolib.core.animation.RawAnimation GAIT_TURN_L = software.bernie.geckolib.core.animation.RawAnimation.begin().thenLoop("turn_l");
   private static final software.bernie.geckolib.core.animation.RawAnimation GAIT_TURN_R = software.bernie.geckolib.core.animation.RawAnimation.begin().thenLoop("turn_r");
   private static final software.bernie.geckolib.core.animation.RawAnimation GAIT_GUARD = software.bernie.geckolib.core.animation.RawAnimation.begin().thenLoop("idle_combat");
   private static final software.bernie.geckolib.core.animation.RawAnimation GAIT_HOVER = software.bernie.geckolib.core.animation.RawAnimation.begin().thenLoop("hover");
   private static final software.bernie.geckolib.core.animation.RawAnimation DEATH_CROWN = software.bernie.geckolib.core.animation.RawAnimation.begin().thenPlayAndHold("death_crown");
   private float gaitYawO;

   /**
    * GROID (gem-fed): his gait from how he actually moves (client side, from his position and turn): a heavy walk, a run, a step back, turning on
    * the spot, a guard stance in a fight, a hover when slow in the air. The walk and run play at the speed he covers ground (clip speeds:
    * walk_heavy 0.126, run 0.46, back_step 0.1 blocks a tick at render scale).
    */
   @Override
   protected software.bernie.geckolib.core.object.PlayState locomotionPredicate(software.bernie.geckolib.core.animation.AnimationState<RoyalBossEntity> state) {
      if (this.isDeadOrDying()) return software.bernie.geckolib.core.object.PlayState.STOP;
      var c = state.getController();
      double dx = this.getX() - this.xo, dz = this.getZ() - this.zo;
      double speed = Math.sqrt(dx * dx + dz * dz);
      float turn = Mth.wrapDegrees(this.yBodyRot - this.gaitYawO);
      this.gaitYawO = this.yBodyRot;
      if (this.isRoyalFlying()) {
         c.setAnimationSpeed(1.0D);
         return super.locomotionPredicate(state) == software.bernie.geckolib.core.object.PlayState.STOP ? software.bernie.geckolib.core.object.PlayState.STOP
               : speed < 0.15D ? state.setAndContinue(GAIT_HOVER) : software.bernie.geckolib.core.object.PlayState.CONTINUE;
      }
      float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
      double along = -Mth.sin(yaw) * dx + Mth.cos(yaw) * dz;
      if (speed > 0.02D) {
         if (along < -0.01D) {
            c.setAnimationSpeed(Mth.clamp(speed / 0.1D, 0.6D, 1.8D));
            return state.setAndContinue(GAIT_BACK);
         }
         boolean run = speed > 0.3D;
         c.setAnimationSpeed(Mth.clamp(speed / (run ? 0.46D : 0.126D), 0.6D, 1.8D));
         return state.setAndContinue(run ? GAIT_RUN : GAIT_WALK);
      }
      c.setAnimationSpeed(1.0D);
      if (Math.abs(turn) > 1.2F) return state.setAndContinue(turn > 0 ? GAIT_TURN_L : GAIT_TURN_R);
      return this.isAggressive() ? state.setAndContinue(GAIT_GUARD) : super.locomotionPredicate(state);
   }

   @Override
   protected software.bernie.geckolib.core.object.PlayState bodyActionPredicate(software.bernie.geckolib.core.animation.AnimationState<RoyalBossEntity> state) {
      return this.isDeadOrDying() ? state.setAndContinue(DEATH_CROWN) : software.bernie.geckolib.core.object.PlayState.STOP;
   }

   /** GROID: his death clip (death_crown, 4.5 s) plays out before the body goes. */
   @Override
   protected int deathDurationTicks() {
      return 95;
   }

   @Override
   public void remove(Entity.RemovalReason reason) {
      if (!this.level().isClientSide) this.brain.kit.restoreAll();
      super.remove(reason);
   }

   boolean groundedForBrain() {
      return !this.isRoyalFlying() && this.kingLandingStage == KingEntity.KingLandingStage.GROUND_COMBAT;
   }

   @Override
   public java.util.Set<String> moveNames() {
      return this.brain.moveNames();
   }

   @Override
   public boolean forceMove(String name) {
      return this.brain.force(name);
   }

   private static enum KingLandingStage {
      AERIAL,
      TELEGRAPH,
      DESCENT,
      IMPACT,
      GROUND_COMBAT,
      TAKEOFF;
   }
}
