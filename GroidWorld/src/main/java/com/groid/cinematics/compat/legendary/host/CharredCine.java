package com.groid.cinematics.compat.legendary.host;

import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.world.entity.Entity;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.Animations.PossessedArmor.BeheadedKnight.BeheadedKnightAnimations;
import org.jetbrains.annotations.Nullable;

/**
 * A Charred Knight posed by a cutscene: a client-only copy of him (a {@code Ghost} actor) drawn in one of the Beheaded Knight's own clips
 * at the scene's clock — his march, his idle, his strikes. Set around the draw call, cleared after. Client side only.
 */
public final class CharredCine {
    @Nullable static Entity actor;
    @Nullable static AnimationDefinition clip;
    static float seconds;

    public static final AnimationDefinition WALK = BeheadedKnightAnimations.walk2, IDLE = BeheadedKnightAnimations.idle,
            UPPERCUT = BeheadedKnightAnimations.upperCut3, STAB = BeheadedKnightAnimations.stab3, COMBO = BeheadedKnightAnimations.headSlash_combo;

    private CharredCine() {}

    public static void pose(Entity e, AnimationDefinition def, float sec) {
        actor = e;
        clip = def;
        seconds = sec;
    }

    public static void end() {
        actor = null;
        clip = null;
    }

    public static float length(AnimationDefinition def) {
        return def.lengthInSeconds();
    }
}
