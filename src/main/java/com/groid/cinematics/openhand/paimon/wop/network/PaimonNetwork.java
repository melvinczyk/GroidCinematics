// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.network;

import com.groid.cinematics.openhand.paimon.wop.client.PaimonClientPackets;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class PaimonNetwork {
   private static final String PROTOCOL = "4";
   private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(ResourceLocation.fromNamespaceAndPath("groidcinematics", "paimon"), () -> "4", "4"::equals, "4"::equals);
   private static boolean registered;

   private PaimonNetwork() {
   }

   public static void register() {
      if (!registered) {
         registered = true;
         CHANNEL.registerMessage(0, PaimonFxS2C.class, PaimonFxS2C::encode, PaimonFxS2C::decode, (msg, ctx) -> {
            ((NetworkEvent.Context)ctx.get()).enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> PaimonClientPackets.fx(msg)));
            ((NetworkEvent.Context)ctx.get()).setPacketHandled(true);
         }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
         CHANNEL.registerMessage(1, PaimonDialogueS2C.class, PaimonDialogueS2C::encode, PaimonDialogueS2C::decode, (msg, ctx) -> {
            ((NetworkEvent.Context)ctx.get()).enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> PaimonClientPackets.dialogue(msg)));
            ((NetworkEvent.Context)ctx.get()).setPacketHandled(true);
         }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
         CHANNEL.registerMessage(2, PaimonMercyC2S.class, PaimonMercyC2S::encode, PaimonMercyC2S::decode, PaimonMercyC2S::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(3, PaimonArenaS2C.class, PaimonArenaS2C::encode, PaimonArenaS2C::decode, (msg, ctx) -> {
            ((NetworkEvent.Context)ctx.get()).enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> PaimonClientPackets.arena(msg)));
            ((NetworkEvent.Context)ctx.get()).setPacketHandled(true);
         }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
      }
   }

   public static void tracking(Entity boss, Object packet) {
      CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> boss), packet);
   }

   public static void send(ServerPlayer player, Object packet) {
      CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
   }

   public static void choice(int bossId, UUID uuid, boolean spare) {
      CHANNEL.sendToServer(new PaimonMercyC2S(bossId, uuid, spare));
   }
}
