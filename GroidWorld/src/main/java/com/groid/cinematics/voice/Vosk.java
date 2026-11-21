package com.groid.cinematics.voice;

import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.Pointer;

import java.io.File;
import java.util.Locale;

/**
 * A minimal binding to the Vosk speech recognizer ({@code libvosk}), through the JNA that Minecraft already ships: eight functions, no extra jar. The native library and the
 * model are not in this mod; they live in {@code config/groidcinematics_vosk/} (set up by {@code tools/setup_vosk.py}: {@code lib/<libvosk.so|dll|dylib>} and {@code model/}).
 * Everything here is thread-safe only per recognizer; the caller keeps each recognizer on one thread.
 */
final class Vosk {
    private interface Lib extends Library {
        void vosk_set_log_level(int level);

        Pointer vosk_model_new(String path);

        void vosk_model_free(Pointer model);

        Pointer vosk_recognizer_new(Pointer model, float rate);

        void vosk_recognizer_free(Pointer rec);

        int vosk_recognizer_accept_waveform_s(Pointer rec, short[] data, int length);

        String vosk_recognizer_result(Pointer rec);

        String vosk_recognizer_partial_result(Pointer rec);

        String vosk_recognizer_final_result(Pointer rec);

        void vosk_recognizer_reset(Pointer rec);

        void vosk_recognizer_set_max_alternatives(Pointer rec, int max);
    }

    /** How many readings of each utterance it keeps; the caller picks the one that makes most sense to the Wisp. */
    static final int ALTS = 8;

    private static Lib lib;
    private static Pointer model;

    private Vosk() {}

    static String libName() {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        return os.contains("win") ? "libvosk.dll" : os.contains("mac") ? "libvosk.dylib" : "libvosk.so";
    }

    /** Loads the library and the model from {@code dir}; false (and why, in {@code why[0]}) if either is missing or will not load. */
    static synchronized boolean load(File dir, String[] why) {
        if (model != null) return true;
        File so = new File(new File(dir, "lib"), libName()), m = new File(dir, "model");
        if (!so.isFile()) {
            why[0] = "no " + libName() + " in " + so.getParent();
            return false;
        }
        if (!m.isDirectory()) {
            why[0] = "no model folder at " + m;
            return false;
        }
        try {
            lib = Native.load(so.getAbsolutePath(), Lib.class);
            lib.vosk_set_log_level(-1);
            model = lib.vosk_model_new(m.getAbsolutePath());
            if (model == null) {
                why[0] = "the model at " + m + " would not load";
                return false;
            }
            return true;
        } catch (Throwable t) {
            why[0] = t.toString();
            return false;
        }
    }

    /** One speaker's stream of 16 kHz mono speech. */
    static final class Rec implements AutoCloseable {
        private Pointer r = lib.vosk_recognizer_new(model, 16000f);

        Rec() {
            lib.vosk_recognizer_set_max_alternatives(r, ALTS);
        }

        /** Feeds speech; true when an utterance has just ended (a pause), its text then is {@link #result}. */
        boolean accept(short[] pcm) {
            return r != null && lib.vosk_recognizer_accept_waveform_s(r, pcm, pcm.length) != 0;
        }

        /** The readings of the utterance that has just ended, most likely first (Vosk's own confidence in each). */
        java.util.List<Alt> result() {
            return r == null ? java.util.List.of() : alts(lib.vosk_recognizer_result(r));
        }

        /** Whatever is still unfinished, as final: for when they stop talking mid-word. */
        java.util.List<Alt> finish() {
            return r == null ? java.util.List.of() : alts(lib.vosk_recognizer_final_result(r));
        }

        void reset() {
            if (r != null) lib.vosk_recognizer_reset(r);
        }

        @Override
        public void close() {
            if (r != null) lib.vosk_recognizer_free(r);
            r = null;
        }

        private static java.util.List<Alt> alts(String json) {
            java.util.List<Alt> out = new java.util.ArrayList<>();
            if (json == null) return out;
            try {
                var o = com.google.gson.JsonParser.parseString(json).getAsJsonObject();
                if (o.has("alternatives")) {
                    for (var e : o.getAsJsonArray("alternatives")) {
                        var a = e.getAsJsonObject();
                        String t = a.has("text") ? a.get("text").getAsString().trim() : "";
                        if (!t.isEmpty()) out.add(new Alt(t, a.has("confidence") ? a.get("confidence").getAsDouble() : 0));
                    }
                } else if (o.has("text") && !o.get("text").getAsString().isBlank()) out.add(new Alt(o.get("text").getAsString().trim(), 0));
            } catch (RuntimeException ignored) {
            }
            return out;
        }
    }

    record Alt(String text, double confidence) {}
}
