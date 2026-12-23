package com.groid.cine.client;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import net.minecraftforge.client.event.ViewportEvent;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * The screen-wide effects a script cues: camera shakes (Cataclysm style: a source, a radius, fading over their time), a
 * flash of colour, a fade to black, a blur, and a tint (the whole frame washed in a colour, e.g. the soul fire's blue).
 */
public final class CineFx {
    private record Shake(Vec3 at, float radius, float magnitude, int ticks, int[] left) {}

    private static final List<Shake> SHAKES = new ArrayList<>();
    private static float flash, flashO;
    private static int flashColor = 0xFFF2D0;
    private static float flashDecay = 0.08F;
    private static float fade, fadeO, fadeTarget, fadeSpeed = 0.1F;
    private static float tint, tintO, tintTarget;
    private static int tintColor;
    private static float blurWant, blurNow;
    private static float vignette, vignetteO, vignetteTarget;

    @Nullable private static net.minecraft.client.renderer.culling.Frustum view;

    static void view(@Nullable net.minecraft.client.renderer.culling.Frustum f) {
        view = f;
    }

    /**
     * May anything within {@code radius} of {@code middle} be on the screen this frame? For {@link CineScript#render}: a crowd, a set piece or a cloud of
     * effects behind the camera need not be drawn. Give it room: a wing, a cape and a jump all count. (An actor whose clips start when it is first
     * drawn, as GeckoLib's do, should go on being drawn through the scene, or be asked with a radius that takes in the ticks before it is seen.)
     */
    public static boolean seen(Vec3 middle, double radius) {
        return view == null || view.isVisible(new net.minecraft.world.phys.AABB(middle.x - radius, middle.y - radius, middle.z - radius, middle.x + radius, middle.y + radius, middle.z + radius));
    }

    private CineFx() {}

    public static void shake(Vec3 at, float radius, float magnitude, int ticks) {
        SHAKES.add(new Shake(at, radius, magnitude, ticks, new int[]{ticks}));
    }

    /** A flash of {@code rgb} at full strength, fading by {@code decay} a tick. */
    public static void flash(int rgb, float strength, float decay) {
        flashColor = rgb;
        flash = Math.max(flash, strength);
        flashDecay = decay;
    }

    /** Fade towards black (1) or back (0), {@code speed} a tick. */
    public static void fade(float target, float speed) {
        fadeTarget = target;
        fadeSpeed = speed;
    }

    /** Wash the frame in {@code rgb} at {@code strength} (0 = off), eased. */
    public static void tint(int rgb, float strength) {
        tintColor = rgb;
        tintTarget = strength;
    }

    /** The dark edge of the frame, 0..1, eased. */
    public static void vignette(float strength) {
        vignetteTarget = strength;
    }

    /** Blur radius wanted this tick (call every tick it is wanted). */
    public static void blur(float radius) {
        blurWant = Math.max(blurWant, radius);
    }

    static void tick() {
        for (Iterator<Shake> it = SHAKES.iterator(); it.hasNext(); ) {
            Shake s = it.next();
            if (--s.left[0] <= 0) it.remove();
        }
        flashO = flash;
        flash = Math.max(0, flash - flashDecay);
        fadeO = fade;
        fade = fade < fadeTarget ? Math.min(fadeTarget, fade + fadeSpeed) : Math.max(fadeTarget, fade - fadeSpeed);
        tintO = tint;
        tint += (tintTarget - tint) * 0.15F;
        if (Math.abs(tint - tintTarget) < 0.003F) tint = tintTarget;
        vignetteO = vignette;
        vignette += (vignetteTarget - vignette) * 0.1F;
        if (!ClientScenes.running()) {
            tintTarget = 0;
            vignetteTarget = 0;
            fadeTarget = 0;
            blurWant = 0;
        }
        blurNow += (blurWant - blurNow) * (blurWant > blurNow ? 0.5F : 0.25F);
        if (blurNow < 0.2F && blurWant == 0) blurNow = 0;
        BlurFx.set(blurNow);
        blurWant = 0;
    }

    public static float flash(float partial) {
        return Mth.lerp(partial, flashO, flash);
    }

    public static int flashColor() {
        return flashColor;
    }

    public static float fade(float partial) {
        return Mth.lerp(partial, fadeO, fade);
    }

    public static float tint(float partial) {
        return Mth.lerp(partial, tintO, tint);
    }

    public static int tintColor() {
        return tintColor;
    }

    public static float vignetteNow(float partial) {
        return Mth.lerp(partial, vignetteO, vignette);
    }

    /** Current shake strength at the camera, 0 when nothing is shaking. */
    private static float strength(Vec3 camera, float partial) {
        float total = 0;
        for (Shake s : SHAKES) {
            double d = camera.distanceTo(s.at);
            float falloff = (float) Math.max(0, 1 - d / (s.radius * 2));
            float time = Math.max(0, (s.left[0] - partial) / s.ticks);
            total += s.magnitude * falloff * time;
        }
        return Math.min(total, 1.5F);
    }

    static void applyShake(ViewportEvent.ComputeCameraAngles event) {
        if (SHAKES.isEmpty()) return;
        float k = strength(event.getCamera().getPosition(), (float) event.getPartialTick());
        if (k <= 0) return;
        Minecraft mc = Minecraft.getInstance();
        float t = (mc.level == null ? 0 : mc.level.getGameTime()) + (float) event.getPartialTick();
        event.setYaw(event.getYaw() + (float) (Math.sin(t * 2.7) + Math.sin(t * 5.3) * 0.5) * k * 4F);
        event.setPitch(event.getPitch() + (float) (Math.cos(t * 3.1) + Math.sin(t * 6.1) * 0.5) * k * 4F);
        event.setRoll(event.getRoll() + (float) Math.sin(t * 4.2) * k * 3F);
    }
}
