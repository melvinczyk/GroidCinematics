package com.groid.cinematics.lore.helvar.wisp;

import com.groid.cinematics.lore.helvar.wisp.WispTalk.Intent;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

/**
 * A guess at what a sentence the phrasebook does not cover is like, with nothing to download: naive Bayes over words, word pairs and three-letter pieces
 * (so a misspelling still shares most of its pieces), learnt in a fraction of a second from the phrasebook itself. Its confidence is not to be trusted (naive
 * Bayes is sure of everything), so the Wisp only ever asks "did you mean...?" on its say-so, never acts. {@link WispSense} uses the model instead once there is one.
 */
final class WispBayes {
    private WispBayes() {}

    private static final Map<Intent, Map<String, Integer>> COUNT = new EnumMap<>(Intent.class);
    private static final Map<Intent, Integer> TOTAL = new EnumMap<>(Intent.class), DOCS = new EnumMap<>(Intent.class);
    private static final java.util.Set<String> VOCAB = new java.util.HashSet<>();
    private static int docs;
    private static volatile boolean trained;

    static List<String> features(String text) {
        List<String> w = WispTalk.match(WispTalk.tokens(text)), f = new ArrayList<>();
        String prev = null;
        for (String x : w) {
            if (WispColor.word(x) != null || WispColor.other(x)) x = "<colour>";            // values are not evidence of the request: "turn violet" is "turn blue"
            else if (x.matches("\\d+")) x = "<n>";
            f.add("w:" + x);
            if (prev != null) f.add("b:" + prev + "_" + x);
            prev = x;
            String p = "#" + x + "#";
            for (int k = 0; k + 3 <= p.length(); k++) f.add("c:" + p.substring(k, k + 3));
        }
        return f;
    }

    /** Learns the phrasebook; {@link WispSense#start} does it off the server thread at start. */
    static synchronized void train() {
        if (trained) return;
        for (var e : WispSense.examples().entrySet()) {
            Intent in = e.getValue();
            if (in == Intent.UNKNOWN) continue;                               // Q&A questions: WispQA's to answer
            docs++;
            DOCS.merge(in, 1, Integer::sum);
            Map<String, Integer> c = COUNT.computeIfAbsent(in, k -> new HashMap<>());
            for (String f : new LinkedHashSet<>(features(e.getKey()))) {       // a feature counts once per phrase
                c.merge(f, 1, Integer::sum);
                TOTAL.merge(in, 1, Integer::sum);
                VOCAB.add(f);
            }
        }
        trained = true;
    }

    /** The intent it is most like and how sure naive Bayes is (0..1, overconfident), or null for a sentence with nothing it has seen. */
    static WispSense.Guess guess(String text) {
        if (!trained) return null;                                          // still learning: no guess rather than a pause
        List<String> f = new ArrayList<>();
        for (String x : new LinkedHashSet<>(features(text))) if (VOCAB.contains(x)) f.add(x);
        if (f.isEmpty() || docs == 0) return null;
        double v = VOCAB.size(), max = Double.NEGATIVE_INFINITY;
        Map<Intent, Double> lp = new EnumMap<>(Intent.class);
        for (Intent in : COUNT.keySet()) {
            double s = Math.log(0.5 + 0.5 * DOCS.get(in) / (double) docs);         // a flattened prior: PAUSE has two thousand phrases and HELLO forty, which is authoring, not how often they are said
            Map<String, Integer> c = COUNT.get(in);
            double tot = TOTAL.get(in);
            for (String x : f) s += Math.log((c.getOrDefault(x, 0) + 0.1) / (tot + 0.1 * v));
            lp.put(in, s);
            max = Math.max(max, s);
        }
        double z = 0;
        Intent best = null;
        for (var e : lp.entrySet()) {
            z += Math.exp(e.getValue() - max);
            if (e.getValue() == max) best = e.getKey();
        }
        return new WispSense.Guess(best, 1.0 / z, "", false);
    }
}
