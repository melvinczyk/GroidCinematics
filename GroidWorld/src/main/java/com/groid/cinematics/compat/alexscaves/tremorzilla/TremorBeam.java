package com.groid.cinematics.compat.alexscaves.tremorzilla;

import com.github.alexmodguy.alexscaves.server.entity.living.TremorzillaEntity;
import com.groid.cinematics.GroidCinematics;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

import java.lang.reflect.Field;

/**
 * Alex's Caves' own charge and beam, played on cue by a scene: the spines lit tail to head ({@code spikesDownAmount}), the breath
 * made ready ({@code ANIMATION_PREPARE_BREATH}), then the real beam (its model, sound, particles, damage and broken ground) aimed
 * where the scene says. Called from the scene's ticker, which runs after the entity's own tick, so the values set here are the ones
 * sent to clients and the ones its next tick fires with.
 * <p>
 * Left to itself the beam drops once it has no target for a while and stops on its own clock; three of its private counters are
 * held for the scene (found by Alex's Caves' own names; if they cannot be reached it is simply re-lit when it stops).
 */
public final class TremorBeam {
    private static final Field TIME = field("beamTime"), MAX = field("maxBeamTime"), IDLE = field("timeWithoutTarget");

    private TremorBeam() {}

    private static Field field(String name) {
        try {
            Field f = TremorzillaEntity.class.getDeclaredField(name);
            f.setAccessible(true);
            return f;
        } catch (Throwable e) {
            GroidCinematics.LOG.warn("[cine] Tremorzilla's {} out of reach: {}", name, e.toString());
            return null;
        }
    }

    private static void set(Field f, TremorzillaEntity m, int v) {
        if (f == null) return;
        try {
            f.setInt(m, v);
        } catch (Throwable ignored) {
        }
    }

    /** Its spines lit to {@code k} (0 none, 1 all, from the tail up), powered. */
    public static void charge(TremorzillaEntity m, float k) {
        m.setCharge(1000);
        m.wantsToUseBeamFromServer = false;
        m.setSpikesDownAmount(Math.max(0F, Math.min(1F, k)));
        set(IDLE, m, 0);
    }

    /** The light run out of the spines: none lit, no charge. */
    public static void dark(TremorzillaEntity m) {
        m.wantsToUseBeamFromServer = false;
        m.setSpikesDownAmount(0F);
        m.setCharge(0);
    }

    /** The breath made ready: the head drawn back, the jaw opening, the sound of it; {@link TremorBeats#PREPARE} ticks before {@link #fire}. */
    public static void prepare(TremorzillaEntity m) {
        charge(m, 1F);
        m.setAnimation(TremorzillaEntity.ANIMATION_PREPARE_BREATH);
        m.setAnimationTick(0);
        m.playSound(TremorBoss.sound("tremorzilla_beam_start"), 12F, 1F);
    }

    /** The beam leaves its jaw, aimed at {@code at}. */
    public static void fire(TremorzillaEntity m, Vec3 at) {
        charge(m, 1F);
        m.beamServerTarget = at;
        m.setMaxBeamBreakLength(100F);
        m.setFiring(true);
        set(TIME, m, 0);
        set(MAX, m, 1_000_000);
    }

    /** Each tick while it fires: aimed at {@code at}, kept burning. */
    public static void aim(TremorzillaEntity m, Vec3 at) {
        if (!m.isFiring()) fire(m, at);
        m.beamServerTarget = at;
        m.setCharge(1000);
        m.setSpikesDownAmount(1F);
        set(TIME, m, 0);
        set(IDLE, m, 0);
    }

    /** The beam cut off; {@code spent} drains the spines too. */
    public static void stop(TremorzillaEntity m, boolean spent) {
        if (m.isFiring()) m.level().playSound(null, m.blockPosition(), TremorBoss.sound("tremorzilla_beam_end"), SoundSource.HOSTILE, 12F, 1F);
        m.setFiring(false);
        m.beamServerTarget = null;
        m.setBeamEndPosition(null);
        set(TIME, m, 0);
        set(MAX, m, 200);
        if (spent) dark(m);
    }

    /** Where its beam starts in the world: the jaw of the model as drawn ({@link TremorBoss#scale()} times Alex's Caves' own). */
    public static Vec3 mouth(TremorzillaEntity m) {
        return m.position().add(0, m.getBbHeight() * 0.8, 0).add(Vec3.directionFromRotation(0, m.getYRot()).scale(m.getBbWidth() * 0.6));
    }
}
