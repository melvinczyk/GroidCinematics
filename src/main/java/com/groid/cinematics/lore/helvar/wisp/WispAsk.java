package com.groid.cinematics.lore.helvar.wisp;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** What kind of game-knowledge question a sentence is, and about what ({@link WispKnowledge} answers it). Pure text. */
final class WispAsk {
    private WispAsk() {}

    enum Ask {DROPS, SOURCE, SPAWN, ENCHANT, USES, MOB, HOWGET}

    /** {@code what}: the thing asked about, as said ("ender pearls", "a blaze"). */
    record Question(Ask ask, String what) {}
    private static final Pattern[][] PATTERNS = {
            {Pattern.compile("(?<![a-z])what (?:does|do|did|will) (?:a |an |the )?(.+?) drop"), Pattern.compile("(?<![a-z])what (?:loot|drops|items) (?:does|do|from|can i get from) (?:a |an |the )?(.+)"),
                    Pattern.compile("(?<![a-z])(?:a |an |the )?(.+?) drops? what"), Pattern.compile("(?<![a-z])what do i get (?:from|for) (?:killing )?(?:a |an |the )?(.+)")},
            {Pattern.compile("(?<![a-z])(?:what|who|which mobs?|which mob) drops? (?:a |an |the )?(.+)"), Pattern.compile("(?<![a-z])where (?:do|does|can) (?:i|you|we) (?:get|find|obtain|farm) (?:a |an |some |the )?(.+)"),
                    Pattern.compile("(?<![a-z])where (?:do|does) (?:a |an |the )?(.+?) come from"), Pattern.compile("(?<![a-z])where (?:to|can i) (?:get|find|farm) (?:a |an |some |the )?(.+)")},
            {Pattern.compile("(?<![a-z])where (?:do|does|can i find|to find|are|is) (?:a |an |the )?(.+?) (?:spawn|spawns|live|lives|found|be found)"), Pattern.compile("(?<![a-z])what biomes? (?:do|does|can) (?:a |an |the )?(.+?) (?:spawn|live)"),
                    Pattern.compile("(?<![a-z])(?:where|how) (?:do|does|can) (?:a |an |the )?(.+?) spawn")},
            {Pattern.compile("(?<![a-z])what (?:does|do|is|is the) (?:the )?(.+?) (?:enchant(?:ment)?)? ?(?:do|does|for)$"), Pattern.compile("(?<![a-z])what is (?:the )?(.+?) enchant(?:ment)?"), Pattern.compile("(?<![a-z])(?:max|maximum|highest) level (?:of|for) (.+)"),
                    Pattern.compile("(?<![a-z])what can (?:i|you) put (.+?) on")},
            {Pattern.compile("(?<![a-z])what (?:is|are) (?:a |an |the )?(.+?) (?:used|good|useful) for"), Pattern.compile("(?<![a-z])what can (?:i|you) (?:make|craft|do|build) with (?:a |an |some |the |my )?(.+)"),
                    Pattern.compile("(?<![a-z])(?:uses|use) (?:for|of) (?:a |an |the )?(.+)"), Pattern.compile("(?<![a-z])what (?:needs|uses|takes) (?:a |an |the )?(.+)")},
            {Pattern.compile("(?<![a-z])how (?:much|many) (?:health|hearts|hp) (?:does|do|has) (?:a |an |the )?(.+?)(?: have| got)?$"), Pattern.compile("(?<![a-z])how (?:strong|tough|hard|dangerous|scary) is (?:a |an |the )?(.+)"),
                    Pattern.compile("(?<![a-z])is (?:a |an |the )?(.+?) (?:hostile|dangerous|friendly|passive|neutral|aggressive|safe)"), Pattern.compile("(?<![a-z])how (?:hard|much) (?:does|do) (?:a |an |the )?(.+?) hit")},
            {Pattern.compile("(?<![a-z])how (?:do|can|would|should) (?:i|you|we) (?:get|obtain|acquire|find) (?:a |an |some |the |more )?(.+)"), Pattern.compile("(?<![a-z])how to (?:get|obtain|find) (?:a |an |some |the |more )?(.+)")},
    };
    private static final Ask[] ASKS = {Ask.DROPS, Ask.SOURCE, Ask.SPAWN, Ask.ENCHANT, Ask.USES, Ask.MOB, Ask.HOWGET};
    /** What they cannot mean as a thing ("how do I get home", "how do I get there"). */
    private static final java.util.Set<String> NOT_THING = java.util.Set.of("home", "back", "there", "here", "out", "up", "down", "to", "better", "good", "rich", "started", "it", "that", "this", "them", "him", "her", "you",
            "the nether", "the end", "my stuff", "my grave", "my items", "my bed", "i", "me", "we", "my health", "my hp", "it here", "my house", "my base", "my things", "my gear", "my loot");

    private static String plain(String text) {
        return text.toLowerCase(Locale.ROOT).replace("'", "").replace("’", "").replaceAll("[^a-z0-9 ]", " ").replaceAll("\\s+", " ").trim()
                .replaceAll("^(?:hey |yo |ok |so |um |wisp |please )+", "").replaceAll(" (?:please|pls|wisp|again|exactly|anyway|lol|bro)$", "");
    }

    /** Is this a question the game's own data answers? (For the parser: a cue that outbids a fetch or a waypoint.) */
    static boolean asks(String text) {
        String t = plain(text);
        for (Pattern[] ps : PATTERNS) for (Pattern pt : ps) {
            Matcher m = pt.matcher(t);
            if (m.find() && thing(m.group(1).trim())) return true;
        }
        return false;
    }

    /** Could this be the name of a thing, not "you", "my ...", "this place", "i have left"? */
    private static boolean thing(String what) {
        return !NOT_THING.contains(what) && !what.matches("(?:you|your|my|i|me|this|that|these|those|it|its|here|there|back|home|out|away|up|down|to|into|rid)(?: .*)?|(?:the )?(?:area|place|spot|room|cave|base|house|world)");
    }

    /** Every reading of the sentence as a question, most likely first. */
    static java.util.List<Question> read(String text) {
        String t = plain(text);
        java.util.List<Question> out = new java.util.ArrayList<>();
        for (int i = 0; i < PATTERNS.length; i++)
            for (Pattern pt : PATTERNS[i]) {
                Matcher m = pt.matcher(t);
                if (!m.find()) continue;
                String what = m.group(1).trim().replaceAll(" (?:in minecraft|in this game|in the game|usually|normally)$", "");
                if (thing(what)) out.add(new Question(ASKS[i], what));
            }
        return out;
    }
}
