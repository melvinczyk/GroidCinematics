package com.groid.cinematics;

import net.minecraftforge.common.ForgeConfigSpec;

/** {@code config/groidcinematics-common.toml}: the server's kill switches, in case a scene misbehaves in production. */
public final class CineConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue ENABLED;
    public static final ForgeConfigSpec.DoubleValue RANGE;
    public static final ForgeConfigSpec.BooleanValue BARKS;
    public static final ForgeConfigSpec.BooleanValue HELVAR_FACE;
    public static final ForgeConfigSpec.BooleanValue SOLO_HUD;
    public static final ForgeConfigSpec.ConfigValue<String> BOSS_DIR;
    public static final ForgeConfigSpec.IntValue ABANDON_MINUTES, GONE_SECONDS, AWAY_BLOCKS, DEATH_GRACE_SECONDS;
    public static final ForgeConfigSpec.EnumValue<com.groid.cinematics.boss.BossLedger.LegacyTimes> LEGACY_TIMES;
    public static final ForgeConfigSpec.BooleanValue FIGHT_RESULTS;
    public static final ForgeConfigSpec.DoubleValue BANNER_CHANCE;
    public static final ForgeConfigSpec.DoubleValue ROGUE_CHANCE;
    public static final ForgeConfigSpec.DoubleValue HOST_CHANCE;
    public static final ForgeConfigSpec.DoubleValue RIDER_CHANCE;
    public static final ForgeConfigSpec.BooleanValue HELVAR_WATCH;
    public static final ForgeConfigSpec.BooleanValue CAMP_CLAIMS, MOB_GRIEFING, ARMY_ROUT, VOICE_GATE;
    public static final ForgeConfigSpec.ConfigValue<java.util.List<? extends String>> ENVOY_BODIES, HEAT_KINDRED, SCROLL_BLACKLIST;
    public static final ForgeConfigSpec.DoubleValue ENVOY_HEALTH, ENVOY_DAMAGE, ENVOY_SPEED, ENVOY_ARMOR, ENVOY_KNOCKBACK_RESIST, ENVOY_DRAIN, HOST_DRAIN, RIDER_DRAIN,
            SANCTUM_CHANCE, BANNER_NETHER_MULT, ARMY_SIZE, ARMY_TONE, ARMY_HEAVY, CAMP_SCALE, DRAIN_CAP, ARMY_HARDNESS, CLONE_STRENGTH, WISP_WARMTH;
    public static final ForgeConfigSpec.BooleanValue CLONE_ENABLED;
    public static final ForgeConfigSpec.IntValue CLONE_FIRST_MINUTES, CLONE_HUNT_MINUTES;
    public static final ForgeConfigSpec.BooleanValue FETCHING_ENABLED, RIDER_HOUNDS;
    public static final ForgeConfigSpec.DoubleValue FETCHING_CHANCE;
    public static final ForgeConfigSpec.IntValue FETCHING_COOLDOWN_DAYS, FETCHING_HOUNDS, RIDER_HOUND_SECONDS;
    public static final ForgeConfigSpec.IntValue ENVOY_COOLDOWN_OVERWORLD, ENVOY_COOLDOWN_NETHER, SANCTUM_COOLDOWN, HEAT_KILL, HEAT_STANDARD, RIDER_MIN_HEAT,
            RIDER_COOLDOWN, HOST_COOLDOWN, HEAT_COOL, WISP_STAY, WISP_VISIT;
    public static final ForgeConfigSpec.BooleanValue HAND_CALLING, PAIMON, CARAVANS, DAWN_BELLS, PILGRIMS, SKY_WHEEL, HOLY_CULT;
    public static final ForgeConfigSpec.DoubleValue HAND_HARDNESS, HAND_CALLING_CHANCE, CARAVAN_CHANCE, PILGRIM_CHANCE;
    public static final ForgeConfigSpec.IntValue HAND_CALLING_MAX, HAND_RITE_SECONDS, HAND_CALLING_RADIUS, HAND_CALLING_GROW_SECONDS, HAND_CALLING_GUARDS, PAIMON_STRENGTH, LADDER_CALLED, LADDER_LORD, CULT_RAID_MINUTES;
    public static final ForgeConfigSpec.BooleanValue PALE_ENABLED, PALE_OMEN;
    public static final ForgeConfigSpec.BooleanValue POWER_SCALING;
    public static final ForgeConfigSpec.DoubleValue POWER_REFERENCE, POWER_MAX;
    public static final ForgeConfigSpec.IntValue PALE_MIN_HEAT, PALE_COOLDOWN;
    public static final ForgeConfigSpec.DoubleValue PALE_HEALTH, PALE_DAMAGE, PALE_DRAIN;
    public static final ForgeConfigSpec.DoubleValue BANNER_HEALTH, BANNER_DAMAGE, DRUM_RANGE, RIDER_DEBT_HEARTS;
    public static final ForgeConfigSpec.IntValue BANNER_ESCORT, BANNER_ESCORT_SECONDS, RIDER_DEBT_SECONDS, RIDER_MAX_DEBT,
            CAMP_MAX, CAMP_PATROL_SECONDS, CAMP_HEAVY_MAX, CAMP_SPACING, CAMP_MAX_STRENGTH, CAMP_GROW_DAYS, CLAIM_ONE_IN, CLAIM_FIRST_DAY;
    public static final ForgeConfigSpec.BooleanValue WISP, WISP_SENSES, WISP_LOG_UNKNOWN, WISP_VOICE, WISP_BRAIN, WISP_REVENGE;
    /** After the Enforcer (docs/post_enforcer.md): the Eye, the Ledger at dawn, Heralds, the King stirring, dreams. */
    public static final ForgeConfigSpec.BooleanValue REGARD_REQUIRED, EYE_ENABLED, DAWN_LEDGER, HERALDS, KING_STIRS, LEDGER_DREAMS;
    public static final ForgeConfigSpec.DoubleValue EYE_CHANCE, HERALD_CHANCE;
    public static final ForgeConfigSpec.IntValue EYE_SECONDS, EYE_HEAT_TICKS, EYE_COVER, EYE_BANNER_SECONDS, EYE_HOUND_SECONDS, KING_MINUTES;
    /** Memory orbs (docs/proposals/POST_AZAZEL.md): where they are found and how often. */
    public static final ForgeConfigSpec.BooleanValue MEMORY_REQUIRE_AZAZEL, ORB_CREATIVE_TAB;
    public static final ForgeConfigSpec.BooleanValue NULL_CRACKS, BEAST_ROAMING;
    public static final ForgeConfigSpec.DoubleValue NULL_CRACK_CHANCE, BEAST_ROAM_CHANCE;
    public static final ForgeConfigSpec.IntValue NULL_CRACK_COOLDOWN, BEAST_ROAM_NEARBY;
    public static final ForgeConfigSpec.IntValue ORB_FAR_OVERWORLD, ORB_FAR_NETHER, ORB_FAR_END, ORB_RATING_MAX, FAR_BORDER_OVERWORLD, FAR_RAMP;
    public static final ForgeConfigSpec.BooleanValue FAR_BORDER;
    public static final ForgeConfigSpec.DoubleValue ORB_RATING_STEP;
    public static final ForgeConfigSpec.DoubleValue LABYRINTH_CHANCE, DELVE_CHANCE, ORB_CHEST_CHANCE, ORB_UNQUIET_CHANCE, ORB_BOSS_CHANCE_MYTHIC, ORB_BOSS_CHANCE_ANCIENT, ORB_BOSS_CHANCE_ARTIFACT;
    public static final ForgeConfigSpec.BooleanValue IGNIS;
    public static final ForgeConfigSpec.BooleanValue MONSTROSITY;
    public static final ForgeConfigSpec.BooleanValue HARBINGER;
    public static final ForgeConfigSpec.BooleanValue REMNANT;
    public static final ForgeConfigSpec.BooleanValue ROARING, KAIZO;
    public static final ForgeConfigSpec.BooleanValue SCYLLA;
    public static final ForgeConfigSpec.BooleanValue MALEDICTUS;
    public static final ForgeConfigSpec.BooleanValue LEVIATHAN;
    public static final ForgeConfigSpec.BooleanValue HELVAR;
    public static final ForgeConfigSpec.BooleanValue IMMORTAL;
    public static final ForgeConfigSpec.BooleanValue REALM_WARDEN, REALM_WARDEN_FIGHT;
    public static final ForgeConfigSpec.BooleanValue NAMELESS_GUARDIAN, NAMELESS_GUARDIAN_FIGHT;
    public static final ForgeConfigSpec.BooleanValue TWISTED_WARDEN, TWISTED_WARDEN_FIGHT;
    public static final ForgeConfigSpec.BooleanValue LUXTRUCTOSAURUS;
    public static final ForgeConfigSpec.BooleanValue TREMORZILLA;
    public static final ForgeConfigSpec.DoubleValue TREMORZILLA_SCALE, DAGONZILLA_SCALE;
    public static final ForgeConfigSpec.IntValue DAGONZILLA_SPAWN_DISTANCE, DAGONZILLA_SPAWN_CHANCE;
    public static final ForgeConfigSpec.IntValue TREMORZILLA_SPAWN_DISTANCE;
    public static final ForgeConfigSpec.IntValue TREMORZILLA_SPAWN_CHANCE;
    public static final ForgeConfigSpec.BooleanValue OBLITERATOR, HUNT;
    public static final ForgeConfigSpec.DoubleValue HUNT_SCAN_SECONDS, HUNT_SIGHT, HUNT_DRONE_SCALE;
    public static final ForgeConfigSpec.IntValue HUNT_DRONE_END_MIN, HUNT_DRONE_END_MAX;
    public static final ForgeConfigSpec.BooleanValue PALADIN;
    public static final ForgeConfigSpec.BooleanValue AZAZEL;
    public static final ForgeConfigSpec.BooleanValue AZAZEL_TRUE;
    public static final ForgeConfigSpec.BooleanValue AZAZEL_HARD;
    public static final ForgeConfigSpec.BooleanValue DRAGON;
    public static final ForgeConfigSpec.DoubleValue DRAGON_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue DRAGON_WAKE_RANGE;
    public static final ForgeConfigSpec.DoubleValue AZAZEL_WARD;
    public static final ForgeConfigSpec.BooleanValue AZAZEL_TITHE;
    public static final ForgeConfigSpec.BooleanValue HADEAN;
    public static final ForgeConfigSpec.BooleanValue FAIRKEEPERS;
    /** A diagnostic: one log line per player death, with the killer's weapon and attack damage (see {@code DeathTrace}). */
    public static final ForgeConfigSpec.BooleanValue DEATH_TRACE;

    /** The master switch of the damage caps (core/caps); which bosses and how much is {@code config/groidcinematics-damagecaps.json}, edited in the same screen. */
    public static final ForgeConfigSpec.BooleanValue CAPS_ENABLED;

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
        b.push("helvar");
        ENVOY_BODIES = b.comment("What an envoy of Helvar can be (one picked at random, installed mods only): entity ids.")
                .defineListAllowEmpty("envoyBodies", () -> java.util.List.of("majruszsdifficulty:cerberus", "groidcinematics:charred_knight", "groidcinematics:charred_revenant",
                        "groidcinematics:mutant_soul_knight", "mutantmonsters:mutant_skeleton", "groidcinematics:mutant_soul_skeleton", "groidcinematics:mutant_soul_zombie"),
                        o -> o instanceof String);
        SCROLL_BLACKLIST = b.comment("Summoner scrolls Helvar's host never drops (Soul Rider's knight, rogue souls, scroll-binders...): the scroll's name without \"_summoner_scroll\", e.g. \"mutant_shulker\".")
                .defineListAllowEmpty("scrollBlacklist", () -> java.util.List.of("mutant_skeleton", "mutant_shulker"), o -> o instanceof String);
        ENVOY_HEALTH = b.comment("An envoy's health as a multiple of its body's (2 = double).").defineInRange("envoyHealthMultiplier", 2.0, 1.0, 20.0);
        ENVOY_DAMAGE = b.comment("Extra melee damage an envoy has over its body's (0.1 = +10%).").defineInRange("envoyDamageBonus", 0.1, 0.0, 5.0);
        ENVOY_SPEED = b.comment("Extra movement speed (0.1 = +10%).").defineInRange("envoySpeedBonus", 0.1, 0.0, 2.0);
        ENVOY_ARMOR = b.comment("Extra armor points.").defineInRange("envoyArmorBonus", 4.0, 0.0, 30.0);
        ENVOY_KNOCKBACK_RESIST = b.comment("Extra knockback resistance (1 = immune).").defineInRange("envoyKnockbackResistance", 0.7, 0.0, 1.0);
        ENVOY_DRAIN = b.comment("The fraction of a player's maximum health one soul-drink of an envoy takes (its blows, its grasp's tentacle every half second, its nova). 0.01 = 1%.")
                .defineInRange("envoyDrain", 0.01, 0.01, 1.0);
        HOST_DRAIN = b.comment("The fraction of a player's maximum health one soul-drink of the rest of his host takes (the Charred Knights' blows and draw, the Mutant Soul Knight's blows, the Mutant Soul Skeleton's bolts and cage, every half second at most). 0.02 = 2%.")
                .defineInRange("hostDrain", 0.02, 0.01, 1.0);
        RIDER_DRAIN = b.comment("The fraction of a player's maximum health one drink of a Soul Rider (or its dismounted knight) takes, every half second of its channel (about 6 drinks; each also adds a heart of soul debt). 0.03 = 3%.")
                .defineInRange("riderDrain", 0.03, 0.005, 1.0);
        ENVOY_COOLDOWN_OVERWORLD = b.comment("Minutes before another envoy may rise for the same player in the Overworld.").defineInRange("envoyCooldownOverworldMinutes", 30, 1, 1440);
        ENVOY_COOLDOWN_NETHER = b.comment("Minutes before another envoy may rise for the same player in the Nether.").defineInRange("envoyCooldownNetherMinutes", 15, 1, 1440);
        SANCTUM_CHANCE = b.comment("In a Sanctum (Jaden's Nether Expansion) an envoy's chance is this many times the Nether's, even for a player with no scroll.")
                .defineInRange("sanctumEnvoyChanceMultiplier", 1.5, 0.0, 100.0);
        SANCTUM_COOLDOWN = b.comment("Minutes before another envoy may rise in a Sanctum.").defineInRange("sanctumEnvoyCooldownMinutes", 30, 1, 1440);
        BANNER_NETHER_MULT = b.comment("The banner chance (helvarBannerChance) is this many times as likely in the Nether.").defineInRange("bannerNetherMultiplier", 2.0, 0.0, 100.0);
        HEAT_KILL = b.comment("Heat a kill of one of his host (soldier, camp unit, echo) gives a player toward a Soul Rider.").defineInRange("heatPerKill", 1, 0, 1000);
        HEAT_STANDARD = b.comment("Heat killing a Standard-Bearer gives.").defineInRange("heatStandard", 12, 0, 1000);
        HEAT_KINDRED = b.comment("Other mobs that warm a player toward a Soul Rider: \"entity id=heat\". Not his host, but his all the same.")
                .defineListAllowEmpty("heatKindred", () -> java.util.List.of("minecraft:wither_skeleton=1", "netherexp:banshee=2", "mutantmore:mutant_wither_skeleton=4"),
                        o -> o instanceof String s && s.contains("="));
        RIDER_MIN_HEAT = b.comment("Heat a player needs before a Soul Rider can be sent (heat is capped at 400).").defineInRange("riderMinHeat", 90, 0, 400);
        HEAT_COOL = b.comment("Heat a player loses each minute as Helvar's attention wanders (0: it never cools).").defineInRange("heatCoolPerMinute", 1, 0, 100);
        WISP = b.comment("A friendly Wisp (a little buddy on the player's side) appears beside a player when something of Helvar's stirs near them (a host, a Soul Rider, an envoy, their clone...), warns them in a speech bubble, marks his key units, and shows their heat when clicked. Players can also turn theirs off with /wisp off.")
                .define("wisp", true);
        WISP_STAY = b.comment("Seconds a Wisp stays with a player who likes it (it stays 40% of that for one who has not said either way, and a few seconds for one who sent it away, which it then visits only for something urgent).").defineInRange("wispStaySeconds", 100, 20, 3600);
        WISP_VISIT = b.comment("Minutes between the Wisp's friendly visits (it drops by to chat when nothing is wrong; twice as often for a player who likes it, never for one who sent it away). 0: it only comes with a warning.").defineInRange("wispVisitMinutes", 20, 0, 600);
        WISP_SENSES = b.comment("The Wisp warns of a creeper hissing behind its player and of drowning, and can fetch, lend effects and answer questions about what is near. Off: it only knows Helvar's doings.").define("wispSenses", true);
        WISP_LOG_UNKNOWN = b.comment("Write what players say to the Wisp that it does not understand (words only, no names) to config/groidcinematics_wisp_unknown.log, so its phrasebook can be grown from real play.").define("wispLogUnknown", true);
        WISP_VOICE = b.comment("The Wisp understands what players say on Simple Voice Chat. The audio is turned into text on the server, by a small local model (config/groidcinematics_vosk/), and thrown away; nothing is stored or sent anywhere. Needs the model set up (an operator runs /wisp voice setup once); players can opt out with /wisp voice off.").define("wispVoice", true);
        WISP_BRAIN = b.comment("The Wisp uses a small sentence model (config/groidcinematics_brain/, set up by an operator with /wisp brain setup) to understand wordings its phrasebook does not cover. It runs on the server, only compares sentences, and writes nothing the Wisp says; nothing is sent anywhere.").define("wispBrain", true);
        WISP_REVENGE = b.comment("A Wisp that is fed up with its player (cruelty, insults, harming the harmless) may stop hiding them from Helvar: their heat rises, and at worst it lets one of his envoys find them. Off: it only sulks and refuses.").define("wispRevenge", true);
        RIDER_COOLDOWN = b.comment("Minutes between Soul Riders for one player.").defineInRange("riderCooldownMinutes", 25, 1, 1440);
        HOST_COOLDOWN = b.comment("Minutes before another host may be sent for the same player.").defineInRange("hostCooldownMinutes", 60, 1, 1440);
        ARMY_SIZE = b.comment("Scales how many soldiers a host marches with (1 = 100/150/200/200-250 by tier; the named specials do not scale).")
                .defineInRange("armySizeMultiplier", 1.0, 0.1, 10.0);
        MOB_GRIEFING = b.comment("Off (default): no mob of this mod (Helvar's host and camps, riders, clones, envoys, the bosses it adds) breaks, burns or blasts blocks, whatever the mobGriefing game rule says.")
                .define("modMobGriefing", false);
        VOICE_GATE = b.comment("Voice chat: sound that is not a voice (keystrokes, clicks, bumps on the desk) is thrown away before speech-to-text, which would otherwise turn it into words. Off: everything goes through.")
                .define("wispVoiceNoiseGate", true);
        ARMY_ROUT = b.comment("When a host's Standard-Bearer falls, the rest of the army dissolves, soul by soul, within about eight seconds. Off: they fight on leaderless until cut down.")
                .define("armyVanishOnBannerFall", true);
        ARMY_TONE = b.comment("Overall scale on a host's size, on top of armySizeMultiplier: 1 = the old 100-250 soldiers a host marched with, 0.35 = about a third of that (default).")
                .defineInRange("armyScale", 0.35, 0.05, 2.0);
        ARMY_HEAVY = b.comment("Scales how many of the heavy units (Charred knights and revenants, Mutant and Soul Knights, ossuaries, bearers, cavaliers) a host marches with. 1 = the old numbers; each kind keeps at least one if its tier has any.")
                .defineInRange("armyHeavyScale", 0.3, 0.0, 2.0);
        CAMP_SCALE = b.comment("Scales a camp's garrison cap, the size of each patrol and of the rally when its garrison is thinned. 1 = the old numbers (a garrison of up to 90, patrols of 30+); 0.3 = default.")
                .defineInRange("campGarrisonScale", 0.3, 0.05, 2.0);
        DRAIN_CAP = b.comment("Most of a player's maximum health that all the soul-drinking blows of Helvar's host can take, together, in one second (armour does not turn a drink, so a crowd of drinkers would otherwise melt anyone). Past it, a blow lands as an ordinary, armoured one. 0.05 = 5%; 0 = no cap.")
                .defineInRange("soulDrainCapPerSecond", 0.05, 0.0, 1.0);
        ARMY_HARDNESS = b.comment("Scales how much tougher each tier makes his soldiers (health, damage, armour, speed). 1 = default, 0 = the old unhardened army, 2 = twice the bonus.")
                .defineInRange("armyHardness", 1.0, 0.0, 5.0);
        WISP_WARMTH = b.comment("How fast the Wisp warms to a player: scales every gain in regard from kindness (treats, thanks, praise, love, sorries). 1 = the old fast rate, 0.5 = default, 0 = never warms. Also scales the hourly cap (10 x this).")
                .defineInRange("wispWarmth", 0.5, 0.0, 2.0);
        CLONE_ENABLED = b.comment("A player killed by Helvar's soul-drinking is entered in his ledger: a clone of them (their gear, stats and weapon) is sent after them, and called into his battles, until it is cut down.")
                .define("soulClones", true);
        CLONE_STRENGTH = b.comment("A clone's maximum health and damage as a multiple of the player's own (1 = exactly the player).").defineInRange("soulCloneStrength", 1.0, 0.1, 10.0);
        CLONE_FIRST_MINUTES = b.comment("Minutes after a player is entered before their clone first hunts them.").defineInRange("soulCloneFirstMinutes", 5, 0, 1440);
        CLONE_HUNT_MINUTES = b.comment("Minutes between hunts while the clone lives.").defineInRange("soulCloneHuntMinutes", 15, 1, 1440);
        FETCHING_ENABLED = b.comment("The Fetching: now and then on a night in the Overworld Helvar sends the world dark and a pack of Soul Hounds after the players, until enough are slain or the dawn.")
                .define("fetching", true);
        FETCHING_CHANCE = b.comment("The chance, each night, that the Fetching comes (0 turns it off).").defineInRange("fetchingChance", 0.08, 0.0, 1.0);
        FETCHING_COOLDOWN_DAYS = b.comment("Days after a Fetching begins before another can.").defineInRange("fetchingCooldownDays", 5, 0, 365);
        FETCHING_HOUNDS = b.comment("Soul Hounds that must be slain to end a Fetching before the dawn.").defineInRange("fetchingHounds", 80, 1, 1000);
        RIDER_HOUNDS = b.comment("A Soul Rider far from the player it hunts sends Soul Hounds ahead of it, to run them down.").define("riderHounds", true);
        RIDER_HOUND_SECONDS = b.comment("How long a Soul Rider's hound hunts before it gives up.").defineInRange("riderHoundSeconds", 150, 10, 3600);
        PALE_ENABLED = b.comment("The Pale Rider: when a player's heat is past paleRiderMinHeat, the rider Helvar sends is a Pale Rider, larger, harder and meaner than a Soul Rider. Off: only Soul Riders come.")
                .define("paleRider", true);
        PALE_MIN_HEAT = b.comment("Heat a player needs for the rider sent for them to be a Pale Rider (heat is capped at 400; sending one spends it).").defineInRange("paleRiderMinHeat", 200, 0, 400);
        PALE_COOLDOWN = b.comment("Minutes before another rider of any kind may be sent for a player after a Pale Rider.").defineInRange("paleRiderCooldownMinutes", 60, 1, 1440);
        PALE_HEALTH = b.comment("A Pale Rider's health as a multiple of a Soul Rider's.").defineInRange("paleRiderHealthMultiplier", 1.8, 1.0, 20.0);
        PALE_DAMAGE = b.comment("A Pale Rider's melee damage as a multiple of a Soul Rider's.").defineInRange("paleRiderDamageMultiplier", 1.35, 1.0, 10.0);
        PALE_DRAIN = b.comment("What a Pale Rider tears from a player's maximum health as a multiple of a Soul Rider's (its lances, rings, blows and drink).").defineInRange("paleRiderDrainMultiplier", 1.35, 1.0, 5.0);
        PALE_OMEN = b.comment("The hunted player's screen shakes and the world goes dark with ash and soul-light for a few seconds when a Pale Rider is sent (and, lighter, when it roars). Off: no screen effect.")
                .define("paleRiderOmen", true);
        BANNER_HEALTH = b.comment("Extra health a banner-bearer has over its body's (2 = +200%).").defineInRange("bannerHealthBonus", 2.0, 0.0, 20.0);
        BANNER_DAMAGE = b.comment("Extra melee damage a banner-bearer has over its body's (0.5 = +50%).").defineInRange("bannerDamageBonus", 0.5, 0.0, 10.0);
        BANNER_ESCORT = b.comment("Summons a banner-bearer keeps raised around it at once (0: it raises none).").defineInRange("bannerEscort", 5, 0, 20);
        BANNER_ESCORT_SECONDS = b.comment("Seconds a bearer's raised summon lasts.").defineInRange("bannerEscortSeconds", 70, 5, 3600);
        DRUM_RANGE = b.comment("Blocks around a Dirge Drummer within which everything of Helvar's fights harder to its drums.").defineInRange("drumRange", 26.0, 0.0, 128.0);
        RIDER_DEBT_HEARTS = b.comment("Hearts of maximum health one drink of a Soul Rider takes as soul debt (until the knight falls or the debt runs out).").defineInRange("riderDebtHearts", 1.0, 0.0, 10.0);
        RIDER_MAX_DEBT = b.comment("Most drinks of soul debt that can stack on one player.").defineInRange("riderMaxDebt", 5, 0, 20);
        RIDER_DEBT_SECONDS = b.comment("Seconds a soul debt lasts unless drunk again.").defineInRange("riderDebtSeconds", 120, 5, 3600);
        CAMP_MAX = b.comment("Most camps of Helvar's that can stand in a world at once (0: none).").defineInRange("campMax", 6, 0, 100);
        CAMP_PATROL_SECONDS = b.comment("Seconds between patrols a camp sends out at a player near it (half as long at night).").defineInRange("campPatrolSeconds", 150, 10, 3600);
        CAMP_HEAVY_MAX = b.comment("Most heavy units (Charred knights and revenants, mutants, Soul Knights, ossuaries, beasts) one camp keeps standing at once; no patrol or rally raises more.").defineInRange("campHeavyMax", 3, 0, 50);
        CAMP_SPACING = b.comment("Minimum blocks between camps.").defineInRange("campSpacing", 200, 32, 2000);
        CAMP_MAX_STRENGTH = b.comment("Greatest strength a camp can grow to (1-4: more banners and garrison with each).").defineInRange("campMaxStrength", 4, 1, 4);
        CAMP_GROW_DAYS = b.comment("Days of world time for a camp left alone to grow one strength.").defineInRange("campGrowDays", 2, 1, 100);
        CLAIM_ONE_IN = b.comment("About one in this many map cells (400 blocks across) holds a camp of Helvar's out in the world (1: every cell).").defineInRange("helvarClaimOneIn", 3, 1, 100);
        CLAIM_FIRST_DAY = b.comment("World days that pass before camps start to be found out in the world.").defineInRange("helvarClaimFirstDay", 2, 0, 1000);
        b.pop();
        b.push("postEnforcer");
        REGARD_REQUIRED = b.comment("The post-Enforcer mechanics (the Eye, the Ledger at dawn, Heralds, the King stirring, the ledger dreams, the second reading, the new quotes) wait for Helvar's Regard, which a Hadean Enforcer's death sets (/groid regard on|off). Off: they run whether or not the Enforcer has fallen.")
                .define("regardRequired", true);
        EYE_ENABLED = b.comment("The Eye: now and then on a night in the Overworld Helvar's closed eye opens over the whole sky and looks for every player who is not under cover.").define("eye", true);
        EYE_CHANCE = b.comment("The chance, each night, that the Eye opens (0 turns it off; 0.25 is one night in four).").defineInRange("eyeChance", 0.25, 0.0, 1.0);
        EYE_SECONDS = b.comment("Seconds the Eye stays open (it also closes at dawn).").defineInRange("eyeSeconds", 240, 20, 3600);
        EYE_HEAT_TICKS = b.comment("A player the Eye sees gains one heat every this many ticks (10 is a heat every half second).").defineInRange("eyeHeatTicks", 10, 1, 1200);
        EYE_COVER = b.comment("Solid blocks overhead a player needs to hide from the Eye (glass, leaves, water and other see-through blocks do not count).").defineInRange("eyeCover", 3, 1, 16);
        EYE_BANNER_SECONDS = b.comment("Seconds between waves (two at a time, up to seven alive) of banner-bearers the Eye sends at a player it sees (0: it sends none).").defineInRange("eyeBannerSeconds", 20, 0, 3600);
        EYE_HOUND_SECONDS = b.comment("Seconds between scent-hounds the Eye sets on a seen player's footprints (0: it sends none).").defineInRange("eyeHoundSeconds", 80, 0, 3600);
        DAWN_LEDGER = b.comment("At dawn after an Eye night, faint blue script drifts across the clouds for a minute (a tally of the kept that night; atmosphere only).").define("dawnLedger", true);
        HERALDS = b.comment("Heralds: a messenger of the host walks into a village, reads an Edict, and the village is marched on the next night (kill it first to stop it).").define("heralds", true);
        HERALD_CHANCE = b.comment("The chance, each night, a Herald is sent to a village near a player (0 turns it off).").defineInRange("heraldChance", 0.2, 0.0, 1.0);
        KING_STIRS = b.comment("The King Stirs: now and then the whole Nether shakes and ash falls. Atmosphere only.").define("kingStirs", true);
        KING_MINUTES = b.comment("About this many minutes pass between stirrings of the King while a player is in the Nether.").defineInRange("kingStirMinutes", 25, 1, 1440);
        LEDGER_DREAMS = b.comment("On waking after an Eye night a short wordless dream of the ledger (the player's name half written). At most one a night.").define("ledgerDreams", true);
        b.pop();
        b.push("openHand");
        HAND_HARDNESS = b.comment("The Open Hand's own bodies (Occultore, Seeping, Weaver, the Hierophant): health and damage are multiplied by this. 1 is the shipped difficulty.")
                .defineInRange("handHardness", 1.0, 0.25, 4.0);
        HAND_CALLING = b.comment("The Calling: once Helvar is gone, the cult plants an altar in the wild and performs a rite that calls the Hierophant (/groid altar).").define("calling", true);
        HAND_CALLING_CHANCE = b.comment("The chance, each dawn after Helvar is gone, that the cult plants an altar near a player under open sky (0 turns it off).")
                .defineInRange("callingChance", 0.35, 0.0, 1.0);
        HAND_CALLING_MAX = b.comment("Most altars in the world at once.").defineInRange("callingMax", 2, 1, 8);
        HAND_RITE_SECONDS = b.comment("Seconds the rite takes when nobody interferes (breaking a seal sets it back).").defineInRange("riteSeconds", 120, 20, 1800);
        HAND_CALLING_RADIUS = b.comment("Radius, in blocks, the altar's gilded ground can reach by the time the Hierophant has stood for the whole growth time.").defineInRange("callingRadius", 52, 12, 120);
        HAND_CALLING_GROW_SECONDS = b.comment("Seconds the Hierophant needs to stand for the altar's ground to reach its full radius.").defineInRange("callingGrowSeconds", 600, 60, 7200);
        HAND_CALLING_GUARDS = b.comment("Most of the cult's guards (Occultores, Seepings, Weavers) alive round one altar at once.").defineInRange("callingGuards", 14, 2, 60);
        CARAVANS = b.comment("Caravans: once Helvar is gone, the cult moves its people and prisoners through a portal near a player at dawn (needs Cult of Azazel). Kill the Preacher to break one.")
                .define("caravans", true);
        CARAVAN_CHANCE = b.comment("The chance, each dawn after Helvar is gone, that a caravan comes (one at a time).").defineInRange("caravanChance", 0.3, 0.0, 1.0);
        DAWN_BELLS = b.comment("Once Helvar is gone, the cult's bells toll at dawn across the Overworld, louder near its altars and caravans.").define("dawnBells", true);
        PILGRIMS = b.comment("Lone Pilgrims: once Helvar is gone, a single Believer now and then walks past a player toward the nearest altar (needs Cult of Azazel).")
                .define("pilgrims", true);
        PILGRIM_CHANCE = b.comment("The chance, each minute, that a Pilgrim sets out near a player while an altar stands within 400 blocks.").defineInRange("pilgrimChance", 0.04, 0.0, 1.0);
        SKY_WHEEL = b.comment("The Chariot's red wheel turns in the Nether sky over the Mansion until the Chariot falls; its hub shows how many Apex bosses still stand.").define("skyWheel", true);
        PAIMON = b.comment("Paimon, Azazel's lieutenant: the True Paimon holds the Nether Mansion's door until he is broken to ash, and a strong Calling raises an Echo of him (docs/bosses/PAIMON.md).")
                .define("paimon", true);
        PAIMON_STRENGTH = b.comment("How strong a Calling must be when its rite completes to raise an Echo of Paimon instead of the Hierophant (and rebirth the True Paimon): one point a seal standing, one a Believer praying (10 at most).")
                .defineInRange("paimonStrength", 10, 0, 11);
        LADDER_CALLED = b.comment("The altar's ladder: how strong a Calling must be when its rite completes to call the Called Thing instead of the Hierophant (docs/AGE_OF_THE_OPEN_HAND.md 9.2).")
                .defineInRange("ladderCalledThing", 4, 0, 11);
        LADDER_LORD = b.comment("How strong a Calling must be to call the Lord of Gehinnom (below paimonStrength).").defineInRange("ladderLord", 7, 0, 11);
        HOLY_CULT = b.comment("The cult's HolyHell bodies (needs HolyHell): a veil over each altar held by four Veilkeepers, Zealot packs that drag the land's beasts to the altar, Offering swarms, "
                + "a Seraph over the nearest village, and raids on players' bases.").define("holyCult", true);
        CULT_RAID_MINUTES = b.comment("Minutes between an altar's raids on the nearest player base (needs HolyHell).").defineInRange("cultRaidMinutes", 8, 2, 120);
        b.pop();
        b.push("cataclysm");
        IGNIS = b.comment("Ignis: the Rekindling (altar summon), Soulfire (2/3 health), No Quarter (1/3 health), the Extinguished Fire (death).")
                .define("ignis", true);
        MONSTROSITY = b.comment("The Netherite Monstrosity: the Charter (its waking).").define("monstrosity", true);
        HARBINGER = b.comment("The Harbinger: Boot (a Nether Star offered to the dormant machine, and its power-up).").define("harbinger", true);
        REMNANT = b.comment("The Ancient Remnant: The Dry One (the Necklace of the Desert given to the sleeping Titan, or it being woken otherwise).").define("remnant", true);
        ROARING = b.comment("The Roaring Knight: the Unsealing (the Dark World frees it from the Builders' blade: every fight, however the Knight comes into the world).").define("roaring", true);
        KAIZO = b.comment("The Roaring Knight's second phase, the Kaizo Knight (at half health it changes, then fights faster and harder).").define("kaizo", true);
        SCYLLA = b.comment("Scylla: the Tide Wakes, the Tide Rises (2/3 health), the Deep Stirs (1/3 health), Tide Stilled (death).").define("scylla", true);
        MALEDICTUS = b.comment("Maledictus: the Rising (a Cursed Tombstone lit, or him joining the world), and his death.").define("maledictus", true);
        LEVIATHAN = b.comment("The Leviathan: the Awakening (an Abyssal Sacrifice on an Altar of Abyss, or it joining the world).").define("leviathan", true);
        b.pop();
        b.push("eeeabsmobs");
        IMMORTAL = b.comment("The Immortal: the Ward Wakes (right-clicked awake, a re-formed one included), the Land Held (stage two), the Land Taken (death).").define("immortal", true);
        REALM_WARDEN = b.comment("The Realm Warden's scenes: its waking (a dormant one woken in its ruin, or one that comes into the world awake, when a player first comes near), Overload (its second phase: it breaks down and gets back up red) and its death (its body bursts apart and goes dark).").define("realm_warden", true);
        REALM_WARDEN_FIGHT = b.comment("The Realm Warden's combos of new moves between its own: Booster Dash, Arc Beam, Chain Lightning, EMP Bomb, Overcharge, Tesla Lines, Missile Rain; overloaded (its second phase) all red, harder, and Supernova, Collapsing Stars and Red Eruption.").define("realm_warden_fight", true);
        NAMELESS_GUARDIAN = b.comment("The Nameless Guardian's scenes: its waking (a dormant one, when a player first comes into its chamber), its first madness (its core overloads, then its own roar) and its death (the blast, and what is left of it in the ash).").define("nameless_guardian", true);
        NAMELESS_GUARDIAN_FIGHT = b.comment("The Nameless Guardian made harder: quicker on its feet, its own skills back sooner, and combos of new moves with its own weapons between its own: Blade Fan, Rupture, Hunting Lunge, Sky Breaker, Searing Sweep; mad (its powered state) a quarter harder, and Thousand Edges, Eye of the Storm and Falling Sky.").define("nameless_guardian_fight", true);
        b.pop();
        b.push("ydtwo");
        TWISTED_WARDEN = b.comment("The Twisted Warden's intro: the Shrieker's Answer (a dormant one is held until someone comes within its range, the ground gives, it climbs out).").define("twisted_warden", true);
        TWISTED_WARDEN_FIGHT = b.comment("The Twisted Warden made hostile and aggressive: it only hunts players, its own skills come back sooner and reach further (wider swipes, a wider spin, flanking sonic booms, a roar that strikes), and combos of new moves between them: Pounce, Rampage, Soul Shriek, Seismic Quake, Tendril Lash, Sonic Barrage, Soul Pull; below half health it is faster and harder.").define("twisted_warden_fight", true);
        b.pop();
        b.push("alexscaves");
        LUXTRUCTOSAURUS = b.comment("The Luxtructosaurus: the Bone King Wakes (summoned at a volcano, or any other way), the Mountain Speaks (its enrage roar), the Bone King Falls (death).").define("luxtructosaurus", true);
        TREMORZILLA = b.comment("The Tremorzilla as an apex boss: every wild adult is the boss form, bigger, faster in water, with a normal and an",
                "Ultra phase (half health); the Kaiju Rises (it joining the world), Ultra, and the Kaiju Falls (death).").define("tremorzilla", true);
        TREMORZILLA_SCALE = b.comment("How much larger the boss Tremorzilla is drawn and collides than Alex's Caves' own (its legs, tail and stride with it).").defineInRange("tremorzilla_size", 2.0, 1.0, 8.0);
        DAGONZILLA_SCALE = b.comment("How much larger Dagonzilla (Ben's Titans) is drawn and collides than its own mod makes it (its legs, tail and stride with it). Bigger than the boss Tremorzilla.").defineInRange("dagonzilla_size", 3.5, 1.0, 12.0);
        DAGONZILLA_SPAWN_DISTANCE = b.comment("Dagonzilla's natural rising (only after a Tremorzilla has fallen and woken it): only around players at least this many blocks from the Overworld's spawn, in the deep ocean.").defineInRange("dagonzilla_spawn_distance", 5000, 0, 1000000);
        DAGONZILLA_SPAWN_CHANCE = b.comment("Each minute, each eligible player has a 1 in this chance of Dagonzilla rising near them once it is awake (0 turns natural spawns off).").defineInRange("dagonzilla_spawn_chance", 600, 0, 1000000);
        TREMORZILLA_SPAWN_DISTANCE = b.comment("Natural spawns: only around players at least this many blocks from the Overworld's spawn, and only in the deep ocean.").defineInRange("tremorzilla_spawn_distance", 5000, 0, 1000000);
        TREMORZILLA_SPAWN_CHANCE = b.comment("Natural spawns: each minute, each eligible player has a 1 in this chance of one rising near them (0 turns natural spawns off).")
                .defineInRange("tremorzilla_spawn_chance", 600, 0, 1000000);
        b.pop();
        b.push("legendary_monsters");
        OBLITERATOR = b.comment("The Obliterator: the Doom Approaches (an Eye Crystal in the Teleport Machine, or it joining the world), its second and third phases, and its end.")
                .define("obliterator", true);
        HUNT = b.comment("The Hunt: after the Ender Dragon falls, Watchers (Wandering Eyes) scan players and mark them; Annihilation Pursuers then follow the marked through every dimension.")
                .define("hunt", true);
        HUNT_SCAN_SECONDS = b.comment("Seconds a Watcher must keep a player in sight to mark them.").defineInRange("huntScanSeconds", 3.0, 1.0, 30.0);
        HUNT_SIGHT = b.comment("The farthest a Watcher sees a player, in blocks.").defineInRange("huntSight", 30.0, 8.0, 128.0);
        HUNT_DRONE_END_MIN = b.comment("Minutes, at the least, between one Seeker Drone and the next on a Marked player in the End (the drones' own ground; the Hunt's other worlds keep their own gaps).")
                .defineInRange("huntDroneEndMinMinutes", 10, 1, 240);
        HUNT_DRONE_END_MAX = b.comment("Minutes, at the most, between one Seeker Drone and the next in the End (a random time between the least and this).")
                .defineInRange("huntDroneEndMaxMinutes", 14, 1, 240);
        HUNT_DRONE_SCALE = b.comment("Multiplies the gap between Seeker Drones in every world: 2 is half as many drones, 0.5 twice as many.")
                .defineInRange("huntDroneGapScale", 1.0, 0.1, 10.0);
        PALADIN = b.comment("The Possessed Paladin: the Cursed Oath (the sleeper approached, or one joining the world awake gets the short stinger),"
                        + " Orion (his second phase), and Released (his death).")
                .define("paladin", true);
        b.pop();
        b.push("netherman");
        AZAZEL = b.comment("The Divine Chariot (Azazel's mind): the Descent (every summon and re-form) and the Mind Broken (its death, which also unlocks the Fallen Gems ledger flag).")
                .define("azazel", true);
        AZAZEL_TRUE = b.comment("The True Azazel (his body, in the Maze): the Sleeper Wakes (his mask used on him), the choice (Bow or Refuse), two phases and the Hand Opens (his death).")
                .define("azazel_true", true);
        AZAZEL_HARD = b.comment("The Divine Chariot fights back himself (Judgment, Wing Wake, Kneel, Condense, Chains, Gilded Ground, Apotheosis), chains, gilded ground, Apotheosis, waves of statues, a ward while his statues stand. Health and damage are the server's (kubejs). Off: the mod's fight untouched.")
                .define("azazel_hard", true);
        AZAZEL_TITHE = b.comment("The Tithe: a telegraphed blow that also wears down the armour it hits (\"every blade you break gives my power back as dust\"). Off by default; it costs players gear.")
                .define("azazel_tithe", false);
        AZAZEL_WARD = b.comment("Damage the Chariot takes while any of his statues stand (1 = no ward).").defineInRange("azazel_ward", 0.5, 0.05, 1.0);
        b.pop();
        b.push("minecraft");
        DRAGON = b.comment("The Ender Dragon remade: the bbv dragon's body and animations, asleep on the portal until a player comes near (the Waking),",
                        "then its own moves (dives, breath, stomps, meteors, latching onto pillars), warded crystals opened at the pillars' sigils, and crystals that regrow. Off: the vanilla fight.")
                .define("dragon", true);
        DRAGON_DAMAGE = b.comment("Every dragon move's damage is multiplied by this.").defineInRange("dragon_damage", 1.0, 0.05, 50.0);
        DRAGON_WAKE_RANGE = b.comment("How near a player must come to the sleeping dragon to wake it, in blocks.").defineInRange("dragon_wake_range", 20.0, 6.0, 80.0);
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
        b.push("armor_powers");
        POWER_SCALING = b.comment("The boss armors' moves deal a share of the wearer's real hit, after every buff, enchantment, affix and critical (the middle of their last few blows in the past five minutes): a move written as 8 is 100% of a real hit, 18 is 225%. A wearer whose real hit is 25 does 25 and 56. Off: the moves deal their written numbers flat.")
                .define("powerScaling", true);
        POWER_REFERENCE = b.comment("The damage that stands for 100% of a real hit in the numbers written into the moves (they were written for a hit of about 8). Raise it and every move gets weaker for everyone, lower it and stronger.")
                .defineInRange("powerReference", 8.0, 1.0, 1000.0);
        POWER_MAX = b.comment("The most a move's damage can be multiplied by.").defineInRange("powerMax", 10000.0, 1.0, 1.0E7);
        b.pop();
        b.push("solo");
        SOLO_HUD = b.comment("Near a boss someone has soloed, show \"Soloed by\" with their faces and names top left.").define("soloHud", true);
        BOSS_DIR = b.comment("Where the boss ledger is kept, relative to the game directory: fights.json (every fight) and stats.json (kills, records, badges, ranks; what the website reads). The first start without it reads the old KubeJS files (kubejs/exported/boss_fights.json and boss_kills.json) once.")
                .define("bossDataDir", "groid");
        ABANDON_MINUTES = b.comment("A boss fight is abandoned when no player has fought the boss (hurt it, struck or shot at it or its end crystals, or been hit by it) for this many minutes and no fighter is near it: the boss heals to full and its fighters see Fight Abandoned. A fight with a fighter beside the boss is never abandoned this way.")
                .defineInRange("abandonMinutes", 5, 1, 120);
        GONE_SECONDS = b.comment("A boss fight is also abandoned when nobody has been near the boss or where the fight started for this many seconds (a fighter who died lately counts as on the way back).")
                .defineInRange("goneSeconds", 30, 5, 600);
        AWAY_BLOCKS = b.comment("How far from the boss and from where the fight started (or in another dimension) a player counts as gone.")
                .defineInRange("awayBlocks", 96, 16, 1024);
        DEATH_GRACE_SECONDS = b.comment("A fighter who died counts as still in the fight for this many seconds, so a wipe and the run back never abandon it.")
                .defineInRange("deathGraceSeconds", 300, 0, 3600);
        LEGACY_TIMES = b.comment("Which fight times from the old KubeJS log count toward bests and records (and so the score): ALL, PLAUSIBLE (fights that account for at least half the boss's health and lasted 3 s or more; that log missed much of many fights) or NONE. Kills, assists and first blood always count.")
                .defineEnum("legacyTimes", com.groid.cinematics.boss.BossLedger.LegacyTimes.PLAUSIBLE);
        FIGHT_RESULTS = b.comment("After a boss dies (and its cutscenes end), tell each fighter their fight time, their damage share when two or more fought, and \"Soloed\" for a solo.")
                .define("fightResults", true);
        b.pop();
        b.push("diagnostics");
        DEATH_TRACE = b.comment("Write one line to the log for every player death: what killed them, what it was holding, what its attack damage really was, and the victim's health and armour going into the blow. It is what tells a one-shot apart from the mod's own army (whose blows are capped) and points at whatever outside hand did it. Off: a quiet log.")
                .define("deathTrace", true);
        b.pop();
        b.push("far");
        FAR_BORDER = b.comment("The far lands (docs/proposals/FAR_PRESSURE.md): a square border in the Overworld, a warped screen near it, and past it the player's stats are capped (config/groidcinematics-far.json). Off: no border, no cap.")
                .define("farBorder", true);
        FAR_BORDER_OVERWORLD = b.comment("Blocks from the origin (the larger of |x| and |z|) where the Overworld's far lands begin.").defineInRange("farBorderOverworld", 25000, 1000, 1000000);
        FAR_RAMP = b.comment("Blocks before the border over which the stat cap fades in (no cliff to step over). 0: it starts on the border.").defineInRange("farRampBlocks", 2000, 0, 100000);
        b.pop();
        b.push("memory");
        MEMORY_REQUIRE_AZAZEL = b.comment("The memory realm and its orbs do not exist in the world until the True Azazel has fallen: no orb drops or lies in a chest, and none can be used. Off: always open (testing).")
                .define("requireAzazelDead", true);
        LABYRINTH_CHANCE = b.comment("Chance an orb opens the Labyrinth (the maze and the hunter) rather than a boss room.").defineInRange("labyrinthChance", 0.5, 0.0, 1.0);
        DELVE_CHANCE = b.comment("Chance an orb opens a Delve (a floor-by-floor dungeon run); the rest is split between the Labyrinth and a boss room by labyrinthChance. Needs at least one Delve room set with its mods loaded.").defineInRange("delveChance", 0.6, 0.0, 1.0);
        ORB_CREATIVE_TAB = b.comment("Show the memory orbs in the creative menu. Off: only /groid memory orb gives one.").define("orbCreativeTab", false);
        ORB_FAR_OVERWORLD = b.comment("Blocks from the world origin past which Overworld chests can hold an Artifact Memory Orb.").defineInRange("orbFarOverworld", 25000, 1000, 1000000);
        ORB_FAR_NETHER = b.comment("Blocks from the origin (Nether coordinates) past which Nether chests can hold a Heirloom Memory Orb.").defineInRange("orbFarNether", 4000, 500, 1000000);
        ORB_FAR_END = b.comment("Blocks from the origin past which End chests can hold an Esoteric Memory Orb.").defineInRange("orbFarEnd", 8000, 500, 1000000);
        ORB_RATING_STEP = b.comment("An orb's rating goes up by one for each this share of the tier's far distance (orbFarOverworld and the like) it was found beyond it: 0.25 = every extra quarter. Rating raises the delve's Fragments (+12% each) and rewards (+8% each).").defineInRange("orbRatingStep", 0.25, 0.01, 10.0);
        ORB_RATING_MAX = b.comment("The highest orb rating.").defineInRange("orbRatingMax", 10, 1, 100);
        ORB_CHEST_CHANCE = b.comment("Chance a far-out chest also holds an orb of its dimension's tier.").defineInRange("orbChestChance", 0.15, 0.0, 1.0);
        ORB_UNQUIET_CHANCE = b.comment("Chance any orb that drops is the Unquiet version (a harder memory with a richer reward).").defineInRange("orbUnquietChance", 0.1, 0.0, 1.0);
        ORB_BOSS_CHANCE_MYTHIC = b.comment("Chance an Apotheosis boss of Mythic rarity drops its dimension's orb (killed by a player).").defineInRange("orbBossMythic", 0.03, 0.0, 1.0);
        ORB_BOSS_CHANCE_ANCIENT = b.comment("Same, Ancient rarity.").defineInRange("orbBossAncient", 0.1, 0.0, 1.0);
        ORB_BOSS_CHANCE_ARTIFACT = b.comment("Same, Artifact rarity or above.").defineInRange("orbBossArtifact", 0.25, 0.0, 1.0);
        b.pop();
        b.push("wilds");
        NULL_CRACKS = b.comment("After the True Azazel has fallen, a crack now and then opens in the sky near a player outdoors (Overworld and End), lets 3 to 6 null mobs through and closes. docs/proposals/BEAST_ECOLOGY.md.")
                .define("nullCracks", true);
        NULL_CRACK_CHANCE = b.comment("Chance, checked once a minute per player outdoors, that a crack opens near them.").defineInRange("nullCrackChance", 0.02, 0.0, 1.0);
        NULL_CRACK_COOLDOWN = b.comment("Minutes after a crack before another can open near the same player.").defineInRange("nullCrackCooldownMinutes", 20, 0, 10000);
        BEAST_ROAMING = b.comment("Gem-fed beasts roam the far-out lands (past the orb distances), each in its own habitat. docs/proposals/BEAST_ECOLOGY.md.")
                .define("beastRoaming", true);
        BEAST_ROAM_CHANCE = b.comment("Chance, checked every 45 seconds per player in the far-out lands, that a roaming beast (or its group) comes into the land around them.").defineInRange("beastRoamChance", 0.2, 0.0, 1.0);
        BEAST_ROAM_NEARBY = b.comment("No new roamer while this many roaming beasts are already within 160 blocks of the player.").defineInRange("beastRoamNearby", 2, 1, 20);
        b.pop();
        b.push("damageCaps");
        CAPS_ENABLED = b.comment("Damage caps on the bosses listed under Boss fights > Damage caps. On: a capped boss never loses more health than its own limits allow, however hard the hit. Off: every boss takes whatever it is dealt.")
                .define("enabled", true);
        b.pop();
        SPEC = b.build();
    }

    private CineConfig() {}

    public static boolean on(ForgeConfigSpec.BooleanValue boss) {
        return ENABLED.get() && boss.get();
    }
}
