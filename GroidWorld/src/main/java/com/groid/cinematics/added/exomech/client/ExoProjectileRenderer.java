/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.math.Axis
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.culling.Frustum
 *  net.minecraft.client.renderer.entity.EntityRenderer
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.exomech.client;

import com.groid.cinematics.added.exomech.ExoProjectileEntity;
import com.groid.cinematics.added.exomech.FarViewNetwork;
import com.groid.cinematics.added.exomech.MechEntity;
import com.groid.cinematics.added.exomech.SiegeRules;
import com.groid.cinematics.added.exomech.StormCombatRules;
import com.groid.cinematics.added.exomech.ThanatosBeamRules;
import com.groid.cinematics.added.exomech.client.FarViewClient;
import com.groid.cinematics.added.exomech.client.MetalMesh;
import com.groid.cinematics.added.exomech.client.PrismaticFx;
import com.groid.cinematics.added.exomech.client.RenderBudget;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class ExoProjectileRenderer
extends EntityRenderer<ExoProjectileEntity> {
    public ExoProjectileRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0f;
    }

    public ResourceLocation getTextureLocation(ExoProjectileEntity e) {
        return MetalMesh.TEXTURES[2];
    }

    public void render(ExoProjectileEntity e, float yaw, float partial, PoseStack ps, MultiBufferSource source, int light) {
        int i;
        if (!FarViewClient.rendering()) {
            return;
        }
        RenderBudget.begin(e);
        if (e.wrathHazard() || e.pulse()) {
            this.wrath(e, partial, ps, source);
            return;
        }
        if (e.groundEffect()) {
            this.ground(e, partial, ps, source);
            return;
        }
        if (e.beamEffect()) {
            this.renderBeam(e, partial, ps, source);
            return;
        }
        int tint = e.tint();
        float time = (float)(e.level().getGameTime() % 24000L) + partial;
        float w = e.width();
        if (e.kind() < 10) {
            PrismaticFx.trail(ps, source, e.visualTrail, e.getPosition(partial), tint, w * 1.2f);
        }
        if (e.kind() == 2 && e.linked() != null && !e.linked().isRemoved() && e.distanceToSqr(e.linked()) < (double)(e.effectRange() * e.effectRange())) {
            boolean armed;
            Vec3 end = e.linked().getPosition(partial).subtract(e.getPosition(partial));
            boolean bl = armed = e.age() >= e.warningTicks();
            if (armed) {
                PrismaticFx.line(ps, source, Vec3.ZERO, end, e.waveHalfWidth(), 2, 0.7f);
                PrismaticFx.arc(ps, source, Vec3.ZERO, end, 2, 0.9f, time);
            } else {
                for (i = 0; i < 12; i += 2) {
                    PrismaticFx.line(ps, source, end.scale((double)i / 12.0), end.scale((double)(i + 1) / 12.0), 0.025f, 2, 0.5f);
                }
            }
        }
        if (e.kind() == 3) {
            Vec3 target = e.blastTarget().subtract(e.getPosition(partial));
            ps.pushPose();
            ps.translate(target.x, target.y + 0.08, target.z);
            ps.mulPose(Axis.XP.rotationDegrees(90.0f));
            PrismaticFx.ring(ps, source, e.effectRange(), 0.1f, 1, 0.8f, time * 0.02f);
            float charge = Math.min(1.0f, (float)e.age() / (float)Math.max(1, e.warningTicks()));
            PrismaticFx.ring(ps, source, e.effectRange() * (1.0f - charge), 0.07f, 0, 0.8f, time);
            PrismaticFx.sigil(ps, source, 2.8f, 1, 0.35f, time);
            ps.popPose();
            if (charge > 0.45f) {
                PrismaticFx.corona(ps, source, w * (1.4f + charge), 1, 0.7f, time * 1.3f);
                for (i = 0; i < (PrismaticFx.detail == 0 ? 1 : 3); ++i) {
                    double a = (double)i * Math.PI * 2.0 / 3.0 + (double)time * 0.08;
                    Vec3 end = new Vec3(Math.cos(a) * (double)w * 3.0, Math.sin(a) * (double)w * 3.0, Math.sin(a * 2.0) * (double)w);
                    PrismaticFx.forkedLightning(ps, source, Vec3.ZERO, end, (long)e.getId() * 31L + (long)i + (long)(time / 5.0f), 1, charge * 0.7f, 0.03f, 0);
                }
            }
        }
        ps.pushPose();
        float rotation = Mth.rotLerp((float)partial, (float)e.yRotO, (float)e.getYRot());
        float pitch = Mth.lerp((float)partial, (float)e.xRotO, (float)e.getXRot());
        ps.mulPose(Axis.YP.rotationDegrees(180.0f - rotation));
        ps.mulPose(Axis.XP.rotationDegrees(-pitch));
        if (e.kind() == 5 || e.kind() == 6) {
            float charge = Math.min(1.0f, (float)e.age() / (float)e.durationTicks());
            float radius = SiegeRules.projectile(0.3f + charge * 0.3f);
            PrismaticFx.beam(ps, source, radius, SiegeRules.projectile(0.5f), 1, 0.9f);
            PrismaticFx.corona(ps, source, radius * 1.8f, 1, 0.8f, time * 2.0f);
            PrismaticFx.shards(ps, source, radius * 2.0f, 1, 0.7f, time, 8);
            PrismaticFx.flare(ps, source, radius, 1, 0.75f, time);
        } else if (tint == 2) {
            PrismaticFx.beam(ps, source, w, SiegeRules.projectile(0.4f), tint, 0.8f);
            PrismaticFx.corona(ps, source, w * 2.0f, 2, 0.75f, time);
            for (i = 0; i < 3; ++i) {
                ps.pushPose();
                ps.mulPose(Axis.XP.rotationDegrees((float)(i * 60) + time * 5.0f));
                ps.mulPose(Axis.YP.rotationDegrees(time * 8.0f));
                PrismaticFx.ring(ps, source, w * 1.7f, 0.045f, 2, 0.85f, time * 0.08f);
                ps.popPose();
            }
            for (i = 0; i < 4; ++i) {
                Vec3 last = Vec3.ZERO;
                double angle = (double)time * 0.16 + (double)i * Math.PI / 2.0;
                for (int j = 1; j <= 5; ++j) {
                    double r = (double)j * 0.21;
                    Vec3 next = new Vec3(Math.cos(angle) * r, Math.sin(angle) * r, Math.sin((double)j * 2.2 + (double)((int)(time / 2.0f))) * 0.2);
                    PrismaticFx.line(ps, source, last, next, 0.025f, 2, 0.75f);
                    last = next;
                }
            }
        } else if (e.kind() == 3 || e.kind() == 7) {
            MetalMesh.box(ps, MetalMesh.buffer(source, 6), light, -w, -w, -1.0f, w * 2.0f, w * 2.0f, 1.8f, 1.0f, 1.0f, 1.0f);
            PrismaticFx.beam(ps, source, w * 0.75f, 1.0f, 1, 0.9f);
            ps.translate(0.0f, 0.0f, 1.0f);
            ps.mulPose(Axis.YP.rotationDegrees(180.0f));
            PrismaticFx.tube(ps, PrismaticFx.buffer(source), w * 0.7f, 0.0f, 3.6f, PrismaticFx.color(1), 0.7f);
        } else {
            float length = SiegeRules.projectile(tint == 1 ? 0.65f : 1.5f);
            ps.translate(0.0f, 0.0f, length);
            PrismaticFx.beam(ps, source, w, length, tint, 1.0f);
            if (tint == 1) {
                ps.translate(0.0f, 0.0f, -length * 0.5f);
                PrismaticFx.ring(ps, source, w * 1.9f, 0.035f, tint, 0.65f, time * 0.15f);
            }
        }
        ps.popPose();
    }

    public boolean shouldRender(ExoProjectileEntity e, Frustum frustum, double x, double y, double z) {
        if (!FarViewClient.rendering()) {
            return false;
        }
        AABB bounds = FarViewNetwork.bounds(e);
        return FarViewNetwork.inRange(bounds, x, y, z) && frustum.isVisible(bounds);
    }

    private void wrath(ExoProjectileEntity e, float partial, PoseStack ps, MultiBufferSource source) {
        float time = (float)e.age() + partial;
        float radius = e.width();
        int tint = e.tint();
        boolean warning = e.age() < e.warningTicks();
        for (int i = 0; i < 3; ++i) {
            ps.pushPose();
            if (i == 1) {
                ps.mulPose(Axis.XP.rotationDegrees(90.0f));
            }
            if (i == 2) {
                ps.mulPose(Axis.YP.rotationDegrees(90.0f));
            }
            PrismaticFx.ring(ps, source, radius, warning ? 0.035f : 0.09f, tint, warning ? 0.55f : 0.85f, 0.0f);
            ps.popPose();
        }
        float core = e.kind() == 32 ? radius * Math.min(1.0f, (time + 1.0f) / (float)Math.max(1, e.warningTicks())) : (warning ? 0.22f : radius * 0.65f);
        PrismaticFx.corona(ps, source, core, tint, 0.8f, time);
        if (warning) {
            ps.pushPose();
            ps.mulPose(Axis.XP.rotationDegrees(90.0f));
            PrismaticFx.ring(ps, source, radius * (1.0f - Math.min(1.0f, time / (float)Math.max(1, e.warningTicks()))), 0.06f, 0, 0.8f, 0.0f);
            ps.popPose();
        }
        if (e.kind() == 32) {
            PrismaticFx.energyCore(ps, source, Math.max(0.2f, core * 0.8f), 2, warning ? Math.min(1.0f, time / (float)Math.max(1, e.warningTicks())) : 1.0f, time);
        } else if (!warning) {
            PrismaticFx.energyCore(ps, source, core, tint, 0.7f, time);
        }
    }

    private void renderBeam(ExoProjectileEntity e, float partial, PoseStack ps, MultiBufferSource source) {
        Vec3 start;
        MechEntity mech = FarViewClient.sourceMech(e.sourceId());
        Vec3 delta = e.attachedBeamEnd(mech, start = e.attachedBeamStart(mech, partial), partial).subtract(start);
        float length = (float)delta.length();
        if ((double)length < 0.001) {
            return;
        }
        Vec3 offset = start.subtract(e.getPosition(partial));
        float time = (float)e.age() + partial;
        float width = e.width();
        int tint = e.tint();
        int channel = e.beamChannel();
        boolean warning = e.kind() >= 20;
        boolean ultimate = channel >= 10 && channel < 26 || channel == 31;
        boolean heavy = tint == 4 && channel >= 10 && channel < 26 || channel == 31;
        ps.pushPose();
        ps.translate(offset.x, offset.y, offset.z);
        PrismaticFx.orient(ps, delta);
        if (channel >= 80 && channel < 84) {
            Vec3 end = new Vec3(0.0, 0.0, (double)(-length));
            PrismaticFx.forkedLightning(ps, source, Vec3.ZERO, end, (long)e.getId() * 109L + (long)(time / 5.0f), 2, 0.9f, 0.07f, PrismaticFx.detail == 2 ? 2 : 0);
            int nodes = PrismaticFx.detail == 0 ? 1 : 3;
            for (int i = 0; i < nodes; ++i) {
                float u = (time * 0.055f + (float)i / (float)nodes) % 1.0f;
                ps.pushPose();
                ps.translate(0.0f, 0.0f, -length * u);
                PrismaticFx.flare(ps, source, 0.35f, 2, 0.85f, time);
                ps.popPose();
            }
            ps.translate(0.0f, 0.0f, -length);
            PrismaticFx.corona(ps, source, 1.2f, 2, 0.75f, time);
            ps.popPose();
            return;
        }
        if (e.energyBlast()) {
            if (warning) {
                this.energyWarning(e, ps, source, length, time);
            } else {
                PrismaticFx.energyBlast(ps, source, width, length, time);
            }
            ps.popPose();
            return;
        }
        if (e.deathray()) {
            if (warning) {
                float charge = Math.min(1.0f, time / (float)Math.max(1, e.warningTicks()));
                float danger = e.warningRadius();
                for (int lane = 0; lane < 5; ++lane) {
                    double angle = (double)lane * Math.PI / 2.0;
                    for (float z = 0.0f; z < length; z += 3.0f) {
                        float end = Math.min(z + 1.4f, length);
                        float r = lane == 4 ? 0.0f : danger * StormCombatRules.annihilationEnvelope(z, danger);
                        float rEnd = lane == 4 ? 0.0f : danger * StormCombatRules.annihilationEnvelope(end, danger);
                        PrismaticFx.line(ps, source, new Vec3(Math.cos(angle) * (double)r, Math.sin(angle) * (double)r, (double)(-z)), new Vec3(Math.cos(angle) * (double)rEnd, Math.sin(angle) * (double)rEnd, (double)(-end)), 0.055f, 5, 0.65f);
                    }
                }
                PrismaticFx.ring(ps, source, danger, 0.12f, 5, 0.85f, 0.0f);
                float radius = danger + 5.0f * (1.0f - charge);
                PrismaticFx.corona(ps, source, radius, 5, 0.7f, time);
                PrismaticFx.flare(ps, source, 0.4f + charge * danger, 5, 0.85f, time);
                ps.pushPose();
                ps.mulPose(Axis.ZP.rotationDegrees(-time * 2.0f));
                PrismaticFx.sigil(ps, source, radius, 5, 0.7f, time);
                ps.popPose();
            } else {
                PrismaticFx.annihilation(ps, source, width, length, time);
            }
            ps.popPose();
            return;
        }
        if (warning) {
            if (e.dashPath()) {
                float r = e.warningRadius();
                for (int lane = 0; lane < 4; ++lane) {
                    double angle = (double)lane * Math.PI * 0.5;
                    for (float z = 0.0f; z < length; z += 3.0f) {
                        PrismaticFx.line(ps, source, new Vec3(Math.cos(angle) * (double)r, Math.sin(angle) * (double)r, (double)(-z)), new Vec3(Math.cos(angle) * (double)r, Math.sin(angle) * (double)r, (double)(-Math.min(z + 1.2f, length))), 0.035f, tint, 0.7f);
                    }
                }
            }
            for (float z = 0.0f; z < length; z += 1.6f) {
                PrismaticFx.line(ps, source, new Vec3(0.0, 0.0, (double)(-z)), new Vec3(0.0, 0.0, (double)(-Math.min(z + 0.8f, length))), 0.028f, tint, 0.85f);
            }
            PrismaticFx.ring(ps, source, 0.5f, 0.045f, tint, 0.7f, 0.0f);
            if (ultimate) {
                float charge = Math.min(1.0f, time / (float)Math.max(1, e.warningTicks()));
                float radius = (channel == 31 ? 2.7f : 1.6f) * (1.0f - charge) + 0.35f;
                PrismaticFx.ring(ps, source, radius, 0.09f, tint, 0.7f, 0.0f);
                ps.pushPose();
                ps.mulPose(Axis.ZP.rotationDegrees(time * 2.0f));
                PrismaticFx.sigil(ps, source, radius * 0.8f, tint, 0.6f, time);
                ps.popPose();
                if (PrismaticFx.detail > 0) {
                    for (int i = 0; i < 6; ++i) {
                        double a = (double)i * Math.PI / 3.0 + (double)time * 0.04;
                        Vec3 point = new Vec3(Math.cos(a) * (double)radius, Math.sin(a) * (double)radius, -1.6 * (double)(1.0f - charge));
                        PrismaticFx.line(ps, source, point, point.scale(0.6), 0.035f, tint, 0.75f);
                    }
                }
            }
        } else {
            if (heavy) {
                PrismaticFx.heavyBeam(ps, source, width, length, time, tint, channel == 31);
            } else {
                PrismaticFx.beam(ps, source, width, length, tint, 1.0f);
            }
            if (ultimate && !heavy) {
                float onset = Math.max(0.0f, 1.0f - time / 14.0f);
                if (onset > 0.0f) {
                    PrismaticFx.ring(ps, source, width * 2.0f + (1.0f - onset) * 3.0f, 0.15f * onset, tint, onset, 0.0f);
                }
                PrismaticFx.flare(ps, source, width * (channel == 31 ? 3.2f : 2.3f), tint, 0.8f, time);
                if (PrismaticFx.detail > 0) {
                    PrismaticFx.helix(ps, source, width * 1.8f, length, tint, time);
                    int count = PrismaticFx.detail == 2 ? 5 : 3;
                    for (int i = 0; i < count; ++i) {
                        float z = (time * 0.8f + (float)i * length / (float)count) % length;
                        ps.pushPose();
                        ps.translate(0.0f, 0.0f, -z);
                        PrismaticFx.ring(ps, source, width * 1.55f, 0.07f, tint, 0.65f, 0.0f);
                        ps.popPose();
                    }
                }
            } else if (PrismaticFx.detail > 0) {
                PrismaticFx.flare(ps, source, width * 2.0f, tint, 0.6f, time);
            }
            if (!heavy) {
                ps.pushPose();
                ps.translate(0.0f, 0.0f, -length);
                PrismaticFx.sigil(ps, source, Math.max(0.25f, width * 1.8f), tint, 0.8f, time);
                ps.popPose();
            }
        }
        ps.popPose();
    }

    private void energyWarning(ExoProjectileEntity e, PoseStack ps, MultiBufferSource source, float length, float time) {
        float danger = e.warningRadius();
        float charge = Math.min(1.0f, time / 74.0f);
        float[] color = ThanatosBeamRules.shellColor(0.0f);
        for (int lane = 0; lane < 5; ++lane) {
            double a = (double)lane * Math.PI / 2.0;
            for (int j = 0; j < 48; ++j) {
                float z = length * (float)Math.pow((double)j / 48.0, 1.5);
                float end = length * (float)Math.pow(((double)j + 0.55) / 48.0, 1.5);
                float r = lane == 4 ? 0.0f : danger * ThanatosBeamRules.envelope(z, danger);
                float next = lane == 4 ? 0.0f : danger * ThanatosBeamRules.envelope(end, danger);
                PrismaticFx.coloredLine(ps, source, new Vec3(Math.cos(a) * (double)r, Math.sin(a) * (double)r, (double)(-z)), new Vec3(Math.cos(a) * (double)next, Math.sin(a) * (double)next, (double)(-end)), 0.065f, color, 0.65f);
            }
        }
        float ring = 2.5f + (1.0f - charge) * 3.5f;
        PrismaticFx.ring(ps, source, ring, 0.1f, 5, 0.65f, 0.0f);
        double head = (double)((float)e.sweepSign() * time) * 0.025;
        PrismaticFx.crescent(ps, source, ring * 0.88f, ring, head, 0.8, 5, 0.85f);
        Vec3 arrow = new Vec3(Math.cos(head) * (double)ring, Math.sin(head) * (double)ring, 0.0);
        Vec3 tangent = new Vec3(-Math.sin(head), Math.cos(head), 0.0).scale((double)e.sweepSign());
        PrismaticFx.coloredLine(ps, source, arrow, arrow.subtract(tangent.scale(0.65)).add(arrow.normalize().scale(0.35)), 0.055f, color, 0.9f);
        PrismaticFx.coloredLine(ps, source, arrow, arrow.subtract(tangent.scale(0.65)).subtract(arrow.normalize().scale(0.35)), 0.055f, color, 0.9f);
        PrismaticFx.energyCore(ps, source, 0.3f + charge * 1.4f, 5, charge, time);
    }

    private void ground(ExoProjectileEntity e, float partial, PoseStack ps, MultiBufferSource source) {
        block12: {
            float radius;
            boolean warning;
            block11: {
                boolean strike;
                float age = (float)e.age() + partial;
                warning = e.age() < e.warningTicks();
                float charge = Math.min(1.0f, age / (float)e.warningTicks());
                boolean bl = strike = e.kind() == 30;
                radius = strike ? e.width() : (warning ? Math.min(2.0f, e.width()) : e.waveRadius());
                ps.pushPose();
                ps.mulPose(Axis.XP.rotationDegrees(90.0f));
                if (warning) {
                    PrismaticFx.sigil(ps, source, strike ? radius : 2.2f, 4, 0.65f, age);
                    PrismaticFx.square(ps, source, (strike ? radius : 2.2f) * (1.0f - charge) + 0.2f, 0.055f, 0, 0.8f);
                    if (strike) {
                        for (float x = -radius + 1.0f; x < radius; x += 1.0f) {
                            PrismaticFx.line(ps, source, new Vec3((double)x, (double)(-radius), 0.0), new Vec3((double)x, (double)radius, 0.0), 0.014f, 4, 0.5f);
                        }
                        for (float y = -radius + 1.0f; y < radius; y += 1.0f) {
                            PrismaticFx.line(ps, source, new Vec3((double)(-radius), (double)y, 0.0), new Vec3((double)radius, (double)y, 0.0), 0.014f, 4, 0.5f);
                        }
                    }
                } else {
                    PrismaticFx.square(ps, source, radius + (strike ? 0.0f : e.waveHalfWidth()), strike ? 0.1f : e.waveHalfWidth() * 2.0f, 4, 0.85f);
                    if (strike) {
                        PrismaticFx.sigil(ps, source, radius, 0, 0.8f, age);
                    }
                }
                ps.popPose();
                if (!strike) break block11;
                if (warning) {
                    for (int i = 0; i < 4; ++i) {
                        double x = (float)(i % 2 == 0 ? -1 : 1) * radius;
                        double z = (float)(i < 2 ? -1 : 1) * radius;
                        PrismaticFx.line(ps, source, new Vec3(x, 0.0, z), new Vec3(x, (double)(2.0f + charge * 3.0f), z), 0.025f, 4, 0.55f);
                    }
                } else {
                    for (int i = 0; i < 4; ++i) {
                        double x = (float)(i % 2 == 0 ? -1 : 1) * radius;
                        double z = (float)(i < 2 ? -1 : 1) * radius;
                        PrismaticFx.line(ps, source, new Vec3(x, 0.0, z), new Vec3(x, (double)e.length(), z), 0.16f, 4, 0.85f);
                    }
                    ps.pushPose();
                    ps.mulPose(Axis.XP.rotationDegrees(90.0f));
                    PrismaticFx.beam(ps, source, 0.5f, e.length(), 4, 0.9f);
                    PrismaticFx.helix(ps, source, 1.2f, e.length(), 0, age);
                    ps.popPose();
                    PrismaticFx.shards(ps, source, 2.7f, 4, 0.8f, age, 16);
                }
                break block12;
            }
            if (warning) break block12;
            for (int i = 0; i < 2; ++i) {
                ps.pushPose();
                ps.translate(0.0, 0.2 + (double)i * 0.25, 0.0);
                ps.mulPose(Axis.XP.rotationDegrees(90.0f));
                PrismaticFx.square(ps, source, radius + e.waveHalfWidth(), e.waveHalfWidth() * 2.0f, 4, 0.25f);
                ps.popPose();
            }
        }
    }
}

