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
 * has had enough leaves. Negative regard recovers by itself, a point a minute, so it is a grudge and not a life sentence. An apology goes further.
 */
public final class WispFeelings {
    private WispFeelings() {}

    public enum Tier { ADORES, FRIENDLY, NEUTRAL, COOL, HURT, FED_UP }

    private static final String REGARD = "GroidWispRegard", AT = "GroidWispRegardAt", KIND = "GroidWispKind", KIND_AT = "GroidWispKindAt", SERVED = "GroidWispServedAt";

    // ---------------------------------------------------------------- the number

    /** Regard now: a bad mood drifts back toward zero, a point a minute, from the last time it changed. */
    public static double regard(ServerPlayer p, long now) {
        CompoundTag d = p.getPersistentData();
        double r = d.getDouble(REGARD);
        if (r < 0 && d.contains(AT)) r = Math.min(0, r + Math.max(0, now - d.getLong(AT)) / 1200.0);
        return r;
    }

    private static void set(ServerPlayer p, double r, long now) {
        CompoundTag d = p.getPersistentData();
        d.putDouble(REGARD, Math.max(-100, Math.min(100, r)));
        d.putLong(AT, now);
    }

    public static void add(ServerPlayer p, double by, long now) {
        set(p, regard(p, now) + by, now);
    }

    public static Tier tier(ServerPlayer p, long now) {
        double r = regard(p, now);
        return r >= 50 ? Tier.ADORES : r >= 15 ? Tier.FRIENDLY : r > -15 ? Tier.NEUTRAL : r > -35 ? Tier.COOL : r > -60 ? Tier.HURT : Tier.FED_UP;
    }

    /** It did something for them: a point, at most one every 20 s. */
    public static void served(ServerPlayer p, long now) {
        CompoundTag d = p.getPersistentData();
        if (d.contains(SERVED) && now - d.getLong(SERVED) < 20 * 20) return;
        d.putLong(SERVED, now);
        if (regard(p, now) < 60) add(p, 1, now);
    }

    /** A "please", "thanks" or "sorry" (not needed, but welcome): a little, at most 10 an hour. */
    public static void kindness(ServerPlayer p, double by, long now) {
        CompoundTag d = p.getPersistentData();
        double used = d.getDouble(KIND);
        if (!d.contains(KIND_AT) || now - d.getLong(KIND_AT) > 20L * 60 * 60) {
            used = 0;
            d.putLong(KIND_AT, now);
        }
        double give = Math.min(by, 10 - used);
        if (give <= 0) return;
        d.putDouble(KIND, used + give);
        add(p, give, now);
    }

    /** They apologised: it forgives, more readily than time would. */
    public static void apology(ServerPlayer p, long now) {
        double r = regard(p, now);
        if (r < 0) set(p, r + (r > -60 ? 20 : 10), now);
        else kindness(p, 2, now);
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
        if (ALWAYS.contains(in)) return 0;
        double r = regard(p, now);
        if (r > -15) return 0;
        return Math.min(0.95, (-r - 10) / 80.0);
    }

    /**
     * How much longer its favours take to recharge for this player: 1 while it feels fine (a little shorter, x0.85, when it adores them), then longer the colder it is, to five times
     * as long once it has had enough.
     */
    public static double cooldownFactor(ServerPlayer p, long now) {
        double r = regard(p, now);
        if (r >= 50) return 0.85;
        if (r > -10) return 1.0;
        return Math.min(5.0, 1.0 + (-r - 10) / 15.0);
    }

    private static final String[] SNUB_COOL = {"Hm.", "Say it nicer.", "Not feeling it right now.", "Maybe. Maybe not.", "Ask me like you mean it.", "I heard. I'm thinking about it. ...No."};
    private static final String[] SNUB_HURT = {"No.", "You were rude. I remember.", "Do it yourself.", "I don't think I will.", "Find someone else to glow at.", "Nope."};
    private static final String[] SNUB_FED = {"...", "I'm not talking to you right now.", "Not today.", "Say sorry first.", "Hmph."};

    /** What it says instead of doing it, or null: half the time it just doesn't answer. */
    public static String snub(Tier t, RandomSource r) {
        if (r.nextBoolean()) return null;
        String[] pool = t == Tier.FED_UP ? SNUB_FED : t == Tier.HURT ? SNUB_HURT : SNUB_COOL;
        return pool[r.nextInt(pool.length)];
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

    private static final String[] MILD_FRIEND = {"Ouch. Bad day?", "That stung. I'll assume it's the boss and not me.", "Rough. Want to talk about it? I'm a light, I'm a great listener.", "Hey. That was unkind."};
    private static final String[] MILD_PLAIN = {"Noted. I keep a list.", "Careful. I'm the one holding the light.", "Rude. Noted.", "I'm choosing to hear that as affection. It's getting harder."};
    private static final String[] MILD_COLD = {"Right. Remember that when you need me.", "Wow. Okay.", "I'm remembering that.", "Keep going. I dare you."};
    private static final String[] STRONG_LINES = {"Wow. That was uncalled for.", "I don't have to take that.", "That one hurt.", "Say that again and I'm gone.", "You can say that to the dark, then."};

    public static String insulted(Tier t, int sev, RandomSource r) {
        String[] pool = sev >= 2 ? STRONG_LINES : t == Tier.ADORES || t == Tier.FRIENDLY ? MILD_FRIEND : t == Tier.NEUTRAL ? MILD_PLAIN : MILD_COLD;
        return pool[r.nextInt(pool.length)];
    }

    private static final String[] STORM_OFF = {"I'm out. Come find me when you've learnt some manners.", "Right. I'm leaving. Don't call.", "No. I'm done. Go talk to a wall.", "Goodbye. And not the nice kind."};

    public static String stormOff(RandomSource r) {
        return STORM_OFF[r.nextInt(STORM_OFF.length)];
    }

    private static final String[] FORGIVE = {"...Fine. Thank you. Don't do it again.", "Okay. Apology accepted. I'm still watching you.", "Alright. We're okay. For now.", "Thanks. That helped."};
    private static final String[] FORGIVE_PARTLY = {"Hm. Maybe. Try being nice for a bit.", "I'll think about it. Show me.", "Words are cheap. But that's a start."};

    public static String forgive(boolean deep, RandomSource r) {
        String[] pool = deep ? FORGIVE_PARTLY : FORGIVE;
        return pool[r.nextInt(pool.length)];
    }

    /** What it makes of them, for "do you like me?" and its kin. */
    public static String feeling(Tier t) {
        return switch (t) {
            case ADORES -> "I like you a lot. You're my favourite. Don't tell the others.";
            case FRIENDLY -> "We're good. You treat me well. I notice.";
            case NEUTRAL -> "We're fine. I've no complaints. Yet.";
            case COOL -> "You've been a bit rough on me. I'm keeping my distance.";
            case HURT -> "Not great. You've been unkind. I'm hurt, a little.";
            case FED_UP -> "No. Not after how you've talked to me. Say sorry and we'll see.";
        };
    }
}
