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

public class BossStrikeProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         double Chain = 0.0D;
         double ChainWait = 0.0D;
         if (entity.getPersistentData().getDouble("IA") == 30.0D) {
            if (entity instanceof AgonysoulEntity) {
               ((AgonysoulEntity)entity).setAnimation("agony_strike_2");
            }

            CfBoot.queueServerWork(20, () -> {
               if (world instanceof Level _level) {
                  if (!_level.isClientSide()) {
                     _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:cf_agony_flames")), SoundSource.NEUTRAL, 1.0F, 1.0F);
                  } else {
                     _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:cf_agony_flames")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
                  }
               }

               int horizontalRadiusHemiTop = 4;
               int verticalRadiusHemiTop = 1;
               int yIterationsHemiTop = verticalRadiusHemiTop;

               for(int i = 0; i < yIterationsHemiTop; ++i) {
                  if (i != verticalRadiusHemiTop) {
                     for(int xi = -horizontalRadiusHemiTop; xi <= horizontalRadiusHemiTop; ++xi) {
                        for(int zi = -horizontalRadiusHemiTop; zi <= horizontalRadiusHemiTop; ++zi) {
                           double distanceSq = (double)(xi * xi) / (double)(horizontalRadiusHemiTop * horizontalRadiusHemiTop) + (double)(i * i) / (double)(verticalRadiusHemiTop * verticalRadiusHemiTop) + (double)(zi * zi) / (double)(horizontalRadiusHemiTop * horizontalRadiusHemiTop);
                           if (distanceSq <= 1.0D && world instanceof ServerLevel) {
                              ServerLevel _level = (ServerLevel)world;
                              ((net.minecraft.server.level.ServerLevel)_level).sendParticles((SimpleParticleType)CfParticles.SOUL_FLAME_LOW.get(), x, y, z, 20, 1.0D, 0.0D, 1.0D, 0.1D);
                           }
                        }
                     }
                  }
               }

               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 2.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 2.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 2.0D + 1.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 2.0D + 1.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 2.0D - 1.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 2.0D - 1.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 2.0D - 1.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 2.0D - 1.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 2.0D + 1.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 2.0D + 1.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
            });
            CfBoot.queueServerWork(30, () -> {
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 3.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 3.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 3.0D + 1.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 3.0D - 1.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 3.0D - 1.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 3.0D + 1.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 3.0D + 2.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 3.0D - 2.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 3.0D - 2.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 3.0D + 2.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 3.0D - 1.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 3.0D - 1.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 3.0D + 1.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 3.0D + 1.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
            });
            CfBoot.queueServerWork(40, () -> {
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 4.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 4.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 4.0D + 1.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 4.0D - 1.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 4.0D - 1.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 4.0D + 1.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 4.0D + 2.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 4.0D - 2.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 4.0D - 2.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 4.0D + 2.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 4.0D - 1.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 4.0D - 1.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 4.0D + 1.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 4.0D + 1.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 4.0D + 2.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 4.0D + 2.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 4.0D - 2.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 4.0D - 2.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
            });
            CfBoot.queueServerWork(50, () -> {
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 5.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 5.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 5.0D + 1.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 5.0D - 1.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 5.0D - 1.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 5.0D + 1.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 5.0D + 2.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 5.0D - 2.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 5.0D - 2.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 5.0D + 2.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 5.0D + 3.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 5.0D - 3.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 5.0D - 3.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 5.0D + 3.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 5.0D - 1.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 5.0D - 1.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 5.0D + 1.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 5.0D + 1.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 5.0D - 2.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 5.0D - 2.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 5.0D + 2.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 5.0D + 2.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 5.0D - 3.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 5.0D - 3.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 5.0D + 3.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 5.0D + 3.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
            });
            CfBoot.queueServerWork(60, () -> {
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 6.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 6.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 6.0D + 1.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 6.0D - 1.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 6.0D - 1.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 6.0D + 1.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 6.0D + 2.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 6.0D - 2.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 6.0D - 2.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 6.0D + 2.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 6.0D + 3.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 6.0D - 3.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 6.0D - 3.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 6.0D + 3.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 6.0D - 1.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 6.0D - 1.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 6.0D + 1.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 6.0D + 1.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 6.0D - 2.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 6.0D - 2.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 6.0D + 2.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 6.0D + 2.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 6.0D - 3.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 6.0D - 3.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 6.0D + 3.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 6.0D + 3.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
            });
            CfBoot.queueServerWork(70, () -> {
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 7.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 7.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 7.0D + 1.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 7.0D - 1.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 7.0D - 1.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 7.0D + 1.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 7.0D + 2.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 7.0D - 2.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 7.0D - 2.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 7.0D + 2.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 7.0D + 3.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 7.0D - 3.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 7.0D - 3.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 7.0D + 3.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 7.0D + 4.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 7.0D - 4.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 7.0D - 4.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 7.0D + 4.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 7.0D - 1.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 7.0D - 1.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 7.0D + 1.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 7.0D + 1.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 7.0D - 2.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 7.0D - 2.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 7.0D + 2.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 7.0D + 2.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 7.0D - 3.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 7.0D - 3.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 7.0D + 3.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 7.0D + 3.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 7.0D - 4.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 7.0D - 4.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 7.0D + 4.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 7.0D + 4.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
            });
            CfBoot.queueServerWork(80, () -> {
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 8.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 8.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 8.0D + 1.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 8.0D - 1.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 8.0D - 1.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 8.0D + 1.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 8.0D + 2.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 8.0D - 2.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 8.0D - 2.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 8.0D + 2.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 8.0D + 3.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 8.0D - 3.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 8.0D - 3.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 8.0D + 3.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 8.0D + 4.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 8.0D - 4.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 8.0D - 4.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 8.0D + 4.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 8.0D - 1.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 8.0D - 1.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 8.0D + 1.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 8.0D + 1.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 8.0D - 2.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 8.0D - 2.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 8.0D + 2.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 8.0D + 2.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 8.0D - 3.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 8.0D - 3.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 8.0D + 3.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 8.0D + 3.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 8.0D - 4.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 8.0D - 4.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 8.0D + 4.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 8.0D + 4.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
            });
            CfBoot.queueServerWork(90, () -> {
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 9.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 9.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 9.0D + 1.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 9.0D - 1.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 9.0D - 1.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 9.0D + 1.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 9.0D + 2.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 9.0D - 2.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 9.0D - 2.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 9.0D + 2.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 9.0D + 3.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 9.0D - 3.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 9.0D - 3.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 9.0D + 3.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 9.0D + 4.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 9.0D - 4.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 9.0D - 4.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 9.0D + 4.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 9.0D - 1.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 9.0D - 1.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 9.0D + 1.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 9.0D + 1.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 9.0D - 2.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 9.0D - 2.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 9.0D + 2.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 9.0D + 2.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 9.0D - 3.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 9.0D - 3.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 9.0D + 3.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 9.0D + 3.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 9.0D - 4.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 9.0D - 4.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(entity.getX() + entity.getLookAngle().x * 9.0D + 4.0D, entity.getY() + entity.getLookAngle().y + 1.0D, entity.getZ() + entity.getLookAngle().z * 9.0D + 4.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState(), 3);
            });
         }

         if (entity.getPersistentData().getDouble("IA") == 100.0D) {
            StateProcedure.execute(world, x, y, z, entity);
         }

      }
   }
}
