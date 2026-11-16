/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.github.L_Ender.cataclysm.client.particle.Options.CustomPoofParticleOptions
 *  com.github.L_Ender.cataclysm.client.particle.Options.NotSpinTrailParticleOptions
 *  com.groid.cinematics.added.lab.iron.Utils
 *  com.groid.cinematics.added.lab.iron.BlastwaveParticleOptions
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.client.player.LocalPlayer
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.api.distmarker.OnlyIn
 *  org.joml.Vector3f
 */
package com.groid.cinematics.added.lab.util;

import com.groid.cinematics.added.lab.LabMod;
import com.groid.cinematics.added.lab.LabParticles;
import com.groid.cinematics.added.lab.particle.charging_trail.ChargingTrailParticleOptions;
import com.groid.cinematics.added.lab.particle.charging_trail_depth.ChargingTrailDepthParticleOptions;
import com.groid.cinematics.added.lab.util.TravelopticsParticleHelper;
import com.github.L_Ender.cataclysm.client.particle.Options.CustomPoofParticleOptions;
import com.github.L_Ender.cataclysm.client.particle.Options.NotSpinTrailParticleOptions;
import com.groid.cinematics.added.lab.iron.Utils;
import com.groid.cinematics.added.lab.iron.BlastwaveParticleOptions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Vector3f;

public class TravelopticsClientHelper {
    @OnlyIn(value=Dist.CLIENT)
    public static void handleClientboundAcidicExplosion(Vec3 pos, float radius) {
        Vec3 motion;
        int i;
        Vec3 posOffset;
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        Level level = player.level();
        double x = pos.x;
        double y = pos.y;
        double z = pos.z;
        level.addParticle((ParticleOptions)new BlastwaveParticleOptions(new Vector3f(0.3f, 1.0f, 0.3f), radius + 1.0f), x, y, z, 0.0, 0.0, 0.0);
        int c = (int)(6.28 * (double)radius) * 2;
        float step = 360.0f / (float)c * ((float)Math.PI / 180);
        float speed = (0.06f + 0.01f * radius) * 2.0f;
        for (int i2 = 0; i2 < c; ++i2) {
            Vec3 vec3 = new Vec3((double)Mth.cos((float)(step * (float)i2)), 0.0, (double)Mth.sin((float)(step * (float)i2))).scale((double)speed);
            posOffset = Utils.getRandomVec3((double)0.5).add(vec3.scale(10.0));
            vec3 = vec3.add(Utils.getRandomVec3((double)0.01));
            level.addParticle((ParticleOptions)LabParticles.ACIDIC_SMOKE_PARTICLE.get(), x + posOffset.x, y + posOffset.y, z + posOffset.z, vec3.x, vec3.y, vec3.z);
        }
        int cloudDensity = 50 + (int)(25.0f * radius);
        for (i = 0; i < cloudDensity; ++i) {
            posOffset = Utils.getRandomVec3((double)1.0).scale((double)(radius * 0.125f));
            motion = posOffset.normalize().scale((double)(speed * 0.5f));
            posOffset = posOffset.add(motion.scale(Utils.getRandomScaled((double)1.0)));
            motion = motion.add(Utils.getRandomVec3((double)(speed * 0.1f)));
            level.addParticle((ParticleOptions)LabParticles.ACIDIC_SMOKE_PARTICLE.get(), x + posOffset.x, y + posOffset.y, z + posOffset.z, motion.x, motion.y, motion.z);
        }
        for (i = 0; i < cloudDensity; i += 2) {
            posOffset = Utils.getRandomVec3((double)1.0).scale((double)(radius * 0.4f));
            motion = posOffset.normalize().scale((double)(speed * 0.5f));
            motion = motion.add(Utils.getRandomVec3((double)0.25));
            level.addParticle((ParticleOptions)LabParticles.ACID_BUBBLE_ENERGY_PARTICLE.get(), true, x + posOffset.x, y + posOffset.y, z + posOffset.z, motion.x, motion.y, motion.z);
            level.addParticle((ParticleOptions)LabParticles.ACID_DROP_PARTICLE.get(), x + posOffset.x * 0.5, y + posOffset.y * 0.5, z + posOffset.z * 0.5, motion.x, motion.y, motion.z);
        }
        for (i = 0; i < cloudDensity; i += 2) {
            posOffset = Utils.getRandomVec3((double)radius).scale((double)0.2f);
            motion = posOffset.normalize().scale(0.8);
            motion = motion.add(Utils.getRandomVec3((double)0.18));
            level.addParticle(TravelopticsParticleHelper.ACIDIC_SPARKS, x + posOffset.x * 0.5, y + posOffset.y * 0.5, z + posOffset.z * 0.5, motion.x, motion.y, motion.z);
        }
    }

    @OnlyIn(value=Dist.CLIENT)
    public static void handleClientboundAquaExplosion(Vec3 pos, float radius) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        Level level = player.level();
        double x = pos.x;
        double y = pos.y;
        double z = pos.z;
        float[] rgb = new float[]{0.46f, 0.83f, 0.96f};
        level.addParticle((ParticleOptions)new BlastwaveParticleOptions(new Vector3f(rgb[0], rgb[1], rgb[2]), radius + 1.0f), x, y, z, 0.0, 0.0, 0.0);
        int splashCount = 8 + (int)(radius * 1.5f);
        for (int i = 0; i < splashCount; ++i) {
            double angle = player.getRandom().nextDouble() * 2.0 * Math.PI;
            double spawnDistance = (double)radius * (0.5 + player.getRandom().nextDouble() * 0.5);
            double spawnX = x + Math.cos(angle) * spawnDistance;
            double spawnY = y + 0.1;
            double spawnZ = z + Math.sin(angle) * spawnDistance;
            float velocity = 1.2f + player.getRandom().nextFloat() * 1.0f;
            double extraX = spawnX + (double)velocity * Math.cos(angle);
            double extraY = spawnY + (double)0.8f + (double)(player.getRandom().nextFloat() * 1.2f);
            double extraZ = spawnZ + (double)velocity * Math.sin(angle);
            level.addParticle((ParticleOptions)new NotSpinTrailParticleOptions(rgb[0], rgb[1], rgb[2], 0.04f, 0.6f, 0.75f, 0.0, 50 + player.getRandom().nextInt(30)), spawnX, spawnY, spawnZ, extraX, extraY, extraZ);
        }
        int bubbleCount = Math.round(radius * 4.0f);
        for (int i = 0; i < bubbleCount; ++i) {
            double angle = player.getRandom().nextDouble() * 2.0 * Math.PI;
            double distance = player.getRandom().nextDouble() * (double)radius * 0.8;
            double particleX = x + Math.cos(angle) * distance;
            double particleY = y + 0.1;
            double particleZ = z + Math.sin(angle) * distance;
            double motionX = (player.getRandom().nextDouble() - 0.5) * 0.15;
            double motionY = 0.3 + player.getRandom().nextDouble() * 0.4;
            double motionZ = (player.getRandom().nextDouble() - 0.5) * 0.15;
            level.addParticle((ParticleOptions)LabParticles.WATER_BUBBLE_ENERGY_PARTICLE.get(), particleX, particleY, particleZ, motionX, motionY, motionZ);
        }
        int foamCount = Math.round(radius * 3.5f);
        for (int i = 0; i < foamCount; ++i) {
            double angle = player.getRandom().nextDouble() * 2.0 * Math.PI;
            double distance = player.getRandom().nextDouble() * (double)radius * 0.7;
            double particleX = x + Math.cos(angle) * distance;
            double particleY = y + 0.2;
            double particleZ = z + Math.sin(angle) * distance;
            int rand = player.getRandom().nextInt(30) - 15;
            int r = Math.max(0, Math.min(255, (int)(rgb[0] * 255.0f) + rand));
            int g = Math.max(0, Math.min(255, (int)(rgb[1] * 255.0f) + rand));
            int b = Math.max(0, Math.min(255, (int)(rgb[2] * 255.0f) + rand));
            double motionX = (player.getRandom().nextDouble() - 0.5) * 0.3;
            double motionY = 0.2 + player.getRandom().nextDouble() * 0.3;
            double motionZ = (player.getRandom().nextDouble() - 0.5) * 0.3;
            level.addParticle((ParticleOptions)new CustomPoofParticleOptions(r, g, b, 0.15f), particleX, particleY, particleZ, motionX, motionY, motionZ);
        }
        int dropCount = Math.round(radius * 2.5f);
        for (int i = 0; i < dropCount; ++i) {
            double angle = player.getRandom().nextDouble() * 2.0 * Math.PI;
            double distance = player.getRandom().nextDouble() * (double)radius * 0.6;
            double particleX = x + Math.cos(angle) * distance;
            double particleY = y + 0.3;
            double particleZ = z + Math.sin(angle) * distance;
            double motionX = (player.getRandom().nextDouble() - 0.5) * 0.4;
            double motionY = 0.4 + player.getRandom().nextDouble() * 0.3;
            double motionZ = (player.getRandom().nextDouble() - 0.5) * 0.4;
            level.addParticle((ParticleOptions)LabParticles.WATER_DROP_PARTICLE.get(), particleX, particleY, particleZ, motionX, motionY, motionZ);
        }
    }

    @OnlyIn(value=Dist.CLIENT)
    public static void handleClientboundSpawnChargingTrailParticle(float r, float g, float b, int lifetime, boolean curved, boolean preservePath, float thickness, boolean respectDepth, double x, double y, double z, double xEnd, double yEnd, double zEnd) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        Level level = player.level();
        if (respectDepth) {
            ChargingTrailDepthParticleOptions particleOptions = new ChargingTrailDepthParticleOptions(r, g, b, lifetime, curved, preservePath, thickness);
            level.addParticle((ParticleOptions)particleOptions, true, x, y, z, xEnd, yEnd, zEnd);
        } else {
            ChargingTrailParticleOptions particleOptions = new ChargingTrailParticleOptions(r, g, b, lifetime, curved, preservePath, thickness);
            level.addParticle((ParticleOptions)particleOptions, true, x, y, z, xEnd, yEnd, zEnd);
        }
    }

    @OnlyIn(value=Dist.CLIENT)
    public static void openBossScreen(String bossKey, int entityId) {}   // GROID: no boss info screen

    @OnlyIn(value=Dist.CLIENT)
    public static void forceLookAtEntity(int entityId, boolean lookAtEyeHeight, double yOffset) {
        double dz;
        double dy;
        double dx;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return;
        }
        Entity entity = mc.level.getEntity(entityId);
        if (entity == null) {
            return;
        }
        if (lookAtEyeHeight) {
            Vec3 eyePos = entity.getEyePosition();
            Vec3 playerEyePos = mc.player.getEyePosition();
            dx = eyePos.x - playerEyePos.x;
            dy = eyePos.y - playerEyePos.y;
            dz = eyePos.z - playerEyePos.z;
        } else {
            Vec3 playerEyePos = mc.player.getEyePosition();
            Vec3 targetPos = entity.position().add(0.0, yOffset, 0.0);
            dx = targetPos.x - playerEyePos.x;
            dy = targetPos.y - playerEyePos.y;
            dz = targetPos.z - playerEyePos.z;
        }
        double horizontalDist = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float)(Mth.atan2((double)dz, (double)dx) * 57.29577951308232) - 90.0f;
        float pitch = (float)(-(Mth.atan2((double)dy, (double)horizontalDist) * 57.29577951308232));
        mc.player.setYRot(yaw);
        mc.player.setXRot(pitch);
        mc.player.setYHeadRot(yaw);
        mc.player.yRotO = yaw;
        mc.player.xRotO = pitch;
        mc.player.yHeadRotO = yaw;
    }

    @OnlyIn(value=Dist.CLIENT)
    public static void openLabComputerScreen(boolean verified) {}   // GROID: no lab computer
}

