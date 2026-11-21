/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 */
package com.groid.cinematics.added.bestiary.entity;

public enum SkarrnAction {
    NONE("none", 0),
    GRAZE("graze", 0),
    BROWSE("browse", 0),
    SNIFF_GROUND("sniff", 90),
    SNIFF_AIR("scent", 84),
    SHAKE_HEAD("shake", 34),
    SHAKE_BODY("shiver", 46),
    REAR("rear", 64),
    LIE_DOWN("lie_down", 64),
    LYING("lying", 0),
    STAND_UP("stand_up", 56),
    VIGIL("vigil", 0),
    STAMP("stamp", 46),
    BOB("bob", 40),
    GROOM("groom", 0),
    STRETCH("stretch", 56),
    CHARGE_WINDUP("charge_windup", 34),
    CHARGE("charge", 0),
    CHARGE_STOP("charge_stop", 26),
    STAGGER("stagger", 64),
    SWEEP("sweep", 28),
    HOOF_STRIKE("hoof_strike", 38),
    STOMP("stomp", 46),
    CAST("cast", 44),
    FLING("fling", 34),
    KICK("kick", 30),
    DISCHARGE("discharge", 32),
    GORE("gore", 24),
    ANTLER_BREAK("antler_break", 80),
    DEATH("death", 200);

    public static final int SWEEP_HIT = 15;
    public static final int STRIKE_HIT = 19;
    public static final int KICK_HIT = 13;
    public static final int BREAK_AT = 26;
    public static final int DEATH_TICKS = 200;
    public final String clip;
    public final int ticks;

    private SkarrnAction(String clip, int ticks) {
        this.clip = clip;
        this.ticks = ticks;
    }

    public boolean resting() {
        return this == LIE_DOWN || this == LYING || this == STAND_UP;
    }

    public boolean watching() {
        return this == VIGIL || this == STAMP || this == BOB;
    }

    public boolean combat() {
        return this.ordinal() >= CHARGE_WINDUP.ordinal();
    }

    public static SkarrnAction byId(int id) {
        SkarrnAction[] v = SkarrnAction.values();
        return id >= 0 && id < v.length ? v[id] : NONE;
    }
}

