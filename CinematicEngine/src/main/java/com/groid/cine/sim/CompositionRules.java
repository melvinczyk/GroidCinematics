package com.groid.cine.sim;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Where things sit in the frame (docs/DIRECTING.md §3): in it, not hidden, headroom, look room, balance. */
final class CompositionRules implements Rule {
    /** Per take: samples, and counts of each kind of trouble, so a rule fails only what lasts. */
    private final Map<String, int[]> counts = new HashMap<>();
    private final Map<String, String> hiddenBy = new HashMap<>();
    private final Map<String, Integer> run = new HashMap<>();

    @Override
    public List<String> describe() {
        return List.of(
                "comp.frame: every subject of a take on screen (within 0.92 of the edges)",
                "comp.edge: the take's subject's eyes never within 0.08 of an edge (the safe area) for over a third of the take",
                "sight.primary: the take's subject never hidden for over 0.3 s; sight.others: the others seen 60% of the take",
                "comp.headroom: MEDIUM and closer, a face's eyes between 0.05 and 0.56 of the frame's height (the upper third) most of the take",
                "comp.lookroom: a side-on subject leaves room in front of it (its nose at least 0.25 from the edge it faces) most of the take",
                "comp.balance: a two-shot has its two people on either side of centre, neither 2.5 times the other (unless tagged dominant)",
                "comp.centre: no more than 40% of a scene's shots framed dead centre");
    }

    @Override
    public void sample(Critic c, Sample s, @Nullable Sample prev) {
        Take k = s.take();
        float t = s.t();
        int[] n = counts.computeIfAbsent(k.name(), x -> new int[8]);
        n[0]++;
        boolean first = true;
        for (Sample.Seen v : s.seen()) {
            if (!v.who().shown()) continue;
            if (!v.onScreen(c.style.frame))
                c.fail("comp.frame", k, t, v.id() + " off screen" + (v.behind() ? " (behind)" : String.format(Locale.ROOT, " (%.2f, %.2f)", v.x(), v.y())));
            String key = k.name() + "|" + v.id();
            int r = v.hiddenBy() != null ? run.getOrDefault(key, 0) + 1 : 0;
            run.put(key, r);
            if (first && v.hiddenBy() != null && r * (s.t() - (prev == null ? s.t() - 0.5F : prev.t())) > c.style.blink)
                c.fail("sight.primary", k, t, v.id() + " hidden by " + v.hiddenBy());
            int[] h = counts.computeIfAbsent("seen|" + key, x -> new int[2]);
            h[0]++;
            if (v.hiddenBy() != null) {
                h[1]++;
                hiddenBy.put(key, v.hiddenBy());
            }
            first = false;
        }
        Sample.Seen p = s.primary();
        if (p == null || p.behind() || !p.who().shown()) return;
        if (Math.abs(p.x()) > 1 - c.style.edge || Math.abs(p.y()) > 1 - c.style.edge) n[1]++;
        Take.Size size = Take.Size.of(p.fill());
        boolean close = p.who().hasFace() && (size == Take.Size.MEDIUM || size == Take.Size.CLOSE || size == Take.Size.EXTREME) && p.toLens() > -0.3;
        if (close) {
            n[2]++;
            if (p.y() > c.style.eyesHigh) n[3]++;
            if (p.y() < c.style.eyesLow && size != Take.Size.EXTREME) n[4]++;
        }
        if (p.who().hasFace() && Math.abs(p.faceSide()) > 0.42 && size.ordinal() >= Take.Size.FULL.ordinal()) {
            n[5]++;
            double ahead = p.faceSide() > 0 ? 1 - p.x() : p.x() + 1;
            if (ahead < c.style.noseRoom) n[6]++;
        }
        // two-shots
        List<Sample.Seen> people = s.seen().stream().filter(v -> v.who().hasFace() && v.who().shown() && v.onScreen(1)).toList();
        if (people.size() == 2 && !k.tagged("dominant")) {
            Sample.Seen a = people.get(0), b = people.get(1);
            double ratio = Math.max(a.fill(), b.fill()) / Math.max(1e-3, Math.min(a.fill(), b.fill()));
            if (ratio > 2.5) n[7]++;
        }
    }

    @Override
    public void take(Critic c, ShotStats st, @Nullable ShotStats prev) {
        Take k = st.take;
        int[] n = counts.getOrDefault(k.name(), new int[8]);
        float mid = (k.from() + k.to()) / 2F;
        if (n[0] > 0 && n[1] > n[0] / 3) c.warn("comp.edge", k, mid, String.format(Locale.ROOT, "%s sits at the frame's edge %.0f%% of the take", subject(k), 100.0 * n[1] / n[0]));
        if (n[2] > 4 && n[3] > n[2] * 0.4) c.warn("comp.headroom", k, mid, String.format(Locale.ROOT, "too little headroom: the eyes above %.2f of the height %.0f%% of the take (put them on the upper third)", c.style.eyesHigh, 100.0 * n[3] / n[2]));
        if (n[2] > 4 && n[4] > n[2] * 0.4) c.warn("comp.headroom", k, mid, String.format(Locale.ROOT, "dead space over the head: the eyes at or under the middle %.0f%% of the take (tilt down, or frame closer)", 100.0 * n[4] / n[2]));
        if (n[5] > 4 && n[6] > n[5] * 0.4) c.warn("comp.lookroom", k, mid, String.format(Locale.ROOT, "%s looks or moves into the edge of the frame (no room in front) %.0f%% of the take", subject(k), 100.0 * n[6] / n[5]));
        if (n[0] > 4 && n[7] > n[0] * 0.5) c.warn("comp.balance", k, mid, "one of the two people is over 2.5 times the other's size (tag it dominant if meant)");
        for (Map.Entry<String, int[]> e : counts.entrySet()) {
            if (!e.getKey().startsWith("seen|" + k.name() + "|")) continue;
            int[] h = e.getValue();
            if (h[1] > c.style.hiddenShare * h[0]) {
                String who = e.getKey().substring(("seen|" + k.name() + "|").length());
                c.fail("sight.others", k, mid, String.format(Locale.ROOT, "%s hidden %.0f%% of the take (by %s)", who, 100.0 * h[1] / h[0], hiddenBy.get(k.name() + "|" + who)));
            }
        }
    }

    @Override
    public void end(Critic c, SimScene scene, List<ShotStats> shots) {
        long people = shots.stream().filter(s -> s.seenN > 0 && s.take.size() != Take.Size.INSERT && s.take.size() != Take.Size.ANY).count();
        long centred = shots.stream().filter(s -> s.seenN > 0 && s.take.size() != Take.Size.INSERT && s.take.size() != Take.Size.ANY && s.centred()).count();
        if (people >= 5 && centred > c.style.centredShare * people)
            c.warn("comp.centre", null, 0, String.format(Locale.ROOT, "%d of %d shots frame their subject dead centre: put them on a third, with room to look into", centred, people));
    }

    private static String subject(Take k) {
        List<String> l = k.subjects().apply((float) k.from());
        return l.isEmpty() ? "the subject" : l.get(0);
    }
}
