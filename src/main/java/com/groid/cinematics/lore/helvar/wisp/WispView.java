package com.groid.cinematics.lore.helvar.wisp;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Is a sentence asking the Wisp's opinion, and of what ({@link WispOpinion} answers)? Pure text: {@code java WispView "what do you think of me"}. */
final class WispView {
    private WispView() {}

    enum About {ME, REF, HERE, NAMED}

    enum Aspect {LIKE, LOVE, TRUST, ANNOY, GOOD, MAD, DANGER}

    /** {@code what}: the thing named (NAMED only). */
    record Ask(About about, Aspect aspect, String what) {}

    // ---------------------------------------------------------------- reading (pure text)

    private static final String REFS = "it|that|this|him|her|them|those|these|that thing|this thing|that guy|this guy|that one|this one|the boss|that boss|this boss|that mob|this mob|he|she|they";
    private static final String HERES = "this place|here|it here|this biome|this area|my base|my house|my build|this build|my home|my farm|this view|my castle|my tower|my room|this spot|my spot|the view|my village|my city|my builds";
    private static final Pattern THINK = Pattern.compile("(?:what|how) do (?:you|ya) (?:really |honestly |even )?(?:think|feel) (?:of|about|abt) (.+)|(?:whats|what is) your (?:honest )?(?:opinion|take|view) (?:of|on|about) (.+)"
            + "|(?:your )?(?:thoughts|opinions?) (?:on|about) (.+)|how do you (?:see|view|rate) (.+)|(?:rate|judge) (.+?)(?: out of 10| out of ten)?$|how (?:is|was) (.+) in your opinion");
    private static final Pattern BARE = Pattern.compile("^(?:so |and |well )?(?:what do you think|whats your opinion|thoughts|your thoughts|what do you reckon|opinion|any thoughts)$");
    private static final Pattern DO_YOU = Pattern.compile("(?:do|did) (?:you|ya) (?:even |really |still |actually )?(like|love|hate|trust|care about|care for|need|respect|dislike|enjoy|rate|mind|approve of) (.+)");
    private static final Pattern MAD = Pattern.compile("are you (?:still )?(?:mad|angry|upset|annoyed|cross|pissed|disappointed|sad) (?:at|with|about|in) me|did i (?:upset|annoy|hurt|disappoint|anger) you|are you (?:ok|okay|alright) with me");
    private static final Pattern AM_I = Pattern.compile("^(?:am i|was i|im i) (?:(?:a|an|the|your|being|really|too|so|kinda|kind of) )*(annoying|bothering you|bad|good|cool|favou?rite|friend|best friend|nice|mean|smart|dumb|stupid|funny|cute|weird|good player|bad player|noob|pro|good at this|bad at this|crazy|evil|kind|helpful|special|boring|fun|enough|a good person|good person|bad person|awesome|great|terrible|trash|the best|the worst|skilled|reckless|careful|brave|strong)\\b.*");
    private static final Pattern WE = Pattern.compile("^(?:are we) (?:still )?(friends|best friends|buddies|besties|cool|good|ok|okay|close|partners|a team|family)\\b.*|^what am i to you|^who am i to you|^what kind of (?:person|player) am i|^how good am i|^am i doing (?:good|well|ok|okay|alright)|^how am i doing as a player");
    private static final Pattern IS_REF = Pattern.compile("^(?:is|was|isnt) (it|that|he|she|this|that thing|that boss|this boss|that mob|that one|this one) (?:really |very |too |so |even )?(dangerous|scary|strong|tough|hard|bad|deadly|evil|weak|easy|nice|friendly|cute|hostile|a boss|worth it|worth fighting|beatable)\\b.*"
            + "|^should i (?:be scared of|be afraid of|worry about|fear|run from|fight|kill|attack|avoid) (it|that|him|her|them|that thing|that boss|this boss|this)$");
    private static final java.util.Set<String> ME = java.util.Set.of("me", "myself", "me as a player", "me as a person", "me honestly", "my playing", "my skills", "my skill", "how i play", "the way i play", "us", "our friendship", "me and you", "you and me");

    static String plain(String text) {
        return text.toLowerCase(Locale.ROOT).replace("'", "").replace("’", "").replaceAll("[^a-z0-9 ]", " ").replaceAll("\\s+", " ").trim()
                .replaceAll("^(?:hey |yo |ok |so |um |wisp |please |honestly |be honest |real talk |tell me )+", "").replaceAll(" (?:please|pls|wisp|lol|bro|honestly|tbh|be honest|really)$", "").trim();
    }

    private static Aspect aspect(String verbOrWord) {
        String w = verbOrWord;
        if (w.matches("love|need|care about|care for|cute|special|favou?rite|best friend|besties|family|close")) return Aspect.LOVE;
        if (w.matches("trust|respect|partners|a team|reckless|careful|brave")) return Aspect.TRUST;
        if (w.matches("annoying|bothering you|mind|boring|crazy|weird")) return Aspect.ANNOY;
        if (w.matches("hate|dislike|mean|evil|bad|bad person|terrible|trash|the worst|dumb|stupid")) return Aspect.MAD;
        if (w.matches("good|cool|smart|funny|good player|bad player|noob|pro|good at this|bad at this|awesome|great|the best|skilled|strong|rate|enough|fun|helpful|kind|nice|good person|a good person|how good am i|doing")) return Aspect.GOOD;
        return Aspect.LIKE;
    }

    private static Ask subject(String x, Aspect a) {
        x = x.trim().replaceAll(" (?:now|right now|so far|anyway|then|exactly|really|honestly|tbh|out of 10|out of ten|as a player)$", "").replaceAll("^(?:of |about |on )", "");
        if (x.isEmpty()) return null;
        if (ME.contains(x) || x.matches("me .*") && x.length() < 14) return new Ask(About.ME, a, "");
        if (x.matches(REFS)) return new Ask(About.REF, a, x);
        if (x.matches(HERES)) return new Ask(About.HERE, a, x);
        if (x.matches("you|yourself|wisps|being a wisp")) return null;                              // about itself: the self Q&A answers
        if (x.split(" ").length > 5) return null;
        return new Ask(About.NAMED, a, x.replaceAll("^(?:the |a |an |my |that |this )", ""));
    }

    /** The opinion asked for, or null if this is not asking one. */
    static Ask read(String text) {
        String t = plain(text);
        if (t.isEmpty()) return null;
        Matcher m;
        if (BARE.matcher(t).matches()) return new Ask(About.REF, Aspect.LIKE, "that");
        if ((m = MAD.matcher(t)).find()) return new Ask(About.ME, Aspect.MAD, "");
        if ((m = WE.matcher(t)).find()) return new Ask(About.ME, m.group(1) != null ? aspect(m.group(1)) : t.contains("good") || t.contains("doing") ? Aspect.GOOD : Aspect.LIKE, "");
        if ((m = AM_I.matcher(t)).matches()) return new Ask(About.ME, aspect(m.group(1)), "");
        if ((m = IS_REF.matcher(t)).find() && !t.matches(".* (?:here|around|around here|nearby|out there|now|tonight|outside)$")) return new Ask(About.REF, Aspect.DANGER, m.group(1) != null ? m.group(1) : m.group(2));   // "is it dangerous here" is about the place
        if ((m = DO_YOU.matcher(t)).find()) return subject(m.group(2), aspect(m.group(1)));
        if ((m = THINK.matcher(t)).find()) {
            for (int g = 1; g <= m.groupCount(); g++) if (m.group(g) != null) return subject(m.group(g), Aspect.LIKE);
        }
        return null;
    }

    public static void main(String[] args) {
        for (String s : args) System.out.println(s + "  ->  " + read(s));
    }
}
