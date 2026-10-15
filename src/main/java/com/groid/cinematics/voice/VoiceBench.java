package com.groid.cinematics.voice;

import com.groid.cinematics.lore.helvar.wisp.WispHearing;
import com.groid.cinematics.lore.helvar.wisp.WispTalk;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.locks.LockSupport;

/**
 * How quickly, and how well, the Wisp hears voice chat, with no Minecraft and no voice chat: each clip ({@code NN_name.wav}, 16 kHz mono, with the words said in
 * {@code NN_name.wav.txt}) is played into the server's pipeline as 20 ms packets in real time, the way Simple Voice Chat delivers them, and it reports for each the time from the end
 * of the speech to the words, and whether the Wisp would take them as it takes the right words. Developer tool, not part of the mod's play.
 * <pre>java -cp ... com.groid.cinematics.voice.VoiceBench &lt;clips dir&gt; [whisper dir] [--ptt] [--threads N]</pre>
 * Voice activation (the default) keeps sending for half a second of quiet after the speech, then says it stopped; {@code --ptt} lets go of the key 300 ms after it.
 * {@code --threads} sets Whisper's threads (to stand in for a weaker server CPU).
 */
public final class VoiceBench {
    private static final int PACKET = 320;                                     // 20 ms at 16 kHz

    private VoiceBench() {}

    public static void main(String[] args) throws Exception {
        File clips = null, dir = new File(System.getProperty("user.home"), ".groid_whisper");
        boolean ptt = false;
        for (int i = 0; i < args.length; i++) {
            if (args[i].equals("--ptt")) ptt = true;
            else if (args[i].equals("--threads")) System.setProperty("groid.whisper.threads", args[++i]);
            else if (clips == null) clips = new File(args[i]);
            else dir = new File(args[i]);
        }
        String[] why = {""};
        if (clips == null || !Whisper.load(dir, null, why)) {
            System.out.println(clips == null ? "Usage: VoiceBench <clips dir> [whisper dir] [--ptt] [--threads N]" : "Whisper would not load: " + why[0]);
            return;
        }
        Whisper.sense = WispHearing::sense;
        Thread.sleep(4000);                                                    // the warm-up pass
        File[] wavs = clips.listFiles((d, n) -> n.endsWith(".wav"));
        Arrays.sort(wavs);
        List<long[]> rows = new ArrayList<>();
        int right = 0, exact = 0, total = 0;
        java.util.Random noise = new java.util.Random(3);
        for (File wav : wavs) {
            String want = Files.readString(new File(wav.getPath() + ".txt").toPath()).replace("﻿", "").trim();
            float[] pcm = read(wav, noise);
            int end = speechEnd(pcm);
            Listener ears = new Listener();
            final String[] got = {null};
            final long[] at = {0};
            final Listener.Timing[] timing = {null};
            ears.out = (text, t) -> { if (got[0] == null) { timing[0] = t; at[0] = System.nanoTime(); got[0] = text; } };
            long t0 = System.nanoTime(), speechEndAt = 0;
            int hang = (ptt ? 300 : 500) / 20, packets = (end + PACKET - 1) / PACKET + hang;
            long next = t0;
            for (int k = 0; k < packets; k++) {
                LockSupport.parkNanos(next - System.nanoTime());
                long now = System.currentTimeMillis();
                float[] f = new float[PACKET];
                for (int i = 0; i < PACKET; i++) { int j = k * PACKET + i; f[i] = j < end ? pcm[j] : (float) (noise.nextGaussian() * 0.001); }
                ears.packet(f, now);
                if ((k + 1) * PACKET >= end && speechEndAt == 0) speechEndAt = System.nanoTime();
                ears.sweep(System.currentTimeMillis());
                next += 20_000_000L;
            }
            LockSupport.parkNanos(next - System.nanoTime());
            ears.stop(System.currentTimeMillis());
            long deadline = System.nanoTime() + 8_000_000_000L;
            while (got[0] == null && System.nanoTime() < deadline) {
                LockSupport.parkNanos(10_000_000L);
                ears.sweep(System.currentTimeMillis());
            }
            Listener.drain();
            String heard = got[0] == null ? "" : got[0];
            long lat = got[0] == null ? -1 : (at[0] - speechEndAt) / 1_000_000;
            String wi = intent(want), hi = intent(heard);
            boolean ok = wi.equals(hi), same = norm(want).equals(norm(heard));
            total++;
            if (ok) right++;
            if (same) exact++;
            Listener.Timing t = timing[0] == null ? new Listener.Timing(0, 0, 0, 0, false) : timing[0];
            rows.add(new long[]{lat, t.ran(), t.early() ? 1 : 0});
            System.out.printf(Locale.ROOT, "%-24s %5d ms (waited %4d, queued %4d, whisper %4d ms%s) %s %s%n    want: %s%n    got : %s%n", wav.getName(), lat, t.waited(), t.queued(), t.ran(),
                    t.early() ? ", read while talking" : "",
                    ok ? "ok  " : "MISS", same ? "" : "(words differ)", want, heard);
            Thread.sleep(600);
        }
        long[] lat = rows.stream().mapToLong(r -> r[0]).filter(x -> x >= 0).sorted().toArray();
        double wh = rows.stream().mapToLong(r -> r[1]).average().orElse(0);
        long early = rows.stream().filter(r -> r[2] == 1).count();
        System.out.printf(Locale.ROOT, "%n%s, %s: latency from end of speech median %d ms, mean %.0f ms, p90 %d ms; whisper after the end mean %.0f ms; read while talking %d/%d; understood %d/%d, words exact %d/%d%n",
                Whisper.modelNameOf(dir), ptt ? "push to talk" : "voice activation", lat[lat.length / 2], Arrays.stream(lat).average().orElse(0), lat[(int) (lat.length * 0.9)], wh, early, total, right, total, exact, total);
        System.exit(0);
    }

    /** What the Wisp would take the words for: the intent, as it reads voice. */
    private static String intent(String s) {
        if (s.isBlank()) return "NOTHING";
        String fixed = WispTalk.voiceFix(WispHearing.pick(List.of(s)));
        return WispTalk.parse(fixed).intent().name();
    }

    private static String norm(String s) {
        return s.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9' ]", " ").replaceAll("\\s+", " ").trim();
    }

    /** 16 kHz mono floats, with a faint hiss (a quiet room) added so the silence is not digital zero. */
    private static float[] read(File wav, java.util.Random noise) throws Exception {
        try (AudioInputStream in = AudioSystem.getAudioInputStream(wav)) {
            AudioFormat f = in.getFormat();
            if (f.getSampleRate() != 16000f || f.getChannels() != 1 || f.getSampleSizeInBits() != 16) throw new IllegalArgumentException(wav + ": want 16 kHz mono 16-bit");
            byte[] b = in.readAllBytes();
            float[] out = new float[b.length / 2];
            for (int i = 0; i < out.length; i++) out[i] = (short) ((b[2 * i + 1] << 8) | (b[2 * i] & 0xff)) / 32768f * 0.5f + (float) (noise.nextGaussian() * 0.001);
            return out;
        }
    }

    /** The sample just after the last sound in the clip (well above the hiss). */
    private static int speechEnd(float[] pcm) {
        int last = 0;
        double peak = 0;
        for (int f = 0; f + PACKET <= pcm.length; f += PACKET) peak = Math.max(peak, rms(pcm, f));
        for (int f = 0; f + PACKET <= pcm.length; f += PACKET) if (rms(pcm, f) > peak * 0.05) last = f + PACKET;
        return Math.min(pcm.length, last);
    }

    private static double rms(float[] x, int from) {
        double s = 0;
        for (int i = from; i < from + PACKET; i++) s += x[i] * x[i];
        return Math.sqrt(s / PACKET);
    }
}
