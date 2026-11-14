package com.groid.cinematics.added.creaking.procedures;

import com.groid.cinematics.added.creaking.entity.CreakingEntity;
import com.groid.cinematics.added.creaking.entity.CreakingHoldEntity;
import com.groid.cinematics.added.creaking.entity.CreakingTallEntity;
import net.minecraft.world.entity.Entity;

public class WanderAroundconditionProcedure {
   public static boolean execute(Entity entity) {
      boolean var37;   // GROID: the decompiler left out its declaration
      if (entity == null) {
         return false;
      } else {
         if (entity instanceof CreakingEntity) {
            double var10000 = entity.getX();
            int var10001;
            if (entity instanceof CreakingEntity) {
               CreakingEntity _datEntI = (CreakingEntity)entity;
               var10001 = _datEntI.getEntityData().get(CreakingEntity.DATA_X_Block);
            } else {
               var10001 = 0;
            }

            if (var10000 > (double)(var10001 - 38)) {
               var10000 = entity.getX();
               if (entity instanceof CreakingEntity) {
                  CreakingEntity _datEntI = (CreakingEntity)entity;
                  var10001 = _datEntI.getEntityData().get(CreakingEntity.DATA_X_Block);
               } else {
                  var10001 = 0;
               }

               if (var10000 < (double)(var10001 + 38)) {
                  var10000 = entity.getY();
                  if (entity instanceof CreakingEntity) {
                     CreakingEntity _datEntI = (CreakingEntity)entity;
                     var10001 = _datEntI.getEntityData().get(CreakingEntity.DATA_Y_Block);
                  } else {
                     var10001 = 0;
                  }

                  if (var10000 > (double)(var10001 - 15)) {
                     var10000 = entity.getY();
                     if (entity instanceof CreakingEntity) {
                        CreakingEntity _datEntI = (CreakingEntity)entity;
                        var10001 = _datEntI.getEntityData().get(CreakingEntity.DATA_Y_Block);
                     } else {
                        var10001 = 0;
                     }

                     if (var10000 < (double)(var10001 + 15)) {
                        var10000 = entity.getZ();
                        if (entity instanceof CreakingEntity) {
                           CreakingEntity _datEntI = (CreakingEntity)entity;
                           var10001 = _datEntI.getEntityData().get(CreakingEntity.DATA_Z_Block);
                        } else {
                           var10001 = 0;
                        }

                        if (var10000 > (double)(var10001 - 38)) {
                           var10000 = entity.getZ();
                           if (entity instanceof CreakingEntity) {
                              CreakingEntity _datEntI = (CreakingEntity)entity;
                              var10001 = _datEntI.getEntityData().get(CreakingEntity.DATA_Z_Block);
                           } else {
                              var10001 = 0;
                           }

                           if (var10000 < (double)(var10001 + 38)) {
                              return true;
                           }
                        }
                     }
                  }
               }
            }
         } else if (entity instanceof CreakingTallEntity) {
            double var25 = entity.getX();
            int var43;
            if (entity instanceof CreakingTallEntity) {
               CreakingTallEntity _datEntI = (CreakingTallEntity)entity;
               var43 = _datEntI.getEntityData().get(CreakingTallEntity.DATA_X_Block);
            } else {
               var43 = 0;
            }

            if (var25 > (double)(var43 - 38)) {
               var25 = entity.getX();
               if (entity instanceof CreakingTallEntity) {
                  CreakingTallEntity _datEntI = (CreakingTallEntity)entity;
                  var43 = _datEntI.getEntityData().get(CreakingTallEntity.DATA_X_Block);
               } else {
                  var43 = 0;
               }

               if (var25 < (double)(var43 + 38)) {
                  var25 = entity.getY();
                  if (entity instanceof CreakingTallEntity) {
                     CreakingTallEntity _datEntI = (CreakingTallEntity)entity;
                     var43 = _datEntI.getEntityData().get(CreakingTallEntity.DATA_Y_Block);
                  } else {
                     var43 = 0;
                  }

                  if (var25 > (double)(var43 - 15)) {
                     var25 = entity.getY();
                     if (entity instanceof CreakingTallEntity) {
                        CreakingTallEntity _datEntI = (CreakingTallEntity)entity;
                        var43 = _datEntI.getEntityData().get(CreakingTallEntity.DATA_Y_Block);
                     } else {
                        var43 = 0;
                     }

                     if (var25 < (double)(var43 + 15)) {
                        var25 = entity.getZ();
                        if (entity instanceof CreakingTallEntity) {
                           CreakingTallEntity _datEntI = (CreakingTallEntity)entity;
                           var43 = _datEntI.getEntityData().get(CreakingTallEntity.DATA_Z_Block);
                        } else {
                           var43 = 0;
                        }

                        if (var25 > (double)(var43 - 38)) {
                           var25 = entity.getZ();
                           if (entity instanceof CreakingTallEntity) {
                              CreakingTallEntity _datEntI = (CreakingTallEntity)entity;
                              var43 = _datEntI.getEntityData().get(CreakingTallEntity.DATA_Y_Block);
                           } else {
                              var43 = 0;
                           }

                           if (var25 < (double)(var43 + 38)) {
                              return true;
                           }
                        }
                     }
                  }
               }
            }
         } else if (entity instanceof CreakingHoldEntity) {
            double var31 = entity.getX();
            int var49;
            if (entity instanceof CreakingHoldEntity) {
               CreakingHoldEntity _datEntI = (CreakingHoldEntity)entity;
               var49 = _datEntI.getEntityData().get(CreakingHoldEntity.DATA_X_Block);
            } else {
               var49 = 0;
            }

            if (var31 > (double)(var49 - 38)) {
               var31 = entity.getX();
               if (entity instanceof CreakingHoldEntity) {
                  CreakingHoldEntity _datEntI = (CreakingHoldEntity)entity;
                  var49 = _datEntI.getEntityData().get(CreakingHoldEntity.DATA_X_Block);
               } else {
                  var49 = 0;
               }

               if (var31 < (double)(var49 + 38)) {
                  var31 = entity.getY();
                  if (entity instanceof CreakingHoldEntity) {
                     CreakingHoldEntity _datEntI = (CreakingHoldEntity)entity;
                     var49 = _datEntI.getEntityData().get(CreakingHoldEntity.DATA_Y_Block);
                  } else {
                     var49 = 0;
                  }

                  if (var31 > (double)(var49 - 15)) {
                     var31 = entity.getY();
                     if (entity instanceof CreakingHoldEntity) {
                        CreakingHoldEntity _datEntI = (CreakingHoldEntity)entity;
                        var49 = _datEntI.getEntityData().get(CreakingHoldEntity.DATA_Y_Block);
                     } else {
                        var49 = 0;
                     }

                     if (var31 < (double)(var49 + 15)) {
                        var31 = entity.getZ();
                        if (entity instanceof CreakingHoldEntity) {
                           CreakingHoldEntity _datEntI = (CreakingHoldEntity)entity;
                           var49 = _datEntI.getEntityData().get(CreakingHoldEntity.DATA_Z_Block);
                        } else {
                           var49 = 0;
                        }

                        if (var31 > (double)(var49 - 38)) {
                           var31 = entity.getZ();
                           if (entity instanceof CreakingHoldEntity) {
                              CreakingHoldEntity _datEntI = (CreakingHoldEntity)entity;
                              var49 = _datEntI.getEntityData().get(CreakingHoldEntity.DATA_Z_Block);
                           } else {
                              var49 = 0;
                           }

                           if (var31 < (double)(var49 + 38)) {
                              return true;
                           }
                        }
                     }
                  }
               }
            }

            label150: {
               if (entity instanceof CreakingHoldEntity) {
                  CreakingHoldEntity _datEntL39 = (CreakingHoldEntity)entity;
                  if (_datEntL39.getEntityData().get(CreakingHoldEntity.DATA_Hold)) {
                     var37 = true;
                     break label150;
                  }
               }

               var37 = false;
            }

            if (!var37) {
               return true;
            }
         }

         return false;
      }
   }
}
