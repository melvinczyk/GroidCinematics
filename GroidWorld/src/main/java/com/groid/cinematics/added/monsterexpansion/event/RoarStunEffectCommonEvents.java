package com.groid.cinematics.added.monsterexpansion.event;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import com.groid.cinematics.added.monsterexpansion.effect.ModEffects;

@EventBusSubscriber(
   modid = "monsterexpansion"
)
public class RoarStunEffectCommonEvents {
   public RoarStunEffectCommonEvents() {
   }

   @SubscribeEvent
   public static void onAttack(AttackEntityEvent event) {
      if (event.getEntity().hasEffect((MobEffect)ModEffects.DISCOMBOBULATED.get())) {
         event.setCanceled(true);
      }

   }

   @SubscribeEvent
   public static void onInteract(PlayerInteractEvent.RightClickItem event) {
      if (event.getEntity().hasEffect((MobEffect)ModEffects.DISCOMBOBULATED.get())) {
         event.setCanceled(true);
      }

   }

   @SubscribeEvent
   public static void onBlockInteract(PlayerInteractEvent.RightClickBlock event) {
      if (event.getEntity().hasEffect((MobEffect)ModEffects.DISCOMBOBULATED.get())) {
         event.setCanceled(true);
      }

   }

   @SubscribeEvent
   public static void onBlockPlace(PlayerInteractEvent.RightClickBlock event) {
      if (event.getEntity().hasEffect((MobEffect)ModEffects.DISCOMBOBULATED.get())) {
         event.setCanceled(true);
      }

   }

   @SubscribeEvent
   public static void onLivingJump(LivingEvent.LivingJumpEvent event) {
      LivingEntity var2 = event.getEntity();
      if (var2 instanceof Player player) {
         if (player.hasEffect((MobEffect)ModEffects.DISCOMBOBULATED.get())) {
            player.setDeltaMovement(player.getDeltaMovement().multiply(1.0D, 0.0D, 1.0D));
         }
      }

   }
}
