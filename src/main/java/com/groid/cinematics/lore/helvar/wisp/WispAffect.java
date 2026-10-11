package com.groid.cinematics.lore.helvar.wisp;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * How a sentence feels, read from its words: "Wisp, I love you and you mean a lot to me" is affection for the Wisp, "I had a really bad day" is the player sad
 * (not an insult), "my dog died" is grief (not lore about the hound). Phrases carry a kind and a weight; "so", "really", "honestly" make it stronger; "not" or
 * "don't" just before a phrase cancels it (and "I don't love you" is a cold thing to say). Pure text; {@link #PROTOTYPES} are what the brain learns these
 * feelings sound like, so wordings no phrase here covers still land ("you're the reason I keep playing").
 */
public final class WispAffect {
    private WispAffect() {}

    /** {@code toIt}: about the Wisp (love, praise, thanks, coldness) rather than about how the player is. */
    public enum Kind {
        LOVE(true), PRAISE(true), THANKS(true), MISSED(true), COLD(true), SAD(false), GRIEF(false), HAPPY(false), PROUD(false), SCARED(false), TIRED(false), BORED(false), ANGRY(false), LONELY(false);

        public final boolean toIt;

        Kind(boolean toIt) {
            this.toIt = toIt;
        }
    }

    public record Affect(Kind kind, double strength) {}

    private record Cue(Kind kind, double weight, Pattern rx) {}

    private static final List<Cue> CUES = new ArrayList<>();

    private static void cue(Kind k, double w, String... regexes) {
        for (String r : regexes) CUES.add(new Cue(k, w, Pattern.compile("(?<![a-z])(?:" + r + ")(?![a-z])")));
    }

    private static final String I_AM = "(?:im|i am|i feel|i feel so|i feel really|feeling|i was|ive been|i have been|i got|i get)";
    private static final String SO = "(?:so |really |very |super |kinda |a bit |pretty |extremely |incredibly |totally )?";

    static {
        cue(Kind.LOVE, 0.9, "i love you", "love you", "ily", "luv you", "luv u", "love u", "i adore you", "adore you", "i care about you", "care about you so much", "you mean (?:a lot|so much|everything|the world|a great deal|more than you know|alot) to me",
                "you mean (?:a lot|so much|everything|the world)", "youre (?:my|the) (?:best friend|bestie|favou?rite|whole world|everything)", "my (?:best friend|bestie|buddy)", "my favou?rite (?:wisp|light|person|thing in the world|friend)", "best friend", "lost without you",
                "dont know what id do without you", "couldnt do (?:this|it) without you", "glad (?:youre|you are|i have you|i met you|youre here|youre with me)", "lucky to have you", "happy (?:youre|you are) here",
                "youre (?:so )?(?:special|important|precious|wonderful|the best|my favou?rite)", "you make me (?:happy|smile|feel better|feel safe)", "never leave me", "dont ever leave", "stay with me forever",
                "youre family", "you are family", "my little (?:buddy|friend|light)", "love you so much", "love you lots", "i really like you", "i like you a lot", "youre the best thing", "best thing (?:in|about)",
                "the reason i (?:keep playing|play|log on)", "i trust you", "you matter", "you complete me", "hug", "hugs", "big hug");
        cue(Kind.LOVE, 0.6, "i like you", "like you", "my wisp", "cutie");
        cue(Kind.PRAISE, 0.7, "good job", "great job", "nice job", "well done", "nice work", "great work", "good work", "proud of you", "youre (?:so |really )?(?:smart|clever|cute|adorable|pretty|beautiful|cool|amazing|awesome|great|helpful|useful|brilliant|funny|good at this|a genius|a legend|the goat)",
                "you are (?:so |really )?(?:smart|clever|cute|adorable|pretty|beautiful|cool|amazing|awesome|great|helpful|useful|brilliant|funny)", "so (?:cute|smart|helpful|cool)", "good wisp", "best wisp", "clever wisp", "nice one", "you nailed it", "legend", "goat");
        cue(Kind.THANKS, 0.7, "thank you", "thanks", "thank u", "thx", "ty", "tysm", "appreciate (?:it|you|that|everything|all)", "grateful", "cheers", "much appreciated", "always being there", "for everything", "for helping");
        cue(Kind.MISSED, 0.8, "i missed you", "missed you", "miss you", "i miss you", "been a while", "long time no see", "where have you been", "where were you(?: all this time| this whole time)?$", "its been forever");
        cue(Kind.COLD, 0.8, "i hate you", "hate you", "dont like you", "i dont love you", "dont love you", "you suck", "youre (?:useless|stupid|annoying|dumb|worthless|the worst|a pain)", "go die", "nobody likes you", "i wish you were gone", "i regret");
        cue(Kind.SAD, 0.8, I_AM + " " + SO + "(?:sad|down|upset|unhappy|miserable|depressed|blue|low|awful|terrible|bad|crap|horrible|heartbroken|hurt|empty|broken|stressed|overwhelmed|worried)",
                "(?:bad|rough|terrible|awful|horrible|long|hard|sad|tough|crap|crappy|worst) day", "(?:bad|rough|terrible|awful|hard|tough) (?:week|time|night)", "not (?:a )?good day", "want to cry", "crying", "i cried", "nobody likes me",
                "no one likes me", "everyone hates me", "i failed", "i messed up", "i suck", "im a failure", "life is hard", "life sucks", "had a fight", "got dumped", "broke up", "i lost my job", "i got fired", "failed my test",
                "failed (?:a|the|my) (?:test|exam|class)", "not okay", "not ok", "im not fine", "everything is going wrong");
        cue(Kind.GRIEF, 1.0, "(?:my|our) (?:dog|cat|pet|bird|fish|hamster|rabbit|horse|grandma|grandpa|grandmother|grandfather|mom|mum|dad|mother|father|friend|uncle|aunt|brother|sister|cousin|parrot|wolf) (?:died|passed|passed away|is dead|got killed|was killed)",
                "(?:died|passed away) (?:today|yesterday|last night|last week)", "i lost my (?:dog|cat|pet|grandma|grandpa|mom|mum|dad|friend)", "rest in peace", "funeral", "grieving");
        cue(Kind.HAPPY, 0.7, I_AM + " " + SO + "(?:happy|excited|glad|thrilled|stoked|hyped|great|amazing|awesome|good|fantastic|over the moon|pumped)", "(?:great|amazing|awesome|best|perfect|wonderful) day", "(?:a|such a|really|very) good day", "good day today", "best day",
                "yay", "woo+", "woohoo", "lets go+", "lets gooo", "so happy", "i got a (?:new|job|dog|cat|puppy|kitten)", "i passed", "i won", "good news", "great news");
        cue(Kind.PROUD, 0.8, "we did it", "i did it", "i made it", "we made it", "finally (?:got|beat|killed|did|made|found|finished)", "i beat", "we beat", "i killed (?:him|her|it|the)", "i finished", "i built", "look what i (?:built|made|did)", "i survived");
        cue(Kind.SCARED, 0.7, I_AM + " " + SO + "(?:scared|afraid|terrified|nervous|frightened|anxious|spooked|freaked out)", "freaking out", "this is (?:so )?(?:scary|creepy|terrifying)", "scares me", "im afraid of");
        cue(Kind.TIRED, 0.6, I_AM + " " + SO + "(?:tired|exhausted|sleepy|worn out|drained|knackered|beat)", "need (?:some )?sleep", "so tired", "cant stay awake");
        cue(Kind.BORED, 0.5, I_AM + " " + SO + "bored", "so bored", "nothing to do", "this is boring");
        cue(Kind.ANGRY, 0.7, I_AM + " " + SO + "(?:angry|mad|furious|annoyed|pissed|fuming|frustrated|irritated)", "i hate (?:this|that|it|everything|my|the|when|creepers|phantoms|this game)", "this game is (?:stupid|dumb|trash|garbage)",
                "so annoying", "rage quit", "ragequit", "im gonna lose it", "drives me crazy");
        cue(Kind.LONELY, 0.8, I_AM + " " + SO + "(?:lonely|alone|isolated)", "nobody (?:is|plays) (?:on|online|here)", "no one (?:is|plays) (?:on|online|here)", "all alone", "no friends", "no one to (?:talk|play) (?:to|with)");
    }

    private static final Pattern NEG = Pattern.compile("(?:^|\\s)(?:not|dont|do not|never|isnt|wasnt|arent|cant|wont|no longer)\\s+(?:\\S+\\s+)?$");
    private static final Pattern MORE = Pattern.compile("(?<![a-z])(?:so|really|very|truly|honestly|deeply|always|a lot|so much|super|extremely|incredibly|genuinely|seriously)(?![a-z])");

    /** Lower case, apostrophes gone, anything else a space: "You're" is "youre". */
    static String plain(String text) {
        return " " + text.toLowerCase(Locale.ROOT).replace("'", "").replace("’", "").replaceAll("[^a-z0-9 ]", " ").replaceAll("\\s+", " ").trim() + " ";
    }

    /** The strongest feeling in the sentence, or null if it has none worth answering (strength 0..1). */
    public static Affect read(String text) {
        String t = plain(text);
        Map<Kind, Double> score = new EnumMap<>(Kind.class);
        for (Cue c : CUES) {
            Matcher m = c.rx.matcher(t);
            while (m.find()) {
                boolean neg = NEG.matcher(t.substring(0, m.start())).find();
                if (neg) {
                    if (c.kind == Kind.LOVE || c.kind == Kind.PRAISE || c.kind == Kind.THANKS) score.merge(Kind.COLD, 0.5, Math::max);      // "I don't love you"
                    continue;                                                  // "I'm not sad" is not sadness
                }
                score.merge(c.kind, c.weight, (a, b) -> Math.max(a, b) + 0.1);  // several cues of one feeling: surer
            }
        }
        if (score.isEmpty()) return null;
        Kind best = null;
        double top = 0;
        for (var e : score.entrySet()) if (e.getValue() > top) {
            top = e.getValue();
            best = e.getKey();
        }
        Matcher m = MORE.matcher(t);
        int more = 0;
        while (m.find()) more++;
        double extra = 0;
        for (var e : score.entrySet()) if (e.getKey() != best && e.getKey().toIt == best.toIt && e.getKey() != Kind.COLD) extra += 0.1;      // love and thanks together: warmer still
        return new Affect(best, Math.min(1.0, top + 0.08 * more + extra));
    }

    /** What these feelings sound like, for the brain to learn (wordings no cue above has). */
    static final String[][] PROTOTYPES = {
            {"LOVE", "you mean the world to me"}, {"LOVE", "you are the reason i keep playing"}, {"LOVE", "i dont know what i would do without you"}, {"LOVE", "you are my favourite part of this game"},
            {"LOVE", "i am so glad i met you"}, {"LOVE", "you are always there for me"}, {"LOVE", "i will always protect you"}, {"LOVE", "you make this world feel less lonely"}, {"LOVE", "i think of you as family"},
            {"LOVE", "you are the best companion anyone could have"}, {"LOVE", "having you around makes me happy"}, {"LOVE", "i really care about you little light"}, {"LOVE", "you are precious to me"},
            {"LOVE", "you are my best buddy"}, {"LOVE", "i would never leave you"}, {"LOVE", "you are so dear to me"}, {"LOVE", "i trust you with my life"}, {"LOVE", "you light up my day"},
            {"PRAISE", "you are really good at your job"}, {"PRAISE", "that was impressive"}, {"PRAISE", "you are so smart"}, {"PRAISE", "you did amazing"}, {"PRAISE", "you are a lifesaver"},
            {"PRAISE", "you are the most helpful thing in this world"}, {"PRAISE", "you are adorable"}, {"PRAISE", "you look great today"}, {"PRAISE", "you are getting good at this"},
            {"THANKS", "i appreciate everything you do for me"}, {"THANKS", "thank you for looking after me"}, {"THANKS", "thanks for having my back"}, {"THANKS", "i owe you one"}, {"THANKS", "you saved my life"},
            {"MISSED", "i was thinking about you"}, {"MISSED", "it feels like forever since we talked"}, {"MISSED", "i couldnt wait to see you again"},
            {"COLD", "you are the worst"}, {"COLD", "i wish i never met you"}, {"COLD", "you are a waste of space"}, {"COLD", "nobody asked for you"},
            {"SAD", "today has been really hard"}, {"SAD", "i dont feel good"}, {"SAD", "everything is going wrong for me"}, {"SAD", "i feel like giving up"}, {"SAD", "i just want to cry"},
            {"SAD", "school has been rough lately"}, {"SAD", "work was awful today"}, {"SAD", "i am not doing well"}, {"SAD", "my heart hurts"},
            {"GRIEF", "someone close to me died"}, {"GRIEF", "i lost someone i love"}, {"GRIEF", "my pet passed away"}, {"GRIEF", "we had to put my dog down"},
            {"HAPPY", "today was a really good day"}, {"HAPPY", "i am in such a good mood"}, {"HAPPY", "something great happened"}, {"HAPPY", "life is good right now"}, {"HAPPY", "i got some great news"},
            {"PROUD", "look at what i made"}, {"PROUD", "i finally beat that boss"}, {"PROUD", "check out my new base"}, {"PROUD", "i finished my build"},
            {"SCARED", "this place gives me the creeps"}, {"SCARED", "i dont want to go down there"}, {"SCARED", "my heart is pounding"},
            {"TIRED", "i can barely keep my eyes open"}, {"TIRED", "i have been playing for hours"},
            {"BORED", "there is nothing fun to do"}, {"BORED", "i dont know what to do now"},
            {"ANGRY", "that made me so mad"}, {"ANGRY", "i am so done with this"}, {"ANGRY", "that creeper blew up my house"},
            {"LONELY", "nobody ever plays with me"}, {"LONELY", "it is quiet without my friends"}, {"LONELY", "i have no one to talk to"},
    };

    /** {@code java WispAffect "sentence"...}: how each one reads. */
    public static void main(String[] args) {
        for (String a : args) System.out.println(a + "  ->  " + read(a));
    }
}
