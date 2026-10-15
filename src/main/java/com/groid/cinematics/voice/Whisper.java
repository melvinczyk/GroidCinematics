package com.groid.cinematics.voice;

import java.io.File;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Speech to text with Whisper (whisper.cpp through the {@code whisper-jni} bindings). Far more accurate than Vosk, but it takes a whole utterance at once, and runs on the CPU.
 * Neither the bindings nor the model are in this mod: {@code /wisp voice setup whisper} puts {@code whisper-jni.jar} (4.6 MB, Maven Central, carries the native libraries for
 * Windows, macOS and Linux) and {@code model.bin} into {@code config/groidcinematics_whisper/}. The jar is loaded here, by reflection, into a class loader of its own, so nothing
 * in the mod's jar depends on it. Plain Java (no Minecraft, no voice chat). Used from one thread at a time.
 */
public final class Whisper {
    private static final String PKG = "io.github.givimad.whisperjni.";
    /** What Whisper tends to "hear" in silence and noise; an utterance that is only this is dropped. */
    private static final Set<String> PHANTOMS = Set.of("you", "thanks for watching", "thank you for watching", "bye", "bye bye", "hmm", "uh", "um", "huh", "the end", "mm", "mhm",
            "subtitles by the amara.org community");
    /**
     * What it is told it has just heard, so it expects the pack's names and the way players talk to the Wisp (and spells them right). Whisper reads it as the transcript so far:
     * plain sentences work better than a bare list, and the end of it weighs most, so the commands come last. Under 200 tokens with the extras below.
     */
    static final String BASE_PROMPT = "Helvar, Azazel, the Obliterator, Ignis, the Leviathan, Scylla, Maledictus, the Harbinger, Nehemoth, Quetzalcoatl, Kukulkan, Tremorzilla, "
            + "the Soul Rider, the Pale Rider, Groid, the Soul Clerk, the Standard-Bearer, netherite, enderite, diamonds, the Nether, the End, the Ender Dragon, the Warden. "
            + "Wisp, come here. Wisp, follow me. Sort my inventory. Put my stuff away. Bring me iron ingots. Where is my grave? What's around here? Wisp, stop.";
    /** At most this many characters of extra words (subjects, then player names) after the base prompt: about 60 tokens. */
    private static final int EXTRA_CHARS = 200;

    /** The words the Wisp knows about (names, places, bosses), set by the Wisp's side; the unusual ones are added to the prompt. */
    public static volatile Supplier<Collection<String>> vocabulary = Set::of;
    /** Keystrokes, clicks and desk bumps are dropped before Whisper (see {@link #notSpeech}); the {@code wispVoiceNoiseGate} config. */
    public static volatile boolean gate = true;
    /**
     * How much sense words make to the Wisp (about 0 to 1.4: {@code WispHearing.fit}), set by the Wisp's side; 1 for words not meant for it. A greedy reading under {@link #RETRY}
     * is read again with beam search, so chatter among players never costs two runs.
     */
    public static volatile java.util.function.ToDoubleFunction<String> sense = t -> 1;
    private static final double RETRY = 0.5;

    private static ClassLoader loader;
    private static Class<?> paramsClass;
    private static Object jni, ctx, greedy, beam;
    private static Method full, segments, segmentText, free;
    private static String prompt = "", model = "";
    private static long stamp;
    private static boolean timed;

    private Whisper() {}

    public static String modelNameOf(File dir) {
        return modelName(dir);
    }

    public static boolean present(File dir) {
        return new File(dir, "whisper-jni.jar").isFile() && new File(dir, "model.bin").isFile();
    }

    /** Which model is set up: what {@code model.txt} says ({@code base}, {@code small}, {@code medium}, {@code turbo}), else guessed from the size of {@code model.bin}. */
    static String modelName(File dir) {
        try {
            String s = Files.readString(new File(dir, "model.txt").toPath()).trim().toLowerCase(Locale.ROOT);
            if (!s.isEmpty()) return s;
        } catch (Exception ignored) {
        }
        long mb = new File(dir, "model.bin").length() >> 20;
        return mb > 400 ? "turbo" : mb > 120 ? "small" : "base";
    }

    /**
     * Loads the bindings and the model from {@code dir}; false (and why, in {@code why[0]}) if either is missing or will not load. {@code promptWords} replaces the base prompt
     * if not null. Called again after a new model is downloaded, it swaps the model; the bindings stay (a native library loads once per process).
     */
    public static synchronized boolean load(File dir, String promptWords, String[] why) {
        File jar = new File(dir, "whisper-jni.jar"), bin = new File(dir, "model.bin");
        if (!jar.isFile() || !bin.isFile()) {
            why[0] = "no whisper-jni.jar / model.bin in " + dir;
            return false;
        }
        prompt = promptWords == null ? BASE_PROMPT : promptWords;
        long st = bin.length() * 31 + bin.lastModified();
        if (ctx != null && st == stamp) return true;
        try {
            if (jni == null) {
                loader = new URLClassLoader(new URL[]{jar.toURI().toURL()}, ClassLoader.getPlatformClassLoader());
                Class<?> j = loader.loadClass(PKG + "WhisperJNI"), c = loader.loadClass(PKG + "WhisperContext");
                paramsClass = loader.loadClass(PKG + "WhisperFullParams");
                j.getMethod("loadLibrary").invoke(null);
                jni = j.getConstructor().newInstance();
                full = j.getMethod("full", c, paramsClass, float[].class, int.class);
                segments = j.getMethod("fullNSegments", c);
                segmentText = j.getMethod("fullGetSegmentText", c, int.class);
                free = j.getMethod("free", c);
            }
            if (ctx != null) {                                                           // a new model: let go of the old one
                free.invoke(jni, ctx);
                ctx = null;
            }
            ctx = jni.getClass().getMethod("init", Path.class).invoke(jni, bin.toPath());
            if (ctx == null) {
                why[0] = "the model at " + bin + " would not load";
                return false;
            }
            stamp = st;
            model = modelName(dir);
            greedy = params(model, false);
            beam = params(model, true);
            timed = false;
            warm();
            return true;
        } catch (Throwable t) {
            Throwable r = t instanceof java.lang.reflect.InvocationTargetException && t.getCause() != null ? t.getCause() : t;
            why[0] = r.toString();
            ctx = null;
            return false;
        }
    }

    /**
     * The first run after the model loads is several times slower than the rest (the model is paged in from disk, the work buffers are made): 10 s measured on the server for 2 s of
     * speech. One throwaway pass over a second and a half of faint noise on a thread of its own, now, so the first real command is as quick as the second. {@code transcribe} is
     * synchronized, so a command that arrives meanwhile waits for it rather than racing it.
     */
    private static void warm() {
        Thread t = new Thread(() -> {
            synchronized (Whisper.class) {
                if (ctx == null) return;
                try {
                    float[] pcm = new float[24000];
                    java.util.Random r = new java.util.Random(1);
                    for (int i = 0; i < pcm.length; i++) pcm[i] = (float) (r.nextGaussian() * 0.01);
                    long t0 = System.nanoTime();
                    run(greedy, pcm, prompt(java.util.List.of()));
                    run(beam, pcm, prompt(java.util.List.of()));
                    org.apache.logging.log4j.LogManager.getLogger("groidcinematics").info(String.format(Locale.ROOT, "Whisper (%s) warmed up in %.1f s.", model, (System.nanoTime() - t0) / 1e9));
                } catch (Throwable ignored) {
                }
            }
        }, "groid-wisp-whisper-warm");
        t.setDaemon(true);
        t.start();
    }

    /**
     * How it decodes: greedy (the likeliest word each time) or beam search (a few guesses kept at each word, the best whole sentence wins: a little better on names, but the
     * decoder runs once per beam). English only, one segment, no carried-over context, no timestamps, no fallback re-runs at higher temperature (slow, and they make things up).
     */
    private static Object params(String model, boolean beamSearch) throws ReflectiveOperationException {
        Class<?> s = loader.loadClass(PKG + "WhisperSamplingStrategy");
        @SuppressWarnings({"unchecked", "rawtypes"})
        Object how = Enum.valueOf((Class<Enum>) s.asSubclass(Enum.class), beamSearch ? "BEAN_SEARCH" : "GREEDY");      // sic: the bindings spell it so
        Object p = paramsClass.getConstructor(s).newInstance(how);
        boolean big = model.equals("medium") || model.equals("turbo");
        int cores = Runtime.getRuntime().availableProcessors();
        int threads = Integer.getInteger("groid.whisper.threads", big ? Math.max(1, Math.min(8, cores - 2)) : Math.max(1, Math.min(6, cores - 1)));   // the property: VoiceBench, as a weaker CPU
        set(p, "nThreads", threads);
        set(p, "beamSearchBeamSize", model.equals("medium") ? 2 : 3);                             // medium's decoder is as deep as its encoder: fewer beams
        set(p, "beamSearchPatience", -1f);
        set(p, "language", "en");
        set(p, "detectLanguage", false);
        set(p, "translate", false);
        set(p, "noContext", true);
        set(p, "singleSegment", true);
        set(p, "noTimestamps", true);
        set(p, "suppressBlank", true);
        set(p, "suppressNonSpeechTokens", true);
        set(p, "printProgress", false);
        set(p, "printRealtime", false);
        set(p, "printTimestamps", false);
        set(p, "printSpecial", false);
        set(p, "temperature", 0f);
        set(p, "temperatureInc", 0f);
        set(p, "noSpeechThold", 0.6f);
        try {
            set(p, "greedyBestOf", 1);                                                 // one greedy pass (more only matter with temperature)
        } catch (ReflectiveOperationException ignored) {
        }
        return p;
    }

    private static void set(Object p, String field, Object v) throws ReflectiveOperationException {
        var f = paramsClass.getField(field);
        if (v instanceof Integer i) f.setInt(p, i);
        else if (v instanceof Boolean b) f.setBoolean(p, b);
        else if (v instanceof Float x) f.setFloat(p, x);
        else f.set(p, v);
    }

    /** The prompt for the next utterance: the base, then the Wisp's unusual words and the names of the players online, as many as fit. */
    static String prompt(Collection<String> players) {
        String low = prompt.toLowerCase(Locale.ROOT);
        LinkedHashSet<String> extra = new LinkedHashSet<>();
        try {
            vocabulary.get().stream().filter(w -> w != null && w.length() >= 6 && w.matches("[A-Za-z][A-Za-z' -]*") && !low.contains(w.toLowerCase(Locale.ROOT)))
                    .sorted((a, b) -> b.length() != a.length() ? b.length() - a.length() : a.compareTo(b)).forEach(extra::add);  // the longest are the least like everyday English
        } catch (RuntimeException ignored) {
        }
        StringBuilder names = new StringBuilder(), words = new StringBuilder();
        for (String n : players) if (n != null && n.matches("[A-Za-z]{3,16}") && names.length() + n.length() < EXTRA_CHARS / 3) names.append(names.length() == 0 ? "" : ", ").append(n);
        int room = EXTRA_CHARS - names.length();
        for (String w : extra) if (words.length() + w.length() + 2 < room) words.append(words.length() == 0 ? "" : ", ").append(w);
        StringBuilder sb = new StringBuilder();
        if (words.length() > 0) sb.append(words).append(". ");
        if (names.length() > 0) sb.append(names).append(". ");
        return sb.append(prompt).toString();                                           // the base last, so the commands are what it read most recently
    }

    /**
     * Is this speech, or a keyboard, a click, a cough, a bump on the desk? Speech has stretches of voiced sound: steady energy for a tenth of a second or more, low in zero crossings
     * (a vowel is a buzz, not hiss), and not spiky. A keystroke is a burst of a few milliseconds, crackling (many zero crossings) and all peak; a run of keystrokes is many bursts with
     * silence between, never a stretch. Whisper turns noise into plausible words ("Holy crap, bro"), so noise must not reach it. Null if it is speech, else why not.
     */
    static String notSpeech(float[] pcm, int n) {
        final int frame = 320;
        int frames = n / frame;
        if (frames < 10) return "too short";
        double dc = 0;
        for (int i = 0; i < n; i++) dc += pcm[i];
        dc /= n;
        boolean[] voiced = new boolean[frames];
        int loud = 0;
        for (int f = 0; f < frames; f++) {
            double sum = 0, peak = 0;
            int zc = 0;
            double prev = pcm[f * frame] - dc;
            for (int i = f * frame; i < (f + 1) * frame; i++) {
                double x = pcm[i] - dc;
                sum += x * x;
                peak = Math.max(peak, Math.abs(x));
                if ((x >= 0) != (prev >= 0)) zc++;
                prev = x;
            }
            double rms = Math.sqrt(sum / frame), zcr = zc / (double) frame, crest = peak / Math.max(rms, 1e-9);
            if (rms >= 0.004) loud++;
            voiced[f] = rms >= 0.004 && zcr <= 0.30 && crest <= 5.5;                    // a buzz: energy, few crossings, not a spike
        }
        if (loud == 0) return "silence";
        int best = 0, run = 0, gap = 0, total = 0;
        for (int f = 0; f < frames; f++) {
            if (voiced[f]) { run += 1 + gap; gap = 0; total++; best = Math.max(best, run); }
            else if (run > 0 && ++gap > 2) { run = 0; gap = 0; }                         // a short dip between syllables does not end a stretch
        }
        if (best < 6) return "no voiced stretch (" + best + " frames: keyboard, click or breath)";
        if (total < 8) return "too little voiced sound (" + total + " frames)";
        if (total < loud * 0.25) return "mostly noise: only " + total + " of " + loud + " loud frames sound like a voice";
        return null;
    }

    /**
     * Gets speech ready for Whisper: the hum (DC) taken out, the silence at either end trimmed off (with a margin, so a soft first or last sound is kept), the level brought to a
     * steady loudness, and a little silence before and after it so that it is at least 1.5 s long. Whisper does nothing at all with less than a second, so without the padding a
     * quick "wisp, come" is lost. Null if there is no speech in it: too short, too quiet, or only a click.
     */
    static float[] prepare(float[] pcm, int n) {
        final int frame = 320;                                                         // 20 ms
        int frames = n / frame;
        if (frames < 15) return null;                                                  // under 0.3 s
        if (gate && notSpeech(pcm, n) != null) return null;                            // keystrokes, clicks and desk bumps never reach Whisper
        double dc = 0;
        for (int i = 0; i < n; i++) dc += pcm[i];
        dc /= n;
        double[] rms = new double[frames];
        double top = 0;
        for (int f = 0; f < frames; f++) {
            double s = 0;
            for (int i = f * frame; i < (f + 1) * frame; i++) s += (pcm[i] - dc) * (pcm[i] - dc);
            rms[f] = Math.sqrt(s / frame);
            top = Math.max(top, rms[f]);
        }
        if (top < 0.004) return null;                                                  // quieter than -48 dB at its loudest: noise
        double floor = Math.max(top * 0.1, 0.002), speech = 0;
        int first = -1, last = -1, voiced = 0;
        for (int f = 0; f < frames; f++)
            if (rms[f] >= floor) {
                if (first < 0) first = f;
                last = f;
                voiced++;
                speech += rms[f] * rms[f];
            }
        if (voiced < 10) return null;                                                  // less than 0.2 s of anything: a click or a cough
        speech = Math.sqrt(speech / voiced);
        int from = Math.max(0, (first - 10) * frame), to = Math.min(n, (last + 16) * frame);   // 200 ms before, 300 ms after
        double peak = 1e-6;
        for (int i = from; i < to; i++) peak = Math.max(peak, Math.abs(pcm[i] - dc));
        double gain = Math.min(Math.max(0.1 / speech, 0.25), 30.0);                    // speech at about -20 dB
        gain = Math.min(gain, 0.95 / peak);                                            // never clipped
        int lead = 4000, len = to - from, total = Math.max(19200, lead + len + 4000);    // 0.25 s before; at least 0.25 s after, and 1.2 s in all (whisper.cpp wants over a second)
        float[] out = new float[total];
        for (int i = 0; i < len; i++) out[lead + i] = (float) ((pcm[from + i] - dc) * gain);
        return out;
    }

    /** The words in {@code pcm} (16 kHz mono, -1..1), or "" if there are none worth keeping. Uses the base prompt. */
    public static String transcribe(float[] pcm, int n) {
        return transcribe(pcm, n, java.util.List.of());
    }

    /** The words in {@code pcm} (16 kHz mono, -1..1), or "" if there are none worth keeping; {@code players} are names it may hear. */
    public static String transcribe(float[] pcm, int n, Collection<String> players) {
        return transcribe(pcm, n, players, true);
    }

    /** Would a closer reading (beam search) be worth it: words said to the Wisp that it makes nothing of? */
    static boolean unclear(String text) {
        return !text.isEmpty() && sense.applyAsDouble(text) < RETRY;
    }

    /**
     * As above; {@code closer}: words said to the Wisp that it makes nothing of are read again with beam search. Off for a guess taken while they may still be talking (half a
     * sentence, "wisp...", would always be unclear, and the second run would hold up the real one).
     */
    public static synchronized String transcribe(float[] pcm, int n, Collection<String> players, boolean closer) {
        if (ctx == null) return "";
        float[] in = prepare(pcm, n);
        if (in == null) return "";
        try {
            String pr = prompt(players);
            long t0 = System.nanoTime();
            String text = run(greedy, in, pr);
            if (closer && unclear(text)) {                    // meant for the Wisp, but it makes nothing of it: a closer reading
                String again = run(beam, in, pr);
                if (!again.isEmpty() && sense.applyAsDouble(again) > sense.applyAsDouble(text)) text = again;
            }
            if (!timed) {
                timed = true;
                double s = (System.nanoTime() - t0) / 1e9;
                org.apache.logging.log4j.LogManager.getLogger("groidcinematics").info(String.format(Locale.ROOT, "Whisper (%s) took %.1f s for %.1f s of speech.%s", model, s, in.length / 16000.0,
                        s > 3 ? " That is slow for talking to the Wisp: a smaller model (/wisp voice setup whisper small) would answer sooner." : ""));
            }
            return text;
        } catch (Throwable t) {
            return "";
        }
    }

    /** One pass of Whisper over prepared audio with these settings: the cleaned words, or "" (nothing, or more words than anyone says in that time: reciting the prompt, or looping). */
    private static String run(Object params, float[] in, String prompt) throws ReflectiveOperationException {
        paramsClass.getField("initialPrompt").set(params, prompt);                    // read by the bindings on every call
        // The encoder always works on a 30 s window (1500 frames, 50 per second) however short the speech, which is nearly all of the 5 s on a weak CPU. Cutting it to the
        // length of this utterance (plus a margin, in steps of 64) makes a 2 s command several times cheaper to encode.
        int ctx50 = (int) Math.ceil(in.length / 16000.0 * 50 * 1.25 / 64) * 64;
        paramsClass.getField("audioCtx").setInt(params, Math.min(1500, Math.max(384, ctx50)));
        int rc = (Integer) full.invoke(jni, ctx, params, in, in.length);
        if (rc != 0) return "";
        int k = (Integer) segments.invoke(jni, ctx);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < k; i++) sb.append(' ').append((String) segmentText.invoke(jni, ctx, i));
        String text = clean(sb.toString());
        int words = text.isEmpty() ? 0 : text.split("\\s+").length;
        return words > 4 + 6 * (in.length / 16000.0) ? "" : text;
    }

    /**
     * Whisper's text as the Wisp wants it: no bracketed sounds ("[BLANK_AUDIO]", "(music)"), no stray punctuation or case, nothing that is only a phantom, and a sentence it
     * got stuck on ("Wisp, stop. Wisp, stop. Wisp, stop.") said once.
     */
    static String clean(String raw) {
        String t = raw.replaceAll("\\[[^\\]]*\\]|\\([^)]*\\)|\\*[^*]*\\*|♪[^♪]*♪?", " ").replaceAll("\\s+", " ").trim();
        StringBuilder once = new StringBuilder();
        String prev = null;
        for (String s : t.split("(?<=[.?!])\\s+")) {
            String k = s.toLowerCase(Locale.ROOT).replaceAll("[^a-z' ]", "").trim();
            if (k.equals(prev)) continue;
            prev = k;
            once.append(once.length() == 0 ? "" : " ").append(s);
        }
        t = once.toString();
        String key = t.toLowerCase(Locale.ROOT).replaceAll("[^a-z' ]", "").trim();
        if (key.isEmpty() || PHANTOMS.contains(key)) return "";
        return t;
    }
}
