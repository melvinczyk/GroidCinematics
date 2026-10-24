package com.groid.cinematics.cinema.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cinema.scene.VoiceBank;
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

    /** True while a scene is playing one of its own sounds: a scene that silences the world ({@link #hushWorld}) lets only these through. */
    private static boolean own;

    /** A voice is a sound at volume 1, the most a sound can be, and the cloned voices are recorded quiet: every boss line is stacked this many deep. */
    public static final int VOICE_COPIES = 3;

    private CineSound() {}

    public static boolean isOwn() { return own; }

    private static void play(SimpleSoundInstance s) {
        own = true;
        try {
            Minecraft.getInstance().getSoundManager().play(s);
        } finally {
            own = false;
        }
    }

    /** A sound at a point; {@code volume} above 1 carries further (16 blocks per unit). */
    public static void at(String id, Vec3 p, float volume, float pitch) {
        SoundEvent ev = SoundEvent.createVariableRangeEvent(new ResourceLocation(id));
        play(new SimpleSoundInstance(ev, SoundSource.HOSTILE, volume, pitch, RANDOM, p.x, p.y, p.z));
    }

    /**
     * The sting under a boss's name as it comes up: a deep thunderclap and a low concussive boom under it, in your head. One sound for
     * every boss title, so they are all the same weight.
     */
    public static void sting() {
        flat("minecraft:item.trident.thunder", 0.9F, 0.6F);
        flat("minecraft:entity.warden.sonic_boom", 0.55F, 0.5F);
        flat("minecraft:entity.generic.explode", 0.35F, 0.45F);
    }

    /** A sound everywhere at once, in your head (stings, heartbeats). */
    public static void flat(String id, float volume, float pitch) {
        play(new SimpleSoundInstance(new ResourceLocation(id), SoundSource.HOSTILE, volume, pitch,
                RANDOM, false, 0, SoundInstance.Attenuation.NONE, 0, 0, 0, true));
    }

    /**
     * A boss's line: {@code voice.<boss>.<line>}, heard at full volume wherever the camera is ({@code p} is where it is said:
     * unused, kept for scripts), subtitled in the letterbox under {@code who}.
     */
    public static void line(String boss, String line, Vec3 p, Component who, int color) {
        line(boss, line, p, who, color, VOICE_COPIES);
    }

    /**
     * As {@link #line(String, String, Vec3, Component, int)}, {@code copies} layered on the same tick: a sound's volume tops out at 1,
     * so a voice that must be heavier than that is stacked (the copies add, in phase).
     */
    public static void line(String boss, String line, Vec3 p, Component who, int color, int copies) {
        // in your head, full volume: a boss on his throne thirty blocks off must still be heard over everything
        for (int i = 0; i < Math.max(1, copies); i++) {
            play(new SimpleSoundInstance(GroidCinematics.id("voice." + boss + "." + line), SoundSource.VOICE,
                    1.0F, 1.0F, RANDOM, false, 0, SoundInstance.Attenuation.NONE, 0, 0, 0, true));
        }
        var c = ClientScenes.ctx();
        GroidCinematics.LOG.info("[cine] line {}.{} at scene tick {}", boss, line, c == null ? -1 : c.t());
        CineHud.say(who, color, Component.translatable("cine." + GroidCinematics.MOD_ID + "." + boss + "." + line),
                VoiceBank.ticks(boss, line, 60) + 14);
    }

    /** A boss's line with no subtitle (a clean plate for an edit): heard in your head, {@code copies} stacked. */
    public static void voice(String boss, String line, int copies) {
        for (int i = 0; i < Math.max(1, copies); i++) {
            play(new SimpleSoundInstance(GroidCinematics.id("voice." + boss + "." + line), SoundSource.VOICE,
                    1.0F, 1.0F, RANDOM, false, 0, SoundInstance.Attenuation.NONE, 0, 0, 0, true));
        }
        var c = ClientScenes.ctx();
        GroidCinematics.LOG.info("[cine] voice {}.{} at scene tick {}", boss, line, c == null ? -1 : c.t());
    }

    /** A boss's line in the fight (BarkDirector): heard in your head like a scene's, subtitled small above the hotbar. Silent in a scene. */
    public static void bark(String boss, String line) {
        if (ClientScenes.running()) return;
        // a line not recorded yet is subtitled only; the quiet-cloned bosses stack like their scenes do
        if (VoiceBank.ticks(boss, line, -1) > 0) {
            int copies = VOICE_COPIES;
            for (int i = 0; i < copies; i++) Minecraft.getInstance().getSoundManager().play(new SimpleSoundInstance(GroidCinematics.id("voice." + boss + "." + line), SoundSource.VOICE,
                    1.0F, 1.0F, RANDOM, false, 0, SoundInstance.Attenuation.NONE, 0, 0, 0, true));
        }
        CineHud.bark(Component.translatable("cine." + GroidCinematics.MOD_ID + "." + boss + "." + (boss.equals("azazel") ? "title" : "name")),
                Component.translatable("cine." + GroidCinematics.MOD_ID + "." + boss + "." + line), VoiceBank.ticks(boss, line, 60) + 14);
    }
}
