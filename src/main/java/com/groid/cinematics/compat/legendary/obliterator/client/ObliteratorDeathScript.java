package com.groid.cinematics.compat.legendary.obliterator.client;

import com.groid.cinematics.cinema.client.CineFx;
import com.groid.cinematics.cinema.client.CineHud;
import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.fx.Ember;
import com.groid.cinematics.compat.legendary.obliterator.ObliteratorBeats;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import static com.groid.cinematics.compat.legendary.obliterator.client.ObliteratorFx.GREEN;
import static com.groid.cinematics.compat.legendary.obliterator.client.ObliteratorFx.ramp;

/**
 * Its end (see {@link ObliteratorBeats.Death}): the body falls in its own animation and lies in a heap; its eye rises out of the
 * wreck and looks at you. The green light of the arena drains, the eye closes (the dark takes the screen; the boss is removed in it),
 * and the sky comes back.
 */
public final class ObliteratorDeathScript implements CineScript {
    private final ObliteratorBeats.Death b = new ObliteratorBeats.Death();
    private Vec3 lay;
    private Vec3 front = new Vec3(0, 0, 1);

    private void track(SceneCtx c) {
        Entity e = c.subject();
        if (e != null && !e.isRemoved()) {
            lay = e.position();
            front = Vec3.directionFromRotation(0, e.getYRot());
        } else if (lay == null) {
            lay = c.anchor;
        }
    }

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        track(c);
        int t = c.t();
        Vec3 f = front, eyeAt = lay.add(0, 4.2, 0);
        if (t < b.eye) {
            double k = t / (double) b.eye;
            return new Shot(lay.add(f.yRot((float) Math.toRadians(22 - 20 * k)).scale(13 - 2 * k)).add(0, 2.2, 0), lay.add(0, 2.2, 0), 58, t <= 0).asFree();
        }
        if (t < b.close) {
            // in on the eye, over the wreck
            double k = ObliteratorFx.smooth((t - b.eye) / (double) (b.close - b.eye));
            return new Shot(lay.add(f.yRot((float) Math.toRadians(2)).scale(10 - 4 * k)).add(0, 2.4 + 1.2 * k, 0), lay.add(0, 2.4, 0).lerp(eyeAt, 0.3 + 0.7 * k),
                    (float) Mth.lerp(k, 56, 42), 0, false).asFree();
        }
        if (t < b.title) return new Shot(lay.add(f.scale(6)).add(0, 3.8, 0), eyeAt, 42, 0, false).asFree();
        double k = ObliteratorFx.smooth((t - b.title) / (double) (b.end - b.title));
        return new Shot(lay.add(f.yRot((float) Math.toRadians(-10 - 30 * k)).scale(22 + 8 * k)).add(0, 6 + 5 * k, 0), lay.add(0, 2, 0), 60, t == b.title).asFree();
    }

    @Override
    public void tick(SceneCtx c, int t) {
        if (Minecraft.getInstance().level == null) return;
        track(c);
        RandomSource rnd = c.random(t);
        Vec3 eyeAt = lay.add(0, 4.2, 0);
        CineFx.vignette(t < b.close ? 0.5F : 0.5F + 0.5F * ramp(t, b.close, b.black));
        if (t == 0) {
            ObliteratorFx.flat("legendary_monsters:the_warped_one_stun", 1.0F, 0.5F);
            CineFx.shake(lay, 80, 1.0F, 40);
        }
        if (t == 40 || t == 56) {
            CineFx.shake(lay, 80, 0.8F, 14);
            ObliteratorFx.at("minecraft:entity.generic.explode", lay, 1.6F, 0.5F);
            ObliteratorFx.burst(lay.add(0, 1.5, 0), 40, 0.5, rnd);
        }
        if (t == b.eye) ObliteratorFx.flat("minecraft:block.beacon.ambient", 1.0F, 0.5F);
        if (t >= b.eye && t < b.close) {
            // its green rising off the wreck to the eye
            for (int i = 0; i < 2; i++) {
                Vec3 p = lay.add((rnd.nextDouble() - 0.5) * 6, 0.3, (rnd.nextDouble() - 0.5) * 6);
                Ember.converge(p, eyeAt, "minecraft:soul_fire_flame", 30, 0.3F, GREEN, 0.9F);
            }
            if ((t - b.eye) % 46 == 0) ObliteratorFx.flat("minecraft:entity.warden.heartbeat", 1.0F, 0.4F - 0.1F * ramp(t, b.eye, b.close));
        }
        if (t == b.drain) ObliteratorFx.flat("minecraft:block.beacon.deactivate", 1.0F, 0.45F);
        if (t == b.close) {
            CineFx.fade(1F, 0.05F);
            ObliteratorFx.flat("minecraft:block.beacon.deactivate", 1.2F, 0.35F);
            ObliteratorFx.flat("minecraft:entity.wither.death", 0.4F, 0.5F);
        }
        if (t == b.title) {
            CineFx.fade(0F, 0.03F);
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.obliterator.death"), Component.empty(), 0xE6FFEA, 0x1F8A3C, 16, 60, 30, 3.8F));
            ObliteratorFx.flat("minecraft:block.bell.resonate", 0.6F, 0.3F);
        }
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        // the arena's light drains to a few blocks round the eye, and the sky comes back
        float far = Mth.lerp(ramp(time, b.drain - 30, b.close), 90, 22);
        far = Mth.lerp(ramp(time, b.title, b.title + 50), far, 130);
        return new Fog(1F, far, 0.005F, 0.03F, 0.015F);
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
        CineFx.fade(0F, 0.1F);
    }
}
