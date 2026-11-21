package com.groid.cinematics.added.monsterexpansion.event;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import com.groid.cinematics.added.monsterexpansion.effect.ModEffects;

@EventBusSubscriber(
   modid = "monsterexpansion"
)
public class FrostveinEffectEvents {
   public FrostveinEffectEvents() {
   }

   @SubscribeEvent
   public static void onLivingTick(LivingEvent.LivingTickEvent event) {
      LivingEntity living = event.getEntity();
      if (living instanceof Player player) {
         if (!player.level().isClientSide()) {
            MobEffectInstance instance = player.getEffect((MobEffect)ModEffects.FROSTVEIN.get());
            if (instance != null) {
               if (instance.isVisible()) {
                  player.removeEffect((MobEffect)ModEffects.FROSTVEIN.get());
                  player.addEffect(new MobEffectInstance((MobEffect)ModEffects.FROSTVEIN.get(), instance.getDuration(), instance.getAmplifier(), instance.isAmbient(), false, instance.showIcon()));
               }

            }
         }
      }
   }
}
