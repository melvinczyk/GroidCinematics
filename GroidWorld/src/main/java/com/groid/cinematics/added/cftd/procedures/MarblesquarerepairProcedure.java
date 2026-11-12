package com.groid.cinematics.added.cftd.procedures;

import java.util.Comparator;
import com.groid.cinematics.added.cftd.CfBoot;
import com.groid.cinematics.added.cftd.entity.InjuredmarbleguardEntity;
import com.groid.cinematics.added.cftd.CfEntities;
import com.groid.cinematics.added.cftd.CfMobEffects;
import com.groid.cinematics.added.cftd.CfParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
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

public class MarblesquarerepairProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         double Xpar = 0.0D;
         double Ypar = 0.0D;
         double Range = 0.0D;
         double Zpar = 0.0D;
         if (entity.getPersistentData().getDouble("IA") == 30.0D) {
            if (entity instanceof InjuredmarbleguardEntity) {
               ((InjuredmarbleguardEntity)entity).setAnimation("marble_square");
            }

            if (world instanceof ServerLevel) {
               ServerLevel _level = (ServerLevel)world;
               Entity entityToSpawn = ((EntityType)CfEntities.MARBLEGUARDSHIELDREPAIR.get()).spawn(_level, BlockPos.containing(x, y, z), MobSpawnType.MOB_SUMMONED);
               if (entityToSpawn != null) {
                  entityToSpawn.setYRot(world.getRandom().nextFloat() * 360.0F);
               }
            }

            if (world instanceof ServerLevel) {
               ServerLevel _level = (ServerLevel)world;
               Entity entityToSpawn = ((EntityType)CfEntities.SHELTERDESPAIR.get()).spawn(_level, BlockPos.containing(entity.getX() + 6.0D, entity.getY(), entity.getZ() + 6.0D), MobSpawnType.MOB_SUMMONED);
               if (entityToSpawn != null) {
                  entityToSpawn.setDeltaMovement(0.0D, 0.0D, 0.0D);
               }
            }

            if (world instanceof ServerLevel) {
               ServerLevel _level = (ServerLevel)world;
               Entity entityToSpawn = ((EntityType)CfEntities.SHELTERDESPAIR.get()).spawn(_level, BlockPos.containing(entity.getX() - 6.0D, entity.getY(), entity.getZ() - 6.0D), MobSpawnType.MOB_SUMMONED);
               if (entityToSpawn != null) {
                  entityToSpawn.setDeltaMovement(0.0D, 0.0D, 0.0D);
               }
            }

            if (world instanceof ServerLevel) {
               ServerLevel _level = (ServerLevel)world;
               Entity entityToSpawn = ((EntityType)CfEntities.SHELTERVENOM.get()).spawn(_level, BlockPos.containing(entity.getX() + 6.0D, entity.getY(), entity.getZ() - 6.0D), MobSpawnType.MOB_SUMMONED);
               if (entityToSpawn != null) {
                  entityToSpawn.setDeltaMovement(0.0D, 0.0D, 0.0D);
               }
            }

            if (world instanceof ServerLevel) {
               ServerLevel _level = (ServerLevel)world;
               Entity entityToSpawn = ((EntityType)CfEntities.SHELTERVENOM.get()).spawn(_level, BlockPos.containing(entity.getX() - 6.0D, entity.getY(), entity.getZ() + 6.0D), MobSpawnType.MOB_SUMMONED);
               if (entityToSpawn != null) {
                  entityToSpawn.setDeltaMovement(0.0D, 0.0D, 0.0D);
               }
            }

            float var10000;
            if (entity instanceof LivingEntity) {
               LivingEntity _livEnt = (LivingEntity)entity;
               var10000 = _livEnt.getHealth();
            } else {
               var10000 = -1.0F;
            }

            label128: {
               if (var10000 <= 400.0F) {
                  if (entity instanceof LivingEntity) {
                     LivingEntity _livEnt = (LivingEntity)entity;
                     var10000 = _livEnt.getHealth();
                  } else {
                     var10000 = -1.0F;
                  }

                  if (var10000 > 250.0F) {
                     if (entity instanceof InjuredmarbleguardEntity) {
                        InjuredmarbleguardEntity animatable = (InjuredmarbleguardEntity)entity;
                        animatable.setTexture("marble_guardian_injured");
                     }
                     break label128;
                  }
               }

               if (entity instanceof LivingEntity) {
                  LivingEntity _livEnt = (LivingEntity)entity;
                  var10000 = _livEnt.getHealth();
               } else {
                  var10000 = -1.0F;
               }

               if (var10000 <= 250.0F && entity instanceof InjuredmarbleguardEntity) {
                  InjuredmarbleguardEntity animatable = (InjuredmarbleguardEntity)entity;
                  animatable.setTexture("marble_guardian_injured_2");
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
                           ((net.minecraft.server.level.ServerLevel)_level).sendParticles((SimpleParticleType)CfParticles.DESPAIRDROPS.get(), x, y, z, 50, 1.0D, 1.0D, 1.0D, 0.05D);
                        }
                     }
                  }
               }
            }

            CfBoot.queueServerWork(161, () -> {
               if (world instanceof Level _level) {
                  if (!_level.isClientSide()) {
                     _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:cf_cs_stomp1")), SoundSource.MASTER, 1.0F, 1.0F);
                  } else {
                     _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:cf_cs_stomp1")), SoundSource.MASTER, 1.0F, 1.0F, false);
                  }
               }

               if (world instanceof ServerLevel _level) {
                  ((net.minecraft.server.level.ServerLevel)_level).sendParticles((SimpleParticleType)CfParticles.ENERGYSWORD.get(), x, y, z, 100, 5.0D, 1.0D, 5.0D, 0.05D);
               }

            });
            Vec3 _center = new Vec3(x, y, z);

            for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center, _center)).inflate(25.0D), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center))).toList()) {
               CfBoot.queueServerWork(161, () -> {
                  if (entityiterator != entity) {
                     label37: {
                        if (entityiterator instanceof LivingEntity) {
                           LivingEntity _livEnt30 = (LivingEntity)entityiterator;
                           if (_livEnt30.hasEffect((MobEffect)CfMobEffects.DESPAIR.get())) {
                              break label37;
                           }
                        }

                        entityiterator.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.SONIC_BOOM)), 20.0F);
                        if (entityiterator instanceof LivingEntity) {
                           LivingEntity _entity = (LivingEntity)entityiterator;
                           if (!_entity.level().isClientSide()) {
                              _entity.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 1));
                              return;
                           }
                        }

                        return;
                     }
                  }

                  if (entityiterator instanceof LivingEntity _entity) {
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 3));
                     }
                  }

                  entity.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.SONIC_BOOM)), 1.0F);
               });
            }
         }

         if (entity.getPersistentData().getDouble("IA") == 240.0D) {
            MarbleStateProcedure.execute(entity);
         }

      }
   }
}
