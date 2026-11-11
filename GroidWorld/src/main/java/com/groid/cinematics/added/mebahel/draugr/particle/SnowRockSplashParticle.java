package com.groid.cinematics.added.mebahel.draugr.particle;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;

@OnlyIn(Dist.CLIENT)
public class SnowRockSplashParticle extends TextureSheetParticle {
   protected SnowRockSplashParticle(ClientLevel clientWorld, double xCord, double yCord, double zCord, double xd, double yd, double zd) {
      super(clientWorld, xCord, yCord, zCord, xd, yd, zd);
      this.friction = 0.92F;
      this.x = xd;
      this.y = yd;
      this.z = zd;
      this.quadSize *= 1.85F;
      this.lifetime = 8;
      this.rCol = 1.0F;
      this.gCol = 1.0F;
      this.bCol = 1.0F;
   }

   public void tick() {
      super.tick();
      this.fadeOut();
   }

   private void fadeOut() {
      this.alpha = -(1.0F / (float)this.lifetime) * (float)this.age + 1.0F;
   }

   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
   }

   @OnlyIn(Dist.CLIENT)
   public static class Factory implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Factory(SpriteSet spriteSet) {
         this.sprites = spriteSet;
      }

      public Particle createParticle(SimpleParticleType particleType, ClientLevel level, double x, double y, double z, double dx, double dy, double dz) {
         SnowRockSplashParticle snowRockSplashParticle = new SnowRockSplashParticle(level, x, y, z, dx, dy, dz);
         snowRockSplashParticle.setAlpha(0.95F);
         snowRockSplashParticle.pickSprite(this.sprites);
         return snowRockSplashParticle;
      }
   }
}
