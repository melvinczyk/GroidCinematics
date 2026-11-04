package com.groid.cinematics.memory.delve;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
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

        void say(ServerPlayer p, String s, boolean bar);
    }

    /** ROUND: an arena trial's round is won and the player must choose (claim, or fight on). */
    enum Status { RUNNING, ROUND, DONE }

    /** Where a foe came from: only a wave's foes drop Fragments (the rest are endless, or part of another). */
    private enum From { WAVE, NEST, CALL, SPLIT, ESCORT }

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
        int blinkAt = -1, pullAt = -1;
        @Nullable Vec3 blinkTo;

        Foe(Mob mob, Director.Spawn s, From from, int nest) {
            this.id = mob.getUUID();
            this.mob = mob;
            this.s = s;
            this.from = from;
            this.nest = nest;
            this.seen = mob.position();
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

    private enum Zk { FIRE, BLAST, ROOT }

    /** A patch of ground that hurts: burning ground (live at once), a mortar blast or a jailer's root (each goes off once, at {@code arm}). */
    private record Zone(Zk k, Vec3 at, double r, int arm, int until, @Nullable Mob by, float dmg) {}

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

    Fight(ServerLevel level, Floor.Chamber c, Goal goal, Theme theme, Director director, int depth, boolean unquiet, RoomKind kind, int delay, RandomSource r, Host host, ServerPlayer p) {
        this.level = level;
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
        log("{} in {} ({} cells, {} entries): {} nests", g, c.piece == null ? "?" : c.piece.id(), c.low.size() + c.high.size(), c.entries.size(), nests.size());
        switch (g) {
            case PURGE -> waves.addAll(director.purge(theme, depth, kind == RoomKind.ELITE, kind == RoomKind.GUARDIAN, unquiet, 1, r));
            case TRIAL -> waves.addAll(director.purge(theme, depth, false, false, unquiet, 1, r));
            case HUNT -> waves.add(director.hunt(theme, depth, unquiet, r));
            case NEST -> {
                List<Director.Spawn> first = director.escorts(theme, depth, Director.budget(depth, unquiet) * 0.4, r);
                if (!first.isEmpty()) waves.add(first);
            }
        }
    }

    /** Dev: the fight's doings in the log ({@code -Pautoshot=delvefight} sets it). */
    private static void log(String f, Object... a) {
        if (Boolean.getBoolean("groidcine.fightlog")) GroidCinematics.LOG.info("[delve-fight] " + f, a);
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
            case NEST -> "Nests " + nestsLeft() + "/" + nests.size();
            case HUNT -> "Hunt";
            case TRIAL -> "Trial " + round + "/" + TRIAL_ROUNDS;
        };
    }

    // ---- the tick ----

    Status tick(ServerPlayer p) {
        t++;
        if (events != null) events.tick();
        arrive(p);
        if (t % 4 == 0) scan(p);
        traits(p);
        zones(p);
        switch (goal) {
            case NEST -> nests(p);
            case HUNT -> escorts(p);
            default -> { }
        }
        if (!waves.isEmpty() && t >= start && t - lastRelease >= GAP && incoming.isEmpty() && (waveNo == 0 || foes.size() <= lastSize / 4)) release(p);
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
        host.say(p, "Round " + round + ".", true);
        level.playSound(null, c.center, SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 0.6f, 1.2f);
    }

    /** The fight is over or the floor is going: the room's events put back, the nests gone, the burning ground cold. */
    void end() {
        if (events != null) events.end();
        events = null;
        for (Nest n : nests) {
            if (level.getBlockState(n.pos).is(Blocks.SPAWNER)) level.setBlock(n.pos, Blocks.AIR.defaultBlockState(), 3);
            if (n.label != null) n.label.discard();
            n.label = null;
        }
        zones.clear();
        incoming.clear();
        for (Foe f : foes.values()) f.mob.removeTag(Spawner.WARDED);
    }

    /** Dev: every foe gone at once, the waves and nests with them. */
    void skip() {
        for (Foe f : foes.values()) f.mob.discard();
        foes.clear();
        incoming.clear();
        waves.clear();
        for (Nest n : nests) n.hp = 0;
        leaderDown = true;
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
            Mob m = Spawner.spawn(level, in.at(), in.s(), depth, c.mutator, unquiet, p);
            if (m == null) {
                if (in.s().leader()) leaderDown = true;                                     // the marked one could not be made: the hunt ends with its escort
                continue;
            }
            if (in.from() == From.SPLIT) m.setHealth(m.getMaxHealth() * 0.5f);
            foes.put(m.getUUID(), new Foe(m, in.s(), in.from(), in.nest()));
            level.sendParticles(ParticleTypes.SOUL, in.at().getX() + 0.5, in.at().getY() + 1, in.at().getZ() + 0.5, 10, 0.3, 0.6, 0.3, 0.03);
        }
    }

    /** Where a foe stands: shooters up high, quick ones through a far doorway (after the first wave), the room's own markers, else open floor away from the player. */
    private BlockPos place(Director.Spawn s, ServerPlayer p, Set<BlockPos> taken) {
        BlockPos me = p.blockPosition();
        boolean shooter = s.role() == Theme.Role.RANGED || s.role() == Theme.Role.SUPPORT;
        if (shooter && !c.high.isEmpty()) {
            BlockPos b = pick(c.high, me, 16, taken);
            if (b != null) return b;
        }
        if (!shooter && !s.elite() && waveNo > 1 && r.nextInt(2) == 0) {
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
                if (t % 40 == 0 && e instanceof Mob m && m.getTarget() == null) m.setTarget(p);
                continue;
            }
            killed.add(e == null || !e.isAlive());
            if (e != null && e.isAlive()) e.discard();                                              // fell out of the room
            it.remove();
            lost.add(f);
        }
        for (int i = 0; i < lost.size(); i++) gone(lost.get(i), killed.get(i), p);
    }

    private void gone(Foe f, boolean killed, ServerPlayer p) {
        Vec3 at = f.seen;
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
            host.say(p, "The marked one falls; its escort falls with it.", true);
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
        tag.putString("text", net.minecraft.network.chat.Component.Serializer.toJson(net.minecraft.network.chat.Component.literal("Nest " + n.hp + "/" + n.max)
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
                host.say(p, "Nest " + n.hp + "/" + n.max, true);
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
                host.say(p, "The last nest breaks; its brood falls with it.", true);
                log("last nest broken; {} standing before the crumble", foes.size());
                for (Foe f : new ArrayList<>(foes.values())) if (f.from == From.NEST) crumble(f);
                incoming.removeIf(in -> in.from() == From.NEST);
            } else host.say(p, "A nest breaks. " + left + " left.", true);
            return true;
        }
        return false;
    }

    // ---- elite traits ----

    private void traits(ServerPlayer p) {
        for (Foe f : new ArrayList<>(foes.values())) {
            if (f.s.traits().isEmpty() || !f.mob.isAlive()) continue;
            Mob m = f.mob;
            for (Trait tr : f.s.traits()) {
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
                    if (t % 5 == 0) level.sendParticles(ParticleTypes.FLAME, z.at().x, z.at().y + 0.1, z.at().z, 2, z.r() * 0.4, 0.02, z.r() * 0.4, 0.005);
                    if (in && t % 10 == 0) {
                        p.hurt(source(z), z.dmg());
                        p.setSecondsOnFire(2);
                    }
                }
                case BLAST, ROOT -> {
                    if (t < z.arm()) {
                        if (t % 3 == 0) ring(z, z.k() == Zk.BLAST ? ParticleTypes.FLAME : ParticleTypes.SOUL_FIRE_FLAME);
                        continue;
                    }
                    if (t != z.arm()) continue;
                    if (z.k() == Zk.BLAST) {
                        level.sendParticles(ParticleTypes.EXPLOSION, z.at().x, z.at().y + 0.5, z.at().z, 3, z.r() * 0.4, 0.2, z.r() * 0.4, 0);
                        level.playSound(null, BlockPos.containing(z.at()), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 0.8f, 1.2f);
                        if (in) {
                            p.hurt(source(z), z.dmg());
                            p.setDeltaMovement(p.getDeltaMovement().add(dx * 0.3, 0.55, dz * 0.3));
                            p.hurtMarked = true;
                        }
                    } else {
                        level.sendParticles(ParticleTypes.SCULK_SOUL, z.at().x, z.at().y + 0.3, z.at().z, 10, z.r() * 0.4, 0.1, z.r() * 0.4, 0.02);
                        if (in) {
                            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 6));
                            level.playSound(null, p.blockPosition(), SoundEvents.CHAIN_BREAK, SoundSource.HOSTILE, 1.5f, 0.5f);
                            host.say(p, "Rooted!", true);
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
