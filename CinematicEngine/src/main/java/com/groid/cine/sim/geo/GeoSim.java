package com.groid.cine.sim.geo;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.groid.cine.perform.ClipDriver;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoCube;
import software.bernie.geckolib.cache.object.GeoQuad;
import software.bernie.geckolib.cache.object.GeoVertex;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animatable.instance.SingletonAnimatableInstanceCache;
import software.bernie.geckolib.core.animatable.model.CoreBakedGeoModel;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animatable.model.CoreGeoModel;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.Animation;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationProcessor;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.loading.json.raw.Model;
import software.bernie.geckolib.loading.object.BakedAnimations;
import software.bernie.geckolib.loading.object.BakedModelFactory;
import software.bernie.geckolib.loading.object.GeometryTree;
import software.bernie.geckolib.util.JsonUtil;

import javax.annotation.Nullable;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * GeckoLib run with no game: a model and its animations loaded from a mod's resources, actors posed by GeckoLib's own animation code
 * (its controllers, its keyframe easing, its blends between clips, its bone resets) exactly as {@code GeoModel.handleAnimations} drives them
 * every frame in game. The simulator samples poses from it, so what the renderer draws offline is what the game draws, bone for bone.
 * <p>
 * Each actor gets its own rig (GeckoLib keeps an animation clock per model, shared by every instance; the game's scripted actors share
 * one scene time, so one rig an actor is the same).
 */
public final class GeoSim {
    private GeoSim() {}

    /** Reads a resource of a mod ({@code assets/<ns>/...}) from the class path. */
    public static InputStream resource(String path) throws IOException {
        InputStream in = GeoSim.class.getResourceAsStream("/" + path);
        if (in == null) throw new IOException("no resource " + path);
        return in;
    }

    static JsonObject json(InputStream in) throws IOException {
        try (InputStreamReader r = new InputStreamReader(in, StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(r).getAsJsonObject();
        }
    }

    /** A model's geometry, as GeckoLib bakes it. */
    public static BakedGeoModel model(String geoPath) throws IOException {
        Model raw = JsonUtil.GEO_GSON.fromJson(json(resource(geoPath)), Model.class);
        return BakedModelFactory.DEFAULT_FACTORY.constructGeoModel(GeometryTree.fromModel(raw));
    }

    /** A model's animations, as GeckoLib loads them. */
    public static BakedAnimations animations(String animPath) throws IOException {
        // as FileLoader.loadAnimationsFile: GeckoLib's parser reads the file's "animations" object
        return JsonUtil.GEO_GSON.fromJson(json(resource(animPath)).getAsJsonObject("animations"), BakedAnimations.class);
    }

    /**
     * One actor: its own baked model and animation processor (GeoModel's part), a controller (GeoEntity's part) whose handler plays the clip
     * the script asks for through {@link ClipDriver}, and a hook that sets bones after the animation, as a model's {@code setCustomAnimations}.
     */
    public static final class Actor implements GeoAnimatable, CoreGeoModel<Actor> {
        private final BakedGeoModel baked;
        private final BakedAnimations anims;
        private final AnimationProcessor<Actor> processor;
        private final AnimatableInstanceCache cache = new SingletonAnimatableInstanceCache(this);
        private final ClipDriver driver;
        private final String prefix;
        private final int blend;
        private String clip = "";
        private float clipFrom;
        private int request;
        private double animTime, lastGameTickTime;
        private float time;
        @Nullable private Consumer<CoreGeoModel<Actor>> custom;
        private final List<String> order = new ArrayList<>();
        public final List<String> stuck = new ArrayList<>();

        /** {@code prefix}: the animations' name before the clip ({@code animation.papon_finale.}); {@code blend}: the controller's transition, ticks. */
        public Actor(String geoPath, BakedAnimations anims, String prefix, int blend) throws IOException {
            this.baked = model(geoPath);
            this.anims = anims;
            this.prefix = prefix;
            this.blend = blend;
            this.driver = new ClipDriver(blend);
            this.processor = new AnimationProcessor<>(this);
            processor.setActiveModel(baked);
            collect(baked.topLevelBones());
        }

        private void collect(List<GeoBone> bones) {
            for (GeoBone b : bones) {
                order.add(b.getName());
                collect(b.getChildBones());
            }
        }

        /**
         * The script asks for {@code clip}, which it has starting at scene time {@code from} (as the game's actor entity's play: the same clip
         * asked again starts over; shown again after a stretch undrawn, it picks up where the script has it).
         */
        public void play(String clip, float from) {
            this.clip = clip;
            this.clipFrom = from;
            request++;
        }

        public String clip() { return clip; }

        /** Sets bones after the animation each pose (the scene's faces, its acting), as the game's model does. */
        public void custom(@Nullable Consumer<CoreGeoModel<Actor>> c) { this.custom = c; }

        /** Poses it at scene time {@code t} (ticks): GeoModel.handleAnimations, step for step, for an entity whose tickCount is floor(t). */
        public void pose(float t) {
            this.time = t;
            AnimatableManager<Actor> manager = cache.getManagerForId(0);
            AnimationState<Actor> state = new AnimationState<>(this, 0, 0, t - (float) Math.floor(t), false);
            double currentTick = Math.floor(t), frame = t - Math.floor(t);
            if (manager.getFirstTickTime() == -1) manager.startedAt(currentTick + frame);
            double currentFrameTime = currentTick + frame;
            boolean reRender = !manager.isFirstTick() && currentFrameTime == manager.getLastUpdateTime();
            if (!reRender) {
                manager.updatedAt(currentFrameTime);
                double last = manager.getLastUpdateTime();
                animTime += last - lastGameTickTime;
                lastGameTickTime = last;
            }
            state.animationTick = animTime;
            processor.preAnimationSetup(this, animTime);
            if (!processor.getRegisteredBones().isEmpty()) processor.tickAnimation(this, this, manager, animTime, state, false);
            if (custom != null) custom.accept(this);
        }

        /** Its controller (for a probe: its state, its current animation). */
        public AnimationController<?> controller() { return cache.getManagerForId(0).getAnimationControllers().get("main"); }

        /** The bones in parent-first order. */
        public List<String> bones() { return order; }

        @Nullable
        public GeoBone bone(String name) { return baked.getBone(name).orElse(null); }

        /** Each bone's channels as GeckoLib holds them now: rot x y z (radians), pos x y z (px), scale x y z, hidden (1/0). */
        public Map<String, float[]> channels() {
            Map<String, float[]> m = new LinkedHashMap<>();
            for (String n : order) {
                GeoBone b = bone(n);
                m.put(n, new float[]{b.getRotX(), b.getRotY(), b.getRotZ(), b.getPosX(), b.getPosY(), b.getPosZ(), b.getScaleX(), b.getScaleY(), b.getScaleZ(), b.isHidden() ? 1 : 0});
            }
            return m;
        }

        /**
         * Each bone's matrix in the model's space (blocks), as GeckoLib's renderer builds it (RenderUtils.prepMatrixForBone, parent first:
         * translate by the bone's position, to its pivot, rotate Z then Y then X, scale, back from the pivot).
         */
        public Map<String, Matrix4f> matrices() {
            Map<String, Matrix4f> out = new LinkedHashMap<>();
            for (GeoBone b : baked.topLevelBones()) walk(b, new Matrix4f(), out);
            return out;
        }

        private static void walk(GeoBone b, Matrix4f parent, Map<String, Matrix4f> out) {
            Matrix4f m = new Matrix4f(parent);
            m.translate(-b.getPosX() / 16F, b.getPosY() / 16F, b.getPosZ() / 16F);
            m.translate(b.getPivotX() / 16F, b.getPivotY() / 16F, b.getPivotZ() / 16F);
            if (b.getRotZ() != 0) m.rotateZ(b.getRotZ());
            if (b.getRotY() != 0) m.rotateY(b.getRotY());
            if (b.getRotX() != 0) m.rotateX(b.getRotX());
            m.scale(b.getScaleX(), b.getScaleY(), b.getScaleZ());
            m.translate(-b.getPivotX() / 16F, -b.getPivotY() / 16F, -b.getPivotZ() / 16F);
            out.put(b.getName(), m);
            for (GeoBone c : b.getChildBones()) walk(c, m, out);
        }

        /** Every quad of the model (baked by GeckoLib: its own box and per-face UVs), as {bone, 4 vertices {x y z u v}, normal}. */
        public List<Object[]> quads() {
            List<Object[]> l = new ArrayList<>();
            for (String n : order) {
                GeoBone b = bone(n);
                for (GeoCube c : b.getCubes())
                    for (GeoQuad q : c.quads()) {
                        if (q == null) continue;
                        float[][] v = new float[4][];
                        for (int i = 0; i < 4; i++) {
                            GeoVertex gv = q.vertices()[i];
                            v[i] = new float[]{gv.position().x(), gv.position().y(), gv.position().z(), gv.texU(), gv.texV()};
                        }
                        l.add(new Object[]{n, v, new float[]{q.normal().x(), q.normal().y(), q.normal().z()}});
                    }
            }
            return l;
        }

        /** A point of a bone (model px, as in the geo file) carried by its matrix: blocks, model space. */
        public float[] point(String bone, float x, float y, float z) {
            Matrix4f m = matrices().get(bone);
            Vector4f p = m.transform(new Vector4f(x / 16F, y / 16F, z / 16F, 1));
            return new float[]{p.x, p.y, p.z};
        }

        // ---- GeoAnimatable

        @Override
        public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
            controllers.add(new com.groid.cine.perform.ClipController<>(this, "main", blend, e -> driver.drive(e, clip, request, time - clipFrom, prefix, stuck::add)));
        }

        @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }

        @Override public double getTick(Object o) { return Math.floor(time); }

        // ---- CoreGeoModel

        @Override public CoreBakedGeoModel getBakedGeoModel(String location) { return baked; }

        @Override public AnimationProcessor<Actor> getAnimationProcessor() { return processor; }

        @Override public Animation getAnimation(Actor a, String name) { return anims.getAnimation(name); }

        @Override public void handleAnimations(Actor a, long id, AnimationState<Actor> s) { pose(time); }

        public CoreGeoBone get(String name) { return processor.getBone(name); }
    }
}
