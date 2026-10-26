// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.network;

import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

public record PaimonFxS2C(ResourceLocation dimension, int bossId, UUID bossUuid, int effectId, int operation, int move, int cue, Vec3 from, Vec3 to, float radius, int age, int duration, int seed) {
   public static final int UPSERT = 0;
   public static final int REMOVE = 1;
   public static final int CLEAR = 2;

   public void encode(FriendlyByteBuf b) {
      b.writeResourceLocation(this.dimension);
      b.writeVarInt(this.bossId);
      b.writeUUID(this.bossUuid);
      b.writeVarInt(this.effectId);
      b.writeByte(this.operation);
      b.writeVarInt(this.move);
      b.writeVarInt(this.cue);
      vector(b, this.from);
      vector(b, this.to);
      b.writeFloat(this.radius);
      b.writeVarInt(this.age);
      b.writeVarInt(this.duration);
      b.writeInt(this.seed);
   }

   public static PaimonFxS2C decode(FriendlyByteBuf b) {
      return new PaimonFxS2C(b.readResourceLocation(), b.readVarInt(), b.readUUID(), b.readVarInt(), b.readUnsignedByte(), b.readVarInt(), b.readVarInt(), vector(b), vector(b), b.readFloat(), b.readVarInt(), b.readVarInt(), b.readInt());
   }

   private static void vector(FriendlyByteBuf b, Vec3 v) {
      b.writeDouble(v.x);
      b.writeDouble(v.y);
      b.writeDouble(v.z);
   }

   private static Vec3 vector(FriendlyByteBuf b) {
      return new Vec3(b.readDouble(), b.readDouble(), b.readDouble());
   }
}
