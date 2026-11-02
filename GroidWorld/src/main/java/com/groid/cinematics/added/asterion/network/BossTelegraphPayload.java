package com.groid.cinematics.added.asterion.network;

import com.groid.cinematics.added.asterion.Asterion;
import com.groid.cinematics.added.asterion.port.legacy.network.CustomPacketPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

/** GROID: Asterion's client effect packet; the port does not send it yet (see MazeShiftPayload). */
public record BossTelegraphPayload(Vec3 center, Vec3 direction, float radius, int durationTicks, int kind, int ownerId, float arcRadians, float halfWidth, float progress) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<BossTelegraphPayload> TYPE = new CustomPacketPayload.Type<>(Asterion.id("boss_telegraph"));

    @Override
    public CustomPacketPayload.Type<BossTelegraphPayload> type() { return TYPE; }
}
