package com.groid.cinematics.helvar.client;

import com.groid.cinematics.GroidCinematics;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Cold eyes burning in the head of a bearer (the vanilla zombies and skeletons: their heads share one face layout). */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class HelvarLayers {
    private static final ResourceLocation ZOMBIE = GroidCinematics.id("textures/entity/helvar_eyes_zombie.png"),
            SKELETON = GroidCinematics.id("textures/entity/helvar_eyes_skeleton.png");

    private HelvarLayers() {}

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void add(EntityRenderersEvent.AddLayers e, EntityType<?> type, ResourceLocation tex) {
        Object r = e.getRenderer((EntityType) type);
        if (r instanceof LivingEntityRenderer && ((LivingEntityRenderer) r).getModel() instanceof HumanoidModel) ((LivingEntityRenderer) r).addLayer(new Eyes((LivingEntityRenderer) r, tex));
    }

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.AddLayers e) {
        add(e, EntityType.ZOMBIE, ZOMBIE);
        add(e, EntityType.HUSK, ZOMBIE);
        add(e, EntityType.SKELETON, SKELETON);
        add(e, EntityType.STRAY, SKELETON);
        add(e, EntityType.WITHER_SKELETON, SKELETON);
    }

    private static final class Eyes<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> {
        private final ResourceLocation tex;

        Eyes(RenderLayerParent<T, M> parent, ResourceLocation tex) {
            super(parent);
            this.tex = tex;
        }

        @Override
        public void render(PoseStack ps, MultiBufferSource buffers, int light, T e, float limbSwing, float limbSwingAmount, float partial, float age, float headYaw, float headPitch) {
            if (HelvarBannerRender.mark(e) == 0) return;
            getParentModel().renderToBuffer(ps, buffers.getBuffer(RenderType.eyes(tex)), 0xF000F0, OverlayTexture.NO_OVERLAY, 1F, 1F, 1F, 1F);
        }
    }
}
