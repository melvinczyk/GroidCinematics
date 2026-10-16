package com.groid.cinematics.cinema.perform;

import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

/**
 * An actor's whole performance for a scene: timeline layers laid together, a boss's own animation clips played at chosen times,
 * and procedural motion (breath, speech) on top. {@link #apply} evaluates all of it at one scene time into a {@link Sink}, so a
 * boss held with no AI still moves like a character in a film. Generic: a boss's model supplies the sink.
 */
public final class Performance {
    /** Where a performance goes: a model's bones. Everything adds to what is already on the bone. */
    public interface Sink {
        void rot(String bone, float xDeg, float yDeg, float zDeg);

        void pos(String bone, float x, float y, float z);

        /** One of the boss's own animations, {@code seconds} into it, at {@code weight}. */
        void clip(AnimationDefinition def, float seconds, float weight);
    }

    /** A boss's animation played at scene time {@code start} (ticks): faded in and out over its run. */
    public record Clip(AnimationDefinition def, float start, float speed, float fadeIn, float run, float fadeOut, float weight, boolean loop) {
        float weightAt(float time) {
            float u = time - start;
            if (u < 0 || u > run + fadeOut) return 0F;
            float in = fadeIn <= 0 ? 1F : Mth.clamp(u / fadeIn, 0F, 1F);
            float out = fadeOut <= 0 ? 1F : 1F - Mth.clamp((u - run) / fadeOut, 0F, 1F);
            return weight * smooth(in) * smooth(out);
        }

        float secondsAt(float time) {
            float s = (time - start) / 20F * speed;
            float len = def.lengthInSeconds();
            if (loop && len > 0) s %= len;
            return Math.min(s, len);
        }
    }

    private final List<Timeline> layers = new ArrayList<>();
    private final List<Clip> clips = new ArrayList<>();
    private final List<BiConsumer<Float, Sink>> procedural = new ArrayList<>();

    public Timeline layer() {
        Timeline t = new Timeline();
        layers.add(t);
        return t;
    }

    public Performance clip(AnimationDefinition def, float start, float speed, float fadeIn, float run, float fadeOut, float weight) {
        clips.add(new Clip(def, start, speed, fadeIn, run, fadeOut, weight, false));
        return this;
    }

    /** Motion worked out from the time itself (breath, speech), applied after the layers. */
    public Performance procedural(BiConsumer<Float, Sink> p) {
        procedural.add(p);
        return this;
    }

    public void apply(float time, Sink sink) {
        for (Clip c : clips) {
            float w = c.weightAt(time);
            if (w > 0.001F) sink.clip(c.def, c.secondsAt(time), w);
        }
        for (Timeline l : layers) l.eval(time, sink, 1F);
        for (var p : procedural) p.accept(time, sink);
    }

    public static float smooth(float k) {
        k = Mth.clamp(k, 0F, 1F);
        return k * k * (3F - 2F * k);
    }
}
