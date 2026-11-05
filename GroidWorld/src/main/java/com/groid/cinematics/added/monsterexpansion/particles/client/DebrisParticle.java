package com.groid.cinematics.added.monsterexpansion.particles.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.BlockPos;
import com.groid.cinematics.added.monsterexpansion.particles.IForcedParticle;
import com.groid.cinematics.added.monsterexpansion.particles.options.DebrisParticleOptions;

public class DebrisParticle extends TextureSheetParticle implements IForcedParticle {
   private boolean forceRender = false;

   protected DebrisParticle(ClientLevel pLevel, double pX, double pY, double pZ, double pXSpeed, double pYSpeed, double pZSpeed, DebrisParticleOptions pOptions, SpriteSet pSpriteSet) {
      super(pLevel, pX, pY, pZ, pXSpeed, pYSpeed, pZSpeed);
      int mapColorInt = pOptions.getBlockState().getMapColor(pLevel, BlockPos.containing(pX, pY, pZ)).col;
      float r = (float)(mapColorInt >> 16 & 255) / 255.0F;
      float g = (float)(mapColorInt >> 8 & 255) / 255.0F;
      float b = (float)(mapColorInt & 255) / 255.0F;
      this.setColor(r, g, b);
      this.xd = pXSpeed;
      this.yd = pYSpeed;
      this.zd = pZSpeed;
      this.pickSprite(pSpriteSet);
      this.gravity = 1.0F;
      this.quadSize *= 0.8F + this.random.nextFloat() * 0.4F;
      this.lifetime = (int)(8.0D / ((double)this.random.nextFloat() * 0.8D + 0.2D)) + 20;
   }

   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (this.age++ >= this.lifetime) {
         this.remove();
      } else {
         this.yd -= 0.04D * (double)this.gravity;
         this.move(this.xd, this.yd, this.zd);
         this.xd *= 0.98D;
         this.yd *= 0.98D;
         this.zd *= 0.98D;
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
      return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
   }

   public static class Provider implements ParticleProvider<DebrisParticleOptions> {
      private final SpriteSet sprite;

      public Provider(SpriteSet pSprites) {
         this.sprite = pSprites;
      }

      public Particle createParticle(DebrisParticleOptions pType, ClientLevel pLevel, double pX, double pY, double pZ, double pXSpeed, double pYSpeed, double pZSpeed) {
         return new DebrisParticle(pLevel, pX, pY, pZ, pXSpeed, pYSpeed, pZSpeed, pType, this.sprite);
      }
   }
}
