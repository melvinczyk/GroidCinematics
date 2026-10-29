package com.groid.cinematics.dragon.client;

import com.groid.cinematics.dragon.client.model.DragonClips;
import com.groid.cinematics.dragon.client.model.DragonClipsLook;
import com.groid.cinematics.dragon.client.model.DragonClipsWalk;
import com.groid.cinematics.dragon.client.model.DragonModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;

/**
 * Which of the bbv clips each dragon is playing. The server names a clip and when it starts ({@link com.groid.cinematics.dragon.DragonNet});
 * between clips the dragon flies (Fly), stands (Groundidle) or walks (Walk_headlow). A new clip fades in over a few ticks from whatever was on.
 */
public final class DragonAnimState {
    private static final float FADE = 6;
    private static final Map<String, AnimationDefinition> CLIPS = new HashMap<>();
    private static final Map<Integer, State> STATES = new HashMap<>();
    private static final java.util.Set<String> LAYERS = new java.util.HashSet<>(java.util.List.of("fire_fly", "roar", "bite", "look_down", "turn_left", "turn_right", "walk_up"));
    private static final Vector3f CACHE = new Vector3f();

    static {
        clip("fly", DragonClips.Fly);
        clip("latch", DragonClips.Flytolatchontower);
        clip("breath_mid", DragonClips.Breathmiddelhealth);
        clip("go_dive", DragonClips.Gotodive);
        clip("fire_fly", DragonClips.Firefly);
        clip("ground_idle", DragonClips.Groundidle);
        clip("ground_fire", DragonClips.Groundfire);
        clip("stomp", DragonClips.Stomp);
        clip("walk", DragonClips.Walk_headlow);
        clip("walk_up", DragonClips.Walk_headup);
        clip("dive", DragonClips.Dive);
        clip("smack", DragonClips.Smack);
        clip("tower_attack", DragonClips.Towerattack);
        clip("roar", DragonClips.Roar);
        // bbv's slide carries the model 2,200 units away (its teleport): the leap moves the body itself, so the clip keeps only the crouch and lunge
        clip("slide", tame(DragonClips.Slide, "Body2", 30F));
        clip("tail", DragonClips.Tailwip);
        clip("bite", DragonClips.Bite);
        clip("ground_breath", DragonClips.Groundbreath);
        clip("turn_left", DragonClips.turnleft);
        clip("turn_right", DragonClips.turnright);
        clip("cutscene", DragonClips.Cutscene);
        clip("look_down", DragonClipsLook.Lookdown);
        clip("walk_new", DragonClipsWalk.Walk_headupnew);
        // ours (tools/gen_dragon_anims.py)
        com.groid.cinematics.dragon.client.model.DragonExtraClips.load().forEach((n, c) -> {
            clip(n, c);
            LAYERS.add(n);
        });
        // our own small reaction clips only nudged the neck and wings (barely different from standing): bbv's own clips stand in for them
        alias("flinch", "bite");
        alias("land", "stomp");
        alias("crouch_takeoff", "slide");
        alias("collapsed", "ground_fire");
        alias("shake_off", "tail");
        alias("look_around", "turn_left");
        alias("sniff", "look_down");
        alias("growl", "roar");
    }

    private DragonAnimState() {}

    /** {@code def} with the position keys of {@code bone} held within {@code max} of its rest. */
    private static AnimationDefinition tame(AnimationDefinition def, String bone, float max) {
        AnimationDefinition.Builder b = AnimationDefinition.Builder.withLength(def.lengthInSeconds());
        if (def.looping()) b.looping();
        def.boneAnimations().forEach((name, channels) -> {
            for (AnimationChannel c : channels) {
                Keyframe[] keys = c.keyframes();
                if (name.equals(bone) && c.target() == AnimationChannel.Targets.POSITION) {
                    keys = java.util.Arrays.stream(keys).map(k -> new Keyframe(k.timestamp(), new org.joml.Vector3f(
                            net.minecraft.util.Mth.clamp(k.target().x(), -max, max), net.minecraft.util.Mth.clamp(k.target().y(), -max, max),
                            net.minecraft.util.Mth.clamp(k.target().z(), -max, max)), k.interpolation())).toArray(Keyframe[]::new);
                }
                b.addAnimation(name, new AnimationChannel(c.target(), keys));
            }
        });
        return b.build();
    }

    /** {@code name} plays {@code target}'s clip (and layers or not as it does). */
    private static void alias(String name, String target) {
        CLIPS.put(name, CLIPS.get(target));
        if (LAYERS.contains(target)) LAYERS.add(name);
        else LAYERS.remove(name);
    }

    private static void clip(String name, AnimationDefinition def) {
        CLIPS.put(name, def);
    }

    public static boolean known(String name) {
        return CLIPS.containsKey(name);
    }

    static final class State {
        boolean ground;
        boolean eyes = true;
        String clip = "";
        float start;
        float speed = 1;
        /** What was showing when the clip started (a base loop or another clip), faded out under it. */
        String from = "";
        float fromStart;
        float fromSpeed = 1;
        net.minecraft.world.phys.Vec3 head;
        float lastAge = -1, turn, lookYaw, lookPitch, bank, wing, wing4;
        /** The stance loop's own clock: it runs faster as the dragon walks faster, so its feet keep up with the ground. */
        float loopAge = -1, loopClock;
        net.minecraft.world.phys.Vec3 chest;
        /** Dev ({@code dragonboxes}): the drawn claws, feet, tail tip and wingtips, by name. */
        final java.util.Map<String, net.minecraft.world.phys.Vec3> bones = new java.util.HashMap<>();
    }

    static State get(int id) {
        return STATES.computeIfAbsent(id, k -> new State());
    }

    public static void receive(int entity, String clip, boolean ground, boolean eyes, float speed) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        State s = get(entity);
        s.ground = ground;
        s.eyes = eyes;
        if (clip.isEmpty()) return;
        float now = level.getEntity(entity) instanceof EnderDragon d ? d.tickCount : 0;
        if (clip.equals("-")) clip = "";
        s.from = s.clip.isEmpty() ? "" : s.clip;
        s.fromStart = s.start;
        s.fromSpeed = s.speed;
        s.clip = clip;
        s.start = now;
        s.speed = speed;
    }

    /** The head and chest as last drawn (world positions); null until it has been drawn. */
    @org.jetbrains.annotations.Nullable
    public static net.minecraft.world.phys.Vec3 head(int entity) {
        State s = STATES.get(entity);
        return s == null ? null : s.head;
    }

    @org.jetbrains.annotations.Nullable
    public static net.minecraft.world.phys.Vec3 chest(int entity) {
        State s = STATES.get(entity);
        return s == null ? null : s.chest;
    }

    /** Dev: the renderer also keeps the limbs' places ({@link #bones}), for matching the server's blows to the drawn body. */
    public static boolean measure;

    public static java.util.Map<String, net.minecraft.world.phys.Vec3> bones(int entity) {
        return get(entity).bones;
    }

    static void track(int entity, net.minecraft.world.phys.Vec3 head, net.minecraft.world.phys.Vec3 chest) {
        State s = get(entity);
        s.head = head;
        s.chest = chest;
    }

    public static boolean eyes(EnderDragon d) {
        State s = STATES.get(d.getId());
        return s == null || s.eyes;
    }

    public static void forget(int entity) {
        STATES.remove(entity);
    }

    /** Poses the model for this frame. */
    static void pose(DragonModel<EnderDragon> model, EnderDragon d, float age) {
        model.root().getAllParts().forEach(ModelPart::resetPose);
        State s = get(d.getId());
        keyframes(model, d, age, s);
        DragonAlive.apply(model, d, age, s, clipOn(s, age));
    }

    /** The clip playing now (one that has run out counts as none), or "". */
    static String clipOn(State s, float age) {
        AnimationDefinition c = s.clip.isEmpty() ? null : CLIPS.get(s.clip);
        if (c == null) return "";
        float elapsed = (age - s.start) * s.speed;
        return !c.looping() && elapsed / 20F > c.lengthInSeconds() ? "" : s.clip;
    }

    private static void keyframes(DragonModel<EnderDragon> model, EnderDragon d, float age, State s) {
        AnimationDefinition clip = s.clip.isEmpty() ? null : CLIPS.get(s.clip);
        float elapsed = (age - s.start) * s.speed;
        if (clip != null && !clip.looping() && elapsed / 20F > clip.lengthInSeconds()) clip = null;
        String base = base(d, s);
        float loop = loopTime(d, s, base, age);
        if (clip != null && overlay(s.clip)) {
            // a clip that moves only the neck, jaw or wings (a roar, a bite, a flinch) plays on top of the stance, as bbv layers them
            play(model, CLIPS.get(base), loop, 1);
            float in = Mth.clamp(elapsed / FADE, 0, 1);
            float out = clip.looping() ? 1 : Mth.clamp((clip.lengthInSeconds() * 20F - elapsed) / FADE, 0, 1);
            play(model, clip, elapsed, Math.min(in, out));
            return;
        }
        AnimationDefinition ended = s.clip.isEmpty() ? null : CLIPS.get(s.clip);
        if (clip == null) {
            // a one-shot that ended fades back into the loop (an overlay has already faded itself out)
            float since = ended == null || overlay(s.clip) ? FADE : elapsed - ended.lengthInSeconds() * 20F;
            float k = Mth.clamp(since / FADE, 0, 1);
            play(model, CLIPS.get(base), loop, k);
            if (k < 1) play(model, ended, ended.lengthInSeconds() * 20F - 0.01F, 1 - k);
            return;
        }
        float k = Mth.clamp(elapsed / FADE, 0, 1);
        play(model, clip, elapsed, k);
        if (k < 1) {
            AnimationDefinition from = s.from.isEmpty() || CLIPS.get(s.from) == null || overlay(s.from) ? CLIPS.get(base) : CLIPS.get(s.from);
            float ft = from == CLIPS.get(base) ? loop : (age - s.fromStart) * s.fromSpeed;
            if (from != null) play(model, from, ft, 1 - k);
        }
    }

    /**
     * bbv's clips that move only part of the body (the neck and jaw, the wings' fire pose): bbv always plays them over its walk, idle or fly
     * loop, and alone they leave the rest in the model's rest pose, legs straight and wings flat. Ours (dragon_extra.json) are all of this kind.
     * (bbv's forward, Holdplayer and Grab are the same but bbv never plays them, so they are left out.)
     */

    static boolean overlay(String name) {
        return LAYERS.contains(name);
    }

    /** bbv's Walk, at half bbv's size, steps some 0.22 blocks a tick: faster or slower, the cycle runs faster or slower with it. */
    private static float loopTime(EnderDragon d, State s, String base, float age) {
        float dt = s.loopAge < 0 ? 0 : Mth.clamp(age - s.loopAge, 0, 4);
        s.loopAge = age;
        float rate = 1;
        if (base.equals("walk")) rate = (float) Mth.clamp(Math.hypot(d.getX() - d.xo, d.getZ() - d.zo) / 0.22, 0.6, 2.6);
        s.loopClock += dt * rate;
        return s.loopClock;
    }

    private static String base(EnderDragon d, State s) {
        if (!s.ground) return "fly";
        double v = Math.hypot(d.getX() - d.xo, d.getZ() - d.zo);
        return v > 0.04 ? "walk" : "ground_idle";
    }

    private static void play(DragonModel<EnderDragon> model, AnimationDefinition def, float ticks, float weight) {
        if (def == null || weight <= 0.001F) return;
        KeyframeAnimations.animate(model, def, (long) (ticks * 50F), weight, CACHE);
    }
}
