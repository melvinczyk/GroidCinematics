package com.groid.cinematics.lore.helvar.wisp;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Dev tool: a readable record of what the Wisp heard each message as, and what it said back, so a response can be checked without reading a screenshot. Every line is
 * kept in a small ring and {@code /wisp trace} shows them in chat; when the trace is turned on ({@code -Dgroidcine.wisptrace=true}, or any autoshot run) it is also
 * written to the game log and appended to {@code logs/wisp_trace.log} beside the mods folder.
 */
final class WispTrace {
    /** Kept small: only the last few exchanges are ever wanted. */
    private static final int MAX = 120;
    private static final ArrayDeque<String> RECENT = new ArrayDeque<>();

    private static final boolean ON = System.getProperty("groidcine.autoshot") != null || Boolean.getBoolean("groidcine.wisptrace");
    private static java.io.Writer file;
    private static boolean fileTried;

    private WispTrace() {}

    /** Is the trace being written to the log and the file as well as kept in the ring? */
    static boolean on() {
        return ON;
    }

    static synchronized void heard(String said, String intent, String slot, String how, double regard) {
        line(String.format(Locale.ROOT, "[heard] '%s' as %s %s (%s) regard %.1f", said, intent, slot, how, regard));
    }

    static synchronized void says(List<String> out) {
        line("[says] " + out);
    }

    /** A one-off note (an intent read out of a message, a question that matched nothing): shown by {@code /wisp trace} and logged when the trace is on. */
    static synchronized void note(String s) {
        line("[note] " + s);
    }

    /** The last {@code n} lines, oldest first. */
    static synchronized List<String> recent(int n) {
        List<String> all = new ArrayList<>(RECENT);
        return all.subList(Math.max(0, all.size() - n), all.size());
    }

    private static void line(String s) {
        RECENT.addLast(s);
        while (RECENT.size() > MAX) RECENT.removeFirst();
        if (!ON) return;
        org.apache.logging.log4j.LogManager.getLogger("groidcinematics").info("[wisp] {}", s);
        java.io.Writer w = file();
        if (w != null) try {
            w.write(s);
            w.write('\n');
            w.flush();
        } catch (java.io.IOException ignored) {
        }
    }

    private static java.io.Writer file() {
        if (file != null || fileTried) return file;
        fileTried = true;
        try {
            java.nio.file.Path dir = net.minecraftforge.fml.loading.FMLPaths.GAMEDIR.get().resolve("logs");
            java.nio.file.Files.createDirectories(dir);
            file = java.nio.file.Files.newBufferedWriter(dir.resolve("wisp_trace.log"), java.nio.charset.StandardCharsets.UTF_8,
                    java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND);
        } catch (Exception ignored) {
        }
        return file;
    }
}
