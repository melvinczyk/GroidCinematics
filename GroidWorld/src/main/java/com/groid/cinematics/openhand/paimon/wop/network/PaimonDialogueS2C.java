// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.network;

import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public record PaimonDialogueS2C(ResourceLocation dimension, int bossId, UUID bossUuid, String key, int ticks, int elapsed, boolean choice) {
   public void encode(FriendlyByteBuf b) {
      b.writeResourceLocation(this.dimension);
      b.writeVarInt(this.bossId);
      b.writeUUID(this.bossUuid);
      b.writeUtf(this.key, 128);
      b.writeVarInt(this.ticks);
      b.writeVarInt(this.elapsed);
      b.writeBoolean(this.choice);
   }

   public static PaimonDialogueS2C decode(FriendlyByteBuf b) {
      return new PaimonDialogueS2C(b.readResourceLocation(), b.readVarInt(), b.readUUID(), b.readUtf(128), b.readVarInt(), b.readVarInt(), b.readBoolean());
   }
}
