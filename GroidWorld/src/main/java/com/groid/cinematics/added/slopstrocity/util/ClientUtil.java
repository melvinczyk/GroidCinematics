package com.groid.cinematics.added.slopstrocity.util;

import com.groid.cinematics.added.slopstrocity.content.client.sound.SlopstrocityRollingBlunderAttackSoundInstance;
import com.groid.cinematics.added.slopstrocity.content.entity.boss.Slopstrocity;
import com.groid.cinematics.added.slopstrocity.content.registry.SlopstrocitySoundEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.sounds.SoundEvent;

public final class ClientUtil {
    private ClientUtil() {
        throw new IllegalAccessError("Attempted to construct a Utility Class!");
    }

    public static void enqueueRollingBlunderLoop(Slopstrocity owner) {
        SlopstrocityRollingBlunderAttackSoundInstance toPlay = new SlopstrocityRollingBlunderAttackSoundInstance(owner, (SoundEvent)SlopstrocitySoundEvents.SLOPSTROCITY_ROLLING_BLUNDER_ATTACK_LOOP.get(), 1.0f, 1.0f);
        SoundManager soundManager = Minecraft.getInstance().getSoundManager();
        if (!soundManager.isActive((SoundInstance)toPlay)) {
            soundManager.queueTickingSound((TickableSoundInstance)toPlay);
        }
    }

    public static void enqueueRollingBlunderOutro(Slopstrocity owner) {
        SlopstrocityRollingBlunderAttackSoundInstance toPlay = new SlopstrocityRollingBlunderAttackSoundInstance(owner, (SoundEvent)SlopstrocitySoundEvents.SLOPSTROCITY_ROLLING_BLUNDER_ATTACK_OUTRO.get(), 1.0f, 1.0f);
        SoundManager soundManager = Minecraft.getInstance().getSoundManager();
        if (!soundManager.isActive((SoundInstance)toPlay)) {
            soundManager.queueTickingSound((TickableSoundInstance)toPlay);
        }
    }

    public static void enqueueTopsyTurvy(Slopstrocity owner) {
        SlopstrocityRollingBlunderAttackSoundInstance toPlay = new SlopstrocityRollingBlunderAttackSoundInstance(owner, (SoundEvent)SlopstrocitySoundEvents.SLOPSTROCITY_TOPSY_TURVY.get(), 1.0f, 1.0f);
        SoundManager soundManager = Minecraft.getInstance().getSoundManager();
        if (!soundManager.isActive((SoundInstance)toPlay)) {
            soundManager.queueTickingSound((TickableSoundInstance)toPlay);
        }
    }
}

