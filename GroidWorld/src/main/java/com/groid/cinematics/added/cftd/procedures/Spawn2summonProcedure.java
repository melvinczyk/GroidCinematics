package com.groid.cinematics.added.cftd.procedures;

import java.util.ArrayList;
import com.groid.cinematics.added.cftd.CfBoot;
import com.groid.cinematics.added.cftd.entity.DeepdarkestspwansecondphaseEntity;
import com.groid.cinematics.added.cftd.CfEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.registries.ForgeRegistries;

public class Spawn2summonProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         if (entity.getPersistentData().getDouble("IA") == 20.0D) {
            if (entity instanceof DeepdarkestspwansecondphaseEntity) {
               ((DeepdarkestspwansecondphaseEntity)entity).setAnimation("spawn2_summon");
            }

            if (world instanceof Level) {
               Level _level = (Level)world;
               if (!_level.isClientSide()) {
                  _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:cf_spawnfx_click")), SoundSource.MASTER, 1.0F, 1.0F);
               } else {
                  _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:cf_spawnfx_click")), SoundSource.MASTER, 1.0F, 1.0F, false);
               }
            }

            CfBoot.queueServerWork(27, () -> {
               if (world instanceof Level _level) {
                  if (!_level.isClientSide()) {
                     _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:cf_spawnfx_summon")), SoundSource.MASTER, 1.0F, 1.0F);
                  } else {
                     _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:cf_spawnfx_summon")), SoundSource.MASTER, 1.0F, 1.0F, false);
                  }
               }

            });

            for(Entity entityiterator : new ArrayList<Entity>(world.players())) {
               CfBoot.queueServerWork(50, () -> {
                  if (world instanceof ServerLevel _level) {
                     Entity entityToSpawn = ((EntityType)CfEntities.JAWS.get()).spawn(_level, BlockPos.containing(entity.getX() + 6.0D, entity.getY(), entity.getZ() + 6.0D), MobSpawnType.MOB_SUMMONED);
                     if (entityToSpawn != null) {
                        entityToSpawn.setYRot(world.getRandom().nextFloat() * 360.0F);
                     }
                  }

                  if (world instanceof ServerLevel _level) {
                     Entity entityToSpawn = ((EntityType)CfEntities.JAWS.get()).spawn(_level, BlockPos.containing(entity.getX() - 6.0D, entity.getY(), entity.getZ() - 6.0D), MobSpawnType.MOB_SUMMONED);
                     if (entityToSpawn != null) {
                        entityToSpawn.setYRot(world.getRandom().nextFloat() * 360.0F);
                     }
                  }

                  if (world instanceof ServerLevel _level) {
                     Entity entityToSpawn = ((EntityType)CfEntities.JAWS.get()).spawn(_level, BlockPos.containing(entity.getX() + 6.0D, entity.getY(), entity.getZ() - 6.0D), MobSpawnType.MOB_SUMMONED);
                     if (entityToSpawn != null) {
                        entityToSpawn.setYRot(world.getRandom().nextFloat() * 360.0F);
                     }
                  }

                  if (world instanceof ServerLevel _level) {
                     Entity entityToSpawn = ((EntityType)CfEntities.JAWS.get()).spawn(_level, BlockPos.containing(entity.getX() - 6.0D, entity.getY(), entity.getZ() + 6.0D), MobSpawnType.MOB_SUMMONED);
                     if (entityToSpawn != null) {
                        entityToSpawn.setYRot(world.getRandom().nextFloat() * 360.0F);
                     }
                  }

                  if (world instanceof ServerLevel _level) {
                     Entity entityToSpawn = ((EntityType)CfEntities.JAWS.get()).spawn(_level, BlockPos.containing(entity.getX() + entity.getLookAngle().x * 6.0D, entity.getY(), z), MobSpawnType.MOB_SUMMONED);
                     if (entityToSpawn != null) {
                        entityToSpawn.setYRot(world.getRandom().nextFloat() * 360.0F);
                     }
                  }

                  if (world instanceof ServerLevel _level) {
                     Entity entityToSpawn = ((EntityType)CfEntities.JAWS.get()).spawn(_level, BlockPos.containing(entity.getX() + 8.0D, entity.getY(), entity.getZ() + 8.0D), MobSpawnType.MOB_SUMMONED);
                     if (entityToSpawn != null) {
                        entityToSpawn.setYRot(world.getRandom().nextFloat() * 360.0F);
                     }
                  }

                  if (world instanceof ServerLevel _level) {
                     Entity entityToSpawn = ((EntityType)CfEntities.JAWS.get()).spawn(_level, BlockPos.containing(entity.getX() - 8.0D, entity.getY(), entity.getZ() - 8.0D), MobSpawnType.MOB_SUMMONED);
                     if (entityToSpawn != null) {
                        entityToSpawn.setYRot(world.getRandom().nextFloat() * 360.0F);
                     }
                  }

                  if (world instanceof ServerLevel _level) {
                     Entity entityToSpawn = ((EntityType)CfEntities.JAWS.get()).spawn(_level, BlockPos.containing(entity.getX() + 8.0D, entity.getY(), entity.getZ() - 8.0D), MobSpawnType.MOB_SUMMONED);
                     if (entityToSpawn != null) {
                        entityToSpawn.setYRot(world.getRandom().nextFloat() * 360.0F);
                     }
                  }

                  if (world instanceof ServerLevel _level) {
                     Entity entityToSpawn = ((EntityType)CfEntities.JAWS.get()).spawn(_level, BlockPos.containing(entity.getX() - 8.0D, entity.getY(), entity.getZ() + 8.0D), MobSpawnType.MOB_SUMMONED);
                     if (entityToSpawn != null) {
                        entityToSpawn.setYRot(world.getRandom().nextFloat() * 360.0F);
                     }
                  }

               });
            }
         }

         if (entity.getPersistentData().getDouble("IA") == 120.0D) {
            Spawn2StateProcedure.execute(entity);
         }

      }
   }
}
