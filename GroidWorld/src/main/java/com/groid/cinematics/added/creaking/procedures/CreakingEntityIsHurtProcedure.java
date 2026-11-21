package com.groid.cinematics.added.creaking.procedures;

import com.groid.cinematics.added.creaking.CkBoot;
import com.groid.cinematics.added.creaking.entity.CreakingBossfightEntity;
import com.groid.cinematics.added.creaking.entity.CreakingEntity;
import com.groid.cinematics.added.creaking.entity.CreakingHoldEntity;
import com.groid.cinematics.added.creaking.entity.CreakingTallEntity;
import com.groid.cinematics.added.creaking.CkEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

public class CreakingEntityIsHurtProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         if (entity instanceof CreakingEntity) {
            int var10000;
            label380: {
               if (entity instanceof CreakingEntity) {
                  CreakingEntity _datEntL1 = (CreakingEntity)entity;
                  if (_datEntL1.getEntityData().get(CreakingEntity.DATA_Hit_Regulator)) {
                     var10000 = 1;
                     break label380;
                  }
               }

               var10000 = 0;
            }

            if ((var10000 == 0)) {
               if (entity instanceof CreakingEntity) {
                  CreakingEntity _datEntI = (CreakingEntity)entity;
                  var10000 = _datEntI.getEntityData().get(CreakingEntity.DATA_X_Block);
               } else {
                  var10000 = 0;
               }

               if (var10000 != 0) {
                  if (entity instanceof CreakingEntity) {
                     CreakingEntity _datEntI = (CreakingEntity)entity;
                     var10000 = _datEntI.getEntityData().get(CreakingEntity.DATA_Y_Block);
                  } else {
                     var10000 = 0;
                  }

                  if (var10000 != 0) {
                     if (entity instanceof CreakingEntity) {
                        CreakingEntity _datEntI = (CreakingEntity)entity;
                        var10000 = _datEntI.getEntityData().get(CreakingEntity.DATA_Z_Block);
                     } else {
                        var10000 = 0;
                     }

                     if (var10000 != 0) {
                        label386: {
                           double var10001;
                           if (entity instanceof CreakingEntity) {
                              CreakingEntity _datEntI = (CreakingEntity)entity;
                              var10001 = (double)((Integer)_datEntI.getEntityData().get(CreakingEntity.DATA_X_Block)).intValue();
                           } else {
                              var10001 = 0.0D;
                           }

                           double var10002;
                           if (entity instanceof CreakingEntity) {
                              CreakingEntity _datEntI = (CreakingEntity)entity;
                              var10002 = (double)((Integer)_datEntI.getEntityData().get(CreakingEntity.DATA_Y_Block)).intValue();
                           } else {
                              var10002 = 0.0D;
                           }

                           double var10003;
                           if (entity instanceof CreakingEntity) {
                              CreakingEntity _datEntI = (CreakingEntity)entity;
                              var10003 = (double)((Integer)_datEntI.getEntityData().get(CreakingEntity.DATA_Z_Block)).intValue();
                           } else {
                              var10003 = 0.0D;
                           }

                           Property _prop = world.getBlockState(BlockPos.containing(var10001, var10002, var10003)).getBlock().getStateDefinition().getProperty("blockstate");
                           if (_prop instanceof IntegerProperty) {
                              IntegerProperty _getip9 = (IntegerProperty)_prop;
                              if (entity instanceof CreakingEntity) {
                                 CreakingEntity _datEntI = (CreakingEntity)entity;
                                 var10001 = (double)((Integer)_datEntI.getEntityData().get(CreakingEntity.DATA_X_Block)).intValue();
                              } else {
                                 var10001 = 0.0D;
                              }

                              if (entity instanceof CreakingEntity) {
                                 CreakingEntity _datEntI = (CreakingEntity)entity;
                                 var10002 = (double)((Integer)_datEntI.getEntityData().get(CreakingEntity.DATA_Y_Block)).intValue();
                              } else {
                                 var10002 = 0.0D;
                              }

                              if (entity instanceof CreakingEntity) {
                                 CreakingEntity _datEntI = (CreakingEntity)entity;
                                 var10003 = (double)((Integer)_datEntI.getEntityData().get(CreakingEntity.DATA_Z_Block)).intValue();
                              } else {
                                 var10003 = 0.0D;
                              }

                              var10000 = world.getBlockState(BlockPos.containing(var10001, var10002, var10003)).getValue(_getip9);
                           } else {
                              var10000 = -1;
                           }

                           if (var10000 != 1) {
                              Vec3 var100;
                              double var10004;
                              if (entity instanceof CreakingEntity) {
                                 CreakingEntity _datEntI = (CreakingEntity)entity;
                                 var10004 = (double)((Integer)_datEntI.getEntityData().get(CreakingEntity.DATA_X_Block)).intValue();
                              } else {
                                 var10004 = 0.0D;
                              }

                              int var10005;
                              if (entity instanceof CreakingEntity) {
                                 CreakingEntity _datEntI = (CreakingEntity)entity;
                                 var10005 = _datEntI.getEntityData().get(CreakingEntity.DATA_Y_Block);
                              } else {
                                 var10005 = 0;
                              }

                              double var120 = (double)(var10005 - 2);
                              double var10006;
                              if (entity instanceof CreakingEntity) {
                                 CreakingEntity _datEntI = (CreakingEntity)entity;
                                 var10006 = (double)((Integer)_datEntI.getEntityData().get(CreakingEntity.DATA_Z_Block)).intValue();
                              } else {
                                 var10006 = 0.0D;
                              }

                              var100 = new Vec3(var10004, var120, var10006);
                              if (world.getEntitiesOfClass(CreakingBossfightEntity.class, AABB.ofSize(var100, 3.0D, 3.0D, 3.0D), (e) -> true).isEmpty()) {
                                 break label386;
                              }
                           }

                           if (entity instanceof CreakingEntity) {
                              CreakingEntity _datEntSetL = (CreakingEntity)entity;
                              _datEntSetL.getEntityData().set(CreakingEntity.DATA_Hurt, true);
                           }

                           if (entity instanceof CreakingEntity) {
                              CreakingEntity _datEntSetL = (CreakingEntity)entity;
                              _datEntSetL.getEntityData().set(CreakingEntity.DATA_Hit_Regulator, true);
                           }

                           if (entity instanceof CreakingEntity) {
                              ((CreakingEntity)entity).setAnimation("animation.creaking.hit");
                           }

                           if (world instanceof Level) {
                              Level _pm1 = (Level)world;
                              if (!_pm1.isClientSide()) {
                                 _pm1.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_heart_locate")), SoundSource.NEUTRAL, 1.0F, 1.0F);
                              } else {
                                 _pm1.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_heart_locate")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
                              }
                           }

                           if (world instanceof ServerLevel) {
                              ServerLevel _level = (ServerLevel)world;
                              Entity _pm2 = ((EntityType)CkEntities.LOOK_ENTITY.get()).spawn(_level, BlockPos.containing(x, y + 2.0D, z), MobSpawnType.MOB_SUMMONED);
                              if (_pm2 != null) {
                                 _pm2.setDeltaMovement(0.0D, 0.0D, 0.0D);
                              }
                           }

                           if (world instanceof ServerLevel) {
                              ServerLevel _level = (ServerLevel)world;
                              EntityType var81 = (EntityType)CkEntities.LOOK_ENTITY.get();
                              if (entity instanceof CreakingEntity) {
                                 CreakingEntity _datEntI = (CreakingEntity)entity;
                                 var10002 = (double)((Integer)_datEntI.getEntityData().get(CreakingEntity.DATA_X_Block)).intValue();
                              } else {
                                 var10002 = 0.0D;
                              }

                              int var109;
                              if (entity instanceof CreakingEntity) {
                                 CreakingEntity _datEntI = (CreakingEntity)entity;
                                 var109 = _datEntI.getEntityData().get(CreakingEntity.DATA_Y_Block);
                              } else {
                                 var109 = 0;
                              }

                              double var110 = (double)var109 + 0.5D;
                              double var117;
                              if (entity instanceof CreakingEntity) {
                                 CreakingEntity _datEntI = (CreakingEntity)entity;
                                 var117 = (double)((Integer)_datEntI.getEntityData().get(CreakingEntity.DATA_Z_Block)).intValue();
                              } else {
                                 var117 = 0.0D;
                              }

                              Entity _pm3 = var81.spawn(_level, BlockPos.containing(var10002, var110, var117), MobSpawnType.MOB_SUMMONED);
                              if (_pm3 != null) {
                                 _pm3.setDeltaMovement(0.0D, 0.0D, 0.0D);
                              }
                           }

                           CkBoot.queueServerWork(1, () -> {
                              if (entity instanceof CreakingEntity _datEntSetL) {
                                 _datEntSetL.getEntityData().set(CreakingEntity.DATA_Hurt, false);
                              }

                           });
                           CkBoot.queueServerWork(40, () -> {
                              if (entity instanceof CreakingEntity _datEntSetL) {
                                 _datEntSetL.getEntityData().set(CreakingEntity.DATA_Hit_Regulator, false);
                              }

                           });
                        }
                     }
                  }
               }
            }
         }

         if (entity instanceof CreakingTallEntity) {
            int var82;
            label360: {
               if (entity instanceof CreakingTallEntity) {
                  CreakingTallEntity _datEntL28 = (CreakingTallEntity)entity;
                  if (_datEntL28.getEntityData().get(CreakingTallEntity.DATA_Hit_Regulator)) {
                     var82 = 1;
                     break label360;
                  }
               }

               var82 = 0;
            }

            if ((var82 == 0)) {
               if (entity instanceof CreakingTallEntity) {
                  CreakingTallEntity _datEntI = (CreakingTallEntity)entity;
                  var82 = _datEntI.getEntityData().get(CreakingTallEntity.DATA_X_Block);
               } else {
                  var82 = 0;
               }

               if (var82 != 0) {
                  if (entity instanceof CreakingTallEntity) {
                     CreakingTallEntity _datEntI = (CreakingTallEntity)entity;
                     var82 = _datEntI.getEntityData().get(CreakingTallEntity.DATA_Y_Block);
                  } else {
                     var82 = 0;
                  }

                  if (var82 != 0) {
                     if (entity instanceof CreakingTallEntity) {
                        CreakingTallEntity _datEntI = (CreakingTallEntity)entity;
                        var82 = _datEntI.getEntityData().get(CreakingTallEntity.DATA_Z_Block);
                     } else {
                        var82 = 0;
                     }

                     if (var82 != 0) {
                        double var95;
                        if (entity instanceof CreakingTallEntity) {
                           CreakingTallEntity _datEntI = (CreakingTallEntity)entity;
                           var95 = (double)((Integer)_datEntI.getEntityData().get(CreakingTallEntity.DATA_X_Block)).intValue();
                        } else {
                           var95 = 0.0D;
                        }

                        double var102;
                        if (entity instanceof CreakingTallEntity) {
                           CreakingTallEntity _datEntI = (CreakingTallEntity)entity;
                           var102 = (double)((Integer)_datEntI.getEntityData().get(CreakingTallEntity.DATA_Y_Block)).intValue();
                        } else {
                           var102 = 0.0D;
                        }

                        double var111;
                        if (entity instanceof CreakingTallEntity) {
                           CreakingTallEntity _datEntI = (CreakingTallEntity)entity;
                           var111 = (double)((Integer)_datEntI.getEntityData().get(CreakingTallEntity.DATA_Z_Block)).intValue();
                        } else {
                           var111 = 0.0D;
                        }

                        Property var47 = world.getBlockState(BlockPos.containing(var95, var102, var111)).getBlock().getStateDefinition().getProperty("blockstate");
                        if (var47 instanceof IntegerProperty) {
                           IntegerProperty _getip36 = (IntegerProperty)var47;
                           if (entity instanceof CreakingTallEntity) {
                              CreakingTallEntity _datEntI = (CreakingTallEntity)entity;
                              var95 = (double)((Integer)_datEntI.getEntityData().get(CreakingTallEntity.DATA_X_Block)).intValue();
                           } else {
                              var95 = 0.0D;
                           }

                           if (entity instanceof CreakingTallEntity) {
                              CreakingTallEntity _datEntI = (CreakingTallEntity)entity;
                              var102 = (double)((Integer)_datEntI.getEntityData().get(CreakingTallEntity.DATA_Y_Block)).intValue();
                           } else {
                              var102 = 0.0D;
                           }

                           if (entity instanceof CreakingTallEntity) {
                              CreakingTallEntity _datEntI = (CreakingTallEntity)entity;
                              var111 = (double)((Integer)_datEntI.getEntityData().get(CreakingTallEntity.DATA_Z_Block)).intValue();
                           } else {
                              var111 = 0.0D;
                           }

                           var82 = world.getBlockState(BlockPos.containing(var95, var102, var111)).getValue(_getip36);
                        } else {
                           var82 = -1;
                        }

                        if (var82 == 1) {
                           if (entity instanceof CreakingTallEntity) {
                              CreakingTallEntity _datEntSetL = (CreakingTallEntity)entity;
                              _datEntSetL.getEntityData().set(CreakingTallEntity.DATA_Hurt, true);
                           }

                           if (entity instanceof CreakingTallEntity) {
                              CreakingTallEntity _datEntSetL = (CreakingTallEntity)entity;
                              _datEntSetL.getEntityData().set(CreakingTallEntity.DATA_Hit_Regulator, true);
                           }

                           if (entity instanceof CreakingTallEntity) {
                              ((CreakingTallEntity)entity).setAnimation("animation.creaking_tall.hit");
                           }

                           if (world instanceof Level) {
                              Level _pm4 = (Level)world;
                              if (!_pm4.isClientSide()) {
                                 _pm4.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_heart_locate")), SoundSource.NEUTRAL, 1.0F, 1.0F);
                              } else {
                                 _pm4.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_heart_locate")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
                              }
                           }

                           if (world instanceof ServerLevel) {
                              ServerLevel _level = (ServerLevel)world;
                              Entity _pm5 = ((EntityType)CkEntities.LOOK_ENTITY.get()).spawn(_level, BlockPos.containing(x, y + 2.0D, z), MobSpawnType.MOB_SUMMONED);
                              if (_pm5 != null) {
                                 _pm5.setDeltaMovement(0.0D, 0.0D, 0.0D);
                              }
                           }

                           if (world instanceof ServerLevel) {
                              ServerLevel _level = (ServerLevel)world;
                              EntityType var87 = (EntityType)CkEntities.LOOK_ENTITY.get();
                              if (entity instanceof CreakingTallEntity) {
                                 CreakingTallEntity _datEntI = (CreakingTallEntity)entity;
                                 var102 = (double)((Integer)_datEntI.getEntityData().get(CreakingTallEntity.DATA_X_Block)).intValue();
                              } else {
                                 var102 = 0.0D;
                              }

                              if (entity instanceof CreakingTallEntity) {
                                 CreakingTallEntity _datEntI = (CreakingTallEntity)entity;
                                 var111 = (double)((Integer)_datEntI.getEntityData().get(CreakingTallEntity.DATA_Y_Block)).intValue();
                              } else {
                                 var111 = 0.0D;
                              }

                              double var118;
                              if (entity instanceof CreakingTallEntity) {
                                 CreakingTallEntity _datEntI = (CreakingTallEntity)entity;
                                 var118 = (double)((Integer)_datEntI.getEntityData().get(CreakingTallEntity.DATA_Z_Block)).intValue();
                              } else {
                                 var118 = 0.0D;
                              }

                              Entity _pm6 = var87.spawn(_level, BlockPos.containing(var102, var111, var118), MobSpawnType.MOB_SUMMONED);
                              if (_pm6 != null) {
                                 _pm6.setDeltaMovement(0.0D, 0.0D, 0.0D);
                              }
                           }

                           CkBoot.queueServerWork(1, () -> {
                              if (entity instanceof CreakingTallEntity _datEntSetL) {
                                 _datEntSetL.getEntityData().set(CreakingTallEntity.DATA_Hurt, false);
                              }

                           });
                           CkBoot.queueServerWork(40, () -> {
                              if (entity instanceof CreakingTallEntity _datEntSetL) {
                                 _datEntSetL.getEntityData().set(CreakingTallEntity.DATA_Hit_Regulator, false);
                              }

                           });
                        }
                     }
                  }
               }
            }
         }

         if (entity instanceof CreakingHoldEntity) {
            int var88;
            label353: {
               if (entity instanceof CreakingHoldEntity) {
                  CreakingHoldEntity _datEntL51 = (CreakingHoldEntity)entity;
                  if (_datEntL51.getEntityData().get(CreakingHoldEntity.DATA_Hit_Regulator)) {
                     var88 = 1;
                     break label353;
                  }
               }

               var88 = 0;
            }

            if ((var88 == 0)) {
               if (entity instanceof CreakingHoldEntity) {
                  CreakingHoldEntity _datEntI = (CreakingHoldEntity)entity;
                  var88 = _datEntI.getEntityData().get(CreakingHoldEntity.DATA_X_Block);
               } else {
                  var88 = 0;
               }

               if (var88 != 0) {
                  if (entity instanceof CreakingHoldEntity) {
                     CreakingHoldEntity _datEntI = (CreakingHoldEntity)entity;
                     var88 = _datEntI.getEntityData().get(CreakingHoldEntity.DATA_Y_Block);
                  } else {
                     var88 = 0;
                  }

                  if (var88 != 0) {
                     if (entity instanceof CreakingHoldEntity) {
                        CreakingHoldEntity _datEntI = (CreakingHoldEntity)entity;
                        var88 = _datEntI.getEntityData().get(CreakingHoldEntity.DATA_Z_Block);
                     } else {
                        var88 = 0;
                     }

                     if (var88 != 0) {
                        double var97;
                        if (entity instanceof CreakingHoldEntity) {
                           CreakingHoldEntity _datEntI = (CreakingHoldEntity)entity;
                           var97 = (double)((Integer)_datEntI.getEntityData().get(CreakingHoldEntity.DATA_X_Block)).intValue();
                        } else {
                           var97 = 0.0D;
                        }

                        double var105;
                        if (entity instanceof CreakingHoldEntity) {
                           CreakingHoldEntity _datEntI = (CreakingHoldEntity)entity;
                           var105 = (double)((Integer)_datEntI.getEntityData().get(CreakingHoldEntity.DATA_Y_Block)).intValue();
                        } else {
                           var105 = 0.0D;
                        }

                        double var114;
                        if (entity instanceof CreakingHoldEntity) {
                           CreakingHoldEntity _datEntI = (CreakingHoldEntity)entity;
                           var114 = (double)((Integer)_datEntI.getEntityData().get(CreakingHoldEntity.DATA_Z_Block)).intValue();
                        } else {
                           var114 = 0.0D;
                        }

                        Property var53 = world.getBlockState(BlockPos.containing(var97, var105, var114)).getBlock().getStateDefinition().getProperty("blockstate");
                        if (var53 instanceof IntegerProperty) {
                           IntegerProperty _getip59 = (IntegerProperty)var53;
                           if (entity instanceof CreakingHoldEntity) {
                              CreakingHoldEntity _datEntI = (CreakingHoldEntity)entity;
                              var97 = (double)((Integer)_datEntI.getEntityData().get(CreakingHoldEntity.DATA_X_Block)).intValue();
                           } else {
                              var97 = 0.0D;
                           }

                           if (entity instanceof CreakingHoldEntity) {
                              CreakingHoldEntity _datEntI = (CreakingHoldEntity)entity;
                              var105 = (double)((Integer)_datEntI.getEntityData().get(CreakingHoldEntity.DATA_Y_Block)).intValue();
                           } else {
                              var105 = 0.0D;
                           }

                           if (entity instanceof CreakingHoldEntity) {
                              CreakingHoldEntity _datEntI = (CreakingHoldEntity)entity;
                              var114 = (double)((Integer)_datEntI.getEntityData().get(CreakingHoldEntity.DATA_Z_Block)).intValue();
                           } else {
                              var114 = 0.0D;
                           }

                           var88 = world.getBlockState(BlockPos.containing(var97, var105, var114)).getValue(_getip59);
                        } else {
                           var88 = -1;
                        }

                        if (var88 == 1) {
                           if (entity instanceof CreakingHoldEntity) {
                              CreakingHoldEntity _datEntSetL = (CreakingHoldEntity)entity;
                              _datEntSetL.getEntityData().set(CreakingHoldEntity.DATA_Hurt, true);
                           }

                           if (entity instanceof CreakingHoldEntity) {
                              CreakingHoldEntity _datEntSetL = (CreakingHoldEntity)entity;
                              _datEntSetL.getEntityData().set(CreakingHoldEntity.DATA_Hit_Regulator, true);
                           }

                           if (entity instanceof CreakingHoldEntity) {
                              ((CreakingHoldEntity)entity).setAnimation("animation.creaking_hold.hit");
                           }

                           if (world instanceof Level) {
                              Level _pm7 = (Level)world;
                              if (!_pm7.isClientSide()) {
                                 _pm7.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_heart_locate")), SoundSource.NEUTRAL, 1.0F, 1.0F);
                              } else {
                                 _pm7.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_heart_locate")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
                              }
                           }

                           if (world instanceof ServerLevel) {
                              ServerLevel _level = (ServerLevel)world;
                              Entity _pm8 = ((EntityType)CkEntities.LOOK_ENTITY.get()).spawn(_level, BlockPos.containing(x, y + 1.0D, z), MobSpawnType.MOB_SUMMONED);
                              if (_pm8 != null) {
                                 _pm8.setDeltaMovement(0.0D, 0.0D, 0.0D);
                              }
                           }

                           if (world instanceof ServerLevel) {
                              ServerLevel _level = (ServerLevel)world;
                              EntityType var93 = (EntityType)CkEntities.LOOK_ENTITY.get();
                              if (entity instanceof CreakingHoldEntity) {
                                 CreakingHoldEntity _datEntI = (CreakingHoldEntity)entity;
                                 var105 = (double)((Integer)_datEntI.getEntityData().get(CreakingHoldEntity.DATA_X_Block)).intValue();
                              } else {
                                 var105 = 0.0D;
                              }

                              if (entity instanceof CreakingHoldEntity) {
                                 CreakingHoldEntity _datEntI = (CreakingHoldEntity)entity;
                                 var114 = (double)((Integer)_datEntI.getEntityData().get(CreakingHoldEntity.DATA_Y_Block)).intValue();
                              } else {
                                 var114 = 0.0D;
                              }

                              double var119;
                              if (entity instanceof CreakingHoldEntity) {
                                 CreakingHoldEntity _datEntI = (CreakingHoldEntity)entity;
                                 var119 = (double)((Integer)_datEntI.getEntityData().get(CreakingHoldEntity.DATA_Z_Block)).intValue();
                              } else {
                                 var119 = 0.0D;
                              }

                              Entity entityToSpawn = var93.spawn(_level, BlockPos.containing(var105, var114, var119), MobSpawnType.MOB_SUMMONED);
                              if (entityToSpawn != null) {
                                 entityToSpawn.setDeltaMovement(0.0D, 0.0D, 0.0D);
                              }
                           }

                           CkBoot.queueServerWork(1, () -> {
                              if (entity instanceof CreakingHoldEntity _datEntSetL) {
                                 _datEntSetL.getEntityData().set(CreakingHoldEntity.DATA_Hurt, false);
                              }

                           });
                           CkBoot.queueServerWork(40, () -> {
                              if (entity instanceof CreakingHoldEntity _datEntSetL) {
                                 _datEntSetL.getEntityData().set(CreakingHoldEntity.DATA_Hit_Regulator, false);
                              }

                           });
                        }
                     }
                  }
               }
            }
         }

      }
   }
}
