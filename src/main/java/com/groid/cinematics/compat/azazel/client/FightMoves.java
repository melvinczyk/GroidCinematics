package com.groid.cinematics.compat.azazel.client;

import com.benji.netherman.entity.AzazelEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

import java.util.HashMap;
import java.util.Map;

/**
 * The moves the Chariot makes in his fight, acted: the server says which of our clips ({@code f_*} in azazel_cine.json) and how many
 * ticks it should take, and {@link AzazelCineModel} lays it over the real entity's bones (as a scene does for its actor), faded in and out.
 */
public final class FightMoves {
    private record Move(String clip, long start, int ticks) {}

    private static final Map<Integer, Move> MOVES = new HashMap<>();

    private FightMoves() {}

    public static void start(int entity, String clip, int ticks) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        if (MOVES.size() > 32) MOVES.clear();
        MOVES.put(entity, new Move(clip, level.getGameTime(), Math.max(10, ticks)));
    }

    /** This frame's pose for {@code e}, or null if it is making no move. */
    static AzazelAnims.Frame frame(AzazelEntity e, float partial) {
        Move m = MOVES.get(e.getId());
        var level = Minecraft.getInstance().level;
        if (m == null || level == null) return null;
        float t = level.getGameTime() + partial - m.start;
        if (t > m.ticks + 8) {
            MOVES.remove(e.getId());
            return null;
        }
        AzazelAnims.Clip c = AzazelAnims.clip(m.clip);
        if (c == null) return null;
        AzazelAnims.Frame f = AzazelAnims.Frame.of(m.clip, Math.min(t, m.ticks) / m.ticks * c.length());
        f.weight = Math.min(Mth.clamp(t / 6F, 0, 1), Mth.clamp((m.ticks + 8 - t) / 8F, 0, 1));
        return f;
    }
}
