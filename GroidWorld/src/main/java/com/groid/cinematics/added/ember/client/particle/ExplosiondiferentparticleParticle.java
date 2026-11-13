package com.groid.cinematics.added.ember.client.particle;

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
public class ExplosiondiferentparticleParticle extends TextureSheetParticle {
   private final SpriteSet spriteSet;

   public static ExplosiondiferentparticleParticle.ExplosiondiferentparticleParticleProvider provider(SpriteSet spriteSet) {
      return new ExplosiondiferentparticleParticle.ExplosiondiferentparticleParticleProvider(spriteSet);
   }

   protected ExplosiondiferentparticleParticle(ClientLevel world, double x, double y, double z, double vx, double vy, double vz, SpriteSet spriteSet) {
      super(world, x, y, z);
      this.spriteSet = spriteSet;
      this.setSize(3.0F, 3.0F);
      this.quadSize *= 30.0F;
      this.lifetime = 16;
      this.gravity = 0.0F;
      this.hasPhysics = true;
      this.xd = vx * 0.0D;
      this.yd = vy * 0.0D;
      this.zd = vz * 0.0D;
      this.setSpriteFromAge(spriteSet);
   }

   public int getLightColor(float partialTick) {
      return 15728880;
   }

   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_LIT;
   }

   public void tick() {
      super.tick();
      if (!this.removed) {
         this.setSpriteFromAge(this.spriteSet);
      }

   }

   public static class ExplosiondiferentparticleParticleProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet spriteSet;

      public ExplosiondiferentparticleParticleProvider(SpriteSet spriteSet) {
         this.spriteSet = spriteSet;
      }

      public Particle createParticle(SimpleParticleType typeIn, ClientLevel worldIn, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
         return new ExplosiondiferentparticleParticle(worldIn, x, y, z, xSpeed, ySpeed, zSpeed, this.spriteSet);
      }
   }
}
