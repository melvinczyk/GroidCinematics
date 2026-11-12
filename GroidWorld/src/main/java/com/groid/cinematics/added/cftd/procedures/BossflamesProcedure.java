package com.groid.cinematics.added.cftd.procedures;

import com.groid.cinematics.added.cftd.CfBoot;
import com.groid.cinematics.added.cftd.entity.AgonysoulEntity;
import com.groid.cinematics.added.cftd.CfBlocks;
import com.groid.cinematics.added.cftd.CfParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.ForgeRegistries;

public class BossflamesProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         if (entity.getPersistentData().getDouble("IA") == 30.0D) {
            if (entity instanceof AgonysoulEntity) {
               ((AgonysoulEntity)entity).setAnimation("agony_flames");
            }

            if (world instanceof Level) {
               Level _level = (Level)world;
               if (!_level.isClientSide()) {
                  _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:cf_agony_flames")), SoundSource.MASTER, 1.0F, 1.0F);
               } else {
                  _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:cf_agony_flames")), SoundSource.MASTER, 1.0F, 1.0F, false);
               }
            }

            CfBoot.queueServerWork(20, () -> {
               if (world instanceof ServerLevel _level) {
                  ((net.minecraft.server.level.ServerLevel)_level).sendParticles((SimpleParticleType)CfParticles.SOUL_FLAME_LOW.get(), x, y, z, 70, 5.0D, 1.0D, 5.0D, 0.05D);
               }

               int horizontalRadiusHemiTop = 2;
               int verticalRadiusHemiTop = 1;
               int yIterationsHemiTop = verticalRadiusHemiTop;

               for(int i = 0; i < yIterationsHemiTop; ++i) {
                  if (i != verticalRadiusHemiTop) {
                     for(int xi = -horizontalRadiusHemiTop; xi <= horizontalRadiusHemiTop; ++xi) {
                        for(int zi = -horizontalRadiusHemiTop; zi <= horizontalRadiusHemiTop; ++zi) {
                           double distanceSq = (double)(xi * xi) / (double)(horizontalRadiusHemiTop * horizontalRadiusHemiTop) + (double)(i * i) / (double)(verticalRadiusHemiTop * verticalRadiusHemiTop) + (double)(zi * zi) / (double)(horizontalRadiusHemiTop * horizontalRadiusHemiTop);
                           if (distanceSq <= 1.0D) {
                              world.setBlock(BlockPos.containing(x + (double)xi, y, z + (double)zi), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
                              if (world instanceof ServerLevel) {
                                 ServerLevel _level = (ServerLevel)world;
                                 ((net.minecraft.server.level.ServerLevel)_level).sendParticles((SimpleParticleType)CfParticles.SOUL_FLAME_LOW.get(), x, y, z, 30, 1.0D, 0.0D, 1.0D, 0.1D);
                              }
                           }
                        }
                     }
                  }
               }

            });
            CfBoot.queueServerWork(30, () -> Flames1Procedure.execute(world, x, y, z));
            CfBoot.queueServerWork(40, () -> Flames2Procedure.execute(world, x, y, z));
            CfBoot.queueServerWork(50, () -> Flames4Procedure.execute(world, x, y, z));
            CfBoot.queueServerWork(60, () -> Flames5Procedure.execute(world, x, y, z));
         }

         if (entity.getPersistentData().getDouble("IA") == 100.0D) {
            StateProcedure.execute(world, x, y, z, entity);
         }

      }
   }
}
