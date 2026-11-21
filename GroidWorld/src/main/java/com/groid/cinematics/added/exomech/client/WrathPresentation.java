/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.math.Axis
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.world.phys.Vec3
 *  org.joml.Vector3f
 */
package com.groid.cinematics.added.exomech.client;

import com.groid.cinematics.added.exomech.MechEntity;
import com.groid.cinematics.added.exomech.WrathArmRules;
import com.groid.cinematics.added.exomech.WrathAttack;
import com.groid.cinematics.added.exomech.WrathRules;
import com.groid.cinematics.added.exomech.WrathSweep;
import com.groid.cinematics.added.exomech.client.PrismaticFx;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

final class WrathPresentation {
    private static final float[] WHITE = new float[]{1.0f, 0.94f, 0.95f};

    static void render(MechEntity e, float partial, PoseStack p, MultiBufferSource out) {
        float k;
        int i;
        float t = Math.max(0.0f, (float)(e.wrathTick() - 1) + partial);
        if (e.state() == 5) {
            WrathPresentation.defeat(e, (float)e.defeatTick() + partial, p, out);
            return;
        }
        if (!e.wrathEnabled()) {
            return;
        }
        if (e.cyclone()) {
            WrathPresentation.cyclone(e, t, partial, p, out);
            return;
        }
        if (e.variant() == 0) {
            WrathPresentation.armEffects(e, t, partial, p, out);
        }
        if (e.isTwin() || e.variant() == 2) {
            WrathPresentation.dashEffects(e, t, partial, p, out);
        }
        WrathAttack attack = e.wrathAttack();
        Vec3 core = new Vec3(0.0, e.variant() == 0 ? 7.0 : (e.isTwin() ? 1.375 * (double)e.modelScale() : 0.875 * (double)e.modelScale()), 0.0);
        if (attack == WrathAttack.ELECTRIC_SUPERCHARGE || attack == WrathAttack.SUPERCHARGED_TURBODASHES) {
            float charge = Math.min(1.0f, t / (float)(attack == WrathAttack.ELECTRIC_SUPERCHARGE ? 60 : 40));
            if (e.variant() != 0) {
                p.pushPose();
                p.translate(core.x, core.y, core.z);
                PrismaticFx.corona(p, out, 2.0f + charge * 1.4f, 2, 0.55f, t);
                if (PrismaticFx.detail > 0) {
                    PrismaticFx.energyCore(p, out, 0.55f + charge * 0.4f, 2, charge, t);
                }
                p.popPose();
                if (e.isTwin()) {
                    PrismaticFx.trail(p, out, e.visualTrail, e.getPosition(partial), 2, 0.9f);
                }
                if (e.variant() == 2) {
                    WrathPresentation.chargedSpine(e, partial, p, out, 2);
                }
            }
        }
        if (attack == WrathAttack.HOLOGRAPHIC_RUSH && e.isTwin()) {
            float local = t % 100.0f;
            float alpha = local < 32.0f ? 0.35f : 0.65f;
            for (i = 0; i < (PrismaticFx.detail == 0 ? 1 : 3); ++i) {
                Vec3 at = core.add((double)(e.variant() == 1 ? -1 : 1) * (3.0 + (double)i * 2.5), 0.0, (double)(2 + i * 2));
                p.pushPose();
                p.translate(at.x, at.y, at.z);
                p.mulPose(Axis.YP.rotationDegrees(180.0f - e.getYRot()));
                PrismaticFx.sigil(p, out, 1.7f, 2, alpha / (float)(i + 1), t);
                PrismaticFx.line(p, out, new Vec3(-3.0, 0.0, 0.0), new Vec3(3.0, 0.0, 0.0), 0.035f, 2, alpha / (float)(i + 1));
                p.popPose();
            }
        }
        if (attack == WrathAttack.EXOELECTRIC_PORTAL_DASHES && t % 110.0f >= 40.0f && t % 110.0f < 68.0f) {
            p.pushPose();
            p.translate(core.x, core.y, core.z);
            PrismaticFx.corona(p, out, 2.4f, 2, 0.65f, t * 2.0f);
            p.popPose();
            if (e.isTwin()) {
                PrismaticFx.trail(p, out, e.visualTrail, e.getPosition(partial), 2, 0.85f);
            }
        }
        if (attack == WrathAttack.PULSE_CANNON_CAGE && e.variant() == 2) {
            WrathPresentation.chargedSpine(e, partial, p, out, 2);
        }
        if (attack == WrathAttack.EXO_FLURRY && e.variant() == 0 && (k = t % 100.0f) >= 26.0f && k < 74.0f) {
            p.pushPose();
            p.translate(0.0f, 7.0f, 0.0f);
            p.mulPose(Axis.YP.rotationDegrees(180.0f - e.getYRot()));
            float progress = Math.max(0.0f, (k - 62.0f) / 12.0f);
            for (i = 0; i < 2; ++i) {
                p.pushPose();
                p.mulPose(Axis.ZP.rotationDegrees(i == 0 ? 35.0f : -35.0f));
                PrismaticFx.crescent(p, out, 6.5f, 9.0f, k < 62.0f ? -1.0 : -1.0 + (double)progress * 2.5, 1.4, 5, k < 62.0f ? 0.12f : 0.8f);
                p.popPose();
            }
            p.popPose();
        }
        if (attack == WrathAttack.BACKGROUND_CORE_LASERS && e.variant() == 0) {
            p.pushPose();
            p.translate(0.0f, 7.0f, 0.0f);
            PrismaticFx.energyCore(p, out, 1.0f + Math.min(1.0f, t / 100.0f) * 1.5f, 5, Math.min(1.0f, t / 100.0f), t);
            p.popPose();
        }
    }

    private static void armEffects(MechEntity e, float t, float partial, PoseStack p, MultiBufferSource out) {
        for (int i = 0; i < 4; ++i) {
            Vec3 mount;
            WrathArmRules.Action action = WrathArmRules.action(e.wrathAttack(), t, i);
            if (action.stage() == 0 || e.armDirection(i, partial) == null || (mount = e.visualBeamSource(10 + i, partial)) == null) continue;
            Vec3 at = mount.subtract(e.getPosition(partial));
            int tint = e.wrathAttack() == WrathAttack.AIMED_LASER_BURSTS ? 0 : (e.wrathAttack() == WrathAttack.PLASMA_CHASE_SEQUENCE ? 1 : (i == 1 || i == 3 ? 1 : 2));
            p.pushPose();
            p.translate(at.x, at.y, at.z);
            PrismaticFx.orient(p, e.cannonDirection(i, partial));
            if (action.stage() == 1) {
                PrismaticFx.ring(p, out, 1.5f - action.charge(), 0.07f, tint, 0.7f, 0.0f);
                PrismaticFx.energyCore(p, out, 0.18f + action.charge() * 0.4f, tint, action.charge(), t);
            } else if (action.stage() == 2) {
                PrismaticFx.flare(p, out, 0.5f + action.recoil(), tint, 0.8f, t);
            }
            p.popPose();
        }
    }

    private static void dashEffects(MechEntity e, float t, float partial, PoseStack p, MultiBufferSource out) {
        if (e.mode() != 1) {
            return;
        }
        Vec3 now = e.getPosition(partial);
        Vec3 prior = e.visualTrail[3];
        if (prior == null) {
            return;
        }
        Vec3 head = now.add(0.0, 1.35 * (double)e.modelScale(), 0.0);
        Vec3 direction = head.subtract(prior);
        if (direction.lengthSqr() < 0.15) {
            return;
        }
        int tint = e.variant() == 1 ? 0 : (e.variant() == 2 ? 2 : 1);
        PrismaticFx.dashWake(p, out, e.visualTrail, now, direction.normalize(), tint, t, e.variant() == 2 ? 1.5f : 1.0f);
    }

    private static Vec3 blade(double angle, double radius) {
        return WrathSweep.blade(angle, radius);
    }

    private static void cyclone(MechEntity e, float t, float partial, PoseStack p, MultiBufferSource out) {
        int i;
        boolean active = WrathRules.cycloneDashing(e.wrathTick());
        float charge = Math.min(1.0f, t / 32.0f);
        float radius = 12.0f;
        double angle = WrathRules.cycloneAngle(t);
        p.pushPose();
        p.translate(0.0, 7.0, 0.0);
        for (i = 0; i < 4; ++i) {
            double a = angle + (double)i * Math.PI / 2.0;
            Vec3 start = WrathPresentation.blade(a, 2.2);
            Vec3 end = WrathPresentation.blade(a, radius);
            if (PrismaticFx.detail > 0) {
                Vec3 local = e.cannonLocal(i, t);
                Vector3f mount = e.cycloneMatrix(t).transformPosition(new Vector3f((float)local.x, (float)local.y, (float)local.z)).mul(e.modelScale());
                Vec3 emitter = new Vec3((double)mount.x, (double)mount.y - 7.0, (double)mount.z);
                PrismaticFx.line(p, out, emitter, start, 0.045f, 5, 0.32f);
            }
            PrismaticFx.line(p, out, start, end, 0.26f, 5, active ? 0.85f : 0.35f + charge * 0.3f);
            PrismaticFx.coloredLine(p, out, start, end, 0.085f, WHITE, active ? 1.0f : 0.6f);
            if (PrismaticFx.detail <= 0) continue;
            PrismaticFx.line(p, out, start, end, 0.55f, 5, 0.1f);
        }
        p.pushPose();
        p.mulPose(Axis.XP.rotationDegrees(45.0f));
        for (i = 0; i < 4; ++i) {
            PrismaticFx.bladeCrescent(p, out, radius, angle + (double)i * Math.PI / 2.0, active ? 2.4 : 1.1, active ? 0.95f : 0.18f + charge * 0.15f);
        }
        if (PrismaticFx.detail > 0) {
            for (i = 0; i < 2; ++i) {
                PrismaticFx.crescent(p, out, radius * 0.74f, radius * 0.94f, angle * 0.86 + (double)i * Math.PI, 2.6, 5, active ? 0.28f : 0.08f);
            }
        }
        PrismaticFx.ring(p, out, radius, 0.04f, 5, active ? 0.16f : 0.65f, 0.0f);
        PrismaticFx.ring(p, out, radius * 0.98f, 0.025f, 0, active ? 0.2f : 0.5f, 0.0f);
        if (t < 32.0f) {
            PrismaticFx.ring(p, out, radius * (1.0f - charge), 0.09f, 5, 0.8f, 0.0f);
        }
        p.popPose();
        PrismaticFx.energyCore(p, out, 1.1f, 5, charge, t);
        p.popPose();
        if (active && PrismaticFx.detail > 0) {
            for (int n = 3; n <= 9; n += 3) {
                if (e.visualTrail[n] == null || e.visualTrail[n].distanceToSqr(e.getPosition(partial)) > 4096.0) continue;
                Vec3 at = e.visualTrail[n].subtract(e.getPosition(partial)).add(0.0, 7.0 - 1.35 * (double)e.modelScale(), 0.0);
                p.pushPose();
                p.translate(at.x, at.y, at.z);
                p.mulPose(Axis.XP.rotationDegrees(45.0f));
                PrismaticFx.bladeCrescent(p, out, radius, angle - (double)n * 0.82, 4.084070449666731, 0.22f * (1.0f - (float)n / 12.0f));
                p.popPose();
            }
        }
    }

    private static void chargedSpine(MechEntity e, float partial, PoseStack p, MultiBufferSource out, int tint) {
        if (PrismaticFx.detail == 0) {
            return;
        }
        int stride = PrismaticFx.detail == 1 ? 18 : 12;
        for (int i = 0; i < e.partCount(); i += stride) {
            Vec3 a = e.part(i).getPosition(partial).subtract(e.getPosition(partial)).add(0.0, 3.0, 0.0);
            p.pushPose();
            p.translate(a.x, a.y, a.z);
            PrismaticFx.corona(p, out, 1.6f, tint, 0.35f, (float)e.wrathTick() + partial - (float)i);
            p.popPose();
        }
    }

    private static void defeat(MechEntity e, float t, PoseStack p, MultiBufferSource out) {
        float charge = (float)WrathRules.deathCharge(e.variant(), t);
        if (e.variant() == 0) {
            int i;
            p.pushPose();
            p.translate(0.0, 7.0, 0.0);
            PrismaticFx.energyCore(p, out, 0.6f + charge * 3.7f, 5, charge, t);
            int count = PrismaticFx.detail == 0 ? 4 : 8;
            for (i = 0; i < count; ++i) {
                double a = (double)i * Math.PI * 2.0 / (double)count + (double)t * 0.018;
                Vec3 tip = new Vec3(Math.cos(a) * (double)(5.0f + charge * 8.0f), Math.sin((double)i * 2.1) * 7.0 * (double)charge, Math.sin(a) * (double)(5.0f + charge * 8.0f));
                PrismaticFx.forkedLightning(p, out, Vec3.ZERO, tip, (long)i * 577L + (long)(t / 6.0f), 5, charge * 0.8f, 0.035f + charge * 0.04f, PrismaticFx.detail == 2 ? 1 : 0);
            }
            for (i = 0; i < 3; ++i) {
                p.pushPose();
                p.mulPose(Axis.XP.rotationDegrees((float)(35 + i * 52)));
                PrismaticFx.ring(p, out, (float)(8 + i * 2) * (1.0f - charge) + 0.4f, 0.08f, 5, 0.5f, t * 0.025f);
                p.popPose();
            }
            p.popPose();
        } else if (e.variant() == 2) {
            int front;
            for (int i = front = WrathRules.destroyedSegments((int)t); i < Math.min(101, front + 6); ++i) {
                Vec3 at = e.part(i).getPosition(1.0f).subtract(e.getPosition(1.0f)).add(0.0, 3.0, 0.0);
                p.pushPose();
                p.translate(at.x, at.y, at.z);
                PrismaticFx.energyCore(p, out, 1.8f - (float)(i - front) * 0.18f, 5, 1.0f - (float)(i - front) / 6.0f, t - (float)i);
                p.popPose();
            }
        } else {
            p.pushPose();
            p.translate(0.0, 1.375 * (double)e.modelScale(), 0.0);
            PrismaticFx.energyCore(p, out, 0.7f + charge * 1.6f, e.variant() == 1 ? 0 : 1, charge, t);
            PrismaticFx.corona(p, out, 2.0f + charge * 2.0f, 2, 0.7f, t * 1.6f);
            p.popPose();
        }
    }

    private WrathPresentation() {
    }
}

