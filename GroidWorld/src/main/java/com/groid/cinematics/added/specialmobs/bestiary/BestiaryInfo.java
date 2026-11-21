package com.groid.cinematics.added.specialmobs.bestiary;

import com.groid.cinematics.added.specialmobs.lib.Cfg.AttributeEntry;
import com.groid.cinematics.added.specialmobs.lib.Cfg.AttributeList;
import com.groid.cinematics.added.specialmobs.lib.Cfg.RegistryEntryList;

import com.groid.cinematics.added.specialmobs.SpecialMobs;
import com.groid.cinematics.added.specialmobs.util.References;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.registries.ForgeRegistries;

/** A species' stats, textures and traits. GROID: Crust's value types are ours (lib/Cfg); the spawn weights and themes no longer weight anything. */
public class BestiaryInfo {
   public final int eggSpotsColor;
   public final float baseScale;
   public final BestiaryInfo.DefaultWeight defaultWeight;
   public final BestiaryInfo.Theme theme;
   public final AttributeList defaultAttributes;
   public final ResourceLocation texture;
   public final ResourceLocation eyesTexture;
   public final ResourceLocation overlayTexture;
   public final ResourceLocation animationTexture;
   public final int experience;
   public final int healTime;
   public final double fallDamageMultiplier;
   public final boolean isImmuneToFire;
   public final boolean isImmuneToBurning;
   public final boolean canBreatheInWater;
   public final boolean ignoreWaterPush;
   public final boolean isDamagedByWater;
   public final boolean allowLeashing;
   public final boolean ignorePressurePlates;
   public final RegistryEntryList<Block> immuneToStickyBlocks;
   public final RegistryEntryList<MobEffect> immuneToPotions;
   public final double rangedAttackDamage;
   public final double rangedAttackSpread;
   public final double rangedWalkSpeed;
   public final int rangedAttackCooldown;
   public final int rangedAttackMaxCooldown;
   public final double rangedAttackMaxRange;

   public static BestiaryInfo.Builder of(MobFamily.Species<?> species, EntityType.Builder<?> typeBuilder) {
      return new BestiaryInfo.Builder(species, typeBuilder);
   }

   private BestiaryInfo(int eggColor, float scale, BestiaryInfo.DefaultWeight weight, BestiaryInfo.Theme spawnTheme, List<AttributeEntry> attributes, ResourceLocation tex, ResourceLocation eyeTex, ResourceLocation ovrTex, ResourceLocation animTex, int xp, int regen, double fallDmg, boolean fireImm, boolean burnImm, boolean drownImm, boolean pushImm, boolean waterDmg, boolean leash, boolean plateImm, Object[] blockImm, Object[] effectImm, double raDmg, double raVar, double raSpd, int raCD, int raMCD, double raRng) {
      this.eggSpotsColor = eggColor;
      this.baseScale = scale;
      this.defaultWeight = weight;
      this.theme = spawnTheme;
      this.defaultAttributes = new AttributeList(attributes);
      this.texture = tex;
      this.eyesTexture = eyeTex;
      this.overlayTexture = ovrTex;
      this.animationTexture = animTex;
      this.experience = xp;
      this.healTime = regen;
      this.fallDamageMultiplier = fallDmg;
      this.isImmuneToFire = fireImm;
      this.isImmuneToBurning = burnImm;
      this.canBreatheInWater = drownImm;
      this.ignoreWaterPush = pushImm;
      this.isDamagedByWater = waterDmg;
      this.allowLeashing = leash;
      this.ignorePressurePlates = plateImm;
      this.immuneToStickyBlocks = new RegistryEntryList<>(blockImm);
      this.immuneToPotions = new RegistryEntryList<>(effectImm);
      this.rangedAttackDamage = raDmg;
      this.rangedAttackSpread = raVar;
      this.rangedWalkSpeed = raSpd;
      this.rangedAttackCooldown = raCD;
      this.rangedAttackMaxCooldown = raMCD;
      this.rangedAttackMaxRange = raRng;
   }

   public static final class Builder {
      private final MobFamily.Species<?> owningSpecies;
      private final EntityType.Builder<?> entityTypeBuilder;
      private boolean colorSet;
      private int eggSpotsColor;
      private BestiaryInfo.DefaultWeight defaultWeight = BestiaryInfo.DefaultWeight.DEFAULT;
      private BestiaryInfo.Theme spawnTheme = BestiaryInfo.Theme.NONE;
      private final List<AttributeEntry> attributes = new ArrayList();
      private float baseScale = 1.0F;
      private ResourceLocation texture;
      private ResourceLocation eyesTexture;
      private ResourceLocation overlayTexture;
      private ResourceLocation animationTexture;
      private int experience = -1;
      private int healTime;
      private double fallDamageMultiplier = 1.0D;
      private boolean isImmuneToFire;
      private boolean isImmuneToBurning;
      private boolean canBreatheInWater;
      private boolean ignoreWaterPush;
      private boolean isDamagedByWater;
      private boolean allowLeashing;
      private boolean ignorePressurePlates;
      private final ArrayList<Object> immuneToStickyBlocks = new ArrayList();
      private final ArrayList<Object> immuneToPotions = new ArrayList();
      private double rangedAttackDamage = -1.0D;
      private double rangedAttackSpread = -1.0D;
      private double rangedWalkSpeed = -1.0D;
      private int rangedAttackCooldown = -1;
      private int rangedAttackMaxCooldown = -1;
      private double rangedAttackMaxRange = -1.0D;

      private Builder(MobFamily.Species<?> species, EntityType.Builder<?> typeBuilder) {
         this.owningSpecies = species;
         this.entityTypeBuilder = typeBuilder;
         if (species.specialVariantName == null) {
            if (species.family.replaceableTypes[0].fireImmune()) {
               this.isImmuneToFire = true;
            }
         } else {
            BestiaryInfo parent = species.family.vanillaReplacement.bestiaryInfo;
            this.baseScale = parent.baseScale;
            this.texture = parent.texture;
            this.eyesTexture = parent.eyesTexture;
            this.overlayTexture = parent.overlayTexture;
            this.animationTexture = parent.animationTexture;
            this.experience = parent.experience;
            this.healTime = parent.healTime;
            this.fallDamageMultiplier = parent.fallDamageMultiplier;
            this.isImmuneToFire = parent.isImmuneToFire;
            this.isImmuneToBurning = parent.isImmuneToBurning;
            this.canBreatheInWater = parent.canBreatheInWater;
            this.ignoreWaterPush = parent.ignoreWaterPush;
            this.isDamagedByWater = parent.isDamagedByWater;
            this.allowLeashing = parent.allowLeashing;
            this.ignorePressurePlates = parent.ignorePressurePlates;
            this.immuneToStickyBlocks.addAll(parent.immuneToStickyBlocks.raw());
            this.immuneToPotions.addAll(parent.immuneToPotions.raw());
            this.setAllRangedStats(parent.rangedAttackDamage, parent.rangedAttackSpread, parent.rangedWalkSpeed, parent.rangedAttackCooldown, parent.rangedAttackMaxCooldown, parent.rangedAttackMaxRange);
         }

      }

      BestiaryInfo build() {
         if (!this.colorSet) {
            throw new IllegalStateException("Species " + this.owningSpecies.name + " has not assigned egg spots color!");
         } else if (this.experience < 0) {
            throw new IllegalStateException("Family " + this.owningSpecies.family.name + " has not set the base experience value!");
         } else {
            return new BestiaryInfo(this.eggSpotsColor, this.baseScale, this.defaultWeight, this.spawnTheme, this.attributes, this.texture, this.eyesTexture, this.overlayTexture, this.animationTexture, this.experience, this.healTime, this.fallDamageMultiplier, this.isImmuneToFire, this.isImmuneToBurning, this.canBreatheInWater, this.ignoreWaterPush, this.isDamagedByWater, this.allowLeashing, this.ignorePressurePlates, this.immuneToStickyBlocks.toArray(), this.immuneToPotions.toArray(), this.rangedAttackDamage, this.rangedAttackSpread, this.rangedWalkSpeed, this.rangedAttackCooldown, this.rangedAttackMaxCooldown, this.rangedAttackMaxRange);
         }
      }

      public BestiaryInfo.Builder color(int eggColor) {
         this.eggSpotsColor = eggColor;
         this.colorSet = true;
         return this;
      }

      public BestiaryInfo.Builder weight(BestiaryInfo.DefaultWeight weight) {
         this.defaultWeight = weight;
         return this;
      }

      public BestiaryInfo.Builder theme(BestiaryInfo.Theme theme) {
         this.spawnTheme = theme;
         return this;
      }

      public BestiaryInfo.Builder familySize(float renderScale) {
         if (this.owningSpecies.specialVariantName != null) {
            throw new IllegalStateException("Special variant " + this.owningSpecies.specialVariantName + " cannot set family render scale!");
         } else {
            this.baseScale = renderScale;
            return this;
         }
      }

      public BestiaryInfo.Builder size(float renderScale, float width, float height) {
         this.baseScale = renderScale;
         this.entityTypeBuilder.sized(width, height);
         return this;
      }

      /** @deprecated */
      @Deprecated(
         since = "3.1.14",
         forRemoval = true
      )
      public BestiaryInfo.Builder vanillaTexturesAll(String tex, String eyeTex, String ovrTex) {
         return this.vanillaBaseTexture(tex).vanillaEyesTexture(eyeTex).vanillaOverlayTexture(ovrTex);
      }

      /** @deprecated */
      @Deprecated(
         since = "3.1.14",
         forRemoval = true
      )
      public BestiaryInfo.Builder vanillaTextureWithEyes(String tex, String eyeTex) {
         return this.vanillaBaseTexture(tex).vanillaEyesTexture(eyeTex).noOverlayTexture();
      }

      /** @deprecated */
      @Deprecated(
         since = "3.1.14",
         forRemoval = true
      )
      public BestiaryInfo.Builder vanillaTextureWithOverlay(String tex, String ovrTex) {
         return this.vanillaBaseTexture(tex).noEyesTexture().vanillaOverlayTexture(ovrTex);
      }

      /** @deprecated */
      @Deprecated(
         since = "3.1.14",
         forRemoval = true
      )
      public BestiaryInfo.Builder vanillaTextureWithAnimation(String tex, String aniTex) {
         return this.vanillaBaseTexture(tex).noEyesTexture().vanillaAnimationTexture(aniTex);
      }

      /** @deprecated */
      @Deprecated(
         since = "3.1.14",
         forRemoval = true
      )
      public BestiaryInfo.Builder vanillaTextureBaseOnly(String tex) {
         return this.vanillaBaseTexture(tex).noEyesTexture().noOverlayTexture();
      }

      /** @deprecated */
      @Deprecated(
         since = "3.1.14",
         forRemoval = true
      )
      private BestiaryInfo.Builder vanillaBaseTexture(String tex) {
         return this.baseTexture(ResourceLocation.tryParse(tex));
      }

      /** @deprecated */
      @Deprecated(
         since = "3.1.14",
         forRemoval = true
      )
      private BestiaryInfo.Builder vanillaEyesTexture(String eyeTex) {
         return this.eyesTexture(ResourceLocation.tryParse(eyeTex));
      }

      /** @deprecated */
      @Deprecated(
         since = "3.1.14",
         forRemoval = true
      )
      private BestiaryInfo.Builder vanillaOverlayTexture(String ovrTex) {
         return this.overlayTexture(ResourceLocation.tryParse(ovrTex));
      }

      /** @deprecated */
      @Deprecated(
         since = "3.1.14",
         forRemoval = true
      )
      private BestiaryInfo.Builder vanillaAnimationTexture(String aniTex) {
         return this.animationTexture(ResourceLocation.tryParse(aniTex));
      }

      public BestiaryInfo.Builder uniqueTexturesAll() {
         return this.uniqueBaseTexture().uniqueEyesTexture().uniqueOverlayTexture();
      }

      public BestiaryInfo.Builder uniqueTextureWithEyes() {
         return this.uniqueBaseTexture().uniqueEyesTexture().noOverlayTexture();
      }

      public BestiaryInfo.Builder uniqueTextureWithOverlay() {
         return this.uniqueBaseTexture().noEyesTexture().uniqueOverlayTexture();
      }

      public BestiaryInfo.Builder uniqueTextureWithAnimation() {
         return this.uniqueBaseTexture().noEyesTexture().uniqueAnimationTexture();
      }

      public BestiaryInfo.Builder uniqueTextureBaseOnly() {
         return this.uniqueBaseTexture().noEyesTexture().noOverlayTexture();
      }

      private BestiaryInfo.Builder uniqueBaseTexture() {
         return this.baseTexture(this.getBaseTexture());
      }

      public BestiaryInfo.Builder uniqueEyesTexture() {
         return this.eyesTexture(this.getEyesTexture());
      }

      public BestiaryInfo.Builder uniqueOverlayTexture() {
         return this.overlayTexture(this.getOverlayTexture());
      }

      public BestiaryInfo.Builder uniqueAnimationTexture() {
         return this.animationTexture(this.getAnimationTexture());
      }

      private ResourceLocation getBaseTexture() {
         return this.toTexture("");
      }

      private ResourceLocation getEyesTexture() {
         return this.toTexture("_eyes");
      }

      private ResourceLocation getOverlayTexture() {
         return this.toTexture("_overlay");
      }

      private ResourceLocation getAnimationTexture() {
         return this.toTexture("_anim");
      }

      private ResourceLocation toTexture(String suffix) {
         return References.getEntityTexture(camelCaseToLowerUnderscore(this.owningSpecies.family.name), camelCaseToLowerUnderscore(this.owningSpecies.specialVariantName), suffix);
      }

      public BestiaryInfo.Builder noEyesTexture() {
         return this.eyesTexture((ResourceLocation)null);
      }

      public BestiaryInfo.Builder noOverlayTexture() {
         return this.overlayTexture((ResourceLocation)null);
      }

      public BestiaryInfo.Builder noAnimationTexture() {
         return this.animationTexture((ResourceLocation)null);
      }

      public BestiaryInfo.Builder modBaseTexture(String tex) {
         this.texture = SpecialMobs.rl(tex);
         return this;
      }

      public BestiaryInfo.Builder modEyesTexture(String eyesTex) {
         this.eyesTexture = SpecialMobs.rl(eyesTex);
         return this;
      }

      public BestiaryInfo.Builder modOverlayTexture(String ovrTex) {
         this.overlayTexture = SpecialMobs.rl(ovrTex);
         return this;
      }

      public BestiaryInfo.Builder modAnimationTexture(String aniTex) {
         this.animationTexture = SpecialMobs.rl(aniTex);
         return this;
      }

      private BestiaryInfo.Builder baseTexture(@Nullable ResourceLocation tex) {
         this.texture = tex;
         return this;
      }

      private BestiaryInfo.Builder eyesTexture(@Nullable ResourceLocation eyeTex) {
         this.eyesTexture = eyeTex;
         return this;
      }

      private BestiaryInfo.Builder overlayTexture(@Nullable ResourceLocation ovrTex) {
         this.overlayTexture = ovrTex;
         return this;
      }

      private BestiaryInfo.Builder animationTexture(@Nullable ResourceLocation aniTex) {
         this.animationTexture = aniTex;
         return this;
      }

      public BestiaryInfo.Builder undead() {
         return this.drownImmune().effectImmune(MobEffects.REGENERATION, MobEffects.POISON);
      }

      public BestiaryInfo.Builder spider() {
         return this.webImmune().effectImmune(MobEffects.POISON);
      }

      public BestiaryInfo.Builder experience(int xp) {
         this.experience = xp;
         return this;
      }

      public BestiaryInfo.Builder addExperience(int xp) {
         return this.experience(this.experience + xp);
      }

      public BestiaryInfo.Builder regen(int time) {
         this.healTime = time;
         return this;
      }

      public BestiaryInfo.Builder fallImmune() {
         return this.fallDamage(0.0D);
      }

      public BestiaryInfo.Builder fallDamage(double multiplier) {
         this.fallDamageMultiplier = multiplier;
         return this;
      }

      public BestiaryInfo.Builder fireImmune() {
         this.entityTypeBuilder.fireImmune();
         this.isImmuneToFire = true;
         return this;
      }

      public BestiaryInfo.Builder burnImmune() {
         this.isImmuneToBurning = true;
         return this;
      }

      public BestiaryInfo.Builder drownImmune() {
         this.canBreatheInWater = true;
         return this;
      }

      public BestiaryInfo.Builder fluidPushImmune() {
         this.ignoreWaterPush = true;
         return this;
      }

      public BestiaryInfo.Builder waterSensitive() {
         this.isDamagedByWater = true;
         return this;
      }

      public BestiaryInfo.Builder waterInsensitive() {
         this.isDamagedByWater = false;
         return this;
      }

      public BestiaryInfo.Builder leashable() {
         this.allowLeashing = true;
         return this;
      }

      public BestiaryInfo.Builder pressurePlateImmune() {
         this.ignorePressurePlates = true;
         return this;
      }

      public BestiaryInfo.Builder hazardImmune(Block... hazards) {
         this.entityTypeBuilder.immuneTo(hazards);
         return this;
      }

      public BestiaryInfo.Builder webImmune() {
         return this.stickyBlockImmune(Blocks.COBWEB);
      }

      public BestiaryInfo.Builder stickyBlockImmune(Block... blocks) {
         this.immuneToStickyBlocks.addAll(Arrays.asList(blocks));
         return this;
      }

      public BestiaryInfo.Builder effectImmune(Object... effects) {
         this.immuneToPotions.addAll(Arrays.asList(effects));
         return this;
      }

      public BestiaryInfo.Builder bowAttack(double damage, double spread, double walkSpeed, int cooldown, double range) {
         return this.rangedDamage(damage).rangedSpread(spread).rangedWalkSpeed(walkSpeed).rangedCooldown(cooldown).rangedMaxRange(range);
      }

      public BestiaryInfo.Builder throwAttack(double spread, double walkSpeed, int cooldown, double range) {
         return this.rangedSpread(spread).rangedWalkSpeed(walkSpeed).rangedCooldown(cooldown).rangedMaxRange(range);
      }

      public BestiaryInfo.Builder fireballAttack(double spread, int charge, int cooldown, double range) {
         return this.rangedSpread(spread).rangedCooldown(charge).rangedMaxCooldown(charge + cooldown).rangedMaxRange(range);
      }

      public BestiaryInfo.Builder spitAttack(double damage, double spread, int cooldown, int extraCooldown, double range) {
         return this.rangedDamage(damage).rangedSpread(spread).rangedCooldown(cooldown).rangedMaxCooldown(cooldown + extraCooldown).rangedMaxRange(range);
      }

      public BestiaryInfo.Builder spitAttackMultiplied(double damage, double spread, float cooldown, double range) {
         return this.multiplyRangedDamage(damage).multiplyRangedSpread(spread).multiplyRangedCooldown(cooldown).multiplyRangedMaxCooldown(cooldown).multiplyRangedMaxRange(range);
      }

      public BestiaryInfo.Builder convertRangedAttackToFishing(double spread, int cooldown, double range) {
         return this.setAllRangedStats(-1.0D, spread, -1.0D, cooldown, -1, range);
      }

      public BestiaryInfo.Builder convertRangedAttackToBeam(double damage, double turnSpeed, int charge, int duration, double range) {
         return this.setAllRangedStats(damage, -1.0D, turnSpeed, charge, charge + duration, range);
      }

      public BestiaryInfo.Builder disableRangedAttack() {
         return this.rangedMaxRange(0.0D);
      }

      public BestiaryInfo.Builder addToRangedDamage(double value) {
         return this.rangedDamage(this.rangedAttackDamage + value);
      }

      public BestiaryInfo.Builder multiplyRangedDamage(double value) {
         return this.rangedDamage(this.rangedAttackDamage * value);
      }

      public BestiaryInfo.Builder rangedDamage(double value) {
         if (this.owningSpecies.specialVariantName != null && this.rangedAttackDamage < 0.0D) {
            throw new IllegalStateException("Attempted to add inapplicable ranged attack stat!");
         } else {
            this.rangedAttackDamage = value;
            return this;
         }
      }

      public BestiaryInfo.Builder multiplyRangedSpread(double value) {
         return this.rangedSpread(this.rangedAttackSpread * value);
      }

      public BestiaryInfo.Builder rangedSpread(double value) {
         if (this.owningSpecies.specialVariantName != null && this.rangedAttackSpread < 0.0D) {
            throw new IllegalStateException("Attempted to add inapplicable ranged attack stat!");
         } else {
            this.rangedAttackSpread = value;
            return this;
         }
      }

      public BestiaryInfo.Builder multiplyRangedWalkSpeed(double value) {
         return this.rangedWalkSpeed(this.rangedWalkSpeed * value);
      }

      public BestiaryInfo.Builder rangedWalkSpeed(double value) {
         if (this.owningSpecies.specialVariantName != null && this.rangedWalkSpeed < 0.0D) {
            throw new IllegalStateException("Attempted to add inapplicable ranged attack stat!");
         } else {
            this.rangedWalkSpeed = value;
            return this;
         }
      }

      public BestiaryInfo.Builder multiplyRangedCooldown(float value) {
         return this.rangedCooldown(Math.round((float)this.rangedAttackCooldown * value));
      }

      public BestiaryInfo.Builder rangedCooldown(int value) {
         if (this.owningSpecies.specialVariantName != null && this.rangedAttackCooldown < 0) {
            throw new IllegalStateException("Attempted to add inapplicable ranged attack stat!");
         } else {
            this.rangedAttackCooldown = value;
            return this;
         }
      }

      public BestiaryInfo.Builder multiplyRangedMaxCooldown(float value) {
         return this.rangedCooldown(Math.round((float)this.rangedAttackMaxCooldown * value));
      }

      public BestiaryInfo.Builder rangedMaxCooldown(int value) {
         if (this.owningSpecies.specialVariantName != null && this.rangedAttackMaxCooldown < 0) {
            throw new IllegalStateException("Attempted to add inapplicable ranged attack stat!");
         } else {
            this.rangedAttackMaxCooldown = value;
            return this;
         }
      }

      public BestiaryInfo.Builder multiplyRangedMaxRange(double value) {
         return this.rangedMaxRange(this.rangedAttackMaxRange * value);
      }

      public BestiaryInfo.Builder rangedMaxRange(double value) {
         if (this.owningSpecies.specialVariantName != null && this.rangedAttackMaxRange < 0.0D) {
            throw new IllegalStateException("Attempted to add inapplicable ranged attack stat!");
         } else {
            this.rangedAttackMaxRange = value;
            return this;
         }
      }

      private BestiaryInfo.Builder setAllRangedStats(double damage, double spread, double walkSpeed, int cooldown, int maxCooldown, double range) {
         this.rangedAttackDamage = damage;
         this.rangedAttackSpread = spread;
         this.rangedWalkSpeed = walkSpeed;
         this.rangedAttackCooldown = cooldown;
         this.rangedAttackMaxCooldown = maxCooldown;
         this.rangedAttackMaxRange = range;
         return this;
      }

      public BestiaryInfo.Builder addToAttribute(Attribute attribute, double value) {
         if (attribute == Attributes.MOVEMENT_SPEED) {
            throw new IllegalArgumentException("Do not add flat movement speed!");
         } else {
            this.attributes.add(AttributeEntry.add(attribute, value));
            return this;
         }
      }

      public BestiaryInfo.Builder multiplyAttribute(Attribute attribute, double value) {
         this.attributes.add(AttributeEntry.mult(attribute, value));
         return this;
      }
   }

   public static enum DefaultWeight {
      DEFAULT(60.0D),
      DISABLED(0.0D),
      LOWEST(60.0D / 8.0D),
      LOW(60.0D / 4.0D),
      HIGH(60.0D * 2.5D),
      HIGHEST(60.0D * 5.0D);

      public final double value;

      private DefaultWeight(double v) {
         this.value = v;
      }
   }

   /** GROID: the species' spawn themes (they weighted the replacer's picks by biome and weather); the replacer is cut, the names stay. */
   public static enum Theme {
      NONE, FIRE, ICE, DESERT, WATER, FOREST, MOUNTAIN, STORM, TROPICAL, FISHING;
   }

   /** Crust's ConfigUtil.camelCaseToLowerUnderscore: "MagmaCube" -> "magma_cube". */
   static String camelCaseToLowerUnderscore(String name) {
      return name.replaceAll("(?<!^)(?=[A-Z])", "_").toLowerCase(java.util.Locale.ROOT);
   }
}
