package com.groid.cinematics.added.asterion.physics;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/** GROID: players grabbing hanging chains (Asterion's physics chains) is not ported. */
public final class ChainGrip {
    private ChainGrip() {}
    public static boolean grab(Player player, Entity chain) { return false; }
    public static boolean holds(Player player, Entity chain) { return false; }
}
