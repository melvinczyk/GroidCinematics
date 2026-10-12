package com.groid.cinematics.lore.helvar.wisp;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Questions about what is around, read from the words alone ({@link WispScan} answers them): "is there a creeper around", "any mutant skeletons?",
 * "how many zombies are near me", "is the Wither around", "any bosses nearby", "what mobs are around", "threat report". Pure text:
 * {@code java WispScanAsk "any mutant skeletons?"}.
 */
final class WispScanAsk {
    private WispScanAsk() {}

    enum Kind {ONE, ALL, THREATS}

    /** {@code what}: the mob or kind named ("mutant skeleton", "boss"), for ONE. */
    record Q(Kind kind, String what, boolean count) {}

    private static final String NEAR = "(?: (?:around|nearby|near me|near us|near here|close|close by|close to me|around me|around here|around us|here|out there|in the area|in this area|in the vicinity|left|in here|still|in range|within range|around rn|near me rn))*";
    private static final Pattern THREATS = Pattern.compile("^(?:(?:give me |gimme |do |run |quick )?(?:a |the |your )?(?:threat|danger|status|safety|situation|enemy|mob) (?:report|check|scan|update|level)s?|sitrep|any threats" + NEAR
            + "|(?:is there |are there |anything |any )(?:dangerous|hostile|bad|scary|deadly)(?: things| mobs| stuff)?" + NEAR + "|(?:how )?(?:dangerous|safe) is it" + NEAR + "|what(?:s| is) (?:the )?threat(?: level)?)$");
    private static final Pattern ALL = Pattern.compile("^(?:what|which|what kind of|what sort of) (?:mobs|monsters|creatures|enemies|hostiles|things|animals|entities)(?: are| is)?(?: there)?" + NEAR.replace("*", "+") + "$"
            + "|^(?:list|name|count) (?:the |all )?(?:mobs|monsters|enemies)" + NEAR + "$|^what (?:mobs|monsters) (?:do you|can you) (?:see|sense|feel)" + NEAR + "$");
    private static final Pattern ONE = Pattern.compile("^(?:is there|are there|is|are|any|got any|see any|do you see|can you see|do you sense|can you sense|is there a|are there any)(?: an?| any| the| some)? (.+?)" + NEAR + "$");
    private static final Pattern COUNT = Pattern.compile("^how many (.+?)(?: are| is)?(?: there)?" + NEAR + "$");
    private static final Pattern WHERE = Pattern.compile("^(?:(?:where(?:s| is| are)|find|locate|search for|scan for|look for|track|hunt|point me to|show me|take me to|lead me to)(?: the)?(?: nearest| closest)?|(?:the )?(?:nearest|closest)) (.+?)" + NEAR + "$");
    private static final Pattern WHICH = Pattern.compile("^(?:what|which)(?: kind of)? (.+?)(?: is| are)?(?: the)?(?: nearest| closest| close| near| nearby| around)(?: me| us| here)?" + NEAR + "$");
    /** Things that are not mobs: a "where is ..." about these belongs to other readers (grave, bed, places). */
    private static final java.util.Set<String> NOT_MOBS = java.util.Set.of("my grave", "grave", "my bed", "bed", "home", "my home", "my house", "my base", "my stuff", "my things", "my items", "it", "that", "this", "my sword",
            "my pickaxe", "village", "a village", "the village", "fortress", "a fortress", "my chest", "chest", "everyone", "everybody", "anyone", "anybody", "someone", "somebody", "my dog", "my cat", "my horse", "my pet", "my wolf",
            "food", "water", "lava", "diamonds", "iron", "gold", "danger", "trouble", "help", "time", "you", "your", "it safe", "it dangerous");

    private static String plain(String text) {
        return text.toLowerCase(Locale.ROOT).replace("'", "").replace("’", "").replaceAll("[^a-z0-9 ]", " ").replaceAll("\\s+", " ").trim()
                .replaceAll("^(?:hey |yo |ok |so |um |wisp |please |quick |real quick )+", "").replaceAll(" (?:please|pls|wisp|lol|bro|right now|rn)$", "").trim();
    }

    /** What is asked about the surroundings, or null. {@code where}: also read "where is the nearest X" (only when X is surely a mob: the caller checks). */
    static Q read(String text) {
        String t = plain(text);
        if (t.isEmpty()) return null;
        if (THREATS.matcher(t).matches()) return new Q(Kind.THREATS, "", false);
        if (ALL.matcher(t).find()) return new Q(Kind.ALL, "", false);
        Matcher m;
        if ((m = COUNT.matcher(t)).matches()) return mob(m.group(1), true);
        if ((m = ONE.matcher(t)).matches()) return mob(m.group(1), false);
        return null;
    }

    private static final String ARMY_WORD = "(?:army|armies|host|hosts|horde|hordes|warband|war band|soldiers|troops|legion|camp|camps|war camp|banner|banners|his men|helvars (?:army|host|men|soldiers|forces|camp)|the enemy|enemy army)";
    private static final Pattern ARMY = Pattern.compile("^(?:(?:where|wheres|where is|where are|which way|what direction|how far|how close|how near|is|are|is there|are there|any|see any|do you see|can you see|do you sense|tell me where|show me|find|locate|point me to|take me to|lead me to|how far away)(?: is| are)?(?: the| an?| any| his| that)? (?:nearest |closest )?" + ARMY_WORD
            + "(?: is| are)?(?: coming| near| nearby| around| close| away| from here| from me| right now| now| at| still| left| going| headed| heading)*(?: [a-z ]{0,20})?|" + ARMY_WORD + " (?:where|nearby|near|around|location|status|report)|is (?:an? |the )?" + ARMY_WORD + " coming|(?:any|got any) (?:armies|hosts|camps) (?:near|nearby|around)(?: me| here)?)$");

    /** "Where is the army", "is there an army nearby", "how far is the camp": about Helvar's hosts and camps. */
    static boolean army(String text) {
        return ARMY.matcher(plain(text)).matches();
    }

    /** "Where is the nearest blaze", "find nearest miniboss": only a mob, which the caller makes sure of. */
    static String where(String text) {
        String p = plain(text);
        Matcher m = WHERE.matcher(p);
        if (!m.matches()) m = WHICH.matcher(p);
        if (!m.matches()) return null;
        String w = m.group(1).trim().replaceAll("^(?:of |any |the |some |a |an )", "").trim();
        return NOT_MOBS.contains(w) || w.startsWith("my ") ? null : w;
    }

    private static Q mob(String what, boolean count) {
        what = what.trim().replaceAll("^(?:of |any |the |some |a |an )", "");
        if (what.isEmpty() || NOT_MOBS.contains(what) || what.startsWith("my ") || what.split(" ").length > 4) return null;
        return new Q(Kind.ONE, what, count);
    }

    public static void main(String[] args) {
        for (String a : args) System.out.println(a + "  ->  " + read(a) + (where(a) != null ? "  where:" + where(a) : "") + (army(a) ? "  ARMY" : ""));
    }
}
