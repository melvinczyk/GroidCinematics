package com.groid.cinematics.voice;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

/**
 * One speaker's ears for Whisper: their 16 kHz audio packet by packet, cut into utterances, each turned into words on Whisper's one thread and given to {@link #out}. Plain Java (no
 * Minecraft, no voice chat), so {@link VoiceBench} can drive it exactly as {@link VoiceEars} does. {@link #packet}, {@link #stop} and {@link #sweep} come from one thread.
 * <p>
 * Two things make it quick. It hears for itself when the speech stops (the loudness of each 20 ms, against the room's own noise) rather than waiting for voice chat, which only says
 * so half a second into a pause. And it starts Whisper at the first moment of quiet, while they may yet go on: if they do not, the words are ready, or nearly, when the pause is long
 * enough to call the utterance over. If they do go on, that guess is thrown away (it ran only because Whisper had nothing else to do).
 */
final class Listener {
    private static final int FRAME = 320, MAX_SAMPLES = 16000 * 15;              // 20 ms; an utterance is cut at 15 s
    /** Quiet after the last voiced sound that ends an utterance; longer after only a word or two ("wisp... bring me diamonds" is one thing to say). */
    private static final int END_MS = 350, SHORT_END_MS = 700, SHORT_SAMPLES = 16000 * 6 / 5;
    /** After voice chat says they stopped (the key let go, or voice activation dropped): at most this much more, unless they have only said a word or two. */
    private static final int STOP_GRACE_MS = 150;
    /** No packets for this long and nothing in it that sounded like a voice: whatever came is done (Whisper decides it is noise). */
    private static final int IDLE_MS = 500;
    /** Quiet this long, after at least this much speech, starts Whisper early on what has been said so far. */
    private static final int GUESS_MS = 180, GUESS_SAMPLES = 16000 * 4 / 5;
    /** Silence put back between two bursts of one utterance (at most), so the words either side do not run together. */
    private static final int GAP_SAMPLES = 16000 / 4;
    /** A frame is voiced when it is this many times the room's noise, at least this loud (-50 dB), and within 22 dB of the loudest frame of the utterance so far. */
    private static final double OVER_FLOOR = 3.0, MIN_RMS = 0.003, UNDER_PEAK = 0.08;

    /** Whisper's own thread, shared by every speaker: utterances wait here (a few at most) while the one before is turned into words. */
    static final ThreadPoolExecutor HEAR = new ThreadPoolExecutor(1, 1, 30, TimeUnit.SECONDS, new ArrayBlockingQueue<>(6), r -> {
        Thread t = new Thread(r, "groid-wisp-whisper");
        t.setDaemon(true);
        return t;
    }, new ThreadPoolExecutor.DiscardPolicy());

    /** The words of each utterance ("" if none worth keeping) and how long each step took: see {@link Timing}. Called on Whisper's thread, or the caller's for an early guess. */
    BiConsumer<String, Timing> out = (s, t) -> {};
    /** Names it may hear (the players online). */
    Supplier<Collection<String>> names = List::of;

    private float[] buf = new float[16000 * 4];                                  // the utterance so far
    private int n, run, voicedTo;                                                // samples; voiced frames in a row; the end of the last voiced frame
    private long lastPacket, lastVoiced, stoppedAt;
    private boolean stopped, speaking;                                           // voice chat said they stopped; something in it sounded like a voice
    private double floor = 0.002, peak;                                          // the room's noise, learnt mostly from the quiet frames; the loudest frame so far
    private final float[] frame = new float[FRAME];
    private int inFrame;
    private Guess guess;                                                         // Whisper started early, on the first voicedTo samples

    /** An early run of Whisper: on how much of the utterance, and (once done) the words. Guarded by the Listener. */
    private static final class Guess {
        final int upTo;
        String text;
        float[] pcm;
        boolean done, wanted;                                                    // wanted: the utterance ended here, so the words go out the moment they are ready
        long waited, calledAt;                                                   // when wanted: from the end of speech to then, and when

        Guess(int upTo) {
            this.upTo = upTo;
        }
    }

    /**
     * How long one utterance took, in ms: {@code waited} from the end of the speech to the moment it was called over, {@code queued} waiting for Whisper's thread, {@code ran} in
     * Whisper (after it was called over: an early start shows only what was left), the seconds of audio, and whether it was started early.
     */
    record Timing(long waited, long queued, long ran, double seconds, boolean early) {
        long total() {
            return waited + queued + ran;
        }
    }

    /** A packet of speech (16 kHz, -1..1) that came at {@code now}. */
    synchronized void packet(float[] low, long now) {
        if (n > 0 && over(now)) flush(now);                                      // a fresh burst after a pause the sweep has not caught yet
        if (n > 0 && stopped)                                                    // more of the same utterance after they had stopped: some silence between, as it was said
            for (int i = Math.min(GAP_SAMPLES, (int) ((now - lastPacket - 20) * 16)); i > 0 && n < buf.length; i--) buf[n++] = 0f;
        lastPacket = now;
        stopped = false;
        if (n + low.length > buf.length) buf = java.util.Arrays.copyOf(buf, Math.min(MAX_SAMPLES, Math.max(buf.length * 2, n + low.length)));
        for (float x : low) {
            if (n < buf.length) buf[n++] = x;
            frame[inFrame++] = x;
            if (inFrame == FRAME) {
                inFrame = 0;
                heard(now);
            }
        }
        if (!speaking && n > 16000 * 2) {                                        // push-to-talk held in silence: keep only the last half second
            int keep = 8000;
            System.arraycopy(buf, n - keep, buf, 0, keep);
            n = keep;
        }
        if (n >= MAX_SAMPLES) flush(now);
        else guess(now);
    }

    /** One 20 ms frame: voiced or not, and the room's noise learnt from the quiet ones. */
    private void heard(long now) {
        double s = 0;
        for (float x : frame) s += x * x;
        double rms = Math.sqrt(s / FRAME);
        boolean voiced = rms >= Math.max(Math.max(MIN_RMS, floor * OVER_FLOOR), peak * UNDER_PEAK);
        peak = Math.max(peak, rms);
        floor += (rms - floor) * (voiced ? 0.002 : 0.05);                        // slowly even while voiced, so a noisy microphone is learnt and not taken for endless speech
        if (!voiced) {
            run = 0;
            return;
        }
        if (++run >= 3) speaking = true;                                         // 60 ms of it: not a click
        if (speaking) {
            lastVoiced = now;
            voicedTo = n;
        }
    }

    /** Voice chat says they stopped (an empty packet): the key let go, or voice activation dropped. */
    synchronized void stop(long now) {
        stopped = true;
        stoppedAt = now;
        inFrame = 0;
    }

    /** Every 50 ms: an utterance is over once the speaker has been quiet for a moment, and a quiet moment starts Whisper early. */
    synchronized void sweep(long now) {
        if (n > 0 && over(now)) flush(now);
        else guess(now);
    }

    /** Has what they are saying ended? */
    private boolean over(long now) {
        if (!speaking) return now - lastPacket > IDLE_MS;
        boolean brief = voicedTo < SHORT_SAMPLES;
        long end = lastVoiced + (brief ? SHORT_END_MS : END_MS);
        if (stopped && !brief) end = Math.min(end, stoppedAt + STOP_GRACE_MS);
        return now >= end;
    }

    /** At the first quiet moment after enough speech, with Whisper idle: start it on what has been said, in case that is all. */
    private void guess(long now) {
        if (!speaking || voicedTo < GUESS_SAMPLES || now - lastVoiced < GUESS_MS || (guess != null && guess.upTo == voicedTo)) return;
        if (HEAR.getActiveCount() > 0 || !HEAR.getQueue().isEmpty()) return;     // never ahead of anyone's real utterance
        Guess g = new Guess(voicedTo);
        guess = g;
        float[] pcm = java.util.Arrays.copyOf(buf, Math.min(n, voicedTo + 16000 / 10));
        Collection<String> who = names.get();
        BiConsumer<String, Timing> o = out;
        HEAR.execute(() -> {
            long t0 = System.currentTimeMillis();
            String text = Whisper.transcribe(pcm, pcm.length, who, false);
            boolean send;
            synchronized (this) {
                g.text = text;
                g.pcm = pcm;
                g.done = true;
                send = g.wanted;
            }
            if (send) {
                if (Whisper.unclear(text)) text = Whisper.transcribe(pcm, pcm.length, who);   // it was all they said after all, and it makes no sense: the closer reading
                o.accept(text, new Timing(g.waited, 0, Math.max(0, System.currentTimeMillis() - g.calledAt), pcm.length / 16000.0, true));
            }
        });
    }

    /** What they have said is over: the early guess if nothing was said after it, else the whole of it to Whisper's thread. */
    private void flush(long now) {
        if (n == 0) return;
        Guess g = guess;
        guess = null;
        long waited = speaking ? Math.max(0, now - lastVoiced - 20) : 0, handed = System.currentTimeMillis();
        boolean fresh = speaking && g != null && g.upTo == voicedTo;
        double seconds = n / 16000.0;
        float[] pcm = fresh ? null : java.util.Arrays.copyOf(buf, n);
        n = 0;
        voicedTo = 0;
        run = 0;
        inFrame = 0;
        stopped = false;
        speaking = false;
        peak = 0;
        BiConsumer<String, Timing> o = out;
        if (fresh) {
            if (g.done && Whisper.unclear(g.text)) {                             // it makes no sense: read it again, closer
                Collection<String> who = names.get();
                HEAR.execute(() -> {
                    long t0 = System.currentTimeMillis();
                    o.accept(Whisper.transcribe(g.pcm, g.pcm.length, who), new Timing(waited, t0 - handed, System.currentTimeMillis() - t0, seconds, true));
                });
            } else if (g.done) o.accept(g.text, new Timing(waited, 0, 0, seconds, true));
            else {
                g.wanted = true;                                                 // the guess is still running: it sends the words when it is done
                g.waited = waited;
                g.calledAt = handed;
            }
            return;
        }
        Collection<String> who = names.get();
        HEAR.execute(() -> {
            long t0 = System.currentTimeMillis();
            String text = Whisper.transcribe(pcm, pcm.length, who);
            o.accept(text, new Timing(waited, t0 - handed, System.currentTimeMillis() - t0, pcm.length / 16000.0, false));
        });
    }

    /** Waits until Whisper's thread has nothing left to do (for {@link VoiceBench}). */
    static void drain() {
        while (HEAR.getActiveCount() > 0 || !HEAR.getQueue().isEmpty()) java.util.concurrent.locks.LockSupport.parkNanos(5_000_000L);
    }
}
