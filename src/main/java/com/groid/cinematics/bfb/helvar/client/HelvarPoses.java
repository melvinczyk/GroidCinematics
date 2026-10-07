package com.groid.cinematics.bfb.helvar.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.groid.cinematics.GroidCinematics;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Helvar's cutscene poses ({@code animations/helvar_cine.json}, written by tools/gen_helvar_anims.py and viewable in
 * Blockbench): per bone a rotation in degrees from rest (Blockbench's sense) and a position offset. A scene asks for a
 * {@link Pose}: two of them blended, how much of it covers his own animation, and small living touches on top (breath, a
 * turn of the head), all from its clock.
 */
public final class HelvarPoses {
    /** Bone -> {rx, ry, rz, px, py, pz}. */
    private static Map<String, Map<String, float[]>> poses;

    private HelvarPoses() {}

    public static Map<String, float[]> get(String name) {
        if (poses == null) load();
        Map<String, float[]> p = poses.get(name);
        return p == null ? poses.getOrDefault("rest", Map.of()) : p;
    }

    private static void load() {
        poses = new HashMap<>();
        try {
            var res = Minecraft.getInstance().getResourceManager().getResource(GroidCinematics.id("animations/helvar_cine.json"));
            if (res.isEmpty()) {
                GroidCinematics.LOG.warn("[cine] no Helvar poses");
                return;
            }
            try (var in = new InputStreamReader(res.get().open(), StandardCharsets.UTF_8)) {
                JsonObject anims = JsonParser.parseReader(in).getAsJsonObject().getAsJsonObject("animations");
                for (var e : anims.entrySet()) {
                    Map<String, float[]> bones = new LinkedHashMap<>();
                    for (var b : e.getValue().getAsJsonObject().getAsJsonObject("bones").entrySet()) {
                        JsonObject o = b.getValue().getAsJsonObject();
                        if (!o.has("rotation")) continue;
                        float[] v = new float[6];
                        read(o.get("rotation"), v, 0);
                        if (o.has("position")) read(o.get("position"), v, 3);
                        bones.put(b.getKey(), v);
                    }
                    poses.put(e.getKey().replace("helvar.", ""), bones);
                }
            }
        } catch (Exception ex) {
            GroidCinematics.LOG.error("[cine] bad Helvar poses", ex);
        }
    }

    private static void read(JsonElement el, float[] v, int at) {
        JsonArray a = el.getAsJsonArray();
        for (int i = 0; i < 3; i++) v[at + i] = a.get(i).getAsFloat();
    }

    /**
     * What a scene wants of him this frame: pose {@code a} turning into {@code b} ({@code k} 0..1, eased here), covering his
     * own animation by {@code weight}; plus additions in degrees per bone (breath, the head following someone).
     */
    public static final class Pose {
        public String a = "rest", b = "rest";
        public float k, weight;
        public final Map<String, float[]> add = new HashMap<>();

        public Pose(String a, String b, float k, float weight) {
            this.a = a;
            this.b = b;
            this.k = k;
            this.weight = weight;
        }

        /** True: no pose, only the additions, laid on his own animation (a head lifting while he lies as he fell). */
        public boolean additive;

        public static Pose hold(String a, float weight) {
            return new Pose(a, a, 0, weight);
        }

        public static Pose additions(float weight) {
            Pose p = new Pose("rest", "rest", 0, weight);
            p.additive = true;
            return p;
        }

        public Pose plus(String bone, float rx, float ry, float rz) {
            float[] v = add.computeIfAbsent(bone, x -> new float[6]);
            v[0] += rx;
            v[1] += ry;
            v[2] += rz;
            return this;
        }

        /** A slow breath (the chest and head rising and settling), {@code time} in ticks. */
        public Pose breathe(float time, float depth) {
            float s = Mth.sin(time * 0.075F);
            return plus("chest", -1.6F * depth * s, 0, 0).plus("head", 1.0F * depth * s, 0, 0).plus("arm_L", 0.8F * depth * s, 0, 0);
        }

        /** The bones and their final values (degrees / pixels, Blockbench's sense). */
        public Map<String, float[]> resolve() {
            Map<String, float[]> pa = get(a), pb = get(b);
            float e = k * k * (3 - 2 * k);
            Map<String, float[]> out = new HashMap<>();
            for (var en : pa.entrySet()) {
                float[] va = en.getValue(), vb = pb.getOrDefault(en.getKey(), va), v = new float[6];
                for (int i = 0; i < 6; i++) v[i] = Mth.lerp(e, va[i], vb[i]);
                out.put(en.getKey(), v);
            }
            for (var en : pb.entrySet()) {
                if (out.containsKey(en.getKey())) continue;
                float[] vb = en.getValue(), v = new float[6];
                for (int i = 0; i < 6; i++) v[i] = e * vb[i];
                out.put(en.getKey(), v);
            }
            for (var en : add.entrySet()) {
                float[] v = out.computeIfAbsent(en.getKey(), x -> new float[6]);
                for (int i = 0; i < 6; i++) v[i] += en.getValue()[i];
            }
            return out;
        }
    }
}
