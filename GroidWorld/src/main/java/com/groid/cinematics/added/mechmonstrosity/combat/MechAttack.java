package com.groid.cinematics.added.mechmonstrosity.combat;

import com.groid.cinematics.added.mechmonstrosity.entity.MechMonstrosityEntity;

/** GROID: one move of the Mech Monstrosity, run by {@link MechDirector}: it starts, is ticked for {@link #duration()} ticks, then ends. */
public interface MechAttack {
    String name();

    /** Ticks the boss is busy with it (nothing else starts meanwhile). */
    int duration();

    /** Whether the director may pick it at this range ({@code dist}, blocks to the target). */
    boolean fits(double dist);

    /** Relative chance among the attacks that fit. */
    int weight(double dist);

    void start(MechMonstrosityEntity boss);

    /** {@code t}: ticks since {@link #start}. */
    void tick(MechMonstrosityEntity boss, int t);

    default void end(MechMonstrosityEntity boss) {}
}
