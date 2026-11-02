package com.groid.cinematics.added.soulslike.nightlord.entity;

public enum AttackRange {
    CLOSE,
    MID,
    FAR;


    public static AttackRange fromDistance(double distance) {
        if (distance <= 5.0) {
            return CLOSE;
        }
        if (distance <= 10.0) {
            return MID;
        }
        return FAR;
    }
}

