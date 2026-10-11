package com.groid.cinematics.lore.helvar.wisp;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * What a player tells the Wisp about themselves, read out of plain sentences: "my name is Nick", "call me Nick", "my favourite food is pizza", "I love building
 * castles", "I hate phantoms", "I have a dog named Rex", "I'm a builder", "I want to beat the Ender Dragon". Pure text: {@link #read} gives the facts, {@link #you}
 * turns them round to say back ("my sister" is "your sister"). Keeping them is {@link WispRecall}'s.
 */
public final class WispMemory {
    private WispMemory() {}

    /** NAME (value: the name), FAV (key: what, value: which), LIKE / HATE (value: the thing), PET (key: animal, value: its name), AM (value: what they are), GOAL (value: what they want). */
    public enum Kind {NAME, FAV, LIKE, HATE, PET, AM, GOAL}

    public record Fact(Kind kind, String key, String value) {}

    private static final String END = "(?=$| and | but | because | so | though | lol| haha| btw| ok)";
    private static final Pattern NAME = Pattern.compile("(?:^| )(?:my name is|my names|call me|im called|i am called|you can call me|people call me|my real name is|the names) ([a-z][a-z0-9_]{1,15})(?: [a-z][a-z0-9_]{1,15})?" + END);
    private static final Pattern FAV = Pattern.compile("(?:^| )my (?:favou?rite|fav|fave|most favou?rite) ([a-z]+(?: [a-z]+)?) (?:is|are|has to be|would be) (?:a |an |the )?([a-z0-9][a-z0-9 ]{0,30}?)" + END);
    private static final Pattern FAV2 = Pattern.compile("(?:^| )(?:i love|i like|i really like|i really love) ([a-z]+) (?:the most|best|more than anything)" + END);
    private static final Pattern LIKE = Pattern.compile("(?:^| )i (?:really |totally |absolutely |kinda |just |also )?(?:love|like|enjoy|adore|am into|m into|am a fan of|m a fan of|cant get enough of) ([a-z][a-z0-9 ]{1,40}?)" + END);
    private static final Pattern HATE = Pattern.compile("(?:^| )i (?:really |totally |absolutely |just |also )?(?:hate|dislike|cant stand|despise|dont like|do not like|loathe) ([a-z][a-z0-9 ]{1,40}?)" + END);
    private static final Pattern PET = Pattern.compile("(?:^| )(?:i have|i got|ive got|i own) (?:a |an )?(?:pet )?([a-z]+) (?:named|called|whose name is) ([a-z][a-z0-9_]{1,15})" + END);
    private static final Pattern PET2 = Pattern.compile("(?:^| )my ([a-z]+)s name is ([a-z][a-z0-9_]{1,15})" + END);
    private static final Pattern AM = Pattern.compile("(?:^| )(?:im|i am) (?:a|an) ([a-z]+(?: [a-z]+)?)" + END);
    private static final Pattern GOAL = Pattern.compile("(?:^| )(?:i want to|i wanna|i really want to|my goal is to|i am trying to|im trying to|i plan to|im going to|i will|one day i will|i hope to) ([a-z][a-z0-9 ]{3,50}?)" + END);

    /** Not things to keep: about the Wisp itself, or nothing at all. */
    private static final java.util.Set<String> NOT = java.util.Set.of("you", "u", "ya", "it", "that", "this", "them", "him", "her", "this game", "you wisp", "your", "yours", "yourself", "being here", "you so much", "you too", "you a lot",
            "this wisp", "my wisp", "the wisp", "wisps", "the game", "do", "go", "be", "die", "sleep", "leave", "know", "see", "have", "get", "play", "talk", "stay", "come", "help", "ask", "say", "eat", "it here", "doing this", "when", "talking", "chatting", "talking to you", "chatting with you", "you guys", "this place", "that idea");
    /** "I'm a ..." that says how they feel or what they are doing, not who they are. */
    private static final java.util.Set<String> NOT_AM = java.util.Set.of("bit", "little", "lot", "noob", "idiot", "mess", "failure", "loser", "genius", "god", "legend", "pro");

    static String plain(String text) {
        return text.toLowerCase(Locale.ROOT).replace("'", "").replace("’", "").replaceAll("[^a-z0-9_ ]", " ").replaceAll("\\s+", " ").trim();
    }

    private static boolean keep(String v) {
        String t = v.trim();
        if (t.length() < 2 || NOT.contains(t)) return false;
        for (String w : t.split(" ")) if (w.equals("you") || w.equals("your") || w.equals("u") || WispTalk.isName(w)) return false;           // about the Wisp, not about them
        return true;
    }

    /** The facts a sentence tells about the one who said it (empty if none). */
    public static List<Fact> read(String text) {
        String t = plain(text);
        List<Fact> out = new ArrayList<>();
        Matcher m = NAME.matcher(t);
        if (m.find() && !NOT.contains(m.group(1)) && !WispTalk.isName(m.group(1))) out.add(new Fact(Kind.NAME, "", m.group(1)));
        m = FAV.matcher(t);
        if (m.find() && keep(m.group(2))) out.add(new Fact(Kind.FAV, m.group(1), m.group(2).trim()));
        m = FAV2.matcher(t);
        if (out.stream().noneMatch(f -> f.kind == Kind.FAV) && m.find() && keep(m.group(1))) out.add(new Fact(Kind.FAV, "thing", m.group(1)));
        m = PET.matcher(t);
        if (m.find()) out.add(new Fact(Kind.PET, m.group(1), m.group(2)));
        else if ((m = PET2.matcher(t)).find() && !m.group(1).equals("favourite") && !m.group(1).equals("favorite")) out.add(new Fact(Kind.PET, m.group(1), m.group(2)));
        if (out.stream().noneMatch(f -> f.kind == Kind.FAV)) {
            m = LIKE.matcher(t);
            if (m.find() && keep(m.group(1))) out.add(new Fact(Kind.LIKE, "", m.group(1).trim()));
        }
        m = HATE.matcher(t);
        if (m.find() && keep(m.group(1))) out.add(new Fact(Kind.HATE, "", m.group(1).trim()));
        m = AM.matcher(t);
        if (m.find() && !NOT_AM.contains(m.group(1).split(" ")[0]) && keep(m.group(1)) && WispAffect.read(text) == null) out.add(new Fact(Kind.AM, "", m.group(1).trim()));
        m = GOAL.matcher(t);
        if (m.find() && keep(m.group(1)) && !m.group(1).matches("(?:go|eat|sleep|leave|quit|stop|log|sit|stay|rest|see|know|be|do|get|play|talk|come|find|make|craft|build|kill|have|ask|tell|turn|change|chat|hear|listen|watch|try|laugh|cry|smile|say|sort|give|send|fetch|bring|put|take|show|check|look)( .*)?")) out.add(new Fact(Kind.GOAL, "", m.group(1).trim()));    // "I want to go home" is a request, not a dream
        return out;
    }

    /** Their words said back to them: "my sister" is "your sister", "i" is "you", "myself" is "yourself". */
    public static String you(String s) {
        StringBuilder b = new StringBuilder();
        for (String w : s.split(" ")) {
            String x = switch (w) {
                case "my" -> "your";
                case "mine" -> "yours";
                case "myself" -> "yourself";
                case "i", "me" -> "you";
                case "im" -> "you're";
                case "am" -> "are";
                case "our" -> "your";
                case "we" -> "you";
                case "us" -> "you";
                default -> w;
            };
            b.append(b.length() == 0 ? "" : " ").append(x);
        }
        return b.toString();
    }

    /** {@code java WispMemory "sentence"...}: the facts each one tells. */
    public static void main(String[] args) {
        for (String a : args) System.out.println(a + "  ->  " + read(a));
    }
}
