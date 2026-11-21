package com.groid.cinematics.added.mechmonstrosity.procedures;

import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import com.groid.cinematics.added.mechmonstrosity.MechmonstrosityMod;
import com.groid.cinematics.added.mechmonstrosity.entity.MechMonstrosityEntity;
import com.groid.cinematics.added.mechmonstrosity.init.MechmonstrosityModAttributes;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class MBA08TFProcedure {
   public static void execute(LevelAccessor world, Entity entity) {
      if (entity != null) {
         double DX = 0.0;
         double DZ = 0.0;
         double dis = 0.0;
         if (entity.isAlive()) {
            if (((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MMM.get()).getBaseValue() == 8.0) {
               dis = 2.0;
               DX = entity.getX() + entity.getLookAngle().x * dis;
               DZ = entity.getZ() + entity.getLookAngle().z * dis;
               entity.getPersistentData().putBoolean("MBA081TF", true);
               Vec3 _center = new Vec3(DX, entity.getY() + (double)entity.getBbHeight() * 0.2, DZ);
               List _entfound = (List)world.getEntitiesOfClass(Entity.class, (new AABB(_center, _center)).inflate(4.5), (e) -> {
                  return true;
               }).stream().sorted(Comparator.comparingDouble((_entcnd) -> {
                  return _entcnd.distanceToSqr(_center);
               })).collect(Collectors.toList());
               Iterator var10 = _entfound.iterator();

               label49:
               while(true) {
                  LivingEntity var10000;
                  Entity entityiterator;
                  do {
                     do {
                        if (!var10.hasNext()) {
                           break label49;
                        }

                        entityiterator = (Entity)var10.next();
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

                  if (!(entityiterator instanceof MechMonstrosityEntity) && entity.getPersistentData().getBoolean("MBA081TF")) {
                     entity.getPersistentData().putBoolean("MBA081TF", false);
                     ((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MMM.get()).setBaseValue(9.0);
                  }
               }
            }

            if (((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MMM.get()).getBaseValue() == 9.0) {
               entity.getPersistentData().putDouble("MBWALK", 0.0);
               MechmonstrosityMod.queueServerWork(1, () -> {
                  ((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MMM.get()).setBaseValue(0.0);
               });
               MechmonstrosityMod.queueServerWork(8, () -> {
                  A08Procedure.execute(world, entity);
               });
               MechmonstrosityMod.queueServerWork(19, () -> {
                  MBLOOKProcedure.execute(world, entity);
               });
               MechmonstrosityMod.queueServerWork(25, () -> {
                  ((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MMM.get()).setBaseValue(0.0);
                  entity.getPersistentData().putDouble("MBTICK", 0.0);
                  entity.getPersistentData().putDouble("MBWALK", 0.0);
               });
            }
         }

      }
   }
}
