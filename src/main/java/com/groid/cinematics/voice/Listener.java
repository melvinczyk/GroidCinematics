package com.groid.cinematics.voice;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

/**
 * One speaker's ears for Whisper: their 16 kHz audio packet by packet, cut into utterances, each handed to Whisper's one thread and the words given to {@link #out}. Plain Java (no
 * Minecraft, no voice chat), so {@link VoiceBench} can drive it exactly as {@link VoiceEars} does. {@link #packet}, {@link #stop} and {@link #sweep} come from one thread.
 */
final class Listener {
    private static final int MAX_SAMPLES = 16000 * 15, PAUSE_MS = 500;            // an utterance is cut at 15 s; a pause this long ends it
    /**
     * After voice chat says they stopped (it does so whenever voice activation drops, half a second into any pause): how long to wait for more before it is done. A longer wait after
     * only a word or two, since "wisp... bring me diamonds" is one thing to say, and "wisp" alone is too short for Whisper to hear at all.
     */
    private static final int STOP_GRACE_MS = 150, SHORT_GRACE_MS = 600, SHORT_SAMPLES = 16000 * 3 / 2;
    /** Silence put back between two bursts of one utterance (at most), so the words either side do not run together. */
    private static final int GAP_SAMPLES = 16000 / 4;

    /** Whisper's own thread, shared by every speaker: utterances wait here (a few at most) while the one before is turned into words. */
    static final ThreadPoolExecutor HEAR = new ThreadPoolExecutor(1, 1, 30, TimeUnit.SECONDS, new ArrayBlockingQueue<>(6), r -> {
        Thread t = new Thread(r, "groid-wisp-whisper");
        t.setDaemon(true);
        return t;
    }, new ThreadPoolExecutor.DiscardPolicy());

    /** The words of each utterance ("" if none worth keeping) and how long each step took: see {@link Timing}. Called on Whisper's thread. */
    BiConsumer<String, Timing> out = (s, t) -> {};
    /** Names it may hear (the players online). */
    Supplier<Collection<String>> names = List::of;

    private float[] buf = new float[16000 * 4];                                  // the utterance so far
    private int n;
    private long lastPacket, lastVoiced;
    private boolean stopped;                                                     // voice chat said they stopped, waiting a moment for more

    /**
     * How long one utterance took, in ms: {@code waited} from the end of the speech to the moment it was handed on, {@code queued} waiting for Whisper's thread, {@code ran} in
     * Whisper, and the seconds of audio.
     */
    record Timing(long waited, long queued, long ran, double seconds) {
        long total() {
            return waited + queued + ran;
        }
    }

    /** A packet of speech (16 kHz, -1..1) that came at {@code now}. */
    synchronized void packet(float[] low, long now) {
        if (n > 0 && now - lastPacket > grace()) flush(now);                     // a fresh burst after a pause the sweep has not caught yet
        if (n > 0 && stopped)                                                    // more of the same utterance after they had stopped: some silence between, as it was said
            for (int i = Math.min(GAP_SAMPLES, (int) ((now - lastPacket - 20) * 16)); i > 0 && n < buf.length; i--) buf[n++] = 0f;
        lastPacket = now;
        stopped = false;
        if (n + low.length > buf.length) buf = java.util.Arrays.copyOf(buf, Math.min(MAX_SAMPLES, Math.max(buf.length * 2, n + low.length)));
        double s = 0;
        for (float x : low) {
            if (n < buf.length) buf[n++] = x;
            s += x * x;
        }
        if (Math.sqrt(s / Math.max(1, low.length)) >= 0.01) lastVoiced = now;   // for the timing only
        if (n >= MAX_SAMPLES) flush(now);
    }

    /** Voice chat says they stopped (an empty packet): the key let go, or voice activation dropped. */
    synchronized void stop(long now) {
        stopped = true;
    }

    /** Every 50 ms: an utterance is over once the speaker has been quiet for a moment. */
    synchronized void sweep(long now) {
        if (n > 0 && now - lastPacket > grace()) flush(now);
    }

    /** How long a quiet spell ends what they are saying: short once voice chat says they stopped, longer if they have only said a word or two. */
    private long grace() {
        return !stopped ? PAUSE_MS : n < SHORT_SAMPLES ? SHORT_GRACE_MS : STOP_GRACE_MS;
    }

    /** What they have said so far is handed to Whisper's thread to be turned into words. */
    private void flush(long now) {
        if (n == 0) return;
        float[] pcm = java.util.Arrays.copyOf(buf, n);
        n = 0;
        stopped = false;
        long waited = Math.max(0, now - (lastVoiced > 0 ? lastVoiced + 20 : lastPacket)), handed = System.currentTimeMillis();
        Collection<String> who = names.get();
        BiConsumer<String, Timing> o = out;
        HEAR.execute(() -> {
            long t0 = System.currentTimeMillis();
            String text = Whisper.transcribe(pcm, pcm.length, who);
            o.accept(text, new Timing(waited, t0 - handed, System.currentTimeMillis() - t0, pcm.length / 16000.0));
        });
    }

    /** Waits until Whisper's thread has nothing left to do (for {@link VoiceBench}). */
    static void drain() {
        while (HEAR.getActiveCount() > 0 || !HEAR.getQueue().isEmpty()) java.util.concurrent.locks.LockSupport.parkNanos(5_000_000L);
    }
}
