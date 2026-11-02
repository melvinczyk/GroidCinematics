package com.groid.cinematics.added.soulslike.melkor.attack;

public enum AttackRange {
    CLOSE,
    MID,
    FAR;

    public static final double CLOSE_MAX = 5.0;
    public static final double MID_MAX = 15.0;
    public static final double FAR_MAX = 50.0;
    public static final double RUNNING_CLOSE_MAX = 2.5;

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

