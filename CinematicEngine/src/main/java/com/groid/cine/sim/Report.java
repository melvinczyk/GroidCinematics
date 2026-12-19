package com.groid.cine.sim;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The simulator's report: the verdict, the shot table (an edit decision list, every take as it measured), the pacing (shot lengths,
 * their spread, a strip of the film's rhythm), what the film uses (sizes, angles, moves), and the findings.
 */
public final class Report {
    private Report() {}

    static String text(SimScene scene, Critic c, List<ShotStats> shots, List<Rule> rules, int samples, double secs) {
        StringBuilder b = new StringBuilder();
        b.append(String.format(Locale.ROOT, "%s: %d ticks = %.1f s, %d shots, %d samples, simulated in %.1f s%n%n", scene.name(), scene.end(), scene.end() / 20.0, shots.size(), samples, secs));
        List<Critic.Finding> fails = c.of(Critic.Severity.FAIL), warns = c.of(Critic.Severity.WARN), notes = c.of(Critic.Severity.NOTE);
        b.append(fails.isEmpty() ? "PASS" : "FAIL").append(String.format(Locale.ROOT, "  (%d failures, %d warnings, %d notes)%n%n", fails.size(), warns.size(), notes.size()));

        b.append("Shots (size: meant / measured by the subject's fill of the frame's height; angle to the eyes; the camera's move; where the subject sat; its eyes' height)\n");
        b.append(String.format(Locale.ROOT, "%-3s %-12s %11s %5s  %-12s %-12s %5s  %-8s %-8s %s   %s%n", "#", "take", "ticks", "secs", "meant", "measured", "fill", "angle", "move", "third", "eyes"));
        for (int i = 0; i < shots.size(); i++) b.append(shots.get(i).row(i + 1)).append('\n');

        List<Double> len = EditingRules.lengths(shots);
        if (!len.isEmpty()) {
            List<Double> sorted = new ArrayList<>(len);
            Collections.sort(sorted);
            double mean = len.stream().mapToDouble(Double::doubleValue).average().orElse(0);
            double sd = Math.sqrt(len.stream().mapToDouble(x -> (x - mean) * (x - mean)).average().orElse(0));
            b.append(String.format(Locale.ROOT, "%nPacing: average shot %.1f s, median %.1f s, shortest %.1f, longest %.1f, spread (cv) %.2f%n", mean, sorted.get(sorted.size() / 2),
                    sorted.get(0), sorted.get(sorted.size() - 1), mean > 0 ? sd / mean : 0));
            b.append("Rhythm (one mark a shot, its height its length; | a cut):\n  ");
            String ramp = " .:-=+*#%@";
            for (double l : len) b.append(ramp.charAt((int) Math.min(ramp.length() - 1, Math.round(l / 1.5))));
            b.append('\n');
        }
        Map<Take.Size, Integer> sizes = new EnumMap<>(Take.Size.class);
        Map<ShotStats.Angle, Integer> angles = new EnumMap<>(ShotStats.Angle.class);
        Map<ShotStats.Move, Integer> moves = new EnumMap<>(ShotStats.Move.class);
        Map<String, Integer> thirds = new java.util.TreeMap<>();
        for (ShotStats s : shots) {
            sizes.merge(s.measured(), 1, Integer::sum);
            angles.merge(s.angle(), 1, Integer::sum);
            moves.merge(s.move(), 1, Integer::sum);
            thirds.merge(s.third(), 1, Integer::sum);
        }
        b.append("Sizes ").append(sizes).append('\n').append("Angles ").append(angles).append('\n').append("Moves ").append(moves).append('\n')
                .append("Thirds ").append(thirds).append("\n\n");

        if (!fails.isEmpty()) b.append("Failures:\n");
        for (Critic.Finding f : fails) b.append("  ").append(f.line()).append('\n');
        if (!warns.isEmpty()) b.append("\nWarnings:\n");
        for (Critic.Finding f : warns) b.append("  ").append(f.line()).append('\n');
        if (!notes.isEmpty()) b.append("\nNotes:\n");
        for (Critic.Finding f : notes) b.append("  ").append(f.line()).append('\n');
        b.append("\nRules (docs/DIRECTING.md):\n");
        b.append("  coverage: every tick filmed by exactly one take; subjects: every subject a take names exists\n");
        for (Rule r : rules) for (String d : r.describe()) b.append("  ").append(d).append('\n');
        return b.toString();
    }

    static JsonObject json(SimScene scene, Critic c, List<ShotStats> shots) {
        JsonObject o = new JsonObject();
        o.addProperty("scene", scene.name());
        o.addProperty("pass", c.passes());
        JsonArray ss = new JsonArray();
        for (ShotStats s : shots) {
            JsonObject k = new JsonObject();
            k.addProperty("name", s.take.name());
            k.addProperty("from", s.take.from());
            k.addProperty("to", s.take.to());
            k.addProperty("size", s.take.size().name());
            k.addProperty("measured", s.measured().name());
            k.addProperty("fill", s.fill());
            k.addProperty("angle", s.angle().name());
            k.addProperty("move", s.move().name());
            k.addProperty("third", s.third());
            JsonArray tags = new JsonArray();
            for (String t : s.take.tags()) tags.add(t);
            k.add("tags", tags);
            ss.add(k);
        }
        o.add("takes", ss);
        JsonArray fs = new JsonArray();
        for (Critic.Finding f : c.findings()) {
            JsonObject k = new JsonObject();
            k.addProperty("severity", f.severity().name());
            k.addProperty("rule", f.rule());
            k.addProperty("take", f.take());
            k.addProperty("from", f.from());
            k.addProperty("to", f.to());
            k.addProperty("count", f.count());
            k.addProperty("message", f.message());
            fs.add(k);
        }
        o.add("findings", fs);
        JsonArray bs = new JsonArray();
        for (Beat bt : scene.beats()) {
            JsonObject k = new JsonObject();
            k.addProperty("at", bt.at());
            k.addProperty("ticks", bt.ticks());
            k.addProperty("kind", bt.kind().name());
            k.addProperty("who", bt.who());
            k.addProperty("id", bt.id());
            bs.add(k);
        }
        o.add("beats", bs);
        return o;
    }
}
