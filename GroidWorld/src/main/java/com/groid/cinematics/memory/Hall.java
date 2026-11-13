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
 * Tiers open in order: all of the tier below beaten. The hall is one shared structure ({@code memory/hall}), placed once; the fights are on run plots.
 */
public final class Hall {
    /** The hall structure's corner in the memory dimension: clear of the run plots (they reach z 2304 + 384). */
    static final BlockPos ORIGIN = new BlockPos(-58, 40, 4600);
    private static final int FIGHT_LIMIT = 20 * 60 * 15, CONFIRM_TICKS = 100;
    static final String LABEL_TAG = "groid.hall";
    private static final String[] TIERS = {"I", "II", "III", "IV", "W"};

    /** A boss's shrine: {@code at} is where the player stands to use it (its lodestone), structure-relative in the file. */
    public record Shrine(String tier, @Nullable ResourceLocation boss, String name, BlockPos at, String summon) {
        boolean sealed() {
            return boss == null || !ForgeRegistries.ENTITY_TYPES.containsKey(boss);
        }

        int rank() {
            return Math.max(0, java.util.Arrays.asList(TIERS).indexOf(tier));
        }
    }

    private static final class Visit {
        final UUID player;
        OrbTier credit;                     // the orb that opened the hall, unspent; null once spent
        final boolean unquiet;
        @Nullable Shrine fighting, pending;
        long pendingAt, leaveAt = -1, start;
        OrbTier paid;
        boolean paidFromCredit;
        int slot = -1, gone;
        BlockPos arena;
        UUID boss;

        Visit(UUID player, OrbTier credit, boolean unquiet) {
            this.player = player;
            this.credit = credit;
            this.unquiet = unquiet;
        }
    }

    private static final Map<UUID, Visit> VISITS = new HashMap<>();
    private static List<Shrine> shrines;
    private static BlockPos flame;
    private static int clock;

    private Hall() {}

    // ---- the data ----

    private static void data() {
        if (shrines != null) return;
        shrines = new ArrayList<>();
        flame = ORIGIN;
        try (var in = Hall.class.getResourceAsStream("/data/groidcinematics/memory/hall.json")) {
            JsonObject o = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            flame = rel(o.getAsJsonArray("flame"));
            for (var e : o.getAsJsonArray("shrines")) {
                JsonObject s = e.getAsJsonObject();
                String boss = s.get("boss").getAsString();
                shrines.add(new Shrine(s.get("tier").getAsString(), boss.isEmpty() ? null : new ResourceLocation(boss), s.get("name").getAsString(), rel(s.getAsJsonArray("pos")),
                        s.has("summon") ? s.get("summon").getAsString() : ""));
            }
        } catch (Exception ex) {
            GroidCinematics.LOG.error("[hall] cannot read memory/hall.json", ex);
        }
    }

    private static BlockPos rel(com.google.gson.JsonArray a) {
        return ORIGIN.offset(a.get(0).getAsInt(), a.get(1).getAsInt(), a.get(2).getAsInt());
    }

    public static List<Shrine> shrines() {
        data();
        return shrines;
    }

    public static BlockPos flame() {
        data();
        return flame;
    }

    // ---- placing the hall ----

    /** Places the hall once per world (and its labels). */
    static void ensure(ServerLevel mem) {
        data();
        Placed st = mem.getDataStorage().computeIfAbsent(Placed::load, Placed::new, "groidcinematics_memory_hall");
        if (st.version >= 1) return;
        var template = mem.getStructureManager().get(GroidCinematics.id("memory/hall"));
        if (template.isEmpty()) {
            GroidCinematics.LOG.error("[hall] the structure memory/hall is missing");
            return;
        }
        template.get().placeInWorld(mem, ORIGIN, ORIGIN, new StructurePlaceSettings(), mem.random, 2);
        for (Entity e : mem.getEntities((Entity) null, new AABB(ORIGIN).inflate(200), e -> e.getTags().contains(LABEL_TAG))) e.discard();
        for (Shrine s : shrines) label(mem, s);
        st.version = 1;
        st.setDirty();
        GroidCinematics.LOG.info("[hall] the Memory Hall is placed at {}", ORIGIN);
    }

    private static void label(ServerLevel mem, Shrine s) {
        int color = switch (s.tier) {
            case "I" -> 0x9FC5E8;
            case "II" -> 0x7FD08A;
            case "III" -> 0xC39BD3;
            case "IV" -> 0xF2C14E;
            case "W" -> 0xE06666;
            default -> 0x888888;
        };
        Component text = Component.literal(s.name).withStyle(st -> st.withColor(color).withBold(true))
                .append(Component.literal("\n" + (s.sealed() ? "Sealed: still forming" : s.tier.equals("W") ? "World memory" : "Tier " + s.tier)).withStyle(ChatFormatting.GRAY));
        CompoundTag t = new CompoundTag();
        t.putString("id", "minecraft:text_display");
        t.putString("text", Component.Serializer.toJson(text));
        t.putString("billboard", "center");
        t.putInt("background", 0x66000000);
        t.putInt("line_width", 200);
        EntityType.create(t, mem).ifPresent(e -> {
            e.setPos(s.at.getX() + 0.5, s.at.getY() + 1.6, s.at.getZ() + 0.5);
            e.addTag(LABEL_TAG);
            mem.addFreshEntity(e);
        });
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
        VISITS.put(p.getUUID(), new Visit(p.getUUID(), tier, unquiet));
        toFlame(p, mem);
        title(p, Component.literal("The Memory Hall").withStyle(ChatFormatting.GOLD), Component.literal("Choose a memory at its shrine").withStyle(ChatFormatting.GRAY));
        mem.playSound(null, p.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.8f, 0.7f);
        return true;
    }

    private static void toFlame(ServerPlayer p, ServerLevel mem) {
        BlockPos f = flame();
        p.teleportTo(mem, f.getX() + 0.5, f.getY(), f.getZ() + 3.5, 180f, 10f);
        p.fallDistance = 0;
    }

    /** Leaves the hall: where they stood, the orb back if it was never spent. */
    static void leave(ServerPlayer p) {
        Visit v = VISITS.remove(p.getUUID());
        if (v == null) return;
        if (v.fighting != null) endFight(p, v);
        Duel.end(p);
        CompoundTag j = Journal.restore(p);
        if (j == null) return;
        if (v.credit != null && j.getBoolean("refund")) giveOrb(p, Orbs.refund(j, v.credit, v.unquiet));
        ServerLevel to = p.server.getLevel(Journal.dim(j));
        if (to == null) to = p.server.overworld();
        p.teleportTo(to, j.getDouble("x"), j.getDouble("y"), j.getDouble("z"), j.getFloat("yRot"), j.getFloat("xRot"));
    }

    static void loggedOut(ServerPlayer p) {
        Visit v = VISITS.remove(p.getUUID());
        if (v != null && v.fighting != null) endFight(p, v);
        Duel.end(p);
        // the journal stays: at the next login MemoryRealm.loggedIn takes them back where they stood (with the orb, if it was never spent)
    }

    // ---- the shrines and the Flame ----

    /** A right-click on a block in the hall: a shrine's stone or the Flame. True when it was one. */
    public static boolean use(ServerPlayer p, BlockPos pos) {
        Visit v = VISITS.get(p.getUUID());
        if (v == null || v.fighting != null) return false;
        long now = p.server.overworld().getGameTime();
        if (pos.equals(flame())) {
            if (v.leaveAt > 0 && now - v.leaveAt < CONFIRM_TICKS) {
                leave(p);
                return true;
            }
            v.leaveAt = now;
            p.heal(p.getMaxHealth());
            p.displayClientMessage(Component.literal("Rested. Use the Flame again to leave the hall.").withStyle(ChatFormatting.GOLD), true);
            return true;
        }
        for (Shrine s : shrines()) {
            if (!s.at.equals(pos)) continue;
            choose(p, v, s, now);
            return true;
        }
        return false;
    }

    private static void choose(ServerPlayer p, Visit v, Shrine s, long now) {
        if (s.sealed()) {
            p.displayClientMessage(Component.literal(s.name + ": this memory is still forming.").withStyle(ChatFormatting.DARK_GRAY), true);
            return;
        }
        Records.Rec r = Records.of(p.server, p.getUUID(), s.boss);
        String missing = locked(p, s);
        if (missing != null) {
            p.displayClientMessage(Component.literal("Sealed: beat " + missing + " first.").withStyle(ChatFormatting.RED), true);
            return;
        }
        OrbTier need = need(s);
        if (v.pending != s || now - v.pendingAt > CONFIRM_TICKS) {
            v.pending = s;
            v.pendingAt = now;
            String rec = r.wins > 0 ? "Best " + time(r.best) + ", " + r.wins + " won of " + r.tries : r.tries > 0 ? r.tries + " tries, not yet won" : "Never faced";
            boolean credit = v.credit != null && v.credit.ordinal() >= need.ordinal();
            p.displayClientMessage(Component.literal(s.name + " · " + (s.tier.equals("W") ? "World" : "Tier " + s.tier) + " · " + rec + " · costs "
                    + (credit ? "your orb" : "a " + need.id + " orb") + ". Use again to enter.").withStyle(ChatFormatting.GOLD), true);
            return;
        }
        v.pending = null;
        OrbTier paid = pay(p, v, need);
        if (paid == null) {
            p.displayClientMessage(Component.literal("You need " + (need == OrbTier.ARTIFACT ? "an " : "a ") + need.id + " orb (or higher) for this memory.").withStyle(ChatFormatting.RED), true);
            return;
        }
        fight(p, v, s, paid);
    }

    /** The orb a shrine's tier needs: Artifact for I and II, Heirloom for III, Esoteric for IV and the world memories. */
    static OrbTier need(Shrine s) {
        return s.rank() <= 1 ? OrbTier.ARTIFACT : s.rank() == 2 ? OrbTier.HEIRLOOM : OrbTier.ESOTERIC;
    }

    /** The tier still to beat before {@code s} opens, or null when it is open: every boss of the tier below, beaten once. */
    @Nullable
    static String locked(ServerPlayer p, Shrine s) {
        if (s.rank() == 0) return null;
        String below = TIERS[s.rank() - 1];
        List<String> left = new ArrayList<>();
        for (Shrine o : shrines())
            if (o.tier.equals(below) && !o.sealed() && Records.of(p.server, p.getUUID(), o.boss).wins == 0) left.add(o.name);
        return left.isEmpty() ? null : String.join(", ", left);
    }

    /** Spends the hall's own orb if it is enough, else an orb from the inventory (the lowest that is); the tier paid, or null. */
    @Nullable
    private static OrbTier pay(ServerPlayer p, Visit v, OrbTier need) {
        if (v.credit != null && v.credit.ordinal() >= need.ordinal()) {
            OrbTier t = v.credit;
            v.credit = null;
            v.paidFromCredit = true;
            Journal.settle(p);
            return t;
        }
        v.paidFromCredit = false;
        int best = -1;
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
            ItemStack s = p.getInventory().getItem(i);
            if (s.getItem() instanceof MemoryOrb o && o.tier.ordinal() >= need.ordinal()
                    && (best < 0 || o.tier.ordinal() < ((MemoryOrb) p.getInventory().getItem(best).getItem()).tier.ordinal())) best = i;
        }
        if (best < 0) return null;
        OrbTier t = ((MemoryOrb) p.getInventory().getItem(best).getItem()).tier;
        if (!p.getAbilities().instabuild) p.getInventory().getItem(best).shrink(1);
        return t;
    }

    private static void giveOrb(ServerPlayer p, ItemStack s) {
        if (!p.getInventory().add(s)) p.drop(s, false);
    }

    // ---- the fight ----

    private static void fight(ServerPlayer p, Visit v, Shrine s, OrbTier paid) {
        ServerLevel mem = p.server.getLevel(MemoryRealm.DIM);
        int slot = Plots.take();
        if (mem == null || slot < 0) {
            refund(p, v, paid);
            p.displayClientMessage(Component.literal("The memories are all taken. Try again in a moment."), true);
            return;
        }
        BlockPos o = Plots.origin(slot);
        boolean world = s.tier.equals("W");
        if (world) platform(mem, o, Blocks.DEEPSLATE_TILES.defaultBlockState());
        else Arena.build(mem, o);
        v.slot = slot;
        v.arena = o;
        p.teleportTo(mem, o.getX() + 0.5, o.getY() + 1, o.getZ() + (world ? 20 : Arena.R - 4) + 0.5, 180f, 0f);
        LivingEntity boss = summon(mem, s, o.offset(0, 1, world ? -20 : -8));
        if (boss == null) {
            GroidCinematics.LOG.warn("[hall] {} could not be summoned; the orb is given back", s.boss);
            clear(mem, v, world);
            refund(p, v, paid);
            toFlame(p, mem);
            p.displayClientMessage(Component.literal("This memory would not come. Your orb is kept."), true);
            return;
        }
        v.fighting = s;
        v.paid = paid;
        v.boss = boss.getUUID();
        v.start = p.server.overworld().getGameTime();
        v.gone = 0;
        if (boss instanceof Mob m) m.setTarget(p);
        Duel.begin(p, boss, 1, 1, 0);
        Records.of(p.server, p.getUUID(), s.boss).tries++;
        Records.changed(p.server);
        title(p, Component.literal(s.name).withStyle(ChatFormatting.DARK_RED), Component.literal("A memory, one on one").withStyle(ChatFormatting.GRAY));
        mem.playSound(null, p.blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 0.5f, 0.8f);
    }

    private static void refund(ServerPlayer p, Visit v, OrbTier paid) {
        if (v.paidFromCredit) {
            v.credit = paid;                                            // it was the hall's own orb: owed again
            Journal.unsettle(p);
        } else giveOrb(p, Orbs.stack(paid, false));
        v.paid = null;
    }

    /** Summons {@code s}'s boss at {@code at}: its own command when it has one (the ported bosses' set-up), else the entity alone. */
    @Nullable
    private static LivingEntity summon(ServerLevel mem, Shrine s, BlockPos at) {
        Vec3 c = Vec3.atBottomCenterOf(at);
        if (!s.summon.isEmpty()) {
            var src = mem.getServer().createCommandSourceStack().withLevel(mem).withPosition(c).withPermission(4).withSuppressedOutput();
            mem.getServer().getCommands().performPrefixedCommand(src, s.summon);
        } else {
            Entity e = ForgeRegistries.ENTITY_TYPES.getValue(s.boss).create(mem);
            if (e != null) {
                e.moveTo(c.x, c.y, c.z, 0f, 0f);
                if (e instanceof Mob m) m.finalizeSpawn(mem, mem.getCurrentDifficultyAt(at), net.minecraft.world.entity.MobSpawnType.EVENT, null, null);
                mem.addFreshEntity(e);
            }
        }
        LivingEntity best = null;
        for (LivingEntity e : mem.getEntitiesOfClass(LivingEntity.class, new AABB(at).inflate(64), e -> s.boss.equals(ForgeRegistries.ENTITY_TYPES.getKey(e.getType())) && !e.getTags().contains(MemoryRealm.TAG)))
            if (best == null || e.distanceToSqr(c) < best.distanceToSqr(c)) best = e;
        if (best != null) {
            best.addTag(MemoryRealm.TAG);
            if (best instanceof Mob m) m.setPersistenceRequired();
        }
        return best;
    }

    static void bossDied(Entity boss) {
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
        if (v.fighting != null) lost(p, v, "The memory fades.");
        else toFlame(p, p.serverLevel());
        return true;
    }

    private static void won(ServerPlayer p, Visit v) {
        Shrine s = v.fighting;
        long ticks = p.server.overworld().getGameTime() - v.start;
        Records.Rec r = Records.of(p.server, p.getUUID(), s.boss);
        boolean first = r.wins == 0;
        r.wins++;
        if (r.best <= 0 || ticks < r.best) r.best = ticks;
        Records.changed(p.server);
        for (ItemStack it : MemoryData.reward(v.paid, v.unquiet, p.getRandom())) giveOrb(p, it);
        endFight(p, v);
        title(p, Component.literal("Memory reclaimed").withStyle(ChatFormatting.GOLD), Component.literal(s.name + " · " + time(ticks) + (first ? " · first time" : "")).withStyle(ChatFormatting.GRAY));
        p.level().playSound(null, p.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 0.8f, 1f);
    }

    private static void lost(ServerPlayer p, Visit v, String why) {
        endFight(p, v);
        title(p, Component.literal(why).withStyle(ChatFormatting.DARK_RED), Component.literal("Rest at the Flame").withStyle(ChatFormatting.GRAY));
    }

    /** The fight is over: the clamp off, the boss and the arena gone, the player at the Flame, rested. */
    private static void endFight(ServerPlayer p, Visit v) {
        Duel.end(p);
        ServerLevel mem = p.server.getLevel(MemoryRealm.DIM);
        if (mem != null) {
            Entity b = v.boss == null ? null : mem.getEntity(v.boss);
            if (b != null) b.discard();
            clear(mem, v, v.fighting != null && v.fighting.tier.equals("W"));
            if (p.level() == mem || p.level().dimension().equals(MemoryRealm.DIM)) toFlame(p, mem);
        }
        p.heal(p.getMaxHealth());
        p.removeAllEffects();
        v.fighting = null;
        v.boss = null;
        v.paid = null;
    }

    private static void clear(ServerLevel mem, Visit v, boolean world) {
        if (v.arena != null) {
            for (Entity e : mem.getEntities((Entity) null, new AABB(v.arena).inflate(world ? 96 : 48), e -> !(e instanceof ServerPlayer))) e.discard();
            if (world) platform(mem, v.arena, Blocks.AIR.defaultBlockState());
            else Arena.clear(mem, v.arena);
        }
        if (v.slot >= 0) Plots.free(v.slot);
        v.slot = -1;
        v.arena = null;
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
        if (VISITS.isEmpty()) return;
        clock++;
        ServerLevel mem = server.getLevel(MemoryRealm.DIM);
        long now = server.overworld().getGameTime();
        for (Visit v : new ArrayList<>(VISITS.values())) {
            ServerPlayer p = server.getPlayerList().getPlayer(v.player);
            if (p == null || mem == null) continue;
            if (v.fighting != null) {
                Entity b = mem.getEntity(v.boss);
                v.gone = b == null || !b.isAlive() ? v.gone + 1 : 0;
                if (v.gone >= 60) won(p, v);                                // a death its event never showed: gone three seconds is a win
                else if (now - v.start > FIGHT_LIMIT) lost(p, v, "Time ran out.");
            } else if (clock % 40 == 0) {
                for (Shrine s : shrines())                                   // the shrines you have beaten burn for you
                    if (!s.sealed() && Records.of(server, p.getUUID(), s.boss).wins > 0)
                        mem.sendParticles(p, ParticleTypes.SOUL_FIRE_FLAME, true, s.at.getX() + 0.5, s.at.getY() + 1.1, s.at.getZ() + 0.5, 6, 0.25, 0.3, 0.25, 0.01);
                BlockPos f = flame();
                mem.sendParticles(ParticleTypes.SOUL, f.getX() + 0.5, f.getY() + 0.8, f.getZ() + 0.5, 2, 0.3, 0.4, 0.3, 0.01);
                if (p.getY() < ORIGIN.getY() - 20) toFlame(p, mem);           // fell off the cliff: the Flame takes you back
            }
        }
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
        static final class Rec {
            int wins, tries;
            long best;
        }

        final Map<UUID, Map<String, Rec>> players = new HashMap<>();

        static Records get(MinecraftServer server) {
            return server.overworld().getDataStorage().computeIfAbsent(Records::load, Records::new, "groidcinematics_memory_records");
        }

        static Rec of(MinecraftServer server, UUID player, ResourceLocation boss) {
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
            return r;
        }

        @Override
        public CompoundTag save(CompoundTag t) {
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
