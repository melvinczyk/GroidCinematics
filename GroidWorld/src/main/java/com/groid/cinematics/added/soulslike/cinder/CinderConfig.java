package com.groid.cinematics.added.soulslike.cinder;

import java.util.function.BooleanSupplier;
import net.minecraftforge.common.ForgeConfigSpec;

public final class CinderConfig {
   public static final double BASE_ARMOR = 20.0D;
   /** Groid tuning (on top of the config): one more attack per combo, a chase this much faster, fewer combos cut short. */
   public static final int EXTRA_COMBO = 1;
   public static final double CHASE_SPEED = 1.25D;
   public static final double COMBO_CUT = 0.45D;
   /** Recovery loops: the meter starts this much higher, so a breather is one walk-back cycle (two in the Watchers' first phase), not up to three. */
   public static final int RECOVERY_SKIP = 2;
   public static ForgeConfigSpec.DoubleValue FIRELINK_DAMAGE;
   public static ForgeConfigSpec.DoubleValue FIRELINK_ORB_DAMAGE;
   public static ForgeConfigSpec.DoubleValue FIRELINK_BEAM_DAMAGE;
   public static ForgeConfigSpec.DoubleValue SUNLIGHT_SPEAR_DAMAGE;
   public static ForgeConfigSpec.DoubleValue FARRON_DAMAGE;
   public static ForgeConfigSpec.DoubleValue FARRON_WARDEN_DAMAGE;
   public static ForgeConfigSpec.IntValue FIRELINK_DURABILITY;
   public static ForgeConfigSpec.IntValue FIRELINK_COOLDOWN;
   public static ForgeConfigSpec.IntValue FIRELINK_ORB_COOLDOWN;
   public static ForgeConfigSpec.IntValue SUNLIGHT_SPEAR_CHARGES;
   public static ForgeConfigSpec.IntValue SUNLIGHT_SPEAR_COOLDOWN;
   public static ForgeConfigSpec.IntValue FARRON_DURABILITY;
   public static ForgeConfigSpec.IntValue SPINNING_STRIKE_COOLDOWN;
   public static ForgeConfigSpec.IntValue LIGHT_WAVE_MIRACLE_COOLDOWN;
   public static ForgeConfigSpec.IntValue TELEPORT_MIRACLE_COOLDOWN;
   private static BooleanSupplier SPEC_LOADED = () -> false;

   private CinderConfig() {
   }

   static double value(ForgeConfigSpec.DoubleValue v, double fallback) {
      return v != null && SPEC_LOADED.getAsBoolean() ? v.get() : fallback;
   }

   public static void loaded(BooleanSupplier isLoaded) {
      SPEC_LOADED = isLoaded;
   }

   public static boolean loaded() {
      return SPEC_LOADED.getAsBoolean();
   }

   public static void defineItems(ForgeConfigSpec.Builder builder) {
      builder.push("Firelink Greatsword Settings");
      FIRELINK_DAMAGE = builder.comment("Melee attack damage of the Firelink Greatsword, in half-hearts.").defineInRange("Firelink Greatsword Damage", 8.0D, 0.0D, 2048.0D);
      FIRELINK_DURABILITY = builder.comment("How many uses the sword has before it breaks.").defineInRange("Firelink Greatsword Durability", 2031, 1, 100000);
      FIRELINK_COOLDOWN = builder.comment("Cooldown of the Firelink beam (sneak + right-click with the staff in the off hand), in seconds.").defineInRange("Firelink Greatsword Beam Cooldown", 120, 0, 3600);
      FIRELINK_ORB_COOLDOWN = builder.comment("Cooldown of the five Firelink orbs (right-click with the staff in the off hand), in seconds.").defineInRange("Firelink Greatsword Orb Cooldown", 90, 0, 3600);
      FIRELINK_ORB_DAMAGE = builder.comment("Damage of one of the five Firelink orbs, in half-hearts.").defineInRange("Firelink Greatsword Orb Damage", 8.0D, 0.0D, 2048.0D);
      FIRELINK_BEAM_DAMAGE = builder.comment("Damage per hit of the Firelink beam, in half-hearts.").defineInRange("Firelink Greatsword Beam Damage", 6.0D, 0.0D, 2048.0D);
      builder.pop();
      builder.push("Sunlight Spear Settings");
      SUNLIGHT_SPEAR_CHARGES = builder.comment("How many Sunlight Spears can be thrown, two seconds apart, before the long cooldown starts.").defineInRange("Sunlight Spear Charges", 3, 1, 64);
      SUNLIGHT_SPEAR_COOLDOWN = builder.comment("Cooldown after the last Sunlight Spear charge has been thrown, in seconds.").defineInRange("Sunlight Spear Cooldown", 120, 0, 3600);
      SUNLIGHT_SPEAR_DAMAGE = builder.comment("Damage of a Sunlight Spear hit, in half-hearts.").defineInRange("Sunlight Spear Damage", 20.0D, 0.0D, 2048.0D);
      builder.pop();
      builder.push("Lothric Miracle Settings");
      SPINNING_STRIKE_COOLDOWN = builder.comment("Cooldown of the Spinning Strike Miracle, in seconds.").defineInRange("Spinning Strike Miracle Cooldown", 120, 0, 3600);
      LIGHT_WAVE_MIRACLE_COOLDOWN = builder.comment("Cooldown of the Light Wave Miracle, in seconds.").defineInRange("Light Wave Miracle Cooldown", 60, 0, 3600);
      TELEPORT_MIRACLE_COOLDOWN = builder.comment("Cooldown of the Teleport Miracle, in seconds.").defineInRange("Teleport Miracle Cooldown", 60, 0, 3600);
      builder.pop();
      builder.push("Farron Greatsword Settings");
      FARRON_DAMAGE = builder.comment("Melee attack damage of the Farron Greatsword, in half-hearts.").defineInRange("Farron Greatsword Damage", 8.0D, 0.0D, 2048.0D);
      FARRON_DURABILITY = builder.comment("How many uses the sword has before it breaks.").defineInRange("Farron Greatsword Durability", 2031, 1, 100000);
      FARRON_WARDEN_DAMAGE = builder.comment("Extra damage against the Warden, in half-hearts.").defineInRange("Farron Greatsword Warden Damage", 20.0D, 0.0D, 2048.0D);
      builder.pop();
   }

   public static void defineMob(ForgeConfigSpec.Builder builder) {
      for(CinderConfig.Boss boss : CinderConfig.Boss.values()) {
         boss.define(builder);
      }

   }

   public static enum Boss {
      NIGHTLORD("Nightlord", 225, "per phase; 450 total matches Ignis", 1.14D, 0.5D, 0.0D, 3, 20.0D, 14.0D, 15.0D, 0.05D),
      MELKOR("Melkor", 450, "for the whole fight; matches Ignis", 1.12D, 0.5D, 0.0D, 3, 20.0D, 14.0D, 15.0D, 0.05D),
      LOTHRIC("Lothric", 390, "for the whole fight; matches Scylla", 1.38D, 0.6D, 0.0D, 3, 21.0D, 13.0D, 12.0D, 0.05D),
      SOUL_OF_CINDER("Soul of Cinder", 210, "per phase; 420 total matches Maledictus", 1.06D, 0.5D, 0.0D, 2, 20.0D, 13.0D, 14.0D, 0.05D),
      ABYSS_WATCHERS("Abyss Watchers", 200, "shared per encounter phase; one third of the Netherite Monstrosity's 600", 0.64D, 0.6D, 5.0D, 2, 25.0D, 20.0D, 18.0D, 0.0D);

      public final String title;
      public final int baseHealth;
      private final String healthNote;
      private final double defaultDamage;
      private final double defaultArmor;
      private final int defaultCombo;
      private final double defaultHitCap;
      private final double defaultDpsCap;
      private final double defaultRangeCap;
      private final double defaultHpDamage;
      public final double toughness;
      private ForgeConfigSpec.DoubleValue health;
      private ForgeConfigSpec.DoubleValue damage;
      private ForgeConfigSpec.DoubleValue armor;
      private ForgeConfigSpec.DoubleValue magicTaken;
      private ForgeConfigSpec.DoubleValue hitCap;
      private ForgeConfigSpec.DoubleValue dpsCap;
      private ForgeConfigSpec.DoubleValue rangeCap;
      private ForgeConfigSpec.DoubleValue hpDamage;
      private ForgeConfigSpec.IntValue combo;

      private Boss(String title, int baseHealth, String healthNote, double defaultDamage, double defaultArmor, double toughness, int defaultCombo, double defaultHitCap, double defaultDpsCap, double defaultRangeCap, double defaultHpDamage) {
         this.defaultHpDamage = defaultHpDamage;
         this.toughness = toughness;
         this.defaultHitCap = defaultHitCap;
         this.defaultDpsCap = defaultDpsCap;
         this.defaultRangeCap = defaultRangeCap;
         this.title = title;
         this.baseHealth = baseHealth;
         this.healthNote = healthNote;
         this.defaultDamage = defaultDamage;
         this.defaultArmor = defaultArmor;
         this.defaultCombo = defaultCombo;
      }

      public int health() {
         return Math.max(1, (int)Math.round((double)this.baseHealth * CinderConfig.value(this.health, 1.0D)));
      }

      public float damage() {
         return (float)CinderConfig.value(this.damage, this.defaultDamage);
      }

      public double armor() {
         return 20.0D * CinderConfig.value(this.armor, this.defaultArmor);
      }

      public float magicTaken() {
         return (float)CinderConfig.value(this.magicTaken, 1.0D);
      }

      public float hitCap() {
         return (float)CinderConfig.value(this.hitCap, this.defaultHitCap);
      }

      public float dpsCap() {
         return (float)CinderConfig.value(this.dpsCap, this.defaultDpsCap);
      }

      public double rangeCap() {
         return CinderConfig.value(this.rangeCap, this.defaultRangeCap);
      }

      public float hpDamage() {
         return (float)CinderConfig.value(this.hpDamage, this.defaultHpDamage);
      }

      public int combo() {
         return (this.combo != null && CinderConfig.SPEC_LOADED.getAsBoolean() ? this.combo.get() : this.defaultCombo) + CinderConfig.EXTRA_COMBO;
      }

      public double defaultDamage() {
         return this.damage == null ? this.defaultDamage : this.damage.getDefault();
      }

      public int defaultCombo() {
         return this.combo == null ? this.defaultCombo : this.combo.getDefault();
      }

      private void define(ForgeConfigSpec.Builder builder) {
         builder.push(this.title + " Settings");
         this.health = builder.comment(new String[]{"Multiplies the health of the " + this.title + ".", "At 1.0 that is " + this.baseHealth + " " + this.healthNote + ".", "Minecraft caps max health at 1024 (more with mods like AttributeFix); above that he gets the cap."}).defineInRange(this.title + " Health Multiplier", 1.0D, 0.01D, 1000.0D);
         this.damage = builder.comment("Multiplies the damage dealt by the " + this.title + ", attacks and effects alike.").defineInRange(this.title + " Damage Multiplier", this.defaultDamage, 0.0D, 1000.0D);
         this.armor = builder.comment("Multiplies the armor of the " + this.title + ". At 1.0 that is 20.").defineInRange(this.title + " Armor Multiplier", this.defaultArmor, 0.0D, 1000.0D);
         this.magicTaken = builder.comment(new String[]{"Multiplies the magic damage the " + this.title + " takes (vanilla magic, and every damage type", "in the tag groidcinematics:cinder/magic_damage, e.g. Iron's Spells 'n Spellbooks). 1.0 changes nothing, 0.5 halves it."}).defineInRange(this.title + " Magic Damage Taken Multiplier", 1.0D, 0.0D, 10.0D);
         this.hitCap = builder.comment(new String[]{"The most damage a single hit can deal to the " + this.title + ", before armor. 0 means no limit.", "Also the size of his damage budget (see DPS Cap). Keeps single huge hits from skipping the fight."}).defineInRange(this.title + " Max Damage Per Hit", this.defaultHitCap, 0.0D, 1000000.0D);
         this.dpsCap = builder.comment(new String[]{"Every hit fills a budget of Max Damage Per Hit; it empties by this much per second.", "Hits beyond a full budget deal almost nothing, so bursts and multi-hit spells cannot shred him. 0 means no limit."}).defineInRange(this.title + " DPS Cap", this.defaultDpsCap, 0.0D, 1000000.0D);
         this.rangeCap = builder.comment(new String[]{"An attacker farther away than this many blocks deals less damage, none at 1.5 times the distance.", "Stops sniping him from outside the arena. 0 means no limit."}).defineInRange(this.title + " Range Cap", this.defaultRangeCap, 0.0D, 1000000.0D);
         this.hpDamage = builder.comment(new String[]{"Each hit of the " + this.title + " also deals this share of the target's max health (0.05 = 5 %),", "at most as much again as the hit itself. Keeps him dangerous for targets with a lot of health. 0 turns it off."}).defineInRange(this.title + " Max Health Damage", this.defaultHpDamage, 0.0D, 1.0D);
         this.combo = builder.comment(new String[]{"How many attacks the " + this.title + " chains before he takes a breather.", "There is also a chance per attack to cut the chain short, so the average is below this number."}).defineInRange(this.title + " Attacks Per Combo", this.defaultCombo, 1, 20);
         builder.pop();
      }

      // $FF: synthetic method
      private static CinderConfig.Boss[] $values() {
         return new CinderConfig.Boss[]{NIGHTLORD, MELKOR, LOTHRIC, SOUL_OF_CINDER, ABYSS_WATCHERS};
      }
   }
}
