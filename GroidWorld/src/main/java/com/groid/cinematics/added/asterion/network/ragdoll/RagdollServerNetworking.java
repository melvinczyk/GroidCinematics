package com.groid.cinematics.added.asterion.network.ragdoll;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** GROID: Asterion's ragdoll physics (a hit player goes limp and tumbles) is client-heavy and not ported: a hit player is just knocked about. */
public final class RagdollServerNetworking {
    private RagdollServerNetworking() {}
    public static void finishRagdoll(ServerPlayer player) {}
    public static void forceAuthority(ServerPlayer player, Vec3 velocity) {}
    public static boolean isRagdolled(Player player) { return false; }
    public static void markRagdolled(ServerPlayer player, int ticks) {}
    public static void suppressThrowFallDamage(Player player, int ticks) {}
}
