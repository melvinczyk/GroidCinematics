package com.groid.cinematics.cataclysm.ignis.client;

import com.groid.cinematics.cataclysm.CataFx;
import com.github.L_Ender.cataclysm.entity.AnimationMonster.BossMonsters.Ignis_Entity;
import com.groid.cinematics.cataclysm.ignis.IgnisBeats;
import com.groid.cinematics.client.CineFx;
import com.groid.cinematics.client.CineHud;
import com.groid.cinematics.client.CineScript;
import com.groid.cinematics.client.CineSound;
import com.groid.cinematics.client.SceneCtx;
import com.groid.cinematics.client.Shot;
import com.groid.cinematics.client.fx.Ember;
import com.groid.cinematics.scene.VoiceBank;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import static com.groid.cinematics.cataclysm.ignis.client.IgnisStage.ramp;
import static com.groid.cinematics.cataclysm.ignis.client.IgnisStage.rot;

/**
 * Soulfire, at two thirds of his health (his PHASE_2 held at its tick 20 until {@code release}).
 * <pre>
 *  0       a cut to him as he staggers
 *  20      his fire dies to embers, the arena goes dark round him, a heartbeat; the camera creeps in on his visor
 *  dimmed  "You think my fire has dimmed?"   a cold blue spark at his heart
 *  behold  "Behold. The flame of every soul I have claimed!"   his arms open, souls stream in off the walls, circling
 *  release his own burst (9 ticks on), blue: a flash, the floor ring, the camera hauled back in a dolly zoom; SOULFIRE
 * </pre>
 */
public final class IgnisSoulfireScript implements CineScript, IgnisStage.Acting {
    private final IgnisBeats.Soulfire b = new IgnisBeats.Soulfire();
    /** His burst, in scene ticks (his animation's tick 29). */
    private final int burst = b.release + (29 - IgnisBeats.Soulfire.HOLD);

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        int t = c.t();
        Ignis_Entity e = c.subject() instanceof Ignis_Entity i ? i : null;
        if (e == null) return null;
        Vec3 f = IgnisFx.facing(e, c);
        Vec3 side = new Vec3(-f.z, 0, f.x);
        Vec3 base = e.position();
        Vec3 heart = IgnisStage.heartOr(e), head = IgnisStage.headOr(e);
        if (t < 20) return new Shot(base.add(f.scale(8)).add(side.scale(3.5)).add(0, 2.4, 0), heart, 58, t <= 0);
        if (t < b.dimmed) {
            double k = IgnisFx.smooth((t - 20) / (double) (b.dimmed - 20));
            return new Shot(base.add(f.scale(7 - 2.5 * k)).add(side.scale(2.5 - 1.5 * k)).add(0, 2.6, 0), heart.lerp(head, k), 54, false);
        }
        if (t < b.behold) {
            // his visor in the dark, then down to the spark at his heart
            if (t < b.dimmed + 40) return new Shot(head.add(f.scale(2.9)).add(side.scale(0.4)).add(0, -0.2, 0), head, 34, t == b.dimmed);
            return new Shot(heart.add(f.scale(3.4)).add(side.scale(-0.8)).add(0, 0.1, 0), heart, 38, t == b.dimmed + 40);
        }
        if (t < b.release + 6) {
            // low, circling as the souls pour in
            double k = (t - b.behold) / (double) (b.release + 6 - b.behold);
            Vec3 d = f.yRot((float) Math.toRadians(-40 + 90 * k));
            return new Shot(base.add(d.scale(10)).add(0, 1.4 + 1.2 * k, 0), heart.add(0, 0.6, 0), 62, t == b.behold);
        }
        if (t < burst + 22) {
            // the dolly zoom: hauled back as the lens closes, he stays the same size and the world falls away round him
            double k = IgnisFx.smooth((t - (b.release + 6)) / (double) (burst + 22 - b.release - 6));
            double dist = 5 + 11 * k;
            float fov = (float) Math.toDegrees(2 * Math.atan(5 * Math.tan(Math.toRadians(36)) / dist));
            return new Shot(heart.add(f.scale(dist)).add(0, 0.4, 0), heart, fov, t == b.release + 6);
        }
        double k = IgnisFx.smooth((t - burst - 22) / (double) Math.max(1, b.end - burst - 22));
        return new Shot(base.add(f.scale(13 - 2 * k)).add(side.scale(-4)).add(0, 1.2, 0), head.add(0, -0.8, 0), 52, t == burst + 22);
    }

    @Override
    public void act(SceneCtx c, Ignis_Entity e, IgnisPoseModel m, float time) {
        float sag = ramp(time, 20, 50) * (1F - ramp(time, b.behold - 6, b.behold + 14));
        rot(m, "upperbody", sag, 12, 0, 0);
        rot(m, "head", sag, 18, 0, 0);
        rot(m, "right_arm_joint", sag, 0, 0, 6);
        rot(m, "left_arm_joint", sag, 0, 0, -6);
        // arms opened to the souls, his face lifted to them
        float open = ramp(time, b.behold, b.behold + 20) * (1F - ramp(time, b.release - 4, b.release + 4));
        rot(m, "right_arm_joint", open, -30, 0, 38);
        rot(m, "left_arm_joint", open, -30, 0, -38);
        rot(m, "upperbody", open, -12, 0, 0);
        rot(m, "head", open, -20, 0, 0);
    }

    @Override
    public IgnisStage.Look look(SceneCtx c, Ignis_Entity e, float time) {
        float out = ramp(time, 20, 52) * (1F - ramp(time, burst - 1, burst + 3));
        float flicker = 0.08F * Mth.sin(time * 1.9F) * Mth.sin(time * 0.7F);
        float dim = 1F - 0.86F * out + flicker * out;
        float spark = ramp(time, b.dimmed + 30, b.dimmed + 46) * (0.25F + 0.75F * ramp(time, b.behold, burst)) * (1F - ramp(time, burst, burst + 6));
        float eyes = out > 0.5F ? 0.18F + 0.5F * speaking(time) : 0;
        int eyeColor = time < burst ? 0xFF5020 : 0x60F0FF;
        return new IgnisStage.Look(0, dim, out * 0.6F, eyes, eyeColor, spark * 1.1F, 0x55E8FF, 0);
    }

    private float speaking(float time) {
        return Math.max(VoiceBank.level(IgnisBeats.BANK, "soul_dimmed", time - b.dimmed), VoiceBank.level(IgnisBeats.BANK, "soul_behold", time - b.behold));
    }

    @Override
    public void tick(SceneCtx c, int t) {
        Ignis_Entity e = c.subject() instanceof Ignis_Entity i ? i : null;
        if (e == null) return;
        // on this side too, his animation held where the server holds it
        if (t < b.release && e.getAnimation() == Ignis_Entity.PHASE_2) e.setAnimationTick(b.animTick(t));
        RandomSource rnd = c.random(t);
        Vec3 heart = IgnisStage.heartOr(e), head = IgnisStage.headOr(e);
        CineFx.vignette(t >= 20 && t < burst ? 0.7F : 0.15F);
        if (t == 0) CataFx.at("cataclysm:ignis_hurt", head, 3, 0.7F);
        if (t == 22) {
            CataFx.at("minecraft:block.fire.extinguish", heart, 3, 0.5F);
            CataFx.flat("minecraft:block.beacon.deactivate", 1.2F, 0.6F);
        }
        if (t > 30 && t < burst && (t - 30) % 20 == 0) CataFx.flat("minecraft:entity.warden.heartbeat", 1.4F, 0.7F + 0.25F * (t / (float) burst));
        // what is left of his fire: smoke off his armour
        if (t > 22 && t < burst && t % 3 == 0) {
            Ember.drift(heart.add((rnd.nextFloat() - 0.5) * 2, (rnd.nextFloat() - 0.5) * 2, (rnd.nextFloat() - 0.5) * 2), new Vec3(0, 0.05, 0),
                    "minecraft:big_smoke_" + rnd.nextInt(12), 40, 0.8F, 0x302828, 0.5F);
        }
        if (t == b.dimmed) CineSound.line(IgnisBeats.BANK, "soul_dimmed", head, IgnisIntroScript.NAME, IgnisIntroScript.NAME_COLOR);
        if (t == b.dimmed + 32) {
            CataFx.at("minecraft:block.respawn_anchor.charge", heart, 2, 1.4F);
            CataFx.at("minecraft:particle.soul_escape", heart, 3, 0.7F);
        }
        if (t == b.behold) CineSound.line(IgnisBeats.BANK, "soul_behold", head, IgnisIntroScript.NAME, 0x6FE6FF);
        if (t >= b.behold && t < burst) {
            // souls off the walls, wound in to his heart
            float k = (t - b.behold) / (float) (burst - b.behold);
            int n = 2 + (int) (k * 6);
            for (int i = 0; i < n; i++) {
                double ang = rnd.nextDouble() * Math.PI * 2, r = 14 + rnd.nextDouble() * 18;
                Vec3 p = heart.add(Math.cos(ang) * r, -1 + rnd.nextDouble() * 6, Math.sin(ang) * r);
                Ember.converge(p, heart, rnd.nextFloat() < 0.6F ? "minecraft:soul_" + rnd.nextInt(11) : "minecraft:soul_fire_flame",
                        30 + rnd.nextInt(20), 0.35F + rnd.nextFloat() * 0.3F, 0xFFFFFF, 1);
            }
            if ((t - b.behold) % 12 == 0) CataFx.at("minecraft:particle.soul_escape", heart, 3, 0.5F + rnd.nextFloat() * 0.5F);
            if ((t - b.behold) % 25 == 0) CataFx.at("minecraft:entity.vex.charge", heart, 1.5F, 0.5F);
        }
        if (t == burst) {
            CineFx.flash(0xB8F8FF, 0.95F, 0.05F);
            CineFx.shake(heart, 40, 1.2F, 30);
            CataFx.flat("cataclysm:flame_burst", 1.6F, 0.7F);
            CataFx.flat("minecraft:entity.generic.explode", 1.3F, 0.6F);
            CataFx.flat("minecraft:block.respawn_anchor.set_spawn", 1.2F, 0.6F);
            IgnisFx.burst(heart, 80, 1.0F, 0.6F, rnd, true);
            // the dead of his halls answer: pillars of soul fire round him
            for (int i = 0; i < 12; i++) {
                double ang = Math.PI * 2 * i / 12 + rnd.nextDouble() * 0.3, r = 7 + rnd.nextDouble() * 9;
                CataFx.strike(e.position().add(Math.cos(ang) * r, 0, Math.sin(ang) * r), 3.2F, 60, 6, i % 4, true);
            }
        }
        if (t == burst + 10) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.ignis.soulfire"),
                    Component.translatable("cine.groidcinematics.ignis.soulfire.sub"), 0xC8FFFF, 0x2FA8FF, 10, 36, 18, 3.4F));
        }
    }

    @Override
    public void render(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        Ignis_Entity e = c.subject() instanceof Ignis_Entity i ? i : null;
        if (e == null) return;
        float time = c.time(partial);
        IgnisFx.drawShockwave(e.position(), time - burst, 26, 30, 1, ps, buffers, cam);
        // a column of soul fire through him for a moment after the burst
        float pa = ramp(time, burst, burst + 2) * (1F - ramp(time, burst + 6, burst + 26));
        IgnisFx.drawPillar(e.position(), 30 * ramp(time, burst, burst + 5), 2.0, pa, 1, time, ps, buffers, cam);
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        float dark = ramp(time, 20, 50) * (1F - ramp(time, burst, burst + 6));
        float teal = ramp(time, burst, burst + 4) * (1F - ramp(time, burst + 30, b.end));
        if (dark > teal) return new Fog(dark * 0.9F, 18, 0.02F, 0.02F, 0.035F);
        return new Fog(teal * 0.6F, 40, 0.10F, 0.45F, 0.55F);
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
    }
}
