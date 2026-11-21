package com.groid.cinematics.added.mechmonstrosity.procedures;

import com.groid.cinematics.added.mechmonstrosity.entity.MBA14Entity;
import com.groid.cinematics.added.mechmonstrosity.init.MechmonstrosityModEntities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.LevelAccessor;

public class A14Procedure {
   public static void execute(LevelAccessor world, Entity entity) {
      if (entity != null) {
         double DX = 0.0;
         double DY = 0.0;
         double DZ = 0.0;
         double dis = 0.0;
         if (entity.getPersistentData().getDouble("MBA14TICK") > 0.0) {
            if (entity.isAlive()) {
               dis = 6.2;
               DX = entity.getX() + entity.getLookAngle().x * dis;
               DY = entity.getY() + entity.getLookAngle().y * dis;
               DZ = entity.getZ() + entity.getLookAngle().z * dis;

               for(int index0 = 0; index0 < Mth.nextInt(RandomSource.create(), 2, 8); ++index0) {
                  if (world instanceof ServerLevel) {
                     ServerLevel _level = (ServerLevel)world;
                     Entity entityToSpawn = new MBA14Entity((EntityType)MechmonstrosityModEntities.MBA_14.get(), _level);
                     entityToSpawn.moveTo(DX - 2.6 * Math.cos(Math.toRadians((double)entity.getYRot())), entity.getY() + (double)entity.getBbHeight() * Mth.nextDouble(RandomSource.create(), 0.45, 0.47), DZ - 2.6 * Math.sin(Math.toRadians((double)entity.getYRot())), entity.getYRot() + (float)Mth.nextInt(RandomSource.create(), -2, 2), entity.getXRot());
                     entityToSpawn.setYBodyRot(entity.getYRot() + (float)Mth.nextInt(RandomSource.create(), -2, 2));
                     entityToSpawn.setYHeadRot(entity.getYRot() + (float)Mth.nextInt(RandomSource.create(), -2, 2));
                     if (entityToSpawn instanceof Mob) {
                        Mob _mobToSpawn = (Mob)entityToSpawn;
                        _mobToSpawn.finalizeSpawn(_level, world.getCurrentDifficultyAt(entityToSpawn.blockPosition()), MobSpawnType.MOB_SUMMONED, (SpawnGroupData)null, (CompoundTag)null);
                     }

                     world.addFreshEntity(entityToSpawn);
                  }
               }
            }

            entity.getPersistentData().putDouble("MBA14TICK", entity.getPersistentData().getDouble("MBA14TICK") - 1.0);
         }

      }
   }
}
