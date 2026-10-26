// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.network;

import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

public record PaimonArenaS2C(ResourceLocation dimension, int bossId, UUID bossUuid, Vec3 center, float radius, int stage, boolean active) {
   public void encode(FriendlyByteBuf b) {
      b.writeResourceLocation(this.dimension);
      b.writeVarInt(this.bossId);
      b.writeUUID(this.bossUuid);
      b.writeDouble(this.center.x);
      b.writeDouble(this.center.y);
      b.writeDouble(this.center.z);
      b.writeFloat(this.radius);
      b.writeByte(this.stage);
      b.writeBoolean(this.active);
   }

   public static PaimonArenaS2C decode(FriendlyByteBuf b) {
      return new PaimonArenaS2C(b.readResourceLocation(), b.readVarInt(), b.readUUID(), new Vec3(b.readDouble(), b.readDouble(), b.readDouble()), b.readFloat(), b.readUnsignedByte(), b.readBoolean());
   }
}
