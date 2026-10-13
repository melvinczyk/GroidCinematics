package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The Wisp only knows what it has been near. It goes where its player goes, so a thing that lives in the End is a blank to it until they have been to the
 * End ("What's the Obliterator?" "I don't know. We haven't been there yet."), and the Nether's old powers until the Nether. A boss they have beaten is
 * always known. And now and then, idly, it lets slip a little of what it does know: about a boss they have beaten, or a place they have been
 * ({@code lorewhisper_*} lines, from the lore bible).
 */
final class WispLoreGate {
    private WispLoreGate() {}

    private record Gate(String[] words, String place, String boss) {}

    private static final ResourceLocation END = ResourceLocation.fromNamespaceAndPath("minecraft", "story/enter_the_end"), NETHER = ResourceLocation.fromNamespaceAndPath("minecraft", "story/enter_the_nether");

    private static final List<Gate> GATES = List.of(
            new Gate(new String[]{"obliterator"}, "end", "obliterator"),
            new Gate(new String[]{"annihilation pursuer", "pursuer"}, "end", "pursuer"),
            new Gate(new String[]{"ender guardian", "end guardian"}, "end", "ender_guardian"),
            new Gate(new String[]{"void worm"}, "end", "titans"),
            new Gate(new String[]{"ignis", "fire king"}, "nether", "ignis"),
            new Gate(new String[]{"netherite monstrosity", "monstrosity"}, "nether", "monstrosity"),
            new Gate(new String[]{"hadean enforcer", "enforcer"}, "nether", "enforcer"),
            new Gate(new String[]{"ur ghast", "urghast", "ur-ghast"}, "nether", "urghast"),
            new Gate(new String[]{"sanctum", "sanctums", "treacherous candle", "treacherous candles"}, "nether", ""),
            new Gate(new String[]{"papon", "papons"}, "papons", ""));

    static boolean been(ServerPlayer p, String place) {
        var adv = p.getServer().getAdvancements().getAdvancement(place.equals("end") ? END : NETHER);
        return adv != null && p.getAdvancements().getOrStartProgress(adv).isDone();
    }

    /** Asked about something it cannot know yet: what it says instead; else null. */
    static String unknown(ServerPlayer p, String text) {
        String t = " " + text.toLowerCase(Locale.ROOT).replaceAll("[^a-z ]", " ").replaceAll("\\s+", " ") + " ";
        for (Gate g : GATES)
            for (String w : g.words)
                if (t.contains(" " + w + " ") || t.contains(" " + w + "s ")) {
                    if (been(p, g.place) || !g.boss.isEmpty() && WispProgress.felled(p, g.boss)) return null;
                    String name = w.equals("pursuer") ? "the Pursuer" : Character.toUpperCase(w.charAt(0)) + w.substring(1);
                    return WispLines.say(p, "gate_" + g.place, "name", name);
                }
        return null;
    }

    /** Bosses with whispers, by {@link WispProgress} id, and the places. */
    private static final String[] BOSSES = {"wither", "harbinger", "dragon", "ender_guardian", "obliterator", "monstrosity", "ignis", "enforcer", "leviathan", "scylla", "maledictus", "remnant", "pharaoh", "helvar"};

    /** Whether they have ever been down where the light goes quiet. It remembers. */
    private static final String DEEP = "GroidWispDeep";

    /** Notes a player standing deep down (all that lives there has been awake a long time); called while they play. */
    static void noteDeep(ServerPlayer p) {
        if (p.getBlockY() < 0) p.getPersistentData().putBoolean(DEEP, true);
    }

    private static boolean deep(ServerPlayer p) {
        return p.getPersistentData().getBoolean(DEEP) || p.getBlockY() < 0;
    }

    /** Now and then, a little of what it knows: about something they have beaten or somewhere they have been. Null most of the time. */
    static String whisper(ServerPlayer p, RandomSource r) {
        List<String> known = new ArrayList<>();
        // A boss they have beaten is always known.
        for (String b : BOSSES) if (WispProgress.felled(p, b)) known.add("lorewhisper_" + b);
        // The lordlings and watchers of the pack: a few more corners of the ledger.
        if (WispProgress.felled(p, "paladin")) known.add("lorewhisper_paladin");
        if (WispProgress.felled(p, "champion")) known.add("lorewhisper_champion");
        if (WispProgress.felled(p, "warlock")) known.add("lorewhisper_warlock");
        if (WispProgress.felled(p, "husks")) known.add("lorewhisper_husks");
        if (WispProgress.felled(p, "roaring")) known.add("lorewhisper_roaring");
        if (WispProgress.felled(p, "titans")) known.add("lorewhisper_titans");
        if (WispProgress.felled(p, "fairkeepers")) known.add("lorewhisper_fairkeepers");
        if (WispProgress.felled(p, "construct")) known.add("lorewhisper_grave_construct");
        if (WispProgress.felled(p, "unbreakable")) known.add("lorewhisper_piglin_champion");
        if (WispProgress.felled(p, "builderguard") || WispProgress.felled(p, "builderthings") || WispProgress.felled(p, "golems2")) {
            known.add("lorewhisper_builder_machines");
            known.add("lorewhisper_golems");
        }
        // Places, and the things that live in them.
        if (been(p, "nether")) {
            known.add("lorewhisper_nether");
            known.add("lorewhisper_sanctum");
            known.add("lorewhisper_candles");
            known.add("lorewhisper_netherborn");
            known.add("lorewhisper_forged_in_flame");
            // Its old wars, and the king sealed in the middle of them.
            known.add("lorewhisper_invaders");
            known.add("lorewhisper_demons");
            known.add("lorewhisper_soul_forge");
            known.add("lorewhisper_burning_arena");
            known.add("lorewhisper_flame");
            known.add("lorewhisper_entered");
        }
        if (been(p, "end")) {
            known.add("lorewhisper_end");
            known.add("lorewhisper_wardens");
            known.add("lorewhisper_endborn");
            // Its people, its door, and what the hound does when the jail dies.
            known.add("lorewhisper_endermen");
            known.add("lorewhisper_space_station");
            known.add("lorewhisper_end_eyes");
            known.add("lorewhisper_hounds");
        }
        // The deep-down places, and the ice where the Deep is bound.
        boolean below = deep(p) || WispProgress.felled(p, "captain");
        if (below) {
            known.add("lorewhisper_deep");
            known.add("lorewhisper_underzealots");
            known.add("lorewhisper_subterranean");
            known.add("lorewhisper_shadows");
            known.add("lorewhisper_forbidden");
            known.add("lorewhisper_shadow_beasts");
            known.add("lorewhisper_deep_ones");
            known.add("lorewhisper_ice_maze");
        }
        // Azazel's threads: the road down, the pieces of him, and what he made.
        if (been(p, "nether") || deep(p) || WispProgress.felled(p, "azazel")) {
            known.add("lorewhisper_cult");
            known.add("lorewhisper_nether_mansion");
            known.add("lorewhisper_maze");
            known.add("lorewhisper_bell");
            known.add("lorewhisper_azazel_colossi");
            known.add("lorewhisper_gems");
        }
        // Undead: the oldest thing it knows about, and the one it minds most. They meet them anywhere.
        if (been(p, "nether") || deep(p) || WispProgress.felled(p, "maledictus") || WispProgress.felled(p, "helvar") || WispProgress.felledCount(p) >= 1) {
            known.add("lorewhisper_undead");
            known.add("lorewhisper_reanimation");
            // The kept and the kingdom they came from, the army, the ink.
            known.add("lorewhisper_beheaded");
            known.add("lorewhisper_resurrected");
            known.add("lorewhisper_soul_court");
            known.add("lorewhisper_collapsed");
            known.add("lorewhisper_ossuary");
            known.add("lorewhisper_lich_prison");
            known.add("lorewhisper_undead_army");
            known.add("lorewhisper_scrolls");
        }
        // The deeper tellings, once they have brought down a few.
        int down = WispProgress.felledCount(p);
        if (down >= 1) {
            known.add("lorewhisper_unbound");
            known.add("lorewhisper_predators");
            known.add("lorewhisper_small_hunters");
            known.add("lorewhisper_wilds");
        }
        if (down >= 2) {
            known.add("lorewhisper_raiders");
            known.add("lorewhisper_ordered_cruelty");
            known.add("lorewhisper_ordered_hostility");
            known.add("lorewhisper_constructs");
            known.add("lorewhisper_remnants");
            known.add("lorewhisper_oaths");
            known.add("lorewhisper_formless");
            // And the old places, deeds and banners that come with a journey that size.
            known.add("lorewhisper_sunken");
            known.add("lorewhisper_builder_cities");
            known.add("lorewhisper_runic");
            known.add("lorewhisper_deed_marks");
            known.add("lorewhisper_standard");
        }
        if (down >= 3) {
            known.add("lorewhisper_mutants");
            known.add("lorewhisper_twisted");
            known.add("lorewhisper_cataclysm");
            known.add("lorewhisper_constructed_horrors");
            known.add("lorewhisper_cycle_broken");
            // The experiments, and the places only a long road finds.
            known.add("lorewhisper_mutant_origin");
            known.add("lorewhisper_ancient_factory");
            known.add("lorewhisper_acropolis");
            known.add("lorewhisper_dark_world");
        }
        if (down >= 4) {
            known.add("lorewhisper_the_watch");
        }
        // The papons, and the feeling of somewhere looked after.
        if (been(p, "nether") || been(p, "end") || WispProgress.felled(p, "dragon") || WispProgress.felled(p, "ignis")) {
            known.add("lorewhisper_papons");
            known.add("lorewhisper_eclipse");
            known.add("lorewhisper_rich_soil");
        }
        if (been(p, "end") || WispProgress.felled(p, "dragon")) {
            known.add("lorewhisper_grown");
        }
        // The deepest tellings: only for one who has felled Helvar.
        if (WispProgress.felled(p, "helvar")) {
            known.add("lorewhisper_cycle");
            known.add("lorewhisper_azazel_strings");
            known.add("lorewhisper_chosen");
        }
        if (known.isEmpty()) return null;
        return WispLines.say(p, known.get(r.nextInt(known.size())));
    }
}
