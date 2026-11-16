package com.groid.cinematics.added.lab.iron;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** GROID: in place of Iron's fireball renderer: a glowing billboard of the vanilla fire charge, at {scale}. */
public class FireballRenderer extends EntityRenderer<Entity> {
    private static final ResourceLocation TEX = new ResourceLocation("minecraft", "textures/item/fire_charge.png");
    private final float scale;

    public FireballRenderer(EntityRendererProvider.Context ctx, float scale) {
        super(ctx);
        this.scale = scale;
    }

    @Override
    public void render(Entity e, float yaw, float pt, PoseStack ps, MultiBufferSource buf, int light) {
        ps.pushPose();
        ps.translate(0, e.getBbHeight() / 2, 0);
        ps.scale(scale * 2, scale * 2, scale * 2);
        ps.mulPose(this.entityRenderDispatcher.cameraOrientation());
        ps.mulPose(Axis.YP.rotationDegrees(180));
        Matrix4f m = ps.last().pose();
        Matrix3f n = ps.last().normal();
        VertexConsumer v = buf.getBuffer(RenderType.entityCutoutNoCull(TEX));
        v(v, m, n, -0.5f, -0.5f, 0, 1); v(v, m, n, 0.5f, -0.5f, 1, 1); v(v, m, n, 0.5f, 0.5f, 1, 0); v(v, m, n, -0.5f, 0.5f, 0, 0);
        ps.popPose();
        super.render(e, yaw, pt, ps, buf, light);
    }

    private static void v(VertexConsumer v, Matrix4f m, Matrix3f n, float x, float y, float u, float w) {
        v.vertex(m, x, y, 0).color(255, 255, 255, 255).uv(u, w).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(0xF000F0).normal(n, 0, 1, 0).endVertex();
    }

    @Override
    public ResourceLocation getTextureLocation(Entity e) { return TEX; }
}
