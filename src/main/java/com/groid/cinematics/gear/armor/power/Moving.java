package com.groid.cinematics.gear.armor.power;

import net.minecraft.world.entity.Entity;

import java.util.HashMap;
import java.util.Map;

/**
 * Client side: which power move each player is in the middle of (as {@link com.groid.cinematics.core.net.CineNetwork.PowerAnim} told it), so
 * the armor itself can join in: the Harbinger's launchers open and its jets flare, the Fairkeepers' and the Tremorzilla's jaws open, its tail whips, the Sandworm's mouth parts and the dragon's wings beat.
 */
public final class Moving {
    private record Move(String anim, long start, long until) {}

    private static final Map<Integer, Move> MOVES = new HashMap<>();
    /** How long the moves that end by themselves last (ticks); a looping one lasts until it is stopped. */
    private static final Map<String, Integer> LENGTH = Map.ofEntries(Map.entry("harbinger_barrage", 30), Map.entry("ouros_cast", 20),
            Map.entry("ouros_storm", 50), Map.entry("boros_volley", 16), Map.entry("helvar_nova", 40), Map.entry("realm_smash", 200), Map.entry("tremor_swipe", 20),
            Map.entry("tremor_charge", 24), Map.entry("tremor_stomp", 26), Map.entry("twisted_sonic", 26), Map.entry("twisted_roar", 48),
            Map.entry("sandworm_spit", 26), Map.entry("sandworm_bite", 16), Map.entry("sandworm_emerge", 26), Map.entry("dragon_volley", 30),
            Map.entry("dragon_swipe", 20));
    private static final java.util.Set<String> LOOPS = java.util.Set.of("harbinger_laser", "harbinger_hover", "boros_breath", "nameless_laser", "enforcer_spin",
            "tremor_beam", "twisted_vomit", "sandworm_dive", "dragon_breath", "dragon_fly");

    private Moving() {}

    public static void set(Entity e, String anim) {
        long now = e.level().getGameTime();
        if (anim.isEmpty()) MOVES.remove(e.getId());
        else MOVES.put(e.getId(), new Move(anim, now, LOOPS.contains(anim) ? Long.MAX_VALUE : now + LENGTH.getOrDefault(anim, 0)));
    }

    /** The move {@code e} is in, or "". */
    public static String of(Entity e) {
        Move m = MOVES.get(e.getId());
        if (m == null) return "";
        if (e.level().getGameTime() > m.until || !e.isAlive()) {
            MOVES.remove(e.getId());
            return "";
        }
        return m.anim;
    }

    /** How long (ticks) {@code e} has been in its move. */
    public static float ticks(Entity e, float partialTick) {
        Move m = MOVES.get(e.getId());
        return m == null ? 0 : e.level().getGameTime() - m.start + partialTick;
    }
}
