package com.groid.cinematics.added.mechmonstrosity.procedures;

import javax.annotation.Nullable;
import com.groid.cinematics.added.mechmonstrosity.entity.MechMonstrosityEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class EntityHITProcedure {
   @SubscribeEvent
   public static void onEntityAttacked(LivingAttackEvent event) {
      if (event != null && event.getEntity() != null) {
         execute(event, event.getEntity(), event.getSource().getDirectEntity());
      }

   }

   public static void execute(Entity entity, Entity immediatesourceentity) {
      execute((Event)null, entity, immediatesourceentity);
   }

   private static void execute(@Nullable Event event, Entity entity, Entity immediatesourceentity) {
      if (entity != null && immediatesourceentity != null) {
         if (!entity.level().isClientSide) {
            if (entity.getPersistentData().getBoolean("EntityHIT") && event != null && event.isCancelable()) {
               event.setCanceled(true);
            }

            if (entity instanceof MechMonstrosityEntity && immediatesourceentity instanceof Projectile) {
               if (event != null && event.isCancelable()) {
                  event.setCanceled(true);
               }

               entity.hurt(entity.damageSources().generic(), 1.0F);
            }
         }

      }
   }
}
