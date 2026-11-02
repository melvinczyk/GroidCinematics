package com.groid.cinematics.added.asterion.network;

import com.groid.cinematics.added.asterion.Asterion;
import com.groid.cinematics.added.asterion.port.legacy.network.CustomPacketPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

/** GROID: Asterion's client effect packet; the port does not send it yet (the client side of the effect is not ported), so this only keeps the server code compiling. */
public record DeadSunStrikePayload(BlockPos target, int warningTicks, float radius, long seed) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<DeadSunStrikePayload> TYPE = new CustomPacketPayload.Type<>(Asterion.id("dead_sun_strike"));

    @Override
    public CustomPacketPayload.Type<DeadSunStrikePayload> type() { return TYPE; }
}
