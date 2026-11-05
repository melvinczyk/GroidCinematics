package com.groid.cinematics.added.monsterexpansion.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import com.groid.cinematics.added.monsterexpansion.client.ClientFlashHandler;

public class FlashbangSequencePacket {
   public FlashbangSequencePacket() {
   }

   public static void encode(FlashbangSequencePacket message, FriendlyByteBuf buffer) {
   }

   public static FlashbangSequencePacket decode(FriendlyByteBuf buffer) {
      return new FlashbangSequencePacket();
   }

   public static void handle(FlashbangSequencePacket message, Supplier<NetworkEvent.Context> contextSupplier) {
      ((NetworkEvent.Context)contextSupplier.get()).enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> ClientFlashHandler::triggerFlashbangSequence));
      ((NetworkEvent.Context)contextSupplier.get()).setPacketHandled(true);
   }
}
