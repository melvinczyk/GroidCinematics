package com.groid.cinematics.added.monsterexpansion.event;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import com.groid.cinematics.added.monsterexpansion.effect.ModEffects;

@EventBusSubscriber(
   modid = "monsterexpansion"
)
public class CloakedEffectEvents {
   public CloakedEffectEvents() {
   }

   @SubscribeEvent
   public static void onTargetSet(LivingChangeTargetEvent event) {
      LivingEntity var2 = event.getNewTarget();
      if (var2 instanceof Player player) {
         if (player.hasEffect((MobEffect)ModEffects.CLOAKED.get())) {
            event.setNewTarget((LivingEntity)null);
         }
      }

   }
}
