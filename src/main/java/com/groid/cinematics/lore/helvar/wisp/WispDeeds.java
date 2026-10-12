package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.List;

/**
 * What the Wisp remembers happening in particular places: the notable fights it watched there, the times its player fell, and the odd lucky find. Kept on
 * the player ({@code GroidWispDeeds}), each with a plain name for where it happened ("home", the biome) and the spot itself, so the same memory does not fire
 * in another Deep Dark a thousand blocks away. Walking back into a place it has a memory of, it may bring it up ({@code deed_here_*}). And when two wisps
 * meet, one may brag about what its own human did, or sneer at what the other's did ({@code ban_brag_*}, {@code ban_trash_*}) through {@link WispBanter}.
 */
final class WispDeeds {
    private WispDeeds() {}

    private static final String KEY = "GroidWispDeeds", CHECK = "GroidWispDeedCheck", GAP_AT = "GroidWispDeedGap";
    private static final int MAX = 24, NEAR = 80, HOME_NEAR = 48;
    private static final long AGAIN = 20L * 60 * 90, GAP = 20L * 60 * 3;

    private record Deed(String zone, String kind, String detail, String dim, int x, int y, int z, long at, long said) {}

    private static List<Deed> load(ServerPlayer p) {
        List<Deed> out = new ArrayList<>();
        for (Tag t : p.getPersistentData().getList(KEY, Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            out.add(new Deed(c.getString("Zone"), c.getString("Kind"), c.getString("Detail"), c.getString("Dim"), c.getInt("X"), c.getInt("Y"), c.getInt("Z"), c.getLong("At"), c.getLong("Said")));
        }
        return out;
    }

    private static void save(ServerPlayer p, List<Deed> l) {
        ListTag t = new ListTag();
        for (Deed d : l) {
            CompoundTag c = new CompoundTag();
            c.putString("Zone", d.zone);
            c.putString("Kind", d.kind);
            c.putString("Detail", d.detail);
            c.putString("Dim", d.dim);
            c.putInt("X", d.x);
            c.putInt("Y", d.y);
            c.putInt("Z", d.z);
            c.putLong("At", d.at);
            c.putLong("Said", d.said);
            t.add(c);
        }
        p.getPersistentData().put(KEY, t);
    }

    /** What to call the place they are standing in: "home", the biome ("the Deep Dark"), or "the wild". */
    private static String zone(ServerLevel level, ServerPlayer p, BlockPos at) {
        BlockPos home = WispPlaces.home(p);
        if (home != null && level.dimension() == p.level().dimension()) {
            double dx = at.getX() - home.getX(), dz = at.getZ() - home.getZ();
            if (dx * dx + dz * dz <= (double) HOME_NEAR * HOME_NEAR) return "home";
        }
        var biome = level.getBiome(at).unwrapKey().map(k -> k.location()).orElse(null);
        if (biome != null) {
            String key = "biome." + biome.getNamespace() + "." + biome.getPath();
            String name = net.minecraft.network.chat.Component.translatable(key).getString();
            String label = name.equals(key) ? biome.getPath().replace('_', ' ') : name;
            return label.regionMatches(true, 0, "the ", 0, 4) ? label : "the " + label;
        }
        return "the wild";
    }

    /** Remember something that happened here, replacing an older memory of the same thing in the same place. */
    static void record(ServerPlayer p, String kind, String detail, BlockPos at) {
        if (!(p.level() instanceof ServerLevel level) || detail == null || detail.isBlank()) return;
        String zone = zone(level, p, at);
        List<Deed> l = load(p);
        l.removeIf(d -> d.kind.equals(kind) && d.detail.equalsIgnoreCase(detail) && d.zone.equals(zone) && d.dim.equals(level.dimension().location().toString()));
        l.add(new Deed(zone, kind, detail, level.dimension().location().toString(), at.getX(), at.getY(), at.getZ(), level.getGameTime(), 0));
        while (l.size() > MAX) l.remove(0);
        save(p, l);
    }

    /** A fight just ended (a boss is remembered elsewhere): the foe, and how tough a scrap it was. */
    static void fought(ServerPlayer p, String foe, double foeHp, double minFrac, double taken, long secs) {
        if (foe == null || foe.isBlank()) return;
        if (foeHp >= 30 || secs >= 45) record(p, "slay", foe, p.blockPosition());
        else if (minFrac <= 0.15 && taken > 0) record(p, "close", foe, p.blockPosition());
    }

    // ---------------------------------------------------------------- bringing it up

    /** Every three seconds per player: back in a place it has a memory of, after being away from it a while? */
    static void tick(ServerLevel level, ServerPlayer p) {
        long now = level.getGameTime();
        CompoundTag d = p.getPersistentData();
        if (now < d.getLong(CHECK)) return;
        d.putLong(CHECK, now + 60);
        if (WispFights.inFight(p, now)) return;
        String dim = level.dimension().location().toString();
        List<Deed> l = load(p);
        Deed hit = null;
        for (Deed deed : l) {
            if (!deed.dim.equals(dim) || now - deed.said < AGAIN) continue;
            double dx = deed.x - p.getX(), dy = deed.y - p.getY(), dz = deed.z - p.getZ();
            if (dx * dx + dy * dy + dz * dz > (double) NEAR * NEAR) continue;
            if (hit == null || deed.at > hit.at) hit = deed;
        }
        if (hit == null || now - d.getLong(GAP_AT) < GAP) return;
        String id = hit.kind.equals("death") ? "deed_here_death" : hit.kind.equals("close") ? "deed_here_close" : hit.kind.equals("find") ? "deed_here_find" : "deed_here_slay";
        String line = WispLines.say(p, id, "fact", hit.detail, "zone", hit.zone);
        if (line == null || !Wisps.remarkAs(WispBrain.CHATTER, p, 0.5, 30, line)) return;
        d.putLong(GAP_AT, now);
        List<Deed> nl = new ArrayList<>();
        for (Deed deed : l) nl.add(deed == hit ? new Deed(deed.zone, deed.kind, deed.detail, deed.dim, deed.x, deed.y, deed.z, deed.at, now) : deed);
        save(p, nl);
    }

    // ---------------------------------------------------------------- gossip

    private static final String ME = "@@ME@@", YOU = "@@YOU@@";

    private static Deed pick(ServerPlayer p, RandomSource r, String... kinds) {
        List<Deed> out = new ArrayList<>();
        for (Deed d : load(p)) for (String k : kinds) if (d.kind.equals(k)) {
            out.add(d);
            break;
        }
        return out.isEmpty() ? null : out.get(r.nextInt(out.size()));
    }

    /** The exchange, with the bragging or sneering wisp speaking first, or null. */
    record Out(String[] script, boolean swap) {}

    static Out script(ServerLevel level, ServerPlayer pa, ServerPlayer pb) {
        if (pa == pb) return null;
        var r = level.random;
        boolean tellerIsA = r.nextBoolean();
        ServerPlayer teller = tellerIsA ? pa : pb, other = tellerIsA ? pb : pa;
        boolean swap = !tellerIsA;
        Deed slay = pick(teller, r, "slay"), find = pick(teller, r, "find");
        Deed fell = pick(other, r, "death", "close");
        if (fell != null && (slay == null && find == null || r.nextInt(3) == 0)) {
            String[] s = pick(level, "ban_trash_fall", "fact", fell.detail, "zone", fell.zone);
            if (s != null) return new Out(s, swap);
        }
        Deed proud = slay != null && (find == null || r.nextBoolean()) ? slay : find;
        if (proud != null) {
            String[] s = pick(level, proud.kind.equals("slay") ? "ban_brag_slay" : "ban_brag_find", "fact", proud.detail, "zone", proud.zone);
            if (s != null) return new Out(s, swap);
        }
        return null;
    }

    /** The turns of an exchange. {@code {me}}/{@code {you}} are shielded from {@link WispLines}'s defaults (which would turn {@code {you}} into "someone") and left for {@link WispBanter} to fill per turn. */
    private static String[] pick(ServerLevel level, String id, String... vars) {
        String[] v = java.util.Arrays.copyOf(vars, vars.length + 4);
        v[vars.length] = "me";
        v[vars.length + 1] = ME;
        v[vars.length + 2] = "you";
        v[vars.length + 3] = YOU;
        String line = WispLines.pick(id, 0, level.random, v);
        return line == null ? null : line.replace(ME, "{me}").replace(YOU, "{you}").split(" \\|\\| ");
    }
}
