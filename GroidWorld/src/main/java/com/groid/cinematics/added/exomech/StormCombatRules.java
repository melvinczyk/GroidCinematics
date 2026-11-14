/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 */
package com.groid.cinematics.added.exomech;

public final class StormCombatRules {
    public static final int APOLLO_DASH = 0;
    public static final int ARTEMIS_THERMAL = 1;
    public static final int ARES_TERMINATION = 2;
    public static final int GAUSS_EXPLOSION = 3;
    public static final int THANATOS_GAMMA = 4;

    public static double trackingRadians(double configured) {
        return Math.max(0.003, Math.min(0.14, configured * 4.0));
    }

    public static double[] steer(double x, double y, double z, double tx, double ty, double tz, double limit) {
        double n = Math.sqrt(x * x + y * y + z * z);
        double m = Math.sqrt(tx * tx + ty * ty + tz * tz);
        if (m < 1.0E-9) {
            double[] dArray;
            if (n < 1.0E-9) {
                double[] dArray2 = new double[3];
                dArray2[0] = 0.0;
                dArray2[1] = 0.0;
                dArray = dArray2;
                dArray2[2] = 1.0;
            } else {
                double[] dArray3 = new double[3];
                dArray3[0] = x / n;
                dArray3[1] = y / n;
                dArray = dArray3;
                dArray3[2] = z / n;
            }
            return dArray;
        }
        tx /= m;
        ty /= m;
        tz /= m;
        if (n < 1.0E-9) {
            return new double[]{tx, ty, tz};
        }
        double dot = Math.max(-1.0, Math.min(1.0, (x /= n) * tx + (y /= n) * ty + (z /= n) * tz));
        double angle = Math.acos(dot);
        if (angle <= limit) {
            return new double[]{tx, ty, tz};
        }
        double px = tx - x * dot;
        double py = ty - y * dot;
        double pz = tz - z * dot;
        double p = Math.sqrt(px * px + py * py + pz * pz);
        if (p < 1.0E-8) {
            px = Math.abs(y) < 0.9 ? -z : 0.0;
            py = Math.abs(y) < 0.9 ? 0.0 : z;
            pz = Math.abs(y) < 0.9 ? x : -y;
            p = Math.sqrt(px * px + py * py + pz * pz);
        }
        double c = Math.cos(limit);
        double s = Math.sin(limit) / p;
        return new double[]{x * c + px * s, y * c + py * s, z * c + pz * s};
    }

    public static float fade(float current, float target) {
        return current < target ? Math.min(target, current + 0.0125f) : Math.max(target, current - 0.02f);
    }

    public static float influence(double distance) {
        return (float)Math.max(0.0, Math.min(1.0, (768.0 - distance) / 256.0));
    }

    public static double noise(long seed) {
        long z = seed + -7046029254386353131L;
        z = (z ^ z >>> 30) * -4658895280553007687L;
        z = (z ^ z >>> 27) * -7723592293110705685L;
        return (double)((z ^ z >>> 31) >>> 11) * (double)1.110223E-16f * 2.0 - 1.0;
    }

    public static float beamEnvelope(float distance, float radius) {
        return 0.18f + 0.82f * (float)(1.0 - Math.exp((double)(-distance) / Math.max(0.2, (double)(radius * 2.0f))));
    }

    public static float annihilationEnvelope(float distance, float radius) {
        double t = (double)Math.max(0.0f, distance) / Math.max(0.2, (double)(radius * 10.0f));
        return 0.12f + 0.88f * (float)Math.sqrt(1.0 - Math.exp(-t));
    }

    public static int boltInterval(long seed) {
        return 70 + (int)((StormCombatRules.noise(seed) + 1.0) * 55.0);
    }

    public static boolean validAttack(int attack) {
        return attack >= 0 && attack <= 4;
    }

    public static int attackBolts(int attack) {
        return attack == 0 ? 10 : (StormCombatRules.validAttack(attack) ? 12 : 0);
    }

    public static int boltDelay(int index, long seed) {
        return index == 0 ? 0 : 1 + (int)((StormCombatRules.noise(seed + (long)index * 31L) + 1.0) * 4.5);
    }

    public static float boltOpacity(float age) {
        if (age < 0.0f || age >= 22.0f) {
            return 0.0f;
        }
        float fade = 1.0f - age / 22.0f;
        return fade * (age < 3.0f ? 1.0f : (age < 5.0f ? 0.35f : (age < 8.0f ? 0.92f : 0.6f)));
    }

    public static float skyOpacity(float strength) {
        return Math.min(1.0f, Math.max(0.0f, strength) * 1.3f);
    }

    private StormCombatRules() {
    }
}

