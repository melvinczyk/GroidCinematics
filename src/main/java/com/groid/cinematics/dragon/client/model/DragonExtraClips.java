package com.groid.cinematics.dragon.client.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.groid.cinematics.GroidCinematics;
import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;
import org.joml.Vector3f;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Our own clips for the bbv body (flinch, landing, take-off, looking round, collapse...), written by tools/gen_dragon_anims.py as a
 * Blockbench (Bedrock) animation file so they can be judged on the model in Blockbench (tools/bb_dragon.py), and read back here.
 * Blockbench's rotation (x, y, z) is the game's (x, -y, -z), its position (x, y, z) the game's (-x, y, z): the bbv model is mirrored in x
 * when it becomes Bedrock geometry.
 */
public final class DragonExtraClips {
    private static final String FILE = "/assets/groidcinematics/animations/dragon_extra.json";

    private DragonExtraClips() {}

    public static Map<String, AnimationDefinition> load() {
        Map<String, AnimationDefinition> out = new LinkedHashMap<>();
        try (InputStream in = DragonExtraClips.class.getResourceAsStream(FILE)) {
            if (in == null) return out;
            JsonObject anims = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonObject("animations");
            for (var e : anims.entrySet()) out.put(e.getKey(), clip(e.getValue().getAsJsonObject()));
        } catch (Exception e) {
            GroidCinematics.LOG.error("[dragon] could not read {}", FILE, e);
        }
        return out;
    }

    private static AnimationDefinition clip(JsonObject a) {
        var b = AnimationDefinition.Builder.withLength(a.get("animation_length").getAsFloat());
        if (a.has("loop") && a.get("loop").getAsBoolean()) b.looping();
        for (var bone : a.getAsJsonObject("bones").entrySet()) {
            JsonObject ch = bone.getValue().getAsJsonObject();
            if (ch.has("rotation")) b.addAnimation(bone.getKey(), new AnimationChannel(AnimationChannel.Targets.ROTATION, keys(ch.get("rotation"), true)));
            if (ch.has("position")) b.addAnimation(bone.getKey(), new AnimationChannel(AnimationChannel.Targets.POSITION, keys(ch.get("position"), false)));
        }
        return b.build();
    }

    private static Keyframe[] keys(JsonElement el, boolean rotation) {
        List<Keyframe> keys = new ArrayList<>();
        for (var k : el.getAsJsonObject().entrySet()) {
            JsonElement v = k.getValue();
            boolean smooth = true;
            if (v.isJsonObject()) {
                JsonObject o = v.getAsJsonObject();
                smooth = !o.has("lerp_mode") || o.get("lerp_mode").getAsString().equals("catmullrom");
                v = o.has("post") ? o.get("post") : o.get("pre");
            }
            JsonArray xyz = v.getAsJsonArray();
            float x = xyz.get(0).getAsFloat(), y = xyz.get(1).getAsFloat(), z = xyz.get(2).getAsFloat();
            Vector3f vec = rotation ? KeyframeAnimations.degreeVec(x, -y, -z) : KeyframeAnimations.posVec(-x, y, z);
            keys.add(new Keyframe(Float.parseFloat(k.getKey()), vec, smooth ? AnimationChannel.Interpolations.CATMULLROM : AnimationChannel.Interpolations.LINEAR));
        }
        keys.sort((p, q) -> Float.compare(p.timestamp(), q.timestamp()));
        return keys.toArray(new Keyframe[0]);
    }
}
