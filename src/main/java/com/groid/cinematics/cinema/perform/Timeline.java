package com.groid.cinematics.cinema.perform;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A layer of a performance: poses at times on one clock (scene ticks), every bone's six numbers a {@link Track}. A bone a pose
 * does not mention is at rest in that pose, so a layer is read as "the body goes from this to that". Layers are laid together
 * by {@link Performance}, so the stance, the head and the hands can each be keyed on their own.
 */
public final class Timeline {
    private record Row(float t, Ease e, Pose p) {}

    private final List<Row> rows = new ArrayList<>();
    private Map<String, Track[]> tracks;

    /** The body is in {@code p} at {@code t}, having come from the last pose by {@code e}. */
    public Timeline at(float t, Ease e, Pose p) {
        rows.add(new Row(t, e, p));
        tracks = null;
        return this;
    }

    public Timeline at(float t, Pose p) {
        return at(t, Ease.SPLINE, p);
    }

    /** In {@code p} from {@code t0} to {@code t1}. */
    public Timeline hold(float t0, float t1, Ease arrive, Pose p) {
        return at(t0, arrive, p).at(t1, Ease.SPLINE, p);
    }

    private void build() {
        rows.sort((a, b) -> Float.compare(a.t, b.t));
        Map<String, Integer> bones = new LinkedHashMap<>();
        for (Row r : rows) for (String b : r.p.bones.keySet()) bones.putIfAbsent(b, bones.size());
        tracks = new LinkedHashMap<>();
        int n = rows.size();
        for (String b : bones.keySet()) {
            Track[] tr = new Track[6];
            for (int c = 0; c < 6; c++) {
                float[] t = new float[n], v = new float[n];
                Ease[] e = new Ease[n];
                for (int i = 0; i < n; i++) {
                    Row r = rows.get(i);
                    t[i] = r.t;
                    e[i] = r.e;
                    float[] a = r.p.bones.get(b);
                    v[i] = a == null ? 0F : a[c];
                }
                tr[c] = new Track(t, v, e);
            }
            tracks.put(b, tr);
        }
    }

    /** This layer's pose at {@code time}, given to the sink. */
    public void eval(float time, Performance.Sink sink, float weight) {
        if (rows.isEmpty() || weight <= 0F) return;
        if (tracks == null) build();
        for (var e : tracks.entrySet()) {
            Track[] t = e.getValue();
            float rx = t[0].at(time), ry = t[1].at(time), rz = t[2].at(time), px = t[3].at(time), py = t[4].at(time), pz = t[5].at(time);
            if (rx != 0 || ry != 0 || rz != 0) sink.rot(e.getKey(), rx * weight, ry * weight, rz * weight);
            if (px != 0 || py != 0 || pz != 0) sink.pos(e.getKey(), px * weight, py * weight, pz * weight);
        }
    }
}
