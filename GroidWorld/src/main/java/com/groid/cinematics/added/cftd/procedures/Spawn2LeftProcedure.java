package com.groid.cinematics.added.cftd.procedures;

import java.util.Comparator;
import com.groid.cinematics.added.cftd.CfBoot;
import com.groid.cinematics.added.cftd.entity.DeepdarkestspwansecondphaseEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

public class Spawn2LeftProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         double Xpar = 0.0D;
         double Ypar = 0.0D;
         double Range = 0.0D;
         double Zpar = 0.0D;
         if (entity.getPersistentData().getDouble("IA") == 30.0D) {
            if (entity instanceof DeepdarkestspwansecondphaseEntity) {
               ((DeepdarkestspwansecondphaseEntity)entity).setAnimation("spawn2_leftattack");
            }

            CfBoot.queueServerWork(5, () -> {
               if (world instanceof Level _level) {
                  if (!_level.isClientSide()) {
                     _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:cf_spawnfx_angry2")), SoundSource.MASTER, 1.0F, 1.0F);
                  } else {
                     _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:cf_spawnfx_angry2")), SoundSource.MASTER, 1.0F, 1.0F, false);
                  }
               }

            });
            CfBoot.queueServerWork(41, () -> {
               if (world instanceof Level _level) {
                  if (!_level.isClientSide()) {
                     _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:cf_spawnfx_kick3")), SoundSource.MASTER, 1.0F, 1.0F);
                  } else {
                     _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:cf_spawnfx_kick3")), SoundSource.MASTER, 1.0F, 1.0F, false);
                  }
               }

               if (world instanceof ServerLevel _level) {
                  ((net.minecraft.server.level.ServerLevel)_level).sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y, z, 100, 5.0D, 1.0D, 5.0D, 0.1D);
               }

               int horizontalRadiusHemiTop = 9;
               int verticalRadiusHemiTop = 1;
               int yIterationsHemiTop = verticalRadiusHemiTop;

               for(int i = 0; i < yIterationsHemiTop; ++i) {
                  if (i != verticalRadiusHemiTop) {
                     for(int xi = -horizontalRadiusHemiTop; xi <= horizontalRadiusHemiTop; ++xi) {
                        for(int zi = -horizontalRadiusHemiTop; zi <= horizontalRadiusHemiTop; ++zi) {
                           double distanceSq = (double)(xi * xi) / (double)(horizontalRadiusHemiTop * horizontalRadiusHemiTop) + (double)(i * i) / (double)(verticalRadiusHemiTop * verticalRadiusHemiTop) + (double)(zi * zi) / (double)(horizontalRadiusHemiTop * horizontalRadiusHemiTop);
                           if (distanceSq <= 1.0D && world instanceof ServerLevel) {
                              ServerLevel _level = (ServerLevel)world;
                              ((net.minecraft.server.level.ServerLevel)_level).sendParticles(ParticleTypes.SCULK_SOUL, x, y, z, 10, 1.0D, 0.0D, 1.0D, 0.1D);
                           }
                        }
                     }
                  }
               }

            });
            CfBoot.queueServerWork(41, () -> {
               Vec3 _center = new Vec3(x, y, z);

               for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center, _center)).inflate(10.0D), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center))).toList()) {
                  if (entityiterator != entity) {
                     entityiterator.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.MOB_ATTACK), entity), 55.0F);
                  }
               }

            });
         }

         if (entity.getPersistentData().getDouble("IA") == 80.0D) {
            Spawn2StateProcedure.execute(entity);
         }

      }
   }
}
