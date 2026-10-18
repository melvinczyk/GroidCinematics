package com.groid.cinematics.compat.roaring.kaizo;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.sounds.SoundEvent;

/** The second phase's own sounds (sounds/kaizo/*.ogg, sounds/music/*.ogg): sent by value, so nothing needs registering. */
public final class KaizoSfx {
    public static final SoundEvent PARRY = SoundEvent.createVariableRangeEvent(GroidCinematics.id("kaizo.parry"));
    public static final SoundEvent NOVA_SWING = SoundEvent.createVariableRangeEvent(GroidCinematics.id("kaizo.nova_swing"));
    public static final SoundEvent NOVA_HIT = PARRY;
    public static final SoundEvent MUSIC = SoundEvent.createVariableRangeEvent(GroidCinematics.id("kaizo.music"));
    public static final SoundEvent MUSIC_PHASE_TWO = SoundEvent.createVariableRangeEvent(GroidCinematics.id("kaizo.music.phase_two"));

    private KaizoSfx() {}
}
