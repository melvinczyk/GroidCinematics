package com.groid.cinematics.added.asterion.network.ragdoll;

import com.groid.cinematics.added.asterion.Asterion;
import com.groid.cinematics.added.asterion.port.legacy.network.CustomPacketPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

/** GROID: Asterion's client effect packet; the port does not send it yet (the client side of the effect is not ported), so this only keeps the server code compiling. */
public record RagdollImpulsePayload(Vec3 source, Vec3 impulse, float force) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<RagdollImpulsePayload> TYPE = new CustomPacketPayload.Type<>(Asterion.id("ragdoll_impulse"));

    @Override
    public CustomPacketPayload.Type<RagdollImpulsePayload> type() { return TYPE; }
}
