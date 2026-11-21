package com.groid.cinematics.voice;

/**
 * Brings a microphone (48 kHz, 16-bit) to what the recognizer wants (16 kHz) properly: a low-pass filter first (without it, everything above 8 kHz folds back into the voice
 * as hiss and the words smear), then every third sample, and (for Vosk) a slow automatic gain so a quiet microphone is not lost. Whisper gets no running gain: it would start
 * every utterance quiet while it caught up, so the first word, usually "wisp", came out softest; {@link Whisper#prepare} levels each whole utterance instead. One instance per
 * speaker; the state it carries between packets keeps the filter and the gain continuous.
 */
final class Audio {
    /** A windowed-sinc low-pass, cut-off 7.2 kHz at 48 kHz, 127 taps (flat to about 6 kHz, so an "s" keeps its hiss), normalised to unity gain at DC. */
    private static final double[] FIR = new double[127];

    static {
        int n = FIR.length, m = n / 2;
        double fc = 7200.0 / 48000.0, sum = 0;
        for (int i = 0; i < n; i++) {
            double x = i - m, sinc = x == 0 ? 2 * fc : Math.sin(2 * Math.PI * fc * x) / (Math.PI * x);
            double w = 0.42 - 0.5 * Math.cos(2 * Math.PI * i / (n - 1)) + 0.08 * Math.cos(4 * Math.PI * i / (n - 1));           // Blackman
            FIR[i] = sinc * w;
            sum += FIR[i];
        }
        for (int i = 0; i < n; i++) FIR[i] /= sum;
    }

    private final short[] hist = new short[FIR.length - 1];                      // the last samples of the previous packet
    private long total;                                                          // samples seen so far: every third one is kept, across packets
    private double gain = 1.0, level;                                            // smoothed gain, smoothed loudness
    private final boolean agc;

    Audio() {
        this(true);
    }

    /** {@code agc}: the running gain (for Vosk) or not (for Whisper). */
    Audio(boolean agc) {
        this.agc = agc;
    }

    /** 48 kHz in, 16 kHz out. */
    short[] to16k(short[] in) {
        int taps = FIR.length;
        short[] buf = new short[hist.length + in.length];
        System.arraycopy(hist, 0, buf, 0, hist.length);
        System.arraycopy(in, 0, buf, hist.length, in.length);
        short[] out = new short[(in.length + 2) / 3 + 1];
        int n = 0;
        for (int i = (int) ((3 - total % 3) % 3); i < in.length; i += 3) {                            // sample i of this packet is buf[hist.length + i]; its filter window ends there
            double acc = 0;
            int base = hist.length + i - (taps - 1);
            for (int k = 0; k < taps; k++) acc += FIR[k] * buf[base + k];
            out[n++] = agc(acc);
        }
        total += in.length;
        System.arraycopy(buf, buf.length - hist.length, hist, 0, hist.length);
        return java.util.Arrays.copyOf(out, n);
    }

    /** Aims for a steady speech loudness: up to 12x for a quiet microphone, never more than needed to avoid clipping; moves slowly so words are not pumped. */
    private short agc(double x) {
        if (!agc) return (short) Math.max(-32000, Math.min(32000, x));
        level += (Math.abs(x) - level) * 0.0004;
        double want = level < 60 ? 1.0 : Math.min(12.0, Math.max(0.5, 2800.0 / level));
        gain += (want - gain) * 0.0006;
        double y = x * gain;
        if (y > 32000) y = 32000;
        if (y < -32000) y = -32000;
        return (short) y;
    }
}
