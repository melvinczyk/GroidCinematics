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
        this.mob.setYRot(this.rotlerp(before, want, 5.0F + additionalRot * 5.0F));
    }
}
