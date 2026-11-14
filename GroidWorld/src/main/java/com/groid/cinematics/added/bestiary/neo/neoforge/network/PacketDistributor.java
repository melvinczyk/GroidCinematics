/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.Entity
 *  net.minecraftforge.network.PacketDistributor
 *  net.minecraftforge.network.PacketDistributor$PacketTarget
 *  net.minecraftforge.network.PacketDistributor$TargetPoint
 */
package com.groid.cinematics.added.bestiary.neo.neoforge.network;

import com.groid.cinematics.added.bestiary.neo.Server;
import com.groid.cinematics.added.bestiary.neo.neoforge.network.registration.PayloadRegistrar;
import com.groid.cinematics.added.bestiary.v21.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public final class PacketDistributor {
    private PacketDistributor() {
    }

    public static void sendToServer(CustomPacketPayload payload, CustomPacketPayload ... more) {
        PayloadRegistrar.CHANNEL.sendToServer(new PayloadRegistrar.Envelope(payload));
        for (CustomPacketPayload p : more) {
            PayloadRegistrar.CHANNEL.sendToServer(new PayloadRegistrar.Envelope(p));
        }
    }

    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload, CustomPacketPayload ... more) {
        PacketDistributor.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> player), payload, more);
    }

    public static void sendToAllPlayers(CustomPacketPayload payload, CustomPacketPayload ... more) {
        if (Server.get() == null) {
            return;
        }
        PacketDistributor.send(net.minecraftforge.network.PacketDistributor.ALL.noArg(), payload, more);
    }

    public static void sendToPlayersInDimension(ServerLevel level, CustomPacketPayload payload, CustomPacketPayload ... more) {
        PacketDistributor.send(net.minecraftforge.network.PacketDistributor.DIMENSION.with(() -> ((ServerLevel)level).dimension()), payload, more);
    }

    public static void sendToPlayersNear(ServerLevel level, ServerPlayer except, double x, double y, double z, double radius, CustomPacketPayload payload, CustomPacketPayload ... more) {
        PacketDistributor.send(net.minecraftforge.network.PacketDistributor.NEAR.with(() -> new net.minecraftforge.network.PacketDistributor.TargetPoint(except, x, y, z, radius, level.dimension())), payload, more);
    }

    public static void sendToPlayersTrackingEntity(Entity entity, CustomPacketPayload payload, CustomPacketPayload ... more) {
        PacketDistributor.send(net.minecraftforge.network.PacketDistributor.TRACKING_ENTITY.with(() -> entity), payload, more);
    }

    public static void sendToPlayersTrackingEntityAndSelf(Entity entity, CustomPacketPayload payload, CustomPacketPayload ... more) {
        PacketDistributor.send(net.minecraftforge.network.PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> entity), payload, more);
    }

    private static void send(net.minecraftforge.network.PacketDistributor.PacketTarget to, CustomPacketPayload payload, CustomPacketPayload ... more) {
        PayloadRegistrar.CHANNEL.send(to, new PayloadRegistrar.Envelope(payload));
        for (CustomPacketPayload p : more) {
            PayloadRegistrar.CHANNEL.send(to, new PayloadRegistrar.Envelope(p));
        }
    }
}

