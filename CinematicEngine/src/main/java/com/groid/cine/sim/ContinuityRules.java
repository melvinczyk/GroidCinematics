package com.groid.cine.sim;

import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Cuts that keep the audience oriented (docs/DIRECTING.md §2 and §5): no jump cuts, the line kept, directions and eyelines matched. */
final class ContinuityRules implements Rule {
    private final Map<String, Vec3> last = new HashMap<>(), lastStep = new HashMap<>();

    @Override
    public List<String> describe() {
        return List.of(
                "cut.jump: at a cut the view turns >= 20 degrees, or the eye moves >= 2.5 blocks, or the lens changes 1.3x",
                "edit.thirty: cutting between two shots of the same subject, the size changes a step or the angle round it 30 degrees",
                "cont.direction: a subject in both shots of a cut faces (and moves) the same way across the screen in both",
                "cont.line: two people in both shots of a cut keep their left-right order (the 180-degree line)",
                "cont.eyeline: in a shot / reverse shot, the two look toward each other's side of the screen",
                "cont.jump: nothing on screen jumps between samples within a take (a sudden change of its motion over a block a tick)");
    }

    @Override
    public void sample(Critic c, Sample s, @Nullable Sample prev) {
        Take k = s.take();
        float t = s.t();
        double dt = prev == null ? 0.5 : Math.max(1e-3, t - prev.t());
        // nothing jumps: a step that breaks from the one before it (a smooth flight is fine; a teleport is not)
        for (Sample.Seen v : s.all().values()) {
            Vec3 at = v.who().feet(), was = last.get(v.id()), step = lastStep.get(v.id());
            if (was != null && prev != null && !s.cut() && v.who().shown() && !v.behind()) {
                Vec3 d = at.subtract(was).scale(1 / dt);
                if (d.length() > 1 && (step == null || d.subtract(step).length() > 0.75))
                    c.fail("cont.jump", k, t, String.format(Locale.ROOT, "%s jumps %.2f", v.id(), at.distanceTo(was)));
            }
            if (was != null) lastStep.put(v.id(), at.subtract(was).scale(1 / dt));
            last.put(v.id(), at);
        }
        if (prev == null || !s.cut()) return;
        View a = prev.view(), b = s.view();
        double ang = a.turnTo(b), moved = a.eye().distanceTo(b.eye());
        double lens = Math.max(a.fov(), b.fov()) / Math.min(a.fov(), b.fov());
        if (ang < c.style.cutTurn && moved < c.style.cutMove && lens < c.style.cutLens)
            c.fail("cut.jump", k, t, String.format(Locale.ROOT, "a jump cut from %s (turns %.0f deg, moves %.1f, lens x%.2f)", prev.take().name(), ang, moved, lens));
        Sample.Seen pa = prev.primary(), pb = s.primary();
        if (pa != null && pb != null && pa.id().equals(pb.id()) && !pa.behind() && !pb.behind()) {
            // the 30-degree rule: a new size, or a new angle round the subject
            Vec3 at = pb.who().eyes();
            Vec3 da = a.eye().subtract(at).normalize(), db = b.eye().subtract(at).normalize();
            double round = Math.toDegrees(Math.acos(Math.max(-1, Math.min(1, da.dot(db)))));
            Take.Size sa = Take.Size.of(pa.fill()), sb = Take.Size.of(pb.fill());
            if (sa.steps(sb) == 0 && round < c.style.thirty && Math.max(pa.fill(), pb.fill()) / Math.max(1e-3, Math.min(pa.fill(), pb.fill())) < 1.4)
                c.warn("edit.thirty", k, t, String.format(Locale.ROOT, "cut from %s to the same subject at the same size, %.0f degrees round (change the size a step, or move 30 degrees)", prev.take().name(), round));
            // screen direction: which way it faces across the screen
            if (Math.abs(pa.faceSide()) > 0.3 && Math.abs(pb.faceSide()) > 0.3 && Math.signum(pa.faceSide()) != Math.signum(pb.faceSide()))
                c.fail("cont.direction", k, t, String.format(Locale.ROOT, "%s faces screen %s in %s, then screen %s (the camera crossed its line)", pb.id(),
                        pa.faceSide() > 0 ? "right" : "left", prev.take().name(), pb.faceSide() > 0 ? "right" : "left"));
            if (Math.abs(pa.moveX()) > 0.02 && Math.abs(pb.moveX()) > 0.02 && Math.signum(pa.moveX()) != Math.signum(pb.moveX()))
                c.fail("cont.direction", k, t, pb.id() + " moves across the screen one way, then the other");
        }
        // the line: two people seen in both shots keep their order
        List<Sample.Seen> before = prev.seen().stream().filter(v -> v.who().hasFace() && v.onScreen(1)).toList();
        for (int i = 0; i < before.size(); i++)
            for (int j = i + 1; j < before.size(); j++) {
                Sample.Seen x1 = before.get(i), y1 = before.get(j);
                Sample.Seen x2 = s.all().get(x1.id()), y2 = s.all().get(y1.id());
                if (x2 == null || y2 == null || !x2.onScreen(1) || !y2.onScreen(1)) continue;
                if (Math.abs(x1.x() - y1.x()) < 0.15 || Math.abs(x2.x() - y2.x()) < 0.15) continue;
                if (Math.signum(x1.x() - y1.x()) != Math.signum(x2.x() - y2.x()))
                    c.warn("cont.line", k, t, String.format(Locale.ROOT, "%s and %s swap sides of the screen at the cut from %s (the 180-degree line)", x1.id(), y1.id(), prev.take().name()));
            }
        // shot / reverse shot: two different people, each alone-ish and side-on, should look toward each other
        if (pa != null && pb != null && !pa.id().equals(pb.id()) && pa.who().hasFace() && pb.who().hasFace() && !pa.behind() && !pb.behind()
                && Math.abs(pa.faceSide()) > 0.35 && Math.abs(pb.faceSide()) > 0.35 && Math.signum(pa.faceSide()) == Math.signum(pb.faceSide())
                && looksAt(pa, pb) && looksAt(pb, pa))
            c.warn("cont.eyeline", k, t, String.format(Locale.ROOT, "%s and %s look at each other but both face screen %s across the cut from %s", pa.id(), pb.id(),
                    pa.faceSide() > 0 ? "right" : "left", prev.take().name()));
    }

    /** Is {@code a} turned toward {@code b} (within 50 degrees)? */
    private static boolean looksAt(Sample.Seen a, Sample.Seen b) {
        Vec3 d = b.who().eyes().subtract(a.who().eyes());
        double ry = Math.toRadians(a.who().yaw());
        Vec3 f = new Vec3(-Math.sin(ry), 0, Math.cos(ry));
        Vec3 h = new Vec3(d.x, 0, d.z);
        return h.lengthSqr() > 1e-6 && h.normalize().dot(f) > Math.cos(Math.toRadians(50));
    }
}
