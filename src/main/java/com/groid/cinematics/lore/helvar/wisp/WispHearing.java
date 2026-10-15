package com.groid.cinematics.lore.helvar.wisp;

import java.util.List;

/**
 * Speech-to-text gives several readings of what was said, and a small model often hears "wisp" as "with" and "azazel" as "as as l". The Wisp picks the reading that makes
 * most sense to <em>it</em>: one that is spoken to it, parses as something it can do, or matches a question it knows, with a small nod to the recognizer's own order.
 * Pure text, no Minecraft.
 */
public final class WispHearing {
    private WispHearing() {}

    private static final java.util.Map<String, String> HEARD = new java.util.LinkedHashMap<>();
    private static final String[] NAMES = {"azazel", "helvar", "ignis", "obliterator", "leviathan", "scylla", "maledictus", "papon", "nehemoth", "cataclysm", "apotheosis", "harbinger", "enderite", "netherite", "underzealot", "quetzalcoatl", "kukulkan", "tremorzilla", "luxtructosaurus", "cornelia", "hadean", "ashlord", "sanctum", "wisp"};
    private static java.util.Map<String, String> sounds;                       // skeleton -> subject word

    static {
        try (var in = WispHearing.class.getResourceAsStream("/assets/groidcinematics/wisp_hearing.txt")) {
            if (in != null) {
                var r = new java.io.BufferedReader(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8));
                for (String l; (l = r.readLine()) != null; ) {
                    int i = l.indexOf("=>");
                    if (!l.startsWith("#") && i > 0) HEARD.put(l.substring(0, i).trim(), l.substring(i + 2).trim());
                }
            }
        } catch (java.io.IOException ignored) {
        }
    }

    /** A rough way a word sounds: s and z alike, c and k alike, "ph" as f, vowels and h/w/y after the first letter dropped, doubled letters one. */
    static String skeleton(String w) {
        String t = w.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z]", "").replace("ph", "f").replace("ck", "k").replace("wh", "w").replace("x", "ks").replace("q", "k").replace("z", "s").replace("c", "k");
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            if (i > 0 && "aeiouhwy".indexOf(c) >= 0) continue;
            if (b.length() > 0 && b.charAt(b.length() - 1) == c) continue;
            b.append(c);
        }
        return b.toString();
    }

    private static int edit(String a, String b) {
        int[] prev = new int[b.length() + 1], cur = new int[b.length() + 1];
        for (int j = 0; j <= b.length(); j++) prev[j] = j;
        for (int i = 1; i <= a.length(); i++) {
            cur[0] = i;
            for (int j = 1; j <= b.length(); j++) cur[j] = Math.min(Math.min(cur[j - 1], prev[j]) + 1, prev[j - 1] + (a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1));
            int[] t = prev;
            prev = cur;
            cur = t;
        }
        return prev[b.length()];
    }

    /**
     * Puts right what it hears wrongly: the known mishearings ({@code wisp_hearing.txt}), then any run of one to three words that sounds like a name the Wisp knows ("as as l" is
     * "azazel") and is nearly spelt like it. Both are about the pack's own words, which a general speech model has never met.
     */
    public static String correct(String text) {
        String t = " " + text.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9' ]", " ").replaceAll("\\s+", " ").trim() + " ";
        for (var e : HEARD.entrySet()) t = t.replace(" " + e.getKey() + " ", " " + e.getValue() + " ");
        if (sounds == null) {
            sounds = new java.util.HashMap<>();
            for (String w : NAMES) sounds.put(skeleton(w), w);
            for (String f : new String[]{"wisp_mobs.txt", "wisp_items.txt", "wisp_mobs_pack.txt", "wisp_items_pack.txt", "wisp_items_relics.txt"})                    // the pack's own long names: a general model has never met "nehemoth"
                try (var in = WispHearing.class.getResourceAsStream("/assets/groidcinematics/qa/" + f)) {
                    if (in == null) continue;
                    for (String l : new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8).split("\n"))
                        if (l.startsWith("~")) for (String part : l.substring(1).trim().replaceAll("^[a-z0-9_.-]*:", "").split("[_/.]")) if (part.length() >= 7 && part.matches("[a-z]+")) sounds.putIfAbsent(skeleton(part), part);
                } catch (java.io.IOException ignored) {
                }
        }
        String[] w = t.trim().split(" ");
        java.util.List<String> out = new java.util.ArrayList<>();
        for (int i = 0; i < w.length; ) {
            boolean done = false;
            for (int n = Math.min(3, w.length - i); n >= 1 && !done; n--) {
                String run = String.join("", java.util.Arrays.copyOfRange(w, i, i + n));
                String word = sounds.get(skeleton(run));
                if (word != null && !run.equals(word) && run.length() >= 4 && !(n == 1 && (WispTalk.cueWords().contains(run) || skeleton(run).charAt(0) != skeleton(word).charAt(0))) && !java.util.Arrays.asList(w).subList(i, i + n).contains(word) && edit(run, word) <= (n > 1 ? word.length() / 4 + 1 : word.length() / 3)) {
                    out.add(word);
                    i += n;
                    done = true;
                }
            }
            if (!done) out.add(w[i++]);
        }
        return String.join(" ", out);
    }

    /** How well this reading fits what the Wisp understands (0..~2). */
    /** How much sense heard words make, for Whisper's second, closer reading: {@link #fit}, or 1 for words not said to the Wisp (chatter is not worth reading twice). */
    public static double sense(String text) {
        return WispTalk.addressed(WispTalk.voiceFix(WispBattleTalk.canon(correct(text)))) ? fit(text) : 1;
    }

    static double fit(String text) {
        String fixed = WispTalk.voiceFix(WispBattleTalk.canon(correct(text)));
        double s = 0;
        WispTalk.Parse p = WispTalk.parse(fixed);
        if (p.intent() != WispTalk.Intent.UNKNOWN) s = Math.max(s, Math.min(1.0, p.score() / 3.0));
        s = Math.max(s, WispQA.confidence(fixed));
        if (WispTalk.addressed(fixed)) s += 0.35;                           // "hey wisp ...": spoken to it
        return s;
    }

    /** What a speech model writes for words it is not sure of, to the word that was said: homophones and near-sounds that distance and spelling alone cannot reach. */
    private static final java.util.Map<String, String[]> CONFUSED = new java.util.HashMap<>();

    private static void confuse(String meant, String... heard) {
        for (String h : heard) CONFUSED.merge(h, new String[]{meant}, (a, b) -> {
            String[] o = java.util.Arrays.copyOf(a, a.length + 1);
            o[a.length] = b[0];
            return o;
        });
    }

    static {
        confuse("battle", "bottle", "paddle", "cattle", "rattle", "battel", "batel", "batle", "baddle", "battled");
        confuse("mode", "mood", "moat", "mold", "mowed", "moad", "moed");
        confuse("combat", "comat", "combet", "kombat", "come bat", "calm bat");
        confuse("escort", "escourt", "ecsort", "a score", "ask for", "he's court");
        confuse("guard", "gard", "gaurd", "god", "guarded");
        confuse("mark", "mock", "march", "mart", "park", "marc", "mac", "mach");
        confuse("sort", "sword", "sport", "short", "sought", "sorted", "sore", "court", "salt", "sorting");
        confuse("stash", "stache", "slash", "stasha", "stashed", "stat", "stanch", "stass");
        confuse("heal", "hill", "heel", "hail", "hell", "healed", "feel", "peel", "he'll");
        confuse("come", "calm", "comb", "cum", "cut", "coming");
        confuse("bring", "brain", "being", "ring", "bin", "brink", "brig", "bringing");
        confuse("fetch", "fish", "fed", "fat", "etch", "catch", "fitch");
        confuse("grab", "crab", "grub", "grad", "drab", "grabs");
        confuse("chest", "just", "chess", "chase", "chats", "cheese", "jest");
        confuse("chests", "chess", "chase", "cheats", "chats");
        confuse("inventory", "inventor", "inventories", "in ventory", "in vent ory", "and ventory");
        confuse("iron", "ion", "i earn", "irony", "eye ron", "ayran");
        confuse("loot", "lute", "lit", "lewd", "lot", "loop");
        confuse("follow", "fellow", "hollow", "fallow", "swallow");
        confuse("stop", "shop", "top", "stomp", "step", "stoop");
        confuse("grave", "great", "grade", "brave", "crave", "grain", "graves");
        confuse("home", "whom", "hone", "holm", "ohm");
        confuse("bed", "bad", "bid", "bet", "bead", "bread");
        confuse("diamonds", "diamond", "diamonds's", "dime ends", "dime and");
        confuse("gold", "goal", "gould", "old");
        confuse("wood", "would", "wouldn't", "good");
        confuse("stone", "stove", "stoned", "stow", "stun");
        confuse("pickaxe", "pick axe", "pick ax", "pickax", "picks", "pig axe");
        confuse("sword", "sord", "soared", "sword's");
        confuse("armor", "armour", "arm or", "armer");
        confuse("food", "foot", "fool", "good");
        confuse("torch", "torches", "touch", "torque", "church");
        confuse("where", "wear", "ware", "we're");
        confuse("weather", "whether", "wether", "feather");
        confuse("boss", "bus", "bass", "moss", "bos");
        confuse("bosses", "bosses's", "bossy", "buses");
        confuse("beaten", "beating", "beeten", "beat in");
        confuse("defeated", "the feeted", "defeat it", "the feat it");
        confuse("nearby", "near by", "nearly", "nearer");
        confuse("around", "a round", "ground", "abound");
        confuse("pause", "paws", "pores", "pours", "pas");
        confuse("resume", "resumé", "re zoom", "assume", "resume's");
        confuse("undo", "and do", "undue", "on do", "undid");
        confuse("cancel", "can sell", "can't sell", "council", "counsel");
        confuse("nether", "neither", "nether's", "nethr", "fether");
        confuse("end", "and", "in");
        confuse("spawn", "spawn's", "pawn", "span", "spun");
        confuse("waypoint", "way point", "weigh point", "wait point");
        confuse("cooldown", "cool down", "cooled down", "cold down");
        confuse("organize", "organise", "organized", "organ eyes");
        confuse("tidy", "tidied", "tidy's", "tie dee", "toddy");
        confuse("junk", "chunk", "dunk", "jock", "junk's");
        confuse("stuff", "stuffs", "stuffed", "stove");
        confuse("items", "item's", "idems", "eye tems");
        confuse("drops", "drop", "draws", "drips", "drobs");
        confuse("storage", "story", "storing", "storages", "store age");
        confuse("barrel", "barrels", "barrow", "beryl", "carol");
        confuse("shulker", "shoulder", "shalker", "shulk her", "shul ker");
        confuse("tell", "tail", "tel", "tell's", "telling");
        confuse("message", "massage", "messages", "mess age");
        confuse("deliver", "delivery", "deliver's", "the liver");
        confuse("carry", "carrie", "kerry", "carry's");
                confuse("tomorrow", "to morrow", "to marrow", "tomorrow's");
    }

    private static final java.util.Set<String> FILLERS = java.util.Set.of("um", "uh", "uhh", "umm", "er", "erm", "ah", "hmm", "mm", "mhm");

    /** Words the phrasebook is made of that this one could have been: the same sounds, or a letter or two off, nearest first. */
    private static List<String> neighbours(String w) {
        List<String> out = new java.util.ArrayList<>();
        String[] c = CONFUSED.get(w);
        if (c != null) out.addAll(java.util.Arrays.asList(c));
        java.util.Set<String> vocab = WispTalk.cueWords();
        String sq = WispTalk.squeeze(w);                                                   // "heyyyy", "pleaseee"
        if (!sq.equals(w) && !out.contains(sq)) out.add(sq);
        if (vocab.contains(w) || w.length() < 3) return out;
        String sk = skeleton(w);
        record Near(String word, int d) {}
        List<Near> near = new java.util.ArrayList<>();
        for (String v : vocab) {
            if (v.length() < 3 || Math.abs(v.length() - w.length()) > 2) continue;
            int d = edit(w, v), lim = v.length() >= 7 ? 2 : 1;
            if (d <= lim || skeleton(v).equals(sk) && d <= 3) near.add(new Near(v, d));
        }
        near.sort(java.util.Comparator.comparingInt(Near::d).thenComparing(Near::word));
        for (int i = 0; i < near.size() && i < 5; i++) if (!out.contains(near.get(i).word)) out.add(near.get(i).word);
        return out;
    }

    private static final java.util.Set<String> CARRY = java.util.Set.of("give", "send", "pass", "hand", "tell", "relay", "say", "message", "msg", "let", "take", "deliver", "mail", "gift", "toss", "lend", "carry", "notify", "inform", "remind", "ping", "dm", "text");

    /** Does this ask the Wisp to carry something or some words to a player ("give Gerben a seed")? Those are read with the players and items in front of it, not by sound alike. */
    private static boolean carries(List<String> w) {
        for (int i = 0; i < w.size() && i < 4; i++) {
            String x = w.get(i);
            if (WispTalk.isName(x) || java.util.Set.of("hey", "hi", "yo", "ok", "okay", "can", "could", "you", "please", "pls", "go", "would").contains(x)) continue;
            return CARRY.contains(x);
        }
        return false;
    }

    private static boolean isThing(String w) {
        try {
            return WispKnowledge.item(w) != null;
        } catch (Throwable t) {
            return false;                                                                  // no game loaded (the stand-alone tool): no item names to protect
        }
    }

    /** What the Wisp makes of a sentence, for the stand-alone voice tool: the command, or the kind of request that needs the game's players and items. */
    public static String describe(String said) {
        String t = WispTalk.voiceFix(said);
        WispJunkAsk.Q junk = WispJunkAsk.read(t);
        if (junk != null) return "JUNK/" + junk.act() + (junk.things().isEmpty() ? "" : " " + junk.things());
        List<String> w = java.util.Arrays.asList(t.split(" "));
        if (carries(w)) {
            String msg = WispRelay.extract(t, c -> c.length() >= 3 && !CARRY.contains(c) && !WispTalk.isName(c) && !java.util.Set.of("the", "and", "for", "that", "this", "some", "was", "you", "with").contains(c));
            return msg != null ? "TELL (a message: \"" + msg + "\"; the player must be online)" : "GIVE (an item to a player; the player must be online and carry the item)";
        }
        WispTalk.Parse p = WispTalk.parse(t);
        return p.intent() == WispTalk.Intent.UNKNOWN ? "no command understood" : p.intent() + (p.slot().isEmpty() ? "" : "/" + p.slot());
    }

    /**
     * Speech-to-text writes one sentence, wrong in a word or two ("sword my inventory", "stache my stuff", "bring me a diamond ore in"). If what it wrote is not understood or hardly,
     * try the sentence again with the words it may have got wrong put back (by what sounds alike, and by the words the Wisp listens for), and keep whichever reading the Wisp
     * understands best, if that is clearly better. Fillers ("um", "like") are dropped first.
     */
    public static String rescue(String text) {
        String base = WispTalk.voiceFix(correct(text));
        List<String> w = new java.util.ArrayList<>(java.util.Arrays.asList(base.split(" ")));
        while (w.size() > 2 && FILLERS.contains(w.get(w.size() - 1))) w.remove(w.size() - 1);
        while (w.size() > 2 && FILLERS.contains(w.get(0))) w.remove(0);
        w.removeIf(x -> w.size() > 2 && FILLERS.contains(x));
        base = String.join(" ", w);
        if (w.size() < 2 || carries(w)) return base;                                       // its name alone is a call; "give Nate a seed" is for the Wisp's own reading of players and items
        double f0 = fit(base);
        WispTalk.Parse p0 = WispTalk.parse(base);
        if (f0 >= 0.7 || p0.intent() != WispTalk.Intent.UNKNOWN && p0.score() >= 1.8 || w.size() > 18) return base;       // already understood: leave it alone
        List<List<String>> alts = new java.util.ArrayList<>();
        for (String x : w) alts.add(WispTalk.isName(x) || isThing(x) ? List.<String>of() : neighbours(x));       // never its own name, never an item the game knows
        String best = base;
        double top = f0;
        record Try(int at, String word, double fit) {}
        List<Try> singles = new java.util.ArrayList<>();
        for (int i = 0; i < w.size(); i++)
            for (String a : alts.get(i)) {
                List<String> v = new java.util.ArrayList<>(w);
                v.set(i, a);
                String s = String.join(" ", v).replaceAll("\\s+", " ").trim();
                double f = fit(s);
                singles.add(new Try(i, a, f));
                if (f > top) {
                    top = f;
                    best = s;
                }
            }
        singles.sort((a, b) -> Double.compare(b.fit, a.fit));                              // two words wrong: the best few single repairs, combined
        for (int i = 0; i < Math.min(6, singles.size()); i++)
            for (int j = i + 1; j < Math.min(8, singles.size()); j++) {
                Try a = singles.get(i), b = singles.get(j);
                if (a.at == b.at) continue;
                List<String> v = new java.util.ArrayList<>(w);
                v.set(a.at, a.word);
                v.set(b.at, b.word);
                String s = String.join(" ", v).replaceAll("\\s+", " ").trim();
                double f = fit(s);
                if (f > top) {
                    top = f;
                    best = s;
                }
            }
        return top >= f0 + 0.25 && top >= 0.55 ? WispTalk.voiceFix(best) : base;
    }

    /** The best of the readings (most likely first), put right for its name. */
    public static String pick(List<String> readings) {
        String best = null;
        double top = -1;
        for (int i = 0; i < readings.size(); i++) {
            double sc = fit(readings.get(i)) + Math.max(0, 0.4 - 0.05 * i);
            if (sc > top) {
                top = sc;
                best = readings.get(i);
            }
        }
        return best == null ? "" : rescue(best);
    }
}
