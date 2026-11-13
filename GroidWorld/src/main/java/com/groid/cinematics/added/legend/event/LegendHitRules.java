package com.groid.cinematics.added.legend.event;

import com.groid.cinematics.added.legend.config.LegendTier;
import com.groid.cinematics.added.legend.entity.boss.LegendBoss;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "groidcinematics"
)
public final class LegendHitRules {
   private static final double GUARD_BREAK = 1.25D;
   private static final int SHIELD_COOLDOWN = 100;
   private static final float MATTER_PASS = 0.2F;
   private static final float HIT_CAP_SHARE = 0.05F;
   private static final float SECOND_CAP_SHARE = 0.06F;
   private static final Map<Player, Float> INCOMING = new WeakHashMap();
   private static final Map<LivingEntity, float[]> WINDOW = new WeakHashMap();

   private LegendHitRules() {
   }

   @SubscribeEvent(
      priority = EventPriority.HIGH
   )
   public static void onAttack(LivingAttackEvent event) {
      Entity _pm1 = event.getSource().getEntity();
      if (_pm1 instanceof LegendBoss boss) {
         LivingEntity var5 = event.getEntity();
         if (var5 instanceof Player player) {
            if (!player.level().isClientSide && player.isBlocking()) {
               double attack = boss.getAttributeValue(Attributes.ATTACK_DAMAGE);
               if (attack > 0.0D && (double)event.getAmount() >= attack * 1.25D) {
                  breakGuard(player);
               }

               return;
            }
         }
      }

   }

   @SubscribeEvent(
      priority = EventPriority.HIGH
   )
   public static void onHurt(LivingHurtEvent event) {
      Entity _pm2 = event.getSource().getEntity();
      if (_pm2 instanceof LegendBoss boss) {
         LivingEntity var6 = event.getEntity();
         if (var6 instanceof Player player) {
            double attack = boss.getAttributeValue(Attributes.ATTACK_DAMAGE);
            if (attack > 0.0D) {
               float cap = (float)(attack * LegendTier.heavyCap(boss));
               if (event.getAmount() > cap) {
                  event.setAmount(cap);
               }
            }

            if (wearsMatterArmor(player)) {
               INCOMING.put(player, event.getAmount());
            }

            return;
         }
      }

   }

   @SubscribeEvent(
      priority = EventPriority.LOWEST,
      receiveCanceled = true
   )
   public static void onHurtLast(LivingHurtEvent event) {
      LivingEntity _pm3 = event.getEntity();
      if (_pm3 instanceof Player player) {
         Float incoming = (Float)INCOMING.remove(player);
         if (incoming != null && event.getSource().getEntity() instanceof LegendBoss) {
            float floor = incoming * 0.2F;
            if (event.isCanceled() || event.getAmount() < floor) {
               event.setCanceled(false);
               event.setAmount(floor);
            }

         }
      }
   }

   @SubscribeEvent(
      priority = EventPriority.LOWEST
   )
   public static void onLegendDamaged(LivingDamageEvent event) {
      LivingEntity var2 = event.getEntity();
      if (var2 instanceof LegendBoss boss) {
         if (!isWorldDamage(event.getSource())) {
            event.setAmount(limit(boss, event.getAmount()));
            return;
         }
      }

   }

   static float limit(LivingEntity boss, float amount) {
      float max = boss.getMaxHealth();
      amount = Math.min(amount, max * 0.05F);
      float[] window = (float[])WINDOW.computeIfAbsent(boss, (b) -> new float[]{(float)b.tickCount, 0.0F});
      if ((float)boss.tickCount - window[0] >= 20.0F || (float)boss.tickCount < window[0]) {
         window[0] = (float)boss.tickCount;
         window[1] = 0.0F;
      }

      amount = Math.max(0.0F, Math.min(amount, max * 0.06F - window[1]));
      window[1] += amount;
      return amount;
   }

   private static boolean isWorldDamage(DamageSource source) {
      return source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && source.getEntity() == null;
   }

   private static boolean wearsMatterArmor(Player player) {
      for(EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
         if (LegendArmorCap.armorTier(player.getItemBySlot(slot)) == 1) {
            return true;
         }
      }

      return false;
   }

   private static void breakGuard(Player player) {
      ItemStack shield = player.getUseItem();
      if (!shield.isEmpty()) {
         player.getCooldowns().addCooldown(shield.getItem(), 100);
      }

      player.stopUsingItem();
      player.level().broadcastEntityEvent(player, (byte)30);
   }
}
