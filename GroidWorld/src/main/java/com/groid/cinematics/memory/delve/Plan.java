package com.groid.cinematics.memory.delve;

import net.minecraft.util.RandomSource;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Which doors a delve offers after each room: three floors of {@link #ROOMS} rooms, the last a guardian (the final floor's a boss). The rules keep it
 * from repeating: no elite twice running or before the third room, no rest twice, a rest offered before every guardian, a shrine offered at least once a floor,
 * and the first room is always a fight. Pure logic: tested without a world.
 */
public final class Plan {
    public static final int FLOORS = 3, ROOMS = 6;

    /** A door: the room behind it, how it is bent, what it pays. */
    public record Offer(RoomKind kind, @Nullable Mutator mutator, Reward reward) {
        public String text() {
            StringBuilder s = new StringBuilder(kind.label);
            if (reward != Reward.NONE) s.append(" - ").append(reward.label);
            if (mutator != null) s.append("\n").append(mutator.label);
            return s.toString();
        }
    }

    private final RandomSource rnd;
    private RoomKind last = RoomKind.COMBAT;
    private int shrines, floorOf = -1;
    private boolean shrineOffered;

    public Plan(RandomSource rnd) {
        this.rnd = rnd;
    }

    /** The doors after the room before ({@code floor}, {@code room}); one door for a guardian or boss. */
    public List<Offer> offers(int floor, int room) {
        if (floor != floorOf) {
            floorOf = floor;
            shrines = 0;
            shrineOffered = false;
        }
        if (room == ROOMS - 1) return List.of(new Offer(floor == FLOORS - 1 ? RoomKind.BOSS : RoomKind.GUARDIAN, null, Reward.NONE));
        List<RoomKind> kinds = new ArrayList<>();
        if (room == 0) {
            kinds.add(RoomKind.COMBAT);
            kinds.add(rnd.nextInt(3) == 0 ? RoomKind.AMBUSH : RoomKind.COMBAT);
        } else {
            int want = rnd.nextInt(3) == 0 ? 3 : 2;
            if (room == ROOMS - 2) kinds.add(RoomKind.REST);
            else if (room >= 3 && !shrineOffered) kinds.add(RoomKind.BOON);
            for (int tries = 0; kinds.size() < want && tries < 20; tries++) {
                RoomKind k = roll(room);
                if (k == RoomKind.ELITE && (last == RoomKind.ELITE || kinds.contains(RoomKind.ELITE))) continue;
                if (!kinds.contains(k)) kinds.add(k);
            }
        }
        List<Offer> out = new ArrayList<>();
        Set<Reward> used = new LinkedHashSet<>();
        for (RoomKind k : kinds) {
            Reward r = reward(k);
            for (int i = 0; i < 6 && k == RoomKind.COMBAT && used.contains(r); i++) r = reward(k);
            used.add(r);
            if (k == RoomKind.BOON) shrineOffered = true;
            out.add(new Offer(k, mutator(k, room), r));
        }
        if (out.size() == 2 && out.get(0).kind() == RoomKind.COMBAT && out.get(1).kind() == RoomKind.COMBAT && out.get(0).reward() == out.get(1).reward())
            out.set(1, new Offer(RoomKind.COMBAT, out.get(1).mutator(), out.get(0).reward() == Reward.BOON ? Reward.FRAGMENTS : Reward.BOON));
        return out;
    }

    /** The player went through {@code o}'s door. */
    public void took(Offer o) {
        last = o.kind();
        if (o.kind() == RoomKind.BOON) shrines++;
    }

    private RoomKind roll(int room) {
        int[] w = {38, 12, room < 2 ? 0 : 12, shrines >= 2 ? 0 : 14, room < 2 ? 0 : 8, last == RoomKind.REST ? 0 : 8};
        RoomKind[] k = {RoomKind.COMBAT, RoomKind.AMBUSH, RoomKind.ELITE, RoomKind.BOON, RoomKind.CURSE, RoomKind.REST};
        int total = 0;
        for (int x : w) total += x;
        int r = rnd.nextInt(total);
        for (int i = 0; i < w.length; i++) if ((r -= w[i]) < 0) return k[i];
        return RoomKind.COMBAT;
    }

    private Reward reward(RoomKind k) {
        return switch (k) {
            case ELITE, GUARDIAN -> Reward.BOON_RARE;
            case AMBUSH -> rnd.nextBoolean() ? Reward.BOON_RARE : Reward.FRAGMENTS;
            case COMBAT -> {
                int r = rnd.nextInt(10);
                yield r < 4 ? Reward.BOON : r < 7 ? Reward.FRAGMENTS : r < 9 ? Reward.HEAL : Reward.VITALITY;
            }
            default -> Reward.NONE;
        };
    }

    @Nullable
    private Mutator mutator(RoomKind k, int room) {
        if (room == 0 || !k.fights) return null;
        double chance = k == RoomKind.ELITE ? 0.45 : k == RoomKind.AMBUSH ? 0.4 : 0.3;
        return rnd.nextDouble() < chance ? Mutator.values()[rnd.nextInt(Mutator.values().length)] : null;
    }
}
