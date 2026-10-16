// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.network;

import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent;

public record PaimonMercyC2S(int bossId, UUID bossUuid, boolean spare) {
   public void encode(FriendlyByteBuf b) {
      b.writeVarInt(this.bossId);
      b.writeUUID(this.bossUuid);
      b.writeBoolean(this.spare);
   }

   public static PaimonMercyC2S decode(FriendlyByteBuf b) {
      return new PaimonMercyC2S(b.readVarInt(), b.readUUID(), b.readBoolean());
   }

   public static void handle(PaimonMercyC2S message, Supplier<NetworkEvent.Context> supplier) {
      NetworkEvent.Context context = (NetworkEvent.Context)supplier.get();
      context.enqueueWork(() -> {
         ServerPlayer player = context.getSender();
         if (player != null) {
            Entity patt975$temp = player.serverLevel().getEntity(message.bossId);
            if (patt975$temp instanceof PaimonEntity) {
               PaimonEntity boss = (PaimonEntity)patt975$temp;
               if (boss.getUUID().equals(message.bossUuid)) {
                  boss.chooseMercy(player, message.spare);
               }
            }
         }

      });
      context.setPacketHandled(true);
   }
}
