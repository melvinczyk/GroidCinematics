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
public class GroundFlameBurstParticle extends TextureSheetParticle {
   protected GroundFlameBurstParticle(ClientLevel world, double x, double y, double z, double xd, double yd, double zd) {
      super(world, x, y, z);
      this.quadSize *= 0.28F + this.random.nextFloat() * 0.12F;
      int base = 12 + this.random.nextInt(10);
      this.lifetime = Math.max(1, (int)((float)base * 0.75F));
      this.friction = 0.7F;
      this.rCol = 1.0F;
      this.gCol = 1.0F;
      this.bCol = 1.0F;
      this.alpha = 0.95F;
      this.gravity = 0.055F;
      double spread = 0.06D;
      this.xd = (this.random.nextDouble() - 0.5D) * spread + xd * 0.15D;
      this.zd = (this.random.nextDouble() - 0.5D) * spread + zd * 0.15D;
      this.yd = 0.12D + this.random.nextDouble() * 0.08D + yd * 0.15D;
      this.hasPhysics = true;
   }

   public int getLightColor(float tickDelta) {
      return 240;
   }

   public void tick() {
      super.tick();
      if (this.random.nextFloat() < 0.2F) {
         this.xd += (double)((this.random.nextFloat() * 2.0F - 1.0F) * 0.002F);
         this.zd += (double)((this.random.nextFloat() * 2.0F - 1.0F) * 0.002F);
      }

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
         GroundFlameBurstParticle p = new GroundFlameBurstParticle(world, x, y, z, dx, dy, dz);
         p.pickSprite(this.sprites);
         return p;
      }
   }
}
