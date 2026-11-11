package com.groid.cinematics.added.mebahel.draugr.util;

import com.groid.cinematics.added.mebahel.draugr.entity.custom.FlameAtronachEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;

public final class ModCombatHooks {
   /** GROID: was Fabric's ALLOW_DAMAGE, which this only watched (it always allowed): a player's summoned atronachs take up the player's fight. */
   public static void onAttack(net.minecraftforge.event.entity.living.LivingAttackEvent event) {
      net.minecraft.world.entity.LivingEntity victim = event.getEntity();
      net.minecraft.world.damagesource.DamageSource source = event.getSource();
      boolean unused = new java.util.function.BooleanSupplier() { public boolean getAsBoolean() {
         Entity attacker = source.getEntity();
         if (!(attacker instanceof Player owner)) {
            return true;
         } else {
            Level patt0$temp = victim.level();
            if (!(patt0$temp instanceof ServerLevel world)) {
               return true;
            } else if (victim == owner) {
               return true;
            } else {
               double r = 64.0D;

               for(FlameAtronachEntity pet : world.getEntitiesOfClass(FlameAtronachEntity.class, owner.getBoundingBox().inflate(r), (e) -> e.isSummoned() && owner.getUUID().equals(e.getOwnerUuid()) && e.getHasSpawned())) {
                  LivingEntity current = pet.getTarget();
                  if ((current == null || !current.isAlive()) && !pet.isOwner(victim)) {
                     pet.setTarget(victim);
                  }
               }

               return true;
            }
         }
      }}.getAsBoolean();
   }
}
