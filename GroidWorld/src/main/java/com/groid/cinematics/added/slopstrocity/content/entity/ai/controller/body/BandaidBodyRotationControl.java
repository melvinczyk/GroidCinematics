package com.groid.cinematics.added.slopstrocity.content.entity.ai.controller.body;

import com.groid.cinematics.added.slopstrocity.content.entity.base.AnimatableMonster;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.BodyRotationControl;

public class BandaidBodyRotationControl
extends BodyRotationControl {
    protected final Mob owner;
    protected static final int ROT_TICK_THRESHOLD = 7;
    protected static final int ROT_THRESHOLD = 75;
    protected int curRotTime;
    protected float targetHeadRot;
    protected double[] xRotHist = new double[7];
    protected double[] zRotHist = new double[7];

    public BandaidBodyRotationControl(Mob owner) {
        super(owner);
        this.owner = owner;
    }

    public void clientTick() {
        for (int i = 6; i > 0; --i) {
            this.xRotHist[i] = this.xRotHist[i - 1];
            this.zRotHist[i] = this.zRotHist[i - 1];
        }
        this.xRotHist[0] = this.owner.getX();
        this.zRotHist[0] = this.owner.getZ();
        if (this.isOwnerMoving()) {
            this.owner.yBodyRot = this.owner.getYRot();
            this.rotateHeadIfNecessary();
            this.targetHeadRot = this.owner.yHeadRot;
            this.curRotTime = 0;
        } else if (this.owner.getPassengers().isEmpty() || !(this.owner.getPassengers().get(0) instanceof Mob)) {
            float rotLimit = 75.0f;
            if (Math.abs(this.owner.yHeadRot - this.targetHeadRot) > 15.0f) {
                this.curRotTime = 0;
                this.targetHeadRot = this.owner.yHeadRot;
                this.rotateBodyIfNecessary();
            } else {
                int rotSpeed = 10;
                ++this.curRotTime;
                if (this.curRotTime > 10) {
                    rotLimit = Math.max(1 - (this.curRotTime - 10) / 10, 0) * 75;
                }
                this.owner.yBodyRot = BandaidBodyRotationControl.approachRot(this.owner.yHeadRot, this.owner.yBodyRot, rotLimit);
            }
        }
    }

    protected boolean isOwnerMoving() {
        double d;
        double dx = this.owner.getX() - this.owner.xo;
        double dz = this.owner.getZ() - this.owner.zo;
        double dxSqr = dx * dx;
        double dzSqr = dz * dz;
        Mob mob = this.owner;
        if (mob instanceof AnimatableMonster) {
            AnimatableMonster animatableOwner = (AnimatableMonster)mob;
            d = animatableOwner.getMovementThreshold();
        } else {
            d = 2.500000277905201E-7;
        }
        return dxSqr + dzSqr > d;
    }

    private double meanDelta(double[] rotHist) {
        return this.mean(rotHist, 0) - this.mean(rotHist, 3);
    }

    private double mean(double[] rotHist, int startingIndex) {
        double curMean = 0.0;
        for (int i = 0; i < 3; ++i) {
            curMean += rotHist[i + startingIndex];
        }
        return curMean / (double)rotHist.length;
    }

    private static float approachRot(float curRot, float targetRot, float rotThreshold) {
        float rotDelta = Mth.degreesDifference((float)targetRot, (float)curRot);
        if (rotDelta < -rotThreshold) {
            rotDelta = -rotThreshold;
        } else if (rotDelta >= rotThreshold) {
            rotDelta = rotThreshold;
        }
        return targetRot + rotDelta * 0.55f;
    }

    public int getRotationTickThreshold() {
        return 7;
    }

    private void rotateBodyIfNecessary() {
        this.owner.yBodyRot = Mth.rotateIfNecessary((float)this.owner.yBodyRot, (float)this.owner.yHeadRot, (float)this.owner.getMaxHeadYRot());
    }

    private void rotateHeadIfNecessary() {
        this.owner.yHeadRot = Mth.rotateIfNecessary((float)this.owner.yHeadRot, (float)this.owner.yBodyRot, (float)this.owner.getMaxHeadYRot());
    }
}

