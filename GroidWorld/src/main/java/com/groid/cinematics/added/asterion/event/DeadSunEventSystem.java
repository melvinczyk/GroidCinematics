package com.groid.cinematics.added.asterion.event;

import net.minecraft.server.level.ServerLevel;

/** GROID: Asterion's Dead Sun eclipse event (the labyrinth's timed hunter) is not ported: it is never active. */
public final class DeadSunEventSystem {
    private DeadSunEventSystem() {}
    public static boolean isEclipseActive(ServerLevel level) { return false; }
    public static void finishEclipse(ServerLevel level) {}
}
