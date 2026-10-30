package com.groid.cinematics.memory;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.openhand.OpenHand;
import net.minecraft.server.MinecraftServer;

/** The memory realm is locked until the True Azazel has fallen ({@link OpenHand#azazelDead}), unless {@code memory.requireAzazelDead} is off. */
public final class Unlock {
    private Unlock() {}

    public static boolean open(MinecraftServer server) {
        return server != null && (!CineConfig.MEMORY_REQUIRE_AZAZEL.get() || OpenHand.azazelDead(server));
    }
}
