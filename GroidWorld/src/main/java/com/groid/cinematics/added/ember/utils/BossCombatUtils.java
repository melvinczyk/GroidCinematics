package com.groid.cinematics.added.ember.utils;

import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;

public class BossCombatUtils {
   public static float applyDamageCap(LivingEntity boss, float amount, BossCombatUtils.BossTier tier) {
      float maxDamageAllowed = boss.getMaxHealth() * tier.getCapPercentage();
      return Math.min(amount, maxDamageAllowed);
   }

   public static int updateBossHealthScaling(Mob boss, double baseHealth, int currentMaxPlayersSeen, double multiplierPerPlayer) {
      List<Player> players = boss.level().getEntitiesOfClass(Player.class, boss.getBoundingBox().inflate(128.0D));
      int validPlayers = 0;

      for(Player p : players) {
         if (p.isAlive() && !p.isCreative() && !p.isSpectator()) {
            ++validPlayers;
         }
      }

      if (validPlayers > currentMaxPlayersSeen) {
         double newMaxHealth = baseHealth + baseHealth * multiplierPerPlayer * (double)(validPlayers - 1);
         AttributeInstance maxHealthAttr = boss.getAttribute(Attributes.MAX_HEALTH);
         if (maxHealthAttr != null) {
            double oldMax = maxHealthAttr.getBaseValue();
            if (newMaxHealth > oldMax) {
               maxHealthAttr.setBaseValue(newMaxHealth);
               boss.heal((float)(newMaxHealth - oldMax));
            }
         }

         return validPlayers;
      } else {
         return currentMaxPlayersSeen;
      }
   }

   public static void handlePassiveHealing(Mob boss, int tickCount, int healIntervalTicks, float healAmount) {
      if (tickCount % healIntervalTicks == 0 && boss.getHealth() < boss.getMaxHealth() && boss.isAlive()) {
         boss.heal(healAmount);
      }

   }

   public static int handleBossMusic(Mob boss, int currentMusicTimer, int trackLengthTicks, String soundId, int noTargetTimer) {
      double checkRadius = currentMusicTimer <= 0 ? 50.0D : 150.0D;
      boolean activePlayerNear = false;
      if (noTargetTimer < 100) {
         for(Player p : boss.level().getEntitiesOfClass(Player.class, boss.getBoundingBox().inflate(checkRadius))) {
            if (p.isAlive() && !p.isSpectator()) {
               activePlayerNear = true;
               break;
            }
         }
      }

      if (activePlayerNear) {
         if (currentMusicTimer == 0) {
            return -40;
         } else if (currentMusicTimer < 0) {
            ++currentMusicTimer;
            if (currentMusicTimer == 0 && BossMusicManager.tryClaimMusic(boss.level(), boss)) {
               SoundEvent sound = (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics", "ei_" + soundId));
               if (sound != null) {
                  Level var19 = boss.level();
                  if (var19 instanceof ServerLevel) {
                     ServerLevel sLevel = (ServerLevel)var19;
                     sLevel.playSound((Player)null, boss.getX(), boss.getY(), boss.getZ(), sound, SoundSource.RECORDS, 8.0F, 1.0F);
                  }
               }

               boss.addTag("BossMusicPlaying");
               return 1;
            } else {
               return currentMusicTimer;
            }
         } else {
            ++currentMusicTimer;
            if (currentMusicTimer >= trackLengthTicks) {
               BossMusicManager.releaseMusic(boss.level(), boss);
               boss.removeTag("BossMusicPlaying");
               return 0;
            } else {
               if (currentMusicTimer % 200 == 1) {
                  Level var17 = boss.level();
                  if (var17 instanceof ServerLevel) {
                     ServerLevel sLevel = (ServerLevel)var17;
                     sLevel.getServer().getCommands().performPrefixedCommand(boss.createCommandSourceStack().withPermission(4).withSuppressedOutput(), "stopsound @a music");
                  }
               }

               return currentMusicTimer;
            }
         }
      } else {
         if (currentMusicTimer > 0 || currentMusicTimer < 0) {
            Level var16 = boss.level();
            if (var16 instanceof ServerLevel) {
               ServerLevel sLevel = (ServerLevel)var16;
               sLevel.getServer().getCommands().performPrefixedCommand(boss.createCommandSourceStack().withPermission(4).withSuppressedOutput(), "stopsound @a record ember_and_icicle:" + soundId);
            }

            BossMusicManager.releaseMusic(boss.level(), boss);
            boss.removeTag("BossMusicPlaying");
         }

         return 0;
      }
   }

   public static enum BossTier {
      EASY(0.1F),
      MEDIUM(0.05F),
      HARD(0.03F);

      private final float capPercentage;

      private BossTier(float capPercentage) {
         this.capPercentage = capPercentage;
      }

      public float getCapPercentage() {
         return this.capPercentage;
      }

      // $FF: synthetic method
      private static BossCombatUtils.BossTier[] $values() {
         return new BossCombatUtils.BossTier[]{EASY, MEDIUM, HARD};
      }
   }
}
