package com.groid.cinematics.added.cftd.procedures;

import java.util.Comparator;
import com.groid.cinematics.added.cftd.CfBoot;
import com.groid.cinematics.added.cftd.entity.AgonysoulEntity;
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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

public class BossRoarProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         if (entity.getPersistentData().getDouble("IA") == 30.0D) {
            if (entity instanceof AgonysoulEntity) {
               ((AgonysoulEntity)entity).setAnimation("agony_roar");
            }

            CfBoot.queueServerWork(27, () -> {
               if (world instanceof Level _level) {
                  if (!_level.isClientSide()) {
                     _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:cf_agony_large_roar")), SoundSource.NEUTRAL, 1.0F, 1.0F);
                  } else {
                     _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:cf_agony_large_roar")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
                  }
               }

               if (world instanceof ServerLevel _level) {
                  ((net.minecraft.server.level.ServerLevel)_level).sendParticles(ParticleTypes.SCULK_SOUL, x, y, z, 200, 5.0D, 0.0D, 5.0D, 0.01D);
               }

               if (world instanceof ServerLevel _level) {
                  ((net.minecraft.server.level.ServerLevel)_level).sendParticles((SimpleParticleType)CfParticles.SCREAMING.get(), x, y, z, 1, 0.0D, 2.0D, 0.0D, 0.01D);
               }

            });
            CfBoot.queueServerWork(27, () -> {
               float var10000;
               if (entity instanceof LivingEntity _livEnt) {
                  var10000 = _livEnt.getHealth();
               } else {
                  var10000 = -1.0F;
               }

               if (var10000 > 450.0F) {
                  if (world instanceof ServerLevel) {
                     ServerLevel _level = (ServerLevel)world;
                     FallingBlockEntity.fall(_level, BlockPos.containing(entity.getX() + 5.0D, entity.getY() + 10.0D, entity.getZ() + 5.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState());
                  }

                  if (world instanceof ServerLevel) {
                     ServerLevel _level = (ServerLevel)world;
                     FallingBlockEntity.fall(_level, BlockPos.containing(entity.getX() - 5.0D, entity.getY() + 10.0D, entity.getZ() - 5.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState());
                  }

                  if (world instanceof ServerLevel) {
                     ServerLevel _level = (ServerLevel)world;
                     FallingBlockEntity.fall(_level, BlockPos.containing(entity.getX() + 5.0D, entity.getY() + 10.0D, entity.getZ() - 5.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState());
                  }

                  if (world instanceof ServerLevel) {
                     ServerLevel _level = (ServerLevel)world;
                     FallingBlockEntity.fall(_level, BlockPos.containing(entity.getX() - 5.0D, entity.getY() + 10.0D, entity.getZ() + 5.0D), ((Block)CfBlocks.ENERGYFLAME.get()).defaultBlockState());
                  }
               } else {
                  if (entity instanceof LivingEntity) {
                     LivingEntity _livEnt = (LivingEntity)entity;
                     var10000 = _livEnt.getHealth();
                  } else {
                     var10000 = -1.0F;
                  }

                  if (var10000 <= 450.0F) {
                     if (world instanceof ServerLevel) {
                        ServerLevel _level = (ServerLevel)world;
                        FallingBlockEntity.fall(_level, BlockPos.containing(entity.getX() + 5.0D, entity.getY() + 10.0D, entity.getZ() + 5.0D), ((Block)CfBlocks.WITHERFLAME.get()).defaultBlockState());
                     }

                     if (world instanceof ServerLevel) {
                        ServerLevel _level = (ServerLevel)world;
                        FallingBlockEntity.fall(_level, BlockPos.containing(entity.getX() - 5.0D, entity.getY() + 10.0D, entity.getZ() - 5.0D), ((Block)CfBlocks.WITHERFLAME.get()).defaultBlockState());
                     }

                     if (world instanceof ServerLevel) {
                        ServerLevel _level = (ServerLevel)world;
                        FallingBlockEntity.fall(_level, BlockPos.containing(entity.getX() + 5.0D, entity.getY() + 10.0D, entity.getZ() - 5.0D), ((Block)CfBlocks.WITHERFLAME.get()).defaultBlockState());
                     }

                     if (world instanceof ServerLevel) {
                        ServerLevel _level = (ServerLevel)world;
                        FallingBlockEntity.fall(_level, BlockPos.containing(entity.getX() - 5.0D, entity.getY() + 10.0D, entity.getZ() + 5.0D), ((Block)CfBlocks.WITHERFLAME.get()).defaultBlockState());
                     }
                  }
               }

            });
            CfBoot.queueServerWork(27, () -> {
               Vec3 _center0 = new Vec3(x, y, z);

               for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center0, _center0)).inflate(7.0D), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center0))).toList()) {
                  if (entityiterator != entity) {
                     entityiterator.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.MOB_ATTACK), entity), 22.0F);
                     float var10000;
                     if (entity instanceof LivingEntity) {
                        LivingEntity _livEnt = (LivingEntity)entity;
                        var10000 = _livEnt.getHealth();
                     } else {
                        var10000 = -1.0F;
                     }

                     if (var10000 <= 450.0F) {
                        if (entityiterator instanceof LivingEntity) {
                           LivingEntity _entity = (LivingEntity)entityiterator;
                           if (!_entity.level().isClientSide()) {
                              _entity.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 120, 1));
                           }
                        }

                        if (entityiterator instanceof LivingEntity) {
                           LivingEntity _entity = (LivingEntity)entityiterator;
                           if (!_entity.level().isClientSide()) {
                              _entity.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 120, 1));
                           }
                        }
                     }
                  }
               }

            });
            CfBoot.queueServerWork(37, () -> {
               Vec3 _center1 = new Vec3(x, y, z);

               for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center1, _center1)).inflate(7.0D), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center1))).toList()) {
                  if (entityiterator != entity) {
                     entityiterator.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.MOB_ATTACK), entity), 22.0F);
                  }
               }

            });
            CfBoot.queueServerWork(47, () -> {
               Vec3 _center2 = new Vec3(x, y, z);

               for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center2, _center2)).inflate(7.0D), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center2))).toList()) {
                  if (entityiterator != entity) {
                     entityiterator.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.MOB_ATTACK), entity), 22.0F);
                  }
               }

            });
            CfBoot.queueServerWork(57, () -> {
               Vec3 _center3 = new Vec3(x, y, z);

               for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center3, _center3)).inflate(7.0D), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center3))).toList()) {
                  if (entityiterator != entity) {
                     entityiterator.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.MOB_ATTACK), entity), 22.0F);
                  }
               }

            });
            CfBoot.queueServerWork(67, () -> {
               Vec3 _center4 = new Vec3(x, y, z);

               for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center4, _center4)).inflate(7.0D), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center4))).toList()) {
                  if (entityiterator != entity) {
                     entityiterator.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.MOB_ATTACK), entity), 22.0F);
                     float var10000;
                     if (entity instanceof LivingEntity) {
                        LivingEntity _livEnt = (LivingEntity)entity;
                        var10000 = _livEnt.getHealth();
                     } else {
                        var10000 = -1.0F;
                     }

                     if (var10000 <= 450.0F) {
                        if (entityiterator instanceof LivingEntity) {
                           LivingEntity _entity = (LivingEntity)entityiterator;
                           if (!_entity.level().isClientSide()) {
                              _entity.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 120, 1));
                           }
                        }

                        if (entityiterator instanceof LivingEntity) {
                           LivingEntity _entity = (LivingEntity)entityiterator;
                           if (!_entity.level().isClientSide()) {
                              _entity.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 120, 1));
                           }
                        }
                     }
                  }
               }

            });
         }

         if (entity.getPersistentData().getDouble("IA") == 110.0D) {
            StateProcedure.execute(world, x, y, z, entity);
         }

      }
   }
}
