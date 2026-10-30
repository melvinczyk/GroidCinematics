package com.groid.cinematics.memory;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** The way into a memory. Not built yet: an orb is kept until a memory can start (docs/proposals/MEMORY_REALM.md). */
public final class MemoryRealm {
    private MemoryRealm() {}

    /** Starts a memory for {@code p}; true when it began (the orb is then spent). */
    public static boolean enter(ServerPlayer p, OrbTier tier, boolean unquiet) {
        p.displayClientMessage(Component.literal("The memory is still. Not yet."), true);
        return false;
    }
}
