package com.groid.cinematics.added.beast;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * GROID: a beast's GeckoLib skeleton and animations, read from its own geo and animation files and posed without a renderer, so the server knows where
 * its head, legs and tail are mid-move (the client's GeckoLib bones exist only on the client). The same sums as GeckoLib 4 ({@code RenderUtils}):
 * per bone, from its parent's frame: translate by its animated position (x mirrored), to its pivot, rotate Z then Y then X, back off the pivot. Bind
 * rotations and rotation keyframes go in with x and y negated, pivots and cubes with x mirrored, as GeckoLib bakes them; keyframes add to the bind pose.
 * Keyframes are interpolated linearly (catmull-rom and easings come out close enough for a hit box), a Molang expression counts as 0.
 * <p>
 * Model units: blocks, the model's own frame (front toward -z), before the renderer's scale and the entity's yaw ({@link BeastParts} applies those).
 */
public final class BeastRig {
    private static final Map<String, BeastRig> CACHE = new ConcurrentHashMap<>();

    /** A bone: its parent, pivot and bind rotation (GeckoLib's baked values), and its own cubes' bounds (blocks; null with no cubes). */
    record Bone(String name, String parent, Vector3f pivot, Vector3f rot, float[] bounds) {}

    /** One channel of keyframes: times (s) and values (rotation: radians, GeckoLib's signs; position: pixels, bedrock's). */
    record Track(float[] t, Vector3f[] v) {
        Vector3f at(float time, Vector3f out) {
            if (time <= t[0] || t.length == 1) return out.set(v[0]);
            for (int i = 1; i < t.length; i++)
                if (time < t[i]) {
                    float k = (time - t[i - 1]) / Math.max(1.0E-4F, t[i] - t[i - 1]);
                    return v[i - 1].lerp(v[i], k, out);
                }
            return out.set(v[t.length - 1]);
        }
    }

    record Anim(float length, boolean loop, Map<String, Track> rot, Map<String, Track> pos) {}

    final Map<String, Bone> bones = new HashMap<>();
    final Map<String, Anim> anims = new HashMap<>();

    private BeastRig() {}

    /** The rig for a model, read once: {@code geo} and {@code anim} under assets/groidcinematics/ (null if either is missing). */
    public static BeastRig of(String geo, String anim) {
        return CACHE.computeIfAbsent(geo + "|" + anim, k -> {
            try {
                BeastRig r = new BeastRig();
                r.readGeo(read(geo));
                r.readAnims(read(anim));
                return r;
            } catch (Exception e) {
                com.groid.cinematics.GroidCinematics.LOG.warn("[beast] no rig for {}: {}", geo, e.toString());
                return null;
            }
        });
    }

    private static JsonObject read(String path) throws Exception {
        try (InputStream in = BeastRig.class.getResourceAsStream("/assets/groidcinematics/" + path)) {
            if (in == null) throw new IllegalStateException("missing " + path);
            return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }

    private static float num(JsonElement e) {
        try {
            return e.getAsFloat();
        } catch (Exception ex) {   // a Molang expression
            return 0F;
        }
    }

    private static Vector3f vec(JsonElement e) {
        if (e.isJsonArray()) {
            JsonArray a = e.getAsJsonArray();
            return new Vector3f(num(a.get(0)), num(a.get(1)), num(a.get(2)));
        }
        if (e.isJsonObject()) {
            JsonObject o = e.getAsJsonObject();
            if (o.has("vector")) return vec(o.get("vector"));
            if (o.has("post")) return vec(o.get("post"));
            if (o.has("pre")) return vec(o.get("pre"));
        }
        float f = num(e);
        return new Vector3f(f, f, f);
    }

    private void readGeo(JsonObject json) {
        JsonObject g = json.getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
        for (JsonElement el : g.getAsJsonArray("bones")) {
            JsonObject b = el.getAsJsonObject();
            Vector3f p = b.has("pivot") ? vec(b.get("pivot")) : new Vector3f();
            Vector3f r = b.has("rotation") ? vec(b.get("rotation")) : new Vector3f();
            float[] bounds = null;
            if (b.has("cubes"))
                for (JsonElement ce : b.getAsJsonArray("cubes")) {
                    JsonObject c = ce.getAsJsonObject();
                    Vector3f o = vec(c.get("origin")), s = vec(c.get("size"));
                    // x mirrored as GeckoLib bakes it: the cube spans -(ox+sx)..-ox
                    float[] cb = {-(o.x + s.x) / 16F, o.y / 16F, o.z / 16F, -o.x / 16F, (o.y + s.y) / 16F, (o.z + s.z) / 16F};
                    if (bounds == null) bounds = cb;
                    else for (int i = 0; i < 3; i++) {
                        bounds[i] = Math.min(bounds[i], cb[i]);
                        bounds[i + 3] = Math.max(bounds[i + 3], cb[i + 3]);
                    }
                }
            String name = b.get("name").getAsString();
            bones.put(name, new Bone(name, b.has("parent") ? b.get("parent").getAsString() : null,
                    new Vector3f(-p.x / 16F, p.y / 16F, p.z / 16F),
                    new Vector3f((float) Math.toRadians(-r.x), (float) Math.toRadians(-r.y), (float) Math.toRadians(r.z)), bounds));
        }
    }

    private void readAnims(JsonObject json) {
        for (Map.Entry<String, JsonElement> ae : json.getAsJsonObject("animations").entrySet()) {
            JsonObject a = ae.getValue().getAsJsonObject();
            float len = a.has("animation_length") ? num(a.get("animation_length")) : 0F;
            boolean loop = a.has("loop") && a.get("loop").isJsonPrimitive() && a.get("loop").getAsJsonPrimitive().isBoolean() && a.get("loop").getAsBoolean();
            Map<String, Track> rot = new HashMap<>(), pos = new HashMap<>();
            if (a.has("bones"))
                for (Map.Entry<String, JsonElement> be : a.getAsJsonObject("bones").entrySet()) {
                    JsonObject ch = be.getValue().getAsJsonObject();
                    if (ch.has("rotation")) {
                        Track t = track(ch.get("rotation"));
                        for (Vector3f v : t.v()) v.set((float) Math.toRadians(-v.x), (float) Math.toRadians(-v.y), (float) Math.toRadians(v.z));
                        rot.put(be.getKey(), t);
                    }
                    if (ch.has("position")) pos.put(be.getKey(), track(ch.get("position")));
                    len = Math.max(len, last(rot.get(be.getKey())));
                    len = Math.max(len, last(pos.get(be.getKey())));
                }
            anims.put(ae.getKey(), new Anim(len, loop, rot, pos));
        }
    }

    private static float last(Track t) {
        return t == null ? 0F : t.t()[t.t().length - 1];
    }

    private static Track track(JsonElement e) {
        if (e.isJsonObject() && !e.getAsJsonObject().has("vector") && !e.getAsJsonObject().has("post")) {
            List<Map.Entry<Float, Vector3f>> keys = new ArrayList<>();
            for (Map.Entry<String, JsonElement> k : e.getAsJsonObject().entrySet()) {
                try {
                    keys.add(Map.entry(Float.parseFloat(k.getKey()), vec(k.getValue())));
                } catch (NumberFormatException ignored) {}
            }
            keys.sort(Map.Entry.comparingByKey());
            if (!keys.isEmpty()) {
                float[] t = new float[keys.size()];
                Vector3f[] v = new Vector3f[keys.size()];
                for (int i = 0; i < t.length; i++) {
                    t[i] = keys.get(i).getKey();
                    v[i] = keys.get(i).getValue();
                }
                return new Track(t, v);
            }
        }
        return new Track(new float[] {0F}, new Vector3f[] {vec(e)});
    }

    public boolean has(String anim) {
        return anim != null && anims.containsKey(anim);
    }

    public float length(String anim) {
        Anim a = anims.get(anim);
        return a == null ? 0F : a.length();
    }

    /** The bone's frame (model blocks) in {@code anim} at {@code time} seconds (no animation: the bind pose). */
    Matrix4f pose(String bone, Anim anim, float time, Map<String, Matrix4f> memo) {
        Matrix4f m = memo.get(bone);
        if (m != null) return m;
        Bone b = bones.get(bone);
        if (b == null) return new Matrix4f();
        m = b.parent() != null && bones.containsKey(b.parent()) ? new Matrix4f(pose(b.parent(), anim, time, memo)) : new Matrix4f();
        Vector3f rot = new Vector3f(b.rot()), tmp = new Vector3f();
        if (anim != null) {
            Track r = anim.rot().get(bone), p = anim.pos().get(bone);
            if (r != null) rot.add(r.at(time, tmp));
            if (p != null) {
                p.at(time, tmp);
                m.translate(-tmp.x / 16F, tmp.y / 16F, tmp.z / 16F);
            }
        }
        m.translate(b.pivot());
        m.rotateZ(rot.z).rotateY(rot.y).rotateX(rot.x);
        m.translate(-b.pivot().x, -b.pivot().y, -b.pivot().z);
        memo.put(bone, m);
        return m;
    }

    /** The middle of the named bones' cubes (model blocks), posed; null if none of them has cubes. */
    public Vector3f centre(List<String> names, String animName, float time, Map<String, Matrix4f> memo) {
        Anim anim = animName == null ? null : anims.get(animName);
        Vector3f sum = new Vector3f();
        int n = 0;
        for (String name : names) {
            Bone b = bones.get(name);
            if (b == null || b.bounds() == null) continue;
            float[] c = b.bounds();
            Vector3f mid = new Vector3f((c[0] + c[3]) / 2F, (c[1] + c[4]) / 2F, (c[2] + c[5]) / 2F);
            pose(name, anim, time, memo).transformPosition(mid);
            sum.add(mid);
            n++;
        }
        return n == 0 ? null : sum.div(n);
    }

    /** The named bones' cubes' extent in the bind pose (model blocks): {width, height}, width the larger of x and z. */
    public float[] size(List<String> names) {
        float[] u = null;
        for (String name : names) {
            Bone b = bones.get(name);
            if (b == null || b.bounds() == null) continue;
            if (u == null) u = b.bounds().clone();
            else for (int i = 0; i < 3; i++) {
                u[i] = Math.min(u[i], b.bounds()[i]);
                u[i + 3] = Math.max(u[i + 3], b.bounds()[i + 3]);
            }
        }
        if (u == null) return new float[] {1F, 1F};
        return new float[] {Math.max(u[3] - u[0], u[5] - u[2]), u[4] - u[1]};
    }
}
