package com.groid.cinematics.added.soulslike.melkor.entity;

import com.groid.cinematics.added.soulslike.melkor.MelkorRegistry;
import com.groid.cinematics.added.soulslike.melkor.attack.MelkorAttackEffects;
import com.groid.cinematics.added.soulslike.melkor.attack.MelkorCombatEvaluator;
import com.groid.cinematics.added.soulslike.melkor.config.MelkorConfig;
import com.groid.cinematics.added.soulslike.melkor.entity.MelkorAttackGoal;
import com.groid.cinematics.added.soulslike.melkor.entity.MelkorClockEntity;
import com.groid.cinematics.added.soulslike.melkor.entity.MelkorTargetGoal;
import com.groid.cinematics.added.soulslike.melkor.item.MelkorItems;
import com.groid.cinematics.added.soulslike.nightlord.sound.ModSounds;
import com.groid.cinematics.added.soulslike.nightlord.util.BossAdvancements;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class MelkorEntity
extends Monster
implements GeoAnimatable {
    private static final EntityDataAccessor<String> DATA_ANIMATION = SynchedEntityData.defineId(MelkorEntity.class, (EntityDataSerializer)EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> DATA_ANIMATION_GEN = SynchedEntityData.defineId(MelkorEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_BLEND = SynchedEntityData.defineId(MelkorEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_PHASE = SynchedEntityData.defineId(MelkorEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_SPINNING = SynchedEntityData.defineId(MelkorEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_SKIP_FLASH = SynchedEntityData.defineId(MelkorEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_SEATED = SynchedEntityData.defineId(MelkorEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    public static final int BLEND_TICKS = 8;
    public static final double BLEND_SECONDS = 0.4;
    public static final double DETECTION_RANGE = 25.0;
    public static final double COMBAT_LEASH = 60.0;
    public static final double MUSIC_RADIUS = 75.0;
    private final AnimatableInstanceCache animatableCache = GeckoLibUtil.createInstanceCache((GeoAnimatable)this);
    private final ServerBossEvent bossBar = new ServerBossEvent(this.getDisplayName(), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS);
    private int lastSeenAnimationGen = -1;
    @Nullable
    private MelkorCombatEvaluator evaluator;
    private boolean phaseChanging;
    private static final double SNAP_DISTANCE_SQR = 64.0;
    @Nullable
    private UUID clockId;
    @Nullable
    private MelkorClockEntity clockCache;
    private Vec3 leapFrom = Vec3.ZERO;
    private Vec3 leapDelta = Vec3.ZERO;
    private double leapPeak;
    private int leapTick;
    private int leapTotalTicks;
    private final EnumSet<GravityHold> gravityHolds = EnumSet.noneOf(GravityHold.class);
    private final List<ScheduledEffect> scheduledEffects = new ArrayList<ScheduledEffect>();
    @Nullable
    private Consumer<MelkorEntity> landingAction;
    private boolean leftGroundSinceLeap;
    private int landingWaitTicks;
    public static final int ROTATION_NORMAL = 0;
    public static final int ROTATION_AWAY = 11;
    public static final int ROTATION_WHEEL = 12;
    private int rotationMode = 0;
    private int spinningMeter;
    private static final int INTRO_TICKS = 440;
    private static final int INTRO_CLOCK_TICK = 40;
    private static final int INTRO_RISE_TICK = 80;
    private static final double INTRO_WALK_SPEED = 0.13;
    private static final double INTRO_TRIGGER_FORWARD = 15.0;
    private static final double INTRO_TRIGGER_RADIUS = 15.0;
    private boolean introPlayed;
    private int introTicks = -1;
    private boolean auraArmed;
    private static final int INTRO_ABANDON_TICKS = 20;
    private int introAbandonTicks;
    private int introLockTicks;
    private static final int[] INTRO_FOOTSTEP_TICKS = new int[]{91, 99, 109, 116, 127, 135, 145, 152, 163, 171, 181, 188, 199, 207, 217, 224, 235, 243, 253, 260, 271, 279, 289, 297, 307, 315, 325, 332, 343, 351, 361, 368, 379, 387, 397, 404, 415, 423, 433};
    @Nullable
    private Vec3 thronePos;
    private float throneYaw;
    private boolean strafing;
    private static final float NON_PLAYER_DAMAGE_TAKEN = 0.5f;
    private static final int RUN_CYCLE_TICKS = 12;
    private static final int BACKWARDS_CYCLE_TICKS = 36;
    private int footstepTick;
    private boolean footstepWasRunning;
    private double lastFootstepX;
    private double lastFootstepZ;
    private static final int OUT_OF_COMBAT_GRACE_TICKS = 200;
    private static final double REGEN_FRACTION_PER_SECOND = 0.04;
    private int noTargetTicks;
    private boolean hasReturnedToThrone;
    private static final int DEATH_ANIM_TICKS = 160;
    private static final int DEATH_PILLAR_TICK = 76;
    private static final int DEATH_VANISH_TICK = 110;
    private static final int MUSIC_LOOP_TICKS_PHASE_1 = 4600;
    private static final int MUSIC_LOOP_TICKS_PHASE_2 = 3160;
    private final Set<UUID> musicListeners = new HashSet<UUID>();
    private String currentMusicTrack = "";
    private int musicTimer;
    private int musicRetryTicks;
    private int lastSeenSkipFlash = -1;
    private static final int SKIP_HIDE_TICKS = 8;
    private int skipHideTicks;
    private boolean animationLocked;
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation RUN = RawAnimation.begin().thenLoop("running");
    private static final RawAnimation BACKWARDS = RawAnimation.begin().thenLoop("backwards");

    public MelkorEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
    }

    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_ANIMATION, "");
        this.entityData.define(DATA_ANIMATION_GEN, 0);
        this.entityData.define(DATA_BLEND, 8);
        this.entityData.define(DATA_PHASE, 1);
        this.entityData.define(DATA_SPINNING, false);
        this.entityData.define(DATA_SEATED, true);
        this.entityData.define(DATA_SKIP_FLASH, 0);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 600.0).add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.ATTACK_DAMAGE, 8.0).add(Attributes.ARMOR, 10.0).add(Attributes.FOLLOW_RANGE, 60.0);
    }

    private void applyConfigAttributes() {
        AttributeInstance speed;
        AttributeInstance armor;
        AttributeInstance maxHealth = this.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null) {
            maxHealth.setBaseValue(600.0 * (Double)MelkorConfig.HEALTH_MULTIPLIER.get());
            this.setHealth(this.getMaxHealth());
        }
        if ((armor = this.getAttribute(Attributes.ARMOR)) != null) {
            armor.setBaseValue(10.0 * (Double)MelkorConfig.ARMOR_MULTIPLIER.get());
        }
        if ((speed = this.getAttribute(Attributes.MOVEMENT_SPEED)) != null) {
            speed.setBaseValue(0.25 * (Double)MelkorConfig.SPEED_MULTIPLIER.get());
        }
    }

    public boolean isPushable() {
        return false;
    }

    public void knockback(double strength, double x, double z) {
    }

    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    public void lerpTo(double x, double y, double z, float yaw, float pitch, int steps, boolean teleport) {
        if (this.skipHideTicks > 0 || this.distanceToSqr(x, y, z) > 64.0) {
            this.setPos(x, y, z);
            this.setYRot(yaw);
            this.setXRot(pitch);
            this.setYHeadRot(yaw);
            this.setYBodyRot(yaw);
            this.lerpSteps = 0;
            this.lerpHeadSteps = 0;
            return;
        }
        super.lerpTo(x, y, z, yaw, pitch, steps, teleport);
        if (this.isSpinningVisible()) {
            this.lerpYRot = yaw;
            this.setYRot(yaw);
            this.setYBodyRot(yaw);
        }
    }

    public void lerpHeadTo(float yaw, int steps) {
        if (this.isSpinningVisible()) {
            this.setYHeadRot(yaw);
            this.lerpHeadSteps = 0;
            return;
        }
        super.lerpHeadTo(yaw, steps);
    }

    protected void registerGoals() {
        this.goalSelector.addGoal(0, (Goal)new FloatGoal((Mob)this));
        this.goalSelector.addGoal(2, (Goal)new MelkorAttackGoal(this));
        this.targetSelector.addGoal(1, (Goal)new MelkorTargetGoal(this));
    }

    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossBar.addPlayer(player);
    }

    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossBar.removePlayer(player);
    }

    public void customServerAiStep() {
        super.customServerAiStep();
        this.bossBar.setProgress(this.getHealth() / this.getMaxHealth());
    }

    public void tick() {
        super.tick();
        if (this.level().isClientSide && this.skipHideTicks > 0) {
            --this.skipHideTicks;
        }
        if (this.level().isClientSide && this.isSpinningVisible()) {
            this.yBodyRot = this.getYRot();
        }
        if (!this.level().isClientSide) {
            this.tickLeap();
            this.tickScheduled();
            this.tickClock();
            this.tickMusicLoop();
            this.tickMusicListeners();
            if (this.thronePos == null) {
                this.applyConfigAttributes();
            }
            this.rememberThrone();
            this.tickIntro();
            if (!this.isSeated()) {
                this.getEvaluator().tick();
            }
            this.tickFootsteps();
            if (!this.isSeated() && !this.isIntroPlaying() && this.getTarget() != null) {
                this.ensureCombatMusic();
            }
            this.tickOutOfCombatReset();
        }
    }

    public void holdGravity(GravityHold reason) {
        this.gravityHolds.add(reason);
        this.setNoGravity(true);
    }

    public void releaseGravity(GravityHold reason) {
        this.gravityHolds.remove(reason);
        if (this.gravityHolds.isEmpty()) {
            this.setNoGravity(false);
        }
    }

    public void releaseAllGravityHolds() {
        this.gravityHolds.clear();
        this.setNoGravity(false);
    }

    public void startScriptedLeap(Vec3 delta, double peak, int ticks) {
        this.leapFrom = this.position();
        this.leapDelta = delta;
        this.leapPeak = peak;
        this.leapTotalTicks = Math.max(1, ticks);
        this.leapTick = 0;
        this.setDeltaMovement(Vec3.ZERO);
        this.holdGravity(GravityHold.LEAP);
        this.setOnGround(false);
    }

    public boolean isLeaping() {
        return this.leapTotalTicks > 0;
    }

    public void cancelScriptedLeap() {
        if (this.leapTotalTicks <= 0) {
            return;
        }
        this.leapTotalTicks = 0;
        this.releaseGravity(GravityHold.LEAP);
        if (!this.onGround()) {
            this.setDeltaMovement(this.getDeltaMovement().x, -0.8, this.getDeltaMovement().z);
            this.hasImpulse = true;
        }
    }

    private void tickLeap() {
        if (this.leapTotalTicks <= 0) {
            return;
        }
        ++this.leapTick;
        double t = (double)this.leapTick / (double)this.leapTotalTicks;
        double x = this.leapFrom.x + this.leapDelta.x * t;
        double y = this.leapFrom.y + this.leapDelta.y * t + this.leapPeak * 4.0 * t * (1.0 - t);
        double z = this.leapFrom.z + this.leapDelta.z * t;
        this.setDeltaMovement(Vec3.ZERO);
        this.move(MoverType.SELF, new Vec3(x - this.getX(), y - this.getY(), z - this.getZ()));
        this.hasImpulse = true;
        if (this.leapTick >= this.leapTotalTicks) {
            this.leapTotalTicks = 0;
            this.releaseGravity(GravityHold.LEAP);
        }
    }

    public void schedule(int delayTicks, Consumer<MelkorEntity> action) {
        this.scheduledEffects.add(new ScheduledEffect(this.tickCount + Math.max(0, delayTicks), action));
    }

    public void scheduleOnLanding(Consumer<MelkorEntity> action) {
        this.landingAction = action;
        this.leftGroundSinceLeap = false;
        this.landingWaitTicks = 0;
    }

    private void tickScheduled() {
        if (!this.scheduledEffects.isEmpty()) {
            this.scheduledEffects.removeIf(effect -> {
                if (this.tickCount >= effect.atTick()) {
                    effect.action().accept(this);
                    return true;
                }
                return false;
            });
        }
        if (this.landingAction == null) {
            return;
        }
        if (!this.onGround()) {
            this.leftGroundSinceLeap = true;
            if (++this.landingWaitTicks > 200) {
                this.landingAction = null;
            }
            return;
        }
        if (!this.leftGroundSinceLeap) {
            return;
        }
        this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
        Consumer<MelkorEntity> action = this.landingAction;
        this.landingAction = null;
        action.accept(this);
    }

    private void tickClock() {
        MelkorClockEntity clock = this.getClock();
        if (clock == null || !clock.isAlive()) {
            if (this.isDeadOrDying() || this.isSeated()) {
                return;
            }
            if (!this.introPlayed && this.introTicks < 40) {
                return;
            }
            clock = this.spawnClock();
        }
        if (clock != null) {
            clock.followOwner(this);
        }
    }

    @Nullable
    private MelkorClockEntity getClock() {
        ServerLevel server;
        Entity entity;
        Level level;
        if (this.clockCache != null && this.clockCache.isAlive()) {
            return this.clockCache;
        }
        this.clockCache = null;
        if (this.clockId != null && (level = this.level()) instanceof ServerLevel && (entity = (server = (ServerLevel)level).getEntity(this.clockId)) instanceof MelkorClockEntity) {
            MelkorClockEntity found;
            this.clockCache = found = (MelkorClockEntity)entity;
        }
        return this.clockCache;
    }

    @Nullable
    private MelkorClockEntity spawnClock() {
        if (this.level().isClientSide) {
            return null;
        }
        MelkorClockEntity clock = (MelkorClockEntity)((EntityType)MelkorRegistry.MELKOR_CLOCK.get()).create(this.level());
        if (clock == null) {
            return null;
        }
        clock.setOwner(this);
        clock.followOwner(this);
        this.level().addFreshEntity((Entity)clock);
        this.clockId = clock.getUUID();
        this.clockCache = clock;
        return clock;
    }

    private void removeClock() {
        MelkorClockEntity clock = this.getClock();
        if (clock != null) {
            clock.discard();
        }
        this.clockCache = null;
        this.clockId = null;
    }

    public void setClockVisual(int visual) {
        MelkorClockEntity clock = this.getClock();
        if (clock != null) {
            clock.setVisual(visual);
        }
    }

    public void setClockMode(int mode) {
        MelkorClockEntity clock = this.getClock();
        if (clock != null) {
            clock.setMode(mode);
        }
    }

    public void remove(Entity.RemovalReason reason) {
        MelkorClockEntity clock;
        if (!this.level().isClientSide && (clock = this.getClock()) != null) {
            clock.discard();
        }
        super.remove(reason);
    }

    public MelkorCombatEvaluator getEvaluator() {
        if (this.evaluator == null) {
            this.evaluator = new MelkorCombatEvaluator(this);
        }
        return this.evaluator;
    }

    public boolean isPhaseChanging() {
        return this.phaseChanging;
    }

    public void setPhaseChanging(boolean value) {
        this.phaseChanging = value;
    }

    public int getRotationMode() {
        return this.rotationMode;
    }

    public void setRotationMode(int mode) {
        this.rotationMode = mode;
        if (mode == 0) {
            this.spinningMeter = 0;
        }
    }

    public void pinSpinning() {
        this.spinningMeter = 5;
    }

    public boolean consumeSpinningPin() {
        if (this.spinningMeter <= 0) {
            return false;
        }
        --this.spinningMeter;
        return true;
    }

    public boolean isIntroPlaying() {
        return this.introTicks >= 0;
    }

    private void abortIntro() {
        if (this.introTicks < 0 && this.introPlayed) {
            return;
        }
        this.introTicks = -1;
        this.introPlayed = true;
        this.setSeated(false);
        this.setAnimationState(null, 8);
        if (this.getClock() == null) {
            this.spawnClock();
        }
    }

    private void abandonIntro() {
        this.introTicks = -1;
        this.introPlayed = false;
        this.introAbandonTicks = 0;
        this.introLockTicks = 20;
        this.auraArmed = false;
        this.setTarget(null);
        this.stopMusic();
        this.getEvaluator().resetForNewFight();
        this.hasReturnedToThrone = true;
        this.returnToThrone();
    }

    private void tickIntro() {
        if (this.introLockTicks > 0) {
            --this.introLockTicks;
            return;
        }
        if (this.introPlayed || this.isDeadOrDying() || this.isPhaseChanging()) {
            return;
        }
        if (this.introTicks >= 0) {
            if (this.nearestFighter() == null) {
                if (++this.introAbandonTicks >= 20) {
                    this.abandonIntro();
                    return;
                }
            } else {
                this.introAbandonTicks = 0;
            }
        }
        if (this.introTicks < 0) {
            if (this.findIntroTrigger() != null) {
                this.introTicks = 0;
                this.setSeated(false);
                this.getEvaluator().setTimeSkipTimer(460);
                this.switchMusicTrack("slb.te.music.1");
                this.setAnimationState("intro_cutscene", 8);
            }
            return;
        }
        ++this.introTicks;
        if (this.introTicks == 40) {
            this.spawnClock();
        } else if (this.introTicks == 80) {
            this.auraArmed = true;
        }
        if (this.introTicks >= 80) {
            this.approachDuringIntro();
            this.tickIntroFootsteps();
        }
        if (this.introTicks >= 440) {
            this.introTicks = -1;
            this.introPlayed = true;
            this.setAnimationState(null, 8);
            this.ensureCombatMusic();
        }
    }

    private void tickIntroFootsteps() {
        for (int i = 0; i < INTRO_FOOTSTEP_TICKS.length; ++i) {
            if (INTRO_FOOTSTEP_TICKS[i] != this.introTicks) continue;
            this.playFootstep(i % 2 == 0 ? "slb.soc.armor" : "slb.soc.walking");
            return;
        }
    }

    private void approachDuringIntro() {
        double dz;
        Player target = this.nearestFighter();
        if (target == null) {
            return;
        }
        double dx = target.getX() - this.getX();
        double flat = Math.sqrt(dx * dx + (dz = target.getZ() - this.getZ()) * dz);
        if (flat > 1.0E-4) {
            float now = this.getYRot() * ((float)Math.PI / 180);
            double fx = -Mth.sin((float)now);
            double fz = Mth.cos((float)now);
            double bx = 5.0 * (dx / flat) + 5.0 * fx;
            double bz = 5.0 * (dz / flat) + 5.0 * fz;
            float turned = (float)(Mth.atan2((double)bz, (double)bx) * 57.2957763671875) - 90.0f;
            this.setYRot(turned);
            this.yBodyRot = turned;
            this.yHeadRot = turned;
            this.setXRot(0.0f);
        }
        float yaw = this.getYRot() * ((float)Math.PI / 180);
        this.move(MoverType.SELF, new Vec3((double)(-Mth.sin((float)yaw)) * 0.13, 0.0, (double)Mth.cos((float)yaw) * 0.13));
    }

    @Nullable
    private Player findIntroTrigger() {
        float yaw = this.getYRot() * ((float)Math.PI / 180);
        double cx = this.getX() - (double)Mth.sin((float)yaw) * 15.0;
        double cz = this.getZ() + (double)Mth.cos((float)yaw) * 15.0;
        Player best = null;
        double bestSqr = 225.0;
        for (Player player : this.level().players()) {
            double d;
            if (!player.isAlive() || player.isCreative() || player.isSpectator() || !((d = player.distanceToSqr(cx, player.getY(), cz)) <= bestSqr)) continue;
            bestSqr = d;
            best = player;
        }
        return best;
    }

    @Nullable
    private Player nearestFighter() {
        Player best = null;
        double bestSqr = 3600.0;
        for (Player player : this.level().players()) {
            double d;
            if (!player.isAlive() || player.isCreative() || player.isSpectator() || !((d = player.distanceToSqr((Entity)this)) <= bestSqr)) continue;
            bestSqr = d;
            best = player;
        }
        return best;
    }

    private void rememberThrone() {
        if (this.thronePos == null) {
            this.thronePos = this.position();
            this.throneYaw = this.getYRot();
            this.setYHeadRot(this.throneYaw);
            this.setYBodyRot(this.throneYaw);
        }
    }

    @Nullable
    public Vec3 thronePosition() {
        return this.thronePos;
    }

    private void returnToThrone() {
        if (this.thronePos == null) {
            return;
        }
        this.setAnimationState("reset_to_idle", 8);
        MelkorAttackEffects.beginTimeSkip(this, null);
        this.removeClock();
        this.schedule(2, boss -> {
            boss.cancelScriptedLeap();
            boss.releaseAllGravityHolds();
            boss.teleportTo(this.thronePos.x, this.thronePos.y, this.thronePos.z);
            boss.setYRot(this.throneYaw);
            boss.setYHeadRot(this.throneYaw);
            boss.setYBodyRot(this.throneYaw);
            boss.setXRot(0.0f);
            boss.yRotO = this.throneYaw;
            boss.yBodyRotO = this.throneYaw;
            boss.yHeadRotO = this.throneYaw;
            boss.setDeltaMovement(Vec3.ZERO);
        });
        this.schedule(3, boss -> boss.setInvisible(false));
        this.schedule(20, boss -> boss.setSeated(true));
        this.schedule(20, boss -> boss.setAnimationState(null, 8));
    }

    public void setStrafing(boolean value) {
        this.strafing = value;
    }

    public boolean isStrafing() {
        return this.strafing;
    }

    public void rerollTarget() {
        Level level = this.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        List<ServerPlayer> candidates = serverLevel.players().stream().filter(p -> p.isAlive() && !p.isCreative() && !p.isSpectator()).filter(p -> (double)this.distanceTo((Entity)p) <= 75.0).toList();
        if (candidates.size() < 2) {
            return;
        }
        ServerPlayer pick = candidates.get(this.getRandom().nextInt(candidates.size()));
        if (pick != this.getTarget()) {
            this.setTarget((LivingEntity)pick);
        }
    }

    public boolean hurt(DamageSource source, float amount) {
        boolean landed;
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return super.hurt(source, amount);
        }
        if (this.phaseChanging) {
            return false;
        }
        if (!(source.getEntity() instanceof Player)) {
            amount *= 0.5f;
        }
        if ((landed = super.hurt(source, amount)) && !this.level().isClientSide) {
            this.playHurtCue();
        }
        if (landed && this.auraArmed && !this.level().isClientSide) {
            this.auraArmed = false;
            this.switchMusicTrack("slb.te.music.2");
            this.abortIntro();
            this.getEvaluator().forceJumpTimeSkip();
        }
        return landed;
    }

    private void playHurtCue() {
        if (this.getEvaluator().timeSkipTimer() > 380) {
            return;
        }
        SoundEvent sound = ModSounds.get("slb.aw.hurt");
        if (sound != null) {
            this.level().playSound(null, this.blockPosition(), sound, SoundSource.HOSTILE, 3.0f, 0.9f);
        }
    }

    private void tickFootsteps() {
        boolean running;
        double dx = this.getX() - this.lastFootstepX;
        double dz = this.getZ() - this.lastFootstepZ;
        this.lastFootstepX = this.getX();
        this.lastFootstepZ = this.getZ();
        String anim = this.currentAnimationName();
        if (anim.equals("running")) {
            running = true;
        } else if (anim.equals("backwards")) {
            running = false;
        } else if (anim.isEmpty()) {
            double moved = Math.sqrt(dx * dx + dz * dz);
            if (moved < 0.01) {
                this.footstepTick = 0;
                return;
            }
            running = moved > 0.14;
        } else {
            this.footstepTick = 0;
            return;
        }
        if (running != this.footstepWasRunning) {
            this.footstepWasRunning = running;
            this.footstepTick = 0;
        }
        int cycle = running ? 12 : 36;
        int t = this.footstepTick % cycle;
        ++this.footstepTick;
        if (running) {
            if (t == 3 || t == 9) {
                this.playFootstep("slb.soc.running");
            } else if (t == 6) {
                this.playFootstep("slb.soc.armor");
            }
        } else if (t == 0) {
            this.playFootstep("slb.soc.walking");
        } else if (t == 7 || t == 25) {
            this.playFootstep("slb.soc.armor");
        } else if (t == 17) {
            this.playFootstep("slb.soc.walking");
        }
    }

    private void playFootstep(String soundId) {
        SoundEvent sound = ModSounds.get(soundId);
        if (sound != null) {
            this.level().playSound(null, this.blockPosition(), sound, SoundSource.HOSTILE, 3.0f, 0.9f);
        }
    }

    private void tickOutOfCombatReset() {
        if (this.getTarget() != null) {
            this.noTargetTicks = 0;
            this.hasReturnedToThrone = false;
            return;
        }
        if (this.isPhaseChanging() || this.isDeadOrDying() || this.isIntroPlaying()) {
            return;
        }
        if (this.noTargetTicks++ < 200) {
            return;
        }
        if (this.getHealth() < this.getMaxHealth()) {
            this.heal((float)((double)this.getMaxHealth() * 0.04 / 20.0));
            return;
        }
        this.stopMusic();
        if (this.thronePos != null && !this.hasReturnedToThrone && this.position().distanceToSqr(this.thronePos) > 1.0) {
            this.hasReturnedToThrone = true;
            this.introPlayed = false;
            this.returnToThrone();
            return;
        }
        this.strafing = false;
        if (this.getPhase() != 1) {
            this.setPhase(1);
            this.auraArmed = false;
            this.setSpinningVisible(false);
            this.setInvisible(false);
            this.setClockVisual(0);
            this.setClockMode(1);
            this.releaseAllGravityHolds();
            this.cancelScriptedLeap();
            this.getEvaluator().resetForNewFight();
        }
    }

    public void die(DamageSource cause) {
        super.die(cause);
        this.setSpinningVisible(false);
        this.setInvisible(false);
        this.setSeated(false);
        this.setClockVisual(0);
        this.setAnimationState("aw_death", 8);
        this.animationLocked = true;
        this.cancelScriptedLeap();
        this.releaseAllGravityHolds();
        this.playFinalMusicTrack("slb.te.music.4");
        this.playDeathCue("slb.aw.death");
        this.bossBar.removeAllPlayers();
    }

    protected void tickDeath() {
        ++this.deathTime;
        if (this.level().isClientSide) {
            return;
        }
        switch (this.deathTime) {
            case 76: {
                MelkorAttackEffects.spawnFirePillarForced(this, 2, 0.0);
                break;
            }
            case 110: {
                this.setInvisible(true);
                this.setClockVisual(2);
                break;
            }
        }
        if (this.deathTime >= 160) {
            this.announceSlain();
            this.dropSpearOfMelkor();
            this.dropSoulOrbs();
            BossAdvancements.grant((Entity)this, "defeat_melkor", "defeat_melkor");
            this.remove(Entity.RemovalReason.KILLED);
        }
    }

    public float deathFadeAlpha() {
        return 1.0f;
    }

    private void playDeathCue(String soundId) {
        SoundEvent sound = ModSounds.get(soundId);
        if (sound != null) {
            this.level().playSound(null, this.blockPosition(), sound, SoundSource.HOSTILE, 3.0f, 1.0f);
        }
    }

    private void announceSlain() {
        Level level = this.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        ClientboundSetTitlesAnimationPacket times = new ClientboundSetTitlesAnimationPacket(30, 60, 30);
        ClientboundSetTitleTextPacket title = new ClientboundSetTitleTextPacket((Component)Component.literal((String)"LORD OF TIME FALLEN").withStyle(style -> style.withColor(ChatFormatting.GOLD)));
        for (Object player : serverLevel.players()) {
            if (this.distanceTo((Entity)player) > 75.0f) continue;
            ((ServerPlayer)player).connection.send((Packet)times);
            ((ServerPlayer)player).connection.send((Packet)title);
        }
        ClientboundStopSoundPacket stopHostile = new ClientboundStopSoundPacket(null, SoundSource.HOSTILE);
        for (ServerPlayer player : serverLevel.players()) {
            if (!(this.distanceTo((Entity)player) <= 75.0f)) continue;
            player.connection.send((Packet)stopHostile);
        }
        SoundEvent slain = ModSounds.get("slb.boss_slain");
        if (slain != null) {
            serverLevel.playSound(null, this.blockPosition(), slain, SoundSource.MASTER, 0.25f, 0.5f);
        }
    }

    private void dropSpearOfMelkor() {
        ItemStack stack = new ItemStack((ItemLike)MelkorItems.SPEAR_OF_MELKOR.get());
        stack.getOrCreateTag().putBoolean("Unbreakable", true);
        ItemEntity drop = new ItemEntity(this.level(), this.getX(), this.getY() + 1.0, this.getZ(), stack);
        drop.setDefaultPickUpDelay();
        this.level().addFreshEntity((Entity)drop);
    }

    private void dropSoulOrbs() {
        for (int i = 0; i < 28; ++i) {
            double dx = (this.getRandom().nextDouble() * 2.0 - 1.0) * 4.0;
            double dz = (this.getRandom().nextDouble() * 2.0 - 1.0) * 4.0;
            this.level().addFreshEntity((Entity)new ExperienceOrb(this.level(), this.getX() + dx, this.getY(), this.getZ() + dz, 150));
        }
    }

    private int musicLoopTicks() {
        return this.getPhase() == 2 ? 3160 : 4600;
    }

    public void setTarget(@Nullable LivingEntity target) {
        boolean hadTarget = this.getTarget() != null;
        super.setTarget(target);
        if (!hadTarget && target != null && this.getPhase() == 1) {
            this.switchMusicTrackOnce("slb.te.music.1");
        }
    }

    public void playFinalMusicTrack(String soundId) {
        this.switchMusicTrack(soundId);
        this.musicTimer = 0;
    }

    public void switchMusicTrackOnce(String soundId) {
        if (soundId.equals(this.currentMusicTrack)) {
            return;
        }
        this.switchMusicTrack(soundId);
    }

    public void switchMusicTrack(String soundId) {
        Level level = this.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        this.currentMusicTrack = soundId;
        this.musicTimer = this.musicLoopTicks();
        ClientboundStopSoundPacket stopPacket = new ClientboundStopSoundPacket(null, SoundSource.MUSIC);
        SoundEvent music = ModSounds.get(soundId);
        for (ServerPlayer player : serverLevel.players()) {
            if (!this.canHearMusic(player)) continue;
            player.connection.send((Packet)stopPacket);
            if (music == null) continue;
            this.sendMusicTo(player, music);
            this.musicListeners.add(player.getUUID());
        }
    }

    private void sendMusicTo(ServerPlayer player, SoundEvent music) {
        player.connection.send((Packet)new ClientboundSoundPacket(Holder.direct(music), SoundSource.MUSIC, player.getX(), player.getY(), player.getZ(), 10.0f, 1.0f, player.getRandom().nextLong()));
    }

    private boolean canHearMusic(ServerPlayer player) {
        return player.isAlive() && player.level() == this.level() && (double)this.distanceTo((Entity)player) <= 75.0;
    }

    private void ensureCombatMusic() {
        if (!this.musicListeners.isEmpty()) {
            return;
        }
        if (this.musicRetryTicks-- > 0) {
            return;
        }
        this.musicRetryTicks = 20;
        this.switchMusicTrack(this.getPhase() == 2 ? "slb.te.music.3" : "slb.te.music.2");
    }

    private void tickMusicLoop() {
        if (this.musicTimer <= 0) {
            return;
        }
        if (--this.musicTimer > 0) {
            return;
        }
        this.switchMusicTrack(this.getPhase() == 2 ? "slb.te.music.3" : "slb.te.music.2");
    }

    private void tickMusicListeners() {
        if (this.musicListeners.isEmpty()) {
            return;
        }
        Level level = this.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        ClientboundStopSoundPacket stop = new ClientboundStopSoundPacket(null, SoundSource.MUSIC);
        this.musicListeners.removeIf(id -> {
            ServerPlayer player = serverLevel.getServer().getPlayerList().getPlayer(id);
            if (player == null) {
                return true;
            }
            if (this.canHearMusic(player)) {
                return false;
            }
            player.connection.send((Packet)stop);
            return true;
        });
    }

    public void stopMusic() {
        this.musicTimer = 0;
        this.currentMusicTrack = "";
        Level level = this.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        ClientboundStopSoundPacket stop = new ClientboundStopSoundPacket(null, SoundSource.MUSIC);
        for (UUID id : this.musicListeners) {
            ServerPlayer player = serverLevel.getServer().getPlayerList().getPlayer(id);
            if (player == null) continue;
            player.connection.send((Packet)stop);
        }
        this.musicListeners.clear();
    }

    public int getPhase() {
        return (Integer)this.entityData.get(DATA_PHASE);
    }

    public void setPhase(int phase) {
        this.entityData.set(DATA_PHASE, phase);
    }

    public boolean shouldChangePhase() {
        return this.getPhase() == 1 && (double)this.getHealth() <= (double)this.getMaxHealth() * 0.5;
    }

    public boolean isSpinningVisible() {
        return (Boolean)this.entityData.get(DATA_SPINNING);
    }

    public void triggerSkipFlash() {
        this.entityData.set(DATA_SKIP_FLASH, ((Integer)this.entityData.get(DATA_SKIP_FLASH) + 1));
    }

    public boolean consumeSkipFlash() {
        int now = (Integer)this.entityData.get(DATA_SKIP_FLASH);
        if (now == this.lastSeenSkipFlash) {
            return false;
        }
        boolean first = this.lastSeenSkipFlash < 0;
        this.lastSeenSkipFlash = now;
        if (!first) {
            this.skipHideTicks = 8;
        }
        return !first;
    }

    public boolean hiddenFromView() {
        return this.skipHideTicks > 0 || this.isInvisible();
    }

    public boolean isSeated() {
        return (Boolean)this.entityData.get(DATA_SEATED);
    }

    public void setSeated(boolean seated) {
        this.entityData.set(DATA_SEATED, seated);
    }

    public void setSpinningVisible(boolean spinning) {
        this.entityData.set(DATA_SPINNING, spinning);
    }

    public String currentAnimationName() {
        return (String)this.entityData.get(DATA_ANIMATION);
    }

    public void setAnimationState(@Nullable String animName, int blendTicks) {
        if (this.animationLocked) {
            return;
        }
        String name = animName == null ? "" : animName;
        this.entityData.set(DATA_BLEND, Math.max(0, blendTicks));
        this.entityData.set(DATA_ANIMATION, name);
        if (!name.isEmpty()) {
            this.entityData.set(DATA_ANIMATION_GEN, ((Integer)this.entityData.get(DATA_ANIMATION_GEN) + 1));
        }
    }

    public void setAnimationState(@Nullable String animName) {
        this.setAnimationState(animName, 8);
    }

    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    public boolean shouldDespawnInPeaceful() {
        return false;
    }

    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("MelkorPhase", this.getPhase());
        tag.putBoolean("MelkorIntroPlayed", this.introPlayed);
        tag.putBoolean("MelkorSeated", this.isSeated());
        if (this.thronePos != null) {
            tag.putDouble("MelkorThroneX", this.thronePos.x);
            tag.putDouble("MelkorThroneY", this.thronePos.y);
            tag.putDouble("MelkorThroneZ", this.thronePos.z);
            tag.putFloat("MelkorThroneYaw", this.throneYaw);
        }
        if (this.clockId != null) {
            tag.putUUID("MelkorClock", this.clockId);
        }
    }

    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("MelkorPhase")) {
            this.setPhase(tag.getInt("MelkorPhase"));
        }
        this.introPlayed = tag.getBoolean("MelkorIntroPlayed");
        this.setSeated(!tag.contains("MelkorSeated") || tag.getBoolean("MelkorSeated"));
        if (tag.contains("MelkorThroneX")) {
            this.thronePos = new Vec3(tag.getDouble("MelkorThroneX"), tag.getDouble("MelkorThroneY"), tag.getDouble("MelkorThroneZ"));
            this.throneYaw = tag.getFloat("MelkorThroneYaw");
        }
        if (tag.hasUUID("MelkorClock")) {
            this.clockId = tag.getUUID("MelkorClock");
        }
    }

    @Nullable
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType, @Nullable SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
        this.setPhase(1);
        this.applyConfigAttributes();
        this.rememberThrone();
        return super.finalizeSpawn(level, difficulty, spawnType, spawnData, dataTag);
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController[]{new AnimationController((GeoAnimatable)this, "main", 8, this::mainPredicate)});
    }

    private PlayState mainPredicate(AnimationState<MelkorEntity> state) {
        AnimationController controller = state.getController();
        String anim = (String)this.entityData.get(DATA_ANIMATION);
        controller.setTransitionLength(((Integer)this.entityData.get(DATA_BLEND)).intValue());
        int gen = (Integer)this.entityData.get(DATA_ANIMATION_GEN);
        if (gen != this.lastSeenAnimationGen) {
            this.lastSeenAnimationGen = gen;
            controller.forceAnimationReset();
            controller.stop();
        }
        if (!anim.isEmpty()) {
            return state.setAndContinue(RawAnimation.begin().thenPlay(anim));
        }
        if (state.isMoving()) {
            return state.setAndContinue(this.isRetreating() ? BACKWARDS : RUN);
        }
        if (!this.isSeated()) {
            return PlayState.CONTINUE;
        }
        return state.setAndContinue(IDLE);
    }

    private boolean isRetreating() {
        double toTargetZ;
        LivingEntity target = this.getTarget();
        if (target == null) {
            return false;
        }
        Vec3 d = this.getDeltaMovement();
        if (d.x * d.x + d.z * d.z < 1.0E-4) {
            return false;
        }
        double toTargetX = target.getX() - this.getX();
        return d.x * toTargetX + d.z * (toTargetZ = target.getZ() - this.getZ()) < 0.0;
    }

    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.animatableCache;
    }

    public double getTick(Object entity) {
        return this.tickCount;
    }

    public static enum GravityHold {
        LEAP,
        ROOT_MOTION,
        SCRIPTED;

    }

    private record ScheduledEffect(int atTick, Consumer<MelkorEntity> action) {
    }
}

