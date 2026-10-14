package com.groid.cinematics.legendary.paladin.client;

import com.groid.cinematics.client.CineFx;
import com.groid.cinematics.client.CineHud;
import com.groid.cinematics.client.CineScript;
import com.groid.cinematics.client.SceneCtx;
import com.groid.cinematics.client.Shot;
import com.groid.cinematics.client.fx.Draw;
import com.groid.cinematics.client.fx.CineRenderTypes;
import com.groid.cinematics.legendary.paladin.PaladinBeats;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.Animations.PossessedArmor.PossessedPaladin.NewPosessedPaladinAnimations;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.Animations.PossessedArmor.PossessedPaladin.PossessedPaladinAnimations1;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.Animations.PossessedArmor.PossessedPaladin.PossessedPaladinAnimations3;
import org.jetbrains.annotations.Nullable;

import static com.groid.cinematics.legendary.paladin.client.PaladinFx.*;

/**
 * Orion (see {@link PaladinBeats.Phase}): his half health is crossed and the mod moves him to his second phase. The scene holds him
 * for it. Helvar's seal stamps itself on him again and the curse claims him ("Entered."); for a breath the knights he led stand
 * round him in gold, and the man answers ("I am not yours." / "I held this gate for my king. I will never hold it for you.") and
 * tears the curse's skin off in the mod's own phase clip — the wings out — takes his name back (the mod's own lines, verbatim:
 * "Now i fight as.. / ..Orion, The Fractured Omen") and comes on guard with a cut of the blade.
 */
public final class PaladinPhaseScript implements CineScript, PaladinStage.Acting {
    private final PaladinBeats.Phase b = new PaladinBeats.Phase();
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

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        track(c);
        float t = c.t();
        Vec3 chest = at.add(0, 1.5, 0);
        Vec3 head = at.add(0, 2.3, 0);
        if (t < b.mine) {
            // hard cut in: him from the front-left, the seal burning on him
            return new Shot(c.at(6.6, -3.0, 2.3), chest, 44, -3F, t <= 0).asFree();
        }
        if (t < b.morph) {
            // round to his right as he straightens under it
            float k = smooth((t - b.mine) / (double) Math.max(1, b.morph - b.mine));
            return new Shot(c.at(6.8 - 1.8 * k, -3.0 + 5.6 * k, 2.3 + 0.6 * k), chest.lerp(head, 0.3F), (float) Mth.lerp(k, 44, 38), -3F + 3F * k, false).asFree();
        }
        if (t < b.orion) {
            // low and wide for the morph: the wings have to fit in the frame
            float k = smooth((t - b.morph) / (double) Math.max(1, b.orion - b.morph));
            return new Shot(c.at(12.0 - 3.0 * k, 3.0 - 1.4 * k, 0.6 + 1.2 * k), at.add(0, 2.2 + 0.4 * k, 0), (float) Mth.lerp(k, 62, 50), (float) (5 * (1 - k)), false).asFree();
        }
        float k = smooth((t - b.orion) / (double) Math.max(1, b.end - b.orion));
        double a = Math.toRadians(-60 + 140 * k);
        return new Shot(at.add(Math.cos(a) * 7.5, 0.8 + 1.2 * k, Math.sin(a) * 7.5), at.add(0, 2.3, 0), 46, (float) (3 * (1 - k)), false).asFree();
    }

    @Override
    public void act(SceneCtx c, net.miauczel.legendary_monsters.entity.AnimatedMonster.IAnimatedBoss.PossessedPaladin.PossessedPaladinEntity e, PaladinPoseModel m, float time) {
        if (time < b.morph) {
            // bowed under the stamp, then straightening against it
            float bow = ramp(time, b.stamp, b.mine + 10) * (1F - ramp(time, b.mine + 10, b.king + 20));
            m.clip(NewPosessedPaladinAnimations.idle, (time % 80F) / 20F, 1F - bow);
            m.strain(0.6F * bow);
            // the man pushing back up: head up, one hand off the breastplate
            float defy = ramp(time, b.king, b.morph);
            m.rot("head", -14F * defy, 6F * defy, 0);
            m.rot("body", -8F * defy, 0, 0);
            m.level("rightArm", 0.35F * defy);
            return;
        }
        if (time < b.morph + 148) {
            // the mod's own second phase: the curse's skin torn off
            m.clip(PossessedPaladinAnimations3.secondPhase, (time - b.morph) / 20F, 1F);
            return;
        }
        // Orion: the phase clip's end pose eased into his guard, a cut of the blade on his name, then on guard
        float stood = ramp(time, b.morph + 148, b.morph + 168);
        float cut = ramp(time, b.cut, b.cut + 4) * (1F - ramp(time, b.cut + 30, b.cut + 40));
        m.clip(PossessedPaladinAnimations3.secondPhase, 7.375F, 1F - stood);
        m.clip(NewPosessedPaladinAnimations.idle, (time % 80F) / 20F, stood * (1F - cut));
        if (cut > 0) m.clip(PossessedPaladinAnimations1.swordSlamCut, Mth.clamp((time - b.cut) / 20F, 0F, 1.54F), cut);
        m.wings(0.85F * stood);
    }

    @Override
    public int light(SceneCtx c, net.miauczel.legendary_monsters.entity.AnimatedMonster.IAnimatedBoss.PossessedPaladin.PossessedPaladinEntity e, float time) {
        // the crypt's lamps already gone in his wake: the clerk's cold on him, his own soul's light after the morph
        return Mth.clamp(9 + (int) (6 * ramp(time, b.morph, b.morph + 60)), 0, 15);
    }

    @Override
    public void tick(SceneCtx c, int t) {
        if (Minecraft.getInstance().level == null) return;
        track(c);
        RandomSource rnd = c.random(t);
        ambient(at, rnd, t >= b.morph ? 0xFF4A3A : HELVAR);
        if (t > b.morph && t < b.morph + 170 && t % 11 == 0) {
            // everything unleashed: the vault splitting with light
            flat("minecraft:entity.lightning_bolt.thunder", 0.5F, 0.5F + rnd.nextFloat() * 0.5F);
            CineFx.flash(rnd.nextBoolean() ? 0xFF4A3A : 0xFFF3C4, 0.14F, 0.08F);
            CineFx.shake(at, 14, 0.7F, 6);
            for (int i = 0; i < 6; i++) dust(at, rnd);
        }
        if (t == b.stamp) flat("minecraft:entity.lightning_bolt.thunder", 0.5F, 0.6F);
        if (t == b.mine || t == b.king) flat("minecraft:block.respawn_anchor.charge", 0.7F, 0.9F);
        if (t == b.flicker) {
            // his knights, for a breath, as they were
            CineFx.flash(0xFFF3C4, 0.18F, 0.05F);
            flat("minecraft:block.bell.resonate", 0.4F, 0.9F);
            flat("minecraft:item.armor.equip_netherite", 0.7F, 0.8F);
        }
        if (t == b.cut) {
            flat(SWING, 1.0F, 0.9F);
            at(ATTACK2, at, 0.8F, 1.0F);
        }
        if (t == b.cut + 14) {
            CineFx.shake(at, 24, 0.8F, 8);
            for (int i = 0; i < 10; i++) dust(at.add(c.front.scale(2.2)), rnd);
        }
        if (t >= b.morph && t < b.morph + 150 && (t - b.morph) % 14 == 2) at("minecraft:item.armor.equip_netherite", at, 0.9F, 0.5F + rnd.nextFloat() * 0.3F);
        if (t == b.morph) {
            flat("minecraft:entity.wither.spawn", 0.5F, 0.9F);
            flat("minecraft:entity.ender_dragon.growl", 0.7F, 0.4F);
            flat("minecraft:block.beacon.power_select", 0.8F, 0.5F);
        }
        if (t == b.morph + 70) flat("minecraft:item.trident.thunder", 0.8F, 0.6F);
        if (t == b.orion) flat("minecraft:entity.lightning_bolt.thunder", 0.6F, 0.45F);
        if (t == b.release - 4) {
            flat(SWING, 1.0F, 0.55F);
            CineFx.flash(0xFF4A3A, 0.25F, 0.12F);
            CineFx.shake(at, 24, 0.9F, 9);
        }
        Vec3 chest = at.add(0, 1.5, 0);
        if (t == 0) {
            // hard cut: no fade, the fight's clock stopped
            CineFx.vignette(0.5F);
            flat(ATTACK2, 0.5F, 1.3F);
        }
        if (t == b.stamp) {
            // the seal stamps a second time: the entry is claimed
            at("minecraft:block.anvil.land", chest, 0.6F, 1.4F);
            CineFx.shake(at, 24, 0.5F, 10);
            line("c_entered", at, PaladinWakeScript.CURSE, PaladinWakeScript.CURSE_COLOR);
        }
        if (t == b.mine) {
            line("o_mine", at, PaladinWakeScript.ORION, 0xE8C86A);
            CineFx.flash(0xFFF3C4, 0.08F, 0.10F);
            at("minecraft:block.enchantmentTable.enchant", chest, 0.45F, 1.6F);
        }
        if (t == b.king) {
            line("o_king", at, PaladinWakeScript.ORION, 0xE8C86A);
            flat(SWING, 0.9F, 0.7F);
            CineFx.shake(at, 30, 0.55F, 12);
            for (int i = 0; i < 4; i++) dust(at, rnd);
        }
        if (t == b.morph) {
            // the mod's phase clip: the wings out, the curse's hold torn
            flat(ATTACK3, 1.0F, 0.55F);
            CineFx.shake(at, 90, 1.1F, 22);
            CineFx.flash(0xFFF3C4, 0.34F, 0.05F);
            CineFx.blur(0.5F);
            for (int i = 0; i < 18; i++) dust(at, rnd);
        }
        if (t >= b.morph && t < b.morph + 60) {
            for (int i = 0; i < 2; i++) soulEmbers(at.add((rnd.nextDouble() - 0.5) * 5, 0.1, (rnd.nextDouble() - 0.5) * 5), at.add(0, 3.2, 0), rnd, 0xC9A227, 0.9F);
        }
        if (t == b.now) line("o_now", at, PaladinWakeScript.ORION, 0xE8C86A);
        if (t == b.orion) {
            line("o_orion", at, PaladinWakeScript.ORION, 0xE8C86A);
            flat("minecraft:block.bell.resonate", 0.55F, 0.6F);
            // the name stands over him (the bar the mod renames reads the same)
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.paladin.phase"), Component.empty(),
                    0xF2D98C, 0x6FB7E0, 14, 52, 26, 2.9F));
        }
    }

    @Override
    public void render(SceneCtx c, com.mojang.blaze3d.vertex.PoseStack ps, net.minecraft.client.renderer.MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        if (at == null) return;
        float time = c.time(partial);
        // the curse's ground flaring, and the morph's great pulses (his own soul-red answering the clerk's blue)
        floorSeal(ps, buffers, cam, at, time, smooth(ramp(time, 0, 24)) * (1F - ramp(time, b.morph, b.morph + 40)),
                1.3F, HELVAR);
        floorSeal(ps, buffers, cam, at, -time, smooth(ramp(time, b.morph, b.morph + 30)) * (1F - 0.5F * ramp(time, b.orion, b.release)),
                1.1F, 0xFF4A3A);
        shockwave(ps, buffers, cam, at, time, b.stamp, 36, 11, HELVAR);
        shockwave(ps, buffers, cam, at, time, b.morph, 56, 20, 0xFF4A3A);
        shockwave(ps, buffers, cam, at, time, b.morph + 12, 56, 24, GOLD);
        hall(ps, buffers, cam, at, time, 1F, time >= b.morph ? 0xFF4A3A : HELVAR);
        // his knights as they were, round him for a breath, kneeling to their warden
        float fl = ramp(time, b.flicker, b.flicker + 8) * (1F - ramp(time, b.mine + 10, b.king + 10));
        if (fl > 0.01F) {
            for (int i = 0; i < 6; i++) {
                double ang = Math.toRadians(yaw + 30 + i * 60);
                Vec3 p = at.add(-Math.sin(ang) * 4.2, 0, Math.cos(ang) * 4.2);
                float face = (float) Math.toDegrees(Math.atan2(-(at.x - p.x), at.z - p.z));
                float flick = 0.75F + 0.25F * Mth.sin(time * 1.3F + i * 1.9F);
                PaladinActors.knight("pf" + i, p, face, 1F, 0F, 0.7F * fl * flick, -14F, ps, buffers, cam, partial);
            }
        }
        if (time > b.morph && time < b.morph + 180) {
            for (int i = 0; i < 6; i++) {
                float start = b.morph + 6 + i * 22 + (i % 2) * 7;
                float k = (time - start) / 26F;
                double a = i * 1.9 + 0.4;
                bolt(ps, buffers, cam, at.add(Math.cos(a) * (3 + (i % 3) * 2.2), 0, Math.sin(a) * (3 + (i % 3) * 2.2)), k, i % 2 == 0 ? 0xFF4A3A : GOLD, 77L * i);
            }
            for (int i = 0; i < 3; i++) shockwave(ps, buffers, cam, at, time, b.morph + 30 + i * 28, 50, 16 + i * 4, i == 1 ? GOLD : 0xFF4A3A);
        }
        pillar(ps, buffers, cam, at, 16F, 1.3, smooth(ramp(time, b.morph, b.morph + 20)), 1F - ramp(time, b.morph + 40, b.morph + 110), 0xFF4A3A);
        // the seal, burning hotter than in the wake: the curse tightening its grip
        if (time >= b.stamp && time < b.morph + 40) {
            float open = smooth(ramp(time, b.stamp, b.stamp + 20));
            float burn = 1.2F * (1F - ramp(time, b.morph, b.morph + 40));
            sigil(ps, buffers, cam, at.add(0, 1.55, 0), 1.1, -time * 2.1F, open, burn);
            sigil(ps, buffers, cam, at.add(0, 1.68, 0), 0.6, time * 3.2F, open, burn * 0.8F);
        }
        // the ink of the ledger pulled off him in ribbons as he tears free
        if (time >= b.morph && time < b.morph + 90) {
            float k = ramp(time, b.morph, b.morph + 70);
            float a = 0.75F * (1F - k);
            Vec3 chest = at.add(0, 1.5, 0);
            for (int i = 0; i < 6; i++) {
                double ang = Math.toRadians(time * 4 + i * 60);
                Vec3 rim = chest.add(Math.cos(ang) * (3.2 - 2.4 * k), 0.6 + Math.sin(ang * 0.7) * 0.8, Math.sin(ang) * (3.2 - 2.4 * k));
                stroke(ps, buffers, cam, rim, chest, 0.10F, k, a);
            }
        }
        // the cold flood over the floor: the clerk's blue taking the crypt
        if (time >= b.morph && time < b.end) {
            float k = ramp(time, b.morph, b.morph + 50);
            Draw.ring(buffers.getBuffer(CineRenderTypes.glow()), ps, cam, at.add(0, 0.05, 0), 0.3, 16 * k, 48, col(HELVAR, 0.10F * k), col(DEEP, 0.06F));
        }
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        float k = 0.55F + 0.45F * ramp(time, b.morph, b.morph + 50);
        return PaladinFx.fog(k, Mth.lerp(k, 24, 16));
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
        CineFx.fade(0F, 0.1F);
        com.groid.cinematics.client.fx.Ghost.forget();
    }
}
