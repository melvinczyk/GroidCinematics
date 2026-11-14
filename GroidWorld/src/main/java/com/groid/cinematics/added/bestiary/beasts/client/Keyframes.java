/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.client.model.geom.ModelPart
 *  net.minecraft.util.Mth
 */
package com.groid.cinematics.added.bestiary.beasts.client;

import com.groid.cinematics.added.bestiary.beasts.client.BeastModel;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

public final class Keyframes {
    private final List<Key> keys = new ArrayList<Key>();
    private final Set<String> bones = new LinkedHashSet<String>();

    public static Keyframes clip() {
        return new Keyframes();
    }

    public Keyframes key(float t, Object ... spec) {
        return this.add(t, Ease.SMOOTH, spec);
    }

    public Keyframes strike(float t, Object ... spec) {
        return this.add(t, Ease.STRIKE, spec);
    }

    public Keyframes settle(float t, Object ... spec) {
        return this.add(t, Ease.SETTLE, spec);
    }

    private Keyframes add(float t, Ease ease, Object[] spec) {
        HashMap<String, float[]> pose = new HashMap<String, float[]>();
        int i = 0;
        while (i + 3 < spec.length) {
            String b = (String)spec[i];
            pose.put(b, new float[]{((Number)spec[i + 1]).floatValue(), ((Number)spec[i + 2]).floatValue(), ((Number)spec[i + 3]).floatValue()});
            this.bones.add(b);
            i += 4;
        }
        this.keys.add(new Key(t, ease, pose));
        return this;
    }

    private static float ease(Ease e, float u) {
        u = Mth.clamp((float)u, (float)0.0f, (float)1.0f);
        return switch (e) {
            default -> throw new IncompatibleClassChangeError();
            case SMOOTH -> u * u * (3.0f - 2.0f * u);
            case STRIKE -> 1.0f - (1.0f - u) * (1.0f - u) * (1.0f - u);
            case SETTLE -> 1.0f - (1.0f - u) * (1.0f - u);
        };
    }

    public void apply(BeastModel<?> m, float t, float weight) {
        if (this.keys.isEmpty() || weight <= 0.0f) {
            return;
        }
        Key a = this.keys.get(0);
        Key b = this.keys.get(this.keys.size() - 1);
        for (Key k : this.keys) {
            if (!(k.t <= t)) continue;
            a = k;
        }
        for (Key k : this.keys) {
            if (!(k.t >= t)) continue;
            b = k;
            break;
        }
        float u = b.t > a.t ? Keyframes.ease(b.ease, (t - a.t) / (b.t - a.t)) : 1.0f;
        for (String bone : this.bones) {
            float[] p = a.pose.get(bone);
            float[] q = b.pose.get(bone);
            float x = Mth.lerp((float)u, (float)(p == null ? 0.0f : p[0]), (float)(q == null ? 0.0f : q[0])) * weight;
            float y = Mth.lerp((float)u, (float)(p == null ? 0.0f : p[1]), (float)(q == null ? 0.0f : q[1])) * weight;
            float z = Mth.lerp((float)u, (float)(p == null ? 0.0f : p[2]), (float)(q == null ? 0.0f : q[2])) * weight;
            Keyframes.put(m, bone, x, y, z);
        }
    }

    private static void put(BeastModel<?> m, String bone, float x, float y, float z) {
        if (bone.startsWith("@")) {
            ModelPart p = m.bone(bone.substring(1));
            if (p != null) {
                p.x += x;
                p.y += y;
                p.z += z;
            }
            return;
        }
        if (bone.endsWith("*")) {
            String stem = bone.substring(0, bone.length() - 1);
            int n = 0;
            while (m.has(stem + n)) {
                ++n;
            }
            for (int i = 0; i < n; ++i) {
                Keyframes.turn(m.bone(stem + i), x / (float)n, y / (float)n, z / (float)n);
            }
            return;
        }
        Keyframes.turn(m.bone(bone), x, y, z);
    }

    private static void turn(ModelPart p, float x, float y, float z) {
        if (p == null) {
            return;
        }
        p.xRot += x * ((float)Math.PI / 180);
        p.yRot += y * ((float)Math.PI / 180);
        p.zRot += z * ((float)Math.PI / 180);
    }

    public static enum Ease {
        SMOOTH,
        STRIKE,
        SETTLE;

    }

    private record Key(float t, Ease ease, Map<String, float[]> pose) {
    }
}

