package com.groid.cinematics.core.caps;

import java.util.ArrayDeque;

/**
 * The arithmetic of the damage caps, with no Minecraft in it so it can be tested. A cap is the most health a boss may lose:
 * <ul>
 * <li><b>per hit</b>: one drop of health can be no larger than this;</li>
 * <li><b>per second</b>: in ANY 20 ticks (a true rolling second, not a clock that resets) the drops add up to no more than this.</li>
 * </ul>
 * A limit of 0 (or less) is off. Healing is never touched, and a drop of {@link #ADMIN_KILL} or more (/kill, the void's "kill", {@code Float.MAX_VALUE})
 * is never limited, so an operator can always remove a boss.
 */
public final class DamageCapMath {
    public static final int WINDOW_TICKS = 20;
    public static final float ADMIN_KILL = 1.0e9F;

    /** The recent drops of one boss: the tick each landed on and how much it took. */
    public static final class Window {
        private final ArrayDeque<float[]> drops = new ArrayDeque<>();
        private float sum;

        float dealt(long now) {
            while (!drops.isEmpty() && now - (long) drops.peekFirst()[0] >= WINDOW_TICKS) sum -= drops.pollFirst()[1];
            if (drops.isEmpty()) sum = 0;
            return sum;
        }

        void add(long now, float amount) {
            if (amount <= 0) return;
            drops.addLast(new float[] {now, amount});
            sum += amount;
        }
    }

    private DamageCapMath() {}

    /**
     * @param health   what the boss has now
     * @param asked    what the game is about to set it to (already after armor and every other reduction)
     * @return what to set it to instead
     */
    public static float apply(float health, float asked, double hitCap, double perSecondCap, Window window, long now) {
        float drop = health - asked;
        if (!(drop > 0) || drop >= ADMIN_KILL) return asked;
        float allowed = drop;
        if (hitCap > 0 && allowed > hitCap) allowed = (float) hitCap;
        if (perSecondCap > 0) {
            float room = (float) perSecondCap - window.dealt(now);
            if (room < 0) room = 0;
            if (allowed > room) allowed = room;
        }
        window.add(now, allowed);
        return health - allowed;
    }
}
