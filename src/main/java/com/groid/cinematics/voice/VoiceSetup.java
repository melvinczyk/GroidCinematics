package com.groid.cinematics.voice;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * {@code /wisp voice setup}: for a server where all that is available is the Minecraft panel. Downloads the Vosk speech library (only its native file is kept, from the
 * 26 MB jar on Maven Central) and a small English model (41 MB, alphacephei.com) into {@code config/groidcinematics_vosk/}, on a background thread, and reports to {@code say}.
 * Both are Apache-2.0. Nothing is uploaded; an operator runs it, once. Plain Java (no Minecraft, no voice chat), so it is safe to call whether or not voice chat is installed.
 */
public final class VoiceSetup {
    static final String JAR = "https://repo1.maven.org/maven2/com/alphacephei/vosk/0.3.45/vosk-0.3.45.jar";
    static final String MODEL = "https://alphacephei.com/vosk/models/vosk-model-small-en-us-0.15.zip";
    /** The bigger English model (128 MB). On a laptop it was no better on the pack's words and five times slower, so it is not the default. */
    static final String MODEL_LARGE = "https://alphacephei.com/vosk/models/vosk-model-en-us-0.22-lgraph.zip";
    private static volatile boolean running;

    private VoiceSetup() {}

    public static boolean running() {
        return running;
    }

    /** The folder inside the jar with this machine's library, or null if there is none for it (Vosk ships x86-64 Linux and Windows, and macOS). */
    static String nativeFolder() {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT), arch = System.getProperty("os.arch", "").toLowerCase(Locale.ROOT);
        boolean x64 = arch.equals("amd64") || arch.equals("x86_64");
        if (os.contains("win")) return x64 ? "win32-x86-64" : null;
        if (os.contains("mac")) return "darwin";
        return x64 ? "linux-x86-64" : null;
    }

    /** Starts the download if nothing is running; {@code done} is told true/false at the end. */
    public static void run(File root, boolean large, Consumer<String> say, Consumer<Boolean> done) {
        if (running) {
            say.accept("Setup is already running.");
            return;
        }
        String folder = nativeFolder();
        if (folder == null) {
            say.accept("This server's processor (" + System.getProperty("os.arch") + ") has no speech library to download (Vosk supports x86-64 Linux/Windows, and macOS).");
            done.accept(false);
            return;
        }
        running = true;
        Thread t = new Thread(() -> {
            boolean ok = false;
            try {
                HttpClient http = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).connectTimeout(java.time.Duration.ofSeconds(20)).build();
                Path lib = root.toPath().resolve("lib"), model = root.toPath().resolve("model");
                Files.createDirectories(lib);
                say.accept("Downloading the speech library (26 MB)...");
                Path jar = Files.createTempFile(root.toPath(), "vosk", ".jar");
                try {
                    fetch(http, JAR, jar);
                    try (ZipInputStream z = new ZipInputStream(Files.newInputStream(jar))) {
                        for (ZipEntry e; (e = z.getNextEntry()) != null; )
                            if (e.getName().startsWith(folder + "/") && !e.isDirectory() && e.getName().matches(".*\\.(dll|so|dylib)$"))
                                Files.copy(z, lib.resolve(Path.of(e.getName()).getFileName().toString()), StandardCopyOption.REPLACE_EXISTING);
                    }
                } finally {
                    Files.deleteIfExists(jar);
                }
                say.accept("Downloading the English speech model (" + (large ? "128" : "41") + " MB)...");
                Path zip = Files.createTempFile(root.toPath(), "model", ".zip");
                try {
                    fetch(http, large ? MODEL_LARGE : MODEL, zip);
                    Path tmp = root.toPath().resolve("model.tmp");
                    deleteTree(tmp);
                    try (ZipInputStream z = new ZipInputStream(Files.newInputStream(zip))) {
                        for (ZipEntry e; (e = z.getNextEntry()) != null; ) {
                            String name = e.getName();
                            int slash = name.indexOf('/');
                            if (slash < 0) continue;                                           // the zip has one top folder: drop it
                            Path out = tmp.resolve(name.substring(slash + 1)).normalize();
                            if (!out.startsWith(tmp)) continue;                                // never write outside the folder
                            if (e.isDirectory()) Files.createDirectories(out);
                            else {
                                Files.createDirectories(out.getParent());
                                Files.copy(z, out, StandardCopyOption.REPLACE_EXISTING);
                            }
                        }
                    }
                    deleteTree(model);
                    Files.move(tmp, model);
                } finally {
                    Files.deleteIfExists(zip);
                }
                ok = true;
                say.accept("Downloaded. Loading it...");
            } catch (Exception e) {
                say.accept("Setup failed: " + e);
            } finally {
                running = false;
                done.accept(ok);
            }
        }, "groid-wisp-voice-setup");
        t.setDaemon(true);
        t.start();
    }

    private static void fetch(HttpClient http, String url, Path to) throws IOException, InterruptedException {
        HttpResponse<InputStream> r = http.send(HttpRequest.newBuilder(URI.create(url)).timeout(java.time.Duration.ofMinutes(5)).build(), HttpResponse.BodyHandlers.ofInputStream());
        if (r.statusCode() != 200) throw new IOException("HTTP " + r.statusCode() + " from " + url);
        try (InputStream in = r.body()) {
            Files.copy(in, to, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static void deleteTree(Path p) throws IOException {
        if (!Files.exists(p)) return;
        try (var s = Files.walk(p)) {
            for (Path x : (Iterable<Path>) s.sorted(java.util.Comparator.reverseOrder())::iterator) Files.delete(x);
        }
    }
}
