package com.groid.cinematics.hadean.client;

import com.groid.cinematics.client.CineFx;
import com.groid.cinematics.client.CineHud;
import com.groid.cinematics.client.CineScript;
import com.groid.cinematics.client.SceneCtx;
import com.groid.cinematics.client.Shot;
import com.groid.cinematics.client.fx.CineRenderTypes;
import com.groid.cinematics.client.fx.Draw;
import com.groid.cinematics.client.fx.Ember;
import com.groid.cinematics.client.fx.Ghost;
import com.groid.cinematics.hadean.HadeanBeats;
import com.groid.cinematics.perform.Track;
import com.groid.cinematics.scene.VoiceBank;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import vzling.hadean.breathe.client.model.animation.HadeanEnforcerEntityAnimation;
import vzling.hadean.breathe.entity.mob.boss.HadeanEnforcerEntity;

import static com.groid.cinematics.hadean.client.HadeanFx.BLUE;
import static com.groid.cinematics.hadean.client.HadeanFx.EMBER;
import static com.groid.cinematics.hadean.client.HadeanFx.GOLD;
import static com.groid.cinematics.hadean.client.HadeanFx.PALE;
import static com.groid.cinematics.hadean.client.HadeanFx.RED;
import static com.groid.cinematics.hadean.client.HadeanFx.ramp;
import static com.groid.cinematics.hadean.client.HadeanFx.smooth;

/**
 * The Last Oath (see {@link HadeanBeats.Wake}): a crane down into a hall of giant swords to a figure on its knees in the clerk's chains; his
 * legion's souls leave their swords and come to him as lights; the clerk's blue candle goes out; he wakes, hopes it is his king, learns it is
 * not, remembers the nine nights he held the gate, and breaks the chains in the King's red fire.
 * <p>
 * His body is his own spawn animation (18.5 s: a hunched kneel to 14 s, the rise, his arms thrown out at 16 s) run on a time warp of our own,
 * with his head, his reaching hand, the strain and the breath laid over it. Everything that burns is drawn by hand ({@link HadeanFx}).
 */
public final class HadeanWakeScript implements CineScript, HadeanStage.Acting {
    private final HadeanBeats.Wake b = new HadeanBeats.Wake();
    /** The spawn clip's seconds at scene time: a kneel held, the rise at {@code stand}, his arms out, the stance. */
    private final Track clip = Track.of().key(0, 13.6F).key(b.stand, 13.6F).key(b.stand + 20, 14.4F).key(b.stand + 46, 15.6F)
            .key(b.stand + 82, 16.2F).key(b.stand + 140, 17.6F).key(b.stand + 190, 18F).build();
    private static final int CHAINS = 4, ORBS = 26, ORB_FLIGHT = 90;
    @Nullable private Vec3[] orbFrom;
    private float[] orbSwirl, orbAt;

    // ------------------------------------------------------------------ where things are

    private float rise(float time) {
        return ramp(time, b.stand + 8, b.stand + 58);
    }

    /** His head: down on his chest while he kneels, at his full height once he stands. */
    private Vec3 head(SceneCtx c, float time) {
        float k = rise(time);
        float lift = ramp(time, b.wake + 2, b.wake + 30);
        return c.at(Mth.lerp(k, 0.22F + 0.08F * lift, 0F), 0, Mth.lerp(k, 0.82F + 0.14F * lift, 1.78F));
    }

    private Vec3 chest(SceneCtx c, float time) {
        return c.at(0.1F * (1 - rise(time)), 0, Mth.lerp(rise(time), 0.55F, 1.3F));
    }

    private Vec3 candle(SceneCtx c) {
        return c.at(1.35, 0.1, 0);
    }

    private Vec3 wrist(SceneCtx c, int i, float time) {
        float k = rise(time);
        double side = (i % 2 == 0) ? -1 : 1;
        if (i < 2) return c.at(Mth.lerp(k, 0.5F, 0.1F), side * Mth.lerp(k, 0.5F, 1.0F), Mth.lerp(k, 0.2F, 1.2F));
        return c.at(Mth.lerp(k, -0.05F, -0.1F), side * Mth.lerp(k, 0.42F, 0.8F), Mth.lerp(k, 0.7F, 1.6F));
    }

    private Vec3 staple(SceneCtx c, int i) {
        double side = (i % 2 == 0) ? -1 : 1;
        return i < 2 ? c.at(1.1, side * 1.9, 0.04) : c.at(-1.9, side * 1.7, 0.04);
    }

    private int breaks(int i) {
        return b.stand - 4 + i * 6;
    }

    private void orbs(SceneCtx c) {
        if (orbFrom != null) return;
        RandomSource r = c.random(99);
        orbFrom = new Vec3[ORBS];
        orbSwirl = new float[ORBS];
        orbAt = new float[ORBS];
        for (int i = 0; i < ORBS; i++) {
            double ang = r.nextDouble() * Math.PI * 2, d = 7 + r.nextDouble() * 10;
            orbFrom[i] = c.anchor.add(Math.cos(ang) * d, 2.5 + r.nextDouble() * 5.5, Math.sin(ang) * d);
            orbSwirl[i] = (r.nextBoolean() ? 1 : -1) * (1.5F + r.nextFloat() * 2.5F);
            // they arrive one after another, faster as the candle fails
            float k = i / (float) (ORBS - 1);
            orbAt[i] = b.souls + ORB_FLIGHT + 150F * (float) Math.pow(k, 0.85) + r.nextFloat() * 6F;
        }
    }

    /** Where soul {@code i} is at {@code time}: out of the dark on a long curve into his chest; null when it is not in flight. */
    @Nullable
    private Vec3 orbPos(SceneCtx c, int i, float time) {
        orbs(c);
        float u = (time - (orbAt[i] - ORB_FLIGHT)) / ORB_FLIGHT;
        if (u <= 0 || u >= 1) return null;
        Vec3 e = chest(c, time), s = orbFrom[i];
        Vec3 side = new Vec3(-(e.z - s.z), 0, e.x - s.x).normalize();
        Vec3 mid = s.lerp(e, 0.5).add(0, 1.8, 0).add(side.scale(orbSwirl[i]));
        double k = u * u * (3 - 2 * u);
        double a = (1 - k) * (1 - k), bb = 2 * (1 - k) * k, cc = k * k;
        return new Vec3(s.x * a + mid.x * bb + e.x * cc, s.y * a + mid.y * bb + e.y * cc, s.z * a + mid.z * bb + e.z * cc);
    }

    // ------------------------------------------------------------------ the camera

    private Shot s(Vec3 eye, Vec3 look, float fov, boolean cut) {
        return new Shot(eye, look, fov, 0, cut).asFree();
    }

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        int t = c.t();
        float time = c.time(Minecraft.getInstance().getFrameTime());
        Vec3 hd = head(c, time);
        Vec3 flame = candle(c).add(0, 0.4, 0);
        if (t < b.candle) {
            // out of the dark of the hall, down past the giant swords to a small figure on its knees
            float k = smooth(time / (double) b.candle);
            return s(c.at(Mth.lerp(k, 17F, 5.6F), Mth.lerp(k, 7F, 1.9F), Mth.lerp(k, 8.5F, 1.5F)), c.at(0, 0, Mth.lerp(k, 1.4F, 0.75F)), Mth.lerp(k, 58F, 42F), t == 0);
        }
        if (t < b.souls) {
            // the candle, low: pushing in on its flame, him a bowed shape in the dark behind it
            float k = smooth((time - b.candle) / (double) (b.souls - b.candle));
            return s(c.at(3.6 - 1.4 * k, 0.6 - 0.3 * k, 0.5 - 0.05 * k), flame.lerp(hd, 0.45F * k * k), 40 - 5 * k, t == b.candle);
        }
        if (t < b.gutter) {
            // from the side, in profile: the head bowed, the lights coming to him; arcing round to his front
            float k = smooth((time - b.souls) / (double) (b.gutter - b.souls));
            return s(c.at(Mth.lerp(k, 0.4F, 2.6F), Mth.lerp(k, 3.2F, 1.9F), Mth.lerp(k, 1.0F, 0.75F)), hd.add(0, -0.05, 0), 40 - 4 * k, t == b.souls);
        }
        if (t < b.out + 36) {
            // the flame, macro, from his side of it: leaning to him, going out
            float k = (time - b.gutter) / (float) (b.out + 36 - b.gutter);
            return s(c.at(2.4 - 0.2 * k, -0.5, 0.52), flame, 27 - 3 * k, t == b.gutter);
        }
        if (t < b.wake) {
            // the long dark after: his hood, low, from the front, slowly nearer
            float k = (time - b.out - 36) / (float) (b.wake - b.out - 36);
            return s(c.at(3.1 - 0.5 * k, -0.6, 0.4), hd, 33 - 2 * k, t == b.out + 36);
        }
        if (t < b.king) {
            // his head comes up: low in front of him, looking up into the hood as the eyes light
            float k = smooth((time - b.wake) / (double) (b.king - b.wake));
            return s(c.at(2.6 - 0.8 * k, -0.6 + 0.3 * k, 0.4 + 0.15 * k), hd.add(0, 0.02, 0), 31 - 4 * k, false);
        }
        if (t < b.stranger) {
            // "My king... is it time?": tight on the hood, a slow push: hope
            float k = (time - b.king) / (float) (b.stranger - b.king);
            return s(c.at(1.7 - 0.35 * k, 0.2, 1.1), hd, 28 - 4 * k, t == b.king);
        }
        if (t < b.gate) {
            // "No.": the camera drops back and up, and turns round him; his shoulders fall
            float k = smooth((time - b.stranger) / (double) (b.gate - b.stranger));
            return s(c.at(Mth.lerp(k, 2.6F, 4.4F), Mth.lerp(k, -1.2F, -2.6F), Mth.lerp(k, 1.1F, 2.0F)), c.at(0, 0, 0.85), 44, t == b.stranger);
        }
        int half = b.gate + (b.kept - b.gate) * 3 / 5;
        if (t < half) {
            // the nine nights: behind him, low, looking out at the dark that is coming for him
            float k = (time - b.gate) / (float) (half - b.gate);
            return s(c.at(-2.8 + 0.8 * k, 0.6 - 0.4 * k, 0.8 + 0.1 * k), c.at(16, 0.2, 1.4), 62, t == b.gate);
        }
        if (t < b.kept) {
            // and from the side, wide and high, the last wave breaking on the gate
            float k = (time - half) / (float) (b.kept - half);
            return s(c.at(6.0 - 2.4 * k, 7.5 - 1.5 * k, 2.6 + 0.8 * k), c.at(7 - 2 * k, -0.5, 1.2), 56, t == half);
        }
        if (t < b.oath) {
            // "He kept me": one slow orbit of him in the chains, the blue light on his armour
            float k = (time - b.kept) / (float) (b.oath - b.kept);
            double ang = Math.toRadians(-62 + 120 * smooth(k));
            Vec3 at = c.anchor.add(c.front.yRot((float) -ang).scale(3.4)).add(0, 1.15, 0);
            return s(at, hd.add(0, -0.12, 0), 42, t == b.kept);
        }
        if (t < b.stand) {
            // "...until the fire went out": pushing in on his face as he strains
            float k = smooth((time - b.oath) / (double) (b.stand - b.oath));
            return s(c.at(3.2 - 1.5 * k, 0.9 - 0.7 * k, 1.1 - 0.05 * k), hd, 40 - 14 * k, t == b.oath);
        }
        if (t < b.stand + 60) {
            // "It has not gone out": from the floor, wide, looking up as he rises out of the chains and the fire stands up round him
            float k = (time - b.stand) / 60F;
            return s(c.at(5.0 - 0.8 * k, -1.4, 0.2), c.at(0, 0, Mth.lerp(smooth(k), 0.8F, 2.2F)), 66, t == b.stand);
        }
        if (t < b.fire) {
            // round him, at the height of his chest: he is on his feet, his arms thrown out
            float k = (time - b.stand - 60) / (float) (b.fire - b.stand - 60);
            double ang = Math.toRadians(-70 + 60 * smooth(k));
            Vec3 at = c.anchor.add(c.front.yRot((float) -ang).scale(5.6 - 0.8 * k)).add(0, 1.4, 0);
            return s(at, hd.add(0, -0.25, 0), 52, t == b.stand + 60);
        }
        if (t < b.title) {
            // "Hope you can be reborn in fire.": from below, close, the fire behind his head
            float k = (time - b.fire) / (float) (b.title - b.fire);
            return s(c.at(2.8 - 0.5 * k, 0.1 + 0.4 * k, 0.55), hd.add(0, 0.05, 0), 38 - 6 * k, t == b.fire);
        }
        // his name: pulled right back and up, the whole ring of fire round him
        float k = smooth((time - b.title) / (double) (b.end - b.title));
        return s(c.at(Mth.lerp(k, 8F, 13F), Mth.lerp(k, -2F, 2F), Mth.lerp(k, 2.2F, 6.5F)), c.at(0, 0, 2.2), 60, t == b.title);
    }

    @Override
    public boolean showSelf(SceneCtx c) {
        return false;
    }

    // ------------------------------------------------------------------ his body

    @Override
    public void act(SceneCtx c, HadeanEnforcerEntity e, HadeanPoseModel m, float time) {
        float cw = ramp(time, b.stand, b.stand + 14);
        m.kneel(1F - cw);
        if (cw > 0.01F) m.clip(HadeanEnforcerEntityAnimation.SPAWN, clip.at(time), cw);
        float breath = Mth.sin(time * 0.1F);
        float kneel = 1F - rise(time);
        m.rot("body", 1.1F * breath * kneel, 0, 0);
        // his head comes up with the eyes, drops a little at "No.", and is lifted for the oath
        float lift = ramp(time, b.wake + 2, b.wake + 34) * (1F - 0.45F * ramp(time, b.stranger, b.stranger + 30)) * kneel;
        m.rot("head", -30F * lift, 0, 0);
        m.rot("head", 0, -10F * ramp(time, b.king, b.king + 30) * (1F - ramp(time, b.stranger - 4, b.stranger + 20)) * kneel, 0);
        // the hand held out to a king who is not there
        float hope = ramp(time, b.king + 6, b.king + 34) * (1F - ramp(time, b.stranger - 6, b.stranger + 22)) * kneel;
        m.rot("right_arm", -52F * hope, 0, -8F * hope);
        // the strain: the chains hold him down
        float strain = ramp(time, b.oath + 10, b.stand - 6) * kneel;
        m.rot("body", 2.0F * strain * Mth.sin(time * 1.4F), 0, 1.5F * strain * Mth.sin(time * 1.9F + 1F));
        m.rot("head", -14F * strain, 0, 0);
        m.rot("left_arm", -9F * strain * Mth.sin(time * 1.1F), 0, 0);
        m.rot("right_arm", -9F * strain * Mth.sin(time * 0.9F + 2F), 0, 0);
        // a flinch when each chain goes
        for (int i = 0; i < CHAINS; i++) {
            float f = Math.max(0F, 1F - Math.abs(time - breaks(i)) / 5F);
            m.rot("body", -3F * f, 0, 2F * f * (i % 2 == 0 ? 1 : -1));
        }
    }

    /** His fire is not light enough for the dark hall: he is lit like a figure on a stage, brighter as he wakes. */
    @Override
    public int light(SceneCtx c, HadeanEnforcerEntity e, float time) {
        return (int) Math.min(15, 10 + 2 * ramp(time, b.wake, b.wake + 30) + 3 * ramp(time, b.stand - 10, b.stand + 20));
    }

    // ------------------------------------------------------------------ cues

    @Override
    public void tick(SceneCtx c, int t) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        orbs(c);
        RandomSource rnd = c.random(t);
        float time = t;
        Vec3 a = c.anchor;
        Vec3 flame = candle(c).add(0, 0.38, 0);
        Vec3 ch = chest(c, time);

        CineFx.vignette(t < b.stand ? 0.5F : 0.28F * (1F - ramp(time, b.title, b.end)));
        if (t == 0) {
            CineFx.fade(1F, 1F);
            HadeanFx.flat("minecraft:block.beacon.deactivate", 0.5F, 0.35F);
        }
        if (t == 14) CineFx.fade(0F, 0.012F);

        // ---- the dark: ash falling, a heartbeat, a chain shifting
        if (t < b.stand && t % 5 == 0) {
            double ang = rnd.nextDouble() * Math.PI * 2, r = 0.5 + rnd.nextDouble() * 9;
            Ember.drift(a.add(Math.cos(ang) * r, 4 + rnd.nextDouble() * 3, Math.sin(ang) * r), new Vec3(0, -0.035 - rnd.nextDouble() * 0.02, 0),
                    "minecraft:big_smoke_" + rnd.nextInt(12), 110, 0.05F, 0x6A6A78, 0.35F);
        }
        if (t >= b.souls && t < b.wake && (t - b.souls) % 56 == 0) HadeanFx.flat("minecraft:entity.warden.heartbeat", 0.6F, 0.55F + 0.15F * ramp(time, b.souls, b.out));
        if (t < b.out && t % 61 == 40) HadeanFx.at("minecraft:block.chain.hit", c.at(0.5, rnd.nextBoolean() ? 1 : -1, 0), 0.5F, 0.6F + rnd.nextFloat() * 0.3F);
        if (t < b.out && t % 6 == 0) {
            Ember.drift(flame, new Vec3((rnd.nextFloat() - 0.5) * 0.003, 0.015, (rnd.nextFloat() - 0.5) * 0.003), "minecraft:soul_fire_flame", 12, 0.03F, 0xFFFFFF, 0.8F);
        }
        if (t < b.out && t % 36 == 3) HadeanFx.at("minecraft:block.candle.ambient", flame, 0.7F, 0.7F);

        // ---- the lights come home
        if (t == b.souls) HadeanFx.flat("minecraft:block.respawn_anchor.charge", 0.35F, 0.5F);
        for (int i = 0; i < ORBS; i++) {
            if (t == Math.round(orbAt[i]) && i % 3 == 0) HadeanFx.at("minecraft:particle.soul_escape", ch, 0.7F, 0.55F + 0.3F * ramp(time, b.souls, b.out));
            if (t == Math.round(orbAt[i])) for (int k = 0; k < 3; k++) {
                Ember.drift(ch, new Vec3((rnd.nextFloat() - 0.5) * 0.04, 0.02 + rnd.nextFloat() * 0.03, (rnd.nextFloat() - 0.5) * 0.04),
                        t > b.gutter ? "minecraft:flame" : "minecraft:soul_fire_flame", 20, 0.04F, 0xFFFFFF, 0.9F);
            }
        }

        // ---- the candle goes out
        if (t == b.gutter) HadeanFx.flat("minecraft:block.fire.extinguish", 0.4F, 0.5F);
        if (t == b.out) {
            HadeanFx.at("minecraft:block.candle.extinguish", flame, 1.4F, 0.6F);
            HadeanFx.flat("minecraft:block.beacon.deactivate", 0.6F, 0.4F);
            CineFx.shake(a, 30, 0.12F, 10);
            for (int i = 0; i < 6; i++) {
                Ember.drift(flame, new Vec3((rnd.nextFloat() - 0.5) * 0.03, 0.04 + rnd.nextFloat() * 0.03, (rnd.nextFloat() - 0.5) * 0.03),
                        "minecraft:big_smoke_" + rnd.nextInt(12), 70, 0.14F, 0x303844, 0.5F);
            }
        }
        // ---- he wakes
        if (t == b.wake) HadeanFx.line("wake_candle");
        if (t == b.wake + 10) {
            HadeanFx.flat("minecraft:entity.blaze.shoot", 0.35F, 0.5F);
            HadeanFx.flat("minecraft:block.respawn_anchor.charge", 0.35F, 0.8F);
        }
        if (t == b.king) HadeanFx.line("wake_king");
        if (t == b.stranger) {
            HadeanFx.line("wake_stranger");
            HadeanFx.flat("minecraft:block.beacon.deactivate", 0.3F, 0.5F);
        }
        if (t == b.gate) HadeanFx.line("wake_gate");
        if (t == b.kept) {
            HadeanFx.line("wake_kept");
            HadeanFx.flat("minecraft:block.beacon.activate", 0.3F, 0.45F);
        }
        if (t == b.oath) HadeanFx.line("wake_oath");
        if (t == b.fire) HadeanFx.line("wake_fire");

        // ---- the nine nights: a drum, a clash, a wave breaking
        if (t >= b.gate && t < b.kept) {
            int L = (b.kept - b.gate) * 3 / 5 / 3;
            if ((t - b.gate) % 26 == 0 && t < b.gate + L * 3) HadeanFx.at("minecraft:block.anvil.land", c.at(6, 0, 1), 0.5F, 0.4F);
            if (t < b.gate + L * 3 && (t - b.gate) % L == L - 10) {
                HadeanFx.at("minecraft:item.shield.block", c.at(4.2, 0, 1), 1.2F, 0.6F);
                CineFx.shake(a, 40, 0.2F, 8);
                HadeanFx.sparks(c.at(4.4, 0, 1.2), 22, 0.3, rnd, 0xFFB060);
                HadeanFx.burst(c.at(4.4, 0, 0.6), 12, 0.4F, 0.2F, rnd, true);
            }
        }
        // ---- chained again, in memory
        if (t >= b.kept && t < b.kept + 60 && t % 14 == 0) HadeanFx.at("minecraft:block.chain.place", ch, 0.6F, 0.6F + rnd.nextFloat() * 0.3F);
        if (t >= b.oath + 10 && t < b.stand && (t - b.oath) % 20 == 0) {
            float k = ramp(time, b.oath, b.stand);
            HadeanFx.at("minecraft:block.chain.hit", ch, 0.5F + 0.6F * k, 0.5F + 0.4F * k);
            CineFx.shake(a, 30, 0.06F + 0.18F * k, 8);
            HadeanFx.sparks(wrist(c, rnd.nextInt(CHAINS), time), 5, 0.15, rnd, 0x80D0FF);
        }
        for (int i = 0; i < CHAINS; i++) {
            if (t == breaks(i)) {
                Vec3 w = wrist(c, i, time);
                HadeanFx.at("minecraft:block.chain.break", w, 1.4F, 0.8F);
                HadeanFx.at("minecraft:item.shield.break", w, 0.8F, 0.9F);
                HadeanFx.sparks(w, 34, 0.4, rnd, 0x9FE0FF);
                HadeanFx.burst(w, 10, 0.3F, 0.15F, rnd, true);
                CineFx.shake(a, 40, 0.3F, 8);
            }
        }

        // ---- he rises
        if (t == b.stand) {
            CineFx.flash(0xFFD8A0, 0.55F, 0.05F);
            CineFx.shake(a, 50, 0.9F, 36);
            HadeanFx.flat("minecraft:entity.generic.explode", 0.6F, 0.55F);
            HadeanFx.flat("minecraft:entity.lightning_bolt.thunder", 0.3F, 0.6F);
            HadeanFx.burst(a.add(0, 0.2, 0), 70, 0.9F, 0.7F, rnd, false);
        }
        if (t == b.stand + 24) HadeanFx.at("minecraft:item.armor.equip_netherite", a.add(0, 1, 0), 1.4F, 0.6F);
        if (t == b.stand + 48) {
            HadeanFx.flat("minecraft:entity.blaze.shoot", 0.4F, 0.5F);
            CineFx.shake(a, 40, 0.3F, 12);
            HadeanFx.burst(a.add(0, 0.2, 0), 40, 0.8F, 0.5F, rnd, false);
        }
        if (t >= b.stand && t < b.end - 20) {
            // the fire of a burned legion rising off him
            for (int i = 0; i < 2; i++) {
                double ang = rnd.nextDouble() * Math.PI * 2, r = 0.3 + rnd.nextDouble() * 1.6;
                Ember.drift(a.add(Math.cos(ang) * r, 0.1 + rnd.nextDouble() * 1.6, Math.sin(ang) * r), new Vec3(0, 0.04 + rnd.nextDouble() * 0.06, 0),
                        rnd.nextFloat() < 0.25F ? "minecraft:lava" : "minecraft:flame", 44, 0.04F + rnd.nextFloat() * 0.04F, 0xFFFFFF, 1F);
            }
            if ((t - b.stand) % 24 == 0) HadeanFx.at("minecraft:block.fire.ambient", a.add(0, 1.5, 0), 1.0F, 0.5F);
        }
        if (t == b.fire + 4) {
            CineFx.shake(a, 40, 0.3F, 14);
            HadeanFx.flat("minecraft:entity.blaze.shoot", 0.4F, 0.4F);
            HadeanFx.burst(a.add(0, 0.2, 0), 40, 0.8F, 0.6F, rnd, false);
        }
        if (t == b.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.hadean.title"), Component.translatable("cine.groidcinematics.hadean.epithet"),
                    0xFFE0A0, 0xE8321A, 18, 70, 28));
            HadeanFx.flat("minecraft:block.bell.resonate", 0.4F, 0.4F);
            CineFx.shake(a, 40, 0.3F, 20);
        }
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        // the hall stays readable; it is the dark that closes in round the candle, and the red that opens it
        float far = Mth.lerp(ramp(time, 0, b.candle), 46F, 26F);
        far = Mth.lerp(ramp(time, b.souls - 20, b.souls + 20), far, 22F);
        far = Mth.lerp(ramp(time, b.stand - 10, b.stand + 40), far, 56F);
        float red = ramp(time, b.stand - 10, b.stand + 40);
        return new Fog(1F, far, Mth.lerp(red, 0.012F, 0.07F), Mth.lerp(red, 0.016F, 0.012F), Mth.lerp(red, 0.035F, 0.01F));
    }

    // ------------------------------------------------------------------ what burns

    @Override
    public void render(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        float time = c.time(partial);
        Vec3 a = c.anchor;
        Vec3 ch = chest(c, time);
        Vec3 hd = head(c, time);
        orbs(c);

        // the candle: wax, a pool, a blue flame that leans to him and goes out
        if (time < b.out + 50) {
            Vec3 base = candle(c);
            VertexConsumer wax = buffers.getBuffer(CineRenderTypes.additive(HadeanFx.WHITE));
            float waxA = 0.3F * (1F - 0.6F * ramp(time, b.out, b.out + 30));
            Draw.tube(wax, ps, cam, base, 0.33, 0.06, 0.052, 10, HadeanFx.col(0x8A9AB4, waxA), HadeanFx.col(0xB8C8E0, waxA), 1, 1, 0, 0);
            Draw.tube(wax, ps, cam, base, 0.04, 0.16, 0.1, 12, HadeanFx.col(0x6C7C96, waxA * 0.8F), HadeanFx.col(0x6C7C96, waxA * 0.8F), 1, 1, 0, 0);
            float lit = (1F - ramp(time, b.out - 2, b.out + 1));
            float lean = ramp(time, b.gutter, b.out);
            float flick = 0.78F + 0.22F * Mth.sin(time * 1.3F) * Mth.sin(time * 0.53F);
            float size = (0.26F - 0.14F * lean * (0.6F + 0.4F * Mth.sin(time * 1.9F))) * flick * lit;
            Vec3 tip = base.add(0, 0.4, 0).add(c.front.scale(-0.14 * lean));
            HadeanFx.flame(ps, buffers, cam, tip, size, BLUE, lit, time, 1);
            HadeanFx.flame(ps, buffers, cam, tip.add(0, -0.04, 0), size * 0.6F, PALE, 0.9F * lit, time, 2);
            float wick = ramp(time, b.out, b.out + 3) * (1F - ramp(time, b.out + 3, b.out + 50));
            HadeanFx.flame(ps, buffers, cam, base.add(0, 0.34, 0), 0.05F, EMBER, wick, time, 3);
            // its light on the floor
            VertexConsumer glow = buffers.getBuffer(CineRenderTypes.glow());
            Draw.ring(glow, ps, cam, base.add(0, 0.03, 0), 0.1, 2.6, 40, HadeanFx.col(BLUE, 0.22F * lit), 0);
        }

        // the souls: lights out of the dark, one after another, into his chest
        float pulse = 0;
        for (int i = 0; i < ORBS; i++) {
            Vec3 p = orbPos(c, i, time);
            if (time >= orbAt[i] && time < orbAt[i] + 16) pulse += 1F - (time - orbAt[i]) / 16F;
            if (p == null) continue;
            Vec3 back = orbPos(c, i, time - 4);
            float u = (time - (orbAt[i] - ORB_FLIGHT)) / ORB_FLIGHT;
            float a0 = Math.min(1F, u * 5F) * (1F - ramp(u, 0.92F, 1F));
            int rgb = HadeanFx.mix(PALE, 0xFF8A3A, ramp(time, b.gutter, b.out + 30));
            HadeanFx.orb(ps, buffers, cam, p, back != null ? back : p, 0.2F, rgb, a0, time);
        }

        // the chains
        for (int i = 0; i < CHAINS; i++) {
            if (time >= breaks(i)) continue;
            float taut = Mth.clamp(0.25F + 0.75F * ramp(time, b.oath, b.stand - 6), 0, 1);
            float seal = 0.6F + 0.35F * ramp(time, b.kept, b.kept + 24) - 0.3F * ramp(time, b.out, b.out + 8) * (1F - ramp(time, b.kept, b.kept + 24));
            float fade = ramp(time, 30, 80);
            HadeanFx.chain(ps, buffers, cam, staple(c, i), wrist(c, i, time), taut, Math.min(1F, seal) * fade, BLUE, time, i * 5);
        }

        // the clerk's seal, drawn round him in memory, burned out by the King's
        float seal = ramp(time, b.kept - 4, b.kept + 50) * (1F - ramp(time, b.stand - 8, b.stand + 8));
        HadeanFx.sigil(ps, buffers, cam, a, 2.5, seal, 0.8F, BLUE, time);
        float red = ramp(time, b.stand, b.stand + 30) * (1F - ramp(time, b.title + 40, b.end));
        HadeanFx.sigil(ps, buffers, cam, a, 3.6, red, 0.95F, RED, time);

        // the legion in him: a heat growing under the plates with every light that arrives, then his eyes
        float heart = ramp(time, b.souls + 40, b.stand) * (1F - 0.3F * ramp(time, b.stranger, b.stranger + 24));
        HadeanFx.flame(ps, buffers, cam, ch.add(c.front.scale(0.22)), 0.2F + 0.4F * heart + 0.1F * pulse, RED, 0.25F + 0.55F * heart + 0.15F * Math.min(1F, pulse), time, 5);
        float speak = 0;
        String[][] lines = {{"wake_candle", "" + b.wake}, {"wake_king", "" + b.king}, {"wake_stranger", "" + b.stranger}, {"wake_gate", "" + b.gate},
                {"wake_kept", "" + b.kept}, {"wake_oath", "" + b.oath}, {"wake_fire", "" + b.fire}};
        for (String[] l : lines) speak = Math.max(speak, VoiceBank.level("hadean", l[0], time - Integer.parseInt(l[1])));
        float eyes = ramp(time, b.wake + 8, b.wake + 18) * (0.7F - 0.4F * ramp(time, b.stranger, b.stranger + 24) + 0.55F * ramp(time, b.stand - 24, b.stand + 6));
        eyes = Math.max(0F, eyes + 0.3F * speak);
        for (int side = -1; side <= 1; side += 2) {
            Vec3 eye = hd.add(c.front.scale(0.27)).add(c.right.scale(0.11 * side)).add(0, -0.03, 0);
            HadeanFx.flame(ps, buffers, cam, eye, 0.06F + 0.06F * eyes, HadeanFx.mix(0xFF4A12, GOLD, 0.35F + 0.25F * Mth.sin(time * 0.2F)), Math.min(1F, eyes), time, 8 + side);
        }

        // the fire he wakes in
        float pk = ramp(time, b.stand, b.stand + 22) * (1F - ramp(time, b.fire + 30, b.title + 40));
        HadeanFx.pillar(ps, buffers, cam, a, 3 + 14 * smooth((time - b.stand) / 50.0), 1.6 + 0.4 * Mth.sin(time * 0.2F), 0.9F * pk, RED, time);
        HadeanFx.shockwave(ps, buffers, cam, a, time - b.stand, 22, 56, EMBER);
        HadeanFx.shockwave(ps, buffers, cam, a, time - (b.stand + 48), 28, 60, RED);
        HadeanFx.shockwave(ps, buffers, cam, a, time - (b.fire + 4), 20, 48, EMBER);

        // the nine nights
        if (time >= b.gate - 14 && time < b.kept + 30) nights(c, ps, buffers, cam, partial, time);
    }

    /** "I held the king's gate against the clerk's dead. Nine nights": the clerk's dead come in waves in pale blue, a red figure stands in the gate, nine fires light one by one. */
    private void nights(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial, float time) {
        float in = ramp(time, b.gate - 14, b.gate + 12) * (1F - ramp(time, b.kept - 4, b.kept + 28));
        if (in <= 0.01F) return;
        int span = (b.kept - b.gate) * 3 / 5;
        int L = span / 3;
        // nine fires on the floor in an arc behind the gate, lit one a night
        for (int i = 0; i < 9; i++) {
            double ang = Math.toRadians(-70 + 17.5 * i);
            Vec3 p = c.anchor.add(c.front.yRot((float) ang).scale(2.4)).add(0, 0.25, 0);
            float t0 = b.gate + i * span / 9F;
            HadeanFx.flame(ps, buffers, cam, p, 0.26F, RED, ramp(time, t0, t0 + 10) * in, time, 20 + i);
        }
        for (int i = -5; i <= 5; i++) {
            Vec3 p = c.at(4.3, i * 0.7, 0.3 + 0.2 * Mth.sin(time * 0.4F + i));
            HadeanFx.flame(ps, buffers, cam, p, 0.34F, EMBER, 0.6F * in, time, 40 + i);
        }
        Entity past = Ghost.actor("hadean_breathe:hadean_enforcer", "hd_past");
        if (past != null) Ghost.draw(past, c.at(4.0, 0, 0), c.yaw, 1.0F, 0x90FF5A20, ps, buffers, cam, partial, null, false, true);
        Entity dead = Ghost.actor("minecraft:wither_skeleton", "hd_dead");
        if (dead == null) return;
        int wave = (int) Mth.clamp((time - b.gate) / L, 0, 2);
        float k = Mth.clamp((time - b.gate - wave * L) / (float) L, 0F, 1F);
        for (int row = 0; row < 4; row++) {
            for (int colm = 0; colm < 5; colm++) {
                double f = 30 - 24 * k + row * 2.6;
                double r = (colm - 2) * 1.5 + 0.4 * Mth.sin(row * 1.7F + colm);
                float near = ramp((float) f, 4.6F, 7.5F);
                float far = 1F - ramp((float) f, 22F, 34F);
                float alpha = near * far * in * 0.9F;
                if (alpha < 0.03F) continue;
                int argb = ((int) (alpha * 255) << 24) | 0x6FC0FF;
                Ghost.draw(dead, c.at(f, r, 0), c.yaw + 180F, 1.0F, argb, ps, buffers, cam, partial, ent -> {
                    if (ent instanceof LivingEntity l) l.walkAnimation.update(0.7F, 0.5F);
                }, false, true);
            }
        }
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
        CineFx.fade(0F, 0.1F);
    }
}
