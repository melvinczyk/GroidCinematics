package com.groid.cine;

import net.minecraftforge.common.ForgeConfigSpec;

/** {@code config/cinematicengine-common.toml}: who watches a scene, and whether far viewers are ferried to it. */
public final class EngineConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.DoubleValue RANGE;
    public static final ForgeConfigSpec.BooleanValue FERRY;
    public static final ForgeConfigSpec.IntValue FERRY_BEYOND;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("scenes");
        RANGE = b.comment("Players within this many blocks of a scene watch it (a mod may set its own range, as Groid World does with its own setting).")
                .defineInRange("range", 64.0, 8.0, 512.0);
        FERRY = b.comment("A scene that asks for viewers out of reach (another dimension, or farther than ferryBeyond) moves them to it for its length,",
                        "as an unseen, unharmed ghost, and puts them back exactly where they were after. Off: such viewers simply do not watch.")
                .define("ferry", true);
        FERRY_BEYOND = b.comment("A viewer of a ferrying scene this many blocks or more from where it is filmed is moved there (the chunks round a camera that far",
                        "from its player would not be loaded on their client).")
                .defineInRange("ferryBeyond", 96, 16, 4096);
        b.pop();
        SPEC = b.build();
    }

    private EngineConfig() {}
}
