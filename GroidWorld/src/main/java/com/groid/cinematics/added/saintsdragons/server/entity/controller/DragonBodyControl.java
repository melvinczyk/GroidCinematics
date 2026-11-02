package com.groid.cinematics.added.saintsdragons.server.entity.controller;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.BodyRotationControl;

public class DragonBodyControl extends BodyRotationControl {
    private static final double MOVING_EPSILON_SQ = 1.0E-4D;
    private static final int HISTORY_SIZE = 10;
    private final Mob entity;
    private float targetYawHead;
    private final double[] histPosX = new double[10];
    private final double[] histPosZ = new double[10];
    private final float turnSpeed;
    private final float maxHeadBodyDiff;
    private final float headLagSpeed;
    private final float bodyLagStillSpeed;
    private final float bodyMaxDelta;
    private boolean trackingSuspended;

    public DragonBodyControl(Mob entity, float turnSpeed) {
        this(entity, turnSpeed, 50.0F, 0.3F, 0.1F, 45.0F);
    }

    public DragonBodyControl(Mob entity, float turnSpeed, float maxHeadBodyDiff, float headLagSpeed, float bodyLagStillSpeed, float bodyMaxDelta) {
        super(entity);
        this.entity = entity;
        this.turnSpeed = turnSpeed;
        this.maxHeadBodyDiff = maxHeadBodyDiff;
        this.headLagSpeed = headLagSpeed;
        this.bodyLagStillSpeed = bodyLagStillSpeed;
        this.bodyMaxDelta = bodyMaxDelta;
    }

    public void clientTick() {
        if (this.entity.isVehicle()) {
            this.trackingSuspended = true;
        } else if (this.shouldLockForSitting()) {
            this.freezeSeatedRotation();
            this.trackingSuspended = true;
        } else {
            this.resumeTrackingIfNeeded();
            if (!this.tickCombatFacingLock()) {
                for(int i = this.histPosX.length - 1; i > 0; --i) {
                    this.histPosX[i] = this.histPosX[i - 1];
                    this.histPosZ[i] = this.histPosZ[i - 1];
                }

                this.histPosX[0] = this.entity.getX();
                this.histPosZ[0] = this.entity.getZ();
                double dx = this.delta(this.histPosX);
                double dz = this.delta(this.histPosZ);
                double distSq = dx * dx + dz * dz;
                if (distSq > 1.0E-4D) {
                    double moveAngle = Math.toDegrees(Mth.atan2(dz, dx)) - 90.0D;
                    this.entity.yBodyRot = approach((float)moveAngle, this.entity.yBodyRot, this.bodyMaxDelta, this.turnSpeed);
                    this.targetYawHead = this.entity.yHeadRot;
                } else {
                    this.targetYawHead = smooth(this.targetYawHead, this.entity.yHeadRot, this.headLagSpeed);
                    this.entity.yBodyRot = approach(this.targetYawHead, this.entity.yBodyRot, this.bodyMaxDelta, this.bodyLagStillSpeed);
                }

                this.clampHeadBodyDifference();
            }
        }
    }

    private void clampHeadBodyDifference() {
        float diff = Mth.wrapDegrees(this.entity.yHeadRot - this.entity.yBodyRot);
        float clamped = Mth.clamp(diff, -this.maxHeadBodyDiff, this.maxHeadBodyDiff);
        this.entity.yHeadRot = this.entity.yBodyRot + clamped;
    }

    private double delta(double[] arr) {
        return this.mean(arr, 0) - this.mean(arr, 5);
    }

    private double mean(double[] arr, int start) {
        double sum = 0.0D;
        int count = arr.length / 2;

        for(int i = 0; i < count; ++i) {
            sum += arr[i + start];
        }

        return sum / (double)count;
    }

    private static float smooth(float current, float target, float speed) {
        return current + (target - current) * speed;
    }

    private static float approach(float target, float current, float maxDelta, float speed) {
        float delta = Mth.wrapDegrees(target - current);
        delta = Mth.clamp(delta, -maxDelta, maxDelta);
        return current + delta * speed;
    }

    private boolean shouldLockForSitting() {
        return false;                                                   // GROID: only the swarm uses this here; no dragon sits
    }

    private boolean tickCombatFacingLock() {
        if (this.entity instanceof CombatBodyFacingLock lock) {
            if (lock.isCombatBodyFacingLocked()) {
                float yaw = Mth.approachDegrees(this.entity.yBodyRot, lock.getCombatBodyFacingYaw(), lock.getCombatBodyFacingTurnSpeed());
                this.entity.yBodyRot = yaw;
                this.targetYawHead = this.entity.yHeadRot;
                this.clampHeadBodyDifference();
                return true;
            }
        }

        return false;
    }

    private void freezeSeatedRotation() {
        float yaw = this.entity.getYRot();
        this.entity.yRotO = yaw;
        this.entity.yBodyRot = yaw;
        this.entity.yBodyRotO = yaw;
        this.entity.yHeadRot = yaw;
        this.entity.yHeadRotO = yaw;
        this.targetYawHead = yaw;
    }

    private void resumeTrackingIfNeeded() {
        if (this.trackingSuspended) {
            for(int i = 0; i < 10; ++i) {
                this.histPosX[i] = this.entity.getX();
                this.histPosZ[i] = this.entity.getZ();
            }

            this.targetYawHead = this.entity.yHeadRot;
            this.entity.yRotO = this.entity.getYRot();
            this.entity.xRotO = this.entity.getXRot();
            this.entity.yBodyRotO = this.entity.yBodyRot;
            this.entity.yHeadRotO = this.entity.yHeadRot;
            this.trackingSuspended = false;
        }
    }
}
