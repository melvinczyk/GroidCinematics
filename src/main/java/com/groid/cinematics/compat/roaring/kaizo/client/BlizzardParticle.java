package com.groid.cinematics.compat.roaring.kaizo.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

/** A flake of the Kaizo Knight's storm: it streams across the arena, falling. */
public class BlizzardParticle extends TextureSheetParticle {
    protected BlizzardParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
        super(level, x, y, z);
        this.lifetime = 16 + this.random.nextInt(15);
        this.gravity = 0.0F;
        this.hasPhysics = false;
        this.quadSize = 0.1F + this.random.nextFloat() * 0.2F;
        this.xd = 0.65D + this.random.nextDouble() * 0.75D;
        this.yd = -0.48D - this.random.nextDouble() * 0.55D;
        this.zd = (this.random.nextDouble() - 0.5D) * 0.42D;
        this.pickSprite(sprites);
    }

    @Override
    public void tick() {
        super.tick();
        this.xd *= 1.008D;
        this.yd -= 0.008D;
        this.alpha = Math.min(1.0F, (float) (this.lifetime - this.age) / 5.0F);
    }

    @Override
    public int getLightColor(float partialTick) {
        return 15728880;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xs, double ys, double zs) {
            return new BlizzardParticle(level, x, y, z, this.sprites);
        }
    }
}
