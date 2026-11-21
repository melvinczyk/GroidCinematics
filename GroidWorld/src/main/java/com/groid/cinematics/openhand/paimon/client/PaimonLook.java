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

        /** Whether he is drawn in his second shape (the gem dust incarnate) before the fight has him in it (his Apotheosis). */
        default boolean gem(float partial) {
            return false;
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

    /** Whether to draw him in his second shape: in it (the fight's), or a scene shows him taking it. */
    public static boolean gem(PaimonEntity boss, float partial) {
        if (boss.gemForm()) return true;
        Look l = of(boss);
        return l != null && l.gem(partial);
    }

    /** Whether Paimon's second shape is in sight (within 128): his movement and arena effects are then drawn in gem dust. Once per frame. */
    public static boolean gemNear() {
        var mc = net.minecraft.client.Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return false;
        for (PaimonEntity p : com.groid.cinematics.core.client.ClientEntities.of(PaimonEntity.class))
            if (p.gemForm() && p.distanceToSqr(mc.player) < 128 * 128) return true;
        return false;
    }

    private static final int[] RAMP = {0x1B1978, 0x5856AF, 0x8982C2, 0xD4A6A4, 0xFFE4EC};

    /** A colour laid on gem dust's ramp (indigo, periwinkle, blush, pale pink) by its lightness: his second shape's colours for any of his effects. */
    public static int gemRgb(int rgb) {
        float l = (0.3F * (rgb >> 16 & 255) + 0.59F * (rgb >> 8 & 255) + 0.11F * (rgb & 255)) / 255F;
        float k = Math.min(0.999F, Math.max(0F, l * 1.15F)) * (RAMP.length - 1);
        int i = (int) k;
        float f = k - i;
        int a = RAMP[i], b = RAMP[i + 1], out = 0;
        for (int s = 16; s >= 0; s -= 8) out |= Math.round((a >> s & 255) + ((b >> s & 255) - (a >> s & 255)) * f) << s;
        return out;
    }

    /** Whether a shape (or a scene's colour) is being drawn now, not his own body. */
    public static boolean drawingShape() {
        return drawing != null;
    }

    public static void drawing(@Nullable Shape s) {
        drawing = s == null ? null : new float[]{s.r(), s.g(), s.b(), s.a()};
    }
}
