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

   public static boolean canApplyCommanded(LivingEntity entity) {
      if (entity instanceof Mob mob) {
         if (!(entity instanceof Player) && !entity.getType().is(AntarchyTags.Entities.COMMANDED_BLACKLIST) && !mob.isNoAi()) {
            return true;
         }
      }

      return false;
   }

}
