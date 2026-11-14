/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  net.minecraft.util.Mth
 *  net.minecraft.world.phys.Vec3
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 */
package com.groid.cinematics.added.exomech;

import com.groid.cinematics.added.exomech.MechConfig;
import com.groid.cinematics.added.exomech.MechEntity;
import com.groid.cinematics.added.exomech.MechMotionRules;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class NativeRig {
    public static final float ARES_UNIT = 0.03125f;
    public static final float TWIN_UNIT = 0.041666668f;
    public static final float DRAGON_UNIT = 0.018571427f;
    public final List<Bone> bones = new ArrayList<Bone>();
    public final Map<String, Integer> indices = new HashMap<String, Integer>();
    public final Map<String, Integer> elementBones = new HashMap<String, Integer>();
    private final Map<String, Clip> clips = new HashMap<String, Clip>();

    public NativeRig(JsonObject model) {
        HashMap<String, JsonObject> groups = new HashMap<String, JsonObject>();
        for (JsonElement e : model.getAsJsonArray("groups")) {
            JsonObject g = e.getAsJsonObject();
            groups.put(g.get("uuid").getAsString(), g);
        }
        for (JsonElement e : model.getAsJsonArray("outliner")) {
            this.walk(e, -1, true, groups);
        }
        JsonArray animations = model.getAsJsonArray("animations");
        if (animations != null) {
            for (JsonElement e : animations) {
                JsonObject a = e.getAsJsonObject();
                ArrayList<Track> tracks = new ArrayList<Track>();
                for (Map.Entry entry : a.getAsJsonObject("animators").entrySet()) {
                    Integer bone = this.indices.get(entry.getKey());
                    if (bone == null || !((JsonElement)entry.getValue()).getAsJsonObject().has("keyframes")) continue;
                    HashMap<String, List> channels = new HashMap<String, List>();
                    for (JsonElement k : ((JsonElement)entry.getValue()).getAsJsonObject().getAsJsonArray("keyframes")) {
                        JsonObject key = k.getAsJsonObject();
                        JsonObject v = key.getAsJsonArray("data_points").get(0).getAsJsonObject();
                        Vector3f value = new Vector3f(v.get("x").getAsFloat(), v.get("y").getAsFloat(), v.get("z").getAsFloat());
                        channels.computeIfAbsent(key.get("channel").getAsString(), s -> new ArrayList()).add(new Key(key.get("time").getAsFloat(), value, key.get("interpolation").getAsString()));
                    }
                    for (Map.Entry c : channels.entrySet()) {
                        ((List)c.getValue()).sort(Comparator.comparingDouble(Key::time));
                        tracks.add(new Track(bone, (String)c.getKey(), (Key[])((List)c.getValue()).toArray(Key[]::new)));
                    }
                }
                this.clips.put(a.get("name").getAsString(), new Clip(a.get("length").getAsFloat(), a.get("loop").getAsString().equals("loop"), tracks));
            }
        }
    }

    private void walk(JsonElement e, int parent, boolean visible, Map<String, JsonObject> groups) {
        if (e.isJsonPrimitive()) {
            this.elementBones.put(e.getAsString(), parent);
            return;
        }
        JsonObject tree = e.getAsJsonObject();
        JsonObject g = groups.get(tree.get("uuid").getAsString());
        if (g == null) {
            g = tree;
        }
        boolean show = visible && (!g.has("visibility") || g.get("visibility").getAsBoolean());
        int index = this.bones.size();
        Bone bone = new Bone(g, parent, show);
        this.bones.add(bone);
        this.indices.put(bone.id, index);
        for (JsonElement child : tree.getAsJsonArray("children")) {
            this.walk(child, index, show, groups);
        }
    }

    /*
     * Enabled aggressive exception aggregation
     */
    public static JsonObject read(String name) {
        String path = "/assets/exo_mech/models/native/" + name + ".bbmodel";
        try (InputStream in = Objects.requireNonNull(NativeRig.class.getResourceAsStream(path));){
            JsonObject jsonObject;
            try (InputStreamReader r = new InputStreamReader(in, StandardCharsets.UTF_8);){
                jsonObject = JsonParser.parseReader((Reader)r).getAsJsonObject();
            }
            return jsonObject;
        }
        catch (Exception ex) {
            throw new IllegalStateException("\u65e0\u6cd5\u52a0\u8f7d\u539f\u751f\u6a21\u578b\uff1a" + name, ex);
        }
    }

    public static Vector3f vec(JsonObject o, String key) {
        JsonArray a = o.getAsJsonArray(key);
        return a == null ? new Vector3f() : new Vector3f(a.get(0).getAsFloat(), a.get(1).getAsFloat(), a.get(2).getAsFloat());
    }

    public static Matrix4f rotate(Matrix4f m, Vector3f r) {
        return m.rotateZYX((float)Math.toRadians(r.z), (float)Math.toRadians(r.y), (float)Math.toRadians(r.x));
    }

    public Matrix4f[] poseArms(ArmFrame frame) {
        return this.pose(null, null, 0.0f, frame);
    }

    public Matrix4f[] pose(Playback playback, MechEntity entity, float tick) {
        return this.pose(playback, entity, tick, true);
    }

    public Matrix4f[] pose(Playback playback, MechEntity entity, float tick, boolean aimWeapons) {
        ArmFrame frame = null;
        if (playback == null && entity != null && entity.variant() == 0 && entity.wrathEnabled() && !entity.cyclone()) {
            float partial = Math.max(0.0f, Math.min(1.0f, tick - (float)entity.attackTick() + 1.0f));
            float yaw = entity.level().isClientSide ? Mth.rotLerp((float)partial, (float)entity.yRotO, (float)entity.getYRot()) : entity.getYRot();
            MechMotionRules.Arm[] support = new MechMotionRules.Arm[4];
            Vec3[] aims = new Vec3[4];
            float[] weights = new float[4];
            for (int i = 0; i < 4; ++i) {
                support[i] = entity.armPose(i, tick);
                if (!aimWeapons) continue;
                aims[i] = entity.armDirection(i, partial);
                weights[i] = entity.armAimWeight(i, partial);
            }
            frame = new ArmFrame(support, aims, weights, yaw);
        }
        return this.pose(playback, entity, tick, frame);
    }

    private Matrix4f[] pose(Playback playback, MechEntity entity, float tick, ArmFrame frame) {
        int i;
        int size = this.bones.size();
        Vector3f[] rotation = new Vector3f[size];
        Vector3f[] position = new Vector3f[size];
        Vector3f[] scale = new Vector3f[size];
        for (i = 0; i < size; ++i) {
            rotation[i] = new Vector3f((Vector3fc)this.bones.get((int)i).rotation);
            position[i] = new Vector3f();
            scale[i] = new Vector3f(1.0f);
        }
        if (playback != null) {
            this.sample(playback.clip, playback.seconds, rotation, position, scale);
            if (playback.blendClip != null) {
                int i2;
                Vector3f[] r = new Vector3f[size];
                Vector3f[] p = new Vector3f[size];
                Vector3f[] s = new Vector3f[size];
                for (i2 = 0; i2 < size; ++i2) {
                    r[i2] = new Vector3f((Vector3fc)this.bones.get((int)i2).rotation);
                    p[i2] = new Vector3f();
                    s[i2] = new Vector3f(1.0f);
                }
                this.sample(playback.blendClip, playback.blendSeconds, r, p, s);
                for (i2 = 0; i2 < size; ++i2) {
                    rotation[i2].lerp((Vector3fc)r[i2], playback.blend);
                    position[i2].lerp((Vector3fc)p[i2], playback.blend);
                    scale[i2].lerp((Vector3fc)s[i2], playback.blend);
                }
            }
        } else if (frame != null || entity != null && entity.variant() == 0) {
            for (i = 0; i < size; ++i) {
                int arm = NativeRig.armIndex(this.bones.get((int)i).name);
                if (arm < 0) continue;
                if (entity != null && entity.cyclone()) {
                    rotation[i].add(0.0f, (float)arm * 90.0f, arm % 2 == 0 ? -28.0f : 28.0f);
                    continue;
                }
                MechMotionRules.Arm a = frame != null ? frame.support[arm] : entity.armPose(arm, tick);
                rotation[i].add((float)(-a.pitch()), (float)a.yaw(), (float)(-a.roll()));
                if (frame != null) continue;
                position[i].z -= (float)a.recoil() / 0.03125f;
            }
        }
        Matrix4f[] result = new Matrix4f[size];
        for (int i3 = 0; i3 < size; ++i3) {
            Vec3 aim;
            Bone b = this.bones.get(i3);
            Matrix4f m = b.parent < 0 ? new Matrix4f() : new Matrix4f((Matrix4fc)result[b.parent]);
            int arm = NativeRig.weaponIndex(b.name);
            Vec3 vec3 = aim = frame != null && arm >= 0 ? frame.aims[arm] : null;
            if (aim != null && aim.lengthSqr() > 0.5) {
                Matrix4f rest = new Matrix4f((Matrix4fc)m).translate((Vector3fc)position[i3]).translate((Vector3fc)b.origin);
                NativeRig.rotate(rest, rotation[i3]);
                rest.scale((Vector3fc)scale[i3]).translate(-b.origin.x, -b.origin.y, -b.origin.z);
                Matrix4f aimed = NativeRig.aimedBone(m, b.origin, aim, frame.yaw, frame.support[arm].recoil());
                m = NativeRig.blendBone(rest, aimed, b.origin, frame.weights[arm]);
            } else {
                m.translate((Vector3fc)position[i3]).translate((Vector3fc)b.origin);
                NativeRig.rotate(m, rotation[i3]);
                m.scale((Vector3fc)scale[i3]).translate(-b.origin.x, -b.origin.y, -b.origin.z);
            }
            result[i3] = m;
        }
        return result;
    }

    private void sample(String name, float seconds, Vector3f[] rotation, Vector3f[] position, Vector3f[] scale) {
        Clip clip = this.clips.get(name);
        if (clip == null) {
            return;
        }
        float time = clip.loop ? (seconds % clip.length + clip.length) % clip.length : Math.max(0.0f, Math.min(clip.length, seconds));
        Vector3f v = new Vector3f();
        for (Track track : clip.tracks) {
            track.sample(time, v);
            switch (track.channel) {
                case "rotation": {
                    rotation[track.bone].add((Vector3fc)v);
                    break;
                }
                case "position": {
                    position[track.bone].set((Vector3fc)v);
                    break;
                }
                case "scale": {
                    scale[track.bone].set((Vector3fc)v);
                    break;
                }
            }
        }
    }

    public static Matrix4f aimedBone(Matrix4f parent, Vector3f pivot, Vec3 aim, float yaw, double recoil) {
        Vector3f direction = new Vector3f((float)aim.x, (float)aim.y, (float)aim.z).rotateY((float)Math.toRadians(yaw));
        new Matrix4f((Matrix4fc)parent).invert().transformDirection(direction).normalize();
        Quaternionf rotation = new Quaternionf().rotationTo((Vector3fc)new Vector3f(0.0f, 0.0f, 1.0f), (Vector3fc)direction);
        return new Matrix4f((Matrix4fc)parent).translate((Vector3fc)pivot).rotate((Quaternionfc)rotation).translate(0.0f, 0.0f, (float)(-recoil / 0.03125)).translate(-pivot.x, -pivot.y, -pivot.z);
    }

    public static Matrix4f blendBone(Matrix4f rest, Matrix4f aimed, Vector3f pivot, float weight) {
        if (weight >= 1.0f) {
            return aimed;
        }
        if (weight <= 0.0f) {
            return rest;
        }
        Vector3f anchor = rest.transformPosition(new Vector3f((Vector3fc)pivot)).lerp((Vector3fc)aimed.transformPosition(new Vector3f((Vector3fc)pivot)), weight);
        Quaternionf rotation = rest.getNormalizedRotation(new Quaternionf()).slerp((Quaternionfc)aimed.getNormalizedRotation(new Quaternionf()), weight);
        return new Matrix4f().translate((Vector3fc)anchor).rotate((Quaternionfc)rotation).translate(-pivot.x, -pivot.y, -pivot.z);
    }

    public static int weaponIndex(String name) {
        return switch (name) {
            case "weapon_laser" -> 0;
            case "weapon_plasma" -> 1;
            case "weapon_tesla" -> 2;
            case "weapon_gauss" -> 3;
            default -> -1;
        };
    }

    public static int armIndex(String name) {
        return switch (name) {
            case "ARM_LASER_SHOULDER" -> 0;
            case "ARM_PLASMA_SHOULDER" -> 1;
            case "ARM_TESLA_SHOULDER" -> 2;
            case "ARM_GAUSS_SHOULDER" -> 3;
            default -> -1;
        };
    }

    public static Playback playback(MechEntity e, float tick) {
        if (e != null && e.wrathEnabled()) {
            if (e.variant() != 0 || !e.wrathAttack().katana() || !MechConfig.ARES_SWEEP.on() || e.cyclone()) {
                return null;
            }
            return NativeRig.flurryPlayback(tick);
        }
        if (e == null || e.variant() != 0 || !e.berserk() || !MechConfig.ARES_SWEEP.on()) {
            return null;
        }
        float cycle = (tick % (float)e.aresCycle() + (float)e.aresCycle()) % (float)e.aresCycle();
        float s = cycle - (float)e.aresNormal();
        if (s < 0.0f) {
            return null;
        }
        int warning = MechConfig.ARES_SWEEP.warning();
        int duration = MechConfig.ARES_SWEEP.duration();
        float activate = Math.max(1.0f, (float)warning * 0.75f);
        if (s < activate) {
            return new Playback("katana_activate", 2.0f * s / activate);
        }
        if (s < (float)warning) {
            return new Playback("katana_ready", (s - activate) / 20.0f);
        }
        float active = s - (float)warning;
        float finish = Math.min(20.0f, (float)duration * 0.2f);
        if (active >= (float)duration - finish) {
            return new Playback("katana_deactivate", 2.0f * (active - (float)duration + finish) / Math.max(1.0f, finish));
        }
        String clip = e.isFinal() ? "katana_cross_slashes" : "katana_alternating_slashes";
        float length = e.isFinal() ? 8.2f : 7.8f;
        return new Playback(clip, active / Math.max(1.0f, (float)duration - finish) * length);
    }

    public static Playback flurryPlayback(float tick) {
        float t = Math.max(0.0f, tick) % 100.0f;
        if (t < 20.0f) {
            return new Playback("katana_activate", t / 10.0f);
        }
        if (t < 48.0f) {
            return new Playback("katana_ready", (t - 20.0f) / 20.0f);
        }
        if (t < 62.0f) {
            return new Playback("katana_cross_slashes", (t - 48.0f) / 14.0f * 0.8f);
        }
        if (t < 74.0f) {
            return new Playback("katana_cross_slashes", 0.8f + (t - 62.0f) / 12.0f * 0.6f);
        }
        if (t < 84.0f) {
            return new Playback("katana_cross_slashes", 1.4f, "katana_ready", 0.0f, (float)MechMotionRules.smooth((t - 74.0f) / 10.0f));
        }
        return new Playback("katana_deactivate", (t - 84.0f) / 16.0f * 2.0f);
    }

    public static Matrix4f placement(int variant) {
        if (variant == 0) {
            return new Matrix4f().rotateY((float)Math.PI).scale(0.03125f);
        }
        return new Matrix4f().translate(0.0f, 1.375f, 0.0f).rotateY((float)Math.PI).scale(0.041666668f).translate(0.0f, -14.0f, 0.0f);
    }

    private record Key(float time, Vector3f value, String interpolation) {
    }

    private record Track(int bone, String channel, Key[] keys) {
        void sample(float time, Vector3f out) {
            if (time <= this.keys[0].time) {
                out.set((Vector3fc)this.keys[0].value);
                return;
            }
            int lo = 0;
            int hi = this.keys.length - 1;
            while (lo + 1 < hi) {
                int mid = lo + hi >>> 1;
                if (this.keys[mid].time <= time) {
                    lo = mid;
                    continue;
                }
                hi = mid;
            }
            Key a = this.keys[lo];
            Key b = this.keys[hi];
            if (time >= b.time) {
                out.set((Vector3fc)b.value);
                return;
            }
            float t = (time - a.time) / Math.max(1.0E-6f, b.time - a.time);
            if (a.interpolation.equals("step")) {
                out.set((Vector3fc)a.value);
                return;
            }
            if (a.interpolation.equals("catmullrom") || b.interpolation.equals("catmullrom")) {
                Vector3f p = this.keys[Math.max((int)0, (int)(lo - 1))].value;
                Vector3f q = this.keys[Math.min((int)(this.keys.length - 1), (int)(hi + 1))].value;
                for (int i = 0; i < 3; ++i) {
                    out.setComponent(i, 0.5f * (2.0f * a.value.get(i) + (-p.get(i) + b.value.get(i)) * t + (2.0f * p.get(i) - 5.0f * a.value.get(i) + 4.0f * b.value.get(i) - q.get(i)) * t * t + (-p.get(i) + 3.0f * a.value.get(i) - 3.0f * b.value.get(i) + q.get(i)) * t * t * t));
                }
            } else {
                out.set((Vector3fc)a.value).lerp((Vector3fc)b.value, t);
            }
        }
    }

    private record Clip(float length, boolean loop, List<Track> tracks) {
    }

    public static final class Bone {
        public final String id;
        public final String name;
        public final int parent;
        public final Vector3f origin;
        public final Vector3f rotation;
        public final boolean visible;

        Bone(JsonObject g, int parent, boolean visible) {
            this.id = g.get("uuid").getAsString();
            this.name = g.get("name").getAsString();
            this.parent = parent;
            this.origin = NativeRig.vec(g, "origin");
            this.rotation = NativeRig.vec(g, "rotation");
            this.visible = visible;
        }
    }

    public record Playback(String clip, float seconds, String blendClip, float blendSeconds, float blend) {
        public Playback(String clip, float seconds) {
            this(clip, seconds, null, 0.0f, 0.0f);
        }
    }

    public record ArmFrame(MechMotionRules.Arm[] support, Vec3[] aims, float[] weights, float yaw) {
    }
}

