package com.groid.cinematics.added.monsterexpansion.event;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import com.groid.cinematics.added.monsterexpansion.effect.ModEffects;

@EventBusSubscriber(
   modid = "monsterexpansion"
)
public class BleedingEffectEvents {
   private static final Map<UUID, Vec3> previousPositions = new HashMap();

   public BleedingEffectEvents() {
   }

   @SubscribeEvent
   public static void onLivingTick(LivingEvent.LivingTickEvent event) {
      LivingEntity living = event.getEntity();
      if (living instanceof Player player) {
         if (!player.level().isClientSide()) {
            if (!player.hasEffect((MobEffect)ModEffects.BLEEDING.get())) {
               previousPositions.remove(player.getUUID());
            } else {
               MobEffectInstance instance = player.getEffect((MobEffect)ModEffects.BLEEDING.get());
               if (instance != null) {
                  int currentDuration = instance.getDuration();
                  if (currentDuration > 1) {
                     Vec3 currentPos = player.position();
                     Vec3 lastPos = (Vec3)previousPositions.getOrDefault(player.getUUID(), currentPos);
                     double distSqr = currentPos.distanceToSqr(lastPos);
                     boolean isMoving = distSqr > 4.0E-4D;
                     previousPositions.put(player.getUUID(), currentPos);
                     int newDuration = currentDuration;
                     boolean shouldUpdate = false;
                     if (player.isSprinting()) {
                        newDuration = currentDuration + 1;
                        shouldUpdate = true;
                     } else if (player.isCrouching() && !isMoving) {
                        if (currentDuration > 4) {
                           newDuration = currentDuration - 3;
                           shouldUpdate = true;
                        }
                     } else if (isMoving && player.tickCount % 2 == 0) {
                        newDuration = currentDuration + 1;
                        shouldUpdate = true;
                     }

                     if (shouldUpdate) {
                        MobEffectInstance newInstance = new MobEffectInstance((MobEffect)ModEffects.BLEEDING.get(), newDuration, instance.getAmplifier(), instance.isAmbient(), instance.isVisible(), instance.showIcon());
                        player.removeEffect((MobEffect)ModEffects.BLEEDING.get());
                        player.addEffect(newInstance);
                     }

                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
      previousPositions.remove(event.getEntity().getUUID());
   }
}
