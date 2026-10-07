package com.groid.cinematics;

import net.minecraftforge.common.ForgeConfigSpec;

/** {@code config/groidcinematics-common.toml}: the server's kill switches, in case a scene misbehaves in production. */
public final class CineConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue ENABLED;
    public static final ForgeConfigSpec.DoubleValue RANGE;
    public static final ForgeConfigSpec.BooleanValue IGNIS;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("scenes");
        ENABLED = b.comment("Play boss cutscenes at all. Off: every boss behaves exactly as its mod made it.").define("enabled", true);
        RANGE = b.comment("Players within this many blocks of a scene watch it (and are held still and kept from harm through it).")
                .defineInRange("range", 64.0, 8.0, 160.0);
        b.pop();
        b.push("cataclysm");
        IGNIS = b.comment("Ignis: the Rekindling (altar summon), Soulfire (2/3 health), No Quarter (1/3 health), the Extinguished Fire (death).")
                .define("ignis", true);
        b.pop();
        SPEC = b.build();
    }

    private CineConfig() {}

    public static boolean on(ForgeConfigSpec.BooleanValue boss) {
        return ENABLED.get() && boss.get();
    }
}
