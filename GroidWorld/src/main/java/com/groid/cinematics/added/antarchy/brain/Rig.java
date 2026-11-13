package com.groid.cinematics.added.antarchy.brain;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4d;
import org.joml.Vector3d;

/**
 * GROID: a boss's GeckoLib model posed on the server, so a hit lands where the limb is on the frame the clip shows it (docs/ANTARCHY_OVERHAUL.md, the
 * brain). Reads the same {@code geo} and {@code animation} files the client draws and evaluates them the way GeckoLib 4.8 does: a keyframe's segment
 * runs from the previous key's value with the destination key's easing; {@code catmullrom} is GeckoLib's spline with p0 = p1 and p3 = the next key;
 * rotations add to the bone's rest rotation; x is mirrored (pivots, cubes, x and y rotations) and positions translate by (-x, y, z). The entity
 * renderer turns the model by 180 - body yaw and scales it. Layers: the earlier ones (idle) under the later ones (the action), per bone and channel.
 */
public final class Rig {
    private static final Map<String, Rig> CACHE = new ConcurrentHashMap<>();

    private final Map<String, Bone> bones = new LinkedHashMap<>();
    private final Map<String, Clip> clips = new HashMap<>();

    /** One playing clip: its name and time in seconds (looping clips wrap). */
    public record Layer(String clip, double seconds) {}

    private record Key(double time, double[] value, boolean spline, String easing, double arg) {
        Key(double time, double[] value, boolean spline) {
            this(time, value, spline, null, Double.NaN);
        }
    }

    /** GeckoLib's EasingType on u in [0, 1] (the destination key's easing shapes its segment; linear keys only). */
    static double ease(String name, double arg, double u) {
        if (name == null || name.equals("linear")) return u;
        java.util.function.DoubleUnaryOperator f;
        String n = name.toLowerCase(java.util.Locale.ROOT);
        double a = Double.isNaN(arg) ? 1 : arg;
        if (n.contains("sine")) f = x -> 1 - Math.cos(x * Math.PI / 2);
        else if (n.contains("quad")) f = x -> x * x;
        else if (n.contains("cubic")) f = x -> x * x * x;
        else if (n.contains("quart")) f = x -> x * x * x * x;
        else if (n.contains("quint")) f = x -> x * x * x * x * x;
        else if (n.contains("expo")) f = x -> x == 0 ? 0 : Math.pow(2, 10 * x - 10);
        else if (n.contains("circ")) f = x -> 1 - Math.sqrt(Math.max(0, 1 - x * x));
        else if (n.contains("back")) { double k = a * 1.70158; f = x -> x * x * ((k + 1) * x - k); }
        else if (n.contains("elastic")) f = x -> 1 - Math.pow(Math.cos(x * Math.PI / 2), 3) * Math.cos(x * a * Math.PI);
        else f = x -> x;
        if (name.startsWith("easeInOut")) return u < 0.5 ? f.applyAsDouble(2 * u) / 2 : 1 - f.applyAsDouble((1 - u) * 2) / 2;
        if (name.startsWith("easeOut")) return 1 - f.applyAsDouble(1 - u);
        return f.applyAsDouble(u);
    }

    private record Channel(List<Key> keys) {
        double[] at(double t) {
            Key first = keys.get(0);
            if (keys.size() == 1 || t <= first.time) return first.value;
            for (int i = 1; i < keys.size(); i++) {
                Key k = keys.get(i);
                if (t <= k.time) {
                    Key prev = keys.get(i - 1);
                    double len = k.time - prev.time;
                    double u = len <= 1e-9 ? 1 : (t - prev.time) / len;
                    double[] out = new double[3];
                    double[] next = i + 1 < keys.size() ? keys.get(i + 1).value : k.value;
                    for (int c = 0; c < 3; c++) {
                        double p1 = prev.value[c], p2 = k.value[c];
                        out[c] = k.spline ? spline(u, p1, p1, p2, next[c]) : p1 + (p2 - p1) * ease(k.easing, k.arg, u);
                    }
                    return out;
                }
            }
            return keys.get(keys.size() - 1).value;
        }
    }

    private record BoneAnim(Channel rot, Channel pos, Channel scale) {}

    private record Clip(double length, boolean loop, Map<String, BoneAnim> bones) {}

    private static final class Bone {
        final String name, parent;
        final double[] pivot, rest;     // pivot as GeckoLib holds it (x mirrored), rest rotation in file degrees

        Bone(String name, String parent, double[] pivot, double[] rest) {
            this.name = name;
            this.parent = parent;
            this.pivot = pivot;
            this.rest = rest;
        }
    }

    /** A pose: every bone's model-space matrix (blocks, GeckoLib space, before the entity's turn and scale). */
    public final class Pose {
        private final Map<String, Matrix4d> world = new HashMap<>();
        private final double yaw, scale;
        private final Vec3 origin;

        private Pose(Vec3 origin, double bodyYaw, double scale, List<Layer> layers, Map<String, double[]> extra) {
            this.origin = origin;
            this.yaw = bodyYaw;
            this.scale = scale;
            for (Bone b : bones.values()) {
                double[] rot = null, pos = null, scl = null;
                for (Layer l : layers) {
                    Clip c = clips.get(l.clip);
                    if (c == null) continue;
                    BoneAnim a = c.bones.get(b.name);
                    if (a == null) continue;
                    double t = c.loop && c.length > 0 ? l.seconds % c.length : Math.min(l.seconds, c.length);
                    if (a.rot != null) rot = a.rot.at(t);
                    if (a.pos != null) pos = a.pos.at(t);
                    if (a.scale != null) scl = a.scale.at(t);
                }
                double rx = b.rest[0] + (rot == null ? 0 : rot[0]), ry = b.rest[1] + (rot == null ? 0 : rot[1]), rz = b.rest[2] + (rot == null ? 0 : rot[2]);
                double[] add = extra.get(b.name);
                if (add != null) {
                    rx += add[0];
                    ry += add[1];
                    rz += add[2];
                }
                Matrix4d m = b.parent == null ? new Matrix4d() : new Matrix4d(world.get(b.parent));
                if (pos != null) m.translate(-pos[0] / 16, pos[1] / 16, pos[2] / 16);
                m.translate(b.pivot[0] / 16, b.pivot[1] / 16, b.pivot[2] / 16);
                m.rotateZ(Math.toRadians(rz)).rotateY(Math.toRadians(-ry)).rotateX(Math.toRadians(-rx));
                if (scl != null) m.scale(scl[0], scl[1], scl[2]);
                m.translate(-b.pivot[0] / 16, -b.pivot[1] / 16, -b.pivot[2] / 16);
                world.put(b.name, m);
            }
        }

        /** Where a point of the model (file pixels, as Blockbench shows it, at rest in that bone) is in the world now. */
        public Vec3 point(String bone, double fx, double fy, double fz) {
            Matrix4d m = world.get(bone);
            Vector3d v = new Vector3d(-fx / 16, fy / 16, fz / 16);
            if (m != null) m.transformPosition(v);
            v.mul(scale);
            new Matrix4d().rotateY(Math.toRadians(180 - yaw)).transformPosition(v);
            return origin.add(v.x, v.y, v.z);
        }

        /** The bone's pivot in the world. */
        public Vec3 pivot(String bone) {
            Bone b = bones.get(bone);
            return b == null ? origin : point(bone, -b.pivot[0], b.pivot[1], b.pivot[2]);
        }
    }

    private Rig(JsonObject geo, JsonObject anims) {
        JsonObject g = geo.getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
        for (JsonElement e : g.getAsJsonArray("bones")) {
            JsonObject o = e.getAsJsonObject();
            double[] p = vec(o.get("pivot"));
            double[] r = o.has("rotation") ? vec(o.get("rotation")) : new double[3];
            bones.put(o.get("name").getAsString(), new Bone(o.get("name").getAsString(), o.has("parent") ? o.get("parent").getAsString() : null,
                    new double[] {-p[0], p[1], p[2]}, r));
        }
        JsonObject all = anims.getAsJsonObject("animations");
        for (Map.Entry<String, JsonElement> e : all.entrySet()) {
            JsonObject a = e.getValue().getAsJsonObject();
            Map<String, BoneAnim> map = new HashMap<>();
            double length = a.has("animation_length") ? a.get("animation_length").getAsDouble() : 0;
            boolean loop = a.has("loop") && a.get("loop").isJsonPrimitive() && a.get("loop").getAsJsonPrimitive().isBoolean() && a.get("loop").getAsBoolean();
            if (a.has("bones"))
                for (Map.Entry<String, JsonElement> be : a.getAsJsonObject("bones").entrySet()) {
                    JsonObject ch = be.getValue().getAsJsonObject();
                    map.put(be.getKey(), new BoneAnim(channel(ch.get("rotation")), channel(ch.get("position")), channel(ch.get("scale"))));
                }
            clips.put(e.getKey(), new Clip(length, loop, map));
        }
    }

    /** The rig for a model and its animations (paths under assets/groidcinematics/), read once. */
    public static Rig of(String geoPath, String animPath) {
        return CACHE.computeIfAbsent(geoPath + "|" + animPath, k -> new Rig(read(geoPath), read(animPath)));
    }

    public boolean has(String clip) {
        return clips.containsKey(clip);
    }

    public double length(String clip) {
        Clip c = clips.get(clip);
        return c == null ? 0 : c.length;
    }

    public Pose pose(Entity entity, double bodyYaw, double scale, List<Layer> layers) {
        return new Pose(entity.position(), bodyYaw, scale, layers, Map.of());
    }

    /** A pose at any origin (reach tables: the body at the origin facing yaw 0). */
    public Pose pose(Vec3 origin, double bodyYaw, double scale, List<Layer> layers, Map<String, double[]> extra) {
        return new Pose(origin, bodyYaw, scale, layers, extra);
    }

    /** {@code extra}: degrees added to a bone's rotation (file sense), as a model's code adds them on the client. */
    public Pose pose(Entity entity, double bodyYaw, double scale, List<Layer> layers, Map<String, double[]> extra) {
        return new Pose(entity.position(), bodyYaw, scale, layers, extra);
    }

    public static List<Layer> layers(Object... clipThenSeconds) {
        List<Layer> out = new ArrayList<>();
        for (int i = 0; i + 1 < clipThenSeconds.length; i += 2)
            if (clipThenSeconds[i] != null) out.add(new Layer((String) clipThenSeconds[i], ((Number) clipThenSeconds[i + 1]).doubleValue()));
        return out;
    }

    private static double spline(double d, double p0, double p1, double p2, double p3) {
        return 0.5 * (2 * p1 + (p2 - p0) * d + (2 * p0 - 5 * p1 + 4 * p2 - p3) * d * d + (3 * p1 - p0 - 3 * p2 + p3) * d * d * d);
    }

    private static Channel channel(JsonElement e) {
        if (e == null) return null;
        List<Key> keys = new ArrayList<>();
        if (e.isJsonArray() || e.isJsonPrimitive()) {
            keys.add(new Key(0, vec(e), false));
        } else {
            JsonObject o = e.getAsJsonObject();
            if (o.has("vector") && !o.has("0.0") && !o.has("0")) {
                keys.add(new Key(0, vec(o.get("vector")), false));
            } else {
                List<Map.Entry<String, JsonElement>> entries = new ArrayList<>(o.entrySet());
                entries.sort((a, b) -> Double.compare(Double.parseDouble(a.getKey()), Double.parseDouble(b.getKey())));
                for (Map.Entry<String, JsonElement> k : entries) {
                    double t = Double.parseDouble(k.getKey());
                    JsonElement v = k.getValue();
                    if (v.isJsonArray()) {
                        keys.add(new Key(t, vec(v), false));
                        continue;
                    }
                    JsonObject kv = v.getAsJsonObject();
                    boolean spline = kv.has("lerp_mode") && "catmullrom".equals(kv.get("lerp_mode").getAsString());
                    if (kv.has("pre")) keys.add(new Key(t == 0 ? 0 : t - 0.001, vec(unwrap(kv.get("pre"))), false));
                    if (kv.has("post")) keys.add(new Key(t, vec(unwrap(kv.get("post"))), spline));
                    else if (kv.has("vector")) keys.add(new Key(t, vec(kv.get("vector")), spline, kv.has("easing") ? kv.get("easing").getAsString() : null,
                            kv.has("easingArgs") && kv.getAsJsonArray("easingArgs").size() > 0 ? kv.getAsJsonArray("easingArgs").get(0).getAsDouble() : Double.NaN));
                }
            }
        }
        return keys.isEmpty() ? null : new Channel(keys);
    }

    private static JsonElement unwrap(JsonElement e) {
        return e.isJsonObject() && e.getAsJsonObject().has("vector") ? e.getAsJsonObject().get("vector") : e;
    }

    private static double[] vec(JsonElement e) {
        if (e.isJsonPrimitive()) {
            double v = num(e);
            return new double[] {v, v, v};
        }
        JsonArray a = e.getAsJsonArray();
        return new double[] {num(a.get(0)), num(a.get(1)), num(a.get(2))};
    }

    private static double num(JsonElement e) {
        try {
            return e.getAsDouble();
        } catch (RuntimeException ex) {
            return 0;     // Molang: none in the Antarchy clips
        }
    }

    private static JsonObject read(String path) {
        String full = "/assets/groidcinematics/" + path;
        try (InputStream in = Rig.class.getResourceAsStream(full)) {
            if (in == null) throw new IllegalStateException("no " + full);
            return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (java.io.IOException ex) {
            throw new IllegalStateException("reading " + full, ex);
        }
    }
}
