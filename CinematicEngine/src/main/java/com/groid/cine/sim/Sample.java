package com.groid.cine.sim;

import com.groid.cine.client.Shot;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;

/**
 * One moment of the film as the critic sees it: the take, the camera, and every subject as it appears on the screen.
 *
 * @param cut      the first sample of a take
 * @param seen     each subject of the take (its order: the first is the take's subject), as on screen
 * @param all      everyone on the set at this time (subjects not in the take included), as on screen
 */
public record Sample(float t, Take take, Shot shot, View view, boolean cut, List<Seen> seen, Map<String, Seen> all, List<Solid.Body> bodies) {
    /**
     * A subject on the screen.
     *
     * @param x,y      its eyes (a person) or middle (an object), screen units; NaN behind the lens
     * @param fill     its size in the frame (frame heights: a person's face as a human body, {@link Subject#size})
     * @param faceSide which way it faces across the screen (-1 left .. 1 right)
     * @param toLens   how much it faces the lens (1 straight at it, -1 away)
     * @param elev     the lens's angle to its eyes, degrees (+ the lens looks up at it)
     * @param hiddenBy what is between the lens and it, or null
     * @param top,bottom its head's top and its feet, screen y
     */
    public record Seen(Subject who, double x, double y, double depth, double fill, double faceSide, double toLens, double elev,
                       @Nullable String hiddenBy, double top, double bottom, double moveX) {
        public boolean onScreen(double margin) { return !Double.isNaN(x) && Math.abs(x) <= margin && Math.abs(y) <= margin; }

        public boolean behind() { return Double.isNaN(x); }

        public String id() { return who.id(); }
    }

    /** The take's subject (its first), or null. */
    @Nullable
    public Seen primary() { return seen.isEmpty() ? null : seen.get(0); }

    static Seen see(View v, Subject s, Solid set, List<Solid.Body> bodies, Take take) {
        double[] p = v.project(s.eyes());
        if (p == null) return new Seen(s, Double.NaN, Double.NaN, 0, 0, 0, 0, 0, null, Double.NaN, Double.NaN, 0);
        double[] face = Float.isNaN(s.yaw()) ? new double[]{0, 0} : v.facing(s.yaw());
        double fill = s.size() * v.blockFill(p[2]);
        double[] top = v.project(s.top()), bot = v.project(s.feet());
        Vec3 ahead = s.eyes().add(s.velocity());
        double[] pa = v.project(ahead);
        java.util.Set<String> see = new java.util.HashSet<>();
        for (String t : take.tags()) if (t.startsWith("see:")) see.add(t.substring(4));
        String hidden = set.between(v.eye(), s.eyes(), s.id(), bodies, see);
        return new Seen(s, p[0], p[1], p[2], fill, face[0], face[1], v.elevationTo(s.eyes()), hidden,
                top == null ? 1.5 : top[1], bot == null ? -1.5 : bot[1], pa == null ? 0 : pa[0] - p[0]);
    }
}
