package com.groid.cinematics.added.archaion.client.misc;

import com.groid.cinematics.added.archaion.misc.LODTheme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public class LODSoundInstance
extends AbstractTickableSoundInstance {
    private static final float FADE_STEP = 0.025f;
    @Nullable
    private static LODSoundInstance current;
    @Nullable
    private static Level startedLevel;
    @Nullable
    private static LODTheme currentTheme;
    private boolean fadingOut;

    private LODSoundInstance(SoundEvent sound) {
        super(sound, SoundSource.RECORDS, SoundInstance.createUnseededRandom());
        this.looping = true;
        this.delay = 0;
        this.volume = 1.0f;
        this.relative = true;
    }

    public void tick() {
        if (this.fadingOut) {
            this.volume = Math.max(0.0f, this.volume - 0.025f);
            if (this.volume <= 0.0f) {
                this.stop();
                current = null;
            }
        }
    }

    public static void startPhase(LODTheme theme) {
        currentTheme = theme;
        LODSoundInstance.playTheme(theme.sound());
    }

    public static void fadeOut() {
        if (current != null) {
            LODSoundInstance.current.fadingOut = true;
        }
    }

    public static void tryToRepair() {
        if (current == null || LODSoundInstance.current.fadingOut || currentTheme == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.level != startedLevel) {
            return;
        }
        if (!mc.getSoundManager().isActive((SoundInstance)current)) {
            LODSoundInstance.startPhase(currentTheme);
        }
    }

    public static boolean isActive() {
        if (current == null) {
            return false;
        }
        Minecraft mc = Minecraft.getInstance();
        return mc.level != null && mc.getSoundManager().isActive((SoundInstance)current);
    }

    private static void playTheme(SoundEvent sound) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        LODSoundInstance.stopCurrent(mc);
        current = new LODSoundInstance(sound);
        startedLevel = mc.level;
        mc.getSoundManager().play((SoundInstance)current);
    }

    private static void stopCurrent(Minecraft mc) {
        if (current != null) {
            mc.getSoundManager().stop((SoundInstance)current);
            current = null;
        }
    }

    public boolean canStartSilent() {
        return true;
    }
}

