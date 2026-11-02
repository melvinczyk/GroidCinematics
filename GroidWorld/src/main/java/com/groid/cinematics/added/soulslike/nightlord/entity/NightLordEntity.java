package com.groid.cinematics.added.soulslike.nightlord.entity;

import com.groid.cinematics.added.soulslike.nightlord.attack.Attack;
import com.groid.cinematics.added.soulslike.nightlord.attack.AttackEffects;
import com.groid.cinematics.added.soulslike.nightlord.attack.CombatAttackEvaluator;
import com.groid.cinematics.added.soulslike.nightlord.attack.NightLordAttacks;
import com.groid.cinematics.added.soulslike.nightlord.config.NightLordConfig;
import com.groid.cinematics.added.soulslike.nightlord.entity.Moveset;
import com.groid.cinematics.added.soulslike.nightlord.entity.NightLordAttackGoal;
import com.groid.cinematics.added.soulslike.nightlord.entity.NightLordPhaseChangeGoal;
import com.groid.cinematics.added.soulslike.nightlord.entity.NightLordTargetGoal;
import com.groid.cinematics.added.soulslike.nightlord.entity.TeleportVisual;
import com.groid.cinematics.added.soulslike.nightlord.item.ModItems;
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
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class NightLordEntity
extends Monster
implements GeoEntity {
    private static final EntityDataAccessor<String> DATA_ANIMATION = SynchedEntityData.defineId(NightLordEntity.class, (EntityDataSerializer)EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> DATA_ANIMATION_GEN = SynchedEntityData.defineId(NightLordEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_TELEPORT_VISUAL = SynchedEntityData.defineId(NightLordEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_PHASE = SynchedEntityData.defineId(NightLordEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_BLEND = SynchedEntityData.defineId(NightLordEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_MOVESET = SynchedEntityData.defineId(NightLordEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_TEXTURE_SET = SynchedEntityData.defineId(NightLordEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_LIGHTNING_BONE = SynchedEntityData.defineId(NightLordEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_TEXTURE_FRAME = SynchedEntityData.defineId(NightLordEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private final AnimatableInstanceCache animatableCache = GeckoLibUtil.createInstanceCache((GeoAnimatable)this);
    private final ServerBossEvent bossBar = new ServerBossEvent((Component)Component.literal((String)"The Nightlord").withStyle(new ChatFormatting[]{ChatFormatting.AQUA, ChatFormatting.BOLD}), BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.PROGRESS);
    final CombatAttackEvaluator evaluator = new CombatAttackEvaluator();
    private Attack currentAttack;
    private boolean phaseChanging;
    private boolean phaseChangeDone;
    private int lastSpecialElement = 0;
    private boolean animationLocked;
    private int lastSeenAnimationGen = -1;
    public int lastSwordParticleTick = -1;
    public static final double DETECTION_RANGE = 25.0;
    public static final double COMBAT_LEASH = 50.0;
    private static final float NON_PLAYER_DAMAGE_TAKEN = 0.5f;
    private static final int OUT_OF_COMBAT_GRACE_TICKS = 200;
    private static final double REGEN_FRACTION_PER_SECOND = 0.04;
    private int noTargetTicks;
    private static final double SNAP_DISTANCE_SQR = 64.0;
    private int snapTransitionsOnTick = -1;
    public static final int TEXTURE_FRAMES = 15;
    public static final int TEXTURE_SET_NONE = 0;
    public static final int TEXTURE_SET_SPEAR = 1;
    public static final int TEXTURE_SET_SMASH = 2;
    public static final int LIGHTNING_BONE_NONE = 0;
    public static final int LIGHTNING_BONE_SWORD = 1;
    public static final int LIGHTNING_BONE_LIGHTNING = 2;
    public static final int LIGHTNING_BONE_SWORD2 = 3;
    private final List<ScheduledEffect> scheduledEffects = new ArrayList<ScheduledEffect>();
    private final EnumSet<GravityHold> gravityHolds = EnumSet.noneOf(GravityHold.class);
    private Vec3 leapFrom;
    private Vec3 leapDelta;
    private double leapPeak;
    private int leapTotalTicks;
    private int leapTick;
    private static final double LEAP_CANCEL_DROP = 0.8;
    private static final int FOCUS_TICKS = 200;
    private int focusTimer;
    private Consumer<NightLordEntity> landingAction;
    private boolean leftGroundSinceLeap;
    private int landingWaitTicks;
    private static final int MUSIC_LOOP_TICKS = 6040;
    private int musicTimer;
    public static final int SPECIAL_ATTACK_DELAY_TICKS = 1960;
    private int specialAttackTimer;
    private String currentMusicTrack = "";
    private static final double MUSIC_RADIUS = 75.0;
    private final Set<UUID> musicListeners = new HashSet<UUID>();
    private static final int WALK_CYCLE_TICKS = 36;
    private static final int RUN_CYCLE_TICKS = 12;
    private int footstepTick;
    private boolean footstepWasRunning;
    private double lastFootstepX;
    private double lastFootstepZ;
    private boolean giantBoltForced;
    public static final int BLEND_TICKS = 8;
    public static final double BLEND_SECONDS = 0.4;
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("walking");
    private static final RawAnimation RUN = RawAnimation.begin().thenLoop("running");
    private static final RawAnimation WALK_PHASE2 = RawAnimation.begin().thenLoop("walking_phase2");

    public NightLordEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_ANIMATION, "");
        this.entityData.define(DATA_ANIMATION_GEN, 0);
        this.entityData.define(DATA_TELEPORT_VISUAL, TeleportVisual.NONE.ordinal());
        this.entityData.define(DATA_PHASE, 1);
        this.entityData.define(DATA_BLEND, 8);
        this.entityData.define(DATA_MOVESET, Moveset.SOC.ordinal());
        this.entityData.define(DATA_TEXTURE_SET, 0);
        this.entityData.define(DATA_TEXTURE_FRAME, 0);
        this.entityData.define(DATA_LIGHTNING_BONE, 0);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 500.0).add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.ATTACK_DAMAGE, 8.0).add(Attributes.ARMOR, 10.0).add(Attributes.FOLLOW_RANGE, 50.0);
    }

    private void applyConfigAttributes() {
        AttributeInstance speed;
        AttributeInstance armor;
        AttributeInstance maxHealth = this.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null) {
            maxHealth.setBaseValue(500.0 * (Double)NightLordConfig.HEALTH_MULTIPLIER.get());
            this.setHealth(this.getMaxHealth());
        }
        if ((armor = this.getAttribute(Attributes.ARMOR)) != null) {
            armor.setBaseValue(10.0 * (Double)NightLordConfig.ARMOR_MULTIPLIER.get());
        }
        if ((speed = this.getAttribute(Attributes.MOVEMENT_SPEED)) != null) {
            speed.setBaseValue(0.25 * (Double)NightLordConfig.SPEED_MULTIPLIER.get());
        }
    }

    public boolean isPushable() {
        return false;
    }

    public void knockback(double strength, double x, double z) {
    }

    protected void registerGoals() {
        this.goalSelector.addGoal(0, (Goal)new FloatGoal((Mob)this));
        this.goalSelector.addGoal(1, (Goal)new NightLordPhaseChangeGoal(this));
        this.goalSelector.addGoal(2, (Goal)new NightLordAttackGoal(this));
        this.targetSelector.addGoal(1, (Goal)new NightLordTargetGoal(this));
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
        this.tickTextureSet();
        this.tickScheduledEffects();
        this.tickScriptedLeap();
        this.tickLandingAction();
        this.tickTargetFocus();
        this.tickMusicLoop();
        this.tickMusicListeners();
        this.tickFootsteps();
        this.tickGiantBoltTrigger();
        this.tickSpecialAttackTimer();
        this.tickOutOfCombatReset();
    }

    public boolean hurt(DamageSource source, float amount) {
        float newHealth;
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return super.hurt(source, amount);
        }
        if (this.phaseChanging) {
            return false;
        }
        if (!(source.getEntity() instanceof Player)) {
            amount *= 0.5f;
        }
        if (this.phase() == 1 && !this.phaseChangeDone && (newHealth = this.getHealth() - amount) <= 0.0f) {
            this.setHealth(1.0f);
            if (!this.phaseChanging) {
                this.phaseChanging = true;
                this.phaseChangeDone = true;
                this.setTeleportVisual(TeleportVisual.NONE);
                this.clearCurrentAttack();
                this.playCueSound("slb.soc.death.1");
            }
            return true;
        }
        return super.hurt(source, amount);
    }

    public void clearPhaseChanging() {
        this.phaseChanging = false;
        this.setAnimationState(null, 8);
    }

    public boolean isPhaseChanging() {
        return this.phaseChanging;
    }

    public void die(DamageSource cause) {
        super.die(cause);
        this.setTeleportVisual(TeleportVisual.NONE);
        this.setAnimationState("aw_death", 8);
        this.animationLocked = true;
        this.stopMusic();
        this.playCueSound("slb.aw.death");
        this.bossBar.removeAllPlayers();
    }

    protected void tickDeath() {
        ++this.deathTime;
        int holdTicks = 80;
        if (this.deathTime >= holdTicks && !this.level().isClientSide()) {
            AttackEffects.spawnDeathBurst(this);
            this.announceSlain();
            this.dropDarkMoonGreatsword();
            BossAdvancements.grant((Entity)this, "defeat_nl", "defeat_night_lord");
            this.remove(Entity.RemovalReason.KILLED);
        }
    }

    private void dropDarkMoonGreatsword() {
        ItemStack stack = new ItemStack((ItemLike)ModItems.DARK_MOON_GREATSWORD.get());
        stack.enchant(Enchantments.UNBREAKING, 3);
        stack.enchant(Enchantments.SHARPNESS, 5);
        stack.enchant(Enchantments.MENDING, 1);
        stack.getOrCreateTag().putBoolean("Unbreakable", true);
        float yaw = this.getYRot() * ((float)Math.PI / 180);
        double x = this.getX() - (double)Mth.sin((float)yaw) * 3.0 - (double)Mth.cos((float)yaw) * 0.5;
        double z = this.getZ() + (double)Mth.cos((float)yaw) * 3.0 - (double)Mth.sin((float)yaw) * 0.5;
        ItemEntity drop = new ItemEntity(this.level(), x, this.getY() + 0.1, z, stack);
        drop.setDefaultPickUpDelay();
        this.level().addFreshEntity((Entity)drop);
    }

    private void tickOutOfCombatReset() {
        if (this.getTarget() != null) {
            this.noTargetTicks = 0;
            return;
        }
        if (this.isPhaseChanging() || this.isDeadOrDying()) {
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
        if (this.phase() != 1) {
            this.setPhase(1);
            this.phaseChangeDone = false;
            this.giantBoltForced = false;
            this.specialAttackTimer = 0;
            this.evaluator.resetCombo();
            this.setTeleportVisual(TeleportVisual.NONE);
            this.setTextureSet(0);
            this.setLightningBone(0);
        }
    }

    public void setTarget(@Nullable LivingEntity target) {
        boolean hadTarget = this.getTarget() != null;
        super.setTarget(target);
        if (!hadTarget && target != null && this.phase() == 1) {
            this.switchMusicTrackOnce("slb.nl.music.1");
        }
    }

    public Moveset getMoveset() {
        Moveset[] values = Moveset.values();
        int ordinal = (Integer)this.entityData.get(DATA_MOVESET);
        return values[Math.floorMod(ordinal, values.length)];
    }

    public void setMoveset(Moveset moveset) {
        this.entityData.set(DATA_MOVESET, moveset.ordinal());
    }

    public void rollMovesetSwitch() {
        if (this.getRandom().nextFloat() >= 0.5f) {
            return;
        }
        Moveset next = this.getMoveset() == Moveset.SOC ? Moveset.AW : Moveset.SOC;
        this.setMoveset(next);
        if (this.phase() != 2) {
            return;
        }
        this.playCueSound("slb.soc.switch_mode");
        AttackEffects.spawnMovesetSwitchBurst(this, next);
    }

    public int getPhase() {
        return this.phase();
    }

    public void setPhase(int phase) {
        this.entityData.set(DATA_PHASE, phase);
    }

    private int phase() {
        return (Integer)this.entityData.get(DATA_PHASE);
    }

    public CombatAttackEvaluator getEvaluator() {
        return this.evaluator;
    }

    public void triggerAttackAnimation(Attack attack) {
        this.triggerAttackAnimation(attack, null);
    }

    public void triggerAttackAnimation(Attack attack, @Nullable String clipOverride) {
        this.currentAttack = attack;
        this.setAnimationState(clipOverride != null ? clipOverride : attack.animationName(), attack.blendTicks() >= 0 ? attack.blendTicks() : 8);
    }

    public void clearCurrentAttack() {
        this.currentAttack = null;
        if (!this.phaseChanging) {
            this.setAnimationState(null, 8);
        }
    }

    public void triggerCinematicAnimation(@Nullable String animName) {
        this.setAnimationState(animName, 8);
    }

    public void triggerCinematicAnimation(@Nullable String animName, int blendTicks) {
        this.setAnimationState(animName, blendTicks);
    }

    @Nullable
    public String getCinematicAnimation() {
        String anim = (String)this.entityData.get(DATA_ANIMATION);
        return anim.isEmpty() ? null : anim;
    }

    public String currentAnimationName() {
        return (String)this.entityData.get(DATA_ANIMATION);
    }

    public void lerpTo(double x, double y, double z, float yaw, float pitch, int steps, boolean teleport) {
        if (this.distanceToSqr(x, y, z) > 64.0) {
            this.setPos(x, y, z);
            this.setYRot(yaw);
            this.setXRot(pitch);
            this.setYHeadRot(yaw);
            this.setYBodyRot(yaw);
            return;
        }
        super.lerpTo(x, y, z, yaw, pitch, steps, teleport);
    }

    public AABB getBoundingBoxForCulling() {
        if ("gigant_lightning_bolt".equals(this.currentAnimationName())) {
            return super.getBoundingBoxForCulling().expandTowards(0.0, 36.0, 0.0).inflate(4.0, 0.0, 4.0);
        }
        return super.getBoundingBoxForCulling();
    }

    public TeleportVisual getTeleportVisual() {
        TeleportVisual[] values = TeleportVisual.values();
        int ordinal = (Integer)this.entityData.get(DATA_TELEPORT_VISUAL);
        return values[Math.floorMod(ordinal, values.length)];
    }

    public void setTeleportVisual(TeleportVisual v) {
        this.entityData.set(DATA_TELEPORT_VISUAL, v.ordinal());
    }

    public void snapTransitionsThisTick() {
        this.snapTransitionsOnTick = this.tickCount;
    }

    private void setAnimationState(@Nullable String animName, int blendTicks) {
        String next;
        if (this.animationLocked) {
            return;
        }
        if (this.tickCount == this.snapTransitionsOnTick) {
            blendTicks = 0;
        }
        this.entityData.set(DATA_BLEND, Math.max(0, blendTicks));
        String string = next = animName == null ? "" : animName;
        if (!next.isEmpty()) {
            this.entityData.set(DATA_ANIMATION_GEN, ((Integer)this.entityData.get(DATA_ANIMATION_GEN) + 1));
        }
        this.entityData.set(DATA_ANIMATION, next);
    }

    private void announceSlain() {
        Level level = this.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        SoundEvent sound = ModSounds.get("slb.boss_slain");
        ClientboundSetTitleTextPacket title = new ClientboundSetTitleTextPacket((Component)Component.literal((String)"NIGHTLORD SLAIN").withStyle(st -> st.withColor(ChatFormatting.AQUA)));
        ClientboundSetTitlesAnimationPacket times = new ClientboundSetTitlesAnimationPacket(30, 60, 30);
        for (ServerPlayer player : serverLevel.players()) {
            if (this.distanceTo((Entity)player) > 75.0f) continue;
            player.connection.send((Packet)times);
            player.connection.send((Packet)title);
        }
        if (sound != null) {
            serverLevel.playSound(null, this.blockPosition(), sound, SoundSource.VOICE, 0.5f, 0.5f);
        }
    }

    public void setTextureSet(int set) {
        if ((Integer)this.entityData.get(DATA_TEXTURE_SET) == set) {
            return;
        }
        this.entityData.set(DATA_TEXTURE_SET, set);
        this.entityData.set(DATA_TEXTURE_FRAME, 0);
    }

    public int textureSet() {
        return (Integer)this.entityData.get(DATA_TEXTURE_SET);
    }

    public void setLightningBone(int bone) {
        this.entityData.set(DATA_LIGHTNING_BONE, bone);
    }

    public int lightningBone() {
        return (Integer)this.entityData.get(DATA_LIGHTNING_BONE);
    }

    public int textureFrame() {
        return (Integer)this.entityData.get(DATA_TEXTURE_FRAME);
    }

    private void tickTextureSet() {
        if ((Integer)this.entityData.get(DATA_TEXTURE_SET) == 0) {
            return;
        }
        this.entityData.set(DATA_TEXTURE_FRAME, (((Integer)this.entityData.get(DATA_TEXTURE_FRAME) + 1) % 15));
    }

    public void schedule(int delayTicks, Consumer<NightLordEntity> action) {
        this.scheduledEffects.add(new ScheduledEffect(this.tickCount + Math.max(0, delayTicks), action));
    }

    public void holdGravity(GravityHold who) {
        if (this.gravityHolds.add(who)) {
            this.applyGravityHolds();
        }
    }

    public void releaseGravity(GravityHold who) {
        if (this.gravityHolds.remove(who)) {
            this.applyGravityHolds();
        }
    }

    public void releaseAllGravityHolds() {
        if (!this.gravityHolds.isEmpty()) {
            this.gravityHolds.clear();
            this.applyGravityHolds();
        }
    }

    private void applyGravityHolds() {
        this.setNoGravity(!this.gravityHolds.isEmpty());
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

    private void tickScriptedLeap() {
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

    private void tickTargetFocus() {
        Level level = this.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        if (--this.focusTimer > 0) {
            return;
        }
        this.focusTimer = 200;
        List<ServerPlayer> candidates = serverLevel.players().stream().filter(p -> p.isAlive() && !p.isCreative() && !p.isSpectator()).filter(p -> (double)this.distanceTo((Entity)p) <= 50.0).toList();
        if (candidates.size() < 2) {
            return;
        }
        ServerPlayer pick = candidates.get(this.getRandom().nextInt(candidates.size()));
        if (pick != this.getTarget()) {
            this.setTarget((LivingEntity)pick);
        }
    }

    public void scheduleOnLanding(Consumer<NightLordEntity> action) {
        this.landingAction = action;
        this.leftGroundSinceLeap = false;
        this.landingWaitTicks = 0;
    }

    private void tickLandingAction() {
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
        Consumer<NightLordEntity> action = this.landingAction;
        this.landingAction = null;
        this.leftGroundSinceLeap = false;
        action.accept(this);
    }

    private void tickScheduledEffects() {
        if (this.scheduledEffects.isEmpty()) {
            return;
        }
        List<ScheduledEffect> due = this.scheduledEffects.stream().filter(e -> e.atTick() <= this.tickCount).toList();
        if (due.isEmpty()) {
            return;
        }
        this.scheduledEffects.removeAll(due);
        for (ScheduledEffect effect : due) {
            effect.action().accept(this);
        }
    }

    public int nextSpecialElement() {
        int next = this.getRandom().nextInt(5) + 1;
        if (next == this.lastSpecialElement) {
            next = next % 5 + 1;
        }
        this.lastSpecialElement = next;
        return next;
    }

    public void armSpecialAttack(int delayTicks) {
        this.specialAttackTimer = delayTicks;
    }

    private void tickSpecialAttackTimer() {
        if (this.specialAttackTimer <= 0) {
            return;
        }
        if (--this.specialAttackTimer > 0) {
            return;
        }
        NightLordAttacks.ALL.stream().filter(a -> a.id().equals("soc_special_attack")).findFirst().ifPresent(this.evaluator::forceNextAttack);
    }

    private void tickMusicLoop() {
        if (this.musicTimer <= 0) {
            return;
        }
        if (--this.musicTimer > 0) {
            return;
        }
        String again = this.currentMusicTrack.isEmpty() ? (this.phase() == 2 ? "slb.nl.music.2" : "slb.nl.music.1") : this.currentMusicTrack;
        this.switchMusicTrack(again);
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
        this.musicTimer = 6040;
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

    private void tickGiantBoltTrigger() {
        if (this.giantBoltForced) {
            return;
        }
        if (!(this.level() instanceof ServerLevel)) {
            return;
        }
        if (this.phase() != 2 || this.isPhaseChanging() || this.isDeadOrDying()) {
            return;
        }
        if (this.getTarget() == null) {
            return;
        }
        if (this.getHealth() > this.getMaxHealth() / 3.0f) {
            return;
        }
        this.giantBoltForced = true;
        NightLordAttacks.ALL.stream().filter(a -> a.id().equals("soc_gigant_lightning_bolt")).findFirst().ifPresent(this.evaluator::forceNextAttack);
    }

    private void tickFootsteps() {
        boolean running;
        if (!(this.level() instanceof ServerLevel)) {
            return;
        }
        double dx = this.getX() - this.lastFootstepX;
        double dz = this.getZ() - this.lastFootstepZ;
        this.lastFootstepX = this.getX();
        this.lastFootstepZ = this.getZ();
        String anim = this.currentAnimationName();
        if (anim.equals("running") || anim.equals("aw_running")) {
            running = true;
        } else if (anim.equals("walking") || anim.equals("aw_walking") || anim.equals("walking_phase2")) {
            running = false;
        } else if (anim.isEmpty()) {
            double moved = Math.sqrt(dx * dx + dz * dz);
            if (moved < 0.01) {
                this.footstepTick = 0;
                return;
            }
            running = this.phase() == 2 && moved > 0.14;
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
            } else if (t == 0 && this.footstepTick > 1 && this.getMoveset() == Moveset.AW) {
                this.playFootstep("slb.soc.armor");
            }
        } else if (t == 0 || t == 19) {
            this.playFootstep("slb.soc.walking");
        } else if (t == 11 || t == 29) {
            this.playFootstep("slb.soc.armor");
        }
    }

    private void playFootstep(String soundId) {
        SoundEvent sound = ModSounds.get(soundId);
        if (sound != null) {
            this.level().playSound(null, this.blockPosition(), sound, SoundSource.HOSTILE, 3.0f, 0.75f);
        }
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

    public void playCueSound(String soundId) {
        SoundEvent sound = ModSounds.get(soundId);
        if (sound != null) {
            this.level().playSound(null, this.blockPosition(), sound, SoundSource.HOSTILE, 3.0f, 1.0f);
        }
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController[]{new AnimationController((GeoAnimatable)this, "main", 8, this::mainPredicate)});
    }

    private PlayState mainPredicate(AnimationState<NightLordEntity> state) {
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
            if (this.phase() == 2) {
                return state.setAndContinue(state.isMoving() && this.isSprintingPace() ? RUN : WALK_PHASE2);
            }
            return state.setAndContinue(WALK);
        }
        return state.setAndContinue(IDLE);
    }

    private boolean isSprintingPace() {
        Vec3 d = this.getDeltaMovement();
        return Math.sqrt(d.x * d.x + d.z * d.z) > 0.14;
    }

    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.animatableCache;
    }

    @Nullable
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType, @Nullable SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
        this.setPhase(1);
        this.setMoveset(Moveset.SOC);
        this.applyConfigAttributes();
        return super.finalizeSpawn(level, difficulty, spawnType, spawnData, dataTag);
    }

    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    protected boolean shouldDespawnInPeaceful() {
        return false;
    }

    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("NLPhase", this.getPhase());
        tag.putString("NLMoveset", this.getMoveset().name());
        tag.putBoolean("NLPhaseChangeDone", this.phaseChangeDone);
    }

    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("NLPhase")) {
            this.setPhase(tag.getInt("NLPhase"));
        }
        if (tag.contains("NLMoveset")) {
            try {
                this.setMoveset(Moveset.valueOf(tag.getString("NLMoveset")));
            }
            catch (IllegalArgumentException illegalArgumentException) {
                // empty catch block
            }
        }
        this.phaseChangeDone = tag.getBoolean("NLPhaseChangeDone");
    }

    public static enum GravityHold {
        ROOT_MOTION,
        LEAP,
        SCRIPTED;

    }

    private record ScheduledEffect(int atTick, Consumer<NightLordEntity> action) {
    }
}

