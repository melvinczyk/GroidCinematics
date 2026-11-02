package com.groid.cinematics.added.mechmonstrosity.procedures;

import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class EntityHIT03Procedure {
   @SubscribeEvent
   public static void onEntityHealed(LivingHealEvent event) {
      execute(event, event.getEntity().level(), event.getEntity());
   }

   public static void execute(LevelAccessor world, Entity entity) {
      execute((Event)null, world, entity);
   }

   private static void execute(@Nullable Event event, LevelAccessor world, Entity entity) {
      if (entity != null) {
         if (!entity.level().isClientSide && entity.getPersistentData().getDouble("MBENTITYHIT03") >= 1.0) {
            if (event != null && event.isCancelable()) {
               event.setCanceled(true);
            }

            if (entity instanceof LivingEntity) {
               LivingEntity _entity = (LivingEntity)entity;
               float var10001;
               if (entity instanceof LivingEntity) {
                  LivingEntity _livEnt = (LivingEntity)entity;
                  var10001 = _livEnt.getHealth();
               } else {
                  var10001 = -1.0F;
               }

               _entity.setHealth((float)((double)var10001 + 1.0E-5));
            }

            if (world instanceof ServerLevel) {
               ServerLevel _level = (ServerLevel)world;
               _level.sendParticles(ParticleTypes.ANGRY_VILLAGER, entity.getX(), entity.getY() + (double)entity.getBbHeight() * 0.3, entity.getZ(), 4, 0.6, 1.1, 0.6, 0.35);
            }
         }

      }
   }
}
