package com.groid.cinematics.added.abyssal.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class AbyssalConfig {
    public static final ForgeConfigSpec COMMON_SPEC;
    public static final Common COMMON;
    public static final ForgeConfigSpec CLIENT_SPEC;
    public static final Client CLIENT;

    private AbyssalConfig() {
    }

    public static double scaledHealth(double baseHealth) {
        return baseHealth * (Double)AbyssalConfig.COMMON.bossHealthMultiplier.get();
    }

    public static float scaledDamage(float baseDamage) {
        return (float)((double)baseDamage * (Double)AbyssalConfig.COMMON.bossDamageMultiplier.get());
    }

    public static int scaledCooldown(int baseCooldown, boolean phaseTwo) {
        double multiplier = (Double)AbyssalConfig.COMMON.cooldownMultiplier.get();
        if (phaseTwo) {
            multiplier *= ((Double)AbyssalConfig.COMMON.phaseTwoCooldownMultiplier.get()).doubleValue();
        }
        return Math.max(1, (int)Math.round((double)baseCooldown * multiplier));
    }

    public static int scaledParticleCount(int baseCount) {
        if (baseCount <= 0) {
            return 0;
        }
        return switch ((ParticleQuality)((Object)AbyssalConfig.COMMON.particleQuality.get())) {
            default -> throw new IncompatibleClassChangeError();
            case OFF -> 0;
            case LOW -> Math.max(1, (int)Math.ceil((double)baseCount * 0.35));
            case NORMAL -> baseCount;
            case HIGH -> Math.max(baseCount, (int)Math.ceil((double)baseCount * 1.35));
        };
    }

    public static boolean shouldEmitDetailParticle(long gameTime, int normalInterval) {
        ParticleQuality quality = (ParticleQuality)((Object)AbyssalConfig.COMMON.particleQuality.get());
        if (quality == ParticleQuality.OFF) {
            return false;
        }
        int interval = switch (quality) {
            default -> throw new IncompatibleClassChangeError();
            case LOW -> normalInterval * 2;
            case NORMAL -> normalInterval;
            case HIGH -> Math.max(1, normalInterval / 2);
            case OFF -> Integer.MAX_VALUE;
        };
        return interval <= 1 || gameTime % (long)interval == 0L;
    }

    static {
        ForgeConfigSpec.Builder commonBuilder = new ForgeConfigSpec.Builder();
        COMMON = new Common(commonBuilder);
        COMMON_SPEC = commonBuilder.build();
        ForgeConfigSpec.Builder clientBuilder = new ForgeConfigSpec.Builder();
        CLIENT = new Client(clientBuilder);
        CLIENT_SPEC = clientBuilder.build();
    }

    public static final class Common {
        public final ForgeConfigSpec.DoubleValue bossHealthMultiplier;
        public final ForgeConfigSpec.DoubleValue bossDamageMultiplier;
        public final ForgeConfigSpec.DoubleValue cooldownMultiplier;
        public final ForgeConfigSpec.DoubleValue phaseTwoCooldownMultiplier;
        public final ForgeConfigSpec.BooleanValue allowTerrainChanges;
        public final ForgeConfigSpec.EnumValue<ParticleQuality> particleQuality;
        public final ForgeConfigSpec.IntValue altarSummonTicks;
        public final ForgeConfigSpec.IntValue altarCooldownTicks;
        public final ForgeConfigSpec.BooleanValue altarConsumesCatalyst;
        public final ForgeConfigSpec.BooleanValue altarBuildsRitualSite;
        public final ForgeConfigSpec.IntValue altarRitualRadius;
        public final ForgeConfigSpec.IntValue entranceInvulnerableTicks;

        private Common(ForgeConfigSpec.Builder builder) {
            builder.push("boss");
            this.bossHealthMultiplier = builder.comment("Multiplier applied to the Abyssal Corrupter's max health.").defineInRange("bossHealthMultiplier", 1.0, 0.1, 20.0);
            this.bossDamageMultiplier = builder.comment("Multiplier applied to configured boss skill damage.").defineInRange("bossDamageMultiplier", 1.0, 0.1, 20.0);
            this.cooldownMultiplier = builder.comment("Multiplier applied to boss skill cooldowns. Lower values make skills happen more often.").defineInRange("cooldownMultiplier", 1.0, 0.25, 5.0);
            this.phaseTwoCooldownMultiplier = builder.comment("Extra cooldown multiplier used below 60% health.").defineInRange("phaseTwoCooldownMultiplier", 0.86, 0.25, 2.0);
            this.allowTerrainChanges = builder.comment("If false, skills keep their hit logic but avoid temporary terrain replacement.").define("allowTerrainChanges", true);
            builder.pop();
            builder.push("visuals");
            this.particleQuality = builder.comment("Server-side particle packet quality for boss effects.").defineEnum("particleQuality", (Enum)ParticleQuality.NORMAL);
            builder.pop();
            builder.push("summoning");
            this.altarSummonTicks = builder.comment("Duration of the altar summoning sequence in ticks.").defineInRange("altarSummonTicks", 100, 20, 400);
            this.altarCooldownTicks = builder.comment("Cooldown after a successful altar summon in ticks.").defineInRange("altarCooldownTicks", 1200, 0, 72000);
            this.altarConsumesCatalyst = builder.comment("If true, survival players must spend an echo shard to activate the altar.").define("altarConsumesCatalyst", false);
            this.altarBuildsRitualSite = builder.comment("If true and terrain changes are allowed, activating the altar builds a small abyssal ritual site around it.").define("altarBuildsRitualSite", true);
            this.altarRitualRadius = builder.comment("Radius of the generated abyssal ritual site around the altar.").defineInRange("altarRitualRadius", 60, 60, 96);
            this.entranceInvulnerableTicks = builder.comment("Short invulnerable entrance time applied after altar summoning.").defineInRange("entranceInvulnerableTicks", 80, 0, 200);
            builder.pop();
        }
    }

    public static enum ParticleQuality {
        OFF,
        LOW,
        NORMAL,
        HIGH;

    }

    public static final class Client {
        public final ForgeConfigSpec.BooleanValue screenShakeEnabled;
        public final ForgeConfigSpec.DoubleValue screenShakeStrength;
        public final ForgeConfigSpec.DoubleValue entranceDarknessStrength;
        public final ForgeConfigSpec.BooleanValue phaseTwoHudTint;

        private Client(ForgeConfigSpec.Builder builder) {
            builder.push("visuals");
            this.screenShakeEnabled = builder.comment("Enable client camera shake from boss skills.").define("screenShakeEnabled", true);
            this.screenShakeStrength = builder.comment("Camera shake strength multiplier.").defineInRange("screenShakeStrength", 1.0, 0.0, 3.0);
            this.entranceDarknessStrength = builder.comment("Visual darkness strength used by the altar entrance sequence.").defineInRange("entranceDarknessStrength", 0.55, 0.0, 1.0);
            this.phaseTwoHudTint = builder.comment("Enable stronger boss bar coloring below 60% health.").define("phaseTwoHudTint", true);
            builder.pop();
        }
    }
}

