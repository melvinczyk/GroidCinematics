package com.groid.cinematics.lore.helvar.wisp;

import com.groid.cinematics.lore.helvar.wisp.WispTalk.Intent;
import com.groid.cinematics.lore.helvar.wisp.WispTalk.Parse;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * What a sentence the phrasebook does not cover is most like. The phrasebook ({@link WispTalk}) stays the authority: this is only asked about a sentence it
 * could not read, or read weakly as something that would act. With the model set up ({@code /wisp brain setup}, see {@link WispEmbedder}) every phrase the
 * Wisp knows is a point in meaning space and a new sentence takes the intent of its nearest phrases; without it, {@link WispBayes} guesses from the words.
 * The model runs on a thread of its own: {@link #prepare} works out the guess before the message reaches the server thread, so play never waits on it.
 */
public final class WispSense {
    private WispSense() {}

    /** {@code like}: the known phrase it is nearest to (model only). {@code model}: from the model (its {@code score} is a similarity) rather than naive Bayes. */
    public record Guess(Intent intent, double score, String like, boolean model) {}

    /** Similarity from which the model's reading is acted on, and from which it is offered as a question. */
    static final double ACT = 0.90, ASK = 0.80;
    /** Similarity from which the model's different reading of a weak action is asked about before acting. */
    static final double DOUBT_SIM = 0.90;
    /** Naive Bayes is only ever a question, and only this sure. */
    static final double BAYES_ASK = 0.98;
    /** A parse at least this strong is never second-guessed; one under {@code DOUBT} that would act is checked with the model; one under {@code BARELY} is as good as unknown. */
    static final double FIRM = 2.6, DOUBT = 2.2, BARELY = 1.5;

    private static final org.apache.logging.log4j.Logger LOG = org.apache.logging.log4j.LogManager.getLogger("groidcinematics");
    private static final ExecutorService WORK = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "groid-wisp-sense");
        t.setDaemon(true);
        t.setPriority(Thread.MIN_PRIORITY + 1);
        return t;
    });
    private static volatile WispEmbedder model;
    private static volatile String[] texts;
    private static volatile Intent[] labels;
    private static volatile float[][] points;
    private static volatile String state = "not set up";
    private static Map<String, Intent> examples;
    /** A written Q&A question (as normalised) -> the pool it belongs to. */
    private static final Map<String, String> POOLS = new java.util.HashMap<>();
    /** A known phrase (as normalised) -> the slot it means (a gift, chat or tally, or the one written beside it in {@link #EXAMPLES}). */
    private static final Map<String, String> SLOTS = new java.util.HashMap<>();
    static final String EXAMPLES = "/assets/groidcinematics/wisp_brain_examples.txt";
    /** How near a written question a sentence must be for its pool to answer it. */
    static final double QA = 0.86;
    private static final Map<String, Guess> RECENT = Collections.synchronizedMap(new LinkedHashMap<>(64, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Guess> e) {
            return size() > 64;
        }
    });

    static File dir() {
        return new File(net.minecraftforge.fml.loading.FMLPaths.CONFIGDIR.get().toFile(), "groidcinematics_brain");
    }

    public static boolean ready() {
        return points != null;
    }

    public static String status() {
        return state;
    }

    /**
     * Every phrase it knows, with its intent, values put to one stand-in ("turn violet" and "turn red" are both "turn blue") so each shape is there once. A phrase
     * is labelled the way the phrasebook itself reads it (the same words written under two intents go to the one that owns them), so the two never disagree on it.
     */
    static synchronized Map<String, Intent> examples() {
        if (examples != null) return examples;
        Map<String, Intent> out = new LinkedHashMap<>();
        for (var e : WispTalk.examples()) {
            String norm = normal(e.getValue());
            if (norm.isEmpty() || out.containsKey(norm)) continue;
            Intent own = WispTalk.parse(norm).intent();
            out.put(norm, own == Intent.UNKNOWN ? e.getKey() : own);
        }
        // the gift, chat and tally tables ("gills", "do you dream", "how long have i played"), which are not cues; not the place and lore tables, bare names that
        // would pull any sentence naming them
        for (var t : List.of(Map.entry(Intent.GIFT, WispTalk.GIFTS), Map.entry(Intent.CHAT, WispTalk.CHATS), Map.entry(Intent.TALLY, WispTalk.TALLIES)))
            for (var e : t.getValue().entrySet()) {
                String norm = normal(e.getKey());
                if (!norm.isEmpty() && out.putIfAbsent(norm, t.getKey()) == null) SLOTS.put(norm, e.getValue());
            }
        // whole sentences written for it (wisp_brain_examples.txt): how players word what the phrasebook holds as short cues, and the tables' intents
        try (var in = WispSense.class.getResourceAsStream(EXAMPLES)) {
            if (in != null) for (String line : new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8).split("\n")) {
                String[] f = line.trim().split("\\|", 3);
                if (line.startsWith("#") || f.length < 3) continue;
                try {
                    String norm = normal(f[2]);
                    if (!norm.isEmpty() && out.putIfAbsent(norm, Intent.valueOf(f[0])) == null && !f[1].isEmpty()) SLOTS.put(norm, f[1]);
                } catch (IllegalArgumentException ignored) {                // an intent that no longer exists
                }
            }
        } catch (java.io.IOException ignored) {
        }
        // the Q&A's questions, as UNKNOWN: a sentence nearest one of them is a question for WispQA to answer (from that question's own pool)
        WispQA.questions();
        for (int i = 0; i < WispQA.WRITTEN.size(); i++) {
            String q = normal(WispQA.WRITTEN.get(i));
            if (out.putIfAbsent(q, Intent.UNKNOWN) == null) POOLS.put(q, WispQA.WRITTEN_POOL.get(i));
        }
        // what feelings sound like (WispAffect): "you're the reason I keep playing" is love, whatever its words
        for (String[] f : WispAffect.PROTOTYPES) out.putIfAbsent(normal(f[1]), Intent.FEEL);
        return examples = out;
    }

    static String normal(String phrase) {
        StringBuilder b = new StringBuilder();
        for (String w : phrase.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9' ]", " ").trim().split("\\s+")) {
            if (w.isEmpty() || WispTalk.isName(w) || w.equals("please") || w.equals("pls")) continue;         // its name says who it is for, not what is meant
            b.append(b.length() == 0 ? "" : " ").append(WispColor.word(w) != null || WispColor.other(w) ? "blue" : w.matches("\\d+") ? "5" : w);
        }
        return b.toString();
    }

    /** At server start, and after setup: learns the phrasebook (naive Bayes always; the model too, if it is there) on its own thread. */
    public static void start() {
        if (!ready()) state = "starting...";
        WORK.submit(() -> {
            try {
                WispBayes.train();                                           // now, not on the first sentence it does not know
                if (!com.groid.cinematics.CineConfig.WISP_BRAIN.get()) {
                    state = "off (wispBrain=false)";
                    return;
                }
                File dir = dir();
                if (!WispEmbedder.present(dir)) {
                    state = "not set up (an operator can run /wisp brain setup)";
                    return;
                }
                String[] why = {""};
                WispEmbedder m = model != null ? model : WispEmbedder.load(dir, why);
                if (m == null) {
                    state = "did not load: " + why[0];
                    LOG.warn("The Wisp's brain did not load: {}", why[0]);
                    return;
                }
                model = m;
                index(m, dir);
            } catch (Throwable t) {
                state = "failed: " + t;
                LOG.warn("The Wisp's brain failed to start", t);
            }
        });
    }

    /** Every known phrase as a point: read from the cache beside the model when it is for this phrasebook and model, else worked out (a minute or two) and saved. */
    private static void index(WispEmbedder m, File dir) throws Exception {
        Map<String, Intent> ex = examples();
        String[] t = ex.keySet().toArray(new String[0]);
        Intent[] l = ex.values().toArray(new Intent[0]);
        int key = java.util.Arrays.hashCode(t) * 31 + java.util.Arrays.hashCode(java.util.Arrays.stream(l).map(Enum::name).toArray()) * 17 + Long.hashCode(new File(dir, "model.onnx").length()) + (new File(dir, "brain.properties").isFile() ? (int) new File(dir, "brain.properties").length() * 7919 : 0);      // names: an enum's own hash differs every run
        File cache = new File(dir, "index-" + Integer.toHexString(key) + ".bin");
        float[][] p = null;
        if (cache.isFile()) try (DataInputStream in = new DataInputStream(new java.io.BufferedInputStream(Files.newInputStream(cache.toPath())))) {
            int n = in.readInt(), d = in.readInt();
            if (n == t.length) {
                p = new float[n][d];
                for (float[] row : p) for (int k = 0; k < d; k++) row[k] = in.readFloat();
            }
        } catch (java.io.IOException e) {
            p = null;
        }
        if (p == null) {
            state = "learning " + t.length + " phrases...";
            LOG.info("The Wisp's brain is learning {} phrases (once; it is saved for next time).", t.length);
            long t0 = System.nanoTime();
            p = new float[t.length][];
            for (int i = 0; i < t.length; i++) {
                p[i] = m.embed(t[i]);
                if (i % 1000 == 999) state = "learning phrases: " + (i + 1) + " of " + t.length + "...";
            }
            File[] old = dir.listFiles((d, name) -> name.startsWith("index-") && name.endsWith(".bin"));
            if (old != null) for (File f : old) f.delete();
            try (DataOutputStream out = new DataOutputStream(new java.io.BufferedOutputStream(Files.newOutputStream(cache.toPath())))) {
                out.writeInt(p.length);
                out.writeInt(p[0].length);
                for (float[] row : p) for (float x : row) out.writeFloat(x);
            }
            LOG.info("The Wisp's brain learnt them in {} s.", (System.nanoTime() - t0) / 1_000_000_000L);
        }
        texts = t;
        labels = l;
        points = p;
        RECENT.clear();
        state = "ready (" + t.length + " phrases)";
        LOG.info("The Wisp's brain is ready ({} phrases).", t.length);
    }

    /** Could this message need a guess: the phrasebook cannot read it, or reads it only weakly? */
    static boolean unsure(String text, Parse p) {
        return p.intent() == Intent.UNKNOWN || p.score() < FIRM || WispTalk.loose(text, p.intent());
    }

    /** How alike a sentence must be to a known phrase for the brain to overrule a reading that rests on a loose cue ({@link WispTalk#loose}). */
    static final double SURE = 0.93;

    /** Is the brain's doubt about this reading strong enough to stand in for it (acted on or asked about, as for an unread sentence)? */
    static boolean overrules(String text, Parse p, Guess doubt) {
        return doubt != null && (p.score() < BARELY || doubt.score() >= SURE && WispTalk.loose(text, p.intent()));
    }

    /** Runs {@code then} once the model's guess for {@code text} is ready (straight away if there is no model, or the phrasebook is sure of it). */
    public static void prepare(String text, Runnable then) {
        if (!ready() || !unsure(text, WispTalk.parse(text)) || RECENT.containsKey(text)) {
            then.run();
            return;
        }
        WORK.submit(() -> {
            try {
                RECENT.put(text, nearest(text));
            } catch (Throwable ignored) {
            }
            then.run();
        });
    }

    /** The guess for a message: the model's (worked out by {@link #prepare}) if there is one, else naive Bayes's. Null if nothing is like it. */
    static Guess guess(String text) {
        Guess g = RECENT.get(text);
        return g != null ? g : WispBayes.guess(text);
    }

    /**
     * How many nearest phrases vote, and how much more a closer one counts (its likeness to this power: at 20, a phrase at 0.95 outweighs one at 0.90 almost
     * three to one). Measured over the three held-out sets at 0.48.0: k 8, power 20 gave 282 right by the model alone, against 271 for the old k 5, power 1.
     * {@code -Dwisp.k} / {@code -Dwisp.pow} to try others.
     */
    static final int K = Integer.getInteger("wisp.k", 8);
    static final double POW = Double.parseDouble(System.getProperty("wisp.pow", "20"));

    /** The model's guess: the intent of its {@link #K} nearest phrases, each counting by how alike it is ({@link #POW}); scored by the nearest phrase of that intent. */
    static Guess nearest(String text) throws Exception {
        float[][] p = points;
        if (p == null || model == null) return null;
        float[] q = model.embed(normal(text));
        int kn = K;
        int[] top = new int[kn];
        double[] sim = new double[kn];
        java.util.Arrays.fill(sim, -2);
        for (int i = 0; i < p.length; i++) {
            double d = 0;
            for (int k = 0; k < q.length; k++) d += q[k] * p[i][k];
            for (int j = 0; j < kn; j++) if (d > sim[j]) {
                System.arraycopy(sim, j, sim, j + 1, kn - 1 - j);
                System.arraycopy(top, j, top, j + 1, kn - 1 - j);
                sim[j] = d;
                top[j] = i;
                break;
            }
        }
        Map<Intent, Double> vote = new EnumMap<>(Intent.class), best = new EnumMap<>(Intent.class);
        for (int j = 0; j < kn; j++) {
            vote.merge(labels[top[j]], Math.pow(Math.max(0, sim[j]), POW), Double::sum);
            best.merge(labels[top[j]], sim[j], Math::max);
        }
        Intent win = Collections.max(vote.entrySet(), Map.Entry.comparingByValue()).getKey();
        String like = null;
        for (int j = 0; j < kn && like == null; j++) if (labels[top[j]] == win) like = texts[top[j]];
        return new Guess(win, best.get(win), like, true);
    }

    /** The Q&A pool of the written question the brain found this message nearest, if it is near enough; null otherwise (or with no brain). */
    static String pool(String text) {
        Guess g = text == null ? null : RECENT.get(text);
        if (g == null || !g.model() || g.intent() != Intent.UNKNOWN || g.score() < QA || g.like() == null) return null;
        return POOLS.get(g.like());
    }

    /**
     * The slot of a brain reading: the one its own words name ({@link WispTalk#slotFor}), else the one of the known phrase it was found nearest ({@code like}, or
     * the brain's guess for {@code text} when null): "i keep running out of air" names no gift, but is nearest "im running out of air", which is breathing.
     */
    static String slot(Intent i, String text, String like) {
        String s = WispTalk.slotFor(i, text);
        if (!s.isEmpty()) return s;
        if (like == null) {
            Guess g = RECENT.get(text);
            like = g != null && g.model() && g.intent() == i ? g.like() : null;
        }
        return like == null ? "" : SLOTS.getOrDefault(like, "");
    }

    /** Intents it never acts on from a guess alone, only asks about: they send it away, change settings or move the player's things. */
    static boolean drastic(Intent i) {
        return switch (i) {
            case NEVER, GO_AWAY, SILENCE, GOODBYE, STASH, UNDO, WAYPOINT_SET, WAYPOINT_FORGET, PAUSE, RESUME, INSULT, SORRY, FETCH, GIFT, COOLDOWN -> true;
            default -> false;
        };
    }

    /** Intents that do something, so a weak reading of one is worth checking against the model before acting. */
    static boolean acts(Intent i) {
        return drastic(i) || i == Intent.COLOR || i == Intent.COME || i == Intent.STAY || i == Intent.STOP;
    }

    /**
     * A sentence the phrasebook could not read: {@code act} the model's reading when it is close to something known and not drastic, {@code ask} about it when
     * it is near, nothing otherwise. A bare word or two is not enough to go on.
     */
    record Verdict(Guess guess, boolean act) {}

    static Verdict unknown(String text) {
        Guess g = guess(text);
        if (g == null || g.intent() == Intent.UNKNOWN || WispTalk.tokens(text).size() < 2) return null;
        if (!g.model()) return g.score() >= BAYES_ASK ? new Verdict(g, false) : null;
        if (g.score() >= ACT && !drastic(g.intent()) || g.intent() == Intent.FEEL && g.score() >= ASK) return new Verdict(g, true);       // a feeling is only answered, never acted on: no harm in a guess
        return g.score() >= ASK ? new Verdict(g, false) : null;
    }

    /** A weak reading of something that acts, which the model reads, surely, as something else (and not as a near relation of it): worth asking about first. */
    static Guess doubt(String text, Parse p) {
        if (p.intent() == Intent.UNKNOWN) return null;
        Guess g = RECENT.get(text);                                         // the model only: naive Bayes is not sure enough of anything to overrule a cue
        if (g == null || g.intent() == p.intent() || WispTalk.kin(g.intent(), p.intent())) return null;
        if (g.intent() != Intent.UNKNOWN && g.score() >= SURE && WispTalk.loose(text, p.intent())) return g;     // a short cue in a longer sentence, against a sure brain
        if (p.score() >= FIRM) return null;
        if (p.score() < BARELY) return g.score() >= ACT ? g : null;
        return acts(p.intent()) && p.score() < DOUBT && g.score() >= DOUBT_SIM ? g : null;
    }

    /**
     * {@code java WispSense <model dir> <cases file>...}: how the phrasebook, the model alone, and the two together (as the Wisp uses them) read each sentence
     * of a {@code INTENT<TAB>sentence} file. The way to set {@link #ACT} and {@link #ASK}.
     */
    public static void main(String[] a) throws Exception {
        File dir = new File(a[0]);
        String[] why = {""};
        WispEmbedder m = WispEmbedder.load(dir, why);
        if (m == null) throw new IllegalStateException(why[0]);
        model = m;
        index(m, dir);
        for (int f = 1; f < a.length; f++) {
            int n = 0, parsed = 0, near = 0, right = 0, wrong = 0, asked = 0, askedRight = 0;
            for (String line : Files.readAllLines(new File(a[f]).toPath())) {
                if (line.isBlank() || line.startsWith("#") || !line.contains("\t")) continue;
                String[] c = line.split("\t", 2);
                String want = c[0].split("/")[0];
                Parse p = WispContext.resolve(new WispContext.Frame(), c[1], WispTalk.parse(c[1]), 0).parse();     // as in play, a colour said to it is already COLOR
                Guess g = nearest(c[1]);
                RECENT.put(c[1], g);
                n++;
                if (p.intent().name().equals(want)) parsed++;
                if (g != null && g.intent().name().equals(want)) near++;
                // as the Wisp does it: the parse, unless it is UNKNOWN (the model acts or asks) or a weak action the model doubts (it asks)
                String did;
                boolean ask = false;
                Guess d = doubt(c[1], p);
                if (p.intent() == Intent.UNKNOWN || overrules(c[1], p, d)) {
                    Verdict v = unknown(c[1]);
                    did = v == null ? p.intent().name() : v.guess().intent().name();
                    ask = v != null && !v.act();
                } else if (d != null) {
                    did = d.intent().name();
                    ask = true;
                } else did = p.intent().name();
                boolean ok = did.equals(want);
                if (ask) {
                    asked++;
                    if (ok) askedRight++;
                } else if (ok) right++;
                else if (!did.equals("UNKNOWN")) wrong++;
                if (!ok || ask) System.out.printf("%-9s parse=%-9s(%.1f) model=%-9s %.3f  -> %s%-9s %s   [%s]%n", want, p.intent(), p.score(), g == null ? "-" : g.intent(), g == null ? 0 : g.score(), ask ? "ASK " : "    ", did, c[1], g == null ? "" : g.like());
            }
            System.out.printf("%s: %d sentences. phrasebook alone %d; model alone %d. Together: %d acted on rightly, %d acted on wrongly, %d asked about (%d of them rightly), %d left unknown%n%n",
                    a[f], n, parsed, near, right, wrong, asked, askedRight, n - right - wrong - asked);
        }
        System.exit(0);
    }
}
