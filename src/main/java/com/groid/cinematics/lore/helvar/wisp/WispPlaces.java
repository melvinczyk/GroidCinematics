package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;

/**
 * Places it remembers on its own, and what happened there. Their <b>home</b> is where their chores happen most (the busiest {@link WispRoutine} spot,
 * three or more), else their bed; where they <b>beat a boss</b> is kept too. Coming back to one after a while away, it says so: "Home sweet home",
 * "This is where you beat the Wither". At most one such remark every few minutes, and for each place not again for a couple of hours.
 */
final class WispPlaces {
    private WispPlaces() {}

    private static final String KEY = "GroidWispPlaces", AWAY = "GroidWispPlaceAway", CHECK = "GroidWispPlaceCheck", SAID = "GroidWispPlaceSaid";
    private static final int MAX = 12, NEAR = 20, FAR = 64;
    private static final long AGAIN = 20L * 60 * 120, GAP = 20L * 60 * 5;

    private record Place(String kind, String name, String dim, int x, int y, int z, long said) {}

    private static List<Place> load(ServerPlayer p) {
        List<Place> out = new ArrayList<>();
        for (Tag t : p.getPersistentData().getList(KEY, Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            out.add(new Place(c.getString("K"), c.getString("N"), c.getString("D"), c.getInt("X"), c.getInt("Y"), c.getInt("Z"), c.getLong("S")));
        }
        return out;
    }

    private static void save(ServerPlayer p, List<Place> l) {
        ListTag t = new ListTag();
        for (Place pl : l) {
            CompoundTag c = new CompoundTag();
            c.putString("K", pl.kind);
            c.putString("N", pl.name);
            c.putString("D", pl.dim);
            c.putInt("X", pl.x);
            c.putInt("Y", pl.y);
            c.putInt("Z", pl.z);
            c.putLong("S", pl.said);
            t.add(c);
        }
        p.getPersistentData().put(KEY, t);
    }

    /** A boss fell here. */
    static void boss(ServerPlayer p, String name, BlockPos at) {
        List<Place> l = load(p);
        l.removeIf(pl -> pl.kind.equals("boss") && pl.name.equals(name));
        l.add(new Place("boss", name, p.level().dimension().location().toString(), at.getX(), at.getY(), at.getZ(), p.level().getGameTime()));
        while (l.size() > MAX) l.remove(0);
        save(p, l);
    }

    /** Where home is: the busiest chore spot (3+), else their bed; null if neither. */
    static BlockPos home(ServerPlayer p) {
        BlockPos spot = WispRoutine.busiest(p);
        if (spot != null) return spot;
        return p.getRespawnDimension() == p.level().dimension() ? p.getRespawnPosition() : null;
    }

    /** Every couple of seconds per player: back at a place it remembers, after being away? */
    static void tick(ServerLevel level, ServerPlayer p) {
        long now = level.getGameTime();
        CompoundTag d = p.getPersistentData();
        if (now < d.getLong(CHECK)) return;
        d.putLong(CHECK, now + 60);
        String dim = level.dimension().location().toString();
        List<Place> l = load(p);
        BlockPos home = home(p);
        boolean nearAny = false, farFromAll = true;
        Place hit = null;
        if (home != null) {
            double dh = p.distanceToSqr(home.getX() + 0.5, home.getY(), home.getZ() + 0.5);
            if (dh <= NEAR * NEAR) {
                nearAny = true;
                hit = new Place("home", "home", dim, home.getX(), home.getY(), home.getZ(), d.getLong(SAID + "home"));
            }
            farFromAll &= dh > FAR * FAR;
        }
        for (Place pl : l) {
            if (!pl.dim.equals(dim)) continue;
            double dp = p.distanceToSqr(pl.x + 0.5, pl.y, pl.z + 0.5);
            if (dp <= NEAR * NEAR) {
                nearAny = true;
                if (hit == null) hit = pl;
            }
            farFromAll &= dp > FAR * FAR;
        }
        if (farFromAll) {                                                                   // away from everything it knows: coming back will count
            if (d.getLong(AWAY) == 0) d.putLong(AWAY, now);
            return;
        }
        long away = d.getLong(AWAY);
        if (!nearAny || hit == null || away == 0 || now - away < 20L * 60 * 3) return;
        d.putLong(AWAY, 0);
        if (now - hit.said < AGAIN || now - d.getLong(SAID) < GAP || WispFights.inFight(p, now)) return;
        String line = hit.kind.equals("home") ? WispLines.say(p, "place_home") : WispLines.say(p, "place_boss", "boss", hit.name);
        if (line == null || !Wisps.remarkAs(WispBrain.CHATTER, p, 0.6, 30, line)) return;
        d.putLong(SAID, now);
        if (hit.kind.equals("home")) d.putLong(SAID + "home", now);
        else {
            Place h = hit;
            l.replaceAll(pl -> pl == h ? new Place(pl.kind, pl.name, pl.dim, pl.x, pl.y, pl.z, now) : pl);
            save(p, l);
        }
    }
}
