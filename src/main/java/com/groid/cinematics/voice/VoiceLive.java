package com.groid.cinematics.voice;

import com.groid.cinematics.lore.helvar.wisp.WispHearing;
import com.groid.cinematics.lore.helvar.wisp.WispTalk;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.TargetDataLine;
import java.io.File;
import java.util.List;

/**
 * A stand-alone way to hear what the Wisp's ears hear, with no Minecraft and no voice chat: it listens on this computer's microphone, cuts speech into utterances the way the
 * server does (a pause ends one), runs them through the same Whisper set-up as the mod ({@link Whisper}: same prompt, same trimming and levelling), and prints for each the raw
 * words, what the Wisp's repair makes of them, and what the Wisp would take it to mean. Developer tool, not part of the mod's play.
 * <pre>java -cp ... com.groid.cinematics.voice.VoiceLive [--setup turbo|medium|small|base] [dir]</pre>
 * {@code dir} is where {@code whisper-jni.jar} and {@code model.bin} are (default {@code ~/.groid_whisper}); {@code --setup} downloads them there first.
 */
public final class VoiceLive {
    private VoiceLive() {}

    public static void main(String[] args) throws Exception {
        String setup = null;
        File dir = new File(System.getProperty("user.home"), ".groid_whisper");
        for (int i = 0; i < args.length; i++) {
            if (args[i].equals("--setup") && i + 1 < args.length) setup = args[++i];
            else dir = new File(args[i]);
        }
        if (setup != null) {
            final boolean[] ok = {false};
            Object lock = new Object();
            VoiceSetup.runWhisper(dir, setup, s -> System.out.println("  " + s), b -> {
                ok[0] = b;
                synchronized (lock) { lock.notifyAll(); }
            });
            synchronized (lock) { while (VoiceSetup.running()) lock.wait(1000); }
            if (!ok[0]) { System.out.println("Setup did not finish."); return; }
        }
        String[] why = {""};
        if (!Whisper.load(dir, null, why)) {
            System.out.println("Whisper is not set up in " + dir + " (" + why[0] + "). Run again with: --setup turbo");
            return;
        }
        System.out.println("Whisper (" + Whisper.modelNameOf(dir) + ") loaded from " + dir + ". Speak; a pause ends a sentence. Ctrl+C to stop.\n");
        AudioFormat fmt = new AudioFormat(16000f, 16, 1, true, false);
        TargetDataLine line = (TargetDataLine) AudioSystem.getLine(new DataLine.Info(TargetDataLine.class, fmt));
        line.open(fmt);
        line.start();
        byte[] buf = new byte[640];                                                     // 20 ms
        float[] utt = new float[16000 * 15];
        int n = 0, quiet = 0;
        boolean speaking = false;
        double floor = 0.01, peak = 0;
        long started = System.currentTimeMillis();
        boolean warned = false;
        int frame = 0;
        System.out.println("Microphone: " + (line.getLineInfo()) + "\n");
        while (true) {
            int r = line.read(buf, 0, buf.length);
            if (r <= 0) continue;
            double s = 0;
            float[] f = new float[r / 2];
            for (int i = 0; i < f.length; i++) {
                f[i] = (short) ((buf[2 * i + 1] << 8) | (buf[2 * i] & 0xff)) / 32768f;
                s += f[i] * f[i];
            }
            double rms = Math.sqrt(s / Math.max(1, f.length));
            peak = Math.max(peak, rms);
            if (!warned && System.currentTimeMillis() - started > 6000) {
                warned = true;
                if (peak < 0.002) System.out.println("\nThe microphone is giving only silence (loudest sound so far: " + String.format("%.5f", peak) + "). On a Mac: System Settings > Privacy & Security > Microphone > allow Terminal (or your IDE), then run this again. Also check the input device in Sound settings.\n");
                else System.out.println("\nMicrophone is live (loudest so far: " + String.format("%.4f", peak) + "). Speak a sentence and pause.\n");
            }
            if (!speaking) floor = floor * 0.95 + rms * 0.05;                          // learns the room's noise
            boolean loud = rms > Math.max(0.012, floor * 3);
            if (++frame % 4 == 0) System.out.print("\r  level " + "#".repeat((int) Math.min(40, rms * 400)) + " ".repeat(40 - (int) Math.min(40, rms * 400)) + (speaking ? " speaking " : "          "));
            if (loud) { speaking = true; quiet = 0; }
            else if (speaking) quiet++;
            if (speaking) {
                for (float x : f) if (n < utt.length) utt[n++] = x;
                if (quiet >= 35 || n >= utt.length) {                                    // 700 ms of quiet, or 15 s
                    float[] pcm = java.util.Arrays.copyOf(utt, n);
                    n = 0;
                    speaking = false;
                    quiet = 0;
                    System.out.print("\r" + " ".repeat(70) + "\r");
                    String gate = Whisper.notSpeech(pcm, pcm.length);
                    if (gate != null) {
                        System.out.printf("[%.1f s of audio] ignored: not speech (%s)%n%n", pcm.length / 16000.0, gate);
                        continue;
                    }
                    long t0 = System.nanoTime();
                    String raw = Whisper.transcribe(pcm, pcm.length, List.of("Carter", "Nick"));
                    double took = (System.nanoTime() - t0) / 1e9;
                    if (raw.isBlank()) {
                        System.out.printf("[%.1f s of audio, %.1f s to read] nothing it could read%n", pcm.length / 16000.0, took);
                        continue;
                    }
                    String fixed = WispHearing.pick(List.of(raw));
                    System.out.printf("[%.1f s of audio, %.1f s to read]%n  heard : %s%n  fixed : %s%n  wisp  : %s%s%n%n", pcm.length / 16000.0, took, raw, fixed,
                            WispHearing.describe(fixed), WispTalk.addressed(WispTalk.voiceFix(fixed)) ? "" : "  (not addressed: it would ignore this without 'wisp')");
                }
            }
        }
    }
}
