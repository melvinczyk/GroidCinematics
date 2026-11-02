package com.groid.cinematics.added.asterion.game;

import net.minecraft.world.entity.player.Player;

/** GROID: Asterion let a player who died in the arena recover their things later; the port has no such state. */
public final class ArenaDeathRecovery {
    private ArenaDeathRecovery() {}
    public static boolean isRecovering(Player player) { return false; }
}
