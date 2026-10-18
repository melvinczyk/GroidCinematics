package com.groid.cinematics.openhand.paimon.client;

import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * How his scenes ({@link PaimonScripts}) want his body drawn, read by his renderer ({@code wop/client/PaimonRenderer}): a colour over the whole body (soot black
 * and unseen while the ash gathers, coming apart into ash as he dies) and shapes of him in the ash (the same body, posed as he is, drawn about him).
 * One scene at a time, for its subject only.
 */
public final class PaimonLook {
    /** A shape of him in the ash: where (from him), turned how, how big, and its colour. */
    public record Shape(Vec3 offset, float yaw, float scale, float r, float g, float b, float a) {}

    public interface Look {
        /** The body's colour (r, g, b, a), or null for his own. */
        @Nullable float[] body(float partial);

        default List<Shape> shapes(float partial) {
            return List.of();
        }
    }

    private static int subject = -1;
    private static Look look;
    /** While a shape is being drawn: its colour. */
    private static float[] drawing;

    private PaimonLook() {}

    public static void set(int id, Look l) {
        subject = id;
        look = l;
    }

    public static void clear(Look l) {
        if (look == l) {
            look = null;
            subject = -1;
        }
    }

    private static @Nullable Look of(PaimonEntity boss) {
        return look != null && boss.getId() == subject ? look : null;
    }

    /** The colour to draw him in now, or null for his own. */
    public static @Nullable float[] color(PaimonEntity boss, float partial) {
        if (drawing != null) return drawing;
        Look l = of(boss);
        return l == null ? null : l.body(partial);
    }

    /** In one of his scenes he is lit by his own fire, whatever the room's light (the scenes darken the room around him). */
    public static int light(PaimonEntity boss, int light) {
        return of(boss) == null ? light : 0xF000F0;
    }

    public static List<Shape> shapes(PaimonEntity boss, float partial) {
        Look l = of(boss);
        return l == null ? List.of() : l.shapes(partial);
    }

    public static void drawing(@Nullable Shape s) {
        drawing = s == null ? null : new float[]{s.r(), s.g(), s.b(), s.a()};
    }
}
