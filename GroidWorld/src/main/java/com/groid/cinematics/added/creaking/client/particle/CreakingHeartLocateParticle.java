package com.groid.cinematics.added.creaking.client.particle;

import com.groid.cinematics.added.creaking.procedures.CreakingLocateHeartConditionsProcedure;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CreakingHeartLocateParticle extends TextureSheetParticle {
   private final SpriteSet spriteSet;

   public static CreakingHeartLocateParticle.CreakingHeartLocateParticleProvider provider(SpriteSet spriteSet) {
      return new CreakingHeartLocateParticle.CreakingHeartLocateParticleProvider(spriteSet);
   }

   protected CreakingHeartLocateParticle(ClientLevel world, double x, double y, double z, double vx, double vy, double vz, SpriteSet spriteSet) {
      super(world, x, y, z);
      this.spriteSet = spriteSet;
      this.setSize(0.2F, 0.2F);
      this.quadSize *= 4.5F;
      this.lifetime = Math.max(1, 60 + (this.random.nextInt(16) - 8));
      this.gravity = 0.0F;
      this.hasPhysics = false;
      this.xd = vx * 0.02D;
      this.yd = vy * 0.02D;
      this.zd = vz * 0.02D;
      this.pickSprite(spriteSet);
   }

   public int getLightColor(float partialTick) {
      return 15728880;
   }

   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_LIT;
   }

   public void tick() {
      super.tick();
      Level world = this.level;
      if (CreakingLocateHeartConditionsProcedure.execute(world, this.x, this.y, this.z)) {
         this.remove();
      }

   }

   public static class CreakingHeartLocateParticleProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet spriteSet;

      public CreakingHeartLocateParticleProvider(SpriteSet spriteSet) {
         this.spriteSet = spriteSet;
      }

      public Particle createParticle(SimpleParticleType typeIn, ClientLevel worldIn, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
         return new CreakingHeartLocateParticle(worldIn, x, y, z, xSpeed, ySpeed, zSpeed, this.spriteSet);
      }
   }
}
