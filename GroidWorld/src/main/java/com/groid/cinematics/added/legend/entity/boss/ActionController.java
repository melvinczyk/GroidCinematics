package com.groid.cinematics.added.legend.entity.boss;

import java.util.function.BooleanSupplier;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;

/**
 * GROID (by hand, never overwritten by tools/port_legendary.py): the legends' move controller, on GeckoLib's own controller. The original's ActionController
 * re-blended every bone's release pose over four ticks after a move; here the moves cross-fade with GeckoLib's transition (two ticks, as it set). The
 * moves themselves are triggered animations on the "action" controller, as before.
 */
public class ActionController<T extends GeoAnimatable> extends AnimationController<T> {
    public ActionController(T animatable) {
        super(animatable, "action", 2, state -> PlayState.STOP);
    }

    private ActionController(T animatable, String name, int transitionTicks, AnimationStateHandler<T> handler) {
        super(animatable, name, transitionTicks, handler);
    }

    /** A loop that plays while {@code active} holds (Null's, Notch's ... guard), restarted each time it comes on. */
    public static <T extends GeoAnimatable> ActionController<T> loopWhile(T animatable, String name, RawAnimation animation, BooleanSupplier active) {
        boolean[] playing = {false};
        return new ActionController<>(animatable, name, 3, (AnimationState<T> state) -> {
            boolean on = active.getAsBoolean();
            if (on && !playing[0]) state.getController().forceAnimationReset();
            playing[0] = on;
            return on ? state.setAndContinue(animation) : PlayState.STOP;
        });
    }
}
