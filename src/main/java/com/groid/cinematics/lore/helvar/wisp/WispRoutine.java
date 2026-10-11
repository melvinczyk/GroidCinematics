package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Chores it learns. Every time it sorts their inventory, sorts a chest or puts their things away and it works, it remembers roughly where (a spot: the
 * middle of the places it did it, within 16 blocks of each other). Once a spot has seen the same chore {@link #LEARNED} times, coming back to it is enough:
 * when they walk up and there is something to do, it asks ("Sort your stuff?"), and a yes does it. A no puts that spot to sleep for a while; three noes in
 * a row and it stops offering there. It only ever asks; it never moves their things on its own.
 */
final class WispRoutine {
    private WispRoutine() {}

    enum Chore {SORT_INV, SORT_CHEST, STASH}

    private static final String SPOTS = "GroidWispRoutine", PENDING = "GroidWispRoutinePend", PENDING_AT = "GroidWispRoutinePendAt", CHECK = "GroidWispRoutineCheck";
    /** Times a chore has worked at a spot before it is offered there. */
    static final int LEARNED = 3;
    private static final int MAX_SPOTS = 8, RADIUS = 16, NEAR = 10, AWAY = 24;
    /** Between offers at one spot (game ticks), after a no, and how long a question stands. */
    private static final long GAP = 20L * 60 * 15, SNOOZE = 20L * 60 * 60 * 2, ANSWER = 20L * 60;

    private record Spot(Chore chore, String dim, double x, double y, double z, int done, int noes, long next, boolean left) {
        double dist2(ServerPlayer p) {
            return p.distanceToSqr(x, y, z);
        }

        CompoundTag save() {
            CompoundTag t = new CompoundTag();
            t.putString("C", chore.name());
            t.putString("D", dim);
            t.putDouble("X", x);
            t.putDouble("Y", y);
            t.putDouble("Z", z);
            t.putInt("N", done);
            t.putInt("No", noes);
            t.putLong("Next", next);
            t.putBoolean("Left", left);
            return t;
        }

        static Spot load(CompoundTag t) {
            try {
                return new Spot(Chore.valueOf(t.getString("C")), t.getString("D"), t.getDouble("X"), t.getDouble("Y"), t.getDouble("Z"), t.getInt("N"), t.getInt("No"), t.getLong("Next"), t.getBoolean("Left"));
            } catch (IllegalArgumentException e) {
                return null;
            }
        }
    }

    private static List<Spot> spots(ServerPlayer p) {
        List<Spot> out = new ArrayList<>();
        for (Tag t : p.getPersistentData().getList(SPOTS, Tag.TAG_COMPOUND)) {
            Spot s = Spot.load((CompoundTag) t);
            if (s != null) out.add(s);
        }
        return out;
    }

    private static void save(ServerPlayer p, List<Spot> spots) {
        ListTag l = new ListTag();
        for (Spot s : spots) l.add(s.save());
        p.getPersistentData().put(SPOTS, l);
    }

    private static String dim(ServerPlayer p) {
        return p.level().dimension().location().toString();
    }

    /** A chore worked at {@code at}: the spot near it learns it once more (or a new spot starts). */
    static void done(ServerPlayer p, Chore chore, BlockPos at) {
        List<Spot> spots = spots(p);
        String d = dim(p);
        for (int i = 0; i < spots.size(); i++) {
            Spot s = spots.get(i);
            if (s.chore != chore || !s.dim.equals(d) || at.distToCenterSqr(s.x, s.y, s.z) > RADIUS * RADIUS) continue;
            int n = s.done + 1;
            double k = 1.0 / Math.min(n, 6);                                                  // the middle drifts toward where it is done now, a little
            spots.set(i, new Spot(chore, d, s.x + (at.getX() + 0.5 - s.x) * k, s.y + (at.getY() - s.y) * k, s.z + (at.getZ() + 0.5 - s.z) * k, n, 0, s.next, false));
            if (n == LEARNED) {
                Wisp w = Wisps.existing((ServerLevel) p.level(), p);
                String line = WispLines.say(p, "routine_learned", "chore", label(chore));
                if (w != null && line != null) w.tell(line, false);
            }
            save(p, spots);
            return;
        }
        if (spots.size() >= MAX_SPOTS) {                                                       // the least-used goes
            Spot least = spots.get(0);
            for (Spot s : spots) if (s.done < least.done) least = s;
            spots.remove(least);
        }
        spots.add(new Spot(chore, d, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 1, 0, 0, false));
        save(p, spots);
    }

    /** The spot where most chores have worked (three or more), or null: as good a guess at their base as any. */
    static BlockPos busiest(ServerPlayer p) {
        String d = dim(p);
        Spot best = null;
        int bestN = 0;
        for (Spot s : spots(p)) {
            if (!s.dim.equals(d)) continue;
            int n = 0;
            for (Spot o : spots(p)) if (o.dim.equals(d) && (o.x - s.x) * (o.x - s.x) + (o.z - s.z) * (o.z - s.z) <= RADIUS * RADIUS) n += o.done;
            if (n > bestN) {
                bestN = n;
                best = s;
            }
        }
        return best == null || bestN < LEARNED ? null : BlockPos.containing(best.x, best.y, best.z);
    }

    static String label(Chore c) {
        return switch (c) {
            case SORT_INV -> "sort your inventory";
            case SORT_CHEST -> "sort your chests";
            case STASH -> "put your things away";
        };
    }

    /** Every couple of seconds per player: walked back to a learned spot, with something to do there? It asks. */
    static void tick(ServerLevel level, ServerPlayer p) {
        long now = level.getGameTime();
        CompoundTag d = p.getPersistentData();
        if (now < d.getLong(CHECK)) return;
        d.putLong(CHECK, now + 60);
        List<Spot> spots = spots(p);
        if (spots.isEmpty()) return;
        boolean changed = false;
        String here = dim(p);
        Spot offer = null;
        int at = -1;
        for (int i = 0; i < spots.size(); i++) {
            Spot s = spots.get(i);
            boolean far = !s.dim.equals(here) || s.dist2(p) > AWAY * AWAY;
            if (far && !s.left) {                                                              // they went away: coming back counts as arriving
                spots.set(i, s = new Spot(s.chore, s.dim, s.x, s.y, s.z, s.done, s.noes, s.next, true));
                changed = true;
            }
            if (offer == null && s.left && s.done >= LEARNED && s.noes < 3 && s.dim.equals(here) && s.dist2(p) <= NEAR * NEAR && now >= s.next) {
                offer = s;
                at = i;
            }
        }
        if (changed) save(p, spots);
        if (offer == null || p.getHealth() < p.getMaxHealth() * 0.5F || WispFights.inFight(p, now) || WispMoods.silent(p)) return;
        if (!d.getString(PENDING).isEmpty() && now - d.getLong(PENDING_AT) < ANSWER) return;
        Spot s = offer;
        if (!worth(level, p, s.chore)) {                                                       // nothing to do here this time: no need to ask
            spots.set(at, new Spot(s.chore, s.dim, s.x, s.y, s.z, s.done, s.noes, s.next, false));
            save(p, spots);
            return;
        }
        Wisps.Mood mood = Wisps.mood(p);
        if (mood == Wisps.Mood.OFF || mood == Wisps.Mood.QUIET || Wisps.away(p, now)) return;
        Wisp w = Wisps.existing(level, p);
        if (w == null) w = Wisps.attend(p);
        if (w == null || w.busy() && !w.sweeping() || !w.idleQuiet()) return;
        String ask = WispLines.say(p, "routine_offer_" + s.chore.name().toLowerCase(java.util.Locale.ROOT));
        if (ask == null) ask = "Want me to " + label(s.chore) + "?";
        w.tell(ask, false);
        spots.set(at, new Spot(s.chore, s.dim, s.x, s.y, s.z, s.done, s.noes, now + GAP, false));
        save(p, spots);
        d.putString(PENDING, s.chore.name() + "|" + at);
        d.putLong(PENDING_AT, now);
    }

    /** Would the chore change anything now? (Asking to tidy what is tidy is just noise.) */
    private static boolean worth(ServerLevel level, ServerPlayer p, Chore c) {
        var inv = p.getInventory();
        switch (c) {
            case SORT_INV -> {
                List<ItemStack> before = new ArrayList<>();
                for (int i = 9; i < 36; i++) before.add(inv.getItem(i));
                List<ItemStack> after = WispSort.tidy(before);
                int diff = 0;
                for (int i = 0; i < 27; i++) if (!ItemStack.matches(before.get(i), i < after.size() ? after.get(i) : ItemStack.EMPTY)) diff++;
                return diff >= 4;
            }
            case STASH -> {
                int full = 0;
                for (int i = 9; i < 36; i++) if (!inv.getItem(i).isEmpty()) full++;
                return full >= 12 && WispStash.check(level, p) == null;
            }
            default -> {
                var be = WispSort.target(level, p);
                var h = be == null ? null : WispItems.handler(be);
                if (h == null) return false;
                List<ItemStack> before = new ArrayList<>();
                for (int i = 0; i < h.getSlots(); i++) before.add(h.getStackInSlot(i));
                List<ItemStack> after = WispSort.tidy(before);
                int diff = 0;
                for (int i = 0; i < h.getSlots(); i++) if (!ItemStack.matches(before.get(i), i < after.size() ? after.get(i) : ItemStack.EMPTY)) diff++;
                return diff >= 4;
            }
        }
    }

    /** Is it waiting on a yes or no to one of its offers? (Then an unnamed "yes" is for it.) */
    static boolean pending(ServerPlayer p, long now) {
        CompoundTag d = p.getPersistentData();
        return !d.getString(PENDING).isEmpty() && now - d.getLong(PENDING_AT) <= ANSWER;
    }

    /** A yes or no to its offer: does the chore (or snoozes the spot); null if nothing was offered. */
    static List<String> answer(ServerLevel level, ServerPlayer p, Wisp w, boolean yes) {
        CompoundTag d = p.getPersistentData();
        if (!pending(p, level.getGameTime())) return null;
        String[] f = d.getString(PENDING).split("\\|");
        d.remove(PENDING);
        Chore c;
        int at;
        try {
            c = Chore.valueOf(f[0]);
            at = Integer.parseInt(f[1]);
        } catch (RuntimeException e) {
            return null;
        }
        List<Spot> spots = spots(p);
        if (!yes) {
            if (at >= 0 && at < spots.size()) {
                Spot s = spots.get(at);
                spots.set(at, new Spot(s.chore, s.dim, s.x, s.y, s.z, s.done, s.noes + 1, level.getGameTime() + SNOOZE, false));
                save(p, spots);
                if (s.noes + 1 >= 3) return WispMind.L(WispLines.say(p, "routine_stop"));
            }
            return WispMind.L(WispLines.say(p, "routine_no"));
        }
        return switch (c) {
            case SORT_INV -> WispSort.inventory(level, p, w);
            case SORT_CHEST -> WispSort.chest(level, p, w);
            case STASH -> {
                String why = WispStash.check(level, p);
                if (why != null) yield WispMind.L(why);
                w.stash();
                yield WispMind.L(WispLines.say(p, "routine_yes_stash"));
            }
        };
    }
}
