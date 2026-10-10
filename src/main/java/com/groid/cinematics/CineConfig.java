package com.groid.cinematics;

import net.minecraftforge.common.ForgeConfigSpec;

/** {@code config/groidcinematics-common.toml}: the server's kill switches, in case a scene misbehaves in production. */
public final class CineConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue ENABLED;
    public static final ForgeConfigSpec.DoubleValue RANGE;
    public static final ForgeConfigSpec.BooleanValue BARKS;
    public static final ForgeConfigSpec.BooleanValue HELVAR_FACE;
    public static final ForgeConfigSpec.DoubleValue BANNER_CHANCE;
    public static final ForgeConfigSpec.DoubleValue ROGUE_CHANCE;
    public static final ForgeConfigSpec.DoubleValue HOST_CHANCE;
    public static final ForgeConfigSpec.DoubleValue RIDER_CHANCE;
    public static final ForgeConfigSpec.BooleanValue HELVAR_WATCH;
    public static final ForgeConfigSpec.BooleanValue CAMP_CLAIMS;
    public static final ForgeConfigSpec.BooleanValue IGNIS;
    public static final ForgeConfigSpec.BooleanValue MONSTROSITY;
    public static final ForgeConfigSpec.BooleanValue HARBINGER;
    public static final ForgeConfigSpec.BooleanValue REMNANT;
    public static final ForgeConfigSpec.BooleanValue ROARING;
    public static final ForgeConfigSpec.BooleanValue SCYLLA;
    public static final ForgeConfigSpec.BooleanValue MALEDICTUS;
    public static final ForgeConfigSpec.BooleanValue LEVIATHAN;
    public static final ForgeConfigSpec.BooleanValue HELVAR;
    public static final ForgeConfigSpec.BooleanValue IMMORTAL;
    public static final ForgeConfigSpec.BooleanValue LUXTRUCTOSAURUS;
    public static final ForgeConfigSpec.BooleanValue OBLITERATOR;
    public static final ForgeConfigSpec.BooleanValue AZAZEL;
    public static final ForgeConfigSpec.BooleanValue AZAZEL_TRUE;
    public static final ForgeConfigSpec.BooleanValue HADEAN;
    public static final ForgeConfigSpec.BooleanValue FAIRKEEPERS;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("scenes");
        ENABLED = b.comment("Play boss cutscenes at all. Off: every boss behaves exactly as its mod made it.").define("enabled", true);
        RANGE = b.comment("Players within this many blocks of a scene watch it (and are held still and kept from harm through it).")
                .defineInRange("range", 64.0, 8.0, 160.0);
        BARKS = b.comment("Bosses speak in the fight itself (a taunt when struck, now and then, when a player falls, near their end).").define("barks", true);
        HELVAR_WATCH = b.comment("Helvar speaks when a Sanctum's Treacherous Candle is relit, held or lost, and now and then a rogue soul of his rises.").define("helvarWatches", true);
        BANNER_CHANCE = b.comment("Chance that a natural undead spawn carries Helvar's banner (it empowers undead near it and raises more; 0 turns it off).")
                .defineInRange("helvarBannerChance", 0.04, 0.0, 1.0);
        ROGUE_CHANCE = b.comment("Each second, the chance Helvar raises a rogue soul for a player carrying summoner scrolls (at night or in the Nether; 0 turns it off).")
                .defineInRange("helvarRogueChance", 0.0004, 0.0, 1.0);
        HOST_CHANCE = b.comment("Each second, the chance Helvar's host (his army) is sent for a player who has summoned the Wither (on the surface of the Overworld; at most one an hour). 0 turns it off.")
                .defineInRange("helvarHostChance", 0.0005, 0.0, 1.0);
        RIDER_CHANCE = b.comment("Each second, per hundred heat (every one of his host a player kills warms them), the chance Helvar sends a Soul Rider for them (at night or in the Nether; at most one every 25 minutes; 0 turns it off).")
                .defineInRange("helvarRiderChance", 0.004, 0.0, 1.0);
        CAMP_CLAIMS = b.comment("Helvar has claimed ground out in the world: exploring far from spawn, you find his camps (a planted Standard, banners, a garrison) without a host having to plant them. Off: camps only come from hosts.")
                .define("helvarCampClaims", true);
        HELVAR_FACE = b.comment("His face may flash on screen for a moment when he speaks (off: never).").define("helvarFace", true);
        b.pop();
        b.push("cataclysm");
        IGNIS = b.comment("Ignis: the Rekindling (altar summon), Soulfire (2/3 health), No Quarter (1/3 health), the Extinguished Fire (death).")
                .define("ignis", true);
        MONSTROSITY = b.comment("The Netherite Monstrosity: the Charter (its waking).").define("monstrosity", true);
        HARBINGER = b.comment("The Harbinger: Boot (a Nether Star offered to the dormant machine, and its power-up).").define("harbinger", true);
        REMNANT = b.comment("The Ancient Remnant: The Dry One (the Necklace of the Desert given to the sleeping Titan, or it being woken otherwise).").define("remnant", true);
        ROARING = b.comment("The Roaring Knight: the Unsealing (the Dark World frees it from the Builders' blade: every fight, however the Knight comes into the world).").define("roaring", true);
        SCYLLA = b.comment("Scylla: the Tide Wakes, the Tide Rises (2/3 health), the Deep Stirs (1/3 health), Tide Stilled (death).").define("scylla", true);
        MALEDICTUS = b.comment("Maledictus: the Rising (a Cursed Tombstone lit, or him joining the world), and his death.").define("maledictus", true);
        LEVIATHAN = b.comment("The Leviathan: the Awakening (an Abyssal Sacrifice on an Altar of Abyss, or it joining the world).").define("leviathan", true);
        b.pop();
        b.push("eeeabsmobs");
        IMMORTAL = b.comment("The Immortal: the Ward Wakes (right-clicked awake, a re-formed one included), the Land Held (stage two), the Land Taken (death).").define("immortal", true);
        b.pop();
        b.push("alexscaves");
        LUXTRUCTOSAURUS = b.comment("The Luxtructosaurus: the Bone King Wakes (summoned at a volcano, or any other way), the Mountain Speaks (its enrage roar), the Bone King Falls (death).").define("luxtructosaurus", true);
        b.pop();
        b.push("legendary_monsters");
        OBLITERATOR = b.comment("The Obliterator: the Doom Approaches (an Eye Crystal in the Teleport Machine, or it joining the world), its second and third phases, and its end.")
                .define("obliterator", true);
        b.pop();
        b.push("netherman");
        AZAZEL = b.comment("The Divine Chariot (Azazel's mind): the Descent (every summon and re-form) and the Mind Broken (its death, which also unlocks the Fallen Gems ledger flag).")
                .define("azazel", true);
        AZAZEL_TRUE = b.comment("The True Azazel (his body, in the Maze): the Sleeper Wakes (his mask used on him), the choice (Bow or Refuse), two phases and the Hand Opens (his death).")
                .define("azazel_true", true);
        b.pop();
        b.push("dungeonnowloading");
        FAIRKEEPERS = b.comment("The Fairkeepers, Boros and Ouros: the Duel of Duality (a Serpent Caller woken, by the Redstone Idol or any other way).")
                .define("fairkeepers", true);
        b.pop();
        b.push("hadean_breathe");
        HADEAN = b.comment("The Hadean Enforcer: the Last Oath (the Enforcer Altar, or him joining the world any other way) and the Gate Holds (his death).")
                .define("hadean", true);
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
