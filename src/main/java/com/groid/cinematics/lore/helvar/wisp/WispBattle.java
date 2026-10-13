package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Battle mode ("wisp battlemode", "ready for battle", "escort mode", "guard mode"): the Wisp stops being a lantern and becomes a lookout. It goes
 * serious on its own when something is hunting its player, or when asked; it keeps a threat marked, says where the nearest one is, spends its aid the
 * moment they are hurting, nags about food, and turns itself off again once the quiet has held for a while or when told to stand down.
 * <p>
 * The state is on the player ({@code GroidWispBattle*}, so it survives a restart); the look is on the Wisp ({@link Wisp#inBattle()}).
 */
final class WispBattle {
    private static final String ON = "GroidWispBattleOn", HOLD = "GroidWispBattleHold", LAST = "GroidWispBattleLast",
            FOUGHT = "GroidWispBattleFought", CALLED = "GroidWispBattleCalled", ATE = "GroidWispBattleAte", BANTER = "GroidWispBattleBanter",
            FOE = "GroidWispBattleFoe", FOECOUNT = "GroidWispBattleFoeCount",
            AUTO = "GroidWispBattleAuto", ASKAT = "GroidWispBattleAskAt", AUTOPEND = "GroidWispBattleAutoAsk", AUTOPENDAT = "GroidWispBattleAutoAskAt";
    /** How far off a hostile can be and still count as a threat. */
    private static final double RANGE = 24;
    /** A hostile this close counts even before it has noticed them. */
    private static final double NEAR = 12;
    /** Quiet after a real fight before it relaxes (ticks). */
    private static final int RELAX = 20 * 12;
    /** Quiet after it went ready on its own with nothing to fight (ticks). */
    private static final int READY_QUIET = 20 * 60;
    /** The least gap between two calls (so a flickering threat is not a stutter), and how often it repeats itself when nothing has changed (ticks). */
    private static final int CALL_MIN = 20, CALL_REMIND = 20 * 20;
    /** How often, mid-fight, it says something that is not a threat call (ticks). */
    private static final int BANTER_EVERY = 20 * 24;
    /** Told to stand down: how long before it may take the initiative again. */
    private static final long STAND_DOWN = 20L * 60 * 5;
    /** A swarm: this many hostiles inside a 10x10 footprint (and a little above and below) around them. */
    private static final double SWARM_HALF = 5, SWARM_VERT = 5;
    private static final int SWARM_MIN = 8;
    /** A boss or miniboss this close, with them already trading blows, is reason enough on its own. */
    private static final double BOSS_NEAR = 24;
    /** How often it may ask whether auto battle mode should come back, how long a "yes" or "no" to that counts, and how soon it may first ask after being switched off (ticks). */
    private static final long ASK_GAP = 20L * 180, ASK_WINDOW = 20L * 120, ASK_FIRST = 20L * 30;

    private WispBattle() {}

    static boolean on(ServerPlayer p) {
        return p.getPersistentData().getBoolean(ON);
    }

    /** Turn it on now (and lift any stand-down). */
    static void engage(ServerPlayer p, long now) {
        CompoundTag d = p.getPersistentData();
        d.putBoolean(ON, true);
        d.putLong(HOLD, 0);
        d.putLong(LAST, now);
        d.putBoolean(FOUGHT, false);
        d.putLong(CALLED, 0);
        d.putLong(ATE, 0);
        d.putLong(BANTER, now);
        d.putString(FOE, "");
        d.putInt(FOECOUNT, 0);
    }

    /** Turn it off; {@code holdFor} > 0 keeps it from taking the initiative again for that long (ticks). */
    static void stand(ServerPlayer p, long now, long holdFor) {
        CompoundTag d = p.getPersistentData();
        d.putBoolean(ON, false);
        d.putString(FOE, "");
        if (holdFor > 0) d.putLong(HOLD, now + holdFor);
    }

    /** The nearest hostile that is after them (or simply close and hostile), or null. */
    private static LivingEntity nearest(ServerLevel level, ServerPlayer p) {
        LivingEntity best = null;
        double bestD = Double.MAX_VALUE;
        for (Mob m : level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(RANGE),
                m -> m.isAlive() && !m.isDeadOrDying() && !m.isRemoved() && (m.getTarget() == p || m instanceof Enemy && m.distanceToSqr(p) <= NEAR * NEAR))) {
            double d = m.distanceToSqr(p);
            if (d < bestD) {
                bestD = d;
                best = m;
            }
        }
        return best;
    }

    /** Is it allowed to take battle mode up on its own? On unless the player turned that off. */
    static boolean auto(ServerPlayer p) {
        CompoundTag d = p.getPersistentData();
        return !d.contains(AUTO) || d.getBoolean(AUTO);
    }

    /** Enemy mobs in the 10x10 (and a little above and below) around them. */
    private static int hostiles(ServerLevel level, ServerPlayer p) {
        return level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(SWARM_HALF, SWARM_VERT, SWARM_HALF),
                m -> m.isAlive() && !m.isDeadOrDying() && !m.isRemoved() && m instanceof Enemy).size();
    }

    /** A boss or miniboss nearby, by the pack's own tags. */
    private static boolean bossNear(ServerLevel level, ServerPlayer p) {
        return !level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(BOSS_NEAR),
                e -> e.isAlive() && !e.isDeadOrDying() && WispBosses.bossLike(e)).isEmpty();
    }

    /**
     * Once a second, per player: decide whether it is in battle, and if so, do the job. On its own it only ever takes battle mode up when the player is
     * already <em>in</em> it -- trading blows with something (a hit landed or taken) -- and it is a real fight: a swarm (a good few hostiles packed
     * around them) or a boss/miniboss close by. A crowd stood quietly nearby, or one zombie that clipped them, is not enough. Once on it stays while the
     * fight lasts -- blows still traded, the swarm still there, the boss still alive -- and stands down soon after the odds thin out or they walk away,
     * not merely because something hostile is somewhere nearby. A battle mode they asked for by hand is theirs to keep until the quiet holds. They can
     * also switch the automatic part off: then it is a lantern unless called, and it only asks now and then, mid-fight, whether they want it back.
     */
    static void tick(ServerLevel level, ServerPlayer p) {
        long now = level.getGameTime();
        CompoundTag d = p.getPersistentData();
        boolean wasOn = d.getBoolean(ON);
        LivingEntity threat = nearest(level, p);
        boolean engaged = WispFights.inFight(p, now);                          // they have traded blows with something, not merely stood near it
        boolean crowd = hostiles(level, p) >= SWARM_MIN;                       // a real swarm on them, blows or not
        boolean boss = bossNear(level, p);                                     // a boss or miniboss close by
        boolean trigger = engaged && (crowd || boss) && !p.isCreative() && now >= d.getLong(HOLD);
        // what keeps the war face on once it is on: still trading blows, still a swarm, still a boss. One mob loitering, or walking away from the fight,
        // is not enough -- it stands down soon after the odds thin out (or they leave), not merely because something hostile is somewhere nearby.
        boolean sustain = engaged || crowd || boss;
        if (sustain) {
            d.putLong(LAST, now);
            if (wasOn) d.putBoolean(FOUGHT, true);
        }
        boolean want;
        if (wasOn) {
            long quiet = now - d.getLong(LAST);
            want = quiet < (d.getBoolean(FOUGHT) ? RELAX : READY_QUIET) || trigger;     // stays while the quiet holds; a fresh trigger re-latches
        } else {
            want = trigger && auto(p);                                         // on its own only if they left that on
        }
        Wisp w = Wisps.existing(level, p);
        if (want) {
            boolean fresh = !wasOn;
            if (fresh) engage(p, now);
            if (d.getBoolean(AUTOPEND)) d.remove(AUTOPEND);                    // it is in it now: the question answers itself
            if (w == null) w = Wisps.summonQuick(level, p);                    // it comes out for this
            if (w == null) return;
            w.setBattle(true);
            if (fresh) say(w, p, "battle_engage");
            duty(level, p, w, threat, now);
        } else if (wasOn) {
            boolean fought = d.getBoolean(FOUGHT);
            stand(p, now, 0);
            if (w != null) {
                w.setBattle(false);
                say(w, p, fought ? "battle_relax" : "battle_quiet");
            }
        } else if (w != null && w.inBattle()) {
            w.setBattle(false);                                                // belt and braces after a relog
        } else {
            maybeAsk(level, p, w, now, trigger);                               // auto is off: if this is the sort of fight it would take up, offer
        }
    }

    /** Auto battle mode is off, but this is the sort of fight it would normally take up: it asks now and then, and a "yes" turns it back on. */
    private static void maybeAsk(ServerLevel level, ServerPlayer p, Wisp w, long now, boolean worth) {
        if (w == null || auto(p) || !worth) return;
        CompoundTag d = p.getPersistentData();
        if (now - d.getLong(ASKAT) < ASK_GAP) return;
        d.putLong(ASKAT, now);
        d.putBoolean(AUTOPEND, true);
        d.putLong(AUTOPENDAT, now);
        String line = WispLines.say(p, "battle_auto_ask");
        if (line != null) w.tell(line, false);
    }

    /** A "yes" or "no" while it was asking whether auto battle mode may come back. Null if it was not asking, or too late. */
    static List<String> answerOffer(ServerLevel level, ServerPlayer p, boolean yes) {
        CompoundTag d = p.getPersistentData();
        if (!d.getBoolean(AUTOPEND)) return null;
        d.remove(AUTOPEND);
        if (level.getGameTime() - d.getLong(AUTOPENDAT) > ASK_WINDOW) return null;     // asked a while ago: not this
        if (yes) {
            d.putBoolean(AUTO, true);
            return L(WispLines.say(p, "battle_auto_on"));
        }
        d.putLong(ASKAT, level.getGameTime());                                        // they said no: leave it be a good while longer
        return L(WispLines.say(p, "battle_auto_no"));
    }

    private static void say(Wisp w, ServerPlayer p, String id) {
        String line = WispLines.say(p, id);
        if (line != null) w.tell(line, false);
    }

    /** While it is in battle: mark the nearest, call out now and then, spend aid, and nag about food. */
    private static void duty(ServerLevel level, ServerPlayer p, Wisp w, LivingEntity threat, long now) {
        CompoundTag d = p.getPersistentData();
        WispSave.check(level, p, w);                                           // if they are about to go down, the totem goes to the off hand first
        if (threat != null) WispBosses.highlight(p, threat, 20 * 8);
        double frac = p.getHealth() / p.getMaxHealth();
        if (frac < 0.6) WispGifts.autoAid(level, p, w);
        if (p.getFoodData().getFoodLevel() <= 5 && now - d.getLong(ATE) > 20L * 45) {
            d.putLong(ATE, now);
            say(w, p, "battle_eat");
        }
        if (now - d.getLong(BANTER) > BANTER_EVERY) {                          // something that is not a threat call
            d.putLong(BANTER, now);
            String line = WispLines.say(p, frac < 0.5 ? "battle_hurt" : "battle_banter");
            if (line != null) w.tell(line, false);
        }
        if (threat == null) return;
        int count = 0;
        for (Mob m : level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(RANGE), m -> m.isAlive() && !m.isDeadOrDying() && m instanceof Enemy && m.getTarget() == p)) count++;
        // say where it is when that changes (a new nearest one, or more or fewer after them), and only now and then when nothing has;
        // a mob in its death throes is not the nearest anything, and the same one called out for a minute is not news
        boolean changed = !threat.getUUID().toString().equals(d.getString(FOE)) || count != d.getInt(FOECOUNT);
        if (now - d.getLong(CALLED) < (changed ? CALL_MIN : CALL_REMIND)) return;
        d.putLong(CALLED, now);
        d.putString(FOE, threat.getUUID().toString());
        d.putInt(FOECOUNT, count);
        String name = WispMind.nameOf(threat.getType());
        String line = WispLines.say(p, "battle_threat", "mob", name, "count", String.valueOf(Math.max(1, count)), "side", side(p, threat));
        if (line != null) w.tell(line, false);
    }

    /** Which way the threat lies, from where they are looking. */
    private static String side(ServerPlayer p, LivingEntity e) {
        Vec3 v = e.position().subtract(p.position()), look = p.getLookAngle();
        double len = Math.max(0.01, Math.hypot(v.x, v.z)), dot = (look.x * v.x + look.z * v.z) / (len * Math.max(0.01, Math.hypot(look.x, look.z))), cross = look.x * v.z - look.z * v.x;
        return dot > 0.5 ? "ahead" : dot < -0.5 ? "behind" : cross < 0 ? "left" : "right";
    }

    private static final List<String> OFF_LEAD = List.of("off", "end", "cancel", "disable", "exit", "quit", "stop", "cease");
    private static final List<String> ON_LEAD = List.of("on", "enable", "start", "resume", "again", "back", "reactivate", "yes", "true");
    private static final List<String> EXPLAIN = List.of("what", "how", "why", "when", "where", "who", "which", "explain", "tell", "does", "do", "can", "should", "will", "would", "could");
    private static final List<String> ASK = List.of("is", "are", "am", "status", "check");

    /** "wisp battlemode", "battle mode off", "am I in battlemode?": turn it on, off, answer the question, or say how it stands. */
    static List<String> answer(ServerLevel level, ServerPlayer p, Wisp w, String text) {
        long now = level.getGameTime();
        String low = text.toLowerCase(java.util.Locale.ROOT);
        List<String> toks = WispTalk.tokens(text);
        boolean ready = low.contains("ready for battle") || low.contains("battle stations") || low.contains("battle ready") || low.contains("combat ready");
        boolean off = false, how = false, ask = low.contains("?");
        for (String t : toks) {
            off |= OFF_LEAD.contains(t);
            how |= EXPLAIN.contains(t);
            ask |= ASK.contains(t);
        }
        boolean autoAsk = low.contains("auto") || low.contains("automatic") || low.contains("on your own") || low.contains("by yourself") || low.contains("by itself");
        if (!ready && autoAsk) {                                                   // "stop auto battle mode", "turn auto battle mode back on"
            boolean stop = off || low.contains("never");
            boolean start = low.contains("turn on") || low.contains("back on") || low.contains("on again");
            for (String t : toks) start |= ON_LEAD.contains(t);
            CompoundTag d = p.getPersistentData();
            if ((how || ask) && !stop && !start) {                                 // "is auto battle mode on?"
                return L(WispLines.say(p, auto(p) ? "battle_auto_status_on" : "battle_auto_status_off"));
            }
            if (stop) {
                d.putBoolean(AUTO, false);
                d.remove(AUTOPEND);
                d.putLong(ASKAT, now - ASK_GAP + ASK_FIRST);                       // not straight away: give them half a minute before it may ask
                if (on(p)) stand(p, now, 0);                                       // and stand down now: it is a lantern until told otherwise
                if (w != null) w.setBattle(false);
                return L(WispLines.say(p, "battle_auto_off"));
            }
            d.putBoolean(AUTO, true);
            d.remove(AUTOPEND);
            return L(WispLines.say(p, "battle_auto_on"));
        }
        if (!ready && off && !how) {                                               // "battlemode off", "turn off battle mode"
            boolean was = on(p);
            stand(p, now, STAND_DOWN);
            if (w != null) w.setBattle(false);
            return L(was ? WispLines.say(p, "battle_off") : WispLines.say(p, "battle_off_already"));
        }
        if (!ready && (how || low.contains("?"))) {                                // "what is battle mode", "how do i use it"
            String qa = WispQA.answer(text, WispLines.temper(p), 0.8);
            if (qa != null) return L(qa.replace("{me}", WispRecall.call(p)));
        }
        if (!ready && ask) {                                                       // "is battlemode on", "battle status"
            boolean is = on(p);
            LivingEntity threat = nearest(level, p);
            String line = WispLines.say(p, is ? "battle_status_on" : "battle_status_off");
            if (!is && threat != null) line = WispLines.say(p, "battle_status_near");
            return L(line);
        }
        boolean was = on(p);                                                       // "battlemode", "ready for battle", "protect me"
        engage(p, now);
        if (w != null) {
            w.setBattle(true);
            if (!was) w.emote(Wisp.NOD);
        }
        return L(WispLines.say(p, was ? "battle_on_again" : "battle_on"));
    }

    private static List<String> L(String line) {
        List<String> out = new ArrayList<>();
        if (line != null) out.add(line);
        return out;
    }

    /** For "/wisp" status lines elsewhere: a short word on whether it is in battle mode. */
    static String brief(ServerPlayer p) {
        return on(p) ? "on" : "off";
    }
}
