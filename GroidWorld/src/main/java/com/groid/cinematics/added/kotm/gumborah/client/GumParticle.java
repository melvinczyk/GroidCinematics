package com.groid.cinematics.added.kotm.gumborah.client;

import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.core.particles.SimpleParticleType;

public class GumParticle extends TextureSheetParticle {
   static final ParticleRenderType GLOW = new ParticleRenderType() {
      public void begin(BufferBuilder var1, TextureManager var2) {
         RenderSystem.depthMask(false);
         RenderSystem.enableBlend();
         RenderSystem.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE);
         RenderSystem.setShader(GameRenderer::getParticleShader);
         RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_PARTICLES);
         var1.begin(Mode.QUADS, DefaultVertexFormat.PARTICLE);
      }

      public void end(Tesselator var1) {
         var1.end();
         RenderSystem.defaultBlendFunc();
         RenderSystem.depthMask(true);
      }

      public String toString() {
         return "KING_GUMBORAH_GLOW";
      }
   };
   private final SpriteSet sprites;
   private final boolean stun;
   private final int frames;
   private final float baseSize;
   private final double orbitX;
   private final double orbitZ;
   private float phase;

   protected GumParticle(ClientLevel var1, double var2, double var4, double var6, double var8, double var10, double var12, SpriteSet var14, boolean var15, int var16) {
      super(var1, var2, var4, var6);
      this.sprites = var14;
      this.stun = var15;
      this.frames = var16;
      this.xd = var8;
      this.yd = var10;
      this.zd = var12;
      this.hasPhysics = false;
      this.gravity = 0.0F;
      this.orbitX = var2;
      this.orbitZ = var6;
      this.phase = (float)(Math.random() * Math.PI * 2.0D);
      if (var15) {
         this.lifetime = 30 + (int)(Math.random() * 10.0D);
         this.baseSize = 0.22F;
         this.friction = 0.9F;
      } else {
         this.lifetime = 7 + (int)(Math.random() * 6.0D);
         this.baseSize = 0.45F + (float)Math.random() * 0.6F;
         this.friction = 0.85F;
         this.oRoll = this.roll = (float)(Math.random() * Math.PI * 2.0D);
      }

      this.quadSize = this.baseSize;
      this.frame();
   }

   private void frame() {
      int var1 = this.stun ? 0 : Math.min(this.frames - 1, (int)((float)this.age * (float)this.frames / (float)this.lifetime));
      this.setSprite(this.sprites.get(var1, this.frames - 1));
   }

   public void tick() {
      super.tick();
      if (this.stun) {
         this.phase += 0.35F;
         this.x = this.orbitX + Math.cos((double)this.phase) * 0.45D;
         this.z = this.orbitZ + Math.sin((double)this.phase) * 0.45D;
         this.yd = 0.0D;
         float var1 = 1.0F - (float)this.age / (float)this.lifetime;
         this.quadSize = this.baseSize * Math.min(1.0F, var1 * 3.0F);
      } else {
         float var2 = 1.0F - (float)this.age / (float)this.lifetime;
         this.quadSize = this.baseSize * (0.5F + 0.5F * var2);
         this.oRoll = this.roll;
         this.roll += 0.3F;
      }

      this.frame();
   }

   public int getLightColor(float var1) {
      return 15728880;
   }

   public ParticleRenderType getRenderType() {
      return GLOW;
   }

   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;
      private final int frames;
      private final boolean stun;

      public Provider(SpriteSet var1, int var2, boolean var3) {
         this.sprites = var1;
         this.frames = var2;
         this.stun = var3;
      }

      public Particle createParticle(SimpleParticleType var1, ClientLevel var2, double var3, double var5, double var7, double var9, double var11, double var13) {
         return new GumParticle(var2, var3, var5, var7, var9, var11, var13, this.sprites, this.stun, this.frames);
      }
   }
}
