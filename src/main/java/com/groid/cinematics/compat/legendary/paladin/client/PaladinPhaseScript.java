package com.groid.cinematics.compat.legendary.paladin.client;

import com.groid.cinematics.cinema.client.CineFx;
import com.groid.cinematics.cinema.client.CineHud;
import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.cinema.fx.CineRenderTypes;
import com.groid.cinematics.cinema.fx.Draw;
import com.groid.cinematics.cinema.fx.Ember;
import com.groid.cinematics.cinema.fx.Ghost;
import com.groid.cinematics.compat.legendary.paladin.PaladinBeats;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.Animations.PossessedArmor.PossessedPaladin.NewPosessedPaladinAnimations;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.Animations.PossessedArmor.PossessedPaladin.PossessedPaladinAnimations1;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.Animations.PossessedArmor.PossessedPaladin.PossessedPaladinAnimations3;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.IAnimatedBoss.PossessedPaladin.PossessedPaladinEntity;
import org.jetbrains.annotations.Nullable;

import static com.groid.cinematics.compat.legendary.paladin.client.PaladinFx.*;

/**
 * Orion (see {@link PaladinBeats.Phase}): his half health is crossed and the mod moves him to his second phase; the scene holds him
 * for it. The seal stamps again and Helvar's shade stands up out of the dark at his back, cold, its hand on him ("Entered." — the
 * curse); the curse's strings drag him to a knee. Behind him, in gold, the knights he led stand in their ranks for a breath, as they
 * stood in the memory of the Cursed Oath; the man answers ("I am not yours." / "I held this gate for my king...") and stands against
 * the strings — and loses. The mod's own phase clip: the shade pours down into him, his red second form comes through the armour,
 * his knights' gold burns back to the charred things Helvar made of them, and the curse takes his name for its own (the mod's own
 * lines, in the curse's voice: "Now i fight as.. / ..Orion, The Fractured Omen") and comes on guard with a cut of the blade.
 */
public final class PaladinPhaseScript implements CineScript, PaladinStage.Acting {
    private static final int K = PaladinBeats.Wake.KNIGHTS, RED = 0xFF4A3A;
    /** The beats of the morph (ticks into the mod's phase clip) where the strings snap and the vault answers. */
    private static final int[] BURSTS = {18, 52, 88, 122};
    private final PaladinBeats.Phase b = new PaladinBeats.Phase();
    private Vec3 at;

    private void track(SceneCtx c) {
        Entity e = c.subject();
        if (e != null && !e.isRemoved()) at = e.position();
        else if (at == null) at = c.anchor;
    }

    // ================================================================ the stage

    /** Helvar's shade at his back: rising out of the dark behind his knights, seven blocks of him, his hand out over the warden. */
    private Vec3 shadeAt(SceneCtx c, float time) {
        float up = smooth(ramp(time, b.stamp - 6, b.stamp + 40));
        return c.at(-9.0, 0, -2.5 * (1F - up));
    }

    /** Over 1: the body solid and the cold glow on it stronger, so he reads in the dark of the vault. */
    private float shadeAlpha(float time) {
        return 2.0F * smooth(ramp(time, b.stamp - 6, b.stamp + 30)) * (1F - smooth(ramp(time, b.torn, b.torn + 18)));
    }

    /** His shade's hand, where the strings run from. */
    private Vec3 shadeHand(SceneCtx c, float time) {
        return shadeAt(c, time).add(c.front.scale(1.4)).add(c.right.scale(1.2)).add(0, 4.4, 0);
    }

    /** How much of the curse's strings are on him. */
    private float strings(float time) {
        return ramp(time, b.stamp + 10, b.grip + 10) * (1F - ramp(time, b.morph + BURSTS[2], b.morph + BURSTS[2] + 6));
    }

    /** His knights behind him, in gold: up out of the dark, standing; burned back to charred when the curse wins, and gone. */
    private float knights(float time) {
        return smooth(ramp(time, b.memory - 6, b.memory + 26)) * (1F - smooth(ramp(time, b.torn + 50, b.torn + 90)));
    }

    /** How far down to his knee the curse has him. */
    private float kneel(float time) {
        return smooth(ramp(time, b.grip, b.grip + 16)) * (1F - smooth(ramp(time, b.king + 20, b.king + 64)));
    }

    // ================================================================ camera

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        track(c);
        float t = c.t();
        Vec3 chest = at.add(0, 1.5, 0);
        Vec3 head = at.add(0, 2.2 - 0.6 * kneel(t), 0);
        if (t < b.stamp) {
            // hard cut in, close: the fight's clock stopped, the helm turned to the warrior
            float k = smooth(t / (double) b.stamp);
            return new Shot(handheld(c.at(3.4 - 0.4 * k, -1.6, 1.9), t, 0.06F), head, 40, -2F, t <= 0).asFree();
        }
        if (t < b.grip) {
            // low and wide from before him: the shade standing up out of the dark at his back, the whole height of it
            float k = smooth((t - b.stamp) / (double) (b.grip - b.stamp));
            return new Shot(c.at(9.5 - 1.0 * k, -3.6 + 0.6 * k, 0.6), at.add(0, 2.6 + 1.2 * k, 0).add(c.front.scale(-3.0)), 60, 2F, t == b.stamp).asFree();
        }
        if (t < b.memory) {
            // close in profile: the strings biting, the body pulled down to a knee
            float k = smooth((t - b.grip) / (double) (b.memory - b.grip));
            return new Shot(handheld(c.at(1.6, -3.8 + 0.4 * k, 1.5 - 0.4 * k), t, 0.05F), chest.add(0, -0.3 * k, 0), (float) Mth.lerp(k, 40, 34), 0, t == b.grip).asFree();
        }
        if (t < b.mine) {
            // high from beside him: the gold ranks standing up behind their warden, the shade over all of them
            float k = smooth((t - b.memory) / (double) (b.mine - b.memory));
            return new Shot(c.at(4.0 - 1.0 * k, 6.5, 5.0 - 0.6 * k), c.at(-4.0, 0, 1.6), 58, 0, t == b.memory).asFree();
        }
        if (t < b.king) {
            // close and low on the helm as it comes up: the man answering
            float k = smooth((t - b.mine) / (double) (b.king - b.mine));
            return new Shot(handheld(c.at(3.2 - 0.4 * k, 0.9, 0.9), t, 0.04F), head, (float) Mth.lerp(k, 36, 32), 0, t == b.mine).asFree();
        }
        if (t < b.morph) {
            // behind his knights, low: their warden standing up against the strings, the shade over his shoulder
            float k = smooth((t - b.king) / (double) (b.morph - b.king));
            return new Shot(handheld(c.at(-10.5 + 0.8 * k, 3.5, 3.6 - 0.4 * k), t, 0.03F), head.add(c.front.scale(0.4)), (float) Mth.lerp(k, 54, 46), 0, t == b.king).asFree();
        }
        int mt = (int) (t - b.morph);
        if (mt < 44) {
            // low and wide for the morph: the wings have to fit in the frame
            float k = smooth(mt / 44.0);
            return new Shot(c.at(12.0 - 1.5 * k, 3.0, 0.5 + 0.4 * k), at.add(0, 2.4, 0), 62, 4F * (1 - k), mt == 0).asFree();
        }
        if (mt < 96) {
            // from behind him, high: the shade torn apart over him, the gold of his knights poured into him
            float k = smooth((mt - 44) / 52.0);
            double a = Math.toRadians(c.yaw + 160 + 40 * k);
            return new Shot(handheld(at.add(-Math.sin(a) * 11.5, 6.0 - 1.0 * k, Math.cos(a) * 11.5), t, 0.06F), at.add(0, 2.6, 0), 60, 0, mt == 44).asFree();
        }
        if (t < b.now) {
            // close at three-quarters: the helm, the wings spread behind it
            float k = smooth((mt - 96) / (double) Math.max(1, b.now - b.morph - 96));
            return new Shot(handheld(c.at(4.4 - 0.6 * k, 2.4, 2.0), t, 0.05F), at.add(0, 2.3, 0), (float) Mth.lerp(k, 44, 38), 0, mt == 96).asFree();
        }
        if (t < b.orion) {
            // low, before him: the name taken back
            float k = smooth((t - b.now) / (double) (b.orion - b.now));
            return new Shot(c.at(6.2 - 0.6 * k, -1.2, 0.5), at.add(0, 2.4, 0), 50, 0, t == b.now).asFree();
        }
        float k = smooth((t - b.orion) / (double) Math.max(1, b.end - b.orion));
        double a = Math.toRadians(c.yaw - 60 + 120 * k);
        return new Shot(at.add(-Math.sin(a) * (7.5 + 1.0 * k), 0.8 + 1.0 * k, Math.cos(a) * (7.5 + 1.0 * k)), at.add(0, 2.3, 0), 48, (float) (3 * (1 - k)), false).asFree();
    }

    // ================================================================ the boss

    @Override
    public void act(SceneCtx c, PossessedPaladinEntity e, PaladinPoseModel m, float time) {
        if (time < b.morph) {
            // the stamp: a jolt through him, then bowed under it, dragged down to a knee, and up again against the strings
            float jolt = ramp(time, b.stamp, b.stamp + 2) * (1F - ramp(time, b.stamp + 2, b.stamp + 14));
            float bow = ramp(time, b.stamp, b.grip) * (1F - ramp(time, b.king, b.morph - 10));
            float kn = kneel(time);
            m.clip(NewPosessedPaladinAnimations.idle, (time % 80F) / 20F, 1F);
            m.rot("body", -14F * jolt, 0, 4F * jolt);
            m.rot("head", -18F * jolt, 0, 0);
            m.strain(0.7F * bow);
            m.ground(0.55F * kn);
            m.rot("rightArm", -20F * kn, 0, 0);
            // the strings tugging him: little jerks on them
            float tug = 0;
            for (int j : new int[]{b.grip + 4, b.grip + 30, b.memory + 20}) tug += ramp(time, j, j + 2) * (1F - ramp(time, j + 2, j + 10));
            m.rot("body", 8F * tug, 0, -5F * tug);
            // the man pushing back: head up at his words, the body straightening on the king
            float lift = smooth(ramp(time, b.mine - 4, b.mine + 16));
            float defy = smooth(ramp(time, b.king, b.morph));
            m.rot("head", -20F * lift - 6F * defy, 4F * defy, 0);
            m.rot("body", -10F * defy, 0, 0);
            m.level("rightArm", 0.35F * defy * (1F - ramp(time, b.morph - 12, b.morph)));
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
    public int light(SceneCtx c, PossessedPaladinEntity e, float time) {
        // the shade's cold on him, the gold of his knights, and his own soul's light after the morph
        float gold = knights(time);
        return Mth.clamp(9 + (int) (2 * gold + 5 * ramp(time, b.morph, b.morph + 60)), 0, 15);
    }

    // ================================================================ sound, words, light

    @Override
    public void tick(SceneCtx c, int t) {
        if (Minecraft.getInstance().level == null) return;
        track(c);
        RandomSource rnd = c.random(t);
        Vec3 chest = at.add(0, 1.5, 0);
        ambient(at, rnd, t >= b.morph ? RED : knights(t) > 0.5F ? MEMORY : HELVAR);
        if (t == 0) {
            // hard cut: no fade, the fight's clock stopped, and something in the armour laughing low under it
            CineFx.vignette(0.7F);
            CineFx.flash(0x5A0A0A, 0.18F, 0.05F);
            flat(ATTACK2, 0.45F, 1.3F);
            at("minecraft:item.armor.equip_netherite", at, 0.7F, 0.6F);
            flat("minecraft:entity.warden.roar", 0.22F, 0.5F);
            flat("minecraft:entity.wither.ambient", 0.25F, 0.5F);
        }
        // ---- the curse claims its entry
        if (t == b.stamp - 6) {
            flat("minecraft:block.beacon.deactivate", 0.45F, 0.5F);
            flat("minecraft:ambient.soul_sand_valley.mood", 0.8F, 0.55F);
        }
        if (t == b.stamp) {
            at("minecraft:block.anvil.land", chest, 0.5F, 1.4F);
            at("minecraft:entity.elder_guardian.curse", chest, 0.45F, 0.6F);
            flat("minecraft:block.end_portal.spawn", 0.3F, 0.6F);
            CineFx.flash(HELVAR, 0.18F, 0.06F);
            CineFx.tint(HELVAR, 0.12F);
            CineFx.shake(at, 24, 0.5F, 10);
            line("c_entered", at, PaladinWakeScript.CURSE, PaladinWakeScript.CURSE_COLOR);
        }
        if (t > b.stamp && t < b.torn && t % 44 == 12) at("minecraft:entity.warden.heartbeat", at, 0.45F, 0.5F);
        if (t > b.stamp && t < b.torn && rnd.nextInt(60) == 0) at("minecraft:entity.vex.ambient", shadeHand(c, t), 0.25F, 0.4F);
        if (t == b.grip || t == b.grip + 4 || t == b.grip + 30 || t == b.memory + 20) {
            at("minecraft:block.chain.place", chest, 0.6F, 0.5F + rnd.nextFloat() * 0.1F);
            CineFx.shake(at, 14, 0.3F, 5);
        }
        if (t == b.grip + 14) {
            at("minecraft:entity.iron_golem.damage", at, 0.6F, 0.45F);
            CineFx.shake(at, 20, 0.45F, 8);
            for (int i = 0; i < 8; i++) dust(at, rnd);
        }
        if (t >= b.stamp + 10 && t < b.morph && t % 3 == 0) soulEmbers(shadeHand(c, t), chest, rnd, HELVAR, 0.5F * strings(t));
        // ---- his knights, gold, as they were
        if (t == b.memory) {
            CineFx.flash(0xFFF3C4, 0.16F, 0.05F);
            CineFx.tint(MEMORY, 0.10F);
            flat("minecraft:block.bell.resonate", 0.35F, 0.8F);
            flat("minecraft:block.beacon.activate", 0.35F, 0.7F);
        }
        for (int i = 0; i < K; i++) if (t == b.memory + i * 3) at("minecraft:item.armor.equip_iron", PaladinActors.rank(c, i), 0.35F, 0.7F + 0.04F * i);
        if (t > b.memory && t < b.torn && rnd.nextInt(3) == 0) {
            Vec3 k = PaladinActors.rank(c, rnd.nextInt(K)).add((rnd.nextDouble() - 0.5) * 0.8, 0.3 + rnd.nextDouble() * 1.8, (rnd.nextDouble() - 0.5) * 0.8);
            Ember.drift(k, new Vec3(0, 0.04, 0), "minecraft:flame", 30, 0.18F, GOLD, 0.7F * knights(t));
        }
        if (t == b.mine) {
            line("o_mine", at, PaladinWakeScript.ORION, PaladinWakeScript.ORION_COLOR);
            at("minecraft:block.respawn_anchor.charge", chest, 0.4F, 0.9F);
        }
        if (t == b.king) {
            line("o_king", at, PaladinWakeScript.ORION, PaladinWakeScript.ORION_COLOR);
            at("minecraft:item.armor.equip_netherite", at, 0.8F, 0.7F);
        }
        if (t == b.king + 24) {
            // the knee off the stone
            at("minecraft:block.netherite_block.step", at, 0.9F, 0.6F);
            at("minecraft:block.chain.break", chest, 0.5F, 0.6F);
            CineFx.shake(at, 20, 0.4F, 8);
        }
        if (t == b.king + 50) {
            // the ranks answer him
            flat("minecraft:item.armor.equip_netherite", 0.7F, 0.75F);
            flat("minecraft:item.shield.block", 0.45F, 0.6F);
        }
        // ---- the morph: the mod's own clip, the curse torn off him
        if (t == b.morph) {
            flat(ATTACK3, 0.9F, 0.55F);
            flat("minecraft:entity.wither.spawn", 0.3F, 0.9F);
            flat("minecraft:block.beacon.power_select", 0.6F, 0.5F);
            CineFx.tint(0, 0F);
            CineFx.shake(at, 70, 0.9F, 20);
            CineFx.flash(0xFFF3C4, 0.3F, 0.05F);
            CineFx.blur(0.4F);
            for (int i = 0; i < 16; i++) dust(at, rnd);
        }
        for (int j = 0; j < BURSTS.length; j++) {
            if (t != b.morph + BURSTS[j]) continue;
            at("minecraft:block.chain.break", chest, 0.8F, 0.5F + 0.08F * j);
            at("minecraft:item.armor.equip_netherite", at, 0.9F, 0.5F + 0.1F * j);
            flat(j % 2 == 0 ? "minecraft:entity.lightning_bolt.thunder" : "minecraft:item.trident.thunder", 0.3F, 0.6F + 0.1F * j);
            CineFx.flash(j % 2 == 0 ? RED : 0xFFF3C4, 0.12F, 0.08F);
            CineFx.shake(at, 20, 0.6F, 8);
            for (int i = 0; i < 6; i++) dust(at, rnd);
        }
        if (t == b.torn) {
            // the curse wins: the shade poured down into him, the red form through the armour, his knights' gold burned out
            at("minecraft:entity.warden.sonic_charge", chest, 0.5F, 0.5F);
            at("minecraft:entity.elder_guardian.curse", chest, 0.5F, 0.45F);
            flat("minecraft:entity.wither.spawn", 0.25F, 0.5F);
            flat("minecraft:block.respawn_anchor.deplete", 0.6F, 0.5F);
            CineFx.flash(RED, 0.3F, 0.05F);
            CineFx.tint(0x5A0A0A, 0.14F);
            CineFx.shake(at, 40, 0.9F, 14);
        }
        if (t >= b.torn - 10 && t < b.torn + 20) for (int i = 0; i < 3; i++)
            soulEmbers(shadeHand(c, t).add((rnd.nextDouble() - 0.5) * 2, -rnd.nextDouble() * 3, (rnd.nextDouble() - 0.5) * 2), chest, rnd, i == 0 ? RED : HELVAR, 0.9F);
        for (int i = 0; i < K; i++) if (t == b.torn + 4 + i * 2) {
            Vec3 kp = PaladinActors.rank(c, i).add(0, 1.4, 0);
            at("minecraft:item.firecharge.use", kp, 0.35F, 0.6F);
            for (int j = 0; j < 8; j++) Ember.drift(kp.add((rnd.nextDouble() - 0.5) * 0.8, (rnd.nextDouble() - 0.5) * 1.6, (rnd.nextDouble() - 0.5) * 0.8),
                    new Vec3(0, 0.06, 0), "minecraft:flame", 24, 0.22F, EMBER, 0.9F);
        }
        if (t == b.torn + 50) flat("minecraft:block.netherite_block.step", 0.8F, 0.5F);
        if (t >= b.morph && t < b.morph + 60) soulEmbers(at.add((rnd.nextDouble() - 0.5) * 5, 0.1, (rnd.nextDouble() - 0.5) * 5), at.add(0, 3.2, 0), rnd, RED, 0.8F);
        // ---- the name
        if (t == b.now) line("c_now", at, PaladinWakeScript.CURSE, PaladinWakeScript.CURSE_COLOR);
        if (t == b.orion) {
            line("c_orion", at, PaladinWakeScript.CURSE, PaladinWakeScript.CURSE_COLOR);
            flat("minecraft:entity.lightning_bolt.thunder", 0.35F, 0.45F);
            flat("minecraft:entity.warden.roar", 0.25F, 0.45F);
            // the name stands over him, the curse's now (the bar the mod renames reads the same)
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.paladin.phase"), Component.empty(),
                    0x17171B, 0xC81E1E, 14, 52, 26, 2.9F));
        }
        if (t == b.cut) {
            flat(SWING, 0.9F, 0.9F);
            at(ATTACK2, at, 0.7F, 1.0F);
        }
        if (t == b.cut + 14) {
            CineFx.shake(at, 24, 0.7F, 8);
            for (int i = 0; i < 10; i++) dust(at.add(c.front.scale(2.2)), rnd);
        }
        if (t == b.release - 4) {
            flat(SWING, 0.9F, 0.55F);
            CineFx.flash(RED, 0.2F, 0.12F);
            CineFx.shake(at, 24, 0.8F, 9);
        }
    }

    @Override
    public void render(SceneCtx c, com.mojang.blaze3d.vertex.PoseStack ps, net.minecraft.client.renderer.MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        if (at == null) return;
        float time = c.time(partial);
        Vec3 chest = at.add(0, 1.5 - 0.5 * kneel(time), 0);
        float kn = knights(time);
        // the curse's ground flaring, then the morph's: his own soul-red answering the clerk's blue
        floorSeal(ps, buffers, cam, at, time, smooth(ramp(time, 0, 24)) * (1F - ramp(time, b.morph, b.morph + 40)), 1.3F, HELVAR);
        floorSeal(ps, buffers, cam, at, -time, smooth(ramp(time, b.morph, b.morph + 30)) * (1F - 0.5F * ramp(time, b.orion, b.release)), 1.1F, RED);
        shockwave(ps, buffers, cam, at, time, b.stamp, 36, 11, HELVAR);
        shockwave(ps, buffers, cam, at, time, b.memory, 40, 9, GOLD);
        shockwave(ps, buffers, cam, at, time, b.morph, 56, 20, RED);
        shockwave(ps, buffers, cam, at, time, b.torn, 56, 24, RED);
        for (int j = 0; j < BURSTS.length; j++) shockwave(ps, buffers, cam, at, time, b.morph + BURSTS[j], 44, 12 + j * 3, j % 2 == 0 ? RED : GOLD);
        hall(ps, buffers, cam, at, time, 1F, time >= b.morph ? RED : kn > 0.5F ? MEMORY : HELVAR);

        // Helvar's shade at his back, cold, his hand out over the warden
        float sa = shadeAlpha(time);
        Vec3 sh = shadeAt(c, time);
        float gesture = smooth(ramp(time, b.stamp, b.stamp + 24)) * (1F - smooth(ramp(time, b.morph, b.torn)));
        boolean drawn = PaladinActors.helvar(sh, c.yaw, sa, PaladinHelvar.SEAL, time / 20F, gesture, ps, buffers, cam, partial);
        if (!drawn && sa > 0.01F) pillar(ps, buffers, cam, sh, 7F, 0.9, 1F, 0.7F * sa, HELVAR);
        if (sa > 0.01F) {
            float s1 = Math.min(1F, sa);
            flame(ps, buffers, cam, shadeHand(c, time), 0.6F + 0.1F * Mth.sin(time * 0.8F), HELVAR, 0.7F * s1, 11);
            // the cold behind him: a glow to stand him out of the dark
            flame(ps, buffers, cam, sh.add(c.front.scale(-1.5)).add(0, 3.5, 0), 3.2F, HELVAR, 0.22F * s1, 12);
        }

        // the curse's strings: from his hand and the dark of the vault into the warden, snapped in the morph
        float st = strings(time);
        if (st > 0.01F) {
            Vec3 hand = shadeHand(c, time);
            for (int i = 0; i < 3; i++)
                stroke(ps, buffers, cam, hand, chest.add(c.right.scale((i - 1) * 0.3)).add(0, 0.2 * i, 0), 0.05F, ramp(time, b.stamp + 6 + i * 3, b.stamp + 26 + i * 3), 0.7F * st);
            for (int i = 0; i < 6; i++) {
                double ang = Math.toRadians(i * 60 + 15);
                Vec3 top = at.add(Math.cos(ang) * 3.5, 9, Math.sin(ang) * 3.5);
                stroke(ps, buffers, cam, top, chest.add(Math.cos(ang) * 0.4, 0.2 * (i % 3), Math.sin(ang) * 0.4), 0.05F,
                        ramp(time, b.grip - 10 + i * 3, b.grip + 14 + i * 3), 0.6F * st);
            }
        }

        // his knights as they were, in their ranks behind their warden, gold
        if (kn > 0.01F) {
            for (int i = 0; i < K; i++) {
                float up = smooth(ramp(time, b.memory - 6 + i * 3, b.memory + 14 + i * 3));
                // burned back into what Helvar made of them, then sunk into the dark
                float burn = ramp(time, b.torn + 4 + i * 2, b.torn + 18 + i * 2);
                float sink = smooth(ramp(time, b.torn + 50 + i * 3, b.torn + 90 + i * 3));
                float flick = 0.85F + 0.15F * Mth.sin(time * 1.1F + i * 1.9F);
                PaladinActors.knight("pp" + i, PaladinActors.rank(c, i).add(0, -1.4 * (1 - up) - 1.8 * sink, 0), c.yaw, 1F - burn, burn,
                        (0.5F + 0.4F * burn) * kn * up * flick, 0F, ps, buffers, cam, partial);
            }
            for (int i = 0; i < 4; i++) {
                Vec3 bz = c.at(-6.0 + (i / 2) * 4.5, (i % 2 == 0 ? -1 : 1) * 6.8, 0);
                float out = ramp(time, b.torn, b.torn + 10);
                flame(ps, buffers, cam, bz.add(0, 1.75, 0), 0.6F + 0.1F * Mth.sin(time * 0.7F + i), GOLD, 0.6F * kn * (1F - out), 30 + i);
                flame(ps, buffers, cam, bz.add(0, 1.7, 0), 0.3F, RED, 0.5F * kn * out, 40 + i);
            }
            Draw.ring(buffers.getBuffer(CineRenderTypes.glow()), ps, cam, c.at(-3, 0, 0.05), 0.4, 8 * kn, 48, col(MEMORY, 0.07F * kn), col(DEEP, 0.03F * kn));
        }

        // the seal on his breast, burning hotter than in the wake, until the morph cracks it
        if (time >= b.stamp && time < b.morph + 40) {
            float open = smooth(ramp(time, b.stamp, b.stamp + 20));
            float burn = 1.2F * (1F - ramp(time, b.morph, b.morph + 40));
            sigil(ps, buffers, cam, chest.add(c.front.scale(0.5)), 0.7, -time * 2.1F, open, burn);
        }
        if (time > b.morph && time < b.morph + 180) {
            for (int i = 0; i < 6; i++) {
                float start = b.morph + 6 + i * 22 + (i % 2) * 7;
                double a = i * 1.9 + 0.4;
                bolt(ps, buffers, cam, at.add(Math.cos(a) * (3 + (i % 3) * 2.2), 0, Math.sin(a) * (3 + (i % 3) * 2.2)), (time - start) / 26F, i % 2 == 0 ? RED : GOLD, 77L * i);
            }
        }
        pillar(ps, buffers, cam, at, 16F, 1.3, smooth(ramp(time, b.morph, b.morph + 20)), 1F - ramp(time, b.morph + 40, b.morph + 110), RED);
        // the ink pulled off him in ribbons as he tears free
        if (time >= b.morph && time < b.morph + 90) {
            float k = ramp(time, b.morph, b.morph + 70);
            for (int i = 0; i < 6; i++) {
                double ang = Math.toRadians(time * 4 + i * 60);
                Vec3 rim = chest.add(Math.cos(ang) * (0.6 + 3.0 * k), 0.6 + Math.sin(ang * 0.7) * 0.8 + 2.0 * k, Math.sin(ang) * (0.6 + 3.0 * k));
                stroke(ps, buffers, cam, chest, rim, 0.10F, 1F, 0.75F * (1F - k));
            }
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
        CineFx.tint(0, 0F);
        CineFx.fade(0F, 0.1F);
        Ghost.forget();
    }
}
