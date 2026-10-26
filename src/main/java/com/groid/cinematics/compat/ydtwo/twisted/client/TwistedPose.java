package com.groid.cinematics.compat.ydtwo.twisted.client;

import com.yd2.client.model.boss.TwistedWardenModel;
import com.yd2.entity.boss.TwistedWardenEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.world.entity.Entity;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;

/**
 * Our moves' clips ({@link TwistedClips}, made in Blockbench with tools/bb_twisted.py) played on the Twisted Warden: the server says which and
 * when ({@code TwistedFx.ANIM}); {@code mixin.TwistedModelMixin} adds the clip on top of the pose its own model just set.
 */
public final class TwistedPose {
    private record Playing(int clip, float start) {}

    private static final Map<Integer, Playing> NOW = new HashMap<>();
    private static final Vector3f CACHE = new Vector3f();

    private TwistedPose() {}

    /** Clip {@code clip} on entity {@code entity} from now, {@code skip} ticks into it. */
    public static void play(int entity, int clip, int skip) {
        var level = Minecraft.getInstance().level;
        Entity e = level == null ? null : level.getEntity(entity);
        if (e == null || clip < 0 || clip >= TwistedClips.ALL.length) return;
        NOW.put(entity, new Playing(clip, e.tickCount - skip));
    }

    public static void apply(TwistedWardenModel m, TwistedWardenEntity e, float ageInTicks) {
        Playing p = NOW.get(e.getId());
        if (p == null) return;
        AnimationDefinition d = TwistedClips.ALL[p.clip];
        float t = ageInTicks - p.start;
        if (t < 0 || t > d.lengthInSeconds() * 20F || !e.isAlive()) {
            NOW.remove(e.getId());
            return;
        }
        KeyframeAnimations.animate(m, d, (long) (t * 50F), 1F, CACHE);
    }
}
