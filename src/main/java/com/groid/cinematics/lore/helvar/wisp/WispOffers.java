package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

/**
 * A habit a player switched off is not switched off forever by accident. If one has been off for a long while, the Wisp asks (when it is out, nothing is wrong and it is a quiet
 * moment) whether they want it back, and "yes" turns it on; "no" and it will leave them alone about it for a good while longer. It only ever <em>asks</em>: it never turns a
 * habit back on by itself.
 */
final class WispOffers {
    private static final String ASKED = "GroidWispOfferedAt_", PENDING = "GroidWispOffer", PENDING_AT = "GroidWispOfferAt", CHECK = "GroidWispOfferCheck";
    /** Off this long (game ticks: an hour of play) before it asks; and at least this long between asks about the same habit. */
    private static final long AFTER = 20L * 60 * 60, GAP = 20L * 60 * 180, ANSWER = 20L * 60 * 5, SNOOZE = 20L * 60 * 60 * 6;
    private static final String[][] HABITS = {
            {WispBrain.PICKUP, "picking up your drops"}, {WispBrain.AID, "healing you when you're hurt"}, {WispBrain.HIGHLIGHT, "marking mobs for you"},
            {WispBrain.QUIPS, "commenting on fights and crafts"}, {WispBrain.LORE, "dropping lore hints"}, {WispBrain.CHATTER, "idle chatter"}, {WispBrain.WARN, "warning you about danger"}};

    private WispOffers() {}

    /** Every couple of seconds per player; does nothing most of the time. */
    static void tick(ServerLevel level, ServerPlayer p) {
        long now = level.getGameTime();
        CompoundTag d = p.getPersistentData();
        if (now < d.getLong(CHECK)) return;                                                           // once every ten seconds is plenty
        d.putLong(CHECK, now + 200);
        if (p.getHealth() < p.getMaxHealth() * 0.5F || WispFights.inFight(p, now) || WispBattle.on(p)) return;
        if (!d.getString(PENDING).isEmpty() && now - d.getLong(PENDING_AT) < ANSWER) return;           // still waiting for an answer
        for (String[] h : HABITS) {
            if (!WispBrain.paused(p, h[0], now)) continue;
            long since = WispBrain.pausedSince(p, h[0]);
            if (since <= 0) {                                                                         // switched off before it kept the time: count from now
                WispBrain.markPaused(p, h[0], now);
                continue;
            }
            if (now - since < AFTER || now < d.getLong(ASKED + h[0]) + GAP) continue;
            String ask = "By the way, you told me to stop " + h[1] + " a while back. Want me to start again? Say " + WispText.k("yes") + ", or " + WispText.k("no") + " and I'll stop asking for a while.";
            if (!Wisps.remarkAs("offer", p, 0.0, 30, ask)) return;                                    // not a good moment: it tries again
            d.putLong(ASKED + h[0], now);
            d.putString(PENDING, h[0]);
            d.putLong(PENDING_AT, now);
            return;
        }
    }

    /** A "yes" or "no": if it was an answer to an offer, what to say back; otherwise null. */
    static List<String> answer(ServerLevel level, ServerPlayer p, boolean yes) {
        CompoundTag d = p.getPersistentData();
        String h = d.getString(PENDING);
        if (h.isEmpty() || level.getGameTime() - d.getLong(PENDING_AT) > ANSWER) return null;
        d.remove(PENDING);
        String what = h;
        for (String[] x : HABITS) if (x[0].equals(h)) what = x[1];
        if (yes) {
            WispBrain.resume(p, h);
            return List.of("Good. Back to " + what + ".");
        }
        d.putLong(ASKED + h, level.getGameTime() + SNOOZE);
        return List.of("Okay. I'll leave it be. (Say " + WispText.k("start " + what) + " any time.)");
    }
}
