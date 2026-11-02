package com.groid.cinematics.added.asterion.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** GROID: Asterion's sealed-arena encounter (the doors lock behind the fighters, a death resets the arena) is not ported: the arena is never sealed. */
public final class BossArenaEncounter {
    private BossArenaEncounter() {}
    public static void finishDefeated(ServerLevel level) {}
    public static boolean isParticipant(Player player) { return true; }
    public static boolean isSealed(ServerLevel level) { return false; }
    public static boolean isActiveFighter(Player player) { return true; }
    public static boolean sealsDoor(Level level, BlockPos pos, Direction facing) { return false; }
}
