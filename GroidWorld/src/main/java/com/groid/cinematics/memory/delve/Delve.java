package com.groid.cinematics.memory.delve;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.core.net.CineNetwork;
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
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.BooleanSupplier;

/**
 * A delve (docs/delve/ENGINE.md §13): three floors of authored rooms, roamed freely. A fight room bars its doorways when you walk in and opens them
 * when its last foe falls; quiet rooms (shrine, altar, rest, treasure) wait for you. When a quota of the floor's fight rooms is cleared (the rest are optional) the way to its guardian opens;
 * beat it, take a boon, choose the way down. The last floor ends in a boss. {@link MemoryRealm} owns the run (journal, plot, time limit) and calls {@link #tick}
 * until it answers {@link Result#WON} or {@link Result#LOST}.
 */
public final class Delve {
    /** BROKEN: the run could not go on through no fault of the player (an error, a boss that could not be made): the orb is given back. */
    public enum Result { WON, LOST, BROKEN, WOKE }

    private enum State { ROAM, FIGHT, BOSS }

    /** A pedestal: stand on it to choose. {@code group}: the pedestals that go away together. */
    private record Ped(int group, BlockPos pos, @Nullable Entity label, @Nullable Entity icon, BooleanSupplier pick, Map<BlockPos, BlockState> restore, Shrines.Tier tier,
                       Reliquary.Shown shown) {}

    /** What the floor holds between its fights (FloorLife): breakables, traps, patrols, cracked walls, challenges, a locked room, the tally. */
    @Nullable private FloorLife life;

    private FloorLife.Host lifeHost() {
        return new FloorLife.Host() {
            public void award(int n, Vec3 at) {
                Delve.this.award(n, at);
            }

            public void find(BlockPos at, Shrines.Tier t) {
                Delve.this.find(at, t);
            }

            public void dropKey(Vec3 at) {
                Delve.this.dropKey(at);
            }

            public boolean spendKey(ServerPlayer p) {
                return Delve.this.spendKey(p);
            }

            @Nullable
            public Mob spawn(BlockPos at, boolean elite, ServerPlayer p) {
                Director.Spawn sp = elite ? director.hunter(theme, depth(), rnd) : director.one(theme, Math.max(0, depth() - 2), 5, rnd);   // the halls' foes run two depths soft: a walk must not be a fight
                return sp == null ? null : Spawner.spawn(level, at, sp, elite ? depth() : Math.max(0, depth() - 2), null, unquiet, p, director.boost());
            }

            public int depth() {
                return Delve.this.depth();
            }

            public boolean fighting() {
                return state != State.ROAM;
            }
        };
    }

    /** The reward the player last right-clicked, taken on the next tick (Reliquary: nothing is taken by walking over it). */
    @Nullable private Ped clicked;

    /** A heap of Fragments or a key lying on the floor: picked up by walking close (a Fragment never enters the inventory; a key does). */
    private record Pick(ItemEntity e, int value, boolean key, long born) {}

    private static final Map<UUID, Delve> ACTIVE = new HashMap<>();
    private static final int FIGHT_DELAY = 30;

    private final ServerLevel level;
    private final BlockPos o;
    private final OrbTier tier;
    private final boolean unquiet;
    private final RandomSource rnd;
    private final UUID player;
    private Theme theme;
    /** The Descent this run plays (1-3; docs/delve/PROGRESSION.md 4.1): it sets the floor count. */
    private int descent = 1;
    /** A dungeon chosen before {@link #start} (the Atlas or a dev command), or null: the Portal picks. */
    @Nullable
    private String chosenSet;
    private final List<String> unlocked = new ArrayList<>();
    private final Director director = new Director();
    private final Build build = new Build();
    private final List<Ped> peds = new ArrayList<>();
    private final List<Entity> labels = new ArrayList<>();
    private final List<Pick> pickups = new ArrayList<>();
    private final Map<Integer, List<Entity>> signs = new HashMap<>();
    /** Foes that wander the empty rooms between fights (docs/delve/FLOW.md): no doors bar, and each pays Fragments when it falls. */
    private record Wander(Mob m, int value, boolean garrison) {}

    private final List<Wander> wanderers = new ArrayList<>();

    private int floorNo = Math.max(0, Integer.getInteger("groidcine.delvefloor", 1) - 1), clearedHere, fragments, age, hold, rerolls, pedCooldown, groups;
    private boolean broken;                      // the boss could not be made: the run is called off
    private boolean gateOpen;                    // this floor's way to the guardian has been opened
    private State state = State.ROAM;
    private Plan.Route route = Plan.FIRST;
    private Floor floor;
    private Floor.Chamber fighting, last;
    @Nullable private Fight fight;
    private boolean offered;                     // an arena trial's round is won and its choice is on the pedestals
    private UUID boss;
    private int bossGone;
    private boolean minotaur;
    private int minotaurWake;
    @Nullable private Entity bossRef;
    private boolean ended;
    // the roguelike layer (docs/delve/ROGUELIKE.md): the Pact, the bank toward the payout, the player's Remembrance
    private int pact;
    private int evolveStep, evolvePath, gearPicks;
    private String sigItem = "";
    private final Spoils spoils = new Spoils();
    {
        spoils.bonus = () -> build.spoilsMult + Rating.REWARDS * rating();
    }
    private Remembrance.Record mem = new Remembrance.Record();
    private boolean woke, secondWindUsed, bossBanked;
    private int freeRerollFloor = -1;
    // the overhaul (docs/delve/OVERHAUL.md)
    @Nullable private Facet facet;
    private String keyedSet = "";
    private final List<Fight.BossRule> bossRules = new ArrayList<>();
    private final java.util.Set<String> goalsWon = new java.util.HashSet<>();
    private int elites, nemeses, bounties, reactions, gemsOwed, floorAge, dreadDue, huntersOwed, entranceGroup;
    private String lastHit = "", lastRoom = "";
    private CineNetwork.DelveClock lastClock;

    int depthNow() {
        return depth();
    }

    /** Fragments from a proc. */
    void pay(int n) {
        award(n);
    }

    /** A proc's arc between two foes. */
    void spark(Vec3 a, Vec3 b) {
        Vec3 d = b.subtract(a);
        int n = Math.max(2, (int) (d.length() * 2));
        for (int k = 0; k <= n; k++) {
            Vec3 q = a.add(d.scale(k / (double) n));
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, q.x, q.y, q.z, 1, 0, 0, 0, 0);
        }
    }

    /** A reaction went off: counted, and the first of its kind goes in the codex. */
    void reacted(ServerPlayer p, String name) {
        reactions++;
        if (mem.found.add("reaction:" + name)) {
            Remembrance.changed(p.server);
        } else p.displayClientMessage(Component.literal(name + "!").withStyle(net.minecraft.ChatFormatting.AQUA), true);
    }

    /** The player was struck: what by, for the summary; a fight's Untouched bounty. */
    void struck(net.minecraft.world.damagesource.DamageSource src) {
        if (fight != null) fight.struck = true;
        Entity by = src.getEntity();
        lastHit = by != null ? by.getDisplayName().getString() : src.getMsgId();
        if (last != null) lastRoom = last.kind.label;
    }

    /** A swap of gear changes what synergies count. */
    void gearChanged(ServerPlayer p) {
        build.apply(p);
    }

    private int found;

    /** Where the orb was found, in blocks (docs/delve/ROGUELIKE.md), set before {@link #start}: it sets the foes' level and raises Fragments and rewards. */
    public void rating(int blocks) {
        found = blocks;
        director.orbTier = tier;
        director.foundBlocks = blocks;
    }

    /** The orb's rating, 0 to orbRatingMax. */
    public int rating() {
        return Rating.of(tier, found);
    }

    /** The orb's facet, set before {@link #start}. */
    public void orb(@Nullable Facet f, String set) {
        facet = f;
        keyedSet = set == null ? "" : set;
    }

    @Nullable
    public Facet facet() {
        return facet;
    }

    /** What a fair end pays beyond the bank: gems owed by Nemeses. */
    public int gemsOwed() {
        return gemsOwed;
    }

    /** At a run's end: the counters deeds read (docs/delve/OVERHAUL.md section 7). */
    public void tally(Remembrance.Record r, Spoils.End end) {
        r.add("elites", elites);
        r.add("nemesis", nemeses);
        for (int i = 0; i <= pact; i++) r.add("nemesis.pact." + i, nemeses);
        r.add("bounties", bounties);
        r.add(Talents.XP + (build.cls == null ? Classes.WARRIOR : build.cls.base()), (spoils == null ? 0 : spoils.echoes(pact)) + 10 * Math.max(1, floorNo + 1) + (end == Spoils.End.WON ? 30 : 0));          // the class's XP (talents)
        r.add("reactions", reactions);
        if (end == Spoils.End.WOKE) r.add("wakes", 1);
        if (end == Spoils.End.WON) {
            r.add("clears", 1);
            r.add("clears.class." + (build.cls == null ? Classes.WARRIOR : build.cls.base()), 1);          // a variant earns its class's mastery
            r.add("clears.theme." + theme.id(), 1);
            unlocked.clear();
            unlocked.addAll(Descents.record(DelveData.tree(), r, theme.id(), descent, true, Descents.keeperRun(Descents.node(DelveData.tree(), theme.id()), descent)));
            for (int i = 0; i <= pact; i++) r.add("clears.pact." + i, 1);
            if (build.curses.size() >= 3) r.add("cursed_clears", 1);
            if (build.curses.size() >= 5) r.add("cursed5_clears", 1);
            String tc = build.cls == null ? Classes.WARRIOR : build.cls.base();                         // the class trials (docs/delve/ROGUELIKE.md)
            if (gearPicks == 0) r.add("trial1." + tc, 1);
            if (pact >= 3 && build.curses.size() >= 2) r.add("trial2." + tc, 1);
            if (pact >= 6) r.add("trial3." + tc, 1);
            if (goalsWon.containsAll(List.of("HOLD", "RITUAL", "WARD"))) r.add("all_goals", 1);
        }
    }

    /** The run summary as JSON: what you earned and, on a loss, what brought you down. {@code lines}: the payout in words. */
    public String summary(Spoils.End end, int paid, int echoes, List<String> items, List<String> deeds, boolean timedOut, String next) {
        com.google.gson.JsonObject v = new com.google.gson.JsonObject();
        v.addProperty("end", end.name());
        v.addProperty("next", next);
        v.addProperty("set", theme.name());
        v.addProperty("cls", className());
        v.addProperty("pact", pact);
        v.addProperty("facet", facet == null ? "" : facet.label);
        v.addProperty("floor", floorReached());
        v.addProperty("spoils", paid);
        v.addProperty("echoes", echoes);
        v.addProperty("carried", mem.carried);
        v.addProperty("elites", elites);
        v.addProperty("nemeses", nemeses);
        v.addProperty("bounties", bounties);
        v.addProperty("reactions", reactions);
        v.addProperty("killer", end == Spoils.End.LOST ? (timedOut ? "Time ran out" : lastHit.isEmpty() ? "You left the dungeon" : lastHit + (lastRoom.isEmpty() ? "" : " (" + lastRoom + ")")) : "");
        com.google.gson.JsonArray a = new com.google.gson.JsonArray();
        items.forEach(a::add);
        v.add("items", a);
        com.google.gson.JsonArray d = new com.google.gson.JsonArray();
        deeds.forEach(d::add);
        v.add("deeds", d);
        v.add("build", buildList());
        return v.toString();
    }

    private com.google.gson.JsonArray buildList() {
        com.google.gson.JsonArray b = new com.google.gson.JsonArray();
        build.stacks.forEach((id, n) -> {
            Boon x = DelveData.boon(id);
            if (x == null) return;
            com.google.gson.JsonObject o = new com.google.gson.JsonObject();
            o.addProperty("name", x.name());
            o.addProperty("family", x.family());
            o.addProperty("rarity", x.rarity().name().toLowerCase(java.util.Locale.ROOT));
            o.addProperty("desc", x.desc());
            o.addProperty("n", n);
            b.add(o);
        });
        return b;
    }

    /** The Build screen (docs/delve/OVERHAUL.md section 5): everything the run holds. */
    public void buildScreen(ServerPlayer p) {
        com.google.gson.JsonObject v = new com.google.gson.JsonObject();
        v.addProperty("cls", className());
        v.addProperty("oath", build.oath == null ? "" : build.oath.name() + ": " + build.oath.desc());
        v.addProperty("facet", facet == null ? "" : facet.label + ": " + facet.desc);
        v.addProperty("pact", pact);
        v.addProperty("blow", Math.round(build.power * 10) / 10f);
        v.add("build", buildList());
        com.google.gson.JsonArray worn = new com.google.gson.JsonArray();
        for (ItemStack w : CurioPool.worn(p)) worn.add(w.save(new CompoundTag()).toString());
        v.add("worn", worn);
        com.google.gson.JsonArray c = new com.google.gson.JsonArray();
        for (Boon k : build.curses) {
            com.google.gson.JsonObject o = new com.google.gson.JsonObject();
            o.addProperty("name", k.name().replace("Curse of ", ""));
            o.addProperty("family", "Curse");
            o.addProperty("rarity", "common");
            o.addProperty("desc", k.desc());
            o.addProperty("n", 1);
            c.add(o);
        }
        v.add("curses", c);
        com.google.gson.JsonObject t = new com.google.gson.JsonObject();
        build.tagCounts().forEach((k, n) -> {
            if (n > 0) t.addProperty(k, n);
        });
        v.add("tags", t);
        com.google.gson.JsonArray re = new com.google.gson.JsonArray();
        for (String f : mem.found) if (f.startsWith("reaction:")) re.add(f.substring(9));
        v.add("reactions", re);
        CineNetwork.CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> p), new CineNetwork.OpenDelveBook(0, v.toString()));
    }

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

    /** True when at least one room set can be built (its mods are loaded): an orb may roll a delve. */
    public static boolean available() {
        return !DelveData.themes().isEmpty();
    }

    /** Chooses the dungeon and its Descent before {@link #start}; the caller has checked that the player may (the Atlas) or does not care (dev). */
    public void dungeon(String set, int descent) {
        chosenSet = set;
        this.descent = Math.max(1, Math.min(Descents.MAX, descent));
    }

    public int descent() {
        return descent;
    }

    /** The floors of this run: its dungeon's table for its Descent. */
    public int floors() {
        return Descents.floors(theme == null ? null : Descents.node(DelveData.tree(), theme.id()), descent);
    }

    /** What the last {@link #tally} opened, for the player's message. */
    public List<String> unlocked() {
        return unlocked;
    }

    /**
     * Which dungeon and Descent: a keyed orb's set; else the one chosen; else (the Portal) a random one from every dungeon the player has open, 60% of the weight on
     * the ones not yet beaten, played at the highest Descent opened (docs/delve/PROGRESSION.md 4.2). With none open (their mods are not here) the random pick stands.
     */
    private void resolveDungeon() {
        Theme base = theme;
        List<Descents.Node> tree = DelveData.tree();
        if (facet == Facet.KEYED) {
            for (Theme t : DelveData.themes()) if (t.id().equals(keyedSet)) base = t;
        } else if (chosenSet != null) {
            for (Theme t : DelveData.themes()) if (t.id().equals(chosenSet)) base = t;
        } else if (System.getProperty("groidcine.delvetheme") == null) {
            List<String> owned = new ArrayList<>();
            for (Theme t : DelveData.themes()) if (Descents.open(tree, mem, t.id())) owned.add(t.id());
            String set = Descents.portalPick(owned, mem, rnd);
            if (set != null) {
                for (Theme t : DelveData.themes()) if (t.id().equals(set)) base = t;
                descent = Math.max(1, Descents.highest(tree, mem, set));
            }
        }
        Descents.Node n = base == null ? null : Descents.node(tree, base.id());
        if (n != null) descent = Math.min(descent, n.maxDescent());
        director.power = n == null ? 1 : n.power();
        theme = base == null ? null : base.forDescent(descent);
    }

    /** The set this run roams (the dev tools put one room of it in alone). */
    public Theme theme() {
        return theme;
    }

    // ---- starting and ending ----

    /** The first floor, laid out ahead of the player (the Memory Hall's portal opens only once it stands): {@link #descend} takes it instead of building one. */
    @Nullable private Floor prebuilt;
    private boolean resolved;

    /**
     * Resolves the dungeon and lays out its first floor now, with nobody in it (docs/delve/MEMORY_HALL.md: the portal waits for this). The run is parked: it is not the
     * player's active delve until {@link #unpark}. Throws if the floor cannot be laid out.
     */
    public void prebuild(ServerPlayer p) {
        if (theme == null) throw new IllegalStateException("no delve room set is installed");
        mem = Remembrance.of(p.server, p.getUUID());
        resolveDungeon();
        resolved = true;
        build.unlocked.addAll(mem.owned);
        if (!mem.oath.isEmpty() && mem.owned.contains("oath_" + mem.oath)) build.oath = Oaths.of(mem.oath);
        prebuilt = layFloor();
        if (prebuilt == null) throw new IllegalStateException("the floor could not be laid out");
        park();
    }

    /** Takes back a prebuilt floor nobody entered (the orb was taken back, the player left). */
    public void discardPrebuilt() {
        if (prebuilt != null) prebuilt.clear();
        prebuilt = null;
        park();
    }

    /** The run is not its player's active delve while it waits in the hall. */
    private void park() {
        if (ACTIVE.get(player) == this) ACTIVE.remove(player);
    }

    public void unpark() {
        ACTIVE.put(player, this);
    }

    /** Builds the first floor and puts {@code p} at its entrance. */
    public void start(ServerPlayer p) {
        if (theme == null) throw new IllegalStateException("no delve room set is installed");
        mem = Remembrance.of(p.server, p.getUUID());
        if (!resolved) resolveDungeon();
        GroidCinematics.LOG.info("[delve] dungeon {} Descent {} ({} floors)", theme.id(), descent, floors());
        build.unlocked.addAll(mem.owned);
        Classes.Cls cls = Classes.of(mem.cls);
        if (cls != null && !Classes.open(mem.owned).contains(cls)) cls = Classes.of(Classes.WARRIOR);
        if (!mem.oath.isEmpty() && mem.owned.contains("oath_" + mem.oath)) build.oath = Oaths.of(mem.oath);
        if (cls != null) {
            String sig = mem.sig.getOrDefault(cls.id(), "");
            Classes.equip(p, cls, sig);
            sigItem = sig.isEmpty() ? Classes.signature(cls) : sig;
            build.cls = cls;
            build.apply(p);
            p.setHealth(p.getMaxHealth());
        }
        director.bonusTraits = Pact.extraTraits(pact);
        director.pactLevel = pact;
        director.budgetMult = Pact.budgetMult(pact);
        director.guardianBonus = Pact.has(pact, 10) ? 1 : 0;
        pickBossRules();
        descend(p);
        int coin = (perk("old_coin") ? 20 : 0) + (perk("purse") ? 40 : 0);
        if (Pact.has(pact, 6)) coin /= 2;
        fragments += coin;                                                                        // the bank stays banked: the starting shop spends it (Bank)
        Remembrance.changed(p.server);
        altar(p);
    }

    /** The boss's rule, chosen when the run starts so its door can say (two at Pact 8). */
    private void pickBossRules() {
        List<Fight.BossRule> all = new ArrayList<>(List.of(Fight.BossRule.values()));
        Collections.shuffle(all, new java.util.Random(rnd.nextLong()));
        bossRules.clear();
        for (Fight.BossRule r : all) {                                                              // one Aspect, two at Pact 8; a pair that fights itself is skipped
            if (bossRules.size() >= (Pact.has(pact, 8) ? 2 : 1)) break;
            if (r.clashes(bossRules)) continue;
            bossRules.add(r);
        }
    }

    /** The run's Pact level (set from the orb before {@link #start}). */
    public void pact(int level) {
        pact = Math.max(0, Math.min(Pact.MAX, level));
    }

    public int pact() {
        return pact;
    }

    public String className() {
        return build.cls == null ? "Warrior" : build.cls.name();
    }

    public int floorReached() {
        return floorNo + 1;
    }

    public int boonsHeld() {
        int n = 0;
        for (int v : build.stacks.values()) n += v;
        return n;
    }

    /** Sends the Remembrance screen: the unlock tree, the codex of boons, past runs. */
    void remembrance(ServerPlayer p) {
        com.google.gson.JsonObject v = new com.google.gson.JsonObject();
        v.addProperty("echoes", mem.echoes);
        v.addProperty("pact", mem.pact);
        v.addProperty("runs", mem.runs);
        v.addProperty("wins", mem.wins);
        com.google.gson.JsonArray un = new com.google.gson.JsonArray();
        for (Remembrance.Unlock u : Remembrance.unlocks()) {
            com.google.gson.JsonObject o = new com.google.gson.JsonObject();
            o.addProperty("id", u.id());
            o.addProperty("name", u.name());
            o.addProperty("path", u.path());
            o.addProperty("cost", u.cost());
            o.addProperty("desc", u.desc());
            o.addProperty("icon", u.icon());
            Remembrance.Unlock need = null;
            for (Remembrance.Unlock x : Remembrance.unlocks()) if (x.id().equals(u.needs())) need = x;
            o.addProperty("needs", need == null ? "" : need.name());
            o.addProperty("needsId", u.needs());
            o.addProperty("state", mem.has(u.id()) ? 2 : mem.canBuy(u) ? 1 : 0);
            un.add(o);
        }
        v.add("unlocks", un);
        com.google.gson.JsonArray cx = new com.google.gson.JsonArray();
        for (Boon b : DelveData.boons()) {
            com.google.gson.JsonObject o = new com.google.gson.JsonObject();
            boolean seen = mem.found.contains(b.id());
            o.addProperty("name", seen ? b.name() : "???");
            o.addProperty("family", b.duo() ? String.join(" + ", b.needs()) : b.family());
            o.addProperty("rarity", b.rarity().name().toLowerCase(java.util.Locale.ROOT));
            o.addProperty("desc", seen ? b.desc() : "");
            o.addProperty("icon", "groidcinematics:" + DelveItems.iconOf(b.id(), false, b.family()));
            cx.add(o);
        }
        for (String name : List.of("Shatter", "Overload", "Stasis", "Fester", "Rupture")) {
            com.google.gson.JsonObject o = new com.google.gson.JsonObject();
            boolean seen = mem.found.contains("reaction:" + name);
            o.addProperty("name", seen ? name : "???");
            o.addProperty("family", "Reaction");
            o.addProperty("rarity", "epic");
            o.addProperty("desc", seen ? reactionText(name) : "");
            o.addProperty("icon", switch (name) {
                case "Shatter" -> "ice_key2";
                case "Overload" -> "fire_key2";
                case "Stasis" -> "reforge_blue_small1";
                case "Fester" -> "reforge_green_small1";
                default -> "reforge_red_big3";
            });
            cx.add(o);
        }
        v.add("codex", cx);
        com.google.gson.JsonArray dd = new com.google.gson.JsonArray();
        for (Deeds.Deed x : Deeds.all()) {
            com.google.gson.JsonObject o = new com.google.gson.JsonObject();
            o.addProperty("name", x.name());
            o.addProperty("icon", x.icon());
            o.addProperty("pays", x.echoes());
            o.addProperty("have", Math.min(x.at(), mem.count(x.stat())));
            o.addProperty("at", x.at());
            o.addProperty("done", mem.deeds.contains(x.id()));
            dd.add(o);
        }
        v.add("deeds", dd);
        com.google.gson.JsonArray h = new com.google.gson.JsonArray();
        for (String line : mem.history) h.add(line);
        v.add("history", h);
        v.add("classes", classesView());
        Classes.Cls now = Classes.of(mem.cls);
        v.addProperty("cls", now == null ? Classes.WARRIOR : now.base());
        v.addProperty("late", floorNo > 0 || clearedHere > 0);                                                // talents are chosen at the door only
        CineNetwork.CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> p), new CineNetwork.OpenRemembrance(v.toString()));
    }

    /** The Classes tab: every base class with its rank, points and talent paths (docs/delve/UPGRADES.md). */
    private com.google.gson.JsonArray classesView() {
        com.google.gson.JsonArray out = new com.google.gson.JsonArray();
        for (Classes.Cls c : Classes.all()) {
            if (!c.parent().isEmpty()) continue;
            com.google.gson.JsonObject o = new com.google.gson.JsonObject();
            o.addProperty("id", c.id());
            o.addProperty("name", c.name());
            o.addProperty("icon", Classes.stack(Classes.signature(c)).isEmpty() ? c.icon() : Classes.signature(c));       // the class's real signature weapon
            o.addProperty("desc", c.desc());
            o.addProperty("lean", c.lean());
            boolean open = c.unlock().isEmpty() || mem.has(c.unlock());
            o.addProperty("open", open);
            for (Remembrance.Unlock u : Remembrance.unlocks()) if (u.id().equals(c.unlock())) {
                o.addProperty("unlock", u.id());
                o.addProperty("cost", u.cost());
                o.addProperty("canBuy", mem.canBuy(u));
            }
            int xp = Talents.xp(mem, c.id()), rank = Talents.rank(xp);
            o.addProperty("xp", xp);
            o.addProperty("rank", rank);
            o.addProperty("from", rank == 0 ? 0 : Talents.xpFor(rank));
            o.addProperty("to", rank >= Talents.maxRank() ? -1 : Talents.xpFor(rank + 1));
            o.addProperty("points", Talents.points(mem, c.id()));
            o.addProperty("spent", Talents.spent(mem, c.id()));
            com.google.gson.JsonArray vs = new com.google.gson.JsonArray();
            for (Classes.Cls x : Classes.all()) if (x.parent().equals(c.id())) vs.add(x.name());
            o.add("variants", vs);
            com.google.gson.JsonArray paths = new com.google.gson.JsonArray();
            for (String path : Talents.paths(c.id())) {
                com.google.gson.JsonObject po = new com.google.gson.JsonObject();
                po.addProperty("name", path);
                com.google.gson.JsonArray ns = new com.google.gson.JsonArray();
                for (Talents.Talent t : Talents.of(c)) {
                    if (!t.path().equals(path)) continue;
                    com.google.gson.JsonObject n = new com.google.gson.JsonObject();
                    String why = Talents.why(mem, t);
                    n.addProperty("id", t.key());
                    n.addProperty("name", t.name());
                    n.addProperty("desc", t.desc());
                    n.addProperty("tier", t.tier());
                    n.addProperty("cost", t.cost());
                    n.addProperty("icon", t.icon());
                    n.addProperty("state", mem.has(t.key()) ? 2 : why.isEmpty() ? 1 : 0);
                    n.addProperty("why", why);
                    ns.add(n);
                }
                po.add("nodes", ns);
                paths.add(po);
            }
            o.add("paths", paths);
            out.add(o);
        }
        return out;
    }

    private static String reactionText(String name) {
        return switch (name) {
            case "Shatter" -> "Burning + chilled: burst";
            case "Overload" -> "Burning + Shock: big blast";
            case "Stasis" -> "Chilled + Shock: rooted";
            case "Fester" -> "Poison + Bleed: poison spreads";
            default -> "Mark bursts on a Bleed: pays it out";
        };
    }

    /** From the Remembrance screen: buy {@code id}; the screen is sent again. */
    public void buy(ServerPlayer p, String id) {
        if (id.startsWith("tal_") || id.startsWith("respec_")) {
            talent(p, id);
            return;
        }
        for (Remembrance.Unlock u : Remembrance.unlocks()) {
            if (!u.id().equals(id)) continue;
            if (mem.buy(u)) {
                Remembrance.changed(p.server);
                build.unlocked.add(u.id());
                level.playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1f, 1f);
                say(p, u.name());
                if (u.id().startsWith("class_") && floorNo == 0 && clearedHere == 0) {
                    Classes.Cls c = Classes.of(u.id().substring(6));
                }
            }
        }
        remembrance(p);
    }

    /** A talent bought or a class respecced from the screen. Only before the first room is cleared: a build is chosen at the door, never in the middle of a fight. */
    private void talent(ServerPlayer p, String id) {
        if (floorNo > 0 || clearedHere > 0) {
            say(p, "Too late");
            remembrance(p);
            return;
        }
        if (id.startsWith("respec_")) {
            String cls = id.substring(7);
            if (Talents.respec(mem, cls) > 0) {
                build.unlocked.removeIf(k -> k.startsWith("tal_") && Talents.of(k.substring(4)) != null && Talents.of(k.substring(4)).cls().equals(cls));
                Remembrance.changed(p.server);
                build.apply(p);
                level.playSound(null, p.blockPosition(), SoundEvents.GRINDSTONE_USE, SoundSource.PLAYERS, .8f, 1.3f);
            }
        } else {
            Talents.Talent t = Talents.of(id.substring(4));
            if (t != null && Talents.buy(mem, t)) {
                build.unlocked.add(t.key());
                Remembrance.changed(p.server);
                build.apply(p);
                level.playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1f, 1.2f);
                say(p, t.name());
            }
        }
        remembrance(p);
    }

    // ---- event rooms (docs/delve/ROGUELIKE.md §10) ----

    private final java.util.Set<String> eventsSeen = new java.util.HashSet<>();

    private void event(ServerPlayer p, Floor.Chamber c) {
        List<Events.Event> pool = new ArrayList<>();
        for (Events.Event e : Events.all()) if (!eventsSeen.contains(e.id())) pool.add(e);
        if (pool.isEmpty()) pool.addAll(Events.all());
        if (pool.isEmpty()) {
            c.cleared = true;
            return;
        }
        Events.Event ev = pool.get(rnd.nextInt(pool.size()));
        eventsSeen.add(ev.id());
        List<CineNetwork.PickCard> cards = new ArrayList<>();
        for (Events.Option o : ev.options()) {
            boolean can = affords(p, o), leave = o.text().isEmpty();
            List<String> tags = leave ? List.of() : List.of(costIcon(o), o.icon(), ev.icon());
            cards.add(new CineNetwork.PickCard("event", ItemStack.EMPTY, leave ? o.label() : price(o), costColor(o), 1, leave ? "" : o.text(), "", tags, can ? "" : "x"));
        }
        openPick(p, ev.title(), cards, 0, -1, i -> {
            if (i < 0 || i >= ev.options().size()) return false;
            Events.Option o = ev.options().get(i);
            if (!affords(p, o)) {
                say(p, "Can't pay");
                return false;
            }
            pay(p, o);
            boolean hit = o.chance() >= 1 || rnd.nextDouble() < o.chance();
            if (o.chance() < 1) level.playSound(null, p.blockPosition(), hit ? SoundEvents.PLAYER_LEVELUP : SoundEvents.VILLAGER_NO, SoundSource.PLAYERS, 0.8f, hit ? 1.5f : 0.8f);
            c.cleared = true;
            run(p, c, new ArrayList<>(hit ? o.gain() : o.fail()));
            return true;
        });
    }

    private static String price(Events.Option o) {
        List<String> s = new ArrayList<>();
        o.cost().forEach((k, v) -> s.add(switch (k) {
            case "fragments" -> "-" + v.intValue();
            case "health" -> "-" + Math.round(v * 100) + "% hp";
            case "heart" -> "-" + v.intValue() + " heart";
            case "curse" -> "A curse";
            default -> k;
        }));
        return s.isEmpty() ? "Free" : String.join(", ", s);
    }

    private static String costIcon(Events.Option o) {
        for (String k : o.cost().keySet()) return switch (k) {
            case "fragments" -> "reforge_orange_big1";
            case "health" -> "cataclysm:blood_clot";
            case "heart" -> "reforge_red_small1";
            default -> "arkane_domains:curse_of_the_pharaoh";
        };
        return "rune_normal1";
    }

    private static int costColor(Events.Option o) {
        return o.cost().containsKey("fragments") ? 0xFFC850 : o.cost().isEmpty() ? 0x8FE08F : 0xE06F5F;
    }

    private boolean affords(ServerPlayer p, Events.Option o) {
        for (var e : o.cost().entrySet()) {
            switch (e.getKey()) {
                case "fragments" -> { if (fragments < e.getValue()) return false; }
                case "health" -> { if (p.getHealth() <= p.getMaxHealth() * e.getValue() + 1) return false; }
                case "heart" -> { if (p.getMaxHealth() <= 8) return false; }
                case "curse" -> {
                    List<Boon> left = new ArrayList<>(DelveData.curses());
                    left.removeAll(build.curses);
                    if (left.isEmpty()) return false;
                }
                default -> { }
            }
        }
        return true;
    }

    private void pay(ServerPlayer p, Events.Option o) {
        for (var e : o.cost().entrySet()) {
            switch (e.getKey()) {
                case "fragments" -> fragments -= e.getValue().intValue();
                case "health" -> p.setHealth(p.getHealth() - p.getMaxHealth() * e.getValue().floatValue());
                case "heart" -> {
                    build.vitality -= e.getValue().intValue();
                    build.apply(p);
                }
                case "curse" -> {
                    List<Boon> left = new ArrayList<>(DelveData.curses());
                    left.removeAll(build.curses);
                    Boon k = left.get(rnd.nextInt(left.size()));
                    build.curses.add(k);
                    build.apply(p);
                    say(p, "Cursed: " + k.name());
                }
                default -> { }
            }
        }
    }

    /** The gains of an event, one after another (a draft or a gear pick waits for the player before the next). */
    private void run(ServerPlayer p, Floor.Chamber c, List<Events.Verb> gains) {
        while (!gains.isEmpty()) {
            Events.Verb v = gains.remove(0);
            switch (v.t()) {
                case "fragments" -> award((int) v.v(), p.position());
                case "heal" -> p.setHealth(Math.min(p.getMaxHealth(), p.getHealth() + p.getMaxHealth() * (float) v.v() * Pact.healMult(pact)));
                case "hurt" -> p.setHealth(Math.max(1f, p.getHealth() - p.getMaxHealth() * (float) v.v()));
                case "heart" -> {
                    build.vitality += (int) v.v();
                    build.apply(p);
                }
                case "cleanse" -> {
                    if (!build.curses.isEmpty()) build.curses.remove(0);
                    build.apply(p);
                }
                case "boon" -> {
                    draft(p, c, "rare".equals(v.arg()) ? 1 : 0, () -> run(p, c, gains));
                    return;
                }
                case "gear" -> {
                    gearPick(p, c, RunLoot.Source.VAULT, () -> run(p, c, gains));
                    return;
                }
                case "relic" -> {
                    relicPick(p, () -> run(p, c, gains));
                    return;
                }
                default -> { }
            }
        }
    }

    public int fragments() {
        return fragments;
    }

    /** What the starting shop took from the bank this run: given back if the run is cut short (a crash or a disconnect refunds the orb too). */
    private int bankSpent;

    public int bankSpent() {
        return bankSpent;
    }

    public Spoils spoils() {
        return spoils;
    }

    private boolean perk(String id) {
        return mem.has(id);
    }

    /**
     * The Remembrance altar in the first floor's entrance: up to three affordable unlocks on pedestals (walk onto one to buy it, walk on to
     * ignore them), then the opening gifts the player owns.
     */
    private void altar(ServerPlayer p) {
        Floor.Chamber s = floor.rooms.get(0);
        List<BlockPos> spots = spots(s, 2, s.center);
        entranceGroup = ++groups;
        ped(entranceGroup, spots.get(0), Component.literal("Unlocks").withStyle(net.minecraft.ChatFormatting.LIGHT_PURPLE), new ItemStack(DelveItems.point()), () -> {
            remembrance(p);
            return false;
        });
        ped(entranceGroup, spots.get(1), Component.literal("Class").withStyle(net.minecraft.ChatFormatting.AQUA), DelveItems.key(theme.id()), () -> {
            if (floorNo > 0 || clearedHere > 0) {
                say(p, "Too late");
                return false;
            }
            prepareClass(p);
            return false;
        });
        startShop(p, s, spots(s, 6, s.center).subList(2, 6));
        Runnable relic = facet == Facet.RELIQUARY ? () -> relicPick(p, () -> { }) : () -> { };
        Runnable gift = perk("first_gift") && !Pact.has(pact, 6) ? () -> draft(p, s, 0, relic) : relic;
        if (perk("armoury_key")) gearPick(p, s, RunLoot.Source.VAULT, gift);
        else gift.run();
    }

    /**
     * The starting shop (Bank): beside the entrance altar, what the bank can buy, each priced in banked Fragments and shown only when affordable. A buy
     * takes its price from the bank first (saved at once), then gives; each is bought once a run. The purse draws banked Fragments into the run.
     */
    private void startShop(ServerPlayer p, Floor.Chamber s, List<BlockPos> at) {
        int i = 0;
        for (Bank.Offer o : Bank.Offer.values()) {
            if (!Bank.affords(mem.carried, o) || i >= at.size()) continue;
            int g = ++groups;
            int shown = Bank.cost(mem.carried, o);
            ItemStack icon = switch (o) {
                case BOON -> DelveItems.rune("Edge");
                case GEAR -> new ItemStack(net.minecraft.world.item.Items.IRON_SWORD);
                case RELIC -> new ItemStack(net.minecraft.world.item.Items.AMETHYST_SHARD);
                case PURSE -> DelveItems.fragment(5);
            };
            ped(g, at.get(i++), Component.literal(o.label + "\n").withStyle(net.minecraft.ChatFormatting.GOLD)
                    .append(Component.literal(shown + " banked").withStyle(net.minecraft.ChatFormatting.WHITE)), icon, Shrines.Tier.UNCOMMON, () -> {
                int cost = Bank.cost(mem.carried, o);
                if (cost <= 0) return false;
                mem.carried -= cost;                                                                   // paid before it is given: no buy twice, no bank below zero
                bankSpent += cost;
                Remembrance.changed(p.server);
                switch (o) {
                    case BOON -> draft(p, s, 0, () -> { });
                    case GEAR -> gearPick(p, s, RunLoot.Source.VAULT, () -> { });
                    case RELIC -> relicPick(p, () -> { });
                    case PURSE -> {                                                                         // 1:1, never through the run's Fragment multiplier
                        fragments += cost;
                        level.playSound(null, p.blockPosition(), SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.PLAYERS, 1f, 1.2f);
                    }
                }
                return true;
            });
        }
    }

    /** A card of the column look; {@code icon}: one of the delve's own icons. */
    private static CineNetwork.PickCard plain(String name, String label, String text, String note, boolean on, String icon) {
        return new CineNetwork.PickCard("choice", ItemStack.EMPTY, name, on ? 0xFFD24A : 0xE0C080, on ? 3 : 1, label, text, List.of(icon), note);
    }

    /** A pick of any length on a screen that holds three cards: two and a "More" when they do not fit. {@code act} gets the index into {@code all}; its answer settles the pick. */
    private void pagedPick(ServerPlayer p, String title, List<CineNetwork.PickCard> all, int skip, int page, java.util.function.IntPredicate act) {
        if (all.size() <= 3) {
            openPick(p, title, all, 0, skip, act);
            return;
        }
        int pages = (all.size() + 1) / 2, first = page * 2 % Math.max(1, all.size());
        List<CineNetwork.PickCard> cards = new ArrayList<>();
        for (int i = 0; i < 2 && first + i < all.size(); i++) cards.add(all.get(first + i));
        int shown = cards.size();
        cards.add(plain("More", "", (page % pages + 1) + "/" + pages, "", false, "stick2"));
        openPick(p, title, cards, 0, skip, i -> {
            if (i == -1) return act.test(-1);
            if (i < 0 || i >= cards.size()) return false;
            if (i == shown) {
                pagedPick(p, title, all, skip, (page + 1) % pages, act);
                return true;
            }
            return act.test(first + i);
        });
    }

    /** After a guardian: the first time, a class with more than one weapon path asks which; then the signature weapon takes its next form (docs/delve/ROGUELIKE.md). */
    private void evolve(ServerPlayer p, Runnable then) {
        Classes.Cls cl = build.cls;
        int step = evolveStep++;
        if (cl == null) {
            then.run();
            return;
        }
        if (step == 0 && cl.paths(mem.owned) > 1) {
            int n = cl.paths(mem.owned);
            List<CineNetwork.PickCard> cards = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                List<String> forms = cl.path(i);
                cards.add(plain(Classes.stack(forms.get(0)).getHoverName().getString(), "", "then " + Classes.stack(forms.get(1)).getHoverName().getString(), "", i == 0, forms.get(0)));
            }
            pagedPick(p, "Weapon path", cards, -1, 0, i -> {
                if (i < 0 || i >= n) return false;
                evolvePath = i;
                evolveNow(p, cl, step);
                then.run();
                return true;
            });
            return;
        }
        evolveNow(p, cl, step);
        then.run();
    }

    private void evolveNow(ServerPlayer p, Classes.Cls cl, int step) {
        String from = step == 0 ? sigItem : (cl.path(evolvePath).size() > 0 ? cl.path(evolvePath).get(step - 1) : "");
        ItemStack evolved = Classes.evolve(p, cl, evolvePath, step, from, mem.has("trial_" + cl.base() + "_2"), rnd);
        Classes.temper(p, step, mem.has("trial_" + cl.base() + "_2"), rnd);
        if (!evolved.isEmpty()) {
            discover(p, evolved);
            say(p, evolved.getHoverName().getString());
        }
    }

    /** The armory: every weapon taken in a run is remembered, and may be chosen as a signature next time. */
    private void discover(ServerPlayer p, ItemStack s) {
        if (mem == null || s.isEmpty()) return;
        var key = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(s.getItem());
        if (key != null && mem.armory.add(key.toString())) Remembrance.changed(p.server);
    }

    /** After the class: a signature weapon from the armory, when the player has found others of its kind. */
    private void prepareSignature(ServerPlayer p) {
        Classes.Cls c = build.cls == null ? Classes.of(Classes.WARRIOR) : build.cls;
        List<String> found = Classes.armoryFor(c, mem.armory);
        if (found.isEmpty()) {
            prepareOath(p);
            return;
        }
        String own = Classes.signature(c), chosen = mem.sig.getOrDefault(c.id(), "");
        List<String> ids = new ArrayList<>();
        ids.add(own);
        ids.addAll(found);
        List<CineNetwork.PickCard> cards = new ArrayList<>();
        for (String id : ids) cards.add(plain(Classes.stack(id).getHoverName().getString(), "", id.equals(own) ? "The class's own" : "From your armory", "", id.equals(chosen.isEmpty() ? own : chosen), id));
        pagedPick(p, "Signature weapon", cards, -1, 0, i -> {
            if (i < 0 || i >= ids.size()) return false;
            String id = ids.get(i);
            if (id.equals(own)) mem.sig.remove(c.id());
            else mem.sig.put(c.id(), id);
            Classes.equip(p, c, id.equals(own) ? "" : id);
            sigItem = id;
            build.apply(p);
            Remembrance.changed(p.server);
            prepareOath(p);
            return true;
        });
    }

    /** The first step of preparing: the class. Then an Oath. */
    private void prepareClass(ServerPlayer p) {
        List<Classes.Cls> open = Classes.open(mem.owned);
        if (open.size() <= 1) {
            prepareSignature(p);
            return;
        }
        List<CineNetwork.PickCard> cards = new ArrayList<>();
        for (Classes.Cls c : open) cards.add(plain(c.name(), "", c.desc(), "", c == build.cls, c.icon()));
        pagedPick(p, "Class", cards, -1, 0, i -> {
            if (i < 0 || i >= open.size()) return false;
            Classes.Cls c = open.get(i);
            if (c != build.cls) {
                String sig = mem.sig.getOrDefault(c.id(), "");
                Classes.equip(p, c, sig);
                sigItem = sig.isEmpty() ? Classes.signature(c) : sig;
                build.cls = c;
                mem.cls = c.id();
                build.apply(p);
                Remembrance.changed(p.server);
            }
            prepareSignature(p);
            return true;
        });
    }

    private void prepareOath(ServerPlayer p) {
        List<Oaths.Oath> open = Oaths.open(mem.owned);
        if (open.isEmpty()) {
            closePick(p);
            return;
        }
        List<CineNetwork.PickCard> cards = new ArrayList<>();
        cards.add(plain("None", "", "", "", build.oath == null, "sticks"));
        for (Oaths.Oath o : open) cards.add(plain(o.name(), "", o.gain(), o.cost(), o == build.oath, o.icon()));
        pagedPick(p, "Optional trade-off", cards, -1, 0, i -> {
            if (i < 0 || i >= cards.size()) return false;
            build.oath = i == 0 ? null : open.get(i - 1);
            mem.oath = build.oath == null ? "" : build.oath.id();
            build.apply(p);
            Remembrance.changed(p.server);
            return true;
        });
    }

    /** Second Wind: once a run, a killing blow leaves the player at 30% (true: the death is cancelled). */
    public boolean secondWind(ServerPlayer p) {
        if (secondWindUsed || !perk("second_wind")) return false;
        secondWindUsed = true;
        p.setHealth(p.getMaxHealth() * 0.3f);
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 4, false, false));
        level.playSound(null, p.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 0.7f, 1.3f);
        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, p.getX(), p.getY() + 1, p.getZ(), 40, 0.4, 0.8, 0.4, 0.3);
        level.playSound(null, p.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 0.8f, 1.2f);
        return true;
    }

    /** Takes the run's effects off the player and clears the plot. */
    public void clear(@Nullable ServerPlayer p) {
        ACTIVE.remove(player);
        endEvents();
        collectAll(p);
        closePick(p);
        if (p != null) hud(p, false);
        if (minotaur) MinotaurBout.end(level, player);
        if (p != null) build.strip(p);
        clearLabels();
        if (floor != null) floor.clear();
        floor = null;
    }

    /** Builds floor {@code floorNo} along {@link #route} and puts {@code p} in its entrance. */
    private void descend(ServerPlayer p) {
        floorAge = 0;
        dreadDue = (Pact.has(pact, 7) ? 8 : 15) * 1200;                                             // a floor is a long walk (docs/delve/FLOW.md)
        huntersOwed = 0;
        director.dread = 0;
        endEvents();
        collectAll(p);
        clearLabels();
        if (prebuilt != null) {                                                                     // laid out while the portal waited: it stands already
            floor = prebuilt;
            prebuilt = null;
        } else {
            if (floor != null) floor.clear();
            floor = layFloor();
        }
        if (floor == null) throw new IllegalStateException("the floor could not be laid out");
        plan();
        if (life != null) life.clear();
        life = new FloorLife(level, lifeHost(), theme, rnd);
        try {
            life.setup(floor, floorNo, p);
        } catch (RuntimeException e) {
            GroidCinematics.LOG.error("[delve] the floor's life could not be laid out", e);
        }
        clearedHere = 0;
        secretKeyGiven = false;
        gateOpen = false;
        fighting = null;
        state = State.ROAM;
        floor.gate(false);
        Floor.Chamber s = floor.rooms.get(0);
        s.visited = s.cleared = true;
        last = s;
        BlockPos at = s.center;
        p.teleportTo(level, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, p.getYRot(), 0f);
        p.fallDistance = 0;
        level.sendParticles(ParticleTypes.PORTAL, at.getX() + 0.5, at.getY() + 1, at.getZ() + 0.5, 30, 0.5, 1, 0.5, 0.1);
        p.displayClientMessage(Component.literal("Floor " + (floorNo + 1) + (route.mutator() != null ? " · " + route.mutator().label : "") + (route.deep() ? " · Deep" : "")), true);
        hold = 60;
        GroidCinematics.LOG.info("[delve] floor {} of {}: {} rooms ({})", floorNo + 1, theme.id(), floor.rooms.size(), describeRooms());
        checkFloor(p);                                                                             // a floor with no fight rooms opens at once
    }

    /** Builds floor {@code floorNo} along {@link #route} (nobody is placed in it). */
    @Nullable
    private Floor layFloor() {
        int size = theme.rooms() + route.extra() + floorNo;
        boolean sureNemesis = facet == Facet.HAUNTED || Pact.has(pact, 10) || build.oath != null && build.oath.nemesis();
        return Floor.build(level, theme, o, Flow.script(theme.flow(), size, floorNo, floorNo > 0 || rnd.nextBoolean(), floorNo > 0 && (sureNemesis || rnd.nextInt(2) == 0), rnd), floorNo == floors() - 1, floorNo == floors() - 1 && "keeper".equals(stage()), rnd);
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
        boolean sure = facet == Facet.HAUNTED || Pact.has(pact, 10) || build.oath != null && build.oath.nemesis();
        boolean nemesisFoe = !Encounters.roster(theme.id()).nemeses().isEmpty() || trial() != null;
        Plan.Mods mods = new Plan.Mods((facet == Facet.WARLIKE ? 1 : 0) + (route.deep() ? 1 : 0), facet == Facet.MERCANTILE, facet == Facet.HALLOWED, facet == Facet.RELIQUARY,
                facet == Facet.RELIQUARY || build.oath != null && build.oath.relics(), facet == Facet.MERCANTILE, !nemesisFoe ? 0 : sure ? 2 : 1);
        int[] spine = new int[n];
        for (Floor.Chamber c : floor.rooms) spine[c.idx] = c.at.order;
        List<Plan.Part> parts = Plan.assign(floorNo, floors(), allowed, dead, dist, spine, route, mods, rnd);
        boolean trial = false;
        for (Floor.Chamber c : floor.rooms) {
            Plan.Part part = parts.get(c.idx);
            c.kind = part.kind();
            c.reward = part.reward();
            c.mutator = part.mutator();
            if (c.mutator == null && Pact.has(pact, 5) && c.kind.fights && c.kind != RoomKind.GUARDIAN && c.kind != RoomKind.BOSS)   // Relentless
                c.mutator = Mutator.values()[rnd.nextInt(Mutator.values().length)];
            c.goal = Plan.goal(c.kind, c.low.size() + c.high.size(), trial, rnd);
            if (c.goal == Goal.TRIAL) trial = true;
            if (floorNo > 0 && (c.kind == RoomKind.COMBAT || c.kind == RoomKind.ELITE) && rnd.nextInt(4) == 0)
                c.bounty = c.goal == Goal.HOLD || c.goal == Goal.WARD || rnd.nextBoolean() ? Bounty.UNTOUCHED : Bounty.SWIFT;
        }
        foes();
    }

    /**
     * Who waits in the floor's big rooms (docs/delve/ENCOUNTERS.md): a miniboss arena, the guardian's room, an optional boss's dead end and the boss room each
     * get a variant from the set's roster, chosen now so its door can name it. A miniboss arena with no roster becomes an elite fight; a set with no roster keeps
     * its old guardian and boss.
     */
    /** A hard run (docs/delve/ENCOUNTERS.md): the top orb, or Difficulty 6 and up. Only a hard run may meet a tier 4 boss. */
    /** This floor's rung of the dungeon's boss ladder (docs/delve/PROGRESSION.md 4.1, `descents` in themes.json): miniboss, lesser, final, harder, headliner or keeper. */
    String stage() {
        Descents.Node n = Descents.node(DelveData.tree(), theme.id());
        if (n == null || descent < 1 || descent > n.descents().size()) return floorNo >= floors() - 1 ? "final" : "lesser";
        List<String> l = n.descents().get(descent - 1).ladder();
        return l.isEmpty() ? "final" : l.get(Math.min(floorNo, l.size() - 1));
    }

    /** How long this floor's end fight runs against the run's pace: a final 150 s at Descent 1, 180 s after, a headliner 240 s, the keeper 300 s (docs/delve/PROGRESSION.md 6.1). */
    double fightLength(String stage) {
        return switch (stage) {
            case "final" -> descent >= 2 ? 1.2 : 1.0;
            case "harder" -> 1.2;
            case "headliner" -> 1.6;
            case "keeper" -> 2.0;
            default -> 1.0;
        };
    }

    /** The pool for the floor's end room by its ladder rung: a miniboss, a guardian-grade foe, a boss of the set, its hardest boss, its headliner or the keeper (the Dungeon Guardian). */
    private List<String> ladderPool(Floor.Chamber c, Encounters.Roster ros, String stage) {
        List<String> bosses = new ArrayList<>(), headliners = new ArrayList<>();
        for (String id : ros.bosses()) {
            Encounters.Variant v = Encounters.variant(id);
            if (v == null || Encounters.keeper(id)) continue;
            (v.headliner() ? headliners : bosses).add(id);
        }
        List<String> out = switch (stage) {
            case "keeper" -> Encounters.variant("guardian_" + theme.id()) == null ? bosses : List.of("guardian_" + theme.id());
            case "headliner" -> headliners.isEmpty() ? bosses : headliners;
            case "harder", "final" -> bosses;
            case "miniboss" -> ros.minibosses();
            default -> ros.guardians();
        };
        if (out.isEmpty()) out = c.kind == RoomKind.BOSS ? ros.bosses() : ros.guardians();
        return out;
    }

    private boolean hard() {
        return descent >= 2 || pact >= 6;                                                       // the Descent and the Pact make a run hard, not the orb tier (docs/delve/PROGRESSION.md 4.4)
    }

    /** The orb's trial boss for a fallback fight, never Mythic (tier 5), tier 4 only in a hard run; null when the orb has none it may use. */
    @Nullable
    private MemoryData.Trial trial() {
        for (int i = 0; i < 8; i++) {
            MemoryData.Trial t = MemoryData.trial(tier, rnd);
            if (t == null) return null;
            int bt = Encounters.tier(t.boss());
            if (bt < 4 || bt == 4 && hard()) return t;
        }
        return null;
    }

    /** As {@link #trial()}, one this room can hold (docs/delve/FLOW.md): the orb's own list has bodies far too big for any room, and it never squeezes one in. */
    @Nullable
    private MemoryData.Trial trial(Floor.Chamber c) {
        Arena.Space room = c.piece == null ? Arena.Space.UNKNOWN : c.piece.space();
        for (int i = 0; i < 16; i++) {
            MemoryData.Trial t = trial();
            if (t == null) return null;
            EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(t.boss());
            if (type == null || room.clear() == 0 || Arena.fits(Encounters.Tier.BOSS, type.getWidth(), type.getHeight(), List.of(), room)) return t;
        }
        GroidCinematics.LOG.warn("[delve] no trial boss of {} fits {} (clear {}, head {})", tier.id, c.piece == null ? "?" : c.piece.id(), room.clear(), room.head());
        return null;
    }

    /** Forms taken this run: a form is not seen twice in one delve until the element's four are spent. */
    private final Set<String> formsUsed = new HashSet<>();

    /** A big room's foe as it will fight: its variant in its form; null when there is none. */
    @Nullable
    private Encounters.Variant foeOf(Floor.Chamber c) {
        Encounters.Variant v = c.foe == null ? null : Encounters.variant(c.foe);
        return v == null ? null : Encounters.formed(v, Encounters.form(v.element(), c.form));
    }

    private void foes() {
        Set<String> used = new HashSet<>();
        for (Floor.Chamber c : floor.rooms) assignFoe(c, used);
    }

    /** One big room's foe from the roster, never one in {@code used}; a miniboss arena with none becomes an elite fight. */
    private void assignFoe(Floor.Chamber c, Set<String> used) {
        Encounters.Roster ros = Encounters.roster(theme.id());
        {
            List<String> pool = switch (c.kind) {
                case MINIBOSS -> ros.minibosses();
                case GUARDIAN, BOSS -> ladderPool(c, ros, stage());
                case NEMESIS -> ros.nemeses();
                default -> null;
            };
            if (pool == null) return;
            if (c.kind == RoomKind.GUARDIAN || c.kind == RoomKind.BOSS) c.lenMult = fightLength(stage());
            boolean keeper = c.kind == RoomKind.BOSS && "keeper".equals(stage()) && pool.size() == 1 && Encounters.keeper(pool.get(0));
            List<String> fresh = new ArrayList<>(pool);
            fresh.removeAll(used);                                                                  // two big rooms of a floor never hold the same foe
            Arena.Space room = c.piece == null || !keeper && c.piece.id().equals(theme.bossRoom()) ? Arena.Space.UNKNOWN : c.piece.space();   // a set's own boss room was built for its boss: no fit check, except for the keeper, who must fit it
            Encounters.Variant v = Encounters.pick(fresh, hard(), room, rnd);                      // only a foe this room was measured to hold (docs/delve/FLOW.md)
            if (v == null && fresh.size() < pool.size()) v = Encounters.pick(pool, hard(), room, rnd);
            c.foe = v == null ? null : v.id();
            c.form = null;
            if (v != null) used.add(v.id());
            // a form for the arena foes, not the last boss: half the time on the first floor, mostly after (docs/delve/ENCOUNTERS.md, "Forms")
            if (v != null && c.kind != RoomKind.BOSS && rnd.nextDouble() < (floorNo == 0 ? 0.5 : 0.85)) {
                if (formsUsed.containsAll(Encounters.forms(v.element()).stream().map(Encounters.Form::id).toList())) formsUsed.clear();
                Encounters.Form f = Encounters.pickForm(v, room, formsUsed, rnd);
                if (f != null) {
                    c.form = f.id();
                    formsUsed.add(f.id());
                }
            }
            if (v == null && !pool.isEmpty()) GroidCinematics.LOG.warn("[delve] {}: no {} of {} fits {} (clear {}, head {})", theme.id(), c.kind, pool, c.piece == null ? "?" : c.piece.id(), room.clear(), room.head());
            if (c.kind == RoomKind.MINIBOSS && v == null) {
                c.kind = RoomKind.ELITE;
                c.goal = Goal.PURGE;
            }
        }
    }

    // ---- the tick ----

    @Nullable
    public Result tick(ServerPlayer p) {
        if (demo != null) demo.tick();
        if (woke) return Result.WOKE;
        if (ended) return null;
        try {
            collect(p);
            wander(p);
            if (life != null && floor != null) life.tick(p);
            return step(p);
        } catch (RuntimeException e) {
            GroidCinematics.LOG.error("[delve] the run broke", e);
            return Result.BROKEN;
        }
    }

    @Nullable
    private Result step(ServerPlayer p) {
        age++;
        if (pedCooldown > 0) pedCooldown--;
        if (floor == null) return null;
        build.clock++;
        if (age % 20 == 0) DelveEvents.statusTick(this, p);
        clock(p);
        dread(p);
        Floor.Chamber here = floor.at(p.blockPosition());
        if (here != null) last = here;
        if (devSightsee) return null;                                                              // dev: looking round a floor, nothing wakes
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
                if (broken) return Result.BROKEN;
                if (fight != null) fight.tick(p);
                if (minotaur && boss == null) {                                                 // the arena is built and the player in: the Minotaur wakes a moment later
                    if (--minotaurWake > 0) break;
                    bossRef = MinotaurBout.wake(level, p);
                    if (bossRef == null) {
                        GroidCinematics.LOG.warn("[delve] the Minotaur could not be woken; the run is called off and the orb given back");
                        return Result.BROKEN;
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
                if (bossGone >= 40) {
                    if (!bossBanked) spoils.boss();
                    bossBanked = true;
                    return Result.WON;
                }
            }
        }
        if (hold > 0) hold--;
        if (age % 10 == 0) for (Ped d : peds) Shrines.breathe(level, d.pos(), d.tier(), age);
        for (Ped d : peds) Reliquary.animate(d.shown(), age);
        if (age % 10 == 0) hazards(p);
        if (age % 5 == 0) secrets(p);
        if (age % 2 == 0) lairs(p);
        if (age % 5 == 0) hud(p, true);
        return null;
    }

    /** The clock must never surprise: it is on the HUD, and it warns. */
    private void clock(ServerPlayer p) {
        int left = MemoryRealm.DELVE_LIMIT_TICKS - age;
        if (left == 20 * 60 * 10 || left == 20 * 60 * 5 || left == 20 * 60) {
            say(p, left / 1200 + " min left");
            level.playSound(null, p.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 1f, 0.6f);
        }
    }

    /** The Dread (docs/delve/OVERHAUL.md section 4): time on a floor is a budget. A warning, then a hunter every two minutes; between fights they wait for the next one. */
    private void dread(ServerPlayer p) {
        floorAge++;
        if (floorAge == dreadDue - 1200 && floorAge > 0) level.playSound(null, p.blockPosition(), SoundEvents.WARDEN_NEARBY_CLOSER, SoundSource.HOSTILE, 0.8f, 0.8f);
        if (floorAge < dreadDue) return;
        dreadDue += 2400;
        level.playSound(null, p.blockPosition(), SoundEvents.WARDEN_NEARBY_CLOSER, SoundSource.HOSTILE, 1f, 0.7f);
        if (fight != null && fight.goal != Goal.BOSS) {
            fight.hunter(p);
            say(p, "Hunted");
        } else {
            huntersOwed++;
            director.dread = Math.min(1.0, director.dread + 0.15);
            say(p, "Hunted");
        }
    }

    /** A fall is a setback, not a death: back to the room you were in, a quarter of your health lighter. */
    private void fellOut(ServerPlayer p) {
        BlockPos s = (last != null ? last : floor.rooms.get(0)).center;
        p.teleportTo(level, s.getX() + 0.5, s.getY(), s.getZ() + 0.5, p.getYRot(), 0f);
        p.fallDistance = 0;
        p.setHealth(Math.max(1f, p.getHealth() - p.getMaxHealth() * 0.25f));
        level.playSound(null, s, SoundEvents.PLAYER_HURT, SoundSource.PLAYERS, 1f, 0.8f);
        level.playSound(null, p.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.8f, 0.7f);
    }

    // ---- walking into a room ----

    private void enter(ServerPlayer p, Floor.Chamber c) {
        c.visited = true;
        dropSigns(c);
        features(c, !c.kind.fights);
        switch (c.kind) {
            case COMBAT, ELITE -> fightIn(p, c);
            case GUARDIAN -> {
                if (c.foe != null) foeIn(p, c, 1.0, 0.45);
                else fightIn(p, c);
            }
            case MINIBOSS -> foeIn(p, c, 1.0, theme.families().size() > 3 ? 0.3 : 0);
            case BOSS -> bossIn(p, c);
            case AMBUSH -> {
                level.setBlock(c.center, Blocks.CHEST.defaultBlockState(), 2 | 16);
                label(c.center.above(1), Component.literal("?").withStyle(net.minecraft.ChatFormatting.GOLD), 0.8);
            }
            case BOON -> draft(p, c, 1, () -> c.cleared = true);
            case CURSE -> bargain(p, c);
            case REST -> rest(p, c);
            case TREASURE -> treasure(p, c);
            case SHOP -> shop(p, c);
            case SMITH -> smith(p, c);
            case EVENT -> event(p, c);
            case RELIQUARY -> relicPick(p, () -> c.cleared = true);
            case NEMESIS -> shrine(p, c);
            case EXPLORE, HALL, PASSAGE -> quietRoom(p, c);
            default -> c.cleared = true;
        }
    }

    /**
     * A room with nothing waiting in it (docs/delve/FLOW.md), entered for the first time: what is between the fights. Some hold a wandering pack that pays
     * Fragments for every foe, some a cache to open (a few of them trapped), none bar a door.
     */
    private void quietRoom(ServerPlayer p, Floor.Chamber c) {
        c.cleared = true;
        if (c.calm) return;                                                                         // a breather (FloorLife)
        if (c.low.isEmpty()) return;
        if (c.grand() && c.kind != RoomKind.BOSS) { garrison(p, c); return; }                      // a grand room is full of foes (GRAND_ROOMS.md, 0.297)
        boolean passage = c.kind == RoomKind.PASSAGE;
        if (!passage && c.low.size() > 60 && rnd.nextInt(100) < 18) {                             // a lair (Lair): something sleeps on a find at the room's far side
            BlockPos far = c.low.get(0);
            for (BlockPos b : c.low) if (b.distSqr(p.blockPosition()) > far.distSqr(p.blockPosition())) far = b;
            lairs.add(new Lair(far, rnd.nextInt(3) == 0 ? Shrines.Tier.RARE : Shrines.Tier.UNCOMMON, 6));
            return;
        }
        if (rnd.nextInt(100) < (passage ? 10 : c.kind == RoomKind.HALL ? 18 : 28)) {
            roam(p, c, 2 + rnd.nextInt(2) + depth() / 10);
            return;
        }
        if (rnd.nextInt(100) < (passage ? 15 : 50)) cache(p, c);
    }

    /**
     * A grand room's garrison (0.297.0): packs of three posted over the room's whole ground, every one at least 22 from the door you came in by, a couple of
     * elites among them. They hold their post until you come within 24 blocks, then hunt, so the room is cleared pack by pack, never all at once.
     */
    private void garrison(ServerPlayer p, Floor.Chamber c) {
        List<BlockPos> cells = new ArrayList<>(c.low);
        cells.addAll(c.high);
        cells.removeIf(b -> b.distSqr(p.blockPosition()) < 22 * 22);
        if (cells.isEmpty()) return;
        int packs = Math.min(8, 4 + depth() / 4);
        int made = 0;
        for (int k = 0; k < packs; k++) {
            BlockPos post = cells.get(rnd.nextInt(cells.size()));
            List<Director.Spawn> pack = new ArrayList<>(director.adds(theme, Math.max(0, depth() - 1), Director.budget(depth(), unquiet) * 0.4, rnd));
            if (pack.size() > 3) pack = pack.subList(0, 3);
            for (Director.Spawn sp : pack) {
                BlockPos at = post.offset(rnd.nextInt(5) - 2, 0, rnd.nextInt(5) - 2);
                Mob m = Spawner.spawn(level, cells.contains(at) ? at : post, sp, Math.max(0, depth() - 1), null, unquiet, p, director.boost());
                if (m == null) continue;
                wanderers.add(new Wander(m, 4 + depth() / 2, true));
                made++;
            }
        }
        for (int k = 0; k < 2; k++) {
            Director.Spawn sp = director.hunter(theme, depth(), rnd);
            Mob m = sp == null ? null : Spawner.spawn(level, cells.get(rnd.nextInt(cells.size())), sp, depth(), null, unquiet, p, director.boost());
            if (m != null) { wanderers.add(new Wander(m, 12 + depth(), true)); made++; }
        }
        if (made > 0) level.playSound(null, p.blockPosition(), SoundEvents.WARDEN_NEARBY_CLOSER, SoundSource.HOSTILE, 0.8f, 0.7f);
    }

    /** A pack that roams: {@code n} foes of the set at the far side of the room, hunting the player, each worth Fragments. */
    private void roam(ServerPlayer p, Floor.Chamber c, int n) {
        List<Director.Spawn> pack = director.adds(theme, depth(), Director.budget(depth(), unquiet) * 0.3, rnd);
        if (pack.size() > n) pack = pack.subList(0, n);
        List<BlockPos> cells = new ArrayList<>(c.low);
        cells.addAll(c.high);
        cells.removeIf(b -> b.distSqr(p.blockPosition()) < 64);
        if (cells.isEmpty()) return;
        int made = 0;
        for (Director.Spawn sp : pack) {
            Mob m = Spawner.spawn(level, cells.get(rnd.nextInt(cells.size())), sp, depth(), null, unquiet, p, director.boost());
            if (m == null) continue;
            wanderers.add(new Wander(m, 3 + depth() / 2 + (sp.elite() ? 6 : 0), false));
            made++;
        }
        if (made > 0) level.playSound(null, p.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 0.8f, 0.7f);
    }

    /** Wanderers that fell pay out where they fell; ones that were only removed pay nothing. */
    private void wander(ServerPlayer p) {
        if (wanderers.isEmpty()) return;
        for (var it = wanderers.iterator(); it.hasNext(); ) {
            Wander w = it.next();
            if (w.m().isAlive()) {
                if (age % 40 == 0 && w.m().getTarget() == null && (!w.garrison() || w.m().distanceToSqr(p) < 24 * 24)) w.m().setTarget(p);   // a garrison sleeps on its post till you come near
                continue;
            }
            it.remove();
            if (w.m().getRemovalReason() == Entity.RemovalReason.KILLED || w.m().deathTime > 0) award(w.value(), w.m().position());
        }
    }

    /**
     * A cache lying in the room: stand on it to open it. Most pay a handful of Fragments, one in six a pick of gear, and one in three is trapped: opening it
     * wakes a pack from the room's edges (no doors bar, but it is a fight).
     */
    private void cache(ServerPlayer p, Floor.Chamber c) {
        int g = ++groups;
        boolean trapped = rnd.nextInt(3) == 0, rich = rnd.nextInt(6) == 0;
        int pay = (rich ? 20 : 6) + depth();
        ped(g, spots(c, 1, p.blockPosition()).get(0), Component.literal(rich ? "Sealed cache" : "Cache").withStyle(rich ? net.minecraft.ChatFormatting.GREEN : net.minecraft.ChatFormatting.YELLOW),
                new ItemStack(rich ? net.minecraft.world.item.Items.ENDER_CHEST : net.minecraft.world.item.Items.CHEST), rich ? Shrines.Tier.UNCOMMON : Shrines.Tier.COMMON, () -> {
            award(pay, Vec3.atCenterOf(c.center));
            if (trapped) {
                level.playSound(null, c.center, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 0.5f, 1.6f);
                roam(p, c, 3 + depth() / 6);
            }
            if (rich) gearPick(p, c, RunLoot.Source.ELITE, () -> { });
            return true;
        });
    }


    private void ambush(ServerPlayer p, Floor.Chamber c) {
        level.setBlock(c.center, Blocks.AIR.defaultBlockState(), 3);
        level.playSound(null, c.center, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 0.6f, 1.6f);
        say(p, "Ambush!");
        fightIn(p, c, 8);
    }

    private void fightIn(ServerPlayer p, Floor.Chamber c) {
        fightIn(p, c, FIGHT_DELAY);
    }

    /** The doors bar and the room's fight begins, its first foes {@code delay} ticks on. */
    private void fightIn(ServerPlayer p, Floor.Chamber c, int delay) {
        fighting = c;
        floor.lock(c);
        level.playSound(null, c.center, SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 1f, 0.6f);
        endEvents();
        int depth = depth() + (c.kind == RoomKind.AMBUSH ? 2 : 0);
        fight = new Fight(level, c, c.goal, theme, director, depth, unquiet, c.kind, delay, rnd, host, p);
        offered = false;
        state = State.FIGHT;
        Goal g = fight.goal;
        String what = g == Goal.PURGE ? c.kind.label + "." : g.label + ": " + g.desc;
        if (g != Goal.PURGE || c.mutator != null) say(p, (g != Goal.PURGE ? g.label : "") + (c.mutator != null ? (g != Goal.PURGE ? " · " : "") + c.mutator.label : ""));
        for (; huntersOwed > 0; huntersOwed--) fight.hunter(p);
        director.dread = 0;
        DelveEvents.fire(this, p, "room_start", null, build.power, false);
    }

    /**
     * The optional boss's room (docs/delve/ENCOUNTERS.md): walking in starts nothing. A challenge shrine stands at the far side; standing on it bars the doors
     * and wakes the boss. The room is a dead end, so leaving it alone costs nothing.
     */
    private static final String NL = "\n";

    private void shrine(ServerPlayer p, Floor.Chamber c) {
        Encounters.Variant v = foeOf(c);
        String who = v != null ? v.name() + (v.title().isEmpty() ? "" : ", " + v.title()) : "Something old";
        BlockPos at = spots(c, 1, p.blockPosition()).get(0);
        int g = ++groups;
        ped(g, at, Component.literal("Challenge" + NL).withStyle(net.minecraft.ChatFormatting.RED).append(Component.literal(who).withStyle(net.minecraft.ChatFormatting.WHITE)),
                Shrines.Tier.SPECIAL, () -> {
            if (state != State.ROAM) return false;
            nemesisIn(p, c);
            return true;
        });
        level.playSound(null, at, SoundEvents.SOUL_ESCAPE, SoundSource.BLOCKS, 1.2f, 0.6f);
    }

    /**
     * A variant's fight (docs/delve/ENCOUNTERS.md): the doors bar, the foe comes at the far end of the room from the player with its name across the screen,
     * and {@code escort} of a fight's budget with it. {@code strength}: its share of its health (an optional boss is lighter).
     */
    private void foeIn(ServerPlayer p, Floor.Chamber c, double strength, double escort) {
        Encounters.Variant v = foeOf(c);
        Mob m = v == null ? null : Spawner.foe(level, floor.arenaSpot(c, spots(c, 1, p.blockPosition()).get(0), v.entity()), v.entity(), p);
        if (m == null) {                                                                            // its mod is gone: a plain fight in its place
            GroidCinematics.LOG.warn("[delve] {} could not be made; {} is an elite fight", c.foe, c.piece == null ? "?" : c.piece.id());
            c.foe = null;
            if (c.kind == RoomKind.NEMESIS) {
                c.cleared = true;
                return;
            }
            c.kind = c.kind == RoomKind.GUARDIAN ? RoomKind.GUARDIAN : RoomKind.ELITE;
            c.goal = Goal.PURGE;
            fightIn(p, c);
            return;
        }
        fighting = c;
        floor.lock(c);
        level.playSound(null, c.center, SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 1f, 0.6f);
        endEvents();
        fight = Fight.variant(level, c, theme, director, depth(), unquiet, rnd, host, p, m, v, strength, List.of(), escort);
        offered = false;
        state = State.FIGHT;
        DelveEvents.fire(this, p, "room_start", null, build.power, false);
    }

    /** A Nemesis: the orb's tier's boss, at half its strength, for a relic, a gem and a fat bank. It is optional and the sign says so. */
    private void nemesisIn(ServerPlayer p, Floor.Chamber c) {
        if (c.foe != null) {
            foeIn(p, c, 0.75, 0);
            return;
        }
        MemoryData.Trial trial = trial(c);
        UUID id = trial == null ? null : MemoryRealm.spawn(level, c.center, new MemoryData.Trial(trial.boss(), Math.max(1, trial.health() * 0.5), trial.damage()), unquiet);
        Entity e = id == null ? null : level.getEntity(id);
        if (!(e instanceof Mob m)) {
            c.cleared = true;
            return;
        }
        BlockPos stand = Spawner.fit(level, m, floor.arenaSpot(c, spots(c, 1, p.blockPosition()).get(0), ForgeRegistries.ENTITY_TYPES.getKey(m.getType())));
        m.teleportTo(stand.getX() + 0.5, stand.getY(), stand.getZ() + 0.5);                          // never into a wall of the room's middle (a trial boss is big)
        m.setTarget(p);
        fighting = c;
        floor.lock(c);
        level.playSound(null, c.center, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 0.7f, 0.8f);
        endEvents();
        fight = Fight.boss(level, c, theme, director, depth(), unquiet, rnd, host, p, m, List.of(), 1);
        Norm.fight(m, Norm.stats(RoomKind.NEMESIS, Encounters.Tier.BOSS, null, depth(), director.boost(), unquiet));   // a trial boss in the optional room fits the run too
        offered = false;
        state = State.FIGHT;
        DelveEvents.fire(this, p, "room_start", null, build.power, false);
    }

    /** What a fight needs from the run. */
    private final Fight.Host host = new Fight.Host() {
        @Override
        public void award(int n, Vec3 at) {
            Delve.this.award(n, at);
        }

        @Override
        public void key(Vec3 at) {
            spoils.elite();
            elites++;
            dropKey(at);
        }

        @Override
        public void say(ServerPlayer p, String s) {
            Delve.this.say(p, s);
        }
    };

    /** The player struck {@code pos} (from {@link DelveEvents}): true when it was a nest of the fight, and the blow is spent on it. */
    boolean strike(ServerPlayer p, BlockPos pos) {
        return fight != null && fight.strike(p, pos) || life != null && life.strike(p, pos);
    }

    /** A right-click on a block of the floor's (a brazier, a lock, a bell). */
    boolean use(ServerPlayer p, BlockPos pos) {
        return life != null && life.use(p, pos);
    }

    private void bossIn(ServerPlayer p, Floor.Chamber c) {
        fighting = c;
        floor.lock(c);
        UUID id = null;
        boolean keeperFoe = c.foe != null && Encounters.keeper(c.foe);
        if (MinotaurBout.ID.equals(theme.boss()) && !keeperFoe) {                              // Asterion's Minotaur fights only in its own arena
            level.playSound(null, p.blockPosition(), SoundEvents.WARDEN_EMERGE, SoundSource.HOSTILE, 0.7f, 0.6f);
            minotaur = MinotaurBout.begin(level, p);
            if (minotaur) {
                minotaurWake = 40;
                boss = null;
                state = State.BOSS;
                return;
            }
        } else if (c.foe != null && Encounters.variant(c.foe) != null) {                           // the set's own boss, with its kit (docs/delve/ENCOUNTERS.md)
            Encounters.Variant v = Encounters.variant(c.foe);
            Mob m = Spawner.foe(level, floor.arenaSpot(c, spots(c, 1, p.blockPosition()).get(0), v.entity()), v.entity(), p);
            if (m != null) {
                boss = m.getUUID();
                state = State.BOSS;
                endEvents();
                fight = Fight.variant(level, c, theme, director, depth(), unquiet, rnd, host, p, m, v, 1.0, bossRules, 0);
                DelveEvents.fire(this, p, "room_start", null, build.power, false);
                return;
            }
        }
        if (theme.boss() != null && !MinotaurBout.ID.equals(theme.boss()) && Encounters.tier(theme.boss()) < (hard() ? 5 : 4)) {
            EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(theme.boss());
            Entity e = type == null ? null : type.create(level);
            if (e instanceof Mob m) {
                BlockPos stand = Spawner.fit(level, m, floor.arenaSpot(c, spots(c, 1, p.blockPosition()).get(0), theme.boss()));
                m.moveTo(stand.getX() + 0.5, stand.getY(), stand.getZ() + 0.5, rnd.nextFloat() * 360f, 0f);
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
            MemoryData.Trial trial = trial(c);
            id = trial == null ? null : MemoryRealm.spawn(level, c.center, trial, unquiet);
        }
        if (id == null) {
            GroidCinematics.LOG.warn("[delve] no boss could be made for {}; the run is called off and the orb given back", tier.id);
            broken = true;
        }
        boss = id;
        state = State.BOSS;
        if (level.getEntity(id == null ? new UUID(0, 0) : id) instanceof Mob m) {                   // the run's rule on top of the mod's own fight
            endEvents();
            fight = Fight.boss(level, c, theme, director, depth(), unquiet, rnd, host, p, m, bossRules, 1 + director.bonusTraits);
            if (!MinotaurBout.ID.equals(theme.boss()))                                                 // the last boss fits the run too (docs/delve/FIGHTS.md)
                Norm.fight(m, Norm.stats(RoomKind.BOSS, Encounters.Tier.BOSS, null, depth(), director.boost(), unquiet));
            DelveEvents.fire(this, p, "room_start", null, build.power, false);
        }
    }

    // ---- fighting ----

    private void endEvents() {
        if (fight != null) fight.end();
        fight = null;
    }

    private void fight(ServerPlayer p) {
        Floor.Chamber c = fighting;
        if (fight == null) {
            cleared(p, c);
            return;
        }
        Fight.Status s = fight.tick(p);
        if (s == Fight.Status.DONE) cleared(p, c);
        else if (s == Fight.Status.ROUND && !offered) round(p, c);
        else pick(p);                                                                           // an arena trial's choice
    }

    /** An arena trial's round is won: claim what it has earned, or fight on for more (the third round ends it). */
    private void round(ServerPlayer p, Floor.Chamber c) {
        offered = true;
        int won = fight.round();
        if (fight.lastRound()) {
            claim(p, c, won);
            return;
        }
        level.playSound(null, c.center, SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.6f, 1.1f);
        int g = ++groups;
        List<BlockPos> spots = spots(c, 2, p.blockPosition());
        pedCooldown = 40;
        ped(g, spots.get(0), Component.literal("Take reward\n").withStyle(net.minecraft.ChatFormatting.GOLD).append(Component.literal(trialSpoils(c, won)).withStyle(net.minecraft.ChatFormatting.WHITE)), Shrines.Tier.RARE, () -> {
            claim(p, c, won);
            return true;
        });
        ped(g, spots.get(1), Component.literal("Fight on\n").withStyle(net.minecraft.ChatFormatting.RED).append(Component.literal("Round " + (won + 1) + ": " + trialSpoils(c, won + 1)).withStyle(net.minecraft.ChatFormatting.WHITE)), () -> {
            offered = false;
            fight.nextRound(p);
            return true;
        });
        level.playSound(null, c.center, SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.8f, 1.2f);
    }

    private static String trialSpoils(Floor.Chamber c, int round) {
        return switch (round) {
            case 1 -> c.reward == Reward.NONE ? "the room's reward" : c.reward.label;
            case 2 -> "that, Fragments and a rare boon";
            default -> "all that and a piece of gear";
        };
    }

    /** An arena trial claimed after {@code round}: its extra spoils, then the room's own. */
    private void claim(ServerPlayer p, Floor.Chamber c, int round) {
        if (round >= 2) award(8 * round + depth(), Vec3.atCenterOf(c.center));
        Runnable done = () -> cleared(p, c);
        if (round >= 3) gearPick(p, c, RunLoot.Source.VAULT, () -> draft(p, c, 1, done));
        else if (round == 2) draft(p, c, 1, done);
        else done.run();
    }

    private int depth() {
        return floorNo * 6 + Math.min(5, clearedHere) + deepFloors * 3;
    }

    /** Floors reached by the deep stair: each makes foes three depths harder and, once taken, the bank keeps more of the run (Bank.DEEP_SHARE). */
    private int deepFloors;

    public boolean deep() {
        return deepFloors > 0;
    }

    /** Whether a secret on this floor has already given up a vault key (docs/delve/GRAND_ROOMS.md §7, "Secrets as keys"). */
    private boolean secretKeyGiven;

    private Fight fightWon;

    private void cleared(ServerPlayer p, Floor.Chamber c) {
        fighting = null;
        fightWon = fight;
        endEvents();
        state = State.ROAM;
        floor.unlock(c);
        level.playSound(null, p.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.5f, 1.4f);
        level.playSound(null, c.center, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 1f, 0.8f);
        Fight won = fightWon;
        fightWon = null;
        if (c.foe != null) firstKill(p, c.foe);
        if (c.kind == RoomKind.MINIBOSS) {
            c.cleared = true;
            spoils.miniboss();
            elites++;
            dropKey(p.position());
            award(15 + depth(), p.position());
            Runnable then = () -> checkFloor(p);
            if (c.reward == Reward.RELIC) relicPick(p, () -> gearPick(p, c, RunLoot.Source.ELITE, then));
            else draft(p, c, 1, () -> gearPick(p, c, RunLoot.Source.ELITE, then));
            return;
        }
        if (c.kind == RoomKind.NEMESIS) {
            c.cleared = true;
            spoils.nemesis();
            nemeses++;
            gemsOwed++;
            award(30 + depth() * 2, p.position());
            relicPick(p, () -> checkFloor(p));
            return;
        }
        if (c.kind == RoomKind.GUARDIAN) {
            c.cleared = true;
            spoils.guardian();
            evolve(p, () -> draft(p, c, 1, () -> gearPick(p, c, RunLoot.Source.GUARDIAN, () -> routes(p, c))));
            return;
        }
        clearedHere++;
        c.cleared = true;
        features(c, true);
        spoils.fight();
        if (route.rich() || c.mutator == Mutator.FRENZY) award(8, p.position());
        restock(p);
        DelveEvents.fire(this, p, "room_clear", null, build.power, false);
        boolean spoiled = won != null && won.spoiled();
        if (won != null) {
            if (!spoiled) goalsWon.add(won.goal.name());
            boolean bounty = !spoiled && (c.bounty == Bounty.SWIFT && won.elapsed() <= won.swiftLimit() || c.bounty == Bounty.UNTOUCHED && !won.struck);
            if (bounty) {
                bounties++;
                spoils.bounty();
                award(12 + depth(), p.position());
                level.playSound(null, p.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.8f, 1.8f);
            }
        }
        if (spoiled) {
            checkFloor(p);
            return;
        }
        switch (c.reward) {
            case BOON -> draft(p, c, 0, () -> c.cleared = true);
            case BOON_RARE -> draft(p, c, 1, c.kind == RoomKind.ELITE ? () -> gearPick(p, c, RunLoot.Source.ELITE, () -> c.cleared = true) : () -> c.cleared = true);
            case GEAR -> gearPick(p, c, RunLoot.Source.ELITE, () -> c.cleared = true);
            case FRAGMENTS -> award(10 + depth(), p.position());
            case HEAL -> {
                p.setHealth(Math.min(p.getMaxHealth(), p.getHealth() + p.getMaxHealth() * 0.4f * Pact.healMult(pact)));
                level.sendParticles(ParticleTypes.HEART, p.getX(), p.getY() + 1.5, p.getZ(), 6, 0.5, 0.4, 0.5, 0);
            }
            case VITALITY -> {
                build.vitality++;
                build.apply(p);
                say(p, "+1 heart");
            }
            case RELIC -> relicPick(p, () -> { });
            default -> { }
        }
        checkFloor(p);
    }

    /** The first time a player fells a variant (any run): it goes in their Found list, and the run banks Points for it (docs/delve/ENCOUNTERS.md). */
    private void firstKill(ServerPlayer p, String foe) {
        if (!mem.found.add("foe:" + foe)) return;
        Remembrance.changed(p.server);
        spoils.firstKill();
        Encounters.Variant v = Encounters.variant(foe);
        say(p, "+" + Spoils.E_FIRST + " Points");
    }

    /** A bow with few arrows gets eight back when a room is cleared: no run ends for want of ammunition. */
    private void restock(ServerPlayer p) {
        boolean bow = false;
        int arrows = 0;
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
            ItemStack s = p.getInventory().getItem(i);
            if (s.getItem() instanceof net.minecraft.world.item.BowItem || s.getItem() instanceof net.minecraft.world.item.CrossbowItem) bow = true;
            if (s.is(net.minecraft.world.item.Items.ARROW)) arrows += s.getCount();
        }
        if (bow && arrows < 16) p.getInventory().add(new ItemStack(net.minecraft.world.item.Items.ARROW, 8));
    }

    /** The fight rooms of the floor (not the guardian or the boss) and how many of them are cleared. */
    private int[] fightRooms() {
        int fights = 0, done = 0;
        for (Floor.Chamber c : floor.rooms)
            if (c.kind.fights && c.kind != RoomKind.GUARDIAN && c.kind != RoomKind.BOSS && c.kind != RoomKind.NEMESIS) {
                fights++;
                if (c.cleared) done++;
            }
        return new int[]{fights, done};
    }

    /** How many fight rooms open the way on: about three in five, never fewer than two. The rest are optional, for their rewards. */
    private int quota() {
        int fights = fightRooms()[0];
        return Math.min(fights, Math.max(2, (int) Math.ceil(fights * 0.6)));
    }

    /** Enough fight rooms cleared (the quota): the way to the guardian opens. */
    private void checkFloor(ServerPlayer p) {
        if (gateOpen || floor.rooms.get(1).visited) return;
        if (fightRooms()[1] < quota()) return;
        gateOpen = true;
        floor.gate(true);
        level.playSound(null, p.blockPosition(), SoundEvents.END_PORTAL_SPAWN, SoundSource.BLOCKS, 0.5f, 1.2f);
        level.playSound(null, p.blockPosition(), SoundEvents.END_PORTAL_FRAME_FILL, SoundSource.BLOCKS, 1f, 0.6f);
        level.playSound(null, p.blockPosition(), SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 1f, 0.7f);   // the way opens: heard, not read
    }

    /** After the guardian's boon: the ways down, on pedestals in its room. */
    private void routes(ServerPlayer p, Floor.Chamber c) {
        List<Plan.Route> rs = Plan.routes(floorNo, floors(), perk("cartographer"), rnd);
        int g = ++groups;
        List<BlockPos> spots = spots(c, rs.size() + 1);
        int bank = spoils.paid(Spoils.End.WOKE, pact, unquiet);
        ped(g, spots.get(rs.size()), Component.literal("Leave").withStyle(net.minecraft.ChatFormatting.GOLD), () -> {
            woke = true;
            return true;
        });
        for (int i = 0; i < rs.size(); i++) {
            Plan.Route r = rs.get(i);
            ped(g, spots.get(i), Component.literal(r.text()).withStyle(net.minecraft.ChatFormatting.AQUA), () -> {
                route = r;
                if (r.deep()) deepFloors++;
                floorNo++;
                p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30, 0, false, false));
                descend(p);
                return true;
            });
        }
    }

    // ---- quiet rooms and rewards: the player chooses by standing on a pedestal ----

    private void draft(ServerPlayer p, Floor.Chamber c, int shift, Runnable then) {
        List<Boon> offer = build.draft(build.oath != null ? build.oath.draft() : 3, perk("keen_draft") ? Math.max(1, shift) : shift, rnd);
        if (offer.isEmpty()) {
            then.run();
            return;
        }
        int cost = perk("favour") && freeRerollFloor != floorNo ? 0 : Pact.price(pact, Math.min(40, 10 + 5 * rerolls));
        List<CineNetwork.PickCard> cards = new ArrayList<>();
        for (Boon b : offer) cards.add(PickCards.boon(b, build.stack(b), DelveItems.boonIcon(b)));
        openPick(p, "Choose a boon", cards, cost, -1, i -> {
            if (i == -2) {
                if (fragments < cost) {
                    say(p, "Need " + cost);
                    return false;
                }
                fragments -= cost;
                if (cost == 0) freeRerollFloor = floorNo;
                else rerolls++;
                draft(p, c, shift, then);
                return true;
            }
            if (i < 0 || i >= offer.size()) return false;
            take(p, offer.get(i));
            then.run();
            return true;
        });
    }

    /**
     * The altar (docs/delve/ROGUELIKE.md): each pedestal binds a curse to a reward that grows with its severity (minor: a boon; major: a stronger boon and Fragments; dire, from the second
     * floor: a relic and Fragments). A third pedestal buys a curse off for Fragments; a rest lifts them too.
     */
    private void bargain(ServerPlayer p, Floor.Chamber c) {
        List<Boon> curses = new ArrayList<>(DelveData.curses());
        curses.removeAll(build.curses);
        if (floorNo == 0) curses.removeIf(k -> k.rarity() == Boon.Rarity.EPIC);
        Collections.shuffle(curses, new java.util.Random(rnd.nextLong()));
        List<Boon> offers = new ArrayList<>();
        for (Boon k : curses) {                                                         // two offers, of different severity where there is a choice
            if (offers.size() == 2) break;
            if (offers.isEmpty() || offers.get(0).rarity() != k.rarity() || curses.size() < 3) offers.add(k);
        }
        boolean cleanse = !build.curses.isEmpty();
        int n = offers.size(), g = ++groups;
        List<BlockPos> spots = spots(c, n + 1 + (cleanse ? 1 : 0));
        for (int i = 0; i < n; i++) {
            Boon k = offers.get(i);
            int sev = k.rarity().ordinal();
            int frags = sev == 0 ? 0 : 20 * sev + 10 * depth();
            List<Boon> d = sev == 2 ? List.of() : build.draft(1, sev == 0 ? 1 : 3, rnd);
            if (sev < 2 && d.isEmpty()) continue;
            net.minecraft.network.chat.MutableComponent t = Component.literal(sev == 2 ? "Dire bargain\n" : sev == 1 ? "Major bargain\n" : "Bargain\n").withStyle(net.minecraft.ChatFormatting.DARK_RED)
                    .append(Component.literal(k.name() + ": " + k.desc() + "\n").withStyle(net.minecraft.ChatFormatting.RED));
            if (sev == 2) t.append(Component.literal("A relic and " + frags + " Fragments").withStyle(net.minecraft.ChatFormatting.LIGHT_PURPLE));
            else {
                t.append(boonText(d.get(0)));
                if (frags > 0) t.append(Component.literal("\n+" + frags + " Fragments").withStyle(net.minecraft.ChatFormatting.GOLD));
            }
            ped(g, spots.get(i), t, sev == 2 ? DelveItems.curseIcon(k.id()) : DelveItems.boonIcon(d.get(0)), () -> {
                build.curses.add(k);
                if (frags > 0) award(frags, p.position());
                c.cleared = true;
                if (sev == 2) {
                    build.apply(p);
                    relicPick(p, () -> { });
                } else take(p, d.get(0));
                return true;
            });
        }
        if (cleanse) {
            int fee = Pact.price(pact, 25);
            ped(g, spots.get(n), Component.literal("Cleanse\n" + fee + " Fragments: lift your oldest curse").withStyle(net.minecraft.ChatFormatting.AQUA), () -> {
                if (fragments < fee || build.curses.isEmpty()) {
                    say(p, "Need " + fee);
                    return false;
                }
                fragments -= fee;
                build.curses.remove(0);
                build.apply(p);
                c.cleared = true;
                return true;
            });
        }
        ped(g, spots.get(n + (cleanse ? 1 : 0)), Component.literal("Decline").withStyle(net.minecraft.ChatFormatting.GRAY), () -> {
            c.cleared = true;
            return true;
        });
    }

    private void rest(ServerPlayer p, Floor.Chamber c) {
        int g = ++groups;
        List<BlockPos> spots = spots(c, 2);
        ped(g, spots.get(0), Component.literal("Rest\nHeal 60%, lift a curse").withStyle(net.minecraft.ChatFormatting.GREEN), () -> {
            p.setHealth(Math.min(p.getMaxHealth(), p.getHealth() + p.getMaxHealth() * 0.6f * Pact.healMult(pact)));
            if (perk("mended_mind")) p.setAbsorptionAmount(Math.max(p.getAbsorptionAmount(), 4f));
            for (int k = perk("exorcist") ? 2 : 1; k > 0 && !build.curses.isEmpty(); k--) build.curses.remove(0);
            build.apply(p);
            c.cleared = true;
            return true;
        });
        ped(g, spots.get(1), Component.literal("Full rest\n" + Pact.price(pact, 20) + " Fragments: full heal, lift all curses").withStyle(net.minecraft.ChatFormatting.AQUA), () -> {
            int fee = Pact.price(pact, 20);
            if (fragments < fee) {
                say(p, "Need " + fee);
                return false;
            }
            fragments -= fee;
            p.setHealth(p.getMaxHealth());
            build.curses.clear();
            build.apply(p);
            c.cleared = true;
            return true;
        });
    }

    /** A treasure room: a locked vault (a key from an elite opens it: gear, Fragments and a rare boon) beside the coffers anyone can prise open (a few Fragments). */
    private void treasure(ServerPlayer p, Floor.Chamber c) {
        level.playSound(null, c.center, SoundEvents.CHEST_OPEN, SoundSource.BLOCKS, 1f, 1f);
        int g = ++groups;
        List<BlockPos> spots = spots(c, 2);
        ped(g, spots.get(0), Component.literal("The vault").withStyle(net.minecraft.ChatFormatting.GOLD), DelveItems.key(theme.id()), Shrines.Tier.MAJOR, () -> {
            if (!spendKey(p)) {
                say(p, "Needs a key");
                return false;
            }
            level.playSound(null, c.center, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 1f, 1.3f);
            award(25 + depth() * 3, Vec3.atCenterOf(c.center));
            gearPick(p, c, RunLoot.Source.VAULT, () -> draft(p, c, 1, () -> c.cleared = true));
            return false;
        });
        ped(g, spots.get(1), Component.literal("Coffers: " + (10 + depth())).withStyle(net.minecraft.ChatFormatting.GREEN), DelveItems.fragment(5), Shrines.Tier.UNCOMMON, () -> {
            award(10 + depth(), Vec3.atCenterOf(c.center));
            c.cleared = true;
            return true;
        });
    }

    // ---- gear: found in vaults, bought in shops ----

    /** A piece of gear from the whole pack, made into Apotheosis loot, its quality rising with the floor. */
    private ItemStack gear(String kind, int bump) {
        return RunLoot.gear(kind, floorNo, bump, rnd);
    }

    private static int priceOf(ItemStack s) {
        return RunLoot.priceOf(s);
    }

    /** A pick of three (a weapon, armour and a curio) on a screen: take one, or leave them for Fragments. */
    private void gearPick(ServerPlayer p, Floor.Chamber c, RunLoot.Source src, Runnable then) {
        List<RunLoot.Card> cards = RunLoot.pick(src, floorNo, p, rnd);
        if (cards.isEmpty()) {
            then.run();
            return;
        }
        List<CineNetwork.PickCard> out = new ArrayList<>();
        for (RunLoot.Card k : cards) out.add(k.curio() ? PickCards.curio(k.stack(), CurioPool.tierOf(k.stack())) : PickCards.gear(k.stack(), ""));
        int skip = 5 + depth();
        openPick(p, "Choose your reward", out, 0, skip, i -> {
            if (i == -1) {
                award(skip, p.position());
                then.run();
                return true;
            }
            if (i < 0 || i >= cards.size()) return false;
            RunLoot.Card k = cards.get(i);
            ItemStack got = k.stack().copy();
            if (k.curio() ? !CurioPool.equip(p, got) && !p.getInventory().add(got) : !p.getInventory().add(got)) p.drop(got, false);
            gearPicks++;
            if (!k.curio()) discover(p, got);
            then.run();
            return true;
        });
    }

    // ---- the pick screen ----

    /** A pick waiting on the player's screen: {@code act} gets the card's index, -1 the skip, -2 the reroll; true when it is settled, false to leave the screen up. */
    private record Pending(int id, java.util.function.IntPredicate act) {}

    @Nullable private Pending pending;
    private int pickIds;

    private void openPick(ServerPlayer p, String title, List<CineNetwork.PickCard> cards, int reroll, int skip, java.util.function.IntPredicate act) {
        pending = new Pending(++pickIds, act);
        CineNetwork.CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> p), new CineNetwork.OpenPick(pending.id(), title, fragments, reroll, skip, cards));
    }

    private void closePick(@Nullable ServerPlayer p) {
        pending = null;
        if (p != null) CineNetwork.CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> p), new CineNetwork.OpenPick(-1, "", 0, 0, -1, List.of()));
    }

    /** The player's answer from the pick screen (from {@link CineNetwork.PickChoice}). */
    public static void choose(ServerPlayer p, int id, int index) {
        Delve d = of(p);
        if (d == null || d.pending == null || d.pending.id() != id) return;
        Pending pd = d.pending;
        d.pending = null;
        boolean settled = pd.act().test(index);
        if (!settled && d.pending == null) d.pending = pd;                                  // refused (a reroll it could not pay): the screen stays
        else if (settled && d.pending == null) {
            d.closePick(p);                                                                     // nothing else on offer: the screen goes
            if (d.floor != null) d.checkFloor(p);
        }
    }

    /** A shop: four pieces of gear on pedestals with their prices, a healing draught, and a reroll that costs more each time. Walk onto one to buy it. */
    private void shop(ServerPlayer p, Floor.Chamber c) {
        c.cleared = true;
        shopStock(p, c, 0);
    }

    private void shopStock(ServerPlayer p, Floor.Chamber c, int rolls) {
        int g = ++groups;
        String[] kinds = {"melee", "armor", rnd.nextInt(3) == 0 ? "ranged" : "melee", "armor"};
        List<BlockPos> spots = spots(c, kinds.length + 3);
        for (int i = 0; i < kinds.length; i++) {
            ItemStack s = gear(kinds[i], i == 2 ? 1 : 0);
            if (s.isEmpty()) continue;
            int price = Pact.price(pact, priceOf(s));
            Ped[] self = new Ped[1];
            self[0] = ped(g, spots.get(i), Component.literal(s.getHoverName().getString() + "\n" + price + " Fragments").withStyle(net.minecraft.ChatFormatting.WHITE), s, Shrines.Tier.COMMON, () -> {
                if (fragments < price) {
                    say(p, "Need " + price);
                    return false;
                }
                fragments -= price;
                if (!p.getInventory().add(s.copy())) p.drop(s.copy(), false);
                gearPicks++;
                discover(p, s);
                level.playSound(null, p.blockPosition(), SoundEvents.VILLAGER_YES, SoundSource.NEUTRAL, 0.8f, 1.1f);
                level.playSound(null, p.blockPosition(), SoundEvents.VILLAGER_YES, SoundSource.PLAYERS, 0.6f, 1.2f);
                clearOne(self[0]);
                return false;
            });
        }
        int draught = Pact.price(pact, 30);
        if (build.oath == null || !build.oath.noShopHeal()) ped(g, spots.get(kinds.length), Component.literal("Healing draught\n" + draught + " Fragments: heal 40%").withStyle(net.minecraft.ChatFormatting.GREEN), () -> {
            if (fragments < draught) {
                say(p, "Need " + draught);
                return false;
            }
            fragments -= draught;
            p.setHealth(Math.min(p.getMaxHealth(), p.getHealth() + p.getMaxHealth() * 0.4f));
            return false;
        });
        List<ItemStack> rel = relicOffer(p, 1);
        if (!rel.isEmpty()) {
            ItemStack r = rel.get(0);
            int price = Pact.price(pact, 60 + CurioPool.tierOf(r) * 55);
            Ped[] self = new Ped[1];
            self[0] = ped(g, spots.get(kinds.length + 2), Component.literal(r.getHoverName().getString() + "\n" + price + " Fragments").withStyle(net.minecraft.ChatFormatting.AQUA), r, Shrines.Tier.UNCOMMON, () -> {
                if (!spend(p, price)) return false;
                clearOne(self[0]);
                giveRelic(p, r);
                return false;
            });
        }
        int cost = Pact.price(pact, Math.min(50, 8 + 6 * rolls));
        ped(g, spots.get(kinds.length + 1), Component.literal("New stock\n" + cost + " Fragments").withStyle(net.minecraft.ChatFormatting.GRAY), () -> {
            if (fragments < cost) {
                say(p, "Need " + cost);
                return false;
            }
            fragments -= cost;
            clearGroup(g);
            shopStock(p, c, rolls + 1);
            return false;
        });
    }

    // ---- the blacksmith (docs/delve/ROGUELIKE.md) ----

    @Nullable private Entity smithNpc;

    /**
     * His shop (a room of his own, off a side path: {@code smith_shop} of each set): a villager armourer where the room's {@code smith} marker is. Right-click him: the pieces you carry, each with what it costs to bring up a rarity (or to reforge it at the ceiling). No word floats over him.
     */
    private void smith(ServerPlayer p, Floor.Chamber c) {
        c.cleared = true;
        if (smithNpc != null && smithNpc.isAlive()) smithNpc.discard();
        BlockPos at = null;
        for (RoomEvents.Mark m : c.events) if (m.kind().equals("smith")) at = m.pos();                  // his shop is authored: he stands where its marker is
        if (at == null) at = spots(c, 1, p.blockPosition()).get(0);
        net.minecraft.world.entity.npc.Villager v = EntityType.VILLAGER.create(level);
        if (v == null) return;
        v.setVillagerData(v.getVillagerData().setProfession(net.minecraft.world.entity.npc.VillagerProfession.ARMORER).setLevel(5));
        v.setNoAi(true);
        v.setInvulnerable(true);
        v.setSilent(true);
        v.setPersistenceRequired();
        v.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, rnd.nextFloat() * 360f, 0f);
        v.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, p.getEyePosition());
        level.addFreshEntity(v);
        smithNpc = v;
        labels.add(v);
        level.playSound(null, at, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.5f, 1.2f);
        say(p, "A blacksmith works here: right-click him");
    }

    /** Dev: the player stands a few blocks from the smith with a clear view of him (a frame of his shop). */
    public void devSmithView(ServerPlayer p) {
        if (smithNpc == null) return;
        for (int r = 4; r >= 3; r--)
            for (int[] d : new int[][]{{0, 1}, {0, -1}, {1, 0}, {-1, 0}, {1, 1}, {-1, -1}, {1, -1}, {-1, 1}}) {
                net.minecraft.world.phys.Vec3 from = smithNpc.position().add(d[0] * r, 1.6, d[1] * r);
                BlockPos feet = BlockPos.containing(from.x, from.y - 1.6, from.z);
                if (!level.getBlockState(feet).isAir() || !level.getBlockState(feet.above()).isAir() || level.getBlockState(feet.below()).isAir()) continue;
                var hit = level.clip(new net.minecraft.world.level.ClipContext(from, smithNpc.position().add(0, 1.2, 0), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, p));
                if (hit.getType() != net.minecraft.world.phys.HitResult.Type.MISS) continue;
                p.teleportTo(from.x, feet.getY(), from.z);
                p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, smithNpc.position().add(0, 1.2, 0));
                return;
            }
    }

    /** Dev ({@code -Pautoshot=delvesmith}): some run gear and Fragments, and the smith's screen as a right-click opens it. */
    public void devSmith(ServerPlayer p) {
        fragments = 900;
        for (String k : new String[]{"melee", "armor", "armor", "armor", "ranged"}) {
            ItemStack s = RunLoot.gear(k, 0, 0, rnd);
            if (!s.isEmpty()) p.getInventory().add(s);
        }
        smithScreen(p);
    }

    private static String cap(String w) {
        return Character.toUpperCase(w.charAt(0)) + w.substring(1);
    }

    private void smithScreen(ServerPlayer p) {
        int cap = Smith.cap(tier.ordinal(), pact, hard(), floorNo);
        var inv = p.getInventory();
        List<Integer> slots = new ArrayList<>();
        for (int i = 36; i < 40; i++) if (Smith.workable(inv.getItem(i))) slots.add(i);                    // armour first, then the hands, then the pack
        if (Smith.workable(inv.getItem(40))) slots.add(40);
        for (int i = 0; i < 36 && slots.size() < 6; i++) if (Smith.workable(inv.getItem(i))) slots.add(i);
        if (slots.size() > 6) slots = slots.subList(0, 6);
        List<CineNetwork.PickCard> cards = new ArrayList<>();
        for (int i : slots) {
            ItemStack s = inv.getItem(i);
            int r = Smith.rarity(s);
            cards.add(PickCards.smith(s, r < cap ? "To " + cap(RunLoot.RARITY[r + 1]) + " for " + Pact.price(pact, Smith.upPrice(s, r + 1)) + " Fragments." : "Reforge it for " + Pact.price(pact, Smith.rerollPrice(s)) + " Fragments."));
        }
        if (cards.isEmpty()) {
            say(p, "Nothing here to work");
            return;
        }
        List<Integer> chosen = slots;
        openPick(p, "Blacksmith: up to " + cap(RunLoot.RARITY[cap]), cards, 0, 0, i -> {
            if (i < 0) return true;
            int slot = chosen.get(i);
            ItemStack s = inv.getItem(slot);
            if (!Smith.workable(s)) return false;
            int r = Smith.rarity(s);
            boolean up = r < cap;
            int price = Pact.price(pact, up ? Smith.upPrice(s, r + 1) : Smith.rerollPrice(s));
            if (fragments < price) {
                say(p, "Need " + price);
                return false;
            }
            ItemStack out = GearPool.affix(new ItemStack(s.getItem()), RunLoot.RARITY[up ? r + 1 : Math.max(0, r)], rnd);
            if (Smith.rarity(out) < 0) {
                say(p, "He cannot work that");
                return false;
            }
            fragments -= price;
            inv.setItem(slot, out);
            discover(p, out);
            level.playSound(null, p.blockPosition(), SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 0.8f, 1f);
            level.playSound(null, p.blockPosition(), SoundEvents.VILLAGER_WORK_ARMORER, SoundSource.NEUTRAL, 1f, 1f);
            build.apply(p);
            smithScreen(p);
            return false;
        });
    }

    private void take(ServerPlayer p, Boon b) {
        build.add(b);
        if (mem.found.add(b.id())) {
            Remembrance.changed(p.server);
        }
        build.apply(p);
    }

    // ---- relics: real items from the pack's mods (docs/delve/OVERHAUL.md section 5) ----

    /** Up to {@code n} different relics the player does not hold. */
    private List<ItemStack> relicOffer(ServerPlayer p, int n) {
        List<ItemStack> out = new ArrayList<>();
        for (int tries = 0; tries < n * 6 && out.size() < n; tries++) {
            ItemStack s = CurioPool.roll(RunLoot.rarity(floorNo, 1, rnd), p, rnd);
            if (s.isEmpty()) continue;
            boolean dup = false;
            for (ItemStack o : out) dup |= o.getItem() == s.getItem();
            if (!dup) out.add(s);
        }
        return out;
    }

    private void giveRelic(ServerPlayer p, ItemStack s) {
        ItemStack got = s.copy();
        boolean worn = CurioPool.equip(p, got);
        if (!worn && !p.getInventory().add(got)) p.drop(got, false);
        build.apply(p);
        if (!worn) say(p, "In your pack");
    }

    /** A pick of three relics; a skip pays Fragments. With no relics to offer (a pack without those mods), a rare boon instead. */
    private void relicPick(ServerPlayer p, Runnable then) {
        List<ItemStack> offer = relicOffer(p, 3);
        if (offer.isEmpty()) {
            draft(p, floor.rooms.get(0), 1, then);
            return;
        }
        List<CineNetwork.PickCard> cards = new ArrayList<>();
        for (ItemStack s : offer) cards.add(PickCards.curio(s, CurioPool.tierOf(s)));
        int skip = 8 + depth();
        openPick(p, "Choose a relic", cards, 0, skip, i -> {
            if (i == -1) {
                award(skip, p.position());
                then.run();
                return true;
            }
            if (i < 0 || i >= offer.size()) return false;
            giveRelic(p, offer.get(i));
            then.run();
            return true;
        });
    }

    private boolean spend(ServerPlayer p, int cost) {
        if (fragments < cost) {
            say(p, "Need " + cost);
            return false;
        }
        fragments -= cost;
        return true;
    }

    private static MutableComponent boonText(Boon b) {
        return Component.literal(b.name() + " [" + b.family() + "]\n").withStyle(net.minecraft.ChatFormatting.getByName(b.rarity().color))
                .append(Component.literal(b.desc()).withStyle(net.minecraft.ChatFormatting.WHITE));
    }

    /** {@code n} standing places near the room's centre, three blocks apart. */
    private List<BlockPos> spots(Floor.Chamber c, int n) {
        return spots(c, n, null);
    }

    /** As {@link #spots(Floor.Chamber, int)}, none within three blocks of {@code avoid} (where the player stands). */
    private List<BlockPos> spots(Floor.Chamber c, int n, @Nullable BlockPos avoid) {
        List<BlockPos> cells = new ArrayList<>(c.low);
        cells.addAll(c.high);
        if (avoid != null) cells.removeIf(b -> b.distSqr(avoid) < 10);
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

    private Ped ped(int g, BlockPos at, Component text, BooleanSupplier pick) {
        return ped(g, at, text, ItemStack.EMPTY, pick);
    }

    /** A pedestal: stand on it to choose. {@code icon} floats over it (a rune for a boon's school, the gear itself in a shop). */
    private Ped ped(int g, BlockPos at, Component text, ItemStack icon, BooleanSupplier pick) {
        return ped(g, at, text, icon, Shrines.Tier.CHOICE, pick);
    }

    private Ped ped(int g, BlockPos at, Component text, Shrines.Tier tier, BooleanSupplier pick) {
        return ped(g, at, text, ItemStack.EMPTY, tier, pick);
    }

    /**
     * A reward or a choice standing in the world (Reliquary): what it gives hangs turning over a gem of its {@code tier}, shards circling, a word or two over
     * it. Right-click to take it; walking over it does nothing.
     */
    private Ped ped(int g, BlockPos at, Component text, ItemStack icon, Shrines.Tier tier, BooleanSupplier pick) {
        Reliquary.Shown shown = Reliquary.raise(level, at, tier, icon);
        Ped d = new Ped(g, at, text.getString().isBlank() ? null : label(at.above(2), text, 0.6), null, pick, Map.of(), tier, shown);
        peds.add(d);
        return d;
    }

    // ---- what a room holds besides its fight (docs/delve/GRAND_ROOMS.md): finds and hazards, data markers its builder set ----

    /** A find waiting to be seen: it rises when the player comes near. */
    private record Secret(BlockPos at, Shrines.Tier tier, @Nullable Runnable taken, int mult) {
        Secret(BlockPos at, Shrines.Tier tier, @Nullable Runnable taken) {
            this(at, tier, taken, 1);
        }

        Secret(BlockPos at, Shrines.Tier tier) {
            this(at, tier, null, 1);
        }
    }

    /** A place that hurts to stand in, shown all the time so it is never a surprise. */
    private record Hazard(BlockPos at, String kind, int r) {}

    private final List<Secret> secrets = new ArrayList<>();
    private final List<Hazard> hazards = new ArrayList<>();

    /**
     * A lair (marker {@code lair tier=<t> r=<n>}): an optional fight out of the way. Something sleeps on a find; its breath shows where. Come within
     * {@code r} and it wakes (an elite of the set); the find rises where it fell. Leave it be and nothing happens.
     */
    private static final class Lair {
        final BlockPos at;
        final Shrines.Tier tier;
        final int r;
        @Nullable Mob guard;

        Lair(BlockPos at, Shrines.Tier tier, int r) {
            this.at = at;
            this.tier = tier;
            this.r = r;
        }
    }

    private final List<Lair> lairs = new ArrayList<>();

    /** Room {@code c}'s markers come into play: its hazards when it is first entered, its finds when {@code finds} (a fight room's once it is won). */
    private void features(Floor.Chamber c, boolean finds) {
        List<RoomEvents.Mark> spots = new ArrayList<>();
        for (RoomEvents.Mark m : c.events) {
            if (m.kind().equals("hazard") && !c.visitedHazards) hazards.add(new Hazard(m.pos(), m.s("kind", "fumes"), Math.max(2, Math.min(10, m.i("r", 4)))));
            if (m.kind().equals("lair") && !c.visitedHazards) lairs.add(new Lair(m.pos(), Shrines.Tier.of(m.s("tier", "rare")), Math.max(4, Math.min(14, m.i("r", 8)))));
            if (!finds || !(m.kind().equals("find") || m.kind().equals("spot"))) continue;
            Shrines.Tier t = Shrines.Tier.of(m.s("tier", "common"));
            if (c.grand()) { spots.add(m); continue; }
            if (m.kind().equals("spot")) continue;
            if (m.i("secret", 0) == 1) secrets.add(new Secret(m.pos(), t));
            else find(m.pos(), t);
        }
        if (finds && c.grand()) hoardSpots(spots);
        c.visitedHazards = true;
        if (finds) c.events.removeIf(m -> m.kind().equals("find") || m.kind().equals("spot"));
        if (finds && c.grand() && !c.hunted && c.kind != RoomKind.BOSS && spots.isEmpty()) hunt(c);
        if (finds && !c.grand() && !c.hunted && c.idx > 1 && c.kind != RoomKind.BOSS && c.kind != RoomKind.GUARDIAN && c.low.size() >= 30 && rnd.nextInt(100) < 35) secretCorner(c);
    }

    /**
     * A grand room's loot sits on the spots its builder set (the room's {@code find} markers: a ledge, a grotto, the crag's top), never at random. Taking every
     * one raises the hoard on the highest spot. Nothing glows: they are found by knowing the room.
     */
    private void hoardSpots(List<RoomEvents.Mark> pool) {
        if (pool.isEmpty()) return;
        List<RoomEvents.Mark> all = new ArrayList<>(pool);
        java.util.Collections.shuffle(all, new java.util.Random(rnd.nextLong()));
        int want = Math.min(all.size(), 6 + rnd.nextInt(3));                                    // six to eight of the room's many spots, a different set every run
        List<RoomEvents.Mark> spots = new ArrayList<>();
        for (RoomEvents.Mark m : all)
            if (spots.size() < want && spots.stream().allMatch(q -> q.pos().distSqr(m.pos()) >= 12 * 12)) spots.add(m);
        for (RoomEvents.Mark m : all) if (spots.size() < want && !spots.contains(m)) spots.add(m);
        List<Shrines.Tier> tiers = new ArrayList<>(List.of(Shrines.Tier.RARE, Shrines.Tier.SPECIAL, Shrines.Tier.RARE, Shrines.Tier.UNCOMMON, Shrines.Tier.UNCOMMON,
                Shrines.Tier.UNCOMMON, Shrines.Tier.COMMON, Shrines.Tier.COMMON));
        java.util.Collections.shuffle(tiers, new java.util.Random(rnd.nextLong()));
        int[] left = {spots.size()};
        BlockPos hoard = spots.get(0).pos();
        for (RoomEvents.Mark m : spots) if (m.pos().getY() > hoard.getY()) hoard = m.pos();
        BlockPos top = hoard;
        Runnable taken = () -> {
            if (--left[0] > 0) return;
            level.playSound(null, top, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.BLOCKS, 1.5f, 1f);
            find(top, Shrines.Tier.MAJOR, null, 2);
        };
        for (int i = 0; i < spots.size(); i++) {
            RoomEvents.Mark m = spots.get(i);
            Shrines.Tier t = tiers.get(i);
            if (m.i("secret", 0) == 1 || rnd.nextInt(100) < 40) secrets.add(new Secret(m.pos(), t, taken, 2));
            else find(m.pos(), t, taken, 2);
        }
    }

    /** An ordinary room's hidden cache (a third of them): in the corner furthest from its centre; it shimmers when you come near and rises when you stand on it. */
    private void secretCorner(Floor.Chamber c) {
        c.hunted = true;
        BlockPos far = c.low.get(0);
        for (BlockPos b : c.low) if (b.distSqr(c.center) > far.distSqr(c.center)) far = b;
        secrets.add(new Secret(far, rnd.nextInt(10) < 3 ? Shrines.Tier.RARE : Shrines.Tier.UNCOMMON));
    }

    /**
     * A reason to explore a grand room (2026-11-14, the owner: "no reason to explore the huge rooms"): finds scattered to its far corners, spread as far from
     * each other as the room allows. A rare one's beam shows from across the room; the rest are found by walking.
     */
    private void hunt(Floor.Chamber c) {
        c.hunted = true;
        List<BlockPos> cells = new ArrayList<>(c.low);
        cells.addAll(c.high);
        if (cells.size() < 20) return;
        Shrines.Tier[] tiers = {Shrines.Tier.UNCOMMON, Shrines.Tier.RARE, Shrines.Tier.UNCOMMON, Shrines.Tier.UNCOMMON, Shrines.Tier.RARE, Shrines.Tier.UNCOMMON, Shrines.Tier.COMMON};
        List<BlockPos> out = new ArrayList<>();
        BlockPos first = cells.get(0);
        for (BlockPos b : cells) if (b.distSqr(c.center) > first.distSqr(c.center)) first = b;
        out.add(first);
        while (out.size() < tiers.length) {                                                     // farthest-point spread
            BlockPos best = null;
            double bd = 0;
            for (BlockPos b : cells) {
                double d = Double.MAX_VALUE;
                for (BlockPos q : out) d = Math.min(d, q.distSqr(b));
                if (d > bd) { bd = d; best = b; }
            }
            if (best == null || bd < 14 * 14) break;
            out.add(best);
        }
        // the hoard: every find of the room taken (the hidden ones too) raises a major find on its high ground
        int[] left = {out.size()};
        BlockPos top = cells.get(0);
        for (BlockPos b : cells) if (b.getY() > top.getY()) top = b;
        BlockPos hoard = top;
        Runnable taken = () -> {
            if (--left[0] > 0) return;
            level.playSound(null, hoard, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.BLOCKS, 1.5f, 1f);
            find(hoard, Shrines.Tier.MAJOR);
        };
        for (int i = 0; i < out.size(); i++) {
            if (i >= 3 && i % 2 == 1) secrets.add(new Secret(out.get(i), tiers[i], taken));     // two or three of them lie hidden: they shimmer when you are near
            else find(out.get(i), tiers[i], taken);
        }
    }

    /** A hidden find rises when the player is within five blocks of it, with a sound that turns the head. */
    private void secrets(ServerPlayer p) {
        for (var it = secrets.iterator(); it.hasNext(); ) {
            Secret s = it.next();
            double d2 = s.at().distSqr(p.blockPosition());
            if (d2 > 25) {
                if (d2 < 7 * 7 && age % 20 == 0) {                                          // a shimmer a careful eye catches
                    level.sendParticles(ParticleTypes.ENCHANT, s.at().getX() + 0.5, s.at().getY() + 0.8, s.at().getZ() + 0.5, 6, 0.4, 0.5, 0.4, 0.3);
                    if (d2 < 6 * 6) level.playSound(null, s.at(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.4f, 0.6f);
                }
                continue;
            }
            it.remove();
            level.playSound(null, s.at(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 1.5f, 0.5f);
            find(s.at(), s.tier(), s.taken(), s.mult());
            if (!secretKeyGiven && floor.rooms.stream().anyMatch(c -> c.kind == RoomKind.TREASURE && !c.cleared)) {   // the first secret of a floor with a vault keeps its key
                secretKeyGiven = true;
                dropKey(Vec3.atCenterOf(s.at()).add(0, 0.5, 0));
            }
        }
    }

    /**
     * A find: a shrine of its tier, paying by tier. Common and uncommon pay Fragments; rare a pick of gear; special a relic; major a boon and gear.
     * Fragments are dropped as orbs where it stands (the pickup sound tells how much).
     */
    private void find(BlockPos at, Shrines.Tier t) {
        find(at, t, null);
    }

    private void find(BlockPos at, Shrines.Tier t, @Nullable Runnable taken) {
        find(at, t, taken, 1);
    }

    /** {@code mult}: 2 for a grand room's spots (twice the Fragments; its hoard also gives a relic). */
    private void find(BlockPos at, Shrines.Tier t, @Nullable Runnable taken, int mult) {
        int g = ++groups;
        ItemStack icon = switch (t) {
            case COMMON, CHOICE -> DelveItems.fragment(3);
            case UNCOMMON -> DelveItems.fragment(8);
            case RARE -> new ItemStack(net.minecraft.world.item.Items.DIAMOND_SWORD);
            case SPECIAL -> new ItemStack(net.minecraft.world.item.Items.AMETHYST_SHARD);
            case MAJOR -> new ItemStack(net.minecraft.world.item.Items.NETHER_STAR);
        };
        ped(g, at, Component.empty(), icon, t, () -> {                                              // no words: the shrine says what it is
            ServerPlayer p = level.getServer().getPlayerList().getPlayer(player);
            if (p == null) return false;
            Vec3 v = Vec3.atCenterOf(at);
            switch (t) {
                case COMMON, CHOICE -> award((6 + depth()) * mult, v);
                case UNCOMMON -> award((14 + depth() * 2) * mult, v);
                case RARE -> {
                    award((10 + depth()) * mult, v);
                    gearPick(p, last != null ? last : floor.rooms.get(0), RunLoot.Source.ELITE, () -> { });
                }
                case SPECIAL -> {
                    award((10 + depth()) * mult, v);
                    relicPick(p, () -> { });
                }
                case MAJOR -> {
                    award((25 + depth() * 2) * mult, v);
                    Floor.Chamber c = last != null ? last : floor.rooms.get(0);
                    draft(p, c, 1, () -> gearPick(p, c, RunLoot.Source.VAULT, () -> { if (mult > 1) relicPick(p, () -> { }); }));
                }
            }
            if (taken != null) taken.run();
            return true;
        });
    }

    /** Lairs: asleep they breathe; near, they wake; their guard dead, the find rises where it fell. */
    private void lairs(ServerPlayer p) {
        for (var it = lairs.iterator(); it.hasNext(); ) {
            Lair l = it.next();
            double x = l.at.getX() + 0.5, y = l.at.getY() + 0.5, z = l.at.getZ() + 0.5;
            if (l.guard == null) {
                if (age % 10 == 0) {
                    level.sendParticles(ParticleTypes.SMOKE, x, y + 0.4, z, 3, 0.6, 0.2, 0.6, 0.01);
                    level.sendParticles(Encounters.element(Encounters.roster(theme.id()).element()).aura(), x, y + 0.2, z, 2, 0.8, 0.1, 0.8, 0.0);
                }
                if (age % 80 == 0) level.playSound(null, l.at, SoundEvents.WARDEN_NEARBY_CLOSE, SoundSource.HOSTILE, 0.5f, 0.6f);
                if (p.blockPosition().distSqr(l.at) > l.r * l.r || Math.abs(p.getY() - y) > 6) continue;
                Director.Spawn sp = director.hunter(theme, depth(), rnd);
                l.guard = Spawner.spawn(level, l.at, sp, depth(), null, unquiet, p, director.boost());
                level.playSound(null, l.at, SoundEvents.WARDEN_EMERGE, SoundSource.HOSTILE, 1f, 0.9f);
                level.sendParticles(ParticleTypes.LARGE_SMOKE, x, y + 0.5, z, 30, 1, 0.6, 1, 0.03);
                if (l.guard == null) {                                                           // nothing of the set could wake: the find is simply there
                    find(l.at, l.tier);
                    it.remove();
                } else l.guard.setTarget(p);
                continue;
            }
            if (l.guard.isAlive()) {
                if (age % 40 == 0 && l.guard.getTarget() == null) l.guard.setTarget(p);
                if (l.guard.blockPosition().distSqr(l.at) > 30 * 30) l.guard.teleportTo(x, y, z);   // it does not leave its lair for good
                continue;
            }
            it.remove();
            if (l.guard.getRemovalReason() == Entity.RemovalReason.KILLED || l.guard.deathTime > 0) find(l.at, l.tier);
        }
    }

    /** Hazards breathe all the time (seen from afar) and bite while the player stands in them. */
    private void hazards(ServerPlayer p) {
        for (Hazard h : hazards) {
            double x = h.at().getX() + 0.5, y = h.at().getY() + 0.3, z = h.at().getZ() + 0.5;
            boolean in = p.blockPosition().distSqr(h.at()) <= h.r() * h.r() && Math.abs(p.getY() - h.at().getY()) < 4;
            switch (h.kind()) {
                case "soulfire" -> {
                    level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x, y, z, 6, h.r() * 0.4, 0.3, h.r() * 0.4, 0.01);
                    level.sendParticles(ParticleTypes.SOUL, x, y + 0.6, z, 1, h.r() * 0.4, 0.4, h.r() * 0.4, 0.02);
                    if (in) p.addEffect(new MobEffectInstance(MobEffects.WITHER, 50, 0, false, true));
                }
                case "cold" -> {
                    level.sendParticles(ParticleTypes.SNOWFLAKE, x, y + 0.5, z, 8, h.r() * 0.4, 0.6, h.r() * 0.4, 0.01);
                    if (in) {
                        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1, false, true));
                        p.setTicksFrozen(Math.min(p.getTicksRequiredToFreeze() + 40, p.getTicksFrozen() + 25));
                    }
                }
                default -> {                                                                    // fumes
                    level.sendParticles(new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(0.55f, 0.85f, 0.2f), 2.2f),
                            x, y + 0.8, z, 10, h.r() * 0.45, 0.8, h.r() * 0.45, 0);
                    if (age % 40 == 0) level.playSound(null, h.at(), SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 0.4f, 0.6f);
                    if (in) p.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0, false, true));
                }
            }
        }
    }

    /** One pedestal gone (a shop item bought), the others stay. */
    private void clearOne(Ped d) {
        if (d.label() != null) {
            d.label().discard();
            labels.remove(d.label());
        }
        if (d.icon() != null) {
            d.icon().discard();
            labels.remove(d.icon());
        }
        Shrines.lower(level, d.restore());
        d.shown().discard();
        peds.remove(d);
    }

    /**
     * Stands on a pedestal to choose. It fires once and not again until the player has stepped off that spot: a pedestal that stays (the
     * Remembrance screen, a shop item too dear) would otherwise fire every two seconds, and a screen that reopens itself cannot be left.
     */
    private void pick(ServerPlayer p) {
        Ped on = clicked;
        clicked = null;
        if (on == null || !peds.contains(on) || pedCooldown > 0) return;
        pedCooldown = 10;
        if (on.pick().getAsBoolean()) {
            level.playSound(null, on.pos(), Shrines.taken(on.tier()), SoundSource.BLOCKS, 1f, 1f);
            Reliquary.burst(level, on.shown());
            clearGroup(on.group());
            if (floor != null) checkFloor(p);
        }
    }

    /** A right-click on one of the run's rewards (DelveEvents): it is taken on the next tick. True when {@code e} was one. */
    public boolean interact(ServerPlayer p, Entity e) {
        if (e == smithNpc && smithNpc != null && smithNpc.isAlive()) {
            smithScreen(p);
            return true;
        }
        for (Ped d : peds) if (d.shown().hit == e || d.shown().parts.contains(e)) {
            clicked = d;
            return true;
        }
        return false;
    }

    private void clearGroup(int g) {
        for (Ped d : new ArrayList<>(peds)) {
            if (d.group() != g) continue;
            clearOne(d);
        }
    }

    // ---- door signs were removed: what lies beyond a door is a surprise ----

    private void dropSigns(Floor.Chamber c) {
        List<Entity> l = signs.remove(c.idx);
        if (l != null) for (Entity e : l) {
            e.discard();
            labels.remove(e);
        }
    }

    private void clearLabels() {
        secrets.clear();
        hazards.clear();
        for (Lair l : lairs) if (l.guard != null) l.guard.discard();
        if (life != null) life.clear();
        lairs.clear();
        for (Wander w : wanderers) w.m().discard();
        wanderers.clear();
        for (Entity e : labels) e.discard();
        labels.clear();
        for (Ped d : peds) d.shown().discard();
        peds.clear();
        clicked = null;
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

    /** Every Fragment payout is doubled (2026-11-14, the owner: "too little now"). */
    private static final float BASE_FRAGMENTS = 2f;

    private float fragMult() {
        return BASE_FRAGMENTS + (float) build.frag + (facet == Facet.MERCANTILE ? 0.25f : 0) + (float) (Rating.FRAGMENTS * rating());
    }

    private void award(int n) {
        fragments += Math.round(n * fragMult());
    }

    /** {@code n} Fragments as heaps on the floor at {@code at}: the player picks them up by walking close. */
    private void award(int n, Vec3 at) {
        int v = Math.round(n * fragMult());
        if (v <= 0) return;
        int[] count = new int[DelveItems.VALUES.length];
        int rest = v;
        for (int i = 0; i < count.length; i++) {
            count[i] = rest / DelveItems.VALUES[i];
            rest %= DelveItems.VALUES[i];
        }
        while (count[0] + count[1] + count[2] > 10) {                       // never a swarm: five singles fold into a cluster
            if (count[2] >= 5) {
                count[2] -= 5;
                count[1]++;
            } else if (count[1] >= 5) {
                count[1] -= 5;
                count[0]++;
            } else break;
        }
        for (int i = 0; i < count.length; i++)
            for (int k = 0; k < count[i]; k++) spill(DelveItems.fragment(DelveItems.VALUES[i]), DelveItems.VALUES[i], false, at);
    }

    private void dropKey(Vec3 at) {
        spill(DelveItems.key(theme.id()), 0, true, at);
    }

    private void spill(ItemStack s, int value, boolean key, Vec3 at) {
        if (s.isEmpty()) {
            fragments += value;
            return;
        }
        ItemEntity e = new ItemEntity(level, at.x, at.y + 0.6, at.z, s, (rnd.nextDouble() - 0.5) * 0.25, 0.25 + rnd.nextDouble() * 0.15, (rnd.nextDouble() - 0.5) * 0.25);
        e.setPickUpDelay(32767);                                           // never picked up by the game: collect() takes it
        e.setUnlimitedLifetime();
        
        level.addFreshEntity(e);
        pickups.add(new Pick(e, value, key, age));
    }

    /** Heaps and keys within reach are taken (a Fragment adds to the wallet, a key goes to the pack); near ones drift to the player. */
    private void collect(ServerPlayer p) {
        if (pickups.isEmpty()) return;
        for (var it = pickups.iterator(); it.hasNext(); ) {
            Pick k = it.next();
            ItemEntity e = k.e();
            if (!e.isAlive()) {
                it.remove();
                continue;
            }
            if (age - k.born() < 12) continue;
            Vec3 to = p.position().add(0, 0.7, 0).subtract(e.position());
            double d = to.length();
            if (d < 1.4) {
                take(p, k);
                e.discard();
                it.remove();
            } else if (d < 5) e.setDeltaMovement(e.getDeltaMovement().scale(0.6).add(to.normalize().scale(0.18)));
        }
    }

    private void take(ServerPlayer p, Pick k) {
        take(p, k, true);
    }

    private void take(ServerPlayer p, Pick k, boolean sound) {
        if (k.key()) {
            ItemStack s = k.e().getItem().copy();
            if (!p.getInventory().add(s)) p.drop(s, false);
            level.playSound(null, p.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.6f, 1.4f);
        } else {
            fragments += k.value();
            if (sound) fragmentSound(p, k.value());
        }
    }

    /** What taking a heap sounds like: a bright chime for a splinter, a ring and a rising note for a cluster, a full chord for a hoard. */
    private void fragmentSound(ServerPlayer p, int value) {
        BlockPos at = p.blockPosition();
        float pitch = 1.3f + (rnd.nextFloat() - 0.5f) * 0.2f;
        level.playSound(null, at, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9f, pitch);
        level.playSound(null, at, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.35f, pitch + 0.2f);
        if (value >= 5) level.playSound(null, at, SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.PLAYERS, 0.7f, 1.2f);
        if (value >= 25) {
            level.playSound(null, at, SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.45f, 1.6f);
            level.playSound(null, at, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 0.9f, 1.1f);
        }
    }

    /** Whatever still lies on the floor is taken at once (the floor is ending, or the run). */
    private void collectAll(@Nullable ServerPlayer p) {
        for (Pick k : pickups) {
            if (!k.e().isAlive()) continue;
            if (p != null) take(p, k, false);
            else fragments += k.value();
            k.e().discard();
        }
        if (p != null && !pickups.isEmpty()) fragmentSound(p, 5);
        pickups.clear();
    }

    /** True when {@code p} carries a delve key, and one is taken. */
    private boolean spendKey(ServerPlayer p) {
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
            ItemStack s = p.getInventory().getItem(i);
            if (DelveItems.isKey(s)) {
                s.shrink(1);
                return true;
            }
        }
        return false;
    }

    /** A line over the hotbar, never in chat: what the delve's screens and HUD show is not repeated. */
    void say(ServerPlayer p, String s) {
        p.displayClientMessage(Component.literal(s), true);
        hold = 40;
    }

    private CineNetwork.DelveHud lastHud;
    private CineNetwork.DelveMap lastMap;

    /** The floor's map as the player has seen it: only rooms already entered, with their doorways (the rest stays hidden). */
    private CineNetwork.DelveMap mapView() {
        int x0 = Integer.MAX_VALUE, z0 = Integer.MAX_VALUE, x1 = Integer.MIN_VALUE, z1 = Integer.MIN_VALUE;
        List<CineNetwork.MapRoom> rooms = new ArrayList<>();
        for (Floor.Chamber c : floor.rooms) {
            var b = c.box();
            x0 = Math.min(x0, b.minX());
            z0 = Math.min(z0, b.minZ());
            x1 = Math.max(x1, b.maxX());
            z1 = Math.max(z1, b.maxZ());
            if (!c.visited) continue;
            List<Integer> doors = new ArrayList<>();
            for (int d = 0; d < c.at.shape.conns().size(); d++) {
                if (c.at.link[d] < 0) continue;
                BlockPos q = c.at.door(d);
                doors.add(q.getX());
                doors.add(q.getZ());
                doors.add(floor.rooms.get(c.at.link[d]).visited ? 1 : 0);
            }
            boolean boss = c.kind == RoomKind.BOSS || c.kind == RoomKind.GUARDIAN || c.kind == RoomKind.MINIBOSS || c.kind == RoomKind.NEMESIS;
            rooms.add(new CineNetwork.MapRoom(b.minX(), b.minZ(), b.maxX(), b.maxZ(), c.cleared, boss, doors));
        }
        return rooms.isEmpty() ? new CineNetwork.DelveMap(0, 0, 0, 0, rooms) : new CineNetwork.DelveMap(x0, z0, x1, z1, rooms);
    }

    /** The HUD's numbers to the player (when they change); {@code on} false takes it down. */
    private void hud(ServerPlayer p, boolean on) {
        CineNetwork.DelveMap mp = on && floor != null ? mapView() : new CineNetwork.DelveMap(0, 0, 0, 0, List.of());
        if (!mp.equals(lastMap)) {
            lastMap = mp;
            CineNetwork.CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> p), mp);
        }
        CineNetwork.DelveHud m;
        if (!on || floor == null) m = new CineNetwork.DelveHud(false, "", "", "", 0, 0, 0, 0, 0, 0, 0, 0, 0, false, false, "");
        else {
            int[] f = fightRooms();
            Floor.Chamber c = fighting != null ? fighting : last;
            int boons = 0;
            for (int n : build.stacks.values()) boons += n;
            m = new CineNetwork.DelveHud(true, theme.name() + (life == null || life.tally().isEmpty() ? "" : " · " + life.tally()), c == null ? "" : fight != null && c == fighting ? fight.label() : c.kind.label, c != null && c.mutator != null ? c.mutator.label : "", floorNo + 1, floors(), fragments, f[1], quota(), f[0],
                    fight == null ? 0 : fight.alive(), boons, build.curses.size(), gateOpen, state != State.ROAM, theme.id());
        }
        if (!m.equals(lastHud)) {
            lastHud = m;
            CineNetwork.CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> p), m);
        }
        if (!on || floor == null) return;
        CineNetwork.DelveClock v = new CineNetwork.DelveClock(Math.max(0, (MemoryRealm.DELVE_LIMIT_TICKS - age) / 20));
        if (v.equals(lastClock)) return;
        lastClock = v;
        CineNetwork.CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> p), v);
    }

    private String describeRooms() {
        StringBuilder s = new StringBuilder();
        for (Floor.Chamber c : floor.rooms) s.append(s.length() == 0 ? "" : ", ").append(c.piece == null ? "?" : c.piece.id()).append('=').append(c.kind.label);
        return s.toString();
    }

    // ---- dev ----

    /** Dev: ends the current fight at once. */
    public void skip() {
        if (fight != null) fight.skip();
        if (state == State.BOSS && boss != null) {
            Entity b = level.getEntity(boss);
            if (b != null) b.discard();
        }
    }

    /**
     * Dev ({@code -Pautoshot=delvefight}): a fight of {@code goal} staged in the floor's roomiest fight room not yet entered (an elite room for a purge), the
     * player in its middle. Answers what was staged.
     */
    public String devFight(ServerPlayer p, Goal goal) {
        if (floor == null) return "no floor";
        if (fighting != null) {
            skip();
            endEvents();
            floor.unlock(fighting);
            fighting = null;
            state = State.ROAM;
        }
        closePick(p);
        clearGroup(groups);
        Floor.Chamber best = null;
        for (Floor.Chamber c : floor.rooms)
            if (c.idx > 1 && !c.visited && c.kind.fights && c.kind != RoomKind.BOSS && (best == null || c.low.size() + c.high.size() > best.low.size() + best.high.size())) best = c;
        if (best == null) return "no fight room left";
        best.kind = goal == Goal.PURGE ? RoomKind.ELITE : RoomKind.COMBAT;
        best.goal = goal;
        best.mutator = null;
        best.visited = true;
        dropSigns(best);
        go(p, best.center);
        fightIn(p, best);
        BlockPos nest = fight.devNest();
        if (nest != null) {                                                                     // a few blocks from a nest, looking at it
            BlockPos at = best.center;
            for (BlockPos b : best.low) {
                double d = b.distSqr(nest);
                if (d >= 16 && d <= 36 && Math.abs(b.getY() - nest.getY()) <= 1) {
                    at = b;
                    break;
                }
            }
            double dx = nest.getX() + 0.5 - (at.getX() + 0.5), dz = nest.getZ() + 0.5 - (at.getZ() + 0.5);
            p.teleportTo(level, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, (float) Math.toDegrees(Math.atan2(-dx, dz)), 15f);
            GroidCinematics.LOG.info("[delve-fight] nest block at {}: {}", nest, level.getBlockState(nest));
        }
        return goal + " in " + (best.piece == null ? "?" : best.piece.id()) + " (" + (best.low.size() + best.high.size()) + " cells) as " + fight.goal;
    }

    /** Dev: what the fight is at. */
    public String devFightState() {
        return fight == null ? "no fight" : fight.label() + ", " + fight.alive() + " foes, state " + state + ", pedestals " + peds.size();
    }

    /** Dev: every nest of the fight struck apart. */
    public void devBreakNests(ServerPlayer p) {
        if (fight != null) fight.devBreakNests(p);
    }

    /** Dev: onto pedestal {@code i}. */
    /** Dev (docs/delve/FLOW.md): nothing in the floor wakes while the camera goes round it. */
    public boolean devSightsee;

    /** Dev: the placed floor, walked from the entrance through its real blocks and written up; the report also goes to {@code delve_flow_<set>_<floor>.txt}. */
    public String devFlowReport() {
        floor.gate(true);
        String out = floor.flowReport(floorNo);
        floor.gate(false);
        return out;
    }

    /** Dev: the player stood in room {@code i}, looking across it. Returns what it is. */
    public String devGoto(ServerPlayer p, int i) {
        Floor.Chamber c = floor.rooms.get(i);
        BlockPos at = c.center;
        p.teleportTo(level, at.getX() + 0.5, at.getY() + 1.5, at.getZ() + 0.5, rnd.nextFloat() * 360f, 10f);
        return c.idx + " " + c.kind + " " + (c.piece == null ? "?" : c.piece.id()) + (c.foe == null ? "" : " foe " + c.foe);
    }

    /** Dev: every room of the floor, its kind and part, one per line. */
    public String devRoomList() {
        StringBuilder b = new StringBuilder();
        for (Floor.Chamber c : floor.rooms)
            b.append(c.idx).append(' ').append(c.kind).append(' ').append(c.piece == null ? "?" : c.piece.id()).append(c.grand() ? " GRAND" : "").append(c.visited ? " visited" : "")
                    .append(c.kind.fights ? " reward=" + c.reward + " goal=" + c.goal : "").append('\n');
        return b.toString();
    }

    public int devRooms() {
        return floor.rooms.size();
    }

    /** Dev: on to the next floor, by the plain way. */
    public void devDescend(ServerPlayer p) {
        floorNo++;
        route = Plan.FIRST;
        descend(p);
    }

    /** Dev: stand three blocks from reward {@code i}, looking at it; false when there is none. */
    public boolean devFacePed(ServerPlayer p, int i) {
        if (i >= peds.size()) return false;
        BlockPos at = peds.get(i).pos();
        p.teleportTo(level, at.getX() + 0.5, at.getY(), at.getZ() + 3.5, 180f, 15f);
        return true;
    }

    /** Dev: the player is taken to the nearest reward and clicks it. Answers what it was, and the hidden finds still to come. */
    public String devTakeNearest(ServerPlayer p, boolean secretFirst) {
        if (secretFirst && !secrets.isEmpty()) {
            Secret s = secrets.get(0);
            p.teleportTo(level, s.at().getX() + 0.5, s.at().getY(), s.at().getZ() + 0.5, p.getYRot(), 0f);
            return "walked onto a hidden " + s.tier() + " at " + s.at().toShortString();
        }
        Ped best = null;
        for (Ped d : peds) if (d.group() != entranceGroup && (best == null || d.pos().distSqr(p.blockPosition()) < best.pos().distSqr(p.blockPosition()))) best = d;
        if (best == null) return "no reward standing; hidden left " + secrets.size();
        go(p, best.pos().relative(net.minecraft.core.Direction.SOUTH, 2));
        clicked = best;
        return "took " + best.tier() + " at " + best.pos().toShortString() + "; hidden left " + secrets.size() + ", rewards standing " + peds.size();
    }

    public void devPedestal(ServerPlayer p, int i) {
        if (i < peds.size()) {
            go(p, peds.get(i).pos().relative(net.minecraft.core.Direction.SOUTH, 2));
            clicked = peds.get(i);                                                               // as a right-click on it would
        }
    }

    /** Dev: moves the run on one step the way a player would: onto a pedestal, into the next room not yet visited, through the guardian gate; or ends a fight. */
    public void advance(ServerPlayer p) {
        if (floor == null) return;
        if (state != State.ROAM && peds.isEmpty()) {
            skip();
            return;
        }
        if (pending != null) {
            choose(p, pending.id(), 0);
            return;
        }
        for (Ped d : peds) {
            if (d.group() == entranceGroup) continue;
            go(p, d.pos());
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
        Theme set = theme;
        if (id.contains(":")) {                                                                     // "toxic:acid_sump": a room of any set, in one run
            String sid = id.substring(0, id.indexOf(':'));
            id = id.substring(id.indexOf(':') + 1);
            for (Theme t : DelveData.themes()) if (t.id().equals(sid)) set = t;
        }
        floor = Floor.single(level, set, id, o, rnd);
        if (floor == null) return false;
        Floor.Chamber c = floor.rooms.get(0);
        features(c, true);                                                                          // its finds and hazards, as a player would meet them
        for (Secret sc : new ArrayList<>(secrets)) find(sc.at(), sc.tier());
        secrets.clear();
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
        {                                                                                           // the last floor's pick, here: its headliner gate and room fit
            c.kind = RoomKind.BOSS;
            c.foe = null;
            assignFoe(c, new HashSet<>());
            GroidCinematics.LOG.info("[delve] dev boss: {} in {} (stage {})", c.foe, c.piece == null ? "?" : c.piece.id(), stage());
        }
        go(p, c.center);
        bossIn(p, c);
    }

    /** Dev ({@code -Pautoshot=delvepick}): opens a pick as the run would: 0 a vault's, 1 a guardian's, 2 a boon draft. */
    public void devPick(ServerPlayer p, int kind) {
        fragments = Math.max(fragments, 60);
        Floor.Chamber c = floor == null ? null : floor.rooms.get(0);
        if (kind == 2) draft(p, c, 1, () -> { });
        else gearPick(p, c, kind == 0 ? RunLoot.Source.VAULT : RunLoot.Source.GUARDIAN, () -> { });
    }

    /** Dev: a goal staged in the roomiest fight room. */
    public void devRelic(ServerPlayer p, String id) {
        Boon b = DelveData.boon(id);
        if (b != null) take(p, b);
    }

    /** Dev: two statuses on the nearest foe, to see them react. Answers the run's reactions so far. */
    public int devReact(ServerPlayer p) {
        Mob near = null;
        for (Mob m : level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(40), q -> q.isAlive() && q.getTags().contains(MemoryRealm.TAG)))
            if (near == null || m.distanceToSqr(p) < near.distanceToSqr(p)) near = m;
        if (near == null) return reactions;
        near.setSecondsOnFire(4);
        DelveEvents.inflict(this, p, "chill", near, 60);
        return reactions;
    }

    @Nullable private String devFoe;

    /** Dev (-Pautoshot=signatures): every boss move a signature while one is ready. */
    public static void devSignatures(boolean on) {
        BossKit.devSignatures = on;
    }

    /** Dev: as {@link #devRoom}, with this variant waiting there (a miniboss, guardian or optional boss). */
    public String devRoom(ServerPlayer p, RoomKind kind, String variant) {
        devFoe = variant;
        return devRoom(p, kind);
    }

    /** Dev: the player stands on the newest pedestal (the optional boss's shrine). */
    public void devShrine(ServerPlayer p) {
        if (peds.isEmpty()) return;
        BlockPos at = peds.get(peds.size() - 1).pos();                                              // the newest: the shrine
        p.teleportTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
    }

    /** Dev: the room's kind changed and walked into: a Nemesis, a forge, a reliquary. Answers what happened. */
    public String devRoom(ServerPlayer p, RoomKind kind) {
        if (floor == null) return "no floor";
        if (fighting != null) {
            skip();
            endEvents();
            floor.unlock(fighting);
            fighting = null;
            state = State.ROAM;
        }
        closePick(p);
        Floor.Chamber best = null;
        for (Floor.Chamber c : floor.rooms) if (c.idx > 1 && !c.visited && c.kind != RoomKind.PASSAGE && (best == null || c.low.size() > best.low.size())) best = c;
        Floor.Chamber arena = null;                                                                  // a room built as that kind of arena first: the roomiest may be too cramped for any foe
        for (Floor.Chamber c : floor.rooms)
            if (c.idx > 1 && !c.visited && c.piece != null && (c.piece.kinds().contains(kind) || kind == RoomKind.NEMESIS && c.piece.kinds().contains(RoomKind.MINIBOSS))
                    && (arena == null || c.piece.space().clear() > arena.piece.space().clear())) arena = c;
        if (arena != null && (kind == RoomKind.MINIBOSS || kind == RoomKind.NEMESIS || kind == RoomKind.SMITH)) best = arena;
        if (best == null) return "no room left";
        best.kind = kind;
        best.goal = kind == RoomKind.NEMESIS || kind == RoomKind.MINIBOSS ? Goal.BOSS : Goal.PURGE;
        best.foe = devFoe;
        if (best.foe == null) assignFoe(best, new HashSet<>());
        devFoe = null;
        best.visited = true;
        dropSigns(best);
        go(p, best.center);
        enter(p, best);
        return kind + " in " + (best.piece == null ? "?" : best.piece.id()) + ": " + devFightState();
    }

    /** Dev: every screen the entrance opens: 0 Unlocks, 1 the class pick, 2 the trade-off pick. */
    public void devEntrance(ServerPlayer p, int which) {
        if (which == 0) remembrance(p);
        else if (which == 1) prepareClass(p);
        else prepareOath(p);
    }

    /** Dev: owns everything, with points to spend, to see the screens full. */
    public void devOwnAll(ServerPlayer p) {
        mem.echoes = Math.max(mem.echoes, 260);
        for (Remembrance.Unlock u : Remembrance.unlocks()) if (u.id().startsWith("class_") || u.id().startsWith("oath_") || u.id().equals("old_coin")) mem.owned.add(u.id());
        mem.add("elites", 37);
        mem.found.add("keen_edge");
        mem.found.add("reaction:Shatter");
        Remembrance.changed(p.server);
    }

    /** Dev: an event's pick screen, as a room would open it. */
    public void devEvent(ServerPlayer p) {
        event(p, floor.rooms.get(0));
    }

    /** Dev: the build screen as the key would open it. */
    public void devBook(ServerPlayer p) {
        buildScreen(p);
    }

    /** Dev: how the verbs stand. */
    public String devVerbs() {
        return "power " + build.power + " reactions " + reactions + " facet " + facet;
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
