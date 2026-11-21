package com.groid.cinematics.added.specialmobs.util;

import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;
import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.config.species.SpeciesConfig;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;

/** Special Mobs' annotation-driven species hooks. GROID: without the spawn placement, language, loot table and entity tag hooks (datagen and the replacer are cut). */
public final class AnnotationHelper {
   public static void injectSpeciesReference(MobFamily.Species<?> species) {
      try {
         Field field = getField(species.entityClass, SpecialMob.SpeciesReference.class);
         field.set((Object)null, species);
      } catch (NoSuchFieldException | IllegalAccessException var2) {
         throw new RuntimeException("Entity class for " + species.name + " has invalid species reference holder", var2);
      }
   }

   public static void verifySpeciesSupplier(MobFamily.Species<?> species) {
      try {
         getNonstaticMethod(species.entityClass, SpecialMob.SpeciesSupplier.class);
      } catch (NoSuchMethodException var2) {
         throw new RuntimeException("Entity class for " + species.name + " does not override ISpecialMob#getSpecies()", var2);
      }
   }

   public static <T extends Mob> BestiaryInfo.Builder getBestiaryInfo(MobFamily.Species<T> species, BestiaryInfo.Builder bestiaryInfo) {
      try {
         getMethod(species.entityClass, SpecialMob.BestiaryInfoSupplier.class).invoke((Object)null, bestiaryInfo);
         return bestiaryInfo;
      } catch (NoSuchMethodException | InvocationTargetException | IllegalAccessException var3) {
         throw new RuntimeException("Entity class for " + species.name + " has invalid bestiary info method", var3);
      }
   }

   public static SpeciesConfig createConfig(ConfigManager manager, MobFamily.Species<?> species) {
      try {
         Method supplier = getMethodOrSuperOptional(species.entityClass, SpecialMob.ConfigSupplier.class);
         return supplier == null ? new SpeciesConfig(manager, species) : (SpeciesConfig)supplier.invoke((Object)null, manager, species);
      } catch (IllegalAccessException | InvocationTargetException var3) {
         throw new RuntimeException("Entity class for " + species.name + " has invalid config creation method", var3);
      }
   }

   public static AttributeSupplier.Builder createAttributes(MobFamily.Species<?> species) {
      try {
         return (AttributeSupplier.Builder)getMethodOrSuper(species.entityClass, SpecialMob.AttributeSupplier.class).invoke((Object)null);
      } catch (InvocationTargetException | IllegalAccessException | NoSuchMethodException var2) {
         throw new RuntimeException("Entity class for " + species.name + " has invalid attribute creation method", var2);
      }
   }

   public static <T extends Mob> EntityType.EntityFactory<T> getEntityFactory(MobFamily.Species<T> species) {
      try {
         return (EntityType.EntityFactory)getMethod(species.entityClass, SpecialMob.Factory.class).invoke((Object)null);
      } catch (InvocationTargetException | IllegalAccessException | NoSuchMethodException var2) {
         throw new RuntimeException("Entity class for " + species.name + " has invalid factory provider method", var2);
      }
   }

   private static Field getField(Class<?> type, Class<? extends Annotation> annotation) throws NoSuchFieldException {
      Field field = getFieldOptional(type, annotation);
      if (field == null) {
         throw new NoSuchFieldException(String.format("Could not find required static @%s annotated field in %s", annotation.getSimpleName(), type.getName()));
      } else {
         return field;
      }
   }

   @Nullable
   private static Field getFieldOptional(Class<?> type, Class<? extends Annotation> annotation) {
      for(Field field : type.getDeclaredFields()) {
         if (Modifier.isStatic(field.getModifiers()) && field.isAnnotationPresent(annotation)) {
            return field;
         }
      }

      return null;
   }

   private static Method getNonstaticMethod(Class<?> type, Class<? extends Annotation> annotation) throws NoSuchMethodException {
      for(Method method : type.getDeclaredMethods()) {
         if (!Modifier.isStatic(method.getModifiers()) && method.isAnnotationPresent(annotation)) {
            return method;
         }
      }

      throw new NoSuchMethodException(String.format("Could not find required nonstatic @%s annotated method in %s", annotation.getSimpleName(), type.getName()));
   }

   private static Method getMethod(Class<?> type, Class<? extends Annotation> annotation) throws NoSuchMethodException {
      for(Method method : type.getDeclaredMethods()) {
         if (Modifier.isStatic(method.getModifiers()) && method.isAnnotationPresent(annotation)) {
            return method;
         }
      }

      throw new NoSuchMethodException(String.format("Could not find required static @%s annotated method in %s", annotation.getSimpleName(), type.getName()));
   }

   private static Method getMethodOrSuper(Class<? extends LivingEntity> type, Class<? extends Annotation> annotation) throws NoSuchMethodException {
      Method method = getMethodOrSuperOptional(type, annotation);
      if (method == null) {
         throw new NoSuchMethodException(String.format("Could not find 'overridable' static @%s annotated method in %s or its parents", annotation.getSimpleName(), type.getName()));
      } else {
         return method;
      }
   }

   @Nullable
   private static Method getMethodOrSuperOptional(Class<? extends LivingEntity> type, Class<? extends Annotation> annotation) {
      for(Class<?> currentType = type; currentType != LivingEntity.class; currentType = currentType.getSuperclass()) {
         for(Method method : currentType.getDeclaredMethods()) {
            if (Modifier.isStatic(method.getModifiers()) && method.isAnnotationPresent(annotation)) {
               return method;
            }
         }
      }

      return null;
   }
}
