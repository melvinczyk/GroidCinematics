package com.groid.cinematics.compat.legendary.paladin.client;

import com.groid.cinematics.cinema.fx.Actor;
import com.groid.cinematics.cinema.fx.Ghost;
import com.mojang.blaze3d.vertex.PoseStack;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.Animations.PossessedArmor.PossessedPaladin.NewPosessedPaladinAnimations;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.Animations.PossessedArmor.PossessedPaladin.PossessedPaladinAnimations1;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.Animations.PossessedArmor.PossessedPaladin.PossessedPaladinAnimations4;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * The Possessed Paladin as an actor in Reign of Helvar's opening (docs/HELVAR_OPENING.md): his own body and his own clips, sampled at any
 * second (slow motion is just a slower clock). Only called with Legendary Monsters loaded, so nothing of that mod loads without it.
 */
public final class PaladinOpening {
    private PaladinOpening() {}

    /** What he is doing: his own fighting clips, his idle, the sleep the curse holds him in, his death. */
    public enum Move {
        IDLE, TRIPLE, SWEEP, DOUBLE, JUMP_SLASH, SLAM, PARRY, SLEEP, AWAKEN, DEATH;

        AnimationDefinition clip() {
            return switch (this) {
                case IDLE -> NewPosessedPaladinAnimations.idle;
                case TRIPLE -> NewPosessedPaladinAnimations.TripleCombo;
                case SWEEP -> NewPosessedPaladinAnimations.betterFastSweep;
                case DOUBLE -> NewPosessedPaladinAnimations.DoubleCombo;
                case JUMP_SLASH -> NewPosessedPaladinAnimations.jumpSlash;
                case SLAM -> PossessedPaladinAnimations1.swordSlamCut;
                case PARRY -> NewPosessedPaladinAnimations.parryNoHitUpper;
                case SLEEP -> PossessedPaladinAnimations4.sleep;
                case AWAKEN -> PossessedPaladinAnimations4.awaken3;
                case DEATH -> PossessedPaladinAnimations4.death2;
            };
        }

        /** The clip's length, seconds. */
        public float seconds() {
            return clip().lengthInSeconds();
        }
    }

    /**
     * Draws him at {@code at} facing {@code yaw}: {@code move} {@code sec} seconds in (looped for the idle and the sleep), blended over the
     * idle by {@code w}; {@code kneel} 0..1 the curse's slump on top; {@code time} his clock (ticks), {@code light} packed.
     */
    public static boolean draw(String key, Vec3 at, float yaw, Move move, float sec, float w, float kneel, float time, int light, float tilt,
                               PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam) {
        Entity g = Ghost.actor(PaladinActors.PALADIN, "opening_" + key);
        if (g == null) return false;
        PaladinStage.echo(g, m -> {
            float idle = (time % 80F) / 20F;
            m.clip(NewPosessedPaladinAnimations.idle, idle, 1F);
            float s = move == Move.IDLE || move == Move.SLEEP ? sec % Math.max(0.05F, move.seconds()) : Math.min(sec, move.seconds());
            if (move != Move.IDLE && w > 0) m.clip(move.clip(), Math.max(0, s), w);
            if (kneel > 0) {
                m.clip(PossessedPaladinAnimations4.sleep, 0.5F, kneel);
                m.ground(kneel);
                m.slump(kneel);
            }
        });
        try {
            Actor.draw(g, at, yaw, 1F, time, light, tilt, ps, buffers, cam, null);
        } finally {
            PaladinStage.endEcho();
        }
        return true;
    }
}
