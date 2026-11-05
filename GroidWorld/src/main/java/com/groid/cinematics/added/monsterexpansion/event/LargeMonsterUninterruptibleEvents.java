package com.groid.cinematics.added.monsterexpansion.event;

import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import com.groid.cinematics.added.monsterexpansion.entity.custom.AbstractLargeMonster;

@EventBusSubscriber
public class LargeMonsterUninterruptibleEvents {
   public LargeMonsterUninterruptibleEvents() {
   }

   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public static void onLargeMonsterHurt(LivingHurtEvent event) {
      LivingEntity var2 = event.getEntity();
      if (var2 instanceof AbstractLargeMonster<?, ?> skrythe) {
         if (skrythe.isApplyingQueuedDamage()) {
            return;
         }

         if (skrythe.isAttacking()) {
            event.setCanceled(true);
            skrythe.queueDamage(event.getSource(), event.getAmount());
         }
      }

   }
}
