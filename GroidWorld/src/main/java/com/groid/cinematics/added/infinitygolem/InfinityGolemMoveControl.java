package com.groid.cinematics.added.infinitygolem;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.MoveControl;

public class InfinityGolemMoveControl
extends MoveControl {
    public InfinityGolemMoveControl(Mob p_24983_) {
        super(p_24983_);
    }

    public void tick() {
        if (this.operation != MoveControl.Operation.WAIT) {
            this.operation = MoveControl.Operation.WAIT;
            this.mob.getPersistentData().putBoolean("tryingToMove", true);
            double d0 = this.wantedX - this.mob.getX();
            double d1 = this.wantedZ - this.mob.getZ();
            float f9 = (float)(Mth.atan2((double)d1, (double)d0) * 57.2957763671875) - 90.0f;
            this.mob.setYRot(this.rotlerp(this.mob.getYRot(), f9, 20.0f));
        } else {
            this.mob.getPersistentData().putBoolean("tryingToMove", false);
        }
    }
}

