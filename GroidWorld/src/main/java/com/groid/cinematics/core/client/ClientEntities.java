package com.groid.cinematics.core.client;

import com.groid.cinematics.helvar.client.HelvarBannerRender;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * The client's entities of one class, or the team-marked Helvar mobs, found once per tick instead of once per frame.
 *
 * <p>About twenty render and tick handlers each walked every loaded entity, every frame, to find the one or two they
 * draw for (a Paimon, a Wisp, Helvar, a marked mob). With a few hundred mobs loaded that was 1-2% of the frame for
 * nothing. A list here is rebuilt when the level, its game tick or its entity count changes, which covers every spawn
 * and despawn the client sees. An entity removed in the same tick another one arrived can still be in a list for that
 * tick, so callers keep their own {@code isRemoved()/isAlive()} checks.
 */
public final class ClientEntities {
    private static final Map<Class<?>, List<? extends Entity>> BY_CLASS = new IdentityHashMap<>();
    private static List<LivingEntity> marked = List.of();
    private static int[] marks = new int[0];
    private static boolean markedValid;
    private static ClientLevel level;
    private static long tick = Long.MIN_VALUE;
    private static int count = -1;

    private ClientEntities() {
    }

    /** Loaded entities that are instances of {@code type}; empty with no level. */
    @SuppressWarnings("unchecked")
    public static <T extends Entity> List<T> of(Class<T> type) {
        ClientLevel lv = current();
        if (lv == null) return List.of();
        List<? extends Entity> list = BY_CLASS.get(type);
        if (list == null) {
            List<T> found = new ArrayList<>();
            for (Entity e : lv.entitiesForRendering()) if (type.isInstance(e)) found.add((T) e);
            list = found.isEmpty() ? List.of() : Collections.unmodifiableList(found);
            BY_CLASS.put(type, list);
        }
        return (List<T>) list;
    }

    /** Living entities with a Helvar team mark ({@link HelvarBannerRender#mark} != 0). */
    public static List<LivingEntity> marked() {
        if (current() == null) return List.of();
        if (!markedValid) scanMarks();
        return marked;
    }

    /** The mark of {@code marked().get(i)}, read in the same pass. */
    public static int mark(int i) {
        return marks[i];
    }

    private static void scanMarks() {
        List<LivingEntity> found = new ArrayList<>();
        int[] fx = new int[16];
        for (LivingEntity le : of(LivingEntity.class)) {
            int m = HelvarBannerRender.mark(le);
            if (m == 0) continue;
            if (found.size() == fx.length) fx = java.util.Arrays.copyOf(fx, fx.length * 2);
            fx[found.size()] = m;
            found.add(le);
        }
        marked = found.isEmpty() ? List.of() : found;
        marks = fx;
        markedValid = true;
    }

    private static ClientLevel current() {
        ClientLevel lv = Minecraft.getInstance().level;
        if (lv == null) {
            if (level != null) reset(null, Long.MIN_VALUE, -1);
            return null;
        }
        long t = lv.getGameTime();
        int c = lv.getEntityCount();
        if (lv != level || t != tick || c != count) reset(lv, t, c);
        return lv;
    }

    private static void reset(ClientLevel lv, long t, int c) {
        BY_CLASS.clear();
        marked = List.of();
        markedValid = false;
        level = lv;
        tick = t;
        count = c;
    }
}
