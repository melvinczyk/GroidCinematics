package com.groid.cinematics.added.beast;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.world.entity.Entity;

/**
 * GROID: hands a ported beast's requested clip (its synced ANIMATION value) to its {@code animationprocedure} on each side, for the M3H and Unnamed
 * animation syncs. The originals cleared the synced value back to "undefined" on the server the tick after it was set: when both changes reached a client
 * in one of its ticks (any network jitter), it only ever saw "undefined" and the move played with no animation, the beast standing in its idle while the
 * hit landed. The server now holds the request {@link #HOLD} ticks before clearing it; the client clears its own copy at once, as before.
 */
public final class BeastAnimSync {
    private BeastAnimSync() {}

    static final int HOLD = 3;

    /** Server only: the clip being held and the tick it is cleared at. */
    private static final Map<Entity, Object[]> HELD = new WeakHashMap<>();

    public static void sync(Entity e, Supplier<String> synced, Consumer<String> set, Consumer<String> play) {
        String a = synced.get();
        if (a.equals("undefined")) {
            if (!e.level().isClientSide()) HELD.remove(e);
            return;
        }
        if (e.level().isClientSide()) {
            set.accept("undefined");
            play.accept(a);
            return;
        }
        Object[] h = HELD.get(e);
        if (h == null || !a.equals(h[0])) {   // a new request: play it now, clear it later
            play.accept(a);
            HELD.put(e, new Object[] {a, e.tickCount + HOLD});
        } else if (e.tickCount >= (Integer) h[1]) {
            set.accept("undefined");
            HELD.remove(e);
        }
    }
}
