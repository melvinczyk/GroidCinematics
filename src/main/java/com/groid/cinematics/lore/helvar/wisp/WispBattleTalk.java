package com.groid.cinematics.lore.helvar.wisp;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Reading battle mode out of sloppy words, typed or spoken: "battel mode", "bottle mood", "battlemoad", "paddle mode off", and, in battle, the terse calls ("heel", "mock that",
 * "mark it", "health!"). Pure text, no Minecraft. {@link #canon} puts the spelling of battle mode right (so every later layer sees "battle mode"); {@link #quick} reads a terse call.
 */
final class WispBattleTalk {
    private WispBattleTalk() {}

    private static Set<String> set(String... w) {
        return java.util.Collections.unmodifiableSet(new java.util.HashSet<>(java.util.Arrays.asList(w)));
    }

    enum Quick {HEAL, MARK}

    /** What a mode is called, and how many letters off a word may be and still be it. A speech model hears "battle" as "bottle" or "paddle"; fingers type "battel". */
    private static final String[][] KINDS = {{"battle", "2"}, {"combat", "2"}, {"escort", "2"}, {"guard", "1"}, {"fight", "1"}, {"defense", "2"}, {"defence", "2"}};
    /** Heard for "battle", real words that must be next to "mode" (or fused with it) to count. */
    private static final Set<String> BATTLE_HEARD = set("bottle", "paddle", "cattle", "rattle", "baddle", "badle", "battery", "battel", "batel", "batle", "battl", "bahtl", "bartle", "bat");
    /** Real words close to a kind that are never it on their own. */
    private static final Set<String> NOT_KIND = set("bottle", "paddle", "cattle", "rattle", "battery", "bat", "guarded", "guards", "fights", "fighting", "fighter", "wars", "guarding", "regard", "battles", "battled", "battling", "battlefield", "fight", "guard", "fighters");
    private static final Set<String> MODE_OK = set("mode", "mood", "mod", "mold", "moat", "mote", "moad", "moed", "mowed", "modes", "moods", "moode", "mdoe", "mide", "modd", "moe");

    /** Distance with adjacent swaps counted as one slip ("battel" is one off "battle"). */
    static int edit(String a, String b) {
        int[][] d = new int[a.length() + 1][b.length() + 1];
        for (int i = 0; i <= a.length(); i++) d[i][0] = i;
        for (int j = 0; j <= b.length(); j++) d[0][j] = j;
        for (int i = 1; i <= a.length(); i++)
            for (int j = 1; j <= b.length(); j++) {
                int c = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                d[i][j] = Math.min(Math.min(d[i - 1][j] + 1, d[i][j - 1] + 1), d[i - 1][j - 1] + c);
                if (i > 1 && j > 1 && a.charAt(i - 1) == b.charAt(j - 2) && a.charAt(i - 2) == b.charAt(j - 1)) d[i][j] = Math.min(d[i][j], d[i - 2][j - 2] + 1);
            }
        return d[a.length()][b.length()];
    }

    /** Is {@code w} the word {@code target}, within a slip or two (tolerance by length: none for short words)? */
    static boolean near(String w, String target) {
        if (w.equals(target)) return true;
        if (w.length() < 3 || Math.abs(w.length() - target.length()) > 2) return false;
        int tol = target.length() >= 7 ? 2 : target.length() >= 5 ? 1 : 0;
        if (target.length() >= 5 && w.length() >= 5 && w.charAt(0) == target.charAt(0) && edit(w, target) <= tol) return true;
        return tol > 0 && edit(w, target) <= tol && w.charAt(0) == target.charAt(0);
    }

    /** The kind of mode this word names ("battel" -> "battle"), or null. */
    private static String kind(String w) {
        if (w.length() < 3) return null;
        if (BATTLE_HEARD.contains(w)) return "battle";
        for (String[] k : KINDS) {
            if (w.equals(k[0])) return k[0];
            int tol = Integer.parseInt(k[1]);
            if (w.length() >= 4 && Math.abs(w.length() - k[0].length()) <= tol && edit(w, k[0]) <= tol && (w.charAt(0) == k[0].charAt(0) || k[0].equals("battle") && w.charAt(0) == 'p')) return k[0];
        }
        return null;
    }

    private static boolean modeNoun(String w) {
        return MODE_OK.contains(w);
    }

    /** The words and what lies between them, so a sentence can be put back together exactly. */
    private static List<String> split(String text) {
        List<String> out = new ArrayList<>();
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("[A-Za-z']+|[^A-Za-z']+").matcher(text);
        while (m.find()) out.add(m.group());
        return out;
    }

    private static boolean isWord(String s) {
        return !s.isEmpty() && Character.isLetter(s.charAt(0));
    }

    /**
     * Battle mode spelt right: "battel mood", "bottle mode", "battlemoad", "combat moed" become "battle mode" (kind and "mode" in the words as it spells them); a lone misspelt "battle"
     * ("batle", "battel") is put right too, but a real word near it ("bottle", "battery") is left alone unless "mode" is beside it. The rest of the text is untouched.
     */
    static String canon(String text) {
        if (text == null || text.length() < 5) return text;
        List<String> p = split(text);
        List<String> out = new ArrayList<>();
        boolean changed = false;
        for (int i = 0; i < p.size(); i++) {
            String tok = p.get(i);
            if (!isWord(tok)) {
                out.add(tok);
                continue;
            }
            String w = tok.toLowerCase(Locale.ROOT).replace("'", "");
            String k = kind(w);
            int nextWord = i + 2;                                                     // the word after the next separator
            String next = nextWord < p.size() && isWord(p.get(nextWord)) ? p.get(nextWord).toLowerCase(Locale.ROOT).replace("'", "") : null;
            if (k != null && next != null && modeNoun(next)) {                       // "battel moad": both put right
                out.add(k + " mode");
                i = nextWord;
                changed = true;
                continue;
            }
            if (k == null && w.length() >= 7 && w.length() <= 16) {                   // fused: "battlemoad", "bottlemode", "combatmood"
                String fused = null;
                for (int s = 4; s <= w.length() - 3 && fused == null; s++) {
                    String a = kind(w.substring(0, s));
                    if (a != null && modeNoun(w.substring(s))) fused = a;
                }
                if (fused != null) {
                    out.add(fused + " mode");
                    changed = true;
                    continue;
                }
            }
            if ("battle".equals(k) && !w.equals("battle") && !NOT_KIND.contains(w)) {
                out.add("battle");                                                    // a lone slip of the word: "ready for batle"
                changed = true;
                continue;
            }
            out.add(tok);
        }
        return changed ? String.join("", out) : text;
    }

    // ---- terse calls in battle ("heal", "mark that") --------------------------------------------------------------------------------------------------------------

    private static final Set<String> FILL = set("wisp", "wispy", "hey", "yo", "please", "pls", "plz", "now", "quick", "quickly", "fast", "hurry", "asap", "me", "my", "myself", "i", "im", "need", "needs", "want", "can",
            "could", "you", "the", "a", "an", "that", "it", "this", "him", "her", "them", "some", "more", "again", "and", "ok", "okay", "just", "go", "do", "get", "give", "use", "cast", "bro", "man", "dude", "to", "for", "on", "up", "out", "of", "im", "ill");
    private static final Set<String> ASKING = set("how", "what", "when", "where", "why", "who", "which", "is", "are", "does", "should", "will", "would", "whats", "wheres", "hows", "did", "has", "have", "was", "been");
    private static final Set<String> HEAL_CONFUSED = set("hill", "heel", "hail", "hell", "feel", "peel", "heal", "heals", "healed", "healing", "heeling", "hael", "hale", "hele", "hiel", "heall", "hheal", "hel");
    private static final Set<String> HEAL_WORDS = set("health", "healing", "healed", "mend", "mending", "patch", "regen", "regenerate", "regeneration", "medic", "medkit", "hurt", "hp", "hearts", "heart", "aid", "cure", "help", "doctor", "bandage", "wounded", "dying");
    private static final Set<String> MARK_CONFUSED = set("mock", "march", "mart", "park", "marc", "mak", "mac", "marx", "mar", "lark", "mach", "marks", "marked", "marking", "mak", "mark", "mrk", "maark", "makr", "mraks", "mrak");
    private static final Set<String> MARK_WORDS = set("ping", "tag", "target", "highlight", "highlights", "spot", "outline", "paint", "pointer", "locate", "lock", "focus");
    private static final Set<String> MARK_NOUNS = set("enemy", "enemies", "mob", "mobs", "monster", "monsters", "target", "threat", "boss", "nearest", "closest", "thing", "guy", "one", "there", "ahead", "behind", "them", "hostile", "hostiles");

    private static boolean healWord(String w) {
        if (HEAL_CONFUSED.contains(w) || HEAL_WORDS.contains(w)) return true;
        for (String t : new String[]{"health", "heal", "healing", "regen", "medic"}) if (w.length() >= 4 && w.charAt(0) == t.charAt(0) && (t.length() >= 5 ? edit(w, t) <= 1 : edit(w, t) <= 1 && w.length() <= 5)) return true;
        return false;
    }

    private static boolean markWord(String w) {
        if (MARK_CONFUSED.contains(w) || MARK_WORDS.contains(w)) return true;
        for (String t : new String[]{"mark", "ping", "target", "highlight"}) if (w.length() >= 4 && edit(w, t) <= (t.length() >= 6 ? 2 : 1) && w.charAt(0) == t.charAt(0)) return true;
        return false;
    }

    /** A terse call to the battle companion, read through slips: "heal", "heel me", "need health", "help", "mark", "mock that", "mark the boss", "ping it". Null if it is anything else (or a question). */
    static Quick quick(String text) {
        if (text == null || text.contains("?")) return null;
        List<String> t = new ArrayList<>();
        for (String w : text.toLowerCase(Locale.ROOT).replace("'", "").split("[^a-z]+")) if (!w.isEmpty()) t.add(w);
        if (t.isEmpty()) return null;
        List<String> c = new ArrayList<>();
        for (String w : t) {
            if (ASKING.contains(w)) return null;
            if (!FILL.contains(w)) c.add(w);
        }
        if (c.isEmpty() || c.size() > 3) return null;
        boolean heal = false, mark = false, other = false;
        for (String w : c) {
            if (healWord(w)) heal = true;
            else if (markWord(w)) mark = true;
            else if (!MARK_NOUNS.contains(w) && !w.equals("health") && !w.equals("hp")) other = true;
        }
        if (other || heal && mark) return null;
        if (heal) return Quick.HEAL;
        return mark ? Quick.MARK : null;
    }

    /** Does this look like a request to stand down or end it, with slips ("stnad down", "disabel", "of")? Used beside the exact lists. */
    static boolean looksLike(String w, List<String> words) {
        if (w.length() < 4) return false;
        for (String t : words) if (near(w, t)) return true;
        return false;
    }
}
