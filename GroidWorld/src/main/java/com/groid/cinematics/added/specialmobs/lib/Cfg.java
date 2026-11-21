package com.groid.cinematics.added.specialmobs.lib;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;

/**
 * GROID: what is left of Crust's config system. Special Mobs reads every number through a config field; here each field is its default, fixed in code
 * (added/specialmobs/config). The class and method names are Crust's, so the species code reads as it did.
 */
public final class Cfg {
   private Cfg() {}

   /** Crust's config manager: only a parameter the species' config suppliers pass along. */
   public static final class ConfigManager {
      public static final ConfigManager NONE = new ConfigManager();

      private ConfigManager() {}
   }

   public static final class BooleanField {
      private final boolean value;

      public BooleanField(boolean value) {
         this.value = value;
      }

      public boolean get() {
         return this.value;
      }
   }

   public static final class DoubleField {
      private final double value;

      public DoubleField(double value) {
         this.value = value;
      }

      public double get() {
         return this.value;
      }

      public float getFloat() {
         return (float) this.value;
      }

      /** True with the chance this field holds (0 never, 1 always). */
      public boolean rollChance(RandomSource random) {
         return this.value > 0.0D && random.nextDouble() < this.value;
      }
   }

   public static final class IntField {
      private final int value;

      public IntField(int value) {
         this.value = value;
      }

      public int get() {
         return this.value;
      }

      /** A min..max (inclusive) range rolled on spawn. */
      public static final class RandomRange {
         private final int min;
         private final int max;

         public RandomRange(int min, int max) {
            this.min = min;
            this.max = max;
         }

         public int next(RandomSource random) {
            return this.max <= this.min ? this.min : this.min + random.nextInt(this.max - this.min + 1);
         }
      }
   }

   /** A field holding an object (Crust's list fields). */
   public static final class Value<T> {
      private final T value;

      public Value(T value) {
         this.value = value;
      }

      public T get() {
         return this.value;
      }
   }

   /** Crust's (lazy) registry entry list: registry objects, or suppliers of them (resolved when first read, after registration). */
   public static final class RegistryEntryList<T> {
      private final Object[] raw;
      private Set<T> entries;

      public RegistryEntryList(Object... raw) {
         this.raw = raw;
      }

      @SuppressWarnings("unchecked")
      public Set<T> getEntries() {
         if (this.entries == null) {
            Set<T> out = new LinkedHashSet<>();
            for (Object o : this.raw) {
               Object v = o instanceof Supplier<?> s ? s.get() : o;
               if (v != null) out.add((T) v);
            }
            this.entries = Collections.unmodifiableSet(out);
         }
         return this.entries;
      }

      public List<Object> raw() {
         return Arrays.asList(this.raw);
      }
   }

   /** One change to an attribute's base value: add, or multiply. */
   public static final class AttributeEntry {
      public final Attribute attribute;
      public final double value;
      public final boolean multiply;

      private AttributeEntry(Attribute attribute, double value, boolean multiply) {
         this.attribute = attribute;
         this.value = value;
         this.multiply = multiply;
      }

      public static AttributeEntry add(Attribute attribute, double value) {
         return new AttributeEntry(attribute, value, false);
      }

      public static AttributeEntry mult(Attribute attribute, double value) {
         return new AttributeEntry(attribute, value, true);
      }

      double applyTo(double base) {
         return this.multiply ? base * this.value : base + this.value;
      }
   }

   /** A species' attribute changes over its family's vanilla attributes, applied in order. */
   public static final class AttributeList {
      private final List<AttributeEntry> entries;

      public AttributeList(List<AttributeEntry> entries) {
         this.entries = List.copyOf(entries);
      }

      /** Re-applies the changes to a live entity (slimes reset their attributes when they change size). */
      public void apply(LivingEntity entity) {
         for (AttributeEntry e : this.entries) {
            AttributeInstance inst = entity.getAttribute(e.attribute);
            if (inst != null) inst.setBaseValue(e.applyTo(inst.getBaseValue()));
         }
      }

      /**
       * The species' attribute map: {@code base} built for its values, then each change written into {@code fresh} (a second copy of the same builder,
       * since a built builder is frozen). Crust read the builder's private map instead (an access transformer we do not have).
       */
      public AttributeSupplier build(AttributeSupplier.Builder base, AttributeSupplier.Builder fresh) {
         AttributeSupplier built = base.build();
         Map<Attribute, Double> values = new LinkedHashMap<>();
         for (AttributeEntry e : this.entries) {
            if (!built.hasAttribute(e.attribute)) continue;
            double v = values.containsKey(e.attribute) ? values.get(e.attribute) : built.getBaseValue(e.attribute);
            values.put(e.attribute, e.applyTo(v));
         }
         values.forEach(fresh::add);
         return fresh.build();
      }

      public List<AttributeEntry> entries() {
         return new ArrayList<>(this.entries);
      }
   }
}
