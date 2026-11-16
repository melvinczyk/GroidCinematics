/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  net.minecraft.client.Camera
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.client.particle.Particle
 *  net.minecraft.client.particle.ParticleProvider
 *  net.minecraft.client.particle.ParticleRenderType
 *  net.minecraft.client.particle.SpriteSet
 *  net.minecraft.client.particle.TextureSheetParticle
 *  net.minecraft.client.renderer.texture.TextureAtlasSprite
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.api.distmarker.OnlyIn
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 */
package com.groid.cinematics.added.lab.particle.jump_indicator;

import com.groid.cinematics.added.lab.particle.jump_indicator.JumpIndicatorPurpleParticleOptions;
import com.groid.cinematics.added.lab.render.TravelopticsRenderTypes;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;

@OnlyIn(value=Dist.CLIENT)
public class JumpIndicatorPurpleParticle
extends TextureSheetParticle {
    private static final double CENTER_OFFSET_Y_RATIO = -1.0;
    private static final double SIDE_OFFSET_X_RATIO = 1.5;
    private static final double SIDE_OFFSET_Y_RATIO = 1.0;
    private final TextureAtlasSprite spriteLeft;
    private final TextureAtlasSprite spriteRight;
    private final TextureAtlasSprite spriteCenter;
    private double offCenterX;
    private double offCenterY;
    private double offCenterZ;
    private double offRightX;
    private double offRightY;
    private double offRightZ;
    private double offLeftX;
    private double offLeftY;
    private double offLeftZ;
    private final int convergenceTicks;
    private final double centerStartY;
    private final double sideStartX;
    private final double sideStartY;

    public JumpIndicatorPurpleParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites, JumpIndicatorPurpleParticleOptions options) {
        super(level, x, y, z);
        float spread = options.getSpread();
        this.xd = 0.0;
        this.yd = 0.0;
        this.zd = 0.0;
        this.hasPhysics = false;
        this.gravity = 0.0f;
        this.quadSize = options.getSize();
        this.convergenceTicks = options.getLifetime();
        this.lifetime = options.getLifetime() + options.getHoldTicks();
        this.centerStartY = -1.0 * (double)spread;
        this.sideStartX = 1.5 * (double)spread;
        this.sideStartY = 1.0 * (double)spread;
        this.age = 0;
        this.lifetime = 2;
        this.setSpriteFromAge(sprites);
        this.spriteLeft = this.sprite;
        this.age = 1;
        this.lifetime = 2;
        this.setSpriteFromAge(sprites);
        this.spriteRight = this.sprite;
        this.age = 3;
        this.lifetime = 3;
        this.setSpriteFromAge(sprites);
        this.spriteCenter = this.sprite;
        this.age = 0;
        this.lifetime = options.getLifetime() + options.getHoldTicks();
        this.sprite = this.spriteCenter;
        this.offCenterX = 0.0;
        this.offCenterY = this.centerStartY;
        this.offCenterZ = 0.0;
        this.offRightX = this.sideStartX;
        this.offRightY = this.sideStartY;
        this.offRightZ = 0.0;
        this.offLeftX = -this.sideStartX;
        this.offLeftY = this.sideStartY;
        this.offLeftZ = 0.0;
    }

    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
            return;
        }
        if (this.age < this.convergenceTicks) {
            float progress = (float)this.age / (float)this.convergenceTicks;
            float eased = 1.0f - (1.0f - progress) * (1.0f - progress) * (1.0f - progress);
            float remaining = 1.0f - eased;
            this.offCenterX = 0.0;
            this.offCenterY = this.centerStartY * (double)remaining;
            this.offCenterZ = 0.0;
            this.offRightX = this.sideStartX * (double)remaining;
            this.offRightY = this.sideStartY * (double)remaining;
            this.offRightZ = 0.0;
            this.offLeftX = -this.sideStartX * (double)remaining;
            this.offLeftY = this.sideStartY * (double)remaining;
            this.offLeftZ = 0.0;
        } else {
            this.offCenterX = 0.0;
            this.offCenterY = 0.0;
            this.offCenterZ = 0.0;
            this.offRightX = 0.0;
            this.offRightY = 0.0;
            this.offRightZ = 0.0;
            this.offLeftX = 0.0;
            this.offLeftY = 0.0;
            this.offLeftZ = 0.0;
        }
    }

    public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
        Quaternionf rotation = camera.rotation();
        float size = this.getQuadSize(partialTicks);
        double baseX = this.xo + (this.x - this.xo) * (double)partialTicks - camera.getPosition().x;
        double baseY = this.yo + (this.y - this.yo) * (double)partialTicks - camera.getPosition().y;
        double baseZ = this.zo + (this.z - this.zo) * (double)partialTicks - camera.getPosition().z;
        int light = this.getLightColor(partialTicks);
        Vector3f camRight = new Vector3f(1.0f, 0.0f, 0.0f);
        camRight.rotate((Quaternionfc)rotation);
        Vector3f camUp = new Vector3f(0.0f, 1.0f, 0.0f);
        camUp.rotate((Quaternionfc)rotation);
        float cOffX = (float)((double)camUp.x() * this.offCenterY);
        float cOffY = (float)((double)camUp.y() * this.offCenterY);
        float cOffZ = (float)((double)camUp.z() * this.offCenterY);
        float rOffX = (float)((double)camRight.x() * this.offRightX + (double)camUp.x() * this.offRightY);
        float rOffY = (float)((double)camRight.y() * this.offRightX + (double)camUp.y() * this.offRightY);
        float rOffZ = (float)((double)camRight.z() * this.offRightX + (double)camUp.z() * this.offRightY);
        float lOffX = (float)((double)camRight.x() * this.offLeftX + (double)camUp.x() * this.offLeftY);
        float lOffY = (float)((double)camRight.y() * this.offLeftX + (double)camUp.y() * this.offLeftY);
        float lOffZ = (float)((double)camRight.z() * this.offLeftX + (double)camUp.z() * this.offLeftY);
        this.drawQuad(buffer, rotation, size, baseX + (double)cOffX, baseY + (double)cOffY, baseZ + (double)cOffZ, this.spriteCenter, light);
        this.drawQuad(buffer, rotation, size, baseX + (double)rOffX, baseY + (double)rOffY, baseZ + (double)rOffZ, this.spriteRight, light);
        this.drawQuad(buffer, rotation, size, baseX + (double)lOffX, baseY + (double)lOffY, baseZ + (double)lOffZ, this.spriteLeft, light);
    }

    private void drawQuad(VertexConsumer buffer, Quaternionf rotation, float size, double cx, double cy, double cz, TextureAtlasSprite spr, int light) {
        Vector3f[] corners;
        for (Vector3f c : corners = new Vector3f[]{new Vector3f(-1.0f, -1.0f, 0.0f), new Vector3f(-1.0f, 1.0f, 0.0f), new Vector3f(1.0f, 1.0f, 0.0f), new Vector3f(1.0f, -1.0f, 0.0f)}) {
            c.rotate((Quaternionfc)rotation);
            c.mul(size);
            c.add((float)cx, (float)cy, (float)cz);
        }
        float u0 = spr.getU0();
        float u1 = spr.getU1();
        float v0 = spr.getV0();
        float v1 = spr.getV1();
        buffer.vertex((double)corners[0].x(), (double)corners[0].y(), (double)corners[0].z()).uv(u0, v1).color(this.rCol, this.gCol, this.bCol, this.alpha).uv2(light).endVertex();
        buffer.vertex((double)corners[1].x(), (double)corners[1].y(), (double)corners[1].z()).uv(u0, v0).color(this.rCol, this.gCol, this.bCol, this.alpha).uv2(light).endVertex();
        buffer.vertex((double)corners[2].x(), (double)corners[2].y(), (double)corners[2].z()).uv(u1, v0).color(this.rCol, this.gCol, this.bCol, this.alpha).uv2(light).endVertex();
        buffer.vertex((double)corners[3].x(), (double)corners[3].y(), (double)corners[3].z()).uv(u1, v1).color(this.rCol, this.gCol, this.bCol, this.alpha).uv2(light).endVertex();
    }

    public ParticleRenderType getRenderType() {
        return TravelopticsRenderTypes.PARTICLE_RENDER_TYPE_OVERLAY;
    }

    public int getLightColor(float partialTick) {
        return 0xF000F0;
    }

    @OnlyIn(value=Dist.CLIENT)
    public static class Provider
    implements ParticleProvider<JumpIndicatorPurpleParticleOptions> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        public Particle createParticle(JumpIndicatorPurpleParticleOptions options, ClientLevel level, double x, double y, double z, double xd, double yd, double zd) {
            return new JumpIndicatorPurpleParticle(level, x, y, z, this.sprites, options);
        }
    }
}

