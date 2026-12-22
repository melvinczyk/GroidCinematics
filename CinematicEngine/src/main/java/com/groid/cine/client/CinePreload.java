package com.groid.cine.client;

import com.groid.cine.scene.VoiceBank;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

import java.util.HashSet;
import java.util.Set;

/**
 * What a scene is about to play and show, made ready before its cue ({@link CineScript#preload}): the game reads and decodes a sound the first
 * time it is played, so a scene's first line came late by as long as that took, and a texture is uploaded in the middle of the first
 * frame that shows it. Sounds are decoded in the background and kept, as they are after being played once; music that is streamed needs none of it.
 * A mod that knows a scene is coming (its boss is near) can call {@link ClientScenes#prepare} before it starts.
 */
public final class CinePreload {
    static final CinePreload INSTANCE = new CinePreload();
    private static SoundBufferLibrary buffers;
    private static boolean broken;

    private CinePreload() {}

    /** A sound event by name, every recording it may pick. */
    public CinePreload sound(String id) {
        return sound(new ResourceLocation(id));
    }

    public CinePreload sounds(String... ids) {
        for (String id : ids) sound(id);
        return this;
    }

    /** Lines of a voice bank (as {@link CineSound#line} names them). */
    public CinePreload voice(String bank, String... lines) {
        for (String l : lines) sound(new ResourceLocation(VoiceBank.namespace(bank), "voice." + VoiceBank.name(bank) + "." + l));
        return this;
    }

    /** Textures by their full path ({@code mymod:textures/entity/actor.png}): uploaded now, while nothing is on the screen that would stutter. */
    public CinePreload textures(ResourceLocation... ids) {
        for (ResourceLocation id : ids) Minecraft.getInstance().getTextureManager().getTexture(id);
        return this;
    }

    private CinePreload sound(ResourceLocation id) {
        SoundManager m = Minecraft.getInstance().getSoundManager();
        var event = m.getSoundEvent(id);
        SoundBufferLibrary to = event == null ? null : buffers(m);
        if (to == null) return this;
        // an event does not list its recordings: it is asked often enough to have named them all
        Set<ResourceLocation> seen = new HashSet<>();
        RandomSource r = RandomSource.create(id.hashCode());
        for (int i = 0, n = Math.min(64, event.getWeight() * 6); i < n; i++) {
            Sound s = event.getSound(r);
            if (s != SoundManager.EMPTY_SOUND && !s.shouldStream() && seen.add(s.getPath())) to.getCompleteBuffer(s.getPath());
        }
        return this;
    }

    /** Vanilla's store of decoded sounds. */
    private static SoundBufferLibrary buffers(SoundManager m) {
        if (buffers == null && !broken) {
            try {
                SoundEngine engine = ObfuscationReflectionHelper.getPrivateValue(SoundManager.class, m, "f_120349_");
                buffers = ObfuscationReflectionHelper.getPrivateValue(SoundEngine.class, engine, "f_120222_");
            } catch (Throwable e) {
                broken = true;
                com.groid.cine.CinematicEngine.LOG.warn("[cine] sounds cannot be made ready ahead: {}", e.toString());
            }
        }
        return buffers;
    }
}
