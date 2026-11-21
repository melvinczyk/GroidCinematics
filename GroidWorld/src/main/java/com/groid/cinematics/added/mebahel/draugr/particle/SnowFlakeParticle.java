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
public class SnowFlakeParticle extends TextureSheetParticle {
   protected SnowFlakeParticle(ClientLevel clientWorld, double xCord, double yCord, double zCord, double xd, double yd, double zd) {
      super(clientWorld, xCord, yCord, zCord, xd, yd, zd);
      this.friction = 0.99F;
      this.quadSize *= 0.8F;
      this.lifetime = 20;
      this.rCol = 1.0F;
      this.gCol = 1.0F;
      this.bCol = 1.0F;
      this.gravity = 0.002F;
      this.xd = (double)((this.random.nextFloat() * 2.0F - 1.0F) * 0.005F);
      this.yd = (double)-0.025F;
      this.zd = (double)((this.random.nextFloat() * 2.0F - 1.0F) * 0.005F);
   }

   public void tick() {
      super.tick();
      if (!this.onGround) {
         this.yd -= (double)this.gravity;
      }

      if (this.random.nextFloat() < 0.1F) {
         this.xd += (double)((this.random.nextFloat() * 2.0F - 1.0F) * 0.002F);
         this.zd += (double)((this.random.nextFloat() * 2.0F - 1.0F) * 0.002F);
      }

      this.xd *= (double)this.friction;
      this.yd *= (double)this.friction;
      this.zd *= (double)this.friction;
      this.fadeOut();
   }

   private void fadeOut() {
      this.alpha = Math.max(0.0F, 1.0F - (float)this.age / (float)this.lifetime);
   }

   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
   }

   @OnlyIn(Dist.CLIENT)
   public static class Factory implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Factory(SpriteSet spriteSet) {
         this.sprites = spriteSet;
      }

      public Particle createParticle(SimpleParticleType particleType, ClientLevel level, double x, double y, double z, double dx, double dy, double dz) {
         SnowFlakeParticle particle = new SnowFlakeParticle(level, x, y, z, dx, dy, dz);
         particle.pickSprite(this.sprites);
         return particle;
      }
   }
}
