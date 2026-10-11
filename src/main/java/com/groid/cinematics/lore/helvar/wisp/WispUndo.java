package com.groid.cinematics.lore.helvar.wisp;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Taking back what was just asked, read from the words alone ({@link WispMind} acts on it):
 * <ul>
 * <li>"wait nevermind", "cancel that", "scratch that", "I changed my mind", "undo that": whatever it last did is undone (a junk entry comes off the list, what it
 * fetched goes back, what it put away comes back out), or the job it is on stops.</li>
 * <li>"put it back", "put my gem dust back", "return the gem dust", "put the iron away", "I don't need it anymore": things go (back) into their chests.</li>
 * </ul>
 * Pure text: {@code java WispUndo "put my gem dust back"}.
 */
final class WispUndo {
    private WispUndo() {}

    private static final Pattern NEVERMIND = Pattern.compile("^(?:(?:oh |wait |hold on |hang on |no |nah |actually |ah |oops |sorry |um |uh |ok |okay |hmm |wisp )*)"
            + "(?:never ?mind|nvm|nm|cancel(?: that| it| this)?|scratch that|forget (?:that|it)|forget i said (?:that|anything)|undo(?: that| it| this)?|"
            + "i changed my mind|changed my mind|i take (?:that|it) back|dont do (?:that|it)|dont|not that|wrong one|i didnt mean (?:that|it)|"
            + "i was wrong|ignore (?:that|me)|no dont|reverse (?:that|it)|revert(?: that| it)?|take (?:that|it) back)"
            + "(?: (?:wisp|then|please|pls|lol|actually|thanks|sorry|i (?:want|need) (?:it|them|those|that)(?: back)?|keep (?:it|them)))*$");

    /** "wait nevermind", "cancel that", "scratch that", "I changed my mind": take back the last thing. */
    static boolean nevermind(String text) {
        return NEVERMIND.matcher(plain(text)).matches();
    }

    private static final String DET = "(?:my |the |that |those |these |this |all (?:the |my |of my |of the )?|some |any )*";
    private static final Pattern[] PUT = {
            Pattern.compile("^(?:put|place|stick|bring|take|carry) " + DET + "(.+?) back(?: (?:in|into|to) (?:the |my |its |their )?(?:chests?|barrels?|storage|place|spot|box))?$"),
            Pattern.compile("^(?:put|place|stick|bring|take|carry) back " + DET + "(.+?)$"),
            Pattern.compile("^(?:put|place|stick|store|stash|stow) " + DET + "(.+?) (?:away|in (?:the |my |a )?(?:chests?|barrels?|storage)|into (?:the |my |a )?(?:chests?|barrels?|storage))$"),
            Pattern.compile("^(?:put|store|stash|stow) away " + DET + "(.+?)$"),
            Pattern.compile("^return " + DET + "(.+?)(?: (?:to|in|into) (?:the |my )?(?:chests?|barrels?|storage))?$"),
            Pattern.compile("^(?:i )?(?:dont|do not|no longer) (?:need|want) " + DET + "(.+?) (?:anymore|any more|now)$")};
    /** What stands for "the last thing it brought": "put it back". */
    private static final Set<String> IT = Set.of("it", "them", "that", "those", "these", "this", "em", "it all", "them all", "everything you brought", "what you brought",
            "what you got", "what you got me", "what you fetched", "the stuff you brought", "stuff you brought");
    /** Not a thing: "put my stuff away" is the whole stash. */
    private static final Set<String> STUFF = Set.of("stuff", "things", "items", "everything", "inventory", "pack", "loot", "junk");

    /**
     * Things for the chests: null if this is not that; an empty list for "it" (what it last fetched); else the words naming the thing ("gem dust"). "Put my stuff away"
     * is not this (that is the stash).
     */
    static List<String> putBack(String text) {
        String t = plain(text);
        for (Pattern p : PUT) {
            Matcher m = p.matcher(t);
            if (!m.matches()) continue;
            String x = m.group(1).trim().replaceAll(" (?:please|pls|now|for me|wisp|thanks)$", "").trim();
            if (IT.contains(x)) return List.of();
            if (STUFF.contains(x) || x.isEmpty()) return null;
            List<String> words = new ArrayList<>();
            for (String w : x.split(" ")) if (!w.isBlank()) words.add(w);
            return words;
        }
        return null;
    }

    private static String plain(String text) {
        return text.toLowerCase(Locale.ROOT).replace("'", "").replace("’", "").replaceAll("[^a-z0-9 ]", " ").replaceAll("\\s+", " ").trim()
                .replaceAll("^(?:hey |yo |ok |okay |so |um |wisp |please |can you |could you |would you |will you |i want you to |i need you to |go )+", "")
                .replaceAll(" (?:please|pls|wisp|thanks|thank you|lol|bro)$", "").trim();
    }

    public static void main(String[] args) {
        for (String a : args) System.out.println(a + "  ->  nevermind=" + nevermind(a) + " putBack=" + putBack(a));
    }
}
