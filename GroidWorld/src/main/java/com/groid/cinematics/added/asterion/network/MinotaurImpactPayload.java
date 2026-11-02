package com.groid.cinematics.added.asterion.network;

import com.groid.cinematics.added.asterion.Asterion;
import com.groid.cinematics.added.asterion.port.legacy.network.CustomPacketPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

/** GROID: Asterion's client effect packet; the port does not send it yet (see MazeShiftPayload). */
public record MinotaurImpactPayload(Vec3 position, float radius, float strength, int duration) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<MinotaurImpactPayload> TYPE = new CustomPacketPayload.Type<>(Asterion.id("minotaur_impact"));

    @Override
    public CustomPacketPayload.Type<MinotaurImpactPayload> type() { return TYPE; }
}
