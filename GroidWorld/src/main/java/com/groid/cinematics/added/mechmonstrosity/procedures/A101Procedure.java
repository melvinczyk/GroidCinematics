package com.groid.cinematics.added.mechmonstrosity.procedures;

import com.groid.cinematics.added.mechmonstrosity.init.MechmonstrosityModParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;

public class A101Procedure {
   public static void execute(LevelAccessor world, Entity entity) {
      if (entity != null) {
         double DX = 0.0;
         double DY = 0.0;
         double DZ = 0.0;
         double rh = 0.0;
         double dis = 0.0;
         if (entity.isAlive() && entity.onGround()) {
            dis = 1.5;
            DX = entity.getX() + entity.getLookAngle().x * dis;
            DY = entity.getY() + entity.getLookAngle().y * dis;
            DZ = entity.getZ() + entity.getLookAngle().z * dis;
            rh = (double)(entity.getYRot() - 90.0F);

            for(int index0 = 0; index0 < 36; ++index0) {
               if (world instanceof ServerLevel) {
                  ServerLevel _level = (ServerLevel)world;
                  _level.sendParticles((SimpleParticleType)MechmonstrosityModParticleTypes.A_03FIRE.get(), DX - 6.0 * Math.sin(Math.toRadians(rh)), entity.getY() + 0.3, DZ + 6.0 * Math.cos(Math.toRadians(rh)), 4, -0.2 * Math.sin(Math.toRadians(rh)), 0.0, 0.2 * Math.cos(Math.toRadians(rh)), 0.02);
               }

               rh += 10.0;
            }
         }

      }
   }
}
