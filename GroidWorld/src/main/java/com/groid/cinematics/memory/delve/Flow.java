package com.groid.cinematics.memory.delve;

import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * The shape of a walk through a floor (docs/delve/FLOW.md): what comes after what on the way to the end room, how long the ways between are, how much lies off to
 * the side. Each set has a {@link Style} (a Frozen floor is long halls, a Labyrinth branches and loops); each floor draws its own {@link Script} from it, so no
 * two floors go the same way. Pure logic, no world.
 */
public final class Flow {
    /** A main stop on the way: a landmark hall, a room that may be fought in, a quiet room, a miniboss's arena. */
    public enum Beat { HALL, ROOM, QUIET, ARENA }

    /**
     * A set's way of building floors. {@code linkMin}-{@code linkMax}: connectors between two stops. {@code branchShare}: of a floor's rooms, the part off the main
     * way. {@code branchLink}: connectors at most on a side path. {@code loops}: corridors that close a loop. {@code hallEvery}: a landmark every so many stops.
     */
    public record Style(int linkMin, int linkMax, double branchShare, int branchLink, int loops, int hallEvery) {
        public static final Style DEFAULT = new Style(1, 2, 0.4, 1, 1, 3);
    }

    /** One floor's plan, the entrance and the end room left out. {@code nemesis}: try to put an optional boss's room on a branch. */
    public record Script(List<Beat> beats, int linkMin, int linkMax, int branches, int branchLink, int loops, boolean nemesis) {}

    private Flow() {}

    /** A floor of about {@code size} rooms, not counting connectors. The first floor opens gently; a miniboss's arena stands past the middle, every floor after it. */
    public static Script script(Style s, int size, int floor, boolean arena, boolean nemesis, RandomSource r) {
        int branches = (int) Math.round(size * s.branchShare());
        int stops = Math.max(3, size - branches);
        List<Beat> beats = new ArrayList<>();
        int sinceHall = 1 + r.nextInt(Math.max(1, s.hallEvery()));
        Beat last = null;
        for (int i = 0; i < stops; i++) {
            Beat b;
            if (sinceHall >= s.hallEvery()) {
                b = Beat.HALL;
                sinceHall = 0;
            } else {
                b = last == Beat.ROOM ? Beat.QUIET : r.nextInt(3) == 0 ? Beat.QUIET : Beat.ROOM;
                sinceHall++;
            }
            beats.add(b);
            last = b;
        }
        if (arena) beats.set(Math.min(stops - 1, stops * 2 / 3), Beat.ARENA);
        beats.set(stops - 1, beats.get(stops - 1) == Beat.ARENA ? Beat.ARENA : Beat.QUIET);          // a breath before the end room
        return new Script(beats, s.linkMin(), s.linkMax(), branches, s.branchLink(), s.loops(), nemesis);
    }

    /** Which rooms may stand at a beat. */
    static Predicate<Layout.Shape> accepts(Beat b) {
        return switch (b) {
            case HALL -> s -> s.kinds().contains(RoomKind.HALL);
            case ROOM -> s -> s.kinds().contains(RoomKind.COMBAT);
            case QUIET -> s -> !s.passage() && (s.kinds().contains(RoomKind.EXPLORE) || quiet(s));
            case ARENA -> s -> s.kinds().contains(RoomKind.MINIBOSS);
        };
    }

    /** A room for the end of a side path: anything but a connector, and no boss's arena unless it was asked for by name. */
    static boolean side(Layout.Shape s) {
        return !s.passage() && !s.kinds().contains(RoomKind.HALL) && (s.kinds().contains(RoomKind.EXPLORE) || quiet(s) || s.kinds().contains(RoomKind.COMBAT));
    }

    private static boolean quiet(Layout.Shape s) {
        return s.kinds().contains(RoomKind.REST) || s.kinds().contains(RoomKind.BOON) || s.kinds().contains(RoomKind.TREASURE) || s.kinds().contains(RoomKind.CURSE);
    }
}
