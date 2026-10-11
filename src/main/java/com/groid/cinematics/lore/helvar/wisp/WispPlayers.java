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

    /** The player a sentence names (a word that is their name, or close to it), other than the speaker. */
    static ServerPlayer named(ServerPlayer p, List<String> toks) {
        for (ServerPlayer o : p.getServer().getPlayerList().getPlayers()) {
            if (o == p) continue;
            String n = o.getGameProfile().getName().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
            if (n.length() < 3) continue;
            for (String t : toks) if (t.length() >= 3 && (t.equals(n) || n.startsWith(t) && t.length() >= 4 || WispTalk.same(t, n))) return o;
        }
        return null;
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
