package com.groid.cinematics.voice;

import java.io.File;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;

/**
 * Speech to text with Whisper (whisper.cpp through the {@code whisper-jni} bindings). Far more accurate than Vosk, but it takes a whole utterance at once, and runs on the CPU.
 * Neither the bindings nor the model are in this mod: {@code /wisp voice setup whisper} puts {@code whisper-jni.jar} (4.6 MB, Maven Central, carries the native libraries for
 * Windows, macOS and Linux) and {@code model.bin} into {@code config/groidcinematics_whisper/}. The jar is loaded here, by reflection, into a class loader of its own, so nothing
 * in the mod's jar depends on it. Used from one thread only.
 */
public final class Whisper {
    private static final String PKG = "io.github.givimad.whisperjni.";
    /** What Whisper tends to "hear" in silence and noise; an utterance that is only this is dropped. */
    private static final Set<String> PHANTOMS = Set.of("you", "thanks for watching", "thank you for watching", "bye", "bye bye", "hmm", "uh", "um", "huh", "the end", "mm", "mhm",
            "subtitles by the amara.org community");

    private static Object jni, ctx, params;
    private static Method full, segments, segmentText;
    private static String prompt = "";

    private Whisper() {}

    public static boolean present(File dir) {
        return new File(dir, "whisper-jni.jar").isFile() && new File(dir, "model.bin").isFile();
    }

    /** Loads the bindings and the model from {@code dir}; false (and why, in {@code why[0]}) if either is missing or will not load. */
    public static synchronized boolean load(File dir, String promptWords, String[] why) {
        if (ctx != null) return true;
        File jar = new File(dir, "whisper-jni.jar"), model = new File(dir, "model.bin");
        if (!jar.isFile() || !model.isFile()) {
            why[0] = "no whisper-jni.jar / model.bin in " + dir;
            return false;
        }
        try {
            URLClassLoader cl = new URLClassLoader(new URL[]{jar.toURI().toURL()}, ClassLoader.getPlatformClassLoader());
            Class<?> j = cl.loadClass(PKG + "WhisperJNI"), c = cl.loadClass(PKG + "WhisperContext"), p = cl.loadClass(PKG + "WhisperFullParams"), s = cl.loadClass(PKG + "WhisperSamplingStrategy");
            j.getMethod("loadLibrary").invoke(null);
            jni = j.getConstructor().newInstance();
            ctx = j.getMethod("init", Path.class).invoke(jni, model.toPath());
            if (ctx == null) {
                why[0] = "the model at " + model + " would not load";
                return false;
            }
            params = p.getConstructor(s).newInstance(Enum.valueOf((Class<Enum>) s.asSubclass(Enum.class), "GREEDY"));
            set(p, "nThreads", Math.max(1, Math.min(4, Runtime.getRuntime().availableProcessors() - 1)));
            set(p, "language", "en");
            set(p, "noContext", true);
            set(p, "singleSegment", false);
            set(p, "noTimestamps", true);
            set(p, "suppressBlank", true);
            set(p, "suppressNonSpeechTokens", true);
            set(p, "printProgress", false);
            set(p, "printRealtime", false);
            set(p, "printTimestamps", false);
            set(p, "printSpecial", false);
            set(p, "temperature", 0f);
            set(p, "temperatureInc", 0f);                                                  // no fallback re-runs at higher temperature: they are slow, and make things up
            set(p, "noSpeechThold", 0.6f);
            prompt = promptWords == null ? "" : promptWords;
            if (!prompt.isEmpty()) set(p, "initialPrompt", prompt);
            full = j.getMethod("full", c, p, float[].class, int.class);
            segments = j.getMethod("fullNSegments", c);
            segmentText = j.getMethod("fullGetSegmentText", c, int.class);
            return true;
        } catch (Throwable t) {
            Throwable r = t instanceof java.lang.reflect.InvocationTargetException && t.getCause() != null ? t.getCause() : t;
            why[0] = r.toString();
            ctx = null;
            return false;
        }
    }

    private static void set(Class<?> p, String field, Object v) throws ReflectiveOperationException {
        var f = p.getField(field);
        if (v instanceof Integer i) f.setInt(params, i);
        else if (v instanceof Boolean b) f.setBoolean(params, b);
        else if (v instanceof Float x) f.setFloat(params, x);
        else f.set(params, v);
    }

    /** Is this speech? Quiet noise and clicks are not worth a transcription (and are what Whisper invents words for). */
    static boolean loudEnough(float[] pcm, int n) {
        if (n < 16000 * 0.35) return false;
        double sum = 0;
        for (int i = 0; i < n; i++) sum += pcm[i] * pcm[i];
        return Math.sqrt(sum / n) > 0.008;
    }

    /** The words in {@code pcm} (16 kHz mono, -1..1), or "" if there are none worth keeping. */
    public static synchronized String transcribe(float[] pcm, int n) {
        if (ctx == null || !loudEnough(pcm, n)) return "";
        try {
            int rc = (Integer) full.invoke(jni, ctx, params, pcm, n);
            if (rc != 0) return "";
            int k = (Integer) segments.invoke(jni, ctx);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < k; i++) sb.append(' ').append((String) segmentText.invoke(jni, ctx, i));
            return clean(sb.toString());
        } catch (Throwable t) {
            return "";
        }
    }

    /** Whisper's text as the Wisp wants it: no bracketed sounds ("[BLANK_AUDIO]", "(music)"), no stray punctuation or case, nothing that is only a phantom. */
    static String clean(String raw) {
        String t = raw.replaceAll("\\[[^\\]]*\\]|\\([^)]*\\)|\\*[^*]*\\*|♪[^♪]*♪?", " ").replaceAll("\\s+", " ").trim();
        String key = t.toLowerCase(Locale.ROOT).replaceAll("[^a-z' ]", "").trim();
        if (key.isEmpty() || PHANTOMS.contains(key)) return "";
        return t;
    }
}
