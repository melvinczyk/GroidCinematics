package com.groid.cinematics.added.unnamed;

import com.groid.cinematics.added.unnamed.entity.*;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

/**
 * GROID: our tuning of the Unnamed Monster fights. The originals count {@code DATA_chooseSkill} up each tick they have a target and throw one random
 * skill when it reaches its fire tick, only if the target is in reach at that very tick; out of reach, the chance went by and the next came a whole
 * cycle (5-7 s) later. Meanwhile they stood beside their target, biting with the vanilla melee goal, which plays no animation: "doing nothing".
 * <ul>
 * <li>{@link #tick}: the clock waits at the tick before its fire tick until the target is in reach and no move is playing, so a skill comes the moment it
 * can; once the move has played out ({@link #busy}), the clock goes back to {@link #GAP} ticks before its fire tick: one move after another.</li>
 * <li>{@link #TEMPO}: the skill animations play this much faster, and the delayed hits ({@link UmBoot#queueServerWork}) and the freezes that hold a
 * monster still through its animation ({@link #beat}) shorten with them (tools/port_unnamed.py {@code tune}).</li>
 * <li>{@link #DAMAGE}: what they deal, skills and bites alike, is scaled.</li>
 * </ul>
 */
public final class UmCombat {
    private UmCombat() {}

    public static final double TEMPO = 1.7;   // 0.198: was 1.3 (same as M3hCombat: moves, delayed hits and freezes all derive from it)
    public static final float DAMAGE = 1.0F;   // 0.198: was 1.6; the attributes are now the pack scale (BeastDamage)
    /** Ticks from a move's end to the next one's start. */
    static final int GAP = 8;   // 0.198: was 15; per beast below ({@link #gap})
    /** Ticks after the fire tick before the clock may go back: the move's freeze is on by then. */
    private static final int SETTLE = 4;

    /** Ticks between one move's end and the next, by the beast: fast hunters come again at once, the heavy ones take a breath (a window to hit back). */
    static int gap(Mob m) {
        if (m instanceof ZinogreEntity || m instanceof StygianZinogreEntity || m instanceof GreatGirrosEntity) return 5;
        if (m instanceof AnjanathEntity || m instanceof RathalosEntity || m instanceof GreatJagrasEntity) return 8;
        return 11;   // Barroths, Jyuratodus: charge, rest, charge
    }

    /** A duration in ticks at {@link #TEMPO}. */
    public static int beat(int ticks) {
        return Math.max(1, (int) Math.round(ticks / TEMPO));
    }

    /** Mid-move: every skill freezes its monster with slowness 16 or 30 for as long as its animation plays. */
    public static boolean busy(LivingEntity e) {
        var slow = e.getEffect(MobEffects.MOVEMENT_SLOWDOWN);
        return slow != null && slow.getAmplifier() >= 10;
    }

    /** Before the monster's own tick (its TickUpdate procedure counts the clock up, then fires at {@code fire}). */
    public static void tick(LivingEvent.LivingTickEvent event) {
        LivingEntity e = event.getEntity();
        if (e.level().isClientSide() || !(e instanceof Mob m) || m.getTarget() == null) return;
        if (e instanceof AnjanathEntity) clock(m, AnjanathEntity.DATA_chooseSkill, 35, 100, 8, AnjanathEntity.DATA_midSkill);
        else if (e instanceof BarrothEntity) clock(m, BarrothEntity.DATA_chooseSkill, 75, 135, 6);
        else if (e instanceof JadeBarrothEntity) clock(m, JadeBarrothEntity.DATA_chooseSkill, 75, 135, 7);
        else if (e instanceof GreatGirrosEntity) clock(m, GreatGirrosEntity.DATA_chooseSkill, 35, 125, 12);
        else if (e instanceof GreatJagrasEntity) clock(m, GreatJagrasEntity.DATA_chooseSkill, 35, 125, 6);
        else if (e instanceof JyuratodusEntity) clock(m, JyuratodusEntity.DATA_chooseSkill, 75, 135, 8);
        else if (e instanceof RathalosEntity) clock(m, RathalosEntity.DATA_chooseSkill, 75, 135, 64);
        else if (e instanceof ZinogreEntity) clock(m, ZinogreEntity.DATA_chooseSkill, 35, 100, 9, ZinogreEntity.DATA_midSkill);
        else if (e instanceof StygianZinogreEntity) clock(m, StygianZinogreEntity.DATA_chooseSkill, 35, 100, 8, StygianZinogreEntity.DATA_midSkill);
    }

    private static void clock(Mob m, EntityDataAccessor<Integer> skill, int fire, int reset, float reach) {
        clock(m, skill, fire, reset, reach, null);
    }

    /**
     * {@code mid}: the flag a monster's longer moves (Anjanath's jaw grab, the Zinogres' charged moves) hold without freezing it. After the fire tick the
     * clock is pinned while the move plays: the original's reset at {@code reset} would otherwise come first after a long move and start it from 0.
     */
    private static void clock(Mob m, EntityDataAccessor<Integer> skill, int fire, int reset, float reach, EntityDataAccessor<Boolean> mid) {
        if (com.groid.cinematics.added.beast.BeastKit.kitOf(m) != null) {   // BeastKit chooses and runs the moves: pin the originals' clock so it never fires
            m.getEntityData().set(skill, 0);
            return;
        }
        int c = m.getEntityData().get(skill);
        boolean busy = busy(m) || (mid != null && m.getEntityData().get(mid));
        if (c == fire - 1 && (busy || m.distanceTo(m.getTarget()) > reach * com.groid.cinematics.added.beast.BeastScale.K)) m.getEntityData().set(skill, fire - 2);   // hold: it fires the tick it can
        else if (c >= fire + SETTLE && c < reset) m.getEntityData().set(skill, busy ? fire + SETTLE - 1 : fire - (com.groid.cinematics.added.beast.BeastParts.enraged(m) ? gap(m) / 3 : gap(m)) - 1);   // enraged: next move sooner   // pinned, then the next one soon
    }

    /** Their skills' damage sources name the monster as the attacker, as do their bites. */
    public static void hurt(LivingHurtEvent event) {
        Entity src = event.getSource().getEntity();
        if (src != null && src != event.getEntity() && src.getType().builtInRegistryHolder().key().location().getPath().startsWith("um_"))
            event.setAmount(event.getAmount() * DAMAGE);
    }
}
