package com.groid.cinematics.added.mechmonstrosity.procedures;

import com.groid.cinematics.added.mechmonstrosity.entity.RocketEntity;
import com.groid.cinematics.added.mechmonstrosity.init.MechmonstrosityModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.registries.ForgeRegistries;

public class A11Procedure {
   public static void execute(LevelAccessor world, Entity entity) {
      if (entity != null) {
         if (entity.getPersistentData().getDouble("MBA11SUM") >= (double)Mth.nextInt(RandomSource.create(), 400, 450)) {
            entity.getPersistentData().putDouble("MBA11SUM", 0.0);
            if (world instanceof Level) {
               Level _level = (Level)world;
               if (!_level.isClientSide()) {
                  _level.playSound((Player)null, BlockPos.containing(entity.getX(), entity.getY(), entity.getZ()), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:mech_a11fire")), SoundSource.NEUTRAL, 2.0F, 1.0F);
               } else {
                  _level.playLocalSound(entity.getX(), entity.getY(), entity.getZ(), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:mech_a11fire")), SoundSource.NEUTRAL, 2.0F, 1.0F, false);
               }
            }

            for(int index0 = 0; index0 < Mth.nextInt(RandomSource.create(), 30, 40); ++index0) {
               if (world instanceof ServerLevel) {
                  ServerLevel _level = (ServerLevel)world;
                  Entity entityToSpawn = new RocketEntity((EntityType)MechmonstrosityModEntities.ROCKET.get(), _level);
                  entityToSpawn.moveTo(entity.getX() + (double)Mth.nextInt(RandomSource.create(), -25, 25), entity.getY() + (double)Mth.nextInt(RandomSource.create(), 25, 40), entity.getZ() + (double)Mth.nextInt(RandomSource.create(), -25, 25), 0.0F, 0.0F);
                  entityToSpawn.setYBodyRot(0.0F);
                  entityToSpawn.setYHeadRot(0.0F);
                  if (entityToSpawn instanceof Mob) {
                     Mob _mobToSpawn = (Mob)entityToSpawn;
                     _mobToSpawn.finalizeSpawn(_level, world.getCurrentDifficultyAt(entityToSpawn.blockPosition()), MobSpawnType.MOB_SUMMONED, (SpawnGroupData)null, (CompoundTag)null);
                  }

                  world.addFreshEntity(entityToSpawn);
               }
            }
         }

         entity.getPersistentData().putDouble("MBA11SUM", entity.getPersistentData().getDouble("MBA11SUM") + 1.0);
      }
   }
}
