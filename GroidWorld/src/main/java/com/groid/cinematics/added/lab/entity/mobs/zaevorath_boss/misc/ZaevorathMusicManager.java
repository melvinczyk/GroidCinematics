/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.resources.sounds.SoundInstance
 *  net.minecraft.client.sounds.SoundManager
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundSource
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.ClientPlayerNetworkEvent$LoggingOut
 *  net.minecraftforge.event.TickEvent$ClientTickEvent
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  org.jetbrains.annotations.Nullable
 */
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.misc;

import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.ZaevorathBossEntity;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.misc.ZaevorathSoundInstance;
import com.groid.cinematics.added.lab.LabSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;

// GROID: registered by LabClient (or not at all: the music)
public class ZaevorathMusicManager {
    private static final SoundSource SOUND_SOURCE = SoundSource.RECORDS;
    private static final int INTRO_LENGTH_TICKS = 505;
    private static final int HANDOFF_LEAD_TICKS = 2;
    private static final int INTRO_FADE_IN_TICKS = 20;
    private static final int LOOP_LENGTH_TICKS = 2715;
    private static final int LOOP_CROSSFADE_TICKS = 40;
    private static final int STARTUP_GRACE_TICKS = 40;
    private static final float TRANSITION_VOLUME = 0.3f;
    @Nullable
    private static ZaevorathMusicManager INSTANCE;
    private final ZaevorathBossEntity boss;
    private final SoundManager soundManager;
    private final ZaevorathSoundInstance introMusic;
    private ZaevorathSoundInstance loopMusic;
    private boolean playingLoop;
    private boolean stopping;
    private boolean finished;
    private int managerTicks;
    private int loopTicks;

    private ZaevorathMusicManager(ZaevorathBossEntity boss) {
        this.boss = boss;
        this.soundManager = Minecraft.getInstance().getSoundManager();
        this.introMusic = new ZaevorathSoundInstance((SoundEvent)LabSounds.ZAEVORATH_MUSIC_START.get(), SOUND_SOURCE, 20);
        this.soundManager.play((SoundInstance)this.introMusic);
    }

    public static void createOrResumeInstance(ZaevorathBossEntity boss) {
        if (INSTANCE != null && !ZaevorathMusicManager.INSTANCE.finished && ZaevorathMusicManager.INSTANCE.boss.getUUID().equals(boss.getUUID())) {
            return;
        }
        if (INSTANCE != null) {
            INSTANCE.stopMusic();
        }
        INSTANCE = new ZaevorathMusicManager(boss);
    }

    public static void stop(ZaevorathBossEntity boss) {
        if (INSTANCE != null && ZaevorathMusicManager.INSTANCE.boss.getUUID().equals(boss.getUUID())) {
            INSTANCE.stopMusic();
        }
    }

    public static void hardStop() {
        if (INSTANCE != null) {
            INSTANCE.stopMusic();
            INSTANCE = null;
        }
    }

    @SubscribeEvent
    public static void clientTick(TickEvent.ClientTickEvent event) {
        if (INSTANCE == null || event.phase != TickEvent.Phase.START || Minecraft.getInstance().isPaused()) {
            return;
        }
        INSTANCE.tick();
        if (ZaevorathMusicManager.INSTANCE.finished) {
            INSTANCE = null;
        }
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ZaevorathMusicManager.hardStop();
    }

    private void tick() {
        ++this.managerTicks;
        if (!this.stopping && (this.boss.isRemoved() || this.boss.isDeadOrDying())) {
            this.stopMusic();
        }
        if (this.stopping) {
            if (this.introMusic.isStopped() && (this.loopMusic == null || this.loopMusic.isStopped())) {
                this.finished = true;
            }
            return;
        }
        if (!this.playingLoop && this.shouldHandOffToLoop()) {
            this.startLoop(0);
        }
        if (this.playingLoop) {
            ++this.loopTicks;
            if (this.loopTicks >= 2675) {
                this.crossfadeIntoNextLoop();
            } else {
                this.restartLoopIfDropped();
            }
        }
        this.updateDucking();
    }

    private boolean shouldHandOffToLoop() {
        if (this.introMusic.getTicksPlayed() >= 503) {
            return true;
        }
        return this.managerTicks > 40 && (this.introMusic.isStopped() || !this.soundManager.isActive((SoundInstance)this.introMusic));
    }

    private void startLoop(int fadeInTicks) {
        this.loopMusic = new ZaevorathSoundInstance((SoundEvent)LabSounds.ZAEVORATH_MUSIC_LOOP.get(), SOUND_SOURCE, fadeInTicks);
        this.soundManager.play((SoundInstance)this.loopMusic);
        this.playingLoop = true;
        this.loopTicks = 0;
    }

    private void crossfadeIntoNextLoop() {
        this.loopMusic.triggerStop();
        this.startLoop(40);
    }

    private void restartLoopIfDropped() {
        if (this.loopTicks < 40 || this.loopMusic.isStopping()) {
            return;
        }
        if (this.loopMusic.isStopped() || !this.soundManager.isActive((SoundInstance)this.loopMusic)) {
            this.startLoop(40);
        }
    }

    private void updateDucking() {
        float target;
        float f = target = this.boss.isPhaseTransitioning() ? 0.3f : 1.0f;
        if (this.playingLoop) {
            this.loopMusic.setTargetVolume(target);
        } else {
            this.introMusic.setTargetVolume(target);
        }
    }

    private void stopMusic() {
        this.stopping = true;
        this.introMusic.triggerStop();
        if (this.loopMusic != null) {
            this.loopMusic.triggerStop();
        }
    }
}

