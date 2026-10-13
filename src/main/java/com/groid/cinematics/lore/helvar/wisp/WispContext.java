package com.groid.cinematics.lore.helvar.wisp;

import com.groid.cinematics.lore.helvar.wisp.WispTalk.Intent;
import com.groid.cinematics.lore.helvar.wisp.WispTalk.Parse;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * What a sentence means given what came just before it. {@link WispTalk} reads one message alone; people correct themselves and leave out what is already
 * understood: "I like you purple" then "no wait, I mean blue", "bring me 5 iron" then "make that 10", "nearest village?" then "how about a fortress".
 * This keeps, per player, the last request that took a value (its {@link Frame}) and puts such a message back together as the whole request it stands for
 * ("turn blue", "bring me 10 iron"), so everything after it works on ordinary sentences. Three rules, in order:
 * <ol>
 * <li><b>Self-repair</b>: "X, no wait, Y" / "I mean Y" / "actually Y": what follows the editing words is what they mean, if it is a clear request on its own.</li>
 * <li><b>Carry-over</b>: a message that names a value of the kind the last request took (a colour, a number, a place, a lore topic) and is otherwise a
 * correction or nearly nothing ("actually green", "what about white", "no, 3", "change back") is that request again with the new value.</li>
 * <li><b>A colour said to it</b> ("how would you look in white") is a colour wish even with no request before it.</li>
 * </ol>
 * Pure text, no Minecraft; {@code java WispContext --cases tools/wisp_context_cases.txt} runs whole conversations.
 */
public final class WispContext {
    private WispContext() {}

    /** How long a request stays the one a correction refers to: a minute and a half of game time. */
    static final long WINDOW = 20 * 90;

    /** The last request that took a value, as the words that ask it, and when; {@code prevColor}: the colour it was before its last change ("change back"). */
    static final class Frame {
        Intent intent = Intent.UNKNOWN;
        String text = "";
        long at;
        String prevColor = "";
        String item = null;
        String number = null;
    }

    /** {@code how}: "" (read as it was), "repair", "carry" or "colour". */
    public record Heard(Parse parse, String text, String how) {
        boolean changed() {
            return !how.isEmpty();
        }
    }

    /** Words that take back what was just said: what comes after them is what is meant. */
    private static final String[][] EDIT = {{"i", "mean"}, {"i", "meant"}, {"no", "wait"}, {"wait", "no"}, {"wait", "actually"}, {"actually"}, {"scratch", "that"}, {"oops"},
            {"correction"}, {"rather"}, {"sorry", "i", "meant"}, {"my", "bad"}};
    /** Words that mark a message as a change to the last request ("what about", "make that", "instead"). */
    private static final String[][] CHANGE = {{"what", "about"}, {"how", "about"}, {"make", "that"}, {"make", "it"}, {"change", "it"}, {"change", "that"}, {"instead"}, {"try"},
            {"or"}, {"no"}, {"nah"}, {"nope"}, {"not"}, {"and"}, {"then"}, {"also"}, {"back"}};
    /** What a correction on its own tends to be read as by the single-sentence parser ("no wait" is STAY, "nah" is NO, "change back" is COME). */
    private static final Set<Intent> WEAK = EnumSet.of(Intent.UNKNOWN, Intent.STAY, Intent.NO, Intent.YES, Intent.ACK, Intent.COME, Intent.SORRY, Intent.THANKS, Intent.CHAT,
            Intent.MORE, Intent.HELLO, Intent.LAUGH);
    /** Words that, with a colour, make a sentence about the Wisp's own colour. */
    private static final Set<String> TO_IT = Set.of("you", "your", "yourself", "be", "turn", "go", "look", "glow", "color", "colour", "become", "wear", "switch", "change", "paint", "dye", "shade");
    private static final Set<String> NUMBER_WORDS = Set.of("one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten", "eleven", "twelve", "fifteen", "twenty",
            "thirty", "forty", "fifty", "sixty", "dozen", "stack", "half");
    private static final Set<String> NEG = Set.of("not", "no", "nah", "dont", "never", "isnt");

    /** The values a message names. */
    record Slots(String color, String number, String place, String topic, String item, boolean back) {
        boolean fits(Intent i) {
            return switch (i) {
                case COLOR -> color != null || back;
                case FETCH -> number != null || item != null;
                case LOCATE -> place != null || item != null;
                case FIND -> item != null;
                case LORE -> topic != null;
                default -> false;
            };
        }

        /** How many of the message's words are these values. */
        int words() {
            int n = 0;
            for (String s : new String[]{color, number, place, topic}) if (s != null) n += s.split(" ").length;
            if (item != null && !item.equals(color) && !item.equals(place) && !item.equals(topic)) n += item.split(" ").length;   // the same words counted as a colour/place/topic already
            return n + (back ? 1 : 0);
        }
    }

    /** The colour a sentence asks for: the last one named that is not denied ("not red, blue" and "blue, not red" are both blue), or null. */
    public static String color(List<String> t) {
        String c = null;
        for (int i = 0; i < t.size(); i++) if (WispColor.word(t.get(i)) != null || WispColor.other(t.get(i))) {
            if (i > 0 && NEG.contains(t.get(i - 1))) continue;
            c = t.get(i);
        }
        return c;
    }

    /** Slot extraction with no item dictionary: items are guessed from the words. */
    static Slots slots(List<String> t) {
        return slots(t, java.util.Set.of());
    }

    /** Slot extraction: known items win; otherwise guess the longest useful item-like run of words. */
    static Slots slots(List<String> t, java.util.Set<String> items) {
        String num = null;
        boolean back = false;
        for (int i = 0; i < t.size(); i++) {
            String w = t.get(i);
            if (w.matches("\\d{1,4}") || NUMBER_WORDS.contains(w)) num = (i > 0 && t.get(i - 1).equals("a") && w.equals("stack")) ? "a stack" : w;
            back |= w.equals("back") || w.equals("previous") || w.equals("before") || w.equals("old") || w.equals("undo");
        }
        String item = null;
        if (items != null && !items.isEmpty()) {
            String best = null;
            int longest = 0;
            for (String k : items) {
                List<String> p = java.util.Arrays.asList(k.toLowerCase(java.util.Locale.ROOT).split("\\s+"));
                if (p.size() > longest && java.util.Collections.indexOfSubList(t, p) >= 0) {
                    best = k;
                    longest = p.size();
                }
            }
            item = best;
        }
        if (item == null) item = guessItem(t);
        String color = color(t);
        return new Slots(color, num, phrase(t, WispTalk.STRUCTURES), phrase(t, WispTalk.TOPICS), item, back);
    }

    /** Words no item can be: fillers, verbs and frame words. Numbers, places and topics have their own slots; colour words stay (gold ingots). */
    private static final java.util.Set<String> NO_ITEM = new java.util.HashSet<>(java.util.Arrays.asList(
            "my", "your", "our", "his", "her", "the", "a", "an", "this", "that", "these", "those", "and", "or", "but", "no", "not", "never", "dont", "please", "pls", "wisp", "whisp",
            "hey", "hi", "yo", "so", "ok", "okay", "to", "of", "in", "on", "at", "for", "from", "with", "by", "me", "you", "him", "them", "us", "it", "some", "any", "all",
            "is", "are", "was", "were", "be", "been", "am", "do", "did", "does", "can", "could", "would", "will", "should", "have", "has", "had", "there", "here",
            "what", "whats", "what's", "where", "wheres", "when", "why", "which", "who", "how", "about", "if", "then", "than", "too", "very", "just", "only",
            "make", "makes", "made", "get", "gets", "got", "bring", "brings", "fetch", "grab", "take", "give", "find", "locate", "search", "look", "want", "need", "like", "love",
            "put", "place", "set", "go", "come", "turn", "turning", "change", "actually", "really", "wait", "back", "again",
            "nearest", "near", "nearby", "around", "tell", "show", "say", "pick", "picking", "collect", "gather", "hold", "drop", "drops", "item", "items", "thing", "things", "stuff"));

    /** A guess at a thing being talked about, when no dictionary is available: the longest run of words that is not a number or filler. (A place or topic is picked out by its own slot; {@link #rewrite} prefers it.) */
    private static String guessItem(List<String> t) {
        String best = null;
        int bestLen = 0;
        int run = 0, start = -1;
        for (int i = 0; i <= t.size(); i++) {
            String w = i < t.size() ? t.get(i) : null;
            // colour words stay in runs: "gold ingots", "red bed" are things ("gold" alone is caught by the colour slot)
            boolean stop = i == t.size() || NO_ITEM.contains(w) || w.matches("\\d{1,4}") || NUMBER_WORDS.contains(w);
            if (stop) {
                if (run > bestLen && start >= 0) {
                    java.util.List<String> chunk = t.subList(start, start + run);
                    bestLen = run;
                    best = String.join(" ", chunk);
                }
                run = 0;
                start = -1;
            } else {
                if (run == 0) start = i;
                run++;
            }
        }
        return best;
    }

    /** The longest phrase of a table found in the words, as the words themselves (null if none). */
    private static String phrase(List<String> t, java.util.Map<String, String> table) {
        String best = null;
        int longest = 0;
        for (String k : table.keySet()) {
            List<String> p = Arrays.asList(k.split(" "));
            if (p.size() > longest && Collections.indexOfSubList(t, p) >= 0) {
                best = k;
                longest = p.size();
            }
        }
        return best;
    }

    private static int after(List<String> t, String[][] marks) {
        int cut = -1;
        for (String[] m : marks) {
            int i = Collections.lastIndexOfSubList(t, Arrays.asList(m));
            if (i >= 0) cut = Math.max(cut, i + m.length);
        }
        return cut;
    }

    private static boolean any(List<String> t, String[][] marks) {
        for (String[] m : marks) if (Collections.indexOfSubList(t, Arrays.asList(m)) >= 0) return true;
        return false;
    }

    /** Is any of these words in the message? */
    private static boolean anyWord(List<String> t, java.util.Set<String> words) {
        for (String w : t) if (words.contains(w)) return true;
        return false;
    }

    /** {@code text} read against the frame: the request it stands for, or itself. {@code p} is {@code WispTalk.parse(text)}. */
    public static Heard resolve(Frame f, String text, Parse p, long now) {
        return resolve(f, text, p, now, java.util.Set.of());
    }

    /** As above, with an optional set of item phrases the player may name. */
    public static Heard resolve(Frame f, String text, Parse p, long now, java.util.Set<String> items) {
        List<String> t = WispTalk.tokens(text);
        boolean live = f.intent != Intent.UNKNOWN && now - f.at <= WINDOW;
        // 1) "X, no wait, Y": Y alone, when it is a clear request and the whole was read as the editing words ("wait" is STAY) or as Y anyway
        int cut = after(t, EDIT);
        List<String> rest = t;
        if (cut > 0 && cut < t.size()) {
            rest = t.subList(cut, t.size());
            String tail = String.join(" ", rest);
            Parse tp = WispTalk.parse(tail);
            Slots tr = slots(rest, items);
            boolean colourWish = tr.color != null && anyWord(rest, TO_IT);          // "actually like you green" is still a colour wish, not a feeling
            boolean slotOnly = live && tr.fits(f.intent) && WEAK.contains(tp.intent());
            if (!colourWish && tp.intent() != Intent.UNKNOWN && tp.score() >= 1.6 && !slotOnly && (WEAK.contains(p.intent()) || p.intent() == tp.intent())) return new Heard(tp, tail, "repair");
        }
        // 2) a new value for the last request
        Slots s = slots(rest, items);
        if (live && s.fits(f.intent) && (WEAK.contains(p.intent()) || p.intent() == f.intent)) {
            int other = rest.size() - s.words();
            if (cut > 0 || any(rest, CHANGE) || p.intent() == Intent.UNKNOWN && other <= 3 || other <= 1) {
                String again = rewrite(f, s);
                if (again != null) return new Heard(new Parse(f.intent, p.intent() == f.intent ? p.slot() : WispTalk.parse(again).slot(), 3, null), again, "carry");
            }
        }
        // 3) a colour, said to it, in a sentence nothing else reads surely ("could you glow a bit more purple" is not a glow)
        boolean weakish = p.intent() == Intent.UNKNOWN || p.intent() == Intent.FEEL || p.score() < 2.2 && p.intent() != Intent.COLOR;
        if (weakish && s.color != null) for (String w : t) if (TO_IT.contains(w)) return new Heard(new Parse(Intent.COLOR, "", 2.5, null), "turn " + s.color, "colour");
        return new Heard(p, text, "");
    }

    /** The last request asked again with the new value, or null if it cannot be put that way. */
    static String rewrite(Frame f, Slots s) {
        switch (f.intent) {
            case COLOR:
                return "turn " + (s.color != null ? s.color : f.prevColor.isEmpty() ? "cyan" : f.prevColor);
            case LOCATE:
                if (s.item != null) return "where is the nearest " + s.item;
                if (s.place != null) return "where is the nearest " + s.place;
                return f.item == null ? null : "where is the nearest " + f.item;
            case LORE:
                return s.topic == null ? null : "tell me about " + s.topic;
            case FETCH:
                if (s.item != null) {
                    String amount = s.number != null ? s.number : (f.number == null ? "" : f.number);
                    // keep the original request's wording, swapping only the thing it names
                    if (f.item != null) {
                        int i = f.text.lastIndexOf(f.item);
                        if (i >= 0) return f.text.substring(0, i) + s.item + f.text.substring(i + f.item.length());
                    }
                    return (amount.isEmpty() ? "" : amount + " ") + s.item;
                }
                return recount(f.text, s.number);
            case FIND:
                if (s.item == null) return null;
                if (f.item != null) {
                    int i = f.text.lastIndexOf(f.item);
                    if (i >= 0) return f.text.substring(0, i) + s.item + f.text.substring(i + f.item.length());
                }
                return "find " + s.item;
            default:
                return null;
        }
    }

    /** The fetch {@code text} with its count changed to {@code number} (or given one: a count anywhere in the first part is its count). */
    static String recount(String text, String number) {
        List<String> w = new ArrayList<>(Arrays.asList(text.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9 ]", " ").trim().split("\\s+")));
        for (int i = 0; i < w.size(); i++) if (w.get(i).matches("\\d{1,4}x?") || NUMBER_WORDS.contains(w.get(i))) {
            boolean stack = w.get(i).equals("stack");
            if (stack && i > 0 && w.get(i - 1).equals("a")) w.remove(--i);
            if (stack && i + 1 < w.size() && w.get(i + 1).equals("of") && !number.equals("a stack")) w.remove(i + 1);     // "a stack of torches" -> "32 torches"
            w.set(i, number);
            return String.join(" ", w);
        }
        return number + " " + String.join(" ", w);
    }

    private static final java.util.Map<String, Integer> VALUE = java.util.Map.ofEntries(java.util.Map.entry("one", 1), java.util.Map.entry("two", 2), java.util.Map.entry("three", 3),
            java.util.Map.entry("four", 4), java.util.Map.entry("five", 5), java.util.Map.entry("six", 6), java.util.Map.entry("seven", 7), java.util.Map.entry("eight", 8),
            java.util.Map.entry("nine", 9), java.util.Map.entry("ten", 10), java.util.Map.entry("eleven", 11), java.util.Map.entry("twelve", 12), java.util.Map.entry("fifteen", 15),
            java.util.Map.entry("twenty", 20), java.util.Map.entry("thirty", 30), java.util.Map.entry("forty", 40), java.util.Map.entry("fifty", 50), java.util.Map.entry("sixty", 60),
            java.util.Map.entry("dozen", 12), java.util.Map.entry("stack", 64));

    /** The count a fetch asks for, or -1 if it names none. */
    static int count(String text) {
        for (String w : text.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9 ]", " ").trim().split("\\s+")) {
            if (w.matches("\\d{1,4}x?")) return Integer.parseInt(w.replace("x", ""));
            Integer v = VALUE.get(w);
            if (v != null) return v;
        }
        return -1;
    }

    /** After the Wisp acted on a request: if it took a value, it is what the next correction refers to. */
    static void remember(Frame f, Intent in, String text, long now) {
        remember(f, in, text, now, java.util.Set.of());
    }

    /** As above, with the item words they carry (so "and my pickaxe?" is remembered as the thing it names). */
    static void remember(Frame f, Intent in, String text, long now, java.util.Set<String> items) {
        if (in != Intent.COLOR && in != Intent.FETCH && in != Intent.FIND && in != Intent.LOCATE && in != Intent.LORE) return;
        f.intent = in;
        f.text = text;
        f.at = now;
        Slots sl = slots(WispTalk.tokens(text), items);
        f.item = sl.item();
        f.number = sl.number();
    }

    // ---------------------------------------------------------------- several requests in one message

    /** Where one request ends and the next begins: "and then", "then", "after that", "and", a comma or a full stop. {@code group(1)}: words that make it a sequence. */
    private static final java.util.regex.Pattern JOIN = java.util.regex.Pattern.compile(
            "\\s*(?:[,;.!?]+\\s*(?:and\\s+)?((?:and\\s+)?then|after that|afterwards|also|next)?\\s*|\\s+(?:and\\s+)?((?:and\\s+)?then|after that|afterwards|also|plus|next)\\s+|\\s+and\\s+)", java.util.regex.Pattern.CASE_INSENSITIVE);
    /** Readings too slight to be a request of their own ("hey", "ok", "thanks", "lol"): a message is not split round them. */
    private static final Set<Intent> SLIGHT = EnumSet.of(Intent.UNKNOWN, Intent.ACK, Intent.HELLO, Intent.CHAT, Intent.THANKS, Intent.YES, Intent.NO, Intent.LAUGH, Intent.MORE, Intent.SORRY,
            Intent.STAY, Intent.WHO, Intent.HOWRU, Intent.INSULT);
    /** At most this many requests are taken from one message. */
    static final int MAX_PARTS = 3;

    /**
     * The requests one message holds, in order: "sort my inventory and then turn red" is two, "bring me 5 iron and 3 gold" is one (a fetch of both), "thanks,
     * now sort my chest" is one. Split only where each side alone is a clear request; a plain "and" also needs the two to be different requests.
     */
    public static List<String> split(String text) {
        String t = text.trim();
        List<String> pieces = new ArrayList<>(), seps = new ArrayList<>();
        java.util.regex.Matcher m = JOIN.matcher(t);
        int from = 0;
        while (m.find()) {
            if (m.start() == 0 || m.end() >= t.length()) continue;
            pieces.add(t.substring(from, m.start()).trim());
            seps.add(m.group());
            from = m.end();
        }
        pieces.add(t.substring(from).trim());
        List<String> out = new ArrayList<>();
        String cur = pieces.get(0);
        for (int i = 1; i < pieces.size(); i++) {
            String next = pieces.get(i), sep = seps.get(i - 1);
            boolean sequence = sep.matches("(?is).*\\b(then|after that|afterwards|also|plus|next)\\b.*|\\s*[.;!?]+\\s*");
            double min = sequence ? 1.8 : 2.2;
            Parse lp = out.size() < MAX_PARTS - 1 ? clear(cur, min) : null, rp = lp == null ? null : clear(next, min);
            if (lp != null && rp != null && (sequence || lp.intent() != rp.intent() || lp.intent() == Intent.KNOW)) {      // "bring me iron and gold" is one fetch
                out.add(cur);
                cur = next;
            } else cur = cur + sep + next;
        }
        out.add(cur);
        return out;
    }

    /** The reading of a part, if it is a clear request on its own; else null. */
    private static Parse clear(String part, double min) {
        List<String> t = WispTalk.tokens(part);
        if (t.isEmpty()) return null;
        Parse p = WispTalk.parse(part);
        if (SLIGHT.contains(p.intent())) return null;
        return p.score() >= (t.size() >= 2 ? min : 2.6) ? p : null;
    }

    /**
     * {@code --cases file}: conversations, one message a line ({@code WANT<TAB>message}, WANT being INTENT or INTENT:words-it-stands-for), a blank line
     * between conversations. Each message is resolved against the ones before it, as in play.
     */
    public static void main(String[] args) throws java.io.IOException {
        if (args.length == 2 && args[0].equals("--cases")) {
            int n = 0, bad = 0;
            Frame f = new Frame();
            long now = 0;
            for (String line : java.nio.file.Files.readAllLines(java.nio.file.Path.of(args[1]))) {
                if (line.startsWith("#")) continue;
                if (line.isBlank()) {
                    f = new Frame();
                    continue;
                }
                String[] c = line.split("\t", 2);
                now += 20 * 5;
                Heard h = resolve(f, c[1], WispTalk.parse(c[1]), now);
                String[] want = c[0].split(":", 2);
                boolean ok = h.parse().intent().name().equals(want[0]) && (want.length < 2 || h.text().equals(want[1]));
                n++;
                if (!ok) bad++;
                System.out.println((ok ? "  ok   " : "  BAD  ") + String.format("%-34s -> %-9s %-7s %s", "'" + c[1] + "'", h.parse().intent(), h.how(), h.changed() ? "\"" + h.text() + "\"" : "") + (ok ? "" : "   (wanted " + c[0] + ")"));
                Intent in = h.parse().intent();
                if (in == Intent.COLOR) {                                   // as WispMind does: the colour it was is what "change back" returns to
                    String was = f.intent == Intent.COLOR ? WispContext.color(WispTalk.tokens(f.text)) : null;
                    f.prevColor = was == null ? "cyan" : was;
                }
                remember(f, in, h.text(), now);
            }
            System.out.println((n - bad) + " of " + n + " messages understood in context");
            return;
        }
        if (args.length == 2 && args[0].equals("--splits")) {          // lines: the parts it should find, " | " between them
            int n = 0, bad = 0;
            for (String line : java.nio.file.Files.readAllLines(java.nio.file.Path.of(args[1]))) {
                if (line.startsWith("#") || line.isBlank()) continue;
                String want = line.trim(), said = String.join(" and ", want.split(" \\| "));
                String[] c = line.split("\t", 2);
                if (c.length == 2) {
                    want = c[0];
                    said = c[1];
                }
                String got = String.join(" | ", split(said));
                n++;
                if (!got.equals(want)) bad++;
                System.out.println((got.equals(want) ? "  ok   " : "  BAD  ") + "'" + said + "' -> " + got + (got.equals(want) ? "" : "   (wanted " + want + ")"));
            }
            System.out.println((n - bad) + " of " + n + " messages split right");
            return;
        }
        Frame f = new Frame();
        for (String a : args) {
            Heard h = resolve(f, a, WispTalk.parse(a), 0);
            System.out.println(a + "  ->  " + h);
            remember(f, h.parse().intent(), h.text(), 0);
        }
    }
}
