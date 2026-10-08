package com.groid.cinematics;

import net.minecraftforge.common.ForgeConfigSpec;

/** {@code config/groidcinematics-common.toml}: the server's kill switches, in case a scene misbehaves in production. */
public final class CineConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue ENABLED;
    public static final ForgeConfigSpec.DoubleValue RANGE;
    public static final ForgeConfigSpec.BooleanValue IGNIS;
    public static final ForgeConfigSpec.BooleanValue MONSTROSITY;
    public static final ForgeConfigSpec.BooleanValue HARBINGER;
    public static final ForgeConfigSpec.BooleanValue REMNANT;
    public static final ForgeConfigSpec.BooleanValue ROARING;
    public static final ForgeConfigSpec.BooleanValue SCYLLA;
    public static final ForgeConfigSpec.BooleanValue MALEDICTUS;
    public static final ForgeConfigSpec.BooleanValue HELVAR;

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
        MONSTROSITY = b.comment("The Netherite Monstrosity: the Charter (its waking).").define("monstrosity", true);
        HARBINGER = b.comment("The Harbinger: Boot (a Nether Star offered to the dormant machine, and its power-up).").define("harbinger", true);
        REMNANT = b.comment("The Ancient Remnant: The Dry One (the Necklace of the Desert given to the sleeping Titan, or it being woken otherwise).").define("remnant", true);
        ROARING = b.comment("The Roaring Knight: Aura (it steps out of the Dark World and stands in its power, every time one joins the world, a re-formed one included).").define("roaring", true);
        SCYLLA = b.comment("Scylla: the Tide Wakes, the Tide Rises (2/3 health), the Deep Stirs (1/3 health), Tide Stilled (death).").define("scylla", true);
        MALEDICTUS = b.comment("Maledictus: the Rising (a Cursed Tombstone lit, or him joining the world), and his death.").define("maledictus", true);
        b.pop();
        b.push("block_factorys_bosses");
        HELVAR = b.comment("Helvar: the Ledger of the Kept (walking into his hall), Not Yet (his first life ends), Entered (his death).",
                        "Also puts a re-formed Helvar (Entity Respawner) back on his dais, at his configured health, waiting.")
                .define("helvar", true);
        b.pop();
        SPEC = b.build();
    }

    private CineConfig() {}

    public static boolean on(ForgeConfigSpec.BooleanValue boss) {
        return ENABLED.get() && boss.get();
    }
}
