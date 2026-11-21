package com.groid.cinematics.added.mechmonstrosity.procedures;

import javax.annotation.Nullable;
import com.groid.cinematics.added.mechmonstrosity.entity.MechMonstrosityEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class EntityHIT02Procedure {
   @SubscribeEvent
   public static void onEntityAttacked(LivingHurtEvent event) {
      if (event != null && event.getEntity() != null) {
         execute(event, event.getEntity(), event.getSource().getEntity());
      }

   }

   public static void execute(Entity entity, Entity sourceentity) {
      execute((Event)null, entity, sourceentity);
   }

   private static void execute(@Nullable Event event, Entity entity, Entity sourceentity) {
      if (entity != null && sourceentity != null) {
         double DX = 0.0;
         double DY = 0.0;
         double DZ = 0.0;
         double dis = 0.0;
         if (!entity.level().isClientSide) {
            if (entity instanceof MechMonstrosityEntity && (new Vec3(entity.getX(), entity.getY(), entity.getZ())).distanceTo(new Vec3(sourceentity.getX(), sourceentity.getY(), sourceentity.getZ())) <= 4.0) {
               entity.makeStuckInBlock(Blocks.AIR.defaultBlockState(), new Vec3(0.25, 0.05, 0.25));
               entity.teleportTo(entity.getX(), entity.getY(), entity.getZ());
               if (entity instanceof ServerPlayer) {
                  ServerPlayer _serverPlayer = (ServerPlayer)entity;
                  _serverPlayer.connection.teleport(entity.getX(), entity.getY(), entity.getZ(), entity.getYRot(), entity.getXRot());
               }

               entity.setDeltaMovement(new Vec3(0.0, entity.getDeltaMovement().y() - 5.0, 0.0));
            }

            if (entity instanceof MechMonstrosityEntity && (new Vec3(entity.getX(), entity.getY(), entity.getZ())).distanceTo(new Vec3(sourceentity.getX(), sourceentity.getY(), sourceentity.getZ())) > 6.0) {
               sourceentity.getPersistentData().putDouble("MBENTITYHIT03", 2.0);
            }

            if (entity instanceof MechMonstrosityEntity) {
               sourceentity.getPersistentData().putDouble("MBTarget", 300.0);
            }
         }

      }
   }
}
