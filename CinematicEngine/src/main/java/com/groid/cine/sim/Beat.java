package com.groid.cine.sim;

/**
 * Something that happens in a scene's story at a time, which the cutting must respect: a line said, a punchline (a line or action
 * that must land: the reaction to it is held), an action (a fall, a pop: cut on it, not before), a reveal.
 *
 * @param at    when it starts, ticks
 * @param ticks how long it lasts
 * @param kind  what it is
 * @param who   who does it (a subject id), or "" for nobody in particular
 * @param id    its name in reports
 * @param tags  {@code "reaction cut"}: a line that may be cut inside, to its listener
 */
public record Beat(float at, float ticks, Kind kind, String who, String id, java.util.Set<String> tags) {
    public enum Kind { LINE, PUNCH, ACTION, REVEAL, SOUND }

    public Beat(float at, float ticks, Kind kind, String who, String id) { this(at, ticks, kind, who, id, java.util.Set.of()); }

    public float end() { return at + ticks; }
}
