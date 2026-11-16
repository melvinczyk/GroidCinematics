/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.client.resources.sounds.AbstractTickableSoundInstance
 *  net.minecraft.client.resources.sounds.SoundInstance
 *  net.minecraft.client.resources.sounds.SoundInstance$Attenuation
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundSource
 */
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.misc;

import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

public class ZaevorathSoundInstance
extends AbstractTickableSoundInstance {
    private static final int FADE_OUT_TICKS = 40;
    private static final float VOLUME_LERP_SPEED = 0.08f;
    private final int fadeInDuration;
    private int ticksPlayed;
    private int fadeInRemaining;
    private int fadeOutRemaining;
    private boolean stopping;
    private float targetVolume = 1.0f;

    public ZaevorathSoundInstance(SoundEvent soundEvent, SoundSource source, int fadeInTicks) {
        super(soundEvent, source, SoundInstance.createUnseededRandom());
        this.attenuation = SoundInstance.Attenuation.NONE;
        this.relative = true;
        this.looping = false;
        this.delay = 0;
        this.fadeInDuration = fadeInTicks;
        this.fadeInRemaining = fadeInTicks;
        this.volume = fadeInTicks > 0 ? 0.0f : 1.0f;
    }

    public void tick() {
        ++this.ticksPlayed;
        if (this.stopping) {
            if (this.fadeOutRemaining > 0) {
                --this.fadeOutRemaining;
            }
            this.volume = this.targetVolume * ((float)this.fadeOutRemaining / 40.0f);
            if (this.fadeOutRemaining <= 0) {
                this.volume = 0.0f;
                this.stop();
            }
            return;
        }
        if (this.fadeInRemaining > 0) {
            --this.fadeInRemaining;
            this.volume = this.targetVolume * (1.0f - (float)this.fadeInRemaining / (float)this.fadeInDuration);
            return;
        }
        this.volume = Math.abs(this.volume - this.targetVolume) > 0.01f ? (this.volume += (this.targetVolume - this.volume) * 0.08f) : this.targetVolume;
    }

    public boolean canStartSilent() {
        return true;
    }

    public int getTicksPlayed() {
        return this.ticksPlayed;
    }

    public boolean isStopping() {
        return this.stopping;
    }

    public void triggerStop() {
        if (this.stopping) {
            return;
        }
        this.stopping = true;
        this.fadeOutRemaining = 40;
    }

    public void setTargetVolume(float volume) {
        this.targetVolume = volume;
    }
}

