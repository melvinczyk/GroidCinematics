/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 */
package com.groid.cinematics.added.exomech;

import com.groid.cinematics.added.exomech.WrathAttack;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public final class WrathRules {
    public static final int CHANGEOVER = 0;
    public static final int RECOVERY = 8;
    public static final int PROJECTILE_BUDGET = 180;
    public static final int SPAWN_BUDGET = 24;
    public static final int DASH_WARNING = 24;
    public static final int TWIN_SETUP = 12;
    public static final int TWIN_DASH = 20;
    public static final int TWIN_CYCLE = 72;
    public static final int CLOSE_CYCLE = 84;
    public static final int STAGGER_CYCLE = 80;
    public static final int STAGGER_OFFSET = 40;
    public static final int CAGE_START = 30;
    public static final int CAGE_CYCLE = 36;
    public static final int CAGE_ROUNDS = 6;
    public static final int TURBO_CHARGE = 40;
    public static final int TURBO_CYCLE = 68;
    public static final int TURBO_DASH = 26;
    public static final int TURBO_ROUNDS = 4;
    public static final int TRANSFORM_HALF = 24;
    public static final int CYCLONE_WARNING = 32;
    public static final int CYCLONE_TURN = 8;
    public static final int CYCLONE_DASH = 10;
    public static final int CYCLONE_ROUNDS = 9;
    public static final int CYCLONE_CYCLE = 18;
    public static final int CYCLONE_END = 194;

    public static int cycloneLocal(int tick) {
        return tick < 32 || tick >= 194 ? -1 : (tick - 32) % 18;
    }

    public static boolean cycloneDashing(int tick) {
        return WrathRules.cycloneLocal(tick) >= 8;
    }

    public static double cycloneAngle(double tick) {
        return Math.max(0.0, tick - 32.0) * 0.82;
    }

    public static int deathDuration(int variant) {
        return WrathRules.deathBurst(variant) + 40;
    }

    public static int deathBurst(int variant) {
        return variant == 0 ? 100 : (variant == 2 ? 120 : 160);
    }

    public static int destroyedSegments(int tick) {
        return Math.max(0, Math.min(101, (tick - 20) * 101 / 100));
    }

    public static boolean deathVisible(int variant, int tick) {
        return tick < WrathRules.deathBurst(variant);
    }

    public static double deathCharge(int variant, double tick) {
        return Math.max(0.0, Math.min(1.0, tick / (double)WrathRules.deathBurst(variant)));
    }

    public static int phaseGrace(int phase) {
        return phase == 1 ? 90 : 0;
    }

    public static boolean staggeredTwins(WrathAttack attack) {
        return attack == WrathAttack.LOOP_DASH_BOMBARDMENT || attack == WrathAttack.PLASMA_CHASE_SEQUENCE;
    }

    public static int twinCycle(WrathAttack attack) {
        return WrathRules.staggeredTwins(attack) ? 80 : (attack == WrathAttack.CLOSE_SHOTS ? 84 : 72);
    }

    public static int twinRounds(WrathAttack attack) {
        return attack == WrathAttack.MACHINE_GUN_LASERS || attack == WrathAttack.EXOTHERMAL_OVERLOAD || attack == WrathAttack.ELECTRIC_SUPERCHARGE ? 4 : 3;
    }

    public static int twinRound(WrathAttack attack, int tick, boolean apollo) {
        int elapsed = tick - (WrathRules.staggeredTwins(attack) && apollo ? 40 : 0);
        return elapsed < 0 || elapsed >= WrathRules.twinRounds(attack) * WrathRules.twinCycle(attack) ? -1 : elapsed / WrathRules.twinCycle(attack);
    }

    public static int twinLocal(WrathAttack attack, int tick, boolean apollo) {
        if (WrathRules.twinRound(attack, tick, apollo) < 0) {
            return -1;
        }
        return (tick - (WrathRules.staggeredTwins(attack) && apollo ? 40 : 0)) % WrathRules.twinCycle(attack);
    }

    public static boolean twinDashing(WrathAttack attack, int tick, boolean apollo) {
        if (!apollo && attack != WrathAttack.CLOSE_SHOTS && !WrathRules.staggeredTwins(attack)) {
            return false;
        }
        int k = WrathRules.twinLocal(attack, tick, apollo);
        return k >= 36 && k < 56;
    }

    public static boolean twinCoverShot(int tick) {
        int k = WrathRules.twinLocal(WrathAttack.DASHES_AND_LASERS, tick, false);
        return k >= 12 && k < 56 && k % 8 == 4;
    }

    public static int cageCannonLocal(int tick, int cannon) {
        int elapsed = tick - 30 - cannon * 3;
        return cannon < 0 || cannon >= 4 || elapsed < 0 || elapsed >= 216 ? -1 : elapsed % 36;
    }

    public static int turboLocal(int tick) {
        int elapsed = tick - 40;
        return elapsed < 0 || elapsed >= 272 ? -1 : elapsed % 68;
    }

    private WrathRules() {
    }

    public static List<WrathAttack> pool(int mask, boolean advanced, boolean firstCombo) {
        return switch (mask) {
            case 1 -> {
                if (advanced) {
                    yield List.of(WrathAttack.AIMED_LASER_BURSTS, WrathAttack.LARGE_TESLA_ORB_BLAST, WrathAttack.NUKE_AND_PLASMA, WrathAttack.KATANA_CYCLONE_DASHES, WrathAttack.BACKGROUND_CORE_LASERS);
                }
                yield List.of(WrathAttack.AIMED_LASER_BURSTS, WrathAttack.LARGE_TESLA_ORB_BLAST, WrathAttack.NUKE_AND_PLASMA);
            }
            case 2 -> {
                if (advanced) {
                    yield List.of(WrathAttack.FOCUSED_LASER_BURSTS, WrathAttack.LOOP_DASH_BOMBARDMENT, WrathAttack.DASHES_AND_LASERS, WrathAttack.CLOSE_SHOTS, WrathAttack.MACHINE_GUN_LASERS, WrathAttack.EXOTHERMAL_OVERLOAD);
                }
                yield List.of(WrathAttack.FOCUSED_LASER_BURSTS, WrathAttack.LOOP_DASH_BOMBARDMENT, WrathAttack.DASHES_AND_LASERS, WrathAttack.CLOSE_SHOTS);
            }
            case 4 -> {
                if (advanced) {
                    yield List.of(WrathAttack.PERPENDICULAR_BODY_LASERS, WrathAttack.CONTINUOUS_LASER_BARRAGE, WrathAttack.MINE_BARRAGES, WrathAttack.MISSILE_LUNGES, WrathAttack.MISSILE_TAIL_SNAPS, WrathAttack.EXO_ENERGY_BLAST);
                }
                yield List.of(WrathAttack.PERPENDICULAR_BODY_LASERS, WrathAttack.CONTINUOUS_LASER_BARRAGE, WrathAttack.MINE_BARRAGES, WrathAttack.MISSILE_LUNGES, WrathAttack.MISSILE_TAIL_SNAPS);
            }
            case 3 -> List.of(WrathAttack.ELECTRIC_SUPERCHARGE, WrathAttack.PLASMA_CHASE_SEQUENCE);
            case 5 -> List.of(WrathAttack.PULSE_CANNON_CAGE, WrathAttack.SUPERCHARGED_TURBODASHES);
            case 6 -> {
                if (firstCombo) {
                    yield List.of(WrathAttack.HOLOGRAPHIC_RUSH);
                }
                yield List.of(WrathAttack.HOLOGRAPHIC_RUSH, WrathAttack.EXOELECTRIC_PORTAL_DASHES);
            }
            case 7 -> List.of(WrathAttack.EXO_FLURRY);
            default -> List.of();
        };
    }

    public static List<WrathAttack> shuffledPool(int mask, boolean advanced, boolean firstCombo, WrathAttack previous, long seed) {
        ArrayList<WrathAttack> choices = new ArrayList<WrathAttack>(WrathRules.pool(mask, advanced, firstCombo));
        Collections.shuffle(choices, new Random(seed));
        for (int i = 0; i < choices.size(); ++i) {
            if (!WrathRules.allowedAfter(previous, choices.get(i))) continue;
            Collections.swap(choices, 0, i);
            break;
        }
        if (mask == 5 && firstCombo && previous == WrathAttack.NONE) {
            Collections.swap(choices, 0, choices.indexOf(WrathAttack.PULSE_CANNON_CAGE));
        }
        return choices;
    }

    public static boolean allowedAfter(WrathAttack before, WrathAttack next) {
        return before != next && (before != WrathAttack.MISSILE_LUNGES || next != WrathAttack.CONTINUOUS_LASER_BARRAGE);
    }

    public static boolean advanced(float ratio, int phase) {
        return ratio <= 0.4f || phase == 7;
    }

    public static boolean needsTransformation(float ratio, int phase, boolean done) {
        return !done && (ratio < 0.4f || phase == 7);
    }

    public static float sharedRatio(float healthA, float maxA, float healthB, float maxB) {
        return Math.max(0.0f, Math.min(1.0f, (healthA + healthB) / Math.max(1.0f, maxA + maxB)));
    }

    public static float twinDamage(float damage, float maximum, float otherMaximum) {
        return damage * maximum / Math.max(1.0f, maximum + otherMaximum);
    }

    public static float armorMultiplier(float openness) {
        float t = Math.max(0.0f, Math.min(1.0f, openness));
        return 1.0E-4f + 0.6249f * t;
    }

    public static boolean bodyContact(WrathAttack attack, int tick) {
        return attack == WrathAttack.PULSE_CANNON_CAGE && tick >= 30 && tick < attack.ticks - 8 || attack == WrathAttack.SUPERCHARGED_TURBODASHES && tick < attack.ticks - 8 && WrathRules.turboLocal(tick) >= 24 && WrathRules.turboLocal(tick) < 50;
    }

    public static boolean segmentOpen(WrathAttack attack, int tick, int index) {
        if (index < 0) {
            return attack == WrathAttack.EXO_ENERGY_BLAST && tick >= 74;
        }
        return switch (attack) {
            case PERPENDICULAR_BODY_LASERS -> {
                if (index % 6 == 0 && tick % 100 >= 20 && tick % 100 < 78) {
                    yield true;
                }
                yield false;
            }
            case CONTINUOUS_LASER_BARRAGE -> {
                if (index / 6 > Math.max(-1, (tick % 120 - 36) / 4)) {
                    yield true;
                }
                yield false;
            }
            case MINE_BARRAGES, HOLOGRAPHIC_RUSH, EXO_FLURRY -> {
                if (index % 4 == 0) {
                    yield true;
                }
                yield false;
            }
            case MISSILE_LUNGES -> {
                if (index % 2 == 0) {
                    yield true;
                }
                yield false;
            }
            case MISSILE_TAIL_SNAPS -> {
                if (index >= 80) {
                    yield true;
                }
                yield false;
            }
            case EXO_ENERGY_BLAST -> {
                if (tick >= 74) {
                    yield true;
                }
                yield false;
            }
            case PULSE_CANNON_CAGE, SUPERCHARGED_TURBODASHES, EXOELECTRIC_PORTAL_DASHES -> {
                if (index % 3 == 0) {
                    yield true;
                }
                yield false;
            }
            default -> false;
        };
    }
}

