package com.groid.cinematics.dragon.client;

import com.groid.cinematics.dragon.client.model.DragonModel;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * What makes the bbv body read as alive, laid over whatever clip is playing: the head and neck follow the nearest player, the tail sways
 * and swings out against a turn, it banks in the air, the outer wings trail the inner ones, the chest heaves, the body bobs as it walks,
 * the jaw works. Everything is eased per dragon so it never snaps.
 * <p>
 * The bbv rig's bones run along their local +X (the spine is turned a quarter round in Body2): a bone's Z rotation lifts or drops it,
 * its Y rotation swings it sideways, its X rotation rolls it.
 */
final class DragonAlive {
    private DragonAlive() {}

    static void apply(DragonModel<EnderDragon> m, EnderDragon d, float age, DragonAnimState.State s, String clip) {
        float dt = s.lastAge < 0 ? 1 : Mth.clamp(age - s.lastAge, 0, 4);
        s.lastAge = age;
        boolean asleep = !s.eyes;

        // ---- turning: how fast it swings round (degrees a tick), eased
        float yawRate = Mth.wrapDegrees(d.getYRot() - d.yRotO);
        s.turn += (yawRate - s.turn) * Math.min(1, 0.15F * dt);

        // ---- look: the nearest player, as yaw and pitch from the chest, eased; less while a clip is driving the head
        float lookWeight = asleep ? 0 : clip.isEmpty() ? 1F : switch (clip) {
            case "bite", "roar", "ground_breath", "breath_mid", "smack", "look_down", "cutscene" -> 0.35F;
            default -> 0.7F;
        };
        float wantYaw = 0, wantPitch = 0;
        Player p = nearest(d);
        Vec3 chest = DragonAnimState.chest(d.getId());
        if (p != null && chest != null) {
            Vec3 to = p.getEyePosition().subtract(chest);
            float yawTo = (float) (Mth.atan2(to.x, -to.z) * Mth.RAD_TO_DEG);
            wantYaw = Mth.clamp(Mth.wrapDegrees(yawTo - d.getYRot()), -75, 75);
            wantPitch = (float) Mth.clamp(-Math.atan2(to.y, to.horizontalDistance()) * Mth.RAD_TO_DEG, -40, 55);
        }
        s.lookYaw += (wantYaw * lookWeight - s.lookYaw) * Math.min(1, 0.06F * dt);
        s.lookPitch += (wantPitch * lookWeight - s.lookPitch) * Math.min(1, 0.06F * dt);
        float ly = s.lookYaw * Mth.DEG_TO_RAD, lp = s.lookPitch * Mth.DEG_TO_RAD;
        // spread down the neck, more of it near the head (a long neck curves, it does not hinge)
        m.Neck3.yRot += ly * 0.15F;
        m.Neck.yRot += ly * 0.25F;
        m.Neck2.yRot += ly * 0.3F;
        m.Head.yRot += ly * 0.3F;
        m.Neck3.zRot += lp * 0.15F;
        m.Neck.zRot += lp * 0.25F;
        m.Neck2.zRot += lp * 0.25F;
        m.Head.zRot += lp * 0.35F;
        // the neck also leads into a turn
        float lead = Mth.clamp(s.turn * 0.06F, -0.35F, 0.35F);
        m.Neck.yRot += lead;
        m.Neck2.yRot += lead * 0.7F;

        // ---- breathing: the chest heaves, slower and deeper asleep
        float breath = Mth.sin(age * (asleep ? 0.05F : 0.09F));
        float deep = asleep ? 0.03F : 0.018F;
        m.Body.yScale = 1 + breath * deep;
        m.Body.zScale = 1 + breath * deep * 0.8F;
        m.Neck3.zRot += breath * 0.03F;

        // ---- tail: a slow travelling sway, swung out against a turn and lagging along the chain
        float sway = asleep ? 0.05F : 0.12F;
        float swing = Mth.clamp(-s.turn * 0.05F, -0.5F, 0.5F);
        m.Tail.yRot += Mth.sin(age * 0.06F) * sway + swing * 0.4F;
        m.Tail2.yRot += Mth.sin(age * 0.06F - 0.8F) * sway * 1.3F + swing * 0.6F;
        m.Tail3.yRot += Mth.sin(age * 0.06F - 1.6F) * sway * 1.6F + swing * 0.8F;
        m.Tail2.zRot += Mth.sin(age * 0.045F - 0.5F) * 0.05F;
        m.Tail3.zRot += Mth.sin(age * 0.045F - 1.1F) * 0.07F;

        // ---- jaw: idle working, open with a breath or roar clip already doing it
        if (!asleep && clip.isEmpty()) m.Jaw.zRot += Math.max(0, Mth.sin(age * 0.03F)) * 0.08F;

        if (!s.ground) {
            // ---- in the air: bank into the turn, and the outer wing joints trail the inner ones
            float bank = Mth.clamp(s.turn * 0.09F, -0.6F, 0.6F);
            s.bank += (bank - s.bank) * Math.min(1, 0.1F * dt);
            m.Body2.xRot += s.bank;
            float w = m.Wing.xRot, w4 = m.Wing4.xRot;
            m.Wing2.xRot += (s.wing - w) * 0.6F;
            m.Wing3.xRot += (s.wing - w) * 0.9F;
            m.Wing5.xRot += (s.wing4 - w4) * 0.6F;
            m.Wing6.xRot += (s.wing4 - w4) * 0.9F;
            s.wing += (w - s.wing) * Math.min(1, 0.35F * dt);
            s.wing4 += (w4 - s.wing4) * Math.min(1, 0.35F * dt);
            // the climb tips the head and tail
            m.Neck3.zRot += Mth.clamp((float) (d.getY() - d.yo) * -0.25F, -0.25F, 0.25F);
        } else {
            s.bank *= 0.9F;
            double speed = Math.hypot(d.getX() - d.xo, d.getZ() - d.zo);
            if (speed > 0.04) {
                // walking: the body rides up and down on its stride and rolls from side to side
                float stride = age * 0.32F;
                m.Body2.y += Mth.sin(stride * 2) * 1.2F;
                m.Body2.xRot += Mth.sin(stride) * 0.04F;
                m.Neck3.zRot += Mth.sin(stride * 2 + 0.6F) * 0.04F;
            }
            // wings folded at rest twitch now and then
            if (!asleep) {
                float twitch = Math.max(0, Mth.sin(age * 0.021F) - 0.92F) * 4F;
                m.Wing2.xRot += twitch * 0.15F;
                m.Wing5.xRot -= twitch * 0.15F;
            }
        }
    }

    private static Player nearest(EnderDragon d) {
        var level = Minecraft.getInstance().level;
        if (level == null) return null;
        Player best = null;
        double bd = 120 * 120;
        for (Player p : level.players()) {
            if (p.isSpectator()) continue;
            double q = p.distanceToSqr(d);
            if (q < bd) {
                bd = q;
                best = p;
            }
        }
        return best;
    }
}
