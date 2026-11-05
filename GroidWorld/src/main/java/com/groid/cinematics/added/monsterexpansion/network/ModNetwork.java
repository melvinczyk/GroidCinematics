package com.groid.cinematics.added.monsterexpansion.network;

import com.groid.cinematics.added.monsterexpansion.MonsterExpansion;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModNetwork {
   private static final String PROTOCOL_VERSION = "1.0";
   public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(MonsterExpansion.id("monsterexpansion_main"), () -> "1.0", "1.0"::equals, "1.0"::equals);
   private static int id = 0;

   public ModNetwork() {
   }

   public static <MSG> void sendToClientsTracking(MSG message, Entity entity) {
      CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> entity), message);
   }

   public static <MSG> void sendToPlayer(MSG message, ServerPlayer player) {
      CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), message);
   }

   public static <MSG> void sendToServer(MSG message) {
      CHANNEL.sendToServer(message);
   }

   public static void register() {
      CHANNEL.registerMessage(id++, ScreenShakePacket.class, ScreenShakePacket::encode, ScreenShakePacket::decode, ScreenShakePacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
      CHANNEL.registerMessage(id++, ShockwaveEffectPacket.class, ShockwaveEffectPacket::encode, ShockwaveEffectPacket::decode, ShockwaveEffectPacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
      CHANNEL.registerMessage(id++, GenericParticlePacket.class, GenericParticlePacket::encode, GenericParticlePacket::decode, GenericParticlePacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
      CHANNEL.registerMessage(id++, AttackPartPacket.class, AttackPartPacket::encode, AttackPartPacket::decode, AttackPartPacket::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
      CHANNEL.registerMessage(id++, SoundPacket.class, SoundPacket::encode, SoundPacket::decode, SoundPacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
      CHANNEL.registerMessage(id++, FlashbangSequencePacket.class, FlashbangSequencePacket::encode, FlashbangSequencePacket::decode, FlashbangSequencePacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
      CHANNEL.registerMessage(id++, ParticleImpactPacket.class, ParticleImpactPacket::toBytes, ParticleImpactPacket::new, (m, ctx) -> { m.handle(ctx); ctx.get().setPacketHandled(true); }, Optional.of(NetworkDirection.PLAY_TO_SERVER));
      CHANNEL.registerMessage(id++, StunFlagPacket.class, StunFlagPacket::toBytes, StunFlagPacket::new, (m, ctx) -> { m.handle(ctx); ctx.get().setPacketHandled(true); }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
      CHANNEL.registerMessage(id++, ClientboundPlayAnimationPacket.class, ClientboundPlayAnimationPacket::toBytes, ClientboundPlayAnimationPacket::new, (m, ctx) -> { m.handle(ctx); ctx.get().setPacketHandled(true); }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
      CHANNEL.registerMessage(id++, ClientboundAnimationSpeedPacket.class, ClientboundAnimationSpeedPacket::toBytes, ClientboundAnimationSpeedPacket::new, (m, ctx) -> { m.handle(ctx); ctx.get().setPacketHandled(true); }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
      CHANNEL.registerMessage(id++, DamageIndicatorPacket.class, DamageIndicatorPacket::encode, DamageIndicatorPacket::decode, DamageIndicatorPacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
      CHANNEL.registerMessage(id++, KillSyncPacket.class, KillSyncPacket::encode, KillSyncPacket::decode, KillSyncPacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
   }
}
