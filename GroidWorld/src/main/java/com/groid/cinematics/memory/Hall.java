package com.groid.cinematics.memory;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.groid.cinematics.GroidCinematics;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The Memory Hall (docs/delve/MEMORY_HALL.md): the memory bosses' hub. An orb that opens a memory boss brings the player here in their own gear; they walk the
 * hall, pick a boss at its shrine, and fight it one on one ({@link Duel}) in its arena. Win or lose they come back to the Memory Flame; at the Flame they leave.
 * No ladder, no currency (2026-11-14): every altar is open and takes one orb rung (its shimmer is that orb's colour). Lay a fitting orb on it, step
 * onto it, and the fight begins. A boss pays twice at most: its first win, then its first win Ascended (once beaten, every fight there is its Ascended
 * form, {@link Ascend}). The orb is spent only by a paying win; a loss costs only time. No text tells the player what to do.
 * The hall is one shared structure ({@code memory/hall}), placed once; the fights are on run plots.
 */
public final class Hall {
    /** The hall structure's corner in the memory dimension: clear of the run plots (they reach z 2304 + 384). */
    static final BlockPos ORIGIN = new BlockPos(-58, 40, 4600);
    private static final int FIGHT_LIMIT = 20 * 60 * 15, CONFIRM_TICKS = 100;
    static final String LABEL_TAG = "groid.hall";

    /** A boss's shrine: {@code at} is where the player stands to use it (its lodestone), structure-relative in the file. */
    /**
     * A boss's own arena (its mod's structure, placed piece by piece as its jigsaw joins them): {@code pieces} templates at offsets from the plot's corner,
     * {@code processors} its processor list, {@code player} where the player starts (x, z: the floor is found), {@code size} the box cleared after.
     * {@code bossInside}: the structure brings the boss itself (Slopstrocity's piece 2 holds him).
     */
    record Ground(List<ResourceLocation> templates, List<BlockPos> offsets, @Nullable ResourceLocation processors, int px, int pz, BlockPos size, boolean bossInside, int bx, int bz) {}

    /** {@code legend}: a Legendary Boss's id (added/legend): the fight is its Monument and trial (LegendArena), the legend stepping out of its statue. */
    /** {@code orb}: the orb tier its altar takes ({@link #need}); {@code world}: a world memory (the Devourer: open sky); {@code daylight}: fought by day (golden hour), unless its arena is a night one; {@code pale}: (\"mood\": \"pale\") a pale night of close white fog, cold light and its own amber (the Cruncher). */
    /**
     * A boss's own mod arena built whole (OwnArenas): {@code kind} "structure" (a jigsaw structure {@code id}; its centre the {@code marker} it carries or
     * {@code local} in its first piece), "tree" (the Tree of Light's crown), "overworld" (the Devourer's sixteen chunks of overworld, WorldArena) or
     * "minotaur" (Asterion's catacomb arena, delve/MinotaurBout). The player starts
     * {@code px, pz} from the centre, the boss {@code bx, bz}; {@code ownBoss}: the arena's own script brings the boss (the Cinder markers), so none is summoned.
     * {@code anchor}: an entity the structure carries that marks its fight (2026-11-14): the arena's centre is the floor under it, the player starts {@code pz}
     * in front of it; with {@code ownBoss} it is the boss (the Tree of Light's Nightlord), else it is removed and the boss summoned where it stood (Melkor's
     * Keep carries 1.0.4's Melkor; the Time Eraser, his rewrite, is fought there instead).
     * {@code terrain} (on a plain plot): "sand", a deep sand floor a burrower can swim in (the Sand Maw); "water", a deep pool in a stone shore (the Deep Mother).
     */
    record Own(String kind, @Nullable ResourceLocation id, @Nullable String marker, @Nullable BlockPos local, int px, int pz, int bx, int bz, boolean ownBoss, @Nullable ResourceLocation anchor, String style) {}

    public record Shrine(OrbTier orb, boolean world, boolean daylight, @Nullable ResourceLocation boss, String name, BlockPos at, String summon, @Nullable Ground ground, @Nullable String legend, @Nullable Own own, boolean pale, String terrain, @Nullable Vec3 head, @Nullable Vec3 label) {
        public boolean sealed() {
            return boss == null || !ForgeRegistries.ENTITY_TYPES.containsKey(boss);
        }
    }

    /**
     * A dungeon's altar in the bowl, or the Portal ({@code set} null: a random dungeon). {@code at} is the altar's block (the click), {@code door} where the portal opens
     * (feet), {@code yaw} its turn, {@code color} the altar's glow (the dungeon's accent).
     */
    public record Gate(@Nullable String set, String name, BlockPos at, Vec3 door, float yaw, int color, String block) {}

    private static final class Visit {
        final UUID player;
        @Nullable Gate gate;                 // the altar of a dungeon the player's orb lies on: its portal is open
        @Nullable UUID portal;
        int forming = -1;                    // ticks until the dungeon behind this altar is built (the portal opens once it stands); -1: not waiting
        final Map<Gate, Integer> shownId = new HashMap<>();      // the floating block or chain sent to this player over each pedestal
        final Map<Gate, Boolean> shownOpen = new HashMap<>();
        final Map<Gate, Entity> shownEnt = new HashMap<>();
        final Map<String, Integer> pick = new HashMap<>();   // the Descent chosen at each dungeon's altar (sneak-use); the highest by default
        @Nullable Shrine fighting, staked;   // staked: the altar the player's orb lies on, waiting for them to step onto it
        ItemStack stake = ItemStack.EMPTY;   // that orb: owed back until a paying win spends it
        @Nullable UUID stakeShown;           // the orb's display over the altar
        boolean ascended, pays;              // this fight: the Ascended form; a win pays (its first, or its first Ascended)
        @Nullable UUID loot;                 // a paying win's boss: its own drops go to the player
        long leaveAt = -1, start;
        int slot = -1, gone, idle;
        int reserved = -1;                   // the far plot held for the fight at the altar the orb lies on, its chunks forced loaded until the fight takes it
        boolean built, late;                // the arena and boss are built ahead of the portal; late: a legend's Monument or the Minotaur's bout, begun with the player in
        @Nullable Vec3 spawn;                // where the player is sent in
        float spawnYaw;
        long builtAt;
        boolean awaiting;                   // its summon brings it later (the Devourer's ritual): looked for each tick, up to 20 s
        BlockPos arena;
        @Nullable Ground ground;
        @Nullable net.minecraft.world.level.levelgen.structure.BoundingBox ownBox;   // an own mod arena built whole: cleared after
        boolean minotaur;
        boolean spoils;                      // won: the rewards lie in the arena's middle, Ashes as heaps, a portal home stands by them
        long spoilsAt;
        @Nullable UUID exit;
        final List<net.minecraft.world.entity.item.ItemEntity> prizes = new ArrayList<>();
        final Map<net.minecraft.world.entity.item.ItemEntity, Integer> heaps = new HashMap<>();
        boolean spent;                      // the fight began: its orb is spent, won or lost (commit)
        @Nullable com.groid.cinematics.added.legend.arena.LegendArena.Fight legend;   // a legend's Monument: its boss steps out a moment after the start
        UUID boss;

        Visit(UUID player) {
            this.player = player;
        }
    }

    private static final Map<UUID, Visit> VISITS = new HashMap<>();
    private static List<Shrine> shrines;
    private static List<Gate> gates;
    private static BlockPos flame;
    private static int clock;

    private Hall() {}

    // ---- the data ----

    private static void data() {
        if (shrines != null) return;
        shrines = new ArrayList<>();
        gates = new ArrayList<>();
        flame = ORIGIN;
        try (var in = Hall.class.getResourceAsStream("/data/groidcinematics/memory/hall.json")) {
            JsonObject o = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            flame = rel(o.getAsJsonArray("flame"));
            for (var e : o.getAsJsonArray("shrines")) {
                JsonObject s = e.getAsJsonObject();
                String boss = s.get("boss").getAsString();
                OrbTier orb = s.has("orb") ? OrbTier.valueOf(s.get("orb").getAsString().toUpperCase(java.util.Locale.ROOT)) : OrbTier.ARTIFACT;
                shrines.add(new Shrine(orb, s.has("world") && s.get("world").getAsBoolean(), !(s.has("night") && s.get("night").getAsBoolean()), boss.isEmpty() ? null : new ResourceLocation(boss), s.get("name").getAsString(), rel(s.getAsJsonArray("pos")),
                        s.has("summon") ? s.get("summon").getAsString() : "", s.has("arena") && s.getAsJsonObject("arena").has("pieces") ? ground(s.getAsJsonObject("arena")) : null,
                        s.has("arena") && s.getAsJsonObject("arena").has("legend") ? s.getAsJsonObject("arena").get("legend").getAsString() : null,
                        s.has("arena") && s.getAsJsonObject("arena").has("kind") ? own(s.getAsJsonObject("arena")) : null,
                        s.has("mood") && "pale".equals(s.get("mood").getAsString()), s.has("terrain") ? s.get("terrain").getAsString() : "",
                        s.has("head") ? vec(s.getAsJsonArray("head")) : null, s.has("label") ? vec(s.getAsJsonArray("label")) : null));
            }
            if (o.has("gates")) for (var e : o.getAsJsonArray("gates")) {
                JsonObject g = e.getAsJsonObject();
                var d = g.getAsJsonArray("door");
                gates.add(new Gate(g.has("set") ? g.get("set").getAsString() : null, g.get("name").getAsString(), rel(g.getAsJsonArray("pos")),
                        new Vec3(ORIGIN.getX() + d.get(0).getAsDouble(), ORIGIN.getY() + d.get(1).getAsDouble(), ORIGIN.getZ() + d.get(2).getAsDouble()),
                        g.get("yaw").getAsFloat(), g.has("color") ? g.get("color").getAsInt() : 0xFF6F00, g.has("block") ? g.get("block").getAsString() : ""));
            }
        } catch (Exception ex) {
            GroidCinematics.LOG.error("[hall] cannot read memory/hall.json", ex);
        }
    }

    private static Own own(JsonObject a) {
        var pl = a.has("player") ? a.getAsJsonArray("player") : null;
        var bo = a.has("boss") ? a.getAsJsonArray("boss") : null;
        var lo = a.has("local") ? a.getAsJsonArray("local") : null;
        return new Own(a.get("kind").getAsString(), a.has("id") ? new ResourceLocation(a.get("id").getAsString()) : null, a.has("marker") ? a.get("marker").getAsString() : null,
                lo == null ? null : new BlockPos(lo.get(0).getAsInt(), lo.get(1).getAsInt(), lo.get(2).getAsInt()), pl == null ? 0 : pl.get(0).getAsInt(), pl == null ? 12 : pl.get(1).getAsInt(),
                bo == null ? 0 : bo.get(0).getAsInt(), bo == null ? 0 : bo.get(1).getAsInt(), a.has("own_boss") && a.get("own_boss").getAsBoolean(),
                a.has("anchor") ? new ResourceLocation(a.get("anchor").getAsString()) : null, a.has("style") ? a.get("style").getAsString() : "grass");
    }

    private static Ground ground(JsonObject a) {
        List<ResourceLocation> t = new ArrayList<>();
        List<BlockPos> o = new ArrayList<>();
        for (var e : a.getAsJsonArray("pieces")) {
            var p = e.getAsJsonArray();
            t.add(new ResourceLocation(p.get(0).getAsString()));
            o.add(new BlockPos(p.get(1).getAsInt(), p.get(2).getAsInt(), p.get(3).getAsInt()));
        }
        var pl = a.getAsJsonArray("player");
        var bo = a.has("boss") ? a.getAsJsonArray("boss") : pl;
        var sz = a.getAsJsonArray("size");
        return new Ground(t, o, a.has("processors") ? new ResourceLocation(a.get("processors").getAsString()) : null, pl.get(0).getAsInt(), pl.get(1).getAsInt(),
                new BlockPos(sz.get(0).getAsInt(), sz.get(1).getAsInt(), sz.get(2).getAsInt()), a.has("boss_inside") && a.get("boss_inside").getAsBoolean(),
                bo.get(0).getAsInt(), bo.get(1).getAsInt());
    }

    private static Vec3 vec(com.google.gson.JsonArray a) {
        return new Vec3(ORIGIN.getX() + a.get(0).getAsDouble(), ORIGIN.getY() + a.get(1).getAsDouble(), ORIGIN.getZ() + a.get(2).getAsDouble());
    }

    /** Where a shrine's head floats: high over a stele's pillar, or the old height over the altar. */
    public static Vec3 headAt(Shrine s) {
        return s.head != null ? s.head : new Vec3(s.at.getX() + 0.5, s.at.getY() + HEAD_Y, s.at.getZ() + 0.5);
    }

    private static BlockPos rel(com.google.gson.JsonArray a) {
        return ORIGIN.offset(a.get(0).getAsInt(), a.get(1).getAsInt(), a.get(2).getAsInt());
    }

    public static List<Gate> gates() {
        data();
        return gates;
    }

    public static List<Shrine> shrines() {
        data();
        return shrines;
    }

    /** The Flame's position for the client (its particles): the hall's fixed origin plus hall.json's offset, read once. */
    public static BlockPos flameClient() {
        try {
            return flame();
        } catch (RuntimeException e) {
            return null;
        }
    }

    public static BlockPos flame() {
        data();
        return flame;
    }

    // ---- placing the hall ----

    /** The hall's version: a new one is placed over a cleared box (the old shrines would linger, as a structure never places air). */
    private static final int VERSION = 15;

    /** Places the hall once per world (and again when it changes), with a floating head over every shrine. */
    static void ensure(ServerLevel mem) {
        data();
        Placed st = mem.getDataStorage().computeIfAbsent(Placed::load, Placed::new, "groidcinematics_memory_hall");
        if (st.version >= VERSION) return;
        var template = mem.getStructureManager().get(GroidCinematics.id("memory/hall"));
        if (template.isEmpty()) {
            GroidCinematics.LOG.error("[hall] the structure memory/hall is missing");
            return;
        }
        AABB box = new AABB(ORIGIN, ORIGIN.offset(template.get().getSize())).inflate(2);
        for (Entity e : mem.getEntities((Entity) null, box.inflate(40), e -> e.getTags().contains(LABEL_TAG))) e.discard();
        if (st.version > 0) clearBox(mem, BlockPos.containing(box.minX, box.minY, box.minZ), BlockPos.containing(box.maxX, box.maxY, box.maxZ));
        template.get().placeInWorld(mem, ORIGIN, ORIGIN, new StructurePlaceSettings(), mem.random, 2);
        for (Shrine s : shrines) {
            head(mem, s);
        }
        HEADS.clear();
        st.version = VERSION;
        st.setDirty();
        GroidCinematics.LOG.info("[hall] the Memory Hall (v{}) is placed at {}", VERSION, ORIGIN);
    }

    /** Each shrine's floating head: its boss's trophy (the head cut from its own model), turning slowly over the stone; a sealed one, a chain. */
    private static void head(ServerLevel mem, Shrine s) {
        var row = s.boss == null ? null : com.groid.cinematics.trophy.Trophies.of(s.boss);
        ItemStack item = row != null ? row.stack(null) : new ItemStack(net.minecraft.world.item.Items.CHAIN);
        CompoundTag t = new CompoundTag();
        t.putString("id", "minecraft:item_display");
        t.put("item", item.save(new CompoundTag()));
        t.putString("item_display", "fixed");
        t.putString("billboard", "fixed");
        t.putFloat("view_range", 2.5f);
        t.putFloat("shadow_radius", 0.4f);
        t.putFloat("shadow_strength", 0.6f);
        t.put("transformation", transform(0, 0, s.sealed()));
        CompoundTag light = new CompoundTag();                                        // lit as if by day: a head reads in the dark hall
        light.putInt("sky", 15);
        light.putInt("block", 15);
        if (!s.sealed()) t.put("brightness", light);
        EntityType.create(t, mem).ifPresent(e -> {
            Vec3 h = headAt(s);
            e.setPos(h.x, h.y, h.z);
            e.addTag(LABEL_TAG);
            mem.addFreshEntity(e);
        });
    }

    /** A name over an altar, a stele or a dungeon's gate: plain white words on nothing, turned to whoever looks. */
    private static void label(ServerLevel mem, Vec3 at, String name, int rgb, float size) {
        CompoundTag t = new CompoundTag();
        t.putString("id", "minecraft:text_display");
        t.putString("text", "{\"text\":\"" + name.replace("\"", "") + "\",\"color\":\"#" + String.format(java.util.Locale.ROOT, "%06X", rgb) + "\",\"bold\":true}");
        t.putString("billboard", "center");
        t.putInt("background", 0);
        t.putBoolean("shadow", true);
        t.putFloat("view_range", 3f);
        t.putInt("line_width", 400);
        CompoundTag light = new CompoundTag();
        light.putInt("sky", 15);
        light.putInt("block", 15);
        t.put("brightness", light);
        net.minecraft.nbt.ListTag sc = new net.minecraft.nbt.ListTag(), tr = new net.minecraft.nbt.ListTag(), l = new net.minecraft.nbt.ListTag(), r = new net.minecraft.nbt.ListTag();
        for (int i = 0; i < 3; i++) sc.add(net.minecraft.nbt.FloatTag.valueOf(size));
        for (int i = 0; i < 3; i++) tr.add(net.minecraft.nbt.FloatTag.valueOf(0));
        for (float f : new float[]{0, 0, 0, 1}) {
            l.add(net.minecraft.nbt.FloatTag.valueOf(f));
            r.add(net.minecraft.nbt.FloatTag.valueOf(f));
        }
        CompoundTag tf = new CompoundTag();
        tf.put("translation", tr);
        tf.put("scale", sc);
        tf.put("left_rotation", l);
        tf.put("right_rotation", r);
        t.put("transformation", tf);
        EntityType.create(t, mem).ifPresent(e -> {
            e.setPos(at.x, at.y, at.z);
            e.addTag(LABEL_TAG);
            mem.addFreshEntity(e);
        });
    }

    private static final double HEAD_Y = 1.75;
    private static final Map<BlockPos, UUID> HEADS = new HashMap<>();

    /** A head's pose: turned {@code turn} radians, lifted {@code bob} blocks; a trophy at 1.6 blocks wide, a sealed shrine's chain smaller. */
    private static CompoundTag transform(float turn, float bob, boolean sealed) {
        return transform(turn, bob, sealed, sealed ? 1.0f : 2.8f);
    }

    private static CompoundTag transform(float turn, float bob, boolean sealed, float k) {
        CompoundTag t = new CompoundTag();
        net.minecraft.nbt.ListTag tr = new net.minecraft.nbt.ListTag(), sc = new net.minecraft.nbt.ListTag(), l = new net.minecraft.nbt.ListTag(), r = new net.minecraft.nbt.ListTag();
        tr.add(net.minecraft.nbt.FloatTag.valueOf(0));
        tr.add(net.minecraft.nbt.FloatTag.valueOf(bob));
        tr.add(net.minecraft.nbt.FloatTag.valueOf(0));
        for (int i = 0; i < 3; i++) sc.add(net.minecraft.nbt.FloatTag.valueOf(k));
        float h = turn / 2;                                                          // a quaternion about y
        for (float f : new float[]{0, (float) Math.sin(h), 0, (float) Math.cos(h)}) l.add(net.minecraft.nbt.FloatTag.valueOf(f));
        for (float f : new float[]{0, 0, 0, 1}) r.add(net.minecraft.nbt.FloatTag.valueOf(f));
        t.put("translation", tr);
        t.put("scale", sc);
        t.put("left_rotation", l);
        t.put("right_rotation", r);
        return t;
    }

    /** Turns every head a quarter more and bobs it, eased over the next second by the client (the display's interpolation). */
    private static void spin(ServerLevel mem, long now) {
        float turn = (float) ((now / 20 % 16) * Math.PI / 8);
        float bob = (float) (0.22 * Math.sin(now / 20.0 * 0.9));
        int turned = 0;
        for (Shrine s : shrines()) {
            UUID id = HEADS.get(s.at);
            Entity e = id == null ? null : mem.getEntity(id);
            if (e == null) {
                var found = mem.getEntities((Entity) null, new AABB(BlockPos.containing(headAt(s))).inflate(0.5, 3, 0.5), x -> x.getTags().contains(LABEL_TAG) && x instanceof net.minecraft.world.entity.Display.ItemDisplay);
                if (found.isEmpty()) continue;
                e = found.get(0);
                HEADS.put(s.at, e.getUUID());
            }
            float face = turn;
            for (Visit v : VISITS.values()) {                                        // an orb on its altar: the head turns to the one who laid it
                ServerPlayer p = v.staked == s && v.fighting == null ? mem.getServer().getPlayerList().getPlayer(v.player) : null;
                if (p != null) face = (float) Math.atan2(p.getX() - (s.at.getX() + 0.5), p.getZ() - (s.at.getZ() + 0.5));
            }
            boolean laid = false;                                                    // an orb lies on this altar: its head shrinks away (its portal stands there instead)
            for (Visit v : VISITS.values()) if (v.staked == s) laid = true;
            CompoundTag t = e.saveWithoutId(new CompoundTag());
            t.put("transformation", laid ? transform(face, bob, false, 0f) : transform(face, bob, s.sealed()));
            if (t.contains("brightness")) t.put("brightness", light(dark()));       // lit as by day, unless a portal is open: then the hall is dark
            t.putInt("interpolation_duration", 20);
            t.putInt("start_interpolation", 0);
            e.load(t);
            turned++;
        }
        if (now % 600 < 20) GroidCinematics.LOG.info("[hall] spin: {} heads turned", turned);
    }

    /**
     * Discards what the hall's markers left that no shrine owns now (earlier builds' heads and name plates, in chunks that were not loaded when the hall was
     * replaced): every text display, and an item display that is neither over a current head spot nor an orb lying on an altar.
     */
    private static void sweep(ServerLevel mem) {
        AABB box = new AABB(ORIGIN, ORIGIN.offset(117, 96, 155)).inflate(50);
        java.util.Set<UUID> keep = new java.util.HashSet<>();
        for (Visit v : VISITS.values()) if (v.stakeShown != null) keep.add(v.stakeShown);
        for (Entity e : mem.getEntities((Entity) null, box, x -> x.getTags().contains(LABEL_TAG) || x instanceof net.minecraft.world.entity.Display.ItemDisplay)) {   // untagged item displays too: earlier builds left heads without the tag
            if (keep.contains(e.getUUID())) continue;                         // the orb lying on an altar (a display or the OrbDisplay)
            if (e instanceof OrbDisplay od && od.endingAt() >= 0) continue;   // an orb lifting and flaring out: it discards itself, do not cut the animation
            boolean owned = false;
            if (e instanceof net.minecraft.world.entity.Display.ItemDisplay && !keep.contains(e.getUUID())) {
                for (Shrine s : shrines()) {
                    Vec3 h = headAt(s);
                    if (Math.abs(e.getX() - h.x) < 0.6 && Math.abs(e.getZ() - h.z) < 0.6 && Math.abs(e.getY() - h.y) < 1.5) {
                        UUID mine = HEADS.get(s.at);
                        if (mine == null) HEADS.put(s.at, e.getUUID());                  // the first one found is the shrine's head ...
                        owned = mine == null || mine.equals(e.getUUID());               // ... every other one over the same spot is a leftover of an earlier session
                    }
                }
                if (!owned) e.discard();
            } else if (!(e instanceof net.minecraft.world.entity.Display.ItemDisplay)) e.discard();
        }
    }

    private static void clearBox(ServerLevel mem, BlockPos a, BlockPos b) {
        BlockState air = Blocks.AIR.defaultBlockState();
        for (BlockPos q : BlockPos.betweenClosed(a, b)) if (!mem.getBlockState(q).isAir()) mem.setBlock(q, air, 2 | 16);
    }

    // ---- coming and going ----

    public static boolean in(ServerPlayer p) {
        return VISITS.containsKey(p.getUUID());
    }

    /** True while {@code p} is fighting a memory boss from the hall. */
    public static boolean fighting(ServerPlayer p) {
        Visit v = VISITS.get(p.getUUID());
        return v != null && v.fighting != null;
    }

    /** Brings {@code p} into the hall with the orb they used ({@code orb}: its tag, for a refund). False (nothing taken) if it cannot. */
    static boolean enter(ServerPlayer p, OrbTier tier, boolean unquiet, @Nullable CompoundTag orb) {
        ServerLevel mem = p.server.getLevel(MemoryRealm.DIM);
        if (mem == null) return false;
        ensure(mem);
        if (!Journal.save(p, tier, unquiet, orb, true)) return false;
        VISITS.put(p.getUUID(), new Visit(p.getUUID()));
        Journal.settle(p);                                                          // the orb is kept (MemoryOrb does not spend it here): nothing owed until one lies on an altar
        toFlame(p, mem);
        title(p, Component.literal("The Memory Hall").withStyle(ChatFormatting.GOLD), Component.literal("Lay an orb on an altar").withStyle(ChatFormatting.GRAY));
        mem.playSound(null, p.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.8f, 0.7f);
        return true;
    }

    /** Puts {@code p} on solid ground beside the Flame (the bowl's bottom is uneven: the first spot round it, 2 to 4 blocks out, with room to stand), facing it. */
    private static void toFlame(ServerPlayer p, ServerLevel mem) {
        BlockPos f = flame(), at = null;
        search:
        for (int r = 2; r <= 4; r++)
            for (int[] d : new int[][]{{0, r}, {r, 0}, {0, -r}, {-r, 0}, {r, r}, {-r, r}, {r, -r}, {-r, -r}})
                for (int dy = 1; dy >= -2; dy--) {
                    BlockPos q = f.offset(d[0], dy, d[1]);
                    if (mem.getBlockState(q.below()).isSolid() && mem.getBlockState(q).isAir() && mem.getBlockState(q.above()).isAir()) {
                        at = q;
                        break search;
                    }
                }
        if (at == null) at = f.offset(0, 0, 3);
        float yaw = (float) Math.toDegrees(Math.atan2(-(f.getX() - at.getX()), f.getZ() - at.getZ()));
        p.teleportTo(mem, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, yaw, 10f);
        p.fallDistance = 0;
    }

    /** Leaves the hall: where they stood, an orb still on an altar back in the bag. */
    static void leave(ServerPlayer p) {
        Visit v = VISITS.remove(p.getUUID());
        if (v == null) return;
        if (v.fighting != null) endFight(p, v);
        unstake(p, v);
        Duel.end(p);
        CompoundTag j = Journal.restore(p);
        if (j == null) return;
        ServerLevel to = p.server.getLevel(Journal.dim(j));
        if (to == null) to = p.server.overworld();
        p.teleportTo(to, j.getDouble("x"), j.getDouble("y"), j.getDouble("z"), j.getFloat("yRot"), j.getFloat("xRot"));
    }

    static void loggedOut(ServerPlayer p) {
        Visit v = VISITS.remove(p.getUUID());
        if (v != null && v.fighting != null) endFight(p, v);
        if (v != null) {
            closePortal(p.server.getLevel(MemoryRealm.DIM), v);
            MemoryRealm.discardPrepared(p.getUUID());
            hideStake(p.server.getLevel(MemoryRealm.DIM), v);
            v.stake = ItemStack.EMPTY;                                      // still owed in the journal: the next login gives it back
        }
        Duel.end(p);
        // the journal stays: at the next login MemoryRealm.loggedIn takes them back where they stood (with an orb that lay on an altar)
    }

    // ---- the shrines and the Flame ----

    /** A right-click on a block in the hall: an altar or the Flame. True when it was one. */
    public static boolean use(ServerPlayer p, BlockPos pos) {
        Visit v = VISITS.get(p.getUUID());
        if (v == null || v.fighting != null) return false;
        long now = p.server.overworld().getGameTime();
        ServerLevel mem = p.serverLevel();
        if (pos.equals(flame())) {                                            // rest; the Flame flares, and a second touch while it burns high takes you out
            if (v.leaveAt > 0 && now - v.leaveAt < CONFIRM_TICKS) {
                mem.playSound(null, pos, SoundEvents.RESPAWN_ANCHOR_DEPLETE.get(), SoundSource.PLAYERS, 0.8f, 1f);
                leave(p);
                return true;
            }
            v.leaveAt = now;
            p.heal(p.getMaxHealth());
            mem.sendParticles(ParticleTypes.FLAME, pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5, 40, 0.25, 0.9, 0.25, 0.02);   // the bonfire flares
            mem.playSound(null, pos, SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.PLAYERS, 0.8f, 1f);
            return true;
        }
        for (Shrine s : shrines()) {
            if (!s.at.equals(pos)) continue;
            lay(p, v, s);
            return true;
        }
        for (Gate g : gates()) {
            if (!g.at.equals(pos)) continue;
            layGate(p, v, g);
            return true;
        }
        return false;
    }

    // ---- the dungeons' altars and the Portal ----

    private static boolean open(ServerPlayer p, Gate g) {
        return g.set == null || com.groid.cinematics.memory.delve.Descents.attuned(com.groid.cinematics.memory.delve.Remembrance.of(p.server, p.getUUID()), g.set);
    }

    /** Why a dungeon's altar is shut to this player: its floor 3 boss is not beaten (the Portal is how they find it), or the dungeon before it is not. */
    private static Component sealed(ServerPlayer p, Gate g) {
        var tree = com.groid.cinematics.memory.delve.Descents.tree();
        var rec = com.groid.cinematics.memory.delve.Remembrance.of(p.server, p.getUUID());
        boolean reached = com.groid.cinematics.memory.delve.Descents.open(tree, rec, g.set);
        return Component.literal("Sealed. " + (reached ? "Beat its floor 3 boss." : "Beat the dungeon before it.")).withStyle(ChatFormatting.GRAY);
    }

    /** An orb laid on an altar of a dungeon: its portal opens before it, and stepping into the portal begins the run. Sneak-use picks the Descent. */
    private static void layGate(ServerPlayer p, Visit v, Gate g) {
        ServerLevel mem = p.serverLevel();
        ItemStack hand = p.getMainHandItem();
        if (!open(p, g)) {
            hint(p, sealed(p, g));
            smoke(mem, g.at);
            return;
        }
        if (g.set != null && p.isShiftKeyDown() && v.gate == g && portalEnabled) {       // its dungeon is being built for this Descent already
            hint(p, Component.literal("Take the orb back first.").withStyle(ChatFormatting.GRAY));
            return;
        }
        if (g.set != null && p.isShiftKeyDown()) {
            var tree = com.groid.cinematics.memory.delve.Descents.tree();
            int hi = Math.max(1, com.groid.cinematics.memory.delve.Descents.highest(tree, com.groid.cinematics.memory.delve.Remembrance.of(p.server, p.getUUID()), g.set));
            int cur = Math.min(hi, v.pick.getOrDefault(g.set, hi)), next = cur >= hi ? 1 : cur + 1;
            v.pick.put(g.set, next);
            hint(p, Component.literal(g.name + ": Descent " + next + (hi > 1 ? " of " + hi : "")).withStyle(ChatFormatting.GOLD));
            return;
        }
        if (!(hand.getItem() instanceof MemoryOrb o)) {
            hint(p, Component.literal("Hold an orb.").withStyle(ChatFormatting.YELLOW));
            smoke(mem, g.at);
            return;
        }
        if (v.gate == g) {                                                 // the orb is taken back: the portal closes
            unstake(p, v);
            mem.playSound(null, g.at, SoundEvents.END_PORTAL_FRAME_FILL, SoundSource.BLOCKS, 0.6f, 0.5f);
            return;
        }
        if (portalEnabled && busyElsewhere(p)) {                           // one delver at the portal at a time (the hall is shared)
            hint(p, Component.literal("The portal is in use.").withStyle(ChatFormatting.GRAY));
            smoke(mem, g.at);
            return;
        }
        unstake(p, v);
        ItemStack one = hand.copyWithCount(1);
        if (!p.getAbilities().instabuild) hand.shrink(1);
        v.gate = g;
        show(p, v, g.at, one);
        gateShows(p, v);
        if (!portalEnabled) {                                              // the dungeon beyond is not built yet: the orb lies on the pedestal, nothing opens
            hint(p, Component.literal("Not open yet. Click to take the orb back.").withStyle(ChatFormatting.GRAY));
            return;
        }
        v.forming = 12;                                                    // the orb shows first; the dungeon is built next, and the portal opens only once it stands
        hint(p, Component.literal("The way is forming...").withStyle(ChatFormatting.GRAY));
    }

    /**
     * Builds the dungeon behind {@code v}'s altar (a moment's work, the server pauses for it), and only then opens the portal. The dungeon is chosen here: this altar's
     * set at the Descent picked, or the Portal's own pick. If it cannot be built the orb goes back to the bag.
     */
    private static void openGate(ServerPlayer p, Visit v) {
        v.forming = -1;
        ServerLevel mem = p.serverLevel();
        Gate g = v.gate;
        if (g == null || v.stake.isEmpty() || !(v.stake.getItem() instanceof MemoryOrb o)) return;
        if (g.set != null) {
            var tree = com.groid.cinematics.memory.delve.Descents.tree();
            int hi = Math.max(1, com.groid.cinematics.memory.delve.Descents.highest(tree, com.groid.cinematics.memory.delve.Remembrance.of(p.server, p.getUUID()), g.set));
            MemoryRealm.nextDungeon(p.getUUID(), g.set, Math.min(hi, v.pick.getOrDefault(g.set, hi)));
        }
        if (!MemoryRealm.prepareFromHall(p, o.tier, o.unquiet, com.groid.cinematics.memory.delve.Pact.of(v.stake), v.stake)) {
            MemoryRealm.clearNext(p.getUUID());
            hint(p, Component.literal("It would not form. Orb kept.").withStyle(ChatFormatting.RED));
            unstake(p, v);
            return;
        }
        MemoryPortal door = new MemoryPortal(MemoryEntities.PORTAL.get(), mem);
        door.setPos(g.door.x, groundY(mem, g.door), g.door.z);           // on the floor the player walks on, whatever height the data says
        door.setYRot(g.yaw);
        door.setColor(o.tier.color);
        mem.addFreshEntity(door);
        v.portal = door.getUUID();
        PORTALS.add(door.getUUID());
        mem.playSound(null, BlockPos.containing(g.door), net.minecraft.sounds.SoundEvent.createVariableRangeEvent(GroidCinematics.id("memory_portal")), SoundSource.BLOCKS, 5f, 1f);   // 5: heard across the whole hall
        hint(p, Component.literal("Open. Click again for the orb.").withStyle(ChatFormatting.GRAY));
    }

    /** The Delve's portals: an orb laid on a dungeon altar builds its dungeon and opens the portal (on since 0.361.0; {@code /groid memory hall portal false} shuts them, the orb then only lies there). */
    private static boolean portalEnabled = true;
    /** The portals standing now (client dims the hall while any is open; the heads and the gates' blocks dim with it). */
    private static final java.util.Set<UUID> PORTALS = new java.util.HashSet<>();

    public static boolean portalEnabled() {
        return portalEnabled;
    }

    public static void portalEnabled(boolean on) {
        portalEnabled = on;
    }

    private static boolean dark() {
        return !PORTALS.isEmpty();
    }

    /** Another player has a portal open or an orb on a dungeon altar. */
    private static boolean busyElsewhere(ServerPlayer p) {
        for (Visit o : VISITS.values()) if (o.gate != null && !o.player.equals(p.getUUID())) return true;
        return false;
    }

    private static CompoundTag light(boolean dark) {
        CompoundTag light = new CompoundTag();
        light.putInt("sky", dark ? 0 : 15);
        light.putInt("block", dark ? 1 : 15);
        return light;
    }

    /**
     * What floats over each dungeon's pedestal, for this player alone (entities sent to them, never added to the world): the dungeon's own block once they have
     * beaten its floor 3 boss, a chain until then. Resent only when it changes.
     */
    private static void turnGate(ServerPlayer p, Entity e) {
        long now = p.server.overworld().getGameTime();
        CompoundTag t = e.saveWithoutId(new CompoundTag());
        t.put("transformation", transform((float) ((now / 20 % 16) * Math.PI / 8), (float) (0.1 * Math.sin(now / 20.0 * 0.9)), false, 1.1f));
        t.put("brightness", light(dark()));
        t.putInt("interpolation_duration", 20);
        t.putInt("start_interpolation", 0);
        e.load(t);
        var dirty = e.getEntityData().packDirty();
        if (dirty != null) p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket(e.getId(), dirty));
    }

    private static void gateShows(ServerPlayer p, Visit v) {
        for (Gate g : gates()) {
            if (g.set == null) continue;
            if (v.gate == g) {                                                  // the orb lies on this altar: the block over it goes, only the orb floats there
                Integer gone = v.shownId.remove(g);
                if (gone != null) p.connection.send(new net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket(gone));
                v.shownEnt.remove(g);
                v.shownOpen.remove(g);
                continue;
            }
            boolean open = open(p, g);
            Boolean was = v.shownOpen.get(g);
            if (was != null && was == open) {
                Entity cur = v.shownEnt.get(g);
                if (open && cur != null) turnGate(p, cur);                       // the block turns and bobs like the heads
                continue;
            }
            Integer old = v.shownId.remove(g);
            if (old != null) p.connection.send(new net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket(old));
            net.minecraft.world.item.Item item = open ? ForgeRegistries.ITEMS.getValue(new ResourceLocation("minecraft", g.block)) : net.minecraft.world.item.Items.CHAIN;
            if (item == null || item == net.minecraft.world.item.Items.AIR) item = net.minecraft.world.item.Items.CHAIN;
            CompoundTag t = new CompoundTag();
            t.putString("id", "minecraft:item_display");
            t.put("item", new ItemStack(item).save(new CompoundTag()));
            t.putString("item_display", "fixed");
            t.putString("billboard", "fixed");
            t.putFloat("view_range", 2.5f);
            t.put("transformation", transform(open ? 0.6f : 0f, 0f, !open ? false : false, open ? 1.1f : 1.6f));
            CompoundTag light = new CompoundTag();
            light.putInt("sky", 15);
            light.putInt("block", 15);
            t.put("brightness", light);
            Entity e = EntityType.create(t, p.serverLevel()).orElse(null);
            if (e == null) continue;
            e.setPos(g.at.getX() + 0.5, g.at.getY() + 1.6, g.at.getZ() + 0.5);
            p.connection.send(new net.minecraft.network.protocol.game.ClientboundAddEntityPacket(e));
            p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket(e.getId(), e.getEntityData().getNonDefaultValues()));
            v.shownId.put(g, e.getId());
            v.shownEnt.put(g, e);
            v.shownOpen.put(g, open);
        }
    }

    /** The first standing floor at or below {@code at}: its feet height (the data's own when none is found within 6 blocks). */
    private static double groundY(ServerLevel mem, Vec3 at) {
        BlockPos b = BlockPos.containing(at);
        for (int i = 0; i <= 6; i++) {
            BlockPos q = b.below(i);
            if (mem.getBlockState(q.below()).isSolid() && !mem.getBlockState(q).isSolid()) return q.getY();
        }
        return at.y;
    }

    private static void smoke(ServerLevel mem, BlockPos at) {
        mem.sendParticles(ParticleTypes.SMOKE, at.getX() + 0.5, at.getY() + 1.1, at.getZ() + 0.5, 8, 0.2, 0.1, 0.2, 0.01);
        mem.playSound(null, at, SoundEvents.STONE_BUTTON_CLICK_OFF, SoundSource.BLOCKS, 0.7f, 0.6f);
    }

    @Nullable
    private static MemoryPortal portalOf(ServerLevel mem, Visit v) {
        return v.portal != null && mem.getEntity(v.portal) instanceof MemoryPortal pt ? pt : null;
    }

    private static void closePortal(@Nullable ServerLevel mem, Visit v) {
        MemoryPortal pt = mem == null ? null : portalOf(mem, v);
        if (pt != null) pt.close();
        if (v.portal != null) PORTALS.remove(v.portal);
        v.portal = null;
    }

    /** The player stepped into the portal: the orb goes with them into a delve (the dungeon of this altar at its chosen Descent, or the Portal's pick). */
    private static void descend(ServerPlayer p, Visit v) {
        Gate g = v.gate;
        if (!portalEnabled || g == null || v.stake.isEmpty() || !(v.stake.getItem() instanceof MemoryOrb o)) return;
        ServerLevel mem = p.serverLevel();
        ItemStack orb = v.stake;
        hideStake(mem, v);                                                           // the orb lifts and flares out, and the portal closes behind it: both leave with the delver
        closePortal(mem, v);
        mem.playSound(null, BlockPos.containing(g.door), SoundEvents.END_PORTAL_SPAWN, SoundSource.BLOCKS, 2.5f, 1.4f);
        if (MemoryRealm.enterFromHall(p, o.tier, o.unquiet, com.groid.cinematics.memory.delve.Pact.of(orb), orb)) {
            VISITS.remove(p.getUUID());
            return;
        }
        MemoryRealm.clearNext(p.getUUID());
        MemoryRealm.discardPrepared(p.getUUID());
        if (p.level().dimension().equals(MemoryRealm.DIM)) {                         // it could not start and the player is still here: the orb comes back
            hint(p, Component.literal("It would not open. Orb kept.").withStyle(ChatFormatting.RED));
            unstake(p, v);
        } else VISITS.remove(p.getUUID());                                            // the failed run sent them home with the orb: the visit is over
    }

    /** An orb laid on an altar: the one in hand, if the altar takes it. The boss's head turns to the player; stepping onto the altar begins the fight. */
    private static void lay(ServerPlayer p, Visit v, Shrine s) {
        ServerLevel mem = p.serverLevel();
        ItemStack hand = p.getMainHandItem();
        if (s.sealed() || !(hand.getItem() instanceof MemoryOrb o) || o.tier.ordinal() < need(s).ordinal()) {   // it will not take it: smoke, a dull click, and what it wants
            hint(p, s.sealed() ? Component.literal("This altar is sealed.").withStyle(ChatFormatting.GRAY) : wants(s, hand));
            mem.sendParticles(ParticleTypes.SMOKE, s.at.getX() + 0.5, s.at.getY() + 1.1, s.at.getZ() + 0.5, 8, 0.2, 0.1, 0.2, 0.01);
            mem.playSound(null, s.at, SoundEvents.STONE_BUTTON_CLICK_OFF, SoundSource.BLOCKS, 0.7f, 0.6f);
            return;
        }
        if (v.staked == s) {
            hint(p, Component.literal("Wait for its way to open, then step through.").withStyle(ChatFormatting.GOLD));
            return;
        }
        unstake(p, v);                                                         // an orb on another altar comes back first
        ItemStack one = hand.copyWithCount(1);
        if (!p.getAbilities().instabuild) hand.shrink(1);
        stake(p, v, s, one);
        hint(p, Component.literal("The orb lies on the altar. Its way to " + s.name + " opens in a moment.").withStyle(ChatFormatting.GOLD));
    }

    /** Its arena's pieces are on disk and registered, and the boss exists in the pack: the way to {@code s} can open. */
    private static boolean structureReady(ServerLevel mem, Shrine s) {
        if (s.sealed()) return false;
        if (s.ground != null) for (ResourceLocation t : s.ground.templates()) if (mem.getStructureManager().get(t).isEmpty()) return false;
        if (s.own != null && s.own.id() != null && (s.own.kind().equals("structure") || s.own.kind().isEmpty())
                && mem.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE).get(s.own.id()) == null) return false;
        return true;
    }

    /** The altar's portal: a smaller gateway standing on the altar, turned to the one who laid the orb, in the orb's colour. Stepping into it begins the fight. */
    private static void openBossPortal(ServerPlayer p, Visit v) {
        ServerLevel mem = p.serverLevel();
        Shrine s = v.staked;
        if (s == null || v.stake.isEmpty() || !(v.stake.getItem() instanceof MemoryOrb o)) return;
        double dx = p.getX() - (s.at.getX() + 0.5), dz = p.getZ() - (s.at.getZ() + 0.5);
        float yaw = Math.round((float) Math.toDegrees(Math.atan2(-dx, dz)) / 90F) * 90F;     // square to the nearest side the player stands on
        MemoryPortal door = new MemoryPortal(MemoryEntities.PORTAL.get(), mem);
        door.setPos(s.at.getX() + 0.5, s.at.getY() + 1.0, s.at.getZ() + 0.5);
        door.setYRot(yaw);
        door.setScale(0.6F);
        door.setColor(o.tier.color);
        mem.addFreshEntity(door);
        v.portal = door.getUUID();
        PORTALS.add(door.getUUID());
        mem.playSound(null, s.at, net.minecraft.sounds.SoundEvent.createVariableRangeEvent(GroidCinematics.id("memory_portal")), SoundSource.BLOCKS, 5f, 1f);
        hint(p, Component.literal("The way to " + s.name + " is open. Step through, or take the orb back.").withStyle(ChatFormatting.GOLD));
    }

    private static void hint(ServerPlayer p, Component c) {
        p.displayClientMessage(c, true);
    }

    /** What the altar asks of a player: the orb it takes, or to hold one. */
    private static Component wants(Shrine s, ItemStack hand) {
        String tier = need(s).id;
        if (!(hand.getItem() instanceof MemoryOrb)) return Component.literal("Hold a " + tier + " orb.").withStyle(ChatFormatting.YELLOW);
        return Component.literal("Needs a " + tier + " orb.").withStyle(ChatFormatting.RED);
    }

    private static void stake(ServerPlayer p, Visit v, Shrine s, ItemStack orb) {
        v.staked = s;
        show(p, v, s.at, orb);
        reserve(p.serverLevel(), v);
        spin(p.serverLevel(), p.server.overworld().getGameTime());              // the head fades out at once
    }

    /** Chunks forced either side of a far plot's centre: the biggest arenas (Lothric 144 long, a world memory's rim) fit inside. */
    private static final int FORCE = 8;

    /** A far plot held for this fight and its chunks loaded ahead, so the arena is placed into ready ground and the player is never sent into unbuilt chunks. */
    private static void reserve(ServerLevel mem, Visit v) {
        if (v.reserved >= 0) return;
        int slot = Plots.takeFar();
        if (slot < 0) return;
        v.reserved = slot;
        BlockPos o = Plots.origin(slot);
        for (int dx = -FORCE; dx <= FORCE; dx++)
            for (int dz = -FORCE; dz <= FORCE; dz++) mem.setChunkForced((o.getX() >> 4) + dx, (o.getZ() >> 4) + dz, true);
    }

    /** Whether the reserved plot's chunks are all loaded: the altar waits for it (the way is forming). */
    private static boolean ready(ServerLevel mem, Visit v) {
        if (v.reserved < 0) return false;
        BlockPos o = Plots.origin(v.reserved);
        for (int dx = -FORCE; dx <= FORCE; dx++)
            for (int dz = -FORCE; dz <= FORCE; dz++) if (mem.getChunkSource().getChunkNow((o.getX() >> 4) + dx, (o.getZ() >> 4) + dz) == null) return false;
        return true;
    }

    private static void unforce(ServerLevel mem, int slot) {
        BlockPos o = Plots.origin(slot);
        for (int dx = -FORCE; dx <= FORCE; dx++)
            for (int dz = -FORCE; dz <= FORCE; dz++) mem.setChunkForced((o.getX() >> 4) + dx, (o.getZ() >> 4) + dz, false);
    }

    /** The reservation given up (the orb came back): its plot free, its chunks no longer forced. */
    private static void release(ServerLevel mem, Visit v) {
        if (v.reserved < 0) return;
        unforce(mem, v.reserved);
        Plots.free(v.reserved);
        v.reserved = -1;
    }

    /** The orb lies on the altar block {@code at}: owed back in the journal, shown above it. */
    private static void show(ServerPlayer p, Visit v, BlockPos at, ItemStack orb) {
        ServerLevel mem = p.serverLevel();
        MemoryOrb o = (MemoryOrb) orb.getItem();
        v.stake = orb;
        Journal.stake(p, o.tier, o.unquiet, orb.getTag());
        OrbDisplay d = new OrbDisplay(MemoryEntities.ORB.get(), mem);        // a client-drawn relic: it rises, spins, bobs and wears its tier's light
        d.setItem(orb);
        d.setColor(o.tier.color);
        d.setPos(at.getX() + 0.5, at.getY() + 1.05, at.getZ() + 0.5);
        d.addTag(LABEL_TAG);
        mem.addFreshEntity(d);
        v.stakeShown = d.getUUID();
        mem.playSound(null, at, SoundEvents.END_PORTAL_FRAME_FILL, SoundSource.BLOCKS, 1f, 0.8f);
        mem.playSound(null, at, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 1.2f, 0.7f);
    }

    /** The orb on an altar back in the bag (walked away, lost, left): nothing owed. */
    private static void unstake(ServerPlayer p, Visit v) {
        if (!v.stake.isEmpty()) giveOrb(p, v.stake);
        spend(p, v);
    }

    /** The fight has begun: the orb on the altar is spent, won or lost, whatever happens next (a logout or a crash gives nothing back). */
    private static void commit(ServerPlayer p, Visit v) {
        if (v.stake.isEmpty()) return;
        v.spent = true;
        Journal.settle(p);
    }

    /** The orb is gone from the altar (into the bag, or spent by a fight): its display off, the journal settled. */
    private static void spend(ServerPlayer p, Visit v) {
        v.spent = false;
        if (v.built) clear(p.serverLevel(), v, v.staked != null && v.staked.world);   // an arena built ahead for a portal nobody went through: taken down
        v.built = false;
        v.late = false;
        release(p.serverLevel(), v);
        boolean had = !v.stake.isEmpty();
        v.stake = ItemStack.EMPTY;
        v.staked = null;
        v.gate = null;
        v.forming = -1;
        closePortal(p.serverLevel(), v);
        hideStake(p.serverLevel(), v);
        MemoryRealm.discardPrepared(p.getUUID());                              // a dungeon built for an orb that was not used is taken down
        if (had) Journal.settle(p);
        gateShows(p, v);                                                       // the altar's block floats over it again
    }

    private static void hideStake(@Nullable ServerLevel mem, Visit v) {
        if (mem != null && v.stakeShown != null) {
            Entity e = mem.getEntity(v.stakeShown);
            if (e instanceof OrbDisplay d) d.vanish();                       // it lifts and flares out
            else if (e != null) e.discard();
        }
        v.stakeShown = null;
    }

    /** True when {@code p} stands on {@code s}'s altar. */
    private static boolean onAltar(ServerPlayer p, Shrine s) {
        double dx = p.getX() - (s.at.getX() + 0.5), dz = p.getZ() - (s.at.getZ() + 0.5);
        return dx * dx + dz * dz <= 0.8 && p.getY() >= s.at.getY() + 0.9 && p.getY() <= s.at.getY() + 2;
    }

    /** The record key of {@code boss}'s Ascended form. */
    public static ResourceLocation ascended(ResourceLocation boss) {
        return new ResourceLocation(boss.getNamespace(), boss.getPath() + "_ascended");
    }

    /** The orb an altar takes ({@code orb} in hall.json): Artifact, Heirloom or Esoteric; a world memory, Esoteric. There is no boss difficulty: the orb is the gate. */
    public static OrbTier need(Shrine s) {
        return s.world ? OrbTier.ESOTERIC : s.orb;
    }

    private static void giveOrb(ServerPlayer p, ItemStack s) {
        if (!p.getInventory().add(s)) p.drop(s, false);
    }

    // ---- the fight ----

    /** The fight at {@code s}: the player steps through (or the dev command). The arena is built first if the altar had not already, then they are sent in and the duel begins. */
    private static void fight(ServerPlayer p, Visit v, Shrine s) {
        ServerLevel mem = p.server.getLevel(MemoryRealm.DIM);
        if (mem == null) {
            unstake(p, v);
            return;
        }
        if (!v.built && !build(p, v, s)) return;
        hideStake(mem, v);
        closePortal(mem, v);                                                      // the boss portal closes behind the one who went through
        enter(p, mem, v, s);
    }

    /**
     * Builds the arena and brings the boss ahead of the player, so the altar's portal opens onto a finished place. Nothing of the player's is touched (no teleport, no duel):
     * that is {@link #enter}. A legend's Monument and the Minotaur's bout need the player and are begun on entering ({@code late}). False when it could not be built:
     * what was made is cleared and the orb given back.
     */
    private static boolean build(ServerPlayer p, Visit v, Shrine s) {
        ServerLevel mem = p.server.getLevel(MemoryRealm.DIM);
        int slot = v.reserved >= 0 ? v.reserved : Plots.takeFar();
        v.reserved = -1;
        if (mem == null || slot < 0) {
            unstake(p, v);
            return false;
        }
        boolean asc = Records.of(p.server, p.getUUID(), s.boss).wins > 0;
        v.pays = !asc || Records.of(p.server, p.getUUID(), ascended(s.boss)).wins == 0;
        BlockPos o = Plots.origin(slot);
        boolean world = s.world;
        v.ascended = asc;
        v.slot = slot;
        v.arena = o;
        v.ground = s.ground;
        v.boss = null;
        v.awaiting = false;
        v.late = false;
        v.spawn = null;
        if (s.legend != null && com.groid.cinematics.added.legend.arena.LegendArena.legend(s.legend) != null || s.own != null && s.own.kind().equals("minotaur")) {
            v.late = true;                                                        // begun with the player in it
            v.built = true;
            v.builtAt = clock;
            return true;
        }
        LivingEntity boss = null;
        if (s.own != null) {                                                      // its own mod's arena, built whole
            Own a = s.own;
            OwnArenas.Placed pl = a.kind().equals("tree") ? OwnArenas.tree(mem, o) : a.kind().equals("overworld") ? WorldArena.begin(mem, o, a.style())
                    : OwnArenas.structure(mem, a.id(), o, a.marker(), a.local());
            LivingEntity anchor = pl == null || a.anchor() == null ? null : OwnArenas.anchor(mem, pl.box(), a.anchor());
            if (pl == null) {
                GroidCinematics.LOG.warn("[hall] {}'s arena {} could not be placed", s.name, a.id());
                clear(mem, v, false);
                unstake(p, v);
                return false;
            }
            v.ownBox = pl.box();
            if (!a.kind().equals("overworld")) sealBox(mem, pl.box());                  // a mod's own structure is open at its joins: the box's six faces barrier
            if (a.id() != null && a.id().getPath().equals("cinder/lothric_castle")) com.groid.cinematics.added.soulslike.cinder.CinderArenas.summonLothric(mem, pl.center());   // its door marker never ships: no player would wake him
            v.arena = pl.center();
            int h = pl.box().maxY() - pl.box().minY();
            if (anchor != null) {                                                  // the fight is where the structure's own boss stands
                BlockPos at = OwnArenas.ground(mem, anchor.blockPosition());
                v.arena = at;
                float yaw = anchor.getYRot();
                double fx = -Math.sin(Math.toRadians(yaw)), fz = Math.cos(Math.toRadians(yaw));
                BlockPos start = OwnArenas.stand(mem, at, fx * Math.abs(a.pz()), fz * Math.abs(a.pz()));
                v.spawn = new Vec3(start.getX() + 0.5, start.getY(), start.getZ() + 0.5);
                v.spawnYaw = yaw + 180f;
                if (a.ownBoss()) {
                    boss = anchor;
                    boss.addTag(MemoryRealm.TAG);
                    if (boss instanceof Mob m) m.setPersistenceRequired();
                } else {
                    anchor.discard();
                    boss = summon(mem, s, at);
                }
            } else {
                BlockPos start = pl.marked() ? OwnArenas.stand(mem, pl.center(), a.px(), a.pz())
                        : floor(mem, new BlockPos(pl.center().getX() + a.px(), pl.box().minY(), pl.center().getZ() + a.pz()), h);
                GroidCinematics.LOG.info("[hall] {}'s arena: box {}, centre {} (marked {}), start {}", s.name, pl.box(), pl.center(), pl.marked(), start);
                v.spawn = new Vec3(start.getX() + 0.5, start.getY(), start.getZ() + 0.5);
                v.spawnYaw = a.pz() > 0 ? 180f : 0f;
                boss = a.ownBoss() ? null : summon(mem, s, floor(mem, new BlockPos(pl.center().getX() + a.bx(), pl.box().minY(), pl.center().getZ() + a.bz()), h));
            }
            v.awaiting = boss == null && (a.ownBoss() || !s.summon.isEmpty());      // the arena's own script (or a slow summon) brings it: awaited
        } else if (s.ground != null) {                                            // the boss's own arena
            BlockPos c = o.offset(-s.ground.size().getX() / 2, 0, -s.ground.size().getZ() / 2);
            v.arena = c;
            placeGround(mem, c, s.ground);
            BlockPos start = floor(mem, c.offset(s.ground.px(), 0, s.ground.pz()), s.ground.size().getY());
            v.spawn = new Vec3(start.getX() + 0.5, start.getY(), start.getZ() + 0.5);
            v.spawnYaw = 180f;
            boss = s.ground.bossInside() ? found(mem, s, new AABB(c, c.offset(s.ground.size()))) : null;
            if (boss == null) boss = summon(mem, s, floor(mem, c.offset(s.ground.bx(), 0, s.ground.bz()), s.ground.size().getY()));
            v.awaiting = boss == null;                                            // a summon that takes its time, or a boss not yet seen in its fresh chunk: awaited
        } else {                                                                  // no arena of its own yet (docs/proposals/MEMORY_ARENAS.md): the plain disc, said so
            GroidCinematics.LOG.info("[hall] {} has no arena yet: fought on the plain {}", s.name, world ? "platform" : "disc");
            if (world) platform(mem, o, Blocks.DEEPSLATE_TILES.defaultBlockState());
            else Arena.build(mem, o, s.terrain);
            v.spawn = new Vec3(o.getX() + 0.5, o.getY() + 1, o.getZ() + (world ? 20 : Arena.R - 4) + 0.5);
            v.spawnYaw = 180f;
            boss = summon(mem, s, o.offset(0, 1, world ? -20 : -8));
        }
        if (boss == null && !v.awaiting) {
            GroidCinematics.LOG.warn("[hall] {} could not be summoned; the orb is given back", s.boss);
            clear(mem, v, world);
            unstake(p, v);
            return false;
        }
        v.boss = boss == null ? null : boss.getUUID();
        v.built = true;
        v.builtAt = clock;
        return true;
    }

    /** The boss built ahead (or still on its way, or one the arena's own script brings once the player is in) is there: the portal may open. */
    private static boolean wayReady(ServerLevel mem, Visit v) {
        if (v.late || v.boss != null) return true;
        LivingEntity b = v.staked == null ? null : seek(mem, v, v.staked);
        if (b != null) {
            v.boss = b.getUUID();
            v.awaiting = false;
            return true;
        }
        return clock - v.builtAt > 200;                                           // one that comes only when the player does: the portal opens after 10 s and the entry awaits it
    }

    /** Looks for a boss still on its way (a slow summon, an arena's own script) in the arena of {@code v}. */
    @Nullable
    private static LivingEntity seek(ServerLevel mem, Visit v, Shrine s) {
        return v.ownBox != null ? found(mem, s, AABB.of(v.ownBox).inflate(s.world ? 160 : 24)) : v.arena == null ? null
                : found(mem, s, new AABB(v.ground == null ? v.arena : v.arena.offset(v.ground.size().getX() / 2, 0, v.ground.size().getZ() / 2)).inflate(s.world ? 256 : 160));   // the Devourer comes down out of a sky rip far off
    }

    /** The player goes in: sent to the arena built for them (or the legend's Monument and the Minotaur's bout begun now), the duel begun, the record's tries counted. */
    private static void enter(ServerPlayer p, ServerLevel mem, Visit v, Shrine s) {
        boolean asc = v.ascended, world = s.world;
        BlockPos o = Plots.origin(v.slot);
        v.built = false;
        LivingEntity boss = null;
        if (v.late) {
            v.late = false;
            if (s.legend != null) {                                               // a legend's Monument: built, the trial begun; the legend steps out in ~3 s (tick)
                var legend = com.groid.cinematics.added.legend.arena.LegendArena.legend(s.legend);
                v.legend = com.groid.cinematics.added.legend.arena.LegendArena.begin(mem, o, legend, p);
                Vec3 at = v.legend.start();
                p.teleportTo(mem, at.x, at.y, at.z, 0f, 0f);
                v.fighting = s;
                commit(p, v);
                v.boss = null;
                v.start = p.server.overworld().getGameTime();
                v.gone = 0;
                Records.of(p.server, p.getUUID(), asc ? ascended(s.boss) : s.boss).tries++;
                Records.changed(p.server);
                announce(p, mem, s, asc);
                return;
            }
            if (!com.groid.cinematics.memory.delve.MinotaurBout.begin(mem, p)) {
                clear(mem, v, false);
                unstake(p, v);
                return;
            }
            v.minotaur = true;
            boss = com.groid.cinematics.memory.delve.MinotaurBout.wake(mem, p);
            if (boss != null) {
                boss.addTag(MemoryRealm.TAG);
                if (boss instanceof Mob m) m.setPersistenceRequired();
            }
            v.awaiting = boss == null && (s.own.ownBoss() || !s.summon.isEmpty());
        } else {
            if (v.boss != null && mem.getEntity(v.boss) instanceof LivingEntity le && le.isAlive()) boss = le;
            if (boss == null && !v.awaiting) {                                    // it fell, or went, while the portal stood
                GroidCinematics.LOG.warn("[hall] {} is gone from its arena; the orb is given back", s.boss);
                clear(mem, v, world);
                unstake(p, v);
                return;
            }
            p.teleportTo(mem, v.spawn.x, v.spawn.y, v.spawn.z, v.spawnYaw, 0f);
        }
        if (boss == null && v.awaiting) {                                         // the arena's own script (or a slow summon) brings it: awaited
            v.fighting = s;
            commit(p, v);
            v.boss = null;
            v.start = p.server.overworld().getGameTime();
            v.gone = 0;
            Records.of(p.server, p.getUUID(), asc ? ascended(s.boss) : s.boss).tries++;
            Records.changed(p.server);
            announce(p, mem, s, asc);
            return;
        }
        if (boss == null) {
            GroidCinematics.LOG.warn("[hall] {} could not be summoned; the orb is given back", s.boss);
            clear(mem, v, world);
            unstake(p, v);
            toFlame(p, mem);
            return;
        }
        v.awaiting = false;
        v.fighting = s;
        commit(p, v);
        v.boss = boss.getUUID();
        v.start = p.server.overworld().getGameTime();
        v.gone = 0;
        if (boss instanceof Mob m) m.setTarget(p);
        start(p, boss, asc);
        Records.of(p.server, p.getUUID(), asc ? ascended(s.boss) : s.boss).tries++;
        Records.changed(p.server);
        announce(p, mem, s, asc);
    }

    /** The duel begins: the boss fixed (its Ascended form harder and sharpened), the player clamped. */
    private static void start(ServerPlayer p, LivingEntity boss, boolean asc) {
        if (asc) {
            Duel.begin(p, boss, Ascend.HEALTH, Ascend.DAMAGE, Ascend.ARMOR);
            Ascend.apply(boss);
        } else Duel.begin(p, boss, 1, 1, 0);
        com.groid.cinematics.added.exomech.ExoBoot.matchTeam(boss, asc);          // the Exo Mechs: the other three as the leader
    }

    private static void announce(ServerPlayer p, ServerLevel mem, Shrine s, boolean asc) {
        if (s.daylight || s.pale || s.own != null && s.own.kind().equals("overworld")) p.addEffect(new net.minecraft.world.effect.MobEffectInstance(MemoryEntities.DAYLIGHT.get(), FIGHT_LIMIT + 20 * 60, s.pale ? 1 : s.own != null && s.own.kind().equals("overworld") ? 2 : 0, false, false, false));   // amplifier 1: the pale night (HallClient)
        title(p, Component.literal(s.name).withStyle(asc ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.DARK_RED), Component.empty());
        mem.playSound(null, p.blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 0.5f, asc ? 0.6f : 0.8f);
    }

    /** Summons {@code s}'s boss at {@code at}: its own command when it has one (the ported bosses' set-up), else the entity alone. */
    @Nullable
    private static LivingEntity summon(ServerLevel mem, Shrine s, BlockPos at) {
        Vec3 c = Vec3.atBottomCenterOf(at);
        Entity made = null;
        if (!s.summon.isEmpty()) {                                                 // one command, or several joined by ";" (Archaion's: summon, then wake)
            var src = mem.getServer().createCommandSourceStack().withLevel(mem).withPosition(c).withPermission(4).withSuppressedOutput();
            for (String cmd : s.summon.split(";")) mem.getServer().getCommands().performPrefixedCommand(src, cmd.trim());
        } else {
            Entity e = ForgeRegistries.ENTITY_TYPES.getValue(s.boss).create(mem);
            if (e != null) {
                e.moveTo(c.x, c.y, c.z, 0f, 0f);
                if (e instanceof Mob m) m.finalizeSpawn(mem, mem.getCurrentDifficultyAt(at), net.minecraft.world.entity.MobSpawnType.EVENT, null, null);
                if (mem.addFreshEntity(e)) made = e;
            }
        }
        LivingEntity b = found(mem, s, new AABB(at).inflate(64));
        // A plot's chunk can be loaded but its entities not yet searchable (it ticks once the player's arrival reaches it): the search then misses a
        // boss made a moment ago and the fight was refused (the Draugr Overlord, now and then, 2026-11-14). One made here is taken as it is.
        if (b == null && made instanceof LivingEntity le && !le.isRemoved()) {
            le.addTag(MemoryRealm.TAG);
            if (le instanceof Mob m) m.setPersistenceRequired();
            b = le;
        }
        return b;
    }

    /** The boss in {@code box} not yet taken by a memory, tagged as the memory's own. */
    @Nullable
    private static LivingEntity found(ServerLevel mem, Shrine s, AABB box) {
        Vec3 c = box.getCenter();
        LivingEntity best = null;
        for (LivingEntity e : mem.getEntitiesOfClass(LivingEntity.class, box, e -> s.boss.equals(ForgeRegistries.ENTITY_TYPES.getKey(e.getType())) && !e.getTags().contains(MemoryRealm.TAG)))
            if (best == null || e.distanceToSqr(c) < best.distanceToSqr(c)) best = e;
        if (best != null) {
            best.addTag(MemoryRealm.TAG);
            if (best instanceof Mob m) m.setPersistenceRequired();
        }
        return best;
    }

    /** A boss whose own code broke the fight off without a win (the Exo Mechs' encounter given up): the memory is lost, nothing paid. */
    public static void bossFled(Entity boss) {
        for (Visit v : new ArrayList<>(VISITS.values()))
            if (v.fighting != null && boss.getUUID().equals(v.boss)) {
                ServerPlayer p = boss.getServer() == null ? null : boss.getServer().getPlayerList().getPlayer(v.player);
                if (p != null) lost(p, v, "");
            }
    }

    public static void bossDied(Entity boss) {
        for (Visit v : new ArrayList<>(VISITS.values()))
            if (v.fighting != null && boss.getUUID().equals(v.boss)) {
                ServerPlayer p = boss.getServer() == null ? null : boss.getServer().getPlayerList().getPlayer(v.player);
                if (p != null) won(p, v);
            }
    }

    /** The player died in the hall or in a fight: no death; back to the Flame. True when it was theirs to catch. */
    static boolean playerDied(ServerPlayer p) {
        Visit v = VISITS.get(p.getUUID());
        if (v == null) return false;
        p.setHealth(p.getMaxHealth());
        p.clearFire();
        if (v.fighting != null) lost(p, v, "");
        else toFlame(p, p.serverLevel());
        return true;
    }

    /**
     * A win. Paying (the boss's first, or its first Ascended): the orb's boss table, socket items (twice over Ascended), the boss's trophy head (gilded
     * Ascended) and the boss's own loot. Any other win pays Ashes only. The orb is spent either way, as it is by a loss ({@link #commit}); an Unquiet orb adds a beast gem.
     */
    private static void won(ServerPlayer p, Visit v) {
        Shrine s = v.fighting;
        long ticks = p.server.overworld().getGameTime() - v.start;
        boolean asc = v.ascended;
        Records.Rec r = Records.of(p.server, p.getUUID(), asc ? ascended(s.boss) : s.boss);
        r.wins++;
        if (r.best <= 0 || ticks < r.best) r.best = ticks;
        Records.changed(p.server);
        boolean paid = v.pays && !v.stake.isEmpty();
        int ashes = 0;
        List<ItemStack> prizes = new ArrayList<>();
        int color = 0xFF6F00;
        if (!v.stake.isEmpty()) {                                              // every win pays Ashes (docs/proposals/MEMORY_SMITH.md), less for each repeat of this boss
            MemoryOrb o = (MemoryOrb) v.stake.getItem();
            color = o.tier.color;
            ashes = Ashes.win(p.server, p.getUUID(), asc ? ascended(s.boss) : s.boss, o.tier, r.wins == 1, asc, o.unquiet);
            if (o.unquiet) {                                                   // an Unquiet orb: a beast gem on top of every win (the orb is spent either way)
                ItemStack gem = com.groid.cinematics.added.beast.BeastLoot.bonusGem(p.getRandom());
                if (!gem.isEmpty()) prizes.add(gem);
            }
            if (!paid) spend(p, v);
        }
        if (paid) {
            var row = com.groid.cinematics.trophy.Trophies.of(s.boss);
            if (row != null) {
                ItemStack head = row.stack(null);
                if (asc && !head.isEmpty()) {                                      // gilded: the Ascended trophy shines
                    net.minecraft.nbt.ListTag ench = new net.minecraft.nbt.ListTag();
                    ench.add(new CompoundTag());
                    head.getOrCreateTag().put("Enchantments", ench);
                }
                if (!head.isEmpty()) prizes.add(head);
            }
            v.loot = v.boss;
            spend(p, v);
        }
        spoils(p, v, prizes, ashes, color);
        title(p, Component.literal(s.name).withStyle(asc ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.GOLD), Component.literal(time(ticks)).withStyle(ChatFormatting.GRAY));
        p.level().playSound(null, p.blockPosition(), paid ? SoundEvents.UI_TOAST_CHALLENGE_COMPLETE : SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.8f, 1f);
    }

    /**
     * After a win the player stays in the arena: the clamp is off and the boss gone; the rewards lie in the arena's middle (Ashes as smouldering heaps taken by
     * walking over them, as the Delve's Fragments) and a portal home stands by them. Stepping through it (or {@link #SPOILS_LIMIT}) ends the fight ({@link #endFight}),
     * which takes whatever was left for the player.
     */
    private static void spoils(ServerPlayer p, Visit v, List<ItemStack> prizes, int ashes, int color) {
        ServerLevel lv = p.serverLevel();
        Duel.end(p);
        Entity b = v.boss == null ? null : lv.getEntity(v.boss);
        if (b != null) com.groid.cinematics.added.exomech.ExoBoot.dismiss(b);
        if (b != null && !(b instanceof LivingEntity le && le.isDeadOrDying())) b.discard();   // a dying boss still drops its loot (loot(), into the spoils)
        v.boss = null;                                                         // its removal is no longer the fight's
        p.heal(p.getMaxHealth());
        v.spoils = true;
        v.spoilsAt = p.server.overworld().getGameTime();
        Vec3 c = centre(lv, p, v);
        for (ItemStack s : prizes) prize(lv, v, s, c);
        int[] values = com.groid.cinematics.memory.delve.DelveItems.VALUES, count = new int[values.length];
        int rest = ashes;
        for (int i = 0; i < values.length; i++) {
            count[i] = rest / values[i];
            rest %= values[i];
        }
        while (count[0] + count[1] + count[2] > 12) {                         // never a swarm: five singles fold into a heap of five
            if (count[2] >= 5) { count[2] -= 5; count[1]++; } else if (count[1] >= 5) { count[1] -= 5; count[0]++; } else break;
        }
        for (int i = 0; i < values.length; i++)
            for (int k = 0; k < count[i]; k++) {
                ItemStack heap = com.groid.cinematics.memory.delve.DelveItems.ashes();
                if (heap.isEmpty()) { Ashes.add(p.server, p.getUUID(), values[i]); continue; }
                heap.setCount(3 - i);                                          // a bigger heap looks bigger
                var e = drop(lv, heap, c);
                e.setPickUpDelay(32767);                                       // never picked up by the game: spoilsTick takes it
                v.heaps.put(e, values[i]);
            }
        lv.sendParticles(ParticleTypes.LARGE_SMOKE, c.x, c.y + 0.5, c.z, 30, 0.6, 0.4, 0.6, 0.02);
        lv.sendParticles(ParticleTypes.LAVA, c.x, c.y + 0.3, c.z, 12, 0.5, 0.2, 0.5, 0);
        Vec3 to = new Vec3(p.getX() - c.x, 0, p.getZ() - c.z);
        Vec3 dir = to.lengthSqr() < 1 ? new Vec3(0, 0, 1) : to.normalize();
        Vec3 at = c.add(dir.scale(-4));                                        // behind the spoils, seen past them
        MemoryPortal door = new MemoryPortal(MemoryEntities.PORTAL.get(), lv);
        door.setPos(at.x, c.y, at.z);
        door.setYRot(Math.round((float) Math.toDegrees(Math.atan2(-dir.x, dir.z)) / 90F) * 90F);
        door.setScale(0.6F);
        door.setColor(color);
        lv.addFreshEntity(door);
        v.exit = door.getUUID();
        lv.playSound(null, BlockPos.containing(at), net.minecraft.sounds.SoundEvent.createVariableRangeEvent(GroidCinematics.id("memory_portal")), SoundSource.BLOCKS, 3f, 1f);
    }

    private static final long SPOILS_LIMIT = 20 * 60 * 5;

    private static net.minecraft.world.entity.item.ItemEntity drop(ServerLevel lv, ItemStack s, Vec3 c) {
        var rnd = lv.getRandom();
        var e = new net.minecraft.world.entity.item.ItemEntity(lv, c.x, c.y + 0.8, c.z, s, (rnd.nextDouble() - 0.5) * 0.3, 0.3 + rnd.nextDouble() * 0.15, (rnd.nextDouble() - 0.5) * 0.3);
        e.setUnlimitedLifetime();
        lv.addFreshEntity(e);
        return e;
    }

    private static void prize(ServerLevel lv, Visit v, ItemStack s, Vec3 c) {
        var e = drop(lv, s, c);
        e.setPickUpDelay(20);
        v.prizes.add(e);
    }

    /** The arena's middle, on its floor; the player's own spot when it cannot be found. */
    private static Vec3 centre(ServerLevel lv, ServerPlayer p, Visit v) {
        double x, z;
        if (v.ownBox != null) {
            var c = v.ownBox.getCenter();
            x = c.getX() + 0.5;
            z = c.getZ() + 0.5;
        } else if (v.arena != null && v.ground != null) {
            x = v.arena.getX() + v.ground.size().getX() / 2.0;
            z = v.arena.getZ() + v.ground.size().getZ() / 2.0;
        } else if (v.arena != null) {
            x = v.arena.getX() + 0.5;
            z = v.arena.getZ() + 0.5;
        } else return p.position();
        if ((x - p.getX()) * (x - p.getX()) + (z - p.getZ()) * (z - p.getZ()) > 80 * 80) return p.position();
        int top = (int) Math.floor(p.getY()) + 6;
        for (int y = top; y > top - 24; y--) {
            BlockPos at = BlockPos.containing(x, y, z);
            if (!lv.getBlockState(at).getCollisionShape(lv, at).isEmpty() && lv.getBlockState(at.above()).getCollisionShape(lv, at.above()).isEmpty()
                    && lv.getBlockState(at.above(2)).getCollisionShape(lv, at.above(2)).isEmpty()) return new Vec3(x, y + 1, z);
        }
        return p.position();
    }

    /** While the spoils lie: heaps within reach are taken (near ones drift to the player); the portal takes them home. */
    private static void spoilsTick(ServerPlayer p, Visit v, long now) {
        ServerLevel lv = p.serverLevel();
        for (var it = v.heaps.entrySet().iterator(); it.hasNext(); ) {
            var k = it.next();
            var e = k.getKey();
            if (!e.isAlive()) { it.remove(); continue; }
            if (e.tickCount < 15) continue;
            Vec3 to = p.position().add(0, 0.7, 0).subtract(e.position());
            double d = to.length();
            if (d < 1.4) {
                Ashes.add(p.server, p.getUUID(), k.getValue());
                ashSound(p, k.getValue());
                e.discard();
                it.remove();
            } else if (d < 5) e.setDeltaMovement(e.getDeltaMovement().scale(0.6).add(to.normalize().scale(0.18)));
            else if (now % 10 == 0) lv.sendParticles(ParticleTypes.SMOKE, e.getX(), e.getY() + 0.3, e.getZ(), 1, 0.05, 0.05, 0.05, 0.01);
        }
        Entity door = v.exit == null ? null : lv.getEntity(v.exit);
        if (door instanceof MemoryPortal pt && pt.inside(p) || now - v.spoilsAt > SPOILS_LIMIT || door == null && now - v.spoilsAt > 40) endFight(p, v);
    }

    /** What taking a heap of Ashes sounds like: embers settling, louder for a bigger heap. */
    private static void ashSound(ServerPlayer p, int value) {
        float pitch = 1.1f + (p.getRandom().nextFloat() - 0.5f) * 0.2f;
        p.level().playSound(null, p.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.25f, 1.8f);
        p.level().playSound(null, p.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.35f, pitch);
        if (value >= 5) p.level().playSound(null, p.blockPosition(), SoundEvents.CAMPFIRE_CRACKLE, SoundSource.PLAYERS, 0.9f, 1f);
        if (value >= 25) p.level().playSound(null, p.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.3f, 0.6f);
    }

    /** The spoils end: what was left is the player's (Ashes to the purse, items to the pack), the portal closes. */
    private static void settleSpoils(ServerPlayer p, Visit v) {
        int left = 0;
        for (var k : v.heaps.entrySet()) {
            if (k.getKey().isAlive()) left += k.getValue();
            k.getKey().discard();
        }
        if (left > 0) Ashes.add(p.server, p.getUUID(), left);
        for (var e : v.prizes) {
            if (e.isAlive() && !e.getItem().isEmpty()) giveOrb(p, e.getItem().copy());
            e.discard();
        }
        v.heaps.clear();
        v.prizes.clear();
        ServerLevel lv = p.serverLevel();
        Entity door = v.exit == null ? null : lv.getEntity(v.exit);
        if (door != null) door.discard();
        v.exit = null;
        v.spoils = false;
    }

    /** A paying win's boss dropping its loot (after its death, so after {@link #won}): the drops go to the player. */
    static void loot(Entity boss, java.util.Collection<net.minecraft.world.entity.item.ItemEntity> drops) {
        for (Visit v : VISITS.values())
            if (boss.getUUID().equals(v.loot)) {
                v.loot = null;
                ServerPlayer p = boss.getServer() == null ? null : boss.getServer().getPlayerList().getPlayer(v.player);
                if (p != null && v.spoils) for (var d : drops) prize(p.serverLevel(), v, d.getItem().copy(), centre(p.serverLevel(), p, v));
                else if (p != null) for (var d : drops) giveOrb(p, d.getItem().copy());
                return;
            }
    }

    private static void lost(ServerPlayer p, Visit v, String why) {
        endFight(p, v);
        if (!why.isEmpty()) title(p, Component.literal(why).withStyle(ChatFormatting.DARK_RED), Component.empty());   // a loss explains nothing: the player is simply back at the Flame
    }

    /** The fight is over: the clamp off, the boss and the arena gone, the player at the Flame, rested. */
    private static void endFight(ServerPlayer p, Visit v) {
        if (v.spoils) settleSpoils(p, v);
        Duel.end(p);
        ServerLevel mem = p.server.getLevel(MemoryRealm.DIM);
        if (mem != null) {
            Entity b = v.boss == null ? null : mem.getEntity(v.boss);
            if (b != null) com.groid.cinematics.added.exomech.ExoBoot.dismiss(b);   // the Exo Mechs: all four and their fire
            if (b != null) b.discard();
            clear(mem, v, v.fighting != null && v.fighting.world);
            if (p.level() == mem || p.level().dimension().equals(MemoryRealm.DIM)) toFlame(p, mem);
        }
        p.heal(p.getMaxHealth());
        p.removeAllEffects();
        if (v.spent) spend(p, v);                                              // the fight began: the orb was its price, won or lost
        else unstake(p, v);
        v.fighting = null;
        v.boss = null;
        v.ascended = false;
        v.awaiting = false;
    }

    private static void clear(ServerLevel mem, Visit v, boolean world) {
        if (v.minotaur) {
            v.minotaur = false;
            com.groid.cinematics.memory.delve.MinotaurBout.end(mem, v.player);
        }
        if (v.ownBox != null) {                                                    // an own mod arena: everything in its box gone
            var b = v.ownBox;
            v.ownBox = null;
            AABB box = AABB.of(b).inflate(4);
            for (Entity e : mem.getEntities((Entity) null, box.inflate(world ? 160 : 16), e -> !(e instanceof ServerPlayer))) e.discard();
            if (WorldArena.owns(b)) WorldArena.clear(mem, b);
            else clearBox(mem, BlockPos.containing(box.minX, box.minY, box.minZ), BlockPos.containing(box.maxX, box.maxY, box.maxZ));
            v.arena = null;
        }
        if (v.legend != null) {                                                   // the legend's Monument: its Domain's blocks back, then the whole footprint
            var f = v.legend;
            v.legend = null;
            ServerPlayer p = mem.getServer().getPlayerList().getPlayer(v.player);
            com.groid.cinematics.added.legend.arena.LegendArena.end(f, p);
            AABB box = f.box();
            clearBox(mem, BlockPos.containing(box.minX, box.minY, box.minZ), BlockPos.containing(box.maxX, box.maxY, box.maxZ));
        } else if (v.arena != null && v.ground != null) {
            AABB box = new AABB(v.arena, v.arena.offset(v.ground.size())).inflate(4);
            for (Entity e : mem.getEntities((Entity) null, box.inflate(world ? 96 : 16), e -> !(e instanceof ServerPlayer))) e.discard();   // a world memory's boss flies far
            clearBox(mem, BlockPos.containing(box.minX, box.minY, box.minZ), BlockPos.containing(box.maxX, box.maxY, box.maxZ));
        } else if (v.arena != null) {
            for (Entity e : mem.getEntities((Entity) null, new AABB(v.arena).inflate(world ? 96 : 48), e -> !(e instanceof ServerPlayer))) e.discard();
            if (world) platform(mem, v.arena, Blocks.AIR.defaultBlockState());
            else Arena.clear(mem, v.arena);
        }
        v.ground = null;
        if (v.slot >= 0) {
            if (v.slot >= Plots.FAR) unforce(mem, v.slot);
            Plots.free(v.slot);
        }
        v.slot = -1;
        v.arena = null;
    }

    /** The boss's own arena, each piece where its jigsaw puts it, through the arena's own processors. */
    private static void placeGround(ServerLevel mem, BlockPos c, Ground g) {
        var settings = new StructurePlaceSettings().addProcessor(net.minecraft.world.level.levelgen.structure.templatesystem.JigsawReplacementProcessor.INSTANCE);
        if (g.processors() != null) {
            var list = mem.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.PROCESSOR_LIST).get(g.processors());
            if (list != null) list.list().forEach(settings::addProcessor);
        }
        for (int i = 0; i < g.templates().size(); i++) {
            var t = mem.getStructureManager().get(g.templates().get(i));
            if (t.isEmpty()) {
                GroidCinematics.LOG.warn("[hall] arena piece {} is missing", g.templates().get(i));
                continue;
            }
            BlockPos at = c.offset(g.offsets().get(i));
            t.get().placeInWorld(mem, at, at, settings, mem.random, 2);
        }
        seal(mem, c, g.size());
    }

    /** Backstop: an invisible barrier skin over every empty block on the arena box's six faces, so a boss can never leave it (cleared with the box). */
    private static void seal(ServerLevel mem, BlockPos c, BlockPos size) {
        seal(mem, c, size, Blocks.BARRIER.defaultBlockState());
    }

    private static void seal(ServerLevel mem, BlockPos c, BlockPos size, BlockState barrier) {
        int sx = size.getX(), sy = size.getY(), sz = size.getZ();
        for (int x = 0; x < sx; x++)
            for (int z = 0; z < sz; z++)
                for (int y : new int[]{0, sy - 1}) put(mem, c.offset(x, y, z), barrier);
        for (int y = 0; y < sy; y++) {
            for (int x = 0; x < sx; x++) { put(mem, c.offset(x, y, 0), barrier); put(mem, c.offset(x, y, sz - 1), barrier); }
            for (int z = 0; z < sz; z++) { put(mem, c.offset(0, y, z), barrier); put(mem, c.offset(sx - 1, y, z), barrier); }
        }
    }

    private static void sealBox(ServerLevel mem, net.minecraft.world.level.levelgen.structure.BoundingBox b) {
        BlockState skin = Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();               // a visible skin, two thick (a slab or a wall at the face leaves a gap): no sky or void through an open arch
        seal(mem, new BlockPos(b.minX(), b.minY(), b.minZ()), new BlockPos(b.getXSpan(), b.getYSpan(), b.getZSpan()), skin);
        seal(mem, new BlockPos(b.minX() + 1, b.minY() + 1, b.minZ() + 1), new BlockPos(b.getXSpan() - 2, b.getYSpan() - 2, b.getZSpan() - 2), skin);
    }

    private static void put(ServerLevel mem, BlockPos q, BlockState st) {
        if (mem.getBlockState(q).isAir()) mem.setBlock(q, st, 2);
    }

    /** Where a player stands in the column at {@code at}: the arena's floor, the lowest solid block with room over it (never a wall's top). */
    private static BlockPos floor(ServerLevel mem, BlockPos at, int h) {
        for (int y = 0; y <= h; y++) {
            BlockPos q = at.offset(0, y, 0);
            if (mem.getBlockState(q).isSolid() && room(mem, q.above()) && room(mem, q.above(2))) return q.above();
        }
        return at.above();
    }

    /** Room to stand: air, or plain water (the Deep Mother's arena is flooded to its lid: the fight is under water). */
    private static boolean room(ServerLevel mem, BlockPos q) {
        BlockState st = mem.getBlockState(q);
        return st.isAir() || st.is(Blocks.WATER);
    }

    /** A world memory's ground: a wide disc in open sky (the Devourer needs room), nothing around it. */
    private static void platform(ServerLevel mem, BlockPos o, BlockState st) {
        int r = 40;
        for (int dx = -r; dx <= r; dx++)
            for (int dz = -r; dz <= r; dz++)
                if (dx * dx + dz * dz <= r * r) mem.setBlock(o.offset(dx, 0, dz), st, 2);
    }

    // ---- every tick ----

    static void tick(MinecraftServer server) {
        WorldArena.tick();                                                     // the Devourer's overworld, built or cleared a chunk a tick
        if (VISITS.isEmpty()) {
            PORTALS.clear();
            return;
        }
        clock++;
        ServerLevel mem = server.getLevel(MemoryRealm.DIM);
        if (mem != null && clock % 100 == 1) sweep(mem);
        if (mem != null && clock % 100 == 50) SmithShop.keep(mem);           // the smith by the Flame
        if (mem != null && clock % 20 == 0) PORTALS.removeIf(id -> mem.getEntity(id) == null);   // a portal that is gone no longer darkens the hall
        if (mem != null && clock % 20 == 0) for (Visit v : VISITS.values()) {
            ServerPlayer sp = server.getPlayerList().getPlayer(v.player);
            if (sp != null && sp.level() == mem) gateShows(sp, v);
        }
        long now = server.overworld().getGameTime();
        if (mem != null && clock % 20 == 0) spin(mem, now);                     // the heads turn while anyone is in the hall
        for (Visit v : new ArrayList<>(VISITS.values())) {
            ServerPlayer p = server.getPlayerList().getPlayer(v.player);
            if (p == null || mem == null) continue;
            if (v.spoils) spoilsTick(p, v, now);
            else if (v.fighting != null && v.boss == null && v.awaiting) {           // a summon still on its way
                LivingEntity b = seek(mem, v, v.fighting);
                if (b != null) {
                    v.awaiting = false;
                    v.boss = b.getUUID();
                    if (b instanceof Mob m) m.setTarget(p);
                    start(p, b, v.ascended);
                } else if (now - v.start > 20 * (v.ownBox != null || v.fighting.world ? 45 : 20)) lost(p, v, "");   // an arena's own script waits for the player to step in; the Devourer's ritual takes 20.5 s
            } else if (v.fighting != null && v.boss == null && v.legend != null) {     // waiting for the legend to step out of its statue
                LivingEntity b = v.legend.boss();
                if (b != null) {
                    b.addTag(MemoryRealm.TAG);
                    if (b instanceof Mob m) {
                        m.setPersistenceRequired();
                        m.setTarget(p);
                    }
                    v.boss = b.getUUID();
                    start(p, b, v.ascended);
                } else if (now - v.start > 20 * 15) lost(p, v, "");
            } else if (v.fighting != null) {
                Entity b = mem.getEntity(v.boss);
                boolean own = com.groid.cinematics.added.exomech.ExoBoot.endsItself(v.fighting.boss);   // its own code says won or given up (ExoBoot.ended)
                v.gone = b == null || !own && !b.isAlive() ? v.gone + 1 : 0;
                if (v.ascended && b instanceof LivingEntity le && le.isAlive()) Ascend.tick(le);
                if (b != null && now % 20 == 0) com.groid.cinematics.added.bestiary.BsBoot.engage(b, p);   // Skarrn grazes unless it has a foe: in a memory it always has one
                if (b instanceof com.groid.cinematics.added.creaking.entity.CreakingBossfightEntity ck && now % 20 == 0) {   // the Cruncher drops its foe after each
                    v.idle = ck.getTarget() == null ? v.idle + 1 : 0;                                                    // move (its own reset, left alone) and can
                    if (v.idle >= 3 && p.isAlive()) {                                                                   // then sit idle: after 3 s it is given back
                        ck.setTarget(p);
                        v.idle = 0;
                    }
                }
                if (v.gone >= 60 && own) lost(p, v, "");                    // gone without its own ending: never a win
                else if (v.gone >= 60) won(p, v);                           // a death its event never showed: gone three seconds is a win
                else if (now - v.start > FIGHT_LIMIT) lost(p, v, "");
            } else if (v.gate != null) {                                      // an orb on a dungeon's altar, its portal open: step into it, or walk off and it closes
                MemoryPortal pt = portalOf(mem, v);
                if (p.position().distanceToSqr(Vec3.atCenterOf(v.gate.at)) > 14 * 14) {
                    mem.playSound(null, v.gate.at, SoundEvents.END_PORTAL_FRAME_FILL, SoundSource.BLOCKS, 0.6f, 0.5f);
                    unstake(p, v);
                } else if (pt != null) {
                    if (pt.inside(p)) descend(p, v);
                } else if (portalEnabled) {                                    // (shut: the orb simply lies there until they walk off)
                    if (v.forming > 0) v.forming--;                            // the way is forming: the portal waits for the built dungeon
                    else if (v.forming == 0) openGate(p, v);
                    else unstake(p, v);                                         // its portal is gone
                }
            } else if (v.staked != null) {                                    // an orb on an altar: its portal opens once the way is ready; step into it, or walk off and it comes back
                MemoryPortal pt = portalOf(mem, v);
                if (p.position().distanceToSqr(Vec3.atCenterOf(v.staked.at)) > 14 * 14) {
                    mem.playSound(null, v.staked.at, SoundEvents.END_PORTAL_FRAME_FILL, SoundSource.BLOCKS, 0.6f, 0.5f);
                    unstake(p, v);
                } else if (pt != null) {
                    if (pt.inside(p)) fight(p, v, v.staked);
                } else if (!portalEnabled && onAltar(p, v.staked) && ready(mem, v)) fight(p, v, v.staked);   // portals shut (dev): the old step onto the altar
                else if (portalEnabled && v.built) {                                // the arena and boss stand ready: the portal opens onto them
                    if (wayReady(mem, v)) openBossPortal(p, v);
                } else if (portalEnabled && ready(mem, v) && structureReady(mem, v.staked)) {
                    if (!build(p, v, v.staked)) hint(p, Component.literal("The way would not form. Your orb is kept.").withStyle(ChatFormatting.RED));
                }
                else if (clock % 40 == 0) hint(p, Component.literal("The way to " + v.staked.name + " is forming...").withStyle(ChatFormatting.GRAY));
            } else if (clock % 10 == 0) {
                altarStates(p, mem);
                nearHint(p);
                BlockPos f = flame();
                mem.sendParticles(ParticleTypes.SMOKE, f.getX() + 0.5, f.getY() + 1.2, f.getZ() + 0.5, 1, 0.2, 0.3, 0.2, 0.005);
                if (p.getY() < ORIGIN.getY() - 20) toFlame(p, mem);           // fell off the cliff: the Flame takes you back
            }
        }
    }

    /**
     * What each altar shows this player, in fire, never words: not yet beaten, a faint shimmer in the colour of the orb it takes (brighter while they hold
     * one that fits, close by); beaten, soul fire; beaten Ascended, violet.
     */
    /** Close to an altar with nothing laid down: what it is and what it takes, on the action bar. */
    private static void nearHint(ServerPlayer p) {
        for (Gate g : gates()) {
            if (p.position().distanceToSqr(Vec3.atCenterOf(g.at)) > 3.5 * 3.5) continue;
            hint(p, open(p, g) ? (g.set == null ? Component.literal("Lay an orb here.").withStyle(ChatFormatting.YELLOW) : Component.literal(g.name + ". Sneak-use: Descent.").withStyle(ChatFormatting.YELLOW)) : sealed(p, g));
            return;
        }
        for (Shrine s : shrines()) {
            if (s.sealed() || p.position().distanceToSqr(Vec3.atCenterOf(s.at)) > 3.5 * 3.5) continue;
            hint(p, wants(s, p.getMainHandItem()));
            return;
        }
    }

    private static void altarStates(ServerPlayer p, ServerLevel mem) {
        OrbTier holding = p.getMainHandItem().getItem() instanceof MemoryOrb o ? o.tier : null;
        for (Shrine s : shrines()) {
            if (s.sealed()) continue;
            double x = s.at.getX() + 0.5, y = s.at.getY() + 1.1, z = s.at.getZ() + 0.5;
            if (Records.of(p.server, p.getUUID(), ascended(s.boss)).wins > 0) mem.sendParticles(p, ParticleTypes.WITCH, true, x, y, z, 2, 0.25, 0.3, 0.25, 0.01);
            else if (Records.of(p.server, p.getUUID(), s.boss).wins > 0) mem.sendParticles(p, ParticleTypes.SOUL_FIRE_FLAME, true, x, y, z, 2, 0.25, 0.3, 0.25, 0.01);
            else {
                OrbTier need = need(s);
                boolean fits = holding != null && holding.ordinal() >= need.ordinal() && p.blockPosition().distSqr(s.at) <= 8 * 8;
                int c = need.color;
                var dust = new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f((c >> 16 & 255) / 255f, (c >> 8 & 255) / 255f, (c & 255) / 255f), fits ? 1.4f : 0.8f);
                mem.sendParticles(p, dust, true, x, y, z, fits ? 6 : 1, 0.2, 0.15, 0.2, 0);
            }
        }
    }

    /** Dev: lays an orb of {@code tier} on {@code s} and steps onto it (the fight begins). */
    public static void devStart(ServerPlayer p, Shrine s, OrbTier tier) {
        Visit v = VISITS.get(p.getUUID());
        if (v == null || v.fighting != null) return;
        unstake(p, v);
        stake(p, v, s, Orbs.stack(tier, false));
        fight(p, v, s);
    }

    /** Dev: the orb lying on an altar, or EMPTY. */
    public static ItemStack devStake(ServerPlayer p) {
        Visit v = VISITS.get(p.getUUID());
        return v == null ? ItemStack.EMPTY : v.stake;
    }

    /** Dev ({@code -Pautoshot=duel}): {@code boss} counted as beaten once. */
    public static void devWin(ServerPlayer p, ResourceLocation boss) {
        Records.of(p.server, p.getUUID(), boss).wins++;
        Records.changed(p.server);
    }

    /** Dev: the corner of {@code p}'s fight's arena, or null. */
    @Nullable
    public static BlockPos devArena(ServerPlayer p) {
        Visit v = VISITS.get(p.getUUID());
        return v == null ? null : v.arena;
    }

    /** How many times {@code p} has beaten {@code boss} (dev checks). */
    public static int wins(ServerPlayer p, ResourceLocation boss) {
        return Records.of(p.server, p.getUUID(), boss).wins;
    }

    // ---- small things ----

    static String time(long ticks) {
        long s = ticks / 20;
        return s / 60 + ":" + String.format(java.util.Locale.ROOT, "%02d", s % 60);
    }

    private static void title(ServerPlayer p, Component title, Component sub) {
        p.connection.send(new ClientboundSetTitlesAnimationPacket(10, 50, 20));
        p.connection.send(new ClientboundSetSubtitleTextPacket(sub));
        p.connection.send(new ClientboundSetTitleTextPacket(title));
    }

    /** The world's hall: placed once. */
    public static final class Placed extends SavedData {
        int version;

        static Placed load(CompoundTag t) {
            Placed p = new Placed();
            p.version = t.getInt("version");
            return p;
        }

        @Override
        public CompoundTag save(CompoundTag t) {
            t.putInt("version", version);
            return t;
        }
    }

    /** Each player's memory boss record: wins, tries, best time. Memory kills stay out of the boss ledger. */
    public static final class Records extends SavedData {
        public static final class Rec {
            public int wins, tries;
            long best;
        }

        final Map<UUID, Map<String, Rec>> players = new HashMap<>();
        final Map<UUID, Integer> souls = new HashMap<>();

        static Records get(MinecraftServer server) {
            return server.overworld().getDataStorage().computeIfAbsent(Records::load, Records::new, "groidcinematics_memory_records");
        }

        public static Rec of(MinecraftServer server, UUID player, ResourceLocation boss) {
            return get(server).players.computeIfAbsent(player, k -> new HashMap<>()).computeIfAbsent(boss.toString(), k -> new Rec());
        }

        static void changed(MinecraftServer server) {
            get(server).setDirty();
        }

        static Records load(CompoundTag t) {
            Records r = new Records();
            CompoundTag ps = t.getCompound("players");
            for (String k : ps.getAllKeys()) {
                Map<String, Rec> m = new HashMap<>();
                CompoundTag bs = ps.getCompound(k);
                for (String b : bs.getAllKeys()) {
                    CompoundTag c = bs.getCompound(b);
                    Rec rec = new Rec();
                    rec.wins = c.getInt("wins");
                    rec.tries = c.getInt("tries");
                    rec.best = c.getLong("best");
                    m.put(b, rec);
                }
                try {
                    r.players.put(UUID.fromString(k), m);
                } catch (IllegalArgumentException ignored) {}
            }
            CompoundTag sl = t.getCompound("souls");
            for (String k : sl.getAllKeys())
                try {
                    r.souls.put(UUID.fromString(k), sl.getInt(k));
                } catch (IllegalArgumentException ignored) {}
            return r;
        }

        @Override
        public CompoundTag save(CompoundTag t) {
            CompoundTag sl = new CompoundTag();
            souls.forEach((k, n) -> sl.putInt(k.toString(), n));
            t.put("souls", sl);
            CompoundTag ps = new CompoundTag();
            players.forEach((k, m) -> {
                CompoundTag bs = new CompoundTag();
                m.forEach((b, rec) -> {
                    CompoundTag c = new CompoundTag();
                    c.putInt("wins", rec.wins);
                    c.putInt("tries", rec.tries);
                    c.putLong("best", rec.best);
                    bs.put(b, c);
                });
                ps.put(k.toString(), bs);
            });
            t.put("players", ps);
            return t;
        }
    }
}
