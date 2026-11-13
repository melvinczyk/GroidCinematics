package com.groid.cinematics.added.legend.event;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "groidcinematics"
)
public final class ForcedDeath {
   public static final ResourceKey<DamageType> DELETED = ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics", "lb_deleted"));
   private static final Set<LivingEntity> DYING = Collections.newSetFromMap(new IdentityHashMap());

   public static boolean kill(LivingEntity victim, DamageSource source) {
      if (!victim.level().isClientSide && victim.isAlive()) {
         if (victim instanceof Player) {
            Player player = (Player)victim;
            if (player.isCreative() || player.isSpectator() || false) {
               return false;
            }
         }

         DYING.add(victim);

         try {
            victim.getCombatTracker().recordDamage(source, victim.getHealth());
            victim.setAbsorptionAmount(0.0F);
            victim.setHealth(0.0F);
            victim.die(source);
         } finally {
            DYING.remove(victim);
         }

         if (!(victim instanceof Player) && !victim.isRemoved() && victim.getHealth() > 0.0F) {
            victim.discard();
         }

         return true;
      } else {
         return false;
      }
   }

   public static DamageSource deleted(Entity killer) {
      return new DamageSource(killer.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DELETED), killer);
   }

   @SubscribeEvent(
      priority = EventPriority.LOWEST,
      receiveCanceled = true
   )
   public static void onLivingDeath(LivingDeathEvent event) {
      LivingEntity entity = event.getEntity();
      if (DYING.contains(entity)) {
         event.setCanceled(false);
         entity.setHealth(0.0F);
      }

   }

   private ForcedDeath() {
   }
}
