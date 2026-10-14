package com.groid.cinematics.bfb.helvar.client;

import com.groid.cinematics.bfb.helvar.HelvarBeats;
import com.groid.cinematics.client.CineFx;
import com.groid.cinematics.client.CineHud;
import com.groid.cinematics.client.CineScript;
import com.groid.cinematics.client.CineSound;
import com.groid.cinematics.client.SceneCtx;
import com.groid.cinematics.client.Shot;
import com.groid.cinematics.client.fx.CineRenderTypes;
import com.groid.cinematics.client.fx.Draw;
import com.groid.cinematics.client.fx.Ember;
import com.groid.cinematics.client.fx.Ghost;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.unusual.block_factorys_bosses.entity.boss.knight.UnderworldKnightEntity;
import org.jetbrains.annotations.Nullable;

import static com.groid.cinematics.bfb.helvar.client.HelvarFx.ramp;
import static com.groid.cinematics.bfb.helvar.client.HelvarFx.smooth;

/**
 * His death, twice (beats and the story: {@link HelvarBeats.Death}; the plan: docs/HELVAR_ENDGAME.md).
 * <pre>
 *  the Echo rises ({@code fin} false)
 *  fall     his own last fall, held; the candles go out one by one, from him back towards the door
 *  felt     his visor, the light in it failing. "So. This is what they felt."
 *  teacher  wider, alone in the dark. "Master Azazel... you swore the door would hold."
 *  sink     his body goes down into the floor, coming apart in souls that sink with it
 *  dark     black; the floor where he was cracks red
 *  rise     from far below, Azazel, a spectre of his own voice: "Rise."
 *  shake    the ground shakes, harder and harder; the cracks run out across the hall
 *  erupt    souls burst up out of the floor in streams
 *  ball     they gather into a great turning ball over his place
 *  burst    it bursts: Helvar stands in it, blue, a spirit
 *  speak    "Nothing that comes to me ever leaves. Not even me."  HELVAR, The Echo
 *
 *  Entered ({@code fin} true)
 *  fall     the Echo goes down on his knee; the candles gutter
 *  rage     his head thrown back: "No... This was supposed to be MY kingdom!"
 *  ledger   head down, quiet: "I wrote every name in that book... and not one of them was ever mine."
 *  crack    light breaks out through him
 *  burst    he bursts into souls that go everywhere
 *  vision   white, then the Overworld at dawn: the villagers his host took walk home
 *  vision2  the Charred Knights and the Kept kneel, fall, and their souls go up into the sky
 *  back     the dark hall, empty
 *  azazel   Azazel's face over the place he died. "What a fool." "He held my gate... and called it his kingdom." Gone.
 *  title    HELVAR, Entered; he dies (his drops) on the release
 * </pre>
 */
public final class HelvarDeathScript implements CineScript, HelvarStage.Acting {
    static final Component AZAZEL = Component.translatable("cine.groidcinematics.helvar.speaker.azazel");
    /** The Echo's solidity: he is a spirit now. */
    static final float SPECTRAL = 0.6F;
    private static final int DAWN = 0xFFE7C2, SOUL = 0x7FE8FF;
    /** What falls in the vision: his Charred and his Kept (our own bodies; skipped without their mod). */
    private static final String[] FALLEN = {"groidcinematics:charred_knight", "groidcinematics:kept_legionary", "groidcinematics:charred_knight",
            "groidcinematics:kept_archer", "groidcinematics:kept_legionary"};

    private final HelvarBeats.Death b;
    private final boolean fin;
    private final HelvarFx.Candles candles = new HelvarFx.Candles();
    private boolean started;

    /** {@code fin}: the Echo's own death; else the first, which ends with him standing again. */
    public HelvarDeathScript(boolean fin) {
        this.fin = fin;
        this.b = new HelvarBeats.Death(fin);
    }

    private Vec3 eyes(SceneCtx c) {
        return c.subject() instanceof UnderworldKnightEntity h ? HelvarStage.eyes(h) : c.anchor.add(0, 2.5, 0);
    }

    private Vec3 chest(SceneCtx c) {
        return c.subject() instanceof UnderworldKnightEntity h ? HelvarStage.chest(h) : c.anchor.add(0, 2, 0);
    }

    /** The ball the souls gather into, over his place. */
    private Vec3 ballAt(SceneCtx c) {
        return c.anchor.add(0, 3.2, 0);
    }

    /** Azazel's face, high over the place his student died. */
    private Vec3 faceAt(SceneCtx c) {
        return c.anchor.add(0, 9.5, 0).add(c.front.scale(-2));
    }

    private Vec3 fallenAt(SceneCtx c, int i) {
        return c.anchor.add(c.front.scale(5 + (i % 2) * 2.5)).add(c.right.scale(-5 + i * 2.5));
    }

    /** The villagers walking home along the road, one after another. */
    private Vec3 villagerAt(SceneCtx c, int i, float time) {
        float walk = (time - b.vision) * 0.06F - i * 1.6F;
        return c.anchor.add(c.front.scale(5 + i * 0.4)).add(c.right.scale(-8 + walk));
    }

    // ================================================================ camera (never under the floor: every eye is 1.6+ up)

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        return fin ? shotFinal(c) : shotEcho(c);
    }

    private Shot shotEcho(SceneCtx c) {
        int t = c.t();
        Vec3 a = c.anchor;
        if (t < b.felt) {
            float k = smooth(t / (float) b.felt);
            return new Shot(c.at(12 - 3 * k, 3, 3.2), a.add(0, 2.4, 0), 56, 0, t == 0);
        }
        if (t < b.teacher) {
            Vec3 e = eyes(c);
            float k = (t - b.felt) / (float) (b.teacher - b.felt);
            return new Shot(e.add(c.front.scale(2.8 - 0.3 * k)).add(0, -0.4, 0), e, 36, 0, t == b.felt);
        }
        if (t < b.sink) {
            float k = smooth((t - b.teacher) / (float) (b.sink - b.teacher));
            return new Shot(c.at(9 + 3 * k, -5, 5 + 3 * k), a.add(0, 2, 0), 60, 0, t == b.teacher);
        }
        if (t < b.rise) {
            // above him, looking down as the floor takes him
            float k = smooth((t - b.sink) / (float) (b.rise - b.sink));
            return new Shot(c.at(7 + 2 * k, 2.5, 6 + k), a.add(0, 0.8 - 0.6 * k, 0), 58, 0, t == b.sink);
        }
        if (t < b.erupt) {
            // the voice from below, the floor shaking: high and wide over the cracks
            float k = smooth((t - b.rise) / (float) (b.erupt - b.rise));
            return new Shot(c.at(11 + 2 * k, -3, 7.5 - 2 * k), a.add(0, 0.2 + 1.5 * k, 0), 62, 0, t == b.rise);
        }
        if (t < b.burst) {
            // the souls up out of the floor and into the ball: wide, the camera lifting with them
            float k = smooth((t - b.erupt) / (float) (b.burst - b.erupt));
            return new Shot(c.at(14 - 2 * k, 2, 2.5 + 1.5 * k), ballAt(c).add(0, -1 + k, 0), 66, 0, t == b.erupt);
        }
        if (t < b.speak) {
            // the burst: low under him (but above the floor), the whole of him standing in it
            float k = smooth((t - b.burst) / (float) (b.speak - b.burst));
            return new Shot(c.at(9 - k, 1.8, 1.8), eyes(c).add(0, 0.4 - 0.4 * k, 0), 66 - 4 * k, (float) (2 * (1 - k)), t == b.burst);
        }
        // his last words, then the title: a slow push in on the visor
        float k = smooth((t - b.speak) / (float) Math.max(1, b.end - b.speak));
        Vec3 e = eyes(c);
        return new Shot(e.add(c.front.scale(6 - 2.5 * k)).add(c.right.scale(1.2)).add(0, -0.2, 0), e, 48 - 8 * k, 0, t == b.speak);
    }

    private Shot shotFinal(SceneCtx c) {
        int t = c.t();
        Vec3 a = c.anchor;
        if (t < b.rage) {
            float k = smooth(t / (float) b.rage);
            return new Shot(c.at(12 - 3 * k, 3, 3), a.add(0, 2.2, 0), 58, 0, t == 0);
        }
        if (t < b.ledger) {
            // his face thrown up at the dark
            Vec3 e = eyes(c);
            float k = (t - b.rage) / (float) (b.ledger - b.rage);
            return new Shot(e.add(c.front.scale(3.6 - 0.6 * k)).add(c.right.scale(-0.8)).add(0, -0.9, 0), e.add(0, 0.3, 0), 42, 0, t == b.rage);
        }
        if (t < b.crack) {
            float k = smooth((t - b.ledger) / (float) (b.crack - b.ledger));
            return new Shot(c.at(6 + k, 2.2, 2.2), chest(c), 44, 0, t == b.ledger);
        }
        if (t < b.vision) {
            float k = smooth((t - b.crack) / (float) (b.vision - b.crack));
            return new Shot(c.at(10 + 3 * k, -1.5, 2.6 + k), a.add(0, 2.2, 0), 60, 0, t == b.crack);
        }
        if (t < b.vision2) {
            // the Overworld at dawn: the villagers walking home, wide and slow
            float k = smooth((t - b.vision) / (float) (b.vision2 - b.vision));
            return new Shot(c.at(-2 + 2 * k, -11, 2.4), a.add(c.front.scale(5)).add(0, 1.2, 0), 60, 0, t == b.vision).asFree();
        }
        if (t < b.back) {
            // the Charred and the Kept: they fall, and the camera tilts up after their souls
            float k = smooth((t - b.vision2) / (float) (b.back - b.vision2));
            Vec3 m = a.add(c.front.scale(6));
            return new Shot(c.at(-1, 7, 2), m.add(0, 1 + 9 * smooth(ramp(t, b.vision2 + 50, b.back)), 0), 64 + 6 * k, 0, t == b.vision2).asFree();
        }
        if (t < b.azazel) {
            float k = smooth((t - b.back) / (float) (b.azazel - b.back));
            return new Shot(c.at(12 - k, 2, 2.2), a.add(0, 1.5, 0), 60, 0, t == b.back);
        }
        // up at the face in the dark over his place
        float k = smooth((t - b.azazel) / (float) Math.max(1, b.end - b.azazel));
        return new Shot(c.at(11 - 2 * k, 1.2, 2.2), a.lerp(faceAt(c), 0.6 + 0.35 * k), 62 - 8 * k, 0, t == b.azazel);
    }

    // ================================================================ his body

    @Override
    public HelvarAnims.Frame frame(SceneCtx c, UnderworldKnightEntity e, float time) {
        float len = HelvarAnims.length("revenge_to_death");
        if (!fin && time >= b.burst) {
            // standing in the burst, a spirit
            float idle = HelvarAnims.length("animation.idle1");
            HelvarAnims.Frame f = HelvarAnims.Frame.of("animation.idle1", idle > 0 ? ((time - b.burst) / 20F) % idle : 0);
            f.add("g_present", 0, ramp(time, b.speak, b.speak + 14) * (1 - ramp(time, b.title + 10, b.title + 30)));
            f.breathe(time, 1.3F);
            return f;
        }
        HelvarAnims.Frame f = HelvarAnims.Frame.of("revenge_to_death", Math.min(len, time / 20F));
        if (fin) {
            // his head thrown back in the rage, then down
            float up = smooth(ramp(time, b.rage - 6, b.rage + 8)) * (1 - smooth(ramp(time, b.ledger - 10, b.ledger + 10)));
            float down = smooth(ramp(time, b.ledger - 6, b.ledger + 14));
            float shake = up * Mth.sin(time * 1.9F) * 2.5F;
            f.turn("head", -38 * up + 18 * down, shake, 0).turn("chest", -12 * up + 6 * down, 0, shake * 0.5F);
            float crack = ramp(time, b.crack, b.burst);
            f.turn("chest", crack * 3 * Mth.sin(time * 3.1F), 0, crack * 2 * Mth.sin(time * 2.7F));
        } else {
            float lift = smooth(ramp(time, b.teacher - 10, b.teacher + 20)) * (1 - ramp(time, b.sink, b.sink + 20));
            f.turn("head", -20 * lift, 0, 0).turn("chest", -6 * lift, 0, 0);
        }
        return f;
    }

    @Override
    public float alpha(SceneCtx c, float time) {
        if (fin) return SPECTRAL * (1 - ramp(time, b.burst - 2, b.burst + 3));
        // he goes down into the floor and is gone; he stands again in the burst, a spirit
        if (time < b.burst) return 1 - ramp(time, b.sink + 10, b.sink + 46);
        return SPECTRAL * ramp(time, b.burst - 1, b.burst + 4);
    }

    @Override
    public float sink(SceneCtx c, float time) {
        if (fin || time >= b.burst) return 0;
        return 3.2F * smooth(ramp(time, b.sink, b.sink + 46));
    }

    @Override
    public boolean spirit(SceneCtx c, float time) {
        return fin || time >= b.burst - 1;
    }

    @Override
    public float glow(SceneCtx c, float time) {
        return fin ? ramp(time, b.crack, b.burst) : 0;
    }

    // ================================================================ sound, particles, words

    @Override
    public void tick(SceneCtx c, int t) {
        if (Minecraft.getInstance().level == null) return;
        Vec3 a = c.anchor;
        RandomSource rnd = c.random(t);
        if (!started) {
            started = true;
            candles.find(c);
            BlockPos at = BlockPos.containing(a);
            candles.flames.sort((x, y) -> Double.compare(x.pos().distSqr(at), y.pos().distSqr(at)));
        }
        CineFx.vignette(0.6F);
        // the candles go out, from him back to the door
        int n = candles.flames.size();
        int dark = fin ? b.rage : b.sink;
        for (int i = 0; i < n; i++) {
            if (t == 10 + (int) ((dark - 20) * i / (float) Math.max(1, n))) {
                var f = candles.flames.get(i);
                candles.put(f, false);
                Ember.drift(Vec3.atCenterOf(f.pos()), new Vec3(0, 0.04, 0), "minecraft:big_smoke_" + rnd.nextInt(12), 30, 0.25F, 0x707C88, 0.5F);
                if (i % 3 == 0) CineSound.at("minecraft:block.candle.extinguish", Vec3.atCenterOf(f.pos()), 1.5F, 0.7F);
            }
        }
        if (fin) tickFinal(c, t, a, rnd);
        else tickEcho(c, t, a, rnd);
        if (t == b.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.helvar.title"),
                    Component.translatable(fin ? "cine.groidcinematics.helvar.death.sub" : "cine.groidcinematics.helvar.echo.sub"), 0xBFEFFF, 0x2A5A8A, 16, 50, 26));
            CineSound.flat("minecraft:block.bell.use", 0.7F, 0.4F);
        }
        if (t == b.release + 20) candles.restore();
    }

    private void tickEcho(SceneCtx c, int t, Vec3 a, RandomSource rnd) {
        if (t == b.felt) CineSound.line(HelvarBeats.BANK, "felt", eyes(c), HelvarIntroScript.NAME, HelvarIntroScript.NAME_COLOR);
        if (t == b.teacher) CineSound.line(HelvarBeats.BANK, "master", eyes(c), HelvarIntroScript.NAME, HelvarIntroScript.NAME_COLOR);
        // the floor takes him: souls going down with him
        if (t >= b.sink && t < b.dark && c.subject() instanceof UnderworldKnightEntity h) {
            for (int i = 0; i < 6; i++) {
                Vec3 p = HelvarStage.chest(h).add((rnd.nextFloat() - 0.5) * 2.2, (rnd.nextFloat() - 0.5) * 3.5, (rnd.nextFloat() - 0.5) * 2.2);
                Ember.drift(p, new Vec3(0, -0.06 - rnd.nextFloat() * 0.05, 0), "minecraft:soul_" + rnd.nextInt(11), 34, 0.35F, 0xFFFFFF, 1);
            }
            if (t % 10 == 0) CineSound.at("minecraft:particle.soul_escape", a, 2F, 0.4F);
        }
        if (t == b.sink) CineSound.flat("minecraft:block.sculk.charge", 1.0F, 0.4F);
        if (t == b.dark) {
            CineSound.flat("minecraft:ambient.soul_sand_valley.mood", 1.0F, 0.4F);
            CineSound.flat("minecraft:block.beacon.deactivate", 1.0F, 0.4F);
        }
        if (t == b.rise) {
            CineSound.line("azazel", "h_rise", a.add(0, -2, 0), AZAZEL, 0xFF4A3A);
            CineFx.tint(0x400000, 0.18F);
        }
        // the ground answers: a rumble building to the eruption
        if (t >= b.shake && t < b.burst) {
            float k = ramp(t, b.shake, b.erupt);
            if ((t - b.shake) % 10 == 0) CineFx.shake(a, 40, 0.25F + 0.9F * k, 12);
            if ((t - b.shake) % 16 == 0) CineSound.flat("minecraft:entity.warden.dig", 0.6F + 0.4F * k, 0.5F);
            if (t < b.erupt && rnd.nextInt(3) == 0)
                Ember.drift(a.add((rnd.nextFloat() - 0.5) * 9, 0.1, (rnd.nextFloat() - 0.5) * 9), new Vec3(0, 0.05, 0), "minecraft:big_smoke_" + rnd.nextInt(12), 26, 0.3F, 0x6A5050, 0.5F);
        }
        if (t == b.shake) CineFx.tint(0x400000, 0.08F);
        if (t == b.erupt) {
            CineFx.tint(0x1060FF, 0.12F);
            CineSound.flat("minecraft:particle.soul_escape", 1.6F, 0.4F);
            CineSound.flat("minecraft:block.respawn_anchor.charge", 1.0F, 0.45F);
        }
        // the souls come up out of the floor and gather into the ball
        if (t >= b.erupt && t < b.burst) {
            float k = ramp(t, b.erupt, b.burst);
            Vec3 ball = ballAt(c);
            for (int i = 0; i < 6 + (int) (14 * k); i++) {
                double ang = rnd.nextDouble() * Math.PI * 2, r = 3 + rnd.nextDouble() * 12;
                Vec3 p = a.add(Math.cos(ang) * r, 0.1, Math.sin(ang) * r);
                Ember.converge(p, ball, rnd.nextFloat() < 0.5F ? "minecraft:soul_fire_flame" : "minecraft:soul_" + rnd.nextInt(11),
                        24 + rnd.nextInt(14), 0.3F + rnd.nextFloat() * 0.25F, 0xFFFFFF, 1);
            }
            float rad = 0.6F + 2.4F * smooth(ramp(t, b.ball, b.burst));
            if (t >= b.ball) for (int i = 0; i < 4; i++)
                Ember.spiral(ball.add((rnd.nextFloat() - 0.5) * rad, (rnd.nextFloat() - 0.5) * rad, (rnd.nextFloat() - 0.5) * rad), ball, 0.5, 0,
                        "minecraft:soul_" + rnd.nextInt(11), 18, 0.35F, 0xFFFFFF, 1);
            if ((t - b.erupt) % 12 == 0) CineSound.at("minecraft:particle.soul_escape", ball, 1.5F, 0.4F + 0.6F * k);
            if (t == b.ball) CineSound.flat("minecraft:block.beacon.ambient", 1.0F, 0.5F);
            if (t == b.burst - 30) CineSound.flat("minecraft:block.portal.trigger", 0.5F, 0.6F);
        }
        if (t == b.burst) {
            CineFx.flash(0xD8FCFF, 1.0F, 0.04F);
            CineFx.shake(a, 40, 1.6F, 36);
            CineFx.tint(0x3070FF, 0.1F);
            CineSound.flat("minecraft:entity.generic.explode", 1.2F, 0.5F);
            CineSound.flat("minecraft:entity.warden.sonic_boom", 0.6F, 0.5F);
            CineSound.flat("minecraft:block.respawn_anchor.set_spawn", 1.2F, 0.5F);
            Vec3 ball = ballAt(c);
            for (int i = 0; i < 140; i++) {
                Vec3 d = new Vec3(rnd.nextDouble() - 0.5, rnd.nextDouble() - 0.4, rnd.nextDouble() - 0.5).normalize().scale(0.35 + rnd.nextDouble() * 0.6);
                Ember.drift(ball, d, rnd.nextFloat() < 0.5F ? "minecraft:soul_fire_flame" : "minecraft:soul_" + rnd.nextInt(11), 30 + rnd.nextInt(16), 0.4F, 0xFFFFFF, 1);
            }
        }
        if (t == b.burst + 20) CineFx.tint(0x3070FF, 0.06F);
        if (t == b.speak) CineSound.line(HelvarBeats.BANK, "x_rise", eyes(c), HelvarIntroScript.NAME, HelvarIntroScript.NAME_COLOR);
        // the spirit: souls going up off him
        if (t > b.burst && t % 2 == 0 && c.subject() instanceof UnderworldKnightEntity h) {
            Vec3 p = HelvarStage.chest(h).add((rnd.nextFloat() - 0.5) * 2, (rnd.nextFloat() - 0.5) * 3, (rnd.nextFloat() - 0.5) * 2);
            Ember.drift(p, new Vec3(0, 0.06, 0), "minecraft:soul_" + rnd.nextInt(11), 30, 0.3F, 0xFFFFFF, 0.9F);
        }
        if (t == b.release) CineFx.tint(0, 0);
    }

    private void tickFinal(SceneCtx c, int t, Vec3 a, RandomSource rnd) {
        if (t == b.rage) CineSound.line(HelvarBeats.BANK, "x_kingdom", eyes(c), HelvarIntroScript.NAME, HelvarIntroScript.NAME_COLOR);
        if (t == b.rage + 26) {
            // MY kingdom: the shout shakes the hall
            CineFx.shake(a, 30, 0.9F, 18);
            CineFx.flash(0xFF3020, 0.35F, 0.08F);
        }
        if (t == b.ledger) CineSound.line(HelvarBeats.BANK, "x_ledger", eyes(c), HelvarIntroScript.NAME, HelvarIntroScript.NAME_COLOR);
        // light breaks out through him
        if (t >= b.crack && t < b.burst && c.subject() instanceof UnderworldKnightEntity h) {
            float k = ramp(t, b.crack, b.burst);
            for (int i = 0; i < 2 + (int) (8 * k); i++) {
                Vec3 p = HelvarStage.chest(h).add((rnd.nextFloat() - 0.5) * 1.8, (rnd.nextFloat() - 0.5) * 2.8, (rnd.nextFloat() - 0.5) * 1.8);
                Ember.drift(p, new Vec3((rnd.nextFloat() - 0.5) * 0.1, 0.05, (rnd.nextFloat() - 0.5) * 0.1), "minecraft:soul_fire_flame", 16, 0.3F, 0xFFFFFF, 1);
            }
            if ((t - b.crack) % 8 == 0) CineSound.flat("minecraft:block.amethyst_block.break", 0.6F + 0.4F * k, 0.5F + 0.3F * k);
            if ((t - b.crack) % 10 == 0) CineFx.shake(a, 20, 0.2F + 0.5F * k, 10);
        }
        if (t == b.burst) {
            CineFx.flash(0xE8FCFF, 1.0F, 0.03F);
            CineFx.shake(a, 40, 1.8F, 40);
            CineSound.flat("minecraft:entity.generic.explode", 1.3F, 0.5F);
            CineSound.flat("minecraft:entity.warden.sonic_boom", 0.7F, 0.45F);
            CineSound.flat("minecraft:particle.soul_escape", 1.8F, 0.4F);
            Vec3 ch = chest(c);
            // everywhere: out across the hall, up into the dark
            for (int i = 0; i < 260; i++) {
                Vec3 d = new Vec3(rnd.nextDouble() - 0.5, rnd.nextDouble() - 0.25, rnd.nextDouble() - 0.5).normalize().scale(0.3 + rnd.nextDouble() * 0.9);
                Ember.drift(ch, d, rnd.nextFloat() < 0.4F ? "minecraft:soul_fire_flame" : "minecraft:soul_" + rnd.nextInt(11), 36 + rnd.nextInt(30), 0.45F, 0xFFFFFF, 1);
            }
        }
        if (t > b.burst && t < b.vision && t % 3 == 0) CineSound.at("minecraft:particle.soul_escape", a.add(0, 3, 0), 1.2F, 0.6F);
        // ---- the vision
        if (t == b.vision - 14) CineFx.flash(0xFFF6E6, 1.0F, 0.02F);
        if (t == b.vision) {
            CineFx.tint(DAWN, 0.14F);
            CineSound.flat("minecraft:block.amethyst_block.chime", 0.6F, 0.6F);
            CineSound.flat("minecraft:block.bell.resonate", 0.4F, 0.8F);
        }
        if (t > b.vision && t < b.back) {
            CineFx.vignette(0.35F);
            for (int i = 0; i < 4; i++) {
                Entity e = Ghost.actor("minecraft:villager", "hv_villager" + i);
                if (e instanceof LivingEntity l) l.walkAnimation.update(0.55F, 0.4F);
            }
            if (t % 60 == 0) CineSound.flat("minecraft:block.amethyst_block.chime", 0.4F, 0.5F + rnd.nextFloat() * 0.4F);
            // motes in the dawn
            if (rnd.nextInt(2) == 0) Ember.drift(a.add(c.front.scale(5)).add((rnd.nextFloat() - 0.5) * 16, rnd.nextFloat() * 4, (rnd.nextFloat() - 0.5) * 16),
                    new Vec3(0, 0.01, 0), "minecraft:glow", 60, 0.15F, DAWN, 0.7F);
        }
        // their souls go up
        for (int i = 0; i < FALLEN.length; i++) {
            int fall = b.vision2 + 16 + i * 14;
            if (t == fall + 18) CineSound.at("minecraft:entity.generic.big_fall", fallenAt(c, i), 0.8F, 0.6F);
            if (t >= fall + 20 && t < fall + 80 && t % 2 == 0) {
                Vec3 p = fallenAt(c, i).add((rnd.nextFloat() - 0.5) * 0.6, 0.6 + rnd.nextFloat(), (rnd.nextFloat() - 0.5) * 0.6);
                Ember.drift(p, new Vec3(0, 0.18 + rnd.nextFloat() * 0.08, 0), "minecraft:soul_" + rnd.nextInt(11), 50, 0.4F, 0xFFFFFF, 1);
            }
            if (t == fall + 22) CineSound.at("minecraft:particle.soul_escape", fallenAt(c, i), 1.2F, 0.9F);
        }
        if (t == b.back) {
            CineFx.flash(0x000000, 1.0F, 0.05F);
            CineFx.tint(0, 0);
        }
        // ---- his teacher
        if (t == b.azazel) {
            CineSound.flat("minecraft:block.beacon.deactivate", 0.8F, 0.35F);
            CineSound.at("netherman:breath_azazel", faceAt(c), 2F, 0.5F);
            CineFx.tint(0x400000, 0.12F);
        }
        if (t == b.fool) CineSound.line("azazel", "h_fool", faceAt(c), AZAZEL, 0xFF4A3A);
        if (t == b.gate) CineSound.line("azazel", "h_gate", faceAt(c), AZAZEL, 0xFF4A3A);
        if (t == b.gone) {
            CineFx.tint(0, 0);
            CineSound.flat("minecraft:block.fire.extinguish", 0.8F, 0.4F);
        }
    }

    // ================================================================ drawn

    @Override
    public void render(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        float time = c.time(partial);
        Vec3 a = c.anchor;
        if (!fin) renderEcho(c, pose, buffers, cam, time, a);
        else renderFinal(c, pose, buffers, cam, partial, time, a);
    }

    private void renderEcho(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time, Vec3 a) {
        // the floor under him cracks red where the voice comes up, running out across the hall as the ground shakes
        float red = ramp(time, b.dark, b.rise + 10) * (1 - ramp(time, b.erupt + 20, b.burst));
        if (red > 0) {
            var g = buffers.getBuffer(CineRenderTypes.glow());
            RandomSource r = c.random(5);
            float reach = 1 + 2.2F * smooth(ramp(time, b.shake, b.erupt));
            for (int i = 0; i < 18; i++) {
                double ang = r.nextDouble() * Math.PI * 2;
                Vec3 p = a.add(0, 0.07, 0);
                for (int s = 0; s < 8; s++) {
                    ang += (r.nextDouble() - 0.5) * 0.9;
                    double len = (0.6 + r.nextDouble() * 1.2) * reach * smooth(ramp(time, b.dark + s * 4, b.rise + 10 + s * 4));
                    Vec3 q = p.add(Math.cos(ang) * len, 0, Math.sin(ang) * len);
                    Draw.strip(g, pose, cam, p, q, 0.2 - s * 0.02, Draw.argb(0.9F * red, 1F, 0.25F, 0.1F), Draw.argb(0, 0.5F, 0, 0));
                    p = q;
                }
            }
            buffers.endBatch(CineRenderTypes.glow());
            HelvarFx.light(pose, buffers, cam, a.add(0, 0.4, 0), 4.5F * red * reach, HelvarFx.argbA(0xFF2010, 0.4F * red * (0.8F + 0.2F * Mth.sin(time * 0.4F))), HelvarFx.GLOW, 0);
            buffers.endBatch();
        }
        // the ball of souls
        float ball = ramp(time, b.erupt + 6, b.ball + 10) * (1 - ramp(time, b.burst, b.burst + 3));
        if (ball > 0) {
            Vec3 at = ballAt(c);
            float grow = smooth(ramp(time, b.erupt, b.burst));
            float pulse = 0.85F + 0.15F * Mth.sin(time * (0.4F + 0.6F * grow));
            HelvarFx.light(pose, buffers, cam, at, (1.2F + 4.2F * grow) * pulse, HelvarFx.argbA(SOUL, 0.55F * ball), HelvarFx.GLOW, 0);
            HelvarFx.light(pose, buffers, cam, at, (0.6F + 2.4F * grow) * pulse, HelvarFx.argbA(0xE8FCFF, 0.7F * ball), HelvarFx.FLARE, time * 0.02F);
            for (int i = 0; i < 16; i++) {
                double an = time * (0.05 + 0.01 * (i % 4)) + i * Math.PI * 2 / 16;
                double tilt = (i % 4) * 0.8;
                double rr = 0.8 + 2.2 * grow;
                Vec3 p = at.add(Math.cos(an) * rr, Math.sin(an) * Math.sin(tilt) * rr, Math.sin(an) * Math.cos(tilt) * rr);
                HelvarFx.light(pose, buffers, cam, p, 0.35F + 0.25F * grow, HelvarFx.argbA(SOUL, 0.8F * ball), HelvarFx.GLOW, 0);
            }
            buffers.endBatch();
        }
        shockwave(pose, buffers, cam, a, time - b.burst);
        // the spirit: a cold light round him
        float spirit = ramp(time, b.burst, b.burst + 10);
        if (spirit > 0) {
            HelvarFx.light(pose, buffers, cam, chest(c), 5.5F, HelvarFx.argbA(0x3FA8FF, 0.14F * spirit), HelvarFx.GLOW, 0);
            buffers.endBatch();
        }
    }

    private void renderFinal(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial, float time, Vec3 a) {
        // light breaking out of him, then the burst
        float crack = ramp(time, b.crack, b.burst) * (1 - ramp(time, b.burst, b.burst + 4));
        if (crack > 0) {
            Vec3 ch = chest(c);
            var g = buffers.getBuffer(CineRenderTypes.glow());
            RandomSource r = c.random(9);
            for (int i = 0; i < 10; i++) {
                Vec3 d = new Vec3(r.nextDouble() - 0.5, r.nextDouble() - 0.5, r.nextDouble() - 0.5).normalize();
                Draw.strip(g, pose, cam, ch, ch.add(d.scale((0.8 + r.nextDouble() * 1.8) * crack)), 0.12 * crack, Draw.argb(0.9F * crack, 0.8F, 0.97F, 1F), Draw.argb(0, 0.3F, 0.7F, 1F));
            }
            buffers.endBatch(CineRenderTypes.glow());
            HelvarFx.light(pose, buffers, cam, ch, 1 + 3 * crack, HelvarFx.argbA(0xE8FCFF, 0.6F * crack), HelvarFx.FLARE, time * 0.03F);
            buffers.endBatch();
        }
        shockwave(pose, buffers, cam, a, time - b.burst);
        // ---- the Overworld at dawn
        float vis = ramp(time, b.vision - 4, b.vision + 6) * (1 - ramp(time, b.back - 4, b.back));
        if (vis > 0.01F) {
            // the sun low over the road
            HelvarFx.light(pose, buffers, cam, a.add(c.front.scale(40)).add(c.right.scale(14)).add(0, 9, 0), 16F, HelvarFx.argbA(DAWN, 0.5F * vis), HelvarFx.GLOW, 0);
            float walkYaw = (float) Math.toDegrees(Math.atan2(-c.right.x, c.right.z));
            for (int i = 0; i < 4; i++) {
                Entity e = Ghost.actor("minecraft:villager", "hv_villager" + i);
                if (e == null) continue;
                float in = ramp(time, b.vision + i * 10, b.vision + 20 + i * 10);
                Ghost.draw(e, villagerAt(c, i, time), walkYaw, 1F, HelvarFx.argbA(DAWN, 0.9F * vis * in), pose, buffers, cam, partial, null, false, true, 0F, true);
            }
            float faceYaw = (float) Math.toDegrees(Math.atan2(c.front.x, -c.front.z));
            for (int i = 0; i < FALLEN.length; i++) {
                Entity e = Ghost.actor(FALLEN[i], "hv_fallen" + i);
                if (e == null) continue;
                int fall = b.vision2 + 16 + i * 14;
                float in = ramp(time, b.vision2 - 30, b.vision2);
                float down = smooth(ramp(time, fall, fall + 20));
                float gone = 1 - ramp(time, fall + 40, fall + 70);
                Ghost.draw(e, fallenAt(c, i), faceYaw, 1F, HelvarFx.argbA(0xFFF1DC, 0.85F * vis * in * gone), pose, buffers, cam, partial,
                        en -> en.tickCount = 2000, false, true, -85F * down, true);
                // its soul, a light going up to the sky
                float soul = ramp(time, fall + 18, fall + 30) * (1 - ramp(time, fall + 70, fall + 110));
                if (soul > 0) {
                    Vec3 base = fallenAt(c, i).add(0, 0.6, 0);
                    float up = smooth(ramp(time, fall + 20, fall + 90));
                    HelvarFx.light(pose, buffers, cam, base.add(0, 14 * up, 0), 0.9F, HelvarFx.argbA(0xFFFFFF, 0.9F * soul * vis), HelvarFx.FLARE, time * 0.02F);
                    var g = buffers.getBuffer(CineRenderTypes.glow());
                    Draw.strip(g, pose, cam, base.add(0, 14 * up - 3, 0), base.add(0, 14 * up, 0), 0.25, Draw.argb(0.8F * soul * vis, 1F, 0.98F, 0.9F), Draw.argb(0, 1F, 0.9F, 0.7F));
                    buffers.endBatch(CineRenderTypes.glow());
                }
            }
            buffers.endBatch();
        }
        // ---- his teacher's face
        float face = ramp(time, b.azazel, b.azazel + 30) * (1 - ramp(time, b.gone - 14, b.gone + 6));
        if (face > 0.01F) {
            Entity e = Ghost.actor("netherman:azazel", "hv_azazel_face");
            if (e != null) {
                float yaw = (float) Math.toDegrees(Math.atan2(c.front.x, -c.front.z)) + 180F;
                float scale = 1.6F;
                Vec3 feet = faceAt(c).add(0, -2.94 * scale, 0);
                Ghost.draw(e, feet, yaw, scale, HelvarFx.argbA(0xFF6A5A, 0.6F * face), pose, buffers, cam, partial, null, true, true, 0F, true);
            }
            HelvarFx.light(pose, buffers, cam, faceAt(c), 6F, HelvarFx.argbA(0xFF2010, 0.2F * face), HelvarFx.GLOW, 0);
            buffers.endBatch();
        }
    }

    private static void shockwave(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 a, float age) {
        if (age <= 0 || age >= 44) return;
        var g = buffers.getBuffer(CineRenderTypes.glow());
        for (int w = 0; w < 2; w++) {
            float aw = age - w * 10;
            if (aw <= 0 || aw >= 34) continue;
            double rr = 2 + aw * (1.7 - 0.4 * w);
            float al = (1 - aw / 34F) * (w == 0 ? 1F : 0.6F);
            Draw.ring(g, pose, cam, a.add(0, 0.1, 0), rr, rr + 1.8, 72, Draw.argb(0.9F * al, 0.6F, 0.95F, 1F), Draw.argb(0, 0.2F, 0.5F, 1F));
        }
        buffers.endBatch(CineRenderTypes.glow());
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        if (fin) {
            // the dark of the hall; a bright dawn mist in the vision (it hides the hall: the Overworld, somewhere else)
            float vis = ramp(time, b.vision - 4, b.vision + 2) * (1 - ramp(time, b.back - 2, b.back));
            if (vis > 0.5F) return new Fog(1F, 14, 0.93F, 0.86F, 0.74F);
            float k = ramp(time, 10, b.rage) * (1 - ramp(time, b.title + 20, b.end));
            return new Fog(k, 24, 0.02F, 0.01F, 0.02F);
        }
        float k = ramp(time, 10, b.sink) * (1 - ramp(time, b.title + 20, b.end));
        float red = ramp(time, b.rise - 10, b.rise + 10) * (1 - ramp(time, b.erupt, b.burst));
        float blue = ramp(time, b.burst, b.burst + 10);
        return new Fog(k, 26 - 8 * ramp(time, b.teacher, b.dark) + 6 * blue, Mth.lerp(red, 0.01F, 0.12F), Mth.lerp(blue, 0.01F, 0.03F), Mth.lerp(red, 0.05F, 0.01F) + 0.06F * blue);
    }

    @Override
    public void end(SceneCtx c) {
        candles.restore();
        CineFx.vignette(0);
        CineFx.tint(0, 0);
    }
}
