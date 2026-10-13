package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * How the Wisp feels about a player: one number, <i>regard</i> (-100..100), kept in the player's data. Nobody has to be polite to it: being served and
 * keeping it company lifts regard slowly, a "please", "thanks" or "sorry" lifts it a little (capped, so it cannot be farmed), and insults sink it. A cold
 * Wisp answers curtly and <i>ignores</i> a share of requests (never a "stop", a goodbye, an apology or a shout for help); a hurt one ignores most; one that
 * has had enough leaves. Negative regard recovers by itself, but slowly, and only as far as its <i>grudge</i> allows: every insult also adds to a grudge (0..100, which
 * itself fades only a point every quarter hour), and while the grudge stands, regard cannot climb back above -0.6 x grudge on time alone. Apologies (not spammed),
 * kindness and being served wear the grudge down; so a Wisp that was hated does not simply forget in an hour, and what it says about it remembers.
 */
public final class WispFeelings {
    private WispFeelings() {}

    public enum Tier { ADORES, FRIENDLY, NEUTRAL, COOL, HURT, FED_UP }

    private static final String REGARD = "GroidWispRegard", AT = "GroidWispRegardAt", KIND = "GroidWispKind", KIND_AT = "GroidWispKindAt", SERVED = "GroidWispServedAt",
            GRUDGE = "GroidWispGrudge", GRUDGE_AT = "GroidWispGrudgeAt", SORRY_AT = "GroidWispSorryAt";

    // ---------------------------------------------------------------- the number

    /** Regard now: a bad mood drifts back toward zero, a point a minute, from the last time it changed. */
    public static double regard(ServerPlayer p, long now) {
        CompoundTag d = p.getPersistentData();
        double r = d.getDouble(REGARD);
        if (r < 0 && d.contains(AT)) {
            double floor = -0.6 * grudge(p, now);                                  // time alone heals no further than the grudge allows
            if (r < floor) r = Math.min(floor, r + Math.max(0, now - d.getLong(AT)) / 4800.0);
        }
        return r;
    }

    /** What it holds against them (0..100): grows with insults, fades a point every quarter hour. */
    public static double grudge(ServerPlayer p, long now) {
        CompoundTag d = p.getPersistentData();
        double g = d.getDouble(GRUDGE);
        if (g > 0 && d.contains(GRUDGE_AT)) g = Math.max(0, g - Math.max(0, now - d.getLong(GRUDGE_AT)) / 18000.0);
        return g;
    }

    private static void setGrudge(ServerPlayer p, double g, long now) {
        CompoundTag d = p.getPersistentData();
        d.putDouble(GRUDGE, Math.max(0, Math.min(100, g)));
        d.putLong(GRUDGE_AT, now);
    }

    /** How deep it holds it: 0 nothing, 1 a sting, 2 a lingering one, 3 a deep one. */
    public static int grievance(ServerPlayer p, long now) {
        double g = grudge(p, now);
        return g >= 50 ? 3 : g >= 25 ? 2 : g >= 8 ? 1 : 0;
    }

    /** They were rude to it: regard sinks and the grudge grows. Said over and over, each one counts for less ({@link #damp}). */
    public static void wound(ServerPlayer p, int sev, long now) {
        double g = grudge(p, now), f = damp(p, "rude", now);
        add(p, (sev >= 2 ? -14 : -6) * f, now);
        setGrudge(p, g + (sev >= 2 ? 10 : 4) * f, now);
    }

    /**
     * They let it save their life and never said a word about it. That is worse than rude: it is being taken for granted at the one moment it counted,
     * so the regard drops hard and a grudge takes hold. Once per save at most, so it cannot be farmed, and a repeated one counts for less ({@link #damp}).
     */
    public static void spurn(ServerPlayer p, long now) {
        double f = damp(p, "spurn", now);
        if (f <= 0) return;
        double g = grudge(p, now);
        add(p, -30 * f, now);
        setGrudge(p, g + 20 * f, now);
    }

    private static final String DAMP = "GroidWispDamp_", DAMP_AT = "GroidWispDampAt_";
    /** How long since the last one before the same words count fully again. */
    private static final int DAMP_RESET = 20 * 60 * 10;

    /** How many of the same words count before ten quiet minutes are needed: kind words 2, rude ones 5 (it takes praise to heart less readily than hurt). */
    public static final int FOND_WINDOW = 2, RUDE_WINDOW = 5;

    /**
     * Diminishing returns for the same kind of words said again and again ("I love you" x10, "I hate you" x10). Kind words: the first counts fully, the second half,
     * then nothing. Rude ones: full, then 0.8, 0.6, 0.4, 0.2, then nothing. Ten quiet minutes and they count fully again. Returns the factor for this one, and counts it.
     */
    public static double damp(ServerPlayer p, String kind, long now) {
        CompoundTag d = p.getPersistentData();
        int n = now - d.getLong(DAMP_AT + kind) > DAMP_RESET ? 0 : d.getInt(DAMP + kind);
        d.putInt(DAMP + kind, n + 1);
        d.putLong(DAMP_AT + kind, now);
        boolean rude = kind.equals("rude");
        if (n >= (rude ? RUDE_WINDOW : FOND_WINDOW)) return 0;
        return rude ? 1.0 - n * 0.2 : 1.0 / (1 + n);
    }

    /** How many times in a row it has heard this kind lately (without counting this asking). */
    public static int heardLately(ServerPlayer p, String kind, long now) {
        CompoundTag d = p.getPersistentData();
        return now - d.getLong(DAMP_AT + kind) > DAMP_RESET ? 0 : d.getInt(DAMP + kind);
    }

    private static void set(ServerPlayer p, double r, long now) {
        CompoundTag d = p.getPersistentData();
        d.putDouble(REGARD, Math.max(-100, Math.min(100, r)));
        d.putLong(AT, now);
    }

    public static void add(ServerPlayer p, double by, long now) {
        set(p, regard(p, now) + by, now);
    }

    /** Admin: put the Wisp's feelings for them at the middle of a tier. A bad tier gets a grudge deep enough that time won't heal it. */
    public static void setTier(ServerPlayer p, Tier t, long now) {
        double r = switch (t) { case ADORES -> 88; case FRIENDLY -> 50; case NEUTRAL -> 0; case COOL -> -38; case HURT -> -63; case FED_UP -> -88; };
        set(p, r, now);
        setGrudge(p, r < 0 ? -r / 0.6 + 5 : 0, now);
    }

    /**
     * The band a regard falls in: strongly liked 76..100 (ADORES), liked 26..75 (FRIENDLY), neutral -25..25, disliked -26..-75 (COOL at the shallow end,
     * HURT at the deep), strongly disliked -76..-100 (FED_UP).
     */
    public static Tier tier(ServerPlayer p, long now) {
        double r = regard(p, now);
        return r >= 76 ? Tier.ADORES : r >= 26 ? Tier.FRIENDLY : r >= -25 ? Tier.NEUTRAL : r >= -50 ? Tier.COOL : r >= -75 ? Tier.HURT : Tier.FED_UP;
    }

    /** It did something for them: a point, at most one a minute. */
    public static void served(ServerPlayer p, long now) {
        CompoundTag d = p.getPersistentData();
        if (d.contains(SERVED) && now - d.getLong(SERVED) < 20 * 60) return;
        d.putLong(SERVED, now);
        if (regard(p, now) < 60) add(p, 1, now);
        double g = grudge(p, now);
        if (g > 0) setGrudge(p, g - 0.5, now);
    }

    /** A "please", "thanks" or "sorry" (not needed, but welcome): a little, scaled by the wispWarmth config, at most 10 x that an hour. */
    public static void kindness(ServerPlayer p, double by, long now) {
        CompoundTag d = p.getPersistentData();
        double used = d.getDouble(KIND);
        if (!d.contains(KIND_AT) || now - d.getLong(KIND_AT) > 20L * 60 * 60) {
            used = 0;
            d.putLong(KIND_AT, now);
        }
        double k = com.groid.cinematics.CineConfig.WISP_WARMTH.get();            // warmth builds slowly: half of what it was, and half the hourly cap
        double give = Math.min(by * k, 10 * k - used);
        if (give <= 0) return;
        d.putDouble(KIND, used + give);
        add(p, give, now);
        double g = grudge(p, now);
        if (g > 0) setGrudge(p, g - give * 0.5, now);
    }

    /** Has it heard an apology from them in the last three minutes? A second "sorry" straight after the first buys nothing. */
    public static boolean apologisedLately(ServerPlayer p, long now) {
        CompoundTag d = p.getPersistentData();
        return d.contains(SORRY_AT) && now - d.getLong(SORRY_AT) < 20L * 180;
    }

    /** They apologised: it forgives, more readily than time would, and the grudge eases (a repeated one, soon after, does nothing). */
    public static void apology(ServerPlayer p, long now) {
        if (apologisedLately(p, now)) return;
        p.getPersistentData().putLong(SORRY_AT, now);
        double r = regard(p, now), g = grudge(p, now);
        if (r < 0) set(p, r + (r > -75 ? 20 : 10), now);
        else kindness(p, 2, now);
        if (g > 0) setGrudge(p, g - (g >= 50 ? 12 : 18), now);
    }

    /** Company, once every few minutes while it is out. */
    public static void company(ServerPlayer p, long now) {
        if (regard(p, now) < 40) add(p, 1, now);
    }

    // ---------------------------------------------------------------- ignoring

    /** Intents it always answers, whatever it thinks of them: control over it, a goodbye, an apology, a cry for help. */
    private static final Set<WispTalk.Intent> ALWAYS = Set.of(WispTalk.Intent.STOP, WispTalk.Intent.PAUSE, WispTalk.Intent.RESUME, WispTalk.Intent.GOODBYE, WispTalk.Intent.GO_AWAY, WispTalk.Intent.SILENCE,
            WispTalk.Intent.NEVER, WispTalk.Intent.SORRY, WispTalk.Intent.INSULT, WispTalk.Intent.ALERT, WispTalk.Intent.STATUS);

    /** The chance it ignores this request: 0 while it feels fine, a few percent at the first chill, about 60% when hurt, nearly always when it has had enough. */
    public static double ignoreChance(ServerPlayer p, WispTalk.Intent in, long now) {
        if (ALWAYS.contains(in) || !WispMoods.SOCIAL.contains(in)) return 0;           // requests are always heard; only chatter is ignored
        double r = regard(p, now);
        if (r > -25) return 0;
        return Math.min(0.95, (-r - 25) / 70.0);
    }

    /**
     * How much longer its favours take to recharge for this player: 1 while it feels fine (shorter when it likes them: x0.8 friendly, x0.6 adoring), then longer the colder it is, to five times
     * as long once it has had enough.
     */
    public static double cooldownFactor(ServerPlayer p, long now) {
        double r = regard(p, now);
        if (r >= 76) return 0.6;                                                     // it adores them: it is quicker to help again
        if (r >= 26) return 0.8;
        if (r >= -25) return 1.0;
        return Math.min(5.0, 1.0 + (-r - 25) / 15.0);
    }

    private static final String[] SNUB_COOL = {"Hm.", "Say it nicer.", "Not feeling it right now.", "Maybe. Maybe not.", "Ask me like you mean it.", "I heard. I'm thinking about it. ...No.",
            "You could try 'please'. It's a whole word.", "Mm. Ask again, politely.", "I'm busy being a light.", "Manners cost nothing. I'd know, I cost nothing either.", "Interesting tone. Try another.",
            "Try it with a 'please' and we'll see.", "Nope. And not even a little sorry.", "Ask me again once you've warmed me back up."};
    private static final String[] SNUB_HURT = {"No.", "You were rude. I remember.", "Do it yourself.", "I don't think I will.", "Find someone else to glow at.", "Nope.", "Say sorry first.",
            "After what you said? Cute.", "I'm still stinging, thanks.", "Ask me again when you've apologised.", "You don't get favours for free. Not from me. Not today.",
            "You may as well be talking to the wall. I'm just glowing at it.", "No. And I won't feel bad about it either.", "Ask again once you've said the word."};
    private static final String[] SNUB_FED = {"...", "I'm not talking to you right now.", "Not today.", "Say sorry first.", "Hmph.", "Talk to the wall. It has better manners.", "I have nothing for you.",
            "You know what you did.", "Apologise. Then we'll talk.", "*turns away*", "We're past that.", "Do it yourself. In the dark. I'm fine here.", "The light you want isn't on right now."};

    /** What it says instead of doing it, or null: half the time it just doesn't answer. */
    public static String snub(Tier t, RandomSource r) {
        if (r.nextBoolean()) return null;
        String[] pool = t == Tier.FED_UP ? SNUB_FED : t == Tier.HURT ? SNUB_HURT : SNUB_COOL;
        return pool[r.nextInt(pool.length)];
    }

    /** What a line asks of them, so that their next words can answer it: {@code "sorry"} (it wants an apology), {@code "polite"} (it wants asking nicely), or {@code ""}. */
    public static String demands(String line) {
        String l = line.toLowerCase(Locale.ROOT);
        if (l.contains("sorry") || l.contains("apolog")) return "sorry";
        if (l.contains("nicer") || l.contains("polite") || l.contains("please") || l.contains("mean it") || l.contains("manners") || l.contains("nicely") || l.contains("tone")) return "polite";
        return "";
    }

    /** They said sorry right after it asked for one: it knows what they are answering. */
    private static final String[] SORRY_ASKED_OK = {"There it is. Thank you. That wasn't so hard.", "...Okay. You said it. That means something, coming from you.", "That's what I wanted. Thank you.",
            "Fine. You asked me to ask, and I asked, and you said it. We're good.", "Thank you for saying it. I mean that."};
    private static final String[] SORRY_ASKED_PARTLY = {"I did say 'say sorry'. Fair play. I'm still sore, but it helps.", "Thank you. I'm not over it yet. Keep being kind and I will be.", "Okay. That's a start. I'll get there."};
    private static final String[] SORRY_AGAIN = {"You already said that. Show me, don't tell me.", "Once was enough. Now be nice for a while.", "I heard you the first time. Time will do the rest.", "Saying it twice doesn't count twice."};
    private static final String[] POLITE_OK = {"See? That wasn't hard. Now, what do you need?", "Much better. Thank you.", "There. Manners. I'll do it.", "That's the tone. Okay."};

    public static String sorryAsked(boolean deep, RandomSource r) {
        String[] pool = deep ? SORRY_ASKED_PARTLY : SORRY_ASKED_OK;
        return pool[r.nextInt(pool.length)];
    }

    public static String sorryAgain(RandomSource r) {
        return SORRY_AGAIN[r.nextInt(SORRY_AGAIN.length)];
    }

    public static String politeOk(RandomSource r) {
        return POLITE_OK[r.nextInt(POLITE_OK.length)];
    }

    // ---------------------------------------------------------------- how they speak to it

    /** Words that are an insult when aimed at it (typos are put right first: "stoopid", "usless", "retarted"). */
    private static final List<String> RUDE = List.of("stupid", "dumb", "dumbass", "idiot", "moron", "useless", "worthless", "trash", "garbage", "pathetic", "loser", "annoying", "ugly", "lame", "shitty", "crappy", "terrible",
            "awful", "retarded", "retard", "braindead", "clown", "bitch", "bastard", "asshole", "jackass", "dipshit", "imbecile", "cretin", "failure", "suck", "sucks", "sux");
    private static final Set<String> RUDE_ALIAS = Set.of("stoopid", "stupd", "stuped", "dum", "usless", "uselss", "retarted", "tard", "tarded");
    /** Its names, however it is called: a bare "stupid ghost" is for it. */
    private static final Set<String> NAMES = Set.of("wisp", "wisps", "ghost", "ghostie", "spirit", "orb", "lantern", "glowstick", "bulb", "nightlight", "firefly");
    /** Who else an insult could be aimed at: "you". */
    private static final Set<String> YOU = Set.of("you", "u", "youre", "ur", "your", "ya", "yourself", "urself", "thing");
    /** Before a rude word, these say it is about something else ("this boss is trash"). */
    private static final Set<String> ELSEWHERE = Set.of("this", "that", "it", "its", "boss", "mob", "game", "server", "lag", "he", "she", "they", "them", "these", "those", "luck", "pack", "mod", "fight", "gear", "build", "world");

    private static final Pattern STRONG = Pattern.compile(
            "\\b(fuck|fck|fuk|fk|screw)\\s*(you|u|ya|off|of|yourself|urself|yo)\\b"
                    + "|\\bpiss\\s*off\\b|\\bpissoff\\b"
                    + "|\\b(kys|kill yourself|go die|drop dead|go to hell|rot in hell)\\b"
                    + "|\\b(fucking|fuckin|fucken|fkn|goddamn|damn)\\s+(\\w+\\s+)?(useless|stupid|dumb|trash|garbage|worthless|pathetic|annoying|terrible|awful|idiot|moron|retarded|retard|bitch|loser|failure)\\b"
                    + "|\\bretard\\w*\\b|\\bhate\\s+(you|u|ya)\\b");

    /**
     * How rudely they spoke to it: 0 not at all, 1 an insult, 2 a vicious one. {@code toIt}: it is plain the message is for it (it was named, or it is the one
     * they are talking to); otherwise the insult has to name it itself ("stupid ghost").
     */
    public static int severity(String text, boolean toIt) {
        String t = squeeze(text.toLowerCase(Locale.ROOT).replace("’", "").replace("'", "").replace('@', 'a').replace('0', 'o').replace('1', 'i').replace('3', 'e').replace('$', 's'));
        List<String> w = new ArrayList<>();
        Matcher m = Pattern.compile("[a-z]+").matcher(t);
        while (m.find()) w.add(fix(m.group()));
        String line = String.join(" ", w);
        boolean named = false, you = false;
        for (String x : w) {
            named |= NAMES.contains(x) || WispTalk.isName(x);
            you |= YOU.contains(x);
        }
        boolean aimed = toIt || named;
        if (STRONG.matcher(line).find() && (aimed || you)) return 2;
        for (int i = 0; i < w.size(); i++) {
            if (!RUDE.contains(w.get(i))) continue;
            boolean elsewhere = false;
            for (int j = Math.max(0, i - 3); j < i; j++) elsewhere |= ELSEWHERE.contains(w.get(j));
            if (elsewhere) continue;
            for (int j = Math.max(0, i - 4); j <= Math.min(w.size() - 1, i + 3); j++) {
                String x = w.get(j);
                if (j != i && (NAMES.contains(x) || WispTalk.isName(x) || YOU.contains(x))) return 1;
            }
            if (toIt && w.size() <= 3) return 1;                                    // "useless." / "so stupid", said straight to it
        }
        return 0;
    }

    private static String squeeze(String s) {
        return s.replaceAll("(.)\\1{2,}", "$1$1");
    }

    private static String fix(String w) {
        if (RUDE_ALIAS.contains(w)) return w.startsWith("ret") || w.startsWith("tard") ? "retarded" : w.startsWith("dum") ? "dumb" : w.startsWith("us") ? "useless" : "stupid";
        if (w.length() >= 5) for (String r : RUDE) if (r.length() >= 5 && Math.abs(r.length() - w.length()) <= 1 && WispTalk.distance(w, r) <= 1) return r;
        return w;
    }

    /** Does the message name something only it is called ("ghost", "orb", "spirit"), so an insult in it is not meant for another player? */
    public static boolean namesIt(String text) {
        for (String x : text.toLowerCase(Locale.ROOT).split("[^a-z]+")) if (NAMES.contains(x)) return true;
        return false;
    }

    // ---------------------------------------------------------------- what it says

    private static final String[] MILD_FRIEND = {"Ouch. Bad day?", "That stung. I'll assume it's the boss and not me.", "Rough. Want to talk about it? I'm a light, I'm a great listener.", "Hey. That was unkind.",
            "That's not like you. Is something wrong?", "I'll forgive it. This once. Because I like you.", "Hey. I'm on your side, remember?", "That one landed. From you, it always does."};
    private static final String[] MILD_PLAIN = {"Noted. I keep a list.", "Careful. I'm the one holding the light.", "Rude. Noted.", "I'm choosing to hear that as affection. It's getting harder.",
            "That wasn't necessary.", "I have feelings. Small ones. They're glowing at you disapprovingly.", "Alright. That's one for the list.", "You keep poking. I keep glowing. I'm not sure who's winning."};
    private static final String[] MILD_COLD = {"Right. Remember that when you need me.", "Wow. Okay.", "I'm remembering that.", "Keep going. I dare you.", "Add it to the pile.", "Same tone as last time. Same result.",
            "You're really committed to this, aren't you.", "There it is. Right on schedule.", "I'd take that back if I were you. I'm not, though."};
    private static final String[] MILD_HURT = {"That's the last thing I needed.", "...I'm not even surprised anymore.", "I'm trying to help you, you know.", "You keep doing that. It adds up.",
            "I'd say 'ouch', but you'd only do it again.", "You said it so easily. That's the part that stings.", "I can take a lot. Not this. Not from you."};
    private static final String[] MILD_FED = {"...", "Of course.", "I'm not going to answer that.", "That's why I don't talk to you.", "*dims a little*", "I'm not even going to dignify that.", "Noted. Filed. Forgotten. Hopefully."};
    private static final String[] STRONG_LINES = {"Wow. That was uncalled for.", "I don't have to take that.", "That one hurt.", "Say that again and I'm gone.", "You can say that to the dark, then.",
            "That was vicious. I won't forget it.", "I was right here. I heard every word.", "Okay. That's a line. You crossed it.",
            "I was helping you. I was right here, helping you.", "Say it again. I dare you. I'm almost gone already."};
    /** Said on top when it is already holding a grudge: "again". */
    private static final String[] AGAIN = {"And again.", "Again. Of course.", "Not the first time.", "Still on the list.", "Still sore from last time, too."};

    public static String insulted(Tier t, int sev, RandomSource r) {
        String[] pool = sev >= 2 ? STRONG_LINES : t == Tier.ADORES || t == Tier.FRIENDLY ? MILD_FRIEND : t == Tier.NEUTRAL ? MILD_PLAIN : t == Tier.COOL ? MILD_COLD : t == Tier.HURT ? MILD_HURT : MILD_FED;
        return pool[r.nextInt(pool.length)];
    }

    /** {@link #insulted}, and a reminder when it has not got over the last time. */
    public static String insulted(ServerPlayer p, int sev, RandomSource r, long now) {
        String line = insulted(tier(p, now), sev, r);
        if (grievance(p, now) >= 2 && r.nextInt(3) == 0) line = AGAIN[r.nextInt(AGAIN.length)] + " " + line;
        return line;
    }

    private static final String[] STORM_OFF = {"I'm out. Come find me when you've learnt some manners.", "Right. I'm leaving. Don't call.", "No. I'm done. Go talk to a wall.", "Goodbye. And not the nice kind.",
            "That's it. I'm going. Say sorry if you want me back.", "I'll be over there. Far over there. Apologise first.", "Enough. I'm gone. You know where the 'sorry' is."};

    public static String stormOff(RandomSource r) {
        return STORM_OFF[r.nextInt(STORM_OFF.length)];
    }

    private static final String[] FORGIVE = {"...Fine. Thank you. Don't do it again.", "Okay. Apology accepted. I'm still watching you.", "Alright. We're okay. For now.", "Thanks. That helped.",
            "Okay. I'll let it go. I remember, but I'll let it go.", "That's better. We're fine. Try being nicer to me, though."};
    private static final String[] FORGIVE_PARTLY = {"Hm. Maybe. Try being nice for a bit.", "I'll think about it. Show me.", "Words are cheap. But that's a start.", "I hear you. I'm not there yet.",
            "Okay. Sorry accepted, a little. The rest you earn."};

    public static String forgive(boolean deep, RandomSource r) {
        String[] pool = deep ? FORGIVE_PARTLY : FORGIVE;
        return pool[r.nextInt(pool.length)];
    }

    private static final String[] FEEL_ADORES = {"I like you a lot. You're my favourite. Don't tell the others.", "You're my person. I'd glow for you all night.", "Honestly? Best human I've had. Don't let it go to your head.",
            "You're the reason I keep my glow up.", "I don't have a list, but if I did you'd be at the top of it. And the middle. And the bottom.", "Everyone else is scenery. You're the whole view."};
    private static final String[] FEEL_FRIENDLY = {"We're good. You treat me well. I notice.", "I like you. You say please. Do you know how rare that is?", "Pretty well. You're one of the good ones.",
            "You've been kind. I keep track of kind, and it's a short list.", "I look forward to you calling. That's a real thing I just said.", "Good. Keep it that way and I'll keep you lit."};
    private static final String[] FEEL_NEUTRAL = {"We're fine. I've no complaints. Yet.", "Fine. Neutral. A solid, reliable glow.", "Nothing to report. Be nice and it gets better.",
            "Fine. That's not a complaint. If it were, you'd know.", "We're at the part before the good part. Be patient with me.", "Neutral. A long way from done. That's the whole report."};
    private static final String[] FEEL_COOL = {"You've been a bit rough on me. I'm keeping my distance.", "A little cold, if I'm honest. You know why.", "Not warm. Not hostile. Wary.",
            "I'd be warmer if you'd been nicer. That's just maths.", "We're in the bit where I still help, just not happily.", "Cooling. Not cooled. There's a difference. Barely."};
    private static final String[] FEEL_HURT = {"Not great. You've been unkind. I'm hurt, a little.", "Hurt. And I'm good at holding it. It's the glow, it traps heat.", "I don't enjoy being your punching bag.",
            "Hurt, and still here. That's the hard part.", "You've been unkind, and it's sticking. Sorry is the word.", "I'm keeping my distance. Not far. Just enough to glow at you sideways."};
    private static final String[] FEEL_FED = {"No. Not after how you've talked to me. Say sorry and we'll see.", "I don't like you right now. That's the truth. An apology would be a start.", "Honestly? I can barely look at you.",
            "I'm done for now. Mean a sorry and I'll be here. Barely.", "I'm a light. Lights don't like being talked to like that.", "Ask me again once you've been nice. I'll know if you mean it."};
    /** Not hostile now, but it has not forgotten. */
    private static final String[] FEEL_REMEMBERS = {"We're okay now. I haven't forgotten how you talked to me, though.", "Mostly fine. Mostly. There's a bruise, and it's still there.",
            "I've calmed down. I'm still keeping an eye on you.", "Fine. Fine-ish. There's a mark where you were unkind.", "We're good again. I remember anyway. I remember everything. It's all I have."};

    /** What it makes of them, for "do you like me?" and its kin. */
    public static String feeling(Tier t) {
        return feeling(t, RandomSource.create());
    }

    public static String feeling(Tier t, RandomSource r) {
        String[] pool = switch (t) {
            case ADORES -> FEEL_ADORES;
            case FRIENDLY -> FEEL_FRIENDLY;
            case NEUTRAL -> FEEL_NEUTRAL;
            case COOL -> FEEL_COOL;
            case HURT -> FEEL_HURT;
            case FED_UP -> FEEL_FED;
        };
        return pool[r.nextInt(pool.length)];
    }

    public static String feeling(ServerPlayer p, long now, RandomSource r) {
        Tier t = tier(p, now);
        if ((t == Tier.NEUTRAL || t == Tier.FRIENDLY) && grievance(p, now) >= 1) return FEEL_REMEMBERS[r.nextInt(FEEL_REMEMBERS.length)];
        return feeling(t, r);
    }

    // ---------------------------------------------------------------- how it greets them again, and how it sounds in passing

    private static final String[] BACK_WARM = {"There you are! Hello.", "You called! Hi!", "Hello again! I'm glad.", "Oh good, it's you.", "Hi! I was hoping it was you.", "You're back. I kept your spot. Well, the air where it is."};
    private static final String[] BACK_PLAIN = {"Hello again.", "Back again. What do you need?", "Yes? I'm here.", "Hello. What are we doing?", "You called. I'm here."};
    private static final String[] BACK_COOL = {"Hello. I came, didn't I?", "Yes. I'm here. Don't make me regret it.", "What.", "I came. That'll have to do.", "Hello. I'm being polite. Barely."};
    private static final String[] BACK_HURT = {"I'm here. Not happy about it.", "You called. I came. That's all.", "What do you want?", "I came. We're not okay yet.", "I'm here. Don't read into it."};
    private static final String[] BACK_FED = {"...I'm here. For now.", "Only because you called. Don't push it.", "What.", "I came. That's the whole thing.", "Yes. What."};

    public static String back(ServerPlayer p, long now, boolean fond, RandomSource r) {
        String[] pool = switch (tier(p, now)) {
            case ADORES, FRIENDLY -> fond ? BACK_WARM : BACK_PLAIN;
            case NEUTRAL -> BACK_PLAIN;
            case COOL -> BACK_COOL;
            case HURT -> BACK_HURT;
            case FED_UP -> BACK_FED;
        };
        return pool[r.nextInt(pool.length)];
    }

    // ---------------------------------------------------------------- how it says hello, by how it feels

    private static final String[] HELLO_ADORES = {"You're here!", "There's my favourite person!", "Hi! I was just thinking about you.", "Oh, hello! I'm so glad it's you.", "You! Hi! Good.", "Hello, hello. Best part of the day, right here."};
    private static final String[] HELLO_FRIENDLY = {"Hey. Good to see you.", "Hello, you. What are we up to?", "Hi! I was hoping you'd say something.", "Hi! I'm here, obviously.", "Hello again. Nice one.", "Hey, you. I like this part of the day."};
    private static final String[] HELLO_PLAIN = {"Hello.", "Hey. What's up?", "Yes? I'm here.", "Hello. Need something?", "Hi. I'm all light."};
    private static final String[] HELLO_COOL = {"Hello.", "Hey. I'm still cooling off.", "Oh. It's you.", "Yes. Hello.", "Hi. Let's keep it civil."};
    private static final String[] HELLO_HURT = {"Hello. We're not okay, you know that.", "Oh. Hello.", "Hi. I haven't forgotten.", "Hello. Say something kind or don't.", "You. Hi."};
    private static final String[] HELLO_FED = {"Hello. That's all you're getting.", "Oh. It's you.", "Hi. Don't push it.", "Hello. Against my better judgement.", "You. ...Fine. Hello."};

    /** A hello for how it feels about them. The plain middle is the caller's own greeting; the warm and cold ends are here. */
    public static String hello(Tier t, RandomSource r) {
        String[] pool = switch (t) {
            case ADORES -> HELLO_ADORES;
            case FRIENDLY -> HELLO_FRIENDLY;
            case NEUTRAL -> HELLO_PLAIN;
            case COOL -> HELLO_COOL;
            case HURT -> HELLO_HURT;
            case FED_UP -> HELLO_FED;
        };
        return pool[r.nextInt(pool.length)];
    }

    private static final String[] IDLE_ADORES = {"I'm glad it's you I'm floating next to.", "You know, you're pretty great. For someone who walks into lava.", "If I had a heart, it'd be doing a thing right now.",
            "Best light-to-human ratio in the whole pack, this.", "Stay safe, okay? I like our little walks.", "I'd follow you into the Nether. I have. I would again.", "You're the best thing I've got. And I've got a torch.", "Hey. Just checking you're still there. Good."};
    private static final String[] IDLE_FRIENDLY = {"Nice day. Well. Nice night. You know what I mean.", "I'm having a good time, you know. Thanks for the company.", "You're easy to follow. Mostly straight lines.", "Thanks for not swatting me. It's a low bar, but still.",
            "You're good company. I don't say that to just anyone. There's no one else anyway.", "I'm enjoying this. Whatever this is. Walking, mostly.", "You've got a nice way about you. Quiet. Nice."};
    private static final String[] IDLE_COOL = {"I'm still here. Just so you know.", "Hm.", "Nothing to say. Nothing nice, anyway.", "I'm only here because I said I would be.", "Don't read into the quiet. ...Read into it a bit.", "Still annoyed. Still here. Figure that out."};
    private static final String[] IDLE_HURT = {"Still thinking about what you said.", "I hover quietly. It's all I've got left.", "Don't mind me. I'll just be here, hurt.", "You could say sorry, you know. The word's right there.",
            "The word's 'sorry'. I'll wait. I'm good at waiting.", "I'm not ignoring you. I'm just... not. It's different."};
    private static final String[] IDLE_FED = {"...", "I'm not speaking to you. I'm just floating.", "Silent. On purpose.", "If you want me to talk, you know what to say.",
            "I'll be over here. Glowing. Grudgingly.", "I only follow you because I don't trust you in the dark.", "Don't mistake this for forgiving."};
    private static final String[] IDLE_REMEMBER = {"I'm over it. Mostly. I just wanted you to know I remember.", "I haven't forgotten, but I'm trying. Thanks for being better lately.", "It's getting easier. Keep it up.",
            "I'm fine now. There's just a bit of it left, and it still glows wrong.", "You've been good. I noticed. I'm still cautious. That's fair."};

    /** An idle remark that comes from how it feels about them, or null (it is happy enough to say anything). */
    public static String idleMood(ServerPlayer p, long now, RandomSource r) {
        Tier t = tier(p, now);
        String[] pool = switch (t) {
            case ADORES -> r.nextInt(3) == 0 ? IDLE_ADORES : null;
            case FRIENDLY -> r.nextInt(4) == 0 ? IDLE_FRIENDLY : null;
            case NEUTRAL -> grievance(p, now) >= 1 && r.nextInt(3) == 0 ? IDLE_REMEMBER : null;
            case COOL -> IDLE_COOL;
            case HURT -> IDLE_HURT;
            case FED_UP -> IDLE_FED;
        };
        return pool == null ? null : pool[r.nextInt(pool.length)];
    }

    private static final String[] CODA_COOL = {"Don't say I never help.", "You're welcome. In case you were going to forget.", "That's me being the bigger light."};
    private static final String[] CODA_HURT = {"I came anyway. Remember that.", "You didn't deserve this warning, but someone else might have been hurt.", "Don't thank me. I'd only be annoyed if you did."};

    /** Tacked on to a warning it gave a player who is cold to it, or null. */
    public static String warnCoda(Tier t, RandomSource r) {
        if (r.nextInt(2) == 0) return null;
        return switch (t) {
            case COOL -> CODA_COOL[r.nextInt(CODA_COOL.length)];
            case HURT, FED_UP -> CODA_HURT[r.nextInt(CODA_HURT.length)];
            default -> null;
        };
    }
}
