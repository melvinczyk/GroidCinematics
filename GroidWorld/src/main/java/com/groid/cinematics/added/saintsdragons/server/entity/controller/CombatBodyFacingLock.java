package com.groid.cinematics.added.saintsdragons.server.entity.controller;

public interface CombatBodyFacingLock {
    boolean isCombatBodyFacingLocked();

    float getCombatBodyFacingYaw();

    default float getCombatBodyFacingTurnSpeed() {
        return 18.0F;
    }
}
