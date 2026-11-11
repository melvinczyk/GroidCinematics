package com.groid.cinematics.added.mebahel.draugr.util;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.FlameAtronachEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;

public final class ModCombatHooks {
   public static void init() {
      ServerLivingEntityEvents.ALLOW_DAMAGE.register((ServerLivingEntityEvents.AllowDamage)(victim, source, amount) -> {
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
      });
   }
}
