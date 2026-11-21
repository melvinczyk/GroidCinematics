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
    /** Whisper: the bindings (4.6 MB, Apache-2.0/MIT) and a quantized model from Hugging Face (MIT). */
    static final String WHISPER_JAR = "https://repo1.maven.org/maven2/io/github/givimad/whisper-jni/1.7.1/whisper-jni-1.7.1.jar";
    /**
     * Linux gets 1.6.1 instead: the Linux libraries of 1.7.1 need OpenMP ({@code libgomp.so.1}), which game-server containers usually do not have, so Whisper would not load there.
     * 1.6.1's do not, and take the same calls.
     */
    static final String WHISPER_JAR_LINUX = "https://repo1.maven.org/maven2/io/github/givimad/whisper-jni/1.6.1/whisper-jni-1.6.1.jar";
    static final String WHISPER_BASE = "https://huggingface.co/ggerganov/whisper.cpp/resolve/main/ggml-base.en-q5_1.bin";
    static final String WHISPER_SMALL = "https://huggingface.co/ggerganov/whisper.cpp/resolve/main/ggml-small.en-q5_1.bin";
    /** English medium: clearly better than small on names and mumbling, but about three times slower; for a server with cores to spare. */
    static final String WHISPER_MEDIUM = "https://huggingface.co/ggerganov/whisper.cpp/resolve/main/ggml-medium.en-q5_0.bin";
    /**
     * large-v3-turbo: near the best Whisper there is, with a small fast decoder, but its encoder is the large one: CPU-heavy, several seconds an utterance on a few cores.
     * Meant for a strong dedicated server. (Multilingual; it is told the speech is English.)
     */
    static final String WHISPER_TURBO = "https://huggingface.co/ggerganov/whisper.cpp/resolve/main/ggml-large-v3-turbo-q5_0.bin";
    /** The Whisper models {@code /wisp voice setup whisper <model>} knows: name, URL, size in MB. Base is the default. */
    private static final String[][] WHISPER_MODELS = {{"base", WHISPER_BASE, "60"}, {"small", WHISPER_SMALL, "190"}, {"medium", WHISPER_MEDIUM, "540"}, {"turbo", WHISPER_TURBO, "575"}};
    /** The Wisp's brain: ONNX Runtime (Maven Central, MIT; only this machine's library is kept of its 94 MB) and bge-small-en-v1.5, quantized (34 MB, MIT). */
    static final String ORT_JAR = "https://repo1.maven.org/maven2/com/microsoft/onnxruntime/onnxruntime/1.19.2/onnxruntime-1.19.2.jar";
    static final String BRAIN_MODEL = "https://huggingface.co/Xenova/bge-small-en-v1.5/resolve/main/onnx/model_quantized.onnx";
    static final String BRAIN_VOCAB = "https://huggingface.co/Xenova/bge-small-en-v1.5/resolve/main/vocab.txt";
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

    /** The Whisper model names it can set up, smallest first. */
    public static java.util.List<String> whisperModels() {
        return java.util.Arrays.stream(WHISPER_MODELS).map(m -> m[0]).toList();
    }

    /** The download size of a Whisper model in MB (with the bindings), or -1 if there is no such model. */
    public static int whisperMB(String model) {
        for (String[] m : WHISPER_MODELS) if (m[0].equals(model)) return Integer.parseInt(m[2]) + 5;
        return -1;
    }

    /** {@code /wisp voice setup whisper [small]}: the Whisper bindings and the base or small model. */
    public static void runWhisper(File root, boolean small, Consumer<String> say, Consumer<Boolean> done) {
        runWhisper(root, small ? "small" : "base", say, done);
    }

    /**
     * {@code /wisp voice setup whisper [base|small|medium|turbo]}: the Whisper bindings and that model into {@code root} ({@code config/groidcinematics_whisper/}), on a
     * background thread. The model replaces any there before; {@code model.txt} says which it is. The bindings are fetched once (they are in use once loaded, and on Windows a
     * file in use cannot be replaced).
     */
    public static void runWhisper(File root, String model, Consumer<String> say, Consumer<Boolean> done) {
        String[] pick = null;
        for (String[] m : WHISPER_MODELS) if (m[0].equals(model)) pick = m;
        if (pick == null) {
            say.accept("No Whisper model called '" + model + "'. There are: " + String.join(", ", whisperModels()) + ".");
            done.accept(false);
            return;
        }
        String[] m = pick;
        if (running) {
            say.accept("Setup is already running.");
            return;
        }
        String arch = System.getProperty("os.arch", "").toLowerCase(Locale.ROOT), os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        boolean x64 = arch.equals("amd64") || arch.equals("x86_64"), arm = arch.equals("aarch64") || arch.equals("arm64");
        if (!(os.contains("win") ? x64 : os.contains("mac") ? x64 || arm : x64 || arm)) {
            say.accept("Whisper has no library for this server's processor (" + arch + ").");
            done.accept(false);
            return;
        }
        running = true;
        Thread t = new Thread(() -> {
            boolean ok = false;
            try {
                HttpClient http = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).connectTimeout(java.time.Duration.ofSeconds(20)).build();
                Files.createDirectories(root.toPath());
                Path jar = root.toPath().resolve("whisper-jni.jar");
                if (!Files.isRegularFile(jar) || Files.size(jar) == 0 || whisperJarOutdated(root)) {
                    say.accept("Downloading the Whisper bindings (5 MB)...");
                    fetchWhisperJar(http, root);
                }
                say.accept("Downloading the Whisper " + m[0] + " model (" + m[2] + " MB)...");
                fetchTo(http, m[1], root.toPath().resolve("model.bin"));
                Files.writeString(root.toPath().resolve("model.txt"), m[0] + "\n");
                ok = true;
                say.accept("Downloaded. Loading it...");
            } catch (Exception e) {
                say.accept("Setup failed: " + e);
            } finally {
                running = false;
                done.accept(ok);
            }
        }, "groid-wisp-whisper-setup");
        t.setDaemon(true);
        t.start();
    }

    private static boolean linux() {
        return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("linux");
    }

    /** On Linux, is the {@code whisper-jni.jar} in {@code root} a build that needs {@code libgomp.so.1} (everything but {@link #WHISPER_JAR_LINUX}, marked by {@code whisper-jni.txt})? */
    static boolean whisperJarOutdated(File root) {
        if (!linux()) return false;
        try {
            return !Files.readString(new File(root, "whisper-jni.txt").toPath()).trim().equals("1.6.1");
        } catch (IOException e) {
            return true;
        }
    }

    /** Downloads this OS's whisper-jni.jar into {@code root}, replacing the one there (on Linux a file in use can be replaced). */
    static void fetchWhisperJar(HttpClient http, File root) throws IOException, InterruptedException {
        boolean lx = linux();
        fetchTo(http, lx ? WHISPER_JAR_LINUX : WHISPER_JAR, new File(root, "whisper-jni.jar").toPath());
        Files.writeString(new File(root, "whisper-jni.txt").toPath(), (lx ? "1.6.1" : "1.7.1") + "\n");
    }

    /** Swaps an old Linux whisper-jni.jar (needs libgomp) for the one that does not, if Whisper is set up in {@code root}; true if it did. Blocks for the 5 MB download. */
    public static boolean upgradeWhisperJar(File root) {
        if (!new File(root, "whisper-jni.jar").isFile() || !whisperJarOutdated(root)) return false;
        try {
            HttpClient http = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).connectTimeout(java.time.Duration.ofSeconds(20)).build();
            fetchWhisperJar(http, root);
            org.apache.logging.log4j.LogManager.getLogger("groidcinematics").info("Replaced whisper-jni.jar in {} with 1.6.1, whose Linux libraries do not need libgomp.so.1.", root);
            return true;
        } catch (Exception e) {
            org.apache.logging.log4j.LogManager.getLogger("groidcinematics").error("Could not download the Linux whisper-jni.jar: {}", e.toString());
            return false;
        }
    }

    /** ONNX Runtime's name for this machine's folder of native libraries, or null if it has none (it ships x64 and arm64 Linux and macOS, x64 Windows). */
    static String ortPlatform() {
        String arch = System.getProperty("os.arch", "").toLowerCase(Locale.ROOT), os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        String a = arch.equals("amd64") || arch.equals("x86_64") ? "x64" : arch.equals("aarch64") || arch.equals("arm64") ? "aarch64" : null;
        if (a == null) return null;
        if (os.contains("win")) return a.equals("x64") ? "win-x64" : null;
        return (os.contains("mac") ? "osx-" : "linux-") + a;
    }

    /**
     * {@code /wisp brain setup}: ONNX Runtime and the sentence model into {@code root} ({@code config/groidcinematics_brain/}), on a background thread. The runtime jar
     * carries every platform's libraries and their debug symbols (94 MB); only the classes and this machine's libraries are kept (about 15-25 MB).
     */
    public static void runBrain(File root, Consumer<String> say, Consumer<Boolean> done) {
        if (running) {
            say.accept("Setup is already running.");
            return;
        }
        String plat = ortPlatform();
        if (plat == null) {
            say.accept("ONNX Runtime has no library for this server (" + System.getProperty("os.name") + ", " + System.getProperty("os.arch") + ").");
            done.accept(false);
            return;
        }
        running = true;
        Thread t = new Thread(() -> {
            boolean ok = false;
            try {
                HttpClient http = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).connectTimeout(java.time.Duration.ofSeconds(20)).build();
                Files.createDirectories(root.toPath());
                say.accept("Downloading ONNX Runtime (94 MB; only this server's part is kept)...");
                Path full = Files.createTempFile(root.toPath(), "onnxruntime", ".jar"), slim = root.toPath().resolve("onnxruntime.jar.part");
                try {
                    fetch(http, ORT_JAR, full);
                    String keep = "ai/onnxruntime/native/" + plat + "/";
                    try (ZipInputStream z = new ZipInputStream(Files.newInputStream(full)); java.util.zip.ZipOutputStream out = new java.util.zip.ZipOutputStream(Files.newOutputStream(slim))) {
                        for (ZipEntry e; (e = z.getNextEntry()) != null; ) {
                            String n = e.getName();
                            if (n.startsWith("ai/onnxruntime/native/") && !(n.startsWith(keep) && !n.contains(".dSYM") && !n.endsWith(".pdb"))) continue;
                            out.putNextEntry(new ZipEntry(n));
                            if (!e.isDirectory()) z.transferTo(out);
                            out.closeEntry();
                        }
                    }
                    Files.move(slim, root.toPath().resolve("onnxruntime.jar"), StandardCopyOption.REPLACE_EXISTING);
                } finally {
                    Files.deleteIfExists(full);
                    Files.deleteIfExists(slim);
                }
                say.accept("Downloading the sentence model (34 MB)...");
                fetchTo(http, BRAIN_VOCAB, root.toPath().resolve("vocab.txt"));
                fetchTo(http, BRAIN_MODEL, root.toPath().resolve("model.onnx"));
                ok = true;
                say.accept("Downloaded. Loading it and learning the phrasebook (a minute or two, once)...");
            } catch (Exception e) {
                say.accept("Setup failed: " + e);
            } finally {
                running = false;
                done.accept(ok);
            }
        }, "groid-wisp-brain-setup");
        t.setDaemon(true);
        t.start();
    }

    /** Downloads to a temp file beside {@code to} and moves it into place, so a half download is never mistaken for the file. */
    private static void fetchTo(HttpClient http, String url, Path to) throws IOException, InterruptedException {
        Path tmp = to.resolveSibling(to.getFileName() + ".part");
        try {
            fetch(http, url, tmp);
            Files.move(tmp, to, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(tmp);
        }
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
