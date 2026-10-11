package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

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
        List<ServerPlayer> out = new ArrayList<>();
        List<Wisp> wisps = new ArrayList<>();
        for (ServerPlayer p : players) {
            if (p.level() != level) continue;
            Wisp w = Wisps.existing(level, p);
            if (w != null && !w.brief() && !w.busy() && w.tickCount > Wisp.RISE + 60 && w.idleQuiet() && Wisps.mood(p) != Wisps.Mood.QUIET) {
                out.add(p);
                wisps.add(w);
            }
        }
        for (int i = 0; i < out.size(); i++)
            for (int j = i + 1; j < out.size(); j++) {
                ServerPlayer a = out.get(i), b = out.get(j);
                long k = key(a.getUUID(), b.getUUID());
                if (a.distanceToSqr(b) > 24 * 24 || now < NEXT.getOrDefault(k, 0L)) continue;
                NEXT.put(k, now + 20L * 60 * 6);
                start(level, a, wisps.get(i), b, wisps.get(j));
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

    private static void start(ServerLevel level, ServerPlayer pa, Wisp a, ServerPlayer pb, Wisp b) {
        String[] dyn = pa == pb ? null : level.random.nextInt(3) < 2 ? dynamic(level, pa, a, pb, b) : null;
        String[] script = dyn != null ? dyn : SCRIPTS[level.random.nextInt(SCRIPTS.length)];
        long t = level.getGameTime() + 10;
        for (int i = 0; i < script.length; i++) {
            boolean first = i % 2 == 0;
            Wisp w = first ? a : b;
            String me = (first ? pa : pb).getName().getString(), you = (first ? pb : pa).getName().getString();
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

    /** Test ({@code /groidlore wispbanter}): a second wisp of the same player's, and the two talk. */
    public static boolean test(ServerPlayer p) {
        if (!(p.level() instanceof ServerLevel level)) return false;
        Wisp a = Wisps.existing(level, p), b = Wisps.extra(p);
        if (a == null || b == null) return false;
        start(level, p, a, p, b);
        return true;
    }
}
