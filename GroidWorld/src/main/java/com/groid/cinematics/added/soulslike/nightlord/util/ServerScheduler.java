package com.groid.cinematics.added.soulslike.nightlord.util;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerLevel;

public final class ServerScheduler {
    private static final List<Entry> PENDING = new ArrayList<Entry>();

    private ServerScheduler() {
    }

    public static void schedule(ServerLevel level, int delayTicks, Runnable action) {
        PENDING.add(new Entry(level, level.getGameTime() + (long)Math.max(0, delayTicks), action));
    }

    public static void tick() {
        if (PENDING.isEmpty()) {
            return;
        }
        for (int i = PENDING.size() - 1; i >= 0; --i) {
            Entry entry = PENDING.get(i);
            if (entry.level().getServer() == null) {
                PENDING.remove(i);
                continue;
            }
            if (entry.level().getGameTime() < entry.dueTick()) continue;
            PENDING.remove(i);
            entry.action().run();
        }
    }

    public static void clear() {
        PENDING.clear();
    }

    private record Entry(ServerLevel level, long dueTick, Runnable action) {
    }
}

