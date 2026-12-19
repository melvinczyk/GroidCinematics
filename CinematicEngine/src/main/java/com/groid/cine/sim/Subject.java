package com.groid.cine.sim;

import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/**
 * Someone or something a scene films, as the critic needs to know it at one time: where its eyes are (or its middle, for a thing), where
 * its feet are, how tall it is, which way it faces and moves, whether it has a face, and a signature of its pose (any numbers: bone angles)
 * so the critic can tell a living actor from a statue.
 *
 * @param id      who: the name the takes use ({@code "ghost"}, {@code "mourner:BIG"}, {@code "ticket"})
 * @param kind    a person (has a face, is framed by its eyes) or an object (framed by its middle; filling the frame it is an insert)
 * @param eyes    its eyes (a person) or its middle (an object)
 * @param feet    the bottom of it
 * @param height  its height, blocks
 * @param yaw     the way it faces (Minecraft yaw degrees); NaN for a thing with no front
 * @param velocity how it moves, blocks a tick (zero when still)
 * @param shown   on the set at this time (a subject that has left is not checked)
 * @param pose    its pose signature (null: none known)
 * @param head    a person's head (its face, chin to crown), blocks: shot sizes are a person's face's (a close-up is the face, whatever the
 *                body); {@link #person} takes a human's, an eighth of the height less a little ({@link #HEADS})
 */
public record Subject(String id, Kind kind, Vec3 eyes, Vec3 feet, double height, float yaw, Vec3 velocity, boolean shown, @Nullable float[] pose,
                      double head) {
    public enum Kind { PERSON, OBJECT }

    /** A human's height in heads: a shot's size is the frame's height in human bodies of this person's face. */
    public static final double HEADS = 7.5;

    public static Subject person(String id, Vec3 eyes, Vec3 feet, double height, float yaw) {
        return new Subject(id, Kind.PERSON, eyes, feet, height, yaw, Vec3.ZERO, true, null, height / HEADS);
    }

    public static Subject object(String id, Vec3 middle, double size) {
        return new Subject(id, Kind.OBJECT, middle, middle.add(0, -size / 2, 0), size, Float.NaN, Vec3.ZERO, true, null, size);
    }

    public Subject moving(Vec3 v) { return new Subject(id, kind, eyes, feet, height, yaw, v, shown, pose, head); }

    public Subject posed(@Nullable float[] p) { return new Subject(id, kind, eyes, feet, height, yaw, velocity, shown, p, head); }

    public Subject hidden() { return new Subject(id, kind, eyes, feet, height, yaw, velocity, false, pose, head); }

    /** Its head's size (blocks): one not built like a human (a potato, all head) is sized by its face. */
    public Subject head(double h) { return new Subject(id, kind, eyes, feet, height, yaw, velocity, shown, pose, h); }

    /** How tall it is in a shot's terms: a person by its face, as many human bodies; a thing by itself. */
    public double size() { return kind == Kind.PERSON ? head * HEADS : height; }

    /** Its top. */
    public Vec3 top() { return feet.add(0, height, 0); }

    /** Its middle. */
    public Vec3 middle() { return feet.add(0, height / 2, 0); }

    public boolean hasFace() { return kind == Kind.PERSON && !Float.isNaN(yaw); }
}
