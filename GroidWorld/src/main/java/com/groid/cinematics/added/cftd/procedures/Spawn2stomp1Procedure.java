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

public class Spawn2stomp1Procedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         double Xpar = 0.0D;
         double Ypar = 0.0D;
         double Range = 0.0D;
         double Zpar = 0.0D;
         if (entity.getPersistentData().getDouble("IA") == 30.0D) {
            if (entity instanceof DeepdarkestspwansecondphaseEntity) {
               ((DeepdarkestspwansecondphaseEntity)entity).setAnimation("spawn2_stomp1");
            }

            if (world instanceof Level) {
               Level _level = (Level)world;
               if (!_level.isClientSide()) {
                  _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:cf_spawnfx_charge")), SoundSource.NEUTRAL, 1.0F, 1.0F);
               } else {
                  _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:cf_spawnfx_charge")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
               }
            }

            CfBoot.queueServerWork(53, () -> {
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

               int horizontalRadiusSphere = 9;
               int verticalRadiusSphere = 0;
               int yIterationsSphere = verticalRadiusSphere;

               for(int i = -verticalRadiusSphere; i <= yIterationsSphere; ++i) {
                  for(int xi = -horizontalRadiusSphere; xi <= horizontalRadiusSphere; ++xi) {
                     for(int zi = -horizontalRadiusSphere; zi <= horizontalRadiusSphere; ++zi) {
                        double distanceSq = (double)(xi * xi) / (double)(horizontalRadiusSphere * horizontalRadiusSphere) + (double)(i * i) / (double)(verticalRadiusSphere * verticalRadiusSphere) + (double)(zi * zi) / (double)(horizontalRadiusSphere * horizontalRadiusSphere);
                        if (distanceSq <= 1.0D && world instanceof ServerLevel _level) {
                           ((net.minecraft.server.level.ServerLevel)_level).sendParticles(ParticleTypes.SCULK_SOUL, x, y, z, 10, 1.0D, 0.0D, 1.0D, 0.1D);
                        }
                     }
                  }
               }

            });
            CfBoot.queueServerWork(53, () -> {
               Vec3 _center = new Vec3(x, y, z);

               for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center, _center)).inflate(10.0D), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center))).toList()) {
                  if (entityiterator != entity) {
                     entityiterator.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.EXPLOSION), entity), 40.0F);
                     entityiterator.push(1.0D, 1.0D, 0.0D);
                  }
               }

            });
         }

         if (entity.getPersistentData().getDouble("IA") == 100.0D) {
            Spawn2StateProcedure.execute(entity);
         }

      }
   }
}
