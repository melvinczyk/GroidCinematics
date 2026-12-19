package com.groid.cine.sim;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** The camera as a physical thing: never in a wall, never spinning, moving like an operated camera (docs/DIRECTING.md §5). */
final class CameraRules implements Rule {
    private double lastStep = -1;
    private float stillFrom = -1;

    @Override
    public List<String> describe() {
        return List.of(
                "cam.inside: the eye never inside or within 0.2 of a block or a body (bodies tagged see: excepted)",
                "cam.vertical: never looking straight up or down (over 88 degrees: the view spins)",
                "cam.roll: a horizon rolled over 3 degrees only in a take tagged dutch",
                "cam.speed / cam.turn: within a take the eye moves <= 0.7 a tick and the view turns <= 8 degrees a tick",
                "cam.jerk: no sudden start or stop mid-shot (the eye's speed changing over 0.08 a tick in a tick): ease every move",
                "cam.dead: a camera locked dead still over 3 s in a take not tagged locked (a note: give it a float)");
    }

    @Override
    public void sample(Critic c, Sample s, @Nullable Sample prev) {
        Take k = s.take();
        float t = s.t();
        Set<String> see = new HashSet<>();
        for (String tag : k.tags()) if (tag.startsWith("see:")) see.add(tag.substring(4));
        String in = set.camera(s.view().eye(), c.style.clearance, s.bodies(), see);
        if (in != null) c.fail("cam.inside", k, t, "eye in/near " + in);
        double pitch = s.view().pitch();
        if (Math.abs(pitch) > 88) c.fail("cam.vertical", k, t, "looking straight up or down");
        if (Math.abs(s.view().roll()) > 3 && !k.tagged("dutch")) c.warn("cam.roll", k, t, String.format(Locale.ROOT, "horizon rolled %.0f degrees", s.view().roll()));
        if (prev == null || s.cut()) {
            lastStep = -1;
            stillFrom = t;
            return;
        }
        double dt = Math.max(1e-3, t - prev.t());
        double step = prev.view().eye().distanceTo(s.view().eye()) / dt;
        double turn = prev.view().turnTo(s.view()) / dt;
        if (step > c.style.speed) c.fail("cam.speed", k, t, String.format(Locale.ROOT, "the eye moves %.2f a tick", step));
        if (turn > c.style.turn) c.fail("cam.turn", k, t, String.format(Locale.ROOT, "the view turns %.1f degrees a tick", turn));
        if (lastStep >= 0 && Math.abs(step - lastStep) / dt > c.style.jerk)
            c.warn("cam.jerk", k, t, String.format(Locale.ROOT, "the eye jolts (%.2f -> %.2f a tick)", lastStep, step));
        lastStep = step;
        if (step > 1e-3 || turn > 0.02 || prev.shot().fov() != s.shot().fov()) stillFrom = t;
        else if (t - stillFrom > 60 && !k.tagged("locked")) c.note("cam.dead", k, t, "the camera is locked dead still");
    }

    private Solid set;

    @Override
    public void begin(Critic c, SimScene scene) {
        this.set = scene.set();
        lastStep = -1;
    }
}
