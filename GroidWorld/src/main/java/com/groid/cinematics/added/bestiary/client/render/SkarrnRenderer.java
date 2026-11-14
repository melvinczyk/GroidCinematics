/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.model.EntityModel
 *  net.minecraft.client.model.Model
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.client.renderer.entity.LivingEntityRenderer
 *  net.minecraft.client.renderer.entity.MobRenderer
 *  net.minecraft.client.renderer.entity.RenderLayerParent
 *  net.minecraft.client.renderer.entity.layers.RenderLayer
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.FastColor$ARGB32
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.bestiary.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.groid.cinematics.added.bestiary.client.render.SkarrnModel;
import com.groid.cinematics.added.bestiary.entity.SkarrnEntity;
import com.groid.cinematics.added.bestiary.v21.Draw;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

public class SkarrnRenderer
extends MobRenderer<SkarrnEntity, SkarrnModel> {
    private static final ResourceLocation TEXTURE;
    static final int GLOW_FRAMES = 24;
    static final int BOLT_FRAMES = 12;
    static final int BOLT_STAGES = 10;
    static final float SLOT_TICKS = 9.0f;
    static final float BOLT_SPEED = 0.9f;
    static final float GLOW_PERIOD = 3.0f;
    private static final ResourceLocation[] GLOW;
    private static final ResourceLocation[][] BOLT;

    public SkarrnRenderer(EntityRendererProvider.Context context) {
        super(context, new SkarrnModel(), 1.6f);
        this.addLayer(new AntlerLayer(this));
        this.addLayer(new GlowLayer(this));
    }

    public ResourceLocation getTextureLocation(SkarrnEntity entity) {
        return TEXTURE;
    }

    public void render(SkarrnEntity entity, float yaw, float pt, PoseStack pose, MultiBufferSource buf, int light) {
        ((SkarrnModel)this.getModel()).setBroken(entity.broken());
        super.render(entity, yaw, pt, pose, buf, light);
    }

    protected float getFlipDegrees(SkarrnEntity entity) {
        return 0.0f;
    }

    public static float life(SkarrnEntity e) {
        if (!e.isDeadOrDying()) {
            return 1.0f;
        }
        float t = (float)e.dyingTicks / 20.0f;
        if (t < 1.5f) {
            return 1.0f + 0.4f * Mth.sin((float)(t / 1.5f * (float)Math.PI));
        }
        float k = Mth.clamp((float)(1.0f - (t - 1.5f) / 7.5f), (float)0.0f, (float)1.0f);
        return k * k;
    }

    static void drawSide(SkarrnModel model, PoseStack pose, MultiBufferSource buffers, SkarrnEntity entity, float ageInTicks, int side) {
        int slot;
        float tt = ageInTicks + (float)entity.getId() * 37.0f + (float)side * 101.3f;
        for (int s = slot = Mth.floor((float)(tt / 9.0f)); s >= slot - 3; --s) {
            float start;
            int key = s * 2 + side;
            if (SkarrnRenderer.hash(key, 1) > 0.3f || (start = ((float)s + SkarrnRenderer.hash(key, 5)) * 9.0f) > tt) continue;
            float age = tt - start;
            float dur = (8.0f + 12.0f * SkarrnRenderer.hash(key, 6)) / 0.9f;
            if (age >= dur) {
                return;
            }
            float r = SkarrnRenderer.hash(key, 2);
            float k = r > 0.92f ? 2.0f : 0.8f + 0.6f * r;
            k *= 0.7f + 0.3f * SkarrnRenderer.hash(Mth.floor((float)tt) * 31 + key, 7);
            ResourceLocation[] bolt = BOLT[(int)(SkarrnRenderer.hash(key, 3) * 12.0f) % 12];
            float pos = age / dur * 9.0f;
            int i = Mth.clamp((int)Mth.floor((float)pos), (int)0, (int)8);
            float a = Mth.clamp((float)(pos - (float)i), (float)0.0f, (float)1.0f);
            model.setPass(side == 0 ? SkarrnModel.Pass.LEFT_ANTLER : SkarrnModel.Pass.RIGHT_ANTLER);
            SkarrnRenderer.drawOver(model, pose, buffers, bolt[i], k * (1.0f - a));
            SkarrnRenderer.drawOver(model, pose, buffers, bolt[i + 1], k * a);
            return;
        }
    }

    public static float strikeStart(SkarrnEntity entity, int side, float t0, float t1) {
        float off = (float)entity.getId() * 37.0f + (float)side * 101.3f;
        float a = t0 + off;
        float b = t1 + off;
        for (int s = Mth.floor((float)(a / 9.0f)) - 1; s <= Mth.floor((float)(b / 9.0f)); ++s) {
            float start;
            int key = s * 2 + side;
            if (SkarrnRenderer.hash(key, 1) > 0.3f || !((start = ((float)s + SkarrnRenderer.hash(key, 5)) * 9.0f) > a) || !(start <= b)) continue;
            float r = SkarrnRenderer.hash(key, 2);
            return r > 0.92f ? 2.0f : 0.8f + 0.6f * r;
        }
        return -1.0f;
    }

    static void drawOver(SkarrnModel model, PoseStack pose, MultiBufferSource buffers, ResourceLocation tex, float k) {
        while (k > 0.0f) {
            SkarrnRenderer.draw(model, pose, buffers, tex, Math.min(k, 1.0f));
            k -= 1.0f;
        }
    }

    static void draw(SkarrnModel model, PoseStack pose, MultiBufferSource buffers, ResourceLocation tex, float k) {
        int c = Mth.clamp((int)((int)(k * 255.0f)), (int)0, (int)255);
        if (c == 0) {
            return;
        }
        Draw.model((Model)model, pose, buffers.getBuffer(RenderType.eyes((ResourceLocation)tex)), 0xF000F0, OverlayTexture.NO_OVERLAY, FastColor.ARGB32.color((int)255, (int)c, (int)c, (int)c));
    }

    static float hash(int a, int salt) {
        int h = a * -1640531535 + salt * -2048144789;
        h ^= h >>> 15;
        h *= 739982445;
        h ^= h >>> 12;
        return (float)(h >>> 8) / 1.6777216E7f;
    }

    static {
        int i;
        TEXTURE = new ResourceLocation("bestiary", "textures/entity/skarrn.png");
        GLOW = new ResourceLocation[24];
        BOLT = new ResourceLocation[12][10];
        for (i = 0; i < 24; ++i) {
            SkarrnRenderer.GLOW[i] = new ResourceLocation("bestiary", String.format("textures/entity/skarrn_glow_%02d.png", i));
        }
        for (i = 0; i < 12; ++i) {
            for (int s = 0; s < 10; ++s) {
                SkarrnRenderer.BOLT[i][s] = new ResourceLocation("bestiary", String.format("textures/entity/skarrn_bolt_%d_%02d.png", i, s));
            }
        }
    }

    private static final class AntlerLayer
    extends RenderLayer<SkarrnEntity, SkarrnModel> {
        AntlerLayer(SkarrnRenderer parent) {
            super((RenderLayerParent)parent);
        }

        public void render(PoseStack pose, MultiBufferSource buffers, int light, SkarrnEntity entity, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) {
                return;
            }
            SkarrnModel model = (SkarrnModel)this.getParentModel();
            Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
            entity.antlerTips = model.antlerTips(pose, cam);
            entity.antlerStumps = model.antlerStumps(pose, cam);
            model.bindParts(pose, cam, entity);
            entity.antlerTipsTick = entity.tickCount;
            model.setPass(SkarrnModel.Pass.ANTLERS);
            Draw.model((Model)model, pose, buffers.getBuffer(RenderType.entityTranslucent((ResourceLocation)TEXTURE)), light, LivingEntityRenderer.getOverlayCoords((LivingEntity)entity, (float)0.0f), -1);
            if (SkarrnRenderer.life(entity) > 0.3f) {
                SkarrnRenderer.drawSide(model, pose, buffers, entity, ageInTicks, 0);
                SkarrnRenderer.drawSide(model, pose, buffers, entity, ageInTicks, 1);
            }
            model.setPass(SkarrnModel.Pass.BODY);
        }
    }

    private static final class GlowLayer
    extends RenderLayer<SkarrnEntity, SkarrnModel> {
        GlowLayer(SkarrnRenderer parent) {
            super((RenderLayerParent)parent);
        }

        public void render(PoseStack pose, MultiBufferSource buffers, int light, SkarrnEntity entity, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) {
                return;
            }
            float pos = ageInTicks / 20.0f / 3.0f * 24.0f;
            int i = Mth.floor((float)pos);
            float a = pos - (float)i;
            SkarrnModel model = (SkarrnModel)this.getParentModel();
            model.setPass(SkarrnModel.Pass.ALL);
            float k = SkarrnRenderer.life(entity);
            if (k < 1.0f) {
                k *= 0.85f + 0.15f * Mth.sin((float)(ageInTicks * 0.9f));
            }
            SkarrnRenderer.draw(model, pose, buffers, GLOW[Math.floorMod(i, 24)], (1.0f - a) * k);
            SkarrnRenderer.draw(model, pose, buffers, GLOW[Math.floorMod(i + 1, 24)], a * k);
            model.setPass(SkarrnModel.Pass.BODY);
        }
    }
}

