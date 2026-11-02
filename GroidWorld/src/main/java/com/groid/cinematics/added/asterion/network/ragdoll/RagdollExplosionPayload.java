package com.groid.cinematics.added.asterion.network.ragdoll;

import com.groid.cinematics.added.asterion.Asterion;
import com.groid.cinematics.added.asterion.port.legacy.network.CustomPacketPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

/** GROID: Asterion's client effect packet; the port does not send it yet (the client side of the effect is not ported), so this only keeps the server code compiling. */
public record RagdollExplosionPayload(Vec3 center, float radius) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<RagdollExplosionPayload> TYPE = new CustomPacketPayload.Type<>(Asterion.id("ragdoll_explosion"));

    @Override
    public CustomPacketPayload.Type<RagdollExplosionPayload> type() { return TYPE; }
}
