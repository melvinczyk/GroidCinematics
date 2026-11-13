package com.groid.cinematics.added.legend.event;

import com.groid.cinematics.added.legend.LegendRules;
import com.groid.cinematics.added.legend.entity.boss.LegendBoss;
import com.groid.cinematics.added.legend.LbEffects;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "groidcinematics"
)
public final class DeepWound {
   private static final Map<LivingEntity, float[]> CEILING = new WeakHashMap();

   private DeepWound() {
   }

   public static void inflict(LivingEntity victim) {
      int seconds = LegendRules.DEEP_WOUND_SECONDS.get();
      if (seconds > 0 && !victim.level().isClientSide && !(victim instanceof LegendBoss) && victim.isAlive()) {
         if (victim instanceof Player) {
            Player player = (Player)victim;
            if (player.isCreative() || player.isSpectator()) {
               return;
            }
         }

         if (!victim.hasEffect((MobEffect)LbEffects.DEEP_WOUND.get())) {
            CEILING.put(victim, new float[]{victim.getHealth(), victim.getAbsorptionAmount()});
         }

         victim.addEffect(new MobEffectInstance((MobEffect)LbEffects.DEEP_WOUND.get(), seconds * 20, 0, false, true, true));
      }
   }

   public static boolean isWounded(LivingEntity entity) {
      return entity.hasEffect((MobEffect)LbEffects.DEEP_WOUND.get());
   }

   @SubscribeEvent(
      priority = EventPriority.LOWEST
   )
   public static void onDamaged(LivingDamageEvent event) {
      if (event.getAmount() > 0.0F && event.getSource().getEntity() instanceof LegendBoss) {
         inflict(event.getEntity());
      }

   }

   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public static void onHeal(LivingHealEvent event) {
      if (isWounded(event.getEntity())) {
         event.setCanceled(true);
      }

   }

   @SubscribeEvent
   public static void onTick(LivingEvent.LivingTickEvent event) {
      LivingEntity entity = event.getEntity();
      if (!entity.level().isClientSide) {
         if (!isWounded(entity)) {
            if (!CEILING.isEmpty()) {
               CEILING.remove(entity);
            }

         } else {
            float[] ceiling = (float[])CEILING.get(entity);
            if (ceiling == null) {
               CEILING.put(entity, new float[]{entity.getHealth(), entity.getAbsorptionAmount()});
            } else {
               if (entity.isAlive() && entity.getHealth() > ceiling[0]) {
                  entity.setHealth(ceiling[0]);
               }

               if (entity.getAbsorptionAmount() > ceiling[1]) {
                  entity.setAbsorptionAmount(ceiling[1]);
               }

               ceiling[0] = entity.getHealth();
               ceiling[1] = entity.getAbsorptionAmount();
            }
         }
      }
   }
}
