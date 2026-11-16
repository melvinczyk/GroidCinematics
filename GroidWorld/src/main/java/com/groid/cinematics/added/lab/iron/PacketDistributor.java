package com.groid.cinematics.added.lab.iron;
import com.groid.cinematics.added.lab.LabMessages;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/** GROID: Iron's packet sending through the lab's own channel (LabMessages). */
public final class PacketDistributor {
    private PacketDistributor() {}

    public static void sendToPlayersTrackingEntity(Entity entity, Object packet) { LabMessages.sendToPlayersTrackingEntity(packet, entity); }

    public static void sendToPlayersTrackingEntityAndSelf(Entity entity, Object packet) { LabMessages.sendToPlayersTrackingEntity(packet, entity); }

    public static void sendToPlayer(ServerPlayer player, Object packet) { LabMessages.sendToPlayer(packet, player); }
}
