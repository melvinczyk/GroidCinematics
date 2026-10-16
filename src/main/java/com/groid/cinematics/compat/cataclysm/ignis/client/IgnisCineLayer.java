package com.groid.cinematics.compat.cataclysm.ignis.client;

import com.github.L_Ender.cataclysm.client.model.entity.Ignis_Model;
import com.github.L_Ender.cataclysm.entity.AnimationMonster.BossMonsters.Ignis_Entity;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cinema.fx.CineRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import org.joml.Vector4f;

/**
 * Ignis's scene layer: drawn only while one of our scenes films him. The white-hot pass (his model again, in light, over
 * himself), the flare in his visor, the spark at his heart, the glow through his shield; and his parts' positions caught
 * for the scene's effects and camera.
 */
public final class IgnisCineLayer extends RenderLayer<Ignis_Entity, Ignis_Model> {
    static final ResourceLocation WHITE = GroidCinematics.id("textures/fx/white.png");
    static final ResourceLocation FLARE = GroidCinematics.id("textures/fx/flare.png");
    static final ResourceLocation GLOW = GroidCinematics.id("textures/fx/glow.png");

    public IgnisCineLayer(RenderLayerParent<Ignis_Entity, Ignis_Model> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack ps, MultiBufferSource buffers, int light, Ignis_Entity e, float limbSwing, float limbSwingAmount,
                       float partial, float age, float headYaw, float headPitch) {
        if (!(getParentModel() instanceof IgnisPoseModel m) || !IgnisStage.filmed(e) || e.isInvisible()) return;
        IgnisStage.capture(ps, m);
        IgnisStage.Look l = IgnisStage.look(e);
        if (l.whiteHot() > 0.01F) {
            float k = l.whiteHot();
            m.renderPlain(ps, buffers.getBuffer(RenderType.eyes(WHITE)), 0xF000F0, OverlayTexture.NO_OVERLAY, k, k * 0.82F, k * 0.55F, 1);
        }
        if (l.shield() > 0.01F) {
            // the shield's own texture again, in light: the cracks and edges burn red
            float k = l.shield();
            var shield = m.bone("shield");
            if (shield != null) {
                ps.pushPose();
                for (String b : new String[]{"root", "upperbody", "left_arm_joint", "left_arm", "left_hand", "left_big_guantlet", "shield_root"}) {
                    var box = m.bone(b);
                    if (box != null) box.translateAndRotate(ps);
                }
                shield.render(ps, buffers.getBuffer(RenderType.eyes(getTextureLocation(e))), 0xF000F0, OverlayTexture.NO_OVERLAY, k, k * 0.25F, k * 0.08F, 1);
                ps.popPose();
            }
        }
        VertexConsumer flare = buffers.getBuffer(CineRenderTypes.additive(FLARE));
        if (l.eyes() > 0.01F) {
            int c = l.eyeColor();
            float r = ((c >> 16) & 255) / 255F, g = ((c >> 8) & 255) / 255F, b = (c & 255) / 255F;
            float s = 0.12F + 0.55F * l.eyes();
            viewQuad(flare, ps, 2F, -4.2F, -4.8F, new String[]{"root", "upperbody", "head"}, m, s, r, g, b, l.eyes());
            viewQuad(flare, ps, -2F, -4.2F, -4.8F, new String[]{"root", "upperbody", "head"}, m, s, r, g, b, l.eyes());
        }
        if (l.heart() > 0.01F) {
            int c = l.heartColor();
            float r = ((c >> 16) & 255) / 255F, g = ((c >> 8) & 255) / 255F, b = (c & 255) / 255F;
            viewQuad(flare, ps, 0, -7.5F, -10.5F, new String[]{"root", "upperbody"}, m, 0.3F + 1.6F * l.heart(), r, g, b, Math.min(1, l.heart() * 1.4F));
            VertexConsumer glow = buffers.getBuffer(CineRenderTypes.additive(GLOW));
            viewQuad(glow, ps, 0, -7.5F, -10.5F, new String[]{"root", "upperbody"}, m, 1.2F + 2.8F * l.heart(), r, g, b, l.heart() * 0.6F);
        }
    }

    /**
     * A square facing the camera at a point on a bone: the point is taken into view space through the pose stack, and the
     * quad is laid flat in view space around it (drawn with no further transform).
     */
    private static void viewQuad(VertexConsumer vc, PoseStack ps, float x, float y, float z, String[] chain, IgnisPoseModel m,
                                 float half, float r, float g, float b, float a) {
        ps.pushPose();
        for (String n : chain) {
            var box = m.bone(n);
            if (box != null) box.translateAndRotate(ps);
        }
        Vector4f p = new Vector4f(x / 16F, y / 16F, z / 16F, 1).mul(ps.last().pose());
        ps.popPose();
        Matrix4f id = new Matrix4f();
        int ri = (int) (r * 255), gi = (int) (g * 255), bi = (int) (b * 255), ai = (int) (Math.min(1, a) * 255);
        vc.vertex(id, p.x() - half, p.y() - half, p.z()).color(ri, gi, bi, ai).uv(0, 1).endVertex();
        vc.vertex(id, p.x() + half, p.y() - half, p.z()).color(ri, gi, bi, ai).uv(1, 1).endVertex();
        vc.vertex(id, p.x() + half, p.y() + half, p.z()).color(ri, gi, bi, ai).uv(1, 0).endVertex();
        vc.vertex(id, p.x() - half, p.y() + half, p.z()).color(ri, gi, bi, ai).uv(0, 0).endVertex();
    }
}
