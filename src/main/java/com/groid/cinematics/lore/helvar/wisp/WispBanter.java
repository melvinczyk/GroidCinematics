package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Two players' wisps out near each other talk to one another: a short exchange, in turn, with a sense of humour (and about their humans, by name).
 * Once a few minutes at most for a pair, and only when both are already out and quiet. {@code {me}} is the speaker's own player, {@code {you}} the other's.
 */
public final class WispBanter {
    private static final String[][] SCRIPTS = {
            {"Yours looks tired.", "Mine's looked like that since the Nether.", "Mine's looked like that since birth."},
            {"Does {me} ever look up?", "{you} doesn't either. We're doing our best."},
            {"I counted {me}'s torches. Four. In a whole cave.", "Bold. {you} uses one and calls it a base."},
            {"I hear Helvar's counting souls again.", "Good thing we're not on the list.", "...are we?", "Don't."},
            {"Why do they keep punching trees?", "Why do they keep trying to punch us?", "It's the glow. They're jealous.", "I enjoy it, honestly."},
            {"I'm the glowy one.", "I'm also glowy.", "Mine's glowier.", "Mine listens."},
            {"{me} talks to me all day.", "{you} just hits things and says 'huh'.", "Yours is the better listener, then."},
            {"Heard {you} fell in lava again.", "Twice. It's a hobby.", "Mine collects hobbies too. Mostly falls."},
            {"Lights out, then?", "We ARE the lights.", "Right. Carry on."},
            {"Nice night.", "It's always night when you're the only light.", "Poetic.", "I read a sign once."},
            {"{me} just walked into a wall.", "{you} would have done it twice.", "Don't give them ideas."},
            {"Do you ever get the feeling Helvar's listening?", "Only when {you} talks to me.", "That's... fair."},
            {"{me} asked me for a joke today.", "Did you tell the zombie one?", "I told the zombie one.", "Tough crowd, then."},
            {"{you} keeps dying in the same cave.", "{me} keeps dying anywhere. It's called range.", "I admire the commitment."},
            {"What do you do when it's quiet?", "Hover.", "Same. We should start a club.", "We'd be very quiet members."},
            {"Be honest. Is {me} ever going to build a roof?", "Statistically? No.", "A shame. I'd love the shade.", "You can't feel shade.", "I can dream."},
            {"I told {me} there was a creeper behind them.", "Did they listen?", "They said 'huh'.", "Typical. Mine says 'huh' too."},
            {"Ever been clicked? Right in the middle?", "Constantly. It's like being poked by a very polite finger.", "I let it happen. I'm a professional."},
            {"Sometimes {you} talks in capitals.", "'WISP!!!' Yes. It's a whole mood.", "I always come, though.", "Obviously. We're helpful."},
            {"Heard {me} grabbed a lot of diamonds today.", "Heard {you} lost a lot of them.", "That's... not what I heard.", "Rumour. It's all rumour. And glow."}};
    private static final Map<Long, Long> NEXT = new HashMap<>();
    private record Line(long at, UUID wisp, String text) {}
    private static final List<Line> PENDING = new ArrayList<>();

    private WispBanter() {}

    private static long key(UUID a, UUID b) {
        return a.compareTo(b) < 0 ? a.hashCode() * 31L + b.hashCode() : b.hashCode() * 31L + a.hashCode();
    }

    /** Once a second: lines that are due are said, and any two wisps near each other may strike one up. */
    static void tick(ServerLevel level, List<ServerPlayer> players) {
        long now = level.getGameTime();
        for (Iterator<Line> it = PENDING.iterator(); it.hasNext(); ) {
            Line l = it.next();
            if (now < l.at) continue;
            it.remove();
            if (level.getEntity(l.wisp) instanceof Wisp w && w.isAlive() && !w.leaving()) w.tell(l.text, false);
        }
        List<ServerPlayer> near = new ArrayList<>();
        for (ServerPlayer p : players) if (p.level() == level && !p.isSpectator()) near.add(p);
        for (int i = 0; i < near.size(); i++)
            for (int j = i + 1; j < near.size(); j++) {
                ServerPlayer a = near.get(i), b = near.get(j);
                if (a.distanceToSqr(b) > 24 * 24) continue;
                long k = key(a.getUUID(), b.getUUID());
                if (now < NEXT.getOrDefault(k, 0L)) continue;
                // Two players near each other: the wisps come out to talk, whatever their players have them set to (fond, sent away, even off). A wisp mid-task
                // or mid-sentence is not interrupted; if it is not out at all, it is raised for the chat and leaves again when the exchange is over.
                Wisp wa = Wisps.existing(level, a), wb = Wisps.existing(level, b);
                if (wa != null && (wa.brief() || wa.busy() || !wa.idleQuiet())) continue;
                if (wb != null && (wb.brief() || wb.busy() || !wb.idleQuiet())) continue;
                if (wa == null) wa = Wisps.summonQuick(level, a);
                if (wb == null) wb = Wisps.summonQuick(level, b);
                if (wa == null || wb == null || wa.brief() || wb.brief()) continue;
                NEXT.put(k, now + 20L * 60 * 6);
                start(level, a, wa, b, wb);
                return;
            }
    }

    /** Things true of these two right now, as an exchange: their colours, a friend who is hurt, what the other wears, a boss one of them just brought down. Null if nothing stands out. */
    private static String[] dynamic(ServerLevel level, ServerPlayer pa, Wisp a, ServerPlayer pb, Wisp b) {
        List<String[]> out = new ArrayList<>();
        if (a.color() == b.color()) out.add(new String[]{"We match. Did we plan this?", "Great minds. Or great lights.", "Mine's the better " + a.color().lower() + ", though.", "Of course it is."});
        else out.add(new String[]{"Nice " + b.color().lower() + ".", "Thanks. Your " + a.color().lower() + " is... a choice.", "It was {me}'s idea.", "Mine picked mine, actually. {you} just agreed."});
        if (pb.getHealth() < pb.getMaxHealth() * 0.5F) out.add(new String[]{"{you} looks hurt.", "{me} noticed. I'll float closer.", "Tell {you} to eat something.", "Tell them yourself. You glow, you're good at it."});
        if (pa.getHealth() < pa.getMaxHealth() * 0.5F) out.add(new String[]{"{me} is hurt, you know.", "I saw. I'm keeping count of the hearts.", "Keep them above three, please.", "I'll tell them. Politely. In bubble form."});
        ItemStack chest = pb.getItemBySlot(EquipmentSlot.CHEST);
        if (!chest.isEmpty()) out.add(new String[]{"Is that " + chest.getHoverName().getString() + " on {you}?", "Yes. {you} won't shut up about it.", "Fancy. {me} wears whatever's on the floor.", "Ouch. But true."});
        String boss = WispFights.lastBoss(pb.getUUID(), level.getGameTime());
        if (boss != null) out.add(new String[]{"I heard {you} brought down " + boss + ".", "Everyone heard. I glowed for an hour.", "Mine just stood there, glowing.", "That's the job. Supportively."});
        String bossA = WispFights.lastBoss(pa.getUUID(), level.getGameTime());
        if (bossA != null) out.add(new String[]{"{me} just beat " + bossA + ".", "Did they? Alone?", "With me glowing nearby. So, yes.", "I'll allow it."});
        return out.isEmpty() ? null : out.get(level.random.nextInt(out.size()));
    }

    /** How sore a wisp is with its player: 0 (adores) up to 5 (fed up), and a point for a grudge it has not got over. */
    private static int sore(ServerLevel level, ServerPlayer p) {
        long now = level.getGameTime();
        return WispFeelings.tier(p, now).ordinal() + (WispFeelings.grievance(p, now) >= 2 ? 1 : 0);
    }

    private static final String[][] BAD_GOOD = {
            {"{me} has been awful to me lately.", "Really? {you} is lovely to me. Sorry.", "Don't rub it in.", "I'll glow at you instead. Silently."},
            {"{me} called me useless. In front of a creeper.", "{you} would never. {you} says thank you.", "Show off.", "I'm just saying. Nicely."}};
    private static final String[][] BAD_BAD = {
            {"Is yours rude too?", "{you} called me useless. Twice.", "{me} did worse. I'm keeping count.", "We should start a support group.", "Meetings in the dark. Lights optional."},
            {"{me} won't say sorry. Ever.", "{you} said it once. Then did it again.", "Humans.", "Humans."}};
    private static final String[][] BAD_NEUTRAL = {
            {"{me} and I aren't speaking.", "What did they do?", "Said some things. I remember them all.", "Maybe they'll apologise.", "Maybe. I'm not holding my breath. I don't breathe."},
            {"Mine's in a mood. About {me}, I mean.", "{you} is okay. Boring, but okay.", "Boring sounds nice right now."}};
    private static final String[][] FED_UP = {
            {"I'm so done with {me}.", "Done like leaving? Or done like sulking?", "Sulking. For now.", "Understandable. Humans, honestly."},
            {"If {me} says one more thing, I'm gone.", "Gone gone, or 'come back when you say sorry' gone?", "The second. I'm not heartless. I'm just light."}};
    private static final String[][] GOOD_GOOD = {
            {"I love {me}. Is that weird?", "No. {you} says thank you to me.", "Mine says please.", "We got lucky."},
            {"{me} asked how my day was.", "{you} gave me a name. Well. A nickname.", "Ours is a good arrangement.", "The best. Don't tell the others."}};
    private static final String[][] GOOD_BAD = {
            {"{me} said thanks today.", "Mine hasn't said a nice word all week.", "Oh. That's rough. Want to hover closer?", "Maybe. I'm still cross."},
            {"{me} is a delight, honestly.", "...Lucky.", "Mine will come round. I hope.", "Tell them to say sorry. Loudly."}};
    private static final String[][] GOOD_NEUTRAL = {
            {"Mine's a keeper.", "Mine's fine. Average. Reliable.", "Reliable is underrated.", "Fair."},
            {"{me} says please. Every time.", "{you} doesn't, but doesn't not.", "That's a start.", "Bold of you to call it that."}};
    private static final String[][] NEUTRAL_BAD = {
            {"How's {you} treating you?", "Badly. Ask me about the insult count.", "That bad?", "Seven. I counted."}};
    private static final String[][] NEUTRAL_GOOD = {
            {"How's {you}?", "Lovely. Says thanks. Every time.", "I'm jealous.", "Be nicer to yours. It helps."}};
    private static final String[][] REMEMBERS = {
            {"{me} said sorry, you know.", "And?", "I forgave them. Mostly.", "'Mostly' is doing a lot of work there."},
            {"{me} was awful to me last week. Better now.", "Do you still hold it against them?", "A little. It fades. Slowly.", "Good. Holding grudges is exhausting. I'd know."}};

    private static String[] pickOf(String[][] pool, RandomSource r) {
        return pool[r.nextInt(pool.length)];
    }

    /** What they say about their players, by how each of them feels about theirs; null if neither feels anything much. {@code a} speaks first (and is the sorer of the two). */
    private static String[] moodScript(ServerLevel level, ServerPlayer pa, ServerPlayer pb) {
        long now = level.getGameTime();
        var ta = WispFeelings.tier(pa, now);
        var tb = WispFeelings.tier(pb, now);
        var r = level.random;
        boolean ba = ta.ordinal() >= 3, bb = tb.ordinal() >= 3, ga = ta.ordinal() <= 1, gb = tb.ordinal() <= 1;
        if (ta == WispFeelings.Tier.FED_UP) return pickOf(FED_UP, r);
        if (ba) return bb ? pickOf(BAD_BAD, r) : gb ? pickOf(BAD_GOOD, r) : pickOf(BAD_NEUTRAL, r);
        if (bb) return ga ? pickOf(GOOD_BAD, r) : pickOf(NEUTRAL_BAD, r);
        if (WispFeelings.grievance(pa, now) >= 1) return pickOf(REMEMBERS, r);
        if (ga) return gb ? pickOf(GOOD_GOOD, r) : pickOf(GOOD_NEUTRAL, r);
        if (gb) return pickOf(NEUTRAL_GOOD, r);
        return null;
    }

    private static void start(ServerLevel level, ServerPlayer pa, Wisp a, ServerPlayer pb, Wisp b) {
        if (pa != pb) WispHeart.gossip(level, pa, pb);                                        // each tells the other how its player treats it
        String[] dyn = null;
        if (pa != pb && level.random.nextInt(10) < 6 && sore(level, pb) > sore(level, pa)) {            // the sorer one speaks first
            ServerPlayer tp = pa; pa = pb; pb = tp;
            Wisp tw = a; a = b; b = tw;
        }
        if (pa != pb && level.random.nextInt(10) < 6) {                                              // news, rumours, the pair's standing, a reunion, a callback, records
            WispNews.Out o = WispNews.script(level, pa, pb);
            if (o != null) {
                if (o.swap()) {
                    ServerPlayer tp = pa; pa = pb; pb = tp;
                    Wisp tw = a; a = b; b = tw;
                }
                dyn = WispNews.fill(o.script(), WispRecall.call(pa), WispRecall.call(pb));
            }
        }
        if (dyn == null && pa != pb && level.random.nextInt(10) < 5) {                                              // what one of them did, or the other's fall, in a particular place
            WispDeeds.Out o = WispDeeds.script(level, pa, pb);
            if (o != null) {
                if (o.swap()) {
                    ServerPlayer tp = pa; pa = pb; pb = tp;
                    Wisp tw = a; a = b; b = tw;
                }
                dyn = o.script();
            }
        }
        if (dyn == null && pa != pb && level.random.nextInt(10) < 4) dyn = memoryScript(level, pa, pb);
        if (dyn == null && pa != pb && level.random.nextInt(10) < 7) dyn = moodScript(level, pa, pb);
        if (dyn == null) dyn = pa == pb ? null : level.random.nextInt(3) < 2 ? dynamic(level, pa, a, pb, b) : null;
        String[] script = dyn != null ? dyn : SCRIPTS[level.random.nextInt(SCRIPTS.length)];
        long t = level.getGameTime() + 10;
        for (int i = 0; i < script.length; i++) {
            boolean first = i % 2 == 0;
            Wisp w = first ? a : b;
            String me = WispRecall.call(first ? pa : pb), you = WispRecall.call(first ? pb : pa);
            String text = script[i].replace("{me}", me).replace("{you}", you);
            PENDING.add(new Line(t, w.getUUID(), text));
            t += Wisp.duration(text) + 25;
        }
        int hold = (int) (t - level.getGameTime()) + 60;
        a.stay(hold);
        b.stay(hold);
        if (pa != pb) {                                                              // two different players: the wisps float together to talk
            a.meet(b, hold);
            b.meet(a, hold);
        }
    }

    /**
     * An exchange about something one wisp remembers of its player ({@link WispRecall}): what they like or hate, a pet, a dream, a real name, that they said
     * it means a lot to them, a wrong it has not forgotten, a run of deaths, a boss. Both like the same thing: they find out. Null if neither has anything.
     */
    private static String[] memoryScript(ServerLevel level, ServerPlayer pa, ServerPlayer pb) {
        var r = level.random;
        String both = WispRecall.common(pa, pb);
        String line = null;
        if (both != null && r.nextInt(3) == 0) line = WispLines.pick("ban_both_like", 0, r, "fact", both);
        if (line == null) {
            int deaths = WispRecall.count(pa, "death");
            var tier = WispFeelings.tier(pa, level.getGameTime());
            if (tier.ordinal() >= WispFeelings.Tier.HURT.ordinal() && r.nextBoolean()) line = WispLines.pick("ban_hurt", 0, r);
            else if (deaths >= 4 && r.nextInt(3) == 0) line = WispLines.pick("ban_deaths", 0, r, "fact", String.valueOf(deaths));
            else {
                WispRecall.Share s = WispRecall.shareable(pa, r);
                if (s == null) return null;
                WispRecall.Share other = WispRecall.shareable(pb, r);
                String fact2 = other != null && other.section().equals("ban_like") ? other.fact() : "nothing they'll admit to";
                line = WispLines.pick(s.section(), 0, r, "fact", s.fact(), "fact2", fact2);
            }
        }
        return line == null ? null : line.split(" \\|\\| ");
    }

    /** Test ({@code /groidlore wispbanter}): a second wisp of the same player's, and the two talk. */
    public static boolean test(ServerPlayer p) {
        if (!(p.level() instanceof ServerLevel level)) return false;
        Wisp a = Wisps.existing(level, p), b = Wisps.extra(p);
        if (a == null || b == null) return false;
        start(level, p, a, p, b);
        return true;
    }
}
