package com.groid.cinematics.compat.hadean.client;

import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import vzling.hadean.breathe.client.model.animation.HadeanEnforcerEntityAnimation;
import vzling.hadean.breathe.client.model.animation.HadeanEnforcerEntityAnimation2;
import vzling.hadean.breathe.entity.mob.boss.HadeanEnforcerEntity;

/**
 * Dev: his own clips scrubbed in time for the camera ({@code /groid boss hadean look}): the spawn (18.5 s), then the death (6 s), then
 * the phase change, the summon... each from the front and three-quarters, to see what the clips do before a scene is built on them.
 */
public final class HadeanLookScript implements CineScript, HadeanStage.Acting {
    public static final String KEY = "hadean_look";
    /** Samples: clip, seconds into it; each held 20 ticks, filmed at its end. */
    private static final java.util.List<Object[]> SAMPLES = new java.util.ArrayList<>();
    static {
        for (float s = 12F; s <= 15.01F; s += 0.25F) SAMPLES.add(new Object[]{HadeanEnforcerEntityAnimation.SPAWN, s});
        for (float s : new float[]{15.5F, 16F, 16.5F, 17F, 17.5F, 18F}) SAMPLES.add(new Object[]{HadeanEnforcerEntityAnimation.SPAWN, s});
    }
    public static final int LENGTH = SAMPLES.size() * 20 + 10;

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        Vec3 f = c.front;
        Vec3 side = new Vec3(-f.z, 0, f.x);
        return new Shot(c.anchor.add(f.scale(3.3)).add(side.scale(1.0)).add(0, 1.5, 0), c.anchor.add(0, 0.95, 0), 46, c.t() <= 0).asFree();
    }

    @Override
    public void act(SceneCtx c, HadeanEnforcerEntity e, HadeanPoseModel m, float time) {
        int i = Math.min(SAMPLES.size() - 1, (int) (time / 20));
        Object[] row = SAMPLES.get(i);
        m.clip((AnimationDefinition) row[0], (Float) row[1], 1F);
    }

    @Override
    public int deathTime(SceneCtx c, HadeanEnforcerEntity e, float time) {
        int i = Math.min(SAMPLES.size() - 1, (int) (time / 20));
        return SAMPLES.get(i)[0] == HadeanEnforcerEntityAnimation.DEAD ? (int) ((Float) SAMPLES.get(i)[1] * 20F) : -1;
    }
}
