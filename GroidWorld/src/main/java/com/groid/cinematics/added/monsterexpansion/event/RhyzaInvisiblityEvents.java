package com.groid.cinematics.added.monsterexpansion.event;

import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import com.groid.cinematics.added.monsterexpansion.entity.custom.RhyzaEntity;

@EventBusSubscriber(
   modid = "monsterexpansion"
)
public class RhyzaInvisiblityEvents {
   public RhyzaInvisiblityEvents() {
   }

   @SubscribeEvent
   public static void onMobTarget(LivingChangeTargetEvent event) {
      LivingEntity newTarget = event.getNewTarget();
      if (newTarget != null) {
         if (newTarget instanceof RhyzaEntity) {
            RhyzaEntity rhyza = (RhyzaEntity)newTarget;
            if (rhyza.isInvisible()) {
               event.setNewTarget((LivingEntity)null);
            }
         }

      }
   }
}
