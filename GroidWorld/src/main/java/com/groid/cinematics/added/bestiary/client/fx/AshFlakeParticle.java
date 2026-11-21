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
 *  net.minecraft.core.particles.SimpleParticleType
 *  net.minecraft.util.Mth
 */
package com.groid.cinematics.added.bestiary.client.fx;

import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;

public class AshFlakeParticle
extends TextureSheetParticle {
    private static final int BUDGET = 650;
    private static final AtomicInteger LIVE = new AtomicInteger();
    private final float swayPhase;
    private final float swayRate;
    private final float sway;

    public static boolean room() {
        return LIVE.get() < 650;
    }

    protected AshFlakeParticle(ClientLevel level, double x, double y, double z, double vx, double vy, double vz, SpriteSet sprites, boolean puff) {
        super(level, x, y, z, 0.0, 0.0, 0.0);
        this.pickSprite(sprites);
        this.xd = vx;
        this.yd = vy;
        this.zd = vz;
        this.friction = puff ? 0.9f : 0.965f;
        this.gravity = puff ? 0.1f : 0.012f;
        this.hasPhysics = true;
        this.lifetime = puff ? 24 + this.random.nextInt(24) : 70 + this.random.nextInt(90);
        LIVE.incrementAndGet();
        this.quadSize = (puff ? 0.06f : 0.045f) * (0.7f + this.random.nextFloat() * 0.9f);
        float tone = 0.72f + this.random.nextFloat() * 0.28f;
        this.setColor(tone, tone * 0.985f, tone * 0.95f);
        this.alpha = puff ? 0.85f : 0.7f;
        this.oRoll = this.roll = this.random.nextFloat() * ((float)Math.PI * 2);
        this.swayPhase = this.random.nextFloat() * ((float)Math.PI * 2);
        this.swayRate = 0.05f + this.random.nextFloat() * 0.07f;
        this.sway = (puff ? 0.004f : 0.01f) * (0.5f + this.random.nextFloat());
    }

    public void remove() {
        super.remove();
        LIVE.decrementAndGet();
    }

    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public void tick() {
        this.oRoll = this.roll;
        this.roll += 0.06f;
        float t = this.swayPhase + (float)this.age * this.swayRate;
        this.xd += (double)(Mth.cos((float)t) * this.sway);
        this.zd += (double)(Mth.sin((float)(t * 0.83f)) * this.sway);
        if (this.age > this.lifetime - 40) {
            this.alpha = Math.max(0.0f, this.alpha - 0.02f);
        }
        super.tick();
        if (this.onGround) {
            this.xd *= 0.6;
            this.zd *= 0.6;
        }
    }

    public static class Puff
    implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Puff(SpriteSet sprites) {
            this.sprites = sprites;
        }

        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double vx, double vy, double vz) {
            return AshFlakeParticle.room() ? new AshFlakeParticle(level, x, y, z, vx, vy, vz, this.sprites, true) : null;
        }
    }

    public static class Drift
    implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Drift(SpriteSet sprites) {
            this.sprites = sprites;
        }

        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double vx, double vy, double vz) {
            return AshFlakeParticle.room() ? new AshFlakeParticle(level, x, y, z, vx, vy, vz, this.sprites, false) : null;
        }
    }
}

