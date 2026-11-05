package com.groid.cinematics.added.monsterexpansion.event;

import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "monsterexpansion"
)
public class LethargyInflictionEvents {
   public LethargyInflictionEvents() {
   }

   @SubscribeEvent
   public static void onFoodEaten(LivingEntityUseItemEvent.Finish event) {
   }
}
