package com.groid.cinematics.compat.illage.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.compat.illage.Hierophant;
import com.mojang.blaze3d.vertex.PoseStack;
import com.yellowbrossproductions.illageandspillage.client.render.SpiritcallerRenderer;
import com.yellowbrossproductions.illageandspillage.entities.SpiritcallerEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/**
 * The Hierophant wears the Cult of Azazel's own body: the Manipulator (its priest) with Azazel's wings, from assets/groidcinematics/{geo,animations,textures}/entity/hand/hierophant
 * (built by tools/gen_hand_assets.py from the Cult mod's own files, MIT). The Spiritcaller's renderer is kept only for what it draws besides its body (its beams and effects): its body
 * and its layers are not drawn, ours is.
 */
public final class HierophantRenderer extends SpiritcallerRenderer {
    private static final float SCALE = 1.9F;
    private final GeoEntityRenderer<Hierophant> body;

    public HierophantRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        layers.clear();
        body = new GeoEntityRenderer<>(ctx, new DefaultedEntityGeoModel<>(GroidCinematics.id("hand/hierophant"), true));
        body.addRenderLayer(new AutoGlowingGeoLayer<>(body));
        body.withScale(SCALE);
        shadowRadius = 1.2F;
    }

    /** The Spiritcaller's own model is never drawn. */
    @Override
    protected RenderType getRenderType(SpiritcallerEntity e, boolean visible, boolean translucent, boolean glowing) {
        return null;
    }

    @Override
    public void render(SpiritcallerEntity e, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        super.render(e, yaw, partialTick, pose, buffers, light);                 // its effects
        if (e instanceof Hierophant h) body.render(h, yaw, partialTick, pose, buffers, light);
    }
}
