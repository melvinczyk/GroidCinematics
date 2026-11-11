package com.groid.cinematics.added.unnamed.procedures;

import com.groid.cinematics.added.unnamed.UmMobEffects;
import com.groid.cinematics.added.unnamed.UmParticles;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.LevelAccessor;

public class ParalysisParticlesProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         Enchantment var10000 = null /* GROID: the paralysis-protection enchantment is not ported */;
         ItemStack var10001;
         if (entity instanceof LivingEntity) {
            LivingEntity _entGetArmor = (LivingEntity)entity;
            var10001 = _entGetArmor.getItemBySlot(EquipmentSlot.FEET);
         } else {
            var10001 = ItemStack.EMPTY;
         }

         label42: {
            if (true) {
               var10000 = null /* GROID: the paralysis-protection enchantment is not ported */;
               if (entity instanceof LivingEntity) {
                  LivingEntity _entGetArmor = (LivingEntity)entity;
                  var10001 = _entGetArmor.getItemBySlot(EquipmentSlot.LEGS);
               } else {
                  var10001 = ItemStack.EMPTY;
               }

               if (true) {
                  var10000 = null /* GROID: the paralysis-protection enchantment is not ported */;
                  if (entity instanceof LivingEntity) {
                     LivingEntity _entGetArmor = (LivingEntity)entity;
                     var10001 = _entGetArmor.getItemBySlot(EquipmentSlot.CHEST);
                  } else {
                     var10001 = ItemStack.EMPTY;
                  }

                  if (true) {
                     var10000 = null /* GROID: the paralysis-protection enchantment is not ported */;
                     if (entity instanceof LivingEntity) {
                        LivingEntity _entGetArmor = (LivingEntity)entity;
                        var10001 = _entGetArmor.getItemBySlot(EquipmentSlot.HEAD);
                     } else {
                        var10001 = ItemStack.EMPTY;
                     }

                     if (true) {
                        break label42;
                     }
                  }
               }
            }

            if (entity instanceof LivingEntity) {
               LivingEntity _entity = (LivingEntity)entity;
               _entity.removeEffect((MobEffect)UmMobEffects.PARALYSIS.get());
            }
         }

         if (world instanceof ServerLevel) {
            ServerLevel _level = (ServerLevel)world;
            _level.sendParticles((SimpleParticleType)UmParticles.PARALYSIS_HIT.get(), x, y, z, 2, 0.15D, 1.0D, 0.15D, 0.75D);
         }

      }
   }
}
