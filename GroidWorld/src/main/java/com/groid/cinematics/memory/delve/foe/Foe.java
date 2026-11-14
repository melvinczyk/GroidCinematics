package com.groid.cinematics.memory.delve.foe;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * A Delve mob of our own (docs/delve/DWEMER.md, docs/proposals/DUNGEON_ROSTER_EXPANSION.md): a GeckoLib mob that fights in named moves. Each move is an animation of its model, a length,
 * a cooldown, the range it is used at, a weight, a condition, and the work it does tick by tick; the server picks one (weighted, among those whose
 * range, cooldown and condition allow) and the clients play its animation, restarted each time it is picked. A move can name the move it leads into.
 *
 * <p>Attacks are meant to be dynamic: a wind-up keeps turning towards its target until it commits ({@link #track}), shots lead a moving target
 * ({@link #lead}), sweeps turn at a limited rate so a running player can outpace them ({@link #turnTowards}).
 */
public abstract class Foe extends Monster implements GeoEntity {
    private static final EntityDataAccessor<String> ACTION = SynchedEntityData.defineId(Foe.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> SERIAL = SynchedEntityData.defineId(Foe.class, EntityDataSerializers.INT);

    /** The work a move does on each of its ticks (t counts from 0), with the target it was started on (may be gone). */
    @FunctionalInterface
    protected interface Work {
        void run(LivingEntity target, int t);
    }

    protected record Move(String name, String anim, int length, int cooldown, double min, double max, int weight, boolean roots,
                          Predicate<LivingEntity> when, Work work, String next) {}

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final Map<String, Move> moves = new LinkedHashMap<>();
    private final Map<String, Integer> readyAt = new HashMap<>();
    private Move current;
    private LivingEntity moveTarget;
    private int t;
    private int lastSerial = -1;
    protected int think;

    protected Foe(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        xpReward = 25;
    }

    // ---------------------------------------------------------------- moves ----------------------------------------------------------------

    protected Move move(String name, String anim, int length, int cooldown, double min, double max, int weight, boolean roots,
                        Predicate<LivingEntity> when, Work work) {
        return move(name, anim, length, cooldown, min, max, weight, roots, when, work, null);
    }

    protected Move move(String name, String anim, int length, int cooldown, double min, double max, int weight, boolean roots,
                        Predicate<LivingEntity> when, Work work, String next) {
        Move m = new Move(name, anim, length, cooldown, min, max, weight, roots, when, work, next);
        moves.put(name, m);
        return m;
    }

    public boolean busy() {
        return current != null;
    }

    public String doing() {
        return current == null ? "" : current.name();
    }

    protected int moveTick() {
        return t;
    }

    /** Starts a move now (whatever is running stops), whether or not its cooldown is over. */
    protected void start(String name, LivingEntity target) {
        Move m = moves.get(name);
        if (m == null) return;
        if (Boolean.getBoolean("groidcine.fightlog")) com.groid.cinematics.GroidCinematics.LOG.info("[kinfight] {} starts {} (hp {})", net.minecraft.world.entity.EntityType.getKey(getType()).getPath(), name, Math.round(getHealth()));
        current = m;
        moveTarget = target;
        t = 0;
        readyAt.put(name, tickCount + m.length() + m.cooldown());
        entityData.set(ACTION, clip(m.anim()));
        entityData.set(SERIAL, entityData.get(SERIAL) + 1);
        if (m.roots()) getNavigation().stop();
    }

    /** The clip a move plays now (a mob in another form can swap one: the headless Skull Herald's flinch). */
    protected String clip(String anim) {
        return anim;
    }

    protected void stopMove() {
        current = null;
        moveTarget = null;
        entityData.set(ACTION, "");
    }

    protected boolean ready(String name) {
        return tickCount >= readyAt.getOrDefault(name, 0);
    }

    /** Delays a move (used to keep a move from opening a fight, or after a reaction). */
    protected void cool(String name, int ticks) {
        readyAt.put(name, Math.max(readyAt.getOrDefault(name, 0), tickCount + ticks));
    }

    /** A move for this target now, weighted, among those whose range, cooldown and condition allow; null when none. */
    protected Move pick(LivingEntity target) {
        double d = distanceTo(target);
        List<Move> ok = new ArrayList<>();
        int sum = 0;
        for (Move m : moves.values()) {
            if (m.weight() <= 0 || d < m.min() || d > m.max() || !ready(m.name()) || !m.when().test(target)) continue;
            ok.add(m);
            sum += m.weight();
        }
        if (ok.isEmpty()) return null;
        int r = random.nextInt(sum);
        for (Move m : ok) if ((r -= m.weight()) < 0) return m;
        return ok.get(0);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide || current == null) return;
        if (isDeadOrDying()) return;
        Move m = current;
        if (m.roots()) {
            getNavigation().stop();
            setXxa(0);
            setZza(0);
        }
        m.work().run(moveTarget, t);
        t++;
        if (current == m && t >= m.length()) {
            String next = m.next();
            LivingEntity tg = moveTarget;
            stopMove();
            if (next != null && tg != null && tg.isAlive()) start(next, tg);
        }
    }

    // ---------------------------------------------------------------- the brain ----------------------------------------------------------------

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new FloatGoal(this));
        goalSelector.addGoal(2, new Brain());
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12));
        targetSelector.addGoal(1, new HurtByTargetGoal(this, kin()).setAlertOthers(kin()));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    /** How it moves when it is not in a move: closes in, or holds the range it fights at. */
    protected void approach(LivingEntity target, double dist) {
        if (dist > preferredRange()) getNavigation().moveTo(target, 1.0);
        else getNavigation().stop();
    }

    /** The distance it likes to fight at (melee constructs: close). */
    protected double preferredRange() {
        return 2.5;
    }

    /** Called every tick it has a target and no move: a reaction (block, retreat) can start a move here and return true. */
    protected boolean react(LivingEntity target, double dist) {
        return false;
    }

    private final class Brain extends Goal {
        Brain() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity tg = getTarget();
            return tg != null && tg.isAlive();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity tg = getTarget();
            if (tg == null || busy()) return;
            double d = distanceTo(tg);
            getLookControl().setLookAt(tg, 30, 30);
            if (react(tg, d)) return;
            if (--think <= 0) {
                Move m = pick(tg);
                think = 4 + random.nextInt(8);
                if (m != null) {
                    Foe.this.start(m.name(), tg);
                    return;
                }
            }
            approach(tg, d);
        }
    }

    // ---------------------------------------------------------------- helpers for attacks ----------------------------------------------------------------

    /** Turns the body to face the target (used while a wind-up has not committed). */
    protected void track(LivingEntity target) {
        if (target == null) return;
        getLookControl().setLookAt(target, 60, 60);
        float yaw = (float) (Mth.atan2(target.getZ() - getZ(), target.getX() - getX()) * Mth.RAD_TO_DEG) - 90;
        setYRot(yaw);
        yBodyRot = yaw;
        yHeadRot = yaw;
    }

    /** Turns towards a point at no more than maxDeg a tick: a sweep a running target can outpace. */
    protected void turnTowards(Vec3 p, float maxDeg) {
        float want = (float) (Mth.atan2(p.z - getZ(), p.x - getX()) * Mth.RAD_TO_DEG) - 90;
        float yaw = Mth.approachDegrees(getYRot(), want, maxDeg);
        setYRot(yaw);
        yBodyRot = yaw;
        yHeadRot = yaw;
    }

    /** Where the target will be after the given ticks if it keeps moving as it is (its eyes' height halved: a centre-mass aim). */
    protected Vec3 lead(LivingEntity target, double ticks) {
        Vec3 v = target.getDeltaMovement();
        return new Vec3(target.getX() + v.x * ticks, target.getY() + target.getBbHeight() * 0.5, target.getZ() + v.z * ticks);
    }

    protected Vec3 facing() {
        float yaw = getYRot() * Mth.DEG_TO_RAD;
        return new Vec3(-Mth.sin(yaw), 0, Mth.cos(yaw));
    }

    /** Everything hostile to it in a box round a point. */
    protected List<LivingEntity> foes(Vec3 at, double r) {
        return level().getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(r),
                e -> e != this && e.isAlive() && !friend(e) && !isAlliedTo(e) && e.distanceToSqr(at) <= r * r + 1);
    }

    /** Hits what is within range in front of it, inside a cone of the given half-angle. Returns how many it hit. */
    protected int hitArc(double range, double halfAngle, float damage, double knock) {
        Vec3 f = facing();
        int n = 0;
        for (LivingEntity e : foes(position(), range + 1)) {
            Vec3 to = e.position().subtract(position()).multiply(1, 0, 1);
            if (to.length() > range + e.getBbWidth() / 2) continue;
            if (to.lengthSqr() > 0.01 && Math.toDegrees(Math.acos(Mth.clamp(to.normalize().dot(f), -1, 1))) > halfAngle) continue;
            if (strike(e, damage, knock)) n++;
        }
        return n;
    }

    /** Hits everything within radius of a point (its knockback is away from that point). */
    protected int hitAround(Vec3 at, double radius, float damage, double knock) {
        int n = 0;
        for (LivingEntity e : foes(at, radius)) {
            if (e.hurt(damageSources().mobAttack(this), damage)) {
                Vec3 away = e.position().subtract(at).multiply(1, 0, 1);
                if (away.lengthSqr() > 1e-4) away = away.normalize().scale(knock);
                e.push(away.x, Math.min(0.5, knock * 0.4), away.z);
                e.hurtMarked = true;
                n++;
            }
        }
        return n;
    }

    protected boolean strike(LivingEntity e, float damage, double knock) {
        if (!e.hurt(damageSources().mobAttack(this), damage)) return false;
        Vec3 f = facing().scale(knock);
        e.push(f.x, Math.min(0.45, knock * 0.35), f.z);
        e.hurtMarked = true;
        return true;
    }

    protected void dashTowards(Vec3 dir, double speed) {
        Vec3 d = dir.multiply(1, 0, 1);
        if (d.lengthSqr() < 1e-4) return;
        d = d.normalize().scale(speed);
        setDeltaMovement(d.x, getDeltaMovement().y, d.z);
        hasImpulse = true;
    }

    protected void particles(ParticleOptions p, Vec3 at, int count, double spread, double speed) {
        if (level() instanceof ServerLevel s) s.sendParticles(p, at.x, at.y, at.z, count, spread, spread, spread, speed);
    }

    /** A line of particles from a to b (telegraphs, beams). */
    protected void line(ParticleOptions p, Vec3 a, Vec3 b, double step) {
        if (!(level() instanceof ServerLevel s)) return;
        Vec3 d = b.subtract(a);
        int n = (int) Math.max(1, d.length() / step);
        for (int i = 0; i <= n; i++) {
            Vec3 q = a.add(d.scale(i / (double) n));
            s.sendParticles(p, q.x, q.y, q.z, 1, 0, 0, 0, 0);
        }
    }

    protected void sound(SoundEvent s, float volume, float pitch) {
        if (s != null) playSound(s, volume, pitch);
    }

    // ---------------------------------------------------------------- dying ----------------------------------------------------------------

    @Override
    public void die(DamageSource src) {
        super.die(src);
        current = null;
        entityData.set(ACTION, deathAnim());
        entityData.set(SERIAL, entityData.get(SERIAL) + 1);
    }

    /** Long enough for its death animation; then it is gone ({@link #vanish}). */
    @Override
    protected void tickDeath() {
        if (++deathTime >= deathTicks() && !level().isClientSide && !isRemoved()) {
            vanish();
            remove(RemovalReason.KILLED);
        }
    }

    /** What is left as it goes (a construct: a puff of steam). */
    protected void vanish() {
        particles(net.minecraft.core.particles.ParticleTypes.CLOUD, position().add(0, getBbHeight() / 2, 0), 20, getBbWidth() / 2, 0.05);
    }

    protected int deathTicks() {
        return 40;
    }

    protected String deathAnim() {
        return "death";
    }

    // ---------------------------------------------------------------- data and animation ----------------------------------------------------------------

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(ACTION, "");
        entityData.define(SERIAL, 0);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return false;
    }

    /** The move playing now ("" between moves): the client's view, for procedural touches in the renderer. */
    public String action() {
        return entityData.get(ACTION);
    }

    protected abstract RawAnimation locomotion(boolean moving);

    private final Map<String, RawAnimation> raws = new HashMap<>();

    protected RawAnimation raw(String anim) {
        return raws.computeIfAbsent(anim, a -> RawAnimation.begin().thenPlay(a));
    }

    private PlayState animate(AnimationState<Foe> state) {
        String a = entityData.get(ACTION);
        int s = entityData.get(SERIAL);
        if (!a.isEmpty()) {
            if (s != lastSerial) {
                lastSerial = s;
                state.getController().forceAnimationReset();
            }
            return state.setAndContinue(raw(a));
        }
        lastSerial = s;
        return state.setAndContinue(locomotion(state.isMoving()));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar c) {
        c.add(new AnimationController<>(this, "main", 3, this::animate));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    /** Its own kind: they never hurt each other and alert each other when one is hit. */
    protected abstract Class<? extends Foe> kin();

    /** Who its blows spare (its kin; a family can widen it, the Barrow's dead spare all the undead). */
    protected boolean friend(Entity e) {
        return kin().isInstance(e);
    }

    protected static boolean always(Entity e) {
        return true;
    }
}
