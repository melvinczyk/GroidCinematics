/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.exomech;

import com.groid.cinematics.added.exomech.WrathAttack;
import com.groid.cinematics.added.exomech.WrathGeometry;
import net.minecraft.world.phys.Vec3;

public final class WrathTactics {
    private WrathTactics() {
    }

    public static double dashFactor(int tick, int duration) {
        if (tick < 0 || tick >= duration) {
            return 0.0;
        }
        if (tick == 0) {
            return 0.78;
        }
        if (tick == 1) {
            return 0.94;
        }
        int left = duration - tick;
        return left <= 3 ? 0.5 + (double)left * 0.12 : 1.0;
    }

    public static int projectileLife(double speed) {
        return (int)Math.max(70.0, Math.min(140.0, Math.ceil(96.0 / Math.max(0.3, speed))));
    }

    public static Vec3 observedVelocity(Vec3 previous, Vec3 displacement) {
        if (WrathGeometry.targetJump(displacement.lengthSqr())) {
            return Vec3.ZERO;
        }
        if (displacement.lengthSqr() > 2.25) {
            displacement = displacement.normalize().scale(1.5);
        }
        return previous.lerp(displacement, 0.45);
    }

    public static double orbitRadius(double base, double speed) {
        return base * (1.0 - 0.18 * Math.min(1.0, Math.max(0.0, speed) / 0.4));
    }

    public static double score(WrathAttack attack, double distance, double speed) {
        return WrathTactics.score(attack, distance, speed, false, 0.0);
    }

    public static double score(WrathAttack attack, double distance, double speed, boolean blocked, double height) {
        boolean pursuit;
        double base = switch (attack) {
            case KATANA_CYCLONE_DASHES, CLOSE_SHOTS -> {
                if (distance < 22.0) {
                    yield 4.0;
                }
                yield 0.0;
            }
            case MISSILE_LUNGES, LOOP_DASH_BOMBARDMENT, DASHES_AND_LASERS -> {
                if (speed > 0.25 || distance > 42.0) {
                    yield 3.0;
                }
                yield 0.0;
            }
            case AIMED_LASER_BURSTS, CONTINUOUS_LASER_BARRAGE, MACHINE_GUN_LASERS -> {
                if (speed > 0.15) {
                    yield 2.0;
                }
                yield 1.0;
            }
            case NUKE_AND_PLASMA, MINE_BARRAGES, LARGE_TESLA_ORB_BLAST -> {
                if (speed < 0.12) {
                    yield 3.0;
                }
                yield 0.0;
            }
            case EXO_ENERGY_BLAST, BACKGROUND_CORE_LASERS -> {
                if (distance > 32.0) {
                    yield 3.0;
                }
                yield 0.0;
            }
            case SUPERCHARGED_TURBODASHES, EXOELECTRIC_PORTAL_DASHES, PLASMA_CHASE_SEQUENCE -> {
                if (speed > 0.2 || distance > 38.0) {
                    yield 4.0;
                }
                yield 0.0;
            }
            case PULSE_CANNON_CAGE, ELECTRIC_SUPERCHARGE, HOLOGRAPHIC_RUSH -> {
                if (distance < 30.0 && speed < 0.2) {
                    yield 3.0;
                }
                yield 1.0;
            }
            default -> 0.0;
        };
        boolean ray = attack == WrathAttack.EXO_ENERGY_BLAST || attack == WrathAttack.BACKGROUND_CORE_LASERS || attack == WrathAttack.AIMED_LASER_BURSTS;
        boolean bl = pursuit = attack == WrathAttack.MISSILE_LUNGES || attack == WrathAttack.LOOP_DASH_BOMBARDMENT || attack == WrathAttack.DASHES_AND_LASERS || attack == WrathAttack.EXOELECTRIC_PORTAL_DASHES || attack == WrathAttack.SUPERCHARGED_TURBODASHES;
        if (blocked) {
            base += pursuit ? 4.0 : (ray ? -5.0 : 0.0);
        }
        if (Math.abs(height) > 12.0) {
            base += pursuit ? 2.0 : (attack == WrathAttack.MINE_BARRAGES ? -3.0 : 0.0);
        }
        return base;
    }
}

