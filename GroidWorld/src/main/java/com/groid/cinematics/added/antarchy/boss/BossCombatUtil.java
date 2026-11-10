package com.groid.cinematics.added.antarchy.boss;

import com.groid.cinematics.added.antarchy.config.AntarchySettings;
import com.groid.cinematics.added.antarchy.AntarchyTags;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

public final class BossCombatUtil {
   private static final Map<UUID, BossCombatUtil.MagicWindowState> MAGIC_WINDOWS = new HashMap();
   private static final Map<UUID, Long> MAGIC_WARD_EXPIRY_TICK = new HashMap();
   private static final Map<UUID, Integer> MAGIC_WARD_BREACH_COUNTS = new HashMap();

   private BossCombatUtil() {
   }

   public static boolean isOutOfDamageRange(Mob boss, double range) {
      if (range <= 0.0D) {
         return false;
      } else {
         return boss.level().getNearestPlayer(boss, range) == null;
      }
   }

   public static float damageRangeMultiplier(LivingEntity boss, DamageSource source, double fullRange, double zeroRange) {
      Entity attacker = source.getEntity();
      if (!(fullRange <= 0.0D) && attacker != null && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         double distance = (double)attacker.distanceTo(boss);
         if (distance <= fullRange) {
            return 1.0F;
         } else {
            return distance >= zeroRange ? 0.0F : (float)((zeroRange - distance) / (zeroRange - fullRange));
         }
      } else {
         return 1.0F;
      }
   }

   public static void clampHalfHealthCrossing(LivingEntity boss, float preHitHealth, DamageSource source) {
      if (!source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         clampHalfHealthCrossing(boss, preHitHealth);
      }
   }

   public static void clampHalfHealthCrossing(LivingEntity boss, float preHitHealth) {
      float halfHealth = boss.getMaxHealth() * 0.5F;
      if (preHitHealth > halfHealth && boss.getHealth() < halfHealth) {
         boss.setHealth(halfHealth);
      }

   }

   public static boolean isMagicBurstSource(DamageSource source) {
      if (source.is(AntarchyTags.DamageType.ANTARCHY_MAGIC_BURST)) {
         return true;
      } else {
         ResourceLocation typeId = (ResourceLocation)source.typeHolder().unwrapKey().map(ResourceKey::location).orElse((Object)null);
         if (typeId == null) {
            return false;
         } else {
            for(String namespace : AntarchySettings.magicBurstDamageNamespaces()) {
               if (typeId.getNamespace().equals(namespace)) {
                  return true;
               }
            }

            return false;
         }
      }
   }

   public static float trackMagicBurstWindow(LivingEntity boss, float amount, int windowTicks) {
      long now = boss.level().getGameTime();
      BossCombatUtil.MagicWindowState state = (BossCombatUtil.MagicWindowState)MAGIC_WINDOWS.computeIfAbsent(boss.getUUID(), (id) -> new BossCombatUtil.MagicWindowState());
      if (now - state.windowStartTick >= (long)windowTicks) {
         state.windowStartTick = now;
         state.accumulated = 0.0F;
      }

      state.accumulated += amount;
      return state.accumulated;
   }

   public static float remainingWindowBudget(LivingEntity boss, float windowCap) {
      BossCombatUtil.MagicWindowState state = (BossCombatUtil.MagicWindowState)MAGIC_WINDOWS.get(boss.getUUID());
      if (state == null) {
         return windowCap;
      } else {
         long now = boss.level().getGameTime();
         return now - state.windowStartTick >= (long)AntarchySettings.bossMagicWindowTicks() ? windowCap : Math.max(0.0F, windowCap - state.accumulated);
      }
   }

   public static boolean isMagicWarded(LivingEntity boss) {
      Long expiryTick = (Long)MAGIC_WARD_EXPIRY_TICK.get(boss.getUUID());
      return expiryTick != null && boss.level().getGameTime() < expiryTick;
   }

   public static void triggerMagicWard(LivingEntity boss, int durationTicks) {
      MAGIC_WARD_EXPIRY_TICK.put(boss.getUUID(), boss.level().getGameTime() + (long)durationTicks);
      MAGIC_WARD_BREACH_COUNTS.remove(boss.getUUID());
   }

   public static int recordMagicWindowBreach(LivingEntity boss) {
      return MAGIC_WARD_BREACH_COUNTS.merge(boss.getUUID(), 1, Integer::sum);
   }

   private static final class MagicWindowState {
      long windowStartTick;
      float accumulated;
   }
}
