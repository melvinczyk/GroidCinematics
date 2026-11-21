package com.groid.cinematics.added.devourer.network;

import com.groid.cinematics.added.devourer.network.ClientboundBossQuotePacket;
import com.groid.cinematics.added.devourer.network.ClientboundPhase2Packet;
import com.groid.cinematics.added.devourer.network.ServerboundDogAttackPacket;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class DogNetwork {
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel((ResourceLocation)new ResourceLocation("groidcinematics", "devourer"), () -> "1", "1"::equals, "1"::equals);

    private DogNetwork() {
    }

    public static void register() {
        int id = 0;
        CHANNEL.registerMessage(id++, ClientboundBossQuotePacket.class, ClientboundBossQuotePacket::encode, ClientboundBossQuotePacket::decode, ClientboundBossQuotePacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, ClientboundPhase2Packet.class, ClientboundPhase2Packet::encode, ClientboundPhase2Packet::decode, ClientboundPhase2Packet::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, ServerboundDogAttackPacket.class, ServerboundDogAttackPacket::encode, ServerboundDogAttackPacket::decode, ServerboundDogAttackPacket::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }

    public static void sendToPlayer(ServerPlayer player, Object packet) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

    public static void sendToAll(MinecraftServer server, Object packet) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            DogNetwork.sendToPlayer(player, packet);
        }
    }

    public static void sendToServer(Object packet) {
        CHANNEL.sendToServer(packet);
    }
}

