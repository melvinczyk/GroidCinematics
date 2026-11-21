/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.github.L_Ender.cataclysm.client.particle.AbstractTrailParticle
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  net.minecraft.client.Camera
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.client.particle.Particle
 *  net.minecraft.client.particle.ParticleProvider
 *  net.minecraft.client.renderer.MultiBufferSource$BufferSource
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.api.distmarker.OnlyIn
 */
package com.groid.cinematics.added.lab.particle.charging_trail_depth;

import com.groid.cinematics.added.lab.particle.charging_trail_depth.ChargingTrailDepthParticleOptions;
import com.groid.cinematics.added.lab.render.TravelopticsRenderTypes;
import com.github.L_Ender.cataclysm.client.particle.AbstractTrailParticle;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ChargingTrailDepthParticle
extends AbstractTrailParticle {
    private static final ResourceLocation TRAIL_TEXTURE = ResourceLocation.fromNamespaceAndPath((String)"cataclysm", (String)"textures/particle/gathering_lightning.png");
    private final double xTarget;
    private final double yTarget;
    private final double zTarget;
    private final double totalDistance;
    private double traveledDistance;
    private final boolean curved;
    private final Vec3 straightDirection;
    private final Vec3 perpendicular1;
    private final Vec3 perpendicular2;
    private final double curveFrequency;
    private final double curveAmplitude;
    private final double baseSpeed;
    private final double phaseOffset;
    private final double frequencyVariation;
    private final double amplitudeVariation;
    private final boolean preservePath;
    private boolean reachedTarget = false;
    private int ticksAtTarget = 0;
    private final float thickness;

    protected ChargingTrailDepthParticle(ClientLevel world, double x, double y, double z, double xEnd, double yEnd, double zEnd, float r, float g, float b, int lifetime, boolean curved, boolean preservePath, float thickness) {
        super(world, x, y, z, 0.0, 0.0, 0.0, r, g, b);
        this.alpha = 1.0f;
        this.hasPhysics = false;
        this.gravity = 0.0f;
        this.xTarget = xEnd;
        this.yTarget = yEnd;
        this.zTarget = zEnd;
        Vec3 direction = new Vec3(xEnd - x, yEnd - y, zEnd - z);
        this.totalDistance = direction.length();
        this.traveledDistance = 0.0;
        this.curved = curved;
        this.preservePath = preservePath;
        this.thickness = thickness;
        this.straightDirection = direction.normalize();
        int travelTime = preservePath ? Math.max(lifetime / 2, 1) : lifetime;
        this.baseSpeed = this.totalDistance / (double)Math.max(travelTime, 1);
        RandomSource rand = this.random;
        if (curved) {
            Vec3 arbitrary = Math.abs(this.straightDirection.y) < 0.9 ? new Vec3(0.0, 1.0, 0.0) : new Vec3(1.0, 0.0, 0.0);
            this.perpendicular1 = this.straightDirection.cross(arbitrary).normalize();
            this.perpendicular2 = this.straightDirection.cross(this.perpendicular1).normalize();
            this.curveFrequency = 4.71238898038469;
            this.curveAmplitude = this.totalDistance * 0.06;
            this.phaseOffset = rand.nextDouble() * Math.PI * 2.0;
            this.frequencyVariation = 0.7 + rand.nextDouble() * 0.6;
            this.amplitudeVariation = 0.7 + rand.nextDouble() * 0.6;
            this.xd = this.straightDirection.x * this.baseSpeed;
            this.yd = this.straightDirection.y * this.baseSpeed;
            this.zd = this.straightDirection.z * this.baseSpeed;
        } else {
            this.perpendicular1 = Vec3.ZERO;
            this.perpendicular2 = Vec3.ZERO;
            this.curveFrequency = 0.0;
            this.curveAmplitude = 0.0;
            this.phaseOffset = 0.0;
            this.frequencyVariation = 1.0;
            this.amplitudeVariation = 1.0;
            this.xd = this.straightDirection.x * this.baseSpeed;
            this.yd = this.straightDirection.y * this.baseSpeed;
            this.zd = this.straightDirection.z * this.baseSpeed;
        }
        this.lifetime = lifetime;
    }

    public int getLightColor(float partialTicks) {
        return 240;
    }

    public void render(VertexConsumer vertexConsumer, Camera camera, float partialTick) {
        super.render(vertexConsumer, camera, partialTick);
    }

    public void tick() {
        this.tickTrail();
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        Vec3 motion = new Vec3(this.xd, this.yd, this.zd);
        this.traveledDistance += motion.length();
        float ageProgress = (float)this.age / (float)this.lifetime;
        float progress = (float)Math.min(this.traveledDistance / this.totalDistance, 1.0);
        float widthMultiplier = 1.0f - 4.0f * (progress - 0.5f) * (progress - 0.5f);
        widthMultiplier = Mth.clamp((float)(widthMultiplier * 1.2f), (float)0.3f, (float)1.0f);
        if (this.preservePath) {
            if (this.reachedTarget) {
                float retractProgress = Math.min((float)this.ticksAtTarget / (float)(this.lifetime / 2), 1.0f);
                this.trailA = 1.0f - retractProgress;
            } else {
                this.trailA = Mth.clamp((float)((float)this.age / 3.0f), (float)0.0f, (float)1.0f);
            }
        } else {
            float fadeIn = Mth.clamp((float)((float)this.age / 3.0f), (float)0.0f, (float)1.0f);
            float fadeOut = Mth.clamp((float)((float)(this.lifetime - this.age) / 3.0f), (float)0.0f, (float)1.0f);
            this.trailA = Math.min(fadeIn, fadeOut);
        }
        if (this.preservePath) {
            Vec3 toTarget = new Vec3(this.xTarget - this.x, this.yTarget - this.y, this.zTarget - this.z);
            double distanceToTarget = toTarget.length();
            if (!this.reachedTarget && distanceToTarget < 0.2) {
                this.reachedTarget = true;
                this.xd = 0.0;
                this.yd = 0.0;
                this.zd = 0.0;
            }
            if (this.reachedTarget) {
                ++this.ticksAtTarget;
            } else {
                this.handleMovement(ageProgress, toTarget, distanceToTarget, this.lifetime / 2);
            }
        } else {
            Vec3 toTarget = new Vec3(this.xTarget - this.x, this.yTarget - this.y, this.zTarget - this.z);
            double distanceToTarget = toTarget.length();
            this.handleMovement(ageProgress, toTarget, distanceToTarget, this.lifetime);
        }
        if (this.age++ >= this.lifetime) {
            this.remove();
        } else {
            this.move(this.xd, this.yd, this.zd);
        }
    }

    private void handleMovement(float ageProgress, Vec3 toTarget, double distanceToTarget, int travelLifetime) {
        if (this.curved && (double)ageProgress < 0.92) {
            double targetProgress = Math.min((double)(this.age + 1) / (double)travelLifetime, 1.0);
            double randomizedFrequency = this.curveFrequency * this.frequencyVariation;
            double randomizedAmplitude = this.curveAmplitude * this.amplitudeVariation;
            double wavePhase = targetProgress * randomizedFrequency + this.phaseOffset;
            double sineOffset = Math.sin(wavePhase) * randomizedAmplitude;
            double cosinePhase = wavePhase * 1.3 + this.phaseOffset * 0.5;
            double cosineOffset = Math.cos(cosinePhase) * randomizedAmplitude * 0.3;
            Vec3 straightPos = new Vec3(this.xTarget, this.yTarget, this.zTarget).subtract(this.straightDirection.scale(this.totalDistance * (1.0 - targetProgress)));
            Vec3 curveOffset = this.perpendicular1.scale(sineOffset).add(this.perpendicular2.scale(cosineOffset));
            Vec3 targetCurvePos = straightPos.add(curveOffset);
            Vec3 toCurveTarget = new Vec3(targetCurvePos.x - this.x, targetCurvePos.y - this.y, targetCurvePos.z - this.z);
            double desiredSpeed = this.baseSpeed * 1.05;
            double distance = toCurveTarget.length();
            if (distance > 0.01) {
                Vec3 direction = toCurveTarget.normalize();
                double actualSpeed = Math.min(desiredSpeed, distance * 1.2);
                this.xd = direction.x * actualSpeed;
                this.yd = direction.y * actualSpeed;
                this.zd = direction.z * actualSpeed;
            }
        } else if (distanceToTarget > 0.1) {
            int remainingTicks = Math.max(1, travelLifetime - this.age);
            double requiredSpeed = distanceToTarget / (double)remainingTicks;
            Vec3 direction = toTarget.normalize();
            this.xd = direction.x * requiredSpeed;
            this.yd = direction.y * requiredSpeed;
            this.zd = direction.z * requiredSpeed;
        } else {
            this.xd = 0.0;
            this.yd = 0.0;
            this.zd = 0.0;
        }
    }

    public float getTrailHeight() {
        float progress = (float)Math.min(this.traveledDistance / this.totalDistance, 1.0);
        float base = 0.22f * this.thickness;
        float extra = 0.1f * (1.0f - 4.0f * (progress - 0.5f) * (progress - 0.5f)) * this.thickness;
        float width = base + extra;
        return Mth.clamp((float)width, (float)(0.2f * this.thickness), (float)(0.28f * this.thickness));
    }

    public ResourceLocation getTrailTexture() {
        return TRAIL_TEXTURE;
    }

    public int sampleCount() {
        return Math.min(15, this.lifetime - this.age);
    }

    protected VertexConsumer getVetrexConsumer(MultiBufferSource.BufferSource bufferSource) {
        return bufferSource.getBuffer(TravelopticsRenderTypes.getTrailDepth(this.getTrailTexture()));
    }

    @OnlyIn(value=Dist.CLIENT)
    public static class Provider
    implements ParticleProvider<ChargingTrailDepthParticleOptions> {
        public Particle createParticle(ChargingTrailDepthParticleOptions options, ClientLevel worldIn, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            return new ChargingTrailDepthParticle(worldIn, x, y, z, xSpeed, ySpeed, zSpeed, options.getR(), options.getG(), options.getB(), options.getLifetime(), options.isCurved(), options.isPreservePath(), options.getThickness());
        }
    }
}

