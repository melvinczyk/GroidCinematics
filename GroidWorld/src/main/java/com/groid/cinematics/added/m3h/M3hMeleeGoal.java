package com.groid.cinematics.added.m3h;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;

/**
 * GROID: the originals' melee goal, made to press the fight. The procedures fire an armed attack when this goal lands a swing, so getting into reach is
 * everything; vanilla's re-paths only now and then, and a 5-10 block wide monster's paths stalled it 5-6 blocks out, idling with an attack armed.
 * <ul>
 * <li>Within {@link #STEER} blocks, in sight, it steers straight at its target (no pathfinder), {@link #CHASE} times the originals' speed.</li>
 * <li>Once its body touches the target it holds its ground and turns to face it (vanilla walked on to the target's centre, and these monsters neither push nor
 * are pushed, so they stood on top of the player); a leap or wild assault that lands it on its target steps it back off.</li>
 * </ul>
 */
public class M3hMeleeGoal extends MeleeAttackGoal {
    static final double STEER = 24.0, CHASE = 1.3;
    private final double speed;

    public M3hMeleeGoal(PathfinderMob mob, double speed, boolean followUnseen) {
        super(mob, speed * CHASE, followUnseen);
        this.speed = speed * CHASE;
    }

    /** The swing fires the armed attack: not over a move still playing. */
    @Override
    protected void checkAndPerformAttack(LivingEntity target, double d2) {
        if (!M3hCombat.busy(this.mob)) super.checkAndPerformAttack(target, d2);
    }

    @Override
    public void tick() {
        super.tick();
        LivingEntity t = this.mob.getTarget();
        if (t == null) return;
        double dx = t.getX() - this.mob.getX(), dz = t.getZ() - this.mob.getZ();
        double d2 = dx * dx + dz * dz;
        // touching, but never further out than the reach the attack needs (the small Bullfango's reach is under its contact distance)
        double stop = Math.min((this.mob.getBbWidth() + t.getBbWidth()) / 2.0 + 0.5, Math.sqrt(this.getAttackReachSqr(t)) * 0.8);
        if (d2 > stop * stop) {
            if (d2 < STEER * STEER && Math.abs(t.getY() - this.mob.getY()) < 3 && this.mob.getSensing().hasLineOfSight(t)) {
                this.mob.getNavigation().stop();
                this.mob.getMoveControl().setWantedPosition(t.getX(), t.getY(), t.getZ(), this.speed);
            }
            return;
        }
        this.mob.getNavigation().stop();
        float yaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
        this.mob.setYRot(Mth.approachDegrees(this.mob.getYRot(), yaw, 15.0F));
        this.mob.yBodyRot = this.mob.getYRot();
        // a leap or a wild assault lands it on its target: back off, facing it, till they touch again (an attack's slowness holds it still meanwhile)
        if (d2 < (stop - 1.0) * (stop - 1.0)) this.mob.getMoveControl().strafe(-0.7F, 0.0F);
    }
}
