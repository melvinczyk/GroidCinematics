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
            FOUGHT = "GroidWispBattleFought", CALLED = "GroidWispBattleCalled", ATE = "GroidWispBattleAte", BANTER = "GroidWispBattleBanter";
    /** How far off a hostile can be and still count as a threat. */
    private static final double RANGE = 24;
    /** A hostile this close counts even before it has noticed them. */
    private static final double NEAR = 12;
    /** Quiet after a real fight before it relaxes (ticks). */
    private static final int RELAX = 20 * 12;
    /** Quiet after it went ready on its own with nothing to fight (ticks). */
    private static final int READY_QUIET = 20 * 60;
    /** How often it calls out the nearest threat (ticks). */
    private static final int CALL_EVERY = 20 * 5;
    /** How often, mid-fight, it says something that is not a threat call (ticks). */
    private static final int BANTER_EVERY = 20 * 24;
    /** Told to stand down: how long before it may take the initiative again. */
    private static final long STAND_DOWN = 20L * 60 * 5;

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
    }

    /** Turn it off; {@code holdFor} > 0 keeps it from taking the initiative again for that long (ticks). */
    static void stand(ServerPlayer p, long now, long holdFor) {
        CompoundTag d = p.getPersistentData();
        d.putBoolean(ON, false);
        if (holdFor > 0) d.putLong(HOLD, now + holdFor);
    }

    /** The nearest hostile that is after them (or simply close and hostile), or null. */
    private static LivingEntity nearest(ServerLevel level, ServerPlayer p) {
        LivingEntity best = null;
        double bestD = Double.MAX_VALUE;
        for (Mob m : level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(RANGE),
                m -> m.isAlive() && !m.isRemoved() && (m.getTarget() == p || m instanceof Enemy && m.distanceToSqr(p) <= NEAR * NEAR))) {
            double d = m.distanceToSqr(p);
            if (d < bestD) {
                bestD = d;
                best = m;
            }
        }
        return best;
    }

    /** Once a second, per player: decide whether it is in battle, and if so, do the job. */
    static void tick(ServerLevel level, ServerPlayer p) {
        long now = level.getGameTime();
        CompoundTag d = p.getPersistentData();
        boolean wasOn = d.getBoolean(ON);
        LivingEntity threat = nearest(level, p);
        boolean fighting = threat != null || WispFights.inFight(p, now);
        if (fighting) {
            d.putLong(LAST, now);
            if (wasOn) d.putBoolean(FOUGHT, true);
        }
        boolean want;
        if (fighting && !p.isCreative() && now >= d.getLong(HOLD)) {
            want = true;
        } else if (wasOn) {
            long quiet = now - d.getLong(LAST);
            want = quiet < (d.getBoolean(FOUGHT) ? RELAX : READY_QUIET);
        } else {
            want = false;
        }
        Wisp w = Wisps.existing(level, p);
        if (want) {
            boolean fresh = !wasOn;
            if (fresh) engage(p, now);
            if (w == null) w = Wisps.summonQuick(level, p);                       // it comes out for this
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
            w.setBattle(false);                                                  // belt and braces after a relog
        }
    }

    private static void say(Wisp w, ServerPlayer p, String id) {
        String line = WispLines.say(p, id);
        if (line != null) w.tell(line, false);
    }

    /** While it is in battle: mark the nearest, call out now and then, spend aid, and nag about food. */
    private static void duty(ServerLevel level, ServerPlayer p, Wisp w, LivingEntity threat, long now) {
        CompoundTag d = p.getPersistentData();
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
        if (now - d.getLong(CALLED) < CALL_EVERY) return;
        if (threat == null) return;
        d.putLong(CALLED, now);
        int count = 0;
        for (Mob m : level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(RANGE), m -> m.isAlive() && m instanceof Enemy && m.getTarget() == p)) count++;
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
