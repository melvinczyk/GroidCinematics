package com.groid.cinematics.added.beast;

import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: the fight goal of the ported beasts (M3H, Unnamed Monster), in place of vanilla's melee goal. What it fixes:
 * <ul>
 * <li>Idling with a target: vanilla's goal only starts, and only keeps going, while the pathfinder finds a whole path. A 5-10 block wide beast's paths
 * often fail (a tree, a ledge, a player on a block), and then it stood still with a target till it lost it. This one runs for as long as it has a live
 * target; with no path it steers straight at it, and if it has not moved for a second it hops.</li>
 * <li>Standing in its target: vanilla walks on until the target is inside its reach from the box's middle, which for these beasts is inside their necks.
 * This one stops with the target at its jaws ({@link BeastBody#standoff}), turns to face it at a rate its length allows, and backs off if the target is
 * in under its head ({@link BeastBody#separate} eases it out of the trunk).</li>
 * <li>No in-between: after each move (a move holds its beast with slowness 10+, {@link #busy}) it recovers its way ({@link BeastBody.Style}):
 * a stalker paces sideways at the edge of its reach, a charger backs off for a run-up, a sweeper side-steps to bring its flank round, a brute just
 * squares up. Then it closes in again. Never a freeze: every branch moves or turns.</li>
 * </ul>
 * {@code swings}: whether reaching the target throws a swing ({@code doHurtTarget}). The M3H beasts' armed attacks fire on it; the Unnamed beasts' do not
 * (their vanilla bite dealt damage with no animation: their skills, on {@code UmCombat}'s clock, are their whole attack).
 */
public class BeastEngageGoal extends MeleeAttackGoal {
    protected final double speed;
    private final boolean swings;
    private int cooldown, repath, recover, side = 1, stillTicks;
    private boolean wasBusy;
    private Vec3 lastPos = Vec3.ZERO;

    public BeastEngageGoal(PathfinderMob mob, double speed, boolean swings) {
        super(mob, speed, true);
        this.speed = speed;
        this.swings = swings;
    }

    /** Mid-move: every M3H and Unnamed move holds its beast still with slowness 10 or more while its animation plays. */
    public static boolean busy(LivingEntity e) {
        var slow = e.getEffect(MobEffects.MOVEMENT_SLOWDOWN);
        return slow != null && slow.getAmplifier() >= 10;
    }

    private boolean valid(LivingEntity t) {
        return t != null && t.isAlive() && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(t) && this.mob.canAttack(t);
    }

    @Override
    public boolean canUse() {
        LivingEntity t = this.mob.getTarget();
        if (!valid(t)) return false;
        super.canUse();   // computes the path when there is one; with none, we steer
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity t = this.mob.getTarget();
        return valid(t) && this.mob.isWithinRestriction(t.blockPosition());
    }

    @Override
    public void start() {
        super.start();
        this.repath = 0;
        this.recover = 0;
        this.lastPos = this.mob.position();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity t = this.mob.getTarget();
        if (t == null) return;
        if (this.cooldown > 0) this.cooldown--;
        BeastBody.Profile p = BeastBody.of(this.mob);
        BeastBody.Style style = p == null ? BeastBody.Style.BRUTE : p.style();
        double len = p == null ? this.mob.getBbWidth() : p.front() + p.back();
        float turn = (float) Mth.clamp(70.0 / len, 4.0, 15.0);   // a 17-block Anjanath comes round slower than a Bullfango
        if (BeastParts.pivoting(this.mob)) turn = Math.min(25.0F, turn * 3.0F);   // struck from behind: it wheels round
        boolean rage = BeastParts.enraged(this.mob);
        this.mob.getLookControl().setLookAt(t, 30.0F, 30.0F);

        double dx = t.getX() - this.mob.getX(), dz = t.getZ() - this.mob.getZ();
        double d = Math.sqrt(dx * dx + dz * dz);
        double stop = BeastBody.standoff(this.mob, t);

        boolean busy = busy(this.mob);
        if (busy) {   // committed to its move: it only tracks a little
            this.mob.getNavigation().stop();
            face(dx, dz, turn * 0.3F);
            this.wasBusy = true;
            return;
        }
        if (this.wasBusy) {   // a move just ended: recover its way
            this.wasBusy = false;
            this.side = this.mob.getRandom().nextBoolean() ? 1 : -1;
            this.recover = switch (style) {
                case STALKER -> 18 + this.mob.getRandom().nextInt(16);
                case CHARGER -> 12 + this.mob.getRandom().nextInt(6);
                case SWEEPER -> 10;
                case BRUTE -> 0;
            };
            if (rage) this.recover /= 2;   // enraged: straight back in
        }

        if (this.recover > 0) {
            this.recover--;
            this.mob.getNavigation().stop();
            face(dx, dz, turn);
            switch (style) {
                case STALKER -> this.mob.getMoveControl().strafe(d < stop + 1.5 ? -0.3F : 0.15F, 0.6F * this.side);
                case CHARGER -> this.mob.getMoveControl().strafe(d < stop + 5.0 ? -0.6F : 0.0F, 0.0F);
                case SWEEPER -> this.mob.getMoveControl().strafe(0.0F, 0.5F * this.side);
                default -> {}
            }
            return;
        }

        if (d > stop) {
            approach(t, d, stop, style, rage);
        } else {
            // in reach: it keeps leaning in at a walk, so its snout shoves the target ({@link BeastBody#separate}) rather than parking a hand's
            // breadth off it like a wall; only right in under its head does it give ground
            this.mob.getNavigation().stop();
            face(dx, dz, turn);
            if (d < stop - 2.0) this.mob.getMoveControl().strafe(-0.5F, 0.0F);
            else this.mob.getMoveControl().setWantedPosition(t.getX(), t.getY(), t.getZ(), this.speed * 0.45);
        }
        this.checkAndPerformAttack(t, this.mob.distanceToSqr(t));
    }

    private void approach(LivingEntity t, double d, double stop, BeastBody.Style style, boolean rage) {
        // a charger's run-up comes in fast; everyone else at its chase speed
        double sp = (style == BeastBody.Style.CHARGER && d < stop + 7.0 ? this.speed * 1.35 : this.speed) * (rage ? 1.15 : 1.0);
        boolean sight = this.mob.getSensing().hasLineOfSight(t);
        if (d < 24.0 && sight && Math.abs(t.getY() - this.mob.getY()) < 3.0) {
            // in the open and close: straight at its jaws' spot, not the target's middle
            this.mob.getNavigation().stop();
            Vec3 to = new Vec3(this.mob.getX() - t.getX(), 0, this.mob.getZ() - t.getZ()).normalize().scale(stop - 0.3);
            this.mob.getMoveControl().setWantedPosition(t.getX() + to.x, t.getY(), t.getZ() + to.z, sp);
        } else if (--this.repath <= 0 || this.mob.getNavigation().isDone()) {
            this.repath = 4 + this.mob.getRandom().nextInt(7);
            if (!this.mob.getNavigation().moveTo(t, sp))   // no path: head for it anyway
                this.mob.getMoveControl().setWantedPosition(t.getX(), t.getY(), t.getZ(), sp);
        }
        // stuck against something for a second: hop
        if (this.mob.tickCount % 20 == 0) {
            if (this.mob.position().distanceToSqr(this.lastPos) < 0.25 && this.mob.onGround()) this.mob.getJumpControl().jump();
            this.lastPos = this.mob.position();
        }
    }

    private void face(double dx, double dz, float turn) {
        float yaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
        this.mob.setYRot(Mth.approachDegrees(this.mob.getYRot(), yaw, turn));
        this.mob.yBodyRot = this.mob.getYRot();
    }

    @Override
    protected void checkAndPerformAttack(LivingEntity t, double d2) {
        if (!this.swings || this.cooldown > 0 || this.recover > 0 || busy(this.mob)) return;
        double reach = Math.max(this.getAttackReachSqr(t), Mth.square(BeastBody.standoff(this.mob, t) + 1.0));
        if (d2 > reach) return;
        this.cooldown = 20;
        this.mob.swing(InteractionHand.MAIN_HAND);
        this.mob.doHurtTarget(t);
    }
}
