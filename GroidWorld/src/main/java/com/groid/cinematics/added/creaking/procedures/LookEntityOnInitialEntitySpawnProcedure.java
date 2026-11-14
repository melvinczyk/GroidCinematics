package com.groid.cinematics.added.creaking.procedures;

import java.text.DecimalFormat;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import com.groid.cinematics.added.creaking.CkBoot;
import com.groid.cinematics.added.creaking.entity.CreakingEntity;
import com.groid.cinematics.added.creaking.entity.CreakingHoldEntity;
import com.groid.cinematics.added.creaking.entity.CreakingTallEntity;
import com.groid.cinematics.added.creaking.network.TheCreakingForestModVariables;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class LookEntityOnInitialEntitySpawnProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         double wait = 0.0D;
         if (world.getEntitiesOfClass(CreakingEntity.class, AABB.ofSize(new Vec3(x, y, z), 4.0D, 4.0D, 4.0D), (e) -> true).isEmpty() && world.getEntitiesOfClass(CreakingTallEntity.class, AABB.ofSize(new Vec3(x, y, z), 4.0D, 4.0D, 4.0D), (e) -> true).isEmpty() && world.getEntitiesOfClass(CreakingHoldEntity.class, AABB.ofSize(new Vec3(x, y, z), 4.0D, 4.0D, 4.0D), (e) -> true).isEmpty()) {
            Vec3 _center0 = new Vec3(x, y, z);
            List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, (new AABB(_center0, _center0)).inflate(30.0D), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center0))).toList();
            Iterator var20 = _entfound.iterator();

            while(true) {
               Entity entityiterator;
               while(true) {
                  if (!var20.hasNext()) {
                     CkBoot.queueServerWork(5, () -> {
                        if (!entity.level().isClientSide()) {
                           entity.discard();
                        }

                     });
                     return;
                  }

                  entityiterator = (Entity)var20.next();
                  if (entityiterator instanceof CreakingEntity) {
                     boolean var10000;
                     label121: {
                        if (entityiterator instanceof CreakingEntity) {
                           CreakingEntity _datEntL62 = (CreakingEntity)entityiterator;
                           if (_datEntL62.getEntityData().get(CreakingEntity.DATA_Hurt)) {
                              var10000 = true;
                              break label121;
                           }
                        }

                        var10000 = false;
                     }

                     if (var10000) {
                        break;
                     }
                  }

                  if (entityiterator instanceof CreakingTallEntity) {
                     boolean var32;
                     label114: {
                        if (entityiterator instanceof CreakingTallEntity) {
                           CreakingTallEntity _datEntL64 = (CreakingTallEntity)entityiterator;
                           if (_datEntL64.getEntityData().get(CreakingTallEntity.DATA_Hurt)) {
                              var32 = true;
                              break label114;
                           }
                        }

                        var32 = false;
                     }

                     if (var32) {
                        break;
                     }
                  }

                  if (entityiterator instanceof CreakingHoldEntity) {
                     boolean var33;
                     label108: {
                        if (entityiterator instanceof CreakingHoldEntity) {
                           CreakingHoldEntity _datEntL66 = (CreakingHoldEntity)entityiterator;
                           if (_datEntL66.getEntityData().get(CreakingHoldEntity.DATA_Hurt)) {
                              var33 = true;
                              break label108;
                           }
                        }

                        var33 = false;
                     }

                     if (var33) {
                        break;
                     }
                  }
               }

               entity.lookAt(Anchor.EYES, new Vec3(entityiterator.getX(), entityiterator.getY() + 2.0D, entityiterator.getZ()));

               for(int index1 = 0; index1 < 20; ++index1) {
                  final Entity _ei = entityiterator;
                  CkBoot.queueServerWork((int)wait, () -> {
                     entity.lookAt(Anchor.EYES, new Vec3(_ei.getX(), _ei.getY() + 2.0D, _ei.getZ()));
                     if (!entity.level().isClientSide() && entity.getServer() != null) {
                        entity.getServer().getCommands().performPrefixedCommand(new CommandSourceStack(CommandSource.NULL, entity.position(), entity.getRotationVector(), entity.level() instanceof ServerLevel ? (ServerLevel)entity.level() : null, 4, entity.getName().getString(), entity.getDisplayName(), entity.level().getServer(), entity), "/particle groidcinematics:ck_creaking_heart_locate ~" + (new DecimalFormat("##.##")).format(Mth.nextDouble(RandomSource.create(), -0.4D, 0.4D)) + " ~" + (new DecimalFormat("##.##")).format(Mth.nextDouble(RandomSource.create(), -0.4D, 0.4D)) + " ~" + (new DecimalFormat("##.##")).format(Mth.nextDouble(RandomSource.create(), -0.4D, 0.4D)) + (TheCreakingForestModVariables.WorldVariables.get(world).Distance + 3.0D < 10.0D ? " ^ ^1000 ^1000000 0.00000" : " ^ ^1000 ^1000000 0.0000") + (new DecimalFormat("##.##")).format(TheCreakingForestModVariables.WorldVariables.get(world).Distance + 3.0D) + " 0");
                     }

                  });
                  wait += 3.0D;
               }
            }
         } else {
            Vec3 _center1 = new Vec3(x, y, z);

            for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center1, _center1)).inflate(2.0D), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center1))).toList()) {
               if (entityiterator == (Entity)world.getEntitiesOfClass(CreakingEntity.class, AABB.ofSize(new Vec3(x, y, z), 4.0D, 4.0D, 4.0D), (e) -> true).stream().sorted(((new Object() {
                  Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                     return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
                  }
               })).compareDistOf(x, y, z)).findFirst().orElse(null)) {
                  EntityAnchorArgument.Anchor var10001 = Anchor.EYES;
                  Vec3 var10002;
                  double var10004;
                  if (entityiterator instanceof CreakingEntity) {
                     CreakingEntity _datEntI = (CreakingEntity)entityiterator;
                     var10004 = (double)((Integer)_datEntI.getEntityData().get(CreakingEntity.DATA_X_Block)).intValue();
                  } else {
                     var10004 = 0.0D;
                  }

                  double var10005;
                  if (entityiterator instanceof CreakingEntity) {
                     CreakingEntity _datEntI = (CreakingEntity)entityiterator;
                     var10005 = (double)((Integer)_datEntI.getEntityData().get(CreakingEntity.DATA_Y_Block)).intValue();
                  } else {
                     var10005 = 0.0D;
                  }

                  double var10006;
                  if (entityiterator instanceof CreakingEntity) {
                     CreakingEntity _datEntI = (CreakingEntity)entityiterator;
                     var10006 = (double)((Integer)_datEntI.getEntityData().get(CreakingEntity.DATA_Z_Block)).intValue();
                  } else {
                     var10006 = 0.0D;
                  }

                  var10002 = new Vec3(var10004, var10005, var10006);
                  entity.lookAt(var10001, var10002);
               } else if (entityiterator == (Entity)world.getEntitiesOfClass(CreakingTallEntity.class, AABB.ofSize(new Vec3(x, y, z), 4.0D, 4.0D, 4.0D), (e) -> true).stream().sorted(((new Object() {
                  Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                     return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
                  }
               })).compareDistOf(x, y, z)).findFirst().orElse(null)) {
                  EntityAnchorArgument.Anchor var34 = Anchor.EYES;
                  Vec3 var36;
                  double var38;
                  if (entityiterator instanceof CreakingTallEntity) {
                     CreakingTallEntity _datEntI = (CreakingTallEntity)entityiterator;
                     var38 = (double)((Integer)_datEntI.getEntityData().get(CreakingTallEntity.DATA_X_Block)).intValue();
                  } else {
                     var38 = 0.0D;
                  }

                  double var40;
                  if (entityiterator instanceof CreakingTallEntity) {
                     CreakingTallEntity _datEntI = (CreakingTallEntity)entityiterator;
                     var40 = (double)((Integer)_datEntI.getEntityData().get(CreakingTallEntity.DATA_Y_Block)).intValue();
                  } else {
                     var40 = 0.0D;
                  }

                  double var42;
                  if (entityiterator instanceof CreakingTallEntity) {
                     CreakingTallEntity _datEntI = (CreakingTallEntity)entityiterator;
                     var42 = (double)((Integer)_datEntI.getEntityData().get(CreakingTallEntity.DATA_Z_Block)).intValue();
                  } else {
                     var42 = 0.0D;
                  }

                  var36 = new Vec3(var38, var40, var42);
                  entity.lookAt(var34, var36);
               } else if (entityiterator == (Entity)world.getEntitiesOfClass(CreakingHoldEntity.class, AABB.ofSize(new Vec3(x, y, z), 4.0D, 4.0D, 4.0D), (e) -> true).stream().sorted(((new Object() {
                  Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                     return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
                  }
               })).compareDistOf(x, y, z)).findFirst().orElse(null)) {
                  EntityAnchorArgument.Anchor var35 = Anchor.EYES;
                  Vec3 var37;
                  double var39;
                  if (entityiterator instanceof CreakingHoldEntity) {
                     CreakingHoldEntity _datEntI = (CreakingHoldEntity)entityiterator;
                     var39 = (double)((Integer)_datEntI.getEntityData().get(CreakingHoldEntity.DATA_X_Block)).intValue();
                  } else {
                     var39 = 0.0D;
                  }

                  double var41;
                  if (entityiterator instanceof CreakingHoldEntity) {
                     CreakingHoldEntity _datEntI = (CreakingHoldEntity)entityiterator;
                     var41 = (double)((Integer)_datEntI.getEntityData().get(CreakingHoldEntity.DATA_Y_Block)).intValue();
                  } else {
                     var41 = 0.0D;
                  }

                  double var43;
                  if (entityiterator instanceof CreakingHoldEntity) {
                     CreakingHoldEntity _datEntI = (CreakingHoldEntity)entityiterator;
                     var43 = (double)((Integer)_datEntI.getEntityData().get(CreakingHoldEntity.DATA_Z_Block)).intValue();
                  } else {
                     var43 = 0.0D;
                  }

                  var37 = new Vec3(var39, var41, var43);
                  entity.lookAt(var35, var37);
               }

               for(int index0 = 0; index0 < 20; ++index0) {
                  final Entity _ei = entityiterator;
                  CkBoot.queueServerWork((int)wait, () -> {
                     if (_ei == (Entity)world.getEntitiesOfClass(CreakingEntity.class, AABB.ofSize(new Vec3(x, y, z), 4.0D, 4.0D, 4.0D), (e) -> true).stream().sorted(((new Object() {
                        Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                           return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
                        }
                     })).compareDistOf(x, y, z)).findFirst().orElse(null)) {
                        EntityAnchorArgument.Anchor var10001 = Anchor.EYES;
                        Vec3 var10002;
                        double var10004;
                        if (_ei instanceof CreakingEntity) {
                           CreakingEntity _datEntI = (CreakingEntity)_ei;
                           var10004 = (double)((Integer)_datEntI.getEntityData().get(CreakingEntity.DATA_X_Block)).intValue();
                        } else {
                           var10004 = 0.0D;
                        }

                        double var10005;
                        if (_ei instanceof CreakingEntity) {
                           CreakingEntity _datEntI = (CreakingEntity)_ei;
                           var10005 = (double)((Integer)_datEntI.getEntityData().get(CreakingEntity.DATA_Y_Block)).intValue();
                        } else {
                           var10005 = 0.0D;
                        }

                        double var10006;
                        if (_ei instanceof CreakingEntity) {
                           CreakingEntity _datEntI = (CreakingEntity)_ei;
                           var10006 = (double)((Integer)_datEntI.getEntityData().get(CreakingEntity.DATA_Z_Block)).intValue();
                        } else {
                           var10006 = 0.0D;
                        }

                        var10002 = new Vec3(var10004, var10005, var10006);
                        entity.lookAt(var10001, var10002);
                        if (!entity.level().isClientSide() && entity.getServer() != null) {
                           Commands var10000 = entity.getServer().getCommands();
                           CommandSourceStack var26 = new CommandSourceStack(CommandSource.NULL, entity.position(), entity.getRotationVector(), entity.level() instanceof ServerLevel ? (ServerLevel)entity.level() : null, 4, entity.getName().getString(), entity.getDisplayName(), entity.level().getServer(), entity);
                           String var31 = (new DecimalFormat("##.##")).format(Mth.nextDouble(RandomSource.create(), -0.4D, 0.4D));
                           String var10003 = (new DecimalFormat("##.##")).format(Mth.nextDouble(RandomSource.create(), -0.4D, 0.4D));
                           String var38 = (new DecimalFormat("##.##")).format(Mth.nextDouble(RandomSource.create(), -0.4D, 0.4D));
                           int var43;
                           if (_ei instanceof CreakingEntity) {
                              CreakingEntity _datEntI = (CreakingEntity)_ei;
                              var43 = _datEntI.getEntityData().get(CreakingEntity.DATA_Prum_Radius);
                           } else {
                              var43 = 0;
                           }

                           String var44 = var43 + 5 < 10 ? " ^ ^1000 ^1000000 0.00000" : " ^ ^1000 ^1000000 0.0000";
                           DecimalFormat var51 = new DecimalFormat("##.##");
                           int var10007;
                           if (_ei instanceof CreakingEntity) {
                              CreakingEntity _datEntI = (CreakingEntity)_ei;
                              var10007 = _datEntI.getEntityData().get(CreakingEntity.DATA_Prum_Radius);
                           } else {
                              var10007 = 0;
                           }

                           var10000.performPrefixedCommand(var26, "/particle groidcinematics:ck_creakinglocate ~" + var31 + " ~" + var10003 + " ~" + var38 + var44 + var51.format((long)(var10007 + 5)) + " 0");
                        }
                     } else if (_ei == (Entity)world.getEntitiesOfClass(CreakingTallEntity.class, AABB.ofSize(new Vec3(x, y, z), 4.0D, 4.0D, 4.0D), (e) -> true).stream().sorted(((new Object() {
                        Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                           return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
                        }
                     })).compareDistOf(x, y, z)).findFirst().orElse(null)) {
                        EntityAnchorArgument.Anchor var27 = Anchor.EYES;
                        Vec3 var32;
                        double var39;
                        if (_ei instanceof CreakingTallEntity) {
                           CreakingTallEntity _datEntI = (CreakingTallEntity)_ei;
                           var39 = (double)((Integer)_datEntI.getEntityData().get(CreakingTallEntity.DATA_X_Block)).intValue();
                        } else {
                           var39 = 0.0D;
                        }

                        double var45;
                        if (_ei instanceof CreakingTallEntity) {
                           CreakingTallEntity _datEntI = (CreakingTallEntity)_ei;
                           var45 = (double)((Integer)_datEntI.getEntityData().get(CreakingTallEntity.DATA_Y_Block)).intValue();
                        } else {
                           var45 = 0.0D;
                        }

                        double var52;
                        if (_ei instanceof CreakingTallEntity) {
                           CreakingTallEntity _datEntI = (CreakingTallEntity)_ei;
                           var52 = (double)((Integer)_datEntI.getEntityData().get(CreakingTallEntity.DATA_Z_Block)).intValue();
                        } else {
                           var52 = 0.0D;
                        }

                        var32 = new Vec3(var39, var45, var52);
                        entity.lookAt(var27, var32);
                        if (!entity.level().isClientSide() && entity.getServer() != null) {
                           Commands var24 = entity.getServer().getCommands();
                           CommandSourceStack var28 = new CommandSourceStack(CommandSource.NULL, entity.position(), entity.getRotationVector(), entity.level() instanceof ServerLevel ? (ServerLevel)entity.level() : null, 4, entity.getName().getString(), entity.getDisplayName(), entity.level().getServer(), entity);
                           String var33 = (new DecimalFormat("##.##")).format(Mth.nextDouble(RandomSource.create(), -0.4D, 0.4D));
                           String var36 = (new DecimalFormat("##.##")).format(Mth.nextDouble(RandomSource.create(), -0.4D, 0.4D));
                           String var40 = (new DecimalFormat("##.##")).format(Mth.nextDouble(RandomSource.create(), -0.4D, 0.4D));
                           int var46;
                           if (_ei instanceof CreakingTallEntity) {
                              CreakingTallEntity _datEntI = (CreakingTallEntity)_ei;
                              var46 = _datEntI.getEntityData().get(CreakingTallEntity.DATA_Prum_Radius);
                           } else {
                              var46 = 0;
                           }

                           String var47 = var46 + 5 < 10 ? " ^ ^1000 ^1000000 0.00000" : " ^ ^1000 ^1000000 0.0000";
                           DecimalFormat var53 = new DecimalFormat("##.##");
                           int var56;
                           if (_ei instanceof CreakingTallEntity) {
                              CreakingTallEntity _datEntI = (CreakingTallEntity)_ei;
                              var56 = _datEntI.getEntityData().get(CreakingTallEntity.DATA_Prum_Radius);
                           } else {
                              var56 = 0;
                           }

                           var24.performPrefixedCommand(var28, "/particle groidcinematics:ck_creakinglocate ~" + var33 + " ~" + var36 + " ~" + var40 + var47 + var53.format((long)(var56 + 5)) + " 0");
                        }
                     } else if (_ei == (Entity)world.getEntitiesOfClass(CreakingHoldEntity.class, AABB.ofSize(new Vec3(x, y, z), 4.0D, 4.0D, 4.0D), (e) -> true).stream().sorted(((new Object() {
                        Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                           return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
                        }
                     })).compareDistOf(x, y, z)).findFirst().orElse(null)) {
                        EntityAnchorArgument.Anchor var29 = Anchor.EYES;
                        Vec3 var34;
                        double var41;
                        if (_ei instanceof CreakingHoldEntity) {
                           CreakingHoldEntity _datEntI = (CreakingHoldEntity)_ei;
                           var41 = (double)((Integer)_datEntI.getEntityData().get(CreakingHoldEntity.DATA_X_Block)).intValue();
                        } else {
                           var41 = 0.0D;
                        }

                        double var48;
                        if (_ei instanceof CreakingHoldEntity) {
                           CreakingHoldEntity _datEntI = (CreakingHoldEntity)_ei;
                           var48 = (double)((Integer)_datEntI.getEntityData().get(CreakingHoldEntity.DATA_Y_Block)).intValue();
                        } else {
                           var48 = 0.0D;
                        }

                        double var54;
                        if (_ei instanceof CreakingHoldEntity) {
                           CreakingHoldEntity _datEntI = (CreakingHoldEntity)_ei;
                           var54 = (double)((Integer)_datEntI.getEntityData().get(CreakingHoldEntity.DATA_Z_Block)).intValue();
                        } else {
                           var54 = 0.0D;
                        }

                        var34 = new Vec3(var41, var48, var54);
                        entity.lookAt(var29, var34);
                        if (!entity.level().isClientSide() && entity.getServer() != null) {
                           Commands var25 = entity.getServer().getCommands();
                           CommandSourceStack var30 = new CommandSourceStack(CommandSource.NULL, entity.position(), entity.getRotationVector(), entity.level() instanceof ServerLevel ? (ServerLevel)entity.level() : null, 4, entity.getName().getString(), entity.getDisplayName(), entity.level().getServer(), entity);
                           String var35 = (new DecimalFormat("##.##")).format(Mth.nextDouble(RandomSource.create(), -0.4D, 0.4D));
                           String var37 = (new DecimalFormat("##.##")).format(Mth.nextDouble(RandomSource.create(), -0.4D, 0.4D));
                           String var42 = (new DecimalFormat("##.##")).format(Mth.nextDouble(RandomSource.create(), -0.4D, 0.4D));
                           int var49;
                           if (_ei instanceof CreakingHoldEntity) {
                              CreakingHoldEntity _datEntI = (CreakingHoldEntity)_ei;
                              var49 = _datEntI.getEntityData().get(CreakingHoldEntity.DATA_Prum_Radius);
                           } else {
                              var49 = 0;
                           }

                           String var50 = var49 + 5 < 10 ? " ^ ^1000 ^1000000 0.00000" : " ^ ^1000 ^1000000 0.0000";
                           DecimalFormat var55 = new DecimalFormat("##.##");
                           int var57;
                           if (_ei instanceof CreakingHoldEntity) {
                              CreakingHoldEntity _datEntI = (CreakingHoldEntity)_ei;
                              var57 = _datEntI.getEntityData().get(CreakingHoldEntity.DATA_Prum_Radius);
                           } else {
                              var57 = 0;
                           }

                           var25.performPrefixedCommand(var30, "/particle groidcinematics:ck_creakinglocate ~" + var35 + " ~" + var37 + " ~" + var42 + var50 + var55.format((long)(var57 + 5)) + " 0");
                        }
                     }

                  });
                  wait += 2.0D;
               }
            }

            CkBoot.queueServerWork(5, () -> {
               if (!entity.level().isClientSide()) {
                  entity.discard();
               }

            });
         }
      }
   }
}
