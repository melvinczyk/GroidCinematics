package com.groid.cinematics.added.antarchy.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

/** GROID: AntarchyParticles.BLACK_SPARK: a black crack edged in red that flickers through its frames once, full bright, alpha blended (not added: it is black). */
public class BlackSparkParticle extends TextureSheetParticle {
    private final SpriteSet sprites;

    BlackSparkParticle(ClientLevel level, double x, double y, double z, double dx, double dy, double dz, SpriteSet sprites) {
        super(level, x, y, z);
        this.sprites = sprites;
        this.xd = dx;
        this.yd = dy;
        this.zd = dz;
        this.hasPhysics = false;
        this.gravity = 0;
        this.friction = 0.8F;
        this.lifetime = 7 + random.nextInt(3);
        this.quadSize = 0.6F + random.nextFloat() * 0.7F;
        this.roll = this.oRoll = random.nextFloat() * 6.283F;
        setSpriteFromAge(sprites);
    }

    @Override
    public void tick() {
        super.tick();
        if (!removed) setSpriteFromAge(sprites);
    }

    @Override
    public ParticleRenderType getRenderType() { return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT; }

    @Override
    protected int getLightColor(float pt) { return 0xF000F0; }

    public record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double dx, double dy, double dz) {
            return new BlackSparkParticle(level, x, y, z, dx, dy, dz, sprites);
        }
    }
}
