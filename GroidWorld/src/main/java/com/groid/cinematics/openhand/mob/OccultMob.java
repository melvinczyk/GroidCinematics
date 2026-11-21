package com.groid.cinematics.openhand.mob;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.openhand.HandFx;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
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

import java.util.UUID;

/**
 * One of the cult's own bodies (the Occultore, the Seeping, the Weaver: models, animations and textures from the MIT-licensed mod "Occult" by ListedNightmare,
 * see NOTICE-occult.txt; the behaviour here is ours). What every one of them shares:
 * <ul>
 * <li>it is the Open Hand's: tagged {@link #TAG}, never hurts another of its kind, and a player is its only quarry;</li>
 * <li>it <b>rises</b> out of the ground when the cult calls it (spawn animation, untouchable and still);</li>
 * <li>it <b>dies slowly</b>, its death animation playing out in a burst of dark crimson;</li>
 * <li>its workings are <b>shown first</b> (a ring or a line on the ground) and land after: nothing it does is a surprise, and nothing it does can be ignored;</li>
 * <li>its health and damage follow {@code openHand.handHardness}.</li>
 * </ul>
 */
public abstract class OccultMob extends Monster implements GeoEntity, com.groid.cinematics.core.caps.DamageCaps.Scaled {
    /** Persistent tag on everything of the Open Hand's (the Hierophant too). */
    public static final String TAG = "GroidHand";
    /** The Hierophant's type description (it is not an OccultMob: it is the Spiritcaller underneath). */
    private static final String HIEROPHANT = "entity.groidcinematics.hierophant";
    private static final UUID HARD = UUID.fromString("5b3f0b6e-6a1c-4d52-9a55-0c3a11d2e001");
    private static final EntityDataAccessor<Integer> RISING = SynchedEntityData.defineId(OccultMob.class, EntityDataSerializers.INT);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    protected final String ident;
    private final RawAnimation walk, rise, death;
    /** What it does standing (its own idle; a Believer's is its prayer). */
    protected RawAnimation idle;
    private final int riseTicks, deathTicks;
    /** Server: no new working before this tick. */
    protected int busyUntil;
    /** Server: a Weaver's thread holds this one (half of every blow is taken by the thread) until this tick, while that Weaver lives. */
    private UUID boundBy;
    private int boundUntil;

    protected OccultMob(EntityType<? extends Monster> type, Level level, String ident, @Nullable String riseAnim, int riseTicks, @Nullable String deathAnim, int deathTicks) {
        super(type, level);
        this.ident = ident;
        idle = RawAnimation.begin().thenLoop("animation." + ident + ".idle");
        walk = RawAnimation.begin().thenLoop("animation." + ident + ".walk");
        rise = riseAnim == null ? null : RawAnimation.begin().thenPlay("animation." + ident + "." + riseAnim);
        death = deathAnim == null ? null : RawAnimation.begin().thenPlayAndHold("animation." + ident + "." + deathAnim);
        this.riseTicks = riseTicks;
        this.deathTicks = deathTicks;
        xpReward = 30;
    }

    /**
     * Is this one of the Open Hand's (the cult's guards, the Hierophant)? Helvar's systems never claim these: his ledger takes nothing of them, his host's damage
     * caps and heat do not apply, and they are not his kept. Anything of this mod's that is not Helvar's must pass here first ({@code Abilities#helvars}).
     */
    public static boolean isHand(Entity e) {
        return e instanceof OccultMob || e instanceof com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity || e.getPersistentData().getBoolean(TAG) || HIEROPHANT.equals(e.getType().getDescriptionId());
    }

    public static AttributeSupplier.Builder stats(double hp, double armor, double damage, double speed) {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, hp).add(Attributes.ARMOR, armor).add(Attributes.ARMOR_TOUGHNESS, armor / 3)
                .add(Attributes.ATTACK_DAMAGE, damage).add(Attributes.MOVEMENT_SPEED, speed).add(Attributes.FOLLOW_RANGE, 48)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.5);
    }

    /** Health and damage x the hardness setting (a permanent modifier, so it survives a reload and a change takes the next spawn). */
    public static void harden(LivingEntity e) {
        double h = CineConfig.HAND_HARDNESS.get();
        for (var attr : new net.minecraft.world.entity.ai.attributes.Attribute[]{Attributes.MAX_HEALTH, Attributes.ATTACK_DAMAGE}) {
            AttributeInstance a = e.getAttribute(attr);
            if (a == null) continue;
            a.removeModifier(HARD);
            if (Math.abs(h - 1.0) > 0.001) a.addPermanentModifier(new AttributeModifier(HARD, "groid_hand_hardness", h - 1.0, AttributeModifier.Operation.MULTIPLY_BASE));
        }
        e.setHealth(e.getMaxHealth());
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
        targetSelector.addGoal(1, new HurtByTargetGoal(this, OccultMob.class).setAlertOthers());
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, false));
    }

    // ------------------------------------------------------------------ rising

    public void beginRise() {
        if (riseTicks <= 0) return;
        entityData.set(RISING, riseTicks);
        getNavigation().stop();
    }

    public boolean isRising() {
        return entityData.get(RISING) > 0;
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance diff, MobSpawnType how, @Nullable SpawnGroupData data, @Nullable CompoundTag tag) {
        SpawnGroupData out = super.finalizeSpawn(level, diff, how, data, tag);
        getPersistentData().putBoolean(TAG, true);
        harden(this);
        if (how == MobSpawnType.EVENT || how == MobSpawnType.MOB_SUMMONED || how == MobSpawnType.SPAWN_EGG || how == MobSpawnType.COMMAND) beginRise();
        return out;
    }

    @Override
    public void tick() {
        super.tick();
        int r = entityData.get(RISING);
        if (r > 0) {
            if (!level().isClientSide()) entityData.set(RISING, r - 1);
            setDeltaMovement(0, Math.min(0, getDeltaMovement().y), 0);
            if (level().isClientSide() && r > 6) {
                BlockState below = level().getBlockState(blockPosition().below());
                if (!below.isAir()) for (int i = 0; i < 3; i++)
                    level().addParticle(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, below), getRandomX(0.9), getY() + 0.1, getRandomZ(0.9), 0, 0.15, 0);
                level().addParticle(HandFx.CRIMSON, getRandomX(0.6), getY() + 0.2, getRandomZ(0.6), 0, 0.05, 0);
            }
            if (!level().isClientSide() && r == riseTicks) sound(SoundEvents.ROOTED_DIRT_BREAK, 1.4F, 0.5F);
        }
        if (level().isClientSide() && ambientFlames()) {
            if (random.nextInt(5) == 0) level().addParticle(ParticleTypes.FLAME, getRandomX(0.5), getY() + getBbHeight() * (0.2 + random.nextDouble() * 0.6), getRandomZ(0.5), 0, 0.01, 0);
        }
    }

    /** The small flames every cult body sheds (Paimon sheds none: his look is his own). */
    protected boolean ambientFlames() {
        return false;                                                     // no ambient particles on the cult's bodies (their look is their own)
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        LivingEntity t = getTarget();
        if (t != null && t.isAlive() && !isRising() && (tickCount >= busyUntil || winding()) && level() instanceof ServerLevel sl) work(sl, t);
        else if (level() instanceof ServerLevel sl) idleWork(sl);
    }

    /** Server, every tick it has a living target and is not busy: its own workings (one at a time). */
    protected abstract void work(ServerLevel level, LivingEntity target);

    /**
     * A working is between its warning and its blow: {@link #work} is called every tick while this holds, even while the body is held still ({@link #busyUntil}), so the
     * warning is drawn and the blow lands on its tick.
     */
    protected boolean winding() {
        return false;
    }

    /** The cult's workings: damage armour does not stop ({@link LadderBoss#WORKING}, in {@code minecraft:bypasses_armor}; protection still counts). */
    protected DamageSource working() {
        return new DamageSource(level().registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.DAMAGE_TYPE).getHolderOrThrow(LadderBoss.WORKING), this);
    }

    /** Server, every tick with no target: nothing by default. */
    protected void idleWork(ServerLevel level) {}

    /** Nothing moves it and it does nothing until it stands. */
    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || isRising();
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return isRising() && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY) || super.isInvulnerableTo(source);
    }

    // ------------------------------------------------------------------ what it is

    // ------------------------------------------------------------------ what a blow takes

    /** Bound by a Weaver's thread (server): half of every blow is taken by the thread until {@code until}. */
    public void bind(Weaver by, int ticks) {
        boundBy = by.getUUID();
        boundUntil = tickCount + ticks;
    }

    public boolean bound() {
        if (boundBy == null || tickCount >= boundUntil || !(level() instanceof ServerLevel sl)) return false;
        Entity w = sl.getEntity(boundBy);
        return w instanceof Weaver && w.isAlive();
    }

    /** Its caps (when it is capped) shrink with its ward as its blows do: a Weaver's thread halves them. */
    @Override
    public float capScale() {
        return bound() ? 0.5F : 1F;
    }

    /** What this body takes of a blow (1 by default; the thread and the Believers' ward lower it). */
    protected float wardFactor(DamageSource source) {
        return bound() ? 0.5F : 1F;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!level().isClientSide() && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) amount *= wardFactor(source);
        return super.hurt(source, amount);
    }

    @Override
    public boolean isAlliedTo(Entity other) {
        return other instanceof OccultMob || other.getPersistentData().getBoolean(TAG) || super.isAlliedTo(other);
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return effect.getEffect() != MobEffects.WITHER && effect.getEffect() != MobEffects.POISON && super.canBeAffected(effect);
    }

    @Override
    public boolean causeFallDamage(float distance, float mult, DamageSource source) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double dist) {
        return false;
    }

    // ------------------------------------------------------------------ dying slowly

    @Override
    protected void tickDeath() {
        ++deathTime;                                                      // its own death clip plays out; no particles
        if (deathTime >= deathTicks && !level().isClientSide() && !isRemoved()) {
            level().broadcastEntityEvent(this, (byte) 60);
            remove(RemovalReason.KILLED);
        }
    }

    @Override
    protected float getSoundVolume() {
        return 1.1F;
    }

    // ------------------------------------------------------------------ moves

    /** A working's animation on every client. */
    public void act(String move) {
        triggerAnim("act", move);
    }

    /** A working (server): its animation, and the mob is held for {@code ticks}. */
    protected void play(String move, int ticks) {
        act(move);
        busyUntil = tickCount + ticks;
        getNavigation().stop();
    }

    protected abstract String[] moves();

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "body", 4, s -> {
            if (isDeadOrDying() && death != null) return s.setAndContinue(death);
            if (isRising() && rise != null) return s.setAndContinue(rise);
            return s.setAndContinue(s.isMoving() ? walk : idle);
        }));
        var act = new AnimationController<>(this, "act", 3, s -> PlayState.STOP);
        for (String m : moves()) act.triggerableAnim(m, RawAnimation.begin().thenPlay("animation." + ident + "." + m));
        controllers.add(act);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    // ------------------------------------------------------------------ helpers

    protected void sound(SoundEvent s, float vol, float pitch) {
        level().playSound(null, blockPosition(), s, SoundSource.HOSTILE, vol, pitch);
    }

    /** Players (never creative or spectator) within {@code r} of a point. */
    protected java.util.List<Player> playersNear(net.minecraft.world.phys.Vec3 c, double r) {
        return level().getEntitiesOfClass(Player.class, new net.minecraft.world.phys.AABB(c, c).inflate(r, 3, r),
                p -> p.isAlive() && !p.isCreative() && !p.isSpectator() && p.position().subtract(c).multiply(1, 0, 1).length() <= r);
    }

    /** Where its ambient voice comes from. */
    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ZOMBIE_VILLAGER_AMBIENT;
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
    public float getVoicePitch() {
        return 0.55F + random.nextFloat() * 0.15F;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(SoundEvents.WITHER_SKELETON_STEP, 0.5F, 0.7F);
    }
}
