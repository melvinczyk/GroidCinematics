package com.groid.cinematics.added.legend;

import com.groid.cinematics.added.legend.network.FlightLockPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/** GROID: the legends' one message to clients (the original's ModNetwork, cut): the flight lock, so a client stops flying in a legend's fight. */
public final class LbNet {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(new ResourceLocation("groidcinematics", "legend"), () -> VERSION, VERSION::equals, VERSION::equals);

    private LbNet() {}

    static void register() {
        CHANNEL.messageBuilder(FlightLockPacket.class, 0, NetworkDirection.PLAY_TO_CLIENT).encoder(FlightLockPacket::encode).decoder(FlightLockPacket::decode).consumerMainThread(FlightLockPacket::handle).add();
    }

    public static void sendTo(ServerPlayer player, Object message) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), message);
    }
}
