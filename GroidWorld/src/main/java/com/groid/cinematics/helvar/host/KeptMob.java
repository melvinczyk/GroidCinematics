package com.groid.cinematics.helvar.host;

import com.groid.cinematics.helvar.army.HostEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * One of Helvar's kept, in a body of his castle's soldiers (models from tools/host_mobs: Block Factory's Bosses' soul skeletons
 * and knights, modified). What every one of them shares:
 * <ul>
 * <li>it is undead and soul-bound: wither, poison and fire do not touch it;</li>
 * <li>it can <b>rise</b>: summoned by the host, it claws up out of the ground ({@link #RISE_TICKS}), untouchable and still while it does;</li>
 * <li>it <b>dies slowly</b>: its death animation plays out ({@link #deathTicks()}) while his ledger opens over it (KeptFx);</li>
 * <li>its moves are named and synced: the server calls {@link #act(String)} (GeckoLib triggerable animations on the "act" controller),
 * the body controller plays idle / walk / rise / death, or a held loop from {@link #holdLoop()} (a shield wall, a planted standard).</li>
 * </ul>
 */
public abstract class KeptMob extends Monster implements GeoEntity, HostEntities.Acts, com.groid.cinematics.helvar.army.Rising.Climber {
    public static final int RISE_TICKS = 48;
    private static final EntityDataAccessor<Integer> RISING = SynchedEntityData.defineId(KeptMob.class, EntityDataSerializers.INT);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    protected final String ident;
    private final RawAnimation idle, walk, run, rise, death;
    /** Server: no new move before this tick. */
    protected int busyUntil;

    protected KeptMob(EntityType<? extends Monster> type, Level level, String ident) {
        super(type, level);
        this.ident = ident;
        idle = loop(ident, "idle");
        walk = loop(ident, walkName());
        run = loop(ident, "run");
        rise = RawAnimation.begin().thenPlay("animation." + ident + ".rise");
        death = RawAnimation.begin().thenPlayAndHold("animation." + ident + ".death");
        xpReward = 12;
    }

    protected static RawAnimation loop(String ident, String name) {
        return RawAnimation.begin().thenLoop("animation." + ident + "." + name);
    }

    protected static RawAnimation once(String ident, String name) {
        return RawAnimation.begin().thenPlay("animation." + ident + "." + name);
    }

    protected String walkName() {
        return "walk";
    }

    /** Playback speed of the walk/run loop (1 = as authored); a mob whose gait is tuned to a pace overrides this to keep its feet planted. */
    protected double moveAnimSpeed() {
        return 1;
    }

    /** True while the mob's "run" loop (a body that has one) replaces its walk. */
    protected boolean running() {
        return false;
    }

    public static AttributeSupplier.Builder kept(double hp, double armor, double damage, double speed) {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, hp).add(Attributes.ARMOR, armor).add(Attributes.ARMOR_TOUGHNESS, armor / 3)
                .add(Attributes.ATTACK_DAMAGE, damage).add(Attributes.MOVEMENT_SPEED, speed).add(Attributes.FOLLOW_RANGE, 48)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.4);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(RISING, 0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 0.6));
        goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 16F));
        goalSelector.addGoal(10, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this, KeptMob.class).setAlertOthers());
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, false));
    }

    // ------------------------------------------------------------------ rising

    /** Starts it clawing out of the ground (server). */
    public void beginRise() {
        entityData.set(RISING, RISE_TICKS);
        getNavigation().stop();
    }

    public boolean isRising() {
        return entityData.get(RISING) > 0;
    }

    @Override
    public int riseTicks() {
        return isRising() ? entityData.get(RISING) : 0;
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance diff, MobSpawnType how, @Nullable SpawnGroupData data, @Nullable CompoundTag tag) {
        SpawnGroupData out = super.finalizeSpawn(level, diff, how, data, tag);
        if (how == MobSpawnType.EVENT || how == MobSpawnType.MOB_SUMMONED || how == MobSpawnType.SPAWN_EGG) beginRise();
        return out;
    }

    @Override
    public void tick() {
        super.tick();
        int r = entityData.get(RISING);
        if (r > 0) {
            if (!level().isClientSide()) entityData.set(RISING, r - 1);
            setDeltaMovement(0, Math.min(0, getDeltaMovement().y), 0);
            if (level().isClientSide() && r > 8) {
                BlockState below = level().getBlockState(blockPosition().below());
                if (!below.isAir()) for (int i = 0; i < 3; i++)
                    level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, below), getRandomX(0.9), getY() + 0.1, getRandomZ(0.9), 0, 0.15, 0);
                if (random.nextInt(2) == 0) level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, getRandomX(0.6), getY() + 0.2, getRandomZ(0.6), 0, 0.03, 0);
            }
            if (!level().isClientSide() && r == RISE_TICKS) level().playSound(null, blockPosition(), SoundEvents.ROOTED_DIRT_BREAK, SoundSource.HOSTILE, 1.4F, 0.5F);
        }
        if (level().isClientSide()) clientFx();
    }

    /** Client-only flourishes every tick (soul light trailing off it, etc.). */
    protected void clientFx() {
        if (random.nextInt(6) == 0) level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, getRandomX(0.5), getY() + getBbHeight() * (0.3 + random.nextDouble() * 0.5), getRandomZ(0.5), 0, 0.01, 0);
    }

    /** Nothing moves it and it does nothing until it stands (vanilla skips its AI and movement input while immobile). */
    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || isRising();
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return isRising() && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY) || super.isInvulnerableTo(source);
    }

    // ------------------------------------------------------------------ what it is

    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return effect.getEffect() != MobEffects.WITHER && effect.getEffect() != MobEffects.POISON && super.canBeAffected(effect);
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public boolean causeFallDamage(float distance, float mult, DamageSource source) {
        return false;
    }

    /** Nothing of Helvar's harms another of his (their swings, arcs and slams pass through their own). */
    @Override
    public boolean isAlliedTo(net.minecraft.world.entity.Entity other) {
        return other instanceof KeptMob || other.getPersistentData().contains(com.groid.cinematics.helvar.army.Units.HOST)
                || other.getPersistentData().getBoolean(com.groid.cinematics.helvar.Bearers.KEPT) || super.isAlliedTo(other);
    }

    @Override
    public boolean removeWhenFarAway(double dist) {
        return false;
    }

    // ------------------------------------------------------------------ dying slowly

    protected int deathTicks() {
        return 34;
    }

    @Override
    protected void tickDeath() {
        ++deathTime;
        if (level().isClientSide() && deathTime > deathTicks() - 10 && random.nextInt(2) == 0)
            level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, getRandomX(0.8), getY() + random.nextDouble() * 0.6, getRandomZ(0.8), 0, 0.02, 0);
        if (deathTime >= deathTicks() && !level().isClientSide() && !isRemoved()) {
            level().broadcastEntityEvent(this, (byte) 60);
            remove(RemovalReason.KILLED);
        }
    }

    // ------------------------------------------------------------------ moves

    @Override
    public void act(String move) {
        triggerAnim("act", move);
    }

    /** A move (server): its animation on every client, and the mob is held for {@code ticks}. */
    protected void play(String move, int ticks) {
        act(move);
        busyUntil = tickCount + ticks;
        getNavigation().stop();
    }

    public boolean busy() {
        return tickCount < busyUntil;
    }

    /** The one-shot moves this body can play on the "act" controller. */
    protected abstract String[] moves();

    /** A loop that replaces idle/walk while it is true (shield wall, planted standard...), or null. */
    @Nullable
    protected RawAnimation holdLoop() {
        return null;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "body", 4, s -> {
            if (isDeadOrDying()) return s.setAndContinue(death);
            if (isRising()) return s.setAndContinue(rise);
            RawAnimation hold = holdLoop();
            if (hold != null) return s.setAndContinue(hold);
            boolean moving = s.isMoving();
            s.getController().setAnimationSpeed(moving ? moveAnimSpeed() : 1);
            return s.setAndContinue(moving ? (running() ? run : walk) : idle);
        }));
        var act = new AnimationController<>(this, "act", 3, s -> PlayState.STOP);
        for (String m : moves()) act.triggerableAnim(m, once(ident, m));
        controllers.add(act);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    // ------------------------------------------------------------------ shared helpers

    /** Players (and villagers) in a cone ahead of it: the shape of every telegraphed arc. */
    protected java.util.List<LivingEntity> inArc(double radius, double halfAngleDeg, float yawDeg) {
        var f = net.minecraft.world.phys.Vec3.directionFromRotation(0, yawDeg);
        return level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(radius, 2, radius), v -> {
            if (v == this || isAlliedTo(v) || !v.isAlive()) return false;
            var to = v.position().subtract(position()).multiply(1, 0, 1);
            if (to.length() > radius) return false;
            return to.length() < 0.6 || Math.toDegrees(Math.acos(Math.max(-1, Math.min(1, to.normalize().dot(f))))) <= halfAngleDeg;
        });
    }

    protected void sound(SoundEvent s, float vol, float pitch) {
        level().playSound(null, blockPosition(), s, SoundSource.HOSTILE, vol, pitch);
    }

    protected ServerLevel server() {
        return (ServerLevel) level();
    }

    @Override
    public float getVoicePitch() {
        return 0.6F + random.nextFloat() * 0.15F;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SKELETON_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WITHER_SKELETON_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WITHER_SKELETON_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(SoundEvents.WITHER_SKELETON_STEP, 0.4F, 0.8F);
    }
}
