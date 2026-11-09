package com.groid.cinematics.added.m3h;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.model.GeoModel;

/**
 * GROID: root motion for the M3H monsters. Many of their one-shots move the whole model through its root bone (Nargacuga's lunge 14 blocks, its wild assault 24):
 * the original left the entity where it stood, so its box (what hits it, what it collides with) stayed behind while the model flew off. Here the server walks the
 * entity along the root bone's track ({@link #serverTick}, collisions and all), and the model takes that track back out of the root and the effect bones
 * ({@link #cancel}), so the model stays on its box and the box goes where the animation goes. Height stays in the animation (leaps arc as drawn). The tracks
 * are m3h/root_motion.json, from tools/port_m3h.py --assets.
 */
public final class M3hRootMotion {
    private M3hRootMotion() {}

    /** One one-shot's root x/z in pixels, at 20 Hz of the animation's own clock. */
    private record Clip(float[] x, float[] z) {
        float at(float[] a, double t) {
            double i = t * 20;
            if (i <= 0) return a[0];
            if (i >= a.length - 1) return a[a.length - 1];
            int lo = (int) i;
            return (float) (a[lo] + (a[lo + 1] - a[lo]) * (i - lo));
        }

        /** How far the track carries it at most, in blocks at the model's scale. */
        double reach() {
            double m = 0;
            for (int i = 0; i < x.length; i++) m = Math.max(m, Math.hypot(x[i], z[i]));
            return m / 16.0 * M3hBoot.SCALE;
        }

        double length() {
            return (x.length - 1) / 20.0;
        }
    }

    private record Rig(String root, List<String> fx, Map<String, Clip> clips) {}

    private static Map<String, Rig> rigs;

    private static synchronized Map<String, Rig> rigs() {
        if (rigs != null) return rigs;
        rigs = new HashMap<>();
        try (InputStream in = M3hRootMotion.class.getResourceAsStream("/assets/groidcinematics/m3h/root_motion.json")) {
            if (in == null) return rigs;
            JsonObject all = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            for (var e : all.entrySet()) {
                JsonObject o = e.getValue().getAsJsonObject();
                List<String> fx = new ArrayList<>();
                o.getAsJsonArray("fx").forEach(j -> fx.add(j.getAsString()));
                Map<String, Clip> clips = new HashMap<>();
                for (var c : o.getAsJsonObject("clips").entrySet()) {
                    JsonArray a = c.getValue().getAsJsonArray();
                    float[] x = new float[a.size()], z = new float[a.size()];
                    for (int i = 0; i < a.size(); i++) {
                        JsonArray p = a.get(i).getAsJsonArray();
                        x[i] = p.get(0).getAsFloat();
                        z[i] = p.get(1).getAsFloat();
                    }
                    clips.put(c.getKey(), new Clip(x, z));
                }
                rigs.put(e.getKey(), new Rig(o.get("root").getAsString(), fx, clips));
            }
        } catch (Exception ex) {
            org.slf4j.LoggerFactory.getLogger(M3hRootMotion.class).error("m3h root motion not loaded", ex);
        }
        return rigs;
    }

    private static Clip clip(Object entity, String anim) {
        Rig r = rigs().get(entity.getClass().getSimpleName());
        return r == null || anim == null ? null : r.clips().get(anim);
    }

    // ---- server: walk the entity along the track ------------------------------------------------------------------------------------------

    private static final class Run {
        String anim = "";
        int start;
        float px, pz;
        /** The track shortened to the target: a lunge stops at what it lunges at instead of flying its full drawn length past it. */
        double fit = 1;
    }

    private static final Map<LivingEntity, Run> RUNS = new WeakHashMap<>();

    /** A one-shot starts (M3hAnimations takes it in, the same one again restarts it). */
    static void start(LivingEntity e, String anim) {
        com.groid.cinematics.added.m3h.brutal.Brutal.onAnim(e, anim);
        Run run = RUNS.computeIfAbsent(e, k -> new Run());
        run.anim = com.groid.cinematics.added.m3h.brutal.Brutal.CODE_DRIVEN.contains(anim) ? "" : anim;   // its code moves it
        run.start = e.tickCount;
        run.px = 0;
        run.pz = 0;
        run.fit = 1;
        Clip c = clip(e, anim);
        if (c != null && e instanceof net.minecraft.world.entity.Mob m && m.getTarget() != null) {
            double gap = Math.max(0, e.distanceTo(m.getTarget()) - e.getBbWidth() * 0.5 - m.getTarget().getBbWidth() * 0.5) + 1.0;
            double reach = c.reach();
            if (reach > gap) run.fit = Math.max(0.15, gap / reach);
        }
    }

    /** Each server tick: moves it by this tick's step of the playing one-shot's root track. */
    static void serverTick(LivingEntity e) {
        Run run = RUNS.get(e);
        if (run == null) return;
        Clip c = clip(e, run.anim);
        if (c == null || !e.isAlive()) return;
        double t = (e.tickCount - run.start) * M3hBoot.SPEED / 20.0;
        if (t > c.length() + 0.05) return;
        float ox = c.at(c.x(), t), oz = c.at(c.z(), t);
        Vec3 step = toWorld(e.yBodyRot, ox - run.px, oz - run.pz).scale(run.fit);
        run.px = ox;
        run.pz = oz;
        if (step.lengthSqr() > 1.0E-6) e.move(MoverType.SELF, step);
    }

    /**
     * A root bone offset in the model (pixels) as a world offset: GeckoLib draws a bone at (-x, y, z) / 16, scaled with the model (M3hBoot.SCALE) and turned
     * by 180 - body yaw.
     */
    static Vec3 toWorld(float bodyYaw, double px, double pz) {
        double lx = -px / 16.0 * M3hBoot.SCALE, lz = pz / 16.0 * M3hBoot.SCALE;
        double r = Math.toRadians(180.0 - bodyYaw), c = Math.cos(r), s = Math.sin(r);
        return new Vec3(lx * c + lz * s, 0, -lx * s + lz * c);
    }

    // ---- client: take the track back out of the model -------------------------------------------------------------------------------------

    /** From the model's {@code setCustomAnimations}: while a one-shot with a track plays, its root's x/z (and the effect bones' with it) come off. */
    public static void cancel(GeoModel<?> model, Object animatable, String anim) {
        Rig r = rigs().get(animatable.getClass().getSimpleName());
        if (r == null || anim == null || !r.clips().containsKey(anim)) return;
        CoreGeoBone root = model.getAnimationProcessor().getBone(r.root());
        if (root == null) return;
        float x = root.getPosX(), z = root.getPosZ();
        root.setPosX(0);
        root.setPosZ(0);
        for (String f : r.fx()) {
            CoreGeoBone b = model.getAnimationProcessor().getBone(f);
            if (b != null) {
                b.setPosX(b.getPosX() - x);
                b.setPosZ(b.getPosZ() - z);
            }
        }
    }

    static boolean has(Object entity, String anim) {
        return clip(entity, anim) != null;
    }
}
