package com.groid.cinematics.added.beast;

import java.util.List;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;

/**
 * GROID: a beast that is not an M3H / Unnamed Monster body (the Antarchy mobs) but takes part in the Hunt: its parts, wounds, breaks, flinches, staggers
 * and falls. The Hunt's one-shots play on a controller of its own, {@value #CONTROLLER}, registered last so a reaction wins over the brain's move and the
 * gait. Clips come from tools/antarchy_hunt_anims.py (docs/beasts/ANTARCHY.md, "The Hunt for the small ten").
 */
public interface HuntActor extends GeoEntity {
    String CONTROLLER = "hunt_action";
    /** The one-shots the Hunt asks for (tools/hunt_anims.py names). Flee, rest and sleep are not played: these beasts stand and fight. */
    List<String> CLIPS = List.of("g_flinch_front", "g_flinch_left", "g_flinch_right", "g_flinch_rear", "g_head_toss", "g_break_reel", "g_stagger",
            "g_knockdown", "g_get_up", "g_enrage_roar", "g_last_stand");
    /** Played and then held on the last frame (lying), until the next clip. */
    List<String> HELD = List.of("g_knockdown");

    default void groid$huntPlay(String clip) {
        if (CLIPS.contains(clip)) this.triggerAnim(CONTROLLER, clip);
    }

    /** Call last in registerControllers: a triggerable one-shot for each Hunt clip its model has. */
    static void register(HuntActor e, AnimatableManager.ControllerRegistrar controllers) {
        AnimationController<HuntActor> c = new AnimationController<>(e, CONTROLLER, 3, state -> PlayState.STOP);
        for (String n : CLIPS)
            if (BeastParts.hasClip(e.getClass(), n))
                c.triggerableAnim(n, HELD.contains(n) ? RawAnimation.begin().thenPlayAndHold(n) : RawAnimation.begin().thenPlay(n));
        controllers.add(c);
    }
}
