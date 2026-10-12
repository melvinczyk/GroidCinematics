package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;

/**
 * The slow part of how the Wisp feels: manners and treats, and what it hears about other players. All of it moves regard a little at a time, so a
 * Wisp's warmth or coldness is something that builds over an evening, not a switch. Lines are in {@code wisp_lines_heart.txt}.
 * <ul>
 * <li><b>Thanks.</b> After work they asked for, it would like a thanks, but not every time: how many asks may go unthanked depends on how it feels
 * ({@link #need}). Neutral, every third may be thanked; a little fond or a little cold, every second; cold, every time; and done with them, every time
 * plus a sorry for the missing ones. Short of that, regard slips a point and it says so, in its own words for how it feels.</li>
 * <li><b>Treats.</b> Every asked-for job adds to what it is owed. After a while it hints; after a long while it grumbles ("I feel like I deserve a
 * cookie") and each further job costs half a point. A treat clears it; one given before it hinted means more.</li>
 * <li><b>Gossip.</b> When two wisps meet, each tells the other how it feels about its player, and each takes a little of that in: what a wisp thinks
 * of other players ({@link #rapport}) is what their wisps have said of them. It shows in what it says when they come near and when asked about them.</li>
 * </ul>
 */
final class WispHeart {
    private WispHeart() {}

    private static final String RUN = "GroidWispThanksRunW", TASKS = "GroidWispTreatOwedW", HINT_AT = "GroidWispTreatHintAt", RAPPORT = "GroidWispRapport";

    /** How it feels about them, in seven steps (the tiers split once more around neutral). */
    enum Band {
        VPOS, POS, SPOS, NEUTRAL, SNEG, NEG, VNEG;

        String key() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    static Band band(ServerPlayer p, long now) {
        double r = WispFeelings.regard(p, now);
        return r >= 76 ? Band.VPOS : r >= 50 ? Band.POS : r >= 26 ? Band.SPOS : r >= -25 ? Band.NEUTRAL : r >= -50 ? Band.SNEG : r >= -75 ? Band.NEG : Band.VNEG;
    }

    /** How many asked-for jobs in a row may go without a thanks before it minds: neutral 3, a little either way or fond 2, cold 1. */
    static int need(Band b) {
        return switch (b) {
            case NEUTRAL -> 3;
            case VPOS, POS, SPOS, SNEG -> 2;
            case NEG, VNEG -> 1;
        };
    }

    // ---------------------------------------------------------------- thanks

    /** They thanked it for work they asked for. Its reply, in its own words for how it feels. */
    static String thanked(ServerPlayer p, long now, boolean wantsSorry) {
        p.getPersistentData().putDouble(RUN, 0);
        Band b = band(p, now);
        if (wantsSorry && b == Band.VNEG) return WispLines.say(p, "thanks_wants_sorry");
        return WispLines.say(p, "thanks_" + b.key());
    }

    /** They thanked it for something it did on its own. */
    static String thankedAuto(ServerPlayer p) {
        p.getPersistentData().putDouble(RUN, 0);
        return WispLines.say(p, "thanks_auto");
    }

    /** They thanked it with nothing owing: no work asked for, no help given. It cannot think what for. */
    static String thankedNothing(ServerPlayer p) {
        String line = WispLines.say(p, "thanks_nothing");
        return line != null ? line : "Thanks. For what, exactly? I haven't done anything.";
    }

    /**
     * An asked-for job ended with no thanks. Counted; once the run reaches {@link #need} it minds: regard slips (a point, more when it is already cold)
     * and it says something. Null when it lets it go. {@code sorry} is set when it now wants an apology too.
     */
    static String unthanked(ServerPlayer p, long now, double weight, boolean[] sorry) {
        CompoundTag d = p.getPersistentData();
        Band b = band(p, now);
        double run = d.getDouble(RUN) + weight;
        if (run < need(b) - 1e-6) {
            d.putDouble(RUN, run);
            return null;
        }
        d.putDouble(RUN, 0);
        WispFeelings.add(p, b == Band.VNEG ? -1.5 : b == Band.NEG ? -1.2 : -1, now);
        sorry[0] = b == Band.VNEG;
        return WispLines.say(p, "nothanks_" + b.key());
    }

    // ---------------------------------------------------------------- treats

    /** Jobs before it hints at a treat, and before it grumbles and starts to mind. */
    static final int HINT = 10, GRUMBLE = 18;

    /** How much a request weighs, for thanks and treats: a real job (fetch, put away, heal me, deliver) 1; looking something up for them 0.5; a plain question 0.25. */
    static double weight(com.groid.cinematics.lore.helvar.wisp.WispTalk.Intent in) {
        return switch (in) {
            case FETCH, STASH, SORT, PUTBACK, GIVE_TO, GIFT, ALERT, WAYPOINT_GO, TIMER, PHOTO, COLOR, TRICK -> 1.0;
            case FIND, CHESTLOOK, LOCATE, RECIPE, HOME, GRAVE, KNOW, PING -> 0.5;
            default -> 0.25;                                                      // "is there a creeper", "what time is it": an answer, not a favour
        };
    }

    /** An asked-for job was done: what it is owed grows by its weight. A hint or a grumble to add to its answer, now and then, or null. */
    static String worked(ServerPlayer p, long now, double weight) {
        CompoundTag d = p.getPersistentData();
        double owed = d.getDouble(TASKS) + weight;
        d.putDouble(TASKS, owed);
        int n = (int) owed;
        if (n < HINT) return null;
        if (n >= GRUMBLE) WispFeelings.add(p, -0.5, now);                     // past due: each job without a treat wears on it a little
        boolean hinted = now - d.getLong(HINT_AT) < 20L * 60 * 4;
        if (hinted || p.getRandom().nextInt(n >= GRUMBLE ? 2 : 4) != 0) return null;
        d.putLong(HINT_AT, now);
        return WispLines.say(p, n >= GRUMBLE ? "treat_hint_hard" : "treat_hint_soft");
    }

    /** A treat was accepted. True if it came before any hint (it means more then); the debt is cleared either way. */
    static boolean treated(ServerPlayer p, long now) {
        CompoundTag d = p.getPersistentData();
        boolean unprompted = d.getDouble(TASKS) < HINT || now - d.getLong(HINT_AT) > 20L * 60 * 30;
        d.putDouble(TASKS, 0);
        d.remove(HINT_AT);
        return unprompted;
    }

    // ---------------------------------------------------------------- gossip

    /** What this player's wisp thinks of another player (-100..100), from what that player's wisp has told it. 0 if it has heard nothing. */
    static double rapport(ServerPlayer p, UUID other) {
        return p.getPersistentData().getCompound(RAPPORT).getDouble(other.toString());
    }

    /** Has this player's wisp heard anything of that one? */
    static boolean heardOf(ServerPlayer p, UUID other) {
        return p.getPersistentData().getCompound(RAPPORT).contains(other.toString());
    }

    /** Moves what it thinks of {@code other} a fraction {@code k} of the way toward {@code toward}. */
    static void shift(ServerPlayer p, UUID other, double toward, double k) {
        CompoundTag d = p.getPersistentData(), all = d.getCompound(RAPPORT);
        double was = all.getDouble(other.toString());
        all.putDouble(other.toString(), Math.max(-100, Math.min(100, was + (toward - was) * k)));
        if (all.size() > 64) all.remove(all.getAllKeys().iterator().next());     // a bounded memory of people
        d.put(RAPPORT, all);
    }

    /** Two wisps met: each tells the other how it feels about its own player, and each takes a little of it in. */
    static void gossip(ServerLevel level, ServerPlayer a, ServerPlayer b) {
        long now = level.getGameTime();
        shift(a, b.getUUID(), WispFeelings.regard(b, now), 0.2);
        shift(b, a.getUUID(), WispFeelings.regard(a, now), 0.2);
    }

    /** What it says when {@code other} is about, from what it has heard of them; null if it has heard nothing worth saying. */
    static String aboutNear(ServerPlayer p, ServerPlayer other) {
        if (!heardOf(p, other.getUUID())) return null;
        double r = rapport(p, other.getUUID());
        String id = r >= 15 ? "gossip_good" : r <= -15 ? "gossip_bad" : "gossip_neutral";
        return WispLines.say(p, id, "name", other.getGameProfile().getName());
    }

    /** Its opinion of {@code other} when asked, if gossip has given it one (else null: the plain opinion). */
    static String opinion(ServerPlayer p, ServerPlayer other) {
        if (!heardOf(p, other.getUUID())) return null;
        double r = rapport(p, other.getUUID());
        if (r > -15 && r < 15) return null;
        return WispLines.say(p, r >= 15 ? "op_rapport_good" : "op_rapport_bad", "name", other.getGameProfile().getName());
    }
}
