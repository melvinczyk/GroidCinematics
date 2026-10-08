package com.groid.cinematics.eeeab.immortal.client;

import com.eeeab.eeeabsmobs.sever.entity.mob.immortal.EntityImmortalBoss;
import com.groid.cinematics.GroidCinematics;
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
import com.groid.cinematics.eeeab.immortal.ImmortalBeats;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * The Immortal, the Builders' Great Ward of the Overworld: <b>the Ward Wakes</b>, <b>the Land Held</b> (stage two) and
 * <b>the Land Taken</b> (death). See {@link ImmortalBeats}. Nothing is said: the Builders' rune circle draws itself, their
 * skeleton ranks stand up out of the floor together, and the inscription writes itself in the air, THE LAND SHALL NOT BE
 * TAKEN (in the enchanting-table alphabet first). Jade and Builder gold; the circle goes white in stage two and breaks in death.
 */
public final class ImmortalScript implements CineScript {
    private static final ResourceLocation FLARE = GroidCinematics.id("textures/fx/flare.png");
    private static final ResourceLocation GLOW = GroidCinematics.id("textures/fx/glow.png");
    private static final ResourceLocation FIRE = GroidCinematics.id("textures/fx/fire_column.png");
    private static final Style GLYPHS = Style.EMPTY.withFont(new ResourceLocation("minecraft", "alt"));
    private static final int JADE = 0x8FFFD8, GOLD = 0xE8C878;
    private static final String[] TYPES = {"eeeabsmobs:immortal_knight", "eeeabsmobs:immortal_warrior", "eeeabsmobs:immortal_archer", "eeeabsmobs:immortal_mage"};
    private static final double RING = 8.5;
    private static final int RUNES = 20, ROWS = 5;
    private static final String[] LINES = {"THE LAND", "SHALL NOT", "BE TAKEN"};

    private final ImmortalBeats.Kind kind;
    private final ImmortalBeats.Wake w = new ImmortalBeats.Wake();
    private final ImmortalBeats.Stage s = new ImmortalBeats.Stage();
    private final ImmortalBeats.Death d = new ImmortalBeats.Death();
    private Vec3 base = Vec3.ZERO;
    private double height = 4;
    private Vec3 front = new Vec3(0, 0, 1);
    private Vec3 side = new Vec3(-1, 0, 0);
    private Vec3 core = Vec3.ZERO;

    public ImmortalScript(ImmortalBeats.Kind kind) {
        this.kind = kind;
    }

    private static float ramp(float t, float a, float z) {
        float k = Mth.clamp((t - a) / (z - a), 0F, 1F);
        return k * k * (3 - 2 * k);
    }

    // ---- the scene's own clock, by kind
    private int tCircle() { return switch (kind) { case WAKE -> w.circle; case STAGE -> s.circle; case DEATH -> d.circle; }; }
    private int tRanks() { return switch (kind) { case WAKE -> w.ranks; case STAGE -> s.ranks; case DEATH -> d.ranks; }; }
    private int tRelease() { return switch (kind) { case WAKE -> w.release; case STAGE -> s.release; case DEATH -> 0; }; }
    private int tScript() { return switch (kind) { case WAKE -> w.script; case STAGE -> 9999; case DEATH -> d.script; }; }
    private int tEnd() { return switch (kind) { case WAKE -> w.end; case STAGE -> s.end; case DEATH -> d.end; }; }

    private void track(SceneCtx c) {
        front = c.front;
        side = new Vec3(-front.z, 0, front.x);
        base = c.anchor;
        if (c.subject() instanceof EntityImmortalBoss e && !e.isRemoved()) {
            base = e.position();
            height = Math.max(3, e.getBbHeight());
        }
        core = base.add(0, height * 0.62, 0).add(front.scale(0.5));
    }

    /** Where the inscription hangs in the air: before it, over the ranks. */
    private Vec3 text() {
        return base.add(front.scale(6.5)).add(0, 6.2, 0);
    }

    private float yawOf() {
        return (float) (Mth.atan2(-front.x, front.z) * Mth.RAD_TO_DEG);
    }

    /** 0..1: how far the ranks have stood up (down again in death). */
    private float rise(float time) {
        return switch (kind) {
            case WAKE -> ramp(time, w.ranks, w.ranks + 26);
            case STAGE -> ramp(time, s.ranks, s.ranks + 18);
            case DEATH -> 1F - ramp(time, d.ranks, d.ranks + 40);
        };
    }

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        track(c);
        int t = c.t();
        return switch (kind) {
            case WAKE -> wakeShot(t);
            case STAGE -> stageShot(t);
            case DEATH -> deathShot(t);
        };
    }

    private Shot wakeShot(int t) {
        Vec3 look = base.add(0, height * 0.5, 0);
        if (t < w.circle) {
            double k = ramp(t, 0, w.circle);
            Vec3 eye = base.add(front.scale(19 - 2 * k)).add(side.scale(6 - 2 * k)).add(0, 0.6 + 0.3 * k, 0);
            return new Shot(eye, look, 60, t <= 0);
        }
        if (t < w.ranks) {
            // round the circle as it draws, and up
            double k = ramp(t, w.circle, w.ranks);
            double ang = Math.toRadians(75 - 75 * k);
            Vec3 dir = front.scale(Math.cos(ang)).add(side.scale(Math.sin(ang)));
            Vec3 eye = base.add(dir.scale(15 - 3 * k)).add(0, 1.4 + 8 * k, 0);
            return new Shot(eye, base.add(front.scale(2)), 58, t == w.circle);
        }
        if (t < w.script) {
            // low down the aisle between the ranks as they stand, toward the Ward
            double k = ramp(t, w.ranks, w.script);
            Vec3 eye = base.add(front.scale(17 - 8 * k)).add(0, 0.9 + 0.5 * k, 0);
            return new Shot(eye, base.add(0, height * (0.45 + 0.15 * k), 0), 58 - 12 * (float) k, t == w.ranks);
        }
        if (t < w.core) {
            // the inscription, the Ward behind it: a slow push in
            double k = ramp(t, w.script, w.core);
            Vec3 eye = base.add(front.scale(17 - 4 * k)).add(side.scale(2 * (1 - k))).add(0, 3.6, 0);
            return new Shot(eye, text().add(0, -0.6, 0).add(front.scale(-1.5)), 44 - 6 * (float) k, t == w.script);
        }
        if (t < w.release) {
            // the core lights in its chest: closer and closer
            double k = ramp(t, w.core, w.release);
            Vec3 eye = core.add(front.scale(11 - 5 * k)).add(side.scale(2.5 - 2.5 * k)).add(0, -0.4 + 0.4 * k, 0);
            RandomSource n = RandomSource.create(t * 29L);
            double sh = 0.03 + 0.1 * k;
            eye = eye.add((n.nextFloat() - 0.5) * sh, (n.nextFloat() - 0.5) * sh, (n.nextFloat() - 0.5) * sh);
            return new Shot(eye, core, 40 - 10 * (float) k, t == w.core);
        }
        // low and wide as it wakes, drawn back with the title
        double k = ramp(t, w.release, w.title + 30);
        double whip = ramp(t, w.release, w.release + 20);
        Vec3 eye = base.add(front.scale(13.5)).add(side.scale(1.8)).add(0, -0.4, 0).lerp(
                base.add(front.scale(13 + 5 * k)).add(side.scale(-3.5 + 2.5 * k)).add(0, 1.4 + 2.4 * k, 0), whip);
        double sh = 0.2 * (1 - ramp(t, w.roar, w.roar + 40)) * ramp(t, w.roar - 3, w.roar);
        RandomSource rs = RandomSource.create(t * 17L);
        eye = eye.add((rs.nextFloat() - 0.5) * sh, (rs.nextFloat() - 0.5) * sh, (rs.nextFloat() - 0.5) * sh);
        return new Shot(eye, base.add(0, height * (0.5 + 0.12 * whip), 0), 52 + 12 * (float) whip, t == w.release);
    }

    private Shot stageShot(int t) {
        if (t < s.ranks) {
            double k = ramp(t, 0, s.ranks);
            Vec3 eye = base.add(front.scale(9 - 2 * k)).add(side.scale(2.5 - 2.5 * k)).add(0, 0.5, 0);
            return new Shot(eye, core, 50 - 10 * (float) k, t <= 0);
        }
        if (t < s.release) {
            double k = ramp(t, s.ranks, s.release);
            Vec3 eye = base.add(front.scale(15 - 3 * k)).add(0, 1.0, 0);
            return new Shot(eye, base.add(0, height * 0.55, 0), 56, (float) (2 * Math.sin(t * 0.5) * k), t == s.ranks);
        }
        double k = ramp(t, s.release, s.end);
        Vec3 eye = base.add(front.scale(12 + 4 * k)).add(side.scale(-3 + 4 * k)).add(0, 0.8 + 2.5 * k, 0);
        return new Shot(eye, base.add(0, height * 0.55, 0), 55, t == s.release);
    }

    private Shot deathShot(int t) {
        double k = ramp(t, 0, d.end);
        double ang = Math.toRadians(-30 + 110 * k);
        Vec3 dir = front.scale(Math.cos(ang)).add(side.scale(Math.sin(ang)));
        Vec3 eye = base.add(dir.scale(14 - 3 * k)).add(0, 1.2 + 2.5 * k, 0);
        return new Shot(eye, base.add(0, height * (0.55 - 0.3 * ramp(t, 10, 70)), 0), 54 - 10 * (float) k, t <= 0).asFree();
    }

    @Override
    public void tick(SceneCtx c, int t) {
        track(c);
        RandomSource rnd = c.random(t);
        CineFx.vignette(0.5F);
        if (c.subject() instanceof EntityImmortalBoss e && !e.isRemoved() && t < tRelease()) {
            // client side of the hold: its animation clock back to the start
            e.setAnimationTick(0);
        }
        if (t == 0) CineFx.fade(0F, kind == ImmortalBeats.Kind.WAKE ? 0.7F : 0.2F);
        switch (kind) {
            case WAKE -> wakeCues(t, rnd);
            case STAGE -> stageCues(t, rnd);
            case DEATH -> deathCues(t, rnd);
        }
    }

    private Vec3 alongRanks(RandomSource rnd, double up) {
        return base.add(front.scale(4 + rnd.nextInt(14))).add(side.scale((rnd.nextFloat() - 0.5) * 8)).add(0, up, 0);
    }

    private void dust(RandomSource rnd, int n, double spread, double top) {
        for (int i = 0; i < n; i++) {
            Vec3 p = base.add((rnd.nextFloat() - 0.5) * spread, rnd.nextFloat() * top, (rnd.nextFloat() - 0.5) * spread);
            Ember.drift(p, new Vec3(0, -0.01 - rnd.nextFloat() * 0.02, 0), "minecraft:generic_" + rnd.nextInt(8), 50 + rnd.nextInt(30), 0.22F, 0x8A8A80, 0.5F);
        }
    }

    private void wakeCues(int t, RandomSource rnd) {
        if (t < w.core && t % 24 == 8) {
            CineSound.flat("minecraft:block.beacon.ambient", 0.5F, 0.5F);
            CineFx.shake(base, 40, 0.02F + 0.04F * ramp(t, 0, w.core), 6);
        }
        if (t < w.release) dust(rnd, 2, 14, height);
        // ---- the circle draws itself
        if (t == w.circle) CineSound.flat("minecraft:block.beacon.power_select", 0.8F, 0.5F);
        if (t >= w.circle && t < w.circle + 56 && t % 3 == 0) {
            int n = (t - w.circle) / 3;
            double a = Math.PI * 2 * n / RUNES;
            CineSound.at("minecraft:block.enchantment_table.use", base.add(Math.cos(a) * RING, 0.2, Math.sin(a) * RING), 2F, 0.5F + n * 0.025F);
            Ember.drift(base.add(Math.cos(a) * RING, 0.15, Math.sin(a) * RING), new Vec3(0, 0.05, 0), "minecraft:generic_" + rnd.nextInt(8), 30, 0.2F, 0x8FFFD8, 0.8F);
        }
        // ---- one drum, and they stand
        if (t == w.ranks) {
            CineFx.shake(base, 60, 0.45F, 16);
            CineSound.flat("minecraft:entity.iron_golem.death", 0.9F, 0.4F);
            CineSound.flat("minecraft:block.bell.use", 0.6F, 0.35F);
            CineSound.at("minecraft:block.anvil.land", base.add(front.scale(8)), 5F, 0.3F);
            CineFx.flash(JADE, 0.18F, 0.08F);
        }
        if (t > w.ranks && t < w.ranks + 26 && t % 3 == 0) {
            CineSound.at("minecraft:block.deepslate.break", alongRanks(rnd, 0.2), 3F, 0.5F);
            CineSound.at("minecraft:entity.skeleton.ambient", alongRanks(rnd, 1), 2F, 0.5F);
        }
        // ---- the inscription
        if (t == w.script) {
            CineSound.at("minecraft:block.beacon.activate", text(), 4F, 0.5F);
            CineSound.at("minecraft:block.anvil.land", text(), 3F, 0.35F);
            CineFx.shake(base, 40, 0.12F, 10);
        }
        if (t > w.script && t < w.core && t % 5 == 0) CineSound.at("minecraft:block.enchantment_table.use", text(), 2F, 0.6F + rnd.nextFloat() * 0.5F);
        // ---- the core
        if (t == w.core) {
            CineSound.flat("minecraft:entity.warden.sonic_charge", 1F, 0.5F);
            CineSound.at("minecraft:block.respawn_anchor.set_spawn", core, 4F, 0.5F);
            CineFx.flash(JADE, 0.12F, 0.1F);
        }
        if (t > w.core && t < w.release) {
            float k = ramp(t, w.core, w.release);
            if (t % 5 == 0) {
                CineSound.at("minecraft:block.beacon.power_select", core, 2F, 0.5F + 0.6F * k);
                CineFx.shake(base, 40, 0.08F + 0.22F * k, 6);
            }
            if (t % 7 == 0) CineSound.at("minecraft:entity.iron_golem.repair", core, 3F, 0.4F + 0.3F * k);
            Ember.spiral(core.add(Math.cos(t * 0.7) * 4, (rnd.nextFloat() - 0.5) * 3, Math.sin(t * 0.7) * 4), core, 1.5, 0, "minecraft:generic_" + rnd.nextInt(8), 24, 0.22F, 0x8FFFD8, 0.9F);
        }
        // ---- it wakes
        if (t == w.release) {
            CineFx.shake(base, 60, 0.7F, 40);
            CineFx.flash(JADE, 0.5F, 0.05F);
            CineSound.flat("minecraft:entity.generic.explode", 0.7F, 0.5F);
            CineSound.flat("minecraft:entity.wither.spawn", 0.45F, 0.5F);
            for (int i = 0; i < 80; i++) {
                double a = rnd.nextDouble() * Math.PI * 2, r = 3 + rnd.nextDouble() * 4;
                Ember.drift(base.add(Math.cos(a) * r, 0.2, Math.sin(a) * r), new Vec3(Math.cos(a) * 0.2, 0.08 + rnd.nextFloat() * 0.12, Math.sin(a) * 0.2),
                        "minecraft:generic_" + rnd.nextInt(8), 50, 0.35F, rnd.nextBoolean() ? 0x8FFFD8 : 0x7A7A70, 0.9F);
            }
        }
        if (t == w.roar) {
            CineFx.shake(base, 70, 1.0F, 46);
            CineFx.blur(5F);
            CineFx.flash(0xE8FFF4, 0.35F, 0.06F);
            CineSound.flat("minecraft:entity.ravager.roar", 1F, 0.35F);
            CineSound.flat("minecraft:entity.warden.roar", 1F, 0.5F);
            CineSound.flat("minecraft:entity.ender_dragon.growl", 0.7F, 0.4F);
            for (int i = 0; i < 70; i++) {
                double up = (rnd.nextDouble() - 0.2) * 0.4;
                Ember.drift(core, front.scale(0.4 + rnd.nextDouble() * 0.5).add(side.scale((rnd.nextDouble() - 0.5) * 0.6)).add(0, up, 0),
                        "minecraft:generic_" + rnd.nextInt(8), 30, 0.5F, 0xCFFFEF, 0.8F);
            }
        }
        if (t > w.roar && t < w.roar + 26 && t % 3 == 0) CineFx.blur(3F * (1F - (t - w.roar) / 26F));
        if (t == w.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.immortal.wake"),
                    Component.translatable("cine.groidcinematics.immortal.wake.sub"), 0xE8F5E4, JADE, 18, 60, 30, 3.8F));
            CineSound.flat("minecraft:block.bell.resonate", 0.7F, 0.45F);
            CineSound.flat("minecraft:ui.toast.challenge_complete", 0.4F, 0.6F);
        }
    }

    private void stageCues(int t, RandomSource rnd) {
        if (t == 0) {
            CineSound.flat("minecraft:entity.warden.sonic_charge", 0.9F, 0.45F);
            CineFx.shake(base, 50, 0.2F, 20);
        }
        if (t == s.circle) CineSound.flat("minecraft:block.beacon.power_select", 0.9F, 0.4F);
        if (t == s.ranks) {
            CineFx.shake(base, 60, 0.5F, 16);
            CineSound.flat("minecraft:entity.iron_golem.death", 0.9F, 0.4F);
            CineSound.flat("minecraft:block.bell.use", 0.6F, 0.3F);
            CineFx.flash(0xFFFFFF, 0.3F, 0.08F);
        }
        if (t > s.ranks && t < s.release && t % 4 == 0) {
            CineFx.shake(base, 40, 0.12F + 0.25F * ramp(t, s.ranks, s.release), 6);
            CineSound.at("minecraft:block.beacon.power_select", core, 2F, 0.6F + 0.6F * ramp(t, s.ranks, s.release));
        }
        if (t == s.release) {
            CineFx.shake(base, 60, 0.8F, 36);
            CineFx.flash(0xFFFFFF, 0.55F, 0.05F);
            CineSound.flat("minecraft:entity.generic.explode", 0.8F, 0.45F);
            CineSound.flat("minecraft:entity.ravager.roar", 0.9F, 0.4F);
            for (int i = 0; i < 90; i++) {
                double a = rnd.nextDouble() * Math.PI * 2, r = 2 + rnd.nextDouble() * 5;
                Ember.drift(base.add(Math.cos(a) * r, 0.2, Math.sin(a) * r), new Vec3(Math.cos(a) * 0.25, 0.1 + rnd.nextFloat() * 0.15, Math.sin(a) * 0.25),
                        "minecraft:generic_" + rnd.nextInt(8), 50, 0.35F, 0xFFFFFF, 0.9F);
            }
        }
    }

    private void deathCues(int t, RandomSource rnd) {
        if (t == 0) {
            CineFx.shake(base, 60, 0.6F, 30);
            CineSound.flat("minecraft:entity.iron_golem.death", 1F, 0.35F);
            CineFx.flash(JADE, 0.25F, 0.06F);
        }
        if (t == d.ranks) CineSound.flat("minecraft:block.bell.use", 0.7F, 0.3F);
        if (t > d.ranks && t < d.ranks + 40 && t % 3 == 0) {
            CineSound.at("minecraft:entity.skeleton.death", alongRanks(rnd, 1), 2F, 0.5F);
            dust(rnd, 6, 16, 3);
        }
        if (t == d.circle) {
            CineSound.flat("minecraft:block.beacon.deactivate", 1F, 0.4F);
            CineSound.flat("minecraft:block.glass.break", 0.8F, 0.4F);
            CineFx.shake(base, 50, 0.4F, 14);
        }
        if (t == d.script) CineSound.at("minecraft:block.enchantment_table.use", text(), 3F, 0.4F);
        if (t > d.circle && t < d.circle + 40 && t % 2 == 0) {
            double a = rnd.nextDouble() * Math.PI * 2;
            Ember.drift(base.add(Math.cos(a) * RING, 0.2, Math.sin(a) * RING), new Vec3(0, 0.08, 0), "minecraft:generic_" + rnd.nextInt(8), 40, 0.25F, 0x8FFFD8, 0.8F);
        }
        if (t == d.end - 84) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.immortal.death"),
                    Component.translatable("cine.groidcinematics.immortal.death.sub"), 0xE8F5E4, JADE, 18, 60, 30, 3.8F));
            CineSound.flat("minecraft:block.bell.resonate", 0.7F, 0.35F);
        }
    }

    // ------------------------------------------------------------------ the world fx

    @Override
    public void render(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        track(c);
        float time = c.time(partial);
        if (time < tCircle() && kind == ImmortalBeats.Kind.WAKE) return;
        circle(pose, buffers, cam, time);
        ranks(pose, buffers, cam, partial, time);
        if (time >= tScript() - 6) inscription(pose, buffers, cam, time);
        core(pose, buffers, cam, time);
        pillars(pose, buffers, cam, time);
        switch (kind) {
            case WAKE -> {
                for (int i = 0; i < 3; i++) wave(pose, buffers, cam, time - (w.release + i * 6), 0.6F, 1F, 0.9F, 1F);
                for (int i = 0; i < 3; i++) wave(pose, buffers, cam, time - (w.roar + i * 7), 1F, 1F, 1F, 1.2F);
            }
            case STAGE -> {
                for (int i = 0; i < 3; i++) wave(pose, buffers, cam, time - (s.release + i * 6), 1F, 1F, 1F, 1.3F);
            }
            case DEATH -> wave(pose, buffers, cam, time - d.circle, 0.6F, 1F, 0.9F, 1F);
        }
    }

    /** Colour of the light by moment: jade, gold at the draw, white in stage two, going out in death. */
    private float[] tone(float time) {
        return switch (kind) {
            case WAKE -> time < w.circle + 60 ? new float[]{0.91F, 0.78F, 0.47F} : new float[]{0.56F, 1F, 0.85F};
            case STAGE -> new float[]{1F, 1F, 1F};
            case DEATH -> new float[]{0.56F, 1F, 0.85F};
        };
    }

    private float circleAlpha(float time) {
        return switch (kind) {
            case WAKE -> 1F - ramp(time, w.release + 40, w.release + 90) * 0.7F;
            case STAGE -> ramp(time, 0, 12) * (1F - ramp(time, s.release + 40, s.end));
            case DEATH -> 1F - ramp(time, d.circle, d.circle + 40);
        };
    }

    private void circle(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        float draw = kind == ImmortalBeats.Kind.WAKE ? ramp(time, w.circle, w.circle + 56) : 1F;
        float fade = circleAlpha(time);
        if (fade <= 0.01F) return;
        float[] rgb = tone(time);
        float spinT = kind == ImmortalBeats.Kind.WAKE ? Math.max(0, time - w.core) : kind == ImmortalBeats.Kind.STAGE ? time : 0;
        float spin = spinT * 0.011F * (1F + (kind == ImmortalBeats.Kind.WAKE ? 3F * ramp(time, w.core, w.release) : 2F));
        float flick = 0.8F + 0.2F * Mth.sin(time * 0.35F);
        int core = Draw.argb(0.85F * fade * flick, rgb[0], rgb[1], rgb[2]);
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        int seg = 108;
        Vec3 ctr = base.add(0, 0.06, 0);
        for (double rad : new double[]{RING, RING - 1.2, 3.2}) {
            float dir = rad < 4 ? -1 : 1;
            for (int i = 0; i < seg; i++) {
                if ((double) i / seg > draw) break;
                // death: the ring breaks, whole arcs gone
                if (kind == ImmortalBeats.Kind.DEATH && (i * 7 + (int) rad) % 5 < ramp(time, d.circle - 10, d.circle + 30) * 5) continue;
                double a0 = Math.PI * 2 * i / seg + spin * dir, a1 = Math.PI * 2 * (i + 1) / seg + spin * dir;
                Draw.strip(g, pose, cam, ctr.add(Math.cos(a0) * rad, 0, Math.sin(a0) * rad), ctr.add(Math.cos(a1) * rad, 0, Math.sin(a1) * rad),
                        rad == RING ? 0.16 : 0.08, core, core);
            }
        }
        for (int i = 0; i < RUNES; i++) {
            if ((double) i / RUNES > draw) break;
            double a = Math.PI * 2 * (i + 0.5) / RUNES + spin;
            Draw.strip(g, pose, cam, ctr.add(Math.cos(a) * (RING - 1.2), 0, Math.sin(a) * (RING - 1.2)), ctr.add(Math.cos(a) * RING, 0, Math.sin(a) * RING), 0.06, core, core);
        }
        buffers.endBatch(CineRenderTypes.glow());
        Font font = Minecraft.getInstance().font;
        int col = ((int) (rgb[0] * 255) << 16) | ((int) (rgb[1] * 255) << 8) | (int) (rgb[2] * 255);
        for (int i = 0; i < RUNES; i++) {
            float on = kind == ImmortalBeats.Kind.WAKE ? ramp(time, w.circle + i * 3F, w.circle + i * 3F + 14) : 1F;
            if (on <= 0.02F) continue;
            double a = Math.PI * 2 * i / RUNES + spin;
            Vec3 p = ctr.add(Math.cos(a) * (RING - 0.6), 0.01, Math.sin(a) * (RING - 0.6));
            MutableComponent glyph = Component.literal(String.valueOf((char) ('a' + (i * 7 + 3) % 26))).withStyle(GLYPHS);
            pose.pushPose();
            pose.translate(p.x - cam.x, p.y - cam.y, p.z - cam.z);
            pose.mulPose(Axis.YP.rotationDegrees((float) (-Math.toDegrees(a) - 90)));
            pose.mulPose(Axis.XP.rotationDegrees(-90));
            pose.scale(0.1F, -0.1F, 0.1F);
            pose.translate(-font.width(glyph) / 2F, -4F, 0);
            int al = Mth.clamp((int) (255 * on * fade * flick), 4, 255);
            font.drawInBatch(glyph, 0, 0, (al << 24) | col, false, pose.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
            buffers.endBatch();
            pose.popPose();
        }
    }

    /** The Builders' dead guard: two files either side of the aisle, drawn as light, standing up out of the floor. */
    private void ranks(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial, float time) {
        float r = rise(time);
        if (r <= 0.01F) return;
        float yaw = yawOf();
        for (int row = 0; row < ROWS; row++) {
            for (int sd = -1; sd <= 1; sd += 2) {
                String type = TYPES[row == ROWS - 1 ? 2 + (sd > 0 ? 1 : 0) : (row + (sd > 0 ? 1 : 0)) % 2];
                Entity actor = Ghost.actor(type, "immortal_rank_" + type);
                if (actor == null) continue;
                // each file a hair behind the one before: in unison, but not a machine
                float rr = ramp(time, 0, 1) * Mth.clamp(r * 1.15F - row * 0.03F, 0F, 1F);
                Vec3 at = base.add(front.scale(3.5 + row * 2.7)).add(side.scale(sd * 3.6)).add(0, -2.6 * (1 - rr), 0);
                int a = Mth.clamp((int) (9 * rr * (kind == ImmortalBeats.Kind.STAGE ? 1.4F : 1F)), 0, 255);
                float[] rgb = tone(time);
                int argb = (a << 24) | ((int) (rgb[0] * 255) << 16) | ((int) (rgb[1] * 255) << 8) | (int) (rgb[2] * 255);
                Ghost.draw(actor, at, yaw, 1F, argb, pose, buffers, cam, partial, null);
            }
        }
        buffers.endBatch(CineRenderTypes.glow());
    }

    private void inscription(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        int t0 = tScript();
        float alpha = kind == ImmortalBeats.Kind.DEATH
                ? ramp(time, t0 - 6, t0 + 10) * (1F - ramp(time, t0 + 40, t0 + 64))
                : ramp(time, t0 - 6, t0 + 16) * (1F - ramp(time, w.release - 6, w.release + 22));
        if (alpha <= 0.01F) return;
        Vec3 at = text();
        float pulse = 0.65F + 0.35F * Mth.sin(time * 0.285F);
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.additive(GLOW));
        Draw.billboard(vc, pose, cam, at, 6F, 0F, Draw.argb(0.35F * alpha * pulse, 0.9F, 0.8F, 0.5F));
        buffers.endBatch(CineRenderTypes.additive(GLOW));
        RandomSource r = RandomSource.create((long) (time * 2));
        float shake = kind == ImmortalBeats.Kind.DEATH ? 0.12F * ramp(time, t0 + 10, t0 + 50) : 0F;
        Vec3 jit = side.scale((r.nextFloat() - 0.5) * shake).add(0, (r.nextFloat() - 0.5) * shake, 0);
        for (int i = 0; i < LINES.length; i++) {
            // letters settle three ticks apart (death: they unsettle back into glyphs, then nothing)
            float age = time - t0 - i * 12;
            if (kind == ImmortalBeats.Kind.DEATH) age = 60 - (time - t0) * 1.2F - i * 4;
            line(pose, buffers, cam, at.add(0, 0.85 - i * 0.8, 0).add(jit), LINES[i], age, GOLD, alpha);
        }
    }

    /** One line of the inscription, centred on {@code at}, facing the scene's front: each letter a glyph first, then its letter. */
    private void line(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 at, String text, float age, int rgb, float alpha) {
        if (age < 0 && kind == ImmortalBeats.Kind.WAKE) return;
        Font font = Minecraft.getInstance().font;
        float sc = 0.1F;
        int resolved = (int) (age / 3F);
        MutableComponent line = Component.empty();
        long seed = (long) (Math.abs(age) / 2);
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (ch == ' ') line.append(" ");
            else if (i < resolved) line.append(Component.literal(String.valueOf(ch)));
            else line.append(Component.literal(String.valueOf((char) ('a' + Math.floorMod(seed * 31 + i * 7, 26)))).withStyle(GLYPHS));
        }
        pose.pushPose();
        pose.translate(at.x - cam.x, at.y - cam.y, at.z - cam.z);
        pose.mulPose(Axis.YP.rotationDegrees(-yawOf()));
        pose.scale(sc, -sc, sc);
        pose.translate(-font.width(line) / 2F, -4F, 0);
        int a = Mth.clamp((int) (255 * alpha), 4, 255);
        font.drawInBatch(line, 0, 0, (a << 24) | rgb, false, pose.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
        buffers.endBatch();
        pose.popPose();
    }

    /** The core in its chest: a pale flare, brighter as it wakes; dark in death. */
    private void core(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        float k = switch (kind) {
            case WAKE -> ramp(time, w.core, w.core + 24) * (1F - ramp(time, w.release + 50, w.release + 90) * 0.7F);
            case STAGE -> ramp(time, 0, 20) * (1F - ramp(time, s.release + 30, s.end));
            case DEATH -> 1F - ramp(time, 0, d.circle + 20);
        };
        if (k <= 0.01F) return;
        float flick = 0.85F + 0.15F * Mth.sin(time * 0.9F);
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.additive(FLARE));
        Draw.billboard(vc, pose, cam, core, 1.3F * k * flick, time * 0.01F, Draw.argb(0.85F * k, 0.75F, 1F, 0.92F));
        Draw.billboard(vc, pose, cam, core, 2.8F * k, -time * 0.008F, Draw.argb(0.3F * k, 0.55F, 1F, 0.85F));
        buffers.endBatch(CineRenderTypes.additive(FLARE));
        VertexConsumer gl = buffers.getBuffer(CineRenderTypes.additive(GLOW));
        Draw.billboard(gl, pose, cam, core, 6F * k, 0F, Draw.argb(0.2F * k, 0.4F, 1F, 0.8F));
        buffers.endBatch(CineRenderTypes.additive(GLOW));
    }

    /** Light columns rising from the circle's points as it spins up (wake, stage two). */
    private void pillars(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        float k = switch (kind) {
            case WAKE -> ramp(time, w.core, w.core + 30) * (1F - ramp(time, w.release + 8, w.release + 50));
            case STAGE -> ramp(time, s.ranks, s.ranks + 20) * (1F - ramp(time, s.release + 10, s.release + 50));
            case DEATH -> 0F;
        };
        if (k <= 0.01F) return;
        float[] rgb = tone(time);
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.additive(FIRE));
        float spin = time * 0.02F;
        for (int i = 0; i < 10; i++) {
            double a = Math.PI * 2 * i / 10 + spin;
            Vec3 p = base.add(Math.cos(a) * (RING - 0.6), 0, Math.sin(a) * (RING - 0.6));
            Draw.tube(vc, pose, cam, p, 11 * k, 0.3, 0.1, 6, Draw.argb(0.4F * k, rgb[0], rgb[1], rgb[2]), Draw.argb(0F, rgb[0], rgb[1], rgb[2]), 1.5F, 1F, -time * 0.05F, 0);
        }
        buffers.endBatch(CineRenderTypes.additive(FIRE));
    }

    /** A wave across the floor, {@code k} ticks old. */
    private void wave(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float k, float cr, float cg, float cb, float speed) {
        if (k < 0 || k >= 40) return;
        float r = 1 + k * speed;
        float a = 1F - k / 40F;
        Vec3 at = base.add(0, 0.12, 0);
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        Draw.ring(g, pose, cam, at, r, r + 1.4 + k * 0.05, 64, Draw.argb(0.0F, cr, cg, cb), Draw.argb(0.55F * a, cr, cg, cb));
        Draw.ring(g, pose, cam, at, r + 1.4 + k * 0.05, r + 1.6 + k * 0.05, 64, Draw.argb(0.55F * a, cr, cg, cb), Draw.argb(0F, cr, cg, cb));
        buffers.endBatch(CineRenderTypes.glow());
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        float k = kind == ImmortalBeats.Kind.WAKE ? ramp(time, 0, 40) * (1F - ramp(time, w.release, w.title)) * 0.5F : 0.2F;
        return new Fog(k, 45, 0.04F, 0.06F, 0.06F);
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
    }
}
