package com.groid.cinematics.added.unnamed.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ParalysisHitParticle extends TextureSheetParticle {
   private final SpriteSet spriteSet;

   public static ParalysisHitParticle.ParalysisHitParticleProvider provider(SpriteSet spriteSet) {
      return new ParalysisHitParticle.ParalysisHitParticleProvider(spriteSet);
   }

   protected ParalysisHitParticle(ClientLevel world, double x, double y, double z, double vx, double vy, double vz, SpriteSet spriteSet) {
      super(world, x, y, z);
      this.spriteSet = spriteSet;
      this.setSize(0.7F, 0.7F);
      this.quadSize *= 4.5F;
      this.lifetime = Math.max(1, 8 + (this.random.nextInt(16) - 8));
      this.gravity = 0.0F;
      this.hasPhysics = false;
      this.xd = vx * 0.0D;
      this.yd = vy * 0.0D;
      this.zd = vz * 0.0D;
      this.setSpriteFromAge(spriteSet);
   }

   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
   }

   public void tick() {
      super.tick();
      if (!this.removed) {
         this.setSprite(this.spriteSet.get(this.age / 1 % 8 + 1, 8));
      }

   }

   public static class ParalysisHitParticleProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet spriteSet;

      public ParalysisHitParticleProvider(SpriteSet spriteSet) {
         this.spriteSet = spriteSet;
      }

      public Particle createParticle(SimpleParticleType typeIn, ClientLevel worldIn, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
         return new ParalysisHitParticle(worldIn, x, y, z, xSpeed, ySpeed, zSpeed, this.spriteSet);
      }
   }
}
