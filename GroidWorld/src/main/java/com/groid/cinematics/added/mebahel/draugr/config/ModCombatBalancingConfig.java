package com.groid.cinematics.added.mebahel.draugr.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class ModCombatBalancingConfig {
   private static final String CONFIG_FILE_NAME = "combat_balancing_config.json";
   private static final Gson GSON = (new GsonBuilder()).setPrettyPrinting().create();
   public static float draugrMinBlockProbability = 8.0F;
   public static float draugrMaxBlockProbability = 16.0F;
   public static float draugrOverlordMinBlockProbability = 10.0F;
   public static float draugrOverlordMaxBlockProbability = 20.0F;
   public static float draugrSpawnWithPotionProbability = 5.0F;
   public static boolean draugrRaidScalingDifficulty = true;
   public static int flameAtronachSummonDurationInSecond = 120;
   public static int infernalDraugrMeleeDodgeProbability = 10;

   public static void loadConfig(File configDir) {
      if (!configDir.exists()) {
         configDir.mkdirs();
      }

      File configFile = new File(configDir, "combat_balancing_config.json");
      if (configFile.exists()) {
         try {
            FileReader reader = new FileReader(configFile);

            try {
               ModCombatBalancingConfig.ConfigData data = (ModCombatBalancingConfig.ConfigData)GSON.fromJson(reader, ModCombatBalancingConfig.ConfigData.class);
               boolean updated = false;
               if (data.draugrMinBlockProbability <= 0.0F) {
                  data.draugrMinBlockProbability = 8.0F;
                  updated = true;
               }

               if (data.draugrMaxBlockProbability <= 0.0F) {
                  data.draugrMaxBlockProbability = 16.0F;
                  updated = true;
               }

               if (data.draugrOverlordMinBlockProbability <= 0.0F) {
                  data.draugrOverlordMinBlockProbability = 10.0F;
                  updated = true;
               }

               if (data.draugrOverlordMaxBlockProbability <= 0.0F) {
                  data.draugrOverlordMaxBlockProbability = 20.0F;
                  updated = true;
               }

               if (data.draugrSpawnWithPotionProbability <= 0.0F || data.draugrSpawnWithPotionProbability > 100.0F) {
                  data.draugrSpawnWithPotionProbability = 5.0F;
                  updated = true;
               }

               if (data.draugrRaidScalingDifficulty == null) {
                  data.draugrRaidScalingDifficulty = true;
                  updated = true;
               }

               if (data.flameAtronachSummonDurationInSecond <= 0) {
                  data.flameAtronachSummonDurationInSecond = 120;
                  updated = true;
               }

               if (data.infernalDraugrMeleeDodgeProbability <= 0 || data.infernalDraugrMeleeDodgeProbability > 100) {
                  data.infernalDraugrMeleeDodgeProbability = 7;
                  updated = true;
               }

               draugrMinBlockProbability = data.draugrMinBlockProbability;
               draugrMaxBlockProbability = data.draugrMaxBlockProbability;
               draugrOverlordMinBlockProbability = data.draugrOverlordMinBlockProbability;
               draugrOverlordMaxBlockProbability = data.draugrOverlordMaxBlockProbability;
               draugrSpawnWithPotionProbability = data.draugrSpawnWithPotionProbability;
               draugrRaidScalingDifficulty = data.draugrRaidScalingDifficulty;
               flameAtronachSummonDurationInSecond = data.flameAtronachSummonDurationInSecond;
               infernalDraugrMeleeDodgeProbability = data.infernalDraugrMeleeDodgeProbability;
               if (updated) {
                  saveConfig(configDir);
               }
            } catch (Throwable var6) {
               try {
                  reader.close();
               } catch (Throwable var5) {
                  var6.addSuppressed(var5);
               }

               throw var6;
            }

            reader.close();
         } catch (IOException var7) {
            System.err.println("Failed to load config file: " + var7.getMessage());
         }
      } else {
         saveConfig(configDir);
      }

   }

   public static void saveConfig(File configDir) {
      File configFile = new File(configDir, "combat_balancing_config.json");
      ModCombatBalancingConfig.ConfigData data = new ModCombatBalancingConfig.ConfigData(draugrMinBlockProbability, draugrMaxBlockProbability, draugrOverlordMinBlockProbability, draugrOverlordMaxBlockProbability, draugrSpawnWithPotionProbability, draugrRaidScalingDifficulty, flameAtronachSummonDurationInSecond, infernalDraugrMeleeDodgeProbability);

      try {
         FileWriter writer = new FileWriter(configFile);

         try {
            GSON.toJson(data, writer);
         } catch (Throwable var7) {
            try {
               writer.close();
            } catch (Throwable var6) {
               var7.addSuppressed(var6);
            }

            throw var7;
         }

         writer.close();
      } catch (IOException var8) {
         System.err.println("Failed to save config file: " + var8.getMessage());
      }

   }

   private static class ConfigData {
      float draugrMinBlockProbability;
      float draugrMaxBlockProbability;
      float draugrOverlordMinBlockProbability;
      float draugrOverlordMaxBlockProbability;
      float draugrSpawnWithPotionProbability;
      Boolean draugrRaidScalingDifficulty;
      int flameAtronachSummonDurationInSecond;
      int infernalDraugrMeleeDodgeProbability;

      ConfigData(float draugrMinBlockProbability, float draugrMaxBlockProbability, float draugrOverlordMinBlockProbability, float draugrOverlordMaxBlockProbability, float draugrSpawnWithPotionProbability, boolean draugrRaidScalingDifficulty, int flameAtronachSummonDurationInSecond, int infernalDraugrMeleeDodgeProbability) {
         this.draugrMinBlockProbability = draugrMinBlockProbability;
         this.draugrMaxBlockProbability = draugrMaxBlockProbability;
         this.draugrOverlordMinBlockProbability = draugrOverlordMinBlockProbability;
         this.draugrOverlordMaxBlockProbability = draugrOverlordMaxBlockProbability;
         this.draugrSpawnWithPotionProbability = draugrSpawnWithPotionProbability;
         this.draugrRaidScalingDifficulty = draugrRaidScalingDifficulty;
         this.flameAtronachSummonDurationInSecond = flameAtronachSummonDurationInSecond;
         this.infernalDraugrMeleeDodgeProbability = infernalDraugrMeleeDodgeProbability;
      }
   }
}
