package com.groid.cinematics.wisp;

import net.minecraft.server.level.ServerPlayer;

/** What other systems may ask of the Wisp's boss record: how many apex bosses a player still has to fell. */
public final class ApexGate {
    private ApexGate() {}

    public static int apexLeft(ServerPlayer p) {
        return WispProgress.apexLeft(p);
    }

    /** Apex bosses nobody on the world has felled yet (anyone's kills count): the lock every Mythic waits on. */
    public static int worldApexLeft(net.minecraft.server.MinecraftServer server) {
        return WorldApex.left(server);
    }
}
