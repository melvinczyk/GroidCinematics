/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.exomech;

import com.groid.cinematics.added.exomech.MechMotionRules;
import com.groid.cinematics.added.exomech.StormCombatRules;
import com.groid.cinematics.added.exomech.WrathAttack;
import com.groid.cinematics.added.exomech.WrathGeometry;
import com.groid.cinematics.added.exomech.WrathRules;
import net.minecraft.world.phys.Vec3;

public final class WrathArmRules {
    private static final Action IDLE = new Action(0, 0.0f, 0.0f);

    private WrathArmRules() {
    }

    public static float aimWeight(float previous, boolean requested) {
        return requested ? Math.min(1.0f, previous + 0.2f) : Math.max(0.0f, previous - 0.125f);
    }

    public static Vec3 interpolate(Vec3 from, Vec3 to, float partial) {
        double angle = Math.acos(Math.max(-1.0, Math.min(1.0, from.dot(to))));
        double[] d = StormCombatRules.steer(from.x, from.y, from.z, to.x, to.y, to.z, angle * (double)Math.max(0.0f, Math.min(1.0f, partial)));
        return new Vec3(d[0], d[1], d[2]);
    }

    private static Action window(double t, int warning, int duration) {
        if (t < 0.0 || t >= (double)(warning + duration + 8)) {
            return IDLE;
        }
        if (t < (double)warning) {
            return new Action(1, (float)MechMotionRules.smooth(t / (double)Math.max(1, warning)), 0.0f);
        }
        double fire = t - (double)warning;
        float recoil = (float)(0.5 * MechMotionRules.smooth(fire / 1.5) * Math.exp(-Math.max(0.0, fire - 1.5) * 0.32) * (1.0 - MechMotionRules.smooth((fire - (double)duration - 4.0) / 4.0)));
        return fire < (double)duration ? new Action(2, 1.0f, recoil) : new Action(3, (float)(1.0 - MechMotionRules.smooth((fire - (double)duration) / 8.0)), recoil);
    }

    public static Action action(WrathAttack attack, double tick, int arm) {
        if (arm < 0 || arm > 3 || tick < 0.0 || WrathGeometry.recovering((int)tick, attack)) {
            return IDLE;
        }
        return switch (attack) {
            case AIMED_LASER_BURSTS -> WrathArmRules.window(tick - (double)(arm * 18), 32, 48);
            case LARGE_TESLA_ORB_BLAST -> {
                if (tick < 194.0) {
                    yield WrathArmRules.window(tick, 48, 1);
                }
                yield WrathArmRules.window(tick - 194.0, 8, 2);
            }
            case NUKE_AND_PLASMA -> {
                if (arm == 3) {
                    yield WrathArmRules.window(tick, 48, 1);
                }
                if (arm == 1) {
                    yield WrathArmRules.window(tick % 28.0, 16, 1);
                }
                yield IDLE;
            }
            case PULSE_CANNON_CAGE -> {
                int k = WrathRules.cageCannonLocal((int)tick, arm);
                if (k < 0) {
                    yield IDLE;
                }
                yield WrathArmRules.window((double)k + tick - Math.floor(tick), 24, 6);
            }
            case SUPERCHARGED_TURBODASHES -> {
                if (tick < 40.0) {
                    yield new Action(2, 1.0f, 0.0f);
                }
                yield IDLE;
            }
            case ELECTRIC_SUPERCHARGE -> {
                if (tick < 60.0) {
                    yield new Action(2, 1.0f, 0.0f);
                }
                yield WrathArmRules.window((tick - (double)(arm * 18) + 72.0) % 72.0, 12, 1);
            }
            case PLASMA_CHASE_SEQUENCE -> WrathArmRules.window(tick % 70.0, 38, 32);
            default -> IDLE;
        };
    }

    public static MechMotionRules.Arm pose(WrathAttack attack, double tick, int arm) {
        Action a = WrathArmRules.action(attack, tick, arm);
        double sign = arm == 0 || arm == 2 ? -1.0 : 1.0;
        double whole = Math.floor(tick);
        double partial = tick - whole;
        double charge = 0.0;
        for (int i = 0; i < 4; ++i) {
            double before = WrathArmRules.action(attack, whole - (double)i, arm).charge();
            double after = WrathArmRules.action(attack, whole + 1.0 - (double)i, arm).charge();
            charge += (before + (after - before) * partial) / 4.0;
        }
        return new MechMotionRules.Arm(-12.0 * charge, 0.0, sign * (3.0 + 9.0 * charge), a.recoil);
    }

    public static int cannon(int channel) {
        if (channel == 0) {
            return 0;
        }
        if (channel >= 10 && channel < 14) {
            return channel - 10;
        }
        if (channel >= 80 && channel < 84) {
            return channel - 80;
        }
        if (channel == 70) {
            return 0;
        }
        return -1;
    }

    public record Action(int stage, float charge, float recoil) {
    }
}

