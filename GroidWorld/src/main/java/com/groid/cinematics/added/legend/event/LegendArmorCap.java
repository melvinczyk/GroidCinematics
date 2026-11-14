package com.groid.cinematics.added.legend.event;

import com.groid.cinematics.added.legend.entity.boss.LegendBoss;
import com.groid.cinematics.added.legend.util.AvaritiaCompat;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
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
public final class LegendArmorCap {
   public static final float INFINITY_HIT_DAMAGE = 15.0F;
   private static final int FORCED_HIT_COOLDOWN = 10;
   private static final Map<LivingEntity, Integer> LAST_FORCED_HIT = new WeakHashMap();
   private static final Map<LivingEntity, Float> INCOMING = new WeakHashMap();

   public static int armorTier(ItemStack stack) {
      if (AvaritiaCompat.isInfinityArmor(stack)) {
         return 2;
      } else {
         boolean modded = !"minecraft".equals(BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace());
         return modded && stack.getItem() instanceof ArmorItem && !stack.isDamageableItem() ? 1 : 0;
      }
   }

   public static boolean isForced(LivingEntity entity) {
      return entity instanceof LegendBoss && AvaritiaCompat.isFullyInfinite(entity);
   }

   private static boolean applies(LivingEntity entity, DamageSource source) {
      return source.getEntity() != null && source.getEntity() != entity && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && isForced(entity);
   }

   @SubscribeEvent(
      priority = EventPriority.LOWEST,
      receiveCanceled = true
   )
   public static void onLivingAttack(LivingAttackEvent event) {
      if (event.isCanceled() && applies(event.getEntity(), event.getSource())) {
         event.setCanceled(false);
      }

   }

   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public static void onLivingHurtFirst(LivingHurtEvent event) {
      if (applies(event.getEntity(), event.getSource())) {
         INCOMING.put(event.getEntity(), event.getAmount());
      }

   }

   @SubscribeEvent(
      priority = EventPriority.LOWEST,
      receiveCanceled = true
   )
   public static void onLivingHurt(LivingHurtEvent event) {
      Float incoming = (Float)INCOMING.get(event.getEntity());
      if (incoming != null && applies(event.getEntity(), event.getSource())) {
         event.setCanceled(false);
         event.setAmount(incoming);
      }

   }

   @SubscribeEvent(
      priority = EventPriority.LOWEST,
      receiveCanceled = true
   )
   public static void onLivingDamage(LivingDamageEvent event) {
      LivingEntity boss = event.getEntity();
      if (applies(boss, event.getSource())) {
         Float incoming = (Float)INCOMING.remove(boss);
         if (incoming != null) {
            event.setCanceled(false);
            Integer last = (Integer)LAST_FORCED_HIT.get(boss);
            if (last != null && boss.tickCount - last >= 0 && boss.tickCount - last < 10) {
               event.setAmount(0.0F);
            } else {
               LAST_FORCED_HIT.put(boss, boss.tickCount);
               event.setAmount(Math.min(incoming, 15.0F));
            }
         }
      }
   }

   private LegendArmorCap() {
   }
}
