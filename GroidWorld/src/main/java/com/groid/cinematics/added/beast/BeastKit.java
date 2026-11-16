package com.groid.cinematics.added.beast;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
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

    public enum Kind { DASH, LEAP, SHOCK, SPIN, VOLLEY, BREATH, ERUPT, RAIN, COMBO,
        /** A blow with the beast's own posed zones (bite = head, swipe = a leg, slam = head+neck): a box round each zone for a window of ticks, once per target. */
        STRIKE,
        /** Runs a callback at the impact (a summon, a buff). */
        CUSTOM,
        /** A hop to reposition, no blow: {@code n} -1 its left, 1 its right, 0 back; {@code a} its speed. */
        HOP }

    /** TARGET (a SHOCK only): the slam lands on the player's spot, marked on the ground and locked a few ticks before the blow, not round the beast. */
    public enum Origin { MOUTH, TAIL, BODY, TARGET }

    /** One move. Params by kind: see {@link BeastKits}. */
    public static final class Def {
        final String id, clip;
        final Kind kind;
        double min, max;
        double hit;
        final int cooldown;
        BeastDamage.Move m = BeastDamage.Move.CLAW;
        double a, b;
        int n = 1;
        Origin origin = Origin.MOUTH;
        ParticleOptions fx = ParticleTypes.CRIT;
        Consumer<LivingEntity> effect = v -> {};
        boolean flag, ranged, trunk;
        int weight = 10;
        String[] zones = {};
        /** 1: only with the target in front of it; -1: only with it beside or behind (a tail move). */
        int bearing;
        /** Degrees a tick it tracks the target through the first 70% of the windup; then it is locked and the blow can be sidestepped. */
        int turn;
        String then;
        double thenChance;
        java.util.function.Consumer<Mob> run = m -> {};
        /** GROID 0.255: what the move does as it begins (a leap away before the blow, a vanish): null for nothing. */
        java.util.function.Consumer<Mob> start;
        /** GROID 0.254: only picked while this holds (an enraged-only move); null: always. */
        java.util.function.Predicate<Mob> when;
        /** GROID 0.254: the clip a DASH runs on after its windup (null: the beast's gallop). */
        String runClip;
        /** GROID 0.263: a LEAP's clip lands at this fraction of its length (-1: unknown, the old fixed flight): the body is in the air exactly that long. */
        double land = -1;
        float shake = 0.5F;
        double knock = 0.9, knockUp = 0.35;
        /** A swing also lands on anyone within {@code reach} blocks of its middle inside {@code arcCos} of its facing (behind it for a tail move): a head 12 blocks out cannot whiff on someone at its chest. */
        double reach, arcCos = -2;

        Def(String id, Kind kind, String clip, double min, double max, int cooldown, double hit) {
            this.id = id; this.kind = kind; this.clip = clip; this.min = min; this.max = max; this.cooldown = kind == Kind.STRIKE ? Math.min(cooldown, 55) : cooldown; this.hit = hit;
            this.turn = kind == Kind.DASH || kind == Kind.LEAP ? 14 : 8;
            this.ranged = kind == Kind.VOLLEY || kind == Kind.BREATH || kind == Kind.RAIN || kind == Kind.ERUPT;
        }

        /**
         * A close blow reaches no further than the part it strikes with: a bite to the jaws, a claw to the forelimbs, a tail to its tip (and a block).
         * GROID 0.199: Zinogre's claw swiped at 9 blocks with forelegs 4 blocks out, and hit: a blow that both whiffed by eye and landed.
         */
        void fit(BeastBody.Profile p) {
            if (this.kind != Kind.STRIKE || this.zones.length == 0) return;
            double lim = 0;
            for (String z : this.zones)
                lim = Math.max(lim, z.contains("head") ? p.front() + 1.0 : z.startsWith("tail") ? p.back() + 1.0 : Math.max(p.radius() + 2.5, p.front() * 0.6) + 1.0);
            this.max = Math.min(this.max, lim);
            if (this.reach > 0) this.reach = Math.min(this.reach, lim);
        }

        /** A move that meets one standing in under the body: a stomp, a ground ring or slam on the spot, a sweep of the tail round. */
        boolean body() {
            return this.trunk || this.kind == Kind.SPIN || this.kind == Kind.SHOCK && (this.origin == Origin.BODY || this.origin == Origin.TARGET);
        }

        /** Everything that is a length grows with the beast (a dash also runs a third faster: bigger strides). */
        void scale(float k) {
            min *= k;
            max *= k;
            switch (kind) {
                case DASH -> { a *= 1.3; b *= k; }
                case LEAP, COMBO -> b *= k;
                case STRIKE -> { a *= k; reach *= k; }
                case SHOCK, SPIN -> a *= k;
                case BREATH, ERUPT, RAIN -> { a *= k; b *= k; }
                case VOLLEY, CUSTOM, HOP -> {}
            }
        }

        public String id() { return this.id; }
        public Def dmg(BeastDamage.Move v) { this.m = v; return this; }
        public Def a(double v) { this.a = v; return this; }
        public Def b(double v) { this.b = v; return this; }
        public Def n(int v) { this.n = v; return this; }
        public Def from(Origin o) { this.origin = o; return this; }
        public Def fx(ParticleOptions p) { this.fx = p; return this; }
        public Def hits(Consumer<LivingEntity> e) { this.effect = e; return this; }
        public Def flag() { this.flag = true; return this; }
        /** Struck with its trunk (a hip check): a body move, it throws one in under or against it clear. */
        public Def trunk() { this.trunk = true; return this; }
        public Def weight(int w) { this.weight = w; return this; }
        public Def zones(String... z) { this.zones = z; return this; }
        public Def front() { this.bearing = 1; return this; }
        public Def behind() { this.bearing = -1; return this; }
        public Def turn(int deg) { this.turn = deg; return this; }
        public Def then(String id, double chance) { this.then = id; this.thenChance = chance; return this; }
        /** At the impact: a CUSTOM move's whole effect, or (GROID 0.254) anything a move adds to its blow (debris, pillars, a buff). */
        public Def run(java.util.function.Consumer<Mob> r) { this.run = r; return this; }
        public Def start(java.util.function.Consumer<Mob> r) { this.start = r; return this; }
        public Def when(java.util.function.Predicate<Mob> w) { this.when = w; return this; }
        public Def runClip(String c) { this.runClip = c; return this; }

        /** A LEAP: its clip leaves the ground at {@code launch} (the hit fraction) and lands at {@code land}, both fractions of its length (tools: the root's y track). */
        public Def air(double launch, double land) { this.hit = launch; this.land = land; return this; }
        public Def shake(float s) { this.shake = s; return this; }
        public Def arc(double reach, double halfDegrees) { this.reach = reach; this.arcCos = Math.cos(Math.toRadians(halfDegrees)); return this; }
        public Def knock(double h, double v) { this.knock = h; this.knockUp = v; return this; }
    }

    /** Logs each move and hit (dev: -Dgroid.beastkit.log=true). */
    static final boolean LOG = Boolean.getBoolean("groid.beastkit.log") || System.getProperty("groidcine.autoshot") != null;

    private static final Map<Class<?>, List<Def>> KITS = new IdentityHashMap<>();

    static void kit(Class<?> c, Def... defs) {
        BeastBody.Profile p = BeastBody.ofClass(c);
        for (Def d : defs) {
            d.scale(BeastScale.of(c));
            if (p != null) d.fit(p);
        }
        KITS.put(c, List.of(defs));
    }

    /** More moves for a beast's kit (scaled and fitted like the rest). */
    static void extend(Class<?> c, List<Def> more) {
        BeastBody.Profile p = BeastBody.ofClass(c);
        List<Def> all = new ArrayList<>(KITS.getOrDefault(c, List.of()));
        for (Def d : more) {
            d.scale(BeastScale.of(c));
            if (p != null) d.fit(p);
            all.add(d);
        }
        KITS.put(c, List.copyOf(all));
    }

    private static final Map<Class<?>, Double> ENGAGE = new java.util.concurrent.ConcurrentHashMap<>();

    /**
     * How close (from its middle) the beast walks in before it stands and fights: a block inside the reach of its shortest close move that strikes
     * ahead, so the moment it stops, its bite or claws reach; 0 for a beast with no such move (its body decides, {@link BeastBody#standoff}).
     */
    public static double engage(Entity e) {
        if (e == null) return 0;
        return ENGAGE.computeIfAbsent(e.getClass(), c -> {
            List<Def> kit = KITS.get(c);
            double best = 0;
            if (kit != null)
                for (Def d : kit)
                    if ((d.kind == Kind.STRIKE || d.kind == Kind.COMBO) && d.bearing != -1 && d.min < 0.5 && d.max > 1.0)
                        best = best == 0 ? d.max - 1.0 : Math.min(best, d.max - 1.0);
            return best;
        });
    }

    public static Def move(String id, Kind kind, String clip, double min, double max, int cooldownTicks, double hit) {
        return new Def(id, kind, clip, min, max, cooldownTicks, hit);
    }

    /** Dev ({@code /groid beast pick}): false stops every beast choosing its own moves, so one forced move can be tested alone. */
    public static volatile boolean PICK = true;

    /** GROID 0.254: brutes that barely pause between moves (owner: Anjanath "isn't aggressive enough"): a third of the Hunt's breath between blows. */
    static final java.util.Set<Class<?>> RELENTLESS = java.util.Set.of(com.groid.cinematics.added.mhef.MhefAnjanath.class, com.groid.cinematics.added.m3h.entity.NargacugaEntity.class,
            com.groid.cinematics.added.mhef.MhefRathalos.class, com.groid.cinematics.added.m3h.entity.BariothEntity.class);

    /** A beast that runs phases of its own (Rathalos in the air): while {@link #kitPaused} the engine picks nothing for it; it starts its moves with {@link #force}. */
    public interface Phased {
        boolean kitPaused();
    }

    /** Starts the move of {@code mob}'s kit named {@code id} now, whatever the range (a phase's own move); false if a move is playing or it has no such move. */
    public static boolean force(Mob mob, String id) {
        List<Def> kit = kitOf(mob);
        if (kit == null || mob.level().isClientSide()) return false;
        State s = STATES.computeIfAbsent(mob, k -> new State());
        if (s.run != null) return false;
        for (Def d : kit)
            if (d.id.equals(id)) {
                begin(mob, s, d);
                return true;
            }
        return false;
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

        Vec3 pushV = Vec3.ZERO;   // GROID 0.254: a body push held for pushLeft ticks (applied in its own tick, the way a dash is)

        int pushLeft;
        Run run;
        int gcd = 20;
        Def last, last2;
        LivingEntity seen;   // the target it last alerted on
        int idle;   // selection ticks with a target and no move: past a point it stops being picky
        final Map<Def, Integer> ready = new IdentityHashMap<>();
    }

    private static final Map<Class<?>, int[]> PACE = new IdentityHashMap<>();

    /** Ticks a beast waits after a move before it may pick the next (min, max): the aggressive ones come again at once. */
    static void pace(Class<?> c, int min, int max) {
        PACE.put(c, new int[] {Math.max(1, min / 4), Math.max(3, max / 4)});   // GROID 0.199: a quarter of 0.198's waits: it presses, move after move
    }

    /** GROID: the Hunt interrupts the move playing (a flinch, a stagger): its blow never lands, the beast is free at once. */
    public static void cancel(Mob mob) {
        State s = STATES.get(mob);
        if (s == null || s.run == null) return;
        s.run = null;
        clearAnim(mob);
        var slow = mob.getEffect(MobEffects.MOVEMENT_SLOWDOWN);
        if (slow != null && slow.getAmplifier() == 10) mob.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
        s.gcd = 10;
    }

    /** GROID: starts one of its kit's moves by id now, for a theme (a charged follow-up); false if one is playing or there is none. */
    public static boolean start(Mob mob, String id) {
        return force(mob, id);
    }

    /** True while one of this engine's moves is playing: the fight goal then leaves its facing and feet alone. */
    public static boolean active(Entity e) {
        State s = STATES.get(e);
        return s != null && s.run != null;
    }

    public static void shake(ServerLevel level, Vec3 at, float magnitude) {
        com.groid.cinematics.added.kotm.fx.KotmFx.shake(level, at, 40F, magnitude, 10);
    }

    private static final Map<Entity, State> STATES = BeastMaps.weak();
    private static final Map<Class<?>, Method> SET_ANIM = new java.util.concurrent.ConcurrentHashMap<>();

    private static final Map<Class<?>, Def> ALERT = new java.util.concurrent.ConcurrentHashMap<>();

    public static void play(Entity e, String clip) {
        if (!e.level().isClientSide()) {   // GROID 0.250: the state machine (BeastAnim) owns the action, start to end
            BeastAnim.action(e, clip);
            return;
        }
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
        if (s.pushLeft > 0) {   // GROID 0.254: a move's push (a plow, a step into a bite, a drag): set here, just before it moves, as a dash's is
            s.pushLeft--;
            Vec3 v = mob.getDeltaMovement();
            mob.setDeltaMovement(s.pushV.x, v.y, s.pushV.z);
        }
        aggro(level, mob);
        if (s.run != null) {
            run(level, mob, s);
            return;
        }
        if (!PICK) return;   // dev: moves only by command (/groid beast pick off)
        if (e instanceof Phased ph && ph.kitPaused()) return;   // it runs a phase of its own (Rathalos in the air): it starts its moves itself (force)
        if (Hunt.holds(e)) return;   // GROID: reeling, down, fleeing, asleep: the Hunt has it
        LivingEntity t = mob.getTarget();
        if (t == null || !t.isAlive()) return;
        if (s.seen != t) {   // GROID 0.199: a new quarry: it snaps round to it with a snarl (g_alert, half a second), then comes on
            s.seen = t;
            BeastGait.Gait g = BeastGait.of(e);
            if (g != null && g.pre() != null && !BeastEngageGoal.busy(e)) {
                begin(mob, s, ALERT.computeIfAbsent(e.getClass(), c -> new Def("Alert", Kind.CUSTOM, g.pre() + "g_alert", 0, 999, 0, 0.5)));
                return;
            }
        }
        if (s.gcd > 0) {
            s.gcd -= BeastParts.enraged(e) && e.tickCount % 2 == 0 ? 2 : 1;
            return;
        }
        if (BeastEngageGoal.busy(e) || BeastParts.pivoting(e) || e.tickCount % 2 != 0) return;   // a move of the originals is playing: wait for it
        Vec3 off = t.position().subtract(e.position());
        double d = Math.sqrt(off.x * off.x + off.z * off.z);
        boolean sight = mob.getSensing().hasLineOfSight(t);
        Vec3 fwd = BeastBody.forward(e);
        double dot = d < 0.01 ? 1 : (off.x * fwd.x + off.z * fwd.z) / d;   // 1: dead ahead, -1: behind
        // in under its trunk (where its head and claws cannot reach, and a player stood hitting its legs for free): its body moves only, four times as
        // likely, whichever way it faces; it loses patience twice as fast
        boolean under = BeastBody.under(e, t);
        boolean desperate = ++s.idle > (under ? 10 : 20);   // ~1-2 s with a target in range and nothing played: any move in range will do
        List<Def> ok = new ArrayList<>();
        int sum = 0;
        for (Def def : kit) {
            if (d < def.min || d > def.max || Math.abs(off.y) > 6 || (def.ranged && !sight)) continue;
            if (!Hunt.allows(mob, def)) continue;   // a broken part takes its moves away; the theme has its say
            if (def.when != null && !def.when.test(mob)) continue;
            if (!desperate && ((def == s.last || def == s.last2) && kit.size() > 3 || s.ready.getOrDefault(def, 0) > e.tickCount)) continue;
            boolean body = under && def.body();
            if (under && !body && (!desperate || def.kind == Kind.DASH || def.kind == Kind.LEAP || def.ranged)) continue;
            if (!body && (def.bearing == 1 && dot < (desperate ? -0.2 : 0.35) || def.bearing == -1 && dot > (desperate ? 0.8 : 0.5))) continue;
            ok.add(def);
            sum += body ? def.weight * 4 : def.weight;
        }
        if (ok.isEmpty() || e.getRandom().nextInt(100) >= 92) return;
        int roll = e.getRandom().nextInt(sum);
        for (Def def : ok) {
            roll -= under && def.body() ? def.weight * 4 : def.weight;
            if (roll < 0) {
                begin(mob, s, def);
                return;
            }
        }
    }

    /**
     * The beast's own aggro, so it never depends on vanilla's target goal alone (it needs line of sight from the beast's eye, 8 blocks up, and was only ever
     * set by being hit): with no target, the nearest survival player either close enough to touch it (its trunk and jaws and 8 blocks, seen or not) or in
     * view within 28 blocks of that, becomes its target. Standing under a giant is not a way to be ignored.
     */
    private static void aggro(ServerLevel level, Mob mob) {
        LivingEntity cur = mob.getTarget();
        if ((cur != null && cur.isAlive()) || mob.tickCount % 10 != 0) return;
        BeastBody.Profile pr = BeastBody.of(mob);
        double near = (pr == null ? 4 : pr.radius() + pr.front()) + 8, far = near + 28;
        net.minecraft.world.entity.player.Player best = null;
        double bd = far * far;
        for (net.minecraft.world.entity.player.Player pl : level.players()) {
            if (!pl.isAlive() || pl.isCreative() || pl.isSpectator()) continue;
            double dd = pl.distanceToSqr(mob);
            if (dd > bd || (dd > near * near && !mob.getSensing().hasLineOfSight(pl))) continue;
            bd = dd;
            best = pl;
        }
        if (best != null) mob.setTarget(best);
    }

    private static void begin(Mob mob, State s, Def def) {
        Run r = new Run();
        s.idle = 0;
        r.d = def;
        float secs = BeastParts.clipSeconds(mob, def.clip);
        r.total = Mth.clamp(Math.round((secs > 0 ? secs : 3F) * 20F / (float) com.groid.cinematics.added.m3h.M3hCombat.TEMPO) + 2, 16, 90);
        r.hitTick = Math.max(4, Math.round(r.total * (float) def.hit));
        r.yaw0 = mob.getYRot();
        s.run = r;
        s.last2 = s.last;
        s.last = def;
        s.ready.put(def, mob.tickCount + def.cooldown);
        play(mob, def.clip);
        if (def.start != null) def.start.accept(mob);
        if (LOG) org.apache.logging.log4j.LogManager.getLogger("beastkit").info("[beastkit] {} {} total={} hit={} target={}", mob.getType().builtInRegistryHolder().key().location().getPath(), def.id, r.total, r.hitTick, mob.getTarget() == null ? "-" : String.format("%.1f", Math.sqrt(mob.distanceToSqr(mob.getTarget()))));
        mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, r.total, 10, false, false));   // held like the originals' moves (no longer)
        mob.getNavigation().stop();
    }

    private static void run(ServerLevel level, Mob mob, State s) {
        Run r = s.run;
        Def d = r.d;
        LivingEntity t = mob.getTarget();
        r.t++;
        if (r.t < r.hitTick) {
            if (t != null && t.isAlive() && r.t < Math.round(r.hitTick * 0.7F)) face(mob, t, turnRate(mob, d.turn));   // then it is committed: a sidestep beats it
            telegraph(level, mob, r);
        } else if (r.t == r.hitTick) {
            if (t != null) {
                Vec3 to = t.position().subtract(mob.position());
                r.dir = new Vec3(to.x, 0, to.z).normalize();
                if (d.kind == Kind.DASH) r.dir = within(BeastBody.forward(mob), r.dir, 25.0);   // it runs the way it faces, not snapped round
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
        // GROID 0.199: it is free once the blow and what follows it are done and most of the clip has played: the next move's clip blends over this
        // one's recovery (the controller's transition) instead of the beast standing out the rest of it, then 6 ticks more
        int follow = switch (d.kind) {
            case STRIKE, SPIN, BREATH, DASH -> d.n + 1;
            case COMBO -> d.n * 5 + 1;
            case VOLLEY -> d.n * 2 + 1;
            default -> 1;
        };
        int free = Math.max(r.hitTick + follow, Math.round(r.total * 0.78F));
        if (Hunt.enabled(mob)) free = Math.max(free, r.total - 1);   // GROID (the Hunt): a move plays out its recovery: the opening, and no clip cut into the next
        if (r.t >= free && !airborne) {
            s.run = null;
            // GROID: a move that carried the body (a dash, a landing, a hop) ends with it planted: what is left of its speed would slide it on its
            // walking clips for a few ticks (5-9 blocks a second sideways, measured)
            Vec3 left = mob.getDeltaMovement();
            if (mob.onGround()) mob.setDeltaMovement(left.x * 0.15, left.y, left.z * 0.15);
            clearAnim(mob);
            var slow = mob.getEffect(MobEffects.MOVEMENT_SLOWDOWN);
            if (slow != null && slow.getAmplifier() == 10) mob.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);   // (a flinch, 12, is kept)
            int[] pc = PACE.get(mob.getClass());
            s.gcd = pc != null ? pc[0] + mob.getRandom().nextInt(pc[1] - pc[0] + 1) : 4 + mob.getRandom().nextInt(10);
            if (Hunt.enabled(mob)) {   // GROID (the Hunt): a breath between moves, where it circles and prowls: shorter enraged or powered up
                Hunt.State hs = Hunt.state(mob);
                float k = (BeastParts.enraged(mob) ? 0.65F : 1F) * (hs.themeOn ? 0.75F : 1F);
                s.gcd = Math.round((18 + mob.getRandom().nextInt(22)) * k * (RELENTLESS.contains(mob.getClass()) ? 0.3F : 1F));
            }
            if (d.then != null && mob.getRandom().nextDouble() < d.thenChance && mob.getTarget() != null)
                for (Def nx : kitOf(mob)) if (nx.id.equals(d.then)) { begin(mob, s, nx); s.gcd = 0; break; }
        }
    }

    /** {@code to} turned toward {@code from} until it is within {@code deg} degrees of it (both flat, unit). */
    private static Vec3 within(Vec3 from, Vec3 to, double deg) {
        double a0 = Math.atan2(from.z, from.x), a1 = Math.atan2(to.z, to.x);
        double diff = Mth.wrapDegrees(Math.toDegrees(a1 - a0));
        double a = a0 + Math.toRadians(Mth.clamp(diff, -deg, deg));
        return new Vec3(Math.cos(a), 0, Math.sin(a));
    }

    /** The server's copy of the playing clip is only ever set (by the animation sync), never cleared: without this a clip played twice in a row never restarts its zones. */
    private static void clearAnim(Entity e) {
        BeastAnim.stop(e);   // GROID 0.250: the client is told too: it stops the clip the tick the body is free
    }

    /** A move's tracking turn, no faster than its body comes round: 105 / length degrees a tick (4-14). GROID 0.199: a 27-block beast swung 14. */
    private static float turnRate(Entity mob, float want) {
        BeastBody.Profile p = BeastBody.of(mob);
        return p == null ? want : Math.min(want, (float) Mth.clamp(105.0 / (p.front() + p.back()), 4.0, 14.0));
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
        Hunt.impact(level, mob, d, r.spot);
        if (d.kind != Kind.CUSTOM) d.run.accept(mob);   // GROID 0.254: what the move adds at its blow (debris, pillars, a buff)
        switch (d.kind) {
            case SHOCK -> {
                shake(level, d.origin == Origin.TARGET ? r.spot : mob.position(), Math.max(d.shake, 0.9F));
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
                double vy = 0.9;
                if (d.land > d.hit) {   // GROID 0.263 (owner: it hung in the air in its landing pose): the flight lasts as long as the clip's own, launch to landing
                    double flight = (d.land - d.hit) * r.total;   // ticks; a jump of vy stays up ~25.5 x vy ticks (gravity 0.08, drag 0.98)
                    vy = Mth.clamp(flight / 25.5, 0.62, 1.3);   // not under ~16 ticks: a shorter hop at a distance is a teleport
                }
                com.groid.cinematics.added.m3h.M3hCombat.leap(mob, vy);
                mob.setOnGround(false);
            }
            case STRIKE -> {
                if (d.b > 0) {
                    Vec3 v = mob.getDeltaMovement();
                    mob.setDeltaMovement(r.dir.x * d.b, v.y, r.dir.z * d.b);   // a lunge into the blow
                }
                shake(level, mob.position(), d.shake);
                zoneHits(level, mob, r);
            }
            case CUSTOM -> d.run.accept(mob);
            case DASH -> {   // GROID (the Hunt): it runs its dash on its gallop, not on no clip at all (it glided 20 blocks a second in its idle)
                Hunt.Profile hp = Hunt.profile(mob);
                if (d.runClip != null) play(mob, d.runClip);   // GROID 0.254: its own run (Anjanath's Rampage: snapping as it charges)
                else if (!BeastGait.generatedGait(BeastGait.of(mob)) && BeastGait.of(mob) != null && BeastGait.of(mob).run() != null) play(mob, BeastGait.of(mob).run());   // GROID 0.269: its original run
                else play(mob, hp != null && BeastParts.clipSeconds(mob, hp.pre() + "g_gallop") > 0 ? hp.pre() + "g_gallop" : "empty");
            }
            case HOP -> {
                Vec3 f = BeastBody.forward(mob);
                Vec3 dir = d.n == 0 ? f.scale(-1) : new Vec3(-f.z * d.n, 0, f.x * d.n);
                mob.setDeltaMovement(dir.x * d.a, 0.42, dir.z * d.a);
                mob.hasImpulse = true;
            }   // the windup ends and it runs: its legs on the run clip at the dash's speed (BeastGait), not a bite gliding
            case VOLLEY, BREATH, SPIN, COMBO -> {}
        }
    }

    /** GROID 0.254: the move's particle at each of its striking zones this tick (the flame dragged along the ground by a Searing Sweep). */
    private static void trail(ServerLevel level, Mob mob, Run r) {
        BeastParts bp = BeastParts.get(mob);
        if (bp == null) return;
        for (var p : bp.parts()) {
            if (!(p instanceof BeastPart bpart)) continue;
            for (String z : r.d.zones)
                if (bpart.partName().contains(z)) {
                    Vec3 c = bpart.getBoundingBox().getCenter();
                    level.sendParticles(r.d.fx, c.x, bpart.getBoundingBox().minY + 0.3, c.z, 8, 0.6, 0.25, 0.6, 0.03);
                    break;
                }
        }
    }

    /** A box round each of the move's zones (as the rig poses them this tick); each target once per move. */
    private static void zoneHits(ServerLevel level, Mob mob, Run r) {
        BeastParts bp = BeastParts.get(mob);
        if (bp == null) return;
        for (var p : bp.parts()) {
            if (!(p instanceof BeastPart bpart)) continue;
            boolean ok = false;
            for (String z : r.d.zones) if (bpart.partName().contains(z)) ok = true;
            if (!ok) continue;
            for (LivingEntity v : victims(level, mob, bpart.getBoundingBox().inflate(r.d.a))) {
                if (!r.hit.add(v.getUUID())) continue;
                Vec3 out = new Vec3(v.getX() - mob.getX(), 0, v.getZ() - mob.getZ()).normalize();
                strike(mob, v, r.d, out.x, out.z, r.d.knock, r.d.knockUp);
            }
        }
        if (r.d.reach > 0) {
            Vec3 f = BeastBody.forward(mob);
            if (r.d.bearing == -1) f = f.scale(-1);
            double rr = r.d.reach;
            for (LivingEntity v : victims(level, mob, mob.getBoundingBox().inflate(rr, 2, rr))) {
                double dx = v.getX() - mob.getX(), dz = v.getZ() - mob.getZ(), hd = Math.sqrt(dx * dx + dz * dz);
                if (hd > rr + v.getBbWidth() * 0.5 || hd < 0.01 || (dx * f.x + dz * f.z) / hd < r.d.arcCos) continue;
                if (v.getY() > mob.getY() + mob.getBbHeight() + 2 || v.getY() + v.getBbHeight() < mob.getY() - 2) continue;
                if (!r.hit.add(v.getUUID())) continue;
                strike(mob, v, r.d, dx / hd, dz / hd, r.d.knock, r.d.knockUp);
            }
        }
    }

    private static void sustain(ServerLevel level, Mob mob, Run r) {
        Def d = r.d;
        int k = r.t - r.hitTick;   // ticks since the impact
        switch (d.kind) {
            case DASH -> {
                if (k <= r.left) {
                    Vec3 v = mob.getDeltaMovement();
                    BeastGait.Gait dg = BeastGait.of(mob);
                    double sp = d.a;
                    if (dg != null && dg.runSpeed() > 0 && mob.getClass().getName().contains(".m3h.")) sp = Math.min(sp, 2.3 * dg.runSpeed() / 20.0);   // GROID 0.262: its legs carry 2.3x the run clip at most: faster was a glide
                    mob.setDeltaMovement(r.dir.x * sp, v.y, r.dir.z * sp);
                    mob.setYRot((float) (Mth.atan2(r.dir.z, r.dir.x) * Mth.RAD_TO_DEG) - 90F);
                    mob.yBodyRot = mob.getYRot();
                    BeastBody.Profile p = BeastBody.of(mob);
                    Vec3 c = mob.position().add(r.dir.scale(p == null ? 1.5 : p.front() * 0.6));
                    level.sendParticles(ParticleTypes.CLOUD, mob.getX() - r.dir.x * (p == null ? 2 : p.radius()), mob.getY() + 0.1, mob.getZ() - r.dir.z * (p == null ? 2 : p.radius()), 3, 0.5, 0.1, 0.5, 0.02);
                    sweepHit(level, mob, r, new AABB(c, c).inflate(d.b, 1.2, d.b), 1.1, 0.35);
                    if (mob.horizontalCollision && k > 3) {   // ran into something: it ends here, shaken
                        level.playSound(null, mob.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1F, 0.6F);
                        com.groid.cinematics.added.beast.fx.Cfx.spawn(level, com.groid.cinematics.added.beast.fx.Cfx.Kind.CLASH, c.add(0, 1.5, 0), 0xFFF2D0, 5F, 0);
                        r.left = 0;
                    }
                }
            }
            case LEAP -> {
                if (k > 5 && mob.onGround() && !r.landed) {
                    r.landed = true;
                    bursts.add(Burst.blast(level, mob, mob.getX(), mob.getY(), mob.getZ(), d, 0));
                    shake(level, mob.position(), 1.1F);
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
                        if (hd > reach + v.getBbWidth() * 0.5) continue;   // (0.198 skipped anyone within 0.8 of its middle: under it was safe)
                        if (!r.hit.add(v.getUUID()) && k % 10 != 0) continue;   // once per sweep, the tail may catch it again a lap later
                        Vec3 out = hd < 0.3 ? BeastBody.forward(mob) : new Vec3(dx / hd, 0, dz / hd);
                        strike(mob, v, d, out.x, out.z, 0.9, 0.35);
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
                    if (t != null) face(mob, t, turnRate(mob, 20F) * gap);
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
            case STRIKE -> {
                if (k <= d.n) {
                    zoneHits(level, mob, r);
                    if (d.n >= 8 && d.fx != null) trail(level, mob, r);   // GROID 0.254: a sustained blow (a burning sweep) leaves its trail
                }
            }
            case SHOCK, ERUPT, RAIN, CUSTOM -> {}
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

    /**
     * The effect of a blow that landed ({@code fx.Cfx}, tinted by the move's own particle): a cut for claws and tails (at the angle of the swing), the flash
     * of a heavy blow for charges, slams and pounces, a crackle for thunder, a breaking disc for the rest. One sprite: never for breath or a roar (they
     * land every tick).
     */
    private static void hitFx(LivingEntity v, Def d, double dx, double dz) {
        if (!(v.level() instanceof ServerLevel sl) || d.m == BeastDamage.Move.BREATH || d.m == BeastDamage.Move.ROAR) return;
        int c = com.groid.cinematics.added.beast.fx.Cfx.tint(sl, d.fx);
        Vec3 at = v.position().add(0, v.getBbHeight() * 0.6, 0);
        if (com.groid.cinematics.added.beast.fx.Cfx.thunder(d.fx)) {
            com.groid.cinematics.added.beast.fx.Cfx.spawn(sl, com.groid.cinematics.added.beast.fx.Cfx.Kind.BOLT, at, c, 3.2F, 0);
            return;
        }
        float swing = (float) Math.toDegrees(Math.atan2(dz, dx)) % 90F;   // the cut leans with the blow
        switch (d.m) {
            case CLAW, TAIL, COMBO -> com.groid.cinematics.added.beast.fx.Cfx.spawn(sl, com.groid.cinematics.added.beast.fx.Cfx.Kind.SLASH, at, c, 3.4F, swing + (d.m == BeastDamage.Move.TAIL ? 90F : 0F));
            case CHARGE, SLAM, POUNCE, STRIKE -> com.groid.cinematics.added.beast.fx.Cfx.spawn(sl, com.groid.cinematics.added.beast.fx.Cfx.Kind.CLASH, at, c, 3.6F, 0);
            case GRAB -> com.groid.cinematics.added.beast.fx.Cfx.spawn(sl, com.groid.cinematics.added.beast.fx.Cfx.Kind.CROSS, at, c, 3.0F, 0);
            default -> com.groid.cinematics.added.beast.fx.Cfx.spawn(sl, com.groid.cinematics.added.beast.fx.Cfx.Kind.IMPACT, at, c, 2.6F, 0);
        }
    }

    /** One hit: the beast's attribute times the move's share, the effect, and the throw. */
    static void strike(Entity mob, LivingEntity v, Def d, double dx, double dz, double knock, double up) {
        DamageSource src = v.level().damageSources().mobAttack((LivingEntity) mob);
        if (BeastDamage.hurtDirect(v, src, mob, d.m)) {
            d.effect.accept(v);
            hitFx(v, d, dx, dz);
        }
        if (LOG) org.apache.logging.log4j.LogManager.getLogger("beastkit").info("[beastkit]   hit {} by {} ({})", v.getName().getString(), d.id, d.m);
        double[] out = d.body() ? BeastBody.outOf(mob, v) : null;
        if (out != null && out[2] > -2.5) {
            // GROID 0.199: a body move throws whoever it catches in under or against the trunk clear of it, out the nearer side, and staggers them a
            // second: a player could take the stomps and stand there hitting its legs (the knock went out from the blow's middle, which under the
            // beast is where they stood: no way at all)
            BeastBody.Profile p = BeastBody.of(mob);
            double clear = (p == null ? 2.0 : p.radius()) + 3.0;
            double h = Mth.clamp(1.0 + clear * 0.12, 1.3, 2.4);   // ~20 ticks aloft at 0.8 up, air drag 0.91: lands well clear
            v.setDeltaMovement(out[0] * h, 0.8, out[1] * h);
            v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 2, false, true));
            if (LOG) org.apache.logging.log4j.LogManager.getLogger("beastkit").info("[beastkit]   thrown clear {} ({} deep)", v.getName().getString(), String.format("%.1f", out[2]));
        } else {
            // the throw is motion set directly: knockback resistance (every player wears 100%) only damps vanilla's knockback(), never this
            v.setDeltaMovement(v.getDeltaMovement().x * 0.2 + dx * knock * 1.5, Math.max(v.getDeltaMovement().y, Math.max(up * 1.3, 0.45)), v.getDeltaMovement().z * 0.2 + dz * knock * 1.5);
        }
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
                if (step == 1)
                    com.groid.cinematics.added.beast.fx.Cfx.spawn(level, com.groid.cinematics.added.beast.fx.Cfx.Kind.RING, new Vec3(x, y, z), com.groid.cinematics.added.beast.fx.Cfx.tint(level, d.fx), (float) d.a * 2F, 0);
                for (int i = 0; i < 24; i++) level.sendParticles(d.fx, x + Math.cos(i * Math.PI / 12) * r1, y + 0.15, z + Math.sin(i * Math.PI / 12) * r1, 1, 0.1, 0.05, 0.1, 0.02);
                for (LivingEntity v : victims(level, owner, new AABB(x - d.a - 1, y - 1, z - d.a - 1, x + d.a + 1, y + 3, z + d.a + 1))) {
                    double dx = v.getX() - x, dz = v.getZ() - z, hd = Math.sqrt(dx * dx + dz * dz);
                    // the first step is a disc, the rest a spreading ring (0.198 began the ring a third of the way out: in under the beast was safe)
                    if ((step > 1 || hd > r1 + 1.4) && Math.abs(hd - r1) > 1.4 + v.getBbWidth() * 0.5 || v.getY() > y + 2.5 || hit.contains(v.getUUID())) continue;
                    hit.add(v.getUUID());
                    strike(owner, v, d, hd < 0.1 ? 0 : dx / hd, hd < 0.1 ? 0 : dz / hd, 0.7, 0.5);   // thrown up and out: a jump clears it
                }
                return --life > 0;
            }
            level.sendParticles(d.fx, x, y + 0.4, z, 30, rad * 0.4, 0.6, rad * 0.4, 0.12);
            level.sendParticles(ParticleTypes.POOF, x, y + 0.2, z, 12, rad * 0.5, 0.1, rad * 0.5, 0.05);
            int tint = com.groid.cinematics.added.beast.fx.Cfx.tint(level, d.fx);
            com.groid.cinematics.added.beast.fx.Cfx.spawn(level, com.groid.cinematics.added.beast.fx.Cfx.Kind.RING, new Vec3(x, y, z), tint, (float) rad * 2.2F, 0);
            com.groid.cinematics.added.beast.fx.Cfx.spawn(level, com.groid.cinematics.added.beast.fx.Cfx.Kind.PUFF, new Vec3(x, y + 0.8, z), 0xD8D0C4, (float) Math.max(2.0, rad), 0);
            if (com.groid.cinematics.added.beast.fx.Cfx.thunder(d.fx))   // a lightning strike stands over it
                com.groid.cinematics.added.beast.fx.Cfx.spawn(level, com.groid.cinematics.added.beast.fx.Cfx.Kind.BOLT, new Vec3(x, y + rad * 1.2, z), tint, (float) rad * 2.4F, 0);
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
    /** GROID 0.254: work a move leaves for later ticks (a line of pillars marching out, a drag): runs on the level's tick. */
    private static final List<Object[]> LATER = new java.util.concurrent.CopyOnWriteArrayList<>();

    public static void later(ServerLevel level, int ticks, Runnable r) {
        LATER.add(new Object[] {level, level.getGameTime() + Math.max(1, ticks), r});
    }

    /** GROID 0.254: moves its body at {@code v} (blocks a tick, flat) for {@code ticks} ticks, from its own tick. Velocity set from a level task did not hold. */
    public static void push(Mob mob, Vec3 v, int ticks) {
        State s = STATES.computeIfAbsent(mob, k -> new State());
        s.pushV = v;
        s.pushLeft = ticks;
    }

    /** GROID 0.254: the middle of one of its zones as the rig poses it now (head, tail_tip, left_leg...), or null. */
    public static Vec3 zone(Mob mob, String name) {
        BeastParts bp = BeastParts.get(mob);
        if (bp == null) return null;
        for (var p : bp.parts())
            if (p instanceof BeastPart bpart && bpart.partName().contains(name)) return bpart.getBoundingBox().getCenter();
        return null;
    }

    public static void levelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.level.isClientSide()) return;
        for (Object[] t : LATER)
            if (t[0] == event.level && event.level.getGameTime() >= (Long) t[1]) {
                LATER.remove(t);
                try { ((Runnable) t[2]).run(); } catch (RuntimeException ex) { com.groid.cinematics.GroidCinematics.LOG.warn("[beast] a later move step failed", ex); }
            }
        shots.removeIf(s -> s.level == event.level && !s.tick());
        bursts.removeIf(b -> b.level == event.level && !b.tick());
    }
}
