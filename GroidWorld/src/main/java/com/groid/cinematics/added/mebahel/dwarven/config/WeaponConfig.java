package com.groid.cinematics.added.mebahel.dwarven.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

public final class WeaponConfig {
   private static final Gson GSON = (new GsonBuilder()).setPrettyPrinting().create();
   private static final Map<String, WeaponConfig> ALL = new LinkedHashMap();
   public static final WeaponConfig DWEMER_WAR_AXE = melee("dwemer_war_axe", 7, -2.9F, 4, 1380, 7.0F, 0.5F, 20);
   public static final WeaponConfig DWEMER_WARHAMMER = melee("dwemer_warhammer", 8, -3.2F, 4, 1380, 7.0F, 0.0F, 20);
   public static final WeaponConfig DWEMER_DAGGER = melee("dwemer_dagger", 5, -2.0F, 4, 1380, 7.0F, 0.0F, 20);
   public static final WeaponConfig DWEMER_AXE = melee("dwemer_axe", 6, -2.4F, 4, 1380, 7.0F, 0.0F, 20);
   public static final WeaponConfig DWEMER_SWORD = melee("dwemer_sword", 6, -2.4F, 4, 1380, 7.0F, 0.0F, 20);
   public static final WeaponConfig DWEMER_MACE = melee("dwemer_mace", 6, -2.7F, 4, 1380, 7.0F, 0.5F, 20);
   public static final WeaponConfig SPHERE_STAFF = staff("dwarven_sphere_summoning_staff");
   public static final WeaponConfig SPIDER_STAFF = staff("dwarven_spider_summoning_staff");
   public static final WeaponConfig DWARVEN_ARROW = arrow("dwarven_arrow");
   private transient String fileName;
   private transient WeaponConfig.Kind kind;
   public int attackDamage;
   public float attackSpeed;
   public int durability;
   public int miningLevel;
   public float miningSpeed;
   public float materialAttackDamage;
   public int enchantability;
   public double bonusDamage;

   private static WeaponConfig melee(String name, int damage, float speed, int level, int durability, float miningSpeed, float materialDamage, int enchantability) {
      WeaponConfig value = new WeaponConfig();
      value.kind = WeaponConfig.Kind.MELEE;
      value.attackDamage = damage;
      value.attackSpeed = speed;
      value.miningLevel = level;
      value.durability = durability;
      value.miningSpeed = miningSpeed;
      value.materialAttackDamage = materialDamage;
      value.enchantability = enchantability;
      return add(name, value);
   }

   private static WeaponConfig staff(String name) {
      WeaponConfig value = melee(name, 3, -2.4F, 0, 128, 1.0F, 0.0F, 1);
      value.kind = WeaponConfig.Kind.STAFF;
      return value;
   }

   private static WeaponConfig arrow(String name) {
      WeaponConfig value = melee(name, 0, 0.0F, 0, 0, 1.0F, 0.0F, 1);
      value.kind = WeaponConfig.Kind.ARROW;
      value.bonusDamage = 2.0D;
      return value;
   }

   private static WeaponConfig add(String name, WeaponConfig value) {
      value.fileName = name + ".json";
      ALL.put(value.fileName, value);
      return value;
   }

   public static void loadAll(File root) {
      File directory = new File(root, "weapon");
      if (directory.exists() || directory.mkdirs()) {
         ALL.forEach((name, target) -> load(directory, name, target));
      }
   }

   public static void saveAll(File root) {
      File directory = new File(root, "weapon");
      if (directory.exists() || directory.mkdirs()) {
         ALL.forEach((name, value) -> save(directory, name, value));
      }
   }

   private static void load(File directory, String name, WeaponConfig target) {
      File file = new File(directory, name);
      if (!file.exists()) {
         save(directory, name, target);
      } else {
         try {
            FileReader reader = new FileReader(file);

            label48: {
               label47: {
                  try {
                     WeaponConfig loaded = (WeaponConfig)GSON.fromJson(reader, WeaponConfig.class);
                     if (loaded == null) {
                        save(directory, name, target);
                        break label47;
                     }

                     loaded.kind = target.kind;
                     if (loaded.valid()) {
                        target.copyRelevantFrom(loaded);
                        save(directory, name, target);
                        break label48;
                     }

                     save(directory, name, target);
                  } catch (Throwable var8) {
                     try {
                        reader.close();
                     } catch (Throwable var7) {
                        var8.addSuppressed(var7);
                     }

                     throw var8;
                  }

                  reader.close();
                  return;
               }

               reader.close();
               return;
            }

            reader.close();
         } catch (RuntimeException | IOException var9) {
            System.err.println("Failed to load weapon config " + String.valueOf(file) + ": " + var9.getMessage());
         }

      }
   }

   private static void save(File directory, String name, WeaponConfig value) {
      JsonObject json = new JsonObject();
      switch (value.kind.ordinal()) {
         case 0:
            json.addProperty("attackDamage", value.attackDamage);
            json.addProperty("attackSpeed", value.attackSpeed);
            json.addProperty("durability", value.durability);
            json.addProperty("miningLevel", value.miningLevel);
            json.addProperty("miningSpeed", value.miningSpeed);
            json.addProperty("materialAttackDamage", value.materialAttackDamage);
            json.addProperty("enchantability", value.enchantability);
            break;
         case 1:
            json.addProperty("durability", value.durability);
            break;
         case 2:
            json.addProperty("bonusDamage", value.bonusDamage);
      }

      try {
         FileWriter writer = new FileWriter(new File(directory, name));

         try {
            GSON.toJson(json, writer);
         } catch (Throwable var8) {
            try {
               writer.close();
            } catch (Throwable var7) {
               var8.addSuppressed(var7);
            }

            throw var8;
         }

         writer.close();
      } catch (IOException var9) {
         System.err.println("Failed to save weapon config " + name + ": " + var9.getMessage());
      }

   }

   private boolean valid() {
      boolean var10000;
      switch (this.kind.ordinal()) {
         case 0:
            var10000 = this.attackDamage >= 0 && Float.isFinite(this.attackSpeed) && this.durability > 0 && this.miningLevel >= 0 && Float.isFinite(this.miningSpeed) && this.miningSpeed >= 0.0F && Float.isFinite(this.materialAttackDamage) && this.enchantability >= 0;
            break;
         case 1:
            var10000 = this.durability > 0;
            break;
         case 2:
            var10000 = Double.isFinite(this.bonusDamage) && this.bonusDamage >= 0.0D;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      return var10000;
   }

   private void copyRelevantFrom(WeaponConfig value) {
      switch (this.kind.ordinal()) {
         case 0:
            this.attackDamage = value.attackDamage;
            this.attackSpeed = value.attackSpeed;
            this.durability = value.durability;
            this.miningLevel = value.miningLevel;
            this.miningSpeed = value.miningSpeed;
            this.materialAttackDamage = value.materialAttackDamage;
            this.enchantability = value.enchantability;
            break;
         case 1:
            this.durability = value.durability;
            break;
         case 2:
            this.bonusDamage = value.bonusDamage;
      }

   }

   private static enum Kind {
      MELEE,
      STAFF,
      ARROW;
   }
}
