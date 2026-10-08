package com.groid.cinematics.cataclysm.maledictus.client;

import com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.IABossMonsters.Maledictus.Maledictus_Entity;
import com.groid.cinematics.cataclysm.CataFx;
import com.groid.cinematics.cataclysm.maledictus.MaledictusBeats;
import com.groid.cinematics.client.CineFx;
import com.groid.cinematics.client.CineHud;
import com.groid.cinematics.client.CineScript;
import com.groid.cinematics.client.CineSound;
import com.groid.cinematics.client.SceneCtx;
import com.groid.cinematics.client.Shot;
import com.groid.cinematics.client.fx.Ember;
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
public final class MaledictusDeathScript implements CineScript {
    private static final String HELVAR = "ᚺᛖᛚᚹᚨᚱ";
    private final MaledictusBeats.Death b = new MaledictusBeats.Death();
    /** Where he lay (he is removed before the scene ends). */
    @Nullable private Vec3 lay;

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        int t = c.t();
        Maledictus_Entity m = c.subject() instanceof Maledictus_Entity e && !e.isRemoved() ? e : null;
        if (m != null) lay = m.position();
        Vec3 a = lay != null ? lay : c.anchor;
        Vec3 f = c.front, side = new Vec3(-f.z, 0, f.x);
        if (t < b.end1) {
            // a slow arc round him as he falls
            double k = smooth(t / (double) b.end1);
            return new Shot(a.add(f.yRot((float) Math.toRadians(35 - 55 * k)).scale(10 - 2.5 * k)).add(0, 2.8 - 1.6 * k, 0), a.add(0, 1.2, 0), 58, t <= 0).asFree();
        }
        if (t < b.title) {
            // low and close on him as he speaks, drawing back a little
            double k = (t - b.end1) / (double) (b.title - b.end1);
            return new Shot(a.add(f.scale(6.4 + 1.6 * k)).add(side.scale(1.8)).add(0, 1.0 + 0.5 * k, 0), a.add(0, 0.9, 0), 46 - 4 * (float) k, t == b.end1).asFree();
        }
        // craned up and away over the snow
        double k = smooth((t - b.title) / (double) (b.end - b.title));
        return new Shot(a.add(f.scale(8 + 10 * k)).add(side.scale(2 * k)).add(0, 3 + 14 * k, 0), a.add(0, 1, 0), 60, t == b.title).asFree();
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
            CataFx.flat("minecraft:block.bell.resonate", 0.6F, 0.5F);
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
