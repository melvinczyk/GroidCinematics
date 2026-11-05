package com.groid.cinematics.added.monsterexpansion.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import com.groid.cinematics.added.monsterexpansion.sounds.ClientSoundManager;

public class SoundPacket {
   public final ResourceLocation soundLocation;
   public final boolean playSound;
   public final SoundPacket.SoundType soundType;

   public SoundPacket(ResourceLocation soundLocation, boolean playSound, SoundPacket.SoundType soundType) {
      this.soundLocation = soundLocation;
      this.playSound = playSound;
      this.soundType = soundType;
   }

   public SoundPacket(ResourceLocation soundLocation, boolean playSound) {
      this(soundLocation, playSound, SoundPacket.SoundType.DEFAULT_UI);
   }

   public static void encode(SoundPacket pkt, FriendlyByteBuf buf) {
      buf.writeResourceLocation(pkt.soundLocation);
      buf.writeBoolean(pkt.playSound);
      buf.writeEnum(pkt.soundType);
   }

   public static SoundPacket decode(FriendlyByteBuf buf) {
      ResourceLocation soundLocation = buf.readResourceLocation();
      boolean playSound = buf.readBoolean();
      SoundPacket.SoundType soundType = (SoundPacket.SoundType)buf.readEnum(SoundPacket.SoundType.class);
      return new SoundPacket(soundLocation, playSound, soundType);
   }

   public static void handle(SoundPacket pkt, Supplier<NetworkEvent.Context> ctx) {
      ((NetworkEvent.Context)ctx.get()).enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> SoundPacket.ClientPacketHandler.handle(pkt)));
      ((NetworkEvent.Context)ctx.get()).setPacketHandled(true);
   }

   public static class ClientPacketHandler {
      public ClientPacketHandler() {
      }

      public static void handle(SoundPacket pkt) {
         if (pkt.playSound) {
            ClientSoundManager.playPacketSound(pkt.soundLocation, pkt.soundType);
         } else {
            ClientSoundManager.stopPacketSound(pkt.soundLocation);
         }

      }
   }

   public static enum SoundType {
      DEFAULT_UI,
      LOOPING_MUSIC;

      private SoundType() {
      }
   }
}
