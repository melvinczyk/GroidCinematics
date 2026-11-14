/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.math.Axis
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.culling.Frustum
 *  net.minecraft.client.renderer.entity.EntityRenderer
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.exomech.client;

import com.groid.cinematics.added.exomech.CombatRuntimeRules;
import com.groid.cinematics.added.exomech.FarViewNetwork;
import com.groid.cinematics.added.exomech.MechConfig;
import com.groid.cinematics.added.exomech.MechEntity;
import com.groid.cinematics.added.exomech.MechPart;
import com.groid.cinematics.added.exomech.SiegeRules;
import com.groid.cinematics.added.exomech.WrathAttack;
import com.groid.cinematics.added.exomech.WrathRules;
import com.groid.cinematics.added.exomech.client.FarViewClient;
import com.groid.cinematics.added.exomech.client.MetalMesh;
import com.groid.cinematics.added.exomech.client.NativeModelRenderer;
import com.groid.cinematics.added.exomech.client.PrismaticFx;
import com.groid.cinematics.added.exomech.client.RenderBudget;
import com.groid.cinematics.added.exomech.client.WrathPresentation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class MechRenderer
extends EntityRenderer<MechEntity> {
    private Frustum frustum;
    private int modelDetail = 2;
    private int currentSegment = -1;
    private float renderPartial;

    public MechRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0f;
    }

    public ResourceLocation getTextureLocation(MechEntity e) {
        return MetalMesh.TEXTURES[8];
    }

    public void render(MechEntity e, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        if (!FarViewClient.rendering()) {
            return;
        }
        if (!e.visibleMech() || e.isInvisible()) {
            return;
        }
        try (NativeModelRenderer.Scope scope = NativeModelRenderer.begin();){
            int quality;
            this.modelDetail = quality = RenderBudget.begin((Entity)e);
            this.currentSegment = -1;
            this.renderPartial = partial;
            float time = (float)(e.level().getGameTime() % 24000L) + partial;
            float intro = Mth.clamp((float)(((float)e.introTicks() - partial) / (e.phase() == 1 ? 70.0f : 60.0f)), (float)0.0f, (float)1.0f);
            pose.pushPose();
            pose.translate(0.0f, intro * intro * 7.0f, 0.0f);
            if (!e.cyclone()) {
                pose.mulPose(Axis.YP.rotationDegrees(180.0f - Mth.rotLerp((float)partial, (float)e.yRotO, (float)e.getYRot())));
            }
            float scale = e.modelScale();
            pose.scale(scale, scale, scale);
            if (e.cyclone()) {
                pose.mulPoseMatrix(e.cycloneMatrix(Math.max(0.0f, (float)(e.wrathTick() - 1) + partial)));
            }
            if (e.state() == 5 && e.variant() == 0) {
                float charge = (float)WrathRules.deathCharge(0, (float)e.defeatTick() + partial);
                pose.translate(Math.sin((double)time * 1.7) * (double)charge * 0.06, Math.cos((double)time * 2.1) * (double)charge * 0.04, 0.0);
            }
            if (e.variant() != 0) {
                double pivot = e.isTwin() ? 1.375 : 0.875;
                pose.translate(0.0, pivot, 0.0);
                pose.mulPose(Axis.ZP.rotationDegrees(e.bank(partial)));
                pose.mulPose(Axis.XP.rotationDegrees(e.bodyPitch(partial)));
                pose.translate(0.0, -pivot, 0.0);
            }
            this.shape(e.variant(), e, pose, buffers, light, e.ventOpen(-1), time, intro);
            pose.popPose();
            if (e.isTwin()) {
                PrismaticFx.trail(pose, buffers, e.visualTrail, e.getPosition(partial), e.variant() == 3 ? 1 : 0, 0.51f);
            } else if (e.variant() == 2) {
                Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
                for (int i = 0; i < 101; ++i) {
                    if (e.state() == 5 && i < WrathRules.destroyedSegments(e.defeatTick())) continue;
                    MechPart part = e.part(i);
                    if (this.frustum != null && !this.frustum.isVisible(part.getBoundingBox().inflate(3.0, 10.0, 3.0))) continue;
                    this.modelDetail = Math.min(quality, CombatRuntimeRules.detail(part.distanceToSqr(camera)));
                    pose.pushPose();
                    this.translatePart(pose, e, part, partial);
                    pose.translate(0.0f, intro * intro * 7.0f, 0.0f);
                    pose.mulPose(Axis.YP.rotationDegrees(180.0f - Mth.rotLerp((float)partial, (float)part.yRotO, (float)part.getYRot())));
                    pose.scale(scale, scale, scale);
                    pose.translate(0.0, 0.875, 0.0);
                    float curve = Mth.wrapDegrees((float)((i == 0 ? Mth.rotLerp((float)partial, (float)e.yRotO, (float)e.getYRot()) : Mth.rotLerp((float)partial, (float)e.part((int)(i - 1)).yRotO, (float)e.part(i - 1).getYRot())) - Mth.rotLerp((float)partial, (float)part.yRotO, (float)part.getYRot())));
                    pose.mulPose(Axis.ZP.rotationDegrees(Mth.clamp((float)(-curve * 2.0f), (float)-16.0f, (float)16.0f)));
                    pose.mulPose(Axis.XP.rotationDegrees(Mth.lerp((float)partial, (float)part.xRotO, (float)part.getXRot())));
                    pose.translate(0.0, -0.875, 0.0);
                    this.currentSegment = i;
                    this.shape(4, e, pose, buffers, light, e.ventOpen(i), time - (float)i * 0.65f, intro);
                    if (e.wrathDangerousSegment(i)) {
                        pose.pushPose();
                        pose.translate(0.0, 0.875 * (double)SiegeRules.tailScale(i), 0.0);
                        PrismaticFx.ring(pose, buffers, 0.9f / scale, 0.035f, 2, 0.9f, 0.0f);
                        pose.mulPose(Axis.XP.rotationDegrees(90.0f));
                        PrismaticFx.ring(pose, buffers, 0.9f / scale, 0.035f, 2, 0.9f, 0.0f);
                        pose.popPose();
                    }
                    if (e.ventOpen(i) && i % 8 == 0) {
                        pose.pushPose();
                        pose.translate(0.0, 1.1, 0.0);
                        pose.mulPose(Axis.XP.rotationDegrees(90.0f));
                        PrismaticFx.tube(pose, PrismaticFx.buffer(buffers), 0.25f, 0.05f, 1.1f, PrismaticFx.color(4), 0.65f);
                        pose.popPose();
                    }
                    pose.popPose();
                }
            }
            WrathPresentation.render(e, partial, pose, buffers);
            if (intro > 0.0f) {
                PrismaticFx.arrival(pose, buffers, 1.0f - intro, (float)(e.variant() == 0 ? 11 : 6) * 1.5f, e.variant() == 0 ? 4 : (e.variant() == 1 ? 1 : 2), time);
            }
            if (e.transformTicks() > 0) {
                pose.pushPose();
                pose.translate(0.0f, 3.0f, 0.0f);
                pose.scale(2.0f, 2.0f, 2.0f);
                PrismaticFx.corona(pose, buffers, 3.4f, 0, 0.75f, time);
                PrismaticFx.shards(pose, buffers, 4.0f, 0, 0.7f, time, 20);
                pose.popPose();
            }
            if (!e.wrathEnabled() && e.variant() == 0 && e.mode() == 1) {
                int stage = e.aresStage();
                int cycle = Math.floorMod(e.attackTick(), e.aresCycle()) - e.aresNormal();
                float charge = Math.min(1.0f, ((float)cycle + partial) / (float)MechConfig.ARES_SWEEP.warning());
                Vec3 core = new Vec3(0.0, 9.75, 0.0);
                Vec3 hub = new Vec3(0.0, 6.75, 0.0);
                PrismaticFx.line(pose, buffers, hub, core, stage == 1 ? 0.045f : 0.12f, 4, 0.8f);
                pose.pushPose();
                pose.translate(0.0, 6.75, 0.0);
                pose.scale(2.0f, 2.0f, 2.0f);
                pose.mulPose(Axis.YP.rotationDegrees(time * 1.6f));
                pose.mulPose(Axis.XP.rotationDegrees(55.0f + Mth.sin((float)(time * 0.035f)) * 25.0f));
                pose.mulPose(Axis.ZP.rotationDegrees(stage == 1 ? -time : time * 2.2f));
                PrismaticFx.sigil(pose, buffers, 3.0f, 4, 0.8f, time);
                PrismaticFx.ring(pose, buffers, stage == 1 ? 5.0f - charge * 2.0f : 3.2f, 0.11f, 4, 0.65f, 0.0f);
                if (stage == 2 && cycle < MechConfig.ARES_SWEEP.warning() + 18) {
                    float burst = ((float)(cycle - MechConfig.ARES_SWEEP.warning()) + partial) / 18.0f;
                    PrismaticFx.ring(pose, buffers, 3.0f + burst * 7.0f, 0.18f, 4, (1.0f - burst) * 0.8f, 0.0f);
                }
                pose.popPose();
                if (PrismaticFx.detail > 0) {
                    for (int i = 0; i < 4; ++i) {
                        Vec3 q = e.cannonLocal(i, Math.max(0.0f, (float)(e.attackTick() - 1) + partial));
                        double[] point = CombatRuntimeRules.local(q.x, q.y, q.z, e.modelScale(), Mth.rotLerp((float)partial, (float)e.yRotO, (float)e.getYRot()));
                        Vec3 muzzle = new Vec3(point[0], point[1], point[2]);
                        PrismaticFx.line(pose, buffers, muzzle, core, 0.035f, i == 0 ? 4 : (i == 2 ? 2 : 1), 0.55f);
                        if (stage != 1) continue;
                        Vec3 pulse = muzzle.lerp(core, (double)(((float)(cycle + i * 10) + partial) % 30.0f / 30.0f));
                        pose.pushPose();
                        pose.translate(pulse.x, pulse.y, pulse.z);
                        PrismaticFx.flare(pose, buffers, 0.18f, 4, 0.7f, time);
                        pose.popPose();
                    }
                }
            }
        }
    }

    public boolean shouldRender(MechEntity e, Frustum view, double x, double y, double z) {
        this.frustum = view;
        if (!e.visibleMech() || !FarViewClient.rendering()) {
            return false;
        }
        AABB body = e.getBoundingBox().inflate(12.0, 12.0, 12.0);
        if (FarViewNetwork.inRange(body, x, y, z) && view.isVisible(body)) {
            return true;
        }
        for (int i = 0; i < e.partCount(); ++i) {
            AABB part = e.part(i).getBoundingBox().inflate(4.0, 12.0, 4.0);
            if (!FarViewNetwork.inRange(part, x, y, z) || !view.isVisible(part)) continue;
            return true;
        }
        return false;
    }

    private void translatePart(PoseStack pose, MechEntity parent, MechPart part, float partial) {
        Vec3 p = part.getPosition(partial);
        Vec3 base = parent.getPosition(partial);
        pose.translate(p.x - base.x, p.y - base.y, p.z - base.z);
    }

    public void preview(int variant, PoseStack pose, MultiBufferSource buffers, float time) {
        this.modelDetail = 2;
        PrismaticFx.detail = 2;
        if (variant == 1) {
            pose.pushPose();
            pose.translate(-2.3, 0.0, 0.0);
            this.shape(1, null, pose, buffers, 0xF000F0, false, time, 0.0f);
            pose.popPose();
            pose.pushPose();
            pose.translate(2.3, 0.0, 0.0);
            this.shape(3, null, pose, buffers, 0xF000F0, false, time, 0.0f);
            pose.popPose();
        } else if (variant == 2) {
            pose.pushPose();
            pose.translate(0.0f, 0.0f, -2.0f);
            this.shape(2, null, pose, buffers, 0xF000F0, false, time, 0.0f);
            pose.popPose();
            for (int i = 0; i < 12; ++i) {
                this.currentSegment = i;
                pose.pushPose();
                pose.translate(Math.sin((double)i * 0.32) * 0.7, 0.0, -0.7 + (double)i * 0.65);
                this.shape(4, null, pose, buffers, 0xF000F0, i % 3 == 0, time - (float)i, 0.0f);
                pose.popPose();
            }
        } else {
            this.shape(0, null, pose, buffers, 0xF000F0, false, time, 0.0f);
        }
    }

    private void shape(int index, MechEntity e, PoseStack ps, MultiBufferSource source, int light, boolean open, float time, float intro) {
        NativeModelRenderer.draw(index == 4 ? 2 : index, index == 4 ? this.currentSegment + 1 : 0, e, e == null ? time : Math.max(0.0f, (float)(e.attackTick() - 1) + this.renderPartial), e == null ? 0.0f : this.renderPartial, ps, source, light);
        if (index == 0 && e != null && !e.wrathEnabled() && intro == 0.0f) {
            for (int i = 0; i < 4; ++i) {
                int charge = Math.floorMod(e.attackTick() - i * 16, e.cannonInterval(i));
                if (!e.cannonSkill(i).on() || charge >= e.cannonWarning(i) || e.mode() != 0) continue;
                Vec3 muzzle = e.cannonLocal(i, Math.max(0.0f, (float)(e.attackTick() - 1) + this.renderPartial));
                ps.pushPose();
                ps.translate(muzzle.x, muzzle.y, muzzle.z);
                int tint = i == 0 ? 4 : (i == 2 ? 2 : 1);
                float progress = (float)charge / (float)Math.max(1, e.cannonWarning(i));
                PrismaticFx.corona(ps, source, 0.85f - progress * 0.5f, tint, 0.35f + progress * 0.5f, time);
                PrismaticFx.flare(ps, source, 0.18f + progress * 0.25f, tint, 0.7f, time);
                ps.popPose();
            }
        }
        if (index == 2 && open && (e == null || !e.wrathEnabled() || e.wrathAttack() != WrathAttack.EXO_ENERGY_BLAST)) {
            ps.pushPose();
            ps.translate(0.0, 0.875, -1.8);
            int tint = e != null && e.mode() == 3 ? 5 : 4;
            PrismaticFx.sigil(ps, source, 0.8f, tint, 0.8f, time);
            PrismaticFx.corona(ps, source, 1.1f, tint, 0.7f, time);
            PrismaticFx.shards(ps, source, 1.4f, tint, 0.7f, time, 12);
            ps.popPose();
        }
    }
}

