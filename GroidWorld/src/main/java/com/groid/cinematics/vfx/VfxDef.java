package com.groid.cinematics.vfx;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * GROID: one effect file, {@code assets/groidcinematics/vfx/<id>.json}, as read (docs/VFX.md is the format). An effect is layers on one timeline;
 * a layer is either an emitter of sprite particles ({@link Type#SPRITE}) or a mesh drawn from curves alone, with no particles at all: an expanding
 * {@link Type#RING} (shockwaves, ripples), a {@link Type#BEAM} (breath, rays, lightning), an {@link Type#ARC} (a swung blade's crescent), a
 * {@link Type#COLUMN} (geysers, pillars of light, twisters) and a {@link Type#SPHERE} (domes, blast shells). Pure Java: the parser runs in the tests and
 * the same rules run in {@code tools/vfx_editor}.
 */
public final class VfxDef {
    public enum Type { SPRITE, RING, BEAM, ARC, COLUMN, SPHERE }

    public enum Blend { ADD, ALPHA }

    /** How a sprite faces: the camera, flat on the ground, square to the effect's direction, or stretched along its own velocity. */
    public enum Orient { CAMERA, FLAT, DIR, VEL }

    public enum Shape { POINT, SPHERE, DISC, RING, CONE, LINE, BOX, PATH }

    /** Where a particle's velocity points: out of the shape's centre, along the effect's direction, up, anywhere, or nowhere. */
    public enum Vel { OUT, DIR, UP, RAND, NONE }

    /** Where a layer sits: the effect's origin, its target (a beam's far end), half way, or (sprites) along the line between. */
    public enum Anchor { ORIGIN, TARGET, MID }

    public final String id;
    /** Ticks after which the effect is gone whatever is still alive (a guard; normally it ends when its last layer and particle do). */
    public final int life;
    public final Layer[] layers;
    /** Ticks until every layer has stopped making things (its particles may live on). */
    public final int emitEnd;

    private VfxDef(String id, int life, Layer[] layers) {
        this.id = id;
        this.layers = layers;
        int end = 0, longest = 0;
        for (Layer l : layers) {
            end = Math.max(end, l.delay + l.dur);
            longest = Math.max(longest, l.delay + l.dur + (l.type == Type.SPRITE ? (int) Math.ceil(l.life.max) + 2 : 0));
        }
        this.emitEnd = end;
        this.life = life > 0 ? life : longest + 2;
    }

    public static final class Layer {
        public String name;
        public Type type = Type.SPRITE;
        public String tex = "glow";
        /** Frames in the texture (a horizontal strip); 0: read from the sprite manifest. */
        public int frames;
        /** 0: the frames play over each particle's life; 1: one random frame each; 2: they loop at {@link #fps}. */
        public int anim;
        public float fps = 20;
        public Blend blend = Blend.ADD;
        public int delay, dur = 1;
        public VfxGradient color = VfxGradient.WHITE;
        public VfxCurve alpha = VfxCurve.ONE;
        /** Colour multiplier (above 1 burns toward white under additive blending). */
        public float bright = 1;
        public Anchor at = Anchor.ORIGIN;
        /** Offset from the anchor in the effect's own frame: forward (along its direction), up, right. Scaled. */
        public float ofwd, oup, oright;
        /** Particles' positions follow the effect's origin (an attached effect's origin follows its entity) rather than staying where born. */
        public boolean local;

        // ---- sprites
        public int[] burstAt = new int[0], burstN = new int[0];
        public float rate;
        public int max = 48;
        /** Only made by other layers' particles dying or striking ground ({@link #subDeath}, {@link #subHit}). */
        public boolean spawned;
        public Shape shape = Shape.POINT;
        public float r = 0, r0 = 0, angle = 25, len = 1, bx = 1, by = 1, bz = 1;
        public boolean surface, shapeOnDir;
        public Vel vel = Vel.OUT;
        public VfxCurve speed = VfxCurve.ZERO, up = VfxCurve.ZERO;
        public float spread = 0, inherit = 0;
        public VfxCurve life = VfxCurve.of(20), size = VfxCurve.ONE, sizeLife = VfxCurve.ONE, rot = VfxCurve.ZERO, spin = VfxCurve.ZERO;
        public float stretch;
        public Orient orient = Orient.CAMERA;
        public float gravity, drag = 1, swirl, pull, noise;
        public boolean collide;
        public float bounce;
        public int trail;
        public float trailWidth = 1;
        public String subDeath, subHit;
        public int subCount = 1, subDeathIdx = -1, subHitIdx = -1;

        // ---- meshes
        public VfxCurve radius = VfxCurve.ONE, width = VfxCurve.ONE, height = VfxCurve.ZERO, radiusTop;
        public int segments = 32;
        /** Texture repeats round a ring / column / sphere, or blocks per repeat along a beam. */
        public float repeat = 1;
        /** Texture scroll a tick (along a beam, up a column, round a ring). */
        public float scroll;
        public float tilt, twist;
        /** A ring, column or arc stands square to the effect's direction instead of flat on the ground / upright. */
        public boolean axisDir;
        // beams
        public float jitter;
        public int rejitter = 2, branches;
        public VfxCurve grow = VfxCurve.ONE;
        public float beamLen = 8;
        // arcs
        public float span = 150, tailDeg = 90;
        public VfxCurve sweep;

        /** The life of a particle of this layer at its longest. */
        public float maxLife() {
            return life.max;
        }
    }

    // ---- reading -----------------------------------------------------------------------------------------------------------------------

    public static VfxDef parse(String id, String json) {
        JsonObject o = JsonParser.parseString(json).getAsJsonObject();
        List<Layer> out = new ArrayList<>();
        JsonArray ls = o.getAsJsonArray("layers");
        if (ls == null) throw new IllegalArgumentException(id + ": no layers");
        for (JsonElement e : ls) out.add(layer(id, e.getAsJsonObject()));
        Layer[] layers = out.toArray(new Layer[0]);
        for (Layer l : layers) {
            l.subDeathIdx = index(id, layers, l.subDeath);
            l.subHitIdx = index(id, layers, l.subHit);
        }
        return new VfxDef(id, o.has("life") ? o.get("life").getAsInt() : 0, layers);
    }

    private static int index(String id, Layer[] layers, String name) {
        if (name == null) return -1;
        for (int i = 0; i < layers.length; i++) if (name.equals(layers[i].name)) {
            if (layers[i].type != Type.SPRITE) throw new IllegalArgumentException(id + ": sub-emitter '" + name + "' is not a sprite layer");
            return i;
        }
        throw new IllegalArgumentException(id + ": no layer named '" + name + "'");
    }

    private static <E extends Enum<E>> E en(JsonObject o, String key, Class<E> c, E dflt) {
        return o.has(key) ? Enum.valueOf(c, o.get(key).getAsString().toUpperCase(Locale.ROOT)) : dflt;
    }

    private static float f(JsonObject o, String key, float dflt) {
        return o.has(key) ? o.get(key).getAsFloat() : dflt;
    }

    private static int i(JsonObject o, String key, int dflt) {
        return o.has(key) ? o.get(key).getAsInt() : dflt;
    }

    private static boolean b(JsonObject o, String key) {
        return o.has(key) && o.get(key).getAsBoolean();
    }

    private static String s(JsonObject o, String key, String dflt) {
        return o.has(key) ? o.get(key).getAsString() : dflt;
    }

    private static Layer layer(String id, JsonObject o) {
        Layer l = new Layer();
        l.name = s(o, "name", null);
        l.type = en(o, "type", Type.class, Type.SPRITE);
        l.tex = s(o, "tex", l.type == Type.SPRITE ? "glow" : "band");
        l.frames = i(o, "frames", 0);
        String anim = s(o, "anim", "life");
        if (anim.startsWith("loop")) {
            l.anim = 2;
            l.fps = anim.contains(":") ? Float.parseFloat(anim.substring(anim.indexOf(':') + 1)) : 20;
        } else l.anim = anim.equals("random") ? 1 : 0;
        l.blend = en(o, "blend", Blend.class, Blend.ADD);
        l.delay = i(o, "delay", 0);
        l.color = VfxGradient.parse(o.get("color"), VfxGradient.WHITE);
        l.alpha = VfxCurve.parse(o.get("alpha"), l.type == Type.SPRITE ? VfxCurve.parse(JsonParser.parseString("[[0,0],[0.1,1],[1,0]]"), null) : VfxCurve.ONE);
        l.bright = f(o, "bright", 1);
        l.at = en(o, "at", Anchor.class, Anchor.ORIGIN);
        if (o.has("offset")) {
            JsonArray a = o.getAsJsonArray("offset");
            l.ofwd = a.get(0).getAsFloat();
            l.oup = a.get(1).getAsFloat();
            l.oright = a.size() > 2 ? a.get(2).getAsFloat() : 0;
        }
        l.local = b(o, "local");
        if (l.type == Type.SPRITE) sprite(id, l, o);
        else mesh(l, o);
        return l;
    }

    private static void sprite(String id, Layer l, JsonObject o) {
        JsonObject emit = o.has("emit") ? o.getAsJsonObject("emit") : new JsonObject();
        l.rate = f(emit, "rate", 0);
        if (emit.has("burst")) {
            JsonElement b = emit.get("burst");
            if (b.isJsonPrimitive()) {
                l.burstAt = new int[] {0};
                l.burstN = new int[] {b.getAsInt()};
            } else {
                JsonArray a = b.getAsJsonArray();
                l.burstAt = new int[a.size()];
                l.burstN = new int[a.size()];
                for (int k = 0; k < a.size(); k++) {
                    l.burstAt[k] = a.get(k).getAsJsonArray().get(0).getAsInt();
                    l.burstN[k] = a.get(k).getAsJsonArray().get(1).getAsInt();
                }
            }
        }
        l.spawned = b(o, "spawned");
        int lastBurst = 0;
        for (int t : l.burstAt) lastBurst = Math.max(lastBurst, t + 1);
        l.dur = i(o, "dur", l.rate > 0 ? 20 : Math.max(1, lastBurst));
        l.max = i(o, "max", 48);
        if (o.has("shape")) {
            JsonObject sh = o.getAsJsonObject("shape");
            l.shape = en(sh, "type", Shape.class, Shape.POINT);
            l.r = f(sh, "r", 1);
            l.r0 = f(sh, "r0", 0);
            l.angle = f(sh, "angle", 25);
            l.len = f(sh, "len", 1);
            if (sh.has("box")) {
                JsonArray a = sh.getAsJsonArray("box");
                l.bx = a.get(0).getAsFloat();
                l.by = a.get(1).getAsFloat();
                l.bz = a.get(2).getAsFloat();
            }
            l.surface = b(sh, "surface");
            l.shapeOnDir = b(sh, "onDir");
        }
        if (o.has("vel")) {
            JsonObject v = o.getAsJsonObject("vel");
            l.vel = en(v, "mode", Vel.class, Vel.OUT);
            l.speed = VfxCurve.parse(v.get("speed"), VfxCurve.ZERO);
            l.up = VfxCurve.parse(v.get("up"), VfxCurve.ZERO);
            l.spread = f(v, "spread", 0);
            l.inherit = f(v, "inherit", 0);
        } else l.vel = Vel.NONE;
        l.life = VfxCurve.parse(o.get("life"), VfxCurve.of(20));
        if (l.life.overLife()) throw new IllegalArgumentException(id + ": a particle's life is a number or a range, not a curve");
        l.size = VfxCurve.parse(o.get("size"), VfxCurve.ONE);
        l.sizeLife = VfxCurve.parse(o.get("sizeLife"), VfxCurve.ONE);
        l.rot = VfxCurve.parse(o.get("rot"), VfxCurve.range(0, 360));
        l.spin = VfxCurve.parse(o.get("spin"), VfxCurve.ZERO);
        l.stretch = f(o, "stretch", 0);
        l.orient = en(o, "orient", Orient.class, l.stretch > 0 ? Orient.VEL : Orient.CAMERA);
        l.gravity = f(o, "gravity", 0);
        l.drag = f(o, "drag", 1);
        l.swirl = f(o, "swirl", 0);
        l.pull = f(o, "pull", 0);
        l.noise = f(o, "noise", 0);
        l.collide = b(o, "collide");
        l.bounce = f(o, "bounce", 0);
        if (o.has("trail")) {
            JsonObject t = o.getAsJsonObject("trail");
            l.trail = Math.max(2, Math.min(16, i(t, "len", 6)));
            l.trailWidth = f(t, "width", 1);
        }
        if (o.has("sub")) {
            JsonObject s = o.getAsJsonObject("sub");
            l.subDeath = s(s, "death", null);
            l.subHit = s(s, "hit", null);
            l.subCount = i(s, "count", 1);
        }
    }

    private static void mesh(Layer l, JsonObject o) {
        l.dur = i(o, "dur", 20);
        l.radius = VfxCurve.parse(o.get("radius"), VfxCurve.ONE);
        l.radiusTop = VfxCurve.parse(o.get("radiusTop"), null);
        l.width = VfxCurve.parse(o.get("width"), VfxCurve.ONE);
        l.height = VfxCurve.parse(o.get("height"), VfxCurve.ZERO);
        l.segments = Math.max(3, Math.min(96, i(o, "segments", l.type == Type.SPHERE ? 16 : 32)));
        l.repeat = f(o, "repeat", 1);
        l.scroll = f(o, "scroll", 0);
        l.tilt = f(o, "tilt", 0);
        l.twist = f(o, "twist", 0);
        l.axisDir = b(o, "axisDir");
        l.jitter = f(o, "jitter", 0);
        l.rejitter = Math.max(1, i(o, "rejitter", 2));
        l.branches = i(o, "branches", 0);
        l.grow = VfxCurve.parse(o.get("grow"), VfxCurve.ONE);
        l.beamLen = f(o, "len", 8);
        l.span = f(o, "span", 150);
        l.tailDeg = f(o, "tail", 90);
        l.sweep = VfxCurve.parse(o.get("sweep"), null);
        l.size = VfxCurve.parse(o.get("size"), VfxCurve.ONE);
    }
}
