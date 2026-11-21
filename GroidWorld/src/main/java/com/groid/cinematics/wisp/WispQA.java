package com.groid.cinematics.wisp;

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

    static final String[] FILES = {"wisp_qa_self.txt", "wisp_qa_world.txt", "wisp_qa_lore.txt", "wisp_qa_chat.txt", "wisp_qa_features.txt", "wisp_qa_pack.txt", "wisp_qa_talk.txt", "wisp_qa_more.txt", "wisp_qa_relics.txt", "wisp_qa_pack2.txt", "wisp_qa_broad.txt", "wisp_qa_modded.txt", "wisp_qa_battle.txt"};
    private static final List<Ask> ASKS = new ArrayList<>();
    /** The questions as written in the files (not the generic forms made from them): what the brain learns a question sounds like. */
    static final List<String> WRITTEN = new ArrayList<>(), WRITTEN_POOL = new ArrayList<>();
    private static final Map<String, List<Ask>> BY_WORD = new HashMap<>();
    private static final Map<String, Integer> DF = new HashMap<>();
    private static final Map<Character, List<String>> VOCAB = new HashMap<>();
    private static final Random RNG = new Random();
    private static final Map<Pool, Integer> LAST = new HashMap<>();
    private static final Map<String, Pool> POOLS = new HashMap<>();
    private static int pools;

    private WispQA() {}

    /** Ways to ask about a thing by name, whatever the topic: expanded at load for every pool's own key words, so the files do not have to spell each one out. */
    private static final String[] ABOUT = {"what is the deal with {k}", "whats the deal with {k}", "whats the story with {k}", "what is the story with {k}", "whats up with {k}", "what is up with {k}", "tell me about {k}", "tell me more about {k}",
            "what do you know about {k}", "what can you tell me about {k}", "explain {k}", "explain {k} to me", "give me the lore on {k}", "any info on {k}", "info on {k}", "lore on {k}", "what about {k}", "so what is {k}", "so who is {k}", "what exactly is {k}",
            "who exactly is {k}", "whats {k} all about", "what is {k} all about", "{k} what is it", "{k} who is that", "{k} explain", "can you explain {k}", "what should i know about {k}", "do you know anything about {k}", "have you heard of {k}",
            "what is {k} about", "why does {k} matter", "is {k} dangerous", "how dangerous is {k}", "what is {k} like", "what are {k}", "who are {k}", "whats {k}", "who is {k}", "what is {k}", "hows {k}", "thoughts on {k}", "your thoughts on {k}", "what do you think of {k}",
            "what do you think about {k}", "do you like {k}", "are you afraid of {k}", "is {k} bad", "is {k} evil", "is {k} strong", "how strong is {k}", "where is {k}", "where can i find {k}"};

    /** The pool that is about a thing: key word -> its pool. */
    private static final Map<String, Pool> OWNER = new HashMap<>();
    private static final Map<String, Ask> OWNER_ASK = new HashMap<>();
    private static final java.util.Set<String> STRONG = new java.util.HashSet<>();                  // subjects a pool is named for

    private static boolean overview(String id) {
        return id.startsWith("who_is_") || id.startsWith("what_is_") || id.startsWith("what_are_") || id.startsWith("who_are_") || id.startsWith("the_") || id.startsWith("feat_what");
    }

    /**
     * Every pool's subject words (the ones most of its questions share and few others use: "azazel", "titan", "ledger") each get the generic ways of asking about a thing, but only
     * for the ONE pool that is about it (an overview such as who_is_azazel rather than beat_azazel), so "what is the deal with X" lands on the answer to "who is X".
     */
    private static void synthesize() {
        Map<Pool, List<Ask>> by = new java.util.LinkedHashMap<>();      // file order: a Pool hashes its arrays by identity, so a HashMap broke score ties differently each run
        Map<String, Integer> df = new HashMap<>();
        for (Ask a : ASKS) {
            by.computeIfAbsent(a.pool, k -> new ArrayList<>()).add(a);
            for (String w : new java.util.HashSet<>(java.util.Arrays.asList(a.words))) df.merge(w, 1, Integer::sum);
        }
        Map<String, Double> best = new HashMap<>();
        for (var e : by.entrySet()) {
            Map<String, Integer> in = new HashMap<>();
            for (Ask a : e.getValue()) for (String w : new java.util.HashSet<>(java.util.Arrays.asList(a.words))) in.merge(w, 1, Integer::sum);
            int n = e.getValue().size();
            for (var w : in.entrySet()) {
                String k = w.getKey();
                boolean named = overview(e.getKey().id) && e.getKey().id.contains(k);                    // who_is_helvar owns "helvar" however many questions mention him
                if (k.length() < 4 || w.getValue() < Math.max(2, (int) Math.ceil(n * 0.4)) || df.getOrDefault(k, 0) > 60 && !named || STOP_KEYS.contains(k)) continue;
                double score = w.getValue() + (overview(e.getKey().id) ? 100 : 0) + (e.getKey().id.contains(k) ? 50 : 0) - e.getKey().id.length() * 0.01;
                if (score > best.getOrDefault(k, -1.0)) {
                    best.put(k, score);
                    OWNER.put(k, e.getKey());
                }
            }
        }
        for (Pool pl : by.keySet())                                                  // a pool named for its subject owns it: who_is_helvar -> "helvar", the_titans -> "titan"
            if (overview(pl.id))
                for (String part : pl.id.split("_")) {
                    List<String> m = WispTalk.match(WispTalk.tokens(part));
                    if (m.size() != 1 || m.get(0).length() < 4 || STOP_KEYS.contains(m.get(0)) || java.util.Set.of("what", "whos", "title", "those", "these", "origin").contains(m.get(0))) continue;
                    double sc = 200 - pl.id.length() * 0.01;
                    if (sc > best.getOrDefault(m.get(0), -1.0)) {
                        best.put(m.get(0), sc);
                        OWNER.put(m.get(0), pl);
                        STRONG.add(m.get(0));
                    }
                }
        List<Ask> add = new ArrayList<>();
        for (var o : OWNER.entrySet())
            for (String t : ABOUT) {
                List<String> w = WispTalk.match(WispTalk.tokens(t.replace("{k}", o.getKey())));
                if (w.isEmpty()) continue;
                Ask a = new Ask(o.getValue(), w.toArray(new String[0]), 0);
                add.add(a);
                OWNER_ASK.putIfAbsent(o.getKey(), a);
            }
        ASKS.addAll(add);
    }

    private static final java.util.Set<String> STOP_KEYS = java.util.Set.of("about", "know", "tell", "think", "make", "have", "does", "that", "this", "with", "what", "when", "where", "which", "there", "their", "them", "your", "mean", "work", "like", "want", "need", "help", "good", "love");

    static {
        for (String f : FILES) load("/assets/groidcinematics/qa/" + f);
        synthesize();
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
            WRITTEN.add(q);
            WRITTEN_POOL.add(id);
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

    /** The words the pool files are about (names, places, bosses): what speech-to-text most often gets wrong, so the Wisp listens for them by sound. */
    static java.util.Set<String> subjects() {
        return new java.util.TreeSet<>(OWNER.keySet());
    }

    /** How well this text matches a question it knows (0..1). */
    public static double confidence(String text) {
        return best(text).score();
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
            saidMass += k != null ? idf(k) : 0.4;                        // a word no question uses ("deal", "even", "problem") says little: it must not sink an otherwise exact match
        }
        Map<Ask, Double> shared = new java.util.LinkedHashMap<>();     // insertion order: a tie goes to the same question every run
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (String k : mapped) {
            if (k == null || !seen.add(k)) continue;
            List<Ask> list = BY_WORD.get(k);
            if (list != null) for (Ask a : list) shared.merge(a, idf(k), Double::sum);
        }
        String key = null;                                                       // the most telling word they used: a question that does not share it is about something else
        double keyIdf = 0;
        for (String k : mapped) if (k != null && OWNER.containsKey(k) && idf(k) + (STRONG.contains(k) ? 100 : 0) > keyIdf) {
            keyIdf = idf(k) + (STRONG.contains(k) ? 100 : 0);
            key = k;
        }
        boolean needKey = key != null;
        java.util.Set<String> saidSet = new java.util.HashSet<>(mapped);
        Ask top = null;
        double topScore = 0;
        for (var e : shared.entrySet()) {
            Ask a = e.getKey();
            double mass = 0;
            boolean hasKey = !needKey, elsewhere = false;
            for (String w : a.words) {
                mass += idf(w);
                hasKey |= w.equals(key);
                elsewhere |= OWNER.containsKey(w) && !saidSet.contains(w);          // the question names a subject they did not ("...about helvar" is not "...about me")
            }
            double score = 2 * e.getValue() / (saidMass + mass) * (hasKey ? 1.0 : 0.45) * (elsewhere ? 0.5 : 1.0);
            if (score > topScore) {
                topScore = score;
                top = a;
            }
        }
        int unknown = 0;
        for (int i = 0; i < mapped.size(); i++) if (mapped.get(i) == null && said.get(i).length() >= 4) unknown++;
        if (needKey && OWNER_ASK.containsKey(key) && topScore < 0.6) return new Hit(OWNER.get(key).id, 0.62, OWNER_ASK.get(key));     // it names a subject we know and asks something we have no answer for: what we know of the subject
        if (unknown > 0 && !needKey) topScore *= 0.6;                           // a content word we have never seen and no subject to hang on: do not guess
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
