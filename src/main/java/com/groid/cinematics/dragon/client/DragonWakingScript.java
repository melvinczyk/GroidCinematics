package com.groid.cinematics.dragon.client;

import com.groid.cinematics.cinema.client.CineFx;
import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import static com.groid.cinematics.dragon.DragonWaking.*;

/**
 * <b>The Waking</b>, filmed. Wordless: the island and the sleeping dragon from where the intruders stand; its eye opens close up; it rises
 * and turns, filmed from the ground under it; the roar to the lens; and from over your shoulder it steps down off the portal toward you.
 */
public final class DragonWakingScript implements CineScript {
    private static final int LILAC = 0xB070FF;

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        int t = c.t();
        Entity d = c.subject();
        Vec3 body = d != null ? d.position() : c.anchor;
        Vec3 fwd = d != null ? dragonForward(d) : c.front.reverse();
        Vec3 head = body.add(fwd.scale(12)).add(0, 6, 0);
        if (t < EYES) {
            // the island from the intruders' side: the dragon a dark shape on the portal, the pillars behind it
            double k = smooth(t / (double) EYES);
            Vec3 eye = c.at(46 - 8 * k, -10 + 4 * k, 2.5 + k);
            return new Shot(eye, body.add(0, 4, 0), 58, 0, t == 0);
        }
        if (t < RISE) {
            // the eye opens: close on the head, slow push
            double k = smooth((t - EYES) / (double) (RISE - EYES));
            Vec3 side = new Vec3(-fwd.z, 0, fwd.x);
            Vec3 eye = head.add(side.scale(9 - 2.5 * k)).add(fwd.scale(3)).add(0, 0.5, 0);
            return new Shot(eye, head, 42, 0, t == EYES);
        }
        if (t < ROAR) {
            // it rises and turns: from the ground in front of the portal, looking up at it
            double k = smooth((t - RISE) / (double) (ROAR - RISE));
            Vec3 eye = c.at(22 - 4 * k, 7 - 10 * k, 1.2 + 0.6 * k);
            return new Shot(eye, body.add(0, 7 + 3 * k, 0), 66 - 6 * (float) k, (float) (2 * (1 - k)), t == RISE);
        }
        if (t < SHOULDER) {
            // the roar, to the lens
            double k = smooth((t - ROAR) / (double) (STEP - ROAR));
            Vec3 eye = head.add(fwd.scale(10 + 4 * k)).add(0, -1.5, 0);
            return new Shot(eye, head.add(0, -0.5, 0), 54 + 8 * (float) k, 0, t == ROAR);
        }
        // over your shoulder: it comes down off the portal at you
        var me = c.mc().player;
        Vec3 you = me != null ? me.getEyePosition() : c.at(30, 0, 1.6);
        Vec3 look = body.subtract(you).normalize();
        Vec3 eye = you.subtract(look.multiply(1, 0, 1).normalize().scale(3)).add(new Vec3(-look.z, 0, look.x).scale(1.1)).add(0, 0.4, 0);
        return new Shot(eye, body.add(0, 2, 0), 70, 0, t == SHOULDER);
    }

    @Override
    public boolean showSelf(SceneCtx c) {
        return c.t() >= SHOULDER;
    }

    @Override
    public void tick(SceneCtx c, int t) {
        if (t == 0) CineFx.vignette(0.35F);
        if (t == EYES + 4) CineFx.flash(LILAC, 0.18F, 0.02F);
        if (t == ROAR) {
            CineFx.shake(c.anchor, 80, 1.6F, 40);
            CineFx.flash(LILAC, 0.35F, 0.03F);
        }
                if (t == LEN - 20) CineFx.vignette(0F);
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float k = Mth.clamp(c.time(partial) / 40F, 0, 1) * (1 - Mth.clamp((c.time(partial) - (LEN - 30)) / 30F, 0, 1));
        return new Fog(0.35F * k, 160, 0.05F, 0.02F, 0.08F);
    }

    static Vec3 dragonForward(Entity d) {
        float y = d.getYRot() * Mth.DEG_TO_RAD;
        return new Vec3(Mth.sin(y), 0, -Mth.cos(y));
    }

    private static double smooth(double u) {
        u = Mth.clamp(u, 0, 1);
        return u * u * (3 - 2 * u);
    }
}
