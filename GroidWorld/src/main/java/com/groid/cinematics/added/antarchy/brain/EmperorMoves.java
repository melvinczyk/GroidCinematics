package com.groid.cinematics.added.antarchy.brain;

public final class EmperorMoves {
    private EmperorMoves() {}

    public static AntBrain brain(com.groid.cinematics.added.antarchy.entity.EmperorScorpionEntity e) {
        return new AntBrain(e, e);
    }
}
