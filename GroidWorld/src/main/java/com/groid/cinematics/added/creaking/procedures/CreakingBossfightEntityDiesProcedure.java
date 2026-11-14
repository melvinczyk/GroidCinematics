package com.groid.cinematics.added.creaking.procedures;

import java.util.Comparator;
import com.groid.cinematics.added.creaking.CkBoot;
import com.groid.cinematics.added.creaking.entity.CreakingBossfightEntity;
import com.groid.cinematics.added.creaking.entity.CreakingEntity;
import com.groid.cinematics.added.creaking.entity.CreakingHoldEntity;
import com.groid.cinematics.added.creaking.entity.CreakingTallEntity;
import com.groid.cinematics.added.creaking.CkEntities;
import com.groid.cinematics.added.creaking.CkParticles;
import com.groid.cinematics.added.creaking.network.TheCreakingForestModVariables;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

public class CreakingBossfightEntityDiesProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         Vec3 _center0 = new Vec3(x, y, z);

         for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center0, _center0)).inflate(25.0D), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center0))).toList()) {
            if (entityiterator instanceof CreakingEntity) {
               if (world instanceof ServerLevel) {
                  ServerLevel _level = (ServerLevel)world;
                  ((net.minecraft.server.level.ServerLevel)_level).sendParticles((SimpleParticleType)CkParticles.CREKING_BREAK.get(), entityiterator.getX(), entityiterator.getY() + 1.2D, entityiterator.getZ(), Mth.nextInt(RandomSource.create(), 10, 30), 0.2D, 0.6D, 0.2D, 0.0D);
               }

               if (world instanceof ServerLevel) {
                  ServerLevel _level = (ServerLevel)world;
                  ((net.minecraft.server.level.ServerLevel)_level).sendParticles((SimpleParticleType)CkParticles.CREAKING_HEART_BREAK.get(), entityiterator.getX(), entityiterator.getY() + 2.0D, entityiterator.getZ(), Mth.nextInt(RandomSource.create(), 1, 3), 0.2D, 0.2D, 0.2D, 0.0D);
               }

               if (!entityiterator.level().isClientSide()) {
                  entityiterator.discard();
               }
            } else if (entityiterator instanceof CreakingTallEntity) {
               if (world instanceof ServerLevel) {
                  ServerLevel _level = (ServerLevel)world;
                  ((net.minecraft.server.level.ServerLevel)_level).sendParticles((SimpleParticleType)CkParticles.CREKING_BREAK.get(), entityiterator.getX(), entityiterator.getY() + 1.5D, entityiterator.getZ(), Mth.nextInt(RandomSource.create(), 10, 30), 0.2D, 0.8D, 0.2D, 0.0D);
               }

               if (world instanceof ServerLevel) {
                  ServerLevel _level = (ServerLevel)world;
                  ((net.minecraft.server.level.ServerLevel)_level).sendParticles((SimpleParticleType)CkParticles.CREAKING_HEART_BREAK.get(), entityiterator.getX(), entityiterator.getY() + 2.3D, entityiterator.getZ(), Mth.nextInt(RandomSource.create(), 1, 3), 0.2D, 0.2D, 0.2D, 0.0D);
               }

               if (!entityiterator.level().isClientSide()) {
                  entityiterator.discard();
               }
            } else if (entityiterator instanceof CreakingHoldEntity) {
               if (world instanceof ServerLevel) {
                  ServerLevel _level = (ServerLevel)world;
                  ((net.minecraft.server.level.ServerLevel)_level).sendParticles((SimpleParticleType)CkParticles.CREKING_BREAK.get(), entityiterator.getX(), entityiterator.getY() + 1.0D, entityiterator.getZ(), Mth.nextInt(RandomSource.create(), 10, 30), 0.2D, 0.4D, 0.2D, 0.0D);
               }

               if (world instanceof ServerLevel) {
                  ServerLevel _level = (ServerLevel)world;
                  ((net.minecraft.server.level.ServerLevel)_level).sendParticles((SimpleParticleType)CkParticles.CREAKING_HEART_BREAK.get(), entityiterator.getX(), entityiterator.getY() + 1.4D, entityiterator.getZ(), Mth.nextInt(RandomSource.create(), 1, 3), 0.2D, 0.2D, 0.2D, 0.0D);
               }

               if (!entityiterator.level().isClientSide()) {
                  entityiterator.discard();
               }
            }
         }

         if (world instanceof ServerLevel) {
            ServerLevel _level = (ServerLevel)world;
            Entity entityToSpawn = ((EntityType)CkEntities.CREAKING_BOSSFIGHT.get()).spawn(_level, BlockPos.containing(x, y, z), MobSpawnType.MOB_SUMMONED);
            if (entityToSpawn != null) {
               entityToSpawn.setYRot(entity.getYRot());
               entityToSpawn.setYBodyRot(entity.getYRot());
               entityToSpawn.setYHeadRot(entity.getYRot());
               entityToSpawn.setXRot(entity.getXRot());
            }
         }

         if (!entity.level().isClientSide()) {
            entity.discard();
         }

         if (world instanceof Level) {
            Level _level = (Level)world;
            if (!_level.isClientSide()) {
               _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_creaking_boss_death")), SoundSource.NEUTRAL, 1.0F, 1.0F);
            } else {
               _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_creaking_boss_death")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
            }
         }

         Entity var18 = (Entity)world.getEntitiesOfClass(CreakingBossfightEntity.class, AABB.ofSize(new Vec3(x, y, z), 4.0D, 4.0D, 4.0D), (e) -> true).stream().sorted(((new Object() {
            Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
               return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
            }
         })).compareDistOf(x, y, z)).findFirst().orElse(null);
         if (var18 instanceof CreakingBossfightEntity) {
            CreakingBossfightEntity _datEntSetL = (CreakingBossfightEntity)var18;
            _datEntSetL.getEntityData().set(CreakingBossfightEntity.DATA_Death, true);
         }

         TheCreakingForestModVariables.MapVariables.get(world).Boss_Fight = false;
         TheCreakingForestModVariables.MapVariables.get(world).syncData(world);
         var18 = (Entity)world.getEntitiesOfClass(CreakingBossfightEntity.class, AABB.ofSize(new Vec3(x, y, z), 4.0D, 4.0D, 4.0D), (e) -> true).stream().sorted(((new Object() {
            Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
               return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
            }
         })).compareDistOf(x, y, z)).findFirst().orElse(null);
         if (var18 instanceof LivingEntity) {
            LivingEntity _entity = (LivingEntity)var18;
            _entity.setHealth(1.0F);
         }

         if ((Entity)world.getEntitiesOfClass(CreakingBossfightEntity.class, AABB.ofSize(new Vec3(x, y, z), 4.0D, 4.0D, 4.0D), (e) -> true).stream().sorted(((new Object() {
            Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
               return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
            }
         })).compareDistOf(x, y, z)).findFirst().orElse(null) instanceof CreakingBossfightEntity) {
            ((CreakingBossfightEntity)((Entity)world.getEntitiesOfClass(CreakingBossfightEntity.class, AABB.ofSize(new Vec3(x, y, z), 4.0D, 4.0D, 4.0D), (e) -> true).stream().sorted(((new Object() {
               Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                  return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
               }
            })).compareDistOf(x, y, z)).findFirst().orElse(null))).setAnimation("animation.creaking_boss.death");
         }

         CkBoot.queueServerWork(80, () -> {
            Vec3 _center1 = new Vec3(x, y, z);

            for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center1, _center1)).inflate(25.0D), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center1))).toList()) {
               if (entityiterator instanceof CreakingBossfightEntity) {
                  boolean var10000;
                  label29: {
                     if (entityiterator instanceof CreakingBossfightEntity) {
                        CreakingBossfightEntity _datEntL49 = (CreakingBossfightEntity)entityiterator;
                        if (_datEntL49.getEntityData().get(CreakingBossfightEntity.DATA_Death)) {
                           var10000 = true;
                           break label29;
                        }
                     }

                     var10000 = false;
                  }

                  if (var10000) {
                     if (entityiterator instanceof CreakingBossfightEntity) {
                        CreakingBossfightEntity _datEntSetL = (CreakingBossfightEntity)entityiterator;
                        _datEntSetL.getEntityData().set(CreakingBossfightEntity.DATA_Death, false);
                     }

                     if (!entityiterator.level().isClientSide()) {
                        entityiterator.discard();
                     }

                     TheCreakingForestModVariables.MapVariables.get(world).Boss_Kiled = true;
                     TheCreakingForestModVariables.MapVariables.get(world).syncData(world);
                  }
               }
            }

         });
      }
   }
}
