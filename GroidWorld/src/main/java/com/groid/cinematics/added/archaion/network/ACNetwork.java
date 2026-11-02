package com.groid.cinematics.added.archaion.network;

import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import com.groid.cinematics.added.archaion.Archaion;
import com.groid.cinematics.added.archaion.network.s2c.*;

/** GROID: Archaion's six NeoForge payloads as Forge {@link SimpleChannel} messages (registered from {@code ArchaionBoot}). */
public class ACNetwork {
    private static final String V = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(new ResourceLocation(Archaion.MODID, "archaion"), () -> V, V::equals, V::equals);

    public static void register() {
        int id = 0;
        CHANNEL.registerMessage(id++, AncientKeepAmbientPacket.class, AncientKeepAmbientPacket::encode, AncientKeepAmbientPacket::decode, AncientKeepAmbientPacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, CameraShakePacket.class, CameraShakePacket::encode, CameraShakePacket::decode, CameraShakePacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, ManageAnimationStatePacket.class, ManageAnimationStatePacket::encode, ManageAnimationStatePacket::decode, ManageAnimationStatePacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, SyncBossBarDataPacket.class, SyncBossBarDataPacket::encode, SyncBossBarDataPacket::decode, SyncBossBarDataPacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, RemoveBossBarDataPacket.class, RemoveBossBarDataPacket::encode, RemoveBossBarDataPacket::decode, RemoveBossBarDataPacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, BossMusicPacket.class, BossMusicPacket::encode, BossMusicPacket::decode, BossMusicPacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    public static void sendToAll(Object packet) { CHANNEL.send(PacketDistributor.ALL.noArg(), packet); }

    public static void sendToTrackingPlayers(Entity entity, Object packet) { CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> entity), packet); }

    public static void sendToPlayer(ServerPlayer player, Object packet) { CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet); }
}
