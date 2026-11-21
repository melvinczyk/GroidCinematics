package com.groid.cinematics.added.antarchy.network;

import com.groid.cinematics.added.antarchy.client.AntarchyClientState;
import com.groid.cinematics.added.antarchy.lib.multipart.MultipartFramework;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/**
 * GROID: the packets the ported mobs send, on a channel of their own: the King's judgment flash, the Hercules Beetle's impact shake (to the client), and a hit
 * or use on a multipart hitbox (to the server; Anthology's multipart payloads). The original's AntarchyNetwork / AnthologyNetwork.
 */
public final class AntarchyNetwork {
   private static final String VERSION = "1";
   public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(new ResourceLocation("groidcinematics", "antarchy"), () -> VERSION, VERSION::equals, VERSION::equals);

   private AntarchyNetwork() {
   }

   public static void register() {
      CHANNEL.registerMessage(0, KingJudgmentFlashPayload.class, (m, b) -> b.writeVarInt(m.durationTicks()), b -> new KingJudgmentFlashPayload(b.readVarInt()),
         (m, ctx) -> {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> AntarchyClientState.flash(m.durationTicks())));
            ctx.get().setPacketHandled(true);
         }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
      CHANNEL.registerMessage(1, HerculesBeetleImpactShakePayload.class, (m, b) -> b.writeVarInt(m.durationTicks()), b -> new HerculesBeetleImpactShakePayload(b.readVarInt()),
         (m, ctx) -> {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> AntarchyClientState.impactShake(m.durationTicks())));
            ctx.get().setPacketHandled(true);
         }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
      CHANNEL.registerMessage(2, MultipartAttack.class, (m, b) -> {
         b.writeUUID(m.parentId());
         b.writeVarInt(m.partIndex());
         b.writeFloat(m.damage());
      }, b -> new MultipartAttack(b.readUUID(), b.readVarInt(), b.readFloat()), (m, ctx) -> {
         ServerPlayer player = ctx.get().getSender();
         ctx.get().enqueueWork(() -> {
            if (player != null) MultipartFramework.handleAttack(m.parentId(), m.partIndex(), m.damage(), player);
         });
         ctx.get().setPacketHandled(true);
      }, Optional.of(NetworkDirection.PLAY_TO_SERVER));
      CHANNEL.registerMessage(3, MultipartInteract.class, (m, b) -> {
         b.writeUUID(m.parentId());
         b.writeVarInt(m.partIndex());
         b.writeVarInt(m.handId());
      }, b -> new MultipartInteract(b.readUUID(), b.readVarInt(), b.readVarInt()), (m, ctx) -> {
         ServerPlayer player = ctx.get().getSender();
         ctx.get().enqueueWork(() -> {
            if (player != null) MultipartFramework.handleInteract(m.parentId(), m.partIndex(), m.handId(), player);
         });
         ctx.get().setPacketHandled(true);
      }, Optional.of(NetworkDirection.PLAY_TO_SERVER));
   }

   public static void sendToPlayer(ServerPlayer player, Object payload) {
      CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), payload);
   }

   public static void sendToServer(Object payload) {
      CHANNEL.sendToServer(payload);
   }

   public record MultipartAttack(UUID parentId, int partIndex, float damage) {
   }

   public record MultipartInteract(UUID parentId, int partIndex, int handId) {
   }

}
