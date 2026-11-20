package com.groid.cinematics.added.beast;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;

/**
 * GROID: a beast's animation state machine (the M3H, Unnamed Monster and MHEF/Dinosauria beasts): what its body is doing, decided in one place.
 * <p>
 * <b>The server is the authority.</b> A beast is either free (its body follows its movement: idle, walk, turn, the Hunt's loops) or in an
 * <i>action</i>: one of its clips (a move, a flinch, a stagger, a roar), started by {@link #action} and ended by {@link #stop} or by the clip's own
 * length. The action rides the beast's synced ANIMATION value as {@code clip|serial} (or {@code empty|serial}) and stays there: it is never cleared
 * back, so no client can miss it, a move played twice in a row restarts (the serial), and the end reaches the client the tick the server frees the body.
 * <p>
 * <b>The client plays the action on one controller</b> ({@link Body}); its movement is a blend space ({@link BeastPose}) the action's pose is
 * cross-faded over, so there is never a frame with no clip on the bones, and nothing ever switches.
 * <p>
 * What it replaced (0.250): the request was a bare clip name the server cleared to "undefined" 3 ticks later; a second, separate "procedure" controller
 * played it and the movement controller stood down; the server freed the body (a move's end, a cancel, a flinch) without the client knowing, so the
 * beast slid on in its attack pose; between the two controllers a frame went undriven and the pose popped toward rest; a repeat inside 3 ticks was lost.
 * docs/MOB_ART.md, pitfall 26.
 */
public final class BeastAnim {
    private BeastAnim() {}

    static final String SEP = "|", EMPTY = "empty";

    /** Per beast, each side its own (BeastMaps: identity keys). */
    static final class St {
        String clip;   // the action, or null when free
        int serial, start, end = Integer.MAX_VALUE;
        String seen;   // client: the last synced value acted on
    }

    private static final Map<Entity, St> STATES = BeastMaps.weak();

    private static St st(Entity e) {
        return STATES.computeIfAbsent(e, k -> new St());
    }

    /** Both families' moves play at this speed (UmCombat.TEMPO, M3hCombat.TEMPO). */
    public static double tempo(Entity e) {
        return com.groid.cinematics.added.m3h.M3hCombat.TEMPO;
    }

    // ------------------------------------------------------------------------------------------------------------------------ server

    /** Server: start {@code clip} as its action now (replacing any). It ends at the clip's length, or sooner by {@link #stop}. */
    public static void action(Entity e, String clip) {
        if (e.level().isClientSide()) return;
        if (e instanceof HuntActor a) {   // GROID: an Antarchy beast: its own controller plays the Hunt's clips (no state machine)
            if (clip != null && !clip.isEmpty() && !clip.equals(EMPTY)) a.groid$huntPlay(clip);
            return;
        }
        if (clip == null || clip.isEmpty() || clip.equals(EMPTY)) {
            stop(e);
            return;
        }
        St s = st(e);
        s.clip = clip;
        s.serial++;
        s.start = e.tickCount;
        float secs = BeastParts.clipSeconds(e, clip);
        s.end = secs > 0 ? e.tickCount + Math.max(1, (int) Math.ceil(secs * 20.0 / tempo(e))) : Integer.MAX_VALUE;
        BeastParts.setPlaying(e, clip);
        write(e, clip + SEP + s.serial);
    }

    /** Server: free its body (the move ended or was cut short). */
    public static void stop(Entity e) {
        if (e.level().isClientSide() || e instanceof HuntActor) return;
        St s = st(e);
        BeastParts.setPlaying(e, EMPTY);
        if (s.clip == null && s.seen != null) return;   // already free and said so
        s.clip = null;
        s.serial++;
        s.end = Integer.MAX_VALUE;
        s.seen = EMPTY + SEP + s.serial;
        write(e, s.seen);
    }

    /** Both sides: the action playing, or null when the body is free. */
    public static String current(Entity e) {
        St s = STATES.get(e);
        return s == null ? null : s.clip;
    }

    /** Server: the tick its action began (the zones time the clip from it), or -1. */
    public static int startTick(Entity e) {
        St s = STATES.get(e);
        return s == null || s.clip == null ? -1 : s.start;
    }

    private static final Map<Class<?>, Method> SET = new java.util.concurrent.ConcurrentHashMap<>();

    private static void write(Entity e, String v) {
        try {
            Method m = SET.computeIfAbsent(e.getClass(), c -> {
                try {
                    return c.getMethod("setAnimation", String.class);
                } catch (NoSuchMethodException ex) {
                    return null;
                }
            });
            if (m != null) m.invoke(e, v);
        } catch (ReflectiveOperationException ignored) {
            // no synced value: the server still runs the move
        }
        St s = st(e);
        if (v.contains(SEP)) s.seen = v;
    }

    /**
     * Each tick, both sides (the families' animation syncs). Server: a bare clip name set by the original mods' own procedures becomes an action, and
     * an action past its clip's length ends. Client: a new synced value starts or ends the action.
     */
    public static void sync(Entity e, Supplier<String> synced, Consumer<String> play) {
        String v = synced.get();
        St s = st(e);
        if (!e.level().isClientSide()) {
            if (!v.contains(SEP) && !v.equals(s.seen)) {   // a request the old way
                if (v.equals("undefined") || v.isEmpty()) {
                    if (s.seen != null) write(e, s.seen);
                } else action(e, v);
            }
            if (s.clip != null && e.tickCount >= s.end) stop(e);
            return;
        }
        if (!v.contains(SEP) || v.equals(s.seen)) return;
        s.seen = v;
        int i = v.lastIndexOf(SEP);
        String clip = v.substring(0, i);
        int serial;
        try {
            serial = Integer.parseInt(v.substring(i + 1));
        } catch (NumberFormatException ex) {
            return;
        }
        s.serial = serial;
        s.start = e.tickCount;
        s.clip = clip.equals(EMPTY) ? null : clip;
        play.accept(clip);
    }

    // ------------------------------------------------------------------------------------------------------------------------ client

    private static final Map<String, RawAnimation> ONCE = new java.util.concurrent.ConcurrentHashMap<>(), HOLD = new java.util.concurrent.ConcurrentHashMap<>();

    /**
     * A beast's one GeckoLib controller: its action while the server has one (at the move tempo), its death when it dies, else nothing. Its movement
     * is not a controller at all: {@link BeastPose} builds it as a blend space and cross-fades this controller's pose over it.
     */
    public static final class Body<T extends GeoAnimatable> extends AnimationController<T> {
        private int serial = Integer.MIN_VALUE;
        private boolean done;

        private Body(T animatable, double tempo, AnimationStateHandler<T> handler) {
            super(animatable, "action", 1, handler);
            this.setAnimationSpeedHandler(a -> a instanceof LivingEntity le && le.isDeadOrDying() ? 1.0 : tempo);
        }

        /** {@code death}: its death clip (null: its gait's, or the Hunt's held one). */
        @SuppressWarnings("unchecked")
        public static <T extends GeoAnimatable> Body<T> of(T animatable, java.util.function.Function<T, String> death) {
            Body<T>[] ref = new Body[1];
            ref[0] = new Body<>(animatable, tempo((Entity) animatable), ev -> ref[0].handle(ev, death));
            return ref[0];
        }

        private PlayState handle(AnimationState<T> ev, java.util.function.Function<T, String> death) {
            Entity e = (Entity) this.animatable;
            if (e instanceof LivingEntity le && le.isDeadOrDying()) {
                String d = death != null ? death.apply(this.animatable) : deathClip(e);
                return d == null ? PlayState.STOP : ev.setAndContinue(HOLD.computeIfAbsent(d, c -> RawAnimation.begin().thenPlayAndHold(c)));
            }
            St s = STATES.get(e);
            String clip = s == null ? null : s.clip;
            if (clip == null) return PlayState.STOP;
            if (s.serial != this.serial) {   // a new action (or the same one again): from its first frame
                this.serial = s.serial;
                this.done = false;
                this.forceAnimationReset();
            } else if (!this.done && this.currentAnimation != null && clip.equals(this.currentAnimation.animation().name()) && this.getAnimationState() == State.STOPPED) {
                this.done = true;
            }
            if (this.done) {   // played out here: free, ahead of the server's word
                s.clip = null;
                BeastParts.setPlaying(e, EMPTY);
                return PlayState.STOP;
            }
            return ev.setAndContinue(ONCE.computeIfAbsent(clip, c -> RawAnimation.begin().thenPlay(c)));
        }
    }

    /** Its death clip: its gait's own, else the Hunt's (held). */
    static String deathClip(Entity e) {
        BeastGait.Gait g = BeastGait.of(e);
        if (g != null && g.death() != null) return g.death();
        return Hunt.death(e);
    }
}
