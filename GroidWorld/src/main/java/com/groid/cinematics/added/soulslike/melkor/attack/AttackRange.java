package com.groid.cinematics.added.soulslike.melkor.attack;

public enum AttackRange {
    CLOSE,
    MID,
    FAR;

    public static AttackRange fromDistance(double distance) {
        if (distance <= 5.0) {
            return CLOSE;
        }
        if (distance <= 15.0) {
            return MID;
        }
        return FAR;
    }
}

