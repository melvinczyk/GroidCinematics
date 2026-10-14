package com.groid.cinematics.legendary.paladin.client;

import com.groid.cinematics.client.CineFx;
import com.groid.cinematics.client.CineHud;
import com.groid.cinematics.client.CineScript;
import com.groid.cinematics.client.SceneCtx;
import com.groid.cinematics.client.Shot;
import com.groid.cinematics.client.fx.Ghost;
import com.groid.cinematics.legendary.paladin.PaladinBeats;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.Animations.PossessedArmor.PossessedPaladin.NewPosessedPaladinAnimations;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.Animations.PossessedArmor.PossessedPaladin.PossessedPaladinAnimations4;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.IAnimatedBoss.PossessedPaladin.PossessedPaladinEntity;
import org.jetbrains.annotations.Nullable;

import static com.groid.cinematics.legendary.paladin.client.PaladinFx.*;

/**
 * Released (see {@link PaladinBeats.Death}): he dies and the mod's own death animation is held while ours plays. The curse is gone
 * with the body — only Orion speaks, and he is free (the mod's own "I.. / ..Am Free..", verbatim). His soul rises out of the wreck
 * in his own true skin (the mod's paladin_of_justice) and thanks the warrior. His knights stand up out of the dark round him, still
 * charred, still marching for Helvar, and he asks the warrior to give them the same rest. For a breath they are gold again and kneel
 * to their warden, and the man remembers the name of his kingdom. The crypt's lamps come back to life, gold, and the title stands.
 */
public final class PaladinDeathScript implements CineScript, PaladinStage.Acting {
    private static final int FREE_COLOR = 0xFFF3C4, KNIGHTS = 6;
    private final PaladinBeats.Death b = new PaladinBeats.Death();
    private Vec3 at;
    private float yaw;

    private void track(SceneCtx c) {
        Entity e = c.subject();
        if (e != null && !e.isRemoved()) {
            at = e.position();
            yaw = e.getYRot();
        } else if (at == null) {
            at = c.anchor;
            yaw = c.yaw;
        }
    }

    /** Where his soul stands when it has risen out of him. */
    private Vec3 soulAt(float time) {
        float k = smooth(ramp(time, b.thanks, b.thanks + 90));
        return at.add(0, 0.2 + 1.3 * k + 0.08 * Mth.sin(time * 0.07F) * k, 0);
    }

    /** Where knight {@code i} stands round him. */
    private Vec3 knightAt(SceneCtx c, int i) {
        double ang = Math.toRadians(c.yaw + 30 + i * 60);
        return at.add(-Math.sin(ang) * 5.0, 0, Math.cos(ang) * 5.0);
    }

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        track(c);
        float t = c.t();
        Vec3 body = at.add(0, 0.9, 0);
        Vec3 soul = soulAt(t).add(0, 1.8, 0);
        if (t < b.iAm) {
            // low and slow round the falling knight
            double k = t / (double) b.iAm;
            return new Shot(c.at(8.0 - 2.0 * k, -2.6 + 1.2 * k, 1.6 - 0.4 * k), at.add(0, 1.4 - 0.4 * k, 0), 52, 0, t <= 0).asFree();
        }
        if (t < b.thanks) {
            // in close as he goes down: the last of him
            float k = smooth((t - b.iAm) / (double) (b.thanks - b.iAm));
            return new Shot(c.at(4.6 - 1.4 * k, -1.2 + 0.4 * k, 1.4 - 0.4 * k), body, (float) Mth.lerp(k, 46, 38), 0, false).asFree();
        }
        if (t < b.knights) {
            // up with the soul: the wreck below it, the man standing out of it
            float k = smooth((t - b.thanks) / (double) (b.knights - b.thanks));
            return new Shot(c.at(4.4 + 1.6 * k, -1.0 - 0.6 * k, 1.0 + 1.0 * k), body.lerp(soul, 0.3F + 0.7F * k), (float) Mth.lerp(k, 40, 46), 0, false).asFree();
        }
        if (t < b.rest) {
            // wide round the charred knights standing up out of the dark, and the man in the middle of them
            float k = smooth((t - b.knights) / (double) (b.rest - b.knights));
            double a = Math.toRadians(c.yaw + 30 - 50 * k);
            return new Shot(at.add(-Math.sin(a) * 9.0, 2.6 - 0.8 * k, Math.cos(a) * 9.0), soul.add(0, -0.6, 0), 56, 0, false).asFree();
        }
        if (t < b.kneel) {
            // close on him: the request, to the player
            float k = smooth((t - b.rest) / (double) (b.kneel - b.rest));
            return new Shot(c.at(3.6 - 0.6 * k, 0.9, 2.2), soul, (float) Mth.lerp(k, 42, 38), 0, false).asFree();
        }
        if (t < b.name) {
            // low behind a kneeling knight: their warden over them
            Vec3 k0 = knightAt(c, 0);
            Vec3 from = k0.add(k0.subtract(at).normalize().scale(2.2)).add(c.right.scale(0.8)).add(0, 1.2, 0);
            return new Shot(from, soul.add(0, 0.2, 0), 48, 0, t == b.kneel).asFree();
        }
        if (t < b.rise) {
            float k = smooth((t - b.name) / (double) (b.rise - b.name));
            return new Shot(c.at(4.0 + 1.6 * k, -0.6, 1.9 + 0.4 * k), soul, (float) Mth.lerp(k, 38, 46), 0, t == b.name).asFree();
        }
        // the soul column: rise with it, and wide on the title
        float k = smooth((t - b.rise) / (double) (b.end - b.rise));
        return new Shot(c.at(7.6 + 4.0 * k, 0.8, 1.8 + 2.4 * k), soul.add(0, 1.2 * k, 0), (float) Mth.lerp(k, 50, 58), 0, false).asFree();
    }

    @Override
    public void act(SceneCtx c, PossessedPaladinEntity e, PaladinPoseModel m, float time) {
        // his own death, run a little faster than the mod's clock and stopped at its end
        m.clip(PossessedPaladinAnimations4.death2, Mth.clamp(time * 1.25F / 20F, 0F, 14.04F), 1F);
    }

    @Override
    public int light(SceneCtx c, PossessedPaladinEntity e, float time) {
        // dim crypt, dimmer as he goes: his own soul's light and the lamps alive again at the end
        float dip = 1F - 0.35F * ramp(time, b.free, b.thanks);
        float rise = 1F + 0.6F * ramp(time, b.rise, b.rise + 40);
        return Mth.clamp((int) (11 * dip * rise), 9, 15);
    }

    @Override
    public void tick(SceneCtx c, int t) {
        if (Minecraft.getInstance().level == null) return;
        track(c);
        RandomSource rnd = c.random(t);
        ambient(at, rnd, t >= b.rise ? GOLD : SOUL);
        if (t == 0) {
            CineFx.fade(1F, 0.05F);
            CineFx.vignette(0.55F);
            flat(ATTACK, 0.7F, 0.5F);
        }
        if (t == 6) CineFx.fade(0F, 0.045F);
        if (t == 30 || t == 62) at("minecraft:item.armor.equip_netherite", at, 0.9F, 0.5F);
        if (t == 92) {
            at("minecraft:entity.iron_golem.damage", at, 0.7F, 0.45F);
            CineFx.shake(at, 14, 0.4F, 8);
            for (int i = 0; i < 8; i++) dust(at, rnd);
        }
        if (t < b.free && t % 44 == 10) at("minecraft:entity.warden.heartbeat", at, 0.7F, 0.5F - 0.2F * t / b.free);
        if (t == b.iAm) line("f_i", at, PaladinWakeScript.ORION, FREE_COLOR);
        if (t == b.free) {
            line("f_free", at, PaladinWakeScript.ORION, FREE_COLOR);
            flat("minecraft:block.beacon.deactivate", 0.8F, 0.6F);
            flat("minecraft:block.bell.resonate", 0.35F, 0.9F);
        }
        if (t == b.thanks) {
            line("f_thanks", at, PaladinWakeScript.ORION, FREE_COLOR);
            flat("minecraft:block.beacon.activate", 0.8F, 0.9F);
            CineFx.flash(FREE_COLOR, 0.07F, 0.12F);
        }
        if (t >= b.thanks && t < b.thanks + 90) for (int i = 0; i < 2; i++) soulEmbers(at.add(0, 0.6, 0), soulAt(t).add(0, 1.4, 0), rnd, SOUL, 0.75F);
        if (t == b.knights) {
            flat("minecraft:block.respawn_anchor.deplete", 0.7F, 0.6F);
            flat("minecraft:ambient.soul_sand_valley.mood", 0.9F, 0.6F);
        }
        for (int i = 0; i < KNIGHTS; i++) {
            if (t == b.knights + i * 7) at("minecraft:block.netherite_block.step", knightAt(c, i), 0.9F, 0.5F);
            if (t >= b.knights && t < b.kneel && rnd.nextInt(5) == 0)
                com.groid.cinematics.client.fx.Ember.drift(knightAt(c, i).add((rnd.nextDouble() - 0.5) * 0.8, 0.4 + rnd.nextDouble() * 1.8, (rnd.nextDouble() - 0.5) * 0.8),
                        new Vec3(0, 0.04, 0), "minecraft:flame", 22, 0.2F, EMBER, 0.8F);
        }
        if (t == b.march) line("f_knights", at, PaladinWakeScript.ORION, FREE_COLOR);
        if (t == b.rest) line("f_rest", at, PaladinWakeScript.ORION, FREE_COLOR);
        if (t == b.kneel) {
            // for a breath, as they were: gold, and on one knee to their warden
            CineFx.flash(0xFFF3C4, 0.22F, 0.05F);
            flat("minecraft:block.bell.resonate", 0.5F, 0.8F);
        }
        if (t == b.kneel + 10) flat("minecraft:item.armor.equip_netherite", 1.0F, 0.75F);
        if (t == b.name) line("f_name", at, PaladinWakeScript.ORION, FREE_COLOR);
        if (t == b.rise) {
            flat("minecraft:block.beacon.power_select", 0.9F, 1.1F);
            flat("minecraft:entity.lightning_bolt.thunder", 0.4F, 0.8F);
            CineFx.shake(at, 60, 0.5F, 12);
            for (int i = 0; i < 8; i++) dust(at, rnd);
        }
        if (t == b.rise + 30 || t == b.rise + 55) CineFx.flash(0xFFF3C4, 0.22F, 0.06F);
        if (t >= b.rise && t < b.title + 80) {
            // the souls of the kingdom's dark let go round the column
            for (int i = 0; i < 5; i++) {
                double a = (t * 0.2 + i * 1.26);
                double rr = 1.5 + rnd.nextDouble() * 7;
                com.groid.cinematics.client.fx.Ember.drift(at.add(Math.cos(a) * rr, 0.1, Math.sin(a) * rr), new Vec3(-Math.sin(a) * 0.03, 0.12 + rnd.nextDouble() * 0.1, Math.cos(a) * 0.03),
                        "minecraft:end_rod", 60, 0.3F, GOLD, 0.9F);
            }
        }
        if (t == b.title) {
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.paladin.death"), Component.empty(),
                    0xFFF3C4, 0xC9A227, 16, 64, 30, 4.2F));
            flat("minecraft:block.bell.resonate", 0.6F, 0.5F);
        }
        if (t == b.release - 34) CineFx.fade(1F, 0.035F);
    }

    @Override
    public void render(SceneCtx c, com.mojang.blaze3d.vertex.PoseStack ps, net.minecraft.client.renderer.MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        if (at == null) return;
        float time = c.time(partial);
        hall(ps, buffers, cam, at, time, 1F, time >= b.rise ? GOLD : VERDIGRIS);
        if (time >= b.rise) pillar(ps, buffers, cam, at, 22F, 1.8, smooth(ramp(time, b.rise, b.rise + 40)), 1F - ramp(time, b.title + 60, b.title + 130), SOUL);
        floorSeal(ps, buffers, cam, at, -time, smooth(ramp(time, b.thanks, b.thanks + 70)) * (1F - ramp(time, b.title + 20, b.title + 60)), 1.2F, GOLD);
        shockwave(ps, buffers, cam, at, time, b.thanks, 60, 14, SOUL);
        shockwave(ps, buffers, cam, at, time, b.kneel, 50, 10, GOLD);
        shockwave(ps, buffers, cam, at, time, b.rise, 60, 24, GOLD);
        shockwave(ps, buffers, cam, at, time, b.rise + 16, 60, 30, SOUL);
        // his soul, risen out of him in his own true skin, standing over the wreck
        if (time >= b.thanks && time < b.title + 30) {
            float riseK = smooth(ramp(time, b.thanks, b.thanks + 60));
            float out = 1F - ramp(time, b.title - 10, b.title + 30);
            float open = smooth(ramp(time, b.rise, b.rise + 40));
            PaladinActors.orion("paladin_soul", soulAt(time), yaw, col(0xFFF7E4, 0.9F * riseK * out), m -> {
                float gt = c.time(partial);
                m.clip(NewPosessedPaladinAnimations.idle, (gt % 80F) / 20F, 1F - open);
                // the sword let down while he asks, then the arms open to the light
                m.rot("rightArm", 20F * ramp(gt, b.march, b.march + 20) * (1F - open), 0, 0);
                m.rot("head", 8F * ramp(gt, b.kneel, b.kneel + 20) * (1F - open), 0, 0);
                m.armsOpen(open);
                m.wings(0.5F * open);
            }, ps, buffers, cam, partial);
        }
        // his knights: up out of the dark, charred and Helvar's; for a breath gold again and kneeling to him; then gone
        if (time >= b.knights && time < b.title + 30) {
            for (int i = 0; i < KNIGHTS; i++) {
                float up = smooth(ramp(time, b.knights + i * 7, b.knights + 40 + i * 7));
                float gold = ramp(time, b.kneel, b.kneel + 16);
                float kneel = smooth(ramp(time, b.kneel + 6, b.kneel + 24));
                float gone = 1F - ramp(time, b.rise + 10 + i * 6, b.rise + 50 + i * 6);
                Vec3 p = knightAt(c, i);
                float face = (float) Math.toDegrees(Math.atan2(-(at.x - p.x), at.z - p.z));
                PaladinActors.knight("dk" + i, p.add(0, -1.6 * (1 - up) - 0.5 * kneel, 0), face, gold, 1F - gold, 0.9F * up * gone, -18F * kneel,
                        ps, buffers, cam, partial);
                if (gold > 0.01F && time < b.rise + 60) flame(ps, buffers, cam, p.add(0, 1.4, 0), 0.6F, GOLD, 0.25F * gold * gone, 20 + i);
            }
        }
        // the crypt's lamps, coming back to life gold at the rise
        if (time >= b.rise - 20) {
            float lit = ramp(time, b.rise, b.rise + 46);
            for (int i = 0; i < 4; i++) {
                Vec3 base = switch (i) {
                    case 0 -> c.at(-3.4, -3.2, 0);
                    case 1 -> c.at(-3.6, 3.4, 0);
                    case 2 -> c.at(3.8, -3.6, 0);
                    default -> c.at(3.6, 3.9, 0);
                };
                lamp(ps, buffers, cam, base, lit, 0.8F + 0.2F * Mth.sin(time * 0.9F + i * 2.1F), 0.34F);
            }
            soulColumn(ps, buffers, cam, at, 5.5F, smooth(ramp(time, b.rise, b.rise + 70)), 1F);
            if (time < b.title + 20) for (int i = 0; i < 3; i++) soulEmbers(at.add(0, 0.4, 0), soulAt(time).add(0, 2.4, 0), c.random((long) time + i), SOUL, 0.8F);
        }
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        float k = 0.55F - 0.4F * ramp(time, b.rise, b.title);
        return PaladinFx.fog(k, Mth.lerp(ramp(time, b.free, b.thanks), 26, 20));
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
        CineFx.fade(0F, 0.1F);
        Ghost.forget();
    }
}
