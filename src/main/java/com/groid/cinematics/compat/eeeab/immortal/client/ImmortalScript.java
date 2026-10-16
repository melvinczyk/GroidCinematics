package com.groid.cinematics.compat.eeeab.immortal.client;

import com.eeeab.animate.server.animation.Animation;
import com.eeeab.eeeabsmobs.sever.entity.mob.immortal.EntityAbsImmortal;
import com.eeeab.eeeabsmobs.sever.entity.mob.immortal.EntityImmortalBoss;
import com.groid.cinematics.cinema.client.CineFx;
import com.groid.cinematics.cinema.client.CineHud;
import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.CineSound;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.fx.CineRenderTypes;
import com.groid.cinematics.cinema.fx.Draw;
import com.groid.cinematics.cinema.fx.Ember;
import com.groid.cinematics.cinema.fx.Ghost;
import com.groid.cinematics.compat.eeeab.immortal.ImmortalBeats;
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
 * <b>the Land Taken</b> (death). See {@link ImmortalBeats}. A relic that has waited ten thousand years for a threat to the
 * land. Nothing is said. Everything is drawn from the mod's own art: its power circle, rings, bursts, arcs and flares, its
 * skeleton ranks in their own skins, its core glow, its own sounds; the Builders' inscription in the enchanting-table alphabet.
 */
public final class ImmortalScript implements CineScript {
    private static final String ART = "eeeabsmobs";
    private static final ResourceLocation POWER = new ResourceLocation(ART, "textures/entity/effect/immortal_magic_circle/power.png");
    private static final ResourceLocation RING = new ResourceLocation(ART, "textures/particle/big_ring.png");
    private static final ResourceLocation BURST = new ResourceLocation(ART, "textures/particle/crit_ring_1.png");
    private static final ResourceLocation STAR = new ResourceLocation(ART, "textures/particle/cross_flash.png");
    private static final ResourceLocation GLOW = new ResourceLocation(ART, "textures/particle/glow.png");
    private static final ResourceLocation ARCS = new ResourceLocation(ART, "textures/particle/guardian_spark_1.png");
    private static final Style GLYPHS = Style.EMPTY.withFont(new ResourceLocation("minecraft", "alt"));
    private static final int GOLD = 0xFFB820, CYAN = 0x8FE8FF, PALE = 0xE8F5FF;
    private static final String[] TYPES = {"eeeabsmobs:immortal_knight", "eeeabsmobs:immortal_warrior", "eeeabsmobs:immortal_archer", "eeeabsmobs:immortal_mage"};
    private static final double R = 9.0;
    private static final int ROWS = 5;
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

    private int tRelease() { return switch (kind) { case WAKE -> w.release; case STAGE -> s.release; case DEATH -> 0; }; }
    private int tScript() { return switch (kind) { case WAKE -> w.script; case STAGE -> 9999; case DEATH -> d.script; }; }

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
        return base.add(front.scale(6.5)).add(0, 6.4, 0);
    }

    private float yawOf() {
        return (float) (Mth.atan2(-front.x, front.z) * Mth.RAD_TO_DEG);
    }

    private Vec3 pt(double f, double r, double u) {
        return base.add(front.scale(f)).add(side.scale(r)).add(0, u, 0);
    }

    /** 0..1: how far the ranks have stood up (down again in death). */
    private float rise(float time) {
        return switch (kind) {
            case WAKE -> ramp(time, w.ranks, w.ranks + 30);
            case STAGE -> ramp(time, s.ranks, s.ranks + 18);
            case DEATH -> 1F - ramp(time, d.ranks, d.ranks + 40);
        };
    }

    // ------------------------------------------------------------------ camera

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
            // a half-buried shape in the dark, far and low; a slow drift
            double k = ramp(t, 0, w.circle);
            return new Shot(pt(20 - 2 * k, 6 - 2 * k, 0.5 + 0.3 * k), look, 60, t <= 0);
        }
        if (t < w.veins) {
            // the circle fades in under it: climbing, turning
            double k = ramp(t, w.circle, w.veins);
            double ang = Math.toRadians(80 - 60 * k);
            Vec3 dir = front.scale(Math.cos(ang)).add(side.scale(Math.sin(ang)));
            return new Shot(base.add(dir.scale(16 - 2 * k)).add(0, 1.2 + 6 * k, 0), base.add(front.scale(1.5)), 58, t == w.circle);
        }
        if (t < w.ranks) {
            // straight down on the veins running in, the circle turning
            double k = ramp(t, w.veins, w.ranks);
            return new Shot(base.add(side.scale(3)).add(front.scale(1)).add(0, 26 - 6 * k, 0), base.add(front.scale(0.5)), 64, (float) (k * 20), t == w.veins, true);
        }
        if (t < w.script) {
            // low down the aisle between the ranks as they climb out, toward it
            double k = ramp(t, w.ranks, w.script);
            return new Shot(pt(18 - 9 * k, 0.4 * (1 - k), 0.8 + 0.6 * k), base.add(0, height * (0.45 + 0.15 * k), 0), 60 - 14 * (float) k, t == w.ranks);
        }
        if (t < w.core) {
            // the inscription over it: a slow push in
            double k = ramp(t, w.script, w.core);
            return new Shot(pt(18 - 4 * k, 2 * (1 - k), 3.8), text().add(0, -1.0, 0).add(front.scale(-1.5)), 46 - 8 * (float) k, t == w.script);
        }
        if (t < w.release) {
            // the core lights: closer, shaking, then the face
            double k = ramp(t, w.core, w.release);
            RandomSource n = RandomSource.create(t * 29L);
            double sh = 0.03 + 0.12 * k;
            Vec3 eye = core.add(front.scale(12 - 6.5 * k)).add(side.scale(3 - 3 * k)).add(0, -0.6 + 1.0 * k, 0)
                    .add((n.nextFloat() - 0.5) * sh, (n.nextFloat() - 0.5) * sh, (n.nextFloat() - 0.5) * sh);
            return new Shot(eye, core.add(0, 0.5 * k, 0), 42 - 12 * (float) k, t == w.core);
        }
        if (t < w.g1) {
            // it rises in its own animation: low and wide, then drawn back
            double k = ramp(t, w.release, w.g1);
            double whip = ramp(t, w.release, w.release + 24);
            Vec3 eye = pt(13, 1.8, -0.4).lerp(pt(14 + 4 * k, -3.5 + 2.5 * k, 1.4 + 2.0 * k), whip);
            RandomSource rs = RandomSource.create(t * 17L);
            double sh = 0.25 * (1 - ramp(t, w.release + 50, w.release + 90)) * ramp(t, w.release + 48, w.release + 56);
            eye = eye.add((rs.nextFloat() - 0.5) * sh, (rs.nextFloat() - 0.5) * sh, (rs.nextFloat() - 0.5) * sh);
            return new Shot(eye, base.add(0, height * (0.5 + 0.12 * whip), 0), 52 + 12 * (float) whip, t == w.release);
        }
        if (t < w.g2) {
            // the ground slam: low from the side, then the camera is thrown by the blow
            double k = ramp(t, w.g1, w.g2);
            Vec3 eye = pt(12 - 2 * k, 10, 3.4 + 0.4 * k);
            double hit = Math.max(0, 1 - Math.abs(t - w.strike1) / 8.0);
            RandomSource rs = RandomSource.create(t * 13L);
            eye = eye.add((rs.nextFloat() - 0.5) * 0.5 * hit, (rs.nextFloat() - 0.5) * 0.5 * hit, 0);
            return new Shot(eye, base.add(0, height * 0.45, 0).add(front.scale(1.2)), 54 - 6 * (float) hit, t == w.g1);
        }
        if (t < w.g3) {
            // the uppercut: from below, looking up the line of the fist
            double k = ramp(t, w.g2, w.g3);
            Vec3 eye = pt(11 - 2 * k, 0.6, 0.5);
            return new Shot(eye, base.add(0, height * (0.6 + 0.5 * ramp(t, w.g2, w.strike2 + 4)), 0), 60 - 8 * (float) k, (float) (3 * Math.sin(t * 0.4) * (1 - k)), t == w.g2);
        }
        // the power unleashed: ground-level, circling out as it blasts
        double k = ramp(t, w.g3, w.end);
        double ang = Math.toRadians(-14 + 52 * k);
        Vec3 dir = front.scale(Math.cos(ang)).add(side.scale(Math.sin(ang)));
        double burstK = ramp(t, w.burst - 4, w.burst + 24);
        return new Shot(base.add(dir.scale(15 + 5 * burstK)).add(0, 2.6 + 1.2 * k + 2 * burstK, 0), base.add(0, height * 0.55, 0), 56 + 14 * (float) burstK, t == w.g3);
    }

    private Shot stageShot(int t) {
        if (t < s.ranks) {
            double k = ramp(t, 0, s.ranks);
            return new Shot(pt(9 - 2 * k, 2.5 - 2.5 * k, 0.5), core, 50 - 10 * (float) k, t <= 0);
        }
        if (t < s.release) {
            double k = ramp(t, s.ranks, s.release);
            return new Shot(pt(15 - 3 * k, 0, 1.0), base.add(0, height * 0.55, 0), 56, (float) (2 * Math.sin(t * 0.5) * k), t == s.ranks);
        }
        double k = ramp(t, s.release, s.end);
        return new Shot(pt(14 + 3 * k, 0.5, 1.0 + 2.2 * k), base.add(0, height * 0.55, 0), 55, t == s.release);
    }

    private Shot deathShot(int t) {
        double k = ramp(t, 0, d.end);
        double ang = Math.toRadians(-20 + 40 * k);
        Vec3 dir = front.scale(Math.cos(ang)).add(side.scale(Math.sin(ang)));
        return new Shot(base.add(dir.scale(15 + 2 * k)).add(0, 2.2 + 1.5 * k, 0), base.add(0, height * (0.55 - 0.3 * ramp(t, 10, 70)), 0), 54 - 10 * (float) k, t <= 0).asFree();
    }

    // ------------------------------------------------------------------ cues

    @Override
    public void tick(SceneCtx c, int t) {
        track(c);
        RandomSource rnd = c.random(t);
        CineFx.vignette(0.5F);
        if (c.subject() instanceof EntityImmortalBoss e && !e.isRemoved()) drive(e, t);
        if (t == 0) CineFx.fade(0F, kind == ImmortalBeats.Kind.WAKE ? 0.7F : 0.2F);
        switch (kind) {
            case WAKE -> wakeCues(t, rnd);
            case STAGE -> stageCues(t, rnd);
            case DEATH -> deathCues(t, rnd);
        }
    }

    /** Client side of the performance: its clock held at the start until it wakes, then its own gestures played (only seen here, never on the server). */
    private void drive(EntityImmortalBoss e, int t) {
        if (t < tRelease()) e.setAnimationTick(0);
        if (kind != ImmortalBeats.Kind.WAKE) return;
        // the core's glow is the mod's own, driven by being active
        if (t == w.core) e.setActive(true);
        Animation a = null;
        int age = 0;
        if (t >= w.g1 && t < w.g1 + EntityImmortalBoss.SMASH_GROUND_ANIMATION1.getDuration()) {
            a = EntityImmortalBoss.SMASH_GROUND_ANIMATION1;
            age = t - w.g1;
        } else if (t >= w.g2 && t < w.g2 + EntityImmortalBoss.SHORYUKEN_ANIMATION.getDuration()) {
            a = EntityImmortalBoss.SHORYUKEN_ANIMATION;
            age = t - w.g2;
        } else if (t >= w.g3 && t < w.g3 + EntityImmortalBoss.UNLEASH_ENERGY_ANIMATION.getDuration()) {
            a = EntityImmortalBoss.UNLEASH_ENERGY_ANIMATION;
            age = t - w.g3;
        }
        if (a != null) {
            if (e.getAnimation() != a) e.setAnimation(a);
            e.setAnimationTick(age);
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

    /** Rubble thrown up from the floor round {@code at}. */
    private void rubble(RandomSource rnd, Vec3 at, int n, double speed) {
        for (int i = 0; i < n; i++) {
            double a = rnd.nextDouble() * Math.PI * 2, v = speed * (0.4 + rnd.nextDouble() * 0.8);
            Ember.drift(at.add(Math.cos(a) * 0.8, 0.2, Math.sin(a) * 0.8), new Vec3(Math.cos(a) * v, 0.15 + rnd.nextFloat() * 0.3, Math.sin(a) * v),
                    "minecraft:generic_" + rnd.nextInt(8), 34 + rnd.nextInt(20), 0.35F, rnd.nextBoolean() ? 0x6E6A64 : 0x9A948A, 0.95F);
        }
    }

    private void sparksUp(RandomSource rnd, Vec3 at, int n, double speed, int rgb) {
        for (int i = 0; i < n; i++) {
            double a = rnd.nextDouble() * Math.PI * 2, v = speed * (0.3 + rnd.nextDouble());
            Ember.drift(at, new Vec3(Math.cos(a) * v, 0.1 + rnd.nextFloat() * 0.35, Math.sin(a) * v), "minecraft:generic_" + rnd.nextInt(8), 30 + rnd.nextInt(24), 0.25F, rgb, 1F);
        }
    }

    private static String snd(String id) {
        return ART + ":entity.immortal." + id;
    }

    private void wakeCues(int t, RandomSource rnd) {
        // ---- under the floor: a pulse in the stone, getting nearer
        if (t < w.release && t % 28 == 6) {
            float k = ramp(t, 0, w.core);
            CineSound.at(snd("subsonic"), base, 3F + 3F * k, 0.8F + 0.3F * k);
            CineFx.shake(base, 40, 0.03F + 0.07F * k, 8);
        }
        if (t < w.release && t % 16 == 4 && t > 16) {
            CineSound.at(snd("stone_crack"), base.add((rnd.nextFloat() - 0.5) * 10, 0, (rnd.nextFloat() - 0.5) * 10), 3F, 0.7F + rnd.nextFloat() * 0.4F);
            rubble(rnd, base.add((rnd.nextFloat() - 0.5) * 8, 0, (rnd.nextFloat() - 0.5) * 8), 4, 0.05);
        }
        if (t < w.release) dust(rnd, 2, 14, height);
        // ---- the circle
        if (t == w.circle) {
            CineSound.flat("minecraft:block.beacon.activate", 0.8F, 0.5F);
            CineSound.at(snd("accumulating"), base, 6F, 0.6F);
        }
        if (t >= w.circle && t < w.ranks && t % 6 == 0) {
            double a = rnd.nextDouble() * Math.PI * 2;
            Ember.drift(base.add(Math.cos(a) * R, 0.15, Math.sin(a) * R), new Vec3(0, 0.07, 0), "minecraft:generic_" + rnd.nextInt(8), 30, 0.2F, GOLD, 0.9F);
        }
        // ---- the ranks
        if (t == w.ranks) {
            CineFx.shake(base, 60, 0.5F, 18);
            CineSound.flat("minecraft:entity.iron_golem.death", 0.9F, 0.4F);
            CineSound.at(snd("shake_ground"), base.add(front.scale(8)), 6F, 0.7F);
            CineFx.flash(CYAN, 0.2F, 0.08F);
        }
        if (t > w.ranks && t < w.ranks + 30 && t % 2 == 0) {
            Vec3 at = alongRanks(rnd, 0.1);
            CineSound.at(snd("stone_crack"), at, 3F, 0.6F + rnd.nextFloat() * 0.4F);
            CineSound.at("minecraft:entity.skeleton.ambient", at.add(0, 1, 0), 2F, 0.5F);
            rubble(rnd, at, 6, 0.1);
        }
        // ---- the inscription
        if (t == w.script) {
            CineSound.at("minecraft:block.beacon.activate", text(), 4F, 0.5F);
            CineSound.at(snd("accumulating_end"), text(), 4F, 0.8F);
            CineFx.shake(base, 40, 0.15F, 10);
        }
        if (t > w.script && t < w.core && t % 5 == 0) CineSound.at("minecraft:block.enchantment_table.use", text(), 2F, 0.6F + rnd.nextFloat() * 0.5F);
        // ---- the core drinks the circle
        if (t == w.core) {
            CineSound.flat("minecraft:entity.warden.sonic_charge", 1F, 0.5F);
            CineSound.at(snd("accumulating"), core, 8F, 0.9F);
            CineFx.flash(CYAN, 0.15F, 0.1F);
        }
        if (t > w.core && t < w.release) {
            float k = ramp(t, w.core, w.release);
            if (t % 5 == 0) {
                CineSound.at("minecraft:block.beacon.power_select", core, 2F, 0.5F + 0.6F * k);
                CineFx.shake(base, 40, 0.08F + 0.3F * k, 6);
            }
            if (t % 9 == 0) CineSound.at(snd("subsonic"), core, 5F, 1F + 0.4F * k);
            if (t % 3 == 0) sparksUp(rnd, core, 2, 0.12, CYAN);
        }
        // ---- it wakes (its own animation plays under the shake)
        if (t == w.release) {
            CineFx.shake(base, 60, 0.8F, 40);
            CineFx.flash(PALE, 0.55F, 0.05F);
            CineSound.at(snd("accumulating_end"), base, 8F, 0.7F);
            CineSound.flat("minecraft:entity.generic.explode", 0.7F, 0.5F);
            rubble(rnd, base, 70, 0.55);
        }
        if (t > w.release && t < w.g1 && t % 7 == 0) {
            CineSound.at(snd("stone_crack"), base, 4F, 0.6F + rnd.nextFloat() * 0.4F);
            CineFx.shake(base, 50, 0.15F, 5);
            rubble(rnd, base.add(side.scale((rnd.nextFloat() - 0.5) * 3)), 6, 0.2);
        }
        // ---- the ground slam
        if (t == w.strike1) {
            Vec3 fist = pt(2.4, 0, 0.1);
            CineFx.shake(base, 80, 1.0F, 30);
            CineFx.blur(4F);
            CineSound.at(snd("shake_ground"), fist, 10F, 0.7F);
            CineSound.at(snd("punch_hard_hit"), fist, 10F, 0.6F);
            CineSound.flat("minecraft:entity.generic.explode", 0.7F, 0.4F);
            rubble(rnd, fist, 90, 0.7);
        }
        // ---- the uppercut
        if (t == w.g2 + 2) CineSound.at(snd("attack"), base, 6F, 0.8F);
        if (t == w.strike2) {
            Vec3 fist = base.add(0, height * 0.9, 0).add(front.scale(1.8));
            CineFx.shake(base, 80, 0.9F, 24);
            CineFx.flash(PALE, 0.35F, 0.07F);
            CineSound.at(snd("shoryuken"), fist, 10F, 0.8F);
            CineSound.at(snd("punch_hard_hit"), fist, 10F, 0.7F);
            sparksUp(rnd, fist, 60, 0.4, CYAN);
        }
        // ---- the power unleashed
        if (t == w.g3) {
            CineSound.at(snd("accumulating"), core, 10F, 0.7F);
            CineSound.flat("minecraft:entity.warden.sonic_charge", 0.9F, 0.5F);
        }
        if (t > w.g3 && t < w.burst && t % 3 == 0) {
            CineFx.shake(base, 50, 0.1F + 0.5F * ramp(t, w.g3, w.burst), 6);
            sparksUp(rnd, core, 3, 0.1, CYAN);
        }
        if (t == w.burst) {
            CineFx.shake(base, 90, 1.2F, 50);
            CineFx.blur(6F);
            CineFx.flash(PALE, 0.7F, 0.04F);
            CineSound.at(snd("accumulating_end"), core, 12F, 0.6F);
            CineSound.flat("minecraft:entity.ender_dragon.growl", 0.8F, 0.4F);
            CineSound.flat("minecraft:entity.warden.roar", 0.9F, 0.5F);
            CineSound.flat("minecraft:entity.generic.explode", 0.8F, 0.35F);
            sparksUp(rnd, core, 140, 0.8, CYAN);
            rubble(rnd, base, 80, 0.8);
        }
        if (t > w.burst && t < w.burst + 26 && t % 3 == 0) CineFx.blur(3F * (1F - (t - w.burst) / 26F));
        if (t == w.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.immortal.wake"),
                    Component.translatable("cine.groidcinematics.immortal.wake.sub"), 0xE8F5FF, CYAN, 18, 60, 30, 3.8F));
            CineSound.flat("minecraft:block.bell.resonate", 0.7F, 0.45F);
            CineSound.flat("minecraft:ui.toast.challenge_complete", 0.4F, 0.6F);
        }
    }

    private void stageCues(int t, RandomSource rnd) {
        if (t == 0) {
            CineSound.at(snd("accumulating"), core, 8F, 0.7F);
            CineSound.flat("minecraft:entity.warden.sonic_charge", 0.9F, 0.45F);
            CineFx.shake(base, 50, 0.2F, 20);
        }
        if (t == s.circle) CineSound.flat("minecraft:block.beacon.power_select", 0.9F, 0.4F);
        if (t == s.ranks) {
            CineFx.shake(base, 60, 0.5F, 16);
            CineSound.flat("minecraft:entity.iron_golem.death", 0.9F, 0.4F);
            CineSound.at(snd("shake_ground"), base, 8F, 0.6F);
            CineFx.flash(PALE, 0.3F, 0.08F);
            rubble(rnd, base, 40, 0.5);
        }
        if (t > s.ranks && t < s.release && t % 4 == 0) {
            CineFx.shake(base, 40, 0.12F + 0.3F * ramp(t, s.ranks, s.release), 6);
            CineSound.at("minecraft:block.beacon.power_select", core, 2F, 0.6F + 0.6F * ramp(t, s.ranks, s.release));
            sparksUp(rnd, core, 3, 0.15, CYAN);
        }
        if (t == s.release) {
            CineFx.shake(base, 60, 0.9F, 36);
            CineFx.flash(PALE, 0.55F, 0.05F);
            CineSound.at(snd("accumulating_end"), core, 10F, 0.6F);
            CineSound.flat("minecraft:entity.ravager.roar", 0.9F, 0.4F);
            sparksUp(rnd, core, 120, 0.8, CYAN);
            rubble(rnd, base, 60, 0.7);
        }
    }

    private void deathCues(int t, RandomSource rnd) {
        if (t == 0) {
            CineFx.shake(base, 60, 0.6F, 30);
            CineSound.flat("minecraft:entity.iron_golem.death", 1F, 0.35F);
            CineFx.flash(CYAN, 0.25F, 0.06F);
        }
        if (t == d.ranks) CineSound.flat("minecraft:block.bell.use", 0.7F, 0.3F);
        if (t > d.ranks && t < d.ranks + 40 && t % 3 == 0) {
            CineSound.at("minecraft:entity.skeleton.death", alongRanks(rnd, 1), 2F, 0.5F);
            CineSound.at(snd("stone_crack"), alongRanks(rnd, 0), 3F, 0.6F);
            dust(rnd, 6, 16, 3);
        }
        if (t == d.circle) {
            CineSound.flat("minecraft:block.beacon.deactivate", 1F, 0.4F);
            CineSound.flat("minecraft:block.glass.break", 0.8F, 0.4F);
            CineFx.shake(base, 50, 0.4F, 14);
        }
        if (t > d.circle && t < d.circle + 40 && t % 2 == 0) {
            double a = rnd.nextDouble() * Math.PI * 2;
            Ember.drift(base.add(Math.cos(a) * R, 0.2, Math.sin(a) * R), new Vec3(0, 0.08, 0), "minecraft:generic_" + rnd.nextInt(8), 40, 0.25F, GOLD, 0.8F);
        }
        if (t == d.end - 84) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.immortal.death"),
                    Component.translatable("cine.groidcinematics.immortal.death.sub"), 0xE8F5FF, CYAN, 18, 60, 30, 3.8F));
            CineSound.flat("minecraft:block.bell.resonate", 0.7F, 0.35F);
        }
    }

    // ------------------------------------------------------------------ the world fx

    @Override
    public void render(SceneCtx c, PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        track(c);
        float time = c.time(partial);
        circle(pose, buffers, cam, time);
        if (kind == ImmortalBeats.Kind.WAKE) veins(pose, buffers, cam, time);
        ranks(pose, buffers, cam, partial, time);
        if (time >= tScript() - 6) inscription(pose, buffers, cam, time);
        coreFx(pose, buffers, cam, time);
        columns(pose, buffers, cam, time);
        switch (kind) {
            case WAKE -> {
                for (int i = 0; i < 3; i++) shock(pose, buffers, cam, time - (w.release + 4 + i * 6), 0.7F, CYAN);
                for (int i = 0; i < 2; i++) shock(pose, buffers, cam, time - (w.strike1 + i * 5), 1.3F, 0xFFD890);
                shock(pose, buffers, cam, time - w.strike2, 1.0F, CYAN);
                for (int i = 0; i < 4; i++) shock(pose, buffers, cam, time - (w.burst + i * 6), 1.4F, PALE);
                if (time >= w.burst - 2 && time < w.burst + 30) burst(pose, buffers, cam, time - w.burst);
                if (time >= w.strike1 - 2 && time < w.strike1 + 24) crater(pose, buffers, cam, time - w.strike1);
                if (time >= w.strike2 - 2 && time < w.strike2 + 30) beam(pose, buffers, cam, time - w.strike2);
            }
            case STAGE -> {
                for (int i = 0; i < 4; i++) shock(pose, buffers, cam, time - (s.release + i * 6), 1.3F, PALE);
                if (time >= s.release - 2 && time < s.release + 30) burst(pose, buffers, cam, time - s.release);
            }
            case DEATH -> shock(pose, buffers, cam, time - d.circle, 1.0F, CYAN);
        }
    }

    private static int argb(float a, int rgb) {
        return Draw.argb(Mth.clamp(a, 0F, 1F), ((rgb >> 16) & 255) / 255F, ((rgb >> 8) & 255) / 255F, (rgb & 255) / 255F);
    }

    /** A texture lying flat on the floor, {@code r} blocks to its edge, turned {@code rot} radians. */
    private void decal(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, ResourceLocation tex, Vec3 c, double r, double rot, int col) {
        if (((col >>> 24) & 255) < 2) return;
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.additive(tex));
        Vec3[] p = new Vec3[4];
        for (int i = 0; i < 4; i++) {
            double a = rot + Math.PI / 4 + i * Math.PI / 2;
            p[i] = c.add(Math.cos(a) * r * 1.41421, 0, Math.sin(a) * r * 1.41421);
        }
        Draw.quadUv(vc, pose, cam, p[0], p[1], p[2], p[3], col, 0, 0, 1, 1);
        buffers.endBatch(CineRenderTypes.additive(tex));
    }

    private void flare(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, ResourceLocation tex, Vec3 at, float r, float spin, int col) {
        if (((col >>> 24) & 255) < 2) return;
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.additive(tex));
        Draw.billboard(vc, pose, cam, at, r, spin, col);
        buffers.endBatch(CineRenderTypes.additive(tex));
    }

    private float circleAlpha(float time) {
        return switch (kind) {
            case WAKE -> ramp(time, w.circle, w.circle + 50) * (1F - ramp(time, w.g3 + 40, w.end - 20) * 0.6F);
            case STAGE -> ramp(time, 0, 12) * (1F - ramp(time, s.release + 40, s.end));
            case DEATH -> 1F - ramp(time, d.circle, d.circle + 40);
        };
    }

    /** The mod's own power circle on the floor: fading in, turning, spinning up as it is drunk, and (death) shattering. */
    private void circle(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        float a = circleAlpha(time);
        if (a <= 0.01F) return;
        float spinT = switch (kind) {
            case WAKE -> Math.max(0, time - w.circle * 0.5F);
            case STAGE -> time * 1.5F;
            case DEATH -> 0F;
        };
        float speed = switch (kind) {
            case WAKE -> 0.012F * (1F + 5F * ramp(time, w.core, w.release));
            case STAGE -> 0.02F;
            default -> 0.012F;
        };
        float flick = 0.85F + 0.15F * Mth.sin(time * 0.3F);
        Vec3 ctr = base.add(0, 0.05, 0);
        double grow = kind == ImmortalBeats.Kind.WAKE ? 0.6 + 0.4 * ramp(time, w.circle, w.circle + 50) : 1.0;
        if (kind == ImmortalBeats.Kind.DEATH) grow = 1 + ramp(time, d.circle, d.circle + 40) * 0.25;
        int tint = time >= w.core && kind == ImmortalBeats.Kind.WAKE ? lerpRgb(GOLD, 0xFFE8A0, ramp(time, w.core, w.release)) : GOLD;
        if (kind == ImmortalBeats.Kind.STAGE) tint = 0xFFE8A0;
        decal(pose, buffers, cam, POWER, ctr, R * grow, spinT * speed, argb(0.9F * a * flick, tint));
        // a second, counter-turning, fainter copy (the circle is the mod's; the depth is ours)
        decal(pose, buffers, cam, POWER, ctr.add(0, 0.02, 0), R * 0.62 * grow, -spinT * speed * 1.7, argb(0.55F * a * flick, tint));
        // the rim
        decal(pose, buffers, cam, RING, ctr.add(0, 0.03, 0), R * 1.08 * grow, 0, argb(0.5F * a, tint));
    }

    private static int lerpRgb(int a, int b, float k) {
        int r = (int) Mth.lerp(k, (a >> 16) & 255, (b >> 16) & 255), g = (int) Mth.lerp(k, (a >> 8) & 255, (b >> 8) & 255), bl = (int) Mth.lerp(k, a & 255, b & 255);
        return (r << 16) | (g << 8) | bl;
    }

    /** Veins of light across the floor running into the circle's heart, pulses riding in; then into the core. */
    private void veins(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        float k = ramp(time, w.veins, w.veins + 30) * (1F - ramp(time, w.release, w.release + 30));
        if (k <= 0.01F) return;
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        RandomSource r = RandomSource.create(4242);
        float speed = 0.012F + 0.03F * ramp(time, w.core, w.release);
        for (int i = 0; i < 12; i++) {
            double a0 = Math.PI * 2 * i / 12 + r.nextDouble() * 0.2;
            Vec3 p = base.add(Math.cos(a0) * (R + 6), 0.08, Math.sin(a0) * (R + 6));
            Vec3 end = base.add(Math.cos(a0) * 1.4, 0.08, Math.sin(a0) * 1.4);
            // jagged on the way in
            Vec3[] pts = new Vec3[9];
            for (int s2 = 0; s2 < 9; s2++) {
                Vec3 q = p.lerp(end, s2 / 8.0);
                if (s2 > 0 && s2 < 8) q = q.add((r.nextDouble() - 0.5) * 1.2, 0, (r.nextDouble() - 0.5) * 1.2);
                pts[s2] = q;
            }
            float reveal = ramp(time, w.veins + i * 1.5F, w.veins + i * 1.5F + 26);
            for (int s2 = 0; s2 < 8; s2++) {
                if (s2 / 8F > reveal) break;
                int dim = argb(0.2F * k, CYAN);
                Draw.strip(g, pose, cam, pts[s2], pts[s2 + 1], 0.07, dim, dim);
                float u = (time * speed + i * 0.11F) % 1F;
                float seg = s2 / 8F;
                float near = 1F - Math.min(1F, Math.abs(u - seg) * 8F);
                if (near > 0) {
                    int hot = argb(0.95F * k * near, PALE);
                    Draw.strip(g, pose, cam, pts[s2], pts[s2 + 1], 0.2, hot, hot);
                }
            }
        }
        buffers.endBatch(CineRenderTypes.glow());
    }

    private void place(Entity e, Vec3 at, float yaw) {
        e.setPos(at.x, at.y, at.z);
        e.xo = at.x;
        e.yo = at.y;
        e.zo = at.z;
        e.xOld = at.x;
        e.yOld = at.y;
        e.zOld = at.z;
        e.setYRot(yaw);
        e.yRotO = yaw;
        if (e instanceof net.minecraft.world.entity.LivingEntity l) {
            l.yBodyRot = yaw;
            l.yBodyRotO = yaw;
            l.yHeadRot = yaw;
            l.yHeadRotO = yaw;
        }
    }

    /** The Builders' dead guard, in their own skins: two files either side of the aisle, climbing out of the floor, eyes lit. */
    private void ranks(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial, float time) {
        float r = rise(time);
        if (r <= 0.01F) return;
        float yaw = yawOf();
        var disp = Minecraft.getInstance().getEntityRenderDispatcher();
        for (int row = 0; row < ROWS; row++) {
            for (int sd = -1; sd <= 1; sd += 2) {
                String type = TYPES[row == ROWS - 1 ? 2 + (sd > 0 ? 1 : 0) : (row + (sd > 0 ? 1 : 0)) % 2];
                Entity actor = Ghost.actor(type, "immortal_rank_" + type);
                if (actor == null) continue;
                if (actor instanceof EntityAbsImmortal ia) ia.setActive(time >= tRank() + 20 && kind != ImmortalBeats.Kind.DEATH);
                // a file after the nearest: in unison, not a machine
                float rr = Mth.clamp(r * 1.2F - row * 0.04F - (sd > 0 ? 0.03F : 0F), 0F, 1F);
                if (rr <= 0.01F) continue;
                Vec3 at = base.add(front.scale(3.8 + row * 2.8)).add(side.scale(sd * 3.9)).add(0, -2.8 * (1 - rr), 0);
                place(actor, at, yaw);
                int light = LightTexture.pack(Mth.clamp((int) (4 + 8 * rr), 0, 15), 6);
                pose.pushPose();
                pose.translate(at.x - cam.x, at.y - cam.y, at.z - cam.z);
                try {
                    disp.getRenderer(actor).render(actor, yaw, partial, pose, buffers, light);
                } catch (Throwable ignored) {
                    // a skeleton that cannot be drawn outside the world: skipped
                }
                pose.popPose();
            }
        }
        buffers.endBatch();
    }

    private int tRank() {
        return switch (kind) { case WAKE -> w.ranks; case STAGE -> s.ranks; case DEATH -> d.ranks; };
    }

    private void inscription(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        int t0 = tScript();
        float alpha = kind == ImmortalBeats.Kind.DEATH
                ? ramp(time, t0 - 6, t0 + 10) * (1F - ramp(time, t0 + 40, t0 + 64))
                : ramp(time, t0 - 6, t0 + 16) * (1F - ramp(time, w.release - 6, w.release + 22));
        if (alpha <= 0.01F) return;
        Vec3 at = text();
        float pulse = 0.65F + 0.35F * Mth.sin(time * 0.285F);
        flare(pose, buffers, cam, GLOW, at, 4.5F, 0F, argb(0.3F * alpha * pulse, GOLD));
        flare(pose, buffers, cam, STAR, at.add(0, 0.4, 0), 2.2F * alpha, time * 0.01F, argb(0.5F * alpha * pulse, 0xFFE8A0));
        RandomSource r = RandomSource.create((long) (time * 2));
        float shake = kind == ImmortalBeats.Kind.DEATH ? 0.12F * ramp(time, t0 + 10, t0 + 50) : 0F;
        Vec3 jit = side.scale((r.nextFloat() - 0.5) * shake).add(0, (r.nextFloat() - 0.5) * shake, 0);
        for (int i = 0; i < LINES.length; i++) {
            float age = time - t0 - i * 12;
            if (kind == ImmortalBeats.Kind.DEATH) age = 60 - (time - t0) * 1.2F - i * 4;
            line(pose, buffers, cam, at.add(0, 0.85 - i * 0.8, 0).add(jit), LINES[i], age, 0xE8C060, alpha);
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

    /** The core in its chest, and the crackle round the whole body as the circle's power pours into it. */
    private void coreFx(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        float k = switch (kind) {
            case WAKE -> ramp(time, w.core, w.core + 24);
            case STAGE -> ramp(time, 0, 20) * (1F - ramp(time, s.release + 30, s.end));
            case DEATH -> 1F - ramp(time, 0, d.circle + 20);
        };
        if (k <= 0.01F) return;
        float flick = 0.85F + 0.15F * Mth.sin(time * 0.9F);
        flare(pose, buffers, cam, STAR, core, 1.3F * k * flick, time * 0.012F, argb(0.75F * k, PALE));
        flare(pose, buffers, cam, STAR, core, 2.2F * k, -time * 0.009F, argb(0.22F * k, CYAN));
        flare(pose, buffers, cam, GLOW, core, 3.5F * k, 0F, argb(0.18F * k, CYAN));
        // the circle's power drunk in: sparks falling from the rim to the chest
        if (kind != ImmortalBeats.Kind.DEATH) {
            VertexConsumer vc = buffers.getBuffer(CineRenderTypes.additive(GLOW));
            RandomSource r = RandomSource.create(99);
            float spd = kind == ImmortalBeats.Kind.WAKE ? 0.02F + 0.03F * ramp(time, w.core, w.release) : 0.04F;
            for (int i = 0; i < 46; i++) {
                double a0 = r.nextDouble() * Math.PI * 2;
                float u = (time * spd + i * 0.137F) % 1F;
                Vec3 from = base.add(Math.cos(a0) * R, 0.2, Math.sin(a0) * R);
                double e = u * u;
                Vec3 p = from.lerp(core, e).add(0, Math.sin(u * Math.PI) * 3.5, 0);
                Draw.billboard(vc, pose, cam, p, 0.22F + 0.1F * (1F - u), 0F, argb(0.9F * k * Mth.sin(u * (float) Math.PI), PALE));
            }
            buffers.endBatch(CineRenderTypes.additive(GLOW));
        }
        // lightning crackling over the frame (the mod's own arcs)
        int n = 4 + (int) (8 * (kind == ImmortalBeats.Kind.WAKE ? ramp(time, w.core, w.release) : 0.8F));
        long seed = (long) (time / 2);
        RandomSource r = RandomSource.create(seed * 977 + 11);
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.additive(ARCS));
        for (int i = 0; i < n; i++) {
            Vec3 p = base.add((r.nextDouble() - 0.5) * 5, 0.3 + r.nextDouble() * height, (r.nextDouble() - 0.5) * 5);
            Draw.billboard(vc, pose, cam, p, 0.7F + r.nextFloat() * 1.0F, r.nextFloat() * 6.28F, argb(0.95F * k, 0xFFFFFF));
        }
        buffers.endBatch(CineRenderTypes.additive(ARCS));
    }

    /** Light columns from the circle's points as it is drunk, and (the wake) up from the floor as it stands. */
    private void columns(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float time) {
        float k = switch (kind) {
            case WAKE -> ramp(time, w.core, w.core + 30) * (1F - ramp(time, w.release + 8, w.release + 50))
                    + ramp(time, w.g3, w.burst) * (1F - ramp(time, w.burst + 4, w.burst + 40));
            case STAGE -> ramp(time, s.ranks, s.ranks + 20) * (1F - ramp(time, s.release + 10, s.release + 50));
            case DEATH -> 0F;
        };
        if (k <= 0.01F) return;
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.glow());
        float spin = time * 0.02F;
        for (int i = 0; i < 10; i++) {
            double a = Math.PI * 2 * i / 10 + spin;
            Vec3 p = base.add(Math.cos(a) * (R - 0.8), 0, Math.sin(a) * (R - 0.8));
            int bot = argb(0.5F * k, CYAN), top = argb(0F, CYAN);
            Draw.quad(vc, pose, cam, p.add(side.scale(0.25)), p.subtract(side.scale(0.25)), p.subtract(side.scale(0.1)).add(0, 12 * k, 0), p.add(side.scale(0.1)).add(0, 12 * k, 0), bot, bot, top, top);
            Draw.quad(vc, pose, cam, p.add(front.scale(0.25)), p.subtract(front.scale(0.25)), p.subtract(front.scale(0.1)).add(0, 12 * k, 0), p.add(front.scale(0.1)).add(0, 12 * k, 0), bot, bot, top, top);
        }
        buffers.endBatch(CineRenderTypes.glow());
    }

    /** A ring racing across the floor, {@code k} ticks old (the mod's ring texture). */
    private void shock(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float k, float speed, int rgb) {
        if (k < 0 || k >= 44) return;
        float r = 1 + k * speed * 1.1F;
        float a = 1F - k / 44F;
        decal(pose, buffers, cam, RING, base.add(0, 0.1, 0), r, 0, argb(0.85F * a, rgb));
        decal(pose, buffers, cam, RING, base.add(0, 0.11, 0), r * 0.82, 0, argb(0.4F * a, rgb));
    }

    /** The mod's spiky burst, lying on the floor round it, blowing out. */
    private void burst(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float k) {
        if (k < -2) return;
        float kk = Math.max(0, k);
        float a = 1F - kk / 30F;
        decal(pose, buffers, cam, BURST, base.add(0, 0.14, 0), 2 + kk * 0.28, kk * 0.03, argb(0.6F * a * a, PALE));
        flare(pose, buffers, cam, STAR, core, 3F * (1F - kk / 40F), kk * 0.05F, argb(0.7F * a, PALE));
    }

    /** The fist's impact: a burst on the floor before it. */
    private void crater(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float k) {
        float kk = Math.max(0, k);
        float a = 1F - kk / 24F;
        decal(pose, buffers, cam, BURST, pt(2.6, 0, 0.12), 1.5 + kk * 0.35, kk * 0.05, argb(0.95F * a, 0xFFD890));
        flare(pose, buffers, cam, STAR, pt(2.6, 0, 0.5), 3F * a, 0F, argb(0.9F * a, 0xFFE8B0));
    }

    /** The uppercut's wake: a column of light thrown up along the line of the fist. */
    private void beam(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float k) {
        float kk = Math.max(0, k);
        float a = 1F - kk / 30F;
        float up = 2F + 20F * Math.min(1F, kk / 6F);
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.glow());
        Vec3 p = pt(1.8, 0, 0);
        int bot = argb(0.9F * a, PALE), top = argb(0F, CYAN);
        double wd = 1.2 * (1 - kk / 40F);
        Draw.quad(vc, pose, cam, p.add(side.scale(wd)), p.subtract(side.scale(wd)), p.subtract(side.scale(wd * 0.3)).add(0, up, 0), p.add(side.scale(wd * 0.3)).add(0, up, 0), bot, bot, top, top);
        Draw.quad(vc, pose, cam, p.add(front.scale(wd)), p.subtract(front.scale(wd)), p.subtract(front.scale(wd * 0.3)).add(0, up, 0), p.add(front.scale(wd * 0.3)).add(0, up, 0), bot, bot, top, top);
        buffers.endBatch(CineRenderTypes.glow());
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        float k = kind == ImmortalBeats.Kind.WAKE ? ramp(time, 0, 40) * (1F - ramp(time, w.release, w.g1)) * 0.5F : 0.2F;
        return new Fog(k, 45, 0.03F, 0.05F, 0.07F);
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
    }
}
