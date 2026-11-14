/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.exomech;

import com.groid.cinematics.added.exomech.MechMotionRules;
import com.groid.cinematics.added.exomech.SiegeRules;
import com.groid.cinematics.added.exomech.StormCombatRules;
import net.minecraft.world.phys.Vec3;

public final class ThanatosMotionRules {
    public static final int SYNC_TICKS = 2;
    public static final int PORTAL_SETUP = 16;
    public static final double ACCELERATION = 0.28;
    public static final double MAX_CORRECTION_STEP = 4.5;

    private ThanatosMotionRules() {
    }

    public static Vec3 cruise(Vec3 previous, Vec3 delta, double limit) {
        double distance = delta.length();
        Vec3 wanted = distance < 1.0E-6 ? Vec3.ZERO : delta.scale(Math.min(Math.max(0.0, limit), distance * 0.22) / distance);
        Vec3 change = wanted.subtract(previous);
        double length = change.length();
        return previous.add(length > 0.28 ? change.scale(0.28 / length) : change);
    }

    public static Vec3 flightHeading(Vec3 velocity, Vec3 fallback) {
        return velocity.lengthSqr() > 0.01 ? velocity.normalize() : fallback;
    }

    public static Vec3 warningHeading(Vec3 current, Vec3 desired) {
        double[] turn = StormCombatRules.steer(current.x, current.y, current.z, desired.x, desired.y, desired.z, Math.toRadians(8.0));
        return new Vec3(turn[0], turn[1], turn[2]);
    }

    public static Vec3 neckPoint(Vec3 previous, Vec3 history, Vec3 forward, int index) {
        Vec3 desired = previous.subtract(history);
        if (desired.lengthSqr() < 1.0E-6) {
            desired = forward;
        }
        Vec3 direction = desired.normalize();
        if (index < 8) {
            double[] turn = StormCombatRules.steer(forward.x, forward.y, forward.z, direction.x, direction.y, direction.z, index == 0 ? 0.0 : 0.22 + (double)index * 0.06);
            direction = new Vec3(turn[0], turn[1], turn[2]);
        }
        return previous.subtract(direction.scale(SiegeRules.segmentSpacing(index)));
    }

    public static double orbitAngle(long gameTick) {
        return (double)gameTick * 0.029 + 1.0;
    }

    public static double separationPush(double distance) {
        return 7.0 * MechMotionRules.smooth((12.0 - distance) / 12.0);
    }

    public static boolean hardCorrection(double distanceSquared) {
        return distanceSquared > 4096.0;
    }

    public static final class PoseBuffer {
        private final Vec3[] positions = new Vec3[102];
        private final Vec3[] targets = new Vec3[102];
        private long timestamp = Long.MIN_VALUE;
        private int epoch;
        private int remaining;
        private boolean ready;
        private boolean snap;
        private float yaw;
        private float pitch;
        private float bank;
        private float targetYaw;
        private float targetPitch;
        private float targetBank;

        public boolean ready() {
            return this.ready;
        }

        public Vec3 position(int index) {
            return this.positions[index];
        }

        public float yaw() {
            return this.yaw;
        }

        public float pitch() {
            return this.pitch;
        }

        public float bank() {
            return this.bank;
        }

        public boolean offer(long tick, int warp, Vec3 head, Vec3[] body, float heading, float tilt, float roll) {
            if (this.ready && tick <= this.timestamp) {
                return false;
            }
            if (body.length != 101) {
                throw new IllegalArgumentException("\u9f99\u8eab\u59ff\u6001\u5fc5\u987b\u5305\u542b101\u8282");
            }
            this.targets[0] = head;
            System.arraycopy(body, 0, this.targets, 1, 101);
            this.targetYaw = heading;
            this.targetPitch = tilt;
            this.targetBank = roll;
            boolean reset = !this.ready || warp != this.epoch;
            this.timestamp = tick;
            this.epoch = warp;
            this.ready = true;
            if (reset) {
                System.arraycopy(this.targets, 0, this.positions, 0, 102);
                this.yaw = heading;
                this.pitch = tilt;
                this.bank = roll;
                this.remaining = 0;
                this.snap = true;
            } else {
                double distance = 0.0;
                for (int i = 0; i < this.positions.length; ++i) {
                    distance = Math.max(distance, this.positions[i].distanceTo(this.targets[i]));
                }
                this.remaining = Math.max(2, (int)Math.ceil((distance - 0.015625) / 4.5));
            }
            return true;
        }

        public boolean advance() {
            if (!this.ready) {
                return false;
            }
            if (this.remaining > 0) {
                double weight = 1.0 / (double)this.remaining;
                for (int i = 0; i < this.positions.length; ++i) {
                    this.positions[i] = this.positions[i].lerp(this.targets[i], weight);
                }
                this.yaw += MechMotionRules.wrap(this.targetYaw - this.yaw) / (float)this.remaining;
                this.pitch += (this.targetPitch - this.pitch) / (float)this.remaining;
                this.bank += (this.targetBank - this.bank) / (float)this.remaining;
                --this.remaining;
            }
            boolean reset = this.snap;
            this.snap = false;
            return reset;
        }
    }
}

