package com.groid.cinematics.memory;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The way into a memory (docs/proposals/POST_AZAZEL.md). One void dimension; each run gets its own {@link Plots plot}. A memory boss ({@link Kind#TRIAL}) is a
 * {@link Duel}: an {@link Arena room}, one boss, the player in their own gear with their stats capped. A Delve or the Labyrinth puts a {@link Kit} in place of the
 * player's own gear (kept in the {@link Journal}). Win: the boss dies, the gear comes back, the reward is paid. Lose or leave: the gear comes back, nothing is
 * paid, the orb is gone. Disconnect or crash: the gear comes back and the orb is refunded.
 */
public final class MemoryRealm {
    public static final ResourceKey<Level> DIM = ResourceKey.create(Registries.DIMENSION, GroidCinematics.id("memory"));
    /** The tag on a memory's boss: no fight, no ledger, no loot ({@code BossRoster.summon}). */
    public static final String TAG = "groid.memory";
    private static final UUID BUFF = UUID.fromString("5b2d7f1e-3c40-4a9b-8f6d-1e0a7c9b2d44");
    private static final int CLEAR_DELAY = 100, LIMIT_TICKS = 20 * 60 * 20;
    /** A delve's clock (it is on the HUD and warns: docs/delve/OVERHAUL.md section 1): roomy, for the Dread is what makes time count. */
    public static final int DELVE_LIMIT_TICKS = 20 * 60 * 75;
    private static final Map<UUID, Run> RUNS = new HashMap<>();

    /** What a memory is: a boss room, or the maze with the hunter. */
    public enum Kind { TRIAL, LABYRINTH, DELVE }

    enum Outcome { WON, LOST, ABANDONED }

    private static final class Run {
        final UUID player;
        final int slot;
        final BlockPos origin;
        final OrbTier tier;
        final boolean unquiet;
        final long start;
        UUID boss;
        Labyrinth lab;
        com.groid.cinematics.memory.delve.Delve delve;
        long endAt = -1;
        int found;                                                      // blocks from the origin the orb was found (its rating)
        int pact;                                                       // the delve's Pact, from the orb
        boolean woke;                                                   // the delve was left at a Wake pedestal
        int gone;                                                       // ticks the boss has been missing or dead
        boolean won;
        boolean timedOut;
        net.minecraft.nbt.CompoundTag orbTag;                           // what the orb carried: a refund gives it back whole

        Run(UUID player, int slot, BlockPos origin, OrbTier tier, boolean unquiet, long start) {
            this.player = player;
            this.slot = slot;
            this.origin = origin;
            this.tier = tier;
            this.unquiet = unquiet;
            this.start = start;
        }
    }

    private MemoryRealm() {}

    /** The player's delve, or null (for tests and commands). */
    public static com.groid.cinematics.memory.delve.Delve delve(ServerPlayer p) {
        Run run = RUNS.get(p.getUUID());
        return run == null ? null : run.delve;
    }

    /** The player's Labyrinth, or null (for tests). */
    public static Labyrinth labyrinth(ServerPlayer p) {
        Run run = RUNS.get(p.getUUID());
        return run == null ? null : run.lab;
    }

    public static boolean in(ServerPlayer p) {
        return RUNS.containsKey(p.getUUID());
    }

    /** What an orb opens: a Delve ({@code delveChance}, when a room set can be built), else the Labyrinth ({@code labyrinthChance}) or a boss room. */
    private static Kind roll(ServerPlayer p) {
        if (com.groid.cinematics.memory.delve.Delve.available() && p.getRandom().nextDouble() < com.groid.cinematics.CineConfig.DELVE_CHANCE.get()) return Kind.DELVE;
        return p.getRandom().nextDouble() < com.groid.cinematics.CineConfig.LABYRINTH_CHANCE.get() ? Kind.LABYRINTH : Kind.TRIAL;
    }

    /** Starts a memory for {@code p}; true when it began (the orb is then spent). */
    public static boolean enter(ServerPlayer p, OrbTier tier, boolean unquiet) {
        return enter(p, tier, unquiet, false);
    }

    /** {@code force}: an operator's command, which ignores the {@link Unlock lock}. */
    public static boolean enter(ServerPlayer p, OrbTier tier, boolean unquiet, boolean force) {
        return enter(p, tier, unquiet, force, null);
    }

    /** {@code kind} null: rolled (the {@code labyrinthChance}). */
    public static boolean enter(ServerPlayer p, OrbTier tier, boolean unquiet, boolean force, Kind kind) {
        return enter(p, tier, unquiet, force, kind, 0);
    }

    /** {@code pact}: the orb's Pact level (docs/delve/ROGUELIKE.md §4); only a delve reads it. */
    public static boolean enter(ServerPlayer p, OrbTier tier, boolean unquiet, boolean force, Kind kind, int pact) {
        return enter(p, tier, unquiet, force, kind, pact, ItemStack.EMPTY);
    }

    /**
     * {@code orb}: the orb used, for its facet (docs/delve/OVERHAUL.md section 6). An orb with a Pact or a facet always opens a delve: you asked for one. A plain orb stays a mystery.
     */
    public static boolean enter(ServerPlayer p, OrbTier tier, boolean unquiet, boolean force, Kind kind, int pact, ItemStack orb) {
        MinecraftServer server = p.server;
        com.groid.cinematics.memory.delve.Facet facet = orb.isEmpty() ? null : com.groid.cinematics.memory.delve.Facet.of(orb);
        if (kind == null && (pact > 0 || facet != null) && com.groid.cinematics.memory.delve.Delve.available()) kind = Kind.DELVE;
        if (!force && !Unlock.open(server)) return no(p, "The memories do not stir.");
        boolean fromHall = HANDOFF.contains(p.getUUID());                                       // a hall altar's portal: the hall's own journal is taken over
        if (Hall.in(p) && !fromHall) return false;                                              // in the hall an orb is laid on a shrine, not used
        if (RUNS.containsKey(p.getUUID()) || p.level().dimension().equals(DIM) && !fromHall) return no(p, "You are already in a memory.");
        if (Journal.exists(p) && !fromHall) return no(p, "Your last run has not finished closing. Log out and back in.");
        ServerLevel mem = server.getLevel(DIM);
        if (mem == null) return no(p, "The dungeon is not in this world.");
        Kind what = kind != null ? kind : roll(p);
        if (what == Kind.TRIAL)                                                                 // a memory boss: the Memory Hall, where the player chooses which (docs/delve/MEMORY_HALL.md)
            return Hall.enter(p, tier, unquiet, orb.isEmpty() || orb.getTag() == null ? null : orb.getTag()) || no(p, "The hall could not be opened. Your orb is kept.");
        MemoryData.Trial trial = what == Kind.TRIAL ? MemoryData.trial(tier, p.getRandom()) : null;
        if (what == Kind.TRIAL && trial == null) return no(p, "This orb cannot open anything right now.");
        Prepared pre = fromHall && what == Kind.DELVE ? PREPARED.remove(p.getUUID()) : null;      // a dungeon built ahead of the player (the hall's portal waited for it)
        int slot = pre != null ? pre.slot : Plots.take();
        if (slot < 0) return no(p, "The memories are all taken. Try again in a moment.");
        boolean own = what == Kind.TRIAL;                                                       // a memory boss: one on one in your own gear, capped (docs/delve/MEMORY_HALL.md)
        if (!(fromHall ? Journal.promote(p) : Journal.save(p, tier, unquiet, orb.isEmpty() || orb.getTag() == null ? null : orb.getTag(), own))) {
            Plots.free(slot);
            return no(p, "Your gear could not be set aside. Nothing was taken.");
        }
        BlockPos o = Plots.origin(slot);
        GroidCinematics.LOG.info("[memory] {} enters a{} {} memory: {} (plot {})", p.getGameProfile().getName(), unquiet ? "n unquiet" : "", tier.id, what == Kind.DELVE ? "a delve" : what == Kind.LABYRINTH ? "the labyrinth" : trial.boss(), slot);
        Run run = new Run(p.getUUID(), slot, o, tier, unquiet, server.overworld().getGameTime());
        try {
            if (!own) Journal.strip(p);
            if (what == Kind.DELVE) {
                if (pre != null) {
                    run.delve = pre.delve;
                    run.delve.unpark();
                } else {
                    run.delve = new com.groid.cinematics.memory.delve.Delve(mem, o, tier, unquiet, p.getRandom(), p.getUUID());
                    Object[] next = NEXT_DUNGEON.remove(p.getUUID());
                    if (next != null) run.delve.dungeon((String) next[0], (Integer) next[1]);
                }
                run.pact = pact;
                run.found = orb.isEmpty() ? 0 : com.groid.cinematics.memory.delve.Rating.found(orb);
                run.delve.rating(run.found);
                run.delve.pact(pact);
                run.delve.orb(facet, orb.isEmpty() ? "" : com.groid.cinematics.memory.delve.Facet.set(orb));
                Kit.give(p);
                run.delve.start(p);
            } else if (what == Kind.LABYRINTH) {
                run.lab = new Labyrinth(mem, o, unquiet, p.getRandom());
                Kit.bare(p);
                Vec3 s = run.lab.start();
                p.teleportTo(mem, s.x, s.y, s.z, -90f, 0f);
            } else {
                Arena.build(mem, o);
                p.teleportTo(mem, o.getX() + 0.5, o.getY() + 1, o.getZ() + Arena.R - 4 + 0.5, 180f, 0f);
                run.boss = spawn(mem, o, trial, unquiet);
                if (run.boss != null && mem.getEntity(run.boss) instanceof Mob m) Duel.begin(p, m, trial.health(), trial.damage(), 0);   // the same fight every time
            }
        } catch (RuntimeException e) {
            GroidCinematics.LOG.error("[memory] the run could not start for {}", p.getGameProfile().getName(), e);
            RUNS.put(p.getUUID(), run);
            finish(run, Outcome.LOST, true);                              // the orb is kept: this returns false
            return no(p, "The dungeon could not be built. Your orb is kept.");
        }
        if (what == Kind.TRIAL && run.boss == null) {
            RUNS.put(p.getUUID(), run);
            finish(run, Outcome.LOST, true);
            return no(p, "The dungeon could not be built. Your orb is kept.");
        }
        RUNS.put(p.getUUID(), run);
        Journal.settle(p);                                                                      // the run has begun: the orb is spent, win, loss, logout or crash (no refund)
        p.displayClientMessage(Component.literal(unquiet ? "An Unquiet run." : "The run begins."), true);
        return true;
    }

    /** A delve laid out ahead of its player in the Memory Hall: its plot and the run, waiting for them to step through the portal. */
    private record Prepared(int slot, com.groid.cinematics.memory.delve.Delve delve) {}

    private static final Map<UUID, Prepared> PREPARED = new HashMap<>();

    /**
     * The Memory Hall's portal waits for this: the player's delve (the dungeon set by {@link #nextDungeon}, else the Portal's pick) is chosen and its first floor
     * built in a free plot, with nobody in it. True when it stands; false (nothing kept) when it cannot be built. The player's gear is untouched until they step through.
     */
    static boolean prepareFromHall(ServerPlayer p, OrbTier tier, boolean unquiet, int pact, ItemStack orb) {
        if (PREPARED.containsKey(p.getUUID())) return true;
        ServerLevel mem = p.server.getLevel(DIM);
        if (mem == null || !com.groid.cinematics.memory.delve.Delve.available()) return false;
        int slot = Plots.take();
        if (slot < 0) return false;
        com.groid.cinematics.memory.delve.Facet facet = orb.isEmpty() ? null : com.groid.cinematics.memory.delve.Facet.of(orb);
        com.groid.cinematics.memory.delve.Delve d = null;
        try {
            d = new com.groid.cinematics.memory.delve.Delve(mem, Plots.origin(slot), tier, unquiet, p.getRandom(), p.getUUID());
            Object[] next = NEXT_DUNGEON.remove(p.getUUID());
            if (next != null) d.dungeon((String) next[0], (Integer) next[1]);
            d.pact(pact);
            d.rating(orb.isEmpty() ? 0 : com.groid.cinematics.memory.delve.Rating.found(orb));
            d.orb(facet, orb.isEmpty() ? "" : com.groid.cinematics.memory.delve.Facet.set(orb));
            d.prebuild(p);
            PREPARED.put(p.getUUID(), new Prepared(slot, d));
            GroidCinematics.LOG.info("[memory] {}'s dungeon is built ahead (plot {})", p.getGameProfile().getName(), slot);
            return true;
        } catch (RuntimeException e) {
            GroidCinematics.LOG.error("[memory] the dungeon could not be built ahead for {}", p.getGameProfile().getName(), e);
            if (d != null) d.discardPrebuilt();
            Plots.free(slot);
            return false;
        }
    }

    /** The prebuilt dungeon of {@code player} was not entered: it is taken down and its plot freed. */
    static void discardPrepared(UUID player) {
        Prepared pre = PREPARED.remove(player);
        if (pre == null) return;
        pre.delve.discardPrebuilt();
        Plots.free(pre.slot);
    }

    static boolean prepared(UUID player) {
        return PREPARED.containsKey(player);
    }

    private static final java.util.Set<UUID> HANDOFF = new java.util.HashSet<>();

    /**
     * A portal in the Memory Hall (an altar of a dungeon, or the Portal): the player, who kept their own body there, goes into a delve with the orb they laid.
     * The dungeon is the one set by {@link #nextDungeon}, else the Portal's pick. False (the player stays in the hall, or is sent home by the failed run) if it cannot start.
     */
    static boolean enterFromHall(ServerPlayer p, OrbTier tier, boolean unquiet, int pact, ItemStack orb) {
        HANDOFF.add(p.getUUID());
        try {
            return enter(p, tier, unquiet, true, Kind.DELVE, pact, orb);       // forced: they are already in the hall, which the lock let them into
        } finally {
            HANDOFF.remove(p.getUUID());
        }
    }

    /** Dev: the dungeon and Descent the player's next delve is built in (consumed by {@link #enter}). */
    private static final Map<UUID, Object[]> NEXT_DUNGEON = new HashMap<>();

    public static void nextDungeon(UUID player, String set, int descent) {
        NEXT_DUNGEON.put(player, new Object[]{set, descent});
    }

    static void clearNext(UUID player) {
        NEXT_DUNGEON.remove(player);
    }

    private static boolean no(ServerPlayer p, String why) {
        p.displayClientMessage(Component.literal(why), true);
        return false;
    }

    public static UUID spawn(ServerLevel mem, BlockPos o, MemoryData.Trial trial, boolean unquiet) {
        var type = ForgeRegistries.ENTITY_TYPES.getValue(trial.boss());
        Entity e = type == null ? null : type.create(mem);
        if (e == null) return null;
        e.moveTo(o.getX() + 0.5, o.getY() + 1, o.getZ() - 8 + 0.5, 0f, 0f);
        e.addTag(TAG);
        if (e instanceof Mob m) {
            m.setPersistenceRequired();
            m.finalizeSpawn(mem, mem.getCurrentDifficultyAt(o), MobSpawnType.EVENT, null, null);
            buff(m, Attributes.MAX_HEALTH, trial.health() * (unquiet ? 1.5 : 1.0));
            buff(m, Attributes.ATTACK_DAMAGE, trial.damage() * (unquiet ? 1.5 : 1.0));
            m.setHealth(m.getMaxHealth());
        }
        mem.addFreshEntity(e);
        return e.getUUID();
    }

    private static void buff(Mob m, Attribute a, double mult) {
        AttributeInstance in = m.getAttribute(a);
        if (in != null && mult > 1.0) in.addPermanentModifier(new AttributeModifier(BUFF, "memory", mult - 1.0, AttributeModifier.Operation.MULTIPLY_TOTAL));
    }

    /** Ends {@code run}: the player's gear back, where they stood, the reward if won, the orb if the run was cut short; the plot cleared and freed. */
    private static void finish(Run run, Outcome how, boolean teleport) {
        RUNS.remove(run.player);
        MinecraftServer server = net.minecraftforge.server.ServerLifecycleHooks.getCurrentServer();
        ServerPlayer p = server == null ? null : server.getPlayerList().getPlayer(run.player);
        if (p != null) {
            Duel.end(p);
            if (how != Outcome.ABANDONED) Journal.settle(p);
            CompoundTag j = Journal.restore(p);
            if (j != null) {
                if (teleport) back(p, j);
                else p.getPersistentData().put(RETURN, j.copy());
                if (run.delve != null && how != Outcome.ABANDONED) payDelve(p, run, how);
                else if (how == Outcome.WON) pay(p, run);
                else if (how == Outcome.ABANDONED && j.getBoolean("refund")) give(p, Orbs.refund(j, run.tier, run.unquiet));   // only a run that never began (settled once it does)
                if (run.delve != null && how == Outcome.ABANDONED && run.delve.bankSpent() > 0) {      // a run cut short gives back what its starting shop took
                    com.groid.cinematics.memory.delve.Remembrance.of(p.server, p.getUUID()).carried += run.delve.bankSpent();
                    com.groid.cinematics.memory.delve.Remembrance.changed(p.server);
                }
            }
        }
        ServerLevel mem = server == null ? null : server.getLevel(DIM);
        if (run.delve != null) run.delve.clear(p);
        else if (run.lab != null) run.lab.clear();
        else if (mem != null) Arena.clear(mem, run.origin);
        Plots.free(run.slot);
    }

    private static final String RETURN = "groid_memory_return";

    private static void back(ServerPlayer p, CompoundTag j) {
        ServerLevel to = p.server.getLevel(Journal.dim(j));
        if (to == null) to = p.server.overworld();
        p.teleportTo(to, j.getDouble("x"), j.getDouble("y"), j.getDouble("z"), j.getFloat("yRot"), j.getFloat("xRot"));
    }

    private static void pay(ServerPlayer p, Run run) {
        for (ItemStack s : MemoryData.reward(run.tier, run.unquiet, p.getRandom())) give(p, s);
        if (run.unquiet) give(p, com.groid.cinematics.added.beast.BeastLoot.bonusGem(p.getRandom()));   // Unquiet: a beast gem on top
        p.displayClientMessage(Component.literal("Run cleared."), true);
    }

    /**
     * A delve's payout (docs/delve/ROGUELIKE.md §3): the Spoils banked, scaled by how it ended (a win x1.5, a wake x1, a loss half), the Pact and
     * Unquiet; the tier's reward table is a 40-point run. Echoes go to the player's Remembrance whatever the end, and a win may open the next Pact.
     */
    private static void payDelve(ServerPlayer p, Run run, Outcome how) {
        var sp = run.delve.spoils();
        var end = run.woke ? com.groid.cinematics.memory.delve.Spoils.End.WOKE
                : how == Outcome.WON ? com.groid.cinematics.memory.delve.Spoils.End.WON : com.groid.cinematics.memory.delve.Spoils.End.LOST;
        var facet = run.delve.facet();
        int paid = (int) Math.floor(sp.paid(end, run.pact, run.unquiet) * (facet == null ? 1 : facet.spoils));
        int echoes = sp.echoes(run.pact);
        var rec = com.groid.cinematics.memory.delve.Remembrance.of(p.server, p.getUUID());
        int pactBefore = rec.pact;
        rec.carried = com.groid.cinematics.memory.delve.Bank.afterRun(rec.carried, run.delve.fragments(), run.delve.deep(), run.unquiet);   // a quarter of what is left (an Unquiet run: all of it, death too), into the bank
        rec.ended(echoes, end == com.groid.cinematics.memory.delve.Spoils.End.WON, run.pact);
        com.groid.cinematics.memory.delve.Remembrance.changed(p.server);
        rec.log(run.delve.theme().name() + "|" + run.delve.className() + "|" + run.pact + "|" + end + "|" + run.delve.floorReached() + "|" + paid + "|" + echoes + "|" + run.delve.boonsHeld());
        run.delve.tally(rec, end);
        for (String news : run.delve.unlocked()) p.sendSystemMessage(Component.literal(news).withStyle(net.minecraft.ChatFormatting.GOLD));
        List<com.groid.cinematics.memory.delve.Deeds.Deed> deeds = com.groid.cinematics.memory.delve.Deeds.settle(rec);
        com.groid.cinematics.memory.delve.Remembrance.changed(p.server);
        List<ItemStack> payout = new ArrayList<>();
        if (paid > 0) {
            payout.addAll(MemoryData.reward(run.tier, paid / 40.0, run.pact, com.groid.cinematics.memory.delve.Rating.of(run.tier, run.found), facet, p.getRandom()));
            payout.addAll(MemoryData.gems(run.tier, MemoryData.gemCount(paid) + run.delve.gemsOwed(), false, p.getRandom()));
            if (end == com.groid.cinematics.memory.delve.Spoils.End.WON) payout.addAll(MemoryData.gems(run.tier, 1, true, p.getRandom()));   // the boss's cache: a step up
        }
        if (end == com.groid.cinematics.memory.delve.Spoils.End.WON && p.getRandom().nextDouble() < MemoryData.orbBack(run.pact)) payout.add(Orbs.roll(run.tier, p.getRandom(), run.found));
        if (run.unquiet) payout.add(com.groid.cinematics.added.beast.BeastLoot.bonusGem(p.getRandom()));
        payout.removeIf(ItemStack::isEmpty);   // Unquiet: a beast gem on top, however it ended
        List<String> itemLines = new ArrayList<>();
        for (ItemStack s : payout) {
            itemLines.add(s.save(new CompoundTag()).toString());
            give(p, s);
        }
        List<String> deedLines = new ArrayList<>();
        for (var d : deeds) {
            deedLines.add(d.name() + (d.echoes() > 0 ? " +" + d.echoes() : ""));
        }
        com.groid.cinematics.core.net.CineNetwork.CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> p),
                new com.groid.cinematics.core.net.CineNetwork.OpenDelveBook(1, run.delve.summary(end, paid, echoes, itemLines, deedLines, run.timedOut, rec.pact > pactBefore ? "Difficulty " + rec.pact : "")));
        GroidCinematics.LOG.info("[delve] {} ends ({}): {} points banked, {} paid, {} echoes, pact {}", p.getGameProfile().getName(), end, sp.points(), paid, echoes, run.pact);
    }

    private static void give(ServerPlayer p, ItemStack s) {
        if (s.isEmpty()) return;
        if (!p.getInventory().add(s)) p.drop(s, false);
    }

    // ---- the events (MemoryEvents) ----

    static void tick(MinecraftServer server) {
        if (RUNS.isEmpty()) return;
        long now = server.overworld().getGameTime();
        for (Run run : new ArrayList<>(RUNS.values())) {
            if (run.endAt > 0 && now >= run.endAt) finish(run, run.won ? Outcome.WON : Outcome.LOST, true);
            else if (run.endAt < 0 && now - run.start > (run.delve != null ? DELVE_LIMIT_TICKS : LIMIT_TICKS)) {
                run.timedOut = true;
                lose(run, "Time ran out.");
            }
            else if (server.getPlayerList().getPlayer(run.player) == null) finish(run, Outcome.ABANDONED, false);
            else if (run.endAt < 0 && run.delve != null) {
                ServerPlayer dp = server.getPlayerList().getPlayer(run.player);
                var r = run.delve.tick(dp);
                if (r == com.groid.cinematics.memory.delve.Delve.Result.WON) bossDied(dp, run);
                else if (r == com.groid.cinematics.memory.delve.Delve.Result.WOKE && !run.woke) {
                    run.woke = true;                                             // left at a Wake pedestal: paid as a wake, after the clear delay
                    run.won = true;
                    run.endAt = server.overworld().getGameTime() + 20;
                    dp.level().playSound(null, dp.blockPosition(), net.minecraft.sounds.SoundEvents.BEACON_DEACTIVATE, net.minecraft.sounds.SoundSource.PLAYERS, 1f, 1.2f);   // the summary says the rest
                }
                else if (r == com.groid.cinematics.memory.delve.Delve.Result.LOST && RUNS.containsKey(run.player)) lose(run, "You died.");
                else if (r == com.groid.cinematics.memory.delve.Delve.Result.BROKEN && RUNS.containsKey(run.player)) {
                    finish(run, Outcome.ABANDONED, true);                    // not the player's doing: back to the world, the orb returned
                    dp.displayClientMessage(Component.literal("Orb returned"), true);
                }
            } else if (run.endAt < 0 && run.lab != null) {
                ServerPlayer lp = server.getPlayerList().getPlayer(run.player);
                Labyrinth.Result r = run.lab.tick(lp);
                if (r == Labyrinth.Result.WON) bossDied(lp, run);
                else if (r == Labyrinth.Result.LOST && RUNS.containsKey(run.player)) lose(run, "It found you.");
            } else if (run.endAt < 0 && run.boss != null) {
                // a boss that dies in a way its death event never showed (a custom death, a discard): gone for three seconds is a clear
                ServerLevel mem = server.getLevel(DIM);
                Entity b = mem == null ? null : mem.getEntity(run.boss);
                run.gone = b == null || !b.isAlive() ? run.gone + 1 : 0;
                if (run.gone >= 60) bossDied(b != null ? b : server.getPlayerList().getPlayer(run.player), run);
            }
        }
    }

    static void bossDied(Entity boss) {
        for (Run run : new ArrayList<>(RUNS.values())) if (boss.getUUID().equals(run.boss)) bossDied(boss, run);
    }

    private static void bossDied(Entity any, Run run) {
        if (run.endAt >= 0) return;
        MinecraftServer server = any.level().getServer();
        run.won = true;
        run.endAt = server.overworld().getGameTime() + CLEAR_DELAY;
        ServerPlayer p = server.getPlayerList().getPlayer(run.player);
        if (p != null) p.displayClientMessage(Component.literal("Run cleared."), true);
    }

    /** True if the death was a memory's (cancel it): the run is lost, the player is whole. */
    static boolean playerDied(ServerPlayer p) {
        Run run = RUNS.get(p.getUUID());
        if (run == null) return false;
        if (run.delve != null && run.endAt < 0 && run.delve.secondWind(p)) return true;
        p.setHealth(p.getMaxHealth());
        lose(run, "You died.");
        return true;
    }

    static void lose(Run run, String why) {
        ServerPlayer p = net.minecraftforge.server.ServerLifecycleHooks.getCurrentServer().getPlayerList().getPlayer(run.player);
        finish(run, Outcome.LOST, true);
        if (p != null) p.displayClientMessage(Component.literal(why), true);
    }

    /** Dev test only: forgets the run as a server crash would (no restore, no cleanup); the journal stays on disk for {@link #loggedIn}. */
    public static void devCrash(ServerPlayer p) {
        Run run = RUNS.remove(p.getUUID());
        if (run != null) Plots.free(run.slot);
    }

    /** Admin: ends the player's memory as lost. */
    public static boolean leave(ServerPlayer p) {
        Run run = RUNS.get(p.getUUID());
        if (run == null) return false;
        lose(run, "You left the dungeon.");
        return true;
    }

    public static void loggedOut(ServerPlayer p) {
        Hall.loggedOut(p);
        Run run = RUNS.get(p.getUUID());
        if (run != null) finish(run, Outcome.ABANDONED, false);
    }

    /** At login: a journal left by a crash is put back (the orb refunded); a player left in the Memory dimension is sent out. */
    public static void loggedIn(ServerPlayer p) {
        CompoundTag j = Journal.restore(p);
        if (j != null) {
            if (j.getBoolean("refund")) {
                OrbTier t = OrbTier.valueOf(j.getString("tier").toUpperCase());
                give(p, Orbs.refund(j, t, j.getBoolean("unquiet")));
                p.displayClientMessage(Component.literal("Orb returned"), true);
            }
            back(p, j);
            p.getPersistentData().remove(RETURN);
        } else if (p.getPersistentData().contains(RETURN)) {
            back(p, p.getPersistentData().getCompound(RETURN));
            p.getPersistentData().remove(RETURN);
        } else if (p.level().dimension().equals(DIM)) {
            ServerLevel o = p.server.overworld();
            BlockPos s = o.getSharedSpawnPos();
            p.teleportTo(o, s.getX() + 0.5, s.getY() + 1, s.getZ() + 0.5, 0f, 0f);
        }
    }
}
