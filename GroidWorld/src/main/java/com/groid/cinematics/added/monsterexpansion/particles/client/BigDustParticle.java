package com.groid.cinematics.added.monsterexpansion.particles.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import com.groid.cinematics.added.monsterexpansion.particles.IForcedParticle;
import com.groid.cinematics.added.monsterexpansion.particles.options.BigDustParticleOptions;

public class BigDustParticle extends TextureSheetParticle implements IForcedParticle {
   private boolean forceRender = false;

   protected BigDustParticle(ClientLevel pLevel, double pX, double pY, double pZ, double pXSpeed, double pYSpeed, double pZSpeed, BigDustParticleOptions pOptions, SpriteSet pSpriteSet) {
      super(pLevel, pX, pY, pZ, pXSpeed, pYSpeed, pZSpeed);
      float baseGray = 0.75F;
      float tintStrength = 0.4F;
      int mapColorInt = pOptions.getBlockState().getMapColor(pLevel, BlockPos.containing(pX, pY, pZ)).col;
      float mapR = (float)(mapColorInt >> 16 & 255) / 255.0F;
      float mapG = (float)(mapColorInt >> 8 & 255) / 255.0F;
      float mapB = (float)(mapColorInt & 255) / 255.0F;
      float finalR = Mth.lerp(0.4F, 0.75F, mapR);
      float finalG = Mth.lerp(0.4F, 0.75F, mapG);
      float finalB = Mth.lerp(0.4F, 0.75F, mapB);
      this.setColor(finalR, finalG, finalB);
      this.setSpriteFromAge(pSpriteSet);
      this.gravity = -0.05F;
      this.friction = 0.98F;
      this.quadSize = 1.0F + this.random.nextFloat() * 0.8F;
      this.lifetime = 80 + this.random.nextInt(20);
      this.xd = pXSpeed;
      this.yd = pYSpeed;
      this.zd = pZSpeed;
   }

   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (this.age++ >= this.lifetime) {
         this.remove();
      } else {
         float startSize = 1.0F;
         float endSize = 8.0F;
         float progress = (float)this.age / (float)this.lifetime;
         float easedProgress = Mth.sqrt(progress);
         this.quadSize = Mth.lerp(easedProgress, 1.0F, 8.0F);
         this.alpha = (1.0F - easedProgress) * 0.5F;
         this.yd += 0.001D;
         this.move(this.xd, this.yd, this.zd);
         this.xd *= (double)this.friction;
         this.yd *= (double)this.friction;
         this.zd *= (double)this.friction;
         if (this.onGround) {
            this.xd *= 0.7D;
            this.zd *= 0.7D;
         }

      }
   }

   public void setForceRender(boolean force) {
      this.forceRender = force;
   }

   public boolean shouldCull() {
      return this.forceRender ? false : super.shouldCull();
   }

   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
   }

   public static class Provider implements ParticleProvider<BigDustParticleOptions> {
      private final SpriteSet sprite;

      public Provider(SpriteSet pSprites) {
         this.sprite = pSprites;
      }

      public Particle createParticle(BigDustParticleOptions pType, ClientLevel pLevel, double pX, double pY, double pZ, double pXSpeed, double pYSpeed, double pZSpeed) {
         return new BigDustParticle(pLevel, pX, pY, pZ, pXSpeed, pYSpeed, pZSpeed, pType, this.sprite);
      }
   }
}
