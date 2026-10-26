package com.groid.cinematics.wisp.client;

import com.groid.cine.client.CineFx;
import com.groid.cine.client.CineHud;
import com.groid.cine.client.CineScript;
import com.groid.cine.client.CineSound;
import com.groid.cine.client.SceneCtx;
import com.groid.cine.client.Shot;
import com.groid.cine.fx.Ember;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import static com.groid.cinematics.wisp.WispFarewell.*;

/** The wisp's farewell, filmed (the beats: {@link com.groid.cinematics.wisp.WispFarewell}): you and it, close; it goes up into the dark; you alone; it is back. */
public final class WispFarewellScript implements CineScript {
    private static final int GLOW = 0x9FE8FF;

    private Vec3 you(SceneCtx c) {
        var p = c.mc().player;
        return p != null ? p.getEyePosition() : c.anchor.add(0, 1.62, 0);
    }

    private Vec3 wisp(SceneCtx c, float partial) {
        Entity w = c.subject();
        return w != null ? w.getPosition(partial).add(0, 0.25, 0) : you(c).add(c.front.scale(2.2));
    }

    private static float smooth(float k) {
        k = Mth.clamp(k, 0, 1);
        return k * k * (3 - 2 * k);
    }

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        return frameShot(c, 0);
    }

    @Override
    public Shot frameShot(SceneCtx c, float partial) {
        float t = c.time(partial);
        Vec3 me = you(c), w = wisp(c, partial);
        Vec3 look = w.subtract(me).multiply(1, 0, 1);
        Vec3 fwd = look.lengthSqr() < 1e-4 ? c.front : look.normalize();
        Vec3 right = new Vec3(-fwd.z, 0, fwd.x);
        if (t < THANK) {
            // over your shoulder at it, easing in
            float k = smooth(t / THANK);
            Vec3 eye = me.subtract(fwd.scale(1.6 - 0.5 * k)).add(right.scale(0.7)).add(0, 0.15, 0);
            return new Shot(eye, w, 58 - 10 * k, 0, t < 1);
        }
        if (t < LEAVE) {
            // it, close: you behind it, soft
            float k = smooth((t - THANK) / (LEAVE - THANK));
            Vec3 eye = w.add(fwd.scale(-1.0)).add(right.scale(-1.6 - 0.2 * k)).add(0, 0.1, 0);
            return new Shot(eye, w, 46 - 4 * k, 0, Math.abs(t - THANK) < 0.5F);
        }
        if (t < GONE) {
            // from beside you, up after it as it goes; closing in on it as it stops and looks back
            float look2 = smooth((t - LOOK) / 30F) * (1 - smooth((t - ONWARD) / 20F));
            Vec3 eye = me.add(right.scale(1.4)).subtract(fwd.scale(0.8)).add(0, -0.3, 0);
            return new Shot(eye, w, 62 - 30 * look2, 0, Math.abs(t - LEAVE) < 0.5F);
        }
        if (t < BACK) {
            // you, alone, small in the dark hall, slowly closer
            float k = smooth((t - GONE) / (BACK - GONE));
            Vec3 f = c.front;
            Vec3 eye = me.add(f.scale(5.5 - 1.5 * k)).add(new Vec3(-f.z, 0, f.x).scale(1.5)).add(0, 0.4, 0);
            return new Shot(eye, me.add(0, -0.3, 0), 50, 0, Math.abs(t - GONE) < 0.5F);
        }
        if (t >= DANCE && t < WORK) {
            // the dance: in front of you, wide enough to see it go all the way round
            float k = smooth((t - DANCE) / 30F);
            Vec3 f = c.front;
            Vec3 eye = me.add(f.scale(4.6 - 0.6 * k)).add(new Vec3(-f.z, 0, f.x).scale(0.8)).add(0, 0.35, 0);
            return new Shot(eye, me.add(0, -0.15, 0), 62, 0, Math.abs(t - DANCE) < 0.5F);
        }
        // it is back: over your other shoulder and a little above, so your head never covers it, easing in
        float k = smooth((t - (t >= WORK ? WORK : BACK)) / 40F);
        Vec3 eye = me.subtract(fwd.scale(1.5 - 0.4 * k)).add(right.scale(-0.9)).add(0, 0.55, 0);
        return new Shot(eye, w, 50 - 8 * k, 0, Math.abs(t - BACK) < 0.5F || Math.abs(t - WORK) < 0.5F);
    }

    /** Just the two of you: nothing else in the world is drawn. */
    @Override
    public boolean hides(SceneCtx c, Entity e) {
        return e != c.subject() && !(e instanceof net.minecraft.world.entity.player.Player);
    }

    @Override
    public boolean showSelf(SceneCtx c) {
        return true;
    }

    @Override
    public void tick(SceneCtx c, int t) {
        RandomSource rnd = c.random(t);
        Vec3 w = wisp(c, 0);
        if (t == 0) CineFx.vignette(0.45F);
        Component name = c.subject() != null ? c.subject().getDisplayName() : Component.translatable("cine.groidcinematics.wisp.farewell.name");
        for (int i = 0; i < LINES.length; i++) {
            if (t != AT[i]) continue;
            CineHud.say(name, GLOW, Component.translatable("cine.groidcinematics.wisp.farewell." + LINES[i]), FOR[i]);
            CineSound.at("minecraft:entity.allay.ambient_without_item", w, 0.8F, 1.5F + rnd.nextFloat() * 0.3F);
        }
        // its light, drifting off it while it is here
        if ((t < GONE - 4 || t >= BACK) && t % (t >= DANCE && t < WORK ? 1 : 3) == 0)
            Ember.drift(w.add((rnd.nextFloat() - 0.5) * 0.4, (rnd.nextFloat() - 0.5) * 0.4, (rnd.nextFloat() - 0.5) * 0.4), new Vec3(0, 0.02, 0), "minecraft:glow", 30, 0.06F, GLOW, 0.9F);
        if (t == FREE + 20) CineSound.flat("minecraft:block.amethyst_block.resonate", 0.5F, 0.8F);
        if (t == BYE + 20) CineSound.at("minecraft:entity.allay.item_thrown", w, 0.7F, 0.8F);
        if (t == LEAVE) {
            CineSound.at("minecraft:block.amethyst_block.chime", w, 1.0F, 1.2F);
            CineSound.flat("minecraft:block.beacon.deactivate", 0.3F, 1.6F);
        }
        if (t > LEAVE && t < GONE && t % 2 == 0)
            Ember.drift(w, new Vec3((rnd.nextFloat() - 0.5) * 0.04, -0.02, (rnd.nextFloat() - 0.5) * 0.04), "minecraft:glow", 40, 0.08F, GLOW, 0.9F);
        if (t == GONE - 4) {
            CineSound.flat("minecraft:block.amethyst_block.chime", 0.6F, 0.7F);
            CineFx.flash(GLOW, 0.12F, 0.04F);
        }
        if (t == GONE + 20) CineSound.flat("minecraft:ambient.cave", 0.25F, 0.8F);
        // it is back
        if (t == BACK) {
            CineSound.at("minecraft:entity.allay.item_given", w, 1.0F, 1.4F);
            CineSound.at("minecraft:block.amethyst_block.chime", w, 1.0F, 1.6F);
            CineFx.flash(GLOW, 0.2F, 0.05F);
            for (int i = 0; i < 30; i++)
                Ember.drift(w, new Vec3((rnd.nextFloat() - 0.5) * 0.25, (rnd.nextFloat() - 0.5) * 0.25, (rnd.nextFloat() - 0.5) * 0.25), "minecraft:glow", 30, 0.08F, GLOW, 1F);
        }
        if (t == REALLY + 30) CineSound.at("minecraft:entity.allay.ambient_with_item", w, 0.8F, 1.7F);
        // the goodbye: low and slow; it looks back once; a last falling chime from far up
        if (t == BYE + 4) CineSound.flat("minecraft:block.amethyst_block.resonate", 0.6F, 0.5F);
        if (t == LOOK + 8) CineSound.at("minecraft:entity.allay.ambient_without_item", w, 0.6F, 0.9F);
        if (t == ONWARD) CineSound.at("minecraft:block.note_block.chime", w, 0.6F, 0.7F);
        if (t == ONWARD + 12) CineSound.at("minecraft:block.note_block.chime", w, 0.5F, 0.6F);
        if (t == ONWARD + 24) CineSound.at("minecraft:block.note_block.chime", w, 0.4F, 0.5F);
        if (t > GONE && t < BACK && t % 50 == 0) CineSound.flat("minecraft:entity.warden.heartbeat", 0.25F, 0.6F);
        // the dance, to its own little tune
        int d = t - DANCE;
        if (d >= 0 && t < WORK && d % NOTE == 0) {
            int n = TUNE[(d / NOTE) % TUNE.length];
            float pitch = (float) Math.pow(2.0, (n - 6) / 12.0);
            CineSound.at("minecraft:block.note_block.chime", w, 0.8F, pitch);
            if ((d / NOTE) % 2 == 0) CineSound.at("minecraft:block.note_block.bell", w, 0.4F, pitch * 0.5F);
            if ((d / NOTE) % 4 == 0) CineSound.flat("minecraft:block.note_block.hat", 0.35F, 1.0F);
        }
        if (d == NOTE * 8) CineSound.at("minecraft:entity.allay.item_given", w, 0.8F, 1.8F);
        if (t == WORK - 4) CineSound.at("minecraft:entity.player.levelup", w, 0.5F, 1.6F);
        if (t == WORK + 60) CineSound.flat("minecraft:block.amethyst_block.resonate", 0.4F, 1.2F);
        if (t == END - 20) CineFx.vignette(0F);
    }
}
