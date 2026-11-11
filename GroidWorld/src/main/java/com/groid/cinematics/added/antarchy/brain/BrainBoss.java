package com.groid.cinematics.added.antarchy.brain;

import java.util.Set;

/** GROID: a boss on the Antarchy brain: its moves can be forced by name ({@code /groid antarchy move}, the dev shots). */
public interface BrainBoss {
    Set<String> moveNames();

    /** Starts the move now (whatever its fit) against the current target; false if it has none or no such move. */
    boolean forceMove(String name);
}
