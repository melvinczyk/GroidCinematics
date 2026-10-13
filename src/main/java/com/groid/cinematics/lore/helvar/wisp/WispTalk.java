package com.groid.cinematics.lore.helvar.wisp;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * What a player said to the Wisp, understood without any model: the text is lowercased and split into words, and each {@link Intent} owns a few cue
 * phrases that are looked for in it (a word may be a typo or a speech-to-text slip away: edit distance 1, or 2 for long words; a plural tail that the typo
 * ate is put back, so {@code whayts} reads as {@code whats}; short words may gain or lose exactly one letter, {@code lik} as {@code like} and {@code eyou}
 * as {@code you}, but they never swap letters at equal length). The best-scoring intent wins; a structure or a topic named in the sentence is its slot.
 * Pure text in, pure data out (no Minecraft here), so it costs
 * microseconds, and anything that can produce a transcript (chat today, a speech-to-text service tomorrow) can feed it.
 */
public final class WispTalk {
    public enum Intent {
        HELLO, THANKS, SORRY, INSULT, STATUS, ALERT, STATS, WHEREAMI, TALLY, GOODBYE, GO_AWAY, SILENCE, NEVER, YES, NO, ACK, LAUGH, CHAT, WAYPOINT_SET, WAYPOINT_FORGET, WAYPOINT_LIST, WAYPOINT_GO, COME, STAY, CHATTY, HEAT, GRAVE, HOME, LOCATE, GIFT, FETCH, WHATISTHAT, PING, MOBCHECK, THREATS, TIME, WEATHER, HELP, JOKE, WHO, HOWRU, MORE, LORE, STOP, PAUSE, RESUME, AROUND, PLAYERS, STASH, UNDO, SETTINGS, COOLDOWN, COLOR, STAT, WEAR, FIND, CHESTLOOK, TIMER, RECIPE, PROGRESS, BOSSCOUNT, DAYS, ITEMINFO, PACKSPACE, PHOTO, TRICK, IMPRESSION, SORT, GIVE_TO, KNOW, FEEL, TELL, RECALL, FORGET, PRESENT, OPINION, ADVICE, JUNK, PUTBACK, BATTLE, SWAP, WOUNDS, UNKNOWN
    }

    /** {@code slot}: the structure id or lore topic the sentence names (or ""); {@code guess}: for UNKNOWN, the intent it nearly was (or null). */
    public record Parse(Intent intent, String slot, double score, Intent guess) {}

    private record Cue(Intent intent, double weight, String[] words, String text) {}

    private static final java.util.Set<String> NAMES = java.util.Set.of("wisp", "wips", "whisp", "wisb", "wizp");
    /** Real words close to its name that are not it. */
    private static final java.util.Set<String> NOT_NAMES = java.util.Set.of("wish", "wise", "wasp", "wisps", "whip", "wimp", "wit", "wits", "win", "wins", "wip", "risp", "crisp", "lisp", "wisk", "wiki", "wick", "wist", "wisdom", "with", "wipe", "wire", "wine", "wind", "will", "wild", "wilt", "witch", "wipes");

    /** Is this word its name, however it was typed ("wisp", "wsip", "wispp", "whisp", "wisop")? */
    static boolean isName(String w) {
        if (NAMES.contains(w)) return true;
        if (w.length() < 3 || w.length() > 7 || NOT_NAMES.contains(w) || w.charAt(0) != 'w' && w.charAt(0) != 'v' && w.charAt(0) != 'q') return false;
        return distance(w, "wisp") <= 1 || distance(w, "whisp") <= 1;
    }
    /** Words that carry nothing for meaning: slang address and hedges ("bro", "bruh", "lowkey", "um"), dropped on both sides before cues are matched. */
    private static final java.util.Set<String> FILLER = new java.util.HashSet<>(java.util.Arrays.asList(
            "bro", "bruh", "bru", "brah", "brother", "bruv", "dude", "dud", "fam", "mate", "bud", "buddy", "homie", "chief", "bestie", "twin", "gang", "lowkey", "highkey", "ngl", "tbh", "imo", "imho", "literally", "actually",
            "nigga", "niggas", "nigger", "niggers", "nigguh", "niggah", "nigg", "nga", "ngga", "nigha", "nibba", "nibbas", "boi", "boii", "champ", "lad", "bruddah", "brotha", "bruvva", "blud", "sista", "bossman", "boyo", "amigo", "hermano", "bruhh", "bruhhh", "broo", "brooo", "bruhs", "bros", "broski", "brosky", "brodie", "bruda", "brudda", "breh", "bredda", "youngin", "yungin", "shawty", "fella", "fellas", "bruther", "brudder", "bruh", "bro", "basically", "honestly", "tf", "fucking", "fuckin", "freaking", "damn", "dang", "shit", "fuck", "really", "very", "kinda", "sorta", "just", "um", "umm", "erm", "er", "yknow", "ykno", "idk", "man", "mans", "g", "sir", "dawg", "bozo"));
    /** Slang ways of addressing someone, whatever the word (including the n-word variants): never an insult by themselves, so "my nigga" is warm and "fuck you nigga" is rude by the rest of it. */
    private static final java.util.Set<String> ADDRESS = new java.util.HashSet<>(java.util.Arrays.asList(
            "bro", "bruh", "bru", "brah", "brother", "bruv", "dude", "fam", "mate", "bud", "buddy", "homie", "bestie", "twin", "gang", "dawg", "g", "nigga", "niggas", "nigger", "niggers", "nigguh", "niggah", "nigg", "nga", "ngga", "nigha", "nibba",
            "boi", "boii", "bruhh", "bruhhh", "broo", "brooo", "broski", "brosky", "brodie", "bruda", "brudda", "breh", "bredda", "brotha", "bruddah", "blud", "bruther", "brudder", "bros", "bruhs", "champ", "lad", "amigo", "hermano", "fella"));
    /** An address word, misspelt or not ("niga", "nigaa", "bruhh", "homei"). */
    private static boolean isAddress(String w) {
        if (ADDRESS.contains(w)) return true;
        if (w.length() < 4) return false;
        for (String a : new String[]{"nigga", "bruh", "homie", "buddy", "dawg", "bestie"}) if (distance(w, a) <= 1) return true;
        return false;
    }
    /** Slang, shorthand and misspellings, put right before matching. */
    private static final Map<String, String> SLANG = new java.util.HashMap<>();
    /** Words that turn what follows round ("don't leave", "not now"); "no" and "nah" are not here: "no, go away" is a refusal followed by an order. */
    private static final java.util.Set<String> NEGATORS = new java.util.HashSet<>(java.util.Arrays.asList(
            "dont", "didnt", "doesnt", "wont", "wouldnt", "shouldnt", "couldnt", "cant", "not", "never", "aint", "isnt", "arent", "wasnt", "dnt"));
    /** What a negated request means instead: "don't shut up" is a wish for company. */
    private static final Map<Intent, Intent> NEG_FLIP = new EnumMap<>(Intent.class);

    static {
        String[][] pairs = {{"u", "you"}, {"ur", "your"}, {"inv", "inventory"}, {"invy", "inventory"}, {"invo", "inventory"}, {"tysm", "thanks"}, {"tyvm", "thanks"}, {"thnx", "thanks"}, {"thanx", "thanks"}, {"youre", "you"}, {"urself", "yourself"}, {"r", "are"}, {"wat", "what"}, {"wut", "what"}, {"wht", "what"}, {"whts", "whats"}, {"wher", "where"}, {"whr", "where"}, {"wen", "when"},
                {"hw", "how"}, {"abt", "about"}, {"bc", "because"}, {"cuz", "because"}, {"coz", "because"}, {"dis", "this"}, {"dat", "that"}, {"da", "the"}, {"tha", "the"}, {"wid", "with"}, {"wit", "with"}, {"dem", "them"}, {"em", "them"},
                {"plz", "please"}, {"pls", "please"}, {"plss", "please"}, {"rn", "now"}, {"atm", "now"}, {"tho", "though"}, {"thru", "through"}, {"gimme", "give me"}, {"lemme", "let me"}, {"gonna", "going"}, {"wanna", "want"}, {"gotta", "got"},
                {"dunno", "dont know"}, {"idc", "dont care"}, {"smth", "something"}, {"sth", "something"}, {"sumn", "something"}, {"sumthin", "something"}, {"somethin", "something"}, {"nothin", "nothing"}, {"nvm", "nevermind"}, {"nevamind", "nevermind"},
                {"wtf", "what"}, {"wth", "what"}, {"hlp", "help"}, {"hep", "help"}, {"hlep", "help"}, {"halp", "help"}, {"hurtin", "hurting"}, {"dyin", "dying"}, {"lookin", "looking"}, {"comin", "coming"}, {"goin", "going"}, {"gettin", "getting"}, {"pickin", "picking"},
                {"collectin", "collecting"}, {"followin", "following"}, {"talkin", "talking"}, {"doin", "doing"}, {"waitin", "waiting"}, {"helpin", "helping"}, {"grabbin", "grabbing"}, {"gatherin", "gathering"}, {"yh", "yeah"}, {"ye", "yeah"},
                {"yeh", "yeah"}, {"yea", "yeah"}, {"yus", "yes"}, {"yass", "yes"}, {"noo", "no"}, {"ayoo", "ayo"}, {"yoo", "yo"}, {"heyy", "hey"}, {"hii", "hi"}, {"nay", "no"}, {"naw", "nah"}, {"k", "ok"}, {"kk", "ok"}, {"okie", "ok"}, {"okey", "ok"}, {"oke", "ok"}, {"alr", "alright"}, {"ight", "aight"},
                {"imma", "i will"}, {"ima", "i will"}, {"bout", "about"}, {"cos", "because"}, {"tmrw", "tomorrow"}, {"mins", "minutes"}, {"min", "minute"}, {"sec", "second"}, {"secs", "seconds"}, {"hrs", "hours"}, {"hr", "hour"},
                {"dnt", "dont"}, {"doesn", "doesnt"}, {"didn", "didnt"}, {"cannot", "cant"}, {"cannt", "cant"}, {"cnt", "cant"}, {"wnt", "wont"}, {"nd", "and"}, {"n", "and"}, {"stahp", "stop"}, {"stap", "stop"}, {"quit", "stop"},
                {"stopp", "stop"}, {"shutup", "shut up"}, {"shaddup", "shut up"}, {"leavee", "leave"}, {"cmon", "come on"}, {"c'mon", "come on"}, {"comeon", "come on"}, {"omw", "on my way"},
                {"wyd", "what are you doing"}, {"whatcha", "what are you"}, {"watcha", "what are you"}, {"whatchu", "what are you"}, {"whatsup", "whats up"}, {"whatup", "whats up"}, {"hbu", "how about you"}, {"wbu", "how about you"}, {"hru", "how are you"}, {"howru", "how are you"}, {"wru", "where are you"}};
        for (String[] p : pairs) SLANG.put(p[0], p[1]);
        NEG_FLIP.put(Intent.GO_AWAY, Intent.STAY);
        NEG_FLIP.put(Intent.GOODBYE, Intent.STAY);
        NEG_FLIP.put(Intent.SILENCE, Intent.CHATTY);
        NEG_FLIP.put(Intent.STAY, Intent.GO_AWAY);
        NEG_FLIP.put(Intent.CHATTY, Intent.SILENCE);
        NEG_FLIP.put(Intent.COME, Intent.GO_AWAY);
        NEG_FLIP.put(Intent.FETCH, Intent.PAUSE);
        NEG_FLIP.put(Intent.GIFT, Intent.NO);
        NEG_FLIP.put(Intent.WAYPOINT_SET, Intent.NO);
        NEG_FLIP.put(Intent.THANKS, Intent.INSULT);
        NEG_FLIP.put(Intent.YES, Intent.NO);
    }

    /** "what's around me", "look around", "anything nearby": a survey of everything near, not a hunt for one kind of mob. */
    private static final java.util.regex.Pattern AROUND_RX = java.util.regex.Pattern.compile(
            "(?:(?:what|whats|what is|what are|what all|what else) (?:is |are )?(?:around|nearby|near|close|out there|in there|here|going on around|lurking around|up around)(?: me| us| here| now)?"
                    + "|(?:look|scan|check|survey|have a look|take a look|see|peek) (?:around|nearby|out)(?: me| us| here| for me)?"
                    + "|(?:anything|anyone|anybody|something|someone|stuff|things|any) (?:around|nearby|near|close|out there)(?: me| us| here)?"
                    + "|(?:what do you|what can you|do you) (?:see|sense|feel|notice|detect)(?: around| nearby| near)?(?: me| us| here)?(?: right now)?"
                    + "|(?:whats|what is) (?:going on|happening|up) (?:around|near|nearby)(?: me| us| here)?"
                    + "|(?:whats|what is) (?:in|on) (?:my|the) (?:area|surroundings|vicinity)|my surroundings|(?:describe|tell me about) (?:my|the) (?:area|surroundings))(?: (?:please|now|right now|for me))?");

    private record Rx(Intent intent, double weight, java.util.regex.Pattern pattern) {}

    /** Regex cues ({@code R|INTENT|weight|regex} in the lexicon): matched against the sentence after slang is put right, for shapes a word list cannot say ("what(s| is) (up|good)"). */
    static final List<Rx> REGEXES = new ArrayList<>();

    static void rx(Intent i, double w, String regex) {
        try {
            REGEXES.add(new Rx(i, Math.min(w, 1.2), java.util.regex.Pattern.compile("(?<![a-z0-9])(?:" + regex + ")(?![a-z0-9])")));
        } catch (java.util.regex.PatternSyntaxException ignored) {
        }
    }

    static final List<Cue> CUES = new ArrayList<>();
    /** Phrases learned in play ({@link WispLearn}), added while other threads may be reading: kept apart from the written ones. */
    static final List<Cue> LEARNED = new java.util.concurrent.CopyOnWriteArrayList<>();

    /** A phrase learned in play: false if those words already belong to another intent. */
    static boolean learn(Intent i, double w, String phrase) {
        String[] words = match(tokens(phrase)).toArray(new String[0]);
        Intent owner = OWNER.get(String.join(" ", words));
        if (words.length == 0 || owner != null && owner != i) return false;
        LEARNED.add(new Cue(i, w, words, phrase));
        return true;
    }
    static final Map<String, String> TALLIES = new java.util.LinkedHashMap<>();
    static final Map<String, String> CHATS = new java.util.LinkedHashMap<>();
    static final Map<String, String> STRUCTURES = new java.util.LinkedHashMap<>(), TOPICS = new java.util.LinkedHashMap<>(), GIFTS = new java.util.LinkedHashMap<>();
    private static final String[] LOCATE_WORDS = {"is there", "are there", "any", "where", "find", "nearest", "closest", "locate", "direction", "far", "which way", "way to", "take me"};

    private static final java.util.Map<String, Intent> OWNER = new java.util.HashMap<>();             // words -> the intent that claimed them first
    static final List<String> CLASHES = new ArrayList<>();
    private static final java.util.Map<String, Integer> CUE_AT = new java.util.HashMap<>();       // (intent, words) -> its place in CUES: the same phrase twice is one cue

    static void cue(Intent i, double w, String... phrases) {
        for (String p : phrases) {
            String[] words = match(tokens(p)).toArray(new String[0]);
            String same = String.join(" ", words), key = i + ":" + same;
            if (words.length < p.trim().split("\\s+").length && words.length <= 1) CLASHES.add(i + " <- '" + p + "' shrinks to one word '" + same + "'");
            Intent owner = OWNER.putIfAbsent(same, i);
            if (owner != null && owner != i) {                       // the same words already mean something else: the first to claim them keeps them
                CLASHES.add(i + " <- '" + p + "' means " + owner + " already");
                continue;
            }
            Integer at = CUE_AT.get(key);
            if (at != null) {
                if (CUES.get(at).weight < w) CUES.set(at, new Cue(i, w, words, p));
                continue;
            }
            CUE_AT.put(key, CUES.size());
            CUES.add(new Cue(i, w, words, p));
        }
    }

    /**
     * Words as they are compared against cues: slang put right ("u" is "you"), filler dropped ("bro", "lowkey"), letters stretched for effect squeezed
     * ("heyyyy", "ayoooo" are "hey", "ayo"), applied to cues and to what was said alike, so the two meet halfway.
     */
    static List<String> match(List<String> words) {
        List<String> out = new ArrayList<>();
        String prev = "";
        for (String w : words) {
            String fixed = SLANG.getOrDefault(w, w);
            if ((isAddress(w) || w.equals("man") || w.equals("guy")) && (prev.equals("my") || prev.equals("mah") || prev.equals("mai")) && !out.isEmpty() && (out.get(out.size() - 1).equals("my") || out.get(out.size() - 1).equals("mah") || out.get(out.size() - 1).equals("mai"))) {      // "my bro", "my nigga": a warm word, not filler
                out.set(out.size() - 1, "mybro");
                prev = w;
                continue;
            }
            prev = w;
            for (String x : fixed.split(" ")) {
                if (x.isEmpty() || FILLER.contains(x) || x.length() >= 5 && isAddress(x)) continue;
                out.add(squeeze(x));
            }
        }
        return out;
    }

    /** A letter held three times or more shrinks to one ("sooo" is "so", "heyyyy" is "hey", "helloooo" is "hello"); a real double ("off", "all") is left alone. */
    static String squeeze(String w) {
        if (w.length() < 3) return w;
        StringBuilder b = new StringBuilder(w.length());
        for (int i = 0; i < w.length(); ) {
            char c = w.charAt(i);
            int j = i;
            while (j < w.length() && w.charAt(j) == c) j++;
            int run = j - i;
            if (Character.isDigit(c)) b.append(w, i, j);
            else b.append(c).append(run == 2 ? String.valueOf(c) : "");
            i = j;
        }
        return b.toString();
    }

    static {
        cue(Intent.HELLO, 2, "hello", "greetings", "good morning", "good evening", "hullo", "howdy");
        cue(Intent.HELLO, 1.5, "hi", "hey", "yo", "sup", "hiya");
        // slang: "AYO WISP" is a hello, not a cry for help
        cue(Intent.HELLO, 2, "ayo", "ayyo", "ayooo", "ayyy", "aye", "oi", "oy", "oi oi", "heyo", "hey there", "hi there", "hello there", "hey you", "wsg", "wassup", "wazzup", "whaddup", "wsup", "whats good",
                "ello", "hola", "ahoy", "psst", "pssst", "yoo", "yooo", "yoyo", "heyy", "heyyy", "hii", "hiii", "helloo", "hellooo", "hey buddy", "hey pal", "yo yo", "greeting", "ey", "eyo", "wb", "welcome back",
                "good to see you", "long time no see", "miss me");
        cue(Intent.THANKS, 2, "thanks", "thank you", "thx", "cheers", "good job", "well done", "nice one", "appreciate it", "love you", "ty", "tysm", "thanks a lot", "thank you so much", "much appreciated", "youre the best", "best wisp", "good wisp", "goat", "youre a legend", "legend", "gg", "wp", "pog", "poggers", "based", "clutch",
                "lifesaver", "saved me", "youre great", "youre amazing", "youre cute", "i love you", "ily", "good boy", "good girl", "proud of you");
        cue(Intent.SORRY, 2.2, "sorry", "im sorry", "my bad", "apologies", "i apologise", "forgive me", "didnt mean it");
        cue(Intent.INSULT, 1.8, "stupid", "dumb", "useless", "idiot", "hate you", "worthless", "trash", "garbage", "bad wisp", "you suck", "shut your face", "ugly", "lame", "cringe", "mid", "clown", "noob", "ratio", "shut your mouth", "youre trash", "youre dumb", "youre useless", "youre annoying", "loser", "pathetic", "i hate you", "hate your guts", "i hate this wisp", "go to hell", "screw you", "you piss me off", "you are annoying", "youre the worst", "worst wisp", "worst helper", "useless wisp", "stupid wisp", "dumb wisp", "nobody likes you", "i wish you were gone", "you are a waste", "waste of space", "bastard", "moron", "dumbass", "jackass", "asshole", "bitch", "scum", "disgusting", "stupid light", "stupid ghost", "stupid thing", "dumb light", "dumb ghost", "dumb thing");
        cue(Intent.STATUS, 2.2, "status", "are you on", "are you off", "are you quiet", "what mood", "how do you feel about me", "do you like me", "are you mad");
        // "my bro" / "my nigga" / "my dawg": warm address (every word of it is slang for a friend; the rest of the sentence says if it is angry: "fuck you nigga" is the INSULT/SILENCE cues and WispFeelings)
        cue(Intent.THANKS, 1.7, "my bro", "mybro", "ay my bro", "thats my bro", "thats my guy", "my guy", "my man", "my dude", "my g", "my boy", "my homie", "my day one", "ride or die", "my ride or die", "love you bro", "love you man", "love ya", "luv u",
                "i love you bro", "ily bro", "ily man", "you the goat", "youre the goat", "you a legend", "you the man", "youre the man", "youre my guy", "youre my bro",
                "youre goated", "you goated", "goated", "bro is goated", "w wisp", "big w", "massive w", "you cooked", "you ate", "you ate that", "slay", "you slayed", "no cap", "ong", "on god", "fr fr",
                "thats fire", "thats clean", "thats crazy good", "thats cold", "thats tuff", "respect", "much respect", "mad respect", "salute", "bless", "bless you", "blessed", "bless up", "god bless",
                "appreciate you", "appreciate you bro", "i appreciate you", "i appreciate it bro", "thank you bro", "thanks bro", "thanks dawg", "thanks homie", "thanks fam", "thanks g", "ty bro", "ty fam", "tysm bro", "good looks", "good looking out",
                "good lookin out", "you the best", "you are the best",
                "best wisp ever", "best ghost", "best orb", "got my back", "you got my back", "got my back bro", "always got my back", "down bad for you", "wisp supremacy", "wisp gang", "wisp mains", "wisp is life");
        cue(Intent.THANKS, 1.1, "good", "nice", "great", "awesome", "lovely", "cool");
        cue(Intent.GOODBYE, 2, "bye", "goodbye", "see you", "see ya", "farewell", "cya", "later", "good night", "gotta go", "brb", "take a break", "go rest", "nap time", "for now", "peace", "peace out", "im out", "ttyl", "gtg", "g2g", "laters", "later", "catch you later", "catch ya", "adios", "ciao", "cheerio",
                "toodles", "nini", "nighty night", "ill be back", "smell you later", "off i go", "heading out", "gotta run", "bai", "bye bye", "byebye", "tata", "l8r", "talk later", "see you later", "see you soon", "night night", "sleep well");
        // asked to go: it goes, and keeps out of the way until something is wrong, they give it a command or they call it back (mood unchanged)
        cue(Intent.GO_AWAY, 2.2, "go away", "leave me alone", "leave me be", "leave", "shoo", "buzz off", "scram", "beat it", "back off", "clear off", "take a hike", "get lost", "get out", "begone", "vanish", "disappear",
                "go bother someone else", "go away now", "not now", "give me space", "give me a minute", "give me a sec", "give me a moment", "hide", "dismiss", "go hide", "go play", "off you go", "run along", "go elsewhere",
                "go away for a bit", "go away for a while", "leave for now", "leave for a bit", "leave for a while", "bounce", "skedaddle", "shove off", "go home", "go sit", "go rest", "go fly", "go float");
        // told to be quiet: it keeps to urgent things only, from now on (until they talk to it again)
        cue(Intent.SILENCE, 2.4, "shut up", "shut it", "shush", "hush", "zip it", "pipe down", "quiet down", "be quiet", "stay quiet", "stop talking", "annoying", "annoyed", "irritating",
                "stfu", "fuck off", "piss off", "gtfo", "you talk too much", "too much talking", "too chatty", "stop bothering me", "stop following me", "stop following", "quiet", "silence", "enough", "dont talk", "no more talking",
                "i dont need you", "dont need you", "stop popping up", "stop showing up", "stop interrupting", "stop distracting me", "shut your trap", "shut your mouth", "be silent", "silent", "mute", "mute yourself", "hold your tongue",
                "calm down", "chill out", "enough already");
        // "wisp stop": whatever it is doing, it stops (and comes out of its player). Longer "stop ..." phrases belong to the intents above and below
        cue(Intent.STOP, 2.2, "stop", "stop it", "stop that", "stop this", "cancel", "halt", "freeze", "hold up", "hold it", "whoa", "stop what youre doing", "stop doing that", "stop doing this", "knock it off", "nevermind that");
        cue(Intent.STOP, 2.8, "get out of me", "come out of me", "get out of there", "come out of there", "out of me", "let me out", "stop glowing", "stop shining", "stop lighting", "unglow", "dont glow", "no more glowing", "stop fetching",
                "get out of my body", "get off me", "get out of my head", "stop it now", "stop right now", "stop right there", "stop what youre doing right now", "enough glowing");
        // switch a habit off for a while: it stops until it is told it may again
        cue(Intent.PAUSE, 3.8, "stop picking up", "stop collecting", "stop grabbing", "stop gathering", "stop getting", "stop bringing", "stop fetching me", "stop fetching things", "dont pick up", "dont collect", "dont grab", "dont gather", "dont fetch", "dont bring",
                "no more picking up", "no more collecting", "no more fetching", "leave the drop", "leave my drop", "leave the loot", "leave my loot", "leave the item", "i will pick up", "ill pick up", "ill get them myself", "ill get it myself", "ill pick it up myself",
                "stop picking up drops", "stop picking things up", "stop healing", "dont heal", "dont heal me", "stop curing", "dont cure", "stop helping me", "dont help me", "stop saving me", "no more healing", "no auto heal", "no auto healing",
                "stop auto", "turn off auto", "turn off autopickup", "turn off pickup", "turn off healing", "disable pickup", "disable healing", "pause pickup", "pause healing", "stop reviving", "dont revive me", "dont save me", "leave my health alone");
        cue(Intent.RESUME, 3.8, "resume", "start picking up", "start collecting", "start grabbing", "pick up again", "collect again", "grab again", "pick things up again", "go back to picking up", "you can pick up", "you can collect", "you can heal me", "you can help me",
                "start healing", "heal me again", "heal me automatically", "heal me when i need it", "help me again", "auto pickup", "auto heal", "auto healing", "turn on auto", "turn on autopickup", "turn on pickup", "turn on healing", "enable pickup", "enable healing",
                "pick up for me again", "pick up drop again", "pick up the drop again", "pick up my drop again", "pick up loot again", "collect drop again", "start picking up drop", "start picking things up", "keep picking up for me again", "pick up my drop again", "go ahead and pick up", "go back to normal", "back to normal", "carry on");
        cue(Intent.SILENCE, 2.5, "only emergencies", "only when it matters", "only important", "only urgent", "only danger", "talk less", "less often", "less talking", "not so often", "fewer");
        cue(Intent.NEVER, 2.7, "switch off", "turn off", "never come back", "dont come back", "dont ever come back", "stop appearing", "never again", "go off", "stop coming", "dont come", "dont appear", "disable yourself",
                "dont show up", "never show up", "i dont want you", "get out of my game", "leave forever", "go away forever", "forever", "for good", "permanently", "uninstall", "delete yourself", "be gone");
        cue(Intent.STAY, 2.6, "stay", "stay here", "stay a while", "stay with me", "dont go", "dont leave", "dont leave me", "dont go away", "hang around", "stick around", "follow me", "linger", "not yet", "wait", "hold on", "come with me", "stay close", "stay nearby", "be around", "keep me company for a bit", "dont disappear", "dont vanish", "dont hide");
        cue(Intent.CHATTY, 2.2, "talk more", "come more", "more often", "chat with me", "keep me company", "chatty", "i like you", "i like talking", "visit more", "come around more", "talk to me more", "company",
                "talk to me", "visit me", "chat more");
        cue(Intent.ALERT, 2.6, "help me", "save me", "im dying", "i am dying", "im in trouble", "emergency", "sos", "mayday", "i need help", "need help", "help help", "im going to die", "im about to die",
                "im low", "im almost dead", "going to die", "dying", "someone help", "urgent", "hurry up", "quick", "oh no", "uh oh", "run");
        cue(Intent.STATS, 2.2, "how am i doing", "am i ok", "am i okay", "my health", "how much health", "my hunger", "how hungry", "my stats", "how do i look", "check me", "scan me", "check on me", "am i hurt",
                "how bad is it", "how is my health", "hows my health", "how many hearts", "am i dying", "how am i", "look me over", "diagnose me");
        cue(Intent.WHEREAMI, 2.2, "where am i", "what biome", "which biome", "my location", "my coordinates", "coordinates", "what dimension", "what direction", "which way am i facing", "how deep am i",
                "what level am i at", "what y level", "which way is north", "where is north", "what is this place", "where are we");
        cue(Intent.HEAT, 2, "heat", "attention", "how hot", "how warm", "does he know me", "does helvar know me", "am i hunted", "hunted", "noticed", "rider coming", "will a rider come",
                "when is the rider", "how close am i", "how much heat");
        cue(Intent.GRAVE, 2, "grave", "my stuff", "my things", "my items", "my gear", "where did i die", "i died", "my death", "corpse", "my loot", "my body", "where is my stuff", "where did i die last", "where did i last die", "last death", "how did i die", "what killed me", "who killed me", "how long ago did i die", "my last death", "where is my grave", "where did i die", "when did i die");
        cue(Intent.HOME, 2, "home", "my bed", "bed", "spawn", "my base", "way back", "respawn", "where do i live", "my house");
        cue(Intent.THREATS, 2, "is it safe", "any danger", "danger", "threat", "whats coming", "what is coming", "anything hunting me", "anything chasing me", "enemies", "hostiles",
                "whats hunting me", "who is hunting me", "am i safe", "should i worry", "worried", "scared");
        cue(Intent.TIME, 2, "time", "what time", "daylight", "how long until night", "when is night", "when does it get dark", "dawn", "dusk", "sunrise", "sunset", "when is dawn",
                "is it night", "how long till morning", "how long until morning");
        cue(Intent.TIME, 1.1, "night", "day", "morning");
        cue(Intent.WEATHER, 2, "weather", "rain", "raining", "storm", "thunder", "will it rain", "forecast", "sunny", "is it going to rain");
        cue(Intent.HELP, 2, "help", "what can you do", "what do you do", "commands", "how do i talk to you", "how do you work", "abilities", "features", "options", "menu", "what do you know",
                "how do i use you", "instructions");
        cue(Intent.PROGRESS, 2.6, "who is next", "whos next", "who is up next", "what is next", "whats next", "where do i go next",
                "what should i fight", "what should i fight next", "who should i fight", "who should i fight next", "which boss next", "next boss", "who is left", "whos left", "what is left", "whats left", "bosses left",
                "who is still alive", "whos still alive", "what bosses are left", "what bosses remain", "any bosses left", "what is my goal", "whats my goal", "what is the goal", "objective", "my objective", "give me a hint", "hint", "a hint about the next boss");
        cue(Intent.BOSSCOUNT, 2.7, "how many bosses have i beaten", "how many bosses have i killed", "how many bosses have i defeated", "how many bosses", "boss progress", "my progress", "how far have i come", "how far along am i", "bosses beaten", "bosses defeated", "bosses killed", "progress", "what bosses have i beaten", "what bosses have i killed", "which bosses have i beaten", "which bosses have i killed", "which bosses have i defeated", "what bosses have i defeated", "list my bosses", "list bosses i beaten", "did i beat", "have i beaten", "have i beat", "did i kill", "have i killed", "have i defeated", "did i defeat", "bosses i have beaten", "bosses ive beaten", "bosses i killed");
        cue(Intent.DAYS, 2.4, "what day is it", "which day is it", "how many days", "how many days have i survived", "how long have i played", "how long have i survived", "how old is this world", "day count", "what is the day");
        cue(Intent.ITEMINFO, 2.8, "what is this item", "what does this item do", "what is in my hand", "whats in my hand", "what am i holding", "what is this thing", "inspect this", "inspect this item", "item info", "check this item", "tell me about this item", "what does this do", "what do i have in my hand", "examine this", "examine this item", "identify this item");
        cue(Intent.PACKSPACE, 2.6, "how full is my pack", "how full is my inventory", "how much room do i have", "how much space do i have", "inventory space", "pack space", "free slots", "how many free slots", "am i full", "is my pack full", "is my inventory full", "do i have room", "how much inventory space");
        cue(Intent.PHOTO, 2.9, "take a picture", "take a photo", "take a screenshot", "take a pic", "take a picture of me", "take a photo of me", "snap a picture", "snap a photo", "picture time", "photo time", "photo mode", "take a selfie", "selfie", "say cheese", "get a picture", "i want a picture", "can you take a picture");
        cue(Intent.TRICK, 2.7, "do a trick", "do a flip", "do a backflip", "backflip", "do a loop", "loop the loop", "do a barrel roll", "barrel roll", "do a spin", "do a twirl", "twirl", "dance", "do a dance", "dance for me", "can you dance", "wave hello", "wave at me", "take a bow", "show off", "show me a trick", "any tricks", "do some tricks", "sing a song", "sing me a song", "can you sing", "do fireworks", "do some fireworks", "perform");
        cue(Intent.IMPRESSION, 2.7, "do an impression", "do an impression of", "do a impression", "impression", "impersonate", "imitate", "do a voice", "do the voice", "do your voice", "do your impression", "do your helvar voice", "do your ignis voice", "talk like", "sound like", "do your best impression", "do a boss impression");
        cue(Intent.JOKE, 2, "joke", "funny", "make me laugh", "fun fact", "tell me something", "say something", "entertain me", "im bored", "bored", "tell a joke");
        cue(Intent.WHO, 2, "who are you", "what are you", "your name", "are you real", "are you a ghost", "where do you come from", "who made you", "what is your name");
        cue(Intent.HOWRU, 2, "how are you", "you ok", "you okay", "how do you feel", "hows it going", "whats up", "how is it going", "how you doing", "are you ok", "what are you doing", "whats going on", "what is going on");
        cue(Intent.CHAT, 2.1, "do you sleep", "do you eat", "are you scared", "are you afraid", "are you alive", "are you dead", "how old are you", "whats your favorite", "what is your favorite", "do you have a family", "do you have friends", "are you lonely",
                "do you like helvar", "what do you think of helvar", "do you hate helvar", "are you afraid of helvar", "do you like me", "do you like minecraft", "do you like creepers", "what do you think", "do you dream", "can you feel", "do you have feelings", "are you happy",
                "are you sad", "are you bored", "whats your favourite", "do you get tired", "can you fly", "can you swim", "do you have a name", "whats your name", "can i name you", "can i pet you", "pet", "boop", "hug", "hug you", "cuddle", "poke", "wanna fight", "fight me",
                "tell me a secret", "got any secrets", "know any secrets", "what do you want", "what do you like", "whats your deal", "whats your story", "what is your story", "tell me about yourself", "about yourself", "do you know me", "am i your friend", "are we friends");
        cue(Intent.MORE, 1.8, "more", "again", "what else", "go on", "continue", "elaborate", "tell me more", "explain", "what about it");
        cue(Intent.COME, 2, "come back", "come here", "come", "come out", "where are you", "where did you go", "appear", "show up", "return", "wake up", "get over here", "get back here", "i need you", "i missed you", "need you", "back", "over here", "hello again", "are you there");
        cue(Intent.FETCH, 2.6, "fetch", "grab", "get that", "bring me", "bring", "pick up", "go get", "retrieve", "collect", "get my", "bring it", "get it", "go fetch", "pick up", "help me pick up", "help me collect", "help me gather", "gather", "keep picking up", "keep collecting", "get me", "grab my", "get my", "bring my", "i need my", "grab em", "grab them", "grab these", "grab those", "get em", "get them", "get these", "get those", "pick em up", "pick them up", "pick these up", "pick those up", "pick that up",
                "pick it up", "scoop", "scoop up", "sweep up", "snag", "snatch", "fetch me", "gimme", "hand me", "can i get", "can i have",
                "grab me", "pass me", "toss me", "yoink", "get the loot", "collect the loot", "collect drops", "grab the loot", "grab drops", "get drops", "pick up drops", "pick up the drops", "pick up loot", "pick up the loot", "round up");
        cue(Intent.FETCH, 2.1, "get", "give me", "i need", "grab me some", "get me some");
        cue(Intent.FETCH, 2.7, "take out", "pull out", "withdraw", "restock", "restock me", "restock my", "top up", "top me up", "top up my", "refill", "refill my", "stock me up");
        cue(Intent.FETCH, 2.2, "loot", "drops", "drop", "the drops", "my drops", "mob drops", "monster drops", "these drops", "those drops");
        cue(Intent.WHATISTHAT, 2.3, "what is that", "whats that", "what is it", "what am i looking at", "identify that", "what is this", "whats this", "who is that", "what mob is that", "what is he", "what is she", "what kind of mob");
        cue(Intent.PING, 2.3, "ping", "mark that", "point that out", "highlight that", "tag that", "show me that", "mark it", "mark him", "mark her", "mark them");
        cue(Intent.YES, 1.6, "yes", "yeah", "yep", "yup", "yea", "ya", "sure", "do it", "go ahead", "correct", "thats right", "exactly", "affirmative", "mhm", "uh huh", "yes please", "yeah sure", "sure thing", "thats the one", "that one");
        cue(Intent.NO, 1.7, "no", "nope", "nah", "not that", "wrong", "never mind", "nevermind", "nvm", "forget it", "cancel", "not that one", "no thanks", "no thank you", "negative", "stop that", "thats wrong");
        cue(Intent.ACK, 1.3, "ok", "okay", "k", "kk", "alright", "aight", "bet", "fine", "got it", "understood", "fair", "true", "fair enough", "makes sense", "i see", "oh", "ah", "hm", "hmm", "huh", "interesting", "right", "word", "fr", "facts", "noted", "gotcha", "cool story");
        cue(Intent.LAUGH, 2, "lol", "lmao", "lmfao", "haha", "hahaha", "hehe", "heh", "rofl", "xd", "kek", "lel", "lolol", "ha ha", "hahah", "hahahaha", "funny", "thats funny", "good one", "you got me", "im dead", "im dying");
        cue(Intent.WAYPOINT_SET, 2.8, "remember this", "remember this spot", "remember this place", "remember this location", "remember here", "remember where we are", "remember where i am", "save this spot", "save this place", "save this location",
                "save this", "save here", "mark this", "mark this spot", "mark this place", "mark this location", "mark here", "bookmark", "bookmark this", "waypoint here", "set waypoint", "set a waypoint", "new waypoint", "add waypoint",
                "drop a waypoint", "remember my base", "remember camp", "make a note of this", "note this spot", "note this place", "take note of this", "keep this spot", "log this spot", "pin this", "pin this spot", "this is my", "this is our");
        cue(Intent.WAYPOINT_FORGET, 2.7, "forget this", "forget this spot", "delete waypoint", "remove waypoint", "clear waypoint", "unmark", "erase", "erase waypoint", "delete spot", "remove spot",
                "forget the spot", "forget the place", "unsave", "unpin", "delete that spot", "remove that spot", "clear that spot");
        cue(Intent.WAYPOINT_LIST, 2.6, "my waypoints", "waypoints", "waypoint", "list waypoints", "what spots", "what places do you remember", "what do you remember", "saved spots", "my spots", "remembered places", "what spots do you remember",
                "what have you saved", "what have i saved", "show waypoints", "my places", "saved places", "what do you have saved", "what places");
        cue(Intent.TIMER, 3.4, "remind me", "set a timer", "set timer", "timer", "timers", "my timers", "alarm", "set an alarm", "wake me", "countdown", "ping me in", "let me know in", "tell me in", "cancel my timers", "cancel the timer",
                "cancel timer", "any timers", "what timers");
        cue(Intent.RECIPE, 3.2, "how do i craft", "how do i make", "how to craft", "how to make", "recipe for", "recipe", "recipes", "crafting recipe", "what do i need to make", "what do i need to craft", "can i craft", "can i make",
                "how is it made", "how do you craft", "how do you make", "what goes into", "ingredients for", "ingredients");
        cue(Intent.MOBCHECK, 1.4, "is there", "are there", "any", "see any", "do you see", "can you see", "spot", "near me", "nearby", "around me", "around");

        for (String[] s : new String[][]{
                {"how many times have i died", "deaths"}, {"how many deaths", "deaths"}, {"death count", "deaths"}, {"how many times did i die", "deaths"}, {"how often do i die", "deaths"},
                {"how many kills", "kills"}, {"how many mobs have i killed", "kills"}, {"kill count", "kills"}, {"how many things have i killed", "kills"},
                {"how long have i played", "time"}, {"playtime", "time"}, {"play time", "time"}, {"how long have i been playing", "time"}, {"how many hours", "time"}})
            TALLIES.put(String.join(" ", tokens(s[0])), s[1]);
        for (String[] s : new String[][]{
                {"sleep", "sleep"}, {"tired", "sleep"}, {"eat", "eat"}, {"hungry", "eat"}, {"scared", "fear"}, {"afraid", "fear"}, {"alive", "alive"}, {"dead", "alive"}, {"old", "age"}, {"age", "age"}, {"favorite", "fav"}, {"favourite", "fav"},
                {"family", "friends"}, {"friend", "friends"}, {"lonely", "friends"}, {"helvar", "helvar"}, {"minecraft", "mc"}, {"creeper", "creeper"}, {"dream", "dream"}, {"feel", "feelings"}, {"feeling", "feelings"}, {"happy", "feelings"},
                {"sad", "feelings"}, {"bored", "feelings"}, {"fly", "fly"}, {"swim", "fly"}, {"name", "name"}, {"pet", "pet"}, {"boop", "pet"}, {"hug", "pet"}, {"cuddle", "pet"}, {"poke", "pet"}, {"fight", "fight"}, {"secret", "secret"},
                {"story", "story"}, {"yourself", "story"}, {"deal", "story"}, {"want", "want"}, {"like", "want"}, {"know me", "know"}, {"think", "think"}})
            CHATS.put(String.join(" ", tokens(s[0])), s[1]);
        for (String[] s : new String[][]{
                {"glow", "glow"}, {"shine", "glow"}, {"light me up", "glow"}, {"go inside me", "glow"}, {"get inside me", "glow"}, {"turn me blue", "glow"}, {"illuminate", "glow"},
                {"light the way", "lantern"}, {"lantern", "lantern"}, {"night vision", "lantern"}, {"see in the dark", "lantern"}, {"its dark", "lantern"}, {"cant see", "lantern"}, {"too dark", "lantern"}, {"dark in here", "lantern"},
                {"heal", "mend"}, {"mend", "mend"}, {"patch me up", "mend"}, {"im hurt", "mend"}, {"i am hurt", "mend"},
                {"breathe", "breathe"}, {"water breathing", "breathe"}, {"cant breathe", "breathe"}, {"drowning", "breathe"}, {"underwater", "breathe"},
                {"slow fall", "feather"}, {"feather", "feather"}, {"catch me", "feather"}, {"feather fall", "feather"},
                {"cure", "cure"}, {"cure me", "cure"}, {"cleanse", "cure"}, {"detox", "cure"}, {"antidote", "cure"}, {"poison", "cure"}, {"poisoned", "cure"}, {"im poisoned", "cure"}, {"wither", "cure"}, {"withering", "cure"},
                {"withered", "cure"}, {"clear poison", "cure"}, {"remove poison", "cure"}, {"purge", "cure"}, {"purify", "cure"}, {"i feel sick", "cure"}, {"im sick", "cure"}, {"sick", "cure"}, {"nauseous", "cure"}, {"speed", "swift"}, {"hurry", "swift"}, {"faster", "swift"}, {"swift", "swift"}, {"boost", "swift"}})
            GIFTS.put(String.join(" ", tokens(s[0])), s[1]);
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
                {"brand", "brand"}, {"soul drawn", "brand"}, {"helvar", "helvar"}})
            TOPICS.put(String.join(" ", tokens(s[0])), s[1]);
    }

    static {
        WispLexicon.load();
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
                if (w.equals("wisps") || isName(w) || w.equals("please") || w.equals("pls") || w.equals("plz")) continue;
                if (w.length() > 3 && w.endsWith("s") && !w.endsWith("ss") && !w.endsWith("us") && !w.endsWith("is")) w = w.substring(0, w.length() - 1);
                out.add(w);
            }
        }
        return out;
    }

    /**
     * Words the Wisp knows to be real (every word of its phrasebook and of its Q&A): one of these is what the player meant, never a slip of another
     * ("doing" is not "dying", "being" is not "bring", "quit" is not "quiet").
     */
    private static java.util.Set<String> words;

    private static java.util.Set<String> cueWords;

    /** Every word the phrasebook's cues are made of: what the Wisp is listening for, so a mishearing can be repaired towards it. */
    static synchronized java.util.Set<String> cueWords() {
        if (cueWords != null) return cueWords;
        java.util.Set<String> w = new java.util.HashSet<>();
        for (Cue c : CUES) for (String x : c.words) if (x.length() >= 3 && x.matches("[a-z]+")) w.add(x);
        return cueWords = w;
    }

    static java.util.Set<String> realWords() {
        if (words != null) return words;
        java.util.Set<String> w = new java.util.HashSet<>();
        for (Cue c : CUES) w.addAll(java.util.Arrays.asList(c.words));
        for (String v : SLANG.values()) w.addAll(java.util.Arrays.asList(v.split(" ")));
        for (String f : WispQA.FILES)
            try (var in = WispTalk.class.getResourceAsStream("/assets/groidcinematics/qa/" + f)) {
                if (in != null) for (String x : new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8).toLowerCase(Locale.ROOT).replace("'", "").split("[^a-z]+")) if (x.length() >= 4) w.add(x);
            } catch (java.io.IOException ignored) {
            }
        return words = w;
    }

    /** Is {@code said} the cue word {@code cue}, allowing a slip of the keyboard or the ear? */
    static boolean same(String said, String cue) {
        if (said.equals(cue)) return true;
        if (realWords().contains(said)) return false;
        if (slip(said, cue) || !said.endsWith("s") && slip(said + "s", cue)) return true;       // a plural 's' the tokenizer trimmed ("whayts" -> "whayt") is put back
        return false;
    }

    /**
     * One word read as another: a longer one takes one or two slips from its first letter; a short one takes a letter gained or lost ("lik" is "like", "eyou" is
     * "you"), but not a swap ("ayy" is not "aye"), so short common words are not hauled around.
     */
    private static boolean slip(String said, String cue) {
        if (cue.length() >= 5) {
            if (said.length() < 4 || Math.abs(cue.length() - said.length()) > 2 || said.charAt(0) != cue.charAt(0)) return false;       // a slip rarely changes the first letter ("night" is not "light")
            return distance(said, cue) <= (cue.length() >= 9 ? 2 : 1);
        }
        if (cue.length() < 3 || said.length() < 3 || Math.abs(cue.length() - said.length()) != 1) return false;
        return distance(said, cue) <= 1 && (said.charAt(0) == cue.charAt(0) || said.endsWith(cue) || cue.endsWith(said));
    }

    private static boolean has(List<String> t, String[] phrase) {
        return find(t, phrase) >= 0;
    }

    /** Where in {@code t} the phrase starts (typos allowed), or -1. */
    private static int find(List<String> t, String[] phrase) {
        if (phrase.length == 0) return -1;
        for (int i = 0; i + phrase.length <= t.size(); i++) {
            boolean all = true;
            for (int j = 0; j < phrase.length && all; j++) all = same(t.get(i + j), phrase[j]);
            if (all) return i;
        }
        return -1;
    }

    /** Is it shouted: two or more '!' or mostly capitals ("WISP!!!", "HELP")? */
    public static boolean shouted(String raw) {
        int bang = 0, up = 0, letters = 0;
        for (char c : raw.toCharArray()) {
            if (c == '!') bang++;
            if (Character.isLetter(c)) {
                letters++;
                if (Character.isUpperCase(c)) up++;
            }
        }
        return bang >= 2 || (letters >= 4 && up >= letters * 0.8);
    }

    /** What may stand before its name when it is being spoken to ("hey wisp", "ok so wisp"). */
    private static final java.util.Set<String> LEAD = new java.util.HashSet<>(java.util.Arrays.asList("hey", "hi", "yo", "ayo", "oi", "oy", "hello", "hiya", "heya", "sup", "ok", "okay", "aight", "so", "um", "uh", "well", "and", "but", "please",
            "pls", "plz", "bro", "bruh", "dude", "man", "thanks", "thank", "ty", "thx", "sorry", "lol", "hmm", "wait", "no", "yes", "yeah", "nah", "yep", "ey", "eyo", "heyo", "bet", "fr", "omg", "oh", "ah", "hold", "on", "hang", "little", "dear",
            "good", "bad", "dumb", "stupid", "great", "nice", "sweet", "again", "also", "then", "now", "just", "ayy", "ayyo", "yoo", "yooo", "heyy", "heyyy", "hii", "hiii", "excuse", "me", "psst", "hey there", "there", "alright", "right"));
    /** What may follow its name at the end of a sentence ("grab that wisp pls"). */
    private static final java.util.Set<String> TRAIL = new java.util.HashSet<>(java.util.Arrays.asList("please", "pls", "plz", "now", "rn", "bro", "bruh", "dude", "man", "lol", "lmao", "thanks", "thx", "ty", "fr", "ok", "okay", "again", "quick",
            "quickly", "asap", "pal", "buddy", "mate", "friend", "yo"));
    /** Words before a name that make it a thing being talked about ("the wisp", "my wisp"), not someone being spoken to. */
    private static final java.util.Set<String> THING = new java.util.HashSet<>(java.util.Arrays.asList("the", "my", "this", "that", "a", "an", "your", "his", "her", "their", "our", "another", "some", "one", "every", "each", "no", "these", "those",
            "of", "with", "about", "from", "for", "to", "at", "by", "like", "than", "is", "was"));
    /** How a request starts ("can you grab that wisp", "grab that wisp"): after one of these, "that wisp" at the end is someone being asked, not something being looked at. */
    private static final java.util.Set<String> ASKS = new java.util.HashSet<>(java.util.Arrays.asList("can", "could", "would", "will", "please", "pls", "plz", "grab", "get", "bring", "fetch", "pick", "come", "go", "give", "help", "heal", "cure", "tell",
            "show", "take", "make", "stop", "leave", "stay", "hold", "mark", "ping", "remember", "forget", "light", "save", "catch", "carry", "collect", "gather", "follow"));
    /** What after a name, with no comma, says someone is talking about it ("wisp is so cute", "wisp keeps following me"). */
    private static final java.util.Set<String> ABOUT = new java.util.HashSet<>(java.util.Arrays.asList("is", "was", "has", "had", "keeps", "kept", "looks", "seems", "always", "never", "just", "did", "does", "isnt", "wasnt", "might", "will", "would",
            "doesnt", "didnt", "hasnt", "kinda", "actually", "literally", "really", "totally"));

    /**
     * Is the Wisp being spoken to (its name is how you would call someone: "wisp, grab that", "hey wisp", "grab that wisp pls"), rather than only mentioned
     * ("my wisp is so cute", "did you see the wisp?", "why does wisp keep following me")? A message that only mentions it is chatter between players.
     */
    public static boolean addressed(String text) {
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("[a-z0-9']+").matcher(text.toLowerCase(Locale.ROOT).replace('’', '\''));
        List<String> w = new ArrayList<>();
        List<Integer> end = new ArrayList<>();
        while (m.find()) {
            w.add(m.group());
            end.add(m.end());
        }
        String lower = text.toLowerCase(Locale.ROOT);
        for (int i = 0; i < w.size(); i++) {
            if (!isName(w.get(i))) continue;
            String before = i > 0 ? w.get(i - 1) : "";
            boolean last = true;
            for (int j = i + 1; j < w.size() && last; j++) last = TRAIL.contains(w.get(j));
            boolean askedThat = (before.equals("that") || before.equals("this")) && last && ASKS.contains(w.get(0));        // "grab that wisp": that is the thing, wisp is who is asked
            if (THING.contains(before) && !askedThat) continue;                              // "the wisp", "my wisp": a thing, not a someone
            boolean comma = end.get(i) < lower.length() && ",:!;".indexOf(lower.charAt(end.get(i))) >= 0;          // "wisp, ..." / "ok so wisp, ..."
            boolean lead = true;
            for (int j = 0; j < i && lead; j++) lead = LEAD.contains(w.get(j));
            boolean trail = true;
            for (int j = i + 1; j < w.size() && trail; j++) trail = TRAIL.contains(w.get(j));
            String after = i + 1 < w.size() ? w.get(i + 1) : "";
            boolean isQuestion = after.equals("is") && i + 2 < w.size() && java.util.Set.of("there", "that", "it", "this").contains(w.get(i + 2));      // "wisp is there a creeper"
            if (!comma && ABOUT.contains(after) && !isQuestion) continue;                    // "wisp is..." / "wisp keeps...": about it
            if (comma || lead || trail || askedThat) return true;
        }
        return false;
    }

    private static final java.util.Set<String> HEARD_AS = java.util.Set.of("whisper", "wasp", "whisp", "wesp", "wisk", "wist", "wiz", "whips", "wips", "wisper", "whispers", "visp", "vwisp", "wispy", "whispy", "wisby", "wisbe", "wesper", "whisperer", "whispered", "wispe", "wissp", "wisps'", "wasps", "wisp's", "wesk", "wusp", "wusk", "whisk", "whiskey", "wisped", "weasp", "wheesp", "weeps", "weasel", "wip", "wis", "wisb", "wizp", "wisf", "wisq");
    private static final java.util.Set<String> CALLS = java.util.Set.of("hey", "hi", "yo", "ok", "okay", "hello", "ayo", "sup", "oi", "and", "so", "well", "hey,", "um", "uh");

    /**
     * Speech-to-text hears "wisp" as "whisper", "wasp", "wish", "this"... and writes no punctuation. At the start or the end of what was said (where a name goes), a word it
     * commonly makes of the name is put back: "hey whisper come here" is "hey wisp come here". Words in the middle of a sentence are left alone.
     */
    public static String voiceFix(String text) {
        List<String> w = new ArrayList<>(java.util.Arrays.asList(text.trim().toLowerCase(Locale.ROOT).split("\\s+")));
        if (w.isEmpty() || w.size() > 25) return text;
        int lead = 0;
        while (lead < w.size() - 1 && lead < 2 && CALLS.contains(w.get(lead))) lead++;
        String f = w.get(lead), last = w.get(w.size() - 1);
        boolean call = lead > 0;
        if (HEARD_AS.contains(f) || call && java.util.Set.of("wish", "with", "this", "west", "wits", "wisps").contains(f)) w.set(lead, "wisp");
        else if (w.size() > 1 && (HEARD_AS.contains(last) || java.util.Set.of("wish", "wisps").contains(last) && w.size() <= 6)) w.set(w.size() - 1, "wisp");
        return String.join(" ", w);
    }

    /** For a conversation already going: a near miss of its name ("wip", "wis", "wispy") as the first or last word of a short message is its name. */
    public static boolean looseNamed(String text) {
        List<String> w = new ArrayList<>();
        for (String x : text.toLowerCase(Locale.ROOT).split("[^a-z]+")) if (!x.isEmpty()) w.add(x);
        if (w.isEmpty() || w.size() > 8) return false;
        for (String x : new String[]{w.get(0), w.get(w.size() - 1)})
            if (java.util.Set.of("wip", "wis", "wips", "wispy", "wispie", "wispi", "wsp", "wisper", "wispo", "wisps").contains(x)) return true;
        return false;
    }

    /** Was the Wisp named at all (even as a thing talked about)? */
    public static boolean named(String text) {
        for (String w : text.toLowerCase(Locale.ROOT).split("[^a-z]+")) if (w.equals("wisps") || isName(w)) return true;
        return false;
    }

    public static Parse parse(String text) {
        text = WispBattleTalk.canon(text);                             // "battel mood", "bottle mode": battle mode spelt right first
        return beyond(text, cues(text));
    }

    /** The reading the cues alone give (no question, feeling or fact read out of it). */
    static Parse cuesOnly(String text) {
        return cues(WispBattleTalk.canon(text));
    }

    private static Parse cues(String text) {
        List<String> t = tokens(text);
        if (t.isEmpty()) return new Parse(Intent.HELLO, "", 1, null);
        List<String> m = match(t);                                     // slang put right, filler gone: what the cues are matched against
        if (m.isEmpty()) return new Parse(Intent.HELLO, "", 1, null);      // "bro", "bruh": it is being called
        Map<Intent, Double> score = new EnumMap<>(Intent.class);
        Map<Intent, Integer> hits = new EnumMap<>(Intent.class);
        Map<Intent, Integer> at = new EnumMap<>(Intent.class);          // where the strongest cue of each intent starts
        List<Cue> found = new ArrayList<>();
        List<int[]> spans = new ArrayList<>();
        for (List<Cue> list : List.of(CUES, LEARNED))
            for (Cue c : list) {
                if (c.words.length == 1 && c.words[0].equals("sort") && (m.size() > 3 || m.contains("of") || m.contains("what") || m.contains("which") || m.contains("kind"))) continue;   // the bare "sort" is a command only in a short sentence ("what sort of ore")
                int i = find(m, c.words);
                if (i >= 0) {
                    found.add(c);
                    spans.add(new int[]{i, i + c.words.length});
                }
            }
        for (int k = 0; k < found.size(); k++) {
            // the longest phrase wins its words: "give me a minute" is a request for room, whatever "give me" alone would mean
            boolean covered = false;
            for (int o = 0; o < found.size() && !covered; o++)
                covered = o != k && spans.get(o)[0] <= spans.get(k)[0] && spans.get(o)[1] >= spans.get(k)[1] && found.get(o).words.length > found.get(k).words.length;
            if (covered) continue;
            Cue c = found.get(k);
            if (c.weight > score.getOrDefault(c.intent, 0.0)) at.put(c.intent, spans.get(k)[0]);
            score.merge(c.intent, c.weight, Math::max);
            hits.merge(c.intent, 1, Integer::sum);
        }
        String flat = String.join(" ", m);
        if (AROUND_RX.matcher(flat).matches()) return new Parse(Intent.AROUND, "", 2.8, null);
        for (Rx r : REGEXES) if (r.pattern.matcher(flat).find()) score.merge(r.intent, r.weight, Math::max);
        for (var e : hits.entrySet()) if (e.getValue() > 1) score.merge(e.getKey(), Math.min(0.6, 0.25 * (e.getValue() - 1)), Double::sum);      // several cues agreeing counts for something, but not for everything

        String struct = slot(t, STRUCTURES), topic = slot(t, TOPICS), gift = slot(t, GIFTS), tally = slot(t, TALLIES);
        int giftWords = gift.isEmpty() ? 0 : slotWords(t, GIFTS);
        boolean locate = false;
        for (String w : LOCATE_WORDS) locate |= has(t, tokens(w).toArray(new String[0]));
        if (!struct.isEmpty()) score.merge(Intent.LOCATE, locate ? 2.4 : 1.3, Math::max);
        if (!topic.isEmpty() && !(topic.equals("helvar") && score.containsKey(Intent.HEAT))) score.merge(Intent.LORE, 1.7, Math::max);
        if (!gift.isEmpty()) {
            double other = 0;
            for (double v : score.values()) other = Math.max(other, v);
            // the longer the phrase that named it, the surer; one word ("light", "speed") in a sentence that is plainly about something else is only a coincidence
            score.merge(Intent.GIFT, giftWords > 1 ? 1.8 + 0.45 * giftWords : other >= 2.0 ? 1.0 : 2.1, Math::max);
        }
        if (!tally.isEmpty()) score.merge(Intent.TALLY, 2.8, Math::max);
        String chat = score.containsKey(Intent.CHAT) ? slot(t, CHATS) : "";
        // "where is my grave" is not a lookup of structures; "my stuff" is the grave even when it says "where"
        if (score.containsKey(Intent.GRAVE)) score.merge(Intent.GRAVE, 0.3, Double::sum);

        Intent best = Intent.UNKNOWN;
        double top = 0;
        for (var e : score.entrySet()) if (e.getValue() > top) {
            top = e.getValue();
            best = e.getKey();
        }
        if (top < 1.0) return new Parse(Intent.UNKNOWN, "", top, nearly(t));
        // two readings about as strong as each other and not of a kind: it cannot tell what was meant, so it does not pretend to (the caller may ask, or stay quiet)
        Intent runner = null;
        double second = 0;
        for (var e : score.entrySet()) if (e.getKey() != best && e.getValue() > second) {
            second = e.getValue();
            runner = e.getKey();
        }
        if (runner != null && second >= 1.6 && top - second < 0.15 && (best == Intent.HELLO || runner == Intent.HELLO) && !(best == Intent.HELLO && runner == Intent.HELLO)) {
            if (best == Intent.HELLO) {                                  // "hey wisp come": a greeting and a request in one breath is the request
                best = runner;
                top = second;
            }
        } else if (runner != null && second >= 1.6 && top - second < 0.15 && !kin(best, runner)) return new Parse(Intent.UNKNOWN, "", top, best);
        // "don't shut up", "not now"-style turn-rounds: a request with a negator just before it means the opposite one
        Intent flip = NEG_FLIP.get(best);
        if (flip != null && at.containsKey(best)) {
            int i = at.get(best);
            if ((i >= 1 && NEGATORS.contains(m.get(i - 1))) || (i >= 2 && NEGATORS.contains(m.get(i - 2)) && java.util.Set.of("you", "ever", "even", "really").contains(m.get(i - 1)))) best = flip;
        }
        String slot = best == Intent.LOCATE ? struct : best == Intent.LORE ? topic : best == Intent.GIFT ? gift : best == Intent.TALLY ? tally : best == Intent.CHAT ? chat : "";
        if (best == Intent.PAUSE || best == Intent.RESUME) slot = habit(t);
        if (best == Intent.SORT) slot = sortTarget(t);
        return new Parse(best, slot, top, null);
    }

    /** Readings no cue holds: a question the game's own data answers, a feeling, or something about themselves. Only over a weak or merely social reading. */
    private static final java.util.Set<Intent> SOCIAL = java.util.EnumSet.of(Intent.UNKNOWN, Intent.THANKS, Intent.INSULT, Intent.CHAT, Intent.HELLO, Intent.COME, Intent.ACK, Intent.LORE, Intent.STATUS,
            Intent.CHATTY, Intent.STAY, Intent.SORRY, Intent.WHO);

    private static Parse beyond(String text, Parse p) {
        boolean weak = p.intent() == Intent.UNKNOWN || p.score() < 2.6;
        if (p.score() < 3.2 && WispCalc.read(text) != null) return new Parse(Intent.KNOW, "", 3.2, null);      // a sum, stacks, coordinates: worked out, not looked up
        if ((p.score() < 3.0 || SOCIAL.contains(p.intent())) && p.intent() != Intent.RECALL && WispView.read(text) != null) return new Parse(Intent.OPINION, "", 3.0, null);   // "what do you think of me", "is it dangerous"
        if ((weak || p.intent() == Intent.FETCH || p.intent() == Intent.HOME || p.intent() == Intent.FIND || p.intent() == Intent.WAYPOINT_GO) && p.intent() != Intent.RECIPE && WispAsk.asks(text))
            return new Parse(Intent.KNOW, "", 3.1, null);
        if (!SOCIAL.contains(p.intent()) && !weak) return p;
        if (p.intent() == Intent.RECALL || p.intent() == Intent.FORGET) return p;
        var facts = WispMemory.read(text);
        WispAffect.Affect a = WispAffect.read(text);
        if (!facts.isEmpty() && (a == null || !a.kind().toIt || a.strength() < 0.8)) return new Parse(Intent.TELL, facts.get(0).kind().name(), 3.0, null);
        if (a == null || a.strength() < 0.6 || !SOCIAL.contains(p.intent()) && p.score() >= 1.5 && a.strength() < 0.85) return p;      // a barely-read request ("rough day" as the time) gives way to a plain feeling
        // what the cues already read rightly stays: a thank-you is THANKS, a rude word is INSULT, a hello is a hello
        if (p.intent() == Intent.THANKS && (a.kind() == WispAffect.Kind.THANKS || a.kind() == WispAffect.Kind.PRAISE) && p.score() >= 1.5) return p;
        if (p.intent() == Intent.INSULT && a.kind() == WispAffect.Kind.COLD) return p;
        if (p.intent() == Intent.SORRY) return p;
        if ((p.intent() == Intent.HELLO || p.intent() == Intent.CHAT || p.intent() == Intent.CHATTY) && !a.kind().toIt && a.kind() != WispAffect.Kind.LONELY) return p;      // "good day" is a greeting
        return new Parse(Intent.FEEL, a.kind().name(), 3.0, null);
    }

    /** What a "sort ..." is about: a chest (or barrel, crate, storage), else their inventory. */
    static String sortTarget(List<String> t) {
        for (String w : t) if (java.util.Set.of("chest", "barrel", "box", "crate", "storage", "container", "shulker", "drawer").contains(w)) return "chest";
        return "inventory";
    }

    private static final String[] PICK_WORDS = {"pick", "picking", "collect", "collecting", "grab", "grabbing", "gather", "gathering", "drop", "loot", "fetch", "fetching", "bring", "bringing", "pickup", "autopickup", "item", "things", "stuff"};
    private static final String[] AID_WORDS = {"heal", "healing", "cure", "curing", "aid", "help", "helping", "regen", "regeneration", "save", "saving", "revive", "reviving", "health", "autoheal"};

    /** Which habit a "stop..." or "start..." sentence is about: "pickup", "aid", or "all" (neither is named). Picking up wins over helping when both are in it ("help me pick up"). */
    private static final Map<String, String[]> TOGGLE_WORDS = new java.util.LinkedHashMap<>();

    static {
        TOGGLE_WORDS.put("highlight", new String[]{"highlight", "highlighting", "highlighted", "glow", "glowing", "mark", "marking", "marked", "outline", "outlining", "ping", "pinging", "tag", "tagging", "spotlight", "lighting"});
        TOGGLE_WORDS.put("warn", new String[]{"warn", "warning", "warnings", "alert", "alerts", "alerting", "nag", "nagging", "heads", "headsup", "notify", "notifying", "notification"});
        TOGGLE_WORDS.put("quips", new String[]{"comment", "comments", "commenting", "quip", "quips", "quipping", "remark", "remarks", "remarking", "congratulating", "congratulate", "react", "reacting", "reactions"});
        TOGGLE_WORDS.put("lore", new String[]{"lore", "story", "stories", "hints", "hint", "spoiler", "spoilers", "spoiling", "secrets", "backstory"});
        TOGGLE_WORDS.put("chatter", new String[]{"chatter", "chatting", "random", "randomly", "idle", "interrupt", "interrupting", "babble", "babbling", "yapping", "rambling"});
    }

    /** Settings it keeps apart from picking up and helping: what they stop is not for fifteen minutes but until they say otherwise. */
    static boolean isToggle(String slot) {
        return TOGGLE_WORDS.containsKey(slot);
    }

    private static String habit(List<String> t) {
        for (var e : TOGGLE_WORDS.entrySet()) for (String w : t) for (String x : e.getValue()) if (w.equals(x)) return e.getKey();
        boolean pick = false, aid = false;
        for (String w : t) {
            for (String x : PICK_WORDS) pick |= w.equals(x);
            for (String x : AID_WORDS) aid |= w.equals(x);
        }
        return pick ? "pickup" : aid ? "aid" : "all";
    }

    /** Does the sentence contain this phrase (typos allowed)? For the checks WispMind makes beyond the main parse. */
    static boolean contains(List<String> t, String phrase) {
        return has(match(t), match(tokens(phrase)).toArray(new String[0]));
    }

    /** How many words long the longest phrase of the table found in {@code t} is. */
    private static int slotWords(List<String> t, Map<String, String> table) {
        int longest = 0;
        for (var e : table.entrySet()) {
            String[] p = e.getKey().split(" ");
            if (p.length > longest && has(t, p)) longest = p.length;
        }
        return longest;
    }

    /** Readings that come to the same thing, so a tie between them is no confusion. */
    static boolean kin(Intent a, Intent b) {
        return KIN.contains(a.name() + "/" + b.name()) || KIN.contains(b.name() + "/" + a.name());
    }

    private static final java.util.Set<String> KIN = new java.util.HashSet<>(java.util.Arrays.asList("GO_AWAY/GOODBYE", "GO_AWAY/SILENCE", "SILENCE/NEVER", "YES/ACK", "THANKS/ACK", "HELLO/HOWRU", "YES/THANKS", "STOP/PAUSE", "CHATTY/STAY",
            "ALERT/GIFT", "HELP/WHO", "WHO/CHAT", "THREATS/MOBCHECK", "GRAVE/HOME", "WHEREAMI/HOME", "TIME/WEATHER", "STATS/ALERT", "LAUGH/JOKE", "FETCH/GIFT", "WAYPOINT_GO/HOME", "LOCATE/HOME"));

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

    /**
     * Every phrase the Wisp knows must parse to the intent it was written for. Returns the ones that do not (a phrase another intent's cue outbids, or that
     * folds to nothing): the check that stands in for reading a thousand phrases by eye.
     */
    static List<String> check() {
        List<String> bad = new ArrayList<>();
        for (Cue c : CUES) {
            if (c.words.length == 0) {
                bad.add("EMPTY  " + c.intent + "  '" + c.text + "'");
                continue;
            }
            Parse p = parse(c.text);
            if (p.intent() == Intent.FEEL && SOCIAL.contains(c.intent)) continue;          // a feeling read out of a social phrase ("love you" was THANKS) is the finer reading, on purpose
            if (p.intent() != c.intent) bad.add(c.intent + " <- '" + c.text + "' parsed as " + p.intent() + " (" + p.score() + ")");
        }
        for (var e : GIFTS.entrySet()) {
            Parse p = parse(e.getKey());
            if (p.intent() != Intent.GIFT || !p.slot().equals(e.getValue())) bad.add("GIFT " + e.getValue() + " <- '" + e.getKey() + "' parsed as " + p.intent() + "/" + p.slot());
        }
        return bad;
    }

    /** Every phrase it knows, with the intent it was written for: what {@link WispSense} learns what sentences are like from. */
    static List<java.util.Map.Entry<Intent, String>> examples() {
        List<java.util.Map.Entry<Intent, String>> out = new ArrayList<>();
        for (Cue c : CUES) out.add(java.util.Map.entry(c.intent, c.text));
        return out;
    }

    /** The slot a sentence fills for an intent it was not (or not only) parsed as: the place, topic, gift, tally, chat or habit it names, or "". */
    static String slotFor(Intent i, String text) {
        List<String> t = tokens(text);
        return switch (i) {
            case LOCATE -> slot(t, STRUCTURES);
            case LORE -> slot(t, TOPICS);
            case GIFT -> slot(t, GIFTS);
            case TALLY -> slot(t, TALLIES);
            case CHAT -> slot(t, CHATS);
            case PAUSE, RESUME -> habit(t);
            case SORT -> sortTarget(t);
            case FEEL -> {
                WispAffect.Affect a = WispAffect.read(text);
                yield a == null ? "" : a.kind().name();
            }
            default -> "";
        };
    }

    /**
     * Does a reading rest on a cue that covers at most half of a sentence of three or more words ("run" in "make me run faster", "help me" in "help me find an
     * ancient city")? Such a reading may be overruled by a sure brain ({@link WispSense#overrules}). False when no cue of the intent was set off at all.
     */
    static boolean loose(String text, Intent i) {
        List<String> m = match(tokens(text));
        if (m.size() < 3) return false;
        int best = 0;
        for (Cue c : CUES) if (c.intent == i && c.words.length > best && find(m, c.words) >= 0) best = c.words.length;
        return best > 0 && best * 2 <= m.size();
    }

    /** The cues a sentence sets off, strongest first: for working out why it was read the way it was ({@code --why}). */
    static List<String> why(String text) {
        List<String> m = match(tokens(text)), out = new ArrayList<>();
        List<Cue> hit = new ArrayList<>();
        for (Cue c : CUES) if (find(m, c.words) >= 0) hit.add(c);
        hit.sort((a, b) -> Double.compare(b.weight, a.weight));
        for (Cue c : hit) out.add(c.intent + " " + c.weight + " '" + c.text + "'");
        for (Rx r : REGEXES) if (r.pattern.matcher(String.join(" ", m)).find()) out.add(r.intent + " " + r.weight + " /" + r.pattern.pattern() + "/");
        return out;
    }

    /** A manual check: {@code java WispTalk "where is the nearest village"}; {@code --check} tests every phrase it knows ({@code --clashes}: the ones left out); {@code --count} counts them. */
    public static void main(String[] args) {
        if (args.length == 1 && args[0].equals("--count")) {
            System.out.println(CUES.size() + " cue phrases, " + GIFTS.size() + " gift, " + TOPICS.size() + " topic, " + STRUCTURES.size() + " place, " + CHATS.size() + " chat, " + TALLIES.size() + " tally phrases");
            return;
        }
        if (args.length == 2 && args[0].equals("--address")) {
            int n = 0, wrong = 0;
            try {
                for (String line : java.nio.file.Files.readAllLines(java.nio.file.Path.of(args[1]))) {
                    if (line.isBlank() || line.startsWith("#") || !line.contains("\t")) continue;
                    String[] f = line.split("\t", 2);
                    boolean want = f[0].equals("YES"), got = addressed(f[1]);
                    n++;
                    if (want != got) {
                        wrong++;
                        System.out.println("WANTED " + f[0] + "  GOT " + (got ? "YES" : "NO") + "  <- '" + f[1] + "'");
                    }
                }
            } catch (java.io.IOException e) {
                System.out.println(e);
            }
            System.out.println((n - wrong) + " of " + n + " messages told apart (to the Wisp, or only about it / not about it)");
            return;
        }
        if (args.length == 2 && args[0].equals("--cases")) {
            int n = 0, wrong = 0;
            try {
                for (String line : java.nio.file.Files.readAllLines(java.nio.file.Path.of(args[1]))) {
                    if (line.isBlank() || line.startsWith("#") || !line.contains("\t")) continue;
                    String[] f = line.split("\t", 2), want = f[0].split("/");
                    Parse p = parse(f[1]);
                    n++;
                    if (!p.intent().name().equals(want[0]) || (want.length > 1 && !p.slot().equals(want[1]))) {
                        wrong++;
                        System.out.println("WANTED " + f[0] + "  GOT " + p.intent() + (p.slot().isEmpty() ? "" : "/" + p.slot()) + " (" + p.score() + ")  <- '" + f[1] + "'");
                    }
                }
            } catch (java.io.IOException e) {
                System.out.println(e);
            }
            System.out.println((n - wrong) + " of " + n + " test sentences understood");
            return;
        }
        if (args.length == 1 && args[0].equals("--clashes")) {
            CLASHES.forEach(System.out::println);
            return;
        }
        if (args.length == 1 && args[0].equals("--check")) {
            List<String> bad = check();
            bad.forEach(System.out::println);
            System.out.println(bad.size() + " of " + (CUES.size() + GIFTS.size()) + " phrases do not parse to their own intent; " + CLASHES.size() + " more were left out as already meaning something else (see --clashes)");
            return;
        }
        if (args.length >= 2 && args[0].equals("--why")) {
            for (int i = 1; i < args.length; i++) System.out.println(args[i] + "  ->  " + parse(args[i]) + "\n    " + String.join("\n    ", why(args[i])));
            return;
        }
        for (String a : args) System.out.println(a + "  ->  " + parse(a));
    }
}
