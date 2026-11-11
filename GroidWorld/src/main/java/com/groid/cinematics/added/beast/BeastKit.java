package com.groid.cinematics.added.beast;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;

/**
 * GROID: the extra moves of the ported beasts (M3H, Unnamed Monster): each beast has 2-3 moves of its own on top of the originals' ({@link BeastKits}),
 * chosen by what that beast lacked (a ranged move, a closer, area denial, a mobility move...). One engine, nine kinds of move:
 * <ul>
 * <li>{@link Kind#DASH}: a committed run along a line, hitting what its body plows through (once each); {@link Kind#LEAP}: a jump onto the target
 * with a burst where it lands; {@link Kind#SHOCK}: a ring that spreads over the ground from its front or its feet; {@link Kind#SPIN}: the body
 * turns and its tail (the tail zone's own position) sweeps a circle; {@link Kind#VOLLEY}: shots from the mouth or tail tip, swept across an
 * arc; {@link Kind#BREATH}: a sustained cone from the mouth ({@link BeastBreath}); {@link Kind#ERUPT}: bursts walking up a line toward the target;
 * {@link Kind#RAIN}: delayed strikes round the target; {@link Kind#COMBO}: quick close hits with a lunge between.</li>
 * <li>Every move plays an existing clip of the beast (the impact is the clip's own peak: {@code hit} is its fraction), is telegraphed before the
 * impact (particles at the part that will strike, ground markers for the delayed ones), and deals damage through {@link BeastDamage}: the beast's
 * attack attribute times the move's share. Nothing in here is a damage number. Each victim is hit once per sweep, per burst, per shot.</li>
 * <li>The beast is held through the clip the way the originals' moves hold it (slowness 10: {@link BeastEngageGoal#busy}), so the old clocks wait.</li>
 * </ul>
 */
public final class BeastKit {
    private BeastKit() {}

    public enum Kind { DASH, LEAP, SHOCK, SPIN, VOLLEY, BREATH, ERUPT, RAIN, COMBO }

    /** TARGET (a SHOCK only): the slam lands on the player's spot, marked on the ground and locked a few ticks before the blow, not round the beast. */
    public enum Origin { MOUTH, TAIL, BODY, TARGET }

    /** One move. Params by kind: see {@link BeastKits}. */
    public static final class Def {
        final String id, clip;
        final Kind kind;
        double min, max;
        final double hit;
        final int cooldown;
        BeastDamage.Move m = BeastDamage.Move.CLAW;
        double a, b;
        int n = 1;
        Origin origin = Origin.MOUTH;
        ParticleOptions fx = ParticleTypes.CRIT;
        Consumer<LivingEntity> effect = v -> {};
        boolean flag, ranged;
        int weight = 10;

        Def(String id, Kind kind, String clip, double min, double max, int cooldown, double hit) {
            this.id = id; this.kind = kind; this.clip = clip; this.min = min; this.max = max; this.cooldown = cooldown; this.hit = hit;
            this.ranged = kind == Kind.VOLLEY || kind == Kind.BREATH || kind == Kind.RAIN || kind == Kind.ERUPT;
        }

        /** Everything that is a length grows with the beast (a dash also runs a third faster: bigger strides). */
        void scale(float k) {
            min *= k;
            max *= k;
            switch (kind) {
                case DASH -> { a *= 1.3; b *= k; }
                case LEAP, COMBO -> b *= k;
                case SHOCK, SPIN -> a *= k;
                case BREATH, ERUPT, RAIN -> { a *= k; b *= k; }
                case VOLLEY -> {}
            }
        }

        public Def dmg(BeastDamage.Move v) { this.m = v; return this; }
        public Def a(double v) { this.a = v; return this; }
        public Def b(double v) { this.b = v; return this; }
        public Def n(int v) { this.n = v; return this; }
        public Def from(Origin o) { this.origin = o; return this; }
        public Def fx(ParticleOptions p) { this.fx = p; return this; }
        public Def hits(Consumer<LivingEntity> e) { this.effect = e; return this; }
        public Def flag() { this.flag = true; return this; }
        public Def weight(int w) { this.weight = w; return this; }
    }

    /** Logs each move and hit (dev: -Dgroid.beastkit.log=true). */
    private static final boolean LOG = Boolean.getBoolean("groid.beastkit.log") || System.getProperty("groidcine.autoshot") != null;

    private static final Map<Class<?>, List<Def>> KITS = new IdentityHashMap<>();

    static void kit(Class<?> c, Def... defs) {
        for (Def d : defs) d.scale(BeastScale.K);
        KITS.put(c, List.of(defs));
    }

    public static Def move(String id, Kind kind, String clip, double min, double max, int cooldownTicks, double hit) {
        return new Def(id, kind, clip, min, max, cooldownTicks, hit);
    }

    public static List<Def> kitOf(Entity e) {
        return e == null ? null : KITS.get(e.getClass());
    }

    // ---------------------------------------------------------------------------------------------------------------- state

    private static final class Run {
        Def d;
        int t, total, hitTick, left;
        Vec3 dir = Vec3.ZERO, spot = Vec3.ZERO, start = Vec3.ZERO, lock = Vec3.ZERO;
        final Set<UUID> hit = new HashSet<>();
        boolean launched, landed;
        float yaw0;
    }

    private static final class State {
        Run run;
        int gcd = 60;
        Def last;
        final Map<Def, Integer> ready = new IdentityHashMap<>();
    }

    private static final Map<Entity, State> STATES = new WeakHashMap<>();
    private static final Map<Class<?>, Method> SET_ANIM = new java.util.concurrent.ConcurrentHashMap<>();

    private static void play(Entity e, String clip) {
        try {
            Method m = SET_ANIM.computeIfAbsent(e.getClass(), c -> {
                try {
                    return c.getMethod("setAnimation", String.class);
                } catch (NoSuchMethodException ex) {
                    return null;
                }
            });
            if (m != null) m.invoke(e, clip);
        } catch (ReflectiveOperationException ignored) {
            // no animation: the move still happens
        }
    }

    // ---------------------------------------------------------------------------------------------------------------- selection

    /** Server tick, each beast with a kit and a target. */
    public static void tick(LivingEvent.LivingTickEvent event) {
        LivingEntity e = event.getEntity();
        if (e.level().isClientSide() || !(e.level() instanceof ServerLevel level) || !e.isAlive()) return;
        List<Def> kit = kitOf(e);
        if (kit == null || !(e instanceof Mob mob)) return;
        State s = STATES.computeIfAbsent(e, k -> new State());
        if (s.run != null) {
            run(level, mob, s);
            return;
        }
        LivingEntity t = mob.getTarget();
        if (t == null || !t.isAlive()) return;
        if (s.gcd > 0) {
            s.gcd -= BeastParts.enraged(e) && e.tickCount % 2 == 0 ? 2 : 1;
            return;
        }
        if (BeastEngageGoal.busy(e) || BeastParts.pivoting(e) || e.tickCount % 4 != 0) return;   // a move of the originals is playing: wait for it
        Vec3 off = t.position().subtract(e.position());
        double d = Math.sqrt(off.x * off.x + off.z * off.z);
        boolean sight = mob.getSensing().hasLineOfSight(t);
        List<Def> ok = new ArrayList<>();
        int sum = 0;
        for (Def def : kit) {
            if (d < def.min || d > def.max || Math.abs(off.y) > 6 || (def.ranged && !sight) || def == s.last && kit.size() > 1) continue;
            if (s.ready.getOrDefault(def, 0) > e.tickCount) continue;
            ok.add(def);
            sum += def.weight;
        }
        if (ok.isEmpty() || e.getRandom().nextInt(100) >= 55) return;
        int roll = e.getRandom().nextInt(sum);
        for (Def def : ok) {
            roll -= def.weight;
            if (roll < 0) {
                begin(mob, s, def);
                return;
            }
        }
    }

    private static void begin(Mob mob, State s, Def def) {
        Run r = new Run();
        r.d = def;
        float secs = BeastParts.clipSeconds(mob, def.clip);
        r.total = Mth.clamp(Math.round((secs > 0 ? secs : 3F) * 20F / (float) com.groid.cinematics.added.m3h.M3hCombat.TEMPO) + 2, 16, 90);
        r.hitTick = Math.max(4, Math.round(r.total * (float) def.hit));
        r.yaw0 = mob.getYRot();
        s.run = r;
        s.last = def;
        s.ready.put(def, mob.tickCount + def.cooldown);
        play(mob, def.clip);
        if (LOG) org.apache.logging.log4j.LogManager.getLogger("beastkit").info("[beastkit] {} {} total={} hit={} target={}", mob.getType().builtInRegistryHolder().key().location().getPath(), def.id, r.total, r.hitTick, mob.getTarget() == null ? "-" : String.format("%.1f", Math.sqrt(mob.distanceToSqr(mob.getTarget()))));
        mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, r.total + 6, 10, false, false));   // held like the originals' moves
        mob.getNavigation().stop();
    }

    private static void run(ServerLevel level, Mob mob, State s) {
        Run r = s.run;
        Def d = r.d;
        LivingEntity t = mob.getTarget();
        r.t++;
        if (r.t < r.hitTick) {
            if (t != null && t.isAlive()) face(mob, t, d.kind == Kind.DASH || d.kind == Kind.LEAP ? 14F : 9F);
            telegraph(level, mob, r);
        } else if (r.t == r.hitTick) {
            if (t != null) {
                Vec3 to = t.position().subtract(mob.position());
                r.dir = new Vec3(to.x, 0, to.z).normalize();
                r.spot = t.position().add(t.getDeltaMovement().scale(18));   // (a target slam resets it to its marked spot below)
            } else {
                r.dir = BeastBody.forward(mob);
                r.spot = mob.position().add(r.dir.scale(8));
            }
            if (d.kind == Kind.SHOCK && d.origin == Origin.TARGET) r.spot = r.lock;   // the slam lands where it was marked
            r.start = mob.position();
            r.left = d.n;
            impact(level, mob, r);
        } else {
            sustain(level, mob, r);
        }
        boolean airborne = d.kind == Kind.LEAP && r.launched && !r.landed && r.t < r.total + 40;
        if (r.t >= r.total && !airborne) {
            s.run = null;
            s.gcd = 40 + mob.getRandom().nextInt(50);
        }
    }

    private static void face(Mob mob, LivingEntity t, float rate) {
        double dx = t.getX() - mob.getX(), dz = t.getZ() - mob.getZ();
        float yaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90F;
        mob.setYRot(Mth.approachDegrees(mob.getYRot(), yaw, rate));
        mob.yBodyRot = mob.getYRot();
        mob.yHeadRot = mob.getYRot();
    }

    // ---------------------------------------------------------------------------------------------------------------- places

    /** The tail tip, in the world: the tail_tip zone (or the last tail zone), else behind the beast. */
    static Vec3 tail(Entity mob) {
        BeastParts bp = BeastParts.get(mob);
        Vec3 best = null;
        if (bp != null)
            for (var p : bp.parts())
                if (p instanceof BeastPart bpart && bpart.partName().startsWith("tail")) best = bpart.getBoundingBox().getCenter();
        if (best != null) return best;
        BeastBody.Profile prof = BeastBody.of(mob);
        return mob.position().add(BeastBody.forward(mob).scale(-(prof == null ? mob.getBbWidth() : prof.back() * 0.8))).add(0, mob.getBbHeight() * 0.3, 0);
    }

    static Vec3 origin(Entity mob, Origin o) {
        return switch (o) {
            case MOUTH -> BeastBreath.mouth(mob);
            case TAIL -> tail(mob);
            case BODY, TARGET -> mob.position().add(0, mob.getBbHeight() * 0.5, 0);
        };
    }

    /** The point just ahead of the jaws on the ground. */
    private static Vec3 front(Entity mob) {
        BeastBody.Profile p = BeastBody.of(mob);
        return mob.position().add(BeastBody.forward(mob).scale(p == null ? mob.getBbWidth() : p.front() * 0.9));
    }

    private static double groundY(ServerLevel level, double x, double y, double z) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, y + 3, z);
        for (int i = 0; i < 10; i++) {
            if (!level.getBlockState(pos.below()).getCollisionShape(level, pos.below()).isEmpty()) return pos.getY() - 1 + level.getBlockState(pos.below()).getCollisionShape(level, pos.below()).max(net.minecraft.core.Direction.Axis.Y);
            pos.move(0, -1, 0);
        }
        return y;
    }

    // ---------------------------------------------------------------------------------------------------------------- phases

    /** Before the impact: the part that will strike glows, the ground it will hit is marked. */
    private static void telegraph(ServerLevel level, Mob mob, Run r) {
        Def d = r.d;
        if (d.kind == Kind.SHOCK && d.origin == Origin.TARGET) {   // a ring closes on the player's spot; it stops following 8 ticks before the blow
            LivingEntity t = mob.getTarget();
            if (t != null && (r.t < r.hitTick - 8 || r.lock == Vec3.ZERO)) r.lock = new Vec3(t.getX(), groundY(level, t.getX(), t.getY(), t.getZ()), t.getZ());
            if (r.lock != Vec3.ZERO && r.t % 2 == 0) {
                double rad = d.a * (0.4 + 0.6 * Math.max(0, (r.hitTick - r.t) / (double) r.hitTick));
                for (int i = 0; i < 18; i++) level.sendParticles(d.fx, r.lock.x + Math.cos(i * Math.PI / 9) * rad, r.lock.y + 0.1, r.lock.z + Math.sin(i * Math.PI / 9) * rad, 1, 0, 0, 0, 0);
                level.sendParticles(d.fx, r.lock.x, r.lock.y + 0.1, r.lock.z, 2, 0.3, 0.05, 0.3, 0);
            }
            if (r.t == 2) level.playSound(null, mob.blockPosition(), SoundEvents.RAVAGER_STUNNED, SoundSource.HOSTILE, 1.4F, 0.7F);
            return;
        }
        if (r.t % 2 != 0) return;
        // the part that will strike glows; nothing at the beast's middle (a dash, leap or body slam has no part to show: the animation is its telegraph,
        // and a dash marks the lane it will run), or the ground seemed to crack under its feet for the whole windup
        if (d.kind != Kind.DASH && d.kind != Kind.LEAP && d.kind != Kind.SHOCK) {
            Vec3 o = d.kind == Kind.SPIN || d.kind == Kind.COMBO ? tail(mob) : origin(mob, d.origin);
            level.sendParticles(d.fx, o.x, o.y, o.z, 4, 0.3, 0.2, 0.3, 0.02);
        }
        if (d.kind == Kind.DASH) {   // the lane it will run
            LivingEntity t = mob.getTarget();
            if (t != null) {
                Vec3 dir = new Vec3(t.getX() - mob.getX(), 0, t.getZ() - mob.getZ()).normalize();
                BeastBody.Profile bp = BeastBody.of(mob);
                double from = bp == null ? 2 : bp.front();
                for (int i = 0; i < 8; i += 2) level.sendParticles(ParticleTypes.SMOKE, mob.getX() + dir.x * (from + i), mob.getY() + 0.1, mob.getZ() + dir.z * (from + i), 1, 0.2, 0, 0.2, 0);
            }
        }
        if (r.t == 2) level.playSound(null, mob.blockPosition(), SoundEvents.RAVAGER_STUNNED, SoundSource.HOSTILE, 1.4F, 0.7F + mob.getRandom().nextFloat() * 0.2F);
    }

    private static void impact(ServerLevel level, Mob mob, Run r) {
        Def d = r.d;
        switch (d.kind) {
            case SHOCK -> {
                if (d.origin == Origin.TARGET) {
                    bursts.add(Burst.blast(level, mob, r.spot.x, r.spot.y, r.spot.z, d, 0));
                    level.playSound(null, BlockPos.containing(r.spot), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.3F, 0.6F);
                    break;
                }
                Vec3 c = d.origin == Origin.BODY ? mob.position() : front(mob);
                bursts.add(Burst.ring(level, mob, c.x, groundY(level, c.x, c.y, c.z), c.z, d));
                level.playSound(null, BlockPos.containing(c), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.3F, 0.6F);
            }
            case ERUPT -> {
                Vec3 f = front(mob);
                for (int i = 0; i < d.n; i++) {
                    double dist = 1.5 + (d.a - 1.5) * i / Math.max(1, d.n - 1);
                    double x = f.x + r.dir.x * dist, z = f.z + r.dir.z * dist;
                    bursts.add(Burst.blast(level, mob, x, groundY(level, x, f.y, z), z, d, 8 + i * 3));
                }
            }
            case RAIN -> {
                for (int i = 0; i < d.n; i++) {
                    double ang = mob.getRandom().nextDouble() * Math.PI * 2, rad = i == 0 ? 0 : 1.5 + mob.getRandom().nextDouble() * d.a;
                    double x = r.spot.x + Math.cos(ang) * rad, z = r.spot.z + Math.sin(ang) * rad;
                    bursts.add(Burst.blast(level, mob, x, groundY(level, x, r.spot.y, z), z, d, 22 + i * 4 + mob.getRandom().nextInt(6)));
                }
            }
            case LEAP -> {
                r.launched = true;
                com.groid.cinematics.added.m3h.M3hCombat.leap(mob, 0.9);
                mob.setOnGround(false);
            }
            case VOLLEY, BREATH, SPIN, DASH, COMBO -> {}
        }
    }

    private static void sustain(ServerLevel level, Mob mob, Run r) {
        Def d = r.d;
        int k = r.t - r.hitTick;   // ticks since the impact
        switch (d.kind) {
            case DASH -> {
                if (k <= r.left) {
                    Vec3 v = mob.getDeltaMovement();
                    mob.setDeltaMovement(r.dir.x * d.a, v.y, r.dir.z * d.a);
                    mob.setYRot((float) (Mth.atan2(r.dir.z, r.dir.x) * Mth.RAD_TO_DEG) - 90F);
                    mob.yBodyRot = mob.getYRot();
                    BeastBody.Profile p = BeastBody.of(mob);
                    Vec3 c = mob.position().add(r.dir.scale(p == null ? 1.5 : p.front() * 0.6));
                    level.sendParticles(ParticleTypes.CLOUD, mob.getX() - r.dir.x * (p == null ? 2 : p.radius()), mob.getY() + 0.1, mob.getZ() - r.dir.z * (p == null ? 2 : p.radius()), 3, 0.5, 0.1, 0.5, 0.02);
                    sweepHit(level, mob, r, new AABB(c, c).inflate(d.b, 1.2, d.b), 1.1, 0.35);
                    if (mob.horizontalCollision && k > 3) {   // ran into something: it ends here, shaken
                        level.playSound(null, mob.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1F, 0.6F);
                        r.left = 0;
                    }
                }
            }
            case LEAP -> {
                if (k > 5 && mob.onGround() && !r.landed) {
                    r.landed = true;
                    bursts.add(Burst.blast(level, mob, mob.getX(), mob.getY(), mob.getZ(), d, 0));
                }
            }
            case SPIN -> {
                if (k <= d.n) {
                    mob.setYRot(mob.getYRot() + 300F / d.n);
                    mob.yBodyRot = mob.getYRot();
                    mob.yHeadRot = mob.getYRot();
                    Vec3 tip = tail(mob);
                    level.sendParticles(d.fx, tip.x, tip.y, tip.z, 6, 0.4, 0.3, 0.4, 0.05);
                    double reach = d.a;
                    AABB box = mob.getBoundingBox().inflate(reach, 0.6, reach);
                    for (LivingEntity v : victims(level, mob, box)) {
                        double dx = v.getX() - mob.getX(), dz = v.getZ() - mob.getZ();
                        double hd = Math.sqrt(dx * dx + dz * dz);
                        if (hd > reach + v.getBbWidth() * 0.5 || hd < 0.8) continue;
                        if (!r.hit.add(v.getUUID()) && k % 10 != 0) continue;   // once per sweep, the tail may catch it again a lap later
                        strike(mob, v, d, dx / hd, dz / hd, 0.9, 0.35);
                    }
                }
            }
            case VOLLEY -> {
                if (r.left > 0 && k % 2 == 0) {
                    int i = d.n - r.left;
                    r.left--;
                    double ang = d.n == 1 ? 0 : (-d.b + 2 * d.b * i / (d.n - 1)) * Mth.DEG_TO_RAD;
                    Vec3 o = origin(mob, d.origin);
                    LivingEntity t = mob.getTarget();
                    Vec3 aim = (t != null ? t.position().add(0, t.getBbHeight() * 0.5, 0) : r.spot).subtract(o);
                    double dist = Math.max(2, aim.length());
                    double ticks = dist / d.a;
                    Vec3 v = aim.normalize().scale(d.a);
                    if (d.flag) v = v.add(0, 0.5 * 0.04 * ticks, 0);   // a lob: aimed high to drop on the target
                    v = new Vec3(v.x * Math.cos(ang) - v.z * Math.sin(ang), v.y, v.x * Math.sin(ang) + v.z * Math.cos(ang));
                    shots.add(new Shot(level, mob, o, v, d.flag ? 0.04 : 0.0, d));
                    level.playSound(null, BlockPos.containing(o), SoundEvents.LLAMA_SPIT, SoundSource.HOSTILE, 1F, 0.7F);
                }
            }
            case BREATH -> {
                if (k <= d.n) BeastBreath.tick(level, mob, d.fx, d.a, d.b, d.m, 5, d.effect, level.damageSources().mobAttack(mob));
            }
            case COMBO -> {
                int gap = 5;
                if (k % gap == 0 && k / gap < d.n) {
                    LivingEntity t = mob.getTarget();
                    if (t != null) face(mob, t, 60F);
                    Vec3 f = BeastBody.forward(mob);
                    BeastBody.Profile p = BeastBody.of(mob);
                    Vec3 c = mob.position().add(f.scale(p == null ? 1.5 : p.front() * 0.7));
                    Vec3 v = mob.getDeltaMovement();
                    mob.setDeltaMovement(v.x + f.x * 0.45, v.y, v.z + f.z * 0.45);   // a lunge into each blow
                    r.hit.clear();   // every blow of a combo is its own
                    sweepHit(level, mob, r, new AABB(c, c).inflate(d.b, 1.2, d.b), 0.7, 0.2);
                    level.sendParticles(ParticleTypes.SWEEP_ATTACK, c.x, c.y + 1, c.z, 1, 0, 0, 0, 0);
                }
            }
            case SHOCK, ERUPT, RAIN -> {}
        }
    }

    // ---------------------------------------------------------------------------------------------------------------- hits

    static List<LivingEntity> victims(ServerLevel level, Entity mob, AABB box) {
        LivingEntity target = mob instanceof Mob m ? m.getTarget() : null;   // players and what it fights: never the Wisp, a tornado, another beast
        return level.getEntitiesOfClass(LivingEntity.class, box, e -> e != mob && e.isAlive() && !BeastParts.isBeast(e)
                && (e instanceof net.minecraft.world.entity.player.Player || e == target));
    }

    private static void sweepHit(ServerLevel level, Mob mob, Run r, AABB box, double knock, double up) {
        for (LivingEntity v : victims(level, mob, box)) {
            if (!r.hit.add(v.getUUID())) continue;
            Vec3 dir = new Vec3(v.getX() - mob.getX(), 0, v.getZ() - mob.getZ()).normalize();
            strike(mob, v, r.d, dir.x, dir.z, knock, up);
        }
    }

    /** One hit: the beast's attribute times the move's share, the effect, and the throw. */
    static void strike(Entity mob, LivingEntity v, Def d, double dx, double dz, double knock, double up) {
        DamageSource src = v.level().damageSources().mobAttack((LivingEntity) mob);
        if (BeastDamage.hurtDirect(v, src, mob, d.m)) d.effect.accept(v);
        if (LOG) org.apache.logging.log4j.LogManager.getLogger("beastkit").info("[beastkit]   hit {} by {} ({})", v.getName().getString(), d.id, d.m);
        v.setDeltaMovement(v.getDeltaMovement().x * 0.3 + dx * knock, Math.max(v.getDeltaMovement().y, up), v.getDeltaMovement().z * 0.3 + dz * knock);
        v.hurtMarked = true;
    }

    // ---------------------------------------------------------------------------------------------------------------- shots and bursts

    /** A beast's shot: a real moving object with a block and body test each tick, not a particle. */
    private static final class Shot {
        final ServerLevel level;
        final Entity owner;
        Vec3 pos, vel;
        final double gravity;
        final Def d;
        int life = 80;

        Shot(ServerLevel level, Entity owner, Vec3 pos, Vec3 vel, double gravity, Def d) {
            this.level = level; this.owner = owner; this.pos = pos; this.vel = vel; this.gravity = gravity; this.d = d;
        }

        boolean tick() {
            if (--life < 0 || owner.isRemoved()) return false;
            Vec3 next = pos.add(vel);
            HitResult hr = level.clip(new ClipContext(pos, next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, owner));
            Vec3 end = hr.getType() == HitResult.Type.MISS ? next : hr.getLocation();
            for (LivingEntity v : victims(level, owner, new AABB(pos, end).inflate(0.45))) {
                strike(owner, v, d, vel.normalize().x, vel.normalize().z, 0.5, 0.2);
                level.sendParticles(ParticleTypes.POOF, end.x, end.y, end.z, 8, 0.3, 0.3, 0.3, 0.05);
                return false;
            }
            level.sendParticles(d.fx, pos.x, pos.y, pos.z, 3, 0.1, 0.1, 0.1, 0.01);
            if (hr.getType() != HitResult.Type.MISS) {
                level.sendParticles(d.fx, end.x, end.y, end.z, 14, 0.4, 0.3, 0.4, 0.08);   // splash on a block; no blast there
                return false;
            }
            pos = next;
            vel = vel.add(0, -gravity, 0);
            return true;
        }
    }

    /** A delayed strike on the ground (a ring that spreads, or one blast): marked on the ground while it waits. */
    private static final class Burst {
        final ServerLevel level;
        final Entity owner;
        final double x, y, z;
        final Def d;
        int delay, life;
        final boolean ring;
        final Set<UUID> hit = new HashSet<>();

        private Burst(ServerLevel level, Entity owner, double x, double y, double z, Def d, int delay, boolean ring, int life) {
            this.level = level; this.owner = owner; this.x = x; this.y = y; this.z = z; this.d = d; this.delay = delay; this.ring = ring; this.life = life;
        }

        static Burst blast(ServerLevel l, Entity o, double x, double y, double z, Def d, int delay) {
            return new Burst(l, o, x, y, z, d, delay, false, 1);
        }

        static Burst ring(ServerLevel l, Entity o, double x, double y, double z, Def d) {
            return new Burst(l, o, x, y, z, d, 0, true, Math.max(4, d.n));
        }

        boolean tick() {
            if (owner.isRemoved()) return false;
            double rad = d.origin == Origin.TARGET ? d.a : d.b;
            if (delay > 0) {   // telegraph: a ring on the ground that closes
                delay--;
                if (delay % 3 == 0) {
                    double r2 = rad * (0.4 + 0.6 * Math.min(1, delay / 12.0));
                    for (int i = 0; i < 12; i++) level.sendParticles(d.fx, x + Math.cos(i * Math.PI / 6) * r2, y + 0.1, z + Math.sin(i * Math.PI / 6) * r2, 1, 0, 0, 0, 0);
                }
                return true;
            }
            if (ring) {
                int step = d.n - life + 1;
                double r1 = d.a * (0.35 + 0.65 * step / d.n);   // starts out from the middle, not at it
                for (int i = 0; i < 24; i++) level.sendParticles(d.fx, x + Math.cos(i * Math.PI / 12) * r1, y + 0.15, z + Math.sin(i * Math.PI / 12) * r1, 1, 0.1, 0.05, 0.1, 0.02);
                for (LivingEntity v : victims(level, owner, new AABB(x - d.a - 1, y - 1, z - d.a - 1, x + d.a + 1, y + 3, z + d.a + 1))) {
                    double dx = v.getX() - x, dz = v.getZ() - z, hd = Math.sqrt(dx * dx + dz * dz);
                    if (Math.abs(hd - r1) > 1.4 + v.getBbWidth() * 0.5 || v.getY() > y + 2.5 || hit.contains(v.getUUID())) continue;
                    hit.add(v.getUUID());
                    strike(owner, v, d, hd < 0.1 ? 0 : dx / hd, hd < 0.1 ? 0 : dz / hd, 0.7, 0.5);   // thrown up and out: a jump clears it
                }
                return --life > 0;
            }
            level.sendParticles(d.fx, x, y + 0.4, z, 30, rad * 0.4, 0.6, rad * 0.4, 0.12);
            level.sendParticles(ParticleTypes.POOF, x, y + 0.2, z, 12, rad * 0.5, 0.1, rad * 0.5, 0.05);
            level.playSound(null, BlockPos.containing(x, y, z), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 0.8F, 1.1F);
            for (LivingEntity v : victims(level, owner, new AABB(x - rad, y - 1, z - rad, x + rad, y + 3, z + rad))) {
                double dx = v.getX() - x, dz = v.getZ() - z, hd = Math.sqrt(dx * dx + dz * dz);
                if (hd > rad + v.getBbWidth() * 0.5) continue;
                strike(owner, v, d, hd < 0.1 ? 0 : dx / hd, hd < 0.1 ? 0 : dz / hd, 0.45, 0.55);
            }
            return false;
        }
    }

    private static final List<Shot> shots = new ArrayList<>();
    private static final List<Burst> bursts = new ArrayList<>();

    /** End of each level tick: shots fly, bursts count down. */
    public static void levelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.level.isClientSide()) return;
        shots.removeIf(s -> s.level == event.level && !s.tick());
        bursts.removeIf(b -> b.level == event.level && !b.tick());
    }
}
