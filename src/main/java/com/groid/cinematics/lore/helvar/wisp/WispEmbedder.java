package com.groid.cinematics.lore.helvar.wisp;

import java.io.File;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * A sentence as a point in "meaning space" (bge-small-en-v1.5, 384 numbers, quantized, 34 MB), so that sentences that mean the same land near each other however
 * they are worded. Run by ONNX Runtime, which, like Whisper's bindings, is not in this mod: {@code /wisp brain setup} puts {@code onnxruntime.jar} (this machine's
 * library only), {@code model.onnx} and {@code vocab.txt} into {@code config/groidcinematics_brain/}; the jar is loaded here by reflection into a class loader of
 * its own, so nothing in the mod's jar depends on it. The model is only ever asked "what is this like?": it writes nothing the Wisp says.
 */
final class WispEmbedder {
    private static final String PKG = "ai.onnxruntime.";
    private static final int MAX_TOKENS = 64;

    private final Object env, session;
    private final Method createTensor, run, get, getValue;
    private final boolean typeIds;
    private final Map<String, Integer> vocab = new HashMap<>();
    private final int cls, sep, unk;
    /** How the model wants its sentence read ({@code brain.properties} beside it, optional): {@code pooling=cls|mean}, {@code prefix=...} put before every text. */
    private final boolean mean;
    private final String prefix;

    private WispEmbedder(File dir) throws Exception {
        List<String> v = Files.readAllLines(new File(dir, "vocab.txt").toPath(), StandardCharsets.UTF_8);
        for (int i = 0; i < v.size(); i++) vocab.put(v.get(i), i);
        cls = vocab.get("[CLS]");
        sep = vocab.get("[SEP]");
        unk = vocab.get("[UNK]");
        java.util.Properties props = new java.util.Properties();
        File pf = new File(dir, "brain.properties");
        if (pf.isFile()) try (var r = Files.newBufferedReader(pf.toPath(), StandardCharsets.UTF_8)) {
            props.load(r);
        }
        mean = props.getProperty("pooling", "cls").trim().equalsIgnoreCase("mean");
        prefix = props.getProperty("prefix", "");
        URLClassLoader cl = new URLClassLoader(new URL[]{new File(dir, "onnxruntime.jar").toURI().toURL()}, ClassLoader.getPlatformClassLoader());
        Class<?> envC = cl.loadClass(PKG + "OrtEnvironment"), optC = cl.loadClass(PKG + "OrtSession$SessionOptions"), sessC = cl.loadClass(PKG + "OrtSession");
        env = envC.getMethod("getEnvironment").invoke(null);
        Object opts = optC.getConstructor().newInstance();
        optC.getMethod("setIntraOpNumThreads", int.class).invoke(opts, Math.max(1, Math.min(2, Runtime.getRuntime().availableProcessors() - 1)));
        optC.getMethod("setInterOpNumThreads", int.class).invoke(opts, 1);
        session = envC.getMethod("createSession", String.class, optC).invoke(env, new File(dir, "model.onnx").getAbsolutePath(), opts);
        typeIds = ((Set<?>) sessC.getMethod("getInputNames").invoke(session)).contains("token_type_ids");
        createTensor = cl.loadClass(PKG + "OnnxTensor").getMethod("createTensor", envC, Object.class);
        run = sessC.getMethod("run", Map.class);
        get = cl.loadClass(PKG + "OrtSession$Result").getMethod("get", int.class);
        getValue = cl.loadClass(PKG + "OnnxValue").getMethod("getValue");
    }

    static boolean present(File dir) {
        return new File(dir, "onnxruntime.jar").isFile() && new File(dir, "model.onnx").isFile() && new File(dir, "vocab.txt").isFile();
    }

    /** The model in {@code dir}, or null (and why, in {@code why[0]}). */
    static WispEmbedder load(File dir, String[] why) {
        if (!present(dir)) {
            why[0] = "no onnxruntime.jar / model.onnx / vocab.txt in " + dir;
            return null;
        }
        try {
            return new WispEmbedder(dir);
        } catch (Throwable t) {
            Throwable r = t instanceof java.lang.reflect.InvocationTargetException && t.getCause() != null ? t.getCause() : t;
            why[0] = r.toString();
            return null;
        }
    }

    /** BERT's lower-cased word pieces: split on spaces and punctuation, accents dropped, each word the longest pieces the vocabulary has. */
    long[] ids(String text) {
        String t = Normalizer.normalize(text.toLowerCase(Locale.ROOT), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        List<String> words = new ArrayList<>();
        StringBuilder b = new StringBuilder();
        for (char c : t.toCharArray()) {
            if (Character.isLetterOrDigit(c)) {
                b.append(c);
                continue;
            }
            if (b.length() > 0) words.add(b.toString());
            b.setLength(0);
            if (!Character.isWhitespace(c)) words.add(String.valueOf(c));
        }
        if (b.length() > 0) words.add(b.toString());
        List<Long> out = new ArrayList<>();
        out.add((long) cls);
        for (String w : words) {
            List<Long> pieces = new ArrayList<>();
            for (int start = 0; start < w.length(); ) {
                Integer id = null;
                int end = w.length();
                for (; end > start; end--) if ((id = vocab.get((start > 0 ? "##" : "") + w.substring(start, end))) != null) break;
                if (id == null) {
                    pieces = List.of((long) unk);
                    break;
                }
                pieces.add((long) id);
                start = end;
            }
            out.addAll(pieces);
            if (out.size() >= MAX_TOKENS - 1) break;
        }
        while (out.size() > MAX_TOKENS - 1) out.remove(out.size() - 1);
        out.add((long) sep);
        long[] a = new long[out.size()];
        for (int i = 0; i < a.length; i++) a[i] = out.get(i);
        return a;
    }

    /** The sentence's point, length one (the [CLS] position, as bge is trained), so the dot product of two is how alike they are. */
    synchronized float[] embed(String text) throws Exception {
        long[] id = ids(prefix + text), mask = new long[id.length];
        java.util.Arrays.fill(mask, 1);
        Map<String, Object> in = new HashMap<>();
        in.put("input_ids", createTensor.invoke(null, env, new long[][]{id}));
        in.put("attention_mask", createTensor.invoke(null, env, new long[][]{mask}));
        if (typeIds) in.put("token_type_ids", createTensor.invoke(null, env, new long[][]{new long[id.length]}));
        Object result = null;
        try {
            result = run.invoke(session, in);
            float[][] tok = ((float[][][]) getValue.invoke(get.invoke(result, 0)))[0];
            float[] v;
            if (mean) {                                                         // the average of every token's vector (MiniLM, e5, nomic...)
                v = new float[tok[0].length];
                for (float[] t : tok) for (int k = 0; k < v.length; k++) v[k] += t[k];
            } else v = tok[0].clone();                                          // the [CLS] position (bge, arctic)
            double n = 0;
            for (float x : v) n += x * x;
            float inv = (float) (1 / Math.sqrt(Math.max(n, 1e-12)));
            for (int k = 0; k < v.length; k++) v[k] *= inv;
            return v;
        } finally {
            if (result instanceof AutoCloseable c) c.close();
            for (Object o : in.values()) if (o instanceof AutoCloseable c) c.close();
        }
    }
}
