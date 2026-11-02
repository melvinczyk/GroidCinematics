package com.groid.cinematics.added.devourer;

import com.groid.cinematics.added.devourer.client.DogGlowColor;
import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraftforge.common.ForgeConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

public final class DogConfig {
    public static final Client CLIENT;
    public static final ForgeConfigSpec CLIENT_SPEC;
    public static final Common COMMON;
    public static final ForgeConfigSpec COMMON_SPEC;

    static <T extends Enum<T>> T readEnum(ForgeConfigSpec.EnumValue<T> value, Class<T> type) {
        Object raw = value.get();
        if (type.isInstance(raw)) {
            return (T)((Enum)type.cast(raw));
        }
        if (raw instanceof String) {
            String text = (String)raw;
            try {
                return Enum.valueOf(type, text.trim().toUpperCase(Locale.ROOT));
            }
            catch (IllegalArgumentException illegalArgumentException) {
                // empty catch block
            }
        }
        return (T)((Enum)value.getDefault());
    }

    public static Map<String, Object> dumpCommon() {
        LinkedHashMap<String, Object> out = new LinkedHashMap<String, Object>();
        for (Field field : Common.class.getDeclaredFields()) {
            if (!ForgeConfigSpec.ConfigValue.class.isAssignableFrom(field.getType())) continue;
            try {
                ForgeConfigSpec.ConfigValue value = (ForgeConfigSpec.ConfigValue)field.get(COMMON);
                out.put(String.join((CharSequence)".", value.getPath()), value.get());
            }
            catch (ReflectiveOperationException | RuntimeException exception) {
                // empty catch block
            }
        }
        return out;
    }

    public static ForgeConfigSpec.ConfigValue<?> commonValue(String path) {
        for (Field field : Common.class.getDeclaredFields()) {
            if (!ForgeConfigSpec.ConfigValue.class.isAssignableFrom(field.getType())) continue;
            try {
                ForgeConfigSpec.ConfigValue value = (ForgeConfigSpec.ConfigValue)field.get(COMMON);
                if (!String.join((CharSequence)".", value.getPath()).equals(path)) continue;
                return value;
            }
            catch (ReflectiveOperationException | RuntimeException exception) {
                // empty catch block
            }
        }
        return null;
    }

    private DogConfig() {
    }

    static {
        Pair pair = new ForgeConfigSpec.Builder().configure(Client::new);
        CLIENT = (Client)pair.getLeft();
        CLIENT_SPEC = (ForgeConfigSpec)pair.getRight();
        Pair commonPair = new ForgeConfigSpec.Builder().configure(Common::new);
        COMMON = (Common)commonPair.getLeft();
        COMMON_SPEC = (ForgeConfigSpec)commonPair.getRight();
    }

    public static final class Common {
        public final ForgeConfigSpec.BooleanValue tauntsEnabled;
        public final ForgeConfigSpec.IntValue tauntCooldownSeconds;
        public final ForgeConfigSpec.DoubleValue tauntHealthThreshold;
        public final ForgeConfigSpec.EnumValue<TauntTrigger> tauntTrigger;
        public final ForgeConfigSpec.IntValue tauntIntervalSeconds;
        public final ForgeConfigSpec.IntValue tauntTier2Hits;
        public final ForgeConfigSpec.IntValue tauntTier3Hits;
        public final ForgeConfigSpec.BooleanValue gravityAuraEnabled;
        public final ForgeConfigSpec.DoubleValue gravityAuraRange;
        public final ForgeConfigSpec.IntValue laserTelegraphTicks;
        public final ForgeConfigSpec.DoubleValue laserDeceptiveChance;
        public final ForgeConfigSpec.IntValue laserVolleyCount;
        public final ForgeConfigSpec.IntValue laserFireToNextGapTicks;
        public final ForgeConfigSpec.DoubleValue passiveSpeed;
        public final ForgeConfigSpec.DoubleValue aggressiveSpeed;
        public final ForgeConfigSpec.DoubleValue surgeSpeedMultiplier;
        public final ForgeConfigSpec.DoubleValue passiveTurnRateDeg;
        public final ForgeConfigSpec.DoubleValue aggressiveTurnRateDeg;
        public final ForgeConfigSpec.DoubleValue groundAvoidance;
        public final ForgeConfigSpec.DoubleValue groundClearance;
        public final ForgeConfigSpec.DoubleValue maxHealth;
        public final ForgeConfigSpec.DoubleValue armor;
        public final ForgeConfigSpec.DoubleValue armorToughness;
        public final ForgeConfigSpec.DoubleValue knockbackResistance;
        public final ForgeConfigSpec.IntValue segmentCount;
        public final ForgeConfigSpec.DoubleValue segmentSpacing;
        public final ForgeConfigSpec.DoubleValue attackDamageMultiplier;
        public final ForgeConfigSpec.IntValue maxBeamsPerVolley;
        public final ForgeConfigSpec.DoubleValue regenAmount;
        public final ForgeConfigSpec.IntValue regenIntervalTicks;
        public final ForgeConfigSpec.DoubleValue regenChance;
        public final ForgeConfigSpec.DoubleValue armorPierce;
        public final ForgeConfigSpec.DoubleValue armorToughnessPierce;
        public final ForgeConfigSpec.DoubleValue enchantmentPierce;
        public final ForgeConfigSpec.IntValue regenHaltSeconds;
        public final ForgeConfigSpec.IntValue regenHaltLevel;
        public final ForgeConfigSpec.IntValue regenHaltCooldownSeconds;
        public final ForgeConfigSpec.BooleanValue enchantDevourEnabled;
        public final ForgeConfigSpec.IntValue enchantDevourCooldownSeconds;
        public final ForgeConfigSpec.IntValue enchantDevourCount;
        public final ForgeConfigSpec.DoubleValue enchantDevourHealMinPercent;
        public final ForgeConfigSpec.DoubleValue enchantDevourHealMaxPercent;
        public final ForgeConfigSpec.BooleanValue enchantDevourPermanent;
        public final ForgeConfigSpec.DoubleValue playerDamageMultiplier;
        public final ForgeConfigSpec.DoubleValue phase2DamageMultiplier;
        public final ForgeConfigSpec.DoubleValue phase2SpeedMultiplier;
        public final ForgeConfigSpec.DoubleValue biteDamage;
        public final ForgeConfigSpec.BooleanValue contactDamageEnabled;
        public final ForgeConfigSpec.BooleanValue bodyGlow;
        public final ForgeConfigSpec.DoubleValue contactKnockback;
        public final ForgeConfigSpec.DoubleValue segmentContactDamage;
        public final ForgeConfigSpec.DoubleValue segmentDamageToHeadRatio;
        public final ForgeConfigSpec.BooleanValue mergeMeleeSegmentHits;
        public final ForgeConfigSpec.IntValue bossHitCooldownTicks;
        public final ForgeConfigSpec.BooleanValue blockVanillaEffects;
        public final ForgeConfigSpec.ConfigValue<List<? extends String>> blockedEffects;
        public final ForgeConfigSpec.DoubleValue laserDamage;
        public final ForgeConfigSpec.DoubleValue fireballDamage;
        public final ForgeConfigSpec.DoubleValue fireballHealthThreshold;
        public final ForgeConfigSpec.IntValue fireballIntervalTicks;
        public final ForgeConfigSpec.IntValue maxConcurrentFireballs;
        public final ForgeConfigSpec.DoubleValue fireballSpeed;
        public final ForgeConfigSpec.DoubleValue cosmicFlameDamage;
        public final ForgeConfigSpec.IntValue cosmicFlameProcIntervalTicks;
        public final ForgeConfigSpec.IntValue cosmicFlameDurationTicks;
        public final ForgeConfigSpec.DoubleValue cosmicFlameArmorReduction;
        public final ForgeConfigSpec.IntValue cosmicFlameResistanceReduction;
        public final ForgeConfigSpec.DoubleValue coopHealthMultiplierPerPlayer;
        public final ForgeConfigSpec.DoubleValue coopDamageMultiplierPerPlayer;
        public final ForgeConfigSpec.DoubleValue coopPlayerRange;
        public final ForgeConfigSpec.BooleanValue coopCountCreativePlayers;
        public final ForgeConfigSpec.EnumValue<DespawnMode> despawnMode;
        public final ForgeConfigSpec.DoubleValue despawnRadius;
        public final ForgeConfigSpec.IntValue despawnGraceSeconds;
        public final ForgeConfigSpec.IntValue deathBudgetPerPlayer;
        public final ForgeConfigSpec.DoubleValue deathBudgetMultiplier;
        public final ForgeConfigSpec.IntValue deathBudgetMinimum;
        public final ForgeConfigSpec.BooleanValue dragonDevourCutscene;
        public final ForgeConfigSpec.BooleanValue dragonDropsReward;
        public final ForgeConfigSpec.EnumValue<ViewDistanceNotice> lowViewDistanceNotice;
        public final ForgeConfigSpec.BooleanValue notifyOnOutdatedDefaults;
        public final ForgeConfigSpec.BooleanValue extendBossTrackingRange;
        public final ForgeConfigSpec.BooleanValue consumeSummonItem;
        public final ForgeConfigSpec.BooleanValue shiftTimeOnSummon;
        public final ForgeConfigSpec.IntValue summonTimeOfDay;
        public final ForgeConfigSpec.BooleanValue freezeDaylightCycle;
        public final ForgeConfigSpec.BooleanValue setWeatherOnSummon;
        public final ForgeConfigSpec.EnumValue<SummonWeather> summonWeather;
        public final ForgeConfigSpec.BooleanValue freezeWeather;
        public final ForgeConfigSpec.ConfigValue<List<? extends String>> summonCommands;
        public final ForgeConfigSpec.ConfigValue<List<? extends String>> departureCommands;
        public final ForgeConfigSpec.ConfigValue<List<? extends String>> summonableDimensions;
        public final ForgeConfigSpec.BooleanValue requireOpenSky;
        public final ForgeConfigSpec.BooleanValue autoDetectModdedDragons;
        public final ForgeConfigSpec.ConfigValue<List<? extends String>> extraDragonEntityTypes;
        public final ForgeConfigSpec.ConfigValue<List<? extends String>> dragonDeathSilencedSounds;

        public TauntTrigger tauntTrigger() {
            return DogConfig.readEnum(this.tauntTrigger, TauntTrigger.class);
        }

        public DespawnMode despawnMode() {
            return DogConfig.readEnum(this.despawnMode, DespawnMode.class);
        }

        public ViewDistanceNotice lowViewDistanceNotice() {
            return DogConfig.readEnum(this.lowViewDistanceNotice, ViewDistanceNotice.class);
        }

        public SummonWeather summonWeather() {
            return DogConfig.readEnum(this.summonWeather, SummonWeather.class);
        }

        Common(ForgeConfigSpec.Builder builder) {
            builder.push("taunts");
            this.tauntsEnabled = builder.comment("Whether the Devourer shows taunt text on screen.").define("enabled", true);
            this.tauntCooldownSeconds = builder.comment(new String[]{"Minimum seconds between taunts he throws for hurting a player.", "Applies to ON_BITE and ANY_DAMAGE; INTERVAL uses its own timer."}).defineInRange("cooldownSeconds", 60, 1, 600);
            this.tauntTrigger = builder.comment(new String[]{"What makes him talk.", "ON_BITE: his bite only. ANY_DAMAGE: body contact, lasers and fireball impacts", "too, though still held to cooldownSeconds. INTERVAL: on a timer instead."}).defineEnum("trigger", (Enum)TauntTrigger.ON_BITE);
            this.tauntIntervalSeconds = builder.comment(new String[]{"Seconds between taunts when trigger is INTERVAL. Each one counts as an", "escalation, so the tiers below still advance."}).defineInRange("intervalSeconds", 45, 1, 600);
            this.tauntHealthThreshold = builder.comment(new String[]{"Damage taunts only start once his health is below this fraction of", "his maximum."}).defineInRange("healthThreshold", 0.9, 0.0, 1.0);
            this.tauntTier2Hits = builder.comment(new String[]{"Hits he lands before taunts move up to tier 2. Calamity escalates", "at 6 hits; this is about 3x that, since a Minecraft boss is hit more", "often. Under INTERVAL each taunt counts as one hit instead."}).defineInRange("tier2Hits", 40, 1, 10000);
            this.tauntTier3Hits = builder.comment(new String[]{"Hits he lands before taunts move up to tier 3. Calamity escalates", "at 10 hits; this is about 3x that."}).defineInRange("tier3Hits", 80, 1, 10000);
            builder.pop();
            builder.push("auras");
            this.gravityAuraEnabled = builder.comment("Whether players near the boss are given Slowness I.").define("gravityAuraEnabled", true);
            this.gravityAuraRange = builder.comment("Radius of the gravity aura, in blocks.").defineInRange("gravityAuraRange", 96.0, 8.0, 256.0);
            builder.pop();
            builder.push("lasers");
            this.laserTelegraphTicks = builder.comment(new String[]{"Ticks between a laser telegraph appearing and the laser firing.", "20 ticks = 1 second."}).defineInRange("telegraphTicks", 24, 5, 100);
            this.laserDeceptiveChance = builder.comment(new String[]{"Chance from 0 to 1 that a volley mixes two firing patterns instead", "of using one."}).defineInRange("deceptiveChance", 0.35, 0.0, 1.0);
            this.laserVolleyCount = builder.comment("Number of volleys fired per laser phase.").defineInRange("volleyCount", 8, 1, 32);
            this.laserFireToNextGapTicks = builder.comment("Ticks between a volley's last shot and the next telegraph.").defineInRange("fireToNextGapTicks", 10, 0, 200);
            builder.pop();
            builder.push("movement");
            this.passiveSpeed = builder.comment("Speed during the passive phase, in blocks per tick.").defineInRange("passiveSpeed", 1.4, 0.2, 10.0);
            this.aggressiveSpeed = builder.comment(new String[]{"Speed during the aggressive phase, in blocks per tick, before the", "charge surge multiplier is applied."}).defineInRange("aggressiveSpeed", 3.6, 0.2, 10.0);
            this.surgeSpeedMultiplier = builder.comment("Speed multiplier applied during a locked-on charge.").defineInRange("surgeSpeedMultiplier", 2.25, 1.0, 6.0);
            this.passiveTurnRateDeg = builder.comment(new String[]{"Turn rate during the passive phase, in degrees per tick. Turning", "radius is speed / radians(rate), so lower values give wider arcs and", "he overshoots and swings back instead of tracking the player closely.", "8 degrees at speed 1.4 is roughly a 10 block radius."}).defineInRange("passiveTurnRateDeg", 8.0, 1.0, 90.0);
            this.aggressiveTurnRateDeg = builder.comment(new String[]{"Turn rate during the aggressive phase, in degrees per tick.", "10 degrees at speed 3.6 is roughly a 21 block radius."}).defineInRange("aggressiveTurnRateDeg", 10.0, 1.0, 90.0);
            this.groundAvoidance = builder.comment(new String[]{"How hard he is pushed back up when he ends up in the ground.", "He flies through terrain, and aiming at a player standing on it used", "to carry him underground and keep him there. Raise if he still spends", "time in the floor, lower for more willingness to dive.", "0 restores the old behaviour."}).defineInRange("groundAvoidance", 1.0, 0.0, 4.0);
            this.groundClearance = builder.comment(new String[]{"Blocks above the terrain he tries to stay. He can still dip below it", "briefly during a charge; the deeper he goes the harder he climbs out."}).defineInRange("groundClearance", 8.0, 0.0, 64.0);
            builder.pop();
            builder.push("combat");
            this.maxHealth = builder.comment(new String[]{"Base maximum health, for a single player. Only applies to a newly", "spawned boss: one already in the world keeps its current health and", "maximum until it is respawned."}).defineInRange("maxHealth", 2000.0, 1.0, 1000000.0);
            this.armor = builder.comment(new String[]{"Armor points. 30 is Minecraft's own ceiling for the attribute, not a limit here.", "Armor is weak against big hits by design, so for a boss that survives endgame", "gear use playerDamageMultiplier below instead."}).defineInRange("armor", 0.0, 0.0, 30.0);
            this.armorToughness = builder.comment(new String[]{"Armor toughness, capped at 20 by the attribute. Resists armor being eaten", "through by heavy hits. Does nothing while armor is 0."}).defineInRange("armorToughness", 0.0, 0.0, 20.0);
            this.segmentCount = builder.comment(new String[]{"Body segments behind the head. Applies to a newly summoned boss only.", "Every segment is a ticked, tracked entity, so this is the most expensive number", "in the file."}).defineInRange("segmentCount", 102, 2, 512);
            this.segmentSpacing = builder.comment(new String[]{"Blocks between segments along his path. Applies to a newly summoned boss only.", "Raise it if you have remodelled him with longer segments, lower it for a denser", "body."}).defineInRange("segmentSpacing", 3.28125, 0.25, 32.0);
            this.knockbackResistance = builder.comment(new String[]{"Resistance to knockback, 0 to 1. 1 is Minecraft's ceiling.", "He never moves either way; this is what mods that read the attribute see."}).defineInRange("knockbackResistance", 1.0, 0.0, 1.0);
            this.attackDamageMultiplier = builder.comment(new String[]{"Multiplies damage HE DEALS to players: bite, body, lasers, fireballs", "and Cosmic Flame. Stacks with the phase 2 and co-op multipliers."}).defineInRange("attackDamageMultiplier", 1.0, 0.0, 100.0);
            this.maxBeamsPerVolley = builder.comment(new String[]{"Most beams one Doombeam volley may contain. Extra beams are dropped and logged.", "Every beam is sent to every nearby client, so this is bandwidth as well as work."}).defineInRange("maxBeamsPerVolley", 2048, 16, 20000);
            this.regenAmount = builder.comment(new String[]{"Health he regains each time regeneration fires. 0 is off.", "Paused during the entrance, the phase 2 transition, the death and the departure."}).defineInRange("regenAmount", 0.0, 0.0, 100000.0);
            this.regenIntervalTicks = builder.comment("Ticks between regeneration attempts. 20 is once a second.").defineInRange("regenIntervalTicks", 20, 1, 12000);
            this.regenChance = builder.comment("Chance each attempt heals him, 0 to 1.").defineInRange("regenChance", 1.0, 0.0, 1.0);
            this.armorPierce = builder.comment(new String[]{"Armor points of yours he ignores. 20 ignores a fully armored player.", "Armor is percentage reduction, so raising attackDamageMultiplier only multiplies", "what survives it; this removes the reduction instead."}).defineInRange("armorPierce", 0.0, 0.0, 30.0);
            this.armorToughnessPierce = builder.comment("Armor toughness of yours he ignores. -1 tracks half of armorPierce.").defineInRange("armorToughnessPierce", -1.0, -1.0, 20.0);
            this.enchantmentPierce = builder.comment(new String[]{"Protection levels of yours he ignores, counted the way vanilla counts them.", "Separate from armorPierce, because Protection is a separate reduction step."}).defineInRange("enchantmentPierce", 0.0, 0.0, 20.0);
            this.regenHaltSeconds = builder.comment("Seconds his attacks seal your healing for, shown as Devoured Vitality. 0 is off.").defineInRange("regenHaltSeconds", 0, 0, 600);
            this.regenHaltLevel = builder.comment(new String[]{"How deeply Devoured Vitality bites, 1 to 5.", "1 stops natural regeneration only, so potions and golden apples still work.", "2 to 5 also cut every other source a quarter at a time; 5 stops healing entirely."}).defineInRange("regenHaltLevel", 1, 1, 5);
            this.regenHaltCooldownSeconds = builder.comment(new String[]{"Seconds before a hit can seal your healing again, counted from the last time it", "was applied."}).defineInRange("regenHaltCooldownSeconds", 30, 0, 600);
            this.enchantDevourEnabled = builder.comment(new String[]{"Whether he eats levels off your enchanted gear, healing on what he takes.", "Curses are left alone. What he takes comes back when he is dead or gone."}).define("enchantDevourEnabled", false);
            this.enchantDevourCooldownSeconds = builder.comment(new String[]{"Seconds between one player having gear eaten and the next time it can happen to", "them."}).defineInRange("enchantDevourCooldownSeconds", 30, 1, 600);
            this.enchantDevourCount = builder.comment("Enchantment levels taken from the chosen item each time.").defineInRange("enchantDevourCount", 1, 1, 10);
            this.enchantDevourHealMinPercent = builder.comment("Percent of his maximum health he regains for a common enchantment.").defineInRange("enchantDevourHealMinPercent", 1.0, 0.0, 100.0);
            this.enchantDevourHealMaxPercent = builder.comment("Percent for a very rare one. The rarities between are spread across the two.").defineInRange("enchantDevourHealMaxPercent", 5.0, 0.0, 100.0);
            this.enchantDevourPermanent = builder.comment(new String[]{"NOT RECOMMENDED. Keeps what he ate after he is gone.", "Every fight then degrades gear permanently, with no way to undo it short of", "re-enchanting."}).define("enchantDevourPermanent", false);
            this.playerDamageMultiplier = builder.comment(new String[]{"Multiplies damage PLAYERS DEAL to him, including from their summons.", "Below 1 makes him tankier without changing his health bar, which is", "useful when a pack's weapons outscale him. Above 1 makes him softer.", "Applied before armor, and it stacks with segmentDamageToHeadRatio.", "Damage from anything with no player behind it is unaffected."}).defineInRange("playerDamageMultiplier", 1.0, 0.0, 100.0);
            this.phase2DamageMultiplier = builder.comment(new String[]{"Multiplies his outgoing damage in phase 2, covering the bite, body", "contact, fireballs and lasers. 1.0 means phase 2 deals the same", "damage as phase 1."}).defineInRange("phase2DamageMultiplier", 1.5, 1.0, 10.0);
            this.phase2SpeedMultiplier = builder.comment(new String[]{"Multiplies his movement speed in phase 2. 1.0 means phase 2 moves at", "the same speed as phase 1."}).defineInRange("phase2SpeedMultiplier", 1.3, 1.0, 6.0);
            this.biteDamage = builder.comment(new String[]{"Damage dealt by the head touching a living entity. Applied through", "the attack damage attribute when he spawns."}).defineInRange("biteDamage", 10.0, 0.0, 10000.0);
            this.contactDamageEnabled = builder.comment(new String[]{"Whether touching him deals damage at all, covering both the head", "bite and body contact. Turning this off makes the fight friendlier to", "melee builds, since the body is about 335 blocks long and passes", "through the player constantly. Lasers, fireballs and Cosmic Flame are", "not affected."}).define("contactDamageEnabled", true);
            this.bodyGlow = builder.comment(new String[]{"Outline him through terrain, head and body.", "Draws every body part twice, so turn it off if the fight runs badly.", "Renamed from headGlow; an older config reverts to the default."}).define("bodyGlow", true);
            this.contactKnockback = builder.comment(new String[]{"Knockback applied when he touches an entity. Vanilla melee is around", "0.4. High values push melee players out of range faster than they can", "attack. 0 disables knockback."}).defineInRange("contactKnockback", 0.5, 0.0, 5.0);
            this.segmentContactDamage = builder.comment(new String[]{"Damage dealt by the body segments touching a living entity. Read per", "hit, so changes apply immediately."}).defineInRange("segmentContactDamage", 8.0, 0.0, 10000.0);
            this.segmentDamageToHeadRatio = builder.comment(new String[]{"Fraction of damage dealt to a body segment that is passed on to his", "health. 1.0 makes the body as vulnerable as the head; lower values", "make hitting the head more effective. A single hit overlapping several", "segments still counts once, so this only scales damage."}).defineInRange("segmentDamageToHeadRatio", 0.9, 0.0, 1.0);
            this.mergeMeleeSegmentHits = builder.comment(new String[]{"Whether one melee swing damages him only once when it overlaps", "several body segments, which is easy to do up close and with sweeping", "weapons. true counts a swing as a single hit. false lets every", "overlapped segment deal damage, multiplying melee damage by the number", "of segments caught. Projectiles are never merged either way, so each", "arrow or bullet that connects always counts."}).define("mergeMeleeSegmentHits", true);
            this.bossHitCooldownTicks = builder.comment(new String[]{"Invulnerability window covering his whole body, in ticks. 20 is one second.", "Caps the damage a ~100 segment worm multiplies from one area attack, and caps", "genuine multi-hit weapons with it.", "0 turns off this window only. mergeMeleeSegmentHits above is separate and still", "merges a swing; set both for no throttling at all."}).defineInRange("bossHitCooldownTicks", 2, 0, 100);
            this.blockVanillaEffects = builder.comment(new String[]{"Whether vanilla status effects such as poison, wither and slowness", "are blocked from applying to him. Modded effects are not covered,", "because weapon mods often build their mechanics on their own effects.", "Use blockedEffects below to block specific ids."}).define("blockVanillaEffects", true);
            this.blockedEffects = builder.comment(new String[]{"Effect ids that never apply to him, from any source. Defaults to his", "own Cosmic Flame. Add ids here to block anything that trivialises the", "fight in your pack."}).defineList("blockedEffects", List.of("groidcinematics:cosmic_flame"), o -> o instanceof String);
            this.laserDamage = builder.comment(new String[]{"Damage dealt by each laser hit. Read per hit, so changes apply", "immediately."}).defineInRange("laserDamage", 12.0, 0.0, 10000.0);
            this.fireballDamage = builder.comment("Damage dealt by a fireball hit, which also sets the target on fire.").defineInRange("fireballDamage", 7.0, 0.0, 10000.0);
            this.fireballHealthThreshold = builder.comment(new String[]{"Fireballs become available once his health is below this fraction of", "his maximum. Calamity uses 0.75."}).defineInRange("fireballHealthThreshold", 0.75, 0.0, 1.0);
            this.maxConcurrentFireballs = builder.comment(new String[]{"Most Faith Incinerators in the air at once, per dimension.", "At the limit the oldest is retired to make room for the new one."}).defineInRange("maxConcurrentFireballs", 48, 1, 500);
            this.fireballIntervalTicks = builder.comment(new String[]{"Ticks between fireballs during the passive phase. 20 ticks = 1", "second."}).defineInRange("fireballIntervalTicks", 45, 5, 400);
            this.fireballSpeed = builder.comment("Fireball speed in blocks per tick. 2.5 is 50 blocks per second.").defineInRange("fireballSpeed", 2.5, 0.2, 10.0);
            this.cosmicFlameDamage = builder.comment(new String[]{"Damage per Cosmic Flame tick, plus 1 per amplifier level. Damage per", "second is damage x 20 / procIntervalTicks, so the defaults give about", "4 per second. Vanilla fire is 1 per second."}).defineInRange("cosmicFlameDamage", 2.0, 0.0, 100.0);
            this.cosmicFlameProcIntervalTicks = builder.comment("Ticks between Cosmic Flame damage ticks. 20 is once per second.").defineInRange("cosmicFlameProcIntervalTicks", 10, 1, 100);
            this.cosmicFlameDurationTicks = builder.comment(new String[]{"Cosmic Flame duration applied by a fireball hit, in ticks.", "20 ticks = 1 second."}).defineInRange("cosmicFlameDurationTicks", 100, 1, 2400);
            this.cosmicFlameArmorReduction = builder.comment(new String[]{"Armor points removed while Cosmic Flame is active. Armor toughness is", "reduced by a quarter of this value. Applied as an attribute modifier,", "so it shows in tooltips and is removed when the effect ends.", "0 disables it."}).defineInRange("cosmicFlameArmorReduction", 0.0, 0.0, 30.0);
            this.cosmicFlameResistanceReduction = builder.comment(new String[]{"Levels of Resistance removed while Cosmic Flame is active, if the", "entity has any. Restored when the effect ends. 0 disables it."}).defineInRange("cosmicFlameResistanceReduction", 1, 0, 10);
            builder.pop();
            builder.push("coopScaling");
            this.coopHealthMultiplierPerPlayer = builder.comment(new String[]{"Health multiplier applied per player beyond the first, compounding.", "The player count is taken once, when he is summoned. At 1.5 with a", "base of 2000: 2 players 3000, 3 players 4500, 4 players 6750.", "1.0 disables health scaling."}).defineInRange("coopHealthMultiplierPerPlayer", 1.5, 1.0, 10.0);
            this.coopDamageMultiplierPerPlayer = builder.comment(new String[]{"Outgoing damage multiplier applied per player beyond the first,", "compounding. The player count is taken once, when he is summoned.", "1.0 disables damage scaling."}).defineInRange("coopDamageMultiplierPerPlayer", 1.15, 1.0, 10.0);
            this.coopPlayerRange = builder.comment(new String[]{"Radius in blocks used to count players for the co-op scaling above.", "Counted once, when he is summoned, so players who arrive later do not", "raise his health mid-fight."}).defineInRange("coopPlayerRange", 256.0, 16.0, 1024.0);
            this.coopCountCreativePlayers = builder.comment(new String[]{"Whether creative mode players count toward the co-op scaling above.", "Spectators never count."}).define("coopCountCreativePlayers", false);
            builder.pop();
            builder.push("despawn");
            this.despawnMode = builder.comment(new String[]{"What ends the fight when the players cannot.", "NEVER: he stays until something kills him.", "ABANDONED: if no living player is within despawnRadius for", "despawnGraceSeconds, he opens a vortex and returns to his own realm.", "DEATH_COUNTDOWN: the party shares a budget of deaths, sized from the", "players present at the summon. Each death spends one, and he leaves", "when it reaches zero."}).defineEnum("despawnMode", (Enum)DespawnMode.DEATH_COUNTDOWN);
            this.despawnRadius = builder.comment(new String[]{"ABANDONED only. How far from him a living player can be and still", "count as fighting, in blocks. Large by default, since he covers ground", "quickly and a player kiting him at range is still in the fight."}).defineInRange("despawnRadius", 256.0, 16.0, 1024.0);
            this.despawnGraceSeconds = builder.comment(new String[]{"ABANDONED only. Seconds with no living player in range before he", "leaves. Short by default, matching Terraria. The radius above is large", "enough that an empty one means a wipe rather than someone briefly", "stepping away."}).defineInRange("despawnGraceSeconds", 3, 1, 60);
            this.deathBudgetPerPlayer = builder.comment(new String[]{"DEATH_COUNTDOWN only. Deaths granted per player counted at the", "summon, using the same count as the co-op scaling above."}).defineInRange("deathBudgetPerPlayer", 2, 1, 100);
            this.deathBudgetMultiplier = builder.comment(new String[]{"DEATH_COUNTDOWN only. Multiplies the whole budget, for a softer or", "harsher run without changing the per-player figure."}).defineInRange("deathBudgetMultiplier", 1.0, 0.1, 10.0);
            this.deathBudgetMinimum = builder.comment(new String[]{"DEATH_COUNTDOWN only. Minimum total budget, whatever the player count", "and multiplier work out to."}).defineInRange("deathBudgetMinimum", 2, 1, 100);
            builder.pop();
            builder.push("server");
            this.lowViewDistanceNotice = builder.comment(new String[]{"Warn when the server's view distance is too low for him.", "He is only sent to a client within the view distance, so a low", "setting makes him go invisible mid-fight while still attacking.", "Recommended: view-distance 12+.", "NEVER / LOG_ONLY / OPERATORS / EVERYONE."}).defineEnum("lowViewDistanceNotice", (Enum)ViewDistanceNotice.EVERYONE);
            this.notifyOnOutdatedDefaults = builder.comment(new String[]{"Mention it when this config still has pre-1.1.0 balance defaults.", "Existing config files never receive new defaults, so a balance pass", "only reaches fresh installs. Run '/dog config defaults' to take them;", "it only replaces values you have not changed yourself.", "Never shown if you have tuned any of them."}).define("notifyOnOutdatedDefaults", true);
            this.extendBossTrackingRange = builder.comment(new String[]{"Send his whole body to clients regardless of view distance.", "Minecraft normally only sends an entity within the view distance, so", "on a low setting most of his 340 block body is never sent and players", "see segments missing or the boss invisible while it still attacks.", "Turn off if another mod conflicts over entity tracking."}).define("extendBossTrackingRange", true);
            builder.pop();
            builder.push("progression");
            this.dragonDevourCutscene = builder.comment(new String[]{"Whether the first Ender Dragon kill plays the devour cutscene, in", "which the Devourer tears in, eats the dragon and vanishes. Cosmetic", "only: the reward below still drops when this is off."}).define("dragonDevourCutscene", true);
            this.dragonDropsReward = builder.comment(new String[]{"Whether killing the Ender Dragon gives the devour reward.", "What it gives is the loot table dog:gameplay/dragon_devour; empty it in a", "datapack to grant nothing.", "Renamed from dragonDropsCosmicLarva, so an older config reverts to the default."}).define("dragonDropsReward", true);
            this.consumeSummonItem = builder.comment(new String[]{"Whether the Cosmic Worm is used up when it summons him.", "Off by default, so one Worm can summon him repeatedly. Turn on to", "make every summon cost the full craft, which is the stricter", "progression and closer to how Terraria treats boss summons.", "Creative mode never consumes it either way."}).define("consumeSummonItem", false);
            this.shiftTimeOnSummon = builder.comment(new String[]{"Whether summoning him changes the time of day.", "False leaves the clock alone entirely, including the gradual shift", "during the summon ritual."}).define("shiftTimeOnSummon", true);
            this.summonTimeOfDay = builder.comment(new String[]{"Time of day he arrives at, in vanilla ticks.", "0 dawn, 6000 noon, 12000 dusk, 18000 midnight.", "The ritual slews toward it, then his arrival sets it exactly."}).defineInRange("summonTimeOfDay", 18000, 0, 23999);
            this.freezeDaylightCycle = builder.comment(new String[]{"Whether the daylight cycle stops while he is alive, holding the sky", "at the time above. It is restored when he dies or leaves."}).define("freezeDaylightCycle", true);
            this.setWeatherOnSummon = builder.comment(new String[]{"Whether summoning him changes the weather. The old weather is put back when he", "dies or leaves."}).define("setWeatherOnSummon", false);
            this.summonWeather = builder.comment("The sky he arrives under. THUNDER also darkens it.").defineEnum("summonWeather", (Enum)SummonWeather.THUNDER);
            this.freezeWeather = builder.comment("Whether the weather cycle stops while he is alive.").define("freezeWeather", true);
            this.summonCommands = builder.comment(new String[]{"Commands run once when he arrives, without the leading slash.", "Run as the server at permission 4, positioned on him: @s is him and ~ ~ ~ is", "where he is. Output is suppressed; failures are logged."}).defineList("summonCommands", List.of(), o -> o instanceof String);
            this.departureCommands = builder.comment("Commands run once when he dies or leaves, same rules as above.").defineList("departureCommands", List.of(), o -> o instanceof String);
            this.summonableDimensions = builder.comment(new String[]{"Dimension ids in which the Cosmic Worm can summon him, for example", "\"minecraft:overworld\". An empty list allows any dimension."}).defineList("summonableDimensions", List.of("minecraft:overworld"), o -> o instanceof String);
            this.requireOpenSky = builder.comment(new String[]{"Whether summoning needs open sky above you.", "Ignored in dimensions with no open sky anywhere, like the End and the Nether,", "so adding one to the list above is enough on its own."}).define("requireOpenSky", true);
            this.autoDetectModdedDragons = builder.comment(new String[]{"Compatibility with Ender Dragon overhaul mods, which replace the", "dragon with a custom entity that a vanilla-only check would miss,", "breaking progression. When true, any sufficiently strong entity whose", "id contains \"dragon\" and which dies in the End also counts as the", "Ender Dragon. Set false to accept only the vanilla dragon and the list", "below."}).define("autoDetectModdedDragons", true);
            this.extraDragonEntityTypes = builder.comment(new String[]{"Additional entity type ids to treat as the Ender Dragon, for reworks", "the detection above misses, for example", "\"somemod:true_ender_dragon\". Always used, even when", "autoDetectModdedDragons is false."}).defineList("extraDragonEntityTypes", List.of(), o -> o instanceof String);
            this.dragonDeathSilencedSounds = builder.comment(new String[]{"Sound ids stopped on nearby clients while the Devourer eats the", "dragon, so it never plays its death sound. Muting the entity is not", "enough, because dragon overhaul datapacks play their own death audio", "with /playsound, which only /stopsound can cancel. Ids that do not", "exist are ignored, so entries for other overhauls are harmless. The", "MUSIC category is also stopped; boss music is unaffected because it", "plays on the master channel."}).defineList("dragonDeathSilencedSounds", List.of("minecraft:entity.ender_dragon.death", "minecraft:entity.ender_dragon.growl", "minecraft:entity.ender_dragon.hurt", "minecraft:entity.warden.sonic_boom", "true_ending:music.dragon_defeat"), o -> o instanceof String);
            builder.pop();
        }
    }

    public static final class Client {
        public final ForgeConfigSpec.DoubleValue bossMusicVolume;
        public final ForgeConfigSpec.BooleanValue musicReactiveVfx;
        public final ForgeConfigSpec.DoubleValue musicReactiveIntensity;
        public final ForgeConfigSpec.BooleanValue voidVignetteEnabled;
        public final ForgeConfigSpec.DoubleValue voidVignetteIntensity;
        public final ForgeConfigSpec.DoubleValue bossBarHaloIntensity;
        public final ForgeConfigSpec.DoubleValue bossBarSpectrumIntensity;
        public final ForgeConfigSpec.DoubleValue reactiveSkyIntensity;
        public final ForgeConfigSpec.EnumValue<EffectQuality> effectQuality;
        public final ForgeConfigSpec.BooleanValue chargeEffectsEnabled;
        public final ForgeConfigSpec.BooleanValue maelstromRiftsEnabled;
        public final ForgeConfigSpec.BooleanValue screenShakeEnabled;
        public final ForgeConfigSpec.DoubleValue bodyDetailDistanceScale;
        public final ForgeConfigSpec.BooleanValue cullBuriedSegments;
        public final ForgeConfigSpec.BooleanValue bossRadarEnabled;
        public final ForgeConfigSpec.DoubleValue bossRadarSize;
        public final ForgeConfigSpec.IntValue bossRadarRange;
        public final ForgeConfigSpec.DoubleValue bossRadarOpacity;
        public final ForgeConfigSpec.BooleanValue discVisualizer;
        public final ForgeConfigSpec.ConfigValue<String> bodyGlowColor;
        public final ForgeConfigSpec.DoubleValue bossRadarDeadZone;

        public EffectQuality effectQuality() {
            return DogConfig.readEnum(this.effectQuality, EffectQuality.class);
        }

        Client(ForgeConfigSpec.Builder builder) {
            builder.push("sound");
            this.bossMusicVolume = builder.comment(new String[]{"Volume of the boss soundtrack. Independent of the vanilla Music", "slider, and scaled by Master volume only. 0 disables boss music."}).defineInRange("bossMusicVolume", 1.0, 0.0, 1.0);
            builder.pop();
            builder.push("visuals");
            this.effectQuality = builder.comment(new String[]{"Detail level for his world effects (charge rings, shockwaves, rifts).", "Lower this first if the fight runs badly.", "HIGH / MEDIUM (60%) / LOW (35%) / OFF.", "OFF still plays the same fight: only the effects go, not the boss,", "his attacks or their damage."}).defineEnum("effectQuality", (Enum)EffectQuality.HIGH);
            this.chargeEffectsEnabled = builder.comment(new String[]{"Rings and tears thrown off by his charge.", "The heaviest single effect; turn off if charges cause frame drops."}).define("chargeEffectsEnabled", true);
            this.maelstromRiftsEnabled = builder.comment(new String[]{"Draw the rifts he opens during phase 2 lunges.", "The lunge itself happens either way."}).define("maelstromRiftsEnabled", true);
            this.screenShakeEnabled = builder.comment(new String[]{"Camera shake during charges, lasers and the phase 2 eruption.", "Costs no performance; turn off for comfort."}).define("screenShakeEnabled", true);
            this.cullBuriedSegments = builder.comment(new String[]{"Skip drawing body segments buried inside solid blocks.", "He passes through terrain, so much of the body is often inside rock.", "Turn off if segments vanish while you can still see them."}).define("cullBuriedSegments", true);
            this.bodyDetailDistanceScale = builder.comment(new String[]{"How far away segments keep their spikes. Past it they draw plain.", "Spikes are most of the body's rendering cost, and most of a 340 block", "worm is far away at any moment, so this is the biggest performance", "lever after effectQuality.", "1.0 is intended. Lower for speed, raise if you see spikes pop in."}).defineInRange("bodyDetailDistanceScale", 1.0, 0.0, 8.0);
            this.bossRadarEnabled = builder.comment(new String[]{"Overhead trace of his body drawn around the crosshair, which stands", "in for you. He is 340 blocks long, so which end is near you matters", "more than a compass bearing would tell you."}).define("bossRadarEnabled", true);
            this.bossRadarSize = builder.comment(new String[]{"How far the trace spreads from the crosshair. 1.0 is the intended", "look; raise it for more room to read, lower it to keep the view clear."}).defineInRange("bossRadarSize", 1.0, 0.4, 3.0);
            this.bossRadarRange = builder.comment(new String[]{"How many blocks the outer edge represents. Anything further away is", "pinned to the edge rather than dropped."}).defineInRange("bossRadarRange", 200, 48, 1024);
            this.bossRadarOpacity = builder.comment(new String[]{"Opacity of the trace. It sits over the middle of the screen, so this", "is the setting to reach for if it distracts."}).defineInRange("bossRadarOpacity", 1.0, 0.1, 1.0);
            this.discVisualizer = builder.comment(new String[]{"Show a spectrum along the top of the screen while his record", "plays. Only while the disc is playing, nothing else."}).define("discVisualizer", true);
            this.bodyGlowColor = builder.comment(new String[]{"Colour of his outline, as RRGGBB hex.", "bodyGlow in the common config turns the outline off entirely."}).define("bodyGlowColor", "6A2FA0", o -> {
                String s;
                return o instanceof String && DogGlowColor.isValid(s = (String)o);
            });
            this.bossRadarDeadZone = builder.comment(new String[]{"Pixels around the crosshair kept clear of the radar trace. 0 turns it off.", "Scaled by bossRadarSize."}).defineInRange("bossRadarDeadZone", 14.0, 0.0, 64.0);
            this.musicReactiveVfx = builder.comment(new String[]{"Let the visuals move with the soundtrack instead of a fixed timer.", "They animate either way, so this does not turn anything off."}).define("musicReactiveVfx", true);
            this.musicReactiveIntensity = builder.comment(new String[]{"How strongly the music drives those visuals. 1.0 is the intended", "look, lower is subtler, and 0 keeps the effects but stops the music", "from moving them. Ignored when musicReactiveVfx is false."}).defineInRange("musicReactiveIntensity", 1.0, 0.0, 2.0);
            this.voidVignetteEnabled = builder.comment(new String[]{"Whether the screen edges darken while the Devourer is alive. Nothing", "about the fight depends on it."}).define("voidVignetteEnabled", true);
            this.voidVignetteIntensity = builder.comment("Strength of that edge darkening. 1.0 is the intended look.").defineInRange("voidVignetteIntensity", 1.0, 0.0, 2.0);
            this.bossBarHaloIntensity = builder.comment(new String[]{"Strength of the glow around the boss bar. 0 removes the halo and", "leaves the bar itself unchanged."}).defineInRange("bossBarHaloIntensity", 1.0, 0.0, 2.0);
            this.bossBarSpectrumIntensity = builder.comment(new String[]{"Size of the spectrum analyzer around the phase 2 boss bar.", "0 removes it. Nothing is drawn when no boss music is audible."}).defineInRange("bossBarSpectrumIntensity", 1.0, 0.0, 2.0);
            this.reactiveSkyIntensity = builder.comment(new String[]{"How strongly the phase 2 sky moves with the soundtrack.", "0 leaves the sky intact but still. Phase 1's sky never reacts."}).defineInRange("reactiveSkyIntensity", 1.0, 0.0, 2.0);
            builder.pop();
        }
    }

    public static enum SummonWeather {
        CLEAR,
        RAIN,
        THUNDER;

    }

    public static enum TauntTrigger {
        ON_BITE,
        ANY_DAMAGE,
        INTERVAL;

    }

    public static enum ViewDistanceNotice {
        NEVER,
        LOG_ONLY,
        OPERATORS,
        EVERYONE;

    }

    public static enum EffectQuality {
        HIGH(1.0f, 1.0f),
        MEDIUM(0.6f, 0.75f),
        LOW(0.35f, 0.5f),
        OFF(0.0f, 0.0f);

        private final float countScale;
        private final float detailScale;

        private EffectQuality(float countScale, float detailScale) {
            this.countScale = countScale;
            this.detailScale = detailScale;
        }

        public int count(int full) {
            return this == OFF ? 0 : Math.max(1, Math.round((float)full * this.countScale));
        }

        public int detail(int full, int min) {
            return this == OFF ? 0 : Math.max(min, Math.round((float)full * this.detailScale));
        }

        public boolean isOff() {
            return this == OFF;
        }
    }

    public static enum DespawnMode {
        NEVER,
        ABANDONED,
        DEATH_COUNTDOWN;

    }
}

