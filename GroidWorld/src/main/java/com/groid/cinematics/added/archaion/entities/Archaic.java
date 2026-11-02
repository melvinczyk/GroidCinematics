package com.groid.cinematics.added.archaion.entities;

import java.util.UUID;
import org.jetbrains.annotations.Nullable;

public interface Archaic {
    public static final int CHARGED_XP_MULTIPLIER = 20;

    public boolean isCharged();

    public void setCharged(boolean var1);

    @Nullable
    public UUID getOwnerUUID();

    public void setOwnerUUID(@Nullable UUID var1);

    default public int archaicXpReward(int baseXp) {
        return baseXp * (this.isCharged() ? 20 : 1);
    }
}

