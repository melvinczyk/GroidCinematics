/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraftforge.common.ForgeConfigSpec
 *  net.minecraftforge.common.ForgeConfigSpec$BooleanValue
 *  net.minecraftforge.common.ForgeConfigSpec$Builder
 *  net.minecraftforge.common.ForgeConfigSpec$DoubleValue
 *  net.minecraftforge.common.ForgeConfigSpec$IntValue
 *  net.minecraftforge.fml.event.config.ModConfigEvent
 *  net.minecraftforge.fml.event.config.ModConfigEvent$Reloading
 *  org.apache.commons.lang3.tuple.Pair
 */
package com.groid.cinematics.added.bestiary;

import com.groid.cinematics.added.bestiary.VaskarPrefs;
import java.util.HashMap;
import java.util.Map;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import org.apache.commons.lang3.tuple.Pair;

public final class SkarrnConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec CLIENT_SPEC;
    private static ForgeConfigSpec.DoubleValue HEALTH;
    private static ForgeConfigSpec.DoubleValue DAMAGE;
    private static ForgeConfigSpec.BooleanValue SPAWN_IN_CLEARING;
    private static ForgeConfigSpec.IntValue ANTLER_COOLDOWN;
    private static ForgeConfigSpec.BooleanValue CLEARING_CORPSES;
    private static ForgeConfigSpec.BooleanValue MUSIC;
    private static ForgeConfigSpec.BooleanValue STATISTICS;
    private static ForgeConfigSpec.BooleanValue MENU_BUTTONS;
    private static ForgeConfigSpec.BooleanValue SHARE_VICTORIES;
    private static ForgeConfigSpec.BooleanValue LOADING_SCREEN;
    private static final Map<String, ForgeConfigSpec.BooleanValue> LAIRS;

    private SkarrnConfig() {
    }

    public static void statistics(ModConfigEvent e) {
        if (true) return;   // GROID: cut
        if (e.getConfig().getSpec() != CLIENT_SPEC || STATISTICS == null) {
            return;
        }
        boolean now = false;
        if (e instanceof ModConfigEvent.Reloading) {
            if ((Boolean)STATISTICS.get() != now) {
            }
        } else if ((Boolean)STATISTICS.get() != now) {
            STATISTICS.set(now);
        }
    }

    public static void statisticsChosen(boolean yes) {
        if (STATISTICS != null && (Boolean)STATISTICS.get() != yes) {
            STATISTICS.set(yes);
            STATISTICS.save();
        }
    }

    private static void lair(ForgeConfigSpec.Builder b, String builder, String key, String what) {
        LAIRS.put(builder, b.comment(what).translation("skarrn.configuration.lairs." + key).define(key, true));
    }

    public static boolean lair(String builder) {
        ForgeConfigSpec.BooleanValue v = LAIRS.get(builder);
        return v == null || !SPEC.isLoaded() || (Boolean)v.get() != false;
    }

    public static double health() {
        return (Double)HEALTH.get();
    }

    public static double damage() {
        return (Double)DAMAGE.get();
    }

    public static boolean spawnInClearing() {
        return (Boolean)SPAWN_IN_CLEARING.get();
    }

    public static boolean music() {
        return (Boolean)MUSIC.get();
    }

    public static int antlerCooldown() {
        return (Integer)ANTLER_COOLDOWN.get();
    }

    public static boolean clearingCorpses() {
        return (Boolean)CLEARING_CORPSES.get();
    }

    public static boolean menuButtons() {
        return VaskarPrefs.on("pause_buttons") && (MENU_BUTTONS == null || (Boolean)MENU_BUTTONS.get() != false);
    }

    public static boolean shareVictories() {
        return VaskarPrefs.on("moments") && (SHARE_VICTORIES == null || (Boolean)SHARE_VICTORIES.get() != false);
    }

    public static void setMenuButtons(boolean on) {
        VaskarPrefs.set("pause_buttons", on);
        if (MENU_BUTTONS != null) {
            MENU_BUTTONS.set(on);
            MENU_BUTTONS.save();
        }
    }

    public static void setLoadingScreen(boolean on) {
        VaskarPrefs.set("loading_screen", on);
        if (LOADING_SCREEN != null) {
            LOADING_SCREEN.set(on);
            LOADING_SCREEN.save();
        }
    }

    public static boolean loadingScreen() {
        return VaskarPrefs.on("loading_screen") && (LOADING_SCREEN == null || (Boolean)LOADING_SCREEN.get() != false);
    }

    static {
        LAIRS = new HashMap<String, ForgeConfigSpec.BooleanValue>();
        Pair built = new ForgeConfigSpec.Builder().configure(b -> {
            b.comment("How hard the fight is.").push("boss");
            HEALTH = b.comment("Multiplies the Skarrn's health. 1.0 is as designed.").defineInRange("health_multiplier", 1.0, 0.1, 10.0);
            DAMAGE = b.comment(new String[]{"Multiplies what the Skarrn's own attacks do.", "Only its attacks: a player's antler hits for what it says it does."}).defineInRange("damage_multiplier", 1.0, 0.1, 10.0);
            SPAWN_IN_CLEARING = b.comment(new String[]{"Whether a burnt clearing comes with its Skarrn already in it.", "Off leaves the clearing, the spawn egg and the summon command working:", "for packs that would rather place the fight themselves."}).define("spawn_in_clearing", true);
            b.pop();
            b.comment("The antler it leaves behind.").push("antler");
            ANTLER_COOLDOWN = b.comment("Ticks between uses. 400 is twenty seconds.").defineInRange("cooldown", 400, 0, 24000);
            b.pop();
            b.comment("What the burnt clearing is made of.").push("worldgen");
            CLEARING_CORPSES = b.comment(new String[]{"Whether the clearing has bodies in it.", "Needs the Remains mod; without it there are never any either way."}).define("clearing_corpses", true);
            b.pop();
            b.comment(new String[]{"Which of the great beasts' lairs the world makes. Off, no new one is made in land not yet made;", "the beast can still be summoned or hatched from its egg. Lairs already there stay."}).translation("skarrn.configuration.lairs").push("lairs");
            SkarrnConfig.lair(b, "burnt_clearing", "burnt_clearings", "The burnt clearings where the Skarrn grazes.");
            SkarrnConfig.lair(b, "sand_grotto", "sand_maw_grotto", "The Sand Maw's grotto under the desert.");
            SkarrnConfig.lair(b, "sunken_temple", "deep_mother_temple", "The Deep Mother's sunken temple in the ocean.");
            SkarrnConfig.lair(b, "swamp_hollow", "trap_crown_hollow", "The Trap Crown's hollow in the Rotmire.");
            SkarrnConfig.lair(b, "glacier_hall", "ice_colossus_hall", "The Ice Colossus's hall in the glacier.");
            SkarrnConfig.lair(b, "fire_mountain", "fire_mountain", "The Fire Mountain where the Ember Heart sleeps, and the Cinderwaste round it.");
            b.pop();
            return null;
        });
        SPEC = (ForgeConfigSpec)built.getRight();
        Pair client = new ForgeConfigSpec.Builder().configure(b -> {
            b.comment("What you hear and see.").push("sound");
            MUSIC = b.comment(new String[]{"Whether the fight has its own music.", "Off falls back to whatever the game would otherwise be playing."}).define("music", true);
            b.pop();
            b.comment("Vaskar's community. Each one also follows your own choice in ~/.vaskar/prefs.properties, which modpacks do not ship.").push("community");
            MENU_BUTTONS = b.comment("The Discord and Donate buttons in the pause menu (only without Remains, which has its own).").define("menu_buttons", true);
            SHARE_VICTORIES = b.comment("After a boss falls, a line in chat offering to share the moment (a screenshot and a ready text).").define("share_victories", true);
            LOADING_SCREEN = b.comment("Bestiary's own loading screens with pictures of the beasts (only without Remains and Opus).").define("loading_screen", true);
            b.pop();
            b.comment("Anonymous usage statistics, shared by Vaskar's mods (config/vaskars-telemetry.properties).").push("privacy");
            STATISTICS = b.comment(new String[]{"Whether anonymous numbers are sent, like how many players beat a boss. No names, no worlds.", "Off until you say yes in the intro on first start or here."}).define("statistics", false);
            b.pop();
            return null;
        });
        CLIENT_SPEC = (ForgeConfigSpec)client.getRight();
    }
}

