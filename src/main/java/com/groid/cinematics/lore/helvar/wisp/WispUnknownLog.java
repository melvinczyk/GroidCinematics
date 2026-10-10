package com.groid.cinematics.lore.helvar.wisp;

import com.groid.cinematics.CineConfig;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * What players said to the Wisp that it did not understand, one line each in {@code config/groidcinematics_wisp_unknown.log}: the words only (no names, no
 * times), each at most once, up to a few thousand lines. It is how the phrasebook ({@code wisp_lexicon.txt}) grows from real play instead of guesswork:
 * read the file, copy the useful lines into the lexicon under the intent they meant, run {@code WispTalk --check}. Off with {@code wispLogUnknown}.
 */
final class WispUnknownLog {
    private static final int MAX_LINES = 4000;
    private static final Set<String> SEEN = new HashSet<>();
    private static int lines;

    private WispUnknownLog() {}

    static synchronized void add(String text) {
        if (!CineConfig.WISP_LOG_UNKNOWN.get() || lines >= MAX_LINES) return;
        String t = text.replaceAll("[\\r\\n\\t|]+", " ").trim();
        if (t.length() < 3 || t.length() > 160 || !SEEN.add(t.toLowerCase(Locale.ROOT))) return;
        try {
            Path file = FMLPaths.CONFIGDIR.get().resolve("groidcinematics_wisp_unknown.log");
            Files.writeString(file, t + System.lineSeparator(), StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            lines++;
        } catch (IOException ignored) {
        }
    }
}
