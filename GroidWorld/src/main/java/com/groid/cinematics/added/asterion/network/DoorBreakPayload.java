package com.groid.cinematics.added.asterion.network;

import com.groid.cinematics.added.asterion.Asterion;
import com.groid.cinematics.added.asterion.port.legacy.network.CustomPacketPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

/** GROID: Asterion's client effect packet; the port does not send it yet (see MazeShiftPayload). */
public record DoorBreakPayload(BlockPos pos, net.minecraft.core.Direction facing, float angle, long time) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<DoorBreakPayload> TYPE = new CustomPacketPayload.Type<>(Asterion.id("door_break"));

    @Override
    public CustomPacketPayload.Type<DoorBreakPayload> type() { return TYPE; }
}
