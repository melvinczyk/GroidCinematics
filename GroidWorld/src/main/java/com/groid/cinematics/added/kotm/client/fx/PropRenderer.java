package com.groid.cinematics.added.kotm.client.fx;

import com.groid.cinematics.added.kotm.fx.KotmPropEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/** GROID: draws a {@link KotmPropEntity}: its kind's model, texture and animation, scaled and turned as synced, glowing ones fullbright and see-through. */
public class PropRenderer extends GeoEntityRenderer<KotmPropEntity> {
    private static final java.util.Map<String, Integer> FRAMES = new java.util.HashMap<>();

    /** A prop's flipbook frame count, read once from its animation file's "groid_frames" (tools/port_kotm_props.py writes it). */
    static int frames(String kind) {
        return FRAMES.computeIfAbsent(kind, k -> {
            try (var in = net.minecraft.client.Minecraft.getInstance().getResourceManager()
                    .open(new ResourceLocation("groidcinematics", "animations/kotm_fx/" + k + ".animation.json"))) {
                var o = com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(in)).getAsJsonObject();
                return o.has("groid_frames") ? o.get("groid_frames").getAsInt() : 1;
            } catch (Exception ex) {
                return 1;
            }
        });
    }

    public PropRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new GeoModel<>() {
            private ResourceLocation rl(String dir, String kind, String ext) {
                return new ResourceLocation("groidcinematics", dir + kind + ext);
            }

            @Override
            public ResourceLocation getModelResource(KotmPropEntity e) {
                return rl("geo/kotm_fx/", e.kind(), ".geo.json");
            }

            @Override
            public ResourceLocation getTextureResource(KotmPropEntity e) {
                int n = frames(e.kind());
                if (n <= 1) return rl("textures/kotm/fx/", e.kind(), ".png");
                int f = Math.min(n - 1, (int) (e.progress(0) * n));      // the flipbook spread over the prop's life
                return rl("textures/kotm/fx/", e.kind() + "_" + f, ".png");
            }

            @Override
            public ResourceLocation getAnimationResource(KotmPropEntity e) {
                return rl("animations/kotm_fx/", e.kind(), ".animation.json");
            }
        });
        this.shadowRadius = 0;
    }

    @Override
    public void preRender(PoseStack pose, KotmPropEntity e, BakedGeoModel model, MultiBufferSource buf, VertexConsumer vc, boolean reRender, float pt, int light, int overlay, float r, float g, float b, float a) {
        super.preRender(pose, e, model, buf, vc, reRender, pt, light, overlay, r, g, b, a);
    }

    @Override
    protected void applyRotations(KotmPropEntity e, PoseStack pose, float ageInTicks, float rotationYaw, float pt) {
        pose.mulPose(Axis.YP.rotationDegrees(180F - e.yaw()));
        pose.mulPose(Axis.XP.rotationDegrees(e.pitch()));
        float s = e.scale();
        pose.scale(s, s, s);
    }

    @Override
    public RenderType getRenderType(KotmPropEntity e, ResourceLocation tex, MultiBufferSource buf, float pt) {
        return e.glow() ? RenderType.entityTranslucentEmissive(tex) : RenderType.entityCutoutNoCull(tex);
    }

    @Override
    protected int getBlockLightLevel(KotmPropEntity e, net.minecraft.core.BlockPos pos) {
        return e.glow() ? 15 : super.getBlockLightLevel(e, pos);
    }
}
