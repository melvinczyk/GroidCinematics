package com.groid.cinematics.compat.legendary.obliterator.hunt;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/**
 * One of the Annihilation Alpha's own melee moves: the Pursuer's clips run back to back as one chain ({@code states}, each for its {@code ticks}), then an
 * {@code end} state that the Pursuer's own state goals play out (a recovery, or one more blow). The blows are the Pursuer's, so they land like its own:
 * fixed numbers that {@link Pursuers#onHurtScale} raises to the Alpha's live attack damage. The Alpha keeps {@link AnnihilationAlpha#chainCooldown}
 * between chains.
 */
final class AlphaChain extends Goal {
    private final AnnihilationAlpha a;
    private final int[] states, ticks;
    private final int end, see, chance;
    private final float range;
    private int step;
    private boolean done;

    AlphaChain(AnnihilationAlpha a, float range, int chance, int see, int end, int[] states, int[] ticks) {
        this.a = a;
        this.range = range;
        this.chance = chance;
        this.see = see;
        this.end = end;
        this.states = states;
        this.ticks = ticks;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        LivingEntity t = a.getTarget();
        return t != null && t.isAlive() && a.distanceTo(t) < range && a.getAttackState() == 0 && a.getAttackDelayTicks() <= 0 && a.chainCooldown <= 0
                && !a.isSleep() && a.getLaser() == 0 && !AlphaLaser.firing(a) && !a.animationLockedForTests() && a.getRandom().nextInt(100) < chance;
    }

    @Override
    public void start() {
        step = 0;
        done = false;
        a.setAttackState(states[0]);
    }

    @Override
    public boolean canContinueToUse() {
        return !done && a.getAttackState() == states[step];
    }

    @Override
    public void tick() {
        LivingEntity t = a.getTarget();
        if (a.attackTicks < see && t != null) {
            a.getLookControl().setLookAt(t, 30F, 30F);
            a.lookAt(t, 30F, 30F);
        }
        if (a.attackTicks < ticks[step]) return;
        if (++step < states.length) a.setAttackState(states[step]);
        else done = true;
    }

    @Override
    public void stop() {
        if (!done) return;                                  // something else took the state: leave it be
        a.chainCooldown = 80 + a.getRandom().nextInt(80);
        a.setAttackState(end);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return false;
    }
}
