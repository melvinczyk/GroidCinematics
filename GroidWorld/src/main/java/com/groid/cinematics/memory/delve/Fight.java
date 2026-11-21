package com.groid.cinematics.memory.delve;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * One fight in a delve room (docs/delve/FIGHTS.md): its {@link Goal}, its waves, the foes it made and what its elites' {@link Trait}s do. Every foe is
 * foretold for a moment where it will stand (soul fire rising) before it comes; quick foes come in through the doorways the player is far from, shooters
 * take the high ground; the next wave comes when a quarter of the last is left, not when the room is empty. {@link Delve} owns the run and asks it each tick
 * how it stands.
 */
final class Fight {
    /** What the fight needs from the run: Fragments and keys dropped where a foe fell, and a word to the player. */
    interface Host {
        void award(int n, Vec3 at);

        void key(Vec3 at);

        void say(ServerPlayer p, String s);
    }

    /** A boss's rule, on the door: what the run adds to the mod's own fight (docs/delve/OVERHAUL.md section 4). */
    enum BossRule {
        ATTENDED("Attended", "Calls foes at two thirds and one third."),
        WARDED("Warded", "Untouchable at each threshold until the wardstones are struck apart."),
        SCORCHED("Scorched", "Fire falls across the room; watch the rings."),
        RELENTLESS("Relentless", "Learns a new trait at each threshold."),
        SOFT_ENRAGE("Impatient", "After three minutes it hits harder every second."),
        LAST_STAND("Last Stand", "Below a tenth of its health it goes berserk.");

        final String label, desc;

        BossRule(String label, String desc) {
            this.label = label;
            this.desc = desc;
        }

        /** Aspects that undo each other: the enrage clock and the last stand both rewrite the boss's pace. */
        boolean clashes(List<BossRule> held) {
            return (this == SOFT_ENRAGE && held.contains(LAST_STAND)) || (this == LAST_STAND && held.contains(SOFT_ENRAGE));
        }
    }

    /** ROUND: an arena trial's round is won and the player must choose (claim, or fight on). */
    enum Status { RUNNING, ROUND, DONE }

    /** Where a foe came from: only a wave's foes drop Fragments (the rest are endless, or part of another). */
    private enum From { WAVE, NEST, CALL, SPLIT, ESCORT, BOSS }

    private static final int WARN = 30, GAP = 60, TRIAL_ROUNDS = 3;

    private record Incoming(Director.Spawn s, BlockPos at, int due, From from, int nest) {}

    private static final class Foe {
        final UUID id;
        final Director.Spawn s;
        final From from;
        final int nest;
        final Mob mob;
        Vec3 seen;
        final int[] next = new int[Trait.values().length];
        int blinkAt = -1, pullAt = -1, chargeAt = -1, reflectUntil = -1, idleSince;
        boolean called, glowing;
        @Nullable Vec3 blinkTo, chargeTo;
        final List<Trait> traits;

        Foe(Mob mob, Director.Spawn s, From from, int nest) {
            this.id = mob.getUUID();
            this.mob = mob;
            this.s = s;
            this.from = from;
            this.nest = nest;
            this.seen = mob.position();
            this.traits = new ArrayList<>(s.traits());
        }
    }

    /** A Ritual's circle: charged by standing in it, it decays when you leave. */
    private static final class Circle {
        final BlockPos pos;
        float charge;
        boolean done;

        Circle(BlockPos pos) {
            this.pos = pos;
        }
    }

    private static final class Nest {
        final BlockPos pos;
        final List<BlockPos> around;
        final int max;
        int hp, next, hitAt = -99;
        @Nullable Entity label;

        Nest(BlockPos pos, List<BlockPos> around, int hp, int next) {
            this.pos = pos;
            this.around = around;
            this.max = this.hp = hp;
            this.next = next;
        }
    }

    private enum Zk { FIRE, BLAST, ROOT, LINE, RING }

    /** A patch of ground that hurts: burning ground (live at once), a mortar blast or a jailer's root (each goes off once, at {@code arm}). */
    private record Zone(Zk k, Vec3 at, double r, int arm, int until, @Nullable Mob by, float dmg, @Nullable Vec3 to) {
        Zone(Zk k, Vec3 at, double r, int arm, int until, @Nullable Mob by, float dmg) {
            this(k, at, r, arm, until, by, dmg, null);
        }
    }

    private static final int SURGE_CHARGE = 360;
    private static final int RITUAL_CHARGE = 180, STALE_GLOW = 600, STALE_PULL = 1200, STALE_GONE = 2400;

    private final ServerLevel level;
    private final Floor.Chamber c;
    private final Theme theme;
    private final Director director;
    private final int depth;
    private final boolean unquiet;
    private final RoomKind kind;
    private final RandomSource r;
    private final Host host;
    final Goal goal;

    private final Map<UUID, Foe> foes = new LinkedHashMap<>();
    private final List<Incoming> incoming = new ArrayList<>();
    private final Deque<List<Director.Spawn>> waves = new ArrayDeque<>();
    private final List<Nest> nests = new ArrayList<>();
    private final List<Zone> zones = new ArrayList<>();
    @Nullable private RoomEvents events;
    private int t, start, waveNo, lastSize, lastRelease = -999, round = 1, nextEscort;
    private boolean leaderDown, cracked, broke;
    // Hold, Ritual, Ward and bosses (docs/delve/OVERHAUL.md section 4)
    private final List<Circle> circles = new ArrayList<>();
    private final Set<Zone> ringHit = new HashSet<>();
    private int endsAt, nextPress;
    /** The Defend goal's pylon ({@link Pylon}). */
    @Nullable private Pylon pylon;
    private boolean wardFell, bossDone;
    @Nullable private Foe boss;
    private List<BossRule> rules = List.of();
    private int phase, bossGoneFor;
    /** A variant's own fight (docs/delve/ENCOUNTERS.md): its moves, phases, ward and bar. */
    @Nullable private BossKit kit;
    /** The set's look (docs/delve/ENCOUNTERS.md): every telegraph, burst and patch of bad ground in its fights is drawn in it. */
    private Element fx = Element.PLAIN;
    boolean struck;

    /**
     * A fight's set piece (docs/delve/FIGHTS.md, "Set pieces", 2026-11-12), chosen from the room's shape so the room itself is part of the fight:
     * <ul>
     * <li>{@code CROSSFIRE}: a room with balconies; extra shooters take the high ground while the rest press on the floor.</li>
     * <li>{@code PINCER}: a room of two or more doors; every wave comes in through the doors, from both sides at once.</li>
     * <li>{@code HORDE}: a great floor; a flood of the set's cheapest foes all at once (a horn calls it).</li>
     * <li>{@code GAUNTLET}: a long room; each wave stands further along it, between the player and the far door.</li>
     * </ul>
     */
    enum Piece { NONE, CROSSFIRE, PINCER, HORDE, GAUNTLET }

    Piece piece = Piece.NONE;

    /**
     * A twist (2026-11-14, the owner: fights lack challenge): a turn in an ordinary fight room, drawn when it begins (six in ten from the second floor, three in ten before).
     * BLOODLUST: when half the room has fallen, the rest rage (fast, hard-hitting) for twelve seconds; LAST_STAND: the final foes of the room fight desperately
     * (fast, hard-hitting, glowing) instead of being a clean-up; SIEGE: when the room is nearly won (two foes left) a second, smaller pack is called in.
     */
    enum Twist { NONE, BLOODLUST, LAST_STAND, SIEGE }

    Twist twist = Twist.NONE;
    private boolean twisted;
    /** The gauntlet's axis: the far end, and the near end where the player came in. */
    @Nullable private BlockPos farEnd, nearEnd;

    Fight(ServerLevel level, Floor.Chamber c, Goal goal, Theme theme, Director director, int depth, boolean unquiet, RoomKind kind, int delay, RandomSource r, Host host, ServerPlayer p) {
        this.level = level;
        this.bonds = new Bonds.Run(level, theme, this::adopt);
        this.c = c;
        this.theme = theme;
        this.director = director;
        this.depth = depth;
        this.unquiet = unquiet;
        this.kind = kind;
        this.r = r;
        this.host = host;
        this.start = delay;
        Goal g = goal;
        if (g == Goal.NEST && !placeNests(p)) g = Goal.PURGE;                                      // nowhere for nests: a plain fight
        this.goal = g;
        events = c.events.isEmpty() ? null : new RoomEvents(level, c, r);
        director.room = Director.sizeOf(c.low.size(), c.high.size());
        director.cells = c.low.size() + c.high.size();
        fx = Encounters.element(Encounters.roster(theme.id()).element());
        if ((kind == RoomKind.COMBAT || kind == RoomKind.ELITE || kind == RoomKind.AMBUSH) && (g == Goal.PURGE || g == Goal.HUNT || g == Goal.HOLD || g == Goal.NEST) && r.nextInt(10) < (depth >= 6 ? 6 : 3))
            twist = Twist.values()[1 + r.nextInt(3)];
        String force = System.getenv("GROID_TWIST");                                                  // dev: force a twist on every ordinary fight
        if (force != null && (kind == RoomKind.COMBAT || kind == RoomKind.ELITE || kind == RoomKind.AMBUSH)) twist = Twist.valueOf(force);
        if (twist != Twist.NONE) log("twist {}", twist);
        log("{} in {} ({} cells, {} entries): {} nests", g, c.piece == null ? "?" : c.piece.id(), c.low.size() + c.high.size(), c.entries.size(), nests.size());
        switch (g) {
            case PURGE -> waves.addAll(director.purge(theme, depth, kind == RoomKind.ELITE, kind == RoomKind.GUARDIAN, unquiet, 1, r));
            case TRIAL -> waves.addAll(director.purge(theme, depth, false, false, unquiet, 1, r));
            case HUNT -> waves.add(director.hunt(theme, depth, unquiet, r));
            case NEST -> {
                List<Director.Spawn> first = director.escorts(theme, depth, Director.budget(depth, unquiet) * 0.4, r);
                if (!first.isEmpty()) waves.add(first);
            }
            case HOLD -> {
                endsAt = delay + 800 + r.nextInt(400);
                waves.addAll(director.purge(theme, depth, false, false, unquiet, 0.8, r));
            }
            case RITUAL -> {
                for (BlockPos b : openSpots(p, 2 + (c.low.size() + c.high.size()) / 400, 7, 100)) circles.add(new Circle(b));
                waves.addAll(director.purge(theme, depth, false, false, unquiet, 0.6, r));
            }
            case SURGE -> {
                List<BlockPos> spots = openSpots(p, 1, 6, 0);
                circles.add(new Circle(spots.isEmpty() ? c.center : spots.get(0)));
                waves.addAll(director.purge(theme, depth, false, false, unquiet, 0.7, r));
            }
            case WARD -> {
                endsAt = delay + 900;
                List<BlockPos> spots = openSpots(p, 1, 6, 0);
                pylon = new Pylon(level, spots.isEmpty() ? c.center : spots.get(0), Encounters.element(Encounters.roster(theme.id()).element()), p);
                waves.addAll(director.purge(theme, depth, false, false, unquiet, 0.7, r));
            }
            case BOSS -> { }
        }
        if ((g == Goal.PURGE || g == Goal.HOLD) && (kind == RoomKind.COMBAT || kind == RoomKind.ELITE)) setPiece(p);
        if (kind == RoomKind.AMBUSH && waves.size() > 1) {                                          // an ambush is sprung all at once, from every side
            List<Director.Spawn> all = new ArrayList<>();
            for (List<Director.Spawn> w : waves) all.addAll(w);
            waves.clear();
            waves.add(all);
        }
        // the squad and its leader show themselves: no line over the hotbar (docs/delve/GRAND_ROOMS.md, "Text")
    }

    /** A foe a bond made (a raised one) joins the fight's count, so the room is not won while it stands. */
    private void adopt(Mob m) {
        Director.Spawn s = new Director.Spawn(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(m.getType()), Theme.Role.MELEE, Director.Variant.NONE, List.of(), false, false, false);
        Foe made = new Foe(m, s, From.WAVE, -1);
        made.idleSince = t;
        foes.put(m.getUUID(), made);
    }

    /** Chooses and stages the room's set piece (see {@link Piece}). */
    private void setPiece(ServerPlayer p) {
        net.minecraft.world.level.levelgen.structure.BoundingBox b = c.box();
        int lx = b.getXSpan(), lz = b.getZSpan();
        int cells = c.low.size() + c.high.size();
        List<Piece> fits = new ArrayList<>();
        if (c.high.size() >= 30) fits.add(Piece.CROSSFIRE);
        if (c.entries.size() >= 2) fits.add(Piece.PINCER);
        if (cells >= Plan.ARENA) fits.add(Piece.HORDE);
        if (Math.max(lx, lz) >= 2.2 * Math.min(lx, lz) && Math.max(lx, lz) >= 24) fits.add(Piece.GAUNTLET);
        if (fits.isEmpty() || r.nextInt(100) < 30) return;                                         // some fights are just a fight
        piece = fits.get(r.nextInt(fits.size()));
        switch (piece) {
            case CROSSFIRE -> {
                List<Director.Spawn> w = waves.isEmpty() ? new ArrayList<>() : waves.peekFirst();
                for (int i = 0, n = 2 + r.nextInt(2) + depth / 6; i < n; i++) {
                    Director.Spawn s = director.ofRole(theme, depth, Theme.Role.RANGED, r);
                    if (s != null) w.add(s);
                }
                if (waves.isEmpty() && !w.isEmpty()) waves.add(w);
            }
            case HORDE -> {
                List<Director.Spawn> flood = new ArrayList<>();
                for (int i = 0, n = 6 + r.nextInt(4) + depth / 3; i < n; i++) {
                    Director.Spawn s = director.one(theme, depth, 3, r);
                    if (s != null) flood.add(s);
                }
                if (!flood.isEmpty()) waves.add(flood);
                level.playSound(null, c.center, SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 2f, 1.2f);
            }
            case GAUNTLET -> {
                boolean alongX = lx >= lz;
                BlockPos lo = alongX ? new BlockPos(b.minX() + 3, c.center.getY(), c.center.getZ()) : new BlockPos(c.center.getX(), c.center.getY(), b.minZ() + 3);
                BlockPos hi = alongX ? new BlockPos(b.maxX() - 3, c.center.getY(), c.center.getZ()) : new BlockPos(c.center.getX(), c.center.getY(), b.maxZ() - 3);
                boolean nearLo = p.blockPosition().distSqr(lo) <= p.blockPosition().distSqr(hi);
                nearEnd = nearLo ? lo : hi;
                farEnd = nearLo ? hi : lo;
            }
            default -> { }
        }
        log("set piece {}", piece);
    }

    /** A boss fight: the mod's boss, its traits and the run's rules. {@link Delve} still decides when the boss is dead. */
    static Fight boss(ServerLevel level, Floor.Chamber c, Theme theme, Director director, int depth, boolean unquiet, RandomSource r, Host host, ServerPlayer p, Mob mob, List<BossRule> rules, int traits) {
        Fight f = new Fight(level, c, Goal.BOSS, theme, director, depth, unquiet, c.kind, 0, r, host, p);
        List<Trait> ts = new ArrayList<>(Director.traits(traits + 1, true, r));
        ts.remove(Trait.SPLITTING);
        ts.remove(Trait.SUMMONER);                                                                   // a boss's adds are its rule's business
        while (ts.size() > traits) ts.remove(ts.size() - 1);
        Director.Spawn s = new Director.Spawn(ForgeRegistries.ENTITY_TYPES.getKey(mob.getType()), Theme.Role.BRUTE, Director.Variant.NONE, ts, true, true, false);
        f.boss = new Foe(mob, s, From.BOSS, -1);
        f.foes.put(mob.getUUID(), f.boss);
        f.rules = rules;
        return f;
    }

    /**
     * A variant's fight (a miniboss, a guardian, an optional boss, the last boss): the mob already made, its {@link BossKit} on top, {@code strength} its
     * health share (an optional boss is a little lighter), {@code escort} a share of a fight's budget that comes in with it.
     */
    static Fight variant(ServerLevel level, Floor.Chamber c, Theme theme, Director director, int depth, boolean unquiet, RandomSource r, Host host, ServerPlayer p, Mob mob,
                         Encounters.Variant v, double strength, List<BossRule> rules, double escort) {
        if (mob instanceof com.groid.cinematics.added.lab.entity.mobs.dungeon_guardian.DungeonGuardianEntity g) g.setProfile(theme.id());   // its set's colours and attacks
        Fight f = boss(level, c, theme, director, depth, unquiet, r, host, p, mob, rules, 0);
        f.kit = new BossKit(level, c, mob, v, depth, r, f.kitHost(), p, strength, director.boost());
        Norm.fight(mob, Norm.stats(c.kind, v, Encounters.form(v.element(), c.form), depth, director.boost(), unquiet, c.lenMult));   // docs/delve/FIGHTS.md
        if (escort > 0) {
            List<Director.Spawn> first = director.escorts(theme, depth, Director.budget(depth, unquiet) * escort, r);
            if (!first.isEmpty()) f.waves.add(first);
            f.start = 30;
        }
        return f;
    }

    private BossKit.Host kitHost() {
        return new BossKit.Host() {
            @Override
            public void adds(int n, BlockPos near) {
                List<BlockPos> close = new ArrayList<>();
                for (BlockPos q : c.low) if (q.distSqr(near) <= 64 && q.distSqr(near) >= 9) close.add(q);
                List<ResourceLocation> own = kit == null ? List.of() : kit.v.adds();
                for (int i = 0; i < n; i++) {
                    Director.Spawn s = !own.isEmpty() ? new Director.Spawn(own.get(r.nextInt(own.size())), Theme.Role.MELEE, Director.Variant.NONE, List.of(), false, false, false)
                            : director.one(theme, depth, 5, r);
                    if (s == null) continue;
                    BlockPos at = close.isEmpty() ? near : close.get(r.nextInt(close.size()));
                    foretell(s, at, t + WARN, From.CALL, -1);
                }
            }

            @Override
            public void say(ServerPlayer p, String s) {
                host.say(p, s);
            }
        };
    }

    /** {@code n} open floor spots, well apart and away from the player. */
    private List<BlockPos> openSpots(ServerPlayer p, int n, int minFromPlayer, int apartSq) {
        Set<BlockPos> floor = new HashSet<>(c.low);
        List<BlockPos> cells = new ArrayList<>(c.low);
        Collections.shuffle(cells, new java.util.Random(r.nextLong()));
        List<BlockPos> out = new ArrayList<>();
        for (BlockPos b : cells) {
            if (out.size() >= n) break;
            if (b.distSqr(p.blockPosition()) < minFromPlayer * minFromPlayer) continue;
            int open = 0;
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) if (floor.contains(b.offset(dx, 0, dz))) open++;
            if (open < 8) continue;
            boolean ok = true;
            for (BlockPos q : out) if (q.distSqr(b) < apartSq) ok = false;
            if (ok) out.add(b);
        }
        if (out.isEmpty() && !cells.isEmpty()) out.add(cells.get(0));
        return out;
    }

    private void label(Entity e, String text, net.minecraft.ChatFormatting col) {
        CompoundTag tag = new CompoundTag();
        e.saveWithoutId(tag);
        tag.putString("text", net.minecraft.network.chat.Component.Serializer.toJson(net.minecraft.network.chat.Component.literal(text).withStyle(col)));
        e.load(tag);
    }

    /** The pylon fell: the room pays nothing. */
    boolean spoiled() {
        return wardFell;
    }

    /** Ticks since the first foes were due: for a Swift bounty. */
    int elapsed() {
        return t - start;
    }

    /** What a Swift bounty allows: more time for a longer fight. */
    int swiftLimit() {
        return switch (goal) {
            case HOLD, WARD -> Integer.MAX_VALUE;
            default -> 20 * (30 + 8 * Math.max(1, waveNo));
        };
    }

    /** The Dread's hunter, come for the player (docs/delve/OVERHAUL.md section 4). */
    void hunter(ServerPlayer p) {
        Director.Spawn s = director.hunter(theme, depth, r);
        foretell(s, place(s, p, new HashSet<>()), t + WARN, From.CALL, -1);
    }

    /** Dev: the fight's doings in the log ({@code -Pautoshot=delvefight} sets it). */
    private static void log(String f, Object... a) {
        if (Boolean.getBoolean("groidcine.fightlog") || System.getenv("GROID_TWIST") != null) GroidCinematics.LOG.info("[delve-fight] " + f, a);
    }

    int round() {
        return round;
    }

    boolean lastRound() {
        return round >= TRIAL_ROUNDS;
    }

    /** Foes standing and coming. */
    int alive() {
        return foes.size() + incoming.size();
    }

    /** What the HUD shows for the fight: its goal, and what is left of it. */
    String label() {
        return switch (goal) {
            case PURGE -> kind.label;
            case NEST -> "Spawners " + nestsLeft() + "/" + nests.size();
            case HUNT -> "Champion";
            case TRIAL -> "Arena " + round + "/" + TRIAL_ROUNDS;
            case HOLD -> "Survive " + Math.max(0, (endsAt - t + 19) / 20) + "s";
            case RITUAL -> {
                int left = 0;
                float best = 0;
                for (Circle x : circles) if (!x.done) {
                    left++;
                    best = Math.max(best, x.charge);
                }
                yield "Capture " + left + " " + Math.round(best * 100 / RITUAL_CHARGE) + "%";
            }
            case SURGE -> "Endure " + (circles.isEmpty() ? 100 : Math.round(circles.get(0).charge * 100 / SURGE_CHARGE)) + "%";
            case WARD -> wardFell ? "Pylon lost: finish them" : "Defend " + (pylon == null ? 0 : pylon.percent()) + "% " + Math.max(0, (endsAt - t + 19) / 20) + "s";
            case BOSS -> kit != null ? kit.label() : rules.isEmpty() ? "Boss" : rules.get(0).label + " boss";
        };
    }

    // ---- the tick ----

    Status tick(ServerPlayer p) {
        t++;
        if (events != null) events.tick();
        arrive(p);
        if (t % 4 == 0) {
            scan(p);
            twists(p);
        }
        traits(p);
        zones(p);
        switch (goal) {
            case NEST -> nests(p);
            case HUNT -> escorts(p);
            case HOLD -> {
                if (t >= start) press(p, 120);
                if (t >= endsAt && !bossDone) {
                    bossDone = true;
                    level.playSound(null, p.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 1f, 0.7f);
                    waves.clear();
                    incoming.clear();
                    for (Foe f : new ArrayList<>(foes.values())) crumble(f);
                }
            }
            case RITUAL -> {
                ritual(p);
                if (t >= start) press(p, 150);
            }
            case SURGE -> {
                surge(p);
                if (t >= start) press(p, 140);
            }
            case WARD -> {
                if (pylon != null && !wardFell && t >= start && t < endsAt) {
                    Map<Mob, Theme.Role> all = new java.util.HashMap<>();
                    for (Foe f : foes.values()) all.put(f.mob, f.s.role());
                    if (pylon.tick(p, all, endsAt - t)) {                                              // it fell: no more foes come, the rest is a plain fight that pays nothing
                        wardFell = true;
                        waves.clear();
                        host.say(p, "Pylon lost");
                    }
                }
                if (!wardFell && t >= start && t < endsAt) press(p, 130);
                if (!wardFell && t >= endsAt && !bossDone) {
                    bossDone = true;
                    level.playSound(null, p.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1f, 1f);
                    waves.clear();
                    incoming.clear();
                    for (Foe f : new ArrayList<>(foes.values())) crumble(f);
                }
            }
            case BOSS -> {
                if (kit != null) kit.tick(p);
                bossRules(p);
                if (kind != RoomKind.BOSS && (boss == null || !boss.mob.isAlive())) bossGoneFor++;
                else bossGoneFor = 0;
                if (bossGoneFor == 1) {                                                             // its aid dies with it
                    incoming.clear();
                    waves.clear();
                    for (Foe f : new ArrayList<>(foes.values())) if (f != boss) crumble(f);
                }
            }
            default -> { }
        }
        if (t % 10 == 0) knacks(p);
        if (!waves.isEmpty() && t >= start && t - lastRelease >= GAP && incoming.isEmpty() && (waveNo == 0 || foes.size() <= lastSize / 4)) release(p);
        if ((goal == Goal.RITUAL || goal == Goal.SURGE) && circlesLeft() == 0) {
            if (!bossDone) {
                bossDone = true;
                level.playSound(null, p.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1f, 1f);
                waves.clear();
                incoming.clear();
                for (Foe f : new ArrayList<>(foes.values())) crumble(f);
            }
            return Status.DONE;
        }
        if (goal == Goal.BOSS) return kind != RoomKind.BOSS && bossGoneFor >= 40 ? Status.DONE : Status.RUNNING;
        if (goal == Goal.WARD && wardFell) return incoming.isEmpty() && foes.isEmpty() && waves.isEmpty() ? Status.DONE : Status.RUNNING;
        if (goal == Goal.HOLD || goal == Goal.WARD) return bossDone && incoming.isEmpty() ? Status.DONE : Status.RUNNING;
        if (!incoming.isEmpty() || !foes.isEmpty() || !waves.isEmpty()) return Status.RUNNING;
        return switch (goal) {
            case PURGE -> Status.DONE;
            case NEST -> nestsLeft() == 0 ? Status.DONE : Status.RUNNING;
            case HUNT -> leaderDown || waveNo > 0 ? Status.DONE : Status.RUNNING;
            case TRIAL -> {
                if (events != null) {
                    events.end();
                    events = null;
                }
                yield Status.ROUND;
            }
            case HOLD -> bossDone ? Status.DONE : Status.RUNNING;
            case WARD -> bossDone ? Status.DONE : Status.RUNNING;
            case RITUAL, SURGE -> circlesLeft() == 0 ? Status.DONE : Status.RUNNING;
            case BOSS -> Status.RUNNING;
        };
    }

    /** An arena trial goes on: the next round, harder (its last with an elite). */
    void nextRound(ServerPlayer p) {
        round++;
        waves.addAll(director.purge(theme, depth, round >= TRIAL_ROUNDS, false, unquiet, 1 + 0.35 * (round - 1), r));
        waveNo = 0;
        start = t + 40;
        lastRelease = -999;
        events = c.events.isEmpty() ? null : new RoomEvents(level, c, r);
        host.say(p, "Round " + round + ".");
        level.playSound(null, c.center, SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 0.6f, 1.2f);
    }

    /** The fight is over or the floor is going: the room's events put back, the nests gone, the burning ground cold. */
    void end() {
        bonds.end();
        if (kit != null) kit.end();
        if (events != null) events.end();
        events = null;
        for (Nest n : nests) {
            if (level.getBlockState(n.pos).is(Blocks.SPAWNER)) level.setBlock(n.pos, Blocks.AIR.defaultBlockState(), 3);
            if (n.label != null) n.label.discard();
            n.label = null;
        }
        zones.clear();
        incoming.clear();
        for (Foe f : foes.values()) {
            f.mob.removeTag(Spawner.WARDED);
            f.mob.removeTag(Spawner.REFLECT);
            f.mob.removeTag(Spawner.ANCHORED);
        }
        if (pylon != null) pylon.end();
    }

    /** Dev: every foe gone at once, the waves and nests with them. */
    void skip() {
        for (Foe f : foes.values()) f.mob.discard();
        foes.clear();
        incoming.clear();
        waves.clear();
        for (Nest n : nests) n.hp = 0;
        for (Circle x : circles) x.done = true;
        leaderDown = true;
        bossDone = true;
        end();
    }

    // ---- waves ----

    private void release(ServerPlayer p) {
        List<Director.Spawn> w = waves.poll();
        waveNo++;
        lastSize = w.size();
        lastRelease = t;
        Set<BlockPos> taken = new HashSet<>();
        for (int i = 0; i < w.size(); i++) foretell(w.get(i), place(w.get(i), p, taken), t + WARN + i * 3, From.WAVE, -1);
        if (events != null) events.wave(waveNo);
        log("wave {}: {} ({} standing)", waveNo, w.stream().map(x -> x.entity().getPath() + (x.traits().isEmpty() ? "" : x.traits().toString())).toList(), foes.size());
        if (waveNo > 1) level.playSound(null, c.center, SoundEvents.WITHER_AMBIENT, SoundSource.HOSTILE, 0.35f, 1.6f);
    }

    private int rageUntil, peak;
    private final Bonds.Run bonds;

    /** The wave's foes rage for {@code ticks}: quick, hard-hitting, an angry fume over them and a roar to tell it (twists() carries it to foes still arriving). */
    private void rage(int ticks) {
        rageUntil = t + ticks;
        level.playSound(null, c.center, SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 1.2f, 0.8f);
    }

    /** The twists that watch the fight as it runs. */
    private void twists(ServerPlayer p) {
        peak = Math.max(peak, foes.size());
        List<Mob> standing = new ArrayList<>();
        for (Foe f : foes.values()) if (f.mob.isAlive()) standing.add(f.mob);
        bonds.tick(standing, p, t);
        if (twist == Twist.BLOODLUST && !twisted && peak >= 4 && foes.size() >= 2 && foes.size() * 2 <= peak) {   // half the room has fallen: the rest rage
            twisted = true;
            rage(240);
        }
        if (t < rageUntil) {
            int amp = depth >= 12 ? 1 : 0, left = rageUntil - t;
            for (Foe f : foes.values()) {
                if (f.mob.hasEffect(MobEffects.DAMAGE_BOOST)) continue;
                f.mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, left, amp, false, false));
                f.mob.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, left, amp, false, false));
                level.sendParticles(ParticleTypes.ANGRY_VILLAGER, f.mob.getX(), f.mob.getY() + f.mob.getBbHeight() + 0.3, f.mob.getZ(), 4, 0.3, 0.2, 0.3, 0);
            }
        }
        if (twist == Twist.LAST_STAND && !twisted && peak >= 4 && waves.isEmpty() && incoming.isEmpty() && !foes.isEmpty() && foes.size() <= 2) {
            twisted = true;
            for (Foe f : foes.values()) {
                f.mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600, 1, false, false));
                f.mob.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 600, 1, false, false));
                f.mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, 600, 0, false, false));
            }
            level.playSound(null, c.center, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 0.5f, 1.8f);
        }
        if (twist == Twist.SIEGE && !twisted && peak >= 4 && waves.isEmpty() && incoming.isEmpty() && !foes.isEmpty() && foes.size() <= 2) {
            twisted = true;                                                                              // the room is nearly won: a second pack comes in
            waves.addAll(director.purge(theme, depth, false, false, unquiet, 0.5, r));
            level.playSound(null, c.center, SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 1.5f, 1f);
        }
    }

    private void foretell(Director.Spawn s, BlockPos at, int due, From from, int nest) {
        incoming.add(new Incoming(s, at, due, from, nest));
        level.playSound(null, at, SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 1.2f, 0.7f + r.nextFloat() * 0.3f);
    }

    /** Foretold foes: soul fire rises where they will stand, then they come. */
    private void arrive(ServerPlayer p) {
        for (Iterator<Incoming> it = incoming.iterator(); it.hasNext(); ) {
            Incoming in = it.next();
            if (t < in.due()) {
                if (t % 3 == 0) {
                    double h = 1 - (in.due() - t) / (double) WARN;
                    level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, in.at().getX() + 0.5, in.at().getY() + 0.1 + h * 1.6, in.at().getZ() + 0.5, 3, 0.25, 0.1, 0.25, 0.01);
                }
                continue;
            }
            it.remove();
            Mob m = Spawner.spawn(level, in.at(), in.s(), depth, c.mutator, unquiet, p, director.boost());
            if (m == null) {
                if (in.s().leader()) leaderDown = true;                                     // the marked one could not be made: the hunt ends with its escort
                continue;
            }
            if (in.from() == From.SPLIT) m.setHealth(m.getMaxHealth() * 0.5f);
            Foe made = new Foe(m, in.s(), in.from(), in.nest());
            made.idleSince = t;
            foes.put(m.getUUID(), made);
            level.sendParticles(ParticleTypes.SOUL, in.at().getX() + 0.5, in.at().getY() + 1, in.at().getZ() + 0.5, 10, 0.3, 0.6, 0.3, 0.03);
        }
    }

    /** Where a foe stands: shooters up high, quick ones through a far doorway (after the first wave), the room's own markers, else open floor away from the player. */
    private BlockPos place(Director.Spawn s, ServerPlayer p, Set<BlockPos> taken) {
        BlockPos me = p.blockPosition();
        if (piece == Piece.GAUNTLET && farEnd != null && nearEnd != null && !s.elite() && !c.low.isEmpty()) {           // each wave further along the hall, ahead of the player
            double along = Math.min(1, 0.35 + 0.25 * waveNo);
            BlockPos aim = new BlockPos((int) Mth.lerp(along, nearEnd.getX(), farEnd.getX()), nearEnd.getY(), (int) Mth.lerp(along, nearEnd.getZ(), farEnd.getZ()));
            BlockPos best = null;
            for (int i = 0; i < 24; i++) {
                BlockPos b = c.low.get(r.nextInt(c.low.size()));
                if (taken.contains(b) || b.distSqr(me) < 36) continue;
                if (best == null || b.distSqr(aim) < best.distSqr(aim)) best = b;
            }
            if (best != null) {
                taken.add(best);
                return best;
            }
        }
        if (piece == Piece.PINCER && !s.elite() && s.role() != Theme.Role.RANGED && !c.entries.isEmpty()) {   // through the doors, all sides at once
            List<Integer> doors = new ArrayList<>(c.entries.keySet());
            int d = doors.get(taken.size() % doors.size());
            BlockPos b = pick(c.entries.get(d), me, 16, taken);
            if (b != null) return b;
        }
        boolean shooter = s.role() == Theme.Role.RANGED || s.role() == Theme.Role.SUPPORT;
        if (shooter && !c.high.isEmpty()) {
            BlockPos b = pick(c.high, me, 16, taken);
            if (b != null) return b;
        }
        if (!shooter && !s.elite() && (waveNo > 1 && r.nextInt(2) == 0 || kind == RoomKind.AMBUSH)) {
            List<Integer> doors = new ArrayList<>();
            for (var e : c.entries.entrySet()) if (c.at.door(e.getKey()).distSqr(me) >= 100 && !e.getValue().isEmpty()) doors.add(e.getKey());
            if (!doors.isEmpty()) {
                BlockPos b = pick(c.entries.get(doors.get(r.nextInt(doors.size()))), me, 25, taken);
                if (b != null) return b;
            }
        }
        if (!c.markers.isEmpty()) {
            BlockPos b = pick(c.markers, me, 25, taken);
            if (b != null) return b;
        }
        BlockPos b = pick(c.low, me, 36, taken);
        if (b == null) b = pick(c.low, me, 0, taken);
        if (b == null) b = c.center;
        taken.add(b);
        return b;
    }

    @Nullable
    private BlockPos pick(List<BlockPos> from, BlockPos me, int minSq, Set<BlockPos> taken) {
        if (from.isEmpty()) return null;
        for (int i = 0; i < 16; i++) {
            BlockPos b = from.get(r.nextInt(from.size()));
            if (b.distSqr(me) < minSq || taken.contains(b)) continue;
            taken.add(b);
            return b;
        }
        return null;
    }

    // ---- the foes ----

    private void scan(ServerPlayer p) {
        int fall = c.box().minY() - 8;
        List<Foe> lost = new ArrayList<>();
        List<Boolean> killed = new ArrayList<>();
        for (Iterator<Foe> it = foes.values().iterator(); it.hasNext(); ) {
            Foe f = it.next();
            Entity e = level.getEntity(f.id);
            if (e != null && e.isAlive() && e.getY() >= fall) {
                f.seen = e.position();
                if (t % 40 == 0 && e instanceof Mob m && m.getTarget() == null && !raiding(f)) m.setTarget(p);
                if (f == boss) {
                    if (e instanceof Mob m && (m.hurtTime > 0 || m.distanceToSqr(p) < 400)) f.idleSince = t;
                    else if (t - f.idleSince >= STALE_PULL && !c.low.isEmpty()) {                       // a boss that cannot reach you comes to you: it is never removed, or waiting it out would pay
                        BlockPos near = pick(c.low, p.blockPosition(), 25, new HashSet<>());
                        if (near != null) e.teleportTo(near.getX() + 0.5, near.getY(), near.getZ() + 0.5);
                        f.idleSince = t;
                    }
                } else if (stale(f, p)) it.remove();
                continue;
            }
            killed.add(e == null || !e.isAlive());
            if (e != null && e.isAlive()) e.discard();                                              // fell out of the room
            it.remove();
            lost.add(f);
        }
        for (int i = 0; i < lost.size(); i++) gone(lost.get(i), killed.get(i), p);
    }

    /**
     * The stalemate breaker (docs/delve/OVERHAUL.md section 4): a foe neither hurt nor near the player for 30 s glows; at 60 s it is brought to the floor near the player; at 120 s it
     * crumbles. No room can hold a player forever. True when it is gone.
     */
    private boolean stale(Foe f, ServerPlayer p) {
        Mob m = f.mob;
        if (m.hurtTime > 0 || m.distanceToSqr(p) < 49) {
            f.idleSince = t;
            f.glowing = false;
            return false;
        }
        int idle = t - f.idleSince;
        if (idle >= STALE_GONE) {
            log("stale: {} crumbles", m.getType().getDescription().getString());
            if (f.s.leader()) leaderDown = true;
            Vec3 at = m.position();
            level.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y + 0.8, at.z, 12, 0.3, 0.5, 0.3, 0.02);
            m.discard();
            return true;
        }
        if (idle >= STALE_PULL && (idle - STALE_PULL) % 400 == 0) {
            BlockPos near = pick(c.low, p.blockPosition(), 16, new HashSet<>());
            if (near != null) {
                level.sendParticles(ParticleTypes.PORTAL, m.getX(), m.getY() + 1, m.getZ(), 20, 0.4, 0.8, 0.4, 0.3);
                m.teleportTo(near.getX() + 0.5, near.getY(), near.getZ() + 0.5);
                m.setTarget(p);
            }
        } else if (idle >= STALE_GLOW && !f.glowing) {
            f.glowing = true;
            m.addEffect(new MobEffectInstance(MobEffects.GLOWING, STALE_GONE, 0, false, false));
        }
        return false;
    }

    private void gone(Foe f, boolean killed, ServerPlayer p) {
        Vec3 at = f.seen;
        if (killed && f.s.variant() == Director.Variant.BOMBER) {
            zones.add(new Zone(Zk.BLAST, at, 3, t + 24, t + 25, null, 4 + depth * 0.5f));
            level.playSound(null, BlockPos.containing(at), SoundEvents.TNT_PRIMED, SoundSource.HOSTILE, 1.2f, 1.2f);
        }
        if (f.from == From.WAVE) {
            host.award(f.s.elite() ? 6 : 1, at);
            if (f.s.elite()) host.key(at);
        }
        if (killed && f.s.traits().contains(Trait.SPLITTING)) {
            Director.Spawn half = new Director.Spawn(f.s.entity(), f.s.role(), Director.Variant.NONE, List.of(), false, false, false);
            BlockPos b = BlockPos.containing(at);
            for (int i = 0; i < 2; i++) incoming.add(new Incoming(half, b, t + 8, From.SPLIT, -1));
            level.sendParticles(ParticleTypes.SCULK_SOUL, at.x, at.y + 1, at.z, 20, 0.5, 0.6, 0.5, 0.05);
            level.playSound(null, b, SoundEvents.SLIME_SQUISH, SoundSource.HOSTILE, 1.4f, 0.5f);
        }
        if (f.s.leader() && !leaderDown) {
            leaderDown = true;
            level.playSound(null, p.blockPosition(), SoundEvents.WITHER_DEATH, SoundSource.HOSTILE, 0.4f, 1.6f);
            log("leader down; {} crumble", foes.size());
            for (Foe o : new ArrayList<>(foes.values())) crumble(o);
            incoming.clear();
        }
    }

    /** A foe that dies with what made it (a nest, a hunt's leader): it falls to dust, and drops nothing. */
    private void crumble(Foe f) {
        foes.remove(f.id);
        if (!f.mob.isAlive()) return;
        Vec3 at = f.mob.position();
        level.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y + 0.8, at.z, 12, 0.3, 0.5, 0.3, 0.02);
        level.sendParticles(ParticleTypes.SOUL, at.x, at.y + 0.8, at.z, 6, 0.3, 0.5, 0.3, 0.04);
        level.playSound(null, f.mob.blockPosition(), SoundEvents.SOUL_SAND_BREAK, SoundSource.HOSTILE, 1f, 0.6f);
        f.mob.discard();
    }

    // ---- foes' knacks ----

    /** Every half second: what menders, anchors and callers do. Each shows itself, so the player can read who to kill first. */
    private void knacks(ServerPlayer p) {
        for (Foe o : foes.values()) o.mob.removeTag(Spawner.ANCHORED);
        for (Foe f : new ArrayList<>(foes.values())) {
            Mob m = f.mob;
            if (!m.isAlive()) continue;
            switch (f.s.variant()) {
                case MENDER -> {
                    if (t % 120 != 0) break;
                    for (Foe o : foes.values()) {
                        if (o == f || !o.mob.isAlive() || o.mob.distanceToSqr(m) > 64 || o.mob.getHealth() >= o.mob.getMaxHealth()) continue;
                        o.mob.heal(o.mob.getMaxHealth() * 0.15f);
                        line(m.position().add(0, m.getBbHeight() * 0.6, 0), o.mob.position().add(0, o.mob.getBbHeight() * 0.6, 0), ParticleTypes.HAPPY_VILLAGER);
                    }
                }
                case ANCHOR -> {
                    for (Foe o : foes.values()) {
                        if (o == f || !o.mob.isAlive() || o.mob.distanceToSqr(m) > 36) continue;
                        o.mob.addTag(Spawner.ANCHORED);
                        if (t % 40 == 0) line(m.position().add(0, m.getBbHeight() * 0.6, 0), o.mob.position().add(0, o.mob.getBbHeight() * 0.6, 0), ParticleTypes.ENCHANT);
                    }
                }
                case CONJURER -> {                                                                  // a summoner: one more foe every 12 s, three of its own at most
                    if (t % 240 != 0) break;
                    int own = 0;
                    for (Foe o : foes.values()) if (o.from == From.CALL && o.nest == -2 - f.mob.getId()) own++;
                    if (own >= 3) break;
                    Director.Spawn s = director.one(theme, depth, 3, r);
                    List<BlockPos> near = new ArrayList<>();
                    for (BlockPos q : c.low) if (q.distSqr(m.blockPosition()) <= 25 && q.distSqr(m.blockPosition()) >= 4) near.add(q);
                    if (s == null || near.isEmpty()) break;
                    BlockPos at = near.get(r.nextInt(near.size()));
                    incoming.add(new Incoming(s, at, t + 30, From.CALL, -2 - f.mob.getId()));
                    line(m.position().add(0, m.getBbHeight() * 0.7, 0), Vec3.atBottomCenterOf(at).add(0, 0.5, 0), fx.telegraph());
                    level.playSound(null, m.blockPosition(), fx.summon(), SoundSource.HOSTILE, 1f, 1.2f);
                }
                case HEXER -> {                                                                     // a disruptor: every 8 s a snare under you, a moment to step out
                    if (t % 160 != 80 || m.distanceToSqr(p) > 400 || !m.hasLineOfSight(p)) break;
                    zones.add(new Zone(Zk.ROOT, p.position(), 1.8, t + 25, t + 26, m, 0));
                    line(m.position().add(0, m.getBbHeight() * 0.7, 0), p.position().add(0, 0.2, 0), fx.telegraph());
                    level.playSound(null, p.blockPosition(), fx.charge(), SoundSource.HOSTILE, 1f, 1.4f);
                }
                case CALLER -> {
                    if (f.called || m.getHealth() >= m.getMaxHealth() * 0.5f) break;
                    f.called = true;
                    level.playSound(null, m.blockPosition(), SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 1f, 1.4f);
                    for (Foe o : foes.values()) if (o.mob.isAlive() && o.mob.distanceToSqr(m) < 100) o.mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 160, 1));
                }
                default -> { }
            }
        }
    }

    // ---- Hold, Ritual, Ward: foes keep coming ----

    /** A trickle of foes through the far doorways, every {@code gap} ticks, up to a cap. */
    private void press(ServerPlayer p, int gap) {
        if (t < nextPress || !waves.isEmpty()) return;
        nextPress = t + gap;
        if (alive() >= 6 + depth / 3 + (c.low.size() + c.high.size()) / 200) return;
        Set<BlockPos> taken = new HashSet<>();
        int saved = waveNo;
        waveNo = Math.max(2, waveNo);
        for (int i = 0; i < 2; i++) {
            Director.Spawn s = director.one(theme, depth, 5, r);
            if (s != null) foretell(s, place(s, p, taken), t + WARN, From.ESCORT, -1);
        }
        waveNo = saved;
    }

    private int circlesLeft() {
        int n = 0;
        for (Circle x : circles) if (!x.done) n++;
        return n;
    }

    private void ritual(ServerPlayer p) {
        for (Circle x : circles) {
            if (x.done) continue;
            double dx = p.getX() - (x.pos.getX() + 0.5), dz = p.getZ() - (x.pos.getZ() + 0.5);
            boolean in = dx * dx + dz * dz <= 12.25 && Math.abs(p.getY() - x.pos.getY()) < 3;
            x.charge = Mth.clamp(x.charge + (in ? 1f : -0.25f), 0, RITUAL_CHARGE);
            if (t % 4 == 0) {
                float share = x.charge / RITUAL_CHARGE;
                int points = 16;
                for (int k = 0; k < points; k++) {
                    double a = k * Math.PI * 2 / points + t * 0.03;
                    ParticleOptions kind = k / (float) points <= share ? ParticleTypes.END_ROD : ParticleTypes.SOUL_FIRE_FLAME;
                    level.sendParticles(kind, x.pos.getX() + 0.5 + Math.cos(a) * 3.5, x.pos.getY() + 0.15, x.pos.getZ() + 0.5 + Math.sin(a) * 3.5, 1, 0, 0, 0, 0);
                }
            }
            if (x.charge >= RITUAL_CHARGE) {
                x.done = true;
                level.playSound(null, x.pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1f, 1.4f);
                level.sendParticles(ParticleTypes.END_ROD, x.pos.getX() + 0.5, x.pos.getY() + 1, x.pos.getZ() + 0.5, 40, 1, 1, 1, 0.05);
                int left = circlesLeft();
                if (left > 0) host.say(p, left + " left");
                if (!cracked) {
                    cracked = true;
                    if (events != null) events.wave(2);
                }
            }
        }
    }

    /**
     * Endure (docs/delve/GRAND_ROOMS.md, "Hazard fights"): one circle in the set's own bad ground. Standing in it fills it and hurts, more with every wave
     * released; out of it the circle drains slowly. The ground's rise is shown by the haze climbing higher each wave, never by words.
     */
    private void surge(ServerPlayer p) {
        if (circles.isEmpty()) return;
        Circle x = circles.get(0);
        if (x.done) return;
        double dx = p.getX() - (x.pos.getX() + 0.5), dz = p.getZ() - (x.pos.getZ() + 0.5);
        boolean in = dx * dx + dz * dz <= 12.25 && Math.abs(p.getY() - x.pos.getY()) < 3;
        x.charge = Mth.clamp(x.charge + (in ? 1f : -0.4f), 0, SURGE_CHARGE);
        int rise = Math.max(0, waveNo - 1);
        if (t % 3 == 0) {
            float share = x.charge / SURGE_CHARGE;
            for (int k = 0; k < 20; k++) {
                double a = k * Math.PI * 2 / 20 - t * 0.02;
                level.sendParticles(k / 20f <= share ? ParticleTypes.END_ROD : fx.telegraph(), x.pos.getX() + 0.5 + Math.cos(a) * 3.5, x.pos.getY() + 0.15,
                        x.pos.getZ() + 0.5 + Math.sin(a) * 3.5, 1, 0, 0, 0, 0);
            }
            level.sendParticles(fx.linger(), x.pos.getX() + 0.5, x.pos.getY() + 0.3 + rise * 0.6, x.pos.getZ() + 0.5, 6 + rise * 4, 2, 0.3 + rise * 0.5, 2, 0.01);
        }
        if (t % 50 == 0) level.playSound(null, x.pos, fx.hazard(), SoundSource.BLOCKS, 0.5f + rise * 0.2f, 0.7f);
        if (in && t >= start && t % 20 == 0) {
            int amp = Math.min(2, rise);
            if (fx.effect() != null) p.addEffect(new MobEffectInstance(fx.effect(), 40, amp, false, true));
            else p.addEffect(new MobEffectInstance(MobEffects.POISON, 40, amp, false, true));
            if (fx.freeze() > 0) p.setTicksFrozen(Math.min(p.getTicksRequiredToFreeze() + 40, p.getTicksFrozen() + 10 + rise * 6));
            if (rise >= 2) p.hurt(level.damageSources().magic(), 1f + rise * 0.5f);
        }
        if (x.charge >= SURGE_CHARGE) {
            x.done = true;
            level.playSound(null, x.pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1f, 1.2f);
            level.sendParticles(ParticleTypes.END_ROD, x.pos.getX() + 0.5, x.pos.getY() + 1, x.pos.getZ() + 0.5, 50, 1.5, 1, 1.5, 0.05);
        }
    }

    private boolean raiding(Foe f) {
        return goal == Goal.WARD && pylon != null && !wardFell && pylon.raider(f.id);
    }

    // ---- a boss's rules ----

    private void bossRules(ServerPlayer p) {
        if (boss == null || !boss.mob.isAlive()) return;
        float share = boss.mob.getHealth() / boss.mob.getMaxHealth();
        if (phase == 0 && share < 0.66f || phase == 1 && share < 0.33f) {
            phase++;
            threshold(p);
        }
        aspects(p);
        if (rules.contains(BossRule.WARDED) && boss.mob.getTags().contains(Spawner.WARDED)) {
            nests(p);
            if (nestsLeft() == 0) {
                boss.mob.removeTag(Spawner.WARDED);
                level.playSound(null, p.blockPosition(), SoundEvents.SHIELD_BREAK, SoundSource.HOSTILE, 1f, 0.8f);
                level.playSound(null, boss.mob.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 1.4f, 0.8f);
            } else if (t % 10 == 0) level.sendParticles(ParticleTypes.ENCHANT, boss.mob.getX(), boss.mob.getY() + boss.mob.getBbHeight() * .6, boss.mob.getZ(), 16, 0.8, 0.8, 0.8, 0.5);
        }
        if (rules.contains(BossRule.SCORCHED) && t % 100 == 0 && !c.low.isEmpty()) {
            for (int i = 0; i < 3; i++) {
                BlockPos b = i == 0 ? p.blockPosition() : c.low.get(r.nextInt(c.low.size()));
                zones.add(new Zone(Zk.BLAST, Vec3.atBottomCenterOf(b), 2.5, t + 30, t + 31, null, 4 + depth * 0.3f));
            }
            level.playSound(null, p.blockPosition(), SoundEvents.TNT_PRIMED, SoundSource.HOSTILE, 0.8f, 1.1f);
        }
    }

    private int aspectT;
    private boolean berserk;

    /** The Aspects that lean on the fight itself (the two that have no threshold): an enrage clock and a last stand. */
    private void aspects(ServerPlayer p) {
        if (kit == null) return;
        aspectT++;
        if (rules.contains(BossRule.SOFT_ENRAGE) && aspectT >= ENRAGE_AT && aspectT % 20 == 0) {
            if (aspectT == ENRAGE_AT) {
                level.playSound(null, boss.mob.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 1.4f, 0.6f);
                host.say(p, "It is losing patience");
            }
            kit.pressure(1f + Math.min(1f, (aspectT - ENRAGE_AT) / 20 * 0.02f), 1f);
        }
        if (rules.contains(BossRule.LAST_STAND) && !berserk && boss.mob.getHealth() < boss.mob.getMaxHealth() * 0.1f) {
            berserk = true;
            kit.pressure(1.5f, 0.6f);
            level.playSound(null, boss.mob.blockPosition(), SoundEvents.WARDEN_ROAR, SoundSource.HOSTILE, 1.6f, 0.8f);
            level.sendParticles(ParticleTypes.ANGRY_VILLAGER, boss.mob.getX(), boss.mob.getY() + boss.mob.getBbHeight() * .6, boss.mob.getZ(), 20, 0.8, 0.8, 0.8, 0.1);
            host.say(p, "It makes its last stand");
        }
    }

    /** Ticks of a boss fight before an Impatient boss starts to ramp (three minutes: the fight is built to last 150 s). */
    private static final int ENRAGE_AT = 3600;

    private void threshold(ServerPlayer p) {
        level.playSound(null, boss.mob.blockPosition(), SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 1f, 0.8f);
        for (BossRule rule : rules) {
            switch (rule) {
                case ATTENDED -> {
                    Set<BlockPos> taken = new HashSet<>();
                    int saved = waveNo;
                    waveNo = 2;
                    for (Director.Spawn s : director.adds(theme, depth, Director.budget(depth, unquiet) * 0.6, r)) foretell(s, place(s, p, taken), t + WARN, From.CALL, -1);
                    waveNo = saved;
                    level.playSound(null, p.blockPosition(), SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 0.6f, 1.2f);
                }
                case WARDED -> {
                    broke = false;
                    nests.removeIf(n -> n.hp <= 0);
                    if (placeNests(p)) {
                        boss.mob.addTag(Spawner.WARDED);
                        host.say(p, "Break the spawners");
                    }
                }
                case RELENTLESS -> {
                    List<Trait> all = new ArrayList<>(List.of(Trait.MORTAR, Trait.NOVA, Trait.CHARGER, Trait.MOLTEN, Trait.JAILER, Trait.VORTEX));
                    all.removeAll(boss.traits);
                    if (!all.isEmpty()) {
                        Trait tr = all.get(r.nextInt(all.size()));
                        boss.traits.add(tr);
                        level.playSound(null, p.blockPosition(), SoundEvents.EVOKER_PREPARE_WOLOLO, SoundSource.HOSTILE, 0.8f, 0.7f);
                    }
                }
                default -> { }
            }
        }
    }

    // ---- the hunt ----

    /** While the marked one lives its escort comes back, two at a time through the far doorways. */
    private void escorts(ServerPlayer p) {
        if (leaderDown || waveNo == 0 || t < nextEscort) return;
        Foe leader = null;
        int escort = 0;
        for (Foe f : foes.values()) {
            if (f.s.leader()) leader = f;
            else escort++;
        }
        for (Incoming in : incoming) if (!in.s().leader()) escort++;
        if (leader != null && !cracked && leader.mob.getHealth() < leader.mob.getMaxHealth() * 0.5f) {
            cracked = true;
            if (events != null) events.wave(2);
        }
        if (escort >= 2) return;
        nextEscort = t + 160;
        Set<BlockPos> taken = new HashSet<>();
        int saved = waveNo;
        waveNo = Math.max(2, waveNo);                                                               // through the doorways
        for (int i = 0; i < 2; i++) {
            Director.Spawn s = director.one(theme, depth, 5, r);
            if (s != null) foretell(s, place(s, p, taken), t + WARN, From.ESCORT, -1);
        }
        waveNo = saved;
    }

    // ---- nests ----

    private int nestsLeft() {
        int n = 0;
        for (Nest x : nests) if (x.hp > 0) n++;
        return n;
    }

    /** Two to four nests on open floor, apart from each other and from the player; false when the room has no room for two. */
    private boolean placeNests(ServerPlayer p) {
        Set<BlockPos> floor = new HashSet<>(c.low);
        List<BlockPos> cells = new ArrayList<>(c.low);
        Collections.shuffle(cells, new java.util.Random(r.nextLong()));
        int want = Mth.clamp(2 + (c.low.size() + c.high.size()) / 250, 2, 4);
        List<BlockPos> chosen = new ArrayList<>();
        for (int pass = 0; pass < 2 && chosen.size() < want; pass++) {
            int needOpen = pass == 0 ? 7 : 5, apart = pass == 0 ? 64 : 25;
            for (BlockPos b : cells) {
                if (chosen.size() >= want) break;
                if (b.distSqr(p.blockPosition()) < 49 || chosen.contains(b)) continue;
                int open = 0;
                for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) if ((dx != 0 || dz != 0) && floor.contains(b.offset(dx, 0, dz))) open++;
                if (open < needOpen) continue;
                boolean ok = true;
                for (BlockPos q : chosen) if (q.distSqr(b) < apart) ok = false;
                if (ok) chosen.add(b);
            }
        }
        if (chosen.size() < 2) return false;
        int hp = 5 + depth / 3;
        for (BlockPos b : chosen) {
            List<BlockPos> around = new ArrayList<>();
            for (BlockPos q : c.low) {
                double d = q.distSqr(b);
                if (d >= 4 && d <= 20 && Math.abs(q.getY() - b.getY()) <= 2) around.add(q);
            }
            nests.add(new Nest(b, around, hp, start + 40 + r.nextInt(60)));
            level.setBlock(b, Blocks.SPAWNER.defaultBlockState(), 3);
            if (level.getBlockEntity(b) instanceof SpawnerBlockEntity be) {
                Director.Spawn s = director.one(theme, depth, 9, r);
                EntityType<?> type = s == null ? null : ForgeRegistries.ENTITY_TYPES.getValue(s.entity());
                if (type != null) be.setEntityId(type, r);
                CompoundTag tag = be.saveWithoutMetadata();
                tag.putShort("RequiredPlayerRange", (short) 0);                                    // it makes nothing itself: the fight does
                be.load(tag);
                be.setChanged();
                level.sendBlockUpdated(b, level.getBlockState(b), level.getBlockState(b), 3);
            }
            Nest n = nests.get(nests.size() - 1);
            CompoundTag lt = new CompoundTag();
            lt.putString("id", "minecraft:text_display");
            lt.putString("billboard", "center");
            lt.putInt("background", 0x55000000);
            n.label = EntityType.create(lt, level).orElse(null);
            if (n.label != null) {
                n.label.setPos(b.getX() + 0.5, b.getY() + 1.4, b.getZ() + 0.5);
                level.addFreshEntity(n.label);
                relabel(n);
            }
        }
        return true;
    }

    /** The nest's label: its blows left, or gone with it. */
    private void relabel(Nest n) {
        if (n.label == null) return;
        if (n.hp <= 0) {
            n.label.discard();
            n.label = null;
            return;
        }
        CompoundTag tag = new CompoundTag();
        n.label.saveWithoutId(tag);
        tag.putString("text", net.minecraft.network.chat.Component.Serializer.toJson(net.minecraft.network.chat.Component.literal("Spawner " + n.hp + "/" + n.max)
                .withStyle(net.minecraft.ChatFormatting.LIGHT_PURPLE)));
        n.label.load(tag);
    }

    private void nests(ServerPlayer p) {
        int cap = 3 + 2 * nests.size();
        for (int i = 0; i < nests.size(); i++) {
            Nest n = nests.get(i);
            if (n.hp <= 0) continue;
            if (t % 8 == 0) level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, n.pos.getX() + 0.5, n.pos.getY() + 0.6, n.pos.getZ() + 0.5, 2, 0.3, 0.3, 0.3, 0.01);
            if (t < n.next) continue;
            int brood = 0;
            for (Foe f : foes.values()) if (f.nest == i) brood++;
            for (Incoming in : incoming) if (in.nest() == i) brood++;
            n.next = t + 100 + r.nextInt(60);
            if (brood >= 3 || alive() >= cap) continue;
            Director.Spawn s = director.one(theme, depth, 5, r);
            if (s == null) continue;
            BlockPos at = n.around.isEmpty() ? n.pos.above() : n.around.get(r.nextInt(n.around.size()));
            foretell(s, at, t + 20, From.NEST, i);
            level.sendParticles(ParticleTypes.SOUL, n.pos.getX() + 0.5, n.pos.getY() + 1, n.pos.getZ() + 0.5, 8, 0.2, 0.3, 0.2, 0.05);
        }
    }

    /** Dev: the first nest standing, or null. */
    @Nullable
    BlockPos devNest() {
        for (Nest n : nests) if (n.hp > 0) return n.pos;
        return null;
    }

    /** Dev: every nest struck apart, blow by blow. */
    void devBreakNests(ServerPlayer p) {
        for (Nest n : nests)
            while (n.hp > 0) {
                n.hitAt = -99;
                strike(p, n.pos);
            }
    }

    /** The player struck {@code pos}: true when it is one of this fight's nests (the blow is spent on it). */
    boolean strike(ServerPlayer p, BlockPos pos) {
        if (kit != null && kit.strike(p, pos)) return true;
        for (int i = 0; i < nests.size(); i++) {
            Nest n = nests.get(i);
            if (!n.pos.equals(pos) || n.hp <= 0) continue;
            if (t - n.hitAt < 6) return true;
            n.hitAt = t;
            n.hp--;
            relabel(n);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SPAWNER.defaultBlockState()), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 14, 0.3, 0.3, 0.3, 0.1);
            level.playSound(null, pos, SoundEvents.ZOMBIE_ATTACK_IRON_DOOR, SoundSource.BLOCKS, 0.7f, 1.3f);
            if (n.hp > 0) {
                level.playSound(null, n.pos, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.4f, 1.6f);
                return true;
            }
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            level.sendParticles(ParticleTypes.EXPLOSION, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 1, 0, 0, 0, 0);
            level.sendParticles(ParticleTypes.SOUL, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 24, 0.4, 0.4, 0.4, 0.08);
            level.playSound(null, pos, SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 0.6f, 1.4f);
            host.award(4, Vec3.atCenterOf(pos));
            int left = nestsLeft();
            if (!cracked && left <= nests.size() / 2) {
                cracked = true;
                if (events != null) events.wave(2);
            }
            if (left == 0 && !broke) {
                broke = true;
                level.playSound(null, p.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.BLOCKS, 1f, 0.6f);
                log("last nest broken; {} standing before the crumble", foes.size());
                for (Foe f : new ArrayList<>(foes.values())) if (f.from == From.NEST) crumble(f);
                incoming.removeIf(in -> in.from() == From.NEST);
            } else host.say(p, left + " left");
            return true;
        }
        return false;
    }

    // ---- elite traits ----

    private void traits(ServerPlayer p) {
        for (Foe f : new ArrayList<>(foes.values())) {
            if (f.traits.isEmpty() || !f.mob.isAlive()) continue;
            Mob m = f.mob;
            if (f.reflectUntil >= 0 && t >= f.reflectUntil) {
                f.reflectUntil = -1;
                m.removeTag(Spawner.REFLECT);
            }
            for (Trait tr : f.traits) {
                int i = tr.ordinal();
                if (tr == Trait.WARDING) {
                    if (t % 10 == 0) ward(f);
                    continue;
                }
                if (f.next[i] == 0) f.next[i] = t + 50 + r.nextInt(60);
                if (t < f.next[i]) continue;
                if (f.blinkAt < 0 && f.pullAt < 0) log("{} {}", m.getType().getDescription().getString(), tr);
                switch (tr) {
                    case SHIELDING -> {
                        boolean any = false;
                        for (Foe o : foes.values()) {
                            if (o == f || !o.mob.isAlive() || o.mob.distanceToSqr(m) > 100) continue;
                            o.mob.setAbsorptionAmount(Math.max(o.mob.getAbsorptionAmount(), 4 + depth * 0.5f));
                            line(m.position().add(0, m.getBbHeight() * 0.6, 0), o.mob.position().add(0, o.mob.getBbHeight() * 0.6, 0), ParticleTypes.END_ROD);
                            any = true;
                        }
                        if (any) level.playSound(null, m.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 1.5f, 1.2f);
                        f.next[i] = t + 160;
                    }
                    case SUMMONER -> {
                        int calls = 0;
                        for (Foe o : foes.values()) if (o.from == From.CALL) calls++;
                        for (Incoming in : incoming) if (in.from() == From.CALL) calls++;
                        if (calls < 4) {
                            List<BlockPos> near = new ArrayList<>();
                            for (BlockPos q : c.low) if (q.distSqr(m.blockPosition()) <= 25 && q.distSqr(m.blockPosition()) >= 4) near.add(q);
                            for (int k = 0; k < 2; k++) {
                                Director.Spawn s = director.one(theme, depth, 3, r);
                                BlockPos at = near.isEmpty() ? m.blockPosition() : near.get(r.nextInt(near.size()));
                                if (s != null) incoming.add(new Incoming(s, at, t + 20, From.CALL, -1));
                            }
                            level.playSound(null, m.blockPosition(), SoundEvents.EVOKER_PREPARE_SUMMON, SoundSource.HOSTILE, 1.2f, 0.8f);
                        }
                        f.next[i] = t + 220;
                    }
                    case MOLTEN -> {
                        if (m.onGround()) {
                            long fires = zones.stream().filter(z -> z.k() == Zk.FIRE).count();
                            if (fires > 24) zones.removeIf(z -> z.k() == Zk.FIRE && z.until() < t + 60);
                            zones.add(new Zone(Zk.FIRE, m.position(), 1.3, t, t + 100, m, 2 + depth * 0.15f));
                        }
                        f.next[i] = t + 12;
                    }
                    case BLINK -> {
                        if (f.blinkAt < 0) {
                            double d = m.distanceToSqr(p);
                            if (d > 12 && d < 1024) {
                                Vec3 look = p.getLookAngle().multiply(1, 0, 1);
                                if (look.lengthSqr() < 1e-4) look = new Vec3(1, 0, 0);
                                Vec3 to = p.position().subtract(look.normalize().scale(2.2));
                                if (c.box().isInside(BlockPos.containing(to)) && level.noCollision(m, m.getBoundingBox().move(to.subtract(m.position())))) {
                                    f.blinkTo = to;
                                    f.blinkAt = t + 15;
                                }
                            }
                            if (f.blinkAt < 0) f.next[i] = t + 40;
                        } else if (t >= f.blinkAt) {
                            level.sendParticles(ParticleTypes.PORTAL, m.getX(), m.getY() + 1, m.getZ(), 30, 0.4, 0.8, 0.4, 0.3);
                            if (f.blinkTo != null && level.noCollision(m, m.getBoundingBox().move(f.blinkTo.subtract(m.position())))) m.teleportTo(f.blinkTo.x, f.blinkTo.y, f.blinkTo.z);
                            level.playSound(null, m.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1f, 0.8f);
                            f.blinkAt = -1;
                            f.next[i] = t + 120 + r.nextInt(60);
                        }
                        if (f.blinkAt >= 0 && f.blinkTo != null && t % 2 == 0)
                            level.sendParticles(ParticleTypes.REVERSE_PORTAL, f.blinkTo.x, f.blinkTo.y + 1, f.blinkTo.z, 6, 0.3, 0.6, 0.3, 0.02);
                    }
                    case VORTEX -> {
                        if (f.pullAt < 0) {
                            f.pullAt = t + 20;
                            level.playSound(null, m.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 1.4f, 0.6f);
                        } else if (t >= f.pullAt) {
                            if (m.distanceToSqr(p) < 144 && m.hasLineOfSight(p)) {
                                Vec3 pull = m.position().subtract(p.position()).normalize().scale(1.1).add(0, 0.25, 0);
                                p.setDeltaMovement(pull);
                                p.hurtMarked = true;
                                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 1));
                            }
                            f.pullAt = -1;
                            f.next[i] = t + 180;
                        } else level.sendParticles(ParticleTypes.PORTAL, m.getX(), m.getY() + 1, m.getZ(), 20, 2.5, 1, 2.5, -0.6);
                    }
                    case JAILER -> {
                        if (m.distanceToSqr(p) < 400) {
                            zones.add(new Zone(Zk.ROOT, p.position(), 1.8, t + 25, t + 26, m, 0));
                            level.playSound(null, p.blockPosition(), SoundEvents.CHAIN_PLACE, SoundSource.HOSTILE, 1.5f, 0.6f);
                        }
                        f.next[i] = t + 200;
                    }
                    case CHARGER -> {
                        if (f.chargeAt < 0) {
                            if (m.distanceToSqr(p) < 400 && m.hasLineOfSight(p)) {
                                f.chargeTo = p.position();
                                f.chargeAt = t + 28;
                                zones.add(new Zone(Zk.LINE, m.position(), 1.5, f.chargeAt, f.chargeAt + 1, m, 5 + depth * 0.5f, f.chargeTo));
                                level.playSound(null, m.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 1f, 1.5f);
                            } else f.next[i] = t + 40;
                        } else if (t >= f.chargeAt) {
                            if (f.chargeTo != null) {
                                Vec3 d = f.chargeTo.subtract(m.position());
                                m.setDeltaMovement(d.normalize().scale(Math.min(2.2, d.length() * 0.35)).add(0, 0.1, 0));
                                m.hurtMarked = true;
                            }
                            f.chargeAt = -1;
                            f.next[i] = t + 160;
                        }
                    }
                    case NOVA -> {
                        zones.add(new Zone(Zk.RING, m.position(), 9, t + 36, t + 37, m, 4 + depth * 0.4f));
                        level.playSound(null, m.blockPosition(), SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.HOSTILE, 0.8f, 1.6f);
                        f.next[i] = t + 170;
                    }
                    case REFLECTING -> {
                        f.reflectUntil = t + 40;
                        m.addTag(Spawner.REFLECT);
                        level.sendParticles(ParticleTypes.END_ROD, m.getX(), m.getY() + 1, m.getZ(), 20, 0.6, 0.8, 0.6, 0.02);
                        level.playSound(null, m.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 1.4f, 1.6f);
                        f.next[i] = t + 200;
                    }
                    case MORTAR -> {
                        if (m.distanceToSqr(p) < 900) {
                            zones.add(new Zone(Zk.BLAST, p.position(), 2.5, t + 30, t + 31, m, 5 + depth * 0.4f));
                            level.playSound(null, m.blockPosition(), SoundEvents.TNT_PRIMED, SoundSource.HOSTILE, 1f, 0.7f);
                        }
                        f.next[i] = t + 100 + r.nextInt(40);
                    }
                    default -> { }
                }
            }
        }
    }

    /** Warding: the foe takes no harm while another foe stands within eight blocks of it (the link shows). */
    private void ward(Foe f) {
        Foe by = null;
        for (Foe o : foes.values()) if (o != f && o.mob.isAlive() && o.mob.distanceToSqr(f.mob) < 64) {
            by = o;
            break;
        }
        if (by != null) {
            f.mob.addTag(Spawner.WARDED);
            line(by.mob.position().add(0, by.mob.getBbHeight() * 0.6, 0), f.mob.position().add(0, f.mob.getBbHeight() * 0.6, 0), ParticleTypes.ENCHANT);
        } else f.mob.removeTag(Spawner.WARDED);
    }

    private void line(Vec3 a, Vec3 b, ParticleOptions kind) {
        Vec3 d = b.subtract(a);
        int n = Math.max(2, (int) (d.length() * 2));
        for (int k = 0; k <= n; k++) {
            Vec3 q = a.add(d.scale(k / (double) n));
            level.sendParticles(kind, q.x, q.y, q.z, 1, 0, 0, 0, 0);
        }
    }

    // ---- hurting ground ----

    private void zones(ServerPlayer p) {
        for (Iterator<Zone> it = zones.iterator(); it.hasNext(); ) {
            Zone z = it.next();
            if (t > z.until()) {
                it.remove();
                continue;
            }
            double dx = p.getX() - z.at().x, dz = p.getZ() - z.at().z;
            boolean in = dx * dx + dz * dz <= z.r() * z.r() && Math.abs(p.getY() - z.at().y) < 1.6;
            switch (z.k()) {
                case FIRE -> {
                    if (t % 5 == 0) level.sendParticles(fx.linger(), z.at().x, z.at().y + 0.1, z.at().z, 2, z.r() * 0.4, 0.02, z.r() * 0.4, 0.005);
                    if (in && t % 10 == 0) {
                        p.hurt(source(z), z.dmg());
                        p.setSecondsOnFire(2);
                    }
                }
                case LINE -> {
                    if (z.to() == null) continue;
                    Vec3 d = z.to().subtract(z.at());
                    if (t < z.arm()) {
                        if (t % 3 == 0) {
                            int n = Math.max(2, (int) (d.length() * 1.5));
                            for (int k = 0; k <= n; k++) {
                                Vec3 q = z.at().add(d.scale(k / (double) n));
                                level.sendParticles(fx.telegraph(), q.x, q.y + 0.1, q.z, 1, 0, 0, 0, 0);
                            }
                        }
                        continue;
                    }
                    if (t != z.arm()) continue;
                    Vec3 me = p.position().subtract(z.at());
                    double along = Mth.clamp(me.dot(d) / Math.max(0.01, d.lengthSqr()), 0, 1);
                    if (me.subtract(d.scale(along)).lengthSqr() <= z.r() * z.r() && Math.abs(me.y - d.y * along) < 2.5) {
                        p.hurt(source(z), z.dmg());
                        p.setDeltaMovement(p.getDeltaMovement().add(d.normalize().scale(0.8)).add(0, 0.4, 0));
                        p.hurtMarked = true;
                    }
                }
                case RING -> {
                    if (t > z.arm()) continue;
                    double grown = z.r() * (1 - (z.arm() - t) / 36.0);
                    if (t % 2 == 0)
                        for (int k = 0; k < 24; k++) {
                            double a = k * Math.PI / 12;
                            level.sendParticles(fx.telegraph(), z.at().x + Math.cos(a) * grown, z.at().y + 0.2, z.at().z + Math.sin(a) * grown, 1, 0, 0, 0, 0);
                        }
                    double dist = Math.sqrt(dx * dx + dz * dz);
                    if (Math.abs(dist - grown) < 0.9 && p.getY() - z.at().y < 0.8 && p.getY() - z.at().y > -1.6 && ringHit.add(z)) p.hurt(source(z), z.dmg());
                }
                case BLAST, ROOT -> {
                    if (t < z.arm()) {
                        if (t % 3 == 0) ring(z, fx.telegraph());
                        continue;
                    }
                    if (t != z.arm()) continue;
                    if (z.k() == Zk.BLAST) {
                        level.sendParticles(fx.burst(), z.at().x, z.at().y + 0.5, z.at().z, 16, z.r() * 0.4, 0.3, z.r() * 0.4, 0.03);
                        level.playSound(null, BlockPos.containing(z.at()), fx.impact(), SoundSource.HOSTILE, 0.8f, 1.2f);
                        if (in) {
                            p.hurt(source(z), z.dmg());
                            fx.bite(p, 0.5f);
                            p.setDeltaMovement(p.getDeltaMovement().add(dx * 0.3, 0.55, dz * 0.3));
                            p.hurtMarked = true;
                        }
                    } else {
                        level.sendParticles(ParticleTypes.SCULK_SOUL, z.at().x, z.at().y + 0.3, z.at().z, 10, z.r() * 0.4, 0.1, z.r() * 0.4, 0.02);
                        if (in) {
                            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 6));
                            level.playSound(null, p.blockPosition(), SoundEvents.CHAIN_BREAK, SoundSource.HOSTILE, 1.5f, 0.5f);
                            host.say(p, "Rooted!");
                        }
                    }
                }
            }
        }
    }

    private void ring(Zone z, ParticleOptions kind) {
        for (int k = 0; k < 14; k++) {
            double a = k * Math.PI * 2 / 14 + t * 0.05;
            level.sendParticles(kind, z.at().x + Math.cos(a) * z.r(), z.at().y + 0.1, z.at().z + Math.sin(a) * z.r(), 1, 0, 0, 0, 0);
        }
    }

    private DamageSource source(Zone z) {
        return z.by() != null && z.by().isAlive() ? level.damageSources().mobAttack(z.by()) : level.damageSources().magic();
    }
}
