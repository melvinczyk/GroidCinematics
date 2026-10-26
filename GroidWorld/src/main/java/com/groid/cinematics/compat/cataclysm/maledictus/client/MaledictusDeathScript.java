package com.groid.cinematics.compat.cataclysm.maledictus.client;

import com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.IABossMonsters.Maledictus.Maledictus_Entity;
import com.groid.cinematics.compat.cataclysm.CataFx;
import com.groid.cinematics.compat.cataclysm.maledictus.MaledictusBeats;
import com.groid.cine.client.CineFx;
import com.groid.cine.client.CineHud;
import com.groid.cine.client.CineScript;
import com.groid.cine.client.CineSound;
import com.groid.cine.client.SceneCtx;
import com.groid.cine.client.Shot;
import com.groid.cine.fx.Ember;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * His end: the long cold done. He falls (his own death animation, held on the ground); "Brother... I kept my oath to you."
 * and "I only wish... I remembered my name."; the one name he kept, HELVAR in runes over him, breaks into sparks and goes
 * out; the frost takes him.
 */
public final class MaledictusDeathScript implements CineScript, MaledictusStage.Acting {
    private static final String HELVAR = "ᚺᛖᛚᚹᚨᚱ";
    private final MaledictusBeats.Death b = new MaledictusBeats.Death();
    private final com.groid.cine.perform.Performance perf = MaledictusActing.death(b);
    /** Where he lay (he is removed before the scene ends). */
    @Nullable private Vec3 lay;

    @Override
    public void act(SceneCtx c, Maledictus_Entity e, MaledictusPoseModel m, float time) {
        m.perform(perf, time);
    }

    /** The way he faced when the scene first saw him. */
    @Nullable private Vec3 facing;

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        int t = c.t();
        Maledictus_Entity m = c.subject() instanceof Maledictus_Entity e && !e.isRemoved() ? e : null;
        if (m != null) lay = m.position();
        // his own front, as he stood when it began: framed from the scene's front, a death that faced elsewhere was shot through his wings
        if (m != null && facing == null) facing = Vec3.directionFromRotation(0, m.yBodyRot);
        Vec3 a = lay != null ? lay : c.anchor;
        Vec3 f = facing != null ? facing : c.front, side = new Vec3(-f.z, 0, f.x);
        int pause = b.end1 + 24;
        // the blow: low and close from his side, swinging round to the front as he reels
        if (t < 24) {
            double k = smooth(t / 24.0);
            Vec3 eye = a.add(f.yRot((float) Math.toRadians(75 - 40 * k)).scale(5.0)).add(0, 1.0 + 0.3 * k, 0);
            return new Shot(eye, a.add(0, 1.6, 0), 52, (float) (3 * (1 - k)), t <= 0).asFree();
        }
        // he sinks to a knee and says it: in from the front, slowly
        if (t < pause) {
            double k = (t - 24) / (double) (pause - 24);
            Vec3 eye = a.add(f.scale(4.6 - 1.9 * k)).add(side.scale(0.7)).add(0, 1.1, 0);
            return new Shot(eye, a.add(0, 1.35, 0), (float) (40 - 8 * k), 0, t == 24).asFree();
        }
        // "...I kept my oath to you": wide and low from his side, the empty hall in front of him
        if (t < b.end2) {
            double k = (t - pause) / (double) (b.end2 - pause);
            Vec3 eye = a.add(side.scale(-4.4 + 0.5 * k)).add(f.scale(1.6)).add(0, 0.6, 0);
            return new Shot(eye, a.add(f.scale(0.8)).add(0, 1.3, 0), 46, 0, t == pause).asFree();
        }
        // "I only wish... I remembered my name": his face, closer
        if (t < b.title) {
            double k = smooth((t - b.end2) / (double) (b.title - b.end2));
            Vec3 eye = a.add(f.scale(3.1 - 1.0 * k)).add(side.scale(0.3)).add(0, 1.25, 0);
            return new Shot(eye, a.add(0, 1.3 - 0.1 * k, 0), 30, 0, t == b.end2).asFree();
        }
        // the name goes out of him and he falls: high and round from the front, craning up
        if (t < b.release) {
            double k = smooth((t - b.title) / (double) (b.release - b.title));
            Vec3 eye = a.add(f.yRot((float) Math.toRadians(40 - 30 * k)).scale(4.6 + 2 * k)).add(0, 2.0 + 2.2 * k, 0);
            return new Shot(eye, a.add(0, 0.7, 0), 52, 0, t == b.title).asFree();
        }
        // craned up and away over the snow
        double k = smooth((t - b.release) / (double) (b.end - b.release));
        return new Shot(a.add(f.scale(7 + 9 * k)).add(side.scale(2 * k)).add(0, 4.2 + 12 * k, 0), a.add(0, 0.6, 0), 60, t == b.release).asFree();
    }

    @Override
    public void tick(SceneCtx c, int t) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        RandomSource rnd = c.random(t);
        Vec3 a = lay != null ? lay : c.anchor;
        CineFx.vignette(t < b.title ? 0.5F : 0.25F);
        for (int i = 0; i < 3; i++) {
            double ang = rnd.nextDouble() * Math.PI * 2, r = 1 + rnd.nextDouble() * 14;
            CataFx.particle(ParticleTypes.SNOWFLAKE, a.add(Math.cos(ang) * r, 0.5 + rnd.nextDouble() * 8, Math.sin(ang) * r), new Vec3(0.1 + rnd.nextDouble() * 0.08, -0.05 - rnd.nextDouble() * 0.05, 0.03));
        }
        if (t % 44 == 0) CataFx.flat("minecraft:item.elytra.flying", 0.7F, 0.5F);
        if (t == 0) {
            CineFx.shake(a, 50, 0.9F, 24);
            CataFx.at("cataclysm:maledictus_hurt", a.add(0, 2, 0), 3, 0.8F);
        }
        // he lets go and the halberd and the body fall
        if (t == b.title + 14) {
            CineFx.shake(a, 50, 0.7F, 16);
            CataFx.at("minecraft:entity.iron_golem.death", a.add(0, 0.5, 0), 3F, 0.5F);
            CataFx.shards(net.minecraft.world.level.block.Blocks.SNOW_BLOCK.defaultBlockState(), a.add(0, 0.2, 0), 60, 0.4, rnd);
        }
        // the flame going out of him: spectral fire drifting up off him, thinner and thinner
        if (t > 20 && t < b.title + 20 && t % 2 == 0) {
            CataFx.phantomFlame(a.add((rnd.nextDouble() - 0.5) * 2.4, 0.3 + rnd.nextDouble() * 1.2, (rnd.nextDouble() - 0.5) * 2.4), new Vec3(0, 0.03 + rnd.nextDouble() * 0.03, 0));
        }
        if (t == b.end1) CineSound.line(MaledictusBeats.BANK, "mal_end1", a.add(0, 1.5, 0), MaledictusRiseScript.NAME, MaledictusRiseScript.COLOR);
        if (t == b.end2) CineSound.line(MaledictusBeats.BANK, "mal_end2", a.add(0, 1.5, 0), MaledictusRiseScript.NAME, MaledictusRiseScript.COLOR);
        if (t == b.end2 + 8) CataFx.flat("minecraft:block.beacon.power_select", 0.8F, 0.45F);
        if (t == b.title) {
            // the one name he kept breaks into sparks
            Vec3 at = a.add(0, 3.2, 0);
            for (int i = 0; i < 70; i++) {
                Vec3 v = new Vec3(rnd.nextGaussian() * 0.06, 0.02 + rnd.nextDouble() * 0.06, rnd.nextGaussian() * 0.06);
                CataFx.particle(ParticleTypes.END_ROD, at.add((rnd.nextDouble() - 0.5) * 2.6, (rnd.nextDouble() - 0.5) * 0.6, (rnd.nextDouble() - 0.5) * 0.4), v);
            }
            CataFx.flat("minecraft:block.glass.break", 0.9F, 0.5F);
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.maledictus.death"), Component.empty(), 0xE6F6FF, 0x4AA8FF, 18, 56, 30, 3.8F));
            CineSound.sting();
        }
        if (t == b.release) {
            // the frost takes him: snow and spirit rising
            CataFx.flat("minecraft:entity.generic.extinguish_fire", 0.6F, 0.5F);
            CataFx.shards(net.minecraft.world.level.block.Blocks.BLUE_ICE.defaultBlockState(), a.add(0, 1, 0), 60, 0.35, rnd);
            for (int i = 0; i < 80; i++) {
                Ember.drift(a.add((rnd.nextDouble() - 0.5) * 2.6, rnd.nextDouble() * 2, (rnd.nextDouble() - 0.5) * 2.6), new Vec3(0, 0.05 + rnd.nextDouble() * 0.08, 0),
                        "minecraft:soul_" + rnd.nextInt(8), 50 + rnd.nextInt(40), 0.25F, 0xBFE6FF, 0.9F);
            }
        }
    }

    @Override
    public void render(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        float time = c.time(partial);
        if (time < b.end2 - 20 || time > b.title) return;
        float alpha = ramp(time, b.end2 - 20, b.end2 + 6) * (1F - ramp(time, b.title - 8, b.title));
        if (alpha <= 0.01F) return;
        Vec3 a = lay != null ? lay : c.anchor, at = a.add(0, 2.6, 0);
        RuneText.draw(pose, buffers, cam, c, at, HELVAR, 0.08F, 0xFFB090, alpha * (0.75F + 0.25F * Mth.sin(time * 0.6F)));
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        float k = ramp(time, 0, 40) * (1F - ramp(time, b.release, b.end)) * 0.8F;
        return new Fog(k, 34, 0.52F, 0.62F, 0.74F);
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
    }

    private static float ramp(float t, float a, float z) {
        float k = Mth.clamp((t - a) / (z - a), 0F, 1F);
        return k * k * (3 - 2 * k);
    }

    private static double smooth(double k) {
        k = Mth.clamp(k, 0, 1);
        return k * k * (3 - 2 * k);
    }
}
