package com.groid.cinematics.gear.gem;

import java.util.Locale;

/**
 * GROID: the eleven element gems (docs/proposals/ENDGAME_REWARDS.md section 12). Each is worn in a socket of the Fallen fork's
 * {@code fallen_gems_affixes:element/<id>} gem and gives its wearer an aura and an ability on a cooldown ({@link ElementGems}).
 * Cooldown and range are here; the damage of each blow is a percent of the wearer's real hit in {@code groidcinematics-moves.json} ({@code gem.<id>}).
 */
public enum GemElement {
    LIGHTNING("Stormcaller", 8, 13, 0x4FB8FF, 0xF4FBFF),
    FIRE("Pillars of Cinder", 12, 11, 0xFF5A1A, 0xFFD27A),
    ICE("Glacier", 8, 12, 0x7FD6FF, 0xE8F8FF),
    WATER("Tidal Wave", 15, 13, 0x2E7BD8, 0x9FE3FF),
    STONE("Quake", 8, 8, 0x8A7A5C, 0xD9C9A0),
    SWAMP("Pestilence", 15, 11, 0x6FA02A, 0xC6E86B),
    NATURE("Verdant Surge", 15, 11, 0x4FC85A, 0xFF9AD0),
    BLOOD("Crimson Tithe", 12, 9, 0xC8142A, 0xFF6A7A),
    WIND("Cyclone", 10, 12, 0x9FE8D8, 0xFFFFFF),
    SHADOW("Umbral Clones", 12, 11, 0x6A3FB0, 0xC9A8FF),
    ENDER("Rift", 15, 12, 0xB04AF0, 0xF0B8FF);

    /** The ability's name, its cooldown (seconds, at epic with one gem) and how near a foe must be for it to go off. */
    public final String ability;
    public final int cooldown, range;
    public final int tint, tint2;

    GemElement(String ability, int cooldown, int range, int tint, int tint2) {
        this.ability = ability;
        this.cooldown = cooldown;
        this.range = range;
        this.tint = tint;
        this.tint2 = tint2;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** The move key of its blows ({@code gem.<id>}, in MoveDamage). */
    public String move() {
        return "gem." + id();
    }

    public static GemElement of(String id) {
        for (GemElement e : values()) if (e.id().equals(id)) return e;
        return null;
    }
}
