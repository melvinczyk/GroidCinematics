package com.groid.cine.sim;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * What the simulator found: failures (the build fails), warnings (the scene works but reads worse), notes (a choice worth knowing
 * about). Findings of one rule in one take with the same message (numbers aside) fold into one span. A take tagged
 * {@code "break:<rule>"} turns that rule's findings in it into notes: broken on purpose.
 */
public final class Critic {
    public enum Severity { FAIL, WARN, NOTE }

    /** A finding: its rule, its take, the span of time it held for, how many samples, and an example message. */
    public record Finding(Severity severity, String rule, String take, float from, float to, int count, String message) {
        public String line() {
            String span = from == to ? String.format(Locale.ROOT, "t%.1f", from) : String.format(Locale.ROOT, "t%.1f-%.1f", from, to);
            return String.format(Locale.ROOT, "[%s] %s%s  (%s%s)", rule, take.isEmpty() ? "" : take + ": ", message, span, count > 1 ? ", " + count + " samples" : "");
        }
    }

    /** The critic's thresholds (docs/DIRECTING.md): a scene may tune them. */
    public static final class Style {
        /** Headroom: the eyes between these screen heights (above: too little room over the head; below: dead space), MEDIUM and closer. */
        public double eyesHigh = 0.56, eyesLow = 0.05;
        /** Look room: nose room left in front of a side-on subject, the least. */
        public double noseRoom = 0.25;
        /** Dead centre: |x| under this. More than {@link #centredShare} of the shots dead centre reads flat. */
        public double centre = 0.08, centredShare = 0.4;
        /** The safe area: a subject's eyes never within this of an edge. */
        public double edge = 0.08;
        /** Off screen: a required subject outside this. */
        public double frame = 0.92;
        /** Camera: the eye's top speed (blocks a tick), the view's top turn (degrees a tick), the clearance from blocks. */
        public double speed = 0.7, turn = 8, clearance = 0.2;
        /** A sudden start or stop mid-shot: the eye's speed changing more than this in a tick (blocks a tick a tick). */
        public double jerk = 0.08;
        /** A cut is a jump cut under all three: the view turns this much, the eye moves this far, the lens changes by this factor. */
        public double cutTurn = 20, cutMove = 2.5, cutLens = 1.3;
        /** The 30-degree rule: cutting between two shots of one subject at one size, the angle round it changes at least this. */
        public double thirty = 30;
        /** Average shot length (seconds) outside this band warns. */
        public double aslLow = 2.0, aslHigh = 8.0;
        /** The longest a still shot (and a travelling one) may run before the critic warns, seconds. */
        public double longStill = 12, longTravel = 30;
        /** More than this share of the shots at eye level, or locked off, reads flat. */
        public double eyeShare = 0.7, staticShare = 0.5;
        /** A punchline's reaction held at least this long (ticks); no cut within {@link #punchGrace} ticks after it. */
        public float reactionHold = 12, punchGrace = 8;
        /** Nobody on screen still for longer than this (ticks). */
        public float statue = 40;
        /** The take's subject hidden for longer than this (ticks) fails; others hidden over this share of the take fail. */
        public float blink = 6;
        public double hiddenShare = 0.4;
    }

    public final Style style;
    private final Map<String, Finding> spans = new LinkedHashMap<>();
    private final List<String> outside = new ArrayList<>();

    public Critic(Style style) { this.style = style; }

    public void fail(String rule, @Nullable Take take, float t, String msg) { add(Severity.FAIL, rule, take, t, msg); }

    public void warn(String rule, @Nullable Take take, float t, String msg) { add(Severity.WARN, rule, take, t, msg); }

    public void note(String rule, @Nullable Take take, float t, String msg) { add(Severity.NOTE, rule, take, t, msg); }

    public void add(Severity sev, String rule, @Nullable Take take, float t, String msg) {
        if (take != null && take.breaks(rule) && sev != Severity.NOTE) {
            sev = Severity.NOTE;
            msg = "(on purpose) " + msg;
        }
        String name = take == null ? "" : take.name();
        String key = sev + "|" + rule + "|" + name + "|" + msg.replaceAll("-?\\d+(\\.\\d+)?", "#");
        Finding f = spans.get(key);
        spans.put(key, f == null ? new Finding(sev, rule, name, t, t, 1, msg) : new Finding(sev, rule, name, Math.min(f.from, t), Math.max(f.to, t), f.count + 1, f.message));
    }

    /** All the findings, most severe first, then by time. */
    public List<Finding> findings() {
        List<Finding> l = new ArrayList<>(spans.values());
        l.sort(Comparator.comparing(Finding::severity).thenComparing(Finding::from));
        return l;
    }

    public List<Finding> of(Severity s) { return findings().stream().filter(f -> f.severity == s).toList(); }

    public boolean passes() { return of(Severity.FAIL).isEmpty(); }

    /** Failing rule -> spans, as a scene's self-test reads it ("did the rule catch the take broken on purpose?"). */
    public Map<String, Integer> failedRules() {
        Map<String, Integer> m = new TreeMap<>();
        for (Finding f : of(Severity.FAIL)) m.merge(f.rule, 1, Integer::sum);
        return m;
    }

    public void clear() {
        spans.clear();
        outside.clear();
    }
}
