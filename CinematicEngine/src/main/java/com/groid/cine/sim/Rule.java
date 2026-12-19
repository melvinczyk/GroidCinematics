package com.groid.cine.sim;

import javax.annotation.Nullable;
import java.util.List;

/**
 * A family of the critic's checks (docs/DIRECTING.md names each rule id). The simulator hands every rule each sample in time order (with
 * the one before it), then each take's measurements when the take is over, then the whole film.
 */
public interface Rule {
    /** Ids and one line each, for the report's list of rules. */
    List<String> describe();

    default void begin(Critic c, SimScene scene) {}

    default void sample(Critic c, Sample s, @Nullable Sample prev) {}

    default void take(Critic c, ShotStats st, @Nullable ShotStats prev) {}

    default void end(Critic c, SimScene scene, List<ShotStats> shots) {}

    /** Every rule the engine has, in the report's order. */
    static List<Rule> all() {
        return List.of(new CameraRules(), new CompositionRules(), new ContinuityRules(), new EditingRules(), new ActingRules());
    }
}
