package com.groid.cinematics.added.asterion.port.legacy.network;

import java.util.function.BiConsumer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/** GROID: Asterion's networking is Fabric's. The port has no client-effect receivers yet, so nothing is ever sent (canSend is false). */
public final class ServerPlayNetworking {
    public static <T extends CustomPacketPayload> boolean registerGlobalReceiver(CustomPacketPayload.Type<T> type, BiConsumer<T, Context> receive) { return false; }
    public static boolean canSend(ServerPlayer player, CustomPacketPayload.Type<?> type) { return false; }
    public static void send(ServerPlayer player, CustomPacketPayload payload) {}
    public record Context(MinecraftServer server, ServerPlayer player) {}
}
