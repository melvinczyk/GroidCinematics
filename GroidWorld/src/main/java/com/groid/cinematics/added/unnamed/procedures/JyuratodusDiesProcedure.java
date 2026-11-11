package com.groid.cinematics.added.unnamed.procedures;

import com.groid.cinematics.added.unnamed.entity.JyuratodusEntity;
import com.groid.cinematics.added.unnamed.UmParticles;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;

public class JyuratodusDiesProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         boolean var10000;
         label47: {
            if (entity instanceof JyuratodusEntity) {
               JyuratodusEntity _datEntL0 = (JyuratodusEntity)entity;
               if (_datEntL0.getEntityData().get(JyuratodusEntity.DATA_isTempered)) {
                  var10000 = true;
                  break label47;
               }
            }

            var10000 = false;
         }

         if (var10000) {
            if (world instanceof ServerLevel) {
               ServerLevel _level = (ServerLevel)world;
               _level.sendParticles((SimpleParticleType)UmParticles.TEMPERED_SMOKE.get(), x, y, z, 128, 1.35D, 1.35D, 1.35D, 0.0D);
            }

            for(int index0 = 0; index0 < Mth.nextInt(RandomSource.create(), 4, 16); ++index0) {
               if (world instanceof ServerLevel) {
                  ServerLevel _level = (ServerLevel)world;
                  ItemEntity entityToSpawn = new ItemEntity(_level, x, y + 2.0D, z, new ItemStack(Items.AMETHYST_SHARD));
                  entityToSpawn.setPickUpDelay(10);
                  _level.addFreshEntity(entityToSpawn);
               }
            }

            for(int index1 = 0; index1 < Mth.nextInt(RandomSource.create(), 6, 16); ++index1) {
               if (world instanceof ServerLevel) {
                  ServerLevel _level = (ServerLevel)world;
                  ItemEntity entityToSpawn = new ItemEntity(_level, x, y + 2.0D, z, new ItemStack(Blocks.CRYING_OBSIDIAN));
                  entityToSpawn.setPickUpDelay(10);
                  _level.addFreshEntity(entityToSpawn);
               }
            }
         }

      }
   }
}
