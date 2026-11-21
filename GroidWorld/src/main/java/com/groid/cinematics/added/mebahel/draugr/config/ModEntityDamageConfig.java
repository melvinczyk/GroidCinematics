package com.groid.cinematics.added.mebahel.draugr.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class ModEntityDamageConfig {
   private static final String CONFIG_FILE_NAME = "entity_damage_config.json";
   private static final Gson GSON = (new GsonBuilder()).setPrettyPrinting().create();
   public static float draugrEntityMeleeDamage = 6.0F;
   public static float draugrArcherEntityBonusArrowDamage = 0.0F;
   public static float draugrWightEntityMeleeDamage = 6.0F;
   public static float draugrWightEntityFrostbiteDamage = 2.5F;
   public static float draugrScourgeEntityFrostbiteDamage = 3.0F;
   public static float draugrScourgeEntityIceSpikeDamage = 9.0F;
   public static float draugrOverlordEntityMeleeDamage = 12.0F;
   public static float draugrOverlordEntitySpinDamage = 10.0F;
   public static float draugrOverlordEntityGroundStrikeDamage = 20.0F;
   public static float skeletonWarriorEntityMeleeDamage = 5.0F;
   public static float flameAtronachEntityDamage = 8.0F;
   public static float infernalDraugrEntityMeleeDamage = 7.0F;
   public static float infernalDraugrEntityFireBoltDamage = 8.0F;
   private static final float MIN = 0.0F;
   private static final float MAX = 100.0F;

   public static void loadConfig(File configDir) {
      if (!configDir.exists()) {
         configDir.mkdirs();
      }

      File configFile = new File(configDir, "entity_damage_config.json");
      if (configFile.exists()) {
         try {
            FileReader reader = new FileReader(configFile);

            try {
               ModEntityDamageConfig.ConfigData data = (ModEntityDamageConfig.ConfigData)GSON.fromJson(reader, ModEntityDamageConfig.ConfigData.class);
               if (data == null) {
                  data = new ModEntityDamageConfig.ConfigData();
               }

               boolean updated = false;
               if (outOfRange(data.draugrEntityMeleeDamage)) {
                  data.draugrEntityMeleeDamage = 6.0F;
                  updated = true;
               }

               if (outOfRange(data.draugrArcherEntityBonusArrowDamage)) {
                  data.draugrArcherEntityBonusArrowDamage = 0.0F;
                  updated = true;
               }

               if (outOfRange(data.draugrWightEntityMeleeDamage)) {
                  data.draugrWightEntityMeleeDamage = 6.0F;
                  updated = true;
               }

               if (outOfRange(data.draugrWightEntityFrostbiteDamage)) {
                  data.draugrWightEntityFrostbiteDamage = 2.5F;
                  updated = true;
               }

               if (outOfRange(data.draugrScourgeEntityFrostbiteDamage)) {
                  data.draugrScourgeEntityFrostbiteDamage = 3.0F;
                  updated = true;
               }

               if (outOfRange(data.draugrScourgeEntityIceSpikeDamage)) {
                  data.draugrScourgeEntityIceSpikeDamage = 9.0F;
                  updated = true;
               }

               if (outOfRange(data.draugrOverlordEntityMeleeDamage)) {
                  data.draugrOverlordEntityMeleeDamage = 12.0F;
                  updated = true;
               }

               if (outOfRange(data.draugrOverlordEntitySpinDamage)) {
                  data.draugrOverlordEntitySpinDamage = 10.0F;
                  updated = true;
               }

               if (outOfRange(data.draugrOverlordEntityGroundStrikeDamage)) {
                  data.draugrOverlordEntityGroundStrikeDamage = 20.0F;
                  updated = true;
               }

               if (outOfRange(data.skeletonWarriorEntityMeleeDamage)) {
                  data.skeletonWarriorEntityMeleeDamage = 5.0F;
                  updated = true;
               }

               if (outOfRange(data.flameAtronachEntityDamage)) {
                  data.flameAtronachEntityDamage = 8.0F;
                  updated = true;
               }

               if (outOfRange(data.infernalDraugrEntityMeleeDamage)) {
                  data.infernalDraugrEntityMeleeDamage = 7.0F;
                  updated = true;
               }

               if (outOfRange(data.infernalDraugrEntityFireBoltDamage)) {
                  data.infernalDraugrEntityFireBoltDamage = 8.0F;
                  updated = true;
               }

               draugrEntityMeleeDamage = data.draugrEntityMeleeDamage;
               draugrArcherEntityBonusArrowDamage = data.draugrArcherEntityBonusArrowDamage;
               draugrWightEntityMeleeDamage = data.draugrWightEntityMeleeDamage;
               draugrWightEntityFrostbiteDamage = data.draugrWightEntityFrostbiteDamage;
               draugrScourgeEntityFrostbiteDamage = data.draugrScourgeEntityFrostbiteDamage;
               draugrScourgeEntityIceSpikeDamage = data.draugrScourgeEntityIceSpikeDamage;
               draugrOverlordEntityMeleeDamage = data.draugrOverlordEntityMeleeDamage;
               draugrOverlordEntitySpinDamage = data.draugrOverlordEntitySpinDamage;
               draugrOverlordEntityGroundStrikeDamage = data.draugrOverlordEntityGroundStrikeDamage;
               skeletonWarriorEntityMeleeDamage = data.skeletonWarriorEntityMeleeDamage;
               flameAtronachEntityDamage = data.flameAtronachEntityDamage;
               infernalDraugrEntityMeleeDamage = data.infernalDraugrEntityMeleeDamage;
               infernalDraugrEntityFireBoltDamage = data.infernalDraugrEntityFireBoltDamage;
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
      File configFile = new File(configDir, "entity_damage_config.json");
      ModEntityDamageConfig.ConfigData data = new ModEntityDamageConfig.ConfigData(draugrEntityMeleeDamage, draugrArcherEntityBonusArrowDamage, draugrWightEntityMeleeDamage, draugrWightEntityFrostbiteDamage, draugrScourgeEntityFrostbiteDamage, draugrScourgeEntityIceSpikeDamage, draugrOverlordEntityMeleeDamage, draugrOverlordEntitySpinDamage, draugrOverlordEntityGroundStrikeDamage, skeletonWarriorEntityMeleeDamage, flameAtronachEntityDamage, infernalDraugrEntityMeleeDamage, infernalDraugrEntityFireBoltDamage);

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

   private static boolean outOfRange(float v) {
      return v < 0.0F || v > 100.0F || Float.isNaN(v) || Float.isInfinite(v);
   }

   private static class ConfigData {
      float draugrEntityMeleeDamage = 6.0F;
      float draugrArcherEntityBonusArrowDamage = 0.0F;
      float draugrWightEntityMeleeDamage = 6.0F;
      float draugrWightEntityFrostbiteDamage = 2.5F;
      float draugrScourgeEntityFrostbiteDamage = 3.0F;
      float draugrScourgeEntityIceSpikeDamage = 9.0F;
      float draugrOverlordEntityMeleeDamage = 12.0F;
      float draugrOverlordEntitySpinDamage = 10.0F;
      float draugrOverlordEntityGroundStrikeDamage = 20.0F;
      float skeletonWarriorEntityMeleeDamage = 5.0F;
      float flameAtronachEntityDamage = 8.0F;
      float infernalDraugrEntityMeleeDamage = 7.0F;
      float infernalDraugrEntityFireBoltDamage = 8.0F;

      ConfigData() {
      }

      ConfigData(float draugrEntityMeleeDamage, float draugrArcherEntityBonusArrowDamage, float draugrWightEntityMeleeDamage, float draugrWightEntityFrostbiteDamage, float draugrScourgeEntityFrostbiteDamage, float draugrScourgeEntityIceSpikeDamage, float draugrOverlordEntityMeleeDamage, float draugrOverlordEntitySpinDamage, float draugrOverlordEntityGroundStrikeDamage, float skeletonWarriorEntityMeleeDamage, float flameAtronachEntityDamage, float infernalDraugrEntityMeleeDamage, float infernalDraugrEntityFireBoltDamage) {
         this.draugrEntityMeleeDamage = draugrEntityMeleeDamage;
         this.draugrArcherEntityBonusArrowDamage = draugrArcherEntityBonusArrowDamage;
         this.draugrWightEntityMeleeDamage = draugrWightEntityMeleeDamage;
         this.draugrWightEntityFrostbiteDamage = draugrWightEntityFrostbiteDamage;
         this.draugrScourgeEntityFrostbiteDamage = draugrScourgeEntityFrostbiteDamage;
         this.draugrScourgeEntityIceSpikeDamage = draugrScourgeEntityIceSpikeDamage;
         this.draugrOverlordEntityMeleeDamage = draugrOverlordEntityMeleeDamage;
         this.draugrOverlordEntitySpinDamage = draugrOverlordEntitySpinDamage;
         this.draugrOverlordEntityGroundStrikeDamage = draugrOverlordEntityGroundStrikeDamage;
         this.skeletonWarriorEntityMeleeDamage = skeletonWarriorEntityMeleeDamage;
         this.flameAtronachEntityDamage = flameAtronachEntityDamage;
         this.infernalDraugrEntityMeleeDamage = infernalDraugrEntityMeleeDamage;
         this.infernalDraugrEntityFireBoltDamage = infernalDraugrEntityFireBoltDamage;
      }
   }
}
