package com.groid.cinematics.added.asterion.entity;

import com.groid.cinematics.added.asterion.game.ArenaDeathRecovery;
import com.groid.cinematics.added.asterion.network.DeadSunStrikePayload;
import com.groid.cinematics.added.asterion.network.MazeShiftPayload;
import com.groid.cinematics.added.asterion.network.MazeZapPayload;
import com.groid.cinematics.added.asterion.network.ragdoll.RagdollExplosionPayload;
import com.groid.cinematics.added.asterion.network.ragdoll.RagdollImpulsePayload;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import com.groid.cinematics.added.asterion.Asterion;
import com.groid.cinematics.added.asterion.AsterionConfig;
import com.groid.cinematics.added.asterion.GreekRune;
import com.groid.cinematics.added.asterion.block.GreekBrazierBlock;
import com.groid.cinematics.added.asterion.block.MinotaurDoorBlock;
import com.groid.cinematics.added.asterion.block.MinotaurDoorBlockEntity;
import com.groid.cinematics.added.asterion.effect.GreekFireBurn;
import com.groid.cinematics.added.asterion.entity.MinotaurAnimationController;
import com.groid.cinematics.added.asterion.entity.MinotaurAnimationTiming;
import com.groid.cinematics.added.asterion.entity.MinotaurAxeEntity;
import com.groid.cinematics.added.asterion.entity.MinotaurEntranceMotion;
import com.groid.cinematics.added.asterion.entity.MinotaurLeapPlan;
import com.groid.cinematics.added.asterion.entity.MinotaurRemains;
import com.groid.cinematics.added.asterion.entity.MinotaurSmokeClouds;
import com.groid.cinematics.added.asterion.event.DeadSunEventSystem;
import com.groid.cinematics.added.asterion.game.AncientContent;
import com.groid.cinematics.added.asterion.game.BossGunDamage;
import com.groid.cinematics.added.asterion.game.MinotaurSounds;
import com.groid.cinematics.added.asterion.game.PlayerNotices;
import com.groid.cinematics.added.asterion.game.WeaponCombatSystem;
import com.groid.cinematics.added.asterion.game.WeaponScars;
import com.groid.cinematics.added.asterion.network.BossTelegraphPayload;
import com.groid.cinematics.added.asterion.network.DazePayload;
import com.groid.cinematics.added.asterion.network.MinotaurImpactPayload;
import com.groid.cinematics.added.asterion.network.RoofCollapsePayload;
import com.groid.cinematics.added.asterion.network.ragdoll.RagdollServerNetworking;
import com.groid.cinematics.added.asterion.physics.ArenaRingPath;
import com.groid.cinematics.added.asterion.physics.SwordAttackMotion;
import com.groid.cinematics.added.asterion.port.compat.EntityCompat;
import com.groid.cinematics.added.asterion.port.compat.MathCompat;
import com.groid.cinematics.added.asterion.port.compat.NbtCompat;
import com.groid.cinematics.added.asterion.port.legacy.network.ServerPlayNetworking;
import com.groid.cinematics.added.asterion.worldgen.ArenaDebris;
import com.groid.cinematics.added.asterion.worldgen.AuthoredCatacombs;
import com.groid.cinematics.added.asterion.worldgen.BossArenaEncounter;
import com.groid.cinematics.added.asterion.worldgen.CatacombArena;
import com.groid.cinematics.added.asterion.worldgen.MazeNbtStructures;
import com.groid.cinematics.added.asterion.worldgen.MinotaurArenaEntrances;
import com.groid.cinematics.added.asterion.worldgen.WorldGenerator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public final class MinotaurEntity
extends Monster
implements GeoEntity {
    private static final EntityDataAccessor<Integer> DATA_DOOR_ENTRY_TICKS = SynchedEntityData.defineId(MinotaurEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private boolean doorEntryStarted;
    private BlockPos entryDoor;
    private Direction entryFacing;
    private static final RawAnimation IDLE_ANIMATION = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation ROAR_START_ANIMATION = RawAnimation.begin().thenPlayAndHold("roar_start");
    private static final RawAnimation CHARGE_RUN_ANIMATION = RawAnimation.begin().thenLoop("run charge attack");
    private static final RawAnimation PUNCH_SINGLE_ANIMATION = RawAnimation.begin().thenPlayAndHold("punch_single");
    public static final int GRAPPLE_YANK_TICK = 25;
    private static final double GRAPPLE_CATCH_DISTANCE = 3.0;
    public static final int ROAR_START_TICKS = 150;
    public static final double WALK_BLOCKS_PER_SECOND = 4.0;
    public static final double RUN_BLOCKS_PER_SECOND = 7.0;
    private static final int[] COMBO_STRIKE_TICKS = MinotaurAnimationTiming.COMBO_HITS;
    private static final int[] SWORD_STRIKE_TICKS = MinotaurAnimationTiming.SWORD_COMBO_HITS;
    private static final int[] SWORD_CONTACT_FRAMES = new int[]{22, 50};
    private static final RawAnimation WALK_ANIMATION = RawAnimation.begin().thenLoop("walk");
    private static final RawAnimation RUN_ANIMATION = RawAnimation.begin().thenLoop("run");
    private static final RawAnimation WARNING_ANIMATION = RawAnimation.begin().thenPlayAndHold("charge_start");
    private static final RawAnimation ATTACK_ANIMATION = RawAnimation.begin().thenPlayAndHold("swing_axe_horizontal");
    private static final RawAnimation VERTICAL_ATTACK_ANIMATION = RawAnimation.begin().thenPlayAndHold("swing_axe_vertical");
    private static final RawAnimation AXE_CHOP_ANIMATION = RawAnimation.begin().thenPlayAndHold("swing_axe_vertical");
    private static final RawAnimation LEFT_THROW_ANIMATION = RawAnimation.begin().thenPlayAndHold("sword_throw_left");
    private static final RawAnimation RECALL_ANIMATION = RawAnimation.begin().thenPlayAndHold("weapon_recall");
    private static final RawAnimation AXE_THROW_ANIMATION = RawAnimation.begin().thenPlayAndHold("axe_throw");
    private static final RawAnimation SWORD_ANIMATION = RawAnimation.begin().thenPlayAndHold("swing_swords_combo");
    private static final RawAnimation SPIN_ANIMATION = RawAnimation.begin().thenPlayAndHold("swing_swords_combo");
    private static final RawAnimation LEAP_ANIMATION = RawAnimation.begin().thenPlayAndHold("leep");
    private static final RawAnimation LAND_ANIMATION = RawAnimation.begin().thenPlayAndHold("asterion_leap_land");
    private static final RawAnimation CHAIN_ANIMATION = RawAnimation.begin().thenPlayAndHold("chain_grapple");
    private static final RawAnimation PUNCH_ANIMATION = RawAnimation.begin().thenPlayAndHold("punch combo");
    private static final RawAnimation DRAW_SWORD_ANIMATION = RawAnimation.begin().thenPlayAndHold("pull_sword_out");
    private static final RawAnimation DRAW_AXE_ANIMATION = RawAnimation.begin().thenPlayAndHold("pull_axe_from_back");
    private static final RawAnimation SHEATHE_SWORD_ANIMATION = RawAnimation.begin().thenPlayAndHold("asterion_sheathe_swords");
    private static final RawAnimation SHEATHE_AXE_ANIMATION = RawAnimation.begin().thenPlayAndHold("asterion_sheathe_axe");
    private static final RawAnimation RUBBLE_ANIMATION = RawAnimation.begin().thenPlayAndHold("rubble_throw");
    private static final RawAnimation DIES_ANIMATION = RawAnimation.begin().thenPlayAndHold("dies");
    private static final RawAnimation REVIVE_ANIMATION = RawAnimation.begin().thenPlayAndHold("asterion_revive");
    public static final int DRAW_SWORD_TICKS = 34;
    public static final int DRAW_AXE_TICKS = 24;
    public static final int AXE_CHOP_HIT_TICK = 26;
    private static final RawAnimation BELCH_ANIMATION = RawAnimation.begin().thenPlayAndHold("asterion_smoke_belch");
    private static final RawAnimation BACK_KICK_ANIMATION = RawAnimation.begin().thenPlayAndHold("asterion_back_kick");
    private int stompRecoveryCooldown = 48;
    private static final RawAnimation HORN_ANIMATION = RawAnimation.begin().thenLoop("run charge attack");
    private final AnimatableInstanceCache animationCache = GeckoLibUtil.createInstanceCache((GeoAnimatable)this);
    private static final EntityDataAccessor<Integer> DATA_PHASE = SynchedEntityData.defineId(MinotaurEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_RAGE = SynchedEntityData.defineId(MinotaurEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_BOSS_ATTACK = SynchedEntityData.defineId(MinotaurEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_BOSS_STAGE = SynchedEntityData.defineId(MinotaurEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_BOSS_ATTACK_TICKS = SynchedEntityData.defineId(MinotaurEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_CORRIDOR_CHARGE_TICKS = SynchedEntityData.defineId(MinotaurEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_GRAB_TARGET_ID = SynchedEntityData.defineId(MinotaurEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_HELD_PLAYER = SynchedEntityData.defineId(MinotaurEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private UUID thrownPlayer;
    private boolean grapplePull;
    private int weaponUsesRemaining;
    private int weaponAdvanceTicks;
    private final int[] attacksSinceUse = new int[BossAttack.values().length];
    private final int[] weaponFamilySinceUse = new int[]{3, 3, 3};
    private Vec3 throwVelocity = Vec3.ZERO;
    private int throwFlightTicks;
    private Vec3 throwWallImpact;
    private boolean throwPursuitPending;
    private float closeBurstDamage;
    private int closeBurstTicks;
    private boolean hornKnockback;
    private double hornTravel;
    private double hornTravelLimit;
    private static final EntityDataAccessor<Integer> DATA_WEAPON = SynchedEntityData.defineId(MinotaurEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_LEAP_LANDING = SynchedEntityData.defineId(MinotaurEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_WEAPON_FROM = SynchedEntityData.defineId(MinotaurEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_WEAPON_SWAP = SynchedEntityData.defineId(MinotaurEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_AXE_OUT = SynchedEntityData.defineId(MinotaurEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private UUID thrownAxe;
    private static final EntityDataAccessor<Integer> DATA_SWORD_R = SynchedEntityData.defineId(MinotaurEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_SWORD_L = SynchedEntityData.defineId(MinotaurEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private Vec3 axeLastPosition = Vec3.ZERO;
    private boolean deathWeaponsDropped;
    private static final EntityDataAccessor<Boolean> DATA_HARVESTED = SynchedEntityData.defineId(MinotaurEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_REMOVED_PARTS = SynchedEntityData.defineId(MinotaurEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private long nextDismemberTick;
    private boolean hideHarvested;
    private final Map<BlockPos, Integer> fireSootTrail = new LinkedHashMap<BlockPos, Integer>();
    private int axeAge;
    private Vec3 axePickupGoal;
    private double axePickupBest = Double.MAX_VALUE;
    private int axePickupStall;
    private float gearPressure;
    private int combatBraziers = 4;
    private Vec3 wallPinPoint;
    private int wallPinTicks;
    private static final EntityDataAccessor<Integer> DATA_REACH_ARM = SynchedEntityData.defineId(MinotaurEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_CHARGE_WINDUP = SynchedEntityData.defineId(MinotaurEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private UUID eclipseTarget;
    private int phaseTicks;
    private int gazeTicks;
    private int gazeTriggerTicks;
    private int sightings;
    private int sightingCooldown;
    private int warningTicks;
    private int chaseTicks;
    private int chaseLostSightTicks;
    private int pursuitDetectionTicks;
    private int escapeDistanceTicks;
    private int stuckTicks;
    private int lowSnagTicks;
    private int bossObstacleTicks;
    private int relocateTicks;
    private int shadowRelocateCooldown;
    private int shadowArrivalTicks;
    private int mazeGrabTicks;
    private UUID mazeGrabbedPlayer;
    private int terrorCueTicks;
    private int approachTicks;
    private int stalkModeTicks;
    private int awarenessRepathTicks;
    private int attackCooldown;
    private int hitBackoffTicks;
    private Vec3 hitBackoffDirection = Vec3.ZERO;
    private UUID hitBackoffTarget;
    private int corridorChargeTicks;
    private int corridorChargeCooldown;
    private Vec3 corridorChargeDirection = Vec3.ZERO;
    private boolean heavyJumpArmed;
    private boolean heavyJumpWasAirborne;
    private int rageCalmTicks;
    private boolean maxRageRoared;
    private int targetFocusUntil;
    private int scaledBossPartySize = 1;
    private final Map<UUID, Double> combatThreat = new HashMap<UUID, Double>();
    private final Map<UUID, int[]> playerHitPressure = new HashMap<UUID, int[]>();
    private final Map<BlockPos, Long> brazierRelights = new HashMap<BlockPos, Long>();
    private int lastReachArm = 1;
    private Vec3 grabbedReachDirection = Vec3.ZERO;
    private double grabbedReachLength;
    private int inaccessibleTicks;
    private int sanctuaryGateTicks;
    private int repelDamage;
    private int repelThreshold;
    private int bossAttackTicks;
    private int bossAttackCooldown;
    private int pillarOpportunityTicks;
    private final int[] bossAttackLockouts = new int[BossAttack.values().length];
    private BossAttack bossAttack = BossAttack.NONE;
    private BossAttack lastBossAttack = BossAttack.NONE;
    private BossAttack attackBeforeLast = BossAttack.NONE;
    private final ServerBossEvent healthBossBar = new ServerBossEvent((Component)Component.literal((String)"THE MINOTAUR"), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10);
    private Vec3 bossChargeDirection = Vec3.ZERO;
    private boolean bossChargeTargetsPillar;
    private Vec3 bossLeapTarget = Vec3.ZERO;
    private Vec3 greekFireAim = Vec3.ZERO;
    private Vec3 collapseAnchor = Vec3.ZERO;
    private BossStage bossStage = BossStage.PILLARS;
    private static final EntityDataAccessor<Integer> DATA_PILLARS_REMAINING = SynchedEntityData.defineId(MinotaurEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private int collapseTicks;
    private int riposteTicks;
    private int bossStunTicks;
    private int bossPartySize = 1;
    private UUID grabbedPlayer;
    private UUID chainGrappleTarget;
    private UUID punchComboTarget;
    private boolean punchComboFromChain;
    private int punchStrikeMask;
    private UUID wallComboTarget;
    private int wallComboWindow;
    private UUID airborneCatchTarget;
    private int airborneCatchWindow;
    private boolean wallShoveHit;
    private AnimationState clientAnimationPose;
    private double clientPoseStartAge;
    private double clientPoseStartTick;
    private double clientPoseAge;
    private final MinotaurSmokeClouds smokeClouds = new MinotaurSmokeClouds();
    private long regenerationDeadline;
    private int clientMovingUntil;
    private Vec3 clientLocomotionPosition;
    private double replayAnimationTick = Double.NaN;
    private double replayMovingUntil = Double.NEGATIVE_INFINITY;
    private Vec3 replayRenderPosition;
    private AnimationState footstepPose;
    private int footstepStartTick;
    private MinotaurLeapPlan leapPlan;
    private int leapFlightTick;
    private int obstacleLeapRetryTick;
    private int leapImpactTick = -1;
    private Vec3 leapImpactOrigin = Vec3.ZERO;
    private final Set<UUID> leapShockwaveHits = new HashSet<UUID>();
    private final Set<UUID> chargeHits = new HashSet<UUID>();
    private double ringStartAngle;
    private double ringProgress;
    private double swordSweepAim;
    private double swordSweepRadius;
    private int ringRunTick;
    private Vec3 ringEntry = Vec3.ZERO;
    private Vec3 ringNext;
    private UUID stompTarget;
    private Vec3 stompTargetPosition = Vec3.ZERO;
    private boolean stompWasAirborne;
    private int storedArrows;
    private UUID arrowReturnTarget;
    private Vec3 lightningStrikeTarget = Vec3.ZERO;
    private boolean lightningStrikeResolved;
    private GrabThrowStyle grabThrowStyle = GrabThrowStyle.ARENA;
    private int bossPressureHits;
    private int bossPressureWindowTicks;
    private int cornerPressureTicks;
    private int hitReactionCooldown;
    private boolean bossWasAirborne;
    private final Set<BlockPos> bossFireBlocks = new HashSet<BlockPos>();
    private StalkMode stalkMode = StalkMode.SHADOWING;
    private Vec3 lastKnownPlayerPosition;
    private Vec3 stalkingDestination;
    private Vec3 stalkingAnchor;
    private Vec3 previousPlayerSample;
    private Vec3 trackedPlayerVelocity = Vec3.ZERO;
    private final ArrayDeque<Vec3> stalkingRoute = new ArrayDeque();
    private final ArrayDeque<Vec3> chaseRoute = new ArrayDeque();
    private Vec3 chaseRouteAnchor;
    private int chaseRouteTicks;
    private float hallwayMomentum;
    private float hallwayTarget;
    private int hallwayScanTicks;
    private Vec3 failedStalkingDestination;
    private int failedStalkingTicks;
    private int paranoiaCooldown;
    private double previousTargetDistance = Double.MAX_VALUE;
    private Vec3 previousPosition = Vec3.ZERO;
    private boolean wasObserved;
    private int lastWallDebrisTick = -20;
    private double clientEntryVisualTime = Double.NaN;
    private int lightLandingAirTicks;

    public int removedParts() {
        return (Integer)this.getEntityData().get(DATA_REMOVED_PARTS);
    }

    public EntityDimensions getDimensions(Pose pose) {
        EntityDimensions base = super.getDimensions(pose);
        int removed = this.removedParts();
        if (removed == 0) {
            return base;
        }
        float width = base.width;
        float height = base.height;
        if ((removed & (MinotaurRemains.LEFT_ARM.bit() | MinotaurRemains.RIGHT_ARM.bit())) == (MinotaurRemains.LEFT_ARM.bit() | MinotaurRemains.RIGHT_ARM.bit())) {
            width *= 0.74f;
        }
        if ((removed & (MinotaurRemains.LEFT_LEG.bit() | MinotaurRemains.RIGHT_LEG.bit())) == (MinotaurRemains.LEFT_LEG.bit() | MinotaurRemains.RIGHT_LEG.bit())) {
            height *= 0.72f;
        }
        if (MinotaurRemains.TORSO.removed(removed)) {
            width *= 0.58f;
            height *= 0.52f;
        }
        return EntityDimensions.scalable((float)Math.max(0.38f, width), (float)Math.max(0.45f, height));
    }

    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_REMOVED_PARTS.equals(key)) {
            this.refreshDimensions();
        }
    }

    public AABB animatedBodyBounds() {
        return this.getBoundingBox().inflate(3.76 * (double)AsterionConfig.INSTANCE.minotaurScale);
    }

    public boolean isHarvested() {
        return (Boolean)this.getEntityData().get(DATA_HARVESTED);
    }

    public int weaponMode() {
        return (Integer)this.getEntityData().get(DATA_WEAPON);
    }

    public int weaponSwapTicks() {
        return (Integer)this.getEntityData().get(DATA_WEAPON_SWAP);
    }

    public boolean axeInWorld() {
        return (Boolean)this.getEntityData().get(DATA_AXE_OUT);
    }

    public boolean isAxeAttackActive() {
        return this.weaponSwapTicks() == 0 && MinotaurEntity.requiresAxe(this.bossAttackState());
    }

    public static float gearPressure(Player player) {
        double armor = player.getArmorValue();
        double toughness = player.getAttributeValue(Attributes.ARMOR_TOUGHNESS);
        return (float)Math.max(0.0, Math.min(1.25, armor / 20.0 * 0.75 + toughness / 12.0 * 0.25));
    }

    public double rageCooldownMultiplier() {
        return (0.84 - (double)Math.min(12, this.rage()) * 0.037) * (1.0 - 0.24 * (double)this.gearPressure);
    }

    public float brazierDamageMultiplier() {
        return this.behaviorPhase() == BehaviorPhase.BOSS ? 0.75f + 0.25f * (float)this.combatBraziers / 4.0f : 1.0f;
    }

    public boolean isPillarPhase() {
        return ((Integer)this.getEntityData().get(DATA_BOSS_STAGE)).intValue() == BossStage.PILLARS.ordinal();
    }

    public int pillarsRemaining() {
        return (Integer)this.getEntityData().get(DATA_PILLARS_REMAINING);
    }

    public boolean hasReplayAnimationClock() {
        return Double.isFinite(this.replayAnimationTick);
    }

    public void prepareReplayAnimation(double tick, Vec3 renderedPosition) {
        if (!Double.isFinite(tick)) {
            if (this.hasReplayAnimationClock()) {
                this.clientAnimationPose = null;
                this.clientPoseAge = 0.0;
            }
            this.replayAnimationTick = Double.NaN;
            this.replayRenderPosition = null;
            this.replayMovingUntil = Double.NEGATIVE_INFINITY;
            return;
        }
        double delta = tick - this.replayAnimationTick;
        if (!Double.isFinite(delta) || delta < 0.0 || delta > 5.0) {
            this.replayMovingUntil = Double.NEGATIVE_INFINITY;
            this.clientAnimationPose = null;
            this.clientPoseAge = 0.0;
            this.replayRenderPosition = null;
        }
        if (Double.isFinite(tick) && this.replayRenderPosition != null && delta > 0.0) {
            double distance = renderedPosition.subtract(this.replayRenderPosition).horizontalDistanceSqr();
            if (distance > 16.0 * Math.max(1.0, delta * delta)) {
                this.replayMovingUntil = Double.NEGATIVE_INFINITY;
            } else if (distance > 1.0E-8) {
                this.replayMovingUntil = tick + 3.0;
            }
        }
        this.replayAnimationTick = tick;
        this.replayRenderPosition = renderedPosition;
    }

    public double replayPoseSeconds(AnimationState pose) {
        double partial = this.replayAnimationTick - Math.floor(this.replayAnimationTick);
        if (this.doorEntryTicks() > 0 && pose != AnimationState.IDLE) {
            return MinotaurEntranceMotion.animationSeconds((double)(this.doorEntryTicks() - 1) + partial);
        }
        if (pose == AnimationState.WALK || pose == AnimationState.CHASE || pose == AnimationState.CHARGE_RUN) {
            double length = pose == AnimationState.WALK ? 2.439 : 1.343;
            return (this.replayAnimationTick / 20.0 % length + length) % length;
        }
        if (pose == AnimationState.IDLE) {
            return this.replayAnimationTick / 20.0;
        }
        return this.animationSeconds(pose, this.animationPhaseTick(pose) + partial);
    }

    public void tick() {
        super.tick();
        if (!this.level().isClientSide()) {
            return;
        }
        this.updateClientLocomotion();
        AnimationState pose = this.animationState();
        if (pose != this.footstepPose) {
            this.footstepPose = pose;
            this.footstepStartTick = this.tickCount;
            return;
        }
        if (pose != AnimationState.WALK && pose != AnimationState.CHASE && pose != AnimationState.CHARGE_RUN) {
            return;
        }
        double seconds = (double)(this.tickCount - this.footstepStartTick) / 20.0;
        if (MinotaurAnimationTiming.crossedFootstep(seconds - 0.05, seconds, pose == AnimationState.WALK)) {
            this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), Asterion.MINOTAUR_STEP, SoundSource.HOSTILE, pose == AnimationState.WALK ? 1.05f : 1.8f, 1.0f, false);
        }
    }

    private void updateClientLocomotion() {
        Vec3 current = this.position();
        if (this.clientLocomotionPosition != null) {
            double distance = current.subtract(this.clientLocomotionPosition).horizontalDistanceSqr();
            if (distance > 16.0) {
                this.clientMovingUntil = 0;
            } else if (distance > 2.5E-5) {
                this.clientMovingUntil = this.tickCount + 6;
            }
        }
        this.clientLocomotionPosition = current;
    }

    private AnimationState locomotionState() {
        boolean moving;
        moving = this.hasReplayAnimationClock() ? this.replayAnimationTick < this.replayMovingUntil : (this.level().isClientSide() ? this.tickCount < this.clientMovingUntil : (this.getDeltaMovement().horizontalDistanceSqr() > 2.5E-5));
        return moving ? (this.runningLocomotion() ? AnimationState.CHASE : AnimationState.WALK) : AnimationState.IDLE;
    }

    private int clearCombatObstacle(ServerLevel level, AABB bounds) {
        return 0;
    }

    private Vec3 combatPoint(Vec3 point) {
        return WorldGenerator.clampBossArena(point);
    }

    private Vec3 combatCenter() {
        return WorldGenerator.bossArenaCenter();
    }

    private int breakCombatWall(ServerLevel level, AABB bounds, MinotaurEntity boss) {
        Vec3 forward = bounds.getCenter().subtract(this.position()).multiply(1.0, 0.0, 1.0).normalize();
        if (forward.lengthSqr() < 0.01) {
            forward = this.getLookAngle().multiply(1.0, 0.0, 1.0).normalize();
        }
        boolean emitted = false;
        Vec3 primarySurface = null;
        Vec3 primaryNormal = Vec3.ZERO;
        for (int row = 0; row < 3; ++row) {
            Vec3 origin = this.position().add(0.0, 0.7 + (double)((float)row * this.getBbHeight()) * 0.25, 0.0);
            BlockHitResult hit = level.clip(new ClipContext(origin, origin.add(forward.scale((double)this.getBbWidth() * 0.5 + 2.0)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)this));
            if (hit.getType() == HitResult.Type.MISS) continue;
            Vec3 normal = Vec3.atLowerCornerOf((Vec3i)hit.getDirection().getNormal());
            Vec3 surface = hit.getLocation().add(normal.scale(0.25));
            if (primarySurface == null) {
                primarySurface = surface;
                primaryNormal = normal;
            }
            for (int i = 0; i < 7; ++i) {
                ArenaDebris.queue(level, surface, normal.scale(0.35 + this.random.nextDouble() * 0.55).add((this.random.nextDouble() - 0.5) * 0.4, 0.25 + this.random.nextDouble() * 0.4, (this.random.nextDouble() - 0.5) * 0.4));
            }
            level.sendParticles((ParticleOptions)Asterion.DOOR_SMOKE, surface.x, surface.y, surface.z, 14, 0.85, 0.75, 0.85, 0.045);
            level.sendParticles((ParticleOptions)Asterion.RUMBLE_SMOKE, surface.x, surface.y, surface.z, 12, 0.7, 0.6, 0.7, 0.08);
            emitted = true;
        }
        if (emitted) {
            Vec3 impact;
            this.lastWallDebrisTick = this.tickCount;
            this.setDeltaMovement(Vec3.ZERO);
            Vec3 vec3 = impact = primarySurface == null ? bounds.getCenter() : primarySurface;
            if (primaryNormal.lengthSqr() > 0.01) {
                Vec3 safe = this.position().add(primaryNormal.scale(0.12));
                this.setPos(safe.x, safe.y, safe.z);
            }
            this.broadcastMinotaurImpact(level, impact, 34.0f, 1.35f, 18);
            this.playSound(SoundEvents.GENERIC_EXPLODE, 3.0f, 0.42f);
        }
        return emitted ? 1 : 0;
    }

    private void broadcastMinotaurImpact(ServerLevel level, Vec3 impact, float radius, float strength, int duration) {
        MinotaurImpactPayload payload = new MinotaurImpactPayload(impact, radius, strength, duration);
        double sendRadius = (double)radius + 6.0;
        for (ServerPlayer viewer : level.players()) {
            if (!(viewer.distanceToSqr(impact) <= sendRadius * sendRadius) || !ServerPlayNetworking.canSend(viewer, MinotaurImpactPayload.TYPE)) continue;
            ServerPlayNetworking.send(viewer, payload);
        }
    }

    private void scarArena(ServerLevel level, Vec3 point, int radius) {
        for (int i = 0; i < 8; ++i) {
            double angle = (double)i * Math.PI / 4.0;
            ArenaDebris.queue(level, point.add(Math.cos(angle) * 2.0, 0.8, Math.sin(angle) * 2.0), new Vec3(Math.cos(angle) * 0.35, 0.4, Math.sin(angle) * 0.35));
        }
    }

    public MinotaurEntity(EntityType<? extends MinotaurEntity> type, Level level) {
        super(type, level);
        this.setMaxUpStep(3.0f);
        this.xpReward = 35;
        this.setPersistenceRequired();
        this.moveControl = new HeavyMoveControl(this);
        this.lookControl = new LookControl((Mob)this){

            public void tick() {
                if (MinotaurEntity.this.bossAttackState() != BossAttack.NONE && MinotaurEntity.this.bossAttackState() != BossAttack.RETRIEVE_AXE || MinotaurEntity.this.doorEntryTicks() > 0 || MinotaurEntity.this.corridorChargeTicks > 0) {
                    MinotaurEntity.this.yHeadRot = MinotaurEntity.this.getYRot();
                    MinotaurEntity.this.setXRot(0.0f);
                    return;
                }
                super.tick();
            }
        };
        this.getNavigation().setMaxVisitedNodesMultiplier(AsterionConfig.INSTANCE.minotaurPathfindingMultiplier);
        this.setPathfindingMalus(BlockPathTypes.WATER, 0.0f);
        this.setPathfindingMalus(BlockPathTypes.WATER_BORDER, 0.0f);
    }

    protected BodyRotationControl createBodyControl() {
        return new BodyRotationControl((Mob)this){

            public void clientTick() {
                if (MinotaurEntity.this.bossAttackState() != BossAttack.NONE || MinotaurEntity.this.doorEntryTicks() > 0 || (Integer)MinotaurEntity.this.getEntityData().get(DATA_CORRIDOR_CHARGE_TICKS) > 0) {
                    MinotaurEntity.this.yBodyRot = MinotaurEntity.this.getYRot();
                    return;
                }
                MinotaurEntity.this.yBodyRot = Mth.approachDegrees((float)MinotaurEntity.this.yBodyRot, (float)MinotaurEntity.this.getYRot(), (float)10.0f);
            }
        };
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 720.0).add(Attributes.MOVEMENT_SPEED, 0.28).add(Attributes.FOLLOW_RANGE, 96.0).add(Attributes.ATTACK_DAMAGE, 10.0).add(Attributes.ATTACK_KNOCKBACK, 1.8).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.ARMOR, 14.0);
    }

    protected void defineSynchedData() {
        SynchedEntityData builder = this.entityData;
        super.defineSynchedData();
        this.entityData.define(DATA_HARVESTED, false);
        this.entityData.define(DATA_REMOVED_PARTS, 0);
        this.entityData.define(DATA_PHASE, BehaviorPhase.DORMANT.ordinal());
        this.entityData.define(DATA_RAGE, 0);
        this.entityData.define(DATA_BOSS_ATTACK, BossAttack.NONE.ordinal());
        this.entityData.define(DATA_BOSS_STAGE, BossStage.PILLARS.ordinal());
        this.entityData.define(DATA_PILLARS_REMAINING, 12);
        this.entityData.define(DATA_BOSS_ATTACK_TICKS, 0);
        this.entityData.define(DATA_CORRIDOR_CHARGE_TICKS, 0);
        this.entityData.define(DATA_DOOR_ENTRY_TICKS, 0);
        this.entityData.define(DATA_GRAB_TARGET_ID, -1);
        this.entityData.define(DATA_HELD_PLAYER, -1);
        this.entityData.define(DATA_WEAPON, 0);
        this.entityData.define(DATA_WEAPON_SWAP, 0);
        this.entityData.define(DATA_WEAPON_FROM, 0);
        this.entityData.define(DATA_LEAP_LANDING, -1);
        this.entityData.define(DATA_AXE_OUT, false);
        this.entityData.define(DATA_SWORD_R, -1);
        this.entityData.define(DATA_SWORD_L, -1);
        this.entityData.define(DATA_REACH_ARM, 0);
        this.entityData.define(DATA_CHARGE_WINDUP, 50);
    }

    protected void registerGoals() {
        this.goalSelector.addGoal(0, (Goal)new FloatGoal((Mob)this));
    }

    public static MinotaurEntity spawnHunter(ServerLevel level, ServerPlayer player) {
        MinotaurEntity existing = MinotaurEntity.existingMinotaur(level);
        if (existing != null) {
            if (existing.behaviorPhase() != BehaviorPhase.BOSS) {
                existing.beginHunting(player);
            }
            return existing;
        }
        MinotaurEntity minotaur = (MinotaurEntity)Asterion.MINOTAUR.create((Level)level);
        if (minotaur == null) {
            return null;
        }
        Vec3 spawn = minotaur.findHiddenSpawnPosition(player);
        if (WorldGenerator.isApproachingCenter(player.position())) {
            spawn = minotaur.findHiddenCenterApproachSpawn(player);
        }
        if (spawn == null) {
            return null;
        }
        minotaur.setPos(spawn.x, spawn.y, spawn.z);
        minotaur.setYRot(player.getYRot() + 180.0f);
        minotaur.setPersistenceRequired();
        minotaur.beginHunting(player);
        if (!level.addFreshEntity((Entity)minotaur)) {
            return null;
        }
        minotaur.emitShadowArrival(level);
        return minotaur;
    }

    public static MinotaurEntity spawnRoamer(ServerLevel level, ServerPlayer player) {
        MinotaurEntity existing = MinotaurEntity.existingMinotaur(level);
        if (existing != null) {
            if (existing.behaviorPhase() != BehaviorPhase.BOSS && (double)existing.distanceTo((Entity)player) > 72.0) {
                existing.beginRoaming(player);
            }
            return existing;
        }
        MinotaurEntity minotaur = (MinotaurEntity)Asterion.MINOTAUR.create((Level)level);
        if (minotaur == null) {
            return null;
        }
        Vec3 spawn = minotaur.findHiddenSpawnPosition(player);
        if (spawn == null) {
            return null;
        }
        minotaur.setPos(spawn.x, spawn.y, spawn.z);
        minotaur.setPersistenceRequired();
        minotaur.beginRoaming(player);
        if (!level.addFreshEntity((Entity)minotaur)) {
            return null;
        }
        minotaur.emitShadowArrival(level);
        return minotaur;
    }

    private static MinotaurEntity existingMinotaur(ServerLevel level) {
        for (Entity entity : level.getAllEntities()) {
            MinotaurEntity minotaur;
            if (!(entity instanceof MinotaurEntity) || !(minotaur = (MinotaurEntity)entity).isAlive() || minotaur.isRemoved() || minotaur.isDefeatedBoss() || minotaur.behaviorPhase() == BehaviorPhase.BOSS) continue;
            return minotaur;
        }
        return null;
    }

    public static MinotaurEntity activateCenterBoss(ServerLevel level, ServerPlayer player, MinotaurEntity existing, Direction playerEntrance) {
        MinotaurEntity minotaur;
        MinotaurEntity minotaurEntity = minotaur = existing == null ? (MinotaurEntity)Asterion.MINOTAUR.create((Level)level) : existing;
        if (minotaur == null) {
            return null;
        }
        if (minotaur.doorEntryStarted) {
            return minotaur;
        }
        MinotaurArenaEntrances.build(level);
        Vec3 center = WorldGenerator.bossArenaCenter();
        minotaur.setPos(center.x, center.y, AuthoredCatacombs.enabled() ? -45.0 : center.z);
        minotaur.setPersistenceRequired();
        minotaur.eclipseTarget = player.getUUID();
        minotaur.beginBossIntercept(player);
        minotaur.beginDoorEntry(playerEntrance);
        if (existing == null && !level.addFreshEntity((Entity)minotaur)) {
            return null;
        }
        return minotaur;
    }

    public void beginRoaming(ServerPlayer player) {
        this.eclipseTarget = player.getUUID();
        this.setBehaviorPhase(BehaviorPhase.ROAMING);
        this.setTarget(null);
        this.setAggressive(false);
        this.lastKnownPlayerPosition = player.position();
        this.previousTargetDistance = this.distanceTo((Entity)player);
        this.pursuitDetectionTicks = 0;
        this.shadowRelocateCooldown = this.random.nextIntBetweenInclusive(220, 420);
        this.hallwayMomentum = 0.0f;
        this.hallwayTarget = 0.0f;
        this.updateChaseSpeed();
        this.enterStalkMode(StalkMode.SHADOWING);
    }

    public boolean isRoaming() {
        return this.behaviorPhase() == BehaviorPhase.ROAMING;
    }

    public void beginHunting(ServerPlayer player) {
        ServerLevel server;
        Level level = this.level();
        if (!(level instanceof ServerLevel) || !DeadSunEventSystem.isEclipseActive(server = (ServerLevel)level)) {
            return;
        }
        this.eclipseTarget = player.getUUID();
        this.setBehaviorPhase(BehaviorPhase.HUNTING);
        this.setTarget(null);
        this.setAggressive(false);
        this.setRage(12);
        this.rageCalmTicks = 360;
        this.gazeTriggerTicks = this.random.nextIntBetweenInclusive(140, 200);
        this.previousPosition = this.position();
        this.previousTargetDistance = this.distanceTo((Entity)player);
        this.lastKnownPlayerPosition = player.position();
        this.pursuitDetectionTicks = 0;
        this.shadowRelocateCooldown = 0;
        this.hallwayMomentum = 0.0f;
        this.hallwayTarget = 0.0f;
        this.updateChaseSpeed();
        this.stalkingDestination = null;
        this.stalkingAnchor = player.position();
        this.enterStalkMode(StalkMode.SHADOWING);
        this.repelDamage = 0;
        this.repelThreshold = this.random.nextIntBetweenInclusive(AsterionConfig.INSTANCE.minotaurDamageMin, AsterionConfig.INSTANCE.minotaurDamageMax);
    }

    public boolean isPushedByFluid() {
        return false;
    }

    protected float getWaterSlowDown() {
        return 0.96f;
    }

    public void travel(Vec3 input) {
        if (!this.level().isClientSide() && this.bossAttack == BossAttack.RING_CHARGE && this.ringNext != null) {
            Vec3 displacement = this.ringNext.subtract(this.position());
            this.move(MoverType.SELF, displacement);
            this.setDeltaMovement(displacement.multiply(0.91, 0.0, 0.91));
            this.resetFallDistance();
            this.ringNext = null;
            return;
        }
        Vec3 hunterBefore = this.position();
        super.travel(input);
        Level level = this.level();
        if (level instanceof ServerLevel) {
            ServerLevel server = (ServerLevel)level;
            if (this.behaviorPhase() != BehaviorPhase.BOSS && (WorldGenerator.isNearSafeRune(server, this.blockPosition()) || MazeNbtStructures.protectedHunterArea(server, this.blockPosition())) && !MazeNbtStructures.protectedHunterArea(server, BlockPos.containing((Position)hunterBefore))) {
                this.setPos(hunterBefore);
                this.setDeltaMovement(Vec3.ZERO);
                this.getNavigation().stop();
                this.chaseRoute.clear();
                this.chaseRouteTicks = 0;
            }
        }
        if (this.isAlive() && !this.isDefeatedBoss() && this.isInWater() && this.horizontalCollision) {
            Vec3 motion = this.getDeltaMovement();
            this.setDeltaMovement(motion.x, Math.max(motion.y, 0.3), motion.z);
        }
    }

    public boolean isAssignedTo(Player player) {
        return this.eclipseTarget != null && this.eclipseTarget.equals(player.getUUID()) && !this.isRemoved();
    }

    public boolean isChasing() {
        return this.behaviorPhase() == BehaviorPhase.WARNING || this.behaviorPhase() == BehaviorPhase.CHASING || this.behaviorPhase() == BehaviorPhase.BOSS;
    }

    public BehaviorPhase behaviorPhase() {
        int ordinal = Mth.clamp((int)((Integer)this.getEntityData().get(DATA_PHASE)), (int)0, (int)(BehaviorPhase.values().length - 1));
        return BehaviorPhase.values()[ordinal];
    }

    public int rage() {
        return (Integer)this.getEntityData().get(DATA_RAGE);
    }

    public boolean isExtremeBoss() {
        return this.behaviorPhase() == BehaviorPhase.BOSS && this.bossStage == BossStage.EXTREME;
    }

    public float bossDamageFraction() {
        if (this.behaviorPhase() != BehaviorPhase.BOSS) {
            return 0.0f;
        }
        if (this.bossStage == BossStage.DEFEATED) {
            return 1.0f;
        }
        return Mth.clamp((float)(1.0f - this.getHealth() / this.getMaxHealth()), (float)0.0f, (float)1.0f);
    }

    private void setBehaviorPhase(BehaviorPhase phase) {
        this.getEntityData().set(DATA_PHASE, phase.ordinal());
        this.phaseTicks = 0;
    }

    /*
     * Enabled aggressive block sorting
     */
    protected void customServerAiStep() {
        ServerPlayer serverPlayer;
        ServerPlayer player;
        ServerLevel level = (ServerLevel)this.level();
        if (this.isDefeatedBoss()) {
            ++this.phaseTicks;
            this.tickDefeated(level);
            return;
        }
        super.customServerAiStep();
        if (this.isAlive() && (this.tickCount & 3) == 0) {
            WorldGenerator.breakPlayerBlocksAround(level, this.getBoundingBox().inflate(1.5));
        }
        this.tickLightLanding();
        if (this.behaviorPhase() != BehaviorPhase.BOSS && this.behaviorPhase() != BehaviorPhase.RETREATING && this.behaviorPhase() != BehaviorPhase.DORMANT && !DeadSunEventSystem.isEclipseActive(level)) {
            this.beginRetreat(false);
        }
        ++this.phaseTicks;
        if (this.closeBurstTicks > 0 && --this.closeBurstTicks == 0) {
            this.closeBurstDamage = 0.0f;
        }
        this.tickWorldAxe(level);
        if (this.tickCount % 10 == 0) {
            this.trackChainedSwords(level);
        }
        this.tickFireSootTrail(level);
        this.tickThrownPlayer(level);
        this.pushIntersectingPlayers(level);
        if (this.behaviorPhase() == BehaviorPhase.BOSS && this.bossStage != BossStage.COLLAPSE && this.bossStage != BossStage.DEFEATED && this.doorEntryTicks() == 0 && this.isAlive()) {
            this.smokeClouds.tick(level, this);
        } else {
            this.smokeClouds.clear();
        }
        if (this.tickDoorEntry(level)) {
            return;
        }
        this.breakEntanglingCobwebs(level);
        this.tickHeavyLanding(level);
        this.avoidWallHugging(level);
        this.tickLowObstacleRecovery(level);
        this.tickBossObstacleTraversal(level);
        if (this.sightingCooldown > 0) {
            --this.sightingCooldown;
        }
        if (this.paranoiaCooldown > 0) {
            --this.paranoiaCooldown;
        }
        if (this.attackCooldown > 0) {
            --this.attackCooldown;
        }
        if (this.hitReactionCooldown > 0) {
            --this.hitReactionCooldown;
        }
        if (this.corridorChargeCooldown > 0) {
            --this.corridorChargeCooldown;
        }
        if (this.rageCalmTicks > 0) {
            --this.rageCalmTicks;
        } else if (this.rage() > 0 && this.tickCount % 160 == 0) {
            int floor;
            floor = DeadSunEventSystem.isEclipseActive(level) && (this.behaviorPhase() == BehaviorPhase.HUNTING || this.behaviorPhase() == BehaviorPhase.CHASING) ? 12 : (this.behaviorPhase() == BehaviorPhase.BOSS && this.bossStage == BossStage.EXTREME ? 12 : 0);
            if (this.behaviorPhase() != BehaviorPhase.CHASING && this.rage() > floor) {
                this.setRage(this.rage() - 1);
            }
        }
        if (this.failedStalkingTicks > 0) {
            --this.failedStalkingTicks;
        }
        if (this.shadowRelocateCooldown > 0) {
            --this.shadowRelocateCooldown;
        }
        for (int index = 0; index < this.bossAttackLockouts.length; ++index) {
            if (this.bossAttackLockouts[index] <= 0) continue;
            int n = index;
            this.bossAttackLockouts[n] = this.bossAttackLockouts[n] - 1;
        }
        Player foundPlayer = this.eclipseTarget == null ? null : level.getPlayerByUUID(this.eclipseTarget);
        ServerPlayer serverPlayer2 = player = foundPlayer instanceof ServerPlayer ? (serverPlayer = (ServerPlayer)foundPlayer) : null;
        if (player == null || !player.isAlive() || player.isSpectator() || player.level() != level) {                // GROID: its arena may stand in any level, not only Asterion's labyrinth dimension
            if (this.behaviorPhase() != BehaviorPhase.BOSS) {
                this.beginRetreat(false);
                this.tickRetreat();
                return;
            }
            player = level.players().stream().filter(candidate -> candidate.isAlive() && !candidate.isSpectator() && !candidate.isCreative() && WorldGenerator.isInsideBossArena(candidate.position())).min(Comparator.comparingDouble(arg_0 -> ((MinotaurEntity)this).distanceToSqr(arg_0))).orElse(null);
            if (player == null) {
                this.setTarget(null);
                this.setAggressive(false);
                this.getNavigation().stop();
                this.setDeltaMovement(Vec3.ZERO);
                this.syncBossBars(level);
                return;
            }
            this.eclipseTarget = player.getUUID();
        }
        if (this.behaviorPhase() != BehaviorPhase.BOSS && this.behaviorPhase() != BehaviorPhase.RETREATING && WorldGenerator.isApproachingCenter(player.position())) {
            this.beginRetreat(false);
        }
        if (this.behaviorPhase() != BehaviorPhase.BOSS && this.tickCount % 20 == 0) {
            AttributeInstance damage;
            int ringPressure = GreekRune.forRadius(player.getX(), player.getZ()).ordinal();
            int rageFloor = ringPressure / 3;
            if (this.rage() < rageFloor) {
                this.setRage(rageFloor);
            }
            if ((damage = this.getAttribute(Attributes.ATTACK_DAMAGE)) != null) {
                damage.setBaseValue(10.0 + (double)ringPressure * 0.48);
            }
        }
        switch (this.behaviorPhase()) {
            case ROAMING: {
                this.tickRoaming(level, player);
                return;
            }
            case HUNTING: {
                this.tickHunting(level, player);
                return;
            }
            case WARNING: {
                this.tickWarning(level, player);
                return;
            }
            case CHASING: {
                this.tickChase(level, player);
                return;
            }
            case RETREATING: {
                this.tickRetreat();
                return;
            }
            case DORMANT: {
                if (DeadSunEventSystem.isEclipseActive(level)) return;
                if (!this.canDespawnUnseen()) return;
                this.discard();
                return;
            }
            case BOSS: {
                this.tickBoss(level, player);
                return;
            }
        }
    }

    private void tickRoaming(ServerLevel level, ServerPlayer player) {
        float lookExposure;
        this.setTarget(null);
        this.setAggressive(false);
        double distance = this.distanceTo((Entity)player);
        if (this.phaseTicks > 0 && this.phaseTicks % 1200 == 0) {
            this.increaseRage(1);
        }
        boolean discovered = (lookExposure = this.playerLookExposure(player, distance)) > 0.12f;
        boolean directSight = this.canAcquirePlayerForChase(player, distance);
        if (discovered && distance <= 52.0 && this.stalkingHallwaySpan() >= 34.0) {
            this.beginWarning(false);
            return;
        }
        int n = this.pursuitDetectionTicks = directSight ? Math.min(24, this.pursuitDetectionTicks + 2) : Math.max(0, this.pursuitDetectionTicks - 1);
        if (this.pursuitDetectionTicks >= 6) {
            this.beginWarning(true);
            return;
        }
        this.tickStalking(level, player, discovered, distance);
        if (discovered) {
            ++this.gazeTicks;
            this.getLookControl().setLookAt((Entity)player, 6.0f, 6.0f);
            if (this.gazeTicks >= 12) {
                this.beginWarning();
            }
        } else {
            this.gazeTicks = Math.max(0, this.gazeTicks - 1);
        }
        this.tickChaseRumble();
    }

    private void tickHunting(ServerLevel level, ServerPlayer player) {
        boolean directSight;
        boolean caughtRunning;
        float lookExposure;
        if (WorldGenerator.isNearSafeRune(level, player.blockPosition()) || MazeNbtStructures.protectedHunterArea(level, player.blockPosition())) {
            this.beginRetreat(false);
            return;
        }
        if (!DeadSunEventSystem.isEclipseActive(level)) {
            this.beginRetreat(false);
            return;
        }
        this.setTarget(null);
        this.setAggressive(false);
        double distance = this.distanceTo((Entity)player);
        if (this.phaseTicks > 0 && this.phaseTicks % 720 == 0) {
            this.increaseRage(1);
        }
        boolean observed = (lookExposure = this.playerLookExposure(player, distance)) > 0.12f;
        this.lastKnownPlayerPosition = player.position();
        Vec3 sampledVelocity = this.previousPlayerSample == null ? player.getDeltaMovement() : player.position().subtract(this.previousPlayerSample);
        this.trackedPlayerVelocity = this.trackedPlayerVelocity.lerp(new Vec3(sampledVelocity.x, 0.0, sampledVelocity.z), 0.22);
        this.previousPlayerSample = player.position();
        if (this.stalkModeTicks > 0) {
            --this.stalkModeTicks;
        }
        boolean bl = caughtRunning = (directSight = this.canAcquirePlayerForChase(player, distance)) && (player.isSprinting() || this.trackedPlayerVelocity.horizontalDistanceSqr() > 0.022);
        int n = directSight ? Math.min(30, this.pursuitDetectionTicks + (caughtRunning ? 3 : 2)) : (this.pursuitDetectionTicks = Math.max(0, this.pursuitDetectionTicks - 1));
        if (this.pursuitDetectionTicks >= 6) {
            this.beginWarning(true);
            return;
        }
        if (observed) {
            ++this.gazeTicks;
            this.getLookControl().setLookAt((Entity)player, 8.0f, 8.0f);
            if (!this.wasObserved && this.sightingCooldown == 0) {
                ++this.sightings;
                if ((this.sightings & 1) == 0) {
                    this.increaseRage(1);
                }
                this.sightingCooldown = 50;
                this.playSound(Asterion.MINOTAUR_AGGRO, 1.8f, 1.0f);
                if (this.sightings > 3 || this.random.nextInt(this.rage() >= 12 ? 3 : 6) == 0) {
                    this.beginWarning();
                    return;
                }
            }
            if (this.gazeTicks >= this.gazeTriggerTicks) {
                this.beginWarning();
                return;
            }
        } else {
            if (this.wasObserved && this.gazeTicks > 15 && this.random.nextBoolean()) {
                this.playSound(Asterion.MINOTAUR_AGGRO, 1.25f, 0.95f);
                this.relocateTicks = this.random.nextIntBetweenInclusive(25, 50);
            }
            this.gazeTicks = Math.max(0, this.gazeTicks - 1);
        }
        this.wasObserved = observed;
        boolean approaching = distance < this.previousTargetDistance - 0.055;
        int n2 = this.approachTicks = approaching ? this.approachTicks + 1 : Math.max(0, this.approachTicks - 2);
        if (directSight && (distance <= (double)AsterionConfig.INSTANCE.minotaurApproachDistance || this.approachTicks >= 12 && distance < (double)AsterionConfig.INSTANCE.minotaurApproachDistance + 7.0)) {
            this.beginWarning(true);
            return;
        }
        this.previousTargetDistance = distance;
        this.tickStalking(level, player, observed, distance);
        this.tickChaseRumble();
    }

    private void tickStalking(ServerLevel level, ServerPlayer player, boolean observed, double distance) {
        boolean playerMovedToNewArea;
        if (this.shadowArrivalTicks > 0) {
            --this.shadowArrivalTicks;
            if (this.shadowArrivalTicks % 3 == 0) {
                level.sendParticles((ParticleOptions)Asterion.RUMBLE_SMOKE, this.getX(), this.getY() + 0.25, this.getZ(), 3, 0.85, 0.3, 0.85, 0.018);
            }
        }
        if (!observed && this.shadowRelocateCooldown <= 0 && (distance > 58.0 || distance < 26.0) && this.phaseTicks % 20 == 0 && (distance > 58.0 || this.random.nextInt(3) == 0) && this.tryShadowRelocation(level, player)) {
            return;
        }
        if (observed && this.stalkMode != StalkMode.OBSERVING && this.stalkMode != StalkMode.VANISHING) {
            this.enterStalkMode(StalkMode.OBSERVING);
        }
        if (this.stalkModeTicks <= 0) {
            this.enterStalkMode(this.nextStalkMode());
        }
        if (observed && this.stalkMode == StalkMode.OBSERVING && this.gazeTicks > 5 && this.random.nextInt(55) == 0) {
            this.playSound(Asterion.MINOTAUR_AGGRO, 1.45f, 0.95f);
            this.enterStalkMode(StalkMode.VANISHING);
        }
        if (this.stalkMode == StalkMode.OBSERVING && distance >= 28.0 && distance <= 50.0) {
            this.getNavigation().stop();
            this.getLookControl().setLookAt((Entity)player, 5.0f, 5.0f);
            return;
        }
        if (!observed && this.paranoiaCooldown <= 0 && distance > 24.0 && distance < 70.0 && this.random.nextInt(260) == 0) {
            if (this.random.nextBoolean()) {
                this.playRoar(0.75f, 0.55f + this.random.nextFloat() * 0.12f, 0.28f);
            } else {
                this.playSound(SoundEvents.RAVAGER_STEP, 0.75f, 0.55f + this.random.nextFloat() * 0.12f);
            }
            this.paranoiaCooldown = this.random.nextIntBetweenInclusive(180, 360);
        }
        --this.awarenessRepathTicks;
        double destinationReach = Math.max(3.0, (double)this.getBbWidth() * 0.75);
        boolean bl = playerMovedToNewArea = this.stalkingAnchor == null || this.stalkingAnchor.distanceToSqr(player.position()) > (double)(AsterionConfig.INSTANCE.cellSize * AsterionConfig.INSTANCE.cellSize) * 2.25;
        if (this.stalkingDestination == null || this.position().distanceToSqr(this.stalkingDestination) < destinationReach * destinationReach || playerMovedToNewArea) {
            this.stalkingDestination = this.chooseStalkingDestination(player);
            this.stalkingAnchor = player.position();
            this.awarenessRepathTicks = 0;
            this.rebuildStalkingRoute(level);
        }
        if (this.stalkingDestination == null) {
            this.stalkingDestination = this.lastKnownPlayerPosition;
        }
        this.followStalkingRoute(level);
        if (distance > 48.0 && this.phaseTicks % 40 == 0 && this.getNavigation().isDone()) {
            Vec3 toward = player.position().subtract(this.position());
            Vec3 direction = new Vec3(toward.x, 0.0, toward.z);
            if (direction.lengthSqr() > 0.01) {
                AABB breach = this.getBoundingBox().expandTowards(direction.normalize().scale(1.7)).inflate(0.35, 0.55, 0.35);
                int broken = WorldGenerator.breakPlayerBlocksAround(level, breach);
                if (broken == 0 && this.failedStalkingTicks > 0) {
                    WeaponScars.wallSlash(level, (Entity)this, this.getYHeadRot(), 0.55f);
                }
                if (broken > 0) {
                    this.playSound(SoundEvents.RAVAGER_ATTACK, 1.6f, 0.54f);
                    level.sendParticles((ParticleOptions)Asterion.RUMBLE_SMOKE, breach.getCenter().x, this.getY() + 1.0, breach.getCenter().z, Math.min(18, broken * 2), 0.65, 0.8, 0.65, 0.04);
                    this.awarenessRepathTicks = 0;
                }
            }
        }
    }

    private StalkMode nextStalkMode() {
        return switch (this.stalkMode) {
            default -> throw new IncompatibleClassChangeError();
            case OBSERVING -> {
                if (this.random.nextBoolean()) {
                    yield StalkMode.VANISHING;
                }
                yield StalkMode.INTERCEPTING;
            }
            case VANISHING -> StalkMode.PATROLLING;
            case PATROLLING -> {
                if (this.random.nextBoolean()) {
                    yield StalkMode.SHADOWING;
                }
                yield StalkMode.INTERCEPTING;
            }
            case SHADOWING -> {
                if (this.random.nextBoolean()) {
                    yield StalkMode.FLANKING;
                }
                yield StalkMode.OBSERVING;
            }
            case FLANKING, INTERCEPTING -> StalkMode.OBSERVING;
        };
    }

    private Vec3 chooseStalkingDestination(ServerPlayer player) {
        int angleMode;
        switch (this.stalkMode) {
            case OBSERVING: {
                angleMode = 0;
                break;
            }
            case FLANKING: 
            case INTERCEPTING: {
                angleMode = 1;
                break;
            }
            default: {
                angleMode = 2;
            }
        }
        if (this.stalkMode == StalkMode.INTERCEPTING && this.trackedPlayerVelocity.horizontalDistanceSqr() > 0.0025) {
            double leadDistance = Mth.clamp((double)(this.trackedPlayerVelocity.horizontalDistance() * 75.0), (double)((double)AsterionConfig.INSTANCE.cellSize * 1.5), (double)((double)AsterionConfig.INSTANCE.cellSize * 5.0));
            Vec3 lead = this.trackedPlayerVelocity.normalize().scale(leadDistance);
            Vec3 predicted = WorldGenerator.nearestMazeCorridor(player.getX() + lead.x, player.getZ() + lead.z);
            if (this.failedStalkingTicks <= 0 || this.failedStalkingDestination == null || predicted.distanceToSqr(this.failedStalkingDestination) > (double)(AsterionConfig.INSTANCE.cellSize * AsterionConfig.INSTANCE.cellSize)) {
                return predicted;
            }
        }
        return this.findStalkingPosition(player, this.stalkMode == StalkMode.PATROLLING, angleMode);
    }

    private void rebuildStalkingRoute(ServerLevel level) {
        this.stalkingRoute.clear();
        if (this.stalkingDestination == null) {
            return;
        }
        List<Vec3> route = WorldGenerator.mazeRoute(level, this.position(), this.stalkingDestination, this.getBbWidth(), this.getBbHeight(), 2048);
        this.stalkingRoute.addAll(route);
        if (route.isEmpty() && this.position().distanceToSqr(this.stalkingDestination) > 16.0) {
            this.failedStalkingDestination = this.stalkingDestination;
            this.failedStalkingTicks = 100;
            this.stalkingDestination = null;
        }
    }

    private void followStalkingRoute(ServerLevel level) {
        double reach = Math.max(2.7, (double)this.getBbWidth() * 0.58);
        while (!this.stalkingRoute.isEmpty() && this.position().distanceToSqr(this.stalkingRoute.peekFirst()) <= reach * reach) {
            this.stalkingRoute.removeFirst();
        }
        if (this.stalkingRoute.isEmpty()) {
            if (this.position().distanceToSqr(this.stalkingDestination) > reach * reach && this.awarenessRepathTicks <= 0) {
                this.rebuildStalkingRoute(level);
            }
            if (this.stalkingRoute.isEmpty()) {
                return;
            }
        }
        if (this.awarenessRepathTicks <= 0 || this.getNavigation().isDone()) {
            double speed;
            Vec3 waypoint = this.routeLookAhead(level, this.stalkingRoute, 3);
            switch (this.stalkMode) {
                case VANISHING: {
                    speed = 0.88;
                    break;
                }
                case FLANKING: 
                case INTERCEPTING: {
                    speed = 0.74;
                    break;
                }
                case PATROLLING: {
                    speed = 0.62;
                    break;
                }
                default: {
                    speed = 0.56;
                }
            }
            if (!this.getNavigation().moveTo(waypoint.x, waypoint.y, waypoint.z, speed)) {
                this.failedStalkingDestination = this.stalkingDestination;
                this.failedStalkingTicks = 100;
                this.stalkingRoute.clear();
                this.awarenessRepathTicks = 2;
            } else {
                this.awarenessRepathTicks = 12;
            }
        }
    }

    private void enterStalkMode(StalkMode mode) {
        this.stalkMode = mode;
        this.stalkModeTicks = switch (mode) {
            default -> throw new IncompatibleClassChangeError();
            case PATROLLING -> this.random.nextIntBetweenInclusive(180, 320);
            case SHADOWING -> this.random.nextIntBetweenInclusive(100, 180);
            case OBSERVING -> this.random.nextIntBetweenInclusive(55, 110);
            case FLANKING -> this.random.nextIntBetweenInclusive(80, 150);
            case INTERCEPTING -> this.random.nextIntBetweenInclusive(90, 160);
            case VANISHING -> this.random.nextIntBetweenInclusive(70, 120);
        };
        this.awarenessRepathTicks = 0;
        this.stalkingDestination = null;
        this.stalkingAnchor = null;
        this.stalkingRoute.clear();
    }

    private void beginWarning() {
        this.beginWarning(false);
    }

    private void beginWarning(boolean urgent) {
        if (this.behaviorPhase() == BehaviorPhase.WARNING || this.behaviorPhase() == BehaviorPhase.CHASING) {
            return;
        }
        this.setBehaviorPhase(BehaviorPhase.WARNING);
        this.warningTicks = 150;
        this.getEntityData().set(DATA_BOSS_ATTACK_TICKS, 0);
        this.getNavigation().stop();
        this.setDeltaMovement(Vec3.ZERO);
        this.playSound(SoundEvents.GOAT_PREPARE_RAM, 2.6f, 0.42f);
    }

    private void tickWarning(ServerLevel level, ServerPlayer player) {
        this.getEntityData().set(DATA_BOSS_ATTACK_TICKS, (150 - this.warningTicks + 1));
        if (150 - this.warningTicks + 1 == MinotaurAnimationTiming.ROAR.roarSoundTick()) {
            this.playRoar(3.0f, 0.7f, 0.65f);
        }
        this.getNavigation().stop();
        this.setDeltaMovement(this.getDeltaMovement().multiply(0.15, 1.0, 0.15));
        this.getLookControl().setLookAt((Entity)player, 5.0f, 5.0f);
        if (this.phaseTicks % 12 == 0) {
            level.sendParticles((ParticleOptions)ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 0.15, this.getZ(), 5, 0.55, 0.05, 0.55, 0.015);
            this.playSound(SoundEvents.RAVAGER_STEP, 1.6f, 0.52f);
        }
        if (--this.warningTicks <= 0) {
            this.beginChase(player);
        }
    }

    private void beginChase(ServerPlayer player) {
        this.setBehaviorPhase(BehaviorPhase.CHASING);
        this.chaseTicks = 0;
        this.chaseLostSightTicks = 0;
        this.escapeDistanceTicks = 0;
        this.sanctuaryGateTicks = 0;
        this.stuckTicks = 0;
        this.chaseRoute.clear();
        this.chaseRouteAnchor = null;
        this.chaseRouteTicks = 0;
        this.hallwayMomentum = 0.0f;
        this.hallwayTarget = 0.0f;
        this.hallwayScanTicks = 0;
        this.terrorCueTicks = this.random.nextIntBetweenInclusive(34, 72);
        this.corridorChargeTicks = 0;
        this.getEntityData().set(DATA_CORRIDOR_CHARGE_TICKS, 0);
        this.corridorChargeCooldown = this.random.nextIntBetweenInclusive(55, 110);
        this.setTarget((LivingEntity)player);
        this.setAggressive(true);
        this.updateChaseSpeed();
        this.playSound(Asterion.MINOTAUR_AGGRO, 3.2f, 1.0f);
    }

    private void tickChase(ServerLevel level, ServerPlayer player) {
        Entity vehicle;
        boolean sealedSanctuary;
        if (this.bossAttackCooldown > 0) {
            --this.bossAttackCooldown;
        }
        if (WorldGenerator.isNearSafeRune(level, player.blockPosition()) || MazeNbtStructures.protectedHunterArea(level, player.blockPosition())) {
            if (this.bossAttack != BossAttack.NONE) {
                this.finishBossAttack(60);
            }
            this.beginRetreat(false);
            return;
        }
        if (this.bossAttack != BossAttack.NONE) {
            if (this.bossAttack != BossAttack.SWORD_COMBO && this.bossAttack != BossAttack.SWORD_THROW && this.bossAttack != BossAttack.SWORD_RECALL) {
                this.finishBossAttack(40);
                return;
            }
            this.tickBossAttack(level, player);
            return;
        }
        if (this.mazeGrabTicks > 0) {
            this.tickMazeGrab(level, player);
            return;
        }
        if (this.tickHitBackoff(level, player, false)) {
            return;
        }
        this.setTarget((LivingEntity)player);
        this.setAggressive(true);
        ++this.chaseTicks;
        double distance = this.distanceTo((Entity)player);
        int n = this.chaseLostSightTicks = this.canSeeWithEyes(player) ? 0 : this.chaseLostSightTicks + 1;
        if (--this.terrorCueTicks <= 0) {
            this.terrorCueTicks = this.random.nextIntBetweenInclusive(Math.max(46, 105 - this.rage() * 4), Math.max(82, 168 - this.rage() * 5));
            this.playSound(SoundEvents.WARDEN_HEARTBEAT, 1.7f, 0.54f + this.random.nextFloat() * 0.12f);
            double roofY = Math.min((double)level.getMaxBuildHeight() - 2.0, player.getY() + Math.max(8.0, (double)AsterionConfig.INSTANCE.wallHeight - 2.0));
            level.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.FALLING_DUST, Asterion.ANCIENT_STONE.defaultBlockState()), player.getX(), roofY, player.getZ(), 12, 3.2, 0.35, 3.2, 0.018);
            if (!this.hasLineOfSight((Entity)player) && this.random.nextInt(3) == 0) {
                this.playRoar(0.82f, 0.48f + this.random.nextFloat() * 0.08f, 0.24f);
            }
        }
        boolean bl = sealedSanctuary = WorldGenerator.isNearSafeRune(level, player.blockPosition()) && this.hasClosedIronBarrierNear(player);
        if (sealedSanctuary) {
            ++this.sanctuaryGateTicks;
            this.getNavigation().stop();
            if (this.sanctuaryGateTicks == 1) {
                this.playRoar(4.2f, 0.72f, 1.05f);
            }
            if (this.sanctuaryGateTicks >= 80) {
                this.beginRetreat(true);
            }
            return;
        }
        this.sanctuaryGateTicks = 0;
        if (this.corridorChargeTicks > 0) {
            this.tickCorridorCharge(level, player);
            return;
        }
        this.tickHallwayMomentum(level, player);
        if (this.tryBeginCorridorCharge(level, player, distance)) {
            return;
        }
        int chaseRepathInterval = Math.max(6, AsterionConfig.INSTANCE.minotaurRepathTicks);
        boolean routeReady = true;
        if (this.getNavigation().isDone() || this.chaseRouteTicks-- <= 0 || this.phaseTicks % chaseRepathInterval == 0) {
            routeReady = this.refreshChasePath(player);
        }
        if (!routeReady && distance < 18.0 && !this.hasLineOfSight((Entity)player) && this.hasClosedIronBarrierNear(player)) {
            ++this.inaccessibleTicks;
            if (this.inaccessibleTicks == 30) {
                this.playRoar(3.4f, 0.88f, 0.74f);
            }
            if (this.inaccessibleTicks >= 120) {
                this.beginRetreat(true);
                return;
            }
        } else {
            this.inaccessibleTicks = Math.max(0, this.inaccessibleTicks - 2);
        }
        if (this.bossAttackCooldown <= 0 && distance <= 8.0 && this.canSeeWithEyes(player) && this.attackReady(BossAttack.SWORD_COMBO)) {
            this.beginBossAttack(player, BossAttack.SWORD_COMBO);
            return;
        }
        if (this.bossAttackCooldown <= 0 && distance > 14.0 && distance < 26.0 && this.hasLineOfSight((Entity)player) && this.attackReady(BossAttack.SWORD_THROW)) {
            this.beginBossAttack(player, BossAttack.SWORD_THROW);
            return;
        }
        double moved = this.position().distanceToSqr(this.previousPosition);
        this.previousPosition = this.position();
        this.stuckTicks = distance > 4.0 && moved < 0.003 ? ++this.stuckTicks : Math.max(0, this.stuckTicks - 2);
        if ((this.stuckTicks > 8 || player.getY() > this.getY() + 5.0) && this.phaseTicks % 5 == 0) {
            Vec3 toward = player.position().subtract(this.position()).normalize();
            AABB breaker = this.getBoundingBox().expandTowards(toward.scale(2.1)).inflate(0.8, 1.2, 0.8);
            int broken = WorldGenerator.breakPlayerBlocksAround(level, breaker);
            if (broken == 0 && this.behaviorPhase() == BehaviorPhase.BOSS && !routeReady && this.stuckTicks > 18) {
                broken = WorldGenerator.breakMazeWallAround(level, breaker, (Entity)this);
            }
            if (broken > 0) {
                this.playSound(SoundEvents.RAVAGER_ATTACK, 1.7f, 0.62f);
                level.sendParticles((ParticleOptions)ParticleTypes.LARGE_SMOKE, breaker.getCenter().x, this.getY() + (double)this.getBbHeight() * 0.45, breaker.getCenter().z, Math.min(28, broken * 2), 0.8, 1.0, 0.8, 0.025);
                this.stuckTicks = 0;
            }
        }
        if (this.behaviorPhase() == BehaviorPhase.BOSS && (this.stuckTicks > AsterionConfig.INSTANCE.minotaurStuckRecoveryTicks || player.getY() > this.getY() + 4.5) && this.onGround() && distance < 32.0 && this.tickCount >= this.obstacleLeapRetryTick) {
            this.obstacleLeapRetryTick = this.tickCount + 60;
            if (MinotaurLeapPlan.find(level, this, player.position()) != null) {
                this.corridorChargeTicks = 0;
                this.getEntityData().set(DATA_CORRIDOR_CHARGE_TICKS, 0);
                this.beginBossAttack(player, BossAttack.LEAP);
                this.stuckTicks = 0;
                return;
            }
            this.getNavigation().stop();
            this.chaseRouteTicks = 0;
        }
        if ((vehicle = player.getVehicle()) != null && distance < 5.0) {
            player.stopRiding();
            vehicle.hurt(this.damageSources().mobAttack((LivingEntity)this), 40.0f);
        }
        if (this.chaseTicks >= AsterionConfig.INSTANCE.minotaurEscapeTicks && distance >= (double)AsterionConfig.INSTANCE.minotaurEscapeDistance) {
            ++this.escapeDistanceTicks;
            if (this.escapeDistanceTicks >= 60) {
                this.beginRetreat(true);
            }
        } else {
            this.escapeDistanceTicks = Math.max(0, this.escapeDistanceTicks - 2);
        }
        this.tickChaseRumble();
    }

    private boolean tryBeginCorridorCharge(ServerLevel level, ServerPlayer player, double distance) {
        if (this.corridorChargeCooldown > 0 || this.hallwayMomentum < 0.58f || this.rage() < 3 || distance < 10.0 || distance > 34.0 || !this.onGround() || Math.abs(player.getY() - this.getY()) > 2.8 || !this.canSeeWithEyes(player)) {
            return false;
        }
        Vec3 lead = player.position().add(player.getDeltaMovement().multiply(6.0, 0.0, 6.0)).subtract(this.position());
        Vec3 horizontal = new Vec3(lead.x, 0.0, lead.z);
        if (horizontal.lengthSqr() < 0.01) {
            return false;
        }
        this.corridorChargeDirection = horizontal.normalize();
        this.corridorChargeTicks = 1;
        this.chargeHits.clear();
        this.getEntityData().set(DATA_CORRIDOR_CHARGE_TICKS, 1);
        this.corridorChargeCooldown = Math.max(95, 190 - this.rage() * 6);
        this.getNavigation().stop();
        this.setDeltaMovement(Vec3.ZERO);
        this.getLookControl().setLookAt((Entity)player, 10.0f, 5.0f);
        this.playSound(Asterion.MINOTAUR_CHARGE_WARNING, 3.0f, 1.0f);
        return true;
    }

    private void tickCorridorCharge(ServerLevel level, ServerPlayer player) {
        this.faceDirection(this.corridorChargeDirection, 10.0f);
        if (this.corridorChargeTicks >= 18) {
            this.emitChargeSmoke(level, this.corridorChargeDirection);
        } else if ((this.tickCount & 1) == 0) {
            this.broadcastGroundTelegraph(level, new BossTelegraphPayload(this.position(), this.corridorChargeDirection, 30.0f, 3, 2, this.getId(), 0.0f, this.getBbWidth() * 0.5f + 0.8f, (float)this.corridorChargeTicks / 18.0f));
        }
        ++this.corridorChargeTicks;
        this.getEntityData().set(DATA_CORRIDOR_CHARGE_TICKS, this.corridorChargeTicks);
        this.getNavigation().stop();
        if (this.corridorChargeTicks < 18) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.08, 1.0, 0.08));
            this.getLookControl().setLookAt((Entity)player, 8.0f, 5.0f);
            if ((this.corridorChargeTicks & 3) == 0) {
                level.sendParticles((ParticleOptions)Asterion.RUMBLE_SMOKE, this.getX(), this.getY() + 0.1, this.getZ(), 7, 0.7, 0.08, 0.7, 0.04);
            }
            return;
        }
        if (this.corridorChargeTicks == 18) {
            this.playSound(Asterion.MINOTAUR_CHARGE_ROAR, 3.4f, 1.0f);
        }
        double speed = 0.64 + (double)this.rage() * 0.014;
        this.setDeltaMovement(this.corridorChargeDirection.x * speed, this.getDeltaMovement().y, this.corridorChargeDirection.z * speed);
        AABB impact = this.getBoundingBox().expandTowards(this.corridorChargeDirection.scale(2.4)).inflate(0.55, 0.35, 0.55);
        this.breakCombatWall(level, impact, this);
        int broken = WorldGenerator.breakPlayerBlocksAround(level, impact);
        if (this.horizontalCollision || broken > 0) {
            broken += WorldGenerator.breakMazeWallAround(level, impact, (Entity)this);
        }
        if (broken > 0) {
            this.playSound(SoundEvents.GENERIC_EXPLODE, 3.2f, 0.4f);
            level.sendParticles((ParticleOptions)ParticleTypes.EXPLOSION, impact.getCenter().x, this.getY() + (double)this.getBbHeight() * 0.42, impact.getCenter().z, Math.min(12, 3 + broken / 7), 1.2, 1.5, 1.2, 0.07);
        }
        if (this.hitChargePlayers(level, impact, 16.0f + (float)this.rage() * 0.35f, this.corridorChargeDirection.scale(3.1).add(0.0, 0.62, 0.0), 1.6f)) {
            this.attackCooldown = 26;
            this.finishCorridorCharge();
            return;
        }
        if ((this.corridorChargeTicks & 1) == 0) {
            level.sendParticles((ParticleOptions)Asterion.RUMBLE_SMOKE, this.getX(), this.getY() + 0.08, this.getZ(), 7, 0.9, 0.08, 0.9, 0.05);
        }
        if (this.corridorChargeTicks >= 58 || this.horizontalCollision && broken == 0) {
            if (this.horizontalCollision) {
                this.playSound(Asterion.MINOTAUR_CHARGE_HIT_WALL, 3.0f, 1.0f);
            }
            this.armHeavyJump();
            this.heavyJumpWasAirborne = true;
            this.tickHeavyLanding(level);
            this.finishCorridorCharge();
        }
    }

    private void finishCorridorCharge() {
        this.chargeHits.clear();
        this.corridorChargeTicks = 0;
        this.getEntityData().set(DATA_CORRIDOR_CHARGE_TICKS, 0);
        this.corridorChargeDirection = Vec3.ZERO;
        this.hallwayMomentum = 0.0f;
        this.hallwayTarget = 0.0f;
        this.setDeltaMovement(this.getDeltaMovement().multiply(0.22, 1.0, 0.22));
        this.updateChaseSpeed();
    }

    private void beginMazeGrab(ServerPlayer player) {
        this.mazeGrabTicks = 1;
        this.mazeGrabbedPlayer = player.getUUID();
        this.getNavigation().stop();
        this.setDeltaMovement(Vec3.ZERO);
        this.setBossAttack(BossAttack.GRAB);
        this.getEntityData().set(DATA_BOSS_ATTACK_TICKS, 1);
        this.getEntityData().set(DATA_GRAB_TARGET_ID, player.getId());
        this.chooseReachArm(player);
        this.clearLockedReach();
        this.playRoar(2.4f, 0.76f, 0.52f);
    }

    private void tickMazeGrab(ServerLevel level, ServerPlayer fallback) {
        ServerPlayer serverPlayer;
        ServerPlayer grabbed;
        ++this.mazeGrabTicks;
        this.getEntityData().set(DATA_BOSS_ATTACK_TICKS, this.mazeGrabTicks);
        Player found = this.mazeGrabbedPlayer == null ? null : level.getPlayerByUUID(this.mazeGrabbedPlayer);
        ServerPlayer serverPlayer2 = grabbed = found instanceof ServerPlayer ? (serverPlayer = (ServerPlayer)found) : null;
        if (grabbed == null || !grabbed.isAlive()) {
            this.finishMazeGrab();
            return;
        }
        this.getLookControl().setLookAt((Entity)grabbed, 12.0f, 8.0f);
        if (this.mazeGrabTicks < 10) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.08, 1.0, 0.08));
            return;
        }
        if (this.mazeGrabTicks < 37) {
            if (this.grabbedReachDirection.lengthSqr() < 0.01) {
                this.lockReachTo((Entity)grabbed);
                grabbed.stopRiding();
                this.getEntityData().set(DATA_HELD_PLAYER, grabbed.getId());
            }
            float hold = Mth.clamp((float)((float)(this.mazeGrabTicks - 10) / 27.0f), (float)0.0f, (float)1.0f);
            double swing = Math.sin((double)hold * Math.PI) * 0.62;
            Vec3 hand = this.reachHandPosition((Entity)grabbed, 0.12 + swing * 0.1, Math.sin((double)hold * Math.PI * 2.0) * 0.22, swing * (double)this.getBbHeight() * 0.09);
            MinotaurEntity.placePlayerInHand(grabbed, hand);
            grabbed.setDeltaMovement(Vec3.ZERO);
            grabbed.resetFallDistance();
            if ((this.mazeGrabTicks & 3) == 0) {
                level.sendParticles((ParticleOptions)Asterion.RUMBLE_SMOKE, hand.x, hand.y, hand.z, 4, 0.4, 0.45, 0.4, 0.025);
            }
            return;
        }
        if (this.mazeGrabTicks == 37) {
            this.getEntityData().set(DATA_HELD_PLAYER, -1);
            Vec3 direction = this.bestMazeThrowDirection(level, grabbed);
            Vec3 impulse = direction.scale(1.72 + this.random.nextDouble() * 0.42).add(0.0, 1.82 + this.random.nextDouble() * 0.42, 0.0);
            grabbed.hurt(this.damageSources().mobAttack((LivingEntity)this), 14.0f);
            this.ragdollPlayer(grabbed, impulse, 1.72f, true);
            level.sendParticles((ParticleOptions)ParticleTypes.EXPLOSION, grabbed.getX(), grabbed.getY() + 0.7, grabbed.getZ(), 5, 0.7, 0.8, 0.7, 0.035);
            this.playSound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 2.3f, 0.58f);
        }
        if (this.mazeGrabTicks >= 47) {
            this.finishMazeGrab();
        }
    }

    private void finishMazeGrab() {
        this.getEntityData().set(DATA_HELD_PLAYER, -1);
        this.mazeGrabTicks = 0;
        this.mazeGrabbedPlayer = null;
        this.setBossAttack(BossAttack.NONE);
        this.getEntityData().set(DATA_GRAB_TARGET_ID, -1);
        this.getEntityData().set(DATA_REACH_ARM, 0);
        this.clearLockedReach();
        this.attackCooldown = 34;
        this.chaseLostSightTicks = 0;
    }

    private boolean canArmReach(ServerPlayer player) {
        Vec3 shoulder = this.shoulderPosition((Entity)player);
        Vec3 target = player.position().add(0.0, (double)player.getBbHeight() * 0.52, 0.0);
        return target.distanceToSqr(shoulder) <= this.armReach() * this.armReach() && player.getY() >= this.getY() - 1.5;
    }

    private void chooseReachArm(ServerPlayer player) {
        int chosen;
        Vec3 forward = Vec3.directionFromRotation((float)0.0f, (float)this.yBodyRot).normalize();
        Vec3 right = new Vec3(-forward.z, 0.0, forward.x);
        int nearerArm = player.position().subtract(this.position()).dot(right) >= 0.0 ? 1 : -1;
        int n = chosen = this.random.nextFloat() < 0.72f ? nearerArm : -nearerArm;
        if (chosen == this.lastReachArm && this.random.nextFloat() < 0.38f) {
            chosen = -chosen;
        }
        this.lastReachArm = chosen;
        this.getEntityData().set(DATA_REACH_ARM, chosen);
    }

    private Vec3 shoulderPosition(Entity target) {
        int arm = (Integer)this.getEntityData().get(DATA_REACH_ARM);
        if (arm == 0) {
            arm = this.lastReachArm;
        }
        Vec3 forward = Vec3.directionFromRotation((float)0.0f, (float)this.yBodyRot).normalize();
        Vec3 right = new Vec3(-forward.z, 0.0, forward.x);
        return this.position().add(right.scale((double)((float)arm * this.getBbWidth()) * 0.3)).add(forward.scale(0.08)).add(0.0, (double)this.getBbHeight() * 0.69, 0.0);
    }

    private double armReach() {
        return (double)this.getBbHeight() * 0.72;
    }

    private Vec3 reachHandPosition(Entity target, double forwardOffset, double lateralOffset, double verticalOffset) {
        Vec3 shoulder = this.shoulderPosition(target);
        Vec3 targetCenter = target.position().add(0.0, (double)target.getBbHeight() * 0.52, 0.0);
        Vec3 delta = targetCenter.subtract(shoulder);
        if (delta.lengthSqr() < 0.001) {
            delta = Vec3.directionFromRotation((float)0.0f, (float)this.yBodyRot).add(0.0, -0.08, 0.0);
        }
        Vec3 direction = this.grabbedReachDirection.lengthSqr() > 0.01 ? this.grabbedReachDirection : delta.normalize();
        double length = this.grabbedReachDirection.lengthSqr() > 0.01 ? this.grabbedReachLength : Mth.clamp((double)delta.length(), (double)(this.armReach() * 0.48), (double)this.armReach());
        Vec3 forward = Vec3.directionFromRotation((float)0.0f, (float)this.yBodyRot).normalize();
        Vec3 right = new Vec3(-forward.z, 0.0, forward.x);
        return shoulder.add(direction.scale(length)).add(forward.scale(forwardOffset)).add(right.scale(lateralOffset)).add(0.0, verticalOffset, 0.0);
    }

    private void lockReachTo(Entity target) {
        Vec3 delta = target.position().add(0.0, (double)target.getBbHeight() * 0.52, 0.0).subtract(this.shoulderPosition(target));
        if (delta.lengthSqr() < 0.001) {
            delta = Vec3.directionFromRotation((float)0.0f, (float)this.yBodyRot).add(0.0, -0.08, 0.0);
        }
        this.grabbedReachDirection = delta.normalize();
        this.grabbedReachLength = Mth.clamp((double)delta.length(), (double)(this.armReach() * 0.48), (double)this.armReach());
    }

    private void clearLockedReach() {
        this.grabbedReachDirection = Vec3.ZERO;
        this.grabbedReachLength = 0.0;
    }

    private static void placePlayerInHand(ServerPlayer player, Vec3 hand) {
        player.setPos(hand.x, hand.y - (double)player.getBbHeight() * 0.52, hand.z);
        player.setDeltaMovement(Vec3.ZERO);
        player.resetFallDistance();
        RagdollServerNetworking.forceAuthority(player, Vec3.ZERO);
    }

    private boolean isPlayerPinned(ServerLevel level, ServerPlayer player) {
        Vec3[] directions;
        int exits = 0;
        AABB body = player.getBoundingBox().deflate(0.04);
        for (Vec3 direction : directions = new Vec3[]{new Vec3(1.0, 0.0, 0.0), new Vec3(-1.0, 0.0, 0.0), new Vec3(0.0, 0.0, 1.0), new Vec3(0.0, 0.0, -1.0)}) {
            if (!level.noCollision((Entity)player, body.move(direction.scale(3.2)))) continue;
            ++exits;
        }
        return exits <= 1 || exits <= 2 && player.getDeltaMovement().horizontalDistanceSqr() < 0.018 && this.distanceToSqr((Entity)player) < 23.04;
    }

    private Vec3 bestMazeThrowDirection(ServerLevel level, ServerPlayer player) {
        Vec3[] directions = new Vec3[]{new Vec3(1.0, 0.0, 0.0), new Vec3(-1.0, 0.0, 0.0), new Vec3(0.0, 0.0, 1.0), new Vec3(0.0, 0.0, -1.0)};
        int start = this.random.nextInt(directions.length);
        Vec3 best = directions[start];
        double bestClearance = -1.0;
        AABB body = player.getBoundingBox().deflate(0.08);
        for (int index = 0; index < directions.length; ++index) {
            Vec3 direction = directions[(start + index) % directions.length];
            double clearance = 0.0;
            for (double distance = 2.0; distance <= 18.0 && level.noCollision((Entity)player, body.move(direction.scale(distance))); distance += 2.0) {
                clearance = distance;
            }
            if (!(clearance > bestClearance)) continue;
            bestClearance = clearance;
            best = direction;
        }
        return best;
    }

    private boolean refreshChasePath(ServerPlayer player) {
        Vec3 waypoint;
        boolean routed;
        Vec3 observedVelocity = new Vec3(player.getDeltaMovement().x, 0.0, player.getDeltaMovement().z);
        this.trackedPlayerVelocity = this.trackedPlayerVelocity.lerp(observedVelocity, 0.28);
        if (this.distanceToSqr((Entity)player) <= 1156.0 && this.hasLineOfSight((Entity)player)) {
            this.chaseRoute.clear();
            this.chaseRouteAnchor = player.position();
            Vec3 toPlayer = player.position().subtract(this.position());
            Vec3 vec3 = new Vec3(toPlayer.x, 0.0, toPlayer.z);
            if (vec3.lengthSqr() < 11.559999999999999) {
                this.getNavigation().stop();
                this.chaseRouteTicks = 3;
                return true;
            }
            double leadTicks = Mth.clamp((double)((double)this.distanceTo((Entity)player) * 0.18), (double)1.5, (double)5.0);
            Vec3 pursuit = player.position().add(this.trackedPlayerVelocity.scale(leadTicks));
            boolean direct = this.getNavigation().moveTo(pursuit.x, pursuit.y, pursuit.z, 1.0);
            this.chaseRouteTicks = direct ? 8 : 2;
            return direct;
        }
        double leadTicks = Mth.clamp((double)((double)this.distanceTo((Entity)player) * 0.36), (double)4.0, (double)14.0);
        Vec3 velocityLead = this.trackedPlayerVelocity.scale(leadTicks);
        Vec3 predicted = WorldGenerator.nearestMazeCorridor(player.getX() + velocityLead.x, player.getZ() + velocityLead.z);
        double cell = AsterionConfig.INSTANCE.cellSize;
        boolean predictionChangedCell = this.chaseRouteAnchor == null || this.chaseRouteAnchor.distanceToSqr(predicted) > cell * cell * 0.72;
        double reach = Math.max(2.8, (double)this.getBbWidth() * 0.58);
        while (!this.chaseRoute.isEmpty() && this.position().distanceToSqr(this.chaseRoute.peekFirst()) <= reach * reach) {
            this.chaseRoute.removeFirst();
        }
        if (predictionChangedCell || this.chaseRoute.isEmpty()) {
            this.chaseRoute.clear();
            this.chaseRoute.addAll(WorldGenerator.mazeRoute((ServerLevel)this.level(), this.position(), predicted, this.getBbWidth(), this.getBbHeight(), 3072));
            this.chaseRouteAnchor = predicted;
        }
        boolean bl = routed = (waypoint = this.routeLookAhead((ServerLevel)this.level(), this.chaseRoute, 4)) != null && this.getNavigation().moveTo(waypoint.x, waypoint.y, waypoint.z, 1.0);
        if (!routed && this.hasLineOfSight((Entity)player)) {
            routed = this.getNavigation().moveTo((Entity)player, 1.0);
        }
        this.chaseRouteTicks = routed ? 10 : 3;
        return routed;
    }

    private Vec3 routeLookAhead(ServerLevel level, ArrayDeque<Vec3> route, int nodeBudget) {
        Vec3 first = route.peekFirst();
        if (first == null) {
            return null;
        }
        Vec3 best = first;
        AABB body = this.getBoundingBox().deflate(0.1).move(0.0, 0.08, 0.0);
        Iterator<Vec3> nodes = route.iterator();
        int inspected = 0;
        while (nodes.hasNext() && inspected++ < nodeBudget) {
            AABB swept;
            Vec3 candidate = nodes.next();
            Vec3 delta = candidate.subtract(this.position());
            if (Math.abs(delta.y) > (double)this.getBbHeight() * 0.45 || !level.noCollision((Entity)this, swept = body.expandTowards(delta).inflate(0.08, 0.0, 0.08))) break;
            best = candidate;
        }
        return best;
    }

    private boolean hasClosedIronBarrierNear(ServerPlayer player) {
        BlockPos center = player.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed((BlockPos)center.offset(-3, -1, -3), (BlockPos)center.offset(3, 4, 3))) {
            Block block = this.level().getBlockState(pos).getBlock();
            if (block != Blocks.IRON_DOOR && block != Blocks.IRON_TRAPDOOR && block != Blocks.IRON_BARS) continue;
            return true;
        }
        return false;
    }

    public void setEntryVisualTime(double time) {
        this.clientEntryVisualTime = time;
    }

    public int doorEntryTicks() {
        return (Integer)this.getEntityData().get(DATA_DOOR_ENTRY_TICKS);
    }

    private void beginDoorEntry(Direction playerEntrance) {
        this.entryFacing = MinotaurArenaEntrances.BOSS_ENTRANCE;
        this.entryDoor = MinotaurArenaEntrances.door(this.entryFacing);
        if (!(this.level().getBlockEntity(this.entryDoor) instanceof MinotaurDoorBlockEntity)) {
            MinotaurDoorBlock.place(this.level(), this.entryDoor, this.entryFacing);
            if (!(this.level().getBlockEntity(this.entryDoor) instanceof MinotaurDoorBlockEntity)) {
                return;
            }
        }
        this.doorEntryStarted = true;
        this.noPhysics = false;
        this.setNoGravity(false);
        Vec3 behind = Vec3.atBottomCenterOf((Vec3i)this.entryDoor).add(Vec3.atLowerCornerOf((Vec3i)this.entryFacing.getNormal()).scale(MinotaurEntranceMotion.setback(this.getBbWidth())));
        MinotaurArenaEntrances.clearBossEntryPath((ServerLevel)this.level(), this.getBbWidth(), this.getBbHeight(), false);
        this.setPos(behind.x, behind.y, behind.z);
        this.setDeltaMovement(Vec3.ZERO);
        this.getEntityData().set(DATA_DOOR_ENTRY_TICKS, 1);
    }

    private boolean tickDoorEntry(ServerLevel level) {
        MinotaurDoorBlockEntity door;
        BlockEntity blockEntity;
        int tick = this.doorEntryTicks();
        if (tick <= 0 || this.entryDoor == null || this.entryFacing == null) {
            return false;
        }
        this.noPhysics = false;
        this.getNavigation().stop();
        this.setTarget(null);
        this.setAggressive(false);
        Vec3 inward = Vec3.atLowerCornerOf((Vec3i)this.entryFacing.getOpposite().getNormal());
        float yaw = (float)(Math.atan2(-inward.x, inward.z) * 57.2957763671875);
        this.setYRot(yaw);
        this.setYHeadRot(yaw);
        this.yBodyRot = yaw;
        if (!WorldGenerator.isBossArenaReady()) {
            this.setDeltaMovement(Vec3.ZERO);
            return true;
        }
        int elapsed = tick - 1;
        if (elapsed == MinotaurAnimationTiming.ENTRY_ROAR.roarSoundTick()) {
            this.playSound(Asterion.MINOTAUR_ENTRY_ROAR, 6.0f, 1.5f);
        }
        if (elapsed == 50 && (blockEntity = level.getBlockEntity(this.entryDoor)) instanceof MinotaurDoorBlockEntity) {
            door = (MinotaurDoorBlockEntity)blockEntity;
            door.beginBreach();
        }
        if (elapsed < 162) {
            this.setDeltaMovement(Vec3.ZERO);
        } else if (elapsed == 162) {
            MinotaurArenaEntrances.breakLintel(level, this.entryFacing, this.getBbHeight());
            blockEntity = level.getBlockEntity(this.entryDoor);
            if (blockEntity instanceof MinotaurDoorBlockEntity) {
                door = (MinotaurDoorBlockEntity)blockEntity;
                door.breakOff();
            }
            MinotaurDoorBlock.removeDoor((Level)level, this.entryDoor, this.entryFacing);
            MinotaurArenaEntrances.clearBossEntryPath(level, this.getBbWidth(), this.getBbHeight(), true);
            ArenaDebris.entranceBurst(level, this.entryDoor, inward, this.getBbHeight());
            level.playSound(null, this.entryDoor, Asterion.MINOTAUR_DOOR_BREAK, SoundSource.HOSTILE, 1.2f, 0.9f);
        }
        this.setNoGravity(true);
        this.setDeltaMovement(Vec3.ZERO);
        Vec3 entryPoint = MinotaurEntranceMotion.point(elapsed, this.getBbWidth());
        this.setPos(entryPoint.x, entryPoint.y, entryPoint.z);
        this.resetFallDistance();
        this.setOnGround(true);
        if (elapsed == 190) {
            level.sendParticles((ParticleOptions)Asterion.DOOR_SMOKE, this.getX(), this.getY() + 0.2, this.getZ(), 36, 2.5, 0.2, 2.5, 0.06);
            this.playSound(Asterion.MINOTAUR_LAND_LIGHT, 1.0f, 0.8f);
        }
        if (elapsed >= 290) {
            MinotaurDoorBlock.removeDoor((Level)level, this.entryDoor, this.entryFacing);
            this.getEntityData().set(DATA_DOOR_ENTRY_TICKS, 0);
            this.setNoGravity(false);
            this.noPhysics = false;
            Vec3 fallback = Vec3.atBottomCenterOf((Vec3i)MinotaurArenaEntrances.gate(this.entryFacing)).add(inward.scale((double)this.getBbWidth() * 0.5 + 2.25));
            if (!WorldGenerator.isInsideBossArena(this.position()) && level.noCollision((Entity)this, this.getBoundingBox().move(fallback.subtract(this.position())))) {
                this.setPos(fallback.x, fallback.y, fallback.z);
            }
            this.bossAttackCooldown = Math.max(40, 34);
            return false;
        }
        this.getEntityData().set(DATA_DOOR_ENTRY_TICKS, (tick + 1));
        return true;
    }

    private void beginBossIntercept(ServerPlayer player) {
        this.maxRageRoared = false;
        this.targetFocusUntil = this.tickCount + 140;
        this.scaledBossPartySize = 1;
        this.combatThreat.clear();
        this.playerHitPressure.clear();
        this.brazierRelights.clear();
        this.getEntityData().set(DATA_CORRIDOR_CHARGE_TICKS, 0);
        this.setBehaviorPhase(BehaviorPhase.BOSS);
        this.setTarget((LivingEntity)player);
        this.setAggressive(false);
        this.getNavigation().stop();
        this.setBossAttack(BossAttack.NONE);
        this.bossAttackCooldown = 55;
        this.interruptRegeneration();
        this.smokeClouds.clear();
        Arrays.fill(this.bossAttackLockouts, 0);
        Arrays.fill(this.attacksSinceUse, 0);
        this.weaponAdvanceTicks = 0;
        this.weaponUsesRemaining = 0;
        this.setBossStage(BossStage.PILLARS);
        this.collapseTicks = 0;
        this.riposteTicks = 0;
        this.pillarOpportunityTicks = 0;
        this.grabbedPlayer = null;
        this.getEntityData().set(DATA_HELD_PLAYER, -1);
        this.thrownPlayer = null;
        this.throwWallImpact = null;
        this.grapplePull = false;
        this.wallPinTicks = 0;
        this.throwPursuitPending = false;
        this.wallPinPoint = null;
        this.chainGrappleTarget = null;
        this.punchComboTarget = null;
        this.punchComboFromChain = false;
        this.punchStrikeMask = 0;
        this.wallComboTarget = null;
        this.wallComboWindow = 0;
        this.airborneCatchTarget = null;
        this.airborneCatchWindow = 0;
        this.wallShoveHit = false;
        this.leapImpactTick = -1;
        this.leapImpactOrigin = Vec3.ZERO;
        this.leapShockwaveHits.clear();
        this.stompTarget = null;
        this.stompTargetPosition = Vec3.ZERO;
        this.stompWasAirborne = false;
        this.storedArrows = 0;
        this.arrowReturnTarget = null;
        this.lightningStrikeTarget = Vec3.ZERO;
        this.lightningStrikeResolved = false;
        this.lastBossAttack = BossAttack.NONE;
        this.attackBeforeLast = BossAttack.NONE;
        this.getEntityData().set(DATA_REACH_ARM, 0);
        this.updateChaseSpeed();
        this.syncBossPartyScaling((ServerLevel)this.level(), true);
        this.playSound(SoundEvents.RAVAGER_AMBIENT, 2.4f, 0.38f);
    }

    private void tickBoss(ServerLevel level, ServerPlayer player) {
        if (ArenaDeathRecovery.isRecovering(player) || BossArenaEncounter.isSealed(level) && !BossArenaEncounter.isActiveFighter(player)) {
            player = level.players().stream().filter(BossArenaEncounter::isActiveFighter).min(Comparator.comparingDouble(arg_0 -> ((MinotaurEntity)this).distanceToSqr(arg_0))).orElse(null);
            if (player == null) {
                this.getNavigation().stop();
                this.setTarget(null);
                this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
                return;
            }
            this.eclipseTarget = player.getUUID();
        }
        this.tickBrazierRage(level);
        if (this.phaseTicks % 40 == 0) {
            this.syncBossPartyScaling(level, false);
        }
        if (this.phaseTicks % 20 == 0) {
            this.combatThreat.replaceAll((id, threat) -> threat * 0.9);
            this.combatThreat.entrySet().removeIf(entry -> (Double)entry.getValue() < 0.1 || level.getPlayerByUUID((UUID)entry.getKey()) == null);
            this.playerHitPressure.entrySet().removeIf(entry -> this.tickCount - ((int[])entry.getValue())[1] > 100);
        }
        if (this.bossPartySize > 1 && this.tickCount >= this.targetFocusUntil && this.phaseTicks % 20 == 0 && this.bossAttack == BossAttack.NONE && this.weaponSwapTicks() == 0 && !this.throwPursuitPending && this.airborneCatchWindow <= 0 && this.wallComboWindow <= 0) {
            double currentScore;
            ServerPlayer tacticalTarget = level.players().stream().filter(candidate -> this.validBossTarget(level, (ServerPlayer)candidate)).max(Comparator.comparingDouble(this::bossTargetScore)).orElse(null);
            double d = currentScore = this.validBossTarget(level, player) ? this.bossTargetScore(player) : -1000.0;
            if (tacticalTarget != null && !tacticalTarget.getUUID().equals(player.getUUID()) && this.bossTargetScore(tacticalTarget) > currentScore + 4.0) {
                this.eclipseTarget = tacticalTarget.getUUID();
                player = tacticalTarget;
                this.targetFocusUntil = this.tickCount + 110 + this.random.nextInt(51);
                this.trackedPlayerVelocity = Vec3.ZERO;
            }
        }
        this.setTarget((LivingEntity)player);
        this.trackedPlayerVelocity = this.trackedPlayerVelocity.lerp(new Vec3(player.getDeltaMovement().x, 0.0, player.getDeltaMovement().z), 0.24);
        this.syncBossBars(level);
        if (this.bossStunTicks > 0) {
            --this.bossStunTicks;
            this.riposteTicks = Math.max(this.riposteTicks, this.bossStunTicks + 1);
            this.setAggressive(false);
            this.getNavigation().stop();
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.08, 1.0, 0.08));
            if ((this.bossStunTicks & 5) == 0) {
                level.sendParticles((ParticleOptions)ParticleTypes.CRIT, this.getX(), this.getY() + (double)this.getBbHeight() * 0.72, this.getZ(), 5, 0.7, 0.35, 0.7, 0.05);
            }
            return;
        }
        if (this.bossStage == BossStage.EXTREME && this.phaseTicks % 240 == 0) {
            this.increaseRage(1);
        }
        if (this.riposteTicks > 0) {
            --this.riposteTicks;
        }
        if (this.bossPressureWindowTicks > 0) {
            --this.bossPressureWindowTicks;
        }
        if (this.hitReactionCooldown <= 0) {
            this.bossPressureHits = 0;
        }
        boolean minotaurInside = WorldGenerator.isInsideBossArena(this.position());
        boolean playerInside = WorldGenerator.isInsideBossArena(player.position());
        if (!minotaurInside) {
            Vec3 approach = WorldGenerator.bossArenaApproach(this.position());
            if (this.position().distanceToSqr(approach) > 20.0) {
                if (this.getNavigation().isDone() || this.phaseTicks % 12 == 0) {
                    this.moveByMazeRoute(level, approach, 0.76, 2048);
                }
            } else {
                this.getNavigation().stop();
                Vec3 inward = this.combatCenter().subtract(this.position());
                Vec3 horizontal = new Vec3(inward.x, 0.0, inward.z).normalize();
                this.setDeltaMovement(horizontal.scale(0.34).add(0.0, this.getDeltaMovement().y, 0.0));
            }
            this.tickChaseRumble();
            return;
        }
        if (!playerInside) {
            if (this.bossStage == BossStage.EXTREME && this.phaseTicks > 100 && this.horizontalDistanceToArenaCenter(player.position()) < 62.0 && this.phaseTicks % 16 == 0) {
                this.containArenaEscape(level, player);
            }
            this.setAggressive(false);
            this.setBossAttack(BossAttack.NONE);
            Vec3 center = this.combatCenter();
            if (this.position().distanceToSqr(center) > 9.0) {
                this.getNavigation().moveTo(center.x, center.y, center.z, 0.54);
            } else {
                this.getNavigation().stop();
                this.getLookControl().setLookAt((Entity)player, 3.0f, 3.0f);
            }
            return;
        }
        if (!WorldGenerator.isBossArenaReady()) {
            this.setAggressive(false);
            this.getNavigation().stop();
            this.getLookControl().setLookAt((Entity)player, 3.0f, 3.0f);
            return;
        }
        if (this.bossStage == BossStage.PILLARS && WorldGenerator.bossPillarsRemaining() <= 0) {
            this.beginCollapse(level);
        }
        if (this.bossStage == BossStage.COLLAPSE) {
            this.tickCollapse(level, player);
            return;
        }
        if (this.bossStage == BossStage.DEFEATED) {
            this.tickDefeated(level);
            return;
        }
        this.setAggressive(true);
        this.tickRegeneration(level);
        if (this.bossAttack != BossAttack.NONE) {
            this.tickBossAttack(level, player);
            return;
        }
        if (this.tickHitBackoff(level, player, true)) {
            return;
        }
        if (this.bossAttackCooldown > 0) {
            --this.bossAttackCooldown;
        }
        if (this.tickPendingCombos(level)) {
            return;
        }
        if (this.tryMaxRageRoar(player)) {
            return;
        }
        double distance = this.distanceTo((Entity)player);
        if (this.attackReady(BossAttack.RAGDOLL_STOMP) && distance <= 24.0 && RagdollServerNetworking.isRagdolled(player) && this.bossAttackCooldown <= 18) {
            this.beginBossAttack(player, BossAttack.RAGDOLL_STOMP);
            return;
        }
        if (this.storedArrows > 0 && this.attackReady(BossAttack.ARROW_RETURN) && distance > 5.0 && this.bossAttackCooldown <= 12) {
            this.beginBossAttack(player, BossAttack.ARROW_RETURN);
            return;
        }
        this.getLookControl().setLookAt((Entity)player, 8.0f, 8.0f);
        Vec3 phaseOnePillarTarget = null;
        if (this.bossStage == BossStage.PILLARS) {
            phaseOnePillarTarget = WorldGenerator.bossPillarChargeTarget(this.position(), player.position());
            int n = this.pillarOpportunityTicks = phaseOnePillarTarget == null ? Math.max(0, this.pillarOpportunityTicks - 2) : Math.min(40, this.pillarOpportunityTicks + 1);
        }
        if (this.bossAttackCooldown <= 0 && this.weaponMode() != 0 && this.weaponUsesRemaining > 0 && distance > 7.0 && distance < 24.0 && this.hasLineOfSight((Entity)player) && (this.weaponMode() != 1 || !(distance > 12.0) || !this.attackReady(BossAttack.AXE_THROW)) && this.weaponAdvanceTicks++ < 20) {
            if (this.getNavigation().isDone() || this.phaseTicks % 12 == 0) {
                this.getNavigation().moveTo((Entity)player, 1.0);
            }
            return;
        }
        if (this.bossAttackCooldown <= 0) {
            BossAttack next;
            double bossRadius = Math.sqrt(this.getX() * this.getX() + this.getZ() * this.getZ());
            boolean pressuredAtWall = bossRadius > 27.0 && distance < 6.5;
            int n = this.cornerPressureTicks = pressuredAtWall ? Math.min(60, this.cornerPressureTicks + 1) : Math.max(0, this.cornerPressureTicks - 2);
            if ((this.bossPressureHits >= 4 || this.cornerPressureTicks >= 24) && (this.weaponMode() == 0 || this.shouldHornRam(player)) && (this.attackReady(BossAttack.PUNCH_COMBO) || this.shouldHornRam(player) || distance < 4.4 && this.attackReady(BossAttack.BACK_KICK))) {
                this.bossPressureHits = 0;
                this.cornerPressureTicks = 0;
                BossAttack pressureResponse = this.shouldHornRam(player) ? BossAttack.HORN_RAM : (distance < 4.4 && this.attackReady(BossAttack.BACK_KICK) ? BossAttack.BACK_KICK : BossAttack.PUNCH_COMBO);
                this.beginBossAttack(player, pressureResponse);
                return;
            }
            if (this.bossStage == BossStage.PILLARS) {
                if (phaseOnePillarTarget != null && this.pillarOpportunityTicks >= 18 && this.attackReady(BossAttack.CHARGE) && this.lastBossAttack != BossAttack.CHARGE && this.weaponUsesRemaining == 0) {
                    this.beginBossAttack(player, BossAttack.CHARGE);
                    Vec3 towardPillar = phaseOnePillarTarget.subtract(this.position());
                    this.bossChargeDirection = new Vec3(towardPillar.x, 0.0, towardPillar.z).normalize();
                    this.bossChargeTargetsPillar = true;
                    this.pillarOpportunityTicks = 0;
                    return;
                }
                BossAttack next2 = this.choosePillarAttack(player, distance);
                if (next2 != BossAttack.NONE) {
                    this.beginBossAttack(player, next2);
                    return;
                }
                if (distance > 4.8) {
                    Vec3 waypoint = this.hasLineOfSight((Entity)player) ? player.position() : WorldGenerator.bossArenaTacticalWaypoint(this.position(), player.position());
                    this.getNavigation().moveTo(waypoint.x, waypoint.y, waypoint.z, 0.72);
                }
                this.bossAttackCooldown = 8;
                return;
            }
            if (this.bossStage == BossStage.EXTREME) {
                next = this.chooseExtremeAttack(player, distance);
            } else {
                next = distance > 8.0 || this.random.nextInt(3) != 0 ? BossAttack.CHARGE : (this.random.nextBoolean() ? BossAttack.CLEAVE : BossAttack.SLAM);
            }
            if (next == BossAttack.NONE) {
                this.bossAttackCooldown = 6;
                return;
            }
            this.beginBossAttack(player, next);
        } else if (distance > 4.5 && this.phaseTicks % 12 == 0) {
            Vec3 waypoint = this.hasLineOfSight((Entity)player) ? player.position() : WorldGenerator.bossArenaTacticalWaypoint(this.position(), player.position());
            this.getNavigation().moveTo(waypoint.x, waypoint.y, waypoint.z, 0.82);
        }
        this.tickChaseRumble();
    }

    private boolean tickPendingCombos(ServerLevel level) {
        ServerPlayer serverPlayer;
        ServerPlayer target;
        Player found;
        if (this.airborneCatchWindow > 0) {
            --this.airborneCatchWindow;
            found = this.airborneCatchTarget == null ? null : level.getPlayerByUUID(this.airborneCatchTarget);
            ServerPlayer serverPlayer2 = target = found instanceof ServerPlayer ? (serverPlayer = (ServerPlayer)found) : null;
            if (target == null || !target.isAlive() || target.isCreative() || target.isSpectator()) {
                this.airborneCatchTarget = null;
                this.airborneCatchWindow = 0;
            } else {
                if (!target.onGround() && target.getY() > this.getY() + 1.35) {
                    double distance = this.distanceTo((Entity)target);
                    if (distance <= 6.3 && this.attackReady(BossAttack.GRAB)) {
                        this.bossAttackLockouts[BossAttack.GRAB.ordinal()] = 0;
                        this.beginBossAttack(target, BossAttack.GRAB);
                        this.airborneCatchTarget = null;
                        this.airborneCatchWindow = 0;
                    } else if (this.phaseTicks % 3 == 0 || this.getNavigation().isDone()) {
                        this.getNavigation().moveTo((Entity)target, 1.28 + (double)this.rage() * 0.018);
                    }
                    return true;
                }
                this.airborneCatchTarget = null;
                this.airborneCatchWindow = 0;
            }
        }
        if (this.wallComboWindow <= 0) {
            return false;
        }
        --this.wallComboWindow;
        found = this.wallComboTarget == null ? null : level.getPlayerByUUID(this.wallComboTarget);
        ServerPlayer serverPlayer3 = target = found instanceof ServerPlayer ? (serverPlayer = (ServerPlayer)found) : null;
        if (target == null || !target.isAlive() || target.isCreative() || target.isSpectator()) {
            this.throwPursuitPending = false;
            this.wallComboTarget = null;
            this.wallComboWindow = 0;
            return false;
        }
        if (this.throwPursuitPending && (double)this.distanceTo((Entity)target) > 6.25) {
            BossAttack pursuit;
            pursuit = this.attackReady(BossAttack.CHARGE) && this.hasClearChargeLane((Player)target, true) ? BossAttack.CHARGE : (this.attackReady(BossAttack.CHAIN_GRAPPLE) && this.hasLineOfSight((Entity)target) ? BossAttack.CHAIN_GRAPPLE : BossAttack.NONE);
            if (pursuit != BossAttack.NONE) {
                this.throwPursuitPending = false;
                this.beginBossAttack(target, pursuit);
                return true;
            }
        }
        if ((double)this.distanceTo((Entity)target) < 5.5 && this.attackReady(BossAttack.PUNCH_SINGLE)) {
            this.throwPursuitPending = false;
            this.wallComboWindow = 0;
            this.beginBossAttack(target, BossAttack.PUNCH_SINGLE);
            return true;
        }
        return false;
    }

    private void scheduleWallCombo(ServerPlayer player, int ticks) {
        this.wallComboTarget = player.getUUID();
        this.wallComboWindow = Math.max(this.wallComboWindow, ticks + Math.round(this.gearPressure * 30.0f));
    }

    private boolean canCatchPlayer(ServerPlayer player) {
        double horizontal = player.position().subtract(this.position()).horizontalDistance();
        return !player.isSpectator() && player.isAlive() && horizontal <= 5.4 && player.getY() >= this.getY() - 1.5 && player.getY() <= this.getY() + (double)this.getBbHeight() && (horizontal <= 3.2 || this.canArmReach(player));
    }

    private boolean shouldPrioritizeGrab(ServerPlayer player) {
        return this.attackReady(BossAttack.GRAB) && this.canCatchPlayer(player) && this.hasLineOfSight((Entity)player) && (!player.onGround() && player.getY() - this.getY() >= 1.8 || player.position().subtract(this.position()).horizontalDistance() <= 3.2);
    }

    public int heldPlayerId() {
        return this.isDefeatedBoss() || !this.isAlive() || this.isRemoved() ? -1 : (Integer)this.getEntityData().get(DATA_HELD_PLAYER);
    }

    private boolean nearThrowWall(ServerPlayer player) {
        return this.throwWallImpact != null && player.position().distanceToSqr(this.throwWallImpact) < 16.0;
    }

    public static boolean isHeld(Entity player) {
        return !player.level().getEntitiesOfClass(MinotaurEntity.class, player.getBoundingBox().inflate(16.0), boss -> boss.isAlive() && boss.heldPlayerId() == player.getId()).isEmpty();
    }

    public static boolean controlsPlayer(Entity player) {
        return !player.level().getEntitiesOfClass(MinotaurEntity.class, player.getBoundingBox().inflate(96.0), boss -> boss.isAlive() && !boss.isDefeatedBoss() && !boss.isRemoved() && (boss.heldPlayerId() == player.getId() || player.getUUID().equals(boss.thrownPlayer) || boss.bossAttack == BossAttack.WALL_SHOVE && boss.wallPinTicks > 0 && player.getUUID().equals(boss.wallComboTarget))).isEmpty();
    }

    private void tickThrownPlayer(ServerLevel level) {
        boolean arrived;
        Vec3 next;
        BlockPos nextBlock;
        ServerPlayer player;
        if (this.thrownPlayer == null) {
            return;
        }
        Player found = level.getPlayerByUUID(this.thrownPlayer);
        if (!(found instanceof ServerPlayer) || !(player = (ServerPlayer)found).isAlive() || player.isSpectator() || ++this.throwFlightTicks > (this.grapplePull ? 14 : 60)) {
            this.thrownPlayer = null;
            this.grapplePull = false;
            return;
        }
        if (this.grapplePull) {
            double remaining = Math.max(0.0, player.position().subtract(this.position()).horizontalDistance() - 3.0);
            double step = this.throwVelocity.horizontalDistance();
            if (step > remaining && step > 0.001) {
                this.throwVelocity = new Vec3(this.throwVelocity.x * remaining / step, this.throwVelocity.y, this.throwVelocity.z * remaining / step);
            }
        }
        if (!level.hasChunk((nextBlock = BlockPos.containing((Position)(next = player.position().add(this.throwVelocity)))).getX() >> 4, nextBlock.getZ() >> 4)) {
            this.thrownPlayer = null;
            this.grapplePull = false;
            return;
        }
        if (this.hornKnockback) {
            double remaining = Math.max(0.0, this.hornTravelLimit - this.hornTravel);
            double horizontal = this.throwVelocity.horizontalDistance();
            if (horizontal > remaining) {
                this.throwVelocity = new Vec3(this.throwVelocity.x * remaining / horizontal, this.throwVelocity.y, this.throwVelocity.z * remaining / horizontal);
            }
        }
        Vec3 beforeMove = player.position();
        player.setDeltaMovement(this.throwVelocity);
        player.move(MoverType.SELF, this.throwVelocity);
        if (this.hornKnockback) {
            this.hornTravel += player.position().subtract(beforeMove).horizontalDistance();
        }
        boolean wall = player.horizontalCollision;
        boolean landed = player.verticalCollision && this.throwVelocity.y < 0.0;
        player.teleportTo(player.getX(), player.getY(), player.getZ());
        player.resetFallDistance();
        this.throwVelocity = new Vec3(this.throwVelocity.x * 0.91, (this.throwVelocity.y - 0.08) * 0.98, this.throwVelocity.z * 0.91);
        boolean bl = arrived = this.grapplePull && player.position().subtract(this.position()).horizontalDistance() <= 3.05;
        if (wall || landed || arrived || this.hornKnockback && this.hornTravel >= this.hornTravelLimit - 0.001) {
            this.thrownPlayer = null;
            this.throwVelocity = Vec3.ZERO;
            if (wall && !this.hornKnockback && !this.grapplePull) {
                this.throwWallImpact = player.position();
                player.invulnerableTime = 0;
                player.hurt(this.damageSources().mobAttack((LivingEntity)this), 10.0f);
                this.scheduleWallCombo(player, 150);
                level.sendParticles((ParticleOptions)ParticleTypes.EXPLOSION, player.getX(), player.getY() + 0.8, player.getZ(), 3, 0.4, 0.5, 0.4, 0.02);
                this.playSound(SoundEvents.PLAYER_BIG_FALL, 2.0f, 0.65f);
            }
            this.grapplePull = false;
        }
        player.setDeltaMovement(this.throwVelocity);
        player.hurtMarked = true;
        RagdollServerNetworking.forceAuthority(player, this.throwVelocity);
    }

    private void scheduleAirCatch(ServerPlayer player, int ticks) {
        this.airborneCatchTarget = player.getUUID();
        this.airborneCatchWindow = Math.max(this.airborneCatchWindow, ticks);
        this.bossAttackLockouts[BossAttack.GRAB.ordinal()] = 0;
    }

    private void syncBossBars(ServerLevel level) {
        int pillarsRemaining = this.bossStage == BossStage.PILLARS ? WorldGenerator.bossPillarsRemaining() : 0;
        this.getEntityData().set(DATA_PILLARS_REMAINING, pillarsRemaining);
        for (ServerPlayer old : List.copyOf(this.healthBossBar.getPlayers())) {
            if (old.isAlive() && !old.isRemoved() && old.level() == level) continue;
            this.healthBossBar.removePlayer(old);
        }
        this.healthBossBar.setVisible(this.bossStage != BossStage.DEFEATED);
        float healthProgress = this.bossStage == BossStage.PILLARS ? (float)pillarsRemaining / (float)Math.max(1, AuthoredCatacombs.enabled() ? 12 : AsterionConfig.INSTANCE.minotaurBossPillarCount) : (this.bossStage == BossStage.COLLAPSE ? 0.0f : this.getHealth() / this.getMaxHealth());
        this.healthBossBar.setProgress(Mth.clamp((float)healthProgress, (float)0.0f, (float)1.0f));
        for (ServerPlayer viewer : level.players()) {
            boolean show;
            boolean bl = show = WorldGenerator.isInsideBossArena(viewer.position()) && viewer.isAlive() && !viewer.isSpectator();
            if (show) {
                if (this.healthBossBar.getPlayers().contains(viewer)) continue;
                this.healthBossBar.addPlayer(viewer);
                continue;
            }
            this.healthBossBar.removePlayer(viewer);
        }
    }

    private void increaseRage(int amount) {
        int previous = this.rage();
        this.setRage(previous + Math.max(0, amount));
        this.rageCalmTicks = 360;
        int current = this.rage();
        if (current > previous && (current == 4 || current == 8 || current == 12)) {
            Level level;
            if (current != 12) {
                this.playSound(SoundEvents.RAVAGER_HURT, 1.5f + (float)current * 0.1f, 0.7f - (float)current * 0.018f);
            }
            if ((level = this.level()) instanceof ServerLevel) {
                ServerLevel level2 = (ServerLevel)level;
                level2.sendParticles((ParticleOptions)ParticleTypes.ANGRY_VILLAGER, this.getX(), this.getY() + (double)this.getBbHeight() * 0.78, this.getZ(), current / 2, 0.65, 0.45, 0.65, 0.02);
            }
        }
    }

    private void setRage(int value) {
        Level level;
        if (this.behaviorPhase() == BehaviorPhase.BOSS && (level = this.level()) instanceof ServerLevel) {
            ServerLevel server = (ServerLevel)level;
            if (this.bossStage == BossStage.EXTREME) {
                value = 12;
            } else if (this.bossStage == BossStage.PILLARS) {
                value = Math.min(value, WorldGenerator.activeBossBraziers(server) * 2);
            }
        }
        this.getEntityData().set(DATA_RAGE, Mth.clamp((int)value, (int)0, (int)12));
        this.updateChaseSpeed();
    }

    private boolean tryMaxRageRoar(ServerPlayer player) {
        if (this.maxRageRoared || this.rage() < 12 || this.bossAttack != BossAttack.NONE || this.weaponSwapTicks() > 0) {
            return false;
        }
        this.maxRageRoared = true;
        this.riposteTicks = 0;
        this.beginBossAttack(player, BossAttack.RAGE_ROAR);
        return true;
    }

    private void tickBrazierRage(ServerLevel level) {
        int ceiling;
        if (this.bossStage == BossStage.DEFEATED || this.phaseTicks % 20 != 0) {
            return;
        }
        this.combatBraziers = MathCompat.clamp((long)WorldGenerator.activeBossBraziers(level), 0, 4);
        long now = level.getGameTime();
        HashSet<BlockPos> present = new HashSet<BlockPos>();
        for (BlockPos pos2 : CatacombArena.braziers(level)) {
            present.add(pos2);
            BlockState state = level.getBlockState(pos2);
            if (!state.is(Asterion.GREEK_BRAZIER) || ((Boolean)state.getValue((Property)BlockStateProperties.LIT)).booleanValue()) {
                this.brazierRelights.remove(pos2);
                continue;
            }
            long relightAt = this.brazierRelights.computeIfAbsent(pos2, ignored -> now + (long)this.random.nextIntBetweenInclusive(600, 900));
            if (now >= relightAt) {
                if (!GreekBrazierBlock.relight(level, pos2)) continue;
                this.brazierRelights.remove(pos2);
                continue;
            }
            if (now < relightAt - 60L) continue;
            level.sendParticles((ParticleOptions)Asterion.DOOR_SMOKE, (double)pos2.getX() + 0.5, (double)pos2.getY() + 1.2, (double)pos2.getZ() + 0.5, 4, 0.4, 0.2, 0.4, 0.02);
        }
        this.brazierRelights.keySet().removeIf(pos -> !present.contains(pos));
        int n = ceiling = this.bossStage == BossStage.EXTREME ? 12 : WorldGenerator.activeBossBraziers(level) * 2;
        if (this.rage() > ceiling || this.bossStage == BossStage.EXTREME) {
            this.setRage(ceiling);
        } else if (this.phaseTicks % 40 == 0 && this.rage() < ceiling) {
            this.setRage(this.rage() + 1);
        }
    }

    private BossAttack choosePillarAttack(ServerPlayer player, double distance) {
        return this.chooseCombatAttack(player, distance);
    }

    private BossAttack chooseExtremeAttack(ServerPlayer player, double distance) {
        return this.chooseCombatAttack(player, distance);
    }

    private BossAttack chooseCombatAttack(ServerPlayer player, double distance) {
        if (distance < 9.0 && (this.thrownSwordId(1) >= 0 || this.thrownSwordId(-1) >= 0)) {
            return BossAttack.SWORD_RECALL;
        }
        if (this.shouldHornRam(player)) {
            return BossAttack.HORN_RAM;
        }
        if (this.shouldPrioritizeGrab(player) && (player.getY() - this.getY() > 1.2 || this.weaponMode() == 0)) {
            return BossAttack.GRAB;
        }
        if (this.axeInWorld() && this.attackReady(BossAttack.RETRIEVE_AXE) && (this.axeAge >= 240 || this.axeAge >= 80 && this.position().distanceToSqr(this.axeLastPosition) <= 144.0)) {
            return BossAttack.RETRIEVE_AXE;
        }
        ArrayList<BossAttack> choices = new ArrayList<BossAttack>();
        if (distance < 6.2) {
            this.addReady(choices, BossAttack.GRAB, BossAttack.PUNCH_SINGLE, BossAttack.PUNCH_COMBO, BossAttack.BACK_KICK);
        }
        if (distance < 8.0) {
            this.addReady(choices, BossAttack.CLEAVE, BossAttack.AXE_CHOP, BossAttack.SWORD_COMBO);
        }
        if (distance < 11.0) {
            this.addReady(choices, BossAttack.SLAM);
        }
        if (distance > 6.0 && distance < 32.0) {
            this.addReady(choices, BossAttack.CHARGE, BossAttack.LEAP, BossAttack.CHAIN_GRAPPLE);
        }
        if (distance > 14.0 && distance < 28.0 && this.hasLineOfSight((Entity)player)) {
            this.addReady(choices, BossAttack.SWORD_THROW);
        }
        if (ArenaRingPath.allowed(this.bossStage == BossStage.EXTREME, WorldGenerator.bossPillarsRemaining()) && WorldGenerator.isInsideBossArena(this.position()) && ArenaRingPath.engagementRadius(player.position().subtract(WorldGenerator.bossArenaCenter()).horizontalDistance())) {
            this.addReady(choices, BossAttack.RING_CHARGE);
        }
        if (distance > 9.0) {
            this.addReady(choices, BossAttack.PAWING, BossAttack.STAMPEDE, BossAttack.RUBBLE_THROW);
        }
        if (distance > 5.0 && distance < 30.0) {
            this.addReady(choices, BossAttack.FIRE_RINGS, BossAttack.GREEK_FIRE_LASER, BossAttack.SMOKE_BELCH);
        }
        if (distance > 10.0 && distance < 35.0 && (this.weaponMode() != 2 || this.weaponUsesRemaining <= 1) && (this.weaponMode() != 1 || this.weaponUsesRemaining <= 3 || distance > 18.0)) {
            this.addReady(choices, BossAttack.AXE_THROW);
        }
        if (this.storedArrows > 0) {
            this.addReady(choices, BossAttack.ARROW_RETURN);
        }
        if (RagdollServerNetworking.isRagdolled(player) && distance < 24.0) {
            this.addReady(choices, BossAttack.RAGDOLL_STOMP);
        }
        if (this.axeInWorld() && this.axeAge > 80 && (distance > 8.0 || this.position().distanceToSqr(this.axeLastPosition) < 144.0)) {
            this.addReady(choices, BossAttack.RETRIEVE_AXE);
        }
        return this.pickTacticalAttack(player, choices, distance);
    }

    private static CombatRange combatRange(double distance) {
        if (distance <= 5.0) {
            return CombatRange.CLOSE;
        }
        if (distance <= 20.0) {
            return CombatRange.MEDIUM;
        }
        return CombatRange.FAR;
    }

    private void addReady(List<BossAttack> choices, BossAttack ... attacks) {
        for (BossAttack attack : attacks) {
            if (!this.attackReady(attack) || choices.contains(attack)) continue;
            choices.add(attack);
        }
    }

    private BossAttack pickTacticalAttack(ServerPlayer player, List<BossAttack> choices, double distance) {
        boolean clearChargeLane = this.hasClearChargeLane((Player)player);
        boolean visible = this.hasLineOfSight((Entity)player);
        choices.removeIf(attack -> !this.attackReady((BossAttack)attack) || attack == BossAttack.CHARGE && !clearChargeLane || attack == BossAttack.HORN_RAM && !this.shouldHornRam(player) || !visible && (attack == BossAttack.CHAIN_GRAPPLE || attack == BossAttack.AXE_THROW || attack == BossAttack.GREEK_FIRE_LASER));
        double height = player.getY() - this.getY();
        Vec3 delta = player.position().subtract(this.position()).multiply(1.0, 0.0, 1.0);
        double facing = delta.lengthSqr() < 0.01 ? 1.0 : delta.normalize().dot(Vec3.directionFromRotation((float)0.0f, (float)this.getYHeadRot()));
        double retreatSpeed = delta.lengthSqr() < 0.01 ? 0.0 : this.trackedPlayerVelocity.dot(delta.normalize());
        BossAttack selected = BossAttack.NONE;
        double totalWeight = 0.0;
        for (BossAttack attack2 : choices) {
            boolean keepWeapon;
            double score;
            if ((score = (switch (attack2) {
                case PUNCH_SINGLE -> 5.6;
                case PUNCH_COMBO -> 5.2;
                case SWORD_COMBO -> {
                    if (distance < 8.0) {
                        yield 9.2;
                    }
                    yield 7.2;
                }
                case GRAB -> {
                    if (height > 1.5) {
                        yield 11.0;
                    }
                    yield 3.0;
                }
                case CLEAVE, SPIN_COMBO -> 6.5;
                case SLAM -> 6.6;
                case AXE_CHOP -> 8.2;
                case HORN_RAM -> 10.0;
                case CHAIN_GRAPPLE -> 3.3;
                case LEAP -> {
                    if (clearChargeLane) {
                        yield 4.3;
                    }
                    yield 6.3;
                }
                case RUBBLE_THROW -> {
                    if (distance > 16.0) {
                        yield 5.0;
                    }
                    yield 3.0;
                }
                case BACK_KICK -> {
                    if (facing < -0.18) {
                        yield 20.0;
                    }
                    yield -8.0;
                }
                case FIRE_RINGS -> 4.0;
                case GREEK_FIRE_LASER -> -1.0;
                case SMOKE_BELCH -> 4.8;
                case AXE_THROW -> {
                    if (this.weaponMode() == 1) {
                        yield 7.0;
                    }
                    yield 4.8;
                }
                case SWORD_THROW -> 1.0;
                case RING_CHARGE -> 3.5;
                case RETRIEVE_AXE -> {
                    if (this.position().distanceToSqr(this.axeLastPosition) < 144.0) {
                        yield 8.0;
                    }
                    yield 2.5;
                }
                case CHARGE -> 6.5;
                case STAMPEDE, PAWING -> 4.5;
                case RAGDOLL_STOMP, ARROW_RETURN -> 8.0;
                default -> -20.0;
            })) < -5.0) continue;
            int family = MinotaurEntity.weaponFamily(attack2);
            if (family >= 0) {
                score += (double)Math.min(6, this.weaponFamilySinceUse[family]) * 0.75;
                if (this.weaponFamilySinceUse[family] >= 5) {
                    score += 3.5;
                }
            }
            boolean bl = keepWeapon = this.weaponMode() != 0 && MinotaurEntity.attackWeapon(attack2) == this.weaponMode() && attack2 != BossAttack.AXE_THROW;
            if (keepWeapon) {
                score += this.weaponUsesRemaining > 0 ? 2.25 : 1.0;
            }
            if (this.weaponUsesRemaining > 0 && family >= 0 && !keepWeapon) {
                score -= 0.65;
            }
            if (attack2 == this.lastBossAttack) {
                score -= 2.0;
            } else if (attack2 == this.attackBeforeLast) {
                score -= 0.65;
            }
            if (attack2 != BossAttack.AXE_THROW && attack2 != BossAttack.SWORD_THROW && attack2 != BossAttack.RETRIEVE_AXE) {
                score += (double)Math.min(12, this.attacksSinceUse[attack2.ordinal()]) * 0.18;
            }
            if (height > 1.5 && attack2 == BossAttack.LEAP) {
                score += 2.0;
            }
            if (retreatSpeed > 0.075 && (attack2 == BossAttack.CHARGE || attack2 == BossAttack.LEAP || attack2 == BossAttack.CHAIN_GRAPPLE || attack2 == BossAttack.AXE_THROW)) {
                score += 2.4;
            }
            if (retreatSpeed < -0.075 && distance < 8.0 && (attack2 == BossAttack.CLEAVE || attack2 == BossAttack.AXE_CHOP || attack2 == BossAttack.PUNCH_COMBO)) {
                score += 1.8;
            }
            double weight = Math.exp(MathCompat.clamp(score / 2.0, -6.0, 8.0));
            totalWeight += weight;
            if (!(this.random.nextDouble() * totalWeight < weight)) continue;
            selected = attack2;
        }
        return selected;
    }

    private boolean validBossTarget(ServerLevel level, ServerPlayer candidate) {
        return candidate.isAlive() && !candidate.isCreative() && !candidate.isSpectator() && !ArenaDeathRecovery.isRecovering(candidate) && WorldGenerator.isInsideBossArena(candidate.position()) && (!BossArenaEncounter.isSealed(level) || BossArenaEncounter.isActiveFighter(candidate));
    }

    private double bossTargetScore(ServerPlayer candidate) {
        double distance = this.distanceTo((Entity)candidate);
        double score = this.combatThreat.getOrDefault(candidate.getUUID(), 0.0) + 14.0 / (1.0 + distance);
        if (this.hasLineOfSight((Entity)candidate)) {
            score += 3.0;
        }
        if (RagdollServerNetworking.isRagdolled(candidate)) {
            score -= 2.0;
        }
        if (candidate.getHealth() <= candidate.getMaxHealth() * 0.3f) {
            score += 1.25;
        }
        return score;
    }

    private static boolean enabledAttack(BossAttack attack) {
        return attack != BossAttack.NONE && attack != BossAttack.RED_LIGHTNING_CHARGE && attack != BossAttack.WALL_SHOVE && attack != BossAttack.ARENA_SWEEP && attack != BossAttack.SPIN_COMBO;
    }

    private static int attackWeapon(BossAttack attack) {
        return MinotaurEntity.requiresAxe(attack) ? 1 : (attack == BossAttack.SWORD_COMBO || attack == BossAttack.SPIN_COMBO || attack == BossAttack.SWORD_THROW || attack == BossAttack.SWORD_RECALL || attack == BossAttack.SWORD_SWEEP ? 2 : 0);
    }

    private static int weaponFamily(BossAttack attack) {
        if (MinotaurEntity.requiresAxe(attack) || attack == BossAttack.AXE_THROW) {
            return 1;
        }
        if (attack == BossAttack.SWORD_COMBO || attack == BossAttack.SWORD_THROW) {
            return 2;
        }
        return attack == BossAttack.PUNCH_SINGLE || attack == BossAttack.PUNCH_COMBO || attack == BossAttack.GRAB || attack == BossAttack.BACK_KICK ? 0 : -1;
    }

    public int pendingWeaponMode() {
        return MinotaurEntity.attackWeapon(this.bossAttackState());
    }

    private int nearbyBossPlayers(double radius) {
        Level level = this.level();
        if (!(level instanceof ServerLevel)) {
            return 0;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        return serverLevel.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(radius), player -> player.isAlive() && !player.isCreative() && !player.isSpectator()).size();
    }

    private boolean hasClearChargeLane(Player player) {
        return this.hasClearChargeLane(player, false);
    }

    private boolean hasClearChargeLane(Player player, boolean pursuingThrow) {
        ServerLevel serverLevel;
        Level level;
        if (!this.hasLineOfSight((Entity)player) || !pursuingThrow && Math.abs(player.getY() - this.getY()) > 1.75) {
            return false;
        }
        Vec3 delta = player.position().subtract(this.position());
        Vec3 horizontal = new Vec3(delta.x, 0.0, delta.z);
        double distance = horizontal.length();
        if (distance < 5.0) {
            return false;
        }
        Vec3 direction = horizontal.scale(1.0 / distance);
        AABB body = this.getBoundingBox().deflate(0.16, 0.1, 0.16).move(0.0, 0.08, 0.0);
        double laneLength = Math.max(0.0, distance - (double)(this.getBbWidth() + player.getBbWidth()) * 0.5 - 0.25);
        AABB sweptLane = body.expandTowards(direction.scale(laneLength)).inflate(0.1, 0.0, 0.1);
        return !this.level().getBlockCollisions((Entity)this, sweptLane).iterator().hasNext() || (level = this.level()) instanceof ServerLevel && WorldGenerator.isBreakableBossPath(serverLevel = (ServerLevel)level, sweptLane);
    }

    private boolean attackReady(BossAttack attack) {
        return MinotaurEntity.enabledAttack(attack) && (!MinotaurEntity.usesGreekFire(attack) || this.greekFirePowered()) && this.bossAttackLockouts[attack.ordinal()] <= 0 && (!MinotaurEntity.requiresAxe(attack) || !this.axeInWorld()) && (attack != BossAttack.SWORD_COMBO && attack != BossAttack.SWORD_THROW || this.thrownSwordId(1) < 0 && this.thrownSwordId(-1) < 0);
    }

    private static boolean usesGreekFire(BossAttack attack) {
        return attack == BossAttack.FIRE_RINGS || attack == BossAttack.GREEK_FIRE_LASER || attack == BossAttack.SMOKE_BELCH;
    }

    boolean greekFirePowered() {
        ServerLevel server;
        Level level = this.level();
        return level instanceof ServerLevel && WorldGenerator.activeBossBraziers(server = (ServerLevel)level) > 0;
    }

    private void recordCloseDamage(DamageSource source, float damage) {
        ServerPlayer player;
        Entity entity;
        if (damage <= 0.0f || !((entity = source.getEntity()) instanceof ServerPlayer) || this.distanceTo((Entity)(player = (ServerPlayer)entity)) > 6.0f) {
            return;
        }
        if (this.closeBurstTicks <= 0) {
            this.closeBurstDamage = 0.0f;
            this.closeBurstTicks = 40;
        }
        this.closeBurstDamage += damage;
    }

    private boolean shouldHornRam(ServerPlayer target) {
        if (!this.attackReady(BossAttack.HORN_RAM) || this.distanceTo((Entity)target) > 6.0f || !this.hasLineOfSight((Entity)target)) {
            return false;
        }
        if (this.closeBurstTicks > 0 && this.closeBurstDamage >= 12.0f) {
            return true;
        }
        List players = this.level().getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(6.0), player -> player.isAlive() && !player.isSpectator() && !player.isCreative() && this.distanceTo((Entity)player) <= 6.0f && this.hasLineOfSight((Entity)player));
        for (int i = 0; i < players.size(); ++i) {
            for (int j = i + 1; j < players.size(); ++j) {
                Vec3 b;
                Vec3 a = ((ServerPlayer)players.get(i)).position().subtract(this.position()).multiply(1.0, 0.0, 1.0).normalize();
                if (!(a.dot(b = ((ServerPlayer)players.get(j)).position().subtract(this.position()).multiply(1.0, 0.0, 1.0).normalize()) <= 0.0)) continue;
                return true;
            }
        }
        return false;
    }

    private static boolean requiresAxe(BossAttack attack) {
        return attack == BossAttack.CLEAVE || attack == BossAttack.SLAM || attack == BossAttack.AXE_THROW || attack == BossAttack.AXE_CHOP;
    }

    private static int sheathTicks(int mode) {
        return mode == 2 ? 24 : (mode == 1 ? 20 : 0);
    }

    public int weaponSheathTicks() {
        return MinotaurEntity.sheathTicks((Integer)this.getEntityData().get(DATA_WEAPON_FROM));
    }

    public int weaponDrawTicks() {
        return this.pendingWeaponMode() == 2 ? 34 : (this.pendingWeaponMode() == 1 ? 24 : 0);
    }

    public int weaponTransitionMode() {
        return this.weaponSwapTicks() <= this.weaponSheathTicks() ? ((Integer)this.getEntityData().get(DATA_WEAPON_FROM)).intValue() : this.pendingWeaponMode();
    }

    public boolean isSheathingWeapon() {
        return this.weaponSwapTicks() > 0 && this.weaponSwapTicks() <= this.weaponSheathTicks();
    }

    public int renderedWeaponMode() {
        if (this.weaponSwapTicks() == 0) {
            return this.weaponMode();
        }
        if (this.isSheathingWeapon()) {
            double progress = (double)this.weaponSwapTicks() / (double)this.weaponSheathTicks();
            return progress < (this.weaponTransitionMode() == 2 ? 0.68 : 0.5) ? this.weaponTransitionMode() : 0;
        }
        double tick = this.weaponSwapTicks() - this.weaponSheathTicks();
        double seconds = (this.pendingWeaponMode() == 2 ? MinotaurAnimationTiming.DRAW_SWORD : MinotaurAnimationTiming.DRAW_AXE).seconds(tick);
        return seconds >= 0.5 ? this.pendingWeaponMode() : 0;
    }

    private boolean prepareWeapon(BossAttack attack) {
        if (attack == BossAttack.AXE_THROW && this.axeInWorld() && this.bossAttackTicks >= 15) {
            return true;
        }
        int wanted = MinotaurEntity.attackWeapon(attack);
        if (this.weaponMode() == wanted && this.weaponSwapTicks() == 0) {
            return true;
        }
        this.getNavigation().stop();
        this.setDeltaMovement(this.getDeltaMovement().multiply(0.2, 1.0, 0.2));
        if (this.weaponSwapTicks() == 0) {
            this.getEntityData().set(DATA_WEAPON_FROM, this.weaponMode());
        }
        int ticks = this.weaponSwapTicks() + 1;
        this.getEntityData().set(DATA_WEAPON_SWAP, ticks);
        if (ticks == this.weaponSheathTicks() && this.weaponSheathTicks() > 0) {
            this.getEntityData().set(DATA_WEAPON, 0);
            if ((Integer)this.getEntityData().get(DATA_WEAPON_FROM) == 2) {
                this.playSound(Asterion.MINOTAUR_SWORD_SHEATHE, 1.4f, 1.0f);
            } else {
                this.playSound(SoundEvents.ARMOR_EQUIP_IRON, 1.4f, 0.65f);
            }
        }
        if (wanted == 1 && ticks == this.weaponSheathTicks() + 1) {
            this.playSound(Asterion.MINOTAUR_AXE_DRAW, 1.0f, 1.0f);
        }
        if (wanted != 1 && ticks == this.weaponSheathTicks() + Math.max(1, this.weaponDrawTicks() / 2)) {
            this.playSound(SoundEvents.ARMOR_EQUIP_IRON, 1.5f, 0.55f);
        }
        if (ticks >= this.weaponSheathTicks() + this.weaponDrawTicks()) {
            this.getEntityData().set(DATA_WEAPON, wanted);
            this.weaponUsesRemaining = wanted == 0 ? 0 : 2 + this.random.nextInt(2);
            this.getEntityData().set(DATA_WEAPON_SWAP, 0);
        }
        return false;
    }

    public int thrownSwordId(int side) {
        return (Integer)this.getEntityData().get(side > 0 ? DATA_SWORD_R : DATA_SWORD_L);
    }

    public void catchChainedWeapon(MinotaurAxeEntity weapon) {
        if (weapon.isSword()) {
            this.getEntityData().set(weapon.chainSide() > 0 ? DATA_SWORD_R : DATA_SWORD_L, -1);
        } else {
            this.thrownAxe = null;
            this.getEntityData().set(DATA_AXE_OUT, false);
            this.axeAge = 0;
            if (this.bossAttack == BossAttack.RETRIEVE_AXE) {
                this.getEntityData().set(DATA_WEAPON, 1);
                this.weaponUsesRemaining = 3;
                this.playSound(SoundEvents.ITEM_PICKUP, 1.5f, 0.6f);
                this.finishBossAttack(24);
            }
        }
    }

    private void trackChainedSwords(ServerLevel level) {
        for (int side : new int[]{1, -1}) {
            MinotaurAxeEntity weapon;
            Entity found;
            int id = this.thrownSwordId(side);
            Entity entity = found = id < 0 ? null : level.getEntity(id);
            if (found instanceof MinotaurAxeEntity && (weapon = (MinotaurAxeEntity)found).throwerId() == this.getId()) continue;
            this.getEntityData().set(side > 0 ? DATA_SWORD_R : DATA_SWORD_L, -1);
            for (MinotaurAxeEntity candidate : level.getEntitiesOfClass(MinotaurAxeEntity.class, this.getBoundingBox().inflate(36.0), w -> w.isSword() && w.chainSide() == side && w.throwerId() == this.getId())) {
                this.getEntityData().set(side > 0 ? DATA_SWORD_R : DATA_SWORD_L, candidate.getId());
            }
        }
    }

    private void throwSword(ServerLevel level, ServerPlayer target, int side) {
        if (this.thrownSwordId(side) >= 0) {
            return;
        }
        Vec3 forward = Vec3.directionFromRotation((float)0.0f, (float)this.yBodyRot);
        Vec3 right = new Vec3(-forward.z, 0.0, forward.x);
        Vec3 origin = this.position().add(right.scale((double)this.getBbWidth() * 0.85 * (double)side)).add(forward.scale(1.1)).add(0.0, (double)this.getBbHeight() * 0.95, 0.0);
        MinotaurAxeEntity sword = new MinotaurAxeEntity(Asterion.MINOTAUR_AXE, (Level)level);
        sword.tether(this, side, true);
        double flight = MathCompat.clamp(origin.distanceTo(target.position()) / 1.65, 8.0, 24.0);
        Vec3 lead = target.getDeltaMovement().multiply(1.0, 0.0, 1.0).scale(Math.min(6.0, flight * 0.35));
        if (lead.lengthSqr() > 4.0) {
            lead = lead.normalize().scale(2.0);
        }
        sword.launchAimed(origin, target.position().add(0.0, (double)target.getBbHeight() * 0.55, 0.0).add(lead), this.yBodyRot, flight);
        if (level.addFreshEntity((Entity)sword)) {
            this.getEntityData().set(side > 0 ? DATA_SWORD_R : DATA_SWORD_L, sword.getId());
        }
        this.playSound(Asterion.MINOTAUR_AXE_THROW, 0.8f, 1.15f);
    }

    private void throwAxe(ServerLevel level, ServerPlayer target) {
        if (this.axeInWorld()) {
            return;
        }
        Vec3 forward = Vec3.directionFromRotation((float)0.0f, (float)this.yBodyRot);
        Vec3 right = new Vec3(-forward.z, 0.0, forward.x);
        Vec3 origin = this.position().add(right.scale((double)this.getBbWidth() * 0.85)).add(forward.scale(1.1)).add(0.0, (double)this.getBbHeight() * 0.95, 0.0);
        MinotaurAxeEntity axe = new MinotaurAxeEntity(Asterion.MINOTAUR_AXE, (Level)level);
        axe.setThrower(this);
        double flightTicks = MathCompat.clamp(origin.distanceTo(target.position()) / 1.65, 8.0, 24.0);
        Vec3 lead = target.getDeltaMovement().multiply(1.0, 0.0, 1.0).scale(Math.min(6.0, flightTicks * 0.35));
        if (lead.lengthSqr() > 4.0) {
            lead = lead.normalize().scale(2.0);
        }
        Vec3 aim = target.position().add(0.0, 3.15 * (double)axe.modelScale(), 0.0).add(lead);
        axe.launchAimed(origin, aim, this.yBodyRot, flightTicks);
        if (!level.addFreshEntity((Entity)axe)) {
            return;
        }
        this.thrownAxe = axe.getUUID();
        this.axeLastPosition = origin;
        this.axeAge = 0;
        this.axePickupGoal = null;
        this.axePickupStall = 0;
        this.axePickupBest = Double.MAX_VALUE;
        this.getEntityData().set(DATA_AXE_OUT, true);
        this.getEntityData().set(DATA_WEAPON, 0);
        this.playSound(Asterion.MINOTAUR_AXE_THROW, 1.0f, 1.0f);
    }

    public static ItemStack weaponAxeStack() {
        ItemStack stack = new ItemStack((ItemLike)Items.IRON_AXE);
        return stack;
    }

    public void remove(Entity.RemovalReason reason) {
        ServerLevel server;
        Entity axe;
        Level level;
        this.releaseControlledPlayers();
        if (this.isDefeatedBoss() && this.removedParts() != 63 && (reason == Entity.RemovalReason.KILLED || reason == Entity.RemovalReason.DISCARDED)) {
            return;
        }
        this.healthBossBar.removeAllPlayers();
        if (!this.isDefeatedBoss() && (reason == Entity.RemovalReason.KILLED || reason == Entity.RemovalReason.DISCARDED) && this.thrownAxe != null && (level = this.level()) instanceof ServerLevel && (axe = (server = (ServerLevel)level).getEntity(this.thrownAxe)) != null) {
            axe.discard();
        }
        super.remove(reason);
    }

    public void die(DamageSource source) {
        this.releaseControlledPlayers();
        super.die(source);
    }

    private void releaseControlledPlayers() {
        Entity held;
        Level level = this.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel server = (ServerLevel)level;
        HashSet<UUID> released = new HashSet<UUID>();
        if (this.grabbedPlayer != null) {
            released.add(this.grabbedPlayer);
        }
        if (this.thrownPlayer != null) {
            released.add(this.thrownPlayer);
        }
        if (this.wallPinTicks > 0 && this.wallComboTarget != null) {
            released.add(this.wallComboTarget);
        }
        if ((held = server.getEntity(((Integer)this.getEntityData().get(DATA_HELD_PLAYER)).intValue())) instanceof ServerPlayer) {
            ServerPlayer player = (ServerPlayer)held;
            released.add(player.getUUID());
        }
        this.wallComboTarget = null;
        this.chainGrappleTarget = null;
        this.thrownPlayer = null;
        this.grabbedPlayer = null;
        this.throwPursuitPending = false;
        this.hornKnockback = false;
        this.grapplePull = false;
        this.wallComboWindow = 0;
        this.throwFlightTicks = 0;
        this.wallPinTicks = 0;
        this.throwWallImpact = null;
        this.wallPinPoint = null;
        this.throwVelocity = Vec3.ZERO;
        this.getEntityData().set(DATA_HELD_PLAYER, -1);
        this.getEntityData().set(DATA_GRAB_TARGET_ID, -1);
        this.clearLockedReach();
        for (UUID id : released) {
            ServerPlayer player = server.getServer().getPlayerList().getPlayer(id);
            if (player == null || player.level() != server) continue;
            RagdollServerNetworking.finishRagdoll(player);
            player.setDeltaMovement(Vec3.ZERO);
            player.resetFallDistance();
            RagdollServerNetworking.suppressThrowFallDamage(player, 100);
            RagdollServerNetworking.forceAuthority(player, Vec3.ZERO);
        }
    }

    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.healthBossBar.removePlayer(player);
    }

    private void tickWorldAxe(ServerLevel level) {
        if (this.thrownAxe == null) {
            return;
        }
        ++this.axeAge;
        Entity axe = level.getEntity(this.thrownAxe);
        if (axe == null || axe.isRemoved()) {
            return;
        }
        if (axe instanceof ItemEntity) {
            MinotaurAxeEntity physical = new MinotaurAxeEntity(Asterion.MINOTAUR_AXE, (Level)level);
            physical.setThrower(this);
            physical.launch(axe.position().add(0.0, 1.5, 0.0), axe.getDeltaMovement(), this.yBodyRot);
            if (level.addFreshEntity((Entity)physical)) {
                axe.discard();
                axe = physical;
                this.thrownAxe = physical.getUUID();
                this.axeLastPosition = physical.position();
            }
        }
        this.axeLastPosition = axe.position();
    }

    private void retrieveAxe(ServerLevel level) {
        Vec3 destination;
        if (!this.axeInWorld()) {
            this.finishBossAttack(20);
            return;
        }
        Entity axe = this.thrownAxe == null ? null : level.getEntity(this.thrownAxe);
        Vec3 vec3 = destination = axe == null ? this.axeLastPosition : axe.position();
        if (axe != null && axe.getBoundingBox().inflate(2.0).intersects(this.getBoundingBox()) && this.hasLineOfSight(axe)) {
            this.getNavigation().stop();
            this.axePickupGoal = null;
            this.axePickupStall = 0;
            this.axePickupBest = Double.MAX_VALUE;
            axe.discard();
            this.thrownAxe = null;
            this.getEntityData().set(DATA_AXE_OUT, false);
            this.getEntityData().set(DATA_WEAPON, 1);
            this.weaponUsesRemaining = 3;
            this.playSound(SoundEvents.ITEM_PICKUP, 1.5f, 0.6f);
            this.finishBossAttack(24);
            return;
        }
        this.getLookControl().setLookAt(destination.x, destination.y, destination.z, 20.0f, 15.0f);
        double remaining = this.position().distanceToSqr(destination);
        if (remaining < this.axePickupBest - 0.25) {
            this.axePickupBest = remaining;
            this.axePickupStall = 0;
        } else {
            ++this.axePickupStall;
        }
        if (this.bossAttackTicks == 1 || this.bossAttackTicks % 24 == 1 || this.axePickupStall == 36) {
            Path bestPath = null;
            double bestCost = Double.MAX_VALUE;
            for (int ring = 0; ring < 2; ++ring) {
                for (int side = 0; side < 8; ++side) {
                    double cost;
                    Path path;
                    double angle = (double)side * Math.PI / 4.0;
                    Vec3 point = destination.add(Math.cos(angle) * (2.5 + (double)(ring * 2)), 0.0, Math.sin(angle) * (2.5 + (double)(ring * 2)));
                    BlockPos ground = BlockPos.containing((double)point.x, (double)Math.min(this.getY() + 3.0, destination.y), (double)point.z);
                    for (int down = 0; down < 9 && level.getBlockState(ground.below()).getCollisionShape((BlockGetter)level, ground.below()).isEmpty(); ++down) {
                        ground = ground.below();
                    }
                    Vec3 candidate = Vec3.atBottomCenterOf((Vec3i)ground);
                    if (!level.noCollision((Entity)this, this.getBoundingBox().move(candidate.subtract(this.position()))) || (path = this.getNavigation().createPath(ground, 0)) == null || !path.canReach() || !((cost = (double)path.getNodeCount() + candidate.distanceToSqr(destination) * 0.25) < bestCost)) continue;
                    bestCost = cost;
                    bestPath = path;
                    this.axePickupGoal = candidate;
                }
            }
            if (bestPath != null) {
                this.getNavigation().moveTo(bestPath, 1.2);
            } else {
                this.getNavigation().stop();
            }
        }
        if (this.axePickupStall > 65 || this.bossAttackTicks > 180) {
            this.getNavigation().stop();
            this.axePickupGoal = null;
            this.axePickupStall = 0;
            this.axePickupBest = Double.MAX_VALUE;
            this.axeAge = -100;
            this.finishBossAttack(18);
        }
    }

    public void addAdditionalSaveData(CompoundTag output) {
        super.addAdditionalSaveData(output);
        output.putInt("asterion_behavior_phase", this.behaviorPhase().ordinal());
        output.putInt("asterion_behavior_ticks", this.phaseTicks);
        output.putInt("asterion_boss_stage", this.bossStage.ordinal());
        output.putInt("asterion_collapse_ticks", this.collapseTicks);
        output.putInt("asterion_boss_animation_ticks", this.bossAttackAnimationTicks());
        output.putInt("asterion_rage", this.rage());
        if (this.thrownAxe != null) {
            output.putString("minotaur_axe_uuid", this.thrownAxe.toString());
        }
        output.putBoolean("death_weapons_dropped", this.deathWeaponsDropped);
        output.putBoolean("hide_harvested", this.hideHarvested);
        output.putInt("removed_parts", this.removedParts());
        output.putLong("next_dismember_tick", this.nextDismemberTick);
        output.putDouble("minotaur_axe_x", this.axeLastPosition.x);
        output.putDouble("minotaur_axe_y", this.axeLastPosition.y);
        output.putDouble("minotaur_axe_z", this.axeLastPosition.z);
    }

    public void readAdditionalSaveData(CompoundTag input) {
        super.readAdditionalSaveData(input);
        BehaviorPhase restoredPhase = BehaviorPhase.values()[Mth.clamp((int)NbtCompat.getInt(input, "asterion_behavior_phase", BehaviorPhase.DORMANT.ordinal()), (int)0, (int)(BehaviorPhase.values().length - 1))];
        this.bossStage = BossStage.values()[Mth.clamp((int)NbtCompat.getInt(input, "asterion_boss_stage", BossStage.PILLARS.ordinal()), (int)0, (int)(BossStage.values().length - 1))];
        this.getEntityData().set(DATA_PHASE, restoredPhase.ordinal());
        this.getEntityData().set(DATA_BOSS_STAGE, this.bossStage.ordinal());
        this.getEntityData().set(DATA_BOSS_ATTACK_TICKS, Math.max(0, NbtCompat.getInt(input, "asterion_boss_animation_ticks", 0)));
        this.getEntityData().set(DATA_RAGE, Mth.clamp((int)NbtCompat.getInt(input, "asterion_rage", 0), (int)0, (int)12));
        this.phaseTicks = Math.max(0, NbtCompat.getInt(input, "asterion_behavior_ticks", 0));
        this.collapseTicks = Math.max(0, NbtCompat.getInt(input, "asterion_collapse_ticks", 0));
        String id = NbtCompat.getString(input, "minotaur_axe_uuid", "");
        this.deathWeaponsDropped = NbtCompat.getBoolean(input, "death_weapons_dropped", false);
        this.hideHarvested = NbtCompat.getBoolean(input, "hide_harvested", false);
        this.getEntityData().set(DATA_HARVESTED, this.hideHarvested);
        this.getEntityData().set(DATA_REMOVED_PARTS, (NbtCompat.getInt(input, "removed_parts", 0) & 0x3F));
        this.nextDismemberTick = NbtCompat.getLong(input, "next_dismember_tick", 0L);
        try {
            this.thrownAxe = id.isEmpty() ? null : UUID.fromString(id);
        }
        catch (IllegalArgumentException ignored) {
            this.thrownAxe = null;
        }
        this.getEntityData().set(DATA_AXE_OUT, this.thrownAxe != null);
        this.axeLastPosition = new Vec3(NbtCompat.getDouble(input, "minotaur_axe_x", this.getX()), NbtCompat.getDouble(input, "minotaur_axe_y", this.getY()), NbtCompat.getDouble(input, "minotaur_axe_z", this.getZ()));
        if (this.bossStage == BossStage.DEFEATED) {
            this.setInvulnerable(true);
        }
    }

    private void beginBossAttack(ServerPlayer player, BossAttack attack) {
        ServerLevel level;
        int family;
        this.chargeHits.clear();
        if (!MinotaurEntity.enabledAttack(attack) || MinotaurEntity.usesGreekFire(attack) && !this.greekFirePowered()) {
            return;
        }
        if (!player.getUUID().equals(this.eclipseTarget)) {
            this.eclipseTarget = player.getUUID();
            this.targetFocusUntil = this.tickCount + 140;
            this.trackedPlayerVelocity = Vec3.ZERO;
        }
        this.setTarget((LivingEntity)player);
        this.weaponAdvanceTicks = 0;
        this.getEntityData().set(DATA_WEAPON_SWAP, 0);
        for (int i = 0; i < this.attacksSinceUse.length; ++i) {
            this.attacksSinceUse[i] = Math.min(30, this.attacksSinceUse[i] + 1);
        }
        this.attacksSinceUse[attack.ordinal()] = 0;
        if (attack == BossAttack.HORN_RAM) {
            this.closeBurstDamage = 0.0f;
            this.closeBurstTicks = 0;
            this.wallComboTarget = null;
            this.wallComboWindow = 0;
            this.throwPursuitPending = false;
            this.airborneCatchTarget = null;
            this.airborneCatchWindow = 0;
        }
        if (MinotaurEntity.requiresAxe(attack) && this.axeInWorld()) {
            attack = BossAttack.RETRIEVE_AXE;
        }
        if ((family = MinotaurEntity.weaponFamily(attack)) >= 0) {
            for (int i = 0; i < this.weaponFamilySinceUse.length; ++i) {
                this.weaponFamilySinceUse[i] = Math.min(12, this.weaponFamilySinceUse[i] + 1);
            }
            this.weaponFamilySinceUse[family] = 0;
        }
        this.attackBeforeLast = this.lastBossAttack;
        this.lastBossAttack = attack;
        this.setBossAttack(attack);
        this.bossAttackTicks = 0;
        if (attack == BossAttack.AXE_CHOP) {
            Vec3 aim = player.position().subtract(this.position()).multiply(1.0, 0.0, 1.0);
            this.bossChargeDirection = aim.lengthSqr() > 0.01 ? aim.normalize() : Vec3.directionFromRotation((float)0.0f, (float)this.getYRot());
        }
        this.getEntityData().set(DATA_BOSS_ATTACK_TICKS, 0);
        this.getNavigation().stop();
        if (attack == BossAttack.SWORD_SWEEP) {
            Vec3 aim = player.position().subtract(this.position()).multiply(1.0, 0.0, 1.0);
            this.swordSweepAim = Math.atan2(aim.z, aim.x);
            this.swordSweepRadius = MathCompat.clamp(aim.length() + 1.0, 7.0, 18.0);
        }
        if (attack == BossAttack.RING_CHARGE) {
            Vec3 radial = this.position().subtract(WorldGenerator.bossArenaCenter());
            this.ringStartAngle = Math.atan2(radial.z, radial.x);
            this.ringProgress = 0.0;
            this.ringRunTick = 0;
            this.ringNext = null;
            this.ringEntry = this.arenaRingPoint(this.ringStartAngle);
            this.chargeHits.clear();
            this.playSound(Asterion.MINOTAUR_CHARGE_WARNING, 3.5f, 0.8f);
            Level level2 = this.level();
            if (level2 instanceof ServerLevel) {
                ServerLevel server = (ServerLevel)level2;
                this.telegraphArenaRing(server);
            }
        }
        switch (attack) {
            case GRAB: {
                this.bossAttackLockouts[attack.ordinal()] = 240;
                break;
            }
            case RAGDOLL_STOMP: {
                this.bossAttackLockouts[attack.ordinal()] = 210;
                break;
            }
            case ARROW_RETURN: {
                this.bossAttackLockouts[attack.ordinal()] = 180;
                break;
            }
            case GREEK_FIRE_LASER: {
                this.bossAttackLockouts[attack.ordinal()] = 900;
                break;
            }
            case SMOKE_BELCH: {
                this.bossAttackLockouts[attack.ordinal()] = 360;
                break;
            }
            case HORN_RAM: 
            case FIRE_RINGS: 
            case STAMPEDE: 
            case ARENA_SWEEP: 
            case RED_LIGHTNING_CHARGE: {
                this.bossAttackLockouts[attack.ordinal()] = 190;
                break;
            }
            case CHAIN_GRAPPLE: 
            case LEAP: 
            case RUBBLE_THROW: 
            case WALL_SHOVE: {
                this.bossAttackLockouts[attack.ordinal()] = 145;
                break;
            }
            case SWORD_COMBO: 
            case SPIN_COMBO: {
                this.bossAttackLockouts[attack.ordinal()] = 80;
                break;
            }
            case PUNCH_COMBO: {
                this.bossAttackLockouts[attack.ordinal()] = 105;
                break;
            }
            case AXE_THROW: {
                this.bossAttackLockouts[attack.ordinal()] = 420;
                break;
            }
            case SWORD_THROW: {
                this.bossAttackLockouts[attack.ordinal()] = 600;
                break;
            }
            case RING_CHARGE: {
                this.bossAttackLockouts[attack.ordinal()] = 600;
                break;
            }
            case RETRIEVE_AXE: {
                this.bossAttackLockouts[attack.ordinal()] = 200;
                break;
            }
            case SLAM: 
            case CHARGE: {
                this.bossAttackLockouts[attack.ordinal()] = 95;
                break;
            }
            default: {
                this.bossAttackLockouts[attack.ordinal()] = 72;
            }
        }
        if (attack == BossAttack.GRAB && this.bossPartySize > 1) {
            int n = attack.ordinal();
            this.bossAttackLockouts[n] = this.bossAttackLockouts[n] - Math.min(70, (this.bossPartySize - 1) * 18);
        }
        this.bossAttackLockouts[attack.ordinal()] = Math.max(20, (int)Math.ceil((double)this.bossAttackLockouts[attack.ordinal()] * this.rageCooldownMultiplier()));
        if (attack == BossAttack.WALL_SHOVE) {
            this.wallComboTarget = player.getUUID();
            this.wallShoveHit = false;
        }
        if (attack == BossAttack.CHARGE || attack == BossAttack.RED_LIGHTNING_CHARGE || attack == BossAttack.STAMPEDE || attack == BossAttack.PAWING || attack == BossAttack.HORN_RAM) {
            ServerLevel level3;
            Vec3 delta = player.position().subtract(this.position());
            Vec3 lead = delta.add(player.getDeltaMovement().multiply(7.0, 0.0, 7.0));
            this.bossChargeDirection = new Vec3(lead.x, 0.0, lead.z).normalize();
            if (attack == BossAttack.CHARGE) {
                this.getEntityData().set(DATA_CHARGE_WINDUP, (30 + this.random.nextInt(13)));
            }
            this.bossChargeTargetsPillar = false;
            Level level4 = this.level();
            if (level4 instanceof ServerLevel) {
                level3 = (ServerLevel)level4;
                this.sendBossTelegraph(level3, this.position(), this.bossChargeDirection, attack == BossAttack.STAMPEDE || attack == BossAttack.HORN_RAM ? 34.0f : 27.0f, attack == BossAttack.CHARGE ? (Integer)this.getEntityData().get(DATA_CHARGE_WINDUP) : (attack == BossAttack.RED_LIGHTNING_CHARGE ? 32 : (attack == BossAttack.STAMPEDE || attack == BossAttack.HORN_RAM ? 30 : 20)), 2);
            }
            if (attack == BossAttack.RED_LIGHTNING_CHARGE && (level4 = this.level()) instanceof ServerLevel) {
                level3 = (ServerLevel)level4;
                this.lightningStrikeTarget = this.combatPoint(player.position().add(this.trackedPlayerVelocity.scale(11.0)));
                this.lightningStrikeResolved = false;
                DeadSunStrikePayload strike = new DeadSunStrikePayload(BlockPos.containing((Position)this.lightningStrikeTarget), 30, 3.25f, this.random.nextLong());
                for (ServerPlayer viewer : level3.players()) {
                    if (!ServerPlayNetworking.canSend(viewer, DeadSunStrikePayload.TYPE)) continue;
                    ServerPlayNetworking.send(viewer, strike);
                }
                this.playSound(SoundEvents.LIGHTNING_BOLT_THUNDER, 3.8f, 0.48f);
            } else {
                this.playSound(Asterion.MINOTAUR_CHARGE_WARNING, attack == BossAttack.PAWING ? 3.2f : 2.8f, 1.0f);
            }
        } else if (attack == BossAttack.LEAP) {
            Vec3 landing = player.position().add(player.getDeltaMovement().multiply(4.0, 0.0, 4.0));
            this.bossLeapTarget = this.behaviorPhase() == BehaviorPhase.BOSS ? this.combatPoint(landing) : landing;
            this.leapPlan = null;
            this.getEntityData().set(DATA_LEAP_LANDING, -1);
            this.leapFlightTick = 0;
            this.bossWasAirborne = false;
            this.leapImpactTick = -1;
            this.leapImpactOrigin = Vec3.ZERO;
            this.leapShockwaveHits.clear();
            Level level5 = this.level();
            if (level5 instanceof ServerLevel) {
                level = (ServerLevel)level5;
                this.sendBossTelegraph((ServerLevel)level, this.bossLeapTarget, Vec3.ZERO, 7.5f, 26, 1);
            }
            this.playRoar(2.7f, 1.08f, 0.62f);
        } else if (attack == BossAttack.SLAM) {
            this.bossWasAirborne = false;
            if (this.level() instanceof ServerLevel) {
                level = (ServerLevel)this.level();
                this.sendBossTelegraph(level, this.position(), Vec3.ZERO, 8.0f, 24, 1);
            }
            this.playSound(SoundEvents.WARDEN_SONIC_CHARGE, 2.3f, 0.55f);
        } else if (attack == BossAttack.GRAB) {
            this.grabbedPlayer = null;
            this.clearLockedReach();
            this.grabThrowStyle = GrabThrowStyle.ARENA;
            this.getEntityData().set(DATA_GRAB_TARGET_ID, player.getId());
            this.chooseReachArm(player);
            if (this.level() instanceof ServerLevel) {
                level = (ServerLevel)this.level();
                this.sendBossTelegraph(level, this.position(), Vec3.ZERO, 5.2f, 13, 1);
            }
            this.playSound(SoundEvents.RAVAGER_AMBIENT, 2.0f, 0.55f);
        } else if (attack == BossAttack.CHAIN_GRAPPLE) {
            this.chainGrappleTarget = player.getUUID();
            this.getEntityData().set(DATA_GRAB_TARGET_ID, player.getId());
            this.clearLockedReach();
            this.chooseReachArm(player);
            if (this.level() instanceof ServerLevel) {
                level = (ServerLevel)this.level();
                this.sendBossTelegraph(level, this.position(), player.position().subtract(this.position()), 5.0f, 18, 3);
            }
            this.playSound(SoundEvents.CHAIN_PLACE, 2.6f, 0.58f);
        } else if (attack == BossAttack.GREEK_FIRE_LASER) {
            this.greekFireAim = player.getEyePosition().subtract(this.getEyePosition()).normalize();
            this.setGlowingTag(true);
            this.playSound(SoundEvents.BEACON_POWER_SELECT, 3.0f, 0.42f);
        } else if (attack == BossAttack.PUNCH_COMBO || attack == BossAttack.PUNCH_SINGLE) {
            this.punchComboTarget = player.getUUID();
            this.punchComboFromChain = false;
            this.punchStrikeMask = 0;
            if (this.level() instanceof ServerLevel) {
                level = (ServerLevel)this.level();
                this.sendBossTelegraph(level, this.position(), player.position().subtract(this.position()), 5.8f, 12, 3);
            }
            this.playSound(SoundEvents.RAVAGER_ATTACK, 2.2f, 0.68f);
        } else if (attack == BossAttack.RAGDOLL_STOMP) {
            this.getEntityData().set(DATA_LEAP_LANDING, -1);
            this.stompTarget = player.getUUID();
            this.stompTargetPosition = this.combatPoint(player.position().add(player.getDeltaMovement().multiply(4.0, 0.0, 4.0)));
            this.stompWasAirborne = false;
            if (this.level() instanceof ServerLevel) {
                level = (ServerLevel)this.level();
                this.sendBossTelegraph(level, this.stompTargetPosition, Vec3.ZERO, 4.2f, 34, 1);
            }
            this.playSound(SoundEvents.RAVAGER_ROAR, 3.0f, 0.48f);
        } else if (attack == BossAttack.ARROW_RETURN) {
            this.arrowReturnTarget = player.getUUID();
            if (this.level() instanceof ServerLevel) {
                level = (ServerLevel)this.level();
                this.sendBossTelegraph(level, this.position(), player.position().subtract(this.position()), 28.0f, 22, 3);
            }
            this.playSound(SoundEvents.CROSSBOW_LOADING_END, 2.4f, 0.62f);
        } else if (attack == BossAttack.ARENA_SWEEP && this.level() instanceof ServerLevel level6) {
            Vec3 delta = player.position().subtract(this.position());
            this.bossChargeDirection = new Vec3(delta.x, 0.0, delta.z).normalize();
            this.sendBossTelegraph(level6, this.position(), this.bossChargeDirection, 31.0f, 38, 0);
            this.playSound(SoundEvents.WARDEN_SONIC_CHARGE, 3.0f, 0.38f);
        } else if (attack == BossAttack.RUBBLE_THROW) {
            this.bossLeapTarget = this.combatPoint(player.position().add(player.getDeltaMovement().multiply(8.0, 0.0, 8.0)));
            if (this.level() instanceof ServerLevel) {
                level = (ServerLevel)this.level();
                this.sendBossTelegraph(level, this.bossLeapTarget, Vec3.ZERO, 4.8f, 38, 1);
            }
            this.playSound(SoundEvents.STONE_BREAK, 3.0f, 0.55f);
        } else {
            if (this.level() instanceof ServerLevel) {
                level = (ServerLevel)this.level();
                Vec3 facing = player.position().subtract(this.position());
                facing = new Vec3(facing.x, 0.0, facing.z).normalize();
                int kind = attack == BossAttack.SPIN_COMBO ? 1 : 3;
                this.sendBossTelegraph(level, this.position(), facing, attack == BossAttack.SPIN_COMBO ? 6.5f : 6.0f, 15, kind);
            }
            this.playSound(SoundEvents.RAVAGER_ATTACK, 2.2f, 0.52f);
        }
    }

    private void sendBossTelegraph(ServerLevel level, Vec3 center, Vec3 direction, float radius, int duration, int kind) {
        if (this.bossAttack == BossAttack.SWORD_COMBO || this.bossAttack == BossAttack.SWORD_THROW || this.bossAttack == BossAttack.SWORD_SWEEP || this.bossAttack == BossAttack.SWORD_RECALL || this.bossAttack == BossAttack.CLEAVE || this.bossAttack == BossAttack.SPIN_COMBO) {
            return;
        }
        switch (this.bossAttack) {
            case SWORD_COMBO: 
            case CLEAVE: 
            case SPIN_COMBO: 
            case SLAM: 
            case AXE_CHOP: 
            case HORN_RAM: 
            case BACK_KICK: 
            case CHARGE: 
            case STAMPEDE: 
            case PAWING: {
                this.updateGroundTelegraph(level);
                return;
            }
            case LEAP: 
            case ARENA_SWEEP: {
                break;
            }
            case AXE_THROW: 
            case SWORD_THROW: {
                this.updateGroundTelegraph(level);
                return;
            }
            case PUNCH_SINGLE: 
            case PUNCH_COMBO: 
            case RUBBLE_THROW: 
            case RETRIEVE_AXE: 
            case SWORD_RECALL: 
            case NONE: {
                return;
            }
        }
        float arc = kind == 1 ? (float)Math.PI * 2 : (kind == 3 ? 2.1816616f : (float)Math.PI);
        this.broadcastGroundTelegraph(level, new BossTelegraphPayload(center, direction, radius, duration, kind, this.getId(), arc, 2.25f, 0.0f));
    }

    private void broadcastGroundTelegraph(ServerLevel level, BossTelegraphPayload telegraph) {
        for (ServerPlayer viewer : level.players()) {
            if (!(viewer.distanceToSqr((Entity)this) < 16384.0) || !ServerPlayNetworking.canSend(viewer, BossTelegraphPayload.TYPE)) continue;
            ServerPlayNetworking.send(viewer, telegraph);
        }
    }

    private void updateGroundTelegraph(ServerLevel level) {
        int previousStrike;
        float expansion;
        int strike;
        if (this.bossAttack == BossAttack.SWORD_COMBO || this.bossAttack == BossAttack.SWORD_THROW || this.bossAttack == BossAttack.SWORD_SWEEP || this.bossAttack == BossAttack.SWORD_RECALL || this.bossAttack == BossAttack.CLEAVE || this.bossAttack == BossAttack.SPIN_COMBO) {
            return;
        }
        float arc = (float)Math.PI * 2;
        int kind = 4;
        Vec3 facing = this.getLookAngle();
        Vec3 center = this.position();
        float bodyHalfWidth = this.getBbWidth() * 0.5f;
        switch (this.bossAttack) {
            case AXE_CHOP: {
                if (this.bossAttackTicks >= 26) {
                    return;
                }
                this.broadcastGroundTelegraph(level, new BossTelegraphPayload(this.position(), this.bossChargeDirection, 8.0f, 3, 2, this.getId(), 0.0f, 1.4f, (float)this.bossAttackTicks / 26.0f));
                return;
            }
            case CLEAVE: {
                strike = 18;
                expansion = 6.0f;
                arc = (float)(2.0 * Math.acos(-0.05));
                kind = 5;
                break;
            }
            case SWORD_COMBO: {
                strike = this.bossAttackTicks < SWORD_STRIKE_TICKS[0] ? SWORD_STRIKE_TICKS[0] : SWORD_STRIKE_TICKS[1];
                expansion = 7.0f;
                arc = (float)(2.0 * Math.acos(0.1));
                kind = 5;
                facing = Vec3.directionFromRotation((float)this.getXRot(), (float)this.getYHeadRot());
                break;
            }
            case SPIN_COMBO: {
                strike = 19;
                expansion = 6.5f;
                break;
            }
            case SLAM: {
                strike = 26;
                expansion = 8.0f;
                break;
            }
            case BACK_KICK: {
                strike = 15;
                expansion = 5.2f;
                arc = (float)(2.0 * Math.acos(0.3));
                kind = 5;
                facing = Vec3.directionFromRotation((float)0.0f, (float)this.yBodyRot).scale(-1.0);
                break;
            }
            case RUBBLE_THROW: 
            case RING_CHARGE: 
            case RETRIEVE_AXE: 
            case SWORD_RECALL: 
            case NONE: {
                return;
            }
            case AXE_THROW: 
            case SWORD_THROW: {
                int localTick;
                int release = 15;
                int n = localTick = this.bossAttack == BossAttack.SWORD_THROW && this.bossAttackTicks >= 30 ? this.bossAttackTicks - 30 : this.bossAttackTicks;
                if (localTick >= release) {
                    return;
                }
                Vec3 aim = this.getTarget() == null ? Vec3.directionFromRotation((float)0.0f, (float)this.yBodyRot) : this.getTarget().position().subtract(this.position()).multiply(1.0, 0.0, 1.0).normalize();
                this.broadcastGroundTelegraph(level, new BossTelegraphPayload(this.position(), aim, 28.0f, 3, 2, this.getId(), 0.0f, 0.85f, (float)localTick / (float)release));
                return;
            }
            case SWORD_SWEEP: {
                strike = 18;
                expansion = (float)this.swordSweepRadius + 2.0f;
                arc = 1.5707964f;
                kind = 3;
                bodyHalfWidth = 0.0f;
                facing = new Vec3(Math.cos(this.swordSweepAim), 0.0, Math.sin(this.swordSweepAim));
                break;
            }
            case GRAB: {
                strike = 13;
                expansion = 5.2f;
                arc = 2.1816616f;
                kind = 3;
                break;
            }
            case CHAIN_GRAPPLE: {
                strike = 18;
                expansion = 5.0f;
                arc = 2.1816616f;
                kind = 3;
                break;
            }
            case PUNCH_SINGLE: 
            case PUNCH_COMBO: {
                return;
            }
            case SMOKE_BELCH: {
                strike = 20;
                expansion = 14.0f;
                arc = 2.1816616f;
                kind = 3;
                break;
            }
            case RAGE_ROAR: {
                strike = 22;
                expansion = 8.0f;
                kind = 1;
                break;
            }
            case FIRE_RINGS: {
                strike = 18;
                expansion = 18.0f;
                kind = 1;
                break;
            }
            case GREEK_FIRE_LASER: {
                if (this.bossAttackTicks >= 24) {
                    return;
                }
                this.broadcastGroundTelegraph(level, new BossTelegraphPayload(this.position(), this.greekFireAim, 30.0f, 3, 2, this.getId(), 0.0f, 1.2f, (float)this.bossAttackTicks / 24.0f));
                return;
            }
            case LEAP: {
                if (this.leapImpactTick >= 0) {
                    return;
                }
                strike = Math.max(26, this.bossAttackTicks + 1);
                expansion = 7.5f;
                center = this.bossLeapTarget;
                bodyHalfWidth = 0.0f;
                kind = 1;
                break;
            }
            case RAGDOLL_STOMP: {
                strike = 34;
                expansion = 4.2f;
                center = this.stompTargetPosition;
                bodyHalfWidth = 0.0f;
                kind = 1;
                break;
            }
            case ARROW_RETURN: {
                strike = 22;
                expansion = 28.0f;
                arc = 2.1816616f;
                kind = 3;
                break;
            }
            case HORN_RAM: 
            case CHARGE: 
            case STAMPEDE: 
            case PAWING: {
                int windup = this.chargeAnimationWindup();
                if (this.bossAttackTicks > windup) {
                    return;
                }
                this.broadcastGroundTelegraph(level, new BossTelegraphPayload(this.position(), this.bossChargeDirection, 34.0f, 3, 2, this.getId(), 0.0f, this.getBbWidth() * 0.5f + 0.8f, (float)this.bossAttackTicks / (float)windup));
                return;
            }
            default: {
                return;
            }
        }
        if (this.bossAttackTicks >= strike) {
            return;
        }
        int n = previousStrike = this.bossAttack != BossAttack.SWORD_COMBO || this.bossAttackTicks < SWORD_STRIKE_TICKS[0] ? 0 : SWORD_STRIKE_TICKS[0];
        if (this.bossAttack == BossAttack.PUNCH_COMBO) {
            for (int hit : COMBO_STRIKE_TICKS) {
                if (hit > this.bossAttackTicks) continue;
                previousStrike = hit;
            }
        }
        float progress = (float)(this.bossAttackTicks - previousStrike) / (float)(strike - previousStrike);
        this.broadcastGroundTelegraph(level, new BossTelegraphPayload(center, facing, bodyHalfWidth + expansion, 3, kind, this.getId(), arc, 0.0f, progress));
    }

    private void tickBossAttack(ServerLevel level, ServerPlayer player) {
        if (!MinotaurEntity.enabledAttack(this.bossAttack)) {
            this.finishBossAttack(20);
            return;
        }
        if (MinotaurEntity.usesGreekFire(this.bossAttack)) {
            if (!this.greekFirePowered()) {
                this.finishBossAttack(20);
                return;
            }
            if (this.bossAttackTicks % 32 == 0) {
                CatacombArena.powerBurst(level, this.position().add(0.0, 3.0, 0.0));
            }
        }
        this.faceAttackTarget(player);
        if ((this.tickCount & 1) == 0) {
            this.updateGroundTelegraph(level);
        }
        if (!this.prepareWeapon(this.bossAttack)) {
            return;
        }
        ++this.bossAttackTicks;
        this.getEntityData().set(DATA_BOSS_ATTACK_TICKS, this.bossAttackTicks);
        if ((this.bossAttack == BossAttack.GREEK_FIRE_LASER || this.bossAttack == BossAttack.FIRE_RINGS) && this.bossAttackTicks == MinotaurAnimationTiming.FIRE_ROAR.roarSoundTick()) {
            this.playRoar(3.2f, 0.62f, 0.75f);
        }
        switch (this.bossAttack) {
            case RAGE_ROAR: {
                this.getNavigation().stop();
                this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
                if (this.bossAttackTicks == MinotaurAnimationTiming.ROAR.roarSoundTick()) {
                    this.playRoar(4.0f, 0.7f, 1.0f);
                }
                if (this.bossAttackTicks < 150) break;
                this.finishBossAttack(16);
                break;
            }
            case AXE_CHOP: {
                Vec3 aim;
                this.getNavigation().stop();
                this.setDeltaMovement(this.getDeltaMovement().multiply(0.08, 1.0, 0.08));
                if (this.bossAttackTicks <= 14 && (aim = player.position().subtract(this.position()).multiply(1.0, 0.0, 1.0)).lengthSqr() > 0.01) {
                    this.bossChargeDirection = aim.normalize();
                }
                float yaw = (float)(Math.atan2(this.bossChargeDirection.z, this.bossChargeDirection.x) * 57.2957763671875) - 90.0f;
                this.setYRot(yaw);
                this.yBodyRot = yaw;
                this.yHeadRot = yaw;
                if (this.bossAttackTicks == 21) {
                    this.playSound(Asterion.MINOTAUR_AXE_SWING, 0.9f, 1.0f);
                }
                if (this.bossAttackTicks == 26) {
                    this.performAxeChop(level);
                }
                if (this.bossAttackTicks < 40) break;
                this.finishBossAttack(32);
                break;
            }
            case CLEAVE: {
                if (this.bossAttackTicks == 13) {
                    this.playSound(Asterion.MINOTAUR_AXE_SWING, 0.9f, 1.0f);
                }
                if (this.bossAttackTicks == 18) {
                    this.performCleave(level);
                }
                if (this.bossAttackTicks < 48) break;
                this.finishBossAttack(24);
                break;
            }
            case SLAM: {
                this.getNavigation().stop();
                this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
                if (this.bossAttackTicks == 21) {
                    this.playSound(Asterion.MINOTAUR_AXE_SWING, 0.9f, 1.0f);
                }
                if (this.bossAttackTicks == 26) {
                    this.performGroundSlam(level);
                }
                if (this.bossAttackTicks < 44) break;
                this.riposteTicks = 30;
                this.finishBossAttack(42);
                break;
            }
            case CHARGE: {
                int windupTicks = (Integer)this.getEntityData().get(DATA_CHARGE_WINDUP);
                if (this.bossAttackTicks <= windupTicks) {
                    Vec3 pillar;
                    this.setDeltaMovement(this.getDeltaMovement().multiply(0.08, 1.0, 0.08));
                    this.getLookControl().setLookAt((Entity)player, 12.0f, 6.0f);
                    Vec3 aim = player.position().subtract(this.position());
                    Vec3 horizontal = new Vec3(aim.x, 0.0, aim.z);
                    if (this.bossChargeTargetsPillar && this.bossAttackTicks <= windupTicks - 8 && ((pillar = WorldGenerator.bossPillarChargeTarget(this.position(), player.position())) == null || pillar.subtract(this.position()).multiply(1.0, 0.0, 1.0).normalize().dot(this.bossChargeDirection) < 0.975)) {
                        this.bossChargeTargetsPillar = false;
                        if (horizontal.lengthSqr() > 0.01) {
                            this.bossChargeDirection = horizontal.normalize();
                        }
                    }
                    if (!this.bossChargeTargetsPillar && horizontal.lengthSqr() > 0.01) {
                        this.bossChargeDirection = this.bossChargeDirection.lerp(horizontal.normalize(), 0.11).normalize();
                    }
                    if (this.bossAttackTicks < 8 || (this.bossAttackTicks & 3) != 0) break;
                    Vec3 right = new Vec3(-this.bossChargeDirection.z, 0.0, this.bossChargeDirection.x);
                    double side = (this.bossAttackTicks & 4) == 0 ? -0.92 : 0.92;
                    Vec3 hoof = this.position().add(this.bossChargeDirection.scale(1.38)).add(right.scale(side));
                    level.sendParticles((ParticleOptions)Asterion.RUMBLE_SMOKE, hoof.x, this.getY() + 0.1, hoof.z, 10, 0.42, 0.08, 0.42, 0.05);
                    this.playSound(SoundEvents.RAVAGER_STEP, 2.35f, 0.32f + (float)this.bossAttackTicks / (float)Math.max(1, windupTicks) * 0.1f);
                    break;
                }
                int runTicks = this.bossAttackTicks - windupTicks;
                if (runTicks == 1) {
                    this.playSound(Asterion.MINOTAUR_CHARGE_ROAR, 4.0f, 1.0f);
                }
                double acceleration = MinotaurEntity.smootherStep(Mth.clamp((double)((double)runTicks / 34.0), (double)0.0, (double)1.0));
                double minimumSpeed = 0.38;
                double maximumSpeed = 1.62 + (double)this.rage() * 0.016;
                double speed = Mth.lerp((double)acceleration, (double)minimumSpeed, (double)maximumSpeed);
                this.setDeltaMovement(this.bossChargeDirection.x * speed, this.getDeltaMovement().y, this.bossChargeDirection.z * speed);
                float yaw = (float)(Mth.atan2((double)this.bossChargeDirection.z, (double)this.bossChargeDirection.x) * 57.2957763671875) - 90.0f;
                this.setYRot(yaw);
                this.yBodyRot = yaw;
                this.yHeadRot = yaw;
                if ((this.bossAttackTicks & 1) == 0) {
                    level.sendParticles((ParticleOptions)Asterion.RUMBLE_SMOKE, this.getX(), this.getY() + 0.15, this.getZ(), 3 + Mth.ceil((double)(acceleration * 7.0)), 0.45 + acceleration * 0.55, 0.12, 0.45 + acceleration * 0.55, 0.025 + acceleration * 0.035);
                }
                AABB impact = this.getBoundingBox().expandTowards(this.bossChargeDirection.scale(1.8)).inflate(0.35, 0.25, 0.35);
                this.clearCombatObstacle(level, impact);
                if (this.bossStage == BossStage.PILLARS && WorldGenerator.breakBossPillar(level, impact)) {
                    this.damageFromBrokenPillar(level);
                    this.increaseRage(1);
                    this.applyBossCollisionDamage(level, true);
                    this.scarArena(level, this.position(), 4);
                    this.setDeltaMovement(this.bossChargeDirection.scale(-0.18).add(0.0, 0.16, 0.0));
                    level.sendParticles((ParticleOptions)ParticleTypes.EXPLOSION, this.getX(), this.getY() + 1.0, this.getZ(), 8, 1.0, 1.4, 1.0, 0.04);
                    this.broadcastMinotaurImpact(level, impact.getCenter(), 38.0f, 1.55f, 20);
                    this.riposteTicks = 24;
                    this.bossStunTicks = 52;
                    this.finishBossAttack(46);
                    return;
                }
                int smashed = this.breakCombatWall(level, impact, this);
                if (smashed > 0) {
                    this.applyBossCollisionDamage(level, false);
                    this.setDeltaMovement(Vec3.ZERO);
                    this.resetFallDistance();
                    this.scarArena(level, this.position(), 4);
                    this.playSound(SoundEvents.RAVAGER_ATTACK, 2.5f, 0.42f);
                    this.riposteTicks = 28;
                    this.bossStunTicks = 24;
                    this.finishBossAttack(44);
                    return;
                }
                if (this.horizontalCollision) {
                    if (this.clearCombatObstacle(level, impact) > 0) {
                        return;
                    }
                    this.applyBossCollisionDamage(level, false);
                    this.setDeltaMovement(Vec3.ZERO);
                    this.resetFallDistance();
                    this.riposteTicks = 30;
                    this.bossStunTicks = 24;
                    this.finishBossAttack(44);
                    return;
                }
                if (this.hitChargePlayers(level, impact, (float)Mth.lerp((double)acceleration, (double)6.0, (double)15.0), this.bossChargeDirection.scale(Mth.lerp((double)acceleration, (double)2.35, (double)4.6)).add(0.0, 0.58 + acceleration * 0.42, 0.0), (float)(1.55 + acceleration * 0.45))) {
                    if (this.chargeHits.contains(player.getUUID())) {
                        this.scheduleWallCombo(player, 120);
                    }
                    this.attackCooldown = 18;
                    this.finishBossAttack(40);
                    return;
                }
                if (runTicks < 68) break;
                this.finishBossAttack(36);
                break;
            }
            case RED_LIGHTNING_CHARGE: {
                this.tickRedLightningCharge(level, player);
                break;
            }
            case PAWING: {
                this.tickPawing(level, player);
                break;
            }
            case STAMPEDE: {
                this.tickStampede(level, player);
                break;
            }
            case HORN_RAM: {
                this.tickHornRam(level, player);
                break;
            }
            case BACK_KICK: {
                this.tickBackKick(level);
                break;
            }
            case ARENA_SWEEP: {
                this.tickArenaSweep(level);
                break;
            }
            case RUBBLE_THROW: {
                this.tickRubbleThrow(level, player);
                break;
            }
            case WALL_SHOVE: {
                this.tickWallShove(level, player);
                break;
            }
            case FIRE_RINGS: {
                this.tickFireRings(level);
                break;
            }
            case CHAIN_GRAPPLE: {
                this.tickChainGrapple(level);
                break;
            }
            case PUNCH_COMBO: {
                this.tickPunchCombo(level, player);
                break;
            }
            case PUNCH_SINGLE: {
                this.tickPunchSingle(level, player);
                break;
            }
            case RAGDOLL_STOMP: {
                this.tickRagdollStomp(level, player);
                break;
            }
            case ARROW_RETURN: {
                this.tickArrowReturn(level, player);
                break;
            }
            case GREEK_FIRE_LASER: {
                this.tickGreekFireLaser(level, player);
                break;
            }
            case SMOKE_BELCH: {
                this.tickSmokeBelch(level);
                break;
            }
            case LEAP: {
                this.tickLeapAttack(level, player);
                break;
            }
            case SWORD_COMBO: {
                this.getNavigation().stop();
                this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
                for (int strike = 0; strike < SWORD_STRIKE_TICKS.length; ++strike) {
                    if (this.bossAttackTicks != SWORD_STRIKE_TICKS[strike]) continue;
                    this.faceDirection(player.position().subtract(this.position()), 14.0f);
                    this.performSwordArc(level, strike == 1 ? 19.0f : 15.0f, strike == 1 ? 2.1 : 1.55);
                }
                if (this.bossAttackTicks < 73) break;
                this.finishBossAttack(36);
                break;
            }
            case SPIN_COMBO: {
                if (this.bossAttackTicks == 19) {
                    this.performSpin(level);
                }
                if (this.bossAttackTicks < 36) break;
                this.finishBossAttack(46);
                break;
            }
            case GRAB: {
                this.tickGrabAttack(level, player);
                break;
            }
            case AXE_THROW: {
                if (this.bossAttackTicks == 15) {
                    this.throwAxe(level, player);
                }
                if (this.bossAttackTicks < 30) break;
                this.finishBossAttack(30);
                break;
            }
            case SWORD_THROW: {
                this.getNavigation().stop();
                this.setDeltaMovement(this.getDeltaMovement().multiply(0.15, 1.0, 0.15));
                if (this.bossAttackTicks == 15) {
                    this.throwSword(level, player, 1);
                }
                if (this.bossAttackTicks == 45) {
                    this.throwSword(level, player, -1);
                }
                if (this.bossAttackTicks != 60) break;
                this.beginBossAttack(player, this.behaviorPhase() != BehaviorPhase.BOSS || this.distanceTo((Entity)player) < 9.0f || this.random.nextInt(3) != 0 ? BossAttack.SWORD_RECALL : BossAttack.SWORD_SWEEP);
                break;
            }
            case SWORD_RECALL: {
                this.tickSwordRecall(level);
                break;
            }
            case SWORD_SWEEP: {
                this.tickSwordSweep(level, player);
                break;
            }
            case RING_CHARGE: {
                this.tickArenaRingCharge(level);
                break;
            }
            case RETRIEVE_AXE: {
                this.retrieveAxe(level);
                break;
            }
        }
        if (MinotaurEntity.isLaneCharge(this.bossAttack)) {
            this.faceDirection(this.bossChargeDirection, 12.0f);
            if (this.bossAttackTicks > this.chargeAnimationWindup()) {
                this.emitChargeSmoke(level, this.bossChargeDirection);
            }
        }
    }

    private static boolean isLaneCharge(BossAttack attack) {
        return attack == BossAttack.CHARGE || attack == BossAttack.HORN_RAM || attack == BossAttack.STAMPEDE || attack == BossAttack.PAWING;
    }

    private void tickSwordRecall(ServerLevel level) {
        this.getNavigation().stop();
        this.setDeltaMovement(this.getDeltaMovement().multiply(0.08, 1.0, 0.08));
        if (this.bossAttackTicks == 3) {
            for (int side : new int[]{1, -1}) {
                Entity entity = level.getEntity(this.thrownSwordId(side));
                if (!(entity instanceof MinotaurAxeEntity)) continue;
                MinotaurAxeEntity sword = (MinotaurAxeEntity)entity;
                sword.recall();
            }
        }
        if (this.bossAttackTicks == 3) {
            this.playSound(SoundEvents.CHAIN_BREAK, 2.0f, 0.7f);
        }
        if (this.bossAttackTicks >= 12 && this.thrownSwordId(1) < 0 && this.thrownSwordId(-1) < 0 || this.bossAttackTicks > 100) {
            this.finishBossAttack(26);
        }
    }

    private void tickSwordSweep(ServerLevel level, ServerPlayer player) {
        this.getNavigation().stop();
        this.setDeltaMovement(this.getDeltaMovement().multiply(0.08, 1.0, 0.08));
        if (this.bossAttackTicks == 1) {
            this.updateGroundTelegraph(level);
        }
        double progress = MathCompat.clamp((double)(this.bossAttackTicks - 18) / 24.0, 0.0, 1.0);
        double radius = this.swordSweepRadius;
        for (int side : new int[]{1, -1}) {
            Entity entity = level.getEntity(this.thrownSwordId(side));
            if (!(entity instanceof MinotaurAxeEntity)) continue;
            MinotaurAxeEntity sword = (MinotaurAxeEntity)entity;
            double angle = SwordAttackMotion.angle(this.swordSweepAim, side, progress);
            sword.sweepToward(SwordAttackMotion.point(this.position(), this.swordSweepAim, radius, side, progress), SwordAttackMotion.sweepRotation(angle, side));
            if (this.bossAttackTicks < 18) {
                sword.disarm();
                continue;
            }
            if (this.bossAttackTicks % 3 != 0) continue;
            Vec3 ground = sword.position().subtract(0.0, 1.3, 0.0);
            Vec3 tangent = new Vec3(-Math.sin(angle) * (double)side, 0.0, Math.cos(angle) * (double)side).scale(0.6);
            WeaponScars.line(level, ground.subtract(tangent), ground.add(tangent));
        }
        if (this.bossAttackTicks == 18 || this.bossAttackTicks == 30) {
            this.playSound(Asterion.MINOTAUR_SWORD_SWING, 2.2f, 0.85f);
        }
        if (this.bossAttackTicks >= 44) {
            this.beginBossAttack(player, BossAttack.SWORD_RECALL);
        }
    }

    private double arenaRingRadius() {
        return 53.0 - (double)this.getBbWidth() * 0.5;
    }

    private Vec3 arenaRingPoint(double angle) {
        Vec3 center = WorldGenerator.bossArenaCenter();
        double radius = this.arenaRingRadius();
        return ArenaRingPath.point(center, radius, angle);
    }

    private void telegraphArenaRing(ServerLevel level) {
        float width = this.getBbWidth() * 0.5f + 0.8f;
        this.broadcastGroundTelegraph(level, new BossTelegraphPayload(WorldGenerator.bossArenaCenter(), Vec3.ZERO, (float)this.arenaRingRadius() + width, 30, 6, this.getId(), (float)Math.PI * 2, width, MathCompat.clamp((float)this.bossAttackTicks / 30.0f, 0.0f, 1.0f)));
        for (int i = 0; i < 128; ++i) {
            Vec3 point = this.arenaRingPoint((double)i * Math.PI * 2.0 / 128.0);
            level.sendParticles((ParticleOptions)ParticleTypes.FLAME, point.x, point.y + 0.12, point.z, 1, 0.05, 0.01, 0.05, 0.0);
        }
    }

    private void tickArenaRingCharge(ServerLevel level) {
        if (!ArenaRingPath.allowed(this.bossStage == BossStage.EXTREME, WorldGenerator.bossPillarsRemaining())) {
            this.ringNext = null;
            this.finishBossAttack(24);
            return;
        }
        if (this.ringProgress >= Math.PI * 2) {
            this.setDeltaMovement(Vec3.ZERO);
            this.finishBossAttack(55);
            return;
        }
        if (this.ringRunTick == 0 && this.position().distanceToSqr(this.ringEntry) > 1.0) {
            if (this.bossAttackTicks % 15 == 1) {
                this.getNavigation().moveTo(this.ringEntry.x, this.ringEntry.y, this.ringEntry.z, 1.3);
            }
            if (this.bossAttackTicks % 12 == 0) {
                this.telegraphArenaRing(level);
            }
            if (this.bossAttackTicks > 220) {
                this.finishBossAttack(30);
            }
            return;
        }
        this.getNavigation().stop();
        if (this.bossAttackTicks < 30) {
            this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
            return;
        }
        if (this.ringRunTick++ == 0) {
            this.playSound(Asterion.MINOTAUR_CHARGE_ROAR, 4.0f, 0.8f);
        }
        double speed = 1.05 + Math.min(1.0, (double)this.ringRunTick / 24.0) * 0.8;
        double nextProgress = ArenaRingPath.advance(this.ringProgress, speed, this.arenaRingRadius());
        Vec3 next = this.arenaRingPoint(this.ringStartAngle + nextProgress);
        Vec3 motion = next.subtract(this.position());
        AABB impact = this.getBoundingBox().expandTowards(motion).inflate(0.25, 0.15, 0.25);
        this.clearCombatObstacle(level, impact);
        if (!level.noCollision((Entity)this, this.getBoundingBox().move(motion))) {
            this.ringNext = null;
            this.finishBossAttack(36);
            return;
        }
        this.ringNext = next;
        this.ringProgress = nextProgress;
        this.bossChargeDirection = motion.multiply(1.0, 0.0, 1.0).normalize();
        this.faceDirection(this.bossChargeDirection, 25.0f);
        this.emitChargeSmoke(level, this.bossChargeDirection);
        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, impact)) {
            Player p;
            if (victim == this || !victim.isAlive() || victim instanceof Player && ((p = (Player)victim).isCreative() || p.isSpectator()) || !this.chargeHits.add(victim.getUUID()) || !victim.hurt(this.damageSources().mobAttack((LivingEntity)this), victim.getMaxHealth() * 0.5f)) continue;
            if (victim instanceof ServerPlayer) {
                p = (ServerPlayer)victim;
                this.ragdollPlayer((ServerPlayer)p, this.bossChargeDirection.scale(3.5).add(0.0, 0.8, 0.0), 1.7f, true);
                continue;
            }
            victim.setDeltaMovement(this.bossChargeDirection.scale(2.5).add(0.0, 0.6, 0.0));
            victim.hurtMarked = true;
        }
        if ((this.ringRunTick & 3) == 0) {
            Vec3 behind = this.position().subtract(this.bossChargeDirection.scale((double)this.getBbWidth() * 0.45));
            Vec3 right = new Vec3(-this.bossChargeDirection.z, 0.0, this.bossChargeDirection.x);
            for (int side : new int[]{-1, 1}) {
                ArenaDebris.queue(level, behind.add(right.scale((double)((float)side * this.getBbWidth()) * 0.25)).add(0.0, 0.2, 0.0), this.bossChargeDirection.scale(-0.3).add(right.scale((double)side * 0.2)).add(0.0, 0.35, 0.0));
            }
            level.sendParticles((ParticleOptions)Asterion.DOOR_DUST, behind.x, this.getY() + 0.1, behind.z, 8, 0.7, 0.1, 0.7, 0.04);
        }
    }

    private void faceDirection(Vec3 direction, float maxTurn) {
        if (direction.horizontalDistanceSqr() < 1.0E-4) {
            return;
        }
        float desired = (float)(Math.atan2(-direction.x, direction.z) * 57.2957763671875);
        float yaw = this.getYRot() + Mth.clamp((float)Mth.wrapDegrees((float)(desired - this.getYRot())), (float)(-maxTurn), (float)maxTurn);
        this.setYRot(yaw);
        this.yBodyRot = yaw;
        this.yHeadRot = yaw;
        this.setXRot(0.0f);
    }

    private void faceAttackTarget(ServerPlayer player) {
        if (MinotaurEntity.isLaneCharge(this.bossAttack) || this.bossAttack == BossAttack.AXE_CHOP) {
            this.faceDirection(this.bossChargeDirection, 10.0f);
        } else if (this.bossAttack == BossAttack.LEAP) {
            this.faceDirection(this.bossLeapTarget.subtract(this.position()), 10.0f);
        } else if (this.bossAttack == BossAttack.RUBBLE_THROW) {
            this.faceDirection(this.bossLeapTarget.subtract(this.position()), 8.0f);
        } else if (this.bossAttack != BossAttack.BACK_KICK && this.bossAttack != BossAttack.RETRIEVE_AXE && this.grabbedPlayer == null) {
            this.faceDirection(player.position().subtract(this.position()), this.bossAttackTicks <= 12 ? 10.0f : 4.0f);
        }
    }

    private void emitChargeSmoke(ServerLevel level, Vec3 direction) {
        if ((this.tickCount & 1) != 0) {
            return;
        }
        Vec3 trail = this.position().subtract(direction.scale((double)this.getBbWidth() * 0.45));
        level.sendParticles((ParticleOptions)Asterion.DOOR_SMOKE, trail.x, this.getY() + 0.3, trail.z, 3, (double)this.getBbWidth() * 0.35, 0.15, (double)this.getBbWidth() * 0.35, 0.018);
    }

    private void tickSmokeBelch(ServerLevel level) {
        this.getNavigation().stop();
        this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
        if (this.bossAttackTicks == 12) {
            this.playSound(SoundEvents.RAVAGER_ROAR, 2.6f, 0.5f);
        }
        if (this.bossAttackTicks >= 20 && this.bossAttackTicks <= 44 && this.bossAttackTicks % 4 == 0) {
            Vec3 forward = Vec3.directionFromRotation((float)0.0f, (float)this.yBodyRot);
            Vec3 mouth = this.getEyePosition().add(0.0, -0.35, 0.0).add(forward.scale((double)this.getBbWidth() * 0.5));
            this.smokeClouds.emit(this, mouth, forward);
            this.smokeClouds.emit(this, mouth, forward);
        }
        if (this.bossAttackTicks >= 65) {
            this.finishBossAttack(32);
        }
    }

    private void tickPawing(ServerLevel level, ServerPlayer player) {
        this.setDeltaMovement(this.getDeltaMovement().multiply(0.08, 1.0, 0.08));
        this.getLookControl().setLookAt((Entity)player, 12.0f, 6.0f);
        Vec3 forward = new Vec3(this.bossChargeDirection.x, 0.0, this.bossChargeDirection.z).normalize();
        Vec3 right = new Vec3(-forward.z, 0.0, forward.x);
        if (this.bossAttackTicks >= 8 && this.bossAttackTicks <= 36 && (this.bossAttackTicks & 1) == 0) {
            double side = (this.bossAttackTicks & 2) == 0 ? -0.9 : 0.9;
            Vec3 hoof = this.position().add(forward.scale(1.45)).add(right.scale(side));
            level.sendParticles((ParticleOptions)Asterion.RUMBLE_SMOKE, hoof.x, this.getY() + 0.12, hoof.z, 9, 0.42, 0.09, 0.42, 0.055);
            if (this.bossAttackTicks % 8 == 0) {
                this.playSound(SoundEvents.RAVAGER_STEP, 2.2f, 0.42f);
            }
        }
        if (this.bossAttackTicks == 38) {
            this.setBossAttack(BossAttack.STAMPEDE);
            this.bossAttackTicks = 0;
            this.getEntityData().set(DATA_BOSS_ATTACK_TICKS, 0);
            Vec3 lead = player.position().add(player.getDeltaMovement().multiply(12.0, 0.0, 12.0)).subtract(this.position());
            this.bossChargeDirection = new Vec3(lead.x, 0.0, lead.z).normalize();
            this.playRoar(4.0f, 0.68f, 1.05f);
        }
    }

    public boolean isPushable() {
        return false;
    }

    protected void pushEntities() {
        if (!this.isDefeatedBoss()) {
            super.pushEntities();
        }
    }

    private void pushIntersectingPlayers(ServerLevel level) {
        if (!this.isAlive() || this.bossStage == BossStage.DEFEATED) {
            return;
        }
        Vec3 bodyMotion = this.getDeltaMovement().multiply(1.0, 0.0, 1.0);
        double shove = 0.18 + Math.min(0.32, bodyMotion.length() * 0.35);
        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(0.12), candidate -> candidate.isAlive() && !candidate.isSpectator() && !candidate.isCreative())) {
            if (MinotaurEntity.controlsPlayer((Entity)player)) continue;
            Vec3 away = player.position().subtract(this.position()).multiply(1.0, 0.0, 1.0);
            if (away.lengthSqr() < 1.0E-5) {
                away = Vec3.directionFromRotation((float)0.0f, (float)this.getYRot()).multiply(1.0, 0.0, 1.0);
            }
            away = away.normalize();
            player.push(away.x * shove, 0.035, away.z * shove);
            player.hurtMarked = true;
        }
    }

    private boolean breakPillarDuringCharge(ServerLevel level, AABB impact, int stunTicks, int recoveryTicks) {
        if (this.bossStage != BossStage.PILLARS || !WorldGenerator.breakBossPillar(level, impact)) {
            return false;
        }
        this.damageFromBrokenPillar(level);
        this.increaseRage(1);
        this.applyBossCollisionDamage(level, true);
        this.scarArena(level, this.position(), 4);
        this.setDeltaMovement(this.bossChargeDirection.scale(-0.18).add(0.0, 0.16, 0.0));
        this.resetFallDistance();
        level.sendParticles((ParticleOptions)ParticleTypes.EXPLOSION, this.getX(), this.getY() + 1.0, this.getZ(), 8, 1.0, 1.4, 1.0, 0.04);
        this.broadcastMinotaurImpact(level, impact.getCenter(), 38.0f, 1.55f, 20);
        this.riposteTicks = 24;
        this.bossStunTicks = stunTicks;
        this.finishBossAttack(recoveryTicks);
        return true;
    }

    private void tickStampede(ServerLevel level, ServerPlayer player) {
        if (this.bossAttackTicks <= 30) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.08, 1.0, 0.08));
            this.getLookControl().setLookAt((Entity)player, 10.0f, 6.0f);
            if ((this.bossAttackTicks & 3) == 0) {
                Vec3 right = new Vec3(-this.bossChargeDirection.z, 0.0, this.bossChargeDirection.x);
                double side = (this.bossAttackTicks & 4) == 0 ? -1.0 : 1.0;
                Vec3 hoof = this.position().add(this.bossChargeDirection.scale(1.4)).add(right.scale(side));
                level.sendParticles((ParticleOptions)Asterion.RUMBLE_SMOKE, hoof.x, this.getY() + 0.1, hoof.z, 10, 0.45, 0.08, 0.45, 0.05);
                this.playSound(SoundEvents.RAVAGER_STEP, 2.4f, 0.36f + (float)this.bossAttackTicks / 300.0f);
            }
            if (this.bossAttackTicks == 30) {
                this.playSound(Asterion.MINOTAUR_CHARGE_ROAR, 4.0f, 1.0f);
            }
            return;
        }
        int runTicks = this.bossAttackTicks - 30;
        if (runTicks <= 58) {
            if (runTicks < 12) {
                Vec3 desired = player.position().subtract(this.position());
                desired = new Vec3(desired.x, 0.0, desired.z).normalize();
                this.bossChargeDirection = this.bossChargeDirection.lerp(desired, 0.035).normalize();
            }
            double speed = 1.12 + (double)this.rage() * 0.018;
            this.setDeltaMovement(this.bossChargeDirection.x * speed, this.getDeltaMovement().y, this.bossChargeDirection.z * speed);
            AABB impact = this.getBoundingBox().expandTowards(this.bossChargeDirection.scale(2.5)).inflate(0.7);
            this.clearCombatObstacle(level, impact);
            if (this.breakPillarDuringCharge(level, impact, 62, 58)) {
                return;
            }
            int smashed = this.breakCombatWall(level, impact, this);
            if (smashed > 0) {
                this.applyBossCollisionDamage(level, false);
                this.setDeltaMovement(Vec3.ZERO);
                this.resetFallDistance();
                this.scarArena(level, this.position(), 4);
                level.sendParticles((ParticleOptions)ParticleTypes.EXPLOSION, this.getX(), this.getY() + 0.8, this.getZ(), 5, 1.1, 0.8, 1.1, 0.08);
                this.riposteTicks = 34;
                this.bossStunTicks = 62;
                this.finishBossAttack(32);
                return;
            }
            if (this.hitChargePlayers(level, impact, 22.0f, this.bossChargeDirection.scale(3.7).add(0.0, 0.65, 0.0), 1.75f)) {
                this.attackCooldown = 30;
            }
            if ((this.bossAttackTicks & 1) == 0) {
                level.sendParticles((ParticleOptions)Asterion.RUMBLE_SMOKE, this.getX(), this.getY() + 0.1, this.getZ(), 10, 1.0, 0.12, 1.0, 0.06);
            }
        }
        if (this.bossAttackTicks >= 100) {
            this.finishBossAttack(66);
        }
    }

    private void tickHornRam(ServerLevel level, ServerPlayer player) {
        if (this.bossAttackTicks <= 28) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.08, 1.0, 0.08));
            this.getLookControl().setLookAt((Entity)player, 10.0f, 5.0f);
            Vec3 lead = player.position().add(this.trackedPlayerVelocity.scale(7.0)).subtract(this.position());
            Vec3 desired = new Vec3(lead.x, 0.0, lead.z);
            if (desired.lengthSqr() > 0.01) {
                this.bossChargeDirection = this.bossChargeDirection.lerp(desired.normalize(), 0.08).normalize();
            }
            if (this.bossAttackTicks >= 7 && (this.bossAttackTicks & 3) == 0) {
                Vec3 right = new Vec3(-this.bossChargeDirection.z, 0.0, this.bossChargeDirection.x);
                double side = (this.bossAttackTicks & 4) == 0 ? -0.95 : 0.95;
                Vec3 hoof = this.position().add(this.bossChargeDirection.scale(1.35)).add(right.scale(side));
                level.sendParticles((ParticleOptions)Asterion.RUMBLE_SMOKE, hoof.x, this.getY() + 0.08, hoof.z, 12, 0.45, 0.08, 0.45, 0.05);
                this.playSound(SoundEvents.RAVAGER_STEP, 2.5f, 0.34f + (float)this.bossAttackTicks * 0.004f);
            }
            if (this.bossAttackTicks == 24) {
                this.playSound(Asterion.MINOTAUR_CHARGE_ROAR, 3.8f, 1.0f);
            }
            return;
        }
        int runTicks = this.bossAttackTicks - 28;
        if (runTicks <= 62) {
            if (runTicks <= 9) {
                Vec3 desired = player.position().add(this.trackedPlayerVelocity.scale(3.5)).subtract(this.position());
                desired = new Vec3(desired.x, 0.0, desired.z);
                if (desired.lengthSqr() > 0.01) {
                    this.bossChargeDirection = this.bossChargeDirection.lerp(desired.normalize(), 0.026).normalize();
                }
            }
            double speed = 1.02 + (double)this.rage() * 0.017;
            this.setDeltaMovement(this.bossChargeDirection.x * speed, this.getDeltaMovement().y, this.bossChargeDirection.z * speed);
            float yaw = (float)(Mth.atan2((double)this.bossChargeDirection.z, (double)this.bossChargeDirection.x) * 57.2957763671875) - 90.0f;
            this.setYRot(yaw);
            this.yBodyRot = yaw;
            this.yHeadRot = yaw;
            AABB horns = this.getBoundingBox().expandTowards(this.bossChargeDirection.scale(2.6)).inflate(0.65, 0.35, 0.65);
            this.clearCombatObstacle(level, horns);
            if (this.breakPillarDuringCharge(level, horns, 66, 58)) {
                return;
            }
            int smashed = this.breakCombatWall(level, horns, this);
            if (smashed > 0 || this.horizontalCollision) {
                this.applyBossCollisionDamage(level, false);
                this.setDeltaMovement(Vec3.ZERO);
                this.resetFallDistance();
                this.scarArena(level, this.position(), 4);
                this.bossStunTicks = 28;
                this.riposteTicks = 28;
                this.playSound(SoundEvents.GENERIC_EXPLODE, 3.2f, 0.4f);
                this.finishBossAttack(32);
                return;
            }
            boolean hitPlayer = false;
            boolean blocked = false;
            for (ServerPlayer victim : level.getEntitiesOfClass(ServerPlayer.class, horns)) {
                if (!victim.isAlive() || victim.isCreative() || victim.isSpectator()) continue;
                hitPlayer = true;
                if (victim.isBlocking()) {
                    victim.setDeltaMovement(this.bossChargeDirection.scale(1.05).add(0.0, 0.18, 0.0));
                    victim.hurtMarked = true;
                    this.playSound(SoundEvents.SHIELD_BLOCK, 3.0f, 0.58f);
                    this.bossStunTicks = 32;
                    this.riposteTicks = 42;
                    blocked = true;
                    continue;
                }
                if (!victim.hurt(this.damageSources().mobAttack((LivingEntity)this), 7.0f)) continue;
                Vec3 impulse = this.bossChargeDirection.scale(1.4).add(0.0, 0.55, 0.0);
                this.ragdollPlayer(victim, impulse, 1.35f, true);
                this.thrownPlayer = victim.getUUID();
                this.throwVelocity = impulse;
                this.throwFlightTicks = 0;
                this.grapplePull = false;
                this.hornKnockback = true;
                this.hornTravel = 0.0;
                this.hornTravelLimit = 7.0 + this.random.nextDouble() * 3.0;
                RagdollServerNetworking.suppressThrowFallDamage(victim, 100);
                level.sendParticles((ParticleOptions)ParticleTypes.CRIT, victim.getX(), victim.getY() + 1.0, victim.getZ(), 22, 0.7, 0.8, 0.7, 0.15);
            }
            if (hitPlayer) {
                this.riposteTicks = blocked ? 42 : 34;
                this.finishBossAttack(blocked ? 54 : 62);
                return;
            }
            if ((this.bossAttackTicks & 1) == 0) {
                level.sendParticles((ParticleOptions)Asterion.RUMBLE_SMOKE, this.getX(), this.getY() + 0.08, this.getZ(), 10, 0.9, 0.1, 0.9, 0.055);
            }
        }
        if (this.bossAttackTicks >= 96) {
            this.riposteTicks = 48;
            this.finishBossAttack(32);
        }
    }

    private void tickRagdollStomp(ServerLevel level, ServerPlayer fallback) {
        Vec3 delta;
        ServerPlayer serverPlayer;
        ServerPlayer target;
        int landed = (Integer)this.getEntityData().get(DATA_LEAP_LANDING);
        if (landed >= 0) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.1, 1.0, 0.1));
            if (this.bossAttackTicks >= landed + 12) {
                this.finishBossAttack(this.stompRecoveryCooldown);
            }
            return;
        }
        Player found = this.stompTarget == null ? null : level.getPlayerByUUID(this.stompTarget);
        ServerPlayer serverPlayer2 = target = found instanceof ServerPlayer ? (serverPlayer = (ServerPlayer)found) : fallback;
        if (target != null && target.isAlive() && RagdollServerNetworking.isRagdolled(target) && this.bossAttackTicks <= 15) {
            this.stompTargetPosition = this.combatPoint(target.position().add(target.getDeltaMovement().multiply(2.0, 0.0, 2.0)));
        }
        if (this.bossAttackTicks <= 18) {
            delta = this.stompTargetPosition.subtract(this.position());
            Vec3 horizontal = new Vec3(delta.x, 0.0, delta.z);
            if (horizontal.lengthSqr() > 0.04) {
                Vec3 direction = horizontal.normalize();
                double speed = 0.48 + (double)this.rage() * 0.018;
                this.setDeltaMovement(direction.x * speed, this.getDeltaMovement().y, direction.z * speed);
                this.getLookControl().setLookAt(this.stompTargetPosition.x, this.stompTargetPosition.y, this.stompTargetPosition.z, 16.0f, 8.0f);
                this.clearCombatObstacle(level, this.getBoundingBox().expandTowards(direction.scale(1.6)).inflate(0.25));
            }
            if ((this.bossAttackTicks & 3) == 0) {
                level.sendParticles((ParticleOptions)Asterion.RUMBLE_SMOKE, this.getX(), this.getY() + 0.08, this.getZ(), 8, 0.7, 0.08, 0.7, 0.045);
            }
            return;
        }
        if (this.bossAttackTicks == 19) {
            delta = this.stompTargetPosition.subtract(this.position());
            Vec3 horizontal = new Vec3(delta.x, 0.0, delta.z);
            if (horizontal.lengthSqr() < 0.01) {
                horizontal = Vec3.directionFromRotation((float)0.0f, (float)this.getYRot());
            }
            horizontal = horizontal.normalize();
            this.setDeltaMovement(horizontal.x * 0.52, 0.78, horizontal.z * 0.52);
            this.hurtMarked = true;
            this.stompWasAirborne = true;
            this.armHeavyJump();
            this.playSound(SoundEvents.GOAT_LONG_JUMP, 2.8f, 0.46f);
            return;
        }
        if (this.stompWasAirborne && this.bossAttackTicks > 22 && this.onGround()) {
            this.stompWasAirborne = false;
            AABB impact = this.getBoundingBox().inflate(2.25, 0.45, 2.25).move(0.0, -0.18, 0.0);
            boolean hit = false;
            for (ServerPlayer victim : level.getEntitiesOfClass(ServerPlayer.class, impact)) {
                if (!victim.isAlive() || victim.isCreative() || victim.isSpectator()) continue;
                hit = true;
                if (!victim.hurt(this.damageSources().mobAttack((LivingEntity)this), 17.0f + (float)this.rage() * 0.22f)) continue;
                Vec3 away = victim.position().subtract(this.position());
                Vec3 horizontal = new Vec3(away.x, 0.0, away.z);
                if (horizontal.lengthSqr() < 0.01) {
                    horizontal = new Vec3(0.0, 0.0, 1.0);
                }
                this.ragdollPlayer(victim, horizontal.normalize().scale(0.85).add(0.0, 0.62, 0.0), 1.55f, true);
            }
            this.scarArena(level, this.position(), 5);
            level.sendParticles((ParticleOptions)ParticleTypes.EXPLOSION, this.getX(), this.getY() + 0.1, this.getZ(), 9, 2.2, 0.22, 2.2, 0.05);
            this.playSound(Asterion.MINOTAUR_LAND_SLAM, 3.2f, 1.0f);
            this.riposteTicks = hit ? 28 : 50;
            this.stompRecoveryCooldown = hit ? 54 : 44;
            this.getEntityData().set(DATA_LEAP_LANDING, this.bossAttackTicks);
            return;
        }
        if (this.bossAttackTicks >= 48) {
            this.riposteTicks = 52;
            this.finishBossAttack(48);
        }
    }

    private void tickArrowReturn(ServerLevel level, ServerPlayer fallback) {
        ServerPlayer serverPlayer;
        Player found = this.arrowReturnTarget == null ? null : level.getPlayerByUUID(this.arrowReturnTarget);
        ServerPlayer target = found instanceof ServerPlayer ? (serverPlayer = (ServerPlayer)found) : fallback;
        this.setDeltaMovement(this.getDeltaMovement().multiply(0.08, 1.0, 0.08));
        if (target != null) {
            this.getLookControl().setLookAt((Entity)target, 14.0f, 9.0f);
        }
        if (this.bossAttackTicks >= 6 && this.bossAttackTicks < 20 && (this.bossAttackTicks & 2) == 0) {
            level.sendParticles((ParticleOptions)ParticleTypes.CRIT, this.getX(), this.getY() + (double)this.getBbHeight() * 0.68, this.getZ(), 3, 0.8, 0.8, 0.8, 0.04);
        }
        if (this.bossAttackTicks == 20 && target != null && target.isAlive()) {
            int count = Mth.clamp((int)this.storedArrows, (int)1, (int)7);
            Vec3 targetCenter = target.position().add(0.0, (double)target.getBbHeight() * 0.52, 0.0).add(this.trackedPlayerVelocity.scale(6.0));
            Vec3 right = new Vec3(-this.getLookAngle().z, 0.0, this.getLookAngle().x).normalize();
            for (int index = 0; index < count; ++index) {
                double offset = ((double)index - (double)(count - 1) * 0.5) * 0.34;
                Vec3 origin = this.getEyePosition().add(right.scale(offset)).add(0.0, -0.35, 0.0);
                Arrow arrow = new Arrow((Level)level, (LivingEntity)this);
                arrow.setPos(origin);
                arrow.setBaseDamage(4.0 + (double)this.rage() * 0.12);
                arrow.setCritArrow(this.rage() >= 8);
                arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
                Vec3 shot = targetCenter.subtract(origin);
                arrow.shoot(shot.x, shot.y, shot.z, 2.55f + (float)this.rage() * 0.025f, 2.2f);
                level.addFreshEntity((Entity)arrow);
            }
            this.storedArrows = 0;
            this.playSound(SoundEvents.CROSSBOW_SHOOT, 3.0f, 0.52f);
        }
        if (this.bossAttackTicks >= 38) {
            this.riposteTicks = 32;
            this.finishBossAttack(52);
        }
    }

    private void tickBackKick(ServerLevel level) {
        this.setDeltaMovement(this.getDeltaMovement().multiply(0.1, 1.0, 0.1));
        if (this.bossAttackTicks == 15) {
            Vec3 forward = Vec3.directionFromRotation((float)0.0f, (float)this.yBodyRot).normalize();
            Vec3 rear = forward.scale(-1.0);
            for (ServerPlayer victim : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(5.2))) {
                Vec3 delta = victim.position().subtract(this.position());
                Vec3 horizontal = new Vec3(delta.x, 0.0, delta.z);
                if (horizontal.lengthSqr() < 0.01 || horizontal.normalize().dot(rear) < 0.3 || !victim.hurt(this.damageSources().mobAttack((LivingEntity)this), 16.0f)) continue;
                this.ragdollPlayer(victim, rear.scale(2.9).add(0.0, 1.0, 0.0), 1.45f);
            }
            this.playSound(SoundEvents.RAVAGER_ATTACK, 2.7f, 0.66f);
        }
        if (this.bossAttackTicks >= 30) {
            this.finishBossAttack(38);
        }
    }

    private void tickArenaSweep(ServerLevel level) {
        this.setDeltaMovement(this.getDeltaMovement().multiply(0.06, 1.0, 0.06));
        if (this.bossAttackTicks >= 8 && this.bossAttackTicks < 38 && (this.bossAttackTicks & 3) == 0) {
            double progress = (double)this.bossAttackTicks / 38.0;
            double base = Math.atan2(this.bossChargeDirection.z, this.bossChargeDirection.x) - 1.5707963267948966;
            double angle = base + Math.PI * progress;
            for (int point = 3; point <= 30; point += 3) {
                level.sendParticles((ParticleOptions)Asterion.RUMBLE_SMOKE, this.getX() + Math.cos(angle) * (double)point, this.getY() + 0.14, this.getZ() + Math.sin(angle) * (double)point, 2, 0.35, 0.05, 0.35, 0.025);
            }
        }
        if (this.bossAttackTicks == 38) {
            for (ServerPlayer victim : level.players()) {
                Vec3 delta = victim.position().subtract(this.position());
                Vec3 horizontal = new Vec3(delta.x, 0.0, delta.z);
                if (horizontal.length() > 31.0 || horizontal.lengthSqr() < 0.01 || horizontal.normalize().dot(this.bossChargeDirection) < 0.0) continue;
                boolean damaged = victim.hurt(this.damageSources().mobAttack((LivingEntity)this), 17.0f);
                Vec3 tangent = new Vec3(-this.bossChargeDirection.z, 0.0, this.bossChargeDirection.x);
                if (!damaged) continue;
                this.ragdollPlayer(victim, tangent.scale(3.0).add(0.0, 0.7, 0.0), 1.55f);
            }
            this.scarArena(level, this.position().add(this.bossChargeDirection.scale(12.0)), 12);
            this.playSound(SoundEvents.GENERIC_EXPLODE, 4.0f, 0.52f);
        }
        if (this.bossAttackTicks >= 52) {
            this.finishBossAttack(32);
        }
    }

    public boolean isChainGrappleActive() {
        return this.bossAttackState() == BossAttack.CHAIN_GRAPPLE && this.weaponSwapTicks() == 0;
    }

    private void tickChainGrapple(ServerLevel level) {
        Vec3 pull;
        double distance;
        ServerPlayer serverPlayer;
        Player found = this.chainGrappleTarget == null ? null : level.getPlayerByUUID(this.chainGrappleTarget);
        ServerPlayer target = found instanceof ServerPlayer ? (serverPlayer = (ServerPlayer)found) : null;
        this.getNavigation().stop();
        this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
        if (target == null || !target.isAlive() || target.isSpectator() || this.distanceTo((Entity)target) > 32.0f || !this.hasLineOfSight((Entity)target)) {
            this.finishBossAttack(42);
            return;
        }
        this.getLookControl().setLookAt((Entity)target, 12.0f, 8.0f);
        if (this.bossAttackTicks == 25 && (distance = (pull = this.position().subtract(target.position()).multiply(1.0, 0.0, 1.0)).length()) > 0.01) {
            double flightDrag = (1.0 - Math.pow(0.91, 5.0)) / 0.09;
            Vec3 impulse = pull.scale(1.0 / distance).scale(Mth.clamp((double)((distance - 3.0) / flightDrag), (double)1.2, (double)7.25)).add(0.0, 0.48, 0.0);
            this.thrownPlayer = target.getUUID();
            this.throwVelocity = impulse;
            this.throwFlightTicks = 0;
            this.grapplePull = true;
            this.hornKnockback = false;
            target.setDeltaMovement(impulse);
            target.hurtMarked = true;
            target.resetFallDistance();
            RagdollServerNetworking.forceAuthority(target, impulse);
            this.playSound(SoundEvents.CHAIN_HIT, 3.2f, 0.48f);
            level.sendParticles((ParticleOptions)Asterion.RUMBLE_SMOKE, target.getX(), target.getY() + 0.2, target.getZ(), 12, 0.5, 0.1, 0.5, 0.04);
        }
        if (this.bossAttackTicks >= 36) {
            this.chainGrappleTarget = null;
            this.getEntityData().set(DATA_REACH_ARM, 0);
            this.getEntityData().set(DATA_GRAB_TARGET_ID, -1);
            if (this.canCatchPlayer(target) && !target.isCreative() && this.hasLineOfSight((Entity)target)) {
                this.thrownPlayer = null;
                this.grapplePull = false;
                this.hornKnockback = false;
                this.throwVelocity = Vec3.ZERO;
                target.setDeltaMovement(Vec3.ZERO);
                this.beginBossAttack(target, BossAttack.GRAB);
                this.grabbedPlayer = target.getUUID();
                target.stopRiding();
                this.getEntityData().set(DATA_HELD_PLAYER, target.getId());
                this.lockReachTo((Entity)target);
                this.bossAttackTicks = 8;
                this.getEntityData().set(DATA_BOSS_ATTACK_TICKS, 8);
            } else {
                this.finishBossAttack(30);
            }
        }
    }

    private void tickPunchSingle(ServerLevel level, ServerPlayer fallback) {
        ServerPlayer player;
        Player found = this.punchComboTarget == null ? null : level.getPlayerByUUID(this.punchComboTarget);
        ServerPlayer target = found instanceof ServerPlayer ? (player = (ServerPlayer)found) : fallback;
        this.getNavigation().stop();
        this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
        if (target == null || !target.isAlive() || target.isSpectator()) {
            this.finishBossAttack(24);
            return;
        }
        if (this.bossAttackTicks == 1) {
            this.playSound(Asterion.MINOTAUR_FIST_SWING, 2.2f, 1.0f);
        }
        this.getLookControl().setLookAt((Entity)target, 12.0f, 8.0f);
        if (this.bossAttackTicks == 25) {
            this.performPunchStrike(level, target, 2);
        }
        if (this.bossAttackTicks >= 40) {
            this.finishBossAttack(26);
        }
    }

    private void tickGreekFireLaser(ServerLevel level, ServerPlayer player) {
        int braziers = WorldGenerator.activeBossBraziers(level);
        if (braziers == 0) {
            this.finishBossAttack(66);
            return;
        }
        this.setDeltaMovement(this.getDeltaMovement().multiply(0.04, 1.0, 0.04));
        Vec3 origin = this.getEyePosition().add(0.0, -0.25, 0.0);
        Vec3 desired = player.getEyePosition().subtract(origin).normalize();
        this.greekFireAim = this.greekFireAim.lerp(desired, this.bossAttackTicks < 24 ? 0.08 : 0.025).normalize();
        if (this.bossAttackTicks >= 24 && this.bossAttackTicks <= 92) {
            if ((this.bossAttackTicks & 1) == 0) {
                double distance;
                Vec3 point;
                for (int step = 1; step <= 32 && level.clip(new ClipContext(origin, point = origin.add(this.greekFireAim.scale(distance = ((double)step - ((this.bossAttackTicks & 2) == 0 ? 0.0 : 0.5)) * 0.93)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)this)).getType() == HitResult.Type.MISS; ++step) {
                    level.sendParticles((ParticleOptions)Asterion.GREEK_FIRE, point.x, point.y, point.z, 2, 0.12, 0.16, 0.12, 0.012);
                    if (step % 4 != 0) continue;
                    this.leaveFireSoot(level, point);
                }
            }
            if (this.bossAttackTicks % 10 == 0) {
                for (ServerPlayer victim : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(33.0), candidate -> candidate.isAlive() && !candidate.isCreative() && !candidate.isSpectator())) {
                    Vec3 toPlayer = victim.getEyePosition().subtract(origin);
                    double along = Mth.clamp((double)toPlayer.dot(this.greekFireAim), (double)0.0, (double)30.0);
                    double miss = victim.getEyePosition().distanceTo(origin.add(this.greekFireAim.scale(along)));
                    if (!(miss <= 1.15) || !this.hasLineOfSight((Entity)victim)) continue;
                    victim.hurt(this.damageSources().magic(), 5.0f * (float)braziers / 4.0f);
                    GreekFireBurn.ignite((LivingEntity)victim, 2.0f);
                }
            }
        }
        if (this.bossAttackTicks >= 108) {
            this.finishBossAttack(66);
        }
    }

    private void tickPunchCombo(ServerLevel level, ServerPlayer player) {
        ServerPlayer serverPlayer;
        Player found = this.punchComboTarget == null ? null : level.getPlayerByUUID(this.punchComboTarget);
        ServerPlayer target = found instanceof ServerPlayer ? (serverPlayer = (ServerPlayer)found) : player;
        this.getNavigation().stop();
        this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
        if (target == null || !target.isAlive() || target.isCreative() || target.isSpectator()) {
            this.finishBossAttack(30);
            return;
        }
        if (this.bossAttackTicks == 1) {
            this.playSound(Asterion.MINOTAUR_FIST_SWING_COMBO, 2.2f, 1.0f);
        }
        this.getLookControl().setLookAt((Entity)target, 15.0f, 9.0f);
        for (int strike = 0; strike < 3; ++strike) {
            if (this.bossAttackTicks != COMBO_STRIKE_TICKS[strike] || !this.performPunchStrike(level, target, strike)) continue;
            return;
        }
        if (this.bossAttackTicks >= 73) {
            this.riposteTicks = 24;
            this.finishBossAttack(30);
        }
    }

    private float breakPunchShield(ServerPlayer target, float damage) {
        ItemStack shield = target.getUseItem();
        if (!target.isBlocking() || !(shield.getItem() instanceof ShieldItem) || target.isCreative() || target.isInvulnerable()) {
            return damage;
        }
        Vec3 towardBoss = this.position().subtract(target.position()).multiply(1.0, 0.0, 1.0).normalize();
        if (target.getLookAngle().multiply(1.0, 0.0, 1.0).dot(towardBoss) <= 0.0) {
            return damage;
        }
        EquipmentSlot slot = target.getUsedItemHand() == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
        Item item = shield.getItem();
        target.stopUsingItem();
        if (shield.isDamageableItem()) {
            shield.setDamageValue(shield.getMaxDamage());
            shield.shrink(1);
            EntityCompat.broken((LivingEntity)target, item, slot);
        }
        this.playSound(SoundEvents.SHIELD_BREAK, 2.5f, 0.65f);
        return damage * 0.8f;
    }

    private boolean performPunchStrike(ServerLevel level, ServerPlayer target, int strike) {
        boolean singlePunch;
        Vec3 fist;
        if (!this.hasLineOfSight((Entity)target)) {
            return false;
        }
        Vec3 delta = target.position().subtract(this.position());
        Vec3 horizontal = new Vec3(delta.x, 0.0, delta.z);
        double d = horizontal.length();
        double d2 = strike == 2 ? 6.2 : 5.7;
        if (d > d2 || horizontal.lengthSqr() < 0.01) {
            if (strike == 2) {
                this.riposteTicks = 46;
                this.finishBossAttack(48);
                return true;
            }
            return false;
        }
        Vec3 direction = horizontal.normalize();
        Vec3 facing = Vec3.directionFromRotation((float)0.0f, (float)this.getYHeadRot());
        facing = new Vec3(facing.x, 0.0, facing.z).normalize();
        if (direction.dot(facing) < 0.08) {
            return false;
        }
        Vec3 right = new Vec3(-facing.z, 0.0, facing.x);
        double lateral = strike == 2 ? -0.72 : 0.72;
        double reach = strike == 2 ? 3.85 : 3.45;
        Vec3 shoulder = this.position().add(facing.scale(0.72)).add(right.scale(lateral * 0.55)).add(0.0, (double)this.getBbHeight() * 0.59, 0.0);
        AABB physicalFist = new AABB(shoulder, fist = this.position().add(facing.scale(reach)).add(right.scale(lateral)).add(0.0, Mth.clamp((double)(target.getBoundingBox().getCenter().y - this.getY()), (double)0.8, (double)((double)this.getBbHeight() * 0.65)), 0.0)).inflate(strike == 2 ? 1.22 : 0.92, strike == 2 ? 1.1 : 0.88, strike == 2 ? 1.22 : 0.92);
        if (!physicalFist.intersects(target.getBoundingBox())) {
            return false;
        }
        boolean bl = singlePunch = this.bossAttack == BossAttack.PUNCH_SINGLE;
        float damage = singlePunch ? 14.0f + (float)this.rage() * 0.25f : (strike < 2 ? 6.0f : 6.0f + (float)this.rage() * 0.12f);
        damage = this.breakPunchShield(target, damage);
        boolean damaged = target.hurt(this.damageSources().mobAttack((LivingEntity)this), damage);
        this.punchStrikeMask |= 1 << strike;
        if (strike < 2) {
            if (damaged) {
                target.setDeltaMovement(direction.scale(0.62 + (double)strike * 0.06).add(0.0, 0.1, 0.0));
                target.hurtMarked = true;
                level.sendParticles((ParticleOptions)ParticleTypes.CRIT, target.getX(), target.getY() + 1.0, target.getZ(), 8 + strike * 4, 0.4, 0.55, 0.4, 0.09);
                this.playSound(SoundEvents.PLAYER_ATTACK_STRONG, 2.2f, 0.62f - (float)strike * 0.08f);
            }
        } else {
            Vec3 launch = direction.scale(singlePunch ? 1.8 : (this.punchComboFromChain ? 1.72 : 1.38)).add(0.0, singlePunch ? 0.55 : (this.punchComboFromChain ? 0.48 : 0.38), 0.0);
            this.ragdollPlayer(target, launch, singlePunch ? 1.65f : (this.punchComboFromChain ? 1.55f : 1.35f), true);
            level.sendParticles((ParticleOptions)ParticleTypes.EXPLOSION, target.getX(), target.getY() + 0.9, target.getZ(), 5, 0.55, 0.75, 0.55, 0.05);
            this.playSound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 3.0f, 0.46f);
            this.riposteTicks = 42;
            this.finishBossAttack(singlePunch ? 42 : (this.punchComboFromChain ? 66 : 54));
            return true;
        }
        return false;
    }

    private void tickFireRings(ServerLevel level) {
        this.setDeltaMovement(this.getDeltaMovement().multiply(0.05, 1.0, 0.05));
        if (this.bossAttackTicks == 1) {
            this.clearBossFire(level);
        }
        if (this.bossAttackTicks >= 18 && this.bossAttackTicks <= 78 && this.bossAttackTicks % 4 == 2) {
            this.igniteBossRing(level, 2 + (this.bossAttackTicks - 18) / 4);
        }
        if (this.bossAttackTicks >= 108) {
            this.clearBossFire(level);
            this.riposteTicks = 34;
            this.finishBossAttack(62);
        }
    }

    private void igniteBossRing(ServerLevel level, int radius) {
        BlockPos center = this.blockPosition();
        int floorY = Mth.floor((double)this.getY()) - 1;
        boolean diagonalGates = (radius + this.rage() / 4 & 1) == 0;
        BlockState fireState = this.rage() >= 8 ? Blocks.SOUL_FIRE.defaultBlockState() : Blocks.FIRE.defaultBlockState();
        for (int x = -radius; x <= radius; ++x) {
            for (int z = -radius; z <= radius; ++z) {
                BlockPos fire;
                boolean gate;
                double distance = Math.sqrt(x * x + z * z);
                if (Math.abs(distance - (double)radius) > 0.55) continue;
                gate = diagonalGates ? Math.abs(Math.abs(x) - Math.abs(z)) <= 1 : (Math.abs(x) <= 1 || Math.abs(z) <= 1);
                if (gate || !level.getBlockState(fire = new BlockPos(center.getX() + x, floorY + 1, center.getZ() + z)).isAir() || !level.getBlockState(fire.below()).isFaceSturdy((BlockGetter)level, fire.below(), Direction.UP)) continue;
                level.sendParticles((ParticleOptions)Asterion.GREEK_FIRE, (double)fire.getX() + 0.5, (double)fire.getY() + 0.4, (double)fire.getZ() + 0.5, 3, 0.16, 0.2, 0.16, 0.015);
                this.bossFireBlocks.add(fire);
                this.leaveFireSoot(level, Vec3.atBottomCenterOf((Vec3i)fire));
            }
        }
        for (ServerPlayer victim : level.players()) {
            BlockPos feet = victim.blockPosition();
            boolean standingInRing = this.bossFireBlocks.contains(feet);
            if (!standingInRing || !(victim.getY() <= (double)floorY + 1.35) || !victim.hurt(this.damageSources().mobAttack((LivingEntity)this), 4.0f)) continue;
            GreekFireBurn.ignite((LivingEntity)victim, 2.0f);
        }
        level.sendParticles((ParticleOptions)Asterion.GREEK_FIRE, this.getX(), Math.min(this.getY() - 0.18, (double)floorY + 0.82), this.getZ(), Math.max(12, radius * 3), (double)radius * 0.65, 0.04, (double)radius * 0.65, 0.02);
    }

    private void clearBossFire(ServerLevel level) {
        this.bossFireBlocks.clear();
    }

    private void leaveFireSoot(ServerLevel level, Vec3 point) {
        BlockPos floor = BlockPos.containing((Position)point);
        for (int down = 0; down < 12 && level.getBlockState(floor.below()).getCollisionShape((BlockGetter)level, floor.below()).isEmpty(); ++down) {
            floor = floor.below();
        }
        if (level.getBlockState(floor.below()).getCollisionShape((BlockGetter)level, floor.below()).isEmpty()) {
            return;
        }
        if (this.fireSootTrail.size() >= 64 && !this.fireSootTrail.containsKey(floor)) {
            this.fireSootTrail.remove(this.fireSootTrail.keySet().iterator().next());
        }
        this.fireSootTrail.put(floor.immutable(), this.tickCount + 75);
    }

    private void tickFireSootTrail(ServerLevel level) {
        this.fireSootTrail.values().removeIf(until -> until < this.tickCount);
        if (this.tickCount % 6 != 0) {
            return;
        }
        for (Map.Entry<BlockPos, Integer> entry : this.fireSootTrail.entrySet()) {
            BlockPos pos = entry.getKey();
            level.sendParticles((ParticleOptions)Asterion.GREEK_FIRE_SOOT, (double)pos.getX() + 0.5, (double)pos.getY() + 0.15, (double)pos.getZ() + 0.5, 1, 0.3, 0.08, 0.3, 0.015);
            if (entry.getValue() - this.tickCount <= 50) continue;
            level.sendParticles((ParticleOptions)Asterion.GREEK_FIRE, (double)pos.getX() + 0.5, (double)pos.getY() + 0.4, (double)pos.getZ() + 0.5, 1, 0.2, 0.15, 0.2, 0.008);
        }
    }

    private void tickRubbleThrow(ServerLevel level, ServerPlayer player) {
        this.setDeltaMovement(this.getDeltaMovement().multiply(0.1, 1.0, 0.1));
        this.getNavigation().stop();
        if (this.bossAttackTicks == 26) {
            Vec3 target = this.bossLeapTarget;
            for (int piece = 0; piece < 9; ++piece) {
                double angle = (double)((float)Math.PI * 2 * (float)piece) / 9.0;
                Vec3 origin = this.position().add(Vec3.directionFromRotation((float)0.0f, (float)this.yBodyRot).scale(2.2)).add(0.0, 3.4, 0.0);
                Vec3 landing = target.add(Math.cos(angle) * 1.8, 0.45, Math.sin(angle) * 1.8);
                double drag = 0.998;
                double ticks = 22.0;
                double sum = drag * (1.0 - Math.pow(drag, ticks)) / (1.0 - drag);
                Vec3 flight = landing.subtract(origin).add(0.0, 0.055 * drag / (1.0 - drag) * (ticks - sum), 0.0).scale(1.0 / sum);
                ArenaDebris.queue(level, origin, flight);
            }
            this.playSound(SoundEvents.STONE_BREAK, 3.4f, 0.45f);
        }
        if (this.bossAttackTicks == 48) {
            this.broadcastMinotaurImpact(level, this.bossLeapTarget, 34.0f, 1.5f, 20);
            for (ServerPlayer viewer : level.players()) {
                if (viewer.distanceToSqr(this.bossLeapTarget) >= 2304.0) continue;
                if (ServerPlayNetworking.canSend(viewer, MazeShiftPayload.TYPE)) {
                    ServerPlayNetworking.send(viewer, new MazeShiftPayload(BlockPos.containing((Position)this.bossLeapTarget), 48.0f, 1.35f, 14));
                }
                if (!ServerPlayNetworking.canSend(viewer, RagdollExplosionPayload.TYPE)) continue;
                ServerPlayNetworking.send(viewer, new RagdollExplosionPayload(this.bossLeapTarget, 5.5f));
            }
            this.scarArena(level, this.bossLeapTarget, 5);
            for (ServerPlayer victim : level.getEntitiesOfClass(ServerPlayer.class, new AABB(this.bossLeapTarget, this.bossLeapTarget).inflate(5.5))) {
                if (!victim.isAlive() || victim.isCreative() || victim.isSpectator()) continue;
                victim.hurt(this.damageSources().mobAttack((LivingEntity)this), 20.0f + (float)this.rage() * 0.3f);
                Vec3 away = victim.position().subtract(this.bossLeapTarget);
                Vec3 horizontal = new Vec3(away.x, 0.0, away.z);
                if (horizontal.lengthSqr() < 0.01) {
                    horizontal = Vec3.directionFromRotation((float)0.0f, (float)this.getYRot());
                }
                this.ragdollPlayer(victim, horizontal.normalize().scale(2.6).add(0.0, 1.05, 0.0), 1.65f, true);
            }
            level.sendParticles((ParticleOptions)ParticleTypes.EXPLOSION_EMITTER, this.bossLeapTarget.x, this.bossLeapTarget.y + 0.35, this.bossLeapTarget.z, 2, 1.5, 0.3, 1.5, 0.04);
            level.sendParticles((ParticleOptions)Asterion.DOOR_SMOKE, this.bossLeapTarget.x, this.bossLeapTarget.y + 0.2, this.bossLeapTarget.z, 52, 2.5, 0.55, 2.5, 0.075);
            this.playSound(SoundEvents.GENERIC_EXPLODE, 3.5f, 0.48f);
            this.playSound(SoundEvents.DEEPSLATE_BREAK, 3.5f, 0.42f);
        }
        if (this.bossAttackTicks >= 58) {
            this.finishBossAttack(48);
        }
    }

    private void tickWallShove(ServerLevel level, ServerPlayer player) {
        ServerPlayer serverPlayer;
        ServerPlayer target;
        Player found = this.wallComboTarget == null ? null : level.getPlayerByUUID(this.wallComboTarget);
        ServerPlayer serverPlayer2 = target = found instanceof ServerPlayer ? (serverPlayer = (ServerPlayer)found) : player;
        if (target == null || !target.isAlive() || target.isCreative() || target.isSpectator()) {
            this.finishBossAttack(34);
            return;
        }
        this.getLookControl().setLookAt((Entity)target, 18.0f, 10.0f);
        if (this.wallPinTicks > 0 && this.wallPinPoint != null) {
            Vec3 shove = this.wallPinPoint.subtract(target.position());
            target.move(MoverType.SELF, shove.length() > 0.8 ? shove.normalize().scale(0.8) : shove);
            target.teleportTo(target.getX(), target.getY(), target.getZ());
            target.setDeltaMovement(Vec3.ZERO);
            target.resetFallDistance();
            RagdollServerNetworking.forceAuthority(target, Vec3.ZERO);
            if (--this.wallPinTicks == 0) {
                this.throwWallImpact = null;
                this.finishBossAttack(44);
            }
            return;
        }
        double distance = this.distanceTo((Entity)target);
        if (!this.wallShoveHit && distance > 4.6) {
            if (this.bossAttackTicks % 3 == 0 || this.getNavigation().isDone()) {
                this.getNavigation().moveTo((Entity)target, 1.32 + (double)this.rage() * 0.018);
            }
            Vec3 pursuit = target.position().subtract(this.position());
            Vec3 horizontal = new Vec3(pursuit.x, 0.0, pursuit.z);
            if (this.getNavigation().isDone() && horizontal.lengthSqr() > 0.01) {
                this.setDeltaMovement(horizontal.normalize().scale(0.48 + (double)this.rage() * 0.012).add(0.0, this.getDeltaMovement().y, 0.0));
            }
            if ((this.bossAttackTicks & 3) == 0) {
                level.sendParticles((ParticleOptions)Asterion.RUMBLE_SMOKE, this.getX(), this.getY() + 0.1, this.getZ(), 7, 0.65, 0.08, 0.65, 0.04);
            }
        }
        Vec3 pinDestination = this.findWallPinPoint(level, target);
        if (!this.wallShoveHit && distance <= 5.4 && pinDestination != null && this.hasLineOfSight((Entity)target)) {
            this.wallShoveHit = true;
            this.wallPinPoint = pinDestination;
            this.wallPinTicks = 12;
            this.getNavigation().stop();
            Vec3 wallward = target.position().subtract(this.position()).multiply(1.0, 0.0, 1.0);
            if (wallward.lengthSqr() < 0.01) {
                wallward = target.position().subtract(this.position());
            }
            wallward = wallward.normalize();
            if (target.hurt(this.damageSources().mobAttack((LivingEntity)this), 10.0f)) {
                this.ragdollPlayer(target, wallward.scale(0.58).add(0.0, 0.16, 0.0), 1.25f, true);
            }
            level.sendParticles((ParticleOptions)ParticleTypes.EXPLOSION, target.getX(), target.getY() + 1.0, target.getZ(), 5, 0.7, 0.9, 0.7, 0.08);
            this.playSound(SoundEvents.RAVAGER_ATTACK, 3.4f, 0.4f);
        }
        if (this.wallPinTicks == 0 && this.wallShoveHit && this.bossAttackTicks >= 16 || this.bossAttackTicks >= 180) {
            this.throwWallImpact = null;
            this.wallComboTarget = null;
            this.wallComboWindow = 0;
            this.riposteTicks = this.wallShoveHit ? 32 : 46;
            this.finishBossAttack(this.wallShoveHit ? 44 : 36);
        }
    }

    private Vec3 findWallPinPoint(ServerLevel level, ServerPlayer target) {
        Vec3 away = target.position().subtract(this.position()).multiply(1.0, 0.0, 1.0).normalize();
        Vec3 center = target.position().add(0.0, (double)target.getBbHeight() * 0.5, 0.0);
        Vec3 best = null;
        double nearest = 25.0;
        for (Vec3 direction : new Vec3[]{away, new Vec3(1.0, 0.0, 0.0), new Vec3(-1.0, 0.0, 0.0), new Vec3(0.0, 0.0, 1.0), new Vec3(0.0, 0.0, -1.0)}) {
            Direction normal;
            Vec3 feet;
            double distance;
            BlockHitResult hit = level.clip(new ClipContext(center, center.add(direction.scale(4.0)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)target));
            if (hit.getType() != HitResult.Type.BLOCK || hit.getDirection().getAxis().isVertical() || !((distance = (feet = new Vec3(hit.getLocation().x + (double)(normal = hit.getDirection()).getStepX() * ((double)target.getBbWidth() * 0.5 + 0.04), target.getY(), hit.getLocation().z + (double)normal.getStepZ() * ((double)target.getBbWidth() * 0.5 + 0.04))).distanceToSqr(target.position())) < nearest) || level.getBlockCollisions((Entity)target, target.getBoundingBox().move(feet.subtract(target.position())).deflate(0.01)).iterator().hasNext()) continue;
            nearest = distance;
            best = feet;
        }
        return best;
    }

    private void tickRedLightningCharge(ServerLevel level, ServerPlayer player) {
        if (this.bossAttackTicks < 30) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.12, 1.0, 0.12));
            if ((this.bossAttackTicks & 3) == 0) {
                level.sendParticles((ParticleOptions)ParticleTypes.REVERSE_PORTAL, this.getX(), this.getY() + (double)this.getBbHeight() * 0.52, this.getZ(), 12, 0.9, 1.5, 0.9, 0.08);
            }
            return;
        }
        if (!this.lightningStrikeResolved) {
            this.lightningStrikeResolved = true;
            for (ServerPlayer victim : level.getEntitiesOfClass(ServerPlayer.class, new AABB(this.lightningStrikeTarget, this.lightningStrikeTarget).inflate(3.25, 2.0, 3.25))) {
                if (!victim.hurt(this.damageSources().lightningBolt(), 10.0f)) continue;
                Vec3 away = victim.position().subtract(this.lightningStrikeTarget);
                Vec3 horizontal = new Vec3(away.x, 0.0, away.z);
                if (horizontal.lengthSqr() < 0.01) {
                    horizontal = new Vec3(0.0, 0.0, 1.0);
                }
                this.ragdollPlayer(victim, horizontal.normalize().scale(1.35).add(0.0, 0.78, 0.0), 1.35f);
            }
            level.sendParticles((ParticleOptions)ParticleTypes.ELECTRIC_SPARK, this.lightningStrikeTarget.x, this.lightningStrikeTarget.y + 0.2, this.lightningStrikeTarget.z, 34, 2.2, 0.35, 2.2, 0.18);
        }
        if (this.bossAttackTicks <= 38) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.12, 1.0, 0.12));
            return;
        }
        if (this.bossAttackTicks <= 68) {
            double speed = 1.04 + (double)this.rage() * 0.012;
            this.setDeltaMovement(this.bossChargeDirection.x * speed, this.getDeltaMovement().y, this.bossChargeDirection.z * speed);
            AABB impact = this.getBoundingBox().expandTowards(this.bossChargeDirection.scale(2.2)).inflate(0.55, 0.35, 0.55);
            this.clearCombatObstacle(level, impact);
            int smashed = this.breakCombatWall(level, impact, this);
            if (smashed > 0) {
                this.setDeltaMovement(Vec3.ZERO);
                this.resetFallDistance();
                this.scarArena(level, this.position(), 5);
                level.sendParticles((ParticleOptions)ParticleTypes.EXPLOSION, this.getX(), this.getY() + 1.0, this.getZ(), 7, 1.2, 1.1, 1.2, 0.08);
                this.riposteTicks = 34;
                this.finishBossAttack(54);
                return;
            }
            if (this.horizontalCollision) {
                this.playSound(Asterion.MINOTAUR_CHARGE_HIT_WALL, 3.0f, 1.0f);
                this.setDeltaMovement(Vec3.ZERO);
                this.resetFallDistance();
                this.riposteTicks = 36;
                this.finishBossAttack(54);
                return;
            }
            if (this.hitChargePlayers(level, impact, 20.0f, this.bossChargeDirection.scale(3.2).add(0.0, 0.72, 0.0), 1.6f)) {
                this.attackCooldown = 24;
            }
        }
        if (this.bossAttackTicks >= 78) {
            this.riposteTicks = 38;
            this.finishBossAttack(32);
        }
    }

    private void breakEntanglingCobwebs(ServerLevel level) {
        if (this.behaviorPhase() == BehaviorPhase.BOSS || (this.tickCount & 1) != 0) {
            return;
        }
        AABB body = this.getBoundingBox().inflate(0.18, 0.1, 0.18);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int broken = 0;
        for (int x = Mth.floor((double)body.minX); x <= Mth.floor((double)body.maxX) && broken < 10; ++x) {
            for (int y = Mth.floor((double)body.minY); y <= Mth.floor((double)body.maxY) && broken < 10; ++y) {
                for (int z = Mth.floor((double)body.minZ); z <= Mth.floor((double)body.maxZ) && broken < 10; ++z) {
                    cursor.set(x, y, z);
                    if (!level.getBlockState((BlockPos)cursor).is(Blocks.COBWEB)) continue;
                    level.destroyBlock((BlockPos)cursor, false, (Entity)this, 512);
                    level.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, Blocks.COBWEB.defaultBlockState()), (double)x + 0.5, (double)y + 0.5, (double)z + 0.5, 7, 0.35, 0.35, 0.35, 0.06);
                    ++broken;
                }
            }
        }
        if (broken > 0) {
            this.playSound(SoundEvents.SHEEP_SHEAR, 1.3f, 0.62f);
            Vec3 velocity = this.getDeltaMovement();
            if (velocity.horizontalDistanceSqr() < 0.04 && this.bossChargeDirection.horizontalDistanceSqr() > 0.01) {
                this.setDeltaMovement(this.bossChargeDirection.scale(0.42).add(0.0, velocity.y, 0.0));
            }
        }
    }

    private void performCleave(ServerLevel level) {
        this.swing(InteractionHand.MAIN_HAND);
        Vec3 facing = this.getLookAngle();
        for (ServerPlayer victim : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(6.0))) {
            Vec3 delta = victim.position().subtract(this.position());
            Vec3 horizontal = new Vec3(delta.x, 0.0, delta.z);
            if (!(horizontal.lengthSqr() > 0.01)) continue;
            Vec3 vec3 = new Vec3(facing.x, 0.0, facing.z);
            if (!(horizontal.normalize().dot(vec3.normalize()) > -0.05)) continue;
            victim.hurt(this.damageSources().mobAttack((LivingEntity)this), 14.0f);
            Vec3 forward = new Vec3(facing.x, 0.0, facing.z).normalize();
            Vec3 right = new Vec3(-forward.z, 0.0, forward.x);
            this.ragdollPlayer(victim, right.scale(2.55).add(0.0, 0.52, 0.0), 1.18f);
        }
        this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.4f, 0.45f);
    }

    private void performAxeChop(ServerLevel level) {
        Vec3 forward = this.bossChargeDirection;
        Vec3 right = new Vec3(-forward.z, 0.0, forward.x);
        for (ServerPlayer victim : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(9.0))) {
            Vec3 delta = victim.position().subtract(this.position());
            double along = delta.dot(forward);
            double across = delta.dot(right);
            if (along < 0.0 || along > 8.0 || Math.abs(across) > 1.4 || Math.abs(delta.y) > 3.5 || !this.hasLineOfSight((Entity)victim) || !victim.hurt(this.damageSources().mobAttack((LivingEntity)this), 18.0f)) continue;
            this.ragdollPlayer(victim, forward.scale(1.2).add(0.0, 0.28, 0.0), 1.15f);
        }
        Vec3 impact = this.position().add(forward.scale(5.5));
        level.sendParticles((ParticleOptions)Asterion.RUMBLE_SMOKE, impact.x, this.getY() + 0.12, impact.z, 20, 0.65, 0.12, 0.65, 0.07);
        this.broadcastMinotaurImpact(level, new Vec3(impact.x, this.getY() + 0.12, impact.z), 26.0f, 1.08f, 14);
        this.playSound(SoundEvents.ANVIL_LAND, 2.2f, 0.55f);
        this.swing(InteractionHand.MAIN_HAND);
    }

    private void performGroundSlam(ServerLevel level) {
        this.scarArena(level, this.position(), 7);
        double arenaRadius = Math.sqrt(this.getX() * this.getX() + this.getZ() * this.getZ());
        if (arenaRadius > 25.0) {
            Vec3 outward = new Vec3(this.getX(), 0.0, this.getZ()).normalize();
            AABB wallImpact = this.getBoundingBox().expandTowards(outward.scale(5.5)).inflate(3.2, 1.8, 3.2);
            int broken = this.breakCombatWall(level, wallImpact, this);
            if (broken > 0) {
                level.sendParticles((ParticleOptions)ParticleTypes.EXPLOSION, wallImpact.getCenter().x, this.getY() + 2.0, wallImpact.getCenter().z, Math.min(12, 3 + broken / 12), 1.8, 1.7, 1.8, 0.06);
            }
        }
        level.sendParticles((ParticleOptions)ParticleTypes.EXPLOSION, this.getX(), this.getY() + 0.2, this.getZ(), 14, 3.5, 0.25, 3.5, 0.02);
        level.sendParticles((ParticleOptions)ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 0.15, this.getZ(), 45, 5.0, 0.2, 5.0, 0.04);
        this.broadcastMinotaurImpact(level, new Vec3(this.getX(), this.getY() + 0.15, this.getZ()), 36.0f, 1.48f, 20);
        for (ServerPlayer victim : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(8.0))) {
            Vec3 away = victim.position().subtract(this.position());
            victim.hurt(this.damageSources().mobAttack((LivingEntity)this), 12.0f);
            Vec3 horizontal = new Vec3(away.x, 0.0, away.z).normalize();
            this.ragdollPlayer(victim, horizontal.scale(1.35).add(0.0, 1.0, 0.0), 1.2f);
        }
        this.playSound(SoundEvents.GENERIC_EXPLODE, 2.8f, 0.48f);
    }

    private void beginCollapse(ServerLevel level) {
        this.setBossStage(BossStage.COLLAPSE);
        this.collapseTicks = 0;
        this.getEntityData().set(DATA_WEAPON_SWAP, 0);
        this.setBossAttack(BossAttack.NONE);
        this.setAggressive(false);
        this.getNavigation().stop();
        this.setDeltaMovement(Vec3.ZERO);
        this.collapseAnchor = this.combatPoint(this.position());
        this.noPhysics = false;
        this.playRoar(4.0f, 0.82f, 1.25f);
        level.sendParticles((ParticleOptions)ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + (double)this.getBbHeight() * 0.5, this.getZ(), 60, 2.0, 2.5, 2.0, 0.035);
        RoofCollapsePayload cinematic = new RoofCollapsePayload(this.collapseAnchor, 168);
        for (ServerPlayer viewer : level.players()) {
            if (!BossArenaEncounter.isParticipant(viewer) || !ServerPlayNetworking.canSend(viewer, RoofCollapsePayload.TYPE)) continue;
            ServerPlayNetworking.send(viewer, cinematic);
        }
    }

    private void tickCollapse(ServerLevel level, ServerPlayer player) {
        ++this.collapseTicks;
        this.getEntityData().set(DATA_BOSS_ATTACK_TICKS, this.collapseTicks);
        this.getNavigation().stop();
        this.setDeltaMovement(this.getDeltaMovement().multiply(0.1, 1.0, 0.1));
        if (this.collapseTicks >= 30 && this.collapseTicks < 168) {
            this.setPos(this.collapseAnchor.x, this.collapseAnchor.y, this.collapseAnchor.z);
            this.setDeltaMovement(Vec3.ZERO);
        }
        if (this.collapseTicks % 4 == 0) {
            level.sendParticles((ParticleOptions)Asterion.DOOR_SMOKE, this.getX(), this.getY() + 0.6, this.getZ(), this.collapseTicks >= 118 ? 14 : 5, 2.7, 0.35, 2.7, this.collapseTicks >= 118 ? 0.1 : 0.025);
        }
        if (this.collapseTicks <= 30 && this.collapseTicks % 5 == 0) {
            MazeShiftPayload rumble = new MazeShiftPayload(this.blockPosition(), 72.0f, 0.65f + (float)this.collapseTicks / 18.0f, 14);
            for (ServerPlayer viewer : level.players()) {
                if (!ServerPlayNetworking.canSend(viewer, MazeShiftPayload.TYPE)) continue;
                ServerPlayNetworking.send(viewer, rumble);
            }
            level.sendParticles((ParticleOptions)Asterion.RUMBLE_SMOKE, this.getX(), this.getY() + 0.1, this.getZ(), 18 + this.collapseTicks, 5.5, 0.2, 5.5, 0.045);
            this.playSound(SoundEvents.RAVAGER_STEP, 2.4f + (float)this.collapseTicks * 0.04f, 0.46f - (float)this.collapseTicks * 0.004f);
        }
        if (this.collapseTicks == 30) {
            MazeShiftPayload rupture = new MazeShiftPayload(this.blockPosition(), 160.0f, 4.8f, 28);
            for (ServerPlayer viewer : level.players()) {
                if (!ServerPlayNetworking.canSend(viewer, MazeShiftPayload.TYPE)) continue;
                ServerPlayNetworking.send(viewer, rupture);
            }
            this.playSound(SoundEvents.GENERIC_EXPLODE, 4.5f, 0.34f);
        }
        if (this.collapseTicks >= 34 && this.collapseTicks <= 136 && (this.collapseTicks - 34) % 3 == 0) {
            WorldGenerator.collapseBossRoofRing(level, this.combatCenter(), (this.collapseTicks - 34) / 3);
        }
        if (this.collapseTicks >= 36 && this.collapseTicks <= 108 && this.collapseTicks % 12 == 0) {
            float force = 1.4f + (float)(this.collapseTicks - 36) / 72.0f * 2.2f;
            this.broadcastMinotaurImpact(level, this.collapseAnchor.add(0.0, 28.0, 0.0), 110.0f, force, 18);
            level.sendParticles((ParticleOptions)Asterion.RUMBLE_SMOKE, this.collapseAnchor.x, 94.0, this.collapseAnchor.z, 34 + this.collapseTicks / 3, 18.0, 1.5, 18.0, 0.065);
            this.playSound(SoundEvents.DEEPSLATE_BREAK, 3.5f, 0.42f + level.getRandom().nextFloat() * 0.12f);
        }
        if (this.collapseTicks == 74) {
            this.noPhysics = false;
            WorldGenerator.buryBossInRubble(level, this.position());
            this.playSound(SoundEvents.GENERIC_EXPLODE, 3.2f, 0.42f);
        }
        if (this.collapseTicks >= 118 && this.collapseTicks <= 138 && this.collapseTicks % 4 == 2) {
            level.sendParticles((ParticleOptions)Asterion.GREEK_FIRE, this.getX(), this.getY() + 1.2, this.getZ(), 12, 1.4, 0.6, 1.4, 0.04);
            if (this.collapseTicks == 118) {
                this.playSound(SoundEvents.WARDEN_HEARTBEAT, 3.0f, 0.65f);
            }
        }
        if (this.collapseTicks == 138) {
            WorldGenerator.explodeBossRubble(level, this.position());
            this.noPhysics = false;
            level.sendParticles((ParticleOptions)ParticleTypes.EXPLOSION_EMITTER, this.getX(), this.getY() + 1.5, this.getZ(), 7, 3.5, 2.0, 3.5, 0.1);
            for (ServerPlayer victim : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(15.0))) {
                Vec3 away = victim.position().subtract(this.position());
                Vec3 impulse = new Vec3(away.x, 0.0, away.z).normalize().scale(2.2).add(0.0, 0.85, 0.0);
                this.ragdollPlayer(victim, impulse, 1.45f);
            }
            this.playSound(SoundEvents.GENERIC_EXPLODE, 4.0f, 0.38f);
        }
        if (this.collapseTicks >= 168) {
            Vec3 safe = this.combatPoint(this.collapseAnchor);
            this.setPos(safe.x, safe.y, safe.z);
            this.setDeltaMovement(Vec3.ZERO);
            this.resetFallDistance();
            this.setBossStage(BossStage.EXTREME);
            this.interruptRegeneration();
            this.getEntityData().set(DATA_BOSS_ATTACK_TICKS, 0);
            this.bossAttackCooldown = 25;
            this.setAggressive(true);
            this.setRage(12);
            this.updateChaseSpeed();
            this.setHealth(this.getMaxHealth());
            this.playSound(SoundEvents.RAVAGER_STEP, 3.0f, 0.45f);
            level.sendParticles((ParticleOptions)Asterion.GREEK_FIRE, this.getX(), this.getY() + (double)this.getBbHeight() * 0.45, this.getZ(), 80, 1.4, 2.2, 1.4, 0.08);
        }
    }

    private void tickLeapAttack(ServerLevel level, ServerPlayer player) {
        this.getNavigation().stop();
        if (this.leapImpactTick >= 0) {
            this.tickLeapShockwave(level);
            return;
        }
        if (this.bossAttackTicks < 16) {
            this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
            this.getLookControl().setLookAt((Entity)player, 12.0f, 8.0f);
            return;
        }
        if (this.bossAttackTicks == 16) {
            Vec3 lead = player.getDeltaMovement().multiply(1.0, 0.0, 1.0).scale(4.0);
            if (lead.lengthSqr() > 4.0) {
                lead = lead.normalize().scale(2.0);
            }
            this.leapPlan = MinotaurLeapPlan.find(level, this, player.position().add(lead));
            if (this.leapPlan == null) {
                this.obstacleLeapRetryTick = this.tickCount + 60;
                this.finishBossAttack(18);
                return;
            }
            this.bossLeapTarget = this.leapPlan.landing();
            this.leapFlightTick = 0;
            this.bossWasAirborne = true;
            this.setOnGround(false);
            this.armHeavyJump();
            this.sendBossTelegraph(level, this.bossLeapTarget, Vec3.ZERO, 7.5f, this.leapPlan.ticks(), 1);
            this.playSound(SoundEvents.GOAT_LONG_JUMP, 2.8f, 0.62f);
        }
        if (this.bossWasAirborne && this.leapFlightTick > 2 && this.onGround()) {
            this.bossWasAirborne = false;
            this.leapPlan = null;
            this.leapImpactTick = this.bossAttackTicks;
            this.getEntityData().set(DATA_LEAP_LANDING, this.bossAttackTicks);
            this.leapImpactOrigin = this.position();
            this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
            this.performLeapImpact(level);
            return;
        }
        if (this.leapPlan != null) {
            if (this.horizontalCollision && this.leapFlightTick > 1) {
                this.leapPlan = null;
                this.setDeltaMovement(0.0, Math.min(0.0, this.getDeltaMovement().y), 0.0);
            } else if (this.leapFlightTick < this.leapPlan.ticks()) {
                Vec3 next = this.leapPlan.point(++this.leapFlightTick);
                this.setDeltaMovement(next.subtract(this.position()));
                this.resetFallDistance();
                this.hurtMarked = true;
            } else {
                this.setDeltaMovement(0.0, Math.min(-0.08, this.getDeltaMovement().y), 0.0);
            }
        }
        if (this.getBoundingBox().inflate(0.65).intersects(player.getBoundingBox()) && this.attackCooldown <= 0) {
            player.hurt(this.damageSources().mobAttack((LivingEntity)this), 15.0f);
            Vec3 direction = player.position().subtract(this.position()).normalize();
            this.ragdollPlayer(player, direction.scale(3.0).add(0.0, 1.15, 0.0), 1.55f);
            this.scheduleWallCombo(player, 120);
            this.scheduleAirCatch(player, 34);
            this.attackCooldown = 24;
        }
        if (this.bossAttackTicks >= 90) {
            this.leapPlan = null;
            this.finishBossAttack(35);
        }
    }

    private void performLeapImpact(ServerLevel level) {
        this.scarArena(level, this.position(), 9);
        level.sendParticles((ParticleOptions)Asterion.DOOR_DUST, this.getX(), this.getY() + 0.18, this.getZ(), 45, 2.2, 0.15, 2.2, 0.065);
        level.sendParticles((ParticleOptions)Asterion.DOOR_SMOKE, this.getX(), this.getY() + 0.4, this.getZ(), 18, 1.7, 0.2, 1.7, 0.04);
        this.broadcastMinotaurImpact(level, this.position(), 32.0f, 1.6f, 16);
        for (ServerPlayer viewer : level.players()) {
            if (!ServerPlayNetworking.canSend(viewer, RagdollExplosionPayload.TYPE)) continue;
            ServerPlayNetworking.send(viewer, new RagdollExplosionPayload(this.position(), 9.0f));
        }
        this.sendBossTelegraph(level, this.position(), Vec3.ZERO, 17.5f, 26, 1);
        for (ServerPlayer victim : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(3.6))) {
            if (!victim.isAlive() || victim.isCreative() || victim.isSpectator()) continue;
            Vec3 away = victim.position().subtract(this.position());
            double distance = new Vec3(away.x, 0.0, away.z).length();
            double power = Mth.clamp((double)(1.0 - distance / 18.0), (double)0.0, (double)1.0);
            Vec3 direction = new Vec3(away.x, 0.0, away.z);
            if (direction.lengthSqr() < 0.01) {
                direction = Vec3.directionFromRotation((float)0.0f, (float)this.getYRot());
            }
            this.leapShockwaveHits.add(victim.getUUID());
            if (!victim.hurt(this.damageSources().mobAttack((LivingEntity)this), (float)Mth.lerp((double)power, (double)3.0, (double)15.0))) continue;
            this.ragdollPlayer(victim, direction.normalize().scale(Mth.lerp((double)power, (double)1.0, (double)3.0)).add(0.0, Mth.lerp((double)power, (double)0.82, (double)1.22), 0.0), 1.5f, true);
            this.scheduleWallCombo(victim, 120);
            this.scheduleAirCatch(victim, 34);
        }
        this.playSound(Asterion.MINOTAUR_LAND_SLAM, 3.2f, 1.0f);
    }

    private void tickLeapShockwave(ServerLevel level) {
        this.setDeltaMovement(this.getDeltaMovement().multiply(0.04, 1.0, 0.04));
        int elapsed = this.bossAttackTicks - this.leapImpactTick;
        double radius = 1.4 + (double)Math.min(elapsed, 23) * 0.72;
        int points = Math.max(24, Mth.ceil((double)(radius * 4.2)));
        for (int point = 0; point < points; ++point) {
            double angle = (float)Math.PI * 2 * (float)point / (float)points;
            double x = this.leapImpactOrigin.x + Math.cos(angle) * radius;
            double z = this.leapImpactOrigin.z + Math.sin(angle) * radius;
            level.sendParticles((ParticleOptions)Asterion.RUMBLE_SMOKE, x, this.leapImpactOrigin.y + 0.12, z, 1, 0.08, 0.03, 0.08, 0.025);
            if ((point & 3) != 0) continue;
            level.sendParticles((ParticleOptions)ParticleTypes.ELECTRIC_SPARK, x, this.leapImpactOrigin.y + 0.18, z, 1, 0.05, 0.02, 0.05, 0.02);
        }
        for (ServerPlayer victim : level.players()) {
            boolean jumpedClear;
            if (!victim.isAlive() || victim.isCreative() || victim.isSpectator() || this.leapShockwaveHits.contains(victim.getUUID())) continue;
            Vec3 away = victim.position().subtract(this.leapImpactOrigin);
            double horizontal = new Vec3(away.x, 0.0, away.z).length();
            if (Math.abs(horizontal - radius) > 1.05) continue;
            boolean bl = jumpedClear = !victim.onGround() && (victim.getY() > this.leapImpactOrigin.y + 0.62 || victim.getDeltaMovement().y > 0.075);
            if (jumpedClear) continue;
            this.leapShockwaveHits.add(victim.getUUID());
            Vec3 direction = new Vec3(away.x, 0.0, away.z);
            if (direction.lengthSqr() < 0.01) {
                direction = Vec3.directionFromRotation((float)0.0f, (float)this.getYRot());
            }
            double power = Mth.clamp((double)(1.0 - horizontal / 18.0), (double)0.0, (double)1.0);
            float damage = (float)Mth.lerp((double)power, (double)3.0, (double)15.0);
            double knockback = Mth.lerp((double)power, (double)1.0, (double)3.0);
            double lift = Mth.lerp((double)power, (double)0.82, (double)1.22);
            if (!victim.hurt(this.damageSources().mobAttack((LivingEntity)this), damage)) continue;
            this.ragdollPlayer(victim, direction.normalize().scale(knockback).add(0.0, lift, 0.0), 1.35f + (float)power * 0.25f, true);
            this.scheduleWallCombo(victim, 120);
            this.scheduleAirCatch(victim, 34);
        }
        if (elapsed >= 23) {
            this.riposteTicks = 56;
            this.finishBossAttack(32);
        }
    }

    private void performSwordArc(ServerLevel level, float damage, double force) {
        WeaponScars.arc(level, this.position(), this.getYHeadRot(), 5.5);
        WeaponScars.wallSlash(level, (Entity)this, this.getYHeadRot(), force > 1.8 ? -0.55f : 0.55f);
        this.swing(InteractionHand.MAIN_HAND);
        this.playSound(Asterion.MINOTAUR_SWORD_SWING, 2.2f, 0.95f + this.random.nextFloat() * 0.1f);
        Vec3 facing = Vec3.directionFromRotation((float)this.getXRot(), (float)this.getYHeadRot());
        for (ServerPlayer victim : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(7.0))) {
            Vec3 delta = victim.position().subtract(this.position());
            Vec3 horizontal = new Vec3(delta.x, 0.0, delta.z);
            if (horizontal.lengthSqr() < 0.01 || horizontal.normalize().dot(new Vec3(facing.x, 0.0, facing.z).normalize()) < 0.1 || !victim.hurt(this.damageSources().mobAttack((LivingEntity)this), damage)) continue;
            this.ragdollPlayer(victim, horizontal.normalize().scale(force).add(0.0, 0.48, 0.0), MinotaurEntity.strikeRagdollForce(force), true);
        }
        level.sendParticles((ParticleOptions)ParticleTypes.SWEEP_ATTACK, this.getX() + facing.x * 2.0, this.getY() + (double)this.getBbHeight() * 0.5, this.getZ() + facing.z * 2.0, 5, 1.4, 1.0, 1.4, 0.0);
        this.broadcastMinotaurImpact(level, this.position().add(facing.scale(2.2)), 18.0f, force > 1.8 ? 0.72f : 0.48f, 7);
    }

    private static float strikeRagdollForce(double force) {
        return force > 1.8 ? 1.55f : 1.3f;
    }

    private void performSpin(ServerLevel level) {
        this.scarArena(level, this.position(), 5);
        for (ServerPlayer victim : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(6.5))) {
            Vec3 away = victim.position().subtract(this.position());
            if (!victim.hurt(this.damageSources().mobAttack((LivingEntity)this), 13.0f)) continue;
            this.ragdollPlayer(victim, new Vec3(away.x, 0.0, away.z).normalize().scale(2.1).add(0.0, 0.45, 0.0), 1.3f);
        }
        level.sendParticles((ParticleOptions)ParticleTypes.SWEEP_ATTACK, this.getX(), this.getY() + (double)this.getBbHeight() * 0.48, this.getZ(), 10, 2.8, 0.7, 2.8, 0.0);
    }

    private void tickGrabAttack(ServerLevel level, ServerPlayer player) {
        ServerPlayer serverPlayer;
        ServerPlayer grabbed;
        if (this.grabbedPlayer == null && this.bossAttackTicks >= 8 && this.bossAttackTicks <= 15 && this.canCatchPlayer(player) && this.hasLineOfSight((Entity)player)) {
            this.grabbedPlayer = player.getUUID();
            player.stopRiding();
            this.getEntityData().set(DATA_HELD_PLAYER, player.getId());
            this.lockReachTo((Entity)player);
        }
        Player foundGrabbed = this.grabbedPlayer == null ? null : level.getPlayerByUUID(this.grabbedPlayer);
        ServerPlayer serverPlayer2 = grabbed = foundGrabbed instanceof ServerPlayer ? (serverPlayer = (ServerPlayer)foundGrabbed) : null;
        if ((grabbed == null || !grabbed.isAlive() || grabbed.isSpectator()) && this.bossAttackTicks >= 15) {
            this.getEntityData().set(DATA_GRAB_TARGET_ID, -1);
            this.finishBossAttack(48);
            return;
        }
        if (grabbed != null && this.bossAttackTicks >= 8 && this.bossAttackTicks < 48) {
            float hold = Mth.clamp((float)((float)(this.bossAttackTicks - 11) / 37.0f), (float)0.0f, (float)1.0f);
            double windup = Math.sin((double)hold * Math.PI);
            double sweep = Math.sin((double)hold * Math.PI * 2.0) * (0.45 + windup * 0.72);
            double lift = windup * (double)this.getBbHeight() * (this.grabThrowStyle == GrabThrowStyle.SKY ? 0.22 : 0.11);
            Vec3 hand = this.reachHandPosition((Entity)grabbed, 0.1 + windup * 0.18, sweep * 0.42, lift);
            MinotaurEntity.placePlayerInHand(grabbed, hand);
            grabbed.setYRot(this.getYRot() + 180.0f + (float)(sweep * 14.0));
            grabbed.setXRot(Mth.lerp((float)0.28f, (float)grabbed.getXRot(), (float)(-12.0f - hold * 18.0f)));
            grabbed.setDeltaMovement(Vec3.ZERO);
            grabbed.resetFallDistance();
            if ((this.bossAttackTicks & 3) == 0) {
                level.sendParticles((ParticleOptions)ParticleTypes.LARGE_SMOKE, hand.x, hand.y, hand.z, 3, 0.35, 0.5, 0.35, 0.02);
            }
        }
        if (grabbed != null && this.bossAttackTicks == 48) {
            Vec3 center = this.combatCenter();
            Vec3 away = grabbed.position().subtract(this.position());
            Vec3 horizontal = new Vec3(away.x, 0.0, away.z);
            if (horizontal.lengthSqr() < 0.04) {
                horizontal = center.subtract(this.position());
            }
            if ((horizontal = new Vec3(horizontal.x, 0.0, horizontal.z).normalize()).lengthSqr() < 0.01) {
                horizontal = Vec3.directionFromRotation((float)0.0f, (float)this.getYRot());
            }
            double throwPower = 5.4 + this.random.nextDouble() * 1.5;
            Vec3 impulse = horizontal.scale(throwPower).add(0.0, 1.25, 0.0);
            this.getEntityData().set(DATA_HELD_PLAYER, -1);
            grabbed.hurt(this.damageSources().mobAttack((LivingEntity)this), 10.0f);
            RagdollServerNetworking.suppressThrowFallDamage(grabbed, 120);
            this.ragdollPlayer(grabbed, impulse, 1.85f, true);
            this.thrownPlayer = grabbed.getUUID();
            this.grapplePull = false;
            this.hornKnockback = false;
            this.throwWallImpact = null;
            this.throwVelocity = impulse;
            this.throwFlightTicks = 0;
            this.scheduleWallCombo(grabbed, 150);
            this.throwPursuitPending = true;
            level.sendParticles((ParticleOptions)ParticleTypes.EXPLOSION, grabbed.getX(), grabbed.getY() + 0.8, grabbed.getZ(), 4, 0.65, 0.8, 0.65, 0.025);
            this.playSound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 3.0f, 0.46f);
            this.grabbedPlayer = null;
            this.getEntityData().set(DATA_GRAB_TARGET_ID, -1);
        }
        if (this.bossAttackTicks >= 72) {
            this.grabbedPlayer = null;
            this.getEntityData().set(DATA_GRAB_TARGET_ID, -1);
            this.riposteTicks = 38;
            this.finishBossAttack(50);
        }
    }

    private double bossImpactY(ServerPlayer player) {
        return Math.max(this.combatCenter().y, player.getY());
    }

    private void ragdollPlayer(ServerPlayer player, Vec3 impulse, float force) {
        this.ragdollPlayer(player, impulse, force, false);
    }

    private void ragdollPlayer(ServerPlayer player, Vec3 impulse, float force, boolean guaranteed) {
        if (this.corridorChargeTicks > 0 || this.bossAttack == BossAttack.CHARGE || this.bossAttack == BossAttack.HORN_RAM || this.bossAttack == BossAttack.STAMPEDE) {
            this.level().playSound(null, player.getX(), player.getY(), player.getZ(), Asterion.MINOTAUR_CHARGE_HIT_PLAYER, SoundSource.HOSTILE, 2.5f, 1.0f);
        }
        player.setDeltaMovement(impulse);
        player.hurtMarked = true;
        player.resetFallDistance();
        RagdollServerNetworking.markRagdolled(player, 86);
        if (ServerPlayNetworking.canSend(player, RagdollImpulsePayload.TYPE)) {
            ServerPlayNetworking.send(player, new RagdollImpulsePayload(this.position(), impulse, force));
        }
        if (ServerPlayNetworking.canSend(player, DazePayload.TYPE)) {
            ServerPlayNetworking.send(player, new DazePayload(82, Mth.clamp((int)(2 + Mth.ceil((float)(force * 1.45f))), (int)3, (int)6)));
        }
    }

    public void withdrawParticipant(ServerPlayer player) {
        if (player.getUUID().equals(this.grabbedPlayer) || player.getId() == ((Integer)this.getEntityData().get(DATA_HELD_PLAYER)).intValue() || this.getTarget() == player) {
            this.finishBossAttack(80);
            this.grabbedPlayer = null;
            this.setTarget(null);
            this.getNavigation().stop();
        }
    }

    private boolean hitChargePlayers(ServerLevel level, AABB impact, float damage, Vec3 impulse, float force) {
        boolean hit = false;
        for (ServerPlayer victim : level.getEntitiesOfClass(ServerPlayer.class, impact)) {
            if (!victim.isAlive() || victim.isCreative() || victim.isSpectator() || !this.chargeHits.add(victim.getUUID())) continue;
            victim.hurt(this.damageSources().mobAttack((LivingEntity)this), damage);
            if (victim.isAlive()) {
                this.ragdollPlayer(victim, impulse, force, true);
            }
            hit = true;
        }
        return hit;
    }

    private void finishBossAttack(int cooldown) {
        Level level;
        this.ringNext = null;
        this.chargeHits.clear();
        this.leapPlan = null;
        this.getEntityData().set(DATA_WEAPON_SWAP, 0);
        if (MinotaurEntity.attackWeapon(this.bossAttack) != 0 && this.bossAttack != BossAttack.AXE_THROW) {
            this.weaponUsesRemaining = Math.max(0, this.weaponUsesRemaining - 1);
        }
        this.getEntityData().set(DATA_HELD_PLAYER, -1);
        this.wallPinTicks = 0;
        this.wallPinPoint = null;
        if (this.bossAttack == BossAttack.FIRE_RINGS && (level = this.level()) instanceof ServerLevel) {
            ServerLevel level2 = (ServerLevel)level;
            this.clearBossFire(level2);
        }
        if (this.bossAttack == BossAttack.CHAIN_GRAPPLE) {
            this.chainGrappleTarget = null;
            this.getEntityData().set(DATA_REACH_ARM, 0);
            this.getEntityData().set(DATA_GRAB_TARGET_ID, -1);
            this.clearLockedReach();
        }
        if (this.bossAttack == BossAttack.GREEK_FIRE_LASER) {
            this.setGlowingTag(false);
        }
        if (this.bossAttack == BossAttack.PUNCH_COMBO || this.bossAttack == BossAttack.PUNCH_SINGLE) {
            this.punchComboTarget = null;
            this.punchComboFromChain = false;
            this.punchStrikeMask = 0;
            this.getEntityData().set(DATA_GRAB_TARGET_ID, -1);
        }
        if (this.bossAttack == BossAttack.LEAP) {
            this.leapImpactTick = -1;
            this.leapImpactOrigin = Vec3.ZERO;
            this.leapShockwaveHits.clear();
        }
        if (this.bossAttack == BossAttack.RAGDOLL_STOMP) {
            this.stompTarget = null;
            this.stompTargetPosition = Vec3.ZERO;
            this.stompWasAirborne = false;
        }
        if (this.bossAttack == BossAttack.ARROW_RETURN) {
            this.arrowReturnTarget = null;
        }
        if (this.bossAttack == BossAttack.CHARGE) {
            this.getEntityData().set(DATA_CHARGE_WINDUP, 50);
            this.bossChargeTargetsPillar = false;
        }
        if (this.bossAttack == BossAttack.RED_LIGHTNING_CHARGE) {
            this.lightningStrikeTarget = Vec3.ZERO;
            this.lightningStrikeResolved = false;
        }
        if (this.bossAttack == BossAttack.GRAB) {
            this.grabbedPlayer = null;
            this.getEntityData().set(DATA_GRAB_TARGET_ID, -1);
            this.getEntityData().set(DATA_REACH_ARM, 0);
            this.clearLockedReach();
        }
        if (this.bossAttack == BossAttack.WALL_SHOVE) {
            this.wallComboTarget = null;
            this.wallComboWindow = 0;
            this.wallShoveHit = false;
        }
        this.setBossAttack(BossAttack.NONE);
        int minimumRecovery = Math.max(16, (this.bossStage == BossStage.EXTREME ? 27 : 23) - this.rage());
        this.bossAttackCooldown = Math.max(minimumRecovery, cooldown + 6 - this.rage() / 3 - Math.min(8, (this.bossPartySize - 1) * 3));
        this.bossAttackCooldown = Math.max(8, (int)Math.ceil((double)this.bossAttackCooldown * this.rageCooldownMultiplier() * (this.behaviorPhase() == BehaviorPhase.BOSS ? 0.35 + 0.65 * (double)this.combatBraziers / 4.0 : 1.0)));
        this.bossAttackTicks = 0;
        this.getEntityData().set(DATA_BOSS_ATTACK_TICKS, 0);
    }

    private void syncBossPartyScaling(ServerLevel level, boolean initial) {
        this.gearPressure = 0.0f;
        for (ServerPlayer fighter : level.players()) {
            if (!fighter.isAlive() || fighter.isCreative() || fighter.isSpectator() || !(fighter.distanceToSqr((Entity)this) < 4096.0)) continue;
            this.gearPressure = Math.max(this.gearPressure, MinotaurEntity.gearPressure((Player)fighter));
        }
        int players = (int)level.players().stream().filter(player -> player.isAlive() && !player.isCreative() && !player.isSpectator() && (BossArenaEncounter.isSealed(level) ? BossArenaEncounter.isActiveFighter(player) : WorldGenerator.isInsideBossArena(player.position()))).count();
        this.bossPartySize = players = Mth.clamp((int)players, (int)1, (int)6);
        if (!initial && players <= this.scaledBossPartySize) {
            return;
        }
        this.scaledBossPartySize = Math.max(this.scaledBossPartySize, players);
        float healthRatio = initial ? 1.0f : this.getHealth() / this.getMaxHealth();
        double scaledHealth = 720.0 * (1.0 + Math.min(1.8, (double)(this.scaledBossPartySize - 1) * 0.42));
        AttributeInstance maxHealth = this.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null) {
            maxHealth.setBaseValue(scaledHealth);
        }
        this.setHealth(Math.max(1.0f, this.getMaxHealth() * healthRatio));
    }

    private void beginRetreat(boolean finishEclipse) {
        Level level;
        if (this.behaviorPhase() == BehaviorPhase.RETREATING) {
            return;
        }
        this.setBehaviorPhase(BehaviorPhase.RETREATING);
        this.setTarget(null);
        this.setAggressive(false);
        this.getNavigation().stop();
        if (finishEclipse && (level = this.level()) instanceof ServerLevel) {
            ServerLevel level2 = (ServerLevel)level;
            DeadSunEventSystem.finishEclipse(level2);
        }
    }

    public void endEclipse() {
        if (this.behaviorPhase() == BehaviorPhase.BOSS) {
            return;
        }
        this.beginRetreat(false);
    }

    private void tickRetreat() {
        ServerLevel server;
        ServerPlayer observer;
        Level level;
        if (this.phaseTicks % 20 == 1 && (level = this.level()) instanceof ServerLevel && (observer = (ServerPlayer)(server = (ServerLevel)level).players().stream().filter(p -> p.isAlive() && !p.isSpectator()).min(Comparator.comparingDouble(p -> p.distanceToSqr((Entity)this))).orElse(null)) != null) {
            Vec3 away = this.position().subtract(observer.position()).multiply(1.0, 0.0, 1.0).normalize();
            if (away.lengthSqr() < 0.01) {
                away = Vec3.directionFromRotation((float)0.0f, (float)this.yBodyRot);
            }
            Vec3 destination = this.position().add(away.scale((double)Math.max(20, AsterionConfig.INSTANCE.cellSize * 3)));
            Vec3 goal = WorldGenerator.nearestMazeCorridor(destination.x, destination.z);
            if (!WorldGenerator.isNearSafeRune(server, BlockPos.containing((Position)goal)) && !MazeNbtStructures.protectedHunterArea(server, BlockPos.containing((Position)goal))) {
                this.moveByMazeRoute(server, goal, 0.8, 1024);
            }
        }
        this.setTarget(null);
        this.setAggressive(false);
        if (this.phaseTicks == 1) {
            this.playSound(SoundEvents.RAVAGER_AMBIENT, 1.7f, 0.42f);
        }
        if (this.phaseTicks > 50 && this.canDespawnUnseen()) {
            this.discard();
        }
    }

    public boolean canDespawnUnseen() {
        for (Player candidate : this.level().players()) {
            ServerPlayer player;
            if (!(candidate instanceof ServerPlayer) || !(player = (ServerPlayer)candidate).isAlive() || player.isSpectator() || !this.isPlayerLookingAtMe(player, this.distanceTo((Entity)player))) continue;
            return false;
        }
        return true;
    }

    private void avoidWallHugging(ServerLevel level) {
        boolean clearLeft;
        BehaviorPhase phase = this.behaviorPhase();
        if (phase != BehaviorPhase.CHASING && phase != BehaviorPhase.HUNTING && phase != BehaviorPhase.ROAMING) {
            return;
        }
        Vec3 motion = this.getDeltaMovement();
        Vec3 forward = new Vec3(motion.x, 0.0, motion.z);
        if (forward.lengthSqr() < 0.002) {
            forward = Vec3.directionFromRotation((float)0.0f, (float)this.yBodyRot);
        }
        forward = forward.normalize();
        Vec3 right = new Vec3(-forward.z, 0.0, forward.x);
        AABB body = this.getBoundingBox().deflate(0.08).move(0.0, 0.08, 0.0);
        boolean clearRight = level.noCollision((Entity)this, body.move(right.scale(0.52)));
        if (clearRight == (clearLeft = level.noCollision((Entity)this, body.move(right.scale(-0.52))))) {
            return;
        }
        Vec3 correction = right.scale(clearRight ? 0.035 : -0.035);
        this.setDeltaMovement(motion.add(correction));
    }

    private void tickLowObstacleRecovery(ServerLevel level) {
        int broken;
        BehaviorPhase phase = this.behaviorPhase();
        if (phase != BehaviorPhase.ROAMING && phase != BehaviorPhase.HUNTING && phase != BehaviorPhase.CHASING) {
            this.lowSnagTicks = 0;
            return;
        }
        int n = this.lowSnagTicks = this.horizontalCollision ? this.lowSnagTicks + 1 : Math.max(0, this.lowSnagTicks - 2);
        if (this.lowSnagTicks < 3) {
            return;
        }
        Vec3 motion = this.getDeltaMovement();
        Vec3 forward = new Vec3(motion.x, 0.0, motion.z);
        if (forward.lengthSqr() < 0.01) {
            forward = Vec3.directionFromRotation((float)0.0f, (float)this.yBodyRot);
        }
        AABB sweep = this.getBoundingBox().expandTowards(forward.normalize().scale(1.45)).inflate(0.2, 0.1, 0.2);
        int n2 = broken = this.behaviorPhase() == BehaviorPhase.BOSS ? 0 : WorldGenerator.breakPlayerBlocksAround(level, sweep);
        if (this.behaviorPhase() != BehaviorPhase.BOSS) {
            broken += WorldGenerator.breakLowMazeSnags(level, sweep, (Entity)this);
        }
        if (broken > 0) {
            this.lowSnagTicks = 0;
            this.getNavigation().stop();
            this.awarenessRepathTicks = 0;
            level.sendParticles((ParticleOptions)Asterion.RUMBLE_SMOKE, sweep.getCenter().x, this.getY() + 0.5, sweep.getCenter().z, Math.min(16, broken * 2), 0.55, 0.45, 0.55, 0.04);
            this.playSound(SoundEvents.RAVAGER_STEP, 1.5f, 0.52f);
        }
    }

    /*
     * Enabled aggressive block sorting
     */
    private void tickBossObstacleTraversal(ServerLevel level) {
        boolean activeBoss = this.behaviorPhase() == BehaviorPhase.BOSS && this.bossStage != BossStage.DEFEATED;
        this.setMaxUpStep(activeBoss ? 4.0f : 3.0f);
        if (!activeBoss || this.bossStunTicks > 0 || this.bossStage == BossStage.COLLAPSE || this.bossAttack != BossAttack.NONE || this.weaponSwapTicks() > 0 || !this.onGround()) {
            this.bossObstacleTicks = 0;
            return;
        }
        this.bossObstacleTicks = this.horizontalCollision ? Math.min(20, this.bossObstacleTicks + 1) : Math.max(0, this.bossObstacleTicks - 2);
        if (this.bossObstacleTicks < 6) return;
        if (this.tickCount < this.obstacleLeapRetryTick) {
            return;
        }
        this.obstacleLeapRetryTick = this.tickCount + 60;
        this.bossObstacleTicks = 0;
        LivingEntity livingEntity = this.getTarget();
        if (livingEntity instanceof ServerPlayer) {
            ServerPlayer target = (ServerPlayer)livingEntity;
            if (this.attackReady(BossAttack.LEAP) && MinotaurLeapPlan.find(level, this, target.position()) != null) {
                this.beginBossAttack(target, BossAttack.LEAP);
                return;
            }
        }
        this.getNavigation().stop();
    }

    private float playerLookExposure(ServerPlayer player, double distance) {
        if (distance > 58.0 || !player.hasLineOfSight((Entity)this)) {
            return 0.0f;
        }
        Vec3 towardMe = this.getEyePosition().subtract(player.getEyePosition()).normalize();
        double dot = player.getViewVector(1.0f).normalize().dot(towardMe);
        double peripheral = distance < 26.0 ? 0.82 : 0.91;
        double focused = distance < 26.0 ? 0.97 : 0.992;
        double angularExposure = Mth.clamp((double)((dot - peripheral) / (focused - peripheral)), (double)0.0, (double)1.0);
        Vec3 midpoint = player.getEyePosition().lerp(this.getEyePosition(), 0.62);
        double dust = Math.max(WorldGenerator.volumetricDustDensity(midpoint, this.level().getGameTime()), WorldGenerator.volumetricDustDensity(this.position(), this.level().getGameTime()));
        return (float)(angularExposure * Mth.lerp((double)Mth.clamp((double)dust, (double)0.0, (double)1.0), (double)1.0, (double)0.34));
    }

    private boolean isPlayerLookingAtMe(ServerPlayer player, double distance) {
        return this.playerLookExposure(player, distance) >= 0.72f;
    }

    private boolean canSeeWithEyes(ServerPlayer player) {
        Vec3 eye = this.getEyePosition();
        Vec3 delta = player.getEyePosition().subtract(eye);
        double horizontal = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
        if (horizontal < 0.001 || delta.lengthSqr() > 9216.0 || !this.hasLineOfSight((Entity)player)) {
            return false;
        }
        Vec3 forward = Vec3.directionFromRotation((float)this.getXRot(), (float)this.getYHeadRot()).normalize();
        double horizontalDot = new Vec3(forward.x, 0.0, forward.z).normalize().dot(new Vec3(delta.x, 0.0, delta.z).normalize());
        double yawLimit = Math.cos(Math.toRadians((double)AsterionConfig.INSTANCE.minotaurHorizontalFov * 0.5));
        double pitch = Math.toDegrees(Math.atan2(delta.y, horizontal));
        return horizontalDot >= yawLimit && Math.abs(pitch - (double)this.getXRot()) <= (double)AsterionConfig.INSTANCE.minotaurVerticalFov * 0.5;
    }

    private boolean canAcquirePlayerForChase(ServerPlayer player, double distance) {
        if (distance > 32.0 || !this.hasLineOfSight((Entity)player)) {
            return false;
        }
        Vec3 delta = player.getEyePosition().subtract(this.getEyePosition());
        double horizontalLength = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
        if (horizontalLength < 0.001) {
            return true;
        }
        if (distance <= 9.0) {
            return true;
        }
        Vec3 bodyForward = Vec3.directionFromRotation((float)0.0f, (float)this.yBodyRot);
        double dot = new Vec3(bodyForward.x, 0.0, bodyForward.z).normalize().dot(new Vec3(delta.x, 0.0, delta.z).normalize());
        double requiredDot = distance <= 18.0 ? Math.cos(Math.toRadians(72.0)) : Math.cos(Math.toRadians(57.0));
        double pitch = Math.abs(Math.toDegrees(Math.atan2(delta.y, horizontalLength)));
        return dot >= requiredDot && pitch <= 58.0;
    }

    private Vec3 findStalkingPosition(ServerPlayer player, boolean acceptFirst) {
        return this.findStalkingPosition(player, acceptFirst, 2);
    }

    private Vec3 findStalkingPosition(ServerPlayer player, boolean acceptFirst, int angleMode) {
        double preferred = AsterionConfig.INSTANCE.minotaurStalkDistance;
        Vec3 view = player.getViewVector(1.0f);
        double baseAngle = Math.atan2(view.z, view.x);
        Vec3 originalPosition = this.position();
        Vec3 fallback = null;
        for (int attempt = 0; attempt < 12; ++attempt) {
            boolean desiredVisibility;
            double spread = attempt == 0 ? 0.0 : (this.random.nextDouble() - 0.5) * 1.15;
            double distance = preferred - 4.0 + this.random.nextDouble() * 8.0;
            double offset = angleMode == 1 ? (this.random.nextBoolean() ? 1.5707963267948966 : -1.5707963267948966) : (angleMode == 2 ? Math.PI : 0.0);
            double angle = baseAngle + offset + spread;
            Vec3 corridor = WorldGenerator.nearestMazeCorridor(player.getX() + Math.cos(angle) * distance, player.getZ() + Math.sin(angle) * distance);
            BlockPos feet = BlockPos.containing((Position)corridor);
            if (!this.loadCandidateChunk(feet)) continue;
            this.setPos(corridor.x, corridor.y, corridor.z);
            boolean floor = this.level().getBlockState(feet.below()).isFaceSturdy((BlockGetter)this.level(), feet.below(), Direction.UP);
            if (!floor || !this.level().noCollision((Entity)this)) continue;
            fallback = corridor;
            boolean visible = player.hasLineOfSight((Entity)this);
            desiredVisibility = angleMode == 0 ? visible : (!visible);
            if (!acceptFirst && !desiredVisibility) continue;
            this.setPos(originalPosition.x, originalPosition.y, originalPosition.z);
            return corridor;
        }
        this.setPos(originalPosition.x, originalPosition.y, originalPosition.z);
        return angleMode == 0 ? fallback : null;
    }

    private Vec3 findHiddenSpawnPosition(ServerPlayer player) {
        double preferred = AsterionConfig.INSTANCE.minotaurStalkDistance;
        Vec3 view = player.getViewVector(1.0f);
        double behind = Math.atan2(view.z, view.x) + Math.PI;
        Vec3 original = this.position();
        Vec3 best = null;
        double bestHallway = -1.0;
        for (int attempt = 0; attempt < 28; ++attempt) {
            double angle = behind + (this.random.nextDouble() - 0.5) * 1.5;
            double distance = 14.0 + this.random.nextDouble() * 8.0;
            Vec3 candidate = WorldGenerator.nearestMazeCorridor(player.getX() + Math.cos(angle) * distance, player.getZ() + Math.sin(angle) * distance);
            BlockPos feet = BlockPos.containing((Position)candidate);
            if (!this.loadCandidateChunk(feet)) continue;
            this.setPos(candidate.x, candidate.y, candidate.z);
            boolean valid = this.isConnectedHiddenSpawn(player, candidate, feet);
            double hallway = valid ? this.stalkingHallwaySpan() : -1.0;
            this.setPos(original.x, original.y, original.z);
            double dust = valid ? WorldGenerator.volumetricDustDensity(candidate, this.level().getGameTime()) : 0.0;
            double score = hallway + dust * 12.0;
            if (valid && score > bestHallway) {
                best = candidate;
                bestHallway = score;
            }
            if (!valid || !(hallway >= 48.0) || !(dust >= 0.4)) continue;
            return candidate;
        }
        this.setPos(original.x, original.y, original.z);
        return best;
    }

    private boolean tryShadowRelocation(ServerLevel level, ServerPlayer player) {
        if (player.hasLineOfSight((Entity)this)) {
            this.shadowRelocateCooldown = 80;
            return false;
        }
        Vec3 destination = this.findShadowRelocation(player);
        if (destination == null) {
            this.shadowRelocateCooldown = this.random.nextIntBetweenInclusive(100, 180);
            return false;
        }
        level.sendParticles((ParticleOptions)Asterion.RUMBLE_SMOKE, this.getX(), this.getY() + 0.35, this.getZ(), 24, 1.25, 0.55, 1.25, 0.035);
        level.sendParticles((ParticleOptions)ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 0.65, this.getZ(), 10, 0.8, 0.45, 0.8, 0.018);
        this.getNavigation().stop();
        this.setPos(destination.x, destination.y, destination.z);
        this.setDeltaMovement(Vec3.ZERO);
        level.sendParticles((ParticleOptions)Asterion.RUMBLE_SMOKE, this.getX(), this.getY() + 0.35, this.getZ(), 30, 1.35, 0.65, 1.35, 0.04);
        this.playSound(SoundEvents.RAVAGER_STEP, 0.72f, 0.42f);
        this.stalkingRoute.clear();
        this.stalkingDestination = null;
        this.stalkingAnchor = player.position();
        this.lastKnownPlayerPosition = player.position();
        this.shadowArrivalTicks = 30;
        this.shadowRelocateCooldown = this.behaviorPhase() == BehaviorPhase.HUNTING ? this.random.nextIntBetweenInclusive(180, 320) : this.random.nextIntBetweenInclusive(160, 280);
        this.enterStalkMode(this.random.nextBoolean() ? StalkMode.SHADOWING : StalkMode.FLANKING);
        return true;
    }

    private void emitShadowArrival(ServerLevel level) {
        level.sendParticles((ParticleOptions)ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + (double)this.getBbHeight() * 0.42, this.getZ(), 22, 1.05, 1.35, 1.05, 0.018);
        level.sendParticles((ParticleOptions)Asterion.RUMBLE_SMOKE, this.getX(), this.getY() + 0.18, this.getZ(), 28, 1.25, 0.35, 1.25, 0.035);
        this.playSound(SoundEvents.RAVAGER_STEP, 0.82f, 0.4f);
    }

    private Vec3 findShadowRelocation(ServerPlayer player) {
        Vec3 original = this.position();
        Vec3 view = player.getViewVector(1.0f);
        double facing = Math.atan2(view.z, view.x);
        boolean emergencyLeash = (double)this.distanceTo((Entity)player) > 58.0;
        Vec3 best = null;
        double bestScore = Double.NEGATIVE_INFINITY;
        for (int attempt = 0; attempt < 24; ++attempt) {
            double dust;
            boolean behind;
            boolean bl = behind = attempt < 15;
            double offset = behind ? Math.PI : (this.random.nextBoolean() ? 1.5707963267948966 : -1.5707963267948966);
            double angle = facing + offset + (this.random.nextDouble() - 0.5) * (behind ? 1.25 : 0.72);
            double distance = emergencyLeash ? 18.0 + this.random.nextDouble() * 10.0 : 28.0 + this.random.nextDouble() * 20.0;
            Vec3 candidate = WorldGenerator.nearestMazeCorridor(player.getX() + Math.cos(angle) * distance, player.getZ() + Math.sin(angle) * distance);
            BlockPos feet = BlockPos.containing((Position)candidate);
            if (!this.loadCandidateChunk(feet)) continue;
            this.setPos(candidate.x, candidate.y, candidate.z);
            boolean valid = !WorldGenerator.isApproachingCenter(candidate) && this.isConnectedHiddenSpawn(player, candidate, feet);
            double hallway = valid ? this.stalkingHallwaySpan() : 0.0;
            this.setPos(original.x, original.y, original.z);
            if (!valid) continue;
            double candidateDistance = candidate.distanceTo(player.position());
            double distanceScore = 18.0 - Math.abs(candidateDistance - 42.0);
            double score = hallway + distanceScore + (dust = WorldGenerator.volumetricDustDensity(candidate, this.level().getGameTime())) * 15.0;
            if (score > bestScore) {
                best = candidate;
                bestScore = score;
            }
            if (!(hallway >= 52.0) || !(candidateDistance >= 34.0) || !(dust >= 0.48)) continue;
            return candidate;
        }
        this.setPos(original.x, original.y, original.z);
        return best;
    }

    private double stalkingHallwaySpan() {
        Level level = this.level();
        if (!(level instanceof ServerLevel)) {
            return 0.0;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        double eastWest = this.clearHallwayDistance(serverLevel, new Vec3(1.0, 0.0, 0.0)) + this.clearHallwayDistance(serverLevel, new Vec3(-1.0, 0.0, 0.0));
        double northSouth = this.clearHallwayDistance(serverLevel, new Vec3(0.0, 0.0, 1.0)) + this.clearHallwayDistance(serverLevel, new Vec3(0.0, 0.0, -1.0));
        return Math.max(eastWest, northSouth);
    }

    private Vec3 findHiddenCenterApproachSpawn(ServerPlayer player) {
        Vec3 original = this.position();
        int cell = AsterionConfig.INSTANCE.cellSize;
        for (int attempt = 0; attempt < 20; ++attempt) {
            double angle = (double)attempt * 1.5707963267948966 + this.random.nextDouble() * 0.35;
            double distance = (double)cell * (8.25 + this.random.nextDouble() * 2.5);
            Vec3 candidate = WorldGenerator.nearestMazeCorridor(Math.cos(angle) * distance, Math.sin(angle) * distance);
            BlockPos feet = BlockPos.containing((Position)candidate);
            if (!this.loadCandidateChunk(feet)) continue;
            this.setPos(candidate.x, candidate.y, candidate.z);
            boolean valid = this.isConnectedHiddenSpawn(player, candidate, feet);
            this.setPos(original.x, original.y, original.z);
            if (!valid) continue;
            return candidate;
        }
        this.setPos(original.x, original.y, original.z);
        return null;
    }

    private boolean loadCandidateChunk(BlockPos position) {
        Level level = this.level();
        if (!(level instanceof ServerLevel)) {
            return false;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        serverLevel.getChunkAt(position);
        return true;
    }

    private boolean isConnectedHiddenSpawn(ServerPlayer player, Vec3 candidate, BlockPos feet) {
        ServerLevel serverLevel;
        block5: {
            block4: {
                ServerLevel server;
                Level level = this.level();
                if (level instanceof ServerLevel && (WorldGenerator.isNearSafeRune(server = (ServerLevel)level, feet) || MazeNbtStructures.protectedHunterArea(server, feet))) {
                    return false;
                }
                level = this.level();
                if (!(level instanceof ServerLevel)) break block4;
                serverLevel = (ServerLevel)level;
                if (this.level().getBlockState(feet.below()).isFaceSturdy((BlockGetter)this.level(), feet.below(), Direction.UP) && this.level().noCollision((Entity)this) && !player.hasLineOfSight((Entity)this)) break block5;
            }
            return false;
        }
        Vec3 destination = WorldGenerator.nearestMazeCorridor(player.getX(), player.getZ());
        return !WorldGenerator.mazeRoute(serverLevel, candidate, destination, this.getBbWidth(), this.getBbHeight(), 4096).isEmpty();
    }

    private void moveByMazeRoute(ServerLevel level, Vec3 destination, double speed, int budget) {
        Vec3 waypoint = WorldGenerator.nextMazeWaypoint(level, this.position(), destination, this.getBbWidth(), this.getBbHeight(), budget);
        if (waypoint != null) {
            this.getNavigation().moveTo(waypoint.x, waypoint.y, waypoint.z, speed);
        }
    }

    public boolean runningLocomotion() {
        return this.behaviorPhase() == BehaviorPhase.CHASING || this.behaviorPhase() == BehaviorPhase.BOSS;
    }

    public static double movementAttributeFor(double blocksPerSecond) {
        return Math.sqrt(blocksPerSecond * 0.45399999999999996 / 19.6);
    }

    private void updateChaseSpeed() {
        AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            speed.setBaseValue(MinotaurEntity.movementAttributeFor(7.0));
        }
    }

    private void tickHallwayMomentum(ServerLevel level, ServerPlayer player) {
        if (this.hallwayScanTicks-- <= 0) {
            this.hallwayScanTicks = 6;
            Vec3 aim = this.chaseRoute.peekFirst();
            if (aim == null || aim.distanceToSqr(this.position()) < 2.0) {
                aim = player.position();
            }
            Vec3 delta = aim.subtract(this.position());
            Vec3 axis = Math.abs(delta.x) >= Math.abs(delta.z) ? new Vec3(Math.signum(delta.x), 0.0, 0.0) : new Vec3(0.0, 0.0, Math.signum(delta.z));
            double clear = axis.lengthSqr() < 0.5 ? 0.0 : this.clearHallwayDistance(level, axis);
            this.hallwayTarget = (float)MinotaurEntity.smootherStep(Mth.clamp((double)((clear - 13.0) / 31.0), (double)0.0, (double)1.0));
        }
        float response = this.hallwayTarget > this.hallwayMomentum ? 0.032f : 0.14f;
        this.hallwayMomentum = Mth.lerp((float)response, (float)this.hallwayMomentum, (float)this.hallwayTarget);
        this.updateChaseSpeed();
        if (this.hallwayMomentum > 0.42f && this.onGround() && this.tickCount % 5 == 0) {
            level.sendParticles((ParticleOptions)ParticleTypes.CAMPFIRE_COSY_SMOKE, this.getX(), this.getY() + 0.12, this.getZ(), 2, 0.35, 0.05, 0.35, 0.012);
        }
    }

    private double clearHallwayDistance(ServerLevel level, Vec3 axis) {
        AABB body = this.getBoundingBox().deflate(0.12).move(0.0, 0.08, 0.0);
        for (double distance = 3.0; distance <= 46.0; distance += 2.0) {
            if (level.noCollision((Entity)this, body.move(axis.x * distance, 0.0, axis.z * distance))) continue;
            return distance - 2.0;
        }
        return 46.0;
    }

    private static double smootherStep(double value) {
        return value * value * value * (value * (value * 6.0 - 15.0) + 10.0);
    }

    private void tickChaseRumble() {
        Level level;
        if (this.getDeltaMovement().horizontalDistanceSqr() > 0.012 && this.tickCount % 9 == 0 && this.behaviorPhase() == BehaviorPhase.CHASING && (level = this.level()) instanceof ServerLevel) {
            ServerLevel level2 = (ServerLevel)level;
            MazeShiftPayload footfall = new MazeShiftPayload(this.blockPosition(), 26.0f, 0.22f + (float)this.rage() * 0.012f, 7);
            for (ServerPlayer viewer : level2.players()) {
                if (!(viewer.distanceToSqr((Entity)this) <= 900.0) || !ServerPlayNetworking.canSend(viewer, MazeShiftPayload.TYPE)) continue;
                ServerPlayNetworking.send(viewer, footfall);
            }
        }
    }

    private void startHitBackoff(ServerPlayer attacker, int ticks, boolean counterGrab) {
        Vec3 away = this.position().subtract(attacker.position());
        this.hitBackoffDirection = new Vec3(away.x, 0.0, away.z);
        if (this.hitBackoffDirection.lengthSqr() < 0.01) {
            this.hitBackoffDirection = Vec3.directionFromRotation((float)0.0f, (float)this.getYRot()).scale(-1.0);
        }
        this.hitBackoffDirection = this.hitBackoffDirection.normalize();
        this.hitBackoffTicks = Math.max(this.hitBackoffTicks, ticks);
        this.hitBackoffTarget = counterGrab ? attacker.getUUID() : null;
        this.getNavigation().stop();
        this.setDeltaMovement(this.hitBackoffDirection.scale(0.42).add(0.0, this.getDeltaMovement().y, 0.0));
        this.hurtMarked = true;
    }

    private boolean tickHitBackoff(ServerLevel level, ServerPlayer currentTarget, boolean boss) {
        ServerPlayer attacker;
        if (this.hitBackoffTicks <= 0) {
            return false;
        }
        this.getNavigation().stop();
        this.getLookControl().setLookAt((Entity)currentTarget, 16.0f, 10.0f);
        double speed = 0.18 + (double)this.hitBackoffTicks * 0.012;
        this.setDeltaMovement(this.hitBackoffDirection.scale(speed).add(0.0, this.getDeltaMovement().y, 0.0));
        if ((this.hitBackoffTicks & 3) == 0) {
            level.sendParticles((ParticleOptions)Asterion.RUMBLE_SMOKE, this.getX(), this.getY() + 0.1, this.getZ(), 5, 0.65, 0.08, 0.65, 0.04);
        }
        --this.hitBackoffTicks;
        if (this.hitBackoffTicks > 0) {
            return true;
        }
        Player found = this.hitBackoffTarget == null ? null : level.getPlayerByUUID(this.hitBackoffTarget);
        this.hitBackoffTarget = null;
        if (found instanceof ServerPlayer && (attacker = (ServerPlayer)found).isAlive() && (double)this.distanceTo((Entity)attacker) <= 5.2 && this.canSeeWithEyes(attacker)) {
            if (boss && this.bossAttack == BossAttack.NONE && this.attackReady(BossAttack.GRAB)) {
                this.bossAttackCooldown = 0;
                this.beginBossAttack(attacker, BossAttack.GRAB);
            } else if (!boss && this.behaviorPhase() == BehaviorPhase.CHASING && this.attackCooldown <= 0) {
                this.beginMazeGrab(attacker);
            }
        }
        return true;
    }

    private void tickLightLanding() {
        if (!this.onGround()) {
            this.lightLandingAirTicks = Math.min(20, this.lightLandingAirTicks + 1);
            return;
        }
        if (!(this.lightLandingAirTicks < 4 || this.heavyJumpArmed || this.doorEntryTicks() != 0 || this.isInWater() || this.isInLava())) {
            this.playSound(Asterion.MINOTAUR_LAND_LIGHT, 2.0f, 1.0f);
        }
        this.lightLandingAirTicks = 0;
    }

    private void armHeavyJump() {
        this.heavyJumpArmed = true;
        this.heavyJumpWasAirborne = false;
    }

    private void tickHeavyLanding(ServerLevel level) {
        if (!this.heavyJumpArmed) {
            return;
        }
        if (!this.onGround()) {
            this.heavyJumpWasAirborne = true;
            return;
        }
        if (!this.heavyJumpWasAirborne) {
            return;
        }
        this.heavyJumpArmed = false;
        this.heavyJumpWasAirborne = false;
        this.playSound(SoundEvents.GENERIC_EXPLODE, 2.7f, 0.36f);
        this.playSound(SoundEvents.RAVAGER_STEP, 3.2f, 0.34f);
        level.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, level.getBlockState(this.blockPosition().below())), this.getX(), this.getY() + 0.12, this.getZ(), 34, 1.45, 0.18, 1.45, 0.16);
        level.sendParticles((ParticleOptions)Asterion.RUMBLE_SMOKE, this.getX(), this.getY() + 0.1, this.getZ(), 22, 1.8, 0.12, 1.8, 0.07);
        MazeShiftPayload impact = new MazeShiftPayload(this.blockPosition(), this.behaviorPhase() == BehaviorPhase.BOSS ? 58.0f : 34.0f, this.behaviorPhase() == BehaviorPhase.BOSS ? 1.2f : 0.72f, 14);
        for (ServerPlayer viewer : level.players()) {
            if (!ServerPlayNetworking.canSend(viewer, MazeShiftPayload.TYPE)) continue;
            ServerPlayNetworking.send(viewer, impact);
        }
        if (this.behaviorPhase() == BehaviorPhase.BOSS) {
            this.scarArena(level, this.position(), 3);
        } else {
            WorldGenerator.breakPlayerBlocksAround(level, this.getBoundingBox().inflate(1.2, 0.15, 1.2));
        }
    }

    public void playSound(SoundEvent sound, float volume, float pitch) {
        ServerLevel server;
        if (this.isSilent()) {
            return;
        }
        Level level = this.level();
        if (level instanceof ServerLevel && MinotaurSounds.playGlobal(server = (ServerLevel)level, sound, volume, pitch)) {
            return;
        }
        super.playSound(sound, volume, pitch);
    }

    private void playRoar(float volume, float pitch, float quakeStrength) {
        this.playSound(Asterion.MINOTAUR_ROAR, volume, pitch);
        Level level = this.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel level2 = (ServerLevel)level;
        boolean boss = this.behaviorPhase() == BehaviorPhase.BOSS;
        float radius = boss ? 112.0f : 62.0f;
        float strength = Mth.clamp((float)(quakeStrength * 1.32f + volume * 0.045f), (float)0.22f, (float)2.65f);
        MazeShiftPayload quake = new MazeShiftPayload(this.blockPosition(), radius, strength, boss ? 36 : 28);
        for (ServerPlayer viewer : level2.players()) {
            if (!(viewer.distanceToSqr((Entity)this) <= (double)((radius + 12.0f) * (radius + 12.0f))) || !ServerPlayNetworking.canSend(viewer, MazeShiftPayload.TYPE)) continue;
            ServerPlayNetworking.send(viewer, quake);
        }
        double roofY = boss ? this.getY() + 18.0 : this.getY() + Math.max(8.0, (double)AsterionConfig.INSTANCE.wallHeight - 2.0);
        roofY = Math.min((double)level2.getMaxBuildHeight() - 2.0, roofY);
        BlockParticleOption rubble = new BlockParticleOption(ParticleTypes.FALLING_DUST, Asterion.ANCIENT_STONE.defaultBlockState());
        int rubbleCount = boss ? 30 : 18;
        level2.sendParticles((ParticleOptions)rubble, this.getX(), roofY, this.getZ(), rubbleCount, boss ? 8.0 : 5.0, 0.7, boss ? 8.0 : 5.0, 0.025);
        level2.sendParticles((ParticleOptions)Asterion.RUMBLE_SMOKE, this.getX(), this.getY() + 0.12, this.getZ(), boss ? 24 : 12, boss ? 5.0 : 3.0, 0.08, boss ? 5.0 : 3.0, 0.025);
    }

    public float getSecondsToDisableBlocking() {
        return 5.0f;
    }

    public boolean hurt(DamageSource source, float amount) {
        Entity archer;
        Entity entity;
        ServerPlayer attacker;
        Entity entity2;
        Level level = this.level();
        if (!(level instanceof ServerLevel)) {
            return super.hurt(source, amount);
        }
        ServerLevel level2 = (ServerLevel)level;
        if (amount > 0.0f && (entity2 = source.getEntity()) instanceof ServerPlayer) {
            attacker = (ServerPlayer)entity2;
            if (this.behaviorPhase() == BehaviorPhase.BOSS && this.doorEntryTicks() == 0 && this.bossStage != BossStage.DEFEATED && this.bossStage != BossStage.COLLAPSE) {
                this.combatThreat.merge(attacker.getUUID(), Double.valueOf(Math.min(30.0f, amount)), Double::sum);
            }
        }
        if (this.doorEntryTicks() > 0) {
            return false;
        }
        if (source.getEntity() == this || source.getDirectEntity() == this || source.is(DamageTypeTags.IS_FIRE)) {
            return false;
        }
        if (this.behaviorPhase() == BehaviorPhase.BOSS && (entity = source.getDirectEntity()) instanceof AbstractArrow) {
            AbstractArrow arrow = (AbstractArrow)entity;
            entity = source.getEntity();
            if (entity instanceof ServerPlayer) {
                archer = (ServerPlayer)entity;
                arrow.discard();
                this.interruptRegeneration();
                this.storedArrows = Math.min(7, this.storedArrows + 1);
                this.increaseRage(1);
                level2.sendParticles((ParticleOptions)ParticleTypes.CRIT, this.getX(), this.getY() + (double)this.getBbHeight() * 0.62, this.getZ(), 10, 0.8, 0.9, 0.8, 0.08);
                this.playSound(SoundEvents.SHIELD_BLOCK, 2.4f, 0.46f);
                if (this.bossAttack == BossAttack.NONE && this.attackReady(BossAttack.ARROW_RETURN) && (double)this.distanceTo(archer) > 5.0) {
                    this.beginBossAttack((ServerPlayer)archer, BossAttack.ARROW_RETURN);
                }
                return false;
            }
        }
        if (amount > 0.0f && source.getEntity() instanceof Player && this.behaviorPhase() != BehaviorPhase.RETREATING && this.bossStage != BossStage.DEFEATED) {
            this.increaseRage(1 + Mth.floor((float)(Math.min(16.0f, amount) / 8.0f)));
        }
        if (amount > 0.0f && (archer = source.getEntity()) instanceof ServerPlayer) {
            attacker = (ServerPlayer)archer;
            if (this.behaviorPhase() != BehaviorPhase.BOSS && this.behaviorPhase() != BehaviorPhase.RETREATING) {
                this.reactToMazeHit(attacker);
            }
        }
        if (this.behaviorPhase() == BehaviorPhase.BOSS) {
            boolean exposed;
            if (this.bossStage == BossStage.DEFEATED || amount <= 0.0f || !(source.getEntity() instanceof Player)) {
                return false;
            }
            this.interruptRegeneration();
            boolean bl = exposed = this.riposteTicks > 0;
            if (this.bossPressureWindowTicks <= 0) {
                this.bossPressureHits = 0;
            }
            this.bossPressureWindowTicks = 34;
            this.bossPressureHits = Math.min(8, this.bossPressureHits + 1);
            entity = source.getEntity();
            if (entity instanceof ServerPlayer) {
                ServerPlayer attacker2 = (ServerPlayer)entity;
                this.reactToBossHit(level2, attacker2);
            }
            amount = WeaponCombatSystem.afterblowDamage(source, amount, level2.getGameTime());
            if (this.bossStage == BossStage.PILLARS) {
                this.playSound(Asterion.MINOTAUR_HURT_LIGHT, 1.45f, 1.0f);
                return true;
            }
            int[] pressure = this.playerHitPressure.computeIfAbsent(source.getEntity().getUUID(), ignored -> new int[2]);
            int n = this.tickCount - pressure[1] > 34 ? 1 : Math.min(8, pressure[0] + 1);
            pressure[0] = n;
            pressure[1] = this.tickCount;
            float spamResistance = 1.0f / (1.0f + (float)Math.max(0, pressure[0] - 3) * 0.16f);
            float dealt = BossGunDamage.scale(source, Math.max(0.9f, amount * (exposed ? 1.8f : 0.72f) * spamResistance));
            float remaining = this.getHealth() - dealt;
            if (this.bossStage != BossStage.EXTREME) {
                remaining = Math.max(80.0f, remaining);
            }
            this.setHealth(Math.max(1.0f, remaining));
            this.recordCloseDamage(source, dealt);
            if (exposed) {
                this.riposteTicks = 0;
                this.setBossAttack(BossAttack.NONE);
                this.bossAttackCooldown = 54;
                this.getNavigation().stop();
                this.setDeltaMovement(Vec3.ZERO);
            }
            this.playSound(exposed ? Asterion.MINOTAUR_HURT_EXPOSED : Asterion.MINOTAUR_HURT_LIGHT, exposed ? 2.8f : 1.65f, 1.0f);
            level2.sendParticles((ParticleOptions)ParticleTypes.CRIT, this.getX(), this.getY() + (double)this.getBbHeight() * 0.62, this.getZ(), exposed ? 35 : 8, 1.0, 1.2, 1.0, 0.18);
            if (this.bossStage == BossStage.EXTREME && remaining <= 0.0f) {
                this.beginDefeated(level2);
            }
            return true;
        }
        if (!AsterionConfig.INSTANCE.minotaurUnkillable && !DeadSunEventSystem.isEclipseActive(level2)) {
            return super.hurt(source, amount);
        }
        if (this.behaviorPhase() == BehaviorPhase.RETREATING || amount <= 0.0f) {
            return false;
        }
        amount = WeaponCombatSystem.afterblowDamage(source, amount, level2.getGameTime());
        this.setHealth(this.getMaxHealth());
        if (this.behaviorPhase() == BehaviorPhase.HUNTING) {
            this.beginWarning();
        }
        if (this.behaviorPhase() == BehaviorPhase.WARNING || this.behaviorPhase() == BehaviorPhase.CHASING) {
            this.playSound(Asterion.MINOTAUR_HURT_LIGHT, 1.8f, 1.0f);
            if (source.getEntity() instanceof Player) {
                this.repelDamage += Mth.ceil((float)amount);
                if (this.repelThreshold > 0 && this.repelDamage >= this.repelThreshold) {
                    this.playRoar(3.0f, 0.84f, 0.88f);
                    this.beginRetreat(true);
                }
            }
        }
        return true;
    }

    private void damageFromBrokenPillar(ServerLevel level) {
        float damage = Math.max(18.0f, this.getMaxHealth() * 0.075f);
        this.setHealth(Math.max(1.0f, this.getHealth() - damage));
        this.interruptRegeneration();
        this.playSound(Asterion.MINOTAUR_STAGGER, 3.0f, 1.0f);
        level.sendParticles((ParticleOptions)ParticleTypes.DAMAGE_INDICATOR, this.getX(), this.getY() + (double)this.getBbHeight() * 0.62, this.getZ(), 18, 1.1, 1.2, 1.1, 0.12);
    }

    private void reactToBossHit(ServerLevel level, ServerPlayer attacker) {
        if (this.hitReactionCooldown > 0) {
            return;
        }
        this.hitReactionCooldown = 36;
        if (this.random.nextFloat() > 0.28f) {
            return;
        }
        Vec3 away = attacker.position().subtract(this.position());
        Vec3 horizontal = new Vec3(away.x, 0.0, away.z);
        if (horizontal.lengthSqr() < 0.01) {
            horizontal = Vec3.directionFromRotation((float)0.0f, (float)this.getYRot());
        }
        horizontal = horizontal.normalize();
        boolean counterGrab = this.bossAttack == BossAttack.NONE && (double)this.distanceTo((Entity)attacker) <= 5.2 && this.attackReady(BossAttack.GRAB) && this.random.nextFloat() < 0.38f;
        this.startHitBackoff(attacker, 9, counterGrab);
        attacker.setDeltaMovement(horizontal.scale(0.62).add(0.0, 0.12, 0.0));
        attacker.hurtMarked = true;
        level.sendParticles((ParticleOptions)ParticleTypes.CRIT, this.getX(), this.getY() + (double)this.getBbHeight() * 0.62, this.getZ(), 12, 0.8, 1.0, 0.8, 0.12);
        this.bossPressureHits = Math.max(this.bossPressureHits, 4);
        this.bossAttackCooldown = Math.min(this.bossAttackCooldown, 5);
    }

    private void reactToMazeHit(ServerPlayer attacker) {
        if (this.hitReactionCooldown > 0 || this.mazeGrabTicks > 0) {
            return;
        }
        this.hitReactionCooldown = 14;
        if (this.behaviorPhase() == BehaviorPhase.ROAMING || this.behaviorPhase() == BehaviorPhase.HUNTING || this.behaviorPhase() == BehaviorPhase.WARNING) {
            this.beginChase(attacker);
        }
        boolean counterGrab = (double)this.distanceTo((Entity)attacker) <= 5.2 && this.attackCooldown <= 0 && this.random.nextFloat() < 0.72f;
        this.startHitBackoff(attacker, 11, counterGrab);
        this.playSound(Asterion.MINOTAUR_HURT_LIGHT, 2.0f, 1.0f);
    }

    private void applyBossCollisionDamage(ServerLevel level, boolean pillar) {
        this.increaseRage(pillar ? 2 : 1);
        this.playSound(Asterion.MINOTAUR_CHARGE_HIT_WALL, 3.0f, 1.0f);
        this.playSound(Asterion.MINOTAUR_STAGGER, 2.2f, 1.0f);
        level.sendParticles((ParticleOptions)ParticleTypes.DAMAGE_INDICATOR, this.getX(), this.getY() + (double)this.getBbHeight() * 0.58, this.getZ(), pillar ? 20 : 10, 0.9, 1.2, 0.9, 0.08);
    }

    public boolean fireImmune() {
        return true;
    }

    private double horizontalDistanceToArenaCenter(Vec3 position) {
        Vec3 center = this.combatCenter();
        double dx = position.x - center.x;
        double dz = position.z - center.z;
        return Math.sqrt(dx * dx + dz * dz);
    }

    private void containArenaEscape(ServerLevel level, ServerPlayer player) {
        Vec3 center = this.combatCenter();
        Vec3 inward = center.subtract(player.position());
        Vec3 horizontal = new Vec3(inward.x, 0.0, inward.z);
        if (horizontal.lengthSqr() < 0.01) {
            horizontal = new Vec3(1.0, 0.0, 0.0);
        }
        horizontal = horizontal.normalize();
        player.setDeltaMovement(horizontal.scale(1.45).add(0.0, player.getY() > center.y + 12.0 ? -0.72 : 0.18, 0.0));
        player.hurtMarked = true;
        player.resetFallDistance();
        MazeZapPayload zap = new MazeZapPayload(player.getId(), new Vec3((double)AsterionConfig.INSTANCE.deadSunX, (double)AsterionConfig.INSTANCE.deadSunHeight, (double)AsterionConfig.INSTANCE.deadSunZ), Vec3.ZERO, 18);
        for (ServerPlayer viewer : level.players()) {
            if (!ServerPlayNetworking.canSend(viewer, MazeZapPayload.TYPE)) continue;
            ServerPlayNetworking.send(viewer, zap);
        }
        level.sendParticles((ParticleOptions)ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + 1.0, player.getZ(), 24, 0.55, 0.9, 0.55, 0.14);
        player.hurt(this.damageSources().magic(), 4.0f);
    }

    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!this.isDefeatedBoss()) {
            return super.mobInteract(player, hand);
        }
        ItemStack tool = player.getItemInHand(hand);
        if (!this.isHarvested() && !tool.is(Items.SHEARS)) {
            if (this.level() instanceof ServerLevel) {
                PlayerNotices.show(player, (Component)Component.translatable((String)"message.asterion.minotaur_harvest_hint"));
            }
            return InteractionResult.PASS;
        }
        Level level = this.level();
        if (!(level instanceof ServerLevel)) {
            return InteractionResult.SUCCESS;
        }
        ServerLevel server = (ServerLevel)level;
        if (this.hideHarvested) {
            this.dismember(player, hand, null);
        } else {
            this.hideHarvested = true;
            this.getEntityData().set(DATA_HARVESTED, true);
            this.spawnAtLocation(new ItemStack((ItemLike)AncientContent.ANCIENT_BONE, 16 + this.random.nextInt(9)));
            this.spawnAtLocation(new ItemStack((ItemLike)AncientContent.MINOTAUR_HIDE, 6 + this.random.nextInt(5)));
            this.spawnAtLocation(new ItemStack((ItemLike)Asterion.SHADED_SHALE_TARNISHED_GOLD_ORE, 2 + this.random.nextInt(3)));
            this.spawnAtLocation(new ItemStack((ItemLike)Asterion.SHADED_SHALE_CELESTIAL_GOLD_ORE, 1 + this.random.nextInt(2)));
            EntityCompat.hurtAndBreak(tool, 1, (LivingEntity)player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
            server.playSound(null, this.blockPosition(), SoundEvents.SHEEP_SHEAR, SoundSource.PLAYERS, 1.0f, 0.7f);
            PlayerNotices.show(player, (Component)Component.translatable((String)"message.asterion.minotaur_harvest"));
        }
        return InteractionResult.SUCCESS;
    }

    public void dismember(Player player, InteractionHand hand, MinotaurRemains selected) {
        this.dismember(player, hand, selected, this.position().add(0.0, 0.5, 0.0));
    }

    public void dismember(Player player, InteractionHand hand, MinotaurRemains selected, Vec3 point) {
        MinotaurRemains part;
        ServerLevel server;
        block10: {
            block9: {
                Level level = this.level();
                if (!(level instanceof ServerLevel)) break block9;
                server = (ServerLevel)level;
                if (this.isAlive() && this.isDefeatedBoss() && this.isHarvested()) break block10;
            }
            return;
        }
        ItemStack tool = player.getItemInHand(hand);
        if (!tool.is(ItemTags.SWORDS) && !tool.is(ItemTags.AXES)) {
            PlayerNotices.show(player, (Component)Component.translatable((String)"message.asterion.minotaur_dismember_tool"));
            return;
        }
        if (server.getGameTime() < this.nextDismemberTick) {
            return;
        }
        int removed = this.removedParts();
        MinotaurRemains minotaurRemains = part = selected == null ? MinotaurRemains.next(removed) : selected;
        if (part == null || part.removed(removed)) {
            return;
        }
        if (part == MinotaurRemains.TORSO && (removed & 0xF) != 15 || part == MinotaurRemains.HEAD && (removed & 0x1F) != 31) {
            PlayerNotices.show(player, (Component)Component.translatable((String)"message.asterion.minotaur_dismember_order"));
            return;
        }
        this.getEntityData().set(DATA_REMOVED_PARTS, (removed | part.bit()));
        this.refreshDimensions();
        this.nextDismemberTick = server.getGameTime() + 12L;
        EntityCompat.hurtAndBreak(tool, 1, (LivingEntity)player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
        if (part == MinotaurRemains.HEAD) {
            this.dropRemains(server, new ItemStack((ItemLike)AncientContent.MINOTAUR_TROPHY_ITEM), point);
            this.discard();
        } else {
            this.dropRemains(server, new ItemStack((ItemLike)AncientContent.ANCIENT_BONE, part.minimumBones + this.random.nextInt(part.boneVariation)), point);
        }
        server.playSound(null, this.blockPosition(), SoundEvents.SKELETON_HURT, SoundSource.PLAYERS, 1.0f, 0.65f);
    }

    private void dropRemains(ServerLevel server, ItemStack stack, Vec3 point) {
        ItemEntity drop = new ItemEntity((Level)server, point.x, point.y + 0.05, point.z, stack);
        drop.setDefaultPickUpDelay();
        server.addFreshEntity((Entity)drop);
    }

    private void beginDefeated(ServerLevel level) {
        this.releaseControlledPlayers();
        this.setBossStage(BossStage.DEFEATED);
        this.setBossAttack(BossAttack.NONE);
        this.setAggressive(false);
        this.getNavigation().stop();
        this.setDeltaMovement(Vec3.ZERO);
        this.setHealth(1.0f);
        this.setInvulnerable(true);
        this.getEntityData().set(DATA_BOSS_ATTACK_TICKS, 0);
        this.noPhysics = false;
        this.settleDefeatedPose(level);
        this.dropDeathWeapons(level);
        this.healthBossBar.removeAllPlayers();
        this.playRoar(5.0f, 0.58f, 1.65f);
        WorldGenerator.beginBossFinale(level, this);
    }

    private void tickDefeated(ServerLevel level) {
        if (this.removedParts() == 63) {
            this.discard();
            return;
        }
        this.dropDeathWeapons(level);
        this.getNavigation().stop();
        this.setDeltaMovement(Vec3.ZERO);
        this.noPhysics = false;
        this.setTarget(null);
        this.setAggressive(false);
        this.getEntityData().set(DATA_BOSS_ATTACK_TICKS, Math.min(85, this.bossAttackAnimationTicks() + 1));
    }

    private void dropDeathWeapons(ServerLevel level) {
        Entity entity;
        boolean axeAlreadyDropped;
        boolean bl = axeAlreadyDropped = this.axeInWorld() || this.thrownAxe != null;
        if (this.thrownAxe != null && (entity = level.getEntity(this.thrownAxe)) instanceof MinotaurAxeEntity) {
            MinotaurAxeEntity axe = (MinotaurAxeEntity)entity;
            axe.disarm();
            this.thrownAxe = null;
        }
        if (this.deathWeaponsDropped) {
            return;
        }
        float scale = 0.47f * AsterionConfig.INSTANCE.minotaurScale;
        Vec3 forward = Vec3.directionFromRotation((float)0.0f, (float)this.yBodyRot);
        Vec3 right = new Vec3(-forward.z, 0.0, forward.x);
        for (int side : new int[]{-1, 1}) {
            MinotaurAxeEntity sword = new MinotaurAxeEntity(Asterion.MINOTAUR_AXE, (Level)level);
            Vec3 origin = this.position().add(right.scale((double)side * 1.2 * (double)scale)).add(0.0, (double)this.getBbHeight() * 0.55, 0.0).add(forward.scale(0.4 * (double)scale));
            sword.drop(origin, right.scale((double)side * 0.13).add(0.0, 0.04, 0.0), this.yBodyRot, true, side);
            level.addFreshEntity((Entity)sword);
        }
        if (!axeAlreadyDropped) {
            MinotaurAxeEntity axe = new MinotaurAxeEntity(Asterion.MINOTAUR_AXE, (Level)level);
            axe.drop(this.position().add(0.0, (double)this.getBbHeight() * 0.7, 0.0).subtract(forward.scale(1.5 * (double)scale)), forward.scale(-0.12).add(0.0, 0.03, 0.0), this.yBodyRot, false, 1);
            level.addFreshEntity((Entity)axe);
        }
        this.deathWeaponsDropped = true;
        this.getEntityData().set(DATA_AXE_OUT, true);
    }

    private void settleDefeatedPose(ServerLevel level) {
        Vec3 center = WorldGenerator.bossArenaCenter();
        Vec3 offset = this.position().subtract(center).multiply(1.0, 0.0, 1.0);
        double safeRadius = 45.0;
        Vec3 origin = this.combatPoint(offset.horizontalDistance() > safeRadius ? center.add(offset.normalize().scale(safeRadius)) : this.position());
        AABB body = this.getBoundingBox();
        for (int ring = 0; ring <= 10; ++ring) {
            int samples = ring == 0 ? 1 : 16;
            for (int sample = 0; sample < samples; ++sample) {
                double angle = (float)Math.PI * 2 * (float)sample / (float)samples;
                Vec3 candidate = ring == 0 ? origin : this.combatPoint(origin.add(Math.cos(angle) * (double)ring * 0.75, 0.0, Math.sin(angle) * (double)ring * 0.75));
                Vec3 inward = center.subtract(candidate).multiply(1.0, 0.0, 1.0);
                if (inward.lengthSqr() < 1.0) {
                    inward = new Vec3(0.0, 0.0, -1.0);
                }
                inward = inward.normalize();
                AABB destination = body.move(candidate.subtract(this.position())).expandTowards(inward.scale(10.0)).inflate(1.35, 0.0, 1.35);
                BlockPos feet = BlockPos.containing((Position)candidate).below();
                if (!level.getBlockState(feet).isFaceSturdy((BlockGetter)level, feet, Direction.UP) || !level.noCollision((Entity)this, destination)) continue;
                this.setPos(candidate.x, candidate.y, candidate.z);
                this.faceDirection(inward, 360.0f);
                this.yBodyRot = this.yBodyRotO = this.getYRot();
                this.yHeadRot = this.yHeadRotO = this.getYRot();
                this.resetFallDistance();
                return;
            }
        }
    }

    private void interruptRegeneration() {
        this.regenerationDeadline = this.level().getGameTime() + 600L + (long)this.random.nextInt(301);
    }

    private void tickRegeneration(ServerLevel level) {
        if (this.regenerationDeadline == 0L) {
            this.interruptRegeneration();
        }
        if (this.bossStage != BossStage.EXTREME || this.doorEntryTicks() > 0 || this.bossStunTicks > 0 || level.getGameTime() < this.regenerationDeadline || level.getGameTime() % 20L != 0L || this.getHealth() >= this.getMaxHealth()) {
            return;
        }
        this.heal(Math.min(2.0f, this.getMaxHealth() * 0.0025f));
        level.sendParticles((ParticleOptions)ParticleTypes.HAPPY_VILLAGER, this.getX(), this.getY() + (double)this.getBbHeight() * 0.55, this.getZ(), 5, 0.8, 1.0, 0.8, 0.015);
    }

    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    public boolean isDefeatedBoss() {
        return this.behaviorPhase() == BehaviorPhase.BOSS && ((Integer)this.getEntityData().get(DATA_BOSS_STAGE)).intValue() == BossStage.DEFEATED.ordinal();
    }

    public int collapseAnimationTicks() {
        return ((Integer)this.getEntityData().get(DATA_BOSS_STAGE)).intValue() == BossStage.COLLAPSE.ordinal() ? (Integer)this.getEntityData().get(DATA_BOSS_ATTACK_TICKS) : 0;
    }

    public AnimationState animationState() {
        if (((Integer)this.getEntityData().get(DATA_BOSS_STAGE)).intValue() == BossStage.DEFEATED.ordinal()) {
            return AnimationState.DIES;
        }
        if (this.collapseAnimationTicks() > 0) {
            return this.collapseAnimationTicks() >= 138 ? AnimationState.REVIVE : AnimationState.DIES;
        }
        if (this.weaponSwapTicks() > 0) {
            return this.isSheathingWeapon() ? (this.weaponTransitionMode() == 2 ? AnimationState.SHEATHE_SWORD : AnimationState.SHEATHE_AXE) : (this.pendingWeaponMode() == 2 ? AnimationState.DRAW_SWORD : AnimationState.DRAW_AXE);
        }
        if (this.doorEntryTicks() > 0) {
            int entryTick = (int)(Double.isFinite(this.clientEntryVisualTime) ? this.clientEntryVisualTime : (double)(this.doorEntryTicks() - 1));
            if (entryTick < 162) {
                return AnimationState.IDLE;
            }
            return entryTick < 190 ? AnimationState.CHASE : AnimationState.ROAR_START;
        }
        BossAttack renderedAttack = this.bossAttackState();
        int renderedAttackTicks = (Integer)this.getEntityData().get(DATA_BOSS_ATTACK_TICKS);
        if (renderedAttack == BossAttack.RING_CHARGE) {
            return renderedAttackTicks <= 30 ? AnimationState.WARNING : AnimationState.CHARGE_RUN;
        }
        if (renderedAttack == BossAttack.SWORD_RECALL) {
            return AnimationState.WEAPON_RECALL;
        }
        if (renderedAttack == BossAttack.SWORD_SWEEP) {
            return AnimationState.SWORD;
        }
        if (renderedAttack == BossAttack.GRAB && this.behaviorPhase() != BehaviorPhase.BOSS) {
            return this.locomotionState();
        }
        if (renderedAttack == BossAttack.LEAP) {
            return (Integer)this.getEntityData().get(DATA_LEAP_LANDING) >= 0 ? AnimationState.LAND : AnimationState.LEAP;
        }
        if (this.behaviorPhase() == BehaviorPhase.BOSS) {
            if (renderedAttack == BossAttack.CHARGE || renderedAttack == BossAttack.RED_LIGHTNING_CHARGE || renderedAttack == BossAttack.STAMPEDE || renderedAttack == BossAttack.PAWING) {
                return renderedAttack == BossAttack.PAWING || renderedAttackTicks <= this.chargeAnimationWindup() ? AnimationState.WARNING : AnimationState.CHARGE_RUN;
            }
            if (renderedAttack == BossAttack.HORN_RAM) {
                return renderedAttackTicks <= 28 ? AnimationState.WARNING : AnimationState.CHARGE_RUN;
            }
            if (renderedAttack == BossAttack.SMOKE_BELCH) {
                return AnimationState.BELCH;
            }
            if (renderedAttack == BossAttack.GREEK_FIRE_LASER || renderedAttack == BossAttack.FIRE_RINGS || renderedAttack == BossAttack.RAGE_ROAR) {
                return AnimationState.ROAR_START;
            }
            if (renderedAttack == BossAttack.BACK_KICK) {
                return AnimationState.BACK_KICK;
            }
            if (renderedAttack == BossAttack.CLEAVE || renderedAttack == BossAttack.ARENA_SWEEP) {
                return AnimationState.ATTACK;
            }
            if (renderedAttack == BossAttack.SLAM) {
                return AnimationState.VERTICAL_ATTACK;
            }
            if (renderedAttack == BossAttack.AXE_CHOP) {
                return AnimationState.AXE_CHOP;
            }
            if (renderedAttack == BossAttack.RUBBLE_THROW) {
                return AnimationState.RUBBLE;
            }
            if (renderedAttack == BossAttack.RAGDOLL_STOMP) {
                return renderedAttackTicks <= 18 ? AnimationState.CHASE : ((Integer)this.getEntityData().get(DATA_LEAP_LANDING) >= 0 ? AnimationState.LAND : AnimationState.LEAP);
            }
            if (renderedAttack == BossAttack.GRAB) {
                return this.locomotionState();
            }
            if (renderedAttack == BossAttack.WALL_SHOVE || renderedAttack == BossAttack.PUNCH_SINGLE) {
                return AnimationState.PUNCH_SINGLE;
            }
            if (renderedAttack == BossAttack.SWORD_THROW) {
                return renderedAttackTicks < 30 ? AnimationState.AXE_THROW : (renderedAttackTicks < 60 ? AnimationState.SWORD_THROW_LEFT : (this.thrownSwordId(1) >= 0 || this.thrownSwordId(-1) >= 0 ? AnimationState.WEAPON_RECALL : this.locomotionState()));
            }
            if (renderedAttack == BossAttack.AXE_THROW) {
                return AnimationState.AXE_THROW;
            }
            if (renderedAttack == BossAttack.RETRIEVE_AXE) {
                return this.locomotionState();
            }
            if (renderedAttack == BossAttack.SWORD_COMBO) {
                return AnimationState.SWORD;
            }
            if (renderedAttack == BossAttack.SPIN_COMBO) {
                return AnimationState.SPIN;
            }
            if (renderedAttack == BossAttack.CHAIN_GRAPPLE || renderedAttack == BossAttack.ARROW_RETURN) {
                return AnimationState.CHAIN;
            }
            if (renderedAttack == BossAttack.PUNCH_COMBO) {
                return AnimationState.PUNCH;
            }
        }
        if (this.swinging && this.behaviorPhase() != BehaviorPhase.BOSS) {
            return AnimationState.ATTACK;
        }
        if (this.behaviorPhase() == BehaviorPhase.WARNING) {
            return AnimationState.ROAR_START;
        }
        if (this.behaviorPhase() == BehaviorPhase.CHASING && (Integer)this.getEntityData().get(DATA_CORRIDOR_CHARGE_TICKS) > 0) {
            return (Integer)this.getEntityData().get(DATA_CORRIDOR_CHARGE_TICKS) < 18 ? AnimationState.WARNING : AnimationState.CHARGE_RUN;
        }
        return this.locomotionState();
    }

    public boolean isPerformingGrab() {
        return this.bossAttackState() == BossAttack.GRAB;
    }

    private int chargeAnimationWindup() {
        if (this.bossAttackState() == BossAttack.RING_CHARGE) {
            return 30;
        }
        if ((Integer)this.getEntityData().get(DATA_CORRIDOR_CHARGE_TICKS) > 0) {
            return 18;
        }
        return switch (this.bossAttackState()) {
            case CHARGE -> (Integer)this.getEntityData().get(DATA_CHARGE_WINDUP);
            case STAMPEDE -> 30;
            case HORN_RAM -> 28;
            case PAWING, RED_LIGHTNING_CHARGE -> 38;
            default -> 32;
        };
    }

    public boolean isPerformingReach() {
        BossAttack attack = this.bossAttackState();
        return attack == BossAttack.GRAB || attack == BossAttack.CHAIN_GRAPPLE;
    }

    public boolean isHornRamming() {
        return this.bossAttackState() == BossAttack.HORN_RAM;
    }

    public boolean isSpineCharging() {
        BossAttack attack = this.bossAttackState();
        return attack == BossAttack.HORN_RAM || attack == BossAttack.CHARGE || attack == BossAttack.STAMPEDE || attack == BossAttack.RED_LIGHTNING_CHARGE || attack == BossAttack.RAGDOLL_STOMP;
    }

    public boolean isPunchingCombo() {
        return this.bossAttackState() == BossAttack.PUNCH_COMBO;
    }

    public float swordTrailStrength(float partialTick) {
        if (this.bossAttackState() == BossAttack.SPIN_COMBO) {
            return 0.8f;
        }
        if (this.bossAttackState() != BossAttack.SWORD_COMBO || this.weaponSwapTicks() > 0) {
            return 0.0f;
        }
        double frame = MinotaurAnimationTiming.SWORD_COMBO.seconds((float)this.bossAttackAnimationTicks() + partialTick) * 24.0;
        float strength = 0.0f;
        for (int contact : SWORD_CONTACT_FRAMES) {
            strength = Math.max(strength, (float)MathCompat.clamp(1.0 - Math.abs(frame - (double)contact) / 11.0, 0.0, 1.0));
        }
        return strength * strength;
    }

    public boolean isGreekFireLaserActive() {
        return this.bossAttackState() == BossAttack.GREEK_FIRE_LASER;
    }

    public int bossAttackAnimationTicks() {
        return (Integer)this.getEntityData().get(DATA_BOSS_ATTACK_TICKS);
    }

    public int grabAttackTicks() {
        return this.isPerformingReach() ? (Integer)this.getEntityData().get(DATA_BOSS_ATTACK_TICKS) : 0;
    }

    public int grabTargetEntityId() {
        return (Integer)this.getEntityData().get(DATA_GRAB_TARGET_ID);
    }

    public int reachArmSide() {
        return (Integer)this.getEntityData().get(DATA_REACH_ARM);
    }

    private void setBossAttack(BossAttack attack) {
        Level level = this.level();
        if (level instanceof ServerLevel) {
            ServerLevel server = (ServerLevel)level;
            this.broadcastGroundTelegraph(server, new BossTelegraphPayload(this.position(), Vec3.ZERO, 0.0f, 0, 1, this.getId(), 0.0f, 0.0f, 0.0f));
        }
        this.bossAttack = attack;
        this.getEntityData().set(DATA_BOSS_ATTACK, attack.ordinal());
        if (attack == BossAttack.NONE) {
            this.getEntityData().set(DATA_BOSS_ATTACK_TICKS, 0);
            this.getEntityData().set(DATA_GRAB_TARGET_ID, -1);
            this.getEntityData().set(DATA_REACH_ARM, 0);
        }
    }

    private BossAttack bossAttackState() {
        int ordinal = Mth.clamp((int)((Integer)this.getEntityData().get(DATA_BOSS_ATTACK)), (int)0, (int)(BossAttack.values().length - 1));
        return BossAttack.values()[ordinal];
    }

    private void setBossStage(BossStage stage) {
        this.bossStage = stage;
        this.getEntityData().set(DATA_BOSS_STAGE, stage.ordinal());
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController[]{new MinotaurAnimationController(this, (AnimationController.AnimationStateHandler<MinotaurEntity>)((AnimationController.AnimationStateHandler)test -> {
            AnimationState pose = this.animationState();
            RawAnimation animation = switch (pose) {
                default -> throw new IncompatibleClassChangeError();
                case DRAW_SWORD -> DRAW_SWORD_ANIMATION;
                case DRAW_AXE -> DRAW_AXE_ANIMATION;
                case SHEATHE_SWORD -> SHEATHE_SWORD_ANIMATION;
                case SHEATHE_AXE -> SHEATHE_AXE_ANIMATION;
                case RUBBLE -> RUBBLE_ANIMATION;
                case DIES -> DIES_ANIMATION;
                case REVIVE -> REVIVE_ANIMATION;
                case ATTACK -> ATTACK_ANIMATION;
                case VERTICAL_ATTACK -> VERTICAL_ATTACK_ANIMATION;
                case AXE_CHOP -> AXE_CHOP_ANIMATION;
                case AXE_THROW -> AXE_THROW_ANIMATION;
                case SWORD_THROW_LEFT -> LEFT_THROW_ANIMATION;
                case WEAPON_RECALL -> RECALL_ANIMATION;
                case SWORD -> SWORD_ANIMATION;
                case SPIN -> SPIN_ANIMATION;
                case LEAP -> LEAP_ANIMATION;
                case LAND -> LAND_ANIMATION;
                case CHAIN -> CHAIN_ANIMATION;
                case PUNCH -> PUNCH_ANIMATION;
                case PUNCH_SINGLE -> PUNCH_SINGLE_ANIMATION;
                case HORN -> HORN_ANIMATION;
                case WARNING -> WARNING_ANIMATION;
                case CHARGE_RUN -> CHARGE_RUN_ANIMATION;
                case ROAR_START -> ROAR_START_ANIMATION;
                case BELCH -> BELCH_ANIMATION;
                case BACK_KICK -> BACK_KICK_ANIMATION;
                case CHASE -> RUN_ANIMATION;
                case WALK -> WALK_ANIMATION;
                case IDLE -> IDLE_ANIMATION;
            };
            double partial = test.getPartialTick();
            double age = (double)this.tickCount + partial;
            double observed = this.animationPhaseTick(pose) + (partial == 1.0 ? 0.0 : partial);
            if (this.clientAnimationPose != pose) {
                this.clientAnimationPose = pose;
                this.clientPoseStartAge = age;
                this.clientPoseStartTick = observed;
                this.clientPoseAge = 0.0;
            }
            double poseAge = this.clientPoseAge = Math.max(this.clientPoseAge, Math.max(0.0, age - this.clientPoseStartAge));
            double ticks = this.clientPoseStartTick + poseAge;
            double seconds = this.animationSeconds(pose, ticks);
            if (pose == AnimationState.WALK || pose == AnimationState.CHASE || pose == AnimationState.CHARGE_RUN) {
                seconds = Math.max(0.0, (double)(this.tickCount - this.footstepStartTick) + partial) / 20.0 % (pose == AnimationState.WALK ? 2.439 : 1.343);
            }
            if (this.doorEntryTicks() > 0 && pose != AnimationState.IDLE) {
                seconds = MinotaurEntranceMotion.animationSeconds(Double.isFinite(this.clientEntryVisualTime) ? this.clientEntryVisualTime : (double)(this.doorEntryTicks() - 1) + partial);
            }
            if (this.hasReplayAnimationClock()) {
                seconds = this.replayPoseSeconds(pose);
                poseAge = 6.0;
            }
            ((MinotaurAnimationController)test.getController()).entryBlend(this.doorEntryTicks() > 0 && !this.hasReplayAnimationClock(), pose);
            test.setControllerSpeed(1.0f);
            PlayState result = test.setAndContinue(animation);
            ((MinotaurAnimationController)test.getController()).samplePose(seconds, poseAge, this.hasReplayAnimationClock() && pose == AnimationState.IDLE);
            return result;
        }))});
    }

    private double animationPhaseTick(AnimationState pose) {
        if (this.weaponSwapTicks() > 0) {
            return this.isSheathingWeapon() ? (double)this.weaponSwapTicks() : (double)(this.weaponSwapTicks() - this.weaponSheathTicks());
        }
        if (pose == AnimationState.DIES) {
            return ((Integer)this.getEntityData().get(DATA_BOSS_STAGE)).intValue() == BossStage.DEFEATED.ordinal() ? (double)this.bossAttackAnimationTicks() : (double)this.collapseAnimationTicks();
        }
        if (pose == AnimationState.REVIVE) {
            return Math.max(0, this.collapseAnimationTicks() - 138);
        }
        if (pose == AnimationState.ROAR_START && this.doorEntryTicks() > 0) {
            return this.doorEntryTicks() - 1;
        }
        if (pose == AnimationState.WARNING && (Integer)this.getEntityData().get(DATA_CORRIDOR_CHARGE_TICKS) > 0) {
            return ((Integer)this.getEntityData().get(DATA_CORRIDOR_CHARGE_TICKS)).intValue();
        }
        if (pose == AnimationState.LAND) {
            return this.bossAttackAnimationTicks() - (Integer)this.getEntityData().get(DATA_LEAP_LANDING);
        }
        if (pose == AnimationState.LEAP && this.bossAttackState() == BossAttack.RAGDOLL_STOMP) {
            return Math.max(0, this.bossAttackAnimationTicks() - 18);
        }
        return this.bossAttackAnimationTicks();
    }

    private double animationSeconds(AnimationState pose, double tick) {
        return switch (pose) {
            case DRAW_SWORD -> MinotaurAnimationTiming.DRAW_SWORD.seconds(tick);
            case DRAW_AXE -> MinotaurAnimationTiming.DRAW_AXE.seconds(tick);
            case SHEATHE_SWORD -> MinotaurAnimationTiming.SHEATHE_SWORD.seconds(tick);
            case SHEATHE_AXE -> MinotaurAnimationTiming.SHEATHE_AXE.seconds(tick);
            case ATTACK -> MinotaurAnimationTiming.CLEAVE.seconds(tick);
            case AXE_CHOP -> MinotaurAnimationTiming.CHOP.seconds(tick);
            case VERTICAL_ATTACK -> MinotaurAnimationTiming.SLAM.seconds(tick);
            case AXE_THROW -> MinotaurAnimationTiming.THROW.seconds(tick);
            case SWORD_THROW_LEFT -> MinotaurAnimationTiming.THROW.seconds(Math.max(0.0, tick - 30.0));
            case WEAPON_RECALL -> Math.min(0.5416666666666666, tick / 20.0);
            case SWORD -> MinotaurAnimationTiming.SWORD_COMBO.seconds(tick);
            case PUNCH -> MinotaurAnimationTiming.COMBO.seconds(tick);
            case SPIN -> MinotaurAnimationTiming.SPIN.seconds(tick);
            case PUNCH_SINGLE -> MinotaurAnimationTiming.PUNCH.seconds(tick);
            case BACK_KICK -> MinotaurAnimationTiming.BACK_KICK.seconds(tick);
            case CHAIN -> (this.bossAttackState() == BossAttack.ARROW_RETURN ? MinotaurAnimationTiming.ARROWS : MinotaurAnimationTiming.CHAIN).seconds(tick);
            case RUBBLE -> MinotaurAnimationTiming.RUBBLE.seconds(tick);
            case WARNING -> MinotaurAnimationTiming.chargeSeconds(tick, this.chargeAnimationWindup());
            case ROAR_START -> {
                if (this.doorEntryTicks() > 0) {
                    yield MinotaurAnimationTiming.ENTRY_ROAR.seconds(tick);
                }
                yield (this.bossAttackState() == BossAttack.GREEK_FIRE_LASER || this.bossAttackState() == BossAttack.FIRE_RINGS ? MinotaurAnimationTiming.FIRE_ROAR : MinotaurAnimationTiming.ROAR).seconds(tick);
            }
            case BELCH -> MinotaurAnimationTiming.BELCH.seconds(tick);
            case LEAP -> MinotaurAnimationTiming.LEAP.seconds(tick);
            case LAND -> MinotaurAnimationTiming.LAND.seconds(tick);
            case DIES -> MinotaurAnimationTiming.DIES.seconds(tick);
            case REVIVE -> MinotaurAnimationTiming.REVIVE.seconds(tick);
            default -> -1.0;
        };
    }

    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.animationCache;
    }

    protected float getStandingEyeHeight(Pose pose, EntityDimensions dimensions) {
        return 2.35f * AsterionConfig.INSTANCE.minotaurScale;
    }

    private static enum BossAttack {
        NONE,
        CLEAVE,
        CHARGE,
        SLAM,
        LEAP,
        SWORD_COMBO,
        SPIN_COMBO,
        GRAB,
        RED_LIGHTNING_CHARGE,
        PAWING,
        STAMPEDE,
        BACK_KICK,
        ARENA_SWEEP,
        RUBBLE_THROW,
        WALL_SHOVE,
        FIRE_RINGS,
        CHAIN_GRAPPLE,
        PUNCH_COMBO,
        HORN_RAM,
        RAGDOLL_STOMP,
        ARROW_RETURN,
        GREEK_FIRE_LASER,
        AXE_THROW,
        SWORD_THROW,
        RETRIEVE_AXE,
        AXE_CHOP,
        PUNCH_SINGLE,
        SMOKE_BELCH,
        RAGE_ROAR,
        SWORD_RECALL,
        SWORD_SWEEP,
        RING_CHARGE;

    }

    public static enum BehaviorPhase {
        DORMANT,
        ROAMING,
        HUNTING,
        WARNING,
        CHASING,
        RETREATING,
        BOSS;

    }

    private static enum BossStage {
        PILLARS,
        COLLAPSE,
        EXTREME,
        DEFEATED;

    }

    public static enum AnimationState {
        IDLE,
        WALK,
        WARNING,
        CHASE,
        ATTACK,
        VERTICAL_ATTACK,
        SWORD,
        SPIN,
        LEAP,
        CHAIN,
        PUNCH,
        HORN,
        AXE_CHOP,
        AXE_THROW,
        SWORD_THROW_LEFT,
        ROAR_START,
        CHARGE_RUN,
        PUNCH_SINGLE,
        LAND,
        DRAW_SWORD,
        DRAW_AXE,
        SHEATHE_SWORD,
        SHEATHE_AXE,
        RUBBLE,
        DIES,
        REVIVE,
        BELCH,
        BACK_KICK,
        WEAPON_RECALL;

    }

    private static enum GrabThrowStyle {
        ARENA,
        SKY;

    }

    private static enum StalkMode {
        PATROLLING,
        SHADOWING,
        OBSERVING,
        FLANKING,
        INTERCEPTING,
        VANISHING;

    }

    private static final class HeavyMoveControl
    extends MoveControl {
        private final MinotaurEntity minotaur;
        private float angularVelocity;
        private float lastError;

        private HeavyMoveControl(MinotaurEntity minotaur) {
            super((Mob)minotaur);
            this.minotaur = minotaur;
        }

        public void tick() {
            BehaviorPhase phase;
            if (this.minotaur.bossAttack == BossAttack.LEAP || this.minotaur.behaviorPhase() == BehaviorPhase.BOSS && (this.minotaur.bossStage == BossStage.COLLAPSE || this.minotaur.bossAttack != BossAttack.NONE && this.minotaur.bossAttack != BossAttack.RETRIEVE_AXE)) {
                this.operation = MoveControl.Operation.WAIT;
                this.minotaur.xxa = 0.0f;
                this.minotaur.zza = 0.0f;
                this.minotaur.setJumping(false);
                return;
            }
            float previousYaw = this.minotaur.getYRot();
            boolean moving = this.operation == MoveControl.Operation.MOVE_TO || this.operation == MoveControl.Operation.JUMPING;
            super.tick();
            if (this.minotaur.behaviorPhase() == BehaviorPhase.BOSS) {
                this.minotaur.setJumping(false);
                if (this.operation == MoveControl.Operation.JUMPING) {
                    this.operation = MoveControl.Operation.WAIT;
                }
            }
            if (moving) {
                this.minotaur.setSpeed((float)MinotaurEntity.movementAttributeFor(this.minotaur.runningLocomotion() ? 7.0 : 4.0));
            }
            if ((phase = this.minotaur.behaviorPhase()) != BehaviorPhase.CHASING && phase != BehaviorPhase.BOSS && phase != BehaviorPhase.ROAMING && phase != BehaviorPhase.HUNTING) {
                this.angularVelocity *= 0.55f;
                return;
            }
            float desiredYaw = this.minotaur.getYRot();
            float error = Mth.wrapDegrees((float)(desiredYaw - previousYaw));
            float turnRate = switch (phase) {
                case CHASING -> 8.2f + (float)this.minotaur.rage() * 0.18f;
                case BOSS -> 4.4f + (float)this.minotaur.rage() * 0.13f;
                default -> 3.6f + (float)this.minotaur.rage() * 0.08f;
            };
            float targetVelocity = Mth.clamp((float)error, (float)(-turnRate), (float)turnRate);
            if (Math.signum(error) != Math.signum(this.lastError) && Math.abs(error) > 7.0f) {
                this.angularVelocity *= 0.28f;
            }
            this.angularVelocity = Mth.lerp((float)0.34f, (float)this.angularVelocity, (float)targetVelocity);
            if (Math.abs(error) < 0.45f) {
                this.angularVelocity *= 0.42f;
            }
            float smoothed = previousYaw + this.angularVelocity;
            this.minotaur.setYRot(smoothed);
            this.minotaur.setYBodyRot(smoothed);
            this.lastError = error;
        }
    }

    private static enum CombatRange {
        CLOSE,
        MEDIUM,
        FAR;

    }
}

