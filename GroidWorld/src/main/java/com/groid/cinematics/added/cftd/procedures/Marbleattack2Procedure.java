package com.groid.cinematics.added.cftd.procedures;

import java.util.Comparator;
import com.groid.cinematics.added.cftd.CfBoot;
import com.groid.cinematics.added.cftd.entity.InjuredmarbleguardEntity;
import com.groid.cinematics.added.cftd.CfBlocks;
import com.groid.cinematics.added.cftd.CfParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

public class Marbleattack2Procedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         double Xpar = 0.0D;
         double Ypar = 0.0D;
         double Range = 0.0D;
         double Zpar = 0.0D;
         if (entity.getPersistentData().getDouble("IA") == 30.0D) {
            if (entity instanceof InjuredmarbleguardEntity) {
               ((InjuredmarbleguardEntity)entity).setAnimation("marble_attack2");
            }

            CfBoot.queueServerWork(53, () -> {
               if (world instanceof Level _level) {
                  if (!_level.isClientSide()) {
                     _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:cf_cs_stomp1")), SoundSource.MASTER, 1.0F, 1.0F);
                  } else {
                     _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:cf_cs_stomp1")), SoundSource.MASTER, 1.0F, 1.0F, false);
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
                              ((net.minecraft.server.level.ServerLevel)_level).sendParticles((SimpleParticleType)CfParticles.ENERGYSWORD.get(), x + (double)xi, y, z + (double)zi, 30, 1.0D, 1.0D, 1.0D, 0.01D);
                           }
                        }
                     }
                  }
               }

               if (world instanceof ServerLevel _level) {
                  ((net.minecraft.server.level.ServerLevel)_level).sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y, z, 100, 5.0D, 1.0D, 5.0D, 0.1D);
               }

            });
            CfBoot.queueServerWork(100, () -> {
               if (world instanceof Level _level) {
                  if (!_level.isClientSide()) {
                     _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:cf_cs_stomp1")), SoundSource.MASTER, 1.0F, 1.0F);
                  } else {
                     _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:cf_cs_stomp1")), SoundSource.MASTER, 1.0F, 1.0F, false);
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
                           if (distanceSq <= 1.0D) {
                              if (world instanceof ServerLevel) {
                                 ServerLevel _level = (ServerLevel)world;
                                 ((net.minecraft.server.level.ServerLevel)_level).sendParticles((SimpleParticleType)CfParticles.ENERGYSWORD.get(), x + (double)xi, y, z + (double)zi, 30, 1.0D, 1.0D, 1.0D, 0.01D);
                              }

                              float var10000;
                              if (entity instanceof LivingEntity) {
                                 LivingEntity _livEnt = (LivingEntity)entity;
                                 var10000 = _livEnt.getHealth();
                              } else {
                                 var10000 = -1.0F;
                              }

                              if (var10000 <= 400.0F) {
                                 if (entity instanceof LivingEntity) {
                                    LivingEntity _livEnt = (LivingEntity)entity;
                                    var10000 = _livEnt.getHealth();
                                 } else {
                                    var10000 = -1.0F;
                                 }

                                 if (var10000 > 250.0F) {
                                    world.setBlock(BlockPos.containing(x + (double)xi, y + (double)i, z + (double)zi), ((Block)CfBlocks.VENOMFIRE.get()).defaultBlockState(), 3);
                                    continue;
                                 }
                              }

                              if (entity instanceof LivingEntity) {
                                 LivingEntity _livEnt = (LivingEntity)entity;
                                 var10000 = _livEnt.getHealth();
                              } else {
                                 var10000 = -1.0F;
                              }

                              if (var10000 <= 250.0F) {
                                 world.setBlock(BlockPos.containing(x + (double)xi, y + (double)i, z + (double)zi), ((Block)CfBlocks.DESPAIRFIRE.get()).defaultBlockState(), 3);
                              }
                           }
                        }
                     }
                  }
               }

               if (world instanceof ServerLevel _level) {
                  ((net.minecraft.server.level.ServerLevel)_level).sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y, z, 100, 5.0D, 1.0D, 5.0D, 0.1D);
               }

            });
            CfBoot.queueServerWork(53, () -> {
               Vec3 _center0 = new Vec3(entity.getX() + 5.0D, y, z);

               for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center0, _center0)).inflate(7.0D), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center0))).toList()) {
                  if (entityiterator != entity) {
                     entityiterator.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.MOB_ATTACK), entity), 35.0F);
                  }
               }

            });
            CfBoot.queueServerWork(100, () -> {
               Vec3 _center1 = new Vec3(x, y, z);

               for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center1, _center1)).inflate(7.0D), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center1))).toList()) {
                  if (entityiterator != entity) {
                     entityiterator.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.MOB_ATTACK), entity), 40.0F);
                  }
               }

            });
         }

         if (entity.getPersistentData().getDouble("IA") == 140.0D) {
            MarbleStateProcedure.execute(entity);
         }

      }
   }
}
