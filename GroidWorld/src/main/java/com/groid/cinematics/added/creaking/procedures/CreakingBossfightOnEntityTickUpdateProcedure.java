package com.groid.cinematics.added.creaking.procedures;

import java.util.Comparator;
import com.groid.cinematics.added.creaking.entity.BossHitentityEntity;
import com.groid.cinematics.added.creaking.entity.CreakingBossfightEntity;
import com.groid.cinematics.added.creaking.entity.CreakingEntity;
import com.groid.cinematics.added.creaking.entity.CreakingHoldEntity;
import com.groid.cinematics.added.creaking.entity.CreakingTallEntity;
import com.groid.cinematics.added.creaking.CkBlocks;
import com.groid.cinematics.added.creaking.CkEntities;
import com.groid.cinematics.added.creaking.CkMobEffects;
import com.groid.cinematics.added.creaking.CkParticles;
import com.groid.cinematics.added.creaking.network.TheCreakingForestModVariables;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

public class CreakingBossfightOnEntityTickUpdateProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         int var10000;
         label804: {
            boolean Anger = false;
            double Attack_Distant = 0.0D;
            double Attack_Nearest = 0.0D;
            double X_pos = 0.0D;
            double Y_pos = 0.0D;
            double Z_pos = 0.0D;
            double spawnX = 0.0D;
            double spawnZ = 0.0D;
            double spawnY = 0.0D;
            if (entity instanceof CreakingBossfightEntity) {
               CreakingBossfightEntity _datEntL0 = (CreakingBossfightEntity)entity;
               if (_datEntL0.getEntityData().get(CreakingBossfightEntity.DATA_Spawning)) {
                  var10000 = 1;
                  break label804;
               }
            }

            var10000 = 0;
         }

         if ((var10000 == 0)) {
            label797: {
               if (entity instanceof CreakingBossfightEntity) {
                  CreakingBossfightEntity _datEntL1 = (CreakingBossfightEntity)entity;
                  if (_datEntL1.getEntityData().get(CreakingBossfightEntity.DATA_Death)) {
                     var10000 = 1;
                     break label797;
                  }
               }

               var10000 = 0;
            }

            if ((var10000 == 0)) {
               label791: {
                  if (entity instanceof CreakingBossfightEntity) {
                     CreakingBossfightEntity _datEntL2 = (CreakingBossfightEntity)entity;
                     if (_datEntL2.getEntityData().get(CreakingBossfightEntity.DATA_Locating)) {
                        var10000 = 1;
                        break label791;
                     }
                  }

                  var10000 = 0;
               }

               if ((var10000 == 0)) {
                  if (entity instanceof CreakingBossfightEntity) {
                     CreakingBossfightEntity _datEntI = (CreakingBossfightEntity)entity;
                     var10000 = _datEntI.getEntityData().get(CreakingBossfightEntity.DATA_Cooldown);
                  } else {
                     var10000 = 0;
                  }

                  if (var10000 == 0) {
                     label782: {
                        if (entity instanceof CreakingBossfightEntity) {
                           CreakingBossfightEntity _datEntL4 = (CreakingBossfightEntity)entity;
                           if (_datEntL4.getEntityData().get(CreakingBossfightEntity.DATA_Attacking)) {
                              var10000 = 1;
                              break label782;
                           }
                        }

                        var10000 = 0;
                     }

                     if ((var10000 == 0)) {
                        if (!world.getEntitiesOfClass(Player.class, AABB.ofSize(new Vec3(x, y + 2.0D, z), 11.0D, 8.0D, 11.0D), (e) -> true).isEmpty()) {
                           double var39 = (double)Mth.nextInt(RandomSource.create(), 1, 6);
                           if (var39 < 5.0D) {
                              if (entity instanceof CreakingBossfightEntity) {
                                 CreakingBossfightEntity _datEntSetL = (CreakingBossfightEntity)entity;
                                 _datEntSetL.getEntityData().set(CreakingBossfightEntity.DATA_Near_Attack, true);
                              }

                              if (entity instanceof CreakingBossfightEntity) {
                                 CreakingBossfightEntity _datEntSetL = (CreakingBossfightEntity)entity;
                                 _datEntSetL.getEntityData().set(CreakingBossfightEntity.DATA_Attacking, true);
                              }
                           }

                           if (var39 >= 5.0D) {
                              if (entity instanceof CreakingBossfightEntity) {
                                 CreakingBossfightEntity _datEntSetL = (CreakingBossfightEntity)entity;
                                 _datEntSetL.getEntityData().set(CreakingBossfightEntity.DATA_Shok_wawe, true);
                              }

                              if (entity instanceof CreakingBossfightEntity) {
                                 CreakingBossfightEntity _datEntSetL = (CreakingBossfightEntity)entity;
                                 _datEntSetL.getEntityData().set(CreakingBossfightEntity.DATA_Attacking, true);
                              }
                           }
                        } else if (Math.random() < 0.45D) {
                           double var37 = (double)Mth.nextInt(RandomSource.create(), 1, 3);
                           if (var37 == 1.0D) {
                              if (entity instanceof CreakingBossfightEntity) {
                                 CreakingBossfightEntity _datEntSetL = (CreakingBossfightEntity)entity;
                                 _datEntSetL.getEntityData().set(CreakingBossfightEntity.DATA_Nervs_Damage, true);
                              }

                              if (entity instanceof CreakingBossfightEntity) {
                                 CreakingBossfightEntity _datEntSetL = (CreakingBossfightEntity)entity;
                                 _datEntSetL.getEntityData().set(CreakingBossfightEntity.DATA_Attacking, true);
                              }
                           }

                           if (var37 == 2.0D) {
                              if (entity instanceof CreakingBossfightEntity) {
                                 CreakingBossfightEntity _datEntSetL = (CreakingBossfightEntity)entity;
                                 _datEntSetL.getEntityData().set(CreakingBossfightEntity.DATA_Cealing, true);
                              }

                              if (entity instanceof CreakingBossfightEntity) {
                                 CreakingBossfightEntity _datEntSetL = (CreakingBossfightEntity)entity;
                                 _datEntSetL.getEntityData().set(CreakingBossfightEntity.DATA_Attacking, true);
                              }
                           }

                           if (var37 == 3.0D) {
                              if (Math.random() < 0.45D) {
                                 if (entity instanceof CreakingBossfightEntity) {
                                    CreakingBossfightEntity _datEntSetL = (CreakingBossfightEntity)entity;
                                    _datEntSetL.getEntityData().set(CreakingBossfightEntity.DATA_Spawnin_Mobs, true);
                                 }

                                 if (entity instanceof CreakingBossfightEntity) {
                                    CreakingBossfightEntity _datEntSetL = (CreakingBossfightEntity)entity;
                                    _datEntSetL.getEntityData().set(CreakingBossfightEntity.DATA_Attacking, true);
                                 }
                              } else {
                                 var37 = (double)Mth.nextInt(RandomSource.create(), 1, 3);
                              }
                           }
                        }
                     }
                  }

                  label775: {
                     if (entity instanceof CreakingBossfightEntity) {
                        CreakingBossfightEntity _datEntL19 = (CreakingBossfightEntity)entity;
                        if (_datEntL19.getEntityData().get(CreakingBossfightEntity.DATA_Attacking)) {
                           var10000 = 1;
                           break label775;
                        }
                     }

                     var10000 = 0;
                  }

                  if (var10000 != 0) {
                     label768: {
                        if (entity instanceof CreakingBossfightEntity) {
                           CreakingBossfightEntity _datEntL20 = (CreakingBossfightEntity)entity;
                           if (_datEntL20.getEntityData().get(CreakingBossfightEntity.DATA_Near_Attack)) {
                              var10000 = 1;
                              break label768;
                           }
                        }

                        var10000 = 0;
                     }

                     if (var10000 != 0) {
                        entity.getPersistentData().putDouble("Near_Attack", entity.getPersistentData().getDouble("Near_Attack") + 1.0D);
                        if (entity.getPersistentData().getDouble("Near_Attack") == 1.0D) {
                           if (world instanceof Level) {
                              Level _pm1 = (Level)world;
                              if (!_pm1.isClientSide()) {
                                 _pm1.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_creaking_boss_big_hit")), SoundSource.NEUTRAL, 1.0F, 1.0F);
                              } else {
                                 _pm1.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_creaking_boss_big_hit")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
                              }
                           }

                           if (entity instanceof CreakingBossfightEntity) {
                              ((CreakingBossfightEntity)entity).setAnimation("animation.creaking_boss.big_hit");
                           }
                        }

                        if (entity.getPersistentData().getDouble("Near_Attack") == 30.0D) {
                           Vec3 _center0 = new Vec3(x, y, z);

                           for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center0, _center0)).inflate(4.5D), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center0))).toList()) {
                              if (entityiterator != entity) {
                                 entityiterator.setDeltaMovement(new Vec3(entityiterator.getLookAngle().x * -1.0D, entityiterator.getLookAngle().y + 1.0D, entityiterator.getLookAngle().z * -1.0D));
                                 entityiterator.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:ck_cruncger_damage")))), 8.0F);
                              }
                           }

                           if (world instanceof ServerLevel) {
                              ServerLevel _level = (ServerLevel)world;
                              ((net.minecraft.server.level.ServerLevel)_level).sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y, z, 25, 3.0D, 0.1D, 3.0D, 0.0D);
                           }
                        }

                        if (entity.getPersistentData().getDouble("Near_Attack") == 50.0D) {
                           entity.getPersistentData().putDouble("Near_Attack", 0.0D);
                           if (entity instanceof CreakingBossfightEntity) {
                              CreakingBossfightEntity _datEntSetL = (CreakingBossfightEntity)entity;
                              _datEntSetL.getEntityData().set(CreakingBossfightEntity.DATA_Near_Attack, false);
                           }

                           if (entity instanceof CreakingBossfightEntity) {
                              CreakingBossfightEntity _datEntSetI = (CreakingBossfightEntity)entity;
                              _datEntSetI.getEntityData().set(CreakingBossfightEntity.DATA_Cooldown, 1);
                           }

                           if (entity instanceof CreakingBossfightEntity) {
                              CreakingBossfightEntity _datEntSetL = (CreakingBossfightEntity)entity;
                              _datEntSetL.getEntityData().set(CreakingBossfightEntity.DATA_Attacking, false);
                           }
                        }
                     }

                     label750: {
                        if (entity instanceof CreakingBossfightEntity) {
                           CreakingBossfightEntity _datEntL41 = (CreakingBossfightEntity)entity;
                           if (_datEntL41.getEntityData().get(CreakingBossfightEntity.DATA_Shok_wawe)) {
                              var10000 = 1;
                              break label750;
                           }
                        }

                        var10000 = 0;
                     }

                     if (var10000 != 0) {
                        entity.getPersistentData().putDouble("ShokWave", entity.getPersistentData().getDouble("ShokWave") + 1.0D);
                        if (entity.getPersistentData().getDouble("ShokWave") == 1.0D) {
                           if (entity instanceof CreakingBossfightEntity) {
                              ((CreakingBossfightEntity)entity).setAnimation("animation.creaking_boss.spawning");
                           }

                           if (world instanceof Level) {
                              Level _pm2 = (Level)world;
                              if (!_pm2.isClientSide()) {
                                 _pm2.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_creaking_boss_shokwave")), SoundSource.NEUTRAL, 1.0F, 1.0F);
                              } else {
                                 _pm2.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_creaking_boss_shokwave")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
                              }
                           }
                        }

                        if (entity.getPersistentData().getDouble("ShokWave") == 24.0D) {
                           Vec3 _center1 = new Vec3(x, y, z);

                           for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center1, _center1)).inflate(4.0D), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center1))).toList()) {
                              if (entityiterator != entity) {
                                 entityiterator.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:ck_cruncger_damage")))), 8.0F);
                              }
                           }

                           Vec3 _center2 = new Vec3(x, y, z);

                           for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center2, _center2)).inflate(5.0D), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center2))).toList()) {
                              if (entityiterator != entity) {
                                 entityiterator.setDeltaMovement(new Vec3(entityiterator.getLookAngle().x * -2.0D, entityiterator.getLookAngle().y + 0.2D, entityiterator.getLookAngle().z * -2.0D));
                                 if (entityiterator instanceof LivingEntity) {
                                    LivingEntity _pm3 = (LivingEntity)entityiterator;
                                    if (!_pm3.level().isClientSide()) {
                                       _pm3.addEffect(new MobEffectInstance((MobEffect)CkMobEffects.HALUCINATION.get(), 180, 1));
                                    }
                                 }
                              }
                           }

                           Vec3 _center3 = new Vec3(x, y, z);

                           for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center3, _center3)).inflate(15.0D), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center3))).toList()) {
                              if (entityiterator != entity && entityiterator instanceof LivingEntity) {
                                 LivingEntity _pm4 = (LivingEntity)entityiterator;
                                 if (!_pm4.level().isClientSide()) {
                                    _pm4.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 1, false, false));
                                 }
                              }
                           }

                           if (world instanceof ServerLevel) {
                              ServerLevel _level = (ServerLevel)world;
                              ((net.minecraft.server.level.ServerLevel)_level).sendParticles((SimpleParticleType)CkParticles.BLOCKOFKEEPINGPARTICLES.get(), x, y, z, 25, 2.0D, 0.1D, 2.0D, 0.0D);
                           }

                           if (world instanceof ServerLevel) {
                              ServerLevel _level = (ServerLevel)world;
                              _level.getServer().getCommands().performPrefixedCommand((new CommandSourceStack(CommandSource.NULL, new Vec3(x, y, z), Vec2.ZERO, _level, 4, "", Component.literal(""), _level.getServer(), (Entity)null)).withSuppressedOutput(), "/photon fx photon:boss_wave block ~ ~ ~");
                           }

                           if (entity instanceof CreakingBossfightEntity) {
                              CreakingBossfightEntity _datEntSetL = (CreakingBossfightEntity)entity;
                              _datEntSetL.getEntityData().set(CreakingBossfightEntity.DATA_Locating, true);
                           }
                        }

                        if (entity.getPersistentData().getDouble("ShokWave") == 40.0D) {
                           entity.getPersistentData().putDouble("ShokWave", 0.0D);
                           if (entity instanceof CreakingBossfightEntity) {
                              CreakingBossfightEntity _datEntSetL = (CreakingBossfightEntity)entity;
                              _datEntSetL.getEntityData().set(CreakingBossfightEntity.DATA_Shok_wawe, false);
                           }

                           if (entity instanceof CreakingBossfightEntity) {
                              CreakingBossfightEntity _datEntSetI = (CreakingBossfightEntity)entity;
                              _datEntSetI.getEntityData().set(CreakingBossfightEntity.DATA_Cooldown, 1);
                           }

                           if (entity instanceof CreakingBossfightEntity) {
                              CreakingBossfightEntity _datEntSetL = (CreakingBossfightEntity)entity;
                              _datEntSetL.getEntityData().set(CreakingBossfightEntity.DATA_Attacking, false);
                           }
                        }
                     }

                     label720: {
                        if (entity instanceof CreakingBossfightEntity) {
                           CreakingBossfightEntity _datEntL70 = (CreakingBossfightEntity)entity;
                           if (_datEntL70.getEntityData().get(CreakingBossfightEntity.DATA_Nervs_Damage)) {
                              var10000 = 1;
                              break label720;
                           }
                        }

                        var10000 = 0;
                     }

                     if (var10000 != 0) {
                        entity.getPersistentData().putDouble("Nerves", entity.getPersistentData().getDouble("Nerves") + 1.0D);
                        if (entity.getPersistentData().getDouble("Nerves") == 1.0D) {
                           if (entity instanceof CreakingBossfightEntity) {
                              ((CreakingBossfightEntity)entity).setAnimation("animation.creaking_boss.spawning");
                           }

                           if (world instanceof Level) {
                              Level _pm5 = (Level)world;
                              if (!_pm5.isClientSide()) {
                                 _pm5.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_creaking_boss_nerves")), SoundSource.NEUTRAL, 1.0F, 1.0F);
                              } else {
                                 _pm5.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_creaking_boss_nerves")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
                              }
                           }
                        }

                        if (entity.getPersistentData().getDouble("Nerves") == 15.0D) {
                           int horizontalRadiusSquare = 39;
                           int verticalRadiusSquare = 39;
                           int yIterationsSquare = verticalRadiusSquare;

                           for(int i = -verticalRadiusSquare; i <= yIterationsSquare; ++i) {
                              for(int xi = -horizontalRadiusSquare; xi <= horizontalRadiusSquare; ++xi) {
                                 for(int zi = -horizontalRadiusSquare; zi <= horizontalRadiusSquare; ++zi) {
                                    if (world.getBlockState(BlockPos.containing(x + (double)xi, y + (double)i, z + (double)zi)).getBlock() == CkBlocks.CREAKING_NERVES.get() && Math.random() < 0.45D && world instanceof ServerLevel) {
                                       ServerLevel _level = (ServerLevel)world;
                                       ((net.minecraft.server.level.ServerLevel)_level).sendParticles((SimpleParticleType)CkParticles.CREAKING_HEART_LOCATE.get(), x + (double)xi + 0.5D, y + (double)i + 0.5D, z + (double)zi + 0.5D, Mth.nextInt(RandomSource.create(), 5, 10), 0.1D, 0.1D, 0.1D, 0.0D);
                                    }
                                 }
                              }
                           }
                        }

                        if (entity.getPersistentData().getDouble("Nerves") == 30.0D) {
                           Vec3 _center4 = new Vec3(x, y, z);

                           for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center4, _center4)).inflate(30.0D), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center4))).toList()) {
                              if (entityiterator != entity && world.getBlockState(BlockPos.containing(entityiterator.getX(), entityiterator.getY(), entityiterator.getZ())).getBlock() == CkBlocks.CREAKING_NERVES.get()) {
                                 ItemStack var205;
                                 if (entityiterator instanceof LivingEntity) {
                                    LivingEntity _entGetArmor = (LivingEntity)entityiterator;
                                    var205 = _entGetArmor.getItemBySlot(EquipmentSlot.FEET);
                                 } else {
                                    var205 = ItemStack.EMPTY;
                                 }

                                 if (false /* GROID: its items are not ported */) {
                                    entityiterator.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:ck_cruncger_damage")))), 15.0F);
                                    if (entityiterator instanceof LivingEntity) {
                                       LivingEntity _pm6 = (LivingEntity)entityiterator;
                                       if (!_pm6.level().isClientSide()) {
                                          _pm6.addEffect(new MobEffectInstance((MobEffect)CkMobEffects.HALUCINATION.get(), 120, 1));
                                       }
                                    }
                                 }
                              }
                           }
                        }

                        if (entity.getPersistentData().getDouble("Nerves") == 45.0D) {
                           entity.getPersistentData().putDouble("Nerves", 0.0D);
                           if (entity instanceof CreakingBossfightEntity) {
                              CreakingBossfightEntity _datEntSetL = (CreakingBossfightEntity)entity;
                              _datEntSetL.getEntityData().set(CreakingBossfightEntity.DATA_Nervs_Damage, false);
                           }

                           if (entity instanceof CreakingBossfightEntity) {
                              CreakingBossfightEntity _datEntSetI = (CreakingBossfightEntity)entity;
                              _datEntSetI.getEntityData().set(CreakingBossfightEntity.DATA_Cooldown, 1);
                           }

                           if (entity instanceof CreakingBossfightEntity) {
                              CreakingBossfightEntity _datEntSetL = (CreakingBossfightEntity)entity;
                              _datEntSetL.getEntityData().set(CreakingBossfightEntity.DATA_Attacking, false);
                           }
                        }
                     }

                     label684: {
                        if (entity instanceof CreakingBossfightEntity) {
                           CreakingBossfightEntity _datEntL106 = (CreakingBossfightEntity)entity;
                           if (_datEntL106.getEntityData().get(CreakingBossfightEntity.DATA_Cealing)) {
                              var10000 = 1;
                              break label684;
                           }
                        }

                        var10000 = 0;
                     }

                     if (var10000 != 0) {
                        Vec3 _center5 = new Vec3(x, y, z);

                        for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center5, _center5)).inflate(30.0D), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center5))).toList()) {
                           if (entityiterator instanceof Player) {
                              if (world instanceof ServerLevel) {
                                 ServerLevel _level = (ServerLevel)world;
                                 ((net.minecraft.server.level.ServerLevel)_level).sendParticles((SimpleParticleType)CkParticles.BLOCKOFKEEPINGPARTICLES.get(), entityiterator.getX(), entityiterator.getY(), entityiterator.getZ(), Mth.nextInt(RandomSource.create(), 10, 15), 0.8D, 0.1D, 0.8D, 0.0D);
                              }

                              if (entityiterator instanceof LivingEntity) {
                                 LivingEntity _entity = (LivingEntity)entityiterator;
                                 if (!_entity.level().isClientSide()) {
                                    _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 4, false, false));
                                 }
                              }

                              if (world instanceof Level) {
                                 Level _pm7 = (Level)world;
                                 if (!_pm7.isClientSide()) {
                                    _pm7.playSound((Player)null, BlockPos.containing(entityiterator.getX(), entityiterator.getY(), entityiterator.getZ()), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_creaking_boss_teleport1")), SoundSource.NEUTRAL, 0.8F, 1.0F);
                                 } else {
                                    _pm7.playLocalSound(entityiterator.getX(), entityiterator.getY(), entityiterator.getZ(), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_creaking_boss_teleport1")), SoundSource.NEUTRAL, 0.8F, 1.0F, false);
                                 }
                              }
                           }
                        }

                        if (entity instanceof CreakingBossfightEntity) {
                           CreakingBossfightEntity _datEntSetL = (CreakingBossfightEntity)entity;
                           _datEntSetL.getEntityData().set(CreakingBossfightEntity.DATA_Cealing, false);
                        }

                        if (entity instanceof CreakingBossfightEntity) {
                           CreakingBossfightEntity _datEntSetI = (CreakingBossfightEntity)entity;
                           _datEntSetI.getEntityData().set(CreakingBossfightEntity.DATA_Cooldown, 1);
                        }

                        if (entity instanceof CreakingBossfightEntity) {
                           CreakingBossfightEntity _datEntSetL = (CreakingBossfightEntity)entity;
                           _datEntSetL.getEntityData().set(CreakingBossfightEntity.DATA_Attacking, false);
                        }
                     }

                     label671: {
                        if (entity instanceof CreakingBossfightEntity) {
                           CreakingBossfightEntity _datEntL122 = (CreakingBossfightEntity)entity;
                           if (_datEntL122.getEntityData().get(CreakingBossfightEntity.DATA_Spawnin_Mobs)) {
                              var10000 = 1;
                              break label671;
                           }
                        }

                        var10000 = 0;
                     }

                     if (var10000 != 0) {
                        for(int index0 = 0; index0 < Mth.nextInt(RandomSource.create(), 0, 2); ++index0) {
                           double var43 = x + (double)Mth.nextInt(RandomSource.create(), (int)Math.min(-5.0D, Math.max(x, -15.0D)), (int)Math.min(5.0D, Math.max(x, 15.0D)));
                           double var45 = y + (double)Mth.nextInt(RandomSource.create(), (int)Math.min(-5.0D, Math.max(y, -15.0D)), (int)Math.min(5.0D, Math.max(y, 15.0D)));
                           double var44 = z + (double)Mth.nextInt(RandomSource.create(), (int)Math.min(-5.0D, Math.max(z, -15.0D)), (int)Math.min(5.0D, Math.max(z, 15.0D)));
                           if (world.isEmptyBlock(BlockPos.containing(var43, var45, var44)) && world.isEmptyBlock(BlockPos.containing(var43, var45 + 1.0D, var44)) && world.isEmptyBlock(BlockPos.containing(var43, var45 + 2.0D, var44)) && world.getBlockState(BlockPos.containing(var43, var45 - 1.0D, var44)).canOcclude() && world.getBlockState(BlockPos.containing(var43, var45 - 1.0D, var44)).getBlock() != CkBlocks.PALE_LEAVES.get()) {
                              if (Math.random() < 0.5D) {
                                 if (world instanceof ServerLevel) {
                                    ServerLevel _level = (ServerLevel)world;
                                    Entity entityToSpawn = ((EntityType)CkEntities.CREAKING.get()).spawn(_level, BlockPos.containing(var43, var45, var44), MobSpawnType.MOB_SUMMONED);
                                    if (entityToSpawn != null) {
                                    }
                                 }

                                 if ((Entity)world.getEntitiesOfClass(CreakingEntity.class, AABB.ofSize(new Vec3(var43, var45, var44), 4.0D, 4.0D, 4.0D), (e) -> true).stream().sorted(((new Object() {
                                    Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                                       return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
                                    }
                                 })).compareDistOf(var43, var45, var44)).findFirst().orElse(null) instanceof CreakingEntity) {
                                    ((CreakingEntity)((Entity)world.getEntitiesOfClass(CreakingEntity.class, AABB.ofSize(new Vec3(var43, var45, var44), 4.0D, 4.0D, 4.0D), (e) -> true).stream().sorted(((new Object() {
                                       Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                                          return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
                                       }
                                    })).compareDistOf(var43, var45, var44)).findFirst().orElse(null))).setAnimation("animation.creaking.spawn");
                                 }

                                 Entity var167 = (Entity)world.getEntitiesOfClass(CreakingEntity.class, AABB.ofSize(new Vec3(var43, var45, var44), 4.0D, 4.0D, 4.0D), (e) -> true).stream().sorted(((new Object() {
                                    Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                                       return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
                                    }
                                 })).compareDistOf(var43, var45, var44)).findFirst().orElse(null);
                                 if (var167 instanceof CreakingEntity) {
                                    CreakingEntity _datEntSetI = (CreakingEntity)var167;
                                    _datEntSetI.getEntityData().set(CreakingEntity.DATA_X_Block, (int)entity.getX());
                                 }

                                 var167 = (Entity)world.getEntitiesOfClass(CreakingEntity.class, AABB.ofSize(new Vec3(var43, var45, var44), 4.0D, 4.0D, 4.0D), (e) -> true).stream().sorted(((new Object() {
                                    Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                                       return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
                                    }
                                 })).compareDistOf(var43, var45, var44)).findFirst().orElse(null);
                                 if (var167 instanceof CreakingEntity) {
                                    CreakingEntity _datEntSetI = (CreakingEntity)var167;
                                    _datEntSetI.getEntityData().set(CreakingEntity.DATA_Y_Block, (int)(entity.getY() + 2.0D));
                                 }

                                 var167 = (Entity)world.getEntitiesOfClass(CreakingEntity.class, AABB.ofSize(new Vec3(var43, var45, var44), 4.0D, 4.0D, 4.0D), (e) -> true).stream().sorted(((new Object() {
                                    Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                                       return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
                                    }
                                 })).compareDistOf(var43, var45, var44)).findFirst().orElse(null);
                                 if (var167 instanceof CreakingEntity) {
                                    CreakingEntity _datEntSetI = (CreakingEntity)var167;
                                    _datEntSetI.getEntityData().set(CreakingEntity.DATA_Z_Block, (int)entity.getZ());
                                 }

                                 var167 = (Entity)world.getEntitiesOfClass(CreakingEntity.class, AABB.ofSize(new Vec3(var43, var45, var44), 4.0D, 4.0D, 4.0D), (e) -> true).stream().sorted(((new Object() {
                                    Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                                       return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
                                    }
                                 })).compareDistOf(var43, var45, var44)).findFirst().orElse(null);
                                 if (var167 instanceof CreakingEntity) {
                                    CreakingEntity _datEntSetL = (CreakingEntity)var167;
                                    _datEntSetL.getEntityData().set(CreakingEntity.DATA_Spawning, true);
                                 }

                                 var167 = (Entity)world.getEntitiesOfClass(CreakingEntity.class, AABB.ofSize(new Vec3(var43, var45, var44), 4.0D, 4.0D, 4.0D), (e) -> true).stream().sorted(((new Object() {
                                    Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                                       return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
                                    }
                                 })).compareDistOf(var43, var45, var44)).findFirst().orElse(null);
                                 if (var167 instanceof CreakingEntity) {
                                    CreakingEntity _datEntSetL = (CreakingEntity)var167;
                                    _datEntSetL.getEntityData().set(CreakingEntity.DATA_Boss_Fight, true);
                                 }

                                 if (entity instanceof CreakingBossfightEntity) {
                                    CreakingBossfightEntity _datEntSetL = (CreakingBossfightEntity)entity;
                                    _datEntSetL.getEntityData().set(CreakingBossfightEntity.DATA_Spawnin_Mobs, false);
                                 }

                                 if (entity instanceof CreakingBossfightEntity) {
                                    CreakingBossfightEntity _datEntSetI = (CreakingBossfightEntity)entity;
                                    _datEntSetI.getEntityData().set(CreakingBossfightEntity.DATA_Cooldown, 1);
                                 }

                                 if (entity instanceof CreakingBossfightEntity) {
                                    CreakingBossfightEntity _datEntSetL = (CreakingBossfightEntity)entity;
                                    _datEntSetL.getEntityData().set(CreakingBossfightEntity.DATA_Attacking, false);
                                 }
                              } else if (Math.random() < 0.4D) {
                                 if (world instanceof ServerLevel) {
                                    ServerLevel _level = (ServerLevel)world;
                                    Entity entityToSpawn = ((EntityType)CkEntities.CREAKING_TALL.get()).spawn(_level, BlockPos.containing(var43, var45, var44), MobSpawnType.MOB_SUMMONED);
                                    if (entityToSpawn != null) {
                                    }
                                 }

                                 if ((Entity)world.getEntitiesOfClass(CreakingTallEntity.class, AABB.ofSize(new Vec3(var43, var45, var44), 4.0D, 4.0D, 4.0D), (e) -> true).stream().sorted(((new Object() {
                                    Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                                       return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
                                    }
                                 })).compareDistOf(var43, var45, var44)).findFirst().orElse(null) instanceof CreakingTallEntity) {
                                    ((CreakingTallEntity)((Entity)world.getEntitiesOfClass(CreakingTallEntity.class, AABB.ofSize(new Vec3(var43, var45, var44), 4.0D, 4.0D, 4.0D), (e) -> true).stream().sorted(((new Object() {
                                       Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                                          return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
                                       }
                                    })).compareDistOf(var43, var45, var44)).findFirst().orElse(null))).setAnimation("animation.creaking_tall.spawn");
                                 }

                                 Entity var173 = (Entity)world.getEntitiesOfClass(CreakingTallEntity.class, AABB.ofSize(new Vec3(var43, var45, var44), 4.0D, 4.0D, 4.0D), (e) -> true).stream().sorted(((new Object() {
                                    Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                                       return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
                                    }
                                 })).compareDistOf(var43, var45, var44)).findFirst().orElse(null);
                                 if (var173 instanceof CreakingTallEntity) {
                                    CreakingTallEntity _datEntSetI = (CreakingTallEntity)var173;
                                    _datEntSetI.getEntityData().set(CreakingTallEntity.DATA_X_Block, (int)entity.getX());
                                 }

                                 var173 = (Entity)world.getEntitiesOfClass(CreakingTallEntity.class, AABB.ofSize(new Vec3(var43, var45, var44), 4.0D, 4.0D, 4.0D), (e) -> true).stream().sorted(((new Object() {
                                    Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                                       return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
                                    }
                                 })).compareDistOf(var43, var45, var44)).findFirst().orElse(null);
                                 if (var173 instanceof CreakingTallEntity) {
                                    CreakingTallEntity _datEntSetI = (CreakingTallEntity)var173;
                                    _datEntSetI.getEntityData().set(CreakingTallEntity.DATA_Y_Block, (int)(entity.getY() + 2.0D));
                                 }

                                 var173 = (Entity)world.getEntitiesOfClass(CreakingTallEntity.class, AABB.ofSize(new Vec3(var43, var45, var44), 4.0D, 4.0D, 4.0D), (e) -> true).stream().sorted(((new Object() {
                                    Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                                       return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
                                    }
                                 })).compareDistOf(var43, var45, var44)).findFirst().orElse(null);
                                 if (var173 instanceof CreakingTallEntity) {
                                    CreakingTallEntity _datEntSetI = (CreakingTallEntity)var173;
                                    _datEntSetI.getEntityData().set(CreakingTallEntity.DATA_Z_Block, (int)entity.getZ());
                                 }

                                 var173 = (Entity)world.getEntitiesOfClass(CreakingTallEntity.class, AABB.ofSize(new Vec3(var43, var45, var44), 4.0D, 4.0D, 4.0D), (e) -> true).stream().sorted(((new Object() {
                                    Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                                       return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
                                    }
                                 })).compareDistOf(var43, var45, var44)).findFirst().orElse(null);
                                 if (var173 instanceof CreakingTallEntity) {
                                    CreakingTallEntity _datEntSetL = (CreakingTallEntity)var173;
                                    _datEntSetL.getEntityData().set(CreakingTallEntity.DATA_Spawning, true);
                                 }

                                 var173 = (Entity)world.getEntitiesOfClass(CreakingEntity.class, AABB.ofSize(new Vec3(var43, var45, var44), 4.0D, 4.0D, 4.0D), (e) -> true).stream().sorted(((new Object() {
                                    Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                                       return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
                                    }
                                 })).compareDistOf(var43, var45, var44)).findFirst().orElse(null);
                                 if (var173 instanceof CreakingTallEntity) {
                                    CreakingTallEntity _datEntSetL = (CreakingTallEntity)var173;
                                    _datEntSetL.getEntityData().set(CreakingTallEntity.DATA_Boss_Fight, true);
                                 }

                                 if (entity instanceof CreakingBossfightEntity) {
                                    CreakingBossfightEntity _datEntSetL = (CreakingBossfightEntity)entity;
                                    _datEntSetL.getEntityData().set(CreakingBossfightEntity.DATA_Spawnin_Mobs, false);
                                 }

                                 if (entity instanceof CreakingBossfightEntity) {
                                    CreakingBossfightEntity _datEntSetI = (CreakingBossfightEntity)entity;
                                    _datEntSetI.getEntityData().set(CreakingBossfightEntity.DATA_Cooldown, 1);
                                 }

                                 if (entity instanceof CreakingBossfightEntity) {
                                    CreakingBossfightEntity _datEntSetL = (CreakingBossfightEntity)entity;
                                    _datEntSetL.getEntityData().set(CreakingBossfightEntity.DATA_Attacking, false);
                                 }
                              } else {
                                 if (world instanceof ServerLevel) {
                                    ServerLevel _level = (ServerLevel)world;
                                    Entity entityToSpawn = ((EntityType)CkEntities.CREAKING_HOLD.get()).spawn(_level, BlockPos.containing(var43, var45, var44), MobSpawnType.MOB_SUMMONED);
                                    if (entityToSpawn != null) {
                                    }
                                 }

                                 if ((Entity)world.getEntitiesOfClass(CreakingHoldEntity.class, AABB.ofSize(new Vec3(var43, var45, var44), 4.0D, 4.0D, 4.0D), (e) -> true).stream().sorted(((new Object() {
                                    Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                                       return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
                                    }
                                 })).compareDistOf(var43, var45, var44)).findFirst().orElse(null) instanceof CreakingHoldEntity) {
                                    ((CreakingHoldEntity)((Entity)world.getEntitiesOfClass(CreakingHoldEntity.class, AABB.ofSize(new Vec3(var43, var45, var44), 4.0D, 4.0D, 4.0D), (e) -> true).stream().sorted(((new Object() {
                                       Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                                          return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
                                       }
                                    })).compareDistOf(var43, var45, var44)).findFirst().orElse(null))).setAnimation("animation.creaking.spawn");
                                 }

                                 Entity var179 = (Entity)world.getEntitiesOfClass(CreakingHoldEntity.class, AABB.ofSize(new Vec3(var43, var45, var44), 4.0D, 4.0D, 4.0D), (e) -> true).stream().sorted(((new Object() {
                                    Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                                       return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
                                    }
                                 })).compareDistOf(var43, var45, var44)).findFirst().orElse(null);
                                 if (var179 instanceof CreakingHoldEntity) {
                                    CreakingHoldEntity _datEntSetI = (CreakingHoldEntity)var179;
                                    _datEntSetI.getEntityData().set(CreakingHoldEntity.DATA_X_Block, (int)entity.getX());
                                 }

                                 var179 = (Entity)world.getEntitiesOfClass(CreakingHoldEntity.class, AABB.ofSize(new Vec3(var43, var45, var44), 4.0D, 4.0D, 4.0D), (e) -> true).stream().sorted(((new Object() {
                                    Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                                       return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
                                    }
                                 })).compareDistOf(var43, var45, var44)).findFirst().orElse(null);
                                 if (var179 instanceof CreakingHoldEntity) {
                                    CreakingHoldEntity _datEntSetI = (CreakingHoldEntity)var179;
                                    _datEntSetI.getEntityData().set(CreakingHoldEntity.DATA_Y_Block, (int)(entity.getY() + 2.0D));
                                 }

                                 var179 = (Entity)world.getEntitiesOfClass(CreakingHoldEntity.class, AABB.ofSize(new Vec3(var43, var45, var44), 4.0D, 4.0D, 4.0D), (e) -> true).stream().sorted(((new Object() {
                                    Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                                       return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
                                    }
                                 })).compareDistOf(var43, var45, var44)).findFirst().orElse(null);
                                 if (var179 instanceof CreakingHoldEntity) {
                                    CreakingHoldEntity _datEntSetI = (CreakingHoldEntity)var179;
                                    _datEntSetI.getEntityData().set(CreakingHoldEntity.DATA_Z_Block, (int)entity.getZ());
                                 }

                                 var179 = (Entity)world.getEntitiesOfClass(CreakingHoldEntity.class, AABB.ofSize(new Vec3(var43, var45, var44), 4.0D, 4.0D, 4.0D), (e) -> true).stream().sorted(((new Object() {
                                    Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                                       return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
                                    }
                                 })).compareDistOf(var43, var45, var44)).findFirst().orElse(null);
                                 if (var179 instanceof CreakingHoldEntity) {
                                    CreakingHoldEntity _datEntSetL = (CreakingHoldEntity)var179;
                                    _datEntSetL.getEntityData().set(CreakingHoldEntity.DATA_Spawning, true);
                                 }

                                 var179 = (Entity)world.getEntitiesOfClass(CreakingEntity.class, AABB.ofSize(new Vec3(var43, var45, var44), 4.0D, 4.0D, 4.0D), (e) -> true).stream().sorted(((new Object() {
                                    Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                                       return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
                                    }
                                 })).compareDistOf(var43, var45, var44)).findFirst().orElse(null);
                                 if (var179 instanceof CreakingHoldEntity) {
                                    CreakingHoldEntity _datEntSetL = (CreakingHoldEntity)var179;
                                    _datEntSetL.getEntityData().set(CreakingHoldEntity.DATA_Boss_fight, true);
                                 }

                                 if (entity instanceof CreakingBossfightEntity) {
                                    CreakingBossfightEntity _datEntSetL = (CreakingBossfightEntity)entity;
                                    _datEntSetL.getEntityData().set(CreakingBossfightEntity.DATA_Spawnin_Mobs, false);
                                 }

                                 if (entity instanceof CreakingBossfightEntity) {
                                    CreakingBossfightEntity _datEntSetI = (CreakingBossfightEntity)entity;
                                    _datEntSetI.getEntityData().set(CreakingBossfightEntity.DATA_Cooldown, 1);
                                 }

                                 if (entity instanceof CreakingBossfightEntity) {
                                    CreakingBossfightEntity _datEntSetL = (CreakingBossfightEntity)entity;
                                    _datEntSetL.getEntityData().set(CreakingBossfightEntity.DATA_Attacking, false);
                                 }
                              }
                           }
                        }
                     }
                  }

                  if (entity instanceof CreakingBossfightEntity) {
                     CreakingBossfightEntity _datEntI = (CreakingBossfightEntity)entity;
                     var10000 = _datEntI.getEntityData().get(CreakingBossfightEntity.DATA_Cooldown);
                  } else {
                     var10000 = 0;
                  }

                  if (var10000 > 0) {
                     if (entity instanceof CreakingBossfightEntity) {
                        CreakingBossfightEntity _datEntI = (CreakingBossfightEntity)entity;
                        var10000 = _datEntI.getEntityData().get(CreakingBossfightEntity.DATA_Cooldown);
                     } else {
                        var10000 = 0;
                     }

                     if (var10000 < 50 && entity instanceof CreakingBossfightEntity) {
                        CreakingBossfightEntity _datEntSetI = (CreakingBossfightEntity)entity;
                        SynchedEntityData var210 = _datEntSetI.getEntityData();
                        EntityDataAccessor var10001 = CreakingBossfightEntity.DATA_Cooldown;
                        int var10002;
                        if (entity instanceof CreakingBossfightEntity) {
                           CreakingBossfightEntity _datEntI = (CreakingBossfightEntity)entity;
                           var10002 = _datEntI.getEntityData().get(CreakingBossfightEntity.DATA_Cooldown);
                        } else {
                           var10002 = 0;
                        }

                        var210.set(var10001, var10002 + 1);
                     }
                  }

                  if (entity instanceof CreakingBossfightEntity) {
                     CreakingBossfightEntity _datEntI = (CreakingBossfightEntity)entity;
                     var10000 = _datEntI.getEntityData().get(CreakingBossfightEntity.DATA_Cooldown);
                  } else {
                     var10000 = 0;
                  }

                  if (var10000 == 50 && entity instanceof CreakingBossfightEntity) {
                     CreakingBossfightEntity _datEntSetI = (CreakingBossfightEntity)entity;
                     _datEntSetI.getEntityData().set(CreakingBossfightEntity.DATA_Cooldown, 0);
                  }
               }
            }
         }

         label658: {
            if (entity instanceof CreakingBossfightEntity) {
               CreakingBossfightEntity _datEntL202 = (CreakingBossfightEntity)entity;
               if (_datEntL202.getEntityData().get(CreakingBossfightEntity.DATA_Locating)) {
                  var10000 = 1;
                  break label658;
               }
            }

            var10000 = 0;
         }

         if (var10000 != 0) {
            if (entity instanceof LivingEntity) {
               LivingEntity _entity = (LivingEntity)entity;
               if (!_entity.level().isClientSide()) {
                  _entity.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 60, 1, false, false));
               }
            }

            if (!world.getEntitiesOfClass(BossHitentityEntity.class, AABB.ofSize(new Vec3(x, y + 3.5D, z), 6.0D, 6.0D, 6.0D), (e) -> true).isEmpty() && !((Entity)world.getEntitiesOfClass(BossHitentityEntity.class, AABB.ofSize(new Vec3(x, y + 3.5D, z), 6.0D, 6.0D, 6.0D), (e) -> true).stream().sorted(((new Object() {
               Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                  return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
               }
            })).compareDistOf(x, y + 3.5D, z)).findFirst().orElse(null)).level().isClientSide()) {
               ((Entity)world.getEntitiesOfClass(BossHitentityEntity.class, AABB.ofSize(new Vec3(x, y + 3.5D, z), 6.0D, 6.0D, 6.0D), (e) -> true).stream().sorted(((new Object() {
                  Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                     return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
                  }
               })).compareDistOf(x, y + 3.5D, z)).findFirst().orElse(null)).discard();
            }

            if (entity instanceof LivingEntity) {
               LivingEntity _livEnt207 = (LivingEntity)entity;
               if (_livEnt207.hasEffect(MobEffects.INVISIBILITY)) {
                  double var40 = entity.getX() + (double)Mth.nextInt(RandomSource.create(), -8, 8);
                  double var42 = entity.getZ() + (double)Mth.nextInt(RandomSource.create(), -3, 3);
                  double var41 = entity.getY() + (double)Mth.nextInt(RandomSource.create(), -8, 8);
                  if (world.isEmptyBlock(BlockPos.containing(var40, var41, var42)) && world.isEmptyBlock(BlockPos.containing(var40, var41 + 1.0D, var42)) && world.isEmptyBlock(BlockPos.containing(var40, var41 + 2.0D, var42)) && world.isEmptyBlock(BlockPos.containing(var40, var41 + 3.0D, var42)) && world.getBlockState(BlockPos.containing(var40, var41 - 1.0D, var42)).canOcclude() && world.getBlockState(BlockPos.containing(var40, var41 - 1.0D, var42)).getBlock() != CkBlocks.PALE_LEAVES.get()) {
                     entity.teleportTo(var40, var41, var42);
                     if (entity instanceof ServerPlayer) {
                        ServerPlayer _serverPlayer = (ServerPlayer)entity;
                        _serverPlayer.connection.teleport(var40, var41, var42, entity.getYRot(), entity.getXRot());
                     }

                     if (Math.random() < 0.4D) {
                        if (world instanceof Level) {
                           Level _pm8 = (Level)world;
                           if (!_pm8.isClientSide()) {
                              _pm8.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_creaking_boss_teleport1")), SoundSource.NEUTRAL, 1.0F, 1.0F);
                           } else {
                              _pm8.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_creaking_boss_teleport1")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
                           }
                        }
                     } else if (world instanceof Level) {
                        Level _pm9 = (Level)world;
                        if (!_pm9.isClientSide()) {
                           _pm9.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_creaking_boss_teleport2")), SoundSource.NEUTRAL, 1.0F, 1.0F);
                        } else {
                           _pm9.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_creaking_boss_teleport2")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
                        }
                     }

                     if (entity instanceof LivingEntity) {
                        LivingEntity _entity = (LivingEntity)entity;
                        _entity.removeEffect(MobEffects.INVISIBILITY);
                     }

                     if (entity instanceof CreakingBossfightEntity) {
                        CreakingBossfightEntity _datEntSetL = (CreakingBossfightEntity)entity;
                        _datEntSetL.getEntityData().set(CreakingBossfightEntity.DATA_Locating, false);
                     }

                     if (world instanceof ServerLevel) {
                        ServerLevel _level = (ServerLevel)world;
                        Entity entityToSpawn = ((EntityType)CkEntities.BOSS_HITENTITY.get()).spawn(_level, BlockPos.containing(entity.getX(), entity.getY() + 3.5D, entity.getZ()), MobSpawnType.MOB_SUMMONED);
                        if (entityToSpawn != null) {
                        }
                     }

                     if (!world.getEntitiesOfClass(BossHitentityEntity.class, AABB.ofSize(new Vec3(entity.getX(), entity.getY() + 3.0D, entity.getZ()), 10.0D, 10.0D, 10.0D), (e) -> true).isEmpty()) {
                        Entity var66 = (Entity)world.getEntitiesOfClass(BossHitentityEntity.class, AABB.ofSize(new Vec3(entity.getX(), entity.getY() + 3.0D, entity.getZ()), 10.0D, 10.0D, 10.0D), (e) -> true).stream().sorted(((new Object() {
                           Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                              return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
                           }
                        })).compareDistOf(entity.getX(), entity.getY() + 3.0D, entity.getZ())).findFirst().orElse(null);
                        if (var66 instanceof LivingEntity) {
                           LivingEntity _entity = (LivingEntity)var66;
                           _entity.setHealth((float)TheCreakingForestModVariables.MapVariables.get(world).boss_damage);
                        }
                     }
                  }
               }
            }
         }

         Vec3 _center6 = new Vec3(x, y, z);

         for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center6, _center6)).inflate(30.0D), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center6))).toList()) {
            if (entityiterator instanceof CreakingEntity) {
               label648: {
                  if (entityiterator instanceof CreakingEntity) {
                     CreakingEntity _datEntL240 = (CreakingEntity)entityiterator;
                     if (_datEntL240.getEntityData().get(CreakingEntity.DATA_Boss_Fight)) {
                        var10000 = 1;
                        break label648;
                     }
                  }

                  var10000 = 0;
               }

               if (var10000 != 0) {
                  if (entityiterator instanceof CreakingEntity) {
                     CreakingEntity _datEntSetI = (CreakingEntity)entityiterator;
                     _datEntSetI.getEntityData().set(CreakingEntity.DATA_X_Block, (int)entity.getX());
                  }

                  if (entityiterator instanceof CreakingEntity) {
                     CreakingEntity _datEntSetI = (CreakingEntity)entityiterator;
                     _datEntSetI.getEntityData().set(CreakingEntity.DATA_Y_Block, (int)(entity.getY() + 2.0D));
                  }

                  if (entityiterator instanceof CreakingEntity) {
                     CreakingEntity _datEntSetI = (CreakingEntity)entityiterator;
                     _datEntSetI.getEntityData().set(CreakingEntity.DATA_Z_Block, (int)entity.getZ());
                  }
               }
            }

            if (entityiterator instanceof CreakingTallEntity) {
               label641: {
                  if (entityiterator instanceof CreakingTallEntity) {
                     CreakingTallEntity _datEntL248 = (CreakingTallEntity)entityiterator;
                     if (_datEntL248.getEntityData().get(CreakingTallEntity.DATA_Boss_Fight)) {
                        var10000 = 1;
                        break label641;
                     }
                  }

                  var10000 = 0;
               }

               if (var10000 != 0) {
                  if (entityiterator instanceof CreakingTallEntity) {
                     CreakingTallEntity _datEntSetI = (CreakingTallEntity)entityiterator;
                     _datEntSetI.getEntityData().set(CreakingTallEntity.DATA_X_Block, (int)entity.getX());
                  }

                  if (entityiterator instanceof CreakingTallEntity) {
                     CreakingTallEntity _datEntSetI = (CreakingTallEntity)entityiterator;
                     _datEntSetI.getEntityData().set(CreakingTallEntity.DATA_Y_Block, (int)(entity.getY() + 2.0D));
                  }

                  if (entityiterator instanceof CreakingTallEntity) {
                     CreakingTallEntity _datEntSetI = (CreakingTallEntity)entityiterator;
                     _datEntSetI.getEntityData().set(CreakingTallEntity.DATA_Z_Block, (int)entity.getZ());
                  }
               }
            }

            if (entityiterator instanceof CreakingHoldEntity) {
               label635: {
                  if (entityiterator instanceof CreakingHoldEntity) {
                     CreakingHoldEntity _datEntL256 = (CreakingHoldEntity)entityiterator;
                     if (_datEntL256.getEntityData().get(CreakingHoldEntity.DATA_Boss_fight)) {
                        var10000 = 1;
                        break label635;
                     }
                  }

                  var10000 = 0;
               }

               if (var10000 != 0) {
                  if (entityiterator instanceof CreakingHoldEntity) {
                     CreakingHoldEntity _datEntSetI = (CreakingHoldEntity)entityiterator;
                     _datEntSetI.getEntityData().set(CreakingHoldEntity.DATA_X_Block, (int)entity.getX());
                  }

                  if (entityiterator instanceof CreakingHoldEntity) {
                     CreakingHoldEntity _datEntSetI = (CreakingHoldEntity)entityiterator;
                     _datEntSetI.getEntityData().set(CreakingHoldEntity.DATA_Y_Block, (int)(entity.getY() + 2.0D));
                  }

                  if (entityiterator instanceof CreakingHoldEntity) {
                     CreakingHoldEntity _datEntSetI = (CreakingHoldEntity)entityiterator;
                     _datEntSetI.getEntityData().set(CreakingHoldEntity.DATA_Z_Block, (int)entity.getZ());
                  }
               }
            }
         }

         Vec3 _center7 = new Vec3(x, entity.getY() + 3.5D, z);

         for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center7, _center7)).inflate(3.0D), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center7))).toList()) {
            if (entityiterator instanceof BossHitentityEntity) {
               entityiterator.teleportTo(entity.getX(), entity.getY() + 3.5D, entity.getZ());
               if (entityiterator instanceof ServerPlayer) {
                  ServerPlayer _serverPlayer = (ServerPlayer)entityiterator;
                  _serverPlayer.connection.teleport(entity.getX(), entity.getY() + 3.5D, entity.getZ(), entityiterator.getYRot(), entityiterator.getXRot());
               }
            }
         }

      }
   }
}
