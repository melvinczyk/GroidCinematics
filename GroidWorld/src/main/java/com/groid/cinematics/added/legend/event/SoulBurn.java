package com.groid.cinematics.added.legend.event;

import com.groid.cinematics.added.legend.LbEffects;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "groidcinematics"
)
public final class SoulBurn {
   private static final int DURATION = 120;
   private static final int MAX_AMPLIFIER = 2;
   private static final float[] HEALING_CUT = new float[]{0.25F, 0.5F, 0.75F};

   private SoulBurn() {
   }

   public static void add(LivingEntity victim) {
      MobEffectInstance burning = victim.getEffect((MobEffect)LbEffects.SOUL_BURN.get());
      int amplifier = burning == null ? 0 : Math.min(burning.getAmplifier() + 1, 2);
      victim.addEffect(new MobEffectInstance((MobEffect)LbEffects.SOUL_BURN.get(), 120, amplifier, false, false, true));
      victim.level().playSound((Player)null, victim.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 1.0F, 1.3F + (float)amplifier * 0.2F);
   }

   @SubscribeEvent
   public static void onHeal(LivingHealEvent event) {
      MobEffectInstance burning = event.getEntity().getEffect((MobEffect)LbEffects.SOUL_BURN.get());
      if (burning != null) {
         event.setAmount(event.getAmount() * (1.0F - HEALING_CUT[Math.min(burning.getAmplifier(), 2)]));
      }

   }
}
