package com.groid.cinematics.added.asterion.network;

import com.groid.cinematics.added.asterion.Asterion;
import com.groid.cinematics.added.asterion.port.legacy.network.CustomPacketPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

/** GROID: Asterion's client effect packet; the port does not send it yet (the client side of the effect is not ported), so this only keeps the server code compiling. */
public record MinotaurGlobalSoundPayload(int sound, float volume, float pitch, long seed) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<MinotaurGlobalSoundPayload> TYPE = new CustomPacketPayload.Type<>(Asterion.id("minotaur_global_sound"));

    @Override
    public CustomPacketPayload.Type<MinotaurGlobalSoundPayload> type() { return TYPE; }
}
