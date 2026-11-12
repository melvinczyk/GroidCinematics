package com.groid.cinematics.added.cftd.procedures;

import com.groid.cinematics.added.cftd.CfMobEffects;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class AbyssKazhdyiTikVoVriemiaEffiektaProcedure {
   public static void execute(Entity entity) {
      if (entity != null) {
         int var10000;
         label54: {
            if (entity instanceof LivingEntity) {
               LivingEntity _livEnt = (LivingEntity)entity;
               if (_livEnt.hasEffect((MobEffect)CfMobEffects.ALIENTATION.get())) {
                  var10000 = _livEnt.getEffect((MobEffect)CfMobEffects.ALIENTATION.get()).getDuration();
                  break label54;
               }
            }

            var10000 = 0;
         }

         if (var10000 == 0) {
            label47: {
               if (entity instanceof LivingEntity) {
                  LivingEntity _livEnt = (LivingEntity)entity;
                  if (_livEnt.hasEffect((MobEffect)CfMobEffects.DESPAIR.get())) {
                     var10000 = _livEnt.getEffect((MobEffect)CfMobEffects.DESPAIR.get()).getDuration();
                     break label47;
                  }
               }

               var10000 = 0;
            }

            if (var10000 == 0) {
               label41: {
                  if (entity instanceof LivingEntity) {
                     LivingEntity _livEnt = (LivingEntity)entity;
                     if (_livEnt.hasEffect((MobEffect)CfMobEffects.VENOM.get())) {
                        var10000 = _livEnt.getEffect((MobEffect)CfMobEffects.VENOM.get()).getDuration();
                        break label41;
                     }
                  }

                  var10000 = 0;
               }

               if (var10000 == 0) {
                  label35: {
                     if (entity instanceof LivingEntity) {
                        LivingEntity _livEnt = (LivingEntity)entity;
                        if (_livEnt.hasEffect(MobEffects.DARKNESS)) {
                           var10000 = _livEnt.getEffect(MobEffects.DARKNESS).getDuration();
                           break label35;
                        }
                     }

                     var10000 = 0;
                  }

                  if (var10000 == 0 && entity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)entity;
                     _entity.removeEffect((MobEffect)CfMobEffects.ABYSS.get());
                  }
               }
            }
         }

      }
   }
}
