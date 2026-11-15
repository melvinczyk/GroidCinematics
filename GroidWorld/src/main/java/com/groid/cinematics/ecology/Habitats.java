package com.groid.cinematics.ecology;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

import java.util.List;

/**
 * GROID: where each roaming beast lives (docs/proposals/BEAST_ECOLOGY.md, the ecology table). The owner's roster of 2026-11-14: 31 roamers (19 of them also
 * keep dens). Calamities are not here: they never roam at random (each has its own way of being in the world, section 4 of the doc).
 * Biomes are vanilla or Forge/common tags ({@code #}) or biome ids, so pack biomes that carry the tags count too.
 */
public final class Habitats {
    public enum Place { GROUND, WATER, SHORE, AIR, CAVE }

    public enum Time {
        ANY, DAY, NIGHT;
        boolean fits(Level l) {
            if (this == ANY || l.dimensionType().hasFixedTime()) return true;   // the Nether and End have no day
            boolean day = l.isDay();
            return this == DAY ? day : !day;
        }
    }

    public record Habitat(String name, String id, ResourceKey<Level> dim, Place place, Time time, int weight, int min, int max,
                          String escort, int escortMin, int escortMax, List<String> biomes) {
        public boolean lives(Holder<Biome> b) {
            for (String s : biomes) {
                if (s.startsWith("#") ? b.is(Roaming.tag(s.substring(1))) : b.is(new ResourceLocation(s))) return true;
            }
            return false;
        }
    }

    private static final ResourceKey<Level> OW = Level.OVERWORLD, NE = Level.NETHER, EN = Level.END;
    private static Habitat h(String name, String id, ResourceKey<Level> dim, Place p, Time t, int w, int min, int max, String... biomes) {
        return new Habitat(name, id, dim, p, t, w, min, max, null, 0, 0, List.of(biomes));
    }
    private static Habitat he(String name, String id, ResourceKey<Level> dim, Place p, Time t, int w, String escort, int emin, int emax, String... biomes) {
        return new Habitat(name, id, dim, p, t, w, 1, 1, escort, emin, emax, List.of(biomes));
    }

    // Frequent = 3, middling = 2, rare = 1, within the beasts that fit the place and hour.
    public static final List<Habitat> ALL = List.of(
        // ---- Overworld: forests and jungles
        h("Arzuros", "m3h_arzuros", OW, Place.GROUND, Time.DAY, 3, 1, 1, "minecraft:forest", "minecraft:flower_forest", "minecraft:birch_forest", "minecraft:old_growth_birch_forest", "minecraft:meadow"),
        h("Great Jagras", "um_great_jagras", OW, Place.GROUND, Time.ANY, 3, 1, 1, "#minecraft:is_jungle", "minecraft:forest", "minecraft:dark_forest"),
        h("Anjanath", "mhef_anjanath", OW, Place.GROUND, Time.DAY, 2, 1, 1, "#minecraft:is_jungle", "minecraft:old_growth_pine_taiga", "minecraft:old_growth_spruce_taiga"),
        h("Nargacuga", "m3h_nargacuga", OW, Place.GROUND, Time.NIGHT, 2, 1, 1, "#minecraft:is_jungle", "minecraft:dark_forest"),
        h("Hercules Beetle", "antarchy_hercules_beetle", OW, Place.GROUND, Time.ANY, 3, 1, 1, "#minecraft:is_jungle", "minecraft:dark_forest"),
        h("Mantis", "antarchy_mantis", OW, Place.GROUND, Time.DAY, 3, 1, 2, "minecraft:flower_forest", "minecraft:meadow", "minecraft:cherry_grove", "#minecraft:is_jungle"),
        h("Zinogre", "um_zinogre", OW, Place.GROUND, Time.NIGHT, 2, 1, 1, "minecraft:grove", "minecraft:windswept_forest", "minecraft:taiga", "minecraft:cherry_grove", "minecraft:old_growth_spruce_taiga"),
        he("Bulldrome", "m3h_bulldrome", OW, Place.GROUND, Time.ANY, 3, "m3h_bullfango", 2, 4, "minecraft:taiga", "minecraft:snowy_taiga", "minecraft:old_growth_pine_taiga", "minecraft:old_growth_spruce_taiga"),
        // ---- Overworld: cold
        h("Popo", "m3h_popo", OW, Place.GROUND, Time.DAY, 3, 3, 5, "minecraft:snowy_plains", "minecraft:snowy_taiga", "minecraft:grove", "minecraft:ice_spikes"),
        h("Barioth", "m3h_barioth", OW, Place.GROUND, Time.ANY, 2, 1, 1, "minecraft:frozen_peaks", "minecraft:snowy_slopes", "minecraft:ice_spikes", "minecraft:jagged_peaks"),
        h("Leivekilth", "leivekilth", OW, Place.GROUND, Time.ANY, 1, 1, 1, "minecraft:frozen_peaks", "minecraft:ice_spikes", "minecraft:jagged_peaks"),
        h("Blangonga", "m3h_blangonga", OW, Place.GROUND, Time.ANY, 2, 1, 1, "minecraft:snowy_slopes", "minecraft:frozen_peaks", "minecraft:grove", "minecraft:snowy_taiga"),
        h("Khezu", "m3h_khezu", OW, Place.CAVE, Time.ANY, 2, 1, 1, "minecraft:snowy_slopes", "minecraft:frozen_peaks", "minecraft:snowy_plains", "minecraft:ice_spikes"),
        h("Zamtrios", "m3h_zamtrios", OW, Place.SHORE, Time.ANY, 2, 1, 1, "minecraft:frozen_ocean", "minecraft:deep_frozen_ocean", "minecraft:frozen_river", "minecraft:snowy_beach"),
        // ---- Overworld: water and shores
        h("Deep Sea Somnacanth", "m3h_deep_sea_somnacanth", OW, Place.WATER, Time.ANY, 1, 1, 1, "minecraft:deep_ocean", "minecraft:deep_cold_ocean", "minecraft:deep_lukewarm_ocean", "minecraft:deep_frozen_ocean"),
        h("Plesioth", "m3h_plesioth", OW, Place.WATER, Time.ANY, 2, 1, 1, "#minecraft:is_river", "minecraft:warm_ocean", "minecraft:lukewarm_ocean", "#minecraft:is_beach"),
        h("Jyuratodus", "um_jyuratodus", OW, Place.SHORE, Time.ANY, 2, 1, 1, "minecraft:swamp", "minecraft:mangrove_swamp"),
        h("Basilisk", "antarchy_basilisk", OW, Place.GROUND, Time.ANY, 2, 1, 1, "minecraft:swamp", "minecraft:mangrove_swamp"),
        h("Spit Bug", "antarchy_spit_bug", OW, Place.SHORE, Time.ANY, 3, 2, 4, "minecraft:swamp", "minecraft:mangrove_swamp", "#minecraft:is_river"),
        h("Stratoshark", "antarchy_stratoshark", OW, Place.AIR, Time.DAY, 2, 2, 3, "#minecraft:is_ocean", "#minecraft:is_beach", "minecraft:stony_shore"),
        // ---- Overworld: dry and rocky
        h("Barroth", "um_barroth", OW, Place.GROUND, Time.ANY, 2, 1, 1, "#minecraft:is_badlands"),
        he("Emperor Scorpion", "antarchy_emperor_scorpion", OW, Place.GROUND, Time.NIGHT, 2, "antarchy_scorpion", 2, 3, "minecraft:desert", "#minecraft:is_badlands"),
        h("Rakoth", "rakoth", OW, Place.GROUND, Time.ANY, 1, 1, 1, "minecraft:desert", "#minecraft:is_badlands"),
        h("Rhenokaika", "m3h_rhenokaika", OW, Place.GROUND, Time.DAY, 2, 1, 1, "minecraft:savanna_plateau", "minecraft:windswept_savanna", "minecraft:savanna"),
        h("Basarios", "m3h_basarios", OW, Place.GROUND, Time.ANY, 2, 1, 1, "minecraft:stony_peaks", "minecraft:stony_shore", "minecraft:windswept_gravelly_hills"),
        // ---- Overworld: heights
        h("Rathalos", "mhef_rathalos", OW, Place.GROUND, Time.DAY, 2, 1, 1, "minecraft:windswept_hills", "minecraft:meadow", "minecraft:savanna_plateau", "minecraft:stony_peaks"),
        h("Skrythe", "skrythe", OW, Place.GROUND, Time.ANY, 1, 1, 1, "minecraft:jagged_peaks", "minecraft:stony_peaks", "minecraft:windswept_hills"),
        // ---- Overworld: under the ground
        he("Great Girros", "um_great_girros", OW, Place.CAVE, Time.ANY, 2, "um_girros", 3, 5, "minecraft:dripstone_caves", "minecraft:lush_caves", "#minecraft:is_overworld"),
        h("Springbug", "antarchy_springbug", OW, Place.CAVE, Time.ANY, 3, 2, 4, "minecraft:lush_caves", "minecraft:dripstone_caves"),
        h("Rhyza", "rhyza", OW, Place.CAVE, Time.ANY, 1, 1, 1, "minecraft:dripstone_caves", "minecraft:deep_dark", "#minecraft:is_overworld"),
        // ---- Nether
        h("Uragaan", "m3h_uragaan", NE, Place.GROUND, Time.ANY, 2, 1, 1, "minecraft:basalt_deltas", "minecraft:nether_wastes"),
        h("Tetsucabra", "m3h_tetsucabra", NE, Place.GROUND, Time.ANY, 2, 1, 1, "minecraft:crimson_forest", "minecraft:nether_wastes"),
        h("Manticore", "antarchy_manticore", NE, Place.GROUND, Time.ANY, 2, 1, 1, "minecraft:soul_sand_valley", "minecraft:crimson_forest"),
        // ---- End
        h("Nightmare", "antarchy_nightmare", EN, Place.GROUND, Time.ANY, 2, 1, 1, "minecraft:end_highlands", "minecraft:end_midlands", "minecraft:end_barrens")
    );

    public static Habitat named(String key) {
        for (Habitat h : ALL) if (h.name().replace(" ", "_").equalsIgnoreCase(key) || h.id().equalsIgnoreCase(key)) return h;
        return null;
    }

    private Habitats() {}
}
