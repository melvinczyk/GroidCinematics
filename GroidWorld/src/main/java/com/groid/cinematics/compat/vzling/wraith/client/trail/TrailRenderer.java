package com.groid.cinematics.compat.vzling.wraith.client.trail;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector4f;

public class TrailRenderer {
    public static void render(Trail trail, VertexConsumer consumer, PoseStack stack, int light) {
        List<TrailPoint> points = trail.getRenderPoints();
        int size = points.size();
        if (size >= 2) {
            PoseStack.Pose pose = stack.last();

            for(int i = 0; i < size - 1; ++i) {
                TrailPoint from = (TrailPoint)points.get(i);
                TrailPoint to = (TrailPoint)points.get(i + 1);
                Vec3 fromUpper = from.pos().add(from.offset());
                Vec3 toUpper = to.pos().add(to.offset());
                Vec3 toLower = to.pos().subtract(to.offset());
                Vec3 fromLower = from.pos().subtract(from.offset());
                Vector4f fromColor = from.color();
                Vector4f toColor = to.color();
                float fromAlpha = fromColor.w() * from.progressFactor();
                float toAlpha = toColor.w() * to.progressFactor();
                float fromU = from.progressFactor();
                float toU = to.progressFactor();
                vertex(consumer, pose, fromUpper, fromU, 0.0F, fromColor, fromAlpha, light);
                vertex(consumer, pose, toUpper, toU, 0.0F, toColor, toAlpha, light);
                vertex(consumer, pose, toLower, toU, 1.0F, toColor, toAlpha, light);
                vertex(consumer, pose, fromLower, fromU, 1.0F, fromColor, fromAlpha, light);
            }

        }
    }

    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, Vec3 pos, float u, float v, Vector4f color, float alpha, int light) {
        consumer.vertex(pose.pose(), (float)pos.x(), (float)pos.y(), (float)pos.z()).color(color.x(), color.y(), color.z(), alpha).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0.0F, 1.0F, 0.0F).endVertex();
    }
}
