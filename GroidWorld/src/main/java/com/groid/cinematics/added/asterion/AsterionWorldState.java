package com.groid.cinematics.added.asterion;

import net.minecraft.server.level.ServerLevel;

/** GROID: Asterion's saved world state (which bosses have fallen, the summoned portal) is not ported. */
public final class AsterionWorldState {
    private static final AsterionWorldState INSTANCE = new AsterionWorldState();
    private AsterionWorldState() {}
    public static AsterionWorldState get(ServerLevel level) { return INSTANCE; }
    public void markMinotaurDefeated() {}
    public void setSummonedPortal(net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> level, net.minecraft.core.BlockPos pos, int y, long seed) {}
}
