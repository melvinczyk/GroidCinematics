package com.groid.cinematics.added.beast;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animation.Animation;
import software.bernie.geckolib.core.animation.EasingType;
import software.bernie.geckolib.core.keyframe.AnimationPoint;
import software.bernie.geckolib.core.keyframe.BoneAnimation;
import software.bernie.geckolib.core.keyframe.Keyframe;
import software.bernie.geckolib.loading.object.BakedAnimations;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

/**
 * GROID (client): a beast's body pose, built the way a game engine's animation graph builds one, in three layers over GeckoLib's bones.
 * <ol>
 * <li><b>Locomotion blend space.</b> Its movement clips (idles, walk, trot, run, gallop, prowl, back-step, sidesteps, turns, the Hunt's limps)
 * are never switched between: each frame every one is weighted by how the body really moves (ahead, aside, turning, from {@link BeastGait}'s
 * smoothed tracking) and the weights ease toward their targets, so running while drifting left is run and sidestep mixed per bone. All stepping
 * clips share one stride phase (a sync group), each clip offset so its feet plant on the same beat (its own sync marker, found from the clip:
 * the phase where one chosen foot reaches furthest forward).</li>
 * <li><b>Action.</b> A move, flinch, roar or death is played by GeckoLib's one controller ({@link BeastAnim.Body}, the server's state machine),
 * and cross-faded over the locomotion with an eased weight (in fast, out slower): from the pose on screen, never a pop.</li>
 * <li><b>Look.</b> Its head and neck turn toward where it looks, the angle wrapped and clamped (an unwrapped head-minus-body yaw spun MHEF
 * Anjanath's head a full turn) and shared along the neck, eased down while it acts.</li>
 * </ol>
 * docs/MOB_ART.md, pitfall 27.
 */
public final class BeastPose {
    private BeastPose() {}

    // ------------------------------------------------------------------------------------------------------------------------ sampling

    /** One clip: per bone, its rotation and position channels (x, y, z keyframe lists; null where it has none). Length in ticks. */
    static final class Clip {
        final String name;
        final double len;
        final Map<String, List<Keyframe<?>>[]> rot = new HashMap<>(), pos = new HashMap<>(), scl = new HashMap<>();   // scl: GROID 0.255 (hidden trail bones)
        double foot = 0;   // phase (0-1) of its sync marker
        boolean marked;
        Boolean upper;   // GROID 0.259: the clip keeps its legs near their pose (a bite, a fireball): it may play over the legs' locomotion

        /** An upper-body clip: no leg bone swings more than ~35 degrees through it, so the legs can keep walking, strafing or flapping under it. */
        boolean upperOnly() {
            if (this.upper == null) {
                boolean ok = true;
                for (Map.Entry<String, List<Keyframe<?>>[]> e : this.rot.entrySet()) {
                    if (!lowerBone(e.getKey())) continue;
                    for (int a = 0; a < 3; a++) {
                        double lo = 1e9, hi = -1e9;
                        for (int i = 0; i <= 24; i++) {
                            double v = value(e.getValue()[a], this.len * i / 24.0, true, a);
                            lo = Math.min(lo, v);
                            hi = Math.max(hi, v);
                        }
                        if (hi - lo > 0.6) ok = false;
                    }
                }
                this.upper = ok;
            }
            return this.upper;
        }

        @SuppressWarnings("unchecked")
        Clip(Animation a) {
            this.name = a.name();
            this.len = Math.max(1, a.length());
            for (BoneAnimation b : a.boneAnimations()) {
                if (b.rotationKeyFrames() != null && !b.rotationKeyFrames().xKeyframes().isEmpty())
                    this.rot.put(b.boneName(), new List[] {b.rotationKeyFrames().xKeyframes(), b.rotationKeyFrames().yKeyframes(), b.rotationKeyFrames().zKeyframes()});
                if (b.positionKeyFrames() != null && !b.positionKeyFrames().xKeyframes().isEmpty())
                    this.pos.put(b.boneName(), new List[] {b.positionKeyFrames().xKeyframes(), b.positionKeyFrames().yKeyframes(), b.positionKeyFrames().zKeyframes()});
                if (b.scaleKeyFrames() != null && !b.scaleKeyFrames().xKeyframes().isEmpty())
                    this.scl.put(b.boneName(), new List[] {b.scaleKeyFrames().xKeyframes(), b.scaleKeyFrames().yKeyframes(), b.scaleKeyFrames().zKeyframes()});
            }
        }

        boolean keys(String bone) {
            return this.rot.containsKey(bone) || this.pos.containsKey(bone) || this.scl.containsKey(bone);
        }
    }

    /** Legs, feet and toes (the bones a locomotion layer keeps under an upper-body action). */
    static boolean lowerBone(String name) {
        String n = name.toLowerCase(java.util.Locale.ROOT);
        if (n.contains("wing") || n.contains("arm") || n.contains("tail") || n.contains("head") || n.contains("neck") || n.contains("jaw")) return false;
        return n.contains("leg") || n.contains("knee") || n.contains("ankle") || n.contains("feet") || n.contains("foot") || n.contains("toe") || n.contains("thigh")
                || n.contains("shin") || n.contains("paw") || n.contains("claw") && !n.contains("arm") || n.contains("hoof") || n.contains("hock");
    }

    /** One keyframe channel at {@code tick}, as GeckoLib's controller evaluates it (rotations: radians, its signs). */
    static double value(List<Keyframe<?>> frames, double tick, boolean rot, int axis) {
        if (frames == null || frames.isEmpty()) return 0;
        double total = 0, at = -1;
        Keyframe<?> kf = frames.get(frames.size() - 1);
        for (Keyframe<?> f : frames) {
            total += f.length();
            if (total > tick) {
                kf = f;
                at = tick - (total - f.length());
                break;
            }
        }
        if (at < 0) at = kf.length();
        double s = num(kf.startValue()), e = num(kf.endValue());
        if (rot) {   // GeckoLib bakes constants already in radians with its signs; expressions it converts as it plays
            if (!constant(kf.startValue())) s = Math.toRadians(s) * (axis < 2 ? -1 : 1);
            if (!constant(kf.endValue())) e = Math.toRadians(e) * (axis < 2 ? -1 : 1);
        }
        if (kf.length() <= 0) return e;
        return EasingType.lerpWithOverride(new AnimationPoint(kf, at, kf.length(), s, e), null);
    }

    // mclib (GeckoLib's MoLang values) is a nested jar, not on the compile classpath: its IValue.get() through a handle per class
    private static final Map<Class<?>, java.lang.invoke.MethodHandle> GET = new java.util.concurrent.ConcurrentHashMap<>();

    static double num(Object v) {
        if (v == null) return 0;
        try {
            java.lang.invoke.MethodHandle h = GET.computeIfAbsent(v.getClass(), c -> {
                try {
                    return java.lang.invoke.MethodHandles.publicLookup().findVirtual(c, "get", java.lang.invoke.MethodType.methodType(double.class));
                } catch (ReflectiveOperationException ex) {
                    throw new IllegalStateException(ex);
                }
            });
            return (double) h.invoke(v);
        } catch (Throwable t) {
            return 0;
        }
    }

    static boolean constant(Object v) {
        return v != null && v.getClass().getSimpleName().equals("Constant");
    }

    /** Every clip of one animation file, read from GeckoLib's baked cache (rebuilt when resources reload). */
    static final class Library {
        final BakedAnimations baked;
        final Map<String, Clip> clips = new HashMap<>();

        Library(BakedAnimations baked) {
            this.baked = baked;
        }

        Clip get(String name) {
            if (name == null) return null;
            return this.clips.computeIfAbsent(name, n -> {
                Animation a = this.baked.getAnimation(n);
                return a == null ? null : new Clip(a);
            });
        }
    }

    private static final Map<ResourceLocation, Library> LIBS = new java.util.concurrent.ConcurrentHashMap<>();

    static Library library(ResourceLocation anim) {
        BakedAnimations b = GeckoLibCache.getBakedAnimations().get(anim);
        if (b == null) return null;
        Library l = LIBS.get(anim);
        if (l == null || l.baked != b) LIBS.put(anim, l = new Library(b));
        return l;
    }

    // ------------------------------------------------------------------------------------------------------------------------ the rig's bones

    /** A beast model's bones, by name, and what the layers need of them: the neck chain, the foot that marks the stride. */
    static final class Bones {
        final Map<String, GeoBone> all = new HashMap<>();
        final List<GeoBone> neck = new ArrayList<>();   // base of the neck first, the head last
        final float[] share;
        GeoBone foot;

        Bones(BakedGeoModel model) {
            for (GeoBone b : model.topLevelBones()) add(b);
            GeoBone head = null;
            for (GeoBone b : this.all.values()) {
                String n = b.getName().toLowerCase(java.util.Locale.ROOT);
                if (n.equals("head")) head = b;
                else if (head == null && (n.equals("head_main") || n.equals("headmain"))) head = b;
            }
            if (head == null)
                for (GeoBone b : this.all.values())
                    if (b.getName().toLowerCase(java.util.Locale.ROOT).contains("head") && !b.getName().toLowerCase(java.util.Locale.ROOT).contains("sail")) head = b;
            // the chain: the head and its ancestors while they are neck or head bones (MHEF Anjanath: neck, Head_Main, head)
            for (GeoBone b = head; b != null; b = b.getParent()) {
                String n = b.getName().toLowerCase(java.util.Locale.ROOT);
                if (b != head && !n.contains("neck") && !n.contains("head")) break;
                this.neck.add(0, b);
            }
            // shares: more toward the head (1, 2, 3...), summing to 1
            this.share = new float[this.neck.size()];
            float sum = 0;
            for (int i = 0; i < this.share.length; i++) sum += this.share[i] = i + 1;
            for (int i = 0; i < this.share.length; i++) this.share[i] /= sum;
            // the stride's marker: the lowest bone on one side (a foot)
            for (GeoBone b : this.all.values())
                if (b.getPivotX() > 0.5F && (this.foot == null || b.getPivotY() < this.foot.getPivotY() - 0.01F
                        || Math.abs(b.getPivotY() - this.foot.getPivotY()) <= 0.01F && b.getPivotZ() < this.foot.getPivotZ())) this.foot = b;
        }

        private void add(GeoBone b) {
            this.all.put(b.getName(), b);
            for (GeoBone c : b.getChildBones()) add(c);
        }

        /** How far forward (-z, model pixels) the foot is in {@code clip} at {@code tick}: its ancestors' posed transforms on its pivot. */
        float footAhead(Clip clip, double tick) {
            if (this.foot == null) return 0;
            List<GeoBone> chain = new ArrayList<>();
            for (GeoBone b = this.foot; b != null; b = b.getParent()) chain.add(0, b);
            Matrix4f m = new Matrix4f();
            for (GeoBone b : chain) {
                var init = b.getInitialSnapshot();
                List<Keyframe<?>>[] r = clip.rot.get(b.getName()), p = clip.pos.get(b.getName());
                float px = p == null ? 0 : (float) value(p[0], tick, false, 0), py = p == null ? 0 : (float) value(p[1], tick, false, 1), pz = p == null ? 0 : (float) value(p[2], tick, false, 2);
                float rx = init.getRotX() + (r == null ? 0 : (float) value(r[0], tick, true, 0)), ry = init.getRotY() + (r == null ? 0 : (float) value(r[1], tick, true, 1)),
                        rz = init.getRotZ() + (r == null ? 0 : (float) value(r[2], tick, true, 2));
                m.translate(-px, py, pz).translate(b.getPivotX(), b.getPivotY(), b.getPivotZ());
                if (b != this.foot) m.rotateZ(rz).rotateY(ry).rotateX(rx);
                m.translate(-b.getPivotX(), -b.getPivotY(), -b.getPivotZ());
            }
            Vector3f at = m.transformPosition(new Vector3f(this.foot.getPivotX(), this.foot.getPivotY(), this.foot.getPivotZ()));
            return -at.z;
        }

        /** The clip's sync marker: the phase where the foot is furthest forward (sampled at 48 points). */
        double marker(Clip clip) {
            if (this.foot == null) return 0;
            double best = 0, bestV = -Double.MAX_VALUE;
            for (int i = 0; i < 48; i++) {
                double v = footAhead(clip, clip.len * i / 48.0);
                if (v > bestV) {
                    bestV = v;
                    best = i / 48.0;
                }
            }
            return best;
        }
    }

    private static final Map<BakedGeoModel, Bones> BONES = BeastMaps.weak();

    // ------------------------------------------------------------------------------------------------------------------------ per beast

    /** One slot of the blend space: a clip, its weight (eased) and the speed at which it plays at 1x (blocks a second; 0: not a stepping clip). */
    static final class Slot {
        final String clip;
        double w, target, rate = 1, fixed = Double.NaN;   // fixed: sampled at this time (ticks) instead of by the stride or the clock (a one-shot overlay)
        final boolean steps;

        Slot(String clip, boolean steps) {
            this.clip = clip;
            this.steps = steps;
        }
    }

    /** A beast's live pose state. */
    static final class St {
        final Map<String, Slot> slots = new HashMap<>();
        double phase, lastTime = Double.NaN, actionW, lookW = 1, jump;   // jump: the fastest any bone turned between frames (radians a tick), for the log
        float lookYaw, lookPitch;
        final Map<String, float[]> action = new HashMap<>();   // the action's last pose per bone (rot x y z, pos x y z)
        final Map<String, float[]> out = new HashMap<>();      // this frame's result, to reapply on a second render in the frame
        final Map<String, float[]> prev = new HashMap<>();
        final Map<String, float[]> lastRot = new HashMap<>();   // GROID 0.269: each bone's angles last frame (euler picks the triple nearest)
        String jumpAt = "";
        double f, s, turn, dt, moveAmt;   // moveAmt: 0 standing, 1 travelling (the layer that lets locomotion run under an action)
        int frames, flat;
        boolean wasAir;
        double fallV, landAt = -1e9;
        float rawYaw;
        int idleVariant = -1, idleUntil;

        Slot slot(String clip, boolean steps) {
            return this.slots.computeIfAbsent(clip, c -> new Slot(c, steps));
        }
    }

    private static final Map<Mob, St> STATES = BeastMaps.weak();

    /** The layer every converted beast renderer adds first (before its wounds). */
    public static final class Layer<T extends GeoAnimatable> extends GeoRenderLayer<T> {
        public Layer(GeoRenderer<T> renderer) {
            super(renderer);
        }

        @Override
        public void preRender(PoseStack poseStack, T animatable, BakedGeoModel bakedModel, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer,
                float partialTick, int packedLight, int packedOverlay) {
            // GeckoLib 4.8.4 passes packedLight where a layer's partialTick belongs (GeoRenderer.render: preApplyRenderLayers(..., packedLight, packedLight, ...)):
            // every beast was posed at 15728640 + tick, i.e. at whole ticks, 20 frames a second (owner, 2026-11-15: "they look like they are on 20 fps").
            // The frame's real fraction of a tick is the client's own, as GeckoLib's animation code reads it.
            if (animatable instanceof Mob mob) apply(mob, bakedModel, this.getGeoModel().getAnimationResource(animatable), net.minecraft.client.Minecraft.getInstance().getFrameTime());
        }
    }

    // ------------------------------------------------------------------------------------------------------------------------ the frame

    static void apply(Mob mob, BakedGeoModel model, ResourceLocation animRes, float partial) {
        BeastGait.Gait g = BeastGait.of(mob);
        Library lib = library(animRes);
        if (g == null || lib == null) return;
        Bones bones = BONES.computeIfAbsent(model, Bones::new);
        St st = STATES.computeIfAbsent(mob, k -> new St());
        double now = mob.tickCount + partial;
        if (now == st.lastTime) {   // the same frame again (a second pass): what was built
            reapply(bones, st);
            return;
        }
        double dt = Double.isNaN(st.lastTime) ? 0 : Mth.clamp(now - st.lastTime, 0, 5);   // ticks
        st.lastTime = now;
        st.dt = dt;

        // ---- 1. the action, as GeckoLib's controller posed it this frame (captured before anything is written)
        String actClip = mob.isDeadOrDying() ? BeastAnim.deathClip(mob) : BeastAnim.current(mob);
        boolean acting = actClip != null || mob.isDeadOrDying();
        Clip ac = lib.get(actClip);
        if (acting && ac != null)
            for (GeoBone b : bones.all.values()) {
                if (!ac.keys(b.getName())) {   // the clip leaves it alone: its bind pose (reading the bone back would read our own last frame)
                    float hs = lib.get(g.idle()) != null && lib.get(g.idle()).scl.containsKey(b.getName()) ? (float) value(lib.get(g.idle()).scl.get(b.getName())[0], 0, false, 0) : 1F;
                    st.action.put(b.getName(), new float[] {0, 0, 0, 0, 0, 0, hs, hs, hs});
                    continue;
                }
                var init = b.getInitialSnapshot();
                st.action.put(b.getName(), new float[] {b.getRotX() - init.getRotX(), b.getRotY() - init.getRotY(), b.getRotZ() - init.getRotZ(), b.getPosX(), b.getPosY(), b.getPosZ(),
                        b.getScaleX(), b.getScaleY(), b.getScaleZ()});
            }
        st.actionW = ease(st.actionW, acting ? 1 : 0, dt, acting ? 1.6 : 2.8);

        // ---- 2. the blend space's targets, from how the body moves
        targets(mob, g, lib, bones, st, now);
        double norm = 0;
        for (Slot s : st.slots.values()) norm += s.w = ease(s.w, s.target, dt, 2.2);
        if (norm < 1e-4) return;
        // the shared stride: the weighted cadence of the stepping slots
        double cad = 0, stepW = 0;
        for (Slot s : st.slots.values()) {
            if (!s.steps || s.w <= 1e-3) continue;
            Clip c = lib.get(s.clip);
            if (c == null) continue;
            cad += s.w * s.rate / c.len;
            stepW += s.w;
        }
        if (stepW > 1e-3) st.phase = (st.phase + dt * cad / stepW) % 1.0;

        // ---- 3. per bone: locomotion, the action over it, the look on top
        st.out.clear();
        boolean layer = acting && ac != null && ac.upperOnly() && !mob.isDeadOrDying() && st.moveAmt > 0.02;
        float[] tmp = new float[9];
        Clip idleC = lib.get(g.idle());   // a bone's scale when a clip does not say: as its idle has it (the source's trail bones: 0, hidden)
        for (GeoBone b : bones.all.values()) {
            String n = b.getName();
            float ds = idleC != null && idleC.scl.containsKey(n) ? (float) value(idleC.scl.get(n)[0], 0, false, 0) : 1F;
            boolean keyed = ds != 1F;
            java.util.Arrays.fill(tmp, 0);
            double[] qs = null;   // GROID 0.269: the slots' rotations summed as quaternions (see quat): no 360-degree branch or 180-degree Euler twin to swing through
            double qw = 0;
            for (Slot s : st.slots.values()) {
                if (s.w <= 1e-3) continue;
                Clip c = lib.get(s.clip);
                if (c == null) continue;
                double k0 = s.w / norm;
                List<Keyframe<?>>[] sc0 = c.scl.get(n);
                if (sc0 == null) for (int a = 0; a < 3; a++) tmp[6 + a] += (float) k0 * ds;   // a slot that does not scale it: its idle's scale
                if (!c.keys(n)) continue;
                keyed = true;
                double t = !Double.isNaN(s.fixed) ? Math.min(s.fixed, c.len) : s.steps ? ((st.phase + c.foot) % 1.0) * c.len : (now % c.len);
                double k = s.w / norm;
                List<Keyframe<?>>[] r = c.rot.get(n), p = c.pos.get(n);
                double[] q = r == null ? new double[] {1, 0, 0, 0} : quat(value(r[0], t, true, 0), value(r[1], t, true, 1), value(r[2], t, true, 2));
                if (qs == null) qs = new double[4];
                double sgn = qs[0] * q[0] + qs[1] * q[1] + qs[2] * q[2] + qs[3] * q[3] < 0 ? -1 : 1;   // the same hemisphere: the short way
                for (int a = 0; a < 4; a++) qs[a] += k * sgn * q[a];
                qw += k;
                if (p != null) for (int a = 0; a < 3; a++) tmp[3 + a] += (float) (k * value(p[a], t, false, a));
                if (sc0 != null) for (int a = 0; a < 3; a++) tmp[6 + a] += (float) (k * value(sc0[a], t, false, a));
            }
            if (!keyed) continue;   // no movement clip keys it: GeckoLib's own value (the action, or its eased reset) stands
            float[] last = st.lastRot.get(n);
            if (qs != null) {
                if (qw < 1) qs[0] += (qs[0] < 0 ? -1 : 1) * (1 - qw);   // slots that do not key it: toward its rest (as the Euler sum did)
                double[] e = euler(qs, last);
                for (int a = 0; a < 3; a++) tmp[a] = (float) e[a];
            }
            float[] act = st.action.get(n);
            if (act != null && st.actionW > 1e-3) {
                double aw = st.actionW;
                if (layer && lowerBone(n)) aw *= 1 - 0.92 * st.moveAmt;   // the legs keep their locomotion under an upper-body action
                for (int a = 3; a < Math.min(tmp.length, act.length); a++) tmp[a] = Mth.lerp((float) aw, tmp[a], act[a]);
                double[] e = euler(slerp(quat(tmp[0], tmp[1], tmp[2]), quat(act[0], act[1], act[2]), aw), last);   // GROID 0.269: the rotation the short way
                for (int a = 0; a < 3; a++) tmp[a] = (float) e[a];
            }
            st.lastRot.put(n, new float[] {tmp[0], tmp[1], tmp[2]});
            st.out.put(n, tmp.clone());
        }
        // the look, added along the neck
        look(mob, bones, st, partial, dt, acting);
        if (dt > 0.05) {
            float most = 0;
            for (Map.Entry<String, float[]> e : st.out.entrySet()) {
                float[] w0 = st.prev.get(e.getKey());
                if (w0 != null) for (int a = 0; a < 3; a++) most = Math.max(most, Math.abs(e.getValue()[a] - w0[a]));
            }
            st.frames++;
            if (stepW > 0.5 && most < 1e-5) st.flat++;   // stepping, yet nothing moved this frame: a frozen frame
        }
        if (dt > 0.05)
            for (Map.Entry<String, float[]> e : st.out.entrySet()) {
                float[] was = st.prev.get(e.getKey()), v = e.getValue();
                if (was != null)
                    for (int a = 0; a < 3; a++)
                        if (Math.abs(v[a] - was[a]) / dt > st.jump) {
                            st.jump = Math.abs(v[a] - was[a]) / dt;
                            st.jumpAt = e.getKey() + "." + "xyz".charAt(a) + String.format(java.util.Locale.ROOT, "(%.2f>%.2f)", was[a], v[a]);
                        }
                st.prev.put(e.getKey(), v.clone());
            }
        reapply(bones, st);
    }

    /**
     * GROID 0.269: {@code v} (radians) moved by whole turns to within half a turn of {@code ref}. Clips keyed on different 360-degree branches (a foot at
     * 363 in one, 3 in the next) were mixed as plain numbers, so every cross-fade swung the limb a full turn: Nargacuga's right leg "snapping".
     */
    static double nearest(double ref, double v) {
        return ref + Math.IEEEremainder(v - ref, Math.PI * 2);
    }

    /** GeckoLib's bone rotation (it applies Z, then Y, then X: R = Rz Ry Rx) as a quaternion {w, x, y, z}. */
    static double[] quat(double x, double y, double z) {
        double cx = Math.cos(x / 2), sx = Math.sin(x / 2), cy = Math.cos(y / 2), sy = Math.sin(y / 2), cz = Math.cos(z / 2), sz = Math.sin(z / 2);
        return new double[] {cz * cy * cx + sz * sy * sx, cz * cy * sx - sz * sy * cx, cz * sy * cx + sz * cy * sx, sz * cy * cx - cz * sy * sx};
    }

    static double[] slerp(double[] a, double[] b, double t) {
        double d = a[0] * b[0] + a[1] * b[1] + a[2] * b[2] + a[3] * b[3], s = d < 0 ? -1 : 1;
        double[] o = new double[4];
        for (int i = 0; i < 4; i++) o[i] = a[i] * (1 - t) + s * b[i] * t;   // nlerp: the blend weights move every frame, so its uneven speed never shows
        return o;
    }

    /**
     * Back to GeckoLib's angles: of the two Euler triples for this rotation (x, y, z and x+pi, pi-y, z+pi), each moved by whole turns, the one nearest
     * the bone's last frame ({@code last}, may be null): the output never jumps branch.
     */
    static double[] euler(double[] q, float[] last) {
        double n = Math.sqrt(q[0] * q[0] + q[1] * q[1] + q[2] * q[2] + q[3] * q[3]);
        if (n < 1e-9) return new double[] {0, 0, 0};
        double w = q[0] / n, x = q[1] / n, y = q[2] / n, z = q[3] / n;
        double ex = Math.atan2(2 * (w * x + y * z), 1 - 2 * (x * x + y * y));
        double ey = Math.asin(Mth.clamp(2 * (w * y - z * x), -1, 1));
        double ez = Math.atan2(2 * (w * z + x * y), 1 - 2 * (y * y + z * z));
        double[][] c = {{ex, ey, ez}, {ex + Math.PI, Math.PI - ey, ez + Math.PI}};
        if (last == null) return new double[] {Math.IEEEremainder(ex, 2 * Math.PI), ey, Math.IEEEremainder(ez, 2 * Math.PI)};
        double[] best = null;
        double bd = Double.MAX_VALUE;
        for (double[] k : c) {
            double[] v = {nearest(last[0], k[0]), nearest(last[1], k[1]), nearest(last[2], k[2])};
            double d = Math.abs(v[0] - last[0]) + Math.abs(v[1] - last[1]) + Math.abs(v[2] - last[2]);
            if (d < bd) { bd = d; best = v; }
        }
        return best;
    }

    private static void reapply(Bones bones, St st) {
        for (Map.Entry<String, float[]> e : st.out.entrySet()) {
            GeoBone b = bones.all.get(e.getKey());
            if (b == null) continue;
            var init = b.getInitialSnapshot();
            float[] v = e.getValue();
            b.setRotX(init.getRotX() + v[0]);
            b.setRotY(init.getRotY() + v[1]);
            b.setRotZ(init.getRotZ() + v[2]);
            b.setPosX(v[3]);
            b.setPosY(v[4]);
            b.setPosZ(v[5]);
            if (v.length > 8) {   // GROID 0.255: scale (the source's trail bones are hidden by a scale of 0 in its idles and walks)
                b.setScaleX(v[6]);
                b.setScaleY(v[7]);
                b.setScaleZ(v[8]);
            }
        }
    }

    /** {@code v} toward {@code to}: about 95% of the way in {@code ticks95} ticks, frame-rate independent. */
    static double ease(double v, double to, double dt, double ticks95) {
        return to + (v - to) * Math.exp(-3.0 * dt / Math.max(0.05, ticks95));
    }

    // ------------------------------------------------------------------------------------------------------------------------ targets

    private static final double TROT_K = 1.8, STRAFE_K = 0.6, BACK_K = 0.7, PROWL_K = 0.6, GALLOP_K = 2.9;
    private static final String[] CALM = {null, "g_idle_look", "g_idle_sniff", "g_idle_shake"}, FIGHT = {null, "g_idle_breathe", "g_idle_paw", "g_idle_lash"};
    /** GROID 0.255: a beast's own further idles, used where it has them (Nargacuga's stretch, sit, tail groom...); rain: its shake in the rain. */
    private static final String[] CALM_MORE = {"g_idle_preen", "g_idle_stretch", "g_idle_sit", "g_idle_groom_tail", "g_idle_listen", "g_idle_yawn", "g_idle_howl"},
            FIGHT_MORE = {"g_idle_sway", "g_idle_hiss", "g_idle_coil"};

    /** The idles this beast has for this mood (its base idle as null), the rain shake added in the rain. */
    private static java.util.List<String> idles(Mob mob, Library lib, String p, boolean fight) {
        java.util.List<String> out = new java.util.ArrayList<>(java.util.Arrays.asList(fight ? FIGHT : CALM));
        for (String c : fight ? FIGHT_MORE : CALM_MORE) if (lib.get(p + c) != null) out.add(c);
        if (!fight && lib.get(p + "g_idle_rain") != null && mob.level().isRainingAt(mob.blockPosition().above(2))) {
            out.add("g_idle_rain");
            out.add("g_idle_rain");
        }
        return out;
    }

    /** A clip this beast has, or null. */
    private static String has(Library lib, Bones bones, String clip) {
        return lib.get(clip) == null ? null : clip;
    }

    private static void targets(Mob mob, BeastGait.Gait g, Library lib, Bones bones, St st, double now) {
        for (Slot s : st.slots.values()) s.target = 0;
        double[] mv = BeastGait.motion(mob);   // ahead, aside (blocks a tick), turn (degrees a tick)
        st.f = ease(st.f, mv[0] * 20, st.dt, 5);   // eased again per frame: the client's positions arrive in steps, and a stride speed that
        st.s = ease(st.s, mv[1] * 20, st.dt, 5);   // follows them jitters the legs
        st.turn = ease(st.turn, mv[2], st.dt, 5);
        double f = st.f, s = st.s, turn = st.turn, v = Math.hypot(f, s), walk = Math.max(0.5, g.walkSpeed());
        st.moveAmt = Mth.clamp((v - 0.3) / Math.max(0.6, walk * 0.35), 0, 1);
        String p = g.pre() == null ? "" : g.pre();
        boolean gen = BeastGait.generatedGait(g), fight = mob.isAggressive() || mob.getTarget() != null;   // GROID 0.269: off for a beast on its original gait
        // GROID 0.254, its body in the world: falling (the fall loop takes it), a heavy landing (a one-shot laid over what follows), wading
        double vy = mob.getY() - mob.yo;
        boolean falling = !mob.onGround() && !mob.isInWater() && vy < -0.15;
        if (falling) st.fallV = Math.max(st.fallV, -vy);
        if (falling && lib.get(p + "g_fall") != null && (st.wasAir || vy < -0.3)) {
            st.wasAir = true;
            set(st, lib, bones, p + "g_fall", 1, false, 1);
            return;
        }
        if (st.wasAir && mob.onGround()) {
            if (st.fallV > 0.3) st.landAt = now;
            st.wasAir = false;
            st.fallV = 0;
        }
        Clip landClip = lib.get(p + "g_land");
        if (landClip != null && now - st.landAt < landClip.len) {
            double x = (now - st.landAt) / landClip.len;
            set(st, lib, bones, p + "g_land", 1.6 * (1 - x), false, 1);
            st.slot(p + "g_land", false).fixed = now - st.landAt;
        }
        boolean wading = gen && mob.isInWater() && mob.getFluidHeight(net.minecraft.tags.FluidTags.WATER) > 0.8 && lib.get(p + "g_wade") != null;

        // an override loop: flying, swimming, lying on its side, asleep (it is the whole body)
        String own = BeastGait.ownLoop(mob);
        String hunt = Hunt.loop(mob, v > 0.5, v > walk * 1.4);
        if (own != null && lib.get(own) != null) {
            set(st, lib, bones, own, 1, false, 1);
            return;
        }
        if (hunt != null && lib.get(hunt) != null && (hunt.endsWith("g_down_struggle") || hunt.endsWith("g_sleep") || gen && (hunt.endsWith("g_bleed_idle") || hunt.endsWith("g_exhausted")) && v < 0.5)) {
            set(st, lib, bones, hunt, 1, false, 1);
            return;
        }

        // how much it moves (0 standing, 1 stepping), and which way
        double move = Mth.clamp((v - 0.2) / Math.max(0.4, walk * 0.3), 0, 1);
        double cf = v > 1e-3 ? f / v : 1, cs = v > 1e-3 ? s / v : 0;
        double wF = Math.max(cf, 0) * Math.max(cf, 0), wB = Math.max(-cf, 0) * Math.max(-cf, 0), wR = Math.max(cs, 0) * Math.max(cs, 0), wL = Math.max(-cs, 0) * Math.max(-cs, 0);
        String back = gen ? has(lib, bones, p + "g_back") : null, sl = gen ? has(lib, bones, p + "g_strafe_l") : null, sr = gen ? has(lib, bones, p + "g_strafe_r") : null;
        if (back == null) { wF += wB; wB = 0; }   // no clip that way: ahead's stands in
        if (sl == null || sr == null) { wF += wL + wR; wL = wR = 0; }

        // ahead: the speed ladder, each clip at the speed it carries (limping: its limps)
        List<Object[]> ladder = new ArrayList<>();
        if (wading && (hunt == null || !hunt.contains("g_limp"))) {
            ladder.add(new Object[] {p + "g_wade", walk * 0.7});
        } else if (gen && hunt != null && lib.get(hunt) != null && hunt.contains("g_limp")) {
            ladder.add(new Object[] {hunt, walk * (hunt.endsWith("g_limp_run") ? 1.6 : hunt.endsWith("g_limp_heavy") ? 0.6 : 0.8)});
        } else {
            if (gen && fight && has(lib, bones, p + "g_prowl") != null) ladder.add(new Object[] {p + "g_prowl", walk * PROWL_K});
            String w = BeastGait.fightLook(mob, g.walk(), 1);
            ladder.add(new Object[] {lib.get(w) != null ? w : g.walk(), g.walkSpeed()});
            if (gen && has(lib, bones, p + "g_trot") != null) ladder.add(new Object[] {p + "g_trot", walk * TROT_K});
            if (g.run() != null && lib.get(g.run()) != null) ladder.add(new Object[] {g.run(), g.runSpeed()});
            if (gen && Hunt.enabled(mob) && has(lib, bones, p + "g_gallop") != null) ladder.add(new Object[] {p + "g_gallop", walk * GALLOP_K});
            ladder.sort((a, b) -> Double.compare((Double) a[1], (Double) b[1]));
        }
        double fwd = Math.max(v, 0);
        for (int i = 0; i < ladder.size(); i++) {
            double lo = (Double) ladder.get(i)[1], hi = i + 1 < ladder.size() ? (Double) ladder.get(i + 1)[1] : Double.MAX_VALUE;
            double k;
            if (i == 0 && fwd <= lo) k = 1;
            else if (fwd >= lo && fwd < hi) k = 1 - (fwd - lo) / (hi - lo);
            else if (i > 0 && fwd >= (Double) ladder.get(i - 1)[1] && fwd < lo) k = (fwd - (Double) ladder.get(i - 1)[1]) / (lo - (Double) ladder.get(i - 1)[1]);
            else if (i == ladder.size() - 1 && fwd >= lo) k = 1;
            else k = 0;
            if (k > 0) set(st, lib, bones, (String) ladder.get(i)[0], move * wF * k, true, fwd / (Double) ladder.get(i)[1]);
        }
        if (wB > 0) set(st, lib, bones, back, move * wB, true, v / (walk * BACK_K));
        if (wL > 0) set(st, lib, bones, sl, move * wL, true, v / (walk * STRAFE_K));
        if (wR > 0) set(st, lib, bones, sr, move * wR, true, v / (walk * STRAFE_K));

        // standing: turning on the spot, or an idle (a new one now and then, cross-faded)
        double still = 1 - move;
        String tl = gen ? has(lib, bones, p + "g_turn_l") : null, tr = gen ? has(lib, bones, p + "g_turn_r") : null;
        double turnK = tl != null && tr != null ? Mth.clamp((Math.abs(turn) - 0.4) / 1.6, 0, 1) : 0;
        if (turnK > 0) {
            BeastBody.Profile prof = BeastBody.of(mob);
            double r = Math.abs(turn) * Mth.DEG_TO_RAD * (prof == null ? 1.0 : prof.radius() * 0.8) * 20.0 / (walk * 0.5);
            set(st, lib, bones, turn > 0 ? tr : tl, still * turnK, true, r);
        }
        if ((int) now >= st.idleUntil || st.idleVariant < 0) {
            st.idleVariant = mob.getRandom().nextInt(64);
            st.idleUntil = (int) now + 60 + mob.getRandom().nextInt(80);
        }
        java.util.List<String> set = idles(mob, lib, p, fight);
        String pick = set.get(st.idleVariant % set.size());
        String idle = pick == null || !gen ? null : has(lib, bones, p + pick);
        if (idle == null) idle = BeastGait.fightLook(mob, g.idle(), 0);
        if (lib.get(idle) == null) idle = g.idle();
        if (gen && hunt != null && hunt.endsWith("g_bleed_idle") && lib.get(hunt) != null) idle = hunt;
        set(st, lib, bones, idle, still * (1 - turnK), false, 1);
    }

    private static void set(St st, Library lib, Bones bones, String clip, double w, boolean steps, double rate) {
        if (clip == null || w <= 0) return;
        Clip c = lib.get(clip);
        if (c == null) return;
        if (steps && !c.marked) {   // its sync marker, measured once
            c.foot = bones.marker(c);
            c.marked = true;
        }
        Slot s = st.slot(clip, steps);
        s.target += w;
        s.rate += (Mth.clamp(rate, 0.15, 2.5) - s.rate) * Math.min(1, st.dt / 4);
    }

    // ------------------------------------------------------------------------------------------------------------------------ the look

    /**
     * Where it looks, chosen here, never from the synced head yaw: on the server the move engine snaps the head to the body each tick of a move and
     * the look control turns it to the target between, so that yaw flipped back and forth and the head twirled. Aggressive (or a player close): the
     * nearest player it can see, tracked. Calm: a slow look round, now and then a glance. Measured from the body as drawn, wrapped and clamped.
     */
    private static void look(Mob mob, Bones bones, St st, float partial, double dt, boolean acting) {
        if (bones.neck.isEmpty()) return;
        float body = Mth.rotLerp(partial, mob.yBodyRotO, mob.yBodyRot);
        double ex = Mth.lerp(partial, mob.xo, mob.getX()), ez = Mth.lerp(partial, mob.zo, mob.getZ()), ey = Mth.lerp(partial, mob.yo, mob.getY()) + mob.getEyeHeight();
        net.minecraft.world.entity.player.Player p = mob.level().getNearestPlayer(ex, ey, ez, mob.isAggressive() ? 40 : 12, pl -> !pl.isSpectator() && pl.isAlive());
        float yaw, pitch;
        if (p != null && mob.hasLineOfSight(p)) {
            double dx = Mth.lerp(partial, p.xo, p.getX()) - ex, dz = Mth.lerp(partial, p.zo, p.getZ()) - ez, dy = Mth.lerp(partial, p.yo, p.getY()) + p.getEyeHeight() * 0.7 - ey;
            float want = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90F;
            yaw = Mth.wrapDegrees(want - body);
            pitch = (float) (-Mth.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * Mth.RAD_TO_DEG);
        } else {   // looking round: two slow waves, its own phase
            double t = mob.tickCount + partial + mob.getId() * 37;
            yaw = (float) (38 * Math.sin(t * 0.011) + 16 * Math.sin(t * 0.037));
            pitch = (float) (8 * Math.sin(t * 0.019) + 4);
        }
        st.rawYaw = yaw;
        yaw = Mth.clamp(yaw, -75F, 75F);
        pitch = Mth.clamp(pitch, -30F, 65F);   // it looks right down at whatever is at its feet
        double k = p != null && mob.isAggressive() ? 4 : 9;   // tracking prey: quick; looking round: slow
        st.lookYaw = (float) ease(st.lookYaw, yaw, dt, k);
        st.lookPitch = (float) ease(st.lookPitch, pitch, dt, k);
        st.lookW = ease(st.lookW, mob.isDeadOrDying() ? 0 : acting ? 0.3 : 1, dt, 6);
        for (int i = 0; i < bones.neck.size(); i++) {
            GeoBone b = bones.neck.get(i);
            float[] v = st.out.computeIfAbsent(b.getName(), key -> {   // no movement clip keys it: the action's pose as far as it is in, else its bind pose
                float[] act = st.action.get(key), base = new float[] {0, 0, 0, 0, 0, 0, 1, 1, 1};
                if (act != null) for (int a = 0; a < Math.min(9, act.length); a++) base[a] = a < 6 ? act[a] * (float) st.actionW : Mth.lerp((float) st.actionW, 1F, act[a]);
                return base;
            });
            float w = (float) (bones.share[i] * st.lookW) * Mth.DEG_TO_RAD;
            v[0] += -st.lookPitch * w;
            v[1] += -st.lookYaw * w;
        }
    }

    /** The test log: the slots carrying weight. */
    public static String describe(Mob mob) {
        St st = STATES.get(mob);
        if (st == null) return "-";
        StringBuilder b = new StringBuilder(String.format(java.util.Locale.ROOT, "phase %.2f act %.2f look %.2f(yaw %.0f raw %.0f) jump %.2f frozen %d/%d %s", st.phase, st.actionW, st.lookW, st.lookYaw, st.rawYaw, st.jump, st.flat, st.frames, st.jump > 0.6 ? st.jumpAt : ""));
        st.jump = 0;
        st.flat = st.frames = 0;
        st.slots.values().stream().filter(s -> s.w > 0.02).sorted((x, y) -> Double.compare(y.w, x.w))
                .forEach(s -> b.append(String.format(java.util.Locale.ROOT, " %s=%.2f@%.2f", s.clip.substring(s.clip.lastIndexOf('.') + 1), s.w, s.rate)));
        return b.toString();
    }
}
