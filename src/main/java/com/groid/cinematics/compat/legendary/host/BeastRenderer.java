package com.groid.cinematics.compat.legendary.host;

import com.groid.cinematics.GroidCinematics;
import com.mojang.blaze3d.vertex.PoseStack;
import net.miauczel.legendary_monsters.entity.client.Model.Withered_AbominationModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;

/** The Withered Beast: the Abomination's body in Helvar's soul colours (textures/entity/host/withered_beast*.png, tools/host_mobs/beast.py). */
public final class BeastRenderer extends MobRenderer<WitheredBeast, BeastModel> {
    private static final ResourceLocation TEX = GroidCinematics.id("textures/entity/host/withered_beast.png"),
            GLOW = GroidCinematics.id("textures/entity/host/withered_beast_glow.png");

    public BeastRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new BeastModel(ctx.bakeLayer(BeastModel.LAYER)), 2.0F);
        addLayer(new RenderLayer<>(this) {
            @Override
            public void render(PoseStack ps, MultiBufferSource buffers, int light, WitheredBeast e, float limbSwing, float limbSwingAmount, float partial, float age,
                               float headYaw, float headPitch) {
                float pulse = 0.75F + 0.25F * (float) Math.sin(age * 0.12F);
                getParentModel().renderToBuffer(ps, buffers.getBuffer(RenderType.eyes(GLOW)), 0xF000F0, OverlayTexture.NO_OVERLAY, pulse, pulse, pulse, 1F);
            }
        });
    }

    @Override
    public ResourceLocation getTextureLocation(WitheredBeast e) {
        return TEX;
    }

    @Override
    protected float getFlipDegrees(WitheredBeast e) {
        return 0F;                                                     // it has its own death
    }

    static void register(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterLayerDefinitions e) -> e.registerLayerDefinition(BeastModel.LAYER, Withered_AbominationModel::createBodyLayer));
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> e.registerEntityRenderer(BeastHost.BEAST.get(), BeastRenderer::new));
    }
}
