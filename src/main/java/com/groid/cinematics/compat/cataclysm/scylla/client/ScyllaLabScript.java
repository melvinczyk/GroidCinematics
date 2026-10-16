package com.groid.cinematics.compat.cataclysm.scylla.client;

import com.github.L_Ender.cataclysm.client.animation.Scylla_Lightning_Animation;
import com.github.L_Ender.cataclysm.client.animation.Scylla_Normal_Animation;
import com.github.L_Ender.cataclysm.client.animation.Scylla_Projectile_Animation;
import com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.IABossMonsters.Scylla.Scylla_Entity;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.dev.AutoShot;
import net.minecraft.client.Minecraft;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.io.Reader;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Dev: a pose lab. A scene that never ends, on a Scylla held in idle ({@code /groid boss scylla lab}), whose pose, camera and
 * screenshots are read from {@code run/lab/lab.json} whenever it changes, so a pose can be tuned without restarting the game:
 * <pre>
 * { "cam":  {"eye": [front, right, up], "look": [front, right, up], "fov": 50},      blocks, in her frame, from her feet
 *   "pose": {"head": [rx, ry, rz], "r_arm": [-90, 0, 0, px, py, pz]},                 degrees, then model units
 *   "clips": [{"n": "SPAWN", "s": 0.9, "w": 1.0}],                                    her own animation, seconds in, strength
 *   "shot": "name" }                                                                   saves run/screenshots/name.png (once)
 * </pre>
 */
final class ScyllaLabScript implements CineScript, ScyllaStage.Acting {
    private static final Path FILE = Path.of("lab", "lab.json");
    private long stamp = -1;
    private JsonObject json = new JsonObject();
    private String lastShot = "";
    private int shotAt = -1;
    private Vec3 base = Vec3.ZERO;
    private double height = 4.5;

    private void load(int t) {
        if (t % 5 != 0) return;
        try {
            long m = Files.getLastModifiedTime(FILE).toMillis();
            if (m == stamp) return;
            stamp = m;
            try (Reader r = Files.newBufferedReader(FILE)) {
                json = JsonParser.parseReader(r).getAsJsonObject();
            }
            String s = json.has("shot") ? json.get("shot").getAsString() : "";
            if (!s.isEmpty() && !s.equals(lastShot)) {
                lastShot = s;
                shotAt = t + 6;
            }
        } catch (Throwable e) {
            // half-written or missing: keep what we have
        }
    }

    private static Vec3 rel(SceneCtx c, Vec3 base, JsonArray a) {
        return base.add(c.front.scale(a.get(0).getAsDouble())).add(c.right.scale(a.get(1).getAsDouble())).add(0, a.get(2).getAsDouble(), 0);
    }

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        if (c.subject() instanceof Scylla_Entity e) {
            base = e.position();
            height = e.getBbHeight();
        }
        JsonObject cam = json.has("cam") ? json.getAsJsonObject("cam") : null;
        if (cam == null) return new Shot(base.add(c.front.scale(12)).add(0, 2.5, 0), base.add(0, height * 0.55, 0), 55, 0, c.t() <= 1).asFree();
        float fov = cam.has("fov") ? cam.get("fov").getAsFloat() : 55;
        return new Shot(rel(c, base, cam.getAsJsonArray("eye")), rel(c, base, cam.getAsJsonArray("look")), fov, 0, true).asFree();
    }

    @Override
    public void tick(SceneCtx c, int t) {
        load(t);
        if (shotAt >= 0 && t >= shotAt) {
            shotAt = -1;
            AutoShot.grab(Minecraft.getInstance(), lastShot + ".png");
            GroidCinematics.LOG.info("[lab] shot {}", lastShot);
        }
    }

    @Override
    public void act(SceneCtx c, Scylla_Entity e, ScyllaPoseModel m, float time) {
        if (json.has("clips")) {
            for (JsonElement el : json.getAsJsonArray("clips")) {
                JsonObject o = el.getAsJsonObject();
                AnimationDefinition def = clipNamed(o.get("n").getAsString());
                if (def != null) m.clip(def, o.has("s") ? o.get("s").getAsFloat() : 0F, o.has("w") ? o.get("w").getAsFloat() : 1F);
            }
        }
        if (!json.has("pose")) return;
        for (var en : json.getAsJsonObject("pose").entrySet()) {
            JsonArray a = en.getValue().getAsJsonArray();
            float[] v = new float[6];
            for (int i = 0; i < Math.min(6, a.size()); i++) v[i] = a.get(i).getAsFloat();
            m.rot(en.getKey(), v[0], v[1], v[2]);
            m.pos(en.getKey(), v[3], v[4], v[5]);
        }
    }

    @Nullable
    private static AnimationDefinition clipNamed(String name) {
        for (Class<?> k : new Class<?>[]{Scylla_Lightning_Animation.class, Scylla_Normal_Animation.class, Scylla_Projectile_Animation.class}) {
            try {
                Field f = k.getField(name);
                return (AnimationDefinition) f.get(null);
            } catch (ReflectiveOperationException ignored) {
            }
        }
        return null;
    }
}
