package com.groid.cinematics.compat.hadean.client;

import com.groid.cinematics.cinema.fx.Actor;
import com.groid.cinematics.cinema.fx.Ghost;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import vzling.hadean.breathe.client.model.animation.HadeanEnforcerEntityAnimation;
import vzling.hadean.breathe.client.model.animation.HadeanEnforcerEntityAnimation2;

/**
 * The Hadean Enforcer as an actor in Reign of Helvar's opening (docs/HELVAR_OPENING.md): his own body and his own fighting clips, sampled at
 * any second; between blows his guard. Only called with Hadean Breathe loaded.
 */
public final class HadeanOpening {
    private HadeanOpening() {}

    public enum Move {
        GUARD, SLASH, SWEEP, DOUBLE_SWEEP, UPPERCUT, KICK, JUMP, SPIN, DEAD, WALK;

        AnimationDefinition clip() {
            return switch (this) {
                case GUARD -> HadeanEnforcerEntityAnimation.SWORD_BLOCK;
                case SLASH -> HadeanEnforcerEntityAnimation.SLASH;
                case SWEEP -> HadeanEnforcerEntityAnimation.SWEEP;
                case DOUBLE_SWEEP -> HadeanEnforcerEntityAnimation2.DOUBLE_SWEEP;
                case UPPERCUT -> HadeanEnforcerEntityAnimation2.UPPERCUT;
                case KICK -> HadeanEnforcerEntityAnimation.SHORT_KICK;
                case JUMP -> HadeanEnforcerEntityAnimation.JUMP;
                case SPIN -> HadeanEnforcerEntityAnimation.SPIN;
                case DEAD -> HadeanEnforcerEntityAnimation.DEAD;
                case WALK -> HadeanEnforcerEntityAnimation.WALK;
            };
        }

        public float seconds() {
            return clip().lengthInSeconds();
        }
    }

    /**
     * Draws him at {@code at} facing {@code yaw}: {@code move} {@code sec} seconds in over his guard by {@code w}; {@code kneel} 0..1 his
     * kneel (chained under the candle); {@code time} his clock (ticks), {@code light} packed.
     */
    public static boolean draw(String key, Vec3 at, float yaw, Move move, float sec, float w, float kneel, float time, int light, float tilt,
                               PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam) {
        Entity g = Ghost.actor("hadean_breathe:hadean_enforcer", "opening_" + key);
        if (g == null) return false;
        // a client-made Enforcer has never risen from his altar: the renderer draws nothing of him until he has
        if (g instanceof vzling.hadean.breathe.entity.mob.boss.HadeanEnforcerEntity he) {
            he.setSpawnProcess(false);
            he.setSpawned(true);
            he.setSpawnTick(0);
        }
        HadeanStage.echo(g, m -> {
            float guard = 1F - Math.min(1F, kneel);
            if (move != Move.GUARD && w < 1F) m.clip(HadeanEnforcerEntityAnimation.SWORD_BLOCK, 0.7F, guard * (1F - w));
            if (move == Move.GUARD) m.clip(HadeanEnforcerEntityAnimation.SWORD_BLOCK, 0.7F, guard);
            else if (w > 0) {
                float s = move == Move.WALK ? sec % Math.max(0.05F, move.seconds()) : Math.min(sec, move.seconds());
                m.clip(move.clip(), Math.max(0, s), w);
            }
            m.kneel(kneel);
        });
        try {
            Actor.draw(g, at, yaw, 1F, time, light, tilt, ps, buffers, cam, null);
        } finally {
            HadeanStage.endEcho();
        }
        return true;
    }
}
