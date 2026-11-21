package com.groid.cinematics.added.warden.entity;

import com.groid.cinematics.added.warden.registry.WREntities;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

public class SculkMound extends FxEntity {
   public SculkMound(EntityType<? extends SculkMound> type, Level level) {
      super(type, level, "churn");
      this.setLifetime(140);
   }

   public SculkMound(Level level, Vec3 pos) {
      this((EntityType)WREntities.SCULK_MOUND.get(), level);
      this.setPos(pos.x, pos.y, pos.z);
      this.setScale(1.4F, 1.0F);
   }

   protected void serverTick() {
      if (this.age % 2 == 0) {
         Level var2 = this.level();
         if (var2 instanceof ServerLevel) {
            ServerLevel server = (ServerLevel)var2;
            server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SCULK.defaultBlockState()), this.getX(), this.getY() + 0.3D, this.getZ(), 4, 0.6D, 0.1D, 0.6D, 0.2D);
         }
      }

   }
}
