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
        // Places, and the things that live in them.
        if (been(p, "nether")) {
            known.add("lorewhisper_nether");
            known.add("lorewhisper_sanctum");
            known.add("lorewhisper_candles");
            known.add("lorewhisper_netherborn");
            known.add("lorewhisper_forged_in_flame");
        }
        if (been(p, "end")) {
            known.add("lorewhisper_end");
            known.add("lorewhisper_wardens");
            known.add("lorewhisper_endborn");
        }
        if (deep(p)) {
            known.add("lorewhisper_deep");
            known.add("lorewhisper_underzealots");
            known.add("lorewhisper_subterranean");
            known.add("lorewhisper_shadows");
            known.add("lorewhisper_forbidden");
        }
        // Undead: the oldest thing it knows about, and the one it minds most. They meet them anywhere.
        if (been(p, "nether") || deep(p) || WispProgress.felled(p, "maledictus") || WispProgress.felled(p, "helvar") || WispProgress.felledCount(p) >= 1) {
            known.add("lorewhisper_undead");
            known.add("lorewhisper_reanimation");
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
        }
        if (down >= 3) {
            known.add("lorewhisper_mutants");
            known.add("lorewhisper_twisted");
            known.add("lorewhisper_cataclysm");
            known.add("lorewhisper_constructed_horrors");
            known.add("lorewhisper_cycle_broken");
        }
        // The papons, and the feeling of somewhere looked after.
        if (been(p, "nether") || been(p, "end") || WispProgress.felled(p, "dragon") || WispProgress.felled(p, "ignis")) {
            known.add("lorewhisper_papons");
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
