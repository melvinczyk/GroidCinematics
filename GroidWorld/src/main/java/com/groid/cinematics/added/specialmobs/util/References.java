package com.groid.cinematics.added.specialmobs.util;

import com.groid.cinematics.added.specialmobs.SpecialMobs;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;

public final class References {
   public static final AttributeModifier BABY_SPEED_BOOST = new AttributeModifier(UUID.fromString("B9766B59-9566-4402-BC1F-2EE2A276D836"), "Baby speed boost", 0.5D, Operation.MULTIPLY_BASE);
   public static final String ENTITY_PACKAGE = "com.groid.cinematics.added.specialmobs.entity.";
   public static final String VANILLA_REPLACEMENT_FORMAT = "%s._Special%sEntity";
   public static final String SPECIAL_VARIANT_FORMAT = "%s.%sEntity";
   private static final String TEXTURE_FORMAT = "textures/entity/%s/%s%s.png";
   public static final String TEXTURE_BASE_SUFFIX = "";
   public static final String TEXTURE_EYES_SUFFIX = "_eyes";
   public static final String TEXTURE_OVERLAY_SUFFIX = "_overlay";
   public static final String TEXTURE_ANIMATION_SUFFIX = "_anim";
   public static final String TEXTURE_ANIMATION_EYES_SUFFIX = "_anim_eyes";
   public static final String TAG_FORGE_DATA = "ForgeData";
   public static final String TAG_INIT = "SpecialMobsInit";
   public static final String TAG_SPECIAL_MOB_DATA = "SpecialMobsData";
   public static final String TAG_RENDER_SCALE = "RenderScale";
   public static final String TAG_EXPERIENCE = "Experience";
   public static final String TAG_REGENERATION = "Regeneration";
   public static final String TAG_FALL_MULTI = "FallMulti";
   public static final String TAG_FIRE_IMMUNE = "FireImmune";
   public static final String TAG_BURN_IMMUNE = "BurningImmune";
   public static final String TAG_LEASHABLE = "Leashable";
   public static final String TAG_TRAP_IMMUNE = "UnderPressure";
   public static final String TAG_DROWN_IMMUNE = "DrownImmune";
   public static final String TAG_WATER_PUSH_IMMUNE = "WaterPushImmune";
   public static final String TAG_WATER_DAMAGE = "WaterDamage";
   public static final String TAG_STICKY_IMMUNE = "StickyImmune";
   public static final String TAG_POTION_IMMUNE = "PotionImmune";
   public static final String TAG_RANGED_DAMAGE = "RangedDamage";
   public static final String TAG_RANGED_SPREAD = "RangedSpread";
   public static final String TAG_RANGED_WALK_SPEED = "RangedWalkSpeed";
   public static final String TAG_RANGED_COOLDOWN_MIN = "RangedCDMin";
   public static final String TAG_RANGED_COOLDOWN_MAX = "RangedCDMax";
   public static final String TAG_MAX_RANGE = "MaxRange";
   public static final String TAG_BOAT_TYPE = "Type";
   public static final String TAG_KNOCKBACK = "Knockback";
   public static final String TAG_SUPERCHARGED = "Supercharged";
   public static final String TAG_DRY_EXPLODE = "CannotExplodeWhileWet";
   public static final String TAG_WHILE_BURNING_EXPLODE = "ExplodesWhileBurning";
   public static final String TAG_WHEN_SHOT_EXPLODE = "ExplodesWhenShot";
   public static final String TAG_SHEATHED_ITEM = "SheathedItem";
   public static final String TAG_POTION_USE_TIME = "PotionUseTimer";
   public static final String TAG_BURST_COUNT = "FireballBurstCount";
   public static final String TAG_BURST_DELAY = "FireballBurstDelay";
   public static final String TAG_IS_BABY = "IsBaby";
   public static final String TAG_IS_SHIFTED = "IsShifted";
   public static final String TAG_SHIFT_TIME = "ShiftTime";
   public static final String TAG_BABIES = "Babies";
   public static final String TAG_EXTRA_BABIES = "ExtraBabies";
   public static final String TAG_SUMMONS = "Summons";
   public static final String TAG_GROWTH_LEVEL = "GrowthLevel";
   public static final String TAG_HEALTH_STACKS = "HealthStacks";
   public static final String TAG_FUSE_TIME = "FuseTime";
   public static final String TAG_AMMO = "Ammo";
   public static final String TAG_IS_FAKE = "IsFake";
   public static final String TAG_EXPLOSION_POWER = "ExplosionPower";

   public static ResourceLocation getEntityTexture(String path, String fileName) {
      return getEntityTexture(path, fileName, "");
   }

   public static ResourceLocation getEntityBaseTexture(String path, String fileName) {
      return getEntityTexture(path, fileName, "");
   }

   public static ResourceLocation getEntityEyesTexture(String path, String fileName) {
      return getEntityTexture(path, fileName, "_eyes");
   }

   public static ResourceLocation getEntityOverlayTexture(String path, String fileName) {
      return getEntityTexture(path, fileName, "_overlay");
   }

   public static ResourceLocation getEntityShootingTexture(String path, String fileName) {
      return getEntityTexture(path, fileName, "_anim");
   }

   public static ResourceLocation getEntityShootingEyesTexture(String path, String fileName) {
      return getEntityTexture(path, fileName, "_anim_eyes");
   }

   public static ResourceLocation getEntityTexture(String path, String fileName, String suffix) {
      return SpecialMobs.rl(String.format("textures/entity/%s/%s%s.png", path, fileName, suffix));
   }

   public static String[] translations(String key, String en, String es, String pt, String fr, String it, String de, String pir) {
      String[] translation = new String[]{key, en, es, pt, fr, it, de, pir};
      String[][] utf8ToUnicode = new String[][]{{"à", "à"}, {"á", "á"}, {"ã", "ã"}, {"ä", "ä"}, {"ç", "ç"}, {"è", "è"}, {"é", "é"}, {"ê", "ê"}, {"í", "í"}, {"ó", "ó"}, {"õ", "õ"}, {"ö", "ö"}, {"ù", "ù"}, {"û", "û"}, {"ü", "ü"}, {"œ", "œ"}};

      for(int i = 1; i < translation.length; ++i) {
         for(String[] fix : utf8ToUnicode) {
            translation[i] = translation[i].replace(fix[0], fix[1]);
         }
      }

      return translation;
   }
}
