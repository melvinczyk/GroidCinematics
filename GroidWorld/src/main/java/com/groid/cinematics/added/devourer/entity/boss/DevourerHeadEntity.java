package com.groid.cinematics.added.devourer.entity.boss;

import it.unimi.dsi.fastutil.longs.LongCollection;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import com.groid.cinematics.added.devourer.Dog;
import com.groid.cinematics.added.devourer.DogConfig;
import com.groid.cinematics.added.devourer.client.DogGlowColor;
import com.groid.cinematics.added.devourer.client.render.WarpRingEffects;
import com.groid.cinematics.added.devourer.entity.boss.DevourerPhase;
import com.groid.cinematics.added.devourer.entity.boss.goals.DevourerPhaseGoal;
import com.groid.cinematics.added.devourer.entity.segment.DevourerSegmentEntity;
import com.groid.cinematics.added.devourer.event.EnchantDevourHandler;
import com.groid.cinematics.added.devourer.network.ClientboundBossQuotePacket;
import com.groid.cinematics.added.devourer.network.ClientboundPhase2Packet;
import com.groid.cinematics.added.devourer.network.DogHitTracker;
import com.groid.cinematics.added.devourer.network.DogNetwork;
import com.groid.cinematics.added.devourer.registry.ModDamageTypes;
import com.groid.cinematics.added.devourer.registry.ModEntities;
import com.groid.cinematics.added.devourer.registry.ModSounds;
import com.groid.cinematics.added.devourer.taunt.TauntLibrary;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.advancements.Advancement;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.world.ForgeChunkManager;
import net.minecraftforge.registries.ForgeRegistries;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class DevourerHeadEntity
extends Monster
implements GeoEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache((GeoAnimatable)this);
    public static final float RENDER_SCALE = 4.0f;
    public static final int DEFAULT_SEGMENT_COUNT = 102;
    public static final double DEFAULT_SEGMENT_SPACING = 3.28125;
    private int segmentCount = 102;
    private double segmentSpacing = 3.28125;
    private static final double MIN_RECORD_DISTANCE = 0.05;
    private static final EntityDataAccessor<Integer> DATA_PHASE = SynchedEntityData.defineId(DevourerHeadEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_ENRAGED = SynchedEntityData.defineId(DevourerHeadEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_PHASE2 = SynchedEntityData.defineId(DevourerHeadEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> DATA_VORTEX_X = SynchedEntityData.defineId(DevourerHeadEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_VORTEX_Y = SynchedEntityData.defineId(DevourerHeadEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_VORTEX_Z = SynchedEntityData.defineId(DevourerHeadEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_DEATH_BUDGET = SynchedEntityData.defineId(DevourerHeadEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_CHARGE_TELL = SynchedEntityData.defineId(DevourerHeadEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final int P2_HIT_GRACE_TICKS = 70;
    public static final float EULOGY_HEALTH_FRACTION = 0.05f;
    private static final ResourceLocation SLAYER_ADVANCEMENT = new ResourceLocation("groidcinematics", "devourer/slayer_of_god");
    private static final double ACHIEVEMENT_MIN_FRACTION = 0.02;
    private static final double ACHIEVEMENT_FAIR_SHARE = 0.25;
    private final Map<UUID, Float> damageContribution = new HashMap<UUID, Float>();
    private float playerDamageScale = 1.0f;
    private final List<UUID> segmentUUIDs = new ArrayList<UUID>();
    private final Deque<HistoryEntry> history = new ArrayDeque<HistoryEntry>();
    private boolean segmentsSpawned = false;
    private static final int CHUNK_TICKET_INTERVAL_TICKS = 5;
    private static final int CHUNK_LOOKAHEAD_TICKS = 15;
    private static final int MAX_FORCED_CHUNKS = 96;
    private static final int FORCED_CHUNK_HARD_CAP = 384;
    private static final int FORCED_CHUNK_MARGIN = 16;
    private final LongSet forcedChunks = new LongOpenHashSet();
    private final LongSet loadedChunks = new LongOpenHashSet();
    private static final int HEAD_TICKING_RADIUS = 2;
    private final ServerBossEvent bossEvent = new ServerBossEvent(this.getDisplayName(), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS);
    private boolean configStatsApplied = false;
    private int abandonedTicks = 0;
    private boolean departing = false;
    private boolean devourCutscene = false;
    private Vec3 devourEatPos = Vec3.ZERO;
    private boolean devourFirstKill = false;
    @org.jetbrains.annotations.Nullable
    private UUID devourPreyId = null;
    private boolean killOnLoad = false;
    private static final int CLIENT_LERP_MAX_STEPS = 2;
    private boolean forwardingSegmentDamage = false;
    private long lastServerTickGameTime = Long.MIN_VALUE;
    private static final int TAUNT_RANGE = 128;
    private static final int GRAVITY_AURA_INTERVAL_TICKS = 40;
    private static final int DESPAWN_CHECK_INTERVAL_TICKS = 20;
    private int playerHitTally = 0;
    private int tauntCooldown = 0;
    private boolean taunted75 = false;
    private boolean taunted25 = false;
    private boolean tauntedP2Hit = false;
    private int p2HitGraceTicks = 0;
    private static final int TAUNT_LOCK_TICKS = 192;
    private int tauntLockTicks = 0;
    private int tauntIntervalTicks = 0;
    private final Map<UUID, Float> threat = new HashMap<UUID, Float>();
    private int targetPickCooldown = 0;
    private int targetDwell = 0;
    private static final double TARGET_SEARCH_OVERSHOOT = 2.0;
    private static final float THREAT_DECAY_PER_TICK = 0.997f;
    private static final int TARGET_REPICK_TICKS = 10;
    private static final int TARGET_MIN_DWELL_TICKS = 60;
    private static final double TARGET_SWITCH_MARGIN = 0.35;
    private static final float DESPERATION_HEALTH_FRACTION = 0.25f;
    private long lastNoPreyReport = Long.MIN_VALUE;
    private static final int NO_PREY_REPORT_INTERVAL = 100;
    private boolean reportedRejectedTarget = false;
    private boolean restoreDaylightCycle = false;
    private boolean stoleWeather = false;
    private boolean restoreWeatherCycle = false;
    private boolean previousRaining = false;
    private boolean previousThundering = false;
    private static final int SUMMON_WEATHER_TICKS = 24000;
    private static final int COMMAND_PERMISSION_LEVEL = 4;
    private static final double SPAWN_COIL_RADIUS = 12.0;
    private static final double SPAWN_COIL_STEP = 2.0;
    private static final double SPAWN_COIL_RISE_PER_LOOP = 3.5;
    private List<LivingEntity> contactCandidates = List.of();
    private static final double CONTACT_QUERY_PADDING = 12.0;
    public static final byte EVENT_WARP_BURST = 61;
    public static final byte EVENT_WARP_TRAIL = 62;
    private boolean funeralStarted = false;
    @Nullable
    private DamageSource deathCause = null;

    private double requiredPathLength() {
        return (double)(this.segmentCount + 2) * this.segmentSpacing;
    }

    private double chunkWalkStep() {
        return this.segmentSpacing * 0.5;
    }

    public static double configuredBodyLength() {
        return (double)((Integer)DogConfig.COMMON.segmentCount.get()).intValue() * (Double)DogConfig.COMMON.segmentSpacing.get();
    }

    private int maxForcedChunks() {
        int needed = (int)Math.ceil(this.requiredPathLength() / 16.0) + 16;
        return Math.min(384, Math.max(96, needed));
    }

    public DevourerHeadEntity(EntityType<? extends DevourerHeadEntity> type, Level level) {
        super(type, level);
        this.xpReward = 50;
        this.setNoGravity(true);
        this.noPhysics = true;
        this.setPersistenceRequired();
        this.lookControl = new LookControl((Mob)this){

            public void tick() {
            }
        };
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 500.0).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.ATTACK_DAMAGE, 10.0).add(Attributes.FOLLOW_RANGE, 256.0);
    }

    private void applyConfigStats() {
        int extra = Math.max(0, this.countNearbyPlayers() - 1);
        double healthScale = Math.pow((Double)DogConfig.COMMON.coopHealthMultiplierPerPlayer.get(), extra);
        this.playerDamageScale = (float)Math.pow((Double)DogConfig.COMMON.coopDamageMultiplierPerPlayer.get(), extra);
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue((Double)DogConfig.COMMON.maxHealth.get() * healthScale);
        this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(((Double)DogConfig.COMMON.biteDamage.get()).doubleValue());
        this.getAttribute(Attributes.ARMOR).setBaseValue(((Double)DogConfig.COMMON.armor.get()).doubleValue());
        this.getAttribute(Attributes.ARMOR_TOUGHNESS).setBaseValue(((Double)DogConfig.COMMON.armorToughness.get()).doubleValue());
        this.segmentCount = (Integer)DogConfig.COMMON.segmentCount.get();
        this.segmentSpacing = (Double)DogConfig.COMMON.segmentSpacing.get();
        this.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(((Double)DogConfig.COMMON.knockbackResistance.get()).doubleValue());
        this.setHealth(this.getMaxHealth());
        Dog.LOGGER.info("Devourer summoned: {} player(s) counted within {} blocks -> health {} (base {} x{})", new Object[]{extra + 1, ((Double)DogConfig.COMMON.coopPlayerRange.get()).intValue(), (int)this.getMaxHealth(), (int)((Double)DogConfig.COMMON.maxHealth.get()).doubleValue(), String.format("%.2f", healthScale)});
    }

    public int getDeathBudget() {
        return (Integer)this.entityData.get(DATA_DEATH_BUDGET);
    }

    private void setDeathBudget(int value) {
        this.entityData.set(DATA_DEATH_BUDGET, value);
    }

    public boolean isDeparting() {
        return this.departing;
    }

    public int spendDeath() {
        if (DogConfig.COMMON.despawnMode() != DogConfig.DespawnMode.DEATH_COUNTDOWN || this.getDeathBudget() < 0) {
            return -1;
        }
        this.setDeathBudget(Math.max(0, this.getDeathBudget() - 1));
        return this.getDeathBudget();
    }

    private void initDeathBudget() {
        double raw = (double)(this.countNearbyPlayers() * (Integer)DogConfig.COMMON.deathBudgetPerPlayer.get()) * (Double)DogConfig.COMMON.deathBudgetMultiplier.get();
        this.setDeathBudget(Math.max((Integer)DogConfig.COMMON.deathBudgetMinimum.get(), (int)Math.round(raw)));
    }

    private void tickDespawnRules() {
        Level level;
        if (this.departing || !((level = this.level()) instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        DevourerPhase phase = this.getPhase();
        if (phase == DevourerPhase.TRANSITION || phase == DevourerPhase.DYING || phase == DevourerPhase.DEVOUR || phase == DevourerPhase.INTRO) {
            return;
        }
        switch (DogConfig.COMMON.despawnMode()) {
            case NEVER: {
                break;
            }
            case ABANDONED: {
                double radius = (Double)DogConfig.COMMON.despawnRadius.get();
                boolean anyone = false;
                for (ServerPlayer player : serverLevel.players()) {
                    if (!player.isAlive() || player.isSpectator() || !(player.distanceToSqr((Entity)this) < radius * radius)) continue;
                    anyone = true;
                    break;
                }
                if (anyone) {
                    this.abandonedTicks = 0;
                    break;
                }
                this.abandonedTicks += 20;
                if (this.abandonedTicks < (Integer)DogConfig.COMMON.despawnGraceSeconds.get() * 20) break;
                this.beginDeparture("no living player within " + (int)radius + " blocks");
                break;
            }
            case DEATH_COUNTDOWN: {
                if (this.getDeathBudget() < 0) {
                    this.initDeathBudget();
                    break;
                }
                if (this.getDeathBudget() != 0) break;
                this.beginDeparture("the party spent its death budget");
            }
        }
    }

    public void beginDeparture(String reason) {
        if (this.departing || this.level().isClientSide) {
            return;
        }
        this.departing = true;
        this.setInvulnerable(true);
        this.setPhase(DevourerPhase.DEPARTING);
        Dog.LOGGER.info("Devourer departing: {}", reason);
    }

    public void finishDeparture() {
        if (this.level().isClientSide) {
            return;
        }
        this.remove(Entity.RemovalReason.DISCARDED);
    }

    private int countNearbyPlayers() {
        Level level = this.level();
        if (!(level instanceof ServerLevel)) {
            return 1;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        double range = (Double)DogConfig.COMMON.coopPlayerRange.get();
        boolean countCreative = (Boolean)DogConfig.COMMON.coopCountCreativePlayers.get();
        int count = 0;
        for (ServerPlayer player : serverLevel.players()) {
            if (!player.isAlive() || player.isSpectator() || !countCreative && player.isCreative() || !(player.distanceToSqr((Entity)this) < range * range)) continue;
            ++count;
        }
        return Math.max(1, count);
    }

    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_PHASE, DevourerPhase.IDLE.ordinal());
        this.entityData.define(DATA_ENRAGED, false);
        this.entityData.define(DATA_PHASE2, false);
        this.entityData.define(DATA_DEATH_BUDGET, -1);
        this.entityData.define(DATA_CHARGE_TELL, ChargeTell.NONE.ordinal());
        this.entityData.define(DATA_VORTEX_X, Float.valueOf(0.0f));
        this.entityData.define(DATA_VORTEX_Y, Float.valueOf(0.0f));
        this.entityData.define(DATA_VORTEX_Z, Float.valueOf(0.0f));
    }

    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, (Goal)new DevourerPhaseGoal(this));
    }

    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    public boolean isPushable() {
        return false;
    }

    public boolean isNoGravity() {
        return true;
    }

    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    public void travel(Vec3 input) {
        if (this.isEffectiveAi()) {
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.91));
        }
    }

    public DevourerPhase getPhase() {
        return DevourerPhase.values()[(Integer)this.entityData.get(DATA_PHASE)];
    }

    public void setPhase(DevourerPhase phase) {
        this.entityData.set(DATA_PHASE, phase.ordinal());
    }

    public ChargeTell getChargeTell() {
        int ordinal = (Integer)this.entityData.get(DATA_CHARGE_TELL);
        ChargeTell[] values = ChargeTell.values();
        return ordinal >= 0 && ordinal < values.length ? values[ordinal] : ChargeTell.NONE;
    }

    public void setChargeTell(ChargeTell tell) {
        if (this.getChargeTell() != tell) {
            this.entityData.set(DATA_CHARGE_TELL, tell.ordinal());
        }
    }

    public boolean isEnraged() {
        return (Boolean)this.entityData.get(DATA_ENRAGED);
    }

    public void setEnraged(boolean enraged) {
        if (enraged) {
            this.entityData.set(DATA_ENRAGED, true);
        }
    }

    public void markDevourCutscene(Vec3 eatPos, boolean firstKill) {
        this.devourCutscene = true;
        this.devourEatPos = eatPos;
        this.devourFirstKill = firstKill;
        this.setPhase(DevourerPhase.DEVOUR);
        this.bossEvent.setVisible(false);
    }

    public boolean isDevourCutscene() {
        return this.devourCutscene;
    }

    public Vec3 getDevourEatPos() {
        return this.devourEatPos;
    }

    public boolean isDevourFirstKill() {
        return this.devourFirstKill;
    }

    public void setDevourPrey(@org.jetbrains.annotations.Nullable UUID preyId) {
        this.devourPreyId = preyId;
    }

    @org.jetbrains.annotations.Nullable
    public UUID getDevourPreyId() {
        return this.devourPreyId;
    }

    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps, boolean teleport) {
        super.lerpTo(x, y, z, yRot, xRot, Math.min(steps, 2), teleport);
    }

    public boolean canBeAffected(MobEffectInstance instance) {
        ResourceLocation id = ForgeRegistries.MOB_EFFECTS.getKey(instance.getEffect());
        if (id != null) {
            if (((List)DogConfig.COMMON.blockedEffects.get()).contains(id.toString())) {
                return false;
            }
            if (((Boolean)DogConfig.COMMON.blockVanillaEffects.get()).booleanValue() && "minecraft".equals(id.getNamespace())) {
                return false;
            }
        }
        return super.canBeAffected(instance);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public boolean acceptSegmentHit(DamageSource source, float amount) {
        this.invulnerableTime = 0;
        this.forwardingSegmentDamage = true;
        try {
            boolean bl = this.hurt(source, amount);
            return bl;
        }
        finally {
            this.forwardingSegmentDamage = false;
        }
    }

    public boolean isCinematicallyInvulnerable() {
        DevourerPhase phase = this.getPhase();
        return phase == DevourerPhase.TRANSITION || phase == DevourerPhase.DYING || phase == DevourerPhase.DEVOUR || phase == DevourerPhase.DEPARTING;
    }

    public boolean shouldRenderAtSqrDistance(double distanceSqr) {
        return true;
    }

    public boolean isAlwaysTicking() {
        return true;
    }

    public long lastServerTickGameTime() {
        return this.lastServerTickGameTime;
    }

    public static boolean isBossPart(Entity entity) {
        return entity instanceof DevourerHeadEntity || entity instanceof DevourerSegmentEntity;
    }

    public boolean isPhaseTwo() {
        return (Boolean)this.entityData.get(DATA_PHASE2);
    }

    public void setPhaseTwo() {
        this.entityData.set(DATA_PHASE2, true);
        this.p2HitGraceTicks = 70;
    }

    public float damageMultiplier() {
        float p2 = this.isPhaseTwo() ? ((Double)DogConfig.COMMON.phase2DamageMultiplier.get()).floatValue() : 1.0f;
        return DevourerHeadEntity.globalDamageMultiplier() * p2 * this.playerDamageScale;
    }

    public static float globalDamageMultiplier() {
        return ((Double)DogConfig.COMMON.attackDamageMultiplier.get()).floatValue();
    }

    public Vec3 getVortexPos() {
        return new Vec3((double)((Float)this.entityData.get(DATA_VORTEX_X)).floatValue(), (double)((Float)this.entityData.get(DATA_VORTEX_Y)).floatValue(), (double)((Float)this.entityData.get(DATA_VORTEX_Z)).floatValue());
    }

    public void setVortexPos(Vec3 pos) {
        this.entityData.set(DATA_VORTEX_X, Float.valueOf((float)pos.x));
        this.entityData.set(DATA_VORTEX_Y, Float.valueOf((float)pos.y));
        this.entityData.set(DATA_VORTEX_Z, Float.valueOf((float)pos.z));
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController[]{new AnimationController((GeoAnimatable)this, "phase_controller", 5, this::phaseAnimationPredicate)});
        controllers.add(new AnimationController[]{new AnimationController((GeoAnimatable)this, "attack_controller", 0, state -> PlayState.STOP).triggerableAnim("attack", RawAnimation.begin().thenPlay("attack"))});
    }

    private PlayState phaseAnimationPredicate(AnimationState<DevourerHeadEntity> state) {
        String animationName;
        if (this.isEnraged()) {
            animationName = "enrage";
        } else {
            animationName = switch (this.getPhase()) {
                case IDLE -> "idle";
                case PASSIVE -> "passive";
                case AGGRESSIVE -> "aggressive";
                case LASER -> "aggressive";
                case TRANSITION -> "aggressive";
                case MAELSTROM -> "aggressive";
                case INTRO -> "idle";
                case DYING -> "idle";
                case DEPARTING -> "idle";
                case DEVOUR -> "aggressive";
            };
        }
        state.getController().setAnimation(RawAnimation.begin().thenLoop(animationName));
        return PlayState.CONTINUE;
    }

    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    public void tick() {
        super.tick();
        Level level = this.level();
        if (level instanceof ServerLevel) {
            ServerLevel tickedLevel = (ServerLevel)level;
            this.lastServerTickGameTime = tickedLevel.getGameTime();
        }
        this.yBodyRot = this.getYRot();
        this.yHeadRot = this.getYRot();
    }

    public void aiStep() {
        boolean noCombat;
        super.aiStep();
        if (this.level().isClientSide) {
            return;
        }
        if (this.killOnLoad) {
            this.discard();
            return;
        }
        if (this.segmentUUIDs.isEmpty() && !this.segmentsSpawned) {
            if (!this.configStatsApplied) {
                this.applyConfigStats();
                if (DogConfig.COMMON.despawnMode() == DogConfig.DespawnMode.DEATH_COUNTDOWN) {
                    this.initDeathBudget();
                }
                this.configStatsApplied = true;
            }
            this.spawnSegmentChain();
            if (this.devourCutscene) {
                this.beginDevour();
            } else {
                this.beginIntro();
                this.seizeTheSun();
                this.seizeTheSky();
                this.runConfiguredCommands((List)DogConfig.COMMON.summonCommands.get(), "summon");
            }
            this.segmentsSpawned = true;
        }
        this.recordPathHistory();
        this.updateSegmentFollowTargets();
        boolean bl = noCombat = this.getPhase() == DevourerPhase.TRANSITION || this.getPhase() == DevourerPhase.DYING || this.getPhase() == DevourerPhase.INTRO || this.getPhase() == DevourerPhase.DEVOUR || this.getPhase() == DevourerPhase.DEPARTING;
        if (!noCombat && ((Boolean)DogConfig.COMMON.contactDamageEnabled.get()).booleanValue()) {
            this.doContactDamage();
        }
        if (this.hasGlowingTag() != this.shouldGlow()) {
            this.setGlowingTag(this.shouldGlow());
        }
        if (this.tickCount % 5 == 0) {
            this.updateForcedChunks();
        }
        if (this.tickCount % 20 == 0) {
            this.tickDespawnRules();
        }
        this.tickTaunts();
        this.tickRegen();
        this.decayThreat();
        this.updateThreatTarget();
        if (!noCombat && this.tickCount % 40 == 0) {
            this.applyGravityAura();
        }
        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
    }

    private void tickTaunts() {
        if (this.tauntCooldown > 0) {
            --this.tauntCooldown;
        }
        if (this.p2HitGraceTicks > 0) {
            --this.p2HitGraceTicks;
        }
        if (this.tauntLockTicks > 0) {
            --this.tauntLockTicks;
        }
        if (!((Boolean)DogConfig.COMMON.tauntsEnabled.get()).booleanValue()) {
            return;
        }
        this.tickIntervalTaunts();
        float hp = this.getHealth() / this.getMaxHealth();
        if (!this.taunted75 && hp < 0.75f) {
            this.taunted75 = true;
            this.broadcastScriptedTaunt("dog.taunt.hp75", false);
        }
        if (!this.taunted25 && hp < 0.25f) {
            this.taunted25 = true;
            this.broadcastScriptedTaunt("dog.taunt.hp25", true);
        }
    }

    private void tickRegen() {
        DogConfig.Common config = DogConfig.COMMON;
        double amount = (Double)config.regenAmount.get();
        if (amount <= 0.0 || this.devourCutscene || !this.isAlive()) {
            return;
        }
        if (this.tickCount % (Integer)config.regenIntervalTicks.get() != 0) {
            return;
        }
        DevourerPhase phase = this.getPhase();
        if (phase == DevourerPhase.IDLE || phase == DevourerPhase.INTRO || phase == DevourerPhase.TRANSITION || phase == DevourerPhase.DYING || phase == DevourerPhase.DEVOUR || phase == DevourerPhase.DEPARTING) {
            return;
        }
        if (this.getRandom().nextDouble() >= (Double)config.regenChance.get()) {
            return;
        }
        if (this.getHealth() < this.getMaxHealth()) {
            this.heal((float)amount);
        }
    }

    private void tickIntervalTaunts() {
        if (DogConfig.COMMON.tauntTrigger() != DogConfig.TauntTrigger.INTERVAL) {
            return;
        }
        DevourerPhase phase = this.getPhase();
        if (phase == DevourerPhase.IDLE || phase == DevourerPhase.INTRO || phase == DevourerPhase.TRANSITION || phase == DevourerPhase.DYING || phase == DevourerPhase.DEVOUR || phase == DevourerPhase.DEPARTING) {
            return;
        }
        if (--this.tauntIntervalTicks > 0) {
            return;
        }
        this.tauntIntervalTicks = (Integer)DogConfig.COMMON.tauntIntervalSeconds.get() * 20;
        ++this.playerHitTally;
        this.tryPooledTaunt(false);
    }

    public void broadcastScriptedTaunt(String key, boolean impact) {
        this.tauntLockTicks = 192;
        this.broadcastTaunt(key, impact);
    }

    public void onDealtPlayerHit() {
        boolean counts;
        boolean bl = counts = DogConfig.COMMON.tauntTrigger() != DogConfig.TauntTrigger.INTERVAL;
        if (counts) {
            ++this.playerHitTally;
        }
        if (this.isPhaseTwo() && !this.tauntedP2Hit) {
            if (this.p2HitGraceTicks > 0) {
                return;
            }
            this.tauntedP2Hit = true;
            this.broadcastScriptedTaunt("dog.taunt.p2hit", true);
            return;
        }
        if (counts) {
            this.tryPooledTaunt(true);
        }
    }

    public void onDealtPlayerDamage() {
        if (DogConfig.COMMON.tauntTrigger() != DogConfig.TauntTrigger.ANY_DAMAGE) {
            return;
        }
        ++this.playerHitTally;
        this.tryPooledTaunt(true);
    }

    private void tryPooledTaunt(boolean useHitCooldown) {
        DogConfig.Common config = DogConfig.COMMON;
        if (this.tauntLockTicks > 0) {
            return;
        }
        if (!((Boolean)config.tauntsEnabled.get()).booleanValue() || useHitCooldown && this.tauntCooldown > 0 || (double)this.getHealth() > (double)this.getMaxHealth() * (Double)config.tauntHealthThreshold.get()) {
            return;
        }
        if (useHitCooldown) {
            this.tauntCooldown = (Integer)config.tauntCooldownSeconds.get() * 20;
        }
        if (this.playerHitTally >= (Integer)config.tauntTier3Hits.get()) {
            this.broadcastTaunt(this.pick(TauntLibrary.Category.TIER3), true);
        } else if (this.playerHitTally >= (Integer)config.tauntTier2Hits.get()) {
            this.broadcastTaunt(this.pick(TauntLibrary.Category.TIER2), false);
        } else {
            this.broadcastTaunt(this.pick(TauntLibrary.Category.TIER1), false);
        }
    }

    private String pick(TauntLibrary.Category category) {
        return TauntLibrary.pick(category, this.getRandom());
    }

    public boolean hurt(DamageSource source, float amount) {
        Player player;
        boolean result;
        if (this.isCinematicallyInvulnerable() && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return false;
        }
        if (!(this.level().isClientSide || this.forwardingSegmentDamage || DogHitTracker.claim(source, (Entity)this))) {
            return false;
        }
        UUID attacker = DogHitTracker.responsiblePlayer(source);
        if (attacker != null) {
            amount *= ((Double)DogConfig.COMMON.playerDamageMultiplier.get()).floatValue();
        }
        if ((result = super.hurt(source, amount)) && !this.level().isClientSide && attacker != null && (player = this.level().getPlayerByUUID(attacker)) != null && !player.isCreative() && !player.isSpectator()) {
            this.threat.merge(attacker, Float.valueOf(amount), Float::sum);
            this.damageContribution.merge(attacker, Float.valueOf(amount), Float::sum);
        }
        return result;
    }

    private void decayThreat() {
        if (this.threat.isEmpty()) {
            return;
        }
        Iterator<Map.Entry<UUID, Float>> it = this.threat.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Float> entry = it.next();
            float v = entry.getValue().floatValue() * 0.997f;
            if (v < 0.5f) {
                it.remove();
                continue;
            }
            entry.setValue(Float.valueOf(v));
        }
    }

    private void updateThreatTarget() {
        Player chosen;
        ++this.targetDwell;
        if (this.targetPickCooldown > 0) {
            --this.targetPickCooldown;
            return;
        }
        this.targetPickCooldown = 10;
        double range = this.getAttributeValue(Attributes.FOLLOW_RANGE) * 2.0;
        double rangeSqr = range * range;
        ArrayList<Player> prey = new ArrayList<Player>();
        for (Player player : this.level().players()) {
            if (!this.isValidPrey(player) || !(player.distanceToSqr((Entity)this) <= rangeSqr)) continue;
            prey.add(player);
        }
        if (prey.isEmpty()) {
            this.reportNoPrey(range);
            this.setTarget(null);
            return;
        }
        LivingEntity current = this.getTarget();
        if (this.getHealth() / this.getMaxHealth() < 0.25f) {
            chosen = Collections.min(prey, Comparator.comparingDouble(LivingEntity::getHealth));
        } else {
            Player cur;
            Player best = Collections.max(prey, Comparator.comparingDouble(this::threatScore));
            if (current instanceof Player && prey.contains(cur = (Player)current)) {
                boolean outThreatened = this.threatScore(best) > this.threatScore(cur) * 1.35;
                chosen = best != cur && outThreatened && this.targetDwell >= 60 ? best : cur;
            } else {
                chosen = best;
            }
        }
        if (chosen != current) {
            this.setTarget((LivingEntity)chosen);
            this.targetDwell = 0;
            this.reportRejectedTarget(chosen);
        }
    }

    private void reportNoPrey(double range) {
        Level level = this.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        List<ServerPlayer> all = serverLevel.players();
        if (all.isEmpty()) {
            return;
        }
        long now = serverLevel.getGameTime();
        if (now - this.lastNoPreyReport < 100L) {
            return;
        }
        this.lastNoPreyReport = now;
        Player nearest = null;
        double nearestSqr = Double.MAX_VALUE;
        for (Player player : all) {
            double d = player.distanceToSqr((Entity)this);
            if (!(d < nearestSqr)) continue;
            nearestSqr = d;
            nearest = player;
        }
        Dog.LOGGER.warn("[DoG-target] no prey found. {} player(s) in this dimension, nearest is {} at {} blocks, search range {}. valid={} (creative/spectator are skipped).", new Object[]{all.size(), nearest == null ? "none" : nearest.getGameProfile().getName(), nearest == null ? -1 : (int)Math.sqrt(nearestSqr), (int)range, nearest != null && this.isValidPrey(nearest)});
    }

    private void reportRejectedTarget(@Nullable Player chosen) {
        if (this.reportedRejectedTarget || chosen == null || this.getTarget() == chosen) {
            return;
        }
        this.reportedRejectedTarget = true;
        LivingEntity actual = this.getTarget();
        Dog.LOGGER.warn("[DoG-target] target assignment was rejected: chose {} but getTarget() is {}. Something cancelled or replaced LivingChangeTargetEvent, so he cannot acquire this player. Check for mods that alter mob targeting.", chosen.getGameProfile().getName(), (actual == null ? "null" : actual.getName().getString()));
    }

    private boolean isValidPrey(Player p) {
        return p.isAlive() && !p.isCreative() && !p.isSpectator();
    }

    private double threatScore(Player p) {
        float dmg = this.threat.getOrDefault(p.getUUID(), Float.valueOf(0.0f)).floatValue();
        double gear = (double)p.getArmorValue() + DevourerHeadEntity.weaponDamage(p);
        double prox = 1.0 / (1.0 + (double)this.distanceTo((Entity)p) / 32.0);
        return (double)dmg * 1.0 + gear * 1.5 + prox * 3.0;
    }

    private static double weaponDamage(Player p) {
        double dmg = 1.0;
        for (AttributeModifier mod : p.getMainHandItem().getAttributeModifiers(EquipmentSlot.MAINHAND).get(Attributes.ATTACK_DAMAGE)) {
            dmg += mod.getAmount();
        }
        return dmg;
    }

    public void broadcastTaunt(String translationKey, boolean impact) {
        this.level().playSound(null, this.blockPosition(), SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.HOSTILE, 4.0f, 0.7f);
        ClientboundBossQuotePacket packet = new ClientboundBossQuotePacket(impact ? (byte)2 : 1, translationKey);
        for (ServerPlayer player : ((ServerLevel)this.level()).players()) {
            if (!(player.distanceToSqr((Entity)this) < 16384.0)) continue;
            DogNetwork.sendToPlayer(player, packet);
        }
    }

    private void applyGravityAura() {
        if (!((Boolean)DogConfig.COMMON.gravityAuraEnabled.get()).booleanValue()) {
            return;
        }
        double range = (Double)DogConfig.COMMON.gravityAuraRange.get();
        for (ServerPlayer player : ((ServerLevel)this.level()).players()) {
            if (!player.isAlive() || player.isCreative() || player.isSpectator() || !(player.distanceToSqr((Entity)this) < range * range)) continue;
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 0, true, false, true));
        }
    }

    private void updateForcedChunks() {
        ServerLevel level = (ServerLevel)this.level();
        LongOpenHashSet desired = new LongOpenHashSet();
        Vec3 previous = this.position();
        DevourerHeadEntity.addChunk((LongSet)desired, previous);
        Iterator<HistoryEntry> it = this.history.descendingIterator();
        while (it.hasNext() && desired.size() < this.maxForcedChunks()) {
            HistoryEntry entry = it.next();
            DevourerHeadEntity.addChunkSpan((LongSet)desired, previous, entry.pos, this.chunkWalkStep());
            previous = entry.pos;
        }
        LongOpenHashSet desiredTicking = new LongOpenHashSet();
        int headX = SectionPos.blockToSectionCoord((int)Mth.floor((double)this.getX()));
        int headZ = SectionPos.blockToSectionCoord((int)Mth.floor((double)this.getZ()));
        for (int dx = -2; dx <= 2; ++dx) {
            for (int dz = -2; dz <= 2; ++dz) {
                desiredTicking.add(ChunkPos.asLong((int)(headX + dx), (int)(headZ + dz)));
            }
        }
        Vec3 velocity = this.getDeltaMovement();
        if (velocity.lengthSqr() > 1.0E-6) {
            Vec3 ahead = this.position().add(velocity.scale(15.0));
            DevourerHeadEntity.addChunkSpan((LongSet)desiredTicking, this.position(), ahead, this.chunkWalkStep());
        }
        desired.addAll((LongCollection)desiredTicking);
        this.syncTickets(level, this.forcedChunks, (LongSet)desired, true);
        this.syncTickets(level, this.loadedChunks, (LongSet)new LongOpenHashSet(), false);
    }

    private void syncTickets(ServerLevel level, LongSet held, LongSet wanted, boolean ticking) {
        long packed;
        LongIterator it = held.iterator();
        while (it.hasNext()) {
            packed = it.nextLong();
            if (wanted.contains(packed)) continue;
            ForgeChunkManager.forceChunk((ServerLevel)level, (String)"groidcinematics", (Entity)this, (int)ChunkPos.getX((long)packed), (int)ChunkPos.getZ((long)packed), (boolean)false, (boolean)ticking);
            it.remove();
        }
        it = wanted.iterator();
        while (it.hasNext()) {
            packed = it.nextLong();
            if (!held.add(packed)) continue;
            ForgeChunkManager.forceChunk((ServerLevel)level, (String)"groidcinematics", (Entity)this, (int)ChunkPos.getX((long)packed), (int)ChunkPos.getZ((long)packed), (boolean)true, (boolean)ticking);
        }
    }

    private static void addChunkSpan(LongSet chunks, Vec3 from, Vec3 to, double step) {
        DevourerHeadEntity.addChunk(chunks, to);
        double distance = from.distanceTo(to);
        int steps = (int)Math.ceil(distance / step);
        for (int i = 1; i < steps; ++i) {
            DevourerHeadEntity.addChunk(chunks, from.lerp(to, (double)i / (double)steps));
        }
    }

    private static void addChunk(LongSet chunks, Vec3 pos) {
        chunks.add(ChunkPos.asLong((int)SectionPos.blockToSectionCoord((int)Mth.floor((double)pos.x)), (int)SectionPos.blockToSectionCoord((int)Mth.floor((double)pos.z))));
    }

    private void seizeTheSun() {
        if (!((Boolean)DogConfig.COMMON.shiftTimeOnSummon.get()).booleanValue()) {
            return;
        }
        ServerLevel level = (ServerLevel)this.level();
        if (((Boolean)DogConfig.COMMON.freezeDaylightCycle.get()).booleanValue()) {
            GameRules.BooleanValue rule = (GameRules.BooleanValue)level.getGameRules().getRule(GameRules.RULE_DAYLIGHT);
            if (!this.restoreDaylightCycle) {
                this.restoreDaylightCycle = rule.get();
            }
            rule.set(false, level.getServer());
        }
        level.setDayTime(DevourerHeadEntity.dayTimeAt(level, (Integer)DogConfig.COMMON.summonTimeOfDay.get()));
    }

    private void seizeTheSky() {
        if (!((Boolean)DogConfig.COMMON.setWeatherOnSummon.get()).booleanValue()) {
            return;
        }
        ServerLevel level = (ServerLevel)this.level();
        if (!this.stoleWeather) {
            this.previousRaining = level.isRaining();
            this.previousThundering = level.isThundering();
            this.stoleWeather = true;
        }
        if (((Boolean)DogConfig.COMMON.freezeWeather.get()).booleanValue()) {
            GameRules.BooleanValue rule = (GameRules.BooleanValue)level.getGameRules().getRule(GameRules.RULE_WEATHER_CYCLE);
            if (!this.restoreWeatherCycle) {
                this.restoreWeatherCycle = rule.get();
            }
            rule.set(false, level.getServer());
        }
        switch (DogConfig.COMMON.summonWeather()) {
            case CLEAR: {
                DevourerHeadEntity.setWeather(level, false, false);
                break;
            }
            case RAIN: {
                DevourerHeadEntity.setWeather(level, true, false);
                break;
            }
            case THUNDER: {
                DevourerHeadEntity.setWeather(level, true, true);
            }
        }
    }

    private static void setWeather(ServerLevel level, boolean raining, boolean thundering) {
        if (raining) {
            level.setWeatherParameters(0, 24000, true, thundering);
        } else {
            level.setWeatherParameters(24000, 0, false, false);
        }
    }

    private void runConfiguredCommands(List<? extends String> commands, String label) {
        Level level;
        if (commands.isEmpty() || !((level = this.level()) instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        MinecraftServer server = serverLevel.getServer();
        CommandSourceStack source = this.createCommandSourceStack().withPermission(4).withSuppressedOutput();
        for (String string : commands) {
            if (string == null || string.isBlank()) continue;
            try {
                server.getCommands().performPrefixedCommand(source, string);
            }
            catch (Exception e) {
                Dog.LOGGER.error("Devourer {} command failed: {}", new Object[]{label, string, e});
            }
        }
    }

    private static long dayTimeAt(ServerLevel level, int timeOfDay) {
        long at;
        long current = level.getDayTime();
        for (at = current - Math.floorMod(current, 24000L) + (long)timeOfDay; at < 0L; at += 24000L) {
        }
        return at;
    }

    private void beginIntro() {
        this.setPhase(DevourerPhase.INTRO);
        this.level().playSound(null, (Entity)this, (SoundEvent)ModSounds.SPAWN.get(), SoundSource.HOSTILE, 12.0f, 0.9f);
        this.level().playSound(null, (Entity)this, (SoundEvent)ModSounds.RIFT_BREAK.get(), SoundSource.HOSTILE, 12.0f, 0.7f);
        this.pullBodyThrough(this.position());
        this.broadcastIntro((byte)17, this.position().subtract(0.0, 10.0, 0.0));
        this.sendTitleCard();
        this.sendSummonQuote();
    }

    private void beginDevour() {
        this.setPhase(DevourerPhase.DEVOUR);
        this.bossEvent.setVisible(false);
        this.pullBodyThrough(this.position());
    }

    public void sendSummonQuote() {
        for (ServerPlayer player : ((ServerLevel)this.level()).players()) {
            if (!(player.distanceToSqr((Entity)this) <= 16384.0)) continue;
            DogNetwork.sendToPlayer(player, new ClientboundBossQuotePacket());
        }
    }

    public void sendTitleCard() {
        for (ServerPlayer player : ((ServerLevel)this.level()).players()) {
            if (!(player.distanceToSqr((Entity)this) <= 25600.0)) continue;
            DogNetwork.sendToPlayer(player, new ClientboundBossQuotePacket((byte)4, ""));
        }
    }

    public void broadcastIntro(byte stage, Vec3 pos) {
        ClientboundPhase2Packet packet = new ClientboundPhase2Packet(stage, pos.x, pos.y, pos.z);
        for (ServerPlayer player : ((ServerLevel)this.level()).players()) {
            if (!(player.distanceToSqr((Entity)this) < 65536.0)) continue;
            DogNetwork.sendToPlayer(player, packet);
        }
    }

    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        if (!this.devourCutscene) {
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

    private void doContactDamage() {
        float damage = ((Double)DogConfig.COMMON.biteDamage.get()).floatValue() * this.damageMultiplier();
        DamageSource source = ModDamageTypes.devour(this.level(), (Entity)this);
        for (LivingEntity victim : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox(), e -> !DevourerHeadEntity.isBossPart((Entity)e))) {
            if (!victim.hurt(source, damage)) continue;
            double kb = (Double)DogConfig.COMMON.contactKnockback.get();
            if (kb > 0.0) {
                victim.knockback(kb, this.getX() - victim.getX(), this.getZ() - victim.getZ());
            }
            if (!(victim instanceof ServerPlayer)) continue;
            this.onDealtPlayerHit();
        }
    }

    private void recordPathHistory() {
        Vec3 pos = this.position();
        if (this.history.isEmpty()) {
            this.history.addLast(new HistoryEntry(pos, this.getYRot(), this.getXRot(), 0.0));
            return;
        }
        HistoryEntry newest = this.history.getLast();
        double moved = pos.distanceTo(newest.pos);
        if (moved < 0.05) {
            return;
        }
        this.history.addLast(new HistoryEntry(pos, this.getYRot(), this.getXRot(), newest.pathDistance + moved));
        this.trimHistory();
    }

    private void trimHistory() {
        double newestDistance = this.history.getLast().pathDistance;
        while (this.history.size() > 2) {
            Iterator<HistoryEntry> it = this.history.iterator();
            it.next();
            HistoryEntry secondOldest = it.next();
            if (!(newestDistance - secondOldest.pathDistance >= this.requiredPathLength())) break;
            this.history.removeFirst();
        }
    }

    private void spawnSegmentChain() {
        int i;
        ServerLevel serverLevel = (ServerLevel)this.level();
        Vec3 headPos = this.position();
        this.history.clear();
        int steps = (int)Math.ceil(this.requiredPathLength() / 2.0);
        double yawRad = Math.toRadians(this.getYRot());
        Vec3 center = headPos.add(Math.sin(yawRad) * 12.0, 0.0, -Math.cos(yawRad) * 12.0);
        double baseAngle = Math.atan2(headPos.z - center.z, headPos.x - center.x);
        Vec3[] coil = new Vec3[steps + 1];
        for (i = 0; i <= steps; ++i) {
            double s = (double)(steps - i) * 2.0;
            double angle = baseAngle + s / 12.0;
            double y = headPos.y + s / 75.39822368615503 * 3.5;
            coil[i] = new Vec3(center.x + Math.cos(angle) * 12.0, y, center.z + Math.sin(angle) * 12.0);
        }
        for (i = 0; i <= steps; ++i) {
            Vec3 tangent = coil[Math.min(i + 1, steps)].subtract(coil[Math.max(i - 1, 0)]);
            float yRot = this.getYRot();
            float xRot = this.getXRot();
            if (tangent.lengthSqr() > 1.0E-6) {
                yRot = (float)(Math.atan2(tangent.z, tangent.x) * 57.29577951308232) - 90.0f;
                double horizontal = Math.sqrt(tangent.x * tangent.x + tangent.z * tangent.z);
                xRot = (float)(-(Math.atan2(tangent.y, horizontal) * 57.29577951308232));
            }
            double pathDistance = this.requiredPathLength() - (double)(steps - i) * 2.0;
            this.history.addLast(new HistoryEntry(coil[i], yRot, xRot, pathDistance));
        }
        for (i = 0; i < this.segmentCount; ++i) {
            boolean isTail = i == this.segmentCount - 1;
            DevourerSegmentEntity segment = isTail ? (DevourerSegmentEntity)((EntityType)ModEntities.TAIL.get()).create((Level)serverLevel) : (DevourerSegmentEntity)((EntityType)ModEntities.SEGMENT.get()).create((Level)serverLevel);
            if (segment == null) continue;
            HistoryEntry sample = this.samplePathAt(this.requiredPathLength() - (double)(i + 1) * this.segmentSpacing);
            segment.moveTo(sample.pos.x, sample.pos.y, sample.pos.z, sample.yRot, sample.xRot);
            segment.setSegmentIndex(i);
            segment.setHeadUUID(this.getUUID());
            AttributeInstance maxHealth = segment.getAttribute(Attributes.MAX_HEALTH);
            if (maxHealth != null) {
                maxHealth.setBaseValue((double)this.getMaxHealth());
                segment.setHealth(this.getHealth());
            }
            serverLevel.addFreshEntity((Entity)segment);
            this.segmentUUIDs.add(segment.getUUID());
        }
        this.updateForcedChunks();
    }

    public void pullBodyThrough(Vec3 exit) {
        this.collapsePathOnto(exit);
        Level level = this.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        for (UUID uuid : this.segmentUUIDs) {
            Entity entity = serverLevel.getEntity(uuid);
            if (!(entity instanceof DevourerSegmentEntity)) continue;
            DevourerSegmentEntity segment = (DevourerSegmentEntity)entity;
            segment.moveTo(exit.x, exit.y, exit.z, this.getYRot(), this.getXRot());
            segment.setFollowTarget(exit, this.getYRot(), this.getXRot());
        }
        this.updateForcedChunks();
    }

    private void collapsePathOnto(Vec3 exit) {
        this.history.clear();
        this.history.addLast(new HistoryEntry(exit, this.getYRot(), this.getXRot(), 0.0));
        this.history.addLast(new HistoryEntry(exit, this.getYRot(), this.getXRot(), this.requiredPathLength()));
    }

    @Nullable
    public Entity getTailEntity() {
        Level level;
        if (this.segmentUUIDs.isEmpty() || !((level = this.level()) instanceof ServerLevel)) {
            return null;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        return serverLevel.getEntity(this.segmentUUIDs.get(this.segmentUUIDs.size() - 1));
    }

    private boolean shouldGlow() {
        return (Boolean)DogConfig.COMMON.bodyGlow.get() != false && !this.devourCutscene;
    }

    private void updateSegmentFollowTargets() {
        if (this.segmentUUIDs.isEmpty() || this.history.isEmpty()) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)this.level();
        double headPathDistance = this.history.getLast().pathDistance;
        boolean glow = this.shouldGlow();
        double minX = this.getX();
        double minY = this.getY();
        double minZ = this.getZ();
        double maxX = minX;
        double maxY = minY;
        double maxZ = minZ;
        for (int i = 0; i < this.segmentUUIDs.size(); ++i) {
            HistoryEntry sample = this.samplePathAt(headPathDistance - (double)(i + 1) * this.segmentSpacing);
            minX = Math.min(minX, sample.pos.x);
            minY = Math.min(minY, sample.pos.y);
            minZ = Math.min(minZ, sample.pos.z);
            maxX = Math.max(maxX, sample.pos.x);
            maxY = Math.max(maxY, sample.pos.y);
            maxZ = Math.max(maxZ, sample.pos.z);
            UUID uuid = this.segmentUUIDs.get(i);
            Entity entity = serverLevel.getEntity(uuid);
            if (!(entity instanceof DevourerSegmentEntity)) continue;
            DevourerSegmentEntity segment = (DevourerSegmentEntity)entity;
            segment.setFollowTarget(sample.pos, sample.yRot, sample.xRot);
            if (segment.hasGlowingTag() != glow) {
                segment.setGlowingTag(glow);
            }
            segment.applyFollowNow();
        }
        this.refreshContactCandidates(serverLevel, new AABB(minX, minY, minZ, maxX, maxY, maxZ));
    }

    private void refreshContactCandidates(ServerLevel serverLevel, AABB body) {
        if (!((Boolean)DogConfig.COMMON.contactDamageEnabled.get()).booleanValue()) {
            this.contactCandidates = List.of();
            return;
        }
        this.contactCandidates = serverLevel.getEntitiesOfClass(LivingEntity.class, body.inflate(12.0), e -> !DevourerHeadEntity.isBossPart((Entity)e));
    }

    public List<LivingEntity> contactCandidates() {
        return this.contactCandidates;
    }

    private HistoryEntry samplePathAt(double targetDistance) {
        HistoryEntry older = null;
        HistoryEntry newer = null;
        Iterator<HistoryEntry> it = this.history.descendingIterator();
        while (it.hasNext()) {
            HistoryEntry entry = it.next();
            if (entry.pathDistance <= targetDistance) {
                older = entry;
                break;
            }
            newer = entry;
        }
        if (older == null) {
            return this.history.getFirst();
        }
        if (newer == null) {
            return older;
        }
        double span = newer.pathDistance - older.pathDistance;
        if (span < 1.0E-7) {
            return older;
        }
        float t = (float)((targetDistance - older.pathDistance) / span);
        return new HistoryEntry(older.pos.lerp(newer.pos, (double)t), Mth.rotLerp((float)t, (float)older.yRot, (float)newer.yRot), Mth.lerp((float)t, (float)older.xRot, (float)newer.xRot), targetDistance);
    }

    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("RestoreDaylightCycle", this.restoreDaylightCycle);
        tag.putInt("SegmentCount", this.segmentCount);
        tag.putDouble("SegmentSpacing", this.segmentSpacing);
        tag.putBoolean("StoleWeather", this.stoleWeather);
        tag.putBoolean("RestoreWeatherCycle", this.restoreWeatherCycle);
        tag.putBoolean("PreviousRaining", this.previousRaining);
        tag.putBoolean("PreviousThundering", this.previousThundering);
        tag.putInt("PlayerHitTally", this.playerHitTally);
        tag.putBoolean("Taunted75", this.taunted75);
        tag.putBoolean("Taunted25", this.taunted25);
        tag.putBoolean("TauntedP2Hit", this.tauntedP2Hit);
        tag.putBoolean("ConfigStatsApplied", this.configStatsApplied);
        tag.putBoolean("DevourCutscene", this.devourCutscene);
        tag.putBoolean("PhaseTwo", this.isPhaseTwo());
        tag.putBoolean("InTransition", this.getPhase() == DevourerPhase.TRANSITION);
        tag.putFloat("PlayerDamageScale", this.playerDamageScale);
        tag.putInt("DeathBudget", this.getDeathBudget());
        tag.putInt("AbandonedTicks", this.abandonedTicks);
        ListTag contribution = new ListTag();
        for (Map.Entry<UUID, Float> entry : this.damageContribution.entrySet()) {
            CompoundTag e = new CompoundTag();
            e.putUUID("Id", entry.getKey());
            e.putFloat("Dmg", entry.getValue().floatValue());
            contribution.add(e);
        }
        tag.put("DamageContribution", (Tag)contribution);
    }

    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.restoreDaylightCycle = tag.getBoolean("RestoreDaylightCycle");
        if (tag.contains("SegmentCount")) {
            this.segmentCount = tag.getInt("SegmentCount");
        }
        if (tag.contains("SegmentSpacing")) {
            this.segmentSpacing = tag.getDouble("SegmentSpacing");
        }
        this.stoleWeather = tag.getBoolean("StoleWeather");
        this.restoreWeatherCycle = tag.getBoolean("RestoreWeatherCycle");
        this.previousRaining = tag.getBoolean("PreviousRaining");
        this.previousThundering = tag.getBoolean("PreviousThundering");
        this.playerHitTally = tag.getInt("PlayerHitTally");
        this.taunted75 = tag.getBoolean("Taunted75");
        this.taunted25 = tag.getBoolean("Taunted25");
        this.tauntedP2Hit = tag.getBoolean("TauntedP2Hit");
        this.configStatsApplied = tag.getBoolean("ConfigStatsApplied");
        if (tag.getBoolean("DevourCutscene")) {
            this.devourCutscene = true;
            this.killOnLoad = true;
        }
        if (tag.getBoolean("PhaseTwo") || tag.getBoolean("InTransition")) {
            this.setPhaseTwo();
        }
        this.playerDamageScale = tag.contains("PlayerDamageScale") ? tag.getFloat("PlayerDamageScale") : 1.0f;
        this.setDeathBudget(tag.contains("DeathBudget") ? tag.getInt("DeathBudget") : -1);
        this.abandonedTicks = tag.getInt("AbandonedTicks");
        this.damageContribution.clear();
        ListTag contribution = tag.getList("DamageContribution", 10);
        for (int i = 0; i < contribution.size(); ++i) {
            CompoundTag e = contribution.getCompound(i);
            this.damageContribution.put(e.getUUID("Id"), Float.valueOf(e.getFloat("Dmg")));
        }
    }

    public void handleEntityEvent(byte id) {
        if (id == 61) {
            WarpRingEffects.addBurst((Entity)this);
        } else if (id == 62) {
            WarpRingEffects.addTrailRing((Entity)this);
        } else {
            super.handleEntityEvent(id);
        }
    }

    public void die(DamageSource cause) {
        if (!(this.level().isClientSide || this.funeralStarted || cause.is(DamageTypeTags.BYPASSES_INVULNERABILITY))) {
            this.funeralStarted = true;
            this.deathCause = cause;
            this.setHealth(1.0f);
            this.setInvulnerable(true);
            this.setPhase(DevourerPhase.DYING);
            return;
        }
        super.die(cause);
    }

    public void finishFuneral() {
        if (this.level().isClientSide) {
            return;
        }
        this.setInvulnerable(false);
        this.setHealth(0.0f);
        this.grantSlayerAchievement();
        super.die(this.deathCause != null ? this.deathCause : this.damageSources().generic());
        this.remove(Entity.RemovalReason.KILLED);
    }

    private void grantSlayerAchievement() {
        ServerLevel serverLevel;
        block9: {
            block8: {
                Level level = this.level();
                if (!(level instanceof ServerLevel)) break block8;
                serverLevel = (ServerLevel)level;
                if (!this.damageContribution.isEmpty()) break block9;
            }
            return;
        }
        float total = 0.0f;
        for (float d : this.damageContribution.values()) {
            total += d;
        }
        if (total <= 0.0f) {
            return;
        }
        int participants = Math.max(1, this.damageContribution.size());
        double threshold = Math.max(0.02, 0.25 / (double)participants);
        MinecraftServer server = serverLevel.getServer();
        Advancement advancement = server.getAdvancements().getAdvancement(SLAYER_ADVANCEMENT);
        if (advancement == null) {
            return;
        }
        for (Map.Entry<UUID, Float> entry : this.damageContribution.entrySet()) {
            ServerPlayer player;
            if ((double)(entry.getValue().floatValue() / total) < threshold || (player = server.getPlayerList().getPlayer(entry.getKey())) == null) continue;
            for (String criterion : player.getAdvancements().getOrStartProgress(advancement).getRemainingCriteria()) {
                player.getAdvancements().award(advancement, criterion);
            }
        }
    }

    public int remainingSegmentCount() {
        return this.segmentUUIDs.size();
    }

    @Nullable
    public Vec3 removeRandomSegment() {
        Vec3 pos;
        Level level;
        if (this.segmentUUIDs.isEmpty() || !((level = this.level()) instanceof ServerLevel)) {
            return null;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        UUID uuid = this.segmentUUIDs.remove(this.getRandom().nextInt(this.segmentUUIDs.size()));
        Entity entity = serverLevel.getEntity(uuid);
        Vec3 vec3 = pos = entity != null ? entity.position() : this.position();
        if (entity != null) {
            entity.discard();
        }
        return pos;
    }

    public void remove(Entity.RemovalReason reason) {
        Object object;
        if (!this.level().isClientSide && (object = this.level()) instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)object;
            if (reason.shouldDestroy() && this.restoreDaylightCycle) {
                ((GameRules.BooleanValue)serverLevel.getGameRules().getRule(GameRules.RULE_DAYLIGHT)).set(true, serverLevel.getServer());
            }
            if (reason.shouldDestroy() && this.stoleWeather) {
                if (this.restoreWeatherCycle) {
                    ((GameRules.BooleanValue)serverLevel.getGameRules().getRule(GameRules.RULE_WEATHER_CYCLE)).set(true, serverLevel.getServer());
                }
                DevourerHeadEntity.setWeather(serverLevel, this.previousRaining, this.previousThundering);
            }
            for (UUID uuid : this.segmentUUIDs) {
                Entity entity = serverLevel.getEntity(uuid);
                if (entity == null) continue;
                entity.discard();
            }
            LongIterator it = this.forcedChunks.iterator();
            while (it.hasNext()) {
                long packed = it.nextLong();
                ForgeChunkManager.forceChunk((ServerLevel)serverLevel, (String)"groidcinematics", (Entity)this, (int)ChunkPos.getX((long)packed), (int)ChunkPos.getZ((long)packed), (boolean)false, (boolean)true);
            }
            this.forcedChunks.clear();
            it = this.loadedChunks.iterator();
            while (it.hasNext()) {
                long packed = it.nextLong();
                ForgeChunkManager.forceChunk((ServerLevel)serverLevel, (String)"groidcinematics", (Entity)this, (int)ChunkPos.getX((long)packed), (int)ChunkPos.getZ((long)packed), (boolean)false, (boolean)false);
            }
            this.loadedChunks.clear();
            if (reason.shouldDestroy() && serverLevel.getServer() != null) {
                EnchantDevourHandler.restoreAll(serverLevel.getServer());
            }
            if (reason.shouldDestroy() && this.segmentsSpawned && !this.devourCutscene) {
                this.runConfiguredCommands((List)DogConfig.COMMON.departureCommands.get(), "departure");
            }
        }
        super.remove(reason);
    }

    public int getTeamColor() {
        if (this.level().isClientSide) {
            return DogGlowColor.get();
        }
        return super.getTeamColor();
    }

    public static enum ChargeTell {
        NONE,
        LOCK,
        SURGE;

    }

    private static final class HistoryEntry {
        final Vec3 pos;
        final float yRot;
        final float xRot;
        final double pathDistance;

        HistoryEntry(Vec3 pos, float yRot, float xRot, double pathDistance) {
            this.pos = pos;
            this.yRot = yRot;
            this.xRot = xRot;
            this.pathDistance = pathDistance;
        }
    }
}

