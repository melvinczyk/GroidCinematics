package com.groid.cinematics.added.legend.network;

import com.groid.cinematics.added.legend.event.FlightLockHandler;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

public record FlightLockPacket(int ticks, boolean displaced) {
   public static void encode(FlightLockPacket packet, FriendlyByteBuf buf) {
      buf.writeVarInt(packet.ticks);
      buf.writeBoolean(packet.displaced);
   }

   public static FlightLockPacket decode(FriendlyByteBuf buf) {
      return new FlightLockPacket(buf.readVarInt(), buf.readBoolean());
   }

   public static void handle(FlightLockPacket packet, Supplier<NetworkEvent.Context> context) {
      FlightLockHandler.applyClientLock(packet.ticks, packet.displaced);
   }
}
