package com.groid.cinematics.compat.azazel.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.groid.cinematics.GroidCinematics;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * The Chariot's cutscene clips ({@code groidcinematics:animations/azazel_cine.json}, from tools/gen_azazel_anims.py, previewed in
 * Blockbench with tools/bb_azazel.py), sampled at any time: the file is keyed densely, so a straight line between keys is the clip.
 * A scene builds a {@link Frame} from them (a clip, crossfaded into another, small living touches on top) and {@link AzazelCineModel}
 * puts it on his bones. Values are Blockbench's: rotations in degrees, positions in pixels, scale.
 */
public final class AzazelAnims {
    /** One bone of one clip: samples every {@code step} seconds, 9 floats each (rotation, position, scale). */
    private record Track(float step, float[][] v) {
        float[] at(float time, float[] out) {
            float f = Mth.clamp(time / step, 0, v.length - 1);
            int i = Math.min((int) f, v.length - 2);
            if (i < 0) return v[0].clone();
            float k = f - i;
            for (int c = 0; c < 9; c++) out[c] = Mth.lerp(k, v[i][c], v[i + 1][c]);
            return out;
        }
    }

    record Clip(float length, boolean loop, Map<String, Track> bones) {}

    private static Map<String, Clip> clips;

    private AzazelAnims() {}

    static Clip clip(String name) {
        if (clips == null) load();
        return clips.get(name);
    }

    /** Rest: no turn, no shift, scale 1; except what every clip of the mod's keeps (the upper wings big, the lower small, the flare hidden). */
    static float[] rest(String bone) {
        float s = switch (bone) {
            case "wing_left2", "wing_right2" -> 1.3F;
            case "wing_left3", "wing_right3" -> 0.7F;
            case "flare" -> 0F;
            default -> 1F;
        };
        return new float[]{0, 0, 0, 0, 0, 0, s, s, s};
    }

    private static void load() {
        clips = new HashMap<>();
        // the Chariot's, then the True Azazel's (their names do not meet)
        for (String file : new String[]{"animations/azazel_cine.json", "animations/azazel_human_cine.json"}) {
            try {
                var res = Minecraft.getInstance().getResourceManager().getResource(GroidCinematics.id(file));
                if (res.isEmpty()) {
                    GroidCinematics.LOG.warn("[cine] no Azazel clips in {}", file);
                    continue;
                }
                try (var in = new InputStreamReader(res.get().open(), StandardCharsets.UTF_8)) {
                    JsonObject anims = JsonParser.parseReader(in).getAsJsonObject().getAsJsonObject("animations");
                    for (var e : anims.entrySet()) {
                        JsonObject a = e.getValue().getAsJsonObject();
                        float length = a.get("animation_length").getAsFloat();
                        boolean loop = a.has("loop") && a.get("loop").getAsBoolean();
                        Map<String, Track> bones = new HashMap<>();
                        for (var b : a.getAsJsonObject("bones").entrySet()) bones.put(b.getKey(), track(b.getKey(), b.getValue().getAsJsonObject(), length));
                        clips.put(e.getKey().replace("azazel.", ""), new Clip(length, loop, bones));
                    }
                }
            } catch (Exception ex) {
                GroidCinematics.LOG.error("[cine] bad Azazel clips in {}", file, ex);
            }
        }
    }

    /** The channels of a bone resampled onto one grid (the generator keys every channel on the same times; a lone value is constant). */
    private static Track track(String bone, JsonObject o, float length) {
        float step = 0.1F;
        int n = Math.max(2, Math.round(length / step) + 1);
        float[][] v = new float[n][];
        float[] rest = rest(bone);
        for (int i = 0; i < n; i++) v[i] = rest.clone();
        String[] ch = {"rotation", "position", "scale"};
        for (int c = 0; c < 3; c++) {
            if (!o.has(ch[c])) continue;
            var el = o.get(ch[c]);
            if (el.isJsonArray()) {
                for (int i = 0; i < n; i++) for (int j = 0; j < 3; j++) v[i][c * 3 + j] = el.getAsJsonArray().get(j).getAsFloat();
                continue;
            }
            for (var key : el.getAsJsonObject().entrySet()) {
                int i = Math.round(Float.parseFloat(key.getKey()) / step);
                if (i < 0 || i >= n) continue;
                var arr = key.getValue().getAsJsonArray();
                for (int j = 0; j < 3; j++) v[i][c * 3 + j] = arr.get(j).getAsFloat();
            }
        }
        return new Track(step, v);
    }

    /**
     * What a scene wants of him this frame: bone -> 9 floats (degrees, pixels, scale), and how much of it covers the mod's own
     * animation ({@code weight}).
     */
    public static final class Frame {
        final Map<String, float[]> bones = new HashMap<>();
        public float weight = 1;

        /** {@code clip} at {@code seconds} (looping clips wrap, the rest hold their last pose). */
        public static Frame of(String clip, float seconds) {
            Frame f = new Frame();
            f.sample(clip, seconds, f.bones);
            return f;
        }

        private void sample(String name, float seconds, Map<String, float[]> into) {
            Clip c = clip(name);
            if (c == null) return;
            float t = c.loop ? (float) (seconds - Math.floor(seconds / c.length) * c.length) : Mth.clamp(seconds, 0, c.length);
            for (var e : c.bones.entrySet()) into.put(e.getKey(), e.getValue().at(t, new float[9]));
        }

        /** Crossfades towards {@code clip} at {@code seconds} by {@code k} (eased here). */
        public Frame mix(String clip, float seconds, float k) {
            if (k <= 0) return this;
            Map<String, float[]> other = new HashMap<>();
            sample(clip, seconds, other);
            float e = Mth.clamp(k, 0, 1);
            e = e * e * (3 - 2 * e);
            for (var en : other.entrySet()) {
                float[] a = bones.computeIfAbsent(en.getKey(), AzazelAnims::rest), b = en.getValue();
                for (int i = 0; i < 9; i++) a[i] = Mth.lerp(e, a[i], b[i]);
            }
            return this;
        }

        public Frame turn(String bone, float rx, float ry, float rz) {
            float[] v = bones.computeIfAbsent(bone, AzazelAnims::rest);
            v[0] += rx;
            v[1] += ry;
            v[2] += rz;
            return this;
        }

        public Frame shift(String bone, float x, float y, float z) {
            float[] v = bones.computeIfAbsent(bone, AzazelAnims::rest);
            v[3] += x;
            v[4] += y;
            v[5] += z;
            return this;
        }

        public Frame scale(String bone, float s) {
            float[] v = bones.computeIfAbsent(bone, AzazelAnims::rest);
            v[6] *= s;
            v[7] *= s;
            v[8] *= s;
            return this;
        }

        /** The mouth as it speaks ({@code open} 0..1): the jaw drops and stretches. */
        public Frame mouth(float open) {
            if (open <= 0) return this;
            shift("mouth", 0, -3.2F * open, -0.15F * open);
            float[] v = bones.computeIfAbsent("mouth", AzazelAnims::rest);
            v[7] *= 1 + 0.35F * open;
            return this;
        }
    }
}
