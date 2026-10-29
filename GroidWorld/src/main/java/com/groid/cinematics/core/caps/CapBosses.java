package com.groid.cinematics.core.caps;

import java.util.List;

/**
 * The bosses whose damage is capped (the apex, tier-4 ones, and the Annihilation Pursuer, an elite one that keeps its cap) and the numbers they start with. The numbers are what the boss actually loses:
 * after armor, Resistance and protection, so 100,000 damage that armor brings down to 2,000 costs a boss capped at 1,000 exactly 1,000.
 * Operators change them in {@code /groid config} under Boss fights > Damage caps.
 */
public final class CapBosses {
    /** {@code key} names the settings ({@code <key>_max_per_hit}); {@code hit} and {@code perSecond} are the defaults (0 would mean no limit). */
    public record Boss(String id, String key, String label, double hit, double perSecond) {}

    public static final List<Boss> ALL = List.of(
            new Boss("netherman:azazel", "azazel", "Azazel", 870, 870),
            new Boss("minecraft:ender_dragon", "ender_dragon", "Ender Dragon", 220, 320),
            new Boss("alexscaves:luxtructosaurus", "luxtructosaurus", "Luxtructosaurus", 705, 705),
            new Boss("alexscaves:tremorzilla", "tremorzilla", "Tremorzilla", 580, 580),
            new Boss("dungeonnowloading:fairkeeper_boros", "boros", "Boros", 990, 990),
            new Boss("dungeonnowloading:fairkeeper_ouros", "ouros", "Ouros", 990, 990),
            new Boss("block_factorys_bosses:infernal_dragon", "infernal_dragon", "Infernal Dragon", 725, 725),
            new Boss("block_factorys_bosses:underworld_knight", "underworld_knight", "Underworld Knight", 705, 705),
            new Boss("legendary_monsters:annihilation_pursuer", "annihilation_pursuer", "Annihilation Pursuer", 620, 620),
            new Boss("groidcinematics:annihilation_alpha", "annihilation_alpha", "Annihilation Alpha", 930, 930),   // 1.5x the Pursuer's, as it has 1.5x the life
            new Boss("alexsmobs:void_worm", "void_worm", "Void Worm", 625, 625),
            new Boss("block_factorys_bosses:sandworm", "sandworm", "Sandworm (Sirok)", 890, 890),
            new Boss("eeeabsmobs:realm_warden", "realm_warden", "Realm Warden", 1040, 1040),
            new Boss("eeeabsmobs:nameless_guardian", "nameless_guardian", "Nameless Guardian", 880, 880),
            new Boss("ydtwo:twisted_warden", "twisted_warden", "Twisted Warden", 805, 805),
            new Boss("groidcinematics:paimon", "paimon", "Paimon", 700, 700),   // the True Paimon only: his Echo is its own entity (paimon_echo) and is not capped
            // the altar's ladder (minibosses: a small share of their health a blow, so player scale decides nothing)
            new Boss("groidcinematics:called_thing", "called_thing", "The Called Thing", 70, 140),
            new Boss("groidcinematics:lord_of_gehinnom", "lord_of_gehinnom", "The Lord of Gehinnom", 80, 160));

    private CapBosses() {}
}
