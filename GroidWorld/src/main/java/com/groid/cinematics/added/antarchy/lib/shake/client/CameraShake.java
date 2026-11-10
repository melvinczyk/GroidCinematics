package com.groid.cinematics.added.antarchy.lib.shake.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BooleanSupplier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class CameraShake {
   private static final Map<LivingEntity, CameraShake.Source> SOURCES = new HashMap();
   private static final List<CameraShake.Impact> IMPACTS = new ArrayList();
   private static final List<CameraShake.StrengthSource> STRENGTH_SOURCES = new CopyOnWriteArrayList();

   private CameraShake() {
   }

   public static void register(LivingEntity entity, double range, float strength, BooleanSupplier active) {
      SOURCES.putIfAbsent(entity, new CameraShake.Source(range, strength, active));
   }

   public static void addStrengthSource(CameraShake.StrengthSource source) {
      STRENGTH_SOURCES.add(source);
   }

   public static void triggerImpact(Vec3 position, float intensity, int durationTicks, float radius) {
      int ticks = Math.max(1, durationTicks);
      IMPACTS.add(new CameraShake.Impact(position, intensity, ticks, ticks, Math.max(1.0F, radius)));
   }

   public static float getStrength(Vec3 cameraPos) {
      float total = 0.0F;
      Iterator<Map.Entry<LivingEntity, CameraShake.Source>> iterator = SOURCES.entrySet().iterator();

      while(iterator.hasNext()) {
         Map.Entry<LivingEntity, CameraShake.Source> entry = (Map.Entry)iterator.next();
         LivingEntity entity = (LivingEntity)entry.getKey();
         CameraShake.Source source = (CameraShake.Source)entry.getValue();
         if (!entity.isRemoved() && entity.isAlive() && source.active().getAsBoolean()) {
            double distance = Math.sqrt(cameraPos.distanceToSqr(entity.position().add(0.0D, (double)entity.getBbHeight() * 0.5D, 0.0D)));
            if (!(distance > source.range())) {
               total += (float)((1.0D - distance / source.range()) * (double)source.strength());
            }
         } else {
            iterator.remove();
         }
      }

      Iterator<CameraShake.Impact> impactIterator = IMPACTS.iterator();

      while(impactIterator.hasNext()) {
         CameraShake.Impact impact = (CameraShake.Impact)impactIterator.next();
         if (impact.remainingTicks() <= 0) {
            impactIterator.remove();
         } else {
            double distance = Math.sqrt(cameraPos.distanceToSqr(impact.position()));
            if (!(distance > (double)impact.radius())) {
               total += (float)((1.0D - distance / (double)impact.radius()) * (double)impact.intensity() * (double)((float)impact.remainingTicks() / (float)Math.max(1, impact.totalTicks())));
            }
         }
      }

      for(CameraShake.StrengthSource source : STRENGTH_SOURCES) {
         total += source.strength(cameraPos);
      }

      return total;
   }

   public static CameraShake.Angles angles(Vec3 cameraPos, float time) {
      float strength = getStrength(cameraPos);
      return strength <= 0.0F ? null : new CameraShake.Angles(Mth.sin(time * 1.5F) * strength * 2.5F, Mth.cos(time * 1.8F) * strength * 2.0F, Mth.sin(time * 2.2F) * strength * 1.5F);
   }

   public static void tick() {
      for(int i = IMPACTS.size() - 1; i >= 0; --i) {
         CameraShake.Impact impact = (CameraShake.Impact)IMPACTS.get(i);
         if (impact.remainingTicks() <= 1) {
            IMPACTS.remove(i);
         } else {
            IMPACTS.set(i, impact.ticked());
         }
      }

   }

   public static void clear() {
      SOURCES.clear();
      IMPACTS.clear();
   }

   public static record Angles(float yaw, float pitch, float roll) {
   }

   private static record Impact(Vec3 position, float intensity, int remainingTicks, int totalTicks, float radius) {
      private CameraShake.Impact ticked() {
         return new CameraShake.Impact(this.position, this.intensity, this.remainingTicks - 1, this.totalTicks, this.radius);
      }
   }

   private static record Source(double range, float strength, BooleanSupplier active) {
   }

   @FunctionalInterface
   public interface StrengthSource {
      float strength(Vec3 var1);
   }
}
