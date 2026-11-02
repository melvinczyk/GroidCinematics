package com.groid.cinematics.added.mechmonstrosity.combat;

import com.groid.cinematics.added.mechmonstrosity.entity.MechMonstrosityEntity;

import java.util.function.Consumer;

/** GROID: one of the original mod's attacks (its {@code A..SETProcedure} chain), given a length and a range so {@link MechDirector} can schedule it. */
public final class LegacyAttack implements MechAttack {
    private final String name;
    private final int duration, min, max, weight;
    private final Consumer<MechMonstrosityEntity> run;

    /** @param min,max the range (blocks to the target) it is picked at */
    public LegacyAttack(String name, int duration, int min, int max, int weight, Consumer<MechMonstrosityEntity> run) {
        this.name = name;
        this.duration = duration;
        this.min = min;
        this.max = max;
        this.weight = weight;
        this.run = run;
    }

    public String name() { return name; }
    public int duration() { return duration; }
    public boolean fits(double dist) { return dist >= min && dist <= max; }
    public int weight(double dist) { return weight; }
    public void start(MechMonstrosityEntity boss) { run.accept(boss); }
    public void tick(MechMonstrosityEntity boss, int t) {}
}
