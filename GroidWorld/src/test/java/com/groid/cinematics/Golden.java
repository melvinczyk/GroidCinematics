package com.groid.cinematics;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Snapshot helper: compares text against {@code src/test/resources/golden/<name>.txt}. A missing snapshot, or a run with
 * {@code -Pgolden.update}, writes it instead (and fails, so a fresh snapshot is never mistaken for a pass).
 */
final class Golden {
    static final Path DIR = Path.of("GroidWorld/src/test/resources/golden");

    static void check(String name, String actual) throws IOException {
        actual = actual.replace("\r\n", "\n");                         // println is CRLF on Windows; snapshots are LF everywhere
        Path file = DIR.resolve(name + ".txt");
        if (Boolean.getBoolean("golden.update") || !Files.exists(file)) {
            Files.createDirectories(DIR);
            Files.writeString(file, actual, StandardCharsets.UTF_8);
            if (!Boolean.getBoolean("golden.update")) fail("wrote new snapshot " + file + "; run again");
            return;
        }
        assertEquals(Files.readString(file, StandardCharsets.UTF_8).replace("\r\n", "\n"), actual, "output differs from snapshot " + file);
    }

    /** Runs a class's {@code main} and returns what it printed. */
    static String runMain(String className, String... args) throws Exception {
        PrintStream old = System.out;
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        try (PrintStream out = new PrintStream(buf, true, StandardCharsets.UTF_8)) {
            System.setOut(out);
            var main = Class.forName(className).getMethod("main", String[].class);
            main.setAccessible(true);                                    // some runners live in package-private classes
            main.invoke(null, (Object) args);
        } finally {
            System.setOut(old);
        }
        return buf.toString(StandardCharsets.UTF_8);
    }

    private Golden() {}
}
