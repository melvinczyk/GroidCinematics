package com.groid.cine.sim;

import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** The actors on screen (docs/DIRECTING.md §8): alive, and looking at what matters. */
final class ActingRules implements Rule {
    /** Per subject: since when it has been still, and its last pose. */
    private final Map<String, Float> stillFrom = new HashMap<>();
    private final Map<String, float[]> lastPose = new HashMap<>();
    private final Map<String, Vec3> lastAt = new HashMap<>();
    private final Map<String, Float> lastYaw = new HashMap<>();
    private final Map<String, int[]> attention = new HashMap<>();
    private List<Beat> beats = List.of();

    @Override
    public List<String> describe() {
        return List.of(
                "act.statue: nobody seen on screen holds perfectly still (pose, place and facing) for over 2 s: breathe, sway, glance",
                "act.attention: while someone speaks, the others on screen face them (within 60 degrees) half the line or more");
    }

    @Override
    public void begin(Critic c, SimScene scene) {
        beats = scene.beats();
        stillFrom.clear();
        lastPose.clear();
        lastAt.clear();
        lastYaw.clear();
        attention.clear();
    }

    @Override
    public void sample(Critic c, Sample s, @Nullable Sample prev) {
        float t = s.t();
        for (Sample.Seen v : s.all().values()) {
            Subject who = v.who();
            if (who.kind() != Subject.Kind.PERSON || who.pose() == null || !who.shown()) continue;
            float[] was = lastPose.get(v.id());
            Vec3 at = lastAt.get(v.id());
            Float yaw = lastYaw.get(v.id());
            boolean moved = was == null || at == null || yaw == null || at.distanceTo(who.feet()) > 0.002 || Math.abs(yaw - who.yaw()) > 0.05 || differs(was, who.pose());
            lastPose.put(v.id(), who.pose().clone());
            lastAt.put(v.id(), who.feet());
            lastYaw.put(v.id(), who.yaw());
            if (moved || !v.onScreen(0.95) || v.fill() < 0.1 || v.hiddenBy() != null) {
                stillFrom.put(v.id(), t);
                continue;
            }
            float from = stillFrom.getOrDefault(v.id(), t);
            if (t - from > c.style.statue) c.warn("act.statue", s.take(), t, v.id() + " stands perfectly still on screen (a statue): give it breath and glances");
        }
        for (Beat b : beats) {
            if (b.kind() != Beat.Kind.LINE || t < b.at() || t >= b.end()) continue;
            Sample.Seen sp = s.all().get(b.who());
            if (sp == null) continue;
            for (Sample.Seen v : s.seen()) {
                if (v.id().equals(b.who()) || !v.who().hasFace() || !v.onScreen(1) || v.fill() < 0.12) continue;
                int[] n = attention.computeIfAbsent(b.id() + "|" + v.id(), x -> new int[2]);
                n[0]++;
                Vec3 d = sp.who().eyes().subtract(v.who().eyes());
                double ry = Math.toRadians(v.who().yaw());
                Vec3 f = new Vec3(-Math.sin(ry), 0, Math.cos(ry)), h = new Vec3(d.x, 0, d.z);
                if (h.lengthSqr() > 1e-6 && h.normalize().dot(f) > 0.5) n[1]++;
            }
        }
    }

    @Override
    public void end(Critic c, SimScene scene, List<ShotStats> shots) {
        for (Map.Entry<String, int[]> e : attention.entrySet()) {
            int[] n = e.getValue();
            if (n[0] > 8 && n[1] < n[0] / 2) {
                String[] k = e.getKey().split("\\|");
                c.note("act.attention", null, 0, String.format(Locale.ROOT, "%s: %s looks elsewhere %.0f%% of the line", k[0], k[1], 100.0 * (n[0] - n[1]) / n[0]));
            }
        }
    }

    private static boolean differs(float[] a, float[] b) {
        if (a.length != b.length) return true;
        for (int i = 0; i < a.length; i++) if (Math.abs(a[i] - b[i]) > 0.05F) return true;
        return false;
    }
}
