package com.groid.cinematics.added.antarchy.brain;

public final class NightmareMoves {
    private NightmareMoves() {}

    public static AntBrain brain(com.groid.cinematics.added.antarchy.entity.nightmare.NightmareEntity e) {
        return new AntBrain(e, e);
    }
}
