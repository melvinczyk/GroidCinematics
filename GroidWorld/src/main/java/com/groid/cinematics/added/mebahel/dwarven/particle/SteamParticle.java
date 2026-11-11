package com.groid.cinematics.added.mebahel.dwarven.particle;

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
public class SteamParticle extends TextureSheetParticle {
   protected SteamParticle(ClientLevel world, double x, double y, double z, double xd, double yd, double zd) {
      super(world, x, y, z, xd, yd, zd);
      this.quadSize = 0.15F + this.random.nextFloat() * 0.13F;
      this.lifetime = 10 + this.random.nextInt(8);
      this.friction = 0.8F;
      float base = 0.85F + this.random.nextFloat() * 0.15F;
      this.rCol = base;
      this.gCol = base;
      this.bCol = base;
   }

   public void tick() {
      super.tick();
      this.quadSize *= 0.96F;
      this.alpha = 1.0F - (float)this.age / (float)this.lifetime;
      if (this.random.nextFloat() < 0.05F) {
         this.xd += (double)(this.random.nextFloat() - 0.5F) * 0.01D;
         this.zd += (double)(this.random.nextFloat() - 0.5F) * 0.01D;
      }

   }

   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
   }

   @OnlyIn(Dist.CLIENT)
   public static class Factory implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet spriteSet;

      public Factory(SpriteSet spriteSet) {
         this.spriteSet = spriteSet;
      }

      public Particle createParticle(SimpleParticleType type, ClientLevel world, double x, double y, double z, double dx, double dy, double dz) {
         SteamParticle particle = new SteamParticle(world, x, y, z, dx, dy, dz);
         particle.pickSprite(this.spriteSet);
         return particle;
      }
   }
}
