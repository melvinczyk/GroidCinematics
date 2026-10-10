package com.groid.cinematics.lore.helvar.wisp;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * What a player said to the Wisp, understood without any model: the text is lowercased and split into words, and each {@link Intent} owns a few cue
 * phrases that are looked for in it (a word may be a typo or a speech-to-text slip away: edit distance 1, or 2 for long words; plurals do not matter).
 * The best-scoring intent wins; a structure or a topic named in the sentence is its slot. Pure text in, pure data out (no Minecraft here), so it costs
 * microseconds, and anything that can produce a transcript (chat today, a speech-to-text service tomorrow) can feed it.
 */
public final class WispTalk {
    public enum Intent {
        HELLO, THANKS, GOODBYE, GO_AWAY, NEVER, STAY, CHATTY, HEAT, GRAVE, HOME, LOCATE, SENSE, THREATS, TIME, WEATHER, HELP, JOKE, WHO, HOWRU, MORE, HELD, LORE, UNKNOWN
    }

    /** {@code slot}: the structure id or lore topic the sentence names (or ""); {@code guess}: for UNKNOWN, the intent it nearly was (or null). */
    public record Parse(Intent intent, String slot, double score, Intent guess) {}

    private record Cue(Intent intent, double weight, String[] words) {}

    private static final List<Cue> CUES = new ArrayList<>();
    private static final Map<String, String> STRUCTURES = new java.util.LinkedHashMap<>(), TOPICS = new java.util.LinkedHashMap<>();
    private static final String[] LOCATE_WORDS = {"where", "find", "nearest", "closest", "locate", "direction", "far", "which way", "way to", "take me"};

    private static void cue(Intent i, double w, String... phrases) {
        for (String p : phrases) CUES.add(new Cue(i, w, tokens(p).toArray(new String[0])));
    }

    static {
        cue(Intent.HELLO, 2, "hello", "greetings", "good morning", "good evening", "hullo", "howdy");
        cue(Intent.HELLO, 1.5, "hi", "hey", "yo", "sup", "hiya");
        cue(Intent.THANKS, 2, "thanks", "thank you", "thx", "cheers", "good job", "well done", "nice one", "appreciate it", "love you", "ty");
        cue(Intent.THANKS, 1.1, "good", "nice", "great", "awesome", "lovely", "cool");
        cue(Intent.GOODBYE, 2, "bye", "goodbye", "see you", "see ya", "farewell", "cya", "later", "good night", "gotta go");
        cue(Intent.GO_AWAY, 2.2, "go away", "leave me", "leave me alone", "shoo", "buzz off", "shut up", "be quiet", "stop talking", "get lost", "annoying", "annoyed", "you are annoying",
                "stop following", "stop following me", "not now", "hide", "dismiss", "scram", "stop bothering me", "quiet", "silence", "enough");
        cue(Intent.GO_AWAY, 2.1, "only emergencies", "only when it matters", "only important", "only urgent", "only danger", "talk less", "less often", "less talking", "not so often", "fewer");
        cue(Intent.NEVER, 2.4, "turn off", "switch off", "disable", "never come", "never come back", "dont come back", "stop appearing", "never again", "go off", "stop coming");
        cue(Intent.STAY, 2, "stay", "stay here", "stay a while", "dont go", "dont leave", "hang around", "stick around", "follow me", "come here", "linger", "stay longer", "not yet");
        cue(Intent.CHATTY, 2.2, "talk more", "come more", "more often", "chat with me", "keep me company", "chatty", "i like you", "i like talking", "visit more", "come around more", "talk to me more", "company");
        cue(Intent.HEAT, 2, "heat", "attention", "how hot", "how warm", "does he know me", "does helvar know me", "am i hunted", "hunted", "noticed", "rider coming", "will a rider come",
                "when is the rider", "how close am i", "how much heat");
        cue(Intent.GRAVE, 2, "grave", "my stuff", "my things", "my items", "my gear", "where did i die", "i died", "my death", "corpse", "my loot", "my body", "where is my stuff");
        cue(Intent.HOME, 2, "home", "my bed", "bed", "spawn", "my base", "way back", "respawn", "where do i live", "my house");
        cue(Intent.SENSE, 2, "anything nearby", "whats around", "what is around", "around me", "scan", "sense", "treasure", "loot", "chest", "spawner", "dungeon", "anything here",
                "anything interesting", "look around", "whats nearby", "what is nearby", "anything close", "secrets", "hidden");
        cue(Intent.THREATS, 2, "is it safe", "any danger", "danger", "threat", "whats coming", "what is coming", "anything hunting me", "anything chasing me", "enemies", "hostiles",
                "whats hunting me", "who is hunting me", "am i safe", "should i worry", "worried", "scared");
        cue(Intent.TIME, 2, "time", "what time", "daylight", "how long until night", "when is night", "when does it get dark", "dawn", "dusk", "sunrise", "sunset", "when is dawn",
                "is it night", "how long till morning", "how long until morning");
        cue(Intent.TIME, 1.1, "night", "day", "morning");
        cue(Intent.WEATHER, 2, "weather", "rain", "raining", "storm", "thunder", "will it rain", "forecast", "sunny", "is it going to rain");
        cue(Intent.HELP, 2, "help", "what can you do", "what do you do", "commands", "how do i talk to you", "how do you work", "abilities", "features", "options", "menu", "what do you know",
                "how do i use you", "instructions");
        cue(Intent.JOKE, 2, "joke", "funny", "make me laugh", "fun fact", "tell me something", "say something", "entertain me", "im bored", "bored", "chat", "tell a joke");
        cue(Intent.WHO, 2, "who are you", "what are you", "your name", "are you real", "are you a ghost", "where do you come from", "who made you", "what is your name");
        cue(Intent.HOWRU, 2, "how are you", "you ok", "you okay", "how do you feel", "hows it going", "whats up", "how is it going", "how you doing", "are you ok");
        cue(Intent.MORE, 1.8, "more", "again", "what else", "go on", "continue", "elaborate", "tell me more", "explain", "and", "what about it", "really");
        cue(Intent.HELD, 2, "this item", "what is this", "whats this", "my hand", "holding", "what am i holding", "this thing", "durability", "how much durability", "whats in my hand",
                "identify", "what do i have");

        for (String[] s : new String[][]{
                {"village", "village"}, {"villager", "village"}, {"town", "village"}, {"ruined portal", "ruined_portal"}, {"portal ruin", "ruined_portal"}, {"broken portal", "ruined_portal"},
                {"outpost", "pillager_outpost"}, {"pillager", "pillager_outpost"}, {"mansion", "woodland_mansion"}, {"woodland", "woodland_mansion"}, {"monument", "ocean_monument"},
                {"ancient city", "ancient_city"}, {"fortress", "fortress"}, {"bastion", "bastion_remnant"}, {"nether fortress", "fortress"}})
            STRUCTURES.put(String.join(" ", tokens(s[0])), s[1]);
        for (String[] s : new String[][]{
                {"standard bearer", "standard"}, {"standard", "standard"}, {"bearer", "standard"}, {"war banner", "camp"}, {"banner", "camp"}, {"camp", "camp"}, {"garrison", "camp"}, {"warded", "camp"},
                {"binder", "binder"}, {"clerk", "clerk"}, {"drummer", "drummer"}, {"drum", "drummer"}, {"withered beast", "beast"}, {"beast", "beast"}, {"slam", "beast"},
                {"soul rider", "rider"}, {"rider", "rider"}, {"horseman", "rider"}, {"knight", "rider"}, {"lance", "rider"},
                {"envoy", "envoy"}, {"rogue", "envoy"}, {"echo", "envoy"}, {"ward", "envoy"}, {"seal", "envoy"},
                {"entered", "clone"}, {"clone", "clone"}, {"copy", "clone"}, {"double", "clone"}, {"ledger", "clone"},
                {"army", "host"}, {"host", "host"}, {"column", "host"}, {"muster", "host"}, {"march", "host"}, {"legionary", "host"}, {"soldier", "host"},
                {"tithe", "tithe"}, {"hound", "hound"}, {"fetching", "hound"}, {"howl", "hound"}, {"dog", "hound"},
                {"summoner scroll", "scroll"}, {"scroll", "scroll"}, {"brand", "brand"}, {"soul drawn", "brand"}, {"helvar", "helvar"}})
            TOPICS.put(String.join(" ", tokens(s[0])), s[1]);
    }

    private WispTalk() {}

    /** Lowercase words, apostrophes dropped, anything that is not a letter or digit a break; plurals trimmed; the Wisp's own name and "please" dropped. */
    public static List<String> tokens(String text) {
        List<String> out = new ArrayList<>();
        StringBuilder b = new StringBuilder();
        for (char c : (text.toLowerCase(Locale.ROOT) + " ").toCharArray()) {
            if (Character.isLetterOrDigit(c)) b.append(c);
            else if (c == '\'' || c == '’') continue;
            else if (b.length() > 0) {
                String w = b.toString();
                b.setLength(0);
                if (w.equals("wisp") || w.equals("wisps") || w.equals("please") || w.equals("pls") || w.equals("plz")) continue;
                if (w.length() > 3 && w.endsWith("s") && !w.endsWith("ss") && !w.endsWith("us") && !w.endsWith("is")) w = w.substring(0, w.length() - 1);
                out.add(w);
            }
        }
        return out;
    }

    /** Is {@code said} the cue word {@code cue}, allowing a slip in the longer ones? */
    private static boolean same(String said, String cue) {
        if (said.equals(cue)) return true;
        if (cue.length() < 5 || said.length() < 4) return false;
        return distance(said, cue) <= (cue.length() >= 9 ? 2 : 1);
    }

    private static boolean has(List<String> t, String[] phrase) {
        if (phrase.length == 0) return false;
        for (int i = 0; i + phrase.length <= t.size(); i++) {
            boolean all = true;
            for (int j = 0; j < phrase.length && all; j++) all = same(t.get(i + j), phrase[j]);
            if (all) return true;
        }
        return false;
    }

    /** Was the Wisp named (so a message in chat is meant for it)? */
    public static boolean named(String text) {
        for (String w : text.toLowerCase(Locale.ROOT).split("[^a-z]+")) if (w.equals("wisp") || w.equals("wisps") || w.equals("wips") || w.equals("whisp")) return true;
        return false;
    }

    public static Parse parse(String text) {
        List<String> t = tokens(text);
        if (t.isEmpty()) return new Parse(Intent.HELLO, "", 1, null);
        Map<Intent, Double> score = new EnumMap<>(Intent.class);
        Map<Intent, Integer> hits = new EnumMap<>(Intent.class);
        for (Cue c : CUES)
            if (has(t, c.words)) {
                score.merge(c.intent, c.weight, Math::max);
                hits.merge(c.intent, 1, Integer::sum);
            }
        for (var e : hits.entrySet()) if (e.getValue() > 1) score.merge(e.getKey(), 0.25 * (e.getValue() - 1), Double::sum);

        String struct = slot(t, STRUCTURES), topic = slot(t, TOPICS);
        boolean locate = false;
        for (String w : LOCATE_WORDS) locate |= has(t, tokens(w).toArray(new String[0]));
        if (!struct.isEmpty()) score.merge(Intent.LOCATE, locate ? 2.4 : 1.3, Math::max);
        if (!topic.isEmpty() && !(topic.equals("helvar") && score.containsKey(Intent.HEAT))) score.merge(Intent.LORE, 1.7, Math::max);
        if (topic.equals("scroll") && score.containsKey(Intent.HELD)) score.remove(Intent.LORE);
        // "where is my grave" is not a lookup of structures; "my stuff" is the grave even when it says "where"
        if (score.containsKey(Intent.GRAVE)) score.merge(Intent.GRAVE, 0.3, Double::sum);

        Intent best = Intent.UNKNOWN;
        double top = 0;
        for (var e : score.entrySet()) if (e.getValue() > top) {
            top = e.getValue();
            best = e.getKey();
        }
        if (top < 1.0) return new Parse(Intent.UNKNOWN, "", top, nearly(t));
        return new Parse(best, best == Intent.LOCATE ? struct : best == Intent.LORE ? topic : "", top, null);
    }

    private static String slot(List<String> t, Map<String, String> table) {
        String found = "";
        int longest = 0;
        for (var e : table.entrySet()) {
            String[] p = e.getKey().split(" ");
            if (p.length > longest && has(t, p)) {
                found = e.getValue();
                longest = p.length;
            }
        }
        return found;
    }

    /** For a sentence it did not follow: the intent one of whose single words is closest to a word said (so it can ask "did you mean...?"). */
    private static Intent nearly(List<String> t) {
        Intent best = null;
        double sim = 0.6;
        for (Cue c : CUES) {
            if (c.words.length != 1 || c.weight < 1.9) continue;
            for (String w : t) {
                if (w.length() < 4 || c.words[0].length() < 4 || w.equals(c.words[0])) continue;
                double s = 1.0 - distance(w, c.words[0]) / (double) Math.max(w.length(), c.words[0].length());
                if (s > sim) {
                    sim = s;
                    best = c.intent;
                }
            }
        }
        return best;
    }

    /** Levenshtein distance. */
    static int distance(String a, String b) {
        int[] prev2 = new int[b.length() + 1], prev = new int[b.length() + 1], cur = new int[b.length() + 1];
        for (int j = 0; j <= b.length(); j++) prev[j] = j;
        for (int i = 1; i <= a.length(); i++) {
            cur[0] = i;
            for (int j = 1; j <= b.length(); j++)
                {
                cur[j] = Math.min(Math.min(cur[j - 1] + 1, prev[j] + 1), prev[j - 1] + (a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1));
                if (i > 1 && j > 1 && a.charAt(i - 1) == b.charAt(j - 2) && a.charAt(i - 2) == b.charAt(j - 1)) cur[j] = Math.min(cur[j], prev2[j - 2] + 1);
            }
            int[] s = prev2;
            prev2 = prev;
            prev = cur;
            cur = s;
        }
        return prev[b.length()];
    }

    /** A manual check: {@code java WispTalk "where is the nearest village"}. */
    public static void main(String[] args) {
        for (String a : args) System.out.println(a + "  ->  " + parse(a));
    }
}
