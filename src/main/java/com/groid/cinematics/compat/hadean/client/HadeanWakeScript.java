package com.groid.cinematics.compat.hadean.client;

import com.groid.cinematics.cinema.client.CineFx;
import com.groid.cinematics.cinema.client.CineHud;
import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.fx.CineRenderTypes;
import com.groid.cinematics.cinema.fx.Draw;
import com.groid.cinematics.cinema.fx.Ember;
import com.groid.cinematics.cinema.fx.Ghost;
import com.groid.cinematics.compat.hadean.HadeanBeats;
import com.groid.cinematics.cinema.perform.Track;
import com.groid.cinematics.cinema.scene.VoiceBank;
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

import static com.groid.cinematics.compat.hadean.client.HadeanFx.BLUE;
import static com.groid.cinematics.compat.hadean.client.HadeanFx.EMBER;
import static com.groid.cinematics.compat.hadean.client.HadeanFx.GOLD;
import static com.groid.cinematics.compat.hadean.client.HadeanFx.PALE;
import static com.groid.cinematics.compat.hadean.client.HadeanFx.RED;
import static com.groid.cinematics.compat.hadean.client.HadeanFx.ramp;
import static com.groid.cinematics.compat.hadean.client.HadeanFx.smooth;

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
    private final HadeanEchoFight fight = new HadeanEchoFight();
    /** Jaden's Nether Expansion is installed: the candle is the real Treacherous Candle block. */
    @Nullable private Boolean real;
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
        return c.at(Mth.lerp(k, 0.22F + 0.08F * lift, 0F), 0, Mth.lerp(k, 0.82F + 0.14F * lift, standing(c)));
    }

    /** How high his eyes are when he is on his feet (the entity's own). */
    private static float standing(SceneCtx c) {
        Entity e = c.subject();
        return e != null ? Math.max(1.78F, e.getEyeHeight()) : 1.78F;
    }

    private Vec3 chest(SceneCtx c, float time) {
        return c.at(0.1F * (1 - rise(time)), 0, Mth.lerp(rise(time), 0.55F, 1.3F));
    }

    private Vec3 candle(SceneCtx c) {
        return c.at(1.35, 0, 0);
    }

    private boolean real() {
        if (real == null) real = NetherExpCandle.state(true) != null;
        return real;
    }

    /** The tip of the main candle's flame. */
    private Vec3 flameAt(SceneCtx c) {
        return candle(c).add(0, real() ? 1.2 : 0.5, 0);
    }

    /** The Sanctum's other candles, in a ring round him: they light on "Chained in his Sanctum" and are snuffed as the chains break. */
    private static final int RING = 4;
    /** The real candle's own flame (a hot rose): the glow laid over it. */
    private static final int CANDLE = 0xFF4A66;

    private Vec3 ring(SceneCtx c, int i) {
        return c.anchor.add(c.front.yRot((float) -Math.toRadians(50 + 80 * i + (i >= 2 ? 20 : 0))).scale(3.2));
    }

    private int ringLit(int i) {
        return b.sanctum - 10 + i * 18;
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
        Vec3 flame = flameAt(c);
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
        if (t < b.kept) {
            // the nine nights: his echo in the gate (HadeanEchoFight films it)
            float u = Math.min(time - b.gate, HadeanEchoFight.LENGTH - 0.01F);
            return fight.shot(c, u, Math.min(t - b.gate, HadeanEchoFight.LENGTH - 1));
        }
        if (t < b.sanctum) {
            // "He kept me": one slow orbit of him in the chains, the blue light on his armour
            float k = (time - b.kept) / (float) (b.sanctum - b.kept);
            double ang = Math.toRadians(-62 + 120 * smooth(k));
            Vec3 at = c.anchor.add(c.front.yRot((float) -ang).scale(3.4)).add(0, 1.15, 0);
            return s(at, hd.add(0, -0.12, 0), 42, t == b.kept);
        }
        if (t < b.oath) {
            // "Chained in his Sanctum": out beyond the candles, rising, the ring of them lighting round him
            float k = smooth((time - b.sanctum) / (double) (b.oath - b.sanctum));
            return s(c.at(-5.6 + 1.2 * k, -1.6 + 0.8 * k, 0.55 + 1.5 * k), c.at(0.3, 0, 0.95), 54 - 6 * k, t == b.sanctum);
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
        if (t < b.challenge) {
            // round him, at the height of his chest: he is on his feet, his arms thrown out
            float k = (time - b.stand - 60) / (float) (b.challenge - b.stand - 60);
            double ang = Math.toRadians(-70 + 60 * smooth(k));
            Vec3 at = c.anchor.add(c.front.yRot((float) -ang).scale(5.6 - 0.8 * k)).add(0, 1.4, 0);
            return s(at, hd.add(0, -0.25, 0), 52, t == b.stand + 60);
        }
        if (t < b.fire) {
            // "Draw your weapon, stranger.": from the ground at his feet, looking up the length of him, the camera creeping in
            float k = (time - b.challenge) / (float) (b.fire - b.challenge);
            return s(c.at(5.2 - 2.3 * smooth(k), 0.5 - 0.35 * k, 0.1 + 0.05 * k), hd.add(c.front.scale(0.1)).add(0, -0.05 + 0.1 * k, 0), 66 - 22 * smooth(k), t == b.challenge);
        }
        if (t < b.fire + 46) {
            // his eyes, close: the fire comes up in them
            float k = (time - b.fire) / 46F;
            return s(c.at(5.0 - 0.6 * k, 0.1, standing(c) + 0.1F), hd, 27 - 6 * k, t == b.fire);
        }
        if (t < b.title) {
            // and the camera is thrown back and up: the fire stands round him, his legion behind
            float k = smooth((time - b.fire - 46) / (double) Math.max(1, b.title - b.fire - 46));
            return s(c.at(Mth.lerp(k, 3.2F, 7.0F), Mth.lerp(k, 0.2F, -1.2F), Mth.lerp(k, 1.4F, 2.0F)), c.at(-0.5, 0, Mth.lerp(k, 1.8F, 2.3F)), 58, t == b.fire + 46);
        }
        // his name: pulled right back and up, the whole ring of fire round him
        float k = smooth((time - b.title) / (double) (b.end - b.title));
        return s(c.at(Mth.lerp(k, 7.0F, 11F), Mth.lerp(k, -1.2F, 1.5F), Mth.lerp(k, 2.0F, 4.6F)), c.at(-2.0, 0, 2.2), 60, t == b.title);
    }

    @Override
    public boolean showSelf(SceneCtx c) {
        return false;
    }

    // ------------------------------------------------------------------ his body

    @Override
    public void act(SceneCtx c, HadeanEnforcerEntity e, HadeanPoseModel m, float time) {
        float cw = ramp(time, b.stand, b.stand + 14);
        float guard = ramp(time, b.challenge, b.challenge + 36);
        m.kneel(1F - cw);
        if (cw * (1F - guard) > 0.01F) m.clip(HadeanEnforcerEntityAnimation.SPAWN, clip.at(time), cw * (1F - guard));
        // "Draw your weapon": his sword up, his weight on his back foot, his head down and his eyes on you
        if (guard > 0.01F) {
            m.clip(HadeanEnforcerEntityAnimation.SWORD_BLOCK, 0.7F, guard);
            m.rot("head", 10F * guard, 0, 0);
            m.rot("body", 1.0F * Mth.sin(time * 0.14F) * guard, 0, 0);
        }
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
        Vec3 flame = flameAt(c);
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
        if (t == b.clerk) HadeanFx.line("wake_clerk");
        if (t == b.gate) HadeanFx.line("wake_siege");
        if (t == b.nights) HadeanFx.line("wake_nights");
        if (t == b.held) HadeanFx.line("wake_held");
        if (t == b.broke) HadeanFx.line("wake_broke");
        if (t == b.keptAt) {
            HadeanFx.line("wake_kept");
            HadeanFx.flat("minecraft:block.beacon.activate", 0.3F, 0.45F);
        }
        if (t == b.sanctum) HadeanFx.line("wake_sanctum");
        if (t == b.hold) HadeanFx.line("wake_hold");
        if (t == b.oath) HadeanFx.line("wake_oath");
        if (t == b.fireout) HadeanFx.line("wake_fireout");
        if (t == b.notout) HadeanFx.line("wake_notout");
        if (t == b.challenge) {
            HadeanFx.line("wake_challenge");
            HadeanFx.flat("minecraft:entity.warden.heartbeat", 0.8F, 0.5F);
            CineFx.shake(a, 40, 0.25F, 30);
        }
        if (t == b.fire) HadeanFx.line("wake_fire");

        // ---- the nine nights: his echo against the clerk's dead
        fight.tick(c, t - b.gate, rnd, ch);

        // ---- the Sanctum's candles light, one after another, and are snuffed when the chains go
        for (int i = 0; i < RING; i++) {
            Vec3 rp = ring(c, i).add(0, real() ? 1.2 : 0.6, 0);
            if (t == ringLit(i)) {
                HadeanFx.at("minecraft:block.beacon.activate", rp, 0.5F, 0.6F);
                HadeanFx.at("minecraft:entity.blaze.shoot", rp, 0.4F, 0.5F);
                HadeanFx.burst(rp.add(0, -0.4, 0), 14, 0.4F, 0.3F, rnd, true);
                CineFx.shake(a, 40, 0.12F, 8);
            }
            if (t >= ringLit(i) && t < b.stand && t % 5 == 0) {
                Ember.drift(rp, new Vec3((rnd.nextFloat() - 0.5) * 0.003, 0.015, (rnd.nextFloat() - 0.5) * 0.003), "minecraft:soul_fire_flame", 12, 0.03F, 0xFFFFFF, 0.8F);
            }
            if (t == b.stand + 4 + i * 3) {
                HadeanFx.at("minecraft:block.candle.extinguish", rp, 1.2F, 0.6F);
                HadeanFx.sparks(rp, 12, 0.2, rnd, 0x80D0FF);
                for (int k = 0; k < 4; k++) Ember.drift(rp, new Vec3((rnd.nextFloat() - 0.5) * 0.03, 0.04 + rnd.nextFloat() * 0.03, (rnd.nextFloat() - 0.5) * 0.03),
                        "minecraft:big_smoke_" + rnd.nextInt(12), 70, 0.14F, 0x303844, 0.5F);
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
            HadeanFx.flat("minecraft:entity.generic.explode", 0.9F, 0.45F);
            HadeanFx.flat("minecraft:entity.lightning_bolt.thunder", 0.6F, 0.5F);
            HadeanFx.burst(a.add(0, 0.2, 0), 70, 0.9F, 0.7F, rnd, false);
        }
        if (t == b.notout) {
            // "It has not gone out.": the hall answers him
            HadeanFx.flat("minecraft:entity.generic.explode", 0.9F, 0.35F);
            HadeanFx.flat("minecraft:entity.lightning_bolt.thunder", 0.8F, 0.45F);
            HadeanFx.flat("minecraft:entity.ravager.roar", 0.7F, 0.5F);
            CineFx.shake(a, 50, 0.7F, 30);
            HadeanFx.burst(a.add(0, 0.2, 0), 50, 0.9F, 0.7F, rnd, false);
        }
        if (t == b.challenge) {
            HadeanFx.flat("minecraft:entity.warden.sonic_boom", 0.6F, 0.5F);
            HadeanFx.flat("minecraft:item.armor.equip_netherite", 1.0F, 0.4F);
            CineFx.shake(a, 40, 0.5F, 20);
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
        if (t >= b.challenge && t < b.fire && (t - b.challenge) % 22 == 0) {
            // the ground shaking under his weight, ash and sparks off the floor
            CineFx.shake(a, 40, 0.12F, 10);
            HadeanFx.at("minecraft:block.chain.hit", a.add(0, 0.2, 0), 0.5F, 0.4F);
            HadeanFx.sparks(a.add(0, 0.05, 0), 6, 0.2, rnd, 0xFF8030);
        }
        if (t == b.fire + 4) {
            CineFx.shake(a, 40, 0.3F, 14);
            HadeanFx.flat("minecraft:entity.blaze.shoot", 0.4F, 0.4F);
            HadeanFx.burst(a.add(0, 0.2, 0), 40, 0.8F, 0.6F, rnd, false);
        }
        if (t == b.fire + 20) {
            HadeanFx.flat("minecraft:entity.generic.explode", 0.9F, 0.35F);
            HadeanFx.flat("minecraft:entity.lightning_bolt.thunder", 0.8F, 0.45F);
            HadeanFx.flat("minecraft:entity.ravager.roar", 0.8F, 0.45F);
            CineFx.flash(0xFF7A30, 0.5F, 0.05F);
            CineFx.shake(a, 60, 0.8F, 40);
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

        // the candle: the Sanctum's own Treacherous Candle (or, without Jaden's Nether Expansion, one drawn by hand), its blue flame leaning to him and going out
        if (time < b.out + 50) {
            Vec3 base = candle(c);
            boolean lit = time < b.out;
            boolean block = NetherExpCandle.draw(ps, buffers, cam, base, 0.8F, c.yaw, lit);
            if (!block) {
                VertexConsumer wax = buffers.getBuffer(CineRenderTypes.additive(HadeanFx.WHITE));
                float waxA = 0.3F * (1F - 0.6F * ramp(time, b.out, b.out + 30));
                Draw.tube(wax, ps, cam, base, 0.33, 0.06, 0.052, 10, HadeanFx.col(0x8A9AB4, waxA), HadeanFx.col(0xB8C8E0, waxA), 1, 1, 0, 0);
                Draw.tube(wax, ps, cam, base, 0.04, 0.16, 0.1, 12, HadeanFx.col(0x6C7C96, waxA * 0.8F), HadeanFx.col(0x6C7C96, waxA * 0.8F), 1, 1, 0, 0);
            }
            float on = (1F - ramp(time, b.out - 2, b.out + 1));
            float lean = ramp(time, b.gutter, b.out);
            float flick = 0.78F + 0.22F * Mth.sin(time * 1.3F) * Mth.sin(time * 0.53F);
            float size = (0.26F - 0.14F * lean * (0.6F + 0.4F * Mth.sin(time * 1.9F))) * flick * on;
            Vec3 tip = flameAt(c).add(c.front.scale(-0.14 * lean));
            // the real candle already burns; our flame is its glow, and the lean toward him
            float glowK = block ? 0.5F : 1F;
            int flameRgb = block ? CANDLE : BLUE;
            HadeanFx.flame(ps, buffers, cam, tip, size * (block ? 0.5F : 1F), flameRgb, on * glowK, time, 1);
            if (!block) HadeanFx.flame(ps, buffers, cam, tip.add(0, -0.04, 0), size * 0.6F, PALE, 0.9F * on, time, 2);
            float wick = ramp(time, b.out, b.out + 3) * (1F - ramp(time, b.out + 3, b.out + 50));
            HadeanFx.flame(ps, buffers, cam, tip.add(0, block ? -0.1 : -0.06, 0), 0.05F, EMBER, wick, time, 3);
            // its light on the floor
            VertexConsumer glow = buffers.getBuffer(CineRenderTypes.glow());
            Draw.ring(glow, ps, cam, base.add(0, 0.03, 0), 0.1, 2.6, 40, HadeanFx.col(BLUE, 0.22F * on), 0);
        }
        // the Sanctum's other candles, round him: the seal that holds a king, and a sword
        for (int i = 0; i < RING; i++) {
            int lit0 = ringLit(i);
            if (time < lit0 || time > b.stand + 4 + i * 3 + 24) continue;
            Vec3 base = ring(c, i);
            boolean on = time < b.stand + 4 + i * 3;
            boolean block = NetherExpCandle.draw(ps, buffers, cam, base, 0.8F, c.yaw + 90F * i, on);
            float grow = ramp(time, lit0, lit0 + 14);
            if (on) {
                Vec3 tip = base.add(0, block ? 1.2 : 0.5, 0);
                HadeanFx.flame(ps, buffers, cam, tip, (block ? 0.14F : 0.26F) * grow, block ? CANDLE : BLUE, 0.45F * grow, time, 30 + i);
                VertexConsumer glow = buffers.getBuffer(CineRenderTypes.glow());
                Draw.ring(glow, ps, cam, base.add(0, 0.03, 0), 0.1, 2.0, 32, HadeanFx.col(BLUE, 0.2F * grow), 0);
                // the seal: each candle holds him by a thread of blue light to the clerk's chains
                HadeanFx.chain(ps, buffers, cam, tip, ch.add(0, 0.1, 0), 0.9F, 0.55F * grow * (1F - ramp(time, b.stand - 6, b.stand + 2)), BLUE, time, 70 + i);
            }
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

        // the chains: four slung from the floor to his wrists, and the rest wound round him, torso and arms, tighter as he strains
        float fade = ramp(time, 30, 80);
        float wound = Math.min(1F, 0.6F + 0.35F * ramp(time, b.kept, b.kept + 24));
        for (int i = 0; i < CHAINS; i++) {
            float age = time - breaks(i);
            if (age > 24) continue;
            float taut = Mth.clamp(0.25F + 0.75F * ramp(time, b.oath, b.stand - 6), 0, 1);
            Vec3 w = wrist(c, i, time);
            HadeanChains.draw(ps, buffers, cam, HadeanChains.sag(staple(c, i), w, taut), 0.55F, Math.min(1F, wound) * fade, BLUE, time, age >= 0 ? age : -1F, w);
            // a loop of it round the wrist
            HadeanChains.draw(ps, buffers, cam, HadeanChains.ring(w, staple(c, i).subtract(w), 0.2, 1.3, i), 0.4F, Math.min(1F, wound) * fade, BLUE, time, age >= 0 ? age : -1F, w);
        }
        float burst = time - (b.stand - 2);
        if (burst < 26) {
            float strain = ramp(time, b.oath + 10, b.stand - 6);
            float tight = 1F - 0.05F * strain * (0.5F + 0.5F * Mth.sin(time * 1.4F));
            float reveal = ramp(time, b.kept, b.kept + 44);
            float al = Math.min(1F, wound) * fade;
            Vec3 base = c.at(0.0, 0, 0.36);
            float bu = burst >= 0 ? burst : -1F;
            // the torso: from the hips to the shoulders, two turns that become four once he is "kept"
            HadeanChains.draw(ps, buffers, cam, HadeanChains.wind(c, base, 0.62, 0.22, 0.5 * tight, 0.68 * tight, 2.5, 0.4, 0.5F + 0.5F * reveal), 0.62F, al, BLUE, time, bu, ch);
            // across the shoulders and down: the slings that hold his arms to his sides
            HadeanChains.draw(ps, buffers, cam, HadeanChains.wind(c, c.at(0.08, 0, 0.5), 0.5, 0.2, 0.55 * tight, 0.74 * tight, 1.0, 2.6, reveal), 0.55F, al, BLUE, time, bu, ch);
            // the thighs
            for (int side = -1; side <= 1; side += 2) {
                HadeanChains.draw(ps, buffers, cam, HadeanChains.wind(c, c.at(0.25, side * 0.3, 0.1), 0.34, 0.1, 0.27, 0.27, 1.2, side, reveal), 0.5F, al, BLUE, time, bu, ch);
            }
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
        String[][] lines = {{"wake_candle", "" + b.wake}, {"wake_king", "" + b.king}, {"wake_stranger", "" + b.stranger}, {"wake_clerk", "" + b.clerk},
                {"wake_siege", "" + b.gate}, {"wake_nights", "" + b.nights}, {"wake_held", "" + b.held}, {"wake_broke", "" + b.broke}, {"wake_kept", "" + b.keptAt},
                {"wake_sanctum", "" + b.sanctum}, {"wake_hold", "" + b.hold}, {"wake_oath", "" + b.oath}, {"wake_fireout", "" + b.fireout},
                {"wake_notout", "" + b.notout}, {"wake_challenge", "" + b.challenge}, {"wake_fire", "" + b.fire}};
        for (String[] l : lines) speak = Math.max(speak, VoiceBank.level("hadean", l[0], time - Integer.parseInt(l[1])));
        float eyes = ramp(time, b.wake + 8, b.wake + 18) * (0.7F - 0.4F * ramp(time, b.stranger, b.stranger + 24) + 0.55F * ramp(time, b.stand - 24, b.stand + 6));
        eyes = Math.max(0F, eyes + 0.3F * speak + 0.35F * ramp(time, b.challenge, b.fire + 10));
        for (int side = -1; side <= 1; side += 2) {
            Vec3 eye = hd.add(c.front.scale(0.27)).add(c.right.scale(0.11 * side)).add(0, -0.03, 0);
            HadeanFx.flame(ps, buffers, cam, eye, 0.06F + 0.06F * eyes + 0.1F * ramp(time, b.challenge, b.fire + 20), HadeanFx.mix(0xFF4A12, GOLD, 0.35F + 0.25F * Mth.sin(time * 0.2F)), Math.min(1F, eyes), time, 8 + side);
        }

        // the fire he wakes in
        float pk = ramp(time, b.stand, b.stand + 22) * (1F - 0.8F * ramp(time, b.stand + 50, b.challenge + 10)) * (1F - ramp(time, b.fire + 30, b.title + 40));
        HadeanFx.pillar(ps, buffers, cam, a, 3 + 14 * smooth((time - b.stand) / 50.0), 1.6 + 0.4 * Mth.sin(time * 0.2F), 0.9F * pk, RED, time);
        HadeanFx.shockwave(ps, buffers, cam, a, time - b.stand, 22, 56, EMBER);
        HadeanFx.shockwave(ps, buffers, cam, a, time - (b.stand + 48), 28, 60, RED);
        HadeanFx.shockwave(ps, buffers, cam, a, time - (b.fire + 4), 20, 48, EMBER);

        // the nine nights
        if (time >= b.gate - 14 && time < b.kept + 30) {
            gateFires(c, ps, buffers, cam, time);
            fight.render(c, ps, buffers, cam, partial, time - b.gate, 1F, ch);
        }
        legion(c, ps, buffers, cam, partial, time);
        // nine pillars of the King's fire round the arena, one for each night
        float nine = ramp(time, b.fire + 18, b.fire + 60) * (1F - ramp(time, b.release - 10, b.end));
        for (int i = 0; i < 9 && nine > 0.01F; i++) {
            Vec3 p = a.add(c.front.yRot((float) Math.toRadians(40 * i)).scale(11.0));
            float k = ramp(time, b.fire + 18 + i * 3, b.fire + 60 + i * 3);
            HadeanFx.pillar(ps, buffers, cam, p, 12 * smooth(k), 0.5, 0.45F * nine, RED, time + i * 7);
        }
    }

    /** His legion, the ones the souls came from, stood up behind him in rows at his challenge: red spectres of him, each with the sword up. */
    private void legion(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial, float time) {
        float lg = ramp(time, b.challenge + 10, b.fire + 30) * (1F - ramp(time, b.release - 10, b.end));
        if (lg <= 0.01F) return;
        Entity actor = Ghost.actor("hadean_breathe:hadean_enforcer", "hd_legion");
        if (actor == null) return;
        int n = 0;
        for (int row = 0; row < 3; row++) {
            int count = 5 + row;
            for (int j = 0; j < count; j++, n++) {
                double lat = (j - (count - 1) / 2.0) * 2.2;
                Vec3 p = c.at(-3.4 - 2.6 * row, lat, 0);
                // they rise one by one, the nearest first
                float up = ramp(time, b.challenge + 10 + n * 2.2F, b.challenge + 46 + n * 2.2F);
                float a = lg * up * (0.8F - 0.14F * row);
                if (a < 0.02F) continue;
                final float ph = n * 1.7F;
                HadeanStage.echo(actor, m -> {
                    m.kneel(1F - up);
                    m.clip(HadeanEnforcerEntityAnimation.SWORD_BLOCK, 0.7F, up);
                    m.rot("body", 1.2F * Mth.sin(time * 0.12F + ph) * up, 0, 0);
                });
                try {
                    Ghost.draw(actor, p, c.yaw, 1.0F, ((int) (Math.min(1F, a) * 255) << 24) | 0xFF5030, ps, buffers, cam, partial, null, false, false, 0F, true);
                } finally {
                    HadeanStage.endEcho();
                }
            }
        }
    }

    /** The king's gate: nine fires on the floor in an arc behind it, lit one a night, and the line of fire across it. */
    private void gateFires(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        float in = ramp(time, b.gate - 14, b.gate + 12) * (1F - ramp(time, b.kept - 4, b.kept + 28));
        if (in <= 0.01F) return;
        for (int i = 0; i < 9; i++) {
            double ang = Math.toRadians(-70 + 17.5 * i);
            Vec3 p = c.anchor.add(c.front.yRot((float) ang).scale(2.4)).add(0, 0.25, 0);
            float t0 = b.gate + i * HadeanEchoFight.LENGTH / 9F;
            HadeanFx.flame(ps, buffers, cam, p, 0.26F, RED, ramp(time, t0, t0 + 10) * in, time, 20 + i);
        }
        for (int i = -5; i <= 5; i++) {
            Vec3 p = c.at(4.3, i * 0.7, 0.3 + 0.2 * Mth.sin(time * 0.4F + i));
            HadeanFx.flame(ps, buffers, cam, p, 0.34F, EMBER, 0.6F * in, time, 40 + i);
        }
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
        CineFx.fade(0F, 0.1F);
    }
}
