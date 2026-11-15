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
 * This one stops with the target in under its head, within reach of its close moves ({@link BeastBody#standoff}), and turns to face it at a rate its
 * length allows. It never backs off: a target in under its trunk is met with its body moves ({@link BeastKit}).</li>
 * <li>After each move (a move holds its beast with slowness 10+, {@link #busy}) it recovers its way ({@link BeastBody.Style}): a stalker walks round to
 * a flank, the others square up where they stand. Then it closes in again. All of it on its feet, at its gait's speed ({@link BeastGait}): no
 * strafing (sideways and backward steps played its forward clips, and it slid).</li>
 * </ul>
 * {@code swings}: whether reaching the target throws a swing ({@code doHurtTarget}). The M3H beasts' armed attacks fire on it; the Unnamed beasts' do not
 * (their vanilla bite dealt damage with no animation: their skills, on {@code UmCombat}'s clock, are their whole attack).
 */
public class BeastEngageGoal extends MeleeAttackGoal {
    protected final double speed;
    private final boolean swings;
    private int cooldown, repath, recover, side = 1, stillTicks;
    private boolean wasBusy;
    /** GROID (the Hunt): closing in (true) or in reach (false), with room either side of the standoff: it hovered on the line, a step in, a step round, every tick. */
    private boolean closing = true;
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
        if (!valid(t) || Hunt.away(this.mob)) return false;   // GROID: fleeing or asleep: not fighting
        super.canUse();   // computes the path when there is one; with none, we steer
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity t = this.mob.getTarget();
        return valid(t) && !Hunt.away(this.mob) && this.mob.isWithinRestriction(t.blockPosition());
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

        boolean busy = busy(this.mob) || Hunt.holds(this.mob);
        if (busy) {   // committed to its move: it only tracks a little
            this.mob.getNavigation().stop();
            if (!BeastKit.active(this.mob)) face(dx, dz, turn * 0.3F);   // (a kit move tracks and locks by itself)
            this.wasBusy = true;
            return;
        }
        if (this.wasBusy) {   // a move just ended: recover its way
            this.wasBusy = false;
            this.side = this.mob.getRandom().nextBoolean() ? 1 : -1;
            // GROID 0.199: no standing about after a blow: only a stalker, now and then, walks round to a flank (its next move comes as it goes)
            this.recover = style == BeastBody.Style.STALKER && this.mob.getRandom().nextInt(3) == 0 ? 6 + this.mob.getRandom().nextInt(6) : 0;
            if (rage) this.recover /= 2;   // enraged: straight back in
        }

        if (this.recover > 0) {
            // GROID 0.199: no strafing. A giant sidestepping or backing up on its forward walk clip slid over the ground; it recovers on its feet:
            // a stalker walks round to a flank of its target, the rest square up to it where they stand
            this.recover--;
            this.mob.getNavigation().stop();
            if (style == BeastBody.Style.STALKER && !BeastBody.under(this.mob, t)) {
                double a = Math.atan2(this.mob.getZ() - t.getZ(), this.mob.getX() - t.getX()) + this.side * 0.9;
                double r = Math.max(stop + 1.5, Math.min(d, stop + 4.0));
                this.mob.getMoveControl().setWantedPosition(t.getX() + Math.cos(a) * r, t.getY(), t.getZ() + Math.sin(a) * r, BeastGait.chase(this.mob, this.speed) * 0.75);
            } else if (!BeastBody.under(this.mob, t)) {
                face(dx, dz, turn);
            }
            return;
        }

        if (Hunt.enabled(this.mob)) this.closing = this.closing ? d > stop - 0.5 : d > stop + 2.0;
        if (BeastGait.LOG) {
            Vec3 v = this.mob.getDeltaMovement(), fw = BeastBody.forward(this.mob);
            org.apache.logging.log4j.LogManager.getLogger("gait").info(String.format(java.util.Locale.ROOT, "[engage] %d d %.1f stop %.1f closing %s busy %s kit %s v ahead %.3f side %.3f yRot %.0f body %.0f nav %s",
                    this.mob.getId(), d, stop, this.closing, busy(this.mob), BeastKit.active(this.mob), v.x * fw.x + v.z * fw.z, v.x * -fw.z + v.z * fw.x,
                    Mth.wrapDegrees(this.mob.getYRot()), Mth.wrapDegrees(this.mob.yBodyRot), this.mob.getNavigation().isDone() ? "done" : "path"));
        }
        if (Hunt.enabled(this.mob) ? this.closing : d > stop) {
            approach(t, d, stop, style, rage);
        } else {
            // in reach, the target in under its head: it stands and fights (its close moves reach here, BeastKit). It never backs off: one in under
            // its trunk gets its body moves (stomps, sweeps), not a beast walking backwards over the ground
            this.mob.getNavigation().stop();
            boolean under = BeastBody.under(this.mob, t);
            boolean circling = Hunt.enabled(this.mob) && !under && (style == BeastBody.Style.STALKER || style == BeastBody.Style.SWEEPER) && !BeastKit.active(this.mob);
            if (!circling && (!under || d > (p == null ? 1.0 : p.radius()))) face(dx, dz, turn);   // (circling, the walk turns it)
            // GROID 0.199: the hunters circle their prey between blows (on their sidestep clips, BeastGait: the legs step it), changing way now and then
            if (!under && (style == BeastBody.Style.STALKER || style == BeastBody.Style.SWEEPER) && !BeastKit.active(this.mob)) {
                if (this.mob.tickCount % 50 == 0 && this.mob.getRandom().nextInt(3) == 0) this.side = -this.side;
                if (Hunt.enabled(this.mob)) {
                    // GROID (the Hunt): it circles on its feet: walks an arc round its quarry at its walking pace, body along the arc (its circling
                    // clip bends it in, head on the quarry); never a sideways glide (the strafe ran it sideways at 6 blocks a second on a 2-block clip)
                    double a = Math.atan2(this.mob.getZ() - t.getZ(), this.mob.getX() - t.getX()) + this.side * 0.45;
                    double rr = Math.max(stop + 0.5, d);
                    this.mob.getMoveControl().setWantedPosition(t.getX() + Math.cos(a) * rr, t.getY(), t.getZ() + Math.sin(a) * rr,
                            BeastGait.speedFor(this.mob, BeastGait.walkSpeed(this.mob)));
                } else {
                    this.mob.getMoveControl().strafe(d < stop - 1.0 ? -0.2F : 0.0F, 0.55F * this.side);
                }
            }
        }
        this.checkAndPerformAttack(t, this.mob.distanceToSqr(t));
    }

    private void approach(LivingEntity t, double d, double stop, BeastBody.Style style, boolean rage) {
        // a charger's run-up comes in fast; everyone else at its chase speed
        double base = BeastGait.chase(this.mob, this.speed);   // its gait's chase speed: the body keeps pace with its run clip (BeastGait)
        double sp = (style == BeastBody.Style.CHARGER && d < stop + 7.0 ? base * 1.15 : base) * (rage ? 1.1 : 1.0);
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
        this.cooldown = 12;
        this.mob.swing(InteractionHand.MAIN_HAND);
        this.mob.doHurtTarget(t);
    }
}
