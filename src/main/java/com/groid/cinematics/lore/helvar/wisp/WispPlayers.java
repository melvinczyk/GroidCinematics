package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** What the Wisp knows of the other players: who is online, who is near, what they are holding and how they are doing. It names them when they are close. */
final class WispPlayers {
    static final double NEAR = 48;

    private WispPlayers() {}

    /** Other players in the same dimension within {@code range}, nearest first. */
    static List<ServerPlayer> near(ServerLevel level, ServerPlayer p, double range) {
        List<ServerPlayer> out = new ArrayList<>();
        for (ServerPlayer o : level.players()) if (o != p && !o.isSpectator() && o.distanceTo(p) <= range) out.add(o);
        out.sort(Comparator.comparingDouble(o -> o.distanceTo(p)));
        return out;
    }

    /** The nearest other player's name, or null if none is close. */
    static String nearest(ServerLevel level, ServerPlayer p) {
        List<ServerPlayer> n = near(level, p, NEAR);
        return n.isEmpty() ? null : n.get(0).getGameProfile().getName();
    }

    private static String clean(String s) {
        return s.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
    }

    /** Every way to name a player: their profile name (with and without trailing digits) and the name they told the Wisp (each word of it). */
    static List<String> aliases(ServerPlayer o) {
        List<String> l = new ArrayList<>();
        String n = clean(o.getGameProfile().getName());
        if (n.length() >= 3) l.add(n);
        String bare = n.replaceAll("\\d+$", "");
        if (bare.length() >= 3 && !bare.equals(n)) l.add(bare);
        String told = WispRecall.told(o);
        if (told != null) for (String w : told.toLowerCase(Locale.ROOT).split("\\s+")) {
            w = clean(w);
            if (w.length() >= 2 && !l.contains(w)) l.add(w);
        }
        return l;
    }

    /** How well a word names this player: 3 exactly, 2 the start of a name, 1 a slip or two off, 0 not at all. Real words ("diamond") only ever match exactly. */
    static int score(ServerPlayer o, String t) {
        int best = 0;
        for (String n : aliases(o)) {
            if (t.equals(n)) return 3;
            if (t.length() < 3 || WispTalk.realWords().contains(t)) continue;
            if (n.startsWith(t)) best = Math.max(best, 2);
            else if (t.length() >= 4 && n.length() >= 4 && Math.abs(n.length() - t.length()) <= 2 && WispTalk.distance(t, n) <= (n.length() >= 7 ? 2 : 1)) best = Math.max(best, 1);
        }
        return best;
    }

    /** The player a sentence names (their name, a start of it, a slip of it, or the name they told the Wisp), other than the speaker. Two equally likely: none. */
    static ServerPlayer named(ServerPlayer p, List<String> toks) {
        ServerPlayer best = null;
        int top = 0;
        boolean tie = false;
        for (ServerPlayer o : p.getServer().getPlayerList().getPlayers()) {
            if (o == p) continue;
            int sc = 0;
            for (String t : toks) sc = Math.max(sc, score(o, t));
            if (sc > top) { top = sc; best = o; tie = false; }
            else if (sc == top && sc > 0) tie = true;
        }
        return tie && top < 3 ? null : best;
    }

    /** Does this word name the speaker themselves ("give nick 32 string" — there is nobody else to hand it to)? */
    static boolean self(ServerPlayer p, String word) {
        String w = clean(word);
        if (w.length() < 2) return false;
        for (String a : aliases(p)) if (a.equals(w)) return true;
        return false;
    }

    private static String dist(ServerPlayer p, ServerPlayer o) {
        return Math.round(o.distanceTo(p) / 5) * 5 + " blocks " + Wisps.compass(p, o.getX(), o.getZ());
    }

    private static String held(ServerPlayer o) {
        ItemStack s = o.getMainHandItem();
        return s.isEmpty() ? null : s.getHoverName().getString();
    }

    /** One short phrase on how another player is: hurt, hunted, what they hold. */
    static String state(ServerPlayer o) {
        List<String> bits = new ArrayList<>();
        float hp = o.getHealth(), max = o.getMaxHealth();
        if (hp * 3 < max) bits.add("badly hurt");
        else if (hp * 3 < max * 2) bits.add("a bit hurt");
        if (o.isOnFire()) bits.add("on fire");
        if (o.isSwimming() || o.isInWater()) bits.add("in the water");
        if (o.isFallFlying()) bits.add("gliding");
        String h = held(o);
        if (h != null) bits.add("holding " + h);
        return String.join(", ", bits);
    }

    /** "Who is around / online" and "where / what is NAME doing": everyone it can tell of. */
    static List<String> report(ServerLevel level, ServerPlayer p, ServerPlayer asked, int temper) {
        List<String> out = new ArrayList<>();
        if (asked != null) {
            String n = asked.getGameProfile().getName();
            if (asked.level() != level) {
                out.add(n + " is in another dimension, " + dimName(asked) + ". I can't feel them from here.");
                return out;
            }
            String st = state(asked);
            out.add(n + " is " + dist(p, asked) + (asked.distanceTo(p) < 12 ? ", right near you" : "") + (st.isEmpty() ? "." : ": " + st + "."));
            if (temper < 0) out.add("Why, do you want to ask them yourself? They have a mouth.");
            return out;
        }
        List<ServerPlayer> near = near(level, p, 96);
        int online = p.getServer().getPlayerList().getPlayerCount() - 1;
        if (online <= 0) return List.of(temper < 0 ? "Just us. I know, riveting." : "Nobody else. Just you and me.");
        if (near.isEmpty()) out.add(online + " other" + (online == 1 ? "" : "s") + " online, none near you.");
        else {
            List<String> bits = new ArrayList<>();
            for (int i = 0; i < Math.min(4, near.size()); i++) {
                ServerPlayer o = near.get(i);
                String st = state(o);
                bits.add(o.getGameProfile().getName() + ", " + dist(p, o) + (st.isEmpty() ? "" : " (" + st + ")"));
            }
            out.add(online + " other" + (online == 1 ? "" : "s") + " online. Near you: " + String.join("; ", bits) + ".");
        }
        return out;
    }

    private static String dimName(ServerPlayer o) {
        String path = o.level().dimension().location().getPath();
        return path.equals("the_nether") ? "the Nether" : path.equals("the_end") ? "the End" : path.equals("overworld") ? "the Overworld" : path;
    }
}
