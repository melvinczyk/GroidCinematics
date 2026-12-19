package com.groid.cine.sim;

import com.google.gson.JsonObject;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;

/**
 * A scene as the simulator sees it: pure functions of time, the same ones the client films from. A mod implements this once per scene
 * (over its own timeline classes) and gets the critic, the report, the shot table and the frames for the renderer.
 */
public interface SimScene {
    /** Its name, for the report. */
    String name();

    /** How long it runs, ticks. */
    int end();

    /** Its shots, in order, end to end from 0. */
    List<Take> takes();

    /** What happens in its story (lines, punchlines, actions), for the cutting rules. */
    default List<Beat> beats() { return List.of(); }

    /** Everyone and everything it films, at {@code t}, by id. */
    Map<String, Subject> subjects(float t);

    /** The solid set (blocks, the set's pieces). */
    Solid set();

    /** The bodies at {@code t} (people, cars), for the camera and the sight lines. */
    default List<Solid.Body> bodies(float t) { return List.of(); }

    /**
     * The frame at {@code t} for the renderer (actors, their bones, props, effects: whatever the scene's renderer draws), added to the
     * engine's own record of the camera and the critic's view. Null: the engine's record alone.
     */
    @Nullable
    default JsonObject frame(float t, Take take) { return null; }

    /** Anything the renderer needs once (the set's blocks, its anchors, skins), added to the timeline file. */
    @Nullable
    default JsonObject header() { return null; }

    /** The scene's own checks, run beside the critic's (blocking, props, sounds): it reports through {@code c}. */
    default void check(Critic c) {}

    /** Called on every sample, after the critic's rules (a scene's own per-frame checks). */
    default void sample(Critic c, Sample s) {}
}
