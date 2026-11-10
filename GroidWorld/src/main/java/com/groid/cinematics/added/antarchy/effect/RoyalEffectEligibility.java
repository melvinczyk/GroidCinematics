package com.groid.cinematics.added.antarchy.effect;

import com.groid.cinematics.added.antarchy.AntarchyTags;
import com.groid.cinematics.added.antarchy.entity.royal.RoyalBossEntity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

/** GROID: the royal armour exemptions are gone with the armour (not ported). */
public final class RoyalEffectEligibility {
   private RoyalEffectEligibility() {
   }

   public static boolean isCommanded(MobEffectInstance instance) {
      return RoyalEffectHooks.commandedHolder() != null && instance.getEffect() == RoyalEffectHooks.commandedHolder();
   }

   public static boolean isDilated(MobEffectInstance instance) {
      return RoyalEffectHooks.dilatedHolder() != null && instance.getEffect() == RoyalEffectHooks.dilatedHolder();
   }

   public static boolean isContracted(MobEffectInstance instance) {
      return RoyalEffectHooks.contractedHolder() != null && instance.getEffect() == RoyalEffectHooks.contractedHolder();
   }

   public static boolean canApplyCommanded(LivingEntity entity) {
      if (entity instanceof Mob mob) {
         if (!(entity instanceof Player) && !entity.getType().is(AntarchyTags.Entities.COMMANDED_BLACKLIST) && !mob.isNoAi()) {
            return true;
         }
      }

      return false;
   }

   public static boolean canApplyDilated(LivingEntity entity) {
      return !entity.getType().is(AntarchyTags.Entities.DILATED_BLACKLIST) && !entity.getType().is(AntarchyTags.Entities.TIME_DILATION_IMMUNE);
   }

   public static boolean canApply(LivingEntity entity, MobEffectInstance instance) {
      if (isCommanded(instance)) {
         return canApplyCommanded(entity);
      } else {
         return isDilated(instance) ? canApplyDilated(entity) : true;
      }
   }

   public static boolean canUseCommandSource(Entity source) {
      return source instanceof Player || source instanceof RoyalBossEntity;
   }
}
