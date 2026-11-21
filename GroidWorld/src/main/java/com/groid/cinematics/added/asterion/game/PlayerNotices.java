package com.groid.cinematics.added.asterion.game;

import java.util.function.Supplier;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public final class PlayerNotices {
    private PlayerNotices() {
    }

    public static void success(CommandSourceStack source, Supplier<Component> message, boolean broadcast) {
        Entity entity = source.getEntity();
        if (entity instanceof ServerPlayer) {
            ServerPlayer player = (ServerPlayer)entity;
            PlayerNotices.show((Player)player, message.get());
        } else {
            source.sendSuccess(message, false);
        }
    }

    public static void failure(CommandSourceStack source, Component message) {
        Entity entity = source.getEntity();
        if (entity instanceof ServerPlayer) {
            ServerPlayer player = (ServerPlayer)entity;
            PlayerNotices.show((Player)player, message);
        } else {
            source.sendFailure(message);
        }
    }

    public static void show(Player player, Component message) {
        if (player.level().dimension() == com.groid.cinematics.memory.MemoryRealm.DIM) return;   // GROID: no words on screen in a memory
        if (player instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer)player;
            serverPlayer.connection.send((Packet)new ClientboundSetActionBarTextPacket(message));
        }
    }
}

