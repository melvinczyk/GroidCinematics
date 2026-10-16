package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.server.level.ServerPlayer;

/** What other systems may ask of the Wisp's boss record: how many apex bosses a player still has to fell. */
public final class ApexGate {
    private ApexGate() {}

    public static int apexLeft(ServerPlayer p) {
        return WispProgress.apexLeft(p);
    }
}
