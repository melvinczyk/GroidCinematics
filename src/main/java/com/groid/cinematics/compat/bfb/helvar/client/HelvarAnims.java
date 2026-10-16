package com.groid.cinematics.compat.bfb.helvar.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.groid.cinematics.GroidCinematics;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Helvar's animations, sampled by us at any time (GeckoLib can only play them from their start): his own (Block Factory's
 * {@code knight_boss.animation.json}: the throne, the thrown sword, his walk, his deaths) and ours
 * ({@code groidcinematics:animations/helvar_cine.json}, from tools/gen_helvar_anims.py). A scene builds a {@link Frame} from
 * them (a clip at a time, crossfaded into another, gestures laid on top) and {@link HelvarModel} puts it on his bones.
 * Values are kept in Blockbench's sense: rotations in degrees, positions in pixels, scale.
 */
public final class HelvarAnims {
    private static final ResourceLocation BFB = new ResourceLocation("block_factorys_bosses", "anim_bosses_rise/entity/knight_boss.animation.json");
    private static final ResourceLocation OURS = GroidCinematics.id("animations/helvar_cine.json");
    /** Clips we use of his (the 3.6 MB file is read once, only these kept). */
    private static final Set<String> WANTED = Set.of("intro_animation", "animation.intro_animation_pose", "animation.walk", "animation.idle1",
            "animation.idle2", "fake_death_cinematic", "resurrection_cinematic_camera zoom_out", "revenge_to_death", "animation.thurst",
            "knockdown_idle", "revenge_idle", "animation.introduction_attack", "animation.heavy_attack_idle_1", "Light_attack_1_idle_1",
            "idle_1_to_knockdown", "knockdown_to_idle_1", "animation.general_stuck");

    /** One channel: key times (s) and values. */
    private record Track(float[] t, float[][] v, boolean[] smooth) {
        float[] at(float time, float[] out) {
            int n = t.length;
            if (n == 0) return out;
            if (time <= t[0] || n == 1) return copy(v[0], out);
            if (time >= t[n - 1]) return copy(v[n - 1], out);
            int i = 0;
            while (i < n - 2 && t[i + 1] <= time) i++;
            float k = (time - t[i]) / Math.max(1e-6F, t[i + 1] - t[i]);
            if (smooth[i + 1] || smooth[i]) {
                float[] p0 = v[Math.max(0, i - 1)], p1 = v[i], p2 = v[i + 1], p3 = v[Math.min(n - 1, i + 2)];
                for (int c = 0; c < 3; c++) out[c] = catmull(p0[c], p1[c], p2[c], p3[c], k);
            } else {
                for (int c = 0; c < 3; c++) out[c] = Mth.lerp(k, v[i][c], v[i + 1][c]);
            }
            return out;
        }

        private static float[] copy(float[] a, float[] out) {
            System.arraycopy(a, 0, out, 0, 3);
            return out;
        }

        private static float catmull(float p0, float p1, float p2, float p3, float k) {
            float k2 = k * k, k3 = k2 * k;
            return 0.5F * (2 * p1 + (-p0 + p2) * k + (2 * p0 - 5 * p1 + 4 * p2 - p3) * k2 + (-p0 + 3 * p1 - 3 * p2 + p3) * k3);
        }
    }

    /** A bone's three tracks (any may be null). */
    private record BoneAnim(Track rot, Track pos, Track scale) {}

    public record Clip(String name, float length, Map<String, BoneAnim> bones) {}

    private static Map<String, Clip> clips;

    private HelvarAnims() {}

    public static Clip clip(String name) {
        if (clips == null) load();
        return clips.get(name);
    }

    public static float length(String name) {
        Clip c = clip(name);
        return c == null ? 0 : c.length;
    }

    private static void load() {
        clips = new HashMap<>();
        read(BFB, false);
        read(OURS, true);
        GroidCinematics.LOG.info("[cine] Helvar animations: {}", clips.keySet());
    }

    private static void read(ResourceLocation at, boolean all) {
        try {
            var res = Minecraft.getInstance().getResourceManager().getResource(at);
            if (res.isEmpty()) {
                GroidCinematics.LOG.warn("[cine] no animations at {}", at);
                return;
            }
            try (var in = new InputStreamReader(res.get().open(), StandardCharsets.UTF_8)) {
                JsonObject anims = JsonParser.parseReader(in).getAsJsonObject().getAsJsonObject("animations");
                for (var e : anims.entrySet()) {
                    if (!all && !WANTED.contains(e.getKey())) continue;
                    JsonObject a = e.getValue().getAsJsonObject();
                    Map<String, BoneAnim> bones = new HashMap<>();
                    float len = a.has("animation_length") ? a.get("animation_length").getAsFloat() : 0;
                    if (a.has("bones")) {
                        for (var b : a.getAsJsonObject("bones").entrySet()) {
                            JsonObject o = b.getValue().getAsJsonObject();
                            Track r = track(o.get("rotation")), p = track(o.get("position")), s = track(o.get("scale"));
                            bones.put(b.getKey(), new BoneAnim(r, p, s));
                            for (Track tr : new Track[]{r, p, s}) if (tr != null && tr.t.length > 0) len = Math.max(len, tr.t[tr.t.length - 1]);
                        }
                    }
                    clips.put(e.getKey().startsWith("helvar.") ? e.getKey().substring(7) : e.getKey(), new Clip(e.getKey(), len, bones));
                }
            }
        } catch (Exception ex) {
            GroidCinematics.LOG.error("[cine] bad animations at {}", at, ex);
        }
    }

    private static float num(JsonElement e) {
        try {
            return e.getAsFloat();
        } catch (Exception ex) {
            return 0;
        }
    }

    private static float[] vec(JsonElement e) {
        if (e.isJsonPrimitive()) {
            float f = num(e);
            return new float[]{f, f, f};
        }
        if (e.isJsonObject()) {
            JsonObject o = e.getAsJsonObject();
            if (o.has("vector")) return vec(o.get("vector"));
            if (o.has("post")) return vec(o.get("post"));
            if (o.has("pre")) return vec(o.get("pre"));
        }
        JsonArray a = e.getAsJsonArray();
        return new float[]{num(a.get(0)), num(a.get(1)), num(a.get(2))};
    }

    private static Track track(JsonElement e) {
        if (e == null) return null;
        if (e.isJsonArray() || e.isJsonPrimitive() || (e.isJsonObject() && e.getAsJsonObject().has("vector"))) {
            return new Track(new float[]{0}, new float[][]{vec(e)}, new boolean[]{false});
        }
        List<Map.Entry<String, JsonElement>> keys = new ArrayList<>(e.getAsJsonObject().entrySet());
        keys.sort((x, y) -> Float.compare(Float.parseFloat(x.getKey()), Float.parseFloat(y.getKey())));
        // a key with "pre" and "post" is an instant switch: the pre value just before its time, the post value at it (as
        // GeckoLib reads them)
        List<Float> ts = new ArrayList<>();
        List<float[]> vs = new ArrayList<>();
        List<Boolean> sms = new ArrayList<>();
        for (Map.Entry<String, JsonElement> en : keys) {
            float time = Float.parseFloat(en.getKey());
            JsonElement k = en.getValue();
            boolean smooth = false;
            if (k.isJsonObject()) {
                JsonObject o = k.getAsJsonObject();
                String mode = o.has("lerp_mode") ? o.get("lerp_mode").getAsString() : o.has("easing") ? o.get("easing").getAsString() : "";
                smooth = mode.contains("catmull");
                if (o.has("pre") && o.has("post")) {
                    if (time > 0) {
                        ts.add(time - 0.001F);
                        vs.add(vec(o.get("pre")));
                        sms.add(false);
                    }
                    ts.add(time);
                    vs.add(vec(o.get("post")));
                    sms.add(smooth);
                    continue;
                }
            }
            ts.add(time);
            vs.add(vec(k));
            sms.add(smooth);
        }
        float[] t = new float[ts.size()];
        float[][] v = new float[ts.size()][];
        boolean[] sm = new boolean[ts.size()];
        for (int i = 0; i < t.length; i++) {
            t[i] = ts.get(i);
            v[i] = vs.get(i);
            sm[i] = sms.get(i);
        }
        return new Track(t, v, sm);
    }

    // ------------------------------------------------------------------ frames

    /** Bone -> {rx, ry, rz, px, py, pz, sx, sy, sz}: a whole body's pose, every bone named given (the rest at rest). */
    public static final class Frame {
        final Map<String, float[]> bones = new HashMap<>();
        /** How much of it covers his own live animation (1: all of it). */
        public float weight = 1;
        /** True: only offsets, added to whatever he is doing (no bone reset). */
        public boolean additive;

        float[] bone(String name) {
            return bones.computeIfAbsent(name, n -> rest(n).clone());
        }

        /** A clip at {@code time} seconds (held at its ends). */
        public static Frame of(String clip, float time) {
            Frame f = new Frame();
            f.sample(clip, time, 1);
            return f;
        }

        /** Mixes {@code clip} at {@code time} in by {@code k} (0: as it was, 1: wholly the clip). */
        public Frame mix(String clip, float time, float k) {
            if (k <= 0) return this;
            Frame o = of(clip, time);
            for (String b : o.bones.keySet()) bone(b);
            for (var e : bones.entrySet()) {
                float[] a = e.getValue(), b = o.bones.getOrDefault(e.getKey(), rest(e.getKey()));
                for (int i = 0; i < 9; i++) a[i] = Mth.lerp(k, a[i], b[i]);
            }
            return this;
        }

        /** Mixes {@code clip} in by {@code k}, on these bones only (a posture for the upper body over a walk). */
        public Frame mixBones(String clip, float time, float k, String... names) {
            if (k <= 0) return this;
            Frame o = of(clip, time);
            for (String n : names) {
                float[] a = bone(n), b = o.bones.getOrDefault(n, rest(n));
                for (int i = 0; i < 9; i++) a[i] = Mth.lerp(k, a[i], b[i]);
            }
            return this;
        }

        public static final String[] UPPER = {"chest", "head", "arm_L", "arm_R", "left_hand", "right_hand", "sword", "cape", "cape_001", "cape_002"};

        /** Adds an authored pose (offsets from rest) on top, by {@code k}: a gesture. */
        public Frame add(String clip, float time, float k) {
            if (k <= 0) return this;
            Clip c = clip(clip);
            if (c == null) return this;
            float[] tmp = new float[3];
            for (var e : c.bones.entrySet()) {
                BoneAnim ba = e.getValue();
                if (ba.rot == null) continue;
                ba.rot.at(time, tmp);
                float[] v = bone(e.getKey());
                v[0] += k * tmp[0];
                v[1] += k * tmp[1];
                v[2] += k * tmp[2];
            }
            return this;
        }

        /** Adds degrees to one bone. */
        public Frame turn(String bone, float rx, float ry, float rz) {
            float[] v = bone(bone);
            v[0] += rx;
            v[1] += ry;
            v[2] += rz;
            return this;
        }

        /** Adds pixels to one bone's position. */
        public Frame shift(String bone, float x, float y, float z) {
            float[] v = bone(bone);
            v[3] += x;
            v[4] += y;
            v[5] += z;
            return this;
        }

        public Frame scale(String bone, float s) {
            float[] v = bone(bone);
            v[6] = v[7] = v[8] = s;
            return this;
        }

        /** A slow breath. */
        public Frame breathe(float ticks, float depth) {
            float s = Mth.sin(ticks * 0.075F);
            return turn("chest", -1.6F * depth * s, 0, 0).turn("head", 1.0F * depth * s, 0, 0);
        }

        private void sample(String clip, float time, float k) {
            Clip c = clip(clip);
            if (c == null) return;
            float[] tmp = new float[3];
            for (var e : c.bones.entrySet()) {
                float[] v = bone(e.getKey());
                BoneAnim ba = e.getValue();
                if (ba.rot != null) {
                    ba.rot.at(time, tmp);
                    v[0] = tmp[0];
                    v[1] = tmp[1];
                    v[2] = tmp[2];
                }
                if (ba.pos != null) {
                    ba.pos.at(time, tmp);
                    v[3] = tmp[0];
                    v[4] = tmp[1];
                    v[5] = tmp[2];
                }
                if (ba.scale != null) {
                    ba.scale.at(time, tmp);
                    v[6] = tmp[0];
                    v[7] = tmp[1];
                    v[8] = tmp[2];
                } else if (HIDDEN.contains(e.getKey()) && (ba.rot != null || ba.pos != null)) {
                    // a prop the clip moves but never scales is there at its own size (the intro's sword2, in the dead challenger:
                    // Block Factory shows it, and it was drawn invisible here)
                    v[6] = v[7] = v[8] = 1;
                }
            }
        }
    }

    static final float[] REST = {0, 0, 0, 0, 0, 0, 1, 1, 1};
    static final float[] HIDDEN_REST = {0, 0, 0, 0, 0, 0, 0, 0, 0};
    /** Props in his rig that only some of his animations show (a second sword, a dagger, the skeleton puppet...): where a
     *  clip does not mention them, they are not there. */
    static final Set<String> HIDDEN = Set.of("sword2", "sword9", "dagger2", "root_skeleton", "root_skeleton2", "sword7", "head_pieces");

    static float[] rest(String bone) {
        return HIDDEN.contains(bone) ? HIDDEN_REST : REST;
    }
}
