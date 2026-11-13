package com.groid.cinematics.added.legend.event;

import com.groid.cinematics.added.legend.entity.boss.HerobrineEntity;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "groidcinematics"
)
public final class EqualityHandler {
   public static final Item[] KIT_ARMOR = new Item[]{Items.NETHERITE_BOOTS, Items.NETHERITE_LEGGINGS, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_HELMET};
   public static final Item KIT_SWORD = Items.NETHERITE_SWORD;
   private static final float KIT_ARMOR_VALUE = 20.0F;
   private static final float KIT_TOUGHNESS = 12.0F;
   private static final float MAX_RESISTANCE_REDUCTION = 0.8F;
   private static final Map<Player, EqualityHandler.Swing> SWINGS = new WeakHashMap();
   private static final Map<LivingEntity, Float> INCOMING = new WeakHashMap();
   private static final Map<LivingEntity, Float> FINAL = new WeakHashMap();

   public static float swingDamage(Player player, float swordDamage) {
      EqualityHandler.Swing swing = (EqualityHandler.Swing)SWINGS.get(player);
      boolean fresh = swing != null && swing.tick == player.tickCount;
      float strength = fresh ? swing.strength : 1.0F;
      float damage = swordDamage * (0.2F + strength * strength * 0.8F);
      return fresh && swing.crit ? damage * 1.5F : damage;
   }

   private static HerobrineEntity equalizer(DamageSource source) {
      Entity var2 = source.getEntity();
      if (var2 instanceof HerobrineEntity herobrine) {
         if (herobrine.isEqualityActive()) {
            return herobrine;
         }
      }

      return null;
   }

   public static boolean pricesHit(LivingEntity victim, DamageSource source) {
      if (victim instanceof Player player) {
         if (!player.isCreative() && !player.isSpectator() && !false && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && equalizer(source) != null) {
            return true;
         }
      }

      return false;
   }

   private static boolean appliesToHerobrine(LivingEntity victim) {
      if (victim instanceof HerobrineEntity herobrine) {
         if (herobrine.isTakingEqualHit()) {
            return true;
         }
      }

      return false;
   }

   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public static void onAttackEntity(AttackEntityEvent event) {
      if (event.getTarget() instanceof HerobrineEntity) {
         Player player = event.getEntity();
         float strength = player.getAttackStrengthScale(0.5F);
         boolean crit = strength > 0.9F && player.fallDistance > 0.0F && !player.onGround() && !player.onClimbable() && !player.isInWater() && !player.hasEffect(MobEffects.BLINDNESS) && !player.isPassenger() && !player.isSprinting();
         SWINGS.put(player, new EqualityHandler.Swing(player.tickCount, strength, crit));
      }
   }

   @SubscribeEvent(
      priority = EventPriority.LOWEST,
      receiveCanceled = true
   )
   public static void onLivingAttack(LivingAttackEvent event) {
      if (event.isCanceled() && (pricesHit(event.getEntity(), event.getSource()) || appliesToHerobrine(event.getEntity()))) {
         event.setCanceled(false);
      }

   }

   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public static void onLivingHurtFirst(LivingHurtEvent event) {
      LivingEntity victim = event.getEntity();
      if (pricesHit(victim, event.getSource()) || appliesToHerobrine(victim)) {
         INCOMING.put(victim, event.getAmount());
      }

   }

   @SubscribeEvent(
      priority = EventPriority.LOWEST,
      receiveCanceled = true
   )
   public static void onLivingHurt(LivingHurtEvent event) {
      LivingEntity victim = event.getEntity();
      if (appliesToHerobrine(victim)) {
         Float incoming = (Float)INCOMING.get(victim);
         if (incoming != null) {
            event.setCanceled(false);
            event.setAmount(incoming);
         }

      } else if (pricesHit(victim, event.getSource())) {
         Float incoming = (Float)INCOMING.remove(victim);
         if (incoming != null && !(incoming <= 0.0F)) {
            float damage = kitDamage(victim, event.getSource(), incoming);
            float absorbed = Math.min(victim.getAbsorptionAmount(), damage);
            victim.setAbsorptionAmount(victim.getAbsorptionAmount() - absorbed);
            damage -= absorbed;
            if (damage <= 0.0F) {
               event.setCanceled(true);
            } else {
               FINAL.put(victim, damage);
               event.setCanceled(false);
               event.setAmount(damage);
            }
         }
      }
   }

   @SubscribeEvent(
      priority = EventPriority.LOWEST,
      receiveCanceled = true
   )
   public static void onLivingDamage(LivingDamageEvent event) {
      LivingEntity victim = event.getEntity();
      Float amount = appliesToHerobrine(victim) ? (Float)INCOMING.remove(victim) : (Float)FINAL.remove(victim);
      if (amount != null) {
         event.setCanceled(false);
         event.setAmount(amount);
      }

   }

   public static float throughKitArmor(LivingEntity victim, DamageSource source, float amount) {
      return source.is(DamageTypeTags.BYPASSES_ARMOR) ? amount : CombatRules.getDamageAfterAbsorb(amount, 20.0F, 12.0F);
   }

   private static float kitDamage(LivingEntity victim, DamageSource source, float amount) {
      amount = throughKitArmor(victim, source, amount);
      MobEffectInstance resistance = victim.getEffect(MobEffects.DAMAGE_RESISTANCE);
      if (resistance != null && !source.is(DamageTypeTags.BYPASSES_RESISTANCE)) {
         amount *= 1.0F - Math.min((float)(resistance.getAmplifier() + 1) * 0.2F, 0.8F);
      }

      return amount;
   }

   private EqualityHandler() {
   }

   private static record Swing(int tick, float strength, boolean crit) {
   }
}
