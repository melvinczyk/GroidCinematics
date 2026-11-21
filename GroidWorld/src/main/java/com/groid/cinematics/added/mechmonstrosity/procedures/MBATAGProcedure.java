package com.groid.cinematics.added.mechmonstrosity.procedures;

import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import com.groid.cinematics.added.mechmonstrosity.entity.MechMonstrosityEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class MBATAGProcedure {
   public static void execute(LevelAccessor world, Entity entity) {
      if (entity != null) {
         double DX = 0.0;
         double DZ = 0.0;
         double dis = 0.0;
         double MTENUM = 0.0;
         if (entity.isAlive()) {
            if (entity.getPersistentData().getDouble("MBATAGAATICK") >= 10.0) {
               entity.getPersistentData().putDouble("MBATAGAATICK", 0.0);
               entity.getPersistentData().putBoolean("MBATAGTF", true);
               Vec3 _center = new Vec3(entity.getX(), entity.getY() + (double)entity.getBbHeight() * 0.6, entity.getZ());
               List _entfound = (List)world.getEntitiesOfClass(Entity.class, (new AABB(_center, _center)).inflate(50.0), (e) -> {
                  return true;
               }).stream().sorted(Comparator.comparingDouble((_entcnd) -> {
                  return _entcnd.distanceToSqr(_center);
               })).collect(Collectors.toList());
               Iterator var12 = _entfound.iterator();

               label806:
               while(true) {
                  Entity entityiterator;
                  do {
                     do {
                        do {
                           LivingEntity var10000;
                           do {
                              do {
                                 if (!var12.hasNext()) {
                                    break label806;
                                 }

                                 entityiterator = (Entity)var12.next();
                                 if (entity instanceof Mob) {
                                    Mob _mobEnt = (Mob)entity;
                                    var10000 = _mobEnt.getTarget();
                                 } else {
                                    var10000 = null;
                                 }
                              } while(var10000 != entityiterator);
                           } while((entityiterator instanceof ServerPlayer || entityiterator instanceof Player) && ((new Object() {
                              public boolean checkGamemode(Entity _ent) {
                                 if (_ent instanceof ServerPlayer _serverPlayer) {
                                    return _serverPlayer.gameMode.getGameModeForPlayer() == GameType.CREATIVE;
                                 } else if (_ent.level().isClientSide() && _ent instanceof Player _player) {
                                    return Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()) != null && Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()).getGameMode() == GameType.CREATIVE;
                                 } else {
                                    return false;
                                 }
                              }
                           }).checkGamemode(entityiterator) || (new Object() {
                              public boolean checkGamemode(Entity _ent) {
                                 if (_ent instanceof ServerPlayer _serverPlayer) {
                                    return _serverPlayer.gameMode.getGameModeForPlayer() == GameType.SPECTATOR;
                                 } else if (_ent.level().isClientSide() && _ent instanceof Player _player) {
                                    return Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()) != null && Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()).getGameMode() == GameType.SPECTATOR;
                                 } else {
                                    return false;
                                 }
                              }
                           }).checkGamemode(entityiterator)));
                        } while(entityiterator instanceof MechMonstrosityEntity);
                     } while(!(entityiterator instanceof LivingEntity));
                  } while(!entity.getPersistentData().getBoolean("MBATAGTF"));

                  entity.getPersistentData().putBoolean("MBATAGTF", false);
                  LivingEntity _livEnt;
                  float var79;
                  if (entityiterator instanceof LivingEntity) {
                     _livEnt = (LivingEntity)entityiterator;
                     var79 = _livEnt.getHealth();
                  } else {
                     var79 = -1.0F;
                  }

                  float var10001;
                  if (entityiterator instanceof LivingEntity) {
                     _livEnt = (LivingEntity)entityiterator;
                     var10001 = _livEnt.getMaxHealth();
                  } else {
                     var10001 = -1.0F;
                  }

                  var79 /= var10001;
                  if (entity instanceof LivingEntity) {
                     _livEnt = (LivingEntity)entity;
                     var10001 = _livEnt.getHealth();
                  } else {
                     var10001 = -1.0F;
                  }

                  float var10002;
                  if (entity instanceof LivingEntity) {
                     _livEnt = (LivingEntity)entity;
                     var10002 = _livEnt.getMaxHealth();
                  } else {
                     var10002 = -1.0F;
                  }

                  label817: {
                     if (var79 - var10001 / var10002 > 0.0F) {
                        if (entityiterator instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entityiterator;
                           var79 = _livEnt.getHealth();
                        } else {
                           var79 = -1.0F;
                        }

                        if (entityiterator instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entityiterator;
                           var10001 = _livEnt.getMaxHealth();
                        } else {
                           var10001 = -1.0F;
                        }

                        var79 /= var10001;
                        if (entity instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entity;
                           var10001 = _livEnt.getHealth();
                        } else {
                           var10001 = -1.0F;
                        }

                        if (entity instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entity;
                           var10002 = _livEnt.getMaxHealth();
                        } else {
                           var10002 = -1.0F;
                        }

                        if ((double)(var79 - var10001 / var10002) <= 0.1) {
                           entity.getPersistentData().putDouble("MBATAGAA", 1.0);
                           break label817;
                        }
                     }

                     if (entityiterator instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entityiterator;
                        var79 = _livEnt.getHealth();
                     } else {
                        var79 = -1.0F;
                     }

                     if (entityiterator instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entityiterator;
                        var10001 = _livEnt.getMaxHealth();
                     } else {
                        var10001 = -1.0F;
                     }

                     var79 /= var10001;
                     if (entity instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entity;
                        var10001 = _livEnt.getHealth();
                     } else {
                        var10001 = -1.0F;
                     }

                     if (entity instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entity;
                        var10002 = _livEnt.getMaxHealth();
                     } else {
                        var10002 = -1.0F;
                     }

                     if ((double)(var79 - var10001 / var10002) > 0.1) {
                        if (entityiterator instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entityiterator;
                           var79 = _livEnt.getHealth();
                        } else {
                           var79 = -1.0F;
                        }

                        if (entityiterator instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entityiterator;
                           var10001 = _livEnt.getMaxHealth();
                        } else {
                           var10001 = -1.0F;
                        }

                        var79 /= var10001;
                        if (entity instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entity;
                           var10001 = _livEnt.getHealth();
                        } else {
                           var10001 = -1.0F;
                        }

                        if (entity instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entity;
                           var10002 = _livEnt.getMaxHealth();
                        } else {
                           var10002 = -1.0F;
                        }

                        if ((double)(var79 - var10001 / var10002) <= 0.2) {
                           entity.getPersistentData().putDouble("MBATAGAA", 1.2);
                           break label817;
                        }
                     }

                     if (entityiterator instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entityiterator;
                        var79 = _livEnt.getHealth();
                     } else {
                        var79 = -1.0F;
                     }

                     if (entityiterator instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entityiterator;
                        var10001 = _livEnt.getMaxHealth();
                     } else {
                        var10001 = -1.0F;
                     }

                     var79 /= var10001;
                     if (entity instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entity;
                        var10001 = _livEnt.getHealth();
                     } else {
                        var10001 = -1.0F;
                     }

                     if (entity instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entity;
                        var10002 = _livEnt.getMaxHealth();
                     } else {
                        var10002 = -1.0F;
                     }

                     if ((double)(var79 - var10001 / var10002) > 0.2) {
                        if (entityiterator instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entityiterator;
                           var79 = _livEnt.getHealth();
                        } else {
                           var79 = -1.0F;
                        }

                        if (entityiterator instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entityiterator;
                           var10001 = _livEnt.getMaxHealth();
                        } else {
                           var10001 = -1.0F;
                        }

                        var79 /= var10001;
                        if (entity instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entity;
                           var10001 = _livEnt.getHealth();
                        } else {
                           var10001 = -1.0F;
                        }

                        if (entity instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entity;
                           var10002 = _livEnt.getMaxHealth();
                        } else {
                           var10002 = -1.0F;
                        }

                        if ((double)(var79 - var10001 / var10002) <= 0.3) {
                           entity.getPersistentData().putDouble("MBATAGAA", 1.3);
                           break label817;
                        }
                     }

                     if (entityiterator instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entityiterator;
                        var79 = _livEnt.getHealth();
                     } else {
                        var79 = -1.0F;
                     }

                     if (entityiterator instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entityiterator;
                        var10001 = _livEnt.getMaxHealth();
                     } else {
                        var10001 = -1.0F;
                     }

                     var79 /= var10001;
                     if (entity instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entity;
                        var10001 = _livEnt.getHealth();
                     } else {
                        var10001 = -1.0F;
                     }

                     if (entity instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entity;
                        var10002 = _livEnt.getMaxHealth();
                     } else {
                        var10002 = -1.0F;
                     }

                     if ((double)(var79 - var10001 / var10002) > 0.3) {
                        if (entityiterator instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entityiterator;
                           var79 = _livEnt.getHealth();
                        } else {
                           var79 = -1.0F;
                        }

                        if (entityiterator instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entityiterator;
                           var10001 = _livEnt.getMaxHealth();
                        } else {
                           var10001 = -1.0F;
                        }

                        var79 /= var10001;
                        if (entity instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entity;
                           var10001 = _livEnt.getHealth();
                        } else {
                           var10001 = -1.0F;
                        }

                        if (entity instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entity;
                           var10002 = _livEnt.getMaxHealth();
                        } else {
                           var10002 = -1.0F;
                        }

                        if ((double)(var79 - var10001 / var10002) <= 0.4) {
                           entity.getPersistentData().putDouble("MBATAGAA", 1.4);
                           break label817;
                        }
                     }

                     if (entityiterator instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entityiterator;
                        var79 = _livEnt.getHealth();
                     } else {
                        var79 = -1.0F;
                     }

                     if (entityiterator instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entityiterator;
                        var10001 = _livEnt.getMaxHealth();
                     } else {
                        var10001 = -1.0F;
                     }

                     var79 /= var10001;
                     if (entity instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entity;
                        var10001 = _livEnt.getHealth();
                     } else {
                        var10001 = -1.0F;
                     }

                     if (entity instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entity;
                        var10002 = _livEnt.getMaxHealth();
                     } else {
                        var10002 = -1.0F;
                     }

                     if ((double)(var79 - var10001 / var10002) > 0.4) {
                        if (entityiterator instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entityiterator;
                           var79 = _livEnt.getHealth();
                        } else {
                           var79 = -1.0F;
                        }

                        if (entityiterator instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entityiterator;
                           var10001 = _livEnt.getMaxHealth();
                        } else {
                           var10001 = -1.0F;
                        }

                        var79 /= var10001;
                        if (entity instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entity;
                           var10001 = _livEnt.getHealth();
                        } else {
                           var10001 = -1.0F;
                        }

                        if (entity instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entity;
                           var10002 = _livEnt.getMaxHealth();
                        } else {
                           var10002 = -1.0F;
                        }

                        if ((double)(var79 - var10001 / var10002) <= 0.5) {
                           entity.getPersistentData().putDouble("MBATAGAA", 1.7);
                           break label817;
                        }
                     }

                     if (entityiterator instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entityiterator;
                        var79 = _livEnt.getHealth();
                     } else {
                        var79 = -1.0F;
                     }

                     if (entityiterator instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entityiterator;
                        var10001 = _livEnt.getMaxHealth();
                     } else {
                        var10001 = -1.0F;
                     }

                     var79 /= var10001;
                     if (entity instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entity;
                        var10001 = _livEnt.getHealth();
                     } else {
                        var10001 = -1.0F;
                     }

                     if (entity instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entity;
                        var10002 = _livEnt.getMaxHealth();
                     } else {
                        var10002 = -1.0F;
                     }

                     if ((double)(var79 - var10001 / var10002) > 0.5) {
                        if (entityiterator instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entityiterator;
                           var79 = _livEnt.getHealth();
                        } else {
                           var79 = -1.0F;
                        }

                        if (entityiterator instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entityiterator;
                           var10001 = _livEnt.getMaxHealth();
                        } else {
                           var10001 = -1.0F;
                        }

                        var79 /= var10001;
                        if (entity instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entity;
                           var10001 = _livEnt.getHealth();
                        } else {
                           var10001 = -1.0F;
                        }

                        if (entity instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entity;
                           var10002 = _livEnt.getMaxHealth();
                        } else {
                           var10002 = -1.0F;
                        }

                        if ((double)(var79 - var10001 / var10002) <= 0.6) {
                           entity.getPersistentData().putDouble("MBATAGAA", 2.0);
                           break label817;
                        }
                     }

                     if (entityiterator instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entityiterator;
                        var79 = _livEnt.getHealth();
                     } else {
                        var79 = -1.0F;
                     }

                     if (entityiterator instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entityiterator;
                        var10001 = _livEnt.getMaxHealth();
                     } else {
                        var10001 = -1.0F;
                     }

                     var79 /= var10001;
                     if (entity instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entity;
                        var10001 = _livEnt.getHealth();
                     } else {
                        var10001 = -1.0F;
                     }

                     if (entity instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entity;
                        var10002 = _livEnt.getMaxHealth();
                     } else {
                        var10002 = -1.0F;
                     }

                     if ((double)(var79 - var10001 / var10002) > 0.7) {
                        if (entityiterator instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entityiterator;
                           var79 = _livEnt.getHealth();
                        } else {
                           var79 = -1.0F;
                        }

                        if (entityiterator instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entityiterator;
                           var10001 = _livEnt.getMaxHealth();
                        } else {
                           var10001 = -1.0F;
                        }

                        var79 /= var10001;
                        if (entity instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entity;
                           var10001 = _livEnt.getHealth();
                        } else {
                           var10001 = -1.0F;
                        }

                        if (entity instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entity;
                           var10002 = _livEnt.getMaxHealth();
                        } else {
                           var10002 = -1.0F;
                        }

                        if ((double)(var79 - var10001 / var10002) <= 0.8) {
                           entity.getPersistentData().putDouble("MBATAGAA", 2.0);
                           break label817;
                        }
                     }

                     if (entityiterator instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entityiterator;
                        var79 = _livEnt.getHealth();
                     } else {
                        var79 = -1.0F;
                     }

                     if (entityiterator instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entityiterator;
                        var10001 = _livEnt.getMaxHealth();
                     } else {
                        var10001 = -1.0F;
                     }

                     var79 /= var10001;
                     if (entity instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entity;
                        var10001 = _livEnt.getHealth();
                     } else {
                        var10001 = -1.0F;
                     }

                     if (entity instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entity;
                        var10002 = _livEnt.getMaxHealth();
                     } else {
                        var10002 = -1.0F;
                     }

                     if ((double)(var79 - var10001 / var10002) > 0.8) {
                        if (entityiterator instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entityiterator;
                           var79 = _livEnt.getHealth();
                        } else {
                           var79 = -1.0F;
                        }

                        if (entityiterator instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entityiterator;
                           var10001 = _livEnt.getMaxHealth();
                        } else {
                           var10001 = -1.0F;
                        }

                        var79 /= var10001;
                        if (entity instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entity;
                           var10001 = _livEnt.getHealth();
                        } else {
                           var10001 = -1.0F;
                        }

                        if (entity instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entity;
                           var10002 = _livEnt.getMaxHealth();
                        } else {
                           var10002 = -1.0F;
                        }

                        if ((double)(var79 - var10001 / var10002) <= 0.9) {
                           entity.getPersistentData().putDouble("MBATAGAA", 3.0);
                        }
                     }
                  }

                  if (entityiterator instanceof LivingEntity) {
                     _livEnt = (LivingEntity)entityiterator;
                     var79 = _livEnt.getHealth();
                  } else {
                     var79 = -1.0F;
                  }

                  if (entityiterator instanceof LivingEntity) {
                     _livEnt = (LivingEntity)entityiterator;
                     var10001 = _livEnt.getMaxHealth();
                  } else {
                     var10001 = -1.0F;
                  }

                  var79 /= var10001;
                  if (entity instanceof LivingEntity) {
                     _livEnt = (LivingEntity)entity;
                     var10001 = _livEnt.getHealth();
                  } else {
                     var10001 = -1.0F;
                  }

                  if (entity instanceof LivingEntity) {
                     _livEnt = (LivingEntity)entity;
                     var10002 = _livEnt.getMaxHealth();
                  } else {
                     var10002 = -1.0F;
                  }

                  label826: {
                     if (var79 - var10001 / var10002 < 0.0F) {
                        if (entityiterator instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entityiterator;
                           var79 = _livEnt.getHealth();
                        } else {
                           var79 = -1.0F;
                        }

                        if (entityiterator instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entityiterator;
                           var10001 = _livEnt.getMaxHealth();
                        } else {
                           var10001 = -1.0F;
                        }

                        var79 /= var10001;
                        if (entity instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entity;
                           var10001 = _livEnt.getHealth();
                        } else {
                           var10001 = -1.0F;
                        }

                        if (entity instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entity;
                           var10002 = _livEnt.getMaxHealth();
                        } else {
                           var10002 = -1.0F;
                        }

                        if ((double)(var79 - var10001 / var10002) >= 0.1) {
                           entity.getPersistentData().putDouble("MBATAGAA", 0.9);
                           break label826;
                        }
                     }

                     if (entityiterator instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entityiterator;
                        var79 = _livEnt.getHealth();
                     } else {
                        var79 = -1.0F;
                     }

                     if (entityiterator instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entityiterator;
                        var10001 = _livEnt.getMaxHealth();
                     } else {
                        var10001 = -1.0F;
                     }

                     var79 /= var10001;
                     if (entity instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entity;
                        var10001 = _livEnt.getHealth();
                     } else {
                        var10001 = -1.0F;
                     }

                     if (entity instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entity;
                        var10002 = _livEnt.getMaxHealth();
                     } else {
                        var10002 = -1.0F;
                     }

                     if ((double)(var79 - var10001 / var10002) < -0.1) {
                        if (entityiterator instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entityiterator;
                           var79 = _livEnt.getHealth();
                        } else {
                           var79 = -1.0F;
                        }

                        if (entityiterator instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entityiterator;
                           var10001 = _livEnt.getMaxHealth();
                        } else {
                           var10001 = -1.0F;
                        }

                        var79 /= var10001;
                        if (entity instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entity;
                           var10001 = _livEnt.getHealth();
                        } else {
                           var10001 = -1.0F;
                        }

                        if (entity instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entity;
                           var10002 = _livEnt.getMaxHealth();
                        } else {
                           var10002 = -1.0F;
                        }

                        if ((double)(var79 - var10001 / var10002) >= -0.2) {
                           entity.getPersistentData().putDouble("MBATAGAA", 0.8);
                           break label826;
                        }
                     }

                     if (entityiterator instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entityiterator;
                        var79 = _livEnt.getHealth();
                     } else {
                        var79 = -1.0F;
                     }

                     if (entityiterator instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entityiterator;
                        var10001 = _livEnt.getMaxHealth();
                     } else {
                        var10001 = -1.0F;
                     }

                     var79 /= var10001;
                     if (entity instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entity;
                        var10001 = _livEnt.getHealth();
                     } else {
                        var10001 = -1.0F;
                     }

                     if (entity instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entity;
                        var10002 = _livEnt.getMaxHealth();
                     } else {
                        var10002 = -1.0F;
                     }

                     if ((double)(var79 - var10001 / var10002) < -0.2) {
                        if (entityiterator instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entityiterator;
                           var79 = _livEnt.getHealth();
                        } else {
                           var79 = -1.0F;
                        }

                        if (entityiterator instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entityiterator;
                           var10001 = _livEnt.getMaxHealth();
                        } else {
                           var10001 = -1.0F;
                        }

                        var79 /= var10001;
                        if (entity instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entity;
                           var10001 = _livEnt.getHealth();
                        } else {
                           var10001 = -1.0F;
                        }

                        if (entity instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entity;
                           var10002 = _livEnt.getMaxHealth();
                        } else {
                           var10002 = -1.0F;
                        }

                        if ((double)(var79 - var10001 / var10002) >= -0.3) {
                           entity.getPersistentData().putDouble("MBATAGAA", 0.7);
                           break label826;
                        }
                     }

                     if (entityiterator instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entityiterator;
                        var79 = _livEnt.getHealth();
                     } else {
                        var79 = -1.0F;
                     }

                     if (entityiterator instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entityiterator;
                        var10001 = _livEnt.getMaxHealth();
                     } else {
                        var10001 = -1.0F;
                     }

                     var79 /= var10001;
                     if (entity instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entity;
                        var10001 = _livEnt.getHealth();
                     } else {
                        var10001 = -1.0F;
                     }

                     if (entity instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entity;
                        var10002 = _livEnt.getMaxHealth();
                     } else {
                        var10002 = -1.0F;
                     }

                     if ((double)(var79 - var10001 / var10002) < -0.3) {
                        if (entityiterator instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entityiterator;
                           var79 = _livEnt.getHealth();
                        } else {
                           var79 = -1.0F;
                        }

                        if (entityiterator instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entityiterator;
                           var10001 = _livEnt.getMaxHealth();
                        } else {
                           var10001 = -1.0F;
                        }

                        var79 /= var10001;
                        if (entity instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entity;
                           var10001 = _livEnt.getHealth();
                        } else {
                           var10001 = -1.0F;
                        }

                        if (entity instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entity;
                           var10002 = _livEnt.getMaxHealth();
                        } else {
                           var10002 = -1.0F;
                        }

                        if ((double)(var79 - var10001 / var10002) >= -0.4) {
                           entity.getPersistentData().putDouble("MBATAGAA", 0.6);
                           break label826;
                        }
                     }

                     if (entityiterator instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entityiterator;
                        var79 = _livEnt.getHealth();
                     } else {
                        var79 = -1.0F;
                     }

                     if (entityiterator instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entityiterator;
                        var10001 = _livEnt.getMaxHealth();
                     } else {
                        var10001 = -1.0F;
                     }

                     var79 /= var10001;
                     if (entity instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entity;
                        var10001 = _livEnt.getHealth();
                     } else {
                        var10001 = -1.0F;
                     }

                     if (entity instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entity;
                        var10002 = _livEnt.getMaxHealth();
                     } else {
                        var10002 = -1.0F;
                     }

                     if ((double)(var79 - var10001 / var10002) < -0.4) {
                        if (entityiterator instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entityiterator;
                           var79 = _livEnt.getHealth();
                        } else {
                           var79 = -1.0F;
                        }

                        if (entityiterator instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entityiterator;
                           var10001 = _livEnt.getMaxHealth();
                        } else {
                           var10001 = -1.0F;
                        }

                        var79 /= var10001;
                        if (entity instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entity;
                           var10001 = _livEnt.getHealth();
                        } else {
                           var10001 = -1.0F;
                        }

                        if (entity instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entity;
                           var10002 = _livEnt.getMaxHealth();
                        } else {
                           var10002 = -1.0F;
                        }

                        if ((double)(var79 - var10001 / var10002) >= -0.5) {
                           entity.getPersistentData().putDouble("MBATAGAA", 0.45);
                           break label826;
                        }
                     }

                     if (entityiterator instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entityiterator;
                        var79 = _livEnt.getHealth();
                     } else {
                        var79 = -1.0F;
                     }

                     if (entityiterator instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entityiterator;
                        var10001 = _livEnt.getMaxHealth();
                     } else {
                        var10001 = -1.0F;
                     }

                     var79 /= var10001;
                     if (entity instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entity;
                        var10001 = _livEnt.getHealth();
                     } else {
                        var10001 = -1.0F;
                     }

                     if (entity instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entity;
                        var10002 = _livEnt.getMaxHealth();
                     } else {
                        var10002 = -1.0F;
                     }

                     if ((double)(var79 - var10001 / var10002) < -0.5) {
                        if (entityiterator instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entityiterator;
                           var79 = _livEnt.getHealth();
                        } else {
                           var79 = -1.0F;
                        }

                        if (entityiterator instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entityiterator;
                           var10001 = _livEnt.getMaxHealth();
                        } else {
                           var10001 = -1.0F;
                        }

                        var79 /= var10001;
                        if (entity instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entity;
                           var10001 = _livEnt.getHealth();
                        } else {
                           var10001 = -1.0F;
                        }

                        if (entity instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entity;
                           var10002 = _livEnt.getMaxHealth();
                        } else {
                           var10002 = -1.0F;
                        }

                        if ((double)(var79 - var10001 / var10002) >= -0.6) {
                           entity.getPersistentData().putDouble("MBATAGAA", 0.3);
                           break label826;
                        }
                     }

                     if (entityiterator instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entityiterator;
                        var79 = _livEnt.getHealth();
                     } else {
                        var79 = -1.0F;
                     }

                     if (entityiterator instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entityiterator;
                        var10001 = _livEnt.getMaxHealth();
                     } else {
                        var10001 = -1.0F;
                     }

                     var79 /= var10001;
                     if (entity instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entity;
                        var10001 = _livEnt.getHealth();
                     } else {
                        var10001 = -1.0F;
                     }

                     if (entity instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entity;
                        var10002 = _livEnt.getMaxHealth();
                     } else {
                        var10002 = -1.0F;
                     }

                     if ((double)(var79 - var10001 / var10002) < -0.6) {
                        if (entityiterator instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entityiterator;
                           var79 = _livEnt.getHealth();
                        } else {
                           var79 = -1.0F;
                        }

                        if (entityiterator instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entityiterator;
                           var10001 = _livEnt.getMaxHealth();
                        } else {
                           var10001 = -1.0F;
                        }

                        var79 /= var10001;
                        if (entity instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entity;
                           var10001 = _livEnt.getHealth();
                        } else {
                           var10001 = -1.0F;
                        }

                        if (entity instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entity;
                           var10002 = _livEnt.getMaxHealth();
                        } else {
                           var10002 = -1.0F;
                        }

                        if ((double)(var79 - var10001 / var10002) >= -0.7) {
                           entity.getPersistentData().putDouble("MBATAGAA", 0.2);
                           break label826;
                        }
                     }

                     if (entityiterator instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entityiterator;
                        var79 = _livEnt.getHealth();
                     } else {
                        var79 = -1.0F;
                     }

                     if (entityiterator instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entityiterator;
                        var10001 = _livEnt.getMaxHealth();
                     } else {
                        var10001 = -1.0F;
                     }

                     var79 /= var10001;
                     if (entity instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entity;
                        var10001 = _livEnt.getHealth();
                     } else {
                        var10001 = -1.0F;
                     }

                     if (entity instanceof LivingEntity) {
                        _livEnt = (LivingEntity)entity;
                        var10002 = _livEnt.getMaxHealth();
                     } else {
                        var10002 = -1.0F;
                     }

                     if ((double)(var79 - var10001 / var10002) < -0.7) {
                        if (entityiterator instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entityiterator;
                           var79 = _livEnt.getHealth();
                        } else {
                           var79 = -1.0F;
                        }

                        if (entityiterator instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entityiterator;
                           var10001 = _livEnt.getMaxHealth();
                        } else {
                           var10001 = -1.0F;
                        }

                        var79 /= var10001;
                        if (entity instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entity;
                           var10001 = _livEnt.getHealth();
                        } else {
                           var10001 = -1.0F;
                        }

                        if (entity instanceof LivingEntity) {
                           _livEnt = (LivingEntity)entity;
                           var10002 = _livEnt.getMaxHealth();
                        } else {
                           var10002 = -1.0F;
                        }

                        if ((double)(var79 - var10001 / var10002) >= -0.8) {
                           entity.getPersistentData().putDouble("MBATAGAA", 0.1);
                        }
                     }
                  }

                  if (entity.getPersistentData().getDouble("MBATAGAA") < 0.2) {
                     entity.getPersistentData().putDouble("MBATAGAA", 0.2);
                  }

                  if (entity.getPersistentData().getDouble("MBATAGAA") > 2.5) {
                     entity.getPersistentData().putDouble("MBATAGAA", 2.5);
                  }

                  if (entity.getPersistentData().getDouble("MBATAGAA") == 0.0) {
                     entity.getPersistentData().putDouble("MBATAGAA", 1.0);
                  }
               }
            }

            entity.getPersistentData().putDouble("MBATAGAATICK", entity.getPersistentData().getDouble("MBATAGAATICK") + 1.0);
         }

      }
   }
}
