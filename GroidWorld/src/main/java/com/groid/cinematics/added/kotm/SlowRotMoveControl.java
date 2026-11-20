package com.groid.cinematics.added.kotm;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.util.Mth;

/** GROID: the KOTM mobs' turn: a big body comes round slowly and speeds up as it keeps turning (the original's SlowRotMoveControl; strafing and jumping stay vanilla's). */
public class SlowRotMoveControl extends MoveControl {
    private float additionalRot;

    public SlowRotMoveControl(Mob mob) {
        super(mob);
    }

    @Override
    public void tick() {
        if (this.operation != Operation.MOVE_TO) {
            if (this.operation == Operation.WAIT && additionalRot > 0.0F) additionalRot -= 0.03F;
            super.tick();
            return;
        }
        double dx = this.wantedX - this.mob.getX();
        double dz = this.wantedZ - this.mob.getZ();
        double dy = this.wantedY - this.mob.getY();
        if (dx * dx + dy * dy + dz * dz < 2.5000003E-7D) {
            this.operation = Operation.WAIT;
            this.mob.setZza(0.0F);
            if (additionalRot > 0.0F) additionalRot -= 0.03F;
            return;
        }
        float want = (float) (Mth.atan2(dz, dx) * (180F / (float) Math.PI)) - 90.0F;
        if (additionalRot < 1.0F) additionalRot += 0.1F;
        float before = this.mob.getYRot();
        super.tick();
        // GROID 0.206: it only ever walks the way it faces, so at 5-10 degrees a tick a fast beast could not turn tightly enough to reach anyone near
        // it: at a chase pace Jet Oxuwar's tightest circle was 11 blocks across and it went round its quarry instead of to it. Now it slows as what it
        // walks to swings off its nose (a big body plants and pivots: turned right round, it all but stops) and turns harder near it, so it arrives.
        double dist = Math.sqrt(dx * dx + dz * dz);
        float turn = (5.0F + additionalRot * 5.0F) * (dist < 10 ? 1.8F : 1.0F);
        float yaw = this.rotlerp(before, want, turn);
        this.mob.setYRot(yaw);
        // GROID: the slowing near what it walks to is about the QUARRY, not the next path node (a navigated walk was always "near" a node and crawled at
        // a third of its pace); only the last few blocks to the quarry slow it
        net.minecraft.world.entity.LivingEntity q = this.mob.getTarget();
        double toQuarry = q != null ? Math.max(0, this.mob.distanceTo(q) - this.mob.getBbWidth() * 0.5 - q.getBbWidth() * 0.5) : dist;
        this.mob.setSpeed(this.mob.getSpeed() * pace(Math.abs(Mth.wrapDegrees(want - yaw)), toQuarry));
    }

    /** How much of its pace it keeps with what it walks to {@code off} degrees off its nose and {@code dist} blocks away. */
    public static float pace(float off, double dist) {
        float p = off < 25 ? 1F : Math.max(0.3F, (float) Math.cos(Math.toRadians(Math.min(off, 90F))));
        if (dist < 4) p *= (float) Math.max(0.6, dist / 4);
        return p;
    }

    /** The radius a forward-only walker of {@code speed} blocks a tick turning {@code degPerTick} needs to come round (its turning circle). */
    public static double turnRadius(double speed, double degPerTick) {
        return speed / Math.toRadians(Math.max(0.01, degPerTick));
    }
}
