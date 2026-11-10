package com.groid.cinematics.added.antarchy.effect;

import com.groid.cinematics.added.antarchy.config.AntarchySettings;
import com.groid.cinematics.added.antarchy.entity.nightmare.NightmareBiteEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public final class DreadMobEffect extends MobEffect {
   public DreadMobEffect() {
      super(MobEffectCategory.HARMFUL, 1706522);
   }

   public void applyEffectTick(LivingEntity entity, int amplifier) {
      if (AntarchySettings.dreadHallucinationMobsEnabled() && entity instanceof Player player) {
         Level minTicks$t = entity.level();
         if (minTicks$t instanceof ServerLevel serverLevel) {
            int minTicks = Math.max(1, (int)Math.round(AntarchySettings.dreadHallucinationMobMinInterval() * 20.0D));
            int maxTicks = Math.max(minTicks, (int)Math.round(AntarchySettings.dreadHallucinationMobMaxInterval() * 20.0D));
            int averageTicks = (minTicks + maxTicks) / 2;
            if (player.getRandom().nextInt(averageTicks) == 0) {
               NightmareBiteEntity.spawnAt(serverLevel, player, false);
            }
         }
      }

   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }
}
