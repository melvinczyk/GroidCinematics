package com.groid.cinematics.added.mebahel.draugr.util;

import java.util.Locale;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.core.registries.BuiltInRegistries;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.Nullable;

public final class DamageElementUtil {
   private static final Logger LOGGER = LogManager.getLogger("mebahelcreaturesdraugr/DamageElementUtil");
   private static final int MAX_SIGNATURE_CHARS = 512;
   private static final boolean DEBUG_LOG = false;

   private DamageElementUtil() {
   }

   public static DamageElementUtil.ElementResult compute(@Nullable DamageSource source, @Nullable Entity direct, @Nullable DamageElementUtil.@Nullable ElementConfig cfg) {
      if (cfg == null) {
         cfg = DamageElementUtil.ElementConfig.defaultPriority(1.0F, 1.0F, 1.0F);
      }

      boolean projectile = direct instanceof Projectile;
      String sig = "";

      try {
         sig = projectile ? buildStableProjectileSignature(direct) : buildStableWeaponSignature(source);
      } catch (Throwable var10) {
         safeWarn("compute() failed -> fallback to empty signature. err={}", var10);
         sig = "";
      }

      boolean fireLike = containsAny(sig, cfg.fireNeedles);
      boolean frostLike = containsAny(sig, cfg.frostNeedles);
      boolean waterLike = containsAny(sig, cfg.waterNeedles);
      float mult = 1.0F;
      String chosen = "none";
      if (frostLike) {
         mult = cfg.frostMult;
         chosen = "frost";
      } else if (waterLike) {
         mult = cfg.waterMult;
         chosen = "water";
      } else if (fireLike) {
         mult = cfg.fireMult;
         chosen = "fire";
      }

      mult = saneMultiplier(mult);
      return new DamageElementUtil.ElementResult(projectile, fireLike, frostLike, waterLike, mult, chosen, sig);
   }

   public static float apply(float amount, @Nullable DamageElementUtil.@Nullable ElementResult r) {
      if (r == null) {
         return amount;
      } else {
         float m = saneMultiplier(r.multiplier);
         return amount * m;
      }
   }

   public static String buildStableProjectileSignature(@Nullable Entity e) {
      if (e == null) {
         return "";
      } else {
         StringBuilder sb = new StringBuilder(256);
         tryAppendEntityType(sb, e);
         if (e instanceof ThrowableItemProjectile) {
            ThrowableItemProjectile tie = (ThrowableItemProjectile)e;
            ItemStack stack = ItemStack.EMPTY;

            try {
               stack = tie.getItem();
            } catch (NullPointerException var5) {
               stack = ItemStack.EMPTY;
            } catch (Throwable var6) {
               safeWarn("ThrownItemEntity.getStack() failed for entityType={} entityId={} err={}", safeEntityTypeId(e), safeEntityId(e), var6);
               stack = ItemStack.EMPTY;
            }

            if (stack != null && !stack.isEmpty()) {
               tryAppendItemStack(sb, stack, "thrown");
            }
         }

         return normalizeSignature(sb);
      }
   }

   public static String buildStableWeaponSignature(@Nullable DamageSource source) {
      if (source == null) {
         return "";
      } else {
         Entity attacker;
         try {
            attacker = source.getEntity();
         } catch (Throwable var6) {
            safeWarn("DamageSource.getAttacker() failed err={}", var6);
            return "";
         }

         if (attacker instanceof LivingEntity) {
            LivingEntity le = (LivingEntity)attacker;

            ItemStack weapon;
            try {
               weapon = le.getMainHandItem();
            } catch (Throwable var5) {
               safeWarn("LivingEntity.getMainHandStack() failed attackerType={} attackerId={} err={}", safeEntityTypeId(attacker), safeEntityId(attacker), var5);
               return "";
            }

            if (weapon != null && !weapon.isEmpty()) {
               StringBuilder sb = new StringBuilder(128);
               tryAppendItemStack(sb, weapon, "weapon");
               return normalizeSignature(sb);
            } else {
               return "";
            }
         } else {
            return "";
         }
      }
   }

   private static void tryAppendEntityType(StringBuilder sb, Entity e) {
      try {
         ResourceLocation entId = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType());
         if (entId != null) {
            appendToken(sb, entId.toString());
         }
      } catch (Throwable var4) {
         safeWarn("Could not append entity registry id. entityId={} err={}", safeEntityId(e), var4);
      }

      try {
         String key = e.getType().getDescriptionId();
         if (key != null && !key.isEmpty()) {
            appendToken(sb, key);
         }
      } catch (Throwable var3) {
         safeWarn("Could not append entity translation key. entityType={} entityId={} err={}", safeEntityTypeId(e), safeEntityId(e), var3);
      }

   }

   private static void tryAppendItemStack(StringBuilder sb, ItemStack stack, String context) {
      try {
         ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
         if (itemId != null) {
            appendToken(sb, itemId.toString());
         }
      } catch (Throwable var5) {
         safeWarn("Could not append {} item registry id. err={}", context, var5);
      }

      try {
         String key = stack.getItem().getDescriptionId();
         if (key != null && !key.isEmpty()) {
            appendToken(sb, key);
         }
      } catch (Throwable var4) {
         safeWarn("Could not append {} item translation key. err={}", context, var4);
      }

   }

   private static void appendToken(StringBuilder sb, String token) {
      if (token != null && !token.isEmpty()) {
         if (sb.length() < 512) {
            int remain = 512 - sb.length();
            if (remain > 1) {
               if (sb.length() > 0) {
                  sb.append(' ');
               }

               if (token.length() > remain - 1) {
                  sb.append(token, 0, Math.max(0, remain - 1));
               } else {
                  sb.append(token);
               }

            }
         }
      }
   }

   private static String normalizeSignature(StringBuilder sb) {
      if (sb != null && sb.length() != 0) {
         String s = sb.toString();
         s = s.trim().toLowerCase(Locale.ROOT);
         if (s.length() > 512) {
            s = s.substring(0, 512);
         }

         return s;
      } else {
         return "";
      }
   }

   public static boolean containsAny(@Nullable String haystack, String... needles) {
      if (haystack != null && !haystack.isEmpty()) {
         if (needles != null && needles.length != 0) {
            for(String n : needles) {
               if (n != null && !n.isEmpty()) {
                  String needle = n.toLowerCase(Locale.ROOT);
                  if (!needle.isEmpty() && haystack.contains(needle)) {
                     return true;
                  }
               }
            }

            return false;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static float saneMultiplier(float v) {
      if (!Float.isNaN(v) && !Float.isInfinite(v)) {
         return v < 0.0F ? 1.0F : v;
      } else {
         return 1.0F;
      }
   }

   private static String safeEntityTypeId(@Nullable Entity e) {
      if (e == null) {
         return "null";
      } else {
         try {
            ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType());
            return id == null ? e.getType().toString() : id.toString();
         } catch (Throwable var2) {
            return "unknown";
         }
      }
   }

   private static int safeEntityId(@Nullable Entity e) {
      if (e == null) {
         return -1;
      } else {
         try {
            return e.getId();
         } catch (Throwable var2) {
            return -1;
         }
      }
   }

   private static void safeWarn(String msg, Object... args) {
      try {
         LOGGER.warn("[DamageElementUtil] " + msg, args);
      } catch (Throwable var3) {
      }

   }

   public static final class ElementConfig {
      public final float fireMult;
      public final float frostMult;
      public final float waterMult;
      public final String[] fireNeedles;
      public final String[] frostNeedles;
      public final String[] waterNeedles;

      public ElementConfig(float fireMult, float frostMult, float waterMult, @Nullable String[] fireNeedles, @Nullable String[] frostNeedles, @Nullable String[] waterNeedles) {
         this.fireMult = DamageElementUtil.saneMultiplier(fireMult);
         this.frostMult = DamageElementUtil.saneMultiplier(frostMult);
         this.waterMult = DamageElementUtil.saneMultiplier(waterMult);
         this.fireNeedles = fireNeedles == null ? new String[0] : fireNeedles;
         this.frostNeedles = frostNeedles == null ? new String[0] : frostNeedles;
         this.waterNeedles = waterNeedles == null ? new String[0] : waterNeedles;
      }

      public static DamageElementUtil.ElementConfig defaultPriority(float fireMult, float frostMult, float waterMult) {
         return new DamageElementUtil.ElementConfig(fireMult, frostMult, waterMult, new String[]{"fire", "flame", "burn", "lava", "inferno"}, new String[]{"frost", "ice", "freeze", "froze", "snow", "stalhrim"}, new String[]{"water", "wet", "drown"});
      }
   }

   public static final class ElementResult {
      public final boolean projectile;
      public final boolean fireLike;
      public final boolean frostLike;
      public final boolean waterLike;
      public final float multiplier;
      public final String chosen;
      public final String signature;

      public ElementResult(boolean projectile, boolean fireLike, boolean frostLike, boolean waterLike, float multiplier, String chosen, String signature) {
         this.projectile = projectile;
         this.fireLike = fireLike;
         this.frostLike = frostLike;
         this.waterLike = waterLike;
         this.multiplier = multiplier;
         this.chosen = chosen;
         this.signature = signature;
      }
   }
}
