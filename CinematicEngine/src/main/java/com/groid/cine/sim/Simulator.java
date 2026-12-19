package com.groid.cine.sim;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.groid.cine.client.Shot;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The scene simulator: films a {@link SimScene} offline, sample by sample, with the same pure functions the client films from; runs the
 * critic's rules ({@link Rule#all}) and the scene's own; measures every take ({@link ShotStats}); writes the report and the frames the
 * renderer draws (tools/cine_render.py). No game, no window: seconds for minutes of film. docs/SIMULATOR.md.
 * <pre>
 * Simulator.Result r = new Simulator(scene).out(Path.of("build/scene"), "act1").run();
 * if (!r.critic().passes()) throw new AssertionError(r.report());
 * </pre>
 */
public final class Simulator {
    private final SimScene scene;
    private float dt = 0.5F, from = 0, to = Float.MAX_VALUE;
    private Critic.Style style = new Critic.Style();
    @Nullable private Path out;
    private String prefix = "scene";
    private int chunk = 1000;
    private boolean frames = true;

    public Simulator(SimScene scene) { this.scene = scene; }

    /** Sample every {@code dt} ticks (0.5 by default; 1/3 matches a 60 fps client). */
    public Simulator step(float dt) { this.dt = dt; return this; }

    /** Only this stretch (the rest of a long scene unchecked). */
    public Simulator between(float from, float to) { this.from = from; this.to = to; return this; }

    public Simulator style(Critic.Style s) { this.style = s; return this; }

    /** Write {@code <prefix>_report.txt}, {@code _critic.json}, {@code _timeline.json} and {@code _frames_<k>.json} into {@code dir}. */
    public Simulator out(Path dir, String prefix) { this.out = dir; this.prefix = prefix; return this; }

    /** Frames per file. */
    public Simulator chunk(int n) { this.chunk = n; return this; }

    /** Write no frames (a check alone: the self-test's broken takes). */
    public Simulator noFrames() { this.frames = false; return this; }

    /** What a run found and measured. */
    public record Result(Critic critic, List<ShotStats> shots, String report, int samples, double seconds) {
        public boolean passes() { return critic.passes(); }
    }

    public Result run() throws IOException {
        long t0 = System.nanoTime();
        Critic c = new Critic(style);
        List<Rule> rules = Rule.all();
        for (Rule r : rules) r.begin(c, scene);
        List<Take> takes = scene.takes();
        Solid set = scene.set();
        // coverage
        for (int i = 0; i < takes.size(); i++) {
            Take a = takes.get(i);
            if (a.to() <= a.from()) c.fail("coverage", a, a.from(), "the take is empty");
            if (i == 0 && a.from() != 0) c.fail("coverage", null, 0, "nothing films [0, " + a.from() + ")");
            if (i > 0 && takes.get(i - 1).to() != a.from()) c.fail("coverage", a, a.from(), "a gap or an overlap after " + takes.get(i - 1).name());
        }
        if (!takes.isEmpty() && takes.get(takes.size() - 1).to() < scene.end()) c.fail("coverage", null, scene.end(), "nothing films the end");

        Map<String, ShotStats> stats = new LinkedHashMap<>();
        for (Take k : takes) stats.put(k.name(), new ShotStats(k));
        JsonArray chunkFrames = new JsonArray();
        int chunkNo = 0, samples = 0;
        if (out != null) Files.createDirectories(out);
        Sample prev = null;
        ShotStats prevStats = null;
        int ti = 0;
        for (float t = Math.max(0, Math.round(from / dt) * dt); t < Math.min(scene.end(), to); t += dt) {
            while (ti < takes.size() - 1 && t >= takes.get(ti).to()) ti++;
            Take take = takes.get(ti);
            if (t < take.from() || t >= take.to()) continue;
            Shot shot = take.at(t);
            if (shot == null) continue;
            View view = View.of(shot);
            Map<String, Subject> subs = scene.subjects(t);
            List<Solid.Body> bodies = scene.bodies(t);
            Map<String, Sample.Seen> all = new LinkedHashMap<>();
            for (Subject s : subs.values()) if (s.shown()) all.put(s.id(), Sample.see(view, s, set, bodies, take));
            List<Sample.Seen> seen = new ArrayList<>();
            for (String id : take.subjects().apply(t)) {
                Subject s = subs.get(id);
                if (s == null) {
                    c.fail("subjects", take, t, "no subject named " + id);
                    continue;
                }
                if (!s.shown()) continue;
                seen.add(all.containsKey(id) ? all.get(id) : Sample.see(view, s, set, bodies, take));
            }
            boolean cut = prev == null || prev.take() != take;
            Sample s = new Sample(t, take, shot, view, cut, seen, all, bodies);
            if (cut && prev != null) {
                ShotStats done = stats.get(prev.take().name());
                for (Rule r : rules) r.take(c, done, prevStats);
                prevStats = done;
            }
            for (Rule r : rules) r.sample(c, s, prev);
            scene.sample(c, s);
            stats.get(take.name()).add(s, cut ? null : prev);
            samples++;
            if (out != null && frames) {
                JsonObject f = frame(s);
                JsonObject extra = scene.frame(t, take);
                if (extra != null) for (Map.Entry<String, JsonElement> e : extra.entrySet()) f.add(e.getKey(), e.getValue());
                chunkFrames.add(f);
                if (chunkFrames.size() >= chunk) {
                    Json.write(out.resolve(prefix + "_frames_" + chunkNo++ + ".json"), chunkFrames);
                    chunkFrames = new JsonArray();
                }
            }
            prev = s;
        }
        if (prev != null) for (Rule r : rules) r.take(c, stats.get(prev.take().name()), prevStats);
        List<ShotStats> shots = new ArrayList<>();
        for (Take k : takes) if (k.from() < Math.min(scene.end(), to) && k.to() > from) shots.add(stats.get(k.name()));
        for (Rule r : rules) r.end(c, scene, shots);
        scene.check(c);
        double secs = (System.nanoTime() - t0) / 1e9;
        String report = Report.text(scene, c, shots, rules, samples, secs);
        if (out != null) {
            if (frames && !chunkFrames.isEmpty()) Json.write(out.resolve(prefix + "_frames_" + chunkNo++ + ".json"), chunkFrames);
            Files.writeString(out.resolve(prefix + "_report.txt"), report);
            Json.write(out.resolve(prefix + "_critic.json"), Report.json(scene, c, shots));
            if (frames) {
                JsonObject tl = Report.json(scene, c, shots);
                tl.addProperty("end", scene.end());
                tl.addProperty("rate", Math.round(20 / dt));
                tl.addProperty("dt", dt);
                tl.addProperty("chunks", chunkNo);
                tl.addProperty("chunk", chunk);
                JsonObject extra = scene.header();
                if (extra != null) for (Map.Entry<String, JsonElement> e : extra.entrySet()) tl.add(e.getKey(), e.getValue());
                Json.write(out.resolve(prefix + "_timeline.json"), tl);
            }
        }
        return new Result(c, shots, report, samples, secs);
    }

    /** The engine's record of a frame: the camera, and how the critic saw each subject (the renderer's guides draw these). */
    static JsonObject frame(Sample s) {
        JsonObject o = new JsonObject();
        o.addProperty("t", s.t());
        o.addProperty("take", s.take().name());
        o.addProperty("cut", s.cut());
        o.add("eye", Json.vec(s.shot().eye()));
        o.add("aim", Json.vec(s.shot().lookAt()));
        o.addProperty("fov", s.shot().fov());
        o.addProperty("roll", s.shot().roll());
        JsonArray seen = new JsonArray();
        for (Sample.Seen v : s.all().values()) {
            if (v.behind() || !v.onScreen(1.3)) continue;
            JsonObject e = new JsonObject();
            e.addProperty("id", v.id());
            e.addProperty("x", v.x());
            e.addProperty("y", v.y());
            e.addProperty("top", v.top());
            e.addProperty("bottom", v.bottom());
            e.addProperty("fill", v.fill());
            e.addProperty("face", v.faceSide());
            if (v.hiddenBy() != null) e.addProperty("hidden", v.hiddenBy());
            if (s.seen().contains(v)) e.addProperty("mark", s.seen().indexOf(v));
            seen.add(e);
        }
        o.add("seen", seen);
        return o;
    }

    /** JSON helpers: vectors, and numbers to 4 places (frames are big). */
    public static final class Json {
        public static JsonArray vec(Vec3 p) {
            JsonArray a = new JsonArray();
            a.add(p.x);
            a.add(p.y);
            a.add(p.z);
            return a;
        }

        public static void write(Path file, JsonElement el) throws IOException {
            try (Writer out = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                com.google.gson.stream.JsonWriter w = new com.google.gson.stream.JsonWriter(out) {
                    @Override
                    public com.google.gson.stream.JsonWriter value(Number n) throws IOException {
                        if (n instanceof Integer || n instanceof Long) return super.value(n);
                        double d = n.doubleValue();
                        if (!Double.isFinite(d)) return super.value(0);
                        long q = Math.round(d * 10000);
                        if (q % 10000 == 0) return super.value(q / 10000);
                        StringBuilder b = new StringBuilder(16);
                        if (q < 0) { b.append('-'); q = -q; }
                        b.append(q / 10000).append('.');
                        String frac = Long.toString(10000 + q % 10000).substring(1);
                        int end = frac.length();
                        while (frac.charAt(end - 1) == '0') end--;
                        b.append(frac, 0, end);
                        return jsonValue(b.toString());
                    }
                };
                com.google.gson.internal.Streams.write(el, w);
            }
        }
    }
}
