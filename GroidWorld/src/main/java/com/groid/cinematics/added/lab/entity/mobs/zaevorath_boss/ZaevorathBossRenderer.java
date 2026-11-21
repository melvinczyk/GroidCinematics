/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.github.L_Ender.cataclysm.client.particle.Options.RoarParticleOptions
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  org.joml.Vector3d
 *  software.bernie.geckolib.cache.object.BakedGeoModel
 *  software.bernie.geckolib.model.GeoModel
 *  software.bernie.geckolib.renderer.GeoEntityRenderer
 *  software.bernie.geckolib.renderer.GeoRenderer
 */
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss;

import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.ZaevorathBossEntity;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.ZaevorathBossModel;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.ZaevorathEmissiveLayer;
import com.groid.cinematics.added.lab.LabParticles;
import com.groid.cinematics.added.lab.particle.charging_trail_depth.ChargingTrailDepthParticleOptions;
import com.github.L_Ender.cataclysm.client.particle.Options.RoarParticleOptions;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.joml.Vector3d;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.GeoRenderer;

public class ZaevorathBossRenderer
extends GeoEntityRenderer<ZaevorathBossEntity> {
    private int currentTick = -1;

    public ZaevorathBossRenderer(EntityRendererProvider.Context renderManager) {
        this(renderManager, new ZaevorathBossModel());
        this.addRenderLayer(new ZaevorathEmissiveLayer((GeoRenderer<ZaevorathBossEntity>)this));
    }

    /** With another model and no element glow layer: the Dungeon Guardian brings its own tinted layers. */
    protected ZaevorathBossRenderer(EntityRendererProvider.Context renderManager, GeoModel<ZaevorathBossEntity> model) {
        super(renderManager, model);
        this.shadowRadius = 3.5f;
    }

    public void render(ZaevorathBossEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        float scale = 1.0f;
        poseStack.pushPose();
        poseStack.scale(scale, scale, scale);
        this.getGeoModel().getBone("bodymainroot").ifPresent(bone -> bone.setHidden(entity.isHiddenModel()));
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        poseStack.popPose();
    }

    protected float getDeathMaxRotation(ZaevorathBossEntity animatable) {
        return 0.0f;
    }

    public void renderFinal(PoseStack poseStack, ZaevorathBossEntity animatable, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        if (this.currentTick < 0 || this.currentTick != animatable.tickCount) {
            this.currentTick = animatable.tickCount;
            if (animatable.isRoaring()) {
                this.spawnRoarParticles(animatable);
            }
            if (animatable.isChargingBreath()) {
                this.spawnChargingBreathParticles(animatable);
            }
            this.spawnSalivaParticles(animatable);
        }
        super.renderFinal(poseStack, animatable, model, bufferSource, buffer, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
    }

    private void spawnRoarParticles(ZaevorathBossEntity animatable) {
        if (animatable.tickCount % 3 != 0) {
            return;
        }
        this.model.getBone("roarBone").ifPresent(roarBone -> {
            Vector3d roarPos = roarBone.getWorldPosition();
            int[] color = this.getShieldColor(animatable);
            int r = color[0];
            int g = color[1];
            int b = color[2];
            float f = Mth.cos((float)(animatable.yBodyRot * ((float)Math.PI / 180)));
            float f1 = Mth.sin((float)(animatable.yBodyRot * ((float)Math.PI / 180)));
            double theta = (double)animatable.yBodyRot * (Math.PI / 180);
            double vecX = Math.cos(theta += 1.5707963267948966);
            double vecZ = Math.sin(theta);
            double x = roarPos.x() + 0.0 * vecX + (double)(f * 0.0f);
            double y = roarPos.y() + 0.0;
            double z = roarPos.z() + 0.0 * vecZ + (double)(f1 * 0.0f);
            animatable.getCommandSenderWorld().addParticle((ParticleOptions)new RoarParticleOptions(10, r, g, b, 0.8f, 1.0f, 0.8f, 4.0f), x, y, z, 0.0, 0.0, 0.0);
        });
    }

    private void spawnChargingBreathParticles(ZaevorathBossEntity animatable) {
        this.model.getBone("roarBone").ifPresent(roarBone -> {
            Vector3d roarPos = roarBone.getWorldPosition();
            float[] color = this.getShieldColorFloat(animatable);
            int particleCount = 1;
            double sphereRadius = 7.0;
            float yaw = animatable.yHeadRot;
            double yawRadians = Math.toRadians(yaw);
            for (int i = 0; i < particleCount; ++i) {
                double theta = animatable.getRandom().nextDouble() * 2.0 * Math.PI;
                double phi = Math.acos(animatable.getRandom().nextDouble());
                double localX = sphereRadius * Math.sin(phi) * Math.cos(theta);
                double localY = sphereRadius * Math.sin(phi) * Math.sin(theta);
                double localZ = sphereRadius * Math.cos(phi);
                double rotatedX = localX * Math.cos(yawRadians) - localZ * Math.sin(yawRadians);
                double rotatedZ = localX * Math.sin(yawRadians) + localZ * Math.cos(yawRadians);
                double spawnX = roarPos.x() + rotatedX;
                double spawnY = roarPos.y() + localY;
                double spawnZ = roarPos.z() + rotatedZ;
                double targetX = roarPos.x();
                double targetY = roarPos.y();
                double targetZ = roarPos.z();
                animatable.getCommandSenderWorld().addAlwaysVisibleParticle((ParticleOptions)new ChargingTrailDepthParticleOptions(color[0], color[1], color[2], 6, true, false), true, spawnX, spawnY, spawnZ, targetX, targetY, targetZ);
            }
        });
    }

    private void spawnSalivaParticles(ZaevorathBossEntity animatable) {
        float roll;
        int spawnChance;
        int n = spawnChance = animatable.isMouthOpen() ? 8 : 20;
        if (animatable.getRandom().nextInt(spawnChance) > 2) {
            return;
        }
        int emitterIndex = animatable.isMouthOpen() ? ((roll = animatable.getRandom().nextFloat()) < 0.3f ? 5 : (roll < 0.6f ? 6 : (roll < 0.75f ? 1 : (roll < 0.9f ? 2 : (roll < 0.95f ? 3 : 4))))) : ((roll = animatable.getRandom().nextFloat()) < 0.35f ? 1 : (roll < 0.7f ? 2 : (roll < 0.85f ? 3 : 4)));
        String boneName = "saliva_emitter" + emitterIndex;
        this.model.getBone(boneName).ifPresent(emitterBone -> {
            Vector3d emitterPos = emitterBone.getWorldPosition();
            ZaevorathBossEntity.ShieldElement element = animatable.getShieldElement();
            double offsetX = (animatable.getRandom().nextDouble() - 0.5) * 0.1;
            double offsetZ = (animatable.getRandom().nextDouble() - 0.5) * 0.1;
            double velocityX = 0.0;
            double velocityY = 0.0;
            double velocityZ = 0.0;
            if (animatable.shouldAffectSaliva()) {
                float yaw = animatable.yHeadRot;
                double yawRadians = Math.toRadians(yaw + 90.0f);
                velocityX = Math.cos(yawRadians) * 0.3;
                velocityZ = Math.sin(yawRadians) * 0.3;
                velocityY = 0.05;
            }
            switch (element) {
                case FIRE: {
                    animatable.getCommandSenderWorld().addParticle((ParticleOptions)LabParticles.LAVA_DROP_ENERGY_PARTICLE.get(), emitterPos.x() + offsetX, emitterPos.y(), emitterPos.z() + offsetZ, velocityX, velocityY, velocityZ);
                    break;
                }
                case NATURE: {
                    animatable.getCommandSenderWorld().addParticle((ParticleOptions)LabParticles.ACID_DROP_ENERGY_PARTICLE.get(), emitterPos.x() + offsetX, emitterPos.y(), emitterPos.z() + offsetZ, velocityX, velocityY, velocityZ);
                    break;
                }
                case AQUA: {
                    animatable.getCommandSenderWorld().addParticle((ParticleOptions)LabParticles.WATER_DROP_ENERGY_PARTICLE.get(), emitterPos.x() + offsetX, emitterPos.y(), emitterPos.z() + offsetZ, velocityX, velocityY, velocityZ);
                }
            }
        });
    }

    private int[] getShieldColor(ZaevorathBossEntity animatable) {
        int[] nArray;
        if (animatable.isLunarColor()) {
            return new int[]{185, 189, 228};
        }
        switch (animatable.getShieldElement()) {
            default: {
                throw new IncompatibleClassChangeError();
            }
            case NATURE: {
                int[] nArray2 = new int[3];
                nArray2[0] = 34;
                nArray2[1] = 139;
                nArray = nArray2;
                nArray2[2] = 34;
                break;
            }
            case FIRE: {
                int[] nArray3 = new int[3];
                nArray3[0] = 255;
                nArray3[1] = 69;
                nArray = nArray3;
                nArray3[2] = 0;
                break;
            }
            case AQUA: {
                int[] nArray4 = new int[3];
                nArray4[0] = 0;
                nArray4[1] = 191;
                nArray = nArray4;
                nArray4[2] = 255;
            }
        }
        return nArray;
    }

    private float[] getShieldColorFloat(ZaevorathBossEntity animatable) {
        float[] fArray;
        if (animatable.isLunarColor()) {
            return new float[]{0.73f, 0.74f, 0.89f};
        }
        switch (animatable.getShieldElement()) {
            default: {
                throw new IncompatibleClassChangeError();
            }
            case NATURE: {
                float[] fArray2 = new float[3];
                fArray2[0] = 0.55f;
                fArray2[1] = 1.0f;
                fArray = fArray2;
                fArray2[2] = 0.03f;
                break;
            }
            case FIRE: {
                float[] fArray3 = new float[3];
                fArray3[0] = 1.0f;
                fArray3[1] = 0.53f;
                fArray = fArray3;
                fArray3[2] = 0.11f;
                break;
            }
            case AQUA: {
                float[] fArray4 = new float[3];
                fArray4[0] = 0.46f;
                fArray4[1] = 0.83f;
                fArray = fArray4;
                fArray4[2] = 0.96f;
            }
        }
        return fArray;
    }
}

