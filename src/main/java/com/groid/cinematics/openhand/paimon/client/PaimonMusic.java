package com.groid.cinematics.openhand.paimon.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cinema.client.ClientScenes;
import com.groid.cinematics.openhand.paimon.wop.combat.EncounterState;
import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;

/**
 * Paimon's fight music (the pack owner, 2026-10-25: "Twin Princes"): the track's first half under his first phase, its climax under his second shape.
 * Each loops until the fight ends or the player leaves; the playing half fades out and the other comes in when the phase turns. Scenes play none
 * (the client silences music under a scene), so it comes back after each: the first half after his Summoning, the climax after his Apotheosis.
 * Cut by tools/make_paimon_music.py. (After {@code compat/bfb/helvar/client/HelvarMusic}.)
 */
public final class PaimonMusic {
    private static final SoundEvent ONE = SoundEvent.createVariableRangeEvent(GroidCinematics.id("music.paimon.one"));
    private static final SoundEvent TWO = SoundEvent.createVariableRangeEvent(GroidCinematics.id("music.paimon.two"));
    /** Blocks (squared) within which a fight is scored. */
    private static final double RANGE_SQ = 80 * 80;
    private static Track current;

    private PaimonMusic() {}

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.isPaused()) return;
        SoundEvent want = mc.level == null || mc.player == null || ClientScenes.running() ? null : wanted(mc);
        // cut under a scene (the engine drops it without telling the instance) or the world closed
        if (current != null && (current.isStopped() || current.age > 80 && !mc.getSoundManager().isActive(current))) current = null;   // a stream can take seconds to start
        if (current != null && current.event != want) {
            current.fadeOut();
            current = null;
        }
        if (current == null && want != null) {
            current = new Track(want);
            GroidCinematics.LOG.info("[paimon] music {}", want == TWO ? "two" : "one");
            mc.getMusicManager().stopPlaying();
            mc.getSoundManager().play(current);
        }
    }

    private static SoundEvent wanted(Minecraft mc) {
        SoundEvent want = null;
        for (Entity en : mc.level.entitiesForRendering()) {
            if (!(en instanceof PaimonEntity p) || p.isRemoved() || !p.isAlive() || p.distanceToSqr(mc.player) > RANGE_SQ) continue;
            EncounterState s = p.state();
            if (p.gemForm() && !p.deathCutscene() && !p.isInvisible()) return TWO;   // his Ash takes his body: no climax after it
            if (s == EncounterState.PHASE_ONE || s == EncounterState.FALLING) want = ONE;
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
            this.in = event == TWO ? 1F / 8 : 1F / 30;                 // ticks to full: the climax comes in at once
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
