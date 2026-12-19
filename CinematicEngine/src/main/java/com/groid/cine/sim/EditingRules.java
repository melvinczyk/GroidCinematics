package com.groid.cine.sim;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** The cutting and the pace (docs/DIRECTING.md §2, §6, §7): shot lengths, rhythm, variety, lines, punchlines, the size the take promised. */
final class EditingRules implements Rule {
    /** Per line: samples, samples with the speaker's face visible. */
    private final Map<Beat, int[]> faces = new HashMap<>();
    private List<Beat> beats = List.of();

    @Override
    public List<String> describe() {
        return List.of(
                "size.intent: a take measures the size it says (one step off warns, two fail)",
                "edit.length: no shot shorter than its size allows (insert 0.6 s .. establishing 3 s); a still shot over 12 s, a moving one over 30 s, warns",
                "edit.asl: the average shot runs 2-8 s",
                "edit.rhythm: no four shots in a row within 15% of each other's length (a metronome)",
                "edit.variety: no three cuts in a row at one size; a scene over 20 s uses three sizes or more",
                "edit.angles: a scene over 20 s uses two angles or more, and no more than 70% of its shots at eye level",
                "edit.static: no more than half the shots locked dead still",
                "edit.establish: the first shot is wide, establishing, or an insert",
                "edit.line_cut: no cut inside a spoken line (unless it is tagged reaction cut)",
                "act.speaker: the speaker is in the take as the line starts, face visible (turned under 100 degrees from the lens) for half the line",
                "edit.reaction: no cut within 0.4 s after a punchline, and the reaction to it held 0.6 s");
    }

    @Override
    public void begin(Critic c, SimScene scene) {
        beats = scene.beats();
        faces.clear();
    }

    @Override
    public void sample(Critic c, Sample s, @Nullable Sample prev) {
        for (Beat b : beats) {
            if (b.kind() != Beat.Kind.LINE || s.t() < b.at() || s.t() >= b.end()) continue;
            int[] n = faces.computeIfAbsent(b, x -> new int[2]);
            n[0]++;
            Sample.Seen v = s.all().get(b.who());
            if (v != null && v.onScreen(1) && v.toLens() > -0.17 && v.hiddenBy() == null) n[1]++;
        }
    }

    @Override
    public void take(Critic c, ShotStats st, @Nullable ShotStats prev) {
        Take k = st.take;
        float mid = (k.from() + k.to()) / 2F;
        Take.Size want = k.size(), got = st.measured();
        if (st.seenN > 0 && want != Take.Size.ANY && want != Take.Size.INSERT) {
            int off = want.steps(got);
            String msg = String.format(Locale.ROOT, "is meant %s but measures %s (its subject's size %.2f: frame heights, a person by the face)", want, got, st.fill());
            if (off >= 2) c.fail("size.intent", k, mid, msg);
            else if (off == 1) c.warn("size.intent", k, mid, msg);
        }
        Take.Size size = want == Take.Size.ANY ? got : want;
        if (k.seconds() < size.shortest * 0.5) c.fail("edit.length", k, mid, String.format(Locale.ROOT, "%.1f s is far too short for a %s shot (%.1f s at least)", k.seconds(), size, size.shortest));
        else if (k.seconds() < size.shortest) c.warn("edit.length", k, mid, String.format(Locale.ROOT, "%.1f s is short for a %s shot (%.1f s)", k.seconds(), size, size.shortest));
        ShotStats.Move m = st.move();
        boolean travels = m == ShotStats.Move.TRACK || m == ShotStats.Move.ORBIT || m == ShotStats.Move.CRANE || k.tagged("travel");
        if (k.seconds() > (travels ? c.style.longTravel : c.style.longStill))
            c.warn("edit.length", k, mid, String.format(Locale.ROOT, "%.1f s is long for a %s shot that %s", k.seconds(), size, travels ? "travels" : "barely moves"));
    }

    @Override
    public void end(Critic c, SimScene scene, List<ShotStats> shots) {
        List<ShotStats> real = shots.stream().filter(s -> s.take.size() != Take.Size.ANY).toList();
        if (real.isEmpty()) return;
        double total = 0;
        for (ShotStats s : real) total += s.take.seconds();
        double asl = total / real.size();
        if (asl < c.style.aslLow || asl > c.style.aslHigh)
            c.warn("edit.asl", null, 0, String.format(Locale.ROOT, "the average shot runs %.1f s (aim for %.0f-%.0f s)", asl, c.style.aslLow, c.style.aslHigh));
        // rhythm
        for (int i = 3; i < real.size(); i++) {
            double lo = 1e9, hi = 0;
            for (int j = i - 3; j <= i; j++) {
                lo = Math.min(lo, real.get(j).take.seconds());
                hi = Math.max(hi, real.get(j).take.seconds());
            }
            if (hi / lo < 1.15) c.warn("edit.rhythm", real.get(i).take, real.get(i).take.from(), String.format(Locale.ROOT, "the fourth shot in a row of about %.1f s (vary the lengths)", hi));
        }
        // variety of size
        for (int i = 2; i < real.size(); i++) {
            Take.Size a = real.get(i - 2).measured(), b = real.get(i - 1).measured(), d = real.get(i).measured();
            if (a == b && b == d && a != Take.Size.ANY && a != Take.Size.INSERT)
                c.warn("edit.variety", real.get(i).take, real.get(i).take.from(), "the third shot in a row at " + a + " (change the size)");
        }
        Set<Take.Size> sizes = EnumSet.noneOf(Take.Size.class);
        Map<ShotStats.Angle, Integer> angles = new HashMap<>();
        int locked = 0;
        for (ShotStats s : real) {
            sizes.add(s.measured());
            if (s.angle() != ShotStats.Angle.NONE) angles.merge(s.angle(), 1, Integer::sum);
            if (s.locked() && !s.take.tagged("locked")) locked++;
        }
        if (total > 20 && sizes.size() < 3) c.warn("edit.variety", null, 0, "only " + sizes + " in " + Math.round(total) + " s: use three sizes or more");
        int angled = angles.values().stream().mapToInt(Integer::intValue).sum();
        if (total > 20 && angles.size() < 2) c.warn("edit.angles", null, 0, "every shot at " + angles.keySet() + ": vary the angle (low for power, high for the small)");
        if (angled > 4 && angles.getOrDefault(ShotStats.Angle.EYE, 0) > c.style.eyeShare * angled)
            c.warn("edit.angles", null, 0, String.format(Locale.ROOT, "%d of %d shots at eye level: go low or high where the moment wants it", angles.get(ShotStats.Angle.EYE), angled));
        if (real.size() > 4 && locked > c.style.staticShare * real.size())
            c.warn("edit.static", null, 0, String.format(Locale.ROOT, "%d of %d shots locked dead still: let the camera float, push or follow", locked, real.size()));
        Take first = real.get(0).take;
        Take.Size fs = real.get(0).measured();
        if (!(fs == Take.Size.WIDE || fs == Take.Size.ESTABLISHING || first.size() == Take.Size.INSERT || first.tagged("establishing")))
            c.warn("edit.establish", first, first.from(), "the scene opens on a " + fs + " shot: open wide (where are we?), or on an insert pulled back from");
        // lines and punchlines against the cuts
        List<Take> takes = scene.takes();
        for (Beat b : beats) {
            for (Take k : takes) {
                if (b.kind() == Beat.Kind.LINE && k.from() > b.at() && k.from() < b.end() && !b.tags().contains("reaction cut"))
                    c.fail("edit.line_cut", k, k.from(), String.format(Locale.ROOT, "cut inside %s [%.0f-%.0f]", b.id(), b.at(), b.end()));
                if (b.kind() == Beat.Kind.LINE && k.from() <= b.at() && k.to() > b.at() && !b.who().isEmpty()
                        && k.subjects().apply(b.at()).stream().noneMatch(w -> w.equals(b.who())) && !k.tagged("pov"))
                    c.fail("act.speaker", k, b.at(), b.id() + " is said over a take that does not show " + b.who());
                if (b.kind() == Beat.Kind.PUNCH && k.from() > b.end() && k.from() < b.end() + c.style.punchGrace)
                    c.warn("edit.reaction", k, k.from(), String.format(Locale.ROOT, "cut %.0f ticks after the punchline %s: let it land", k.from() - b.end(), b.id()));
            }
            if (b.kind() == Beat.Kind.PUNCH) {
                Take holding = null;
                for (Take k : takes) if (b.end() >= k.from() && b.end() < k.to()) holding = k;
                if (holding != null) {
                    float held = holding.to() - b.end();
                    Take next = null;
                    for (Take k : takes) if (k.from() == holding.to()) next = k;
                    if (held < c.style.reactionHold && (next == null || next.to() - next.from() < c.style.reactionHold))
                        c.warn("edit.reaction", holding, b.end(), "the reaction to " + b.id() + " is not held (" + Math.round(held) + " ticks)");
                }
            }
            if (b.kind() == Beat.Kind.LINE) {
                int[] n = faces.get(b);
                if (n != null && n[0] > 4 && n[1] < n[0] * 0.5 && !b.tags().contains("off"))
                    c.warn("act.speaker", null, b.at(), String.format(Locale.ROOT, "%s: %s's face is seen only %.0f%% of the line", b.id(), b.who(), 100.0 * n[1] / n[0]));
            }
        }
    }

    static List<Double> lengths(List<ShotStats> shots) {
        List<Double> l = new ArrayList<>();
        for (ShotStats s : shots) if (s.take.size() != Take.Size.ANY) l.add((double) s.take.seconds());
        return l;
    }
}
