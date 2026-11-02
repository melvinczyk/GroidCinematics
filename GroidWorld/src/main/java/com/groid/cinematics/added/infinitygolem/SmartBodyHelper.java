package com.groid.cinematics.added.infinitygolem;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.BodyRotationControl;

public class SmartBodyHelper
extends BodyRotationControl {
    private final Mob mob;
    private static final float MAX_ROTATE = 75.0f;
    private int rotationTickCounter;
    private static final int HISTORY_SIZE = 10;
    private float prevRenderYawHead;
    private final double[] histPosX = new double[10];
    private final double[] histPosZ = new double[10];

    public SmartBodyHelper(Mob mob) {
        super(mob);
        this.mob = mob;
    }

    public void clientTick() {
        for (int i = this.histPosX.length - 1; i > 0; --i) {
            this.histPosX[i] = this.histPosX[i - 1];
            this.histPosZ[i] = this.histPosZ[i - 1];
        }
        if (this.hasMoved()) {
            this.mob.yBodyRot = this.mob.getYRot();
            this.func_220664_c();
            this.prevRenderYawHead = this.mob.yHeadRot;
            this.rotationTickCounter = 0;
        } else if (this.noMobPassengers()) {
            if (Math.abs(this.mob.yHeadRot - this.prevRenderYawHead) > 15.0f) {
                this.rotationTickCounter = 0;
                this.prevRenderYawHead = this.mob.yHeadRot;
                this.func_220663_b();
            } else {
                float limit = 75.0f;
                ++this.rotationTickCounter;
                int speed = 10;
                if (this.rotationTickCounter > 10) {
                    limit = Math.max(1.0f - (float)(this.rotationTickCounter - 10) / 10.0f, 0.0f) * 75.0f;
                }
                this.mob.yBodyRot = SmartBodyHelper.approach(this.mob.yHeadRot, this.mob.yBodyRot, limit);
            }
        }
    }

    private void func_220663_b() {
        this.mob.yBodyRot = Mth.rotateIfNecessary((float)this.mob.yBodyRot, (float)this.mob.yHeadRot, (float)this.mob.getMaxHeadYRot());
    }

    private void func_220664_c() {
        this.mob.yHeadRot = Mth.rotateIfNecessary((float)this.mob.yHeadRot, (float)this.mob.yBodyRot, (float)this.mob.getMaxHeadYRot());
    }

    private boolean noMobPassengers() {
        return this.mob.getPassengers().isEmpty() || !(this.mob.getPassengers().get(0) instanceof Mob);
    }

    private boolean hasMoved() {
        double d1;
        double d0 = this.mob.getX() - this.mob.xo;
        return d0 * d0 + (d1 = this.mob.getZ() - this.mob.zo) * d1 > 2.500000277905201E-7;
    }

    public static float approach(float target, float current, float limit) {
        float delta = Mth.wrapDegrees((float)(current - target));
        if (delta < -limit) {
            delta = -limit;
        } else if (delta >= limit) {
            delta = limit;
        }
        return target + delta * 0.55f;
    }
}

