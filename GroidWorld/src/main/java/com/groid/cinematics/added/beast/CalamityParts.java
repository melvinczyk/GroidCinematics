package com.groid.cinematics.added.beast;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.world.entity.Mob;

/**
 * GROID: each calamity's own part set (docs/ENDGAME.md section 7.9; owner, 2026-11-24): three or four named parts, each one of the beast's zones (or boxes)
 * under a name of its own ("Lava Throat"). Only these drop an item when broken (the other zones still break: the wounds, the slowing and the weaker blows
 * are unchanged), and while one is broken the moves it powers are off the beast's list (KOTM calamities; {@code KotmBeast.brainTick} asks {@link #locked}).
 * The zone name stays the part's kind for the addon and Beast Essence; the title is its name on the item.
 */
public final class CalamityParts {
    private CalamityParts() {}

    /** A signature part: its name on the item and the moves that are off while it is broken. */
    public record Sig(String title, Set<String> locks) {}

    private static final Map<String, Map<String, Sig>> TABLE = new LinkedHashMap<>();

    private static void set(String beast, String... zoneTitleLocks) {
        Map<String, Sig> m = new LinkedHashMap<>();
        for (int i = 0; i < zoneTitleLocks.length; i += 3)
            m.put(zoneTitleLocks[i], new Sig(zoneTitleLocks[i + 1], zoneTitleLocks[i + 2].isEmpty() ? Set.of() : Set.of(zoneTitleLocks[i + 2].split(" "))));
        TABLE.put(beast, m);
    }

    static {
        // beast id path, then (zone, title, moves it powers) three at a time
        set("kotm_vissiyah", "head", "Lava Throat", "lava_beam spit_fire", "right_wing", "Cinder Wing", "wingstorm sky_crush", "tail_tip", "Spined Brand", "tail_spines spine_recall",
                "body", "Furnace Heart", "firestorm ember_rain");
        set("kotm_titanoserpant", "head", "Venom Fang", "venom_jet bite", "tail", "Drowned Coil", "constrict crush_coil coil tide_cage", "tail_tip", "Riptide Fin", "whiplash tail_right tail_left",
                "right_arm", "Serpent Talon", "claw maul_combo");
        set("kotm_grugantuar", "body", "Rail Cannon Core", "rail_slugs rail_mortar rail_cannon", "right_arm", "Piston Fist", "piston_fist hammerfall pile_driver",
                "head", "Spotter Eye", "spotter_flare carpet_bomb", "left_leg", "Siege Greave", "siege_stride iron_march");
        set("kotm_anguirus", "body", "Spined Carapace", "spinestorm back_spines", "head", "Tectonic Maw", "seismic_beam tectonic", "tail", "Slab Tail", "slab_flip rollcrash",
                "left_leg", "Burrower Claw", "pit pits sniff_and_dig");
        set("kotm_kinghog", "head", "Nether Tusk", "nether_rend skullcrack", "left_arm", "Pillar Fist", "pillar_toss anvil_toss club", "right_arm", "Drum Fist", "quake_drum chest_beat tantrum",
                "body", "Netherforged Hide", "rampage bull_rush");
        set("kotm_caligan", "fins", "Saw Fins", "sawstorm saw_throw flying_saw", "right_arm", "Buzz Arm", "buzz_saw sawblender saw_frenzy", "head", "Cutter Jaw", "arc_cutter slash",
                "tail", "Scrap Tail", "scrapnel saw_lunge");
        set("kotm_dragan", "left_arm", "Saber Arm", "bladedance saber_dash parry", "right_arm", "Boomerang Arm", "saber_boomerang saw_disc", "tail_tip", "Buzz Saw Tail", "guillotine",
                "left_wing", "Glacier Wing", "tempest onslaught");
        set("kotm_lucimus", "head", "Star Laser", "star_beam comet", "left_arm", "Astral Hand", "astral orrery", "tail", "Comet Tail", "starfall meteor_storm",
                "body", "Halo Core", "seize_crush dive_bite");
        set("kotm_nostarion", "head", "Antler Crown", "gore_combo gore antler_toss", "tail", "Mana Tail", "grove_beam groveburst grove", "body", "Sapling Hide", "sapling root_snare bramble_wall",
                "front_left_leg", "Stampeding Hoof", "stampede quake");
        set("kotm_nectra", "tail", "Hive Stinger", "sting sting_dive hive_ray", "left_wing", "Drone Wing", "drone_ring buffet", "right_wing", "Swarm Wing", "swarm drone_column",
                "head", "Royal Antennae", "decree royal_guard barrage");
        set("kotm_fish_nectra", "tail", "Pin Stinger", "stinger_dive sting double", "head", "Mana Antennae", "grand_hex sigilstorm mirror", "left_wing", "Sigil Wing", "sigil_spikes hex_flurry",
                "front_right_leg", "Pinning Leg", "leg_pin pinning");
        set("kotm_titanosalmon", "head", "Tide Jaw", "tide_jet snap", "tail_tip", "Flood Tail", "tail_slap flood maelstrom", "left_arm", "Spawning Fin", "spawn bubble_net",
                "body", "Breach Hide", "breach geysers");
        set("kotm_skewdan", "left_wing", "Gale Wing", "gale_beam wing_sweep wingdrop", "right_wing", "Shade Wing", "cyclone wing_grab", "tail", "Shadow Tail", "tailstorm tail_right tail_left",
                "head", "Night Maw", "rend_combo");
        set("kotm_grumpzilla", "head", "Chorus Maw", "sonic_beam chorus deafen tongue_lash", "tail_tip", "Sculk Tail", "sculk_bells sculk_eruption spike_line", "right_arm", "Rake Claw", "claw_rake maul",
                "body", "Blackout Belly", "blackout belly_slam");
        set("kotm_anglopine", "head", "Lure Horn", "lure spine_ray", "tail", "Quill Tail", "quill_call spiral quillstorm", "body", "Bristle Hide", "bristle roll flurry",
                "left_arm", "Digging Claw", "burrow antlion_pit");
        set("kotm_jet_oxuwar", "right_arm", "Rocket Fist", "rocket_fist jet_punch both_fists", "left_arm", "Grapple Claw", "grapple_claw twin_slam", "body", "Afterburner", "afterburner flank_boost jet_slam",
                "head", "Jet Visor", "jet_beam orbital");
        // beasts with boxes of their own (their moves are the brain's, not locked here)
        set("antarchy_kraken", "tentacle_arms", "Abyssal Tentacles", "", "head", "Beak of the Deep", "", "back_head", "Deep Eye", "", "crest", "Leviathan Crest", "");
        set("kotm_king_gumborah", "center_head", "Crown Maw", "", "left_wing", "Left Storm Wing", "", "right_wing", "Right Storm Wing", "", "tail", "Gum Tail", "");
        set("antarchy_king", "center_head", "Frost Crown", "", "left_head", "Ember Head", "", "right_head", "Rime Head", "", "left_wing", "Glacier Wing", "");
        set("antarchy_queen", "center_head", "Blood Crown", "", "left_head", "Violet Head", "", "right_head", "Crimson Head", "", "left_wing", "Veil Wing", "");
    }

    /** The signature part of this beast's zone, or null if that zone is not one of its parts. */
    public static Sig of(String beast, String zone) {
        Map<String, Sig> m = TABLE.get(beast);
        return m == null ? null : m.get(zone);
    }

    public static int count(String beast) {
        Map<String, Sig> m = TABLE.get(beast);
        return m == null ? 0 : m.size();
    }

    /** Whether a broken signature part of this beast switches the move off (a KOTM calamity's zones). */
    public static boolean locked(Mob mob, String move) {
        BeastParts bp = BeastParts.get(mob);
        if (bp == null) return false;
        var key = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
        Map<String, Sig> m = key == null ? null : TABLE.get(key.getPath());
        if (m == null) return false;
        for (int i = 0; i < bp.size(); i++) {
            BeastParts.Spec sp = bp.spec(i);
            Sig sig = m.get(sp.name());
            if (sig != null && sig.locks().contains(move) && bp.broken(sp)) return true;
        }
        return false;
    }
}
