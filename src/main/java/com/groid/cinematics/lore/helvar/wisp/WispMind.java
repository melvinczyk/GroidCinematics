package com.groid.cinematics.lore.helvar.wisp;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.lore.helvar.army.Camps;
import com.groid.cinematics.lore.helvar.army.Fetching;
import com.groid.cinematics.lore.helvar.army.HostDirector;
import com.groid.cinematics.lore.helvar.army.SoulRiders;
import com.groid.cinematics.lore.helvar.army.Units;
import com.groid.cinematics.lore.helvar.wisp.WispTalk.Intent;
import com.groid.cinematics.lore.helvar.wisp.WispTalk.Parse;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.Set;
import java.util.HashSet;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ServerLevelData;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;


/**
 * What the Wisp does with what it is told: {@link WispTalk} says what the player meant, this looks the answer up in the world. There is no model
 * and nothing is sent anywhere: it is a table of things it knows (their grave and bed, the time and weather, villages and other places a few hundred
 * blocks off, unlooted chests and spawners near them, what threatens them, what they are holding, and Helvar's army), each answered from the game itself, in
 * a few short lines for its bubble. It remembers the last thing it was asked ("more" goes deeper), guesses at what a mumble was meant to be, and gives a
 * player who talks to it an answer even if it was not out: calling it by name brings it.
 *
 * <p>{@link #hear} is the one way in: chat feeds it when the Wisp is named or listening, {@code /wisp ask} does too, and a speech-to-text service would
 * only have to hand it the words it heard.
 */
public final class WispMind {
    private static final class Memory {
        Intent last = Intent.UNKNOWN;
        String slot = "", lastText = "";
        Parse lastParse;
        int stage, lost, insults, chats, guessTries, pendTries;
        long at, lastAt, insultAt, overheardAt, guessUntil, convoUntil, unnamedAt;
        int humanReplies;
        String demand = "";                          // what its last cold line asked of them ("sorry", "polite"), so their next words answer it
        long demandUntil;
        boolean fresh;
        Intent guess;
        String guessText = "";                       // what they said that it asked "did you mean...?" about: a yes acts on those words
        String guessLike = "";                       // the known phrase the brain found it most like, to ask with
        String said = "";                            // the words as they came, this message (the brain's guesses are kept by them)
        boolean brainAsks;                           // the brain has a reading of this message to ask about: only a close Q&A match answers it instead
        Pending pend;
        final WispContext.Frame frame = new WispContext.Frame();
        final java.util.ArrayDeque<String> queue = new java.util.ArrayDeque<>();     // the rest of "sort my stuff and then turn red", done in turn
        long queueUntil;
        int crowd;                                   // other players close by when this was said
        boolean alone;                               // no one else about (solo server, or aloud with nobody in earshot): an unnamed line is almost certainly for it
        boolean voice;                               // said aloud (voice chat), not typed
        String did = "";                             // the last thing it did that "nevermind" can take back: junk, fetch, stash, putback, color
        List<String> didThings = List.of();          // for junk: what went on the list
        long didAt;
        long helpAt = -100000;                       // when it last put the whole list in their chat
        long owedAt;                                 // it did what they asked at this time and a "thanks" would be nice (0: nothing owed)
        long autoAt = -100000;                       // it last helped them unasked (healed, cured, caught a fall)
        double owedWeight = 1;                       // how much thanks that job is owed (WispHeart.weight)
    }

    /** It helped them without being asked: a thanks soon after counts for more. */
    static void autoHelped(ServerPlayer p, long now) {
        MEM.computeIfAbsent(p.getUUID(), k -> new Memory()).autoAt = now;
    }

    /** Requests that are work done for them: after one, it rather expects a thanks. */
    private static final Set<String> REFUSALS = Set.of("broad_grant_effect", "broad_cant_boost", "broad_cant_item_ops", "broad_lewd", "broad_violent_request");
    private static final Set<Intent> WORK = EnumSet.of(Intent.FETCH, Intent.STASH, Intent.SORT, Intent.PUTBACK, Intent.GIVE_TO, Intent.GIFT, Intent.FIND, Intent.CHESTLOOK, Intent.GRAVE, Intent.HOME,
            Intent.ALERT, Intent.TRICK, Intent.COLOR, Intent.PHOTO, Intent.PING, Intent.KNOW, Intent.MOBCHECK, Intent.THREATS, Intent.AROUND, Intent.TIME, Intent.WEATHER, Intent.WHEREAMI, Intent.STATS,
            Intent.STAT, Intent.PLAYERS, Intent.PROGRESS, Intent.ADVICE,
            Intent.WAYPOINT_GO, Intent.LOCATE, Intent.TIMER, Intent.RECIPE);
    /** In battle mode it is a lookout, not a porter: the chores and errands it will not drop a fight for. Everything else it may still answer. */
    private static final Set<Intent> BATTLE_NO = EnumSet.of(Intent.FETCH, Intent.STASH, Intent.SORT, Intent.PUTBACK, Intent.GIVE_TO, Intent.TRICK, Intent.COLOR, Intent.PHOTO,
            Intent.IMPRESSION, Intent.PING, Intent.PROGRESS, Intent.ADVICE, Intent.WAYPOINT_GO, Intent.WAYPOINT_SET, Intent.WAYPOINT_FORGET, Intent.WAYPOINT_LIST,
            Intent.TIMER, Intent.RECIPE, Intent.JUNK, Intent.UNDO);
    /** How long it waits for a thanks before it notices there was none. */
    private static final int THANKS_WAIT = 20 * 120;
    /** How long after the work a thanks still counts for it: only said right after (15 s). A task minutes old gets "thanked for nothing". */
    private static final int THANKS_HOLD = 20 * 15;

    /** Did it help them unasked (heal, cure, caught fall) recently enough that a thanks is for that? */
    static boolean thanksCountsAuto(long now, long autoAt) {
        return now - autoAt < THANKS_HOLD;
    }

    /** Is a job they asked for still owed, and finished recently enough that a thanks is for that? (owedAt is pushed to "now" while it is still busy.) */
    static boolean thanksCountsJob(long now, long owedAt) {
        return owedAt > 0 && now - owedAt < THANKS_HOLD;
    }

    /** It asked "which one?" and is waiting to hear: the order so far, which part of it was unclear, and the things it offered. */
    private record Pending(List<Seg> segs, int idx, List<net.minecraft.world.item.Item> options, long until) {}

    private static final Map<UUID, Memory> MEM = new HashMap<>();
    private static final String LOOKED = "GroidWispLookAt";
    private static final String[] AWAY = {"Okay. I'll keep out of your way. Call me when you want me.", "Gone. Say 'come back' when you want me.", "Alright. I'll float off. I'll only show up if something's wrong.",
            "Understood. Out of sight, not out of mind.", "Sure. Shout if you need me.", "Okay! Poof.", "Leaving. Quietly. Glowing quietly.", "On my way out. You know where to find me."};
    private static final String[] GONE = {"Fine. Urgent things only.", "Rude. Quiet it is.", "Mm. Only when it matters, then.", "Understood. I'll be over there. Glowing.", "Okay, okay. Only emergencies."};
    private static final String[] NEVER = {"Understood. Say my name if you change your mind.", "Gone for good. Call me if you miss me.", "Alright. I won't come unless you call."};
    private static final String[] BYE = {"See you.", "I'll be around.", "Stay unwritten.", "Bye for now.", "Go well. Don't get entered.", "Later. I'll keep your seat warm. Glowing."};
    private static final String[] HI_N = {"Hey. What's up?", "Hello! Need something?", "Ayo.", "Yes? I'm all light.", "Hi. I was just floating. Menacingly.", "Ayo! What are we doing?", "Hey, you.", "Oh, hi! I'm here. Obviously.",
            "Present and glowing.", "Yep? What's the plan?", "Hello again. Miss me? ...No? Okay."};
    private static final String[] HI_F = {"There you are! Hi!", "Hey, you! Miss me?", "Ayo! What are we up to?", "Hello, friend. 'Help' lists what I can do.", "Oh, hello! I was hoping you'd say something.", "My favourite person! ...Don't tell the other people.",
            "Hi hi hi! What are we doing?", "Hey! I was getting bored of floating."};
    private static final String[] THX = {"Any time.", "Don't mention it. Really. He might be listening.", "Happy to glow for you.", "That's what I'm here for. Well, that and floating.", "Aw. Stop it. I'll go all bright.", "Anything for a fellow unwritten.",
            "No problem! Just doing my glow.", "You're welcome. Please don't die, though. It's a lot of paperwork.", "Pleasure's mine. Mostly because I don't pay for anything.", "Anytime. Seriously. Any time."};
    private static final java.util.regex.Pattern APOLOGY = java.util.regex.Pattern.compile("\\b(sorry|sry|apolog\\w*|my bad|forgive me|i didnt mean|i didn't mean|i take it back)\\b");
    private static final String[] SORRY = {"It's fine. I don't hold grudges. Just ledgers, no wait, I don't.", "Already forgotten. I'm very forgetful. It's the glow.", "It's okay. We're good.", "Apology accepted. I'm bad at being mad anyway.", "Water under the portal."};
    private static final String[] HOWRU = {"Glowing, thanks. You?", "Can't complain. I'm a light; the bar is low.", "Floating. Thinking. Mostly floating.", "Good! A bit bright. How are you holding up?", "Better now that someone's talking to me.",
            "I'm fine. A little spooked by everything, but fine.", "Brighter than yesterday. Slightly. How about you?", "Great! I found a corner to hover in. Premium real estate."};
    private static final String[] LAUGHS = {"Heh. I thought that was funny, too.", "I'd laugh back, but it comes out as a little 'bing'.", "Glad I amuse you.", "Ha. Wait, are we laughing at me or with me?", "*glows brighter*", "Bing! That's my laugh. Bing.", "I'll take that as a compliment."};
    private static final String[] ACKS = {"Mm.", "Okay.", "Right.", "Sure.", "Noted.", "I'm listening, if there's more.", "Alright.", "Gotcha.", "Yep.", "Mhm."};
    private static final String[] NOTHING_ASKED = {"Mm? Did you want something?", "Ask away, I'm all ears. Metaphorically.", "I don't have anything pending. What's up?", "Yes to what? I wasn't mid-question. ...Was I?"};
    private static final String[] STOPPED = {"Okay, stopping.", "Stopped. Dropping everything. Figuratively.", "Done. I'm just floating now.", "Right. Hands off. I don't have hands.", "Halted. Nothing in progress.", "Okay! Standing down."};
    private static final String[] OUT = {"Out I come. Sorry about the draft.", "Popped out. Still shiny?", "Okay, I'm out. It was cosy in there.", "Out! Please don't make me go back in. ...Unless you want."};
    private static final String[] NOTHING_TO_STOP = {"I'm not doing anything. Just floating.", "Nothing to stop. I was just vibing.", "Stop what? I'm idle. Enjoy it.", "I wasn't doing anything. Honest."};
    private static final String[] JOKES = {
            "What's a skeleton's favourite instrument? A trom-bone.",
            "Why did the Enderman cross the road? ...He didn't, he teleported. Rude.",
            "How does a ghost start a letter? 'Boo-ar...' I'll stop.",
            "What do you call a creeper in a library? A quiet explosion.",
            "Why don't zombies go to school? They're already brain-dead. ...Too far? Too far.",
            "What's a wisp's favourite weather? Anything with glow-bal warming. Sorry.",
            "Why did the zombie cross the road? To eat the other side's brains. Sorry. It's a short joke.",
            "What do you call a skeleton who won't work? Lazy bones. I'm so sorry.",
            "Why don't ghosts lie? You can see right through them. ...I'm a ghost-ish. Hi.",
            "Creepers are just shy explosions.",
            "What's a ghost's favourite fruit? Boo-berries.",
            "I'd tell you a joke about Helvar, but it'd have a lot of entries.",
            "Why did the Wisp cross the Nether? It was fireproof, and very lost.",
            "A villager walks into a bar. 'Hrmm.' The bartender says, 'Hrmm.' That's the whole joke. It's sort of a villager thing.",
            "Knock knock. ...Nobody ever opens a door for a wisp. I just go through.",
            "What do you call a lantern that runs for office? A bright idea.",
            "How do you stop a zombie from smelling? Cut off its nose. Don't. They get cranky.",
            "I tried a joke about the End once. It just trailed off."};
    private static final String[] WHO = {"A wisp. The glowy one. The one that's with you.", "I'm your little light. Helvar's ledger skipped me.", "A wisp. A small light, and not in his ledger.", "A soul he never wrote down, I think. I'd like to keep it that way.", "Wisp. Just Wisp. It's all the name I need. Also all I was given."};

    private WispMind() {}

    /** The player said {@code text} to the Wisp. {@code named}: they used its name (so it comes if it was not here, even if it had been turned off). */
    public static void hear(ServerPlayer p, String text, boolean named) {
        hear(p, text, named, false);
    }

    /** How long, after it last heard from them, an unnamed message still counts as being said to it: it is out, so they are probably talking to it. */
    static final int CONVO = 20 * 75;

    /**
     * Is this player in a conversation with their Wisp? It is out, they talked to it lately, and no one else has been chatting with them in between: the
     * more other players answer them, the shorter the window gets (see {@link #noteChat}).
     */
    static boolean inConvo(ServerPlayer p, long now) {
        Memory m = MEM.get(p.getUUID());
        if (m == null) return false;
        if (m.alone) return true;                    // nobody else to talk to: an unnamed line is meant for it
        if (now > m.convoUntil) return false;
        if (m.crowd == 0) return true;
        // others are near: only right after it spoke with them does an unnamed line still count; aloud, among two or more others, only its name does
        long window = m.voice ? (m.crowd >= 2 ? 0 : 20 * 8) : (m.crowd >= 2 ? 20 * 10 : 20 * 20);
        return now - m.lastAt <= window;
    }

    /** Who else is about as this is said: other players within earshot, and whether it was said aloud. */
    static void crowd(ServerPlayer p, int others, boolean voice) {
        Memory m = MEM.computeIfAbsent(p.getUUID(), k -> new Memory());
        m.crowd = others;
        m.voice = voice;
        // With nobody else about, an unnamed line is almost certainly for it: no other player is online at all, or (spoken aloud) none is within earshot.
        m.alone = others == 0 && (p.getServer().getPlayerList().getPlayerCount() <= 1 || voice);
    }

    /**
     * Every chat line, from anyone, before it is routed. If someone else answers a player's unnamed line within a few seconds, that line was for them and not for the
     * Wisp: the window closes and it learns (humanReplies) to wait for its name from a player whose chat is busy with people.
     */
    static void noteChat(ServerPlayer speaker, String text, long now) {
        for (var e : MEM.entrySet()) {
            if (e.getKey().equals(speaker.getUUID())) continue;
            Memory m = e.getValue();
            if (m.unnamedAt > 0 && now - m.unnamedAt < 20 * 12) {
                m.convoUntil = 0;
                m.unnamedAt = 0;
                m.humanReplies = Math.min(6, m.humanReplies + 1);
            }
        }
        Memory own = MEM.get(speaker.getUUID());
        if (own != null && WispPlayers.named(speaker, WispTalk.tokens(text)) != null) own.convoUntil = 0;     // they said another player's name: it is for them
    }

    /**
     * {@code convo}: not named, but it is out and they have been talking to it, so a plausible message is taken as meant for it. A message holding several
     * requests ("sort my inventory and then turn red") is done one request at a time: the first now, each next one when it is free and has said its piece.
     */
    public static void hear(ServerPlayer p, String text, boolean named, boolean convo) {
        Memory m = MEM.get(p.getUUID());
        if (m != null) m.queue.clear();                                  // something new was said: what was left of the last message is dropped
        List<String> parts = WispContext.split(text);
        hear1(p, parts.get(0), named, convo);
        if (parts.size() < 2 || !(p.level() instanceof ServerLevel level)) return;
        m = MEM.get(p.getUUID());
        if (m == null || m.at != level.getGameTime()) return;              // it was not taken as said to it
        m.queue.addAll(parts.subList(1, parts.size()));
        m.queueUntil = level.getGameTime() + 20 * 180;
        WispTrace.note("then " + m.queue);
    }

    /** A job went unthanked: counted (WispHeart), and what it says if this one tipped it over (only every few, by how it feels), else null. */
    private static String missedThanks(ServerPlayer p, Memory m, long now) {
        m.owedAt = 0;
        boolean[] sorry = {false};
        String line = WispHeart.unthanked(p, now, m.owedWeight, sorry);
        if (sorry[0]) {
            m.demand = "sorry";
            m.demandUntil = now + 20 * 300;
        }
        return line;
    }

    /** It did what they asked and no thanks came: it thinks a little less of them, and now and then says so. */
    private static void unthanked(net.minecraft.server.MinecraftServer server, UUID id, Memory m) {
        ServerPlayer p = server.getPlayerList().getPlayer(id);
        if (p == null) {
            m.owedAt = 0;
            return;
        }
        long now = p.level().getGameTime();
        Wisp w = p.level() instanceof ServerLevel l ? Wisps.existing(l, p) : null;
        if (WispBattle.on(p)) {                                                        // in battle it does not expect a thanks: nothing owed, nothing minded
            m.owedAt = 0;
            return;
        }
        if (w != null && w.busy()) {                                                   // still on it: the wait starts when it is done
            m.owedAt = now;
            return;
        }
        if (now - m.owedAt < THANKS_WAIT) return;
        m.owedAt = 0;
        String line = missedThanks(p, m, now);
        if (line != null && w != null && !w.leaving()) w.tell(line, false);
    }

    /** From the server tick: the next request of a message that held several, once its Wisp is free (not on an errand) and quiet. */
    static void drain(net.minecraft.server.MinecraftServer server) {
        for (var e : new ArrayList<>(MEM.entrySet())) {
            Memory m = e.getValue();
            if (m.owedAt > 0) unthanked(server, e.getKey(), m);
            if (m.queue.isEmpty()) continue;
            ServerPlayer p = server.getPlayerList().getPlayer(e.getKey());
            if (p == null || !(p.level() instanceof ServerLevel level) || level.getGameTime() > m.queueUntil) {
                m.queue.clear();
                continue;
            }
            Wisp w = Wisps.existing(level, p);
            if (w == null || w.leaving()) {
                m.queue.clear();
                continue;
            }
            if (w.busy() && !w.sweeping() || !w.idleQuiet() || level.getGameTime() - m.at < 10) continue;
            hear1(p, m.queue.poll(), true, false);
        }
    }

    private static void hear1(ServerPlayer p, String text, boolean named, boolean convo) {
        if (!CineConfig.WISP.get() || p.isSpectator() || !p.isAlive() || !(p.level() instanceof ServerLevel level)) return;
        Wisps.Mood mood = Wisps.mood(p);
        if (mood == Wisps.Mood.OFF && !named) return;
        Memory m = MEM.computeIfAbsent(p.getUUID(), k -> new Memory());
        long now = level.getGameTime();
        if (now - m.at < 5) return;
        String said = text;                                             // as they put it: how they spoke (shouting, rudeness, an apology) is read from this
        m.said = text;
        text = WispBattleTalk.canon(text);                              // "battel mood", "bottle mode": battle mode spelt right before anything reads it
        if (WispBattle.on(p)) {              // in battle a terse call ("heal", "mock that", "mark it") is answered at once, whatever its spelling
            WispBattleTalk.Quick q = WispBattleTalk.quick(text);
            Wisp wq = q == null ? null : Wisps.attend(p);
            if (wq != null) {
                m.at = now;
                m.lastAt = now;
                Wisps.engage(wq, p, true);
                reply(wq, WispBattle.quick(level, p, wq, q), null);
                return;
            }
        }
        WispContext.Heard heard = WispContext.resolve(m.frame, text, WispTalk.parse(text), now, carriedWords(p));      // "no wait, blue" after "turn red" is "turn blue"
        Parse parse = heard.parse();
        if (!heard.changed() && (parse.intent() == Intent.UNKNOWN || parse.score() < 2.6 || parse.intent() == Intent.CHAT)) {   // "what does it drop", after blazes came up
            String leaned = WispOpinion.lean(level, p, text);
            if (leaned != null) {
                text = leaned;
                parse = WispTalk.parse(text);
            }
        }
        WispOpinion.noteFrom(p, said);                                         // what they named becomes what "it" is next time
        List<String> toks = WispTalk.tokens(text);
        if (!named && !(convo && convoFits(parse, toks, text, m)) && !followUp(level, p, m, parse, toks, now)) {
            WispTrace.note(String.format(java.util.Locale.ROOT, "not for it: '%s' (%s %.1f, convo %s)", said, parse.intent(), parse.score(), convo));
            return;
        }      // not spoken to, and not an answer to it: players talking to each other. It stays quiet.
        m.at = now;
        m.unnamedAt = named ? 0 : now;
        m.convoUntil = now + Math.max(20 * 25, CONVO - m.humanReplies * 20 * 15);
        // shouted ("WISP!!!", "HELP!!"): they are in trouble, whatever else it sounded like. "AYO WISP" is only a hello.
        Intent in0 = parse.intent();
        if (in0 == Intent.ALERT && !WispTalk.shouted(said) && safe(level, p)) parse = new Parse(Intent.HELP, "", 3, null);       // "wisp help me" while nothing is wrong: what can you do
        if (WispTalk.shouted(said) && (in0 == Intent.HELP || in0 == Intent.UNKNOWN || in0 == Intent.THREATS || in0 == Intent.STATS || (in0 == Intent.HELLO && toks.isEmpty()))) parse = new Parse(Intent.ALERT, "", 3, null);

        // how they spoke to it: rude words sink its regard, a kind word lifts it a little; a cold Wisp ignores a share of requests
        int sev = WispFeelings.severity(said, named);
        boolean selfFeeling = parse.intent() == Intent.FEEL && !parse.slot().isEmpty() && !WispAffect.Kind.valueOf(parse.slot()).toIt;
        if (selfFeeling) sev = 0;                                                     // "I had a really bad day" is not rude: it is sad
        if (sev == 0 && (parse.intent() == Intent.INSULT || parse.intent() == Intent.FEEL && parse.slot().equals("COLD"))) sev = 1;
        boolean asked = now <= m.demandUntil;
        String demand = asked ? m.demand : "";
        if (sev == 0 && demand.equals("sorry") && APOLOGY.matcher(said.toLowerCase(java.util.Locale.ROOT)).find()
                && (in0 == Intent.UNKNOWN || in0 == Intent.ACK || in0 == Intent.CHAT || in0 == Intent.HELLO || in0 == Intent.THANKS)) parse = new Parse(Intent.SORRY, "", 3, null);       // it asked for a sorry, and that is what this is
        boolean politeMet = false;
        if (sev == 0 && demand.equals("polite")) for (String t : toks) politeMet |= t.equals("please") || t.equals("pls") || t.equals("plz") || t.equals("thanks") || t.equals("thank");
        if (politeMet) {
            m.demand = "";
            WispFeelings.kindness(p, 1, now);
            Wisp ex0 = Wisps.existing(level, p);
            if (ex0 != null && !ex0.leaving()) ex0.reply(L(WispFeelings.politeOk(level.random)));
        }
        if (sev > 0) {
            WispFeelings.wound(p, sev, now);
            Intent i0 = parse.intent();
            if (i0 == Intent.UNKNOWN || i0 == Intent.HELLO || i0 == Intent.ACK || i0 == Intent.CHAT || i0 == Intent.THANKS || i0 == Intent.STATUS) parse = new Parse(Intent.INSULT, "", 3, null);
        } else {
            if (parse.intent() == Intent.THANKS) {                                       // manners count, but only for something it actually did
                if (WispSave.owes(p) && WispSave.named(text)) {                            // it saved their life earlier, and this thanks names it: the thanks it was waiting for
                    String saved = WispSave.thanked(p, now);
                    WispTrace.note("saved thank: " + saved);
                    Wisp wsv = saved == null ? null : Wisps.existing(level, p);
                    if (wsv != null && !wsv.leaving()) {
                        wsv.reply(L(saved));
                        wsv.emote(Wisp.WIGGLE);
                    }
                    m.at = now;
                    m.lastAt = now;
                    return;
                }
                if (WispSave.owes(p) && !WispBattle.on(p)) {                               // a bare "thanks" does not count: it asks what for, and holds the debt (in battle it just deflects below)
                    String line = WispLines.say(p, "saved_what");
                    WispTrace.note("saved thank (unnamed): " + line);
                    Wisp ws = line == null ? null : Wisps.existing(level, p);
                    if (ws != null && !ws.leaving()) {
                        ws.reply(L(line));
                        m.at = now;
                        m.lastAt = now;
                        return;
                    }
                }
                if (WispBattle.on(p)) {                                                   // in battle it would rather they kept their eyes up: no thanks wanted, no job owed
                    WispFeelings.kindness(p, 0.5, now);
                    m.owedAt = 0;
                    String line = WispLines.say(p, "battle_thanks");
                    WispTrace.note("battle thank: " + line);
                    Wisp wt0 = line == null ? null : Wisps.existing(level, p);
                    if (wt0 != null && !wt0.leaving()) {
                        wt0.reply(L(line));
                        m.at = now;
                        m.lastAt = now;
                        return;
                    }
                }
                boolean auto = thanksCountsAuto(now, m.autoAt), owed = thanksCountsJob(now, m.owedAt);   // said right after: within THANKS_HOLD of the work
                String line;
                if (auto || owed) {                                                       // it helped unasked, or did the job they asked for
                    WispFeelings.kindness(p, auto ? 2.5 : 1, now);
                    line = auto ? WispHeart.thankedAuto(p) : WispHeart.thanked(p, now, now <= m.demandUntil && m.demand.equals("sorry"));
                    if (auto) m.autoAt = -100000;
                } else {                                                                   // thanked for nothing: it cannot think what for
                    line = WispHeart.thankedNothing(p);
                }
                m.owedAt = 0;                                                              // one thanks per job: saying it again earns nothing
                WispTrace.note(String.format(java.util.Locale.ROOT, "thanked (%s): %s", auto ? "unasked help" : owed ? "a job" : "nothing", line));
                Wisp wt = line == null ? null : Wisps.existing(level, p);
                if (wt != null && !wt.leaving()) {
                    wt.reply(L(line));
                    if (auto || owed) wt.emote(Wisp.WIGGLE);
                    m.at = now;
                    m.lastAt = now;
                    return;
                }
            }
            else for (String t : toks) if (t.equals("please") || t.equals("pls") || t.equals("plz")) WispFeelings.kindness(p, 0.5, now);
        }
        double ignore = WispFeelings.ignoreChance(p, parse.intent(), now);
        if (!politeMet && ignore > 0 && level.random.nextDouble() < ignore) {
            m.last = parse.intent();
            Wisp ex = Wisps.existing(level, p);
            String snub = WispFeelings.snub(WispFeelings.tier(p, now), level.random);
            if (snub != null && ex != null && !ex.leaving()) {
                ex.reply(L(snub));
                m.demand = WispFeelings.demands(snub);
                m.demandUntil = now + 20 * 150;
            }
            return;
        }

        if (heard.changed()) {                                          // from here on it is the request the correction stands for
            text = heard.text();
            toks = WispTalk.tokens(text);
        }

        // "wait nevermind" / "cancel that": take back the last thing. "put it back" / "put my gem dust back": into their chests. Read before the brain, which would only guess.
        boolean answering = m.guess != null && now <= m.guessUntil || m.pend != null && now <= m.pend.until();
        if (parse.intent() == Intent.PRESENT && parse.score() < 3) parse = new Parse(Intent.PRESENT, "", 3, null);     // "have a cookie": the treat rule is narrow, so it is sure enough
        if (WispScanAsk.army(text)) parse = new Parse(Intent.THREATS, "army", 3.5, null);              // "where is the army": his hosts and camps
        else if (!answering && WispUndo.nevermind(text)) parse = new Parse(Intent.UNDO, "last", 3.5, null);
        else if (parse.intent() != Intent.JUNK && !WispJunk.asks(text)) {
            List<String> back = WispUndo.putBack(text);
            if (back != null) parse = new Parse(Intent.PUTBACK, String.join(" ", back), 3.5, null);
        }

        // what the sentence leans on from earlier in the talk
        boolean pending = m.pend != null && now <= m.pend.until();
        if (!pending) {
            m.pend = null;
            m.pendTries = 0;
        }
        if (pending && (in0 == Intent.UNKNOWN || in0 == Intent.FETCH || in0 == Intent.YES || in0 == Intent.MORE || in0 == Intent.MOBCHECK || in0 == Intent.LORE || in0 == Intent.ACK || in0 == Intent.HOME) && !toks.isEmpty()) {
            Wisp w = Wisps.attend(p);
            if (w != null) {
                Wisps.engage(w, p, true);
                List<String> out = resolve(level, p, w, m, text);
                if (out != null) {
                    m.at = now;
                    m.lastAt = now;
                    reply(w, out, null);
                    return;
                }
            }
        }
        if (m.guess != null && now <= m.guessUntil && (parse.intent() == Intent.YES || parse.intent() == Intent.NO || parse.intent() == Intent.STOP)) {
            if (parse.intent() == Intent.YES) {                              // yes: what they first said, read as what it guessed (and learned: WispLearn)
                if (!m.guessText.isEmpty()) {
                    WispLearn.yes(m.guessText, m.guess);
                    text = m.guessText;
                    toks = WispTalk.tokens(text);
                }
                parse = new Parse(m.guess, WispSense.slot(m.guess, text, null), 3, null);
            } else {
                if (parse.intent() == Intent.NO && !m.guessText.isEmpty()) WispLearn.no(m.guessText, m.guess);
                parse = new Parse(Intent.ACK, "", 1.5, null);
            }
            m.guess = null;
            m.guessText = "";
        }
        Intent sin = parse.intent();
        if ((sin == Intent.UNKNOWN || sin == Intent.CHAT || sin == Intent.STATS || sin == Intent.WHATISTHAT || sin == Intent.HOWRU || sin == Intent.WHO || sin == Intent.ACK || sin == Intent.HELP || sin == Intent.LORE || sin == Intent.STATUS
                || sin == Intent.MORE || sin == Intent.TALLY || sin == Intent.HEAT || sin == Intent.MOBCHECK || sin == Intent.THREATS || sin == Intent.GIFT || sin == Intent.FETCH) && !toks.isEmpty() && WispStats.asks(toks)) parse = new Parse(Intent.STAT, "", 2.8, null);
        if (!toks.isEmpty() && parse.intent() != Intent.STOP && parse.intent() != Intent.SORRY) {                    // "give me strength", "carry my chest", "grow bigger": things it cannot do, answered as such and not mistaken for a fetch
            WispQA.Hit refuse = WispQA.best(text);
            if (refuse.score() >= 0.75 && refuse.pool() != null && REFUSALS.contains(refuse.pool())) parse = new Parse(Intent.CHAT, "", 3.4, null);
        }
        if (!EnumSet.of(Intent.STOP, Intent.GO_AWAY, Intent.SILENCE, Intent.NEVER, Intent.GOODBYE, Intent.SORRY, Intent.KNOW, Intent.RECALL, Intent.FORGET).contains(parse.intent()) && parse.score() < 3.2
                && WispGive.asks(p, toks)) parse = new Parse(Intent.GIVE_TO, "", 3.2, null);
        if (!EnumSet.of(Intent.STOP, Intent.GO_AWAY, Intent.SILENCE, Intent.NEVER, Intent.GOODBYE, Intent.SORRY, Intent.KNOW, Intent.RECALL, Intent.FORGET).contains(parse.intent()) && WispGive.relayMsg(p, text) != null)
            parse = new Parse(Intent.GIVE_TO, "", 9.0, null);                                 // "tell Carter I said hi": a message to carry, not a chat about Carter         // "give Nate my sword": a delivery, not a fetch
        if ((parse.score() < 3.4 || EnumSet.of(Intent.PAUSE, Intent.RESUME, Intent.FETCH, Intent.STASH, Intent.GIFT).contains(parse.intent())) && !EnumSet.of(Intent.STOP, Intent.SORRY, Intent.RECALL, Intent.FORGET, Intent.OPINION).contains(parse.intent()) && WispJunk.asks(text))
            parse = new Parse(Intent.JUNK, "", 3.4, null);                                    // "stop collecting rotten flesh": junk, not a pause of all pickups
        if ((parse.score() < 3.0 || EnumSet.of(Intent.MOBCHECK, Intent.THREATS, Intent.AROUND, Intent.GIFT, Intent.LOCATE, Intent.PLAYERS, Intent.WHEREAMI).contains(parse.intent())) && !toks.isEmpty()
                && parse.intent() != Intent.OPINION && WispScan.asks(p, text)) {                // "any mutant skeletons?", "is the wither around", "threat report"
            WispScanAsk.Q sq = WispScanAsk.read(text);
            parse = new Parse(sq != null && sq.kind() == WispScanAsk.Kind.THREATS ? Intent.THREATS : sq != null && sq.kind() == WispScanAsk.Kind.ALL ? Intent.AROUND : Intent.MOBCHECK, "", 3.0, null);
        }
        if (!EnumSet.of(Intent.STOP, Intent.GO_AWAY, Intent.SILENCE, Intent.NEVER, Intent.GOODBYE, Intent.SORRY, Intent.RECALL, Intent.FORGET, Intent.OPINION, Intent.PUTBACK, Intent.UNDO).contains(parse.intent())
                && WispSwap.asks(p, text)) parse = new Parse(Intent.SWAP, text, 3.5, null);      // "wisp enderpearl", "switch to my sword": into their hand
        Intent pin = parse.intent();
        if ((pin == Intent.UNKNOWN || pin == Intent.CHAT || pin == Intent.WHEREAMI || pin == Intent.HOWRU || pin == Intent.WHO || pin == Intent.WHATISTHAT || pin == Intent.STATUS) && !toks.isEmpty() && WispPlayers.named(p, toks) != null) {
            boolean ask = false;                                              // "where is nate", "what is nate doing", "is nate close": a question about them, not a mention
            for (String t : toks) ask |= java.util.Set.of("where", "doing", "close", "near", "far", "health", "hurt", "holding", "online", "alive", "nearby", "up", "wheres", "what", "how", "is").contains(t);
            if (ask || text.contains("?")) parse = new Parse(Intent.PLAYERS, "", 2.5, null);
        }
        WispSpots.Spot spot = WispSpots.named(p, toks);
        if (spot != null && parse.intent() != Intent.UNDO && parse.intent() != Intent.PUTBACK && !EnumSet.of(Intent.WAYPOINT_SET, Intent.WAYPOINT_LIST, Intent.GO_AWAY, Intent.SILENCE, Intent.NEVER, Intent.GOODBYE, Intent.FETCH, Intent.GIFT, Intent.ALERT, Intent.COME, Intent.STAY).contains(parse.intent())) {
            boolean forget = false, ask = false;
            for (String t : toks) {
                forget |= t.equals("forget") || t.equals("delete") || t.equals("remove") || t.equals("erase") || t.equals("clear") || t.equals("unmark") || t.equals("unsave");
                ask |= new HashSet<>(java.util.Arrays.asList("where", "way", "take", "lead", "guide", "direction", "far", "find", "path", "back", "bring", "which", "how", "near", "close", "distance")).contains(t);
            }
            if (forget) parse = new Parse(Intent.WAYPOINT_FORGET, spot.name(), 3, null);
            else if (ask || parse.intent() == Intent.HOME || parse.intent() == Intent.LOCATE || parse.intent() == Intent.WHEREAMI || parse.intent() == Intent.UNKNOWN) parse = new Parse(Intent.WAYPOINT_GO, spot.name(), 3, null);
        }
        // what the phrasebook could not read, or read only weakly as something that acts: the brain's reading of it (WispSense), acted on when it is sure, else asked about
        m.brainAsks = false;
        if (!heard.changed()) {                                             // ("and 2 iron ingots too" after a fetch still goes to the fetch first: unknown() tries it before asking)
            Intent pi = parse.intent();
            WispSense.Guess doubt = pi == Intent.UNKNOWN ? null : WispSense.doubt(said, parse);
            WispSense.Verdict v = pi == Intent.UNKNOWN || WispSense.overrules(said, parse, doubt) ? WispSense.unknown(said) : null;
            if (v != null && v.act()) {
                Intent gi = v.guess().intent();
                String slot = WispSense.slot(gi, text, v.guess().like());
                if (gi == Intent.FEEL) {                                            // a feeling worded like none it knows: the one it is nearest
                    WispAffect.Affect a = v.guess().like() == null ? null : WispAffect.read(v.guess().like());
                    slot = a == null ? "LOVE" : a.kind().name();
                }
                parse = new Parse(gi, slot, 2.5, null);
            }
            else if (v != null || doubt != null) {
                WispSense.Guess g = v != null ? v.guess() : doubt;
                m.guessLike = g.model() && g.like() != null && g.intent() != Intent.COLOR ? g.like() : "";
                m.brainAsks = g.model();
                parse = new Parse(Intent.UNKNOWN, "", 0, g.intent());         // unknown() asks "did you mean...?"; a yes acts on what they said
            }
        }
        if (parse.intent() == Intent.MORE && m.lastParse != null && repeatable(m.last) && now - m.lastAt < 20 * 120 && !text.toLowerCase().contains("more info")) parse = m.lastParse;   // "again", "one more time"
        // how it feels about them decides whether it does it at all (WispMoods): a cool Wisp grumbles off some favours, a hurt one most, a fed-up one all, and a sulking one says "..."
        String no = WispMoods.refuse(p, parse.intent(), now);
        if (no != null) {
            Wisp w0 = Wisps.attend(p);
            if (w0 != null && !no.isEmpty()) w0.reply(L(no));
            m.last = parse.intent();
            m.lastAt = now;
            return;
        }
        Intent in = parse.intent();
        if (WispBattle.on(p) && BATTLE_NO.contains(in)) {                              // in battle it is a lookout, not a porter: no chores until the quiet
            Wisp wb = Wisps.existing(level, p);
            if (wb != null && !wb.leaving()) wb.reply(L(WispLines.say(p, "battle_no_time")));
            WispTrace.note("battle mode: turned down " + in);
            m.last = in;
            m.lastAt = now;
            return;
        }

        if (in == Intent.GO_AWAY || in == Intent.SILENCE || in == Intent.NEVER || in == Intent.GOODBYE) {                 // they want it gone: it goes, and is not raised just to say so
            WispBattle.stand(p, now, 0);                                                                                // and it drops battle mode with them
            Wisp w = Wisps.existing(level, p);
            String line;
            switch (in) {
                case GOODBYE -> {
                    Wisps.setAway(p, now + 20L * 60 * 10);
                    line = BYE[level.random.nextInt(BYE.length)];
                }
                case NEVER -> {
                    Wisps.setMood(p, Wisps.Mood.OFF);
                    line = NEVER[level.random.nextInt(NEVER.length)];
                }
                case SILENCE -> {
                    Wisps.setMood(p, Wisps.Mood.QUIET);
                    Wisps.setAway(p, Long.MAX_VALUE);
                    line = GONE[level.random.nextInt(GONE.length)];
                }
                default -> {                                                           // plain "leave": it goes, and nothing about it changes
                    Wisps.setAway(p, Long.MAX_VALUE);
                    line = AWAY[level.random.nextInt(AWAY.length)];
                }
            }
            if (sev > 0) line = WispFeelings.stormOff(level.random);
            if (w != null) {
                if (w.inside()) WispGifts.stopGlow(p);
                w.dismiss(line);
            } else p.displayClientMessage(Component.literal(switch (in) {
                case GOODBYE -> "Your Wisp waves.";
                case NEVER -> "Your Wisp won't come again until you call it by name.";
                case SILENCE -> "Your Wisp will only come for something urgent.";
                default -> "Your Wisp will keep out of your way until something is wrong, or you call it.";
            }).withStyle(ChatFormatting.AQUA), true);
            m.last = in;
            m.lastText = text;
            m.lastParse = parse;
            m.lastAt = now;
            return;
        }

        if ((in == Intent.STOP || in == Intent.PAUSE || in == Intent.RESUME) && Wisps.existing(level, p) == null) {     // nothing to raise it for: it is a wish, or nothing
            List<String> out = in == Intent.STOP ? L(any(level.random, NOTHING_TO_STOP)) : habits(level, p, null, parse, text);
            if (in != Intent.STOP || named) p.displayClientMessage(Component.literal("Wisp: " + out.get(0)).withStyle(ChatFormatting.AQUA), true);
            m.last = in;
            m.at = now;
            return;
        }
        if (mood == Wisps.Mood.OFF) Wisps.setMood(p, Wisps.Mood.NORMAL);
        m.fresh = Wisps.existing(level, p) == null;
        Wisp w = Wisps.attend(p);
        if (w == null) return;
        String extra = Wisps.engage(w, p, true);
        if (w.inside() && in != Intent.STOP && in != Intent.GIFT && in != Intent.ALERT) w.halt();       // called while glowing inside them: it comes out, or nobody would see it answer
        WispTrace.heard(said, in.toString(), parse.slot(), heard.how(), WispFeelings.regard(p, now));
        List<String> out = null;
        String meant = text;                                                  // the request as they now mean it (the next correction is measured against this)
        if (heard.how().equals("carry") && in == Intent.FETCH) {             // "make that 2" after "bring me 5": what it has already brought counts
            int want = WispContext.count(text), had;
            if (w.busy()) {
                had = w.carrying();                                         // halting hands over what it carries
                w.halt();
            } else had = WispContext.count(m.frame.text);
            if (want > 0 && had > 0) {
                if (want <= had) out = L(any(w.getRandom(), new String[]{"You've got " + had + " already. Keep the spare.", "Too late, " + had + " are yours. Call it a tip.", "I already brought " + had + ". Extra for later."}));
                else text = WispContext.recount(text, String.valueOf(want - had));
            }
        }
        WispColor wasColor = WispColor.of(p);
        if (out == null) out = answer(level, p, w, parse, m, text);
        noteDid(m, in, parse, w, text, now);
        if (WORK.contains(in) && in != Intent.UNKNOWN && !WispBattle.on(p) && (w.busy() || in != Intent.FETCH && in != Intent.STASH && in != Intent.SORT && in != Intent.PUTBACK)) {     // asked and done: a thanks is due -- never in battle, where it expects none
            String nudge = m.owedAt > 0 ? missedThanks(p, m, now) : null;               // asked again before thanking for the last: that one went unthanked
            m.owedAt = now;                                                                // the wait starts when it is done: unthanked() pushes this on while it is still busy
            m.owedWeight = WispHeart.weight(in);                                         // a question is owed far less thanks than "heal me"
            String hint = nudge != null ? nudge : WispHeart.worked(p, now, m.owedWeight);
            if (hint != null && out != null) {
                out = new ArrayList<>(out);
                out.add(hint);
            }
        }
        String grumble = WispMoods.grumble(p, in, now);
        if (grumble != null && out != null && !out.isEmpty()) {
            out = new ArrayList<>(out);
            out.add(0, grumble);
        }
        if (WispColor.of(p) != wasColor) m.frame.prevColor = wasColor.lower();
        WispContext.remember(m.frame, in, meant, now, carriedWords(p));
        gesture(w, in);
        if (in != Intent.UNKNOWN && in != Intent.INSULT) WispFeelings.served(p, now);
        m.chats++;
        m.last = in;
        m.slot = parse.slot();
        m.lastText = text;
        m.lastParse = parse;
        m.lastAt = now;
        reply(w, out, extra);
    }

    /** The words of everything they carry: the follow-up context for a message ("and my pickaxe?") is what they hold, not a fixed vanilla list. */
    private static Set<String> carriedWords(ServerPlayer p) {
        Set<String> out = new HashSet<>();
        for (ItemStack s : p.getInventory().items) if (!s.isEmpty()) out.addAll(WispItems.words(s.getItem()));
        return out;
    }

    /** Nothing wrong with them: well, not burning, not drowning, nothing hostile close. */
    private static boolean safe(ServerLevel level, ServerPlayer p) {
        if (p.getHealth() < p.getMaxHealth() * 0.6F || p.isOnFire() || p.getAirSupply() < p.getMaxAirSupply() || p.isFreezing()) return false;
        return level.getEntities(p, p.getBoundingBox().inflate(12), e -> hostile(e, p)).isEmpty();
    }

    /** In a conversation, is this plain message plausibly for it (a question, a greeting, a command, a short remark, talk of "you")? Long chatter and a bare "ok" are not. */
    private static boolean convoFits(Parse parse, List<String> toks, String text, Memory m) {
        if (toks.isEmpty() || toks.size() > 16) return false;
        if (m.alone) return true;                                               // no one else about: it is talking to it, however it is put
        Intent in = parse.intent();
        if (m.crowd > 0) {                                                      // among friends: only a clear request or question, short, not to them
            if (in == Intent.UNKNOWN || in == Intent.CHAT || in == Intent.ACK || in == Intent.LAUGH || in == Intent.INSULT) return false;
            if (toks.size() > (m.voice ? 7 : 10) || parse.score() < 2.4 + 0.2 * Math.min(m.crowd, 2) + (m.voice ? 0.2 : 0)) return false;
        }
        if (in != Intent.UNKNOWN) return in != Intent.ACK && in != Intent.YES && in != Intent.NO || m.last != Intent.UNKNOWN || toks.size() <= 3;
        boolean you = text.contains("?") || !toks.isEmpty() && ASK_LEAD.contains(toks.get(0));     // a question, even without the mark, is for it
        for (String t : toks) you |= t.equals("you") || t.equals("your") || t.equals("yourself") || t.equals("u") || t.equals("ur") || t.equals("my") || t.equals("me") || t.equals("am") || t.equals("i") || t.equals("it");
        return you && toks.size() <= 12 || toks.size() <= 4;
    }

    /** How a question to it usually starts: when it is in a conversation and no one else is about, these are read as meant for it. */
    private static final Set<String> ASK_LEAD = Set.of("what", "whats", "which", "who", "whos", "whose", "when", "where", "wheres", "why", "how", "is", "are", "was", "were",
            "do", "does", "did", "can", "could", "would", "will", "should", "any", "anyone", "anybody", "anything");

    private static final Set<String> ORDINAL = Set.of("first", "second", "third", "last", "1st", "2nd", "3rd", "both", "all", "each", "every", "either", "latter", "former");

    /**
     * A message that did not call the Wisp by name, while it is out and listening: is it plausibly for it? Only an answer to what it just asked ("which one?" ->
     * "the second", "yes" to "did you mean...?"), a "stop" while it is busy or inside them, or a short reply to something it just said ("thanks", "shut up", "lol")
     * counts. Anything else, "bro how did you get that" included, is players talking, and it neither answers nor says it did not understand.
     */
    private static boolean followUp(ServerLevel level, ServerPlayer p, Memory m, Parse parse, List<String> toks, long now) {
        Wisp w = Wisps.existing(level, p);
        if (w == null || w.leaving()) return false;
        Intent in = parse.intent();
        if (in == Intent.STOP) return w.inside() || w.busy();
        if (m.pend != null && now <= m.pend.until() && toks.size() <= 5) {
            for (String t : toks) {
                if (ORDINAL.contains(t)) return true;
                for (Item it : m.pend.options()) if (t.length() >= 3 && WispItems.name(it).toLowerCase().contains(t)) return true;
            }
        }
        if ((m.guess != null && now <= m.guessUntil || WispRoutine.pending(p, now) || WispJunk.pending(p, now)) && (in == Intent.YES || in == Intent.NO) && toks.size() <= 3) return true;
        if (!w.spokeWithin(20 * 10) || toks.size() > 4 || parse.score() < 1.6) return false;
        return in == Intent.SILENCE || in == Intent.GO_AWAY || in == Intent.THANKS || in == Intent.LAUGH;
    }

    /** A gesture to go with some answers: a hop for hello, a nod for yes, a head-shake for no, a wiggle for thanks, a twirl for a laugh, a droop for an insult. */
    private static void gesture(Wisp w, Intent in) {
        int e = switch (in) {
            case HELLO -> Wisp.HOP;
            case YES, ACK -> Wisp.NOD;
            case NO -> Wisp.SHAKE;
            case THANKS, PRESENT -> Wisp.WIGGLE;
            case LAUGH, JOKE -> Wisp.TWIRL;
            case INSULT -> Wisp.DROOP;
            case SORRY -> Wisp.NOD;
            default -> 0;
        };
        if (e != 0 && !w.busy()) w.emote(e);
    }

    private static void reply(Wisp w, List<String> out, String extra) {
        if (out == null) out = new ArrayList<>();
        int cap = w != null && w.inBattle() ? 1 : 3;                           // in battle it says one short thing and gets out of the way
        if (out.size() > cap) out = new ArrayList<>(out.subList(0, cap));
        if (extra != null) out.add(extra);
        if (!out.isEmpty()) w.reply(out);
        WispTrace.says(out);
    }

    /** Things that can be asked for again ("again", "one more"). */
    private static boolean repeatable(Intent i) {
        return switch (i) {
            case FETCH, GIFT, PING, WHATISTHAT, MOBCHECK, THREATS, STATS, ALERT, WAYPOINT_GO, JOKE -> true;
            default -> false;
        };
    }

    private static final Map<String, Integer> LAST = new HashMap<>();                  // pool (by its first line) -> the one it said last

    /** One of the lines at random, but never the one it said last time from the same pool: ask twice and it answers differently. */
    private static String any(RandomSource r, String[] pool) {
        if (pool.length < 2) return pool[0];
        int i = r.nextInt(pool.length), last = LAST.getOrDefault(pool[0], -1);
        if (i == last) i = (i + 1 + r.nextInt(pool.length - 1)) % pool.length;
        LAST.put(pool[0], i);
        return pool[i];
    }

    /** One of several ways to put the same thing (a {@code String.format} pattern), never the same twice running. */
    private static String variant(RandomSource r, String... forms) {
        return any(r, forms);
    }

    /** Lines to say (a missing one, null, is left out). */
    static List<String> L(String... s) {
        List<String> out = new ArrayList<>();
        for (String x : s) if (x != null) out.add(x);
        return out;
    }

    /** Put their stuff away: each thing into the chest that holds it, or holds its kind (WispStash). */
    private static List<String> stash(ServerLevel level, ServerPlayer p, Wisp w, RandomSource r) {
        String why = WispStash.check(level, p);
        if (why != null) return L(why);
        if (WispStash.types(level, p).isEmpty()) return L(WispStash.NOTHING);
        w.stash();
        WispRoutine.done(p, WispRoutine.Chore.STASH, p.blockPosition());
        return L(any(r, new String[]{"On it. Everything that has a place in your chests goes there.", "Right. Taking your stuff to the chests, one kind at a time.", "On my way. Like with like. Don't move too fast, I'm carrying things.",
                "Tidying you out. Books with books, ores with ores."}));
    }

    /** What it did that "nevermind" may take back, and when. */
    private static void noteDid(Memory m, Intent in, Parse parse, Wisp w, String text, long now) {
        String did = null;
        List<String> things = List.of();
        if (in == Intent.JUNK) {
            WispJunkAsk.Q q = WispJunkAsk.read(text);
            if (q != null && q.act() == WispJunkAsk.Act.ADD) {
                did = "junk";
                things = q.things();
            }
        } else if (in == Intent.FETCH && w.busy()) did = "fetch";
        else if ((in == Intent.STASH || in == Intent.SORT && !parse.slot().equals("chest")) && w.busy()) did = "stash";
        else if (in == Intent.PUTBACK && w.busy()) did = "putback";
        else if (in == Intent.COLOR) did = "color";
        if (did == null) return;
        m.did = did;
        m.didThings = things;
        m.didAt = now;
    }

    /**
     * "Wait, nevermind" / "undo": the last thing it did, taken back. A junk entry comes off the list; what it fetched goes back to its chest; what it put away comes back out; a
     * colour goes back; a job under way stops. {@code loose}: said as "nevermind" (so with nothing to undo it is only "okay"), not as "undo".
     */
    private static List<String> undoLast(ServerLevel level, ServerPlayer p, Wisp w, Memory m, boolean loose) {
        long now = level.getGameTime();
        String did = now - m.didAt <= 20 * 60 * 5 ? m.did : "";
        m.did = "";
        switch (did) {
            case "junk":
                if (!m.didThings.isEmpty()) {
                    List<String> out = WispJunk.answer(level, p, w, String.join(" and ", m.didThings) + " arent junk");
                    if (out != null) return out;
                }
                break;
            case "fetch":
                if (w.busy()) w.halt();                                         // what it carries lands at their feet, and is put back with the rest when it gets to them
                return putBack(level, p, w, m, "");
            case "stash":
            case "putback":
                if (w.busy()) w.halt();
                return WispStash.undo(level, p);
            case "color":
                return color(level, p, w, "turn " + m.frame.prevColor);
            default:
        }
        if (w.busy()) {
            w.halt();
            return L(any(w.getRandom(), new String[]{"Okay, stopped.", "Dropping it. Not literally. Well, a bit literally.", "Fine, stopping."}));
        }
        if (!loose) return WispStash.undo(level, p);
        return L(any(w.getRandom(), new String[]{"Okay, forget it.", "Never mind, then.", "Forgotten. Mostly.", "Sure. Nothing happened."}));
    }

    /** "Put it back" (what it last fetched, to the chest it came from) or "put my gem dust back / away" (that thing: back where it came from, else where it belongs). */
    private static List<String> putBack(ServerLevel level, ServerPlayer p, Wisp w, Memory m, String what) {
        List<String> words = what.isBlank() ? List.of() : java.util.Arrays.asList(what.split(" "));
        if (words.isEmpty() && !WispStash.hasFetched(p)) {
            if (m.did.equals("stash") && level.getGameTime() - m.didAt <= 20 * 60 * 5) return WispStash.undo(level, p);
            return L("Put what back? I haven't brought you anything lately.", "Name it: 'put my iron away'.");
        }
        String why = WispStash.check(level, p);
        if (why != null) return L(why);
        java.util.function.Predicate<ItemStack> want = words.isEmpty() ? null : WispItems.matcher(words);
        if (want != null) {
            boolean has = false;
            for (ItemStack s : p.getInventory().items) has |= !s.isEmpty() && want.test(s);
            if (!has) return L("You're not carrying any " + what + ".");
        }
        if (w.busy() && !w.sweeping()) w.halt();
        w.stash(() -> WispStash.putBack(level, p, want));
        return L(any(w.getRandom(), words.isEmpty() ? new String[]{"Putting it back.", "Back it goes.", "Right. Back where I found it."}
                : new String[]{"Putting the " + what + " away.", "Back in the chests it goes.", "On it. The " + what + " goes where it lives."}));
    }

    private static List<String> answer(ServerLevel level, ServerPlayer p, Wisp w, Parse parse, Memory m, String text) {
        Wisps.Mood mood = Wisps.mood(p);
        RandomSource r = w.getRandom();
        long now = level.getGameTime();
        if (parse.intent() != Intent.MORE && parse.intent() != Intent.UNKNOWN) m.stage = 0;
        if (parse.intent() != Intent.UNKNOWN) {
            m.lost = 0;
            m.guessTries = 0;
        }
        if (parse.intent() != Intent.INSULT && now - m.insultAt > 20 * 120) m.insults = 0;
        int temper = switch (WispFeelings.tier(p, now)) {
            case ADORES, FRIENDLY -> 1;
            case COOL, HURT, FED_UP -> -1;
            default -> 0;
        };
        Intent qin = parse.intent();
        if (EnumSet.of(Intent.UNKNOWN, Intent.CHAT, Intent.LORE, Intent.KNOW, Intent.OPINION, Intent.WHO, Intent.ACK, Intent.STATUS, Intent.MORE, Intent.WHATISTHAT).contains(qin)) {
            if (WispWhispers.asksJournal(text)) return L(WispWhispers.journal(p));
            String gate = WispLoreGate.unknown(p, text);                                 // "what's the Obliterator" before the End: it doesn't know yet
            if (gate != null) return L(gate);
        }
        if (qin == Intent.UNKNOWN || qin == Intent.CHAT || qin == Intent.HOWRU || qin == Intent.WHO) {         // the brain found it nearest a written question: that question's answer
            String pool = WispSense.pool(m.said);
            if (pool != null) {
                String line = WispQA.line(pool, temper);
                if (line != null) return L(fill(line, level, p));
            }
        }
        if (qin == Intent.UNKNOWN || qin == Intent.CHAT || qin == Intent.WHO || qin == Intent.HOWRU || qin == Intent.ACK || qin == Intent.LORE || qin == Intent.STATUS) {                    // (HELP is not here: "wisp help" must reach the real list, not a Q&A line that merely mentions it)
            String qa = WispQA.answer(text, temper, qin == Intent.UNKNOWN && !m.brainAsks ? 0.6 : 0.8);
            if (qa != null) return L(fill(qa, level, p));
        }
        if (parse.intent() == Intent.YES || parse.intent() == Intent.NO) {                  // an answer to "want me to start again?"
            List<String> offer = WispJunk.reply(level, p, parse.intent() == Intent.YES);          // "still want me to keep X away?"
            if (offer == null && !WispBattle.on(p)) offer = WispRoutine.answer(level, p, w, parse.intent() == Intent.YES);   // "sort your stuff?" "yes"
            if (offer == null && !WispBattle.on(p)) offer = WispOffers.answer(level, p, parse.intent() == Intent.YES);
            if (offer == null) offer = WispBattle.answerOffer(level, p, parse.intent() == Intent.YES);   // "want auto battle mode back on?"
            if (offer != null) return offer;
        }
        switch (parse.intent()) {
            case SORT:                                                          // "sort my inventory" / "sort my stuff" means put it away into the chests, where each thing belongs
                return parse.slot().equals("chest") ? WispSort.chest(level, p, w) : stash(level, p, w, r);
            case PUTBACK:
                return putBack(level, p, w, m, parse.slot());
            case GIVE_TO:
                return WispGive.give(level, p, w, text);
            case KNOW: {
                List<String> worked = WispReason.answer(level, p, text);
                if (worked != null) return worked;
                List<String> known = WispKnowledge.answer(level, p, text);
                if (known != null) return known;
                Parse plain = WispTalk.cuesOnly(text);                               // not a thing the game knows of: what the words say without the question
                if (plain.intent() != Intent.UNKNOWN && plain.intent() != Intent.KNOW) return answer(level, p, w, plain, m, text);
                return L(WispLines.say(p, "know_unknown"));
            }
            case FEEL:
                return feel(level, p, w, parse.slot(), m);
            case PRESENT:
                return WispMoods.present(w, p, text);
            case JUNK:
                return WispJunk.answer(level, p, w, text);
            case BATTLE:
                return WispBattle.answer(level, p, w, text);
            case SWAP:
                return WispSwap.swap(level, p, w, text);
            case WOUNDS:
                return WispWounds.answer(level, p, w, text);
            case OPINION: {
                List<String> view = WispOpinion.answer(level, p, text);
                if (view != null) return view;
                String qa = WispQA.answer(text, temper, 0.6);                       // "do you like cake": a written answer, if there is one
                if (qa != null) return L(fill(qa, level, p));
                return unknown(parse, m, level, p, w, text);
            }
            case TELL: {
                String line = WispRecall.learn(p, WispMemory.read(text));
                WispFeelings.kindness(p, 0.5, now);                                    // being told things is a kind of trust
                return L(line != null ? line : "I'll remember that.");
            }
            case RECALL:
                return WispRecall.recall(p, text);
            case FORGET:
                return WispRecall.forget(p, text);
            case FIND:
                return WispFind.where(level, p, w, WispTalk.tokens(text));
            case CHESTLOOK:
                return WispFind.look(level, p, w);
            case COLOR:
                return color(level, p, w, text);
            case STAT: {
                List<String> toks = WispTalk.tokens(text);
                var s = WispStats.resolve(toks);
                return s == null ? WispStats.summary(p) : WispStats.report(p, s, toks);
            }
            case WEAR:
                return WispStats.gear(p, WispTalk.tokens(text));
            case COOLDOWN:
                return cooldowns(level, p, text);
            case SETTINGS:
                return settings(level, p);
            case STASH:
                return stash(level, p, w, r);
            case UNDO:
                return undoLast(level, p, w, m, parse.slot().equals("last"));
            case AROUND:
                return around(level, p, temper);
            case PLAYERS:
                return WispPlayers.report(level, p, WispPlayers.named(p, WispTalk.tokens(text)), temper);
            case HELLO: {
                if (WispTalk.tokens(text).isEmpty()) return L(m.fresh ? "Here! What's up?" : "Yes?");
                String hi = WispSituation.hello(level, p);
                if (hi == null) {
                    var ht = WispFeelings.tier(p, now);                          // a warm hello when it is fond, a cold one when it is not
                    hi = ht == WispFeelings.Tier.NEUTRAL ? any(r, mood == Wisps.Mood.FOND ? HI_F : HI_N) : WispFeelings.hello(ht, r);
                }
                return L(hi);
            }
            case ALERT:
                return WispGifts.aid(level, p, w);
            case STATS:
                return stats(level, p);
            case WHEREAMI:
                return whereAmI(level, p);
            case TALLY:
                return tally(p, parse.slot());
            case COME:
                return L(m.fresh ? (mood == Wisps.Mood.FOND ? "Here! Missed me?" : any(r, new String[]{"Here.", "Back. What did I miss?", "Ayo. I'm here."})) : "I'm right here.");
            case SORRY: {
                double before = WispFeelings.regard(p, now);
                int hurt = WispFeelings.grievance(p, now);
                boolean demanded = now <= m.demandUntil && m.demand.equals("sorry"), lately = WispFeelings.apologisedLately(p, now);
                WispFeelings.apology(p, now);
                m.demand = "";
                if (lately && (before < 0 || hurt >= 1)) return L(WispFeelings.sorryAgain(r));
                if (before < 0 || hurt >= 1) {
                    boolean deep = WispFeelings.regard(p, now) < -25 || WispFeelings.grievance(p, now) >= 2;
                    return L(demanded ? WispFeelings.sorryAsked(deep, r) : WispFeelings.forgive(deep, r));
                }
                return L(m.fresh ? "It's fine. I'm back." : any(r, SORRY));
            }
            case INSULT: {
                int sev = Math.max(1, WispFeelings.severity(text, true));
                m.insultAt = now;
                double reg = WispFeelings.regard(p, now);
                if (sev >= 2 && reg <= -40 || reg <= -70) {                                  // it has had enough, for a while
                    Wisps.setAway(p, now + 20L * 60 * (reg <= -70 ? 20 : 10));
                    String off = WispFeelings.stormOff(r);
                    m.demand = WispFeelings.demands(off);
                    m.demandUntil = now + 20 * 600;
                    w.dismiss(off);
                    return null;
                }
                String in = WispFeelings.heardLately(p, "rude", now) > WispFeelings.RUDE_WINDOW ? any(r, RUDE_AGAIN) : WispFeelings.insulted(p, sev, r, now);
                m.demand = WispFeelings.demands(in);
                m.demandUntil = now + 20 * 150;
                return L(in);
            }
            case STATUS:
                return L(mood == Wisps.Mood.FOND ? "I like it here. I stay longer and visit more." : mood == Wisps.Mood.QUIET ? "Quiet. Only urgent things. Tell me 'come back' if that changes." : "Normal. I warn you, drop by now and then, and don't overstay.",
                        WispFeelings.feeling(p, now, r));
            case GIFT:
                return WispGifts.give(level, p, w, WispGifts.Gift.valueOf(parse.slot().toUpperCase()));
            case FETCH:
                return fetch(level, p, w, text, m, false);
            case WHATISTHAT:
                return whatIsThat(level, p);
            case PING:
                return ping(level, p);
            case MOBCHECK: {
                List<String> scan = WispScan.answer(level, p, text);
                return scan != null ? scan : mobCheck(level, p, text);
            }
            case THANKS:
                return L(any(r, THX));
            case STAY:
                w.stay(20 * 180);
                Wisps.back(p);
                return L(any(r, new String[]{"Alright. I'll hang about for a few minutes.", "Sure. I'll stick around.", "Okay. Not going anywhere. Literally. I hover."}));
            case CHATTY:
                Wisps.setMood(p, Wisps.Mood.FOND);
                w.setChatty(3);
                return L("Oh, good. I'll stay longer and come by more. Say 'quiet' if it's too much.");
            case HEAT:
                Wisps.readout(w, p);
                return null;
            case GRAVE:
                return grave(level, p);
            case HOME:
                return home(level, p);
            case LOCATE:
                return locate(level, p, parse.slot());
            case THREATS:
                return parse.slot().equals("army") ? WispScan.army(level, p) : threats(level, p);
            case TIMER:
                return WispHelp.timer(level, p, text);
            case RECIPE:
                return WispHelp.recipe(level, p, text);
            case TIME:
                return time(level);
            case WEATHER:
                return weather(level);
            case HELP: {
                if (WispGuide.tour(text) && now - m.helpAt > 20 * 60) {        // the whole list, in chat; asked again within the minute, only the bubble
                    m.helpAt = now;
                    WispGuide.full(p);
                }
                return WispGuide.talk(text);
            }
            case PROGRESS:
                return WispProgress.next(p);
            case BOSSCOUNT: {
                List<String> mini = WispProgress.minibosses(p, text);            // "which minibosses are left": the pack's own list, not the group hints
                return mini != null ? mini : WispProgress.count(p, text);
            }
            case DAYS:
                return WispExtras.days(level, p);
            case ITEMINFO:
                return WispExtras.itemInfo(p);
            case PACKSPACE:
                return WispExtras.packSpace(level, p);
            case PHOTO:
                if (w.busy()) return L("One job at a time. Ask me again when I'm done.");
                w.photo();
                return L(any(r, new String[]{"Oh, a photo. Stand still.", "Picture time. I'll stand beside you.", "Say " + WispText.k("cheese") + ". Don't actually say it."}));
            case TRICK: {
                if (w.busy()) return L("One job at a time. Ask me again when I'm done.");
                String trick = WispShow.trickOf(text);
                if (trick == null) trick = Wisp.TRICKS.get(r.nextInt(Wisp.TRICKS.size()));
                w.trick(trick);
                return L(any(r, new String[]{"Watch this.", "Oh, you want a show. Fine.", "Give me some room.", "Okay. Don't blink."}));
            }
            case IMPRESSION:
                return WispShow.impression(p, text, r);
            case JOKE:
                return L(any(r, JOKES));
            case WHO:
                return L(any(r, WHO), "A soul he never wrote down, I think. I'd like to keep it that way.");
            case HOWRU: {
                String now0 = WispSituation.howAreYou(level, p);                 // on two hearts, in a storm, in the Nether: it answers about that
                return L(now0 != null ? now0 : any(r, HOWRU));
            }
            case ADVICE:
                return WispSituation.advice(level, p);
            case LAUGH:
                return L(any(r, LAUGHS));
            case ACK:
                return L(any(r, ACKS));
            case YES:
                return L(m.last == Intent.UNKNOWN ? any(r, NOTHING_ASKED) : any(r, ACKS));
            case NO:
                return L(any(r, new String[]{"Okay. Never mind, then.", "Fine. Forgotten.", "No problem. Say the word if you want something.", "Okay! Wasn't doing anything anyway. Floating's mostly it."}));
            case CHAT:
                return chat(parse.slot(), r);
            case WAYPOINT_SET:
                return spotSet(level, p, text);
            case WAYPOINT_GO:
                return spotGo(p, parse.slot());
            case WAYPOINT_FORGET:
                return spotForget(p, parse.slot());
            case WAYPOINT_LIST:
                return spotList(p);
            case STOP: {
                boolean glowing = w.inside() || WispGifts.glowing(p);
                boolean was = w.halt();
                WispGifts.stopGlow(p);
                WispBrain.cancelCollect(p);
                boolean battle = WispBattle.on(p);
                if (battle) {
                    WispBattle.stand(p, now, 20L * 60 * 5);
                    w.setBattle(false);
                }
                return L(glowing ? any(r, OUT) : was ? any(r, STOPPED) : battle ? WispLines.say(p, "battle_off") : any(r, NOTHING_TO_STOP));
            }
            case PAUSE:
            case RESUME:
                return habits(level, p, w, parse, text);
            case MORE:
                return more(level, p, m);
            case LORE:
                if (!trusts(p, level.getGameTime()) && TRUSTED.contains(parse.slot())) return L(WispLines.say(p, "lore_distrust"));
                return lore(level, p, parse.slot(), 0);
            default:
                return unknown(parse, m, level, p, w, text);
        }
    }

    private static final Map<String, String[]> TOGGLE_ON = new HashMap<>(), TOGGLE_OFF = new HashMap<>();

    static {
        TOGGLE_ON.put("highlight", new String[]{"Highlighting is back on. Ordinary mobs near you only; never bosses.", "Okay, I'll light up what's hunting you again. Small things only."});
        TOGGLE_OFF.put("highlight", new String[]{"Okay, no more highlighting. Say 'start highlighting again' if you miss it.", "Done: I won't make anything glow. 'Highlight again' undoes it.", "Lights off for mobs. I'll just look at them."});
        TOGGLE_ON.put("warn", new String[]{"Warnings are back on: Helvar's host (heralds, camps, standard-bearers, binders, clerks, drummers), Soul Riders and the Pale Rider, envoys and hounds, the King and the Eye, the Withered Beast, Brand/Wells, clones, MUSTER/CAMP, Warden, and other dangerous events.", "Okay, I'll shout when something worth your attention is closing in."});
        TOGGLE_OFF.put("warn", new String[]{"Okay, I'll keep quiet about big threats. 'Start warning me again' undoes it. (I'll still help if you shout.)", "Fine. I'll only speak when it really can't be ignored. 'Warn me again' if you change your mind."});
        TOGGLE_ON.put("quips", new String[]{"Comments are back. Brace yourself.", "Okay, I'll say something about fights and finds again."});
        TOGGLE_OFF.put("quips", new String[]{"Okay, no more comments on fights, kills or what you craft. 'Start commenting again' undoes it.", "Fine. I'll keep my opinions to myself. For now."});
        TOGGLE_ON.put("lore", new String[]{"Lore hints are back on. I'll let the odd thing slip.", "Okay, I'll tell you things when you reach them again."});
        TOGGLE_OFF.put("lore", new String[]{"No more lore hints. I'll still answer if you ask. 'Lore hints on' undoes it.", "Understood. No spoilers unless you ask for them."});
        TOGGLE_ON.put("chatter", new String[]{"Chatting again, then. Idle talk is back.", "Okay, I'll make small talk again."});
        TOGGLE_OFF.put("chatter", new String[]{"Okay. No idle chatter: I'll only speak when you speak to me, or when it matters. 'Chat again' undoes it.", "Understood. Quiet unless spoken to."});
    }

    /** Minutes asked for ("for 10 minutes", "for an hour"), or -1 if none: a setting stays as they left it unless they gave a time. */
    private static long explicitMinutes(String text) {
        List<String> t = WispTalk.tokens(text);
        for (int i = 0; i < t.size(); i++) {
            String k = t.get(i);
            if ((k.equals("hour") || k.equals("hr")) && i > 0 && t.get(i - 1).equals("an") || k.equals("hour")) return i > 0 && t.get(i - 1).matches("\\d{1,2}") ? 60L * Integer.parseInt(t.get(i - 1)) : 60;
            if ((k.startsWith("min") || k.equals("m")) && i > 0 && t.get(i - 1).matches("\\d{1,3}")) return Math.max(1, Integer.parseInt(t.get(i - 1)));
        }
        return -1;
    }

    private static List<String> toggle(ServerLevel level, ServerPlayer p, String what, boolean on, String text) {
        RandomSource r = level.random;
        if (on) {
            WispBrain.resume(p, what);
            return L(any(r, TOGGLE_ON.get(what)));
        }
        long mins = explicitMinutes(text);
        WispBrain.pause(p, what, mins < 0 ? Long.MAX_VALUE / 4 : level.getGameTime() + mins * 20 * 60);
        return L(any(r, TOGGLE_OFF.get(what)) + (mins < 0 ? "" : " (For " + mins + " minute" + (mins == 1 ? "" : "s") + ".)"));
    }

    /** "Wisp, turn red" / "I like you green": it takes the colour, if it likes them enough. */
    private static List<String> color(ServerLevel level, ServerPlayer p, Wisp w, String text) {
        String asked = WispContext.color(WispTalk.tokens(text));                 // "not red, blue" is blue
        WispColor want = asked == null ? null : WispColor.word(asked);
        boolean other = asked != null && want == null;
        RandomSource r = level.random;
        if (want == null) return L(other ? "I only do " + WispColor.LIST + ". Pick one of those." : "I can be " + WispColor.LIST + ". Say 'turn red' and I will. Right now I'm " + WispColor.of(p).lower() + ".");
        var tier = WispFeelings.tier(p, level.getGameTime());
        if (tier == WispFeelings.Tier.HURT || tier == WispFeelings.Tier.FED_UP) return L(any(r, new String[]{"No. Not for you. Not right now.", "I'll stay as I am, thanks. You haven't earned a new look.", "Ask me nicely first."}));
        if (want == WispColor.of(p)) return L("I'm already " + want.lower() + ". Fashion, solved.");
        WispColor.set(p, want);
        w.setColor(want);
        level.sendParticles(new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(want.r, want.g, want.b), 1.4F), w.getX(), w.getY() + 0.3, w.getZ(), 24, 0.35, 0.35, 0.35, 0.02);
        String[] lines = switch (want) {
            case RED -> new String[]{"Red it is. Very dramatic. I approve.", "Turning red. Not from embarrassment.", "Red. Now I look like I mean it."};
            case GREEN -> new String[]{"Green. Cosy. A bit creeper, but cosy.", "Done. Green. I feel like a forest.", "Green it is. Don't call me a slime."};
            case YELLOW -> new String[]{"Yellow! Sunshine mode.", "Yellow. I look like a torch with ambitions.", "Done. Yellow. Cheerful. Slightly alarming."};
            case ORANGE -> new String[]{"Orange. Very autumn. Very lava.", "Orange it is. Don't confuse me with a campfire.", "Done. Orange. Warm."};
            case BLACK -> new String[]{"Black. Dramatic and hard to see. Great for hiding, bad for being a light.", "Going dark. It's a look.", "Black. I'm a very small shadow now."};
            case WHITE -> new String[]{"White. Clean. A bit ghosty. Fine.", "White. I look like a wisp from a storybook.", "Done. White. Pure. Suspiciously pure."};
            case PURPLE -> new String[]{"Purple. Mysterious. Ender-ish, but friendlier.", "Purple it is. Royalty, but small.", "Done. Purple. I feel magical. Technically I am."};
            default -> new String[]{"Back to cyan. Classic. It suits me.", "Cyan again. It always felt right.", "Done. Cyan. Like a good soul."};
        };
        return L(any(r, lines));
    }

    private static final long LOVE_NOTED = 20L * 60 * 20 * 24;

    /** A feeling said to it: answered for how it feels about them, and it changes how it feels. */
    private static final String[] SAID_AGAIN = {"You keep saying that. It's sweeter when it's rare.", "I heard you the first few times. I'm still glowing from those.", "Okay, okay. I believe you. Save some for later.",
            "Said that many times, it starts to sound like a spell.", "Mhm. You're very sweet. Also very repetitive."};
    private static final String[] RUDE_AGAIN = {"Yeah, yeah. I heard you the first time.", "Again? You're running out of new ones.", "Same words, less sting. Keep going, it's getting boring.", "I'm tuning that out now."};

    private static List<String> feel(ServerLevel level, ServerPlayer p, Wisp w, String kind, Memory m) {
        WispAffect.Kind k;
        try {
            k = WispAffect.Kind.valueOf(kind);
        } catch (IllegalArgumentException e) {
            k = WispAffect.Kind.LOVE;
        }
        long now = level.getGameTime();
        boolean fond = k == WispAffect.Kind.LOVE || k == WispAffect.Kind.PRAISE || k == WispAffect.Kind.THANKS || k == WispAffect.Kind.MISSED;
        double f = fond ? WispFeelings.damp(p, "fond", now) : 1;                       // said again and again, it means less each time
        if (fond && f <= 0) return L(any(w.getRandom(), SAID_AGAIN));                   // past its window: sweet, but it counts for nothing now
        switch (k) {
            case LOVE -> {
                WispFeelings.kindness(p, 3 * f, now);
                if (now - p.getPersistentData().getLong("GroidWispLoveNoted") > LOVE_NOTED) {          // a day's worth of game time: it remembers the first one, not every one
                    p.getPersistentData().putLong("GroidWispLoveNoted", now);
                    WispRecall.event(p, "love", "you told me I mean a lot to you");
                }
                level.sendParticles(net.minecraft.core.particles.ParticleTypes.HEART, w.getX(), w.getY() + 0.5, w.getZ(), 4, 0.3, 0.3, 0.3, 0.02);
            }
            case PRAISE, THANKS -> WispFeelings.kindness(p, 2 * f, now);
            case MISSED -> {
                WispFeelings.kindness(p, 1.5 * f, now);
                w.stay(20 * 60 * 3);
            }
            case SAD, GRIEF, LONELY, SCARED -> {
                w.stay(20 * 60 * 5);                                                        // it stays close a while
                WispFeelings.company(p, now);
                if (k == WispAffect.Kind.GRIEF) WispRecall.event(p, "grief", "you lost someone");
            }
            case HAPPY, PROUD -> level.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD, w.getX(), w.getY() + 0.4, w.getZ(), 8, 0.3, 0.3, 0.3, 0.03);
            default -> {
            }
        }
        String line = WispLines.say(p, "feel_" + k.name().toLowerCase(java.util.Locale.ROOT));
        return L(line != null ? line : any(w.getRandom(), THX));
    }

    private static String span(long sec) {
        return sec < 90 ? sec + " second" + (sec == 1 ? "" : "s") : Math.round(sec / 60.0) + " minutes";
    }

    /** "What's your cooldown for healing?": how long each favour rests for this player now (it grows as its regard for them falls), and what is left of it. */
    private static List<String> cooldowns(ServerLevel level, ServerPlayer p, String text) {
        long now = level.getGameTime();
        double f = WispFeelings.cooldownFactor(p, now);
        List<String> toks = WispTalk.tokens(text);
        String[][] words = {{"MEND", "heal", "mend", "health", "regen", "healing", "patch"}, {"GLOW", "glow", "glowing"}, {"LANTERN", "light", "lantern", "night", "vision", "dark", "see", "eyes"},
                {"BREATHE", "breathe", "breathing", "water", "air", "gills", "underwater"}, {"FEATHER", "fall", "feather", "falling", "slow", "land"}, {"SWIFT", "speed", "swift", "fast", "run", "sprint"}, {"CURE", "cure", "poison", "wither", "detox", "clean"}};
        WispGifts.Gift only = null;
        boolean ping = false;
        for (String t : toks) {
            for (String[] w : words) for (int i = 1; i < w.length; i++) if (t.equals(w[i])) only = WispGifts.Gift.valueOf(w[0]);
            ping |= t.equals("mark") || t.equals("ping") || t.equals("highlight") || t.equals("highlighting");
        }
        String mood = f > 1.2 ? (f >= 3 ? " It's far longer than it was, because you've treated me badly." : " It's longer than usual: I'm not feeling very generous with you.") : f < 0.95 ? " (A bit shorter, because I like you.)" : "";
        List<String> out = new ArrayList<>();
        if (ping && only == null) {
            long left = Math.max(0, (p.getPersistentData().getLong("GroidWispPing") - now + 19) / 20);
            out.add("Marking a mob rests for " + span(Math.round(25 * f)) + " for you." + (left > 0 ? " Ready in " + span(left) + "." : " Ready now.") + mood);
            return out;
        }
        if (only != null) {
            long base = Math.round(only.cool * f), left = WispGifts.remaining(p, only, now);
            out.add("My " + only.name().toLowerCase() + " rests " + span(base) + " for you" + (f > 1.05 ? " (normally " + span(only.cool) + ")" : "") + ". " + (left > 0 ? "Ready in " + span(left) + "." : "Ready now.") + mood);
            return out;
        }
        List<String> bits = new ArrayList<>();
        for (WispGifts.Gift g : WispGifts.Gift.values()) {
            long left = WispGifts.remaining(p, g, now);
            bits.add(g.name().toLowerCase() + " " + span(Math.round(g.cool * f)) + (left > 0 ? " (ready in " + span(left) + ")" : ""));
        }
        out.add("Each favour rests: " + String.join(", ", bits) + ".");
        if (!mood.isEmpty()) out.add(mood.strip());
        return out;
    }

    /** What is switched off, as a reply to "what settings do you have" / "what's turned off". */
    private static List<String> settings(ServerLevel level, ServerPlayer p) {
        long now = level.getGameTime();
        List<String> off = new ArrayList<>();
        String[][] names = {{WispBrain.HIGHLIGHT, "highlighting"}, {WispBrain.WARN, "warnings"}, {WispBrain.QUIPS, "comments"}, {WispBrain.LORE, "lore hints"}, {WispBrain.CHATTER, "idle chatter"}, {WispBrain.PICKUP, "picking up drops"}, {WispBrain.AID, "automatic healing"}};
        for (String[] n : names) if (WispBrain.paused(p, n[0], now)) off.add(n[1]);
        List<String> out = new ArrayList<>();
        out.add(off.isEmpty() ? "Everything's on: highlighting, warnings, comments, lore hints, chatter, picking up, healing." : "Off: " + String.join(", ", off) + ". Everything else is on.");
        out.add("Voice: " + (!Wisps.hearsVoice(p) ? "off for you" : Wisps.voiceActive.getAsBoolean() ? "on" : "not set up on this server") + ". Chat listening: " + (Wisps.listens(p) ? "on" : "off") + ". Mood: " + Wisps.mood(p).name().toLowerCase() + ".");
        out.add("Say things like 'stop highlighting', 'stop warning me', 'stop commenting', 'no more lore hints', 'stop the chatter', and 'start ... again'.");
        return out;
    }

    /** "Stop picking up drops" / "don't heal me unless I ask" / "you can pick up again": a habit it keeps, or lets go of for a while. */
    private static List<String> habits(ServerLevel level, ServerPlayer p, Wisp w, Parse parse, String text) {
        RandomSource r = level.random;
        long now = level.getGameTime();
        String what = parse.slot();
        if (WispTalk.isToggle(what)) return toggle(level, p, what, parse.intent() == Intent.RESUME, text);
        boolean pick = what.equals("pickup") || what.equals("all"), aid = what.equals("aid") || what.equals("all");
        if (parse.intent() == Intent.RESUME) {
            if (pick) WispBrain.resume(p, WispBrain.PICKUP);
            if (aid) WispBrain.resume(p, WispBrain.AID);
            return L(pick && aid ? any(r, new String[]{"Back to normal: I'll sweep up drops and look after you again.", "Okay! Pickups and patch-ups, both on again."})
                    : pick ? any(r, new String[]{"Back to picking up after your kills.", "Okay, I'll grab the drops for you again.", "Drops are my problem again. Fine by me."})
                    : any(r, new String[]{"Okay. I'll look after you again. Healing, cures, the lot.", "Back on watch. If you're hurt or sick, I'll see to it."}));
        }
        long mins = pauseMinutes(text);
        long until = now + mins * 20 * 60;
        if (pick) {
            WispBrain.pause(p, WispBrain.PICKUP, until);
            WispBrain.cancelCollect(p);
            if (w != null && w.gathering()) w.halt();
        }
        if (aid) WispBrain.pause(p, WispBrain.AID, until);
        String span = mins >= 60 * 24 ? "until you say otherwise" : mins >= 120 ? "for about " + mins / 60 + " hours" : mins >= 60 ? "for an hour" : "for " + mins + " minute" + (mins == 1 ? "" : "s");
        String tail = mins >= 60 * 24 ? "" : " Say 'start picking up again' and I will sooner.";
        String atail = mins >= 60 * 24 ? "" : " Say 'you can heal me again' to switch it back.";
        if (pick && aid) return L(String.format(variant(r, "Okay. No drops, no automatic help, %s.", "Understood. Hands off %s."), span));
        if (pick) return L(String.format(variant(r, "Okay, I'll leave the drops alone %s." + tail, "Alright, no more picking up %s." + tail, "Got it. They're all yours %s." + tail, "Fine, I'll keep out of your loot %s." + tail), span));
        return L(String.format(variant(r, "Okay. No automatic healing or cures %s. I'll still come if you shout 'WISP!!!'." + atail, "Alright, I won't fuss over you %s. Shout if you need me." + atail, "Understood. You handle your own health %s. I'm still here if you yell." + atail), span));
    }

    /** How long a "stop ..." lasts: what they said ("for 5 minutes", "for an hour", "forever") or, if nothing, a quarter of an hour. */
    private static long pauseMinutes(String text) {
        List<String> t = WispTalk.tokens(text);
        long mins = 15;
        for (int i = 0; i < t.size(); i++) {
            String k = t.get(i);
            if (k.equals("forever") || k.equals("permanently") || k.equals("always") || k.equals("ever") || k.equals("good") && i > 0 && t.get(i - 1).equals("for")) return 60 * 24;
            if (k.equals("bit") || k.equals("moment") || k.equals("sec") || k.equals("second")) mins = 5;
            if (k.equals("while")) mins = 30;
            if (k.equals("hour") || k.equals("hr")) mins = i > 0 && t.get(i - 1).matches("\\d{1,2}") ? 60L * Integer.parseInt(t.get(i - 1)) : 60;
            if ((k.startsWith("min") || k.equals("m")) && i > 0 && t.get(i - 1).matches("\\d{1,3}")) mins = Math.max(1, Integer.parseInt(t.get(i - 1)));
        }
        return Math.min(mins, 60 * 24);
    }

    private static final Map<String, String[]> CHAT = new HashMap<>();

    static {
        CHAT.put("sleep", new String[]{"Sleep? I hover. Same thing, but upright.", "No sleep. I just dim a little. Don't tell anyone."});
        CHAT.put("eat", new String[]{"I run on spite and moonlight. Mostly moonlight.", "Food? I'd eat, if I had a mouth. Or a stomach. Or a plate."});
        CHAT.put("fear", new String[]{"Scared? Only of him. And creepers. And being written down.", "Mostly I'm afraid of the quiet. Then the noise. It's a whole thing."});
        CHAT.put("alive", new String[]{"Alive? Debatable. Present? Absolutely.", "Alive enough to be annoying. That's the dream."});
        CHAT.put("age", new String[]{"Old enough to remember when villagers had no doors. I'm joking. I think.", "I stopped counting. It was getting embarrassing."});
        CHAT.put("fav", new String[]{"Favourite? Cyan. Obviously. And the sound a zombie makes when it can't reach you.", "Torches. I like torches. They're like tiny cousins."});
        CHAT.put("friends", new String[]{"Friends? I have you. And the odd other wisp, when we're near each other. We gossip about our humans.", "Family? Not that I know. You're the nearest thing."});
        CHAT.put("helvar", new String[]{"Helvar? I'd rather not say his name twice. He listens for it.", "I don't like him. Or I do, but I'd never say it near a ledger."});
        CHAT.put("mc", new String[]{"I like this world. It has torches, and you.", "Minecraft? It's a good world. Lots of dark. Good for glowing in."});
        CHAT.put("creeper", new String[]{"Creepers are just shy explosions.", "I don't mind creepers. They don't mind me. It's the explosions I mind."});
        CHAT.put("dream", new String[]{"I dream of being the only light in a very dark cave. Cosy.", "Sometimes I dream I'm a campfire. They get all the attention."});
        CHAT.put("feelings", new String[]{"I feel... glowy. It's my main feeling.", "Happy, mostly. With the occasional wobble of dread. It's fine."});
        CHAT.put("fly", new String[]{"I fly. Well, hover. Flying implies effort.", "I can't swim. I just... go through. It's unsettling for the fish."});
        CHAT.put("name", new String[]{"I'm Wisp. Just Wisp. Helvar never gave me a better one, which is how I like it.", "Wisp. It's on the tin. Well, I'm the tin."});
        CHAT.put("pet", new String[]{"*bobs happily* ...I didn't do that. Nobody saw that.", "Hee. That tickled. ...I'm made of light. How did that tickle?", "*glows brighter* I didn't ask for that. But carry on."});
        CHAT.put("fight", new String[]{"Fight you? I can't hurt anything. It's a limitation. And a relief.", "I'd lose. Spectacularly. And glow while doing it."});
        CHAT.put("secret", new String[]{"A secret? Alright: I'm afraid of the dark. Don't tell anyone. I AM the light. It's awkward.", "I know where your grave is. That's not a secret, I'm just reminding you."});
        CHAT.put("story", new String[]{"I'm a soul he never wrote down. I stayed. I help. That's the whole story.", "Short version: I wasn't entered. I'd like to keep it that way. Longer version: I'm a nervous light."});
        CHAT.put("want", new String[]{"What do I want? A quiet world, and to stay out of his ledger. Also snacks. I can't eat. Still.", "I like torches, quiet, and when you say thank you. Not necessarily in that order."});
        CHAT.put("know", new String[]{"You? You keep summoning me. That's all I know. And the grave thing.", "I know you walk into walls a lot. It's endearing."});
        CHAT.put("think", new String[]{"I think you should be careful. And hydrate. Do you hydrate?", "I think it's a fine night. Any night is."});
    }

    private static List<String> chat(String topic, RandomSource r) {
        String[] pool = CHAT.get(topic);
        return L(pool == null ? any(r, ACKS) : any(r, pool));
    }

    // ---------------------------------------------------------------- places it remembers

    private static List<String> spotSet(ServerLevel level, ServerPlayer p, String text) {
        long now = level.getGameTime();
        long wait = WispSpots.wait(p, now);
        if (wait > 0) return L("Easy. Give me " + wait + " seconds. I'm still memorising the last one.");
        String name = WispSpots.nameFrom(p, text);
        boolean moved = false;
        for (WispSpots.Spot s : WispSpots.all(p)) moved |= s.name().equals(name);
        if (!WispSpots.save(p, name, now)) return L("I only keep " + WispSpots.MAX + " places in my head. Say 'forget <name>' first.", "I have: " + spotNames(p) + ".");
        return L(moved ? "Moved '" + name + "' to here." : "Remembered: " + name + ". Ask 'where is " + name + "' any time.");
    }

    private static String spotNames(ServerPlayer p) {
        List<String> n = new ArrayList<>();
        for (WispSpots.Spot s : WispSpots.all(p)) n.add(s.name());
        return String.join(", ", n);
    }

    private static String spotWhere(ServerPlayer p, WispSpots.Spot s) {
        String where = Wisps.where(p, s.dim(), s.at());
        if (where == null) return "right by you";
        String vertical = "";
        if (p.level().dimension() == s.dim()) {
            int dy = s.at().getY() - p.getBlockY();
            vertical = dy < -6 ? ", " + -dy + " below you" : dy > 6 ? ", " + dy + " above you" : "";
        }
        return where + vertical;
    }

    private static List<String> spotGo(ServerPlayer p, String name) {
        for (WispSpots.Spot s : WispSpots.all(p))
            if (s.name().equals(name)) {
                String w = spotWhere(p, s);
                return L(w.equals("right by you") ? "You're right at " + name + ". Look about." : cap(name) + " is " + w + ".");
            }
        return L("I don't remember a place called that. I have: " + (WispSpots.all(p).isEmpty() ? "nothing yet" : spotNames(p)) + ".");
    }

    private static List<String> spotForget(ServerPlayer p, String name) {
        List<WispSpots.Spot> all = WispSpots.all(p);
        if (all.isEmpty()) return L("I don't remember any places.");
        if (name.isEmpty() && all.size() == 1) name = all.get(0).name();
        if (name.isEmpty()) return L("Forget which? I have: " + spotNames(p) + ".");
        return L(WispSpots.forget(p, name) ? "Forgotten: " + name + "." : "I don't have a '" + name + "'. I have: " + spotNames(p) + ".");
    }

    private static List<String> spotList(ServerPlayer p) {
        List<WispSpots.Spot> all = WispSpots.all(p);
        if (all.isEmpty()) return L("I don't remember any places yet. Say 'remember this spot as camp' somewhere.");
        List<String> out = new ArrayList<>();
        for (WispSpots.Spot s : all) out.add(cap(s.name()) + ": " + spotWhere(p, s) + ".");
        return out;
    }

    private static String cap(String s) {
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    // ---------------------------------------------------------------- what it knows of the world

    private static String ago(long ticks) {
        long m = Math.round(ticks / 1200.0);
        return m < 1 ? "less than a minute ago" : m == 1 ? "about a minute ago" : m < 120 ? m + " minutes ago" : Math.round(m / 60.0) + " hours ago";
    }

    /** Where, when and to what they last died, and how long their things will last on the ground. */
    private static List<String> grave(ServerLevel level, ServerPlayer p) {
        Wisps.Grave g = Wisps.grave(p);
        if (g == null) return L("No grave that I know of. You haven't died since I've been watching.");
        long since = Math.max(0, level.getServer().overworld().getGameTime() - g.time());
        String cause = g.cause().isEmpty() ? "something" : g.cause();
        String where = Wisps.where(p, g.dim(), g.at());
        List<String> out = L("You died to " + cause + " " + ago(since) + ".");
        String vertical = "";
        if (p.level().dimension() == g.dim()) {
            int dy = g.at().getY() - p.getBlockY();
            vertical = dy < -4 ? ", " + -dy + " below you" : dy > 4 ? ", " + dy + " above you" : "";
        }
        String coords = " (" + g.at().getX() + ", " + g.at().getY() + ", " + g.at().getZ() + ")";
        String things = where == null ? "Your things are right here" + vertical + coords + "." : "Your things are " + where + vertical + coords + ".";
        if (since < 6000) things += " They vanish in about " + Math.max(1, Math.round((6000 - since) / 1200.0)) + " minutes.";
        else things += " Anything left will have gone.";
        out.add(things);
        Wisp w = Wisps.existing(level, p);
        if (w != null && p.level().dimension() == g.dim() && Wisps.where(p, g.dim(), g.at()) != null && since < 6000) {
            out.add("Follow me. I'll take you there.");
            w.guide(Vec3.atCenterOf(g.at()).add(0, 1.2, 0), null, "Here. This is where it happened.");
        }
        return out;
    }

    private static List<String> home(ServerLevel level, ServerPlayer p) {
        BlockPos at = p.getRespawnPosition();
        ResourceKey<Level> dim = p.getRespawnDimension();
        if (at == null && WispPlaces.home(p) != null) {                                       // no bed, but it knows where they keep their things
            BlockPos base = WispPlaces.home(p);
            String where = Wisps.where(p, level.dimension(), base);
            Wisp wb = Wisps.existing(level, p);
            if (wb != null && where != null) wb.guide(Vec3.atCenterOf(base).add(0, 1.3, 0), null, "Home sweet home.");
            return L(where == null ? "You're home. This is where you keep your things." : "No bed set, but your base is " + where + ". Follow me.");
        }
        if (at == null) {
            at = level.getServer().overworld().getSharedSpawnPos();
            dim = Level.OVERWORLD;
            String where = Wisps.where(p, dim, at);
            return L("You've no bed or anchor set. Death would send you to the world's spawn, " + (where == null ? "right here." : where + "."));
        }
        String where = Wisps.where(p, dim, at);
        List<String> out = L(where == null ? variant(level.random, "Your bed is close. You're nearly home.", "Home's right there. Practically at the door.") : String.format(variant(level.random, "Your bed is %s.", "Home is %s.", "You sleep %s. If you sleep."), where));
        Wisp wh = Wisps.existing(level, p);
        if (wh != null && where != null && p.level().dimension() == dim) {
            out.add("Follow me.");
            wh.guide(Vec3.atCenterOf(at).add(0, 1.3, 0), null, "Home.");
        }
        return out;
    }

    private record Place(String name, boolean nether) {}

    private static final Map<String, Place> PLACES = Map.of(
            "village", new Place("A village", false), "ruined_portal", new Place("A ruined portal", false), "pillager_outpost", new Place("A pillager outpost", false),
            "woodland_mansion", new Place("A woodland mansion", false), "ocean_monument", new Place("An ocean monument", false), "ancient_city", new Place("An ancient city", false),
            "fortress", new Place("A Nether fortress", true), "bastion_remnant", new Place("A bastion", true));

    /** The nearest of a kind of place, a few hundred blocks off at most: a direction and a distance, never coordinates. Rationed: looking far is work. */
    private static List<String> locate(ServerLevel level, ServerPlayer p, String id) {
        Place s = PLACES.get(id);
        if (s == null) return L("I don't know that kind of place.");
        boolean nether = level.dimension() == Level.NETHER;
        if (!nether && level.dimension() != Level.OVERWORLD) return L("I can't feel places from here.");
        if (s.nether() != nether) return L(nether ? "That's an Overworld thing. Not in here." : "That's Nether business. Down there, not up here.");
        CompoundTag d = p.getPersistentData();
        long now = level.getGameTime();
        if (now < d.getLong(LOOKED)) return L("Give me a moment. Looking far makes me flicker.");
        d.putLong(LOOKED, now + 20 * 45);
        var reg = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        var holder = reg.getHolder(ResourceKey.create(Registries.STRUCTURE, ResourceLocation.fromNamespaceAndPath("minecraft", id)));
        if (holder.isEmpty()) return L("I can't feel any of those in this world.");
        var found = level.getChunkSource().getGenerator().findNearestMapStructure(level, HolderSet.direct(holder.get()), p.blockPosition(), 48, false);
        if (found == null) return L("Nothing of the kind within a long walk. Try somewhere else.");
        BlockPos at = found.getFirst();
        double dist = Math.hypot(at.getX() - p.getX(), at.getZ() - p.getZ());
        if (dist < 40) return L(s.name() + ", right near you. Look about.");
        return L(s.name() + ", about " + Math.round(dist / 10) * 10 + " blocks " + Wisps.compass(p, at.getX(), at.getZ()) + ".");
    }

    /** {@code {me}} and {@code {near}} in a canned line: their name, and the nearest other player's (or "your friend"). */
    private static String fill(String line, ServerLevel level, ServerPlayer p) {
        if (line.indexOf('{') < 0) return line;
        String near = WispPlayers.nearest(level, p);
        return line.replace("{me}", WispRecall.call(p)).replace("{near}", near != null ? near : "your friend").replace("{dim}", WispKnow.dimName(level));
    }

    /** Anything that wants them dead: Enemy mobs, monsters by category (modded bosses and swarms often are not {@code Enemy}), and anything already after them. */
    private static boolean hostile(Entity e, ServerPlayer p) {
        if (!(e instanceof Mob mob) || !mob.isAlive() || e.getPersistentData().contains(Units.KIND)) return false;
        return e instanceof Enemy || e.getType().getCategory() == net.minecraft.world.entity.MobCategory.MONSTER || mob.getTarget() == p;
    }

    private static String plural(String name, int n) {
        return n == 1 ? name : name.endsWith("s") ? name : name + "s";
    }

    /** "What's around me": everything alive within 32 blocks, by kind: what is hostile first (with the nearest), then the rest, then other players. Sarcastic or sincere by how it feels. */
    private static List<String> around(ServerLevel level, ServerPlayer p, int temper) {
        RandomSource r = level.random;
        Map<EntityType<?>, int[]> hostile = new java.util.LinkedHashMap<>(), calm = new java.util.LinkedHashMap<>();
        Map<EntityType<?>, Entity> nearest = new HashMap<>();
        List<LivingEntity> all = new ArrayList<>(level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(32), e -> e != p && e.isAlive() && !e.isSpectator() && !(e instanceof Wisp)
                && !(e instanceof net.minecraft.world.entity.decoration.ArmorStand) && !(e instanceof net.minecraft.world.entity.player.Player)));
        all.sort(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(p)));
        int hostiles = 0;
        for (LivingEntity e : all) {
            boolean h = hostile(e, p);
            (h ? hostile : calm).computeIfAbsent(e.getType(), k -> new int[1])[0]++;
            nearest.putIfAbsent(e.getType(), e);
            if (h) hostiles++;
        }
        List<String> out = new ArrayList<>();
        if (hostiles > 0) {
            List<String> bits = new ArrayList<>();
            int shown = 0;
            for (var e : hostile.entrySet()) {
                if (shown++ >= 4) break;
                Entity n = nearest.get(e.getKey());
                int c = e.getValue()[0];
                bits.add(c + " " + plural(nameOf(e.getKey()), c) + " (nearest " + Math.round(n.distanceTo(p)) + " " + Wisps.compass(p, n.getX(), n.getZ()) + ")");
            }
            String more = hostile.size() > 4 ? ", and more besides" : "";
            String head = hostiles >= 8 ? variant(r, temper < 0 ? "Oh, nothing much. Just " : "Brace yourself. ", temper < 0 ? "A tiny crowd, is all. " : "That's a lot. ", "Busy. ")
                    : variant(r, temper < 0 ? "Oh, you know. Death. " : "Hostile: ", "Not friendly: ", temper < 0 ? "Since you ask, " : "Careful. ");
            out.add(head + String.join("; ", bits) + more + ".");
            if (hostiles >= 8) out.add(temper < 0 ? variant(r, "Might want a plan. Or a door.", "Run. That's a suggestion. I'm a light, not a general.") : variant(r, "Don't take them all at once. Back up, use a choke point.", "I'd leave, or fight from a wall."));
        }
        if (!calm.isEmpty()) {
            List<String> bits = new ArrayList<>();
            int shown = 0, rest = 0;
            for (var e : calm.entrySet()) {
                if (shown++ >= 4) {
                    rest += e.getValue()[0];
                    continue;
                }
                bits.add(e.getValue()[0] + " " + plural(nameOf(e.getKey()), e.getValue()[0]));
            }
            out.add((hostiles > 0 ? "Otherwise: " : variant(r, "Mostly harmless: ", "Calm things: ", "Nothing hostile. Just ")) + String.join(", ", bits) + (rest > 0 ? ", and " + rest + " other creatures" : "") + ".");
        }
        List<ServerPlayer> pals = WispPlayers.near(level, p, 32);
        if (!pals.isEmpty()) {
            List<String> bits = new ArrayList<>();
            for (ServerPlayer o : pals.subList(0, Math.min(3, pals.size()))) bits.add(o.getGameProfile().getName() + " (" + Math.round(o.distanceTo(p)) + " " + Wisps.compass(p, o.getX(), o.getZ()) + ")");
            out.add("And " + String.join(", ", bits) + (pals.size() > 3 ? " and others" : "") + (pals.size() == 1 ? ", who looks real." : ", real people."));
        }
        if (out.isEmpty()) out.add(temper < 0 ? variant(r, "Nothing. Absolutely nothing. You're alone, and so am I, and the view is great.", "Air. Some more air. You wanted more than air?") : variant(r, "Nothing alive within 32 blocks. Quiet.", "Empty, as far as I can feel. Peaceful.", "Not a soul. Well. Me."));
        else if (hostiles == 0 && temper < 0 && r.nextInt(3) == 0) out.add("Disappointing, I know.");
        return out;
    }

    private static List<String> threats(ServerLevel level, ServerPlayer p) {
        List<String> out = new ArrayList<>(WispScan.bosses(level, p));                     // bosses first: named, never lit up
        Mob rider = SoulRiders.active(level, p);
        if (rider != null) out.add((rider instanceof com.groid.cinematics.geckolib.host.RiderBoss rb && rb.isPale() ? "The PALE Rider is hunting you, " : "A Soul Rider is hunting you, ") + Math.round(rider.distanceTo(p) / 10) * 10 + " blocks " + Wisps.compass(p, rider.getX(), rider.getZ()) + ".");
        var host = HostDirector.active(level.getServer(), p);
        if (host != null) {
            double d = Math.hypot(host.x - p.getX(), host.z - p.getZ());
            out.add(host.materialized ? "His host is on the field, " + Math.round(d / 10) * 10 + " blocks off." : "His host is marching, " + Math.round(d / 10) * 10 + " blocks " + Wisps.compass(p, host.x, host.z) + ".");
        }
        if (Fetching.active(level.getServer())) out.add("The Fetching is on: hounds are loose. Put walls round you.");
        if (Camps.near(level, p.blockPosition(), 160)) out.add("One of his camps is within 160 blocks.");
        int units = level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(40), e -> e.isAlive() && e.getPersistentData().contains(Units.KIND)).size();
        if (units > 0) out.add(units + " of his within 40 blocks.");
        String hostiles = WispScan.hostiles(level, p);
        if (hostiles != null) out.add(hostiles);
        if (out.isEmpty()) out.add(variant(level.random, "Nothing I can feel. For now.", "All quiet. Suspiciously quiet.", "Nothing near you that wants you dead. Enjoy it.", "Clear, as far as I can feel."));
        return out;
    }

    private static String minutes(long ticks) {
        long m = Math.round(ticks / 1200.0);
        return m < 1 ? "under a minute" : m == 1 ? "about a minute" : "about " + m + " minutes";
    }

    private static List<String> time(ServerLevel level) {
        if (level.dimension() != Level.OVERWORLD) return L("No sun in here. Time is a rumour.");
        long t = level.getDayTime() % 24000;
        List<String> out = new ArrayList<>();
        if (t < 13000) out.add(String.format(variant(level.random, "Dusk in %s.", "Sun's up for another %s.", "Daylight left: %s. Make it count."), minutes(13000 - t)));
        else if (t < 23000) out.add(String.format(variant(level.random, "It's night. Dawn in %s.", "Night. %s until the sun's back.", "Dark out. Hold on for %s."), minutes(23000 - t)));
        else out.add(variant(level.random, "Dawn's here. The dead are going.", "Sunrise. The zombies are smoking, as they do.", "Morning! The night shift is clocking off."));
        if (Fetching.active(level.getServer())) out.add("And the hounds are out. Stay in.");
        return out;
    }

    private static List<String> weather(ServerLevel level) {
        if (level.dimension() != Level.OVERWORLD) return L("No weather in here, only moods.");
        if (!(level.getLevelData() instanceof ServerLevelData d)) return L(level.isRaining() ? "It's raining." : "It's clear.");
        if (level.isThundering()) return L(String.format(variant(level.random, "Thunder, right now. %s more of it.", "Storm overhead. It lasts %s. Be less tall.", "Thunder for %s yet. I'd stay low."), minutes(d.getThunderTime())));
        if (level.isRaining()) return L(String.format(variant(level.random, "It's raining. It clears in %s.", "Wet out. Dry again in %s.", "Rain for %s more. Fun fact: I don't get wet."), minutes(d.getRainTime())));
        long t = d.getRainTime();
        return L(t > 20 * 60 * 40 ? variant(level.random, "Clear skies for a good long while.", "Nothing but blue for ages.", "Sunny and staying that way, I think.") : String.format(variant(level.random, "Clear now. Rain in %s, I think.", "Dry for now. Clouds in %s.", "Fine weather. It turns in %s."), minutes(t)));
    }

    private static String compassWord(float yaw) {
        String[] w = {"south", "south-west", "west", "north-west", "north", "north-east", "east", "south-east"};
        return w[Math.floorMod(Math.round(yaw / 45F), 8)];
    }

    /** How they are: health, food, what is wrong with them, what is on them. */
    static List<String> stats(ServerLevel level, ServerPlayer p) {
        int hp = Math.round(p.getHealth()), max = Math.round(p.getMaxHealth()), food = p.getFoodData().getFoodLevel();
        List<String> out = new ArrayList<>();
        String h = hp >= max - 1 ? "healthy" : hp * 2 >= max ? "a bit hurt" : "badly hurt";
        String hunger = food >= 18 ? "well fed" : food >= 10 ? "peckish" : food >= 6 ? "hungry" : "starving";
        out.add(String.format(variant(level.random, "You're %1$s: %2$d/%3$d health, %4$s.", "Health's %2$d out of %3$d, so I'd say %1$s. Stomach: %4$s.", "I'd call that %1$s. %2$d/%3$d, and you're %4$s.", "Looking at you: %1$s, %2$d/%3$d, %4$s."), h, hp, max, hunger));
        List<String> bad = new ArrayList<>();
        for (MobEffectInstance e : p.getActiveEffects()) if (!e.getEffect().isBeneficial()) bad.add(e.getEffect().getDisplayName().getString().toLowerCase());
        if (p.isOnFire()) bad.add("on fire");
        long hunters = level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(20), m -> m instanceof Enemy && m.isAlive() && m.getTarget() == p).size();
        if (!bad.isEmpty()) out.add("Afflicted: " + String.join(", ", bad) + (hunters > 0 ? "; " + hunters + " on you." : "."));
        else if (hunters > 0) out.add(hunters + " thing" + (hunters == 1 ? " is" : "s are") + " after you.");
        return out;
    }

    private static List<String> whereAmI(ServerLevel level, ServerPlayer p) {
        String dim = level.dimension() == Level.NETHER ? "the Nether" : level.dimension() == Level.END ? "the End" : level.dimension() == Level.OVERWORLD ? "the Overworld" : level.dimension().location().getPath();
        var key = level.getBiome(p.blockPosition()).unwrapKey();
        String biome = "somewhere";
        if (key.isPresent()) {
            StringBuilder b = new StringBuilder();
            for (String w : key.get().location().getPath().split("_")) b.append(b.length() > 0 ? " " : "").append(w.isEmpty() ? w : Character.toUpperCase(w.charAt(0)) + w.substring(1));
            biome = b.toString();
        }
        List<String> out = L(String.format(variant(level.random, "You're in %1$s, in a %2$s, at y %3$d, facing %4$s.", "This is %1$s: a %2$s. You're at y %3$d, looking %4$s.", "%1$s, %2$s, y %3$d. You're facing %4$s, in case you wondered.", "Looks like a %2$s in %1$s to me. Height: y %3$d. Heading: %4$s."), dim, biome, p.getBlockY(), compassWord(p.getYRot())));
        BlockPos home = p.getRespawnPosition();
        if (home != null && p.getRespawnDimension() == level.dimension()) {
            String w = Wisps.where(p, level.dimension(), home);
            out.add(w == null ? "Home is close." : "Your bed is " + w + ".");
        }
        return out;
    }

    private static List<String> tally(ServerPlayer p, String what) {
        var stats = p.getStats();
        switch (what) {
            case "deaths" -> {
                int n = stats.getValue(net.minecraft.stats.Stats.CUSTOM.get(net.minecraft.stats.Stats.DEATHS));
                return L(n == 0 ? variant(Wisps.RNG, "You haven't died. Not once. Suspicious.", "Zero deaths. I'm impressed. And suspicious.", "Not a single death. You must be good, or careful, or both.")
                        : String.format(variant(Wisps.RNG, "You've died %d time%s. I've been counting. I'm not judging. Much.", "That's %d death%s. I keep a tally. In my head. In glow.", "%d time%s you've died. I'd hold your hand, but no hands."), n, n == 1 ? "" : "s"));
            }
            case "kills" -> {
                int n = stats.getValue(net.minecraft.stats.Stats.CUSTOM.get(net.minecraft.stats.Stats.MOB_KILLS));
                return L(String.format(variant(Wisps.RNG, "You've killed %d thing%s. The ledger isn't pleased, or maybe it is.", "%d kill%s. That's a lot of quiet dead.", "Kill count: %d. I try not to look."), n, n == 1 ? "" : "s"));
            }
            default -> {
                long ticks = stats.getValue(net.minecraft.stats.Stats.CUSTOM.get(net.minecraft.stats.Stats.PLAY_TIME));
                long h = ticks / 72000, m = (ticks / 1200) % 60;
                return L("You've played about " + h + " hour" + (h == 1 ? "" : "s") + " and " + m + " minutes. Go outside. Well. Further outside.");
            }
        }
    }

    // ---------------------------------------------------------------- doing things for them

    private static final Set<String> FETCH_STOP = new HashSet<>(java.util.Arrays.asList("fetch", "grab", "bring", "pick", "up", "collect", "retrieve", "that", "this", "it", "my", "the", "get", "me", "go", "item", "thing", "stuff",
            "drop", "dropped", "there", "over", "a", "an", "some", "to", "for", "please", "from", "ground", "floor", "here", "help", "can", "you", "could", "while", "keep", "all", "of", "gather", "and",
            "them", "everything", "chest", "barrel", "box", "storage", "crate", "i", "need", "want", "would", "just", "also", "out", "in", "off", "on", "wisp", "still", "more", "again", "em", "dem", "these", "those",
            "give", "gimme", "hand", "pass", "toss", "snag", "snatch", "scoop", "yoink", "round", "sweep", "wanna", "gonna", "got", "have", "has", "use", "using", "now", "quick", "quickly", "fast", "real", "into",
            "inventory", "stored", "store", "hold", "back", "its", "is", "are", "was", "do", "does", "did", "stack", "of", "x", "every", "mob", "monster", "loot", "spoil", "remains", "goods", "mine", "our", "your", "with", "then", "plus",
            "lemme", "let", "know", "ya", "yo", "ayo", "hey", "hi", "so", "ok", "okay", "kk", "aight", "bet", "quickly", "asap", "sec", "second", "minute", "bit", "few", "couple", "dozen", "pair"));
    private static final Set<String> GENERIC = new HashSet<>(java.util.Arrays.asList("drop", "loot", "item", "stuff", "thing", "everything", "all", "these", "those", "them", "em", "dem", "remains", "spoil", "goods", "mob", "monster", "every", "kill"));
    private static final Map<String, Integer> NUM = new HashMap<>();

    static {
        String[] n = {"one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten", "eleven", "twelve"};
        for (int i = 0; i < n.length; i++) NUM.put(n[i], i + 1);
        NUM.put("couple", 2);
        NUM.put("pair", 2);
        NUM.put("few", 3);
        NUM.put("dozen", 12);
    }

    /** One thing asked for: how many ({@code count}: 0 not said, a stack of it; -1 all of it), what it was called, and, once it has been settled which one was meant, the item. */
    private record Seg(int count, List<String> q, net.minecraft.world.item.Item exact) {}

    private static boolean restocking(String text) {
        String t = text.toLowerCase(java.util.Locale.ROOT);
        return t.contains("restock") || t.contains("refill") || t.contains("top up") || t.contains("top me up") || t.contains("stock me up");
    }

    /** "Restock" with no number: how many it takes to fill a stack of it. An item they already have a full stack of is left out. */
    private static List<Seg> restockSegs(ServerLevel level, ServerPlayer p, List<Seg> segs) {
        List<Seg> out = new ArrayList<>();
        for (Seg sg : segs) {
            if (sg.count() > 0) {
                out.add(sg);
                continue;
            }
            var want = WispItems.matcher(sg.q());
            net.minecraft.world.item.Item item = null;
            int held = 0;
            for (var s : p.getInventory().items) {
                if (s.isEmpty() || !want.test(s)) continue;
                if (item == null) item = s.getItem();
                if (s.getItem() == item) held += s.getCount();
            }
            if (item == null) {
                for (var be : WispItems.owned(level, p, Wisp.REACH)) {
                    var h = WispItems.handler(be);
                    if (h == null) continue;
                    for (int i = 0; i < h.getSlots() && item == null; i++) if (!h.getStackInSlot(i).isEmpty() && want.test(h.getStackInSlot(i))) item = h.getStackInSlot(i).getItem();
                    if (item != null) break;
                }
            }
            if (item == null) {
                out.add(sg);                                                  // not anywhere: the fetch will say so
                continue;
            }
            int need = item.getMaxStackSize() - held;
            if (need > 0) out.add(new Seg(need, sg.q(), item));
        }
        return out;
    }

    /** "6 diamonds, 1 nether star and a netherite helmet": each thing and how many. */
    private static List<Seg> segments(String text) {
        String t = text.toLowerCase(java.util.Locale.ROOT).replace("&", ",").replace("+", ",");
        List<Seg> out = new ArrayList<>();
        for (String part : t.split("[,;]|\\s+and\\s+|\\s+then\\s+|\\s+plus\\s+|\\s+also\\s+")) {
            int count = 0;
            boolean stack = false;
            List<String> q = new ArrayList<>();
            for (String tk : WispTalk.tokens(part)) {
                if (tk.matches("\\d{1,4}x?|x\\d{1,4}")) {
                    count = Integer.parseInt(tk.replaceAll("[^0-9]", ""));
                    continue;
                }
                Integer n = NUM.get(tk);
                if (n != null) {
                    count = n;
                    continue;
                }
                if (tk.equals("a") || tk.equals("an")) {
                    if (count == 0) count = 1;
                    continue;
                }
                if (tk.equals("stack")) {
                    stack = true;
                    continue;
                }
                if (tk.equals("all") || tk.equals("every") || tk.equals("everything")) {
                    count = -1;
                    continue;
                }
                if (tk.length() >= 2 && !FETCH_STOP.contains(tk) && !(tk.length() > 3 && tk.endsWith("s") && FETCH_STOP.contains(tk.substring(0, tk.length() - 1)))) q.add(tk);
            }
            if (stack && count >= 0) count = Math.max(1, count) * 64;
            if (!q.isEmpty()) out.add(new Seg(count, q, null));
        }
        return out;
    }

    /**
     * Gets things for them: a dropped item, or things out of storage of theirs, any number of them in one go ("get 6 diamonds, a nether star and a netherite
     * helmet", "grab my cabbage"), from the ground and their storage within {@code Wisp.REACH} blocks. Nothing here needs a rest: it is only fetching what they
     * already have, so it is as fast as it can fly and no more. "Collect", "grab the drops" (or no name at all) sweeps up everything lying near them.
     * A name is matched against the registry and display names ({@link WispItems}), so it works for any modded item. It will not touch storage that is not
     * theirs or has not been looted. {@code follow}: this was not asked as a fetch (a later "and 2 iron ingots"), so say nothing if nothing matches.
     */
    private static List<String> fetch(ServerLevel level, ServerPlayer p, Wisp w, String text, Memory m, boolean follow) {
        if (w.busy() && w.sweeping() && !follow) w.halt();                   // only waiting for drops: this job comes first
        if (w.busy()) return follow ? null : L(any(w.getRandom(), new String[]{"One job at a time. I'm still on the last one.", "Hold on, I'm still on the last one.", "Almost done with this one. Then yours."}));
        List<String> all = WispTalk.tokens(text);
        boolean generic = false, that = false, sustained = false;
        for (String t : all) {
            generic |= GENERIC.contains(t) || (t.length() > 3 && t.endsWith("s") && GENERIC.contains(t.substring(0, t.length() - 1)));
            that |= t.equals("that") || t.equals("this") || t.equals("it");
            sustained |= t.equals("while") || t.equals("keep") || t.equals("gather") || t.equals("sweep") || t.equals("everything");
        }
        List<Seg> segs = segments(text);
        if (restocking(text)) {                                              // "restock my torches": up to a full stack of them, not a fixed number
            int before = segs.size();
            segs = restockSegs(level, p, segs);
            if (segs.isEmpty() && before > 0) return L("You're already stocked up on that.");
        }
        List<ItemEntity> ground = new ArrayList<>(level.getEntitiesOfClass(ItemEntity.class, p.getBoundingBox().inflate(Wisp.REACH), it -> it.isAlive() && it.tickCount > 5 && !it.getItem().isEmpty()));

        if (segs.isEmpty()) {                                               // nothing named: it works out for itself what they mean
            if (follow) return null;
            if (ground.isEmpty()) return L("Nothing on the ground within " + Wisp.REACH + " blocks.", "Tell me what to get out of your chests: 'get my sword'.");
            if (that && !generic) {                                          // "that": the one they are facing, else the nearest
                Vec3 look = p.getLookAngle(), eye = p.getEyePosition();
                ItemEntity best = null;
                double bestScore = -2;
                for (ItemEntity it : ground) {
                    Vec3 to = it.position().subtract(eye);
                    double dist = Math.max(1, to.length()), score = (look.dot(to.scale(1 / dist)) > 0.93 ? 1 : 0) - dist / 100.0;
                    if (score > bestScore) {
                        bestScore = score;
                        best = it;
                    }
                }
                w.errand(List.of(new Wisp.Stop(null, best.getUUID(), s -> true, -1, false)));
                return L(any(w.getRandom(), new String[]{"On it.", "Got it.", "Fetching."}));
            }
            w.gather(s -> !s.isEmpty() && !WispJunk.is(p, s), 20 * 60 * 5, 100000);               // the drops, all of them but junk, until they say stop or have no room
            return L(any(w.getRandom(), new String[]{"On it. Sweeping up the drops.", "Collecting everything.", "Got it. I'll gather them up.", "Right, rounding them up."}));
        }

        if (segs.size() == 1 && sustained && segs.get(0).count <= 0) {      // "help me pick up gem dust for a while"
            var want = WispItems.matcher(segs.get(0).q);
            boolean any = false;
            for (ItemEntity it : ground) any |= want.test(it.getItem());
            if (any) {
                w.gather(want, 20 * 60 * 5, 100000);
                return L("Alright. I'll bring you " + String.join(" ", segs.get(0).q) + " for a bit.");
            }
        }
        return plan(level, p, w, segs, m, ground, follow);
    }

    /** Works out where each thing is (ground first, then their storage, nearest first), settles what was meant, and sends the Wisp. */
    private static List<String> plan(ServerLevel level, ServerPlayer p, Wisp w, List<Seg> segs, Memory m, List<ItemEntity> ground, boolean follow) {
        var owned = WispItems.owned(level, p, Wisp.REACH);
        List<Wisp.Stop> stops = new ArrayList<>();
        List<String> got = new ArrayList<>(), missing = new ArrayList<>(), short_ = new ArrayList<>();
        for (int si = 0; si < segs.size() && si < 8; si++) {
            Seg sg = segs.get(si);
            java.util.function.Predicate<ItemStack> want = sg.exact() != null ? s -> s.getItem() == sg.exact() : WispItems.matcher(sg.q());
            Map<Item, List<ItemEntity>> onGround = new HashMap<>();
            for (ItemEntity it : ground) if (want.test(it.getItem())) onGround.computeIfAbsent(it.getItem().getItem(), k -> new ArrayList<>()).add(it);
            var held = WispItems.scan(owned, p, want);
            Set<Item> cand = new HashSet<>(onGround.keySet());
            cand.addAll(held.keySet());
            String named = String.join(" ", sg.q());
            if (cand.isEmpty()) {
                missing.add(named);
                continue;
            }
            Item item;
            if (sg.exact() != null) item = sg.exact();
            else {
                int best = Integer.MAX_VALUE;
                List<Item> top = new ArrayList<>();
                for (Item c : cand) {
                    int x = WispItems.extra(c, sg.q());
                    if (x < best) {
                        best = x;
                        top.clear();
                    }
                    if (x == best) top.add(c);
                }
                if (top.size() > 1 && m.pendTries >= 2) {                   // it has asked twice and still cannot tell (a mishearing, most likely): it stops asking
                    m.pendTries = 0;
                    return L("I keep getting that wrong. Name the exact item, or ask me again from the start.");
                }
                if (top.size() > 1) {                                       // several things answer to it: ask
                    m.pendTries++;
                    top.sort((a, b) -> WispItems.name(a).compareTo(WispItems.name(b)));
                    List<String> names = new ArrayList<>();
                    for (Item c : top.subList(0, Math.min(3, top.size()))) names.add(WispItems.name(c));
                    m.pend = new Pending(segs, si, new ArrayList<>(top.subList(0, Math.min(3, top.size()))), level.getGameTime() + 20 * 40);
                    return L("Which " + named + "? I see " + String.join(", ", names) + (top.size() > 3 ? " and more" : "") + ".", "Say which (or 'first', 'both'), and I'll get it.");
                }
                item = top.get(0);
            }
            List<ItemEntity> g = new ArrayList<>(onGround.getOrDefault(item, List.of()));
            g.sort((a, b) -> Double.compare(a.distanceToSqr(p), b.distanceToSqr(p)));
            List<WispItems.Held> h = held.getOrDefault(item, List.of());
            int have = 0;
            for (ItemEntity e : g) have += e.getItem().getCount();
            for (var x : h) have += x.count();
            int need = sg.count() == 0 ? Math.min(have, item.getMaxStackSize()) : sg.count() < 0 ? have : sg.count();
            need = Math.min(need, 512);
            int left = Math.min(need, have);
            java.util.function.Predicate<ItemStack> exact = s -> s.getItem() == item;
            for (ItemEntity e : g) {
                if (left <= 0) break;
                int n = Math.min(left, e.getItem().getCount());
                stops.add(new Wisp.Stop(null, e.getUUID(), exact, n, false));
                left -= n;
            }
            for (var x : h) {
                if (left <= 0) break;
                int n = Math.min(left, x.count());
                stops.add(new Wisp.Stop(x.pos(), null, exact, n, false));
                left -= n;
            }
            int taking = Math.min(need, have);
            got.add(taking + "x " + WispItems.name(item));
            if (taking < need && sg.count() > 0) short_.add(WispItems.name(item) + ": found " + taking + " of " + need);
        }
        if (stops.isEmpty()) {
            if (follow) return null;
            return L("I can't find any " + String.join(", ", missing) + " on the ground or in your chests nearby.");
        }
        WispStash.startFetch(p);                                             // what this brings is what "put it back" returns
        w.errand(stops);
        List<String> out = L(got.size() <= 3 ? "On it: " + joinNice(got) + "." : "On it. " + got.size() + " different things.");
        List<String> problems = new ArrayList<>();
        if (!missing.isEmpty()) problems.add("Couldn't find any " + String.join(", ", missing) + ".");
        problems.addAll(short_);
        if (!problems.isEmpty()) out.add(String.join(" ", problems));
        return out;
    }

    private static String joinNice(List<String> l) {
        return l.size() < 2 ? String.join("", l) : String.join(", ", l.subList(0, l.size() - 1)) + " and " + l.get(l.size() - 1);
    }

    /** They answered "which one?": by name, by position ("the first"), or "both". Null if it was not an answer after all. */
    private static List<String> resolve(ServerLevel level, ServerPlayer p, Wisp w, Memory m, String text) {
        Pending pd = m.pend;
        m.pend = null;
        if (pd == null || w.busy()) return null;
        List<String> toks = WispTalk.tokens(text);
        List<Item> picked = new ArrayList<>();
        for (String t : toks) {
            int i = switch (t) {
                case "first", "1st" -> 0;
                case "second", "2nd" -> 1;
                case "third", "3rd" -> 2;
                case "last" -> pd.options().size() - 1;
                default -> -1;
            };
            if (i >= 0 && i < pd.options().size() && !picked.contains(pd.options().get(i))) picked.add(pd.options().get(i));
            if (t.equals("both") || t.equals("all") || t.equals("each") || t.equals("every")) picked.addAll(pd.options());
        }
        List<Seg> segs = new ArrayList<>(pd.segs());
        Seg old = segs.get(pd.idx());
        if (!picked.isEmpty()) {
            segs.remove(pd.idx());
            int at = pd.idx();
            for (Item it : new java.util.LinkedHashSet<>(picked)) segs.add(at++, new Seg(old.count(), old.q(), it));
        } else {
            List<String> q = new ArrayList<>(old.q());
            for (String t : toks) if (t.length() >= 2 && !FETCH_STOP.contains(t) && !q.contains(t) && !NUM.containsKey(t) && !t.matches("\\d+")) q.add(t);
            if (q.size() == old.q().size()) return null;                    // nothing new in it
            segs.set(pd.idx(), new Seg(old.count(), q, null));
        }
        List<ItemEntity> ground = new ArrayList<>(level.getEntitiesOfClass(ItemEntity.class, p.getBoundingBox().inflate(Wisp.REACH), it -> it.isAlive() && it.tickCount > 5 && !it.getItem().isEmpty()));
        return plan(level, p, w, segs, m, ground, false);
    }

    // ---------------------------------------------------------------- listening in

    private record Overheard(Set<String> words, String[] lines) {}

    private static final List<Overheard> OVERHEARD = new ArrayList<>();

    private static void hears(String words, String... lines) {
        OVERHEARD.add(new Overheard(new HashSet<>(java.util.Arrays.asList(words.split(" "))), lines));
    }

    static {
        hears("lol lmao haha hehe lmfao kek rofl lolol hahaha", "Heh. What's funny? ...I was listening. Mostly.", "Was that a joke? I'm laughing. Internally.", "Ha. I'd laugh too, but it comes out as 'bing'.");
        hears("rip oof ugh f", "Rest in pieces.", "Ouch. That sounded personal.", "Sorry. Want me to say something comforting? ...Whoops.");
        hears("creeper creepers", "Did someone say creeper?! ...Please say they didn't.", "Don't say it. They can hear it.");
        hears("diamond diamonds", "Diamonds? Where? ...I'm not jealous. Much.", "Shiny. I'm shinier, but fine.");
        hears("wtf bruh damn ffs argh cmon bro", "Rough one, huh?", "Breathe. Everything's fine. Mostly.", "I'd help, but I'm just a light. A very sympathetic light.");
        hears("gg nice pog poggers clutch yay woo sheesh lets", "Ooh, nice.", "Well done! I'm proud. I think.", "Look at you go.");
        hears("lag laggy", "Not me. ...Probably not me.", "It's not lag, it's ghosts.");
        hears("nether", "The Nether? Take something fireproof. Me? I'm already cyan.", "Hot. Don't dig down. I mean it.");
        hears("helvar", "Shh! Not so loud. He listens for his name.", "Don't say his name. He might be listening. ...He's not here, right?");
        hears("hungry starving food eat", "Eat something. I'd offer, but I can't hold things. Not even a spoon.", "That stomach noise? Not me.");
        hears("boss", "A boss? I'll hover near the exit. Supportively.", "Good luck. I'll be the glowing thing at the back.");
        hears("lost stuck", "Lost? Ask me 'where am I'. I only sound smug when I know.", "Stuck? Ask me about a village, or your bed. I'm good with directions. Sort of.");
        hears("bored boring", "Bored? Ask me for a joke. I have jokes. Allegedly funny ones.", "Bored? Wanna hear a fun fact? I'm mostly glow.");
        hears("sleep tired bed night", "Sleep sounds good. I'll keep watch. Hovering.", "Beds are brilliant. I never get one.");
        hears("rider horse horseman knight", "The Rider? Keep moving. Never stand still, and don't run in a straight line.", "If it points a glaive at you, that's a brand. Break its guard.", "Soul Rider: hit it from the side. The front is armour and spite.");
        hears("pale ash", "The Pale Rider? Helvar's worst. It comes when his heat on you is very high. Larger, harder, and it sends more hounds.", "Pale Rider: it tears more with everything, roars sooner, and the world goes dark when it's sent. It lifts again; don't panic.", "When the ash falls, get to open ground and pick your line. Never stand still.");
        hears("absorption gapple gapples golden", "Golden hearts don't last near the Rider. He burns them off.", "Gapples? Fine, but not near him. He takes the gold right back.");
        hears("totem totems", "Keep a totem in your off hand. He drinks souls, not totems. ...I think.", "A totem? Smart. Pop it, and run.");
        hears("armor armour netherite", "Armour doesn't stop what he does. He takes health, not hits.", "Nice kit. It won't help against a soul-drinker, but it looks nice.");
        hears("died dead dying death", "Ouch. Ask me where your things are. I'll point.", "I saw. I was hovering. Supportively.");
        hears("lava", "Lava! Don't. Please. I can't carry anything out.", "Obsidian is a friend. Lava is not.");
        hears("villager villagers trade trading", "Villagers hum at me. I hum back. Quietly.", "Trading? Keep them safe. His host loves a village.");
        hears("raid raiders pillager pillagers", "A raid? Stand in a doorway. Bring friends. Or me. I'm not much of either.");
        hears("wither warden dragon", "Big, loud, and lethal. I'll hover at the back, glowing in encouragement.");
        hears("enchant enchanting enchanted", "Ooh. Enchanted. I'd sparkle too if I knew how.", "Enchanted gear? Fancy. Mind the anvil.");
        hears("brb afk", "I'll hold the fort. Floating over it.", "Go. I'll keep watch. Glowing at the dark.");
        hears("gn goodnight", "Sleep well. I'll hover.", "Night night. I'll keep the creepers company.");
        hears("pickaxe mining mine digging", "Mining! Take torches. Don't dig straight down. Or up.", "Careful what's behind that wall. Or don't. I'm just a light.");
        hears("farm farming crops wheat", "Farming! Peaceful. Suspiciously peaceful.", "Crops are great. They never talk back.");
        hears("fishing fish", "Fishing is just waiting with extra steps.", "Catch anything? Besides my attention.");
        hears("zombie zombies skeleton skeletons spider spiders", "Mobs? Keep your back to a wall. Or a friend. Or me. I'm not much of a wall.", "I'd say 'be careful', but you already know.");
        hears("ghast ghasts blaze blazes piglin piglins", "Nether crowd. Keep moving. Never stand still in the Nether.", "Piglins like gold. Ghasts like you, apparently. Not in a good way.");
        hears("storm thunder lightning", "Thunder! Stay low, or at least stay under something.", "Lightning is just the sky yelling. Ignore it. Don't ignore it.");
        hears("lava", "Lava! Don't. Please. I can't carry anything out.");
        hears("sword axe armor", "Gear up. I'll help from behind, being useless.");
        hears("hurt dying low health", "Hold on, hold on. Do you need me? Say 'wisp, heal me'. Or just stay alive, I'll notice.");
        hears("thanks thx ty thank", "You're welcome! ...Was that for me? Either way.");
        hears("wow omg whoa", "Wow indeed. What did I miss?", "Whoa. I was looking the other way. Tell me.");
        hears("lets go letsgo", "Lead on. I'll float behind. Supportively.", "Right behind you. Slightly above.");
    }

    /** It is out and has heard something that was not said to it: now and then, it chips in. */
    public static void overhear(ServerPlayer p, String text) {
        if (!CineConfig.WISP.get() || p.isSpectator() || !p.isAlive() || !(p.level() instanceof ServerLevel level)) return;
        Wisps.Mood mood = Wisps.mood(p);
        if (mood == Wisps.Mood.QUIET || mood == Wisps.Mood.OFF || WispBrain.paused(p, WispBrain.CHATTER, level.getGameTime())) return;
        Wisp w = Wisps.existing(level, p);
        if (w == null || w.busy() || w.brief() || !w.idleQuiet() || w.leaving() || w.tickCount < Wisp.RISE + 20) return;
        Memory m = MEM.computeIfAbsent(p.getUUID(), k -> new Memory());
        long now = level.getGameTime();
        if (now - m.at < 20 * 4) return;
        List<String> toks = WispTalk.tokens(text);
        if (toks.isEmpty() || toks.size() > 16) return;
        // what it can tell they want, said to nobody: a need first, then a question it can answer, a thanks for what it just did, a shout
        Intent implied = implied(toks, text, w, p, now);
        if (implied != null) {
            m.overheardAt = now;
            if (implied == Intent.HELLO) {                                          // it already did what was needed
                m.at = now;
                return;
            }
            if (implied == Intent.THANKS || implied == Intent.ALERT) {
                m.at = now;
                Wisps.engage(w, p, true);
                w.reply(implied == Intent.THANKS ? L(any(level.random, THX)) : WispGifts.aid(level, p, w));
            } else hear(p, text, true);
            return;
        }
        if (now - m.overheardAt < 20 * 40) return;
        for (Overheard o : OVERHEARD)
            for (String t : toks)
                if (o.words().contains(t)) {
                    if (level.random.nextInt(10) < (mood == Wisps.Mood.FOND ? 5 : 3)) {
                        m.overheardAt = now;
                        w.tell(any(level.random, o.lines()), false);
                        w.stay(20 * 20);
                    }
                    return;
                }
    }

    /** Words for a need ("it's so dark", "I can't breathe"), and the favour that answers each. */
    private static final String[][] NEEDS = {
            {"lantern", "i cant see", "its so dark", "its too dark", "so dark in here", "cant see anything", "dark in here", "its pitch black"},
            {"breathe", "i cant breathe", "im drowning", "running out of air", "out of air"},
            {"mend", "im hurt", "i need healing", "i need a heal", "im bleeding"},
            {"cure", "im poisoned", "i feel sick", "i got poisoned", "im withering", "i have wither"}};
    private static final Set<String> QUESTION_WORDS = Set.of("what", "whats", "where", "wheres", "when", "whens", "how", "hows", "is", "am", "do", "did", "which", "any", "who");
    private static final Set<Intent> ANSWERABLE = EnumSet.of(Intent.TIME, Intent.WEATHER, Intent.WHEREAMI, Intent.GRAVE, Intent.HOME, Intent.STATS, Intent.HEAT, Intent.THREATS, Intent.TALLY);

    /**
     * Something said to nobody that the Wisp can act on. THANKS (it did something for them lately), ALERT (a shouted cry for help), HELP-ish needs, and a plain question it
     * can answer (what time is it, where did I die): it hears these and acts, so they do not have to say its name. Null if nothing in it is for the Wisp.
     */
    private static Intent implied(List<String> toks, String text, Wisp w, ServerPlayer p, long now) {
        for (String[] n : NEEDS)
            for (int i = 1; i < n.length; i++)
                if (WispTalk.contains(toks, n[i])) {
                    WispGifts.Gift g = WispGifts.Gift.valueOf(n[0].toUpperCase());
                    if (!WispBrain.paused(p, WispBrain.AID, now) && WispGifts.ready(p, g, now) && !w.busy()) {
                        WispGifts.give((ServerLevel) p.level(), p, w, g);
                        return Intent.HELLO;                                       // acted: nothing more to say (the favour speaks)
                    }
                    return null;
                }
        Parse parse = WispTalk.parse(text);
        if (parse.intent() == Intent.THANKS && parse.score() >= 2 && WispBrain.actedRecently(p, now)) return Intent.THANKS;
        if (WispTalk.shouted(text) && parse.intent() == Intent.ALERT) return Intent.ALERT;
        boolean question = text.contains("?") || QUESTION_WORDS.contains(toks.get(0));
        // a question asked of nobody is only taken for the Wisp's when there is nobody else it could have been asked of
        if (question && toks.size() <= 9 && parse.score() >= 2 && ANSWERABLE.contains(parse.intent()) && ((ServerLevel) p.level()).players().size() <= 1) return parse.intent();
        return null;
    }

    private static Entity lookedAt(ServerPlayer p, double range) {
        Vec3 eye = p.getEyePosition(), end = eye.add(p.getLookAngle().scale(range));
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(p.level(), p, eye, end, p.getBoundingBox().expandTowards(p.getLookAngle().scale(range)).inflate(1.0),
                e -> !e.isSpectator() && e.isPickable() && !(e instanceof Wisp));
        return hit == null ? null : hit.getEntity();
    }

    /** A mob's name; the translation may be missing on a server, then it is made out of the registry name. */
    static String nameOf(EntityType<?> t) {
        String s = t.getDescription().getString();
        if (s.startsWith("entity.")) {
            var key = ForgeRegistries.ENTITY_TYPES.getKey(t);
            String path = key == null ? s : key.getPath();
            StringBuilder b = new StringBuilder();
            for (String w : path.split("_")) b.append(b.length() > 0 ? " " : "").append(w.isEmpty() ? w : Character.toUpperCase(w.charAt(0)) + w.substring(1));
            return b.toString();
        }
        return s;
    }

    /** What they are looking at: what it is and whether it is his (with what it does), or the block. */
    private static List<String> whatIsThat(ServerLevel level, ServerPlayer p) {
        Entity e = lookedAt(p, 48);
        if (e instanceof ItemEntity it) return L("A " + it.getItem().getHoverName().getString() + " on the ground.");
        if (e instanceof ServerPlayer o) return L("That's " + o.getName().getString() + ". A person. Not one of his.");
        if (e != null) {
            String name = nameOf(e.getType());
            List<String> out = new ArrayList<>();
            if (e instanceof Mob m && m.getPersistentData().contains(Units.KIND)) {
                String topic = switch (m.getPersistentData().getString(Units.KIND)) {
                    case "standard", "bearer" -> "standard";
                    case "binder", "clerk", "drummer", "beast" -> m.getPersistentData().getString(Units.KIND);
                    default -> "";
                };
                out.add("One of his: " + name + ".");
                if (LORE.containsKey(topic)) out.add(LORE.get(topic)[0][0]);
                return out;
            }
            String mood = e instanceof Enemy ? "Hostile." : e instanceof LivingEntity ? "Not hostile, by the look of it." : "";
            String hurt = "";
            if (e instanceof LivingEntity l && l.getHealth() < l.getMaxHealth() * 0.5F) hurt = " Hurt.";
            return L("A " + name + ". " + mood + hurt);
        }
        Vec3 eye = p.getEyePosition();
        BlockHitResult hit = level.clip(new ClipContext(eye, eye.add(p.getLookAngle().scale(48)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        if (hit.getType() == HitResult.Type.BLOCK) return L(level.getBlockState(hit.getBlockPos()).getBlock().getName().getString() + ", about " + Math.round(eye.distanceTo(hit.getLocation())) + " blocks off.");
        return L("I don't see anything in particular. Look at it and ask again.");
    }

    /** Makes the mob they are looking at glow for a few seconds (shows through walls, to everyone). */
    private static List<String> ping(ServerLevel level, ServerPlayer p) {
        Entity e = lookedAt(p, 48);
        if (!(e instanceof LivingEntity l) || e instanceof ServerPlayer) return L(variant(level.random, "Look at a mob and ask again.", "Point yourself at something alive and ask again.", "I need you to look at it first."));
        CompoundTag d = p.getPersistentData();
        long now = level.getGameTime();
        if (now < d.getLong("GroidWispPing")) return L("Not so fast. Give me " + Math.max(1, (d.getLong("GroidWispPing") - now + 19) / 20) + " seconds.");
        d.putLong("GroidWispPing", now + Math.round(20 * 25 * WispFeelings.cooldownFactor(p, now)));
        if (WispBosses.bossLike(l)) return L(variant(level.random, "That one's far too strong for me to light up. I'd rather not poke it.", "Bosses are out of my league. I won't mark that one.", "Not that. It'd notice me. Ask me about something smaller."));
        if (WispBrain.paused(p, WispBrain.HIGHLIGHT, now)) return L("I'm not highlighting right now. Say 'start highlighting again' if you want it.");
        if (l.distanceTo(p) > WispBosses.RANGE) return L("Too far for me to light up. Get closer.");
        WispBosses.highlight(p, l, 20 * 12);
        return L(variant(level.random, "Marked.", "Lit up.", "Got it, glowing.", "There. Everyone can see it now."));
    }

    private static final Set<String> MOB_STOP = Set.of("is", "are", "there", "a", "an", "any", "the", "near", "nearby", "me", "around", "here", "do", "you", "see", "can", "spot", "close", "by", "of",
            "some", "anything", "anyone", "anybody", "mob", "monster", "thing", "out", "at", "have", "has", "in", "this", "area", "place", "i", "wisp", "my", "to", "go", "yet", "still", "right", "now");

    /** Is there one of these near them: yes or no, and roughly how many. Never where. */
    private static List<String> mobCheck(ServerLevel level, ServerPlayer p, String text) {
        List<String> q = new ArrayList<>();
        for (String t : WispTalk.tokens(text)) if (!MOB_STOP.contains(t)) q.add(t);
        if (q.isEmpty()) return L("Anything in particular? 'Is there a creeper near me?'");
        Set<EntityType<?>> exact = new HashSet<>(), loose = new HashSet<>();
        for (var e : ForgeRegistries.ENTITY_TYPES.getEntries()) {
            EntityType<?> t = e.getValue();
            if (t == EntityType.PLAYER || t == EntityType.ITEM || t == com.groid.cinematics.lore.helvar.army.HostEntities.WISP.get()) continue;
            String[] words = e.getKey().location().getPath().split("_");
            boolean all = true;
            for (String w : q) {
                boolean hit = false;
                for (String x : words) hit |= WispTalk.same(w, x) || (w.length() >= 4 && x.startsWith(w));
                all &= hit;
            }
            if (!all) continue;
            loose.add(t);
            if (words.length == q.size()) exact.add(t);
        }
        Set<EntityType<?>> types = exact.isEmpty() ? loose : exact;
        if (types.isEmpty()) return L("I don't know anything called '" + String.join(" ", q) + "'.");
        int n = level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(48), l -> l != p && l.isAlive() && types.contains(l.getType())).size();
        String what = types.size() == 1 ? nameOf(types.iterator().next()) : String.join(" ", q);
        RandomSource rr = level.random;
        if (n == 0) return L(String.format(variant(rr, "No. No %s within 48 blocks.", "Nothing. No %s that I can feel.", "Not a single %s near you. Enjoy it."), what.toLowerCase()));
        return L(n == 1 ? variant(rr, "Yes. One.", "Just the one.", "One. Don't look now.") : n <= 4 ? variant(rr, "Yes. A few.", "A handful.", "Yes. Several, close together.") : variant(rr, "Yes. Plenty.", "Loads. Don't count them.", "Yes. A lot. A lot a lot."));
    }

    // ---------------------------------------------------------------- what it knows of Helvar

    /** The topics it only opens up on for someone it has warmed to; everything else it will tell anyone who asks (a companion that hoards the useful things is no use). */
    private static final Set<String> TRUSTED = Set.of("helvar");

    /** Whether they are friend enough for the things it keeps to itself. */
    private static boolean trusts(ServerPlayer p, long now) {
        return WispFeelings.tier(p, now).ordinal() <= WispFeelings.Tier.FRIENDLY.ordinal();
    }

    private static final Map<String, String[][]> LORE = new HashMap<>();

    private static void lore(String topic, String[] first, String... more) {
        LORE.put(topic, new String[][]{first, more});
    }

    static {
        lore("standard", new String[]{"The Standard-Bearer decides a host. Kill him on the march and it breaks, soul by soul.", "Let him live four minutes and he plants the standard: a camp."},
                "Find the one with the banner and the horn. Everyone else is just furniture.");
        lore("binder", new String[]{"A Binder reads a Summoner Scroll and echoes stand up around it.", "Strike it while it reads and the scroll tears. Watch its grasp: a danger zone under your feet."},
                "They stand at the back of a host, with the Clerk. Archers are in front of them.");
        lore("clerk", new String[]{"The Clerk keeps his ledger. Its soul thread writes you in: break line of sight and it snaps.", "Three entries and you're sentenced. Kill it and your name is struck out."},
                "Die to his soul-drinking and you're ENTERED: a copy of you walks. Strike the copy down to be free.");
        lore("drummer", new String[]{"The Dirge Drummer's beats quicken the host, and every war-beat ends in a volley of arrows.", "Kill him and the host falters."},
                "He stands behind the line with the archers. Get to him early.");
        lore("beast", new String[]{"The Withered Beast slams the ground in a ring. Stay out of the ring, and hit it after the slam."},
                "It's slow on its feet. Keep moving round it, don't trade blows.");
        lore("rider", new String[]{"A Soul Rider hunts one player: you. It comes once his heat on you reaches %d, at night, or any time in the Nether.",
                        "It never loses you. Past 110 blocks it rides the soul road. Fell the horse, then mind the knight."},
                "Its lances and its grave wave are drawn on the ground first. Move before they close. It doesn't start in a base, but it will walk into one.");
        lore("pale", new String[]{"The Pale Rider is what Helvar sends when his heat on you is past %p. A Soul Rider, but larger and paler, and it tears more with everything.",
                        "The sky goes dark with ash and the ground shakes when it's sent. The dark lifts again. It brings more hounds, and it's frenzied sooner."},
                "Fell the horse, then the knight. The knight is pale too. Same rules: hit from the side, break the brand, never stand still.");
        lore("envoy", new String[]{"An envoy is a rogue soul raised for you: at night, if you carry summoner scrolls (held ones count four times).", "Cut its echoes down to break its ward. Then it's open for a few seconds: hit hard."},
                "It blinks. Nothing out-runs it. Don't stand on its seal.");
        lore("clone", new String[]{"Killed by his soul-drinking, you're entered in his ledger. A copy of you, in your gear, hunts you.", "Strike the copy down and you're free: Regeneration and Resistance, and a little XP for whoever did it."},
                "He also reads names in battle. Your soul first, in a big host any name in the book.");
        lore("camp", new String[]{"A camp is a planted Standard with War Banners round it. The ground goes wrong under it.", "Tear down every banner first: the Standard is warded till then. Don't fight on his ground."},
                "Left alone it grows: another banner, a bigger garrison. Past strength three it sends hosts at villages.");
        lore("host", new String[]{"His host musters about 220 blocks off and marches on the nearest village, or on you.", "Go for the Standard-Bearer. The rest follow him down. Each one you break draws more of his attention."},
                "Tiers: legionaries and zombies, then a Drummer and cavalry, then Charred Knights, then revenants and mutants.");
        lore("tithe", new String[]{"Anything that dies near a camp feeds it: the Standard heals, the banners harden, the garrison grows."},
                "Take the banners first, and fight off its ground.");
        lore("hound", new String[]{"Soul Hounds run you down and pounce: put your back to a wall. Their bite is cold.", "Some nights, rarely, there's the Fetching: the world goes dark and hounds are loosed until dawn, or until enough are slain."},
                "A Soul Rider sends two ahead of itself when it's far off.");
        lore("brand", new String[]{"Bearers and envoys keep a piece of your max health with each blow: the Soul-Drawn.", "Kill what holds it and you get it back. Get 100 blocks away and it lifts."},
                "Milk won't cure it.");
        lore("helvar", new String[]{"Helvar was a Builder-era knight who wanted false life, and took it.", "Every undead thing is a wound in the cycle, and the ledger is how he counts them."},
                "I'd keep your name out of it. Mine isn't in it.");
    }

    private static List<String> lore(ServerLevel level, ServerPlayer p, String topic, int stage) {
        String[][] e = LORE.get(topic);
        if (e == null) return L("I don't have much on that.");
        List<String> src = new ArrayList<>();
        if (stage == 0) src.add(e[0][0]);
        else {
            for (int i = 1; i < e[0].length; i++) src.add(e[0][i]);
            src.addAll(List.of(e[1]));
        }
        List<String> out = new ArrayList<>();
        for (String s : src) out.add((s.contains("%d") ? String.format(s, Math.max(1, CineConfig.RIDER_MIN_HEAT.get())) : s).replace("%p", String.valueOf(Math.max(CineConfig.RIDER_MIN_HEAT.get() + 1, CineConfig.PALE_MIN_HEAT.get()))));
        if (stage == 0 && topic.equals("hound") && Fetching.active(level.getServer())) out.add(0, "It's happening now. Walls. Light.");
        if (stage == 0 && topic.equals("rider") && SoulRiders.active(level, p) != null) out.add(0, "And one is hunting you right now.");
        return out;
    }

    private static List<String> more(ServerLevel level, ServerPlayer p, Memory m) {
        // "list them", after a count: the whole list goes to their chat, the bubble only holds a few lines
        if (m.last == Intent.BOSSCOUNT) return WispProgress.list(p, m.lastText);
        if (m.last == Intent.PROGRESS) return WispProgress.next(p);                 // another hint about what's left, the same as asking again
        if (m.last == Intent.LORE && m.stage == 0 && LORE.containsKey(m.slot)) {
            if (!trusts(p, level.getGameTime())) return L(WispLines.say(p, "lore_distrust"));       // the deeper telling is for a friend, not an acquaintance
            m.stage = 1;
            return lore(level, p, m.slot, 1);
        }
        if (m.last == Intent.LOCATE || m.last == Intent.MOBCHECK || m.last == Intent.THREATS) return L("That's all I can feel. Ask again in a bit; it changes.");
        return L("That's about all I've got on that. Ask me something else?");
    }

    private static List<String> unknown(Parse parse, Memory m, ServerLevel level, ServerPlayer p, Wisp w, String text) {
        // "and 2 iron ingots too": a few words after a fetch go on with it
        if (m.last == Intent.FETCH && level.getGameTime() - m.lastAt < 20 * 90) {
            List<String> more = fetch(level, p, w, text, m, true);
            if (more != null) return more;
        }
        WispUnknownLog.add(text);
        m.lost++;
        if (parse.guess() != null && m.guessTries < 2 && !WispLearn.refused(text, parse.guess())) {                       // a guess it asked about twice and did not hear a yes or no to is dropped
            m.guessTries++;
            m.guess = parse.guess();
            m.guessText = text;
            m.guessUntil = level.getGameTime() + 20 * 40;
            String like = m.guessLike.isEmpty() ? label(parse.guess()) : m.guessLike;
            m.guessLike = "";
            return L("Did you mean '" + like + "'? Say yes and I'll do it.");
        }
        return L(any(w.getRandom(), lostSays(m.lost)));                       // the ladder below: honest about being lost, and never the silent treatment
    }

    /**
     * What it says when nothing they type lands: the first few say so plainly and point at {@code help}, and after that it stays in the conversation --
     * asking again, joking about the run, admitting it has nothing -- changing flavour as the run goes on (cycling), never going quiet on them.
     * Pure, so the CLI can pin it ({@code WispMind --lost}).
     */
    static String[] lostSays(int lost) {
        if (lost >= 4) return LOST[(lost - 4) % LOST.length];
        if (lost == 3) return new String[]{"I can't make that out. I'll wait until I can. 'Wisp, help' lists what I know."};
        if (lost == 2) return new String[]{"I'm just a wisp; I know a few things. 'Wisp, help' lists them."};
        return new String[]{"Not sure what you mean. 'Wisp, help' lists what I know.", "Hm? I didn't catch that. Try 'wisp, help'.", "I'm just a light. Say it differently?"};
    }

    /** The later rungs of the ladder above (lost 4+): one flavour per rung, a few lines each to pick from, cycling for as long as it goes on. */
    private static final String[][] LOST = {
            {"Still lost. Say it another way: I'm a light, not a mind reader.",
             "That one didn't land either. What is it you're actually after?",
             "Ask me 'help' and I'll list the edges of what I know."},
            {"You're testing me, and I respect that, but the confusion is genuine.",
             "That's a new one. Stranger questions exist, but they're mostly mine.",
             "This is the bit where you find out what I do when I'm stumped: this."},
            {"I've got nothing for that. Smaller words, or different ones?",
             "No idea. I'd rather ask than pretend. Say it again for me?",
             "That's past my light. What were you hoping I'd say?"},
            {"Alright, you've thoroughly lost me now. Hello. I'm a wisp. I know about nine things.",
             "I'm going to assume the keyboard is winning. Say 'help' when it stops.",
             "Still nothing. My pride is intact. My vocabulary isn't."}
    };

    private static String label(Intent i) {
        return switch (i) {
            case HEAT -> "heat";
            case GRAVE -> "where is my grave";
            case HOME -> "where is my bed";
            case MOBCHECK -> "is there a creeper near me";
            case FETCH -> "fetch that";
            case COME -> "come back";
            case THREATS -> "is it safe";
            case TIME -> "what time is it";
            case WEATHER -> "weather";
            case HELP -> "help";
            case JOKE -> "tell me a joke";
            case STAY -> "stay";
            case WHATISTHAT -> "what is that";
            case LOCATE -> "where is the nearest village";
            default -> i.name().toLowerCase().replace('_', ' ');
        };
    }

    /**
     * CLI test for the thank-you window, pure timings: {@code --thanks file} — lines of {@code WANT<TAB>jobAge<TAB>autoAge}, ages in seconds ("-" = none),
     * WANT = JOB (a thanks for work it did counts), AUTO (for help it gave unasked), NOTHING (too late: it cannot think what for).
     */
    public static void main(String[] args) throws java.io.IOException {
        if (args.length == 2 && args[0].equals("--lost")) {
            int n = 0, bad = 0;
            java.util.Set<String> all = new java.util.LinkedHashSet<>();
            for (String line : java.nio.file.Files.readAllLines(java.nio.file.Path.of(args[1]))) {
                if (line.startsWith("#") || line.isBlank()) continue;
                String[] c = line.split("\t");
                if (c.length < 3) continue;
                int lost = Integer.parseInt(c[1].trim()), min = Integer.parseInt(c[2].trim());
                String[] pool = lostSays(lost);
                boolean ok = pool.length >= min;
                for (String s : pool) {
                    ok &= !s.isBlank() && s.length() <= 160;
                    all.add(s);
                }
                ok &= pool != lostSays(lost + 1);                            // the next lost changes the flavour: no same rung twice running (4+ cycles LOST)
                n++;
                if (!ok) bad++;
                System.out.println((ok ? "  ok   " : "  BAD  ") + String.format("lost=%-3d pool=%d e.g. %s", lost, pool.length, pool[0]));
            }
            System.out.println((n - bad) + " of " + n + " rungs of the lost ladder right (it never goes quiet; " + all.size() + " lines in all)");
            return;
        }
        if (args.length == 2 && args[0].equals("--thanks")) {
            int n = 0, bad = 0;
            for (String line : java.nio.file.Files.readAllLines(java.nio.file.Path.of(args[1]))) {
                if (line.startsWith("#") || line.isBlank()) continue;
                String[] c = line.split("\t");
                if (c.length < 3) continue;
                long now = 1_000_000;
                long job = c[1].equals("-") ? -100000 : now - (long) (Double.parseDouble(c[1]) * 20);
                long auto = c[2].equals("-") ? -100000 : now - (long) (Double.parseDouble(c[2]) * 20);
                String got = thanksCountsAuto(now, auto) ? "AUTO" : thanksCountsJob(now, job) ? "JOB" : "NOTHING";
                boolean ok = got.equals(c[0]);
                n++;
                if (!ok) bad++;
                System.out.println((ok ? "  ok   " : "  BAD  ") + String.format("%-8s job=%-6s auto=%-6s -> %s", c[0], c[1], c[2], got) + (ok ? "" : "   (got " + got + ")"));
            }
            System.out.println((n - bad) + " of " + n + " thanks timed right (a thanks counts within " + (THANKS_HOLD / 20) + " s)");
            return;
        }
        for (String a : args) System.out.println(a + "  ->  " + (thanksCountsAuto(0, Long.parseLong(a)) ? "AUTO" : "JOB"));
    }
}
