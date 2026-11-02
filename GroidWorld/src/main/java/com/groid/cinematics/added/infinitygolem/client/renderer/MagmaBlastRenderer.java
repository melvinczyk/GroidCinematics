package com.groid.cinematics.added.infinitygolem.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.groid.cinematics.added.infinitygolem.entity.MagmaBlastEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.PigModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class MagmaBlastRenderer
extends MobRenderer<MagmaBlastEntity, PigModel<MagmaBlastEntity>> {
    public MagmaBlastRenderer(EntityRendererProvider.Context context) {
        super(context, new PigModel<>(context.bakeLayer(ModelLayers.PIG)), 0.0f);
    }

    public void render(MagmaBlastEntity p_115976_, float p_115977_, float p_115978_, PoseStack p_115979_, MultiBufferSource p_115980_, int p_115981_) {
    }

    public ResourceLocation getTextureLocation(MagmaBlastEntity entity) {
        return new ResourceLocation("groidcinematics:textures/entity/infinitygolem/nothing.png");
    }
}

