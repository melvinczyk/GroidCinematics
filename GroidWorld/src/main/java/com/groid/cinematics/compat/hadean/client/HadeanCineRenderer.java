package com.groid.cinematics.compat.hadean.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import vzling.hadean.breathe.client.model.entity.HadeanEnforcerEntityModel;
import vzling.hadean.breathe.client.renderer.entity.HadeanEnforcerEntityRenderer;
import vzling.hadean.breathe.entity.mob.boss.HadeanEnforcerEntity;

/**
 * The mod's Enforcer renderer with our posable model in place of its own (its layers draw whatever model the renderer has, so they pose
 * with him). Registered after the mod's own. While a scene films him it sets his death clock to the scene's own value for the frame (the
 * mod's dying flare and flip run off it; the client counts it on its own, past what the server holds).
 */
public final class HadeanCineRenderer extends HadeanEnforcerEntityRenderer<HadeanEnforcerEntity> {
    public HadeanCineRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        var m = new HadeanPoseModel(ctx.bakeLayer(HadeanEnforcerEntityModel.LAYER_LOCATION));
        this.model = m;
        m.dump();
    }

    @Override
    public void render(HadeanEnforcerEntity e, float yaw, float partial, PoseStack ps, MultiBufferSource buffers, int light) {
        int was = e.deathTime;
        int lit = HadeanStage.light(e);
        if (lit >= 0) light = net.minecraft.client.renderer.LightTexture.pack(lit, Math.max(lit, net.minecraft.client.renderer.LightTexture.sky(light)));
        int dt = HadeanStage.deathTime(e);
        if (dt >= 0) e.deathTime = dt;
        try {
            super.render(e, yaw, partial, ps, buffers, light);
        } finally {
            e.deathTime = was;
        }
    }
}
