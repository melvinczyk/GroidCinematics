package com.groid.cinematics.added.mechmonstrosity.procedures;

import com.groid.cinematics.added.mechmonstrosity.entity.MBA05Entity;
import com.groid.cinematics.added.mechmonstrosity.init.MechmonstrosityModEntities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.LevelAccessor;

public class MBA051Procedure {
   public static void execute(LevelAccessor world, Entity entity) {
      if (entity != null) {
         double DX = 0.0;
         double DY = 0.0;
         double DZ = 0.0;
         double dis = 0.0;
         double rh = 0.0;
         if (entity.isAlive()) {
            dis = 3.1;
            DX = entity.getX() + entity.getLookAngle().x * dis;
            DY = entity.getY() + entity.getLookAngle().y * dis;
            DZ = entity.getZ() + entity.getLookAngle().z * dis;
            ServerLevel _level;
            MBA05Entity entityToSpawn;
            Mob _mobToSpawn;
            if (world instanceof ServerLevel) {
               _level = (ServerLevel)world;
               entityToSpawn = new MBA05Entity((EntityType)MechmonstrosityModEntities.MBA_05.get(), _level);
               entityToSpawn.moveTo(DX + 3.6 * Math.cos(Math.toRadians((double)entity.getYRot())), entity.getY() + (double)entity.getBbHeight() * 0.57, DZ + 3.6 * Math.sin(Math.toRadians((double)entity.getYRot())), entity.getYRot(), entity.getXRot());
               entityToSpawn.setYBodyRot(entity.getYRot());
               entityToSpawn.setYHeadRot(entity.getYRot());
               if (entityToSpawn instanceof Mob) {
                  _mobToSpawn = (Mob)entityToSpawn;
                  _mobToSpawn.finalizeSpawn(_level, world.getCurrentDifficultyAt(entityToSpawn.blockPosition()), MobSpawnType.MOB_SUMMONED, (SpawnGroupData)null, (CompoundTag)null);
               }

               world.addFreshEntity(entityToSpawn);
            }

            if (world instanceof ServerLevel) {
               _level = (ServerLevel)world;
               entityToSpawn = new MBA05Entity((EntityType)MechmonstrosityModEntities.MBA_05.get(), _level);
               entityToSpawn.moveTo(DX - 3.6 * Math.cos(Math.toRadians((double)entity.getYRot())), entity.getY() + (double)entity.getBbHeight() * 0.57, DZ - 3.6 * Math.sin(Math.toRadians((double)entity.getYRot())), entity.getYRot(), entity.getXRot());
               entityToSpawn.setYBodyRot(entity.getYRot());
               entityToSpawn.setYHeadRot(entity.getYRot());
               if (entityToSpawn instanceof Mob) {
                  _mobToSpawn = (Mob)entityToSpawn;
                  _mobToSpawn.finalizeSpawn(_level, world.getCurrentDifficultyAt(entityToSpawn.blockPosition()), MobSpawnType.MOB_SUMMONED, (SpawnGroupData)null, (CompoundTag)null);
               }

               world.addFreshEntity(entityToSpawn);
            }
         }

      }
   }
}
