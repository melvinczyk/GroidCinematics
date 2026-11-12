package com.groid.cinematics.added.antarchy.brain;

import com.groid.cinematics.added.antarchy.AntarchyObjects;
import com.groid.cinematics.added.antarchy.network.AntarchyNetwork;
import com.groid.cinematics.added.antarchy.network.HerculesBeetleImpactShakePayload;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: the combat brain of the Antarchy bosses (docs/ANTARCHY_BEASTS.md), the KOTM beasts' brain ({@code KotmBeast}) as a part a ported mob holds
 * instead of a class it extends: the originals keep their own state machines and moves, and this picks extra moves of ours between them. Those are
 * built from modelled pieces ({@link AntPropEntity}: Antarchy's own art) and Antarchy's own attack entities, never the KOTM kit. The host calls {@link #tick} every server tick while it lives and tells it when its own machine is idle.
 */
public final class AntBrain {
    /** What a host gives the brain. */
    public interface Host {
        AntBrain brain();

        /** Plays one of the host's own animations for {@code ticks} (its synced state, a triggerable): the pose of a brain move. */
        void brainPlay(String anim, int ticks);

        /** Falling under half health, once: its own roar or phase change may already do the showing. */
        default void brainEnrage() {}
    }

    /** As {@code KotmBeast.Attack}: used between {@code min} and {@code max} blocks (edge to edge), by {@code weight}, every {@code cooldown} ticks, holding {@code busy}. */
    public record Attack(String name, double min, double max, int weight, int cooldown, int busy, boolean ranged, boolean enraged, Consumer<LivingEntity> run,
                         Predicate<LivingEntity> when, String then) {
        public static Attack melee(String name, double max, int weight, int cooldown, int busy, Consumer<LivingEntity> run) {
            return new Attack(name, 0, max, weight, cooldown, busy, false, false, run, null, null);
        }

        public static Attack ranged(String name, double min, double max, int weight, int cooldown, int busy, Consumer<LivingEntity> run) {
            return new Attack(name, min, max, weight, cooldown, busy, true, false, run, null, null);
        }

        public Attack rage() {
            return new Attack(name, min, max, weight, cooldown, busy, ranged, true, run, when, then);
        }

        public Attack when(Predicate<LivingEntity> p) {
            return new Attack(name, min, max, weight, cooldown, busy, ranged, enraged, run, p, then);
        }

        /** A combo: that attack follows at once when this one ends. */
        public Attack then(String next) {
            return new Attack(name, min, max, weight, cooldown, busy, ranged, enraged, run, when, next);
        }
    }

    private record Later(int at, Runnable work) {}

    /** Dev (autoshot): no boss picks a brain move of its own, so a forced one is filmed alone. */
    public static volatile boolean off;

    public final Mob mob;
    private final Host host;
    private final List<Attack> attacks = new ArrayList<>();
    private final Map<String, Attack> byName = new LinkedHashMap<>();
    private final Map<String, Integer> readyAt = new HashMap<>();
    private final List<Later> later = new ArrayList<>();
    private int age, nextAt = 40, actingUntil, gap = 14;
    private boolean enraged;
    private String lastPick, chained;

    public AntBrain(Mob mob, Host host) {
        this.mob = mob;
        this.host = host;
    }

    public AntBrain add(Attack a) {
        attacks.add(a);
        byName.put(a.name(), a);
        return this;
    }

    /** Ticks of breath between two brain moves (shorter once enraged). */
    public AntBrain gap(int ticks) {
        this.gap = ticks;
        return this;
    }

    public Set<String> moveNames() {
        return byName.keySet();
    }

    /** {@code /groid antarchy move}: runs a move now on the host's target. */
    public boolean runMove(String name) {
        Attack a = byName.get(name);
        LivingEntity t = mob.getTarget();
        if (a == null || t == null) return false;
        fire(a, t);
        return true;
    }

    public boolean enraged() {
        return enraged;
    }

    /** True while a brain move runs: the host holds its own attacks. */
    public boolean acting() {
        return age < actingUntil;
    }

    public int age() {
        return age;
    }

    /** The host's attack damage times {@code mult}, up a fifth once enraged. */
    public float dmg(double mult) {
        return (float) (mob.getAttributeValue(Attributes.ATTACK_DAMAGE) * mult * (enraged ? 1.2 : 1.0));
    }

    public void after(int ticks, Runnable work) {
        later.add(new Later(age + ticks, work));
    }

    public double reach(LivingEntity t) {
        return Math.max(0, Math.sqrt(mob.distanceToSqr(t.getX(), mob.getY(), t.getZ())) - mob.getBbWidth() * 0.5 - t.getBbWidth() * 0.5);
    }

    /**
     * One server tick. {@code free}: the host's own machine is idle (no attack of its own running, no roar, no phase change), so a brain move may start.
     * Delayed work runs either way.
     */
    public void tick(LivingEntity t, boolean free) {
        age++;
        if (!mob.isAlive()) {
            later.clear();
            return;
        }
        for (Later l : new ArrayList<>(later))
            if (l.at <= age) {
                later.remove(l);
                l.work.run();
            }
        if (off) return;
        if (!enraged && mob.getHealth() < mob.getMaxHealth() * 0.5F) {
            enraged = true;
            host.brainEnrage();
            nextAt = Math.max(nextAt, age + 30);
        }
        if (t == null || !t.isAlive() || !free || acting()) return;
        if (chained != null) {
            Attack c = byName.get(chained);
            chained = null;
            if (c != null && reach(t) <= c.max() * 1.4) {
                fire(c, t);
                return;
            }
        }
        if (age < nextAt) return;
        double d = reach(t);
        boolean stuck = t.getY() - mob.getY() > 6 || !mob.getSensing().hasLineOfSight(t) || d > 24;
        List<Attack> ok = new ArrayList<>();
        for (Attack a : attacks) {
            if (a.enraged() && !enraged) continue;
            if (d < a.min() || d > a.max()) continue;
            if (readyAt.getOrDefault(a.name(), 0) > age) continue;
            if (a.when() != null && !a.when().test(t)) continue;
            ok.add(a);
        }
        if (ok.size() > 1) ok.removeIf(a -> a.name().equals(lastPick));   // never the same move twice running while another is ready
        if (ok.isEmpty()) return;
        int total = 0;
        for (Attack a : ok) total += a.weight() * (stuck && a.ranged() ? 4 : 1);
        int roll = mob.getRandom().nextInt(total);
        Attack pick = ok.get(0);
        for (Attack a : ok) {
            roll -= a.weight() * (stuck && a.ranged() ? 4 : 1);
            if (roll < 0) {
                pick = a;
                break;
            }
        }
        fire(pick, t);
    }

    private void fire(Attack pick, LivingEntity t) {
        lastPick = pick.name();
        chained = pick.then();
        pick.run().accept(t);
        readyAt.put(pick.name(), age + (int) (pick.cooldown() * (enraged ? 0.7F : 1F)));
        actingUntil = Math.max(actingUntil, age + pick.busy());
        nextAt = age + pick.busy() + (chained != null ? 2 : (int) (gap * (enraged ? 0.5F : 1F)));
    }

    // ---- pieces the moves are built from ------------------------------------------------------------------------------------------------

    public ServerLevel level() {
        return (ServerLevel) mob.level();
    }

    public void play(String anim, int ticks) {
        host.brainPlay(anim, ticks);
    }

    public void sound(SoundEvent s, float volume, float pitch) {
        mob.level().playSound(null, mob.getX(), mob.getY(), mob.getZ(), s, SoundSource.HOSTILE, volume, pitch);
    }

    public void soundAt(Vec3 at, SoundEvent s, float volume, float pitch) {
        mob.level().playSound(null, at.x, at.y, at.z, s, SoundSource.HOSTILE, volume, pitch);
    }

    /** A modelled piece at {@code at}: {@code geo/antarchy/prop/<model>}, {@code scale} times its size, gone after {@code life} ticks. */
    public AntPropEntity prop(String model, Vec3 at, float scale, int life) {
        AntPropEntity p = new AntPropEntity(AntarchyObjects.PROP.get(), mob.level());
        p.setPos(at.x, at.y, at.z);
        p.set(mob, model, scale, life);
        mob.level().addFreshEntity(p);
        return p;
    }

    /** A point {@code fwd} ahead of the body, {@code up} above its feet, {@code side} to its right. */
    public Vec3 ahead(double fwd, double up, double side) {
        float r = mob.yBodyRot * Mth.DEG_TO_RAD;
        double sx = -Mth.sin(r), sz = Mth.cos(r);
        return mob.position().add(sx * fwd - sz * side, up, sz * fwd + sx * side);
    }

    /** The yaw (Minecraft's: 0 south) that looks from {@code from} to {@code to}. */
    public static float yaw(Vec3 from, Vec3 to) {
        return (float) (Mth.atan2(to.z - from.z, to.x - from.x) * Mth.RAD_TO_DEG) - 90F;
    }

    /** The unit vector along the ground for a yaw. */
    public static Vec3 dir(float yaw) {
        float r = yaw * Mth.DEG_TO_RAD;
        return new Vec3(-Mth.sin(r), 0, Mth.cos(r));
    }

    public void face(LivingEntity t) {
        float yaw = yaw(mob.position(), t.position());
        mob.setYRot(yaw);
        mob.yBodyRot = yaw;
        mob.yHeadRot = yaw;
    }

    /** The top of the ground under (or just over) {@code at}; {@code at} itself over open water or a pit. */
    public Vec3 ground(Vec3 at) {
        Level l = mob.level();
        BlockPos p = BlockPos.containing(at.x, at.y + 3, at.z);
        for (int i = 0; i < 12; i++, p = p.below()) {
            BlockState s = l.getBlockState(p);
            if (!s.getCollisionShape(l, p).isEmpty()) return new Vec3(at.x, p.getY() + s.getCollisionShape(l, p).max(net.minecraft.core.Direction.Axis.Y), at.z);
            if (!s.getFluidState().isEmpty() && l.getBlockState(p.above()).isAir()) return new Vec3(at.x, p.getY() + 0.9, at.z);   // the water's face
        }
        return at;
    }

    /** Where the target will be in {@code ticks} if it keeps going, on the ground. */
    public Vec3 lead(LivingEntity t, int ticks) {
        return ground(t.position().add(t.getDeltaMovement().multiply(ticks, 0, ticks)));
    }

    /** Who a piece can strike within {@code r} of {@code c}: the living, not this boss or anything of Antarchy's, no creative or spectating players. */
    public List<LivingEntity> foes(Vec3 c, double r) {
        return mob.level().getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(r), e -> foe(e) && e.distanceToSqr(c) <= (r + e.getBbWidth() * 0.5) * (r + e.getBbWidth() * 0.5));
    }

    /** Who lies along the lane from {@code from}, {@code len} long and {@code half} to each side (within 3 blocks of its height). */
    public List<LivingEntity> foesAlong(Vec3 from, Vec3 dir, double len, double half) {
        Vec3 d = new Vec3(dir.x, 0, dir.z).normalize(), mid = from.add(d.scale(len * 0.5));
        return mob.level().getEntitiesOfClass(LivingEntity.class, new AABB(mid, mid).inflate(len * 0.5 + half + 1, 3, len * 0.5 + half + 1), e -> {
            if (!foe(e)) return false;
            double rx = e.getX() - from.x, rz = e.getZ() - from.z, along = rx * d.x + rz * d.z, off = Math.abs(rx * d.z - rz * d.x);
            return along >= -half && along <= len && off <= half + e.getBbWidth() * 0.5 && Math.abs(e.getY() - from.y) <= 3;
        });
    }

    public boolean foe(LivingEntity e) {
        if (e == mob || !e.isAlive() || e.isSpectator()) return false;
        if (e instanceof Player p && p.isCreative()) return false;
        return !e.getClass().getName().startsWith("com.groid.cinematics.added.antarchy.");
    }

    /** A blow of {@code mult} times its attack; true if it landed. */
    public boolean hurt(LivingEntity v, double mult) {
        return foe(v) && v.hurt(mob.damageSources().mobAttack(mob), dmg(mult));
    }

    /** Every foe within {@code r} of {@code c} struck and thrown outward. */
    public void burst(Vec3 c, double r, double mult, double out, double up) {
        for (LivingEntity v : foes(c, r)) if (hurt(v, mult)) fling(v, c, out, up);
    }

    /** Throws {@code v} away from {@code from} ({@code out} below zero: toward it). */
    public void fling(LivingEntity v, Vec3 from, double out, double up) {
        Vec3 d = new Vec3(v.getX() - from.x, 0, v.getZ() - from.z);
        d = d.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : d.normalize();
        double kb = 1.0 - Mth.clamp(v.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE), 0, 1) * 0.5;
        v.setDeltaMovement(d.x * out * kb, up * kb, d.z * out * kb);
        v.hurtMarked = true;
        v.hasImpulse = true;
    }

    /** Adds a pull or a push to what {@code v} is already doing. */
    public void nudge(LivingEntity v, Vec3 by) {
        v.setDeltaMovement(v.getDeltaMovement().add(by));
        v.hurtMarked = true;
    }

    /** The camera of every player within {@code r} shakes for {@code ticks}. */
    public void shake(Vec3 at, double r, int ticks) {
        for (ServerPlayer p : level().players()) if (p.distanceToSqr(at) <= r * r) AntarchyNetwork.sendToPlayer(p, new HerculesBeetleImpactShakePayload(ticks));
    }

    public void particles(ParticleOptions p, Vec3 at, int n, double spread, double speed) {
        level().sendParticles(p, at.x, at.y, at.z, n, spread, spread * 0.5, spread, speed);
    }

    /** The ground at {@code at} cracks and throws up its own dust: something is coming up here. */
    public void dust(Vec3 at, double r, int n) {
        BlockState s = mob.level().getBlockState(BlockPos.containing(at.x, at.y - 0.5, at.z));
        if (s.isAir() || !s.getFluidState().isEmpty()) {
            particles(s.isAir() ? ParticleTypes.POOF : ParticleTypes.SPLASH, at.add(0, 0.2, 0), n, r * 0.6, 0.05);
            return;
        }
        particles(new BlockParticleOption(ParticleTypes.BLOCK, s), at.add(0, 0.15, 0), n, r * 0.6, 0.12);
    }

    /** A bolt of real lightning at {@code at} that harms nothing by itself (the move deals the blow). */
    public void lightning(Vec3 at) {
        LightningBolt b = EntityType.LIGHTNING_BOLT.create(mob.level());
        if (b == null) return;
        b.moveTo(at);
        b.setVisualOnly(true);
        mob.level().addFreshEntity(b);
    }

    public boolean griefing() {
        return mob.level().getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING);
    }
}
