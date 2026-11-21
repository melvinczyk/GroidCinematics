package com.groid.cinematics.added.soulslike.cinder;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

public final class CinderBossEvents {
   public static final TagKey<DamageType> MAGIC_DAMAGE = TagKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics", "cinder/magic_damage"));

   private CinderBossEvents() {
   }

   static boolean isMagic(DamageSource source) {
      return source.is(MAGIC_DAMAGE) || source.is(DamageTypeTags.WITCH_RESISTANT_TO);
   }

   @SubscribeEvent
   public static void magicTaken(LivingHurtEvent event) {
      LivingEntity factor = event.getEntity();
      if (factor instanceof CinderBossEntity boss) {
         if (isMagic(event.getSource())) {
            float factor2 = boss.configBoss().magicTaken();
            if (factor2 != 1.0F) {
               event.setAmount(event.getAmount() * factor2);
            }

            return;
         }
      }

   }

   @SubscribeEvent
   public static void scaleDamage(LivingHurtEvent event) {
      Entity amount = event.getSource().getEntity();
      if (amount instanceof CinderBossEntity boss) {
         if (event.getEntity() != boss) {
            float amount2 = event.getAmount() * boss.configBoss().damage();
            float share = boss.configBoss().hpDamage();
            if (share > 0.0F && amount2 > 0.0F) {
               amount2 += Math.min(amount2, event.getEntity().getMaxHealth() * share);
            }

            event.setAmount(amount2);
            return;
         }
      }

   }

   @SubscribeEvent(
      priority = EventPriority.LOWEST,
      receiveCanceled = true
   )
   public static void keepTicking(LivingEvent.LivingTickEvent event) {
      if (event.getEntity() instanceof CinderBossEntity && event.isCanceled()) {
         event.setCanceled(false);
      }

   }

   @SubscribeEvent
   public static void targetsBoss(LivingChangeTargetEvent event) {
      LivingEntity var2 = event.getNewTarget();
      if (var2 instanceof CinderBossEntity boss) {
         if (!event.getEntity().level().isClientSide()) {
            boss.enlist(event.getEntity());
         }
      }

   }
}
