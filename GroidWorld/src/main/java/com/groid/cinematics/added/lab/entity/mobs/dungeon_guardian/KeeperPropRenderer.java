package com.groid.cinematics.added.lab.entity.mobs.dungeon_guardian;

import com.groid.cinematics.GroidCinematics;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/** Draws {@link KeeperProp}: its geo and texture by kind, a rise out of the floor, a sink back, a spin when thrown. The geo is never scaled in the file (MOB_ART rule 12): the entity's scale does it. */
public final class KeeperPropRenderer extends GeoEntityRenderer<KeeperProp> {
    private static final ResourceLocation ANIM = GroidCinematics.id("animations/keeper/prop.animation.json");

    public KeeperPropRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new GeoModel<>() {
            @Override
            public ResourceLocation getModelResource(KeeperProp p) { return GroidCinematics.id("geo/keeper/" + p.kind() + ".geo.json"); }

            @Override
            public ResourceLocation getTextureResource(KeeperProp p) { return GroidCinematics.id("textures/entity/keeper/" + p.kind() + ".png"); }

            @Override
            public ResourceLocation getAnimationResource(KeeperProp p) { return ANIM; }
        });
        addRenderLayer(new AutoGlowingGeoLayer<>(this));
        shadowRadius = 0;
    }

    @Override
    public boolean shouldRender(KeeperProp e, net.minecraft.client.renderer.culling.Frustum f, double x, double y, double z) { return true; }

    @Override
    public void render(KeeperProp e, float yaw, float partial, PoseStack ps, MultiBufferSource buf, int light) {
        float t = e.tickCount + partial, life = e.life(), s = e.scale() * unit(e.kind());
        ps.pushPose();
        if (e.mode() == 1) {                                                         // thrown: tumbles
            ps.translate(0, 0.5 * s, 0);
            ps.mulPose(Axis.YP.rotationDegrees(t * 24));
            ps.mulPose(Axis.XP.rotationDegrees(t * 13));
            ps.translate(0, -0.5 * s, 0);
        } else if (e.mode() == 2) {                                                  // moved by the server (a falling icicle, a hunting wisp): no rise, turned to its heading
            ps.mulPose(Axis.YP.rotationDegrees(-yaw));
            if (e.kind().equals("icicle")) {                                         // modelled point-up: hung tip-down
                ps.translate(0, 2.9 * s, 0);
                ps.mulPose(Axis.XP.rotationDegrees(180));
            }
        } else {
            float up = Math.min(1f, t / KeeperProp.RISE), down = Math.min(1f, Math.max(0f, (life - t) / KeeperProp.SINK));
            float k = Math.min(ease(up), down);                                      // 0 buried .. 1 standing
            float h = 4.2f * s;                                                      // a prop is at most ~4 blocks tall at scale 1
            ps.translate(0, -h * (1f - k), 0);
            ps.mulPose(Axis.YP.rotationDegrees(-yaw));
            if (up < 1f) ps.scale(1f, 1f, 1f);
        }
        ps.scale(s, s, s);
        super.render(e, yaw, partial, ps, buf, light);
        ps.popPose();
    }

    /** The model's own size against the standard (a prop about 4 blocks tall at 1): the source models come in their own scales. */
    private static float unit(String kind) {
        return switch (kind) {
            case "magnet_red", "magnet_blue" -> 2.2f;
            case "pipe_vent" -> 0.9f;
            case "copper_rod" -> 1.3f;
            case "ice_cluster" -> 1.1f;
            default -> 1f;
        };
    }

    private static float ease(float u) { return 1f - (1f - u) * (1f - u) * (1f - u); }
}
