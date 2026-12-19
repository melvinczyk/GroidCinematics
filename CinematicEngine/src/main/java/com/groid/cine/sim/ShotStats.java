package com.groid.cine.sim;

import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * One take as it measured on the screen: how big its subject really was, where in the frame, from how high, how the camera moved.
 * The report's shot table (an edit decision list) is these, one a line; the editing rules read them.
 */
public final class ShotStats {
    /** The vertical angle to the subject's eyes (docs/DIRECTING.md §4). */
    public enum Angle {
        OVERHEAD, HIGH, EYE, LOW, WORM, NONE;

        /** From the lens's elevation to the eyes (+ looking up at them). */
        public static Angle of(double elev) {
            if (elev < -55) return OVERHEAD;
            if (elev < -12) return HIGH;
            if (elev <= 12) return EYE;
            if (elev <= 45) return LOW;
            return WORM;
        }
    }

    /** What the camera does through the take. */
    public enum Move { STILL, FLOAT, PAN, PUSH, PULL, CRANE, ORBIT, TRACK, ZOOM, HANDHELD }

    public final Take take;
    int n, seenN;
    double fill, fillMin = 1e9, fillMax, x, y, ax, elev, headroom, headN, hidden;
    double path, turn, rise, fovFrom = Float.NaN, fovTo, jitter;
    double distFrom = Double.NaN, distTo, aroundFrom = Double.NaN, aroundTo;
    int dead, centred;
    Vec3 lastEye;
    double lastStep = -1;
    final List<Double> steps = new ArrayList<>();

    ShotStats(Take take) { this.take = take; }

    void add(Sample s, Sample prev) {
        n++;
        if (fovFrom != fovFrom) fovFrom = s.shot().fov();
        fovTo = s.shot().fov();
        if (prev != null && !s.cut()) {
            double step = prev.view().eye().distanceTo(s.view().eye());
            double tn = prev.view().turnTo(s.view());
            path += step;
            turn += tn;
            rise += s.view().eye().y - prev.view().eye().y;
            if (step < 1e-3 && tn < 0.02) dead++;
            if (lastStep >= 0) jitter += Math.abs(step - lastStep);
            lastStep = step;
        }
        Sample.Seen p = s.primary();
        if (p == null || p.behind()) return;
        seenN++;
        fill += p.fill();
        fillMin = Math.min(fillMin, p.fill());
        fillMax = Math.max(fillMax, p.fill());
        x += p.x();
        ax += Math.abs(p.x());
        y += p.y();
        elev += p.elev();
        if (Math.abs(p.x()) < 0.08) centred++;
        if (p.hiddenBy() != null) hidden++;
        if (p.who().hasFace()) {
            headroom += 1 - p.y();
            headN++;
        }
        Vec3 eye = s.view().eye(), at = p.who().eyes();
        double d = eye.distanceTo(at);
        if (distFrom != distFrom) distFrom = d;
        distTo = d;
        double around = Math.toDegrees(Math.atan2(eye.x - at.x, eye.z - at.z));
        if (aroundFrom != aroundFrom) aroundFrom = around;
        aroundTo = around;
    }

    public double fill() { return seenN == 0 ? 0 : fill / seenN; }

    public double meanX() { return seenN == 0 ? 0 : x / seenN; }

    public double meanY() { return seenN == 0 ? 0 : y / seenN; }

    public boolean centred() { return seenN > 0 && centred > seenN * 0.6; }

    public double hiddenShare() { return seenN == 0 ? 0 : hidden / seenN; }

    /** The size it measured as. */
    public Take.Size measured() {
        if (seenN == 0) return Take.Size.ANY;
        if (take.size() == Take.Size.INSERT || take.size() == Take.Size.ANY) return take.size();
        return Take.Size.of(fill());
    }

    public Angle angle() { return seenN == 0 ? Angle.NONE : Angle.of(elev / seenN); }

    /** The camera dead still (not even floating) for most of it. */
    public boolean locked() { return n > 1 && dead > (n - 1) * 0.8; }

    public Move move() {
        if (n < 2) return Move.STILL;
        double secs = Math.max(0.05, take.seconds());
        double orbit = Math.abs(wrap(aroundTo - aroundFrom));
        double dd = distFrom == distFrom ? distTo - distFrom : 0;
        double zoom = fovFrom > 0 ? Math.max(fovFrom, fovTo) / Math.min(fovFrom, fovTo) : 1;
        if (locked()) return Move.STILL;
        if (path / secs < 0.03 && turn / secs < 1.5 && zoom < 1.08) return jitter / Math.max(1, n) > 0.004 ? Move.HANDHELD : Move.FLOAT;
        if (zoom >= 1.15 && path < 0.3) return Move.ZOOM;
        if (orbit > 15 && orbit * Math.PI / 180 * Math.max(0.5, distTo) > Math.abs(dd)) return Move.ORBIT;
        if (Math.abs(rise) > Math.max(0.4, Math.abs(dd))) return Move.CRANE;
        if (distFrom == distFrom && dd < -0.15 * distFrom) return Move.PUSH;
        if (distFrom == distFrom && dd > 0.15 * distFrom) return Move.PULL;
        if (path / secs > 0.3) return Move.TRACK;
        if (turn > 8) return Move.PAN;
        return jitter / Math.max(1, n) > 0.004 ? Move.HANDHELD : Move.FLOAT;
    }

    static double wrap(double a) {
        a %= 360;
        if (a > 180) a -= 360;
        if (a < -180) a += 360;
        return a;
    }

    /** Where its subject sat across the frame: L, C, R (thirds). */
    public String third() {
        double m = meanX();
        return seenN == 0 ? "-" : m < -0.22 ? "L" : m > 0.22 ? "R" : "C";
    }

    String row(int i) {
        return String.format(Locale.ROOT, "%-3d %-12s %5d-%-5d %5.1f  %-12s %-12s %5.2f  %-8s %-8s %s   %5.2f", i, trim(take.name(), 12), take.from(), take.to(), take.seconds(),
                take.size(), measured(), fill(), angle(), move(), third(), seenN == 0 ? 0 : meanY());
    }

    static String trim(String s, int n) { return s.length() <= n ? s : s.substring(0, n - 1) + "~"; }
}
