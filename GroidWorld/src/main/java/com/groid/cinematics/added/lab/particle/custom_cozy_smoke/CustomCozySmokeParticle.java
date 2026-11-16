/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.client.particle.Particle
 *  net.minecraft.client.particle.ParticleProvider
 *  net.minecraft.client.particle.ParticleRenderType
 *  net.minecraft.client.particle.SpriteSet
 *  net.minecraft.client.particle.TextureSheetParticle
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.api.distmarker.OnlyIn
 *  org.jetbrains.annotations.NotNull
 */
package com.groid.cinematics.added.lab.particle.custom_cozy_smoke;

import com.groid.cinematics.added.lab.particle.custom_cozy_smoke.CustomCozySmokeParticleOptions;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(value=Dist.CLIENT)
public class CustomCozySmokeParticle
extends TextureSheetParticle {
    private final SpriteSet sprites;

    protected CustomCozySmokeParticle(ClientLevel level, double x, double y, double z, double xd, double yd, double zd, SpriteSet spriteSet, CustomCozySmokeParticleOptions options) {
        super(level, x, y, z, xd, yd, zd);
        this.xd = xd;
        this.yd = yd;
        this.zd = zd;
        this.quadSize = options.getSize();
        this.lifetime = options.getAge();
        this.gravity = options.getGravity();
        this.rCol = 1.0f;
        this.gCol = 1.0f;
        this.bCol = 1.0f;
        this.sprites = spriteSet;
        this.setSpriteFromAge(spriteSet);
        this.friction = 0.96f;
    }

    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
        } else {
            this.setSpriteFromAge(this.sprites);
            float fadeProgress = (float)this.age / (float)this.lifetime;
            this.alpha = 1.0f - fadeProgress;
            this.xd *= (double)this.friction;
            this.yd *= (double)this.friction;
            this.zd *= (double)this.friction;
            this.yd -= (double)this.gravity;
            this.move(this.xd, this.yd, this.zd);
            if (this.onGround) {
                this.xd *= 0.7;
                this.zd *= 0.7;
            }
        }
    }

    @NotNull
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public float getQuadSize(float partialTick) {
        float ageProgress = ((float)this.age + partialTick) / (float)this.lifetime;
        return this.quadSize * (1.0f + ageProgress * 0.5f);
    }

    @OnlyIn(value=Dist.CLIENT)
    public static class Provider
    implements ParticleProvider<CustomCozySmokeParticleOptions> {
        private final SpriteSet sprites;

        public Provider(SpriteSet spriteSet) {
            this.sprites = spriteSet;
        }

        public Particle createParticle(CustomCozySmokeParticleOptions options, ClientLevel level, double x, double y, double z, double xd, double yd, double zd) {
            return new CustomCozySmokeParticle(level, x, y, z, xd, yd, zd, this.sprites, options);
        }
    }
}

