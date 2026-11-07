package com.groid.cinematics.added.kotm;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * GROID: the chassis of the ported KOTM mobs (docs/THIRD_PARTY.md). The originals are MCreator {@code TamableAnimal}s driven by global tick events and a static work queue; here each
 * is a plain {@link Monster} hostile to players, with no owner, taming, riding, items or drops. A mob supplies its numbers, {@link #registerMoves} and {@link #combatTick}; this holds
 * what all of them share: a synced one-shot animation, delayed hits tied to this entity, the boss bar, target goals and damage helpers.
 */
public abstract class KotmBeast extends Monster implements GeoEntity {
    private static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(KotmBeast.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> ANIMATION_SEQ = SynchedEntityData.defineId(KotmBeast.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(KotmBeast.class, EntityDataSerializers.STRING);

    private record Later(int at, Runnable work) {}

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final ServerBossEvent bossBar;
    private final List<Later> later = new ArrayList<>();
    private final Map<String, Runnable> moves = new LinkedHashMap<>();
    private int age;
    private int rootedUntil;
    private int actingUntil;
    private int seenSeq;
    private boolean actionPlaying;

    protected KotmBeast(EntityType<? extends KotmBeast> type, Level level) {
        super(type, level);
        this.xpReward = 50;
        this.setMaxUpStep(2.0F);
        this.setPersistenceRequired();
        this.bossBar = new ServerBossEvent(getDisplayName(), barColor(), BossEvent.BossBarOverlay.PROGRESS);
        registerMoves(moves);
    }

    // ---- what a mob supplies ----------------------------------------------------------------------------------------------------------

    /** Its moves by name, as {@code moves.put("smash", this::smash)}: {@link #combatTick} runs them on the original's timing and {@code /groid kotm move} runs one to test it. */
    protected abstract void registerMoves(Map<String, Runnable> moves);

    /** Runs once a server tick while alive, with the target if there is one: the original's attack cycle goes here. */
    protected abstract void combatTick(LivingEntity target);

    /** The texture's file name without {@code .png} ({@link #setTexture} changes it later). Called from the constructor: a constant only. */
    protected abstract String defaultTexture();

    protected String idleAnim() { return "idle"; }
    protected String walkAnim() { return "walk"; }
    /** The looping animation to play while no one-shot runs; override for flight, swimming, a sprint. */
    protected String loopAnim(boolean moving) { return moving ? walkAnim() : idleAnim(); }
    /** Played while dying, or null for the vanilla fall over. */
    protected String deathAnim() { return null; }
    /** How long the body stays before it goes: the length of {@link #deathAnim}. */
    protected int deathTicks() { return 20; }
    /** Played once when it spawns, or null. */
    protected String birthAnim() { return null; }
    protected int birthAnimTicks() { return 0; }
    /** The plain melee swing: picks an animation for a landed hit, or null for none. */
    protected String meleeAnim() { return null; }
    protected BossEvent.BossBarColor barColor() { return BossEvent.BossBarColor.RED; }
    /** False for a helper or a small phase: no bar on the screen. */
    protected boolean hasBossBar() { return true; }
    protected double meleeSpeed() { return 1.2D; }
    /** Squared reach of the melee goal; big bodies need much more than vanilla's. */
    protected double meleeReachSqr(LivingEntity target) { return getBbWidth() * getBbWidth() * 2.0D + target.getBbWidth(); }
    /** Damage this body ignores (the original's {@code hurt} filter). */
    protected boolean immuneTo(DamageSource source) { return false; }

    // ---- goals: hostile to players, nothing owned ---------------------------------------------------------------------------------------

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, meleeSpeed(), true) {
            @Override
            protected double getAttackReachSqr(LivingEntity target) {
                return meleeReachSqr(target);
            }
            @Override
            public boolean canUse() {
                return !isRooted() && super.canUse();
            }
            @Override
            public boolean canContinueToUse() {
                return !isRooted() && super.canContinueToUse();
            }
        });
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    // ---- one-shots -----------------------------------------------------------------------------------------------------------------------

    /** Plays a one-shot on every client (the same one again restarts it) and marks this busy for {@code ticks}. */
    public void play(String animation, int ticks) {
        if (level().isClientSide) return;
        entityData.set(ANIMATION, animation);
        entityData.set(ANIMATION_SEQ, entityData.get(ANIMATION_SEQ) + 1);
        actingUntil = Math.max(actingUntil, age + ticks);
    }

    /** Whether a move is under way: the cycle should not start another. */
    public boolean isActing() {
        return age < actingUntil;
    }

    /** Stands still for {@code ticks}: the melee goal lets go, the path stops. */
    public void root(int ticks) {
        rootedUntil = Math.max(rootedUntil, age + ticks);
        getNavigation().stop();
    }

    public boolean isRooted() {
        return age < rootedUntil;
    }

    /** Runs {@code work} in {@code ticks} ticks on this entity if it is still alive then (the original's static {@code queueServerWork}, which ran on dead mobs too). */
    public void after(int ticks, Runnable work) {
        later.add(new Later(age + ticks, work));
    }

    public Set<String> moveNames() {
        return moves.keySet();
    }

    /** {@code /groid kotm move}: runs a move now. */
    public boolean runMove(String name) {
        Runnable m = moves.get(name);
        if (m == null) return false;
        m.run();
        return true;
    }

    // ---- ticking ---------------------------------------------------------------------------------------------------------------------------

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide) return;
        age++;
        if (isRooted()) {
            getNavigation().stop();
            setDeltaMovement(getDeltaMovement().multiply(0.0D, 1.0D, 0.0D));
        }
        if (isAlive()) {
            for (Iterator<Later> it = new ArrayList<>(later).iterator(); it.hasNext(); ) {
                Later l = it.next();
                if (l.at <= age) {
                    later.remove(l);
                    l.work.run();
                }
            }
            combatTick(getTarget());
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        bossBar.setProgress(getHealth() / getMaxHealth());
    }

    @Override
    protected void tickDeath() {
        deathTime++;
        if (deathTime >= deathTicks() && !isRemoved() && !level().isClientSide()) {
            level().broadcastEntityEvent(this, (byte) 60);
            remove(RemovalReason.KILLED);
        }
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, SpawnGroupData data, CompoundTag tag) {
        SpawnGroupData d = super.finalizeSpawn(world, difficulty, reason, data, tag);
        if (birthAnim() != null) {
            play(birthAnim(), birthAnimTicks());
            root(birthAnimTicks());
        }
        return d;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (immuneTo(source)) return false;
        if (source.is(DamageTypeTags.IS_EXPLOSION) && source.getEntity() == this) return false;  // its own blasts
        return super.hurt(source, amount);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && !isActing()) {
            String a = meleeAnim();
            if (a != null) play(a, 10);
        }
        return hit;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        if (hasBossBar()) bossBar.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        bossBar.removePlayer(player);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(ANIMATION, "");
        entityData.define(ANIMATION_SEQ, 0);
        entityData.define(TEXTURE, defaultTexture());
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("KotmTexture", getTexture());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("KotmTexture")) setTexture(tag.getString("KotmTexture"));
    }

    public String getTexture() {
        return entityData.get(TEXTURE);
    }

    public void setTexture(String texture) {
        if (!getTexture().equals(texture)) entityData.set(TEXTURE, texture);
    }

    // ---- helpers for moves -----------------------------------------------------------------------------------------------------------------

    /** Everything a sweep can hit: living, not this, not another KOTM mob, no spectators. */
    public List<LivingEntity> foes(double radius) {
        return foes(position().x, position().y, position().z, radius);
    }

    public List<LivingEntity> foes(double x, double y, double z, double radius) {
        return level().getEntitiesOfClass(LivingEntity.class, new AABB(x, y, z, x, y, z).inflate(radius),
                e -> e != this && !(e instanceof KotmBeast) && !e.isSpectator() && e.isAlive());
    }

    public DamageSource hit() {
        return damageSources().mobAttack(this);
    }

    /** At the given volume; pitch 1. */
    public void sound(SoundEvent s, float volume) {
        sound(s, volume, 1.0F);
    }

    public void sound(SoundEvent s, float volume, float pitch) {
        level().playSound(null, getX(), getY(), getZ(), s, SoundSource.HOSTILE, volume, pitch);
    }

    /** A blast that answers to the mobGriefing rule; its damage never hurts this. */
    public void blast(double x, double y, double z, float power) {
        level().explode(this, x, y, z, power, Level.ExplosionInteraction.MOB);
    }

    public ServerLevel server() {
        return (ServerLevel) level();
    }

    /** Throws {@code target} off its feet and makes the client see it. */
    public void fling(LivingEntity target, double x, double y, double z) {
        target.setDeltaMovement(x, y, z);
        target.hurtMarked = true;
        target.hasImpulse = true;
    }

    /**
     * The originals' "kaiju breaks stuff": clears soft blocks from a box around the body as it walks through. Only with mobGriefing, never blocks the wither cannot break, nor any over
     * {@code maxHardness}.
     */
    public void carve(int radius, int height, float maxHardness) {
        if (!level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return;
        BlockPos o = blockPosition();
        for (BlockPos p : BlockPos.betweenClosed(o.offset(-radius, 1, -radius), o.offset(radius, height, radius))) {
            BlockState s = level().getBlockState(p);
            if (s.isAir() || s.is(BlockTags.WITHER_IMMUNE)) continue;
            float h = s.getDestroySpeed(level(), p);
            if (h >= 0 && h <= maxHardness && s.getFluidState().isEmpty()) level().destroyBlock(p, false, this);
        }
    }

    // ---- GeckoLib ----------------------------------------------------------------------------------------------------------------------------

    private PlayState movement(AnimationState<KotmBeast> e) {
        if (isDeadOrDying() && deathAnim() != null) return e.setAndContinue(RawAnimation.begin().thenPlayAndHold(deathAnim()));
        if (actionPlaying) return PlayState.STOP;
        boolean moving = e.isMoving() || Mth.abs(e.getLimbSwingAmount()) > 0.15F;
        return e.setAndContinue(RawAnimation.begin().thenLoop(loopAnim(moving)));
    }

    private PlayState action(AnimationState<KotmBeast> e) {
        int seq = entityData.get(ANIMATION_SEQ);
        if (seq != seenSeq) {
            seenSeq = seq;
            String name = entityData.get(ANIMATION);
            e.getController().forceAnimationReset();
            if (!name.isEmpty()) {
                e.getController().setAnimation(RawAnimation.begin().thenPlay(name));
                actionPlaying = true;
                return PlayState.CONTINUE;
            }
        }
        if (actionPlaying && e.getController().getAnimationState() == AnimationController.State.STOPPED) {
            actionPlaying = false;
            return PlayState.STOP;
        }
        return actionPlaying ? PlayState.CONTINUE : PlayState.STOP;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar data) {
        data.add(new AnimationController<>(this, "movement", 3, this::movement));
        data.add(new AnimationController<>(this, "action", 3, this::action));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
