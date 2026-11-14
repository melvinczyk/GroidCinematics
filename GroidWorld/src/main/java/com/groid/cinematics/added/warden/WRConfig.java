package com.groid.cinematics.added.warden;

/**
 * GROID: the Abyssal Warden's settings, fixed (his mod read them from a Forge config file). The values are the mod's defaults, except what a memory boss
 * must not do: replace the vanilla Warden, scale with the players near him, roll the vanilla Warden's loot, count as a vanilla Warden kill, play his music.
 */
public final class WRConfig {
    private WRConfig() {}

    /** A fixed value read the way the config's {@code .get()} was. */
    public record V<T>(T value) {
        public T get() {
            return value;
        }
    }

    public static final V<Boolean> replaceVanillaWarden = new V<>(false);
    public static final V<Double> healthScalingPerPlayer = new V<>(0.0D);
    public static final V<Boolean> rollVanillaWardenLoot = new V<>(false);
    public static final V<Boolean> creditVanillaWardenKill = new V<>(false);
    public static final V<Double> bossHealth = new V<>(700.0D);
    public static final V<Double> bossArmor = new V<>(14.0D);
    public static final V<Double> bossArmorToughness = new V<>(8.0D);
    public static final V<Double> meleeDamage = new V<>(20.0D);
    public static final V<Double> damageMultiplier = new V<>(1.0D);
    public static final V<Double> maxSingleHitFraction = new V<>(0.08D);
    public static final V<Double> projectileDamageReduction = new V<>(0.4D);
    public static final V<Integer> xpReward = new V<>(500);
    public static final V<Double> sonicBoomDamage = new V<>(20.0D);
    public static final V<Double> slamDamage = new V<>(14.0D);
    public static final V<Double> slamRadius = new V<>(9.0D);
    public static final V<Double> spikeDamage = new V<>(10.0D);
    public static final V<Double> beamDamage = new V<>(8.0D);
    public static final V<Boolean> enableBurrow = new V<>(true);
    public static final V<Boolean> enableBeam = new V<>(true);
    public static final V<Boolean> enableEcho = new V<>(true);
    public static final V<Boolean> enableSeize = new V<>(true);
    public static final V<Boolean> enableLeap = new V<>(true);
    public static final V<Boolean> enableGrasp = new V<>(true);
    public static final V<Boolean> enableHarvest = new V<>(true);
    public static final V<Boolean> enableTotems = new V<>(true);
    public static final V<Boolean> enableSpikes = new V<>(true);
    public static final V<Boolean> enableMinions = new V<>(true);
    public static final V<Integer> minionsPerSummon = new V<>(3);
    public static final V<Integer> maxMinions = new V<>(6);
    public static final V<Double> staggerDamageMultiplier = new V<>(1.6D);
    public static final V<Boolean> enableBossMusic = new V<>(false);
    public static final V<Boolean> enableScreenShake = new V<>(true);
    public static final V<Double> screenShakeIntensity = new V<>(1.0D);
    public static final V<Boolean> enableFogEffect = new V<>(true);
}
