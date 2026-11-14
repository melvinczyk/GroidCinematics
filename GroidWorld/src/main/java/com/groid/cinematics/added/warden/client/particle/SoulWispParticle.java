package com.groid.cinematics.added.warden.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;

public class SoulWispParticle extends TextureSheetParticle {
   private final SpriteSet sprites;
   private final float wanderPhase;

   protected SoulWispParticle(ClientLevel level, double x, double y, double z, double dx, double dy, double dz, SpriteSet sprites) {
      super(level, x, y, z, dx, dy, dz);
      this.sprites = sprites;
      this.wanderPhase = this.random.nextFloat() * 20.0F;
      this.lifetime = 24 + this.random.nextInt(16);
      this.gravity = -0.02F;
      this.friction = 0.94F;
      this.quadSize = 0.1F + this.random.nextFloat() * 0.06F;
      this.hasPhysics = false;
      this.xd = dx + (this.random.nextDouble() - 0.5D) * 0.01D;
      this.yd = dy;
      this.zd = dz + (this.random.nextDouble() - 0.5D) * 0.01D;
      this.setSpriteFromAge(sprites);
   }

   public void tick() {
      super.tick();
      this.xd += (double)Mth.sin(((float)this.age + this.wanderPhase) * 0.22F) * 8.0E-4D;
      this.zd += (double)Mth.cos(((float)this.age + this.wanderPhase) * 0.19F) * 8.0E-4D;
      this.alpha = Mth.clamp(1.4F - (float)this.age / (float)this.lifetime * 1.4F, 0.0F, 1.0F);
      this.setSpriteFromAge(this.sprites);
   }

   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
   }

   public int getLightColor(float partialTick) {
      return 15728880;
   }

   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Provider(SpriteSet sprites) {
         this.sprites = sprites;
      }

      public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double dx, double dy, double dz) {
         return new SoulWispParticle(level, x, y, z, dx, dy, dz, this.sprites);
      }
   }
}
