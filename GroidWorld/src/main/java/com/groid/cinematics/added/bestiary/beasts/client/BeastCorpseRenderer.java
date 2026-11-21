/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.math.Axis
 *  net.minecraft.client.model.geom.ModelLayerLocation
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.entity.EntityRenderer
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 */
package com.groid.cinematics.added.bestiary.beasts.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.groid.cinematics.added.bestiary.beasts.BeastCorpse;
import com.groid.cinematics.added.bestiary.beasts.client.BeastModel;
import com.groid.cinematics.added.bestiary.beasts.client.DeepMotherRenderer;
import com.groid.cinematics.added.bestiary.beasts.client.EmberHeartRenderer;
import com.groid.cinematics.added.bestiary.beasts.client.IceColossusRenderer;
import com.groid.cinematics.added.bestiary.beasts.client.SandMawRenderer;
import com.groid.cinematics.added.bestiary.beasts.client.TrapCrownRenderer;
import com.groid.cinematics.added.bestiary.v21.Draw;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

public class BeastCorpseRenderer
extends EntityRenderer<BeastCorpse> {
    private static final Map<String, Consumer<BeastModel<?>>> DEAD = Map.of("sand_maw", SandMawRenderer::dead, "deep_mother", DeepMotherRenderer::dead, "ember_heart", EmberHeartRenderer::dead, "trap_crown", TrapCrownRenderer::dead, "ice_colossus", IceColossusRenderer::dead);
    private final Map<String, BeastModel<BeastCorpse>> models = new HashMap<String, BeastModel<BeastCorpse>>();

    public BeastCorpseRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        for (Map.Entry<String, Consumer<BeastModel<?>>> en : DEAD.entrySet()) {
            ModelLayerLocation layer = BeastModel.layer(en.getKey());
            if (layer == null) continue;
            Consumer<BeastModel<?>> dead = en.getValue();
            this.models.put(en.getKey(), new BeastModel<BeastCorpse>(ctx.bakeLayer(layer), en.getKey(), (m, e, age, pt) -> dead.accept(m)));
        }
    }

    public ResourceLocation getTextureLocation(BeastCorpse e) {
        return BeastModel.texture(e.kind(), 2);
    }

    public void render(BeastCorpse e, float yaw, float pt, PoseStack pose, MultiBufferSource buf, int light) {
        BeastModel<BeastCorpse> m = this.models.get(e.kind());
        if (m == null) {
            return;
        }
        pose.pushPose();
        float looted = e.looted(pt);
        if (looted >= 0.0f) {
            pose.translate(0.0, (double)(-Mth.clamp((float)(looted / 60.0f), (float)0.0f, (float)1.0f) * e.getBbHeight()) * 1.2, 0.0);
        }
        pose.mulPose(Axis.YP.rotationDegrees(180.0f - e.getYRot()));
        pose.scale(-1.0f, -1.0f, 1.0f);
        pose.translate(0.0f, -1.501f, 0.0f);
        m.setupAnim(e, 0.0f, 0.0f, (float)e.tickCount + pt, 0.0f, 0.0f);
        int tint = looted >= 0.0f ? -5199720 : -2567992;
        Draw.model(m, pose, buf.getBuffer(RenderType.entityCutoutNoCull((ResourceLocation)this.getTextureLocation(e))), light, OverlayTexture.NO_OVERLAY, tint);
        pose.popPose();
        super.render(e, yaw, pt, pose, buf, light);
    }
}

