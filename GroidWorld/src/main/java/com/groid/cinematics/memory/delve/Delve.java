package com.groid.cinematics.memory.delve;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.memory.MemoryData;
import com.groid.cinematics.memory.MemoryRealm;
import com.groid.cinematics.memory.OrbTier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.BooleanSupplier;

/**
 * A delve (docs/proposals/MEMORY_DUNGEONS.md §13): three floors of authored rooms, roamed freely. A fight room bars its doorways when you walk in and opens them
 * when its last foe falls; quiet rooms (shrine, altar, rest, treasure) wait for you. When every fight room on a floor is cleared the way to its guardian opens;
 * beat it, take a boon, choose the way down. The last floor ends in a boss. {@link MemoryRealm} owns the run (journal, plot, time limit) and calls {@link #tick}
 * until it answers {@link Result#WON} or {@link Result#LOST}.
 */
public final class Delve {
    public enum Result { WON, LOST }

    private enum State { ROAM, FIGHT, BOSS }

    /** A pedestal: stand on it to choose. {@code group}: the pedestals that go away together. */
    private record Ped(int group, BlockPos pos, Entity label, BooleanSupplier pick, BlockState under) {}

    private static final Map<UUID, Delve> ACTIVE = new HashMap<>();
    private static final int FIGHT_DELAY = 30;

    private final ServerLevel level;
    private final BlockPos o;
    private final OrbTier tier;
    private final boolean unquiet;
    private final RandomSource rnd;
    private final UUID player;
    private final Theme theme;
    private final Director director = new Director();
    private final Build build = new Build();
    private final Set<UUID> mobs = new HashSet<>();
    private final Deque<List<Director.Spawn>> waves = new ArrayDeque<>();
    private final List<Ped> peds = new ArrayList<>();
    private final List<Entity> labels = new ArrayList<>();
    private final Map<Integer, List<Entity>> signs = new HashMap<>();

    private int floorNo, clearedHere, fragments, age, hold, wait, rerolls, pedCooldown, groups;
    private State state = State.ROAM;
    private Plan.Route route = Plan.FIRST;
    private Floor floor;
    private Floor.Chamber fighting, last;
    @Nullable private RoomEvents events;
    private int waveNo;
    private UUID boss;
    private int bossGone;
    private boolean minotaur;
    private int minotaurWake;
    @Nullable private Entity bossRef;
    private boolean ended;

    public Delve(ServerLevel level, BlockPos origin, OrbTier tier, boolean unquiet, RandomSource rnd, UUID player) {
        this.level = level;
        this.o = origin;
        this.tier = tier;
        this.unquiet = unquiet;
        this.rnd = rnd;
        this.player = player;
        List<Theme> all = DelveData.themes();
        Theme pick = all.isEmpty() ? null : all.get(rnd.nextInt(all.size()));
        String force = System.getProperty("groidcine.delvetheme");                              // dev: -Pautoshot=keeprooms picks the set it shows
        if (force != null) for (Theme t : all) if (t.id().equals(force)) pick = t;
        this.theme = pick;
        ACTIVE.put(player, this);
    }

    @Nullable
    public static Delve of(ServerPlayer p) {
        return ACTIVE.get(p.getUUID());
    }

    Build build() {
        return build;
    }

    /** The set this run roams (the dev tools put one room of it in alone). */
    public Theme theme() {
        return theme;
    }

    // ---- starting and ending ----

    /** Builds the first floor and puts {@code p} at its entrance. */
    public void start(ServerPlayer p) {
        if (theme == null) throw new IllegalStateException("no delve room set is installed");
        descend(p);
    }

    /** Takes the run's effects off the player and clears the plot. */
    public void clear(@Nullable ServerPlayer p) {
        ACTIVE.remove(player);
        endEvents();
        if (minotaur) MinotaurBout.end(level, player);
        if (p != null) build.strip(p);
        clearLabels();
        if (floor != null) floor.clear();
        floor = null;
    }

    /** Builds floor {@code floorNo} along {@link #route} and puts {@code p} in its entrance. */
    private void descend(ServerPlayer p) {
        endEvents();
        clearLabels();
        if (floor != null) floor.clear();
        int size = theme.rooms() + route.extra() + floorNo;
        floor = Floor.build(level, theme, o, size, floorNo == Plan.FLOORS - 1, rnd);
        if (floor == null) throw new IllegalStateException("the floor could not be laid out");
        plan();
        clearedHere = 0;
        fighting = null;
        state = State.ROAM;
        floor.gate(false);
        Floor.Chamber s = floor.rooms.get(0);
        s.visited = s.cleared = true;
        last = s;
        for (Floor.Chamber c : floor.rooms) signs(c);
        BlockPos at = s.center;
        p.teleportTo(level, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, p.getYRot(), 0f);
        p.fallDistance = 0;
        level.sendParticles(ParticleTypes.PORTAL, at.getX() + 0.5, at.getY() + 1, at.getZ() + 0.5, 30, 0.5, 1, 0.5, 0.1);
        p.displayClientMessage(Component.literal(theme.name() + ". Floor " + (floorNo + 1) + "." + (route.mutator() != null ? " " + route.mutator().label + "." : "")), true);
        hold = 60;
        GroidCinematics.LOG.info("[delve] floor {} of {}: {} rooms ({})", floorNo + 1, theme.id(), floor.rooms.size(), describeRooms());
    }

    /** Gives every room of the floor its part. */
    private void plan() {
        int n = floor.rooms.size();
        List<List<RoomKind>> allowed = new ArrayList<>();
        boolean[] dead = new boolean[n];
        int[] dist = new int[n];
        java.util.Arrays.fill(dist, 99);
        dist[0] = 0;
        ArrayDeque<Integer> q = new ArrayDeque<>(List.of(0));
        while (!q.isEmpty()) {
            int i = q.poll();
            for (int to : floor.rooms.get(i).at.link) if (to >= 0 && dist[to] > dist[i] + 1) {
                dist[to] = dist[i] + 1;
                q.add(to);
            }
        }
        for (Floor.Chamber c : floor.rooms) {
            allowed.add(c.piece == null ? List.of() : c.piece.kinds());
            int links = 0;
            for (int to : c.at.link) if (to >= 0) links++;
            dead[c.idx] = links <= 1;
        }
        List<Plan.Part> parts = Plan.assign(floorNo, allowed, dead, dist, route, rnd);
        for (Floor.Chamber c : floor.rooms) {
            Plan.Part part = parts.get(c.idx);
            c.kind = part.kind();
            c.reward = part.reward();
            c.mutator = part.mutator();
        }
    }

    // ---- the tick ----

    @Nullable
    public Result tick(ServerPlayer p) {
        if (demo != null) demo.tick();
        if (ended) return null;
        try {
            return step(p);
        } catch (RuntimeException e) {
            GroidCinematics.LOG.error("[delve] the run broke", e);
            return Result.LOST;
        }
    }

    @Nullable
    private Result step(ServerPlayer p) {
        age++;
        if (pedCooldown > 0) pedCooldown--;
        if (floor == null) return null;
        Floor.Chamber here = floor.at(p.blockPosition());
        if (here != null) last = here;
        Floor.Chamber bent = fighting != null ? fighting : here;
        if (age % 20 == 0 && bent != null && bent.mutator == Mutator.LOW_GRAVITY) {
            p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 40, 0, false, false));
            p.addEffect(new MobEffectInstance(MobEffects.JUMP, 40, 1, false, false));
        }
        if (age % 20 == 0 && fighting != null && fighting.mutator == Mutator.DARKNESS) p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0, false, false));
        if (p.getY() < floor.minY() - 4 && p.isAlive() && !(minotaur && MinotaurBout.inside(p.position()))) fellOut(p);
        switch (state) {
            case ROAM -> {
                if (here != null && !here.visited) enter(p, here);
                else if (here != null && here.kind == RoomKind.AMBUSH && !here.cleared && p.blockPosition().distSqr(here.center) < 12) ambush(p, here);
                pick(p);
            }
            case FIGHT -> fight(p);
            case BOSS -> {
                if (minotaur && boss == null) {                                                 // the arena is built and the player in: the Minotaur wakes a moment later
                    if (--minotaurWake > 0) break;
                    bossRef = MinotaurBout.wake(level, p);
                    if (bossRef == null) {
                        GroidCinematics.LOG.warn("[delve] the Minotaur could not be woken; the delve ends in a win");
                        return Result.WON;
                    }
                    boss = bossRef.getUUID();
                }
                Entity b = boss == null ? null : level.getEntity(boss);
                if (b != null) bossRef = b;
                boolean gone = minotaur && bossRef != null                                          // the Minotaur comes from the far gate, maybe out of loaded range: only its death counts
                        ? (bossRef.isRemoved() ? bossRef.getRemovalReason() != Entity.RemovalReason.UNLOADED_TO_CHUNK : !bossRef.isAlive())
                        : b == null || !b.isAlive();
                bossGone = gone ? bossGone + 1 : 0;
                if (minotaur && bossGone == 1 && bossRef != null) GroidCinematics.LOG.info("[delve] the Minotaur is gone ({})", bossRef.getRemovalReason());
                if (bossGone >= 40) return Result.WON;
            }
        }
        if (hold > 0) hold--;
        else if (age % 20 == 0) hud(p);
        return null;
    }

    /** A fall is a setback, not a death: back to the room you were in, a quarter of your health lighter. */
    private void fellOut(ServerPlayer p) {
        BlockPos s = (last != null ? last : floor.rooms.get(0)).center;
        p.teleportTo(level, s.getX() + 0.5, s.getY(), s.getZ() + 0.5, p.getYRot(), 0f);
        p.fallDistance = 0;
        p.setHealth(Math.max(1f, p.getHealth() - p.getMaxHealth() * 0.25f));
        level.playSound(null, s, SoundEvents.PLAYER_HURT, SoundSource.PLAYERS, 1f, 0.8f);
        say(p, "You fall. The keep sets you back.", true);
    }

    // ---- walking into a room ----

    private void enter(ServerPlayer p, Floor.Chamber c) {
        c.visited = true;
        dropSigns(c);
        switch (c.kind) {
            case COMBAT, ELITE, GUARDIAN -> fightIn(p, c);
            case BOSS -> bossIn(p, c);
            case AMBUSH -> {
                level.setBlock(c.center, Blocks.CHEST.defaultBlockState(), 2 | 16);
                label(c.center.above(1), Component.literal("?").withStyle(net.minecraft.ChatFormatting.GOLD), 0.8);
            }
            case BOON -> draft(p, c, 1, () -> c.cleared = true);
            case CURSE -> bargain(p, c);
            case REST -> rest(p, c);
            case TREASURE -> treasure(p, c);
            default -> c.cleared = true;
        }
    }

    private void ambush(ServerPlayer p, Floor.Chamber c) {
        level.setBlock(c.center, Blocks.AIR.defaultBlockState(), 3);
        level.playSound(null, c.center, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 0.6f, 1.6f);
        say(p, "Ambush!", true);
        fightIn(p, c);
        wait = 8;
    }

    private void fightIn(ServerPlayer p, Floor.Chamber c) {
        fighting = c;
        floor.lock(c);
        level.playSound(null, c.center, SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 1f, 0.6f);
        mobs.clear();
        waves.clear();
        int depth = depth();
        waves.addAll(director.waves(theme, depth + (c.kind == RoomKind.AMBUSH ? 2 : 0), c.kind == RoomKind.ELITE, c.kind == RoomKind.GUARDIAN, unquiet, rnd));
        endEvents();
        events = c.events.isEmpty() ? null : new RoomEvents(level, c, rnd);
        waveNo = 0;
        wait = FIGHT_DELAY;
        state = State.FIGHT;
        say(p, c.kind.label + (c.mutator != null ? ". " + c.mutator.label + ": " + c.mutator.desc : ".") + " The doors are barred.", true);
    }

    private void bossIn(ServerPlayer p, Floor.Chamber c) {
        fighting = c;
        floor.lock(c);
        UUID id = null;
        if (MinotaurBout.ID.equals(theme.boss())) {                                             // Asterion's Minotaur fights only in its own arena
            say(p, "The labyrinth opens onto its heart. Something vast is coming.", true);
            minotaur = MinotaurBout.begin(level, p);
            if (minotaur) {
                minotaurWake = 40;
                boss = null;
                state = State.BOSS;
                return;
            }
        } else if (theme.boss() != null) {
            EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(theme.boss());
            Entity e = type == null ? null : type.create(level);
            if (e instanceof Mob m) {
                m.moveTo(c.center.getX() + 0.5, c.center.getY(), c.center.getZ() + 0.5, rnd.nextFloat() * 360f, 0f);
                m.addTag(MemoryRealm.TAG);
                m.setPersistenceRequired();
                m.finalizeSpawn(level, level.getCurrentDifficultyAt(c.center), net.minecraft.world.entity.MobSpawnType.EVENT, null, null);
                if (level.addFreshEntity(m)) {
                    m.setTarget(p);
                    id = m.getUUID();
                }
            }
        }
        if (id == null) {
            MemoryData.Trial trial = MemoryData.trial(tier, rnd);
            id = trial == null ? null : MemoryRealm.spawn(level, c.center, trial, unquiet);
        }
        if (id == null) {
            GroidCinematics.LOG.warn("[delve] no boss could be made for {}; the delve ends in a win", tier.id);
            bossGone = 40;
        }
        boss = id;
        state = State.BOSS;
        say(p, "Something waits at the end.", true);
    }

    // ---- fighting ----

    private void endEvents() {
        if (events != null) events.end();
        events = null;
    }

    private void fight(ServerPlayer p) {
        Floor.Chamber c = fighting;
        if (events != null) events.tick();
        if (age % 4 == 0) {
            for (var it = mobs.iterator(); it.hasNext(); ) {
                UUID id = it.next();
                Entity e = level.getEntity(id);
                if (e == null || !e.isAlive() || e.getY() < floor.minY() - 6) {
                    if (e != null && e.isAlive()) e.discard();
                    it.remove();
                    award(e != null && e.getCustomName() != null && (e.getCustomName().getString().startsWith("Elite") || e.getCustomName().getString().startsWith("Guardian")) ? 6 : 1);
                } else if (age % 40 == 0 && e instanceof Mob m && m.getTarget() == null) m.setTarget(p);
            }
        }
        if (!mobs.isEmpty()) return;
        if (wait > 0) {
            wait--;
            return;
        }
        if (!waves.isEmpty()) {
            spawnWave(p, c, waves.poll());
            if (events != null) events.wave(++waveNo);
            wait = 30;
            return;
        }
        cleared(p, c);
    }

    private void spawnWave(ServerPlayer p, Floor.Chamber c, List<Director.Spawn> wave) {
        List<BlockPos> mark = new ArrayList<>(c.markers), lo = new ArrayList<>(c.low), hi = new ArrayList<>(c.high);
        Collections.shuffle(mark, new java.util.Random(rnd.nextLong()));
        Collections.shuffle(lo, new java.util.Random(rnd.nextLong()));
        Collections.shuffle(hi, new java.util.Random(rnd.nextLong()));
        lo.removeIf(b -> b.distSqr(p.blockPosition()) < 36);
        int mi = 0, li = 0, hj = 0;
        for (Director.Spawn s : wave) {
            boolean perch = (s.role() == Theme.Role.RANGED || s.role() == Theme.Role.SUPPORT) && !hi.isEmpty();
            BlockPos at = mi < mark.size() && !perch ? mark.get(mi++) : perch ? hi.get(hj++ % hi.size()) : lo.isEmpty() ? c.center : lo.get(li++ % lo.size());
            Mob m = Spawner.spawn(level, at, s, depth(), c.mutator, unquiet, p);
            if (m != null) {
                mobs.add(m.getUUID());
                level.sendParticles(ParticleTypes.SOUL, at.getX() + 0.5, at.getY() + 1, at.getZ() + 0.5, 8, 0.3, 0.6, 0.3, 0.02);
            }
        }
        if (mobs.isEmpty()) wait = 0;
    }

    private int depth() {
        return floorNo * 6 + Math.min(5, clearedHere);
    }

    private void cleared(ServerPlayer p, Floor.Chamber c) {
        fighting = null;
        endEvents();
        state = State.ROAM;
        floor.unlock(c);
        level.playSound(null, p.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.5f, 1.4f);
        level.playSound(null, c.center, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 1f, 0.8f);
        if (c.kind == RoomKind.GUARDIAN) {
            c.cleared = true;
            say(p, "The guardian falls.", false);
            draft(p, c, 1, () -> routes(p, c));
            return;
        }
        clearedHere++;
        c.cleared = true;
        if (route.rich() || c.mutator == Mutator.FRENZY) award(8);
        switch (c.reward) {
            case BOON -> draft(p, c, 0, () -> c.cleared = true);
            case BOON_RARE -> draft(p, c, 1, () -> c.cleared = true);
            case FRAGMENTS -> award(10 + depth());
            case HEAL -> {
                p.setHealth(Math.min(p.getMaxHealth(), p.getHealth() + p.getMaxHealth() * 0.4f));
                say(p, "The room mends you.", false);
            }
            case VITALITY -> {
                build.vitality++;
                build.apply(p);
                say(p, "Your vigor grows (+1 heart).", false);
            }
            default -> { }
        }
        checkFloor(p);
    }

    /** Every fight room cleared: the way to the guardian opens. */
    private void checkFloor(ServerPlayer p) {
        for (Floor.Chamber c : floor.rooms) if (c.kind.fights && c.kind != RoomKind.GUARDIAN && c.kind != RoomKind.BOSS && !c.cleared) return;
        if (floor.rooms.get(1).visited) return;
        floor.gate(true);
        level.playSound(null, floor.rooms.get(0).center, SoundEvents.END_PORTAL_SPAWN, SoundSource.BLOCKS, 0.5f, 1.2f);
        say(p, "The keep is quiet. The way to the " + (floor.rooms.get(1).kind == RoomKind.BOSS ? "end" : "guardian") + " opens at the entrance.", false);
    }

    /** After the guardian's boon: the ways down, on pedestals in its room. */
    private void routes(ServerPlayer p, Floor.Chamber c) {
        List<Plan.Route> rs = Plan.routes(floorNo, rnd);
        int g = ++groups;
        List<BlockPos> spots = spots(c, rs.size());
        for (int i = 0; i < rs.size(); i++) {
            Plan.Route r = rs.get(i);
            ped(g, spots.get(i), Component.literal(r.text()).withStyle(net.minecraft.ChatFormatting.AQUA), () -> {
                route = r;
                floorNo++;
                p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30, 0, false, false));
                descend(p);
                return true;
            });
        }
        say(p, "Choose the way down.", false);
    }

    // ---- quiet rooms and rewards: the player chooses by standing on a pedestal ----

    private void draft(ServerPlayer p, Floor.Chamber c, int shift, Runnable then) {
        List<Boon> offer = build.draft(3, shift, rnd);
        if (offer.isEmpty()) {
            then.run();
            return;
        }
        int g = ++groups;
        List<BlockPos> spots = spots(c, offer.size() + 1);
        for (int i = 0; i < offer.size(); i++) {
            Boon b = offer.get(i);
            ped(g, spots.get(i), boonText(b), () -> {
                take(p, b);
                then.run();
                return true;
            });
        }
        int cost = 10 + 5 * rerolls;
        ped(g, spots.get(offer.size()), Component.literal("Reroll\n" + cost + " Fragments").withStyle(net.minecraft.ChatFormatting.GRAY), () -> {
            if (fragments < cost) {
                say(p, "Not enough Fragments (" + cost + ").", true);
                return false;
            }
            fragments -= cost;
            rerolls++;
            clearGroup(g);
            draft(p, c, shift, then);
            return false;
        });
    }

    private void bargain(ServerPlayer p, Floor.Chamber c) {
        List<Boon> curses = new ArrayList<>(DelveData.curses());
        curses.removeAll(build.curses);
        Collections.shuffle(curses, new java.util.Random(rnd.nextLong()));
        int n = Math.min(2, curses.size()), g = ++groups;
        List<BlockPos> spots = spots(c, n + 1);
        for (int i = 0; i < n; i++) {
            Boon k = curses.get(i);
            List<Boon> d = build.draft(1, 1, rnd);
            if (d.isEmpty()) continue;
            Boon b = d.get(0);
            ped(g, spots.get(i), Component.literal("Bargain\n").withStyle(net.minecraft.ChatFormatting.DARK_RED).append(Component.literal(k.name() + ": " + k.desc() + "\n").withStyle(net.minecraft.ChatFormatting.RED))
                    .append(boonText(b)), () -> {
                build.curses.add(k);
                take(p, b);
                c.cleared = true;
                return true;
            });
        }
        ped(g, spots.get(n), Component.literal("Decline").withStyle(net.minecraft.ChatFormatting.GRAY), () -> {
            c.cleared = true;
            return true;
        });
    }

    private void rest(ServerPlayer p, Floor.Chamber c) {
        int g = ++groups;
        List<BlockPos> spots = spots(c, 2);
        ped(g, spots.get(0), Component.literal("Rest\nHeal 60%, lift a curse").withStyle(net.minecraft.ChatFormatting.GREEN), () -> {
            p.setHealth(Math.min(p.getMaxHealth(), p.getHealth() + p.getMaxHealth() * 0.6f));
            if (!build.curses.isEmpty()) build.curses.remove(0);
            build.apply(p);
            c.cleared = true;
            return true;
        });
        ped(g, spots.get(1), Component.literal("Meditate\n20 Fragments: full heal, lift all curses").withStyle(net.minecraft.ChatFormatting.AQUA), () -> {
            if (fragments < 20) {
                say(p, "Not enough Fragments (20).", true);
                return false;
            }
            fragments -= 20;
            p.setHealth(p.getMaxHealth());
            build.curses.clear();
            build.apply(p);
            c.cleared = true;
            return true;
        });
    }

    /** A treasure room: Fragments at once, and a rare boon to take or leave. */
    private void treasure(ServerPlayer p, Floor.Chamber c) {
        award(15 + depth() * 2);
        level.playSound(null, c.center, SoundEvents.CHEST_OPEN, SoundSource.BLOCKS, 1f, 1f);
        say(p, "A cache of memories (+" + (15 + depth() * 2) + " Fragments).", false);
        draft(p, c, 1, () -> c.cleared = true);
    }

    private void take(ServerPlayer p, Boon b) {
        build.add(b);
        build.apply(p);
        say(p, b.name() + " (" + b.family() + ")", false);
    }

    private static MutableComponent boonText(Boon b) {
        return Component.literal(b.name() + " [" + b.family() + "]\n").withStyle(net.minecraft.ChatFormatting.getByName(b.rarity().color))
                .append(Component.literal(b.desc()).withStyle(net.minecraft.ChatFormatting.WHITE));
    }

    /** {@code n} standing places near the room's centre, three blocks apart. */
    private List<BlockPos> spots(Floor.Chamber c, int n) {
        List<BlockPos> cells = new ArrayList<>(c.low);
        cells.addAll(c.high);
        cells.sort(java.util.Comparator.comparingDouble(b -> b.distSqr(c.center)));
        List<BlockPos> out = new ArrayList<>();
        for (int pass = 0; pass < 2 && out.size() < n; pass++)                            // the centre's level first, then anywhere
            for (BlockPos b : cells) {
                if (out.size() >= n) break;
                boolean ok = pass == 1 || Math.abs(b.getY() - c.center.getY()) <= 1;
                for (BlockPos q : out) if (q.distSqr(b) < 9) ok = false;
                if (ok) out.add(b);
            }
        while (out.size() < n) out.add(cells.isEmpty() ? c.center : cells.get(Math.min(cells.size() - 1, out.size() * 4)));
        return out;
    }

    private void ped(int g, BlockPos at, Component text, BooleanSupplier pick) {
        BlockState under = level.getBlockState(at.below());
        level.setBlock(at.below(), Blocks.CHISELED_DEEPSLATE.defaultBlockState(), 2);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, at.getX() + 0.5, at.getY() + 0.2, at.getZ() + 0.5, 6, 0.2, 0.1, 0.2, 0.01);
        peds.add(new Ped(g, at, label(at.above(2), text, 0.5), pick, under));
    }

    private void pick(ServerPlayer p) {
        if (pedCooldown > 0) return;
        for (Ped d : new ArrayList<>(peds)) {
            double dx = p.getX() - (d.pos().getX() + 0.5), dz = p.getZ() - (d.pos().getZ() + 0.5);
            if (dx * dx + dz * dz > 1.7 || Math.abs(p.getY() - d.pos().getY()) > 2) continue;
            pedCooldown = 30;
            int before = peds.size();
            if (!peds.contains(d)) return;
            boolean taken = d.pick().getAsBoolean();
            if (taken) {
                clearGroup(d.group());
                if (floor != null) checkFloor(p);
            } else if (peds.size() == before) pedCooldown = 40;
            return;
        }
    }

    private void clearGroup(int g) {
        for (Ped d : new ArrayList<>(peds)) {
            if (d.group() != g) continue;
            d.label().discard();
            labels.remove(d.label());
            level.setBlock(d.pos().below(), d.under(), 2);
            peds.remove(d);
        }
    }

    // ---- signs over the doorways: what lies beyond ----

    private void signs(Floor.Chamber c) {
        for (int d = 0; d < c.at.link.length; d++) {
            int to = c.at.link[d];
            if (to < 0) continue;
            Floor.Chamber t = floor.rooms.get(to);
            if (t.kind == RoomKind.START || t.kind == RoomKind.PASSAGE) continue;
            BlockPos at = floor.sign(c, t);
            if (at == null) continue;
            MutableComponent text = Component.literal(t.kind.label).withStyle(t.kind.fights ? net.minecraft.ChatFormatting.GOLD : net.minecraft.ChatFormatting.AQUA);
            if (t.reward != Reward.NONE) text.append(Component.literal("\n" + t.reward.label).withStyle(net.minecraft.ChatFormatting.WHITE));
            if (t.mutator != null) text.append(Component.literal("\n" + t.mutator.label).withStyle(net.minecraft.ChatFormatting.RED));
            signs.computeIfAbsent(to, k -> new ArrayList<>()).add(label(at, text, 0.0));
        }
    }

    private void dropSigns(Floor.Chamber c) {
        List<Entity> l = signs.remove(c.idx);
        if (l != null) for (Entity e : l) {
            e.discard();
            labels.remove(e);
        }
    }

    private void clearLabels() {
        for (Entity e : labels) e.discard();
        labels.clear();
        peds.clear();
        signs.clear();
    }

    private Entity label(BlockPos at, Component text, double lift) {
        return label(new Vec3(at.getX() + 0.5, at.getY() + lift, at.getZ() + 0.5), text);
    }

    private Entity label(Vec3 at, Component text) {
        CompoundTag t = new CompoundTag();
        t.putString("id", "minecraft:text_display");
        t.putString("text", Component.Serializer.toJson(text));
        t.putString("billboard", "center");
        t.putInt("line_width", 220);
        t.putInt("background", 0x55000000);
        Entity e = EntityType.create(t, level).orElseThrow();
        e.setPos(at.x, at.y, at.z);
        level.addFreshEntity(e);
        labels.add(e);
        return e;
    }

    // ---- small things ----

    private void award(int n) {
        fragments += Math.round(n * (1 + (float) build.frag));
    }

    private void say(ServerPlayer p, String s, boolean bar) {
        p.displayClientMessage(Component.literal(s), bar);
        if (bar) hold = 40;
    }

    private void hud(ServerPlayer p) {
        int fights = 0, done = 0;
        for (Floor.Chamber c : floor.rooms)
            if (c.kind.fights && c.kind != RoomKind.GUARDIAN && c.kind != RoomKind.BOSS) {
                fights++;
                if (c.cleared) done++;
            }
        p.displayClientMessage(Component.literal(theme.name() + "  Floor " + (floorNo + 1) + "/" + Plan.FLOORS + "  Rooms " + done + "/" + fights + "  Fragments " + fragments
                + (build.curses.isEmpty() ? "" : "  Curses " + build.curses.size()) + (mobs.isEmpty() ? "" : "  Foes " + mobs.size())), true);
    }

    private String describeRooms() {
        StringBuilder s = new StringBuilder();
        for (Floor.Chamber c : floor.rooms) s.append(s.length() == 0 ? "" : ", ").append(c.piece == null ? "?" : c.piece.id()).append('=').append(c.kind.label);
        return s.toString();
    }

    // ---- dev ----

    /** Dev: ends the current fight at once. */
    public void skip() {
        for (UUID id : new ArrayList<>(mobs)) {
            Entity e = level.getEntity(id);
            if (e != null) e.discard();
        }
        if (state == State.BOSS && boss != null) {
            Entity b = level.getEntity(boss);
            if (b != null) b.discard();
        }
        waves.clear();
        wait = 0;
    }

    /** Dev: moves the run on one step the way a player would: onto a pedestal, into the next room not yet visited, through the guardian gate; or ends a fight. */
    public void advance(ServerPlayer p) {
        if (floor == null) return;
        if (state != State.ROAM) {
            skip();
            return;
        }
        if (!peds.isEmpty()) {
            go(p, peds.get(0).pos());
            return;
        }
        for (Floor.Chamber c : floor.rooms)
            if (!c.visited && c.idx != 1) {
                go(p, c.center);
                return;
            }
        Floor.Chamber g = floor.rooms.get(1);
        if (!g.visited) go(p, g.center);
    }

    private void go(ServerPlayer p, BlockPos at) {
        p.teleportTo(level, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, p.getYRot(), 0f);
    }

    /** Dev ({@code -Pautoshot=keeprooms}): the floor gone and one room of the set placed alone; {@code p} stands in its first doorway (or up high) looking in. */
    public boolean showcase(ServerPlayer p, String id, boolean high) {
        ended = true;
        if (demo != null) demo.end();
        demo = null;
        clearLabels();
        if (floor != null) floor.clear();
        floor = Floor.single(level, theme, id, o, rnd);
        if (floor == null) return false;
        Floor.Chamber c = floor.rooms.get(0);
        BlockPos door = c.at.door(0).above();
        net.minecraft.core.Direction in = c.at.facing(0).getOpposite();
        BlockPos at = high ? door.relative(in, 2).above(Math.max(2, c.box().getYSpan() / 3)) : door.relative(in, 1);
        float yaw = in.toYRot();
        p.getAbilities().flying = high;
        p.getAbilities().mayfly = true;
        p.onUpdateAbilities();
        p.teleportTo(level, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, yaw, high ? 25f : 5f);
        return true;
    }

    /** Dev: every room of the set placed alone, one per grid slot from the run's origin, the player stood in the first's doorway (or up high). {@code <id>#n} picks a variant. */
    public boolean spawnAll(ServerPlayer p, boolean high) {
        ended = true;
        if (demo != null) demo.end();
        demo = null;
        clearLabels();
        if (floor != null) floor.clear();
        floor = null;
        if (theme == null) return false;
        List<String> ids = new ArrayList<>();
        for (Theme.Piece piece : theme.pieces()) {
            ids.add(piece.id());
            for (int i = 1; i < piece.variants().size(); i++) ids.add(piece.id() + "#" + i);
        }
        List<Floor.Chamber> placed = new ArrayList<>();
        BlockPos at = o;
        for (String id : ids) {
            Floor f = Floor.single(level, theme, id, at, rnd);
            if (f == null || f.rooms.isEmpty()) continue;
            Floor.Chamber c = f.rooms.get(0);
            placed.add(c);
            BoundingBox b = c.box();
            BlockPos next = new BlockPos(b.maxX() + 3, b.maxY(), b.maxZ() + 3);
            if (next.x >= o.getX() + 200) break;
            at = next;
        }
        if (placed.isEmpty()) return false;
        Floor.Chamber c = placed.get(0);
        BlockPos door = c.at.door(0).above();
        net.minecraft.core.Direction in = c.at.facing(0).getOpposite();
        BlockPos where = high ? door.relative(in, 2).above(Math.max(2, c.box().getYSpan() / 3)) : door.relative(in, 1);
        float yaw = in.toYRot();
        p.getAbilities().flying = high;
        p.getAbilities().mayfly = true;
        p.onUpdateAbilities();
        p.teleportTo(level, where.getX() + 0.5, where.getY(), where.getZ() + 0.5, yaw, high ? 25f : 5f);
        return true;
    }

    @Nullable private RoomEvents demo;

    /** Dev: the showcased room's events run as if it were fought, wave {@code n} let loose. */
    public boolean demo(int n) {
        if (floor == null || floor.rooms.isEmpty()) return false;
        if (demo == null) demo = new RoomEvents(level, floor.rooms.get(0), rnd);
        demo.wave(n);
        return demo.any();
    }

    /** Dev ({@code -Pautoshot=delveboss}): straight to the end, the floor's last room fought as the run's boss. */
    public void bossNow(ServerPlayer p) {
        Floor.Chamber c = floor.rooms.get(1);
        c.visited = true;
        go(p, c.center);
        bossIn(p, c);
    }

    /** Dev: gives the run a boon by id. */
    public boolean grant(ServerPlayer p, String id) {
        Boon b = DelveData.boon(id);
        if (b == null) return false;
        if (DelveData.curses().contains(b)) build.curses.add(b);
        else build.add(b);
        build.apply(p);
        return true;
    }

    public String describe() {
        Floor.Chamber c = fighting != null ? fighting : last;
        int done = 0;
        if (floor != null) for (Floor.Chamber r : floor.rooms) if (r.cleared) done++;
        return "floor " + (floorNo + 1) + " room " + (c == null ? "-" : (c.piece == null ? "?" : c.piece.id()) + " " + c.kind.label) + " cleared " + done + "/" + (floor == null ? 0 : floor.rooms.size())
                + " state " + state + " fragments " + fragments + " boons " + build.stacks + " curses " + build.curses.size();
    }
}
