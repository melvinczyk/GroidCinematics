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
public class FallingFlameParticle extends TextureSheetParticle {
   protected FallingFlameParticle(ClientLevel world, double x, double y, double z, double xd, double yd, double zd) {
      super(world, x, y, z, xd, yd, zd);
      this.quadSize *= 0.3F + this.random.nextFloat() * 0.1F;
      this.lifetime = 16 + this.random.nextInt(10);
      this.friction = 0.94F;
      this.rCol = 1.0F;
      this.gCol = 1.0F;
      this.bCol = 1.0F;
      this.gravity = 0.03F;
      double spread = 0.015D;
      this.xd = (this.random.nextDouble() - 0.5D) * spread + xd * 0.25D;
      this.zd = (this.random.nextDouble() - 0.5D) * spread + zd * 0.25D;
      this.yd = -0.03D + this.random.nextDouble() * -0.01D;
      this.alpha = 0.9F;
   }

   public int getLightColor(float tickDelta) {
      return 180;
   }

   public void tick() {
      super.tick();
      if (this.random.nextFloat() < 0.15F) {
         this.xd += (double)((this.random.nextFloat() * 2.0F - 1.0F) * 0.0012F);
         this.zd += (double)((this.random.nextFloat() * 2.0F - 1.0F) * 0.0012F);
      }

      this.fadeOut();
   }

   private void fadeOut() {
      float life = (float)this.age / (float)this.lifetime;
      this.alpha = Math.max(0.0F, 1.0F - life * life);
   }

   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
   }

   @OnlyIn(Dist.CLIENT)
   public static class Factory implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Factory(SpriteSet sprites) {
         this.sprites = sprites;
      }

      public Particle createParticle(SimpleParticleType type, ClientLevel world, double x, double y, double z, double dx, double dy, double dz) {
         FallingFlameParticle p = new FallingFlameParticle(world, x, y, z, dx, dy, dz);
         p.pickSprite(this.sprites);
         return p;
      }
   }
}
