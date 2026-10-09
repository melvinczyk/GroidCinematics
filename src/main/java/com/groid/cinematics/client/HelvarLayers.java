package com.groid.cinematics.client;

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
        tint(e, EntityType.SKELETON_HORSE);
        tint(e, EntityType.RAVAGER);
        tint(e, EntityType.EVOKER);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void tint(EntityRenderersEvent.AddLayers e, EntityType<?> type) {
        Object r = e.getRenderer((EntityType) type);
        if (r instanceof LivingEntityRenderer) ((LivingEntityRenderer) r).addLayer(new Tint((LivingEntityRenderer) r));
    }

    /** Helvar's black over a vanilla body: the model drawn again, dark and cold, with a rim of soul-light where it catches. */
    private static final class Tint<T extends LivingEntity, M extends net.minecraft.client.model.EntityModel<T>> extends RenderLayer<T, M> {
        Tint(RenderLayerParent<T, M> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack ps, MultiBufferSource buffers, int light, T e, float limbSwing, float limbSwingAmount, float partial, float age, float headYaw, float headPitch) {
            int mark = HelvarBannerRender.mark(e);
            if (mark < 3 || mark > 5 || e.isInvisible()) return;
            ResourceLocation tex = getTextureLocation(e);
            getParentModel().renderToBuffer(ps, buffers.getBuffer(RenderType.entityTranslucent(tex)), light, OverlayTexture.NO_OVERLAY, 0.06F, 0.1F, 0.16F, 0.82F);
            getParentModel().renderToBuffer(ps, buffers.getBuffer(RenderType.eyes(tex)), 0xF000F0, OverlayTexture.NO_OVERLAY, 0.05F, 0.2F, 0.3F, 0.35F + 0.1F * (float) Math.sin((e.tickCount + partial) * 0.2F));
        }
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
