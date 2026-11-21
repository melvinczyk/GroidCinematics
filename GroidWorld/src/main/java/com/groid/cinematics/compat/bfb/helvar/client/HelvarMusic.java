package com.groid.cinematics.compat.bfb.helvar.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cine.client.ClientScenes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.unusual.block_factorys_bosses.entity.boss.knight.UnderworldKnightEntity;

/**
 * Helvar's fight music, ours in place of Block Factory's: the quiet half of one track under his first life (boss phase 0), the loud
 * half under his second (phase 2). Each loops until the fight ends or the player leaves; the playing half fades out and the other
 * comes in when the phase turns. Scenes play none (the client silences music under a scene), so it comes back after each: calm after
 * the intro, war after Not Yet. Cut by tools/make_helvar_music.py.
 */
public final class HelvarMusic {
    private static final SoundEvent CALM = SoundEvent.createVariableRangeEvent(GroidCinematics.id("music.helvar.calm"));
    private static final SoundEvent WAR = SoundEvent.createVariableRangeEvent(GroidCinematics.id("music.helvar.war"));
    /** Blocks (squared) within which a fight is scored. */
    private static final double RANGE_SQ = 72 * 72;
    private static Track current;

    private HelvarMusic() {}

    /** Block Factory's own theme for him: ours replaces it. */
    public static boolean replaces(ResourceLocation id) {
        return id.getNamespace().equals("block_factorys_bosses") && id.getPath().equals("music.helvar");
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.isPaused()) return;
        SoundEvent want = mc.level == null || mc.player == null || ClientScenes.running() ? null : wanted(mc);
        // cut under a scene (the engine drops it without telling the instance) or the world closed
        if (current != null && (current.isStopped() || current.age > 10 && !mc.getSoundManager().isActive(current))) current = null;
        if (current != null && current.event != want) {
            current.fadeOut();
            current = null;
        }
        if (current == null && want != null) {
            current = new Track(want);
            mc.getSoundManager().play(current);
        }
    }

    private static SoundEvent wanted(Minecraft mc) {
        SoundEvent want = null;
        for (UnderworldKnightEntity h : com.groid.cinematics.core.client.ClientEntities.of(UnderworldKnightEntity.class)) {
            if (h.isRemoved() || !h.isAlive() || h.distanceToSqr(mc.player) > RANGE_SQ) continue;
            int phase = h.getBossPhase();
            // his second life is 2, its enraged half 3 (the music used to drop out there); the Echo is revived at 2
            if (phase >= 2) return WAR;
            if (phase == 0) want = CALM;
        }
        return want;
    }

    /** One half of the track, looping, its volume eased to wherever it is told to go. */
    private static final class Track extends AbstractTickableSoundInstance {
        final SoundEvent event;
        private final float in;
        private float level, goal = 1;
        private int out = -1;
        int age;

        Track(SoundEvent event) {
            super(event, SoundSource.MUSIC, RandomSource.create());
            this.event = event;
            this.in = event == WAR ? 1F / 8 : 1F / 30;                 // ticks to full: the war half opens on a hit
            this.looping = true;
            this.delay = 0;
            this.relative = true;
            this.attenuation = SoundInstance.Attenuation.NONE;
            this.volume = 0;
        }

        void fadeOut() {
            goal = 0;
            out = 40;
        }

        @Override
        public boolean canStartSilent() {
            return true;
        }

        @Override
        public void tick() {
            age++;
            level = goal > level ? Math.min(goal, level + in) : Math.max(goal, level - 1F / 40);
            volume = Mth.clamp(level, 0, 1);
            if (goal == 0 && (level <= 0 || --out < 0)) stop();
        }
    }
}
