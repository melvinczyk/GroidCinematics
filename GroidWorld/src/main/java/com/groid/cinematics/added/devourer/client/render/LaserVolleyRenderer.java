package com.groid.cinematics.added.devourer.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.groid.cinematics.added.devourer.client.render.DogRenderTypes;
import com.groid.cinematics.added.devourer.entity.projectile.DogLaserVolleyEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class LaserVolleyRenderer
extends EntityRenderer<DogLaserVolleyEntity> {
    private static final float TELEGRAPH_HALF_WIDTH = 0.06f;
    private static final float FRINGE_HALF_WIDTH = 1.05f;
    private static final float GLOW_HALF_WIDTH = 0.85f;
    private static final float VOID_HALF_WIDTH = 0.38f;
    private static final float FILAMENT_HALF_WIDTH = 0.1f;
    private static final float FRINGE_OFFSET = 0.55f;
    private static final float FRINGE_WOBBLE = 0.18f;
    private static final float FLASH_BOOST = 1.6f;

    public LaserVolleyRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    public boolean shouldRender(DogLaserVolleyEntity entity, Frustum frustum, double camX, double camY, double camZ) {
        return true;
    }

    public void render(DogLaserVolleyEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        float fade;
        int telegraph = entity.getTelegraphTicks();
        int fireEnd = entity.getFireEndTicks();
        float time = (float)entity.tickCount + partialTick;
        boolean firing = entity.isFiringAt(time);
        boolean fading = time > (float)fireEnd;
        float f = fade = fading ? Mth.clamp((float)(1.0f - (time - (float)fireEnd) / 8.0f), (float)0.0f, (float)1.0f) : 1.0f;
        if (fade <= 0.0f) {
            return;
        }
        Vec3 entityPos = entity.getPosition(partialTick);
        Vec3 cameraPos = this.entityRenderDispatcher.camera.getPosition();
        Matrix4f pose = poseStack.last().pose();
        VertexConsumer additive = bufferSource.getBuffer(DogRenderTypes.ADDITIVE_BEAM);
        VertexConsumer voidCore = firing || fading ? bufferSource.getBuffer(DogRenderTypes.VOID_BEAM) : null;
        float armProgress = Mth.clamp((float)(time / (float)telegraph), (float)0.0f, (float)1.0f);
        float pulseSpeed = 0.5f + armProgress * 0.7f;
        int telegraphAlpha = (int)((80.0f + 60.0f * armProgress) * (0.6f + 0.4f * (float)Math.sin(time * pulseSpeed)));
        float flash = firing ? 1.0f + 1.6f * (float)Math.exp(-(time - (float)entity.getBurstStart(time)) * 0.55f) : 1.0f;
        float widthScale = flash * (fading ? 0.35f + 0.65f * fade : 1.0f);
        int beamIndex = 0;
        for (DogLaserVolleyEntity.Beam beam : entity.getBeamsFor(time)) {
            Vec3 end;
            Vec3 worldMid;
            Vec3 toCamera;
            ++beamIndex;
            Vec3 start = beam.origin();
            Vec3 axis = entity.beamDirection(beam);
            Vec3 side = axis.cross(toCamera = cameraPos.subtract(worldMid = entityPos.add(start.add(end = start.add(axis.scale((double)beam.length()))).scale(0.5))));
            if (side.lengthSqr() < 1.0E-6 && (side = axis.cross(new Vec3(0.0, 1.0, 0.0))).lengthSqr() < 1.0E-6) {
                side = axis.cross(new Vec3(1.0, 0.0, 0.0));
            }
            side = side.normalize();
            Vec3 crossSide = axis.cross(side).normalize();
            boolean big = beam.big();
            if (!firing && !fading) {
                float telegraphFactor;
                if (time > (float)telegraph) continue;
                float f2 = telegraphFactor = entity.isDeceptive() && time <= (float)telegraph * 0.55f ? 0.35f : 1.0f;
                if (entity.isTriple()) {
                    int index = beamIndex - 1;
                    int group = index < entity.firstPatternSize() ? 0 : (index < entity.firstPatternSize() + entity.secondPatternSize() ? 1 : 2);
                    float groupStart = (float)telegraph * 0.22f * (float)group;
                    float reveal = Mth.clamp((float)((time - groupStart) / 4.0f), (float)0.0f, (float)1.0f);
                    if (reveal <= 0.0f) continue;
                    telegraphFactor *= reveal;
                }
                if (big) {
                    LaserVolleyRenderer.drawBeam(additive, pose, start, end, side, crossSide, beam.radius() * 0.35f, 150, 40, 255, (int)((float)telegraphAlpha * telegraphFactor * 0.8f));
                    LaserVolleyRenderer.drawBeam(additive, pose, start, end, side, crossSide, 0.12f, 220, 140, 255, (int)((float)telegraphAlpha * telegraphFactor));
                    continue;
                }
                LaserVolleyRenderer.drawBeam(additive, pose, start, end, side, crossSide, 0.06f, 80, 255, 255, (int)((float)telegraphAlpha * telegraphFactor));
                continue;
            }
            float phase = (float)beamIndex * 2.3999f;
            float flicker = 0.9f + 0.1f * (float)Math.sin(time * 1.7f + phase);
            float width = widthScale * flicker;
            float fringeHalf = big ? beam.radius() * 1.15f : 1.05f;
            float glowHalf = big ? beam.radius() : 0.85f;
            float voidHalf = big ? beam.radius() * 0.45f : 0.38f;
            float filamentHalf = big ? beam.radius() * 0.14f : 0.1f;
            float wobble = 0.18f * (float)Math.sin(time * 0.9f + phase);
            Vec3 fringeShift = side.scale((double)((big ? 1.21f : 0.55f) + wobble));
            int fringeAlpha = (int)(60.0f * fade);
            if (big) {
                LaserVolleyRenderer.drawBeamOffset(additive, pose, start, end, side, crossSide, fringeShift, fringeHalf * width, 255, 40, 40, fringeAlpha);
                LaserVolleyRenderer.drawBeamOffset(additive, pose, start, end, side, crossSide, fringeShift.scale(-1.0), fringeHalf * width, 40, 220, 255, fringeAlpha);
                LaserVolleyRenderer.drawBeam(additive, pose, start, end, side, crossSide, fringeHalf * 1.25f * width, 150, 60, 255, (int)(70.0f * fade));
                LaserVolleyRenderer.drawBeam(additive, pose, start, end, side, crossSide, glowHalf * width, 255, 60, 235, (int)(185.0f * fade));
            } else {
                LaserVolleyRenderer.drawBeamOffset(additive, pose, start, end, side, crossSide, fringeShift, fringeHalf * width, 60, 210, 255, fringeAlpha);
                LaserVolleyRenderer.drawBeamOffset(additive, pose, start, end, side, crossSide, fringeShift.scale(-1.0), fringeHalf * width, 30, 140, 220, fringeAlpha);
                LaserVolleyRenderer.drawBeam(additive, pose, start, end, side, crossSide, glowHalf * width, 70, 215, 255, (int)(150.0f * fade));
            }
            LaserVolleyRenderer.drawBeam(voidCore, pose, start, end, side, crossSide, voidHalf * width, 8, 0, 14, (int)(235.0f * fade * flicker));
            if (big) {
                LaserVolleyRenderer.drawBeam(additive, pose, start, end, side, crossSide, filamentHalf * width, 255, 240, 255, (int)(255.0f * fade));
                continue;
            }
            LaserVolleyRenderer.drawBeam(additive, pose, start, end, side, crossSide, filamentHalf * width, 220, 250, 255, (int)(255.0f * fade));
        }
    }

    private static void drawBeam(VertexConsumer consumer, Matrix4f pose, Vec3 start, Vec3 end, Vec3 side, Vec3 crossSide, float halfWidth, int r, int g, int b, int a) {
        LaserVolleyRenderer.quad(consumer, pose, start, end, side.scale((double)halfWidth), r, g, b, a);
        LaserVolleyRenderer.quad(consumer, pose, start, end, crossSide.scale((double)halfWidth), r, g, b, a);
    }

    private static void drawBeamOffset(VertexConsumer consumer, Matrix4f pose, Vec3 start, Vec3 end, Vec3 side, Vec3 crossSide, Vec3 shift, float halfWidth, int r, int g, int b, int a) {
        Vec3 s = start.add(shift);
        Vec3 e = end.add(shift);
        LaserVolleyRenderer.quad(consumer, pose, s, e, side.scale((double)halfWidth), r, g, b, a);
        LaserVolleyRenderer.quad(consumer, pose, s, e, crossSide.scale((double)halfWidth), r, g, b, a);
    }

    private static void quad(VertexConsumer consumer, Matrix4f pose, Vec3 start, Vec3 end, Vec3 halfSide, int r, int g, int b, int a) {
        LaserVolleyRenderer.vertex(consumer, pose, start.subtract(halfSide), r, g, b, a);
        LaserVolleyRenderer.vertex(consumer, pose, start.add(halfSide), r, g, b, a);
        LaserVolleyRenderer.vertex(consumer, pose, end.add(halfSide), r, g, b, a);
        LaserVolleyRenderer.vertex(consumer, pose, end.subtract(halfSide), r, g, b, a);
    }

    private static void vertex(VertexConsumer consumer, Matrix4f pose, Vec3 pos, int r, int g, int b, int a) {
        consumer.vertex(pose, (float)pos.x, (float)pos.y, (float)pos.z).color(r, g, b, a).endVertex();
    }

    public ResourceLocation getTextureLocation(DogLaserVolleyEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}

