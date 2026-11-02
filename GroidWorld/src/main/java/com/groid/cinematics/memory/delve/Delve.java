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
import net.minecraft.world.phys.Vec3;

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
 * A delve (docs/proposals/MEMORY_DUNGEONS.md): three floors of six rooms in three themes, a door chosen after every room, a build of boons and curses,
 * ending in a memory boss. One room is built at a time in the run's plot. {@link MemoryRealm} owns the run (journal, plot, time limit) and calls
 * {@link #tick} until it answers {@link Result#WON} or {@link Result#LOST}.
 */
public final class Delve {
    public enum Result { WON, LOST }

    private enum State { WAIT, FIGHT, PICK, DOORS, BOSS }

    private record Ped(BlockPos pos, Entity label, BooleanSupplier pick) {}

    private static final Map<UUID, Delve> ACTIVE = new HashMap<>();
    private static final int FIGHT_DELAY = 40;

    private final ServerLevel level;
    private final BlockPos o;
    private final OrbTier tier;
    private final boolean unquiet;
    private final RandomSource rnd;
    private final UUID player;
    private final List<Theme> themes = new ArrayList<>();
    private final Plan plan;
    private final Director director = new Director();
    private final Build build = new Build();
    private final Set<UUID> mobs = new HashSet<>();
    private final Deque<List<Director.Spawn>> waves = new ArrayDeque<>();
    private final List<Ped> peds = new ArrayList<>();
    private final List<Entity> labels = new ArrayList<>();

    private int floor, roomIdx, fragments, age, hold, wait, rerolls, pedCooldown;
    private State state = State.WAIT;
    private Plan.Offer cur;
    private List<Plan.Offer> offers = List.of();
    private Room room;
    private Blueprint.Layout lastLayout;
    private List<Hazard> hazards = List.of();
    private Hazard.Ctx hctx;
    private UUID boss;
    private int bossGone;
    private boolean ended;

    public Delve(ServerLevel level, BlockPos origin, OrbTier tier, boolean unquiet, RandomSource rnd, UUID player) {
        this.level = level;
        this.o = origin;
        this.tier = tier;
        this.unquiet = unquiet;
        this.rnd = rnd;
        this.player = player;
        this.plan = new Plan(rnd);
        List<Theme> all = new ArrayList<>(DelveData.themes());
        Collections.shuffle(all, new java.util.Random(rnd.nextLong()));
        for (int i = 0; i < Plan.FLOORS && !all.isEmpty(); i++) themes.add(all.get(i % all.size()));
        ACTIVE.put(player, this);
    }

    @Nullable
    public static Delve of(ServerPlayer p) {
        return ACTIVE.get(p.getUUID());
    }

    Build build() {
        return build;
    }

    // ---- starting and ending ----

    /** Builds the first room and puts {@code p} in it. */
    public void start(ServerPlayer p) {
        if (themes.isEmpty()) throw new IllegalStateException("no delve theme is installed");
        enter(p, plan.offers(0, 0).get(0), true);
    }

    /** Takes the run's effects off the player and clears the plot. */
    public void clear(@Nullable ServerPlayer p) {
        ACTIVE.remove(player);
        if (p != null) build.strip(p);
        endHazards();
        if (room != null) room.clear(level);
        room = null;
    }

    // ---- the tick ----

    @Nullable
    public Result tick(ServerPlayer p) {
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
        if (room == null) return null;
        if (age % 20 == 0 && cur != null && cur.mutator() == Mutator.LOW_GRAVITY) {
            p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 40, 0, false, false));
            p.addEffect(new MobEffectInstance(MobEffects.JUMP, 40, 1, false, false));
        }
        if (p.getY() < room.fallY() && p.isAlive()) fellOut(p);
        switch (state) {
            case WAIT -> {
                if (p.blockPosition().distSqr(room.center()) < 16) {
                    level.setBlock(room.center(), Blocks.AIR.defaultBlockState(), 3);
                    level.playSound(null, room.center(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 0.6f, 1.6f);
                    say(p, "Ambush!", true);
                    wait = 10;
                    state = State.FIGHT;
                }
            }
            case FIGHT -> fight(p);
            case PICK -> pick(p);
            case DOORS -> doors(p);
            case BOSS -> {
                Entity b = boss == null ? null : level.getEntity(boss);
                bossGone = b == null || !b.isAlive() ? bossGone + 1 : 0;
                if (bossGone >= 40) return Result.WON;
            }
        }
        if (hold > 0) hold--;
        else if (age % 20 == 0) hud(p);
        return null;
    }

    /** A fall into a chasm or off a bridge is a setback, not a death: back to the start of the room, a quarter of your health lighter. */
    private void fellOut(ServerPlayer p) {
        BlockPos s = room.start();
        p.teleportTo(level, s.getX() + 0.5, s.getY(), s.getZ() + 0.5, 180f, 0f);
        p.fallDistance = 0;
        p.setHealth(Math.max(1f, p.getHealth() - p.getMaxHealth() * 0.25f));
        level.playSound(null, s, SoundEvents.PLAYER_HURT, SoundSource.PLAYERS, 1f, 0.8f);
        say(p, "You fall. The room sets you back.", true);
    }

    private void endHazards() {
        if (hctx != null) for (Hazard h : hazards) h.end(hctx);
        hazards = List.of();
    }

    private void fight(ServerPlayer p) {
        if (hctx != null && !hazards.isEmpty()) {
            hctx.age++;
            for (Hazard h : hazards) h.tick(hctx);
        }
        if (age % 4 == 0) {
            for (var it = mobs.iterator(); it.hasNext(); ) {
                UUID id = it.next();
                Entity e = level.getEntity(id);
                if (e == null || !e.isAlive() || e.getY() < room.fallY() - 3) {
                    if (e != null && e.isAlive()) e.discard();                         // knocked into the chasm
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
            spawnWave(p, waves.poll());
            wait = 30;
            return;
        }
        cleared(p);
    }

    private void spawnWave(ServerPlayer p, List<Director.Spawn> wave) {
        List<BlockPos> lo = new ArrayList<>(room.low), hi = new ArrayList<>(room.high);
        Collections.shuffle(lo, new java.util.Random(rnd.nextLong()));
        Collections.shuffle(hi, new java.util.Random(rnd.nextLong()));
        int li = 0, hj = 0;
        for (Director.Spawn s : wave) {
            boolean perch = (s.role() == Theme.Role.RANGED || s.role() == Theme.Role.SUPPORT) && !hi.isEmpty();
            BlockPos at = perch ? hi.get(hj++ % hi.size()) : lo.isEmpty() ? room.center() : lo.get(li++ % lo.size());
            Mob m = Spawner.spawn(level, at, s, depth(), cur.mutator(), unquiet, p);
            if (m != null) {
                mobs.add(m.getUUID());
                level.sendParticles(ParticleTypes.SOUL, at.getX() + 0.5, at.getY() + 1, at.getZ() + 0.5, 8, 0.3, 0.6, 0.3, 0.02);
            }
        }
        if (mobs.isEmpty()) wait = 0;                                   // none could spawn: the room counts as clear
    }

    private int depth() {
        return floor * Plan.ROOMS + roomIdx;
    }

    // ---- clearing, rewards, doors ----

    private void cleared(ServerPlayer p) {
        endHazards();
        level.playSound(null, p.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.5f, 1.4f);
        switch (cur.reward()) {
            case BOON -> draft(p, 0);
            case BOON_RARE -> draft(p, 1);
            case FRAGMENTS -> {
                award(10 + depth());
                done(p);
            }
            case HEAL -> {
                p.setHealth(Math.min(p.getMaxHealth(), p.getHealth() + p.getMaxHealth() * 0.4f));
                say(p, "The room mends you.", false);
                done(p);
            }
            case VITALITY -> {
                build.vitality++;
                build.apply(p);
                say(p, "Your vigor grows (+1 heart).", false);
                done(p);
            }
            default -> done(p);
        }
    }

    private void done(ServerPlayer p) {
        state = State.DOORS;
        if (cur.mutator() == Mutator.FRENZY) award(8);
        int next = roomIdx + 1;
        offers = next < Plan.ROOMS ? plan.offers(floor, next) : plan.offers(floor + 1, 0);
        room.carveDoors(level, offers.size());
        for (int i = 0; i < offers.size(); i++) {
            Plan.Offer of = offers.get(i);
            MutableComponent t = Component.literal(of.kind().label).withStyle(net.minecraft.ChatFormatting.GOLD);
            if (next >= Plan.ROOMS) t = Component.literal(themes.get(Math.min(floor + 1, themes.size() - 1)).name() + "\n").withStyle(net.minecraft.ChatFormatting.AQUA).append(t);
            if (of.reward() != Reward.NONE) t.append(Component.literal("\n" + of.reward().label).withStyle(net.minecraft.ChatFormatting.WHITE));
            if (of.mutator() != null) t.append(Component.literal("\n" + of.mutator().label).withStyle(net.minecraft.ChatFormatting.RED));
            int dx = room.doorX(i, offers.size());
            label(room.o.offset(dx, 3, -room.half), t, 0.5);
        }
        say(p, offers.size() == 1 ? "A way down opens." : "Choose a door.", false);
    }

    private void doors(ServerPlayer p) {
        int rx = p.getBlockX() - o.getX(), rz = p.getBlockZ() - o.getZ();
        if (rz > -room.half - 1) return;
        for (int i = 0; i < offers.size(); i++) {
            if (Math.abs(rx - room.doorX(i, offers.size())) > 1) continue;
            Plan.Offer pick = offers.get(i);
            plan.took(pick);
            if (++roomIdx >= Plan.ROOMS) {
                roomIdx = 0;
                floor++;
            }
            p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 25, 0, false, false));
            enter(p, pick, false);
            return;
        }
    }

    // ---- entering a room ----

    private void enter(ServerPlayer p, Plan.Offer of, boolean first) {
        clearRoomState();
        endHazards();
        if (room != null) room.clear(level);
        cur = of;
        Theme t = themes.get(Math.min(floor, themes.size() - 1));
        RoomKind k = of.kind();
        Blueprint.Layout lay = k == RoomKind.BOSS ? Blueprint.Layout.COLOSSEUM : !k.fights ? Blueprint.Layout.HALL : pickLayout(t);
        if (k.fights && k != RoomKind.BOSS) lastLayout = lay;
        int half = switch (k) {
            case BOSS, GUARDIAN -> 17;
            case ELITE, AMBUSH -> 14;
            case COMBAT -> new int[]{11, 14, 17}[rnd.nextInt(3)];
            default -> 11;
        };
        half = Math.max(half, switch (lay) {
            case GAUNTLET -> 17;
            case CHASM, ARCHIPELAGO, COLOSSEUM, ZIGGURAT -> 14;
            default -> 11;
        });
        Blueprint bp = Blueprint.make(lay, half, new java.util.Random(rnd.nextLong()));
        hazards = k.fights && k != RoomKind.BOSS ? Hazard.choose(t, bp, depth(), k == RoomKind.ELITE || k == RoomKind.GUARDIAN ? 1 : 0, rnd) : List.of();
        int height = k == RoomKind.BOSS ? 14 : Math.max(8, bp.maxFloor() + 6) + (k == RoomKind.GUARDIAN ? 2 : 0);
        room = Room.build(level, o, t, bp, height, of.mutator() == Mutator.DARKNESS, rnd);
        hctx = new Hazard.Ctx(level, room, t.trap(), depth(), rnd);
        BlockPos s = room.start();
        p.teleportTo(level, s.getX() + 0.5, s.getY(), s.getZ() + 0.5, 180f, 0f);
        level.sendParticles(ParticleTypes.PORTAL, s.getX() + 0.5, s.getY() + 1, s.getZ() + 0.5, 30, 0.5, 1, 0.5, 0.1);
        String head = (first || roomIdx == 0 ? t.name() + ". " : "") + (of.mutator() != null ? of.mutator().label + ". " : "");
        if (!head.isEmpty()) {
            p.displayClientMessage(Component.literal(head.trim()), true);
            hold = 50;
        }
        mobs.clear();
        waves.clear();
        wait = FIGHT_DELAY;
        switch (k) {
            case COMBAT -> {
                waves.addAll(director.waves(t, depth(), false, false, unquiet, rnd));
                state = State.FIGHT;
            }
            case ELITE -> {
                waves.addAll(director.waves(t, depth(), true, false, unquiet, rnd));
                state = State.FIGHT;
            }
            case GUARDIAN -> {
                waves.addAll(director.waves(t, depth(), false, true, unquiet, rnd));
                state = State.FIGHT;
            }
            case AMBUSH -> {
                waves.addAll(director.waves(t, depth() + 2, false, false, unquiet, rnd));
                level.setBlock(room.center(), Blocks.CHEST.defaultBlockState(), 2 | 16);
                label(room.center().above(1), Component.literal("?").withStyle(net.minecraft.ChatFormatting.GOLD), 0.8);
                state = State.WAIT;
            }
            case BOON -> draft(p, 1);
            case CURSE -> bargain(p);
            case REST -> rest(p);
            case BOSS -> boss(p);
        }
    }

    private Blueprint.Layout pickLayout(Theme t) {
        List<Blueprint.Layout> l = new ArrayList<>(t.layouts());
        if (l.size() > 1) l.remove(lastLayout);
        return l.get(rnd.nextInt(l.size()));
    }

    private void boss(ServerPlayer p) {
        MemoryData.Trial trial = MemoryData.trial(tier, rnd);
        UUID id = trial == null ? null : MemoryRealm.spawn(level, o, trial, unquiet);
        if (id == null) {
            GroidCinematics.LOG.warn("[delve] no boss could be made for {}; the delve ends in a win", tier.id);
            bossGone = 40;
        }
        boss = id;
        state = State.BOSS;
        say(p, "Something waits at the end.", true);
    }

    // ---- pedestals: the player chooses by standing on one ----

    private void draft(ServerPlayer p, int shift) {
        state = State.PICK;
        List<Boon> offer = build.draft(3, shift, rnd);
        if (offer.isEmpty()) {
            done(p);
            return;
        }
        pedestals(offer.size() + 1);
        for (int i = 0; i < offer.size(); i++) {
            Boon b = offer.get(i);
            ped(i, offer.size() + 1, boonText(b), () -> {
                take(p, b);
                return true;
            });
        }
        int cost = 10 + 5 * rerolls;
        ped(offer.size(), offer.size() + 1, Component.literal("Reroll\n" + cost + " Fragments").withStyle(net.minecraft.ChatFormatting.GRAY), () -> {
            if (fragments < cost) {
                say(p, "Not enough Fragments (" + cost + ").", true);
                return false;
            }
            fragments -= cost;
            rerolls++;
            clearPeds();
            draft(p, shift);
            return false;                                              // the new pedestals are up already
        });
    }

    private void bargain(ServerPlayer p) {
        state = State.PICK;
        List<Boon> curses = new ArrayList<>(DelveData.curses());
        curses.removeAll(build.curses);
        Collections.shuffle(curses, new java.util.Random(rnd.nextLong()));
        int n = Math.min(2, curses.size());
        pedestals(n + 1);
        for (int i = 0; i < n; i++) {
            Boon c = curses.get(i);
            List<Boon> d = build.draft(1, 1, rnd);
            if (d.isEmpty()) continue;
            Boon b = d.get(0);
            ped(i, n + 1, Component.literal("Bargain\n").withStyle(net.minecraft.ChatFormatting.DARK_RED).append(Component.literal(c.name() + ": " + c.desc() + "\n").withStyle(net.minecraft.ChatFormatting.RED))
                    .append(boonText(b)), () -> {
                build.curses.add(c);
                take(p, b);
                return true;
            });
        }
        ped(n, n + 1, Component.literal("Decline").withStyle(net.minecraft.ChatFormatting.GRAY), () -> {
            done(p);
            return true;
        });
    }

    private void rest(ServerPlayer p) {
        state = State.PICK;
        pedestals(2);
        ped(0, 2, Component.literal("Rest\nHeal 60%, lift a curse").withStyle(net.minecraft.ChatFormatting.GREEN), () -> {
            p.setHealth(Math.min(p.getMaxHealth(), p.getHealth() + p.getMaxHealth() * 0.6f));
            if (!build.curses.isEmpty()) build.curses.remove(0);
            build.apply(p);
            done(p);
            return true;
        });
        ped(1, 2, Component.literal("Meditate\n20 Fragments: full heal, lift all curses").withStyle(net.minecraft.ChatFormatting.AQUA), () -> {
            if (fragments < 20) {
                say(p, "Not enough Fragments (20).", true);
                return false;
            }
            fragments -= 20;
            p.setHealth(p.getMaxHealth());
            build.curses.clear();
            build.apply(p);
            done(p);
            return true;
        });
    }

    private void take(ServerPlayer p, Boon b) {
        build.add(b);
        build.apply(p);
        say(p, b.name() + " (" + b.family() + ")", false);
        done(p);
    }

    private static MutableComponent boonText(Boon b) {
        return Component.literal(b.name() + " [" + b.family() + "]\n").withStyle(net.minecraft.ChatFormatting.getByName(b.rarity().color))
                .append(Component.literal(b.desc()).withStyle(net.minecraft.ChatFormatting.WHITE));
    }

    private void pedestals(int n) {
        for (int i = 0; i < n; i++) {
            BlockPos at = room.pedestal(i, n).below();
            for (int y = 1; y <= 3; y++) Room.set(level, at.above(y), Blocks.AIR.defaultBlockState());
            Room.set(level, at, room.theme.accent().defaultBlockState());
        }
    }

    private void ped(int i, int n, Component text, BooleanSupplier pick) {
        BlockPos at = room.pedestal(i, n);
        peds.add(new Ped(at, label(at.above(2), text, 0.5), pick));
    }

    private void pick(ServerPlayer p) {
        if (pedCooldown > 0) return;
        for (Ped d : new ArrayList<>(peds)) {
            double dx = p.getX() - (d.pos().getX() + 0.5), dz = p.getZ() - (d.pos().getZ() + 0.5);
            if (dx * dx + dz * dz > 1.7 || Math.abs(p.getY() - d.pos().getY()) > 2) continue;
            pedCooldown = 30;
            int before = peds.size();
            boolean taken = d.pick().getAsBoolean();
            if (taken) clearPeds();
            else if (peds.size() == before) pedCooldown = 40;
            return;
        }
    }

    private void clearPeds() {
        for (Ped d : peds) {
            d.label().discard();
            Room.set(level, d.pos().below(), room.theme.floor().isEmpty() ? Blocks.STONE_BRICKS.defaultBlockState() : room.theme.floor().get(0).defaultBlockState());
        }
        peds.clear();
    }

    private void clearRoomState() {
        for (Entity e : labels) e.discard();
        labels.clear();
        peds.clear();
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
        String t = themes.get(Math.min(floor, themes.size() - 1)).name();
        p.displayClientMessage(Component.literal(t + "  Floor " + (floor + 1) + "/" + Plan.FLOORS + "  Room " + (roomIdx + 1) + "/" + Plan.ROOMS + "  Fragments " + fragments
                + (build.curses.isEmpty() ? "" : "  Curses " + build.curses.size()) + (mobs.isEmpty() ? "" : "  Foes " + mobs.size())), true);
    }

    // ---- dev ----

    /** Dev: ends the current fight at once. */
    public void skip() {
        for (UUID id : new ArrayList<>(mobs)) {
            Entity e = level.getEntity(id);
            if (e != null) e.discard();
        }
        waves.clear();
        wait = 0;
    }

    /** Dev: moves the run on one step the way a player would (stands in the ambush, on a pedestal, in a door), or ends a fight. */
    public void advance(ServerPlayer p) {
        if (room == null) return;
        switch (state) {
            case WAIT -> go(p, room.center());
            case FIGHT -> skip();
            case PICK -> {
                if (!peds.isEmpty()) go(p, peds.get(0).pos());
            }
            case DOORS -> go(p, room.o.offset(room.doorX(0, offers.size()), 1, -room.half - 1));
            default -> { }
        }
    }

    private void go(ServerPlayer p, BlockPos at) {
        p.teleportTo(level, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, p.getYRot(), 0f);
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
        return "floor " + (floor + 1) + " room " + (roomIdx + 1) + " " + (cur == null ? "-" : cur.kind().label) + " " + (room == null ? "-" : room.bp.layout) + " state " + state + " fragments " + fragments + " boons " + build.stacks + " curses " + build.curses.size();
    }
}
