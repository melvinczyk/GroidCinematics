/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.core.registries.BuiltInRegistries
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.ai.attributes.Attribute
 *  net.minecraft.world.entity.ai.attributes.AttributeInstance
 *  net.minecraft.world.entity.ai.attributes.AttributeModifier$Operation
 *  net.minecraft.world.entity.ai.attributes.Attributes
 *  net.minecraftforge.common.ForgeConfigSpec
 *  net.minecraftforge.common.ForgeConfigSpec$BooleanValue
 *  net.minecraftforge.common.ForgeConfigSpec$Builder
 *  net.minecraftforge.common.ForgeConfigSpec$DoubleValue
 *  net.minecraftforge.event.entity.EntityJoinLevelEvent
 *  net.minecraftforge.fml.config.IConfigSpec
 *  net.minecraftforge.fml.config.ModConfig$Type
 */
package com.groid.cinematics.added.bestiary;

import com.groid.cinematics.added.bestiary.Spawns;
import com.groid.cinematics.added.bestiary.beasts.Beast;
import com.groid.cinematics.added.bestiary.neo.fml.ModContainer;
import com.groid.cinematics.added.bestiary.neo.neoforge.common.NeoForge;
import com.groid.cinematics.added.bestiary.neo.neoforge.event.entity.living.LivingIncomingDamageEvent;
import com.groid.cinematics.added.bestiary.v21.V;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.fml.config.IConfigSpec;
import net.minecraftforge.fml.config.ModConfig;

public final class MobConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.DoubleValue HEALTH;
    public static final ForgeConfigSpec.DoubleValue DAMAGE;
    private static final Map<String, Mob> MOBS;
    private static final String T = "skarrn.configuration.mobs.";
    private static final ResourceLocation ID;
    private static final String SEEN = "skarrn_seen";

    private MobConfig() {
    }

    private static void mob(ForgeConfigSpec.Builder b, String key, double health, double damage, double armor, double speed) {
        b.translation("entity.bestiary." + key).push(key);
        MobConfig.define(b, key, health, damage, armor, speed);
        b.pop();
    }

    private static void wild(ForgeConfigSpec.Builder b, String key, double health, double damage, double armor, double speed, int weight, int min, int max, String ... biomes) {
        b.translation("entity.bestiary." + key).push(key);
        Spawns.define(b, key, MobConfig.define(b, key, health, damage, armor, speed), weight, min, max, biomes);
        b.pop();
    }

    private static ForgeConfigSpec.BooleanValue define(ForgeConfigSpec.Builder b, String key, double health, double damage, double armor, double speed) {
        ForgeConfigSpec.BooleanValue on = b.comment("Whether new ones come into the world.").translation("skarrn.configuration.mobs.spawning").define("spawning", true);
        ForgeConfigSpec.DoubleValue h = b.comment("Full health, in half-hearts.").translation("skarrn.configuration.mobs.health").defineInRange("health", health, 1.0, 4096.0);
        ForgeConfigSpec.DoubleValue d = damage < 0.0 ? null : b.comment("The weight of their blows; everything they do is scaled by it over the default.").translation("skarrn.configuration.mobs.damage").defineInRange("damage", damage, 0.0, 1024.0);
        ForgeConfigSpec.DoubleValue a = b.comment("Armor points.").translation("skarrn.configuration.mobs.armor").defineInRange("armor", armor, 0.0, 30.0);
        ForgeConfigSpec.DoubleValue s = speed < 0.0 ? null : b.comment("How fast they walk (a zombie has 0.23).").translation("skarrn.configuration.mobs.speed").defineInRange("speed", speed, 0.01, 2.0);
        MOBS.put(key, new Mob(on, h, d, a, s, health, damage, armor, speed));
        return on;
    }

    private static boolean loaded() {
        return SPEC.isLoaded();
    }

    @Nullable
    private static Mob of(Entity e) {
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType());
        return "bestiary".equals(id.getNamespace()) ? MOBS.get(id.getPath()) : null;
    }

    public static double pace(Beast beast) {
        if (!MobConfig.loaded()) {
            return 1.0;
        }
        Mob m = MobConfig.of((Entity)beast);
        return m == null || m.speed() == null ? 1.0 : (Double)m.speed().get() / m.speed0();
    }

    public static void apply(LivingEntity e, boolean fresh) {
        if (!MobConfig.loaded()) {
            return;
        }
        Mob m = MobConfig.of((Entity)e);
        if (m == null) {
            return;
        }
        float max = e.getMaxHealth();
        float frac = max > 0.0f ? e.getHealth() / max : 1.0f;
        MobConfig.set(e, Attributes.MAX_HEALTH, (Double)HEALTH.get() * (Double)m.health().get() / m.health0() - 1.0, AttributeModifier.Operation.MULTIPLY_BASE);
        if (fresh) {
            e.setHealth(e.getMaxHealth());
        } else if (e.getMaxHealth() != max) {
            e.setHealth(Math.max(1.0f, frac * e.getMaxHealth()));
        }
        MobConfig.set(e, Attributes.ARMOR, (Double)m.armor().get() - m.armor0(), AttributeModifier.Operation.ADDITION);
        if (m.speed() != null && !(e instanceof Beast)) {
            MobConfig.set(e, Attributes.MOVEMENT_SPEED, (Double)m.speed().get() / m.speed0() - 1.0, AttributeModifier.Operation.MULTIPLY_BASE);
        }
    }

    private static void set(LivingEntity e, Attribute attr, double amount, AttributeModifier.Operation op) {
        AttributeInstance a = e.getAttribute(attr);
        if (a == null) {
            return;
        }
        if (Math.abs(amount) < 1.0E-6) {
            a.removeModifier(V.uuid(ID));
        } else {
            V.replaceModifier(a, V.modifier(ID, amount, op));
        }
    }

    private static void join(EntityJoinLevelEvent e) {
        boolean first;
        Entity entity;
        if (e.getLevel().isClientSide() || !MobConfig.loaded() || !((entity = e.getEntity()) instanceof LivingEntity)) {
            return;
        }
        LivingEntity mob = (LivingEntity)entity;
        Mob m = MobConfig.of((Entity)mob);
        if (m == null) {
            return;
        }
        boolean bl = first = !mob.getTags().contains(SEEN);
        if (first && !((Boolean)m.spawning().get()).booleanValue()) {
            e.setCanceled(true);
            return;
        }
        if (first) {
            mob.addTag(SEEN);
        }
        MobConfig.apply(mob, first && !e.loadedFromDisk());
    }

    private static void hurt(LivingIncomingDamageEvent e) {
        if (!MobConfig.loaded()) {
            return;
        }
        Entity by = e.getSource().getEntity();
        if (by == null) {
            return;
        }
        Mob m = MobConfig.of(by);
        if (m == null) {
            return;
        }
        double k = (Double)DAMAGE.get() * (m.damage() != null && m.damage0() > 0.0 ? (Double)m.damage().get() / m.damage0() : 1.0);
        if (k != 1.0) {
            e.setAmount((float)((double)e.getAmount() * k));
        }
    }

    public static void register(ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, (IConfigSpec<?>)SPEC, "skarrn-mobs.toml");
        NeoForge.EVENT_BUS.addListener(MobConfig::join);
        NeoForge.EVENT_BUS.addListener(MobConfig::hurt);
    }

    static {
        MOBS = new LinkedHashMap<String, Mob>();
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.comment(new String[]{"Vaskars Bestiary - every creature, one section each. The defaults are the numbers the mod is made with.", "Kept with each world (serverconfig/); put a copy in defaultconfigs/ for every new world. A server sends", "it to whoever joins. In game: Mods > Vaskars Bestiary > Config.", "", "  spawning  false: no new ones come into the world - not in their clearings and lairs, not again after one", "            is killed, not from eggs or /summon.", "  health    their full health in half-hearts.", "  damage    the weight of their blows: everything they do is scaled by this over the default.", "  armor     armor points.", "  speed     how fast they walk (the game's movement speed: a zombie has 0.23).", "  weight, minGroup, maxGroup, biomes   for the ones that come of themselves: how often, how many and where.", "            These take effect when the world is next opened.", "", "The Skarrn's health_multiplier and damage_multiplier in skarrn-common.toml still count, on top of this."}).translation("skarrn.configuration.mobs.global").push("global");
        HEALTH = b.comment("Every creature's health is multiplied by this, on top of its own setting.").translation("skarrn.configuration.mobs.healthMultiplier").defineInRange("healthMultiplier", 1.0, 0.05, 20.0);
        DAMAGE = b.comment("Every creature's damage is multiplied by this, on top of its own setting.").translation("skarrn.configuration.mobs.damageMultiplier").defineInRange("damageMultiplier", 1.0, 0.0, 20.0);
        b.pop();
        b.comment("The lightning stag of the burnt clearings.").translation("skarrn.configuration.mobs.stag").push("stag");
        MobConfig.mob(b, "skarrn", 288.0, 14.0, 8.0, 0.22);
        b.pop();
        b.comment(new String[]{"The great beasts, one in each lair. They grow by half again for every hunter beyond the first, on top of this.", "The Sand Maw, the Deep Mother and the Trap Crown do not walk, so they have no speed."}).translation("skarrn.configuration.mobs.beasts").push("beasts");
        MobConfig.mob(b, "sand_maw", 300.0, 12.0, 4.0, -1.0);
        MobConfig.mob(b, "deep_mother", 360.0, 12.0, 4.0, -1.0);
        MobConfig.mob(b, "trap_crown", 380.0, 12.0, 6.0, -1.0);
        MobConfig.mob(b, "ember_heart", 400.0, 16.0, 8.0, 0.2);
        MobConfig.mob(b, "ice_colossus", 650.0, 16.0, 12.0, 0.2);
        b.pop();
        b.comment("The ones who keep the great beasts' lairs.").translation("skarrn.configuration.mobs.guards").push("guards");
        MobConfig.mob(b, "glacier_warden", 70.0, 10.0, 8.0, 0.2);
        MobConfig.mob(b, "frostling", 12.0, 3.0, 0.0, 0.27);
        b.pop();
        b.comment("The folk of the wild: in the hills, the woods, by the rivers and in the night.").translation("skarrn.configuration.mobs.wilds").push("wilds");
        MobConfig.wild(b, "kobold", 14.0, 3.0, 0.0, 0.32, 12, 1, 3, "#minecraft:is_overworld");
        MobConfig.wild(b, "night_flutter", 12.0, 3.0, 0.0, 0.3, 6, 4, 8, "#minecraft:is_overworld");
        MobConfig.wild(b, "frost_wolf", 22.0, 4.0, 2.0, 0.33, 4, 2, 4, "#c:is_cold/overworld");
        MobConfig.wild(b, "eagle_owl", 16.0, 4.0, 0.0, 0.2, 4, 1, 2, "minecraft:taiga", "minecraft:old_growth_pine_taiga", "minecraft:old_growth_spruce_taiga", "minecraft:dark_forest", "minecraft:windswept_hills", "minecraft:windswept_forest", "minecraft:windswept_gravelly_hills", "minecraft:grove", "minecraft:forest");
        MobConfig.wild(b, "wisp", 2.0, -1.0, 0.0, 0.2, 15, 1, 2, "minecraft:swamp", "minecraft:mangrove_swamp", "bestiary:rotmire", "bestiary:rotmire_edge");
        MobConfig.wild(b, "nix", 30.0, 5.0, 0.0, 0.2, 3, 1, 1, "minecraft:swamp", "minecraft:mangrove_swamp", "bestiary:rotmire");
        MobConfig.wild(b, "mountain_troll", 70.0, 8.0, 6.0, 0.24, 6, 1, 1, "#minecraft:is_mountain");
        MobConfig.wild(b, "bridge_troll", 70.0, 8.0, 6.0, 0.24, 4, 1, 1, "minecraft:swamp", "minecraft:mangrove_swamp", "minecraft:river", "bestiary:rotmire");
        MobConfig.wild(b, "ent", 90.0, 10.0, 6.0, 0.24, 3, 1, 1, "minecraft:forest", "minecraft:flower_forest", "minecraft:birch_forest", "minecraft:old_growth_birch_forest", "minecraft:dark_forest", "minecraft:taiga", "minecraft:old_growth_pine_taiga", "minecraft:old_growth_spruce_taiga", "minecraft:cherry_grove");
        MobConfig.wild(b, "forest_troll", 70.0, 8.0, 6.0, 0.24, 5, 1, 1, "minecraft:dark_forest", "minecraft:old_growth_pine_taiga", "minecraft:old_growth_spruce_taiga", "minecraft:old_growth_birch_forest", "minecraft:birch_forest");
        b.pop();
        b.comment("The creatures of the Rotmire, the moor round the Trap Crown's hollow.").translation("skarrn.configuration.mobs.rotmire").push("rotmire");
        MobConfig.wild(b, "mire_adder", 14.0, 3.0, 0.0, 0.22, 30, 1, 2, "bestiary:rotmire", "bestiary:rotmire_edge 15 1 2");
        MobConfig.wild(b, "vine_viper", 10.0, 2.0, 0.0, 0.3, 25, 1, 2, "bestiary:rotmire", "bestiary:rotmire_edge 12 1 2");
        MobConfig.wild(b, "moss_python", 30.0, 2.0, 2.0, 0.16, 10, 1, 1, "bestiary:rotmire", "bestiary:rotmire_edge 5 1 1");
        MobConfig.wild(b, "bog_toad", 8.0, -1.0, 0.0, 0.18, 20, 2, 4, "bestiary:rotmire", "bestiary:rotmire_edge 10 2 4");
        MobConfig.wild(b, "bloat_toad", 16.0, -1.0, 0.0, 0.13, 8, 1, 2, "bestiary:rotmire", "bestiary:rotmire_edge 4 1 2");
        MobConfig.wild(b, "moor_dragonfly", 3.0, -1.0, 0.0, 0.3, 30, 2, 4, "bestiary:rotmire", "bestiary:rotmire_edge 12 2 4");
        b.pop();
        b.comment("The creatures of the Cinderwaste round the Fire Mountain, and the spark fawns of the burnt clearings.").translation("skarrn.configuration.mobs.cinderwaste").push("cinderwaste");
        MobConfig.wild(b, "lava_lizard", 6.0, -1.0, 0.0, 0.3, 30, 2, 4, "bestiary:cinderwaste", "bestiary:cinderwaste_edge 14 1 3");
        MobConfig.wild(b, "glow_newt", 10.0, -1.0, 0.0, 0.13, 12, 1, 2, "bestiary:cinderwaste");
        MobConfig.wild(b, "cinder_iguana", 24.0, 4.0, 0.0, 0.2, 8, 1, 2, "bestiary:cinderwaste", "bestiary:cinderwaste_edge 6 1 1");
        MobConfig.wild(b, "bombardier", 8.0, -1.0, 0.0, 0.22, 14, 1, 3, "bestiary:cinderwaste", "bestiary:cinderwaste_edge 8 1 2");
        MobConfig.wild(b, "slagback", 30.0, 4.0, 8.0, 0.14, 6, 1, 1, "bestiary:cinderwaste");
        MobConfig.wild(b, "fire_beetle", 3.0, -1.0, 0.0, 0.25, 14, 3, 6, "bestiary:cinderwaste", "bestiary:cinderwaste_edge 10 3 5");
        MobConfig.wild(b, "ash_hen", 6.0, -1.0, 0.0, 0.25, 20, 2, 4, "bestiary:cinderwaste_edge");
        MobConfig.mob(b, "spark_fawn", 6.0, -1.0, 0.0, 0.32);
        b.pop();
        b.comment("The animals of the land: the Nether's ember boars, the mist stags of the woods, the rock crabs.").translation("skarrn.configuration.mobs.animals").push("animals");
        MobConfig.wild(b, "ember_boar", 30.0, 5.0, 0.0, 0.25, 10, 2, 4, "minecraft:crimson_forest", "minecraft:nether_wastes");
        MobConfig.wild(b, "mist_stag", 20.0, -1.0, 0.0, 0.28, 6, 1, 3, "#minecraft:is_forest");
        MobConfig.wild(b, "rock_crab", 24.0, 4.0, 8.0, 0.2, 12, 1, 2, "#minecraft:is_overworld");
        b.pop();
        b.comment("The creatures of the desert.").translation("skarrn.configuration.mobs.desert").push("desert");
        MobConfig.wild(b, "fennec", 8.0, 2.0, 0.0, 0.3, 5, 1, 2, "minecraft:desert");
        MobConfig.wild(b, "jerboa", 3.0, -1.0, 0.0, 0.34, 7, 2, 4, "minecraft:desert");
        MobConfig.wild(b, "deathstalker", 12.0, 3.0, 4.0, 0.26, 4, 1, 2, "minecraft:desert");
        MobConfig.wild(b, "camel_spider", 10.0, 4.0, 0.0, 0.3, 3, 1, 1, "minecraft:desert");
        MobConfig.wild(b, "horned_viper", 8.0, 3.0, 0.0, 0.2, 4, 1, 1, "minecraft:desert");
        MobConfig.wild(b, "lappet_vulture", 14.0, 3.0, 0.0, 0.22, 3, 1, 3, "minecraft:desert");
        MobConfig.wild(b, "dung_beetle", 4.0, -1.0, 0.0, 0.14, 6, 1, 3, "minecraft:desert");
        MobConfig.wild(b, "oryx", 22.0, 5.0, 0.0, 0.24, 4, 3, 6, "minecraft:desert");
        b.pop();
        b.comment("The undead of the desert tombs and the worm priest who keeps them.").translation("skarrn.configuration.mobs.tomb").push("tomb");
        MobConfig.mob(b, "tomb_mummy", 30.0, 5.0, 2.0, 0.19);
        MobConfig.mob(b, "tomb_guard", 26.0, 6.0, 6.0, 0.24);
        MobConfig.mob(b, "jackal_mummy", 20.0, 5.0, 0.0, 0.36);
        MobConfig.mob(b, "worm_priest", 120.0, 4.0, 4.0, 0.22);
        b.pop();
        SPEC = b.build();
        ID = new ResourceLocation("bestiary", "config");
    }

    private record Mob(ForgeConfigSpec.BooleanValue spawning, ForgeConfigSpec.DoubleValue health, @Nullable ForgeConfigSpec.DoubleValue damage, ForgeConfigSpec.DoubleValue armor, @Nullable ForgeConfigSpec.DoubleValue speed, double health0, double damage0, double armor0, double speed0) {
    }
}

