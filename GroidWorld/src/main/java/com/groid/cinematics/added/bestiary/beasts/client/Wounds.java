/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  net.minecraft.client.model.Model
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.entity.LivingEntityRenderer
 *  net.minecraft.client.renderer.entity.RenderLayerParent
 *  net.minecraft.client.renderer.entity.layers.RenderLayer
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.LivingEntity
 */
package com.groid.cinematics.added.bestiary.beasts.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.groid.cinematics.added.bestiary.beasts.client.BeastModel;
import com.groid.cinematics.added.bestiary.v21.Draw;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

final class Wounds<T extends LivingEntity>
extends RenderLayer<T, BeastModel<T>> {
    private final String name;

    Wounds(RenderLayerParent<T, BeastModel<T>> parent, String name) {
        super(parent);
        this.name = name;
    }

    static float towardNext(LivingEntity e) {
        float f = e.getHealth() / e.getMaxHealth();
        if (e.isDeadOrDying() || f < 0.33333334f) {
            return 0.0f;
        }
        float from = f >= 0.6666667f ? 1.0f : 0.6666667f;
        return Mth.clamp((float)((from - f) * 3.0f), (float)0.0f, (float)1.0f);
    }

    public void render(PoseStack pose, MultiBufferSource buf, int light, T e, float limbSwing, float limbAmount, float pt, float age, float yaw, float pitch) {
        if (e.isInvisible()) {
            return;
        }
        float k = Wounds.towardNext(e);
        if (k < 0.04f) {
            return;
        }
        int next = Math.min(2, BeastModel.stage(e) + 1);
        int alpha = (int)(255.0f * k * 0.95f);
        Draw.model((Model)this.getParentModel(), pose, buf.getBuffer(RenderType.entityTranslucent((ResourceLocation)BeastModel.texture(this.name, next))), light, LivingEntityRenderer.getOverlayCoords(e, (float)0.0f), alpha << 24 | 0xFFFFFF);
    }
}

