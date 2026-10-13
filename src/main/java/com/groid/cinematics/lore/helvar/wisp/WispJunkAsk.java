package com.groid.cinematics.lore.helvar.wisp;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Talk about junk, read from the words alone ({@link WispJunk} acts on it): "I don't want to collect rotten flesh", "stop collecting seeds", "remove the
 * dirt from my inventory", "poisonous potatoes are junk"; "bones aren't junk anymore", "start picking up string again"; "what's on my junk list".
 * "Get rid of the dirt" is not junk at all, but a one-shot {@link Act#DISCARD}: it drops what they carry and changes no list (see {@link WispJunk}).
 * Pure text: {@code java WispJunkAsk "stop collecting rotten flesh"}.
 */
final class WispJunkAsk {
    private WispJunkAsk() {}

    enum Act {ADD, REMOVE, DISCARD, LIST, CLEAR, MENU, PURGE}

    /** {@code things}: the items named, as said ("rotten flesh", "seeds"). */
    record Q(Act act, List<String> things) {}

    private static final String MORE = "(?:any |anymore |any more |more |the |my |all the |all |of the |of my |those |these |that |this )*";
    private static final Pattern[] ADD = {
            Pattern.compile("^(?:i )?(?:dont|do not|never) (?:want|need|like)(?: to)?(?: (?:collect|pick up|pickup|keep|have|get|grab|carry|hold))? " + MORE + "(.+?)(?: anymore| any more| ever again| again)?$"),
            Pattern.compile("^(?:stop|quit|no more) (?:collecting|picking up|picking|grabbing|taking|getting|gathering|giving me|bringing me|keeping) " + MORE + "(.+?)(?: up)?(?: anymore| any more| for me)?$"),
            Pattern.compile("^(?:dont|never|do not) (?:collect|pick up|pickup|grab|take|gather|give me|bring me|keep) " + MORE + "(.+?)(?: up)?(?: anymore| any more| ever| for me)?$"),
            Pattern.compile("^remove " + MORE + "(.+?)(?: (?:from|out of|outta) (?:my )?(?:inventory|pockets|bag|stuff))?(?: for me)?$"),
            Pattern.compile("^(.+?) (?:is|are|counts as|count as) (?:just )?(?:junk|trash|garbage|rubbish|useless|worthless)$"),
            Pattern.compile("^(?:add|put) " + MORE + "(.+?) (?:to|on|in) (?:the |my )?(?:junk|trash)(?: list| pile)?$"),
            Pattern.compile("^(?:mark|make|count|treat) " + MORE + "(.+?) (?:as )?(?:junk|trash)$"),
            Pattern.compile("^(?:junk|trash) " + MORE + "(.+)$")};
    /** One-shot disposal: drop what they carry now; the list is not touched, so it is picked up again afterwards. */
    private static final Pattern[] DISCARD = {
            // The trailing "..., I don't want it" form first, so the lazy item group below does not swallow the clause.
            Pattern.compile("^(?:get rid of|throw out|throw away|chuck out|clear out|empty out|ditch|dump|toss out|toss|throw|bin) (?:the |my |these |those )?(.+?),? (?:i|i just|i only|i really) (?:dont|do not) (?:want|need) (?:it|them|those|that|these)$"),
            Pattern.compile("^(?:get rid of|throw out|throw away|throw|toss out|toss|dump|trash|bin|chuck out|chuck|ditch|clear out|empty out) " + MORE + "(.+?)(?: (?:from|out of|outta) (?:my )?(?:inventory|pockets|bag|stuff))?(?: for me)?$"),
            Pattern.compile("^(?:i )?(?:dont|do not) (?:want|need) " + MORE + "(.+?) (?:in|on|taking up space in) (?:my )?(?:inventory|pockets|bag|stuff)$")};
    private static final Pattern[] REMOVE = {
            Pattern.compile("^(.+?) (?:is not|isnt|arent|are not|aint) (?:junk|trash|garbage)(?: anymore| any more)?$"),
            Pattern.compile("^(?:start|resume|go back to|keep) (?:collecting|picking up|grabbing|taking|getting|gathering) " + MORE + "(.+?)(?: again| up again| up)?$"),
            Pattern.compile("^(?:i )?(?:want|need|like) " + MORE + "(.+?) again$"),
            Pattern.compile("^(?:you can |please )?(?:pick up|collect|grab) " + MORE + "(.+?) again$"),
            Pattern.compile("^(?:remove|take|delete|cross) " + MORE + "(.+?) (?:off|from|out of) (?:the |my )?(?:junk|trash)(?: list)?$"),
            Pattern.compile("^(?:unjunk|untrash) (.+)$"),
            Pattern.compile("^(?:no more|not|stop junking|dont junk|quit junking) " + MORE + "(.+?),? (?:i|actually i|cause i|because i) (?:want|need|like|use) (?:it|them|those|that|em|these)(?: back| after all)?$"),
            Pattern.compile("^(?:dont|do not|stop|quit) (?:junk|junking|trash|trashing) " + MORE + "(.+?)(?: anymore| any more)?$"),
            Pattern.compile("^(?:take|get|put) " + MORE + "(.+?) (?:off|out of) (?:the |my )?(?:junk|trash)(?: list| pile)?$"),
            Pattern.compile("^(?:i )?(?:want|need) " + MORE + "(.+?) (?:after all|again)$"),
            Pattern.compile("^(?:stop|quit|dont) (?:dropping|throwing out|throwing away|tossing|dumping|binning) " + MORE + "(.+?)(?: anymore| out)?$")};
    private static final Pattern LIST = Pattern.compile("^(?:whats|what is|what are|show me|show|list|tell me|read me)(?: on| in)? (?:my |the )?(?:junk|trash)(?: list| pile)?(?: is)?$|^(?:my |the )?junk list$"
            + "|^what (?:am i not|are you not|do you not|dont you|wont you) (?:collecting|picking up|letting me pick up|grabbing)$|^what do you (?:throw out|drop|toss|count as junk)$"
            + "|^(?:can i |could i |let me )?(?:see|view|check|open|display|get|pull up|bring up|look at|read|review) (?:me )?(?:my |the |our )?(?:whole |full |entire )?(?:junk|trash)(?: list| pile| items| things)?(?: please)?$"
            + "|^(?:show|list|display|read) (?:me )?(?:all )?(?:my |the )?(?:junk|trash)(?: list| pile| items| things)?(?: please)?$"
            + "|^(?:what|which) (?:junk|trash|items|things|stuff) (?:do i have|is|are|have i|did i)(?: (?:on|in) (?:my |the )?(?:junk|trash)(?: list| pile)?| junk| trash| marked(?: as)? (?:junk|trash))?$"
            + "|^(?:what|which) (?:items|things|stuff) (?:are|is) (?:on )?(?:my |the )?(?:junk|trash)(?: list)?$"
            + "|^(?:what|which) (?:are you|do you) (?:keeping|keep|stopping|stop) (?:away from me|me from (?:picking up|collecting|grabbing))$"
            + "|^how many (?:junk|trash)(?: items| things)?(?: do i have| are there)?$|^(?:junk|trash) (?:list )?(?:please|status)$|^(?:whats|what is) (?:in )?(?:my )?(?:junk|trash)$"
            + "|^(?:what|which) (?:is|are) (?:my |the )?(?:junk|trash)(?: items| things)?$|^(?:do i have|have i got) (?:any )?(?:junk|trash)(?: list)?$");
    private static final Pattern MENU = Pattern.compile("^(?:open |show |pull up |bring up |display |give |give me |show me |open up |let me see |let me open |can i see |i want (?:to see |to open |to use |to edit )?)?(?:the |my |a )?(?:junk|trash) (?:menu|gui|screen|window|manager|picker|selector|chooser|settings|options|editor|panel)(?: please)?$"
            + "|^(?:manage|edit|set up|setup|customi[sz]e|configure|change|update|pick|choose|select|decide|declare|mark|define|sort out|organi[sz]e) (?:my |the |what is |whats |what counts as |what i consider )?(?:junk|trash)(?: list| items| things| menu| settings)?(?: please)?$"
            + "|^(?:let me |i want to |i would like to |id like to |can i |could i |how do i |how can i |how do you |where do i )(?:pick|choose|select|declare|mark|set|define|manage|edit|decide|say|tell you|tell it|choose) (?:what is|whats|what counts as|which items are|which things are|what items are|what things are|what stuff is|items as|things as|stuff as|items to be|what i want as)? ?(?:junk|trash)(?: items| things| list)?(?: myself| menu| easily| in a menu| from a menu)?$"
            + "|^(?:what|which) (?:items|things|stuff) (?:can|could|may) (?:i|be|you) (?:mark|set|declare|make|put|choose|pick)?(?: as| on| in)? ?(?:the |my )?(?:junk|trash)(?: list)?$|^(?:what|which) (?:can|could) (?:i|be) (?:mark|set|declare|make|put)?(?: as| on| in)? ?(?:the |my )?(?:junk|trash)$"
            + "|^(?:mark|declare|set|choose|pick|select) (?:some |these |those |more )?(?:items|things|stuff) as (?:junk|trash)$|^(?:menu|gui|screen) (?:for|of|to pick|to choose|to manage) (?:my |the )?(?:junk|trash)(?: items| list)?$|^(?:declare|mark|set|choose|pick) (?:items |things |stuff )?(?:as )?(?:junk|trash) (?:from |in |with |using )?(?:a |the )?(?:menu|list|screen|gui)$|^(?:junk|trash) (?:list )?(?:menu|manager)$"
            + "|^(?:the |my |a )?(?:junk|trash)$");                                        // just "junk": straight to the screen
    /** The list itself wiped: it has to say "list" ("clear my junk list", "reset the junk list"), or be "nothing is junk". "Clear my junk" is the other thing: see {@link #PURGE}. */
    private static final Pattern CLEAR = Pattern.compile("^(?:clear|empty|reset|delete|wipe|forget|purge|flush|erase) (?:out )?(?:all )?(?:of )?(?:my |the )?(?:whole |entire |full )?(?:junk|trash) (?:list|pile)(?: please)?$|^(?:remove|take) (?:everything|all|all of it|it all) (?:off|from|out of) (?:my |the )?(?:junk|trash)(?: list)?$|^(?:nothing is|nothings) junk(?: anymore)?$");
    /** Throw out the junk they carry: "clear my junk", "dump my junk", "get rid of my junk", "empty my trash", "clean out the junk from my inventory". The list is untouched. */
    private static final Pattern PURGE = Pattern.compile("^(?:clear|empty|clean|cleanse|clean out|clear out|empty out|dump|drop|toss|throw out|throw away|throw|bin|ditch|chuck|chuck out|get rid of|trash|delete|purge|flush|discard|remove|take out|take) (?:out )?(?:all )?(?:of )?(?:my |the |all my |all the |any )?(?:junk|trash|garbage|rubbish|crap|clutter)(?: items| stuff| things| pile)?(?: (?:from|out of|outta|in|off|on) (?:my )?(?:inventory|pockets|bag|pack|backpack|stuff|me))?(?: please| now)?$"
            + "|^(?:junk|trash) (?:my |the )?(?:inventory|pockets|bag|pack)$|^(?:clear|clean|empty) (?:out )?(?:my |the )?(?:inventory|pockets|bag|pack) (?:of )?(?:the |my )?(?:junk|trash|garbage|rubbish)$");
    /** Words that are never an item: "stop collecting" alone is a pause, "I don't want to collect anything" too. */
    private static final java.util.Set<String> NOT_THINGS = java.util.Set.of("it", "that", "this", "them", "things", "stuff", "anything", "everything", "drops", "drop", "loot", "items", "item", "my stuff", "my things",
            "my drops", "my loot", "up", "now", "me", "you", "for me", "for a while", "for now", "it up", "them up", "that up", "help", "healing", "healing me", "to", "the", "my inventory", "inventory", "my items",
            "me anything", "me things", "around", "here", "anymore", "any more");

    private static String plain(String text) {
        return text.toLowerCase(Locale.ROOT).replace("'", "").replace("’", "").replaceAll("[^a-z0-9 ,]", " ").replaceAll("\\s+", " ").trim()
                .replaceAll("^(?:hey |yo |ok |so |um |wisp |please |can you |could you |would you |will you |i want you to |i need you to )+", "").replaceAll(" (?:please|pls|wisp|thanks|thank you|lol|bro)$", "").trim();
    }

    static Q read(String text) {
        String t = plain(text);
        if (t.isEmpty()) return null;
        if (MENU.matcher(t).matches()) return new Q(Act.MENU, List.of());
        if (CLEAR.matcher(t).matches()) return new Q(Act.CLEAR, List.of());
        if (PURGE.matcher(t).matches()) return new Q(Act.PURGE, List.of());
        if (LIST.matcher(t).matches()) return new Q(Act.LIST, List.of());
        Q q = match(t, REMOVE, Act.REMOVE);
        if (q != null) return q;
        q = match(t, DISCARD, Act.DISCARD);          // "get rid of the dirt": drop it now, but do not list it
        return q != null ? q : match(t, ADD, Act.ADD);
    }

    private static Q match(String t, Pattern[] ps, Act act) {
        for (Pattern p : ps) {
            Matcher m = p.matcher(t);
            if (!m.matches()) continue;
            List<String> things = new ArrayList<>();
            for (String part : m.group(1).split(",| and | or |&")) {
                String x = part.trim().replaceAll("^(?:and |or |also )", "").replaceAll(" (?:anymore|any more|again|for me|either)$", "").trim();
                if (!x.isEmpty() && !NOT_THINGS.contains(x)) things.add(x);
            }
            if (!things.isEmpty()) return new Q(act, things);
        }
        return null;
    }

    public static void main(String[] args) {
        for (String a : args) System.out.println(a + "  ->  " + read(a));
    }
}
