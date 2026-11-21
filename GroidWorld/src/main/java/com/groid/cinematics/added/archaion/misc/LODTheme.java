package com.groid.cinematics.added.archaion.misc;

import com.groid.cinematics.added.archaion.registry.ACSounds;
import net.minecraft.sounds.SoundEvent;

public enum LODTheme {
    PHASE_1,
    PHASE_2,
    PHASE_3,
    STOP;


    public SoundEvent sound() {
        return switch (this.ordinal()) {
            default -> throw new IllegalStateException();
            case 0 -> (SoundEvent)ACSounds.LOD_THEME_PHASE_1.get();
            case 1 -> (SoundEvent)ACSounds.LOD_THEME_PHASE_2.get();
            case 2 -> (SoundEvent)ACSounds.LOD_THEME_PHASE_3.get();
            case 3 -> throw new IllegalStateException("LODTheme.STOP has no sound event");
        };
    }

    public static LODTheme fromPhase(int phase) {
        return switch (phase) {
            case 2 -> PHASE_2;
            case 3 -> PHASE_3;
            default -> PHASE_1;
        };
    }
}

