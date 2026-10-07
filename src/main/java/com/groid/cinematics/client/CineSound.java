package com.groid.cinematics.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.scene.VoiceBank;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/**
 * A scene's sounds, played on this client from its clock (heard from the camera, which is where the listener is). Any
 * sound event by name: vanilla's, Cataclysm's, our own voice lines.
 */
public final class CineSound {
    private static final RandomSource RANDOM = RandomSource.create();

    private CineSound() {}

    /** A sound at a point; {@code volume} above 1 carries further (16 blocks per unit). */
    public static void at(String id, Vec3 p, float volume, float pitch) {
        SoundEvent ev = SoundEvent.createVariableRangeEvent(new ResourceLocation(id));
        Minecraft.getInstance().getSoundManager().play(new SimpleSoundInstance(ev, SoundSource.HOSTILE, volume, pitch, RANDOM, p.x, p.y, p.z));
    }

    /** A sound everywhere at once, in your head (stings, heartbeats). */
    public static void flat(String id, float volume, float pitch) {
        Minecraft.getInstance().getSoundManager().play(new SimpleSoundInstance(new ResourceLocation(id), SoundSource.HOSTILE, volume, pitch,
                RANDOM, false, 0, SoundInstance.Attenuation.NONE, 0, 0, 0, true));
    }

    /**
     * A boss's line: {@code voice.<boss>.<line>}, spoken from {@code p} (heard well across an arena), subtitled in the
     * letterbox under {@code who} for the line's length.
     */
    public static void line(String boss, String line, Vec3 p, Component who, int color) {
        SoundEvent ev = SoundEvent.createVariableRangeEvent(GroidCinematics.id("voice." + boss + "." + line));
        Minecraft.getInstance().getSoundManager().play(new SimpleSoundInstance(ev.getLocation(), SoundSource.VOICE, 4.0F, 1.0F, RANDOM,
                false, 0, SoundInstance.Attenuation.LINEAR, p.x, p.y, p.z, false));
        CineHud.say(who, color, Component.translatable("cine." + GroidCinematics.MOD_ID + "." + boss + "." + line),
                VoiceBank.ticks(boss, line, 60) + 14);
    }
}
