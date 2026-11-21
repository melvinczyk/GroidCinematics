package com.groid.cinematics.added.monsterexpansion.event;

import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import com.groid.cinematics.added.monsterexpansion.effect.ModEffects;

@EventBusSubscriber(
   modid = "monsterexpansion"
)
public class BlindedEffectEvents {
   public BlindedEffectEvents() {
   }

   @SubscribeEvent
   public static void onTargetSet(LivingChangeTargetEvent event) {
      if (event.getEntity().hasEffect((MobEffect)ModEffects.BLINDED.get()) && event.getNewTarget() != null) {
         event.setCanceled(true);
      }

   }
}
