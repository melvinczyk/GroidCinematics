package com.groid.cine.sim;

import com.groid.cine.client.Shot;

import java.util.List;
import java.util.Set;
import java.util.function.Function;

/**
 * One shot of a scene as the simulator films it: from and to (ticks), its name, the size it means to be, the camera at a time, who it
 * must show (the first is its subject: the one it is about), and its tags.
 * <p>
 * Tags the critic reads: {@code "establishing"} (opens a place), {@code "insert"}, {@code "pov"} (through someone's eyes: they are not in
 * it), {@code "reaction"} (a reaction shot), {@code "dutch"} (a rolled horizon on purpose), {@code "dominant"} (its first subject may
 * dwarf the others), {@code "locked"} (a locked-off camera on purpose), {@code "travel"} (a long take that moves), {@code "see:<id>"} (the
 * camera may see through that body), and {@code "break:<rule>"} (this take breaks that rule on purpose: the critic notes it, never fails it).
 */
public record Take(int from, int to, String name, Size size, Function<Float, Shot> camera, Function<Float, List<String>> subjects, Set<String> tags) {
    /** The camera at {@code time} (ticks, between ticks included). */
    public Shot at(float time) { return camera.apply(time); }

    public float seconds() { return (to - from) / 20F; }

    public boolean tagged(String tag) { return tags.contains(tag); }

    /** This take breaks {@code rule} on purpose. */
    public boolean breaks(String rule) { return tags.contains("break:" + rule); }

    /** May the camera look through {@code who}'s body here. */
    public boolean seesThrough(String who) { return tags.contains("see:" + who) || tags.contains("see:" + who.split(":")[0]); }

    /**
     * What the take means to frame: the size of its first subject on screen, as the fraction of the frame's height its whole body fills
     * (over 1 is taller than the frame). Bands in docs/DIRECTING.md §2.
     */
    public enum Size {
        ESTABLISHING(0, 0.12, 3.0), WIDE(0.12, 0.45, 2.0), FULL(0.45, 0.9, 2.0), MEDIUM(0.9, 1.8, 1.5), CLOSE(1.8, 3.5, 1.2),
        EXTREME(3.5, 1e9, 1.0), INSERT(0.5, 1e9, 0.6),
        /** No size rule (the sky, a title, black). */
        ANY(0, 1e9, 0.5);

        /** The band of the subject's fill, and the shortest a shot of this size may run (seconds). */
        public final double lo, hi, shortest;

        Size(double lo, double hi, double shortest) {
            this.lo = lo;
            this.hi = hi;
            this.shortest = shortest;
        }

        /** The size a person filling {@code fill} of the frame reads as. */
        public static Size of(double fill) {
            for (Size s : new Size[]{ESTABLISHING, WIDE, FULL, MEDIUM, CLOSE}) if (fill < s.hi) return s;
            return EXTREME;
        }

        /** How many steps apart two sizes are (the people's scale; an insert and ANY are their own). */
        public int steps(Size o) { return Math.abs(rank() - o.rank()); }

        int rank() { return this == INSERT ? 6 : this == ANY ? 3 : ordinal(); }
    }
}
