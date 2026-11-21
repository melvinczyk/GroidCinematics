package com.groid.cinematics.added.creaking.procedures;

import java.util.Comparator;
import com.groid.cinematics.added.creaking.entity.CreakingEntity;
import com.groid.cinematics.added.creaking.entity.CreakingHoldEntity;
import com.groid.cinematics.added.creaking.entity.CreakingTallEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraftforge.registries.ForgeRegistries;

public class CreakingonentitytickupdateProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         int var10000;
         label590: {
            boolean stop = false;
            boolean Find = false;
            double yaw = 0.0D;
            if (entity instanceof CreakingEntity) {
               CreakingEntity _datEntL0 = (CreakingEntity)entity;
               if (_datEntL0.getEntityData().get(CreakingEntity.DATA_Spawning)) {
                  var10000 = 1;
                  break label590;
               }
            }

            var10000 = 0;
         }

         if ((var10000 == 0)) {
            label582: {
               if (entity instanceof CreakingTallEntity) {
                  CreakingTallEntity _datEntL1 = (CreakingTallEntity)entity;
                  if (_datEntL1.getEntityData().get(CreakingTallEntity.DATA_Spawning)) {
                     var10000 = 1;
                     break label582;
                  }
               }

               var10000 = 0;
            }

            if ((var10000 == 0)) {
               label576: {
                  if (entity instanceof CreakingHoldEntity) {
                     CreakingHoldEntity _datEntL2 = (CreakingHoldEntity)entity;
                     if (_datEntL2.getEntityData().get(CreakingHoldEntity.DATA_Spawning)) {
                        var10000 = 1;
                        break label576;
                     }
                  }

                  var10000 = 0;
               }

               if ((var10000 == 0)) {
                  if (world.isEmptyBlock(BlockPos.containing(x, y - 0.1D, z))) {
                     entity.teleportTo(x, y - 0.1D, z);
                     if (entity instanceof ServerPlayer) {
                        ServerPlayer _serverPlayer = (ServerPlayer)entity;
                        _serverPlayer.connection.teleport(x, y - 0.1D, z, entity.getYRot(), entity.getXRot());
                     }
                  }

                  Vec3 _center0 = new Vec3(x, y, z);

                  for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center0, _center0)).inflate(25.0D), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center0))).toList()) {
                     if (entityiterator == (Entity)world.getEntitiesOfClass(Player.class, AABB.ofSize(new Vec3(x, y, z), 50.0D, 50.0D, 50.0D), (e) -> true).stream().sorted(((new Object() {
                        Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                           return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
                        }
                     })).compareDistOf(x, y, z)).findFirst().orElse(null)) {
                        label564: {
                           if (entity instanceof CreakingTallEntity) {
                              CreakingTallEntity _datEntL16 = (CreakingTallEntity)entity;
                              if (_datEntL16.getEntityData().get(CreakingTallEntity.DATA_Targeting)) {
                                 var10000 = 1;
                                 break label564;
                              }
                           }

                           var10000 = 0;
                        }

                        if ((var10000 == 0)) {
                           label558: {
                              if (entity instanceof CreakingHoldEntity) {
                                 CreakingHoldEntity _datEntL17 = (CreakingHoldEntity)entity;
                                 if (_datEntL17.getEntityData().get(CreakingHoldEntity.DATA_Hold)) {
                                    var10000 = 1;
                                    break label558;
                                 }
                              }

                              var10000 = 0;
                           }

                           if ((var10000 == 0)) {
                              label552: {
                                 if (entity instanceof CreakingHoldEntity) {
                                    CreakingHoldEntity _datEntL18 = (CreakingHoldEntity)entity;
                                    if (_datEntL18.getEntityData().get(CreakingHoldEntity.DATA_Wall_Climb)) {
                                       var10000 = 1;
                                       break label552;
                                    }
                                 }

                                 var10000 = 0;
                              }

                              if ((var10000 == 0)) {
                                 label546: {
                                    if (entity instanceof CreakingHoldEntity) {
                                       CreakingHoldEntity _datEntL19 = (CreakingHoldEntity)entity;
                                       if (_datEntL19.getEntityData().get(CreakingHoldEntity.DATA_Attack)) {
                                          var10000 = 1;
                                          break label546;
                                       }
                                    }

                                    var10000 = 0;
                                 }

                                 if ((var10000 == 0)) {
                                    label540: {
                                       if (entity instanceof CreakingHoldEntity) {
                                          CreakingHoldEntity _datEntL20 = (CreakingHoldEntity)entity;
                                          if (_datEntL20.getEntityData().get(CreakingHoldEntity.DATA_Stoped)) {
                                             var10000 = 1;
                                             break label540;
                                          }
                                       }

                                       var10000 = 0;
                                    }

                                    if ((var10000 == 0)) {
                                       label534: {
                                          if (entity instanceof CreakingEntity) {
                                             CreakingEntity _datEntL21 = (CreakingEntity)entity;
                                             if (_datEntL21.getEntityData().get(CreakingEntity.DATA_Stoped)) {
                                                var10000 = 1;
                                                break label534;
                                             }
                                          }

                                          var10000 = 0;
                                       }

                                       if ((var10000 == 0)) {
                                          label528: {
                                             if (entity instanceof CreakingTallEntity) {
                                                CreakingTallEntity _datEntL22 = (CreakingTallEntity)entity;
                                                if (_datEntL22.getEntityData().get(CreakingTallEntity.DATA_Stoped)) {
                                                   var10000 = 1;
                                                   break label528;
                                                }
                                             }

                                             var10000 = 0;
                                          }

                                          if ((var10000 == 0)) {
                                             if (world instanceof ServerLevel) {
                                                ServerLevel _level = (ServerLevel)world;
                                                _level.getServer().getCommands().performPrefixedCommand((new CommandSourceStack(CommandSource.NULL, new Vec3(x, y, z), Vec2.ZERO, _level, 4, "", Component.literal(""), _level.getServer(), (Entity)null)).withSuppressedOutput(), "execute as @e[type=!minecraft:player,type=!groidcinematics:ck_look_entity] at @s run tp @s ~ ~ ~ facing entity @p[distance=..40]");
                                             }

                                             if (((new Object() {
                                                public boolean checkGamemode(Entity _ent) {
                                                   if (_ent instanceof ServerPlayer _serverPlayer) {
                                                      return _serverPlayer.gameMode.getGameModeForPlayer() == GameType.SURVIVAL;
                                                   } else if (_ent.level().isClientSide() && _ent instanceof Player _player) {
                                                      return Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()) != null && Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()).getGameMode() == GameType.SURVIVAL;
                                                   } else {
                                                      return false;
                                                   }
                                                }
                                             })).checkGamemode(entityiterator) || ((new Object() {
                                                public boolean checkGamemode(Entity _ent) {
                                                   if (_ent instanceof ServerPlayer _serverPlayer) {
                                                      return _serverPlayer.gameMode.getGameModeForPlayer() == GameType.ADVENTURE;
                                                   } else if (_ent.level().isClientSide() && _ent instanceof Player _player) {
                                                      return Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()) != null && Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()).getGameMode() == GameType.ADVENTURE;
                                                   } else {
                                                      return false;
                                                   }
                                                }
                                             })).checkGamemode(entityiterator)) {
                                                if (entityiterator.getYRot() > entity.getYRot() - 80.0F && entityiterator.getYRot() < entity.getYRot() + 80.0F) {
                                                   if (entity instanceof CreakingEntity) {
                                                      CreakingEntity _datEntI = (CreakingEntity)entity;
                                                      var10000 = _datEntI.getEntityData().get(CreakingEntity.DATA_Prum_Radius);
                                                   } else {
                                                      var10000 = 0;
                                                   }

                                                   if (var10000 < 28) {
                                                      if (entity instanceof CreakingHoldEntity) {
                                                         CreakingHoldEntity _datEntI = (CreakingHoldEntity)entity;
                                                         var10000 = _datEntI.getEntityData().get(CreakingHoldEntity.DATA_Prum_Radius);
                                                      } else {
                                                         var10000 = 0;
                                                      }

                                                      if (var10000 < 28) {
                                                         if (entity instanceof CreakingTallEntity) {
                                                            CreakingTallEntity _datEntI = (CreakingTallEntity)entity;
                                                            var10000 = _datEntI.getEntityData().get(CreakingTallEntity.DATA_Prum_Radius);
                                                         } else {
                                                            var10000 = 0;
                                                         }

                                                         if (var10000 < 28) {
                                                            if (Math.random() < 0.02D && world instanceof Level) {
                                                               Level _pm1 = (Level)world;
                                                               if (!_pm1.isClientSide()) {
                                                                  _pm1.playSound((Player)null, BlockPos.containing(entity.getX(), entity.getY(), entity.getZ()), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_creaking_walk")), SoundSource.NEUTRAL, 0.2F, 1.0F);
                                                               } else {
                                                                  _pm1.playLocalSound(entity.getX(), entity.getY(), entity.getZ(), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_creaking_walk")), SoundSource.NEUTRAL, 0.2F, 1.0F, false);
                                                               }
                                                            }

                                                            label512: {
                                                               if (entity instanceof CreakingHoldEntity) {
                                                                  CreakingHoldEntity _datEntL37 = (CreakingHoldEntity)entity;
                                                                  if (_datEntL37.getEntityData().get(CreakingHoldEntity.DATA_Wall_Climb)) {
                                                                     var10000 = 1;
                                                                     break label512;
                                                                  }
                                                               }

                                                               var10000 = 0;
                                                            }

                                                            if ((var10000 == 0) && entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(2.0D)), Block.COLLIDER, Fluid.NONE, entity)).getType() == Type.BLOCK && entity instanceof CreakingHoldEntity) {
                                                               CreakingHoldEntity _datEntSetL = (CreakingHoldEntity)entity;
                                                               _datEntSetL.getEntityData().set(CreakingHoldEntity.DATA_Wall_Climb, true);
                                                            }

                                                            entity.getPersistentData().putBoolean("Moving", true);
                                                            if (entity instanceof Mob) {
                                                               Mob _entity = (Mob)entity;
                                                               if (entityiterator instanceof LivingEntity) {
                                                                  LivingEntity _ent = (LivingEntity)entityiterator;
                                                                  _entity.setTarget(_ent);
                                                               }
                                                            }

                                                            if (entity instanceof Mob) {
                                                               Mob _entity = (Mob)entity;
                                                               _entity.getNavigation().moveTo(entityiterator.getX(), entityiterator.getY(), entityiterator.getZ(), 1.2D);
                                                            }

                                                            if (!world.getEntitiesOfClass(Player.class, AABB.ofSize(new Vec3(x, y, z), 3.0D, 3.0D, 3.0D), (e) -> true).isEmpty()) {
                                                               if (!(entity instanceof CreakingHoldEntity)) {
                                                                  if (entity instanceof CreakingEntity) {
                                                                     ((CreakingEntity)entity).setAnimation("animation.creaking.attack");
                                                                  }

                                                                  if (entity instanceof CreakingTallEntity) {
                                                                     ((CreakingTallEntity)entity).setAnimation("animation.creaking_tall.attack");
                                                                  }

                                                                  entityiterator.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:ck_creaking_damage")))), 5.0F);
                                                                  if (!entity.getPersistentData().getBoolean("Attack_Sound")) {
                                                                     if (world instanceof Level) {
                                                                        Level _pm2 = (Level)world;
                                                                        if (!_pm2.isClientSide()) {
                                                                           _pm2.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_creaking_attack")), SoundSource.NEUTRAL, 0.6F, 1.0F);
                                                                        } else {
                                                                           _pm2.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_creaking_attack")), SoundSource.NEUTRAL, 0.6F, 1.0F, false);
                                                                        }
                                                                     }

                                                                     entity.getPersistentData().putBoolean("Attack_Sound", true);
                                                                  }
                                                               } else {
                                                                  if (entity instanceof CreakingHoldEntity) {
                                                                     CreakingHoldEntity _datEntSetL = (CreakingHoldEntity)entity;
                                                                     _datEntSetL.getEntityData().set(CreakingHoldEntity.DATA_Attack, true);
                                                                  }

                                                                  if (world instanceof ServerLevel) {
                                                                     ServerLevel _level = (ServerLevel)world;
                                                                     _level.getServer().getCommands().performPrefixedCommand((new CommandSourceStack(CommandSource.NULL, new Vec3(x, y, z), Vec2.ZERO, _level, 4, "", Component.literal(""), _level.getServer(), (Entity)null)).withSuppressedOutput(), "execute as @e[type=!minecraft:player,type=!groidcinematics:ck_look_entity] at @s run tp @s ~ ~ ~ facing entity @p[distance=..40]");
                                                                  }
                                                               }
                                                            } else if (entity.getPersistentData().getBoolean("Attack_Sound")) {
                                                               entity.getPersistentData().putBoolean("Attack_Sound", false);
                                                            }
                                                            continue;
                                                         }
                                                      }
                                                   }
                                                }

                                                entity.getPersistentData().putBoolean("Moving", false);
                                                if (entity instanceof LivingEntity) {
                                                   LivingEntity _pm3 = (LivingEntity)entity;
                                                   if (!_pm3.level().isClientSide()) {
                                                      _pm3.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 1, 40, false, false));
                                                   }
                                                }

                                                if (!world.getBlockState(BlockPos.containing(x, y - 1.0D, z)).isFaceSturdy(world, BlockPos.containing(x, y - 1.0D, z), Direction.UP)) {
                                                   entity.teleportTo(x, y - 1.0D, z);
                                                   if (entity instanceof ServerPlayer) {
                                                      ServerPlayer _serverPlayer = (ServerPlayer)entity;
                                                      _serverPlayer.connection.teleport(x, y - 1.0D, z, entity.getYRot(), entity.getXRot());
                                                   }
                                                }
                                             }
                                          }
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }

                  if (entity instanceof CreakingEntity) {
                     LivingEntity var113;
                     if (entity instanceof Mob) {
                        Mob _mobEnt = (Mob)entity;
                        var113 = _mobEnt.getTarget();
                     } else {
                        var113 = null;
                     }

                     if (var113 == null) {
                        int var114;
                        if (entity instanceof CreakingEntity) {
                           CreakingEntity _datEntI = (CreakingEntity)entity;
                           var114 = _datEntI.getEntityData().get(CreakingEntity.DATA_Prum_Radius);
                        } else {
                           var114 = 0;
                        }

                        if (var114 >= 27) {
                           if (entity instanceof Mob) {
                              Mob _entity = (Mob)entity;
                              PathNavigation var115 = _entity.getNavigation();
                              double var10001;
                              if (entity instanceof CreakingEntity) {
                                 CreakingEntity _datEntI = (CreakingEntity)entity;
                                 var10001 = (double)((Integer)_datEntI.getEntityData().get(CreakingEntity.DATA_X_Block)).intValue();
                              } else {
                                 var10001 = 0.0D;
                              }

                              double var10002 = entity.getY();
                              double var10003;
                              if (entity instanceof CreakingEntity) {
                                 CreakingEntity _datEntI = (CreakingEntity)entity;
                                 var10003 = (double)((Integer)_datEntI.getEntityData().get(CreakingEntity.DATA_Z_Block)).intValue();
                              } else {
                                 var10003 = 0.0D;
                              }

                              var115.moveTo(var10001, var10002, var10003, 1.0D);
                           }
                        } else if (entity instanceof Mob) {
                           Mob _entity = (Mob)entity;
                           _entity.getNavigation().stop();
                        }
                     }
                  }

                  if (entity instanceof CreakingHoldEntity) {
                     LivingEntity var116;
                     if (entity instanceof Mob) {
                        Mob _mobEnt = (Mob)entity;
                        var116 = _mobEnt.getTarget();
                     } else {
                        var116 = null;
                     }

                     if (var116 == null) {
                        int var117;
                        if (entity instanceof CreakingHoldEntity) {
                           CreakingHoldEntity _datEntI = (CreakingHoldEntity)entity;
                           var117 = _datEntI.getEntityData().get(CreakingHoldEntity.DATA_Prum_Radius);
                        } else {
                           var117 = 0;
                        }

                        if (var117 >= 27) {
                           if (entity instanceof Mob) {
                              Mob _entity = (Mob)entity;
                              PathNavigation var118 = _entity.getNavigation();
                              double var133;
                              if (entity instanceof CreakingHoldEntity) {
                                 CreakingHoldEntity _datEntI = (CreakingHoldEntity)entity;
                                 var133 = (double)((Integer)_datEntI.getEntityData().get(CreakingHoldEntity.DATA_X_Block)).intValue();
                              } else {
                                 var133 = 0.0D;
                              }

                              double var144 = entity.getY();
                              double var155;
                              if (entity instanceof CreakingHoldEntity) {
                                 CreakingHoldEntity _datEntI = (CreakingHoldEntity)entity;
                                 var155 = (double)((Integer)_datEntI.getEntityData().get(CreakingHoldEntity.DATA_Z_Block)).intValue();
                              } else {
                                 var155 = 0.0D;
                              }

                              var118.moveTo(var133, var144, var155, 1.0D);
                           }
                        } else if (entity instanceof Mob) {
                           Mob _entity = (Mob)entity;
                           _entity.getNavigation().stop();
                        }
                     }
                  }

                  if (entity instanceof CreakingTallEntity) {
                     LivingEntity var119;
                     if (entity instanceof Mob) {
                        Mob _mobEnt = (Mob)entity;
                        var119 = _mobEnt.getTarget();
                     } else {
                        var119 = null;
                     }

                     if (var119 == null) {
                        int var120;
                        if (entity instanceof CreakingTallEntity) {
                           CreakingTallEntity _datEntI = (CreakingTallEntity)entity;
                           var120 = _datEntI.getEntityData().get(CreakingTallEntity.DATA_Prum_Radius);
                        } else {
                           var120 = 0;
                        }

                        if (var120 >= 27) {
                           if (entity instanceof Mob) {
                              Mob _entity = (Mob)entity;
                              PathNavigation var121 = _entity.getNavigation();
                              double var134;
                              if (entity instanceof CreakingTallEntity) {
                                 CreakingTallEntity _datEntI = (CreakingTallEntity)entity;
                                 var134 = (double)((Integer)_datEntI.getEntityData().get(CreakingTallEntity.DATA_X_Block)).intValue();
                              } else {
                                 var134 = 0.0D;
                              }

                              double var145 = entity.getY();
                              double var156;
                              if (entity instanceof CreakingTallEntity) {
                                 CreakingTallEntity _datEntI = (CreakingTallEntity)entity;
                                 var156 = (double)((Integer)_datEntI.getEntityData().get(CreakingTallEntity.DATA_Z_Block)).intValue();
                              } else {
                                 var156 = 0.0D;
                              }

                              var121.moveTo(var134, var145, var156, 1.0D);
                           }
                        } else if (entity instanceof Mob) {
                           Mob _entity = (Mob)entity;
                           _entity.getNavigation().stop();
                        }
                     }
                  }

                  if (entity instanceof CreakingHoldEntity) {
                     label487: {
                        if (entity instanceof CreakingHoldEntity) {
                           CreakingHoldEntity _datEntL92 = (CreakingHoldEntity)entity;
                           if (_datEntL92.getEntityData().get(CreakingHoldEntity.DATA_Attack)) {
                              var10000 = 1;
                              break label487;
                           }
                        }

                        var10000 = 0;
                     }

                     if (var10000 != 0) {
                        if (entity instanceof LivingEntity) {
                           LivingEntity _entity = (LivingEntity)entity;
                           if (!_entity.level().isClientSide()) {
                              _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 1, 40, false, false));
                           }
                        }

                        entity.getPersistentData().putDouble("Ticks", entity.getPersistentData().getDouble("Ticks") + 1.0D);
                        if (entity.getPersistentData().getDouble("Ticks") == 15.0D) {
                           if (entity instanceof CreakingHoldEntity) {
                              ((CreakingHoldEntity)entity).setAnimation("animation.creaking_hold.attack");
                           }

                           Vec3 _center1 = new Vec3(x, y, z);

                           for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center1, _center1)).inflate(2.0D), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center1))).toList()) {
                              if (entityiterator == (Entity)world.getEntitiesOfClass(Player.class, AABB.ofSize(new Vec3(x, y, z), 4.0D, 4.0D, 4.0D), (e) -> true).stream().sorted(((new Object() {
                                 Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                                    return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
                                 }
                              })).compareDistOf(x, y, z)).findFirst().orElse(null)) {
                                 entityiterator.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:ck_creaking_damage")))), 4.0F);
                                 if (world instanceof Level) {
                                    Level _level = (Level)world;
                                    if (!_level.isClientSide()) {
                                       _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_creaking_attack_start")), SoundSource.NEUTRAL, 0.8F, 1.0F);
                                    } else {
                                       _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_creaking_attack_start")), SoundSource.NEUTRAL, 0.8F, 1.0F, false);
                                    }
                                 }
                              }
                           }
                        }

                        if (entity.getPersistentData().getDouble("Ticks") >= 18.0D) {
                           if (entity instanceof CreakingHoldEntity) {
                              ((CreakingHoldEntity)entity).setAnimation("animation.creaking_hold.attack");
                           }

                           Vec3 _center2 = new Vec3(x, y, z);

                           for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center2, _center2)).inflate(2.0D), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center2))).toList()) {
                              if (entityiterator == (Entity)world.getEntitiesOfClass(Player.class, AABB.ofSize(new Vec3(x, y, z), 4.0D, 4.0D, 4.0D), (e) -> true).stream().sorted(((new Object() {
                                 Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                                    return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
                                 }
                              })).compareDistOf(x, y, z)).findFirst().orElse(null)) {
                                 entityiterator.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:ck_creaking_damage")))), 4.0F);
                              }
                           }

                           if (entity instanceof CreakingHoldEntity) {
                              CreakingHoldEntity _datEntSetL = (CreakingHoldEntity)entity;
                              _datEntSetL.getEntityData().set(CreakingHoldEntity.DATA_Attack, false);
                           }

                           entity.getPersistentData().putDouble("Ticks", 0.0D);
                        }
                     }

                     label464: {
                        if (entity instanceof CreakingHoldEntity) {
                           CreakingHoldEntity _datEntL113 = (CreakingHoldEntity)entity;
                           if (_datEntL113.getEntityData().get(CreakingHoldEntity.DATA_Wall_Climb)) {
                              var10000 = 1;
                              break label464;
                           }
                        }

                        var10000 = 0;
                     }

                     if (var10000 != 0) {
                        if (entity instanceof LivingEntity) {
                           LivingEntity _pm4 = (LivingEntity)entity;
                           if (!_pm4.level().isClientSide()) {
                              _pm4.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 1, 40, false, false));
                           }
                        }

                        entity.getPersistentData().putDouble("ClimbTicks", entity.getPersistentData().getDouble("ClimbTicks") + 1.0D);
                        if (entity.getPersistentData().getDouble("ClimbTicks") == 1.0D && entity instanceof CreakingHoldEntity) {
                           ((CreakingHoldEntity)entity).setAnimation("animation.creaking_hold.climb");
                        }

                        if (entity.getPersistentData().getDouble("ClimbTicks") == 13.0D) {
                           entity.setDeltaMovement(new Vec3(entity.getLookAngle().x / 3.0D, 1.2D, entity.getLookAngle().z / 3.0D));
                        }

                        if (entity.getPersistentData().getDouble("ClimbTicks") == 28.0D) {
                           if (entity instanceof CreakingHoldEntity) {
                              CreakingHoldEntity _datEntSetL = (CreakingHoldEntity)entity;
                              _datEntSetL.getEntityData().set(CreakingHoldEntity.DATA_Wall_Climb, false);
                           }

                           entity.getPersistentData().putDouble("ClimbTicks", 0.0D);
                        }
                     }
                  }

                  if (entity instanceof CreakingEntity) {
                     if (entity instanceof CreakingEntity) {
                        CreakingEntity _datEntSetI = (CreakingEntity)entity;
                        SynchedEntityData var124 = _datEntSetI.getEntityData();
                        EntityDataAccessor var135 = CreakingEntity.DATA_X_radius;
                        int var146;
                        if (entity instanceof CreakingEntity) {
                           CreakingEntity _datEntI = (CreakingEntity)entity;
                           var146 = _datEntI.getEntityData().get(CreakingEntity.DATA_X_Block);
                        } else {
                           var146 = 0;
                        }

                        var124.set(var135, (int)((double)var146 - entity.getX()));
                     }

                     if (entity instanceof CreakingEntity) {
                        CreakingEntity _datEntSetI = (CreakingEntity)entity;
                        SynchedEntityData var125 = _datEntSetI.getEntityData();
                        EntityDataAccessor var136 = CreakingEntity.DATA_Z_radius;
                        int var147;
                        if (entity instanceof CreakingEntity) {
                           CreakingEntity _datEntI = (CreakingEntity)entity;
                           var147 = _datEntI.getEntityData().get(CreakingEntity.DATA_Z_Block);
                        } else {
                           var147 = 0;
                        }

                        var125.set(var136, (int)((double)var147 - entity.getZ()));
                     }

                     if (entity instanceof CreakingEntity) {
                        CreakingEntity _datEntSetI = (CreakingEntity)entity;
                        SynchedEntityData var126 = _datEntSetI.getEntityData();
                        EntityDataAccessor var137 = CreakingEntity.DATA_Prum_Radius;
                        int var148;
                        if (entity instanceof CreakingEntity) {
                           CreakingEntity _datEntI = (CreakingEntity)entity;
                           var148 = _datEntI.getEntityData().get(CreakingEntity.DATA_X_radius);
                        } else {
                           var148 = 0;
                        }

                        int var157;
                        if (entity instanceof CreakingEntity) {
                           CreakingEntity _datEntI = (CreakingEntity)entity;
                           var157 = _datEntI.getEntityData().get(CreakingEntity.DATA_Z_radius);
                        } else {
                           var157 = 0;
                        }

                        var126.set(var137, Math.abs((var148 + var157) / 2));
                     }
                  }

                  if (entity instanceof CreakingHoldEntity) {
                     if (entity instanceof CreakingHoldEntity) {
                        CreakingHoldEntity _datEntSetI = (CreakingHoldEntity)entity;
                        SynchedEntityData var127 = _datEntSetI.getEntityData();
                        EntityDataAccessor var138 = CreakingHoldEntity.DATA_X_radius;
                        int var149;
                        if (entity instanceof CreakingHoldEntity) {
                           CreakingHoldEntity _datEntI = (CreakingHoldEntity)entity;
                           var149 = _datEntI.getEntityData().get(CreakingHoldEntity.DATA_X_Block);
                        } else {
                           var149 = 0;
                        }

                        var127.set(var138, (int)((double)var149 - entity.getX()));
                     }

                     if (entity instanceof CreakingHoldEntity) {
                        CreakingHoldEntity _datEntSetI = (CreakingHoldEntity)entity;
                        SynchedEntityData var128 = _datEntSetI.getEntityData();
                        EntityDataAccessor var139 = CreakingHoldEntity.DATA_Z_radius;
                        int var150;
                        if (entity instanceof CreakingHoldEntity) {
                           CreakingHoldEntity _datEntI = (CreakingHoldEntity)entity;
                           var150 = _datEntI.getEntityData().get(CreakingHoldEntity.DATA_Z_Block);
                        } else {
                           var150 = 0;
                        }

                        var128.set(var139, (int)((double)var150 - entity.getZ()));
                     }

                     if (entity instanceof CreakingHoldEntity) {
                        CreakingHoldEntity _datEntSetI = (CreakingHoldEntity)entity;
                        SynchedEntityData var129 = _datEntSetI.getEntityData();
                        EntityDataAccessor var140 = CreakingHoldEntity.DATA_Prum_Radius;
                        int var151;
                        if (entity instanceof CreakingHoldEntity) {
                           CreakingHoldEntity _datEntI = (CreakingHoldEntity)entity;
                           var151 = _datEntI.getEntityData().get(CreakingHoldEntity.DATA_X_radius);
                        } else {
                           var151 = 0;
                        }

                        int var158;
                        if (entity instanceof CreakingHoldEntity) {
                           CreakingHoldEntity _datEntI = (CreakingHoldEntity)entity;
                           var158 = _datEntI.getEntityData().get(CreakingHoldEntity.DATA_Z_radius);
                        } else {
                           var158 = 0;
                        }

                        var129.set(var140, Math.abs((var151 + var158) / 2));
                     }
                  }

                  if (entity instanceof CreakingTallEntity) {
                     if (entity instanceof CreakingTallEntity) {
                        CreakingTallEntity _datEntSetI = (CreakingTallEntity)entity;
                        SynchedEntityData var130 = _datEntSetI.getEntityData();
                        EntityDataAccessor var141 = CreakingTallEntity.DATA_X_radius;
                        int var152;
                        if (entity instanceof CreakingTallEntity) {
                           CreakingTallEntity _datEntI = (CreakingTallEntity)entity;
                           var152 = _datEntI.getEntityData().get(CreakingTallEntity.DATA_X_Block);
                        } else {
                           var152 = 0;
                        }

                        var130.set(var141, (int)((double)var152 - entity.getX()));
                     }

                     if (entity instanceof CreakingTallEntity) {
                        CreakingTallEntity _datEntSetI = (CreakingTallEntity)entity;
                        SynchedEntityData var131 = _datEntSetI.getEntityData();
                        EntityDataAccessor var142 = CreakingTallEntity.DATA_Z_radius;
                        int var153;
                        if (entity instanceof CreakingTallEntity) {
                           CreakingTallEntity _datEntI = (CreakingTallEntity)entity;
                           var153 = _datEntI.getEntityData().get(CreakingTallEntity.DATA_Z_Block);
                        } else {
                           var153 = 0;
                        }

                        var131.set(var142, (int)((double)var153 - entity.getZ()));
                     }

                     if (entity instanceof CreakingTallEntity) {
                        CreakingTallEntity _datEntSetI = (CreakingTallEntity)entity;
                        SynchedEntityData var132 = _datEntSetI.getEntityData();
                        EntityDataAccessor var143 = CreakingTallEntity.DATA_Prum_Radius;
                        int var154;
                        if (entity instanceof CreakingTallEntity) {
                           CreakingTallEntity _datEntI = (CreakingTallEntity)entity;
                           var154 = _datEntI.getEntityData().get(CreakingTallEntity.DATA_X_radius);
                        } else {
                           var154 = 0;
                        }

                        int var159;
                        if (entity instanceof CreakingTallEntity) {
                           CreakingTallEntity _datEntI = (CreakingTallEntity)entity;
                           var159 = _datEntI.getEntityData().get(CreakingTallEntity.DATA_Z_radius);
                        } else {
                           var159 = 0;
                        }

                        var132.set(var143, Math.abs((var154 + var159) / 2));
                        return;
                     }
                  }

                  return;
               }
            }
         }

         entity.getPersistentData().putDouble("Tick", entity.getPersistentData().getDouble("Tick") + 1.0D);
         if (entity instanceof LivingEntity) {
            LivingEntity _entity = (LivingEntity)entity;
            if (!_entity.level().isClientSide()) {
               _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 1, 40, false, false));
            }
         }

         if (Math.random() < 0.1D) {
            world.levelEvent(2001, BlockPos.containing(x, y, z), net.minecraft.world.level.block.Block.getId(world.getBlockState(BlockPos.containing(x, y - 1.0D, z))));
         }

         if (entity.getPersistentData().getDouble("Tick") == 50.0D) {
            if (entity instanceof CreakingEntity) {
               CreakingEntity _datEntSetL = (CreakingEntity)entity;
               _datEntSetL.getEntityData().set(CreakingEntity.DATA_Spawning, false);
            }

            if (entity instanceof CreakingTallEntity) {
               CreakingTallEntity _datEntSetL = (CreakingTallEntity)entity;
               _datEntSetL.getEntityData().set(CreakingTallEntity.DATA_Spawning, false);
            }

            if (entity instanceof CreakingHoldEntity) {
               CreakingHoldEntity _datEntSetL = (CreakingHoldEntity)entity;
               _datEntSetL.getEntityData().set(CreakingHoldEntity.DATA_Spawning, false);
            }
         }

      }
   }
}
