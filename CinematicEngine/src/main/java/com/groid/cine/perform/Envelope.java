package com.groid.cine.perform;

/**
 * How much of an effect is on at a time: 0 before {@code start}, eased up over {@code in} ticks, 1, eased down over {@code out} ticks to 0
 * at {@code end} (BBS2 puts one on every clip, so a shake, a look or a lag eases in and out instead of switching on). Each fade its own
 * {@link Ease}. Pure.
 *
 * <pre>
 * Shot s = Cam.blend(base, Cam.shake(base, t, at, 1, 8), Envelope.of(at - 2, at + 30, 2, 12).at(t));
 * </pre>
 */
public record Envelope(float start, float end, float in, float out, Ease easeIn, Ease easeOut) {
    public static Envelope of(float start, float end, float in, float out) {
        return new Envelope(start, end, in, out, Ease.INOUT, Ease.INOUT);
    }

    public Envelope eases(Ease in, Ease out) { return new Envelope(start, end, this.in, this.out, in, out); }

    public float at(float t) {
        if (t <= start || t >= end) return 0F;
        float a = in <= 0 ? 1F : easeIn.shape((t - start) / in);
        float b = out <= 0 ? 1F : easeOut.shape((end - t) / out);
        return Math.min(a, b);
    }
}
