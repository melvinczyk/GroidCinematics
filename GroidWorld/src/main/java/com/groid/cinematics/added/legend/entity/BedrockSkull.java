package com.groid.cinematics.added.legend.entity;

import com.groid.cinematics.added.legend.entity.fx.HerobrineFx;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public class BedrockSkull extends WitherSkull {
   private static final BlockParticleOption BEDROCK_CRUMBS = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BEDROCK.defaultBlockState());

   public BedrockSkull(EntityType<? extends BedrockSkull> type, Level level) {
      super(type, level);
   }

   protected ParticleOptions getTrailParticle() {
      return BEDROCK_CRUMBS;
   }

   public void tick() {
      Vec3 from = this.position();
      super.tick();
      Level var3 = this.level();
      if (var3 instanceof ServerLevel level) {
         if (this.isAlive()) {
            HerobrineFx.streak(level, from, this.position(), this.lightOf(), 0.16F, 7);
         }
      }

   }

   private int lightOf() {
      return this.isDangerous() ? 0 : 1;
   }

   protected void onHit(HitResult result) {
      Level var3 = this.level();
      if (var3 instanceof ServerLevel level) {
         if (result.getType() == Type.ENTITY) {
            this.onHitEntity((EntityHitResult)result);
         } else if (result.getType() == Type.BLOCK) {
            this.onHitBlock((BlockHitResult)result);
         }

         level.sendParticles(BEDROCK_CRUMBS, this.getX(), this.getY(), this.getZ(), 40, 0.3D, 0.3D, 0.3D, 0.25D);
         HerobrineFx.flare(level, this.position(), this.lightOf(), 1.6F, 8);
         HerobrineFx.sparks(level, this.position(), this.lightOf(), 14, 0.3F, 0.35F);
         HerobrineFx.dust(level, this.position(), 5, 0.5F, 0.55F);
         HerobrineFx.quietExplosion(level, this, this.position(), 1.0F, HerobrineFx.mobExplosionBlocks(level, this));
         this.discard();
      }
   }
}
