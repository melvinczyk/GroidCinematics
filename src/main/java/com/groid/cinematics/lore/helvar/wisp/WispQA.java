package com.groid.cinematics.lore.helvar.wisp;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Open questions and the Wisp's answers ("how can you talk?", "aren't you evil?", "what's up with the other wisps?"), loaded from
 * {@code assets/groidcinematics/qa/wisp_qa_*.txt}. One <em>pool</em> is a topic: several ways to ask it ({@code ?}) sharing a few answers by temper
 * ({@code s:} sarcastic, {@code n:} neutral, {@code k:} warm), so a thousand questions cost a few hundred answers and a few tens of KB (a jar compresses the text further).
 * A question is matched by the words it shares with a known one, weighted by rarity ("evil" counts for more than "you"), typos allowed. Pure text, no Minecraft.
 */
public final class WispQA {
    private record Pool(String id, String[] n, String[] s, String[] k) {}

    private record Ask(Pool pool, String[] words, double mass) {}

    private static final String[] FILES = {"wisp_qa_self.txt", "wisp_qa_world.txt", "wisp_qa_lore.txt", "wisp_qa_chat.txt", "wisp_qa_features.txt"};
    private static final List<Ask> ASKS = new ArrayList<>();
    private static final Map<String, List<Ask>> BY_WORD = new HashMap<>();
    private static final Map<String, Integer> DF = new HashMap<>();
    private static final Map<Character, List<String>> VOCAB = new HashMap<>();
    private static final Random RNG = new Random();
    private static final Map<Pool, Integer> LAST = new HashMap<>();
    private static final Map<String, Pool> POOLS = new HashMap<>();
    private static int pools;

    private WispQA() {}

    static {
        for (String f : FILES) load("/assets/groidcinematics/qa/" + f);
        for (Ask a : ASKS) for (String w : a.words) BY_WORD.computeIfAbsent(w, k -> new ArrayList<>()).add(a);
        for (String w : BY_WORD.keySet()) VOCAB.computeIfAbsent(w.charAt(0), k -> new ArrayList<>()).add(w);
    }

    private static void load(String file) {
        try (InputStream in = WispQA.class.getResourceAsStream(file)) {
            if (in == null) return;
            BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            String id = null;
            List<String> qs = new ArrayList<>(), n = new ArrayList<>(), s = new ArrayList<>(), k = new ArrayList<>();
            for (String line = ""; line != null; line = r.readLine()) {
                boolean end = line.startsWith("=");
                if (end) {
                    flush(id, qs, n, s, k);
                    id = line.substring(1).trim();
                    qs.clear();
                    n.clear();
                    s.clear();
                    k.clear();
                } else if (line.startsWith("?")) qs.add(line.substring(1).trim());
                else if (line.startsWith("n:")) n.add(line.substring(2).trim());
                else if (line.startsWith("s:")) s.add(line.substring(2).trim());
                else if (line.startsWith("k:")) k.add(line.substring(2).trim());
            }
            flush(id, qs, n, s, k);
        } catch (java.io.IOException ignored) {
        }
    }

    private static void flush(String id, List<String> qs, List<String> n, List<String> s, List<String> k) {
        if (id == null || qs.isEmpty() || n.isEmpty() && s.isEmpty() && k.isEmpty()) return;
        if (n.isEmpty()) n.addAll(!k.isEmpty() ? k : s);
        Pool pool = new Pool(id, n.toArray(new String[0]), s.toArray(new String[0]), k.toArray(new String[0]));
        pools++;
        POOLS.put(id, pool);
        for (String q : qs) {
            List<String> w = WispTalk.match(WispTalk.tokens(q));
            if (w.isEmpty()) continue;
            Ask a = new Ask(pool, w.toArray(new String[0]), 0);
            ASKS.add(a);
            for (String x : new java.util.HashSet<>(w)) DF.merge(x, 1, Integer::sum);
        }
    }

    public static int questions() {
        return ASKS.size();
    }

    public static int pools() {
        return pools;
    }

    /** An answer from a named pool (for lines it volunteers rather than answers), by temper like {@link #answer}; null if there is no such pool. */
    public static String line(String poolId, int temper) {
        Pool p = POOLS.get(poolId);
        if (p == null) return null;
        String[] pick = temper < 0 && p.s.length > 0 ? p.s : temper > 0 && p.k.length > 0 && RNG.nextBoolean() ? p.k : p.n;
        return pick[RNG.nextInt(pick.length)];
    }

    private static double idf(String w) {
        return Math.log(1.0 + (ASKS.size() + 1.0) / (1.0 + DF.getOrDefault(w, 0)));
    }

    /** The known word a said word means (itself, or a near miss of a longer one), or null if it is not a word any question uses. */
    private static String known(String w) {
        if (DF.containsKey(w)) return w;
        List<String> v = VOCAB.get(w.charAt(0));
        if (v == null) return null;
        for (String x : v) if (WispTalk.same(w, x)) return x;
        return null;
    }

    record Hit(String pool, double score, Ask ask) {}

    /** The best-matching known question and how well it matches (0..1); score 0 if nothing is close. */
    static Hit best(String text) {
        List<String> said = WispTalk.match(WispTalk.tokens(text));
        if (said.isEmpty() || ASKS.isEmpty()) return new Hit(null, 0, null);
        List<String> mapped = new ArrayList<>();
        double saidMass = 0;
        for (String w : said) {
            String k = known(w);
            mapped.add(k);
            saidMass += idf(k != null ? k : w);
        }
        Map<Ask, Double> shared = new HashMap<>();
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (String k : mapped) {
            if (k == null || !seen.add(k)) continue;
            List<Ask> list = BY_WORD.get(k);
            if (list != null) for (Ask a : list) shared.merge(a, idf(k), Double::sum);
        }
        Ask top = null;
        double topScore = 0;
        for (var e : shared.entrySet()) {
            Ask a = e.getKey();
            double mass = 0;
            for (String w : a.words) mass += idf(w);
            double score = 2 * e.getValue() / (saidMass + mass);
            if (score > topScore) {
                topScore = score;
                top = a;
            }
        }
        return new Hit(top == null ? null : top.pool.id, topScore, top);
    }

    /**
     * An answer for this question if it matches one well enough ({@code min}, 0..1: about 0.5 is "the same words, a few more", 0.8 "nearly identical"), else null.
     * {@code temper}: below 0 sarcastic, above 0 warm, 0 neutral; sarcasm or warmth is only leaned on, not forced, so it still varies.
     */
    public static String answer(String text, int temper, double min) {
        Hit h = best(text);
        if (h.ask == null || h.score < min) return null;
        Pool p = h.ask.pool;
        String[] pick = p.n;
        double roll = RNG.nextDouble();
        if (temper < 0 && p.s.length > 0 && roll < 0.8) pick = p.s;
        else if (temper > 0 && p.k.length > 0 && roll < 0.6) pick = p.k;
        else if (temper == 0 && p.s.length > 0 && roll < 0.15) pick = p.s;
        int i = RNG.nextInt(pick.length), last = LAST.getOrDefault(p, -1);
        if (pick == p.n && i == last && pick.length > 1) i = (i + 1) % pick.length;
        if (pick == p.n) LAST.put(p, i);
        return pick[i];
    }

    /** {@code WispQA "question" ...}: what each would match and its score. */
    public static void main(String[] args) {
        System.out.println(ASKS.size() + " questions in " + pools + " pools");
        for (String a : args) {
            Hit h = best(a);
            System.out.println(a + "  ->  " + h.pool + " (" + String.format("%.2f", h.score) + ")" + (h.ask == null ? "" : "  e.g. " + answer(a, 0, 0)));
        }
    }
}
