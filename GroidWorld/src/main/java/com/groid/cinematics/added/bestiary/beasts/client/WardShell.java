/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  net.minecraft.client.model.Model
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.entity.RenderLayerParent
 *  net.minecraft.client.renderer.entity.layers.RenderLayer
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 */
package com.groid.cinematics.added.bestiary.beasts.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.groid.cinematics.added.bestiary.beasts.Beast;
import com.groid.cinematics.added.bestiary.beasts.client.BeastModel;
import com.groid.cinematics.added.bestiary.v21.Draw;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

final class WardShell<T extends Beast>
extends RenderLayer<T, BeastModel<T>> {
    private static final ResourceLocation SWIRL = new ResourceLocation("textures/entity/creeper/creeper_armor.png");
    private final int colour;

    WardShell(RenderLayerParent<T, BeastModel<T>> parent, int colour) {
        super(parent);
        this.colour = colour;
    }

    public void render(PoseStack pose, MultiBufferSource buf, int light, T e, float limbSwing, float limbAmount, float pt, float age, float yaw, float pitch) {
        if (!((Beast)e).warded() || e.isInvisible()) {
            return;
        }
        float t = age + pt;
        pose.pushPose();
        pose.scale(1.04f, 1.03f, 1.04f);
        float pulse = 0.75f + 0.25f * Mth.sin((float)(t * 0.15f));
        int r = (int)((float)(this.colour >> 16 & 0xFF) * pulse);
        int g = (int)((float)(this.colour >> 8 & 0xFF) * pulse);
        int b = (int)((float)(this.colour & 0xFF) * pulse);
        Draw.model((Model)this.getParentModel(), pose, buf.getBuffer(RenderType.energySwirl((ResourceLocation)SWIRL, (float)(t * 0.01f % 1.0f), (float)(t * 0.01f % 1.0f))), 0xF00000, OverlayTexture.NO_OVERLAY, 0xFF000000 | r << 16 | g << 8 | b);
        pose.popPose();
    }
}

