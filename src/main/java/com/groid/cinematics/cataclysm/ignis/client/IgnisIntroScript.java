package com.groid.cinematics.cataclysm.ignis.client;

import com.github.L_Ender.cataclysm.blockentities.AltarOfFire_Block_Entity;
import com.github.L_Ender.cataclysm.entity.AnimationMonster.BossMonsters.Ignis_Entity;
import com.groid.cinematics.cataclysm.ignis.IgnisBeats;
import com.groid.cinematics.cataclysm.ignis.IgnisDirector;
import com.groid.cinematics.client.CineFx;
import com.groid.cinematics.client.CineHud;
import com.groid.cinematics.client.CineScript;
import com.groid.cinematics.client.CineSound;
import com.groid.cinematics.client.SceneCtx;
import com.groid.cinematics.client.Shot;
import com.groid.cinematics.client.fx.CineRenderTypes;
import com.groid.cinematics.client.fx.Draw;
import com.groid.cinematics.client.fx.Ember;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.RandomSource;
import com.groid.cinematics.scene.VoiceBank;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import static com.groid.cinematics.cataclysm.ignis.client.IgnisStage.move;
import static com.groid.cinematics.cataclysm.ignis.client.IgnisStage.ramp;
import static com.groid.cinematics.cataclysm.ignis.client.IgnisStage.rot;

/**
 * The Rekindling: Burning Ashes on the Altar of Fire.
 * <pre>
 *  offer   low by the altar, pushing in: the ashes flare
 *  dark    a crane up over the arena as every fire in it gutters out; the dark closes in
 *  ashes   over your shoulder, in the dark: a heartbeat. "Who dares stir the ashes of the fallen?"
 *  veins   down on the road: a vein of lava races at the camera from the gate; overhead, the cross of roads lighting up
 *          like a sigil; low at the altar as the four meet. "For an age, I have burned within these walls..."
 *  vortex  circling the altar: embers spiral in off the floor into a funnel of fire. "Then let it feed... on you."
 *  ignite  a white flash, the pillar of fire to the sky; wide and low
 *  forged  inside the pillar: Ignis, slumped, white-hot, cooling as the camera pushes in
 *  eyes    his visor, close: his eyes light
 *  rise    he straightens, lifts his sword to the sky, fire runs up the blade
 *  king    orbiting him, low: "I am Ignis. King of the Nether..." the last links part
 *  domain  pulled right back: pillars of fire stand up round the whole horizon. "Every flame in this realm..."
 *  awe     low and close, a wheel of fire turning behind his head, rays, rings of fire across the realm. "Hear it, Nether..."
 *  point   over your shoulder: the sword levelled at you. "Rise, challenger."
 *  burn    wide: "Burn... with me!" and the shield slammed into the floor, the shockwave across the arena
 *  title   IGNIS, The Undying Flame; his theme
 * </pre>
 */
public final class IgnisIntroScript implements CineScript, IgnisStage.Acting {
    static final Component NAME = Component.translatable("cine.groidcinematics.ignis.name");
    static final int NAME_COLOR = 0xFF9A3C;

    private final IgnisBeats.Intro b = new IgnisBeats.Intro();
    @Nullable private List<IgnisFx.Vein> veins;

    // ------------------------------------------------------------------ the camera

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        int t = c.t();
        Vec3 a = c.anchor;
        Ignis_Entity ignis = c.subject() instanceof Ignis_Entity i ? i : null;
        if (t < b.dark) {
            // the offering: low beside the altar, pushing in on the ashes
            double k = t / (double) b.dark;
            return new Shot(c.at(3.6 - 1.0 * k, 1.4, 0.6), a.add(0, 1.05, 0), 46 - 4 * (float) k, t <= 0);
        }
        if (t < b.ashes) {
            // the fires die: craning up and back over the arena
            double k = smooth((t - b.dark) / (double) (b.ashes - b.dark));
            return new Shot(c.at(9 + 9 * k, -5 - 2 * k, 3 + 10 * k), a.add(0, 1, 0), 70, near(t, b.dark));
        }
        if (t < b.veins) {
            // in the dark, over your shoulder
            double k = (t - b.ashes) / (double) (b.veins - b.ashes);
            return IgnisFx.overShoulder(c, a.add(0, 1.2, 0), 2.6 - 0.5 * k, 54, near(t, b.ashes));
        }
        if (t < b.veins + 34) {
            // down on the road, the vein racing in at the camera from its gate
            double k = (t - b.veins) / 34.0;
            Vec3 road = veinDir(c, 0);
            Vec3 side = new Vec3(-road.z, 0, road.x);
            Vec3 eye = a.add(road.scale(4.5 + 2 * k)).add(side.scale(1.3)).add(0, 0.55, 0);
            return new Shot(eye, a.add(road.scale(30)).add(0, 1.0, 0), 58, 0, near(t, b.veins));
        }
        if (t < b.veins + 72) {
            // overhead: the cross of roads lighting up like a sigil, turning slowly
            double k = (t - b.veins - 34) / 38.0;
            Vec3 off = c.front.scale(-7).yRot((float) Math.toRadians(25 * k));
            return new Shot(a.add(off).add(0, 34 - 3 * k, 0), a, 72, 0, near(t, b.veins + 34));
        }
        if (t < b.vortex) {
            // low at the altar as the four veins meet in it
            double k = (t - b.veins - 72) / (double) Math.max(1, b.vortex - b.veins - 72);
            return new Shot(c.at(6.0 - 1.2 * k, -2.6, 0.9), a.add(0, 0.6, 0), 56, 0, near(t, b.veins + 72));
        }
        if (t < b.ignite) {
            // circling the altar as the vortex winds in, rising
            double k = (t - b.vortex) / (double) (b.ignite - b.vortex);
            double ang = 35 + 110 * k;
            double r = t < b.feed ? 12 : 12 - 3.5 * smooth((t - b.feed) / (double) (b.ignite - b.feed));
            Vec3 eye = a.add(c.front.yRot((float) Math.toRadians(ang)).scale(r)).add(0, 2.2 + 4 * k, 0);
            return new Shot(eye, a.add(0, 2 + 2.5 * k, 0), 62 - 8 * (float) k, near(t, b.vortex));
        }
        if (t < b.forged) {
            // the pillar goes up: wide and low
            return new Shot(c.at(19, 3.5, 1.2), a.add(0, 9, 0), 76, near(t, b.ignite));
        }
        Vec3 heart = ignis != null ? IgnisStage.heartOr(ignis) : a.add(0, 3.5, 0);
        Vec3 head = ignis != null ? IgnisStage.headOr(ignis) : a.add(0, 4.5, 0);
        if (t < b.eyes) {
            // in the pillar: low, looking up at him, pushing in
            double k = smooth((t - b.forged) / (double) (b.eyes - b.forged));
            return new Shot(c.at(7.5 - 2.5 * k, 2.6 - 0.8 * k, 0.7), heart.add(0, 0.3, 0), 52 - 6 * (float) k, near(t, b.forged));
        }
        if (t < b.rise) {
            // his visor, close: his eyes light
            double k = (t - b.eyes) / (double) (b.rise - b.eyes);
            Vec3 f = IgnisFx.facing(ignis, c);
            return new Shot(head.add(f.scale(3.0 - 0.6 * k)).add(0, -0.15, 0), head, 34 - 4 * (float) k, near(t, b.eyes));
        }
        if (t < b.king) {
            // he rises and lifts his sword: from low at his side, the camera tilting up after the blade
            double k = smooth((t - b.rise) / (double) (b.king - b.rise));
            Vec3 look = heart.lerp(ignis != null ? IgnisStage.tipOr(ignis) : head, 0.45 * ramp(t, b.rise + 20, b.raise));
            return new Shot(c.at(8.5 - 1.5 * k, -4.5, 0.9), look, 62, near(t, b.rise));
        }
        Vec3 f = IgnisFx.facing(ignis, c);
        if (t < b.domain) {
            // "I am Ignis": low, circling him, the sword high; he fills the frame
            double k = (t - b.king) / (double) (b.domain - b.king);
            Vec3 eye = heart.add(f.yRot((float) Math.toRadians(-70 + 150 * k)).scale(11.5 - 2.5 * k)).add(0, -2.4 + 1.6 * k, 0);
            return new Shot(eye, head.add(0, 1.4 + 0.8 * k, 0), 58 - 6 * (float) k, near(t, b.king));
        }
        if (t < b.awe) {
            // "Every flame in this realm": right back and high, him small and burning in the middle as the horizon rises
            double k = smooth((t - b.domain) / (double) (b.awe - b.domain));
            Vec3 eye = a.add(f.yRot((float) Math.toRadians(30 - 40 * k)).scale(15 + 15 * k)).add(0, 4 + 13 * k, 0);
            return new Shot(eye, a.add(0, 7 + 4 * k, 0), 78 - 10 * (float) k, near(t, b.domain));
        }
        if (t < b.point) {
            // "Hear it, Nether": low and close in front of him, a slow push through the wheel of fire
            double k = smooth((t - b.awe) / (double) (b.point - b.awe));
            Vec3 eye = head.add(f.yRot((float) Math.toRadians(-8 + 16 * k)).scale(10.5 - 3.5 * k)).add(0, -4.2 + 1.2 * k, 0);
            return new Shot(eye, head.add(0, 0.9, 0), 50 - 8 * (float) k, near(t, b.awe));
        }
        if (t < b.burn) {
            // the sword levelled at you: over your shoulder
            double k = (t - b.point) / (double) (b.burn - b.point);
            return IgnisFx.overShoulder(c, head, 2.3 - 0.4 * k, 50, near(t, b.point));
        }
        if (t < b.title) {
            // wide, from the side: "Burn... with me!" and the shield comes down
            double k = (t - b.burn) / (double) (b.title - b.burn);
            return new Shot(c.at(6 - 1 * k, -13 + 1.5 * k, 2.4), a.add(0, 2.6, 0), 66, near(t, b.burn));
        }
        // his name: a slow push on him, a little below his eyes
        double k = smooth((t - b.title) / (double) (b.end - b.title));
        return new Shot(c.at(11 - 2.5 * k, 0.8, 1.8), head.add(0, -0.7, 0), 54 - 4 * (float) k, near(t, b.title));
    }

    /** Road i's direction (0 = towards the summoner, then round). */
    private Vec3 veinDir(SceneCtx c, int i) {
        if (veins == null) veins = IgnisFx.veins(c);
        return veins.get(i).dir();
    }

    @Override
    public boolean showSelf(SceneCtx c) {
        int t = c.t();
        return (t >= b.ashes && t < b.veins) || (t >= b.point && t < b.burn) || (t >= b.domain && t < b.awe);
    }

    // ------------------------------------------------------------------ his body

    @Override
    public void act(SceneCtx c, Ignis_Entity e, IgnisPoseModel m, float time) {
        // slumped in the pillar like an empty suit of armour, until his eyes light
        float dormant = 1F - ramp(time, b.eyes + 14, b.rise + 22);
        float lift = ramp(time, b.eyes + 6, b.eyes + 26) * dormant;
        move(m, "root", dormant, 0, 8, 0);
        rot(m, "root", dormant, 12, 0, 0);
        rot(m, "upperbody", dormant, 32, 0, 0);
        rot(m, "head", dormant, 38, 0, 6);
        rot(m, "head", lift, -22, 0, 0);
        rot(m, "right_arm_joint", dormant, -30, 0, 8);
        rot(m, "right_hand", dormant, 10, 0, 0);
        rot(m, "sword", dormant, 60, 0, 0);
        rot(m, "left_arm_joint", dormant, -30, 0, -8);
        rot(m, "left_hand", dormant, 10, 0, 0);
        // the sword to the sky
        float raise = ramp(time, b.rise + 16, b.raise + 4) * (1F - ramp(time, b.point - 8, b.point + 8));
        rot(m, "right_arm_joint", raise, -165, 0, 10);
        rot(m, "right_hand", raise, -10, 0, 0);
        rot(m, "sword", raise, 75, 0, 0);
        rot(m, "upperbody", raise, -10, 0, 0);
        rot(m, "head", raise, -22, 0, 0);
        rot(m, "left_arm_joint", raise, -20, 0, -25);
        // the King: head back, chest out, the shield hand lifted to the sky
        float king = ramp(time, b.king + 6, b.king + 30) * (1F - ramp(time, b.point - 8, b.point + 8));
        float crown = ramp(time, b.awe - 6, b.awe + 14) * (1F - ramp(time, b.point - 8, b.point + 8));
        rot(m, "upperbody", king, -6, -8, 0);
        rot(m, "head", king, -10, 0, 0);
        rot(m, "left_arm_joint", king, -35, 0, -18);
        rot(m, "upperbody", crown, -10, 0, 0);
        rot(m, "head", crown, -12, 0, 0);
        rot(m, "left_arm_joint", crown, -80, 0, -30);
        rot(m, "right_arm_joint", crown, -8, 0, 0);
        move(m, "root", crown, 0, -4, 0);
        // levelled at you
        float point = ramp(time, b.point - 8, b.point + 8) * (1F - ramp(time, b.burn, b.burn + 8));
        rot(m, "right_arm_joint", point, -80, 0, 5);
        rot(m, "sword", point, 80, 0, 0);
        rot(m, "upperbody", point, 5, -15, 0);
        rot(m, "head", point, 4, 0, 0);
        rot(m, "left_arm_joint", point, -10, 0, -15);
        // the shield up, then slammed into the floor
        float windup = ramp(time, b.burn + 2, b.slam - 3) * (1F - ramp(time, b.slam - 3, b.slam));
        rot(m, "left_arm_joint", windup, -110, 0, -10);
        rot(m, "upperbody", windup, -14, 10, 0);
        rot(m, "head", windup, -6, 0, 0);
        float impact = ramp(time, b.slam - 3, b.slam) * (1F - ramp(time, b.slam + 8, b.slam + 30));
        rot(m, "left_arm_joint", impact, -35, 0, 0);
        rot(m, "upperbody", impact, 30, 12, 0);
        move(m, "root", impact, 0, 5, 0);
        rot(m, "root", impact, 8, 0, 0);
        rot(m, "head", impact, 18, 0, 0);
    }

    @Override
    public IgnisStage.Look look(SceneCtx c, Ignis_Entity e, float time) {
        float white = 1F - ramp(time, b.forged + 12, b.eyes + 16);
        // his eyes light with a flare, settle, and burn brighter while he speaks
        float eyes = ramp(time, b.eyes + 8, b.eyes + 11) * (1.0F - 0.45F * ramp(time, b.eyes + 12, b.eyes + 30));
        eyes += 0.5F * speaking(time);
        float heart = (1F - ramp(time, b.eyes, b.rise + 10)) * (0.55F + 0.15F * Mth.sin(time * 0.7F)) * ramp(time, b.forged - 4, b.forged + 6);
        // his heart a furnace once the realm answers
        heart += (0.8F + 0.2F * Mth.sin(time * 0.9F)) * ramp(time, b.domain, b.awe) * (1F - ramp(time, b.point, b.point + 20));
        return new IgnisStage.Look(white, 1, 0, Math.min(1.2F, eyes), 0xFFC66A, heart, 0xFFD27A, 0);
    }

    private float speaking(float time) {
        float v = Math.max(VoiceBank.level(IgnisBeats.BANK, "intro_rise", time - b.point), VoiceBank.level(IgnisBeats.BANK, "intro_burn", time - b.burn));
        v = Math.max(v, VoiceBank.level(IgnisBeats.BANK, "intro_king", time - b.king));
        v = Math.max(v, VoiceBank.level(IgnisBeats.BANK, "intro_domain", time - b.domain));
        return Math.max(v, VoiceBank.level(IgnisBeats.BANK, "intro_return", time - b.awe));
    }

    // ------------------------------------------------------------------ cues

    @Override
    public void tick(SceneCtx c, int t) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Vec3 a = c.anchor;
        RandomSource rnd = c.random(t);
        Ignis_Entity ignis = c.subject() instanceof Ignis_Entity i ? i : null;
        if (veins == null) veins = IgnisFx.veins(c);
        IgnisShackles.tick(c, t, b, rnd, ignis);
        // the altar's own countdown, held to the same beat as on the server
        if (t <= b.ignite && mc.level.getBlockEntity(BlockPos.containing(a)) instanceof AltarOfFire_Block_Entity alt && alt.summoningthis) {
            alt.summoningticks = Math.min(alt.summoningticks, IgnisDirector.holdAltar(b, t));
        }
        if (t == 0) {
            CineSound.at("minecraft:item.firecharge.use", a, 2, 0.7F);
            CineSound.at("minecraft:block.respawn_anchor.charge", a, 2, 0.6F);
            IgnisFx.burst(a.add(0, 1.1, 0), 14, 0.12F, 0.12F, rnd, false);
        }
        if (t < b.dark && t % 3 == 0) {
            Ember.drift(a.add(rnd.nextFloat() - 0.5, 1.1, rnd.nextFloat() - 0.5), new Vec3(0, 0.04 + rnd.nextFloat() * 0.05, 0), "minecraft:flame", 30, 0.18F, 0xFFFFFF, 1);
        }
        if (t == b.dark) {
            CineSound.flat("minecraft:block.fire.extinguish", 1.6F, 0.55F);
            CineSound.flat("minecraft:block.beacon.deactivate", 1.4F, 0.5F);
        }
        if (t == b.dark + 6) CineSound.flat("minecraft:block.fire.extinguish", 1.2F, 0.75F);
        if (t >= b.dark + 12 && t < b.veins && (t - b.dark - 12) % 22 == 0) CineSound.flat("minecraft:entity.warden.heartbeat", 1.3F, 0.75F);
        CineFx.vignette(t >= b.dark && t < b.ignite ? 0.6F : t < b.title ? 0.3F : 0);
        if (t == b.ashes) CineSound.line(IgnisBeats.BANK, "intro_ashes", a.add(0, 3, 0), NAME, NAME_COLOR);
        // the gates catch, one after another, and their veins run in
        for (int i = 0; i < 4; i++) {
            if (t == b.veins + i * 7) {
                Vec3 g = gate(c, i);
                IgnisFx.burst(g, 40, 0.35F, 0.35F, rnd, false);
                CineSound.at("minecraft:item.firecharge.use", g, 4, 0.6F);
                CineSound.at("minecraft:block.lava.extinguish", g, 3, 0.5F);
            }
        }
        if (t > b.veins && t < b.ignite && t % 5 == 0) {
            // the veins hiss and spit along their length
            IgnisFx.Vein v = veins.get(rnd.nextInt(4));
            Vec3 p = v.points().get(rnd.nextInt(v.points().size()));
            if (p != null) {
                CineSound.at("minecraft:block.lava.pop", p, 2, 0.6F + rnd.nextFloat() * 0.3F);
                Ember.drift(p, new Vec3(0, 0.08, 0), "minecraft:lava", 24, 0.14F, 0xFFFFFF, 1);
            }
        }
        if (t == b.age) CineSound.line(IgnisBeats.BANK, "intro_age", a.add(0, 3, 0), NAME, NAME_COLOR);
        if (t == b.veins + 70) {
            CineSound.flat("cataclysm:ignis_earthquake", 1.0F, 0.8F);
            CineFx.shake(a, 30, 0.35F, 30);
            IgnisFx.burst(a.add(0, 1.1, 0), 30, 0.25F, 0.25F, rnd, false);
        }
        // the vortex: embers lifted off the floor and wound in
        if (t >= b.vortex && t < b.ignite) {
            float k = (t - b.vortex) / (float) (b.ignite - b.vortex);
            if (t == b.vortex) CineSound.at("minecraft:block.portal.trigger", a.add(0, 2, 0), 3, 0.55F);
            if ((t - b.vortex) % 16 == 0) CineSound.at("minecraft:entity.blaze.ambient", a.add(0, 2, 0), 3, 0.5F + 0.3F * k);
            int n = 2 + (int) (k * 7);
            for (int i = 0; i < n; i++) {
                double ang = rnd.nextDouble() * Math.PI * 2, r = 9 + rnd.nextDouble() * 9;
                Vec3 p = a.add(Math.cos(ang) * r, 0.3 + rnd.nextDouble() * 2.5, Math.sin(ang) * r);
                Ember.spiral(p, a.add(0, 0.6, 0), 1.2 + rnd.nextDouble(), 2 + rnd.nextDouble() * 5,
                        rnd.nextFloat() < 0.2F ? "minecraft:lava" : "minecraft:flame", 34 + rnd.nextInt(18), 0.3F + rnd.nextFloat() * 0.3F, 0xFFFFFF, 1);
            }
        }
        if (t == b.feed) CineSound.line(IgnisBeats.BANK, "intro_feed", a.add(0, 3, 0), NAME, NAME_COLOR);
        if (t == b.ignite) {
            CineFx.flash(0xFFE6B8, 1.0F, 0.055F);
            CineFx.shake(a, 45, 1.3F, 34);
            CineSound.flat("minecraft:entity.generic.explode", 1.6F, 0.6F);
            CineSound.flat("cataclysm:flame_burst", 1.6F, 0.8F);
            CineSound.flat("minecraft:entity.lightning_bolt.thunder", 1.0F, 0.6F);
            IgnisFx.burst(a.add(0, 1, 0), 90, 0.9F, 0.8F, rnd, false);
        }
        if (t > b.ignite && t < b.eyes + 24 && (t - b.ignite) % 9 == 0) {
            CineSound.at("minecraft:block.fire.ambient", a.add(0, 3, 0), 4, 0.5F);
            CineSound.at("minecraft:entity.blaze.burn", a.add(0, 3, 0), 3, 0.5F);
        }
        if (t > b.ignite && t < b.eyes + 20) {
            // sparks shot up the pillar
            for (int i = 0; i < 3; i++) {
                double ang = rnd.nextDouble() * Math.PI * 2;
                Ember.drift(a.add(Math.cos(ang) * 2.2, 0.5, Math.sin(ang) * 2.2), new Vec3(0, 0.6 + rnd.nextDouble() * 0.5, 0), "minecraft:flame", 40, 0.4F, 0xFFFFFF, 1);
            }
        }
        if (t == b.eyes + 8) {
            CineSound.flat("minecraft:block.beacon.power_select", 1.2F, 0.7F);
            CineSound.flat("minecraft:entity.blaze.shoot", 1.2F, 0.5F);
            CineFx.flash(0xFFB050, 0.25F, 0.08F);
        }
        if (t == b.eyes + 22) {
            CineSound.at("minecraft:block.fire.extinguish", a.add(0, 3, 0), 3, 0.6F);
            for (int i = 0; i < 40; i++) {
                double ang = rnd.nextDouble() * Math.PI * 2, r = rnd.nextDouble() * 3;
                Ember.drift(a.add(Math.cos(ang) * r, 2 + rnd.nextDouble() * 10, Math.sin(ang) * r), new Vec3(0, -0.05, 0), "minecraft:flame", 30, 0.35F, 0xFFFFFF, 1);
            }
        }
        if (t == b.rise + 4 && ignis != null) {
            CineSound.at("cataclysm:ignis_ambient", IgnisStage.headOr(ignis), 3, 0.8F);
            CineSound.at("minecraft:item.armor.equip_netherite", IgnisStage.heartOr(ignis), 3, 0.5F);
        }
        if (t == b.raise && ignis != null) {
            CineSound.at("minecraft:item.firecharge.use", IgnisStage.tipOr(ignis), 3, 0.6F);
            CineSound.at("minecraft:entity.blaze.shoot", IgnisStage.tipOr(ignis), 3, 0.6F);
        }
        if (t >= b.raise - 6 && t < b.point + 4 && ignis != null && IgnisStage.swordHilt != null) {
            // fire running up the blade
            Vec3 hilt = IgnisStage.swordHilt, tip = IgnisStage.tipOr(ignis);
            float up = Math.min(1F, (t - b.raise + 6) / 10F);
            for (int i = 0; i < 4; i++) {
                Vec3 p = hilt.lerp(tip, rnd.nextFloat() * up);
                Ember.drift(p, new Vec3((rnd.nextFloat() - 0.5) * 0.04, 0.05 + rnd.nextFloat() * 0.05, (rnd.nextFloat() - 0.5) * 0.04), "minecraft:flame", 14 + rnd.nextInt(10), 0.3F, 0xFFFFFF, 1);
            }
        }
        if (t == b.king && ignis != null) CineSound.line(IgnisBeats.BANK, "intro_king", IgnisStage.headOr(ignis), NAME, NAME_COLOR);
        if (t == b.domain) CineSound.line(IgnisBeats.BANK, "intro_domain", ignis != null ? IgnisStage.headOr(ignis) : a.add(0, 5, 0), NAME, NAME_COLOR);
        if (t == b.awe) CineSound.line(IgnisBeats.BANK, "intro_return", ignis != null ? IgnisStage.headOr(ignis) : a.add(0, 5, 0), NAME, NAME_COLOR);
        // the realm answers: each pillar of the horizon stands up with a roar through the floor
        if (t >= b.domain && t < b.domain + HORIZON * 3 + 6 && (t - b.domain) % 3 == 0 && (t - b.domain) / 3 < HORIZON) {
            Vec3 p = horizon(c, (t - b.domain) / 3);
            CineSound.at("cataclysm:flame_burst", p, 6, 0.5F + rnd.nextFloat() * 0.2F);
            CineSound.at("minecraft:block.lava.extinguish", p, 5, 0.4F);
            CineFx.shake(a, 60, 0.35F, 8);
            IgnisFx.burst(p, 24, 0.6F, 0.8F, rnd, false);
        }
        if (t == b.domain) {
            CineSound.flat("minecraft:entity.wither.ambient", 1.0F, 0.5F);
            CineSound.flat("cataclysm:ignis_earthquake", 1.0F, 0.6F);
        }
        if (t >= b.domain && t < b.point && t % 6 == 0) CineFx.shake(a, 60, 0.18F + 0.2F * ramp(t, b.domain, b.awe), 8);
        if (t >= b.domain && t < b.point + 20 && t % 14 == 0) CineSound.flat("minecraft:entity.warden.heartbeat", 0.9F, 0.5F);
        // the beat of the King's return: three blows, each a ring across the realm
        for (int i = 0; i < 3; i++) {
            if (t == b.awe + i * 14) {
                CineSound.flat("minecraft:entity.generic.explode", 1.4F, 0.55F - 0.05F * i);
                CineSound.flat("cataclysm:sword_stomp", 1.3F, 0.7F);
                CineSound.flat("minecraft:block.bell.resonate", 0.9F, 0.4F + 0.1F * i);
                CineFx.shake(a, 90, 1.1F, 24);
                CineFx.flash(i == 0 ? 0xFFE6B8 : 0xFF9A40, i == 0 ? 0.7F : 0.3F, 0.06F);
                IgnisFx.burst(a.add(0, 1, 0), 60, 1.0F, 0.6F, rnd, false);
            }
        }
        // his aura: flame wheeling off him in sheets, ash and sparks lifting from the whole arena
        if (ignis != null && t >= b.king && t < b.title + 40) {
            Vec3 hc = IgnisStage.heartOr(ignis);
            float k = ramp(t, b.king, b.awe);
            int n = 1 + (int) (3 * k);
            for (int i = 0; i < n; i++) {
                double ang = rnd.nextDouble() * Math.PI * 2, r = 2.2 + rnd.nextDouble() * 2.2;
                Ember.drift(hc.add(Math.cos(ang) * r, (rnd.nextDouble() - 0.6) * 4, Math.sin(ang) * r), new Vec3(Math.cos(ang) * 0.12, 0.1 + rnd.nextDouble() * 0.15, Math.sin(ang) * 0.12),
                        rnd.nextFloat() < 0.2F ? "minecraft:lava" : "minecraft:flame", 24 + rnd.nextInt(16), 0.18F + rnd.nextFloat() * 0.2F, 0xFFFFFF, 0.8F);
            }
        }
        if (t >= b.domain && t < b.title + 30) {
            for (int i = 0; i < 3; i++) {
                double ang = rnd.nextDouble() * Math.PI * 2, r = 4 + rnd.nextDouble() * 40;
                Ember.drift(a.add(Math.cos(ang) * r, 0.3, Math.sin(ang) * r), new Vec3(0, 0.25 + rnd.nextDouble() * 0.3, 0), "minecraft:flame", 50, 0.3F, 0xFFFFFF, 1);
            }
        }
        if (t == b.point && ignis != null) CineSound.line(IgnisBeats.BANK, "intro_rise", IgnisStage.headOr(ignis), NAME, NAME_COLOR);
        if (t == b.burn && ignis != null) CineSound.line(IgnisBeats.BANK, "intro_burn", IgnisStage.headOr(ignis), NAME, NAME_COLOR);
        if (t == b.slam) {
            Vec3 at = ignis != null ? IgnisStage.shieldOr(ignis) : a;
            Vec3 floor = new Vec3(at.x, a.y, at.z);
            CineSound.flat("cataclysm:sword_stomp", 1.6F, 0.8F);
            CineSound.flat("minecraft:entity.generic.explode", 1.2F, 0.75F);
            CineSound.at("minecraft:block.anvil.land", at, 3, 0.5F);
            CineFx.shake(a, 50, 1.4F, 30);
            CineFx.flash(0xFF9A40, 0.45F, 0.07F);
            for (int i = 0; i < 70; i++) {
                double ang = rnd.nextDouble() * Math.PI * 2;
                Vec3 v = new Vec3(Math.cos(ang), 0, Math.sin(ang)).scale(0.5 + rnd.nextDouble() * 0.5).add(0, 0.05 + rnd.nextDouble() * 0.15, 0);
                Ember.drift(floor.add(0, 0.3, 0), v, rnd.nextFloat() < 0.3F ? "minecraft:lava" : "minecraft:flame", 22 + rnd.nextInt(12), 0.35F, 0xFFFFFF, 1);
            }
            for (int i = 0; i < 24; i++) {
                double ang = rnd.nextDouble() * Math.PI * 2;
                Ember.drift(floor.add(Math.cos(ang) * 1.5, 0.3, Math.sin(ang) * 1.5), new Vec3(Math.cos(ang) * 0.25, 0.12, Math.sin(ang) * 0.25),
                        "minecraft:big_smoke_" + rnd.nextInt(12), 50, 1.4F, 0x403028, 0.7F);
            }
        }
        if (t == b.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.ignis.title"),
                    Component.translatable("cine.groidcinematics.ignis.epithet"), 0xFFE08A, 0xFF4A10, 14, 58, 24));
            CineSound.flat("minecraft:entity.wither.spawn", 0.55F, 0.75F);
            CineSound.flat("minecraft:block.bell.resonate", 0.8F, 0.5F);
        }
        // embers on the air from the moment the veins are lit
        if (t > b.veins && t % 2 == 0) {
            double ang = rnd.nextDouble() * Math.PI * 2, r = 3 + rnd.nextDouble() * 20;
            Ember.drift(a.add(Math.cos(ang) * r, 0.5 + rnd.nextDouble() * 3, Math.sin(ang) * r), new Vec3(0, 0.03 + rnd.nextDouble() * 0.04, 0),
                    "minecraft:flame", 60, 0.15F, 0xFFFFFF, 0.8F);
        }
    }

    /** The gate at the end of road i, on the floor. */
    private Vec3 gate(SceneCtx c, int i) {
        Vec3 d = veinDir(c, i);
        Vec3 p = c.anchor.add(d.scale(IgnisFx.GATE));
        double y = IgnisFx.floor(Minecraft.getInstance().level, p.x, p.z, c.anchor.y);
        return new Vec3(p.x, Double.isNaN(y) ? c.anchor.y : y, p.z);
    }

    // ------------------------------------------------------------------ the world

    @Override
    public void render(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        if (veins == null) veins = IgnisFx.veins(c);
        float time = c.time(partial);
        Vec3 a = c.anchor;
        float[] run = new float[4];
        for (int i = 0; i < 4; i++) run[i] = ramp(time, b.veins + i * 7, b.veins + i * 7 + 64);
        float glow = 1F + 0.8F * (ramp(time, b.ignite - 2, b.ignite + 2) - ramp(time, b.ignite + 4, b.ignite + 40)) - 0.4F * ramp(time, b.eyes, b.rise);
        glow *= 1F - ramp(time, b.title + 30, b.end);
        IgnisFx.drawVeins(veins, run, glow, 0, time, ps, buffers, cam);
        float vk = ramp(time, b.vortex, b.ignite);
        float va = ramp(time, b.vortex, b.vortex + 24) * (1F - ramp(time, b.ignite - 2, b.ignite + 3));
        IgnisFx.drawVortex(a, vk, va, time, ps, buffers, cam);
        double h = 52 * ramp(time, b.ignite, b.ignite + 7);
        double r = 2.6 * (1 - 0.75 * ramp(time, b.eyes + 10, b.eyes + 30)) + 0.6 * (1 - ramp(time, b.ignite, b.ignite + 10));
        float pa = 1F - ramp(time, b.eyes + 12, b.eyes + 32);
        IgnisFx.drawPillar(a, h, r, pa, 0, time, ps, buffers, cam);
        Ignis_Entity ignis = c.subject() instanceof Ignis_Entity i ? i : null;
        Vec3 at = ignis != null ? IgnisStage.shieldOr(ignis) : a;
        IgnisFx.drawShockwave(new Vec3(at.x, a.y, at.z), time - b.slam, 34, 34, 0, ps, buffers, cam);
        IgnisShackles.render(c, ps, buffers, cam, time, b, ignis);
        kingdom(c, ps, buffers, cam, time, ignis);
    }

    // ------------------------------------------------------------------ the King's return

    private static final int HORIZON = 18;
    @Nullable private Vec3[] horizon;

    /** The i-th pillar of the horizon, on the floor: a ring of varying radius round the arena. */
    private Vec3 horizon(SceneCtx c, int i) {
        if (horizon == null) {
            horizon = new Vec3[HORIZON];
            RandomSource r = RandomSource.create(77);
            for (int j = 0; j < HORIZON; j++) {
                double ang = Math.PI * 2 * (j * 7 % HORIZON) / HORIZON + r.nextDouble() * 0.2, rad = 34 + r.nextDouble() * 22;
                Vec3 p = c.anchor.add(Math.cos(ang) * rad, 0, Math.sin(ang) * rad);
                double y = IgnisFx.floor(Minecraft.getInstance().level, p.x, p.z, c.anchor.y);
                horizon[j] = new Vec3(p.x, Double.isNaN(y) ? c.anchor.y : y, p.z);
            }
        }
        return horizon[i];
    }

    /** Pillars standing round the horizon, the wheel of fire behind his head, rays, rings across the realm. */
    private void kingdom(SceneCtx c, PoseStack ps, MultiBufferSource.BufferSource buffers, Vec3 cam, float time, @Nullable Ignis_Entity ignis) {
        if (time < b.domain - 2) return;
        float away = 1F - ramp(time, b.title + 20, b.title + 80);
        if (away <= 0.01F) return;
        for (int i = 0; i < HORIZON; i++) {
            float up = ramp(time, b.domain + i * 3, b.domain + i * 3 + 14);
            float flick = 0.85F + 0.15F * Mth.sin(time * 0.3F + i);
            IgnisFx.drawPillar(horizon(c, i), 70 * up, 2.4 + 1.2 * ((i * 5) % 3), up * flick * away, 0, time + i * 9, ps, buffers, cam);
        }
        // rings across the realm
        IgnisFx.drawShockwave(new Vec3(c.anchor.x, c.anchor.y, c.anchor.z), time - b.domain, 60, 60, 0, ps, buffers, cam);
        for (int i = 0; i < 3; i++) IgnisFx.drawShockwave(c.anchor, time - (b.awe + i * 14), 70 + 10 * i, 56, 0, ps, buffers, cam);
        if (ignis == null) return;
        Vec3 head = IgnisStage.headOr(ignis), heart = IgnisStage.heartOr(ignis);
        Vec3 f = IgnisFx.facing(ignis, c);
        Vec3 side = new Vec3(-f.z, 0, f.x);
        float wheel = ramp(time, b.king + 20, b.awe + 10) * away;
        if (wheel <= 0.01F) return;
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.glow());
        Vec3 ctr = head.add(0, 0.5, 0).subtract(f.scale(1.6));
        double spin = time * 0.012;
        for (int ring = 0; ring < 3; ring++) {
            double rad = 2.6 + 1.7 * ring + 0.25 * Mth.sin(time * 0.1F + ring);
            int seg = 72, dash = ring == 1 ? 3 : 1;
            float aa = wheel * (ring == 0 ? 0.95F : 0.6F);
            int col = IgnisFx.color(aa, 0, 0.7F - 0.2F * ring);
            for (int j = 0; j < seg; j++) {
                if (ring == 1 && j % dash == 2) continue;
                double a0 = Math.PI * 2 * j / seg + spin * (ring == 1 ? -1.7 : 1), a1 = Math.PI * 2 * (j + 1) / seg + spin * (ring == 1 ? -1.7 : 1);
                Vec3 p0 = ctr.add(side.scale(Math.cos(a0) * rad)).add(0, Math.sin(a0) * rad, 0), p1 = ctr.add(side.scale(Math.cos(a1) * rad)).add(0, Math.sin(a1) * rad, 0);
                Draw.strip(vc, ps, cam, p0, p1, ring == 0 ? 0.28 : 0.16, col, col);
            }
        }
        // spokes, turning, and a sun-ray fan behind him
        for (int j = 0; j < 16; j++) {
            double ang = Math.PI * 2 * j / 16 + spin * 1.4;
            double r0 = 2.7, r1 = j % 2 == 0 ? 7.4 : 5.2;
            Vec3 p0 = ctr.add(side.scale(Math.cos(ang) * r0)).add(0, Math.sin(ang) * r0, 0), p1 = ctr.add(side.scale(Math.cos(ang) * r1)).add(0, Math.sin(ang) * r1, 0);
            Draw.strip(vc, ps, cam, p0, p1, 0.2, IgnisFx.color(wheel * 0.7F, 0, 0.8F), IgnisFx.color(0, 0, 0));
        }
        float rays = ramp(time, b.awe - 10, b.awe + 8) * away;
        for (int j = 0; j < 14; j++) {
            double ang = Math.PI * 2 * j / 14 + time * 0.004;
            Vec3 d = new Vec3(Math.cos(ang), 0.15 + 0.5 * ((j * 3) % 5) / 4.0, Math.sin(ang)).normalize();
            Draw.strip(vc, ps, cam, heart, heart.add(d.scale(26 + (j % 3) * 8)), 0.9, IgnisFx.color(rays * 0.5F, 0, 1F), IgnisFx.color(0, 0, 0));
        }
        buffers.endBatch(CineRenderTypes.glow());
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        float k = ramp(time, b.dark, b.dark + 26) * (1F - 0.35F * ramp(time, b.veins, b.vortex)) * (1F - 0.75F * ramp(time, b.ignite, b.ignite + 24))
                * (1F - ramp(time, b.title, b.end));
        float warm = ramp(time, b.ignite - 2, b.ignite + 10);
        k *= 1F + 0.0F;
        return new Fog(k, 24 + 26 * warm, Mth.lerp(warm, 0.06F, 0.30F), Mth.lerp(warm, 0.012F, 0.09F), 0.0F);
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
    }

    private static boolean near(int t, int at) {
        return t == at;
    }

    private static double smooth(double k) {
        return IgnisFx.smooth(k);
    }
}
