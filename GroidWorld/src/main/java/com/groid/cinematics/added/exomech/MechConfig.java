/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraftforge.common.ForgeConfigSpec
 *  net.minecraftforge.common.ForgeConfigSpec$BooleanValue
 *  net.minecraftforge.common.ForgeConfigSpec$Builder
 *  net.minecraftforge.common.ForgeConfigSpec$DoubleValue
 *  net.minecraftforge.common.ForgeConfigSpec$IntValue
 */
package com.groid.cinematics.added.exomech;

import com.groid.cinematics.added.exomech.PressureRules;
import java.util.List;
import net.minecraftforge.common.ForgeConfigSpec;

public final class MechConfig {
    private static final ForgeConfigSpec.Builder B = new ForgeConfigSpec.Builder();
    public static final Boss ARES = new Boss("ares", "\u963f\u745e\u65af", 0.72, 32.0, 240);
    public static final Boss ARTEMIS = new Boss("artemis", "\u963f\u5c14\u5fd2\u5f25\u65af", 1.12, 30.0, 180);
    public static final Boss APOLLO = new Boss("apollo", "\u963f\u6ce2\u7f57", 1.12, 27.0, 128);
    public static final Boss THANATOS = new Boss("thanatos", "\u5854\u7eb3\u6258\u65af", 1.18, 35.0, 140);
    public static final Skill ARES_LASER = new Skill("ares.laser", "\u956d\u5c04\u70ae", 7.0, 80, 28, 8, 1.4, 48.0, 0, 0.28);
    public static final Skill ARES_PLASMA = new Skill("ares.plasma", "\u7b49\u79bb\u5b50\u88c2\u89e3\u70ae", 5.0, 80, 28, 40, 0.48, 0.0, 8, 0.0);
    public static final Skill ARES_TESLA = new Skill("ares.tesla", "\u7279\u65af\u62c9\u8fde\u9501\u7535\u5f27", 5.0, 80, 24, 130, 0.34, 24.0, 0, 0.12);
    public static final Skill ARES_NUKE = new Skill("ares.nuke", "\u9ad8\u65af\u6838\u5f39", 8.0, 80, 72, 30, 0.5, 4.0, 0, 0.0);
    public static final Skill ARES_STRIKE = new Skill("ares.ground_strike", "\u5730\u9762\u8f70\u51fb", 7.0, 240, 32, 10, 0.0, 2.0, 3, 0.0);
    public static final Skill ARES_SWEEP = new Skill("ares.rotating_beam", "\u65cb\u8f6c\u6fc0\u5149", 8.0, 240, 60, 200, 0.65, 42.0, 4, 0.32);
    public static final Skill ARTEMIS_LASER = new Skill("artemis.laser", "\u6247\u5f62\u6fc0\u5149", 4.0, 20, 0, 110, 1.65, 1.8, 3, 0.0);
    public static final Skill ARTEMIS_SWEEP = new Skill("artemis.thermal_beam", "\u70ed\u80fd\u626b\u5c04", 7.0, 180, 44, 116, 1.03, 52.0, 0, 0.32);
    public static final Skill ARTEMIS_DASH = new Skill("artemis.dash", "\u9884\u7784\u51b2\u523a", 5.0, 62, 22, 20, 1.85, 31.0, 3, 0.0);
    public static final Skill ARTEMIS_CONTACT = new Skill("artemis.contact", "\u673a\u4f53\u63a5\u89e6", 5.0, 0, 0, 0, 0.0, 0.0, 0, 0.0);
    public static final Skill APOLLO_PLASMA = new Skill("apollo.plasma", "\u5206\u88c2\u5f39", 4.0, 26, 0, 40, 0.72, 0.0, 4, 0.0);
    public static final Skill APOLLO_ROCKET = new Skill("apollo.rocket", "\u8ffd\u8e2a\u706b\u7bad", 4.0, 52, 20, 110, 0.68, 0.0, 0, 0.0);
    public static final Skill APOLLO_DASH = new Skill("apollo.dash", "\u9884\u7784\u51b2\u523a", 5.0, 62, 22, 20, 1.85, 31.0, 2, 0.0);
    public static final Skill APOLLO_RING = new Skill("apollo.dash_ring", "\u51b2\u523a\u5f39\u73af", 4.0, 1, 0, 110, 0.7, 0.0, 6, 0.0);
    public static final Skill APOLLO_CONTACT = new Skill("apollo.contact", "\u673a\u4f53\u63a5\u89e6", 5.0, 0, 0, 0, 0.0, 0.0, 0, 0.0);
    public static final Skill DRAGON_DASH = new Skill("thanatos.dive", "\u4fef\u51b2\u649e\u51fb", 7.0, 70, 24, 26, 1.6, 37.0, 0, 0.0);
    public static final Skill DRAGON_WAVE = new Skill("thanatos.ground_wave", "\u5730\u9762\u51b2\u51fb\u6ce2", 6.0, 1, 26, 32, 0.0, 16.0, 0, 0.45);
    public static final Skill DRAGON_SEGMENT = new Skill("thanatos.segment_beams", "\u4f53\u8282\u53cc\u675f", 5.0, 100, 24, 4, 0.0, 2.6, 8, 0.18);
    public static final Skill DRAGON_BEAM = new Skill("thanatos.converging_beam", "\u9f99\u9996\u6c47\u805a", 10.0, 140, 60, 40, 0.012, 50.0, 0, 0.85);
    public static final Skill DRAGON_DEATHRAY = new Skill("thanatos.annihilation_laser", "\u7329\u7ea2\u6b7c\u706d\u6fc0\u5149", 12.0, 260, 70, 100, 0.008, 144.0, 0, 2.6);
    public static final Skill DRAGON_CONTACT = new Skill("thanatos.contact", "\u5934\u90e8\u63a5\u89e6", 7.0, 0, 0, 0, 0.0, 0.0, 0, 0.0);
    public static final Skill DRAGON_BODY = new Skill("thanatos.body_contact", "\u4f53\u8282\u63a5\u89e6", 5.0, 0, 0, 0, 0.0, 0.0, 0, 0.0);
    public static final Pressure PRESSURE = new Pressure();
    public static final Phases PHASES = new Phases();
    public static final Wrath WRATH = new Wrath();
    public static final ForgeConfigSpec SPEC = B.build();

    private MechConfig() {
    }

    private static ForgeConfigSpec.IntValue integer(String key, String note, int value, int min, int max) {
        return B.comment(note).translation("config.starmech." + key).defineInRange(key, value, min, max);
    }

    private static ForgeConfigSpec.DoubleValue number(String key, String note, double value, double min, double max) {
        return B.comment(note).translation("config.starmech." + key).defineInRange(key, value, min, max);
    }

    public static Boss boss(int variant) {
        return variant == 0 ? ARES : (variant == 1 ? ARTEMIS : (variant == 3 ? APOLLO : THANATOS));
    }

    public static final class Boss {
        public final ForgeConfigSpec.DoubleValue flightSpeed;
        public final ForgeConfigSpec.DoubleValue orbitRadius;
        public final ForgeConfigSpec.IntValue cruiseTicks;

        Boss(String key, String label, double speed, double radius, int cruise) {
            B.comment(label + "\uff1a\u673a\u52a8\u548c\u666e\u901a\u653b\u51fb\u9636\u6bb5\u3002\u65f6\u95f4\u5355\u4f4d\u4e3a\u523b\uff0c20\u523b=1\u79d2\uff1b\u8ddd\u79bb\u5355\u4f4d\u4e3a\u683c\u3002").translation("config.starmech." + key).push(key);
            this.flightSpeed = MechConfig.number("flight_speed", "\u5de1\u822a\u98de\u884c\u901f\u5ea6\uff08\u683c/\u523b\uff09\uff0c\u901f\u5ea6\u4e0e\u7f13\u6162\u6548\u679c\u4f1a\u7ee7\u7eed\u4fee\u6b63\u3002", speed, 0.05, 4.0);
            this.orbitRadius = MechConfig.number("orbit_radius", "\u56f4\u7ed5\u73a9\u5bb6\u4ea4\u6218\u8ddd\u79bb\u7684\u57fa\u7840\u503c\uff0c\u5b9e\u9645\u4e580.6\u5e76\u9650\u5236\u5728\u4ea4\u6218\u8ddd\u79bb\u5e26\u5185\u3002", radius, 18.0, 70.0);
            this.cruiseTicks = key.equals("ares") ? null : MechConfig.integer("cruise_ticks", "\u666e\u901a\u9636\u6bb5\u65f6\u957f\uff1b\u963f\u5c14\u5fd2\u5f25\u65af\u4e8c\u5f62\u6001\u6539\u7528\u70ed\u80fd\u675f\u95f4\u9694\u3002", cruise, 20, 2400);
            B.pop();
        }
    }

    public static final class Skill {
        public final ForgeConfigSpec.BooleanValue enabled;
        private final ForgeConfigSpec.DoubleValue damage;
        private final ForgeConfigSpec.DoubleValue speed;
        private final ForgeConfigSpec.DoubleValue range;
        private final ForgeConfigSpec.DoubleValue width;
        private final ForgeConfigSpec.IntValue interval;
        private final ForgeConfigSpec.IntValue warning;
        private final ForgeConfigSpec.IntValue duration;
        private final ForgeConfigSpec.IntValue count;

        Skill(String key, String label, double dmg, int every, int warn, int active, double velocity, double reach, int shots, double thickness) {
            B.comment(label + "\uff1b\u672a\u5217\u51fa\u7684\u53c2\u6570\u4e0d\u9002\u7528\u4e8e\u8be5\u6280\u80fd\u3002\u4fee\u6539\u65f6\u95f4\u5efa\u8bae\u6218\u6597\u7ed3\u675f\u540e\u91cd\u65b0\u53ec\u5524\u3002").translation("config.starmech." + key).push(List.of(key.split("\\.")));
            this.enabled = B.comment("\u662f\u5426\u542f\u7528\u8be5\u6280\u80fd\uff1b\u5173\u95ed\u540e\u4e0d\u751f\u6210\u5bf9\u5e94\u653b\u51fb\u53ca\u9884\u8b66\u3002").translation("config.starmech.enabled").define("enabled", true);
            this.damage = MechConfig.number("damage", "\u5355\u6b21\u547d\u4e2d\u4f24\u5bb3\uff082\u70b9=1\u9897\u5fc3\uff09\uff0c0\u4e3a\u65e0\u4f24\u5bb3\uff1b\u529b\u91cf\u548c\u865a\u5f31\u7ee7\u7eed\u4fee\u6b63\u3002", dmg, 0.0, 2048.0);
            this.interval = every > 0 ? MechConfig.integer("interval_ticks", "\u57fa\u7840\u91ca\u653e\u95f4\u9694/\u9636\u6bb5\u65f6\u957f\uff1b\u6df7\u6218\u548c\u72c2\u66b4\u6309\u539f\u6709\u500d\u7387\u4fee\u6b63\u3002", every, 1, 2400) : null;
            this.warning = warn > 0 ? MechConfig.integer("warning_ticks", "\u84c4\u529b/\u9884\u8b66\u65f6\u957f\uff1b\u6838\u5f39\u4e3a\u5f15\u7206\u5ef6\u8fdf\uff0c\u7535\u5f27\u4e3a\u901a\u7535\u5ef6\u8fdf\uff0c\u706b\u7bad\u4e3a\u8ffd\u8e2a\u65f6\u957f\u3002", warn, 1, 1200) : null;
            ForgeConfigSpec.IntValue intValue = this.duration = active > 0 ? MechConfig.integer("duration_ticks", "\u91ca\u653e/\u98de\u884c\u65f6\u957f\uff1b\u88c2\u89e3\u5f39\u4e3a\u5206\u88c2\u5ef6\u8fdf\uff0c\u6838\u5f39\u4e3a\u521d\u59cb\u8ffd\u8e2a\u65f6\u957f\u3002", active, 1, 2400) : null;
            this.speed = velocity > 0.0 ? MechConfig.number("speed", "\u5f39\u901f/\u51b2\u523a\u901f\u5ea6\uff1b\u65cb\u8f6c\u675f\u4e3a\u5ea6/\u523b\uff0c\u9f99\u9996\u675f\u4e3a\u6bcf\u523b\u8ffd\u8e2a\u7cfb\u6570\uff1b\u7329\u7ea2\u6b7c\u706d\u675f\u6570\u503c\u4e584\u4e3a\u6700\u5927\u8ffd\u8e2a\u5f27\u5ea6/\u523b\uff08\u9ed8\u8ba4\u7ea61.83\u5ea6/\u523b\uff09\uff0c\u6570\u503c\u4e0a\u96500.035\u3002", velocity, 0.001, key.endsWith("annihilation_laser") ? 0.035 : (key.endsWith("converging_beam") ? 1.0 : 6.0)) : null;
            this.range = reach > 0.0 ? MechConfig.number("range", "\u675f\u957f/\u7206\u70b8\u534a\u5f84/\u7535\u5f27\u8fde\u7ebf\u8ddd\u79bb\uff1b\u6247\u5f62\u5f39\u4e3a\u6a2a\u5411\u95f4\u8ddd\uff0c\u51b2\u523a\u4e3a\u8131\u79bb\u8ddd\u79bb\uff0c\u4f53\u8282\u675f\u4e3a\u5206\u53c9\u504f\u79fb\u3002", reach, 0.1, key.endsWith("annihilation_laser") ? 256.0 : 96.0) : null;
            this.count = shots > 0 ? MechConfig.integer("count", "\u675f\u6570/\u5f39\u6570/\u51b2\u523a\u6b21\u6570\uff1b\u4f53\u8282\u53cc\u675f\u8868\u793a\u53d1\u5c04\u4f53\u8282\u95f4\u9694\uff08\u8d8a\u5c0f\u8d8a\u5bc6\uff09\u3002", shots, 1, key.endsWith("segment_beams") ? 101 : 16) : null;
            this.width = thickness > 0.0 ? MechConfig.number("width", "\u4f24\u5bb3\u5149\u675f\u534a\u5f84\u6216\u6ce2\u524d\u534a\u5bbd\uff1b\u6e32\u67d3\u4e0e\u547d\u4e2d\u4f7f\u7528\u76f8\u540c\u503c\u3002\u661f\u6d41\u80fd\u91cf\u4e3b\u70ae\u5c06\u6b64\u503c\u4e586\u4f5c\u4e3a\u6700\u5927\u534a\u5f84\uff08\u9650\u52366\u81f324\u683c\uff09\uff0c\u65e7\u7248\u7329\u7ea2\u675f\u4ecd\u6309\u539f\u500d\u7387\u3002", thickness, 0.02, 3.0) : null;
            B.pop(2);
        }

        public boolean on() {
            return (Boolean)this.enabled.get();
        }

        public float damage() {
            return ((Double)this.damage.get()).floatValue();
        }

        public int interval() {
            return this.interval == null ? 1 : (Integer)this.interval.get();
        }

        public int warning() {
            return this.warning == null ? 0 : (Integer)this.warning.get();
        }

        public int duration() {
            return this.duration == null ? 110 : (Integer)this.duration.get();
        }

        public double speed() {
            return this.speed == null ? 0.7 : (Double)this.speed.get();
        }

        public float range() {
            float value = this.range == null ? 0.0f : ((Double)this.range.get()).floatValue();
            return this == ARES_LASER || this == ARES_SWEEP || this == ARTEMIS_SWEEP || this == DRAGON_BEAM ? value * 1.75f : value;
        }

        public int count() {
            return this.count == null ? 1 : (Integer)this.count.get();
        }

        public float width() {
            return this.width == null ? 0.15f : ((Double)this.width.get()).floatValue();
        }

        public int interval(int phase, boolean berserk) {
            return Math.max(1, (int)Math.round((double)this.interval() * PHASES.interval(phase, berserk)));
        }
    }

    public static final class Pressure {
        public final ForgeConfigSpec.DoubleValue density;
        public final ForgeConfigSpec.DoubleValue cadence;
        public final ForgeConfigSpec.DoubleValue flightBoost;
        public final ForgeConfigSpec.DoubleValue dragonBoost;
        public final ForgeConfigSpec.DoubleValue dashBoost;
        public final ForgeConfigSpec.DoubleValue minDistance;
        public final ForgeConfigSpec.DoubleValue maxDistance;
        public final ForgeConfigSpec.DoubleValue altitude;
        public final ForgeConfigSpec.DoubleValue clearance;
        public final ForgeConfigSpec.DoubleValue pursuitBoost;
        public final ForgeConfigSpec.DoubleValue sweepTilt;
        public final ForgeConfigSpec.DoubleValue sweepSpeed;

        Pressure() {
            B.comment("\u8fd1\u8ddd\u4ea4\u6218\uff1b\u65e7\u5b58\u6863\u4fdd\u7559\u539f\u53c2\u6570\u3002\u6c34\u5e73\u8ddd\u79bb\u3001\u5de1\u822a\u534a\u5f84\u4e0e\u51b2\u523a\u540e\u64a4\u8ddd\u79bb\u7edf\u4e00\u4e580.6\uff0c\u9ad8\u5ea6\u4e0e\u79bb\u5730\u9ad8\u5ea6\u4e580.5\uff1b\u6fc0\u5149\u5c04\u7a0b\u548c\u5f39\u5e55\u5927\u5c0f\u4e0d\u53d8\u3002").push("pressure");
            this.density = MechConfig.number("density_multiplier", "\u6247\u5f62\u5f39\u3001\u5206\u88c2\u5f39\u3001\u5f39\u73af\u548c\u65cb\u8f6c\u675f\u6570\u91cf\u500d\u7387\uff1b\u4f53\u8282\u53d1\u5c04\u95f4\u8ddd\u53cd\u5411\u7f29\u5c0f\u3002", 1.75, 1.0, 3.0);
            this.cadence = MechConfig.number("interval_multiplier", "\u666e\u901a\u5f39\u5e55\u95f4\u9694\u500d\u7387\uff1b\u9884\u8b66\u4e0d\u4f1a\u88ab\u538b\u7f29\uff0c\u8d8a\u5c0f\u8d8a\u5bc6\u96c6\u3002", 0.72, 0.35, 2.0);
            this.flightBoost = MechConfig.number("flight_multiplier", "\u963f\u745e\u65af\u4e0e\u53cc\u5b50\u7684\u5de1\u822a\u901f\u5ea6\u500d\u7387\u3002", 1.25, 0.5, 3.0);
            this.dragonBoost = MechConfig.number("dragon_flight_multiplier", "\u5854\u7eb3\u6258\u65af\u5de1\u822a\u901f\u5ea6\u500d\u7387\u3002", 1.75, 0.5, 3.0);
            this.dashBoost = MechConfig.number("dragon_dash_multiplier", "\u5854\u7eb3\u6258\u65af\u7a7a\u4e2d\u7a81\u88ad\u901f\u5ea6\u500d\u7387\u3002", 1.6, 0.5, 3.0);
            this.minDistance = MechConfig.number("minimum_distance", "\u6700\u5c0f\u6c34\u5e73\u4ea4\u6218\u8ddd\u79bb\u7684\u57fa\u7840\u503c\uff0c\u5b9e\u9645\u4e580.6\uff1b\u9ed8\u8ba410.8\u683c\u3002", 18.0, 12.0, 36.0);
            this.maxDistance = MechConfig.number("maximum_distance", "\u8ffd\u51fb\u8ddd\u79bb\u7684\u57fa\u7840\u503c\uff0c\u5b9e\u9645\u4e580.6\uff1b\u9ed8\u8ba428.8\u683c\uff0c\u5b9e\u9645\u81f3\u5c11\u6bd4\u6700\u5c0f\u8ddd\u79bb\u59278\u683c\u3002", 48.0, 28.0, 96.0);
            this.altitude = MechConfig.number("hover_height", "\u5de1\u822a\u76f8\u5bf9\u76ee\u6807\u9ad8\u5ea6\u7684\u57fa\u7840\u503c\uff0c\u5b9e\u9645\u4e580.5\uff1b\u9ed8\u8ba46\u683c\u3002", 12.0, 8.0, 32.0);
            this.clearance = MechConfig.number("ground_clearance", "\u76f8\u5bf9\u76ee\u6807\u4e0e\u5730\u5f62\u6700\u4f4e\u79bb\u5730\u9ad8\u5ea6\u7684\u57fa\u7840\u503c\uff0c\u5b9e\u9645\u4e580.5\uff1b\u9ed8\u8ba44\u683c\u3002", 8.0, 5.0, 24.0);
            this.pursuitBoost = MechConfig.number("pursuit_multiplier", "\u76ee\u6807\u8d85\u51fa\u6700\u5927\u4ea4\u6218\u8ddd\u79bb\u65f6\u7684\u8ffd\u8d76\u901f\u5ea6\u500d\u7387\u3002", 2.5, 1.0, 4.0);
            this.sweepTilt = MechConfig.number("sweep_tilt_degrees", "\u4e09\u7ef4\u65cb\u8f6c\u675f\u4e0a\u4e0b\u4ea4\u9519\u626b\u63a0\u7684\u4fef\u4ef0\u5e45\u5ea6\u3002", 24.0, 5.0, 50.0);
            this.sweepSpeed = MechConfig.number("sweep_speed_multiplier", "\u65cb\u8f6c\u675f\u89d2\u901f\u5ea6\u500d\u7387\uff1b\u4fdd\u7559\u5b8c\u6574\u9884\u8b66\u3002", 3.0, 1.0, 5.0);
            B.pop();
        }

        public double minimum() {
            return (Double)this.minDistance.get() * 0.6;
        }

        public double maximum() {
            return Math.max(this.minimum() + 8.0, (Double)this.maxDistance.get() * 0.6);
        }

        public double orbit(double requested) {
            return PressureRules.radius(requested * 0.6, this.minimum(), this.maximum());
        }

        public double altitude() {
            return (Double)this.altitude.get() * 0.5;
        }

        public double clearance() {
            return (Double)this.clearance.get() * 0.5;
        }

        public int shots(int base, int limit) {
            return Math.min(limit, Math.max(1, (int)Math.ceil((double)base * (Double)this.density.get())));
        }

        public int interval(int base) {
            return Math.max(1, (int)Math.round((double)base * (Double)this.cadence.get()));
        }

        public double flight(int variant) {
            return (variant == 2 ? (Double)this.dragonBoost.get() : (Double)this.flightBoost.get()) * 1.35;
        }
    }

    public static final class Phases {
        public final ForgeConfigSpec.DoubleValue mixedSpeed;
        public final ForgeConfigSpec.DoubleValue finalSpeed;
        public final ForgeConfigSpec.DoubleValue finalDamage;
        public final ForgeConfigSpec.DoubleValue finalInterval;

        Phases() {
            B.comment("\u4e03\u9636\u6bb5\u6218\u6597\u500d\u7387\uff1b\u4e0d\u7f29\u77ed\u6280\u80fd\u7684\u5b8c\u6574\u9884\u8b66\u3002\u7b2c\u4e09\u9636\u6bb5\u4ec5\u4fdd\u7559\u57fa\u7840\u706b\u529b\u3002").push("phases");
            this.mixedSpeed = MechConfig.number("mixed_speed_multiplier", "\u7b2c\u4e09\u9636\u6bb5\u5168\u90e8\u673a\u4f53\u7684\u5de1\u822a\u548c\u51b2\u523a\u901f\u5ea6\u500d\u7387\u3002", 0.68, 0.1, 1.0);
            this.finalSpeed = MechConfig.number("final_speed_multiplier", "\u7b2c\u4e03\u9636\u6bb5\u989d\u5916\u5de1\u822a\u548c\u51b2\u523a\u901f\u5ea6\u500d\u7387\u3002", 1.5, 1.0, 3.0);
            this.finalDamage = MechConfig.number("final_damage_multiplier", "\u7b2c\u4e03\u9636\u6bb5\u5168\u90e8\u6280\u80fd\u7684\u4f24\u5bb3\u500d\u7387\u3002", 1.25, 1.0, 4.0);
            this.finalInterval = MechConfig.number("final_interval_multiplier", "\u7b2c\u4e03\u9636\u6bb5\u666e\u901a\u5c04\u51fb\u4e0e\u5de1\u822a\u7b49\u5f85\u95f4\u9694\u500d\u7387\uff1b\u4ecd\u4fdd\u7559\u5b8c\u6574\u9884\u8b66\u3002", 0.5, 0.2, 1.0);
            B.pop();
        }

        public double movement(int phase) {
            return phase == 3 ? (Double)this.mixedSpeed.get() : (phase == 7 ? (Double)this.finalSpeed.get() : 1.0);
        }

        public double interval(int phase, boolean berserk) {
            return phase == 3 ? 1.35 : (phase == 7 ? (Double)this.finalInterval.get() : (berserk ? 0.72 : 1.0));
        }
    }

    public static final class Wrath {
        public final ForgeConfigSpec.BooleanValue enabled;
        public final ForgeConfigSpec.BooleanValue sharedTwins;
        public final ForgeConfigSpec.BooleanValue segmentArmor;

        Wrath() {
            B.comment("\u5de8\u68b0\u4e4b\u6012\u4e09\u7ef4\u7f16\u6392\uff1b\u5efa\u8bae\u7ed3\u675f\u6218\u6597\u540e\u4fee\u6539\uff0c\u5173\u95ed\u53ef\u6062\u590d\u65e7\u7248\u72ec\u7acb\u5faa\u73af\u3002").push("wrath");
            this.enabled = B.translation("config.starmech.wrath_enabled").define("enabled", true);
            this.sharedTwins = B.comment("\u53cc\u5b50\u6309\u4e24\u53f0\u6700\u5927\u751f\u547d\u603b\u548c\u7ec4\u6210\u5171\u4eab\u8840\u6c60\uff1b\u4fdd\u7559\u5404\u81ea\u751f\u547d\u914d\u7f6e\u3002").translation("config.starmech.shared_twins").define("shared_twins", true);
            this.segmentArmor = B.comment("\u9f99\u8eab\u4f53\u8282\u6309\u5f00\u7532\u7a0b\u5ea6\u51cf\u4f24\uff1b\u5934\u90e8\u4e0d\u989d\u5916\u51cf\u4f24\uff0c\u4e0d\u8bbe\u7f6e\u8840\u91cf\u9636\u6bb5\u9501\u3002").translation("config.starmech.segment_armor").define("segment_armor", true);
            B.pop();
        }
    }
}

