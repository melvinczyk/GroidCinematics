package com.groid.cinematics.added.cftd.client.particle;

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
public class SoulFlameLowParticle extends TextureSheetParticle {
   private final SpriteSet spriteSet;

   public static SoulFlameLowParticle.SoulFlameLowParticleProvider provider(SpriteSet spriteSet) {
      return new SoulFlameLowParticle.SoulFlameLowParticleProvider(spriteSet);
   }

   protected SoulFlameLowParticle(ClientLevel world, double x, double y, double z, double vx, double vy, double vz, SpriteSet spriteSet) {
      super(world, x, y, z);
      this.spriteSet = spriteSet;
      this.setSize(0.3F, 0.3F);
      this.quadSize *= 0.8F;
      this.lifetime = Math.max(1, 60 + (this.random.nextInt(2) - 1));
      this.gravity = 0.0F;
      this.hasPhysics = true;
      this.xd = vx * 1.2D;
      this.yd = vy * 1.2D;
      this.zd = vz * 1.2D;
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
         this.setSprite(this.spriteSet.get(this.age / 1 % 1 + 1, 1));
      }

   }

   public static class SoulFlameLowParticleProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet spriteSet;

      public SoulFlameLowParticleProvider(SpriteSet spriteSet) {
         this.spriteSet = spriteSet;
      }

      public Particle createParticle(SimpleParticleType typeIn, ClientLevel worldIn, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
         return new SoulFlameLowParticle(worldIn, x, y, z, xSpeed, ySpeed, zSpeed, this.spriteSet);
      }
   }
}
