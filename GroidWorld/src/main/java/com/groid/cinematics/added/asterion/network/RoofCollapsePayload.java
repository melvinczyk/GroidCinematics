package com.groid.cinematics.added.asterion.network;

import com.groid.cinematics.added.asterion.Asterion;
import com.groid.cinematics.added.asterion.port.legacy.network.CustomPacketPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

/** GROID: Asterion's client effect packet; the port does not send it yet (see MazeShiftPayload). */
public record RoofCollapsePayload(Vec3 center, int duration) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<RoofCollapsePayload> TYPE = new CustomPacketPayload.Type<>(Asterion.id("roof_collapse"));

    @Override
    public CustomPacketPayload.Type<RoofCollapsePayload> type() { return TYPE; }
}
